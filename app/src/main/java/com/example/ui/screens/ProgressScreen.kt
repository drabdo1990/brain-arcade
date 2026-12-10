package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLang
import com.example.core.GameProgressItem
import com.example.core.GameRegistry
import com.example.core.ProgressCalculator
import com.example.core.SaveData
import com.example.i18n.Strings
import com.example.ui.components.ArcadeCircleIconButton
import com.example.ui.theme.LocalBrainColors
import com.example.ui.theme.mixWith
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    save: SaveData,
    copiedFeedback: Boolean,
    onBack: () -> Unit,
    onSummaryCopied: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val colors = LocalBrainColors.current
    val lang = save.lang
    val tr: (String, Map<String, Any>) -> String = { k, p -> Strings.t(lang, k, p) }
    val clipboard = LocalClipboardManager.current
    val snap = remember(save, lang) { ProgressCalculator.compute(save, lang) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            /* Header */
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ArcadeCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = tr("aria.back", emptyMap()),
                    onClick = onBack,
                    tag = "progress_back_button",
                )
                Text(
                    text = tr("prog.title", emptyMap()),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    onClick = {
                        val txt = ProgressCalculator.summaryText(save, lang)
                        clipboard.setText(AnnotatedString(txt))
                        onSummaryCopied()
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("copy_summary_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surface,
                    shadowElevation = 4.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (copiedFeedback) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = if (copiedFeedback) colors.success else colors.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = tr(if (copiedFeedback) "prog.copied" else "prog.copy", emptyMap()),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurface,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (snap.totalRuns == 0) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = Strings.rich(tr("prog.empty", emptyMap())),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    /* 2x2 summary tiles */
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SummaryTile(
                            value = snap.totalRuns.toString(),
                            label = tr("prog.gamesPlayed", emptyMap()),
                            modifier = Modifier.weight(1f),
                        )
                        SummaryTile(
                            value = ProgressCalculator.formatDuration(snap.totalSec, lang),
                            label = tr("prog.playTime", emptyMap()),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SummaryTile(
                            value = "${snap.streak}${if (snap.streak > 0) " 🔥" else ""}",
                            label = tr("prog.dayStreak", emptyMap()),
                            modifier = Modifier.weight(1f),
                        )
                        SummaryTile(
                            value = snap.recentAvg?.let { "$it%" } ?: "—",
                            label = tr("prog.recentAcc", emptyMap()),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    /* Last 7 days bar chart */
                    SectionTitle(tr("prog.last7Days", emptyMap()))
                    val maxSec = max(60, snap.days.maxOfOrNull { it.seconds } ?: 60)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp)
                            .shadow(4.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        snap.days.forEach { d ->
                            val frac = if (d.seconds > 0) (d.seconds.toFloat() / maxSec.toFloat()).coerceIn(0.10f, 1f) else 0f
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Text(
                                    text = if (d.seconds > 0) tr("prog.minShort", mapOf("n" to max(1, (d.seconds / 60.0).roundToInt()))) else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (d.isToday) colors.onSurface else colors.muted,
                                    fontWeight = if (d.isToday) FontWeight.ExtraBold else FontWeight.Normal,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (d.seconds > 0) (72.dp * frac).coerceAtLeast(8.dp) else 4.dp)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                        .background(
                                            if (d.seconds > 0) {
                                                Brush.verticalGradient(listOf(colors.primary2, colors.primary))
                                            } else {
                                                Brush.verticalGradient(listOf(colors.surface2, colors.surface2))
                                            }
                                        ),
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = d.weekdayShort,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (d.isToday) colors.onSurface else colors.muted,
                                    fontWeight = if (d.isToday) FontWeight.ExtraBold else FontWeight.Normal,
                                )
                            }
                        }
                    }

                    /* Each game breakdown */
                    SectionTitle(tr("prog.eachGame", emptyMap()))
                    snap.games.forEach { item ->
                        GameProgressCard(item = item, lang = lang)
                    }

                    /* Recent games */
                    if (snap.recentLogs.isNotEmpty()) {
                        SectionTitle(tr("prog.recentGames", emptyMap()))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            snap.recentLogs.forEach { entry ->
                                val g = GameRegistry.gameById(entry.gameId) ?: return@forEach
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.surface)
                                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(text = g.icon, fontSize = 24.sp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = Strings.t(lang, g.nameKey),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.onSurface,
                                        )
                                        Text(
                                            text = tr("prog.recentItem", mapOf("s" to entry.score, "a" to entry.accuracy)),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.muted,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = ProgressCalculator.formatWhen(entry.timestamp, lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.muted,
                                        )
                                        Text(
                                            text = ProgressCalculator.formatDuration(entry.durationSec, lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.muted,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = tr("prog.note", emptyMap()),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    val colors = LocalBrainColors.current
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.8.sp),
        color = colors.muted,
        modifier = Modifier.padding(start = 4.dp, top = 6.dp),
    )
}

@Composable
private fun SummaryTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBrainColors.current
    Column(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, fontSize = 26.sp),
            color = colors.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
        )
    }
}

