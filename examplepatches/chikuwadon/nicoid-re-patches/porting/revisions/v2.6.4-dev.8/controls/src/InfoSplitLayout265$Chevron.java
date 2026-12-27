package e.e.a;
import android.animation.ValueAnimator;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.widget.ImageButton;
import android.widget.PopupWindow;

/** Morph just the two polyline arms; the split surface, external corners and glass stay fixed. */
final class InfoSplitLayout265$Chevron extends Drawable implements ValueAnimator.AnimatorUpdateListener {
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int size;
    private float open, from, target;
    private ValueAnimator driver;
    InfoSplitLayout265$Chevron(int size,int color) {
        this.size=size; ink.setColor(color);
        ink.setStrokeCap(Paint.Cap.ROUND); ink.setStyle(Paint.Style.STROKE);
    }
    static void state(View anchor, PopupWindow window) {
        if (!(anchor instanceof ImageButton) || !(((ImageButton)anchor).getDrawable() instanceof InfoSplitLayout265$Chevron)) {
            SplitState44.update(anchor,window); // unknown/host-owned drawable retains the verified native fallback
            return;
        }
        // The prior helper owns stateDescription (API 30+) / activated semantics. Undo its
        // view transform in the same dispatch, before the frame: never transform the glass surface.
        float containerRotation=anchor.getRotation();
        SplitState44.update(anchor,window);
        boolean expanded=anchor.isActivated();
        anchor.setRotation(containerRotation);
        ((InfoSplitLayout265$Chevron)((ImageButton)anchor).getDrawable()).move(expanded?1f:0f,
               ExpressiveMotion264.startEnabled(anchor));
    }
    void move(float to,boolean motion) {
        if(to==target && (motion || open==to)) return;
        if(driver!=null) driver.cancel();
        target=to;
        if(!motion || open==to) {open=to;invalidateSelf();return;}
        from=open;
        if(driver==null){
            driver=ValueAnimator.ofFloat(0f,1f);
            driver.setDuration(150);
            driver.setInterpolator(ExpressiveMotion264.fastEffects());
            driver.addUpdateListener(this);
        }
        driver.start();
    }
    public void onAnimationUpdate(ValueAnimator a) {
        Drawable.Callback owner=getCallback();
        if(!(owner instanceof View) || !ExpressiveMotion264.enabled((View)owner)){jumpToCurrentState();return;}
        open=from+(target-from)*a.getAnimatedFraction();
        invalidateSelf();
    }
    public void jumpToCurrentState() {
        if(driver!=null && driver.isStarted()) driver.cancel();
        open=target;
        invalidateSelf();
    }
    public void draw(Canvas c) {
        Rect b=getBounds(); float u=Math.min(b.width(),b.height());
        float x=b.exactCenterX(),y=b.exactCenterY(),s=1f-2f*open,dx=u*.23f,side=y-u*.12f*s,mid=y+u*.11f*s;
        ink.setStrokeWidth(u*.09f);
        c.drawLine(x-dx,side,x,mid,ink); c.drawLine(x,mid,x+dx,side,ink);
    }
    public int getIntrinsicWidth(){return size;}
    public int getIntrinsicHeight(){return size;}
    public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
    public void setAlpha(int a){ink.setAlpha(a);invalidateSelf();}
    public void setColorFilter(ColorFilter c){ink.setColorFilter(c);invalidateSelf();}
}
