package com.example.quanlychitieu.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import com.example.quanlychitieu.R;

/** Cung bán nguyệt thể hiện tỷ trọng chi theo thứ tự danh mục bên dưới. */
public final class ExpenseArc extends View {
    private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();
    private final float[] weights;
    private static final int[] COLORS={0xff1b40ff,0xff54a6fc,0xff9acfff,0xff687cea,0xff1a8dac,0xff94adde};
    public static int shade(int i){return COLORS[i%COLORS.length];}
    public ExpenseArc(Context context,float[] weights){
        super(context);
        this.weights=weights;
        pen.setStyle(Paint.Style.STROKE);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        float radius=Math.min(getWidth()*.42f,getHeight()*.78f);
        float x=getWidth()/2f,y=getHeight()*.91f;
        bounds.set(x-radius,y-radius,x+radius,y+radius);
        pen.setStrokeWidth(radius*.25f);
        pen.setColor(getContext().getColor(R.color.soft));
        canvas.drawArc(bounds,180,180,false,pen);
        float start=180;
        for(int i=0;i<weights.length;i++){
            float sweep=180*weights[i];
            pen.setColor(shade(i));
            canvas.drawArc(bounds,start,Math.max(0,sweep-Math.min(1.4f,sweep*.05f)),false,pen);
            start+=sweep;
        }
    }
}
