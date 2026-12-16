package com.example.quanlychitieu.model;

public class DanhMuc {
    public static final int LOAI_CHI = 0;
    public static final int LOAI_THU = 1;

    private int id;
    private String ten;
    private int loai;          // 0 = Chi, 1 = Thu
    private String bieuTuong;

    public DanhMuc() {}

    public DanhMuc(int id, String ten, int loai, String bieuTuong) {
        this.id = id;
        this.ten = ten;
        this.loai = loai;
        this.bieuTuong = bieuTuong;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
    public int getLoai() { return loai; }
    public void setLoai(int loai) { this.loai = loai; }
    public String getBieuTuong() { return bieuTuong; }
    public void setBieuTuong(String bieuTuong) { this.bieuTuong = bieuTuong; }

    @Override
    public String toString() {
        return (bieuTuong != null ? bieuTuong + " " : "") + ten;
    }
}