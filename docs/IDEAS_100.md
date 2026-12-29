# NeuSpace — 100 ý tưởng QOL cho Game Space

Trạng thái: **ĐÃ LÀM** = đúng phạm vi hiện tại trong `CONTRACT.md`; **ROADMAP** = chưa làm, làm sau bằng API hợp lệ; **LOẠI** = không làm, kèm lý do.

Tổng kết: 28 ĐÃ LÀM · 48 ROADMAP · 24 LOẠI = 100 ý tưởng.

## Touch/Display

| # | Ý tưởng | Trạng thái | Ghi chú |
|---|---|---|---|
| 1 | Preset `pointer_speed` cho Liên Quân/PUBG/MLBB qua Shizuku | ĐÃ LÀM | `settings put system pointer_speed`; UI ghi rõ không phải nhạy cảm cứng |
| 2 | Preset `long_press_timeout` ngắn hơn mặc định | ĐÃ LÀM | `settings put secure long_press_timeout` |
| 3 | Chỉnh `tap_duration` | ĐÃ LÀM | `settings put secure tap_duration` |
| 4 | Chỉnh `multi_tap_timeout` | ĐÃ LÀM | `settings put secure multi_tap_timeout` |
| 5 | Đặt `peak_refresh_rate` 60/90/120 Hz | ĐÃ LÀM | Không hứa tăng FPS |
| 6 | Đặt `min_refresh_rate` | ĐÃ LÀM | Bỏ qua khi null (preset Cân bằng) |
| 7 | Hoàn nguyên giá trị gốc đã lưu | ĐÃ LÀM | Áp lại Touch/Display gốc đã đọc lần đầu |
| 8 | Slider `pointer_speed` -7..7, `long_press` 100..1000ms | ĐÃ LÀM | Có clamp biên |
| 9 | Tự nhận diện màn hình 90/120 Hz có sẵn | ROADMAP | Tránh đặt Hz máy không hỗ trợ |
| 10 | Chỉ áp refresh khi vào game, trả lại khi thoát | ROADMAP | Cần theo dõi foreground ổn định |
| 11 | Khoá độ sáng khi chơi | ROADMAP | Tôn trọng lựa chọn người dùng |
| 12 | Tuỳ chỉnh kích thước con trỏ pointer | ROADMAP | Ít liên quan game cảm ứng, giá trị thấp |
| 13 | Giả lập độ nhạy cảm ứng phần cứng để thắng Liên Quân | LOẠI | Không có API hợp lệ; claim gian lận |
| 14 | Can thiệp kernel/driver cảm ứng để tăng lấy mẫu | LOẠI | Cần root/mod hệ thống, nguy hiểm |

## Overlay

| # | Ý tưởng | Trạng thái | Ghi chú |
|---|---|---|---|
| 15 | Bubble 48dp kéo thả, lưu vị trí | ĐÃ LÀM | `TYPE_APPLICATION_OVERLAY`, `FLAG_NOT_FOCUSABLE` |
| 16 | Chạm bubble mở MainActivity rồi dừng service | ĐÃ LÀM | Cách nhẹ đã chọn trong CONTRACT |
| 17 | Bật/tắt bubble + xin quyền overlay trong Settings | ĐÃ LÀM | Quyền `SYSTEM_ALERT_WINDOW` |
| 18 | Ẩn bubble khi chơi, chạm viền để hiện | ROADMAP | Tránh che nút game |
| 19 | Panel overlay trong game không cần mở app | ROADMAP | Compose-in-service nặng, rủi ro lifecycle |
| 20 | Bubble đổi nhãn theo game đang mở | ROADMAP | Cần nhận diện foreground |
| 21 | Bubble trong suốt khi không dùng | ROADMAP | QOL nhỏ, cẩn thận che UI |
| 22 | Mini panel áp preset nhanh trong overlay | ROADMAP | Tăng độ phức tạp overlay |
| 23 | Ghi lại thao tác chạm để phân tích | LOẠI | Xâm phạm riêng tư, dễ thành macro |
| 24 | Tự bấm nút thay người chơi (auto-tap) | LOẠI | Macro gian lận |
| 25 | Overlay ESP/xuyên tường/minimap hack | LOẠI | Cheat, vi phạm chống gian lận |
| 26 | Giả mạo bubble của hệ thống | LOẠI | Mạo danh UI hệ thống |
| 27 | Pill trạng thái quyền overlay trên Home | ĐÃ LÀM | Trạng thái rõ ràng |

## Shizuku shell

