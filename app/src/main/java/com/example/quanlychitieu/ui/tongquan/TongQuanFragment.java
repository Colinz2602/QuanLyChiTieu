package com.example.quanlychitieu.ui.tongquan;

import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteException;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.ui.MainActivity;
import com.example.quanlychitieu.ui.ExpenseArc;
import com.example.quanlychitieu.model.GiaoDich;
import com.example.quanlychitieu.ui.giaodich.ThemSuaGiaoDichActivity;
import android.content.Intent;
import com.example.quanlychitieu.database.GiaoDichDB;
import com.example.quanlychitieu.database.NganSachDB;
import com.example.quanlychitieu.model.NganSach;
import com.example.quanlychitieu.model.ThongKeDanhMuc;
import com.example.quanlychitieu.utils.DateUtils;
import com.example.quanlychitieu.utils.MoneyUtils;

import java.util.ArrayList;
import java.util.List;

public class TongQuanFragment extends Fragment {

    private Spinner spThangTongQuan;
    private Spinner spNamTongQuan;

    private TextView tvSoDuTongQuan;
    private TextView tvTongThu;
    private TextView tvTongChi;

    private TextView tvHanMucTongQuan;
    private TextView tvConLaiTongQuan;
    private TextView tvTyLeTongQuan;
    private TextView tvCanhBaoTongQuan;

    private TextView tvThongKeTrong;
    private TextView tvLoiTongQuan;

    private ProgressBar progressNganSachTongQuan;

    private LinearLayout llThongKeDanhMuc;

    private GiaoDichDB giaoDichDB;
    private NganSachDB nganSachDB;

