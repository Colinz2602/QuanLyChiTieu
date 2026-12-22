package com.example.quanlychitieu.ui.giaodich;

import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quanlychitieu.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.example.quanlychitieu.database.DanhMucDB;
import com.example.quanlychitieu.model.DanhMuc;

import java.util.List;
import android.app.DatePickerDialog;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.quanlychitieu.utils.DateUtils;

import java.util.Locale;
import android.database.sqlite.SQLiteException;

import com.example.quanlychitieu.database.GiaoDichDB;
import com.example.quanlychitieu.model.GiaoDich;
public class ThemSuaGiaoDichActivity extends AppCompatActivity {

    private TextView tvTieuDeGiaoDichForm;

    private RadioGroup rgLoaiGiaoDich;

    private TextInputEditText etSoTienGiaoDich;

    private Spinner spDanhMucGiaoDich;

    private MaterialButton btnChonNgayGiaoDich;

    private TextInputEditText etGhiChuGiaoDich;

    private MaterialButton btnHuyGiaoDich;

    private MaterialButton btnLuuGiaoDich;

    private DanhMucDB danhMucDB;

    private static final String KEY_NGAY_GIAO_DICH = "ngay_giao_dich";

    private String ngayGiaoDich;

    private GiaoDichDB giaoDichDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(
                R.layout.activity_them_sua_giao_dich
        );

