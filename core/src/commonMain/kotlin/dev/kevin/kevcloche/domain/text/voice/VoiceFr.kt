package dev.kevin.kevcloche.domain.text.voice

import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quirk

/** La voix de Jaco en français (le texte d'origine). */
internal val FRENCH: Voice =
    Voice(
        oddities =
            mapOf(
                Oddity.NUAGE_CARRE to
                    odd(
                        "Le nuage carré",
                        "Regarde la forme des nuages : un nuage, c’est tout rond, tout mou.",
                        "Un nuage carré ! Le vent l’a rangé dans un carton, ou quoi ?",
                        "Un nuage au carré : il a dû passer chez le menuisier.",
                    ),
                Oddity.NUAGE_PLUIE_MONTANTE to
                    odd(
                        "La pluie qui remonte",
                        "Regarde où va la pluie : elle tombe toujours vers le sol.",
                        "De la pluie qui remonte au ciel ? Elle a oublié ses clés là-haut.",
                        "La pluie tombe vers le haut : le nuage récupère sa monnaie.",
                    ),
                Oddity.OISEAUX_POISSONS to
                    odd(
                        "Les poissons volants",
                        "Regarde bien ce qui vole dans la loupe : est-ce que ça a des ailes ?",
                        "Des poissons en vol, bien rangés en V. Les oiseaux vont être jaloux !",
                        "Des poissons qui volent au-dessus des toits ? Ils ont raté le fleuve de peu.",
                    ),
                Oddity.OISEAUX_TROIS_AILES to
                    odd(
                        "L’oiseau à trois ailes",
                        "Compte les ailes de chaque oiseau dans la loupe.",
                        "Trois ailes ! Une pour voler, une pour freiner, une de secours.",
                        "Cet oiseau a une aile de trop : il tourne en rond depuis ce matin.",
                    ),
                Oddity.MAISON_PORTE_AU_TOIT to
                    odd(
                        "La porte sur le toit",
                        "Regarde par où l’on entre dans les maisons.",
                        "Une porte sur le toit ! Pour rentrer, il faut d’abord apprendre à voler.",
                        "La porte est sur le toit : le facteur a démissionné.",
                    ),
                Oddity.MAISON_TOIT_RENVERSE to
                    odd(
                        "Le toit à l’envers",
                        "Regarde les toits : sur quoi tiennent-ils ?",
                        "Un toit à l’envers ! Pratique pour recueillir la pluie… dans le salon.",
                        "Le toit tient sur sa pointe : le maçon a lu le plan à l’envers.",
                    ),
                Oddity.ARBRE_POISSON to
                    odd(
                        "Le poisson dans l’arbre",
                        "Regarde ce qui pend aux branches.",
                        "Un poisson dans le manguier ! Il a dû rater son arrêt au fleuve.",
                        "Un poisson accroché à la branche ? La pêche de cette année est bizarre.",
                    ),
                Oddity.ARBRE_RENVERSE to
                    odd(
                        "L’arbre la tête en bas",
                        "Regarde où sont les racines et où sont les feuilles.",
                        "Les racines en l’air, les feuilles par terre : cet arbre fait le poirier !",
                        "Un arbre la tête en bas : il cherche ses mangues sous la terre.",
                    ),
                Oddity.ARBRE_MANGUES_CARREES to
                    odd(
                        "Les mangues carrées",
                        "Regarde la forme des fruits dans l’arbre.",
                        "Des mangues carrées ! Plus faciles à ranger, mais impossibles à cueillir.",
                        "Des mangues en cubes : ce manguier se prend pour une usine.",
                    ),
                Oddity.PALMIER_COCOS_CARRES to
                    odd(
                        "Les cocos carrés",
                        "Regarde la forme des noix de coco.",
                        "Des noix de coco carrées : bonne chance pour les faire rouler !",
                        "Des cocos en cubes ! Le palmier a voulu faire moderne.",
                    ),
                Oddity.PALMIER_OMBRE to
                    odd(
                        "L’ombre du palmier",
                        "Repère le soleil, puis regarde de quel côté partent les ombres.",
                        "L’ombre du palmier part vers le soleil ! Elle a voulu bronzer.",
                        "Une ombre du côté du soleil : impossible, elle fuit toujours la lumière.",
                    ),
                Oddity.HORLOGE_TREIZE to
                    odd(
                        "L’horloge à treize heures",
                        "Compte les traits du cadran : une horloge en a douze.",
                        "Treize heures sur le cadran ! Une heure de plus pour faire la sieste.",
                        "Un cadran à treize traits : l’horloger savait mal compter.",
                    ),
                Oddity.HORLOGE_MOLLE to
                    odd(
                        "L’horloge molle",
                        "Regarde la forme du cadran : un cadran est bien rond et bien dur.",
                        "Une horloge qui fond comme du beurre ! Il fait chaud, mais quand même.",
                        "Le cadran coule de son poteau : l’heure a ramolli.",
                    ),
                Oddity.LAMPADAIRE_AMPOULE_EN_BAS to
                    odd(
                        "L’ampoule au pied",
                        "Regarde où se trouve la lampe sur son poteau.",
                        "L’ampoule est en bas du poteau : elle éclaire très bien… les orteils.",
                        "Un lampadaire qui éclaire le sol de près : les fourmis disent merci.",
                    ),
                Oddity.LAMPADAIRE_OMBRE to
                    odd(
                        "L’ombre du lampadaire",
                        "Repère le soleil, puis regarde de quel côté partent les ombres.",
                        "L’ombre du poteau va vers le soleil : elle a pris la mauvaise rue.",
                        "Cette ombre regarde le soleil en face : aucune ombre n’ose faire ça.",
                    ),
                Oddity.DRAPEAU_MAT_FLOTTANT to
                    odd(
                        "Le mât qui flotte",
                        "Regarde le pied du mât : touche-t-il le sol ?",
                        "Le mât flotte au-dessus du sol ! Il n’a plus de pieds sur terre.",
                        "Un drapeau qui flotte, d’accord. Mais tout le mât avec ? Non !",
                    ),
                Oddity.DRAPEAU_OMBRE to
                    odd(
                        "L’ombre du drapeau",
                        "Repère le soleil, puis regarde de quel côté partent les ombres.",
                        "L’ombre du drapeau file vers le soleil : elle a perdu le nord.",
                        "Une ombre tournée vers la lumière : ce drapeau triche.",
                    ),
                Oddity.VILLAGEOIS_TROIS_BRAS to
                    odd(
                        "Le salut à trois bras",
                        "Compte les bras de chaque personne.",
                        "Trois bras ! Pratique pour porter les courses, mais non.",
                        "Un troisième bras pour tenir le téléphone ? Pas encore inventé.",
                    ),
                Oddity.VILLAGEOIS_OMBRE to
                    odd(
                        "L’ombre du passant",
                        "Repère le soleil, puis regarde de quel côté partent les ombres.",
                        "Son ombre part vers le soleil ! Elle veut sortir sans lui.",
                        "L’ombre est du mauvais côté : elle a fait demi-tour toute seule.",
                    ),
                Oddity.CHEVRE_CINQ_PATTES to
                    odd(
                        "La chèvre à cinq pattes",
                        "Compte les pattes des bêtes : une chèvre en a quatre.",
                        "Cinq pattes ! Elle a une roue de secours, cette chèvre.",
                        "Une chèvre à cinq pattes : elle court vite, mais elle compte mal.",
                    ),
                Oddity.CHEVRE_OMBRE to
                    odd(
                        "L’ombre de la chèvre",
                        "Repère le soleil, puis regarde de quel côté partent les ombres.",
                        "L’ombre de la chèvre broute du côté du soleil. Impossible !",
                        "Cette ombre a suivi une autre chèvre : elle est du mauvais côté.",
                    ),
                Oddity.POULE_QUATRE_PATTES to
                    odd(
                        "La poule à quatre pattes",
                        "Compte les pattes des bêtes : une poule en a deux.",
                        "Une poule à quatre pattes ! Elle se prend pour une chèvre.",
                        "Quatre pattes pour une poule : deux de trop, même pour courir après le grain.",
                    ),
                Oddity.POULE_OEUF_CARRE to
                    odd(
                        "L’œuf carré",
                        "Regarde la forme des œufs.",
                        "Un œuf carré ! La pauvre poule a dû souffrir.",
                        "Un œuf en cube : idéal pour qu’il ne roule pas, mais impossible.",
                    ),
                Oddity.MOTO_ROUES_CARREES to
                    odd(
                        "Les roues carrées",
                        "Regarde la forme des roues.",
                        "Des roues carrées ! Le moto-taxi va secouer ses clients.",
                        "Une moto aux roues carrées : boum, boum, boum jusqu’au marché.",
                    ),
                Oddity.MOTO_OMBRE to
                    odd(
                        "L’ombre de la moto",
                        "Repère le soleil, puis regarde de quel côté partent les ombres.",
                        "L’ombre de la moto roule vers le soleil : elle a grillé un feu.",
                        "Cette ombre est garée du mauvais côté. Amende !",
                    ),
                Oddity.JARRE_EAU_MONTANTE to
                    odd(
                        "L’eau qui monte",
                        "Regarde dans quel sens coule l’eau.",
                        "L’eau sort de la jarre en montant ! Elle a peur du sol.",
                        "Un jet d’eau qui grimpe tout seul : la jarre a avalé une fusée.",
                    ),
                Oddity.ETAL_PYRAMIDE_SUR_POINTE to
                    odd(
                        "La pyramide sur la pointe",
                        "Regarde comment tiennent les tas de fruits.",
                        "La pyramide de tomates tient sur sa pointe ! La marchande est magicienne.",
                        "Des tomates en équilibre sur une seule : impossible, même au marché.",
                    ),
                Oddity.ETAL_TOMATES_CARREES to
                    odd(
                        "Les tomates carrées",
                        "Regarde la forme des tomates.",
                        "Des tomates carrées ! Pour la sauce, ça ne change rien. Pour la nature, si.",
                        "Des tomates en cubes : elles sont nées déjà coupées.",
                    ),
                Oddity.BALLON_CARRE to
                    odd(
                        "Le ballon carré",
                        "Regarde la forme du ballon.",
                        "Un ballon carré ! Bon courage pour le dribble.",
                        "Un ballon en cube : le gardien est ravi, il ne roule pas.",
                    ),
                Oddity.PIROGUE_VOLANTE to
                    odd(
                        "La pirogue volante",
                        "Regarde si la pirogue touche bien l’eau.",
                        "La pirogue flotte au-dessus de l’eau ! Elle a peur de se mouiller.",
                        "Une pirogue en l’air : le piroguier a pris l’option avion.",
                    ),
                Oddity.PIROGUE_PAGAIE_FOURCHETTE to
                    odd(
                        "La pagaie fourchette",
                        "Regarde avec quoi l’on rame.",
                        "Il rame avec une fourchette géante ! Il pêche et il mange en même temps.",
                        "Une fourchette pour pagaie : la pirogue n’avance pas, mais le dîner est prêt.",
                    ),
            ),
        normal =
            mapOf(
                PropKind.NUAGE to
                    listOf(
                        "Un nuage bien rond qui se promène. Rien à signaler.",
                        "Ce nuage est tout ce qu’il y a de plus normal.",
                    ),
                PropKind.OISEAUX to
                    listOf(
                        "Des oiseaux qui volent avec deux ailes chacun. Normal.",
                        "Des oiseaux, des ailes, le ciel : tout va bien.",
                    ),
                PropKind.MAISON to
                    listOf(
                        "Une maison, une porte en bas, un toit en haut. Parfait.",
                        "Cette maison est très bien bâtie. Rien à redire.",
                    ),
                PropKind.ARBRE to
                    listOf(
                        "Un manguier avec des mangues. Tout est normal.",
                        "Racines en bas, mangues en haut : ce manguier va bien.",
                    ),
                PropKind.PALMIER to
                    listOf(
                        "Un palmier, des noix de coco rondes. Normal.",
                        "Ce palmier se porte à merveille.",
                    ),
                PropKind.HORLOGE to
                    listOf(
                        "Douze heures sur le cadran, comme il faut.",
                        "Une horloge bien ronde, à l’heure. Rien ne cloche… enfin, si, elle sonne.",
                    ),
                PropKind.LAMPADAIRE to
                    listOf(
                        "La lampe est en haut du poteau. Normal.",
                        "Un lampadaire tout à fait ordinaire.",
                    ),
                PropKind.DRAPEAU to
                    listOf(
                        "Un drapeau qui flotte au vent, le mât bien planté.",
                        "Ce drapeau est en règle.",
                    ),
                PropKind.VILLAGEOIS to
                    listOf(
                        "Deux bras, deux jambes, une ombre au bon endroit. Normal !",
                        "Cette personne va très bien, merci pour elle.",
                    ),
                PropKind.CHEVRE to
                    listOf(
                        "Une chèvre à quatre pattes. Elle mange tout, mais c’est normal.",
                        "Cette chèvre est parfaitement normale. Têtue, mais normale.",
                    ),
                PropKind.POULE to
                    listOf(
                        "Une poule, deux pattes. Rien d’anormal.",
                        "Cette poule picore normalement.",
                    ),
                PropKind.MOTO to
                    listOf(
                        "Une moto, deux roues rondes. Normal.",
                        "Ce moto-taxi attend ses clients, tout va bien.",
                    ),
                PropKind.JARRE to
                    listOf(
                        "Une jarre d’eau bien fraîche. Normal.",
                        "Cette jarre garde l’eau au frais, comme il se doit.",
                    ),
                PropKind.ETAL to
                    listOf(
                        "Un étal de tomates bien rondes, bien empilées.",
                        "La marchande a fait un beau tas. Rien à redire.",
                    ),
                PropKind.BALLON to
                    listOf(
                        "Un ballon bien rond. Normal.",
                        "Ce ballon attend le match. Tout va bien.",
                    ),
                PropKind.PIROGUE to
                    listOf(
                        "Une pirogue sur l’eau, une pagaie. Normal.",
                        "Ce piroguier rame comme il faut.",
                    ),
            ),
        quirks =
            mapOf(
                Quirk.MAISON_CHEVRE_SUR_LE_TOIT to
                    "Une chèvre sur le toit ? Bizarre, mais vrai : les chèvres grimpent partout !",
                Quirk.VILLAGEOIS_PILE_SUR_LA_TETE to
                    "Une pile immense sur la tête ? Bizarre, mais vrai : certaines portent des merveilles d’équilibre.",
                Quirk.MOTO_CHARGEMENT_GEANT to
                    "Une moto chargée jusqu’au ciel ? Bizarre, mais vrai : on l’a tous déjà vue passer.",
                Quirk.POULE_SUR_LA_JARRE to
                    "Une poule perchée sur la jarre ? Bizarre, mais vrai : elle surveille son quartier.",
            ),
    )
