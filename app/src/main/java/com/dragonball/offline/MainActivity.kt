package com.dragonball.offline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dragonball.offline.ui.MainViewModel
import com.dragonball.offline.ui.screens.ArenaScreen
import com.dragonball.offline.ui.screens.BossListScreen
import com.dragonball.offline.ui.screens.ModSettingsScreen
import com.dragonball.offline.ui.screens.ShopAndGamesScreen
import com.dragonball.offline.ui.theme.DragonBallOfflineTheme

enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    ARENA(R.string.nav_arena, Icons.Filled.Map, Icons.Outlined.Map, "nav_tab_arena"),
    BOSS(R.string.nav_boss, Icons.Filled.Whatshot, Icons.Outlined.Whatshot, "nav_tab_boss"),
    SHOP(R.string.nav_shop, Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_tab_shop"),
    MOD(R.string.nav_mod, Icons.Filled.Build, Icons.Outlined.Build, "nav_tab_mod")
}

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DragonBallOfflineTheme {
                DragonBallApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun DragonBallApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.ARENA) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.latestPopup) {
        val msg = state.latestPopup
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearPopup()
        }
    }

    if (currentTab != AppTab.ARENA) {
        BackHandler { currentTab = AppTab.ARENA }
    }

    if (state.showDisableCheatDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.requestDisableCheatDialog(false) },
            title = { Text("Tắt menu cheat đầy đủ?") },
            text = { Text("Cheat chán rồi hả con!") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.setCheatUnlocked(false) },
                    modifier = Modifier.testTag("confirm_disable_cheat")
                ) {
                    Text("Tắt cheat")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.requestDisableCheatDialog(false) }) {
                    Text("Từ chối")
                }
            }
        )
    }

    if (state.showUnlockCheatDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.requestUnlockCheatDialog(false) },
            title = { Text("Mở khóa Full Cheat Menu") },
            text = { Text("Xác nhận mở khóa toàn bộ tính năng cheat (TP Boss, Ngọc Rồng 1–7 sao, Lấy item)?") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.setCheatUnlocked(true) },
                    modifier = Modifier.testTag("confirm_unlock_cheat")
                ) {
                    Text("Xác nhận")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.requestUnlockCheatDialog(false) }) {
                    Text("Hủy")
                }
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier.widthIn(max = 720.dp)
                    when (currentTab) {
                        AppTab.ARENA -> ArenaScreen(
                            state = state,
                            onMovePlayer = viewModel::movePlayer,
                            onFocusBoss = viewModel::focusNextBoss,
                            onAttack = viewModel::attackFocusedTarget,
                            onCastTdhs = viewModel::castThaiDuongHaSan,
                            onSendChat = viewModel::handleChatCommand,
                            onAcceptDuel = viewModel::acceptDuelInvite,
                            onDeclineDuel = viewModel::declineDuelInvite,
                            onUseBuff = viewModel::useBuffItem,
                            onNavigateBoss = { currentTab = AppTab.BOSS },
                            modifier = contentModifier
                        )
                        AppTab.BOSS -> BossListScreen(
                            state = state,
                            onTeleportToBoss = { boss ->
                                viewModel.teleportToBoss(boss)
                                if (state.cheatUnlocked && boss.alive) {
                                    currentTab = AppTab.ARENA
                                }
                            },
                            onOpenMap = { mapId ->
                                viewModel.teleportToMap(mapId)
                                currentTab = AppTab.ARENA
                            },
                            modifier = contentModifier
                        )
                        AppTab.SHOP -> ShopAndGamesScreen(
                            state = state,
                            onBuyItem = viewModel::buyShopItem,
                            onUseBuffItem = viewModel::useBuffItem,
                            onEquipCostume = viewModel::equipCostume,
                            onToggleThienSu = viewModel::setThienSuEquipped,
                            onRegisterDhvt = viewModel::registerDhvt,
                            onSetKbbBet = viewModel::setKbbBet,
                            onPlayKbb = viewModel::playKbb,
                            onPlayLuckyNum = viewModel::playLuckyNumber,
                            onPlayChonAiDay = viewModel::playChonAiDay,
                            modifier = contentModifier
                        )
                        AppTab.MOD -> ModSettingsScreen(
                            state = state,
                            onSetGameSpeed = viewModel::setGameSpeed,
                            onGiveDragonBalls = viewModel::giveDragonBalls,
                            onChangePet = viewModel::changePetType,
                            onTogglePetFusion = viewModel::togglePetFusion,
                            onTogglePetMockEquip = viewModel::togglePetMockEquip,
                            onGetItem = viewModel::submitGetItem,
                            onSetDifficulty = viewModel::setDifficulty,
                            onRequestUnlockCheat = { viewModel.requestUnlockCheatDialog(true) },
                            onRequestDisableCheat = { viewModel.requestDisableCheatDialog(true) },
                            onToggleSoundMuted = viewModel::toggleSoundMuted,
                            onToggleVirtualPad = viewModel::toggleVirtualPad,
                            onCheckUpdate = viewModel::checkForUpdates,
                            onOpenReleaseUrl = { url -> viewModel.openReleaseUrl(viewModel.getApplication(), url) },
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }
}
