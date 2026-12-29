# NeuSpace

NeuSpace là Game Space overlay neumorphic tối giản cho Android: một bubble nổi nhỏ để mở nhanh app, kèm preset cho Liên Quân / PUBG / MLBB áp dụng các cài đặt hệ thống công khai qua Shizuku. App chạy bằng Kotlin + Jetpack Compose (Material3), package `com.neuspace.gamespace`.

## Tính năng thật

- **Bubble overlay:** bubble 48dp kéo thả được (`TYPE_APPLICATION_OVERLAY`), chạm ngắn để mở NeuSpace. Cần cấp quyền "Hiển thị trên các ứng dụng khác" (overlay).
- **Preset game qua Shizuku:** Liên Quân, PUBG Mobile, MLBB và preset Cân bằng. Mỗi preset áp các lệnh `settings put` qua Shizuku:
  - `system pointer_speed` (-7..7)
  - `secure long_press_timeout`
  - `secure tap_duration`, `secure multi_tap_timeout`
  - `system peak_refresh_rate` / `min_refresh_rate` (ví dụ 60/90/120 Hz; preset Cân bằng không đụng refresh rate)
- **Hoàn nguyên:** lưu giá trị gốc ở lần đọc đầu và áp lại bằng nút "Hoàn nguyên".
- **Danh sách game đã biết:** hiển thị các game trong danh mục, badge đã cài/chưa cài, nút mở game và áp preset tương ứng.
- **Trạng thái minh bạch:** pill trạng thái Shizuku và quyền overlay; thiếu Shizuku thì nút áp dụng báo rõ "cần Shizuku", không giả vờ thành công.

## Cách cài

1. Tải APK từ **GitHub Actions artifact** của workflow build (artifact `neuspace-debug-apk`) hoặc từ **Release** khi có bản phát hành, rồi cài lên máy Android.
2. Cài **Shizuku** từ trang chính thức: https://shizuku.rikka.app — và khởi động Shizuku theo hướng dẫn của Shizuku (wireless debugging / USB / root tuỳ máy).
3. Mở NeuSpace, cấp quyền **overlay** (Hiển thị trên các ứng dụng khác) và quyền **Shizuku** khi app xin.
4. Chọn preset ở tab Hiệu năng, kéo slider nếu cần, rồi bấm "Áp dụng". Xem log kết quả từng lệnh để xác nhận.

Không có Shizuku, NeuSpace vẫn mở được để xem trạng thái, nhưng các nút áp dụng preset sẽ không chạy lệnh hệ thống.

## Disclaimer trung thực

- `pointer_speed` chỉ ảnh hưởng con trỏ/pointer (chuột, trackpad, bút), **không phải độ nhạy cảm ứng phần cứng** của màn hình điện thoại và không làm cảm ứng game "nhanh" hay "ăn" hơn theo nghĩa đó.
- Đặt `peak_refresh_rate` chỉ là yêu cầu tần số quét hệ thống; máy và game quyết định FPS thực. **NeuSpace không tăng FPS game.**
- **Không bypass anti-cheat**, không né ACE, **không hack Liên Quân / PUBG / MLBB**, không aimbot, không inject, không mod game.
- NeuSpace chỉ gửi các lệnh `settings` công khai qua Shizuku sau khi người dùng tự cấp quyền, và có đường hoàn nguyên giá trị gốc.

## Cách build

Repo **không build local**: GitHub Actions tự build qua `.github/workflows/build.yml`. Sau mỗi lần chạy thành công, tải artifact **`neuspace-debug-apk`** ở cuối trang workflow run để lấy APK debug.

## License

MIT