    public TongQuanFragment() {
        super(R.layout.fragment_tong_quan);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {

        super.onViewCreated(view, savedInstanceState);

        anhXa(view);
        MainActivity host=(MainActivity)requireActivity();
        ((TextView)view.findViewById(R.id.ownerName)).setText(host.accountName());
        view.findViewById(R.id.signOut).setOnClickListener(v -> host.confirmLogout());
        view.findViewById(R.id.manageCats).setOnClickListener(v ->
                startActivity(new Intent(host,MainActivity.class).putExtra("categories",true)));
        view.findViewById(R.id.quickSave).setOnClickListener(v -> host.openPage(3));
        view.findViewById(R.id.quickRepeat).setOnClickListener(v -> host.openPage(4));
        view.findViewById(R.id.quickBudget).setOnClickListener(v -> host.openTab(R.id.nav_ngan_sach));
        view.findViewById(R.id.showAll).setOnClickListener(v -> host.openTab(R.id.nav_giao_dich));
        tvTongChi.setOnClickListener(v -> host.openPage(2));
        tvTongThu.setOnClickListener(v -> host.openTab(R.id.nav_giao_dich));
        tvSoDuTongQuan.setOnClickListener(v -> host.openPage(0));

        khoiTaoDatabase();

        khoiTaoSpinnerThang();

        khoiTaoSpinnerNam();
    }

    private void recent(List<GiaoDich> entries){
        LinearLayout list=requireView().findViewById(R.id.latest);
        list.removeAllViews();
        if(entries.isEmpty()){
            TextView empty=new TextView(requireContext());
            empty.setText("Chưa có giao dịch trong tháng. Nhấn + để thêm.");
            empty.setPadding(0,dpSangPx(14),0,dpSangPx(14));list.addView(empty);
        }
        for(int i=0;i<Math.min(3,entries.size());i++){
            GiaoDich g=entries.get(i);
            View row=getLayoutInflater().inflate(R.layout.recent_row,list,false);
            String icon=g.getBieuTuongDanhMuc();
            ((TextView)row.findViewById(R.id.recentIcon)).setText(icon==null||icon.isEmpty()?"•":icon);
            ((TextView)row.findViewById(R.id.recentTitle)).setText(g.getTenDanhMuc());
            ((TextView)row.findViewById(R.id.recentDate)).setText(DateUtils.dinhDangHienThi(g.getNgay()));
            ((TextView)row.findViewById(R.id.recentWallet)).setText(g.tenVi);
            ((TextView)row.findViewById(R.id.recentAmount)).setText((g.getLoai()==1?"+ ":"− ")+MoneyUtils.dinhDang(g.getSoTien()));
            row.setOnClickListener(v->startActivity(new Intent(requireContext(),ThemSuaGiaoDichActivity.class)
                    .putExtra(ThemSuaGiaoDichActivity.EXTRA_GIAO_DICH_ID,g.getId())));
            list.addView(row);
        }
    }

    private void anhXa(View view) {

        spThangTongQuan =
                view.findViewById(R.id.spThangTongQuan);

        spNamTongQuan =
                view.findViewById(R.id.spNamTongQuan);

        tvSoDuTongQuan =
                view.findViewById(R.id.tvSoDuTongQuan);

        tvTongThu =
                view.findViewById(R.id.tvTongThu);

        tvTongChi =
                view.findViewById(R.id.tvTongChi);

        tvHanMucTongQuan =
                view.findViewById(R.id.tvHanMucTongQuan);

        tvConLaiTongQuan =
                view.findViewById(R.id.tvConLaiTongQuan);

        tvTyLeTongQuan =
                view.findViewById(R.id.tvTyLeTongQuan);

        tvCanhBaoTongQuan =
                view.findViewById(R.id.tvCanhBaoTongQuan);

        progressNganSachTongQuan =
                view.findViewById(
                        R.id.progressNganSachTongQuan
                );

        llThongKeDanhMuc =
                view.findViewById(R.id.llThongKeDanhMuc);

        tvThongKeTrong =
                view.findViewById(R.id.tvThongKeTrong);

        tvLoiTongQuan =
                view.findViewById(R.id.tvLoiTongQuan);
    }

    private void khoiTaoDatabase() {

        giaoDichDB = new GiaoDichDB(requireContext());

        nganSachDB = new NganSachDB(requireContext());
    }

    private void khoiTaoSpinnerThang() {

        List<Integer> danhSachThang = new ArrayList<>();

        for (int thang = 1; thang <= 12; thang++) {

            danhSachThang.add(thang);
        }

        ArrayAdapter<Integer> adapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        danhSachThang
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spThangTongQuan.setAdapter(adapter);

        spThangTongQuan.setSelection(
                (com.example.quanlychitieu.ui.LocalAccount.isDemo() ? 12 : DateUtils.thangHienTai()) - 1
        );
    }

    private void khoiTaoSpinnerNam() {

        List<Integer> danhSachNam = new ArrayList<>();

        int namHienTai = com.example.quanlychitieu.ui.LocalAccount.isDemo() ? 2026 : DateUtils.namHienTai();

        int namBatDau = namHienTai - 5;

        int namKetThuc = namHienTai + 5;

        for (int nam = namBatDau;
             nam <= namKetThuc;
             nam++) {

            danhSachNam.add(nam);
        }

        ArrayAdapter<Integer> adapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        danhSachNam
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spNamTongQuan.setAdapter(adapter);

        spNamTongQuan.setSelection(
                namHienTai - namBatDau
        );
    }

    private int layThangDaChon() {

        Object selectedItem =
                spThangTongQuan.getSelectedItem();

        if (selectedItem instanceof Integer) {

            return (Integer) selectedItem;
        }

        return DateUtils.thangHienTai();
    }

    private int layNamDaChon() {

        Object selectedItem =
                spNamTongQuan.getSelectedItem();

        if (selectedItem instanceof Integer) {

            return (Integer) selectedItem;
        }

        return DateUtils.namHienTai();
    }

    @Override
    public void onViewStateRestored(
            @Nullable Bundle savedInstanceState
    ) {

        super.onViewStateRestored(savedInstanceState);

        khoiTaoSuKien();
    }

    private void khoiTaoSuKien() {

        AdapterView.OnItemSelectedListener listener =
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {

                        taiDuLieuTongQuan();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent
                    ) {
                    }
                };

        spThangTongQuan.setOnItemSelectedListener(
                listener
        );

        spNamTongQuan.setOnItemSelectedListener(
                listener
        );
    }

