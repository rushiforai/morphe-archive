package e.e.a;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.os.Build;
import android.transition.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;

public final class BatchUi267 {
    private BatchUi267(){}
    // Compile-only mirrors; the delivered implementation stays in FlatUi191.
    private static void restorePadding260(View v,boolean relative,int l,int t,int r,int b){}
    private static void restoreMinimum262(View v,int w,int h){}
    private static int ink237(View v,int dark,int light){return 0;}
    private static int popupColor233(Context c){return 0;}
    private static int time233(Context c,int ms){return 0;}
    private static GradientDrawable round233(View v,int color,int dp){return new GradientDrawable();}
    static void replaceBackground(View v,Drawable d){}
    public static void playerBackground236(View v,Drawable background){
        boolean relative=v.isPaddingRelative();
        int l=relative?v.getPaddingStart():v.getPaddingLeft(),t=v.getPaddingTop();
        int r=relative?v.getPaddingEnd():v.getPaddingRight(),b=v.getPaddingBottom();
        int w=v.getMinimumWidth(),h=v.getMinimumHeight();
        Object symbol=v.getTag(0x7e023335);
        if(("play".equals(symbol)||"pause".equals(symbol)||"prev".equals(symbol)||"next".equals(symbol))&&background instanceof RippleDrawable)
            ((RippleDrawable)background).setColor(ColorStateList.valueOf(0x33ffffff));
        v.setBackground(background);
        restorePadding260(v,relative,l,t,r,b);restoreMinimum262(v,w,h);
    }
    static void legacyButton(Button b){
        Drawable bg=b.getBackground();Drawable current=bg==null?null:bg.getCurrent();
        if(!(current instanceof NinePatchDrawable))return;
        int color=ThemeChoice.isNight(b.getContext())?DialogColors.secondary(UiDialogs.surface(b.getContext()),true):0xffe7e7e7;
        ColorStateList tint=b.getBackgroundTintList();if(tint!=null)color=tint.getDefaultColor();
        GradientDrawable shape=PanelUi.round(b.getContext(),color,2);
        replaceBackground(b,new RippleDrawable(ColorStateList.valueOf(ink237(b,36,24)),shape,null));
    }
    public static void menu233(PopupWindow p){
        if(p==null||p.isShowing())return;
        View v=p.getContentView();if(v==null)return;
        boolean relative=v.isPaddingRelative();
        int l=relative?v.getPaddingStart():v.getPaddingLeft(),t=v.getPaddingTop();
        int r=relative?v.getPaddingEnd():v.getPaddingRight(),b=v.getPaddingBottom();
        int w=v.getMinimumWidth(),h=v.getMinimumHeight();
        v.setBackground(round233(v,popupColor233(v.getContext()),12));
        restorePadding260(v,relative,l,t,r,b);restoreMinimum262(v,w,h);
        v.setClipToOutline(true);
        p.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));p.setElevation(0);
        if(Build.VERSION.SDK_INT>=23&&p.isFocusable()&&p.isTouchable()&&time233(v.getContext(),150)>0
                &&p.getEnterTransition()==null&&p.getExitTransition()==null){
            Fade in=new Fade(Fade.IN);in.setDuration(150);in.setInterpolator(new DecelerateInterpolator(1.5f));
            Fade out=new Fade(Fade.OUT);out.setDuration(100);
            p.setAnimationStyle(0);p.setEnterTransition(in);p.setExitTransition(out);
        }
    }
}
