package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLang
import com.example.core.BannerStyle
import com.example.core.RunUiState
import com.example.core.StageState
import com.example.i18n.Strings
import com.example.ui.components.ArcadeCircleIconButton
import com.example.ui.components.ArcadePrimaryButton
import com.example.ui.theme.LocalBrainColors

@Composable
fun PlayScreen(
    run: RunUiState,
    lang: AppLang,
    onQuit: () -> Unit,
    onOptionTap: (Int) -> Unit,
    onMemoryTileTap: (Int) -> Unit,
    onLightTileTap: (Int) -> Unit,
    onCatchItemTap: (Long) -> Unit,
    onReactTap: () -> Unit,
    onTipNext: () -> Unit,
) {
    BackHandler(onBack = onQuit)

    val colors = LocalBrainColors.current
    val config = LocalConfiguration.current
    val isCompactHeight = config.screenHeightDp < 480
    val isLandscapeCompact = config.screenWidthDp > config.screenHeightDp && isCompactHeight
    val tr: (String, Map<String, Any>) -> String = { k, p -> Strings.t(lang, k, p) }

    val pulseScale = remember { Animatable(1f) }
    LaunchedEffect(run.bannerPulseNonce) {
        if (run.bannerPulseNonce > 0) {
            pulseScale.snapTo(0.93f)
            pulseScale.animateTo(1f, animationSpec = tween(220))
        }
    }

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
                .widthIn(max = 580.dp)
                .padding(horizontal = 16.dp, vertical = if (isCompactHeight) 4.dp else 10.dp),
        ) {
            /* HUD row */
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ArcadeCircleIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = tr("aria.quit", emptyMap()),
                    onClick = onQuit,
                    tag = "play_quit_button",
                )

                /* Score pill */
                Column(
                    modifier = Modifier
                        .widthIn(min = 72.dp)
                        .shadow(4.dp, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = run.score.toString(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            lineHeight = 26.sp,
                        ),
                        color = colors.onSurface,
                    )
                    Text(
                        text = tr("hud.score", emptyMap()).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted,
                    )
                }

                /* Middle info + combo */
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (run.info.isNotEmpty()) {
                        Text(
                            text = run.info,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = colors.muted,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (run.multiplier > 1) {
                        Text(
                            text = tr("hud.combo", mapOf("m" to run.multiplier)),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            color = colors.warn,
                        )
                    }
                }

                /* Lives */
                val hearts = "❤️".repeat(run.lives.coerceIn(0, 3)) + "🖤".repeat((3 - run.lives).coerceIn(0, 3))
                Box(
                    modifier = Modifier
                        .shadow(4.dp, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = hearts,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 10.dp))

            /* Banner */
            val (bannerBg, bannerFg) = when (run.bannerStyle) {
                BannerStyle.OK -> Color.Transparent to colors.success
                BannerStyle.BAD -> Color.Transparent to colors.danger
                BannerStyle.WARN -> Color.Transparent to colors.warn
                BannerStyle.RULE_INK -> colors.ruleInkBg to colors.ruleInkFg
                BannerStyle.RULE_WORD -> colors.ruleWordBg to colors.ruleWordFg
                BannerStyle.DEFAULT -> Color.Transparent to colors.onSurface
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompactHeight) 30.dp else 42.dp)
                    .graphicsLayer {
                        scaleX = pulseScale.value
                        scaleY = pulseScale.value
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(bannerBg)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = run.bannerText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isCompactHeight) 14.sp else 17.sp,
                    ),
                    color = bannerFg,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))

            /* Timer bar */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompactHeight) 8.dp else 10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(5.dp)),
            ) {
                val widthFrac = run.timerProgress.coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(widthFrac)
                        .background(
                            if (run.timerLow) {
                                Brush.horizontalGradient(listOf(colors.danger, colors.danger))
                            } else {
                                Brush.horizontalGradient(listOf(colors.primary2, colors.primary))
                            }
                        ),
                )
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 6.dp else 14.dp))

            /* Stage */
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                when (val stage = run.stage) {
                    StageState.Empty -> Unit
                    is StageState.Memory -> MemoryStage(stage, onMemoryTileTap)
                    is StageState.Clash -> ClashStage(stage, lang, onOptionTap)
                    is StageState.Pattern -> PatternStage(stage, onOptionTap)
                    is StageState.Catch -> CatchStage(stage, onCatchItemTap)
                    is StageState.Odd -> OddStage(stage, onOptionTap)
                    is StageState.Mirror -> MirrorStage(stage, onOptionTap)
                    is StageState.Math -> MathStage(stage, onOptionTap)
                    is StageState.Lights -> LightsStage(stage, onLightTileTap)
                    is StageState.Compare -> CompareStage(stage, lang, onOptionTap)
                    is StageState.Ratio -> RatioStage(stage, lang, onOptionTap)
                    is StageState.Geo -> GeoStage(stage, lang, onOptionTap)
                    is StageState.Power -> PowerStage(stage, lang, onOptionTap)
                    is StageState.Word -> WordStage(stage, lang, onOptionTap)
                    is StageState.Speed -> SpeedStage(stage, lang, onOptionTap)
                    is StageState.React -> ReactStage(stage, lang, onReactTap)
                }
            }

            if (run.tipText != null) {
                Spacer(modifier = Modifier.height(if (isCompactHeight) 6.dp else 10.dp))
                GatTipBar(
                    text = run.tipText,
                    buttonLabel = tr(
                        if (run.tipIsFinal) "gat.seeResults" else "gat.next",
                        emptyMap(),
                    ),
                    isCompactHeight = isCompactHeight,
                    isLandscapeCompact = isLandscapeCompact,
                    onClick = onTipNext,
                )
            }
        }
    }
}

@Composable
private fun GatTipBar(
    text: String,
    buttonLabel: String,
    isCompactHeight: Boolean,
    isLandscapeCompact: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalBrainColors.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .shadow(4.dp, shape)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(colors.warn),
        )
        if (isLandscapeCompact) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(max = 72.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = colors.onSurface,
                    )
                }
                ArcadePrimaryButton(
                    text = buttonLabel,
                    onClick = onClick,
                    modifier = Modifier
                        .width(164.dp)
                        .defaultMinSize(minHeight = 48.dp),
                    tag = "tip_next_button",
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        horizontal = if (isCompactHeight) 10.dp else 14.dp,
                        vertical = if (isCompactHeight) 10.dp else 12.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 10.dp),
            ) {
                Box(
                    modifier = if (isCompactHeight) {
                        Modifier
                            .heightIn(max = 64.dp)
                            .verticalScroll(rememberScrollState())
                    } else {
                        Modifier
                    },
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = if (isCompactHeight) 13.sp else 14.sp,
                            lineHeight = if (isCompactHeight) 17.sp else 20.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = colors.onSurface,
                    )
                }
                ArcadePrimaryButton(
                    text = buttonLabel,
                    onClick = onClick,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    tag = "tip_next_button",
                )
            }
        }
    }
}
