package com.example.core.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

enum class WindowSizeCategory {
    COMPACT, // Portrait Phones
    MEDIUM,  // Large Phones & Small Tablets (Landscape/Portrait)
    EXPANDED // Large Tablets & TV
}

enum class DeviceFormFactor {
    MOBILE,
    TABLET,
    TELEVISION
}

data class ScreenClassifier(
    val sizeCategory: WindowSizeCategory,
    val formFactor: DeviceFormFactor
)

/**
 * Checks if the current context belongs to an Android TV / Fire TV device.
 */
fun Context.isTvDevice(): Boolean {
    val pm = packageManager
    return pm.hasSystemFeature(PackageManager.FEATURE_TELEVISION) || 
           pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
}

fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

@Composable
fun rememberScreenClassifier(): ScreenClassifier {
    val context = LocalContext.current
    return remember(context) {
        val isTv = context.isTvDevice()
        ScreenClassifier(
            sizeCategory = WindowSizeCategory.COMPACT, // Fallback/default placeholder
            formFactor = if (isTv) DeviceFormFactor.TELEVISION else DeviceFormFactor.MOBILE
        )
    }
}

/**
 * High-performance, container-based adaptive layout helper.
 * Solves viewport rendering bugs inside multi-window modes and foldable screens.
 */
@Composable
fun AdaptiveContainer(
    content: @Composable (ScreenClassifier) -> Unit
) {
    val context = LocalContext.current
    val isTv = remember { context.isTvDevice() }

    BoxWithConstraints {
        val width = maxWidth
        val sizeCategory = when {
            isTv -> WindowSizeCategory.EXPANDED
            width < 600.dp -> WindowSizeCategory.COMPACT
            width < 840.dp -> WindowSizeCategory.MEDIUM
            else -> WindowSizeCategory.EXPANDED
        }

        val formFactor = when {
            isTv -> DeviceFormFactor.TELEVISION
            sizeCategory == WindowSizeCategory.EXPANDED -> DeviceFormFactor.TABLET
            else -> DeviceFormFactor.MOBILE
        }

        val classifier = remember(sizeCategory, formFactor) {
            ScreenClassifier(sizeCategory, formFactor)
        }

        content(classifier)
    }
}
