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
import com.nurodash.braingame.domain.FunnyRide
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.LungiStyle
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
    GameMode.LUNGI_RUN -> R.string.mode_lungi_run
    GameMode.FUNNY_PUZZLE -> R.string.mode_funny_puzzle
    GameMode.CRAZY_RACE -> R.string.mode_crazy_race
}

@StringRes
fun GameMode.descRes(): Int = when (this) {
    GameMode.LUNGI_RUN -> R.string.mode_lungi_run_desc
    GameMode.FUNNY_PUZZLE -> R.string.mode_funny_puzzle_desc
    GameMode.CRAZY_RACE -> R.string.mode_crazy_race_desc
}

@StringRes
fun levelNameRes(mode: GameMode, levelNumber: Int): Int = when (mode) {
    GameMode.LUNGI_RUN -> when (levelNumber) {
        1 -> R.string.lvl_run_1
        2 -> R.string.lvl_run_2
        3 -> R.string.lvl_run_3
        4 -> R.string.lvl_run_4
        else -> R.string.lvl_run_5
    }
    GameMode.FUNNY_PUZZLE -> when (levelNumber) {
        1 -> R.string.lvl_puz_1
        2 -> R.string.lvl_puz_2
        3 -> R.string.lvl_puz_3
        4 -> R.string.lvl_puz_4
        5 -> R.string.lvl_puz_5
        6 -> R.string.lvl_puz_6
        7 -> R.string.lvl_puz_7
        else -> R.string.lvl_puz_8
    }
    GameMode.CRAZY_RACE -> when (levelNumber) {
        1 -> R.string.lvl_race_1
        2 -> R.string.lvl_race_2
        3 -> R.string.lvl_race_3
        4 -> R.string.lvl_race_4
        else -> R.string.lvl_race_5
    }
}

@StringRes
fun LungiStyle.nameRes(): Int = when (this) {
    LungiStyle.CLASSIC -> R.string.lungi_classic
    LungiStyle.ROYAL -> R.string.lungi_royal
    LungiStyle.NEON -> R.string.lungi_neon
    LungiStyle.HERO -> R.string.lungi_hero
}

@StringRes
fun FunnyRide.nameRes(): Int = when (this) {
    FunnyRide.RICKSHAW -> R.string.ride_rickshaw
    FunnyRide.TORTOISE -> R.string.ride_tortoise
    FunnyRide.CHICKEN -> R.string.ride_chicken
    FunnyRide.BANANA -> R.string.ride_banana
    FunnyRide.UFO -> R.string.ride_ufo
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
    AchievementId.STAR_HUNTER -> R.string.ach_star_hunter_title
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
    AchievementId.STAR_HUNTER -> R.string.ach_star_hunter_desc
    AchievementId.DAILY_HERO -> R.string.ach_daily_hero_desc
    AchievementId.EXPLORER -> R.string.ach_explorer_desc
    AchievementId.STREAK_3 -> R.string.ach_streak_3_desc
    AchievementId.VETERAN -> R.string.ach_veteran_desc
}

@StringRes
fun funnyRankResForScore(score: Int): Int = when {
    score >= 1100 -> R.string.rank_legend
    score >= 650 -> R.string.rank_slapper
    score >= 250 -> R.string.rank_silly
    else -> R.string.rank_sleepy
}
