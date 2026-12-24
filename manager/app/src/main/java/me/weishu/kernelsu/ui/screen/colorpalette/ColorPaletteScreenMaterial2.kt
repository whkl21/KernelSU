package me.weishu.kernelsu.ui.screen.colorpalette

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Slider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.filled.Brightness1
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.material2.Md2BackButton
import me.weishu.kernelsu.ui.component.material2.Md2Card
import me.weishu.kernelsu.ui.component.material2.Md2CardGroup
import me.weishu.kernelsu.ui.component.material2.Md2DropdownItem
import me.weishu.kernelsu.ui.component.material2.Md2Scaffold
import me.weishu.kernelsu.ui.component.material2.Md2SwitchItem
import me.weishu.kernelsu.ui.component.material2.Md2TopAppBar
import me.weishu.kernelsu.ui.theme.ColorMode
import me.weishu.kernelsu.ui.theme.LocalMd2ExtendedColors
import me.weishu.kernelsu.ui.theme.keyColorOptions
import kotlin.math.roundToInt

@Composable
fun ColorPaletteScreenMaterial2(
    state: ColorPaletteUiState,
    actions: ColorPaletteScreenActions,
) {
    val uiState = state.uiState
    val currentColorMode = state.currentColorMode
    val currentKeyColor = uiState.keyColor
    val haptic = LocalHapticFeedback.current
    val ext = LocalMd2ExtendedColors.current

    Md2Scaffold(
        topBar = {
            Md2TopAppBar(
                navigationIcon = { Md2BackButton(onClick = actions.onBack) },
                title = { Text(stringResource(R.string.settings_theme)) },
            )
        },
    ) { paddingValues ->
        val navBars = WindowInsets.navigationBars.asPaddingValues()
        val captionBar = WindowInsets.captionBar.asPaddingValues()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
        ) {
            item {
                Md2ThemePreviewCard()
            }

            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = 0) {
                        Md2ColorSwatch(
                            color = Color(0xFF1976D2),
                            isSelected = currentKeyColor == 0,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                actions.onSetKeyColor(0)
                            },
                        )
                    }
                    items(keyColorOptions, key = { it }) { colorInt ->
                        Md2ColorSwatch(
                            color = Color(colorInt),
                            isSelected = currentKeyColor == colorInt,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                actions.onSetKeyColor(colorInt)
                            },
                        )
                    }
                }
            }

            item {
                val modes = listOf(
                    ColorMode.SYSTEM to Icons.Filled.Brightness4,
                    ColorMode.LIGHT to Icons.Filled.Brightness7,
                    ColorMode.DARK to Icons.Filled.Brightness3,
                    ColorMode.DARK_AMOLED to Icons.Filled.Brightness1,
                )
                Md2Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        modes.forEach { (mode, icon) ->
                            val selected = currentColorMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        actions.onSetColorMode(mode)
                                    },
                                shape = RoundedCornerShape(4.dp),
                                color = if (selected) MaterialTheme.colors.primary else ext.subtleSurface,
                                contentColor = if (selected) MaterialTheme.colors.onPrimary else MaterialTheme.colors.onSurface,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(imageVector = icon, contentDescription = mode.name)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Md2CardGroup(
                    content = buildList {
                        add {
                            Md2SwitchItem(
                                icon = Icons.Rounded.Pin,
                                title = stringResource(R.string.settings_navigation_badge),
                                summary = stringResource(R.string.settings_navigation_badge_summary),
                                checked = uiState.enableNavigationBadge,
                                onCheckedChange = actions.onSetEnableNavigationBadge,
                            )
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            add {
                                Md2SwitchItem(
                                    icon = Icons.AutoMirrored.Rounded.MenuOpen,
                                    title = stringResource(R.string.settings_enable_predictive_back),
                                    summary = stringResource(R.string.settings_enable_predictive_back_summary),
                                    checked = uiState.enablePredictiveBack,
                                    onCheckedChange = actions.onSetEnablePredictiveBack,
                                )
                            }
                        }
                        add {
                            Md2SwitchItem(
                                icon = Icons.Rounded.Swipe,
                                title = stringResource(R.string.settings_enable_swipe_dismiss),
                                summary = stringResource(R.string.settings_enable_swipe_dismiss_summary),
                                checked = uiState.enableSwipeDismiss,
                                onCheckedChange = actions.onSetEnableSwipeDismiss,
                            )
                        }
                        add {
                            Md2SwitchItem(
                                icon = Icons.Rounded.ViewCarousel,
                                title = stringResource(R.string.settings_enable_pager_swipe),
                                summary = stringResource(R.string.settings_enable_pager_swipe_summary),
                                checked = uiState.enablePagerSwipe,
                                onCheckedChange = actions.onSetEnablePagerSwipe,
                            )
                        }
                        add {
                            Md2DropdownItem(
                                icon = Icons.Rounded.ViewCarousel,
                                title = stringResource(R.string.settings_pager_gesture_mode),
                                items = listOf(
                                    stringResource(R.string.settings_pager_gesture_native),
                                    stringResource(R.string.settings_pager_gesture_cross_axis),
                                ),
                                selectedIndex = uiState.pagerInterceptionMode,
                                enabled = uiState.enablePagerSwipe,
                                onItemSelected = actions.onSetPagerInterceptionMode,
                            )
                        }
                    }
                )
            }

            item {
                Md2Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    var sliderValue by remember(uiState.pageScale) { mutableFloatStateOf(uiState.pageScale) }
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.AspectRatio, null, tint = ext.secondaryText)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.settings_page_scale), style = MaterialTheme.typography.subtitle1)
                                Text(
                                    stringResource(R.string.settings_page_scale_summary),
                                    style = MaterialTheme.typography.body2,
                                    color = ext.secondaryText,
                                )
                            }
                            Text(
                                text = "${(sliderValue * 100).toInt()}%",
                                style = MaterialTheme.typography.body2,
                                color = ext.secondaryText,
                            )
                        }
                        Slider(
                            value = sliderValue,
                            onValueChange = { sliderValue = it },
                            onValueChangeFinished = { actions.onSetPageScale(sliderValue) },
                            valueRange = 0.8f..1.1f,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            item {
                Md2Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    var sliderValue by remember(uiState.moduleDescriptionMaxLines) {
                        mutableFloatStateOf(uiState.moduleDescriptionMaxLines.toFloat())
                    }
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Description, null, tint = ext.secondaryText)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    stringResource(R.string.settings_module_description_max_lines),
                                    style = MaterialTheme.typography.subtitle1,
                                )
                                Text(
                                    stringResource(R.string.settings_module_description_max_lines_summary),
                                    style = MaterialTheme.typography.body2,
                                    color = ext.secondaryText,
                                )
                            }
                            Text(
                                text = "${sliderValue.roundToInt()} " + stringResource(R.string.unit_lines),
                                style = MaterialTheme.typography.body2,
                                color = ext.secondaryText,
                            )
                        }
                        Slider(
                            value = sliderValue,
                            onValueChange = { sliderValue = it },
                            onValueChangeFinished = { actions.onSetModuleDescriptionMaxLines(sliderValue.roundToInt()) },
                            valueRange = 1f..5f,
                            steps = 3,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(16.dp + navBars.calculateBottomPadding() + captionBar.calculateBottomPadding()))
            }
        }
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
private fun Md2ThemePreviewCard() {
    val configuration = LocalConfiguration.current
    val screenRatio = configuration.screenWidthDp.toFloat() / configuration.screenHeightDp.toFloat().coerceAtLeast(1f)
    val colors = MaterialTheme.colors
    val ext = LocalMd2ExtendedColors.current

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.38f)
                .aspectRatio(screenRatio),
            shape = RoundedCornerShape(12.dp),
            color = colors.background,
            border = BorderStroke(1.dp, ext.divider),
            elevation = 4.dp,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Classic MD2 colored AppBar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .background(ext.appBarColor)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.caption,
                        color = ext.onAppBarColor,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Card(
                        backgroundColor = ext.statusActiveContainer,
                        shape = RoundedCornerShape(4.dp),
                        elevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp),
                        content = {},
                    )
                    Card(
                        backgroundColor = ext.cardColor,
                        shape = RoundedCornerShape(4.dp),
                        elevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        content = {},
                    )
                }
                Surface(
                    color = ext.cardColor,
                    elevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Home, null, tint = colors.primary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun Md2ColorSwatch(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val checkColor = if (color.luminance() > 0.5f) Color.Black else Color.White
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(color)
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, MaterialTheme.colors.onBackground, CircleShape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = checkColor,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
