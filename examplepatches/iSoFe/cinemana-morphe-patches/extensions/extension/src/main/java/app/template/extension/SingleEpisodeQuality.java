package app.template.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Stage 52: shared manual movie/episode chooser, never the native transfer. */
public final class SingleEpisodeQuality {
    private static final String P="com.shabakaty.downloader.";
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static Object bypass;
    private static Menu current;
    private SingleEpisodeQuality(){}

    /** Called after SeasonDownload.autoQuality has declined the exact batch scope.
     * Native IdleDownloadScope builds the chooser BEFORE he0.p invokes the
     * initializer (which assigns scope.u and its selection/cancel callbacks).
     * Defer the presentation until after that initializer returns. */
    public static boolean intercept(Object lambda,Object builder){
        if(lambda==bypass || lambda==null || builder==null)return false;
        try{
            Object scope=field(lambda,"r"), model=field(scope,"w"), owner=field(scope,"x");
            String kind=str(model,"kind");
            if(owner==null)return false;
            Class<?> details=cls(P+"d15"), all=cls(P+"f91");
            boolean movie="1".equals(kind);
            if(movie){
                if(!details.isInstance(owner))return false;
            }else if(!"2".equals(kind)||(!details.isInstance(owner)&&!all.isInstance(owner)))return false;
            Object root=invoke(owner,"getView");
            if(!(root instanceof View)||!((View)root).isAttachedToWindow()||(!tablet((View)root)&&Settings86.directDownloadPreference(((View)root).getContext())<=0))return false;
            List<Option> options=new ArrayList<>();
            Object list=field(model,"qualities");
            if(list instanceof Collection)for(Object q:(Collection<?>)list){
                if(q==null||str(q,"url").isEmpty())continue;
                String label=str(q,"resolution");if(label.isEmpty())label=str(q,"name");
                if(label.trim().isEmpty())continue;
                if(label.matches("[0-9]{3,4}"))label+="p";
                options.add(new Option(label,q));
            }
            if(options.isEmpty())return false;
            return MAIN.post(()->show(lambda,builder,scope,owner,options,movie));
        }catch(Throwable ignored){return false;}
    }

    private static boolean tablet(View v){
        Configuration c=v.getResources().getConfiguration();
        return v.isAttachedToWindow()&&c.smallestScreenWidthDp>=600&&c.orientation==Configuration.ORIENTATION_LANDSCAPE;
    }
    private static final class Option {
        final String label; final Object quality;
        Option(String text,Object value){label=text;quality=value;}
    }

    private static void show(Object lambda,Object builder,Object scope,Object owner,List<Option> options,boolean movie){
        Object rootValue=null;
        try{
            rootValue=invoke(owner,"getView");
            if(!(rootValue instanceof View)||!((View)rootValue).isAttachedToWindow()){cancel(scope);return;}
            Object raw=field(scope,"u");
            if(!(raw instanceof View)){fallback(lambda,builder,scope);return;}
            View anchor=(View)raw;
            int wanted=anchor.getResources().getIdentifier(movie?"video_info_download":"episode_download","id",anchor.getContext().getPackageName());
            // Only the genuine movie hero arrow or individual episode arrow.
            // The TV hero/season button and unrelated native menus remain untouched.
            if(wanted==0||anchor.getId()!=wanted||!anchor.isAttachedToWindow()||!anchor.isShown()
                    ||anchor.getWidth()<=0||anchor.getHeight()<=0){
                fallback(lambda,builder,scope);return;
            }
            int preferred=Settings86.directDownloadPreference(anchor.getContext());
            Option direct=DirectQuality100.unique(options,preferred,q->SeasonDownloadPolicy.height(str(q.quality,"resolution"),str(q.quality,"name")));
            if(direct!=null&&VisibleWork96.visible(anchor)
                    &&str(field(scope,"w"),"nb").equals(invoke(anchor,"getExternalId"))){
                if(current!=null)current.dismiss();
                try{selectNative(scope,anchor.getContext(),direct);}catch(Throwable ignored){}
                return;
            }
            if(!tablet((View)rootValue)){fallback(lambda,builder,scope);return;}
            // The movie arrow sits in DetailsContent's 48dp circle; anchor to
            // that entire visible control rather than the inner 26dp icon.
            if(movie&&anchor.getParent() instanceof View){
                View circle=(View)anchor.getParent();
                if(SeasonDownload.CIRCLE_TAG.equals(circle.getTag())&&circle.isAttachedToWindow()
                        &&circle.isShown()&&circle.getWidth()>0&&circle.getHeight()>0)anchor=circle;
            }
            if(current!=null)current.dismiss();
            Menu next=new Menu(anchor,scope,options);
            next.show();
            current=next;
            DebugLog.log(anchor.getContext(),"DownloadQuality52: compact menu "+options.size()+" actual qualities");
        }catch(Throwable e){
            if(rootValue instanceof View)DebugLog.log(((View)rootValue).getContext(),"DownloadQuality52: original fallback "+e.getClass().getSimpleName());
            fallback(lambda,builder,scope);
        }
    }

