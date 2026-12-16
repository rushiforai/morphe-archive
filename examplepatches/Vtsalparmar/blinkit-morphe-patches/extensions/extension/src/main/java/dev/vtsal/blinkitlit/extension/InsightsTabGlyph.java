package dev.vtsal.blinkitlit.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Rounded, softly filled chart glyph. Uses the measured stock icon box. */
final class InsightsTabGlyph extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private int color;
    private boolean active;
    InsightsTabGlyph(Context c,int color,boolean active){super(c);this.color=color;this.active=active;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    void setStyle(int color,boolean active){if(this.color==color&&this.active==active)return;this.color=color;this.active=active;invalidate();}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        float scale=Math.min(getWidth(),getHeight())/32f;
        c.save();c.translate((getWidth()-32*scale)/2,(getHeight()-32*scale)/2);c.scale(scale,scale);
        // Neutral softly filled rounded columns. Selected state adds only
        // a restrained gold accent to the tallest column.
        p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeCap(Paint.Cap.ROUND);
        float[] tops={15f,6f,11f};
        for(int i=0;i<3;i++){
            float x=3.5f+9*i;RectF r=new RectF(x,tops[i],x+7,26);
            int columnColor=active&&i==1?0xffffca19:color;
            p.setStyle(Paint.Style.FILL);p.setColor(columnColor);p.setAlpha(active&&i==1?85:48);c.drawRoundRect(r,2,2,p);
            p.setStyle(Paint.Style.STROKE);p.setColor(columnColor);p.setAlpha(255);p.setStrokeWidth(1.65f);c.drawRoundRect(r,2,2,p);
        }
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setColor(color);c.drawLine(3,29,29,29,p);
        c.restore();
    }
}
