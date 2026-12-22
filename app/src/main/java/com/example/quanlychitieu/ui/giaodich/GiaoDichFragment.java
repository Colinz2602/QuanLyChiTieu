package com.example.quanlychitieu.ui.giaodich;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.adapter.GiaoDichAdapter;
import com.example.quanlychitieu.database.GiaoDichDB;
import com.example.quanlychitieu.model.GiaoDich;

import java.util.List;
import android.content.Intent;

import com.google.android.material.button.MaterialButton;
public class GiaoDichFragment extends Fragment {

    private RecyclerView rvGiaoDich;

    private TextView tvGiaoDichTrong;

    private GiaoDichAdapter giaoDichAdapter;

    private GiaoDichDB giaoDichDB;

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

        khoiTaoDatabase();

        khoiTaoRecyclerView();

        khoiTaoSuKien(view);
    }

    @Override
    public void onResume() {

        super.onResume();

        // Tải lại danh sách khi quay lại màn hình
        taiDanhSachGiaoDich();
    }

    private void anhXa(View view) {

        rvGiaoDich =
                view.findViewById(R.id.rvGiaoDich);

        tvGiaoDichTrong =
                view.findViewById(R.id.tvGiaoDichTrong);
    }

    private void khoiTaoDatabase() {

        giaoDichDB = new GiaoDichDB(requireContext());
    }

    private void khoiTaoRecyclerView() {

        giaoDichAdapter = new GiaoDichAdapter();

        rvGiaoDich.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvGiaoDich.setAdapter(giaoDichAdapter);
    }

    private void taiDanhSachGiaoDich() {

        List<GiaoDich> danhSach = giaoDichDB.getAll();

        giaoDichAdapter.setData(danhSach);

        capNhatTrangThaiRong(danhSach.isEmpty());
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

    @Override
    public void onDestroyView() {

        if (rvGiaoDich != null) {
            rvGiaoDich.setAdapter(null);
        }

        rvGiaoDich = null;

        tvGiaoDichTrong = null;

        giaoDichAdapter = null;

        giaoDichDB = null;

        super.onDestroyView();
    }
    private void khoiTaoSuKien(View view) {

        MaterialButton btnThemGiaoDich =
                view.findViewById(R.id.btnThemGiaoDich);

        // Kích hoạt nút Thêm giao dịch
        btnThemGiaoDich.setEnabled(true);

        // Mở Activity thêm giao dịch
        btnThemGiaoDich.setOnClickListener(v -> {

            Intent intent = new Intent(
                    requireContext(),
                    ThemSuaGiaoDichActivity.class
            );

            startActivity(intent);
        });
    }
}