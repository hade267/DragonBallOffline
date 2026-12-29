package com.dragonball.offline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dragonball.offline.R
import com.dragonball.offline.core.AutoUpdater
import com.dragonball.offline.core.ModLog
import com.dragonball.offline.model.GameDifficulty
import com.dragonball.offline.model.GameUiState
import com.dragonball.offline.model.PetType
import com.dragonball.offline.ui.theme.DragonAmber
import com.dragonball.offline.ui.theme.DragonGold
import com.dragonball.offline.ui.theme.DragonOrange
import com.dragonball.offline.ui.theme.KiCyan
import com.dragonball.offline.ui.theme.NamekEmerald

@Composable
fun ModSettingsScreen(
    state: GameUiState,
    onSetGameSpeed: (Double) -> Unit,
    onGiveDragonBalls: () -> Unit,
    onChangePet: (PetType) -> Unit,
    onTogglePetFusion: () -> Unit,
    onTogglePetMockEquip: () -> Unit,
    onGetItem: (String, String, String, String) -> Unit,
    onSetDifficulty: (GameDifficulty) -> Unit,
    onRequestUnlockCheat: () -> Unit,
    onRequestDisableCheat: () -> Unit,
    onToggleSoundMuted: () -> Unit,
    onToggleVirtualPad: () -> Unit,
    onCheckUpdate: () -> Unit,
    onOpenReleaseUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val logEntries by ModLog.entries.collectAsStateWithLifecycle()

    var itemId by remember { mutableStateOf("549") }
    var optId by remember { mutableStateOf("") }
    var param by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Safe vs Full Cheat Menu Gate
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (state.cheatUnlocked) Color(0xFF2B1C06) else Color(0xFF0A2422)
                ),
                border = BorderStroke(1.dp, if (state.cheatUnlocked) DragonAmber else NamekEmerald)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                if (state.cheatUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (state.cheatUnlocked) DragonAmber else NamekEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                if (state.cheatUnlocked) "Menu Cheat Đầy Đủ" else "Menu Cheat An Toàn",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            if (state.cheatUnlocked) "Đã mở khóa TP Boss, Ngọc Rồng và Lấy item."
                            else "Chỉ mở Tốc độ game, Boss & Mini-Boss. Chat 'xacnhancheat' để mở full.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { if (state.cheatUnlocked) onRequestDisableCheat() else onRequestUnlockCheat() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.cheatUnlocked) NamekEmerald else DragonAmber
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("toggle_cheat_mode_button")
                    ) {
                        Text(
                            if (state.cheatUnlocked) "Tắt cheat" else "Mở khóa",
                            color = Color(0xFF140D00),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Game Speed (1x - 10x) & Toggles
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Speed, contentDescription = null, tint = KiCyan, modifier = Modifier.size(18.dp))
                            Text("Tốc độ game (1x – 10x)", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(state.speedLabel, style = MaterialTheme.typography.titleMedium, color = KiCyan, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = state.speedMultiplier,
                        onValueChange = { onSetGameSpeed(it.toDouble()) },
                        valueRange = 1f..10f,
                        steps = 35,
                        modifier = Modifier.testTag("game_speed_slider")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tắt sẵn âm thanh", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = state.soundMuted, onCheckedChange = { onToggleSoundMuted() })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bật sẵn bàn phím ảo", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = state.virtualPadEnabled, onCheckedChange = { onToggleVirtualPad() })
                    }
                }
            }
        }

        // 3. Difficulty Mode Selector (Dễ / Gốc / Khó)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Chế độ chơi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GameDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = state.player.difficulty == diff,
                                onClick = { onSetDifficulty(diff) },
                                label = { Text(diff.label) },
                                modifier = Modifier.testTag("difficulty_${diff.name.lowercase()}")
                            )
                        }
                    }
                    Text(
                        state.player.difficulty.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Pet Selector (5 types + equipment & fusion warnings)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Pets, contentDescription = stringResource(R.string.cd_pet_icon), tint = DragonGold, modifier = Modifier.size(18.dp))
                        Text("Chọn đệ tử (5 loại)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "CẢNH BÁO: Hãy tháo hết đồ đệ tử ra và tách hợp thể trước khi đổi!",
                        style = MaterialTheme.typography.labelMedium,
                        color = DragonAmber
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onTogglePetFusion, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text(if (state.player.petFused) "Tách hợp thể" else "Hợp thể")
                        }
                        OutlinedButton(onClick = onTogglePetMockEquip, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text(if (state.player.petEquippedCount > 0) "Tháo đồ (${state.player.petEquippedCount})" else "Mặc thử đồ")
                        }
                    }
                    PetType.entries.forEach { pet ->
                        val selected = state.player.petType == pet
                        Surface(
                            onClick = { onChangePet(pet) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) Color(0xFF312008) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (selected) DragonAmber else Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pet_type_${pet.typeId}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(pet.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(pet.desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (selected) {
                                    Text("Đang chọn", style = MaterialTheme.typography.labelMedium, color = DragonAmber, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Dragon Balls & GetItem Form
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Inventory2, contentDescription = null, tint = DragonOrange, modifier = Modifier.size(18.dp))
                        Text("Lấy item & Ngọc Rồng", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onGiveDragonBalls,
                        colors = ButtonDefaults.buttonColors(containerColor = DragonOrange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("give_dragon_balls_button")
                    ) {
                        Text("Nhận bộ Ngọc Rồng (1–7 sao)", color = Color(0xFF1B0A00), fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = itemId,
                            onValueChange = { itemId = it.filter(Char::isDigit).take(6) },
                            label = { Text("Id Item") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("get_item_id")
                        )
                        OutlinedTextField(
                            value = qty,
                            onValueChange = { qty = it.filter(Char::isDigit).take(6) },
                            label = { Text("Số lượng") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("get_item_qty")
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = optId,
                            onValueChange = { optId = it.filter(Char::isDigit).take(6) },
                            label = { Text("ID OPTION") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("get_item_opt")
                        )
                        OutlinedTextField(
                            value = param,
                            onValueChange = { param = it.filter(Char::isDigit).take(8) },
                            label = { Text("PARAM") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("get_item_param")
                        )
                    }
                    FilledTonalButton(
                        onClick = { onGetItem(itemId, optId, param, qty) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_get_item_button")
                    ) {
                        Text("Nhận Item")
                    }
                }
            }
        }

        // 6. Auto-Updater (GitHub Releases API)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = KiCyan, modifier = Modifier.size(18.dp))
                            Text("Cập nhật GitHub Releases", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(AutoUpdater.CURRENT_VERSION, style = MaterialTheme.typography.labelMedium, color = DragonGold)
                    }
                    val res = state.releaseCheck
                    when {
                        state.isCheckingUpdate -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("Đang kiểm tra ${AutoUpdater.REPO}...")
                        }
                        res?.error != null -> Text(res.error, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        res?.hasUpdate == true -> {
                            Text("Có bản mới: ${res.latestTag}", style = MaterialTheme.typography.titleMedium, color = NamekEmerald, fontWeight = FontWeight.Bold)
                            if (res.releaseNotes.isNotBlank()) {
                                Text(res.releaseNotes, style = MaterialTheme.typography.bodyMedium)
                            }
                            Button(
                                onClick = { onOpenReleaseUrl(res.downloadUrl) },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Mở trang tải bản mới")
                            }
                        }
                        res != null -> Text("Bạn đang dùng bản mới nhất (${res.latestTag ?: AutoUpdater.CURRENT_VERSION}).", style = MaterialTheme.typography.bodyMedium, color = NamekEmerald)
                    }
                    OutlinedButton(
                        onClick = onCheckUpdate,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("check_update_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.cd_check_update), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kiểm tra cập nhật")
                    }
                }
            }
        }

        // 7. ModLog & Diagnostics (SettingsActivity replacement)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.BugReport, contentDescription = null, tint = DragonAmber, modifier = Modifier.size(18.dp))
                            Text("ModLog & Chẩn đoán (${logEntries.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { ModLog.clear() }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = stringResource(R.string.cd_clear))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { ModLog.shareLog(context) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_log_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.cd_share_log), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share Log")
                        }
                        FilledTonalButton(
                            onClick = { ModLog.copyLog(context) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_log_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = stringResource(R.string.cd_copy_log), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy Log")
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF070A12), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        logEntries.takeLast(12).forEach { line ->
                            Text(
                                line,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                color = Color(0xFFB7C5DE)
                            )
                        }
                    }
                }
            }
        }
    }
}
