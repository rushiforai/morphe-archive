package e.e.a;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import java.lang.ref.WeakReference;

/** Shape/state layer for the existing tag View; never owns a tap, layout, or navigation. */
final class TagPress265 extends Drawable {
    private static final int TAG=33;
    private final WeakReference<View> owner;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int idle,down;
    private final float rest,small;
    private int alpha=255;
    private boolean pressed,focused,tracked;
    static Drawable create(View view,int fill,int radiusDp){return new TagPress265(view,fill,radiusDp);}
    private TagPress265(View view,int fill,int radiusDp){
        owner=new WeakReference<>(view);idle=fill;
        float density=view.getResources().getDisplayMetrics().density;
        rest=Math.max(0,radiusDp*density);
        // A pressed capsule now changes to a clearly distinct small corner,
        // while a rectangular legacy tag has a temporary rounded state.
        // Both are the same single fill in the original bounds (no alpha stack).
        small=radiusDp>0?Math.min(rest,6f*density):8f*density;
        int tone=PressFeedback.neutral(view.getContext());
        // Keep the existing theme tag fill in its idle state. Use neutral feedback
        // on the same shape; chips had a 15% pressed/focus color, rows a 20% ripple.
        down=blend(fill,0xff000000|tone,radiusDp>0?.15f:.20f);
        IconMotion265.stop(view); // recycled view cannot inherit an old tag pulse
    }
    private static int blend(int a,int b,float f){
        return (Math.round(((a>>>24)&255)*(1-f)+((b>>>24)&255)*f)<<24)
            |(Math.round(((a>>>16)&255)*(1-f)+((b>>>16)&255)*f)<<16)
            |(Math.round(((a>>>8)&255)*(1-f)+((b>>>8)&255)*f)<<8)
            |Math.round((a&255)*(1-f)+(b&255)*f);
    }
    @Override public boolean isStateful(){return true;}
    @Override protected boolean onStateChange(int[] states){
        boolean enabled=false,p=false,f=false;
        for(int s:states){
            if(s==android.R.attr.state_enabled)enabled=true;
            if(s==android.R.attr.state_pressed)p=true;
            if(s==android.R.attr.state_focused)f=true;
        }
        p&=enabled;f&=enabled;
        View v=owner.get();
        if(p!=pressed&&v!=null){
            if(!tracked){IconMotion265.baseline(v,TAG,pressed?1:0);tracked=true;}
            if(enabled)IconMotion265.state(v,TAG,p?1:0);
            else IconMotion265.baseline(v,TAG,0);
        }
        boolean changed=p!=pressed||f!=focused;pressed=p;focused=f;
        if(changed)invalidateSelf();return changed;
    }
    @Override public void draw(Canvas c){
        Rect b=getBounds();if(b.isEmpty()||alpha==0)return;
        View v=owner.get();float f=v==null?pressed?1f:0f:IconMotion265.fraction(v,TAG,pressed?1:0);
        f=Math.max(0f,Math.min(1f,f));
        int color=blend(idle,down,focused?1f:f);
        paint.setColor(color);paint.setAlpha(((color>>>24)*alpha+127)/255);
        float half=Math.min(b.width(),b.height())*.5f;
        float radius=Math.min(rest,half)+(Math.min(small,half)-Math.min(rest,half))*f;
        c.drawRoundRect(b.left,b.top,b.right,b.bottom,radius,radius,paint);
    }
    private void settle(){View v=owner.get();if(v!=null&&tracked)IconMotion265.baseline(v,TAG,pressed?1:0);tracked=false;}
    @Override public boolean setVisible(boolean visible,boolean restart){if(!visible){pressed=false;focused=false;tracked=false;View v=owner.get();if(v!=null)IconMotion265.stop(v);}return super.setVisible(visible,restart);}
    @Override public void jumpToCurrentState(){settle();invalidateSelf();}
    @Override public void setAlpha(int value){alpha=Math.max(0,Math.min(255,value));invalidateSelf();}
    @Override public int getAlpha(){return alpha;}
    @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
