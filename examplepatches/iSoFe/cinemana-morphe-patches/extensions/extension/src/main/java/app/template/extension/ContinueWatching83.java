package app.template.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

/** Only a private account-scoped recency index; playback position is always read from native Room. */
public final class ContinueWatching83 {
    private static final String P = "com.shabakaty.downloader.";
    private static final String MODEL = "com.shabakaty.cinemana.domain.models.local.VideoModel";
    private static final String ROW = "morphe83_continue_row", BUTTON = "morphe83_continue_button";
    private static final int LIMIT = 24;
    private static final String HIDDEN="hidden97";
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final java.util.WeakHashMap<TextView, Detail> DETAILS = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<LinearLayout, Object> HOME = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<LinearLayout, String> HOME_OWNER = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<LinearLayout, String> HOME_CONTENT = new java.util.WeakHashMap<>();
    private ContinueWatching83() {}

    private static Field field(Object o, String n) throws Exception {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            try { Field f = c.getDeclaredField(n); f.setAccessible(true); return f; }
            catch (NoSuchFieldException ignored) {}
        }
        throw new NoSuchFieldException(n);
    }
    private static Object get(Object o, String n) {
        try { return field(o,n).get(o); } catch (Throwable e) { return null; }
    }
    private static String str(Object o, String n) {
        Object a = get(o,n); return a instanceof String ? (String)a : "";
    }
    private static long lng(Object o, String n) {
        Object a = get(o,n); return a instanceof Number ? ((Number)a).longValue() : 0;
    }
    private static Object call(Object o, String n, Class<?>[] types, Object... args) throws Exception {
        Method m = o.getClass().getMethod(n, types); m.setAccessible(true); return m.invoke(o,args);
    }
    private static Object call(Object o,String n) throws Exception { return call(o,n,new Class<?>[0]); }
    private static Class<?> type(Object o,String n) throws Exception {
        return Class.forName(n,false,o.getClass().getClassLoader());
    }
    private static Object fragment(View v) throws Exception {
        Method m=Class.forName(P+"jl3", false, v.getContext().getClassLoader()).getMethod("b", View.class);
        m.setAccessible(true); return m.invoke(null,v);
    }
    private static Object cases(Object fragment) throws Exception { return get(call(fragment,"c2"),"i"); }
    private static String owner(Object cases) {
        try {
            Object u=get(cases,"b");
            if (!Boolean.TRUE.equals(call(u,"isLoggedIn"))) return "";
            String id=(String)call(u,"getUserId");
            if (id==null || id.trim().isEmpty() || id.equals("0")) return "";
            byte[] hash=MessageDigest.getInstance("SHA-256").digest(id.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder b=new StringBuilder(64); for(byte x:hash) {b.append(Character.forDigit((x&255)>>>4,16));b.append(Character.forDigit(x&15,16));}
            return b.toString();
        } catch(Throwable e) { return ""; }
    }
    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences("morphe_continue83", Context.MODE_PRIVATE);
    }
    // IO thread only. Switching account (including logout) discards the previous index.
    private static LinkedHashMap<String,String> index(Context c,String scope) {
        SharedPreferences p=prefs(c);
        LinkedHashMap<String,String> m=new LinkedHashMap<>();
        if (!scope.equals(p.getString("owner",""))) {
            p.edit().clear().putString("owner",scope).apply(); return m;
        }
        if(scope.isEmpty()) return m;
        try {
            JSONArray a=new JSONArray(p.getString("items","[]"));
            for(int i=0;i<a.length() && i<LIMIT;i++) {
                JSONObject row=a.getJSONObject(i);
                String key=row.getString("group"), id=row.getString("id");
                if(!key.isEmpty() && !id.isEmpty()) m.put(key,id);
            }
        } catch(Exception ignored) {}
        return m;
    }
    private static void save(Context c,String scope,LinkedHashMap<String,String> m) throws Exception {
        JSONArray a=new JSONArray();
        int skip=Math.max(0,m.size()-LIMIT), i=0;
        for(java.util.Map.Entry<String,String> v:m.entrySet()) {
            if(i++<skip) continue;
            a.put(new JSONObject().put("group",v.getKey()).put("id",v.getValue()));
        }
        prefs(c).edit().putString("owner",scope).putString("items",a.toString()).apply();
    }
    // Same account namespace as the index; suppression never removes a detail resume entry.
    private static JSONObject hidden(Context c){
        try{return new JSONObject(prefs(c).getString(HIDDEN,"{}"));}catch(Exception e){return new JSONObject();}
    }
    private static void saveHidden(Context c,JSONObject h,LinkedHashMap<String,String> idx){
        java.util.Iterator<String> it=h.keys();
        while(it.hasNext())if(!idx.containsKey(it.next()))it.remove();
        prefs(c).edit().putString(HIDDEN,h.toString()).apply();
    }
    private static String group(Object m) {
        return ContinuePolicy83.group(str(m,"kind"),str(m,"nb"),str(m,"rootSeries"),str(m,"season"),str(m,"episodeNummer"));
    }
    /** Observation only; never consumes, delays or replaces the native save coroutine. */
    public static void progress(Object playerVm,Object model,long position) {
        try {
            Object c=get(playerVm,"n");
            Object ctx=get(get(c,"e"),"a");
            if(!(ctx instanceof Context)) return;
            Context app=((Context)ctx).getApplicationContext();
            String scope=owner(c), key=group(model), id=str(model,"nb");
            if(scope.isEmpty() || key.isEmpty() || position<=0) return;
            IO.execute(() -> {
                try {
                    if(!scope.equals(owner(c))) return;
                    LinkedHashMap<String,String> m=index(app,scope);
                    JSONObject h=hidden(app);JSONObject hiddenEntry=h.optJSONObject(key);
                    if(hiddenEntry!=null&&ContinueShelf97.resumeAfterRemoval(hiddenEntry.optString("id"),
                            hiddenEntry.optLong("pos"),id,position)){
                        h.remove(key);saveHidden(app,h,m);
                    }
                    // Repeated save from same episode need not rewrite the index.
                    String last=null; for(String k:m.keySet()) last=k;
                    if(key.equals(last) && id.equals(m.get(key))) return;
                    m.remove(key); m.put(key,id); save(app,scope,m);
                    while(m.size()>LIMIT)m.remove(m.keySet().iterator().next());
                    if(h.length()>0)saveHidden(app,h,m);
                    DebugLog.log(app,"Continue83 observed native playback");
                } catch(Throwable ignored) {}
            });
        } catch(Throwable ignored) {}
    }
    private static final class Entry {
        final String key,id,kind,root,season,episode,en,ar,year,poster,medium,thumb,imdb;
        final long pos,total; final boolean watched;
        Entry(Object v,Object s) {
            id=str(v,"r"); kind=str(v,"B"); root=str(v,"Q");
            season=str(v,"C"); episode=str(v,"K");
            key=ContinuePolicy83.group(kind,id,root,season,episode); en=str(v,"s"); ar=str(v,"t"); year=str(v,"A");
            poster=str(v,"G"); medium=str(v,"H"); thumb=str(v,"a0"); imdb=str(v,"P");
            total=ContinuePolicy83.duration(str(v,"O")); pos=lng(s,"videoProgress");
            watched=Boolean.TRUE.equals(get(s,"watched"));
        }
        boolean partial(){return ("1".equals(kind)|| (ContinuePolicy83.number(season)>0&&ContinuePolicy83.number(episode)>0)) && ContinuePolicy83.partial(pos,total,watched);}
        boolean complete(){return ContinuePolicy83.complete(pos,total,watched);}
        String name(boolean arabic) { return arabic ? (ar.isEmpty()?en:ar) : (en.isEmpty()?ar:en); }
        // Minimal native navigation argument; never copy qualities, video/stream URL or playback state.
        Object navigationModel(Object host) throws Exception {
            Object m=type(host,MODEL).getConstructor().newInstance();
            String[][] fields={{"nb",id},{"kind",kind},{"rootSeries",root},{"season",season},
                {"episodeNummer",episode},{"enTitle",en},{"arTitle",ar},{"year",year},
                {"imdbUrlRef",imdb},{"imgObjUrl",poster},{"imgMediumThumbObjUrl",medium},{"imgThumbObjUrl",thumb}};
            for(String[] pair:fields) field(m,pair[0]).set(m,pair[1]);
            return m;
        }
    }
    private static Entry read(Object c,String key,String id) {
        try {
            Object v=call(get(c,"c"),"t",new Class<?>[]{String.class},id);
            Object s=call(get(c,"d"),"a",new Class<?>[]{String.class},id);
            if(v==null || s==null || !id.equals(str(s,"videoId")) || !id.equals(str(v,"r"))) return null;
            Entry e=new Entry(v,s);
            return key.equals(e.key) ? e : null;
        } catch(Throwable e) { return null; }
    }
    private static boolean landscape(View v) {
        Configuration c=v.getResources().getConfiguration();
        return c.smallestScreenWidthDp>=600 && c.orientation==Configuration.ORIENTATION_LANDSCAPE;
    }
    private static boolean ar(View v) { return "ar".equals(v.getResources().getConfiguration().getLocales().get(0).getLanguage()); }
    private static View byName(View v,String n) {
        int id=v.getResources().getIdentifier(n,"id",v.getContext().getPackageName());
        return id==0?null:v.findViewById(id);
    }
    public static void homeAttached(Object adapter,Object holder) {
        try {
            Object binding=get(holder,"a"), f=get(adapter,"a");
            Object slider=get(binding,"M"), dots=get(binding,"N");
            if(slider instanceof View && dots instanceof View && f!=null &&
                    slider.getClass().getName().equals("com.shabakaty.cinemana.ui.home_fragment.SliderView")) {
                View v=(View)slider; v.post(() -> home(f,v,(View)dots));
            }
        } catch(Throwable ignored) {}
    }
    public static void homeResume(Object f) {
        Runnable refresh=() -> {
            try {
                View root=(View)call(f,"getView"); if(root==null)return;
                try{SeasonDownload.restoreHome100(root.getContext(),call(f,"c2"));}catch(Throwable ignored){}
                View slider=byName(root,"home_page_slider_recycler");
                if(slider!=null) home(f,slider,byName(root,"pageIndicatorView"));
            } catch(Throwable ignored) {}
        };
        MAIN.post(refresh); MAIN.postDelayed(refresh,650L);
    }
    private static void home(Object f,View slider,View dots) {
        try {
            if(!type(f,P+"vt1").isInstance(f) || !slider.isAttachedToWindow() || !(slider.getParent() instanceof LinearLayout) || dots==null ||
                dots.getParent()!=slider.getParent()) return;
            LinearLayout parent=(LinearLayout)slider.getParent();
            View old=parent.findViewWithTag(ROW);
            Object ticket=new Object(); HOME.put(parent,ticket);
            Object c=cases(f); String scope=owner(c); Context app=slider.getContext().getApplicationContext();
            try{SeasonDownload.restoreHome100(app,call(f,"c2"));}catch(Throwable ignored){}
            boolean supported=landscape(slider)&&Preferences84.enabled(app,Preferences84.Option.HOME_CONTINUE);
            if(!supported||scope.isEmpty()||!scope.equals(HOME_OWNER.get(parent))){
                if(old!=null)old.setVisibility(View.GONE);
                ShelfNotice98.dismiss(parent);
            }
            HOME_OWNER.put(parent,scope);
            IO.execute(() -> {
                try {
                    if(!scope.equals(owner(c)))return;
                    LinkedHashMap<String,String> idx=index(app,scope);
                    if(!supported || scope.isEmpty())return;
                    JSONObject suppressed=hidden(app);
                    List<Entry> data=new ArrayList<>();
                    List<String> keys=new ArrayList<>(idx.keySet());
                    for(int i=keys.size()-1;i>=0;i--) {
                        String key=keys.get(i); Entry e=read(c,key,idx.get(key));
                        if(e!=null && e.partial() && !suppressed.has(key)) data.add(e);
                    }
                    MAIN.post(() -> {
                        try {
                            if(HOME.get(parent)!=ticket || !parent.isAttachedToWindow() || !landscape(slider) || !Preferences84.enabled(app,Preferences84.Option.HOME_CONTINUE) ||
                                    !scope.equals(owner(c))) return;
                            renderHome(parent,dots,f,c,scope,data);
                        } catch(Throwable e) { log(slider,"home render",e); }
                    });
                } catch(Throwable ignored) {}
            });
        } catch(Throwable e) { log(slider,"home",e); }
    }
    private static int dp(View v,int value){return Math.round(value*v.getResources().getDisplayMetrics().density);}
    private static TextView text(View v,String value,int size,int color,boolean bold) {
        TextView t=new TextView(v.getContext()); t.setText(value);t.setTextSize(size);t.setTextColor(Appearance85.color(color,bold?Appearance85.INK:Appearance85.MUTED));
        t.setSingleLine(true); t.setEllipsize(TextUtils.TruncateAt.END);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private static void renderHome(LinearLayout parent,View dots,Object f,Object c,String scope,List<Entry> data) throws Exception {
        View old=parent.findViewWithTag(ROW);
        int size=Preferences84.get(parent.getContext(),Preferences84.Option.CONTINUE_SIZE);
        int usable=parent.getResources().getConfiguration().screenWidthDp;
        StringBuilder signature=new StringBuilder(scope).append('|').append(size).append(':').append(usable)
            .append(':').append(ar(parent)).append(':').append(Appearance85.get(Preferences84.Option.THEME))
            .append(':').append(Appearance85.get(Preferences84.Option.ACCENT))
            .append(':').append(Preferences84.enabled(parent.getContext(),Preferences84.Option.SHOW_STILLS))
            .append(':').append(Preferences84.enabled(parent.getContext(),Preferences84.Option.SHOW_BACKDROP));
        for(Entry e:data)signature.append('|').append(e.id).append(':').append(e.pos).append(':').append(e.total);
        String content=signature.toString();
        if(old!=null && old.getVisibility()==View.VISIBLE && content.equals(HOME_CONTENT.get(parent))) {
            // Returning without progress changes should neither jump horizontally nor duplicate the row.
            if(old instanceof LinearLayout && ((LinearLayout)old).getChildCount()>1) {
                View scroll=((LinearLayout)old).getChildAt(1);
                if(scroll instanceof HorizontalScrollView && ((HorizontalScrollView)scroll).getChildCount()>0) {
                    View cards=((HorizontalScrollView)scroll).getChildAt(0);
                    if(cards instanceof LinearLayout) for(int i=0;i<((LinearLayout)cards).getChildCount();i++)
                        ((LinearLayout)cards).getChildAt(i).setEnabled(true);
                }
            }
            return;
        }
        HOME_CONTENT.put(parent,content);
        if(old!=null)parent.removeView(old);
        if(data.isEmpty())return;
        boolean arabic=ar(parent);
        LinearLayout section=new LinearLayout(parent.getContext());section.setTag(ROW);section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(parent,14),dp(parent,14),dp(parent,14),dp(parent,10));
        section.setLayoutDirection(arabic?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
        TextView heading=text(parent,arabic?"متابعة المشاهدة":"Continue watching",20,0xfff1f4f7,true);
        section.addView(heading,new LinearLayout.LayoutParams(-1,-2));
        HorizontalScrollView scroll=new HorizontalScrollView(parent.getContext());scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout cards=new LinearLayout(parent.getContext());cards.setOrientation(LinearLayout.HORIZONTAL);
        scroll.addView(cards,new FrameLayout.LayoutParams(-2,-2));
        LinearLayout.LayoutParams slp=new LinearLayout.LayoutParams(-1,-2);slp.topMargin=dp(parent,10);section.addView(scroll,slp);
        for(Entry e:data) {
            if(e.name(arabic).isEmpty())continue;
            Context ctx=parent.getContext();
            LinearLayout card=new LinearLayout(ctx);card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(ContinueShelf97.card(ctx));card.setPadding(dp(parent,3),dp(parent,3),dp(parent,3),dp(parent,3));
            int w=dp(parent,ContinueShelf97.widthDp(usable,size)),inner=w-dp(parent,6),h=inner*9/16;
            FrameLayout picture=new FrameLayout(ctx);picture.setBackground(ContinueShelf97.shape(ctx,Appearance85.color(0xff152630,Appearance85.PANEL),8,false));picture.setClipToOutline(true);
            Class<?> imageType=Class.forName("com.facebook.drawee.view.SimpleDraweeView",false,ctx.getClassLoader());
            ImageView image=(ImageView)imageType.getConstructor(Context.class).newInstance(ctx);
            image.setTag("VideoThumb"); // required by both verified native navigation routes
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            try{
                Object hierarchy=call(image,"getHierarchy");
                Class<?> scale=type(image,"com.facebook.drawee.drawable.ScalingUtils$ScaleType");
                call(hierarchy,"o",new Class<?>[]{scale},scale.getField("c").get(null)); // native FIT_CENTER
            }catch(Throwable ignored){}
            String url=e.poster.isEmpty()?e.medium:e.poster;
            if(url.startsWith("https://")||url.startsWith("http://")) {
                try { call(image,"setImageURI",new Class<?>[]{Uri.class},Uri.parse(url)); }
                catch(Throwable ignored) {}
            }
            picture.addView(image,new FrameLayout.LayoutParams(-1,-1));
            ImageView cinematic=new ImageView(ctx);cinematic.setScaleType(ImageView.ScaleType.CENTER_CROP);cinematic.setAlpha(0f);
            cinematic.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            picture.addView(cinematic,new FrameLayout.LayoutParams(-1,-1));
            try{new HomeArtwork97(cinematic,new TmdbImages.Media(e.navigationModel(f)),
                    ContinuePolicy83.number(e.season),ContinuePolicy83.number(e.episode));}catch(Throwable ignored){}
            FrameLayout track=new FrameLayout(ctx);track.setBackgroundColor(0x99000000);
            picture.addView(track,new FrameLayout.LayoutParams(-1,dp(parent,3),Gravity.BOTTOM));
            View fill=new View(ctx);fill.setBackgroundColor(Appearance85.accent(0xff82c8f2));
            track.addView(fill,new FrameLayout.LayoutParams(Math.max(0,Math.min(inner,(int)(inner*(double)e.pos/e.total))),-1,Gravity.LEFT));
            card.addView(picture,new LinearLayout.LayoutParams(-1,h));
            LinearLayout labels=new LinearLayout(ctx);labels.setOrientation(LinearLayout.VERTICAL);
            labels.setPadding(dp(parent,4),dp(parent,4),dp(parent,4),dp(parent,1));
            LinearLayout titleRow=new LinearLayout(ctx);titleRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView name=text(parent,e.name(arabic),14,0xfff1f4f7,true);
            name.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            titleRow.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            View options=new ShelfNotice98.More(ctx);
            options.setContentDescription(arabic?"خيارات "+e.name(arabic):"Options for "+e.name(arabic));
            titleRow.addView(options,new LinearLayout.LayoutParams(dp(parent,32),dp(parent,36)));
            labels.addView(titleRow,new LinearLayout.LayoutParams(-1,-2));
            long mins=(e.total-e.pos+59999)/60000;
            TextView meta=new ShelfMeta99(ctx);
            meta.setText(ContinueLabel99.format(arabic,"2".equals(e.kind),e.season,e.episode,mins));
            meta.setTextColor(Appearance85.color(0xffa5b3bf,Appearance85.MUTED));
            meta.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            meta.setTextDirection(arabic?View.TEXT_DIRECTION_RTL:View.TEXT_DIRECTION_LTR);
            meta.setPadding(0,0,0,dp(parent,2));
            labels.addView(meta,new LinearLayout.LayoutParams(-1,-2));
            card.addView(labels,new LinearLayout.LayoutParams(-1,-2));
            options.setOnClickListener(v->{
                if(!VisibleWork96.visible(card)||!card.isEnabled()||!scope.equals(owner(c)))return;
                showCardMenu(options,arabic,e,which->{
                    if(!VisibleWork96.visible(card)||!card.isEnabled()||!scope.equals(owner(c)))return;
                    if(which==2)hideEntry(parent,dots,f,c,scope,e);
                    else if(which==1)openDownload98(options,card,f,c,scope,e);
                    else openEntry(card,f,c,scope,e,1);
                });
            });
            card.setOnClickListener(v->openEntry(card,f,c,scope,e,0));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(w,-2);cp.setMarginEnd(dp(parent,10));cards.addView(card,cp);
        }
        if(cards.getChildCount()==0)return;
        parent.addView(section,parent.indexOfChild(dots)+1,new LinearLayout.LayoutParams(-1,-2));
        DebugLog.log(parent.getContext(),"Continue83 home rows="+cards.getChildCount());
    }
    private interface MenuChoice97 { void select(int which); }
    private static void showCardMenu(View anchor,boolean arabic,Entry e,MenuChoice97 choose){
        Context ctx=anchor.getContext();
        String[] items=arabic?new String[]{"عرض التفاصيل","1".equals(e.kind)?"تنزيل الفيلم":"تنزيل الحلقة","إزالة"}
            :new String[]{"View details","1".equals(e.kind)?"Download movie":"Download episode","Remove"};
        try{
            LinearLayout menu=new LinearLayout(ctx);menu.setOrientation(LinearLayout.VERTICAL);
            menu.setLayoutDirection(arabic?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
            menu.setBackground(ContinueShelf97.card(ctx));menu.setPadding(dp(anchor,10),dp(anchor,4),dp(anchor,10),dp(anchor,4));
            android.widget.PopupWindow popup=new android.widget.PopupWindow(menu,dp(anchor,240),-2,true);
            popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
            popup.setOutsideTouchable(true);popup.setElevation(dp(anchor,8));
            for(int i=0;i<items.length;i++){
                final int which=i;
                if(i!=0){View line=new View(ctx);line.setBackgroundColor(Appearance85.color(0xff30434b,Appearance85.LINE));
                    menu.addView(line,new LinearLayout.LayoutParams(-1,dp(anchor,1)));}
                TextView label=text(anchor,items[i],14,0xfff1f4f7,true);
                label.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);label.setSingleLine(false);label.setMaxLines(2);
                label.setPadding(dp(anchor,6),0,dp(anchor,6),0);
                if(i==2)label.setTextColor(Theme87.readable(0xffe66f70,Appearance85.color(0xff152630,Appearance85.PANEL)));
                menu.addView(label,new LinearLayout.LayoutParams(-1,dp(anchor,48)));
                label.setOnClickListener(v->{popup.dismiss();anchor.post(()->choose.select(which));});
            }
            popup.showAsDropDown(anchor,0,dp(anchor,4),Gravity.END);
        }catch(Throwable ignored){
            new SettingsDialog88.Builder(ctx).setTitle(e.name(arabic)).setItems(items,(d,which)->anchor.post(()->choose.select(which)))
                .setNegativeButton(arabic?"إلغاء":"Cancel",null).show();
        }
    }
    /** Fit the single metadata line to its actual measured card width, not a
     * guessed tablet size. Measure before TextView lays out to avoid wrapping,
     * clipping or the former two-row bottom at small card sizes. */
    private static final class ShelfMeta99 extends TextView {
        private final android.text.TextPaint probe=new android.text.TextPaint();
        ShelfMeta99(Context c){
            super(c);setTextSize(12);setSingleLine(true);setHorizontallyScrolling(false);
            setEllipsize(null);setIncludeFontPadding(false);setMaxLines(1);
        }
        @Override protected void onMeasure(int widthSpec,int heightSpec){
            float preferred=android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,12,
                    getResources().getDisplayMetrics());
            float target=preferred;
            if(View.MeasureSpec.getMode(widthSpec)!=View.MeasureSpec.UNSPECIFIED){
                int available=Math.max(1,View.MeasureSpec.getSize(widthSpec)-getCompoundPaddingLeft()-getCompoundPaddingRight());
                probe.set(getPaint());probe.setTextSize(preferred);
                float required=android.text.Layout.getDesiredWidth(getText(),probe);
                target=ContinueLabel99.fitPx(preferred,available,required);
            }
            if(Math.abs(getTextSize()-target)>.02f)
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,target);
            super.onMeasure(widthSpec,heightSpec);
        }
    }
    // Native navigation is unchanged for Watch and Details; Download never navigates.
    private static void openEntry(View card,Object f,Object c,String scope,Entry e,int mode){
        try{
            if(!VisibleWork96.visible(card)||!card.isEnabled()||!scope.equals(owner(c)))return;
            Object model=e.navigationModel(f);
            card.setEnabled(false);
            call(f,mode==0?"P":"a",new Class<?>[]{type(f,MODEL),View.class},model,card);
        }catch(Throwable err){card.setEnabled(true);log(card,"home open",err);}
    }
    private static void openDownload98(View anchor,View card,Object f,Object c,String scope,Entry e){
        try{
            int tab=selectedTab(card);View window=card.getRootView();
            java.util.function.BooleanSupplier active=()->tab!=0&&selectedTab(card)==tab&&window==card.getRootView()
                    &&VisibleWork96.visible(card)&&scope.equals(owner(c));
            if(!active.getAsBoolean())return;
            SeasonDownload.openShelf98(anchor,call(f,"c2"),c,e.navigationModel(f),e.name(ar(card)),active);
        }catch(Throwable err){log(card,"home download98",err);android.widget.Toast.makeText(card.getContext(),ar(card)?"تعذر تجهيز التنزيل":"Download unavailable",0).show();}
    }
    private static void hideEntry(LinearLayout parent,View dots,Object f,Object c,String scope,Entry e){
        Context app=parent.getContext().getApplicationContext();
        IO.execute(()->{
            try{
                if(!scope.equals(owner(c)))return;
                LinkedHashMap<String,String> idx=index(app,scope);
                if(!e.id.equals(idx.get(e.key)))return;
                Entry now=read(c,e.key,e.id);
                if(now==null||!now.partial())return;
                JSONObject h=hidden(app);
                String stamp=java.util.UUID.randomUUID().toString();
                h.put(e.key,new JSONObject().put("id",e.id).put("pos",now.pos).put("stamp",stamp));
                saveHidden(app,h,idx);
                MAIN.post(()->{
                    if(!parent.isAttachedToWindow()||!scope.equals(owner(c)))return;
                    showUndo(parent,dots,f,c,scope,e,stamp);
                    homeResume(f);
                });
            }catch(Throwable err){log(parent,"hide",err);}
        });
    }
    private static void showUndo(LinearLayout parent,View dots,Object f,Object c,String scope,Entry e,String stamp){
        Context app=parent.getContext().getApplicationContext();
        int tab=selectedTab(parent);View window=parent.getRootView();
        ShelfNotice98.show(parent,ar(parent),()->tab!=0&&tab==selectedTab(parent)&&window==parent.getRootView()
                &&VisibleWork96.visible(parent)&&scope.equals(owner(c)),()->IO.execute(()->{
            try{
                if(!scope.equals(owner(c)))return;
                LinkedHashMap<String,String> idx=index(app,scope);
                JSONObject h=hidden(app),item=h.optJSONObject(e.key);
                if(item!=null&&stamp.equals(item.optString("stamp"))){h.remove(e.key);saveHidden(app,h,idx);}
                MAIN.post(()->{if(parent.isAttachedToWindow()&&scope.equals(owner(c)))homeResume(f);});
            }catch(Throwable ignored){}
        }));
    }
    private static int selectedTab(View view){
        try{
            int key=view.getResources().getIdentifier("home_bottom_nav","id",view.getContext().getPackageName());
            View nav=key==0?null:view.getRootView().findViewById(key);
            return nav==null?0:((Number)call(nav,"getSelectedItemId")).intValue();
        }catch(Throwable ignored){return 0;}
    }
    private static final class Detail {
        final CharSequence original; Object ticket; String scope="",key=""; Entry entry;
        java.lang.ref.WeakReference<Object> fragment;
        long lastRead; boolean loading;
        Detail(CharSequence original){this.original=original;}
    }
    static void prepareButton(TextView b){b.setTag(BUTTON);DETAILS.put(b,new Detail(b.getText()));}
    private static Object pick(Object f,Entry e) throws Exception {
        Object current=call(f,"j2");
        if(e==null||!e.key.equals(group(current)))return null;
        if(e.partial()&&e.id.equals(str(current,"nb")))return current;
        Object data=get(call(get(call(f,"c2"),"v"),"getValue"),"b");
        if(!(data instanceof Collection<?>))return null;
        Object best=null;int rank=0;boolean ambiguous=false,moreSame=false;
        int s=ContinuePolicy83.number(e.season),ep=ContinuePolicy83.number(e.episode);
        for(Object m:(Collection<?>)data){
            if(!e.key.equals(group(m)))continue;
            if(e.partial()&&e.id.equals(str(m,"nb")))return m;
            if(!e.complete()||!"2".equals(e.kind))continue;
            int ns=ContinuePolicy83.number(str(m,"season")),ne=ContinuePolicy83.number(str(m,"episodeNummer"));
            if(ns==s&&ne>ep)moreSame=true;
            int r=ContinuePolicy83.nextRank(s,ep,ns,ne);
            if(r>rank){best=m;rank=r;ambiguous=false;}
            else if(r>0&&r==rank&&!str(m,"nb").equals(str(best,"nb")))ambiguous=true;
        }
        return ambiguous||(rank==1&&moreSame)?null:best;
    }
    static void details(View root) {
        try {
            View v=root.findViewWithTag(BUTTON);if(!(v instanceof TextView))return;
            TextView b=(TextView)v;Detail d=DETAILS.get(b);if(d==null)return;
            Object f=fragment(root);if(f==null||!type(f,P+"d15").isInstance(f))return;
            Object c=cases(f);String scope=owner(c),key=group(call(f,"j2"));
            boolean changed=!scope.equals(d.scope)||!key.equals(d.key);
            if(changed){d.entry=null;d.loading=false;d.lastRead=0;b.setText(d.original);}
            d.scope=scope;d.key=key;d.fragment=new java.lang.ref.WeakReference<>(f);
            if(d.entry!=null) update(b,d);
            long now=android.os.SystemClock.elapsedRealtime();
            if(!changed&&(d.loading||now-d.lastRead<700))return;
            Object ticket=new Object();d.ticket=ticket;d.loading=true;d.lastRead=now;
            Context app=root.getContext().getApplicationContext();
            IO.execute(() -> {
                try {
                    String id=scope.equals(owner(c))?index(app,scope).get(key):null;
                    Entry e=id==null?null:read(c,key,id);
                    MAIN.post(() -> {
                        try {
                            if(d.ticket!=ticket)return;
                            d.loading=false;
                            if(!b.isAttachedToWindow()||!scope.equals(owner(c))
                                    ||!key.equals(group(call(f,"j2"))))return;
                            d.entry=e;update(b,d);
                        } catch(Throwable err){log(b,"details render",err);}
                    });
                } catch(Throwable ignored){ MAIN.post(() -> {if(d.ticket==ticket)d.loading=false;}); }
            });
        } catch(Throwable e){log(root,"details",e);}
    }
    private static void update(TextView b,Detail d) {
        try {b.setText(d.entry!=null&&d.entry.partial()&&pick(d.fragment.get(),d.entry)!=null
                    ? (ar(b)?"متابعة المشاهدة":"Continue watching"):d.original);}
        catch(Throwable e){b.setText(d.original);}
    }
    public static void detailsResume(Object f) {
        Runnable refresh=() -> {try{View root=(View)call(f,"getView");if(root!=null){
            View v=root.findViewWithTag(BUTTON);
            if(v instanceof TextView){Detail d=DETAILS.get((TextView)v);if(d!=null){d.lastRead=0;d.loading=false;}}
            details(root);
        }}catch(Throwable ignored){}};
        MAIN.post(refresh); MAIN.postDelayed(refresh,650L);
    }
    /** Only the added custom primary button uses this; native episode buttons are untouched. */
    static boolean play(TextView b) {
        try {
            Detail d=DETAILS.get(b);if(d==null||d.entry==null||!b.isAttachedToWindow())return false;
            Object f=d.fragment.get();
            if(!d.scope.equals(owner(cases(f)))||!d.key.equals(group(call(f,"j2"))))return false;
            Object target=pick(f,d.entry);
            if(target==null){
                boolean wasContinue=!d.original.toString().contentEquals(b.getText());
                b.setText(d.original);
                return wasContinue;
            }
            if(str(target,"nb").equals(str(call(f,"j2"),"nb")))return false;
            try {call(f,"l2", new Class<?>[]{type(f,MODEL)},target);DebugLog.log(b.getContext(),"Continue83 native episode selection");return true;}
            catch(InvocationTargetException invoked){log(b,"native play",invoked);return true;}
        } catch(Throwable e){log(b,"play",e);return false;}
    }
    private static void log(View v,String event,Throwable e){
        try{DebugLog.log(v.getContext(),"Continue83 "+event+": "+e.getClass().getSimpleName());}catch(Throwable ignored){}
    }
}
