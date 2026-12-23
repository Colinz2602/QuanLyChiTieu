package com.example.quanlychitieu.ui;

import android.database.sqlite.SQLiteDatabase;
import android.database.DatabaseUtils;
import com.example.quanlychitieu.database.DatabaseHelper;
import androidx.test.platform.app.InstrumentationRegistry;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class DuLieuTest {
    @Test public void backupAndRollback() throws Exception {
        try(SQLiteDatabase db=SQLiteDatabase.create(null)){
            DatabaseHelper h=DatabaseHelper.forFile(InstrumentationRegistry.getInstrumentation().getTargetContext(),"chitieu.db");
            h.onConfigure(db);
            h.onCreate(db);
            db.execSQL("INSERT INTO GiaoDich(vi_id,so_tien,ngay,danh_muc_id) VALUES(1,25000,'2026-01-01',1)");
            JSONObject data=new JSONObject(DuLieu.backup(db).toString());
            db.delete("GiaoDich",null,null);
            DuLieu.restore(db,data);
            assertEquals(-25000,DatabaseUtils.longForQuery(db,"SELECT du FROM SoDu WHERE id=1",null));
            data.getJSONArray("GiaoDich").getJSONObject(0).put("vi_id",999);
            try {DuLieu.restore(db,data);fail("Phải từ chối ví sai");}catch(Exception expected){}
            assertEquals(1,DatabaseUtils.queryNumEntries(db,"GiaoDich"));
            assertEquals(-25000,DatabaseUtils.longForQuery(db,"SELECT du FROM SoDu WHERE id=1",null));
        }
    }
}
