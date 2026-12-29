package app.morphe.extension.tiktok.theme;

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
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/** One observer for each attached feed or dialog decor. No matching on text or user input. */
final class CommentSurface implements ViewTreeObserver.OnPreDrawListener,
        ViewTreeObserver.OnGlobalLayoutListener, ViewTreeObserver.OnWindowFocusChangeListener, View.OnAttachStateChangeListener {
    private static final Map<View, WeakReference<CommentSurface>> WINDOWS = new WeakHashMap<>();
    private final Map<View, Saved> saved = new WeakHashMap<>();
    private final Rect visible = new Rect();
    private final View window;
    private ViewTreeObserver observer;
    private ViewGroup sheet;
    private boolean dirty = true;
    private long nextCheck, nextPalette, nextDialog;
    private int budget;
    private String preset;
    private int surface, input, text, secondary;
    private ColorFilter icon;

    private CommentSurface(View window) { this.window = window; }

    static void watch(View window) {
        if (window == null) return;
        try {
            WeakReference<CommentSurface> known = WINDOWS.get(window);
            CommentSurface listener = known == null ? null : known.get();
            if (listener != null) return;
            listener = new CommentSurface(window);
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
        current.addOnWindowFocusChangeListener(this);
        // A dialog discovered after its first draw may already be idle.
        view.postInvalidateOnAnimation();
    }

    @Override public void onViewDetachedFromWindow(View view) {
        if (observer != null && observer.isAlive()) {
            observer.removeOnPreDrawListener(this);
            observer.removeOnGlobalLayoutListener(this);
            observer.removeOnWindowFocusChangeListener(this);
        }
        observer = null;
        window.removeCallbacks(afterLayout);
        posted = false;
        restore();
    }

    private boolean posted;
    private final Runnable afterLayout = this::finishLayout;

    private void finishLayout() {
        posted = false;
        if (!window.isAttachedToWindow() || !window.isShown()) return;
        if (sheet == null) ThemePanelContrast.visible(window);
    }

    @Override public void onGlobalLayout() {
        dirty = true;
        if (!posted) {
            posted = true;
            window.postDelayed(afterLayout, 320L);
        }
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        if (focused || android.os.Build.VERSION.SDK_INT < 29) return;
        window.postDelayed(() -> ThemePanelContrast.popup(window), 160);
        window.postDelayed(() -> ThemePanelContrast.popup(window), 600);
    }

    @Override public boolean onPreDraw() {
        try {
            if (window.isShown()) {
                boolean layoutChanged = dirty;
                refresh();
                if (sheet == null) ThemePanelContrast.refreshRoot(window);
                long now = SystemClock.uptimeMillis();
                if (sheet != null && (layoutChanged || now >= nextDialog)) {
                    nextDialog = now + 150;
                    ThemePanelContrast.sortMenu(window);
                }
            }
        } catch (RuntimeException | LinkageError ignored) { }
        return true;
    }

    private void refresh() {
        long now = SystemClock.uptimeMillis();
        if (sheet == null && !dirty && now < nextCheck) return;
        dirty = false;
        Context context = window.getContext();
        String selected = ThemeStateStore.currentPreset(context);
        if ("default".equals(selected)) {
            if (sheet != null || !saved.isEmpty()) restore();
            nextCheck = now + 240;
            return;
        }
        if (sheet != null && (!sheet.isShown() || sheet.getRootView() != window
                || sheet.getAlpha() == 0f || !sheet.getGlobalVisibleRect(visible))) restore();
        if (sheet == null) {
            budget = 180;
            sheet = locate(window, 0);
            if (sheet == null) {
                nextCheck = now + 300;
                return;
            }
        }
        if (!selected.equals(preset) || now >= nextPalette) {
            preset = selected;
            nextPalette = now + 500;
            surface = ThemeEngine.surfaceColor(context) | 0xff000000;
            input = ThemeEngine.backgroundColor(context) | 0xff000000;
            secondary = ThemeEngine.secondaryTextColor(context);
            int color = ThemeEngine.textColor(context);
            if (icon == null || color != text) icon = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
            text = color;
        }
        budget = 900;
        visit(sheet, 0);
    }

    private void restore() {
        for (Map.Entry<View, Saved> entry : saved.entrySet()) {
            View view = entry.getKey();
            if (view == null) continue;
            try { entry.getValue().restore(view); } catch (RuntimeException | LinkageError ignored) { }
        }
        saved.clear();
        sheet = null;
        preset = null;
        dirty = true;
    }

    // The active 48.4.2 sheet is a sibling of the feed in gz4, not a pager page.
    // In a separate dialog we still require the same outer ku8 -> qb_ -> h0g chain.
    private static ViewGroup direct(ViewGroup parent, int id) {
        for (int i = parent.getChildCount() - 1; i >= 0; i--) {
            View v = parent.getChildAt(i);
            if (v.getId() == id && v instanceof ViewGroup && v.getVisibility() == View.VISIBLE) {
                return (ViewGroup) v;
            }
        }
        return null;
    }

    private ViewGroup locate(View view, int depth) {
        if (budget-- <= 0 || depth > 16 || !(view instanceof ViewGroup)
                || view.getVisibility() != View.VISIBLE || view.getAlpha() == 0f || view instanceof WebView) return null;
        ViewGroup group = (ViewGroup) view;
        int id = group.getId();
        if (id == 0x7f0a2d2e) { // ku8 also occurs inside h0g. Match only the outer sheet.
            ViewGroup column = direct(group, 0x7f0a4a85);
            return column != null && direct(column, 0x7f0a18b1) != null
                    && group.isShown() && group.getGlobalVisibleRect(visible) ? group : null;
        }
        if (id == 0x7f0a6ea3) { // x36: only inspect the overlay host, never its chat or feed siblings.
            ViewGroup overlay = direct(group, 0x7f0a187f);
            return overlay == null ? null : locate(overlay, depth + 1);
        }
        if (id == 0x7f0a1523 || id == 0x7f0a9cf2 || id == 0x7f0a4c3e) return null;
        for (int i = group.getChildCount() - 1; i >= 0 && budget > 0; i--) {
            ViewGroup found = locate(group.getChildAt(i), depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    private void visit(View view, int depth) {
        if (budget-- <= 0 || depth > 32 || view.getVisibility() != View.VISIBLE
                || view.getAlpha() == 0f || view instanceof WebView) return;
        int id = view.getId();
        switch (id) {
            case 0x7f0a2cfe: // avatar
            case 0x7f0a1866: // attachment
            case 0x7f0a6c5b: // sibling content page
            case 0x7f0a188d: // draft media
                return;
            case 0x7f0a4a85: // qb_, includes the space below the composer
            case 0x7f0a18fd: // h2i
            case 0x7f0a183d: // gxb
            case 0x7f0a18af: // h0e
            case 0x7f0a18ae: // h0d
            case 0x7f0a802b: // tab_layout
            case 0x7f0a18b1: // h0g
            case 0x7f0a2d2f: // ku9
            case 0x7f0a69be: // w6a, list
            case 0x7f0a43c1: // p2f
            case 0x7f0a1abb: // hdk, comment row
            case 0x7f0a43b5: // p24, replies
            case 0x7f0a2a54: // kah
            case 0x7f0a3b95: // niv
            case 0x7f0a184d: // gxr
            case 0x7f0a3b0b: // nf5
            case 0x7f0a184c: // gxq, composer
                if (view instanceof ViewGroup) background(view, surface);
                break;
            case 0x7f0a39f4: // n8l
            case 0x7f0a1823: // gwm
            case 0x7f0a1887: // gzb
            case 0x7f0a05ae: // dfx
                // Overlay siblings must not cover the title or composer.
                background(view, Color.TRANSPARENT);
                break;
            case 0x7f0a4329: // oyb, rounded backdrop behind gxs
                backdrop(view);
                break;
            case 0x7f0a184e: // gxs, do not access the contents of the editor
                if (view instanceof TextView) label((TextView) view, text, true);
                return;
            case android.R.id.text1: // Tab labels use a framework ID, not a TikTok resource.
            case 0x7f0a6454: // v5u
            case 0x7f0a76b9: // yl4
            case 0x7f0a8605: // title
            case 0x7f0a1b1d: // hg8
                if (view instanceof TextView) label((TextView) view, text, false);
                break;
            case 0x7f0a6a54: // relation label
            case 0x7f0a6291: // attribution
            case 0x7f0a6a59: // attribution detail
            case 0x7f0a18f8: // h2d
            case 0x7f0a18c8: // h13
            case 0x7f0a91c6: // tv_reply_comment_title
            case 0x7f0a8fc4: // tv_like_count
                if (view instanceof TextView) label((TextView) view, secondary, false);
                break;
            case 0x7f0a09f7: // e9k, close. Its native circular backing is also white.
                backdrop(view);
                if (view instanceof ImageView) closeButton((ImageView) view);
                break;
            case 0x7f0a3fb8: // neutral thumbs and heart outlines
            case 0x7f0a3eaa:
            case 0x7f0a3f45:
            case 0x7f0a418f:
            case 0x7f0a40ff:
                if (view.isSelected() || view.isActivated()) {
                    Saved old = saved.remove(view);
                    if (old != null) old.restore(view);
                } else if (view instanceof ImageView) {
                    ImageView mark = (ImageView) view;
                    ColorStateList colors = mark.getImageTintList();
                    int tint = colors == null ? 0 : colors.getColorForState(view.getDrawableState(), colors.getDefaultColor());
                    if (Math.max(Color.red(tint), Math.max(Color.green(tint), Color.blue(tint))) < 155) control(mark);
                }
                break;
            case 0x7f0a7fab: // switch_sort
            case 0x7f0a39d8: // n7u
            case 0x7f0a39cf: // n7l
            case 0x7f0a3f88: // o_8
            case 0x7f0a3ec0: // o4t
            case 0x7f0a3dba: // nxq
                if (view instanceof ImageView) control((ImageView) view);
                break;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = group.getChildCount() - 1; i >= 0 && budget > 0; i--) {
            visit(group.getChildAt(i), depth + 1);
        }
    }

    private void backdrop(View view) {
        if (view.getBackground() == null) return;
        Saved s = state(view);
        ColorStateList current = view.getBackgroundTintList();
        if (current != null && current == s.appliedBackdrop && current.getDefaultColor() == input) return;
        if (current != s.appliedBackdrop) s.backgroundTint = current;
        view.setBackgroundTintList(ColorStateList.valueOf(input));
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
        if (color == Color.TRANSPARENT && current == null) return;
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

    private void label(TextView label, int color, boolean composer) {
        Saved s = state(label);
        ColorStateList before = label.getTextColors();
        if (before != s.appliedText || label.getCurrentTextColor() != color) {
            if (before != s.appliedText) s.originalText = before;
            label.setTextColor(color);
            s.appliedText = label.getTextColors();
        }
        if (!composer) return;
        ColorStateList hint = label.getHintTextColors();
        if (hint != null && (hint != s.appliedHint || label.getCurrentHintTextColor() != secondary)) {
            if (hint != s.appliedHint) s.originalHint = hint;
            label.setHintTextColor(secondary);
            s.appliedHint = label.getHintTextColors();
        }
    }

    private void closeButton(ImageView image) {
        Saved state = state(image);
        if (state.close == null || image.getDrawable() != state.close) {
            state.nativeClose = image.getDrawable();
            image.setImageDrawable(state.close = new Cross(image));
        }
        control(image);
    }

    // The light close icon is a composite disc and glyph. Applying a single
    // SRC_IN tint to that disc erases the cross. Keep its original click target.
    private static final class Cross extends Drawable {
        final android.graphics.Paint ink = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        final int side;
        Cross(View view) {
            side = Math.max(1, Math.round(28 * view.getResources().getDisplayMetrics().density));
            ink.setColor(Color.WHITE);
            ink.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            ink.setStrokeWidth(side * .075f);
        }
        @Override public void draw(android.graphics.Canvas canvas) {
            Rect r = getBounds();
            float x = r.exactCenterX(), y = r.exactCenterY(), d = Math.min(r.width(), r.height()) * .195f;
            canvas.drawLine(x-d,y-d,x+d,y+d,ink);
            canvas.drawLine(x-d,y+d,x+d,y-d,ink);
        }
        @Override public int getIntrinsicHeight() { return side; }
        @Override public int getIntrinsicWidth() { return side; }
        @Override public void setAlpha(int alpha) { ink.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) { ink.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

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
        Drawable background, nativeClose, close;
        ColorDrawable plane;
        ColorStateList appliedBackdrop, backgroundTint, originalText, appliedText, originalHint, appliedHint;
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
                if (appliedHint != null && label.getHintTextColors() == appliedHint) label.setHintTextColor(originalHint);
            } else if (view instanceof ImageView) {
                ImageView image = (ImageView) view;
                if (appliedFilter != null && image.getColorFilter() == appliedFilter) image.setColorFilter(originalFilter);
                if (appliedTint != null && image.getImageTintList() == appliedTint) image.setImageTintList(originalTint);
                if (close != null && image.getDrawable() == close) image.setImageDrawable(nativeClose);
            }
        }
    }
}
