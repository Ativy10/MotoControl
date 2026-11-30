package com.motocare.app.data

import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Catálogo inicial de marcas y modelos frecuentes en Colombia.
 * Es una lista de referencia: puede faltar algún modelo, por eso al registrar una moto
 * se puede escribir una marca o modelo nuevo y queda guardado en el catálogo.
 * El número es la cilindrada aproximada (cc), usada para elegir la categoría.
 */
object Catalogo {
    fun categoria(cc: Int): String = when {
        cc <= 200 -> "BAJO"
        cc <= 500 -> "MEDIO"
        else -> "ALTO"
    }

    private val datos: List<Pair<String, List<Pair<String, Int>>>> = listOf(
        "AKT" to listOf("NKD 125" to 125, "CR4 150" to 150, "RTX 150" to 150, "TTR 200" to 200),
        "Bajaj" to listOf(
            "Boxer CT 100" to 100, "Discover 125" to 125, "Pulsar NS 125" to 125, "Pulsar NS 160" to 160,
            "Pulsar 180" to 180, "Pulsar NS 200" to 200, "Pulsar N250" to 250, "Dominar 400" to 400, "Pulsar NS 400" to 400
        ),
        "Yamaha" to listOf(
            "Crypton" to 110, "YBR 125" to 125, "XTZ 125" to 125, "FZ 2.0" to 150, "XTZ 150" to 150,
            "R15" to 155, "MT-15" to 155, "NMAX" to 155, "XTZ 250" to 250, "FZ 25" to 250, "Fazer 250" to 250,
            "XMAX 300" to 300, "MT-03" to 320, "YZF-R3" to 320, "MT-07" to 700, "Tenere 700" to 700, "MT-09" to 890
        ),
        "Honda" to listOf(
            "Navi" to 110, "Biz 125" to 125, "CB 125F" to 125, "CB 160F" to 160, "PCX 160" to 160,
            "XR 150L" to 150, "CB 190R" to 190, "XR 190L" to 190, "XR 250 Tornado" to 250,
            "CB 500F" to 500, "CBR 500R" to 500, "CB 650R" to 650, "Africa Twin" to 1100
        ),
        "Suzuki" to listOf(
            "Address 110" to 110, "Access 125" to 125, "GN 125" to 125, "AX4" to 110, "Burgman Street 125" to 125,
            "Gixxer 150" to 150, "GSX-S150" to 150, "GSX-R150" to 150, "DL 250" to 250, "V-Strom 250" to 250,
            "V-Strom 650" to 650, "GSX-S750" to 750, "Hayabusa" to 1340
        ),
        "TVS" to listOf(
            "Sport 100" to 100, "Raider 125" to 125, "NTORQ 125" to 125, "Apache RTR 160 4V" to 160,
            "Apache RTR 200 4V" to 200, "Apache RR 310" to 310
        ),
        "Hero" to listOf(
            "Eco Deluxe" to 100, "Ignitor 125" to 125, "Hunk 160R" to 160, "Xtreme 200S" to 200, "Xpulse 200" to 200
        ),
        "KTM" to listOf(
            "Duke 125" to 125, "Duke 200" to 200, "RC 200" to 200, "Duke 250" to 250, "250 Adventure" to 250,
            "Duke 390" to 390, "RC 390" to 390, "390 Adventure" to 390, "Duke 790" to 790, "790 Adventure" to 790
        ),
        "Kawasaki" to listOf(
            "Z250" to 250, "Ninja 400" to 400, "Z400" to 400, "Ninja 650" to 650, "Z650" to 650,
            "Versys 650" to 650, "Vulcan S" to 650, "Ninja ZX-6R" to 636, "Z900" to 900
        ),
        "Royal Enfield" to listOf(
            "Hunter 350" to 350, "Classic 350" to 350, "Meteor 350" to 350, "Bullet 350" to 350,
            "Himalayan" to 410, "Scram 411" to 410, "Interceptor 650" to 650, "Continental GT 650" to 650
        ),
        "Kymco" to listOf("Agility City 125" to 125, "Like 150" to 150, "Downtown 350" to 350, "AK 550" to 550),
        "Benelli" to listOf("Leoncino 500" to 500, "TRK 502" to 500),
        "Vespa" to listOf("Primavera 150" to 150, "Sprint 150" to 150, "GTS 300" to 300),
        "BMW" to listOf(
            "G 310 R" to 310, "G 310 GS" to 310, "F 850 GS" to 850, "R 1250 GS" to 1250, "S 1000 RR" to 1000
        ),
        "Triumph" to listOf(
            "Speed 400" to 400, "Scrambler 400 X" to 400, "Trident 660" to 660, "Street Triple" to 765,
            "Tiger 900" to 900, "Speed Twin" to 1200, "Bonneville T120" to 1200
        ),
        "Ducati" to listOf("Scrambler" to 800, "Monster" to 937, "Panigale V2" to 955, "Multistrada" to 1158),
        "Harley-Davidson" to listOf("Street 750" to 750, "Iron 883" to 883, "Fat Boy" to 1750, "Pan America" to 1250)
    )

    fun sembrar(db: SupportSQLiteDatabase) {
        datos.forEachIndexed { i, par ->
            val marcaId = i + 1L
            db.execSQL("INSERT INTO catalogo_marcas (id, nombre) VALUES (?, ?)", arrayOf<Any?>(marcaId, par.first))
            for (modelo in par.second) {
                db.execSQL(
                    "INSERT INTO catalogo_modelos (marcaId, nombre, cilindraje) VALUES (?, ?, ?)",
                    arrayOf<Any?>(marcaId, modelo.first, categoria(modelo.second))
                )
            }
        }
    }
}
