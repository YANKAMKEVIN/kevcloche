package dev.kevin.kevcloche.domain.text.voice

import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quirk

/** La voix de Jaco en mandarin simplifié. */
internal val MANDARIN: Voice =
    Voice(
        oddities =
            mapOf(
                Oddity.NUAGE_CARRE to
                    odd(
                        "方块云",
                        "看看云的形状：云朵都是圆圆的、软软的。",
                        "方形的云！难道是风把它装进纸箱了？",
                        "带棱角的云：它肯定去木匠铺里走了一趟。",
                    ),
                Oddity.NUAGE_PLUIE_MONTANTE to
                    odd(
                        "倒着下的雨",
                        "看看雨往哪儿去：雨总是往地上落的。",
                        "雨又飞回天上？它把钥匙落在上面了。",
                        "雨往上掉：云朵在找零钱呢。",
                    ),
                Oddity.OISEAUX_POISSONS to
                    odd(
                        "会飞的鱼",
                        "仔细看看放大镜里飞的东西：它们有翅膀吗？",
                        "一群鱼排成“人”字形在天上飞。鸟儿们要嫉妒死了！",
                        "鱼在屋顶上飞？差一点就游到河里了。",
                    ),
                Oddity.OISEAUX_TROIS_AILES to
                    odd(
                        "三只翅膀的鸟",
                        "数一数放大镜里每只鸟的翅膀。",
                        "三只翅膀！一只飞，一只刹车，还有一只备用。",
                        "这只鸟多了一只翅膀：从早上到现在一直在原地打转。",
                    ),
                Oddity.MAISON_PORTE_AU_TOIT to
                    odd(
                        "屋顶上的门",
                        "看看大家是从哪儿进屋的。",
                        "门开在屋顶上！想回家，得先学会飞。",
                        "门在屋顶上：邮递员都辞职了。",
                    ),
                Oddity.MAISON_TOIT_RENVERSE to
                    odd(
                        "倒过来的屋顶",
                        "看看屋顶：它们是靠什么撑着的？",
                        "屋顶倒过来了！接雨水倒是方便……直接接进客厅。",
                        "屋顶尖朝下立着：泥瓦匠把图纸看反了。",
                    ),
                Oddity.ARBRE_POISSON to
                    odd(
                        "树上的鱼",
                        "看看树枝上挂着什么。",
                        "芒果树上有条鱼！它肯定是坐过站，没在河边下车。",
                        "树枝上挂着一条鱼？今年的渔获可真奇怪。",
                    ),
                Oddity.ARBRE_RENVERSE to
                    odd(
                        "倒立的树",
                        "看看哪儿是树根，哪儿是树叶。",
                        "树根朝天，叶子着地：这棵树在练倒立！",
                        "一棵头朝下的树：它在地底下找芒果呢。",
                    ),
                Oddity.ARBRE_MANGUES_CARREES to
                    odd(
                        "方芒果",
                        "看看树上果子的形状。",
                        "方形的芒果！好放是好放，可树上根本长不出来。",
                        "芒果变成了方块：这棵树以为自己是工厂。",
                    ),
                Oddity.PALMIER_COCOS_CARRES to
                    odd(
                        "方椰子",
                        "看看椰子的形状。",
                        "方形的椰子：想让它滚起来？祝你好运！",
                        "方块椰子！这棵椰子树想赶时髦。",
                    ),
                Oddity.PALMIER_OMBRE to
                    odd(
                        "椰子树的影子",
                        "先找到太阳，再看影子朝哪边。",
                        "椰子树的影子朝着太阳！它想晒个日光浴。",
                        "影子在太阳那一边：不可能，影子总是躲着光的。",
                    ),
                Oddity.HORLOGE_TREIZE to
                    odd(
                        "十三点的钟",
                        "数一数钟面上的刻度：钟应该有十二个。",
                        "钟面上有十三个钟点！多一小时睡午觉。",
                        "钟面有十三道刻度：钟表匠数数不太行。",
                    ),
                Oddity.HORLOGE_MOLLE to
                    odd(
                        "软钟",
                        "看看钟面的形状：钟面应该又圆又硬。",
                        "钟像黄油一样化掉了！天是热，可也不至于吧。",
                        "钟面从柱子上流下来了：时间都变软了。",
                    ),
                Oddity.LAMPADAIRE_AMPOULE_EN_BAS to
                    odd(
                        "底下的灯泡",
                        "看看灯在柱子的什么位置。",
                        "灯泡装在柱子底下：照得可清楚了……照脚趾头。",
                        "路灯贴着地面照：蚂蚁们连声道谢。",
                    ),
                Oddity.LAMPADAIRE_OMBRE to
                    odd(
                        "路灯的影子",
                        "先找到太阳，再看影子朝哪边。",
                        "灯柱的影子朝太阳走去：它拐错路口了。",
                        "这个影子直勾勾地盯着太阳：没有哪个影子敢这样。",
                    ),
                Oddity.DRAPEAU_MAT_FLOTTANT to
                    odd(
                        "飘起来的旗杆",
                        "看看旗杆底部：它碰到地面了吗？",
                        "旗杆悬在半空中！真是脚不沾地。",
                        "旗子飘起来，没问题。可整根旗杆也跟着飘？不行！",
                    ),
                Oddity.DRAPEAU_OMBRE to
                    odd(
                        "旗子的影子",
                        "先找到太阳，再看影子朝哪边。",
                        "旗子的影子冲向太阳：它迷路了。",
                        "影子朝着光：这面旗子在耍赖。",
                    ),
                Oddity.VILLAGEOIS_TROIS_BRAS to
                    odd(
                        "三只手打招呼",
                        "数一数每个人有几只胳膊。",
                        "三只胳膊！拎菜倒是方便，可是不行。",
                        "第三只手专门拿手机？还没发明出来呢。",
                    ),
                Oddity.VILLAGEOIS_OMBRE to
                    odd(
                        "路人的影子",
                        "先找到太阳，再看影子朝哪边。",
                        "他的影子朝太阳走去！想甩下主人自己出门。",
                        "影子在错的那一边：它自己掉头了。",
                    ),
                Oddity.CHEVRE_CINQ_PATTES to
                    odd(
                        "五条腿的山羊",
                        "数一数动物的腿：山羊有四条。",
                        "五条腿！这只山羊还带了条备胎。",
                        "五条腿的山羊：跑得快，可数学不好。",
                    ),
                Oddity.CHEVRE_OMBRE to
                    odd(
                        "山羊的影子",
                        "先找到太阳，再看影子朝哪边。",
                        "山羊的影子跑到太阳那边吃草了。不可能！",
                        "这个影子跟错了山羊：它在错的那一边。",
                    ),
                Oddity.POULE_QUATRE_PATTES to
                    odd(
                        "四条腿的母鸡",
                        "数一数动物的腿：母鸡有两条。",
                        "四条腿的母鸡！它以为自己是山羊。",
                        "母鸡长四条腿：多了两条，追谷粒也用不着。",
                    ),
                Oddity.POULE_OEUF_CARRE to
                    odd(
                        "方鸡蛋",
                        "看看鸡蛋的形状。",
                        "方形的鸡蛋！可怜的母鸡，太辛苦了。",
                        "方块鸡蛋：倒是不会滚走，可这不可能。",
                    ),
                Oddity.MOTO_ROUES_CARREES to
                    odd(
                        "方轮子",
                        "看看轮子的形状。",
                        "方形的轮子！摩的乘客要被颠散架了。",
                        "方轮子摩托车：咚、咚、咚，一路颠到集市。",
                    ),
                Oddity.MOTO_OMBRE to
                    odd(
                        "摩托车的影子",
                        "先找到太阳，再看影子朝哪边。",
                        "摩托车的影子朝太阳开去：它闯红灯了。",
                        "这个影子停错了边。罚款！",
                    ),
                Oddity.JARRE_EAU_MONTANTE to
                    odd(
                        "往上流的水",
                        "看看水往哪个方向流。",
                        "水从陶罐里往上冒！它怕碰到地面。",
                        "一股水柱自己往上爬：陶罐吞了个火箭。",
                    ),
                Oddity.ETAL_PYRAMIDE_SUR_POINTE to
                    odd(
                        "尖朝下的金字塔",
                        "看看水果堆是怎么立住的。",
                        "番茄金字塔尖朝下立着！摊主是魔术师吧。",
                        "一堆番茄全靠一个撑着：不可能，集市上也不行。",
                    ),
                Oddity.ETAL_TOMATES_CARREES to
                    odd(
                        "方番茄",
                        "看看番茄的形状。",
                        "方形的番茄！做酱倒无所谓，大自然可不答应。",
                        "方块番茄：一生下来就切好了。",
                    ),
                Oddity.BALLON_CARRE to
                    odd(
                        "方足球",
                        "看看球的形状。",
                        "方形的足球！盘带就祝你好运吧。",
                        "方块足球：守门员乐坏了，它根本滚不动。",
                    ),
                Oddity.PIROGUE_VOLANTE to
                    odd(
                        "会飞的独木舟",
                        "看看独木舟有没有贴着水面。",
                        "独木舟浮在水面上方！它怕弄湿自己。",
                        "独木舟飞上天：船夫选了航空服务。",
                    ),
                Oddity.PIROGUE_PAGAIE_FOURCHETTE to
                    odd(
                        "叉子桨",
                        "看看他用什么划船。",
                        "他拿一把大叉子划船！边钓鱼边吃饭。",
                        "用叉子当桨：船不走，晚饭倒是好了。",
                    ),
            ),
        normal =
            mapOf(
                PropKind.NUAGE to
                    listOf(
                        "一朵圆圆的云在散步。没什么异常。",
                        "这朵云再正常不过了。",
                    ),
                PropKind.OISEAUX to
                    listOf(
                        "鸟儿在飞，每只都有两只翅膀。正常。",
                        "鸟、翅膀、天空：一切都好。",
                    ),
                PropKind.MAISON to
                    listOf(
                        "一座房子，门在下面，屋顶在上面。完美。",
                        "这座房子盖得很结实。没什么可挑的。",
                    ),
                PropKind.ARBRE to
                    listOf(
                        "一棵结着芒果的芒果树。一切正常。",
                        "根在下面，芒果在上面：这棵树好好的。",
                    ),
                PropKind.PALMIER to
                    listOf(
                        "一棵椰子树，椰子圆圆的。正常。",
                        "这棵椰子树长得好极了。",
                    ),
                PropKind.HORLOGE to
                    listOf(
                        "钟面上有十二个钟点，没错。",
                        "一座圆圆的钟，走得很准。没什么不对劲……除了它会敲响。",
                    ),
                PropKind.LAMPADAIRE to
                    listOf(
                        "灯在柱子顶上。正常。",
                        "一盏再普通不过的路灯。",
                    ),
                PropKind.DRAPEAU to
                    listOf(
                        "旗子迎风飘扬，旗杆插得稳稳的。",
                        "这面旗子没问题。",
                    ),
                PropKind.VILLAGEOIS to
                    listOf(
                        "两只胳膊，两条腿，影子也在对的位置。正常！",
                        "这个人好得很，谢谢关心。",
                    ),
                PropKind.CHEVRE to
                    listOf(
                        "一只四条腿的山羊。它什么都吃，但这很正常。",
                        "这只山羊完全正常。就是有点倔。",
                    ),
                PropKind.POULE to
                    listOf(
                        "一只母鸡，两条腿。没什么奇怪的。",
                        "这只母鸡在正常地啄食。",
                    ),
                PropKind.MOTO to
                    listOf(
                        "一辆摩托车，两个圆轮子。正常。",
                        "这辆摩的在等客人，一切都好。",
                    ),
                PropKind.JARRE to
                    listOf(
                        "一罐清凉的水。正常。",
                        "这个陶罐把水保存得凉凉的，本来就该这样。",
                    ),
                PropKind.ETAL to
                    listOf(
                        "一个番茄摊，番茄圆圆的，摞得整整齐齐。",
                        "摊主堆了个漂亮的番茄堆。没什么可挑的。",
                    ),
                PropKind.BALLON to
                    listOf(
                        "一个圆圆的足球。正常。",
                        "这个球在等比赛开始。一切都好。",
                    ),
                PropKind.PIROGUE to
                    listOf(
                        "水上一条独木舟，一支桨。正常。",
                        "这位船夫划得正好。",
                    ),
            ),
        quirks =
            mapOf(
                Quirk.MAISON_CHEVRE_SUR_LE_TOIT to
                    "屋顶上有只山羊？奇怪，但这是真的：山羊哪儿都能爬上去！",
                Quirk.VILLAGEOIS_PILE_SUR_LA_TETE to
                    "头顶一大摞东西？奇怪，但这是真的：有些人的平衡本领简直神了。",
                Quirk.MOTO_CHARGEMENT_GEANT to
                    "摩托车货物堆得比天还高？奇怪，但这是真的：大家都见过这样的车开过去。",
                Quirk.POULE_SUR_LA_JARRE to
                    "母鸡站在陶罐上？奇怪，但这是真的：它在巡视自己的地盘。",
            ),
    )
