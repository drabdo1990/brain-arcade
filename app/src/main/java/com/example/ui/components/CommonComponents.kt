package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalBrainColors

@Composable
fun BrainArcadeBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalBrainColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(colors.primary.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(0f, 0f),
                    radius = size.maxDimension * 0.72f,
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(colors.primary2.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(size.width, size.height),
                    radius = size.maxDimension * 0.65f,
                )
            )
        }
        content()
    }
}

@Composable
fun ArcadeCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = "",
    tint: Color = LocalBrainColors.current.onSurface,
) {
    val colors = LocalBrainColors.current
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
        shape = CircleShape,
        color = colors.surface,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
fun ArcadePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = "",
    isAlt: Boolean = false,
) {
    val colors = LocalBrainColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, label = "btnScale")

    val shape = RoundedCornerShape(16.dp)
    val bgModifier = if (isAlt) {
        Modifier
            .clip(shape)
            .background(colors.surface2)
            .border(1.dp, colors.border, shape)
    } else {
        Modifier
            .shadow(6.dp, shape, ambientColor = colors.primary, spotColor = colors.primary)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(colors.primary, colors.primaryEnd)))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(bgModifier)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                ),
                color = if (isAlt) colors.onSurface else colors.onPrimary,
            )
        }
    }
}

@Composable
fun FeedbackMarkBadge(
    isCorrect: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBrainColors.current
    Box(
        modifier = modifier
            .size(26.dp)
            .shadow(3.dp, CircleShape)
            .clip(CircleShape)
            .background(if (isCorrect) colors.success else colors.danger),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isCorrect) Icons.Rounded.Check else Icons.Rounded.Close,
            contentDescription = null,
            tint = colors.onStatus,
            modifier = Modifier.size(16.dp),
        )
    }
}
