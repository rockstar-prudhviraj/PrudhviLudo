package com.prudhviraj.prudhviludo

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val SnakeColors = listOf(
    Color(0xFFE53935),
    Color(0xFF43A047),
    Color(0xFF1E88E5),
    Color(0xFFFDD835),
)

private val MilestoneSquares = setOf(25, 50, 75)

private fun snakePlayerColor(index: Int): Color =
    SnakeColors[index.coerceAtLeast(0) % SnakeColors.size]

private data class SnakesBoardPalette(
    val tileLight: Color,
    val tileDark: Color,
    val tileAltAccent: Color,
    val gridLine: Color,
    val numberLightTile: Color,
    val numberDarkTile: Color,
    val startBg: Color,
    val startAccent: Color,
    val goalLight: Color,
    val goalDark: Color,
    val milestoneBorder: Color,
    val ladderStartBg: Color,
    val ladderBadgeBg: Color,
    val snakeHeadBg: Color,
    val snakeBadgeBg: Color,
    val railOuter: Color,
    val railHighlight: Color,
    val rungColor: Color,
    val rungRivet: Color,
    val snakeBodies: List<Color>,
    val snakeBelly: Color,
    val snakePattern: Color,
    val snakeHeadAccent: Color,
    val snakeEyeGlow: Color,
    val flowArrow: Color,
    val outerBevel: Color,
    val frameInner: Color,
    val isRoyal: Boolean = false,
    val isJungle: Boolean = false,
)

private fun paletteForLayout(layout: SnakesLayout): SnakesBoardPalette = when (layout) {
    SnakesLayout.CLASSIC_100 -> SnakesBoardPalette(
        tileLight = Color(0xFFFFF8E8),
        tileDark = Color(0xFFDDF1FA),
        tileAltAccent = Color(0xFFBCE3F4),
        gridLine = Color(0xFF2B3E57).copy(alpha = 0.24f),
        numberLightTile = Color(0xFF3E2C1A),
        numberDarkTile = Color(0xFF13384D),
        startBg = Color(0xFFDCFCE7),
        startAccent = Color(0xFF15803D),
        goalLight = Color(0xFFFFEC8B),
        goalDark = Color(0xFFF59E0B),
        milestoneBorder = Color(0xFFD97706),
        ladderStartBg = Color(0xFFCCFBF1),
        ladderBadgeBg = Color(0xFF0F766E),
        snakeHeadBg = Color(0xFFFFE4E6),
        snakeBadgeBg = Color(0xFFB91C1C),
        railOuter = Color(0xFF6D4C41),
        railHighlight = Color(0xFFA1887F),
        rungColor = Color(0xFFFFB300),
        rungRivet = Color(0xFF4E342E),
        snakeBodies = listOf(Color(0xFF15803D), Color(0xFFC2410C), Color(0xFF0F766E)),
        snakeBelly = Color(0xFFFEF08A),
        snakePattern = Color(0xFF86EFAC),
        snakeHeadAccent = Color(0xFFDC2626),
        snakeEyeGlow = Color(0xFFFEF9C3),
        flowArrow = Color(0xFF475569).copy(alpha = 0.28f),
        outerBevel = Color(0xFF5D4037),
        frameInner = Color(0xFFFFD54F),
    )

    SnakesLayout.JUNGLE -> SnakesBoardPalette(
        tileLight = Color(0xFFEAF7E4),
        tileDark = Color(0xFFC6EAE4),
        tileAltAccent = Color(0xFF9AD9CF),
        gridLine = Color(0xFF14532D).copy(alpha = 0.26f),
        numberLightTile = Color(0xFF1E3A1F),
        numberDarkTile = Color(0xFF0C3B37),
        startBg = Color(0xFFFEF9C3),
        startAccent = Color(0xFF166534),
        goalLight = Color(0xFFFDE68A),
        goalDark = Color(0xFFEA580C),
        milestoneBorder = Color(0xFF15803D),
        ladderStartBg = Color(0xFFDCFCE7),
        ladderBadgeBg = Color(0xFF166534),
        snakeHeadBg = Color(0xFFFEE2E2),
        snakeBadgeBg = Color(0xFF9A3412),
        railOuter = Color(0xFF558B2F),
        railHighlight = Color(0xFF9CCC65),
        rungColor = Color(0xFFD7B377),
        rungRivet = Color(0xFF5D4037),
        snakeBodies = listOf(Color(0xFF0D9488), Color(0xFFB45309), Color(0xFF15803D)),
        snakeBelly = Color(0xFFFDE047),
        snakePattern = Color(0xFFCCFBF1),
        snakeHeadAccent = Color(0xFFEA580C),
        snakeEyeGlow = Color(0xFFFEF08A),
        flowArrow = Color(0xFF14532D).copy(alpha = 0.30f),
        outerBevel = Color(0xFF1B5E20),
        frameInner = Color(0xFF81C784),
        isJungle = true,
    )

    SnakesLayout.ROYAL -> SnakesBoardPalette(
        tileLight = Color(0xFFFAF5FF),
        tileDark = Color(0xFFE0DCFF),
        tileAltAccent = Color(0xFFC4B5FD),
        gridLine = Color(0xFF312E81).copy(alpha = 0.26f),
        numberLightTile = Color(0xFF3B0764),
        numberDarkTile = Color(0xFF1E1B4B),
        startBg = Color(0xFFE0F2FE),
        startAccent = Color(0xFF4338CA),
        goalLight = Color(0xFFFFF3B0),
        goalDark = Color(0xFFF59E0B),
        milestoneBorder = Color(0xFF7C3AED),
        ladderStartBg = Color(0xFFEDE9FE),
        ladderBadgeBg = Color(0xFF5B21B6),
        snakeHeadBg = Color(0xFFFCE7F3),
        snakeBadgeBg = Color(0xFF9D174D),
        railOuter = Color(0xFF7C5A10),
        railHighlight = Color(0xFFFCD34D),
        rungColor = Color(0xFFFBBF24),
        rungRivet = Color(0xFF451A03),
        snakeBodies = listOf(Color(0xFF6D28D9), Color(0xFF9F1239), Color(0xFF1D4ED8)),
        snakeBelly = Color(0xFFFDE68A),
        snakePattern = Color(0xFFF5D0FE),
        snakeHeadAccent = Color(0xFFBE123C),
        snakeEyeGlow = Color(0xFFA7F3D0),
        flowArrow = Color(0xFF4C1D95).copy(alpha = 0.28f),
        outerBevel = Color(0xFF3B0764),
        frameInner = Color(0xFFFBBF24),
        isRoyal = true,
    )
}

