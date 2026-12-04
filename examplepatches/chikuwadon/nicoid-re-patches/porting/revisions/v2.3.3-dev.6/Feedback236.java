package e.e.a;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.ScaleAnimation;

/** Visual feedback only. Preserve the existing tap targets and action callbacks. */
public final class Feedback236 {
    private Feedback236() {}
    public static void playerBackground236(View v, Drawable background) {
        // iconState235 stores the actual symbol before both PlayerIcons.apply paths.
        Object symbol=v.getTag(0x7e023335);
        if(("play".equals(symbol)||"pause".equals(symbol))&&background instanceof RippleDrawable)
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
    public static void tabPress236(View v) {
        // Keep touch/focus feedback, but constrain it to the same thin underline.
        // Neither the tab body nor the text is painted by this ripple.
        android.util.TypedValue value=new android.util.TypedValue();
        boolean found=v.getContext().getTheme().resolveAttribute(0x7f03005e,value,true);
        int color=found?(value.resourceId==0?value.data:v.getResources().getColor(value.resourceId)):Color.GRAY;
        RippleDrawable ripple=new RippleDrawable(ColorStateList.valueOf((color&0xffffff)|0x99000000),null,lineShape236(v,Color.WHITE));
        LayerDrawable layer=new LayerDrawable(new Drawable[]{ripple});
        layer.setLayerHeight(0,dp236(v,2));
        layer.setLayerGravity(0,Gravity.BOTTOM|Gravity.FILL_HORIZONTAL);
        layer.setLayerInset(0,dp236(v,6),0,dp236(v,6),0);
        int l=v.getPaddingLeft(),t=v.getPaddingTop(),r=v.getPaddingRight(),b=v.getPaddingBottom();
        v.setForeground(layer);v.setPadding(l,t,r,b);
    }
}
