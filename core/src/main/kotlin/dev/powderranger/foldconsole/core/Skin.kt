package dev.powderranger.foldconsole.core

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * A skin is everything visual that can be swapped without touching layout code.
 * Colors are 0xAARRGGBB. Add a skin by adding a value to [Skins.ALL]; see THEMING.md.
 */
data class Skin(
    val id: String,
    val name: String,
    val author: String,
    val colors: SkinColors,
    val type: TypeScale = TypeScale(),
    val shape: TileShape = TileShape(),
    val density: Density = Density.COMFORTABLE,
)

data class SkinColors(
    val background: Long,
    val surface: Long,
    val surfaceRaised: Long,
    val border: Long,
    val textPrimary: Long,
    val textSecondary: Long,
    val textMono: Long,
    val accent: Long,
    val accentContainer: Long,
    val warn: Long,
    val categoryNetwork: Long,
    val categoryRadio: Long,
    val categoryControl: Long,
    val categoryDevice: Long,
) {
    fun forCategory(c: Category): Long = when (c) {
        Category.NETWORK -> categoryNetwork
        Category.RADIO -> categoryRadio
        Category.CONTROL -> categoryControl
        Category.DEVICE -> categoryDevice
    }
}

/** Font sizes in sp. [monoReadouts] draws tile values in a monospace face. */
data class TypeScale(
    val titleSp: Float = 22f,
    val headingSp: Float = 15f,
    val bodySp: Float = 14f,
    val labelSp: Float = 12f,
    val monoSp: Float = 13f,
    val monoReadouts: Boolean = true,
)

/** Tile and button geometry in dp. */
data class TileShape(val cornerDp: Float = 12f, val borderDp: Float = 1f, val buttonCornerDp: Float = 8f)

/** Spacing presets. Touch targets stay at least 40dp in every density. */
enum class Density(val paddingDp: Float, val gapDp: Float) {
    COMFORTABLE(16f, 14f),
    COMPACT(10f, 8f),
}

object Skins {
    /** The mockup's dark look. */
    val NIGHT = Skin(
        id = "night",
        name = "Night",
        author = "Fold Console",
        colors = SkinColors(
            background = 0xFF0E1116,
            surface = 0xFF151A22,
            surfaceRaised = 0xFF1F2733,
            border = 0xFF2C3542,
            textPrimary = 0xFFE6EAF0,
            textSecondary = 0xFF9AA4B2,
            textMono = 0xFFC9D1DC,
            accent = 0xFF5AA9F2,
            accentContainer = 0xFF1B2E44,
            warn = 0xFFF2A65A,
            categoryNetwork = 0xFFF2A65A,
            categoryRadio = 0xFF5AA9F2,
            categoryControl = 0xFF8FD19E,
            categoryDevice = 0xFFB49CF2,
        ),
    )

    /** A light, high-contrast skin for direct sun. Also proves skins really swap. */
    val DAYLIGHT = Skin(
        id = "daylight",
        name = "Daylight",
        author = "Fold Console",
        colors = SkinColors(
            background = 0xFFF4F6F9,
            surface = 0xFFFFFFFF,
            surfaceRaised = 0xFFE9EDF2,
            border = 0xFFB8C1CC,
            textPrimary = 0xFF0E1116,
            textSecondary = 0xFF46505E,
            textMono = 0xFF1F2733,
            accent = 0xFF0B5CAD,
            accentContainer = 0xFFDCEBFA,
            warn = 0xFF9A4A00,
            categoryNetwork = 0xFF9A4A00,
            categoryRadio = 0xFF0B5CAD,
            categoryControl = 0xFF1E6B33,
            categoryDevice = 0xFF5B3BA8,
        ),
        density = Density.COMFORTABLE,
    )

    val DEFAULT: Skin = NIGHT
    val ALL: List<Skin> = listOf(NIGHT, DAYLIGHT)

    fun byId(id: String?): Skin = ALL.firstOrNull { it.id == id } ?: DEFAULT
}

/** WCAG 2.x contrast, used by tests so every skin stays readable. */
object Contrast {
    private fun channel(c: Int): Double {
        val s = c / 255.0
        return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
    }

    fun luminance(argb: Long): Double {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
    }

    fun ratio(a: Long, b: Long): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }
}
