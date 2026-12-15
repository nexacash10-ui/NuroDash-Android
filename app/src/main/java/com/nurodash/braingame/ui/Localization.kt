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
    GameMode.MOSQUITO_SLAP -> R.string.mode_mosquito_slap
    GameMode.FEED_PANDA -> R.string.mode_feed_panda
    GameMode.CATCH_CHICKEN -> R.string.mode_catch_chicken
    GameMode.DONT_PRESS -> R.string.mode_dont_press
    GameMode.SILLY_SPOTTER -> R.string.mode_silly_spotter
    GameMode.SILLY_MATH -> R.string.mode_silly_math
}

@StringRes
fun GameMode.descRes(): Int = when (this) {
    GameMode.MIX_RELAY -> R.string.mode_mix_relay_desc
    GameMode.MOSQUITO_SLAP -> R.string.mode_mosquito_slap_desc
    GameMode.FEED_PANDA -> R.string.mode_feed_panda_desc
    GameMode.CATCH_CHICKEN -> R.string.mode_catch_chicken_desc
    GameMode.DONT_PRESS -> R.string.mode_dont_press_desc
    GameMode.SILLY_SPOTTER -> R.string.mode_silly_spotter_desc
    GameMode.SILLY_MATH -> R.string.mode_silly_math_desc
}

@StringRes
fun AvatarBadge.nameRes(): Int = when (this) {
    AvatarBadge.GOOFY -> R.string.avatar_goofy
    AvatarBadge.PANDA -> R.string.avatar_panda
    AvatarBadge.CHICKEN -> R.string.avatar_chicken
    AvatarBadge.MOSQUITO -> R.string.avatar_mosquito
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

@StringRes
fun funnyRankResForScore(score: Int): Int = when {
    score >= 1200 -> R.string.rank_legend
    score >= 700 -> R.string.rank_slapper
    score >= 250 -> R.string.rank_silly
    else -> R.string.rank_sleepy
}
