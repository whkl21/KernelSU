package me.weishu.kernelsu.ui

import androidx.compose.runtime.staticCompositionLocalOf

enum class UiMode(val value: String, val displayName: String) {
    Material2("material2", "Material 2"),
    Material("material", "Material 3");

    companion object {
        fun fromValue(value: String): UiMode = when (value) {
            Material.value -> Material
            else -> Material2
        }

        val DEFAULT_VALUE = Material2.value
    }
}

val LocalUiMode = staticCompositionLocalOf { UiMode.Material2 }
