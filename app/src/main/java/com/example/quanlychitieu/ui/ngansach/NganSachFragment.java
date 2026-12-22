package com.example.quanlychitieu.ui.ngansach;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.utils.DateUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import android.database.sqlite.SQLiteException;
import android.widget.Toast;

import com.example.quanlychitieu.database.NganSachDB;
import com.example.quanlychitieu.model.NganSach;
import com.example.quanlychitieu.utils.MoneyUtils;
import android.widget.AdapterView;
public class NganSachFragment extends Fragment {

    private Spinner spThangNganSach;

    private Spinner spNamNganSach;

    private TextView tvHanMucHienTai;

    private TextInputEditText etHanMucNganSach;

    private MaterialButton btnLuuNganSach;

    private NganSachDB nganSachDB;
    private int thangDangHienThi = -1;

    private int namDangHienThi = -1;
    public NganSachFragment() {
        super(R.layout.fragment_ngan_sach);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {

        super.onViewCreated(view, savedInstanceState);

        anhXa(view);

        khoiTaoDatabase();

        khoiTaoSpinnerThang();

        khoiTaoSpinnerNam();
    }

    // Ánh xạ các thành phần giao diện
    private void anhXa(View view) {

        spThangNganSach =
                view.findViewById(R.id.spThangNganSach);

        spNamNganSach =
                view.findViewById(R.id.spNamNganSach);

        tvHanMucHienTai =
                view.findViewById(R.id.tvHanMucHienTai);

        etHanMucNganSach =
                view.findViewById(R.id.etHanMucNganSach);

        btnLuuNganSach =
                view.findViewById(R.id.btnLuuNganSach);
    }

    // Khởi tạo Spinner tháng
    private void khoiTaoSpinnerThang() {

        List<Integer> danhSachThang = new ArrayList<>();

        for (int thang = 1; thang <= 12; thang++) {

            danhSachThang.add(thang);
        }

        ArrayAdapter<Integer> adapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        danhSachThang
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spThangNganSach.setAdapter(adapter);

        // Mặc định chọn tháng hiện tại
        spThangNganSach.setSelection(
                DateUtils.thangHienTai() - 1
        );
    }

    // Khởi tạo Spinner năm
    private void khoiTaoSpinnerNam() {

        List<Integer> danhSachNam = new ArrayList<>();

        int namHienTai = DateUtils.namHienTai();

        int namBatDau = namHienTai - 5;

        int namKetThuc = namHienTai + 5;

        for (int nam = namBatDau;
             nam <= namKetThuc;
             nam++) {

            danhSachNam.add(nam);
        }

        ArrayAdapter<Integer> adapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        danhSachNam
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spNamNganSach.setAdapter(adapter);

        // Mặc định chọn năm hiện tại
        spNamNganSach.setSelection(
                namHienTai - namBatDau
        );
    }

    // Lấy tháng đang chọn
    private int layThangDaChon() {

        Object selectedItem =
                spThangNganSach.getSelectedItem();

        if (selectedItem instanceof Integer) {

            return (Integer) selectedItem;
        }

        return DateUtils.thangHienTai();
    }

    // Lấy năm đang chọn
    private int layNamDaChon() {

        Object selectedItem =
                spNamNganSach.getSelectedItem();

        if (selectedItem instanceof Integer) {

            return (Integer) selectedItem;
        }

        return DateUtils.namHienTai();
    }

    @Override
    public void onDestroyView() {

        // Giải phóng Listener
        if (spThangNganSach != null) {

            spThangNganSach.setOnItemSelectedListener(null);
        }

        if (spNamNganSach != null) {

            spNamNganSach.setOnItemSelectedListener(null);
        }

        if (btnLuuNganSach != null) {

            btnLuuNganSach.setOnClickListener(null);
        }

        spThangNganSach = null;

        spNamNganSach = null;

        tvHanMucHienTai = null;

        etHanMucNganSach = null;

        btnLuuNganSach = null;

        nganSachDB = null;

        thangDangHienThi = -1;

        namDangHienThi = -1;

        super.onDestroyView();
    }

    private void khoiTaoDatabase() {

        nganSachDB = new NganSachDB(requireContext());
    }

    private void khoiTaoSuKien() {

        // Kích hoạt nút Lưu ngân sách
        btnLuuNganSach.setEnabled(true);

        btnLuuNganSach.setOnClickListener(
                v -> luuNganSach()
        );

        // Listener dùng chung cho Spinner tháng và năm
        AdapterView.OnItemSelectedListener listener =
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {

                        capNhatKhiDoiKy();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent
                    ) {
                    }
                };

        spThangNganSach.setOnItemSelectedListener(listener);

        spNamNganSach.setOnItemSelectedListener(listener);
    }

