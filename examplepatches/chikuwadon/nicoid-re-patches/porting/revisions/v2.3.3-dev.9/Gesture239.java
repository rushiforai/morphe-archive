package e.e.a;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.Locale;

/** UI-only presentation. The original player listener remains authoritative. */
public final class Gesture239 {
    private Gesture239() {}
    private static int pixels239(View v,int dp) {
        return Math.max(1,Math.round(dp*v.getResources().getDisplayMetrics().density));
    }
    public static String format239(int millis) {
        int seconds=Math.max(0,millis)/1000;
        if(seconds>=3600)return String.format(Locale.ROOT,"%d:%02d:%02d",seconds/3600,(seconds/60)%60,seconds%60);
        return String.format(Locale.ROOT,"%02d:%02d",seconds/60,seconds%60);
    }
    public static void hideSeek239(View v) {
        if(v==null)return;
        try{
            Object state=v.getTag(0x7e023340);
            if(!(state instanceof Object[]))return;
            v.setTag(0x7e023340,null);
            Object[] session=(Object[])state;
            ((ViewGroup)session[0]).getOverlay().remove((TextView)session[1]);
        }catch(RuntimeException ignored){}
    }
    public static void startSeek239(SeekBar bar) {
        hideSeek239(bar);
        try{
            if(bar==null||!bar.isAttachedToWindow()||!bar.isShown()||bar.getMax()<=bar.getMin())return;
            View root=bar.getRootView();
            if(!(root instanceof ViewGroup)||root.getWidth()<=0||root.getHeight()<=0)return;
            ViewGroup group=(ViewGroup)root;
            TextView label=new TextView(bar.getContext());
            label.setTextColor(Color.WHITE);label.setTextSize(12);label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);label.setIncludeFontPadding(false);
            label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            label.setPadding(pixels239(bar,10),pixels239(bar,5),pixels239(bar,10),pixels239(bar,5));
            GradientDrawable bg=new GradientDrawable();
            bg.setColor(0xe6222428);bg.setCornerRadius(pixels239(bar,8));
            label.setBackground(bg);
            Object[] session={group,label,new int[2],Integer.valueOf(-1)};
            bar.setTag(0x7e023340,session);
            group.getOverlay().add(label);
            progressSeek239(bar,bar.getProgress(),true);
        }catch(RuntimeException ignored){hideSeek239(bar);}
    }
    public static void progressSeek239(SeekBar bar,int progress,boolean fromUser) {
        if(!fromUser||bar==null)return;
        try{
            Object state=bar.getTag(0x7e023340);
            if(!(state instanceof Object[]))return;
            Object[] session=(Object[])state;
            ViewGroup root=(ViewGroup)session[0];TextView label=(TextView)session[1];
            if(!bar.isAttachedToWindow()||!bar.isShown()||bar.getRootView()!=root||root.getWidth()<=0||root.getHeight()<=0){
                hideSeek239(bar);return;
            }
            progress=Math.max(bar.getMin(),Math.min(bar.getMax(),progress));
            int sec=Math.max(0,progress)/1000;
            if(((Integer)session[3]).intValue()!=sec){
                session[3]=Integer.valueOf(sec);
                label.setText(format239(progress));
                label.measure(View.MeasureSpec.makeMeasureSpec(root.getWidth(),View.MeasureSpec.AT_MOST),
                              View.MeasureSpec.makeMeasureSpec(root.getHeight(),View.MeasureSpec.AT_MOST));
            }
            int[] xy=(int[])session[2];
            bar.getLocationOnScreen(xy);int bx=xy[0],by=xy[1];
            root.getLocationOnScreen(xy);bx-=xy[0];by-=xy[1];
            int center;
            Drawable thumb=bar.getThumb();
            if(thumb!=null)center=thumb.getBounds().centerX()+bar.getPaddingLeft()-bar.getThumbOffset();
            else {
                int range=bar.getMax()-bar.getMin();
                float fraction=range>0?(progress-bar.getMin())/(float)range:0f;
                if(bar.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL)fraction=1f-fraction;
                center=bar.getPaddingLeft()+Math.round((bar.getWidth()-bar.getPaddingLeft()-bar.getPaddingRight())*fraction);
            }
            center=Math.max(0,Math.min(bar.getWidth(),center));
            int w=label.getMeasuredWidth(),h=label.getMeasuredHeight();
            int left=Math.max(0,Math.min(root.getWidth()-w,bx+center-w/2));
            int top=by-h-pixels239(bar,6);
            if(top<0)top=by+bar.getHeight()+pixels239(bar,6);
            top=Math.max(0,Math.min(root.getHeight()-h,top));
            label.layout(left,top,left+w,top+h);
        }catch(RuntimeException ignored){hideSeek239(bar);}
    }
    public static void touchSeek239(View v,MotionEvent event) {
        if(event!=null&&(event.getActionMasked()==MotionEvent.ACTION_CANCEL||event.getActionMasked()==MotionEvent.ACTION_UP))
            hideSeek239(v);
    }
    private static int fadeTime239(Context c) {
        try{
            if(!ValueAnimator.areAnimatorsEnabled())return 0;
            float scale=Settings.Global.getFloat(c.getContentResolver(),Settings.Global.ANIMATOR_DURATION_SCALE,1f);
            return scale>0f&&!Float.isInfinite(scale)?Math.max(1,Math.round(120*Math.min(scale,10f))):0;
        }catch(RuntimeException ignored){return 0;}
    }
    private static void resetThumbnail239(ImageView v) {
        Object own=v.getTag(0x7e023343);
        if(own instanceof Animation && own==v.getAnimation())v.clearAnimation();
        v.setTag(0x7e023343,null);
    }
    public static void cachedBitmap239(ImageView v,Bitmap image) {
        resetThumbnail239(v);v.setImageBitmap(image);
    }
    public static void cachedDrawable239(ImageView v,Drawable drawable) {
        resetThumbnail239(v);v.setImageDrawable(drawable);
    }
    public static void thumbnail233(ImageView v,Bitmap image) {
        boolean fresh=v.getDrawable()==null;
        resetThumbnail239(v);v.setImageBitmap(image);
        if(!fresh||image==null||!v.isAttachedToWindow()||!v.isShown())return;
        Animation current=v.getAnimation();
        if(current!=null&&!current.hasEnded())return;
        int time=fadeTime239(v.getContext());if(time==0)return;
        AlphaAnimation anim=new AlphaAnimation(.78f,1f);
        anim.setDuration(time);anim.setFillAfter(false);
        v.setTag(0x7e023343,anim);v.startAnimation(anim);
    }
}
