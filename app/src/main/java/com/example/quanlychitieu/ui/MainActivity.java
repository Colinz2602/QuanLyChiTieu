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
        super.onCreate(LocalAccount.active() ? savedInstanceState : null);
        if (!LocalAccount.active()) { LocalAccount.lock(this); return; }

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_main);
        LichJob.start(this);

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

        if(getIntent().getBooleanExtra("categories",false)){
            bottomNavigation.setVisibility(android.view.View.GONE);
            findViewById(R.id.quickAdd).setVisibility(android.view.View.GONE);
            if(savedInstanceState==null)getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container,new DanhMucFragment()).commit();
            return;
        }
        findViewById(R.id.quickAdd).setOnClickListener(v -> addEntry());
        bottomNavigation.setOnItemSelectedListener(
                item -> showFragment(item.getItemId())
        );

        getSupportFragmentManager().addOnBackStackChangedListener(() -> {
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (current != null && current.getTag() != null) {
                android.view.MenuItem item = bottomNavigation.getMenu().findItem(Integer.parseInt(current.getTag()));
                if (item != null) item.setChecked(true);
            }
        });
        if (savedInstanceState == null) {
            showFragment(R.id.nav_tong_quan);
        }
    }

    public String accountName(){return LocalAccount.name(this);}

    public void confirmLogout() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Đăng xuất khỏi " + LocalAccount.name(this) + "? Dữ liệu vẫn được giữ trên thiết bị.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng xuất", (dialog, which) -> LocalAccount.lock(this))
                .show();
    }

    private int page = 0;
    private void addEntry(){
        startActivity(new android.content.Intent(this, com.example.quanlychitieu.ui.giaodich.ThemSuaGiaoDichActivity.class));
    }
    public void openPage(int number){
        page=number;
        bottomNavigation.setSelectedItemId(R.id.nav_plus);
    }
    public void openTab(int id){bottomNavigation.setSelectedItemId(id);}
    private boolean showFragment(int itemId) {
        if(itemId==R.id.nav_create){addEntry();return false;}

        String tag = String.valueOf(itemId);

        Fragment currentFragment = getSupportFragmentManager()
                .findFragmentById(R.id.fragment_container);

        if (currentFragment != null
                && tag.equals(currentFragment.getTag())) {
            return true;
        }

        Fragment fragment;

        if (itemId == R.id.nav_plus) { fragment = new TaiChinhFragment();
            Bundle args=new Bundle();args.putInt("page",page);fragment.setArguments(args);page=0; } else if (itemId == R.id.nav_tong_quan) {

            fragment = new TongQuanFragment();

        } else if (itemId == R.id.nav_giao_dich) {

            fragment = new GiaoDichFragment();



        } else if (itemId == R.id.nav_ngan_sach) {

            fragment = new NganSachFragment();

        } else {

            return false;
        }

        androidx.fragment.app.FragmentManager fm = getSupportFragmentManager();
        if (fm.isStateSaved()) return false;
        if (itemId == R.id.nav_tong_quan && fm.getBackStackEntryCount() > 0) {
            fm.popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
            return true;
        }
        androidx.fragment.app.FragmentTransaction tx = fm.beginTransaction()
                .setReorderingAllowed(true).replace(R.id.fragment_container, fragment, tag);
        if (itemId != R.id.nav_tong_quan) tx.addToBackStack(tag);
        tx.commit();

        return true;
    }
}