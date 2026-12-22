package com.example.quanlychitieu.model;

public class ThongKeDanhMuc {

    private final int danhMucId;
    private final String tenDanhMuc;
    private final String bieuTuongDanhMuc;
    private final long tongTien;

    public ThongKeDanhMuc(
            int danhMucId,
            String tenDanhMuc,
            String bieuTuongDanhMuc,
            long tongTien
    ) {

        this.danhMucId = danhMucId;
        this.tenDanhMuc = tenDanhMuc;
        this.bieuTuongDanhMuc = bieuTuongDanhMuc;
        this.tongTien = tongTien;
    }

    public int getDanhMucId() {
        return danhMucId;
    }

    public String getTenDanhMuc() {
        return tenDanhMuc;
    }

    public String getBieuTuongDanhMuc() {
        return bieuTuongDanhMuc;
    }

    public long getTongTien() {
        return tongTien;
    }
}