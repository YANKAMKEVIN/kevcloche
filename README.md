# Ça cloche (kevcloche)

Jeu d'observation dans un village d'Afrique de l'Ouest dessiné en code. Dans chaque scène, cinq choses
sont impossibles : un poisson dans le manguier, une moto aux roues carrées, de l'eau qui coule vers le
haut, une chèvre à cinq pattes, une ombre tournée vers le soleil… On les touche : chacune s'entoure
d'or, une cloche s'envole jusqu'au compteur et Jaco, le perroquet gris moqueur, explique en une phrase
drôle pourquoi ça cloche.

« Ça cloche » est un nom de travail : le nom public reste à choisir.

**Android** : [télécharger la dernière version](https://github.com/YANKAMKEVIN/kevcloche/releases/latest/download/kevcloche.apk)

## Le parti pris

- aucune publicité imposée, pas de vies, pas d'attente, pas de compte, pas de connexion ;
- la loupe d'indice et rejouer la scène sont sans limite (la loupe coûte seulement une étoile) ;
- chaque scène est vérifiée : 5 anomalies au plus, aucun chevauchement, aucune cible tactile sous
  44 dp, sur le plus petit écran visé (320 dp de large) ;
- la loupe guide en deux temps : d'abord la zone et la règle enfreinte (« ici, quelque chose flotte »),
  puis l'indice propre à l'anomalie ;
- bizarre n'est pas impossible : dès la scène 41, des curiosités possibles (une chèvre sur le toit, une
  pile de bassines sur la tête) servent de fausses pistes, et Jaco dit pourquoi elles sont normales ;
- une fausse alerte s'explique toujours ; au bout de trois, on reprend la scène en gardant ses cloches ;
- la couleur n'est jamais seule : trouvé = cercle d'or et cloche pleine, fausse alerte = croix et rond
  barré ; la palette est vérifiée pour les trois daltonismes.

Contenu : 60 scènes en 6 coins du village (le marché, la cour, le bord du fleuve, l'école, la fête, le
soir), les 4 premières apprennent les règles par l'action, une à la fois (la première se gagne d'un
geste), des scènes sans fin ensuite, un coffre et un tampon toutes les 10 victoires, des familles
d'anomalies annoncées à l'avance (pesanteur, comptes, ombres, curiosités), une scène du jour qui fait
grandir une série et affiche sa graine, et le cabinet des bizarreries qui garde l'étiquette de chaque
anomalie déjà trouvée.

Étoiles : trois sans loupe ni reprise et au plus une fausse alerte ; deux avec une loupe au plus et
sans reprise ; une sinon.

## L'identité : une page de journal en deux couleurs

L'interface est la page « jeux » du journal du village, imprimée en bichromie : on ne pose plus des
pilules sur un fond crème, on ouvre le journal.

- **Matière** : papier journal #F3EEE2, encre noire #1A1A1A, un rouge #D23B2E et un bleu #1F4E8C
  d'imprimerie, légèrement mal repérés (le bleu déborde de 1,5 dp sous le rouge et le noir). Filets
  fins et doubles filets, coupures de presse à angles vifs, encadrés. Le décalage est décoratif : les
  textes restent en noir, gris ou bleu sur le papier (AA), le rouge ne porte que des signes.
- **Lettrage** : Abril Fatface (OFL, `composeResources/files/licences/OFL-AbrilFatface.txt`) pour le
  bandeau « Ça cloche », les titres, les coupons et les chiffres ; Nunito pour le texte courant ; la
  police du système prend le relais hors écriture latine (`scriptAware`).
- **Bouton** : le coupon à découper, bordé de pointillés, ses ciseaux sur le trait de coupe ; le coupon
  d'action a un épais cadre rouge sur sa plaque bleue. Les boutons à icône sont des encadrés.
- **Verbe** : « Chercher l'erreur » (traduit dans les 12 langues), avec « Scène N » dessous.
- **Mouvement** : à l'ouverture, les plaques rouge et bleue se recalent puis la cloche du jeu des
  erreurs tinte une fois ; ensuite rien ne bouge ni ne se redessine (coupé quand `LocalAnimated` est faux).

