package dev.kevin.kevcloche.ui.components

import dev.kevin.kevcloche.ui.theme.Dimens
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Le mouvement de la page : les plaques partent mal repérées et se recalent sans à-coup sur le léger
 * décalage de la bichromie, puis la cloche tinte une fois, s'amortit et finit exactement immobile.
 */
class PressTest {
    private fun peak(
        from: Int,
        to: Int,
    ): Float = (from until to step STEP).maxOf { abs(Press.bellDegrees(it.toFloat())) }

    @Test
    fun `les plaques partent decalees puis se recalent sur le repos de la bichromie`() {
        assertEquals(1f, Press.misregistration(0f))
        assertEquals(0f, Press.misregistration(Press.REGISTER_MS.toFloat()))
        assertEquals(Dimens.plateStart, Press.plateShift(0f))
        assertEquals(Dimens.plateRest, Press.plateShift(Press.TOTAL_MS.toFloat()))
        assertEquals(Dimens.plateRest, Press.plateShift(Press.TOTAL_MS * 3f))
        // Le recalage ne revient jamais en arrière.
        (0 until Press.REGISTER_MS step FRAME).forEach { t ->
            assertTrue(Press.misregistration(t + FRAME.toFloat()) <= Press.misregistration(t.toFloat()), "recul à $t ms")
        }
    }

    @Test
    fun `la cloche attend le recalage puis reste immobile apres son tintement`() {
        assertEquals(0f, Press.bellDegrees(0f))
        assertEquals(0f, Press.bellDegrees(Press.REGISTER_MS.toFloat()))
        assertEquals(0f, Press.bellDegrees(Press.TOTAL_MS.toFloat()))
        assertEquals(0f, Press.bellDegrees(Press.TOTAL_MS * 2f))
    }

    @Test
    fun `le tintement se voit - reste borne - s'amortit et s'eteint sans a-coup`() {
        val start = Press.REGISTER_MS
        val end = Press.TOTAL_MS
        val half = start + Press.TOLL_MS / 2
        val most = peak(start, end)
        assertTrue(most > MIN_VISIBLE, "le tintement doit se voir : $most degrés")
        assertTrue(most <= Press.TOLL_DEGREES, "trop ample : $most degrés")
        assertTrue(peak(half, end) < peak(start, half) / 2, "la cloche ne s'amortit pas")
        (0 until end step FRAME).forEach { t ->
            val jump = abs(Press.bellDegrees(t + FRAME.toFloat()) - Press.bellDegrees(t.toFloat()))
            assertTrue(jump < MAX_JUMP, "saut de $jump degrés à $t ms")
        }
    }

    private companion object {
        const val STEP = 10
        const val FRAME = 16
        const val MIN_VISIBLE = 4f
        const val MAX_JUMP = 3f
    }
}
