package e.e.a;
import android.view.View;
import android.view.animation.Interpolator;
class ExpressiveMotion264 {
 static boolean allowed=true;
 static boolean startEnabled(View v){return allowed&&v!=null&&v.isAttachedToWindow()&&v.isShown();}
 static boolean enabled(View v){return startEnabled(v);}
 static android.view.animation.Interpolator effects(){return x->x;}
 static android.view.animation.Interpolator fastEffects(){return x->x;}
 static android.view.animation.Interpolator fastSpatial(){return x->x;}
}
