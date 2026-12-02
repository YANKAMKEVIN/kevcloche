package dev.kevin.kevcloche.domain.text.voice

import dev.kevin.kevcloche.domain.model.Oddity
import dev.kevin.kevcloche.domain.model.PropKind
import dev.kevin.kevcloche.domain.model.Quirk

/** La voix de Jaco en indonésien. */
internal val INDONESIAN: Voice =
    Voice(
        oddities =
            mapOf(
                Oddity.NUAGE_CARRE to
                    odd(
                        "Awan kotak",
                        "Lihat bentuk awan-awannya: awan itu bulat dan empuk.",
                        "Awan kotak! Apa angin memasukkannya ke dalam kardus?",
                        "Awan bersudut: pasti habis mampir ke tukang kayu.",
                    ),
                Oddity.NUAGE_PLUIE_MONTANTE to
                    odd(
                        "Hujan yang naik",
                        "Lihat ke mana hujan pergi: hujan selalu jatuh ke tanah.",
                        "Hujan naik lagi ke langit? Kuncinya ketinggalan di atas.",
                        "Hujan jatuh ke atas: awannya minta kembalian.",
                    ),
                Oddity.OISEAUX_POISSONS to
                    odd(
                        "Ikan terbang",
                        "Perhatikan apa yang terbang di dalam kaca pembesar: punya sayap tidak?",
                        "Ikan terbang rapi membentuk huruf V. Burung-burung pasti iri!",
                        "Ikan terbang di atas atap? Sungainya kelewatan sedikit.",
                    ),
                Oddity.OISEAUX_TROIS_AILES to
                    odd(
                        "Burung bersayap tiga",
                        "Hitung sayap setiap burung di dalam kaca pembesar.",
                        "Tiga sayap! Satu untuk terbang, satu untuk mengerem, satu cadangan.",
                        "Burung ini kelebihan satu sayap: dari pagi cuma berputar-putar.",
                    ),
                Oddity.MAISON_PORTE_AU_TOIT to
                    odd(
                        "Pintu di atap",
                        "Lihat dari mana orang masuk ke rumah.",
                        "Pintu di atap! Mau pulang, harus belajar terbang dulu.",
                        "Pintunya di atap: tukang pos sampai berhenti kerja.",
                    ),
                Oddity.MAISON_TOIT_RENVERSE to
                    odd(
                        "Atap terbalik",
                        "Lihat atap-atapnya: bertumpu pada apa?",
                        "Atap terbalik! Praktis untuk menampung hujan… di ruang tamu.",
                        "Atapnya berdiri di ujung: tukang bangunannya membaca denah terbalik.",
                    ),
                Oddity.ARBRE_POISSON to
                    odd(
                        "Ikan di pohon",
                        "Lihat apa yang tergantung di dahan.",
                        "Ada ikan di pohon mangga! Pasti kebablasan dari halte sungai.",
                        "Ikan tergantung di dahan? Musim mancing tahun ini aneh sekali.",
                    ),
                Oddity.ARBRE_RENVERSE to
                    odd(
                        "Pohon jungkir balik",
                        "Lihat di mana akarnya dan di mana daunnya.",
                        "Akar di udara, daun di tanah: pohon ini sedang bersalto!",
                        "Pohon terbalik: dia mencari mangganya di dalam tanah.",
                    ),
                Oddity.ARBRE_MANGUES_CARREES to
                    odd(
                        "Mangga kotak",
                        "Lihat bentuk buah di pohon.",
                        "Mangga kotak! Gampang disusun, tapi mustahil tumbuh begitu.",
                        "Mangga kubus: pohon ini mengira dirinya pabrik.",
                    ),
                Oddity.PALMIER_COCOS_CARRES to
                    odd(
                        "Kelapa kotak",
                        "Lihat bentuk buah kelapanya.",
                        "Kelapa kotak: selamat mencoba menggelindingkannya!",
                        "Kelapa kubus! Pohonnya ingin tampil modern.",
                    ),
                Oddity.PALMIER_OMBRE to
                    odd(
                        "Bayangan pohon kelapa",
                        "Cari mataharinya, lalu lihat ke arah mana bayangan jatuh.",
                        "Bayangan pohon kelapa mengarah ke matahari! Dia mau berjemur.",
                        "Bayangan di sisi matahari: mustahil, bayangan selalu menjauhi cahaya.",
                    ),
                Oddity.HORLOGE_TREIZE to
                    odd(
                        "Jam tiga belas",
                        "Hitung garis di muka jam: jam punya dua belas.",
                        "Tiga belas jam di muka jam! Ada satu jam tambahan untuk tidur siang.",
                        "Muka jam bergaris tiga belas: pembuat jamnya salah hitung.",
                    ),
                Oddity.HORLOGE_MOLLE to
                    odd(
                        "Jam meleleh",
                        "Lihat bentuk muka jamnya: muka jam itu bulat dan keras.",
                        "Jam yang meleleh seperti mentega! Memang panas, tapi masa sampai begitu.",
                        "Muka jamnya meleleh dari tiang: waktunya jadi lembek.",
                    ),
                Oddity.LAMPADAIRE_AMPOULE_EN_BAS to
                    odd(
                        "Bohlam di bawah",
                        "Lihat di mana lampu berada di tiangnya.",
                        "Bohlamnya di bawah tiang: terang sekali… untuk jari kaki.",
                        "Lampu jalan yang menyinari tanah dari dekat: semut-semut bilang terima kasih.",
                    ),
                Oddity.LAMPADAIRE_OMBRE to
                    odd(
                        "Bayangan lampu jalan",
                        "Cari mataharinya, lalu lihat ke arah mana bayangan jatuh.",
                        "Bayangan tiang menuju matahari: dia salah belok.",
                        "Bayangan ini menatap matahari: tidak ada bayangan yang berani begitu.",
                    ),
                Oddity.DRAPEAU_MAT_FLOTTANT to
                    odd(
                        "Tiang bendera melayang",
                        "Lihat kaki tiangnya: menyentuh tanah tidak?",
                        "Tiang benderanya melayang di atas tanah! Sudah tidak menginjak bumi.",
                        "Bendera berkibar, oke. Tapi tiangnya ikut terbang? Tidak!",
                    ),
                Oddity.DRAPEAU_OMBRE to
                    odd(
                        "Bayangan bendera",
                        "Cari mataharinya, lalu lihat ke arah mana bayangan jatuh.",
                        "Bayangan bendera melesat ke matahari: dia kehilangan arah.",
                        "Bayangan yang menghadap cahaya: bendera ini curang.",
                    ),
                Oddity.VILLAGEOIS_TROIS_BRAS to
                    odd(
                        "Lambaian tiga tangan",
                        "Hitung tangan setiap orang.",
                        "Tiga tangan! Praktis untuk bawa belanjaan, tapi tidak mungkin.",
                        "Tangan ketiga untuk pegang HP? Belum ditemukan.",
                    ),
                Oddity.VILLAGEOIS_OMBRE to
                    odd(
                        "Bayangan si pejalan kaki",
                        "Cari mataharinya, lalu lihat ke arah mana bayangan jatuh.",
                        "Bayangannya menuju matahari! Dia mau jalan-jalan sendiri.",
                        "Bayangannya di sisi yang salah: dia putar balik sendiri.",
                    ),
                Oddity.CHEVRE_CINQ_PATTES to
                    odd(
                        "Kambing berkaki lima",
                        "Hitung kaki hewan-hewannya: kambing punya empat.",
                        "Lima kaki! Kambing ini bawa kaki cadangan.",
                        "Kambing berkaki lima: larinya cepat, tapi hitungannya payah.",
                    ),
                Oddity.CHEVRE_OMBRE to
                    odd(
                        "Bayangan kambing",
                        "Cari mataharinya, lalu lihat ke arah mana bayangan jatuh.",
                        "Bayangan kambing merumput di sisi matahari. Mustahil!",
                        "Bayangan ini ikut kambing lain: posisinya salah.",
                    ),
                Oddity.POULE_QUATRE_PATTES to
                    odd(
                        "Ayam berkaki empat",
                        "Hitung kaki hewan-hewannya: ayam punya dua.",
                        "Ayam berkaki empat! Dia mengira dirinya kambing.",
                        "Empat kaki untuk seekor ayam: kelebihan dua, bahkan untuk mengejar jagung.",
                    ),
                Oddity.POULE_OEUF_CARRE to
                    odd(
                        "Telur kotak",
                        "Lihat bentuk telurnya.",
                        "Telur kotak! Kasihan sekali ayamnya.",
                        "Telur kubus: bagus supaya tidak menggelinding, tapi mustahil.",
                    ),
                Oddity.MOTO_ROUES_CARREES to
                    odd(
                        "Roda kotak",
                        "Lihat bentuk rodanya.",
                        "Roda kotak! Penumpang ojeknya bakal terguncang-guncang.",
                        "Motor beroda kotak: duk, duk, duk sampai ke pasar.",
                    ),
                Oddity.MOTO_OMBRE to
                    odd(
                        "Bayangan motor",
                        "Cari mataharinya, lalu lihat ke arah mana bayangan jatuh.",
                        "Bayangan motor melaju ke matahari: dia menerobos lampu merah.",
                        "Bayangan ini parkir di sisi yang salah. Kena tilang!",
                    ),
                Oddity.JARRE_EAU_MONTANTE to
                    odd(
                        "Air yang naik",
                        "Lihat ke arah mana airnya mengalir.",
                        "Airnya keluar dari tempayan ke atas! Dia takut sama tanah.",
                        "Semburan air yang memanjat sendiri: tempayannya menelan roket.",
                    ),
                Oddity.ETAL_PYRAMIDE_SUR_POINTE to
                    odd(
                        "Piramida di ujung",
                        "Lihat bagaimana tumpukan buahnya berdiri.",
                        "Piramida tomat berdiri di ujungnya! Pedagangnya pesulap.",
                        "Tumpukan tomat bertumpu pada satu buah: mustahil, bahkan di pasar.",
                    ),
                Oddity.ETAL_TOMATES_CARREES to
                    odd(
                        "Tomat kotak",
                        "Lihat bentuk tomatnya.",
                        "Tomat kotak! Untuk sambal sih tidak masalah. Untuk alam, masalah.",
                        "Tomat kubus: lahirnya sudah dipotong-potong.",
                    ),
                Oddity.BALLON_CARRE to
                    odd(
                        "Bola kotak",
                        "Lihat bentuk bolanya.",
                        "Bola kotak! Selamat menggiring bola.",
                        "Bola kubus: kipernya senang, bolanya tidak menggelinding.",
                    ),
                Oddity.PIROGUE_VOLANTE to
                    odd(
                        "Perahu terbang",
                        "Lihat apakah perahunya menyentuh air.",
                        "Perahunya melayang di atas air! Dia takut basah.",
                        "Perahu di udara: pendayungnya pilih jalur pesawat.",
                    ),
                Oddity.PIROGUE_PAGAIE_FOURCHETTE to
                    odd(
                        "Dayung garpu",
                        "Lihat dia mendayung pakai apa.",
                        "Dia mendayung pakai garpu raksasa! Sambil mancing, sambil makan.",
                        "Garpu jadi dayung: perahunya tidak maju, tapi makan malam sudah siap.",
                    ),
            ),
        normal =
            mapOf(
                PropKind.NUAGE to
                    listOf(
                        "Awan bulat yang sedang jalan-jalan. Tidak ada yang aneh.",
                        "Awan ini normal sekali.",
                    ),
                PropKind.OISEAUX to
                    listOf(
                        "Burung-burung terbang, masing-masing dua sayap. Normal.",
                        "Burung, sayap, langit: semuanya beres.",
                    ),
                PropKind.MAISON to
                    listOf(
                        "Rumah, pintu di bawah, atap di atas. Sempurna.",
                        "Rumah ini dibangun dengan sangat baik. Tidak ada yang salah.",
                    ),
                PropKind.ARBRE to
                    listOf(
                        "Pohon mangga dengan buah mangga. Semua normal.",
                        "Akar di bawah, mangga di atas: pohon ini baik-baik saja.",
                    ),
                PropKind.PALMIER to
                    listOf(
                        "Pohon kelapa, buahnya bulat. Normal.",
                        "Pohon kelapa ini sehat walafiat.",
                    ),
                PropKind.HORLOGE to
                    listOf(
                        "Dua belas jam di muka jam, sebagaimana mestinya.",
                        "Jam yang bulat dan tepat waktu. Tidak ada yang janggal… kecuali dentangnya.",
                    ),
                PropKind.LAMPADAIRE to
                    listOf(
                        "Lampunya di atas tiang. Normal.",
                        "Lampu jalan biasa saja.",
                    ),
                PropKind.DRAPEAU to
                    listOf(
                        "Bendera berkibar ditiup angin, tiangnya tertancap kuat.",
                        "Bendera ini tidak ada masalah.",
                    ),
                PropKind.VILLAGEOIS to
                    listOf(
                        "Dua tangan, dua kaki, bayangan di tempat yang benar. Normal!",
                        "Orang ini sehat-sehat saja, terima kasih.",
                    ),
                PropKind.CHEVRE to
                    listOf(
                        "Kambing berkaki empat. Dia makan apa saja, tapi itu normal.",
                        "Kambing ini normal sekali. Keras kepala, tapi normal.",
                    ),
                PropKind.POULE to
                    listOf(
                        "Seekor ayam, dua kaki. Tidak ada yang aneh.",
                        "Ayam ini mematuk-matuk seperti biasa.",
                    ),
                PropKind.MOTO to
                    listOf(
                        "Motor, dua roda bundar. Normal.",
                        "Ojek ini sedang menunggu penumpang, semuanya beres.",
                    ),
                PropKind.JARRE to
                    listOf(
                        "Tempayan berisi air yang sejuk. Normal.",
                        "Tempayan ini menjaga airnya tetap sejuk, sebagaimana mestinya.",
                    ),
                PropKind.ETAL to
                    listOf(
                        "Lapak tomat yang bulat-bulat dan tersusun rapi.",
                        "Pedagangnya membuat tumpukan yang cantik. Tidak ada yang salah.",
                    ),
                PropKind.BALLON to
                    listOf(
                        "Bola yang bulat. Normal.",
                        "Bola ini menunggu pertandingan. Semuanya beres.",
                    ),
                PropKind.PIROGUE to
                    listOf(
                        "Perahu di atas air, satu dayung. Normal.",
                        "Pendayung ini mendayung dengan benar.",
                    ),
            ),
        quirks =
            mapOf(
                Quirk.MAISON_CHEVRE_SUR_LE_TOIT to
                    "Kambing di atas atap? Aneh, tapi nyata: kambing memanjat ke mana saja!",
                Quirk.VILLAGEOIS_PILE_SUR_LA_TETE to
                    "Tumpukan besar di atas kepala? Aneh, tapi nyata: ada orang yang jago sekali menjaga keseimbangan.",
                Quirk.MOTO_CHARGEMENT_GEANT to
                    "Motor dengan muatan setinggi langit? Aneh, tapi nyata: kita semua pernah melihatnya lewat.",
                Quirk.POULE_SUR_LA_JARRE to
                    "Ayam bertengger di atas tempayan? Aneh, tapi nyata: dia sedang mengawasi lingkungannya.",
            ),
    )
