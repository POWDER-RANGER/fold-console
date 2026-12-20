package dev.powderranger.foldconsole.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.powderranger.foldconsole.core.Category
import dev.powderranger.foldconsole.core.Contrast
import dev.powderranger.foldconsole.core.Skin
import dev.powderranger.foldconsole.core.Skins

/** The active skin. Read it with `LocalSkin.current` anywhere in the UI. */
val LocalSkin = staticCompositionLocalOf { Skins.DEFAULT }

fun argb(v: Long): Color = Color(v)

/** Shorthand accessors so screens never hard-code a color, size or radius. */
object S {
    val skin: Skin @Composable get() = LocalSkin.current
    val bg: Color @Composable get() = argb(skin.colors.background)
    val surface: Color @Composable get() = argb(skin.colors.surface)
    val raised: Color @Composable get() = argb(skin.colors.surfaceRaised)
    val border: Color @Composable get() = argb(skin.colors.border)
    val text: Color @Composable get() = argb(skin.colors.textPrimary)
    val text2: Color @Composable get() = argb(skin.colors.textSecondary)
    val mono: Color @Composable get() = argb(skin.colors.textMono)
    val accent: Color @Composable get() = argb(skin.colors.accent)
    val accentContainer: Color @Composable get() = argb(skin.colors.accentContainer)
    val warn: Color @Composable get() = argb(skin.colors.warn)
    @Composable fun cat(c: Category): Color = argb(skin.colors.forCategory(c))

    val pad: Dp @Composable get() = skin.density.paddingDp.dp
    val gap: Dp @Composable get() = skin.density.gapDp.dp
    val corner: Dp @Composable get() = skin.shape.cornerDp.dp
    val buttonCorner: Dp @Composable get() = skin.shape.buttonCornerDp.dp
    val borderW: Dp @Composable get() = skin.shape.borderDp.dp

    val titleSp: TextUnit @Composable get() = skin.type.titleSp.sp
    val headingSp: TextUnit @Composable get() = skin.type.headingSp.sp
    val bodySp: TextUnit @Composable get() = skin.type.bodySp.sp
    val labelSp: TextUnit @Composable get() = skin.type.labelSp.sp
    val monoSp: TextUnit @Composable get() = skin.type.monoSp.sp
    val readoutFont: FontFamily @Composable get() = if (skin.type.monoReadouts) FontFamily.Monospace else FontFamily.Default
}

@Composable
fun SkinTheme(skin: Skin, content: @Composable () -> Unit) {
    val c = skin.colors
    val isDark = Contrast.luminance(c.background) < 0.5
    val scheme = if (isDark) {
        darkColorScheme(
            primary = argb(c.accent), onPrimary = argb(c.background),
            background = argb(c.background), onBackground = argb(c.textPrimary),
            surface = argb(c.surface), onSurface = argb(c.textPrimary),
            surfaceVariant = argb(c.surfaceRaised), onSurfaceVariant = argb(c.textSecondary),
            outline = argb(c.border), error = argb(c.warn),
        )
    } else {
        lightColorScheme(
            primary = argb(c.accent), onPrimary = argb(c.surface),
            background = argb(c.background), onBackground = argb(c.textPrimary),
            surface = argb(c.surface), onSurface = argb(c.textPrimary),
            surfaceVariant = argb(c.surfaceRaised), onSurfaceVariant = argb(c.textSecondary),
            outline = argb(c.border), error = argb(c.warn),
        )
    }
    CompositionLocalProvider(LocalSkin provides skin) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
