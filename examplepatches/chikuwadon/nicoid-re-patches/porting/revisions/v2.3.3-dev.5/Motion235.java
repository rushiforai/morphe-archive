package e.e.a;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.drawable.RippleDrawable;
import android.provider.Settings;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.widget.HorizontalScrollView;

/** One-shot state feedback; never drive the playback engine or change touch listeners. */
public final class Motion235 {
    private Motion235() {}
    private static int motionTime235(Context context,int ms) {
        try {
            if(!ValueAnimator.areAnimatorsEnabled())return 0;
            float scale=Settings.Global.getFloat(context.getContentResolver(),Settings.Global.ANIMATOR_DURATION_SCALE,1f);
            return scale>0f&&!Float.isInfinite(scale)?Math.max(1,Math.round(ms*Math.min(scale,10f))):0;
        }catch(RuntimeException ignored){return 0;}
    }
    public static void iconState235(View v,String name) {
        if(v==null||name==null)return;
        // A separate private keyed tag, not the normal tag used by layouts.
        final int state=0x7e023335;
        Object old=v.getTag(state);
        if(name.equals(old))return;
        v.setTag(state,name);
        if(!(old instanceof String)||!(v.getBackground() instanceof RippleDrawable)
                ||!v.isAttachedToWindow()||!v.isShown())return;
        Animation current=v.getAnimation();
        if(current!=null&&!current.hasEnded())return;
        int time=motionTime235(v.getContext(),100);
        if(time==0)return;
        AlphaAnimation a=new AlphaAnimation(.90f,1f);
        a.setDuration(time);a.setInterpolator(new DecelerateInterpolator(1.5f));a.setFillAfter(false);
        v.startAnimation(a);
    }
    public static void reveal235(HorizontalScrollView strip,int x,int y) {
        if(motionTime235(strip.getContext(),180)==0||!strip.isAttachedToWindow()||!strip.isShown())
            strip.scrollTo(x,y);
        else strip.smoothScrollTo(x,y);
    }
}
