package dev.vtsal.blinkitlit.extension;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** Resolution-independent, optically centered local settings icons. */
final class SettingsGlyph extends Drawable {
    static final int BACK=0, REPOSITORY=1, PLANE=2, EXTERNAL=3;
    private final int kind;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    SettingsGlyph(int kind,int color){
        this.kind=kind;paint.setColor(color);paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.9f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
    }
    private void line(Canvas c,float... points){
        Path path=new Path();path.moveTo(points[0],points[1]);
        for(int i=2;i<points.length;i+=2)path.lineTo(points[i],points[i+1]);
        c.drawPath(path,paint);
    }
    @Override public void draw(Canvas c){
        Rect bounds=getBounds();float size=Math.min(bounds.width(),bounds.height());
        if(size<=0)return;
        int save=c.save();
        c.translate(bounds.exactCenterX()-size/2f,bounds.exactCenterY()-size/2f);
        c.scale(size/24f,size/24f);
        switch(kind){
            case BACK:
                line(c,20,12,4,12);line(c,11,5,4,12,11,19);break;
            case REPOSITORY:
                line(c,8,6,2,12,8,18);line(c,16,6,22,12,16,18);line(c,14,4,10,20);break;
            case PLANE:
                line(c,3,10,21,3,15,21,10,14,3,10);line(c,10,14,21,3);break;
            case EXTERNAL:
                line(c,13,4,20,4,20,11);line(c,20,4,10,14);
                line(c,10,5,5,5,5,19,19,19,19,14);break;
            default: break;
        }
        c.restoreToCount(save);
    }
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
