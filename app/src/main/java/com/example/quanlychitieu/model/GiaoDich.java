package com.example.quanlychitieu.model;

public class GiaoDich {
    private int id;
    private long soTien;
    private String ngay;        // yyyy-MM-dd
    private String ghiChu;
    private int danhMucId;

    // Chỉ dùng để hiển thị (lấy từ JOIN), không lưu vào bảng GiaoDich
    private String tenDanhMuc;
    private String bieuTuongDanhMuc;
    private int loai;

    public GiaoDich() {}

    public GiaoDich(int id, long soTien, String ngay, String ghiChu, int danhMucId) {
        this.id = id;
        this.soTien = soTien;
        this.ngay = ngay;
        this.ghiChu = ghiChu;
        this.danhMucId = danhMucId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public long getSoTien() { return soTien; }
    public void setSoTien(long soTien) { this.soTien = soTien; }
    public String getNgay() { return ngay; }
    public void setNgay(String ngay) { this.ngay = ngay; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public int getDanhMucId() { return danhMucId; }
    public void setDanhMucId(int danhMucId) { this.danhMucId = danhMucId; }
    public String getTenDanhMuc() { return tenDanhMuc; }
    public void setTenDanhMuc(String tenDanhMuc) { this.tenDanhMuc = tenDanhMuc; }
    public String getBieuTuongDanhMuc() { return bieuTuongDanhMuc; }
    public void setBieuTuongDanhMuc(String b) { this.bieuTuongDanhMuc = b; }
    public int getLoai() { return loai; }
    public void setLoai(int loai) { this.loai = loai; }
}