@Composable
internal fun SnakesAndLaddersScreen(
    state: SnakesUiState,
    diceSkin: DiceSkin,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    vibrationEnabled: Boolean,
    rainbowBrush: Brush,
    onRoll: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onReset: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleVibration: () -> Unit,
    onExitHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMenu by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "snakesDice")
    val shakeAngle by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(90, easing = LinearEasing), RepeatMode.Reverse),
        label = "snakesShake",
    )

    val safePlayerCount = state.playerCount.coerceIn(1, 4)
    val safeTurnIdx = state.currentPlayerIndex.coerceIn(0, safePlayerCount - 1)
    val currentColor = snakePlayerColor(safeTurnIdx)
    val currentIsBot = state.seatTypes.getOrNull(safeTurnIdx) == SeatType.BOT
    val canRoll = state.isStarted && !state.isRolling && state.winnerIndex == null && !currentIsBot
    val palette = remember(state.layout) { paletteForLayout(state.layout) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Match Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    onClick = { showMenu = true },
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f)),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("≡", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = RoyalGold)
                    }
                }
                Column {
                    Text(
                        text = "SNAKES & LADDERS",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalGold,
                    )
                    Text(
                        text = "${state.layout.label} • ${safePlayerCount}P",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                }
            }
            Surface(
                onClick = { showRules = true },
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f)),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("i", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = RoyalGold)
                }
            }
        }

        // Player Positions Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            (0 until safePlayerCount).forEach { idx ->
                val active = safeTurnIdx == idx && state.winnerIndex == null
                val color = snakePlayerColor(idx)
                val isBot = state.seatTypes.getOrNull(idx) == SeatType.BOT
                val pos = (state.positions.getOrNull(idx) ?: 1).coerceIn(1, 100)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) color.copy(alpha = 0.28f) else Color(0xFF0A1D4E).copy(alpha = 0.85f))
                        .border(if (active) 2.dp else 1.dp, if (active) RoyalGold else color.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .padding(vertical = 6.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "P${idx + 1}${if (isBot) " 🤖" else ""}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                    Text(
                        text = "Sq $pos",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalGold,
                    )
                }
            }
        }

        // Unique Compact Board Legend Pill Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SnakesLegendBadge("🪜 ${state.layout.ladders.size} Ladders", Color(0xFF0F766E))
            SnakesLegendBadge("🐍 ${state.layout.snakes.size} Snakes", Color(0xFFB91C1C))
            SnakesLegendBadge("👑 Exact 100", Color(0xFFB45309))
        }

        // Unique 10x10 Numbered Board
        SnakesAndLaddersBoard(
            state = state,
            palette = palette,
            rainbowBrush = rainbowBrush,
            safeTurnIdx = safeTurnIdx,
            safePlayerCount = safePlayerCount,
        )

        // Dice & Start/Stop Dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (canRoll) rainbowBrush else Brush.linearGradient(listOf(RoyalGold.copy(alpha = 0.5f), DeepGold.copy(alpha = 0.5f))))
                .padding(2.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A1D4E).copy(alpha = 0.94f))
                .padding(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onStart,
                        enabled = !state.isStarted || state.winnerIndex != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00C853),
                            contentColor = Color(0xFF052E16),
                            disabledContainerColor = Color.White.copy(alpha = 0.14f),
                            disabledContentColor = Color.White.copy(alpha = 0.72f),
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 42.dp),
                    ) {
                        Text(
                            text = "▶ Start Game",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Button(
                        onClick = onStop,
                        enabled = state.isStarted && state.winnerIndex == null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC62828),
                            contentColor = Color.White,
                            disabledContainerColor = Color.White.copy(alpha = 0.14f),
                            disabledContentColor = Color.White.copy(alpha = 0.72f),
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 42.dp),
                    ) {
                        Text(
                            text = "■ Stop Game",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    DiceFace(
                        value = state.diceValue.coerceIn(1, 6),
                        isRolling = state.isRolling,
                        accentColor = currentColor,
                        diceSkin = diceSkin,
                        modifier = Modifier
                            .size(56.dp)
                            .rotate(if (state.isRolling) shakeAngle else 0f)
                            .clickable(enabled = canRoll, onClick = onRoll),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.winnerIndex != null) {
                                "🏆 Player ${state.winnerIndex + 1} Won!"
                            } else {
                                "Player ${safeTurnIdx + 1}${if (currentIsBot) " (Bot)" else " (You)"}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalGold,
                        )
                        Text(
                            text = state.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Button(
                        onClick = onRoll,
                        enabled = canRoll,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = currentColor,
                            contentColor = contrastingText(currentColor),
                        ),
                    ) {
                        Text(
                            text = when {
                                state.winnerIndex != null -> "DONE"
                                !state.isStarted -> "PAUSED"
                                state.isRolling -> "..."
                                else -> "ROLL"
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }

    if (showMenu) {
        InMatchMenuDialog(
            title = "Snakes & Ladders",
            soundEnabled = soundEnabled,
            musicEnabled = musicEnabled,
            vibrationEnabled = vibrationEnabled,
            showSaveOption = false,
            rainbowBrush = rainbowBrush,
            onToggleSound = onToggleSound,
            onToggleMusic = onToggleMusic,
            onToggleVibration = onToggleVibration,
            onSaveGame = {},
            onRestart = onReset,
            onRequestExit = { showExitConfirm = true },
            onDismiss = { showMenu = false },
        )
    }

    if (showRules) {
        QuickRulesDialog(
            isSnakesAndLadders = true,
            rainbowBrush = rainbowBrush,
            onDismiss = { showRules = false },
        )
    }

    if (showExitConfirm) {
        ExitConfirmDialog(
            rainbowBrush = rainbowBrush,
            showSaveHint = false,
            onConfirmExit = {
                showExitConfirm = false
                onExitHome()
            },
            onDismiss = { showExitConfirm = false },
        )
    }
}

@Composable
private fun SnakesLegendBadge(text: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = tint.copy(alpha = 0.32f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun SnakesAndLaddersBoard(
    state: SnakesUiState,
    palette: SnakesBoardPalette,
    rainbowBrush: Brush,
    safeTurnIdx: Int,
    safePlayerCount: Int,
) {
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(rainbowBrush)
            .padding(3.5.dp)
            .clip(RoundedCornerShape(12.5.dp))
            .background(palette.outerBevel)
            .padding(2.5.dp)
            .clip(RoundedCornerShape(10.5.dp))
            .background(palette.frameInner)
            .padding(2.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(9.dp))
                .background(palette.tileLight),
        ) {
            val boardDp = if (maxWidth.value.isFinite() && maxWidth > 0.dp) maxWidth else 320.dp
            val cellDp = boardDp / 10f
            val numFontSp = (cellDp.value * 0.255f).coerceIn(7.5f, 12.5f).sp
            val badgeFontSp = (cellDp.value * 0.175f).coerceIn(5.5f, 8.5f).sp

            // Pre-measure square numbers 1..100 once per layout/size change (fast & GC-friendly).
            val numberLayouts: List<TextLayoutResult> = remember(textMeasurer, numFontSp, palette, state.layout) {
                (1..100).map { sq ->
                    val (col, row) = snakeSquareToGrid(sq)
                    val isEven = (col + row) % 2 == 0
                    val textColor = when {
                        sq == 100 -> Color(0xFF451A03)
                        sq == 1 -> palette.startAccent
                        sq in state.layout.snakes -> palette.snakeBadgeBg
                        sq in state.layout.ladders -> palette.ladderBadgeBg
                        sq in MilestoneSquares -> palette.milestoneBorder
                        isEven -> palette.numberLightTile
                        else -> palette.numberDarkTile
                    }
                    val isBoldSpecial = sq == 1 || sq == 100 || sq in MilestoneSquares ||
                        sq in state.layout.snakes || sq in state.layout.ladders
                    textMeasurer.measure(
                        text = sq.toString(),
                        style = TextStyle(
                            color = textColor,
                            fontSize = if (sq == 100) (numFontSp.value * 1.05f).sp else numFontSp,
                            fontWeight = if (isBoldSpecial) FontWeight.ExtraBold else FontWeight.Bold,
                        ),
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                    )
                }
            }

            // Pre-measure compact jump labels (e.g. "↑84" on ladder bases, "↓78" on snake heads).
            val jumpBadgeLayouts: Map<Int, Pair<TextLayoutResult, Boolean>> = remember(
                textMeasurer,
                badgeFontSp,
                state.layout,
            ) {
                buildMap {
                    state.layout.ladders.forEach { (start, end) ->
                        put(
                            start,
                            textMeasurer.measure(
                                text = "↑$end",
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = badgeFontSp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                softWrap = false,
                                overflow = TextOverflow.Clip,
                            ) to true,
                        )
                    }
                    state.layout.snakes.forEach { (head, tail) ->
                        put(
                            head,
                            textMeasurer.measure(
                                text = "↓$tail",
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = badgeFontSp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                softWrap = false,
                                overflow = TextOverflow.Clip,
                            ) to false,
                        )
                    }
                }
            }

            val ladderEntries = remember(state.layout) { state.layout.ladders.entries.toList() }
            val snakeEntries = remember(state.layout) { state.layout.snakes.entries.toList() }
            val activeTokens = remember(state.positions, safePlayerCount) {
                (0 until safePlayerCount).map { idx ->
                    idx to (state.positions.getOrNull(idx) ?: 1).coerceIn(1, 100)
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val board = min(size.width, size.height)
                val cell = board / 10f
                if (!cell.isFinite() || cell <= 0f) return@Canvas

                // 1) Rich checkerboard cells with unique per-theme accents
                for (sq in 1..100) {
                    val (col, row) = snakeSquareToGrid(sq)
                    val topLeft = Offset(col * cell, row * cell)
                    val cellSize = Size(cell, cell)
                    val isEven = (col + row) % 2 == 0
                    val isLadderStart = sq in state.layout.ladders
                    val isSnakeHead = sq in state.layout.snakes
                    val isMilestone = sq in MilestoneSquares

                    when {
                        sq == 100 -> {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(palette.goalLight, palette.goalDark),
                                    center = topLeft + Offset(cell * 0.5f, cell * 0.5f),
                                    radius = cell * 0.85f,
                                ),
                                topLeft = topLeft,
                                size = cellSize,
                            )
                            drawGoalCrown(topLeft, cell)
                        }
                        sq == 1 -> {
                            drawRect(palette.startBg, topLeft, cellSize)
                            drawRect(
                                color = palette.startAccent.copy(alpha = 0.72f),
                                topLeft = topLeft + Offset(cell * 0.05f, cell * 0.05f),
                                size = Size(cell * 0.9f, cell * 0.9f),
                                style = Stroke(width = cell * 0.055f),
                            )
                            drawStartArrow(topLeft, cell, palette.startAccent)
                        }
                        isLadderStart -> {
                            drawRect(palette.ladderStartBg, topLeft, cellSize)
                            drawCircle(
                                color = palette.ladderBadgeBg.copy(alpha = 0.14f),
                                radius = cell * 0.42f,
                                center = topLeft + Offset(cell * 0.5f, cell * 0.5f),
                            )
                        }
                        isSnakeHead -> {
                            drawRect(palette.snakeHeadBg, topLeft, cellSize)
                            drawCircle(
                                color = palette.snakeBadgeBg.copy(alpha = 0.14f),
                                radius = cell * 0.42f,
                                center = topLeft + Offset(cell * 0.5f, cell * 0.5f),
                            )
                        }
                        else -> {
                            drawRect(
                                color = if (isEven) palette.tileLight else palette.tileDark,
                                topLeft = topLeft,
                                size = cellSize,
                            )
                            drawTileOrnament(topLeft, cell, isEven, palette)
                        }
                    }

                    if (isMilestone) {
                        drawRoundRect(
                            color = palette.milestoneBorder.copy(alpha = 0.65f),
                            topLeft = topLeft + Offset(cell * 0.06f, cell * 0.06f),
                            size = Size(cell * 0.88f, cell * 0.88f),
                            cornerRadius = CornerRadius(cell * 0.12f, cell * 0.12f),
                            style = Stroke(width = cell * 0.045f),
                        )
                    }

                    drawRect(
                        color = palette.gridLine,
                        topLeft = topLeft,
                        size = cellSize,
                        style = Stroke(width = 1.1f),
                    )
                }

                // 2) Subtle serpentine direction chevrons at row turn edges (10->11, 20->21, ..., 90->91)
                for (turnSq in 10..90 step 10) {
                    val a = snakeSquareCenter(turnSq, cell)
                    val b = snakeSquareCenter(turnSq + 1, cell)
                    val mid = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)
                    drawTurnChevron(center = mid, cell = cell, color = palette.flowArrow)
                }

                // 3) Stylized layered ladders (with shadows, bevels, and length-scaled rungs)
                ladderEntries.forEach { (start, end) ->
                    drawStylizedLadder(
                        startSq = start,
                        endSq = end,
                        cell = cell,
                        palette = palette,
                    )
                }

                // 4) Unique tapered S-curve snakes (with shadows, dorsal patterns, sculpted heads & eyes)
                snakeEntries.forEachIndexed { idx, (head, tail) ->
                    val bodyColor = palette.snakeBodies[idx % palette.snakeBodies.size]
                    val curveSign = if (idx % 2 == 0) 1f else -1f
                    drawStylizedSnake(
                        headSq = head,
                        tailSq = tail,
                        cell = cell,
                        bodyColor = bodyColor,
                        curveSign = curveSign,
                        palette = palette,
                    )
                }

                // 5) Crisp Square Numbers 1–100 (drawn above art with subtle pill backing on busy squares)
                for (sq in 1..100) {
                    val (col, row) = snakeSquareToGrid(sq)
                    val topLeft = Offset(col * cell, row * cell)
                    val layoutResult = numberLayouts[sq - 1]
                    val padX = cell * 0.08f
                    val padY = cell * 0.05f
                    val textOffset = Offset(topLeft.dx + padX, topLeft.dy + padY)
                    val busySquare = sq in state.layout.snakes || sq in state.layout.ladders
                    if (busySquare || sq == 100) {
                        val pillBg = if (sq == 100) {
                            Color(0xFFFFF8DC).copy(alpha = 0.85f)
                        } else {
                            Color.White.copy(alpha = 0.78f)
                        }
                        drawRoundRect(
                            color = pillBg,
                            topLeft = textOffset - Offset(cell * 0.04f, cell * 0.02f),
                            size = Size(
                                layoutResult.size.width + cell * 0.08f,
                                layoutResult.size.height + cell * 0.03f,
                            ),
                            cornerRadius = CornerRadius(cell * 0.09f, cell * 0.09f),
                        )
                    }
                    drawText(textLayoutResult = layoutResult, topLeft = textOffset)
                }

                // 6) Tiny destination jump tags (↑84 / ↓78) in bottom-right of ladder-base & snake-head cells
                jumpBadgeLayouts.forEach { (sq, pair) ->
                    val (badgeLayout, isLadder) = pair
                    val (col, row) = snakeSquareToGrid(sq)
                    val badgeW = badgeLayout.size.width + cell * 0.10f
                    val badgeH = badgeLayout.size.height + cell * 0.05f
                    val bx = (col + 1) * cell - badgeW - cell * 0.04f
                    val by = (row + 1) * cell - badgeH - cell * 0.04f
                    drawRoundRect(
                        color = if (isLadder) palette.ladderBadgeBg else palette.snakeBadgeBg,
                        topLeft = Offset(bx, by),
                        size = Size(badgeW, badgeH),
                        cornerRadius = CornerRadius(cell * 0.10f, cell * 0.10f),
                    )
                    drawText(
                        textLayoutResult = badgeLayout,
                        topLeft = Offset(bx + cell * 0.05f, by + cell * 0.025f),
                    )
                }

                // 7) Player tokens with smart non-overlapping grouping & 3D gloss finish
                val grouped = activeTokens.groupBy { (_, square) -> square }
                grouped.forEach { (sq, occupants) ->
                    val base = snakeSquareCenter(sq, cell)
                    val count = occupants.size
                    val radius = if (count <= 1) cell * 0.24f else cell * 0.185f
                    occupants.forEachIndexed { localIdx, (playerIdx, _) ->
                        val center = base + tokenGroupOffset(localIdx, count, cell)
                        val color = snakePlayerColor(playerIdx)
                        val isActiveTurn = playerIdx == safeTurnIdx && state.winnerIndex == null
                        if (isActiveTurn) {
                            drawCircle(
                                color = RoyalGold.copy(alpha = 0.65f),
                                radius = radius * 1.28f,
                                center = center,
                            )
                        }
                        drawCircle(Color.Black.copy(alpha = 0.30f), radius, center + Offset(0f, cell * 0.055f))
                        drawCircle(Color.White, radius, center)
                        drawCircle(color, radius * 0.77f, center)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.48f),
                            radius = radius * 0.26f,
                            center = center + Offset(-radius * 0.25f, -radius * 0.25f),
                        )
                    }
                }
            }
        }
    }
}

