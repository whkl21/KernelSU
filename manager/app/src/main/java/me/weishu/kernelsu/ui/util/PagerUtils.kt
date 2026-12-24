package me.weishu.kernelsu.ui.util

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import kotlin.math.abs

enum class PagerInterceptionMode {
    Native,
    CrossAxis,
}

val PagerNavigationSpringSpec: AnimationSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

object PagerGestureNestedScrollConnection : NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        // Consume slight horizontal jitter during vertical scrolling to prevent unintended page turns.
        return if (source == NestedScrollSource.UserInput && abs(available.y) > abs(available.x) * 1.5f) {
            Offset(available.x, 0f)
        } else {
            Offset.Zero
        }
    }
}

suspend fun PagerState.springAnimateToPage(page: Int) {
    animateScrollToPage(
        page = page,
        animationSpec = PagerNavigationSpringSpec,
    )
}
