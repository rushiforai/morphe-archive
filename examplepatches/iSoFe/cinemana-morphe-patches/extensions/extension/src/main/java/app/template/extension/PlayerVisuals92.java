package app.template.extension;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.widget.FrameLayout;

import java.lang.reflect.Method;

/** Stage92 presentation only. Native A(I), animation callbacks and seek operations remain intact. */
public final class PlayerVisuals92 {
    private PlayerVisuals92() {}

    static View find(View root,String name) {
        int id=root.getResources().getIdentifier(name,"id",root.getContext().getPackageName());
        return id==0?null:root.findViewById(id);
    }

    static Object call(Object target,String name) throws Exception {
        for(Class<?> c=target.getClass();c!=null;c=c.getSuperclass()) {
            try { Method m=c.getDeclaredMethod(name);m.setAccessible(true);return m.invoke(target); }
            catch(NoSuchMethodException ignored) {}
        }
        throw new NoSuchMethodException(name);
    }

    /** Invoked after native setSeekString, before native animation (which performs the seek). */
    public static void seek(View player,int direction) {
        if (!(player instanceof FrameLayout) || (direction!=1 && direction!=2)) return;
        FrameLayout root=(FrameLayout)player;
        SeekHud hud=null;
        try {
            if (root.getWidth()==0 || root.getHeight()==0 || !root.isAttachedToWindow()) return;
            int seconds=((Number)call(call(root,"getViewModel"),"n")).intValue();
            if(seconds<1 || seconds>60) return;
            View legacy=find(root,"player_seek_animation_layout");
            View image=find(root,"seek_image"),label=find(root,"seek_period");
            if(legacy==null || image==null || label==null) return;
            for(int i=0;i<root.getChildCount();i++) {
                if(root.getChildAt(i) instanceof SeekHud) {
                    hud=(SeekHud)root.getChildAt(i);break;
                }
            }
            if(hud==null) {
                hud=new SeekHud(root,legacy,image,label);
                root.addView(hud,new FrameLayout.LayoutParams(-1,-1));
            }
            hud.show(direction==1?1:-1,seconds);
        } catch(Throwable e) {
            if(hud!=null)hud.release();
        }
    }

    private static final class SeekHud extends View {
        private final FrameLayout root;
        private final View legacy,image,label;
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private Drawable legacyBackground;
        private int imageVisibility,labelVisibility;
        private boolean hiddenLegacy;
        private final SeekBurst92 burst=new SeekBurst92();
        private long motion;
        private final Runnable hide=()-> {
            setVisibility(GONE);
            burst.reset();
            restoreLegacy();
        };

        SeekHud(FrameLayout root,View legacy,View image,View label) {
            super(root.getContext());this.root=root;this.legacy=legacy;this.image=image;this.label=label;
            density=getResources().getDisplayMetrics().density;
            setClickable(false);setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            setVisibility(GONE);
        }

        void show(int dir,int seconds) {
            long now=SystemClock.uptimeMillis();
            burst.tap(dir,seconds,now);
            motion=Appearance85.duration(240);
            if(!hiddenLegacy) {
                legacyBackground=legacy.getBackground();
                imageVisibility=image.getVisibility();labelVisibility=label.getVisibility();
                hiddenLegacy=true;
                legacy.setBackground(null);
                image.setVisibility(INVISIBLE);label.setVisibility(INVISIBLE);
            }
            removeCallbacks(hide);
            setVisibility(VISIBLE);bringToFront();invalidate();
            // Original fade lasts 150 + 800ms; keep old art hidden until it has finished.
            postDelayed(hide,1050);
        }

        void restoreLegacy() {
            if(!hiddenLegacy)return;
            hiddenLegacy=false;
            legacy.setBackground(legacyBackground);
            image.setVisibility(imageVisibility);label.setVisibility(labelVisibility);
        }

        void release() {
            removeCallbacks(hide);restoreLegacy();burst.reset();setVisibility(GONE);
            if(getParent()==root)root.removeView(this);
        }

        @Override protected void onDetachedFromWindow() {
            removeCallbacks(hide);restoreLegacy();burst.reset();setVisibility(GONE);
            super.onDetachedFromWindow();
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            if(burst.direction==0)return;
            long elapsed=SystemClock.uptimeMillis()-burst.last;
            float progress=motion<=0?1f:Math.min(1f,elapsed/(float)motion);
            float endAlpha=elapsed<850?1f:Math.max(0f,(1000-elapsed)/150f);
            if(motion<=0)endAlpha=elapsed<1000?1f:0f;
            float eased=1f-(1f-progress)*(1f-progress);
            int dir=burst.direction;
            String value=burst.total>0?"+"+burst.total:Integer.toString(burst.total);
            float sp=getResources().getDisplayMetrics().scaledDensity;
            paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            paint.setTextSize(Math.min(25*sp,getWidth()/10f));
            paint.setStyle(Paint.Style.FILL);paint.setTextAlign(Paint.Align.CENTER);
            paint.setColor(Color.WHITE);paint.setAlpha(Math.round(255*endAlpha));
            float y=getHeight()*.5f;
            float x=getWidth()*(dir==1?.75f:.25f);
            float gap=paint.measureText(value)/2f+18*density;
            c.drawText(value,x,y-(paint.ascent()+paint.descent())/2f,paint);
            float arrow=x+dir*gap;
            if(burst.repeated && progress<1f)
                chevron(c,arrow+dir*15*density*eased,y,dir,(1-progress)*endAlpha);
            chevron(c,arrow-dir*24*density*(1-eased),y,dir,Math.min(1f,progress*2)*endAlpha);
            if(elapsed<1000 && (progress<1f || elapsed>=850))postInvalidateOnAnimation();
            else if(elapsed<850)postInvalidateDelayed(850-elapsed);
        }

        void chevron(Canvas c,float x,float y,int dir,float alpha) {
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);paint.setStrokeWidth(2.2f*density);
            paint.setColor(Color.WHITE);paint.setAlpha(Math.round(255*alpha));
            float w=4*density,h=7*density;
            c.drawLine(x-dir*w,y-h,x+dir*w,y,paint);
            c.drawLine(x+dir*w,y,x-dir*w,y+h,paint);
        }
    }

}
