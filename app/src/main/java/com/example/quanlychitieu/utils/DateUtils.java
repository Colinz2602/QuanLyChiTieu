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

    public static String ngayHienTai() {

        SimpleDateFormat formatter = new SimpleDateFormat(
                DINH_DANG_LUU,
                Locale.US
        );

        return formatter.format(new Date());
    }

    public static int thangHienTai() {

        return Calendar.getInstance().get(Calendar.MONTH) + 1;
    }

    public static int namHienTai() {

        return Calendar.getInstance().get(Calendar.YEAR);
    }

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