| # | Ý tưởng | Trạng thái | Ghi chú |
|---|---|---|---|
| 28 | Kiểm tra Shizuku bằng pingBinder + kiểm tra quyền | ĐÃ LÀM | Các trạng thái chưa cài/không chạy/bị từ chối/đã cấp |
| 29 | Xin quyền Shizuku, đăng ký listener trước khi xin | ĐÃ LÀM | Gỡ listener sau, tránh leak |
| 30 | Chạy lệnh qua `newProcess("sh","-c",cmd)`, timeout 10s | ĐÃ LÀM | Đọc stdout/stderr, báo exit code |
| 31 | Thiếu Shizuku thì báo rõ, không giả vờ thành công | ĐÃ LÀM | Nút apply nêu rõ cần Shizuku |
| 32 | Log kết quả từng lệnh trên PerfScreen | ĐÃ LÀM | Minh bạch lệnh `settings put` |
| 33 | Hàng đợi lệnh tránh chạy song song xung đột | ROADMAP | Tuần tự hoá exec |
| 34 | Xác minh giá trị sau khi áp bằng `settings get` | ROADMAP | Đã có lệnh get, chưa đối chiếu tự động |
| 35 | Tự khởi động lại Shizuku khi server chết | ROADMAP | Phụ thuộc cách bật Shizuku của máy |
| 36 | Báo khi Shizuku mất quyền giữa phiên | ROADMAP | QOL nhỏ |
| 37 | Chạy shell tuỳ ý ngoài whitelist | LOẠI | Rủi ro bảo mật |
| 38 | Xoá dữ liệu game qua shell | LOẠI | Phá dữ liệu người dùng |
| 39 | Tắt/bật dịch vụ hệ thống cho nhẹ máy | LOẠI | Dễ phá máy, ngoài phạm vi |
| 40 | Ghi log hệ thống để chẩn đoán | ROADMAP | Cần giới hạn dung lượng |
| 41 | Lưu preset gần nhất để hoàn nguyên nhanh | ROADMAP | Undo 1 chạm |

## Pin/Nhiệt

| # | Ý tưởng | Trạng thái | Ghi chú |
|---|---|---|---|
| 42 | Hạ peak refresh khi pin yếu | ROADMAP | Tiết kiệm pin, không hứa tăng FPS |
| 43 | Cảnh báo nhiệt qua BatteryManager | ROADMAP | Chỉ đọc thông tin pin công khai |
| 44 | Gợi ý dừng sạc nhanh khi máy nóng | ROADMAP | Chỉ khuyến nghị, không can thiệp phần cứng |
| 45 | Tự giảm độ sáng theo nhiệt/pin | ROADMAP | Cần quyền hệ thống phù hợp |
| 46 | Chế độ tiết kiệm pin cho bubble overlay | ROADMAP | Giảm cập nhật UI |
| 47 | Tắt đồng bộ nền khi chơi | ROADMAP | Cần quyền, minh bạch với người dùng |
| 48 | Ép xung CPU/GPU để tăng FPS | LOẠI | Cần root/kernel, nguy hiểm nhiệt |
| 49 | Giả lập cảm biến nhiệt | LOẠI | Gian lận cảm biến, nguy hiểm |
| 50 | Xoá tiến trình nền để lấy FPS | LOẠI | Phá phiên app khác, không đảm bảo tăng FPS |
| 51 | Hiển thị % pin + thời gian chơi ước lượng | ROADMAP | Chỉ hiển thị thông tin |
| 52 | Nhắc nghỉ sau thời gian chơi dài | ROADMAP | QOL sức khoẻ |
| 53 | Tự bật chế độ máy bay khi chơi | LOẠI | Cắt mạng, phá game online |
| 54 | Giới hạn app nền do người dùng chọn | ROADMAP | Whitelist minh bạch |

## Thông báo/DND

| # | Ý tưởng | Trạng thái | Ghi chú |
|---|---|---|---|
| 55 | Xin quyền Không làm phiền (DND) khi chơi | ROADMAP | Cần Notification Policy Access |
| 56 | Tắt thông báo nổi khi mở game | ROADMAP | Dùng DND hệ thống, không đọc nội dung |
| 57 | Tổng quan thông báo bỏ lỡ sau phiên | ROADMAP | Chỉ đếm, không lưu nội dung |
| 58 | Tắt rung thông báo khi chơi | ROADMAP | Qua DND/âm thanh hệ thống |
| 59 | Chặn quảng cáo/toast toàn hệ thống | LOẠI | Không có quyền hợp lệ |
| 60 | Đọc nội dung thông báo để tóm tắt | LOẠI | Riêng tư |
| 61 | Tự trả lời tin nhắn khi đang chơi | LOẠI | Mạo danh người dùng |
| 62 | Báo cuộc gọi đến bằng rung ngắn trên bubble | ROADMAP | Chỉ tín hiệu, không nghe lén |
| 63 | Tuỳ chọn im lặng riêng theo từng game | ROADMAP | Preset DND riêng |
| 64 | Thông báo foreground của NeuSpace rõ ràng | ĐÃ LÀM | Notification channel + startForeground |
| 65 | Tạm dừng bubble 15 phút | ROADMAP | Giảm làm phiền |
| 66 | Chuyển tiếp thông báo cho app người dùng chọn | ROADMAP | Whitelist minh bạch |
| 67 | Tự bật DND khi mở Liên Quân/PUBG/MLBB | ROADMAP | Cần nhận diện foreground ổn định |

