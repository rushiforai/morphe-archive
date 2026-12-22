package dev.vtsal.blinkitlit.extension;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;

/** One continuous background behind the status area, header and content.
 * Subtle theme-aware gold tint fades into the existing dashboard body. */
final class InsightsHeader extends Drawable{
    private final Context context;
    private final int top;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    InsightsHeader(Context context,int top){this.context=context;this.top=top;}
    static int topColor(Context context,int windowColor){
        if(SettingsStyle.amoled(context))return AmoledPalette.BLACK;
        boolean dark=SettingsStyle.dark(context);
        if(Color.alpha(windowColor)==255){
            double luminance=.2126*Color.red(windowColor)+.7152*Color.green(windowColor)+.0722*Color.blue(windowColor);
            if(dark?luminance<90:luminance>170)return windowColor;
        }
        return dark?0xff17171c:0xfffff5d2;
    }
    @Override public void draw(Canvas canvas){
        Rect r=getBounds();boolean dark=SettingsStyle.dark(context);
        boolean amoled=SettingsStyle.amoled(context);
        int base=amoled?AmoledPalette.BLACK:dark?0xff151517:0xfff4f5f2;
        paint.setShader(null);paint.setColor(base);canvas.drawRect(r,paint);
        if(amoled)return;
        float bottom=Math.min(r.bottom,r.top+SettingsStyle.dp(context,155));
        if(bottom<=r.top)return;
        paint.setShader(new LinearGradient(0,r.top,0,bottom,new int[]{top,dark?0xff242017:0xfffff3c8,base},new float[]{0f,.32f,1f},Shader.TileMode.CLAMP));
        canvas.drawRect(r.left,r.top,r.right,bottom,paint);
        paint.setShader(new RadialGradient(r.left+r.width()*.85f,r.top+SettingsStyle.dp(context,32),Math.max(1f,r.width()*.65f),new int[]{dark?0x18f8cb46:0x36f8cb46,0x00f8cb46},null,Shader.TileMode.CLAMP));
        canvas.save();canvas.clipRect(r.left,r.top,r.right,bottom);canvas.drawRect(r.left,r.top,r.right,bottom,paint);canvas.restore();
        paint.setShader(null);
    }
    @Override public void setAlpha(int alpha){}
    @Override public void setColorFilter(ColorFilter filter){}
    @Override public int getOpacity(){return PixelFormat.OPAQUE;}
}
