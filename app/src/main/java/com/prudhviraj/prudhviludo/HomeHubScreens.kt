package com.prudhviraj.prudhviludo

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun PrudhviLudoAppRoot(
    viewModel: LudoViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val hub by viewModel.hubState.collectAsState()
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        viewModel.attachContext(context)
    }

    LaunchedEffect(state.hapticEventId) {
        if (state.hapticEventId > 0L && state.vibrationEnabled) {
            runCatching { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
        }
    }

    LaunchedEffect(hub.toastMessage) {
        if (hub.toastMessage != null) {
            delay(2200)
            viewModel.clearToast()
        }
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.resumeMusic()
                Lifecycle.Event.ON_PAUSE -> viewModel.pauseMusic()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val forcedFestival = when (state.selectedTheme) {
        FestivalTheme.AUTO -> null
        FestivalTheme.NOEL -> FestivalType.CHRISTMAS
        FestivalTheme.NEW_YEAR -> FestivalType.NEW_YEAR
        FestivalTheme.HOLI -> FestivalType.HOLI
        FestivalTheme.DIWALI -> FestivalType.DIWALI
    }
    val boardTheme = remember(forcedFestival) {
        SeasonalThemeEngine.resolveTheme(forcedFestival)
    }
    val skin = hub.equippedBoardSkin

    val infiniteTransition = rememberInfiniteTransition(label = "appRainbow")
    val rainbowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5500, easing = LinearEasing), RepeatMode.Restart),
        label = "appRainbowPhase",
    )
    val rainbowBrush = remember(rainbowPhase) {
        val shift = (rainbowPhase * (RainbowStops.size - 1)).toInt()
        val coreColors = RainbowStops.dropLast(1)
        val rotated = List(coreColors.size) { i -> coreColors[(i + shift) % coreColors.size] }
        Brush.linearGradient(colors = rotated + rotated.first())
    }

    val bgBrush = remember(skin, boardTheme, state.selectedTheme) {
        if (state.selectedTheme == FestivalTheme.AUTO || skin != BoardSkin.CLASSIC) {
            Brush.verticalGradient(listOf(skin.topBg, skin.midBg, skin.bottomBg))
        } else {
            Brush.verticalGradient(
                listOf(
                    lerp(skin.topBg, boardTheme.backgroundColor, 0.55f),
                    lerp(skin.midBg, boardTheme.backgroundColor, 0.45f),
                    lerp(skin.bottomBg, boardTheme.backgroundColor, 0.65f),
                )
            )
        }
    }

    val colorScheme = remember(skin) {
        darkColorScheme(
            primary = RoyalGold,
            secondary = skin.accent,
            background = skin.bottomBg,
            surface = Color(0xFF102A63),
            onPrimary = Color(0xFF111827),
            onSecondary = Color.White,
            onBackground = Color.White,
            onSurface = Color.White,
        )
    }

    val labels = remember(hub.language) { localizedLabels(hub.language) }
    var showComputerSetup by remember { mutableStateOf(false) }
    var showPassPlaySetup by remember { mutableStateOf(false) }
    var showSnakesSetup by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }

    val activity = remember(context) { context.findActivity() }
    val toggleFullscreen = remember(activity, isFullscreen) {
        {
            runCatching {
                val window = activity?.takeIf { !it.isFinishing && !it.isDestroyed }?.window
                if (window != null) {
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    if (isFullscreen) {
                        controller.show(WindowInsetsCompat.Type.systemBars())
                        isFullscreen = false
                    } else {
                        controller.hide(WindowInsetsCompat.Type.systemBars())
                        isFullscreen = true
                    }
                }
            }
            Unit
        }
    }

    val showBottomBar = hub.currentScreen == AppScreen.HOME ||
        hub.currentScreen == AppScreen.INVENTORY ||
        hub.currentScreen == AppScreen.STORE

    MaterialTheme(colorScheme = colorScheme) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(rainbowBrush)
                .padding(5.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(bgBrush)
                .border(1.5.dp, RoyalGold.copy(alpha = 0.72f), RoundedCornerShape(22.dp)),
        ) {
            FloatingSparklesOverlay(phase = rainbowPhase, modifier = Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
            ) {
                // Persistent top utility bar with Minimize, Fullscreen/Restore, and Close controls on EVERY screen (including matches)
                HubWindowControlBar(
                    isFullscreen = isFullscreen,
                    onMinimize = {
                        runCatching {
                            activity?.takeIf { !it.isFinishing && !it.isDestroyed }?.moveTaskToBack(true)
                        }
                    },
                    onToggleFullscreen = toggleFullscreen,
                    onClose = {
                        viewModel.pauseMusic()
                        runCatching {
                            activity?.takeIf { !it.isFinishing && !it.isDestroyed }?.finishAffinity()
                        }
                    },
                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = if (hub.currentScreen == AppScreen.MATCH) 4.dp else 6.dp,
                    ),
                )

                if (hub.currentScreen == AppScreen.MATCH) {
                    LudoKingScreen(
                        viewModel = viewModel,
                        embeddedInHub = true,
                        boardSkin = skin,
                        diceSkin = hub.equippedDiceSkin,
                        tokenSkin = hub.equippedTokenSkin,
                        pet = hub.equippedPet,
                        onExitToHome = { viewModel.navigateTo(AppScreen.HOME) },
                        onSaveGame = { viewModel.saveCurrentMatch() },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                } else {

                    // Persistent Top Bar on Hub tabs
                    if (showBottomBar) {
                        TopEconomyBar(
                            coins = hub.coins,
                            diamonds = hub.diamonds,
                            onAddCoins = { viewModel.navigateTo(AppScreen.STORE, storeSection = StoreSection.COINS) },
                            onAddDiamonds = { viewModel.navigateTo(AppScreen.STORE, storeSection = StoreSection.DIAMONDS) },
                            onOpenStore = { viewModel.navigateTo(AppScreen.STORE, storeSection = StoreSection.FEATURED) },
                            onOpenSettings = { viewModel.setShowGlobalSettings(true) },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    // Body
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        when (hub.currentScreen) {
                            AppScreen.HOME -> HomeGridScreen(
                                hub = hub,
                                labels = labels,
                                boardTheme = boardTheme,
                                rainbowBrush = rainbowBrush,
                                onOpenComputer = { showComputerSetup = true },
                                onOpenPassAndPlay = { showPassPlaySetup = true },
                                onOpenSnakes = { showSnakesSetup = true },
                                onOpenTournament = { viewModel.navigateTo(AppScreen.TOURNAMENT) },
                                onResumeSaved = { viewModel.resumeSavedMatch() },
                                onDeleteSaved = { viewModel.deleteSavedMatch() },
                                onOpenSpin = { viewModel.navigateTo(AppScreen.STORE, storeSection = StoreSection.SPIN) },
                                onOpenTutorial = { viewModel.showTutorial() },
                            )
                            AppScreen.INVENTORY -> InventoryScreen(
                                hub = hub,
                                rainbowBrush = rainbowBrush,
                                onSelectTab = { viewModel.setInventoryTab(it) },
                                onSelectTheme = { viewModel.selectOrBuyTheme(it) },
                                onSelectDice = { viewModel.selectOrBuyDice(it) },
                                onSelectToken = { viewModel.selectOrBuyToken(it) },
                                onSelectPet = { viewModel.selectOrBuyPet(it) },
                            )
                            AppScreen.STORE -> StoreAndEventsScreen(
                                hub = hub,
                                rainbowBrush = rainbowBrush,
                                onSelectSection = { viewModel.setStoreSection(it) },
                                onClaimOfflinePack = { c, d, lbl -> viewModel.claimOfflineCurrencyPack(c, d, lbl) },
                                onBuyDailyDeal = { id, cost, t, bonus -> viewModel.buyDailyDeal(id, cost, t, bonus) },
                                onSpinWheel = { viewModel.spinWheel() },
                                onClaimDailyBonus = { viewModel.claimDailyBonus() },
                                onClaimQuest = { viewModel.claimQuestReward(it) },
                                onUnlockSeasonPremium = { viewModel.unlockSeasonPassPremium() },
                                onClaimSeasonTier = { tier, prem -> viewModel.claimSeasonTier(tier, prem) },
                            )
                            AppScreen.SNAKES_AND_LADDERS -> SnakesAndLaddersScreen(
                                state = hub.snakesState,
                                diceSkin = hub.equippedDiceSkin,
                                soundEnabled = state.soundEnabled,
                                musicEnabled = state.musicEnabled,
                                vibrationEnabled = state.vibrationEnabled,
                                rainbowBrush = rainbowBrush,
                                onRoll = { viewModel.rollSnakesDice() },
                                onStart = { viewModel.startSnakesGame() },
                                onStop = { viewModel.stopSnakesGame() },
                                onReset = { viewModel.resetSnakesGame() },
                                onToggleSound = { viewModel.toggleSound() },
                                onToggleMusic = { viewModel.toggleMusic() },
                                onToggleVibration = { viewModel.toggleVibration() },
                                onExitHome = { viewModel.navigateTo(AppScreen.HOME) },
                            )
                            AppScreen.TOURNAMENT -> TournamentBracketScreen(
                                bracket = hub.tournament,
                                rainbowBrush = rainbowBrush,
                                onPlayMatch = { viewModel.playTournamentMatchInLudo(it) },
                                onSimulateMatch = { viewModel.simulateTournamentMatch(it) },
                                onNewTournament = { viewModel.startNewTournament() },
                                onBackHome = { viewModel.navigateTo(AppScreen.HOME) },
                            )
                            AppScreen.MATCH -> Unit
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Bottom Navigation Bar
                    if (showBottomBar) {
                        BottomNavigationBar(
                            currentScreen = hub.currentScreen,
                            labels = labels,
                            onSelect = { screen -> viewModel.navigateTo(screen) },
                        )
                    }
                }
            }

            // Toast notification banner
            AnimatedVisibility(
                visible = hub.toastMessage != null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .safeDrawingPadding()
                    .padding(top = 60.dp, start = 18.dp, end = 18.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF0A1D4E),
                    border = BorderStroke(1.5.dp, RoyalGold),
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = hub.toastMessage.orEmpty(),
                        color = RoyalGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }

            if (hub.showGlobalSettings) {
                GlobalSettingsDialog(
                    soundEnabled = state.soundEnabled,
                    musicEnabled = state.musicEnabled,
                    vibrationEnabled = state.vibrationEnabled,
                    notificationsEnabled = hub.notificationsEnabled,
                    language = hub.language,
                    rainbowBrush = rainbowBrush,
                    onToggleSound = { viewModel.toggleSound() },
                    onToggleMusic = { viewModel.toggleMusic() },
                    onToggleVibration = { viewModel.toggleVibration() },
                    onToggleNotifications = { viewModel.toggleNotifications() },
                    onSelectLanguage = { viewModel.setLanguage(it) },
                    onRestorePurchases = { viewModel.restorePurchasesOffline() },
                    onOpenTutorial = { viewModel.showTutorial() },
                    onDismiss = { viewModel.setShowGlobalSettings(false) },
                )
            }

            if (showComputerSetup) {
                ComputerSetupDialog(
                    ownedThemeIds = hub.ownedThemeIds,
                    equippedThemeId = hub.equippedThemeId,
                    rainbowBrush = rainbowBrush,
                    onStart = { count, color, subMode, themeId ->
                        showComputerSetup = false
                        viewModel.launchComputerMatch(count, color, subMode, themeId)
                    },
                    onDismiss = { showComputerSetup = false },
                )
            }

            if (showPassPlaySetup) {
                PassAndPlaySetupDialog(
                    initialNames = state.playerNames,
                    rainbowBrush = rainbowBrush,
                    onStart = { count, subMode, seats, names ->
                        showPassPlaySetup = false
                        viewModel.launchPassAndPlayMatch(count, subMode, seats, names)
                    },
                    onDismiss = { showPassPlaySetup = false },
                )
            }

            if (showSnakesSetup) {
                SnakesSetupDialog(
                    rainbowBrush = rainbowBrush,
                    onStart = { layout, count, vsBots ->
                        showSnakesSetup = false
                        viewModel.launchSnakesAndLadders(layout, count, vsBots)
                    },
                    onDismiss = { showSnakesSetup = false },
                )
            }

            if (state.showTutorial) {
                TutorialDialog(
                    rainbowBrush = rainbowBrush,
                    onDismiss = { viewModel.dismissTutorial() },
                )
            }
        }
    }
}

@Composable
internal fun HubWindowControlBar(
    isFullscreen: Boolean,
    onMinimize: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF061333).copy(alpha = 0.88f))
            .border(1.dp, RoyalGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4ADE80)),
            )
            Text(
                text = "PRUDHVI LUDO",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(RoyalGold.copy(alpha = 0.2f))
                    .border(0.8.dp, RoyalGold.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "v2.2",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalGold,
                    maxLines = 1,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            WindowControlButton(
                symbol = "—",
                contentDescription = "Minimize app",
                containerColor = Color(0xFF1E3A8A).copy(alpha = 0.55f),
                borderColor = Color(0xFF93C5FD).copy(alpha = 0.45f),
                contentColor = Color.White,
                onClick = onMinimize,
            )
            WindowControlButton(
                symbol = if (isFullscreen) "◱" else "□",
                contentDescription = if (isFullscreen) "Exit fullscreen" else "Enter fullscreen",
                containerColor = Color(0xFF1E3A8A).copy(alpha = 0.55f),
                borderColor = RoyalGold.copy(alpha = 0.55f),
                contentColor = RoyalGold,
                onClick = onToggleFullscreen,
            )
            WindowControlButton(
                symbol = "✕",
                contentDescription = "Close app",
                containerColor = Color(0xFF991B1B).copy(alpha = 0.65f),
                borderColor = Color(0xFFFCA5A5).copy(alpha = 0.55f),
                contentColor = Color(0xFFFFF1F2),
                onClick = onClose,
            )
        }
    }
}

