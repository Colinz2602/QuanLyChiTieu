package com.example.quanlychitieu.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlychitieu.model.GiaoDich;

import java.util.ArrayList;
import java.util.List;

public class GiaoDichDB {
    private final DatabaseHelper helper;

    public GiaoDichDB(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    public long insert(GiaoDich gd) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(DatabaseHelper.GD_SOTIEN, gd.getSoTien());
        v.put(DatabaseHelper.GD_NGAY, gd.getNgay());
        v.put(DatabaseHelper.GD_GHICHU, gd.getGhiChu());
        v.put(DatabaseHelper.GD_DANHMUC_ID, gd.getDanhMucId());
        return db.insert(DatabaseHelper.T_GIAODICH, null, v);
    }

    public List<GiaoDich> getByThang(int thang, int nam) {
        List<GiaoDich> ds = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        String sql =
                "SELECT g.id, g.so_tien, g.ngay, g.ghi_chu, g.danh_muc_id, " +
                        "       d.ten AS ten_dm, d.bieu_tuong AS icon_dm, d.loai AS loai_dm " +
                        "FROM GiaoDich g JOIN DanhMuc d ON g.danh_muc_id = d.id " +
                        "WHERE strftime('%m', g.ngay) = ? AND strftime('%Y', g.ngay) = ? " +
                        "ORDER BY g.ngay DESC, g.id DESC";
        String[] args = { String.format("%02d", thang), String.valueOf(nam) };

        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                GiaoDich gd = new GiaoDich(
                        c.getInt(0), c.getLong(1), c.getString(2),
                        c.getString(3), c.getInt(4));
                gd.setTenDanhMuc(c.getString(5));
                gd.setBieuTuongDanhMuc(c.getString(6));
                gd.setLoai(c.getInt(7));
                ds.add(gd);
            }
        }
        return ds;
    }

    // Lấy toàn bộ giao dịch
    public List<GiaoDich> getAll() {

        List<GiaoDich> ds = new ArrayList<>();

        SQLiteDatabase db = helper.getReadableDatabase();

        String sql =
                "SELECT g.id, g.so_tien, g.ngay, g.ghi_chu, " +
                        "g.danh_muc_id, d.ten AS ten_dm, " +
                        "d.bieu_tuong AS icon_dm, d.loai AS loai_dm " +
                        "FROM GiaoDich g " +
                        "JOIN DanhMuc d ON g.danh_muc_id = d.id " +
                        "ORDER BY g.ngay DESC, g.id DESC";

        try (Cursor c = db.rawQuery(sql, null)) {

            while (c.moveToNext()) {

                GiaoDich gd = new GiaoDich(
                        c.getInt(0),
                        c.getLong(1),
                        c.getString(2),
                        c.getString(3),
                        c.getInt(4)
                );

                gd.setTenDanhMuc(c.getString(5));

                gd.setBieuTuongDanhMuc(c.getString(6));

                gd.setLoai(c.getInt(7));

                ds.add(gd);
            }
        }

        return ds;
    }
    // Lấy giao dịch theo ID
    public GiaoDich getById(int id) {

        SQLiteDatabase db = helper.getReadableDatabase();

        String sql =
                "SELECT g.id, g.so_tien, g.ngay, g.ghi_chu, " +
                        "g.danh_muc_id, d.ten AS ten_dm, " +
                        "d.bieu_tuong AS icon_dm, d.loai AS loai_dm " +
                        "FROM GiaoDich g " +
                        "JOIN DanhMuc d ON g.danh_muc_id = d.id " +
                        "WHERE g.id = ? LIMIT 1";

        String[] args = {
                String.valueOf(id)
        };

        try (Cursor c = db.rawQuery(sql, args)) {

            if (c.moveToFirst()) {

                GiaoDich gd = new GiaoDich(
                        c.getInt(0),
                        c.getLong(1),
                        c.getString(2),
                        c.getString(3),
                        c.getInt(4)
                );

                gd.setTenDanhMuc(c.getString(5));

                gd.setBieuTuongDanhMuc(c.getString(6));

                gd.setLoai(c.getInt(7));

                return gd;
            }
        }

        return null;
    }
    // Cập nhật giao dịch theo ID
    public int update(GiaoDich gd) {

        SQLiteDatabase db = helper.getWritableDatabase();

        ContentValues v = new ContentValues();

        v.put(
                DatabaseHelper.GD_SOTIEN,
                gd.getSoTien()
        );

        v.put(
                DatabaseHelper.GD_NGAY,
                gd.getNgay()
        );

        v.put(
                DatabaseHelper.GD_GHICHU,
                gd.getGhiChu()
        );

        v.put(
                DatabaseHelper.GD_DANHMUC_ID,
                gd.getDanhMucId()
        );

        return db.update(
                DatabaseHelper.T_GIAODICH,
                v,
                DatabaseHelper.GD_ID + " = ?",
                new String[]{
                        String.valueOf(gd.getId())
                }
        );
    }
    // Xóa giao dịch theo ID
    public int delete(int id) {

        SQLiteDatabase db = helper.getWritableDatabase();

        return db.delete(
                DatabaseHelper.T_GIAODICH,
                DatabaseHelper.GD_ID + " = ?",
                new String[]{
                        String.valueOf(id)
                }
        );
    }
}