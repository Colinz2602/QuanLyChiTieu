# Nguyên tắc hàm giữa các module

## DanhMucDao
- List<DanhMuc> getAllByLoai(int loai)   // 0=Chi, 1=Thu; dùng cho Spinner
- int delete(int id)                     // 1 = ok, 0 = không thấy, -1 = đang có giao dịch

## GiaoDichDao
- List<GiaoDich> getByThang(int thang, int nam)
- long tongTheoLoai(int loai, int thang, int nam)
- long tongChiTheoDanhMuc(int danhMucId, int thang, int nam)
- List<ThongKeDanhMuc> thongKeChiTheoDanhMuc(int thang, int nam)

## NganSachDao
- void datNganSach(NganSach ns)
- NganSach getByThang(int thang, int nam, Integer danhMucId)   // null = ngân sách tổng

## Quy ước
- Ngày lưu CSDL: yyyy-MM-dd; hiển thị dd/MM/yyyy (DateUtils)
- Tiền: long, đơn vị VNĐ (MoneyUtils)
- Tháng: 1-12 ở mọi nơi trong code