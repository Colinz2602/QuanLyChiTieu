package com.example.quanlychitieu.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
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
}