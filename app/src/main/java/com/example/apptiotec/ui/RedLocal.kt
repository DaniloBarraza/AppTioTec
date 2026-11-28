package com.example.apptiotec.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

// Android 17+ pide permiso para llegar a un servidor de la red local.
// Devuelve una función que pide el permiso si falta y luego ejecuta la acción.
// Si el usuario lo niega, la acción se ejecuta igual y se verá el error de conexión.
@Composable
fun rememberConRedLocal(): (() -> Unit) -> Unit {
    val contexto = LocalContext.current
    var pendiente by remember { mutableStateOf<(() -> Unit)?>(null) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        pendiente?.invoke()
        pendiente = null
    }
    return { accion ->
        val faltaPermiso = Build.VERSION.SDK_INT >= 37 && ContextCompat.checkSelfPermission(
            contexto, Manifest.permission.ACCESS_LOCAL_NETWORK
        ) != PackageManager.PERMISSION_GRANTED
        if (faltaPermiso) {
            pendiente = accion
            pedirPermiso.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        } else {
            accion()
        }
    }
}
