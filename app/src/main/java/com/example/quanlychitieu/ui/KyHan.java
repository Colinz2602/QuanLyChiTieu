package com.example.quanlychitieu.ui;

import java.util.*;
import java.text.*;

public final class KyHan {
    public static Calendar parse(String day) {
        SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
        f.setLenient(false);
        Calendar c=Calendar.getInstance(Locale.US);
        try {
            c.setTime(f.parse(day));
            if(!day.equals(f.format(c.getTime()))) throw new IllegalArgumentException();
            return c;
        } catch(ParseException e){throw new IllegalArgumentException(e);}
    }
    public static String next(String day,int cycle,int anchor) {
        Calendar c=parse(day);
        if(cycle==2) {
            c.set(Calendar.DAY_OF_MONTH,1);
            c.add(Calendar.MONTH,1);
            c.set(Calendar.DAY_OF_MONTH,Math.min(anchor,c.getActualMaximum(Calendar.DAY_OF_MONTH)));
        } else c.add(Calendar.DAY_OF_MONTH,cycle==0?1:7);
        return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(c.getTime());
    }
}
