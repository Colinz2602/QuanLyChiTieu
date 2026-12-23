package com.example.quanlychitieu.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlychitieu.model.GiaoDich;

import java.util.ArrayList;
import java.util.List;
import com.example.quanlychitieu.model.ThongKeDanhMuc;
import java.util.Locale;
public class GiaoDichDB {
    private final DatabaseHelper helper;

    public GiaoDichDB(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    public long insert(GiaoDich gd) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("vi_id", gd.viId);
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
                        "       d.ten AS ten_dm, d.bieu_tuong AS icon_dm, d.loai AS loai_dm, g.vi_id, (SELECT ten FROM Vi WHERE id=g.vi_id) " +
                        "FROM GiaoDich g JOIN DanhMuc d ON g.danh_muc_id = d.id " +
                        "WHERE strftime('%m', g.ngay) = ? AND strftime('%Y', g.ngay) = ? " +
                        "ORDER BY g.ngay DESC, g.id DESC";
        String[] args = {
                String.format(Locale.ROOT, "%02d", thang),
                String.format(Locale.ROOT, "%04d", nam)
        };

        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                GiaoDich gd = new GiaoDich(
                        c.getInt(0), c.getLong(1), c.getString(2),
                        c.getString(3), c.getInt(4));
                gd.setTenDanhMuc(c.getString(5));
                gd.setBieuTuongDanhMuc(c.getString(6));
                gd.setLoai(c.getInt(7));
                gd.viId = c.getLong(8); gd.tenVi = c.getString(9);
                ds.add(gd);
            }
        }
        return ds;
    }

    public List<GiaoDich> getAll() {

        List<GiaoDich> ds = new ArrayList<>();

        SQLiteDatabase db = helper.getReadableDatabase();

        String sql =
                "SELECT g.id, g.so_tien, g.ngay, g.ghi_chu, " +
                        "g.danh_muc_id, d.ten AS ten_dm, " +
                        "d.bieu_tuong AS icon_dm, d.loai AS loai_dm, g.vi_id, (SELECT ten FROM Vi WHERE id=g.vi_id) " +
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
                gd.viId = c.getLong(8); gd.tenVi = c.getString(9);

                ds.add(gd);
            }
        }

        return ds;
    }
    public GiaoDich getById(int id) {

        SQLiteDatabase db = helper.getReadableDatabase();

        String sql =
                "SELECT g.id, g.so_tien, g.ngay, g.ghi_chu, " +
                        "g.danh_muc_id, d.ten AS ten_dm, " +
                        "d.bieu_tuong AS icon_dm, d.loai AS loai_dm, g.vi_id, (SELECT ten FROM Vi WHERE id=g.vi_id) " +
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
                gd.viId = c.getLong(8); gd.tenVi = c.getString(9);

                return gd;
            }
        }

        return null;
    }
    public int update(GiaoDich gd) {

        SQLiteDatabase db = helper.getWritableDatabase();

        ContentValues v = new ContentValues();
        v.put("vi_id", gd.viId);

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

    public long tongTheoLoai(int loai, int thang, int nam) {

        SQLiteDatabase db = helper.getReadableDatabase();

        String sql =
                "SELECT COALESCE(SUM(g.so_tien), 0) " +
                        "FROM GiaoDich g " +
                        "JOIN DanhMuc d ON g.danh_muc_id = d.id " +
                        "WHERE d.loai = ? " +
                        "AND strftime('%m', g.ngay) = ? " +
                        "AND strftime('%Y', g.ngay) = ?";

        String[] args = {
                String.valueOf(loai),
                String.format(java.util.Locale.ROOT, "%02d", thang),
                String.format(java.util.Locale.ROOT, "%04d", nam)
        };

        try (Cursor c = db.rawQuery(sql, args)) {

            if (c.moveToFirst()) {
                return c.getLong(0);
            }
        }

        return 0;
    }

    public List<GiaoDich> timKiem(
            String tuKhoa,
            int thang,
            int nam
    ) {

        List<GiaoDich> danhSach = getByThang(thang, nam);

        String key = tuKhoa == null
                ? ""
                : tuKhoa.trim().toLowerCase(Locale.ROOT);

        if (key.isEmpty()) {
            return danhSach;
        }

        List<GiaoDich> ketQua = new ArrayList<>();

        for (GiaoDich gd : danhSach) {

            String tenDanhMuc =
                    gd.getTenDanhMuc() == null
                            ? ""
                            : gd.getTenDanhMuc()
                            .toLowerCase(Locale.ROOT);

            String ghiChu =
                    gd.getGhiChu() == null
                            ? ""
                            : gd.getGhiChu()
                            .toLowerCase(Locale.ROOT);

            if (tenDanhMuc.contains(key)
                    || ghiChu.contains(key)) {

                ketQua.add(gd);
            }
        }

        return ketQua;
    }

    public long tongChiTheoDanhMuc(
            int danhMucId,
            int thang,
            int nam
    ) {

        SQLiteDatabase db = helper.getReadableDatabase();

        String sql =
                "SELECT COALESCE(SUM(g.so_tien), 0) " +
                        "FROM GiaoDich g " +
                        "JOIN DanhMuc d ON g.danh_muc_id = d.id " +
                        "WHERE d.loai = 0 " +
                        "AND g.danh_muc_id = ? " +
                        "AND strftime('%m', g.ngay) = ? " +
                        "AND strftime('%Y', g.ngay) = ?";

        String[] args = {
                String.valueOf(danhMucId),
                String.format(Locale.ROOT, "%02d", thang),
                String.format(Locale.ROOT, "%04d", nam)
        };

        try (Cursor c = db.rawQuery(sql, args)) {

            if (c.moveToFirst()) {
                return c.getLong(0);
            }
        }

        return 0;
    }

    public List<ThongKeDanhMuc> thongKeChiTheoDanhMuc(
            int thang,
            int nam
    ) {

        List<ThongKeDanhMuc> danhSach = new ArrayList<>();

        SQLiteDatabase db = helper.getReadableDatabase();

        String sql =
                "SELECT d.id, d.ten, d.bieu_tuong, " +
                        "SUM(g.so_tien) AS tong_tien " +
                        "FROM GiaoDich g " +
                        "JOIN DanhMuc d ON g.danh_muc_id = d.id " +
                        "WHERE d.loai = 0 " +
                        "AND strftime('%m', g.ngay) = ? " +
                        "AND strftime('%Y', g.ngay) = ? " +
                        "GROUP BY d.id, d.ten, d.bieu_tuong " +
                        "ORDER BY tong_tien DESC, d.id ASC";

        String[] args = {
                String.format(Locale.ROOT, "%02d", thang),
                String.format(Locale.ROOT, "%04d", nam)
        };

        try (Cursor c = db.rawQuery(sql, args)) {

            while (c.moveToNext()) {

                ThongKeDanhMuc thongKe =
                        new ThongKeDanhMuc(
                                c.getInt(0),
                                c.getString(1),
                                c.getString(2),
                                c.getLong(3)
                        );

                danhSach.add(thongKe);
            }
        }

        return danhSach;
    }
}