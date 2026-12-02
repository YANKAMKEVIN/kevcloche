package dev.kevin.kevcloche.domain.text.voice

import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quirk

/** La voix de Jaco en portugais. */
internal val PORTUGUESE: Voice =
    Voice(
        oddities =
            mapOf(
                Oddity.NUAGE_CARRE to
                    odd(
                        "A nuvem quadrada",
                        "Olha a forma das nuvens: uma nuvem é toda redondinha e fofinha.",
                        "Uma nuvem quadrada! Foi o vento que a guardou numa caixa?",
                        "Uma nuvem com cantos: deve ter passado pela carpintaria.",
                    ),
                Oddity.NUAGE_PLUIE_MONTANTE to
                    odd(
                        "A chuva que sobe",
                        "Olha para onde vai a chuva: ela cai sempre em direção ao chão.",
                        "Chuva que volta para o céu? Esqueceu-se das chaves lá em cima.",
                        "A chuva cai para cima: a nuvem quer o troco de volta.",
                    ),
                Oddity.OISEAUX_POISSONS to
                    odd(
                        "Os peixes voadores",
                        "Olha bem o que voa dentro da lupa: tem asas?",
                        "Peixes em voo, bem alinhados em V. Os pássaros vão morrer de inveja!",
                        "Peixes que voam por cima dos telhados? Falharam o rio por um triz.",
                    ),
                Oddity.OISEAUX_TROIS_AILES to
                    odd(
                        "O pássaro de três asas",
                        "Conta as asas de cada pássaro dentro da lupa.",
                        "Três asas! Uma para voar, uma para travar e uma de reserva.",
                        "Este pássaro tem uma asa a mais: não para de dar voltas desde manhã.",
                    ),
                Oddity.MAISON_PORTE_AU_TOIT to
                    odd(
                        "A porta no telhado",
                        "Olha por onde se entra nas casas.",
                        "Uma porta no telhado! Para entrar em casa, primeiro é preciso aprender a voar.",
                        "A porta está no telhado: o carteiro pediu demissão.",
                    ),
                Oddity.MAISON_TOIT_RENVERSE to
                    odd(
                        "O telhado ao contrário",
                        "Olha para os telhados: em que é que se apoiam?",
                        "Um telhado ao contrário! Ótimo para recolher a chuva… na sala.",
                        "O telhado está apoiado na ponta: o pedreiro leu a planta ao contrário.",
                    ),
                Oddity.ARBRE_POISSON to
                    odd(
                        "O peixe na árvore",
                        "Olha o que está pendurado nos ramos.",
                        "Um peixe na mangueira! Errou o caminho do rio, com certeza.",
                        "Um peixe pendurado num ramo? A pesca deste ano está mesmo estranha.",
                    ),
                Oddity.ARBRE_RENVERSE to
                    odd(
                        "A árvore de pernas para o ar",
                        "Olha onde estão as raízes e onde estão as folhas.",
                        "Raízes no ar, folhas no chão: esta árvore resolveu fazer acrobacias!",
                        "Uma árvore de cabeça para baixo: procura as mangas debaixo da terra.",
                    ),
                Oddity.ARBRE_MANGUES_CARREES to
                    odd(
                        "As mangas quadradas",
                        "Olha a forma dos frutos na árvore.",
                        "Mangas quadradas! Mais fáceis de arrumar, mas impossíveis de crescer.",
                        "Mangas em cubinhos: esta mangueira acha que é uma fábrica.",
                    ),
                Oddity.PALMIER_COCOS_CARRES to
                    odd(
                        "Os cocos quadrados",
                        "Olha a forma dos cocos.",
                        "Cocos quadrados: boa sorte para fazê-los rolar!",
                        "Cocos em cubinhos! A palmeira quis ser moderna.",
                    ),
                Oddity.PALMIER_OMBRE to
                    odd(
                        "A sombra da palmeira",
                        "Encontra o sol e depois vê para que lado vão as sombras.",
                        "A sombra da palmeira vai em direção ao sol! Queria um bronzeado.",
                        "Uma sombra do lado do sol: impossível, as sombras fogem sempre da luz.",
                    ),
                Oddity.HORLOGE_TREIZE to
                    odd(
                        "O relógio de treze horas",
                        "Conta os traços do mostrador: um relógio tem doze.",
                        "Treze horas no relógio! Mais uma hora para a sesta.",
                        "Um mostrador com treze traços: o relojoeiro não sabia contar.",
                    ),
                Oddity.HORLOGE_MOLLE to
                    odd(
                        "O relógio mole",
                        "Olha a forma do mostrador: um mostrador é bem redondo e bem duro.",
                        "Um relógio que derrete como manteiga! Está calor, mas também não é para tanto.",
                        "O mostrador escorre do poste: as horas amoleceram.",
                    ),
                Oddity.LAMPADAIRE_AMPOULE_EN_BAS to
                    odd(
                        "A lâmpada no fundo",
                        "Olha onde está a lâmpada no poste.",
                        "A lâmpada está no fundo do poste: ilumina lindamente… os dedos dos pés.",
                        "Um poste de luz que ilumina o chão de perto: as formigas agradecem.",
                    ),
                Oddity.LAMPADAIRE_OMBRE to
                    odd(
                        "A sombra do poste de luz",
                        "Encontra o sol e depois vê para que lado vão as sombras.",
                        "A sombra do poste vai em direção ao sol: enganou-se na rua.",
                        "Esta sombra olha o sol de frente: nenhuma sombra se atreve a isso.",
                    ),
                Oddity.DRAPEAU_MAT_FLOTTANT to
                    odd(
                        "O mastro que flutua",
                        "Olha o pé do mastro: toca no chão?",
                        "O mastro flutua acima do chão! Já não tem os pés na terra.",
                        "Uma bandeira que esvoaça, tudo bem. Mas o mastro todo com ela? Não!",
                    ),
                Oddity.DRAPEAU_OMBRE to
                    odd(
                        "A sombra da bandeira",
                        "Encontra o sol e depois vê para que lado vão as sombras.",
                        "A sombra da bandeira corre para o sol: perdeu o norte.",
                        "Uma sombra virada para a luz: esta bandeira não joga limpo.",
                    ),
                Oddity.VILLAGEOIS_TROIS_BRAS to
                    odd(
                        "O aceno de três braços",
                        "Conta os braços de cada pessoa.",
                        "Três braços! Seria útil para carregar as compras, mas não.",
                        "Um terceiro braço para segurar o telefone? Ainda não foi inventado.",
                    ),
                Oddity.VILLAGEOIS_OMBRE to
                    odd(
                        "A sombra do passante",
                        "Encontra o sol e depois vê para que lado vão as sombras.",
                        "A sombra dele vai em direção ao sol! Quer sair sem ele.",
                        "A sombra está do lado errado: deu meia-volta sozinha.",
                    ),
                Oddity.CHEVRE_CINQ_PATTES to
                    odd(
                        "A cabra de cinco patas",
                        "Conta as patas dos animais: uma cabra tem quatro.",
                        "Cinco patas! Esta cabra traz uma de reserva.",
                        "Uma cabra de cinco patas: corre depressa, mas conta mal.",
                    ),
                Oddity.CHEVRE_OMBRE to
                    odd(
                        "A sombra da cabra",
                        "Encontra o sol e depois vê para que lado vão as sombras.",
                        "A sombra da cabra pasta do lado do sol. Impossível!",
                        "Esta sombra seguiu outra cabra: está do lado errado.",
                    ),
                Oddity.POULE_QUATRE_PATTES to
                    odd(
                        "A galinha de quatro patas",
                        "Conta as patas dos animais: uma galinha tem duas.",
                        "Uma galinha de quatro patas! Acha que é uma cabra.",
                        "Quatro patas numa galinha: duas a mais, mesmo para correr atrás do milho.",
                    ),
                Oddity.POULE_OEUF_CARRE to
                    odd(
                        "O ovo quadrado",
                        "Olha a forma dos ovos.",
                        "Um ovo quadrado! Coitada da galinha.",
                        "Um ovo em forma de cubo: ótimo para não rolar, mas impossível.",
                    ),
                Oddity.MOTO_ROUES_CARREES to
                    odd(
                        "As rodas quadradas",
                        "Olha a forma das rodas.",
                        "Rodas quadradas! O mototáxi vai sacudir os clientes.",
                        "Uma moto de rodas quadradas: bum, bum, bum até ao mercado.",
                    ),
                Oddity.MOTO_OMBRE to
                    odd(
                        "A sombra da moto",
                        "Encontra o sol e depois vê para que lado vão as sombras.",
                        "A sombra da moto segue para o sol: avançou o sinal vermelho.",
                        "Esta sombra está estacionada do lado errado. Multa!",
                    ),
                Oddity.JARRE_EAU_MONTANTE to
                    odd(
                        "A água que sobe",
                        "Olha para que lado corre a água.",
                        "A água sai do pote para cima! Tem medo do chão.",
                        "Um jato de água que trepa sozinho: o pote engoliu um foguete.",
                    ),
                Oddity.ETAL_PYRAMIDE_SUR_POINTE to
                    odd(
                        "A pirâmide na ponta",
                        "Olha como se aguentam os montes de fruta.",
                        "A pirâmide de tomates está em equilíbrio na ponta! A vendedora é mágica.",
                        "Tomates equilibrados em cima de um só: impossível, nem no mercado.",
                    ),
                Oddity.ETAL_TOMATES_CARREES to
                    odd(
                        "Os tomates quadrados",
                        "Olha a forma dos tomates.",
                        "Tomates quadrados! Para o molho, tanto faz. Para a natureza, não.",
                        "Tomates em cubinhos: já nasceram cortados.",
                    ),
                Oddity.BALLON_CARRE to
                    odd(
                        "A bola quadrada",
                        "Olha a forma da bola.",
                        "Uma bola quadrada! Boa sorte com as fintas.",
                        "Uma bola em forma de cubo: ela não rola, e o adversário agradece.",
                    ),
                Oddity.PIROGUE_VOLANTE to
                    odd(
                        "A piroga voadora",
                        "Vê se a piroga toca mesmo na água.",
                        "A piroga flutua acima da água! Tem medo de se molhar.",
                        "Uma piroga no ar: o barqueiro escolheu a opção avião.",
                    ),
                Oddity.PIROGUE_PAGAIE_FOURCHETTE to
                    odd(
                        "O remo-garfo",
                        "Olha com o que é que ele rema.",
                        "Ele rema com um garfo gigante! Pesca e come ao mesmo tempo.",
                        "Um garfo como remo: a piroga não anda, mas o jantar está servido.",
                    ),
            ),
        normal =
            mapOf(
                PropKind.NUAGE to
                    listOf(
                        "Uma nuvem bem redonda de passeio. Nada a assinalar.",
                        "Esta nuvem é do mais normal que há.",
                    ),
                PropKind.OISEAUX to
                    listOf(
                        "Pássaros que voam com duas asas cada um. Normal.",
                        "Pássaros, asas, céu: está tudo bem.",
                    ),
                PropKind.MAISON to
                    listOf(
                        "Uma casa, a porta em baixo, o telhado em cima. Perfeito.",
                        "Esta casa está muito bem construída. Nada a dizer.",
                    ),
                PropKind.ARBRE to
                    listOf(
                        "Uma mangueira com mangas. Tudo normal.",
                        "Raízes em baixo, mangas em cima: esta mangueira está ótima.",
                    ),
                PropKind.PALMIER to
                    listOf(
                        "Uma palmeira, cocos redondos. Normal.",
                        "Esta palmeira está de ótima saúde.",
                    ),
                PropKind.HORLOGE to
                    listOf(
                        "Doze horas no mostrador, como deve ser.",
                        "Um relógio bem redondo e certinho. Nada destoa… bem, ele toca.",
                    ),
                PropKind.LAMPADAIRE to
                    listOf(
                        "A lâmpada está no alto do poste. Normal.",
                        "Um poste de luz perfeitamente comum.",
                    ),
                PropKind.DRAPEAU to
                    listOf(
                        "Uma bandeira ao vento, com o mastro bem assente.",
                        "Esta bandeira está em ordem.",
                    ),
                PropKind.VILLAGEOIS to
                    listOf(
                        "Dois braços, duas pernas, a sombra no lugar certo. Normal!",
                        "Esta pessoa está ótima, obrigada por perguntar.",
                    ),
                PropKind.CHEVRE to
                    listOf(
                        "Uma cabra de quatro patas. Come tudo, mas é normal.",
                        "Esta cabra é perfeitamente normal. Teimosa, mas normal.",
                    ),
                PropKind.POULE to
                    listOf(
                        "Uma galinha, duas patas. Nada de estranho.",
                        "Esta galinha procura grãos, como sempre.",
                    ),
                PropKind.MOTO to
                    listOf(
                        "Uma moto, duas rodas redondas. Normal.",
                        "Este mototáxi espera os clientes, está tudo bem.",
                    ),
                PropKind.JARRE to
                    listOf(
                        "Um pote de água bem fresquinha. Normal.",
                        "Este pote guarda a água fresca, como deve ser.",
                    ),
                PropKind.ETAL to
                    listOf(
                        "Uma banca de tomates bem redondos e bem empilhados.",
                        "A vendedora fez um monte bonito. Nada a dizer.",
                    ),
                PropKind.BALLON to
                    listOf(
                        "Uma bola bem redonda. Normal.",
                        "Esta bola aguarda o jogo. Tudo bem.",
                    ),
                PropKind.PIROGUE to
                    listOf(
                        "Uma piroga na água, um remo. Normal.",
                        "Este barqueiro rema como deve ser.",
                    ),
            ),
        quirks =
            mapOf(
                Quirk.MAISON_CHEVRE_SUR_LE_TOIT to
                    "Uma cabra no telhado? Estranho, mas verdade: as cabras sobem a todo o lado!",
                Quirk.VILLAGEOIS_PILE_SUR_LA_TETE to
                    "Uma pilha enorme na cabeça? Estranho, mas verdade: há quem faça maravilhas de equilíbrio.",
                Quirk.MOTO_CHARGEMENT_GEANT to
                    "Uma moto carregada até ao céu? Estranho, mas verdade: todos já vimos uma passar.",
                Quirk.POULE_SUR_LA_JARRE to
                    "Uma galinha empoleirada no pote? Estranho, mas verdade: ela vigia o bairro.",
            ),
    )