@Composable
private fun WindowControlButton(
    symbol: String,
    contentDescription: String,
    containerColor: Color,
    borderColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .size(width = 36.dp, height = 30.dp)
            .semantics { this.contentDescription = contentDescription },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TopEconomyBar(
    coins: Int,
    diamonds: Int,
    onAddCoins: () -> Unit,
    onAddDiamonds: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CurrencyPill(
            icon = "🪙",
            value = coins,
            accent = Color(0xFFFACC15),
            onClick = onAddCoins,
            modifier = Modifier.weight(1f),
        )
        CurrencyPill(
            icon = "💎",
            value = diamonds,
            accent = Color(0xFF38BDF8),
            onClick = onAddDiamonds,
            modifier = Modifier.weight(1f),
        )
        Surface(
            onClick = onOpenStore,
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0A1D4E).copy(alpha = 0.94f),
            border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.72f)),
            shadowElevation = 4.dp,
            modifier = Modifier
                .size(44.dp)
                .semantics { contentDescription = "Open Store" },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("🛒", fontSize = 18.sp)
            }
        }
        Surface(
            onClick = onOpenSettings,
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0A1D4E).copy(alpha = 0.94f),
            border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.72f)),
            shadowElevation = 4.dp,
            modifier = Modifier
                .size(44.dp)
                .semantics { contentDescription = "Open Settings" },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("⚙", fontSize = 19.sp, color = RoyalGold)
            }
        }
    }
}