    @Override
    public void onResume() {

        super.onResume();

        taiDuLieuTongQuan();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {

        super.onHiddenChanged(hidden);

        if (!hidden && isResumed()) {

            taiDuLieuTongQuan();
        }
    }

    private void taiDuLieuTongQuan() {

        if (giaoDichDB == null
                || nganSachDB == null) {

            return;
        }

        int thang = layThangDaChon();

        int nam = layNamDaChon();

        long tongThu;

        long tongChi;

        NganSach nganSach;

        List<ThongKeDanhMuc> danhSachThongKe;

        try {

            recent(giaoDichDB.getByThang(thang,nam));
            tongThu = giaoDichDB.tongTheoLoai(
                    1,
                    thang,
                    nam
            );

            tongChi = giaoDichDB.tongTheoLoai(
                    0,
                    thang,
                    nam
            );

            nganSach = nganSachDB.getByThang(
                    thang,
                    nam,
                    null
            );

            danhSachThongKe =
                    giaoDichDB.thongKeChiTheoDanhMuc(
                            thang,
                            nam
                    );

        } catch (SQLiteException e) {

            hienThiLoiTaiDuLieu();

            return;
        }

        tvLoiTongQuan.setVisibility(View.GONE);

        hienThiTongThuChi(tongThu, tongChi);

        hienThiNganSach(nganSach, tongChi);

        hienThiThongKeDanhMuc(
                danhSachThongKe,
                tongChi
        );
    }

    private void hienThiTongThuChi(
            long tongThu,
            long tongChi
    ) {

        long soDu = tongThu - tongChi;

        tvTongThu.setText(
                getString(
                        R.string.tq_tong_thu,
                        MoneyUtils.dinhDang(tongThu)
                )
        );

        tvTongChi.setText(
                getString(
                        R.string.tq_tong_chi,
                        MoneyUtils.dinhDang(tongChi)
                )
        );

        tvSoDuTongQuan.setText(
                getString(
                        R.string.tq_so_du,
                        MoneyUtils.dinhDang(soDu)
                )
        );

        tvSoDuTongQuan.setTextColor(requireContext().getColor(soDu < 0 ? R.color.chi : R.color.ink));
    }

    private void hienThiNganSach(
            NganSach nganSach,
            long tongChi
    ) {

        if (nganSach == null
                || nganSach.getHanMuc() <= 0) {

            hienThiChuaDatNganSach();

            return;
        }

        long hanMuc = nganSach.getHanMuc();

        long conLai = Math.max(
                0L,
                hanMuc - tongChi
        );

        double tyLe = tongChi * 100.0 / hanMuc;

        tvHanMucTongQuan.setText(
                getString(
                        R.string.tq_han_muc,
                        MoneyUtils.dinhDang(hanMuc)
                )
        );

        tvConLaiTongQuan.setText(
                getString(
                        R.string.tq_con_lai,
                        MoneyUtils.dinhDang(conLai)
                )
        );

        tvTyLeTongQuan.setVisibility(View.VISIBLE);

        tvTyLeTongQuan.setText(
                getString(
                        R.string.tq_ty_le,
                        tyLe
                )
        );

        progressNganSachTongQuan.setVisibility(
                View.VISIBLE
        );

        progressNganSachTongQuan.setProgress(
                (int) Math.min(100, tyLe)
        );

        capNhatCanhBaoNganSach(
                hanMuc,
                tongChi
        );
    }

    private void hienThiChuaDatNganSach() {

        String giaTriTrong =
                getString(R.string.tq_khong_co_gia_tri);

        tvHanMucTongQuan.setText(
                getString(
                        R.string.tq_han_muc,
                        giaTriTrong
                )
        );

        tvConLaiTongQuan.setText(
                getString(
                        R.string.tq_con_lai,
                        giaTriTrong
                )
        );

        tvTyLeTongQuan.setVisibility(View.GONE);

        progressNganSachTongQuan.setProgress(0);

        progressNganSachTongQuan.setVisibility(
                View.GONE
        );

        tvCanhBaoTongQuan.setText(
                R.string.tq_chua_dat_ngan_sach
        );

        tvCanhBaoTongQuan.setTextColor(
                ContextCompat.getColor(
                        requireContext(),
                        R.color.chu_phu
                )
        );
    }

    private void capNhatCanhBaoNganSach(
            long hanMuc,
            long tongChi
    ) {

        int mau;

        long nguongCanhBao =
                hanMuc - hanMuc / 5;

        if (tongChi > hanMuc) {

            mau = ContextCompat.getColor(
                    requireContext(),
                    R.color.chi
            );

            long soTienVuot = tongChi - hanMuc;

            tvCanhBaoTongQuan.setText(
                    getString(
                            R.string.tq_ngan_sach_vuot,
                            MoneyUtils.dinhDang(soTienVuot)
                    )
            );

        } else if (tongChi >= nguongCanhBao) {

            mau = requireContext().getColor(R.color.canh_bao);

            tvCanhBaoTongQuan.setText(
                    R.string.tq_ngan_sach_canh_bao
            );

        } else {

            mau = ContextCompat.getColor(
                    requireContext(),
                    R.color.thu
            );

            tvCanhBaoTongQuan.setText(
                    R.string.tq_ngan_sach_an_toan
            );
        }

        progressNganSachTongQuan.setProgressTintList(
                ColorStateList.valueOf(mau)
        );

        tvCanhBaoTongQuan.setTextColor(mau);
    }
    private void hienThiThongKeDanhMuc(
            List<ThongKeDanhMuc> danhSach,
            long tongChi
    ) {

        llThongKeDanhMuc.removeAllViews();

        if (danhSach.isEmpty() || tongChi <= 0) {

            tvThongKeTrong.setVisibility(View.VISIBLE);

            return;
        }

        tvThongKeTrong.setVisibility(View.GONE);

        float[] shares=new float[danhSach.size()];
        for(int i=0;i<shares.length;i++) shares[i]=(float)danhSach.get(i).getTongTien()/tongChi;
        llThongKeDanhMuc.addView(new ExpenseArc(requireContext(),shares),-1,dpSangPx(128));
        int categoryIndex=0;
        for (ThongKeDanhMuc thongKe : danhSach) {

            String tenDanhMuc =
                    thongKe.getTenDanhMuc();

            long tongTien =
                    thongKe.getTongTien();

            double tyLe =
                    tongTien * 100.0 / tongChi;

            TextView tvThongKe =
                    new TextView(requireContext());

            tvThongKe.setLayoutParams(
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    )
            );

            tvThongKe.setTextSize(16);

            tvThongKe.setPadding(
                    0,
                    dpSangPx(8),
                    0,
                    dpSangPx(8)
            );

            tvThongKe.setText(
                    getString(
                            R.string.tq_danh_muc_dong,
                            tenDanhMuc,
                            MoneyUtils.dinhDang(tongTien),
                            tyLe
                    )
            );

            llThongKeDanhMuc.addView(tvThongKe);
            android.widget.ProgressBar part = new android.widget.ProgressBar(requireContext(), null,
                    android.R.attr.progressBarStyleHorizontal);
            part.setMax(1000);
            part.setProgress((int)Math.round(tyLe * 10));
            part.setProgressTintList(android.content.res.ColorStateList.valueOf(ExpenseArc.shade(categoryIndex++)));
            llThongKeDanhMuc.addView(part, -1, dpSangPx(12));
        }
    }

