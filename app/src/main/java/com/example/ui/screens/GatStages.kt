package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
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

private val caretExponentRegex = Regex("\\^\\(?(-?[0-9a-zA-Z+\\-]+)\\)?")

fun richExponent(text: String, expFontSize: TextUnit = 18.sp): AnnotatedString {
    if (!text.contains('^')) return AnnotatedString(text)
    return buildAnnotatedString {
        var lastIdx = 0
        for (match in caretExponentRegex.findAll(text)) {
            if (match.range.first > lastIdx) {
                append(text.substring(lastIdx, match.range.first))
            }
            pushStyle(
                SpanStyle(
                    baselineShift = BaselineShift.Superscript,
                    fontSize = expFontSize,
                    fontWeight = FontWeight.Bold,
                )
            )
            append(match.groupValues[1])
            pop()
            lastIdx = match.range.last + 1
        }
        if (lastIdx < text.length) {
            append(text.substring(lastIdx))
        }
    }
}

@Composable
private fun GatStageLayout(
    topContent: @Composable () -> Unit,
    bottomContent: @Composable () -> Unit,
) {
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.screenWidthDp > cfg.screenHeightDp && cfg.screenHeightDp < 520

    if (isLandscape) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                topContent()
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                bottomContent()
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
                topContent()
            }
            bottomContent()
        }
    }
}

/* ---------- 9. Compare Clash (المقارنة الكمية) ---------- */
@Composable
fun CompareStage(
    state: StageState.Compare,
    lang: AppLang,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val cfg = LocalConfiguration.current
    val compact = cfg.screenHeightDp < 680
    val q = state.question
    val tr: (String, Map<String, Any>) -> String = { k, p -> Strings.t(lang, k, p) }

    GatStageLayout(
        topContent = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (q.givenKey != null) {
                    Box(
                        modifier = Modifier
                            .shadow(4.dp, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surface2)
                            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = if (compact) 6.dp else 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tr(q.givenKey, q.givenVars),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (compact) 15.sp else 17.sp,
                            ),
                            color = colors.primary2,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val aDisplay = q.aKey?.let { tr(it, emptyMap()) } ?: q.aText ?: ""
                    val bDisplay = q.bKey?.let { tr(it, emptyMap()) } ?: q.bText ?: ""

                    CompareValueCard(
                        title = tr("compare.valA", emptyMap()),
                        value = aDisplay,
                        forceLtr = q.aKey == null,
                        compact = compact,
                        modifier = Modifier.weight(1f),
                    )
                    CompareValueCard(
                        title = tr("compare.valB", emptyMap()),
                        value = bDisplay,
                        forceLtr = q.bKey == null,
                        compact = compact,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        bottomContent = {
            val optKeys = listOf("compare.opt.a", "compare.opt.b", "compare.opt.eq", "compare.opt.nei")
            val btnHeight = if (compact) 64.dp else 78.dp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
            ) {
                for (row in 0 until 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
                    ) {
                        for (col in 0 until 2) {
                            val idx = row * 2 + col
                            val label = tr(optKeys[idx], emptyMap())
                            val isRight = state.revealAnswer && idx == q.answerIndex
                            val isWrong = state.revealAnswer && state.selectedIndex == idx && idx != q.answerIndex
                            val shape = RoundedCornerShape(18.dp)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = btnHeight)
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
                                    .clickable(enabled = !state.revealAnswer) { onOptionTap(idx) }
                                    .testTag("compare_opt_$idx")
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    fontSize = if (idx == 3) (if (compact) 16.sp else 18.sp) else (if (compact) 20.sp else 22.sp),
                                    lineHeight = if (idx == 3) 21.sp else 25.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                if (isRight || isWrong) {
                                    FeedbackMarkBadge(
                                        isCorrect = isRight,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp),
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
    title: String,
    value: String,
    forceLtr: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBrainColors.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = if (compact) 104.dp else 134.dp)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape)
            .padding(horizontal = 10.dp, vertical = if (compact) 10.dp else 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 13.sp else 14.sp,
            ),
            color = colors.muted,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        val content: @Composable () -> Unit = {
            Text(
                text = richExponent(value, if (compact) 16.sp else 18.sp),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = if (compact) 24.sp else 28.sp,
                    lineHeight = if (compact) 28.sp else 32.sp,
                ),
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
        }
        if (forceLtr) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                content()
            }
        } else {
            content()
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}

/* ---------- 10. Ratio Rush (سباق النسب) ---------- */
@Composable
fun RatioStage(
    state: StageState.Ratio,
    lang: AppLang,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val cfg = LocalConfiguration.current
    val compact = cfg.screenHeightDp < 680
    val q = state.question
    val prompt = Strings.t(lang, q.promptKey, q.promptVars)

    GatStageLayout(
        topContent = {
            val shape = RoundedCornerShape(20.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, shape)
                    .clip(shape)
                    .background(colors.surface)
                    .border(1.dp, colors.border, shape)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = if (compact) 14.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 16.dp),
            ) {
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (compact) 20.sp else 23.sp,
                        lineHeight = if (compact) 27.sp else 31.sp,
                    ),
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                )

                if (q.barFraction != null) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .height(if (compact) 14.dp else 18.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(colors.surface2)
                                .border(1.dp, colors.border, RoundedCornerShape(9.dp)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(q.barFraction.coerceIn(0.05f, 1f))
                                    .background(
                                        Brush.horizontalGradient(listOf(colors.primary, colors.primary2))
                                    ),
                            )
                        }
                    }
                }
            }
        },
        bottomContent = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                GatOptionsGrid2x2(
                    options = q.options,
                    answerIndex = q.answerIndex,
                    selectedIndex = state.selectedIndex,
                    revealAnswer = state.revealAnswer,
                    tagPrefix = "ratio_opt",
                    compact = compact,
                    onOptionTap = onOptionTap,
                )
            }
        },
    )
}

