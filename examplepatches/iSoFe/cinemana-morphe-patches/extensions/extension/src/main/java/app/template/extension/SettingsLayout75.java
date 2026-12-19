package app.template.extension;

import android.app.Dialog;
import android.content.res.ColorStateList;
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
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

/** Native UI only. No model, preferences, adapter, click, login or network replacements. */
public final class SettingsLayout75 {
    private static final int TAG = 0x7e750001;
    private SettingsLayout75() {}
    private static int dp(View v, float d) { return Math.round(d*v.getResources().getDisplayMetrics().density); }
    private static View find(View v,String name) {
        int id=v.getResources().getIdentifier(name,"id",v.getContext().getPackageName());
        return id==0?null:v.findViewById(id);
    }
    private static View need(View v,String name) {
        View child=find(v,name); if(child==null)throw new IllegalStateException(name); return child;
    }
    private static TextView text(View v,String name) { return (TextView)need(v,name); }
    private static ViewGroup parent(View v) { return (ViewGroup)v.getParent(); }
    private static void same(ViewGroup p,View... items) { for(View v:items)if(v.getParent()!=p)throw new IllegalStateException("parent"); }
    private static boolean wide(View v) {
        Configuration c=v.getResources().getConfiguration();return c.screenWidthDp>=760 && c.fontScale<=1.2f;
    }
    private static final class Palette {
        final int panel,ink,muted,line,selected,chip,red;
        Palette(View v) {
            int c=0; try {
                int id=v.getResources().getIdentifier("primaryTextColor","color",v.getContext().getPackageName());
                if(id!=0)c=v.getResources().getColor(id,v.getContext().getTheme());
            }catch(Throwable ignored){}
            boolean dark=c==0?((v.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)!=Configuration.UI_MODE_NIGHT_NO):(Color.red(c)+Color.green(c)+Color.blue(c)>384);
            panel=Appearance85.color(dark?0xff13252f:0xffffffff,Appearance85.PANEL);ink=Appearance85.color(dark?0xffeef2f5:0xff182830,Appearance85.INK);muted=Appearance85.color(dark?0xff9aadb9:0xff647783,Appearance85.MUTED);
            line=Appearance85.color(dark?0xff243640:0xffe0e6ea,Appearance85.LINE);selected=Appearance85.color(dark?0xff345067:0xffd4e4ef,Appearance85.SELECTED);chip=Appearance85.color(dark?0xff203541:0xffeef2f5,Appearance85.CHIP);red=dark?0xffef737a:0xffb72c38;
        }
    }
    private static GradientDrawable shape(View v,int color,float radius) {
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(v,Appearance85.radius(radius)));return d;
    }
    private static final class Tx {
        final ArrayList<Runnable> undo=new ArrayList<>();
        void add(Runnable r){undo.add(r);}
        void rollback(){for(int i=undo.size()-1;i>=0;i--)try{undo.get(i).run();}catch(Throwable ignored){}}
        void bg(View v,Drawable d){
            Drawable old=v.getBackground();int l=v.getPaddingStart(),t=v.getPaddingTop(),r=v.getPaddingEnd(),b=v.getPaddingBottom();
            add(()->{v.setBackground(old);v.setPaddingRelative(l,t,r,b);});v.setBackground(d);v.setPaddingRelative(l,t,r,b);
        }
        void pad(View v,int l,int t,int r,int b){
            int a=v.getPaddingStart(),c=v.getPaddingTop(),e=v.getPaddingEnd(),f=v.getPaddingBottom();
            add(()->v.setPaddingRelative(a,c,e,f));v.setPaddingRelative(dp(v,l),dp(v,t),dp(v,r),dp(v,b));
        }
        void label(TextView v,int color,float sp){
            ColorStateList old=v.getTextColors();float size=v.getTextSize();
            add(()->{v.setTextColor(old);v.setTextSize(TypedValue.COMPLEX_UNIT_PX,size);});
            v.setTextColor(new ColorStateList(new int[][]{{-android.R.attr.state_enabled},{}},new int[]{(color & 0x00ffffff)|0x88000000,color}));v.setTextSize(TypedValue.COMPLEX_UNIT_SP,sp);
        }
        void gravity(TextView v,int value){int old=v.getGravity();add(()->v.setGravity(old));v.setGravity(value);}
        void min(View v,int h){int old=v.getMinimumHeight();add(()->v.setMinimumHeight(old));v.setMinimumHeight(dp(v,h));}
        void compounds(TextView v,Drawable a,Drawable b){
            Drawable[] old=v.getCompoundDrawablesRelative();int pad=v.getCompoundDrawablePadding();
            add(()->{v.setCompoundDrawablesRelative(old[0],old[1],old[2],old[3]);v.setCompoundDrawablePadding(pad);});
            v.setCompoundDrawablesRelative(a,old[1],b,old[3]);v.setCompoundDrawablePadding(dp(v,12));
        }
        void params(View v,Integer w,Integer h,Integer start,Integer end,Integer top,Integer bottom,Object... fields)throws Exception{
            if(!(v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams))throw new IllegalStateException("margins");
            ViewGroup.MarginLayoutParams p=(ViewGroup.MarginLayoutParams)v.getLayoutParams();
            int ow=p.width,oh=p.height,os=p.getMarginStart(),oe=p.getMarginEnd(),ot=p.topMargin,ob=p.bottomMargin;
            Field[] fs=new Field[fields.length/2];int[] old=new int[fs.length];
            if(fs.length>0&&!p.getClass().getName().equals("androidx.constraintlayout.widget.ConstraintLayout$a"))throw new IllegalStateException("constraint type");
            for(int i=0;i<fs.length;i++){fs[i]=p.getClass().getField((String)fields[i*2]);old[i]=fs[i].getInt(p);}
            add(()->{try{p.width=ow;p.height=oh;p.setMarginStart(os);p.setMarginEnd(oe);p.topMargin=ot;p.bottomMargin=ob;for(int i=0;i<fs.length;i++)fs[i].setInt(p,old[i]);v.setLayoutParams(p);}catch(Exception ignored){}});
            if(w!=null)p.width=w;if(h!=null)p.height=h;if(start!=null)p.setMarginStart(dp(v,start));if(end!=null)p.setMarginEnd(dp(v,end));if(top!=null)p.topMargin=dp(v,top);if(bottom!=null)p.bottomMargin=dp(v,bottom);
            for(int i=0;i<fs.length;i++)fs[i].setInt(p,(Integer)fields[i*2+1]);v.setLayoutParams(p);
        }
        void property(View v,String get,String set,Class<?> type,Object value)throws Exception{
            Method getter=v.getClass().getMethod(get),setter=v.getClass().getMethod(set,type);Object old=getter.invoke(v);
            add(()->{try{setter.invoke(v,old);}catch(Exception ignored){}});setter.invoke(v,value);
        }
    }
    /** The only global hook is a class-name switch; unrelated pages are immediate no-ops. */
    public static void page(Object fragment,View root){
        if(fragment==null||root==null)return;
        String type=fragment.getClass().getName();
        if(!type.equals("com.shabakaty.downloader.b34")&&!type.equals("com.shabakaty.downloader.jb")&&
            !type.equals("com.shabakaty.downloader.fb1")&&!type.equals("com.shabakaty.downloader.vg4")&&
            !type.equals("com.shabakaty.downloader.e21"))return;
        try{root.post(()->{if(!root.isAttachedToWindow()||root.getTag(TAG)!=null)return;Tx tx=new Tx();
            try{
                Palette p=new Palette(root);
                switch(type){
                    case "com.shabakaty.downloader.b34": list(root,p,tx);break;
                    case "com.shabakaty.downloader.jb": general(root,p,tx);break;
                    case "com.shabakaty.downloader.fb1": filter(root,p,tx);break;
                    case "com.shabakaty.downloader.vg4": subtitles(root,p,tx);break;
                    case "com.shabakaty.downloader.e21": profile(root,p,tx);break;
                }
                root.setTag(TAG,Boolean.TRUE);
            }catch(Throwable e){tx.rollback();CrashLog.note("Settings75 page: "+e.getClass().getSimpleName());}
            if(type.equals("com.shabakaty.downloader.b34"))UnifiedSettings84.install(root);
        });}catch(Throwable ignored){}
    }
    private static void list(View root,Palette p,Tx tx)throws Exception{
        String[] ids={"settings_general_item","settings_filter_item","settings_subtitles_item"};View[] rows=new View[3];
        for(int i=0;i<3;i++)rows[i]=need(root,ids[i]);ViewGroup content=parent(rows[0]);same(content,rows);
        if(Appearance85.identityActive())tx.bg(root,new android.graphics.drawable.ColorDrawable(Appearance85.color(0xff06151e,Appearance85.BG)));
        for(int i=0;i<3;i++){
            ViewGroup card=(ViewGroup)rows[i];if(card.getChildCount()!=1)throw new IllegalStateException("card");
            ViewGroup inside=(ViewGroup)card.getChildAt(0);if(inside.getChildCount()!=2)throw new IllegalStateException("row");
            TextView label=(TextView)inside.getChildAt(0);ImageView arrow=(ImageView)inside.getChildAt(1);
            tx.property(card,"getCardBackgroundColor","setCardBackgroundColor",ColorStateList.class,ColorStateList.valueOf(Color.TRANSPARENT));
            tx.property(card,"getCardElevation","setCardElevation",float.class,0f);
            tx.params(card,null,null,12,12,i==0?4:0,i==2?4:0);
            tx.label(label,p.ink,17);tx.pad(label,16,16,16,16);tx.min(label,58);
            tx.compounds(label,new Symbol(label,i,p.ink,22),null);
            Drawable old=arrow.getDrawable();tx.add(()->arrow.setImageDrawable(old));arrow.setImageDrawable(new Symbol(arrow,3,p.muted,20));
        }
        panels(content,p,tx,new View[][]{rows},true);
    }
    private static void chip(ViewGroup group,Palette p,Tx tx)throws Exception{
        for(int i=0;i<group.getChildCount();i++){
            View child=group.getChildAt(i);
            if(!child.getClass().getName().equals("com.google.android.material.chip.Chip"))continue;
            tx.property(child,"getChipCornerRadius","setChipCornerRadius",float.class,(float)dp(child,12));
            ColorStateList colors=new ColorStateList(new int[][]{{-android.R.attr.state_enabled},{android.R.attr.state_checked},{}},new int[]{p.line,p.selected,p.chip});
            tx.property(child,"getChipBackgroundColor","setChipBackgroundColor",ColorStateList.class,colors);
            TextView t=(TextView)child;ColorStateList prev=t.getTextColors();tx.add(()->t.setTextColor(prev));
            t.setTextColor(new ColorStateList(new int[][]{{-android.R.attr.state_enabled},{}},new int[]{p.muted,p.ink}));
        }
    }
    private static void label(TextView v,Palette p,Tx tx,int kind)throws Exception{
        tx.label(v,p.ink,16);tx.gravity(v,Gravity.START|Gravity.CENTER_VERTICAL);
        tx.params(v,null,null,26,20,null,null);
        if(kind>=0)tx.compounds(v,new Symbol(v,kind,p.ink,21),null);
    }
    // Native ConstraintLayout fields h/i = topToTop/topToBottom; r/s/t/u =
    // startToEnd/startToStart/endToStart/endToEnd. Validated against pinned APK.
    // For large type or narrow screens, preserve the original vertical geometry.
    private static void pair(TextView label,View value,boolean wraps,Tx tx)throws Exception{
        if(!wide(label))return;ViewGroup p=parent(label);same(p,value);
        ViewGroup.MarginLayoutParams lp=(ViewGroup.MarginLayoutParams)value.getLayoutParams();
        if(lp.getClass().getField("i").getInt(lp)!=label.getId())throw new IllegalStateException("pair anchor");
        tx.min(label,60);tx.min(value,60);
        tx.params(value,wraps?-2:0,null,12,26,0,null,"h",label.getId(),"i",-1,"s",-1,"r",wraps?-1:label.getId(),"t",-1,"u",0);
        if(value instanceof TextView){tx.gravity((TextView)value,Gravity.END|Gravity.CENTER_VERTICAL);}
        if(value instanceof android.widget.LinearLayout){android.widget.LinearLayout l=(android.widget.LinearLayout)value;int old=l.getGravity();tx.add(()->l.setGravity(old));l.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);}
    }
    private static void general(View root,Palette p,Tx tx)throws Exception{
        TextView history=text(root,"clear_search_history_txt"),lang=text(root,"settings_language_txt"),theme=text(root,"settings_theme_txt"),heading=text(root,"player_settings"),seek=text(root,"settings_seek_period_txt"),val=text(root,"settings_seek_period");
        ViewGroup content=parent(lang),lc=(ViewGroup)need(root,"lang_chip_group"),tc=(ViewGroup)need(root,"theme_chip_group");same(content,history,lang,theme,heading,seek,val,lc,tc);
        label(history,p,tx,6);tx.label(history,p.red,16);label(lang,p,tx,4);label(theme,p,tx,5);label(seek,p,tx,7);
        if(Appearance85.get(Preferences84.Option.THEME)!=0){
            CharSequence old=theme.getText();tx.add(()->theme.setText(old));
            boolean ar="ar".equals(root.getResources().getConfiguration().getLocales().get(0).getLanguage());
            theme.setText(ar?"المظهر الأصلي (يُستخدم عند اختيار الثيم الأصلي)":"Original appearance (used with Original theme)");
        }

        tx.label(heading,p.muted,14);tx.label(val,p.muted,15);tx.pad(val,24,8,24,8);tx.min(val,48);
        chip(lc,p,tx);chip(tc,p,tx);pair(lang,lc,true,tx);pair(theme,tc,true,tx);pair(seek,val,false,tx);
        panels(content,p,tx,new View[][]{{history},{lang,lc,theme,tc},{seek,val}},false);
    }
    private static void filter(View root,Palette p,Tx tx)throws Exception{
        TextView mode=text(root,"content_filter_mode"),skip=text(root,"account_settings_skip_txt"),no=text(root,"account_settings_without_subtitles_txt");
        View a=need(root,"account_settings_skip_switch"),b=need(root,"account_settings_with_no_subtitles_switch"),sc=need(root,"parental_chip_group_scroll");ViewGroup content=parent(mode);same(content,skip,no,a,b,sc);
        label(mode,p,tx,1);chip((ViewGroup)need(root,"parental_chip_group"),p,tx);
        switchRow(skip,a,p,tx,8);switchRow(no,b,p,tx,2);
        panels(content,p,tx,new View[][]{{mode,sc},{a,skip,b,no}},false);
    }
    private static void switchRow(TextView label,View sw,Palette p,Tx tx,int kind)throws Exception{
        ViewGroup.MarginLayoutParams old=(ViewGroup.MarginLayoutParams)label.getLayoutParams();
        if(old.getClass().getField("r").getInt(old)!=sw.getId())throw new IllegalStateException("switch anchor");
        tx.label(label,p.ink,16);tx.gravity(label,Gravity.START|Gravity.CENTER_VERTICAL);tx.compounds(label,new Symbol(label,kind,p.ink,21),null);
        tx.min(sw,58);tx.params(sw,null,null,0,26,12,null,"r",-1,"s",-1,"t",-1,"u",0);
        tx.params(label,null,null,26,16,null,null,"r",-1,"s",0,"t",sw.getId(),"u",-1);
        // Keep native checked/disabled state and listener. SwitchMaterial inherits SwitchCompat tint APIs.
        try{tx.property(sw,"getTrackTintList","setTrackTintList",ColorStateList.class,new ColorStateList(new int[][]{{-android.R.attr.state_enabled},{android.R.attr.state_checked},{}},new int[]{p.line,Appearance85.accent(0xff438f72),0xff52616b}));}catch(NoSuchMethodException ignored){}
    }
    private static void subtitles(View root,Palette p,Tx tx)throws Exception{
        String[] keys={"font","size","edge_type","edge_color","color","background_color"};
        View[] v=new View[12];ViewGroup content=parent(need(root,"settings_subtitle_background_img"));
        for(int i=0;i<keys.length;i++){
            String key="settings_subtitles_"+keys[i];TextView name=text(root,key+"_txt");
            View control=need(root,key);same(content,name,control);v[i*2]=name;v[i*2+1]=control;
            label(name,p,tx,i<3?9:10);
            if(control instanceof TextView)tx.label((TextView)control,p.muted,15);
            tx.pad(control,24,6,24,6);tx.min(control,48);pair(name,control,false,tx);
        }
        TextView reset=text(root,"reset_subtitles_settings_txt");View button=need(root,"materialButton2");same(content,reset,button);
        label(reset,p,tx,6);tx.label(reset,p.red,15);
        panels(content,p,tx,new View[][]{{v[0],v[1],v[2],v[3],v[4],v[5]},{v[6],v[7],v[8],v[9],v[10],v[11]},{reset,button}},false);
    }
    private static void profile(View root,Palette p,Tx tx)throws Exception{
        View avatar=need(root,"edit_profile_img"),photo=need(root,"edit_change_photo"),name=need(root,"edit_full_name_txt"),gender=need(root,"edit_profile_gender"),date=need(root,"edit_profile_date"),save=need(root,"edit_profile_save_general"),password=need(root,"edit_profile_save_password");
        ViewGroup content=parent(avatar);same(content,photo,name,gender,date,save,password);
        TextView general=text(root,"edit_general_label"),security=text(root,"edit_security_label");tx.label(general,p.muted,15);tx.label(security,p.muted,15);tx.label((TextView)name,p.ink,20);
        chip((ViewGroup)gender,p,tx);
        String[] keys={"first_name","last_name","country","city","phone","current_password","new_password"};View[] fields=new View[keys.length];
        for(int i=0;i<keys.length;i++){
            fields[i]=need(root,"item_edit_profile_"+keys[i]);same(content,fields[i]);
            TextView t=text(fields[i],"item_edit_profile_label");tx.label(t,p.muted,14);
            // Preserve the original TextInputLayout, its validators, error/focus/password icons and keyboard.
            tx.min(need(fields[i],"item_edit_profile_input"),48);
        }
        for(View b:new View[]{photo,date,save,password}){
            tx.min(b,48);try{tx.property(b,"getCornerRadius","setCornerRadius",int.class,dp(b,12));}catch(NoSuchMethodException ignored){}
        }
        panels(content,p,tx,new View[][]{{avatar,photo},{fields[0],fields[1],gender,fields[2],fields[3],fields[4],date,save},{fields[5],fields[6],password}},false);
    }
    /** Subscription item only; original title/category/native click/image request remain. */
    public static void subscription(View root){
        if(root==null)return;try{root.post(()->{if(root.getTag(TAG)!=null)return;Tx tx=new Tx();try{
            ViewGroup container=(ViewGroup)root;View poster=need(root,"simpleDraweeView2"),overlay=need(root,"imageView4"),guide=need(root,"guideline3");TextView title=text(root,"subscription_title"),category=text(root,"subscription_categories");same(container,poster,overlay,guide,title,category);
            if(!poster.getClass().getName().equals("com.facebook.drawee.view.SimpleDraweeView")||overlay.isClickable())throw new IllegalStateException("subscription layout");
            ViewGroup.MarginLayoutParams pl=(ViewGroup.MarginLayoutParams)poster.getLayoutParams();
            if(pl.getClass().getField("s").getInt(pl)!=0||pl.getClass().getField("t").getInt(pl)!=guide.getId())throw new IllegalStateException("poster anchor");
            for(View label:new View[]{title,category})if(label.getLayoutParams().getClass().getField("s").getInt(label.getLayoutParams())!=guide.getId())throw new IllegalStateException("caption anchor");
            Palette p=new Palette(root);int width=root.getResources().getConfiguration().screenWidthDp>=600?104:84;
            tx.params(root,null,null,12,12,0,8);tx.bg(root,new RippleDrawable(ColorStateList.valueOf(0x18ffffff),shape(root,p.panel,14),null));tx.pad(root,12,12,12,12);
            tx.params(poster,dp(root,width),dp(root,width*1.5f),0,0,null,null,"t",-1);
            tx.property(poster,"getAspectRatio","setAspectRatio",float.class,2f/3f);
            for(TextView label:new TextView[]{title,category})tx.params(label,0,null,16,4,null,null,"s",-1,"r",poster.getId(),"u",0);
            tx.label(title,p.ink,18);tx.label(category,p.muted,14);tx.gravity(title,Gravity.START);tx.gravity(category,Gravity.START);
            int old=overlay.getVisibility();tx.add(()->overlay.setVisibility(old));overlay.setVisibility(View.GONE);
            root.setTag(TAG,Boolean.TRUE);
        }catch(Throwable e){tx.rollback();CrashLog.note("Settings75 subscription: "+e.getClass().getSimpleName());}});}catch(Throwable ignored){}
    }
    /** Only the native dialogs returned by seven specifically verified settings call sites. */
    public static void dialog(Dialog dialog){
        try{if(dialog==null||!dialog.isShowing())return;Window w=dialog.getWindow();if(w==null)return;View decor=w.getDecorView();Palette p=new Palette(decor);
            Drawable old=decor.getBackground();Rect pad=new Rect();if(old!=null)old.getPadding(pad);
            // Preserve the old decor insets and window size; native picker/list/buttons unchanged.
            w.setBackgroundDrawable(new InsetDrawable(shape(decor,p.panel,18),pad.left,pad.top,pad.right,pad.bottom));
            NativeDialogChrome88.style(dialog,p.ink,p.muted,Appearance85.accent(0xff82c8f2));
        }catch(Throwable e){CrashLog.note("Settings75 dialog: "+e.getClass().getSimpleName());}
    }
    private static void panels(ViewGroup content,Palette p,Tx tx,View[][] groups,boolean lines){
        for(View[] group:groups)same(content,group);
        tx.bg(content,new Panels(content,content.getBackground(),p,groups,lines));
        View.OnLayoutChangeListener listener=(v,l,t,r,b,ol,ot,or,ob)->v.invalidate();
        content.addOnLayoutChangeListener(listener);tx.add(()->content.removeOnLayoutChangeListener(listener));
    }
    private static final class Panels extends Drawable {
        final View view;final Drawable old;final Palette palette;final View[][] groups;final boolean lines;final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        Panels(View v,Drawable o,Palette p,View[][] g,boolean l){view=v;old=o;palette=p;groups=g;lines=l;}
        @Override public void draw(Canvas c){Rect bounds=getBounds();if(old!=null){old.setBounds(bounds);old.draw(c);}float side=dp(view,12),rad=dp(view,14);
            for(View[] g:groups){int top=Integer.MAX_VALUE,bottom=0;for(View child:g)if(child.getVisibility()==View.VISIBLE&&child.getHeight()>0){top=Math.min(top,child.getTop());bottom=Math.max(bottom,child.getBottom());}
                if(top==Integer.MAX_VALUE||bounds.width()<=2*side)continue;paint.setColor(palette.panel);float inset=lines?0:dp(view,4);c.drawRoundRect(side,Math.max(0,top-inset),bounds.width()-side,bottom+inset,rad,rad,paint);
                if(lines){paint.setColor(palette.line);paint.setStrokeWidth(dp(view,1));for(int i=1;i<g.length;i++)if(g[i].getVisibility()==View.VISIBLE){float y=g[i].getTop();c.drawLine(side+dp(view,16),y,bounds.width()-side-dp(view,16),y,paint);}}
            }
        }
        @Override public void setAlpha(int a){}@Override public void setColorFilter(ColorFilter f){}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    private static final class Symbol extends Drawable {
        final View view;final int kind,size;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Symbol(View v,int k,int col,int dp){view=v;kind=k;size=SettingsLayout75.dp(v,dp);p.setColor(col);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.65f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);setBounds(0,0,size,size);}
        @Override public int getIntrinsicWidth(){return size;}@Override public int getIntrinsicHeight(){return size;}
        void path(Canvas c,float... pts){Path a=new Path();a.moveTo(pts[0],pts[1]);for(int i=2;i<pts.length;i+=2)a.lineTo(pts[i],pts[i+1]);c.drawPath(a,p);}
        @Override public void draw(Canvas c){Rect b=getBounds();int saved=c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);
            switch(kind){
                case 0:case 1:path(c,3,6,21,6);path(c,3,12,21,12);path(c,3,18,21,18);c.drawCircle(8,6,2,p);c.drawCircle(15,12,2,p);c.drawCircle(10,18,2,p);break;
                case 2:c.drawRoundRect(3,5,21,19,3,3,p);path(c,6,13,10,13);path(c,14,13,18,13);path(c,6,16,18,16);break;
                case 3:if(view.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL)path(c,15,6,9,12,15,18);else path(c,9,6,15,12,9,18);break;
                case 4:c.drawCircle(12,12,9,p);c.drawOval(8,3,16,21,p);path(c,3,12,21,12);break;
                case 5:c.drawPath(moon(),p);break;
                case 6:path(c,4,6,20,6);path(c,7,6,8,21,16,21,17,6);path(c,10,3,14,3);break;
                case 7:path(c,3,6,12,12,3,18,3,6);path(c,13,6,22,12,13,18,13,6);break;
                case 8:c.drawCircle(6,6,3,p);c.drawCircle(6,18,3,p);path(c,8,8,21,20);path(c,8,16,21,4);break;
                case 9:path(c,4,5,20,5);path(c,12,5,12,20);path(c,8,20,16,20);break;
                case 10:c.drawCircle(12,12,9,p);c.drawCircle(9,7,1,p);c.drawCircle(16,8,1,p);c.drawCircle(6,13,1,p);c.drawCircle(16,15,2,p);break;
            }c.restoreToCount(saved);
        }
        private Path moon(){Path a=new Path();a.moveTo(15,3);a.cubicTo(1,1,0,21,14,21);a.cubicTo(17,21,20,18,21,15);a.cubicTo(12,17,8,9,15,3);return a;}
        @Override public void setAlpha(int a){p.setAlpha(a);}@Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
