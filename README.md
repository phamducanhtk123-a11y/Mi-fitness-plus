# Mi Fitness Plus

Ứng dụng Android độc lập theo phương án B. Đây không phải bản mod APK của Xiaomi và không thay thế Mi Fitness chính thức.

## Nguyên tắc
- Giữ nguyên Mi Fitness gốc.
- Không root, không mở khóa bootloader, không sửa firmware.
- Chỉ bổ sung Bluetooth/Interconnect sau khi xác minh API và quyền tương thích.

## Hiện trạng
- Khung giao diện Compose: đã tạo.
- Database: chưa triển khai.
- BLE scan/connect: chưa triển khai.
- Xiaomi Vela Interconnect: chưa triển khai, cần xác minh quyền từ Xiaomi.
- Chưa xác nhận tương thích thực tế trên Honor Magic 5 / Band 9.

## Build
Dùng JDK 17 và Gradle 8.11.1:
```bash
gradle assembleDebug
```
