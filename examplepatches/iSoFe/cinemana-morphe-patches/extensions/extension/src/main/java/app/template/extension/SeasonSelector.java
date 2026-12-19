package app.template.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Path;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.PathShape;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.TreeMap;

/** Reuse the native episodes heading as the dropdown anchor; original TabLayout and pager remain intact. */
public final class SeasonSelector {
    private static final String MODEL = "com.shabakaty.cinemana.domain.models.local.VideoModel";
    private static final String PREFIX = "com.shabakaty.downloader.";
    private SeasonSelector() {}

    /** l15.i binds the season list separately from kl1.i. Read after its original binding completes. */
    public static void onBind(final Object binding) {
        try {
            Object anchor = field(binding, "M");
            if (!(anchor instanceof View)) return;
            final View tabs = (View) anchor;
            NativeAccent89.tabs(tabs);
            Configuration c = tabs.getResources().getConfiguration();
            if (c.smallestScreenWidthDp < 600 || c.orientation != Configuration.ORIENTATION_LANDSCAPE) return;
            tabs.post(new Runnable() {
                @Override public void run() {
                    try {
                        View root = ancestor(tabs, "video_info_root");
                        if (root == null) return;
                        State s = state(root, true);
                        if (s != null) {
                            s.read(binding, null);
                            root.invalidate(); // DetailsLayout's pre-draw guard applies geometry
                        }
                    } catch (Throwable e) { log(tabs, "bind", e); }
                }
            });
        } catch (Throwable ignored) {}
    }

    /** The parent bind provides the current model even before the season LiveData has a list. */
    static void capture(View root, Object parentBinding, Object model) {
        try {
            State s = state(root, true);
            Object seasonBinding = field(parentBinding, "g0");
            if (s != null && seasonBinding != null) s.read(seasonBinding, model);
        } catch (Throwable e) { log(root, "capture", e); }
    }

    static boolean available(View root) {
        State s = state(root, false);
        return s != null && s.binding != null && !s.unsupported;
    }

    /** Geometry guard: only mutate a view if its native binding actually changed it. */
    static boolean show(View root) {
        State s = state(root, false);
        return s != null && s.show();
    }

    static boolean restore(View root) {
        State s = state(root, false);
        return s != null && s.restore();
    }

    /** Native external-season information result already selected the model. Move only the pager. */
    static void syncPage(View root, int season) {
        try {
            State s = state(root, false);
            if (s == null || s.pager == null || !root.isAttachedToWindow()
                    || s.unsupported || !s.seasons.containsKey(season)) return;
            s.pager.getClass().getMethod("c", int.class, boolean.class).invoke(s.pager, season - 1, false);
            s.selected = season;
            s.anchor.setText(s.label(season));
        } catch (Throwable e) { log(root, "external page", e); }
    }

    private static final class State {
        final View root;
        final TextView anchor;
        final Context ctx;
        final TreeMap<Integer, List<SeasonChoice.Episode>> seasons = new TreeMap<>();
        Object binding;
        View pager;
        int selected = -1;
        boolean unsupported;
        boolean styled;
        int originalMargin;
        Drawable originalBackground;
        Drawable[] originalIcons;
        int ps, pt, pe, pb, originalGravity, originalMinWidth;
        float originalTextSize;
        CharSequence originalText;
        Typeface originalTypeface;
        PopupWindow popup;
        int selectionSerial;
        final View.OnClickListener click = new View.OnClickListener() {
            @Override public void onClick(View v) {
                try { open(); } catch (Throwable e) { log(v, "menu", e); }
            }
        };

        State(View root, TextView anchor) {
            this.root = root; this.anchor = anchor; ctx = anchor.getContext();
        }

