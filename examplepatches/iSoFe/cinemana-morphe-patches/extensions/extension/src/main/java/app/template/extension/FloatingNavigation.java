package app.template.extension;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.reflect.Field;
import java.util.WeakHashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import android.os.SystemClock;

/** Restyle the actual native BottomNavigationView; retain all native destinations and listeners. */
public final class FloatingNavigation {
    private static final int STATE = 0x7e560001;
    private static final int HEIGHT = 56, GAP = 10, SAFE = 8;
    private FloatingNavigation() {}

    private static int dp(View v, float n) {
        return Math.round(n * v.getResources().getDisplayMetrics().density);
    }
    static boolean enabled(int smallest, int orientation) {
        return smallest >= 600 && orientation == Configuration.ORIENTATION_LANDSCAPE;
    }
    static int widthDp(int available) {
        // Keep the centered pill compact on landscape tablets.
        return Math.min(360, Math.round(available * .48f));
    }
    private static boolean enabled(View v) {
        Configuration c = v.getResources().getConfiguration();
        return Preferences84.enabled(v.getContext(),Preferences84.Option.FLOATING_NAV) && enabled(c.smallestScreenWidthDp, c.orientation);
    }
    private static View named(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }
    private static Field field(Object object, String name) throws Exception {
        Field f = object.getClass().getField(name);
        f.setAccessible(true);
        return f;
    }
    private static void log(String text) { CrashLog.note("Navigation56: " + text); }

    public static void install(Activity a) {
        if (!a.getClass().getName().equals("com.shabakaty.cinemana.ui.home_activity.HomeActivity")) return;
        View decor = a.getWindow().getDecorView();
        decor.post(() -> {
            try { tintSelection(decor); State s = find(decor); if (s != null) s.apply(); }
            catch (Throwable e) { log("install " + e); }
        });
    }

    private static void tintSelection(View decor){
        if(!Appearance85.identityActive())return;
        View nav=named(decor,"home_bottom_nav");if(nav==null)return;
        try{
            int background=Appearance85.color(0xff192a35,Appearance85.PANEL);
            if(!enabled(nav)){
                int id=nav.getResources().getIdentifier("colorPrimaryDark","color",nav.getContext().getPackageName());
                if(id!=0)background=nav.getResources().getColor(id,nav.getContext().getTheme());
            }
            int accent=Theme87.readable(Appearance85.accent(0xff82c8f2),background);
            // Verified methods in original navigation base px2. Retain routes/listeners.
            java.lang.reflect.Method icon=nav.getClass().getMethod("setItemIconTintList",ColorStateList.class);
            java.lang.reflect.Method label=nav.getClass().getMethod("setItemTextColor",ColorStateList.class);
            java.lang.reflect.Method getIcon=nav.getClass().getMethod("getItemIconTintList");
            java.lang.reflect.Method getLabel=nav.getClass().getMethod("getItemTextColor");
            ColorStateList priorIcon=(ColorStateList)getIcon.invoke(nav),priorLabel=(ColorStateList)getLabel.invoke(nav);
            ColorStateList icons=selectionColors(priorIcon,accent),labels=selectionColors(priorLabel,accent);
            try{icon.invoke(nav,icons);label.invoke(nav,labels);}
            catch(Throwable e){
                try{icon.invoke(nav,priorIcon);label.invoke(nav,priorLabel);}catch(Throwable ignored){}
                throw e;
            }
        }catch(Throwable e){CrashLog.note("Stage88 navigation tint "+e.getClass().getSimpleName());}
    }

    private static ColorStateList selectionColors(ColorStateList original,int accent){
        int muted=Appearance85.color(0xff9aadb9,Appearance85.MUTED);
        int unchecked=original==null?muted:original.getColorForState(new int[]{-android.R.attr.state_checked},muted);
        int disabled=original==null?muted:original.getColorForState(new int[]{-android.R.attr.state_enabled},muted);
        return new ColorStateList(new int[][]{{-android.R.attr.state_enabled},{android.R.attr.state_checked},{}},new int[]{disabled,accent,unchecked});
    }

    static boolean hasFloatingCapsule(View root) {
        View nav = named(root, "home_bottom_nav");
        Object value = nav == null ? null : nav.getTag(STATE);
        return value instanceof State && ((State)value).extended;
    }

