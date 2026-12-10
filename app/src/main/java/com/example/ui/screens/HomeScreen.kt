package com.example.ui.screens

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLang
import com.example.core.GameRegistry
import com.example.core.ResetButtonState
import com.example.core.SaveData
import com.example.core.ThemeMode
import com.example.core.ZoneDef
import com.example.i18n.Strings
import com.example.ui.components.ArcadeCircleIconButton
import com.example.ui.theme.LocalBrainColors
import com.example.ui.theme.mixWith

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    save: SaveData,
    resetState: ResetButtonState,
    onToggleSound: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectLang: (AppLang) -> Unit,
    onOpenZone: (String) -> Unit,
    onOpenProgress: () -> Unit,
    onResetClick: () -> Unit,
) {
    val colors = LocalBrainColors.current
    val lang = save.lang
    val tr: (String) -> String = { Strings.t(lang, it) }

    val bobTransition = rememberInfiniteTransition(label = "logoBob")
    val bobOffset by bobTransition.animateFloat(
        initialValue = 0f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bobY",
    )
    val bobRot by bobTransition.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bobR",
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isWide = maxWidth >= 600.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWide) 740.dp else 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            /* Header */
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .graphicsLayer {
                                translationY = bobOffset
                                rotationZ = bobRot
                            }
                            .shadow(6.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(colors.primary, colors.primary2))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = "🧠", fontSize = 30.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        val brandText = buildAnnotatedString {
                            withStyle(SpanStyle(color = colors.onSurface, fontWeight = FontWeight.Black)) {
                                append(tr("app.brand1"))
                            }
                            append(" ")
                            withStyle(
                                SpanStyle(
                                    brush = Brush.horizontalGradient(listOf(colors.primary, colors.primary2)),
                                    fontWeight = FontWeight.Black,
                                )
                            ) {
                                append(tr("app.brand2"))
                            }
                        }
                        Text(
                            text = brandText,
                            style = MaterialTheme.typography.headlineLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = tr("home.tagline"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted,
                            maxLines = 2,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                ArcadeCircleIconButton(
                    icon = if (save.sound) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = tr("aria.toggleSound"),
                    onClick = onToggleSound,
                    tag = "toggle_sound_button",
                    tint = if (save.sound) colors.onSurface else colors.muted,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            /* Theme & Language segmented controls */
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SegmentedControlContainer(
                    modifier = Modifier.weight(1.4f, fill = true),
                ) {
                    SegmentChip(
                        label = tr("theme.light"),
                        icon = Icons.Rounded.LightMode,
                        selected = save.theme == ThemeMode.LIGHT,
                        onClick = { onSelectTheme(ThemeMode.LIGHT) },
                        modifier = Modifier.weight(1f).testTag("theme_light_button"),
                    )
                    SegmentChip(
                        label = tr("theme.dark"),
                        icon = Icons.Rounded.DarkMode,
                        selected = save.theme == ThemeMode.DARK,
                        onClick = { onSelectTheme(ThemeMode.DARK) },
                        modifier = Modifier.weight(1f).testTag("theme_dark_button"),
                    )
                    SegmentChip(
                        label = tr("theme.system"),
                        icon = Icons.Rounded.SettingsBrightness,
                        selected = save.theme == ThemeMode.SYSTEM,
                        onClick = { onSelectTheme(ThemeMode.SYSTEM) },
                        modifier = Modifier.weight(1f).testTag("theme_system_button"),
                    )
                }

                SegmentedControlContainer(
                    modifier = Modifier.weight(1f, fill = true),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = tr("aria.language"),
                        tint = colors.muted,
                        modifier = Modifier.padding(horizontal = 4.dp).size(18.dp),
                    )
                    SegmentChip(
                        label = tr("lang.en"),
                        icon = null,
                        selected = save.lang == AppLang.EN,
                        onClick = { onSelectLang(AppLang.EN) },
                        modifier = Modifier.weight(1f).testTag("lang_en_button"),
                    )
                    SegmentChip(
                        label = tr("lang.ar"),
                        icon = null,
                        selected = save.lang == AppLang.AR,
                        onClick = { onSelectLang(AppLang.AR) },
                        modifier = Modifier.weight(1f).testTag("lang_ar_button"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* World Map */
            if (isWide) {
                val rows = GameRegistry.zones.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { z ->
                                ZoneNodeCard(
                                    zone = z,
                                    save = save,
                                    onClick = { onOpenZone(z.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    GameRegistry.zones.forEachIndexed { idx, z ->
                        val alignStart = idx % 2 == 0
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (alignStart) Alignment.CenterStart else Alignment.CenterEnd,
                        ) {
                            ZoneNodeCard(
                                zone = z,
                                save = save,
                                onClick = { onOpenZone(z.id) },
                                modifier = Modifier.fillMaxWidth(0.93f),
                            )
                        }
                        if (idx < GameRegistry.zones.lastIndex) {
                            DashedMapConnector(
                                color = colors.muted.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            /* Footer: Progress, Disclaimer, Reset */
            Surface(
                onClick = onOpenProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp)
                    .testTag("progress_button"),
                shape = RoundedCornerShape(16.dp),
                color = colors.surface,
                shadowElevation = 4.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = tr("home.progressBtn"),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = tr("home.disclaimer"),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
            )

            Spacer(modifier = Modifier.height(4.dp))

            val resetLabel = when (resetState) {
                ResetButtonState.IDLE -> tr("home.reset")
                ResetButtonState.CONFIRM -> tr("home.resetConfirm")
                ResetButtonState.DONE -> tr("home.resetDone")
            }
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onResetClick)
                        .testTag("reset_progress_button")
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = if (resetState == ResetButtonState.CONFIRM) colors.danger else colors.muted,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = resetLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            textDecoration = TextDecoration.Underline,
                            fontWeight = if (resetState == ResetButtonState.CONFIRM) FontWeight.Bold else FontWeight.Normal,
                        ),
                        color = if (resetState == ResetButtonState.CONFIRM) colors.danger else colors.muted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SegmentedControlContainer(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    val colors = LocalBrainColors.current
    Row(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        content = content,
    )
}

@Composable
private fun SegmentChip(
    label: String,
    icon: ImageVector?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBrainColors.current
    val shape = RoundedCornerShape(12.dp)
    val bgMod = if (selected) {
        Modifier
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(colors.primary, colors.primaryEnd)))
    } else {
        Modifier.clip(shape)
    }
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .then(bgMod)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.onPrimary else colors.muted,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.onPrimary else colors.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ZoneNodeCard(
    zone: ZoneDef,
    save: SaveData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBrainColors.current
    val lang = save.lang
    val stats = GameRegistry.zoneStats(zone.id, save)
    val locked = stats.total == 0
    val accent = zone.accent(colors)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val cardShape = RoundedCornerShape(20.dp)
    val cardBg = if (locked) {
        Brush.linearGradient(listOf(colors.surface, colors.surface))
    } else {
        val tinted = colors.surface.mixWith(accent, 0.18f)
        if (isRtl) {
            Brush.horizontalGradient(listOf(colors.surface, tinted))
        } else {
            Brush.horizontalGradient(listOf(tinted, colors.surface))
        }
    }
    val stripeColor = if (locked) colors.border else accent

    Box(
        modifier = modifier
            .shadow(5.dp, cardShape)
            .clip(cardShape)
            .background(cardBg)
            .border(1.dp, colors.border, cardShape)
            .drawWithContent {
                drawContent()
                val stripeW = 5.dp.toPx()
                val x = if (isRtl) size.width - stripeW else 0f
                drawRect(
                    color = stripeColor,
                    topLeft = Offset(x, 0f),
                    size = androidx.compose.ui.geometry.Size(stripeW, size.height),
                )
            }
            .clickable(onClick = onClick)
            .testTag("zone_card_${zone.id}")
            .padding(PaddingValues(start = 18.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (locked) {
                            Brush.linearGradient(listOf(colors.surface2, colors.surface2))
                        } else {
                            Brush.linearGradient(
                                listOf(
                                    colors.surface2.mixWith(accent, 0.38f),
                                    colors.surface2.mixWith(accent, 0.14f),
                                )
                            )
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = zone.icon,
                    fontSize = 30.sp,
                    modifier = Modifier.alpha(if (locked) 0.55f else 1f),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = Strings.t(lang, zone.nameKey),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = Strings.t(lang, zone.blurbKey),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                val pillBg = if (locked) colors.surface2 else colors.surface2.mixWith(accent, 0.20f)
                val pillBorder = if (locked) colors.border else accent.copy(alpha = 0.45f)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(pillBg)
                        .border(1.dp, pillBorder, RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (locked) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = colors.muted,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Text(
                        text = GameRegistry.zoneStatsText(stats, lang),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (locked) colors.muted else colors.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun DashedMapConnector(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        drawLine(
            color = color,
            start = Offset(cx, 0f),
            end = Offset(cx, size.height),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
        )
    }
}
