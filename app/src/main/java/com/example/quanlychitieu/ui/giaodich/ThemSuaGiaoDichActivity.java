package com.example.quanlychitieu.ui.giaodich;

import android.os.Bundle;
import com.example.quanlychitieu.ui.LocalAccount;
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

    private android.widget.Spinner vi;
    private final java.util.List<Long> idsVi = new java.util.ArrayList<>();
    private int giaoDichId = -1;

    private boolean dangSua = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(LocalAccount.active() ? savedInstanceState : null);
        if (!LocalAccount.active()) { LocalAccount.lock(this); return; }

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(
                R.layout.activity_them_sua_giao_dich
        );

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

        findViewById(R.id.goBack).setOnClickListener(v -> finish());
        anhXa();
        vi = findViewById(R.id.spVi);
        java.util.List<String> tenVi = new java.util.ArrayList<>();
        try (android.database.Cursor c = com.example.quanlychitieu.database.DatabaseHelper.getInstance(this).getReadableDatabase().rawQuery("SELECT id,ten FROM Vi ORDER BY id",null)) {
            while(c.moveToNext()){ idsVi.add(c.getLong(0)); tenVi.add(c.getString(1)); }
        }
        vi.setAdapter(new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, tenVi));

        khoiTaoDatabase();

        dangSua = getIntent().hasExtra(EXTRA_GIAO_DICH_ID);

        giaoDichId = getIntent().getIntExtra(
                EXTRA_GIAO_DICH_ID,
                -1
        );

        khoiTaoNgay(savedInstanceState);

        if (dangSua) {

            boolean thanhCong = taiGiaoDichCanSua(
                    savedInstanceState == null
            );

            if (!thanhCong) {
                return;
            }
        }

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

    private void khoiTaoSuKien() {

        btnHuyGiaoDich.setOnClickListener(
                v -> finish()
        );

        rgLoaiGiaoDich.setOnCheckedChangeListener(
                (group, checkedId) -> taiDanhMucTheoLoai()
        );

        btnChonNgayGiaoDich.setOnClickListener(
                v -> hienThiDatePicker()
        );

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

        int loai = layLoaiGiaoDich();

        List<DanhMuc> danhSach =
                danhMucDB.getAllByLoai(loai);

        ArrayAdapter<DanhMuc> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        danhSach
                );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spDanhMucGiaoDich.setAdapter(adapter);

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
        android.widget.LinearLayout strip=findViewById(R.id.week);
        strip.removeAllViews();
        java.util.Calendar c=com.example.quanlychitieu.ui.KyHan.parse(ngayGiaoDich);
        c.add(java.util.Calendar.DAY_OF_MONTH,-((c.get(java.util.Calendar.DAY_OF_WEEK)+5)%7));
        java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.US);
        for(int i=0;i<7;i++){
            String day=fmt.format(c.getTime());
            android.widget.TextView item=new android.widget.TextView(this);
            item.setGravity(android.view.Gravity.CENTER);
            item.setText((i==6?"CN":"T"+(i+2))+"\n"+c.get(java.util.Calendar.DAY_OF_MONTH));
            item.setContentDescription(DateUtils.dinhDangHienThi(day));
            item.setTextSize(14);item.setFocusable(true);
            if(day.equals(ngayGiaoDich)){
                item.setBackgroundResource(R.drawable.selected);item.setTextColor(android.graphics.Color.WHITE);
            }else item.setTextColor(getColor(R.color.ink));
            item.setOnClickListener(v->{ngayGiaoDich=day;capNhatNgayHienThi();});
            strip.addView(item,new android.widget.LinearLayout.LayoutParams(0,Math.round(58*getResources().getDisplayMetrics().density),1));
            c.add(java.util.Calendar.DAY_OF_MONTH,1);
        }

        btnChonNgayGiaoDich.setText(
                DateUtils.dinhDangHienThi(ngayGiaoDich)
        );
    }
    private void hienThiDatePicker() {

        String[] parts = ngayGiaoDich.split("-");

        int nam = Integer.parseInt(parts[0]);

        int thang = Integer.parseInt(parts[1]) - 1;

        int ngay = Integer.parseInt(parts[2]);

        DatePickerDialog datePickerDialog =
                new DatePickerDialog(
                        this,

                        (view, year, month, dayOfMonth) -> {

                            ngayGiaoDich = String.format(
                                    Locale.US,
                                    "%04d-%02d-%02d",
                                    year,
                                    month + 1,
                                    dayOfMonth
                            );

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

        outState.putInt(
                KEY_LOAI_GIAO_DICH,
                layLoaiGiaoDich()
        );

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

        String soTienNhap =
                etSoTienGiaoDich.getText() == null
                        ? ""
                        : etSoTienGiaoDich.getText()
                        .toString().trim();

        if (soTienNhap.isEmpty()) {

            etSoTienGiaoDich.setError(
                    getString(R.string.loi_so_tien)
            );

            etSoTienGiaoDich.requestFocus();

            return;
        }

        long soTien;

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

        if (soTien <= 0) {

            etSoTienGiaoDich.setError(
                    getString(R.string.loi_so_tien)
            );

            etSoTienGiaoDich.requestFocus();

            return;
        }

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

        String ghiChu =
                etGhiChuGiaoDich.getText() == null
                        ? ""
                        : etGhiChuGiaoDich.getText()
                        .toString().trim();

        GiaoDich giaoDich = new GiaoDich(
                dangSua ? giaoDichId : 0,
                soTien,
                ngayGiaoDich,
                ghiChu.isEmpty() ? null : ghiChu,
                danhMuc.getId()
        );

        int viIndex = vi.getSelectedItemPosition();
        if (viIndex < 0 || viIndex >= idsVi.size()) {
            Toast.makeText(this, "Vui lòng chọn ví giao dịch", Toast.LENGTH_SHORT).show();
            return;
        }
        giaoDich.viId = idsVi.get(viIndex);
        btnLuuGiaoDich.setEnabled(false);

        boolean thanhCong;

        try {

            if (dangSua) {

                thanhCong =
                        giaoDichDB.update(giaoDich) > 0;

            } else {

                thanhCong =
                        giaoDichDB.insert(giaoDich) != -1;
            }

        } catch (SQLiteException e) {

            thanhCong = false;
        }

        if (!thanhCong) {

            Toast.makeText(
                    this,
                    R.string.loi_luu_giao_dich,
                    Toast.LENGTH_SHORT
            ).show();

            btnLuuGiaoDich.setEnabled(true);

            return;
        }

        Toast.makeText(
                this,
                dangSua ? R.string.sua_giao_dich_thanh_cong : R.string.them_giao_dich_thanh_cong,
                Toast.LENGTH_SHORT
        ).show();
        setResult(RESULT_OK);

        finish();
    }

    private boolean taiGiaoDichCanSua(boolean napDuLieu) {

        GiaoDich giaoDich;

        try {

            giaoDich = giaoDichDB.getById(giaoDichId);

        } catch (SQLiteException e) {

            giaoDich = null;
        }

        if (giaoDich == null) {

            Toast.makeText(
                    this,
                    R.string.loi_khong_tim_thay_giao_dich,
                    Toast.LENGTH_SHORT
            ).show();

            finish();

            return false;
        }

        tvTieuDeGiaoDichForm.setText(
                R.string.sua_giao_dich
        );

        if (!napDuLieu) {
            return true;
        }

        etSoTienGiaoDich.setText(
                String.valueOf(giaoDich.getSoTien())
        );

        etGhiChuGiaoDich.setText(
                giaoDich.getGhiChu()
        );

        ngayGiaoDich = giaoDich.getNgay();
        vi.setSelection(Math.max(0, idsVi.indexOf(giaoDich.viId)));

        capNhatNgayHienThi();

        if (giaoDich.getLoai() == DanhMuc.LOAI_THU) {

            rgLoaiGiaoDich.check(R.id.rbGiaoDichThu);

        } else {

            rgLoaiGiaoDich.check(R.id.rbGiaoDichChi);
        }

        taiDanhMucTheoLoai();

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