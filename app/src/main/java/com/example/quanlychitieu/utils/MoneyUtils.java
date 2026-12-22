package com.example.quanlychitieu.utils;

import java.text.NumberFormat;
import java.util.Locale;

public final class MoneyUtils {

    private MoneyUtils() {
    }

    // Định dạng tiền Việt Nam
    public static String dinhDang(long soTien) {

        NumberFormat formatter = NumberFormat.getIntegerInstance(
                new Locale("vi", "VN")
        );

        formatter.setGroupingUsed(true);

        return formatter.format(soTien) + " ₫";
    }
}