package com.ayatu.barquitos.ui.common

import android.os.Build

/**
 * El nombre del móvil tal y como se enseña en «Acerca de»: el fabricante con mayúscula y el
 * modelo, **sin repetir el fabricante** si el modelo ya lo lleva.
 *
 * Hace falta porque `Build.MANUFACTURER` viene en minúscula en casi todos los móviles («google»,
 * «samsung»), y porque hay fabricantes que meten su nombre en el modelo: pegándolos a pelo salía
 * «google Pixel 9 Pro XL» o «Xiaomi Xiaomi 13».
 *
 * La regla va aparte y es **pura** para poder probarla en la JVM: los valores de [Build] no se
 * pueden fingir en una prueba de las que corren sin móvil.
 */
fun nombreDeMovil(fabricante: String, modelo: String): String {
    val marca = fabricante.trim().replaceFirstChar { it.uppercase() }
    val aparato = modelo.trim()
    return when {
        aparato.isEmpty() -> marca
        marca.isEmpty() -> aparato
        aparato.startsWith(marca, ignoreCase = true) -> aparato
        else -> "$marca $aparato"
    }
}

/** El móvil en el que va la app. Solo se enseña en pantalla: no se envía a ningún sitio. */
fun nombreDeMovil(): String = nombreDeMovil(Build.MANUFACTURER, Build.MODEL)
