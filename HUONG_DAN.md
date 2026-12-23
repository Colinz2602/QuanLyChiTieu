# Quản lý chi tiêu 2.4.1

## Dùng thử ngay

Chọn Dùng thử ở màn hình đăng nhập hoặc nhập demo2026 và mật khẩu Demo@2026. Nếu tên đã tồn tại, ứng dụng tự thêm dấu gạch dưới vào tên mẫu và hiển thị tên thực tế dưới nút Dùng thử. Không nhập dữ liệu riêng tư vào sổ công khai này.

Sổ mẫu sample_2026.db chỉ được tạo dữ liệu khi mở lần đầu. Các thay đổi của bạn được giữ lại. Sổ cá nhân vẫn độc lập. Không có chức năng đặt lại mật khẩu cho tài khoản mẫu.

Tổng quan, Giao dịch và Ngân sách mặc định hiển thị tháng 12/2026 trong sổ mẫu. Chọn tháng 11 để xem 5 giao dịch tháng trước. Ngân sách mỗi tháng 3.000.000 đ. Tháng 11 thu 3.000.000 đ, chi 2.000.000 đ. Tháng 12 thu 5.000.000 đ, chi 3.200.000 đ.


Giải nén, mở thư mục QuanLyChiTieu có settings.gradle.kts bằng Android Studio, Sync rồi Run. Cấu hình kế thừa SDK 37, minSdk 24, Gradle 9.6.0, AGP 9.5.3 và Gradle daemon JDK 25. Lần đầu cần mạng để tải các thành phần còn thiếu.

## Tài khoản cục bộ và khôi phục mật khẩu

1. Cài đè cùng applicationId và khóa ký để giữ dữ liệu. Với bản 2.2, đăng nhập đúng tài khoản cũ để nhận mã khôi phục lần đầu. Người đăng ký sau có sổ riêng. Nếu bản trước chưa tạo tài khoản nào, lần đăng ký đầu tiên tiếp quản sổ cũ. Không xóa dữ liệu ứng dụng để thử lấy lại mật khẩu.
2. Tại màn hình đăng nhập, chọn Đăng ký. Nhập tên từ 3 đến 60 ký tự và mật khẩu từ 8 ký tự, xác nhận rồi lưu mã khôi phục ở nơi riêng tư. Không phân biệt chữ hoa, chữ thường trong tên. Để chuyển tài khoản, chạm Đăng xuất ở góc phải Tổng quan rồi đăng nhập tài khoản khác.
3. Chọn Quên mật khẩu, nhập tên, mã khôi phục và mật khẩu mới hai lần. Sau khi xác nhận, lưu mã mới và đăng nhập lại. Mã cũ hết hiệu lực. Nếu còn mật khẩu và mất mã, tích Cấp lại mã khôi phục khi đăng nhập. Sau 5 lần sai liên tiếp, chờ 30 giây.
4. Ứng dụng hoạt động ngoại tuyến, không gửi OTP hoặc email. Không thể lấy lại tài khoản khi mất cả mật khẩu và mã, kể cả khi người dùng bản 2.2 quên mật khẩu trước khi nhận mã lần đầu.
5. Mỗi tài khoản có một tệp SQLite. Giao dịch nền chạy theo lịch của từng sổ kể cả khi đăng xuất. Không tự khóa khi chỉ đưa ứng dụng về nền. Phiên kết thúc khi đăng xuất hoặc tiến trình bị đóng.
6. Mỗi bản sao JSON mới có tên chủ sổ để ngăn chọn nhầm khi khôi phục. Bản cũ không có tên chỉ được nhập vào sổ đầu tiên. SQLite, báo cáo và tệp JSON không được mã hóa bởi chức năng đăng nhập. Giữ các tệp ở nơi riêng tư. JSON không lưu mật khẩu hoặc mã khôi phục.

## Kiểm tra sau nâng cấp

- Tạo giao dịch và lịch trong A. Đăng xuất, tạo B, kiểm tra số dư ban đầu bằng 0. Tạo giao dịch khác trong B, đăng nhập A rồi kiểm tra lại.
- Thử mã A để khôi phục B, xác nhận bị từ chối. Dùng mã B một lần, kiểm tra mật khẩu mới và giao dịch cũ của B. Mã B ban đầu phải hết hiệu lực.
- Chạy LocalAccountTest bằng Android Studio trên thiết bị thử. Đã thử logic Java bằng lớp Android mô phỏng và kiểm tra hai tệp SQLite cục bộ. Chưa chạy trên thiết bị Android.

