package dev.kevin.kevcloche.presentation.feedback

import dev.kevin.kevcloche.domain.model.GameSettings
import dev.kevin.kevcloche.game.CaseFeedback
import dev.kevin.kit.ui.Haptics
import dev.kevin.kit.ui.SoundPlayer

/** Noms des sons de la banque (synthétisés par `outils/sons.py`). */
object Sounds {
    const val MUSIC = "musique"
    const val APPEAR = "apparition"
    const val FOUND = "trouve"
    const val MISS = "rate"
    const val STAMP = "tampon"
    const val WRONG = "faux"
    const val RETRY = "reprise"
    const val HINT = "indice"
    const val UI = "interface"
    const val VICTORY = "victoire"
    const val DEFEAT = "echec"
    const val CHEST = "coffre"

    fun star(i: Int) = "etoile_$i"

    val ALL: List<String> =
        listOf(MUSIC, APPEAR, FOUND, MISS, STAMP, WRONG, RETRY, HINT, UI, VICTORY, DEFEAT, CHEST) + (0..2).map(::star)
}

/** Sons et vibrations du jeu, selon les réglages du joueur. */
class GameFeedback(
    private val sounds: SoundPlayer,
    private val haptics: Haptics,
    private val settings: () -> GameSettings,
) : CaseFeedback {
    private val sfx: Float get() = settings().sfx.toFloat()
    private val hapticsOn: Boolean get() = settings().haptics

    /** La photo se pose : un froissement de papier, sans vibration. */
    override fun appear() = sounds.play(Sounds.APPEAR, sfx)

    override fun found() {
        sounds.play(Sounds.FOUND, sfx)
        if (hapticsOn) haptics.click()
    }

    override fun miss() {
        sounds.play(Sounds.MISS, sfx)
        if (hapticsOn) haptics.tick()
    }

    override fun stamp() {
        sounds.play(Sounds.STAMP, sfx)
        if (hapticsOn) haptics.thud(STAMP_THUD)
    }

    override fun wrong() {
        sounds.play(Sounds.WRONG, sfx)
        if (hapticsOn) haptics.thud(WRONG_THUD)
    }

    /** Accuser sans preuve : même petit son qu'un toucher à côté. */
    override fun needDetail() = miss()

    override fun retry() {
        sounds.play(Sounds.RETRY, sfx)
        if (hapticsOn) haptics.tick()
    }

    override fun hint() {
        sounds.play(Sounds.HINT, sfx)
        if (hapticsOn) haptics.tick()
    }

    override fun win() {
        sounds.play(Sounds.VICTORY, sfx)
        if (hapticsOn) haptics.success()
    }

    override fun lose() {
        sounds.play(Sounds.DEFEAT, sfx)
        if (hapticsOn) haptics.failure()
    }

    fun ui() {
        sounds.play(Sounds.UI, sfx)
        if (hapticsOn) haptics.tick()
    }

    fun star(i: Int) {
        sounds.play(Sounds.star(i.coerceIn(0, 2)), sfx)
        if (hapticsOn) haptics.click()
    }

    fun chest() {
        sounds.play(Sounds.CHEST, sfx)
        if (hapticsOn) haptics.success()
    }

    /** Musique d'ambiance (coupée si le volume est nul). */
    fun music() {
        val v = settings().music.toFloat()
        if (v <= 0f) sounds.stopLoop() else sounds.loop(Sounds.MUSIC, v)
    }

    fun suspend(background: Boolean) = sounds.suspendAll(background)

    private companion object {
        const val STAMP_THUD = 0.6f
        const val WRONG_THUD = 0.8f
    }
}