@Composable
private fun CurrencyPill(
    icon: String,
    value: Int,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0A1D4E).copy(alpha = 0.94f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
        shadowElevation = 4.dp,
        modifier = modifier.height(40.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(icon, fontSize = 15.sp)
                Text(
                    text = value.toString(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(21.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A))))
                    .border(1.dp, Color(0xFFDCFCE7).copy(alpha = 0.7f), CircleShape),
            ) {
                Text("+", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF052E16))
            }
        }
    }
}

@Composable
internal fun HomeGridScreen(
    hub: AppHubState,
    labels: LocalizedLabels,
    boardTheme: BoardTheme,
    rainbowBrush: Brush,
    onOpenComputer: () -> Unit,
    onOpenPassAndPlay: () -> Unit,
    onOpenSnakes: () -> Unit,
    onOpenTournament: () -> Unit,
    onResumeSaved: () -> Unit,
    onDeleteSaved: () -> Unit,
    onOpenSpin: () -> Unit,
    onOpenTutorial: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Refreshed Royal Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(rainbowBrush)
                .padding(2.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0B1E5C), Color(0xFF281F6D), Color(0xFF0B2E73))
                    )
                )
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    // Glowing Crown Emblem Medallion
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.radialGradient(
                                    listOf(RoyalGold.copy(alpha = 0.34f), Color(0xFF172554))
                                )
                            )
                            .border(1.6.dp, RoyalGold.copy(alpha = 0.85f), RoundedCornerShape(16.dp)),
                    ) {
                        CrownIcon(
                            primaryColor = RoyalGold,
                            outlineColor = DeepGold,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "PRUDHVI LUDO",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.1.sp,
                            color = RoyalGold,
                            maxLines = 1,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF16A34A).copy(alpha = 0.25f))
                                    .border(0.8.dp, Color(0xFF4ADE80).copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "100% OFFLINE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF86EFAC),
                                    maxLines = 1,
                                )
                            }
                            Text(
                                text = boardTheme.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (hub.equippedPet != PetCompanion.NONE) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(RoyalGold.copy(alpha = 0.2f))
                                .border(2.dp, RoyalGold, CircleShape),
                        ) {
                            Text(hub.equippedPet.emoji, fontSize = 22.sp)
                        }
                        Text(
                            hub.equippedPet.label,
                            fontSize = 9.sp,
                            color = RoyalGold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Resume Saved Game banner if present
        hub.savedMatch?.let { saved ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF064E3B).copy(alpha = 0.95f), Color(0xFF065F46).copy(alpha = 0.9f))
                        )
                    )
                    .border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(16.dp))
                    .padding(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "💾 Saved Match Ready",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF6EE7B7),
                        )
                        Text(
                            saved.matchModeLabel,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = onDeleteSaved) {
                            Text("Clear", fontSize = 11.sp, color = Color.White.copy(alpha = 0.82f))
                        }
                        Button(
                            onClick = onResumeSaved,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF34D399),
                                contentColor = Color(0xFF022C22),
                            ),
                        ) {
                            Text("Resume", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // 2x2 Central Game Mode Cards with corner pill badges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GameModeCard(
                emoji = "🤖",
                badge = "AI",
                title = labels.computer,
                subtitle = "Solo vs AI • 2–4P\nClassic / Rush",
                accent = Color(0xFF38BDF8),
                rainbowBrush = rainbowBrush,
                onClick = onOpenComputer,
                modifier = Modifier.weight(1f),
            )
            GameModeCard(
                emoji = "👥",
                badge = "2–6P",
                title = labels.passAndPlay,
                subtitle = "Local Multiplayer\nClassic / Team / Quick",
                accent = Color(0xFF34D399),
                rainbowBrush = rainbowBrush,
                onClick = onOpenPassAndPlay,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GameModeCard(
                emoji = "🐍",
                badge = "1–100",
                title = labels.snakesAndLadders,
                subtitle = "3 Board Themes\n2–4P • AI or Local",
                accent = Color(0xFFFB923C),
                rainbowBrush = rainbowBrush,
                onClick = onOpenSnakes,
                modifier = Modifier.weight(1f),
            )
            GameModeCard(
                emoji = "🏆",
                badge = "8-SLOT",
                title = labels.tournaments,
                subtitle = "Knockout Cup\nOffline Bot Bracket",
                accent = Color(0xFFC084FC),
                rainbowBrush = rainbowBrush,
                onClick = onOpenTournament,
                modifier = Modifier.weight(1f),
            )
        }

        // Quick Action Strip (Daily Spin & Tutorial)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val spinReady = hub.lastSpinDay != AppPersistence.todayKey()
            Surface(
                onClick = onOpenSpin,
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0A1D4E).copy(alpha = 0.94f),
                border = BorderStroke(
                    1.3.dp,
                    if (spinReady) RoyalGold else Color.White.copy(alpha = 0.25f),
                ),
                shadowElevation = 4.dp,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(RoyalGold.copy(alpha = if (spinReady) 0.24f else 0.1f))
                            .border(1.dp, RoyalGold.copy(alpha = 0.65f), CircleShape),
                    ) {
                        Text("🎡", fontSize = 18.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Spin Wheel",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                        )
                        Text(
                            if (spinReady) "FREE spin ready!" else "Come back tomorrow",
                            fontSize = 10.sp,
                            color = if (spinReady) RoyalGold else Color.White.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Surface(
                onClick = onOpenTutorial,
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0A1D4E).copy(alpha = 0.94f),
                border = BorderStroke(1.3.dp, Color(0xFF60A5FA).copy(alpha = 0.6f)),
                shadowElevation = 4.dp,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3B82F6).copy(alpha = 0.22f))
                            .border(1.dp, Color(0xFF93C5FD).copy(alpha = 0.65f), CircleShape),
                    ) {
                        Text("📖", fontSize = 18.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Tutorial",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                        )
                        Text(
                            "House rules & tips",
                            fontSize = 10.sp,
                            color = Color(0xFF93C5FD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameModeCard(
    emoji: String,
    badge: String,
    title: String,
    subtitle: String,
    accent: Color,
    rainbowBrush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = 166.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(rainbowBrush)
            .padding(1.8.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(accent.copy(alpha = 0.34f), Color(0xFF0B1C4B), Color(0xFF071436))
                )
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // High-contrast top-right badge row inside normal flow (zero clipping!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFF061333).copy(alpha = 0.92f))
                    .border(1.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                Text(
                    text = badge,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.36f), Color(0xFF08163A))
                    )
                )
                .border(2.dp, accent.copy(alpha = 0.92f), CircleShape),
        ) {
            Text(emoji, fontSize = 27.sp)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalGold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }

        // Subtle bottom accent bar
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent.copy(alpha = 0.82f)),
        )
    }
}

