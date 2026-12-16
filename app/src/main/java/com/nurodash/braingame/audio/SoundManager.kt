package com.nurodash.braingame.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.nurodash.braingame.R

class SoundManager(context: Context) {

    private val soundPool: SoundPool
    private val sfxJump: Int
    private val sfxWhistle: Int
    private val sfxHorn: Int
    private val sfxTurbo: Int
    private val sfxCorrect: Int
    private val sfxWrong: Int
    private val sfxCombo: Int
    private val sfxTick: Int
    private val sfxFinish: Int
    private var released = false

    init {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(7)
            .setAudioAttributes(attributes)
            .build()

        sfxJump = soundPool.load(context, R.raw.sfx_jump, 1)
        sfxWhistle = soundPool.load(context, R.raw.sfx_whistle, 1)
        sfxHorn = soundPool.load(context, R.raw.sfx_horn, 1)
        sfxTurbo = soundPool.load(context, R.raw.sfx_turbo, 1)
        sfxCorrect = soundPool.load(context, R.raw.sfx_correct, 1)
        sfxWrong = soundPool.load(context, R.raw.sfx_wrong, 1)
        sfxCombo = soundPool.load(context, R.raw.sfx_combo, 1)
        sfxTick = soundPool.load(context, R.raw.sfx_tick, 1)
        sfxFinish = soundPool.load(context, R.raw.sfx_finish, 1)
    }

    fun playJump(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxJump, 0.92f, 0.92f, 1, 0, 1.0f)
    }

    fun playWhistle(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxWhistle, 0.88f, 0.88f, 1, 0, 1.0f)
    }

    fun playHorn(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxHorn, 0.95f, 0.95f, 1, 0, 1.0f)
    }

    fun playTurbo(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxTurbo, 0.95f, 0.95f, 1, 0, 1.0f)
    }

    fun playCorrect(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxCorrect, 0.85f, 0.85f, 1, 0, 1.0f)
    }

    fun playWrong(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxWrong, 0.9f, 0.9f, 1, 0, 1.0f)
    }

    fun playCombo(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxCombo, 0.95f, 0.95f, 1, 0, 1.0f)
    }

    fun playTick(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxTick, 0.48f, 0.48f, 1, 0, 1.0f)
    }

    fun playFinish(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxFinish, 0.95f, 0.95f, 1, 0, 1.0f)
    }

    fun release() {
        if (!released) {
            released = true
            soundPool.release()
        }
    }
}
