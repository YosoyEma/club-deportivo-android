package com.grupo_11.clubdeportivo

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Guarda y comprueba contraseñas sin conservar el texto original.
 * Formato guardado: pbkdf2-sha256$iteraciones$sal$resumen
 */
object Contrasenas {

    private const val PREFIJO = "pbkdf2-sha256"
    private const val ITERACIONES = 120_000
    private const val BYTES_SAL = 16
    private const val BITS_RESUMEN = 256

    /** Devuelve el resumen que se guarda en la base de datos */
    fun cifrar(contrasena: String): String {
        val sal = ByteArray(BYTES_SAL).also { SecureRandom().nextBytes(it) }
        val resumen = derivar(contrasena, sal, ITERACIONES)
        val base64 = Base64.getEncoder()

        return listOf(
            PREFIJO,
            ITERACIONES.toString(),
            base64.encodeToString(sal),
            base64.encodeToString(resumen)
        ).joinToString("$")
    }

    /** Indica si la contraseña ingresada corresponde al resumen guardado */
    fun coincide(contrasena: String, guardada: String): Boolean {
        val partes = guardada.split("$")
        if (partes.size != 4 || partes[0] != PREFIJO) return false

        val iteraciones = partes[1].toIntOrNull() ?: return false
        if (iteraciones <= 0) return false

        return try {
            val sal = Base64.getDecoder().decode(partes[2])
            val esperado = Base64.getDecoder().decode(partes[3])

            // Comparación en tiempo constante
            MessageDigest.isEqual(esperado, derivar(contrasena, sal, iteraciones))
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    private fun derivar(contrasena: String, sal: ByteArray, iteraciones: Int): ByteArray {
        // PBEKeySpec no admite una contraseña vacía en todas las versiones
        require(contrasena.isNotEmpty()) { "La contraseña no puede estar vacía" }

        val especificacion = PBEKeySpec(
            contrasena.toCharArray(),
            sal,
            iteraciones,
            BITS_RESUMEN
        )

        return SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(especificacion)
            .encoded
    }
}