private val Offset.dx: Float get() = x
private val Offset.dy: Float get() = y

private fun DrawScope.drawTileOrnament(
    topLeft: Offset,
    cell: Float,
    isEven: Boolean,
    palette: SnakesBoardPalette,
) {
    when {
        palette.isRoyal && !isEven -> {
            val c = topLeft + Offset(cell * 0.5f, cell * 0.5f)
            val d = cell * 0.22f
            val diamond = Path().apply {
                moveTo(c.x, c.y - d)
                lineTo(c.x + d, c.y)
                lineTo(c.x, c.y + d)
                lineTo(c.x - d, c.y)
                close()
            }
            drawPath(diamond, color = palette.tileAltAccent.copy(alpha = 0.38f))
        }
        palette.isJungle && !isEven -> {
            val c = topLeft + Offset(cell * 0.55f, cell * 0.55f)
            val leaf = Path().apply {
                moveTo(c.x - cell * 0.16f, c.y + cell * 0.12f)
                quadraticTo(c.x - cell * 0.06f, c.y - cell * 0.18f, c.x + cell * 0.18f, c.y - cell * 0.12f)
                quadraticTo(c.x + cell * 0.08f, c.y + cell * 0.18f, c.x - cell * 0.16f, c.y + cell * 0.12f)
                close()
            }
            drawPath(leaf, color = palette.tileAltAccent.copy(alpha = 0.36f))
        }
        !isEven -> {
            drawLine(
                color = palette.tileAltAccent.copy(alpha = 0.40f),
                start = topLeft + Offset(cell * 0.14f, cell * 0.86f),
                end = topLeft + Offset(cell * 0.86f, cell * 0.14f),
                strokeWidth = cell * 0.04f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun DrawScope.drawStartArrow(topLeft: Offset, cell: Float, color: Color) {
    val cx = topLeft.x + cell * 0.68f
    val cy = topLeft.y + cell * 0.62f
    val s = cell * 0.14f
    val path = Path().apply {
        moveTo(cx - s, cy - s)
        lineTo(cx + s, cy)
        lineTo(cx - s, cy + s)
        close()
    }
    drawPath(path, color = color.copy(alpha = 0.72f))
}

private fun DrawScope.drawGoalCrown(topLeft: Offset, cell: Float) {
    val cx = topLeft.x + cell * 0.5f
    val bottomY = topLeft.y + cell * 0.83f
    val topY = topLeft.y + cell * 0.44f
    val halfW = cell * 0.28f
    val crown = Path().apply {
        moveTo(cx - halfW, bottomY)
        lineTo(cx - halfW * 1.05f, topY + cell * 0.08f)
        lineTo(cx - halfW * 0.42f, topY + cell * 0.22f)
        lineTo(cx, topY)
        lineTo(cx + halfW * 0.42f, topY + cell * 0.22f)
        lineTo(cx + halfW * 1.05f, topY + cell * 0.08f)
        lineTo(cx + halfW, bottomY)
        close()
    }
    drawPath(crown, color = Color(0xFFB45309))
    drawPath(
        crown,
        color = Color(0xFFFEF08A),
        style = Stroke(width = cell * 0.03f, join = StrokeJoin.Round),
    )
    drawCircle(Color(0xFFDC2626), cell * 0.042f, Offset(cx, bottomY - cell * 0.08f))
}

private fun DrawScope.drawTurnChevron(center: Offset, cell: Float, color: Color) {
    val w = cell * 0.12f
    val h = cell * 0.07f
    val path = Path().apply {
        moveTo(center.x - w, center.y + h)
        lineTo(center.x, center.y - h)
        lineTo(center.x + w, center.y + h)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = cell * 0.042f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

private fun DrawScope.drawStylizedLadder(
    startSq: Int,
    endSq: Int,
    cell: Float,
    palette: SnakesBoardPalette,
) {
    val a = snakeSquareCenter(startSq, cell)
    val b = snakeSquareCenter(endSq, cell)
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val px = (-dy / len) * cell * 0.16f
    val py = (dx / len) * cell * 0.16f
    val shadowOff = Offset(cell * 0.045f, cell * 0.06f)

    // Soft drop shadow
    val shadowColor = Color.Black.copy(alpha = 0.20f)
    drawLine(shadowColor, a + Offset(px, py) + shadowOff, b + Offset(px, py) + shadowOff, strokeWidth = cell * 0.095f, cap = StrokeCap.Round)
    drawLine(shadowColor, a - Offset(px, py) + shadowOff, b - Offset(px, py) + shadowOff, strokeWidth = cell * 0.095f, cap = StrokeCap.Round)

    // Rungs scaled dynamically to ladder length
    val rungCount = (len / (cell * 0.62f)).roundToInt().coerceIn(3, 12)
    for (i in 1 until rungCount) {
        val t = i.toFloat() / rungCount
        val mid = Offset(a.x + dx * t, a.y + dy * t)
        val rLeft = mid + Offset(px, py)
        val rRight = mid - Offset(px, py)
        drawLine(shadowColor, rLeft + shadowOff * 0.7f, rRight + shadowOff * 0.7f, strokeWidth = cell * 0.065f, cap = StrokeCap.Round)
        drawLine(palette.rungColor, rLeft, rRight, strokeWidth = cell * 0.062f, cap = StrokeCap.Round)
        drawCircle(palette.rungRivet, cell * 0.024f, rLeft)
        drawCircle(palette.rungRivet, cell * 0.024f, rRight)
    }

    // Outer wooden/bamboo/gilded rails
    drawLine(palette.railOuter, a + Offset(px, py), b + Offset(px, py), strokeWidth = cell * 0.088f, cap = StrokeCap.Round)
    drawLine(palette.railOuter, a - Offset(px, py), b - Offset(px, py), strokeWidth = cell * 0.088f, cap = StrokeCap.Round)

    // Specular rail highlights
    drawLine(palette.railHighlight, a + Offset(px, py), b + Offset(px, py), strokeWidth = cell * 0.032f, cap = StrokeCap.Round)
    drawLine(palette.railHighlight, a - Offset(px, py), b - Offset(px, py), strokeWidth = cell * 0.032f, cap = StrokeCap.Round)
}

private fun DrawScope.drawStylizedSnake(
    headSq: Int,
    tailSq: Int,
    cell: Float,
    bodyColor: Color,
    curveSign: Float,
    palette: SnakesBoardPalette,
) {
    val start = snakeSquareCenter(headSq, cell) + Offset(cell * 0.02f, cell * 0.04f)
    val end = snakeSquareCenter(tailSq, cell)
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val waveCount = if (len > cell * 4.5f) 2.5f else 1.5f
    val amp = cell * (if (len > cell * 4.5f) 0.44f else 0.34f) * curveSign
    val steps = 28
    val points = List(steps + 1) { i ->
        val t = i.toFloat() / steps
        val envelope = sin(t * PI).toFloat()
        val wave = sin(t * waveCount * PI * 2f).toFloat() * amp * (0.28f + 0.72f * envelope)
        Offset(start.x + dx * t + nx * wave, start.y + dy * t + ny * wave)
    }

    val shadowOff = Offset(cell * 0.05f, cell * 0.07f)
    val shadowPath = Path().apply {
        moveTo(points.first().x + shadowOff.x, points.first().y + shadowOff.y)
        for (i in 1..steps) lineTo(points[i].x + shadowOff.x, points[i].y + shadowOff.y)
    }
    drawPath(
        path = shadowPath,
        color = Color.Black.copy(alpha = 0.22f),
        style = Stroke(width = cell * 0.19f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    // Tapered body segments from thick neck (t=0) to pointed tail (t=1)
    for (i in 0 until steps) {
        val t = i.toFloat() / steps
        val p0 = points[i]
        val p1 = points[i + 1]
        val width = cell * (0.21f * (1f - 0.74f * t))
        drawLine(color = bodyColor, start = p0, end = p1, strokeWidth = width, cap = StrokeCap.Round)
        drawLine(
            color = palette.snakeBelly.copy(alpha = 0.48f),
            start = p0,
            end = p1,
            strokeWidth = (width * 0.42f).coerceAtLeast(1f),
            cap = StrokeCap.Round,
        )
    }

    // Rhythmic dorsal scale dots / stripes along the body
    for (i in 2 until steps - 1 step 3) {
        val t = i.toFloat() / steps
        val p = points[i]
        val dotR = cell * (0.048f * (1f - 0.6f * t)).coerceAtLeast(0.015f)
        drawCircle(
            color = palette.snakePattern.copy(alpha = 0.85f),
            radius = dotR,
            center = p,
        )
    }

    // Sculpted head oriented along the neck tangent
    val neck = points[2]
    val angleDeg = (atan2((start.y - neck.y).toDouble(), (start.x - neck.x).toDouble()) * 180.0 / PI).toFloat()
    rotate(degrees = angleDeg, pivot = start) {
        // Forked tongue sticking forward along +X
        val tongueBase = Offset(start.x + cell * 0.19f, start.y)
        val tongueMid = Offset(start.x + cell * 0.30f, start.y)
        val tongueColor = Color(0xFFEF4444)
        drawLine(tongueColor, tongueBase, tongueMid, strokeWidth = cell * 0.032f, cap = StrokeCap.Round)
        drawLine(tongueColor, tongueMid, tongueMid + Offset(cell * 0.08f, -cell * 0.055f), strokeWidth = cell * 0.025f, cap = StrokeCap.Round)
        drawLine(tongueColor, tongueMid, tongueMid + Offset(cell * 0.08f, cell * 0.055f), strokeWidth = cell * 0.025f, cap = StrokeCap.Round)

        // Head oval with outline
        val headSize = Size(cell * 0.42f, cell * 0.30f)
        val headTopLeft = Offset(start.x - headSize.width * 0.42f, start.y - headSize.height * 0.5f)
        drawOval(color = palette.snakeHeadAccent, topLeft = headTopLeft, size = headSize)
        drawOval(
            color = bodyColor.copy(alpha = 0.9f),
            topLeft = headTopLeft + Offset(cell * 0.025f, cell * 0.025f),
            size = Size(headSize.width - cell * 0.05f, headSize.height - cell * 0.05f),
        )

        // Royal Palace crown crest on head
        if (palette.isRoyal) {
            drawCircle(Color(0xFFFBBF24), cell * 0.05f, Offset(start.x - cell * 0.04f, start.y))
        }

        // Expressive eyes & dark pupils
        val eyeOffsetX = cell * 0.08f
        val eyeOffsetY = cell * 0.078f
        drawCircle(palette.snakeEyeGlow, cell * 0.052f, Offset(start.x + eyeOffsetX, start.y - eyeOffsetY))
        drawCircle(palette.snakeEyeGlow, cell * 0.052f, Offset(start.x + eyeOffsetX, start.y + eyeOffsetY))
        drawCircle(Color(0xFF0F172A), cell * 0.028f, Offset(start.x + eyeOffsetX + cell * 0.018f, start.y - eyeOffsetY))
        drawCircle(Color(0xFF0F172A), cell * 0.028f, Offset(start.x + eyeOffsetX + cell * 0.018f, start.y + eyeOffsetY))
    }
}

private fun tokenGroupOffset(localIdx: Int, count: Int, cell: Float): Offset = when {
    count <= 1 -> Offset(0f, cell * 0.08f)
    count == 2 -> if (localIdx == 0) Offset(-cell * 0.19f, cell * 0.10f) else Offset(cell * 0.19f, cell * 0.10f)
    count == 3 -> when (localIdx) {
        0 -> Offset(0f, -cell * 0.08f)
        1 -> Offset(-cell * 0.19f, cell * 0.20f)
        else -> Offset(cell * 0.19f, cell * 0.20f)
    }
    else -> Offset(
        ((localIdx % 2) - 0.5f) * cell * 0.34f,
        ((localIdx / 2) - 0.5f) * cell * 0.30f + cell * 0.09f,
    )
}

internal fun snakeSquareToGrid(square: Int): Pair<Int, Int> {
    val zero = (square - 1).coerceIn(0, 99)
    val rowFromBottom = zero / 10
    val colInRow = zero % 10
    val col = if (rowFromBottom % 2 == 0) colInRow else 9 - colInRow
    val row = 9 - rowFromBottom
    return col to row
}

private fun snakeSquareCenter(square: Int, cell: Float): Offset {
    val (col, row) = snakeSquareToGrid(square)
    return Offset((col + 0.5f) * cell, (row + 0.5f) * cell)
}

@Composable
internal fun TournamentBracketScreen(
    bracket: TournamentBracket,
    rainbowBrush: Brush,
    onPlayMatch: (Int) -> Unit,
    onSimulateMatch: (Int) -> Unit,
    onNewTournament: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    onClick = onBackHome,
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f)),
                ) {
                    Text("← Home", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalGold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
                Column {
                    Text("8-Player Bracket", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = RoyalGold)
                    Text("Offline Bot Knockout", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f))
                }
            }
            OutlinedButton(
                onClick = onNewTournament,
                border = BorderStroke(1.dp, RoyalGold),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("New", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
            }
        }

        if (bracket.champion != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(rainbowBrush)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF1A1040))
                    .padding(14.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("🏆 Champion: ${bracket.champion}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = RoyalGold)
                    Text("Grand Prize: +1,200 Coins & +20 Diamonds", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }

        listOf(0 to "Quarterfinals", 1 to "Semifinals", 2 to "Grand Final").forEach { (round, title) ->
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = RoyalGold)
            bracket.matches.filter { it.round == round }.forEach { match ->
                val ready = match.winner == null && match.player1 != "TBD" && match.player2 != "TBD"
                val hasHuman = match.player1IsHuman || match.player2IsHuman
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (ready && hasHuman) rainbowBrush else Brush.linearGradient(listOf(RoyalGold.copy(alpha = 0.35f), Color.White.copy(alpha = 0.15f))))
                        .padding(1.5.dp)
                        .clip(RoundedCornerShape(12.5.dp))
                        .background(Color(0xFF0A1D4E).copy(alpha = 0.94f))
                        .padding(12.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${match.player1}  vs  ${match.player2}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                )
                                Text(
                                    text = when {
                                        match.winner != null -> "Winner: ${match.winner}"
                                        !ready -> "Waiting for previous round"
                                        hasHuman -> "Your match — play live or simulate"
                                        else -> "AI vs AI match"
                                    },
                                    fontSize = 11.sp,
                                    color = if (match.winner != null) Color(0xFF00E676) else Color.White.copy(alpha = 0.7f),
                                )
                            }
                            if (ready) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (hasHuman) {
                                        Button(
                                            onClick = { onPlayMatch(match.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853), contentColor = Color(0xFF052E16)),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        ) {
                                            Text("Play", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onSimulateMatch(match.id) },
                                        border = BorderStroke(1.dp, RoyalGold),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Text("Sim", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

@Preview(name = "Classic 100", widthDp = 390, heightDp = 760, showBackground = true, backgroundColor = 0xFF0B1C4A)
@Composable
private fun SnakesClassicPreview() {
    MaterialTheme {
        SnakesAndLaddersScreen(
            state = SnakesUiState(
                layout = SnakesLayout.CLASSIC_100,
                playerCount = 4,
                seatTypes = listOf(SeatType.HUMAN, SeatType.BOT, SeatType.BOT, SeatType.BOT),
                positions = listOf(1, 28, 56, 99),
                currentPlayerIndex = 0,
                diceValue = 6,
                isStarted = true,
                statusMessage = "Player 1's turn — roll to climb!",
            ),
            diceSkin = DiceSkin.CLASSIC,
            soundEnabled = true,
            musicEnabled = true,
            vibrationEnabled = true,
            rainbowBrush = Brush.linearGradient(listOf(Color(0xFFFF4D6D), Color(0xFFFFC107), Color(0xFF00E5FF), Color(0xFF7C4DFF))),
            onRoll = {},
            onStart = {},
            onStop = {},
            onReset = {},
            onToggleSound = {},
            onToggleMusic = {},
            onToggleVibration = {},
            onExitHome = {},
            modifier = Modifier.padding(10.dp),
        )
    }
}

@Preview(name = "Jungle Rapids", widthDp = 390, heightDp = 760, showBackground = true, backgroundColor = 0xFF0B2E22)
@Composable
private fun SnakesJunglePreview() {
    MaterialTheme {
        SnakesAndLaddersScreen(
            state = SnakesUiState(
                layout = SnakesLayout.JUNGLE,
                playerCount = 2,
                seatTypes = listOf(SeatType.HUMAN, SeatType.BOT),
                positions = listOf(15, 64),
                currentPlayerIndex = 1,
                diceValue = 4,
                isStarted = true,
                statusMessage = "P2 rolled 4 → square 64!",
            ),
            diceSkin = DiceSkin.ROYAL_GOLD,
            soundEnabled = true,
            musicEnabled = true,
            vibrationEnabled = true,
            rainbowBrush = Brush.linearGradient(listOf(Color(0xFF22C55E), Color(0xFFFACC15), Color(0xFF06B6D4))),
            onRoll = {},
            onStart = {},
            onStop = {},
            onReset = {},
            onToggleSound = {},
            onToggleMusic = {},
            onToggleVibration = {},
            onExitHome = {},
            modifier = Modifier.padding(10.dp),
        )
    }
}

@Preview(name = "Royal Palace", widthDp = 390, heightDp = 760, showBackground = true, backgroundColor = 0xFF1F0C47)
@Composable
private fun SnakesRoyalPreview() {
    MaterialTheme {
        SnakesAndLaddersScreen(
            state = SnakesUiState(
                layout = SnakesLayout.ROYAL,
                playerCount = 3,
                seatTypes = listOf(SeatType.HUMAN, SeatType.HUMAN, SeatType.BOT),
                positions = listOf(1, 1, 88),
                currentPlayerIndex = 2,
                diceValue = 5,
                isStarted = true,
                statusMessage = "P3 climbed ladder to 88!",
            ),
            diceSkin = DiceSkin.RUBY_FLAME,
            soundEnabled = true,
            musicEnabled = true,
            vibrationEnabled = true,
            rainbowBrush = Brush.linearGradient(listOf(Color(0xFFFBBF24), Color(0xFFA855F7), Color(0xFFEC4899))),
            onRoll = {},
            onStart = {},
            onStop = {},
            onReset = {},
            onToggleSound = {},
            onToggleMusic = {},
            onToggleVibration = {},
            onExitHome = {},
            modifier = Modifier.padding(10.dp),
        )
    }
}
