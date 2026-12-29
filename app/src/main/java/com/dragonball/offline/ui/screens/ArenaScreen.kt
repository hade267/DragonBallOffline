package com.dragonball.offline.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dragonball.offline.R
import com.dragonball.offline.data.GameCatalog
import com.dragonball.offline.model.ActiveBuff
import com.dragonball.offline.model.BossModel
import com.dragonball.offline.model.BotActor
import com.dragonball.offline.model.GameUiState
import com.dragonball.offline.ui.MainViewModel
import com.dragonball.offline.ui.theme.BossCrimson
import com.dragonball.offline.ui.theme.DragonAmber
import com.dragonball.offline.ui.theme.DragonGold
import com.dragonball.offline.ui.theme.DragonOrange
import com.dragonball.offline.ui.theme.KiCyan
import com.dragonball.offline.ui.theme.NamekEmerald
import com.dragonball.offline.ui.theme.ScouterBlue
import com.dragonball.offline.ui.theme.SuperViolet

@Composable
fun ArenaScreen(
    state: GameUiState,
    onMovePlayer: (Float) -> Unit,
    onFocusBoss: () -> Unit,
    onAttack: () -> Unit,
    onCastTdhs: () -> Unit,
    onSendChat: (String) -> Unit,
    onAcceptDuel: () -> Unit,
    onDeclineDuel: () -> Unit,
    onUseBuff: (Int) -> Unit,
    onNavigateBoss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentMap = remember(state.player.currentMapId) {
        GameCatalog.maps.find { it.id == state.player.currentMapId }
    }
    val mapName = currentMap?.name ?: "Map ${state.player.currentMapId}"

    val overlayLayers = remember {
        try {
            val names = listOf("bg/b204.png", "bg/b203.png", "bg/b202.png", "bg/b201.png", "bg/b200.png")
            names.mapNotNull { path ->
                context.assets.open(path).use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }
    val tileSheet: ImageBitmap? = remember {
        try {
            context.assets.open("tiles/33.png").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        } catch (_: Throwable) {
            null
        }
    }

    val liveBossesHere = remember(state.bosses, state.player.currentMapId) {
        state.bosses.filter { it.mapId == state.player.currentMapId && it.alive }
    }
    val focusedBoss = remember(liveBossesHere, state.focusedBossKey) {
        liveBossesHere.find { it.key == state.focusedBossKey } ?: liveBossesHere.firstOrNull()
    }

    var chatInput by remember { mutableStateOf("") }
    var attackFlashActive by remember { mutableStateOf(false) }
    var tdhsFlashActive by remember { mutableStateOf(false) }

    LaunchedEffect(state.pendingAttackFlash) {
        if (state.pendingAttackFlash > 0L) {
            attackFlashActive = true
            kotlinx.coroutines.delay(140)
            attackFlashActive = false
        }
    }
    LaunchedEffect(state.tdhsFlashTick) {
        if (state.tdhsFlashTick > 0L) {
            tdhsFlashActive = true
            kotlinx.coroutines.delay(240)
            tdhsFlashActive = false
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Compact Player HUD Strip
        item {
            PlayerHudBar(state = state, mapName = mapName, onNavigateBoss = onNavigateBoss)
        }

        // 2. Active Buff Countdown Chips (Osin Meals & Cakes)
        if (state.activeBuffs.isNotEmpty()) {
            item {
                ActiveBuffStrip(buffs = state.activeBuffs)
            }
        }

        // 3. Interactive Map Stage (with real apk_overlay Map 179 parallax artwork)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    ArenaCanvas(
                        mapId = state.player.currentMapId,
                        hasCustomOverlay = currentMap?.hasCustomOverlay == true,
                        overlayLayers = overlayLayers,
                        tileSheet = tileSheet,
                        playerX = state.player.xPos,
                        playerFacingRight = state.player.facingRight,
                        playerInvisible = state.costumeState.isCurrentlyInvisible,
                        playerStoned = state.costumeState.playerStonedByMabu12h,
                        bots = state.bots,
                        focusedBoss = focusedBoss,
                        attackFlash = attackFlashActive,
                        tdhsFlash = tdhsFlashActive,
                        activeDuel = state.activeDuel != null,
                        mabu12hInvis = state.costumeState.mabu12hInvis,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top-left map pill & NPC hint
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = Color(0xCC0B0F1A),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, DragonAmber.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Map,
                                    contentDescription = null,
                                    tint = DragonAmber,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    "M${state.player.currentMapId} • $mapName",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (currentMap?.hasCustomOverlay == true) {
                            Surface(
                                color = Color(0xBB163B36),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "Overlay gốc apk_overlay/x3",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KiCyan,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Top-right costume effect indicators
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (state.costumeState.isCurrentlyInvisible) {
                            StatusBadge("Tàng hình", KiCyan, Icons.Filled.VisibilityOff)
                        }
                        if (state.costumeState.playerStonedByMabu12h) {
                            StatusBadge("Bị hóa đá!", BossCrimson, Icons.Filled.Shield)
                        }
                        if (state.costumeState.stoneHoldSec > 0) {
                            StatusBadge("Hóa đá địch ${state.costumeState.stoneHoldSec}s", SuperViolet, Icons.Filled.AutoAwesome)
                        }
                        if (state.costumeState.xenActivePct > 0) {
                            StatusBadge("Xên hút ${state.costumeState.xenActivePct}%", NamekEmerald, Icons.Filled.Bolt)
                        }
                    }

                    // Floating speech bubbles overlay
                    state.player.playerChatBubble?.let { msg ->
                        Surface(
                            color = Color(0xEEFFF8E1),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 16.dp, bottom = 78.dp)
                        ) {
                            Text(
                                msg,
                                color = Color(0xFF1A1A1A),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Bottom drop banner
                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.dropNotifications.isNotEmpty(),
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Surface(
                            color = Color(0xE62E1900),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, DragonGold)
                        ) {
                            Text(
                                state.dropNotifications.joinToString(" • "),
                                color = DragonGold,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Focus Boss floating button (mirrors native paintFocusBossNative)
                    Surface(
                        onClick = onFocusBoss,
                        shape = CircleShape,
                        color = if (focusedBoss != null) BossCrimson else Color(0xCC1E2842),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .size(48.dp)
                            .testTag("focus_boss_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.CenterFocusStrong,
                                contentDescription = stringResource(R.string.cd_focus_boss),
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Focused Target / Active Duel Panel
        item {
            val duel = state.activeDuel
            if (duel != null) {
                ActiveDuelCard(
                    botName = duel.botName,
                    botHp = duel.botHp,
                    botMaxHp = duel.botMaxHp,
                    onAttack = onAttack
                )
            } else if (focusedBoss != null) {
                FocusedBossCard(boss = focusedBoss, onAttack = onAttack)
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Không có boss sống tại $mapName", style = MaterialTheme.typography.titleMedium)
                            Text(
                                currentMap?.npcHint?.ifBlank { "Gõ 'm179' gặp Boss Baby hoặc mở tab Boss." } ?: "Mở tab Boss để theo dõi lịch hồi sinh.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = onNavigateBoss,
                            modifier = Modifier.testTag("goto_boss_tab_button")
                        ) {
                            Text("Xem Boss")
                        }
                    }
                }
            }
        }

        // 5. SmartBotAI Duel Invite Popup
        state.duelInvite?.let { invite ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF281D0D)),
                    border = BorderStroke(1.dp, DragonAmber)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = DragonAmber, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${invite.botName} muốn thách đấu PK!", style = MaterialTheme.typography.titleMedium, color = DragonGold)
                            Text("Tự hủy sau ${invite.secondsLeft}s", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(
                            onClick = onDeclineDuel,
                            modifier = Modifier.testTag("decline_duel_button")
                        ) {
                            Text("Bỏ qua")
                        }
                        Button(
                            onClick = onAcceptDuel,
                            modifier = Modifier.testTag("accept_duel_button")
                        ) {
                            Text("Đồng ý")
                        }
                    }
                }
            }
        }

        // 6. Virtual Pad & Combat Action Bar
        if (state.virtualPadEnabled) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { onMovePlayer(-0.08f) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("move_left_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Sang trái", tint = Color.White)
                        }
                    }
                    Surface(
                        onClick = { onMovePlayer(0.08f) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("move_right_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Sang phải", tint = Color.White)
                        }
                    }
                    Button(
                        onClick = onAttack,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("attack_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = DragonOrange)
                    ) {
                        Icon(Icons.Filled.FlashOn, contentDescription = stringResource(R.string.cd_attack), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Tấn công", fontWeight = FontWeight.Bold)
                    }
                    FilledTonalButton(
                        onClick = onCastTdhs,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("tdhs_button")
                    ) {
                        Icon(Icons.Filled.WbSunny, contentDescription = stringResource(R.string.cd_skill_tdhs), tint = DragonGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("TDHS")
                    }
                }
            }
        }

        // 7. Quick Chat Commands & Text Input Bar
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Lệnh chat nhanh (TextBox mod)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("cheat", "cheat2", "cheat5", "m5", "m154", "m163", "m179", "pk", "xacnhancheat").forEach { cmd ->
                            Surface(
                                onClick = { onSendChat(cmd) },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("quick_cmd_$cmd")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        cmd,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (cmd == "xacnhancheat") DragonAmber else KiCyan
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            placeholder = { Text("VD: m5, cheat3, pk, xacnhancheat") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = {
                                if (chatInput.isNotBlank()) {
                                    onSendChat(chatInput)
                                    chatInput = ""
                                }
                            }),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_command_input")
                        )
                        IconButton(
                            onClick = {
                                if (chatInput.isNotBlank()) {
                                    onSendChat(chatInput)
                                    chatInput = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(DragonOrange)
                                .testTag("send_chat_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = stringResource(R.string.cd_send_chat),
                                tint = Color(0xFF1B0A00)
                            )
                        }
                    }
                }
            }
        }

        // 8. Live Chat / Boss Quote Feed
        items(state.chatFeed.takeLast(8).reversed()) { entry ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    entry.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "${entry.sender}:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (entry.isSystem) KiCyan else DragonGold
                )
                Text(
                    entry.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PlayerHudBar(
    state: GameUiState,
    mapName: String,
    onNavigateBoss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "${state.player.name} • SM ${MainViewModel.formatShort(state.player.power)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${state.player.difficulty.label} • ${state.player.petType.label} • ${state.player.equippedCostumeName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (state.cheatUnlocked) Color(0xFF3A1F00) else Color(0xFF0A2E2A),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                if (state.cheatUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (state.cheatUnlocked) DragonAmber else NamekEmerald,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                if (state.cheatUnlocked) "FULL" else "AN TOÀN",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.cheatUnlocked) DragonAmber else NamekEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Filled.Speed, contentDescription = null, tint = KiCyan, modifier = Modifier.size(12.dp))
                            Text(state.speedLabel, style = MaterialTheme.typography.labelSmall, color = KiCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // HP & KI Bars
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBar(
                    label = "HP ${MainViewModel.formatShort(state.player.currentHp)}/${MainViewModel.formatShort(state.effectiveMaxHp)}",
                    progress = (state.player.currentHp.toFloat() / state.effectiveMaxHp.coerceAtLeast(1L)).coerceIn(0f, 1f),
                    color = BossCrimson,
                    modifier = Modifier.weight(1f)
                )
                StatBar(
                    label = "KI ${MainViewModel.formatShort(state.player.currentKi)}/${MainViewModel.formatShort(state.effectiveMaxKi)}",
                    progress = (state.player.currentKi.toFloat() / state.effectiveMaxKi.coerceAtLeast(1L)).coerceIn(0f, 1f),
                    color = ScouterBlue,
                    modifier = Modifier.weight(1f)
                )
            }

            // Gold, Gem, DMG, Crit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Vàng: ${MainViewModel.formatGold(state.player.gold)}", style = MaterialTheme.typography.labelMedium, color = DragonGold, fontWeight = FontWeight.Bold)
                Text("Ngọc: ${state.player.gem}", style = MaterialTheme.typography.labelMedium, color = NamekEmerald, fontWeight = FontWeight.Bold)
                Text("SĐ: ${MainViewModel.formatShort(state.effectiveDmg)}", style = MaterialTheme.typography.labelMedium, color = DragonOrange)
                Text("CM: ${state.effectiveCrit}%", style = MaterialTheme.typography.labelMedium, color = SuperViolet)
            }
        }
    }
}

@Composable
private fun StatBar(label: String, progress: Float, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            trackColor = Color(0xFF1F2840),
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}

@Composable
private fun ActiveBuffStrip(buffs: List<ActiveBuff>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        buffs.forEach { buff ->
            val mins = buff.remainingSec / 60
            val secs = buff.remainingSec % 60
            Surface(
                color = Color(0xFF1D2940),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, KiCyan.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Timer, contentDescription = stringResource(R.string.cd_buff_timer), tint = KiCyan, modifier = Modifier.size(13.dp))
                    Text(
                        "${buff.name} • ${mins}p${secs.toString().padStart(2, '0')}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(text: String, color: Color, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        color = Color(0xCC0B0F1A),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FocusedBossCard(boss: BossModel, onAttack: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF21131B)),
        border = BorderStroke(1.dp, BossCrimson.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (boss.maxForms > 1) "${boss.name} (Dạng ${boss.form}/${boss.maxForms})" else boss.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(boss.dropSummary, style = MaterialTheme.typography.labelMedium, color = DragonGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    "${MainViewModel.formatShort(boss.hp)} / ${MainViewModel.formatShort(boss.maxHp)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = BossCrimson,
                    fontWeight = FontWeight.Bold
                )
            }
            LinearProgressIndicator(
                progress = { (boss.hp.toFloat() / boss.maxHp.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                color = BossCrimson,
                trackColor = Color(0xFF3A1A22),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
private fun ActiveDuelCard(botName: String, botHp: Long, botMaxHp: Long, onAttack: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF291D0A)),
        border = BorderStroke(1.dp, DragonAmber)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("PK Solo: $botName", style = MaterialTheme.typography.titleMedium, color = DragonGold, fontWeight = FontWeight.Bold)
                Text("${MainViewModel.formatShort(botHp)} / ${MainViewModel.formatShort(botMaxHp)}", style = MaterialTheme.typography.labelMedium, color = DragonAmber)
            }
            LinearProgressIndicator(
                progress = { (botHp.toFloat() / botMaxHp.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                color = DragonAmber,
                trackColor = Color(0xFF3D2E10),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
private fun ArenaCanvas(
    mapId: Int,
    hasCustomOverlay: Boolean,
    overlayLayers: List<ImageBitmap>,
    tileSheet: ImageBitmap?,
    playerX: Float,
    playerFacingRight: Boolean,
    playerInvisible: Boolean,
    playerStoned: Boolean,
    bots: List<BotActor>,
    focusedBoss: BossModel?,
    attackFlash: Boolean,
    tdhsFlash: Boolean,
    activeDuel: Boolean,
    mabu12hInvis: Boolean,
    modifier: Modifier = Modifier
) {
    val skyColors = remember(mapId) {
        when (mapId) {
            179 -> listOf(Color(0xFF0E1428), Color(0xFF1F2A4D), Color(0xFF2F243D))
            163 -> listOf(Color(0xFF1B3A4B), Color(0xFF3A7CA5), Color(0xFF81C3D7))
            155 -> listOf(Color(0xFF1A0E24), Color(0xFF3B1A33), Color(0xFF5E2525))
            154 -> listOf(Color(0xFF120B2B), Color(0xFF311B5B), Color(0xFF6B3E8C))
            5 -> listOf(Color(0xFF0F3D5E), Color(0xFF1D7898), Color(0xFF62C3D8))
            else -> listOf(Color(0xFF0F1B33), Color(0xFF1F3B61), Color(0xFF315A7D))
        }
    }
    val groundColor = remember(mapId) {
        when (mapId) {
            179 -> Color(0xFF232C3F)
            163 -> Color(0xFF355C45)
            155 -> Color(0xFF42282B)
            154 -> Color(0xFF4B3D6B)
            5 -> Color(0xFFD6B97D)
            else -> Color(0xFF2C4A3A)
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val groundY = h * 0.78f

        // Sky gradient
        drawRect(brush = Brush.verticalGradient(skyColors))

        // Real Map 179 parallax overlay PNGs from apk_overlay/x3/bg/
        if (hasCustomOverlay && overlayLayers.isNotEmpty()) {
            overlayLayers.forEachIndexed { idx, img ->
                val layerHeight = (h * (0.35f + idx * 0.1f)).toInt().coerceAtMost(h.toInt())
                val offsetY = (groundY - layerHeight * 0.85f).toInt().coerceAtLeast(0)
                drawImage(
                    image = img,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(img.width, img.height),
                    dstOffset = IntOffset(0, offsetY),
                    dstSize = IntSize(w.toInt(), layerHeight),
                    alpha = 0.5f + idx * 0.08f
                )
            }
        } else {
            // Stylized distant mountains for other planets
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = h * 0.22f,
                center = Offset(w * 0.82f, h * 0.22f)
            )
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.18f),
                topLeft = Offset(0f, groundY - 40f),
                size = Size(w * 0.35f, 45f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.22f),
                topLeft = Offset(w * 0.62f, groundY - 56f),
                size = Size(w * 0.38f, 60f),
                cornerRadius = CornerRadius(24f, 24f)
            )
        }

        // Ground deck (using top tile strip from tiles/33.png on Map 179 if loaded)
        drawRect(
            color = groundColor,
            topLeft = Offset(0f, groundY),
            size = Size(w, h - groundY)
        )
        if (hasCustomOverlay && tileSheet != null) {
            val tileSize = (h - groundY).toInt().coerceAtLeast(24)
            var tx = 0
            val srcH = minOf(tileSheet.width, tileSheet.height)
            while (tx < w.toInt()) {
                drawImage(
                    image = tileSheet,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(tileSheet.width, srcH),
                    dstOffset = IntOffset(tx, groundY.toInt()),
                    dstSize = IntSize(tileSize, tileSize),
                    alpha = 0.85f
                )
                tx += tileSize
            }
        } else {
            drawLine(
                color = Color.White.copy(alpha = 0.2f),
                start = Offset(0f, groundY),
                end = Offset(w, groundY),
                strokeWidth = 3f
            )
        }

        // Bots
        bots.filter { it.respawnSec == 0 }.forEach { bot ->
            val bx = w * bot.x
            val by = groundY
            val bodyColor = when {
                bot.isStoned -> Color(0xFF9CA3AF)
                bot.isBlinded -> Color(0xFFFEF08A)
                bot.isBlackFlag -> Color(0xFF1F2937)
                bot.isSlowed -> Color(0xFF818CF8)
                else -> ScouterBlue
            }
            // Shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.35f),
                topLeft = Offset(bx - 16f, by - 6f),
                size = Size(32f, 10f)
            )
            // Body & head
            drawRoundRect(
                color = bodyColor,
                topLeft = Offset(bx - 11f, by - 40f),
                size = Size(22f, 34f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawCircle(
                color = if (bot.isStoned) Color(0xFF6B7280) else Color(0xFFFCD34D),
                radius = 9f,
                center = Offset(bx, by - 48f)
            )
            if (bot.isBlackFlag) {
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(bx + 10f, by - 62f),
                    size = Size(12f, 8f)
                )
            }
        }

        // Player Avatar
        val px = w * playerX
        val py = groundY
        val pAlpha = if (playerInvisible) 0.35f else 1f
        // Aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(DragonOrange.copy(alpha = 0.45f * pAlpha), Color.Transparent),
                center = Offset(px, py - 30f),
                radius = 48f
            ),
            radius = 48f,
            center = Offset(px, py - 30f)
        )
        drawOval(
            color = Color.Black.copy(alpha = 0.4f),
            topLeft = Offset(px - 18f, py - 6f),
            size = Size(36f, 11f)
        )
        drawRoundRect(
            color = (if (playerStoned) Color(0xFF9CA3AF) else DragonOrange).copy(alpha = pAlpha),
            topLeft = Offset(px - 13f, py - 46f),
            size = Size(26f, 40f),
            cornerRadius = CornerRadius(9f, 9f)
        )
        drawCircle(
            color = (if (playerStoned) Color(0xFF6B7280) else Color(0xFFFDE68A)).copy(alpha = pAlpha),
            radius = 11f,
            center = Offset(px, py - 55f)
        )
        // Hair spikes
        drawRoundRect(
            color = Color(0xFF111827).copy(alpha = pAlpha),
            topLeft = Offset(px - 13f, py - 70f),
            size = Size(26f, 11f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Focused Boss
        if (focusedBoss != null) {
            val bossX = w * focusedBoss.xPos
            val bossY = groundY
            val bAlpha = if (focusedBoss.isMabu12h && mabu12hInvis) 0.32f else 1f
            val auraColor = when (focusedBoss.key) {
                "baby" -> when (focusedBoss.form) {
                    1 -> Color(0xFFA855F7)
                    2 -> Color(0xFFEF4444)
                    else -> Color(0xFFFFD166)
                }
                "chilled" -> Color(0xFF38BDF8)
                else -> BossCrimson
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraColor.copy(alpha = 0.5f * bAlpha), Color.Transparent),
                    center = Offset(bossX, bossY - 40f),
                    radius = 68f
                ),
                radius = 68f,
                center = Offset(bossX, bossY - 40f)
            )
            // Focus reticle
            drawCircle(
                color = BossCrimson.copy(alpha = 0.8f),
                radius = 44f,
                center = Offset(bossX, bossY - 42f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
            // Boss silhouette
            val bHeight = if (focusedBoss.key == "baby" && focusedBoss.form == 3) 76f else 56f
            drawRoundRect(
                color = auraColor.copy(alpha = bAlpha),
                topLeft = Offset(bossX - 18f, bossY - bHeight),
                size = Size(36f, bHeight - 4f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawCircle(
                color = Color(0xFFF3F4F6).copy(alpha = bAlpha),
                radius = 15f,
                center = Offset(bossX, bossY - bHeight - 10f)
            )

            // Attack beam flash
            if (attackFlash) {
                drawLine(
                    color = DragonGold,
                    start = Offset(px + (if (playerFacingRight) 18f else -18f), py - 34f),
                    end = Offset(bossX, bossY - 36f),
                    strokeWidth = 10f
                )
                drawCircle(
                    color = Color.White,
                    radius = 24f,
                    center = Offset(bossX, bossY - 36f)
                )
            }
        } else if (attackFlash && activeDuel) {
            drawCircle(
                color = DragonAmber.copy(alpha = 0.6f),
                radius = 40f,
                center = Offset(w * 0.55f, groundY - 36f)
            )
        }

        // Thái Dương Hạ San flash overlay
        if (tdhsFlash) {
            drawRect(color = Color(0xCCFFF9C4))
        }
    }
}
