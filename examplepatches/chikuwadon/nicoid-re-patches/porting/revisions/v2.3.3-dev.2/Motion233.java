package e.e.a;

import android.app.Dialog;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.provider.Settings;
import android.transition.Fade;
import android.view.*;
import android.view.animation.*;
import android.widget.*;

/** Short, native, non-blocking motion. Methods are transplanted into FlatUi191
 * without introducing a new runtime class or changing the patcher inventory. */
public final class Motion233 {
    private Motion233() {}
    static int duration233(float scale, int ms) {
        if (!(scale > 0) || Float.isInfinite(scale)) return 0;
        return Math.max(1, Math.round(ms * Math.min(scale, 10f)));
    }
    private static int scaleColor233(int color) { return (color & 0xffffff) | 0x33000000; }
    private static float scale233(Context c) {
        try {
            if (Build.VERSION.SDK_INT >= 26 && !android.animation.ValueAnimator.areAnimatorsEnabled()) return 0;
            return Settings.Global.getFloat(c.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        } catch (RuntimeException ignored) { return 0; }
    }
    private static boolean hasMedia233(View v) {
        if (v instanceof SurfaceView || v instanceof TextureView || v instanceof android.webkit.WebView
                || v.getClass().getName().contains("PlayerView")
                || v.getClass().getName().startsWith("com.devbrackets.")
                || "nicoid-media-overlay".equals(v.getTag())) return true;
        if (v instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++) if(hasMedia233(group.getChildAt(i))) return true;
        }
        return false;
    }
    public static void dialog233(Dialog dialog) {
        if (!(dialog instanceof AlertDialog) || !dialog.isShowing() || dialog.getWindow()==null) return;
        View content=dialog.getWindow().findViewById(android.R.id.content);
        if(content==null || !content.isAttachedToWindow() || !content.isShown()) return;
        // A private keyed tag, not an app resource or the existing unkeyed tag.
        final int marker=0x7e023332;
        if(content.getTag(marker)!=null) return;
        int time=duration233(scale233(content.getContext()),180);
        if(time==0 || hasMedia233(content)) return;
        Animation previous=content.getAnimation();
        if(previous!=null && !previous.hasEnded()) return;
        AnimationSet set=new AnimationSet(true);
        set.addAnimation(new AlphaAnimation(.88f,1f));
        set.addAnimation(new ScaleAnimation(.98f,1f,.98f,1f,
                Animation.RELATIVE_TO_SELF,.5f,Animation.RELATIVE_TO_SELF,.5f));
        set.setDuration(time);
        set.setInterpolator(new DecelerateInterpolator(1.5f));
        set.setFillAfter(false);
        content.setTag(marker,Boolean.TRUE);
        content.startAnimation(set);
    }
    public static void button233(Button button) {
        if(button==null || button instanceof CompoundButton) return;
        if("nicoid-dialog-action".equals(button.getTag())) return;
        Drawable bg=button.getBackground();
        if(bg instanceof RippleDrawable) {
            ((RippleDrawable)bg.mutate()).setColor(ColorStateList.valueOf(scaleColor233(button.getCurrentTextColor())));
        }
    }
    private static void popupRows233(View v) {
        if(v instanceof TextView && !(v instanceof CompoundButton) && !(v instanceof EditText)
                && v.isClickable() && v.isEnabled() && v.getBackground()==null) {
            GradientDrawable mask=new GradientDrawable();
            mask.setColor(0xffffffff);
            mask.setCornerRadius(8*v.getResources().getDisplayMetrics().density);
            v.setBackground(new RippleDrawable(ColorStateList.valueOf(scaleColor233(((TextView)v).getCurrentTextColor())),null,mask));
        }
        if(v instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++) popupRows233(group.getChildAt(i));
        }
    }
    public static void popup233(PopupWindow popup) {
        if(popup==null || popup.getContentView()==null || popup.isShowing()) return;
        View content=popup.getContentView();
        popupRows233(content);
        // A held long-press menu must retain immediate show/dismiss and touch routing.
        if(Build.VERSION.SDK_INT<23 || !popup.isFocusable() || !popup.isTouchable()
                || duration233(scale233(content.getContext()),140)==0 || hasMedia233(content)) return;
        if(popup.getEnterTransition()!=null || popup.getExitTransition()!=null) return;
        Fade enter=new Fade(Fade.IN);enter.setDuration(140);enter.setInterpolator(new DecelerateInterpolator(1.5f));
        Fade exit=new Fade(Fade.OUT);exit.setDuration(100);
        popup.setAnimationStyle(0);
        popup.setEnterTransition(enter);popup.setExitTransition(exit);
    }
    public static void tab233(ViewPropertyAnimator animator) {
        // Preserve the existing two-phase timing and selection callbacks.
        animator.setInterpolator(new DecelerateInterpolator(1.5f));
    }
}
