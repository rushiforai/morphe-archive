package e.e.a;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import java.util.WeakHashMap;

/** Shared play/pause shadow; render only the actual glyph, never the video or comments. */
final class PlaybackIconShadow265 {
    private static final int BLACK_70=0xb3000000;
    private static final WeakHashMap<View,Boolean> softViews=new WeakHashMap<>();
    private static final View.OnAttachStateChangeListener SOFT_LIFECYCLE=new View.OnAttachStateChangeListener(){
        public void onViewAttachedToWindow(View v){enableSoft(v);}
        public void onViewDetachedFromWindow(View v){disableSoft(v);}
    };
    private PlaybackIconShadow265(){}
    static boolean playback(String name){return "play".equals(name)||"pause".equals(name);}

    // Android 8/8.1 hardware Canvas did not support path shadows. A small dedicated
    // playback-control View may use its platform-retained software layer. Do not
    // change the video/surface, player root, existing explicitly chosen layers, or
    // allocate a Bitmap. The ordinary drawing path remains below for other cases.
    private static void enableSoft(View v){
        if(v.getLayerType()==View.LAYER_TYPE_NONE){
            v.setLayerType(View.LAYER_TYPE_SOFTWARE,null);softViews.put(v,Boolean.TRUE);
        }
    }
    private static void disableSoft(View v){
        if(Boolean.TRUE.equals(softViews.get(v))&&v.getLayerType()==View.LAYER_TYPE_SOFTWARE)
            v.setLayerType(View.LAYER_TYPE_NONE,null);
        softViews.put(v,Boolean.FALSE);
    }
    static void bind(View owner,String name){
        if(owner==null||Build.VERSION.SDK_INT>=28)return;
        if(playback(name)){
            if(!softViews.containsKey(owner)){
                softViews.put(owner,Boolean.FALSE);owner.addOnAttachStateChangeListener(SOFT_LIFECYCLE);
            }
            if(owner.isAttachedToWindow())enableSoft(owner);
        }else if(softViews.containsKey(owner)){
            disableSoft(owner);softViews.remove(owner);owner.removeOnAttachStateChangeListener(SOFT_LIFECYCLE);
        }
    }
    static void shape(Path path,boolean paused){
        path.rewind();
        if(paused){
            path.addRoundRect(6,3,10,21,1,1,Path.Direction.CW);
            path.addRoundRect(14,3,18,21,1,1,Path.Direction.CW);
        }else{
            path.moveTo(6,3);path.lineTo(20,12);path.lineTo(6,21);path.close();
        }
    }
    static void endpoint(PlayerIcons.Icon icon,Canvas canvas,Path path){
        shape(path,"pause".equals(icon.name));motion(canvas,icon.paint,icon.alpha,path,icon,icon.ink);
    }
    static void motion(Canvas canvas,Paint paint,int alpha,Path path,Drawable target,int ink){
        // Only the white playback control gets the readability shadow. Accent-colored
        // play affordances outside the video keep their theme color and flat fill.
        PlayerIcons.Icon icon=target instanceof PlayerIcons.Icon?(PlayerIcons.Icon)target:null;
        boolean video=icon!=null&&icon.owner!=null;
        int color=video?Color.WHITE:ink;
        paint.clearShadowLayer();paint.setStyle(Paint.Style.FILL);paint.setColor(color);paint.setAlpha(alpha);
        if(alpha<=0)return;
        if(!video){canvas.drawPath(path,paint);return;}
        Rect bounds=target.getBounds();
        float glyphScale=icon.glyphScale(),pixels=Math.min(bounds.width(),bounds.height())*glyphScale/24f;
        View owner=icon.iconOwner();
        float density=owner==null?Math.max(1f,canvas.getDensity()/160f):owner.getResources().getDisplayMetrics().density;
        if(!(pixels>0)||!(density>0)){canvas.drawPath(path,paint);return;}
        // Radius/offset are in the 24-unit local Canvas, not physical pixels.
        // Clamp against the closest existing glyph margin for the rare very small
        // icon; normal/fullscreen bounds use 3dp radius and 0.5dp offset.
        float margin=3f+(24f/glyphScale-24f)/2f;
        float radius=Math.min(3f*density/pixels,margin*.61f);
        float offset=Math.min(.5f*density/pixels,margin*.12f);
        if(!canvas.isHardwareAccelerated()||Build.VERSION.SDK_INT>=28){
            int shade=(BLACK_70&0x00ffffff)|(((alpha*0xb3+127)/255)<<24);
            paint.setShadowLayer(radius,0,offset,shade);
            try{canvas.drawPath(path,paint);}finally{paint.clearShadowLayer();}
        }else{
            // If an explicitly hardware-layered legacy owner cannot use the
            // software layer, draw a softly feathered alpha-only shadow. No hard
            // outline, new Paths, bitmaps, luminance reads or per-frame allocations.
            feather(canvas,paint,path,radius,offset,alpha);
            paint.setStyle(Paint.Style.FILL);paint.setColor(Color.WHITE);paint.setAlpha(alpha);
            canvas.drawPath(path,paint);
        }
    }
    private static final int[] FEATHER={5,8,11,14,17,20,22};
    private static void feather(Canvas canvas,Paint paint,Path path,float radius,float offset,int alpha){
        int saved=canvas.save();
        float oldStroke=paint.getStrokeWidth();Paint.Join oldJoin=paint.getStrokeJoin();
        try{
            canvas.translate(0,offset);paint.setColor(Color.BLACK);paint.setStyle(Paint.Style.FILL_AND_STROKE);
            paint.setStrokeJoin(Paint.Join.ROUND);
            for(int i=0;i<FEATHER.length;i++){
                paint.setStrokeWidth(2f*radius*(FEATHER.length-i)/FEATHER.length);
                paint.setAlpha((FEATHER[i]*alpha+127)/255);canvas.drawPath(path,paint);
            }
        }finally{paint.setStrokeWidth(oldStroke);paint.setStrokeJoin(oldJoin);canvas.restoreToCount(saved);}
    }
}
