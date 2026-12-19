package app.template.extension;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Build;
import android.view.View;
import android.view.Gravity;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.NumberPicker;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Stage77: exact native surfaces only. No model, callbacks, adapters or data changed. */
public final class InterfacePolish77 {
    private static final int FILTER_TAG=0x7e770001;
    private static final Set<Object> DETAIL_SHEETS=Collections.newSetFromMap(new WeakHashMap<>());
    private InterfacePolish77(){}
    private static int dp(View v,float n){return Math.round(n*v.getResources().getDisplayMetrics().density);}
    private static int sp(View v,float n){return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,n,v.getResources().getDisplayMetrics()));}
    private static View find(View v,String name){
        int id=v.getResources().getIdentifier(name,"id",v.getContext().getPackageName());
        return id==0?null:v.findViewById(id);
    }
    private static boolean id(View v,String name){
        int id=v.getResources().getIdentifier(name,"id",v.getContext().getPackageName());
        return id!=0 && v.getId()==id;
    }
    private static final class Palette {
        final int bg,panel,ink,muted,line,accent;
        Palette(View v){
            int color=0;
            int rid=v.getResources().getIdentifier("primaryTextColor","color",v.getContext().getPackageName());
            if(rid!=0)color=v.getResources().getColor(rid,v.getContext().getTheme());
            boolean dark=color==0?(v.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)!=Configuration.UI_MODE_NIGHT_NO:
                Color.red(color)+Color.green(color)+Color.blue(color)>384;
            bg=Appearance85.color(dark?0xff07151d:0xfff1f4f6,Appearance85.BG);panel=Appearance85.color(dark?0xff13252f:0xffffffff,Appearance85.PANEL);ink=Appearance85.color(dark?0xffeef2f5:0xff182830,Appearance85.INK);
            muted=Appearance85.color(dark?0xff9aadb9:0xff647783,Appearance85.MUTED);line=Appearance85.color(dark?0xff273a45:0xffe1e7ea,Appearance85.LINE);accent=Appearance85.accent(dark?0xff7ac5f3:0xff216da2);
        }
    }
    private static GradientDrawable surface(View v,int color,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(v,Appearance85.radius(radius)));return d;
    }
    private static GradientDrawable topSurface(View v,int color,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);float r=dp(v,radius);
        d.setCornerRadii(new float[]{r,r,r,r,0,0,0,0});return d;
    }
    private static void background(View v,Drawable b){
        int l=v.getPaddingStart(),t=v.getPaddingTop(),r=v.getPaddingEnd(),bottom=v.getPaddingBottom();
        v.setBackground(b);v.setPaddingRelative(l,t,r,bottom);
    }
    public static void markSheet(Object sheet){try{if(sheet!=null)DETAIL_SHEETS.add(sheet);}catch(Throwable ignored){}}
    private static void note(String s){CrashLog.note("UI77b "+s);}
    private static void whenAttached(View root,Runnable task){
        if(root.isAttachedToWindow()){root.post(task);return;}
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            @Override public void onViewAttachedToWindow(View v){
                v.removeOnAttachStateChangeListener(this);v.post(task);
            }
            @Override public void onViewDetachedFromWindow(View v){}
        });
    }
    public static void page(Object owner,View root){
        try{
            Diagnostic78.note("UI77_HOOK","page="+(owner==null?"null":owner.getClass().getSimpleName())+" root="+(root==null?"null":root.getClass().getSimpleName()));
        }catch(Throwable ignored){}
        if(root==null||owner==null)return;
        try{
            String name=owner.getClass().getName();
            final boolean sheet=name.equals("com.shabakaty.downloader.on");
            final boolean searchFilter=name.equals("com.shabakaty.downloader.u4");
            if(sheet&&!DETAIL_SHEETS.remove(owner))return;
            final String shortName=name.substring(name.lastIndexOf('.')+1);
            note("hook page="+shortName+" attached="+root.isAttachedToWindow());
            whenAttached(root,()->{
                try{
                    if(!root.isAttachedToWindow()){note("page detached "+shortName);return;}
                    Palette p=new Palette(root);
                    if(name.equals("com.shabakaty.downloader.yy3"))NativeAccent89.tabs(root);
                    if(sheet){sheet(root,p);return;}
                    if(searchFilter){
                        View filterRoot=id(root,"filter_root_linear_layout")?root:find(root,"filter_root_linear_layout");
                        if(filterRoot==null)note("filter fallback: root missing");
                        else filter(filterRoot,p);
                    }
                    View progress=find(root,"status_progress_bar");
                    if(progress instanceof ProgressBar){
                        ((ProgressBar)progress).setIndeterminateTintList(ColorStateList.valueOf(p.accent));
                        note("progress styled page="+shortName);
                    }else note("progress not present page="+shortName);
                }catch(Throwable e){note("page error "+shortName+" "+e.getClass().getSimpleName());}
            });
        }catch(Throwable e){note("hook error "+e.getClass().getSimpleName());}
    }
    private static void sheet(View root,Palette p){
        if(!id(root,"bottom_list_root_linear_layout")||find(root,"recycler_bottom_lists")==null){note("detail sheet fallback root");return;}
        View handle=find(root,"bottom_sheet_handle_view");
        if(handle==null){note("detail sheet fallback handle");return;}
        // Original sheet shape/background and handle only. Native drag, adapters,
        // selection, click targets and bottom sheet behavior remain untouched.
        background(root,topSurface(root,p.panel,20));
        background(handle,surface(handle,p.muted,4));
        note("detail sheet styled");
        if(root instanceof ViewGroup){
            ViewGroup g=(ViewGroup)root;
            if(g.getChildCount()==3&&g.getChildAt(1) instanceof TextView)
                ((TextView)g.getChildAt(1)).setTextColor(p.ink);
        }
    }
    public static void popup(PopupWindow window,View anchor){
        try{
            if(window==null||anchor==null||!id(anchor,"filter_category_spinner")||
                !anchor.getClass().getName().equals("com.skydoves.powerspinner.PowerSpinnerView"))return;
            View content=window.getContentView();
            if(content==null){note("category popup fallback: content missing");return;}
            if(!id(content,"body")){content=find(content,"body");if(content==null){note("category popup fallback: body missing");return;}}
            Palette p=new Palette(anchor);
            // Retain window focus, dismiss/selection/outside-touch, size and positioning.
            background(content,surface(content,p.panel,14));
            content.setClipToOutline(true);
            Drawable old=window.getBackground();Rect padding=new Rect();if(old!=null)old.getPadding(padding);
            if(old!=null)window.setBackgroundDrawable(new InsetDrawable(surface(content,p.panel,14),padding.left,padding.top,padding.right,padding.bottom));
            note("category popup styled");
        }catch(Throwable e){CrashLog.note("UI77 popup: "+e.getClass().getSimpleName());}
    }
    public static void dialog(Dialog dialog){
        try{
            if(dialog==null||!dialog.isShowing())return;
            Window w=dialog.getWindow();if(w==null)return;View decor=w.getDecorView();
            Palette p=new Palette(decor);Drawable old=decor.getBackground();Rect pad=new Rect();if(old!=null)old.getPadding(pad);
            w.setBackgroundDrawable(new InsetDrawable(surface(decor,p.panel,18),pad.left,pad.top,pad.right,pad.bottom));
            NativeDialogChrome88.style(dialog,p.ink,p.muted,p.accent);
            note("native dialog styled");
        }catch(Throwable e){CrashLog.note("UI77 dialog: "+e.getClass().getSimpleName());}
    }
    @SuppressWarnings("deprecation")
    public static void toast(Toast toast){
        // Modern Android text toasts are system-managed. Never replace them with
        // custom overlays, request permissions, or interfere with delivery.
        if(toast==null||Build.VERSION.SDK_INT>=30)return;
        try{
            boolean allowed=false;
            for(StackTraceElement caller:Thread.currentThread().getStackTrace()){
                String s=caller.getClassName();
                if(s.startsWith("com.shabakaty.downloader.")){
                    String n=s.substring("com.shabakaty.downloader.".length());
                    if(n.equals("b34")||n.equals("e21")||n.equals("fb1")||n.equals("jb")||
                        n.equals("jg3")||n.equals("k13")||n.equals("tf4")||n.equals("vg4")||
                        n.equals("yy3")||n.equals("u4")||n.equals("d15")){allowed=true;break;}
                }
            }
            if(!allowed)return;
            View v=toast.getView();if(v==null)return;View msg=v.findViewById(android.R.id.message);
            if(!(msg instanceof TextView))return;
            Palette p=new Palette(v);
            background(v,surface(v,p.panel,14));
            ((TextView)msg).setTextColor(p.ink);
        }catch(Throwable ignored){}
    }

    private static void filter(View root,Palette p)throws Exception{
        if(root.getTag(FILTER_TAG)!=null)return;
        View scroll=find(root,"filter_root_scroll");
        if(!(scroll instanceof ViewGroup)||((ViewGroup)scroll).getChildCount()!=1){note("filter fallback: scroll structure");return;}
        View content=((ViewGroup)scroll).getChildAt(0);
        if(!(content instanceof ViewGroup)||!content.getClass().getName().equals("androidx.constraintlayout.widget.ConstraintLayout")){note("filter fallback: content class");return;}
        ViewGroup g=(ViewGroup)content;
        String[] names={"filter_year_txt","filter_first_year_picker","filter_year_to_txt","filter_second_year_picker",
            "filter_category_txt","filter_category_spinner","filter_rating_txt","filter_rating_slider","filter_staff_txt","textInputEditText"};
        if(g.getChildCount()!=11){note("filter fallback: child count="+g.getChildCount());return;}
        View[] children=new View[11];
        for(int i=0;i<names.length;i++){children[i]=find(g,names[i]);if(children[i]==null||children[i].getParent()!=g){note("filter fallback: missing "+names[i]);return;}}
        children[10]=g.getChildAt(10);
        if(!children[10].getClass().getName().equals("com.google.android.material.button.MaterialButton")||
            !(children[1] instanceof NumberPicker)||!(children[3] instanceof NumberPicker)||
            !children[5].getClass().getName().equals("com.skydoves.powerspinner.PowerSpinnerView")||
            !children[7].getClass().getName().equals("com.google.android.material.slider.Slider")||
            !(children[9] instanceof android.widget.EditText)){note("filter fallback: native control type");return;}
        if(new java.util.HashSet<>(java.util.Arrays.asList(children)).size()!=11){note("filter fallback: duplicate control");return;}
        note("filter structure verified");
        FilterState state=new FilterState(root,scroll,g,children,p);
        root.setTag(FILTER_TAG,state);
        scroll.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->state.update());
        root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->state.update());
        root.getViewTreeObserver().addOnGlobalLayoutListener(state.initialLayout);
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            @Override public void onViewAttachedToWindow(View v){
                if(state.applied&&v.getViewTreeObserver().isAlive())v.getViewTreeObserver().addOnPreDrawListener(state.ratingDraw);
                state.update();
            }
            @Override public void onViewDetachedFromWindow(View v){
                state.stopInitial();
                if(v.getViewTreeObserver().isAlive())v.getViewTreeObserver().removeOnPreDrawListener(state.ratingDraw);
            }
        });
        state.update();
    }
    private static final class FilterState {
        final View root,scroll;final ViewGroup group;final View[] v;
        final ViewGroup.LayoutParams[] original=new ViewGroup.LayoutParams[11];
        final Drawable oldBackground;final int oldMinHeight,oldPaddingL,oldPaddingT,oldPaddingR,oldPaddingB;
        final Drawable[][] oldIcons=new Drawable[4][];final int[] oldIconPadding=new int[4];
        final int[] labelIndices={0,4,6,8};
        final Palette p;final Constructor<?> ctor;final Field top,start;
        int lastW=-1,lastH=-1,lastDir=-1;float lastFont=-1;boolean applied=false,failed=false;
        final FilterStyle79 style;Panels panels;float lastRating=Float.NaN;
        final java.lang.reflect.Method ratingGetter;
        final android.view.ViewTreeObserver.OnPreDrawListener ratingDraw;
        private boolean updateRating(){
            if(applied&&panels!=null&&ratingGetter!=null){
                try{float number=((Number)ratingGetter.invoke(v[7])).floatValue();
                    if(Float.compare(number,lastRating)!=0){lastRating=number;panels.value=number;group.invalidate();}
                }catch(Throwable ignored){}
            }
            return true;
        }
        String lastReport="";
        View sheet;int originalSheetWidth;boolean widened=false;
        final android.view.ViewTreeObserver.OnGlobalLayoutListener initialLayout=()->update();
        void report(String message){
            if(!message.equals(lastReport)){lastReport=message;note(message);}
        }
        void stopInitial(){
            if(root.getViewTreeObserver().isAlive())root.getViewTreeObserver().removeOnGlobalLayoutListener(initialLayout);
        }
        void restoreSheet(){
            if(!widened||sheet==null)return;
            ViewGroup.LayoutParams lp=sheet.getLayoutParams();
            if(lp!=null){lp.width=originalSheetWidth;sheet.setLayoutParams(lp);}
            widened=false;
        }
        // Only the filter's exact native bottom-sheet frame, never a shared theme
        // or other sheet. Use actual coordinator width when it is wider than sheet.
        boolean widenIfNeeded(){
            if(!(root.getParent() instanceof View))return false;
            View parent=(View)root.getParent();
            if(!id(parent,"design_bottom_sheet")||!(parent.getParent() instanceof ViewGroup))return false;
            ViewGroup coordinator=(ViewGroup)parent.getParent();
            if(!id(coordinator,"coordinator"))return false;
            ViewGroup.LayoutParams lp=parent.getLayoutParams();
            if(!(lp instanceof ViewGroup.MarginLayoutParams))return false;
            ViewGroup.MarginLayoutParams m=(ViewGroup.MarginLayoutParams)lp;
            int available=coordinator.getWidth()-coordinator.getPaddingLeft()-coordinator.getPaddingRight()-m.leftMargin-m.rightMargin;
            if(available<dp(root,720)||parent.getWidth()<=0||available-parent.getWidth()<dp(root,32))return false;
            if(widened&&m.width==available)return false;
            if(!widened){sheet=parent;originalSheetWidth=m.width;widened=true;}
            m.width=available;parent.setLayoutParams(m);
            report("filter widen sheet to "+Math.round(available/root.getResources().getDisplayMetrics().density)+"dp");
            return true;
        }
        FilterState(View root,View scroll,ViewGroup g,View[] views,Palette p)throws Exception{
            this.root=root;this.scroll=scroll;group=g;v=views;this.p=p;
            style=new FilterStyle79(root,v,p);
            java.lang.reflect.Method getter=null;
            try{getter=v[7].getClass().getMethod("getValue");}catch(Throwable ignored){}
            ratingGetter=getter;ratingDraw=this::updateRating;
            oldBackground=g.getBackground();oldMinHeight=g.getMinimumHeight();
            oldPaddingL=g.getPaddingStart();oldPaddingT=g.getPaddingTop();oldPaddingR=g.getPaddingEnd();oldPaddingB=g.getPaddingBottom();
            Class<?> type=v[0].getLayoutParams().getClass();
            if(!type.getName().equals("androidx.constraintlayout.widget.ConstraintLayout$a"))throw new IllegalStateException("constraint type");
            ctor=type.getConstructor(int.class,int.class);top=type.getField("h");start=type.getField("s");
            Field below=type.getField("i");
            for(int i=0;i<v.length;i++){
                original[i]=v[i].getLayoutParams();
                if(original[i].getClass()!=type)throw new IllegalStateException("constraint params");
            }
            if(top.getInt(original[0])!=0||start.getInt(original[0])!=0||
                below.getInt(original[1])!=v[0].getId()||below.getInt(original[5])!=v[4].getId()||
                below.getInt(original[7])!=v[6].getId()||below.getInt(original[9])!=v[8].getId())
                throw new IllegalStateException("original filter anchors");
            for(int i=0;i<4;i++){
                TextView label=(TextView)v[labelIndices[i]];
                oldIcons[i]=label.getCompoundDrawablesRelative();oldIconPadding[i]=label.getCompoundDrawablePadding();
            }
        }
        ViewGroup.MarginLayoutParams params(int w,int h,int x,int y)throws Exception{
            ViewGroup.MarginLayoutParams lp=(ViewGroup.MarginLayoutParams)ctor.newInstance(w,h);
            top.setInt(lp,0);start.setInt(lp,0);lp.setMarginStart(x);lp.topMargin=y;return lp;
        }
        void restore(){
            if(!applied)return;
            if(root.getViewTreeObserver().isAlive())root.getViewTreeObserver().removeOnPreDrawListener(ratingDraw);
            panels=null;lastRating=Float.NaN;style.restore();
            for(int i=0;i<v.length;i++)v[i].setLayoutParams(original[i]);
            group.setMinimumHeight(oldMinHeight);group.setBackground(oldBackground);
            group.setPaddingRelative(oldPaddingL,oldPaddingT,oldPaddingR,oldPaddingB);
            for(int i=0;i<4;i++){
                TextView label=(TextView)v[labelIndices[i]];Drawable[] d=oldIcons[i];
                label.setCompoundDrawablesRelative(d[0],d[1],d[2],d[3]);label.setCompoundDrawablePadding(oldIconPadding[i]);
            }
            applied=false;lastW=lastH=lastDir=-1;lastFont=-1;
        }
        void update(){
            if(failed||!root.isAttachedToWindow())return;
            try{
                Configuration c=root.getResources().getConfiguration();int w=scroll.getWidth(),h=scroll.getHeight(),dir=group.getLayoutDirection();
                int wd=Math.round(w/root.getResources().getDisplayMetrics().density);
                int hd=Math.round(h/root.getResources().getDisplayMetrics().density);
                String dims=" config="+c.screenWidthDp+"x"+c.screenHeightDp+
                    " sw="+c.smallestScreenWidthDp+" scroll="+wd+"x"+hd+" font="+c.fontScale+" orientation="+c.orientation;
                // Localized dialog configurations on some tablet ROMs report a
                // smaller smallest-width than the activity. Actual usable width
                // and height are also sufficient evidence; don't depend on SW alone.
                boolean landscape=c.orientation==Configuration.ORIENTATION_LANDSCAPE||
                    (root.getWidth()>root.getHeight()&&wd>=600);
                boolean tablet=c.smallestScreenWidthDp>=600||
                    (c.screenWidthDp>=800&&c.screenHeightDp>=480)||
                    (wd>=800&&hd>=360);
                if(!landscape||!tablet){
                    restore();restoreSheet();if(w>0&&h>0)stopInitial();report("filter native mode (portrait/non-tablet)"+dims);return;
                }
                if(wd<720&&widenIfNeeded())return;
                if(wd<600||h<=0){
                    restore();if(w>0&&h>0)stopInitial();report("filter waiting/compact"+dims);return;
                }
                if(w==lastW&&h==lastH&&dir==lastDir&&Float.compare(lastFont,c.fontScale)==0){stopInitial();return;}
                int edge=dp(root,20),gap=dp(root,16),inside=dp(root,22),y=edge;
                int col1=(int)((w-2*edge-gap)*0.46f),col2=w-2*edge-gap-col1;
                int x1=edge,x2=edge+col1+gap;
                int inner1=col1-2*inside,inner2=col2-2*inside;
                // Follow system sp (including nonlinear scaling on Android 14).
                // Expand the rows and scroll instead of forcing a smaller font.
                int labelH=Math.max(dp(root,36),sp(root,18)+dp(root,16));
                int fieldH=Math.max(dp(root,48),sp(root,17)+dp(root,20));
                // The native MaterialButton has internal insets/padding. Reserve
                // enough actual vertical space for scaled Arabic glyphs and touch.
                int buttonH=Math.max(dp(root,64),sp(root,18)+dp(root,30));
                int rangeH=Math.max(dp(root,18),sp(root,12)+dp(root,4));
                int labelTop=dp(root,12),rowBottom=dp(root,14);
                int minRow=labelTop+labelH+dp(root,12)+fieldH+rangeH+rowBottom;
                int area=Math.max(3*minRow+2*gap,h-buttonH-2*edge-dp(root,14));
                int row=(area-2*gap)/3;area=3*row+2*gap;
                int wheelGap=Math.max(dp(root,36),sp(root,15)*2),wheelW=(inner1-wheelGap)/2;
                // Only reject when actual text/control width cannot fit both columns,
                // not merely because the user's preferred font is large.
                int valueWidth=Math.max(dp(root,54),sp(root,22)*2);
                if(wheelW<sp(root,24)*3||inner2-valueWidth<sp(root,18)*8){
                    restore();restoreSheet();stopInitial();report("UI79 insufficient width for text"+dims);return;
                }
                // Native NumberPicker advances through selector slots based on
                // measured height. Shorten the travel per year by about 30%
                // without changing fling internals, selection or callbacks.
                // Three full font-sized rows still fit at larger font scales.
                int wheelH=Math.max(dp(root,126),Math.max(Math.round(sp(root,24)*3.5f),
                    3*(sp(root,24)+dp(root,8))));
                wheelH=Math.min(wheelH,area-labelH-dp(root,40));
                int wheelY=y+labelTop+labelH+(area-labelTop-labelH-wheelH)/2;
                int row2=y+row+gap,row3=y+2*(row+gap);
                int fieldY=labelTop+labelH+(row-labelTop-labelH-fieldH-rowBottom)/2;
                int sliderY=labelTop+labelH+(row-labelTop-labelH-fieldH-rangeH-rowBottom)/2;
                int buttonY=y+area+dp(root,14);
                ViewGroup.MarginLayoutParams[] next=new ViewGroup.MarginLayoutParams[]{
                    params(inner1,labelH,x1+inside,y+labelTop),
                    params(wheelW,wheelH,x1+inside,wheelY),
                    params(wheelGap,labelH,x1+inside+wheelW,wheelY+(wheelH-labelH)/2),
                    params(wheelW,wheelH,x1+inside+wheelW+wheelGap,wheelY),
                    params(inner2,labelH,x2+inside,y+labelTop),
                    params(inner2,fieldH,x2+inside,y+fieldY),
                    params(inner2-valueWidth,labelH,x2+inside,row2+labelTop),
                    params(inner2,fieldH,x2+inside,row2+sliderY),
                    params(inner2,labelH,x2+inside,row3+labelTop),
                    params(inner2,fieldH,x2+inside,row3+fieldY),
                    params(w-2*edge,buttonH,edge,buttonY)
                };
                // Prevalidate all parameters, then update in place. Preserve IDs,
                // bindings, listeners, selection, focus, scroll and original parents.
                boolean wasApplied=applied;
                applied=true;
                if(!wasApplied||Float.compare(lastFont,c.fontScale)!=0){
                    style.restore();style.apply();lastRating=Float.NaN;
                }
                if(!wasApplied)root.getViewTreeObserver().addOnPreDrawListener(ratingDraw);
                for(int i=0;i<v.length;i++)v[i].setLayoutParams(next[i]);
                group.setMinimumHeight(buttonY+buttonH+edge);
                panels=new Panels(p,w,dir==View.LAYOUT_DIRECTION_RTL,new int[][]{
                    {x1,y,col1,area},{x2,y,col2,row},{x2,row2,col2,row},{x2,row3,col2,row}
                },dp(root,18),Math.max(1,dp(root,1)),sp(root,23),sp(root,12),
                    x2+inside,inner2,row2+labelTop+labelH/2,row2+sliderY+fieldH+rangeH/2,
                    style.rating("getValueFrom"),style.rating("getValueTo"));
                lastRating=Float.NaN;
                group.setBackground(panels);
                group.setPadding(0,0,0,0);
                for(int i=0;i<4;i++){
                    TextView label=(TextView)v[labelIndices[i]];
                    Drawable icon=new Symbol(i,p.muted,dp(root,19));icon.setBounds(0,0,dp(root,19),dp(root,19));
                    label.setCompoundDrawablesRelative(icon,oldIcons[i][1],oldIcons[i][2],oldIcons[i][3]);
                    label.setCompoundDrawablePadding(dp(root,9));
                }
                lastW=w;lastH=h;lastDir=dir;lastFont=c.fontScale;
                final int expectedButtonHeight=buttonH;
                v[10].post(()->{
                    if(!applied||v[10].getHeight()!=expectedButtonHeight||!(v[10] instanceof TextView))return;
                    try{
                        TextView b=(TextView)v[10];
                        Paint.FontMetricsInt m=b.getPaint().getFontMetricsInt();
                        note("UI80 button layout heightPx="+b.getHeight()+" paddingTopPx="+b.getCompoundPaddingTop()+
                            " paddingBottomPx="+b.getCompoundPaddingBottom()+" fontHeightPx="+(m.bottom-m.top));
                    }catch(Throwable ignored){}
                });
                stopInitial();report("UI80 filter split applied"+dims+" rowDp="+Math.round(row/root.getResources().getDisplayMetrics().density)
                    +" buttonDp="+Math.round(buttonH/root.getResources().getDisplayMetrics().density)
                    +" wheelDp="+Math.round(wheelH/root.getResources().getDisplayMetrics().density));
            }catch(Throwable e){try{restore();restoreSheet();stopInitial();}catch(Throwable ignored){}failed=true;note("filter error "+e.getClass().getSimpleName());}
        }
    }
    /** Only visual properties, each saved before mutation. No native listener,
        value, focus, adapter, parent, or resource/configuration is replaced. */
    private static final class FilterStyle79 {
        final View root;final View[] v;final Palette p;
        final java.util.ArrayList<Runnable> undo=new java.util.ArrayList<>();
        int styled;
        FilterStyle79(View root,View[] v,Palette p){this.root=root;this.v=v;this.p=p;}
        void restore(){
            for(int i=undo.size()-1;i>=0;i--)try{undo.get(i).run();}catch(Throwable ignored){}
            undo.clear();styled=0;
        }
        void text(View view,float size,int color,boolean bold,boolean center){
            if(!(view instanceof TextView))return;
            try{
                TextView t=(TextView)view;float oldSize=t.getTextSize();ColorStateList old=t.getTextColors();
                Typeface face=t.getTypeface();int gravity=t.getGravity();
                undo.add(()->{t.setTextSize(TypedValue.COMPLEX_UNIT_PX,oldSize);t.setTextColor(old);t.setTypeface(face);t.setGravity(gravity);});
                t.setTextSize(size);t.setTextColor(color);
                t.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",Typeface.NORMAL));
                if(center)t.setGravity(Gravity.CENTER);
                else t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
                styled++;
            }catch(Throwable ignored){}
        }
        void field(View view){
            try{
                Drawable old=view.getBackground();ColorStateList tint=view.getBackgroundTintList();
                int l=view.getPaddingStart(),t=view.getPaddingTop(),r=view.getPaddingEnd(),b=view.getPaddingBottom();
                undo.add(()->{view.setBackground(old);view.setBackgroundTintList(tint);view.setPaddingRelative(l,t,r,b);});
                GradientDrawable shape=surface(view,p.bg,12);shape.setStroke(Math.max(1,dp(root,1)),p.line);
                view.setBackgroundTintList(null);view.setBackground(shape);
                view.setPaddingRelative(Math.max(l,dp(root,16)),t,Math.max(r,dp(root,16)),b);styled++;
            }catch(Throwable ignored){}
        }
        // Use only paired native getter/setter properties. Missing on older
        // Android or library versions means leave that property unchanged.
        void prop(View view,String getter,String setter,Class<?> type,Object value){
            try{
                java.lang.reflect.Method get=view.getClass().getMethod(getter),set=view.getClass().getMethod(setter,type);
                Object before=get.invoke(view);if(before==null){note("UI79 no original "+propertyName(view,setter));return;}
                undo.add(()->{try{set.invoke(view,before);}catch(Throwable ignored){}});
                set.invoke(view,value);styled++;
            }catch(Throwable ignored){note("UI79 visual property unavailable "+propertyName(view,setter));}
        }
        private String propertyName(View view,String setter){return view.getClass().getSimpleName()+"."+setter;}
        void color(View view,String property,int color){
            prop(view,"get"+property,"set"+property,ColorStateList.class,ColorStateList.valueOf(color));
        }
        void wheel(View view){
            try{
                Drawable old=view.getBackground();int l=view.getPaddingStart(),t=view.getPaddingTop(),r=view.getPaddingEnd(),b=view.getPaddingBottom();
                undo.add(()->{view.setBackground(old);view.setPaddingRelative(l,t,r,b);});
                background(view,new WheelSelection(p.line,dp(root,12),Math.max(dp(root,36),sp(root,24)+dp(root,10))));
                styled++;
            }catch(Throwable ignored){}
            prop(view,"getSelectionDividerHeight","setSelectionDividerHeight",int.class,0);
            prop(view,"getTextColor","setTextColor",int.class,p.ink);
            prop(view,"getTextSize","setTextSize",float.class,(float)sp(root,24));
            if(view instanceof ViewGroup){
                ViewGroup g=(ViewGroup)view;
                for(int i=0;i<g.getChildCount();i++)if(g.getChildAt(i) instanceof TextView)
                    text(g.getChildAt(i),24,p.ink,true,true);
            }
        }
        float rating(String getter){
            try{return ((Number)v[7].getClass().getMethod(getter).invoke(v[7])).floatValue();}
            catch(Throwable ignored){return Float.NaN;}
        }
        void buttonSpacing(View button){
            if(!(button instanceof TextView))return;
            try{
                TextView t=(TextView)button;
                final int l=t.getPaddingStart(),top=t.getPaddingTop(),r=t.getPaddingEnd(),bottom=t.getPaddingBottom();
                final boolean fontPadding=t.getIncludeFontPadding();
                // Restore native padding after restoring MaterialButton insets:
                // its setInset* methods also adjust padding.
                undo.add(()->{t.setIncludeFontPadding(fontPadding);t.setPaddingRelative(l,top,r,bottom);});
                prop(button,"getInsetTop","setInsetTop",int.class,0);
                prop(button,"getInsetBottom","setInsetBottom",int.class,0);
                t.setIncludeFontPadding(true);
                t.setPaddingRelative(l,dp(root,6),r,dp(root,6));
                styled++;
            }catch(Throwable ignored){}
        }
        void apply(){
            for(int i:new int[]{0,4,6,8})text(v[i],18,p.ink,true,false);
            text(v[2],15,p.muted,false,true);
            wheel(v[1]);wheel(v[3]);
            text(v[5],17,p.ink,false,false);field(v[5]);
            prop(v[5],"getArrowTint","setArrowTint",int.class,p.muted);
            text(v[9],17,p.ink,false,false);field(v[9]);
            View slider=v[7];
            color(slider,"TrackActiveTintList",p.accent);color(slider,"TrackInactiveTintList",p.line);
            color(slider,"TickActiveTintList",p.bg);color(slider,"TickInactiveTintList",p.muted);
            color(slider,"ThumbTintList",0xffeef2f5);color(slider,"ThumbStrokeColor",p.accent);
            prop(slider,"getThumbStrokeWidth","setThumbStrokeWidth",float.class,(float)dp(root,2));
            prop(slider,"getThumbRadius","setThumbRadius",int.class,dp(root,10));
            prop(slider,"getTrackHeight","setTrackHeight",int.class,dp(root,5));
            View button=v[10];int fill=Appearance85.accent(0xff216b98);
            text(button,18,Color.luminance(fill)>.179?Color.BLACK:Color.WHITE,true,true);buttonSpacing(button);
            prop(button,"getBackgroundTintList","setBackgroundTintList",ColorStateList.class,
                new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{p.line,fill}));
            prop(button,"getCornerRadius","setCornerRadius",int.class,dp(root,14));
            text(find(root,"textView12"),20,p.ink,true,true);
            text(find(root,"filter_clear_all_button"),16,p.accent,false,true);
            note("UI79 visual properties applied="+styled);
        }
    }
    private static final class WheelSelection extends Drawable{
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);final int height,radius;
        WheelSelection(int color,int radius,int height){paint.setColor(color);this.radius=radius;this.height=height;}
        @Override public void draw(Canvas c){Rect b=getBounds();float mid=b.exactCenterY(),half=Math.min(height,b.height())/2f;
            c.drawRoundRect(b.left,mid-half,b.right,mid+half,radius,radius,paint);}
        @Override public void setAlpha(int a){paint.setAlpha(a);}
        @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    private static final class Panels extends Drawable {
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);final Palette p;
        final int width,radius,stroke,valueSize,rangeSize,ratingX,ratingWidth,valueY,rangeY;
        final boolean rtl;final int[][] cards;final float min,max;float value=Float.NaN;
        Panels(Palette p,int w,boolean rtl,int[][] cards,int radius,int stroke,int valueSize,int rangeSize,
            int ratingX,int ratingWidth,int valueY,int rangeY,float min,float max){
            this.p=p;width=w;this.rtl=rtl;this.cards=cards;this.radius=radius;this.stroke=stroke;
            this.valueSize=valueSize;this.rangeSize=rangeSize;this.ratingX=ratingX;this.ratingWidth=ratingWidth;
            this.valueY=valueY;this.rangeY=rangeY;this.min=min;this.max=max;
        }
        private static String number(float n){return n==Math.round(n)?String.valueOf(Math.round(n)):String.format(java.util.Locale.ROOT,"%.1f",n);}
        private void label(Canvas c,float n,int x,int y,boolean right,int size,int color,boolean bold){
            if(Float.isNaN(n))return;
            paint.setStyle(Paint.Style.FILL);paint.setColor(color);paint.setTextSize(size);
            paint.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",Typeface.NORMAL));
            paint.setTextAlign(right?Paint.Align.RIGHT:Paint.Align.LEFT);
            c.drawText(number(n),x,y-(paint.ascent()+paint.descent())/2f,paint);
        }
        @Override public void draw(Canvas c){
            paint.setStyle(Paint.Style.FILL);paint.setColor(p.bg);c.drawRect(getBounds(),paint);
            for(int[] card:cards){
                int x=rtl?width-card[0]-card[2]:card[0];paint.setColor(p.panel);paint.setStyle(Paint.Style.FILL);
                c.drawRoundRect(x,card[1],x+card[2],card[1]+card[3],radius,radius,paint);
                paint.setColor(p.line);paint.setStrokeWidth(stroke);paint.setStyle(Paint.Style.STROKE);
                c.drawRoundRect(x+stroke/2f,card[1]+stroke/2f,x+card[2]-stroke/2f,card[1]+card[3]-stroke/2f,radius,radius,paint);
            }
            int left=rtl?width-ratingX-ratingWidth:ratingX,right=left+ratingWidth;
            label(c,value,rtl?left:right,valueY,!rtl,valueSize,p.accent,true);
            label(c,rtl?max:min,left,rangeY,false,rangeSize,p.muted,false);
            label(c,rtl?min:max,right,rangeY,true,rangeSize,p.muted,false);
            paint.setStyle(Paint.Style.FILL);
        }
        @Override public void setAlpha(int a){}
        @Override public void setColorFilter(ColorFilter f){}
        @Override public int getOpacity(){return PixelFormat.OPAQUE;}
    }
    private static final class Symbol extends Drawable {
        final int kind,size;final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        Symbol(int kind,int color,int size){this.kind=kind;this.size=size;paint.setColor(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.7f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
        @Override public void draw(Canvas c){
            Rect b=getBounds();int n=c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);
            if(kind==0){c.drawRoundRect(3,5,21,22,3,3,paint);c.drawLine(3,10,21,10,paint);c.drawLine(8,2,8,7,paint);c.drawLine(16,2,16,7,paint);}
            else if(kind==1){for(int i=0;i<2;i++)for(int j=0;j<2;j++)c.drawRoundRect(3+i*10,3+j*10,11+i*10,11+j*10,2,2,paint);}
            else if(kind==2){Path p=new Path();for(int i=0;i<10;i++){double a=i*Math.PI/5-Math.PI/2;float r=i%2==0?10:4.5f;float x=12+(float)Math.cos(a)*r,y=12+(float)Math.sin(a)*r;if(i==0)p.moveTo(x,y);else p.lineTo(x,y);}p.close();c.drawPath(p,paint);}
            else{c.drawCircle(12,7,4,paint);c.drawRoundRect(4,13,20,22,5,5,paint);}
            c.restoreToCount(n);
        }
        @Override public void setAlpha(int a){paint.setAlpha(a);}
        @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        @Override public int getIntrinsicWidth(){return size;}
        @Override public int getIntrinsicHeight(){return size;}
    }
}
