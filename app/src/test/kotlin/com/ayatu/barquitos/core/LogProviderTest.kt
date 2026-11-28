package com.ayatu.barquitos.core

import com.ayatu.barquitos.log.LogFileProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Qué ficheros se comparten como texto. Es lo que decide si el registro llega al chat como
 * `Barquitos.log` legible o como un `.bin` que no se abre con nada: la app que lo recibe le
 * pregunta el tipo al proveedor, y el de AndroidX contesta `application/octet-stream` porque
 * Android no conoce la extensión «.log».
 */
class LogProviderTest {

    @Test
    fun `los registros son texto`() {
        assertTrue(LogFileProvider.esRegistro("Barquitos.log"))
        assertTrue(LogFileProvider.esRegistro("Barquitos0001.log"))
        // Da igual cómo venga escrita la extensión.
        assertTrue(LogFileProvider.esRegistro("Barquitos.LOG"))
        assertEquals("text/plain", LogFileProvider.TEXTO)
    }

    @Test
    fun `lo demás no se toca`() {
        // Del resto contesta el FileProvider de AndroidX, que para estos sí acierta.
        assertFalse(LogFileProvider.esRegistro("partida.sav"))
        assertFalse(LogFileProvider.esRegistro("manual_usuario.md"))
        assertFalse(LogFileProvider.esRegistro("log"))
        assertFalse(LogFileProvider.esRegistro("Barquitos.log.gz"))
        assertFalse(LogFileProvider.esRegistro(null))
    }
}