        void read(Object nextBinding, Object fallbackModel) {
            binding = nextBinding;
            Object p = field(binding, "N");
            if (p instanceof View) pager = (View) p;
            Object current = payload(field(binding, "P"));
            if (!isModel(current)) current = fallbackModel;
            if (isModel(current)) {
                int n = number(field(current, "season"));
                if (n > 0) selected = n;
            }
            Object data = payload(field(binding, "O"));
            seasons.clear();
            unsupported = false;
            if (data == null) return; // loading, not an error
            if (!(data instanceof Collection<?>)) { unsupported = true; return; }
            for (Object item : (Collection<?>) data) {
                if (!isModel(item)) continue;
                int season = number(field(item, "season"));
                int episode = number(field(item, "episodeNummer"));
                // Native sz3 creates season position+1. Fall back to its native tabs if
                // nonstandard season numbering cannot be represented safely by that pager.
                if (season < 1) { unsupported = true; continue; }
                if (episode < 1 || TmdbImages.field(item, "nb").isEmpty()) continue;
                Object status = field(item, "status");
                boolean watched = Boolean.TRUE.equals(field(status, "s"));
                Object progressValue = field(status, "x");
                long progress = progressValue instanceof Number ? ((Number) progressValue).longValue() : 0L;
                List<SeasonChoice.Episode> list = seasons.get(season);
                if (list == null) { list = new ArrayList<>(); seasons.put(season, list); }
                list.add(new SeasonChoice.Episode(item, episode, watched, progress));
            }
            int expected = 1;
            for (Integer n : seasons.keySet()) if (n != expected++) unsupported = true;
            if (!seasons.isEmpty() && !seasons.containsKey(selected)) selected = seasons.firstKey();
        }

