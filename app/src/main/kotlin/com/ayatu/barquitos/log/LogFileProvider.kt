package com.ayatu.barquitos.log

import android.net.Uri
import androidx.core.content.FileProvider

/**
 * El `FileProvider` con el que se comparte el registro, con una sola diferencia respecto al de
 * AndroidX: dice que un `.log` es **texto**.
 *
 * Hace falta porque `FileProvider.getType()` saca el tipo de la **extensión**, Android no conoce
 * «.log» y devuelve `application/octet-stream`. WhatsApp hace caso a eso y guarda el fichero como
 * **«.bin»**, que luego no se abre con nada. Poner `type = "text/plain"` en el Intent no basta: la
 * aplicación que recibe el fichero pregunta al proveedor por el tipo del `Uri`.
 *
 * No se renombra el fichero a `.txt`: el registro se llama `Barquitos.log` y así se queda, aquí y
 * en el móvil.
 */
class LogFileProvider : FileProvider() {

    override fun getType(uri: Uri): String? =
        if (esRegistro(uri.lastPathSegment)) TEXTO else super.getType(uri)

    companion object {

        /** Lo que hay que decirle a la otra app para que lo trate como texto. */
        const val TEXTO = "text/plain"

        /**
         * Si el nombre del fichero es un registro. Regla pura, para poder probarla sin Android:
         * vale tanto para el activo (`Barquitos.log`) como para los rotados
         * (`Barquitos0001.log`), y da igual cómo esté escrita la extensión.
         */
        fun esRegistro(nombre: String?): Boolean = nombre?.endsWith(".log", ignoreCase = true) == true
    }
}