    private int dpSangPx(int dp) {

        return Math.round(
                dp * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }

    private void hienThiLoiTaiDuLieu() {

        tvLoiTongQuan.setVisibility(View.VISIBLE);

        String giaTriTrong =
                getString(R.string.tq_khong_co_gia_tri);

        tvSoDuTongQuan.setText(
                getString(
                        R.string.tq_so_du,
                        giaTriTrong
                )
        );

        tvSoDuTongQuan.setTextColor(
                ContextCompat.getColor(
                        requireContext(),
                        R.color.ink
                )
        );

        tvTongThu.setText(
                getString(
                        R.string.tq_tong_thu,
                        giaTriTrong
                )
        );

        tvTongChi.setText(
                getString(
                        R.string.tq_tong_chi,
                        giaTriTrong
                )
        );

        tvHanMucTongQuan.setText(
                getString(
                        R.string.tq_han_muc,
                        giaTriTrong
                )
        );

        tvConLaiTongQuan.setText(
                getString(
                        R.string.tq_con_lai,
                        giaTriTrong
                )
        );

        tvTyLeTongQuan.setVisibility(View.GONE);

        tvCanhBaoTongQuan.setText("");

        progressNganSachTongQuan.setProgress(0);

        progressNganSachTongQuan.setVisibility(
                View.GONE
        );

        llThongKeDanhMuc.removeAllViews();

        tvThongKeTrong.setVisibility(View.GONE);
    }

    @Override
    public void onDestroyView() {

        if (spThangTongQuan != null) {

            spThangTongQuan.setOnItemSelectedListener(null);
        }

        if (spNamTongQuan != null) {

            spNamTongQuan.setOnItemSelectedListener(null);
        }

        spThangTongQuan = null;
        spNamTongQuan = null;

        tvSoDuTongQuan = null;
        tvTongThu = null;
        tvTongChi = null;

        tvHanMucTongQuan = null;
        tvConLaiTongQuan = null;
        tvTyLeTongQuan = null;
        tvCanhBaoTongQuan = null;

        tvThongKeTrong = null;
        tvLoiTongQuan = null;

        progressNganSachTongQuan = null;

        llThongKeDanhMuc = null;

        giaoDichDB = null;
        nganSachDB = null;

        super.onDestroyView();
    }
}