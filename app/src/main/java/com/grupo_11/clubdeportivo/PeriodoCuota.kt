package com.grupo_11.clubdeportivo

import java.time.LocalDate

/** Período que cubre una cuota mensual */
data class PeriodoCuota(val inicio: LocalDate, val vencimiento: LocalDate) {

    companion object {

        /**
         * Calcula el período siguiente a partir del vencimiento anterior,
         * no del día del pago: pagar tarde no regala días.
         */
        fun siguiente(vencimientoAnterior: LocalDate) = PeriodoCuota(
            inicio = vencimientoAnterior.plusDays(1),
            vencimiento = vencimientoAnterior.plusMonths(1)
        )
    }
}
