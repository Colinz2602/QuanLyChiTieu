package com.example.quanlychitieu.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlychitieu.model.NganSach;

import java.util.ArrayList;
import java.util.List;

public class NganSachDB {
    private final DatabaseHelper helper;

    public NganSachDB(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    private NganSach tuCursor(Cursor c) {
        int idxDm = c.getColumnIndexOrThrow(DatabaseHelper.NS_DANHMUC_ID);
        Integer danhMucId = c.isNull(idxDm) ? null : c.getInt(idxDm);
        return new NganSach(
                c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.NS_ID)),
                c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.NS_THANG)),
                c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.NS_NAM)),
                c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.NS_HANMUC)),
                danhMucId);
    }

    // Đặt ngân sách: chưa có thì thêm, có rồi thì cập nhật hạn mức (không tạo dòng trùng)
    public void datNganSach(NganSach ns) {
        NganSach cu = getByThang(ns.getThang(), ns.getNam(), ns.getDanhMucId());
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(DatabaseHelper.NS_HANMUC, ns.getHanMuc());
        if (cu != null) {
            db.update(DatabaseHelper.T_NGANSACH, v,
                    DatabaseHelper.NS_ID + " = ?", new String[]{String.valueOf(cu.getId())});
        } else {
            v.put(DatabaseHelper.NS_THANG, ns.getThang());
            v.put(DatabaseHelper.NS_NAM, ns.getNam());
            if (ns.getDanhMucId() == null) v.putNull(DatabaseHelper.NS_DANHMUC_ID);
            else v.put(DatabaseHelper.NS_DANHMUC_ID, ns.getDanhMucId());
            db.insert(DatabaseHelper.T_NGANSACH, null, v);
        }
    }

    // danhMucId = null -> ngân sách tổng của tháng
    public NganSach getByThang(int thang, int nam, Integer danhMucId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseHelper.T_NGANSACH +
                " WHERE " + DatabaseHelper.NS_THANG + " = ? AND " + DatabaseHelper.NS_NAM + " = ? AND " +
                (danhMucId == null
                        ? DatabaseHelper.NS_DANHMUC_ID + " IS NULL"
                        : DatabaseHelper.NS_DANHMUC_ID + " = ?");
        String[] args = danhMucId == null
                ? new String[]{String.valueOf(thang), String.valueOf(nam)}
                : new String[]{String.valueOf(thang), String.valueOf(nam), String.valueOf(danhMucId)};
        try (Cursor c = db.rawQuery(sql, args)) {
            return c.moveToFirst() ? tuCursor(c) : null;
        }
    }

    public List<NganSach> getAllByThang(int thang, int nam) {
        List<NganSach> ds = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.T_NGANSACH, null,
                DatabaseHelper.NS_THANG + " = ? AND " + DatabaseHelper.NS_NAM + " = ?",
                new String[]{String.valueOf(thang), String.valueOf(nam)},
                null, null, null)) {
            while (c.moveToNext()) ds.add(tuCursor(c));
        }
        return ds;
    }

    public int delete(int id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(DatabaseHelper.T_NGANSACH,
                DatabaseHelper.NS_ID + " = ?", new String[]{String.valueOf(id)});
    }
}