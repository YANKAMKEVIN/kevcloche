package dev.kevin.kevcloche.domain.text.voice

import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quirk

/** Les textes d'une anomalie dans une langue : son étiquette du cabinet, l'indice serré et ses deux blagues. */
class OddityText(
    val title: String,
    val clue: String,
    val found: List<String>,
)

/**
 * La voix de Jaco dans une langue : des blagues écrites pour cette langue (adaptées, pas traduites mot
 * à mot), de quoi rassurer sur chaque élément normal et la vérité sur chaque curiosité. Les phrases qui
 * portent des nombres (alertes, verdict) vivent dans les ressources de l'appli, avec leurs pluriels.
 */
class Voice(
    val oddities: Map<Oddity, OddityText>,
    /** Deux tournures par sorte d'élément normal. */
    val normal: Map<PropKind, List<String>>,
    val quirks: Map<Quirk, String>,
) {
    fun found(
        oddity: Oddity,
        variant: Int,
    ): String = oddities.getValue(oddity).found[variant]

    fun clue(oddity: Oddity): String = oddities.getValue(oddity).clue

    fun title(oddity: Oddity): String = oddities.getValue(oddity).title

    fun normal(
        kind: PropKind,
        variant: Int,
    ): String = normal.getValue(kind)[variant]

    fun quirk(quirk: Quirk): String = quirks.getValue(quirk)
}

/** Raccourci d'écriture des tables : `odd(étiquette, indice, blague 1, blague 2)`. */
internal fun odd(
    title: String,
    clue: String,
    vararg found: String,
): OddityText = OddityText(title, clue, found.toList())
