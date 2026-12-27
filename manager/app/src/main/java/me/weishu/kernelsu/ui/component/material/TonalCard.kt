package me.weishu.kernelsu.ui.component.material

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.ui.theme.isInDarkTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TonalCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
    contentColor: Color = contentColorFor(containerColor),
    shape: Shape = RoundedCornerShape(12.dp),
    elevation: CardElevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable () -> Unit,
) {
    val isDark = isInDarkTheme()
    val shadowModifier = modifier.dropShadow(shape = shape) {
        radius = 4.dp.toPx()
        spread = 0f
        offset = Offset(0f, 1.5.dp.toPx())
        color = Color.Black
        alpha = if (isDark) 0.36f else 0.16f
    }
    val colors = CardDefaults.elevatedCardColors(
        containerColor = containerColor,
        contentColor = contentColor,
    )
    when {
        onLongClick != null -> ElevatedCard(
            modifier = shadowModifier,
            colors = colors,
            shape = shape,
            elevation = elevation,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        enabled = enabled,
                        onClick = onClick ?: {},
                        onLongClick = onLongClick,
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                    )
            ) {
                content()
            }
        }

        onClick != null -> ElevatedCard(
            onClick = onClick,
            modifier = shadowModifier,
            enabled = enabled,
            colors = colors,
            shape = shape,
            elevation = elevation,
            interactionSource = interactionSource,
        ) { content() }

        else -> ElevatedCard(
            modifier = shadowModifier,
            colors = colors,
            shape = shape,
            elevation = elevation,
        ) { content() }
    }
}
