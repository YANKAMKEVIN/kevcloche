package dev.kevin.kevcloche.domain.text

import dev.kevin.kevcloche.domain.model.Family
import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.text.voice.Voices
import dev.kevin.kit.i18n.AppLanguage

/**
 * Le cabinet des bizarreries : chaque anomalie déjà trouvée y entre sous un petit nom, rangée par
 * famille. Le joueur voit ce qu'il a déjà débusqué et devine combien il en reste.
 */
object Cabinet {
    /** Le petit nom d'une anomalie, pour son étiquette dans le cabinet, dans la langue [language]. */
    fun title(
        oddity: Oddity,
        language: AppLanguage = AppLanguage.DEFAULT,
    ): String = Voices.of(language).title(oddity)

    /** Une étagère par famille : les anomalies vues (dans l'ordre du catalogue) et le total. */
    fun shelves(seen: Set<Oddity>): List<Shelf> =
        Family.entries.map { family ->
            val all = Oddity.entries.filter { it.family == family }
            Shelf(family, all.filter { it in seen }, all.size)
        }

    data class Shelf(
        val family: Family,
        val seen: List<Oddity>,
        val total: Int,
    )
}
