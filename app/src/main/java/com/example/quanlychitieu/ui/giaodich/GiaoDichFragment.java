package com.example.quanlychitieu.ui.giaodich;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.adapter.GiaoDichAdapter;
import com.example.quanlychitieu.database.GiaoDichDB;
import com.example.quanlychitieu.model.GiaoDich;
import com.example.quanlychitieu.utils.DateUtils;
import com.example.quanlychitieu.utils.MoneyUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GiaoDichFragment extends Fragment {

    private RecyclerView rvGiaoDich;
    private TextView tvGiaoDichTrong;

    private Spinner spThangGiaoDich;
    private Spinner spNamGiaoDich;

    private TextInputEditText etTimKiemGiaoDich;
    private MaterialButton btnThemGiaoDich;

    private GiaoDichAdapter giaoDichAdapter;
    private GiaoDichDB giaoDichDB;

    private TextWatcher timKiemWatcher;

    private AlertDialog dialogXoaGiaoDich;

    public GiaoDichFragment() {
        super(R.layout.fragment_giao_dich);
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

        khoiTaoRecyclerView();

        khoiTaoSpinnerThang();

        khoiTaoSpinnerNam();
    }

    private void anhXa(View view) {

        rvGiaoDich =
                view.findViewById(R.id.rvGiaoDich);

        tvGiaoDichTrong =
                view.findViewById(R.id.tvGiaoDichTrong);

        spThangGiaoDich =
                view.findViewById(R.id.spThangGiaoDich);

        spNamGiaoDich =
                view.findViewById(R.id.spNamGiaoDich);

        etTimKiemGiaoDich =
                view.findViewById(R.id.etTimKiemGiaoDich);

        btnThemGiaoDich =
                view.findViewById(R.id.btnThemGiaoDich);
    }

    private void khoiTaoDatabase() {

        giaoDichDB = new GiaoDichDB(requireContext());
    }

    private void khoiTaoRecyclerView() {

        giaoDichAdapter = new GiaoDichAdapter(

                new GiaoDichAdapter.OnGiaoDichActionListener() {

                    @Override
                    public void onSua(GiaoDich giaoDich) {

                        moManHinhSuaGiaoDich(giaoDich);
                    }

                    @Override
                    public void onXoa(GiaoDich giaoDich) {

                        hienThiDialogXoaGiaoDich(giaoDich);
                    }
                }
        );

        rvGiaoDich.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvGiaoDich.setAdapter(giaoDichAdapter);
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

        spThangGiaoDich.setAdapter(adapter);

        spThangGiaoDich.setSelection(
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

        spNamGiaoDich.setAdapter(adapter);

        spNamGiaoDich.setSelection(
                namHienTai - namBatDau
        );
    }

    private int layThangDaChon() {

        Object selectedItem =
                spThangGiaoDich.getSelectedItem();

        if (selectedItem instanceof Integer) {

            return (Integer) selectedItem;
        }

        return DateUtils.thangHienTai();
    }

    private int layNamDaChon() {

        Object selectedItem =
                spNamGiaoDich.getSelectedItem();

        if (selectedItem instanceof Integer) {

            return (Integer) selectedItem;
        }

        return DateUtils.namHienTai();
    }
    private String layTuKhoaTimKiem() {

        if (etTimKiemGiaoDich.getText() == null) {

            return "";
        }

        return etTimKiemGiaoDich.getText()
                .toString()
                .trim();
    }

    @Override
    public void onViewStateRestored(
            @Nullable Bundle savedInstanceState
    ) {

        super.onViewStateRestored(savedInstanceState);

        khoiTaoSuKien();
    }

    private void khoiTaoSuKien() {

        btnThemGiaoDich.setEnabled(true);

        btnThemGiaoDich.setOnClickListener(v -> {

            Intent intent = new Intent(
                    requireContext(),
                    ThemSuaGiaoDichActivity.class
            );

            startActivity(intent);
        });

        AdapterView.OnItemSelectedListener listener =
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {

                        taiDanhSachGiaoDich();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent
                    ) {
                    }
                };

        spThangGiaoDich.setOnItemSelectedListener(listener);

        spNamGiaoDich.setOnItemSelectedListener(listener);

        timKiemWatcher = new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {

                taiDanhSachGiaoDich();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };

        etTimKiemGiaoDich.addTextChangedListener(
                timKiemWatcher
        );
    }

    @Override
    public void onResume() {

        super.onResume();

        taiDanhSachGiaoDich();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {

        super.onHiddenChanged(hidden);

        if (!hidden && isResumed()) {

            taiDanhSachGiaoDich();
        }
    }

    private void taiDanhSachGiaoDich() {

        if (giaoDichDB == null
                || giaoDichAdapter == null) {

            return;
        }

        int thang = layThangDaChon();

        int nam = layNamDaChon();

        String tuKhoa = layTuKhoaTimKiem();

        try {

            List<GiaoDich> danhSach;

            if (tuKhoa.isEmpty()) {

                danhSach = giaoDichDB.getByThang(
                        thang,
                        nam
                );

            } else {

                danhSach = giaoDichDB.timKiem(
                        tuKhoa,
                        thang,
                        nam
                );
            }

            giaoDichAdapter.setData(danhSach);

            if (danhSach.isEmpty()) {

                if (tuKhoa.isEmpty()) {

                    tvGiaoDichTrong.setText(
                            R.string.gd_khong_co_du_lieu
                    );

                } else {

                    tvGiaoDichTrong.setText(
                            R.string.gd_khong_co_ket_qua
                    );
                }
            }

            capNhatTrangThaiRong(danhSach.isEmpty());

        } catch (SQLiteException e) {

            giaoDichAdapter.setData(
                    Collections.emptyList()
            );

            tvGiaoDichTrong.setText(
                    R.string.gd_loi_tai_du_lieu
            );

            capNhatTrangThaiRong(true);
        }
    }
    private void capNhatTrangThaiRong(boolean isEmpty) {

        if (isEmpty) {

            rvGiaoDich.setVisibility(View.GONE);

            tvGiaoDichTrong.setVisibility(View.VISIBLE);

        } else {

            rvGiaoDich.setVisibility(View.VISIBLE);

            tvGiaoDichTrong.setVisibility(View.GONE);
        }
    }

    private void moManHinhSuaGiaoDich(
            GiaoDich giaoDich
    ) {

        Intent intent = new Intent(
                requireContext(),
                ThemSuaGiaoDichActivity.class
        );

        intent.putExtra(
                ThemSuaGiaoDichActivity.EXTRA_GIAO_DICH_ID,
                giaoDich.getId()
        );

        startActivity(intent);
    }

    private void hienThiDialogXoaGiaoDich(
            GiaoDich giaoDich
    ) {

        AlertDialog dialog =
                new MaterialAlertDialogBuilder(requireContext())

                        .setTitle(R.string.xoa_giao_dich)

                        .setMessage(
                                getString(
                                        R.string.xac_nhan_xoa_giao_dich,
                                        giaoDich.getTenDanhMuc(),
                                        MoneyUtils.dinhDang(
                                                giaoDich.getSoTien()
                                        ),
                                        DateUtils.dinhDangHienThi(
                                                giaoDich.getNgay()
                                        )
                                )
                        )

                        .setNegativeButton(
                                R.string.huy,
                                null
                        )

                        .setPositiveButton(
                                R.string.xoa,
                                (d, which) -> xoaGiaoDich(giaoDich)
                        )

                        .create();

        dialogXoaGiaoDich = dialog;

        dialog.setOnDismissListener(d -> {

            if (dialogXoaGiaoDich == dialog) {

                dialogXoaGiaoDich = null;
            }
        });

        dialog.show();
    }

    private void xoaGiaoDich(GiaoDich giaoDich) {

        int ketQua;

        try {

            ketQua = giaoDichDB.delete(
                    giaoDich.getId()
            );

        } catch (SQLiteException e) {

            ketQua = -1;
        }

        if (ketQua > 0) {

            Toast.makeText(
                    requireContext(),
                    R.string.xoa_giao_dich_thanh_cong,
                    Toast.LENGTH_SHORT
            ).show();

            taiDanhSachGiaoDich();

        } else {

            Toast.makeText(
                    requireContext(),
                    R.string.loi_xoa_giao_dich,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    public void onDestroyView() {

        if (dialogXoaGiaoDich != null) {

            dialogXoaGiaoDich.dismiss();

            dialogXoaGiaoDich = null;
        }

        if (spThangGiaoDich != null) {

            spThangGiaoDich.setOnItemSelectedListener(null);
        }

        if (spNamGiaoDich != null) {

            spNamGiaoDich.setOnItemSelectedListener(null);
        }

        if (etTimKiemGiaoDich != null
                && timKiemWatcher != null) {

            etTimKiemGiaoDich.removeTextChangedListener(
                    timKiemWatcher
            );
        }

        if (btnThemGiaoDich != null) {

            btnThemGiaoDich.setOnClickListener(null);
        }

        if (rvGiaoDich != null) {

            rvGiaoDich.setAdapter(null);
        }

        rvGiaoDich = null;
        tvGiaoDichTrong = null;

        spThangGiaoDich = null;
        spNamGiaoDich = null;

        etTimKiemGiaoDich = null;
        btnThemGiaoDich = null;

        timKiemWatcher = null;

        giaoDichAdapter = null;
        giaoDichDB = null;

        super.onDestroyView();
    }
}