package com.example.quanlychitieu.model;

public class NganSach {
    private int id;
    private int thang;
    private int nam;
    private long hanMuc;
    private Integer danhMucId; // null = ngân sách tổng

    public NganSach() {}

    public NganSach(int id, int thang, int nam, long hanMuc, Integer danhMucId) {
        this.id = id;
        this.thang = thang;
        this.nam = nam;
        this.hanMuc = hanMuc;
        this.danhMucId = danhMucId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getThang() { return thang; }
    public void setThang(int thang) { this.thang = thang; }

    public int getNam() { return nam; }
    public void setNam(int nam) { this.nam = nam; }

    public long getHanMuc() { return hanMuc; }
    public void setHanMuc(long hanMuc) { this.hanMuc = hanMuc; }

    public Integer getDanhMucId() { return danhMucId; }
    public void setDanhMucId(Integer danhMucId) {
        this.danhMucId = danhMucId;
    }
}