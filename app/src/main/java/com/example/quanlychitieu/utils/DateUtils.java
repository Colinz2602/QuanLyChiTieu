package com.example.quanlychitieu.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {
    private static final String FORMAT_DB = "yyyy-MM-dd";
    private static final String FORMAT_HIEN_THI = "dd/MM/yyyy";

    // Ngày hôm nay, dạng lưu CSDL
    public static String homNay() {
        return new SimpleDateFormat(FORMAT_DB, Locale.getDefault()).format(new Date());
    }

    // Từ ngày/tháng/năm của DatePicker -> chuỗi lưu CSDL (tháng ở đây là 1-12)
    public static String taoChuoiDb(int ngay, int thang, int nam) {
        return String.format(Locale.US, "%04d-%02d-%02d", nam, thang, ngay);
    }

    // "2026-12-16" -> "16/12/2026"
    public static String dbSangHienThi(String ngayDb) {
        try {
            Date d = new SimpleDateFormat(FORMAT_DB, Locale.US).parse(ngayDb);
            return new SimpleDateFormat(FORMAT_HIEN_THI, Locale.US).format(d);
        } catch (ParseException | NullPointerException e) {
            return ngayDb;
        }
    }

    public static int thangHienTai() {
        return Calendar.getInstance().get(Calendar.MONTH) + 1;   // Calendar tính tháng từ 0
    }

    public static int namHienTai() {
        return Calendar.getInstance().get(Calendar.YEAR);
    }
}