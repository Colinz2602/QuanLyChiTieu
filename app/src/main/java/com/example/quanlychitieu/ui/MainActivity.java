package com.example.quanlychitieu.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.ui.danhmuc.DanhMucFragment;
import com.example.quanlychitieu.ui.giaodich.GiaoDichFragment;
import com.example.quanlychitieu.ui.ngansach.NganSachFragment;
import com.example.quanlychitieu.ui.tongquan.TongQuanFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        bottomNavigation = findViewById(R.id.bottom_navigation);

        bottomNavigation.setOnItemSelectedListener(
                item -> showFragment(item.getItemId())
        );

        // Không tạo lại Fragment khi Activity được khôi phục
        if (savedInstanceState == null) {
            showFragment(R.id.nav_tong_quan);
        }
    }

    private boolean showFragment(int itemId) {

        String tag = String.valueOf(itemId);

        Fragment currentFragment = getSupportFragmentManager()
                .findFragmentById(R.id.fragment_container);

        // Không tạo lại Fragment nếu đang ở đúng tab
        if (currentFragment != null
                && tag.equals(currentFragment.getTag())) {
            return true;
        }

        Fragment fragment;

        if (itemId == R.id.nav_tong_quan) {

            fragment = new TongQuanFragment();

        } else if (itemId == R.id.nav_giao_dich) {

            fragment = new GiaoDichFragment();

        } else if (itemId == R.id.nav_danh_muc) {

            fragment = new DanhMucFragment();

        } else if (itemId == R.id.nav_ngan_sach) {

            fragment = new NganSachFragment();

        } else {

            return false;
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment, tag)
                .commit();

        return true;
    }
}