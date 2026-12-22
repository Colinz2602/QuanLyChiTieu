package com.example.quanlychitieu.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

    public DanhMucAdapter() {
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

        public DanhMucViewHolder(@NonNull View itemView) {
            super(itemView);

            tvBieuTuong = itemView.findViewById(R.id.tvBieuTuong);
            tvTenDanhMuc = itemView.findViewById(R.id.tvTenDanhMuc);
            tvLoaiDanhMuc = itemView.findViewById(R.id.tvLoaiDanhMuc);
        }
    }
}