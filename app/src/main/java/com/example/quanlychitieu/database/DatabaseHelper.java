package com.example.quanlychitieu.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {


    private static final int DB_VERSION = 2;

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

    private static final java.util.Map<String,DatabaseHelper> stores=new java.util.HashMap<>();

    public static DatabaseHelper getInstance(Context context) {
        return forFile(context,com.example.quanlychitieu.ui.LocalAccount.database());
    }

    public static synchronized DatabaseHelper forFile(Context context,String file) {
        if(!file.equals(com.example.quanlychitieu.ui.LocalAccount.DEMO_DB) && !file.equals("chitieu.db") && !file.matches("account_[0-9a-f-]{36}[.]db"))
            throw new IllegalArgumentException("Tên sổ không hợp lệ");
        DatabaseHelper helper=stores.get(file);
        if(helper==null){
            helper=new DatabaseHelper(context.getApplicationContext(),file);
            stores.put(file,helper);
        }
        return helper;
    }

    private DatabaseHelper(Context context,String file) {
        super(context,file,null,DB_VERSION);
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
        v2(db);
        if (com.example.quanlychitieu.ui.LocalAccount.DEMO_DB.equals(getDatabaseName())) {
            seedDemo(db);
        }
    }

    // SQLiteOpenHelper gọi onCreate trong transaction và chỉ khi tạo tệp lần đầu.
    private void seedDemo(SQLiteDatabase db) {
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

        for(Object[] item:duLieuMau){
            db.execSQL("INSERT INTO GiaoDich(so_tien,ngay,ghi_chu,danh_muc_id,vi_id) VALUES(?,?,?,(SELECT id FROM DanhMuc WHERE ten=?),1)",item);
        }
        for(int month:new int[]{11,12}){
            db.execSQL("INSERT INTO NganSach(thang,nam,han_muc,danh_muc_id) VALUES(?,2026,3000000,NULL)",new Object[]{month});
        }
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
        if (oldVersion < 2) v2(db);
    }

    private void v2(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE Vi(id INTEGER PRIMARY KEY,ten TEXT UNIQUE NOT NULL,dau INTEGER NOT NULL)");
        db.execSQL("INSERT INTO Vi VALUES(1,'Tiền mặt',0)");
        db.execSQL("ALTER TABLE GiaoDich ADD COLUMN vi_id INTEGER REFERENCES Vi(id)");
        db.execSQL("UPDATE GiaoDich SET vi_id=1");
        db.execSQL("CREATE TABLE Chuyen(id INTEGER PRIMARY KEY,tu INTEGER NOT NULL REFERENCES Vi(id),den INTEGER NOT NULL REFERENCES Vi(id),tien INTEGER NOT NULL CHECK(tien>0),ngay TEXT NOT NULL,CHECK(tu<>den))");
        db.execSQL("CREATE TABLE Muc(id INTEGER PRIMARY KEY,ten TEXT NOT NULL,dich INTEGER NOT NULL CHECK(dich>0),han TEXT NOT NULL)");
        db.execSQL("CREATE TABLE Gop(id INTEGER PRIMARY KEY,muc INTEGER NOT NULL REFERENCES Muc(id),vi INTEGER NOT NULL REFERENCES Vi(id),tien INTEGER NOT NULL CHECK(tien<>0),ngay TEXT NOT NULL)");
        db.execSQL("CREATE TABLE Lich(id INTEGER PRIMARY KEY,ten TEXT NOT NULL,dm INTEGER NOT NULL REFERENCES DanhMuc(id),vi INTEGER NOT NULL REFERENCES Vi(id),tien INTEGER NOT NULL CHECK(tien>0),ky INTEGER NOT NULL CHECK(ky BETWEEN 0 AND 2),lan TEXT NOT NULL,goc INTEGER NOT NULL CHECK(goc BETWEEN 1 AND 31))");
        db.execSQL("CREATE VIEW SoDu AS SELECT v.id,v.ten,v.dau+ifnull((SELECT sum(CASE d.loai WHEN 1 THEN g.so_tien ELSE -g.so_tien END) FROM GiaoDich g JOIN DanhMuc d ON d.id=g.danh_muc_id WHERE g.vi_id=v.id),0)+ifnull((SELECT sum(tien) FROM Chuyen WHERE den=v.id),0)-ifnull((SELECT sum(tien) FROM Chuyen WHERE tu=v.id),0)-ifnull((SELECT sum(tien) FROM Gop WHERE vi=v.id),0) AS du FROM Vi v");
    }
}
