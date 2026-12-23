package com.example.quanlychitieu.ui;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class KyHanTest {
    @Test public void cuoiThang(){
        assertEquals("2024-02-29",KyHan.next("2024-01-31",2,31));
        assertEquals("2024-03-31",KyHan.next("2024-02-29",2,31));
        assertEquals("2026-02-28",KyHan.next("2026-01-31",2,31));
        assertEquals("2027-01-31",KyHan.next("2026-12-31",2,31));
        assertEquals("2027-01-01",KyHan.next("2026-12-31",0,31));
        assertEquals("2027-01-07",KyHan.next("2026-12-31",1,31));
    }
}