@Composable
internal fun BottomNavigationBar(
    currentScreen: AppScreen,
    labels: LocalizedLabels,
    onSelect: (AppScreen) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF07163B).copy(alpha = 0.96f),
        border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.35f)),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            BottomNavItem("🏠", labels.home, currentScreen == AppScreen.HOME, Modifier.weight(1f)) { onSelect(AppScreen.HOME) }
            BottomNavItem("🎒", labels.inventory, currentScreen == AppScreen.INVENTORY, Modifier.weight(1f)) { onSelect(AppScreen.INVENTORY) }
            BottomNavItem("🛍", labels.store, currentScreen == AppScreen.STORE, Modifier.weight(1f)) { onSelect(AppScreen.STORE) }
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: String,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = if (selected) RoyalGold.copy(alpha = 0.22f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, RoyalGold.copy(alpha = 0.55f)) else null,
        modifier = modifier.padding(horizontal = 3.dp),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(RoyalGold),
                )
            } else {
                Spacer(modifier = Modifier.height(2.5.dp))
            }
            Text(icon, fontSize = 18.sp)
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selected) RoyalGold else Color.White.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ComputerSetupDialog(
    ownedThemeIds: Set<String>,
    equippedThemeId: String,
    rainbowBrush: Brush,
    onStart: (Int, PlayerColor, ComputerSubMode, String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var subMode by remember { mutableStateOf(ComputerSubMode.CLASSIC) }
    var playerCount by remember { mutableIntStateOf(4) }
    var selectedColor by remember { mutableStateOf(PlayerColor.RED) }
    var selectedThemeId by remember { mutableStateOf(equippedThemeId) }
    val ownedThemes = remember(ownedThemeIds) { BoardSkin.entries.filter { it.id in ownedThemeIds } }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(rainbowBrush)
                .padding(3.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(Brush.verticalGradient(listOf(RoyalNavyMid, RoyalNavyBottom)))
                .padding(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("🤖 Computer (vs. AI)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = RoyalGold)

                Text("Mode Style", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ComputerSubMode.entries.forEach { m ->
                        FilterChip(
                            selected = subMode == m,
                            onClick = { subMode = m },
                            label = { Text(m.label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalGold, selectedLabelColor = Color(0xFF111827)),
                        )
                    }
                }
                Text(subMode.detail, fontSize = 11.sp, color = Color.White.copy(alpha = 0.72f))

                Text("Players", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 3, 4).forEach { cnt ->
                        FilterChip(
                            selected = playerCount == cnt,
                            onClick = { playerCount = cnt },
                            label = { Text("${cnt}P") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalGold, selectedLabelColor = Color(0xFF111827)),
                        )
                    }
                }

                Text("Choose Your Color", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW, PlayerColor.BLUE).forEach { c ->
                        val picked = c == selectedColor
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(c.primary)
                                .border(if (picked) 3.dp else 1.5.dp, if (picked) RoyalGold else Color.White, CircleShape)
                                .clickable { selectedColor = c },
                        )
                    }
                }

                if (ownedThemes.size > 1) {
                    Text("Board Theme", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ownedThemes.forEach { t ->
                            FilterChip(
                                selected = selectedThemeId == t.id,
                                onClick = { selectedThemeId = t.id },
                                label = { Text(t.label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalGold, selectedLabelColor = Color(0xFF111827)),
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)), modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = Color.White)
                    }
                    Button(
                        onClick = { onStart(playerCount, selectedColor, subMode, selectedThemeId) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853), contentColor = Color(0xFF052E16)),
                        modifier = Modifier.weight(1.3f),
                    ) {
                        Text("▶ Play", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PassAndPlaySetupDialog(
    initialNames: Map<PlayerColor, String>,
    rainbowBrush: Brush,
    onStart: (Int, PassAndPlaySubMode, Map<PlayerColor, SeatType>, Map<PlayerColor, String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var subMode by remember { mutableStateOf(PassAndPlaySubMode.CLASSIC) }
    var playerCount by remember { mutableIntStateOf(4) }
    var names by remember { mutableStateOf(initialNames) }
    var seats by remember {
        mutableStateOf(PlayerColor.entries.associateWith { SeatType.HUMAN })
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(rainbowBrush)
                .padding(3.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(Brush.verticalGradient(listOf(RoyalNavyMid, RoyalNavyBottom)))
                .padding(16.dp),
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("👥 Pass N Play Setup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = RoyalGold)

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PassAndPlaySubMode.entries.forEach { m ->
                        FilterChip(
                            selected = subMode == m,
                            onClick = { subMode = m },
                            label = { Text(m.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalGold, selectedLabelColor = Color(0xFF111827)),
                        )
                    }
                }
                Text(subMode.detail, fontSize = 11.sp, color = Color.White.copy(alpha = 0.72f))

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (2..6).forEach { cnt ->
                        FilterChip(
                            selected = playerCount == cnt,
                            onClick = { playerCount = cnt },
                            label = { Text("${cnt}P") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalGold, selectedLabelColor = Color(0xFF111827)),
                        )
                    }
                }

                PlayerColor.entries.take(playerCount).forEachIndexed { idx, color ->
                    val seat = seats[color] ?: SeatType.HUMAN
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(Modifier.size(18.dp).clip(CircleShape).background(color.primary).border(1.dp, Color.White, CircleShape))
                        OutlinedTextField(
                            value = names[color] ?: color.displayName,
                            onValueChange = { value ->
                                if (value.length <= 14) {
                                    names = names.toMutableMap().apply { put(color, value) }
                                }
                            },
                            singleLine = true,
                            label = {
                                Text(
                                    if (subMode == PassAndPlaySubMode.TEAM_UP) "Team ${(idx % 2) + 1} • ${color.displayName}" else color.displayName,
                                    fontSize = 10.sp,
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalGold,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = RoyalGold,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        FilterChip(
                            selected = seat == SeatType.BOT,
                            onClick = {
                                seats = seats.toMutableMap().apply {
                                    put(color, if (seat == SeatType.HUMAN) SeatType.BOT else SeatType.HUMAN)
                                }
                            },
                            label = { Text(if (seat == SeatType.BOT) "Bot" else "Human", fontSize = 11.sp) },
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)), modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = Color.White)
                    }
                    Button(
                        onClick = { onStart(playerCount, subMode, seats, names) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853), contentColor = Color(0xFF052E16)),
                        modifier = Modifier.weight(1.3f),
                    ) {
                        Text("▶ Start", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SnakesSetupDialog(
    rainbowBrush: Brush,
    onStart: (SnakesLayout, Int, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var vsBots by remember { mutableStateOf(true) }
    var playerCount by remember { mutableIntStateOf(2) }
    var layout by remember { mutableStateOf(SnakesLayout.CLASSIC_100) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(rainbowBrush)
                .padding(3.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(Brush.verticalGradient(listOf(RoyalNavyMid, RoyalNavyBottom)))
                .padding(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("🐍 Snakes & Ladders", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = RoyalGold)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = vsBots, onClick = { vsBots = true }, label = { Text("Computer") })
                    FilterChip(selected = !vsBots, onClick = { vsBots = false }, label = { Text("Pass N Play") })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 3, 4).forEach { cnt ->
                        FilterChip(selected = playerCount == cnt, onClick = { playerCount = cnt }, label = { Text("${cnt}P") })
                    }
                }

                Text("Board Layout", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                SnakesLayout.entries.forEach { option ->
                    val picked = option == layout
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (picked) RoyalGold.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f))
                            .border(1.dp, if (picked) RoyalGold else Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                            .clickable { layout = option }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(option.label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(option.subtitle, fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                        }
                        if (picked) Text("✓", color = RoyalGold, fontWeight = FontWeight.ExtraBold)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)), modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = Color.White)
                    }
                    Button(
                        onClick = { onStart(layout, playerCount, vsBots) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853), contentColor = Color(0xFF052E16)),
                        modifier = Modifier.weight(1.3f),
                    ) {
                        Text("▶ Play", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Preview(name = "Home Hub v2.2", widthDp = 390, heightDp = 820, showBackground = true, backgroundColor = 0xFF06102A)
@Composable
private fun HomeHubV22Preview() {
    val rainbowBrush = Brush.linearGradient(RainbowStops)
    val theme = SeasonalThemeEngine.resolveTheme(FestivalType.DIWALI)
    val sampleHub = AppHubState(
        coins = 2450,
        diamonds = 65,
        equippedPetId = PetCompanion.OWL.id,
    )
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = RoyalGold,
            secondary = RoyalGold,
            background = Color(0xFF071436),
            surface = Color(0xFF102A63),
            onPrimary = Color(0xFF111827),
            onBackground = Color.White,
            onSurface = Color.White,
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(rainbowBrush)
                .padding(5.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF0D2156), Color(0xFF091A44), Color(0xFF06112E))))
                .border(1.5.dp, RoyalGold.copy(alpha = 0.72f), RoundedCornerShape(22.dp)),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                HubWindowControlBar(
                    isFullscreen = false,
                    onMinimize = {},
                    onToggleFullscreen = {},
                    onClose = {},
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
                TopEconomyBar(
                    coins = sampleHub.coins,
                    diamonds = sampleHub.diamonds,
                    onAddCoins = {},
                    onAddDiamonds = {},
                    onOpenStore = {},
                    onOpenSettings = {},
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    HomeGridScreen(
                        hub = sampleHub,
                        labels = localizedLabels(AppLanguage.ENGLISH),
                        boardTheme = theme,
                        rainbowBrush = rainbowBrush,
                        onOpenComputer = {},
                        onOpenPassAndPlay = {},
                        onOpenSnakes = {},
                        onOpenTournament = {},
                        onResumeSaved = {},
                        onDeleteSaved = {},
                        onOpenSpin = {},
                        onOpenTutorial = {},
                    )
                }
                BottomNavigationBar(
                    currentScreen = AppScreen.HOME,
                    labels = localizedLabels(AppLanguage.ENGLISH),
                    onSelect = {},
                )
            }
        }
    }
}

