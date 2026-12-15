package com.nurodash.braingame.ui

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.nurodash.braingame.R
import com.nurodash.braingame.domain.AccentPalette
import com.nurodash.braingame.domain.AchievementId
import com.nurodash.braingame.domain.AppLanguage
import com.nurodash.braingame.domain.AvatarBadge
import com.nurodash.braingame.domain.ColorChoice
import com.nurodash.braingame.domain.GameMode
import java.util.Locale

val LocalLocalizedContext = compositionLocalOf<Context> {
    error("LocalLocalizedContext not provided")
}

@Composable
fun ProvideLocalizedLanguage(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val currentConfig = LocalConfiguration.current
    val localizedContext = remember(baseContext, currentConfig, language) {
        val locale = Locale.forLanguageTag(language.code)
        val config = Configuration(currentConfig)
        config.setLocale(locale)
        baseContext.createConfigurationContext(config)
    }
    CompositionLocalProvider(LocalLocalizedContext provides localizedContext) {
        content()
    }
}

@Composable
fun tr(@StringRes resId: Int, vararg args: Any): String {
    val ctx = LocalLocalizedContext.current
    return if (args.isEmpty()) ctx.getString(resId) else ctx.getString(resId, *args)
}

@StringRes
fun GameMode.titleRes(): Int = when (this) {
    GameMode.MIX_RELAY -> R.string.mode_mix_relay
    GameMode.QUICK_MATH -> R.string.mode_quick_math
    GameMode.NUMBER_POP -> R.string.mode_number_pop
    GameMode.ODD_ONE_OUT -> R.string.mode_odd_one_out
    GameMode.COLOR_TRAP -> R.string.mode_color_trap
    GameMode.MEMORY_FLASH -> R.string.mode_memory_flash
    GameMode.REFLEX_RUSH -> R.string.mode_reflex_rush
}

@StringRes
fun GameMode.descRes(): Int = when (this) {
    GameMode.MIX_RELAY -> R.string.mode_mix_relay_desc
    GameMode.QUICK_MATH -> R.string.mode_quick_math_desc
    GameMode.NUMBER_POP -> R.string.mode_number_pop_desc
    GameMode.ODD_ONE_OUT -> R.string.mode_odd_one_out_desc
    GameMode.COLOR_TRAP -> R.string.mode_color_trap_desc
    GameMode.MEMORY_FLASH -> R.string.mode_memory_flash_desc
    GameMode.REFLEX_RUSH -> R.string.mode_reflex_rush_desc
}

@StringRes
fun ColorChoice.nameRes(): Int = when (this) {
    ColorChoice.RED -> R.string.color_red
    ColorChoice.BLUE -> R.string.color_blue
    ColorChoice.GREEN -> R.string.color_green
    ColorChoice.AMBER -> R.string.color_amber
}

@StringRes
fun AvatarBadge.nameRes(): Int = when (this) {
    AvatarBadge.SPARK -> R.string.avatar_spark
    AvatarBadge.FOX -> R.string.avatar_fox
    AvatarBadge.ROCKET -> R.string.avatar_rocket
    AvatarBadge.LION -> R.string.avatar_lion
    AvatarBadge.CROWN -> R.string.avatar_crown
}

@StringRes
fun AccentPalette.nameRes(): Int = when (this) {
    AccentPalette.OCEAN -> R.string.palette_ocean
    AccentPalette.EMERALD -> R.string.palette_emerald
    AccentPalette.SUNSET -> R.string.palette_sunset
    AccentPalette.AMETHYST -> R.string.palette_amethyst
}

@StringRes
fun AchievementId.titleRes(): Int = when (this) {
    AchievementId.FIRST_SPRINT -> R.string.ach_first_sprint_title
    AchievementId.FEVER_MAX -> R.string.ach_fever_max_title
    AchievementId.HIGH_SCORER -> R.string.ach_high_scorer_title
    AchievementId.SHARPSHOOTER -> R.string.ach_sharpshooter_title
    AchievementId.DAILY_HERO -> R.string.ach_daily_hero_title
    AchievementId.EXPLORER -> R.string.ach_explorer_title
    AchievementId.STREAK_3 -> R.string.ach_streak_3_title
    AchievementId.VETERAN -> R.string.ach_veteran_title
}

@StringRes
fun AchievementId.descRes(): Int = when (this) {
    AchievementId.FIRST_SPRINT -> R.string.ach_first_sprint_desc
    AchievementId.FEVER_MAX -> R.string.ach_fever_max_desc
    AchievementId.HIGH_SCORER -> R.string.ach_high_scorer_desc
    AchievementId.SHARPSHOOTER -> R.string.ach_sharpshooter_desc
    AchievementId.DAILY_HERO -> R.string.ach_daily_hero_desc
    AchievementId.EXPLORER -> R.string.ach_explorer_desc
    AchievementId.STREAK_3 -> R.string.ach_streak_3_desc
    AchievementId.VETERAN -> R.string.ach_veteran_desc
}
