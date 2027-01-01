package com.grupo_11.clubdeportivo

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Prueba las reglas del club sobre una base SQLite real, sin emulador */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BaseDeDatosTest {

    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private lateinit var base: AdminSQLiteOpenHelper

    private val dni = "40111222"

    @Before
    fun abrir() {
        contexto.deleteDatabase(AdminSQLiteOpenHelper.DATABASE_NAME)
        base = AdminSQLiteOpenHelper(contexto)
    }

    @After
    fun cerrar() {
        base.close()
    }

    private fun altaSocio(apto: Boolean = true) =
        base.registrarSocio(dni, "Persona", "Prueba", "1100000000", apto)

    private fun pagarCuota(dni: String) = base.registrarPago(
        idCuota = base.obtenerCuotaPendiente(dni)!!["idCuota"]!!.toInt(),
        idVisita = null,
        medioPago = "Efectivo",
        cuotasTarjeta = null
    )

    private fun cuotasDe(dni: String): List<Triple<String, String, Int>> {
        val cuotas = mutableListOf<Triple<String, String, Int>>()
        base.readableDatabase.rawQuery(
            """
            SELECT fechaInicio, fechaVencimiento, pagada FROM cuota
            INNER JOIN socio ON socio.idSocio = cuota.idSocio
            WHERE socio.persona_dni = ? ORDER BY fechaVencimiento
            """.trimIndent(),
            arrayOf(dni)
        ).use {
            while (it.moveToNext()) {
                cuotas.add(Triple(it.getString(0), it.getString(1), it.getInt(2)))
            }
        }
        return cuotas
    }

    // INGRESO

    @Test
    fun ingresaConElUsuarioDePrueba() {
        assertTrue(base.validarUsuario("admin", "1234"))
    }

    @Test
    fun noIngresaConDatosIncorrectos() {
        assertFalse(base.validarUsuario("admin", "4321"))
        assertFalse(base.validarUsuario("otro", "1234"))
        assertFalse(base.validarUsuario("admin", "' OR '1'='1"))
    }

    // ALTA DE SOCIOS

    @Test
    fun noDaDeAltaSinAptoFisico() {
        assertEquals(-1L, altaSocio(apto = false))
        assertNull(base.obtenerSocioPorDni(dni))
    }

    @Test
    fun noDaDeAltaDosVecesAlMismoSocio() {
        assertNotEquals(-1L, altaSocio())
        assertEquals(-1L, altaSocio())
    }

    @Test
    fun laPrimeraCuotaVenceUnMesDespuesDelAlta() {
        altaSocio()

        val cuota = cuotasDe(dni).single()
        val alta = LocalDate.parse(cuota.first)
        assertEquals(alta.plusMonths(1), LocalDate.parse(cuota.second))
        assertEquals("Pendiente de pago", base.obtenerSocioPorDni(dni)!!["estado"])
    }

    // PAGO DE CUOTAS

    @Test
    fun alPagarQuedaGeneradaLaCuotaSiguiente() {
        altaSocio()
        assertNotEquals(-1L, pagarCuota(dni))

        val (pagada, siguiente) = cuotasDe(dni)
        val vencimiento = LocalDate.parse(pagada.second)
        assertEquals(1, pagada.third)
        assertEquals(0, siguiente.third)
        assertEquals(vencimiento.plusDays(1), LocalDate.parse(siguiente.first))
        assertEquals(vencimiento.plusMonths(1), LocalDate.parse(siguiente.second))
    }

    @Test
    fun despuesDePagarNoHayNadaPendienteHastaElPeriodoSiguiente() {
        altaSocio()
        pagarCuota(dni)

        assertNull(base.obtenerCuotaPendiente(dni))
        assertEquals("Al día", base.obtenerSocioPorDni(dni)!!["estado"])
    }

    @Test
    fun noCobraDosVecesLaMismaCuota() {
        altaSocio()
        val idCuota = base.obtenerCuotaPendiente(dni)!!["idCuota"]!!.toInt()

        assertNotEquals(-1L, base.registrarPago(idCuota, null, "Efectivo", null))
        assertEquals(-1L, base.registrarPago(idCuota, null, "Efectivo", null))
        assertEquals(2, cuotasDe(dni).size)
    }

    @Test
    fun pagarTardeNoRegalaDias() {
        // Socio de prueba con la cuota vencida hace 10 días
        val deudor = "30123456"
        val vencimiento = LocalDate.parse(cuotasDe(deudor).single().second)
        pagarCuota(deudor)

        assertEquals(
            vencimiento.plusMonths(1),
            LocalDate.parse(cuotasDe(deudor).last().second)
        )
        // El período nuevo ya empezó: se puede cobrar
        assertNotNull(base.obtenerCuotaPendiente(deudor))
        assertEquals("Pendiente de pago", base.obtenerSocioPorDni(deudor)!!["estado"])
    }

    @Test
    fun unPagoRechazadoNoDejaCambios() {
        altaSocio()
        val idCuota = base.obtenerCuotaPendiente(dni)!!["idCuota"]!!.toInt()

        // La tabla solo admite 1, 3 o 6 cuotas con tarjeta
        assertEquals(-1L, base.registrarPago(idCuota, null, "Tarjeta de crédito", 5))
        assertEquals(0, cuotasDe(dni).single().third)
    }

    // VISITAS

    @Test
    fun cobraLaVisitaUnaSolaVez() {
        assertNotEquals(
            -1L,
            base.registrarVisita(dni, "Persona", "Prueba", "", true, 1, LocalDate.now().toString())
        )
        val visita = base.obtenerVisitaPendiente(dni)!!
        val idVisita = visita["idVisita"]!!.toInt()

        assertEquals("9000.0", visita["monto"])
        assertNotEquals(-1L, base.registrarPago(null, idVisita, "Tarjeta de crédito", 3))
        assertEquals(-1L, base.registrarPago(null, idVisita, "Tarjeta de crédito", 3))
        assertNull(base.obtenerVisitaPendiente(dni))
    }

    // VENCIMIENTOS

    @Test
    fun separaDeudoresVencimientosDeHoyYSociosAlDia() {
        assertEquals(4, base.obtenerVencimientos("Deudor").size)
        assertEquals(3, base.obtenerVencimientos("Vence Hoy").size)
        assertEquals(3, base.obtenerVencimientos("Al Día").size)
        assertEquals(10, base.obtenerVencimientos("Todos").size)
    }

    // ACTUALIZACIÓN DESDE LA VERSIÓN ANTERIOR

    @Test
    fun actualizaUnaBaseDeLaVersion2SinPerderDatos() {
        altaSocio()
        pagarCuota(dni)

        // Dejar la base como la guardaba la versión 2
        base.writableDatabase.apply {
            execSQL("UPDATE usuarios SET contrasena = '1234'")
            execSQL("DELETE FROM cuota WHERE pagada = 0 AND fechaInicio > date('now', 'localtime')")
            version = 2
        }
        assertEquals(1, cuotasDe(dni).size)
        base.close()

        base = AdminSQLiteOpenHelper(contexto)
        assertTrue(base.validarUsuario("admin", "1234"))
        assertTrue(contrasenaGuardada(base.readableDatabase).startsWith("pbkdf2-sha256"))
        assertEquals(2, cuotasDe(dni).size)
        assertEquals(1, cuotasDe("30123456").size)
    }

    private fun contrasenaGuardada(db: SQLiteDatabase): String =
        db.rawQuery("SELECT contrasena FROM usuarios WHERE usuario = 'admin'", null).use {
            it.moveToFirst()
            it.getString(0)
        }
}
