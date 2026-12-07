package dev.kevin.kevcloche.ui.theme

import androidx.compose.ui.unit.dp

/** Espacements (jetons) : jamais de valeur en dur dans les écrans. */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
}

/** Tailles des éléments récurrents. */
object Dimens {
    /** Bouton principal : au moins 240 x 52 dp, sous le pouce. */
    val buttonHeight = 60.dp
    val buttonHeightSmall = 48.dp
    val buttonMinWidth = 240.dp
    val buttonLip = 5.dp
    val iconButton = 48.dp
    val toolButton = 58.dp
    val icon = 24.dp
    val border = 2.dp
    val contentMaxWidth = 520.dp
    val menuMaxWidth = 320.dp
    val cardRadius = 20.dp
    val dialogRadius = 28.dp
    val topBar = 56.dp
    val toolBar = 80.dp
    val star = 22.dp
    val starBig = 54.dp
    val mascot = 150.dp
    val mascotBig = 190.dp
    val stamp = 64.dp
    val progressBar = 14.dp
    val hand = 54.dp
    val toolWidth = 76.dp
    val mascotSmall = 96.dp
    val titleOutline = 6.dp
    val logoOutline = 8.dp
    val chip = 36.dp

    /** Cloches du compteur, sous la scène (les cloches volantes visent ces cases). */
    val bell = 30.dp
    val bellGap = 6.dp
    val alert = 16.dp
    val alertGap = 2.dp
    val avatar = 52.dp
    val messageStrip = 72.dp
    val starSmall = 16.dp

    /** La page de journal : filets fin et gras, cadre des encadrés. */
    val rule = 1.dp
    val ruleThick = 3.dp
    val frame = 2.dp

    /** Pointillés des coupons à découper. */
    val dash = 6.dp
    val dashGap = 4.dp
    val dashWidth = 1.5.dp
    val couponInset = 5.dp
    val couponBand = 5.dp
    val scissors = 18.dp

    /** Décalage du bleu sur le rouge (repérage de la bichromie) : au repos, puis au départ de l'impression. */
    val plateRest = 1.5.dp
    val plateStart = 7.dp

    /** Le jeu des erreurs de l'accueil : deux vignettes côte à côte. */
    val puzzle = 112.dp
    val puzzleLandscape = 84.dp
    val mascotHome = 72.dp

    /** Une page du prochain numéro (le compte vers le coffre). */
    val pageWidth = 11.dp
    val pageHeight = 15.dp
    val pageGap = 4.dp

    /** Le filet de couleur d'une brève (le bandeau de Jaco). */
    val briefBar = 5.dp
    val avatarSmall = 44.dp
}
