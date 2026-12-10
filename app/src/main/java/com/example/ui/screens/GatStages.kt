package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLang
import com.example.core.StageState
import com.example.games.GeoKind
import com.example.games.GeoQuestion
import com.example.i18n.Strings
import com.example.ui.components.FeedbackMarkBadge
import com.example.ui.theme.BrainArcadeColors
import com.example.ui.theme.LocalBrainColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val COMPARE_OPT_KEYS = listOf(
    "compare.opt.a",
    "compare.opt.b",
    "compare.opt.eq",
    "compare.opt.nei",
)

@Composable
private fun GatStageLayout(
    isLandscapeCompact: Boolean,
    contentPane: @Composable () -> Unit,
    optionsPane: @Composable () -> Unit,
) {
    if (isLandscapeCompact) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                contentPane()
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                optionsPane()
            }
        }
    } else {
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
                contentPane()
            }
            optionsPane()
        }
    }
}

/* ---------- 1. Compare Clash ---------- */
@Composable
fun CompareStage(
    state: StageState.Compare,
    lang: AppLang,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val config = LocalConfiguration.current
    val isCompactHeight = config.screenHeightDp < 480
    val isLandscapeCompact = config.screenWidthDp > config.screenHeightDp && isCompactHeight
    val q = state.question
    val tr: (String, Map<String, Any>) -> String = { k, p -> Strings.t(lang, k, p) }

    GatStageLayout(
        isLandscapeCompact = isLandscapeCompact,
        contentPane = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = if (isCompactHeight) 4.dp else 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp),
                ) {
                    if (q.givenKey != null) {
                        val givenShape = RoundedCornerShape(999.dp)
                        Box(
                            modifier = Modifier
                                .clip(givenShape)
                                .background(colors.surface2)
                                .border(1.dp, colors.border, givenShape)
                                .padding(
                                    horizontal = if (isCompactHeight) 12.dp else 16.dp,
                                    vertical = if (isCompactHeight) 5.dp else 8.dp,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tr(q.givenKey, q.givenVars),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = if (isCompactHeight) 13.sp else 15.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colors.onSurface,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp),
                    ) {
                        val cardMinH = if (isCompactHeight) 76.dp else 104.dp
                        CompareValueCard(
                            label = tr("compare.valA", emptyMap()),
                            valueText = if (q.aKey != null) tr(q.aKey, emptyMap()) else (q.aText ?: ""),
                            isLocalizedText = q.aKey != null,
                            isCompactHeight = isCompactHeight,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = cardMinH),
                        )
                        CompareValueCard(
                            label = tr("compare.valB", emptyMap()),
                            valueText = if (q.bKey != null) tr(q.bKey, emptyMap()) else (q.bText ?: ""),
                            isLocalizedText = q.bKey != null,
                            isCompactHeight = isCompactHeight,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = cardMinH),
                        )
                    }
                }
            }
        },
        optionsPane = {
            val optGap = if (isCompactHeight) 8.dp else 10.dp
            val optMinH = if (isCompactHeight) 52.dp else 64.dp
            val optBottomPad = if (isLandscapeCompact) 0.dp else if (isCompactHeight) 4.dp else 8.dp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = optBottomPad),
                verticalArrangement = Arrangement.spacedBy(optGap),
            ) {
                for (row in 0 until 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(optGap),
                    ) {
                        for (col in 0 until 2) {
                            val idx = row * 2 + col
                            val label = tr(COMPARE_OPT_KEYS[idx], emptyMap())
                            val isRight = state.revealAnswer && idx == q.answerIndex
                            val isWrong = state.revealAnswer && state.selectedIndex == idx && idx != q.answerIndex
                            val shape = RoundedCornerShape(18.dp)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .heightIn(min = optMinH)
                                    .alpha(if (isWrong) 0.65f else 1f)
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
                                    .clickable(enabled = !state.revealAnswer, role = Role.Button) { onOptionTap(idx) }
                                    .testTag("compare_opt_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(
                                        horizontal = if (isCompactHeight) 8.dp else 12.dp,
                                        vertical = if (isCompactHeight) 6.dp else 10.dp,
                                    ),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = if (isCompactHeight) 14.sp else 16.sp,
                                        lineHeight = if (isCompactHeight) 17.sp else 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = colors.onSurface,
                                    textAlign = TextAlign.Center,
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
        },
    )
}

