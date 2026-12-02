package dev.kevin.kevcloche.ui.components

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import dev.kevin.kevcloche.ui.theme.ClocheColors

/** Icônes du jeu, en traits arrondis (dessinées en code : aucune dépendance d'icônes). */
object ClocheIcons {
    val Back: ImageVector by lazy { stroke("retour", "M15 18l-6-6 6-6", mirrored = true) }
    val Pause: ImageVector by lazy { stroke("pause", "M9 6v12", "M15 6v12") }
    val Hint: ImageVector by lazy {
        stroke("indice", "M9 18h6", "M10 21h4", "M12 3a6 6 0 00-4 10.5c.7.7 1 1.5 1 2.5h6c0-1 .3-1.800 1-2.5A6 6 0 0012 3z")
    }
    val Restart: ImageVector by lazy { stroke("recommencer", "M20 11a8 8 0 10-2.300 6.300", "M20 4v7h-7") }
    val Settings: ImageVector by lazy {
        stroke(
            "reglages",
            "M12 15a3 3 0 100-6 3 3 0 000 6z",
            "M19.400 13a7.600 7.600 0 000-2l2-1.500-2-3.500-2.400 1a7.600 7.600 0" +
                " 00-1.700-1L15 3.500h-4l-.300 2.500a7.600 7.600 0 00-1.700 1" +
                "l-2.400-1-2 3.500 2 1.500a7.600 7.600 0 000 2l-2 1.500 2 3.500 2.400-1a7.600" +
                " 7.600 0 001.700 1l.300 2.500h4l.300-2.500a7.600 7.600 0 001.700-1" +
                "l2.400 1 2-3.500z",
        )
    }
    val Album: ImageVector by lazy { stroke("carnet", "M6 3h11a2 2 0 012 2v16H8a2 2 0 01-2-2z", "M6 17h13", "M10 7h5", "M10 11h5") }
    val Lock: ImageVector by lazy {
        stroke("cadenas", "M7 11h10a2 2 0 012 2v6a2 2 0 01-2 2H7a2 2 0 01-2-2v-6a2 2 0 012-2z", "M8 11V7a4 4 0 018 0v4")
    }
    val Check: ImageVector by lazy { stroke("fait", "M5 12.500l4.500 4.500L19 7.500") }

    /** La cloche du compteur : creuse tant que l'anomalie reste à trouver. */
    val Bell: ImageVector by lazy {
        stroke(
            "cloche",
            "M12 3.5a6 6 0 00-6 6v5.500L4 18h16l-2-3V9.500a6 6 0 00-6-6z",
            "M10 20.500a2 2 0 004 0",
        )
    }

    /** La cloche pleine : l'anomalie est trouvée. */
    val BellFull: ImageVector by lazy {
        fill("cloche-pleine", "M12 3.500a6 6 0 00-6 6v5.500L4 18h16l-2-3V9.500a6 6 0 00-6-6zM10 19.500h4a2 2 0 01-4 0z")
    }

    /** Une fausse alerte : une croix dans un rond. */
    val Alert: ImageVector by lazy { stroke("alerte", "M12 3a9 9 0 100 18 9 9 0 000-18z", "M9 9l6 6", "M15 9l-6 6") }

    /** Une fausse alerte encore permise : un rond vide. */
    val Slot: ImageVector by lazy { stroke("alerte-libre", "M12 3a9 9 0 100 18 9 9 0 000-18z") }

    val Star: ImageVector by lazy {
        fill("etoile", "M12 2.500l2.900 6.100 6.600.800-4.900 4.600 1.300 6.600L12 17.300l-5.900 3.300 1.300-6.600-4.900-4.600 6.600-.800z")
    }

    /** Main qui montre où toucher (tracé « touch app » des icônes Material, licence Apache 2.0). */
    val Hand: ImageVector by lazy {
        fill(
            "main",
            "M18.840 15.870l-4.540-2.260c-.170-.070-.350-.110-.540-.110H13v-6C13 6.670" +
                " 12.330 6 11.500 6S10 6.670 10 7.500v10.740l-3.430-.720" +
                "c-.080-.010-.150-.030-.240-.030-.310 0-.590.130-.790.330l-.790.800 4.940" +
                " 4.940c.270.270.650.440 1.060.440h6.790c.750 0 1.330-.550" +
                " 1.440-1.280l.750-5.270c.010-.070.020-.140.020-.200 0-.620-.380-1.160-.910-1.380z",
        )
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
