package app.template.extension;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import app.template.extension.Preferences84.Option;

/** Extend only the native settings list. Original three entries, IDs, and listeners stay intact. */
final class UnifiedSettings84 {
    private static final int TAG=0x7e840001;
    private static final String[] AR={"المظهر والتخصيص","المشغل والإيماءات","التنزيلات","الصور والكاش","الإعدادات المتقدمة"};
    private static final int[] ICON={10,11,2,12,4};
    private static final String[] EN={"Appearance and customization","Player and gestures","Downloads","Artwork and cache","Advanced"};
    private UnifiedSettings84(){}
    static void install(View root){
        if(root==null||root.getTag(TAG)!=null)return;
        LinearLayout added=null;
        try{
            if(!(root instanceof ScrollView))return;
            View[] nativeRows=new View[3];String[] names={"settings_general_item","settings_filter_item","settings_subtitles_item"};
            for(int i=0;i<3;i++){
                int id=root.getResources().getIdentifier(names[i],"id",root.getContext().getPackageName());
                nativeRows[i]=id==0?null:root.findViewById(id);
                if(nativeRows[i]==null)return;
            }
            ViewGroup parent=(ViewGroup)nativeRows[0].getParent();
            if(!"androidx.appcompat.widget.LinearLayoutCompat".equals(parent.getClass().getName())
                    ||parent!=nativeRows[1].getParent()||parent!=nativeRows[2].getParent()||parent.getChildCount()!=3)return;
            Context c=root.getContext();Palette p=new Palette(c);boolean ar=arabic(c);
            added=column(c);added.setPadding(dp(c,12),dp(c,14),dp(c,12),dp(c,14));
            TextView title=text(c,ar?"التخصيص":"Customization",13,p.muted);
            title.setPadding(dp(c,12),0,0,dp(c,8));added.addView(title);
            LinearLayout group=group(c,p);added.addView(group);
            for(int i=0;i<AR.length;i++){
                final int section=i;
                if(i>0)divider(group,c,p);
                row(group,c,p,ar?AR[i]:EN[i],"",ICON[i],()->open(c,section));
            }
            parent.addView(added,new ViewGroup.LayoutParams(-1,-2));
            root.setTag(TAG,Boolean.TRUE);
            CrashLog.note("Settings84 installed");
        }catch(Throwable e){
            if(added!=null&&added.getParent() instanceof ViewGroup)((ViewGroup)added.getParent()).removeView(added);
            CrashLog.note("Settings84 install: "+e.getClass().getSimpleName());
        }
    }
    private static boolean arabic(Context c){return "ar".equals(c.getResources().getConfiguration().getLocales().get(0).getLanguage());}
    private static int dp(Context c,float d){return Math.round(c.getResources().getDisplayMetrics().density*d);}
    private static final class Palette{
        final int bg,panel,ink,muted,line,accent;
        Palette(Context c){
            int value=0;
            try{int id=c.getResources().getIdentifier("primaryTextColor","color",c.getPackageName());if(id!=0)value=c.getResources().getColor(id,c.getTheme());}catch(Throwable ignored){}
            boolean dark=value==0||(Appearance85.get(Option.THEME)==0&&Theme87.status().startsWith("native"))?(c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)!=Configuration.UI_MODE_NIGHT_NO:
                Color.red(value)+Color.green(value)+Color.blue(value)>384;
            bg=Appearance85.color(dark?0xff06151e:0xfff1f4f7,Appearance85.BG);panel=Appearance85.color(dark?0xff13252f:0xffffffff,Appearance85.PANEL);ink=Appearance85.color(dark?0xffeef2f5:0xff182830,Appearance85.INK);
            muted=Appearance85.color(dark?0xff9aadb9:0xff647783,Appearance85.MUTED);line=Appearance85.color(dark?0xff243640:0xffe0e6ea,Appearance85.LINE);accent=Appearance85.accent(dark?0xff82c8f2:0xff246e9e);
        }
    }
    private static GradientDrawable shape(Context c,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,Appearance85.radius(radius)));return d;}
    private static LinearLayout column(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private static TextView text(Context c,String s,int size,int color){
        TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);return t;
    }
    private static LinearLayout group(Context c,Palette p){LinearLayout l=column(c);l.setBackground(shape(c,p.panel,16));l.setClipToOutline(true);return l;}
    private static void divider(LinearLayout g,Context c,Palette p){View line=new View(c);line.setBackgroundColor(p.line);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(c,1));lp.setMarginStart(dp(c,16));lp.setMarginEnd(dp(c,16));g.addView(line,lp);}
    private static LinearLayout line(Context c){
        LinearLayout r=new LinearLayout(c);r.setGravity(Gravity.CENTER_VERTICAL);r.setPaddingRelative(dp(c,16),dp(c,12),dp(c,16),dp(c,12));r.setMinimumHeight(dp(c,56));return r;
    }
    private static void row(LinearLayout g,Context c,Palette p,String label,String value,Runnable click){
        row(g,c,p,label,value,-1,click);
    }
    private static void icon(TextView t,int kind,int color){
        t.setCompoundDrawablesRelative(AccountLayout69.outline(t,kind,color,23),null,null,null);
        t.setCompoundDrawablePadding(dp(t.getContext(),12));
    }
    private static void row(LinearLayout g,Context c,Palette p,String label,String value,int kind,Runnable click){
        LinearLayout r=line(c);TextView t=text(c,label,16,p.ink);if(kind>=0)icon(t,kind,p.muted);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        if(!value.isEmpty()){TextView v=text(c,value,14,p.muted);v.setMaxWidth(dp(c,Math.min(240,c.getResources().getConfiguration().screenWidthDp/3)));v.setPaddingRelative(dp(c,8),0,dp(c,8),0);r.addView(v,new LinearLayout.LayoutParams(-2,-2));}
        TextView arrow=text(c,"",16,p.muted);arrow.setCompoundDrawablesRelative(AccountLayout69.outline(arrow,8,p.muted,20),null,null,null);r.addView(arrow);
        r.setBackground(new RippleDrawable(ColorStateList.valueOf(Theme87.withAlpha(p.accent,0x20000000)),null,shape(c,Color.WHITE,0)));
        r.setFocusable(true);r.setOnClickListener(v->{try{click.run();}catch(Throwable e){CrashLog.note("Settings84 action: "+e.getClass().getSimpleName());}});g.addView(r);
    }
    private static void toggle(LinearLayout g,Context c,Palette p,String label,Option o,Runnable refresh){
        toggle(g,c,p,label,o,-1,refresh);
    }
    private static void toggle(LinearLayout g,Context c,Palette p,String label,Option o,int kind,Runnable refresh){
        LinearLayout r=line(c);TextView t=text(c,label,16,p.ink);if(kind>=0)icon(t,kind,p.muted);
        r.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        Switch sw=new Switch(c);sw.setContentDescription(label);sw.setChecked(Preferences84.enabled(c,o));tintSwitch(sw,p);r.addView(sw);
        sw.setOnCheckedChangeListener((button,checked)->{
            try{Preferences84.put(c,o,checked?1:0);if(o==Option.BOOST&&!checked)SwipeGestures.clearBoost84();refresh.run();}
            catch(Throwable e){CrashLog.note("Settings84 toggle: "+e.getClass().getSimpleName());}
        });if(kind>=0){r.setFocusable(true);r.setOnClickListener(v->sw.toggle());}g.addView(r);
    }
    private static void choice(LinearLayout g,Context c,Palette p,String label,Option o,int[] values,String[] labels,Runnable refresh){
        int current=Preferences84.get(c,o),idx=0;for(int i=0;i<values.length;i++)if(values[i]==current)idx=i;
        final int selected=idx;
        row(g,c,p,label,labels[idx],()->new SettingsDialog88.Builder(c).setTitle(label)
            .setSingleChoiceItems(labels,selected,(d,which)->{try{Preferences84.put(c,o,values[which]);d.dismiss();refresh.run();}catch(Throwable e){CrashLog.note("Settings84 choice: "+e.getClass().getSimpleName());}})
            .setNegativeButton(arabic(c)?"إلغاء":"Cancel",null).show());
    }
    private static void tintSwitch(Switch sw,Palette p){
        sw.setThumbTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{p.accent,p.muted}));
        sw.setTrackTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{Theme87.withAlpha(p.accent,0x66000000),p.line}));
    }
    private interface FoldBuilder {void build(LinearLayout body);}
    private static void fold(LinearLayout detail,Context c,Palette p,String label,FoldBuilder build){
        LinearLayout g=group(c,p);detail.addView(g);
        LinearLayout body=column(c);body.setPadding(dp(c,8),0,dp(c,8),dp(c,8));body.setVisibility(View.GONE);
        @SuppressWarnings("unchecked") java.util.Set<String> expanded=(java.util.Set<String>)detail.getTag();
        if(expanded==null){expanded=new java.util.HashSet<>();detail.setTag(expanded);}
        final java.util.Set<String> memory=expanded;
        row(g,c,p,label,"",()->{
            if(body.getVisibility()==View.VISIBLE){memory.remove(label);body.setVisibility(View.GONE);}
            else{memory.add(label);if(body.getChildCount()==0)build.build(body);body.setVisibility(View.VISIBLE);}
        });
        g.addView(body);if(memory.contains(label)){build.build(body);body.setVisibility(View.VISIBLE);}
    }
    private static final int[] SWATCHES=Identity89.COLORS;
    private static void swatches(LinearLayout parent,Context c,Palette p,Runnable refresh){
        int selected=Preferences84.get(c,Option.ACCENT);
        LinearLayout rows=column(c);rows.setPadding(dp(c,10),dp(c,10),dp(c,10),dp(c,8));parent.addView(rows);
        boolean ar=arabic(c);int perRow=c.getResources().getConfiguration().screenWidthDp>=760?8:4;
        String[] names=ar?new String[]{"الأصلي","بنفسجي","أحمر","أزرق","أخضر مزرق","ذهبي","وردي","سماوي"}:
            new String[]{"Original","Purple","Red","Blue","Teal","Gold","Pink","Cyan"};
        String current=selected==Identity89.DYNAMIC?"Material You":names[0];
        for(int i=0;i<SWATCHES.length;i++)if(SWATCHES[i]==selected)current=names[i];
        TextView selectedLabel=text(c,current,15,p.accent);selectedLabel.setGravity(Gravity.CENTER);
        rows.addView(selectedLabel,new LinearLayout.LayoutParams(-1,-2));
        for(int i=0;i<SWATCHES.length;i+=perRow){
            LinearLayout row=new LinearLayout(c);row.setGravity(Gravity.CENTER);rows.addView(row);
            for(int j=i;j<Math.min(i+perRow,SWATCHES.length);j++){
                final int value=SWATCHES[j];int color=value<0?Theme87.defaultAccent(Preferences84.get(c,Option.THEME),0xffc4161c):0xff000000|value;
                TextView dot=text(c,value==selected?"✓":value<0?"↺":"",20,Color.luminance(color)>.179?Color.BLACK:Color.WHITE);
                dot.setGravity(Gravity.CENTER);GradientDrawable d=new GradientDrawable();d.setShape(GradientDrawable.OVAL);d.setColor(color);
                d.setStroke(dp(c,value==selected?3:1),value==selected?p.ink:p.line);dot.setBackground(d);
                dot.setContentDescription(names[j]);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(c,40),dp(c,40));lp.setMargins(dp(c,4),dp(c,6),dp(c,4),dp(c,6));row.addView(dot,lp);
                dot.setOnClickListener(v->{Preferences84.put(c,Option.ACCENT,value);refresh.run();});
            }
        }
    }
    private static LinearLayout themeTiles(Context c,Palette p,boolean ar,Runnable refresh){
        String[] names=ar?new String[]{"الأصلي (Ocean)","AMOLED","Graphite","فاتح","داكن","النظام"}:new String[]{"Original (Ocean)","AMOLED","Graphite","Light","Dark","System"};
        int selected=Preferences84.get(c,Option.THEME);
        LinearLayout list=column(c);
        int cols=c.getResources().getConfiguration().screenWidthDp>=760?3:2;
        for(int i=0;i<names.length;i+=cols){
            LinearLayout line=new LinearLayout(c);
            for(int j=i;j<Math.min(names.length,i+cols);j++){
                final int mode=j;LinearLayout tile=column(c);tile.setPadding(dp(c,4),dp(c,4),dp(c,4),dp(c,8));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(c,4),dp(c,4),dp(c,4),dp(c,4));line.addView(tile,lp);
                GradientDrawable stroke=shape(c,p.panel,14);stroke.setStroke(dp(c,mode==selected?2:1),mode==selected?p.accent:p.line);tile.setBackground(stroke);
                LinearLayout inside=new LinearLayout(c);
                if(mode==Theme87.SYSTEM){inside.addView(themeMini(c,Theme87.LIGHT),new LinearLayout.LayoutParams(0,-1,1));inside.addView(themeMini(c,Theme87.DARK),new LinearLayout.LayoutParams(0,-1,1));}
                else inside.addView(themeMini(c,mode),new LinearLayout.LayoutParams(-1,-1));
                tile.addView(inside,new LinearLayout.LayoutParams(-1,dp(c,90)));
                TextView label=text(c,(mode==selected?"✓  ":"")+names[j],14,p.ink);label.setGravity(Gravity.CENTER);label.setPadding(0,dp(c,8),0,0);tile.addView(label);
                tile.setContentDescription(names[j]);tile.setOnClickListener(v->{Preferences84.put(c,Option.THEME,mode);refresh.run();});
            }
            list.addView(line);
        }
        return list;
    }
    private static LinearLayout themeMini(Context c,int mode){
        int bg=Appearance85.preview(mode,0xff06151e,Appearance85.BG),panel=Appearance85.preview(mode,0xff13252f,Appearance85.PANEL),
            ink=Appearance85.preview(mode,0xffeef2f5,Appearance85.INK),line=Appearance85.preview(mode,0xff243640,Appearance85.LINE);
        int accent=Theme87.accent(mode,Identity89.resolve(c,Preferences84.get(c,Option.ACCENT),Theme87.isLight(c,mode)),0xff82c8f2);
        LinearLayout l=column(c);l.setPadding(dp(c,8),dp(c,8),dp(c,8),dp(c,8));l.setBackground(shape(c,bg,10));
        View h=new View(c);h.setBackground(shape(c,ink,4));l.addView(h,new LinearLayout.LayoutParams(dp(c,36),dp(c,5)));
        LinearLayout box=new LinearLayout(c);box.setGravity(Gravity.CENTER_VERTICAL);box.setPadding(dp(c,6),0,dp(c,6),0);box.setBackground(shape(c,panel,6));
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(c,27));bp.topMargin=dp(c,8);l.addView(box,bp);
        View icon=new View(c);icon.setBackground(shape(c,accent,8));box.addView(icon,new LinearLayout.LayoutParams(dp(c,12),dp(c,12)));
        View text=new View(c);text.setBackground(shape(c,ink,3));LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,dp(c,4),1);tp.setMarginStart(dp(c,6));box.addView(text,tp);
        View nav=new View(c);nav.setBackground(shape(c,line,8));LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,dp(c,12));np.topMargin=dp(c,8);l.addView(nav,np);return l;
    }
    private static void heading(LinearLayout parent,Context c,Palette p,String s){
        TextView t=text(c,s,13,p.muted);t.setPaddingRelative(dp(c,8),dp(c,14),dp(c,8),dp(c,7));parent.addView(t);
    }
    private static void open(Context c,int start){
        Dialog dialog=new Dialog(c);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Palette initial=new Palette(c);boolean ar=arabic(c);
        LinearLayout root=column(c);root.setBackgroundColor(initial.bg);root.setLayoutDirection(ar?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
        LinearLayout header=line(c);TextView title=text(c,ar?"الإعدادات":"Settings",20,initial.ink);title.setTypeface(null,Typeface.BOLD);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        TextView done=text(c,ar?"تم":"Done",16,initial.accent);done.setPadding(dp(c,12),dp(c,8),dp(c,12),dp(c,8));done.setOnClickListener(v->dialog.dismiss());header.addView(done);root.addView(header);
        TextView restart=text(c,ar?"تطبيق التغييرات • إعادة التشغيل":"Apply changes • Restart",16,initial.accent);
        restart.setGravity(Gravity.CENTER);restart.setMinimumHeight(dp(c,48));restart.setPadding(dp(c,12),dp(c,6),dp(c,12),dp(c,6));
        restart.setFocusable(true);root.addView(restart);
        Configuration cfg=c.getResources().getConfiguration();boolean wide=cfg.screenWidthDp>=760 && cfg.orientation==Configuration.ORIENTATION_LANDSCAPE;
        LinearLayout body=new LinearLayout(c);body.setOrientation(wide?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
        ScrollView navScroll=new ScrollView(c);LinearLayout nav=column(c);nav.setPadding(dp(c,12),dp(c,4),dp(c,12),dp(c,4));navScroll.addView(nav);
        body.addView(navScroll,wide?new LinearLayout.LayoutParams(dp(c,230),-1):new LinearLayout.LayoutParams(-1,dp(c,196)));
        ScrollView scroll=new ScrollView(c);LinearLayout detail=column(c);detail.setPadding(dp(c,16),dp(c,8),dp(c,16),dp(c,18));scroll.addView(detail);
        body.addView(scroll,wide?new LinearLayout.LayoutParams(0,-1,1):new LinearLayout.LayoutParams(-1,0,1));
        int[] section={start};Runnable[] show=new Runnable[1];
        restart.setOnClickListener(v->Restart88.prompt(c,ar,show[0]));
        show[0]=()->{
            Palette p=new Palette(c);
            root.setBackgroundColor(p.bg);title.setTextColor(p.ink);done.setTextColor(p.accent);
            restart.setTextColor(p.accent);restart.setBackground(shape(c,Theme87.mix(p.panel,p.accent,.12f),12));
            restart.setVisibility(Restart88.pending(c)?View.VISIBLE:View.GONE);
            if(dialog.getWindow()!=null)dialog.getWindow().setBackgroundDrawable(new ColorDrawable(p.bg));
            nav.removeAllViews();detail.removeAllViews();
            for(int i=0;i<AR.length;i++){final int n=i;TextView t=text(c,ar?AR[i]:EN[i],15,i==section[0]?p.accent:p.ink);icon(t,ICON[i],i==section[0]?p.accent:p.muted);
                t.setMinimumHeight(dp(c,46));t.setPaddingRelative(dp(c,12),dp(c,8),dp(c,12),dp(c,8));if(i==section[0])t.setBackground(shape(c,p.panel,12));
                t.setOnClickListener(v->{section[0]=n;show[0].run();scroll.scrollTo(0,0);});nav.addView(t);}
            TextView h=text(c,ar?AR[section[0]]:EN[section[0]],23,p.ink);h.setTypeface(null,Typeface.BOLD);detail.addView(h);
            fill86(detail,c,p,ar,section[0],show[0]);
            if(dialog.isShowing())Restart88.offer(c,ar,show[0]);
        };
        show[0].run();dialog.setContentView(root);dialog.show();
        Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawable(new ColorDrawable(new Palette(c).bg));w.setLayout(-1,-1);}
    }
    private static final Option[][] RESET86={
        {Option.THEME,Option.ACCENT,Option.FONT,Option.RADIUS,Option.POSTER,Option.GRID,Option.NAV_OPACITY,Option.NAV_SIZE,Option.BANNER,Option.STORY,Option.EPISODE,Option.ANIMATION,Option.FLOATING_NAV,Option.CONTINUE_SIZE},
        {Option.VOLUME,Option.BRIGHTNESS,Option.BOOST,Option.AUTO_BRIGHTNESS,Option.VOLUME_SENSITIVITY,Option.BRIGHTNESS_SENSITIVITY,Option.EDGE,Option.HOLD,Option.HOLD_ENABLED,Option.SWAP_SIDES,Option.SHOW_QUALITY,Option.SHOW_SUBTITLES,Option.SHOW_SPEED,Option.SHOW_LOCK,Option.MODERN_PLAYER,Option.MODERN_QUALITY,Option.SEEK_CHOICES_LOW,Option.SEEK_CHOICES_HIGH},
        {Option.SEASON_QUALITY,Option.DOWNLOAD_QUALITY,Option.REMEMBER_DOWNLOAD,Option.LAST_DOWNLOAD,Option.DIRECT_DOWNLOAD,Option.DOWNLOAD_SUBTITLE_LANGUAGE,Option.SUBTITLE_NOTIFICATIONS,Option.DOWNLOAD_WAIT_ENABLED,Option.DOWNLOAD_WAIT_SECONDS,Option.DOWNLOAD_WAIT_LOW,Option.DOWNLOAD_WAIT_HIGH},
        {Option.LOGO_LANGUAGE,Option.HOME_CONTINUE,Option.SHOW_BACKDROP,Option.SHOW_LOGO,Option.SHOW_STILLS}
    };
    private static void fill86(LinearLayout detail,Context c,Palette p,boolean ar,int section,Runnable refresh){
        if(section==0){
            fill(detail,c,p,ar,4,refresh);fold(detail,c,p,ar? "أحجام الواجهة والتخطيط":"Interface sizes and layout",body->fill(body,c,p,ar,5,refresh));
        }else if(section==1){
            LinearLayout nativeGroup=group(c,p);heading(detail,c,p,ar?"التشغيل":"Playback");detail.addView(nativeGroup);
            String current=Settings86.quality(c);
            row(nativeGroup,c,p,ar?"الجودة المفضلة للتشغيل":"Preferred playback quality",current==null?"":current,()->{
                int[] values={240,360,480,720,1080,2160};
                String[] labels={"240p","360p","480p","720p","1080p","2160p"};
                int selected=-1;for(int j=0;j<labels.length;j++)if(labels[j].equals(current)||String.valueOf(values[j]).equals(current))selected=j;
                new SettingsDialog88.Builder(c).setTitle(ar?"جودة التشغيل المفضلة":"Preferred playback quality")
                    .setSingleChoiceItems(labels,selected,(d,w)->{try{Settings86.quality(c,values[w]);refresh.run();}catch(Throwable e){feedback86(c,ar?"تعذر تغيير الجودة":"Unable to set quality");}})
                    .setNegativeButton(ar?"إلغاء":"Cancel",null).show();
            });
            divider(nativeGroup,c,p);
            LinearLayout r=line(c);TextView t=text(c,ar?"تشغيل الحلقة التالية تلقائياً":"Autoplay next episode",16,p.ink);
            r.addView(t,new LinearLayout.LayoutParams(0,-2,1));Switch sw=new Switch(c);sw.setChecked(Settings86.autoplay(c));sw.setContentDescription(t.getText());tintSwitch(sw,p);r.addView(sw);
            sw.setOnCheckedChangeListener((b,on)->{try{Settings86.autoplay(c,on);}catch(Throwable e){CrashLog.note("Settings86 autoplay unavailable");}});
            nativeGroup.addView(r);
            divider(nativeGroup,c,p);
            row(nativeGroup,c,p,ar?"خيارات التقديم والترجيع":"Seek interval choices",
                SeekChoices90.current(c).size()+(ar?" خيارات":" choices"),15,()->editSeek(c,p,ar,refresh));
            heading(detail,c,p,ar?"يستخدم المشغل تفضيل الجودة الأصلي ويتذكر اختيارك اليدوي؛ إن لم تتوفر الجودة يختار التطبيق جودته الأصلية البديلة.":"Native player remembers your manual quality; if unavailable, its original fallback is used.");
            fill(detail,c,p,ar,0,refresh);
            fold(detail,c,p,ar?"مظهر المشغل والأزرار":"Player appearance and shortcuts",body->fill(body,c,p,ar,6,refresh));
        }else if(section==2){
            fill(detail,c,p,ar,1,refresh);
        }else if(section==3){
            fill(detail,c,p,ar,2,refresh);
        }else{
            fill(detail,c,p,ar,3,refresh);
        }
        if(section<RESET86.length){
            heading(detail,c,p,ar?"إدارة القسم":"Section management");LinearLayout g=group(c,p);detail.addView(g);
            row(g,c,p,ar?"استعادة تخصيصات هذا القسم":"Reset this section's customizations","",()->new SettingsDialog88.Builder(c)
                .setTitle(ar?"استعادة تخصيصات القسم؟":"Reset section preferences?")
                .setMessage(ar?"تعود خيارات الباتش فقط؛ إعدادات سينمانا الأصلية والتنزيلات لا تتغير.":"Only patch preferences reset; native settings and downloads stay unchanged.")
                .setPositiveButton(ar?"استعادة":"Reset",(d,w)->{Preferences84.resetSection(c,RESET86[section]);if(section==1)SwipeGestures.clearBoost84();refresh.run();})
                .setNegativeButton(ar?"إلغاء":"Cancel",null).show());
        }
    }
    private static void editSeek(Context c,Palette p,boolean ar,Runnable refresh){
        java.util.TreeSet<Integer> draft=new java.util.TreeSet<>(SeekChoices90.current(c));
        LinearLayout root=column(c),list=group(c,p);
        TextView hint=text(c,ar?"تظهر هذه الخيارات في المشغل والإعدادات العامة. القيمة الحالية تبقى مؤقتاً حتى تختار غيرها.":"These choices appear in the player and General settings. The active value remains until you choose another.",14,p.muted);
        hint.setPadding(0,0,0,dp(c,10));root.addView(hint);
        LinearLayout add=line(c);add.setPadding(0,0,0,dp(c,8));root.addView(add);
        android.widget.EditText input=new android.widget.EditText(c);
        input.setSingleLine(true);input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(2)});
        input.setHint(ar?"من 1 إلى 60 ثانية":"1–60 seconds");input.setTextColor(p.ink);input.setHintTextColor(p.muted);
        input.setBackgroundTintList(ColorStateList.valueOf(p.accent));add.addView(input,new LinearLayout.LayoutParams(0,-2,1));
        TextView plus=text(c,ar?"إضافة":"Add",16,p.accent);icon(plus,13,p.accent);
        plus.setPaddingRelative(dp(c,12),dp(c,12),dp(c,8),dp(c,12));plus.setFocusable(true);add.addView(plus);
        root.addView(list);
        Runnable update=()->rebuildSeek(list,c,p,ar,draft);
        plus.setOnClickListener(v->{
            try{
                int seconds=Integer.parseInt(input.getText().toString().trim());
                if(seconds<1||seconds>60||draft.contains(seconds)||draft.size()>=SeekChoices90.MAX)
                    throw new IllegalArgumentException();
                draft.add(seconds);input.setText("");input.setError(null);update.run();
            }catch(Exception e){input.setError(ar?"أدخل قيمة جديدة من 1 إلى 60 (12 خياراً كحد أقصى)":"Enter a new value from 1 to 60 (max 12 choices)");}
        });
        TextView reset=text(c,ar?"استعادة القائمة الأصلية":"Restore original choices",15,p.accent);reset.setPadding(0,dp(c,12),0,dp(c,12));root.addView(reset);reset.setFocusable(true);
        reset.setOnClickListener(v->{draft.clear();draft.addAll(SeekChoices90.defaults());update.run();});
        update.run();
        SettingsDialog88 d=new SettingsDialog88.Builder(c).setTitle(ar?"خيارات التقديم والترجيع":"Seek interval choices").setView(root)
            .setPositiveButton(ar?"حفظ":"Save",null).setNegativeButton(ar?"إلغاء":"Cancel",null).create();
        d.show();d.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener(v->{
            try{SeekChoices90.save(c,draft);d.dismiss();refresh.run();}
            catch(Exception e){feedback86(c,ar?"تعذر حفظ القائمة":"Unable to save choices");}
        });
    }
    private static void rebuildSeek(LinearLayout list,Context c,Palette p,boolean ar,java.util.TreeSet<Integer> draft){
        list.removeAllViews();
        for(int sec:draft){
            if(list.getChildCount()>0)divider(list,c,p);
            LinearLayout r=line(c);TextView label=text(c,sec+(ar?" ثانية":" sec"),16,p.ink);r.addView(label,new LinearLayout.LayoutParams(0,-2,1));
            TextView remove=text(c,ar?"إزالة":"Remove",14,p.accent);icon(remove,14,p.accent);remove.setPadding(dp(c,6),dp(c,8),dp(c,6),dp(c,8));
            remove.setFocusable(true);r.addView(remove);remove.setOnClickListener(v->{
                if(draft.size()==1){feedback86(c,ar?"أبقِ خياراً واحداً على الأقل":"Keep at least one choice");return;}
                draft.remove(sec);rebuildSeek(list,c,p,ar,draft);
            });list.addView(r);
        }
    }
    private static String delayLabel102(int seconds,boolean ar){
        if(!ar)return seconds+(seconds==1?" second":" seconds");
        return seconds==1?"ثانية واحدة":seconds==2?"ثانيتان":seconds+(seconds>=3&&seconds<=10?" ثوانٍ":" ثانية");
    }
    private static void chooseDelay102(Context c,Palette p,boolean ar,Runnable refresh){
        if(!DownloadGap102.enabled(c))return;
        java.util.List<Integer> values=DownloadGap102.choices(c);
        String[] labels=new String[values.size()];
        int selected=values.indexOf(DownloadGap102.selected(c));
        for(int i=0;i<labels.length;i++)labels[i]=delayLabel102(values.get(i),ar);
        new SettingsDialog88.Builder(c).setTitle(ar?"مدة الانتظار":"Wait duration")
            .setSingleChoiceItems(labels,selected,(d,w)->{
                try{DownloadGap102.select(c,values.get(w));refresh.run();}
                catch(Throwable e){feedback86(c,ar?"تعذر حفظ مدة الانتظار":"Unable to save delay");}
            })
            .setNeutralButton(ar?"تعديل الأوقات":"Edit times",(d,w)->editDelay102(c,p,ar,refresh))
            .setNegativeButton(ar?"إلغاء":"Cancel",null).show();
    }
    private static void editDelay102(Context c,Palette p,boolean ar,Runnable refresh){
        if(!DownloadGap102.enabled(c))return;
        java.util.TreeSet<Integer> draft=new java.util.TreeSet<>(DownloadGap102.choices(c));
        int[] selected={DownloadGap102.selected(c)};
        LinearLayout root=column(c),list=group(c,p);
        LinearLayout add=line(c);add.setPadding(0,0,0,dp(c,8));root.addView(add);
        android.widget.EditText input=new android.widget.EditText(c);
        input.setSingleLine(true);input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(2)});
        input.setHint(ar?"من 1 إلى 60 ثانية":"1–60 seconds");input.setTextColor(p.ink);input.setHintTextColor(p.muted);
        input.setBackgroundTintList(ColorStateList.valueOf(p.accent));add.addView(input,new LinearLayout.LayoutParams(0,-2,1));
        TextView plus=text(c,ar?"إضافة":"Add",16,p.accent);icon(plus,13,p.accent);
        plus.setPaddingRelative(dp(c,12),dp(c,12),dp(c,8),dp(c,12));plus.setFocusable(true);add.addView(plus);
        root.addView(list);
        Runnable update=()->rebuildDelay102(list,c,p,ar,draft,selected);
        plus.setOnClickListener(v->{
            try{
                int seconds=Integer.parseInt(input.getText().toString().trim());
                if(seconds<1||seconds>60||!draft.add(seconds))throw new IllegalArgumentException();
                input.setText("");input.setError(null);update.run();
            }catch(Exception e){input.setError(ar?"أدخل وقتاً جديداً من 1 إلى 60 ثانية":"Enter a new delay from 1 to 60 seconds");}
        });
        TextView reset=text(c,ar?"استعادة القائمة الأصلية":"Restore original choices",15,p.accent);
        reset.setPadding(0,dp(c,12),0,dp(c,12));root.addView(reset);reset.setFocusable(true);
        reset.setOnClickListener(v->{draft.clear();draft.addAll(DownloadGap102.defaults());selected[0]=DownloadGap102.DEFAULT_SELECTED;update.run();});
        update.run();
        SettingsDialog88 d=new SettingsDialog88.Builder(c).setTitle(ar?"تعديل الأوقات":"Edit times").setView(root)
            .setPositiveButton(ar?"تم":"Done",null)
            .setNegativeButton(ar?"إلغاء":"Cancel",(dlg,w)->chooseDelay102(c,p,ar,refresh)).create();
        d.show();d.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener(v->{
            try{DownloadGap102.save(c,draft,selected[0]);d.dismiss();refresh.run();chooseDelay102(c,new Palette(c),ar,refresh);}
            catch(Exception e){feedback86(c,ar?"تعذر حفظ القائمة":"Unable to save choices");}
        });
    }
    private static void rebuildDelay102(LinearLayout list,Context c,Palette p,boolean ar,java.util.TreeSet<Integer> draft,int[] selected){
        list.removeAllViews();
        for(int sec:draft){
            if(list.getChildCount()>0)divider(list,c,p);
            LinearLayout r=line(c);
            TextView label=text(c,delayLabel102(sec,ar),16,sec==selected[0]?p.accent:p.ink);
            r.addView(label,new LinearLayout.LayoutParams(0,-2,1));
            TextView remove=text(c,ar?"إزالة":"Remove",14,p.accent);icon(remove,14,p.accent);
            remove.setPadding(dp(c,6),dp(c,8),dp(c,6),dp(c,8));remove.setFocusable(true);r.addView(remove);
            remove.setEnabled(draft.size()>1);remove.setAlpha(draft.size()>1?1f:.4f);
            remove.setOnClickListener(v->{
                if(draft.size()==1)return;
                draft.remove(sec);
                // If the chosen value disappears, use the smallest remaining value.
                if(selected[0]==sec)selected[0]=draft.first();
                rebuildDelay102(list,c,p,ar,draft,selected);
            });list.addView(r);
        }
    }
    private static void feedback86(Context c,String message){android.widget.Toast.makeText(c,message,android.widget.Toast.LENGTH_LONG).show();}
    private static void export86(Context c,boolean ar){
        try{
            String raw=Settings86.exportPrefs(c);
            android.content.ClipboardManager cb=(android.content.ClipboardManager)c.getSystemService(Context.CLIPBOARD_SERVICE);
            if(cb==null)throw new IllegalStateException();
            cb.setPrimaryClip(android.content.ClipData.newPlainText("Cinemana settings",raw));
            feedback86(c,ar?"تم نسخ إعدادات الباتش؛ احفظ النص في مكان آمن.":"Patch settings copied; keep the text somewhere safe.");
        }catch(Exception e){feedback86(c,ar?"تعذر نسخ الإعدادات":"Unable to export settings");}
    }
    private static void import86(Context c,boolean ar,Runnable refresh){
        android.widget.EditText input=new android.widget.EditText(c);input.setMinLines(4);input.setMaxLines(9);Palette p=new Palette(c);input.setTextColor(p.ink);input.setHintTextColor(p.muted);input.setBackgroundTintList(ColorStateList.valueOf(p.accent));
        input.setHint(ar?"الصق نص النسخة الاحتياطية":"Paste backup text");
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(16384)});
        SettingsDialog88 d=new SettingsDialog88.Builder(c).setTitle(ar?"استيراد إعدادات الباتش":"Import patch settings").setView(input)
            .setPositiveButton(ar?"استيراد":"Import",null).setNegativeButton(ar?"إلغاء":"Cancel",null).create();
        d.show();d.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener(v->{
            try{Settings86.importPrefs(c,input.getText().toString());SwipeGestures.clearBoost84();d.dismiss();refresh.run();
                feedback86(c,ar?"تم الاستيراد. أغلق التطبيق وافتحه.":"Imported. Reopen the app to apply all changes.");}
            catch(Exception e){input.setError(ar?"نسخة غير صالحة؛ لم تتغير الإعدادات":"Invalid backup; settings unchanged");}
        });
    }
    private static void cache86(LinearLayout detail,Context c,Palette p,boolean ar,Runnable refresh){
        heading(detail,c,p,ar?"الكاش المحلي للصور":"Local artwork cache");LinearLayout g=group(c,p);detail.addView(g);
        long bytes=TmdbImages.imageCacheSize86(c);
        String size=bytes<0?(ar?"غير متاح":"Unavailable"):String.format(java.util.Locale.ROOT,"%.1f MB",bytes/1048576.0);
        row(g,c,p,ar?"مسح كاش الصور المؤقتة":"Clear temporary artwork cache",size,()->new SettingsDialog88.Builder(c)
            .setTitle(ar?"مسح كاش الصور؟":"Clear artwork cache?")
            .setMessage(ar?"تُحذف الصور المؤقتة الخاصة بالباتش فقط. تبقى التنزيلات والبيانات والكاش الخارجي كما هي. قد تعود الصور مع الطلبات الجارية.":"Only temporary patch image files are cleared. Downloads, data and shared cache stay intact. In-flight requests may repopulate the cache.")
            .setPositiveButton(ar?"مسح":"Clear",(d,w)->{
                new Thread(()->{int count;try{count=TmdbImages.clearImages86(c.getApplicationContext());}catch(Throwable e){count=-1;}final int result=count;new android.os.Handler(android.os.Looper.getMainLooper()).post(()->{
                    feedback86(c,result<0?(ar?"تعذر مسح الكاش":"Unable to clear cache"):(ar?"الملفات المحذوفة: ":"Files removed: ")+result);refresh.run();});},"morphe-cache86").start();
            }).setNegativeButton(ar?"إلغاء":"Cancel",null).show());
        String recent=TmdbImages.recentTitle86();String token=TmdbImages.recentToken86();
        if(!recent.isEmpty()){
            divider(g,c,p);
            row(g,c,p,ar?"تحديث بيانات صور آخر عمل":"Refresh last opened title's artwork data",recent,()->new SettingsDialog88.Builder(c)
                .setTitle(recent).setMessage(ar?"مسح بيانات الصور المحلية لهذا العمل فقط. أعد فتح صفحة العمل. قد يستمر الكاش الخارجي بتقديم الصور القديمة إلى انتهاء صلاحيته.":"Invalidate local artwork metadata only. Reopen details. Shared cache may still serve older metadata until expiry.")
                .setPositiveButton(ar?"تحديث محلي":"Refresh locally",(d,w)->{
                    boolean found;try{found=TmdbImages.refreshRecent86(c,token);}catch(Throwable e){found=false;}
                    feedback86(c,found?(ar?"تم مسح بيانات الصور المحلية":"Local artwork metadata invalidated"):(ar?"لا توجد مطابقة محلية محفوظة لهذا العمل":"No saved identity for this title"));
                }).setNegativeButton(ar?"إلغاء":"Cancel",null).show());
        }else heading(detail,c,p,ar?"افتح صفحة عمل أولاً لتظهر إمكانية تحديث بيانات صوره هنا.":"Open a title first to enable targeted local artwork refresh.");
    }
    private static void fill(LinearLayout detail,Context c,Palette p,boolean ar,int section,Runnable refresh){
        LinearLayout g=group(c,p);
        if(section==0){
            heading(detail,c,p,ar?"السحب":"Swipes");detail.addView(g);
            toggle(g,c,p,ar?"إيماءة الصوت":"Volume gesture",Option.VOLUME,refresh);divider(g,c,p);
            toggle(g,c,p,ar?"إيماءة السطوع":"Brightness gesture",Option.BRIGHTNESS,refresh);divider(g,c,p);
            toggle(g,c,p,ar?"عكس جهتي الصوت والسطوع":"Swap volume and brightness sides",Option.SWAP_SIDES,refresh);divider(g,c,p);
            toggle(g,c,p,ar?"رفع الصوت إلى 150%":"Volume boost to 150%",Option.BOOST,refresh);divider(g,c,p);
            toggle(g,c,p,ar?"السطوع التلقائي عند الحد الأدنى":"Auto brightness at minimum",Option.AUTO_BRIGHTNESS,refresh);divider(g,c,p);
            String[] sensitivity=ar?new String[]{"مرتفعة","عادية","منخفضة"}:new String[]{"High","Normal","Low"};
            choice(g,c,p,ar?"حساسية الصوت":"Volume sensitivity",Option.VOLUME_SENSITIVITY,new int[]{60,80,100},sensitivity,refresh);divider(g,c,p);
            choice(g,c,p,ar?"حساسية السطوع":"Brightness sensitivity",Option.BRIGHTNESS_SENSITIVITY,new int[]{60,80,100},sensitivity,refresh);divider(g,c,p);
            choice(g,c,p,ar?"المسافة عن الحواف":"Edge margin",Option.EDGE,new int[]{16,28,40},new String[]{"16 dp","28 dp","40 dp"},refresh);
            heading(detail,c,p,ar?"الضغط المطوّل":"Hold to speed");g=group(c,p);detail.addView(g);
            toggle(g,c,p,ar?"التسريع بالضغط المطوّل":"Hold to speed",Option.HOLD_ENABLED,refresh);divider(g,c,p);
            choice(g,c,p,ar?"سرعة الضغط المطوّل":"Hold speed",Option.HOLD,new int[]{125,150,175,200,250,300},new String[]{"1.25×","1.5×","1.75×","2×","2.5×","3×"},refresh);
        }else if(section==1){
            heading(detail,c,p,ar?"الجودة الافتراضية للموسم":"Default season quality");detail.addView(g);
            choice(g,c,p,ar?"تنزيل الموسم":"Season downloads",Option.SEASON_QUALITY,new int[]{240,360,480,720,1080,2160},new String[]{"240p","360p","480p","720p","1080p","2160p"},refresh);
            heading(detail,c,p,ar?"الحلقات والأفلام":"Movies and individual episodes");g=group(c,p);detail.addView(g);
            choice(g,c,p,ar?"جودة التنزيل المفضلة":"Preferred download quality",Option.DOWNLOAD_QUALITY,new int[]{0,240,360,480,720,1080,2160},ar?new String[]{"بدون تفضيل","240p","360p","480p","720p","1080p","2160p"}:new String[]{"No preference","240p","360p","480p","720p","1080p","2160p"},refresh);
            divider(g,c,p);toggle(g,c,p,ar?"تذكر آخر جودة تنزيل":"Remember last download quality",Option.REMEMBER_DOWNLOAD,refresh);
            divider(g,c,p);toggle(g,c,p,ar?"التنزيل دون قائمة الجودات":"Download without quality menu",Option.DIRECT_DOWNLOAD,refresh);
            heading(detail,c,p,ar?"ينزّل الفيلم أو الحلقة بالجودة المفضلة بعد الضغط على تنزيل. إذا لم تتوفر أو تعددت الخيارات، تظهر القائمة. تذكر آخر جودة له الأولوية عند تفعيله.":"After tapping Download, use the preferred quality. If missing or ambiguous, show the menu. Remember last quality takes priority when enabled.");
            heading(detail,c,p,ar?"طابور التنزيلات":"Download queue");g=group(c,p);detail.addView(g);
            toggle(g,c,p,ar?"الانتظار بين التنزيلات":"Wait between downloads",Option.DOWNLOAD_WAIT_ENABLED,15,refresh);
            if(DownloadGap102.enabled(c)){
                divider(g,c,p);
                row(g,c,p,ar?"مدة الانتظار":"Wait duration",delayLabel102(DownloadGap102.selected(c),ar),15,()->chooseDelay102(c,p,ar,refresh));
            }
            heading(detail,c,p,ar?"الترجمة في التنزيلات":"Downloaded subtitles");g=group(c,p);detail.addView(g);
            choice(g,c,p,ar?"لغة الترجمة المراد تنزيلها":"Download subtitle language",Option.DOWNLOAD_SUBTITLE_LANGUAGE,
                new int[]{0,1,2},ar?new String[]{"جميع الترجمات","العربية فقط","الإنجليزية فقط"}:new String[]{"All subtitles","Arabic only","English only"},refresh);
            divider(g,c,p);toggle(g,c,p,ar?"إشعارات اكتمال تنزيل الترجمة":"Subtitle download completion notifications",Option.SUBTITLE_NOTIFICATIONS,refresh);
            heading(detail,c,p,ar?"يؤثر اختيار اللغة على التنزيلات الجديدة فقط. لا تتغير الترجمة المحروقة أو المشاهدة عبر الإنترنت.":"Language choice affects new downloads only. Embedded subtitles and online playback are unchanged.");
        }else if(section==2){
            heading(detail,c,p,ar?"الصور":"Artwork");detail.addView(g);
            choice(g,c,p,ar?"لغة Clear Logo المفضلة":"Preferred Clear Logo language",Option.LOGO_LANGUAGE,new int[]{0,1},ar?new String[]{"العربية ثم الإنجليزية","الإنجليزية ثم العربية"}:new String[]{"Arabic then English","English then Arabic"},refresh);
            divider(g,c,p);toggle(g,c,p,ar?"صور TMDb السينمائية":"TMDb cinematic backdrops",Option.SHOW_BACKDROP,refresh);
            divider(g,c,p);toggle(g,c,p,ar?"إظهار Clear Logo":"Show Clear Logo",Option.SHOW_LOGO,refresh);
            divider(g,c,p);toggle(g,c,p,ar?"صور حلقات TMDb":"TMDb episode stills",Option.SHOW_STILLS,refresh);
            heading(detail,c,p,ar?"الصفحة الرئيسية":"Home");g=group(c,p);detail.addView(g);
            toggle(g,c,p,ar?"إظهار قسم متابعة المشاهدة":"Show Continue watching shelf",Option.HOME_CONTINUE,refresh);
            heading(detail,c,p,ar?"استخدم زر إعادة التشغيل لتطبيق تغييرات الصور. الصور الأصلية تبقى متاحة.":"Use Restart to apply artwork changes. Native images remain available.");
            cache86(detail,c,p,ar,refresh);
        }else if(section==3){
            heading(detail,c,p,ar?"التشخيص والتفضيلات":"Diagnostics and preferences");detail.addView(g);
            row(g,c,p,ar?"نسخ إعدادات الباتش والثيم":"Copy patch settings and theme","",()->export86(c,ar));divider(g,c,p);
            row(g,c,p,ar?"استيراد إعدادات الباتش":"Import patch settings","",()->import86(c,ar,refresh));divider(g,c,p);
            row(g,c,p,ar?"تصدير سجل التشخيص":"Export diagnostic log","",()->Diagnostic78.export(c,ar));divider(g,c,p);
            row(g,c,p,ar?"استعادة إعدادات التخصيص":"Reset customization settings","",()->new SettingsDialog88.Builder(c)
                .setTitle(ar?"استعادة الإعدادات؟":"Reset preferences?")
                .setMessage(ar?"تعود خيارات التخصيص فقط إلى قيمها الأصلية، دون حذف التنزيلات أو الحساب أو الكاش.":"Only customization preferences return to defaults; downloads, account and cache are untouched.")
                .setPositiveButton(ar?"استعادة":"Reset",(d,w)->{try{Preferences84.reset(c);SwipeGestures.clearBoost84();refresh.run();}catch(Throwable e){CrashLog.note("Settings84 reset: "+e.getClass().getSimpleName());}})
                .setNegativeButton(ar?"إلغاء":"Cancel",null).show());
        }else if(section==4){
            heading(detail,c,p,ar?"الثيم":"Theme");
            detail.addView(themeTiles(c,p,ar,refresh));
            heading(detail,c,p,ar?"لون التمييز":"Accent color");g=group(c,p);detail.addView(g);
            swatches(g,c,p,refresh);
            if(android.os.Build.VERSION.SDK_INT>=31){
                divider(g,c,p);
                row(g,c,p,"Material You",Preferences84.get(c,Option.ACCENT)==Identity89.DYNAMIC?(ar?"مفعّل":"On"):(ar?"غير مفعّل":"Off"),()->{
                    Preferences84.put(c,Option.ACCENT,Preferences84.get(c,Option.ACCENT)==Identity89.DYNAMIC?Identity89.DEFAULT:Identity89.DYNAMIC);
                    refresh.run();
                });
            }
            heading(detail,c,p,ar?"معاينة فورية للهوية اللونية. تطبق الألوان في المشغل وبقية الواجهة بعد إعادة فتحها. Material You يتبع ألوان خلفية النظام (Android 12+).":"Preview the shared app and player palette. Restart the interface to apply it. Material You follows system wallpaper colors (Android 12+).");
            if(android.os.Build.VERSION.SDK_INT<30)heading(detail,c,p,ar?"تلوين موارد التطبيق الأصلية يحتاج Android 11 أو أحدث.":"Native resource colors require Android 11 or newer.");
            else if(Theme87.status().startsWith("fallback"))heading(detail,c,p,ar?"تعذر تلوين موارد التطبيق على هذا الجهاز. تبقى الألوان الأصلية متاحة؛ راجع سجل التشخيص.":"Native resource override unavailable; original colors remain available. See diagnostics.");
        }else if(section==5){
            detail.addView(g);
            choice(g,c,p,ar?"حجم الخط داخل سينمانا":"Cinemana font size",Option.FONT,new int[]{90,100,110,115},new String[]{"90%","100%","110%","115%"},refresh);divider(g,c,p);
            choice(g,c,p,ar?"استدارة البطاقات المعدلة":"Customized card corners",Option.RADIUS,new int[]{75,100,125},new String[]{"75%","100%","125%"},refresh);divider(g,c,p);
            choice(g,c,p,ar?"حجم البوسترات بالرئيسية":"Home poster size",Option.POSTER,new int[]{85,100,115},new String[]{"85%","100%","115%"},refresh);divider(g,c,p);
            choice(g,c,p,ar?"حجم بطاقات متابعة المشاهدة":"Continue watching card size",Option.CONTINUE_SIZE,new int[]{80,90,100,110,125},new String[]{"80%","90%","100%","110%","125%"},refresh);divider(g,c,p);
            choice(g,c,p,ar?"أعمدة الأعمال (أفقي)":"Works columns (landscape)",Option.GRID,new int[]{4,5,6},new String[]{"4","5","6"},refresh);divider(g,c,p);
            toggle(g,c,p,ar?"شريط التنقل العائم":"Floating navigation",Option.FLOATING_NAV,refresh);divider(g,c,p);
            choice(g,c,p,ar?"شفافية شريط التنقل":"Navigation opacity",Option.NAV_OPACITY,new int[]{160,200,230,255},new String[]{"63%","78%","90%","100%"},refresh);divider(g,c,p);
            choice(g,c,p,ar?"حجم شريط التنقل":"Navigation size",Option.NAV_SIZE,new int[]{95,100,115},new String[]{"95%","100%","115%"},refresh);divider(g,c,p);
            choice(g,c,p,ar?"ارتفاع البانر":"Banner height",Option.BANNER,new int[]{90,100,115},new String[]{"90%","100%","115%"},refresh);divider(g,c,p);
            choice(g,c,p,ar?"أسطر القصة":"Story lines",Option.STORY,new int[]{2,3,5,0},ar?new String[]{"2","3","5","كاملة"}:new String[]{"2","3","5","Full"},refresh);divider(g,c,p);
            choice(g,c,p,ar?"حجم بطاقة الحلقة":"Episode card size",Option.EPISODE,new int[]{85,100,115},new String[]{"85%","100%","115%"},refresh);divider(g,c,p);
            choice(g,c,p,ar?"حركات الواجهات المعدلة":"Custom animations",Option.ANIMATION,new int[]{100,70,0},ar?new String[]{"عادية","سريعة","تقليل الحركة"}:new String[]{"Normal","Fast","Reduced motion"},refresh);
            heading(detail,c,p,ar?"100% يعني الحجم الحالي حسب خط النظام، ولا يعدل إعدادات النظام. استخدم زر إعادة التشغيل بعد التغيير.":"100% follows the current system font without changing it. Use Restart after changes.");
        }else if(section==6){
            heading(detail,c,p,ar?"ألوان المشغل تتبع هوية التطبيق.":"Player colors follow the app identity.");
            detail.addView(g);
            toggle(g,c,p,ar?"زر الجودة الإضافي":"Quality shortcut",Option.SHOW_QUALITY,refresh);divider(g,c,p);
            toggle(g,c,p,ar?"زر الترجمة الإضافي":"Subtitle shortcut",Option.SHOW_SUBTITLES,refresh);divider(g,c,p);
            toggle(g,c,p,ar?"زر السرعة الإضافي":"Speed shortcut",Option.SHOW_SPEED,refresh);divider(g,c,p);
            toggle(g,c,p,ar?"زر القفل الإضافي":"Lock shortcut",Option.SHOW_LOCK,refresh);divider(g,c,p);
            heading(detail,c,p,ar?"التوافق (خيارات سابقة)":"Compatibility (existing options)");g=group(c,p);detail.addView(g);
            toggle(g,c,p,ar?"قائمة المشغل الحديثة":"Modern player menu",Option.MODERN_PLAYER,refresh);divider(g,c,p);
            toggle(g,c,p,ar?"قائمة الجودة الحديثة":"Modern quality menu",Option.MODERN_QUALITY,refresh);
            heading(detail,c,p,ar?"تبقى أزرار التشغيل الأساسية متاحة. تُطبق التغييرات عند إعادة فتح التطبيق.":"Core playback controls remain available. Changes apply on reopening the app.");
        }
    }
}
