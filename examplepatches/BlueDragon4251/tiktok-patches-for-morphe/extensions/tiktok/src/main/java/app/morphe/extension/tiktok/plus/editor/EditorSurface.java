package app.morphe.extension.tiktok.plus.editor;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.SparseBooleanArray;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.tiktok.theme.ThemeEngine;

/** Scoped native View overrides. No content matching or replacement of touch listeners. */
public final class EditorSurface {
    private EditorSurface() {}
    private static final int MAX_VISITS = 2400, MAX_DEPTH = 72;
    private static final WeakHashMap<View, Saved> APPLIED = new WeakHashMap<>();
    private static final Set<String> ANONYMOUS = new HashSet<>();
    private static final SparseBooleanArray IDS = new SparseBooleanArray();
    private static final Set<String> SCOPES = new HashSet<>();

    private static final View.OnAttachStateChangeListener DETACH = new View.OnAttachStateChangeListener() {
        @Override public void onViewAttachedToWindow(View view) {}
        @Override public void onViewDetachedFromWindow(View view) { release(view); }
    };

    static void index(Map<String, ThemeRule> rules) {
        restore();
        ANONYMOUS.clear();
        IDS.clear();
        SCOPES.clear();
        for (String key : rules.keySet()) {
            String[] path = key.split("/");
            SCOPES.add(path[0] + "/" + path[1]);
            int split = path[2].indexOf('@');
            if (path[2].startsWith("~")) ANONYMOUS.add(path[2].substring(split + 1));
            else IDS.put(Integer.parseInt(path[2].substring(0, split), 16), true);
        }
    }

    static boolean owned(Activity activity, View root) {
        if (root == null || !root.isAttachedToWindow() || !root.isShown() || activity.isFinishing()
                || activity.isDestroyed() || root != root.getRootView()) return false;
        View main = activity.getWindow().getDecorView();
        if (root == main) return true;
        if (root.getApplicationWindowToken() != null
                && root.getApplicationWindowToken().equals(main.getApplicationWindowToken())) return true;
        Context c = root.getContext();
        for (int i = 0; i < 12 && c instanceof ContextWrapper; i++) {
            if (c == activity) return true;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return false;
    }

    static String scope(Activity a, View root) {
        return a.getClass().getName() + (a.getWindow().getDecorView() == root ? "/screen" : "/dialog");
    }

    private static boolean skip(View v) {
        return v instanceof EditText || v instanceof WebView || v instanceof SurfaceView
                || v instanceof TextureView || v instanceof ImageView
                || v.getClass().getName().startsWith("app.morphe.extension.")
                || v.getVisibility() != View.VISIBLE || v.getAlpha() == 0f;
    }

    // Numeric app IDs are part of the target APK. Generated View IDs and Android framework IDs
    // are not anchors. Anonymous wrappers are only eligible beneath an app resource.
    private static boolean appId(View v) {
        return (v.getId() >>> 24) == 0x7f;
    }

    static String key(String scope, View root, View v) {
        if (v == root || skip(v)) return null;
        StringBuilder out = new StringBuilder(scope);
        boolean anchored = false;
        for (int i = 0; i < 12 && v != root; i++) {
            ViewParent parent = v.getParent();
            if (!(parent instanceof ViewGroup)) return null;
            ViewGroup group = (ViewGroup) parent;
            out.append('/');
            if (appId(v)) {
                out.append(Integer.toHexString(v.getId()));
                anchored = true;
            } else {
                // All recycled items of the same layout share a rule regardless of scroll position.
                String parentType = group.getClass().getName();
                boolean row = parentType.contains("RecyclerView") || group instanceof android.widget.AdapterView;
                out.append('~').append(row ? 0 : group.indexOfChild(v));
            }
            out.append('@').append(v.getClass().getName());
            v = group;
        }
        if (!anchored || out.length() > 900) return null;
        return out.toString();
    }

    static final class Hit {
        final View view;
        final String key;
        final Rect bounds;

        Hit(View view, String key, Rect bounds) {
            this.view = view;
            this.key = key;
            this.bounds = bounds;
        }
    }

    static ArrayList<Hit> pick(Activity activity, View root, int screenX, int screenY) {
        int[] origin = new int[2];
        root.getLocationOnScreen(origin);
        ArrayList<Hit> hits = new ArrayList<>();
        visitPoint(scope(activity, root), root, root, screenX, screenY, origin, hits, 0, new int[1], false);
        return hits;
    }

    // The A56 feed keeps the custom gxl and ikg groups on top while their
    // panels are GONE. A single visible child (even an excluded image or
    // editor) disqualifies the host. Other named custom views may draw content.
    private static boolean dormantFeedHost(View view) {
        if (!(view instanceof ViewGroup)) return false;
        int id = view.getId();
        try {
            String name = view.getResources().getResourceEntryName(id);
            if (!"gxl".equals(name) && !"ikg".equals(name)) return false;
        } catch (android.content.res.Resources.NotFoundException missing) {
            if (id != 0x7f0a1847 && id != 0x7f0a2113) return false;
        }
        return noVisibleChildren((ViewGroup) view);
    }

    private static boolean noVisibleChildren(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++)
            if (group.getChildAt(i).getVisibility() == View.VISIBLE) return false;
        return true;
    }

