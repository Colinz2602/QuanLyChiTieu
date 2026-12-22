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

import java.util.ArrayList;
import java.util.List;

public class DanhMucAdapter
        extends RecyclerView.Adapter<DanhMucAdapter.DanhMucViewHolder> {

    private final List<DanhMuc> danhSach = new ArrayList<>();

    private final OnDanhMucActionListener listener;

    // Interface xử lý sự kiện Sửa và Xóa
    public interface OnDanhMucActionListener {

        void onSua(DanhMuc danhMuc);

        void onXoa(DanhMuc danhMuc);
    }

    public DanhMucAdapter() {
        this(null);
    }

    public DanhMucAdapter(OnDanhMucActionListener listener) {
        this.listener = listener;
    }

    // Cập nhật dữ liệu danh mục
    public void setData(List<DanhMuc> danhSachMoi) {

        danhSach.clear();

        if (danhSachMoi != null) {
            danhSach.addAll(danhSachMoi);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DanhMucViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_danh_muc, parent, false);

        return new DanhMucViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull DanhMucViewHolder holder,
            int position
    ) {
        DanhMuc danhMuc = danhSach.get(position);

        // Hiển thị biểu tượng
        String bieuTuong = danhMuc.getBieuTuong();

        if (bieuTuong == null || bieuTuong.trim().isEmpty()) {
            bieuTuong = "📁";
        }

        holder.tvBieuTuong.setText(bieuTuong);

        // Hiển thị tên danh mục
        holder.tvTenDanhMuc.setText(danhMuc.getTen());

        // Hiển thị loại danh mục và màu tương ứng
        if (danhMuc.getLoai() == DanhMuc.LOAI_THU) {

            holder.tvLoaiDanhMuc.setText(R.string.loai_thu);

            holder.tvLoaiDanhMuc.setTextColor(
                    ContextCompat.getColor(
                            holder.itemView.getContext(),
                            R.color.thu
                    )
            );

        } else {

            holder.tvLoaiDanhMuc.setText(R.string.loai_chi);

            holder.tvLoaiDanhMuc.setTextColor(
                    ContextCompat.getColor(
                            holder.itemView.getContext(),
                            R.color.chi
                    )
            );
        }

        // Kích hoạt nút khi Fragment đã cung cấp listener
        holder.btnSuaDanhMuc.setEnabled(listener != null);
        holder.btnXoaDanhMuc.setEnabled(listener != null);

        // Sự kiện Sửa danh mục
        holder.btnSuaDanhMuc.setOnClickListener(v -> {

            int currentPosition =
                    holder.getBindingAdapterPosition();

            if (listener != null
                    && currentPosition != RecyclerView.NO_POSITION) {

                listener.onSua(
                        danhSach.get(currentPosition)
                );
            }
        });

        // Sự kiện Xóa danh mục
        holder.btnXoaDanhMuc.setOnClickListener(v -> {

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

    // ViewHolder quản lý giao diện của một danh mục
    public static class DanhMucViewHolder
            extends RecyclerView.ViewHolder {

        private final TextView tvBieuTuong;
        private final TextView tvTenDanhMuc;
        private final TextView tvLoaiDanhMuc;

        private final ImageButton btnSuaDanhMuc;
        private final ImageButton btnXoaDanhMuc;

        public DanhMucViewHolder(@NonNull View itemView) {
            super(itemView);

            tvBieuTuong =
                    itemView.findViewById(R.id.tvBieuTuong);

            tvTenDanhMuc =
                    itemView.findViewById(R.id.tvTenDanhMuc);

            tvLoaiDanhMuc =
                    itemView.findViewById(R.id.tvLoaiDanhMuc);

            btnSuaDanhMuc =
                    itemView.findViewById(R.id.btnSuaDanhMuc);

            btnXoaDanhMuc =
                    itemView.findViewById(R.id.btnXoaDanhMuc);
        }
    }
}