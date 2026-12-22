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

    public static final String EXTRA_GIAO_DICH_ID = "giao_dich_id";

    private static final String KEY_LOAI_GIAO_DICH = "loai_giao_dich";

    private static final String KEY_DANH_MUC_ID = "danh_muc_id";

    private int giaoDichId = -1;

    private boolean dangSua = false;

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

// Xác định chế độ Thêm hoặc Sửa
        dangSua = getIntent().hasExtra(EXTRA_GIAO_DICH_ID);

        giaoDichId = getIntent().getIntExtra(
                EXTRA_GIAO_DICH_ID,
                -1
        );

// Khởi tạo ngày giao dịch
        khoiTaoNgay(savedInstanceState);

// Tải giao dịch nếu đang ở chế độ Sửa
        if (dangSua) {

            boolean thanhCong = taiGiaoDichCanSua(
                    savedInstanceState == null
            );

            if (!thanhCong) {
                return;
            }
        }

// Khôi phục lựa chọn khi Activity được tạo lại
        if (savedInstanceState != null) {

            int loai = savedInstanceState.getInt(
                    KEY_LOAI_GIAO_DICH,
                    DanhMuc.LOAI_CHI
            );

            rgLoaiGiaoDich.check(
                    loai == DanhMuc.LOAI_THU
                            ? R.id.rbGiaoDichThu
                            : R.id.rbGiaoDichChi
            );

            taiDanhMucTheoLoai();

            chonDanhMucTheoId(
                    savedInstanceState.getInt(
                            KEY_DANH_MUC_ID,
                            -1
                    )
            );

        } else if (!dangSua) {

            taiDanhMucTheoLoai();
        }

        khoiTaoSuKien();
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

        // Lưu ngày giao dịch
        outState.putString(
                KEY_NGAY_GIAO_DICH,
                ngayGiaoDich
        );

        // Lưu loại Thu/Chi đang chọn
        outState.putInt(
                KEY_LOAI_GIAO_DICH,
                layLoaiGiaoDich()
        );

        // Lưu ID danh mục đang chọn
        DanhMuc danhMuc = layDanhMucDaChon();

        outState.putInt(
                KEY_DANH_MUC_ID,
                danhMuc != null
                        ? danhMuc.getId()
                        : -1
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
                dangSua ? giaoDichId : 0,
                soTien,
                ngayGiaoDich,
                ghiChu.isEmpty() ? null : ghiChu,
                danhMuc.getId()
        );

        // Ngăn nhấn Lưu nhiều lần
        btnLuuGiaoDich.setEnabled(false);

        boolean thanhCong;

        try {

            if (dangSua) {

                // Cập nhật giao dịch đã tồn tại
                thanhCong =
                        giaoDichDB.update(giaoDich) > 0;

            } else {

                // Thêm giao dịch mới
                thanhCong =
                        giaoDichDB.insert(giaoDich) != -1;
            }

        } catch (SQLiteException e) {

            thanhCong = false;
        }

        if (!thanhCong) {

            Toast.makeText(
                    this,
                    dangSua
                            ? R.string.sua_giao_dich_thanh_cong
                            : R.string.them_giao_dich_thanh_cong,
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

    private boolean taiGiaoDichCanSua(boolean napDuLieu) {

        GiaoDich giaoDich;

        try {

            giaoDich = giaoDichDB.getById(giaoDichId);

        } catch (SQLiteException e) {

            giaoDich = null;
        }

        // Xử lý giao dịch không tồn tại
        if (giaoDich == null) {

            Toast.makeText(
                    this,
                    R.string.loi_khong_tim_thay_giao_dich,
                    Toast.LENGTH_SHORT
            ).show();

            finish();

            return false;
        }

        // Thay đổi tiêu đề sang chế độ Sửa
        tvTieuDeGiaoDichForm.setText(
                R.string.sua_giao_dich
        );

        // Không ghi đè dữ liệu đang nhập khi xoay màn hình
        if (!napDuLieu) {
            return true;
        }

        // Hiển thị số tiền cũ
        etSoTienGiaoDich.setText(
                String.valueOf(giaoDich.getSoTien())
        );

        // Hiển thị ghi chú cũ
        etGhiChuGiaoDich.setText(
                giaoDich.getGhiChu()
        );

        // Hiển thị ngày giao dịch cũ
        ngayGiaoDich = giaoDich.getNgay();

        capNhatNgayHienThi();

        // Chọn loại Thu hoặc Chi
        if (giaoDich.getLoai() == DanhMuc.LOAI_THU) {

            rgLoaiGiaoDich.check(R.id.rbGiaoDichThu);

        } else {

            rgLoaiGiaoDich.check(R.id.rbGiaoDichChi);
        }

        // Tải danh mục theo loại giao dịch
        taiDanhMucTheoLoai();

        // Chọn danh mục cũ trong Spinner
        chonDanhMucTheoId(
                giaoDich.getDanhMucId()
        );

        return true;
    }

    private void chonDanhMucTheoId(int danhMucId) {

        for (int i = 0;
             i < spDanhMucGiaoDich.getCount();
             i++) {

            Object item =
                    spDanhMucGiaoDich.getItemAtPosition(i);

            if (item instanceof DanhMuc) {

                DanhMuc danhMuc = (DanhMuc) item;

                if (danhMuc.getId() == danhMucId) {

                    spDanhMucGiaoDich.setSelection(i);

                    return;
                }
            }
        }
    }
}