## Giao diện 2.1

Bản 2.1 giữ nguyên cơ sở dữ liệu v2. Thiết kế dựa trên các khung Monex 1:137, 1:171, 1:139, 1:142, 1:144 và 1:149. Ứng dụng tự đổi sáng và tối theo cài đặt Android.

- Thanh dưới từ trái sang phải gồm Tổng quan, Giao dịch, Thêm giao dịch, Ngân sách và Mở rộng.
- Trên Tổng quan, chạm biểu tượng lưới góc phải để quản lý Danh mục. Dùng nút quay lại của Android để về Tổng quan.
- Cuộn ngang để xem các thẻ thu, chi và chênh lệch. Chọn tháng và năm để xem giao dịch gần đây và cơ cấu chi của kỳ đó. Chạm một giao dịch để sửa.
- Các nút Tiết kiệm, Định kỳ, Ngân sách mở thẳng chức năng tương ứng. Dấu ba chấm ở Giao dịch gần đây mở danh sách giao dịch với bộ lọc riêng.
- Dấu cộng mở biểu mẫu thu chi. Chạm ngày để chọn tháng khác hoặc chọn nhanh một ngày trong dải tuần.

## Nâng cấp

Giữ nguyên applicationId và dùng cùng khóa ký với bản cũ để cài đè. Sao lưu dữ liệu trước khi thử trên thiết bị thật. Không gỡ ứng dụng nếu muốn giữ dữ liệu. SQLite v1 lên v2 gán giao dịch cũ cho ví Tiền mặt, giữ cả dữ liệu mẫu đã tồn tại. Cài mới chỉ tạo ví mặc định và danh mục. Chênh lệch thu chi tháng khác tổng tài sản tích lũy.

## Dùng thử

Chọn Mở rộng rồi chạm tên chức năng ở đầu trang để đổi mục.

1. Ví & chuyển tiền. Tạo ví Ngân hàng có 1.000.000 đ, chuyển 200.000 đ sang Tiền mặt. Tổng tài sản không đổi. Khi thêm hoặc sửa giao dịch tại tab Giao dịch, chọn ví tương ứng.
2. Ngân sách danh mục. Đặt Ăn uống 100.000 đ. Thêm khoản chi 85.000 đ và kiểm tra cảnh báo trong Mở rộng. Tab Ngân sách cũ quản lý hạn mức toàn tháng.
3. Thống kê & dự báo. Xem thanh thu (xanh), chi (đỏ) theo sáu tháng và cơ cấu chi. Chạm tháng ở giữa để trở về hiện tại. Dự báo lấy tổng chi đến hôm nay chia số ngày đã qua rồi nhân số ngày trong tháng. Các khoản đột xuất có thể làm lệch ước tính.
4. Mục tiêu tiết kiệm. Tạo mục tiêu, chọn hạn và ví. Góp 50.000 đ, rút 10.000 đ. Số đã góp còn 40.000 đ. Tiền này được tách khỏi số dư khả dụng, vẫn tính vào tài sản.
5. Giao dịch định kỳ. Tạo lịch ngày, tuần hoặc tháng. Hệ thống Android có thể trì hoãn công việc nền. Khi khởi tạo màn hình chính, ứng dụng ghi bù các kỳ còn thiếu. Khoản chi có thể làm số dư âm. Dừng lịch giữ lịch sử.
6. Sao lưu & báo cáo. Tệp JSON v2 tối đa 16 MiB, chưa mã hóa. Chỉ khôi phục từ bản sao tin cậy. Khôi phục thay toàn bộ dữ liệu. PDF rút gọn chữ dài, CSV UTF-8 lưu ghi chú đầy đủ và có thể mở trong Excel. Báo cáo tháng chỉ gồm thu chi, loại chuyển nội bộ và tiết kiệm.

## Kiểm thử trên Windows

Trong Terminal PowerShell tại thư mục project, chạy `./gradlew.bat testDebugUnitTest assembleDebug`. Khi có máy ảo hoặc thiết bị thử, chạy `./gradlew.bat connectedDebugAndroidTest` để kiểm tra sao lưu, khôi phục và rollback bằng SQLite trong bộ nhớ. Kiểm tra thêm thao tác chọn tệp, PDF, CSV và công việc nền trên thiết bị.

Trong môi trường đóng gói đã kiểm tra cú pháp Java, XML, mô phỏng SQL và chạy trực tiếp 6 ca ngày tháng. Chưa build APK hoặc chạy kiểm thử Android vì thiếu SDK và không tải được Gradle.
