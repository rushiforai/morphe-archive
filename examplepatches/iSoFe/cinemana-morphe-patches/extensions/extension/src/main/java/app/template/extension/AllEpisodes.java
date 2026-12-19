package app.template.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.text.TextUtils;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.TreeMap;

/** Tablet landscape presentation of the native external-season dialog. */
public final class AllEpisodes {
    private AllEpisodes() {}
    private static Snapshot pending;
    private static boolean tablet(View v) {
        Configuration c = v.getResources().getConfiguration();
        return c.smallestScreenWidthDp >= 600 && c.orientation == Configuration.ORIENTATION_LANDSCAPE;
    }
    private static final class Snapshot {
        final WeakReference<View> source;
        final List<?> episodes;
        final long time = SystemClock.elapsedRealtime();
        Snapshot(View root, List<?> list) {
            source = new WeakReference<>(root); episodes = new ArrayList<>(list);
        }
    }
    /** c32.k: read the original full series before it filters to the current season. */
    public static void capture(Object fragment) {
        pending = null;
        try {
            View view = (View) call(fragment, "getView");
            if (view == null || !tablet(view)) return;
            View root = ancestor(view, "video_info_root");
            if (root == null) return;
            Object data = get(call(get(call(fragment, "a2"), "v"), "getValue"), "b");
            if (data instanceof List && !((List<?>) data).isEmpty()) {
                Snapshot next = new Snapshot(root, (List<?>) data);
                pending = next;
                view.postDelayed(() -> { if (pending == next) pending = null; }, 10000);
            }
        } catch (Throwable ignored) {}
    }
    /** f91.onViewCreated entry: run after native adapter and selected ID have been initialized. */
    public static void onCreated(Object fragment, View view) {
        if (view == null || !tablet(view)) return;
        final Snapshot snapshot = pending;
        pending = null;
        view.post(() -> {
            try { setup(fragment, snapshot); }
            catch (Throwable e) { DebugLog.log(view.getContext(), "AllEpisodes41: " + e.getClass().getSimpleName()); }
        });
    }
    private static void setup(Object fragment, Snapshot snapshot) throws Exception {
        Object binding = get(fragment, "K");
        ViewGroup root = (ViewGroup) get(binding, "M");
        TextView season = (TextView) get(binding, "N");
        ViewGroup list = (ViewGroup) get(binding, "O");
        if (root == null || list == null || season == null || !tablet(root) || !root.isAttachedToWindow()) return;
        int tag = season.getId();
        if (tag == View.NO_ID || root.getTag(tag) != null) return;
        Object live = get(call(fragment, "f2"), "j");
        Object value = call(live, "getValue");
        if (!(value instanceof List) || ((List<?>) value).isEmpty()) return;
        List<?> nativeItems = (List<?>) value;
        Object first = nativeItems.get(0);
        int initial = seasonNumber(first);
        if (initial < 0) return;
        TreeMap<Integer,List<Object>> seasons = new TreeMap<>();
        View source = null;
        List<?> all = nativeItems;
        if (snapshot != null && SystemClock.elapsedRealtime() - snapshot.time < 10000
                && contains(snapshot.episodes, id(first))) {
            source = snapshot.source.get();
            all = snapshot.episodes;
        }
        for (Object item : all) {
            int n = seasonNumber(item);
            if (n >= 0 && !id(item).isEmpty()) {
                List<Object> group = seasons.get(n);
                if (group == null) { group = new ArrayList<>(); seasons.put(n, group); }
                group.add(item);
            }
        }
        if (!seasons.containsKey(initial)) return;
        // Retain the authoritative original current-season list and its order.
        seasons.put(initial, new ArrayList<>(nativeItems));
        Context ctx = root.getContext();
        ClassLoader cl = list.getClass().getClassLoader();
        Class<?> grid = Class.forName("androidx.recyclerview.widget.GridLayoutManager", false, cl);
        Class<?> manager = Class.forName("androidx.recyclerview.widget.RecyclerView$m", false, cl);
        Object lm = grid.getConstructor(Context.class,int.class,int.class,boolean.class)
                .newInstance(ctx, 2, 1, false);
        Method set = list.getClass().getMethod("setLayoutManager", manager);
        Method setValue = live.getClass().getMethod("setValue", Object.class);
        Method dismiss = fragment.getClass().getMethod("X1");
        set.invoke(list, lm);
        State state = new State(source, seasons, initial);
        root.setTag(tag, state);
        TmdbImages.page(root, first);
        if (source != null) TmdbImages.copyPage(source, root);
        // Native bottom sheet is already expanded vertically by s45.e. Widen its window
        // and the sheet on tablets, without replacing its native navigation/dismissal.
        Object dialog = get(fragment, "C");
        if (dialog instanceof android.app.Dialog && ((android.app.Dialog)dialog).getWindow() != null)
            ((android.app.Dialog)dialog).getWindow().setLayout(-1, -1);
        ViewParent parent = root.getParent();
        if (parent instanceof View) {
            View sheet = (View) parent;
            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp != null) { lp.width = -1; sheet.setLayoutParams(lp); }
        }
        ViewGroup.LayoutParams rootLp = root.getLayoutParams();
        if (rootLp != null) { rootLp.width = -1; root.setLayoutParams(rootLp); }
        // Reparent only the existing label and RecyclerView: the native binding retains both.
        detach(season); detach(list);
        LinearLayout content = new LinearLayout(ctx);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(ctx,16),dp(ctx,8),dp(ctx,16),dp(ctx,8));
        content.setBackgroundColor(DetailsHero.pageColor(ctx));
        LinearLayout header = new LinearLayout(ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = new TextView(ctx);
        back.setText(root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? "›" : "‹");
        back.setTextColor(season.getCurrentTextColor()); back.setTextSize(32);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription(root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? "رجوع" : "Back");
        back.setOnClickListener(v -> { try { dismiss.invoke(fragment); } catch (Throwable ignored) {} });
        header.addView(back, new LinearLayout.LayoutParams(dp(ctx,48),dp(ctx,48)));
        LinearLayout titles = new LinearLayout(ctx); titles.setOrientation(LinearLayout.VERTICAL);
        TextView heading = new TextView(ctx);
        heading.setText(label(ctx,"txt_episodes","الحلقات","Episodes"));
        heading.setTextColor(season.getCurrentTextColor()); heading.setTextSize(22);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        TextView series = new TextView(ctx);
        series.setText(root.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL
                ? TmdbImages.first(TmdbImages.field(first,"arTitle"), TmdbImages.field(first,"enTitle"))
                : TmdbImages.first(TmdbImages.field(first,"enTitle"), TmdbImages.field(first,"arTitle")));
        series.setTextSize(13); series.setTextColor(Appearance85.color(0xFFB8BECF,Appearance85.MUTED));
        series.setMaxLines(1); series.setEllipsize(TextUtils.TruncateAt.END);
        titles.addView(heading); titles.addView(series);
        header.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
        season.setTextSize(14); season.setGravity(Gravity.CENTER);
        season.setPaddingRelative(dp(ctx,18),0,dp(ctx,18),0);
        season.setBackground(pill(ctx)); season.setText(seasonLabel(ctx,initial));
        header.addView(season,new LinearLayout.LayoutParams(-2,dp(ctx,40)));
        content.addView(header,new LinearLayout.LayoutParams(-1,dp(ctx,58)));
        list.setPadding(dp(ctx,4),dp(ctx,4),dp(ctx,4),dp(ctx,8));
        list.setClipToPadding(false);
        content.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        root.addView(content,new ViewGroup.LayoutParams(-1,-1));
        list.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
            public void onChildViewAdded(View p, View child) { card(list, child); }
            public void onChildViewRemoved(View p, View child) {}
        });
        for (int i=0;i<list.getChildCount();i++) card(list,list.getChildAt(i));
        season.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(ctx,season);
            for (int n : seasons.keySet()) popup.getMenu().add(0,n,0,seasonLabel(ctx,n).replace("  ▾",""))
                    .setCheckable(true).setChecked(n==state.selected);
            popup.setOnMenuItemClickListener(item -> {
                int n=item.getItemId();
                if (n==state.selected) return true;
                try {
                    // Native binding lj1.i observes this same value and updates d41
                    // via fo3.a. Do not call a playback or information action here.
                    setValue.invoke(live,new ArrayList<>(seasons.get(n)));
                    state.selected=n;
                    season.setText(seasonLabel(ctx,n));
                    list.postDelayed(() -> { if (state.selected == n) scrollTop(list); }, 350);
                } catch (Throwable e) { DebugLog.log(ctx,"AllEpisodes41 season: "+e.getClass().getSimpleName()); }
                return true;
            });
            popup.show();
        });
        DebugLog.log(ctx,"AllEpisodes41: two columns; "+seasons.size()+" seasons");
    }
    /** Native f91.a (information) still sends its own result; only synchronize the source pager. */
    public static void onInformation(Object fragment,Object model) {
        try {
            Object binding=get(fragment,"K");
            View root=(View)get(binding,"M");
            View anchor=(View)get(binding,"N");
            Object tag=root.getTag(anchor.getId());
            if (!(tag instanceof State)) return;
            View source=((State)tag).source.get();
            int n=seasonNumber(model);
            if (source!=null && n>0)
                source.post(() -> SeasonSelector.syncPage(source,n));
        } catch (Throwable ignored) {}
    }
    private static final class State {
        final WeakReference<View> source;
        final TreeMap<Integer,List<Object>> seasons;
        int selected;
        State(View v,TreeMap<Integer,List<Object>> s,int n) { source=new WeakReference<>(v); seasons=s; selected=n; }
    }
    private static void card(ViewGroup list,View child) {
        try {
            Context c=list.getContext();
            int width=list.getWidth();
            if(width<=0) width=c.getResources().getDisplayMetrics().widthPixels-dp(c,32);
            int available=width/2-dp(c,28);
            int image=Math.max(dp(c,100),Math.min(dp(c,230),Math.round(available*.44f)));
            int adjusted=Appearance85.get(Preferences84.Option.EPISODE)==100?image:Math.max(dp(c,80),Math.min(available-dp(c,12),Appearance85.scale(image,Preferences84.Option.EPISODE)));
            EpisodesRow.restructure(c,child,adjusted);
            EpisodeStills.attach(c,child);
        } catch(Throwable error) { DebugLog.log(list.getContext(),"AllEpisodes41 card: "+error.getClass().getSimpleName()); }
    }
    private static void scrollTop(ViewGroup list) {
        try {
            // Native external-season fragment uses RecyclerView.t0(int) to position the list.
            list.getClass().getMethod("t0",int.class).invoke(list,0);
        } catch(Throwable ignored) { }
    }
    private static String label(Context c,String key,String ar,String en) {
        int id=c.getResources().getIdentifier(key,"string",c.getPackageName());
        return id!=0?c.getString(id):(c.getResources().getConfiguration().getLayoutDirection()==View.LAYOUT_DIRECTION_RTL?ar:en);
    }
    private static String seasonLabel(Context c,int n) { return label(c,"txt_season","الموسم","Season")+" "+n+"  ▾"; }
    private static GradientDrawable pill(Context c) {
        GradientDrawable g=new GradientDrawable(); g.setColor(Appearance85.color(0x20FFFFFF,Appearance85.CHIP));
        g.setCornerRadius(dp(c,24)); g.setStroke(dp(c,1),Appearance85.color(0x55FFFFFF,Appearance85.LINE)); return g;
    }
    private static boolean contains(Collection<?> all,String id) {
        if(id.isEmpty()) return false;
        for(Object item:all) if(id.equals(id(item))) return true;
        return false;
    }
    private static String id(Object model) { return TmdbImages.field(model,"nb"); }
    private static int seasonNumber(Object model) {
        try { return Integer.parseInt(TmdbImages.field(model,"season")); } catch(Exception e) { return -1; }
    }
    private static int dp(Context c,int n) { return Math.round(n*c.getResources().getDisplayMetrics().density); }
    private static void detach(View view) {
        if(view.getParent() instanceof ViewGroup) ((ViewGroup)view.getParent()).removeView(view);
    }
    private static View ancestor(View v,String name) {
        int id=v.getResources().getIdentifier(name,"id",v.getContext().getPackageName());
        for(View p=v;p!=null;) {
            if(p.getId()==id) return p;
            p=p.getParent() instanceof View?(View)p.getParent():null;
        }
        return null;
    }
    private static Object get(Object o,String name) throws Exception {
        for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass()) {
            try { Field f=c.getDeclaredField(name); f.setAccessible(true); return f.get(o); }
            catch(NoSuchFieldException ignored) {}
        }
        throw new NoSuchFieldException(name);
    }
    private static Object call(Object o,String name) throws Exception {
        Method m=o.getClass().getMethod(name); m.setAccessible(true); return m.invoke(o);
    }
}
