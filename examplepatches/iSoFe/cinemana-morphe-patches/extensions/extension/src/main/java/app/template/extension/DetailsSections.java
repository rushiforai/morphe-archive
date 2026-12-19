package app.template.extension;

import android.animation.LayoutTransition;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.PointF;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

/** Cinemana 5.3.3, details page only, tablet landscape. Never replace the adapters or click listeners. */
public final class DetailsSections {
    private static final String RECYCLER = "androidx.recyclerview.widget.RecyclerView";
    private static final String LINEAR_MANAGER = "androidx.recyclerview.widget.LinearLayoutManager";
    private static final float CAST_VISIBLE = 7.5f;
    private static final float POSTERS_VISIBLE = 5.5f; // HomeLayout.POSTERS_LANDSCAPE
    private DetailsSections() {}

    // Binding executeBindings hooks: post so the original visibility/text/adapter updates run first.
    public static void onCastBind(Object binding) {
        schedule(binding, "M", true);
    }

    public static void onRelatedBind(Object binding) {
        schedule(binding, "N", false);
    }

    private static void schedule(Object binding, String fieldName, final boolean cast) {
        try {
            Object value = field(binding, fieldName);
            if (!(value instanceof ViewGroup)) return;
            final ViewGroup rv = (ViewGroup) value;
            if (!landscape(rv.getContext()) || !RECYCLER.equals(rv.getClass().getName())) return;
            if (cast ? !named(rv, "video_info_actors_recycler") : !isRelated(rv)) return;
            rv.post(new Runnable() {
                @Override public void run() {
                    try {
                        View root = ancestor(rv, "video_info_root");
                        if (root == null || !landscape(rv.getContext())) return;
                        if (!cast && !isRelated(rv)) return;
                        if (!horizontal(rv, cast)) return;
                        if (cast) castHeader(root, rv);
                        else relatedHeader(rv);
                    } catch (Throwable error) {
                        log(rv, "section: " + error);
                    }
                }
            });
        } catch (Throwable ignored) {}
    }

    /** fo3.a() limits the adapter's list with take(limit). Keep every item ALREADY supplied by the app.
     * No extra requests; the real View All button remains available. */
    public static Integer relatedLimit(View rv, java.util.List<?> items, Integer original) {
        try {
            if (original != null && isRelated(rv) && landscape(rv.getContext()) && rv instanceof ViewGroup
                    && items != null && items.size() > original && horizontal((ViewGroup) rv, false)) {
                int key = id(rv.getContext(), "videos_title");
                Object previous = rv.getTag(key);
                if (!Integer.valueOf(items.size()).equals(previous)) {
                    log(rv, "related items supplied: " + items.size() + ", original limit: " + original);
                    rv.setTag(key, Integer.valueOf(items.size()));
                }
                return null;
            }
        } catch (Throwable ignored) {}
        return original;
    }

    /** t52.i() originally reads ob4.v = staffImgThumb. ob4.u and w are staffImg and staffImgMediumThumb.
     * Choose the real image when available, without modifying the shared model or making new API calls. */
    public static String actorImage(Object actor, String thumbnail, Object binding) {
        try {
            Object root = field(binding, "O");
            if (!(root instanceof View)) return thumbnail;
            View item = (View) root;
            if (!named(item, "video_info_actor_item_root") || !landscape(item.getContext())) return thumbnail;
            for (String name : new String[]{"u", "w"}) {
                Object url = field(actor, name);
                if (url instanceof String) {
                    String s = ((String) url).trim();
                    if (s.startsWith("https://") || s.startsWith("http://")) return s;
                }
            }
        } catch (Throwable ignored) {}
        return thumbnail;
    }

