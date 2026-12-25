package com.aurakey.keyboard.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class KeyboardThemeId(
    val displayName: String,
    val subtitle: String,
    val isDark: Boolean
) {
    OBSIDIAN_GLASS("Obsidian Glass", "AMOLED dark with frosted keys & cyan glow", true),
    AURORA_BOREALIS("Aurora Borealis", "Deep midnight emerald-to-cyan gradient", true),
    CYBER_NEON("Cyber Neon", "Pitch black with electric magenta & blue", true),
    NORDIC_FROST("Nordic Frost", "Crisp frosted daylight glass & slate", false),
    SUNSET_VELVET("Sunset Velvet", "Warm charcoal with coral-amber accents", true),
    MONET_DYNAMIC("Monet Dynamic", "Adapts to your Android wallpaper colors", true)
}

data class KeyboardThemePalette(
    val id: KeyboardThemeId,
    val backgroundStart: Color,
    val backgroundEnd: Color,
    val toolbarBackground: Color,
    val keyBackground: Color,
    val keyPressedBackground: Color,
    val specialKeyBackground: Color,
    val specialKeyPressedBackground: Color,
    val actionKeyBackground: Color,
    val actionKeyContent: Color,
    val keyText: Color,
    val keyHintText: Color,
    val keyBorder: Color,
    val accent: Color,
    val accentSoft: Color,
    val popupBackground: Color,
    val popupText: Color,
    val divider: Color,
    val isDark: Boolean
) {
    val backgroundBrush: Brush
        get() = Brush.verticalGradient(listOf(backgroundStart, backgroundEnd))
}

object KeyboardThemes {

    fun getPalette(id: KeyboardThemeId, context: Context? = null): KeyboardThemePalette {
        return when (id) {
            KeyboardThemeId.OBSIDIAN_GLASS -> ObsidianGlass
            KeyboardThemeId.AURORA_BOREALIS -> AuroraBorealis
            KeyboardThemeId.CYBER_NEON -> CyberNeon
            KeyboardThemeId.NORDIC_FROST -> NordicFrost
            KeyboardThemeId.SUNSET_VELVET -> SunsetVelvet
            KeyboardThemeId.MONET_DYNAMIC -> monetPalette(context)
        }
    }

    val ObsidianGlass = KeyboardThemePalette(
        id = KeyboardThemeId.OBSIDIAN_GLASS,
        backgroundStart = Color(0xFF0A0D14),
        backgroundEnd = Color(0xFF111827),
        toolbarBackground = Color(0xFF0F1522),
        keyBackground = Color(0xFF1E2638),
        keyPressedBackground = Color(0xFF2E3B56),
        specialKeyBackground = Color(0xFF161D2C),
        specialKeyPressedBackground = Color(0xFF253047),
        actionKeyBackground = Color(0xFF38BDF8),
        actionKeyContent = Color(0xFF06131F),
        keyText = Color(0xFFF1F5F9),
        keyHintText = Color(0xFF94A3B8),
        keyBorder = Color(0x337DD3FC),
        accent = Color(0xFF38BDF8),
        accentSoft = Color(0x2638BDF8),
        popupBackground = Color(0xFF28354D),
        popupText = Color(0xFFFFFFFF),
        divider = Color(0x1FFFFFFF),
        isDark = true
    )

    val AuroraBorealis = KeyboardThemePalette(
        id = KeyboardThemeId.AURORA_BOREALIS,
        backgroundStart = Color(0xFF071A1F),
        backgroundEnd = Color(0xFF0E132B),
        toolbarBackground = Color(0xFF091E24),
        keyBackground = Color(0xFF132D36),
        keyPressedBackground = Color(0xFF1D4854),
        specialKeyBackground = Color(0xFF0D2129),
        specialKeyPressedBackground = Color(0xFF173844),
        actionKeyBackground = Color(0xFF34D399),
        actionKeyContent = Color(0xFF042016),
        keyText = Color(0xFFECFDF5),
        keyHintText = Color(0xFF6EE7B7),
        keyBorder = Color(0x3334D399),
        accent = Color(0xFF34D399),
        accentSoft = Color(0x2634D399),
        popupBackground = Color(0xFF184452),
        popupText = Color(0xFFECFDF5),
        divider = Color(0x2234D399),
        isDark = true
    )