    private void luuNganSach() {

        // Lấy hạn mức người dùng nhập
        String hanMucNhap =
                etHanMucNganSach.getText() == null
                        ? ""
                        : etHanMucNganSach.getText()
                        .toString().trim();

        if (hanMucNhap.isEmpty()) {

            etHanMucNganSach.setError(
                    getString(R.string.loi_han_muc)
            );

            etHanMucNganSach.requestFocus();

            return;
        }

        long hanMuc;

        try {

            hanMuc = Long.parseLong(hanMucNhap);

        } catch (NumberFormatException e) {

            etHanMucNganSach.setError(
                    getString(
                            R.string.loi_so_tien_khong_hop_le
                    )
            );

            etHanMucNganSach.requestFocus();

            return;
        }

        // Hạn mức phải lớn hơn 0
        if (hanMuc <= 0) {

            etHanMucNganSach.setError(
                    getString(R.string.loi_han_muc)
            );

            etHanMucNganSach.requestFocus();

            return;
        }

        // Lấy tháng và năm được chọn
        int thang = layThangDaChon();

        int nam = layNamDaChon();

        // Tạo ngân sách tổng
        NganSach nganSach = new NganSach(
                0,
                thang,
                nam,
                hanMuc,
                null
        );

        // Ngăn nhấn Lưu liên tục
        btnLuuNganSach.setEnabled(false);

        boolean thanhCong;

        try {

            thanhCong = nganSachDB.datNganSach(nganSach);

        } catch (SQLiteException e) {

            thanhCong = false;
        }

        btnLuuNganSach.setEnabled(true);

        if (!thanhCong) {

            Toast.makeText(
                    requireContext(),
                    R.string.loi_luu_ngan_sach,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Tải lại hạn mức thực tế từ SQLite
        taiNganSach();

        // Xóa nội dung ô nhập
        etHanMucNganSach.setText("");

        Toast.makeText(
                requireContext(),
                R.string.luu_ngan_sach_thanh_cong,
                Toast.LENGTH_SHORT
        ).show();
    }
    @Override
    public void onViewStateRestored(
            @Nullable Bundle savedInstanceState
    ) {

        super.onViewStateRestored(savedInstanceState);

        thangDangHienThi = layThangDaChon();

        namDangHienThi = layNamDaChon();

        khoiTaoSuKien();

        taiNganSach();
    }

    private void capNhatKhiDoiKy() {

        int thang = layThangDaChon();

        int nam = layNamDaChon();

        // Không tải lại nếu tháng và năm không thay đổi
        if (thang == thangDangHienThi
                && nam == namDangHienThi) {

            return;
        }

        thangDangHienThi = thang;

        namDangHienThi = nam;

        // Xóa hạn mức đang nhập của kỳ trước
        etHanMucNganSach.setText("");

        etHanMucNganSach.setError(null);

        // Tải ngân sách của tháng/năm mới
        taiNganSach();
    }

    private void taiNganSach() {

        int thang = layThangDaChon();

        int nam = layNamDaChon();

        NganSach nganSach;

        try {

            // null tương ứng với ngân sách tổng
            nganSach = nganSachDB.getByThang(
                    thang,
                    nam,
                    null
            );

        } catch (SQLiteException e) {

            tvHanMucHienTai.setText(
                    R.string.loi_tai_ngan_sach
            );

            return;
        }

        if (nganSach == null) {

            // Tháng này chưa được đặt ngân sách
            tvHanMucHienTai.setText(
                    R.string.chua_dat_ngan_sach
            );

        } else {

            // Hiển thị hạn mức đã lưu trong SQLite
            tvHanMucHienTai.setText(
                    MoneyUtils.dinhDang(
                            nganSach.getHanMuc()
                    )
            );
        }
    }
}