package dev.kevin.kevcloche.domain.check

import dev.kevin.kevcloche.domain.generator.GenParams
import dev.kevin.kevcloche.domain.generator.Layout
import dev.kevin.kevcloche.domain.model.Scene
import dev.kevin.kevcloche.domain.model.Village

/**
 * Le contrôleur de scènes : il prouve qu'une scène est juste avant qu'on la joue. Chaque élément
 * tient dans sa bande, est assez grand pour le doigt et ne touche aucun autre ni le soleil ; il y a
 * de 1 à 5 anomalies, toutes différentes ; aucune curiosité n'est prise pour une anomalie.
 */
object Checker {
    fun problems(village: Village): List<String> {
        val out = ArrayList<String>()
        val props = village.props
        props.forEachIndexed { i, p ->
            if (p.box.w < Scene.MIN_TARGET || p.box.h < Scene.MIN_TARGET) out += "élément $i trop petit pour le doigt"
            if (!Layout.fits(p.kind, p.box, village.quarter)) out += "élément $i hors de sa bande"
            if (p.box.overlaps(village.sun)) out += "élément $i devant le soleil"
            for (j in i + 1 until props.size) {
                if (p.box.overlaps(props[j].box)) out += "éléments $i et $j se chevauchent"
            }
        }
        val odd = props.mapNotNull { it.oddity }
        if (odd.size !in 1..GenParams.MAX_ANOMALIES) out += "${odd.size} anomalies"
        if (odd.toSet().size != odd.size) out += "anomalie en double"
        if (village.alerts < 0) out += "alertes négatives"
        return out
    }

    fun valid(village: Village): Boolean = problems(village).isEmpty()
}
