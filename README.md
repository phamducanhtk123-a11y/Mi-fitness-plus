# Mi Fitness Plus

Ứng dụng Android độc lập phát triển theo hướng tương thích với hệ sinh thái Xiaomi Wearable. Không phải bản mod APK của Xiaomi và không thay thế Mi Fitness chính thức.

## Thiết bị mục tiêu
- Điện thoại thử nghiệm: Honor Magic 5, Android 16 / MagicOS 10.
- Vòng đeo tay: Xiaomi Smart Band 9, firmware tham chiếu 2.3.98.
- Mi Fitness chính thức: phiên bản tham chiếu 3.60.0i.
- Giữ Mi Fitness gốc; không root, không mở khóa bootloader, không sửa firmware.

## Đã triển khai trong mã nguồn
- Giao diện Compose: Tổng quan, Thiết bị, Sức khỏe, Cài đặt.
- Nhận diện BLE lân cận bằng Android public API.
- Xin quyền Bluetooth khi người dùng chủ động quét.
- Hiển thị tên, địa chỉ BLE và RSSI; hỗ trợ dừng quét.
- Tên ứng dụng và launcher adaptive icon riêng Mi Fitness Plus.
- Dữ liệu chưa có nguồn đồng bộ được hiển thị rõ là chưa có, không tạo số liệu giả.

## Lộ trình tính năng
1. Hoàn thiện quản lý thiết bị và trạng thái kết nối.
2. Xác minh các dịch vụ GATT thực tế của Smart Band 9 trước khi triển khai đọc dữ liệu.
3. Lịch sử sức khỏe, hoạt động, giấc ngủ và biểu đồ chỉ sau khi có nguồn dữ liệu hợp lệ.
4. Quản lý ứng dụng Vela/RPK và quy trình cài ứng dụng bên thứ ba trong phạm vi Xiaomi hỗ trợ.
5. Thông báo, đồng bộ nền, xuất dữ liệu và cài đặt.

## Giới hạn tương thích đã xác minh
- Xiaomi công bố Smart Band 9 chỉ hỗ trợ ghép nối và sử dụng với Mi Fitness chính thức.
- Tài liệu Vela có hướng dẫn cài ứng dụng bên thứ ba (RPK) qua mục Debug / Third-Party Apps của Mi Fitness. Việc mục này có xuất hiện và cài được trên tổ hợp Mi Fitness 3.60.0i + firmware 2.3.98 cần kiểm tra trên thiết bị thực tế.
- Tài liệu Vela hiện đánh dấu API tải tệp `system.request` không hỗ trợ trên Xiaomi Band 9/9 Pro. Vì vậy không được giả định mọi API Vela đều chạy trên Band 9.
- Ứng dụng Android bên thứ ba không thể tự có quyền truy cập dữ liệu nội bộ Mi Fitness. Các luồng dữ liệu cần API công khai hoặc cơ chế được Xiaomi cho phép.
- Không dùng cách can thiệp tiến trình riêng tư, giả mạo chữ ký, root, sửa firmware hoặc vượt kiểm tra bảo mật.

## Build
Yêu cầu JDK 17 và Gradle 8.11.1:
```bash
gradle --no-daemon assembleDebug
```

Khi workflow build thành công, APK debug ở `app/build/outputs/apk/debug/app-debug.apk`.
