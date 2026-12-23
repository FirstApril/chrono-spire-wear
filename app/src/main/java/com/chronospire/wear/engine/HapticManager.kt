package com.chronospire.wear.engine

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.chronospire.wear.model.HapticEvent

class HapticManager(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun play(event: HapticEvent) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        val effect = when (event) {
            HapticEvent.LIGHT -> VibrationEffect.createOneShot(14L, 90)
            HapticEvent.SHIELD -> VibrationEffect.createOneShot(24L, 140)
            HapticEvent.HEAVY -> VibrationEffect.createWaveform(longArrayOf(0, 32, 22, 46), intArrayOf(0, 220, 0, 255), -1)
            HapticEvent.WIN -> VibrationEffect.createWaveform(longArrayOf(0, 22, 30, 36), intArrayOf(0, 150, 0, 230), -1)
        }
        vib.vibrate(effect)
    }
}