## Widget phím tắt

| # | Ý tưởng | Trạng thái | Ghi chú |
|---|---|---|---|
| 68 | Shortcut mở Liên Quân từ Home nếu đã cài | ĐÃ LÀM | Launch intent sau khi kiểm tra cài đặt |
| 69 | Danh sách game đã biết + badge Đã cài/Chưa cài | ĐÃ LÀM | Chỉ `KNOWN_PACKAGES`, không `QUERY_ALL_PACKAGES` |
| 70 | Nút "Mở game" / "Áp preset này" trên GamesScreen | ĐÃ LÀM | Launch + áp preset |
| 71 | App widget màn hình chính áp preset nhanh | ROADMAP | RemoteViews |
| 72 | Quick Settings tile bật/tắt bubble | ROADMAP | TileService chuẩn Android |
| 73 | Phím tắt tăng/giảm độ sáng trong overlay | ROADMAP | Cần quyền hệ thống |
| 74 | Shortcut mở app Shizuku chính thức | ROADMAP | Không tự chạy server Shizuku |
| 75 | Widget đếm ngược phiên chơi | ROADMAP | QOL |
| 76 | Tự bấm chiêu thức theo phím tắt tuỳ chỉnh | LOẠI | Macro/aimbot input gian lận |
| 77 | Giả lập thao tác bằng accessibility service | LOẠI | Lạm dụng accessibility để gian lận |
| 78 | Chụp màn hình để đọc thông tin đối thủ | LOẠI | Không phải QOL hợp lệ |
| 79 | Widget mở đúng game đã cài qua launcher intent | ROADMAP | Không giả mạo package |

## Cá nhân hoá preset

| # | Ý tưởng | Trạng thái | Ghi chú |
|---|---|---|---|
| 80 | Preset Liên Quân/PUBG/MLBB/Cân bằng có sẵn | ĐÃ LÀM | Cân bằng không đụng refresh rate |
| 81 | Điều chỉnh slider rồi áp thủ công | ĐÃ LÀM | Chưa áp thì chưa đổi hệ thống |
| 82 | Đặt tên preset riêng cho từng game | ROADMAP | Lưu cục bộ |
| 83 | Sao chép preset giữa các game | ROADMAP | QOL |
| 84 | Nhập/xuất preset dạng file | ROADMAP | Kiểm tra định dạng an toàn |
| 85 | Tự áp preset khi mở game đã nhận diện | ROADMAP | Cần xác nhận người dùng |
| 86 | Gợi ý preset theo Hz thực của máy | ROADMAP | Tránh đặt 120 Hz trên máy 60 Hz |
| 87 | Preset "Thi đấu": bật DND + hạ sáng | ROADMAP | Gom QOL hợp lệ |
| 88 | Tăng `pointer_speed` tối đa rồi quảng cáo như hack nhạy | LOẠI | Pointer khác cảm ứng; claim gian lận |
| 89 | Chia sẻ preset kèm mod kernel có sẵn | LOẠI | Mod hệ thống nguy hiểm, ngoài phạm vi |
| 90 | Hồ sơ nhiều người dùng trên cùng máy | ROADMAP | Lưu cục bộ, không đồng bộ mặc định |

## An toàn/tuân thủ

| # | Ý tưởng | Trạng thái | Ghi chú |
|---|---|---|---|
| 91 | Disclaimer trung thực trong Settings + README | ĐÃ LÀM | Pointer khác nhạy cứng; không bypass anti-cheat |
| 92 | Chỉ dùng lệnh `settings put` qua whitelist ShellCommands | ĐÃ LÀM | Thứ tự lệnh cố định, bỏ giá trị null |
| 93 | Không `QUERY_ALL_PACKAGES` | ĐÃ LÀM | Chỉ query game đã biết + launcher intent |
| 94 | Pill trạng thái Shizuku/overlay, báo rõ khi thiếu quyền | ĐÃ LÀM | Không giả vờ thành công |
| 95 | Hướng dẫn cài Shizuku chính thức | ĐÃ LÀM | Link shizuku.rikka.app |
| 96 | Cảnh báo xác nhận trước khi áp lệnh hệ thống | ROADMAP | Dễ hoàn nguyên |
| 97 | Kiểm tra toàn vẹn lệnh trước khi exec | ROADMAP | Đã có clamp, thêm validate UI |
| 98 | Bypass ACE/anti-cheat của Liên Quân | LOẠI | Vi phạm điều khoản, nguy cơ khoá tài khoản |
| 99 | Inject/mod menu vào Liên Quân/PUBG/MLBB | LOẠI | Sửa tiến trình game, gian lận |
| 100 | Aimbot/auto-aim/auto-headshot PUBG/MLBB | LOẠI | Gian lận nhắm bắn |
