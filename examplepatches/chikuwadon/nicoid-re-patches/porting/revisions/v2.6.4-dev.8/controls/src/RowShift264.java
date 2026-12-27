package e.e.a;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.Transformation;
import android.view.animation.TranslateAnimation;

/** Visual preview only. The framework still owns the drag target, coordinates, hit box and drop. */
final class RowShift264 extends TranslateAnimation {
    private final float from, delta;
    private float shown;
    private final boolean horizontal;
    private RowShift264(float f,float t,boolean x, int duration) {
        super(x?f:0,x?t:0,x?0:f,x?0:t);
        from=shown=f; delta=t-f; horizontal=x;
        setDuration(duration);
        setInterpolator(ExpressiveMotion264.fastSpatial());
        setFillAfter(true); // cleared by ReorderMotion98 on drop/cancel/recycled child
    }
    protected void applyTransformation(float t, Transformation out) {
        super.applyTransformation(t,out);
        shown=from+delta*t;
    }
    static void shift(View row,float fallback,float target,boolean horizontal,int duration) {
        Animation previous=row.getAnimation();
        if(previous instanceof RowShift264) {
            RowShift264 r=(RowShift264)previous;
            if (r.horizontal==horizontal) fallback=r.shown;
        }
        row.clearAnimation();
        // The final transform still communicates the insertion slot with motion disabled.
        row.startAnimation(new RowShift264(duration==0?target:fallback,target,horizontal,duration));
    }
}
