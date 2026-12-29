# NeuSpace Contract v0 (FROZEN)

App: NeuSpace — Game Space overlay tối giản neumorphic cho Android, package `com.neuspace.gamespace`.
Stack: Kotlin + Jetpack Compose (Material3), minSdk 26, targetSdk 35, Shizuku API 13.1.5.
Build: GitHub Actions only (`.github/workflows/build.yml`). KHÔNG build local.

## File ownership (mỗi file 1 writer, không chồng)

| File | Owner |
|---|---|
| `app/src/main/java/com/neuspace/gamespace/data/Models.kt` | T1 |
| `app/src/main/java/com/neuspace/gamespace/data/Presets.kt` | T1 |
| `app/src/main/java/com/neuspace/gamespace/data/GameCatalog.kt` | T1 |
| `app/src/main/java/com/neuspace/gamespace/shizuku/ShizukuManager.kt` | T2 |
| `app/src/main/java/com/neuspace/gamespace/shizuku/ShellCommands.kt` | T2 |
| `app/src/main/java/com/neuspace/gamespace/overlay/OverlayService.kt` | T3 |
| `app/src/main/java/com/neuspace/gamespace/ui/theme/NeuTheme.kt` | T4 |
| `app/src/main/java/com/neuspace/gamespace/ui/components/NeuComponents.kt` | T4 |
| `app/src/main/java/com/neuspace/gamespace/ui/screens/HomeScreen.kt` | T5 |
| `app/src/main/java/com/neuspace/gamespace/ui/screens/PerfScreen.kt` | T5 |
| `app/src/main/java/com/neuspace/gamespace/ui/screens/GamesScreen.kt` | T5 |
| `app/src/main/java/com/neuspace/gamespace/ui/screens/SettingsScreen.kt` | T5 |
| `app/src/main/java/com/neuspace/gamespace/MainActivity.kt` (ghi đè placeholder) | T5 |
| `app/src/main/java/com/neuspace/gamespace/detect/GameDetector.kt` | T6 |
| `app/src/test/java/com/neuspace/gamespace/PresetTest.kt` | T7 |
| `app/src/test/java/com/neuspace/gamespace/ShellCommandsTest.kt` | T7 |
| `README.md` | T8 |
| `docs/IDEAS_100.md` | T8 |

Main-owned (KHÔNG sửa): build.gradle.kts, AndroidManifest.xml, strings/themes, workflow, CONTRACT, swarm_plan.

## Models (T1 phải tạo đúng các tên này)

```kotlin
package com.neuspace.gamespace.data

enum class ShellMode { SHIZUKU, NONE }

data class TouchProfile(
    val pointerSpeed: Int,       // -7..7, mặc định 0
    val longPressTimeoutMs: Int, // mặc định 400
    val tapTimeoutMs: Int,       // mặc định 100
    val multiTouchTapTimeoutMs: Int // mặc định 150
)

data class DisplayProfile(
    val peakRefreshRateHz: Float?, // ví dụ 120.0f; null = không đụng
    val minRefreshRateHz: Float?
)

data class GameProfile(
    val id: String,              // "lienquan" | "pubg" | "mlbb" | "codmobile" | "custom"
    val displayName: String,     // "Liên Quân Mobile"
    val packageName: String,     // "com.garena.game.kgvn"
    val touch: TouchProfile,
    val display: DisplayProfile,
    val notes: String            // tiếng Việt, 1-2 dòng, không hứa hẹn gian lận
)

object Presets {
    // Liên Quân: nhạy hơn mặc định một chút, KHÔNG claim hack
    val LIENQUAN: GameProfile
    val PUBG: GameProfile
    val MLBB: GameProfile
    val BALANCED: GameProfile   // id "balanced", packageName rỗng ""
    val ALL: List<GameProfile>
}

data class DetectedGame(
    val packageName: String,
    val label: String,
    val isInstalled: Boolean,
    val matchedProfile: GameProfile?
)

object GameCatalog {
    val KNOWN_PACKAGES: List<String> // kgvn, sgame, pubgmhd, ig, mlbb, clashofclans
    fun profileForPackage(pkg: String): GameProfile? // null nếu không có preset
}
```

