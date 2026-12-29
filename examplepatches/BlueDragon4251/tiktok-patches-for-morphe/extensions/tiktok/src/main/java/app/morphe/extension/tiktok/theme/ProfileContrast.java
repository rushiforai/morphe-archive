package app.morphe.extension.tiktok.theme;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/** The edit form, the profile notice and view counts have separate 48.4.2 bindings. */
final class ProfileContrast implements ViewTreeObserver.OnPreDrawListener,
        ViewTreeObserver.OnGlobalLayoutListener, View.OnAttachStateChangeListener {
    private static final Map<View, WeakReference<ProfileContrast>> WINDOWS = new WeakHashMap<>();
    private final Map<View, Saved> saved = new WeakHashMap<>();
    private final Rect visible = new Rect();
    private final View window;
    private final boolean editing;
    private ViewTreeObserver observer;
    private ViewGroup scope;
    private boolean dirty = true;
    private long nextCheck, nextPalette;
    private int budget;
    private String preset;
    private int surface, page, text, secondary;
    private ColorFilter icon;

    private ProfileContrast(View window, boolean editing) {
        this.window = window;
        this.editing = editing;
    }

    static void watch(Activity activity, View window) {
        if (activity == null || window == null) return;
        String owner = activity.getClass().getName();
        boolean editing = owner.equals("com.ss.android.ugc.profile.business.ur.ui.ProfileEditActivity");
        if (!editing && !owner.equals("com.ss.android.ugc.aweme.splash.SplashActivity")) return;
        observe(window, editing);
    }

    static void observe(View window, boolean editing) {
        try {
            WeakReference<ProfileContrast> known = WINDOWS.get(window);
            ProfileContrast listener = known == null ? null : known.get();
            if (listener != null) return;
            listener = new ProfileContrast(window, editing);
            WINDOWS.put(window, new WeakReference<>(listener));
            window.addOnAttachStateChangeListener(listener);
            if (window.isAttachedToWindow()) listener.onViewAttachedToWindow(window);
        } catch (RuntimeException | LinkageError ignored) { }
    }

    @Override public void onViewAttachedToWindow(View view) {
        ViewTreeObserver current = view.getViewTreeObserver();
        if (observer == current || !current.isAlive()) return;
        observer = current;
        current.addOnPreDrawListener(this);
        current.addOnGlobalLayoutListener(this);
        view.postInvalidateOnAnimation();
    }

    @Override public void onViewDetachedFromWindow(View view) {
        if (observer != null && observer.isAlive()) {
            observer.removeOnPreDrawListener(this);
            observer.removeOnGlobalLayoutListener(this);
        }
        observer = null;
        restore();
    }

    @Override public void onGlobalLayout() { dirty = true; }

    @Override public boolean onPreDraw() {
        try {
            if (window.isShown()) refresh();
        } catch (RuntimeException | LinkageError ignored) { }
        return true;
    }

    private void refresh() {
        long now = SystemClock.uptimeMillis();
        if (!dirty && now < nextCheck) return;
        dirty = false;
        Context context = window.getContext();
        String selected = ThemeStateStore.currentPreset(context);
        if ("default".equals(selected)) {
            if (scope != null || !saved.isEmpty()) restore();
            nextCheck = now + 240;
            return;
        }
        if (scope != null && (!scope.isShown() || scope.getRootView() != window
                || scope.getAlpha() == 0f || !scope.getGlobalVisibleRect(visible))) restore();
        if (scope == null) {
            budget = 180;
            scope = locate(window, 0);
            if (scope == null) {
                nextCheck = now + 300;
                return;
            }
        }
        if (!selected.equals(preset) || now >= nextPalette) {
            preset = selected;
            nextPalette = now + 500;
            surface = ThemeEngine.surfaceColor(context) | 0xff000000;
            page = ThemeEngine.backgroundColor(context) | 0xff000000;
            secondary = ThemeEngine.secondaryTextColor(context);
            int color = ThemeEngine.textColor(context);
            if (icon == null || color != text) icon = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
            text = color;
        }
        nextCheck = now + 180;
        budget = 640;
        if (editing) edit(scope, 0, false);
        else if (scope.getId() == 0x7f0a64fe) {
            ViewGroup content = publicContent(scope);
            if (content == null) {
                restore();
                return;
            }
            // The profile reached by swiping from a video has its own TUX header.
            // Reuse the native header owner for both planes, icons and default restoration.
            ThemeNativeTargets.header(direct(scope, 0x7f0a5249));
            profile(content, 0);
        }
        else profile(scope, 0);
    }

    private void restore() {
        for (Map.Entry<View, Saved> entry : saved.entrySet()) {
            View view = entry.getKey();
            if (view == null) continue;
            try { entry.getValue().restore(view); } catch (RuntimeException | LinkageError ignored) { }
        }
        saved.clear();
        scope = null;
        preset = null;
        dirty = true;
    }

    private static View direct(ViewGroup group, int id) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View v = group.getChildAt(i);
            if (v.getId() == id) return v;
        }
        return null;
    }

    private static ViewGroup publicContent(ViewGroup root) {
        // A public profile has sibling rs0 and hdd under v_f. The owner's profile
        // nests them inside another layout and has a different name control.
        View bar = direct(root, 0x7f0a5249);
        View body = direct(root, 0x7f0a1ab4);
        if (!(bar instanceof ViewGroup) || !(body instanceof ViewGroup)
                || direct((ViewGroup) bar, 0x7f0a5268) == null) return null;
        View refresh = direct((ViewGroup) body, 0x7f0a69fc);
        if (!(refresh instanceof ViewGroup)) return null;
        View content = direct((ViewGroup) refresh, 0x7f0a6f4e);
        if (!(content instanceof ViewGroup) || direct((ViewGroup) content, 0x7f0a6501) == null) return null;
        return (ViewGroup) content;
    }

    private ViewGroup locate(View view, int depth) {
        if (budget-- <= 0 || depth > 24 || !(view instanceof ViewGroup)
                || view.getVisibility() != View.VISIBLE || view.getAlpha() == 0 || view instanceof WebView) return null;
        ViewGroup group = (ViewGroup) view;
        int id = view.getId();
        if (editing && id == 0x7f0a6dd0 && direct(group, 0x7f0a2f56) != null
                && group.findViewById(0x7f0a651d) != null) return group; // wxg -> l95 -> va_
        if (!editing && id == 0x7f0a64fe && publicContent(group) != null) {
            return group.getGlobalVisibleRect(visible) ? group : null;
        }
        if (!editing && id == 0x7f0a6f4e && direct(group, 0x7f0a6501) != null
                && group.getGlobalVisibleRect(visible)) return group; // x7s -> v_i
        if (id == 0x7f0a187f || id == 0x7f0a1523 || id == 0x7f0a9cf2 || id == 0x7f0a6f64) return null;
        if (id == 0x7f0a800e && !editing) {
            View page = direct(group, 0x7f0a64fe); // tab_content -> v_f, bypass cached feed pages
            return page == null ? null : locate(page, depth + 1);
        }
        for (int i = 0; i < group.getChildCount() && budget > 0; i++) {
            ViewGroup match = locate(group.getChildAt(i), depth + 1);
            if (match != null) return match;
        }
        return null;
    }

    private void edit(View view, int depth, boolean card) {
        if (budget-- <= 0 || depth > 24 || view.getVisibility() != View.VISIBLE
                || view instanceof WebView || view instanceof EditText) return;
        int id = view.getId();
        int parent = view.getParent() instanceof View ? ((View) view.getParent()).getId() : View.NO_ID;
        if (id == 0x7f0a5249 || id == 0x7f0a390c) return; // native toolbar and avatar
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            boolean row = parent == 0x7f0a651d || id == 0x7f0a7841; // va_ children or yvp
            card |= row;
            if (card) {
                if (row || view.getBackground() != null) card(view);
            } else if (view == scope || id == 0x7f0a2f56 || parent == 0x7f0a2f56
                    || id == 0x7f0a6f5d || parent == 0x7f0a6f5d || id == 0x7f0a651d
                    || id == 0x7f0a0947 || id == 0x7f0a6545) {
                background(view, page);
            }
            for (int i = 0; i < group.getChildCount() && budget > 0; i++) {
                edit(group.getChildAt(i), depth + 1, card);
            }
        } else if (view instanceof TextView) {
            switch (id) {
                case 0x7f0a840c: // text_edit_avatar
                case 0x7f0a2876: // jyk
                case 0x7f0a8692: // title_tv
                case 0x7f0a4262: // osy, cell value
                case 0x7f0a590f: // t1v
                case 0x7f0a8c0e: // tvLabel
                case 0x7f0a8be4: // tvContent
                    label((TextView) view, text, false);
                    break;
                case 0x7f0a3486: // m81
                case 0x7f0a34c2: // m9n
                case 0x7f0a3487: // m82
                    label((TextView) view, secondary, false);
                    break;
            }
        } else if (card && view instanceof ImageView && "TuxIconView".equals(view.getClass().getSimpleName())
                && (id == 0x7f0a3731 || id == 0x7f0a3d41 || id == View.NO_ID)) control((ImageView) view);
    }

    private void publicTabs(ViewGroup node, int depth) {
        if (depth > 8 || node.getVisibility() != View.VISIBLE) return;
        for (int i = 0; i < node.getChildCount(); i++) {
            View v = node.getChildAt(i);
            if (v instanceof ViewGroup) publicTabs((ViewGroup) v, depth + 1);
            else if (v instanceof ImageView && (v.getId() == 0x7f0a36a5 || v.getId() == 0x7f0a0320)) {
                control((ImageView) v); // mlp, cz9
            }
        }
    }

    private void playlists(ViewGroup row) {
        View list = direct(row, 0x7f0a6261); // nrf -> usc
        if (!(list instanceof ViewGroup)) return;
        ViewGroup items = (ViewGroup) list;
        for (int i = 0; i < items.getChildCount(); i++) {
            View item = items.getChildAt(i);
            if (!(item instanceof ViewGroup)) continue;
            View chip = direct((ViewGroup) item, 0x7f0a5b14); // teu
            if (!(chip instanceof ViewGroup)) continue;
            View symbol = direct((ViewGroup) chip, 0x7f0a5b13);
            View title = direct((ViewGroup) chip, 0x7f0a5b15);
            if (!(symbol instanceof ImageView) || !(title instanceof TextView)) continue;
            control((ImageView) symbol);
            label((TextView) title, text, false);
        }
    }

    private void profile(View view, int depth) {
        if (budget-- <= 0 || depth > 24 || view.getVisibility() != View.VISIBLE
                || view instanceof WebView || view instanceof EditText) return;
        int id = view.getId();
        if (id == 0x7f0a0939 || id == 0x7f0a095c) return; // avatar
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            if (scope.getId() == 0x7f0a64fe) {
                if (id == 0x7f0a6553) { // vbq: display name only; the handle is in a separate row.
                    for (int i = 0; i < group.getChildCount(); i++) {
                        View name = group.getChildAt(i);
                        if (name instanceof TextView && name.getId() == View.NO_ID
                                && "TuxTextView".equals(name.getClass().getSimpleName())) {
                            label((TextView) name, text, false);
                        }
                    }
                    return;
                }
                if (id == 0x7f0a847b) {
                    publicTabs(group, 0);
                    return;
                }
            }
            if (id == 0x7f0a647f && !view.getGlobalVisibleRect(visible)) return; // adjacent tab
            if (id == 0x7f0a98e0) { // video_info_container; keep thumbnail and gradient intact
                View count = direct(group, 0x7f0a90f7);
                if (count instanceof TextView) label((TextView) count, Color.WHITE, true);
                return;
            }
            if (id == 0x7f0a2b98) { // kj9: notice, public playlists and video metadata
                for (int i = 0; i < group.getChildCount(); i++) {
                    View row = group.getChildAt(i);
                    if (!(row instanceof ViewGroup) || row.getVisibility() != View.VISIBLE) continue;
                    if (scope.getId() == 0x7f0a64fe && row.getId() == 0x7f0a3cd2) {
                        playlists((ViewGroup) row);
                        continue;
                    }
                    View info = direct((ViewGroup) row, 0x7f0a98e0);
                    if (info != null) {
                        profile(info, depth + 1);
                    } else if (row.getId() == View.NO_ID) {
                        View notice = row.findViewById(0x7f0a931c);
                        if (!(notice instanceof TextView) || !(notice.getParent() instanceof ViewGroup)) continue;
                        ViewGroup bar = (ViewGroup) notice.getParent();
                        View start = direct(bar, 0x7f0a3e0f), close = direct(bar, 0x7f0a3e3f);
                        if (!(start instanceof ImageView) || !(close instanceof ImageView)) continue;
                        background(bar, surface);
                        label((TextView) notice, text, false);
                        control((ImageView) start);
                        control((ImageView) close);
                    }
                }
                return;
            }
            for (int i = 0; i < group.getChildCount() && budget > 0; i++) profile(group.getChildAt(i), depth + 1);
        } else if (view instanceof TextView && (id == 0x7f0a6462 || id == 0x7f0a0398)) {
            label((TextView) view, text, false); // profile bio and links
        }
    }

    // Tint existing rounded card drawables so pressed states and corners survive.
    private void card(View view) {
        Drawable original = view.getBackground();
        if (original == null) {
            background(view, surface);
            return;
        }
        if (original instanceof ColorDrawable && ((ColorDrawable) original).getColor() == surface
                && view.getBackgroundTintList() == null) return;
        Saved s = state(view);
        if (s.plane == original) {
            background(view, surface);
            return;
        }
        ColorStateList current = view.getBackgroundTintList();
        if (current != null && current == s.appliedBackdrop && current.getDefaultColor() == surface) return;
        if (current != s.appliedBackdrop) s.backgroundTint = current;
        view.setBackgroundTintList(ColorStateList.valueOf(surface));
        s.appliedBackdrop = view.getBackgroundTintList();
    }

    private Saved state(View view) {
        Saved value = saved.get(view);
        if (value == null) {
            value = new Saved();
            saved.put(view, value);
        }
        return value;
    }

    private void background(View view, int color) {
        Drawable current = view.getBackground();
        Saved s = state(view);
        ColorStateList tint = view.getBackgroundTintList();
        if (s.plane != null && current == s.plane && s.plane.getColor() == color && tint == null) return;
        if (current != s.plane || s.plane == null) {
            s.background = current;
            s.backgroundTint = tint;
        } else if (tint != null) {
            s.backgroundTint = tint;
        }
        if (tint != null) view.setBackgroundTintList(null);
        replace(view, s.plane = new ColorDrawable(color));
    }

    private static void replace(View view, Drawable fill) {
        int l = view.getPaddingLeft(), t = view.getPaddingTop();
        int r = view.getPaddingRight(), b = view.getPaddingBottom();
        view.setBackground(fill);
        if (l != view.getPaddingLeft() || t != view.getPaddingTop()
                || r != view.getPaddingRight() || b != view.getPaddingBottom()) {
            view.setPadding(l, t, r, b);
        }
    }

    private void label(TextView label, int color, boolean overVideo) {
        Saved s = state(label);
        ColorStateList before = label.getTextColors();
        if (before != s.appliedText || label.getCurrentTextColor() != color) {
            if (before != s.appliedText) s.originalText = before;
            label.setTextColor(color);
            s.appliedText = label.getTextColors();
        }
        ColorStateList links = label.getLinkTextColors();
        if (links != null && links.getDefaultColor() != color) {
            if (links != s.appliedLinks) s.originalLinks = links;
            label.setLinkTextColor(color);
            s.appliedLinks = label.getLinkTextColors();
        }
        if (!overVideo) return;
        float dp = label.getResources().getDisplayMetrics().density;
        if (label.getShadowColor() != SHADOW || label.getShadowRadius() != 2 * dp
                || label.getShadowDx() != 0 || label.getShadowDy() != dp) {
            s.shadow = label.getShadowColor();
            s.radius = label.getShadowRadius();
            s.dx = label.getShadowDx();
            s.dy = label.getShadowDy();
            s.hasShadow = true;
            label.setShadowLayer(2 * dp, 0, dp, SHADOW);
        }
    }

    private static final int SHADOW = 0xd9000000;

    private void control(ImageView image) {
        Saved s = state(image);
        if (image.getColorFilter() != icon) {
            if (image.getColorFilter() != s.appliedFilter) s.originalFilter = image.getColorFilter();
            image.setColorFilter(icon);
            s.appliedFilter = image.getColorFilter();
        }
        ColorStateList current = image.getImageTintList();
        if (current == null || current != s.appliedTint || current.getDefaultColor() != text) {
            if (current != s.appliedTint) s.originalTint = current;
            image.setImageTintList(ColorStateList.valueOf(text));
            s.appliedTint = image.getImageTintList();
        }
    }

    private static final class Saved {
        Drawable background;
        ColorDrawable plane;
        ColorStateList appliedBackdrop, backgroundTint, originalText, appliedText, originalLinks, appliedLinks;
        int shadow;
        float radius, dx, dy;
        boolean hasShadow;
        ColorStateList originalTint, appliedTint;
        ColorFilter originalFilter, appliedFilter;

        void restore(View view) {
            if (plane != null && view.getBackground() == plane && view.getBackgroundTintList() == null) {
                replace(view, background);
                view.setBackgroundTintList(backgroundTint);
            }
            if (appliedBackdrop != null && view.getBackgroundTintList() == appliedBackdrop) {
                view.setBackgroundTintList(backgroundTint);
            }
            if (view instanceof TextView) {
                TextView label = (TextView) view;
                if (appliedText != null && label.getTextColors() == appliedText) label.setTextColor(originalText);
                if (appliedLinks != null && label.getLinkTextColors() == appliedLinks) label.setLinkTextColor(originalLinks);
                if (hasShadow && label.getShadowColor() == SHADOW) label.setShadowLayer(radius, dx, dy, shadow);
            } else if (view instanceof ImageView) {
                ImageView image = (ImageView) view;
                if (appliedFilter != null && image.getColorFilter() == appliedFilter) image.setColorFilter(originalFilter);
                if (appliedTint != null && image.getImageTintList() == appliedTint) image.setImageTintList(originalTint);
            }
        }
    }
}
