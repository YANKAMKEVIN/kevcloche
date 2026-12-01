# Ça cloche (kevcloche)

Jeu de déduction en une photo. Une scène de quartier (un marché, un carrefour, une cour de mariage…)
et trois ou quatre témoins qui racontent ce qu'ils ont vu. Un seul ment, et un détail visible de la
photo le prouve. On touche le détail qui contredit sa phrase, puis on désigne le menteur : tampon
MENTEUR, affaire classée. Zaïna, l'inspectrice mangouste, accompagne l'enquête.

« Ça cloche » est un nom de travail : le nom public reste à choisir.

**Android** : [télécharger la dernière version](https://github.com/YANKAMKEVIN/kevcloche/releases/latest/download/kevcloche.apk)

## Le parti pris

- aucune publicité imposée, pas de vies, pas d'attente, pas de compte, pas de connexion ;
- l'indice et rejouer l'affaire sont gratuits et sans limite ;
- chaque affaire est vérifiée : exactement un témoin est contredit, par exactement un détail visible ;
- l'indice guide pas à pas (la méthode, puis le coin de la photo, puis la phrase à comparer) et explique
  pourquoi, au lieu de jeter la réponse ;
- toucher un détail qui ne contredit personne n'est jamais puni : le carnet dit ce qu'il montre ;
- accuser un innocent fait perdre l'affaire, mais un toucher la reprend à l'instant d'avant ;
- la couleur n'est jamais seule : chaque témoin a une forme de badge et son initiale, et la palette
  est vérifiée pour les trois daltonismes.

Contenu : 60 affaires en 6 quartiers (les 4 premières apprennent les règles par l'action, une à la
fois ; la première se gagne d'un geste), des affaires sans fin ensuite, un coffre et un tampon toutes
les 10 victoires, des nouveautés annoncées à l'avance (détails à compter, témoins qui parlent d'eux-mêmes
puis des autres, passants muets), et une affaire du jour qui fait grandir une série.

Étoiles : trois sans indice, sans détail à côté ni reprise ; deux sans indice ; une sinon.

## Architecture

Kotlin Multiplatform et Compose Multiplatform : une seule base de code pour Android et iOS.

| Module | Rôle |
| --- | --- |
| `kit:core` | Socle réutilisable, Kotlin pur : hasard reproductible, sauvegarde versionnée, pile d'écrans |
| `kit:ui` | Socle réutilisable, Compose : vibrations, sons, stockage, retour, veille |
| `core` | Le jeu en Kotlin pur : faits typés, témoignages, vérificateur, générateur d'affaires, textes et indices, campagne, sauvegarde, scène animée, déroulé d'une partie |
| `composeApp` | Le jeu à l'écran : ViewModels, navigation, interface Compose partagée |
| `androidApp` | Coquille Android |
| `iosApp` | Coquille iOS (projet Xcode généré par XcodeGen) |

Une affaire est faite de faits typés (heure, couleur, nombre, temps qu'il fait, tenue d'une personne…).
La photo montre des éléments qui révèlent des faits ; chaque témoin affirme un fait. Le vérificateur
(`domain/solver/Verifier.kt`) garantit qu'un seul témoin est contredit, par un seul élément, et que la
phrase de chaque innocent est soit confirmée soit invérifiable. Les tests passent les 60 affaires de la
campagne et 120 affaires du jour au vérificateur.

Les règles ne connaissent ni l'écran ni l'horloge. La scène (`core/scene`) est une frise chronologique
en Kotlin pur que l'écran lit à chaque image : la photo ne redessine que pendant une animation. La
photo elle-même est dessinée en code (`composeApp/.../ui/scene`), sans aucune image.

## Commandes

```bash
./gradlew ktlintCheck detekt                       # style et analyse
./gradlew :kit:core:jvmTest :core:jvmTest          # moteur (règles, vérificateur, campagne, sauvegarde, scène)
./gradlew :core:koverVerify                        # couverture du moteur (90 % au moins)
./gradlew :composeApp:desktopTest                  # présentation, palette, parcours d'interface complet
./gradlew :composeApp:run                          # le jeu dans une fenêtre de bureau
./gradlew :androidApp:assembleDebug                # APK de développement
python3 outils/sons.py                             # régénère la banque de sons (synthèse, déterministe)
python3 outils/icone.py                            # régénère icônes et écrans de démarrage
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