@Composable
private fun GameProgressCard(
    item: GameProgressItem,
    lang: AppLang,
) {
    val colors = LocalBrainColors.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val tr: (String, Map<String, Any>) -> String = { k, p -> Strings.t(lang, k, p) }
    val shape = RoundedCornerShape(20.dp)
    val tinted = colors.surface.mixWith(item.game.color, 0.12f)
    val bgBrush = if (isRtl) {
        Brush.horizontalGradient(listOf(colors.surface, tinted))
    } else {
        Brush.horizontalGradient(listOf(tinted, colors.surface))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, shape)
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, colors.border, shape)
            .drawWithContent {
                drawContent()
                val stripeW = 5.dp.toPx()
                val x = if (isRtl) size.width - stripeW else 0f
                drawRect(item.game.color, Offset(x, 0f), Size(stripeW, size.height))
            }
            .padding(start = 18.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = item.game.icon, fontSize = 26.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = Strings.t(lang, item.game.nameKey),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.onSurface,
                )
                Text(
                    text = Strings.t(lang, item.game.trainsKey),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }
            if (item.runs == 0) {
                Text(
                    text = tr("prog.notPlayed", emptyMap()),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.surface2.mixWith(item.game.color, 0.20f))
                        .border(1.dp, item.game.color.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = tr("prog.level", mapOf("n" to item.level)),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                        color = colors.onSurface,
                    )
                }
            }
        }

        if (item.runs > 0) {
            val meter = ((item.skill - 1.0) / 13.0).toFloat().coerceIn(0.04f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.surface2),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(meter)
                        .background(item.game.color),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MiniStat(item.runs.toString(), tr("prog.plays", emptyMap()))
                MiniStat(item.best.toString(), tr("prog.bestScore", emptyMap()))
                MiniStat(item.accuracy?.let { "$it%" } ?: "—", tr("prog.accuracyStar", emptyMap()))
            }

            if (item.points.size >= 2) {
                SparklineChart(
                    points = item.points,
                    color = item.game.color,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                )
            } else {
                Text(
                    text = tr("prog.moreRounds", emptyMap()),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }

            item.trend?.let { diff ->
                val (label, col) = when {
                    diff >= 0.5 -> tr("prog.rising", emptyMap()) to colors.success
                    diff <= -0.5 -> tr("prog.eased", emptyMap()) to colors.warn
                    else -> tr("prog.steady", emptyMap()) to colors.muted
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = col,
                )
            }
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String) {
    val colors = LocalBrainColors.current
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = colors.onSurface,
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted,
        )
    }
}

@Composable
private fun SparklineChart(
    points: List<Double>,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val path = Path()
        val pad = 3.dp.toPx()
        val usableH = (size.height - pad * 2f).coerceAtLeast(1f)
        points.forEachIndexed { idx, v ->
            val x = (idx.toFloat() / (points.size - 1).toFloat()) * size.width
            val norm = ((v - 1.0) / 13.0).toFloat().coerceIn(0f, 1f)
            val y = size.height - pad - norm * usableH
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
