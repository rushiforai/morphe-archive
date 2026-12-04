package e.e.a;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.os.Build;
import android.transition.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;

/** Keep geometry when installing surfaces; avoid redundant modern thumbnail binding. */
public final class Surface260 {
    private Surface260(){}
    // Compile-only mirrors of retained helpers. Never merge these methods.
    private static int popupColor233(Context c){return 0;}
    private static int time233(Context c,int ms){return 0;}
    private static GradientDrawable round233(View v,int color,int dp){return new GradientDrawable();}
    private static boolean reuseStock259(boolean thumb,boolean same,boolean immutable,boolean valid,boolean attached,boolean layoutPending){
        return thumb&&same&&immutable&&valid&&attached&&!layoutPending;
    }
    static boolean samePadding260(boolean relative,int l,int t,int r,int b,int currentL,int currentT,int currentR,int currentB,boolean currentRelative){
        return relative==currentRelative&&l==currentL&&t==currentT&&r==currentR&&b==currentB;
    }
    private static void restorePadding260(View v,boolean relative,int l,int t,int r,int b){
        if(samePadding260(relative,l,t,r,b,relative?v.getPaddingStart():v.getPaddingLeft(),v.getPaddingTop(),relative?v.getPaddingEnd():v.getPaddingRight(),v.getPaddingBottom(),v.isPaddingRelative()))return;
        if(relative)v.setPaddingRelative(l,t,r,b);else v.setPadding(l,t,r,b);
    }
    static void replaceBackground(View view,Drawable bg){
        boolean relative=view.isPaddingRelative();
        int l=relative?view.getPaddingStart():view.getPaddingLeft(),t=view.getPaddingTop();
        int r=relative?view.getPaddingEnd():view.getPaddingRight(),b=view.getPaddingBottom();
        int w=view.getMinimumWidth(),h=view.getMinimumHeight();
        view.setBackgroundTintList(null);view.setBackground(bg);
        restorePadding260(view,relative,l,t,r,b);
        if(view.getMinimumWidth()!=w)view.setMinimumWidth(w);
        if(view.getMinimumHeight()!=h)view.setMinimumHeight(h);
    }
    public static void menu233(PopupWindow p){
        if(p==null||p.isShowing())return;
        View v=p.getContentView();if(v==null)return;
        boolean relative=v.isPaddingRelative();
        int l=relative?v.getPaddingStart():v.getPaddingLeft(),t=v.getPaddingTop();
        int r=relative?v.getPaddingEnd():v.getPaddingRight(),b=v.getPaddingBottom();
        v.setBackground(round233(v,popupColor233(v.getContext()),12));
        restorePadding260(v,relative,l,t,r,b);
        v.setClipToOutline(true);
        p.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));p.setElevation(0);
        if(Build.VERSION.SDK_INT>=23&&p.isFocusable()&&p.isTouchable()&&time233(v.getContext(),150)>0
                &&p.getEnterTransition()==null&&p.getExitTransition()==null){
            Fade in=new Fade(Fade.IN);in.setDuration(150);in.setInterpolator(new DecelerateInterpolator(1.5f));
            Fade out=new Fade(Fade.OUT);out.setDuration(100);
            p.setAnimationStyle(0);p.setEnterTransition(in);p.setExitTransition(out);
        }
    }
    public static void thumbnail233(ImageView v,Bitmap image){
        if(image!=null&&v.getDrawable() instanceof BitmapDrawable
                &&((BitmapDrawable)v.getDrawable()).getBitmap()==image
                &&reuseStock259(true,true,!image.isMutable(),!image.isRecycled(),v.isAttachedToWindow(),v.isLayoutRequested()))return;
        boolean fresh=v.getDrawable()==null;
        v.clearAnimation();v.setImageBitmap(image);
        if(!fresh||image==null||!v.isAttachedToWindow()||!v.isShown())return;
        int time=time233(v.getContext(),120);if(time==0)return;
        AlphaAnimation anim=new AlphaAnimation(.78f,1f);anim.setDuration(time);anim.setFillAfter(false);v.startAnimation(anim);
    }
}
