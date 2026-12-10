package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.core.AppLang
import com.example.core.ReactPhase
import com.example.core.StageState
import com.example.games.SpeedKind
import com.example.games.WordKind
import com.example.i18n.Strings
import com.example.ui.components.FeedbackMarkBadge
import com.example.ui.theme.LocalBrainColors
import com.example.ui.theme.mixWith
import kotlin.math.roundToInt

/* ---------- 1. Memory Echo ---------- */
@Composable
fun MemoryStage(
    state: StageState.Memory,
    onTileTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val n = state.gridSize
    val cells = n * n

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val boardSize = min(maxWidth, maxHeight).coerceAtMost(420.dp)
            Column(
                modifier = Modifier.size(boardSize),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (row in 0 until n) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (col in 0 until n) {
                            val idx = row * n + col
                            val hue = (idx * 360f) / cells.toFloat()
                            val isLit = state.litIndex == idx
                            val isWrong = state.wrongIndex == idx
                            val isHint = state.hintIndex == idx

                            val tileBg = when {
                                isWrong -> colors.surface.mixWith(colors.danger, 0.45f)
                                isLit || isHint -> Color.hsl(hue, 0.95f, 0.58f)
                                else -> Color.hsl(hue, colors.tileSat, colors.tileLight)
                            }
                            val borderColor = when {
                                isWrong -> colors.danger
                                isHint -> colors.onSurface
                                else -> Color.Transparent
                            }
                            val shape = RoundedCornerShape(16.dp)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .shadow(
                                        elevation = if (isLit || isHint) 14.dp else 3.dp,
                                        shape = shape,
                                        ambientColor = tileBg,
                                        spotColor = tileBg,
                                    )
                                    .clip(shape)
                                    .background(tileBg)
                                    .then(
                                        if (borderColor != Color.Transparent) {
                                            Modifier.border(4.dp, borderColor, shape)
                                        } else {
                                            Modifier.border(1.dp, colors.bevelLight.copy(alpha = 0.25f), shape)
                                        }
                                    )
                                    .clickable(enabled = !state.isWatching) { onTileTap(idx) }
                                    .testTag("memory_tile_$idx"),
                            ) {
                                if (isWrong) {
                                    FeedbackMarkBadge(
                                        isCorrect = false,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp),
                                    )
                                } else if (isHint) {
                                    FeedbackMarkBadge(
                                        isCorrect = true,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ---------- 2. Color Clash ---------- */
@Composable
fun ClashStage(
    state: StageState.Clash,
    lang: AppLang,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val q = state.question
    val wordText = if (lang == AppLang.AR) q.word.ar else q.word.en

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = wordText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = if (lang == AppLang.AR) 0.sp else 2.sp,
                ),
                color = q.ink.color,
                textAlign = TextAlign.Center,
            )
        }

        val rows = when (q.k) {
            4 -> q.order.chunked(2)
            else -> q.order.chunked(3)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            var runningIdx = 0
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                ) {
                    rowItems.forEach { colItem ->
                        val i = runningIdx++
                        val isRight = state.revealAnswer && i == q.answerIndex
                        val isWrong = state.revealAnswer && state.selectedIndex == i && i != q.answerIndex
                        val shape = RoundedCornerShape(20.dp)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(86.dp)
                                .alpha(if (isWrong) 0.65f else 1f)
                                .shadow(
                                    elevation = if (isRight) 12.dp else 5.dp,
                                    shape = shape,
                                    ambientColor = if (isRight) colors.success else colors.bevelDark,
                                    spotColor = if (isRight) colors.success else colors.bevelDark,
                                )
                                .clip(shape)
                                .background(colItem.color)
                                .then(
                                    when {
                                        isRight -> Modifier.border(5.dp, colors.success, shape)
                                        isWrong -> Modifier.border(5.dp, colors.danger, shape)
                                        else -> Modifier.border(1.dp, colors.bevelLight, shape)
                                    }
                                )
                                .clickable(enabled = !state.revealAnswer) { onOptionTap(i) }
                                .testTag("clash_opt_$i"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = colItem.symbol,
                                fontSize = 36.sp,
                                color = colors.onAccentSymbol,
                            )
                            if (isRight || isWrong) {
                                FeedbackMarkBadge(
                                    isCorrect = isRight,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ---------- 3. Pattern Pop ---------- */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatternStage(
    state: StageState.Pattern,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val p = state.puzzle

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    p.shown.forEach { item ->
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 56.dp, minHeight = 56.dp)
                                .shadow(4.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = item,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.onSurface,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 56.dp, minHeight = 56.dp)
                            .shadow(6.dp, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(colors.primary, colors.primary2)))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "?",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            color = colors.onPrimary,
                        )
                    }
                }
            }

            OptionsGrid2x2(
                options = p.options,
                answerIndex = p.answerIndex,
                selectedIndex = state.selectedIndex,
                revealAnswer = state.revealAnswer,
                tagPrefix = "pattern_opt",
                onOptionTap = onOptionTap,
            )
        }
    }
}

