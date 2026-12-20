package app.template.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Outline;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * Video details page, tablet landscape only: the episodes of the season become a horizontal row of
 * 270 x 152 cards (image on top, number and download button, title, duration below).
 * The views of the app's own episode item are moved into the new card, so all app logic keeps working.
 */
public final class EpisodesRow {

    /** Short on-screen messages to see how far the code gets. Set to false once the design is confirmed. */
    private static final boolean DEBUG = true;

    private static final int CARD_W_DP = 270;
    private static final int CARD_H_DP = 152;
    private static int restructured = 0;

    private EpisodesRow() {
    }

    /** Called at the start of the season page binding (p0 = the binding object). */
    public static void onBind(Object binding) {
        try {
            if (binding == null) return;
            View rv = findRecycler(binding);
            if (!(rv instanceof ViewGroup)) return;
            Context ctx = rv.getContext();
            if (!isTabletLandscape(ctx)) return;
            int key = idOf(ctx, "video_info_episodes_recycler");
            if (key == 0) return;
            if (rv.getTag(key) != null) return;
            rv.setTag(key, Boolean.TRUE);
            toast(ctx, "EpisodesRow: hook reached");
            setup(ctx, (ViewGroup) rv);
            rv.post(()->styleViewAll(ctx,rv));
            disableSeasonSwipe(ctx, rv);
        } catch (Throwable t) {
            toast(null, "EpisodesRow error");
        }
    }

