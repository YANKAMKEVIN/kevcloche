package dev.kevin.kevcloche.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.lerp
import dev.kevin.kevcloche.ui.theme.Dimens
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Le mouvement de la page de journal, joué une seule fois à l'ouverture : les plaques rouge et bleue,
 * d'abord mal repérées, se recalent l'une sur l'autre (il reste le léger décalage d'une bichromie),
 * puis la cloche du jeu des erreurs tinte une fois et s'immobilise. Ensuite plus rien ne bouge et rien
 * n'est redessiné. Calendrier pur, testé ; [pressClock] le déroule.
 */
object Press {
    /** Durée du recalage des plaques. */
    const val REGISTER_MS = 700

    /** Durée du tintement, qui suit le recalage. */
    const val TOLL_MS = 1_500

    /** Fin du mouvement : au-delà, l'accueil est immobile. */
    const val TOTAL_MS = REGISTER_MS + TOLL_MS

    /** Premier écart de la cloche, en degrés. */
    const val TOLL_DEGREES = 16f

    private const val PERIOD_MS = 560f
    private const val DAMPING_MS = 420f
    private const val TAIL = 0.3f

    /** Part du décalage de départ qui reste à rattraper (1 au départ, 0 une fois les plaques recalées). */
    fun misregistration(elapsedMs: Float): Float {
        if (elapsedMs <= 0f) return 1f
        if (elapsedMs >= REGISTER_MS) return 0f
        val left = 1f - elapsedMs / REGISTER_MS
        return left * left * left
    }

    /** Décalage du bleu sur le rouge à l'instant [elapsedMs] : de [Dimens.plateStart] au repos [Dimens.plateRest]. */
    fun plateShift(elapsedMs: Float): Dp = lerp(Dimens.plateRest, Dimens.plateStart, misregistration(elapsedMs))

    /** Angle de la cloche [elapsedMs] après l'ouverture ; zéro avant et après le tintement. */
    fun bellDegrees(elapsedMs: Float): Float {
        val t = elapsedMs - REGISTER_MS
        if (t <= 0f || t >= TOLL_MS) return 0f
        val wave = sin(2 * PI * t / PERIOD_MS).toFloat()
        val fade = exp(-t / DAMPING_MS)
        // Le dernier tiers s'efface tout à fait, pour finir exactement à zéro.
        val tail = ((TOLL_MS - t) / (TOLL_MS * TAIL)).coerceAtMost(1f)
        return TOLL_DEGREES * wave * fade * tail
    }
}

/**
 * Le temps écoulé depuis l'ouverture, en millisecondes ; toujours à la fin quand [animated] est faux
 * (parcours automatisés, animations coupées) : la page est alors imprimée et immobile dès la première image.
 */
@Composable
fun pressClock(animated: Boolean): Animatable<Float, AnimationVector1D> {
    val clock = remember { Animatable(if (animated) 0f else Press.TOTAL_MS.toFloat()) }
    LaunchedEffect(animated) {
        if (animated) clock.animateTo(Press.TOTAL_MS.toFloat(), tween(Press.TOTAL_MS, easing = LinearEasing))
    }
    return clock
}