/* ---------- 11. Shape Sense (حس الأشكال) ---------- */
@Composable
fun GeoStage(
    state: StageState.Geo,
    lang: AppLang,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val cfg = LocalConfiguration.current
    val compact = cfg.screenHeightDp < 680
    val isLandscape = cfg.screenWidthDp > cfg.screenHeightDp && cfg.screenHeightDp < 520
    val q = state.question
    val prompt = Strings.t(lang, q.promptKey, q.promptVars)
    val textMeasurer = rememberTextMeasurer()

    GatStageLayout(
        topContent = {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                val maxDiagH = when {
                    isLandscape -> (maxHeight - 54.dp).coerceIn(84.dp, 160.dp)
                    compact -> (maxHeight - 58.dp).coerceIn(92.dp, 136.dp)
                    else -> (maxHeight - 68.dp).coerceIn(110.dp, 168.dp)
                }
                val diagW = min(maxWidth - 28.dp, maxDiagH * 1.5f).coerceIn(135.dp, 248.dp)
                val shape = RoundedCornerShape(20.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, shape)
                        .clip(shape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, shape)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp),
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (compact) 16.sp else 18.sp,
                            lineHeight = if (compact) 21.sp else 24.sp,
                        ),
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .size(width = diagW, height = maxDiagH)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.surface2)
                                .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                                .padding(4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("geo_diagram")
                            ) {
                                drawGeoDiagram(q, colors, textMeasurer)
                            }
                        }
                    }
                }
            }
        },
        bottomContent = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                GatOptionsGrid2x2(
                    options = q.options,
                    answerIndex = q.answerIndex,
                    selectedIndex = state.selectedIndex,
                    revealAnswer = state.revealAnswer,
                    tagPrefix = "geo_opt",
                    compact = compact,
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
    // Reference coordinate system: 240 x 160
    val s = min(size.width / 240f, size.height / 160f)
    val ox = (size.width - 240f * s) / 2f
    val oy = (size.height - 160f * s) / 2f

    fun pt(x: Float, y: Float): Offset = Offset(ox + x * s, oy + y * s)

    val strokeMain = Stroke(
        width = max(2.2f, 3f * s),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
    )
    val strokeAccent = Stroke(
        width = max(2f, 2.5f * s),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
    )

    fun drawLabel(
        x: Float,
        y: Float,
        text: String,
        highlight: Boolean = false,
    ) {
        val style = TextStyle(
            fontSize = (if (highlight) 15f else 14f).sp,
            fontWeight = if (highlight) FontWeight.Black else FontWeight.ExtraBold,
        )
        val layout = textMeasurer.measure(
            text = AnnotatedString(text),
            style = style,
            overflow = TextOverflow.Clip,
            softWrap = false,
            maxLines = 1,
        )
        val c = pt(x, y)
        val padX = 5f * s
        val padY = 2f * s
        val rawLeft = c.x - layout.size.width / 2f
        val rawTop = c.y - layout.size.height / 2f
        val clampedLeft = rawLeft.coerceIn(padX, (size.width - layout.size.width - padX).coerceAtLeast(padX))
        val clampedTop = rawTop.coerceIn(padY, (size.height - layout.size.height - padY).coerceAtLeast(padY))

        val pillLeft = (clampedLeft - padX).coerceAtLeast(0f)
        val pillTop = (clampedTop - padY).coerceAtLeast(0f)
        val pillW = (layout.size.width + padX * 2f).coerceAtMost(size.width)
        val pillH = (layout.size.height + padY * 2f).coerceAtMost(size.height)
        val pillRadius = CornerRadius(6f * s, 6f * s)

        drawRoundRect(
            color = colors.surface.copy(alpha = 0.92f),
            topLeft = Offset(pillLeft, pillTop),
            size = Size(pillW, pillH),
            cornerRadius = pillRadius,
        )
        if (highlight) {
            drawRoundRect(
                color = colors.warn,
                topLeft = Offset(pillLeft, pillTop),
                size = Size(pillW, pillH),
                cornerRadius = pillRadius,
                style = Stroke(width = max(1.4f, 1.8f * s)),
            )
        }
        drawText(
            textLayoutResult = layout,
            color = if (highlight) colors.warn else colors.onSurface,
            topLeft = Offset(clampedLeft, clampedTop),
        )
    }

    fun drawPoly(
        points: List<Pair<Float, Float>>,
        fillColor: Color? = colors.primary.copy(alpha = 0.22f),
        borderColor: Color = colors.onSurface,
    ) {
        if (points.isEmpty()) return
        val path = Path().apply {
            val first = pt(points[0].first, points[0].second)
            moveTo(first.x, first.y)
            for (i in 1 until points.size) {
                val p = pt(points[i].first, points[i].second)
                lineTo(p.x, p.y)
            }
            close()
        }
        if (fillColor != null) {
            drawPath(path = path, color = fillColor)
        }
        drawPath(path = path, color = borderColor, style = strokeMain)
    }

    fun drawOpenPath(
        points: List<Pair<Float, Float>>,
        color: Color = colors.primary2,
        stroke: Stroke = strokeAccent,
    ) {
        if (points.isEmpty()) return
        val path = Path().apply {
            val first = pt(points[0].first, points[0].second)
            moveTo(first.x, first.y)
            for (i in 1 until points.size) {
                val p = pt(points[i].first, points[i].second)
                lineTo(p.x, p.y)
            }
        }
        drawPath(path = path, color = color, style = stroke)
    }

    fun drawSeg(
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        color: Color = colors.onSurface,
        widthFactor: Float = 2.5f,
        pathEffect: PathEffect? = null,
    ) {
        drawLine(
            color = color,
            start = pt(x1, y1),
            end = pt(x2, y2),
            strokeWidth = max(1.8f, widthFactor * s),
            cap = StrokeCap.Round,
            pathEffect = pathEffect,
        )
    }

    fun drawGeoArc(
        cx: Float,
        cy: Float,
        r: Float,
        startAngleDeg: Float,
        sweepAngleDeg: Float,
        color: Color = colors.primary,
        stroke: Stroke = strokeAccent,
    ) {
        val topLeft = pt(cx - r, cy - r)
        val d = 2f * r * s
        drawArc(
            color = color,
            startAngle = startAngleDeg,
            sweepAngle = sweepAngleDeg,
            useCenter = false,
            topLeft = topLeft,
            size = Size(d, d),
            style = stroke,
        )
    }

    val p = q.params
    when (q.kind) {
        GeoKind.RECT_AREA, GeoKind.RECT_PERIM -> {
            val w = p["w"] ?: 6
            val h = p["h"] ?: 4
            val scale = min(136f / w, 84f / h)
            val rw = max(64f, (w * scale).roundToInt().toFloat())
            val rh = max(46f, (h * scale).roundToInt().toFloat())
            val rx = ((240f - rw) / 2f).roundToInt().toFloat()
            val ry = ((160f - rh) / 2f + 6f).roundToInt().toFloat()

            val topLeft = pt(rx, ry)
            val rectSize = Size(rw * s, rh * s)
            if (q.kind == GeoKind.RECT_AREA) {
                drawRect(
                    color = colors.primary.copy(alpha = 0.25f),
                    topLeft = topLeft,
                    size = rectSize,
                )
                drawRect(
                    color = colors.onSurface,
                    topLeft = topLeft,
                    size = rectSize,
                    style = strokeMain,
                )
            } else {
                drawRect(
                    color = colors.primary,
                    topLeft = topLeft,
                    size = rectSize,
                    style = strokeMain,
                )
            }
            drawLabel(120f, ry - 16f, "$w")
            drawLabel(rx - 18f, ry + rh / 2f, "$h")
        }

        GeoKind.LINE_ANG -> {
            val a = p["a"] ?: 60
            val rad = (a * PI) / 180.0
            val rx = (120.0 + 82.0 * cos(rad)).roundToInt().toFloat()
            val ry = (120.0 - 82.0 * sin(rad)).roundToInt().toFloat()

            drawSeg(28f, 120f, 212f, 120f, widthFactor = 3f)
            drawSeg(120f, 120f, rx, ry, color = colors.primary2, widthFactor = 3f)

            // Known angle arc from ray (-a deg) to 0 deg
            drawGeoArc(
                cx = 120f,
                cy = 120f,
                r = 28f,
                startAngleDeg = -a.toFloat(),
                sweepAngleDeg = a.toFloat(),
                color = colors.primary,
            )
            // Missing supplementary angle arc from -180 deg to -a deg
            drawGeoArc(
                cx = 120f,
                cy = 120f,
                r = 24f,
                startAngleDeg = -180f,
                sweepAngleDeg = (180 - a).toFloat(),
                color = colors.primary2,
            )

            // Place labels along the angle bisectors so neither collides with the slanted ray
            val midKnownRad = (a / 2.0) * PI / 180.0
            val knownX = (120.0 + 50.0 * cos(midKnownRad)).toFloat()
            val knownY = min(104f, (120.0 - 48.0 * sin(midKnownRad)).toFloat())
            drawLabel(knownX, knownY, "${a}°")

            val midUnkRad = ((180.0 + a) / 2.0) * PI / 180.0
            val unkX = (120.0 + 50.0 * cos(midUnkRad)).toFloat()
            val unkY = min(104f, (120.0 - 48.0 * sin(midUnkRad)).toFloat())
            drawLabel(unkX, unkY, "?", highlight = true)
        }

        GeoKind.TRI_ANG -> {
            val a = p["a"] ?: 60
            val b = p["b"] ?: 50
            drawPoly(listOf(42f to 132f, 192f to 132f, 114f to 26f))
            drawLabel(76f, 118f, "${a}°")
            drawLabel(162f, 118f, "${b}°")
            drawLabel(114f, 54f, "?", highlight = true)
        }

        GeoKind.RIGHT_TRI -> {
            val a = p["a"] ?: 6
            val b = p["b"] ?: 8
            drawPoly(listOf(72f to 126f, 178f to 126f, 72f to 30f))
            drawRect(
                color = colors.primary2,
                topLeft = pt(72f, 112f),
                size = Size(14f * s, 14f * s),
                style = strokeAccent,
            )
            drawLabel(54f, 78f, "$a")
            drawLabel(125f, 144f, "$b")
        }

        GeoKind.GRID_FRAC -> {
            val rows = p["rows"] ?: 2
            val cols = p["cols"] ?: 4
            val shaded = p["shaded"] ?: 2
            val cell = min(176 / cols, 112 / rows).toFloat()
            val gw = cols * cell
            val gh = rows * cell
            val gx = ((240f - gw) / 2f).roundToInt().toFloat()
            val gy = ((160f - gh) / 2f).roundToInt().toFloat()
            var k = 0
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val isShaded = k < shaded
                    k++
                    val topLeft = pt(gx + c * cell, gy + r * cell)
                    val cellSize = Size(cell * s, cell * s)
                    drawRect(
                        color = if (isShaded) colors.primary.copy(alpha = 0.72f) else colors.surface2,
                        topLeft = topLeft,
                        size = cellSize,
                    )
                    drawRect(
                        color = colors.onSurface,
                        topLeft = topLeft,
                        size = cellSize,
                        style = Stroke(width = max(1.5f, 2f * s)),
                    )
                }
            }
        }

        GeoKind.EXT_ANG -> {
            val a = p["a"] ?: 60
            val b = p["b"] ?: 50
            drawPoly(listOf(38f to 124f, 146f to 124f, 96f to 36f))
            drawSeg(146f, 124f, 212f, 124f, widthFactor = 3f)
            // Exterior angle arc at (146, 124) between ray to (96, 36) and ray to (212, 124)
            val rayDeg = Math.toDegrees(atan2(36.0 - 124.0, 96.0 - 146.0)).toFloat()
            drawGeoArc(
                cx = 146f,
                cy = 124f,
                r = 24f,
                startAngleDeg = rayDeg,
                sweepAngleDeg = -rayDeg,
                color = colors.primary,
            )
            drawLabel(95f, 62f, "${a}°")
            drawLabel(64f, 110f, "${b}°")
            drawLabel(174f, 104f, "?", highlight = true)
        }

        GeoKind.ISO_ANG -> {
            val v = p["v"] ?: 50
            drawPoly(listOf(58f to 134f, 182f to 134f, 120f to 26f))
            drawSeg(83f, 76f, 95f, 84f, color = colors.primary2)
            drawSeg(157f, 76f, 145f, 84f, color = colors.primary2)
            drawLabel(120f, 56f, "${v}°")
            drawLabel(86f, 120f, "?", highlight = true)
        }

        GeoKind.PAR_ANG -> {
            val a = p["a"] ?: 65
            val isAlt = (p["isAlt"] ?: 1) == 1
            drawSeg(34f, 48f, 206f, 48f, widthFactor = 3f)
            drawSeg(34f, 112f, 206f, 112f, widthFactor = 3f)
            drawOpenPath(listOf(102f to 42f, 110f to 48f, 102f to 54f))
            drawOpenPath(listOf(102f to 106f, 110f to 112f, 102f to 118f))
            drawSeg(166f, 16f, 74f, 144f, color = colors.primary2, widthFactor = 2.8f)

            // Transversal direction from upper intersection (143, 48) to lower intersection (97, 112)
            val downAngle = Math.toDegrees(atan2(144.0 - 16.0, 74.0 - 166.0)).toFloat() // ~125.7 deg
            val upAngle = downAngle - 180f // ~-54.3 deg

            if (isAlt) {
                // Upper-left interior angle (between down-left transversal and left horizontal 180 deg)
                drawGeoArc(
                    cx = 143f,
                    cy = 48f,
                    r = 24f,
                    startAngleDeg = downAngle,
                    sweepAngleDeg = 180f - downAngle,
                    color = colors.primary,
                )
                // Alternate lower-right interior angle (between up-right transversal and right horizontal 0 deg)
                drawGeoArc(
                    cx = 97f,
                    cy = 112f,
                    r = 24f,
                    startAngleDeg = upAngle,
                    sweepAngleDeg = -upAngle,
                    color = colors.primary2,
                )
                drawLabel(116f, 62f, "${a}°")
                drawLabel(124f, 98f, "?", highlight = true)
            } else {
                // Lower-right interior angle
                drawGeoArc(
                    cx = 97f,
                    cy = 112f,
                    r = 24f,
                    startAngleDeg = upAngle,
                    sweepAngleDeg = -upAngle,
                    color = colors.primary,
                )
                // Co-interior upper-right interior angle (between 0 deg and down-left transversal)
                drawGeoArc(
                    cx = 143f,
                    cy = 48f,
                    r = 24f,
                    startAngleDeg = 0f,
                    sweepAngleDeg = downAngle,
                    color = colors.primary2,
                )
                drawLabel(124f, 98f, "${a}°")
                drawLabel(162f, 68f, "?", highlight = true)
            }
        }

        GeoKind.FRAME -> {
            val W = p["W"] ?: 9
            val H = p["H"] ?: 7
            val w = p["w"] ?: 3
            val h = p["h"] ?: 3

            val outerTL = pt(42f, 30f)
            val outerSize = Size(156f * s, 100f * s)
            drawRect(color = colors.primary.copy(alpha = 0.3f), topLeft = outerTL, size = outerSize)
            drawRect(color = colors.onSurface, topLeft = outerTL, size = outerSize, style = strokeMain)

            val innerTL = pt(86f, 56f)
            val innerSize = Size(78f * s, 56f * s)
            drawRect(color = colors.surface, topLeft = innerTL, size = innerSize)
            drawRect(color = colors.onSurface, topLeft = innerTL, size = innerSize, style = strokeAccent)

            drawLabel(120f, 18f, "$W")
            drawLabel(26f, 80f, "$H")
            drawLabel(120f, 68f, "$w")
            drawLabel(148f, 80f, "$h")
        }

        GeoKind.PYTH -> {
            val a = p["a"] ?: 3
            val b = p["b"] ?: 4
            drawPoly(listOf(68f to 128f, 176f to 128f, 68f to 32f))
            drawRect(
                color = colors.primary2,
                topLeft = pt(68f, 114f),
                size = Size(14f * s, 14f * s),
                style = strokeAccent,
            )
            drawLabel(50f, 80f, "$a")
            drawLabel(122f, 144f, "$b")
            drawLabel(134f, 70f, "?", highlight = true)
        }

        GeoKind.INSCRIBED_TRI -> {
            val w = p["w"] ?: 8
            val h = p["h"] ?: 6
            drawRect(
                color = colors.onSurface,
                topLeft = pt(45f, 32f),
                size = Size(150f * s, 96f * s),
                style = strokeMain,
            )
            drawPoly(
                points = listOf(45f to 128f, 195f to 128f, 135f to 32f),
                fillColor = colors.primary.copy(alpha = 0.35f),
            )
            drawSeg(
                x1 = 135f,
                y1 = 32f,
                x2 = 135f,
                y2 = 128f,
                color = colors.primary2,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * s, 4f * s)),
            )
            drawLabel(120f, 144f, "$w")
            drawLabel(28f, 80f, "$h")
        }

        GeoKind.CIRCLE_SQ -> {
            val side = p["s"] ?: 8
            drawRect(
                color = colors.onSurface,
                topLeft = pt(74f, 24f),
                size = Size(92f * s, 92f * s),
                style = strokeMain,
            )
            drawCircle(
                color = colors.primary.copy(alpha = 0.32f),
                radius = 46f * s,
                center = pt(120f, 70f),
            )
            drawCircle(
                color = colors.onSurface,
                radius = 46f * s,
                center = pt(120f, 70f),
                style = strokeMain,
            )
            drawLabel(120f, 134f, "$side")
        }
    }
}

