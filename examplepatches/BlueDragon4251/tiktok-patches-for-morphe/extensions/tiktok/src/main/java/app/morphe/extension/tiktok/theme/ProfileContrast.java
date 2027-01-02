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
    private final java.util.ArrayList<TextView> actions = new java.util.ArrayList<>(2);
    private final Runnable afterBind = this::checkSettledActions;
    private boolean settling;
    private final Rect visible = new Rect();
    private final View window;
    private final boolean editing;
    private ViewTreeObserver observer;
    private ViewGroup scope;
    private ViewGroup outerPager;
    private int pagerX;
    private boolean dirty = true, detail;
    private long nextDetail;
    private long nextCheck, nextPalette;
    private int budget;
    private String preset;
    private int surface, page, text, secondary;
    private ColorFilter icon, videoIcon;

    private ProfileContrast(View window, boolean editing) {
        this.window = window;
        this.editing = editing;
    }

    static void watch(Activity activity, View window) {
        if (activity == null || window == null) return;
        String owner = activity.getClass().getName();
        boolean editing = owner.equals("com.ss.android.ugc.profile.business.ur.ui.ProfileEditActivity");
        if (!editing && !owner.equals("com.ss.android.ugc.aweme.splash.SplashActivity")
                && !owner.equals("com.ss.android.ugc.aweme.main.MainActivity")
                && !owner.equals("com.ss.android.ugc.profile.platform.framework.aweme.profile.ui.UserProfileHostActivity")) return;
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
        outerPager = null;
        restore();
    }

    @Override public void onGlobalLayout() { dirty = true; }

    private void checkSettledActions() {
        settling = false;
        if (actions.isEmpty() || !window.isAttachedToWindow() || !window.isShown()) return;
        nextCheck = 0;
        window.postInvalidateOnAnimation();
    }

    @Override public boolean onPreDraw() {
        try {
            if (window.isShown()) refresh();
        } catch (RuntimeException | LinkageError ignored) { }
        return true;
    }

    private void refresh() {
        long now = SystemClock.uptimeMillis();
        // A preloaded profile can slide in without another layout. The owner's
        // cached tab may still say isShown() while the other page is in front.
        if (outerPager != null && outerPager.getRootView() != window) {
            outerPager = null;
            dirty = true;
        }
        if (outerPager != null && pagerX != outerPager.getScrollX()) {
            pagerX = outerPager.getScrollX();
            dirty = true;
        }
        if (!dirty && now < nextCheck) {
            // TUX can reset text colors after loading suggestions without
            // requesting another layout. Only inspect the bound action labels.
            for (int i = 0; i < actions.size(); i++) {
                TextView action = actions.get(i);
                Saved value = saved.get(action);
                if (value != null && action.getTextColors() != value.appliedText) {
                    dirty = true;
                    break;
                }
            }
            if (!dirty) return;
        }
        boolean layoutChanged = dirty || scope == null;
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
        // A public profile opened from search is not a page of outerPager.
        // Look at the topmost branches before the cached feed or the owner's tab.
        if (!editing && (layoutChanged || now >= nextDetail)) {
            budget = 180;
            ViewGroup page = findDetail(window, 0);
            nextDetail = now + 280;
            if (page != null && page != scope) {
                restore();
                scope = page;
                layoutChanged = true;
            } else if (page == null && detail) restore();
            detail = page != null;
        }
        if (!detail && outerPager != null) {
            ViewGroup page = swipeProfile(outerPager);
            if (page != null && page != scope) {
                restore();
                scope = page;
                layoutChanged = true;
            }
        }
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
            if (icon == null || color != text) {
                icon = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
            }
            text = color;
        }
        nextCheck = now + 180;
        budget = 640;
        if (editing) edit(scope, 0, false);
        else if (scope.getId() == 0x7f0a64fe) {
            ViewGroup content = detail ? detailContent(scope) : publicContent(scope);
            if (content == null) {
                restore();
                return;
            }
            // The profile reached by swiping from a video has its own TUX header.
            // Reuse the native header owner for both planes, icons and default restoration.
            View status = detail ? slot(scope, 0x7f0a7b2e) : direct(scope, 0x7f0a7b2e);
            if (status != null && !ThemePanelContrast.ownsPlane(status)) background(status, page);
            ThemeNativeTargets.header(detail ? slot(scope, 0x7f0a5249) : direct(scope, 0x7f0a5249));
            actions.clear();
            watchedButton();
            profile(content, 0);
            // Recheck the final fill once after a layout. A static page may
            // otherwise never draw another frame after the color animation.
            if (layoutChanged && !actions.isEmpty() && !settling) {
                settling = window.postDelayed(afterBind, 320);
            }
        }
        else profile(scope, 0);
    }

    private void restore() {
        window.removeCallbacks(afterBind);
        settling = false;
        actions.clear();
        for (Map.Entry<View, Saved> entry : saved.entrySet()) {
            View view = entry.getKey();
            if (view == null) continue;
            try { entry.getValue().restore(view); } catch (RuntimeException | LinkageError ignored) { }
        }
        saved.clear();
        scope = null;
        detail = false;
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

    // Called by the inset owner. Do not rely on the previous player's seek
    // controls: they can be detached or refer to a cached, hidden instance.
    static View frontProfile(View root) {
        WeakReference<ProfileContrast> ref = WINDOWS.get(root);
        ProfileContrast observer = ref == null ? null : ref.get();
        if (observer == null || observer.editing) return null;
        try {
            if (observer.dirty || SystemClock.uptimeMillis() >= observer.nextCheck) observer.refresh();
            return observer.detail && observer.frontmost(observer.scope) ? observer.scope : null;
        } catch (RuntimeException | LinkageError unavailable) { return null; }
    }

    private boolean frontmost(ViewGroup group) {
        if (group == null || group.getRootView() != window || !group.isShown() || group.getAlpha() == 0
                || !group.getGlobalVisibleRect(visible) || visible.width() < window.getWidth() * .85f
                || !(group.getParent() instanceof ViewGroup)) return false;
        ViewGroup parent = (ViewGroup) group.getParent();
        for (int i = 0; i < parent.getChildCount(); i++) {
            View v = parent.getChildAt(i);
            if (v == group || v.getId() != 0x7f0a6dd0 || !v.isShown() || v.getAlpha() == 0
                    || !v.getGlobalVisibleRect(visible) || visible.width() < window.getWidth() * .85f) continue;
            if (v.getZ() > group.getZ() || (v.getZ() == group.getZ() && i > parent.indexOfChild(group)))
                return false;
        }
        return true;
    }

    private static View slot(ViewGroup page, int id) {
        View match = direct(page, id);
        if (match != null) return match;
        for (int i = 0; i < page.getChildCount(); i++) {
            View child = page.getChildAt(i);
            if (!(child instanceof ViewGroup) || child.getVisibility() != View.VISIBLE) continue;
            match = direct((ViewGroup) child, id);
            if (match != null) return match;
        }
        return null;
    }

    private static ViewGroup detailContent(ViewGroup page) {
        // v_f > [one wrapper] > e_i, zev, rs0 and hdd. The same hdd and
        // w7z IDs occur in the comment panel and in the video player.
        if (slot(page, 0x7f0a0a1a) == null || slot(page, 0x7f0a7b2e) == null
                || !ThemeNavigation.isHeader(slot(page, 0x7f0a5249))) return null;
        View body = slot(page, 0x7f0a1ab4);
        if (!(body instanceof ViewGroup) || !body.isShown()) return null;
        View refresh = slot((ViewGroup) body, 0x7f0a69fc);
        if (!(refresh instanceof ViewGroup)) return null;
        View content = slot((ViewGroup) refresh, 0x7f0a6f4e);
        if (content == null) content = slot((ViewGroup) refresh, 0x7f0a64fe);
        return content instanceof ViewGroup && slot((ViewGroup) content, 0x7f0a6501) != null
                ? (ViewGroup) content : null;
    }

    private ViewGroup findDetail(View view, int depth) {
        if (budget-- <= 0 || depth > 40 || !(view instanceof ViewGroup)
                || view.getVisibility() != View.VISIBLE || view.getAlpha() == 0 || view instanceof WebView) return null;
        ViewGroup group = (ViewGroup) view;
        int id = group.getId();
        if (id == 0x7f0a64fe && frontmost(group) && detailContent(group) != null) return group;
        // Never walk feed cells, grid pages, chat or the comments list.
        if (id == 0x7f0a69fc || id == 0x7f0a647f || id == 0x7f0a1523 || id == 0x7f0a2d2e) return null;
        for (int i = group.getChildCount() - 1; i >= 0 && budget > 0; i--) {
            ViewGroup result = findDetail(group.getChildAt(i), depth + 1);
            if (result != null) return result;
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

    // The horizontal feed pager has a separate hdd > v_f sibling after
    // several hundred views in the feed. A preloaded offscreen page is not active.
    private ViewGroup swipeProfile(ViewGroup pager) {
        View holder = direct(pager, 0x7f0a1ab4);
        if (!(holder instanceof ViewGroup) || !holder.isShown() || holder.getAlpha() == 0f
                || !holder.getGlobalVisibleRect(visible) || visible.width() <= pager.getWidth() / 2) return null;
        View root = direct((ViewGroup) holder, 0x7f0a64fe);
        if (!(root instanceof ViewGroup) || !root.isShown() || root.getAlpha() == 0f
                || !root.getGlobalVisibleRect(visible) || publicContent((ViewGroup) root) == null) return null;
        return (ViewGroup) root;
    }

    private ViewGroup locate(View view, int depth) {
        if (budget-- <= 0 || depth > 24 || !(view instanceof ViewGroup)
                || view.getVisibility() != View.VISIBLE || view.getAlpha() == 0 || view instanceof WebView) return null;
        ViewGroup group = (ViewGroup) view;
        int id = view.getId();
        if (!editing && id == 0x7f0a9b0f && group.getParent() instanceof View
                && ((View) group.getParent()).getId() == 0x7f0a31fa) {
            outerPager = group;
            pagerX = group.getScrollX();
            ViewGroup swipe = swipeProfile(group);
            if (swipe != null) return swipe;
        }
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
            if (group == outerPager && group.getChildAt(i).getId() == 0x7f0a1ab4) continue;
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

    // text_navigation draws its own selection line outside the child icon strip.
    // In a one-tab profile the grid is always selected. Redraw only that line;
    // multi-tab profiles keep TikTok's animated selection and badge colors.
    private void publicTabs(ViewGroup node, int depth) {
        if (depth > 8 || node.getVisibility() != View.VISIBLE) return;
        for (int i = 0; i < node.getChildCount(); i++) {
            View v = node.getChildAt(i);
            if (v.getVisibility() != View.VISIBLE) continue;
            if (v instanceof ViewGroup) publicTabs((ViewGroup) v, depth + 1);
            else if (v instanceof ImageView && (v.getId() == 0x7f0a36a5 || v.getId() == 0x7f0a0320))
                control((ImageView) v);
        }
        if (depth != 0) return;
        View strip = node.getChildCount() == 1 ? node.getChildAt(0) : null;
        Saved s = saved.get(node);
        if (!(strip instanceof ViewGroup) || ((ViewGroup) strip).getChildCount() != 1
                || strip.getVisibility() != View.VISIBLE || strip.findViewById(0x7f0a36a5) == null
                || node.getWidth() == 0 || node.getHeight() == 0) {
            if (s != null) s.clearStrip(node);
            return;
        }
        if (s == null) s = state(node);
        float dp = node.getResources().getDisplayMetrics().density;
        int half = Math.min(node.getWidth() / 2, Math.round(20 * dp));
        int bottom = node.getHeight(), center = node.getWidth() / 2;
        if (s.strip == null) {
            s.strip = new android.graphics.drawable.GradientDrawable();
            s.strip.setCornerRadius(dp);
            node.getOverlay().add(s.strip);
        }
        if (s.stripColor != text) s.strip.setColor(s.stripColor = text);
        s.strip.setBounds(center - half, bottom - Math.max(1, Math.round(2 * dp)), center + half, bottom);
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
            if (!(symbol instanceof ImageView) || !(title instanceof TextView) || title instanceof EditText) continue;
            control((ImageView) symbol);
            label((TextView) title, text, false);
            actions.add((TextView) title);
        }
    }

    // Both "just watched" controls use opx/opy. The floating button is a
    // sibling of the refresh host, while the translucent mask belongs to a cell.
    private void watchedButton() {
        View button = slot(scope, 0x7f0a9706); // user_just_watched_btn
        if (!(button instanceof ViewGroup) || button.getVisibility() != View.VISIBLE) return;
        View pill = direct((ViewGroup) button, 0x7f0a41f1);
        if (!(pill instanceof ViewGroup) || !watchedContent((ViewGroup) pill, false)) return;
        // Keep the native radius, ripple and scroll animation.
        if (button.getBackground() != null) card(button);
        if (pill.getBackground() != null) card(pill);
    }

    private void watchedMask(ViewGroup row) {
        View mask = direct(row, 0x7f0a41f0);
        if (!(mask instanceof ViewGroup) || mask.getVisibility() != View.VISIBLE) return;
        ViewGroup overlay = (ViewGroup) mask;
        for (int i = 0; i < overlay.getChildCount(); i++) {
            View child = overlay.getChildAt(i);
            if (child instanceof ViewGroup && watchedContent((ViewGroup) child, true)) {
                // Leave the thumbnail and its play-count gradient untouched.
                background(overlay, 0x99000000);
                return;
            }
        }
    }

    private boolean watchedContent(ViewGroup container, boolean overVideo) {
        View arrow = direct(container, 0x7f0a41f2);
        View title = direct(container, 0x7f0a41f3);
        if (!(arrow instanceof ImageView) || !(title instanceof TextView) || title instanceof EditText) return false;
        if (overVideo && videoIcon == null) videoIcon = new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
        int color = overVideo ? Color.WHITE : text;
        control((ImageView) arrow, overVideo ? videoIcon : icon, color);
        label((TextView) title, color, overVideo);
        actions.add((TextView) title);
        return true;
    }

    // The primary and secondary actions share hyu. Use the actual fill rather
    // than guessing by position, relationship, language or account name.
    private void profileAction(ViewGroup group) {
        View slot = direct(group, 0x7f0a1dd6); // hz2, absent on icon-only actions
        if (!(slot instanceof ViewGroup)) return;
        View title = direct((ViewGroup) slot, 0x7f0a1dd4); // hz0
        if (!(title instanceof TextView) || title instanceof EditText) return;
        actions.add((TextView) title);
        View wrapper = group.getParent() instanceof View ? (View) group.getParent() : null;
        View button = wrapper != null && wrapper.getParent() instanceof View
                ? (View) wrapper.getParent() : null;
        boolean tux = button != null && "03IL".equals(button.getClass().getSimpleName());
        // Leave the native wrapper, ripple and neighbouring icon on their
        // original rendering path. Only the text view needs a contrast override.
        for (View part = title; part != null; ) {
            int fill = actionFill(part);
            if (Color.alpha(fill) > 0) {
                if (Color.alpha(fill) < 255) {
                    fill = ThemeEngine.compositeOver(fill, page);
                }
                label((TextView) title, ThemeEngine.ensureContrast(text, fill, 4.5), false);
                return;
            }
            if (part == (tux ? button : group) || !(part.getParent() instanceof View)) break;
            part = (View) part.getParent();
        }
        // Unfilled secondary action.
        label((TextView) title, text, false);
    }

    private android.graphics.Bitmap colorProbe;
    private android.graphics.Canvas probeCanvas;

    private int actionFill(View part) {
        Drawable bg = part.getBackground();
        if (bg == null) return Color.TRANSPARENT;
        ColorStateList colors = part.getBackgroundTintList();
        if (colors == null && bg instanceof android.graphics.drawable.GradientDrawable
                && android.os.Build.VERSION.SDK_INT >= 24) {
            colors = ((android.graphics.drawable.GradientDrawable) bg).getColor();
        }
        if (colors != null) return colors.getColorForState(part.getDrawableState(), colors.getDefaultColor());
        if (bg instanceof ColorDrawable) return ((ColorDrawable) bg).getColor();
        // A custom TUX shape can hide its fill inside a state or ripple drawable.
        // Draw only one point of that background, never the view or its children.
        Rect r = bg.getBounds();
        if (r.isEmpty() || bg instanceof android.graphics.drawable.BitmapDrawable) return Color.TRANSPARENT;
        if (colorProbe == null) {
            colorProbe = android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888);
            probeCanvas = new android.graphics.Canvas(colorProbe);
        }
        colorProbe.eraseColor(Color.TRANSPARENT);
        int level = probeCanvas.save();
        try {
            probeCanvas.translate(-r.centerX(), -r.centerY());
            bg.draw(probeCanvas);
            return colorProbe.getPixel(0, 0);
        } catch (RuntimeException | LinkageError unsupported) {
            return Color.TRANSPARENT;
        } finally {
            probeCanvas.restoreToCount(level);
        }
    }

    private void profile(View view, int depth) {
        if (budget-- <= 0 || depth > 24 || view.getVisibility() != View.VISIBLE
                || view instanceof WebView || view instanceof EditText) return;
        int id = view.getId();
        if (id == 0x7f0a0939 || id == 0x7f0a095c) return; // avatar
        if (detail && (id == 0x7f0a98e0
                || "AvatarComponentView".equals(view.getClass().getSimpleName()))) return;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            if (scope.getId() == 0x7f0a64fe) {
                if (id == 0x7f0a1dce) {
                    profileAction(group);
                    return;
                }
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
                if (id == 0x7f0a7b66) { // zgg: the empty posts panel inside the active page
                    View title = direct(group, 0x7f0a8692);
                    View detail = direct(group, 0x7f0a4e40);
                    if (title instanceof TextView && detail instanceof TextView
                            && !(title instanceof EditText) && !(detail instanceof EditText)) {
                        label((TextView) title, text, false);
                        label((TextView) detail, secondary, false);
                    }
                    return;
                }
            }
            if (id == 0x7f0a647f) {
                if (!view.getGlobalVisibleRect(visible)) return; // adjacent tab
                if (detail) {
                    // A swiped-in profile can also satisfy detailContent().
                    // Visit only v70 > nfy > hh2 > kj9, never the whole grid.
                    View body = slot(group, 0x7f0a1b3c);
                    if (body instanceof ViewGroup) {
                        View list = direct((ViewGroup) body, 0x7f0a2b98);
                        if (list instanceof ViewGroup) profile(list, depth + 1);
                    }
                    return;
                }
            }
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
                    if (scope.getId() == 0x7f0a64fe && row.getId() == 0x7f0a1ab4) watchedMask((ViewGroup) row);
                    if (detail) continue;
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
        } else if (view instanceof TextView) {
            if (id == 0x7f0a6462 || id == 0x7f0a0398) {
                label((TextView) view, text, false); // profile bio and links
            } else if (scope.getId() == 0x7f0a64fe) {
                if (id == 0x7f0a933b && view.getParent() instanceof ViewGroup
                        && isHighlightItem((ViewGroup) view.getParent())) {
                    // The title of a story highlight sits beside its Compose cover.
                    // tv_title is also used in unrelated cards.
                    label((TextView) view, text, false);
                } else if (id == 0x7f0a6487) { // v78: public bio
                    label((TextView) view, text, false);
                } else if ((detail && id == 0x7f0a654e) || "vbl".equals(ThemePanelContrast.name(view))) {
                    label((TextView) view, secondary, false);
                }
            }
        }
    }

    private static boolean isHighlightItem(ViewGroup item) {
        // The cover (hsd) sits immediately inside the title's sibling (hri).
        // A recursive lookup also matches unrelated titles in the enclosing bio.
        for (int i = 0; i < item.getChildCount(); i++) {
            View frame = item.getChildAt(i);
            if (frame instanceof ViewGroup && direct((ViewGroup) frame, 0x7f0a1cdf) != null) return true;
        }
        return false;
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
        control(image, icon, text);
    }

    private void control(ImageView image, ColorFilter icon, int text) {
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
        android.graphics.drawable.GradientDrawable strip;
        int stripColor;

        void clearStrip(View view) {
            if (strip != null) view.getOverlay().remove(strip);
            strip = null;
            stripColor = 0;
        }

        void restore(View view) {
            clearStrip(view);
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
