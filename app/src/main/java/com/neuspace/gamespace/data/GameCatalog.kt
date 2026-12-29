package com.neuspace.gamespace.data

object GameCatalog {
    val KNOWN_PACKAGES: List<String> = listOf(
        "com.garena.game.kgvn",
        "com.tencent.tmgp.sgame",
        "com.tencent.tmgp.pubgmhd",
        "com.tencent.ig",
        "com.mobile.legends",
        "com.supercell.clashofclans"
    )

    fun profileForPackage(pkg: String): GameProfile? = when (pkg) {
        Presets.LIENQUAN.packageName -> Presets.LIENQUAN
        Presets.PUBG.packageName -> Presets.PUBG
        Presets.MLBB.packageName -> Presets.MLBB
        else -> null // Chưa có preset riêng (ví dụ sgame, pubgmhd, clashofclans) hoặc gói lạ.
    }
}