/* ---------- 12. Power Trick (حيل القوى) ---------- */
@Composable
fun PowerStage(
    state: StageState.Power,
    lang: AppLang,
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val cfg = LocalConfiguration.current
    val compact = cfg.screenHeightDp < 680
    val q = state.question
    val prompt = Strings.t(lang, q.promptKey, q.promptVars)

    GatStageLayout(
        topContent = {
            val shape = RoundedCornerShape(20.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, shape)
                    .clip(shape)
                    .background(colors.surface)
                    .border(1.dp, colors.border, shape)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = if (compact) 14.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp),
            ) {
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 16.sp else 18.sp,
                    ),
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = richExponent(q.expr, if (compact) 20.sp else 24.sp),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = if (compact) 30.sp else 36.sp,
                            lineHeight = if (compact) 36.sp else 42.sp,
                            fontWeight = FontWeight.Black,
                        ),
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("power_expr"),
                    )
                }
            }
        },
        bottomContent = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                GatOptionsGrid2x2(
                    options = q.options,
                    answerIndex = q.answerIndex,
                    selectedIndex = state.selectedIndex,
                    revealAnswer = state.revealAnswer,
                    tagPrefix = "power_opt",
                    compact = compact,
                    renderText = { richExponent(it, if (compact) 16.sp else 18.sp) },
                    onOptionTap = onOptionTap,
                )
            }
        },
    )
}

@Composable
private fun GatOptionsGrid2x2(
    options: List<String>,
    answerIndex: Int,
    selectedIndex: Int?,
    revealAnswer: Boolean,
    tagPrefix: String,
    compact: Boolean = false,
    renderText: (String) -> AnnotatedString = { AnnotatedString(it) },
    onOptionTap: (Int) -> Unit,
) {
    val colors = LocalBrainColors.current
    val btnHeight = if (compact) 64.dp else 78.dp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
    ) {
        for (row in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
            ) {
                for (col in 0 until 2) {
                    val idx = row * 2 + col
                    val raw = options.getOrNull(idx) ?: continue
                    val isRight = revealAnswer && idx == answerIndex
                    val isWrong = revealAnswer && selectedIndex == idx && idx != answerIndex
                    val shape = RoundedCornerShape(20.dp)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = btnHeight)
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
                            .clickable(enabled = !revealAnswer) { onOptionTap(idx) }
                            .testTag("${tagPrefix}_$idx")
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = renderText(raw),
                            fontSize = if (compact) 24.sp else 28.sp,
                            fontWeight = FontWeight.ExtraBold,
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
}
