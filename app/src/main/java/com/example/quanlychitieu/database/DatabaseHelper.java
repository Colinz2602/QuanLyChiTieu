package com.example.quanlychitieu.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "chitieu.db";
    private static final int DB_VERSION = 1;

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
        db.execSQL("DROP TABLE IF EXISTS " + T_NGANSACH);
        db.execSQL("DROP TABLE IF EXISTS " + T_GIAODICH);
        db.execSQL("DROP TABLE IF EXISTS " + T_DANHMUC);
        onCreate(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);

        if (db.isReadOnly()) {
            return;
        }

        Object[][] duLieuMau = {
                {3000000L, "2026-11-01", "Tiền sinh hoạt tháng 11", "Tiền gia đình gửi"},
                {1200000L, "2026-11-02", "Tiền phòng tháng 11", "Tiền trọ"},
                {450000L, "2026-11-08", "Chi phí ăn uống", "Ăn uống"},
                {150000L, "2026-11-15", "Vé xe buýt", "Đi lại"},
                {200000L, "2026-11-20", "Mua giáo trình", "Sách vở"},
                {3500000L, "2026-12-01", "Tiền sinh hoạt tháng 12", "Tiền gia đình gửi"},
                {1400000L, "2026-12-02", "Tiền phòng tháng 12", "Tiền trọ"},
                {1500000L, "2026-12-03", "Lương làm thêm", "Lương làm thêm"},
                {600000L, "2026-12-05", "Chi phí ăn uống tuần đầu", "Ăn uống"},
                {180000L, "2026-12-08", "Tiền xăng xe", "Đi lại"},
                {250000L, "2026-12-10", "Mua sách và tài liệu", "Sách vở"},
                {300000L, "2026-12-12", "Mua đồ dùng cá nhân", "Mua sắm"},
                {220000L, "2026-12-16", "Ăn uống cùng bạn bè", "Ăn uống"},
                {150000L, "2026-12-18", "Xem phim", "Giải trí"},
                {100000L, "2026-12-20", "In tài liệu và chi phí khác", "Khác (chi)"}
        };

        db.beginTransaction();

        try {
            for (Object[] gd : duLieuMau) {
                db.execSQL(
                        "INSERT INTO GiaoDich " +
                                "(so_tien, ngay, ghi_chu, danh_muc_id) " +
                                "SELECT ?, ?, ?, d.id FROM DanhMuc d " +
                                "WHERE d.ten = ? AND NOT EXISTS (" +
                                "SELECT 1 FROM GiaoDich g " +
                                "WHERE g.so_tien = ? AND g.ngay = ? " +
                                "AND g.ghi_chu = ? AND g.danh_muc_id = d.id)",
                        new Object[]{
                                gd[0], gd[1], gd[2], gd[3],
                                gd[0], gd[1], gd[2]
                        }
                );
            }

            for (int thang : new int[]{11, 12}) {
                db.execSQL(
                        "INSERT INTO NganSach " +
                                "(thang, nam, han_muc, danh_muc_id) " +
                                "SELECT ?, 2026, 3000000, NULL " +
                                "WHERE NOT EXISTS (" +
                                "SELECT 1 FROM NganSach " +
                                "WHERE thang = ? AND nam = 2026 " +
                                "AND danh_muc_id IS NULL)",
                        new Object[]{thang, thang}
                );
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}