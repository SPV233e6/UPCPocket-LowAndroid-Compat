package com.upcpocket.app.weizhen

import android.os.Bundle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.upcpocket.app.designsystem.DarkMode
import com.upcpocket.app.designsystem.UiStyle
import com.upcpocket.app.ui.theme.LocalUiStyle
import com.upcpocket.app.ui.theme.UpcPocketTheme

@Composable
internal fun rememberWeizhenCompatAppearance(maskedAccount: String?): Bundle {
    val colors = MaterialTheme.colorScheme
    val style = LocalUiStyle.current
    return Bundle().apply {
        putString("style", style.name)
        putBoolean("dark", colors.background.luminance() < 0.5f)
        putString("maskedAccount", maskedAccount)
        putInt("primary", colors.primary.toArgb())
        putInt("onPrimary", colors.onPrimary.toArgb())
        putInt("primaryContainer", colors.primaryContainer.toArgb())
        putInt("onPrimaryContainer", colors.onPrimaryContainer.toArgb())
        putInt("inversePrimary", colors.inversePrimary.toArgb())
        putInt("secondary", colors.secondary.toArgb())
        putInt("onSecondary", colors.onSecondary.toArgb())
        putInt("secondaryContainer", colors.secondaryContainer.toArgb())
        putInt("onSecondaryContainer", colors.onSecondaryContainer.toArgb())
        putInt("tertiary", colors.tertiary.toArgb())
        putInt("onTertiary", colors.onTertiary.toArgb())
        putInt("tertiaryContainer", colors.tertiaryContainer.toArgb())
        putInt("onTertiaryContainer", colors.onTertiaryContainer.toArgb())
        putInt("background", colors.background.toArgb())
        putInt("onBackground", colors.onBackground.toArgb())
        putInt("surface", colors.surface.toArgb())
        putInt("onSurface", colors.onSurface.toArgb())
        putInt("surfaceVariant", colors.surfaceVariant.toArgb())
        putInt("onSurfaceVariant", colors.onSurfaceVariant.toArgb())
        putInt("surfaceTint", colors.surfaceTint.toArgb())
        putInt("inverseSurface", colors.inverseSurface.toArgb())
        putInt("inverseOnSurface", colors.inverseOnSurface.toArgb())
        putInt("error", colors.error.toArgb())
        putInt("onError", colors.onError.toArgb())
        putInt("errorContainer", colors.errorContainer.toArgb())
        putInt("onErrorContainer", colors.onErrorContainer.toArgb())
        putInt("outline", colors.outline.toArgb())
        putInt("outlineVariant", colors.outlineVariant.toArgb())
        putInt("scrim", colors.scrim.toArgb())
        putInt("surfaceBright", colors.surfaceBright.toArgb())
        putInt("surfaceDim", colors.surfaceDim.toArgb())
        putInt("surfaceContainer", colors.surfaceContainer.toArgb())
        putInt("surfaceContainerHigh", colors.surfaceContainerHigh.toArgb())
        putInt("surfaceContainerHighest", colors.surfaceContainerHighest.toArgb())
        putInt("surfaceContainerLow", colors.surfaceContainerLow.toArgb())
        putInt("surfaceContainerLowest", colors.surfaceContainerLowest.toArgb())
    }
}