        boolean show() {
            boolean changed = false;
            if (!styled) {
                styled = true;
                originalBackground = anchor.getBackground();
                originalIcons = anchor.getCompoundDrawablesRelative();
                originalText = anchor.getText();
                originalTypeface = anchor.getTypeface();
                originalTextSize = anchor.getTextSize();
                originalGravity = anchor.getGravity();
                originalMinWidth = anchor.getMinWidth();
                ps = anchor.getPaddingStart(); pt = anchor.getPaddingTop();
                pe = anchor.getPaddingEnd(); pb = anchor.getPaddingBottom();
                ViewGroup.LayoutParams lp = anchor.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams)
                    originalMargin = ((ViewGroup.MarginLayoutParams) lp).topMargin;
                anchor.setBackground(shape(0x20FFFFFF, 0x55FFFFFF, 22));
                anchor.setPaddingRelative(dp(16), 0, dp(13), 0);
                anchor.setMinWidth(dp(140));
                anchor.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                anchor.setTextSize(14);
                anchor.setTypeface(Typeface.DEFAULT_BOLD);
                anchor.setCompoundDrawablesRelative(null, null, chevron(), null);
                anchor.setCompoundDrawablePadding(dp(11));
                anchor.setOnClickListener(click);
                changed = true;
            }
            ViewGroup.LayoutParams lp = anchor.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams
                    && ((ViewGroup.MarginLayoutParams) lp).topMargin != dp(10)) {
                ((ViewGroup.MarginLayoutParams) lp).topMargin = dp(10);
                anchor.setLayoutParams(lp);
                changed = true;
            }
            String label = selected > 0 ? label(selected) : seasonWord();
            if (!label.contentEquals(anchor.getText())) { anchor.setText(label); changed = true; }
            boolean enabled = !seasons.isEmpty() && !unsupported;
            if (anchor.isClickable() != enabled) anchor.setClickable(enabled);
            if (anchor.isFocusable() != enabled) anchor.setFocusable(enabled);
            if (anchor.getVisibility() != View.VISIBLE) {
                anchor.setVisibility(View.VISIBLE);
                changed = true;
            }
            return changed;
        }

        boolean restore() {
            if (!styled) return false;
            styled = false;
            selectionSerial++;
            if (popup != null) popup.dismiss();
            anchor.setOnClickListener(null);
            anchor.setClickable(false);
            anchor.setFocusable(false);
            anchor.setBackground(originalBackground);
            anchor.setPaddingRelative(ps, pt, pe, pb);
            anchor.setMinWidth(originalMinWidth);
            anchor.setGravity(originalGravity);
            anchor.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, originalTextSize);
            anchor.setTypeface(originalTypeface);
            anchor.setCompoundDrawablesRelative(originalIcons[0], originalIcons[1], originalIcons[2], originalIcons[3]);
            anchor.setText(originalText);
            ViewGroup.LayoutParams lp = anchor.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) lp).topMargin = originalMargin;
                anchor.setLayoutParams(lp);
            }
            return true;
        }

        void open() {
            if (!styled || binding == null) return;
            // Re-read the application's authoritative status/list on each menu opening.
            read(binding, null);
            if (unsupported || seasons.isEmpty()) return;
            if (popup != null && popup.isShowing()) { popup.dismiss(); return; }
            LinearLayout list = new LinearLayout(ctx);
            list.setOrientation(LinearLayout.VERTICAL);
            list.setPadding(dp(5), dp(5), dp(5), dp(5));
            for (final int n : seasons.keySet()) {
                TextView row = new TextView(ctx);
                row.setText(label(n) + (n == selected ? "   ✓" : ""));
                row.setTextColor(anchor.getCurrentTextColor());
                row.setTextSize(14);
                row.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                row.setPaddingRelative(dp(13), 0, dp(13), 0);
                if (n == selected) row.setBackground(shape(0x22FFFFFF, 0, 10));
                list.addView(row, new LinearLayout.LayoutParams(-1, dp(44)));
                row.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (popup != null) popup.dismiss();
                        select(n);
                    }
                });
            }
            ScrollView scroller = new ScrollView(ctx);
            scroller.setFillViewport(false);
            scroller.addView(list, new ViewGroup.LayoutParams(-1, -2));
            int base = DetailsHero.pageColor(ctx);
            int menuColor = 0xFF000000 | (Math.min(255, ((base >> 16) & 255) + 22) << 16)
                    | (Math.min(255, ((base >> 8) & 255) + 22) << 8)
                    | Math.min(255, (base & 255) + 22);
            popup = new PopupWindow(scroller, Math.max(anchor.getWidth(), dp(184)),
                    dp(Math.min(310, 10 + 44 * seasons.size())), true);
            popup.setBackgroundDrawable(shape(menuColor, 0x30FFFFFF, 14));
            popup.setOutsideTouchable(true);
            popup.setElevation(dp(8));
            popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED);
            popup.showAsDropDown(anchor, 0, dp(6), Gravity.START);
        }

        void select(int n) {
            try {
                // Re-read on selection too: a status/list may have changed while the popup was open.
                read(binding, null);
                if (unsupported) return;
                SeasonChoice.Episode choice = SeasonChoice.choose(seasons.get(n));
                if (choice == null || pager == null) return;
                Object adapter = call(pager, "getAdapter");
                if (adapter == null) return;
                int count = ((Number) call(adapter, "getItemCount")).intValue();
                if (n < 1 || n > count || count != seasons.size()) return;
                // l15.i itself calls jl3.b(view) to find the parent details fragment.
                ClassLoader loader = root.getClass().getClassLoader();
                Class<?> helper = Class.forName(PREFIX + "jl3", false, loader);
                Method find = helper.getMethod("b", View.class);
                find.setAccessible(true);
                Object fragment = find.invoke(null, pager);
                if (fragment == null || !Class.forName(PREFIX + "d15", false, loader).isInstance(fragment)) return;
                String currentId = TmdbImages.field(call(fragment, "j2"), "nb");
                String targetId = TmdbImages.field(choice.model, "nb");
                if (currentId.isEmpty() || targetId.isEmpty()) return;
                int token = ++selectionSerial;
                // The native name/duration click is c32.a(VideoModel, View).
                // d15.l2 is a PLAY request even when the episode is different.
                // Dispatch from the currently attached season before changing pages, if possible.
                boolean done = targetId.equals(currentId) ||
                        dispatchInfo(pager, fragment, find, choice);
                Method changePage = pager.getClass().getMethod("c", int.class, boolean.class);
                changePage.setAccessible(true);
                changePage.invoke(pager, n - 1, false);
                selected = n;
                anchor.setText(label(n));
                if (!done) retryInfo(token, fragment, find, choice, currentId, 6);
            } catch (Throwable e) { log(anchor, "select", e); }
        }

        boolean dispatchInfo(View source, Object parent, Method find, SeasonChoice.Episode choice)
                throws Exception {
            if (source == null || !source.isAttachedToWindow()) return false;
            int id = ctx.getResources().getIdentifier("video_info_episodes_recycler", "id", ctx.getPackageName());
            if (id != 0 && source.getId() == id) {
                Object season = find.invoke(null, source);
                ClassLoader loader = root.getClass().getClassLoader();
                if (season != null && Class.forName(PREFIX + "c32", false, loader).isInstance(season)
                        && call(season, "i2") == parent) {
                    Method info = season.getClass().getMethod("a", Class.forName(MODEL, false, loader), View.class);
                    info.setAccessible(true);
                    info.invoke(season, choice.model, source);
                    DebugLog.log(ctx, "Season38: information episode " + choice.number);
                    return true;
                }
            }
            if (source instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) source;
                for (int i = 0; i < group.getChildCount(); i++)
                    if (dispatchInfo(group.getChildAt(i), parent, find, choice)) return true;
            }
            return false;
        }

        void retryInfo(final int token, final Object parent, final Method find,
                       final SeasonChoice.Episode choice, final String previous, final int remaining) {
            if (remaining <= 0) {
                DebugLog.log(ctx, "Season38: information fragment unavailable; no playback attempted");
                return;
            }
            pager.postDelayed(new Runnable() {
                @Override public void run() {
                    try {
                        if (token != selectionSerial || !styled || !root.isAttachedToWindow()
                                || !pager.isAttachedToWindow() || find.invoke(null, pager) != parent) return;
                        String live = TmdbImages.field(call(parent, "j2"), "nb");
                        if (!previous.equals(live)) return; // another selection won
                        if (!dispatchInfo(pager, parent, find, choice))
                            retryInfo(token, parent, find, choice, previous, remaining - 1);
                    } catch (Throwable e) { log(anchor, "information", e); }
                }
            }, 75);
        }

        String seasonWord() {
            int id = ctx.getResources().getIdentifier("txt_season", "string", ctx.getPackageName());
            if (id != 0) return ctx.getString(id);
            return anchor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? "الموسم" : "Season";
        }
        String label(int n) { return seasonWord() + " " + n; }
        int dp(int n) { return Math.round(n * ctx.getResources().getDisplayMetrics().density); }
        GradientDrawable shape(int color, int border, int radius) {
            GradientDrawable d = new GradientDrawable();
            d.setColor(color); d.setCornerRadius(dp(radius));
            if (border != 0) d.setStroke(dp(1), border);
            return d;
        }
        Drawable chevron() {
            Path path = new Path();
            path.moveTo(3, 6); path.lineTo(8, 11); path.lineTo(13, 6);
            ShapeDrawable d = new ShapeDrawable(new PathShape(path, 16, 16));
            Paint paint = d.getPaint();
            paint.setColor(anchor.getCurrentTextColor());
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(1.7f);
            paint.setStrokeCap(Paint.Cap.ROUND); paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setAntiAlias(true);
            d.setBounds(0, 0, dp(17), dp(17));
            return d;
        }
    }

    private static State state(View root, boolean create) {
        View heading = byName(root, "video_info_episodes_txt");
        if (!(heading instanceof TextView)) return null;
        int key = heading.getId();
        if (key == View.NO_ID) return null;
        Object old = heading.getTag(key);
        if (old instanceof State) return (State) old;
        if (!create || old != null) return null;
        State s = new State(root, (TextView) heading);
        heading.setTag(key, s);
        return s;
    }

    private static Object payload(Object liveData) {
        if (liveData == null) return null;
        try { return field(call(liveData, "getValue"), "b"); }
        catch (Throwable ignored) { return null; }
    }
    private static Object call(Object o, String name) throws Exception {
        Method method = o.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(o);
    }
    private static boolean isModel(Object o) { return o != null && MODEL.equals(o.getClass().getName()); }
    private static int number(Object o) {
        try { return Integer.parseInt(String.valueOf(o)); } catch (Exception e) { return -1; }
    }
    private static Object field(Object o, String name) {
        if (o == null) return null;
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) try {
            Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(o);
        } catch (NoSuchFieldException ignored) {} catch (Throwable e) { return null; }
        return null;
    }
    private static View byName(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }
    private static View ancestor(View v, String name) {
        int id = v.getResources().getIdentifier(name, "id", v.getContext().getPackageName());
        for (View current = v; current != null; ) {
            if (current.getId() == id) return current;
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return null;
    }
    private static void log(View v, String what, Throwable error) {
        try { DebugLog.log(v.getContext(), "Season38 " + what + ": " + error.getClass().getSimpleName()); }
        catch (Throwable ignored) {}
    }
}