/* ---------- 4. Star Catcher ---------- */
@Composable
fun CatchStage(
    state: StageState.Catch,
    onItemTap: (Long) -> Unit,
) {
    val colors = LocalBrainColors.current
    val shakeX = remember { Animatable(0f) }

    LaunchedEffect(state.shakeNonce) {
        if (state.shakeNonce > 0) {
            shakeX.snapTo(-12f)
            shakeX.animateTo(12f, tween(70))
            shakeX.animateTo(-8f, tween(70))
            shakeX.animateTo(0f, tween(80))
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val shape = RoundedCornerShape(20.dp)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = shakeX.value }
                .shadow(5.dp, shape)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(colors.sky1, colors.sky2)))
                .border(1.dp, colors.border, shape)
                .testTag("catch_sky_stage"),
        ) {
            val itemSizeDp = 64.dp
            val maxW = constraints.maxWidth.toFloat()
            val maxH = constraints.maxHeight.toFloat()
            val itemPx = with(androidx.compose.ui.platform.LocalDensity.current) { itemSizeDp.toPx() }
            val usableW = (maxW - itemPx).coerceAtLeast(1f)

            state.items.forEach { it ->
                val x = (it.xFraction * usableW).roundToInt()
                val y = (it.yFraction * maxH).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(x, y) }
                        .size(itemSizeDp)
                        .clickable { onItemTap(it.id) }
                        .testTag("catch_item_${it.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = it.emoji, fontSize = 42.sp)
                }
            }

            state.popups.forEach { pop ->
                val x = (pop.xFraction * usableW).roundToInt()
                val y = ((pop.yFraction * maxH) - 24f).roundToInt()
                Text(
                    text = pop.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = if (pop.isGood) colors.success else colors.danger,
                    modifier = Modifier.offset { IntOffset(x, y) },
                )
            }
        }
    }
}

