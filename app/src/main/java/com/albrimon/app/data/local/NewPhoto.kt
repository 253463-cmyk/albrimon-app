package com.albrimon.app.data.local

import android.net.Uri

/**
 * **Qué es:** Modelo de dominio auxiliar.
 * **Función principal:** Describe una foto recién creada: la ruta relativa que se guarda y el Uri donde la cámara escribe.
 *
 * Foto nueva lista para que la cámara escriba en [uri]; [relativePath] es lo que se guarda en la BD.
 */
data class NewPhoto(val relativePath: String, val uri: Uri)
