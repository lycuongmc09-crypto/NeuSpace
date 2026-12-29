package com.neuspace.gamespace.data

enum class ShellMode { SHIZUKU, NONE }

data class TouchProfile(
    val pointerSpeed: Int = 0,       // -7..7, mặc định 0
    val longPressTimeoutMs: Int = 400, // mặc định 400
    val tapTimeoutMs: Int = 100,       // mặc định 100
    val multiTouchTapTimeoutMs: Int = 150 // mặc định 150
)

data class DisplayProfile(
    val peakRefreshRateHz: Float? = null, // ví dụ 120.0f; null = không đụng
    val minRefreshRateHz: Float? = null
)

data class GameProfile(
    val id: String,              // "lienquan" | "pubg" | "mlbb" | "codmobile" | "custom"
    val displayName: String,     // "Liên Quân Mobile"
    val packageName: String,     // "com.garena.game.kgvn"
    val touch: TouchProfile,
    val display: DisplayProfile,
    val notes: String            // tiếng Việt, 1-2 dòng, không hứa hẹn gian lận
)

data class DetectedGame(
    val packageName: String,
    val label: String,
    val isInstalled: Boolean,
    val matchedProfile: GameProfile?
)