    private static State find(View root) throws Exception {
        if (root.getResources().getConfiguration().smallestScreenWidthDp < 600) return null;
        View nav = named(root, "home_bottom_nav");
        if (nav == null || !(nav.getParent() instanceof ViewGroup)) return null;
        Object saved = nav.getTag(STATE);
        if (saved instanceof State) return (State)saved;
        ViewGroup parent = (ViewGroup)nav.getParent();
        View host = named(parent, "fragment_container");
        if (host == null || host.getParent() != parent ||
                !(nav.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return null;
        // Verify exact constraints from the pinned APK. Do not modify other containers.
        ViewGroup.LayoutParams hp = host.getLayoutParams();
        if (!hp.getClass().getName().equals("androidx.constraintlayout.widget.ConstraintLayout$a") ||
                hp.height != 0 || field(hp,"j").getInt(hp) != nav.getId() ||
                field(hp,"k").getInt(hp) != -1) return null;
        State s = new State(parent, host, nav);
        nav.setTag(STATE, s);
        parent.getViewTreeObserver().addOnGlobalLayoutListener(s);
        return s;
    }

    private static final class State implements ViewTreeObserver.OnGlobalLayoutListener {
        final ViewGroup parent;
        final View host, nav;
        final int originalWidth, originalHeight, originalMargin;
        int nativeTopPadding, nativeBottomPadding;
        final Drawable originalBackground;
        final ColorStateList originalTint;
        final float originalElevation;
        final boolean originalClip;
        boolean styled, extended, busy, disabled;
        final WeakHashMap<View, Padding> insets = new WeakHashMap<>();
        long lastScan;
        boolean scanScheduled;

        State(ViewGroup parent, View host, View nav) {
            this.parent = parent; this.host = host; this.nav = nav;
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams)nav.getLayoutParams();
            originalWidth = p.width;
            originalHeight = p.height;
            originalMargin = p.bottomMargin;
            nativeTopPadding = nav.getPaddingTop();
            nativeBottomPadding = nav.getPaddingBottom();
            originalBackground = nav.getBackground();
            originalTint = nav.getBackgroundTintList();
            originalElevation = nav.getElevation();
            originalClip = nav.getClipToOutline();
        }

        @Override public void onGlobalLayout() { apply(); }

        void apply() {
            if (busy || disabled) return;
            busy = true;
            try {
                boolean wanted = enabled(nav);
                boolean overlay = wanted && nav.getVisibility() == View.VISIBLE;
                if (wanted) {
                    if (!styled) {
                        nativeTopPadding = nav.getPaddingTop();
                        nativeBottomPadding = nav.getPaddingBottom();
                        GradientDrawable shape = new GradientDrawable();
                        shape.setColor(Appearance85.navColor());
                        shape.setCornerRadius(dp(nav, Appearance85.scale(30,Preferences84.Option.NAV_SIZE)));
                        shape.setStroke(dp(nav, 1), 0x38c4d8e5);
                        styled = true;
                        nav.setBackgroundTintList(null);
                        nav.setBackground(shape);
                        nav.setClipToOutline(true);
                        nav.setElevation(dp(nav, 8));
                        log("native capsule enabled");
                    }
                    // The capsule already sits ABOVE the gesture inset via bottomMargin.
                    // Material's native inset padding must not push its icons/labels upward
                    // inside the fixed 56dp frame. Retain the native horizontal padding.
                    if (nav.getPaddingTop() != 0 || nav.getPaddingBottom() != 0) {
                        nav.setPadding(nav.getPaddingLeft(), 0, nav.getPaddingRight(), 0);
                    }
                    int width = parent.getWidth() > 0
                        ? Math.round(parent.getWidth() / nav.getResources().getDisplayMetrics().density)
                        : nav.getResources().getConfiguration().screenWidthDp;
                    ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams)nav.getLayoutParams();
                    int w = dp(nav, Math.min(width-16,Appearance85.scale(widthDp(width),Preferences84.Option.NAV_SIZE))), h = dp(nav, Appearance85.navHeight()), gap = dp(nav, GAP) + TransparentStatusBar.navigationOverlap(parent);
                    if (p.width != w || p.height != h || p.bottomMargin != gap) {
                        p.width = w; p.height = h; p.bottomMargin = gap;
                        nav.setLayoutParams(p);
                    }
                } else if (styled) {
                    restoreStyle();
                }
                if (extended != overlay) {
                    setExtended(overlay);
                    lastScan = 0;
                }
                if (!overlay) {
                    if (!insets.isEmpty()) restoreInsets();
                } else scheduleSafeInsets();
            } catch (Throwable failure) {
                log("restore after " + failure);
                try { restoreInsets(); setExtended(false); } catch (Throwable ignored) {}
                try { restoreStyle(); } catch (Throwable ignored) {}
                disabled = true;
            } finally { busy = false; }
        }

        void setExtended(boolean value) throws Exception {
            ViewGroup.LayoutParams p = host.getLayoutParams();
            Field bottomToTop = field(p,"j"), bottomToBottom = field(p,"k");
            if (value) {
                if (bottomToTop.getInt(p) != nav.getId() || bottomToBottom.getInt(p) != -1)
                    throw new IllegalStateException("native host constraint changed");
                bottomToTop.setInt(p, -1);
                bottomToBottom.setInt(p, 0);
            } else {
                if (!extended) return;
                bottomToTop.setInt(p, nav.getId());
                bottomToBottom.setInt(p, -1);
            }
            extended = value;
            host.setLayoutParams(p);
            log(value ? "all pages reach bottom" : "native content bounds restored");
        }

        private void scheduleSafeInsets() {
            if (scanScheduled) return;
            long wait = Math.max(0, 200 - (SystemClock.uptimeMillis()-lastScan));
            scanScheduled = true;
            host.postDelayed(() -> {
                scanScheduled = false;
                if (!extended || !enabled(nav) || nav.getVisibility() != View.VISIBLE) return;
                lastScan = SystemClock.uptimeMillis();
                try { applySafeInsets(); }
                catch (Throwable e) { log("safe inset " + e); }
            },wait);
        }

        private void applySafeInsets() {
            Set<View> found = new HashSet<>();
            collect(host, found, 0);
            // Fixed-only destinations keep a safe content inset, but the real host
            // still reaches the screen bottom and retains its own background.
            if (found.isEmpty()) found.add(host);
            for (View v : new ArrayList<>(insets.keySet())) {
                if (!found.contains(v)) {
                    Padding saved = insets.remove(v);
                    if (v != null && saved != null) { saved.restore(v); if(v==host)log("Stage67 host inset restored"); }
                }
            }
            int extra = dp(nav, Appearance85.navHeight() + GAP + SAFE) + TransparentStatusBar.navigationOverlap(host);
            for (View v : found) {
                if (Downloads65.ownsClearance(v)) {
                    Padding saved = insets.remove(v);
                    if (saved != null) saved.restore(v);
                    continue;
                }
                Padding p = insets.get(v);
                if (p == null) { p = new Padding(v); insets.put(v,p); }
                p.apply(v, extra);
            }
        }

        private void collect(View v, Set<View> found, int depth) {
            if (depth > 22 || !v.isShown() || !(v instanceof ViewGroup)) return;
            ViewGroup group = (ViewGroup)v;
            String name = v.getClass().getName();
            boolean pagerRecycler = v.getParent() instanceof View &&
                ((View)v.getParent()).getClass().getName().equals("androidx.viewpager2.widget.ViewPager2");
            if (Downloads65.ownsClearance(v)) { found.add(v); return; }
            if (v instanceof android.widget.ScrollView || name.endsWith("NestedScrollView") ||
                (name.endsWith("RecyclerView") && !pagerRecycler &&
                    v.getHeight() >= Math.max(dp(v,160),host.getHeight()/3))) {
                found.add(v);
                return; // never traverse recycled cards or episode rows
            }
            if (name.endsWith("RecyclerView") && !pagerRecycler) return;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i),found,depth+1);
        }

        private void restoreInsets() {
            for (View v : new ArrayList<>(insets.keySet())) {
                Padding p = insets.get(v);
                if (v != null && p != null) p.restore(v);
            }
            insets.clear();
        }

        void restoreStyle() {
            if (!styled) return;
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams)nav.getLayoutParams();
            p.width = originalWidth; p.height = originalHeight; p.bottomMargin = originalMargin;
            nav.setLayoutParams(p);
            nav.setBackground(originalBackground);
            nav.setBackgroundTintList(originalTint);
            nav.setElevation(originalElevation);
            nav.setClipToOutline(originalClip);
            if (nav.getPaddingTop() != nativeTopPadding || nav.getPaddingBottom() != nativeBottomPadding)
                nav.setPadding(nav.getPaddingLeft(), nativeTopPadding, nav.getPaddingRight(), nativeBottomPadding);
            styled = false;
            // Restore the original inset policy for portrait / ordinary navigation.
            nav.requestApplyInsets();
        }
    }

    private static final class Padding {
        int base, added;
        final boolean clip;
        Padding(View v) {
            base = v.getPaddingBottom();
            clip = v instanceof ViewGroup && ((ViewGroup)v).getClipToPadding();
        }
        void apply(View v, int extra) {
            int actual = v.getPaddingBottom();
            if (actual != base + added) { base = actual; added = 0; }
            if (actual != base + extra) v.setPadding(v.getPaddingLeft(),
                v.getPaddingTop(),v.getPaddingRight(),base+extra);
            added = extra;
            if (v instanceof ViewGroup && ((ViewGroup)v).getClipToPadding())
                ((ViewGroup)v).setClipToPadding(false);
        }
        void restore(View v) {
            if (v.getPaddingBottom()==base+added) v.setPadding(v.getPaddingLeft(),
                v.getPaddingTop(),v.getPaddingRight(),base);
            if (v instanceof ViewGroup) ((ViewGroup)v).setClipToPadding(clip);
        }
    }

}
