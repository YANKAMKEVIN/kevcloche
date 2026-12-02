package dev.kevin.kevcloche.domain.text.voice

import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quirk

/** La voix de Jaco en anglais. */
internal val ENGLISH: Voice =
    Voice(
        oddities =
            mapOf(
                Oddity.NUAGE_CARRE to
                    odd(
                        "The square cloud",
                        "Look at the shape of the clouds: a cloud is all round and fluffy.",
                        "A square cloud! Did the wind pack it into a box?",
                        "A cloud with corners: it must have been to the carpenter.",
                    ),
                Oddity.NUAGE_PLUIE_MONTANTE to
                    odd(
                        "Rain going up",
                        "Look where the rain goes: it always falls towards the ground.",
                        "Rain going back up to the sky? It forgot its keys up there.",
                        "Rain falling upwards: the cloud wants its change back.",
                    ),
                Oddity.OISEAUX_POISSONS to
                    odd(
                        "The flying fish",
                        "Look closely at what flies in the magnifier: does it have wings?",
                        "Fish flying in a neat V. The birds will be so jealous!",
                        "Fish flying over the rooftops? They missed the river by a whisker.",
                    ),
                Oddity.OISEAUX_TROIS_AILES to
                    odd(
                        "The three-winged bird",
                        "Count the wings on each bird in the magnifier.",
                        "Three wings! One to fly, one to brake, and a spare.",
                        "That bird has one wing too many: it has been flying in circles all morning.",
                    ),
                Oddity.MAISON_PORTE_AU_TOIT to
                    odd(
                        "The door on the roof",
                        "Look at how you get into the houses.",
                        "A door on the roof! To get home, you first have to learn to fly.",
                        "The door is on the roof: the postman has quit.",
                    ),
                Oddity.MAISON_TOIT_RENVERSE to
                    odd(
                        "The upside-down roof",
                        "Look at the roofs: what are they standing on?",
                        "An upside-down roof! Great for catching rain… in the living room.",
                        "The roof stands on its tip: the builder read the plan upside down.",
                    ),
                Oddity.ARBRE_POISSON to
                    odd(
                        "The fish in the tree",
                        "Look at what is hanging from the branches.",
                        "A fish in the mango tree! It must have missed its stop at the river.",
                        "A fish hanging from a branch? This year’s fishing is very strange.",
                    ),
                Oddity.ARBRE_RENVERSE to
                    odd(
                        "The upside-down tree",
                        "Look where the roots are and where the leaves are.",
                        "Roots in the air, leaves on the ground: this tree is doing a handstand!",
                        "A tree standing on its head: it’s looking for its mangoes underground.",
                    ),
                Oddity.ARBRE_MANGUES_CARREES to
                    odd(
                        "The square mangoes",
                        "Look at the shape of the fruit in the tree.",
                        "Square mangoes! Easier to stack, but impossible to grow.",
                        "Mango cubes: this tree thinks it’s a factory.",
                    ),
                Oddity.PALMIER_COCOS_CARRES to
                    odd(
                        "The square coconuts",
                        "Look at the shape of the coconuts.",
                        "Square coconuts: good luck rolling those!",
                        "Coconut cubes! The palm tree wanted to look modern.",
                    ),
                Oddity.PALMIER_OMBRE to
                    odd(
                        "The palm tree’s shadow",
                        "Find the sun, then check which way the shadows go.",
                        "The palm tree’s shadow points at the sun! It wanted a tan.",
                        "A shadow on the sunny side: impossible, shadows always run from the light.",
                    ),
                Oddity.HORLOGE_TREIZE to
                    odd(
                        "The thirteen-hour clock",
                        "Count the marks on the clock face: a clock has twelve.",
                        "Thirteen hours on the clock! One extra hour for a nap.",
                        "A clock face with thirteen marks: the clockmaker couldn’t count.",
                    ),
                Oddity.HORLOGE_MOLLE to
                    odd(
                        "The melting clock",
                        "Look at the shape of the clock face: a clock face is round and hard.",
                        "A clock melting like butter! It’s hot, but come on.",
                        "The clock face is dripping off its post: time has gone soft.",
                    ),
                Oddity.LAMPADAIRE_AMPOULE_EN_BAS to
                    odd(
                        "The bulb at the bottom",
                        "Look where the lamp sits on its post.",
                        "The bulb is at the bottom of the post: it lights up your toes beautifully.",
                        "A streetlight shining right on the ground: the ants say thank you.",
                    ),
                Oddity.LAMPADAIRE_OMBRE to
                    odd(
                        "The streetlight’s shadow",
                        "Find the sun, then check which way the shadows go.",
                        "The post’s shadow walks towards the sun: it took the wrong street.",
                        "This shadow stares straight at the sun: no shadow would dare do that.",
                    ),
                Oddity.DRAPEAU_MAT_FLOTTANT to
                    odd(
                        "The floating flagpole",
                        "Look at the foot of the pole: does it touch the ground?",
                        "The flagpole is floating above the ground! It has lost its footing.",
                        "A flag that flies, fine. But the whole pole with it? No way!",
                    ),
                Oddity.DRAPEAU_OMBRE to
                    odd(
                        "The flag’s shadow",
                        "Find the sun, then check which way the shadows go.",
                        "The flag’s shadow heads for the sun: it has lost its bearings.",
                        "A shadow facing the light: this flag is cheating.",
                    ),
                Oddity.VILLAGEOIS_TROIS_BRAS to
                    odd(
                        "The three-armed wave",
                        "Count each person’s arms.",
                        "Three arms! Handy for carrying shopping, but no.",
                        "A third arm to hold the phone? Not invented yet.",
                    ),
                Oddity.VILLAGEOIS_OMBRE to
                    odd(
                        "The passer-by’s shadow",
                        "Find the sun, then check which way the shadows go.",
                        "Their shadow is heading for the sun! It wants to go out alone.",
                        "The shadow is on the wrong side: it turned around all by itself.",
                    ),
                Oddity.CHEVRE_CINQ_PATTES to
                    odd(
                        "The five-legged goat",
                        "Count the animals’ legs: a goat has four.",
                        "Five legs! This goat carries a spare.",
                        "A goat with five legs: she runs fast, but she can’t count.",
                    ),
                Oddity.CHEVRE_OMBRE to
                    odd(
                        "The goat’s shadow",
                        "Find the sun, then check which way the shadows go.",
                        "The goat’s shadow is grazing on the sunny side. Impossible!",
                        "This shadow followed another goat: it’s on the wrong side.",
                    ),
                Oddity.POULE_QUATRE_PATTES to
                    odd(
                        "The four-legged hen",
                        "Count the animals’ legs: a hen has two.",
                        "A hen with four legs! She thinks she’s a goat.",
                        "Four legs on a hen: two too many, even for chasing grain.",
                    ),
                Oddity.POULE_OEUF_CARRE to
                    odd(
                        "The square egg",
                        "Look at the shape of the eggs.",
                        "A square egg! Ouch, poor hen.",
                        "A cube egg: it would never roll away, but it’s impossible.",
                    ),
                Oddity.MOTO_ROUES_CARREES to
                    odd(
                        "The square wheels",
                        "Look at the shape of the wheels.",
                        "Square wheels! The moto-taxi is going to shake its passengers.",
                        "A motorbike with square wheels: bump, bump, bump all the way to market.",
                    ),
                Oddity.MOTO_OMBRE to
                    odd(
                        "The motorbike’s shadow",
                        "Find the sun, then check which way the shadows go.",
                        "The motorbike’s shadow rides towards the sun: it ran a red light.",
                        "This shadow is parked on the wrong side. Fine!",
                    ),
                Oddity.JARRE_EAU_MONTANTE to
                    odd(
                        "The water going up",
                        "Look which way the water flows.",
                        "The water climbs out of the jar! It’s scared of the ground.",
                        "A jet of water climbing all by itself: the jar swallowed a rocket.",
                    ),
                Oddity.ETAL_PYRAMIDE_SUR_POINTE to
                    odd(
                        "The pyramid on its tip",
                        "Look at how the piles of fruit stand.",
                        "The tomato pyramid stands on its tip! The stallholder is a magician.",
                        "A pile of tomatoes balancing on just one: impossible, even at the market.",
                    ),
                Oddity.ETAL_TOMATES_CARREES to
                    odd(
                        "The square tomatoes",
                        "Look at the shape of the tomatoes.",
                        "Square tomatoes! The sauce won’t mind. Nature will.",
                        "Tomato cubes: they were born already chopped.",
                    ),
                Oddity.BALLON_CARRE to
                    odd(
                        "The square ball",
                        "Look at the shape of the ball.",
                        "A square ball! Good luck dribbling that.",
                        "A cube ball: the goalkeeper is delighted, it won’t roll.",
                    ),
                Oddity.PIROGUE_VOLANTE to
                    odd(
                        "The flying canoe",
                        "Check whether the canoe really touches the water.",
                        "The canoe is floating above the water! It’s afraid of getting wet.",
                        "A canoe in mid-air: the paddler chose the airline option.",
                    ),
                Oddity.PIROGUE_PAGAIE_FOURCHETTE to
                    odd(
                        "The fork paddle",
                        "Look at what he is paddling with.",
                        "He’s paddling with a giant fork! Fishing and eating at the same time.",
                        "A fork for a paddle: the canoe isn’t moving, but dinner is served.",
                    ),
            ),
        normal =
            mapOf(
                PropKind.NUAGE to
                    listOf(
                        "A nice round cloud out for a stroll. Nothing to report.",
                        "This cloud is as normal as clouds get.",
                    ),
                PropKind.OISEAUX to
                    listOf(
                        "Birds flying with two wings each. Normal.",
                        "Birds, wings, sky: all good.",
                    ),
                PropKind.MAISON to
                    listOf(
                        "A house, a door at the bottom, a roof on top. Perfect.",
                        "This house is very well built. Nothing to add.",
                    ),
                PropKind.ARBRE to
                    listOf(
                        "A mango tree with mangoes. All normal.",
                        "Roots below, mangoes above: this mango tree is fine.",
                    ),
                PropKind.PALMIER to
                    listOf(
                        "A palm tree, round coconuts. Normal.",
                        "This palm tree is in great shape.",
                    ),
                PropKind.HORLOGE to
                    listOf(
                        "Twelve hours on the clock, as it should be.",
                        "A nice round clock, right on time. Nothing rings false… well, it does ring.",
                    ),
                PropKind.LAMPADAIRE to
                    listOf(
                        "The lamp is at the top of the post. Normal.",
                        "A perfectly ordinary streetlight.",
                    ),
                PropKind.DRAPEAU to
                    listOf(
                        "A flag waving in the wind, its pole firmly planted.",
                        "This flag is all in order.",
                    ),
                PropKind.VILLAGEOIS to
                    listOf(
                        "Two arms, two legs, a shadow in the right place. Normal!",
                        "This person is doing very well, thank you very much.",
                    ),
                PropKind.CHEVRE to
                    listOf(
                        "A goat with four legs. She eats everything, but that’s normal.",
                        "This goat is perfectly normal. Stubborn, but normal.",
                    ),
                PropKind.POULE to
                    listOf(
                        "A hen, two legs. Nothing strange.",
                        "This hen is pecking away normally.",
                    ),
                PropKind.MOTO to
                    listOf(
                        "A motorbike, two round wheels. Normal.",
                        "This moto-taxi is waiting for passengers, all fine.",
                    ),
                PropKind.JARRE to
                    listOf(
                        "A jar of nice cool water. Normal.",
                        "This jar keeps the water cool, just as it should.",
                    ),
                PropKind.ETAL to
                    listOf(
                        "A stall of nice round tomatoes, neatly stacked.",
                        "The stallholder made a lovely pile. Nothing to add.",
                    ),
                PropKind.BALLON to
                    listOf(
                        "A nice round ball. Normal.",
                        "This ball is waiting for the match. All good.",
                    ),
                PropKind.PIROGUE to
                    listOf(
                        "A canoe on the water, one paddle. Normal.",
                        "This paddler is rowing just right.",
                    ),
            ),
        quirks =
            mapOf(
                Quirk.MAISON_CHEVRE_SUR_LE_TOIT to
                    "A goat on the roof? Odd, but true: goats climb everything!",
                Quirk.VILLAGEOIS_PILE_SUR_LA_TETE to
                    "A huge stack on her head? Odd, but true: some people are wonders of balance.",
                Quirk.MOTO_CHARGEMENT_GEANT to
                    "A motorbike loaded up to the sky? Odd, but true: we’ve all seen one go by.",
                Quirk.POULE_SUR_LA_JARRE to
                    "A hen perched on the jar? Odd, but true: she’s keeping an eye on the neighbourhood.",
            ),
    )
