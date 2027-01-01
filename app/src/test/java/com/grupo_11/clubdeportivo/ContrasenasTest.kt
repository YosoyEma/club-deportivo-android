package com.grupo_11.clubdeportivo

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrasenasTest {

    @Test
    fun aceptaLaContrasenaCorrecta() {
        assertTrue(Contrasenas.coincide("1234", Contrasenas.cifrar("1234")))
    }

    @Test
    fun rechazaOtraContrasena() {
        val guardada = Contrasenas.cifrar("1234")

        assertFalse(Contrasenas.coincide("12345", guardada))
        assertFalse(Contrasenas.coincide("", guardada))
    }

    @Test
    fun noGuardaElTextoOriginal() {
        assertFalse(Contrasenas.cifrar("clave-secreta").contains("clave-secreta"))
    }

    @Test
    fun dosUsuariosConLaMismaContrasenaNoCompartenResumen() {
        assertNotEquals(Contrasenas.cifrar("1234"), Contrasenas.cifrar("1234"))
    }

    @Test
    fun rechazaUnValorGuardadoQueNoEsUnResumen() {
        assertFalse(Contrasenas.coincide("1234", "1234"))
        assertFalse(Contrasenas.coincide("1234", "pbkdf2-sha256\$0\$a\$b"))
        assertFalse(Contrasenas.coincide("1234", "pbkdf2-sha256\$1000\$***\$***"))
    }
}
