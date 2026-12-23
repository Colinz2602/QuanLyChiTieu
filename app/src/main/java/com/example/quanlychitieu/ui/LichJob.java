package com.example.quanlychitieu.ui;

import android.app.job.*;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.quanlychitieu.database.DatabaseHelper;
import com.example.quanlychitieu.utils.DateUtils;

public class LichJob extends JobService {
    static void start(Context context) {
        JobScheduler scheduler = context.getSystemService(JobScheduler.class);
        if (scheduler.getPendingJob(7201)==null)
            scheduler.schedule(new JobInfo.Builder(7201,new ComponentName(context,LichJob.class))
                    .setPersisted(true).setPeriodic(3600000L).build());
        run(DatabaseHelper.getInstance(context).getWritableDatabase());
    }

    // Ghi giao dịch và tăng ngày trong cùng một transaction để tránh ghi trùng.
    static void run(SQLiteDatabase db) {
        String today = DateUtils.ngayHienTai();
        db.beginTransaction();
        try {
            while(true) {
                try(Cursor c=db.rawQuery("SELECT id,lan,ky,goc FROM Lich WHERE lan<=? ORDER BY lan,id LIMIT 1",new String[]{today})) {
                    if(!c.moveToFirst()) break;
                    long id=c.getLong(0);
                    String next=KyHan.next(c.getString(1),c.getInt(2),c.getInt(3));
                    db.execSQL("INSERT INTO GiaoDich(so_tien,ngay,ghi_chu,danh_muc_id,vi_id) SELECT tien,lan,ten,dm,vi FROM Lich WHERE id=?",new Object[]{id});
                    db.execSQL("UPDATE Lich SET lan=? WHERE id=?",new Object[]{next,id});
                }
            }
            db.setTransactionSuccessful();
        } finally {db.endTransaction();}
    }

    @Override public boolean onStartJob(JobParameters p) {
        new Thread(()->{
            boolean retry=false;
            try {
                for(String file:LocalAccount.databases(this)){
                    if(!getDatabasePath(file).exists())continue;
                    try {run(DatabaseHelper.forFile(this,file).getWritableDatabase());}
                    catch(RuntimeException ex){retry=true;}
                }
            } catch(RuntimeException ex){retry=true;}
            finally {jobFinished(p,retry);}
        }).start();
        return true;
    }
    @Override public boolean onStopJob(JobParameters p){return true;}
}
