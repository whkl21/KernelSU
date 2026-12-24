package me.weishu.kernelsu.ui.navigation3

import android.os.Parcelable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlin.reflect.KClass

interface NavKey : Parcelable

typealias NavBackStack = SnapshotStateList<Route>

enum class NavSwipeDirection {
    None,
    LeftToRight,
    RightToLeft,
}

@Immutable
data class NavTransitionScope(
    val isRunning: Boolean = false,
)

val LocalNavTransitionScope = compositionLocalOf { NavTransitionScope(isRunning = false) }

@Composable
fun rememberNavBackStack(startRoute: Route): NavBackStack {
    val saver = remember {
        Saver<SnapshotStateList<Route>, ArrayList<Route>>(
            save = { ArrayList(it) },
            restore = { saved ->
                mutableStateListOf<Route>().apply {
                    if (saved.isEmpty()) add(startRoute) else addAll(saved)
                }
            }
        )
    }
    return rememberSaveable(saver = saver) {
        mutableStateListOf(startRoute)
    }
}

class NavEntrySpec(
    val swipeDismiss: NavSwipeDirection,
    val content: @Composable (Route) -> Unit,
)

class NavDisplayBuilder {
    @PublishedApi
    internal val entries = mutableMapOf<KClass<out Route>, NavEntrySpec>()

    inline fun <reified T : Route> entry(
        swipeDismiss: NavSwipeDirection = NavSwipeDirection.None,
        noinline content: @Composable (T) -> Unit,
    ) {
        entries[T::class] = NavEntrySpec(
            swipeDismiss = swipeDismiss,
            content = { route -> content(route as T) },
        )
    }
}

@Composable
fun NavDisplay(
    backStack: NavBackStack,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    builder: NavDisplayBuilder.() -> Unit,
) {
    val entries = NavDisplayBuilder().apply(builder).entries
    val stateHolder = rememberSaveableStateHolder()
    val currentRoute = backStack.lastOrNull() ?: return

    val previousSizeRef = remember { intArrayOf(backStack.size) }
    val isPop = backStack.size < previousSizeRef[0]
    SideEffect {
        previousSizeRef[0] = backStack.size
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = backStack.size > 1,
        onBackCompleted = onBack,
    )

    val edgeWidthPx = with(LocalDensity.current) { 32.dp.toPx() }
    val swipeThresholdPx = with(LocalDensity.current) { 96.dp.toPx() }

    AnimatedContent(
        targetState = currentRoute,
        modifier = modifier.fillMaxSize(),
        transitionSpec = {
            if (isPop) {
                (slideInHorizontally(animationSpec = tween(220)) { -it / 4 } + fadeIn(tween(180)))
                    .togetherWith(
                        slideOutHorizontally(animationSpec = tween(220)) { it / 3 } + fadeOut(tween(180))
                    )
            } else {
                (slideInHorizontally(animationSpec = tween(220)) { it / 3 } + fadeIn(tween(180)))
                    .togetherWith(
                        slideOutHorizontally(animationSpec = tween(220)) { -it / 4 } + fadeOut(tween(180))
                    )
            }
        },
        label = "NavDisplay",
    ) { route ->
        val spec = entries[route::class]
        val swipeDirection = if (backStack.size > 1) {
            spec?.swipeDismiss ?: NavSwipeDirection.None
        } else {
            NavSwipeDirection.None
        }
        val swipeModifier = if (swipeDirection != NavSwipeDirection.None) {
            Modifier.pointerInput(route, swipeDirection) {
                var tracking = false
                var totalDrag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        totalDrag = 0f
                        tracking = when (swipeDirection) {
                            NavSwipeDirection.LeftToRight -> offset.x <= edgeWidthPx
                            NavSwipeDirection.RightToLeft -> offset.x >= size.width - edgeWidthPx
                            NavSwipeDirection.None -> false
                        }
                    },
                    onDragEnd = {
                        if (tracking) {
                            val triggered = when (swipeDirection) {
                                NavSwipeDirection.LeftToRight -> totalDrag >= swipeThresholdPx
                                NavSwipeDirection.RightToLeft -> totalDrag <= -swipeThresholdPx
                                NavSwipeDirection.None -> false
                            }
                            if (triggered) {
                                onBack()
                            }
                        }
                        tracking = false
                        totalDrag = 0f
                    },
                    onDragCancel = {
                        tracking = false
                        totalDrag = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        if (tracking) {
                            totalDrag += dragAmount
                        }
                    },
                )
            }
        } else {
            Modifier
        }

        CompositionLocalProvider(
            LocalNavTransitionScope provides NavTransitionScope(isRunning = transition.isRunning)
        ) {
            Box(modifier = Modifier.fillMaxSize().then(swipeModifier)) {
                stateHolder.SaveableStateProvider(key = route) {
                    spec?.content?.invoke(route)
                }
            }
        }
    }
}
