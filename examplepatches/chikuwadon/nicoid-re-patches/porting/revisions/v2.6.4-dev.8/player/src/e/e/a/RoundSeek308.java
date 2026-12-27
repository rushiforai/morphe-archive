package e.e.a;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Stable bounds, native seek input; only the diameter of the circle responds to pressed/focused. */
final class RoundSeek308 extends Drawable {
    private final int normal, large, accent;
    private boolean emphasized, enabled=true;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private int alpha=255;
    private PlayerMotion308 motion;
    RoundSeek308(int normal,int large,int accent){
        this.normal=normal;this.large=large;this.accent=accent;
    }
    @Override public boolean isStateful(){return true;}
    @Override protected boolean onStateChange(int[] states){
        boolean active=false, emph=false;
        for(int state:states){
            if(state==android.R.attr.state_enabled)active=true;
            if(state==android.R.attr.state_focused||state==android.R.attr.state_pressed)emph=true;
        }
        emph=active&&emph;
        if(active==enabled&&emph==emphasized)return false;
        float prev=emphasized?1:0;
        enabled=active;emphasized=emph;
        boolean animate=active && getCallback() instanceof View &&
                         ExpressiveMotion264.startEnabled((View)getCallback()) && isVisible();
        if(animate&&motion==null)motion=new PlayerMotion308(this,prev);
        if(motion!=null)motion.to(emph?1:0,animate);
        invalidateSelf();return true;
    }
    @Override public void jumpToCurrentState(){if(motion!=null)motion.settle(emphasized?1:0);}
    @Override public boolean setVisible(boolean b,boolean restart){
        if(!b)jumpToCurrentState();
        return super.setVisible(b,restart);
    }
    @Override public void draw(Canvas canvas){
        if(!enabled||alpha==0)return;
        final Rect r=getBounds();
        final float t=motion==null?(emphasized?1:0):motion.value;
        final float diameter=PlayerMotion308.mix(normal,large,t);
        paint.setColor(accent);paint.setAlpha(((accent>>>24)*alpha+127)/255);
        canvas.drawCircle(r.exactCenterX(),r.exactCenterY(),Math.min(Math.min(r.width(),r.height()),diameter)*.5f,paint);
    }
    @Override public int getIntrinsicWidth(){return large;}
    @Override public int getIntrinsicHeight(){return large;}
    @Override public void setAlpha(int a){if(alpha!=a){alpha=a;invalidateSelf();}}
    @Override public int getAlpha(){return alpha;}
    @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
