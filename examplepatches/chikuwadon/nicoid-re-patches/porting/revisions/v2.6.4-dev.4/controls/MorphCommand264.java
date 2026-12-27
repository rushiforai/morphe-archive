package e.e.a;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;

/** One flat bounded control. No View reference, event listener, bitmap, Path or frame allocation. */
final class MorphCommand264 extends Drawable implements ValueAnimator.AnimatorUpdateListener {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int base, ink, accent;
    private final float rest, pressed, stroke;
    private int alpha=255, tone;
    private float radius, startRadius, goalRadius, layer, startLayer, goalLayer;
    private boolean focus;
    private ValueAnimator animation;
    MorphCommand264(Context c, int color, int radiusDp) {
        base=color;
        int surface=base==0 ? PlaylistVisualD2.surface(c) : base;
        ink=PlaylistVisualD2.ink(surface); accent=PlaylistVisualD2.accent(c,surface); tone=ink;
        rest=PanelUi.dp(c,radiusDp); pressed=PanelUi.dp(c,Math.min(8,radiusDp));
        stroke=Math.max(1,PanelUi.dp(c,2)); radius=goalRadius=rest;
    }
    private View owner() {
        Drawable.Callback cb=getCallback();
        for(int i=0;i<8 && cb instanceof Drawable;i++) cb=((Drawable)cb).getCallback();
        return cb instanceof View ? (View)cb:null;
    }
    @Override public boolean isStateful(){return true;}
    @Override protected boolean onStateChange(int[] state) {
        boolean en=false, down=false, focused=false, hover=false, select=false;
        for(int s:state) {
            if(s==android.R.attr.state_enabled)en=true;
            else if(s==android.R.attr.state_pressed)down=true;
            else if(s==android.R.attr.state_focused)focused=true;
            else if(s==android.R.attr.state_hovered)hover=true;
            else if(s==android.R.attr.state_selected)select=true;
        }
        boolean newFocus=en && focused;
        int newTone=en && select && !down && !newFocus && !hover ? accent : ink;
        float nextR=en && (down || select) ? pressed:rest;
        float nextL=!en ? 0 : (down || newFocus ? .12f : hover ? .08f : select ? .14f : 0);
        if(newFocus==focus && (nextL==0 || tone==newTone) && nextR==goalRadius && nextL==goalLayer)return false;
        // A ring appears on the same frame as keyboard focus. Do not fade focus in.
        focus=newFocus;
        if(nextL>0)tone=newTone; // release fades the most recently displayed state color
        if(animation!=null && animation.isStarted())animation.cancel();
        startRadius=radius;startLayer=layer;goalRadius=nextR;goalLayer=nextL;
        if(!en || !isVisible() || !ExpressiveMotion264.enabled(owner()) ||
             (startRadius==nextR && startLayer==nextL)) {
            snap();
        } else {
            if(animation==null){
                animation=ValueAnimator.ofFloat(0f,1f);
                animation.setInterpolator(null); // raw linear clock; geometry and opacity have different roles
                animation.setDuration(ExpressiveMotion264.DEFAULT_MS);
                animation.addUpdateListener(this);
            }
            animation.start();
            invalidateSelf();
        }
        return true;
    }
    private void snap(){
        if(animation!=null && animation.isStarted())animation.cancel();
        radius=goalRadius;layer=goalLayer;invalidateSelf();
    }
    @Override public void jumpToCurrentState(){snap();}
    @Override public boolean setVisible(boolean value,boolean restart){
        boolean changed=super.setVisible(value,restart); if(!value)snap(); return changed;
    }
    @Override public void onAnimationUpdate(ValueAnimator a){
        if(!isVisible() || !ExpressiveMotion264.enabled(owner())){
            snap();return;
        }
        float time=a.getAnimatedFraction();
        float f=ExpressiveMotion264.spatial().getInterpolation(time);
        float e=ExpressiveMotion264.effects().getInterpolation(time);
        // Geometry may have a small spring overshoot; bounded radius never crosses the View.
        radius=Math.max(0,startRadius+(goalRadius-startRadius)*f);
        layer=Math.max(0,Math.min(1,startLayer+(goalLayer-startLayer)*Math.min(1,Math.max(0,e))));
        invalidateSelf();
    }
    @Override public void draw(Canvas c){
        Rect b=getBounds();
        if(alpha==0||b.isEmpty())return;
        float r=Math.min(radius,Math.min(b.width(),b.height())*.5f);
        paint.setStyle(Paint.Style.FILL);
        if((base>>>24)!=0){paint.setColor(base);paint.setAlpha((base>>>24)*alpha/255);c.drawRoundRect(b.left,b.top,b.right,b.bottom,r,r,paint);}
        if(layer>0){paint.setColor(tone);paint.setAlpha(Math.round(alpha*layer));c.drawRoundRect(b.left,b.top,b.right,b.bottom,r,r,paint);}
        if(focus){
            float w=Math.min(stroke,Math.min(b.width(),b.height())), h=w*.5f, ring=Math.max(0,r-h);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(w);paint.setColor(ink);paint.setAlpha(alpha);
            c.drawRoundRect(b.left+h,b.top+h,b.right-h,b.bottom-h,ring,ring,paint);
        }
    }
    @Override public void setAlpha(int a){alpha=Math.min(255,Math.max(0,a));invalidateSelf();}
    @Override public int getAlpha(){return alpha;}
    @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
