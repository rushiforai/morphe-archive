package app.template.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.Arrays;

/** Decorates only the native main toolbar's exact Cinemana title, not its stored navigation label. */
public final class AstraIdentity105 {
    private static final int TAG=0x7e750105;
    private static final String TOOLBAR="androidx.appcompat.widget.Toolbar";
    // Stage 106: match AccountLayout69's full-width 16dp / 18dp profile card.
    private static final int SIDE106=16, RADIUS106=18, VERTICAL106=3;
    private static final String APPBAR="com.google.android.material.appbar.AppBarLayout";
    private AstraIdentity105(){}
    static String suffix(String title){
        if("سينمانا".equals(title))return " أسترا";
        if("Cinemana".equals(title))return " Astra";
        return "";
    }
    private static int id(View v,String name){
        return v.getResources().getIdentifier(name,"id",v.getContext().getPackageName());
    }
    private static int dp(View v,float value){return Math.round(v.getResources().getDisplayMetrics().density*value);}
    private static int[] padding(View v){return new int[]{v.getPaddingStart(),v.getPaddingTop(),v.getPaddingEnd(),v.getPaddingBottom()};}
    private static void padding(View v,int[] p){v.setPaddingRelative(p[0],p[1],p[2],p[3]);}
    private static ViewGroup parent(View bar){
        if(!(bar.getParent() instanceof ViewGroup))return null;
        ViewGroup p=(ViewGroup)bar.getParent();
        return APPBAR.equals(p.getClass().getName())&&p.getId()==id(bar,"main_app_bar")?p:null;
    }
    /** Called after the original setTitle(CharSequence); never changes visibility, size or navigation. */
    public static void afterTitle(View bar){
        if(bar==null||!TOOLBAR.equals(bar.getClass().getName()))return;
        try{
            if(bar.getId()!=id(bar,"main_nav_toolbar")||bar.getId()==View.NO_ID)return;
            if(parent(bar)==null){
                // During inflation the existing toolbar can receive its title before it has a parent.
                // Read the latest native title once after insertion, never replay an obsolete title.
                bar.post(()->refresh(bar));return;
            }
            refresh(bar);
        }catch(Throwable ignored){}
    }
    private static void refresh(View bar){
        State state=null;
        try{
            Object old=bar.getTag(TAG);state=old instanceof State?(State)old:null;
            ViewGroup host=parent(bar);
            CharSequence raw=(CharSequence)bar.getClass().getMethod("getTitle").invoke(bar);
            String tail=suffix(raw==null?"":raw.toString());
            if(host==null||tail.isEmpty()){
                if(state!=null){state.restore();bar.setTag(TAG,null);}
                return;
            }
            // 5.3.3 Toolbar.s is the title TextView, verified from setTitle's own field accesses.
            Field field=bar.getClass().getDeclaredField("s");field.setAccessible(true);
            Object child=field.get(bar);
            if(!(child instanceof TextView)||((TextView)child).getParent()!=bar){
                if(state!=null){state.restore();bar.setTag(TAG,null);}return;
            }
            TextView label=(TextView)child;
            if(state!=null&&(state.host!=host||state.label!=label)){
                state.restore();bar.setTag(TAG,null);state=null;
            }
            if(state==null){state=new State(bar,host,label);bar.setTag(TAG,state);}
            state.raw=raw;
            state.apply(tail);
        }catch(Throwable t){
            if(state!=null)try{state.restore();bar.setTag(TAG,null);}catch(Throwable ignored){}
            try{CrashLog.note("Stage105 brand "+t.getClass().getSimpleName());}catch(Throwable ignored){}
        }
    }
    private static final class State {
        final View bar,host;
        final TextView label;
        final Drawable nativeBar,nativeHost;
        final int[] barPadding,hostPadding;
        final ColorStateList nativeBarTint,nativeHostTint;
        Drawable capsule,hostSurface;
        int[] brandedPadding;
        CharSequence raw;
        String decorated;
        State(View bar,ViewGroup host,TextView label){
            this.bar=bar;this.host=host;this.label=label;
            nativeBar=bar.getBackground();nativeHost=host.getBackground();
            barPadding=padding(bar);hostPadding=padding(host);
            nativeBarTint=bar.getBackgroundTintList();nativeHostTint=host.getBackgroundTintList();
        }
        void apply(String tail){
            Context c=bar.getContext();
            // Use the same surface and radius policy as the account profile card.
            // An explicit page-color underlay is important: transparent corners can
            // reveal another native rectangular surface with exactly the panel color.
            int surface=Appearance85.color(0xff13252f,Appearance85.PANEL);
            int page=0xff06151e;
            if(!Appearance85.identityActive()){
                int id=c.getResources().getIdentifier("backgroundTint","color",c.getPackageName());
                if(id!=0)page=c.getResources().getColor(id);
            }
            page=Appearance85.color(page,Appearance85.BG)|0xff000000;
            int accent=Theme87.readable(Appearance85.accent(0xffc4161c),surface);
            int side=dp(bar,SIDE106), vertical=dp(bar,VERTICAL106);
            capsule=new CardBackground106(page,surface,side,vertical,dp(bar,Appearance85.radius(RADIUS106)));
            hostSurface=new ColorDrawable(page);
            // Keep the native content inside the new visual card; preserve the
            // original vertical padding, height, scrolling, logo and callbacks.
            brandedPadding=new int[]{barPadding[0]+side,barPadding[1],barPadding[2]+side,barPadding[3]};
            WidgetBackground.set(host,hostSurface,hostPadding,null);
            WidgetBackground.set(bar,capsule,brandedPadding,null);
            SpannableStringBuilder title=new SpannableStringBuilder(raw);
            int start=title.length();title.append(tail);
            title.setSpan(new ForegroundColorSpan(accent),start+1,title.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            decorated=title.toString();
            // Only the displayed TextView receives the suffix. Toolbar.getTitle(), action
            // bar, original logo, title foreground, menu and content descriptions stay native.
            label.setText(title);
        }
        void restore(){
            if(bar.getBackground()==capsule)WidgetBackground.set(bar,nativeBar,barPadding,nativeBarTint);
            else if(brandedPadding!=null&&Arrays.equals(padding(bar),brandedPadding))padding(bar,barPadding);
            if(host.getBackground()==hostSurface)WidgetBackground.set(host,nativeHost,hostPadding,nativeHostTint);
            if(decorated!=null&&decorated.contentEquals(label.getText()))label.setText(raw);
        }
    }
    /** Draw the gutter and all four rounded corners, not a transparent inset. */
    private static final class CardBackground106 extends Drawable {
        final int page,surface,side,vertical,radius;
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        int alpha=255;
        CardBackground106(int page,int surface,int side,int vertical,int radius){
            this.page=page;this.surface=surface;this.side=side;this.vertical=vertical;this.radius=radius;
        }
        @Override public void draw(Canvas c){
            Rect b=getBounds();
            paint.setColor(page);paint.setAlpha(alpha);c.drawRect(b.left,b.top,b.right,b.bottom,paint);
            float x=b.left+side,y=b.top+vertical,r=b.right-side,d=b.bottom-vertical;
            if(r<=x||d<=y)return;
            float corner=Math.min(radius,Math.min(r-x,d-y)/2f);
            paint.setColor(surface);paint.setAlpha(alpha);c.drawRoundRect(x,y,r,d,corner,corner,paint);
        }
        @Override public void setAlpha(int value){alpha=value;invalidateSelf();}
        @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
        @Override public int getOpacity(){return alpha==255?PixelFormat.OPAQUE:PixelFormat.TRANSLUCENT;}
    }
    private static final class WidgetBackground {
        static void set(View view,Drawable background,int[] old,ColorStateList tint){
            view.setBackground(background);view.setBackgroundTintList(tint);padding(view,old);
        }
    }
}
