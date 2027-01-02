package app.morphe.extension.tiktok.theme;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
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
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/** One observer for each attached feed or dialog decor. No matching on text or user input. */
final class CommentSurface implements ViewTreeObserver.OnPreDrawListener,
        ViewTreeObserver.OnGlobalLayoutListener, ViewTreeObserver.OnWindowFocusChangeListener, View.OnAttachStateChangeListener {
    private static final Map<View, WeakReference<CommentSurface>> WINDOWS = new WeakHashMap<>();
    private final Map<View, Saved> saved = new WeakHashMap<>();
    // Only layers we acquired from NONE. Each visible voice row renews its entry on draw.
    private final Map<View, Boolean> voices = new WeakHashMap<>();
    private Paint voicePaint;
    private final Rect visible = new Rect();
    private final View window;
    private ViewTreeObserver observer;
    private ViewGroup sheet, composer;
    private int panelId, fieldId, sendId;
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
        if (view != window) return;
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
        if (view != window) {
            if (voices.remove(view) != null) releaseVoice(view);
            return;
        }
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
        // The post-save share sheet can replace the original dialog without
        // focus returning to the feed. Try before its first animated frame.
        ThemePanelContrast.popup(window);
        window.postOnAnimation(() -> ThemePanelContrast.popup(window));
        window.postDelayed(() -> ThemePanelContrast.popup(window), 160);
        window.postDelayed(() -> ThemePanelContrast.popup(window), 600);
    }

    @Override public boolean onPreDraw() {
        try {
            if (window.isShown()) {
                boolean layoutChanged = dirty;
                refresh();
                if (layoutChanged && sheet == null) ThemePanelContrast.repostLayout(window);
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
        if (sheet == null && composer == null && !dirty && now < nextCheck) return;
        boolean layoutChanged = dirty;
        dirty = false;
        Context context = window.getContext();
        String selected = ThemeStateStore.currentPreset(context);
        if ("default".equals(selected)) {
            if (sheet != null || composer != null || !saved.isEmpty()) restore();
            nextCheck = now + 240;
            return;
        }
        if ((sheet != null && !visibleHere(sheet)) || (composer != null
                && (!visibleHere(composer) || (layoutChanged && !isComposer(composer))))) restore();
        if (sheet == null && (composer == null || layoutChanged)) {
            budget = 180;
            sheet = locate(window, 0);
        }
        if (composer == null) composer = expandedComposer(layoutChanged);
        if (sheet == null && composer == null) {
            nextCheck = now + 300;
            return;
        }
        if (!selected.equals(preset) || now >= nextPalette) {
            preset = selected;
            nextPalette = now + 500;
            surface = ThemeEngine.surfaceColor(context) | 0xff000000;
            int background = ThemeEngine.backgroundColor(context) | 0xff000000;
            secondary = ThemeEngine.secondaryTextColor(context);
            int color = ThemeEngine.textColor(context);
            if (voicePaint != null && (background != input || color != text)) {
                sweepVoices(true);
                voicePaint = null;
            }
            input = background;
            if (icon == null || color != text) icon = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
            text = color;
        }
        if (sheet != null) {
            budget = 900;
            visit(sheet, 0);
            sweepVoices(false);
        }
        if (composer != null) {
            budget = 160;
            paintComposer(composer, 0);
        }
    }

    private void restore() {
        sweepVoices(true);
        voicePaint = null;
        for (Map.Entry<View, Saved> entry : saved.entrySet()) {
            View view = entry.getKey();
            if (view == null) continue;
            try { entry.getValue().restore(view); } catch (RuntimeException | LinkageError ignored) { }
        }
        saved.clear();
        sheet = composer = null;
        preset = null;
        dirty = true;
    }

    private boolean visibleHere(View view) {
        return view.isShown() && view.getRootView() == window && view.getAlpha() > 0f
                && view.getGlobalVisibleRect(visible);
    }

    // The expanded editor is a sibling of the comments sheet on the A56. Its
    // k99 panel ends ABOVE the IME spacer (rfu). Never style their shared host.
    private ViewGroup expandedComposer(boolean layoutChanged) {
        View focus = window.findFocus();
        boolean editing = focus != null && "gxs".equals(part(focus));
        if (!editing && (sheet == null || !layoutChanged)) return null;
        if (panelId == 0) {
            panelId = resource("k99", 0x7f0a2a01);
            fieldId = resource("gxs", 0x7f0a184e);
            sendId = resource("fgb", 0x7f0a106f);
        }
        // Prefer the active field's own panel over a cached or hidden duplicate.
        if (editing) {
            View v = focus;
            for (int i = 0; i < 14 && v.getParent() instanceof ViewGroup; i++) {
                ViewGroup parent = (ViewGroup) v.getParent();
                if (parent.getId() == panelId && visibleHere(parent) && isComposer(parent)) return parent;
                v = parent;
            }
        }
        // A layout pass can precede focus delivery. Do not scan the decor every frame.
        if (!layoutChanged || sheet == null) return null;
        View panel = window.findViewById(panelId);
        return panel instanceof ViewGroup && visibleHere(panel) && isComposer((ViewGroup) panel)
                ? (ViewGroup) panel : null;
    }

    private int resource(String name, int fallback) {
        int id = window.getResources().getIdentifier(name, "id", window.getContext().getPackageName());
        return id != 0 ? id : fallback;
    }

    private boolean isComposer(ViewGroup panel) {
        View field = panel.findViewById(fieldId), send = panel.findViewById(sendId);
        return "k99".equals(part(panel)) && field instanceof TextView && field.isShown()
                && "gxs".equals(part(field)) && field.getParent() instanceof ViewGroup
                && "gxq".equals(part((View) field.getParent())) && send != null && "fgb".equals(part(send));
    }

    // Prefer TikTok's resource names. Numeric fallbacks are from 48.4.2 only
    // and never override a competing resource name.
    private static String part(View view) {
        String name = ThemePanelContrast.name(view);
        if (!name.isEmpty()) return name;
        switch (view.getId()) {
            case 0x7f0a2a01: return "k99";
            case 0x7f0a184c: return "gxq";
            case 0x7f0a184d: return "gxr";
            case 0x7f0a184e: return "gxs";
            case 0x7f0a3b0b: return "nf5";
            case 0x7f0a4329: return "oyb";
            case 0x7f0a106f: return "fgb";
            case 0x7f0a76a5: return "ykk";
            case 0x7f0a76a2: return "ykh";
            case 0x7f0a76a3: return "yki";
            case 0x7f0a3f88: return "o_8";
            case 0x7f0a3ec0: return "o4t";
            case 0x7f0a3dba: return "nxq";
            case 0x7f0a41a8: return "onx";
            case 0x7f0a4069: return "ofa";
            default: return "";
        }
    }

    private void paintComposer(View view, int depth) {
        if (budget-- <= 0 || depth > 16 || view.getVisibility() != View.VISIBLE
                || view.getAlpha() == 0f || view instanceof WebView) return;
        String slot = part(view);
        switch (slot) {
            case "fgb": case "rfu": case "ips": case "jqo":
            case "gzh": case "dfx": // Preserve send state, emojis and attachments.
                return;
            case "k99": case "r5n": case "mfr": case "ipj": case "k95":
            case "nin": case "gx2": case "gxr": case "k9k": case "nf5": case "gxq":
            case "ykk": case "ykh": case "yki":
                if (!(view instanceof ViewGroup)) return;
                Drawable fill = view.getBackground();
                if (fill instanceof ColorDrawable) {
                    if (view == composer || Color.alpha(((ColorDrawable) fill).getColor()) != 0)
                        background(view, surface);
                } else if (fill != null) {
                    backdrop(view, surface); // Keep the native corner radius and outline.
                } else if (view == composer) background(view, surface);
                if ("k95".equals(slot)) return; // Do not descend into the emoji adapter.
                break;
            case "oyb":
                backdrop(view);
                return;
            case "gxs":
                if (view instanceof TextView) {
                    backdrop(view);
                    label((TextView) view, text, true);
                }
                return;
            case "o_8": case "o4t": case "nxq": case "onx": case "ofa":
                if (view instanceof ImageView) {
                    ImageView button = (ImageView) view;
                    Drawable glyph = button.getDrawable();
                    if (button.isSelected() || button.isActivated() || glyph == null
                            || glyph instanceof android.graphics.drawable.BitmapDrawable
                            || glyph instanceof android.graphics.drawable.Animatable) {
                        Saved old = saved.remove(button);
                        if (old != null) old.restore(button);
                    } else control(button);
                }
                return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount() && budget > 0; i++)
            paintComposer(group.getChildAt(i), depth + 1);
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
        if (id == 0x7f0a6ea3) {
            // Search in SplashActivity nests a second x36 around the detail player.
            // Only follow direct x36 hosts and their gz4 overlays in front-to-back
            // order. Never walk the retained pager, chat or the collapsed footer.
            for (int i = group.getChildCount() - 1; i >= 0 && budget > 0; i--) {
                View child = group.getChildAt(i);
                if (child.getId() != 0x7f0a187f && child.getId() != 0x7f0a6ea3) continue;
                ViewGroup found = locate(child, depth + 1);
                if (found != null) return found;
            }
            return null;
        }
        if (id == 0x7f0a1523 || id == 0x7f0a9cf2 || id == 0x7f0a4c3e) return null;
        for (int i = group.getChildCount() - 1; i >= 0 && budget > 0; i--) {
            ViewGroup found = locate(group.getChildAt(i), depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    // The recorder reuses gwe and its waveform. Only the comment's own gwb contains
    // the playback bubble and transcript together. Map their native ink once.
    private void voice(ViewGroup group) {
        if (!(group.getParent() instanceof ViewGroup)
                || ((ViewGroup) group.getParent()).getId() != 0x7f0a1abb // hdk
                || !group.isHardwareAccelerated() || !visibleHere(group)) return;
        ViewGroup player = direct(group, 0x7f0a1817); // gwa
        ViewGroup row = player == null ? null : direct(player, 0x7f0a181b); // gwe
        if (row == null) return;
        View wave = row.findViewById(0x7f0a9c92); // wave_view_audio_preview
        View time = row.findViewById(0x7f0a8ccd); // tv_audio_playback_time
        if (wave == null || wave.getParent() != row || !(time instanceof TextView)
                || time.getParent() != row || !time.isShown()) return;
        // A light timestamp indicates that TikTok already uses a dark player.
        int ink = ((TextView) time).getCurrentTextColor();
        if (Color.alpha(ink) == 0 || Color.luminance(ink) >= .45f) return;
        int type = group.getLayerType();
        if (type == View.LAYER_TYPE_NONE) {
            if (voicePaint == null) {
                if (!ThemeEngine.isDarkUi(group.getContext())) return;
                voicePaint = SparkPanel.palette(input, text);
            }
            group.setLayerType(View.LAYER_TYPE_HARDWARE, voicePaint);
            if (!voices.containsKey(group)) group.addOnAttachStateChangeListener(this);
        } else if (type != View.LAYER_TYPE_HARDWARE || !voices.containsKey(group)) return;
        voices.put(group, Boolean.TRUE);
    }

    private void releaseVoice(View group) {
        group.removeOnAttachStateChangeListener(this);
        if (group.getLayerType() == View.LAYER_TYPE_HARDWARE) group.setLayerType(View.LAYER_TYPE_NONE, null);
    }

    private void sweepVoices(boolean all) {
        if (voices.isEmpty()) return;
        Iterator<Map.Entry<View, Boolean>> it = voices.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<View, Boolean> entry = it.next();
            if (!all && entry.getValue()) entry.setValue(Boolean.FALSE);
            else {
                View group = entry.getKey();
                it.remove();
                if (group != null) releaseVoice(group);
            }
        }
    }

    private void visit(View view, int depth) {
        if (view == composer || budget-- <= 0 || depth > 32 || view.getVisibility() != View.VISIBLE
                || view.getAlpha() == 0f || view instanceof WebView) return;
        int id = view.getId();
        switch (id) {
            case 0x7f0a1818: // gwb, no separate tints inside the composited bubble
                if (view instanceof ViewGroup) voice((ViewGroup) view);
                return;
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

    private void backdrop(View view) { backdrop(view, input); }

    private void backdrop(View view, int color) {
        if (view.getBackground() == null) return;
        Saved s = state(view);
        ColorStateList current = view.getBackgroundTintList();
        if (current != null && current == s.appliedBackdrop && current.getDefaultColor() == color) return;
        if (current != s.appliedBackdrop) s.backgroundTint = current;
        view.setBackgroundTintList(ColorStateList.valueOf(color));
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