    private static final class Menu {
        final View anchor;final Object scope;final List<Option> options;final Context context;
        PopupWindow popup;boolean handled;
        Menu(View a,Object s,List<Option> q){anchor=a;scope=s;options=q;context=a.getContext();}
        void show(){
            LinearLayout list=new LinearLayout(context);list.setOrientation(LinearLayout.VERTICAL);
            list.setPadding(0,dp(context,5),0,dp(context,5));
            GradientDrawable background=new GradientDrawable();
            background.setColor(Appearance85.color(0xFF14252F,Appearance85.PANEL));background.setCornerRadius(dp(context,14));
            background.setStroke(dp(context,1),Appearance85.color(0x22FFFFFF,Appearance85.LINE));
            list.setBackground(background);
            int rowHeight=dp(context,42),width=dp(context,104);
            int preferred=Settings86.downloadPreference(context);
            for(Option q:options){
                TextView row=new TextView(context);
                int h=SeasonDownloadPolicy.height(str(q.quality,"resolution"),str(q.quality,"name"));
                boolean suggested=preferred>0&&preferred==h;
                row.setText(q.label+(suggested?"  ✓":""));row.setGravity(Gravity.CENTER);row.setTextColor(Appearance85.color(Color.WHITE,Appearance85.INK));
                if(suggested)row.setTextColor(Appearance85.accent(0xff82c8f2));
                row.setTextSize(14);row.setSingleLine(true);row.setPadding(dp(context,7),0,dp(context,7),0);
                row.setOnClickListener(v->select(q));list.addView(row,new LinearLayout.LayoutParams(-1,rowHeight));
            }
            ScrollView scroll=new ScrollView(context);scroll.setVerticalScrollBarEnabled(false);scroll.addView(list);
            Rect frame=new Rect();anchor.getWindowVisibleDisplayFrame(frame);
            int[] position=new int[2];anchor.getLocationOnScreen(position);
            int availableAbove=position[1]-frame.top-dp(context,8),availableBelow=frame.bottom-position[1]-anchor.getHeight()-dp(context,8);
            int wantedHeight=options.size()*rowHeight+dp(context,10);
            boolean above=availableAbove>=wantedHeight||availableAbove>=availableBelow;
            int space=above?availableAbove:availableBelow;
            if(space<rowHeight+dp(context,10))throw new IllegalStateException("no anchor space");
            int height=Math.min(wantedHeight,space);
            popup=new PopupWindow(scroll,width,height,true);
            popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            popup.setOutsideTouchable(true);popup.setElevation(dp(context,8));
            popup.setOnDismissListener(()->{
                if(current==this)current=null;
                if(!handled){handled=true;cancel(scope);}
            });
            // Center above the tapped arrow. Android clamps horizontal positioning to its window.
            popup.showAsDropDown(anchor,(anchor.getWidth()-width)/2,
                above?-anchor.getHeight()-height-dp(context,7):dp(context,7),Gravity.LEFT);
            if(!popup.isShowing())throw new IllegalStateException("popup not showing");
        }
        void select(Option option){
            if(handled)return;handled=true;
            popup.dismiss();
            selectNative(scope,context,option);
        }
        void dismiss(){if(popup!=null)popup.dismiss();}
    }

    private static void selectNative(Object scope,Context context,Option option){
            try{
                // wx1.a(Quality) is the very same handler used by the original sheet:
                // it updates the native button, sets wantedQuality, and requests the transfer.
                invoke(construct(P+"wx1",scope),"a",option.quality);
                Settings86.rememberDownload(context,SeasonDownloadPolicy.height(str(option.quality,"resolution"),str(option.quality,"name")));
                DebugLog.log(context,"DownloadQuality52: original download selected "+option.label);
            }catch(Throwable e){
                // Native callback may have submitted before throwing: never replay it.
                Toast.makeText(context,"تعذر تأكيد بدء التنزيل",Toast.LENGTH_SHORT).show();
                DebugLog.log(context,"DownloadQuality52: native choice "+e.getClass().getSimpleName());
            }
    }

    /** Replay the actual original builder only if the compact presentation is unavailable.
     * The identity guard avoids recursing through our own hook. */
    private static void fallback(Object lambda,Object builder,Object scope){
        Object prior=bypass;bypass=lambda;
        try{invoke(lambda,"invoke",builder);}
        catch(Throwable e){cancel(scope);}
        finally{bypass=prior;}
    }
    private static void cancel(Object scope){
        try{invoke(construct(P+"xx1",scope),"b");}catch(Throwable ignored){}
    }
    private static int dp(Context c,int n){return Math.round(c.getResources().getDisplayMetrics().density*n);}
    private static Class<?> cls(String n)throws Exception{return Class.forName(n,false,SingleEpisodeQuality.class.getClassLoader());}
    private static Object field(Object o,String name){
        if(o==null)return null;
        for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{
            Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);
        }catch(NoSuchFieldException ignored){}catch(Throwable e){return null;}
        return null;
    }
    private static String str(Object o,String n){Object v=field(o,n);return v==null?"":String.valueOf(v);}
    private static boolean matches(Class<?>[] p,Object[] a){
        if(p.length!=a.length)return false;
        for(int i=0;i<p.length;i++)if(a[i]==null?p[i].isPrimitive():!p[i].isInstance(a[i]))return false;
        return true;
    }
    private static Object construct(String n,Object...args)throws Exception{
        for(Constructor<?> c:cls(n).getDeclaredConstructors())if(matches(c.getParameterTypes(),args)){
            c.setAccessible(true);return c.newInstance(args);
        }
        throw new NoSuchMethodException(n);
    }
    private static Object invoke(Object o,String n,Object...args)throws Exception{
        if(o==null)throw new IllegalStateException(n);
        for(Method m:o.getClass().getMethods())if(m.getName().equals(n)&&matches(m.getParameterTypes(),args)){
            m.setAccessible(true);return m.invoke(o,args);
        }
        for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())for(Method m:c.getDeclaredMethods())if(m.getName().equals(n)&&matches(m.getParameterTypes(),args)){
            m.setAccessible(true);return m.invoke(o,args);
        }
        throw new NoSuchMethodException(n);
    }
}
