package app.template.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.BooleanSupplier;

/** No text glyphs for the menu icon; the undo notice is an overlay, not a RecyclerView item. */
final class ShelfNotice98 {
    private static final String TAG="morphe98_undo_capsule";
    private ShelfNotice98(){}
    static int dp(View v,int n){return Math.round(v.getResources().getDisplayMetrics().density*n);}
    static final class More extends View{
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        More(Context context){super(context);setFocusable(true);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);paint.setColor(Appearance85.color(0xffa5b3bf,Appearance85.MUTED));
            float x=getWidth()/2f,y=getHeight()/2f,r=dp(this,2),gap=dp(this,6);
            for(int i=-1;i<=1;i++)c.drawCircle(x,y+i*gap,r,paint);
        }
    }
    private static FrameLayout host(View anchor){
        View content=anchor.getRootView().findViewById(android.R.id.content);
        return content instanceof FrameLayout?(FrameLayout)content:null;
    }
    static void dismiss(View anchor){
        FrameLayout host=host(anchor);if(host==null)return;
        View old=host.findViewWithTag(TAG);if(old!=null&&old.getParent()==host)host.removeView(old);
    }
    static void show(View anchor,boolean ar,BooleanSupplier active,Runnable undo){
        FrameLayout host=host(anchor);
        if(host==null||!active.getAsBoolean())return;
        dismiss(anchor);
        Context c=anchor.getContext();
        LinearLayout bar=new LinearLayout(c);bar.setTag(TAG);bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setLayoutDirection(ar?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
        int panel=Appearance85.color(0xff152630,Appearance85.PANEL),accent=Appearance85.accent(0xff82c8f2);
        int surface=Theme87.mix(panel,accent,.15f);
        bar.setBackground(ContinueShelf97.shape(c,surface,28,true));bar.setElevation(dp(anchor,12));
        bar.setPadding(dp(anchor,16),dp(anchor,5),dp(anchor,6),dp(anchor,5));
        TextView msg=new TextView(c);msg.setText(ar?"تمت الإزالة":"Removed");msg.setTextSize(14);msg.setTextColor(Theme87.readable(Appearance85.color(0xfff1f4f7,Appearance85.INK),surface));
        msg.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);bar.addView(msg,new LinearLayout.LayoutParams(0,-2,1));
        TextView button=new TextView(c);button.setText(ar?"تراجع":"Undo");button.setTextSize(14);button.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        button.setGravity(Gravity.CENTER);button.setTextColor(Identity89.onColor(accent));
        button.setBackground(ContinueShelf97.shape(c,accent,22,false));bar.addView(button,new LinearLayout.LayoutParams(dp(anchor,82),dp(anchor,44)));
        int width=Math.min(dp(anchor,360),host.getWidth()-dp(anchor,24));
        if(width<=0)return;
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(width,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin=bottom(anchor,host);host.addView(bar,lp);
        final long[] lastCheck={0};
        ViewTreeObserver.OnPreDrawListener observer=()->{
            long now=android.os.SystemClock.uptimeMillis();if(now-lastCheck[0]<250)return true;lastCheck[0]=now;
            if(!active.getAsBoolean()){if(bar.getParent()==host)host.removeView(bar);return true;}
            int margin=bottom(anchor,host);
            if(lp.bottomMargin!=margin){lp.bottomMargin=margin;bar.setLayoutParams(lp);}
            return true;
        };
        host.getViewTreeObserver().addOnPreDrawListener(observer);
        Runnable expire=()->{if(bar.getParent()==host)host.removeView(bar);};
        bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            @Override public void onViewAttachedToWindow(View v){}
            @Override public void onViewDetachedFromWindow(View v){
                if(host.getViewTreeObserver().isAlive())host.getViewTreeObserver().removeOnPreDrawListener(observer);
                bar.removeCallbacks(expire);
            }
        });
        button.setOnClickListener(v->{boolean ok=active.getAsBoolean();expire.run();if(ok)undo.run();});
        bar.postDelayed(expire,7000L);
        bar.announceForAccessibility(msg.getText());
    }
    private static int bottom(View anchor,FrameLayout host){
        int key=anchor.getResources().getIdentifier("home_bottom_nav","id",anchor.getContext().getPackageName());
        View nav=key==0?null:anchor.getRootView().findViewById(key);
        if(nav!=null&&nav.isShown()&&nav.getHeight()>0){
            int[] n=new int[2],h=new int[2];nav.getLocationOnScreen(n);host.getLocationOnScreen(h);
            return Math.max(dp(anchor,12),h[1]+host.getHeight()-n[1]+dp(anchor,10));
        }
        Rect frame=new Rect();host.getWindowVisibleDisplayFrame(frame);
        int[] h=new int[2];host.getLocationOnScreen(h);
        return Math.max(dp(anchor,12),h[1]+host.getHeight()-frame.bottom+dp(anchor,12));
    }
}
