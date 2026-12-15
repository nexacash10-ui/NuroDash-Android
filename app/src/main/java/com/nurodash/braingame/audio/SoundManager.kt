package com.nurodash.braingame.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.nurodash.braingame.R

class SoundManager(context: Context) {

    private val soundPool: SoundPool
    private val sfxCorrect: Int
    private val sfxSlap: Int
    private val sfxBoing: Int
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
            .setMaxStreams(6)
            .setAudioAttributes(attributes)
            .build()

        sfxCorrect = soundPool.load(context, R.raw.sfx_correct, 1)
        sfxSlap = soundPool.load(context, R.raw.sfx_slap, 1)
        sfxBoing = soundPool.load(context, R.raw.sfx_boing, 1)
        sfxWrong = soundPool.load(context, R.raw.sfx_wrong, 1)
        sfxCombo = soundPool.load(context, R.raw.sfx_combo, 1)
        sfxTick = soundPool.load(context, R.raw.sfx_tick, 1)
        sfxFinish = soundPool.load(context, R.raw.sfx_finish, 1)
    }

    fun playCorrect(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxCorrect, 0.88f, 0.88f, 1, 0, 1.0f)
    }

    fun playSlap(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxSlap, 0.95f, 0.95f, 1, 0, 1.0f)
    }

    fun playBoing(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxBoing, 0.92f, 0.92f, 1, 0, 1.0f)
    }

    fun playWrong(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxWrong, 0.9f, 0.9f, 1, 0, 1.0f)
    }

    fun playCombo(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxCombo, 0.95f, 0.95f, 1, 0, 1.0f)
    }

    fun playTick(enabled: Boolean) {
        if (enabled && !released) soundPool.play(sfxTick, 0.52f, 0.52f, 1, 0, 1.0f)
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