    val CyberNeon = KeyboardThemePalette(
        id = KeyboardThemeId.CYBER_NEON,
        backgroundStart = Color(0xFF05050A),
        backgroundEnd = Color(0xFF12071D),
        toolbarBackground = Color(0xFF0A0612),
        keyBackground = Color(0xFF151024),
        keyPressedBackground = Color(0xFF2B1B4A),
        specialKeyBackground = Color(0xFF100A1C),
        specialKeyPressedBackground = Color(0xFF22143B),
        actionKeyBackground = Color(0xFFF43F5E),
        actionKeyContent = Color(0xFFFFFFFF),
        keyText = Color(0xFFF8FAFC),
        keyHintText = Color(0xFFC084FC),
        keyBorder = Color(0x66EC4899),
        accent = Color(0xFFEC4899),
        accentSoft = Color(0x29EC4899),
        popupBackground = Color(0xFF3B1D5E),
        popupText = Color(0xFFFFFFFF),
        divider = Color(0x33EC4899),
        isDark = true
    )

    val NordicFrost = KeyboardThemePalette(
        id = KeyboardThemeId.NORDIC_FROST,
        backgroundStart = Color(0xFFE8EEF5),
        backgroundEnd = Color(0xFFDCE5F0),
        toolbarBackground = Color(0xFFF1F5F9),
        keyBackground = Color(0xFFFFFFFF),
        keyPressedBackground = Color(0xFFDBEAFE),
        specialKeyBackground = Color(0xFFCBD5E1),
        specialKeyPressedBackground = Color(0xFF94A3B8),
        actionKeyBackground = Color(0xFF0284C7),
        actionKeyContent = Color(0xFFFFFFFF),
        keyText = Color(0xFF0F172A),
        keyHintText = Color(0xFF64748B),
        keyBorder = Color(0x260F172A),
        accent = Color(0xFF0284C7),
        accentSoft = Color(0x1F0284C7),
        popupBackground = Color(0xFF0F172A),
        popupText = Color(0xFFFFFFFF),
        divider = Color(0x1A0F172A),
        isDark = false
    )

    val SunsetVelvet = KeyboardThemePalette(
        id = KeyboardThemeId.SUNSET_VELVET,
        backgroundStart = Color(0xFF1A1116),
        backgroundEnd = Color(0xFF23141B),
        toolbarBackground = Color(0xFF1E1319),
        keyBackground = Color(0xFF2E1E26),
        keyPressedBackground = Color(0xFF472C39),
        specialKeyBackground = Color(0xFF24161D),
        specialKeyPressedBackground = Color(0xFF3A232E),
        actionKeyBackground = Color(0xFFFB7185),
        actionKeyContent = Color(0xFF21070C),
        keyText = Color(0xFFFFF1F2),
        keyHintText = Color(0xFFFDA4AF),
        keyBorder = Color(0x33FB923C),
        accent = Color(0xFFFB923C),
        accentSoft = Color(0x26FB923C),
        popupBackground = Color(0xFF4E2A38),
        popupText = Color(0xFFFFF1F2),
        divider = Color(0x24FDA4AF),
        isDark = true
    )

    private fun monetPalette(context: Context?): KeyboardThemePalette {
        if (context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val dynamic = dynamicDarkColorScheme(context)
            return KeyboardThemePalette(
                id = KeyboardThemeId.MONET_DYNAMIC,
                backgroundStart = dynamic.surface,
                backgroundEnd = dynamic.surfaceContainerLowest,
                toolbarBackground = dynamic.surfaceContainerLow,
                keyBackground = dynamic.surfaceContainerHigh,
                keyPressedBackground = dynamic.surfaceContainerHighest,
                specialKeyBackground = dynamic.surfaceContainer,
                specialKeyPressedBackground = dynamic.secondaryContainer,
                actionKeyBackground = dynamic.primary,
                actionKeyContent = dynamic.onPrimary,
                keyText = dynamic.onSurface,
                keyHintText = dynamic.onSurfaceVariant,
                keyBorder = dynamic.outlineVariant.copy(alpha = 0.45f),
                accent = dynamic.primary,
                accentSoft = dynamic.primary.copy(alpha = 0.18f),
                popupBackground = dynamic.inverseSurface,
                popupText = dynamic.inverseOnSurface,
                divider = dynamic.outlineVariant.copy(alpha = 0.3f),
                isDark = true
            )
        }
        return ObsidianGlass.copy(id = KeyboardThemeId.MONET_DYNAMIC)
    }
}
