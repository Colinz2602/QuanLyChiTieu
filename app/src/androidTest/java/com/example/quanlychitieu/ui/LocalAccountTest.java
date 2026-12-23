package com.example.quanlychitieu.ui;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import static com.example.quanlychitieu.ui.LocalAccount.Mode.*;

public class LocalAccountTest {
    @Test public void separateBooksAndReset() throws Exception {
        Context sandbox=new ContextWrapper(InstrumentationRegistry.getInstrumentation().getTargetContext()){
            @Override public SharedPreferences getSharedPreferences(String name,int mode){
                return super.getSharedPreferences("test_owner_only",mode);
            }
        };
        SharedPreferences p=sandbox.getSharedPreferences("test_owner_only",0);
        p.edit().clear().commit();
        try {
            char[] pass="Trial-only-847".toCharArray(),newPass="Different-123".toCharArray();
            LocalAccount.Result a=LocalAccount.check(sandbox,"Alice",pass,REGISTER,"",false);
            assertNull(a.error);
            assertEquals("chitieu.db",a.database);
            // Mô phỏng bản 2.2 chưa có mã khôi phục và tên tệp trong cấu hình.
            p.edit().remove("recovery").remove("db").commit();
            LocalAccount.Result b=LocalAccount.check(sandbox,"Bob",pass,REGISTER,"",false);
            assertNull(b.error);
            assertNotEquals(a.database,b.database);
            assertEquals(3,LocalAccount.databases(sandbox).size());
            assertNotNull(LocalAccount.check(sandbox,"ALICE",newPass,REGISTER,"",false).error);
            a=LocalAccount.check(sandbox,"alice",pass,LOGIN,"",false);
            assertNotNull(a.code);
            assertEquals("chitieu.db",a.database);
            assertNotNull(LocalAccount.check(sandbox,"Bob",newPass,RESET,a.code,false).error);
            LocalAccount.Result reset=LocalAccount.check(sandbox,"Bob",newPass,RESET,b.code,false);
            assertNull(reset.error);
            assertNotEquals(b.code,reset.code);
            assertNotNull(LocalAccount.check(sandbox,"Bob",pass,RESET,b.code,false).error);
            assertNotNull(LocalAccount.check(sandbox,"Bob",pass,LOGIN,"",false).error);
            assertEquals(b.database,LocalAccount.check(sandbox,"Bob",newPass,LOGIN,"",false).database);
            assertEquals(a.database,LocalAccount.check(sandbox,"Alice",pass,LOGIN,"",false).database);
            assertFalse(p.getAll().containsValue(reset.code));
        }finally{p.edit().clear().commit();}
    }
}
