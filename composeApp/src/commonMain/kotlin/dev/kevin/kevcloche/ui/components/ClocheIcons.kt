package dev.kevin.kevcloche.ui.components

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import dev.kevin.kevcloche.ui.theme.ClocheColors

/**
 * Icônes du jeu, en traits arrondis (dessinées en code : aucune dépendance d'icônes). Les arcs sont écrits
 * avec leurs drapeaux séparés (`a6 6 0 0 1 …`) : le lecteur de tracés de Compose ne comprend pas les
 * drapeaux collés (`a6 6 0 01…`) et tronquait les icônes.
 */
object ClocheIcons {
    val Back: ImageVector by lazy { stroke("retour", "M15 18l-6-6 6-6", mirrored = true) }
    val Pause: ImageVector by lazy { stroke("pause", "M9 6v12", "M15 6v12") }

    /** La loupe de la rubrique jeux : l'indice. */
    val Hint: ImageVector by lazy { stroke("loupe", "M10 4a6 6 0 1 0 0 12a6 6 0 1 0 0 -12z", "M14.5 14.5L20.5 20.5") }

    /** La gomme : on efface ses marques et on rejoue la scène. */
    val Restart: ImageVector by lazy { stroke("gomme", "M3 15l9-9 6 6-9 9z", "M7.5 10.5l6 6", "M14 21h7") }
    val Settings: ImageVector by lazy {
        stroke(
            "reglages",
            "M12 15a3 3 0 1 0 0 -6a3 3 0 1 0 0 6z",
            "M19.4 13a7.6 7.6 0 0 0 0 -2l2 -1.5 -2 -3.5 -2.4 1a7.6 7.6 0 0 0 -1.7 -1L15 3.5h-4l-.3 2.5" +
                "a7.6 7.6 0 0 0 -1.7 1l-2.4 -1 -2 3.5 2 1.5a7.6 7.6 0 0 0 0 2l-2 1.5 2 3.5 2.4 -1" +
                "a7.6 7.6 0 0 0 1.7 1l.3 2.5h4l.3 -2.5a7.6 7.6 0 0 0 1.7 -1l2.4 1 2 -3.5z",
        )
    }
    val Album: ImageVector by lazy {
        stroke("carnet", "M6 3h11a2 2 0 0 1 2 2v16H8a2 2 0 0 1 -2 -2z", "M6 17h13", "M10 7h5", "M10 11h5")
    }
    val Lock: ImageVector by lazy {
        stroke(
            "cadenas",
            "M7 11h10a2 2 0 0 1 2 2v6a2 2 0 0 1 -2 2H7a2 2 0 0 1 -2 -2v-6a2 2 0 0 1 2 -2z",
            "M8 11V7a4 4 0 0 1 8 0v4",
        )
    }
    val Check: ImageVector by lazy { stroke("fait", "M5 12.5l4.5 4.5L19 7.5") }

    /** La cloche du compteur : creuse tant que l'anomalie reste à trouver. */
    val Bell: ImageVector by lazy {
        stroke(
            "cloche",
            "M12 3.5a6 6 0 0 0 -6 6v5.5L4 18h16l-2 -3V9.5a6 6 0 0 0 -6 -6z",
            "M10 20.5a2 2 0 0 0 4 0",
        )
    }

    /** La cloche pleine : l'anomalie est trouvée. */
    val BellFull: ImageVector by lazy {
        fill("cloche-pleine", "M12 3.5a6 6 0 0 0 -6 6v5.5L4 18h16l-2 -3V9.5a6 6 0 0 0 -6 -6zM10 19.5h4a2 2 0 0 1 -4 0z")
    }

    /** Une fausse alerte : une croix dans un rond. */
    val Alert: ImageVector by lazy { stroke("alerte", "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0 -18z", "M9 9l6 6", "M15 9l-6 6") }

    /** Une fausse alerte encore permise : un rond vide. */
    val Slot: ImageVector by lazy { stroke("alerte-libre", "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0 -18z") }

    val Star: ImageVector by lazy {
        fill("etoile", "M12 2.5l2.9 6.1 6.6.8-4.9 4.6 1.3 6.6L12 17.3l-5.9 3.3 1.3-6.6-4.9-4.6 6.6-.8z")
    }

    private fun stroke(
        name: String,
        vararg paths: String,
        mirrored: Boolean = false,
    ): ImageVector {
        val b = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f, autoMirror = mirrored)
        paths.forEach {
            b.addPath(
                pathData = addPathNodes(it),
                stroke = SolidColor(ClocheColors.Ink),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return b.build()
    }

    private fun fill(
        name: String,
        path: String,
    ): ImageVector =
        ImageVector
            .Builder(name, 24.dp, 24.dp, 24f, 24f)
            .addPath(pathData = addPathNodes(path), fill = SolidColor(ClocheColors.White))
            .build()
}