/* ---------- 5. Odd One Out ---------- */
@Composable
fun OddStage(
    state: StageState.Odd,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val q = state.question

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val boardSize = min(maxWidth, maxHeight).coerceAtMost(430.dp)
            val fontSizeSp = (boardSize.value / q.n * 0.48f).coerceIn(18f, 44f).sp
            val gap = if (q.n >= 5) 6.dp else 8.dp

            Column(
                modifier = Modifier.size(boardSize),
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                for (row in 0 until q.n) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        for (col in 0 until q.n) {
                            val idx = row * q.n + col
                            val symbol = if (idx == q.oddIndex) q.odd else q.base
                            val isRight = state.revealAnswer && idx == q.oddIndex
                            val isWrong = state.revealAnswer && state.selectedIndex == idx && idx != q.oddIndex
                            val shape = RoundedCornerShape(12.dp)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .alpha(if (isWrong) 0.7f else 1f)
                                    .shadow(if (isRight) 10.dp else 3.dp, shape)
                                    .clip(shape)
                                    .background(colors.surface)
                                    .border(
                                        width = if (isRight || isWrong) 4.dp else 1.dp,
                                        color = when {
                                            isRight -> colors.success
                                            isWrong -> colors.danger
                                            else -> colors.border
                                        },
                                        shape = shape,
                                    )
                                    .clickable(enabled = !state.revealAnswer) { onOptionTap(idx) }
                                    .testTag("odd_cell_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = symbol,
                                    fontSize = fontSizeSp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                if (isRight || isWrong) {
                                    FeedbackMarkBadge(
                                        isCorrect = isRight,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ---------- 6. Mirror Match ---------- */
@Composable
fun MirrorStage(
    state: StageState.Mirror,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val pz = state.puzzle

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            /* Target shape card */
            Box(
                modifier = Modifier
                    .size(148.dp)
                    .shadow(5.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                MiniShapeGrid(cells = pz.target, g = pz.g, modifier = Modifier.fillMaxSize())
            }

            Spacer(modifier = Modifier.height(12.dp))

            /* 2x2 Option grids */
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                for (row in 0 until 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        for (col in 0 until 2) {
                            val idx = row * 2 + col
                            val opt = pz.options.getOrNull(idx) ?: continue
                            val isRight = state.revealAnswer && idx == pz.answerIndex
                            val isWrong = state.revealAnswer && state.selectedIndex == idx && idx != pz.answerIndex
                            val shape = RoundedCornerShape(16.dp)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.15f)
                                    .alpha(if (isWrong) 0.65f else 1f)
                                    .shadow(if (isRight) 10.dp else 5.dp, shape)
                                    .clip(shape)
                                    .background(colors.surface)
                                    .border(
                                        width = if (isRight || isWrong) 5.dp else 1.dp,
                                        color = when {
                                            isRight -> colors.success
                                            isWrong -> colors.danger
                                            else -> colors.border
                                        },
                                        shape = shape,
                                    )
                                    .clickable(enabled = !state.revealAnswer) { onOptionTap(idx) }
                                    .testTag("mirror_opt_$idx")
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                MiniShapeGrid(
                                    cells = opt.cells,
                                    g = pz.g,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .aspectRatio(1f),
                                )
                                if (isRight || isWrong) {
                                    FeedbackMarkBadge(
                                        isCorrect = isRight,
                                        modifier = Modifier.align(Alignment.TopEnd),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniShapeGrid(
    cells: List<Boolean>,
    g: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBrainColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        for (r in 0 until g) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                for (c in 0 until g) {
                    val filled = cells.getOrElse(r * g + c) { false }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (filled) {
                                    Brush.linearGradient(listOf(colors.primary, colors.primary2))
                                } else {
                                    Brush.linearGradient(listOf(colors.surface2, colors.surface2))
                                }
                            ),
                    )
                }
            }
        }
    }
}

/* ---------- 7. Number Dash (Math) ---------- */
@Composable
fun MathStage(
    state: StageState.Math,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val m = state.question

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${m.expression} = ?",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                )
            }

            OptionsGrid2x2(
                options = m.options,
                answerIndex = m.answerIndex,
                selectedIndex = state.selectedIndex,
                revealAnswer = state.revealAnswer,
                tagPrefix = "math_opt",
                onOptionTap = onOptionTap,
            )
        }
    }
}

/* ---------- 8. Light Switch ---------- */
@Composable
fun LightsStage(
    state: StageState.Lights,
    onTileTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val n = state.gridSize

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val boardSize = min(maxWidth, maxHeight).coerceAtMost(400.dp)
            Column(
                modifier = Modifier.size(boardSize),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (row in 0 until n) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (col in 0 until n) {
                            val idx = row * n + col
                            val isOn = state.board.getOrElse(idx) { false }
                            val shape = RoundedCornerShape(16.dp)
                            val bgBrush = if (isOn) {
                                Brush.linearGradient(listOf(colors.lightOn1, colors.lightOn2))
                            } else {
                                Brush.linearGradient(listOf(colors.surface2, colors.surface2))
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .shadow(
                                        elevation = if (isOn) 14.dp else 2.dp,
                                        shape = shape,
                                        ambientColor = if (isOn) colors.lightGlow else colors.bevelSoft,
                                        spotColor = if (isOn) colors.lightGlow else colors.bevelSoft,
                                    )
                                    .clip(shape)
                                    .background(bgBrush)
                                    .border(
                                        width = 1.dp,
                                        color = if (isOn) colors.bevelLight else colors.border,
                                        shape = shape,
                                    )
                                    .clickable(enabled = !state.locked) { onTileTap(idx) }
                                    .testTag("light_tile_$idx"),
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ---------- 13–16. Word Woods Stage ---------- */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordStage(
    state: StageState.Word,
    lang: AppLang,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val q = state.question
    val wordDir = if (lang == AppLang.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            when (q.kind) {
                WordKind.LETTER -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        if (!q.emoji.isNullOrEmpty()) {
                            Text(
                                text = q.emoji,
                                fontSize = 64.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides wordDir) {
                            val tileCount = q.tiles.size.coerceAtLeast(1)
                            val tileW = (320f / tileCount).coerceIn(30f, 48.dp.value).dp
                            val tileFont = (tileW.value * 0.56f).coerceIn(18f, 28f).sp
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                q.tiles.forEach { ch ->
                                    val isGap = ch == "_"
                                    val shape = RoundedCornerShape(12.dp)
                                    Box(
                                        modifier = Modifier
                                            .size(width = tileW, height = 54.dp)
                                            .shadow(if (isGap) 6.dp else 3.dp, shape)
                                            .clip(shape)
                                            .background(if (isGap) colors.surface2 else colors.surface)
                                            .border(
                                                width = if (isGap) 2.5.dp else 1.dp,
                                                color = if (isGap) colors.primary else colors.border,
                                                shape = shape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = ch,
                                            fontSize = tileFont,
                                            fontWeight = FontWeight.Black,
                                            color = if (isGap) colors.primary else colors.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                WordKind.OPPOSITE -> {
                    Text(
                        text = "${q.prompt.orEmpty()} ↔ ?",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Black,
                        ),
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }

                WordKind.SYNONYM -> {
                    Text(
                        text = "${q.prompt.orEmpty()} = ?",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Black,
                        ),
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }

                WordKind.ODD_WORD -> {
                    Text(
                        text = "🧺",
                        fontSize = 68.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        OptionsGrid2x2(
            options = q.options,
            answerIndex = q.answerIndex,
            selectedIndex = state.selectedIndex,
            revealAnswer = state.revealAnswer,
            tagPrefix = "word_opt",
            onOptionTap = onOptionTap,
        )
    }
}

/* ---------- 17–19. Speed Track Stage (Arrows, Flash Count, Speed Match) ---------- */
@Composable
fun SpeedStage(
    state: StageState.Speed,
    lang: AppLang,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val q = state.question
    val displayOptions = remember(q.options, q.kind, lang) {
        if (q.kind == SpeedKind.MATCH) {
            q.options.map { key -> Strings.t(lang, key) }
        } else {
            q.options
        }
    }
    val buttonsEnabled = !state.revealAnswer && !(q.kind == SpeedKind.FLASH && state.dotsVisible)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            when (q.kind) {
                SpeedKind.ARROWS -> {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        val mid = q.items.size / 2
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            q.items.forEachIndexed { idx, arrow ->
                                val isCenter = idx == mid
                                val shape = RoundedCornerShape(14.dp)
                                Box(
                                    modifier = Modifier
                                        .size(if (isCenter) 56.dp else 44.dp)
                                        .clip(shape)
                                        .background(if (isCenter) colors.surface else Color.Transparent)
                                        .then(
                                            if (isCenter) Modifier.border(2.5.dp, colors.primary, shape)
                                            else Modifier
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = arrow,
                                        fontSize = if (isCenter) 36.sp else 30.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isCenter) colors.primary else colors.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                SpeedKind.FLASH -> {
                    val shape = RoundedCornerShape(22.dp)
                    Box(
                        modifier = Modifier
                            .size(230.dp)
                            .shadow(6.dp, shape)
                            .clip(shape)
                            .background(colors.surface)
                            .border(1.5.dp, colors.border, shape)
                            .padding(14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (state.dotsVisible) {
                            val dotColor = colors.primary
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = (size.minDimension * 0.055f).coerceAtLeast(8f)
                                q.dots.forEach { (fx, fy) ->
                                    drawCircle(
                                        color = dotColor,
                                        radius = r,
                                        center = Offset(fx * size.width, fy * size.height),
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "?",
                                fontSize = 54.sp,
                                fontWeight = FontWeight.Black,
                                color = colors.muted,
                            )
                        }
                    }
                }

                SpeedKind.MATCH -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val shape = RoundedCornerShape(24.dp)
                        Box(
                            modifier = Modifier
                                .size(164.dp)
                                .shadow(8.dp, shape)
                                .clip(shape)
                                .background(colors.surface)
                                .border(2.dp, colors.border, shape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = q.items.firstOrNull().orEmpty(),
                                fontSize = 82.sp,
                                fontWeight = FontWeight.Black,
                                color = colors.primary,
                            )
                        }
                        if (!q.hint.isNullOrEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.surface2)
                                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = q.hint,
                                    fontSize = 24.sp,
                                    color = colors.muted,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (displayOptions.isNotEmpty()) {
            val gridDir = if (q.kind == SpeedKind.MATCH) LocalLayoutDirection.current else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides gridDir) {
                OptionsGrid2x2(
                    options = displayOptions,
                    answerIndex = q.answerIndex,
                    selectedIndex = state.selectedIndex,
                    revealAnswer = state.revealAnswer,
                    tagPrefix = "speed_opt",
                    enabled = buttonsEnabled,
                    onOptionTap = onOptionTap,
                )
            }
        } else {
            Spacer(modifier = Modifier.height(94.dp))
        }
    }
}

/* ---------- 20. Reaction Tap Stage ---------- */
@Composable
fun ReactStage(
    state: StageState.React,
    lang: AppLang,
    onReactTap: () -> Unit,
) {
    val colors = LocalBrainColors.current
    val isGreen = state.phase == ReactPhase.GO || state.phase == ReactPhase.HIT
    val padColor = if (isGreen) colors.success else colors.danger
    val label = when (state.phase) {
        ReactPhase.WAIT -> Strings.t(lang, "react.wait")
        ReactPhase.GO -> Strings.t(lang, "react.go")
        ReactPhase.EARLY -> Strings.t(lang, "react.early")
        ReactPhase.SLOW -> Strings.t(lang, "react.slow")
        ReactPhase.HIT -> Strings.t(lang, "react.ms", mapOf("ms" to (state.reactMs ?: 0L)))
    }
    val canTap = state.phase == ReactPhase.WAIT || state.phase == ReactPhase.GO
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp)
            .shadow(12.dp, shape, ambientColor = padColor, spotColor = padColor)
            .clip(shape)
            .background(padColor)
            .border(3.dp, colors.bevelLight.copy(alpha = 0.45f), shape)
            .clickable(enabled = canTap) { onReactTap() }
            .testTag("react_pad"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
            ),
            color = colors.onPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
    }
}

/* ---------- Shared Options Grid (2x2 or 1x2) ---------- */
@Composable
private fun OptionsGrid2x2(
    options: List<String>,
    answerIndex: Int,
    selectedIndex: Int?,
    revealAnswer: Boolean,
    tagPrefix: String,
    enabled: Boolean = !revealAnswer,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val rowCount = if (options.size <= 2) 1 else 2
    val maxLen = options.maxOfOrNull { it.length } ?: 1
    val fontSize = when {
        maxLen <= 2 -> 32.sp
        maxLen <= 6 -> 24.sp
        else -> 20.sp
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        for (row in 0 until rowCount) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                for (col in 0 until 2) {
                    val idx = row * 2 + col
                    val text = options.getOrNull(idx) ?: continue
                    val isRight = revealAnswer && idx == answerIndex
                    val isWrong = revealAnswer && selectedIndex == idx && idx != answerIndex
                    val shape = RoundedCornerShape(20.dp)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(86.dp)
                            .alpha(if (isWrong) 0.65f else if (!enabled && !revealAnswer) 0.6f else 1f)
                            .shadow(
                                elevation = if (isRight) 12.dp else 5.dp,
                                shape = shape,
                                ambientColor = if (isRight) colors.success else colors.primary,
                                spotColor = if (isRight) colors.success else colors.primary,
                            )
                            .clip(shape)
                            .background(colors.surface)
                            .border(
                                width = if (isRight || isWrong) 5.dp else 1.dp,
                                color = when {
                                    isRight -> colors.success
                                    isWrong -> colors.danger
                                    else -> colors.border
                                },
                                shape = shape,
                            )
                            .clickable(enabled = enabled && !revealAnswer) { onOptionTap(idx) }
                            .testTag("${tagPrefix}_$idx")
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = text,
                            fontSize = fontSize,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (isRight || isWrong) {
                            FeedbackMarkBadge(
                                isCorrect = isRight,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
