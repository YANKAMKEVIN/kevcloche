package dev.kevin.kevcloche.ui.text

import kotlin.test.Test
import kotlin.test.assertEquals

class TypographyTest {
    @Test
    fun `la ponctuation haute reste collee a son mot par une espace insecable`() {
        assertEquals("Trop de fausses alertes !", "Trop de fausses alertes !".keepPunctuation())
        assertEquals("Bien vu ? !", "Bien vu ? !".keepPunctuation())
        assertEquals("Tout trouvé!", "Tout trouvé!".keepPunctuation())
        assertEquals("Spot the difference", "Spot the difference".keepPunctuation())
    }
}
