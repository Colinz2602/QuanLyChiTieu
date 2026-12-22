package com.example.quanlychitieu.ui.danhmuc;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.adapter.DanhMucAdapter;
import com.example.quanlychitieu.database.DanhMucDB;
import com.example.quanlychitieu.model.DanhMuc;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteException;

public class DanhMucFragment extends Fragment {

    private RecyclerView rvDanhMuc;
    private TextView tvDanhMucTrong;
    private RadioGroup rgLoaiDanhMuc;
    private MaterialButton btnThemDanhMuc;

    private DanhMucAdapter danhMucAdapter;
    private DanhMucDB danhMucDB;

    private AlertDialog dialogDanhMuc;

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

        tvDanhMucTrong =
                view.findViewById(R.id.tvDanhMucTrong);

        rgLoaiDanhMuc =
                view.findViewById(R.id.rgLoaiDanhMuc);

        btnThemDanhMuc =
                view.findViewById(R.id.btnThemDanhMuc);
    }

    private void khoiTaoDatabase() {
        danhMucDB = new DanhMucDB(requireContext());
    }

    private void khoiTaoRecyclerView() {

        danhMucAdapter = new DanhMucAdapter(
                new DanhMucAdapter.OnDanhMucActionListener() {

                    @Override
                    public void onSua(DanhMuc danhMuc) {
                        hienThiDialogDanhMuc(danhMuc);
                    }

                    @Override
                    public void onXoa(DanhMuc danhMuc) {
                        hienThiDialogXoaDanhMuc(danhMuc);
                    }
                }
        );

        rvDanhMuc.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvDanhMuc.setAdapter(danhMucAdapter);
    }

    private void khoiTaoSuKien() {

        // Sự kiện lọc danh mục
        rgLoaiDanhMuc.setOnCheckedChangeListener(
                (group, checkedId) -> taiDanhSachDanhMuc()
        );

        // Kích hoạt nút Thêm danh mục
        btnThemDanhMuc.setEnabled(true);

        btnThemDanhMuc.setOnClickListener(
                v -> hienThiDialogDanhMuc(null)
        );
    }

    private void taiDanhSachDanhMuc() {

        List<DanhMuc> danhSach;

        int checkedId =
                rgLoaiDanhMuc.getCheckedRadioButtonId();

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

    // Hiển thị Dialog thêm danh mục
    private void hienThiDialogDanhMuc(
            @Nullable DanhMuc danhMucCu
    ) {

        boolean dangSua = danhMucCu != null;

        View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_danh_muc,
                null
        );

        TextInputEditText etTenDanhMuc =
                dialogView.findViewById(R.id.etTenDanhMuc);

        TextInputEditText etBieuTuongDanhMuc =
                dialogView.findViewById(R.id.etBieuTuongDanhMuc);

        RadioGroup rgLoaiDialog =
                dialogView.findViewById(R.id.rgLoaiDialog);

        if (dangSua) {

            // Hiển thị dữ liệu hiện tại
            etTenDanhMuc.setText(danhMucCu.getTen());

            etBieuTuongDanhMuc.setText(
                    danhMucCu.getBieuTuong()
            );

            // Chọn đúng loại danh mục cũ
            if (danhMucCu.getLoai() == DanhMuc.LOAI_THU) {
                rgLoaiDialog.check(R.id.rbDialogThu);
            } else {
                rgLoaiDialog.check(R.id.rbDialogChi);
            }

            // Không đổi loại nếu danh mục đang có giao dịch
            if (danhMucDB.coGiaoDich(danhMucCu.getId())) {

                dialogView.findViewById(R.id.rbDialogThu)
                        .setEnabled(false);

                dialogView.findViewById(R.id.rbDialogChi)
                        .setEnabled(false);
            }

        } else {

            // Chế độ thêm: chọn loại theo bộ lọc hiện tại
            if (rgLoaiDanhMuc.getCheckedRadioButtonId()
                    == R.id.rbThu) {

                rgLoaiDialog.check(R.id.rbDialogThu);

            } else {

                rgLoaiDialog.check(R.id.rbDialogChi);
            }
        }

        AlertDialog dialog =
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(
                                dangSua
                                        ? R.string.sua_danh_muc
                                        : R.string.them_danh_muc
                        )
                        .setView(dialogView)
                        .setNegativeButton(R.string.huy, null)
                        .setPositiveButton(R.string.luu, null)
                        .create();

        dialogDanhMuc = dialog;

        dialog.setOnDismissListener(d -> {

            if (dialogDanhMuc == dialog) {
                dialogDanhMuc = null;
            }
        });

        dialog.show();

        // Xử lý nút Lưu
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String ten = etTenDanhMuc.getText() == null
                            ? ""
                            : etTenDanhMuc.getText()
                            .toString().trim();

                    String bieuTuong =
                            etBieuTuongDanhMuc.getText() == null
                                    ? ""
                                    : etBieuTuongDanhMuc.getText()
                                    .toString().trim();

                    // Kiểm tra tên danh mục
                    if (ten.isEmpty()) {

                        etTenDanhMuc.setError(
                                getString(R.string.loi_ten_danh_muc)
                        );

                        etTenDanhMuc.requestFocus();

                        return;
                    }

                    // Xác định loại danh mục
                    int loai =
                            rgLoaiDialog.getCheckedRadioButtonId()
                                    == R.id.rbDialogThu
                                    ? DanhMuc.LOAI_THU
                                    : DanhMuc.LOAI_CHI;

                    // Bảo vệ loại của giao dịch đã tồn tại
                    if (dangSua
                            && loai != danhMucCu.getLoai()
                            && danhMucDB.coGiaoDich(
                            danhMucCu.getId()
                    )) {

                        Toast.makeText(
                                requireContext(),
                                R.string.loi_doi_loai_danh_muc,
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    // Biểu tượng mặc định
                    if (bieuTuong.isEmpty()) {
                        bieuTuong = "📁";
                    }

                    // Giữ nguyên ID khi sửa
                    int id = dangSua
                            ? danhMucCu.getId()
                            : 0;

                    DanhMuc danhMuc = new DanhMuc(
                            id,
                            ten,
                            loai,
                            bieuTuong
                    );

                    boolean thanhCong;

                    if (dangSua) {

                        // Cập nhật danh mục hiện tại
                        thanhCong =
                                danhMucDB.update(danhMuc) > 0;

                    } else {

                        // Thêm danh mục mới
                        thanhCong =
                                danhMucDB.insert(danhMuc) != -1;
                    }

                    if (!thanhCong) {

                        etTenDanhMuc.setError(
                                getString(R.string.loi_luu_danh_muc)
                        );

                        etTenDanhMuc.requestFocus();

                        return;
                    }

                    Toast.makeText(
                            requireContext(),
                            dangSua
                                    ? R.string.sua_danh_muc_thanh_cong
                                    : R.string.them_danh_muc_thanh_cong,
                            Toast.LENGTH_SHORT
                    ).show();

                    dialog.dismiss();

                    capNhatSauKhiLuu(loai);
                });
    }

    // Cập nhật danh sách sau khi lưu thành công
    private void capNhatSauKhiLuu(int loai) {

        int checkedId =
                rgLoaiDanhMuc.getCheckedRadioButtonId();

        if (checkedId == R.id.rbThu
                && loai == DanhMuc.LOAI_CHI) {

            rgLoaiDanhMuc.check(R.id.rbChi);

        } else if (checkedId == R.id.rbChi
                && loai == DanhMuc.LOAI_THU) {

            rgLoaiDanhMuc.check(R.id.rbThu);

        } else {

            taiDanhSachDanhMuc();
        }
    }
    private void hienThiDialogXoaDanhMuc(DanhMuc danhMuc) {

        // Chặn xóa danh mục đang được sử dụng
        if (danhMucDB.coGiaoDich(danhMuc.getId())) {

            Toast.makeText(
                    requireContext(),
                    R.string.loi_danh_muc_dang_dung,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Hiển thị Dialog xác nhận
        AlertDialog dialog =
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.xoa)
                        .setMessage(
                                getString(
                                        R.string.xac_nhan_xoa_danh_muc,
                                        danhMuc.getTen()
                                )
                        )
                        .setNegativeButton(R.string.huy, null)
                        .setPositiveButton(
                                R.string.xoa,
                                (d, which) -> xoaDanhMuc(danhMuc)
                        )
                        .create();

        dialogDanhMuc = dialog;

        dialog.setOnDismissListener(d -> {

            if (dialogDanhMuc == dialog) {
                dialogDanhMuc = null;
            }
        });

        dialog.show();
    }

    @Override
    public void onDestroyView() {

        if (dialogDanhMuc != null) {
            dialogDanhMuc.dismiss();
            dialogDanhMuc = null;
        }

        if (rgLoaiDanhMuc != null) {
            rgLoaiDanhMuc.setOnCheckedChangeListener(null);
        }

        if (rvDanhMuc != null) {
            rvDanhMuc.setAdapter(null);
        }

        rvDanhMuc = null;
        tvDanhMucTrong = null;
        rgLoaiDanhMuc = null;
        btnThemDanhMuc = null;
        danhMucAdapter = null;
        danhMucDB = null;

        super.onDestroyView();
    }
    private void xoaDanhMuc(DanhMuc danhMuc) {

        int ketQua;

        try {

            ketQua = danhMucDB.delete(
                    danhMuc.getId()
            );

        } catch (SQLiteConstraintException e) {

            // Khóa ngoại ngăn xóa danh mục đang được sử dụng
            ketQua = -1;

        } catch (SQLiteException e) {

            Toast.makeText(
                    requireContext(),
                    R.string.loi_xoa_danh_muc,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (ketQua > 0) {

            // Xóa thành công
            Toast.makeText(
                    requireContext(),
                    R.string.xoa_danh_muc_thanh_cong,
                    Toast.LENGTH_SHORT
            ).show();

            // Cập nhật lại danh sách theo bộ lọc hiện tại
            taiDanhSachDanhMuc();

        } else if (ketQua == -1) {

            // Danh mục đang được giao dịch sử dụng
            Toast.makeText(
                    requireContext(),
                    R.string.loi_danh_muc_dang_dung,
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            // Không tìm thấy danh mục cần xóa
            Toast.makeText(
                    requireContext(),
                    R.string.loi_xoa_danh_muc,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}