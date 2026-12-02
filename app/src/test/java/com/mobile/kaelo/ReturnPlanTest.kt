package com.mobile.kaelo

import com.mobile.kaelo.domain.ReturnPlan
import org.junit.Assert.assertEquals
import org.junit.Test

class ReturnPlanTest {
    @Test fun semMetaSugereCincoMinutos() = assertEquals(5, ReturnPlan.suggestedMinutes(null))
    @Test fun metaZeroSugereCincoMinutos() = assertEquals(5, ReturnPlan.suggestedMinutes(0))
    @Test fun metaPequenaEMantida() = assertEquals(3, ReturnPlan.suggestedMinutes(3))
    @Test fun metaDeVinteViraDez() = assertEquals(10, ReturnPlan.suggestedMinutes(20))
    @Test fun metaDeDezViraCinco() = assertEquals(5, ReturnPlan.suggestedMinutes(10))
    @Test fun metaDeTrintaECincoViraQuinze() = assertEquals(15, ReturnPlan.suggestedMinutes(35))
}
