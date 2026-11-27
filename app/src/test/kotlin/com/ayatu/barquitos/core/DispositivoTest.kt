package com.ayatu.barquitos.core

import com.ayatu.barquitos.ui.common.nombreDeMovil
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * El nombre del móvil que sale en «Acerca de». Es lo primero que hace falta cuando Javier pregunta
 * por un fallo, así que tiene que leerse como lo que pone la caja del teléfono y no como lo que
 * trae Android por dentro: `Build.MANUFACTURER` viene en minúscula, y algunos fabricantes repiten
 * su nombre en el modelo.
 */
class DispositivoTest {

    @Test
    fun `el fabricante va con mayúscula`() {
        // Lo que trae un Pixel: «google» en minúscula.
        assertEquals("Google Pixel 9 Pro XL", nombreDeMovil("google", "Pixel 9 Pro XL"))
        assertEquals("Samsung SM-G998B", nombreDeMovil("samsung", "SM-G998B"))
    }

    @Test
    fun `no se repite el fabricante si el modelo ya lo lleva`() {
        assertEquals("Xiaomi 13", nombreDeMovil("Xiaomi", "Xiaomi 13"))
        // Y da igual cómo esté escrito: lo que se enseña es el modelo, tal cual.
        assertEquals("OnePlus 11", nombreDeMovil("oneplus", "OnePlus 11"))
    }

    @Test
    fun `el fabricante solo se quita si el modelo empieza por él`() {
        // «Nokia» dentro del modelo, pero no al principio: ahí no hay repetición que quitar.
        assertEquals("Hmd Nokia X20", nombreDeMovil("hmd", "Nokia X20"))
    }

    @Test
    fun `aguanta los huecos y los valores vacíos`() {
        assertEquals("Google Pixel 8", nombreDeMovil(" google ", " Pixel 8 "))
        assertEquals("Google", nombreDeMovil("google", ""))
        assertEquals("Pixel 8", nombreDeMovil("", "Pixel 8"))
        assertEquals("", nombreDeMovil("", ""))
    }
}