    // In the search player the footer spans the screen, but its sn9 row only
    // occupies the bottom edge. Never look through a visible control in that row.
    private static boolean outsidePlayerRow(View view, int x, int y, int[] origin) {
        if (view.getClass() != android.widget.RelativeLayout.class || view.getId() != 0x7f0a6d92
                || !(view.getParent() instanceof ViewGroup)
                || ((ViewGroup) view.getParent()).getId() != 0x7f0a0dae) return false;
        ViewGroup footer = (ViewGroup) view;
        Rect area = new Rect();
        boolean found = false;
        for (int i = 0; i < footer.getChildCount(); i++) {
            View child = footer.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || !child.getGlobalVisibleRect(area)) continue;
            if (child.getId() != 0x7f0a56f2 || found || area.height() > footer.getHeight() / 8
                    || area.contains(x - origin[0], y - origin[1])) return false;
            found = true;
        }
        return found;
    }

    // Keep the empty player FrameLayout (cud) and dormant feed hosts as a
    // fallback. Never prefer a sibling behind a painted or interactive path.
    private static boolean emptyCover(ArrayList<Hit> branch, Rect parent, int x, int y, int[] origin) {
        Hit first = branch.get(0);
        if (first.bounds.width() < parent.width() * .9f
                || first.bounds.height() < parent.height() * .9f) return false;
        if (appId(first.view) && first.view.getClass() != android.widget.FrameLayout.class
                && !dormantFeedHost(first.view) && !outsidePlayerRow(first.view, x, y, origin)) return false;
        return transparentPath(branch);
    }

    private static boolean transparentPath(ArrayList<Hit> branch) {
        for (Hit hit : branch) {
            View v = hit.view;
            if (!(v instanceof ViewGroup) || v.isClickable() || v.isLongClickable()
                    || v.getContentDescription() != null || !v.willNotDraw()) return false;
            Drawable background = v.getBackground();
            if (background != null && background.getOpacity() != android.graphics.PixelFormat.TRANSPARENT)
                return false;
            if (android.os.Build.VERSION.SDK_INT >= 23 && v.getForeground() != null) return false;
        }
        return true;
    }

    // 48.4.2 puts an empty, custom wt9 above widget_container inside the same
    // video cell. A normal second hit test would stop at other full-size hosts
    // (lc1, f4u, nlb) before reaching the visible creator row.
    private static boolean dormantPlayerMask(ArrayList<Hit> branch, Rect cell) {
        if (branch.size() != 3 || branch.get(0).view.getId() != 0x7f0a6d34
                || branch.get(2).view.getId() != 0x7f0a5ab1
                || !branch.get(0).bounds.equals(cell) || !transparentPath(branch)) return false;
        return noVisibleChildren((ViewGroup) branch.get(0).view);
    }

    private static boolean creatorLabel(View v) {
        // Only title and tv_post_time beneath the measured wxg row.
        return (v.getId() == 0x7f0a8605 || v.getId() == 0x7f0a9133)
                && v.getParent() instanceof ViewGroup && ((ViewGroup) v.getParent()).getId() == 0x7f0a6dd0;
    }

    // In the search player, qem keeps an empty tux_status_view across the middle
    // of the pager. Landscape clips can put the byline inside that rectangle.
    // A real loading or error panel (including an excluded icon) stays on top.
    private static boolean dormantPlayerStatus(ArrayList<Hit> branch, Rect player) {
        if (branch.size() != 1) return false;
        Hit status = branch.get(0);
        return status.view.getId() == 0x7f0a8baf && status.bounds.width() >= player.width() * .9f
                && status.bounds.height() >= player.height() * .5f && transparentPath(branch)
                && noVisibleChildren((ViewGroup) status.view);
    }

    private static boolean playerByline(ArrayList<Hit> branch) {
        int n = branch.size();
        if (n < 5 || !creatorLabel(branch.get(0).view)
                || branch.get(n - 1).view.getId() != 0x7f0a9b12) return false;
        // widget_container must belong to a real video cell in this pager.
        for (int i = 2; i < n - 2; i++)
            if (branch.get(i).view.getId() == 0x7f0a9cf2
                    && branch.get(i + 1).view.getId() == 0x7f0a9a4f) return true;
        return false;
    }

    // Only the chosen branch contributes ancestors to the Inner/Outer controls.
    private static boolean visitPoint(String scope, View root, View node, int x, int y, int[] origin,
                                      ArrayList<Hit> hits, int depth, int[] budget, boolean creatorOnly) {
        if (depth > MAX_DEPTH || ++budget[0] > MAX_VISITS || skip(node)) return false;
        Rect bounds = new Rect();
        if (!node.getGlobalVisibleRect(bounds)) return false;
        bounds.offset(origin[0], origin[1]);
        if (!bounds.contains(x, y)) return false;
        if (node instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) node;
            ArrayList<Hit> fallback = null;
            Hit status = null;
            for (int i = group.getChildCount() - 1; i >= 0 && budget[0] < MAX_VISITS; i--) {
                if (!visitPoint(scope, root, group.getChildAt(i), x, y, origin, hits,
                        depth + 1, budget, creatorOnly)) continue;
                if (!creatorOnly && status == null && node.getId() == 0x7f0a4b01
                        && dormantPlayerStatus(hits, bounds)) {
                    // Keep the normal hit order below the status layer, including
                    // any intervening controls and the cell's own wt9 mask.
                    status = hits.get(0);
                    hits.clear();
                    continue;
                }
                if (creatorOnly || (i == 0 && fallback == null) || !emptyCover(hits, bounds, x, y, origin)) break;
                if (fallback == null) fallback = new ArrayList<>(hits);
                hits.clear();
            }
            if (hits.isEmpty() && fallback != null) hits.addAll(fallback);
            if (status != null && !playerByline(hits)) {
                hits.clear();
                hits.add(status);
            }
            if (!creatorOnly && node.getId() == 0x7f0a9a4f && dormantPlayerMask(hits, bounds)) {
                ArrayList<Hit> label = new ArrayList<>();
                for (int i = group.getChildCount() - 1; i >= 0 && budget[0] < MAX_VISITS; i--) {
                    View child = group.getChildAt(i);
                    if (child.getId() == 0x7f0a9cf2 && visitPoint(scope, root, child, x, y, origin,
                            label, depth + 1, budget, true)) {
                        hits.clear();
                        hits.addAll(label);
                        break;
                    }
                }
            }
        }
        if (creatorOnly && hits.isEmpty() && !creatorLabel(node)) return false;
        String id = key(scope, root, node);
        if (ThemeRule.validKey(id)) hits.add(new Hit(node, id, bounds));
        return !hits.isEmpty();
    }

    static void apply(Activity activity, View root, Map<String, ThemeRule> rules) {
        if (rules.isEmpty() || !owned(activity, root)) return;
        String scope = scope(activity, root);
        if (SCOPES.contains(scope)) scan(scope, root, root, rules, 0, new int[1]);
    }

    private static void scan(String scope, View root, View v, Map<String, ThemeRule> rules,
                             int depth, int[] budget) {
        if (++budget[0] > MAX_VISITS || depth > MAX_DEPTH || skip(v)) return;
        if (v != root && (IDS.get(v.getId())
                || (!appId(v) && ANONYMOUS.contains(v.getClass().getName())) || APPLIED.containsKey(v))) {
            String key = key(scope, root, v);
            ThemeRule rule = key == null ? null : rules.get(key);
            Saved saved = APPLIED.get(v);
            if (rule == null || (saved != null && !saved.key.equals(key))) {
                if (saved != null) release(v);
                saved = null;
            }
            if (rule != null) {
                if (saved == null) {
                    saved = new Saved(key);
                    APPLIED.put(v, saved);
                    v.addOnAttachStateChangeListener(DETACH);
                }
                try { saved.apply(v, rule); } catch (RuntimeException | LinkageError failure) { release(v); }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount() && budget[0] < MAX_VISITS; i++)
                scan(scope, root, group.getChildAt(i), rules, depth + 1, budget);
        }
    }

    static void restore() {
        for (View v : new ArrayList<>(APPLIED.keySet())) if (v != null) release(v);
    }

    private static void release(View v) {
        Saved old = APPLIED.remove(v);
        if (old == null) return;
        v.removeOnAttachStateChangeListener(DETACH);
        try { old.restore(v); } catch (RuntimeException | LinkageError ignored) { }
    }

    // Native preset hooks run every frame. When the editor owns a property, let
    // presets update the value that Undo will reveal, never the displayed override.
    // Identity checks also let a later native rebind take effect independently.
    private static Saved editedFill(View view) {
        Saved saved = APPLIED.get(view);
        return saved != null && saved.fill != null && view.getBackground() == saved.fill ? saved : null;
    }

    public static Drawable presetBackground(View view) {
        Saved saved = editedFill(view);
        return saved != null ? saved.nativeFill : view.getBackground();
    }

    public static ColorStateList presetTint(View view) {
        ColorStateList tint = view.getBackgroundTintList();
        Saved saved = editedFill(view);
        return saved != null && tint == null ? saved.nativeTint : tint;
    }

    public static Drawable setPresetBackground(View view, Drawable fill, ColorStateList tint) {
        Saved saved = editedFill(view);
        if (saved != null) {
            saved.nativeFill = fill;
            saved.nativeTint = tint;
            if (view.getBackgroundTintList() != null) view.setBackgroundTintList(null);
            return fill;
        }
        if (view.getBackground() != fill) view.setBackground(fill);
        if (view.getBackgroundTintList() != tint) view.setBackgroundTintList(tint);
        return view.getBackground();
    }

    private static Saved editedText(TextView view) {
        Saved saved = APPLIED.get(view);
        return saved != null && saved.ink != null && view.getTextColors() == saved.ink ? saved : null;
    }

    public static ColorStateList presetText(TextView view) {
        Saved saved = editedText(view);
        return saved != null ? saved.nativeInk : view.getTextColors();
    }

    public static ColorStateList setPresetText(TextView view, ColorStateList colors) {
        Saved saved = editedText(view);
        if (saved != null) {
            saved.nativeInk = colors;
            return colors;
        }
        view.setTextColor(colors);
        return view.getTextColors();
    }

    static int behind(View v, boolean includeSelf) {
        View cursor = includeSelf ? v : parent(v);
        int[] layers = new int[12];
        int n = 0;
        while (cursor != null && n < layers.length) {
            Drawable background = cursor.getBackground();
            ColorStateList tint = cursor.getBackgroundTintList();
            Saved style = APPLIED.get(cursor);
            if (tint != null && background != null) {
                layers[n++] = tint.getColorForState(cursor.getDrawableState(), tint.getDefaultColor());
            } else if (background instanceof ColorDrawable) {
                layers[n++] = ((ColorDrawable) background).getColor();
            } else if (style != null && style.fill != null && background == style.fill) {
                layers[n++] = style.color;
            }
            if (n > 0 && Color.alpha(layers[n - 1]) == 255) break;
            cursor = parent(cursor);
        }
        int base = n > 0 && Color.alpha(layers[n - 1]) == 255
                ? layers[--n] : ThemeEngine.backgroundColor(v.getContext()) | Color.BLACK;
        while (n > 0) base = ThemeRule.over(layers[--n], base);
        return base;
    }

    private static View parent(View v) {
        return v.getParent() instanceof View ? (View) v.getParent() : null;
    }

    static GradientDrawable background(int color, int radius, View view) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius * view.getResources().getDisplayMetrics().density);
        return shape;
    }

    // Only restore properties we still own. A native rebind can replace either half independently.
    private static final class Saved {
        final String key;
        Drawable nativeFill;
        ColorStateList nativeTint, nativeInk, ink;
        GradientDrawable fill;
        int color;

        Saved(String key) { this.key = key; }

        void apply(View view, ThemeRule rule) {
            if (!rule.fill.isEmpty() && (fill == null || view.getBackground() != fill
                    || view.getBackgroundTintList() != null)) {
                if (fill == null || view.getBackground() != fill) {
                    nativeFill = view.getBackground();
                    nativeTint = view.getBackgroundTintList();
                } else nativeTint = view.getBackgroundTintList();
                color = rule.background();
                fill = background(color, rule.radius, view);
                swap(view, fill, null);
            }
            if (!rule.text.isEmpty() && view instanceof TextView) {
                TextView label = (TextView) view;
                int wanted = rule.ink("auto".equals(rule.text) ? behind(view, true) : Color.BLACK);
                if (label.getTextColors() != ink || ink == null || ink.getDefaultColor() != wanted) {
                    if (label.getTextColors() != ink) nativeInk = label.getTextColors();
                    label.setTextColor(ink = ColorStateList.valueOf(wanted));
                }
            }
        }

        void restore(View view) {
            if (fill != null && view.getBackground() == fill) {
                ColorStateList tint = view.getBackgroundTintList();
                swap(view, nativeFill, tint != null ? tint : nativeTint);
            }
            if (ink != null && ((TextView) view).getTextColors() == ink && nativeInk != null) {
                ((TextView) view).setTextColor(nativeInk);
            }
        }

        private static void swap(View view, Drawable fill, ColorStateList tint) {
            int l = view.getPaddingLeft(), t = view.getPaddingTop();
            int r = view.getPaddingRight(), b = view.getPaddingBottom();
            if (view.getBackgroundTintList() != null) view.setBackgroundTintList(null);
            view.setBackground(fill);
            if (tint != null) view.setBackgroundTintList(tint);
            if (view.getPaddingLeft() != l || view.getPaddingRight() != r
                    || view.getPaddingTop() != t || view.getPaddingBottom() != b) view.setPadding(l, t, r, b);
        }
    }
}
