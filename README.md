# Mi Fitness Plus

Ứng dụng Android độc lập phát triển theo phương án B. Không phải bản mod APK của Xiaomi và không thay thế Mi Fitness chính thức.

## Mục tiêu tương thích
- Điện thoại thử nghiệm: Honor Magic 5, Android 16 / MagicOS 10.
- Vòng đeo tay mục tiêu: Xiaomi Smart Band 9, firmware tham chiếu 2.3.98.
- Mi Fitness chính thức tham chiếu: 3.60.0i.
- Giữ nguyên Mi Fitness gốc; không root, không mở khóa bootloader, không sửa firmware.

## Đã triển khai trong mã nguồn
- Giao diện Compose có bốn khu vực: Tổng quan, Thiết bị, Sức khỏe và Cài đặt.
- Thiết kế lại thẻ thông tin, điều hướng dưới, trạng thái thiết bị và màn hình dữ liệu.
- Quét thiết bị Bluetooth Low Energy bằng Android public API.
- Xin quyền Bluetooth khi người dùng chủ động bắt đầu quét.
- Hiển thị tên thiết bị, địa chỉ BLE và RSSI; có thể dừng quét.
- Dữ liệu sức khỏe chưa có nguồn được hiển thị bằng dấu gạch, không tạo dữ liệu giả.

## Chưa triển khai / cần xác minh
- Chưa xác minh Band 9 có quảng bá BLE phù hợp cho ứng dụng bên thứ ba trong mọi trạng thái hay không.
- Chưa ghép nối, chưa kết nối GATT và chưa đọc dữ liệu sức khỏe.
- Chưa có API công khai đã xác minh để đọc dữ liệu nội bộ Mi Fitness.
- Xiaomi Vela Interconnect chưa được xác minh quyền truy cập với model/firmware này.
- Chưa có đồng bộ nền, thông báo hoạt động hoặc xuất báo cáo sức khỏe.

## Build
Yêu cầu JDK 17 và Gradle 8.11.1:
```bash
gradle --no-daemon assembleDebug
```

APK debug được xuất tại `app/build/outputs/apk/debug/app-debug.apk` khi workflow build thành công.
