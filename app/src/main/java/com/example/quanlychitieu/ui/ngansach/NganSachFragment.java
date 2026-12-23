package com.example.quanlychitieu.ui.ngansach;

import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteException;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.database.GiaoDichDB;
import com.example.quanlychitieu.database.NganSachDB;
import com.example.quanlychitieu.model.NganSach;
import com.example.quanlychitieu.utils.DateUtils;
import com.example.quanlychitieu.utils.MoneyUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class NganSachFragment extends Fragment {

    private Spinner spThangNganSach;
    private Spinner spNamNganSach;

    private TextView tvHanMucHienTai;
    private TextView tvDaChiNganSach;
    private TextView tvConLaiNganSach;
    private TextView tvTyLeNganSach;
    private TextView tvTrangThaiNganSach;

    private ProgressBar progressNganSach;
    private TextInputEditText etHanMucNganSach;
    private MaterialButton btnLuuNganSach;

    private NganSachDB nganSachDB;
    private GiaoDichDB giaoDichDB;

    private ColorStateList mauTrangThaiMacDinh;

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
        view.findViewById(R.id.goBack).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());
        khoiTaoDatabase();
        khoiTaoSpinnerThang();
        khoiTaoSpinnerNam();
    }

    private void anhXa(View view) {

        spThangNganSach =
                view.findViewById(R.id.spThangNganSach);

        spNamNganSach =
                view.findViewById(R.id.spNamNganSach);

        tvHanMucHienTai =
                view.findViewById(R.id.tvHanMucHienTai);

        tvDaChiNganSach =
                view.findViewById(R.id.tvDaChiNganSach);

        tvConLaiNganSach =
                view.findViewById(R.id.tvConLaiNganSach);

        tvTyLeNganSach =
                view.findViewById(R.id.tvTyLeNganSach);

        tvTrangThaiNganSach =
                view.findViewById(R.id.tvTrangThaiNganSach);

        progressNganSach =
                view.findViewById(R.id.progressNganSach);

        etHanMucNganSach =
                view.findViewById(R.id.etHanMucNganSach);

        btnLuuNganSach =
                view.findViewById(R.id.btnLuuNganSach);

        mauTrangThaiMacDinh =
                tvTrangThaiNganSach.getTextColors();
    }

    private void khoiTaoDatabase() {

        nganSachDB = new NganSachDB(requireContext());

        giaoDichDB = new GiaoDichDB(requireContext());
    }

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

        spThangNganSach.setSelection(
                (com.example.quanlychitieu.ui.LocalAccount.isDemo() ? 12 : DateUtils.thangHienTai()) - 1
        );
    }

    private void khoiTaoSpinnerNam() {

        List<Integer> danhSachNam = new ArrayList<>();

        int namHienTai = com.example.quanlychitieu.ui.LocalAccount.isDemo() ? 2026 : DateUtils.namHienTai();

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

        spNamNganSach.setSelection(
                namHienTai - namBatDau
        );
    }

    private int layThangDaChon() {

        Object selectedItem =
                spThangNganSach.getSelectedItem();

        if (selectedItem instanceof Integer) {
            return (Integer) selectedItem;
        }

        return DateUtils.thangHienTai();
    }

    private int layNamDaChon() {

        Object selectedItem =
                spNamNganSach.getSelectedItem();

        if (selectedItem instanceof Integer) {
            return (Integer) selectedItem;
        }

        return DateUtils.namHienTai();
    }

    private void khoiTaoSuKien() {

        btnLuuNganSach.setEnabled(true);

        btnLuuNganSach.setOnClickListener(
                v -> luuNganSach()
        );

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

    @Override
    public void onViewStateRestored(
            @Nullable Bundle savedInstanceState
    ) {

        super.onViewStateRestored(savedInstanceState);

        thangDangHienThi = layThangDaChon();

        namDangHienThi = layNamDaChon();

        khoiTaoSuKien();
    }

    @Override
    public void onResume() {

        super.onResume();

        if (nganSachDB != null && giaoDichDB != null) {
            taiNganSach();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {

        super.onHiddenChanged(hidden);

        if (!hidden
                && isResumed()
                && nganSachDB != null
                && giaoDichDB != null) {

            taiNganSach();
        }
    }

    private void capNhatKhiDoiKy() {

        int thang = layThangDaChon();

        int nam = layNamDaChon();

        if (thang == thangDangHienThi
                && nam == namDangHienThi) {

            return;
        }

        thangDangHienThi = thang;

        namDangHienThi = nam;

        etHanMucNganSach.setText("");

        etHanMucNganSach.setError(null);

        taiNganSach();
    }

    private void luuNganSach() {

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

        if (hanMuc <= 0) {

            etHanMucNganSach.setError(
                    getString(R.string.loi_han_muc)
            );

            etHanMucNganSach.requestFocus();

            return;
        }

        int thang = layThangDaChon();

        int nam = layNamDaChon();

        NganSach nganSach = new NganSach(
                0,
                thang,
                nam,
                hanMuc,
                null
        );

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

        etHanMucNganSach.setText("");

        etHanMucNganSach.setError(null);

        taiNganSach();

        Toast.makeText(
                requireContext(),
                R.string.luu_ngan_sach_thanh_cong,
                Toast.LENGTH_SHORT
        ).show();
    }
    private void taiNganSach() {

        int thang = layThangDaChon();

        int nam = layNamDaChon();

        NganSach nganSach;

        long tongChi;

        try {

            nganSach = nganSachDB.getByThang(
                    thang,
                    nam,
                    null
            );

            tongChi = giaoDichDB.tongTheoLoai(
                    0,
                    thang,
                    nam
            );

        } catch (SQLiteException e) {

            hienThiLoiTaiDuLieu();

            return;
        }

        tvDaChiNganSach.setText(
                getString(
                        R.string.ns_da_chi,
                        MoneyUtils.dinhDang(tongChi)
                )
        );

        if (nganSach == null) {

            hienThiChuaDatNganSach();

            return;
        }

        long hanMuc = nganSach.getHanMuc();

        tvHanMucHienTai.setText(
                MoneyUtils.dinhDang(hanMuc)
        );

        capNhatTienDoNganSach(hanMuc, tongChi);
    }

    private void hienThiChuaDatNganSach() {

        tvHanMucHienTai.setText(
                R.string.chua_dat_ngan_sach
        );

        tvConLaiNganSach.setText(
                R.string.ns_con_lai_trong
        );

        tvTyLeNganSach.setText(
                R.string.ns_ty_le_trong
        );

        progressNganSach.setProgress(0);

        progressNganSach.setVisibility(View.GONE);

        tvTrangThaiNganSach.setText(
                R.string.ns_trang_thai_chua_dat
        );

        tvTrangThaiNganSach.setTextColor(
                mauTrangThaiMacDinh
        );
    }

    private void capNhatTienDoNganSach(
            long hanMuc,
            long tongChi
    ) {

        long conLai = Math.max(0L, hanMuc - tongChi);

        tvConLaiNganSach.setText(
                getString(
                        R.string.ns_con_lai,
                        MoneyUtils.dinhDang(conLai)
                )
        );

        double tyLe = tongChi * 100.0 / hanMuc;

        tvTyLeNganSach.setText(
                getString(R.string.ns_ty_le, tyLe)
        );

        int tienDo = (int) Math.min(100, tyLe);

        progressNganSach.setVisibility(View.VISIBLE);

        progressNganSach.setProgress(tienDo);

        long nguongCanhBao = hanMuc - hanMuc / 5;

        if (tongChi > hanMuc) {

            long soTienVuot = tongChi - hanMuc;

            progressNganSach.setProgressTintList(
                    ColorStateList.valueOf(
                            requireContext().getColor(R.color.chi)
                    )
            );

            tvTrangThaiNganSach.setTextColor(
                    requireContext().getColor(R.color.chi)
            );

            tvTrangThaiNganSach.setText(
                    getString(
                            R.string.ns_trang_thai_vuot,
                            MoneyUtils.dinhDang(soTienVuot)
                    )
            );

        } else if (tongChi >= nguongCanhBao) {

            progressNganSach.setProgressTintList(
                    ColorStateList.valueOf(requireContext().getColor(R.color.canh_bao))
            );

            tvTrangThaiNganSach.setTextColor(
                    requireContext().getColor(R.color.canh_bao)
            );

            tvTrangThaiNganSach.setText(
                    R.string.ns_trang_thai_canh_bao
            );

        } else {

            progressNganSach.setProgressTintList(
                    ColorStateList.valueOf(requireContext().getColor(R.color.thu))
            );

            tvTrangThaiNganSach.setTextColor(
                    requireContext().getColor(R.color.thu)
            );

            tvTrangThaiNganSach.setText(
                    R.string.ns_trang_thai_binh_thuong
            );
        }
    }

    private void hienThiLoiTaiDuLieu() {

        tvHanMucHienTai.setText(
                R.string.loi_tai_ngan_sach
        );

        tvDaChiNganSach.setText(
                R.string.ns_da_chi_trong
        );

        tvConLaiNganSach.setText(
                R.string.ns_con_lai_trong
        );

        tvTyLeNganSach.setText(
                R.string.ns_ty_le_trong
        );

        progressNganSach.setProgress(0);

        progressNganSach.setVisibility(View.GONE);

        tvTrangThaiNganSach.setText(
                R.string.ns_trang_thai_loi
        );

        tvTrangThaiNganSach.setTextColor(
                mauTrangThaiMacDinh
        );
    }

    @Override
    public void onDestroyView() {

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
        tvDaChiNganSach = null;
        tvConLaiNganSach = null;
        tvTyLeNganSach = null;
        tvTrangThaiNganSach = null;

        progressNganSach = null;
        etHanMucNganSach = null;
        btnLuuNganSach = null;

        nganSachDB = null;
        giaoDichDB = null;

        mauTrangThaiMacDinh = null;

        thangDangHienThi = -1;
        namDangHienThi = -1;

        super.onDestroyView();
    }
}