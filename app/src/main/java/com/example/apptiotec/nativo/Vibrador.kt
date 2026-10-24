package com.example.apptiotec.nativo

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

// Recurso nativo: VIBRACIÓN. Se usa como retroalimentación cuando el usuario se equivoca.
object Vibrador {

    @Suppress("DEPRECATION")
    fun vibrar(context: Context, milisegundos: Long = 200) {
        val vibrador = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (!vibrador.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrador.vibrate(VibrationEffect.createOneShot(milisegundos, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrador.vibrate(milisegundos)
        }
    }
}
