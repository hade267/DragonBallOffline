package com.dragonball.offline.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dragonball.offline.core.AutoUpdater
import com.dragonball.offline.core.BotNameGen
import com.dragonball.offline.core.ModLog
import com.dragonball.offline.data.GameCatalog
import com.dragonball.offline.data.GameRepository
import com.dragonball.offline.model.ActiveBuff
import com.dragonball.offline.model.ActiveDuel
import com.dragonball.offline.model.BossCategory
import com.dragonball.offline.model.BossModel
import com.dragonball.offline.model.BotActor
import com.dragonball.offline.model.BuffBonusType
import com.dragonball.offline.model.ChatEntry
import com.dragonball.offline.model.CostumeRuntimeState
import com.dragonball.offline.model.DuelInvite
import com.dragonball.offline.model.GameDifficulty
import com.dragonball.offline.model.GameUiState
import com.dragonball.offline.model.InventoryItem
import com.dragonball.offline.model.ItemOption
import com.dragonball.offline.model.PetType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

private const val OPT_XEN_DRAIN = 8
private const val OPT_MABU_SLOW = 24
private const val OPT_MABU_INVIS = 25
private const val OPT_MABU_STONE = 26

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = GameRepository(application.applicationContext)
    private val rng = Random(System.currentTimeMillis())

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var simTickCount = 0
    private var lastXenDrainTick = 0
    private var lastInvisTick = 0
    private var invisUntilTick = 0
    private var lastStoneTick = 0
    private var stoneUntilTick = 0
    private var lastMabuBossStoneTick = 0
    private var mabuBossStoneUntilTick = 0
    private var lastMabuBossSlowTick = 0
    private var mabuBossSlowUntilTick = 0
    private var lastMabuBossInvisTick = 0
    private var mabuBossInvisUntilTick = 0
    private var botInviteCooldownTick = 12
    private var pendingAutoDuelBotId: Int? = null
    private var pendingAutoDuelAtTick: Int = 0
    private var bossChatCooldown = 0
    private var dropBannerTimer = 0
    private var playerBubbleTimer = 0

    init {
        ModLog.installCrashHandler(application.applicationContext)
        ModLog.log("DragonBallOffline Kotlin/Compose started (v${AutoUpdater.CURRENT_VERSION})")
        recalcEffectiveStats()
        startGameLoop()
        checkForUpdates()
    }

    private fun createInitialState(): GameUiState {
        val player = repo.loadPlayer()
        val inventory = repo.loadInventory()
        val bosses = GameCatalog.initialBosses()
        val bots = spawnBotsForMap(player.currentMapId)
        val initialFocus = bosses.firstOrNull { it.mapId == player.currentMapId && it.alive }?.key
        return GameUiState(
            player = player,
            speedQuarterUnits = repo.getSpeedQuarterUnits(),
            cheatUnlocked = repo.isCheatUnlocked(),
            dhvtLastRegMs = repo.getDhvtLastRegMs(),
            soundMuted = repo.isSoundMuted(),
            virtualPadEnabled = repo.isVirtualPadEnabled(),
            inventory = inventory,
            bosses = bosses,
            focusedBossKey = initialFocus,
            bots = bots,
            chatFeed = listOf(
                ChatEntry("Hệ thống", "Chào mừng đến Ngọc Rồng Offline (${AutoUpdater.CURRENT_VERSION})! Gõ 'm5' đến Đảo Kamê, 'cheat2' tăng tốc, 'pk' gạ solo, hoặc 'xacnhancheat' mở full cheat.", isSystem = true, timestamp = nowTime())
            )
        )
    }

    private fun spawnBotsForMap(mapId: Int): List<BotActor> {
        val roles = listOf("Săn boss", "PK dạo", "Up đệ", "Up quái")
        val count = when (mapId) {
            179, 155, 163 -> 3
            5, 0, 7, 14 -> 4
            else -> 2
        }
        return (1..count).map { i ->
            val botId = mapId * 100 + i
            val orig = "bot${i}"
            val picked = BotNameGen.pickName(botId, orig)
            val power = min(69_000_000_000L, 12_000_000_000L + rng.nextLong(55_000_000_000L))
            BotActor(
                botId = botId,
                name = picked,
                role = roles[i % roles.size],
                x = 0.18f + (i * 0.19f).coerceAtMost(0.75f),
                facingRight = i % 2 == 0,
                hpPct = 1f,
                isBlackFlag = (i == count && rng.nextInt(100) < 60),
                power = power
            )
        }
    }

    private fun startGameLoop() {
        viewModelScope.launch {
            while (isActive) {
                val speed = _uiState.value.speedMultiplier
                val stepDelayMs = (1000L / speed).toLong().coerceIn(100L, 1000L)
                delay(stepDelayMs)
                tickGameWorld()
            }
        }
    }

    private fun tickGameWorld() {
        simTickCount++
        val st = _uiState.value
        val curMap = st.player.currentMapId

        // 1. Tick buffs countdown
        val nextBuffs = st.activeBuffs
            .map { it.copy(remainingSec = it.remainingSec - 1) }
            .filter { it.remainingSec > 0 }

        // 2. Tick boss respawn timers (10 min = 600s when defeated)
        var bossChatEvent: Pair<String, String>? = null
        val nextBosses = st.bosses.map { boss ->
            if (!boss.alive) {
                val rem = max(0, boss.respawnRemainingSec - 1)
                if (rem == 0) {
                    val resetHp = when (boss.key) {
                        "baby" -> 200_000_000L
                        "chilled" -> 150_000_000L
                        else -> boss.maxHp
                    }
                    val resetDmg = when (boss.key) {
                        "baby" -> 50_000
                        "chilled" -> 35_000
                        else -> boss.dmg
                    }
                    ModLog.log("Boss ${boss.name} respawned at map ${boss.mapId}")
                    boss.copy(
                        name = if (boss.key == "baby") "Baby" else if (boss.key == "chilled") "Chilled" else boss.name,
                        hp = resetHp,
                        maxHp = resetHp,
                        dmg = resetDmg,
                        form = 1,
                        alive = true,
                        respawnRemainingSec = 0
                    )
                } else {
                    boss.copy(respawnRemainingSec = rem)
                }
            } else {
                boss
            }
        }

        // Boss ambient chat (Baby / Chilled on current map)
        bossChatCooldown--
        if (bossChatCooldown <= 0) {
            val talkingBoss = nextBosses.firstOrNull {
                it.alive && it.mapId == curMap && (it.key == "baby" || it.key == "chilled")
            }
            if (talkingBoss != null) {
                val quotes = when (talkingBoss.key) {
                    "baby" -> when (talkingBoss.form) {
                        1 -> GameCatalog.babyChatF1
                        2 -> GameCatalog.babyChatF2
                        else -> GameCatalog.babyChatF3
                    }
                    else -> GameCatalog.chilledChat
                }
                bossChatEvent = talkingBoss.name to quotes[rng.nextInt(quotes.size)]
                bossChatCooldown = 5 + rng.nextInt(4)
            } else {
                bossChatCooldown = 4
            }
        }

        // 3. Evaluate Costume Effects (CostumeEffectManager.java)
        val costumeOpts = st.player.equippedCostumeOpts
        val xenPct = costumeOpts.filter { it.optionId == OPT_XEN_DRAIN }.maxOfOrNull { it.param }?.coerceAtMost(50) ?: 0
        val hasSlow = costumeOpts.any { it.optionId == OPT_MABU_SLOW }
        val hasInvis = costumeOpts.any { it.optionId == OPT_MABU_INVIS }
        val hasStone = costumeOpts.any { it.optionId == OPT_MABU_STONE }

        var playerHp = st.player.currentHp
        var playerKi = st.player.currentKi
        var drainLog: String? = null

        var isCurrentlyInvis = false
        var invisCd = 0
        if (hasInvis) {
            if (simTickCount - lastInvisTick >= 5) {
                lastInvisTick = simTickCount
                invisUntilTick = simTickCount + 3
            }
            isCurrentlyInvis = simTickCount < invisUntilTick
            invisCd = max(0, 5 - (simTickCount - lastInvisTick))
        }

        var stoneTriggeredNow = false
        var stoneHold = 0
        var stoneCd = 0
        if (hasStone) {
            if (simTickCount - lastStoneTick >= 30) {
                lastStoneTick = simTickCount
                stoneUntilTick = simTickCount + 4
                stoneTriggeredNow = true
            }
            stoneHold = max(0, stoneUntilTick - simTickCount)
            stoneCd = max(0, 30 - (simTickCount - lastStoneTick))
        }

        // Boss Mabư 12h counter-effects (CostumeEffectManager.java)
        val liveMabu12h = nextBosses.any { it.isMabu12h && it.alive && it.mapId == curMap }
        var pStonedByBoss = false
        var pSlowedByBoss = false
        var mabu12hInvis = false
        if (liveMabu12h) {
            if (simTickCount - lastMabuBossStoneTick >= 25) {
                lastMabuBossStoneTick = simTickCount
                mabuBossStoneUntilTick = simTickCount + 3
            }
            if (simTickCount - lastMabuBossSlowTick >= 12) {
                lastMabuBossSlowTick = simTickCount
                mabuBossSlowUntilTick = simTickCount + 4
            }
            if (simTickCount - lastMabuBossInvisTick >= 18) {
                lastMabuBossInvisTick = simTickCount
                mabuBossInvisUntilTick = simTickCount + 3
            }
            pStonedByBoss = simTickCount < mabuBossStoneUntilTick
            pSlowedByBoss = !pStonedByBoss && simTickCount < mabuBossSlowUntilTick
            mabu12hInvis = simTickCount < mabuBossInvisUntilTick
        }

        // 4. Update Bots (wandering, stone/slow, black-flag respawn queue)
        var xenTotalHeal = 0L
        val px = st.player.xPos
        val nextBots = st.bots.map { bot ->
            if (bot.respawnSec > 0) {
                val r = bot.respawnSec - 1
                if (r == 0) bot.copy(respawnSec = 0, hpPct = 1f, chatBubble = if (bot.isBlackFlag) "Hồi sinh!" else null, chatTimerSec = 2)
                else bot.copy(respawnSec = r)
            } else {
                val stoneSec = if (stoneTriggeredNow && abs(bot.x - px) < 0.48f) 4 else max(0, (if (bot.isStoned) stoneHold else 0))
                val isStoned = stoneSec > 0
                val isSlowed = hasSlow && abs(bot.x - px) < 0.52f && !isStoned
                val step = if (isStoned) 0f else if (isSlowed) 0.015f else 0.035f
                val dir = if (bot.facingRight) 1f else -1f
                var nx = bot.x + dir * step
                var nFace = bot.facingRight
                if (nx > 0.88f) { nx = 0.88f; nFace = false }
                if (nx < 0.10f) { nx = 0.10f; nFace = true }

                var newHpPct = bot.hpPct
                if (xenPct > 0 && simTickCount - lastXenDrainTick >= 5 && abs(bot.x - px) < 0.48f) {
                    val d = (xenPct / 100f).coerceAtMost(0.5f)
                    newHpPct = (newHpPct - d).coerceAtLeast(0.15f)
                    xenTotalHeal += (st.effectiveMaxHp * xenPct) / 200L
                }
                val newBubbleTimer = max(0, bot.chatTimerSec - 1)
                bot.copy(
                    x = nx,
                    facingRight = nFace,
                    hpPct = newHpPct,
                    isStoned = isStoned,
                    isSlowed = isSlowed,
                    isBlinded = if (newBubbleTimer == 0) false else bot.isBlinded,
                    chatBubble = if (newBubbleTimer == 0) null else bot.chatBubble,
                    chatTimerSec = newBubbleTimer
                )
            }
        }

        if (xenPct > 0 && simTickCount - lastXenDrainTick >= 5) {
            lastXenDrainTick = simTickCount
            if (xenTotalHeal > 0L) {
                playerHp = min(st.effectiveMaxHp, playerHp + xenTotalHeal)
                playerKi = min(st.effectiveMaxKi, playerKi + xenTotalHeal)
                drainLog = "Xên hút +${formatShort(xenTotalHeal)} HP/KI"
            }
        }

        // 5. Passive regen
        playerHp = min(st.effectiveMaxHp, playerHp + st.effectiveMaxHp / 50L)
        playerKi = min(st.effectiveMaxKi, playerKi + st.effectiveMaxKi / 40L)

        // 6. SmartBotAI duel invite countdown & wandering invite
        var nextInvite = st.duelInvite?.let {
            if (it.secondsLeft <= 1) null else it.copy(secondsLeft = it.secondsLeft - 1)
        }
        var inviteExpiredBotName: String? = null
        if (st.duelInvite != null && nextInvite == null) {
            inviteExpiredBotName = st.duelInvite.botName
        }

        val duelFromPending = pendingAutoDuelBotId?.let { id ->
            if (simTickCount >= pendingAutoDuelAtTick) {
                pendingAutoDuelBotId = null
                nextBots.firstOrNull { it.botId == id && it.respawnSec == 0 }
            } else null
        }

        var nextActiveDuel = st.activeDuel
        var autoInviteChat: ChatEntry? = null
        if (duelFromPending != null && nextActiveDuel == null) {
            nextActiveDuel = ActiveDuel(
                botId = duelFromPending.botId,
                botName = duelFromPending.name,
                botHp = duelFromPending.power / 8000L,
                botMaxHp = duelFromPending.power / 8000L
            )
            autoInviteChat = ChatEntry(duelFromPending.name, "Bắt đầu thách đấu PK!", timestamp = nowTime())
        } else if (nextInvite == null && nextActiveDuel == null && nextBots.isNotEmpty()) {
            botInviteCooldownTick--
            if (botInviteCooldownTick <= 0) {
                botInviteCooldownTick = 25 + rng.nextInt(25)
                if (rng.nextInt(100) < 35) {
                    val candidate = nextBots.filter { it.respawnSec == 0 && !it.isBlackFlag }.randomOrNull(rng)
                    if (candidate != null) {
                        val taunt = GameCatalog.botTauntChats[rng.nextInt(GameCatalog.botTauntChats.size)]
                        nextInvite = DuelInvite(candidate.botId, candidate.name, secondsLeft = 18)
                        autoInviteChat = ChatEntry(candidate.name, taunt, timestamp = nowTime())
                    }
                }
            }
        }

        val updatedBotsWithChat = nextBots.map { b ->
            when {
                inviteExpiredBotName != null && b.name == inviteExpiredBotName ->
                    b.copy(chatBubble = GameCatalog.botExpireChats[rng.nextInt(GameCatalog.botExpireChats.size)], chatTimerSec = 4)
                autoInviteChat != null && b.name == autoInviteChat.sender ->
                    b.copy(chatBubble = autoInviteChat.text, chatTimerSec = 5)
                else -> b
            }
        }

        if (dropBannerTimer > 0) dropBannerTimer--
        if (playerBubbleTimer > 0) playerBubbleTimer--

        val newChat = st.chatFeed.toMutableList()
        bossChatEvent?.let { (name, q) ->
            newChat.add(ChatEntry(name, q, timestamp = nowTime()))
        }
        autoInviteChat?.let { newChat.add(it) }
        drainLog?.let { newChat.add(ChatEntry("Cải trang", it, isSystem = true, timestamp = nowTime())) }
        while (newChat.size > 40) newChat.removeAt(0)

        val currentFocused = st.focusedBossKey?.let { key ->
            nextBosses.find { it.key == key && it.mapId == curMap && it.alive }?.key
        } ?: nextBosses.firstOrNull { it.mapId == curMap && it.alive }?.key

        _uiState.update { curr ->
            curr.copy(
                player = curr.player.copy(
                    currentHp = playerHp,
                    currentKi = playerKi,
                    playerChatBubble = if (playerBubbleTimer == 0) null else curr.player.playerChatBubble
                ),
                activeBuffs = nextBuffs,
                bosses = nextBosses,
                focusedBossKey = currentFocused,
                bots = updatedBotsWithChat,
                duelInvite = nextInvite,
                activeDuel = nextActiveDuel,
                costumeState = CostumeRuntimeState(
                    xenActivePct = xenPct,
                    mabuSlowActive = hasSlow,
                    mabuInvisActive = hasInvis,
                    isCurrentlyInvisible = isCurrentlyInvis,
                    invisCooldownSec = invisCd,
                    mabuStoneActive = hasStone,
                    stoneCooldownSec = stoneCd,
                    stoneHoldSec = stoneHold,
                    playerStonedByMabu12h = pStonedByBoss,
                    playerSlowedByMabu12h = pSlowedByBoss,
                    mabu12hInvis = mabu12hInvis
                ),
                chatFeed = newChat,
                dropNotifications = if (dropBannerTimer == 0) emptyList() else curr.dropNotifications
            )
        }
        recalcEffectiveStats()
    }

    private fun recalcEffectiveStats() {
        _uiState.update { st ->
            val p = st.player
            var hpPct = 0
            var kiPct = 0
            var dmgPct = 0
            var critAdd = 0

            st.activeBuffs.forEach { buff ->
                when (buff.bonusType) {
                    BuffBonusType.ATK_PCT -> dmgPct += buff.bonusPct
                    BuffBonusType.CRIT_PCT -> critAdd += buff.bonusPct
                    BuffBonusType.HP_PCT -> hpPct += buff.bonusPct
                    BuffBonusType.ALL_CAKE_PCT -> {
                        hpPct += buff.bonusPct
                        kiPct += buff.bonusPct
                        dmgPct += buff.bonusPct
                    }
                }
            }
            p.equippedCostumeOpts.forEach { opt ->
                when (opt.optionId) {
                    50 -> dmgPct += opt.param
                    77 -> hpPct += opt.param
                    103 -> kiPct += opt.param
                    5 -> critAdd += opt.param
                }
            }
            if (p.thienSuEquipped) {
                dmgPct += 35
                hpPct += 35
            }

            val effHp = (p.baseHp * (100L + hpPct)) / 100L
            val effKi = (p.baseKi * (100L + kiPct)) / 100L
            val effDmg = (p.baseDmg * (100L + dmgPct)) / 100L
            val effCrit = (p.baseCrit + critAdd).coerceIn(0, 100)

            st.copy(
                effectiveMaxHp = effHp,
                effectiveMaxKi = effKi,
                effectiveDmg = effDmg,
                effectiveCrit = effCrit
            )
        }
    }

    fun movePlayer(delta: Float) {
        _uiState.update { st ->
            if (st.costumeState.playerStonedByMabu12h) return@update st
            val actualDelta = if (st.costumeState.playerSlowedByMabu12h) delta * 0.5f else delta
            val nx = (st.player.xPos + actualDelta).coerceIn(0.08f, 0.88f)
            st.copy(
                player = st.player.copy(
                    xPos = nx,
                    facingRight = delta >= 0f
                )
            )
        }
    }

    fun focusNextBoss() {
        _uiState.update { st ->
            val liveOnMap = st.bosses.filter { it.mapId == st.player.currentMapId && it.alive }
            if (liveOnMap.isEmpty()) {
                return@update st.copy(latestPopup = "Không có boss nào còn sống trong khu này.")
            }
            val curIdx = liveOnMap.indexOfFirst { it.key == st.focusedBossKey }
            val next = liveOnMap[(curIdx + 1) % liveOnMap.size]
            st.copy(focusedBossKey = next.key)
        }
    }

    fun attackFocusedTarget() {
        val st = _uiState.value
        val now = System.currentTimeMillis()
        val isCrit = rng.nextInt(100) < st.effectiveCrit
        val diffMult = when (st.player.difficulty) {
            GameDifficulty.EASY -> 2.0f
            GameDifficulty.ORIGINAL -> 1.0f
            GameDifficulty.HARD -> 0.72f
        }
        val rawDmg = ((st.effectiveDmg * (0.9f + rng.nextFloat() * 0.25f) * diffMult) * (if (isCrit) 2f else 1f)).toLong()

        // 1. Active PK Duel takes priority
        val duel = st.activeDuel
        if (duel != null) {
            val nextBotHp = max(0L, duel.botHp - rawDmg)
            val botDmgToPlayer = (duel.botMaxHp / 18L).coerceAtLeast(3_000L)
            val nextPlayerHp = max(1L, st.player.currentHp - botDmgToPlayer)
            if (nextBotHp <= 0L) {
                val loseChat = GameCatalog.botLoseChats[rng.nextInt(GameCatalog.botLoseChats.size)]
                ModLog.log("PK Duel won against ${duel.botName}")
                addChat(duel.botName, loseChat)
                addChat("Hệ thống", "Bạn đã thắng PK với ${duel.botName}! (+100K vàng)", isSystem = true)
                _uiState.update { curr ->
                    val updatedP = curr.player.copy(gold = curr.player.gold + 100_000L, currentHp = nextPlayerHp)
                    repo.savePlayer(updatedP)
                    curr.copy(
                        player = updatedP,
                        activeDuel = null,
                        bots = curr.bots.map {
                            if (it.botId == duel.botId) it.copy(chatBubble = loseChat, chatTimerSec = 4, respawnSec = 4) else it
                        },
                        pendingAttackFlash = now
                    )
                }
            } else {
                _uiState.update { curr ->
                    curr.copy(
                        player = curr.player.copy(currentHp = nextPlayerHp),
                        activeDuel = duel.copy(botHp = nextBotHp, playerHitCount = duel.playerHitCount + 1),
                        pendingAttackFlash = now
                    )
                }
            }
            return
        }

        // 2. Boss attack
        val focusKey = st.focusedBossKey ?: st.bosses.firstOrNull { it.mapId == st.player.currentMapId && it.alive }?.key
        val targetBoss = st.bosses.firstOrNull { it.key == focusKey && it.alive } ?: return
        val newHp = max(0L, targetBoss.hp - rawDmg)
        val bossCounterDmg = if (st.costumeState.isCurrentlyInvisible) 0L else (targetBoss.dmg * 0.4f).toLong()
        val nextPlayerHp = max(1L, st.player.currentHp - bossCounterDmg)

        val drops = mutableListOf<String>()
        val updatedBosses: List<BossModel>

        if (newHp <= 0L) {
            // Compute drops & multi-form transitions (Baby 3 forms, Chilled 2 forms, Ăn trộm gems, etc.)
            var updatedP = st.player
            var updatedInv = st.inventory

            when (targetBoss.key) {
                "baby" -> {
                    val roll = rng.nextInt(100)
                    when {
                        roll < 40 -> {
                            val itemId = 1048 + rng.nextInt(15)
                            val name = GameCatalog.resolveItemName(itemId)
                            updatedInv = addInventoryItem(updatedInv, itemId, name, 1, listOf(ItemOption(50, 35), ItemOption(77, 35)), "Thiên Sứ")
                            drops.add("Nhặt được: $name (Đồ Thần Linh)")
                        }
                        roll < 71 -> {
                            val cid = GameCatalog.babyCostumes[rng.nextInt(GameCatalog.babyCostumes.size)]
                            val opts = listOf(
                                ItemOption(50, 20 + rng.nextInt(11)),
                                ItemOption(77, 20 + rng.nextInt(11)),
                                ItemOption(103, 20 + rng.nextInt(11)),
                                ItemOption(94, 10 + rng.nextInt(11)),
                                ItemOption(5, 10 + rng.nextInt(11)),
                                ItemOption(93, 1)
                            )
                            val name = GameCatalog.resolveItemName(cid)
                            updatedInv = addInventoryItem(updatedInv, cid, name, 1, opts, "Cải trang")
                            drops.add("Nhặt được: $name (HSD 1 ngày)")
                        }
                        roll < 85 -> {
                            val pool = if (rng.nextInt(100) < 70) GameCatalog.starGroup0 else GameCatalog.starGroup1
                            val itemId = pool[rng.nextInt(pool.size)]
                            val r = rng.nextInt(100) + 1
                            val stars = when {
                                r <= 80 -> 1 + rng.nextInt(3)
                                r <= 97 -> 4 + rng.nextInt(2)
                                else -> 6
                            }
                            updatedInv = addInventoryItem(updatedInv, itemId, "Đồ sao pha lê #$itemId", 1, listOf(ItemOption(107, stars)), "Sao pha lê")
                            drops.add("Nhặt được: Đồ sao pha lê #$itemId ($stars★)")
                        }
                        else -> {
                            val dbId = 15 + rng.nextInt(6)
                            val qty = 1 + rng.nextInt(3)
                            val name = GameCatalog.resolveItemName(dbId)
                            updatedInv = addInventoryItem(updatedInv, dbId, name, qty, emptyList(), "Ngọc Rồng")
                            drops.add("Nhặt được: x$qty $name")
                        }
                    }
                }
                "chilled" -> {
                    updatedP = updatedP.copy(gold = updatedP.gold + 32_000_000L)
                    drops.add("Nhặt được: 32 Tr vàng")
                    val cid = if (targetBoss.form == 1) 985 else 986
                    val atk = if (targetBoss.form == 1) 12 else 15
                    val name = GameCatalog.resolveItemName(cid)
                    updatedInv = addInventoryItem(updatedInv, cid, name, 1, listOf(ItemOption(50, atk), ItemOption(106, 0), ItemOption(154, 0), ItemOption(93, 7)), "Cải trang")
                    drops.add("Nhặt được: $name (+$atk% SĐ)")
                }
                "mini_antrom" -> {
                    val rainGems = 25 + rng.nextInt(30)
                    updatedP = updatedP.copy(gem = updatedP.gem + rainGems)
                    drops.add("Cơn mưa ngọc xanh! +$rainGems ngọc")
                }
                "bojack" -> {
                    val gems = 15 + rng.nextInt(15)
                    updatedP = updatedP.copy(gem = updatedP.gem + gems)
                    drops.add("Nhặt được: +$gems ngọc xanh")
                }
                else -> {
                    val goldGain = max(2_000_000L, targetBoss.maxHp / 20L)
                    val gemGain = 5 + rng.nextInt(10)
                    updatedP = updatedP.copy(gold = updatedP.gold + goldGain, gem = updatedP.gem + gemGain)
                    drops.add("Nhặt được: +${formatGold(goldGain)} vàng, +$gemGain ngọc")
                    if (rng.nextInt(100) < 45) {
                        val dbId = 14 + rng.nextInt(7)
                        val name = GameCatalog.resolveItemName(dbId)
                        updatedInv = addInventoryItem(updatedInv, dbId, name, 1, emptyList(), "Ngọc Rồng")
                        drops.add("Nhặt được: $name")
                    }
                }
            }

            updatedBosses = st.bosses.map { b ->
                if (b.key != targetBoss.key) b
                else when {
                    b.key == "baby" && b.form < 3 -> {
                        val nextForm = b.form + 1
                        val nName = if (nextForm == 2) "Super Baby" else "Baby Khỉ"
                        val nHp = if (nextForm == 2) 300_000_000L else 500_000_000L
                        val nDmg = if (nextForm == 2) 62_500 else 75_000
                        addChat(nName, "Biến hình dạng $nextForm!", isSystem = false)
                        b.copy(name = nName, form = nextForm, hp = nHp, maxHp = nHp, dmg = nDmg, alive = true)
                    }
                    b.key == "chilled" && b.form == 1 -> {
                        addChat("Chilled 2", "Ác quỷ biến hình, hãy aaa...", isSystem = false)
                        b.copy(name = "Chilled 2", form = 2, hp = 300_000_000L, maxHp = 300_000_000L, dmg = 50_000, alive = true)
                    }
                    else -> {
                        ModLog.log("Defeated ${b.name} — respawn in 10m (600s)")
                        b.copy(hp = 0L, alive = false, respawnRemainingSec = 600)
                    }
                }
            }

            dropBannerTimer = 5
            drops.forEach { addChat("Nhặt đồ", it, isSystem = true) }
            val nextPower = updatedP.power + (targetBoss.maxHp / 50L)
            val savedPlayer = updatedP.copy(currentHp = nextPlayerHp, power = nextPower)
            repo.savePlayer(savedPlayer)
            repo.saveInventory(updatedInv)

            _uiState.update { curr ->
                curr.copy(
                    player = savedPlayer,
                    inventory = updatedInv,
                    bosses = updatedBosses,
                    dropNotifications = drops,
                    pendingAttackFlash = now
                )
            }
        } else {
            updatedBosses = st.bosses.map { b ->
                if (b.key == targetBoss.key) b.copy(hp = newHp) else b
            }
            _uiState.update { curr ->
                curr.copy(
                    player = curr.player.copy(currentHp = nextPlayerHp),
                    bosses = updatedBosses,
                    pendingAttackFlash = now
                )
            }
        }
    }

    fun castThaiDuongHaSan() {
        val now = System.currentTimeMillis()
        _uiState.update { st ->
            val updatedBots = st.bots.mapIndexed { idx, bot ->
                if (bot.respawnSec == 0) {
                    val chat = GameCatalog.tdhsBlindChats[(idx + rng.nextInt(GameCatalog.tdhsBlindChats.size)) % GameCatalog.tdhsBlindChats.size]
                    bot.copy(isBlinded = true, chatBubble = chat, chatTimerSec = 4)
                } else bot
            }
            st.copy(
                bots = updatedBots,
                tdhsFlashTick = now,
                player = st.player.copy(
                    currentKi = max(0L, st.player.currentKi - st.effectiveMaxKi / 8L),
                    playerChatBubble = "Thái Dương Hạ San!"
                )
            )
        }
        playerBubbleTimer = 3
        ModLog.log("Cast Thái Dương Hạ San — nearby bots blinded")
    }

    fun handleChatCommand(rawInput: String): Boolean {
        val s = rawInput.trim()
        if (s.isEmpty()) return false
        val t = s.lowercase(Locale.ROOT)
        addChat(_uiState.value.player.name, s)
        _uiState.update { it.copy(player = it.player.copy(playerChatBubble = s)) }
        playerBubbleTimer = 3

        // 1. Unlock full cheat menu: xacnhancheat
        if (t == "xacnhancheat") {
            setCheatUnlocked(true)
            showPopup("Đã mở khóa đầy đủ tính năng cheat!")
            ModLog.log("Full cheat unlocked via chat command")
            return true
        }

        // 2. Speed command: cheat2 .. cheat10
        if (t.startsWith("cheat") && t.length > 5) {
            val num = t.substring(5).replace(',', '.').toDoubleOrNull()
            if (num != null && num in 1.0..10.0) {
                setGameSpeed(num)
                return true
            }
        }
        if (t == "cheat") {
            val status = if (_uiState.value.cheatUnlocked) "ĐẦY ĐỦ" else "AN TOÀN"
            showPopup("Menu Cheat [$status]: Gõ 'xacnhancheat' để mở full, 'cheat2'..'cheat10' để chỉnh tốc độ, 'm<số map>' để dịch chuyển.")
            return true
        }

        // 3. Map teleport command: m<mapId>
        if (t.length in 2..5 && t[0] == 'm' && t.substring(1).all { it.isDigit() }) {
            val mapId = t.substring(1).toInt()
            teleportToMap(mapId, bypassCheatCheck = true)
            return true
        }

        // 4. SmartBotAI PK triggers (exact match list from SmartBotAI.java)
        val pkMatched = t == "pk" || t == "solo" || t == "ai pk" || t == "pk ko" || t == "solo ko" ||
            t == "thách đấu" || t == "thach dau" || t == "giao hữu" || t == "giao huu" ||
            t.startsWith("pk ") || t.endsWith(" pk") || t.contains(" pk ") ||
            t.startsWith("solo ") || t.endsWith(" solo") || t.contains(" solo ")
        if (pkMatched) {
            val candidate = _uiState.value.bots.firstOrNull { it.respawnSec == 0 }
            if (candidate != null) {
                val reply = GameCatalog.botAcceptChats[rng.nextInt(GameCatalog.botAcceptChats.size)]
                addChat(candidate.name, reply)
                _uiState.update { curr ->
                    curr.copy(
                        bots = curr.bots.map {
                            if (it.botId == candidate.botId) it.copy(chatBubble = reply, chatTimerSec = 4) else it
                        },
                        duelInvite = DuelInvite(candidate.botId, candidate.name, 20)
                    )
                }
            } else {
                showPopup("Không có bot nào rảnh để PK trong khu này.")
            }
            return true
        }
        return false
    }

    fun acceptDuelInvite() {
        val invite = _uiState.value.duelInvite ?: return
        val bot = _uiState.value.bots.firstOrNull { it.botId == invite.botId }
        val maxHp = (bot?.power ?: 20_000_000_000L) / 8000L
        _uiState.update {
            it.copy(
                duelInvite = null,
                activeDuel = ActiveDuel(invite.botId, invite.botName, maxHp, maxHp)
            )
        }
        addChat("Hệ thống", "Bắt đầu giao đấu PK với ${invite.botName}!", isSystem = true)
    }

    fun declineDuelInvite() {
        val invite = _uiState.value.duelInvite ?: return
        val msg = GameCatalog.botExpireChats[rng.nextInt(GameCatalog.botExpireChats.size)]
        addChat(invite.botName, msg)
        _uiState.update { it.copy(duelInvite = null) }
    }

    fun teleportToMap(mapId: Int, bypassCheatCheck: Boolean = false) {
        val mapName = GameCatalog.mapName(mapId)
        val nextBots = spawnBotsForMap(mapId)
        val liveBoss = _uiState.value.bosses.firstOrNull { it.mapId == mapId && it.alive }?.key
        _uiState.update { st ->
            val p = st.player.copy(currentMapId = mapId, xPos = 0.24f)
            repo.savePlayer(p)
            st.copy(
                player = p,
                bots = nextBots,
                focusedBossKey = liveBoss,
                activeDuel = null,
                duelInvite = null,
                latestPopup = "Đang đến $mapName (Map $mapId)"
            )
        }
        if (!bypassCheatCheck) ModLog.log("Teleported to map $mapId ($mapName)")
        addChat("Dịch chuyển", "Đã tới $mapName (Map $mapId)", isSystem = true)
    }

    fun teleportToBoss(boss: BossModel) {
        if (!_uiState.value.cheatUnlocked) {
            showPopup("Chế độ Cheat an toàn đang bật: không thể TP thẳng tới Boss. Gõ 'xacnhancheat' trong chat để mở khóa!")
            return
        }
        if (!boss.alive) {
            showPopup("${boss.name} chưa hồi sinh (còn ${boss.respawnRemainingSec}s).")
            return
        }
        teleportToMap(boss.mapId)
        _uiState.update { it.copy(focusedBossKey = boss.key) }
    }

    fun buyShopItem(itemId: Int, isKyGui: Boolean) {
        val catalog = if (isKyGui) GameCatalog.kyGuiV2Items else GameCatalog.osinShopItems
        val def = catalog.find { it.itemId == itemId } ?: return
        val st = _uiState.value
        val p = st.player
        if (def.isGem) {
            if (p.gem < def.cost) {
                showPopup("Không đủ ngọc! Cần ${def.cost} ngọc.")
                return
            }
        } else {
            if (p.gold < def.cost) {
                showPopup("Không đủ vàng! Cần ${formatGold(def.cost)} vàng.")
                return
            }
        }
        val nextP = if (def.isGem) p.copy(gem = p.gem - def.cost.toInt()) else p.copy(gold = p.gold - def.cost)
        val nextInv = addInventoryItem(st.inventory, def.itemId, def.name, 1, emptyList(), if (isKyGui) "Ký gửi cấp 2" else "Bổ trợ Ôsin")
        repo.savePlayer(nextP)
        repo.saveInventory(nextInv)
        _uiState.update { it.copy(player = nextP, inventory = nextInv, latestPopup = "Đã mua 1 ${def.name}!") }
        ModLog.log("Bought id=${def.itemId} (${def.name}) cost=${def.cost} ${if (def.isGem) "gem" else "gold"}")
    }

    fun useBuffItem(itemId: Int) {
        val st = _uiState.value
        val invEntry = st.inventory.find { it.id == itemId && it.qty > 0 } ?: return
        val shopDef = (GameCatalog.osinShopItems + GameCatalog.kyGuiV2Items).find { it.itemId == itemId } ?: return
        val nextInv = decrementInventoryItem(st.inventory, itemId)
        val nextBuffs = st.activeBuffs.filterNot { it.itemId == itemId } + ActiveBuff(
            itemId = shopDef.itemId,
            name = shopDef.name,
            remainingSec = shopDef.durationSec,
            totalSec = shopDef.durationSec,
            bonusType = shopDef.bonusType,
            bonusPct = shopDef.bonusPct
        )
        repo.saveInventory(nextInv)
        _uiState.update {
            it.copy(
                inventory = nextInv,
                activeBuffs = nextBuffs,
                latestPopup = "${shopDef.name}: ${shopDef.buffDesc}"
            )
        }
        recalcEffectiveStats()
        ModLog.log("Used buff id=$itemId (${shopDef.name}) ${shopDef.durationSec}s")
    }

    fun equipCostume(item: InventoryItem) {
        _uiState.update { st ->
            val p = st.player.copy(
                equippedCostumeId = item.id,
                equippedCostumeName = item.name,
                equippedCostumeOpts = item.options
            )
            repo.savePlayer(p)
            st.copy(player = p, latestPopup = "Đã mặc ${item.name}!")
        }
        recalcEffectiveStats()
        ModLog.log("Equipped costume ${item.name} (${item.id})")
    }

    fun setThienSuEquipped(equipped: Boolean) {
        _uiState.update { st ->
            val p = st.player.copy(thienSuEquipped = equipped)
            repo.savePlayer(p)
            st.copy(
                player = p,
                latestPopup = if (equipped) "Đã mặc 1 món Thiên Sứ: Mở khóa chế đồ & đá nâng cấp!" else "Đã tháo đồ Thiên Sứ."
            )
        }
        recalcEffectiveStats()
    }

    fun registerDhvt(): String {
        val last = _uiState.value.dhvtLastRegMs
        val elapsed = System.currentTimeMillis() - last
        if (last > 0L && elapsed in 0 until GameRepository.DHVT_COOLDOWN_MS) {
            val mins = ((GameRepository.DHVT_COOLDOWN_MS - elapsed) + 59_999L) / 60_000L
            val msg = "Bạn vừa tham gia giải đấu, vui lòng đợi ${max(1L, mins)} phút nữa."
            showPopup(msg)
            return msg
        }
        val ts = repo.markDhvtRegistered()
        _uiState.update { it.copy(dhvtLastRegMs = ts, latestPopup = "Đã đăng ký Giải Ngoại hạng ĐHVT!") }
        return "Đăng ký thành công!"
    }

    // --- Lý Tiểu Nương (NPC 54, Đảo Kamê) ---
    fun setKbbBet(gold: Long) {
        _uiState.update {
            it.copy(ltnState = it.ltnState.copy(kbbBetGold = gold, kbbMessage = "Mức vàng cược: ${formatGold(gold)}\nHãy chọn Kéo, Búa hoặc Bao!"))
        }
    }

    fun playKbb(choice: Int) {
        val st = _uiState.value
        val ltn = st.ltnState
        if (st.player.gold < ltn.kbbBetGold) {
            showPopup("Bạn không đủ vàng để chơi!")
            return
        }
        val opts = arrayOf("Kéo", "Búa", "Bao")
        val nextRepeat = if (ltn.lastChoice == choice) ltn.repeatCount + 1 else 1
        // Exact anti-spam rule from AdminMenu.java line 2230
        val bot = if (nextRepeat > 5) (choice + 1) % 3 else rng.nextInt(3)
        val (delta, msg) = when {
            choice == bot -> 0L to "Bạn ra <${opts[choice]}> • Tôi ra <${opts[bot]}>\nHòa nhau nhé haha!"
            (choice == 0 && bot == 2) || (choice == 1 && bot == 0) || (choice == 2 && bot == 1) ->
                ltn.kbbBetGold to "Bạn ra <${opts[choice]}> • Tôi ra <${opts[bot]}>\nBạn thắng +${formatGold(ltn.kbbBetGold)} vàng!"
            else ->
                -ltn.kbbBetGold to "Bạn ra <${opts[choice]}> • Tôi ra <${opts[bot]}>\nBạn thua -${formatGold(ltn.kbbBetGold)} vàng!"
        }
        val nextP = st.player.copy(gold = st.player.gold + delta)
        repo.savePlayer(nextP)
        _uiState.update {
            it.copy(
                player = nextP,
                ltnState = ltn.copy(lastChoice = choice, repeatCount = nextRepeat, kbbMessage = msg)
            )
        }
    }

    fun playLuckyNumber(pickRaw: String) {
        val pick = pickRaw.trim().toIntOrNull()
        if (pick == null || pick !in 0..99) {
            showPopup("Số phải từ 0 đến 99!")
            return
        }
        val st = _uiState.value
        if (st.player.gem < 10) {
            showPopup("Bạn không đủ 10 ngọc xanh!")
            return
        }
        val draw = rng.nextInt(100)
        val won = pick == draw
        val nextGem = if (won) st.player.gem + 500 else st.player.gem - 10
        val msg = if (won) "TRÚNG LỚN! Số $draw (+500 ngọc xanh)" else "Trượt rồi! Ra số $draw (bạn chọn $pick, -10 ngọc)"
        val nextP = st.player.copy(gem = nextGem)
        repo.savePlayer(nextP)
        _uiState.update {
            it.copy(
                player = nextP,
                ltnState = it.ltnState.copy(luckyNumMessage = msg),
                latestPopup = msg
            )
        }
    }

    fun playChonAiDay(isGem: Boolean) {
        val st = _uiState.value
        val win = rng.nextBoolean()
        if (isGem) {
            if (st.player.gem < 10) { showPopup("Bạn không đủ 10 ngọc!"); return }
            val nextGem = st.player.gem + if (win) 10 else -10
            val msg = if (win) "Chọn ai đây: Bạn THẮNG +10 ngọc!" else "Chọn ai đây: Bạn THUA -10 ngọc!"
            val nextP = st.player.copy(gem = nextGem)
            repo.savePlayer(nextP)
            _uiState.update { it.copy(player = nextP, ltnState = it.ltnState.copy(chonAiDayMessage = msg), latestPopup = msg) }
        } else {
            if (st.player.gold < 10_000_000L) { showPopup("Bạn không đủ 10 Tr vàng!"); return }
            val nextGold = st.player.gold + if (win) 10_000_000L else -10_000_000L
            val msg = if (win) "Chọn ai đây: Bạn THẮNG +10 Tr vàng!" else "Chọn ai đây: Bạn THUA -10 Tr vàng!"
            val nextP = st.player.copy(gold = nextGold)
            repo.savePlayer(nextP)
            _uiState.update { it.copy(player = nextP, ltnState = it.ltnState.copy(chonAiDayMessage = msg), latestPopup = msg) }
        }
    }

    // --- Admin / Mod Actions ---
    fun setGameSpeed(speed: Double) {
        val q = (Math.round(speed * 4.0)).toInt().coerceIn(4, 40)
        repo.setSpeedQuarterUnits(q)
        _uiState.update {
            it.copy(
                speedQuarterUnits = q,
                latestPopup = "Đã chỉnh tốc độ game: ${if (q % 4 == 0) "x${q / 4}" else "x${q / 4f}"}"
            )
        }
        ModLog.log("Set GameSpeed quarterUnits=$q")
    }

    fun giveDragonBalls() {
        if (!_uiState.value.cheatUnlocked) {
            showPopup("Cần mở khóa menu cheat ('xacnhancheat') để nhận Ngọc Rồng.")
            return
        }
        var inv = _uiState.value.inventory
        for (itemId in 14..20) {
            inv = addInventoryItem(inv, itemId, GameCatalog.resolveItemName(itemId), 1, emptyList(), "Ngọc Rồng")
        }
        repo.saveInventory(inv)
        _uiState.update { it.copy(inventory = inv, latestPopup = "Đã thêm 7 viên Ngọc Rồng (1-7 sao)!") }
        ModLog.log("Added Dragon Balls 1-7 stars")
    }

    fun changePetType(petType: PetType) {
        val st = _uiState.value
        val p = st.player
        if (p.petFused) {
            showPopup("Vui lòng tách hợp thể trước khi đổi đệ tử!")
            return
        }
        if (p.petEquippedCount > 0) {
            showPopup("Vui lòng tháo hết đồ đệ tử ra trước khi đổi!")
            return
        }
        val nextP = p.copy(petType = petType)
        repo.savePlayer(nextP)
        _uiState.update {
            it.copy(
                player = nextP,
                latestPopup = "Đã nhận ${petType.label}! (Nhớ tháo đồ trước khi đổi)"
            )
        }
        ModLog.log("Created pet type=${petType.typeId} (${petType.label})")
    }

    fun togglePetFusion() {
        _uiState.update { st ->
            val p = st.player.copy(petFused = !st.player.petFused)
            repo.savePlayer(p)
            st.copy(player = p, latestPopup = if (p.petFused) "Đã hợp thể với đệ tử." else "Đã tách hợp thể.")
        }
    }

    fun togglePetMockEquip() {
        _uiState.update { st ->
            val next = if (st.player.petEquippedCount > 0) 0 else 2
            val p = st.player.copy(petEquippedCount = next)
            repo.savePlayer(p)
            st.copy(player = p, latestPopup = if (next == 0) "Đã tháo hết đồ đệ tử." else "Đệ tử đang mặc $next món đồ.")
        }
    }

    fun submitGetItem(idText: String, optText: String, paramText: String, qtyText: String) {
        if (!_uiState.value.cheatUnlocked) {
            showPopup("Cần mở khóa menu cheat ('xacnhancheat') để Lấy item.")
            return
        }
        val itemId = idText.trim().toIntOrNull()
        if (itemId == null || itemId < 0 || itemId > Short.MAX_VALUE) {
            showPopup("Id Item không hợp lệ!")
            return
        }
        val optId = if (optText.isBlank()) -1 else optText.trim().toIntOrNull() ?: run {
            showPopup("ID OPTION không hợp lệ!"); return
        }
        val param = if (paramText.isBlank()) 0 else paramText.trim().toIntOrNull() ?: run {
            showPopup("PARAM không hợp lệ!"); return
        }
        val qty = if (qtyText.isBlank()) 1 else qtyText.trim().toIntOrNull() ?: run {
            showPopup("Số lượng không hợp lệ!"); return
        }
        if (qty <= 0) {
            showPopup("Số lượng phải lớn hơn 0!"); return
        }
        val preset = GameCatalog.knownItemTemplates[itemId]
        val opts = buildList {
            if (preset != null) addAll(preset.defaultOptions)
            if (optId >= 0) add(ItemOption(optId, param))
        }
        val name = GameCatalog.resolveItemName(itemId)
        val nextInv = addInventoryItem(_uiState.value.inventory, itemId, name, qty, opts, preset?.category ?: "Vật phẩm")
        repo.saveInventory(nextInv)
        val msg = if (optId >= 0) "Đã nhận x$qty $name (op $optId: $param)" else "Đã nhận x$qty $name"
        _uiState.update { it.copy(inventory = nextInv, latestPopup = msg) }
        ModLog.log("GetItem OK id=$itemId op=$optId pr=$param qty=$qty")
    }

    fun setDifficulty(difficulty: GameDifficulty) {
        _uiState.update { st ->
            val p = st.player.copy(difficulty = difficulty)
            repo.savePlayer(p)
            st.copy(player = p, latestPopup = "Chế độ chơi: ${difficulty.label}")
        }
    }

    fun setCheatUnlocked(unlocked: Boolean) {
        repo.setCheatUnlocked(unlocked)
        _uiState.update {
            it.copy(
                cheatUnlocked = unlocked,
                showDisableCheatDialog = false,
                showUnlockCheatDialog = false,
                latestPopup = if (unlocked) "Đã mở khóa đầy đủ tính năng cheat!" else "Đã tắt menu cheat đầy đủ"
            )
        }
    }

    fun requestDisableCheatDialog(show: Boolean) {
        _uiState.update { it.copy(showDisableCheatDialog = show) }
    }

    fun requestUnlockCheatDialog(show: Boolean) {
        _uiState.update { it.copy(showUnlockCheatDialog = show) }
    }

    fun toggleSoundMuted() {
        val next = !_uiState.value.soundMuted
        repo.setSoundMuted(next)
        _uiState.update { it.copy(soundMuted = next) }
    }

    fun toggleVirtualPad() {
        val next = !_uiState.value.virtualPadEnabled
        repo.setVirtualPadEnabled(next)
        _uiState.update { it.copy(virtualPadEnabled = next) }
    }

    fun checkForUpdates() {
        if (_uiState.value.isCheckingUpdate) return
        _uiState.update { it.copy(isCheckingUpdate = true) }
        viewModelScope.launch {
            val result = AutoUpdater.checkLatestRelease()
            _uiState.update { it.copy(releaseCheck = result, isCheckingUpdate = false) }
        }
    }

    fun openReleaseUrl(ctx: Context, url: String) {
        AutoUpdater.openReleaseUrl(ctx, url)
    }

    fun clearPopup() {
        _uiState.update { it.copy(latestPopup = null) }
    }

    private fun showPopup(msg: String) {
        _uiState.update { it.copy(latestPopup = msg) }
    }

    private fun addChat(sender: String, text: String, isSystem: Boolean = false) {
        _uiState.update { st ->
            val list = (st.chatFeed + ChatEntry(sender, text, isSystem, nowTime())).takeLast(40)
            st.copy(chatFeed = list)
        }
    }

    private fun addInventoryItem(
        current: List<InventoryItem>,
        id: Int,
        name: String,
        qty: Int,
        options: List<ItemOption>,
        category: String
    ): List<InventoryItem> {
        val existingIdx = current.indexOfFirst { it.id == id && it.options == options }
        return if (existingIdx >= 0) {
            current.mapIndexed { idx, it ->
                if (idx == existingIdx) it.copy(qty = (it.qty.toLong() + qty).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
                else it
            }
        } else {
            current + InventoryItem(id, name, qty, options, category)
        }
    }

    private fun decrementInventoryItem(current: List<InventoryItem>, id: Int): List<InventoryItem> {
        return current.mapNotNull { item ->
            if (item.id == id) {
                if (item.qty <= 1) null else item.copy(qty = item.qty - 1)
            } else item
        }
    }

    private fun nowTime(): String = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())

    companion object {
        fun formatGold(v: Long): String = when {
            v >= 1_000_000_000L -> String.format(Locale.US, "%.2f Tỷ", v / 1_000_000_000.0)
            v >= 1_000_000L -> String.format(Locale.US, "%.1f Tr", v / 1_000_000.0)
            v >= 1_000L -> "${v / 1_000L}K"
            else -> v.toString()
        }

        fun formatShort(hp: Long): String = when {
            hp >= 1_000_000_000L -> String.format(Locale.US, "%.1fB", hp / 1_000_000_000.0)
            hp >= 1_000_000L -> String.format(Locale.US, "%.1fM", hp / 1_000_000.0)
            hp >= 1_000L -> "${hp / 1_000L}K"
            else -> hp.toString()
        }
    }
}
