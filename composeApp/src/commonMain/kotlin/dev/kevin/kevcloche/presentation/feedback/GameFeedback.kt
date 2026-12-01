package dev.kevin.kevcloche.presentation.feedback

import dev.kevin.kevcloche.domain.model.GameSettings
import dev.kevin.kevcloche.game.HuntFeedback
import dev.kevin.kit.ui.Haptics
import dev.kevin.kit.ui.SoundPlayer

/** Noms des sons de la banque (synthétisés par `outils/sons.py`). */
object Sounds {
    const val MUSIC = "musique"
    const val APPEAR = "apparition"
    const val FOUND = "trouve"
    const val BELL = "cloche"
    const val MISS = "rate"
    const val KNOWN = "deja"
    const val RETRY = "reprise"
    const val HINT = "indice"
    const val UI = "interface"
    const val VICTORY = "victoire"
    const val DEFEAT = "echec"
    const val CHEST = "coffre"

    fun star(i: Int) = "etoile_$i"

    val ALL: List<String> =
        listOf(MUSIC, APPEAR, FOUND, BELL, MISS, KNOWN, RETRY, HINT, UI, VICTORY, DEFEAT, CHEST) + (0..2).map(::star)
}

/** Sons et vibrations du jeu, selon les réglages du joueur. */
class GameFeedback(
    private val sounds: SoundPlayer,
    private val haptics: Haptics,
    private val settings: () -> GameSettings,
) : HuntFeedback {
    private val sfx: Float get() = settings().sfx.toFloat()
    private val hapticsOn: Boolean get() = settings().haptics

    /** Le village s'installe : un petit carillon d'arrivée, sans vibration. */
    override fun appear() = sounds.play(Sounds.APPEAR, sfx)

    /** Une anomalie trouvée : le « ding » du cercle d'or. */
    override fun found() {
        sounds.play(Sounds.FOUND, sfx)
        if (hapticsOn) haptics.click()
    }

    /** La cloche se pose dans le compteur et sonne. */
    override fun bell() {
        sounds.play(Sounds.BELL, sfx)
        if (hapticsOn) haptics.thud(BELL_THUD)
    }

    /** Fausse alerte : un « bonk » sourd, court, jamais punitif. */
    override fun miss() {
        sounds.play(Sounds.MISS, sfx)
        if (hapticsOn) haptics.thud(MISS_THUD)
    }

    /** Déjà trouvé ou déjà vu : un petit clic neutre. */
    override fun known() {
        sounds.play(Sounds.KNOWN, sfx)
        if (hapticsOn) haptics.tick()
    }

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
        const val BELL_THUD = 0.5f
        const val MISS_THUD = 0.7f
    }
}