@Composable
private fun CompareValueCard(
    label: String,
    valueText: String,
    isLocalizedText: Boolean,
    isCompactHeight: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBrainColors.current
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .shadow(4.dp, shape)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape)
            .padding(
                horizontal = if (isCompactHeight) 8.dp else 12.dp,
                vertical = if (isCompactHeight) 10.dp else 14.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 4.dp else 8.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = if (isCompactHeight) 12.sp else 13.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = colors.muted,
            textAlign = TextAlign.Center,
        )
        val valueDirection = if (isLocalizedText) LocalLayoutDirection.current else LayoutDirection.Ltr
        CompositionLocalProvider(LocalLayoutDirection provides valueDirection) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = if (isCompactHeight) 22.sp else 26.sp,
                    fontWeight = FontWeight.Black,
                ),
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/* ---------- 2. Ratio Rush ---------- */
@Composable
fun RatioStage(
    state: StageState.Ratio,
    lang: AppLang,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val config = LocalConfiguration.current
    val isCompactHeight = config.screenHeightDp < 480
    val isLandscapeCompact = config.screenWidthDp > config.screenHeightDp && isCompactHeight
    val q = state.question
    val prompt = Strings.t(lang, q.promptKey, q.promptVars)

    GatStageLayout(
        isLandscapeCompact = isLandscapeCompact,
        contentPane = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center,
            ) {
                val cardShape = RoundedCornerShape(20.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = if (isCompactHeight) 4.dp else 8.dp)
                        .shadow(4.dp, cardShape)
                        .clip(cardShape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, cardShape)
                        .padding(
                            horizontal = if (isCompactHeight) 14.dp else 20.dp,
                            vertical = if (isCompactHeight) 14.dp else 22.dp,
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 16.dp),
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (isCompactHeight) 17.sp else 20.sp,
                            lineHeight = if (isCompactHeight) 23.sp else 28.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )

                    val frac = q.barFraction
                    if (frac != null) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            val barShape = RoundedCornerShape(999.dp)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(barShape)
                                    .background(colors.surface2)
                                    .border(1.dp, colors.border, barShape),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(frac.coerceIn(0f, 1f))
                                        .clip(barShape)
                                        .background(Brush.horizontalGradient(listOf(colors.primary, colors.primary2))),
                                )
                            }
                        }
                    }
                }
            }
        },
        optionsPane = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OptionsGrid2x2(
                    options = q.options,
                    answerIndex = q.answerIndex,
                    selectedIndex = state.selectedIndex,
                    revealAnswer = state.revealAnswer,
                    tagPrefix = "ratio_opt",
                    onOptionTap = onOptionTap,
                )
            }
        },
    )
}

/* ---------- 3. Shape Sense ---------- */
@Composable
fun GeoStage(
    state: StageState.Geo,
    lang: AppLang,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val config = LocalConfiguration.current
    val isCompactHeight = config.screenHeightDp < 480
    val isLandscapeCompact = config.screenWidthDp > config.screenHeightDp && isCompactHeight
    val q = state.question
    val prompt = Strings.t(lang, q.promptKey, q.promptVars)
    val textMeasurer = rememberTextMeasurer()

    GatStageLayout(
        isLandscapeCompact = isLandscapeCompact,
        contentPane = {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val maxDiagramH = if (isLandscapeCompact) {
                    (maxHeight - 84.dp).coerceIn(96.dp, 140.dp)
                } else {
                    val overhead = if (isCompactHeight) 84.dp else 104.dp
                    (maxHeight - overhead).coerceIn(72.dp, 180.dp)
                }
                val minDiagramH = if (isLandscapeCompact) 96.dp else minOf(120.dp, maxDiagramH)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center,
                ) {
                    val cardShape = RoundedCornerShape(20.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = if (isCompactHeight) 2.dp else 6.dp)
                            .shadow(4.dp, cardShape)
                            .clip(cardShape)
                            .background(colors.surface)
                            .border(1.dp, colors.border, cardShape)
                            .padding(
                                horizontal = if (isCompactHeight) 12.dp else 16.dp,
                                vertical = if (isCompactHeight) 10.dp else 14.dp,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 10.dp),
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = if (isCompactHeight) 15.sp else 18.sp,
                                lineHeight = if (isCompactHeight) 20.sp else 25.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colors.onSurface,
                            textAlign = TextAlign.Center,
                        )

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = minDiagramH, max = maxDiagramH),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .heightIn(min = minDiagramH, max = maxDiagramH)
                                        .aspectRatio(1.5f, matchHeightConstraintsFirst = true)
                                        .testTag("geo_diagram"),
                                ) {
                                    drawGeoDiagram(
                                        q = q,
                                        colors = colors,
                                        textMeasurer = textMeasurer,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        optionsPane = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OptionsGrid2x2(
                    options = q.options,
                    answerIndex = q.answerIndex,
                    selectedIndex = state.selectedIndex,
                    revealAnswer = state.revealAnswer,
                    tagPrefix = "geo_opt",
                    onOptionTap = onOptionTap,
                )
            }
        },
    )
}