    private static boolean horizontal(final ViewGroup rv, final boolean cast) throws Exception {
        final Context ctx = rv.getContext();
        Object existing = rv.getClass().getMethod("getLayoutManager").invoke(rv);
        Class<?> lm = Class.forName(LINEAR_MANAGER);
        int tag = id(ctx, cast ? "video_info_actors_recycler" : "video_info_related");
        boolean first = rv.getTag(tag) == null;
        if (first || existing == null || existing.getClass() != lm) {
            Object manager = lm.getConstructor(int.class, boolean.class).newInstance(0, false);
            rv.getClass().getMethod("setLayoutManager", lm.getSuperclass()).invoke(rv, manager);
        }
        if (first) {
            rv.setNestedScrollingEnabled(false);
            rv.setClipToPadding(false);
            ViewParent p = rv.getParent();
            if (p instanceof View) rv.setLayoutDirection(((View) p).getLayoutDirection());
            rv.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override public void onChildViewAdded(View parent, View child) {
                    try { style(rv, child, cast); }
                    catch (Throwable t) { log(rv, "card: " + t); }
                }
                @Override public void onChildViewRemoved(View parent, View child) {}
            });
            rv.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override public void onLayoutChange(View v, int l, int t, int r, int b,
                                                      int ol, int ot, int or, int ob) {
                    if (r-l != or-ol) styleChildren(rv, cast);
                }
            });
            rv.setTag(tag, Boolean.TRUE);
            log(rv, cast ? "cast row horizontal" : "related row horizontal (all supplied items)");
        }
        styleChildren(rv, cast);
        return true;
    }

    private static void styleChildren(ViewGroup rv, boolean cast) {
        for (int i = 0; i < rv.getChildCount(); i++) {
            try { style(rv, rv.getChildAt(i), cast); }
            catch (Throwable error) { log(rv, "card: " + error); }
        }
    }

    private static void style(ViewGroup rv, View item, boolean cast) throws Exception {
        Context ctx = rv.getContext();
        if (!landscape(ctx)) return;
        int screen = ctx.getResources().getDisplayMetrics().widthPixels;
        int available = rv.getWidth() > 0 ? rv.getWidth() : screen - dp(ctx, 16);
        int width = cast ? Math.max(dp(ctx, 92), Math.round(available / CAST_VISIBLE))
                : Math.round(screen / POSTERS_VISIBLE);
        View picture = byName(item, cast ? "actorItemImg" : "videoThumb");
        if (picture == null) return; // status/loading cards keep their original layout
        if (cast && !named(item, "video_info_actor_item_root")) return;
        ViewGroup.LayoutParams ip = item.getLayoutParams();
        ViewGroup.LayoutParams pp = picture.getLayoutParams();
        if (ip == null || pp == null) return;
        int h = ViewGroup.LayoutParams.WRAP_CONTENT;
        if (ip.width != width || ip.height != h) {
            ip.width = width;
            ip.height = h;
            item.setLayoutParams(ip);
        }
        if (cast) {
            // Original 4-column grid stretches a 64dp-high portrait into a very wide crop.
            int size = width - dp(ctx, 16);
            if (pp.width != size || pp.height != size) {
                pp.width = size;
                pp.height = size;
                picture.setLayoutParams(pp);
            }
            int key = id(ctx, "actorItemImg");
            View name = byName(item, "actorItemName");
            if (name instanceof TextView && picture.getTag(key) == null) {
                TextView text = (TextView) name;
                text.setTextSize(13);
                text.setMaxLines(2);
                text.setMinLines(2);
                text.setEllipsize(TextUtils.TruncateAt.END);
                text.setGravity(Gravity.CENTER);
            }
            if (picture.getTag(key) == null) {
                portraitHierarchy(picture);
                picture.setTag(key, Boolean.TRUE);
            }
        } else {
            // Same poster dimensions and native widgets as HomeLayout's 5.5-card row.
            int posterWidth = width - dp(ctx, 16);
            View card = byName(item, "cardView");
            if (card != null && card.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) card.getLayoutParams();
                if (lp.getMarginStart() != dp(ctx, 6) || lp.getMarginEnd() != dp(ctx, 10)) {
                    lp.setMarginStart(dp(ctx, 6));
                    lp.setMarginEnd(dp(ctx, 10));
                    card.setLayoutParams(lp);
                }
            }
            if (pp.width != posterWidth || pp.height != h) {
                pp.width = posterWidth;
                pp.height = h; // existing Drawee viewAspectRatio=0.660574
                picture.setLayoutParams(pp);
            }
            View metadata = byName(item, "linear_layout");
            if (metadata != null && metadata.getLayoutParams() != null
                    && metadata.getLayoutParams().height != dp(ctx, 20)) {
                ViewGroup.LayoutParams mp = metadata.getLayoutParams();
                mp.height = dp(ctx, 20);
                metadata.setLayoutParams(mp);
            }
        }
    }

    private static void portraitHierarchy(View picture) {
        // Confirmed in this APK: g=CenterCrop, h=FocusCrop; GenericDraweeHierarchy.o sets actual
        // image scale, m(2) gets the actual layer, ScaleTypeDrawable.q sets the focal point.
        try {
            Object hierarchy = picture.getClass().getMethod("getHierarchy").invoke(picture);
            Class<?> scale = Class.forName("com.facebook.drawee.drawable.ScalingUtils$ScaleType");
            Object focus = scale.getField("h").get(null);
            Method setScale = hierarchy.getClass().getMethod("o", scale);
            setScale.invoke(hierarchy, focus);
            Object actual = hierarchy.getClass().getMethod("m", int.class).invoke(hierarchy, 2);
            actual.getClass().getMethod("q", PointF.class).invoke(actual, new PointF(0.5f, 0.32f));
        } catch (Throwable t) { log(picture, "portrait focus: " + t); }
        try {
            Object hierarchy = picture.getClass().getMethod("getHierarchy").invoke(picture);
            int icon = picture.getResources().getIdentifier("ic_profile", "drawable", picture.getContext().getPackageName());
            if (icon != 0) {
                Drawable d = picture.getContext().getDrawable(icon).mutate();
                d.setTint(0xFF87939E);
                // Fresco layer 1 = placeholder, not the real bitmap or overlay.
                hierarchy.getClass().getMethod("p", int.class, Drawable.class).invoke(hierarchy, 1, d);
            }
        } catch (Throwable t) { log(picture, "placeholder: " + t); }
    }

    private static void castHeader(View root, ViewGroup rv) throws Exception {
        View heading = byName(root, "video_info_cast_and_crew_text");
        View sub = byName(root, "video_info_actors_text");
        boolean ar = "ar".equals(Locale.getDefault().getLanguage()) || root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        if (heading instanceof TextView) {
            TextView t = (TextView) heading;
            String label = ar ? "طاقم التمثيل" : "Cast";
            if (!label.contentEquals(t.getText())) t.setText(label);
            if (t.getTypeface() == null || !t.getTypeface().isBold())
                t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        }
        if (sub != null && sub.getVisibility() != View.GONE) sub.setVisibility(View.GONE);
        crew(root, rv);
    }

    /** Keep the original labels, Flexbox views and their children (including staff profile links). */
    private static void crew(View root, ViewGroup rv) throws Exception {
        Context ctx = root.getContext();
        int key = id(ctx, "video_info_writer");
        Object saved = rv.getTag(key);
        if (saved instanceof LinearLayout) {
            updateCrewVisibility((LinearLayout) saved);
            return;
        }
        View directorLabel = byName(root, "video_info_director_text");
        View director = byName(root, "video_info_director");
        View writerLabel = byName(root, "video_info_writer_text");
        View writer = byName(root, "video_info_writer");
        View comments = byName(root, "video_info_show_comments_button");
        if (directorLabel == null || director == null || writerLabel == null || writer == null
                || comments == null || !(rv.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) rv.getParent();
        View[] original = {directorLabel, director, writerLabel, writer};
        ViewGroup.LayoutParams[] params = new ViewGroup.LayoutParams[4];
        int[] positions = new int[4];
        for (int i = 0; i < 4; i++) {
            if (original[i].getParent() != parent) return;
            params[i] = original[i].getLayoutParams();
            positions[i] = parent.indexOfChild(original[i]);
        }
        if (comments.getParent() != parent || !(comments.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.LayoutParams cp = comments.getLayoutParams();
        // Validate the APK's constraint mapping against the existing writer anchor before modifying it.
        if (intField(cp, "i") != writer.getId()) return;
        ViewGroup.MarginLayoutParams boxParams = newConstraints(cp, 0, ViewGroup.LayoutParams.WRAP_CONTENT);
        setInt(boxParams, "s", 0); // start to start of parent
        setInt(boxParams, "u", 0); // end to end of parent
        setInt(boxParams, "i", rv.getId()); // top to bottom of actor list
        boxParams.setMarginStart(dp(ctx, 16));
        boxParams.setMarginEnd(dp(ctx, 16));
        boxParams.topMargin = dp(ctx, 12);
        LinearLayout row = new LinearLayout(ctx);
        row.setId(View.generateViewId());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(parent.getLayoutDirection());
        LinearLayout d = column(ctx), w = column(ctx);
        row.addView(d, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        wl.setMarginStart(dp(ctx, 24));
        row.addView(w, wl);
        LayoutTransition transition = parent.getLayoutTransition();
        try {
            parent.setLayoutTransition(null);
            for (View v : original) {
                v.clearAnimation();
                v.animate().cancel();
                parent.endViewTransition(v);
                parent.removeView(v);
                parent.endViewTransition(v);
                if (v.getParent() != null) throw new IllegalStateException("staff view still attached");
            }
            for (int i = 0; i < 4; i++) {
                LinearLayout col = i < 2 ? d : w;
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if ((i & 1) != 0) lp.topMargin = dp(ctx, 3);
                col.addView(original[i], lp);
            }
            parent.addView(row, boxParams);
            setInt(cp, "i", row.getId());
            comments.setLayoutParams(cp);
            rv.setTag(key, row);
            updateCrewVisibility(row);
            log(rv, "director/writer row");
        } catch (Throwable failure) {
            // Restore original constraints and every view if a move fails.
            rv.setTag(key, null);
            if (row.getParent() == parent) parent.removeView(row);
            for (int i = 0; i < 4; i++) {
                View v = original[i];
                if (v.getParent() instanceof ViewGroup) ((ViewGroup) v.getParent()).removeView(v);
                parent.addView(v, Math.min(positions[i], parent.getChildCount()), params[i]);
            }
            setInt(cp, "i", writer.getId());
            comments.setLayoutParams(cp);
            log(rv, "staff row restored: " + failure);
        } finally {
            parent.setLayoutTransition(transition);
        }
    }

    private static LinearLayout column(Context ctx) {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.START);
        return col;
    }

    private static void updateCrewVisibility(LinearLayout row) {
        for (int i = 0; i < row.getChildCount(); i++) {
            ViewGroup col = (ViewGroup) row.getChildAt(i);
            boolean visible = col.getChildAt(0).getVisibility() == View.VISIBLE
                    || col.getChildAt(1).getVisibility() == View.VISIBLE;
            col.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
        View first = row.getChildAt(0), second = row.getChildAt(1);
        LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) second.getLayoutParams();
        int margin = first.getVisibility() == View.VISIBLE ? dp(row.getContext(), 24) : 0;
        if (p.getMarginStart() != margin) { p.setMarginStart(margin); second.setLayoutParams(p); }
        row.setVisibility(first.getVisibility() == View.VISIBLE || second.getVisibility() == View.VISIBLE
                ? View.VISIBLE : View.GONE);
    }

    /** Move the original button beside the original title, preserving its listener and visibility. */
    private static void relatedHeader(ViewGroup rv) throws Exception {
        View related = ancestor(rv, "video_info_related");
        if (related == null) return;
        View title = byName(related, "videos_title");
        View button = byName(related, "videos_button");
        if (!(title instanceof TextView) || !(button instanceof TextView)) return;
        int key = id(rv.getContext(), "videos_button");
        if (related.getTag(key) != null) return;
        ViewGroup.LayoutParams origT = title.getLayoutParams(), origB = button.getLayoutParams(), origR = rv.getLayoutParams();
        // The original constraint chain title -> recycler -> button is present in res/_d.xml.
        if (intField(origT, "j") != rv.getId() || intField(origR, "j") != button.getId()
                || intField(origB, "i") != rv.getId()) return;
        Context ctx = rv.getContext();
        ViewGroup.MarginLayoutParams tp = copyConstraints(origT);
        ViewGroup.MarginLayoutParams bp = copyConstraints(origB);
        ViewGroup.MarginLayoutParams rp = copyConstraints(origR);
        tp.height = dp(ctx, 36);
        setInt(tp, "u", -1);
        setInt(tp, "t", button.getId());
        setInt(tp, "j", -1);
        tp.setMarginEnd(dp(ctx, 8));
        // When the button is GONE, the title can still use the whole line.
        bp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        bp.height = dp(ctx, 36);
        bp.topMargin = 0;
        bp.bottomMargin = 0;
        bp.setMarginStart(0);
        bp.setMarginEnd(dp(ctx, 16));
        setInt(bp, "s", -1);
        setInt(bp, "i", -1);
        setInt(bp, "h", title.getId());
        setInt(bp, "k", title.getId());
        setInt(rp, "j", -1);
        setInt(rp, "k", 0);
        rp.topMargin = 0;
        try {
            title.setLayoutParams(tp);
            button.setLayoutParams(bp);
            rv.setLayoutParams(rp);
            ((TextView) title).setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            ((TextView) title).setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            TextView b = (TextView) button;
            b.setTextSize(14);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setPadding(dp(ctx, 8), 0, dp(ctx, 8), 0);
            b.setBackgroundTintList(ColorStateList.valueOf(0x00000000));
            related.setTag(key, Boolean.TRUE);
            log(rv, "related View All in header");
        } catch (Throwable t) {
            title.setLayoutParams(origT);
            button.setLayoutParams(origB);
            rv.setLayoutParams(origR);
            log(rv, "related heading restored: " + t);
        }
    }

    // ConstraintLayout$a fields verified against the 5.3.3 XML and resolveLayoutDirection().
    private static ViewGroup.MarginLayoutParams newConstraints(ViewGroup.LayoutParams base, int w, int h) throws Exception {
        return (ViewGroup.MarginLayoutParams) base.getClass().getConstructor(int.class, int.class).newInstance(w, h);
    }
    private static ViewGroup.MarginLayoutParams copyConstraints(ViewGroup.LayoutParams base) throws Exception {
        // The APK's constructor taking LayoutParams resets constraints, so copy the public value fields.
        ViewGroup.MarginLayoutParams p = newConstraints(base, base.width, base.height);
        ViewGroup.MarginLayoutParams old = (ViewGroup.MarginLayoutParams) base;
        p.setMargins(old.leftMargin, old.topMargin, old.rightMargin, old.bottomMargin);
        p.setMarginStart(old.getMarginStart());
        p.setMarginEnd(old.getMarginEnd());
        for (Field f : base.getClass().getFields()) {
            if (f.getDeclaringClass() != base.getClass()) continue;
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            if (f.getType().isPrimitive() || f.getType() == String.class) f.set(p, f.get(base));
        }
        return p;
    }

    private static Object field(Object instance, String name) throws Exception {
        if (instance == null) return null;
        for (Class<?> c = instance.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(instance);
            } catch (NoSuchFieldException ignored) {}
        }
        return null;
    }
    private static int intField(Object p, String key) throws Exception {
        return p.getClass().getField(key).getInt(p);
    }
    private static void setInt(Object p, String key, int value) throws Exception {
        p.getClass().getField(key).setInt(p, value);
    }
    private static boolean isRelated(View rv) {
        return rv != null && named(rv, "videos_recycler")
                && ancestor(rv, "video_info_related") != null && ancestor(rv, "video_info_root") != null;
    }
    private static View ancestor(View v, String name) {
        int wanted = id(v.getContext(), name);
        if (wanted == 0) return null;
        ViewParent p = v.getParent();
        while (p instanceof View) {
            if (((View) p).getId() == wanted) return (View) p;
            p = p.getParent();
        }
        return null;
    }
    private static boolean named(View view, String name) {
        int key = id(view.getContext(), name);
        return key != 0 && view.getId() == key;
    }
    private static View byName(View root, String name) {
        int key = id(root.getContext(), name);
        return key == 0 ? null : root.findViewById(key);
    }
    private static int id(Context ctx, String name) {
        return ctx.getResources().getIdentifier(name, "id", ctx.getPackageName());
    }
    private static int dp(Context ctx, float n) {
        return Math.round(n * ctx.getResources().getDisplayMetrics().density);
    }
    private static boolean landscape(Context ctx) {
        Configuration c = ctx.getResources().getConfiguration();
        return c.smallestScreenWidthDp >= 600 && c.orientation == Configuration.ORIENTATION_LANDSCAPE;
    }
    private static void log(View v, String line) {
        try { DebugLog.log(v.getContext(), "DetailsSections: " + line); }
        catch (Throwable ignored) {}
    }
}
