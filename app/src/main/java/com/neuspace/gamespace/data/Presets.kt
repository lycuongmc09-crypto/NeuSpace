package com.neuspace.gamespace.data

object Presets {
    // Liên Quân: nhạy hơn mặc định một chút, KHÔNG claim hack.
    // Lưu ý: pointer_speed ảnh hưởng chuột/con trỏ, không phải độ nhạy cảm ứng cứng.
    val LIENQUAN: GameProfile = GameProfile(
        id = "lienquan",
        displayName = "Liên Quân Mobile",
        packageName = "com.garena.game.kgvn",
        touch = TouchProfile(
            pointerSpeed = 3,
            longPressTimeoutMs = 250,
            tapTimeoutMs = 100,
            multiTouchTapTimeoutMs = 150
        ),
        display = DisplayProfile(
            peakRefreshRateHz = 120.0f,
            minRefreshRateHz = null
        ),
        notes = "Tốc độ con trỏ +3, nhấn giữ 250ms. Chỉ là cài đặt hệ thống qua Shizuku, không thay đổi độ nhạy cảm ứng cứng trong game."
    )

    val PUBG: GameProfile = GameProfile(
        id = "pubg",
        displayName = "PUBG Mobile",
        packageName = "com.tencent.ig",
        touch = TouchProfile(
            pointerSpeed = 2,
            longPressTimeoutMs = 300,
            tapTimeoutMs = 100,
            multiTouchTapTimeoutMs = 150
        ),
        display = DisplayProfile(
            peakRefreshRateHz = 90.0f,
            minRefreshRateHz = null
        ),
        notes = "Tốc độ con trỏ +2, nhấn giữ 300ms. Chỉ là cài đặt hệ thống qua Shizuku, không thay đổi độ nhạy cảm ứng cứng trong game."
    )

    val MLBB: GameProfile = GameProfile(
        id = "mlbb",
        displayName = "Mobile Legends: Bang Bang",
        packageName = "com.mobile.legends",
        touch = TouchProfile(
            pointerSpeed = 2,
            longPressTimeoutMs = 300,
            tapTimeoutMs = 100,
            multiTouchTapTimeoutMs = 150
        ),
        display = DisplayProfile(
            peakRefreshRateHz = 120.0f,
            minRefreshRateHz = null
        ),
        notes = "Tốc độ con trỏ +2, nhấn giữ 300ms. Chỉ là cài đặt hệ thống qua Shizuku, không thay đổi độ nhạy cảm ứng cứng trong game."
    )

    val BALANCED: GameProfile = GameProfile(
        id = "balanced",
        displayName = "Cân bằng",
        packageName = "",
        touch = TouchProfile(
            pointerSpeed = 0,
            longPressTimeoutMs = 400,
            tapTimeoutMs = 100,
            multiTouchTapTimeoutMs = 150
        ),
        display = DisplayProfile(
            peakRefreshRateHz = null,
            minRefreshRateHz = null
        ),
        notes = "Giá trị mặc định của hệ thống, không đụng tới tần số quét màn hình."
    )

    val ALL: List<GameProfile> = listOf(LIENQUAN, PUBG, MLBB, BALANCED)
}
