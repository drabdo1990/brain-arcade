package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.testTag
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
    onTipNext: () -> Unit = {},
    onReactTap: () -> Unit = {},
) {
    BackHandler(onBack = onQuit)

    val colors = LocalBrainColors.current
    val cfg = LocalConfiguration.current
    val compact = cfg.screenHeightDp < 680
    val isLandscape = cfg.screenWidthDp > cfg.screenHeightDp && cfg.screenHeightDp < 520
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
                .widthIn(max = if (isLandscape) 860.dp else 580.dp)
                .padding(horizontal = 16.dp, vertical = if (compact || isLandscape) 6.dp else 10.dp),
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

            Spacer(modifier = Modifier.height(if (compact || isLandscape) 6.dp else 10.dp))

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
                    .height(if (compact || isLandscape) 34.dp else 42.dp)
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
                        fontSize = if (compact || isLandscape) 15.sp else 17.sp,
                    ),
                    color = bannerFg,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }

            Spacer(modifier = Modifier.height(if (compact || isLandscape) 4.dp else 8.dp))

            /* Timer bar */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact || isLandscape) 8.dp else 10.dp)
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

            Spacer(modifier = Modifier.height(if (compact || isLandscape) 8.dp else 14.dp))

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

            /* Inline GAT Rule-Tip Bar on wrong answer */
            if (!run.tipText.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(if (compact || isLandscape) 6.dp else 10.dp))
                GatTipBar(
                    tipText = run.tipText,
                    buttonLabel = tr(if (run.tipIsFinal) "gat.seeResults" else "gat.next", emptyMap()),
                    compact = compact,
                    isLandscape = isLandscape,
                    onNext = onTipNext,
                )
            }
        }
    }
}

@Composable
private fun GatTipBar(
    tipText: String,
    buttonLabel: String,
    compact: Boolean,
    isLandscape: Boolean,
    onNext: () -> Unit,
) {
    val colors = LocalBrainColors.current
    val shape = RoundedCornerShape(16.dp)

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, shape)
                .clip(shape)
                .background(colors.surface2)
                .border(2.dp, colors.warn, shape)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("gat_tip_box"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "💡 $tipText",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                ),
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            ArcadePrimaryButton(
                text = buttonLabel,
                onClick = onNext,
                modifier = Modifier
                    .width(164.dp)
                    .defaultMinSize(minHeight = 48.dp),
                tag = "tip_next_button",
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, shape)
                .clip(shape)
                .background(colors.surface2)
                .border(2.dp, colors.warn, shape)
                .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 10.dp else 12.dp)
                .testTag("gat_tip_box"),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = if (compact) 64.dp else 88.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = "💡 $tipText",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = if (compact) 13.sp else 15.sp,
                        lineHeight = if (compact) 17.sp else 20.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = colors.onSurface,
                )
            }
            ArcadePrimaryButton(
                text = buttonLabel,
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                tag = "tip_next_button",
            )
        }
    }
}
