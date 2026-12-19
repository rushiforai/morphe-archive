package widgetify.extension;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** Palette glyph, drawn in the same 24-unit stroke style as Modern UI. */
final class AppearanceMenuIcon extends Drawable {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    AppearanceMenuIcon(int color){paint.setColor(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.75f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
    @Override public void draw(Canvas c){
        Rect b=getBounds();if(b.isEmpty())return;float s=Math.min(b.width(),b.height())/24f;
        int save=c.save();c.translate(b.exactCenterX()-12*s,b.exactCenterY()-12*s);c.scale(s,s);
        Path p=new Path();p.moveTo(12,3);p.cubicTo(6.9f,3,3,7,3,12);p.cubicTo(3,17,7,21,12,21);p.cubicTo(14.1f,21,15.2f,19.5f,14.5f,18);p.cubicTo(13.6f,16,14.8f,14.6f,17,14.6f);p.lineTo(18.5f,14.6f);p.cubicTo(20.4f,14.6f,21,13,21,11.2f);p.cubicTo(21,6.6f,17,3,12,3);p.close();c.drawPath(p,paint);
        for(float[] dot:new float[][]{{7.4f,10},{10,6.8f},{14,6.8f},{17.5f,9.8f}})c.drawCircle(dot[0],dot[1],.75f,paint);
        c.restoreToCount(save);
    }
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
