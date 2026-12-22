package com.example.quanlychitieu.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.model.DanhMuc;
import com.example.quanlychitieu.model.GiaoDich;
import com.example.quanlychitieu.utils.DateUtils;
import com.example.quanlychitieu.utils.MoneyUtils;

import java.util.ArrayList;
import java.util.List;

public class GiaoDichAdapter
        extends RecyclerView.Adapter<GiaoDichAdapter.GiaoDichViewHolder> {

    private final List<GiaoDich> danhSach = new ArrayList<>();

    private final OnGiaoDichActionListener listener;

    // Interface xử lý sự kiện Sửa và Xóa
    public interface OnGiaoDichActionListener {

        void onSua(GiaoDich giaoDich);

        void onXoa(GiaoDich giaoDich);
    }

    public GiaoDichAdapter() {
        this(null);
    }

    public GiaoDichAdapter(OnGiaoDichActionListener listener) {
        this.listener = listener;
    }

    // Cập nhật danh sách giao dịch
    public void setData(List<GiaoDich> danhSachMoi) {

        danhSach.clear();

        if (danhSachMoi != null) {
            danhSach.addAll(danhSachMoi);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GiaoDichViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_giao_dich,
                        parent,
                        false
                );

        return new GiaoDichViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull GiaoDichViewHolder holder,
            int position
    ) {

        GiaoDich giaoDich = danhSach.get(position);

        // Hiển thị tên danh mục
        holder.tvTenDanhMucGiaoDich.setText(
                giaoDich.getTenDanhMuc()
        );

        // Hiển thị ngày giao dịch
        holder.tvNgayGiaoDich.setText(
                DateUtils.dinhDangHienThi(
                        giaoDich.getNgay()
                )
        );

        // Định dạng số tiền
        String soTien = MoneyUtils.dinhDang(
                giaoDich.getSoTien()
        );

        int color;

        // Hiển thị số tiền và loại giao dịch
        if (giaoDich.getLoai() == DanhMuc.LOAI_THU) {

            holder.tvSoTienGiaoDich.setText(
                    "+" + soTien
            );

            holder.tvLoaiGiaoDich.setText(
                    R.string.loai_thu
            );

            color = ContextCompat.getColor(
                    holder.itemView.getContext(),
                    R.color.thu
            );

        } else {

            holder.tvSoTienGiaoDich.setText(
                    "-" + soTien
            );

            holder.tvLoaiGiaoDich.setText(
                    R.string.loai_chi
            );

            color = ContextCompat.getColor(
                    holder.itemView.getContext(),
                    R.color.chi
            );
        }

        // Áp dụng màu cho số tiền và loại giao dịch
        holder.tvSoTienGiaoDich.setTextColor(color);

        holder.tvLoaiGiaoDich.setTextColor(color);

        // Hiển thị ghi chú
        String ghiChu = giaoDich.getGhiChu();

        if (ghiChu == null || ghiChu.trim().isEmpty()) {

            holder.tvGhiChuGiaoDich.setText("");

            holder.tvGhiChuGiaoDich.setVisibility(
                    View.GONE
            );

        } else {

            holder.tvGhiChuGiaoDich.setText(ghiChu);

            holder.tvGhiChuGiaoDich.setVisibility(
                    View.VISIBLE
            );
        }

        // Kích hoạt nút khi Fragment cung cấp listener
        holder.btnSuaGiaoDich.setEnabled(listener != null);

        holder.btnXoaGiaoDich.setEnabled(listener != null);

// Sự kiện Sửa giao dịch
        holder.btnSuaGiaoDich.setOnClickListener(v -> {

            int currentPosition =
                    holder.getBindingAdapterPosition();

            if (listener != null
                    && currentPosition != RecyclerView.NO_POSITION) {

                listener.onSua(
                        danhSach.get(currentPosition)
                );
            }
        });

// Sự kiện Xóa giao dịch
        holder.btnXoaGiaoDich.setOnClickListener(v -> {

            int currentPosition =
                    holder.getBindingAdapterPosition();

            if (listener != null
                    && currentPosition != RecyclerView.NO_POSITION) {

                listener.onXoa(
                        danhSach.get(currentPosition)
                );
            }
        });
    }

    @Override
    public int getItemCount() {

        return danhSach.size();
    }

    // ViewHolder quản lý giao diện một giao dịch
    public static class GiaoDichViewHolder
            extends RecyclerView.ViewHolder {

        private final TextView tvTenDanhMucGiaoDich;
        private final TextView tvSoTienGiaoDich;
        private final TextView tvNgayGiaoDich;
        private final TextView tvLoaiGiaoDich;
        private final TextView tvGhiChuGiaoDich;

        private final ImageButton btnSuaGiaoDich;
        private final ImageButton btnXoaGiaoDich;

        public GiaoDichViewHolder(@NonNull View itemView) {

            super(itemView);

            tvTenDanhMucGiaoDich =
                    itemView.findViewById(
                            R.id.tvTenDanhMucGiaoDich
                    );

            tvSoTienGiaoDich =
                    itemView.findViewById(
                            R.id.tvSoTienGiaoDich
                    );

            tvNgayGiaoDich =
                    itemView.findViewById(
                            R.id.tvNgayGiaoDich
                    );

            tvLoaiGiaoDich =
                    itemView.findViewById(
                            R.id.tvLoaiGiaoDich
                    );

            tvGhiChuGiaoDich =
                    itemView.findViewById(
                            R.id.tvGhiChuGiaoDich
                    );

            btnSuaGiaoDich =
                    itemView.findViewById(
                            R.id.btnSuaGiaoDich
                    );

            btnXoaGiaoDich =
                    itemView.findViewById(
                            R.id.btnXoaGiaoDich
                    );
        }
    }
}