## ShellCommands (T2) — pure, test được bằng JVM test

```kotlin
package com.neuspace.gamespace.shizuku

object ShellCommands {
    fun pointerSpeedCmd(value: Int): String        // "settings put system pointer_speed 7" (clamp -7..7)
    fun longPressCmd(ms: Int): String              // "settings put secure long_press_timeout 250" (clamp 100..1000)
    fun tapTimeoutCmd(ms: Int): String             // "settings put secure tap_duration 80"?? -> dùng đúng key: multi_tap_timeout / tap_duration tuỳ; CHỌN: "settings put secure tap_duration <ms>"
    fun multiTouchTapCmd(ms: Int): String          // "settings put secure multi_tap_timeout <ms>"
    fun peakRefreshCmd(hz: Float): String          // "settings put system peak_refresh_rate 120.0" (format %.1f, Locale.US)
    fun minRefreshCmd(hz: Float): String           // tương tự
    fun getPointerSpeedCmd(): String               // "settings get system pointer_speed"
    fun getPeakRefreshCmd(): String                // "settings get system peak_refresh_rate"
    fun applyProfileCmds(profile: GameProfile): List<String> // thứ tự cố định: pointer, long_press, tap, multi, peak, min (bỏ null)
    fun revertCmds(original: TouchProfile, display: DisplayProfile): List<String> // áp lại giá trị gốc đã lưu
}
// Lưu ý trung thực: tap_duration là key người dùng (Accessibility), multi_tap_timeout là cử chỉ.
// pointer_speed chỉ ảnh hưởng chuột/pointer, KHÔNG phải độ nhạy cảm ứng cứng — UI phải nói rõ điều này.
```

## ShizukuManager (T2)

```kotlin
package com.neuspace.gamespace.shizuku

enum class ShizukuStatus { NOT_INSTALLED, NOT_RUNNING, PERMISSION_DENIED, GRANTED }

class ShizukuManager(
    private val onStatusChanged: (ShizukuStatus) -> Unit = {}
) {
    fun status(): ShizukuStatus
    fun requestPermission(requestCode: Int): Boolean  // false nếu không chạy; dùng Shizuku.requestPermission
    fun addPermissionListener()
    fun removePermissionListener()
    // Chạy lệnh shell qua Shizuku.newProcess("sh","-c",cmd), đọc stdout+stderr, timeout 10s.
    // Trả ShellResult(exitCode, stdout, stderr). Chạy trên IO dispatcher do caller đảm bảo.
    suspend fun exec(cmd: String): ShellResult
}

data class ShellResult(val exitCode: Int, val stdout: String, val stderr: String)
```

Quy tắc Shizuku thật (đã tra docs chính thức):
- `Shizuku.pingBinder()` để kiểm tra server đang chạy; `Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED`.
- Đăng ký `OnRequestPermissionResultListener` TRƯỚC khi gọi `requestPermission`, gỡ listener sau (tránh leak).
- `Shizuku.newProcess(arrayOf("sh","-c",cmd), null, null)` — API 13.1.5.
- Không có Shizuku thì mọi nút apply phải báo rõ "cần Shizuku" — không giả vờ thành công.

## OverlayService (T3)

```kotlin
package com.neuspace.gamespace.overlay

class OverlayService : Service() {
    // - onCreate: tạo notification channel + startForeground(specialUse) NGAY (Android 14 bắt buộc type khớp manifest)
    // - WindowManager.addView bubble nhỏ (48dp, TYPE_APPLICATION_OVERLAY, FLAG_NOT_FOCUSABLE)
    // - Kéo thả bằng touch listener (lưu vị trí), chạm ngắn -> mở panel Compose trong overlay
    //   dùng ComposeView + LifecycleOwner tối giản, hoặc Intent mở MainActivity nếu Compose-in-service quá nặng.
    //   CHỌN cách nhẹ: bubble chạm -> startActivity(MainActivity) + stopSelf khi mở. Đơn giản, ít bug.
    // - onDestroy: removeView an toàn (try/catch)
    companion object {
        fun start(context: Context)   // ContextCompat.startForegroundService
        fun stop(context: Context)
        fun canDrawOverlays(context: Context): Boolean // Settings.canDrawOverlays
    }
}
```