    // Original MaterialButton keeps its visibility, constraints and listener.
    private static void styleViewAll(Context ctx,View rv){
        try{
            if(!(rv.getParent() instanceof View))return;
            View v=((View)rv.getParent()).findViewById(idOf(ctx,"internal_seasons_show_all"));
            if(!(v instanceof TextView))return;
            TextView t=(TextView)v;
            t.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Appearance85.color(0xff152630,Appearance85.PANEL)));
            t.setTextColor(Appearance85.color(0xffffffff,Appearance85.INK));
            t.setMinHeight(dp(ctx,38));
            t.setMinimumHeight(dp(ctx,38));
            t.setGravity(Gravity.CENTER);
            try{
                v.getClass().getMethod("setCornerRadius",int.class).invoke(v,dp(ctx,Math.round(Appearance85.radius(10))));
                v.getClass().getMethod("setStrokeWidth",int.class).invoke(v,dp(ctx,1));
                v.getClass().getMethod("setStrokeColor",android.content.res.ColorStateList.class).invoke(v,
                    android.content.res.ColorStateList.valueOf(Appearance85.color(0xff30434b,Appearance85.LINE)));
            }catch(Throwable unsupported){
                // Resource-shrunk MaterialButton: a plain themed ripple still preserves native behavior.
                android.graphics.drawable.GradientDrawable bg=ContinueShelf97.card(ctx);
                v.setBackground(new android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(0x30ffffff),bg,null));
                v.setBackgroundTintList(null);
            }
        }catch(Throwable ignored){}
    }

    /** The seasons sit in a ViewPager2 that steals horizontal swipes from the episodes row: its own swipe is turned off. */
    private static void disableSeasonSwipe(final Context ctx, final View rv) {
        rv.post(new Runnable() {
            @Override
            public void run() {
                try {
                    android.view.ViewParent parent = rv.getParent();
                    while (parent != null) {
                        if (parent.getClass().getName().endsWith("ViewPager2")) {
                            parent.getClass().getMethod("setUserInputEnabled", boolean.class).invoke(parent, Boolean.FALSE);
                            // ViewPager2 has its own RecyclerView. It must not negotiate
                            // nested scrolling with the outer details page while user swipe is off.
                            if (parent instanceof ViewGroup) {
                                ViewGroup pager = (ViewGroup) parent;
                                for (int i = 0; i < pager.getChildCount(); i++) {
                                    View child = pager.getChildAt(i);
                                    if ("androidx.recyclerview.widget.RecyclerView".equals(child.getClass().getName())) {
                                        child.setNestedScrollingEnabled(false);
                                    }
                                }
                            }
                            toast(ctx, "EpisodesRow: season swipe off; native touch routing");
                            return;
                        }
                        parent = parent.getParent();
                    }
                    toast(ctx, "EpisodesRow: season pager not found");
                } catch (Throwable error) {
                    toast(ctx, "EpisodesRow: season swipe " + error);
                }
            }
        });
    }

    private static void setup(final Context ctx, final ViewGroup rv) {
        rv.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
            @Override
            public void onChildViewAdded(View parent, View child) {
                try {
                    restructure(ctx, child);
                } catch (Throwable ignored) {
                }
                EpisodeStills.attach(ctx, child);
            }

            @Override
            public void onChildViewRemoved(View parent, View child) {
            }
        });
        if (!setHorizontal(ctx, rv)) {
            rv.setOnHierarchyChangeListener(null);
            toast(ctx, "EpisodesRow: could not set horizontal layout");
            return;
        }
        toast(ctx, "EpisodesRow: horizontal OK");
        // RecyclerView already arbitrates horizontal dragging using its native touch slop.
        // Never lock all of its ancestors on ACTION_DOWN: that prevents the outer vertical
        // NestedScrollView from taking a vertical gesture that starts on an episode card.
        // Do not install another touch listener; keep taps and native gesture cancellation.
        rv.setNestedScrollingEnabled(false);
        for (int i = 0; i < rv.getChildCount(); i++) {
            try {
                restructure(ctx, rv.getChildAt(i));
            } catch (Throwable ignored) {
            }
            EpisodeStills.attach(ctx, rv.getChildAt(i));
        }
        rv.requestLayout();
    }

    /** The app's shrunk RecyclerView only keeps LinearLayoutManager(int, boolean), so try both forms. */
    private static Object newHorizontalManager(Class<?> lmClass, Context ctx) {
        try {
            return lmClass.getConstructor(Context.class, int.class, boolean.class)
                    .newInstance(ctx, 0, Boolean.FALSE);
        } catch (Throwable ignored) {
        }
        try {
            return lmClass.getConstructor(int.class, boolean.class).newInstance(0, Boolean.FALSE);
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean setHorizontal(Context ctx, ViewGroup rv) {
        try {
            Class<?> lmClass = Class.forName("androidx.recyclerview.widget.LinearLayoutManager");
            Object lm = newHorizontalManager(lmClass, ctx);
            if (lm == null) return false;
            Class<?> base = lmClass.getSuperclass();
            for (Method m : rv.getClass().getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1 && p[0] == base && m.getReturnType() == void.class) {
                    m.invoke(rv, lm);
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    // ---------- one episode item ----------

    private static void restructure(Context ctx, View child) {
        restructure(ctx, child, 0);
    }

    static void restructure(Context ctx, View child, int gridWidth) {
        boolean grid = gridWidth > 0;
        if (!(child instanceof ViewGroup)) return;
        ViewGroup item = (ViewGroup) child;
        int key = idOf(ctx, "video_info_episode_poster");
        if (key == 0 || item.getTag(key) != null) return;
        View poster = item.findViewById(key);
        if (poster == null) return;
        item.setTag(key, Boolean.TRUE);

        View border = item.findViewById(idOf(ctx, "video_info_episode_poster_selected_border"));
        View number = item.findViewById(idOf(ctx, "video_info_episode_number"));
        View title = item.findViewById(idOf(ctx, "video_info_episode_title"));
        View duration = item.findViewById(idOf(ctx, "video_info_episode_duration"));
        View download = item.findViewById(idOf(ctx, "episode_download"));
        View progress = null;
        ArrayList<View> overlays = new ArrayList<View>();
        for (int i = 0; i < item.getChildCount(); i++) {
            View c = item.getChildAt(i);
            if (c instanceof ProgressBar) {
                progress = c;
            } else if (c.getId() == View.NO_ID && c != poster
                    && c.getClass().getName().endsWith("SimpleDraweeView")) {
                overlays.add(c);
            }
        }

        int cardW = grid ? gridWidth : dp(ctx, Appearance85.scale(CARD_W_DP,Preferences84.Option.EPISODE));
        int imgH = grid ? Math.round((cardW-dp(ctx,6))*9f/16f)+dp(ctx,6) : dp(ctx, Appearance85.scale(CARD_H_DP,Preferences84.Option.EPISODE));

        // Stage 32: an outer box holds the white selection frame (OUTSIDE the picture) and the rounded picture card.
        final int ring = dp(ctx, grid?3:2);
        FrameLayout frame = new FrameLayout(ctx);
        FrameLayout card = new FrameLayout(ctx);
        final float radius = dp(ctx, Math.round(Appearance85.radius(10)));
        card.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        card.setClipToOutline(true);

        int inset = 0;
        if (border != null) {
            // The app shows this view only for the selected episode. Its white card becomes a rounded ring: it sits below
            // the picture and is bigger than it by the ring width, so the frame surrounds the picture, corners included.
            detach(border);
            android.graphics.drawable.GradientDrawable ringShape = new android.graphics.drawable.GradientDrawable();
            ringShape.setColor(grid?Appearance85.color(0xFFFFFFFF,Appearance85.INK):Appearance85.accent(0xff82c8f2));
            ringShape.setCornerRadius(radius + ring);
            border.setBackground(ringShape);
            border.setElevation(0f);
            frame.addView(border, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        detach(poster);
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        plp.setMargins(inset, inset, inset, inset);
        card.addView(poster, plp);
        centerCrop(poster);
        ImageView still = new ImageView(ctx);
        still.setScaleType(ImageView.ScaleType.CENTER_CROP);
        still.setAlpha(0f);
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        slp.setMargins(inset, inset, inset, inset);
        // Native St1.xml: poster 8dp, progress 10dp, play/watched 12dp.
        // Both presentations reuse those views; the TMDb still must sit between
        // the poster and the native overlays, even in the two-column grid.
        still.setElevation(dp(ctx, 9));
        card.addView(still, slp);
        item.setTag(idOf(ctx, "video_info_episode_number"), still);
        for (int i = 0; i < overlays.size(); i++) {
            View o = overlays.get(i);
            detach(o);
            // binding_4 is the app's play button: it fills the picture area and its click PLAYS the episode (the binding
            // gives it the play action). Only its red icon is hidden: alpha 0 keeps the view, and it still takes the tap.
            // binding_5 is the second overlay (the "watched" mark), unchanged. A tap on the text below is handled by the
            // item itself (the app opens the episode's page there).
            boolean isPlay = "binding_4".equals(o.getTag())
                    || (i == 0 && overlays.size() >= 2 && !"binding_5".equals(o.getTag()));
            if (isPlay) {
                o.setAlpha(0f);
                if (restructured == 0) toast(ctx, "EpisodesRow: play overlay kept, invisible (tap on the picture plays)");
            }
            card.addView(o, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        if (progress != null) {
            detach(progress);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
            lp.setMargins(dp(ctx, 8), 0, dp(ctx, 8), dp(ctx, 6));
            card.addView(progress, lp);
        }

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(grid ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        if (grid) col.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        clp.setMargins(ring, ring, ring, ring);
        frame.addView(card, clp);
        if(!grid){
            col.setBackground(ContinueShelf97.card(ctx));
            col.setPadding(dp(ctx,3),dp(ctx,3),dp(ctx,3),dp(ctx,3));
        }
        col.addView(frame, new LinearLayout.LayoutParams(grid?cardW:-1, grid?imgH:Math.max(1,imgH-dp(ctx,6))));

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout labels = grid ? new LinearLayout(ctx) : row;
        if (grid) {
            labels.setOrientation(LinearLayout.VERTICAL);
            labels.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));
        }
        row.setGravity(Gravity.CENTER_VERTICAL);
        if (number != null) {
            detach(number); // the series name, repeated on every card: dropped
        }
        if (title != null) {
            detach(title);
            if (title instanceof TextView) {
                TextView main = (TextView) title;
                main.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 17f);
                main.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                main.setTextColor(Appearance85.color(0xFFFFFFFF,Appearance85.INK));
                main.setMaxLines(1);
                main.setEllipsize(TextUtils.TruncateAt.END);
                main.setMaxWidth(dp(ctx, 150));
            }
            labels.addView(title, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        if (duration != null) {
            detach(duration);
            if (duration instanceof TextView) {
                TextView d = (TextView) duration;
                d.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13f);
                d.setTextColor(Appearance85.color(0xFFB8BECF,Appearance85.MUTED));
                d.setMaxLines(1);
                // a small dot on the side that faces the title; it disappears with the text when there is no duration
                android.graphics.drawable.GradientDrawable dot = new android.graphics.drawable.GradientDrawable();
                dot.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                dot.setColor(Appearance85.color(0xFFB8BECF,Appearance85.MUTED));
                dot.setSize(dp(ctx, 4), dp(ctx, 4));
                if (!grid) d.setCompoundDrawablesRelativeWithIntrinsicBounds(dot, null, null, null);
                d.setCompoundDrawablePadding(dp(ctx, 6));
            }
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (grid) dlp.topMargin = dp(ctx, 5); else dlp.setMarginStart(dp(ctx, 8));
            labels.addView(duration, dlp);
        }
        if (!grid) row.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f)); // pushes the download button to the end
        if (download != null) {
            detach(download);
            if(grid) row.addView(download,new LinearLayout.LayoutParams(dp(ctx,26),dp(ctx,26)));
            else {
                FrameLayout circle=new FrameLayout(ctx);
                circle.setBackground(ContinueShelf97.shape(ctx,Appearance85.color(0xff263640,Appearance85.CHIP),18,false));
                circle.addView(download,new FrameLayout.LayoutParams(dp(ctx,26),dp(ctx,26),Gravity.CENTER));
                row.addView(circle,new LinearLayout.LayoutParams(dp(ctx,32),dp(ctx,32)));
            }
        }
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(cardW, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (grid) {
            rowLp = new LinearLayout.LayoutParams(0, -2, 1f);
            rowLp.setMarginStart(dp(ctx, 12));
        } else {
            rowLp.width=-1; rowLp.topMargin=dp(ctx,5);
            row.setPadding(dp(ctx,3),0,dp(ctx,3),dp(ctx,2));
        }
        col.addView(row, rowLp);

        item.addView(col, new ViewGroup.LayoutParams(grid ? -1 : cardW, ViewGroup.LayoutParams.WRAP_CONTENT));

        ViewGroup.LayoutParams ilp = item.getLayoutParams();
        if (ilp != null) {
            ilp.width = grid ? -1 : cardW;
            ilp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            if (ilp instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) ilp).setMargins(dp(ctx, 6), dp(ctx, 8), dp(ctx, 6), dp(ctx, 8));
            }
            item.setLayoutParams(ilp);
        }

        restructured++;
        if (restructured == 1) toast(ctx, "EpisodesRow: first card built");
    }

    private static void centerCrop(View drawee) {
        try {
            Object hierarchy = drawee.getClass().getMethod("getHierarchy").invoke(drawee);
            Class<?> st = Class.forName("com.facebook.drawee.drawable.ScalingUtils$ScaleType");
            Object crop = st.getField("CENTER_CROP").get(null);
            for (Method m : hierarchy.getClass().getMethods()) {
                if (m.getName().equals("setActualImageScaleType") && m.getParameterTypes().length == 1) {
                    m.invoke(hierarchy, crop);
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---------- helpers ----------

    private static void detach(View v) {
        ViewParent_remove(v);
    }

    private static void ViewParent_remove(View v) {
        if (v.getParent() instanceof ViewGroup) {
            ((ViewGroup) v.getParent()).removeView(v);
        }
    }

    private static View findRecycler(Object binding) {
        for (Class<?> c = binding.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                try {
                    if (!"androidx.recyclerview.widget.RecyclerView".equals(f.getType().getName())) continue;
                    f.setAccessible(true);
                    Object v = f.get(binding);
                    if (v instanceof View) return (View) v;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static boolean isTabletLandscape(Context ctx) {
        Configuration c = ctx.getResources().getConfiguration();
        return c.smallestScreenWidthDp >= 600 && c.orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    private static int idOf(Context ctx, String name) {
        return ctx.getResources().getIdentifier(name, "id", ctx.getPackageName());
    }

    private static int dp(Context ctx, int v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }

    private static void toast(Context ctx, String msg) {
        if (!DEBUG || ctx == null) return;
        try {
            DebugLog.log(ctx, msg);
        } catch (Throwable ignored) {
        }
    }
}
