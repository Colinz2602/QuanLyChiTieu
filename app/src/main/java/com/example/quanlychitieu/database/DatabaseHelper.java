package com.example.quanlychitieu.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "chitieu.db";
    private static final int DB_VERSION = 1;

    // Tên bảng & cột
    public static final String T_DANHMUC = "DanhMuc";
    public static final String DM_ID = "id";
    public static final String DM_TEN = "ten";
    public static final String DM_LOAI = "loai";
    public static final String DM_ICON = "bieu_tuong";

    public static final String T_GIAODICH = "GiaoDich";
    public static final String GD_ID = "id";
    public static final String GD_SOTIEN = "so_tien";
    public static final String GD_NGAY = "ngay";
    public static final String GD_GHICHU = "ghi_chu";
    public static final String GD_DANHMUC_ID = "danh_muc_id";

    public static final String T_NGANSACH = "NganSach";
    public static final String NS_ID = "id";
    public static final String NS_THANG = "thang";
    public static final String NS_NAM = "nam";
    public static final String NS_HANMUC = "han_muc";
    public static final String NS_DANHMUC_ID = "danh_muc_id";

    // Singleton: cả app dùng chung 1 đối tượng
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // Bật khóa ngoại
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + T_DANHMUC + " (" +
                        DM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DM_TEN + " TEXT NOT NULL UNIQUE, " +
                        DM_LOAI + " INTEGER NOT NULL CHECK (" + DM_LOAI + " IN (0, 1)), " +
                        DM_ICON + " TEXT)"
        );

        db.execSQL(
                "CREATE TABLE " + T_GIAODICH + " (" +
                        GD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        GD_SOTIEN + " INTEGER NOT NULL CHECK (" + GD_SOTIEN + " > 0), " +
                        GD_NGAY + " TEXT NOT NULL, " +
                        GD_GHICHU + " TEXT, " +
                        GD_DANHMUC_ID + " INTEGER NOT NULL, " +
                        "FOREIGN KEY (" + GD_DANHMUC_ID + ") REFERENCES " +
                        T_DANHMUC + "(" + DM_ID + ") ON DELETE RESTRICT)"
        );
        db.execSQL("CREATE INDEX idx_giaodich_ngay ON " + T_GIAODICH + "(" + GD_NGAY + ")");

        db.execSQL(
                "CREATE TABLE " + T_NGANSACH + " (" +
                        NS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        NS_THANG + " INTEGER NOT NULL CHECK (" + NS_THANG + " BETWEEN 1 AND 12), " +
                        NS_NAM + " INTEGER NOT NULL, " +
                        NS_HANMUC + " INTEGER NOT NULL CHECK (" + NS_HANMUC + " > 0), " +
                        NS_DANHMUC_ID + " INTEGER, " +
                        "FOREIGN KEY (" + NS_DANHMUC_ID + ") REFERENCES " +
                        T_DANHMUC + "(" + DM_ID + ") ON DELETE CASCADE, " +
                        "UNIQUE (" + NS_THANG + ", " + NS_NAM + ", " + NS_DANHMUC_ID + "))"
        );

        seedDanhMuc(db);
    }

    private void seedDanhMuc(SQLiteDatabase db) {
        db.execSQL(
                "INSERT INTO " + T_DANHMUC + " (" + DM_TEN + ", " + DM_LOAI + ", " + DM_ICON + ") VALUES " +
                        "('Ăn uống', 0, '🍜'), ('Tiền trọ', 0, '🏠'), ('Học phí', 0, '🎓'), " +
                        "('Đi lại', 0, '🚌'), ('Giải trí', 0, '🎮'), ('Mua sắm', 0, '🛍'), " +
                        "('Sách vở', 0, '📚'), ('Khác (chi)', 0, '💸'), " +
                        "('Tiền gia đình gửi', 1, '👪'), ('Lương làm thêm', 1, '💼'), " +
                        "('Học bổng', 1, '🏅'), ('Khác (thu)', 1, '💰')"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Với đồ án: xóa và tạo lại. App thật thì phải migrate để không mất dữ liệu.
        db.execSQL("DROP TABLE IF EXISTS " + T_NGANSACH);
        db.execSQL("DROP TABLE IF EXISTS " + T_GIAODICH);
        db.execSQL("DROP TABLE IF EXISTS " + T_DANHMUC);
        onCreate(db);
    }
}