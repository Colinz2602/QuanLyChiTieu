package com.example.quanlychitieu.ui;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.database.DanhMucDB;
import com.example.quanlychitieu.database.GiaoDichDB;
import com.example.quanlychitieu.database.NganSachDB;
import com.example.quanlychitieu.model.DanhMuc;
import com.example.quanlychitieu.model.GiaoDich;
import com.example.quanlychitieu.model.NganSach;
import com.example.quanlychitieu.utils.DateUtils;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        DanhMucDB dmDao = new DanhMucDB(this);
        NganSachDB nsDao = new NganSachDB(this);

// Thêm danh mục mới, rồi thử thêm trùng tên
        long a = dmDao.insert(new DanhMuc(0, "Cà phê", DanhMuc.LOAI_CHI, "☕"));
        long b = dmDao.insert(new DanhMuc(0, "Cà phê", DanhMuc.LOAI_CHI, "☕"));
        Log.d("TEST_DB", "Insert lần 1 = " + a + ", lần 2 (trùng) = " + b);   // lần 2 phải là -1

// Danh mục đang có giao dịch thì không xóa được
        DanhMuc anUong = dmDao.getAllByLoai(DanhMuc.LOAI_CHI).get(0);
        Log.d("TEST_DB", "Xóa danh mục đang dùng = " + dmDao.delete(anUong.getId()));  // -1 nếu đã có giao dịch

// Ngân sách: đặt 2 lần, chỉ được 1 dòng
        int t = DateUtils.thangHienTai(), n = DateUtils.namHienTai();
        nsDao.datNganSach(new NganSach(0, t, n, 3000000, null));
        nsDao.datNganSach(new NganSach(0, t, n, 3500000, null));
        Log.d("TEST_DB", "Số ngân sách tháng này = " + nsDao.getAllByThang(t, n).size());  // 1
        Log.d("TEST_DB", "Hạn mức = " + com.nhom.quanlychitieu.utils.MoneyUtils.dinhDang(nsDao.getByThang(t, n, null).getHanMuc()));  // 3.500.000 ₫
    }
}