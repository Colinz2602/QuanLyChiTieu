package com.example.quanlychitieu.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.*;

/** Giữ nguyên các khóa không có tiền tố của chủ sổ 2.2. */
public final class LocalAccount {
    public static final String DEMO_DB="sample_2026.db";
    static final String DEMO_PASSWORD="Demo@2026";
    public static boolean isDemo(){Result r=session;return r!=null && DEMO_DB.equals(r.database);}
    // Nếu người dùng đã lấy tên này trước khi nâng cấp, luôn giữ nguyên tài khoản thật.
    static String demoName(Context context){
        SharedPreferences p=prefs(context);
        String name="demo2026";
        while(p.contains("key") && p.contains(prefix(p,name)+"key"))name+="_";
        return name;
    }

    enum Mode { LOGIN, REGISTER, RESET }
    static final class Result {
        final String error, user, database, code;
        Result(String error,String user,String database,String code){
            this.error=error;this.user=user;this.database=database;this.code=code;
        }
    }
    private static volatile Result session;
    private static SharedPreferences prefs(Context c){
        return c.getSharedPreferences("local_owner", Context.MODE_PRIVATE);
    }
    static boolean hasAccount(Context c){return prefs(c).contains("key");}
    public static boolean active(){return session!=null;}
    static String name(Context c){Result r=session;return r==null?"":r.user;}
    public static String database(){
        Result r=session;
        if(r==null)throw new IllegalStateException("Chưa đăng nhập");
        return r.database;
    }
    static void enter(Result r){
        if(r.error!=null)throw new IllegalArgumentException();
        session=new Result(null,r.user,r.database,null);
    }
    public static void lock(Activity a){
        session=null;
        a.startActivity(new Intent(a, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        a.finish();
    }
    static Set<String> databases(Context c){
        SharedPreferences p=prefs(c);
        Set<String> names=new HashSet<>();
        names.add(DEMO_DB);
        if(p.contains("key")) names.add("chitieu.db");
        for(Map.Entry<String,?> e:p.getAll().entrySet()){
            if(e.getKey().startsWith("account.") && e.getKey().endsWith(".db"))
                names.add((String)e.getValue());
        }
        return names;
    }
    private static String normalized(String name){
        return Normalizer.normalize(name.trim(),Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
    }
    private static String encode(byte[] bytes){return Base64.encodeToString(bytes,Base64.NO_WRAP);}
    private static byte[] decode(String value){return Base64.decode(value,Base64.NO_WRAP);}
    private static String prefix(SharedPreferences p,String name){
        if(!p.contains("key") || normalized(name).equals(normalized(p.getString("owner",""))))return "";
        return "account."+encode(normalized(name).getBytes(StandardCharsets.UTF_8))+".";
    }
    private static Result fail(String msg){return new Result(msg,null,null,null);}
    private static Result wrong(SharedPreferences p,String k){
        int n=p.getInt(k+"errors",0)+1;
        p.edit().putInt(k+"errors",n%5).putLong(k+"until",n>=5?System.currentTimeMillis()+30000:0).commit();
        return fail(n>=5?"Vui lòng thử lại sau 30 giây.":"Tên tài khoản hoặc thông tin xác thực chưa đúng.");
    }
    private static String clean(String code){
        return code.replaceAll("[-\\s]","").toUpperCase(Locale.ROOT);
    }
    private static byte[] digest(String code)throws Exception{
        return MessageDigest.getInstance("SHA-256").digest(clean(code).getBytes(StandardCharsets.UTF_8));
    }
    private static String newCode(){
        byte[] bytes=new byte[16];new SecureRandom().nextBytes(bytes);
        StringBuilder out=new StringBuilder();
        for(int i=0;i<bytes.length;i++){
            if(i>0 && i%2==0)out.append('-');
            out.append(String.format(Locale.ROOT,"%02X",bytes[i]&255));
        }
        return out.toString();
    }

    // Không thay đổi phiên giao diện từ luồng nền. Đặt lại mật khẩu và đổi mã cùng một lần ghi.
    static synchronized Result check(Context c,String name,char[] password,Mode mode,String recovery,boolean rotate) throws Exception {
        name=name.trim();
        if(name.length()<3||name.length()>60||password.length<8)return fail("Kiểm tra tên đăng nhập và mật khẩu.");
        SharedPreferences p=prefs(c);
        String demo=demoName(c);
        if(normalized(name).equals(demo)){
            if(mode!=Mode.LOGIN)return fail("Tên này dành cho tài khoản mẫu.");
            if(!Arrays.equals(password,DEMO_PASSWORD.toCharArray()))
                return fail("Mật khẩu mẫu chưa đúng. Hãy chọn Dùng thử.");
            return new Result(null,demo,DEMO_DB,null);
        }
        String k=prefix(p,name);
        boolean exists=p.contains(k+"key");
        if(mode==Mode.REGISTER && exists)return fail("Tên đăng nhập đã được sử dụng.");
        if(mode!=Mode.REGISTER && !exists)return fail("Tên tài khoản hoặc thông tin xác thực chưa đúng.");
        if(p.getLong(k+"until",0)>System.currentTimeMillis())return fail("Vui lòng chờ 30 giây trước khi thử lại.");
        String file=k.isEmpty()?"chitieu.db":p.getString(k+"db",null);
        if(mode==Mode.REGISTER && !k.isEmpty())file="account_"+UUID.randomUUID()+".db";
        if(file==null) return fail("Không tìm thấy sổ của tài khoản.");
        if(mode==Mode.RESET){
            String hash=p.getString(k+"recovery",null);
            if(hash==null || !MessageDigest.isEqual(decode(hash),digest(recovery)))return wrong(p,k);
        }
        String algorithm=Build.VERSION.SDK_INT>=26?"PBKDF2WithHmacSHA256":"PBKDF2WithHmacSHA1";
        byte[] salt=new byte[16];
        if(mode==Mode.LOGIN){
            salt=decode(p.getString(k+"salt",""));
            algorithm=p.getString(k+"algorithm",algorithm);
        }else new SecureRandom().nextBytes(salt);
        byte[] key=PasswordKey.derive(password,salt,algorithm);
        try{
            if(mode==Mode.LOGIN && !MessageDigest.isEqual(key,decode(p.getString(k+"key",""))))return wrong(p,k);
            SharedPreferences.Editor edit=p.edit().remove(k+"errors").remove(k+"until");
            if(mode==Mode.REGISTER)edit.putString(k+"owner",name).putString(k+"db",file);
            if(mode!=Mode.LOGIN)edit.putString(k+"key",encode(key)).putString(k+"salt",encode(salt)).putString(k+"algorithm",algorithm);
            String code=null;
            if(mode!=Mode.LOGIN || rotate || !p.contains(k+"recovery")){
                code=newCode();
                edit.putString(k+"recovery",encode(digest(code)));
            }
            if(!edit.commit())return fail("Không lưu được thông tin tài khoản.");
            return new Result(null,p.getString(k+"owner",name),file,code);
        }finally{Arrays.fill(key,(byte)0);}
    }
}
