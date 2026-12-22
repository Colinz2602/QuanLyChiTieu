package com.example.quanlychitieu.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {

    private DateUtils() {
    }

    public static final String DINH_DANG_LUU = "yyyy-MM-dd";

    public static final String DINH_DANG_HIEN_THI = "dd/MM/yyyy";

    // Lấy ngày hiện tại theo định dạng SQLite
    public static String ngayHienTai() {

        SimpleDateFormat formatter = new SimpleDateFormat(
                DINH_DANG_LUU,
                Locale.US
        );

        return formatter.format(new Date());
    }

    // Lấy tháng hiện tại (1 - 12)
    public static int thangHienTai() {

        return Calendar.getInstance().get(Calendar.MONTH) + 1;
    }

    // Lấy năm hiện tại
    public static int namHienTai() {

        return Calendar.getInstance().get(Calendar.YEAR);
    }

    // Chuyển ngày SQLite sang định dạng hiển thị
    public static String dinhDangHienThi(String ngay) {

        if (ngay == null || ngay.trim().isEmpty()) {
            return "";
        }

        if (!ngay.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return ngay;
        }

        SimpleDateFormat inputFormat = new SimpleDateFormat(
                DINH_DANG_LUU,
                Locale.US
        );

        inputFormat.setLenient(false);

        SimpleDateFormat outputFormat = new SimpleDateFormat(
                DINH_DANG_HIEN_THI,
                Locale.US
        );

        try {

            Date date = inputFormat.parse(ngay);

            if (date != null) {
                return outputFormat.format(date);
            }

        } catch (ParseException e) {
            return ngay;
        }

        return ngay;
    }
}