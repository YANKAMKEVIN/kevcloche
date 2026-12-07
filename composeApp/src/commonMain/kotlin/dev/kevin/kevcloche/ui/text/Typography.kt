package dev.kevin.kevcloche.ui.text

/**
 * Typographie des gros titres : l'espace avant « ! », « ? », « : », « ; » et « » » devient insécable,
 * pour que la ponctuation ne tombe jamais seule à la ligne (« Trop de fausses alertes ! »).
 */
fun String.keepPunctuation(): String = replace(LOOSE_SPACE) { " " + it.value.trimStart() }

private val LOOSE_SPACE = Regex(" +[!?:;»]")
