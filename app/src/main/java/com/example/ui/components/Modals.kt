package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ActiveModal
import com.example.core.AppLang
import com.example.core.GameRegistry
import com.example.core.SaveData
import com.example.core.StartLevel
import com.example.i18n.Strings
import com.example.ui.theme.LocalBrainColors
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun ArcadeModalOverlay(
    modal: ActiveModal,
    save: SaveData,
    onDismiss: () -> Unit,
    onSelectStartLevel: (String, StartLevel) -> Unit,
    onConfirmHowToPlay: (String) -> Unit,
    onPlayAgain: (String) -> Unit,
    onBackToMenu: (String) -> Unit,
) {
    val colors = LocalBrainColors.current
    val lang = save.lang
    val tr: (String, Map<String, Any>) -> String = { k, p -> Strings.t(lang, k, p) }

    BackHandler {
        when (modal) {
            is ActiveModal.Results -> onBackToMenu(modal.gameId)
            else -> onDismiss()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.scrim)
            .clickable(enabled = modal !is ActiveModal.Results, onClick = onDismiss)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (modal is ActiveModal.Results && modal.confettiNonce != 0) {
            ConfettiOverlay(nonce = modal.confettiNonce)
        }

        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .shadow(20.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(28.dp))
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (modal) {
                is ActiveModal.HowToPlay -> {
                    val g = GameRegistry.gameById(modal.gameId) ?: return@Column
                    Text(text = g.icon, fontSize = 52.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tr(g.nameKey, emptyMap()),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = Strings.rich(tr(g.howKey, emptyMap())),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = tr("level.pick", emptyMap()),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LevelPickerRow(
                        current = StartLevel.fromSkill(save.skill[g.id] ?: 3.5),
                        lang = lang,
                        onPick = { onSelectStartLevel(g.id, it) },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tr("level.hint", emptyMap()),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = Strings.rich(tr("modal.livesRule", emptyMap())),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    ArcadePrimaryButton(
                        text = tr("modal.start", emptyMap()),
                        onClick = { onConfirmHowToPlay(g.id) },
                        tag = "modal_start_button",
                    )
                }

                is ActiveModal.LevelPicker -> {
                    val g = GameRegistry.gameById(modal.gameId) ?: return@Column
                    Text(text = g.icon, fontSize = 52.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tr("level.pick", emptyMap()),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tr(g.nameKey, emptyMap()),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.muted,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    LevelPickerRow(
                        current = StartLevel.fromSkill(save.skill[g.id] ?: 3.5),
                        lang = lang,
                        onPick = { onSelectStartLevel(g.id, it) },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tr("level.hint", emptyMap()),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ArcadePrimaryButton(
                        text = tr("level.close", emptyMap()),
                        onClick = onDismiss,
                        tag = "level_picker_done_button",
                    )
                }

                is ActiveModal.ComingSoon -> {
                    val z = GameRegistry.zoneById(modal.zoneId) ?: return@Column
                    Text(text = z.icon, fontSize = 52.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr(z.nameKey, emptyMap()),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr("zone.soonBody", mapOf("name" to tr(z.nameKey, emptyMap()))),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ArcadePrimaryButton(
                        text = tr("zone.ok", emptyMap()),
                        onClick = onDismiss,
                        tag = "coming_soon_ok_button",
                    )
                }

                is ActiveModal.Results -> {
                    val title = tr("results.title.${modal.stars.coerceIn(0, 3)}", emptyMap())
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "⭐".repeat(modal.stars) + "☆".repeat((3 - modal.stars).coerceAtLeast(0)),
                        fontSize = 36.sp,
                        letterSpacing = 6.sp,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = modal.score.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = colors.onSurface,
                    )
                    if (modal.newBest) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.warnBg)
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = tr("results.newBest", emptyMap()),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.onWarn,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    val lvSub = when {
                        modal.endLevel > modal.startLevel -> tr("results.levelUp", emptyMap())
                        modal.endLevel < modal.startLevel -> tr("results.levelDown", emptyMap())
                        else -> tr("results.levelSame", emptyMap())
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        ResultStat("${modal.accuracyPct}%", tr("results.accuracy", emptyMap()))
                        ResultStat(modal.maxCombo.toString(), tr("results.bestStreak", emptyMap()))
                        ResultStat(tr("home.level", mapOf("n" to modal.endLevel)), lvSub)
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    ArcadePrimaryButton(
                        text = tr("results.playAgain", emptyMap()),
                        onClick = { onPlayAgain(modal.gameId) },
                        tag = "results_play_again_button",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ArcadePrimaryButton(
                        text = tr("results.menu", emptyMap()),
                        onClick = { onBackToMenu(modal.gameId) },
                        isAlt = true,
                        tag = "results_menu_button",
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelPickerRow(
    current: StartLevel,
    lang: AppLang,
    onPick: (StartLevel) -> Unit,
) {
    val colors = LocalBrainColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StartLevel.entries.forEach { lv ->
            val selected = lv == current
            val shape = RoundedCornerShape(16.dp)
            val bgMod = if (selected) {
                Modifier
                    .clip(shape)
                    .background(Brush.horizontalGradient(listOf(colors.primary, colors.primaryEnd)))
            } else {
                Modifier
                    .clip(shape)
                    .background(colors.surface2)
                    .border(1.dp, colors.border, shape)
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .then(bgMod)
                    .clickable { onPick(lv) }
                    .testTag("start_level_${lv.key}")
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            ) {
                Text(
                    text = Strings.t(lang, "level.${lv.key}"),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 14.sp),
                    color = if (selected) colors.onPrimary else colors.onSurface,
                    maxLines = 1,
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultStat(value: String, label: String) {
    val colors = LocalBrainColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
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
private fun ConfettiOverlay(nonce: Int) {
    val particles = remember(nonce) {
        val rng = Random(nonce)
        val emojis = listOf("🎉", "✨", "⭐", "🎊", "💫")
        List(22) {
            Triple(
                emojis[rng.nextInt(emojis.size)],
                rng.nextFloat(), // x fraction
                Pair(rng.nextFloat() * 0.45f, rng.nextInt(18, 32)), // phase offset, fontSize
            )
        }
    }
    val inf = rememberInfiniteTransition(label = "confetti")
    val progress by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(2200, easing = LinearEasing)),
        label = "fall",
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()
        particles.forEach { (emoji, xFrac, meta) ->
            val (phase, fontSize) = meta
            val p = (progress + phase) % 1f
            val x = (xFrac * wPx * 0.92f).roundToInt()
            val y = (-60f + p * (hPx + 120f)).roundToInt()
            Text(
                text = emoji,
                fontSize = fontSize.sp,
                modifier = Modifier
                    .offset { IntOffset(x, y) }
                    .graphicsLayer { rotationZ = p * 360f },
            )
        }
    }
}
