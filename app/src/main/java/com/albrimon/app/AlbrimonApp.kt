package com.albrimon.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * **Qué es:** Clase Application.
 * **Función principal:** Punto de arranque de la app; activa Hilt para inyectar dependencias en todos los componentes.
 */
@HiltAndroidApp
class AlbrimonApp : Application()
