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
import android.database.sqlite.SQLiteException;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import com.example.quanlychitieu.utils.MoneyUtils;
import com.example.quanlychitieu.utils.DateUtils;
public class GiaoDichFragment extends Fragment {

    private RecyclerView rvGiaoDich;

    private TextView tvGiaoDichTrong;

    private GiaoDichAdapter giaoDichAdapter;

    private GiaoDichDB giaoDichDB;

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

        // Đóng Dialog khi Fragment bị hủy giao diện
        if (dialogXoaGiaoDich != null) {

            dialogXoaGiaoDich.dismiss();

            dialogXoaGiaoDich = null;
        }

        // Giải phóng Adapter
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
    private void moManHinhSuaGiaoDich(GiaoDich giaoDich) {

        Intent intent = new Intent(
                requireContext(),
                ThemSuaGiaoDichActivity.class
        );

        // Truyền ID giao dịch cần sửa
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

            // Xóa giao dịch theo ID
            ketQua = giaoDichDB.delete(
                    giaoDich.getId()
            );

        } catch (SQLiteException e) {

            ketQua = -1;
        }

        if (ketQua > 0) {

            // Thông báo xóa thành công
            Toast.makeText(
                    requireContext(),
                    R.string.xoa_giao_dich_thanh_cong,
                    Toast.LENGTH_SHORT
            ).show();

            // Cập nhật danh sách giao dịch
            taiDanhSachGiaoDich();

        } else {

            // Thông báo xóa thất bại
            Toast.makeText(
                    requireContext(),
                    R.string.loi_xoa_giao_dich,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}