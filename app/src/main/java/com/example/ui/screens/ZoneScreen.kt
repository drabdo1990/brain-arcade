package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.GameDef
import com.example.core.GameRegistry
import com.example.core.SaveData
import com.example.i18n.Strings
import com.example.ui.components.ArcadeCircleIconButton
import com.example.ui.theme.LocalBrainColors
import com.example.ui.theme.mixWith
import kotlin.math.floor

@Composable
fun ZoneScreen(
    zoneId: String,
    save: SaveData,
    onBack: () -> Unit,
    onLaunchGame: (String) -> Unit,
    onOpenLevelPicker: (String) -> Unit,
) {
    BackHandler(onBack = onBack)

    val zone = GameRegistry.zoneById(zoneId) ?: return
    val games = GameRegistry.gamesIn(zoneId)
    val stats = GameRegistry.zoneStats(zoneId, save)
    val colors = LocalBrainColors.current
    val lang = save.lang
    val accent = zone.accent(colors)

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
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            /* Zone Header */
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ArcadeCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = Strings.t(lang, "aria.backToMap"),
                    onClick = onBack,
                    tag = "zone_back_button",
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    colors.surface2.mixWith(accent, 0.38f),
                                    colors.surface2.mixWith(accent, 0.14f),
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = zone.icon, fontSize = 26.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Strings.t(lang, zone.nameKey),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = GameRegistry.zoneStatsText(stats, lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* Game cards list */
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(games, key = { it.id }) { game ->
                    GameCard(
                        game = game,
                        save = save,
                        onPlay = { onLaunchGame(game.id) },
                        onPickLevel = { onOpenLevelPicker(game.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun GameCard(
    game: GameDef,
    save: SaveData,
    onPlay: () -> Unit,
    onPickLevel: () -> Unit,
) {
    val colors = LocalBrainColors.current
    val lang = save.lang
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val sk = save.skill[game.id] ?: 3.5
    val best = save.best[game.id] ?: 0
    val progress = ((sk - 1.0) / 13.0).toFloat().coerceIn(0f, 1f)

    val shape = RoundedCornerShape(20.dp)
    val tinted = colors.surface.mixWith(game.color, 0.18f)
    val bgBrush = if (isRtl) {
        Brush.horizontalGradient(listOf(colors.surface, tinted))
    } else {
        Brush.horizontalGradient(listOf(tinted, colors.surface))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(5.dp, shape)
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, colors.border, shape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        /* Main tappable area to launch game */
        Row(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 62.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onPlay)
                .testTag("game_card_${game.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                colors.surface2.mixWith(game.color, 0.38f),
                                colors.surface2.mixWith(game.color, 0.14f),
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = game.icon, fontSize = 34.sp)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = Strings.t(lang, game.nameKey),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = Strings.t(lang, game.trainsKey),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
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
                            .fillMaxWidth(progress.coerceAtLeast(0.04f))
                            .clip(RoundedCornerShape(4.dp))
                            .background(game.color),
                    )
                }
            }
        }

        /* Right column: Level chip + Best score */
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 54.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.surface2.mixWith(game.color, 0.20f))
                    .border(1.dp, game.color.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onPickLevel)
                    .testTag("level_chip_${game.id}")
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = Strings.t(lang, "home.level", mapOf("n" to floor(sk).toInt())),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 14.sp),
                    color = colors.onSurface,
                )
            }
            Text(
                text = Strings.t(lang, "home.best", mapOf("n" to best)),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
        }
    }
}
