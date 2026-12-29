package com.dragonball.offline.model

import com.dragonball.offline.core.ReleaseCheckResult

enum class GameDifficulty(val id: Int, val label: String, val description: String) {
    EASY(0, "Dễ", "TNSM x5, tỉ lệ rơi đồ cao, phù hợp trải nghiệm nhanh cốt truyện & săn boss."),
    ORIGINAL(1, "Gốc", "Cân bằng chuẩn Ngọc Rồng Offline 2.0.6, boss và vật phẩm đúng bản gốc."),
    HARD(2, "Khó", "Quái và boss trâu hơn, sát thương cao, thử thách leo sức mạnh chân chính.")
}

enum class PetType(val typeId: Int, val label: String, val forcedGender: Int?, val desc: String) {
    NORMAL(0, "Đệ tử thường", null, "Cùng hành tinh với sư phụ"),
    MABU(1, "Mabư", null, "Sát thương & chỉ số vượt trội"),
    UUB(2, "Uub", 0, "Trái Đất • Kỹ năng tốc biến"),
    KID_BEER(3, "Kid Beer", 2, "Xayda • Sức mạnh hủy diệt"),
    KID_JIREN(4, "Kid Jiren", 1, "Namếc • Phòng thủ kiên cố")
}

data class MapDef(
    val id: Int,
    val name: String,
    val region: String,
    val npcHint: String = "",
    val hasCustomOverlay: Boolean = false
)

data class ItemOption(
    val optionId: Int,
    val param: Int
) {
    fun describe(): String = when (optionId) {
        8 -> "Hút $param% HP/KI xung quanh mỗi 5s (Xên)"
        24 -> "Trọng lực làm chậm xung quanh (Mabư)"
        25 -> "Tàng hình mỗi 5s trong 2.5s (Mabư)"
        26 -> "Hóa đá xung quanh mỗi 30s (Mabư)"
        50 -> "Sức đánh +$param%"
        77 -> "HP +$param%"
        103 -> "KI +$param%"
        94 -> "Giáp +$param%"
        5 -> "Sát thương chí mạng +$param%"
        93 -> "HSD $param ngày"
        106 -> "Không ảnh hưởng bởi lạnh"
        107 -> "$param sao pha lê"
        154 -> "Không thể bán lại"
        else -> "Option #$optionId: $param"
    }
}

data class InventoryItem(
    val id: Int,
    val name: String,
    val qty: Int,
    val options: List<ItemOption> = emptyList(),
    val category: String = "Vật phẩm"
)

data class OsinShopItem(
    val itemId: Int,
    val iconId: Int,
    val name: String,
    val buffDesc: String,
    val isGem: Boolean,
    val cost: Long,
    val durationSec: Int,
    val bonusType: BuffBonusType,
    val bonusPct: Int,
    val isCake: Boolean = false
)

enum class BuffBonusType { ATK_PCT, CRIT_PCT, HP_PCT, ALL_CAKE_PCT }

data class ActiveBuff(
    val itemId: Int,
    val name: String,
    val remainingSec: Int,
    val totalSec: Int,
    val bonusType: BuffBonusType,
    val bonusPct: Int
)

enum class BossCategory { WORLD, MINI }

data class BossModel(
    val key: String,
    val name: String,
    val category: BossCategory,
    val order: Int,
    val mapId: Int,
    val mapName: String,
    val hp: Long,
    val maxHp: Long,
    val dmg: Int,
    val form: Int = 1,
    val maxForms: Int = 1,
    val alive: Boolean = true,
    val respawnRemainingSec: Int = 0,
    val quotes: List<String> = emptyList(),
    val dropSummary: String = "",
    val isMabu12h: Boolean = false,
    val xPos: Float = 0.72f
)

data class BotActor(
    val botId: Int,
    val name: String,
    val role: String,
    val x: Float,
    val facingRight: Boolean,
    val hpPct: Float,
    val chatBubble: String? = null,
    val chatTimerSec: Int = 0,
    val isStoned: Boolean = false,
    val isSlowed: Boolean = false,
    val isBlinded: Boolean = false,
    val isBlackFlag: Boolean = false,
    val respawnSec: Int = 0,
    val power: Long = 25_000_000_000L
)

data class DuelInvite(
    val botId: Int,
    val botName: String,
    val secondsLeft: Int
)