private fun DrawScope.drawGeoDiagram(
    q: GeoQuestion,
    colors: BrainArcadeColors,
    textMeasurer: TextMeasurer,
) {
    val sx = size.width / 240f
    val sy = size.height / 160f
    val s = min(sx, sy)
    val fillPrimary = colors.primary.copy(alpha = 0.24f)
    val shapeStroke = Stroke(width = 2.5f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val perimStroke = Stroke(width = 3f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val cutStroke = Stroke(width = 2.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val auxStroke = Stroke(width = 2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val arcStroke = Stroke(width = 2.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val cellStroke = Stroke(width = 2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)

    fun pt(x: Float, y: Float) = Offset(x * sx, y * sy)

    fun drawSeg(
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        color: Color = colors.onSurface,
        strokeWidth: Float = 2.5f * s,
        pathEffect: PathEffect? = null,
    ) {
        drawLine(
            color = color,
            start = pt(x1, y1),
            end = pt(x2, y2),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
            pathEffect = pathEffect,
        )
    }

    fun drawPoly(points: List<Pair<Float, Float>>, fill: Color? = fillPrimary) {
        if (points.isEmpty()) return
        val path = Path().apply {
            moveTo(points[0].first * sx, points[0].second * sy)
            for (i in 1 until points.size) {
                lineTo(points[i].first * sx, points[i].second * sy)
            }
            close()
        }
        if (fill != null) drawPath(path = path, color = fill)
        drawPath(path = path, color = colors.onSurface, style = shapeStroke)
    }

    fun drawOpenPath(points: List<Pair<Float, Float>>, color: Color = colors.primary2, stroke: Stroke = auxStroke) {
        if (points.isEmpty()) return
        val path = Path().apply {
            moveTo(points[0].first * sx, points[0].second * sy)
            for (i in 1 until points.size) {
                lineTo(points[i].first * sx, points[i].second * sy)
            }
        }
        drawPath(path = path, color = color, style = stroke)
    }

    fun drawGeoArc(
        cx: Float,
        cy: Float,
        r: Float,
        startDeg: Float,
        sweepDeg: Float,
        color: Color = colors.primary,
        stroke: Stroke = arcStroke,
    ) {
        drawArc(
            color = color,
            startAngle = startDeg,
            sweepAngle = sweepDeg,
            useCenter = false,
            topLeft = pt(cx - r, cy - r),
            size = Size(2f * r * sx, 2f * r * sy),
            style = stroke,
        )
    }

    fun drawLabel(cx: Float, cy: Float, text: String, isQuestion: Boolean = false) {
        val measured = textMeasurer.measure(
            text = text,
            style = TextStyle(
                color = colors.onSurface,
                fontSize = (if (isQuestion) 15f else 14f).sp,
                fontWeight = if (isQuestion) FontWeight.Black else FontWeight.ExtraBold,
            ),
        )
        val x = (cx * sx - measured.size.width / 2f).coerceIn(0f, (size.width - measured.size.width).coerceAtLeast(0f))
        val y = (cy * sy - measured.size.height / 2f).coerceIn(0f, (size.height - measured.size.height).coerceAtLeast(0f))
        if (isQuestion) {
            val padX = 5f * s
            val padY = 2f * s
            val badgeLeft = (x - padX).coerceAtLeast(0f)
            val badgeTop = (y - padY).coerceAtLeast(0f)
            val badgeW = (measured.size.width + padX * 2f).coerceAtMost(size.width - badgeLeft)
            val badgeH = (measured.size.height + padY * 2f).coerceAtMost(size.height - badgeTop)
            val corner = CornerRadius(6f * s, 6f * s)
            drawRoundRect(
                color = colors.surface.copy(alpha = 0.92f),
                topLeft = Offset(badgeLeft, badgeTop),
                size = Size(badgeW, badgeH),
                cornerRadius = corner,
            )
            drawRoundRect(
                color = colors.primary2,
                topLeft = Offset(badgeLeft, badgeTop),
                size = Size(badgeW, badgeH),
                cornerRadius = corner,
                style = Stroke(width = 1.4f * s),
            )
        }
        drawText(textLayoutResult = measured, topLeft = Offset(x, y))
    }

    val p = q.params
    when (q.kind) {
        GeoKind.RECT_AREA, GeoKind.RECT_PERIM -> {
            val w = (p["w"] ?: 6).toFloat()
            val h = (p["h"] ?: 4).toFloat()
            val sc = min(132f / w, 84f / h)
            val rw = max(64f, (w * sc).roundToInt().toFloat())
            val rh = max(48f, (h * sc).roundToInt().toFloat())
            val x = ((240f - rw) / 2f).roundToInt().toFloat() - 8f
            val y = ((160f - rh) / 2f).roundToInt().toFloat() - 6f
            val topLeft = pt(x, y)
            val rectSize = Size(rw * sx, rh * sy)
            if (q.kind == GeoKind.RECT_AREA) {
                drawRect(color = fillPrimary, topLeft = topLeft, size = rectSize)
                drawRect(color = colors.onSurface, topLeft = topLeft, size = rectSize, style = shapeStroke)
            } else {
                drawRect(color = colors.primary, topLeft = topLeft, size = rectSize, style = perimStroke)
            }
            drawLabel(x + rw / 2f, y + rh + 16f, "${p["w"]}")
            drawLabel(x + rw + 18f, y + rh / 2f, "${p["h"]}")
        }

        GeoKind.LINE_ANG -> {
            val a = p["a"] ?: 60
            val rad = a * PI / 180.0
            val rx = (120.0 + 82.0 * cos(rad)).toFloat()
            val ry = (120.0 - 82.0 * sin(rad)).toFloat()
            val m1 = rad / 2.0
            val m2 = (PI + rad) / 2.0
            drawSeg(28f, 120f, 212f, 120f)
            drawSeg(120f, 120f, rx, ry)
            drawGeoArc(120f, 120f, 28f, startDeg = 0f, sweepDeg = -a.toFloat(), color = colors.primary, stroke = arcStroke)
            drawGeoArc(120f, 120f, 28f, startDeg = -a.toFloat(), sweepDeg = -(180 - a).toFloat(), color = colors.primary2, stroke = auxStroke)
            drawLabel((120.0 + 48.0 * cos(m1)).toFloat(), min(104f, (120.0 - 48.0 * sin(m1)).toFloat()), "${a}°")
            drawLabel((120.0 + 48.0 * cos(m2)).toFloat(), min(104f, (120.0 - 48.0 * sin(m2)).toFloat()), "?", isQuestion = true)
        }

        GeoKind.TRI_ANG -> {
            drawPoly(listOf(48f to 132f, 192f to 132f, 114f to 30f))
            drawLabel(76f, 118f, "${p["a"]}°")
            drawLabel(162f, 118f, "${p["b"]}°")
            drawLabel(114f, 54f, "?", isQuestion = true)
        }

        GeoKind.RIGHT_TRI -> {
            drawPoly(listOf(72f to 126f, 178f to 126f, 72f to 30f))
            drawRect(color = colors.primary2, topLeft = pt(72f, 112f), size = Size(14f * sx, 14f * sy), style = auxStroke)
            drawLabel(54f, 78f, "${p["a"]}")
            drawLabel(125f, 144f, "${p["b"]}")
        }

        GeoKind.GRID_FRAC -> {
            val rows = p["rows"] ?: 2
            val cols = p["cols"] ?: 2
            val shaded = p["shaded"] ?: 1
            val sz = min(176 / cols, 112 / rows).toFloat()
            val ox = ((240f - sz * cols) / 2f).roundToInt().toFloat()
            val oy = ((160f - sz * rows) / 2f).roundToInt().toFloat()
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val on = r * cols + c < shaded
                    val topLeft = pt(ox + c * sz, oy + r * sz)
                    val cellSize = Size(sz * sx, sz * sy)
                    drawRect(color = if (on) colors.primary else colors.surface2, topLeft = topLeft, size = cellSize)
                    drawRect(color = colors.onSurface, topLeft = topLeft, size = cellSize, style = cellStroke)
                }
            }
        }

        GeoKind.EXT_ANG -> {
            drawPoly(listOf(38f to 124f, 146f to 124f, 96f to 36f))
            drawSeg(146f, 124f, 212f, 124f)
            val sweepDeg = Math.toDegrees(atan2(-88.0, -50.0)).toFloat()
            drawGeoArc(146f, 124f, 24f, startDeg = 0f, sweepDeg = sweepDeg, color = colors.primary, stroke = arcStroke)
            drawLabel(95f, 62f, "${p["a"]}°")
            drawLabel(64f, 110f, "${p["b"]}°")
            drawLabel(174f, 104f, "?", isQuestion = true)
        }

        GeoKind.ISO_ANG -> {
            drawPoly(listOf(58f to 134f, 182f to 134f, 120f to 26f))
            drawSeg(83f, 76f, 95f, 84f, color = colors.primary2, strokeWidth = 2f * s)
            drawSeg(157f, 76f, 145f, 84f, color = colors.primary2, strokeWidth = 2f * s)
            drawLabel(120f, 56f, "${p["v"]}°")
            drawLabel(86f, 120f, "?", isQuestion = true)
        }

        GeoKind.PAR_ANG -> {
            drawSeg(28f, 48f, 212f, 48f)
            drawSeg(28f, 112f, 212f, 112f)
            drawSeg(74f, 144f, 166f, 16f)
            drawOpenPath(listOf(46f to 44f, 54f to 48f, 46f to 52f))
            drawOpenPath(listOf(46f to 108f, 54f to 112f, 46f to 116f))
            val downLeftDeg = Math.toDegrees(atan2(128.0, -92.0)).toFloat()
            val acuteSweep = -(180f - downLeftDeg)
            if ((p["isAlt"] ?: 1) == 1) {
                drawGeoArc(143f, 48f, 24f, startDeg = 180f, sweepDeg = acuteSweep, color = colors.primary, stroke = arcStroke)
                drawGeoArc(97f, 112f, 24f, startDeg = 0f, sweepDeg = acuteSweep, color = colors.primary2, stroke = auxStroke)
                drawLabel(116f, 62f, "${p["a"]}°")
                drawLabel(124f, 98f, "?", isQuestion = true)
            } else {
                drawGeoArc(97f, 112f, 24f, startDeg = 0f, sweepDeg = acuteSweep, color = colors.primary, stroke = arcStroke)
                drawGeoArc(143f, 48f, 24f, startDeg = downLeftDeg, sweepDeg = -downLeftDeg, color = colors.primary2, stroke = auxStroke)
                drawLabel(124f, 98f, "${p["a"]}°")
                drawLabel(162f, 68f, "?", isQuestion = true)
            }
        }

        GeoKind.FRAME -> {
            drawRect(color = fillPrimary, topLeft = pt(42f, 30f), size = Size(156f * sx, 100f * sy))
            drawRect(color = colors.onSurface, topLeft = pt(42f, 30f), size = Size(156f * sx, 100f * sy), style = shapeStroke)
            drawRect(color = colors.surface, topLeft = pt(78f, 56f), size = Size(84f * sx, 48f * sy))
            drawRect(color = colors.onSurface, topLeft = pt(78f, 56f), size = Size(84f * sx, 48f * sy), style = cutStroke)
            drawLabel(120f, 18f, "${p["W"]}")
            drawLabel(26f, 80f, "${p["H"]}")
            drawLabel(120f, 68f, "${p["w"]}")
            drawLabel(148f, 80f, "${p["h"]}")
        }

        GeoKind.PYTH -> {
            drawPoly(listOf(68f to 128f, 176f to 128f, 68f to 32f))
            drawRect(color = colors.primary2, topLeft = pt(68f, 114f), size = Size(14f * sx, 14f * sy), style = auxStroke)
            drawLabel(50f, 80f, "${p["a"]}")
            drawLabel(122f, 144f, "${p["b"]}")
            drawLabel(134f, 70f, "?", isQuestion = true)
        }

        GeoKind.INSCRIBED_TRI -> {
            drawRect(color = colors.onSurface, topLeft = pt(45f, 32f), size = Size(150f * sx, 96f * sy), style = shapeStroke)
            drawPoly(listOf(45f to 128f, 195f to 128f, 135f to 32f))
            drawSeg(
                135f,
                32f,
                135f,
                128f,
                color = colors.primary2,
                strokeWidth = 2f * s,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * s, 4f * s)),
            )
            drawLabel(120f, 144f, "${p["w"]}")
            drawLabel(28f, 80f, "${p["h"]}")
        }

        GeoKind.CIRCLE_SQ -> {
            drawRect(color = colors.onSurface, topLeft = pt(74f, 24f), size = Size(92f * sx, 92f * sy), style = shapeStroke)
            val center = pt(120f, 70f)
            val r = 46f * s
            drawCircle(color = fillPrimary, radius = r, center = center)
            drawCircle(color = colors.onSurface, radius = r, center = center, style = shapeStroke)
            drawLabel(120f, 134f, "${p["s"]}")
        }
    }
}

/* ---------- 4. Power Trick ---------- */

private val EXPONENT_PATTERN = Regex("\\^([+\\-−]?\\d+)")

/** Renders `b^e` exponent segments using Compose `BaselineShift.Superscript`. */
fun richExponent(text: String, supFontSize: TextUnit = 18.sp): AnnotatedString {
    if ('^' !in text) return AnnotatedString(text)
    return buildAnnotatedString {
        var cursor = 0
        for (match in EXPONENT_PATTERN.findAll(text)) {
            if (match.range.first > cursor) {
                append(text.substring(cursor, match.range.first))
            }
            withStyle(
                SpanStyle(
                    baselineShift = BaselineShift.Superscript,
                    fontSize = supFontSize,
                    fontWeight = FontWeight.Bold,
                ),
            ) {
                append(match.groupValues[1])
            }
            cursor = match.range.last + 1
        }
        if (cursor < text.length) {
            append(text.substring(cursor))
        }
    }
}

@Composable
fun PowerStage(
    state: StageState.Power,
    lang: AppLang,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val config = LocalConfiguration.current
    val isCompactHeight = config.screenHeightDp < 480
    val isLandscapeCompact = config.screenWidthDp > config.screenHeightDp && isCompactHeight
    val q = state.question
    val prompt = Strings.t(lang, q.promptKey, q.promptVars)

    GatStageLayout(
        isLandscapeCompact = isLandscapeCompact,
        contentPane = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center,
            ) {
                val cardShape = RoundedCornerShape(20.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = if (isCompactHeight) 4.dp else 8.dp)
                        .shadow(4.dp, cardShape)
                        .clip(cardShape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, cardShape)
                        .padding(
                            horizontal = if (isCompactHeight) 14.dp else 20.dp,
                            vertical = if (isCompactHeight) 14.dp else 22.dp,
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 14.dp),
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (isCompactHeight) 16.sp else 19.sp,
                            lineHeight = if (isCompactHeight) 22.sp else 26.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = richExponent(q.expr, supFontSize = if (isCompactHeight) 15.sp else 18.sp),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = if (isCompactHeight) 24.sp else 30.sp,
                                lineHeight = if (isCompactHeight) 30.sp else 38.sp,
                                fontWeight = FontWeight.Black,
                            ),
                            color = colors.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("power_expr"),
                        )
                    }
                }
            }
        },
        optionsPane = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OptionsGrid2x2(
                    options = q.options,
                    answerIndex = q.answerIndex,
                    selectedIndex = state.selectedIndex,
                    revealAnswer = state.revealAnswer,
                    tagPrefix = "power_opt",
                    onOptionTap = onOptionTap,
                    formatOption = { richExponent(it, supFontSize = if (isCompactHeight) 14.sp else 19.sp) },
                )
            }
        },
    )
}
