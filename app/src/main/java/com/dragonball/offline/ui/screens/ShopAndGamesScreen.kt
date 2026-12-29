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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dragonball.offline.data.GameCatalog
import com.dragonball.offline.model.GameUiState
import com.dragonball.offline.model.InventoryItem
import com.dragonball.offline.model.OsinShopItem
import com.dragonball.offline.ui.MainViewModel
import com.dragonball.offline.ui.theme.DragonAmber
import com.dragonball.offline.ui.theme.DragonGold
import com.dragonball.offline.ui.theme.DragonOrange
import com.dragonball.offline.ui.theme.KiCyan
import com.dragonball.offline.ui.theme.NamekEmerald

@Composable
fun ShopAndGamesScreen(
    state: GameUiState,
    onBuyItem: (Int, Boolean) -> Unit,
    onUseBuffItem: (Int) -> Unit,
    onEquipCostume: (InventoryItem) -> Unit,
    onToggleThienSu: (Boolean) -> Unit,
    onRegisterDhvt: () -> Unit,
    onSetKbbBet: (Long) -> Unit,
    onPlayKbb: (Int) -> Unit,
    onPlayLuckyNum: (String) -> Unit,
    onPlayChonAiDay: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var luckyInput by remember { mutableStateOf("") }
    val consumableIds = remember { (GameCatalog.osinShopItems + GameCatalog.kyGuiV2Items).map { it.itemId }.toSet() }
    val costumes = remember(state.inventory) { state.inventory.filter { it.category == "Cải trang" } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Wallet banner
        item {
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
                    Column {
                        Text("Cửa hàng & Mini-Game", style = MaterialTheme.typography.titleLarge)
                        Text("Shop Ôsin • Ký gửi cấp 2 • Lý Tiểu Nương", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(MainViewModel.formatGold(state.player.gold), style = MaterialTheme.typography.titleMedium, color = DragonGold, fontWeight = FontWeight.Bold)
                        Text("${state.player.gem} ngọc xanh", style = MaterialTheme.typography.labelMedium, color = NamekEmerald, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Shop Ôsin (Map 154)
        item {
            SectionHeader("Shop Ôsin (Hành tinh Bill • Map 154)", Icons.Filled.Restaurant, DragonAmber)
        }
        items(GameCatalog.osinShopItems, key = { it.itemId }) { item ->
            val ownedQty = state.inventory.find { it.id == item.itemId }?.qty ?: 0
            ShopItemCard(
                item = item,
                ownedQty = ownedQty,
                onBuy = { onBuyItem(item.itemId, false) },
                onUse = { onUseBuffItem(item.itemId) }
            )
        }

        // Ký gửi cấp 2 (Bánh tét & Bánh chưng)
        item {
            SectionHeader("Ký gửi cấp 2 (Bánh tét • Bánh chưng 45p)", Icons.Filled.ShoppingBag, KiCyan)
        }
        items(GameCatalog.kyGuiV2Items, key = { it.itemId }) { item ->
            val ownedQty = state.inventory.find { it.id == item.itemId }?.qty ?: 0
            ShopItemCard(
                item = item,
                ownedQty = ownedQty,
                onBuy = { onBuyItem(item.itemId, true) },
                onUse = { onUseBuffItem(item.itemId) }
            )
        }

        // Costume Equip Quick Panel (Xên / Mabư / Baby / Chill)
        if (costumes.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader("Cải trang & Hiệu ứng (Xên / Mabư)", Icons.Filled.AutoAwesome, DragonOrange)
                        costumes.forEach { ct ->
                            val isEquipped = state.player.equippedCostumeId == ct.id
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ct.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        ct.options.joinToString(" • ") { it.describe() },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                if (isEquipped) {
                                    Surface(color = Color(0xFF0A2E2A), shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            "Đang mặc",
                                            color = NamekEmerald,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                } else {
                                    FilledTonalButton(
                                        onClick = { onEquipCostume(ct) },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("equip_costume_${ct.id}")
                                    ) {
                                        Text("Mặc")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Thiên Sứ Crafting Unlock & ĐHVT
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader("Whis / Tori Bot & ĐHVT", Icons.Filled.EmojiEvents, DragonGold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Trang bị 1 món Thiên Sứ (1048–1062)", style = MaterialTheme.typography.titleMedium)
                            Text("Không cần full set Hủy Diệt vẫn mở khóa chế đồ & đá nâng cấp.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = state.player.thienSuEquipped,
                            onCheckedChange = onToggleThienSu,
                            modifier = Modifier.testTag("thien_su_switch")
                        )
                    }
                    OutlinedButton(
                        onClick = onRegisterDhvt,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("register_dhvt_button")
                    ) {
                        Text("Đăng ký Giải Ngoại hạng ĐHVT (Hồi 60 phút)")
                    }
                }
            }
        }

        // Lý Tiểu Nương Mini-Games (NPC 54, Đảo Kamê)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1729)),
                border = BorderStroke(1.dp, DragonAmber.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader("NPC Lý Tiểu Nương (Đảo Kamê • Map 5)", Icons.Filled.Casino, DragonGold)

                    // 1. Kéo Búa Bao
                    Text("1. Kéo Búa Bao", style = MaterialTheme.typography.titleMedium, color = DragonAmber)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(10_000_000L to "10 Tr", 50_000_000L to "50 Tr", 100_000_000L to "100 Tr").forEach { (bet, label) ->
                            FilterChip(
                                selected = state.ltnState.kbbBetGold == bet,
                                onClick = { onSetKbbBet(bet) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("kbb_bet_$label")
                            )
                        }
                    }
                    Text(state.ltnState.kbbMessage, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Kéo", 1 to "Búa", 2 to "Bao").forEach { (choice, label) ->
                            Button(
                                onClick = { onPlayKbb(choice) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("kbb_play_$choice")
                            ) {
                                Text(label, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // 2. Con số may mắn
                    Text("2. Con số may mắn (10 ngọc → +500 ngọc)", style = MaterialTheme.typography.titleMedium, color = KiCyan)
                    Text(state.ltnState.luckyNumMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = luckyInput,
                            onValueChange = { luckyInput = it.filter { c -> c.isDigit() }.take(2) },
                            placeholder = { Text("0 - 99") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lucky_num_input")
                        )
                        FilledTonalButton(
                            onClick = { onPlayLuckyNum(luckyInput) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("lucky_num_submit")
                        ) {
                            Text("Quay số")
                        }
                    }

                    // 3. Chọn ai đây
                    Text("3. Chọn ai đây (50/50)", style = MaterialTheme.typography.titleMedium, color = NamekEmerald)
                    Text(state.ltnState.chonAiDayMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onPlayChonAiDay(false) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("chon_ai_day_gold")
                        ) {
                            Text("Vàng (10Tr)")
                        }
                        Button(
                            onClick = { onPlayChonAiDay(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = NamekEmerald),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("chon_ai_day_gem")
                        ) {
                            Text("Ngọc (10)", color = Color(0xFF04261B), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = tint)
    }
}

@Composable
private fun ShopItemCard(
    item: OsinShopItem,
    ownedQty: Int,
    onBuy: () -> Unit,
    onUse: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${item.name} (ID ${item.itemId})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(item.buffDesc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Giá: ${if (item.isGem) "${item.cost} ngọc" else "${MainViewModel.formatGold(item.cost)} vàng"} • Có: $ownedQty",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (item.isGem) NamekEmerald else DragonGold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (ownedQty > 0) {
                    FilledTonalButton(
                        onClick = onUse,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("use_item_${item.itemId}")
                    ) {
                        Text("Dùng")
                    }
                }
                Button(
                    onClick = onBuy,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("buy_item_${item.itemId}")
                ) {
                    Text("Mua")
                }
            }
        }
    }
}
