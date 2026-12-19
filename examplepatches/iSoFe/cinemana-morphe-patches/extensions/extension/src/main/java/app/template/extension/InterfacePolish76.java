package app.template.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

/** Presentation only. Never changes visibility, native listeners, values or loading state. */
public final class InterfacePolish76 {
    private InterfacePolish76() {}
    private static int dp(View v,float n) {
        return Math.round(n*v.getResources().getDisplayMetrics().density);
    }
    private static View find(View v,String name) {
        int id=v.getResources().getIdentifier(name,"id",v.getContext().getPackageName());
        return id==0?null:v.findViewById(id);
    }
    private static final class Palette {
        final int panel,ink,muted;
        Palette(View v) {
            int c=0;
            int id=v.getResources().getIdentifier("primaryTextColor","color",v.getContext().getPackageName());
            if(id!=0)c=v.getResources().getColor(id,v.getContext().getTheme());
            boolean dark=c==0?(v.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)!=Configuration.UI_MODE_NIGHT_NO
                :Color.red(c)+Color.green(c)+Color.blue(c)>384;
            panel=Appearance85.color(dark?0xff13252f:0xffffffff,Appearance85.PANEL);
            ink=Appearance85.color(dark?0xffeef2f5:0xff182830,Appearance85.INK);
            muted=Appearance85.color(dark?0xff9aadb9:0xff647783,Appearance85.MUTED);
        }
    }
    private static void text(View root,String name,int color,float size) {
        View v=find(root,name);
        if(v instanceof TextView) {
            TextView t=(TextView)v;
            t.setTextColor(color);
            t.setTextSize(size);
        }
    }
    private static void round(View view,float radius) {
        if(view==null || !view.getClass().getName().equals("com.google.android.material.button.MaterialButton"))return;
        try {
            view.getClass().getMethod("setCornerRadius",int.class).invoke(view,dp(view,radius));
        } catch(ReflectiveOperationException ignored) {
            // Original button remains if the native method was obfuscated.
        }
    }
    public static void page(View root) {
        if(root==null)return;
        try {
            root.post(()->{
                try {
                    if(!root.isAttachedToWindow())return;
                    Palette p=new Palette(root);
                    if(find(root,"filter_root_linear_layout")!=null) {
                        filter(root,p);
                        return;
                    }
                    int kind=find(root,"notifications_recycler")!=null?0:
                        find(root,"subscriptions_recycler")!=null?1:
                        find(root,"user_list_videos_layout")!=null?2:-1;
                    if(kind<0)return;
                    View image=find(root,kind==0?"empty_notifications_img":"empty_list_img");
                    if(image instanceof ImageView) {
                        // Original view, size, accessibility, position and visibility stay intact.
                        ((ImageView)image).setImageDrawable(new Symbol(kind,p.muted,dp(image,60),dp(image,64)));
                    }
                    text(root,kind==0?"nothing_to_show_txt":"list_empty_nothing_to_show_txt",p.ink,17);
                    if(kind==1)text(root,"list_empty_hint_txt",p.muted,14);
                    text(root,"status_error_text",p.ink,16);
                    text(root,"status_error_text_secondary",p.muted,14);
                    round(find(root,"status_retry_button"),12);
                }catch(Throwable error){CrashLog.note("UI76 page: "+error.getClass().getSimpleName());}
            });
        }catch(Throwable error){CrashLog.note("UI76 schedule: "+error.getClass().getSimpleName());}
    }
    private static void filter(View root,Palette p) {
        // Native NumberPickers, spinner, slider, edit field, clear/apply retain their
        // existing layout, drawables, actions and state. Only headings and radius change.
        View title=find(root,"textView12");
        if(title instanceof TextView)((TextView)title).setTextColor(p.ink);
        for(String name:new String[]{"filter_year_txt","filter_category_txt","filter_rating_txt","filter_staff_txt"})
            text(root,name,p.ink,16);
        text(root,"filter_year_to_txt",p.muted,14);
        // Find only the native apply button in this exact filter root. No listener changes.
        View v=find(root,"filter_root_linear_layout");
        if(v!=null)roundFilterButtons(v);
    }
    private static void roundFilterButtons(View v) {
        round(v,12);
        if(v instanceof android.view.ViewGroup) {
            android.view.ViewGroup group=(android.view.ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++)roundFilterButtons(group.getChildAt(i));
        }
    }
    public static void toolbar(Activity activity) {
        try {
            if(activity==null || activity.isFinishing())return;
            View root=activity.getWindow().getDecorView();
            View toolbar=find(root,"settings_toolbar");
            if(toolbar==null || !toolbar.getClass().getName().equals("androidx.appcompat.widget.Toolbar"))return;
            Palette p=new Palette(toolbar);
            toolbar.getClass().getMethod("setTitleTextColor",int.class).invoke(toolbar,p.ink);
            toolbar.getClass().getMethod("setSubtitleTextColor",int.class).invoke(toolbar,p.muted);
            toolbar.setBackgroundColor(p.panel);
            toolbar.setElevation(0);
            View appbar=find(root,"settings_app_bar");
            if(appbar!=null)appbar.setElevation(0);
            // Match navigation icon contrast, never replace the original icon or its listener.
            Object nav=toolbar.getClass().getMethod("getNavigationIcon").invoke(toolbar);
            if(nav instanceof Drawable) {
                Drawable icon=((Drawable)nav).mutate();
                icon.setTint(p.ink);
            }
        }catch(Throwable error){CrashLog.note("UI76 toolbar: "+error.getClass().getSimpleName());}
    }
    public static void dialog(Dialog dialog) {
        try {
            if(dialog==null || !dialog.isShowing())return;
            Window window=dialog.getWindow();
            if(window==null)return;
            View decor=window.getDecorView();
            Palette p=new Palette(decor);
            Drawable old=decor.getBackground();
            Rect pad=new Rect();
            if(old!=null)old.getPadding(pad);
            GradientDrawable surface=new GradientDrawable();
            surface.setColor(p.panel);
            surface.setCornerRadius(dp(decor,18));
            window.setBackgroundDrawable(new InsetDrawable(surface,pad.left,pad.top,pad.right,pad.bottom));
            // Keep native title/message, positive/negative buttons, touch events, cancel and dismiss.
        }catch(Throwable error){CrashLog.note("UI76 dialog: "+error.getClass().getSimpleName());}
    }
    private static final class Symbol extends Drawable {
        private final int kind,width,height;
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        Symbol(int kind,int color,int width,int height) {
            this.kind=kind;this.width=width;this.height=height;paint.setColor(color);paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.65f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
        }
        @Override public void draw(Canvas c) {
            Rect b=getBounds();
            float scale=Math.min(b.width(),b.height())/32f;
            if(scale<=0)return;
            int save=c.save();
            c.translate(b.exactCenterX()-16*scale,b.exactCenterY()-16*scale);c.scale(scale,scale);
            Path path=new Path();
            if(kind==0) {
                path.moveTo(6,22);path.cubicTo(10,19,9,17,9,12);path.cubicTo(9,3,23,3,23,12);
                path.cubicTo(23,17,22,19,26,22);path.close();c.drawPath(path,paint);
                c.drawArc(13,22,19,27,0,180,false,paint);
            } else if(kind==1) {
                c.drawRoundRect(4,7,28,24,3,3,paint);c.drawLine(12,28,20,28,paint);
                c.drawLine(12,3,16,7,paint);c.drawLine(20,3,16,7,paint);
            } else {
                path.moveTo(9,5);path.lineTo(23,5);path.lineTo(23,27);path.lineTo(16,21);
                path.lineTo(9,27);path.close();c.drawPath(path,paint);
            }
            c.restoreToCount(save);
        }
        @Override public void setAlpha(int a){paint.setAlpha(a);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);invalidateSelf();}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        @Override public int getIntrinsicWidth(){return width;}
        @Override public int getIntrinsicHeight(){return height;}
    }
}
