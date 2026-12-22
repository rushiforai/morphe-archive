package com.waze.gw;

import android.graphics.*;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import java.io.InputStream;

/** AA has no Activity overlay. Rasterize only when the attribution or available space changes. */
final class SatelliteCarBadge {
    private final Rect area=new Rect();
    private String last;
    private int dpi;
    private Bitmap logo;
    int x,y,width,height;

    Bitmap update(boolean google,String credits,int w,int h) {
        Rect safe=AaSpeedo.satelliteArea(w,h);
        int density=AaSpeedo.satelliteDpi();
        String label=google?credits:"";
        if (last!=null && last.equals(label) && area.equals(safe) && dpi==density) return null;
        float scale=Math.max(.75f,Math.min(2.5f,density/160f));
        int gap=Math.max(3,Math.round(5*scale));
        int pad=Math.max(3,Math.round(4*scale));
        TextPaint paint=new TextPaint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        paint.setColor(Color.WHITE);
        paint.setTextSize(11*scale);
        int logoHeight=Math.round(17*scale);
        int logoWidth=0;
        if (!google) {
            if (logo==null) {
                try (InputStream stream=Gateway.ctx().getAssets().open("settings_ui/mapbox_logo.png")) {
                    logo=BitmapFactory.decodeStream(stream);
                } catch (java.io.IOException ignored) { }
            }
            if (logo!=null) logoWidth=logoHeight*logo.getWidth()/logo.getHeight();
        }
        String text=google?"Google Maps · "+credits:
                (logoWidth==0?"© Mapbox · ":"")+"© Maxar · © OpenStreetMap";
        int start=logoWidth==0?pad:logoWidth+2*pad;
        int available=Math.max(1,(int)(safe.width()*.65f)-start-pad);
        int line=Math.min(available,Math.max(1,(int)Math.ceil(Layout.getDesiredWidth(text,paint))));
        StaticLayout lines=StaticLayout.Builder.obtain(text,0,text.length(),paint,line)
                .setIncludePad(false).build();
        width=start+line+pad;
        height=Math.max(logoHeight,lines.getHeight())+pad;
        x=safe.left+gap;
        y=h-safe.bottom+gap;
        Bitmap target=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(target);
        canvas.drawColor(0xd916202c);
        if (logoWidth>0) {
            int top=(height-logoHeight)/2;
            canvas.drawBitmap(logo,null,new Rect(pad,top,pad+logoWidth,top+logoHeight),paint);
        }
        canvas.translate(start,(height-lines.getHeight())*.5f);
        lines.draw(canvas);
        last=label;
        area.set(safe);
        dpi=density;
        return target;
    }
}
