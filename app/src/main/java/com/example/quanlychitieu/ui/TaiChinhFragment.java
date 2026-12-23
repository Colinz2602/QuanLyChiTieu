package com.example.quanlychitieu.ui;

import android.app.DatePickerDialog;
import com.example.quanlychitieu.R;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts.*;
import com.example.quanlychitieu.database.*;
import com.example.quanlychitieu.model.NganSach;
import com.example.quanlychitieu.utils.DateUtils;
import java.util.*;
import java.text.*;

public class TaiChinhFragment extends Fragment {
    private SQLiteDatabase db;
    private LinearLayout body;
    private ScrollView scroll;
    private int page;
    private final ArrayList<Integer> previous = new ArrayList<>();
    private final Calendar month=Calendar.getInstance(Locale.US);
    private final String[] pages={"Ví & chuyển tiền","Ngân sách danh mục","Thống kê & dự báo","Mục tiêu tiết kiệm","Giao dịch định kỳ","Sao lưu & báo cáo"};
    private final String[] cycles={"Hằng ngày","Hằng tuần","Hằng tháng"};
    private final String today(){return DateUtils.ngayHienTai();}
    private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
    private int GREEN,INK,RED,GOLD;
    private int color(int id){ return requireContext().getColor(id); }

    @Override public View onCreateView(LayoutInflater inflater,ViewGroup parent,Bundle state){
        db=DatabaseHelper.getInstance(requireContext()).getWritableDatabase();
        if(state==null && body==null && LocalAccount.isDemo())month.set(2026,Calendar.DECEMBER,1);
        if(state==null && body==null && getArguments()!=null)page=getArguments().getInt("page");
        if(state!=null){
            previous.clear();
            ArrayList<Integer> history = state.getIntegerArrayList("history");
            if(history!=null) previous.addAll(history);
            page=state.getInt("page"); month.setTimeInMillis(state.getLong("month"));}
        LinearLayout root=box(null);
        GREEN=color(R.color.thu); INK=color(R.color.ink);
        RED=color(R.color.chi); GOLD=color(R.color.canh_bao);
        root.setBackgroundColor(color(R.color.nen));
        root.setPadding(dp(16),dp(16),dp(16),0);
        LinearLayout header=box(root);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        View back=inflater.inflate(R.layout.go_back,header,false);
        header.addView(back);
        back.setOnClickListener(v->requireActivity().getOnBackPressedDispatcher().onBackPressed());
        TextView heading=text(header,"Mở rộng");
        heading.setTextSize(21);heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setPadding(0,dp(6),0,dp(12));
        Spinner nav=options(root,pages);
        nav.setSelection(page);
        androidx.activity.OnBackPressedCallback step = new androidx.activity.OnBackPressedCallback(!previous.isEmpty()) {
            @Override public void handleOnBackPressed(){
                page=previous.remove(previous.size()-1);
                setEnabled(!previous.isEmpty());
                nav.setSelection(page);
                render();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),step);
        scroll=new ScrollView(requireContext());
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        body=box(null);
        scroll.addView(body);
        nav.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onItemSelected(AdapterView<?> a,View v,int i,long id){
                if(i==page)return;
                previous.add(page);
                step.setEnabled(true);
                page=i; render();
            }
            public void onNothingSelected(AdapterView<?> a){}
        });
        render();
        return root;
    }
    @Override public void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);out.putIntegerArrayList("history",new ArrayList<>(previous));out.putInt("page",page);out.putLong("month",month.getTimeInMillis());
    }
    private LinearLayout box(LinearLayout host){
        LinearLayout b=new LinearLayout(requireContext()); b.setOrientation(LinearLayout.VERTICAL);
        if(host!=null) host.addView(b,-1,-2);
        return b;
    }
    private LinearLayout card(String title){
        LinearLayout b=box(body);
        
        b.setBackgroundResource(R.drawable.shell); b.setPadding(dp(15),dp(12),dp(15),dp(12));
        ((LinearLayout.LayoutParams)b.getLayoutParams()).setMargins(0,dp(6),0,dp(6));
        TextView h=text(b,title);h.setTypeface(Typeface.DEFAULT_BOLD);h.setTextSize(18);
        return b;
    }
    private TextView text(LinearLayout b,String s){
        TextView t=new TextView(requireContext()); t.setText(s); t.setTextColor(INK);t.setTextSize(15);
        t.setPadding(0,dp(4),0,dp(4)); b.addView(t); return t;
    }
    private void note(String s){Toast.makeText(requireContext(),s,Toast.LENGTH_LONG).show();}
    private Button button(LinearLayout b,String s,Runnable action){
        com.google.android.material.button.MaterialButton t=new com.google.android.material.button.MaterialButton(requireContext());
        t.setCornerRadius(dp(15)); t.setMinHeight(dp(54));t.setTextSize(15);
        t.setPadding(dp(6),0,dp(6),0);t.setText(s);t.setAllCaps(false);
        t.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color(R.color.cobalt)));t.setTextColor(color(R.color.on_action));
        if(s.startsWith("Gỡ")||s.startsWith("Dừng")||s.startsWith("Khôi phục")){
            t.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color(R.color.field)));
            t.setTextColor(RED);
        }
        t.setOnClickListener(v->{try{action.run();}catch(FieldError ignored){return;}catch(RuntimeException e){note("Kiểm tra dữ liệu, tên trùng hoặc số tiền.");}});
        b.addView(t,-1,-2);return t;
    }
    private EditText input(LinearLayout b,String hint,boolean money){
        return input(b,hint,money,true);
    }
    private EditText input(LinearLayout b,String hint,boolean money,boolean required){
        String label=required?hint+" *":hint;
        EditText e=new EditText(requireContext());e.setHint(label);e.setSingleLine();e.setTextColor(INK);e.setHintTextColor(color(R.color.chu_phu));
        e.setBackgroundResource(R.drawable.field);e.setTextSize(16);e.setMinHeight(dp(52));
        e.setPadding(dp(14),dp(8),dp(14),dp(8));
        if(money)e.setInputType(InputType.TYPE_CLASS_NUMBER);
        b.addView(e);((LinearLayout.LayoutParams)e.getLayoutParams()).setMargins(0,dp(5),0,dp(5));return e;
    }
    private Button date(LinearLayout b){
        Button d=new Button(requireContext());d.setBackgroundResource(R.drawable.field);d.setTextColor(color(R.color.primary));d.setText(today());b.addView(d);
        d.setOnClickListener(v->{
            Calendar c=KyHan.parse(d.getText().toString());
            DatePickerDialog picker=new DatePickerDialog(requireContext(),(a,y,m,i)->d.setText(String.format(Locale.US,"%04d-%02d-%02d",y,m+1,i)),c.get(1),c.get(2),c.get(5));
            picker.getDatePicker().setMinDate(KyHan.parse(today()).getTimeInMillis());picker.show();
        });
        return d;
    }
    private Spinner options(LinearLayout b,String... items){
        Spinner s=new Spinner(requireContext());
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(requireContext(),android.R.layout.simple_spinner_item,items){
            @Override public View getView(int p,View v,ViewGroup parent){
                TextView t=(TextView)super.getView(p,v,parent);t.setTextColor(color(R.color.primary));t.setTextSize(16);return t;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setBackgroundResource(R.drawable.pick);s.setPadding(dp(8),0,dp(30),0);
        s.setAdapter(adapter);b.addView(s,-1,dp(52)); return s;
    }
    private class Pick {
        ArrayList<Long> ids=new ArrayList<>();Spinner s;
        Pick(LinearLayout b,String label,String sql){
            text(b,label+" *");
            ArrayList<String> names=new ArrayList<>();
            try(Cursor c=query(sql)){while(c.moveToNext()){ids.add(c.getLong(0));names.add(c.getString(1));}}
            s=options(b,names.toArray(new String[0]));
        }
        long id(){
            int pos=s.getSelectedItemPosition();
            if(pos<0||pos>=ids.size()){
                note("Chưa có lựa chọn. Hãy tạo ví hoặc danh mục phù hợp trước.");
                throw new FieldError();
            }
            return ids.get(pos);
        }
    }
    private Pick wallet(LinearLayout b,String label){return new Pick(b,label,"SELECT id,ten FROM Vi ORDER BY id");}
    // Dừng thao tác sau khi đã hiển thị lỗi cụ thể tại trường nhập.
    private static class FieldError extends RuntimeException {}
    private FieldError invalid(TextView field,String message){
        field.setError(message);
        field.requestFocus();
        return new FieldError();
    }
    private String value(TextView e){
        String v=e.getText().toString().trim();
        if(v.isEmpty())throw invalid(e,"Vui lòng nhập "+e.getHint().toString().replace(" *","").toLowerCase(new Locale("vi","VN")));
        return v;
    }
    private long amount(EditText e){
        try{
            long n=Long.parseLong(value(e));
            if(n<=0)throw invalid(e,"Số tiền phải lớn hơn 0");
            if(n>1000000000000000L)throw invalid(e,"Số tiền vượt quá giới hạn cho phép");
            return n;
        }catch(NumberFormatException ex){
            throw invalid(e,"Số tiền không hợp lệ hoặc quá lớn");
        }
    }
    private Cursor query(String sql,String... args){return db.rawQuery(sql,args);}
    private long sum(String sql,String... args){try(Cursor c=query(sql,args)){return c.moveToFirst()?c.getLong(0):0;}}
    private String cash(long n){return NumberFormat.getIntegerInstance(new Locale("vi","VN")).format(n)+" đ";}
    private void save(String sql,Object... args){db.execSQL(sql,args);render();note("Đã lưu");}
    private void confirm(String msg,Runnable r){
        new AlertDialog.Builder(requireContext()).setMessage(msg).setNegativeButton("Hủy",null)
                .setPositiveButton("Đồng ý",(d,i)->r.run()).show();
    }
    private int m(){return month.get(Calendar.MONTH)+1;}
    private int y(){return month.get(Calendar.YEAR);}
    private String key(Calendar c){return new SimpleDateFormat("yyyy-MM",Locale.US).format(c.getTime());}
    private void render(){
        body.removeAllViews();scroll.scrollTo(0,0);
        if(page==1||page==2||page==5){
            LinearLayout row=box(body);row.setOrientation(LinearLayout.HORIZONTAL);
            for(int k=-1;k<=1;k++){
                final int delta=k;
                Button btn=button(row,k==0?m()+"/"+y():k<0?"‹ Trước":"Sau ›",()->{
                    if(delta==0)month.setTime(new Date());else month.add(Calendar.MONTH,delta);render();
                });
                LinearLayout.LayoutParams size=new LinearLayout.LayoutParams(0,-2,1);
                size.setMargins(dp(2),0,dp(2),0);btn.setLayoutParams(size);btn.setTextSize(13);
                if(delta!=0){
                    btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color(R.color.soft)));
                    btn.setTextColor(color(R.color.primary));
                }
            }
        }
        switch(page){
            case 0: wallets();break;
            case 1: budgets();break;
            case 2: report();break;
            case 3: goals();break;
            case 4: schedules();break;
            case 5: files();break;
        }
    }
    private void wallets(){
        long free=sum("SELECT sum(du) FROM SoDu"),held=sum("SELECT sum(tien) FROM Gop");
        LinearLayout totals=card("Tổng tài sản  ·  "+cash(free+held));
        text(totals,"Khả dụng  "+cash(free)+"\nTiết kiệm  "+cash(held));
        try(Cursor c=query("SELECT ten,du FROM SoDu ORDER BY id")){
            while(c.moveToNext())text(totals,c.getString(0)+"   •   "+cash(c.getLong(1))).setTextColor(c.getLong(1)<0?RED:GREEN);
        }
        LinearLayout b=card("Thêm ví");
        EditText name=input(b,"Tên ví",false),initial=input(b,"Số dư đầu kỳ (mặc định 0)",true,false);
        button(b,"Tạo ví",()->save("INSERT INTO Vi(ten,dau) VALUES(?,?)",value(name),initial.getText().toString().trim().isEmpty()||value(initial).equals("0")?0:amount(initial)));
        if(sum("SELECT count(*) FROM Vi")<2)return;
        LinearLayout transfer=card("Chuyển nội bộ");
        Pick from=wallet(transfer,"Từ ví"),to=wallet(transfer,"Đến ví");to.s.setSelection(1);
        EditText n=input(transfer,"Số tiền",true);
        button(transfer,"Chuyển tiền",()->{
            if(from.id()==to.id()){note("Chọn hai ví khác nhau");return;}
            if(amount(n)>balance(from)){note("Ví nguồn không đủ tiền");return;}
            save("INSERT INTO Chuyen(tu,den,tien,ngay) VALUES(?,?,?,?)",from.id(),to.id(),amount(n),today());
        });
        try(Cursor c=query("SELECT ngay,a.ten,b.ten,tien FROM Chuyen x JOIN Vi a ON a.id=x.tu JOIN Vi b ON b.id=x.den ORDER BY x.id DESC LIMIT 10")){
            while(c.moveToNext())text(transfer,c.getString(0)+"  "+c.getString(1)+" → "+c.getString(2)+"  "+cash(c.getLong(3)));
        }
    }
    private long balance(Pick w){return sum("SELECT du FROM SoDu WHERE id=?",String.valueOf(w.id()));}
    private void bar(LinearLayout b,double ratio,int color){
        ProgressBar p=new ProgressBar(requireContext(),null,android.R.attr.progressBarStyleHorizontal);
        p.setProgressTintList(android.content.res.ColorStateList.valueOf(color));p.setMax(1000);
        p.setProgress((int)(1000*Math.min(1,ratio)));b.addView(p,-1,dp(14));
    }
    private void budgets(){
        LinearLayout b=card("Hạn mức theo danh mục");
        Pick dm=new Pick(b,"Khoản chi","SELECT id,ten FROM DanhMuc WHERE loai=0 ORDER BY ten");
        EditText limit=input(b,"Hạn mức tháng (đ)",true);
        NganSachDB ns=new NganSachDB(requireContext());
        button(b,"Đặt hoặc cập nhật",()->{
            if(ns.datNganSach(new NganSach(0,m(),y(),amount(limit),(int)dm.id())))render();else note("Không lưu được");
        });
        try(Cursor c=query("SELECT n.id,d.ten,d.id,n.han_muc FROM NganSach n JOIN DanhMuc d ON n.danh_muc_id=d.id WHERE thang=? AND nam=?",String.valueOf(m()),String.valueOf(y()))){
            while(c.moveToNext()){
                int id=c.getInt(0);long max=c.getLong(3),spent=new GiaoDichDB(requireContext()).tongChiTheoDanhMuc(c.getInt(2),m(),y());
                double r=(double)spent/max;int color=r>=1?RED:r>=.8?GOLD:GREEN;
                LinearLayout row=card(c.getString(1)+"  ·  "+(long)(100*r)+"%");
                text(row,cash(spent)+" / "+cash(max));bar(row,r,color);
                text(row,(r>1?"Vượt ":r==1?"Đã hết hạn mức · ":r>=.9?"Sắp hết · còn ":r>=.8?"Đã dùng ≥ 80% · còn ":"Còn ")+cash(Math.abs(max-spent))).setTextColor(color);
                button(row,"Gỡ hạn mức",()->confirm("Gỡ hạn mức này?",()->{ns.delete(id);render();}));
            }
        }
    }
    private void report(){
        GiaoDichDB gd=new GiaoDichDB(requireContext());
        long income=gd.tongTheoLoai(1,m(),y()),expense=gd.tongTheoLoai(0,m(),y());
        LinearLayout b=card("Chênh lệch  ·  "+cash(income-expense));
        text(b,"Thu  "+cash(income)).setTextColor(GREEN);text(b,"Chi  "+cash(expense)).setTextColor(RED);
        if(income>0)text(b,String.format("Tỷ lệ tiết kiệm  %.1f%%",100.0*(income-expense)/income));
        Calendar c=(Calendar)month.clone();c.add(Calendar.MONTH,-1);
        long prev=gd.tongTheoLoai(0,c.get(2)+1,c.get(1));
        boolean current=key(month).equals(today().substring(0,7));
        if(current){
            int day=Calendar.getInstance().get(5),days=month.getActualMaximum(5);
            long actual=sum("SELECT sum(so_tien) FROM GiaoDich g JOIN DanhMuc d ON g.danh_muc_id=d.id WHERE d.loai=0 AND ngay BETWEEN ? AND ?",key(month)+"-01",today());
            long forecast=Math.round((double)actual*days/day);
            text(b,"Dự báo cuối tháng  "+cash(forecast)+"\nTheo mức chi trung bình "+cash(actual/day)+"/ngày, đến hết hôm nay.").setTextColor(GREEN);
            NganSach ns=new NganSachDB(requireContext()).getByThang(m(),y(),null);
            if(ns!=null){
                long cap=ns.getHanMuc();
                if(forecast>cap)text(b,"Dự kiến vượt "+cash(forecast-cap)).setTextColor(RED);
                if(day<days)text(b,"Còn có thể chi "+cash(Math.max(0,cap-expense)/(days-day))+"/ngày từ mai.");
            }
        }
        if(prev>0)text(b,String.format("So với cả tháng trước, tổng chi thay đổi %+.1f%%",100.0*(expense-prev)/prev));
        LinearLayout bars=card("6 tháng  ·  Thu và chi");
        long[] series=new long[12];long max=1;c.add(Calendar.MONTH,-4);
        for(int i=0;i<12;i++){
            series[i]=gd.tongTheoLoai(i%2==0?1:0,c.get(2)+1,c.get(1));
            max=Math.max(max,series[i]);if(i%2==1)c.add(Calendar.MONTH,1);
        }
        c.add(Calendar.MONTH,-6);
        for(int i=0;i<12;i+=2){
            text(bars,key(c)+"   •   "+cash(series[i])+" / "+cash(series[i+1]));
            bar(bars,series[i]/(double)max,GREEN);bar(bars,series[i+1]/(double)max,RED);
            c.add(Calendar.MONTH,1);
        }
        LinearLayout parts=card("Cơ cấu chi tiêu");
        if(expense==0)text(parts,"Chưa có khoản chi.");
        try(Cursor cur=query("SELECT ten,sum(so_tien) FROM GiaoDich g JOIN DanhMuc d ON d.id=g.danh_muc_id WHERE loai=0 AND substr(ngay,1,7)=? GROUP BY d.id ORDER BY 2 DESC",key(month))){
            while(cur.moveToNext()){
                double pct=cur.getLong(1)/(double)expense;
                text(parts,cur.getString(0)+"  "+cash(cur.getLong(1))+String.format("  %.1f%%",pct*100));bar(parts,pct,GREEN);
            }
        }
    }
    private void goals(){
        TextView title=text(body,"Tổng tiết kiệm");
        title.setGravity(Gravity.CENTER);title.setTypeface(Typeface.DEFAULT_BOLD);
        TextView total=text(body,cash(sum("SELECT sum(tien) FROM Gop")));
        total.setGravity(Gravity.CENTER);total.setBackgroundResource(R.drawable.circle);
        total.setTextColor(Color.WHITE);total.setTextSize(19);total.setPadding(dp(8),0,dp(8),0);
        LinearLayout.LayoutParams circle=new LinearLayout.LayoutParams(dp(142),dp(142));
        circle.gravity=Gravity.CENTER;circle.setMargins(0,dp(12),0,dp(18));total.setLayoutParams(circle);
        total.setElevation(dp(6));
        LinearLayout b=card("Mục tiêu mới");
        EditText name=input(b,"Tên mục tiêu",false),target=input(b,"Số tiền cần đạt",true);
        text(b,"Hạn hoàn thành *");Button due=date(b);
        button(b,"Tạo mục tiêu",()->save("INSERT INTO Muc(ten,dich,han) VALUES(?,?,?)",value(name),amount(target),value(due)));
        body.removeView(b);
        try(Cursor c=query("SELECT m.id,ten,dich,han,ifnull(sum(tien),0) FROM Muc m LEFT JOIN Gop g ON g.muc=m.id GROUP BY m.id ORDER BY m.id DESC")){
            while(c.moveToNext()){
                long id=c.getLong(0),targetSum=c.getLong(2),saved=c.getLong(4);
                String end=c.getString(3);
                LinearLayout row=card(c.getString(1)+"  ·  "+end);
                text(row,cash(saved)+" / "+cash(targetSum));bar(row,(double)saved/targetSum,color(R.color.cobalt));
                long days=Math.max(1,1+Math.round((KyHan.parse(end).getTimeInMillis()-KyHan.parse(today()).getTimeInMillis())/86400000.0));
                text(row,saved>=targetSum?"Đã hoàn thành":end.compareTo(today())<0?"Quá hạn · thiếu "+cash(targetSum-saved):"Cần góp "+cash((targetSum-saved+days-1)/days)+"/ngày");
                Pick vi=wallet(row,"Ví góp hoặc nhận tiền");
                EditText n=input(row,"Số tiền",true);
                button(row,"Góp vào mục tiêu",()->{
                    if(amount(n)>balance(vi)){note("Ví không đủ tiền");return;}
                    save("INSERT INTO Gop(muc,vi,tien,ngay) VALUES(?,?,?,?)",id,vi.id(),amount(n),today());
                });
                button(row,"Rút về ví",()->{
                    if(amount(n)>saved){note("Vượt số đã góp");return;}
                    save("INSERT INTO Gop(muc,vi,tien,ngay) VALUES(?,?,?,?)",id,vi.id(),-amount(n),today());
                });
                try(Cursor h=query("SELECT ngay,ten,tien FROM Gop JOIN Vi ON Vi.id=Gop.vi WHERE muc=? ORDER BY Gop.id DESC LIMIT 5",String.valueOf(id))){
                    while(h.moveToNext())text(row,h.getString(0)+" · "+h.getString(1)+" · "+cash(h.getLong(2)));
                }
            }
        }
        body.addView(b);
    }
    private void schedules(){
        LinearLayout b=card("Tự động ghi thu chi");
        EditText title=input(b,"Tên khoản định kỳ",false),money=input(b,"Số tiền",true);
        Pick w=wallet(b,"Ví");
        Pick cat=new Pick(b,"Loại giao dịch","SELECT id,CASE loai WHEN 1 THEN 'Thu · ' ELSE 'Chi · ' END || ten FROM DanhMuc ORDER BY loai,ten");
        text(b,"Chu kỳ *");Spinner freq=options(b,cycles);freq.setSelection(2);text(b,"Ngày ghi lần đầu *");Button first=date(b);
        text(b,"Nếu chọn hôm nay, ứng dụng ghi ngay kỳ đầu tiên.");
        button(b,"Bật lịch",()->{
            db.execSQL("INSERT INTO Lich(ten,dm,vi,tien,ky,lan,goc) VALUES(?,?,?,?,?,?,?)",new Object[]{value(title),cat.id(),w.id(),amount(money),freq.getSelectedItemPosition(),value(first),KyHan.parse(value(first)).get(5)});
            LichJob.run(db);render();
        });
        body.removeView(b);
        try(Cursor c=query("SELECT l.id,l.ten,d.ten,v.ten,tien,ky,lan FROM Lich l JOIN DanhMuc d ON d.id=l.dm JOIN Vi v ON v.id=l.vi ORDER BY lan")){
            while(c.moveToNext()){
                long id=c.getLong(0); LinearLayout row=card(c.getString(1)+" · "+cash(c.getLong(4)));
                text(row,c.getString(2)+" · "+c.getString(3)+"\n"+cycles[c.getInt(5)]+" · Kỳ tới "+c.getString(6));
                button(row,"Dừng lịch",()->confirm("Dừng lịch và giữ các giao dịch đã ghi?",()->save("DELETE FROM Lich WHERE id=?",id)));
            }
        }
        body.addView(b);
    }
    private final ActivityResultLauncher<String> backup=registerForActivityResult(new CreateDocument("application/json"),u->transfer(u,0));
    private final ActivityResultLauncher<String[]> restore=registerForActivityResult(new OpenDocument(),u->transfer(u,1));
    private final ActivityResultLauncher<String> csv=registerForActivityResult(new CreateDocument("text/csv"),u->transfer(u,2));
    private final ActivityResultLauncher<String> pdf=registerForActivityResult(new CreateDocument("application/pdf"),u->transfer(u,3));
    private void files(){
        LinearLayout b=card("Báo cáo tháng "+m()+"/"+y());
        button(b,"Xuất giao dịch CSV cho Excel",()->csv.launch("GiaoDich-"+key(month)+".csv"));
        button(b,"Xuất báo cáo PDF",()->pdf.launch("BaoCao-"+key(month)+".pdf"));
        LinearLayout a=card("Dữ liệu của "+LocalAccount.name(requireContext()));
        text(a,"Bản sao JSON chứa toàn bộ dữ liệu tài chính, chưa mã hóa. Chỉ lưu ở nơi riêng tư.");
        button(a,"Sao lưu toàn bộ",()->backup.launch("ChiTieu-"+today()+".json"));
        if(LocalAccount.isDemo()){text(a,"Không nhập bản sao cá nhân vào sổ mẫu dùng chung.");return;}
        button(a,"Khôi phục từ JSON",()->restore.launch(new String[]{"application/json","text/plain","application/octet-stream"}));
    }
    private void transfer(android.net.Uri uri,int type){
        if(uri==null)return;
        android.content.Context ctx=requireContext().getApplicationContext();
        String period=key(month);
        String owner=LocalAccount.name(ctx);
        Runnable task=()->new Thread(()->{
            try{
                DuLieu.process(ctx.getContentResolver(),db,uri,type,period,owner);
                new android.os.Handler(android.os.Looper.getMainLooper()).post(()->{
                    Toast.makeText(ctx,"Đã hoàn tất",Toast.LENGTH_LONG).show();
                    if(type==1&&isAdded()&&getView()!=null)requireActivity().recreate();
                });
            }catch(Exception e){
                new android.os.Handler(android.os.Looper.getMainLooper()).post(()->Toast.makeText(ctx,"ACCOUNT_MISMATCH".equals(e.getMessage())?"Bản sao không thuộc tài khoản này.":"Không thể xử lý tệp. Kiểm tra định dạng và quyền truy cập.",Toast.LENGTH_LONG).show());
            }
        }).start();
        if(type==1)confirm("Thay dữ liệu của "+owner+" bằng bản sao? Các lịch quá hạn sẽ được ghi bù. Hãy sao lưu trước.",task);
        else task.run();
    }
}
