package dev.kevin.kevcloche.domain.text.voice

import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quirk

/** La voix de Jaco en espagnol. */
internal val SPANISH: Voice =
    Voice(
        oddities =
            mapOf(
                Oddity.NUAGE_CARRE to
                    odd(
                        "La nube cuadrada",
                        "Mira la forma de las nubes: una nube es redondita y blandita.",
                        "¡Una nube cuadrada! ¿El viento la guardó en una caja o qué?",
                        "Una nube con esquinas: seguro que pasó por la carpintería.",
                    ),
                Oddity.NUAGE_PLUIE_MONTANTE to
                    odd(
                        "La lluvia que sube",
                        "Mira hacia dónde va la lluvia: siempre cae hacia el suelo.",
                        "¿Lluvia que vuelve al cielo? Se le olvidaron las llaves allá arriba.",
                        "La lluvia cae hacia arriba: la nube quiere que le devuelvan el cambio.",
                    ),
                Oddity.OISEAUX_POISSONS to
                    odd(
                        "Los peces voladores",
                        "Mira bien lo que vuela dentro de la lupa: ¿tiene alas?",
                        "Peces volando en V, muy ordenaditos. ¡Los pájaros se van a morir de envidia!",
                        "¿Peces volando sobre los tejados? Por poco no llegan al río.",
                    ),
                Oddity.OISEAUX_TROIS_AILES to
                    odd(
                        "El pájaro de tres alas",
                        "Cuenta las alas de cada pájaro dentro de la lupa.",
                        "¡Tres alas! Una para volar, otra para frenar y otra de repuesto.",
                        "A este pájaro le sobra un ala: lleva toda la mañana dando vueltas.",
                    ),
                Oddity.MAISON_PORTE_AU_TOIT to
                    odd(
                        "La puerta en el tejado",
                        "Mira por dónde se entra en las casas.",
                        "¡Una puerta en el tejado! Para entrar en casa, primero hay que aprender a volar.",
                        "La puerta está en el tejado: el cartero ha dimitido.",
                    ),
                Oddity.MAISON_TOIT_RENVERSE to
                    odd(
                        "El tejado al revés",
                        "Mira los tejados: ¿sobre qué se apoyan?",
                        "¡Un tejado al revés! Ideal para recoger la lluvia… en el salón.",
                        "El tejado se apoya en la punta: el albañil leyó el plano al revés.",
                    ),
                Oddity.ARBRE_POISSON to
                    odd(
                        "El pez en el árbol",
                        "Mira lo que cuelga de las ramas.",
                        "¡Un pez en el mango! Se pasó de parada en el río.",
                        "¿Un pez colgado de una rama? La pesca de este año está rarísima.",
                    ),
                Oddity.ARBRE_RENVERSE to
                    odd(
                        "El árbol patas arriba",
                        "Mira dónde están las raíces y dónde están las hojas.",
                        "Raíces al aire, hojas por el suelo: ¡este árbol está haciendo el pino!",
                        "Un árbol cabeza abajo: busca sus mangos bajo tierra.",
                    ),
                Oddity.ARBRE_MANGUES_CARREES to
                    odd(
                        "Los mangos cuadrados",
                        "Mira la forma de las frutas del árbol.",
                        "¡Mangos cuadrados! Más fáciles de guardar, pero imposibles de cultivar.",
                        "Mangos en cubitos: este árbol se cree una fábrica.",
                    ),
                Oddity.PALMIER_COCOS_CARRES to
                    odd(
                        "Los cocos cuadrados",
                        "Mira la forma de los cocos.",
                        "Cocos cuadrados: ¡suerte intentando que rueden!",
                        "¡Cocos en cubitos! La palmera quiso ir a la moda.",
                    ),
                Oddity.PALMIER_OMBRE to
                    odd(
                        "La sombra de la palmera",
                        "Busca el sol y luego mira hacia qué lado van las sombras.",
                        "¡La sombra de la palmera va hacia el sol! Quería ponerse morena.",
                        "Una sombra del lado del sol: imposible, las sombras siempre huyen de la luz.",
                    ),
                Oddity.HORLOGE_TREIZE to
                    odd(
                        "El reloj de trece horas",
                        "Cuenta las marcas de la esfera: un reloj tiene doce.",
                        "¡Trece horas en el reloj! Una hora más para la siesta.",
                        "Una esfera con trece marcas: el relojero no sabía contar.",
                    ),
                Oddity.HORLOGE_MOLLE to
                    odd(
                        "El reloj blando",
                        "Mira la forma de la esfera: una esfera es redonda y dura.",
                        "¡Un reloj que se derrite como mantequilla! Hace calor, pero tampoco tanto.",
                        "La esfera chorrea de su poste: la hora se ha ablandado.",
                    ),
                Oddity.LAMPADAIRE_AMPOULE_EN_BAS to
                    odd(
                        "La bombilla en el suelo",
                        "Mira dónde está la lámpara en su poste.",
                        "La bombilla está abajo del poste: ilumina de maravilla… los dedos de los pies.",
                        "Una farola que alumbra el suelo de cerca: las hormigas dan las gracias.",
                    ),
                Oddity.LAMPADAIRE_OMBRE to
                    odd(
                        "La sombra de la farola",
                        "Busca el sol y luego mira hacia qué lado van las sombras.",
                        "La sombra del poste va hacia el sol: se equivocó de calle.",
                        "Esta sombra mira al sol de frente: ninguna sombra se atreve a eso.",
                    ),
                Oddity.DRAPEAU_MAT_FLOTTANT to
                    odd(
                        "El mástil que flota",
                        "Mira el pie del mástil: ¿toca el suelo?",
                        "¡El mástil flota sobre el suelo! Ya no tiene los pies en la tierra.",
                        "Una bandera que ondea, vale. ¿Pero con todo el mástil? ¡No!",
                    ),
                Oddity.DRAPEAU_OMBRE to
                    odd(
                        "La sombra de la bandera",
                        "Busca el sol y luego mira hacia qué lado van las sombras.",
                        "La sombra de la bandera corre hacia el sol: ha perdido el norte.",
                        "Una sombra mirando a la luz: esta bandera hace trampa.",
                    ),
                Oddity.VILLAGEOIS_TROIS_BRAS to
                    odd(
                        "El saludo de tres brazos",
                        "Cuenta los brazos de cada persona.",
                        "¡Tres brazos! Práctico para llevar la compra, pero no.",
                        "¿Un tercer brazo para sujetar el móvil? Todavía no se ha inventado.",
                    ),
                Oddity.VILLAGEOIS_OMBRE to
                    odd(
                        "La sombra del paseante",
                        "Busca el sol y luego mira hacia qué lado van las sombras.",
                        "¡Su sombra va hacia el sol! Quiere salir sin su dueño.",
                        "La sombra está en el lado equivocado: se dio la vuelta ella solita.",
                    ),
                Oddity.CHEVRE_CINQ_PATTES to
                    odd(
                        "La cabra de cinco patas",
                        "Cuenta las patas de los animales: una cabra tiene cuatro.",
                        "¡Cinco patas! Esta cabra lleva una de repuesto.",
                        "Una cabra de cinco patas: corre rápido, pero cuenta fatal.",
                    ),
                Oddity.CHEVRE_OMBRE to
                    odd(
                        "La sombra de la cabra",
                        "Busca el sol y luego mira hacia qué lado van las sombras.",
                        "La sombra de la cabra pasta del lado del sol. ¡Imposible!",
                        "Esta sombra siguió a otra cabra: está en el lado equivocado.",
                    ),
                Oddity.POULE_QUATRE_PATTES to
                    odd(
                        "La gallina de cuatro patas",
                        "Cuenta las patas de los animales: una gallina tiene dos.",
                        "¡Una gallina de cuatro patas! Se cree una cabra.",
                        "Cuatro patas para una gallina: le sobran dos, incluso para correr tras el maíz.",
                    ),
                Oddity.POULE_OEUF_CARRE to
                    odd(
                        "El huevo cuadrado",
                        "Mira la forma de los huevos.",
                        "¡Un huevo cuadrado! Pobre gallina, cómo habrá sufrido.",
                        "Un huevo en forma de cubo: perfecto para que no ruede, pero imposible.",
                    ),
                Oddity.MOTO_ROUES_CARREES to
                    odd(
                        "Las ruedas cuadradas",
                        "Mira la forma de las ruedas.",
                        "¡Ruedas cuadradas! El mototaxi va a sacudir a sus clientes.",
                        "Una moto con ruedas cuadradas: pum, pum, pum hasta el mercado.",
                    ),
                Oddity.MOTO_OMBRE to
                    odd(
                        "La sombra de la moto",
                        "Busca el sol y luego mira hacia qué lado van las sombras.",
                        "La sombra de la moto va hacia el sol: se saltó un semáforo.",
                        "Esta sombra está aparcada en el lado equivocado. ¡Multa!",
                    ),
                Oddity.JARRE_EAU_MONTANTE to
                    odd(
                        "El agua que sube",
                        "Mira hacia dónde corre el agua.",
                        "¡El agua sale de la tinaja hacia arriba! Le tiene miedo al suelo.",
                        "Un chorro de agua que trepa solo: la tinaja se tragó un cohete.",
                    ),
                Oddity.ETAL_PYRAMIDE_SUR_POINTE to
                    odd(
                        "La pirámide de punta",
                        "Mira cómo se sostienen los montones de fruta.",
                        "¡La pirámide de tomates se sostiene sobre la punta! La vendedora es maga.",
                        "Tomates en equilibrio sobre uno solo: imposible, ni siquiera en el mercado.",
                    ),
                Oddity.ETAL_TOMATES_CARREES to
                    odd(
                        "Los tomates cuadrados",
                        "Mira la forma de los tomates.",
                        "¡Tomates cuadrados! A la salsa le da igual. A la naturaleza, no.",
                        "Tomates en cubitos: nacieron ya cortados.",
                    ),
                Oddity.BALLON_CARRE to
                    odd(
                        "El balón cuadrado",
                        "Mira la forma del balón.",
                        "¡Un balón cuadrado! Suerte con el regate.",
                        "Un balón en forma de cubo: el portero está encantado, no rueda.",
                    ),
                Oddity.PIROGUE_VOLANTE to
                    odd(
                        "La piragua voladora",
                        "Mira si la piragua toca bien el agua.",
                        "¡La piragua flota por encima del agua! Le da miedo mojarse.",
                        "Una piragua en el aire: el piragüista eligió la opción avión.",
                    ),
                Oddity.PIROGUE_PAGAIE_FOURCHETTE to
                    odd(
                        "El remo tenedor",
                        "Mira con qué rema.",
                        "¡Rema con un tenedor gigante! Pesca y come a la vez.",
                        "Un tenedor como remo: la piragua no avanza, pero la cena está servida.",
                    ),
            ),
        normal =
            mapOf(
                PropKind.NUAGE to
                    listOf(
                        "Una nube bien redonda de paseo. Nada que señalar.",
                        "Esta nube es de lo más normal.",
                    ),
                PropKind.OISEAUX to
                    listOf(
                        "Pájaros que vuelan con dos alas cada uno. Normal.",
                        "Pájaros, alas, cielo: todo en orden.",
                    ),
                PropKind.MAISON to
                    listOf(
                        "Una casa, la puerta abajo, el tejado arriba. Perfecto.",
                        "Esta casa está muy bien construida. Nada que objetar.",
                    ),
                PropKind.ARBRE to
                    listOf(
                        "Un mango con sus mangos. Todo normal.",
                        "Raíces abajo, mangos arriba: este árbol está bien.",
                    ),
                PropKind.PALMIER to
                    listOf(
                        "Una palmera, cocos redondos. Normal.",
                        "Esta palmera está estupenda.",
                    ),
                PropKind.HORLOGE to
                    listOf(
                        "Doce horas en la esfera, como debe ser.",
                        "Un reloj bien redondo y en hora. Nada desentona… bueno, sí: da las campanadas.",
                    ),
                PropKind.LAMPADAIRE to
                    listOf(
                        "La lámpara está arriba del poste. Normal.",
                        "Una farola de lo más corriente.",
                    ),
                PropKind.DRAPEAU to
                    listOf(
                        "Una bandera que ondea al viento, con el mástil bien plantado.",
                        "Esta bandera está en regla.",
                    ),
                PropKind.VILLAGEOIS to
                    listOf(
                        "Dos brazos, dos piernas, la sombra en su sitio. ¡Normal!",
                        "Esta persona está estupendamente, gracias por preguntar.",
                    ),
                PropKind.CHEVRE to
                    listOf(
                        "Una cabra de cuatro patas. Se lo come todo, pero es normal.",
                        "Esta cabra es perfectamente normal. Testaruda, pero normal.",
                    ),
                PropKind.POULE to
                    listOf(
                        "Una gallina, dos patas. Nada raro.",
                        "Esta gallina picotea con normalidad.",
                    ),
                PropKind.MOTO to
                    listOf(
                        "Una moto, dos ruedas redondas. Normal.",
                        "Este mototaxi espera a sus clientes, todo en orden.",
                    ),
                PropKind.JARRE to
                    listOf(
                        "Una tinaja de agua bien fresquita. Normal.",
                        "Esta tinaja mantiene el agua fresca, como debe ser.",
                    ),
                PropKind.ETAL to
                    listOf(
                        "Un puesto de tomates bien redondos y bien apilados.",
                        "La vendedora ha hecho un montón precioso. Nada que objetar.",
                    ),
                PropKind.BALLON to
                    listOf(
                        "Un balón bien redondo. Normal.",
                        "Este balón espera el partido. Todo en orden.",
                    ),
                PropKind.PIROGUE to
                    listOf(
                        "Una piragua en el agua, un remo. Normal.",
                        "Este piragüista rema como es debido.",
                    ),
            ),
        quirks =
            mapOf(
                Quirk.MAISON_CHEVRE_SUR_LE_TOIT to
                    "¿Una cabra en el tejado? Raro, pero cierto: ¡las cabras trepan por todas partes!",
                Quirk.VILLAGEOIS_PILE_SUR_LA_TETE to
                    "¿Una pila enorme sobre la cabeza? Raro, pero cierto: hay quien logra equilibrios increíbles.",
                Quirk.MOTO_CHARGEMENT_GEANT to
                    "¿Una moto cargada hasta el cielo? Raro, pero cierto: todos hemos visto pasar alguna.",
                Quirk.POULE_SUR_LA_JARRE to
                    "¿Una gallina subida a la tinaja? Raro, pero cierto: vigila su barrio.",
            ),
    )
