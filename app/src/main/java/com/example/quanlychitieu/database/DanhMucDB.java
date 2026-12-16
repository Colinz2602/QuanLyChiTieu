package com.example.quanlychitieu.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlychitieu.model.DanhMuc;

import java.util.ArrayList;
import java.util.List;

public class DanhMucDB {
    private final DatabaseHelper helper;

    public DanhMucDB(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    public long insert(DanhMuc dm) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(DatabaseHelper.DM_TEN, dm.getTen());
        v.put(DatabaseHelper.DM_LOAI, dm.getLoai());
        v.put(DatabaseHelper.DM_ICON, dm.getBieuTuong());
        return db.insert(DatabaseHelper.T_DANHMUC, null, v);   // -1 nếu lỗi (ví dụ trùng tên)
    }

    public List<DanhMuc> getAllByLoai(int loai) {
        List<DanhMuc> ds = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.T_DANHMUC, null,
                DatabaseHelper.DM_LOAI + " = ?", new String[]{String.valueOf(loai)},
                null, null, DatabaseHelper.DM_TEN + " ASC")) {
            while (c.moveToNext()) {
                ds.add(new DanhMuc(
                        c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.DM_ID)),
                        c.getString(c.getColumnIndexOrThrow(DatabaseHelper.DM_TEN)),
                        c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.DM_LOAI)),
                        c.getString(c.getColumnIndexOrThrow(DatabaseHelper.DM_ICON))));
            }
        }
        return ds;
    }

    // Chuyển 1 dòng Cursor thành đối tượng DanhMuc (dùng lại nhiều nơi)
    private DanhMuc tuCursor(Cursor c) {
        return new DanhMuc(
                c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.DM_ID)),
                c.getString(c.getColumnIndexOrThrow(DatabaseHelper.DM_TEN)),
                c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.DM_LOAI)),
                c.getString(c.getColumnIndexOrThrow(DatabaseHelper.DM_ICON)));
    }

    public List<DanhMuc> getAll() {
        List<DanhMuc> ds = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.T_DANHMUC, null, null, null,
                null, null, DatabaseHelper.DM_LOAI + " ASC, " + DatabaseHelper.DM_TEN + " ASC")) {
            while (c.moveToNext()) ds.add(tuCursor(c));
        }
        return ds;
    }

    public DanhMuc getById(int id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.T_DANHMUC, null,
                DatabaseHelper.DM_ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null)) {
            return c.moveToFirst() ? tuCursor(c) : null;
        }
    }

    public int update(DanhMuc dm) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(DatabaseHelper.DM_TEN, dm.getTen());
        v.put(DatabaseHelper.DM_LOAI, dm.getLoai());
        v.put(DatabaseHelper.DM_ICON, dm.getBieuTuong());
        try {
            return db.update(DatabaseHelper.T_DANHMUC, v,
                    DatabaseHelper.DM_ID + " = ?", new String[]{String.valueOf(dm.getId())});
        } catch (SQLiteConstraintException e) {
            return -1;      // trùng tên với danh mục khác
        }
    }

    // Danh mục có đang được giao dịch nào dùng không?
    public boolean coGiaoDich(int id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT 1 FROM " + DatabaseHelper.T_GIAODICH +
                        " WHERE " + DatabaseHelper.GD_DANHMUC_ID + " = ? LIMIT 1",
                new String[]{String.valueOf(id)})) {
            return c.moveToFirst();
        }
    }

    // Trả về: 1 = xóa được, 0 = không tìm thấy, -1 = bị chặn vì đang có giao dịch
    public int delete(int id) {
        if (coGiaoDich(id)) return -1;
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(DatabaseHelper.T_DANHMUC,
                DatabaseHelper.DM_ID + " = ?", new String[]{String.valueOf(id)});
    }
}