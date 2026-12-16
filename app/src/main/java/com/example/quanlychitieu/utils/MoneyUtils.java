package com.nhom.quanlychitieu.utils;

import java.text.NumberFormat;
import java.util.Locale;

public class MoneyUtils {
    // 1250000 -> "1.250.000 ₫"
    public static String dinhDang(long soTien) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        return nf.format(soTien) + " ₫";
    }

    // Chuỗi người dùng nhập -> số. Chấp nhận "50000", "50.000", "50,000". Sai thì trả -1.
    public static long phanTich(String chuoi) {
        if (chuoi == null) return -1;
        String sach = chuoi.replaceAll("[^0-9]", "");
        if (sach.isEmpty()) return -1;
        try {
            return Long.parseLong(sach);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}