        // Xử lý thanh hệ thống và bàn phím
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main_them_sua_giao_dich),
                (v, insets) -> {

                    Insets systemInsets = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.ime()
                    );

                    v.setPadding(
                            systemInsets.left,
                            systemInsets.top,
                            systemInsets.right,
                            systemInsets.bottom
                    );

                    return insets;
                }
        );

        anhXa();

        khoiTaoDatabase();

        khoiTaoSuKien();

        taiDanhMucTheoLoai();

        khoiTaoNgay(savedInstanceState);
    }

    // Ánh xạ các thành phần giao diện
    private void anhXa() {

        tvTieuDeGiaoDichForm =
                findViewById(R.id.tvTieuDeGiaoDichForm);

        rgLoaiGiaoDich =
                findViewById(R.id.rgLoaiGiaoDich);

        etSoTienGiaoDich =
                findViewById(R.id.etSoTienGiaoDich);

        spDanhMucGiaoDich =
                findViewById(R.id.spDanhMucGiaoDich);

        btnChonNgayGiaoDich =
                findViewById(R.id.btnChonNgayGiaoDich);

        etGhiChuGiaoDich =
                findViewById(R.id.etGhiChuGiaoDich);

        btnHuyGiaoDich =
                findViewById(R.id.btnHuyGiaoDich);

        btnLuuGiaoDich =
                findViewById(R.id.btnLuuGiaoDich);
    }

    // Khởi tạo sự kiện
    private void khoiTaoSuKien() {

        // Đóng Activity khi nhấn Hủy
        btnHuyGiaoDich.setOnClickListener(
                v -> finish()
        );

        // Tải lại Spinner khi thay đổi loại Thu/Chi
        rgLoaiGiaoDich.setOnCheckedChangeListener(
                (group, checkedId) -> taiDanhMucTheoLoai()
        );

        // Mở DatePickerDialog
        btnChonNgayGiaoDich.setOnClickListener(
                v -> hienThiDatePicker()
        );

        // Kích hoạt nút Lưu giao dịch
        btnLuuGiaoDich.setEnabled(true);

        btnLuuGiaoDich.setOnClickListener(
                v -> luuGiaoDich()
        );
    }
    private void khoiTaoDatabase() {

        danhMucDB = new DanhMucDB(this);

        giaoDichDB = new GiaoDichDB(this);
    }
    private int layLoaiGiaoDich() {

        int checkedId =
                rgLoaiGiaoDich.getCheckedRadioButtonId();

        if (checkedId == R.id.rbGiaoDichThu) {

            return DanhMuc.LOAI_THU;

        } else {

            return DanhMuc.LOAI_CHI;
        }
    }
    private void taiDanhMucTheoLoai() {

        // Xác định loại giao dịch đang chọn
        int loai = layLoaiGiaoDich();

        // Lấy danh mục tương ứng từ SQLite
        List<DanhMuc> danhSach =
                danhMucDB.getAllByLoai(loai);

        // Khởi tạo Adapter cho Spinner
        ArrayAdapter<DanhMuc> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        danhSach
                );

        // Thiết lập giao diện danh sách xổ xuống
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        // Gán Adapter vào Spinner
        spDanhMucGiaoDich.setAdapter(adapter);

        // Xử lý trường hợp không có danh mục
        spDanhMucGiaoDich.setEnabled(!danhSach.isEmpty());

        if (danhSach.isEmpty()) {

            Toast.makeText(
                    this,
                    R.string.loi_khong_co_danh_muc,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
    private DanhMuc layDanhMucDaChon() {

        Object selectedItem =
                spDanhMucGiaoDich.getSelectedItem();

        if (selectedItem instanceof DanhMuc) {

            return (DanhMuc) selectedItem;
        }

        return null;
    }
    private void khoiTaoNgay(
            @Nullable Bundle savedInstanceState
    ) {

        if (savedInstanceState != null) {

            ngayGiaoDich = savedInstanceState.getString(
                    KEY_NGAY_GIAO_DICH,
                    DateUtils.ngayHienTai()
            );

        } else {

            ngayGiaoDich = DateUtils.ngayHienTai();
        }

        capNhatNgayHienThi();
    }
    private void capNhatNgayHienThi() {

        btnChonNgayGiaoDich.setText(
                DateUtils.dinhDangHienThi(ngayGiaoDich)
        );
    }
    private void hienThiDatePicker() {

        // Tách ngày theo định dạng yyyy-MM-dd
        String[] parts = ngayGiaoDich.split("-");

        int nam = Integer.parseInt(parts[0]);

        int thang = Integer.parseInt(parts[1]) - 1;

        int ngay = Integer.parseInt(parts[2]);

        // Khởi tạo DatePickerDialog
        DatePickerDialog datePickerDialog =
                new DatePickerDialog(
                        this,

                        (view, year, month, dayOfMonth) -> {

                            // Lưu ngày theo định dạng SQLite
                            ngayGiaoDich = String.format(
                                    Locale.US,
                                    "%04d-%02d-%02d",
                                    year,
                                    month + 1,
                                    dayOfMonth
                            );

                            // Cập nhật ngày trên giao diện
                            capNhatNgayHienThi();
                        },

                        nam,
                        thang,
                        ngay
                );

        datePickerDialog.show();
    }
    @Override
    protected void onSaveInstanceState(
            @NonNull Bundle outState
    ) {

        outState.putString(
                KEY_NGAY_GIAO_DICH,
                ngayGiaoDich
        );

        super.onSaveInstanceState(outState);
    }
    private void luuGiaoDich() {

        // Lấy số tiền người dùng nhập
        String soTienNhap =
                etSoTienGiaoDich.getText() == null
                        ? ""
                        : etSoTienGiaoDich.getText()
                        .toString().trim();

        // Không cho phép bỏ trống số tiền
        if (soTienNhap.isEmpty()) {

            etSoTienGiaoDich.setError(
                    getString(R.string.loi_so_tien)
            );

            etSoTienGiaoDich.requestFocus();

            return;
        }

        long soTien;

        // Chuyển số tiền sang kiểu long
        try {

            soTien = Long.parseLong(soTienNhap);

        } catch (NumberFormatException e) {

            etSoTienGiaoDich.setError(
                    getString(
                            R.string.loi_so_tien_khong_hop_le
                    )
            );

            etSoTienGiaoDich.requestFocus();

            return;
        }

        // Số tiền phải lớn hơn 0
        if (soTien <= 0) {

            etSoTienGiaoDich.setError(
                    getString(R.string.loi_so_tien)
            );

            etSoTienGiaoDich.requestFocus();

            return;
        }

        // Lấy danh mục đang được chọn trong Spinner
        DanhMuc danhMuc = layDanhMucDaChon();

        if (danhMuc == null
                || danhMuc.getLoai() != layLoaiGiaoDich()) {

            Toast.makeText(
                    this,
                    R.string.loi_chua_chon_danh_muc,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Lấy ghi chú
        String ghiChu =
                etGhiChuGiaoDich.getText() == null
                        ? ""
                        : etGhiChuGiaoDich.getText()
                        .toString().trim();

        // Tạo đối tượng giao dịch mới
        GiaoDich giaoDich = new GiaoDich(
                0,
                soTien,
                ngayGiaoDich,
                ghiChu.isEmpty() ? null : ghiChu,
                danhMuc.getId()
        );

        // Ngăn nhấn Lưu nhiều lần
        btnLuuGiaoDich.setEnabled(false);

        long ketQua;

        try {

            // Lưu giao dịch vào SQLite
            ketQua = giaoDichDB.insert(giaoDich);

        } catch (SQLiteException e) {

            ketQua = -1;
        }

        if (ketQua == -1) {

            Toast.makeText(
                    this,
                    R.string.loi_luu_giao_dich,
                    Toast.LENGTH_SHORT
            ).show();

            // Cho phép người dùng thử lại
            btnLuuGiaoDich.setEnabled(true);

            return;
        }

        // Thông báo thêm giao dịch thành công
        Toast.makeText(
                this,
                R.string.them_giao_dich_thanh_cong,
                Toast.LENGTH_SHORT
        ).show();

        // Trả kết quả thành công
        setResult(RESULT_OK);

        // Đóng Activity
        finish();
    }
}