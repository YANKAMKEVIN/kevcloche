package dev.kevin.kevcloche.domain

import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quirk
import dev.kevin.kevcloche.domain.text.Explain
import dev.kevin.kevcloche.domain.text.voice.Voice
import dev.kevin.kevcloche.domain.text.voice.Voices
import dev.kevin.kit.i18n.AppLanguage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/** Chaque langue dit tout ce que dit Jaco : mêmes identifiants qu'en français, rien de vide, rien de recopié. */
class VoicesTest {
    private val french = Voices.of(AppLanguage.FRENCH)
    private val foreign = AppLanguage.entries.filter { it != AppLanguage.FRENCH }

    private fun Voice.texts(): List<String> =
        oddities.values.flatMap { listOf(it.title, it.clue) + it.found } + normal.values.flatten() + quirks.values

    @Test
    fun `chaque langue couvre chaque anomalie - element et curiosite`() {
        AppLanguage.entries.forEach { language ->
            val voice = Voices.of(language)
            assertEquals(Oddity.entries.toSet(), voice.oddities.keys, "$language : anomalies")
            assertEquals(PropKind.entries.toSet(), voice.normal.keys, "$language : éléments")
            assertEquals(Quirk.entries.toSet(), voice.quirks.keys, "$language : curiosités")
            voice.oddities.forEach { (o, t) -> assertEquals(Explain.VARIANTS, t.found.size, "$language/$o : deux blagues") }
            voice.normal.forEach { (k, t) -> assertEquals(Explain.VARIANTS, t.size, "$language/$k : deux phrases") }
        }
    }

    @Test
    fun `aucun texte vide ni parametre - les deux tournures et les etiquettes different`() {
        AppLanguage.entries.forEach { language ->
            val voice = Voices.of(language)
            voice.texts().forEach { text ->
                assertTrue(text.isNotBlank() && text == text.trim(), "$language : texte vide ou mal coupé « $text »")
                assertTrue('%' !in text && '$' !in text, "$language : paramètre inattendu dans « $text »")
            }
            voice.oddities.forEach { (o, t) -> assertTrue(t.found[0] != t.found[1], "$language/$o : blagues identiques") }
            voice.normal.forEach { (k, t) -> assertTrue(t[0] != t[1], "$language/$k : phrases identiques") }
            assertEquals(
                Oddity.entries.size,
                voice.oddities.values
                    .map { it.title }
                    .toSet()
                    .size,
                "$language : étiquettes en double",
            )
        }
    }

    @Test
    fun `chaque langue est vraiment traduite - et sans ponctuation francaise`() {
        val frenchTexts = french.texts().toSet()
        foreign.forEach { language ->
            val texts = Voices.of(language).texts()
            texts.forEach { text ->
                if (text in frenchTexts) fail("$language : texte resté en français « $text »")
                if (Regex(" [:;!?]").containsMatchIn(text)) fail("$language : espace avant la ponctuation dans « $text »")
                if (!language.usesLatinScript && text.none { it.code > LATIN_END }) fail("$language : écriture latine dans « $text »")
            }
        }
    }

    @Test
    fun `les deux tournures d'une blague se lisent dans toutes les langues`() {
        AppLanguage.entries.forEach { language ->
            val voice = Voices.of(language)
            assertEquals(voice.oddities.getValue(Oddity.NUAGE_CARRE).found[1], voice.found(Oddity.NUAGE_CARRE, 1))
            assertEquals(voice.oddities.getValue(Oddity.NUAGE_CARRE).clue, voice.clue(Oddity.NUAGE_CARRE))
            assertEquals(voice.normal.getValue(PropKind.POULE)[0], voice.normal(PropKind.POULE, 0))
            assertEquals(voice.quirks.getValue(Quirk.POULE_SUR_LA_JARRE), voice.quirk(Quirk.POULE_SUR_LA_JARRE))
        }
    }

    private companion object {
        const val LATIN_END = 0x24F
    }
}
