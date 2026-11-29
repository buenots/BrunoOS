package com.brunoos.launcher.applications

/** Apps de streaming priorizados. Pacotes variam por aparelho: o primeiro instalado vence. Edite aqui. */
object AppCatalog {
    class Entry(val label: String, val tint: Int, val tintEnd: Int, val packages: Array<String>)

    val STREAMING = listOf(
        Entry("Netflix", 0xFF161616.toInt(), 0xFF0B0B0B.toInt(),
            arrayOf("com.netflix.ninja", "com.netflix.mediaclient")),
        Entry("YouTube", 0xFF1C1C1C.toInt(), 0xFF0E0E0E.toInt(),
            arrayOf("com.google.android.youtube.tv", "com.google.android.youtube")),
        Entry("Prime Video", 0xFF0B4A8F.toInt(), 0xFF062A57.toInt(),
            arrayOf("com.amazon.amazonvideo.livingroom", "com.amazon.avod.thirdpartyclient")),
        Entry("Disney+", 0xFF10316F.toInt(), 0xFF060F2C.toInt(),
            arrayOf("com.disney.disneyplus")),
        Entry("Max", 0xFF0B2D82.toInt(), 0xFF061645.toInt(),
            arrayOf("com.wbd.stream", "com.hbo.hbonow", "com.hbo.hbomax")),
        Entry("Globoplay", 0xFF242424.toInt(), 0xFF0E0E0E.toInt(),
            arrayOf("com.globo.globotv", "br.com.globo.globoplay")),
        Entry("Apple TV", 0xFF2C2C2C.toInt(), 0xFF0B0B0B.toInt(),
            arrayOf("com.apple.atve.androidtv.appletv", "com.apple.atve.sony.appletv"))
    )
}
