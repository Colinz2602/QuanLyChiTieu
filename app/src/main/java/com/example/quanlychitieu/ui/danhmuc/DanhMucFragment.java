package com.example.quanlychitieu.ui.danhmuc;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.adapter.DanhMucAdapter;
import com.example.quanlychitieu.database.DanhMucDB;
import com.example.quanlychitieu.model.DanhMuc;

import java.util.List;

public class DanhMucFragment extends Fragment {

    private RecyclerView rvDanhMuc;
    private TextView tvDanhMucTrong;
    private RadioGroup rgLoaiDanhMuc;

    private DanhMucAdapter danhMucAdapter;
    private DanhMucDB danhMucDB;

    public DanhMucFragment() {
        super(R.layout.fragment_danh_muc);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        anhXa(view);
        khoiTaoDatabase();
        khoiTaoRecyclerView();
    }

    @Override
    public void onViewStateRestored(
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewStateRestored(savedInstanceState);

        khoiTaoSuKien();
        taiDanhSachDanhMuc();
    }

    private void anhXa(View view) {
        rvDanhMuc = view.findViewById(R.id.rvDanhMuc);
        tvDanhMucTrong = view.findViewById(R.id.tvDanhMucTrong);
        rgLoaiDanhMuc = view.findViewById(R.id.rgLoaiDanhMuc);
    }

    private void khoiTaoDatabase() {
        danhMucDB = new DanhMucDB(requireContext());
    }

    private void khoiTaoRecyclerView() {

        danhMucAdapter = new DanhMucAdapter();

        rvDanhMuc.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvDanhMuc.setAdapter(danhMucAdapter);
    }

    private void khoiTaoSuKien() {

        rgLoaiDanhMuc.setOnCheckedChangeListener(
                (group, checkedId) -> taiDanhSachDanhMuc()
        );
    }

    private void taiDanhSachDanhMuc() {

        List<DanhMuc> danhSach;

        int checkedId = rgLoaiDanhMuc.getCheckedRadioButtonId();

        if (checkedId == R.id.rbThu) {

            danhSach = danhMucDB.getAllByLoai(
                    DanhMuc.LOAI_THU
            );

        } else if (checkedId == R.id.rbChi) {

            danhSach = danhMucDB.getAllByLoai(
                    DanhMuc.LOAI_CHI
            );

        } else {

            danhSach = danhMucDB.getAll();
        }

        danhMucAdapter.setData(danhSach);

        capNhatTrangThaiRong(danhSach.isEmpty());
    }

    private void capNhatTrangThaiRong(boolean isEmpty) {

        if (isEmpty) {
            rvDanhMuc.setVisibility(View.GONE);
            tvDanhMucTrong.setVisibility(View.VISIBLE);
        } else {
            rvDanhMuc.setVisibility(View.VISIBLE);
            tvDanhMucTrong.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {

        if (rgLoaiDanhMuc != null) {
            rgLoaiDanhMuc.setOnCheckedChangeListener(null);
        }

        if (rvDanhMuc != null) {
            rvDanhMuc.setAdapter(null);
        }

        rvDanhMuc = null;
        tvDanhMucTrong = null;
        rgLoaiDanhMuc = null;
        danhMucAdapter = null;
        danhMucDB = null;

        super.onDestroyView();
    }
}