data class ActiveDuel(
    val botId: Int,
    val botName: String,
    val botHp: Long,
    val botMaxHp: Long,
    val playerHitCount: Int = 0
)

data class CostumeRuntimeState(
    val xenActivePct: Int = 0,
    val mabuSlowActive: Boolean = false,
    val mabuInvisActive: Boolean = false,
    val isCurrentlyInvisible: Boolean = false,
    val invisCooldownSec: Int = 0,
    val mabuStoneActive: Boolean = false,
    val stoneCooldownSec: Int = 0,
    val stoneHoldSec: Int = 0,
    val playerStonedByMabu12h: Boolean = false,
    val playerSlowedByMabu12h: Boolean = false,
    val mabu12hInvis: Boolean = false
)

data class ChatEntry(
    val sender: String,
    val text: String,
    val isSystem: Boolean = false,
    val timestamp: String = ""
)

data class LtnGameState(
    val kbbBetGold: Long = 10_000_000L,
    val lastChoice: Int = -1,
    val repeatCount: Int = 0,
    val kbbMessage: String = "Chọn mức vàng cược và ra Kéo, Búa hoặc Bao!",
    val luckyNumMessage: String = "Chọn 1 số từ 0 đến 99 (10 ngọc). Trúng nhận +500 ngọc!",
    val chonAiDayMessage: String = "Quay thưởng ngẫu nhiên 50/50 bằng Vàng (10Tr) hoặc Ngọc (10)."
)

data class PlayerState(
    val name: String = "Songoku",
    val power: Long = 45_000_000_000L,
    val gold: Long = 1_500_000_000L,
    val gem: Int = 500,
    val baseHp: Int = 250_000,
    val baseKi: Int = 220_000,
    val baseDmg: Int = 3_500_000,
    val baseCrit: Int = 18,
    val currentHp: Long = 250_000L,
    val currentKi: Long = 220_000L,
    val currentMapId: Int = 179,
    val xPos: Float = 0.24f,
    val facingRight: Boolean = true,
    val difficulty: GameDifficulty = GameDifficulty.ORIGINAL,
    val petType: PetType = PetType.NORMAL,
    val petEquippedCount: Int = 0,
    val petFused: Boolean = false,
    val equippedCostumeName: String = "Chưa mặc cải trang",
    val equippedCostumeId: Int = -1,
    val equippedCostumeOpts: List<ItemOption> = emptyList(),
    val thienSuEquipped: Boolean = false,
    val playerChatBubble: String? = null
)

data class GameUiState(
    val player: PlayerState = PlayerState(),
    val effectiveMaxHp: Long = 250_000L,
    val effectiveMaxKi: Long = 220_000L,
    val effectiveDmg: Long = 3_500_000L,
    val effectiveCrit: Int = 18,
    val speedQuarterUnits: Int = 4, // 4 = 1x, 40 = 10x
    val cheatUnlocked: Boolean = false,
    val dhvtLastRegMs: Long = 0L,
    val soundMuted: Boolean = true,
    val virtualPadEnabled: Boolean = true,
    val inventory: List<InventoryItem> = emptyList(),
    val activeBuffs: List<ActiveBuff> = emptyList(),
    val bosses: List<BossModel> = emptyList(),
    val focusedBossKey: String? = null,
    val bots: List<BotActor> = emptyList(),
    val duelInvite: DuelInvite? = null,
    val activeDuel: ActiveDuel? = null,
    val costumeState: CostumeRuntimeState = CostumeRuntimeState(),
    val ltnState: LtnGameState = LtnGameState(),
    val chatFeed: List<ChatEntry> = emptyList(),
    val dropNotifications: List<String> = emptyList(),
    val latestPopup: String? = null,
    val showDisableCheatDialog: Boolean = false,
    val showUnlockCheatDialog: Boolean = false,
    val showPetWarning: Boolean = false,
    val pendingAttackFlash: Long = 0L,
    val tdhsFlashTick: Long = 0L,
    val releaseCheck: ReleaseCheckResult? = null,
    val isCheckingUpdate: Boolean = false
) {
    val speedMultiplier: Float get() = speedQuarterUnits / 4f
    val speedLabel: String get() = if (speedQuarterUnits % 4 == 0) "x${speedQuarterUnits / 4}" else "x${speedQuarterUnits / 4f}"
}