La une montre le bandeau et son numéro (« N° 12 · Le Marché »), la rubrique « Le jeu des erreurs »
(deux vignettes, la loupe posée en curseur sur l'erreur) avec Jaco, et les pages jusqu'au « prochain
numéro » (le coffre). En jeu, Jaco parle dans une brève encadrée ; la loupe et la gomme sont les objets
de la rubrique ; la loupe sert aussi de curseur dans les leçons.

## Architecture

Kotlin Multiplatform et Compose Multiplatform : une seule base de code pour Android et iOS.

| Module | Rôle |
| --- | --- |
| `kit:core` | Socle réutilisable, Kotlin pur : hasard reproductible, sauvegarde versionnée, pile d'écrans |
| `kit:ui` | Socle réutilisable, Compose : vibrations, sons, stockage, retour, veille |
| `core` | Le jeu en Kotlin pur : catalogue typé, générateur de villages, vérificateur, règles, loupe, textes de Jaco, campagne, sauvegarde, scène animée, déroulé d'une partie |
| `composeApp` | Le jeu à l'écran : ViewModels, navigation, interface Compose partagée, dessin du village |
| `androidApp` | Coquille Android |
| `iosApp` | Coquille iOS (projet Xcode généré par XcodeGen) |

Le catalogue (`domain/model/Catalog.kt`) type les 16 éléments du décor (nuage, case, manguier,
horloge, chèvre, moto-taxi, jarre, pirogue…), leurs 31 variantes impossibles rangées en 5 familles,
et 4 curiosités possibles. Le générateur (`domain/generator`) tire avec un Mulberry32 seedé les
éléments d'un coin du village, choisit les anomalies selon la difficulté (discrétion, familles
débloquées, pas de redite d'une scène à la suivante) et les place sans chevauchement ; le
vérificateur (`domain/check/Checker.kt`) contrôle chaque scène produite. Les tests passent les 60
scènes de la campagne, des scènes sans fin et 30 scènes du jour au vérificateur, et contrôlent la
courbe de difficulté.

Les règles ne connaissent ni l'écran ni l'horloge. La scène (`core/scene/VillageScene.kt`) est une
frise chronologique en Kotlin pur que l'écran lit à chaque image (rebond d'apparition, cercle d'or,
vol de la cloche jusqu'à sa case, croix de la fausse alerte) : le village ne redessine que pendant une
animation. Le village lui-même est dessiné en code (`composeApp/.../ui/scene`), sans aucune image ;
`SceneGeometry` (testée dans `core`) fait le passage repère 100 × 125 → pixels et le test de toucher.

## Commandes

```bash
./gradlew ktlintCheck detekt                       # style et analyse
./gradlew :kit:core:jvmTest :core:jvmTest          # moteur (générateur, règles, campagne, sauvegarde, scène)
./gradlew :core:koverVerify                        # couverture du moteur (90 % au moins)
./gradlew :composeApp:desktopTest                  # présentation, palette, identité, parcours, captures (build/reports/captures)
./gradlew :composeApp:run                          # le jeu dans une fenêtre de bureau
./gradlew :androidApp:assembleDebug                # APK de développement
KEV_SCENES=1 ./gradlew :core:jvmTest               # imprime la campagne (relecture de la difficulté)
python3 outils/sons.py                             # régénère la banque de sons (synthèse, déterministe)
python3 outils/icone.py                            # régénère icônes, écrans de démarrage et variante de saison
```

Sans SDK Android, seuls `kit:core` et `core` sont inclus : ils se compilent et se testent partout.

## Qualité

La CI bloque sur : ktlint, detekt, tests du moteur avec couverture, tests de présentation, parcours
d'interface complet sur bureau, APK signé et contrôlé (paquet, version, aucune permission réseau),
parcours instrumenté sur émulateur Android avec captures, puis compilation et démarrage sur simulateur
iPhone. Les contrôles d'ergonomie sont automatisés : un seul écran avant de jouer, premier geste en
moins de dix secondes, bouton principal sous le pouce, cibles d'au moins 44 dp, contraste des textes,
simulation des daltonismes.

La version est dans le fichier `VERSION`. Pour signer l'APK avec la clé de Kevin, ajouter les secrets
`ANDROID_KEYSTORE_BASE64` et `ANDROID_KEYSTORE_PASSWORD` au dépôt ; sans eux, l'APK est signé avec une
clé de debug.

## Crédits

Polices Fredoka et Nunito (SIL Open Font License). Sons, musique, icône et illustrations créés pour
le jeu, par synthèse et dessin en code.
