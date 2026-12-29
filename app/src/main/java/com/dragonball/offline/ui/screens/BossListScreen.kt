package com.dragonball.offline.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dragonball.offline.R
import com.dragonball.offline.model.BossCategory
import com.dragonball.offline.model.BossModel
import com.dragonball.offline.model.GameUiState
import com.dragonball.offline.ui.MainViewModel
import com.dragonball.offline.ui.theme.BossCrimson
import com.dragonball.offline.ui.theme.DragonAmber
import com.dragonball.offline.ui.theme.DragonGold
import com.dragonball.offline.ui.theme.DragonOrange
import com.dragonball.offline.ui.theme.NamekEmerald

@Composable
fun BossListScreen(
    state: GameUiState,
    onTeleportToBoss: (BossModel) -> Unit,
    onOpenMap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(BossCategory.WORLD) }
    val filteredBosses = remember(state.bosses, selectedCategory) {
        state.bosses.filter { it.category == selectedCategory }.sortedBy { it.order }
    }
    val aliveCount = remember(filteredBosses) { filteredBosses.count { it.alive } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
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
                        Text("Danh sách Boss & Mini-Boss", style = MaterialTheme.typography.titleLarge)
                        Surface(
                            color = if (state.cheatUnlocked) Color(0xFF3A1F00) else Color(0xFF0A2E2A),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                if (state.cheatUnlocked) "TP: Mở khóa" else "TP: Khóa (An toàn)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.cheatUnlocked) DragonAmber else NamekEmerald,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        "Boss xuất hiện 1–5 phút, hồi sinh sau 10 phút khi bị tiêu diệt. Đang sống: $aliveCount/${filteredBosses.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedCategory == BossCategory.WORLD,
                            onClick = { selectedCategory = BossCategory.WORLD },
                            label = { Text("Boss Thế giới (${state.bosses.count { it.category == BossCategory.WORLD }})") },
                            leadingIcon = { Icon(Icons.Filled.Whatshot, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("filter_world_boss")
                        )
                        FilterChip(
                            selected = selectedCategory == BossCategory.MINI,
                            onClick = { selectedCategory = BossCategory.MINI },
                            label = { Text("Mini-Boss (${state.bosses.count { it.category == BossCategory.MINI }})") },
                            leadingIcon = { Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("filter_mini_boss")
                        )
                    }
                }
            }
        }

        items(filteredBosses, key = { it.key }) { boss ->
            BossRowCard(
                boss = boss,
                cheatUnlocked = state.cheatUnlocked,
                onTeleportToBoss = { onTeleportToBoss(boss) },
                onOpenMap = { onOpenMap(boss.mapId) }
            )
        }
    }
}

@Composable
private fun BossRowCard(
    boss: BossModel,
    cheatUnlocked: Boolean,
    onTeleportToBoss: () -> Unit,
    onOpenMap: () -> Unit
) {
    val hpProgress = (boss.hp.toFloat() / boss.maxHp.coerceAtLeast(1L)).coerceIn(0f, 1f)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (boss.key == "baby" || boss.key == "chilled") Color(0xFF1D1830)
            else MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(
            1.dp,
            if (boss.alive) {
                if (boss.key == "baby") DragonAmber.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (boss.maxForms > 1) "${boss.name} (${boss.form}/${boss.maxForms})" else boss.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = if (boss.alive) Color(0xFF0A2E2A) else Color(0xFF33181C),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                if (boss.alive) "SỐNG" else "HỒI SINH",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (boss.alive) NamekEmerald else BossCrimson,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        "Map ${boss.mapId}: ${boss.mapName} • SĐ ${MainViewModel.formatShort(boss.dmg.toLong())}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (boss.alive) {
                    Button(
                        onClick = { if (cheatUnlocked) onTeleportToBoss() else onOpenMap() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (cheatUnlocked) DragonOrange else MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("boss_tp_${boss.key}")
                    ) {
                        Icon(
                            if (cheatUnlocked) Icons.Filled.MyLocation else Icons.Filled.Lock,
                            contentDescription = stringResource(R.string.cd_teleport),
                            tint = if (cheatUnlocked) Color(0xFF1B0A00) else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (cheatUnlocked) "TP Boss" else "Tới map",
                            color = if (cheatUnlocked) Color(0xFF1B0A00) else Color.White,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, tint = DragonAmber, modifier = Modifier.size(14.dp))
                            val m = boss.respawnRemainingSec / 60
                            val s = boss.respawnRemainingSec % 60
                            Text("${m}p${s.toString().padStart(2, '0')}s", style = MaterialTheme.typography.labelMedium, color = DragonAmber)
                        }
                    }
                }
            }

            if (boss.alive) {
                LinearProgressIndicator(
                    progress = { hpProgress },
                    color = if (boss.key == "baby") DragonAmber else BossCrimson,
                    trackColor = Color(0xFF281A24),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    boss.dropSummary,
                    style = MaterialTheme.typography.labelMedium,
                    color = DragonGold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "HP ${MainViewModel.formatShort(boss.hp)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
