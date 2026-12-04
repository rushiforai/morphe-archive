package e.e.a;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.os.Build;
import android.provider.Settings;
import android.transition.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;

/** Native view-only feedback; no playback or networking callbacks are installed. */
public final class Polish233 {
    private Polish233() {}
    private static int popupColor233(Context c) {
        android.util.TypedValue v=new android.util.TypedValue();
        if(c.getTheme().resolveAttribute(0x7f030197,v,true)
                && v.type>=android.util.TypedValue.TYPE_FIRST_COLOR_INT && v.type<=android.util.TypedValue.TYPE_LAST_COLOR_INT)
            return v.data;
        boolean night=(c.getResources().getConfiguration().uiMode & 48)==32;
        return night?0xff303238:0xfff5f5f5;
    }
    private static int time233(Context c,int ms) {
        try {
            if(Build.VERSION.SDK_INT>=26 && !android.animation.ValueAnimator.areAnimatorsEnabled())return 0;
            float scale=Settings.Global.getFloat(c.getContentResolver(),Settings.Global.ANIMATOR_DURATION_SCALE,1f);
            return scale>0 && !Float.isInfinite(scale)?Math.max(1,Math.round(ms*Math.min(10f,scale))):0;
        }catch(RuntimeException ignored){return 0;}
    }
    private static GradientDrawable round233(View v,int color,int dp) {
        GradientDrawable d=new GradientDrawable();d.setColor(color);
        d.setCornerRadius(dp*v.getResources().getDisplayMetrics().density);return d;
    }
    public static void menu233(PopupWindow p) {
        if(p==null || p.isShowing())return;
        View v=p.getContentView();if(v==null)return;
        // A single rounded surface. Preserve the old content padding and size.
        int l=v.getPaddingLeft(),t=v.getPaddingTop(),r=v.getPaddingRight(),b=v.getPaddingBottom();
        v.setBackground(round233(v,popupColor233(v.getContext()),12));
        v.setPadding(l,t,r,b);v.setClipToOutline(true);
        p.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));p.setElevation(0);
        if(Build.VERSION.SDK_INT>=23 && p.isFocusable() && p.isTouchable() && time233(v.getContext(),150)>0
                && p.getEnterTransition()==null && p.getExitTransition()==null) {
            Fade in=new Fade(Fade.IN);in.setDuration(150);in.setInterpolator(new DecelerateInterpolator(1.5f));
            Fade out=new Fade(Fade.OUT);out.setDuration(100);
            p.setAnimationStyle(0);p.setEnterTransition(in);p.setExitTransition(out);
        }
    }
    public static void indicator233(View v,int color) {
        Drawable old=v.getBackground();boolean changed=!(old instanceof ColorDrawable)||((ColorDrawable)old).getColor()!=color;
        v.setBackgroundColor(color);
        if(!changed)return;
        v.clearAnimation();
        if(Color.alpha(color)==0 || !v.isAttachedToWindow() || !v.isShown())return;
        int time=time233(v.getContext(),180);if(time==0)return;
        ScaleAnimation anim=new ScaleAnimation(.65f,1f,1f,1f,Animation.RELATIVE_TO_SELF,.5f,Animation.RELATIVE_TO_SELF,.5f);
        anim.setDuration(time);anim.setInterpolator(new DecelerateInterpolator(1.5f));anim.setFillAfter(false);v.startAnimation(anim);
    }
    public static void thumbnail233(ImageView v,Bitmap image) {
        boolean fresh=v.getDrawable()==null;
        v.clearAnimation();v.setImageBitmap(image);
        if(!fresh || image==null || !v.isAttachedToWindow() || !v.isShown())return;
        int time=time233(v.getContext(),120);if(time==0)return;
        AlphaAnimation anim=new AlphaAnimation(.78f,1f);anim.setDuration(time);anim.setFillAfter(false);v.startAnimation(anim);
    }
    private static Drawable popupDrawable233(Context context,Drawable previous) {
        try {
            Drawable shape=context.getDrawable(0x7f070217);
            return shape==null?previous:shape;
        }catch(RuntimeException unavailable){return previous;}
    }
    public static void spinner233(Spinner v,Drawable previous) {
        v.setPopupBackgroundDrawable(popupDrawable233(v.getContext(),previous));
    }
    public static void suggestion233(AutoCompleteTextView v,Drawable previous) {
        v.setDropDownBackgroundDrawable(popupDrawable233(v.getContext(),previous));
    }
    public static void seekThumb233(SeekBar v,Drawable thumb) {
        // Preserve intrinsic size, tint and thumb geometry; add feedback only
        // for a known drawable with a concrete intrinsic size.
        if(thumb instanceof GradientDrawable && thumb.getIntrinsicWidth()>0 && thumb.getIntrinsicHeight()>0) {
            Drawable mask=round233(v,Color.WHITE,100);
            int ink=0x33ffffff;
            ColorStateList tint=v.getThumbTintList();
            if(tint!=null){
                int c=tint.getDefaultColor(),r=Color.red(c),g=Color.green(c),b=Color.blue(c);
                ink=(r*299+g*587+b*114>160000)?0x33000000:0x33ffffff;
            }
            RippleDrawable feedback=new RippleDrawable(ColorStateList.valueOf(ink),thumb,mask);
            android.graphics.Rect originalPadding=new android.graphics.Rect(),feedbackPadding=new android.graphics.Rect();
            thumb.getPadding(originalPadding);feedback.getPadding(feedbackPadding);
            if(feedback.getIntrinsicWidth()==thumb.getIntrinsicWidth() && feedback.getIntrinsicHeight()==thumb.getIntrinsicHeight()
                    && originalPadding.equals(feedbackPadding))thumb=feedback;
        }
        v.setThumb(thumb);
    }
    public static void like233(View v) {
        if(v instanceof CompoundButton)return;
        Drawable original=v.getBackground();if(original==null||original instanceof RippleDrawable)return;
        int l=v.getPaddingLeft(),t=v.getPaddingTop(),r=v.getPaddingRight(),b=v.getPaddingBottom();
        int ink=v instanceof TextView?((TextView)v).getCurrentTextColor():Color.WHITE;
        v.setBackground(new RippleDrawable(ColorStateList.valueOf((ink&0xffffff)|0x33000000),original,round233(v,Color.WHITE,100)));
        v.setPadding(l,t,r,b);
    }
}
