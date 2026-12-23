package com.example.quanlychitieu.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.*;
import com.example.quanlychitieu.R;
import java.util.Arrays;
import java.util.concurrent.*;

public class LoginActivity extends AppCompatActivity {
    private static final ExecutorService worker=Executors.newSingleThreadExecutor();
    private EditText user,password,confirm;
    private TextView error;
    private Button submit;
    private LocalAccount.Mode mode;
    private EditText recovery;
    private CheckBox rotate;
    private Button change,forgot;
    private boolean busy;
    private final androidx.activity.OnBackPressedCallback back=new androidx.activity.OnBackPressedCallback(false){
        @Override public void handleOnBackPressed(){if(!busy)show(LocalAccount.Mode.LOGIN);}
    };

    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginRoot),(view,window)->{
            Insets in=window.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(in.left,in.top,in.right,in.bottom);
            return window;
        });
        user=findViewById(R.id.loginName);
        password=findViewById(R.id.loginSecret);
        confirm=findViewById(R.id.confirmSecret);
        error=findViewById(R.id.loginError);
        submit=findViewById(R.id.submitLogin);
        recovery=findViewById(R.id.recoveryCode);
        rotate=findViewById(R.id.rotateCode);
        change=findViewById(R.id.changeMode);
        forgot=findViewById(R.id.forgot);
        getOnBackPressedDispatcher().addCallback(this,back);
        change.setOnClickListener(v->show(mode==LocalAccount.Mode.LOGIN?LocalAccount.Mode.REGISTER:LocalAccount.Mode.LOGIN));
        forgot.setOnClickListener(v->show(LocalAccount.Mode.RESET));
        submit.setOnClickListener(v->authenticate());
        String demoName=LocalAccount.demoName(this);
        ((TextView)findViewById(R.id.demoHint)).setText(demoName+"  /  "+LocalAccount.DEMO_PASSWORD+"\nSổ mẫu dùng chung. Không nhập dữ liệu cá nhân.");
        findViewById(R.id.demoLogin).setOnClickListener(v->{
            show(LocalAccount.Mode.LOGIN);
            user.setText(demoName);
            password.setText(LocalAccount.DEMO_PASSWORD);
            authenticate();
        });
        show(state==null?LocalAccount.Mode.LOGIN
                :LocalAccount.Mode.valueOf(state.getString("mode","LOGIN")));
    }

    @Override protected void onSaveInstanceState(Bundle out){
        out.putString("mode",mode.name());
        super.onSaveInstanceState(out);
    }

    private void show(LocalAccount.Mode target){
        mode=target;
        boolean login=mode==LocalAccount.Mode.LOGIN, reset=mode==LocalAccount.Mode.RESET;
        back.setEnabled(!login);
        error.setText("");
        clearErrors();
        password.setText("");confirm.setText("");recovery.setText("");
        rotate.setChecked(false);
        rotate.setVisibility(login?View.VISIBLE:View.GONE);
        findViewById(R.id.demoLogin).setVisibility(login?View.VISIBLE:View.GONE);
        findViewById(R.id.demoHint).setVisibility(login?View.VISIBLE:View.GONE);
        forgot.setVisibility(login?View.VISIBLE:View.GONE);
        findViewById(R.id.confirmBox).setVisibility(login?View.GONE:View.VISIBLE);
        findViewById(R.id.recoveryBox).setVisibility(reset?View.VISIBLE:View.GONE);
        ((com.google.android.material.textfield.TextInputLayout)findViewById(R.id.secretBox))
                .setHint(reset?"Mật khẩu mới *":"Mật khẩu *");
        ((TextView)findViewById(R.id.loginHelp)).setText(login?
                "Đăng nhập để mở sổ chi tiêu của bạn.":
                reset?"Nhập tên tài khoản, mã khôi phục đã lưu và mật khẩu mới. Nếu vẫn nhớ mật khẩu, bạn có thể cấp lại mã khi đăng nhập.":
                LocalAccount.hasAccount(this)?"Tạo tài khoản mới với sổ chi tiêu riêng trên thiết bị này.":
                "Tạo tài khoản đầu tiên. Nếu có sổ cũ chưa gắn tài khoản, bạn sẽ tiếp quản sổ đó.");
        submit.setText(login?"Đăng nhập":reset?"Đặt lại mật khẩu":"Đăng ký");
        change.setText(login?"Chưa có tài khoản? Đăng ký":"Quay lại đăng nhập");
        setBusy(false);
    }

    private void setBusy(boolean value){
        busy=value;
        findViewById(R.id.demoLogin).setEnabled(!value);
        back.setEnabled(value||mode!=LocalAccount.Mode.LOGIN);
        for(View v:new View[]{submit,change,forgot,user,password,confirm,recovery,rotate})v.setEnabled(!value);
        if(value)submit.setText("Đang xử lý…");
    }

    private void clearErrors(){
        error.setText("");
        for(EditText field:new EditText[]{user,recovery,password,confirm}) field.setError(null);
    }

    private boolean required(EditText field,String message){
        if(!field.getText().toString().trim().isEmpty())return true;
        field.setError(message);
        field.requestFocus();
        return false;
    }

    private void authenticate(){
        if(busy)return;
        clearErrors();
        if(!required(user,"Vui lòng nhập tên đăng nhập"))return;
        String name=user.getText().toString().trim();
        if(name.length()<3||name.length()>60){
            user.setError("Tên đăng nhập cần từ 3 đến 60 ký tự");
            user.requestFocus();return;
        }
        if(mode==LocalAccount.Mode.RESET&&!required(recovery,"Vui lòng nhập mã khôi phục"))return;
        String code=recovery.getText().toString().trim();
        if(!required(password,"Vui lòng nhập mật khẩu"))return;
        if(password.length()<8){
            password.setError("Mật khẩu cần ít nhất 8 ký tự");
            password.requestFocus();return;
        }
        if(mode!=LocalAccount.Mode.LOGIN){
            if(!required(confirm,"Vui lòng nhập lại mật khẩu"))return;
            if(!android.text.TextUtils.equals(password.getText(),confirm.getText())){
                confirm.setError("Hai mật khẩu chưa trùng nhau");
                confirm.requestFocus();return;
            }
        }
        char[] secret=new char[password.length()];
        password.getText().getChars(0,secret.length,secret,0);
        boolean replace=rotate.isChecked();
        LocalAccount.Mode action=mode;
        error.setText("");
        setBusy(true);
        worker.execute(()->{
            try{
                LocalAccount.Result r=LocalAccount.check(getApplicationContext(),name,secret,action,code,replace);
                runOnUiThread(()->complete(r,action));
            }catch(Exception ex){
                runOnUiThread(()->{
                    if(isFinishing()||isDestroyed())return;
                    show(action);error.setText("Không thể xác thực trên thiết bị này.");
                });
            }finally{Arrays.fill(secret,'\0');}
        });
    }

    private void complete(LocalAccount.Result result,LocalAccount.Mode action){
        if(isFinishing()||isDestroyed())return;
        show(action);
        if(result.error!=null){error.setText(result.error);return;}
        if(result.code==null){openBook(result);return;}
        String title=action==LocalAccount.Mode.RESET?"Đã đặt lại mật khẩu":"Lưu mã khôi phục";
        androidx.appcompat.app.AlertDialog dialog=new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage("Tài khoản "+result.user+"\n\n"+result.code+
                "\n\nLưu mã ở nơi riêng tư. Mã chỉ hiển thị lần này và sẽ hết hiệu lực sau khi dùng hoặc cấp lại. Không chia sẻ mã với người khác.")
            .setCancelable(false)
            .setPositiveButton("Tôi đã lưu mã",(d,w)->{
                if(action==LocalAccount.Mode.RESET)show(LocalAccount.Mode.LOGIN);
                else openBook(result);
            }).create();
        if(dialog.getWindow()!=null)dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
        TextView message=dialog.findViewById(android.R.id.message);
        if(message!=null)message.setTextIsSelectable(true);
    }

    private void openBook(LocalAccount.Result r){
        LocalAccount.enter(r);
        startActivity(new Intent(this,MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
