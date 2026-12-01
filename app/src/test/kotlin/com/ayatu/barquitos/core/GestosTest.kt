package com.ayatu.barquitos.core

import com.ayatu.barquitos.ui.common.ContadorDeToques
import com.ayatu.barquitos.ui.common.TOQUES_PARA_ABRIR
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * El gesto escondido que abre «Registro e historial» desde «Ayuda y Versión»: siete toques
 * seguidos en el texto de la versión, como las opciones de desarrollador de Android. Lo que se
 * prueba aquí es la cuenta: que no se abra sin querer, que avise solo a partir del tercer toque y
 * que una pausa la haga empezar de cero.
 */
class GestosTest {

    @Test
    fun `siete toques seguidos abren el registro`() {
        val contador = ContadorDeToques()
        var ultimo = -1
        repeat(TOQUES_PARA_ABRIR) { i -> ultimo = contador.toca(i * 300L) }
        assertEquals(0, ultimo)
    }

    @Test
    fun `los dos primeros toques no avisan de nada`() {
        val contador = ContadorDeToques()
        assertEquals(-1, contador.toca(0L))
        assertEquals(-1, contador.toca(300L))
    }

    @Test
    fun `desde el tercero dice cuantos faltan`() {
        val contador = ContadorDeToques()
        assertEquals(-1, contador.toca(0L))
        assertEquals(-1, contador.toca(300L))
        assertEquals(4, contador.toca(600L))
        assertEquals(3, contador.toca(900L))
        assertEquals(2, contador.toca(1_200L))
        assertEquals(1, contador.toca(1_500L))
        assertEquals(0, contador.toca(1_800L))
    }

    @Test
    fun `una pausa larga vuelve a empezar la cuenta`() {
        val contador = ContadorDeToques()
        repeat(TOQUES_PARA_ABRIR - 1) { i -> contador.toca(i * 300L) }
        // El séptimo llega tarde: cuenta como primero y no abre nada.
        assertEquals(-1, contador.toca((TOQUES_PARA_ABRIR - 1) * 300L + 2_001L))
    }

    @Test
    fun `al abrirse la cuenta se reinicia`() {
        val contador = ContadorDeToques()
        repeat(TOQUES_PARA_ABRIR - 1) { i -> contador.toca(i * 100L) }
        assertEquals(0, contador.toca(700L))
        // Para volver a abrirlo hacen falta otros siete toques.
        assertEquals(-1, contador.toca(800L))
    }

    @Test
    fun `tocar despacio pero seguido tambien vale`() {
        val contador = ContadorDeToques()
        var ultimo = -1
        // 1,9 s entre toque y toque: el hueco se mide entre dos, no desde el primero.
        repeat(TOQUES_PARA_ABRIR) { i -> ultimo = contador.toca(i * 1_900L) }
        assertEquals(0, ultimo)
    }
}
