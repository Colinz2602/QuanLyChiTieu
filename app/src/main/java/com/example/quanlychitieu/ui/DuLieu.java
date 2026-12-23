package com.example.quanlychitieu.ui;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

final class DuLieu {
    // Thứ tự cha trước, con sau. Khôi phục theo tên cột trong schema cục bộ.
    private static final String[] TABLES={"Vi","DanhMuc","GiaoDich","NganSach","Chuyen","Muc","Gop","Lich"};
    static void process(ContentResolver resolver, SQLiteDatabase db, Uri uri,int type,String period,String owner)throws Exception {
        if(type==1){
            try(InputStream in=resolver.openInputStream(uri)){
                ByteArrayOutputStream buf=new ByteArrayOutputStream();
                byte[] bytes=new byte[8192];int n;
                while((n=in.read(bytes))!=-1){
                    if(buf.size()+n>16777216)throw new IOException();
                    buf.write(bytes,0,n);
                }
                JSONObject data=new JSONObject(buf.toString("UTF-8"));
                if(data.has("owner")&&!owner.equalsIgnoreCase(data.getString("owner")))
                    throw new IOException("ACCOUNT_MISMATCH");
                if(!data.has("owner")&&!db.getPath().endsWith("/chitieu.db"))
                    throw new IOException("ACCOUNT_MISMATCH");
                restore(db,data);
            }
            return;
        }
        try(OutputStream out=resolver.openOutputStream(uri,"wt")){
            if(type==0){
                byte[] bytes=backup(db).put("owner",owner).toString().getBytes(StandardCharsets.UTF_8);
                if(bytes.length>16777216)throw new IOException();
                out.write(bytes);
            }else try(Cursor c=db.rawQuery("SELECT ngay,v.ten,d.ten,CASE d.loai WHEN 1 THEN 'Thu' ELSE 'Chi' END,so_tien,ifnull(ghi_chu,'') FROM GiaoDich g JOIN Vi v ON v.id=g.vi_id JOIN DanhMuc d ON d.id=g.danh_muc_id WHERE substr(ngay,1,7)=? ORDER BY ngay,g.id",new String[]{period})){
                if(type==2) csv(out,c);else pdf(out,c,period);
            }
        }
    }
    static JSONObject backup(SQLiteDatabase db)throws Exception {
        JSONObject data=new JSONObject().put("format","QLCT2");
        db.beginTransaction();
        try{
            for(String table:TABLES){
                JSONArray rows=new JSONArray();
                try(Cursor c=db.rawQuery("SELECT * FROM "+table,null)){
                    while(c.moveToNext()){
                        JSONObject row=new JSONObject();
                        for(int i=0;i<c.getColumnCount();i++){
                            Object v=c.isNull(i)?JSONObject.NULL:c.getType(i)==Cursor.FIELD_TYPE_INTEGER?(Object)c.getLong(i):c.getString(i);
                            row.put(c.getColumnName(i),v);
                        }
                        rows.put(row);
                    }
                }
                data.put(table,rows);
            }
            db.setTransactionSuccessful();
        }finally{db.endTransaction();}
        return data;
    }
    static void restore(SQLiteDatabase db,JSONObject data)throws Exception{
        if(!"QLCT2".equals(data.getString("format"))||data.getJSONArray("Vi").length()==0)throw new IOException();
        db.beginTransaction();
        try{
            for(int i=TABLES.length-1;i>=0;i--)db.delete(TABLES[i],null,null);
            for(String table:TABLES){
                JSONArray rows=data.getJSONArray(table);
                String[] cols;
                try(Cursor c=db.rawQuery("SELECT * FROM "+table+" LIMIT 0",null)){cols=c.getColumnNames();}
                for(int i=0;i<rows.length();i++){
                    JSONObject row=rows.getJSONObject(i);
                    ContentValues v=new ContentValues();
                    for(String key:cols){
                        Object val=row.get(key);
                        if(val==JSONObject.NULL){
                            if(!key.matches("ghi_chu|bieu_tuong")&&!(table.equals("NganSach")&&key.equals("danh_muc_id")))throw new IOException();
                            v.putNull(key);
                        }else if(key.matches("ten|ghi_chu|bieu_tuong|ngay|han|lan")){
                            if(!(val instanceof String))throw new IOException();
                            String str=(String)val;
                            if(key.matches("ngay|han|lan")){
                                KyHan.parse(str);
                                if(key.equals("lan")&&str.compareTo("2000-01-01")<0)throw new IOException();
                            }
                            v.put(key,str);
                        }else{
                            if(!(val instanceof Integer||val instanceof Long))throw new IOException();
                            long num=((Number)val).longValue();
                            if(key.equals("id")&&(num<=0||num>Integer.MAX_VALUE))throw new IOException();
                            v.put(key,num);
                        }
                    }
                    db.insertOrThrow(table,null,v);
                }
            }
            for(String sql:new String[]{"PRAGMA foreign_key_check","SELECT muc FROM Gop GROUP BY muc HAVING sum(tien)<0","SELECT thang FROM NganSach GROUP BY thang,nam,danh_muc_id HAVING count(*)>1"}){
                try(Cursor c=db.rawQuery(sql,null)){if(c.moveToFirst())throw new IOException();}
            }
            db.setTransactionSuccessful();
        }finally{db.endTransaction();}
    }
    private static void csv(OutputStream out,Cursor c)throws IOException{
        Writer w=new OutputStreamWriter(out,StandardCharsets.UTF_8);
        w.write("\ufeffNgày,Ví,Danh mục,Loại,Số tiền (đ),Ghi chú\r\n");
        while(c.moveToNext()){
            for(int i=0;i<6;i++){
                if(i!=0)w.write(",");
                String s=c.getString(i);
                if(i==4){w.write(s);continue;}
                if(!s.trim().isEmpty()&&"=+-@".indexOf(s.trim().charAt(0))>=0)s="'"+s;
                w.write("\""+s.replace("\"","\"\"")+"\"");
            }
            w.write("\r\n");
        }
        w.flush();
    }
    private static void pdf(OutputStream out,Cursor c,String period)throws IOException{
        PdfDocument doc=new PdfDocument(); try{
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            long thu=0,chi=0;
            while(c.moveToNext()){if(c.getString(3).equals("Thu"))thu+=c.getLong(4);else chi+=c.getLong(4);}
            c.moveToPosition(-1);
            int page=0;
            do{
                PdfDocument.Page sheet=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,++page).create());
                try{
                    Canvas a=sheet.getCanvas();p.setColor(0xff08796c);p.setTextSize(20);
                    a.drawText("Báo cáo thu chi  /  "+period,32,49,p);p.setTextSize(12);
                    a.drawText(String.format("Thu %,d đ     Chi %,d đ     Chênh lệch %,d đ",thu,chi,thu-chi),32,78,p);
                    p.setColor(0xff18334a);p.setTextSize(10);
                    String[] titles={"Ngày","Ví","Danh mục","Loại","Số tiền (đ)","Ghi chú"};
                    int[] x={32,103,184,278,315,421,565};
                    for(int i=0;i<6;i++)a.drawText(titles[i],x[i],111,p);
                    for(int y=136;y<800&&c.moveToNext();y+=22){
                        for(int i=0;i<6;i++){
                            String s=c.getString(i).replace('\n',' ');
                            int k=p.breakText(s,true,x[i+1]-x[i]-10,null);
                            a.drawText(k<s.length()?s.substring(0,k)+"…":s,x[i],y,p);
                        }
                    }
                    a.drawText("Trang "+page,32,820,p);
                }finally{doc.finishPage(sheet);}
            }while(!c.isAfterLast()&&c.getCount()>0);
            doc.writeTo(out);
        } finally {doc.close();}
    }
}