## NeuTheme + NeuComponents (T4) — neumorphic tối giản

- Nền `#E8EAF0` (light) — booleans Neumorphism: surface nổi (highlight trắng trên-trái + shadow xám dưới-phải), KHÔNG dùng gradient cầu vồng.
- `NeuTheme`: Material3 colorScheme tuỳ biến từ nền trên, `contentColor` tối `#2B2F3A`, accent xanh `#5B8CFF`.
- Components: `NeuCard`, `NeuToggle` (switch nổi), `NeuSliderRow(label, value, range, onChange)`,
  `NeuButton(text, onClick, enabled)`, `NeuStatusPill(text, ok: Boolean)`.
- Mọi component phải có contentDescription/accessibility tối thiểu + touch target ≥48dp.

## Screens (T5) — điều hướng bằng BottomBar 4 tab, 1 file MainActivity chứa NavHost đơn giản (không thêm thư viện nav bằng tay)

- `HomeScreen`: trạng thái Shizuku (pill), quyền overlay (pill), nút "Mở Game Space" (start OverlayService),
  nút "Xin quyền Shizuku", shortcut mở Liên Quân nếu cài.
- `PerfScreen`: chọn preset (Liên Quân / PUBG / MLBB / Cân bằng), sliders: pointer_speed -7..7,
  long_press 100..1000ms, peak Hz (60/90/120 segmented), nút "Áp dụng" (gọi ShizukuManager.exec từng lệnh,
  hiện log kết quả), nút "Hoàn nguyên" (áp giá trị gốc lưu ở lần đọc đầu).
- `GamesScreen`: list KNOWN_PACKAGES, badge Đã cài/Chưa cài (PackageManager.getPackageInfo try/catch),
  nút "Mở game" (launch intent), nút "Áp preset này".
- `SettingsScreen`: bubble overlay on/off + xin quyền SYSTEM_ALERT_WINDOW, mở App settings,
  dòng disclaimer trung thực (pointer_speed ≠ độ nhạy cảm ứng cứng; không bypass anti-cheat).
- MainActivity: tạo ShizukuManager, giữ state status, truyền callbacks xuống screens qua constructor params.

## GameDetector (T6)

```kotlin
package com.neuspace.gamespace.detect

object GameDetector {
    // Không QUERY_ALL_PACKAGES. Chỉ query GameCatalog.KNOWN_PACKAGES + launcher intent đã khai <queries>.
    fun scanInstalled(context: Context): List<DetectedGame>
    fun launchGame(context: Context, packageName: String): Boolean
}
```

## Tests (T7) — JVM unit tests thuần (không Android framework)

- `PresetTest`: LIENQUAN.pointerSpeed trong -7..7 và != 0; ALL chứa đủ 4 preset; id/package đúng hằng số;
  GameCatalog.profileForPackage("com.garena.game.kgvn") != null; package lạ -> null.
- `ShellCommandsTest`: clamp biên (-99 -> -7, 99 -> 7); format peak "120.0"; applyProfileCmds đúng thứ tự
  và bỏ qua display null; revertCmds trả đúng lệnh gốc.

## Docs (T8)

- `README.md`: giới thiệu, tính năng, cách cài Shizuku (link shizuku.rikka.app), cách build (CI artifact),
  disclaimer chống gian lận, license MIT.
- `docs/IDEAS_100.md`: brainstorm 100 ý tưởng đã lọc — đánh dấu ĐÃ LÀM / ROADMAP / LOẠI (kèm lý do, đặc biệt loại các ý hack Liên Quân).

## Quy tắc swarm (mọi agent)

- Chỉ sửa file của mình sở hữu. Không sửa build/manifest/workflow (main-owned).
- Không thêm dependency mới. Không commit/push.
- UI text bằng tiếng Việt. Không claim "hack", "aimbot", "bypass anti-cheat".
- Return ≤10 dòng: files changed, acceptance output, blockers.
- Acceptance cho writer: file tồn tại + tự đọc lại kiểm tra cú pháp cơ bản; KHÔNG chạy gradle local.