@Composable
internal fun WeizhenCompatTheme(appearance: Bundle, content: @Composable () -> Unit) {
    val style = runCatching { UiStyle.valueOf(appearance.getString("style").orEmpty()) }.getOrDefault(UiStyle.MATERIAL3)
    UpcPocketTheme(darkMode = if (appearance.getBoolean("dark")) DarkMode.DARK else DarkMode.LIGHT, uiStyle = style) {
        val colors = MaterialTheme.colorScheme.copy(
            primary = if (appearance.containsKey("primary")) Color(appearance.getInt("primary")) else MaterialTheme.colorScheme.primary,
            onPrimary = if (appearance.containsKey("onPrimary")) Color(appearance.getInt("onPrimary")) else MaterialTheme.colorScheme.onPrimary,
            primaryContainer = if (appearance.containsKey("primaryContainer")) Color(appearance.getInt("primaryContainer")) else MaterialTheme.colorScheme.primaryContainer,
            onPrimaryContainer = if (appearance.containsKey("onPrimaryContainer")) Color(appearance.getInt("onPrimaryContainer")) else MaterialTheme.colorScheme.onPrimaryContainer,
            inversePrimary = if (appearance.containsKey("inversePrimary")) Color(appearance.getInt("inversePrimary")) else MaterialTheme.colorScheme.inversePrimary,
            secondary = if (appearance.containsKey("secondary")) Color(appearance.getInt("secondary")) else MaterialTheme.colorScheme.secondary,
            onSecondary = if (appearance.containsKey("onSecondary")) Color(appearance.getInt("onSecondary")) else MaterialTheme.colorScheme.onSecondary,
            secondaryContainer = if (appearance.containsKey("secondaryContainer")) Color(appearance.getInt("secondaryContainer")) else MaterialTheme.colorScheme.secondaryContainer,
            onSecondaryContainer = if (appearance.containsKey("onSecondaryContainer")) Color(appearance.getInt("onSecondaryContainer")) else MaterialTheme.colorScheme.onSecondaryContainer,
            tertiary = if (appearance.containsKey("tertiary")) Color(appearance.getInt("tertiary")) else MaterialTheme.colorScheme.tertiary,
            onTertiary = if (appearance.containsKey("onTertiary")) Color(appearance.getInt("onTertiary")) else MaterialTheme.colorScheme.onTertiary,
            tertiaryContainer = if (appearance.containsKey("tertiaryContainer")) Color(appearance.getInt("tertiaryContainer")) else MaterialTheme.colorScheme.tertiaryContainer,
            onTertiaryContainer = if (appearance.containsKey("onTertiaryContainer")) Color(appearance.getInt("onTertiaryContainer")) else MaterialTheme.colorScheme.onTertiaryContainer,
            background = if (appearance.containsKey("background")) Color(appearance.getInt("background")) else MaterialTheme.colorScheme.background,
            onBackground = if (appearance.containsKey("onBackground")) Color(appearance.getInt("onBackground")) else MaterialTheme.colorScheme.onBackground,
            surface = if (appearance.containsKey("surface")) Color(appearance.getInt("surface")) else MaterialTheme.colorScheme.surface,
            onSurface = if (appearance.containsKey("onSurface")) Color(appearance.getInt("onSurface")) else MaterialTheme.colorScheme.onSurface,
            surfaceVariant = if (appearance.containsKey("surfaceVariant")) Color(appearance.getInt("surfaceVariant")) else MaterialTheme.colorScheme.surfaceVariant,
            onSurfaceVariant = if (appearance.containsKey("onSurfaceVariant")) Color(appearance.getInt("onSurfaceVariant")) else MaterialTheme.colorScheme.onSurfaceVariant,
            surfaceTint = if (appearance.containsKey("surfaceTint")) Color(appearance.getInt("surfaceTint")) else MaterialTheme.colorScheme.surfaceTint,
            inverseSurface = if (appearance.containsKey("inverseSurface")) Color(appearance.getInt("inverseSurface")) else MaterialTheme.colorScheme.inverseSurface,
            inverseOnSurface = if (appearance.containsKey("inverseOnSurface")) Color(appearance.getInt("inverseOnSurface")) else MaterialTheme.colorScheme.inverseOnSurface,
            error = if (appearance.containsKey("error")) Color(appearance.getInt("error")) else MaterialTheme.colorScheme.error,
            onError = if (appearance.containsKey("onError")) Color(appearance.getInt("onError")) else MaterialTheme.colorScheme.onError,
            errorContainer = if (appearance.containsKey("errorContainer")) Color(appearance.getInt("errorContainer")) else MaterialTheme.colorScheme.errorContainer,
            onErrorContainer = if (appearance.containsKey("onErrorContainer")) Color(appearance.getInt("onErrorContainer")) else MaterialTheme.colorScheme.onErrorContainer,
            outline = if (appearance.containsKey("outline")) Color(appearance.getInt("outline")) else MaterialTheme.colorScheme.outline,
            outlineVariant = if (appearance.containsKey("outlineVariant")) Color(appearance.getInt("outlineVariant")) else MaterialTheme.colorScheme.outlineVariant,
            scrim = if (appearance.containsKey("scrim")) Color(appearance.getInt("scrim")) else MaterialTheme.colorScheme.scrim,
            surfaceBright = if (appearance.containsKey("surfaceBright")) Color(appearance.getInt("surfaceBright")) else MaterialTheme.colorScheme.surfaceBright,
            surfaceDim = if (appearance.containsKey("surfaceDim")) Color(appearance.getInt("surfaceDim")) else MaterialTheme.colorScheme.surfaceDim,
            surfaceContainer = if (appearance.containsKey("surfaceContainer")) Color(appearance.getInt("surfaceContainer")) else MaterialTheme.colorScheme.surfaceContainer,
            surfaceContainerHigh = if (appearance.containsKey("surfaceContainerHigh")) Color(appearance.getInt("surfaceContainerHigh")) else MaterialTheme.colorScheme.surfaceContainerHigh,
            surfaceContainerHighest = if (appearance.containsKey("surfaceContainerHighest")) Color(appearance.getInt("surfaceContainerHighest")) else MaterialTheme.colorScheme.surfaceContainerHighest,
            surfaceContainerLow = if (appearance.containsKey("surfaceContainerLow")) Color(appearance.getInt("surfaceContainerLow")) else MaterialTheme.colorScheme.surfaceContainerLow,
            surfaceContainerLowest = if (appearance.containsKey("surfaceContainerLowest")) Color(appearance.getInt("surfaceContainerLowest")) else MaterialTheme.colorScheme.surfaceContainerLowest,
        )
        MaterialTheme(colorScheme = colors) {
            CompositionLocalProvider(LocalContentColor provides colors.onSurface, content = content)
        }
    }
}

