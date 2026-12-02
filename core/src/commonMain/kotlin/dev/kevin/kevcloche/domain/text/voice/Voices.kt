package dev.kevin.kevcloche.domain.text.voice

import dev.kevin.kit.i18n.AppLanguage

/** La voix de Jaco dans chaque langue du jeu. */
object Voices {
    fun of(language: AppLanguage): Voice =
        when (language) {
            AppLanguage.FRENCH -> FRENCH
            AppLanguage.ENGLISH -> ENGLISH
            AppLanguage.MANDARIN -> MANDARIN
            AppLanguage.HINDI -> HINDI
            AppLanguage.SPANISH -> SPANISH
            AppLanguage.ARABIC -> ARABIC
            AppLanguage.BENGALI -> BENGALI
            AppLanguage.PORTUGUESE -> PORTUGUESE
            AppLanguage.RUSSIAN -> RUSSIAN
            AppLanguage.URDU -> URDU
            AppLanguage.INDONESIAN -> INDONESIAN
        }
}
