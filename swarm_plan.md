# Swarm plan: NeuSpace (L, public repo lycuongmc09-crypto/NeuSpace)

Repo map: app Android mới, thư mục C:\Users\Admin\Downloads\NeuSpace. GAK (FrameGen) là repo khác, không đụng.
Contract: CONTRACT.md v0 frozen. Check: GitHub Actions `gradle :app:testDebugUnitTest :app:assembleDebug`.

## Tasks
- F0 main | foundation skeleton + CI + push | done (CI run đầu đang chạy nền)
- S1 scout | Shizuku API 13.1.5 surface thật (pingBinder/newProcess/listener) | files: none (read-only) | accept: báo cáo ≤15 dòng kèm chữ ký hàm
- S2 scout | Android 14/15 FGS specialUse + SYSTEM_ALERT_WINDOW + Compose BOM 2024.10.01 pitfalls | files: none | accept: báo cáo ≤15 dòng
- S3 scout | Liên Quân QOL hợp lệ (lệnh adb/settings thật, cái gì KHÔNG làm được) | files: none | accept: báo cáo ≤15 dòng
- T1 writer | data/Models.kt + Presets.kt + GameCatalog.kt | accept: 3 file khớp CONTRACT.md
- T2 writer | shizuku/ShizukuManager.kt + ShellCommands.kt | accept: 2 file khớp CONTRACT.md, ShellCommands pure Kotlin
- T3 writer | overlay/OverlayService.kt | accept: file khớp CONTRACT.md
- T4 writer | ui/theme/NeuTheme.kt + ui/components/NeuComponents.kt | accept: 2 file khớp CONTRACT.md
- T5 writer | ui/screens/*.kt + MainActivity.kt (ghi đè) | depends: T1,T2,T3,T4 | accept: 5 file, BottomBar 4 tab
- T6 writer | detect/GameDetector.kt | depends: T1 | accept: file khớp CONTRACT.md
- T7=writer test | PresetTest.kt + ShellCommandsTest.kt | depends: T1,T2 | accept: test khớp CONTRACT.md
- T8 writer | README.md + docs/IDEAS_100.md | accept: 2 file, 100 ý tưởng đánh dấu trạng thái
- V1 verifier | audit diff + đối chiếu contract (sau khi writers xong) | accept: danh sách lệch chuẩn

Critical path: F0 -> T1/T2 -> T5 -> V1 -> CI xanh.

Tổng dự kiến: 3 scout + 8 writer/test + 1 verifier + main fix = ~13 calls.
