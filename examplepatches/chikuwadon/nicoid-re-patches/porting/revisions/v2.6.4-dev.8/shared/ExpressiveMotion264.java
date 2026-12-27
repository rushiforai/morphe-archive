package e.e.a;
import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.view.animation.Interpolator;

/** Small Views bridge. Stiffness and damping ratios use the public MDC 1.14 expressive tokens.
 * Closed form solution of x'' + 2*zeta*sqrt(k)*x' + k*(x-target) = 0 (unit mass).
 * No framework clock, view or listener is stored in the shared scheme. */
public final class ExpressiveMotion264 implements Interpolator {
    static final int FAST_MS=360, DEFAULT_MS=420;
    // Separate spatial geometry, navigation indicator (no crossing adjacent tab), effects.
    private static final ExpressiveMotion264 SPACE=new ExpressiveMotion264(0),
        EFFECT=new ExpressiveMotion264(1), IN_BOUNDS=new ExpressiveMotion264(2),
        FAST_SPACE=new ExpressiveMotion264(3), FAST_EFFECT=new ExpressiveMotion264(4),
        SLOW_SPACE=new ExpressiveMotion264(5), SLOW_EFFECT=new ExpressiveMotion264(6);
    private final int role;
    private ExpressiveMotion264(int r){role=r;}
    public static Interpolator spatial(){return SPACE;}
    public static Interpolator effects(){return EFFECT;}
    public static Interpolator indicator(){return IN_BOUNDS;}
    // Shared, immutable defaults. Each owner chooses its real finite animation duration.
    public static Interpolator fastSpatial(){return FAST_SPACE;}
    public static Interpolator fastEffects(){return FAST_EFFECT;}
    public static Interpolator slowSpatial(){return SLOW_SPACE;}
    public static Interpolator slowEffects(){return SLOW_EFFECT;}
    // A PowerManager query may involve IPC on legacy Android. Check it only at start,
    // not on every display frame. enabled(View) remains the cheap in-flight guard.
    public static boolean startEnabled(View v){
        if(!enabled(v))return false;
        try {
            PowerManager pm=(PowerManager)v.getContext().getSystemService(Context.POWER_SERVICE);
            return pm==null || !pm.isPowerSaveMode();
        } catch(RuntimeException unavailable){return false;}
    }
    /** Apply system duration scale exactly once for View's legacy Animation.
     * Never apply to ValueAnimator: the platform already scales it. */
    public static long duration(View v,long milliseconds){
        if(milliseconds<=0 || !startEnabled(v))return 0;
        try{
            float scale=Settings.Global.getFloat(v.getContext().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE,1f);
            if(!(scale>0 && scale<=10f))return 0;
            return Math.round(milliseconds*(double)scale);
        } catch(RuntimeException unavailable){return 0;}
    }
    public static boolean systemEnabled(){
        // Do not link through the API 26 method on legacy releases; immediate presentation is safe.
        if(Build.VERSION.SDK_INT<26)return false;
        return ValueAnimator.areAnimatorsEnabled();
    }
    public static boolean visible(View v){
        return v!=null && v.getWindowToken()!=null && v.getWindowVisibility()==View.VISIBLE && v.isShown();
    }
    public static boolean enabled(View v){
        if(!visible(v) || !systemEnabled())return false;
        try {
            AccessibilityManager am=(AccessibilityManager)v.getContext().getSystemService(Context.ACCESSIBILITY_SERVICE);
            return am==null || !am.isTouchExplorationEnabled();
        } catch(RuntimeException unavailable){return false;}
    }
    public float getInterpolation(float u){
        if(!(u>0))return 0;
        if(u>=1)return 1;
        if(role==3)return spatial(u*.360,800,.6);
        if(role==4)return (float)critical(0,1,Math.sqrt(3800),u*.360);
        if(role==5)return spatial(u*.520,200,.8);
        if(role==6)return (float)critical(0,1,Math.sqrt(800),u*.520);
        final double t=u*(DEFAULT_MS/1000.0);
        if(role==1)return (float)critical(0,1,40,t); // default effects: 1600, damping=1
        // For an indicator, contain the spring's first excursion in its destination bounds.
        final double wn=Math.sqrt(380), a=.8*wn, b=.6*wn;
        if(role==2 && t*b>=Math.PI-Math.atan(b/a))return 1;
        return (float)(1-Math.exp(-a*t)*(Math.cos(b*t)+(a/b)*Math.sin(b*t)));
    }
    private static float spatial(double t,double stiffness,double damping){
        double w=Math.sqrt(stiffness), a=damping*w, b=Math.sqrt(1-damping*damping)*w;
        return (float)(1-Math.exp(-a*t)*(Math.cos(b*t)+(a/b)*Math.sin(b*t)));
    }
    static double critical(double x,double goal,double w,double t){
        return goal+(x-goal)*(1+w*t)*Math.exp(-w*t);
    }
    /** Each live popup owns one track. Retarget at its last displayed position and velocity.
     * Effects restart critically damped from their last displayed opacity: never overshoot. */
    public static final class Track {
        public float x, opacity;
        double v, initial, velocity, initialOpacity, goal;
        static final double W=Math.sqrt(800), A=.6*W, B=.8*W, EFFECT_W=Math.sqrt(3800);
        public void snap(float target){goal=initial=x=opacity=target;initialOpacity=target;v=velocity=0;}
        public void to(float target){initial=x;velocity=v;initialOpacity=opacity;goal=target;}
        public void step(float fraction){
            if(!(fraction>0)){ x=(float)initial;v=velocity;opacity=(float)initialOpacity;return; }
            if(fraction>=1){snap((float)goal);return;}
            double t=fraction*(FAST_MS/1000.0), displacement=initial-goal;
            double c=(velocity+A*displacement)/B, cs=Math.cos(B*t), sn=Math.sin(B*t);
            double e=Math.exp(-A*t), q=displacement*cs+c*sn;
            x=(float)(goal+e*q);
            v=e*(-A*q + B*(c*cs-displacement*sn));
            opacity=(float)Math.min(1,Math.max(0,critical(initialOpacity,goal,EFFECT_W,t)));
        }
    }
}
