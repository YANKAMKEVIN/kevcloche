package dev.kevin.kevcloche.ui.scene

import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quarter
import dev.kevin.kevcloche.domain.model.Village

/** L'ombre de l'élément [i] (s'il en porte une), du côté que lui donne le soleil… ou pas. */
internal fun Pen.drawPropShadow(
    village: Village,
    i: Int,
) {
    val p = village.props[i]
    if (!p.kind.casts) return
    drawShadow(p.box.x, p.box.bottom, footprint(p.box), village.shadowOf(i), village.quarter == Quarter.SOIR)
}

/** Dessine l'élément [i] de la scène à sa place, avec son anomalie ou sa curiosité éventuelle. */
internal fun Pen.drawProp(
    village: Village,
    i: Int,
) {
    val p = village.props[i]
    when (p.kind) {
        PropKind.NUAGE -> cloud(p)
        PropKind.OISEAUX -> birds(p)
        PropKind.MAISON -> house(p)
        PropKind.ARBRE -> mangoTree(p)
        PropKind.PALMIER -> palm(p)
        PropKind.HORLOGE -> clock(p)
        PropKind.LAMPADAIRE -> streetLamp(p)
        PropKind.DRAPEAU -> flag(p)
        PropKind.VILLAGEOIS -> villager(p)
        PropKind.CHEVRE -> goat(p)
        PropKind.POULE -> hen(p)
        PropKind.MOTO -> moto(p)
        PropKind.JARRE -> jar(p)
        PropKind.ETAL -> stall(p)
        PropKind.BALLON -> ball(p)
        PropKind.PIROGUE -> canoe(p)
    }
}
