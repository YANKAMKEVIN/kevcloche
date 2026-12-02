package dev.kevin.kevcloche.ui.text

import androidx.compose.runtime.Composable
import dev.kevin.kevcloche.domain.text.Line
import dev.kevin.kevcloche.domain.text.VerdictKind
import dev.kevin.kevcloche.domain.text.voice.Voices
import dev.kevin.kevcloche.resources.Res
import dev.kevin.kevcloche.resources.jaco_alerts_left
import dev.kevin.kevcloche.resources.jaco_known
import dev.kevin.kevcloche.resources.jaco_last_alert
import dev.kevin.kevcloche.resources.jaco_lost
import dev.kevin.kevcloche.resources.jaco_then
import dev.kevin.kevcloche.resources.verdict_flawless
import dev.kevin.kevcloche.resources.verdict_hints
import dev.kevin.kevcloche.resources.verdict_misses
import dev.kevin.kit.ui.i18n.LocalAppLanguage
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Ce que dit Jaco, dans la langue du joueur : les blagues viennent de sa voix dans cette langue (core),
 * les phrases à nombres des ressources, avec les pluriels de chaque grammaire. Relu à chaque composition :
 * changer de langue traduit aussitôt la réplique affichée.
 */
@Composable
fun Line.spoken(): String {
    val voice = Voices.of(LocalAppLanguage.current)
    return when (this) {
        is Line.Found -> voice.found(oddity, variant)
        is Line.Normal -> voice.normal(kind, variant)
        is Line.Curious -> voice.quirk(quirk)
        is Line.Clue -> voice.clue(oddity)
        is Line.Zone -> stringResource(family.zone)
        is Line.Known -> stringResource(Res.string.jaco_known, found.spoken())
        is Line.Missed -> stringResource(Res.string.jaco_then, why.spoken(), alertsLeft(left))
        is Line.Lost -> pluralStringResource(Res.plurals.jaco_lost, alerts, alerts)
        is Line.Verdict -> sentence()
    }
}

/** Les fausses alertes qu'il reste ; la dernière a sa propre mise en garde. */
@Composable
private fun alertsLeft(left: Int): String =
    if (left == 1) {
        stringResource(Res.string.jaco_last_alert)
    } else {
        pluralStringResource(Res.plurals.jaco_alerts_left, left, left)
    }

/** Le verdict : le pluriel suit le nombre qui compte (fausses alertes ou coups de loupe). */
@Composable
private fun Line.Verdict.sentence(): String =
    when (kind) {
        VerdictKind.FLAWLESS -> stringResource(Res.string.verdict_flawless, total, total)
        VerdictKind.MISSES -> pluralStringResource(Res.plurals.verdict_misses, misses, total, total, misses)
        VerdictKind.HINTS -> pluralStringResource(Res.plurals.verdict_hints, hints, total, total, hints)
    }
