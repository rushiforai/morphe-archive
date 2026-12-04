package e.e.a;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.provider.Settings;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.ScaleAnimation;

/** Visual feedback only. Preserve the existing tap targets and action callbacks. */
public final class Feedback238 {
    private Feedback238() {}
    public static void playerBackground236(View v, Drawable background) {
        // iconState235 stores the actual symbol before both PlayerIcons.apply paths.
        Object symbol=v.getTag(0x7e023335);
        if(("play".equals(symbol)||"pause".equals(symbol)||"prev".equals(symbol)||"next".equals(symbol))&&background instanceof RippleDrawable)
            ((RippleDrawable)background).setColor(ColorStateList.valueOf(0x33ffffff));
        v.setBackground(background);
    }
    private static int dp236(View v,int dp) {
        return Math.max(1,Math.round(dp*v.getResources().getDisplayMetrics().density));
    }
    private static GradientDrawable lineShape236(View v,int color) {
        GradientDrawable line=new GradientDrawable();
        line.setColor(color);line.setCornerRadius(dp236(v,1));
        return line;
    }
    private static int duration236(Context c) {
        try {
            if(!ValueAnimator.areAnimatorsEnabled())return 0;
            float scale=Settings.Global.getFloat(c.getContentResolver(),Settings.Global.ANIMATOR_DURATION_SCALE,1f);
            return scale>0f&&!Float.isInfinite(scale)?Math.max(1,Math.round(180*Math.min(scale,10f))):0;
        }catch(RuntimeException ignored){return 0;}
    }
    public static void indicator233(View v,int color) {
        final int key=0x7e023336;
        Object old=v.getTag(key);
        if(old instanceof Integer && ((Integer)old).intValue()==color && v.getBackground() instanceof InsetDrawable)return;
        v.setTag(key,Integer.valueOf(color));
        int inset=dp236(v,6);
        v.clearAnimation();
        v.setBackground(new InsetDrawable(lineShape236(v,color),inset,0,inset,0));
        if(Color.alpha(color)==0||!v.isAttachedToWindow()||!v.isShown())return;
        int time=duration236(v.getContext());if(time==0)return;
        ScaleAnimation anim=new ScaleAnimation(.65f,1f,1f,1f,Animation.RELATIVE_TO_SELF,.5f,Animation.RELATIVE_TO_SELF,.5f);
        anim.setDuration(time);anim.setInterpolator(new DecelerateInterpolator(1.5f));anim.setFillAfter(false);v.startAnimation(anim);
    }
    private static int ink237(View v,int alphaDark,int alphaLight) {
        android.util.TypedValue value=new android.util.TypedValue();
        // The dialog surface attribute is the original, unmodified theme surface.
        boolean found=v.getContext().getTheme().resolveAttribute(0x7f030197,value,true);
        int color=found&&value.type>=android.util.TypedValue.TYPE_FIRST_COLOR_INT
                &&value.type<=android.util.TypedValue.TYPE_LAST_COLOR_INT?value.data:
                ((v.getResources().getConfiguration().uiMode&48)==32?0xff191b1e:0xfff5f5f5);
        int luminance=Color.red(color)*299+Color.green(color)*587+Color.blue(color)*114;
        return luminance<128000?((alphaDark<<24)|0xffffff):(alphaLight<<24);
    }
    private static InsetDrawable capsule237(View v,int color) {
        GradientDrawable shape=new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp236(v,100));
        int x=dp236(v,3), y=dp236(v,3);
        return new InsetDrawable(shape,x,y,x,dp236(v,4));
    }
    public static void tabPress236(View v) {
        // Foreground only: the mask confines temporary native touch feedback.
        // No selected-state capsule, background replacement or persistent tag.
        int l=v.getPaddingLeft(),t=v.getPaddingTop(),r=v.getPaddingRight(),b=v.getPaddingBottom();
        RippleDrawable ripple=new RippleDrawable(ColorStateList.valueOf(ink237(v,36,24)),null,capsule237(v,Color.WHITE));
        v.setForeground(ripple);
        v.setPadding(l,t,r,b);
    }
}
