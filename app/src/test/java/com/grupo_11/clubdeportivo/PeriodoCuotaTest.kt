package com.grupo_11.clubdeportivo

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class PeriodoCuotaTest {

    private fun siguiente(fecha: String) = PeriodoCuota.siguiente(LocalDate.parse(fecha))

    @Test
    fun empiezaAlDiaSiguienteDelVencimientoAnterior() {
        assertEquals(LocalDate.parse("2026-12-11"), siguiente("2026-12-10").inicio)
    }

    @Test
    fun venceUnMesDespues() {
        assertEquals(LocalDate.parse("2027-01-10"), siguiente("2026-12-10").vencimiento)
    }

    @Test
    fun ajustaElFinDeMes() {
        assertEquals(LocalDate.parse("2027-02-28"), siguiente("2027-01-31").vencimiento)
        assertEquals(LocalDate.parse("2028-02-29"), siguiente("2028-01-31").vencimiento)
    }
}
