package app.morphe.extension.tiktok.theme;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.ViewTreeObserver;
import android.text.Layout;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;

/** Keep the caption, author and action counts legible over a moving video. */
final class FeedOverlayContrast {
    private static final int SHADOW = 0xFA000000;
    private static final int CLEAR = 4;
    private static final Map<View, Shade> SHADES = new WeakHashMap<>();
    private static final Map<TextView, Style> STYLES = new WeakHashMap<>();
    private static final Map<View, LayoutStyle> LAYOUTS = new WeakHashMap<>();

    private static final Map<View, Watch> WATCHED = new WeakHashMap<>();
    private static final Map<View, Dimmed> DIMMED = new WeakHashMap<>();

    private FeedOverlayContrast() { }

    static void friends(ViewGroup header) {
        // Only the header gets a scrim, never the avatars or full-screen pager.
        Shade.apply(header, 1);
    }

    static void beforeDraw(ViewGroup pager) {
        // In 48.4.2 the strip is a sibling of the feed pager, not its child.
        if (pager.getId() == 0x7f0a9b0f && pager.getParent() instanceof ViewGroup
                && ((ViewGroup) pager.getParent()).getId() == 0x7f0a2d3a) {
            refresh((ViewGroup) pager.getParent());
        } else if (homePager(pager)) refresh(pager);
    }

    // DetailActivity uses the same feed cells for offline videos but has no home pager.
    static void refresh(ViewGroup pager) {
        if ("default".equals(ThemeStateStore.currentPreset(pager.getContext()))) {
            for (Watch watch : WATCHED.values()) watch.remove();
            WATCHED.clear();
            for (Map.Entry<View, Dimmed> entry : DIMMED.entrySet()) {
                View v = entry.getKey();
                if (v != null) entry.getValue().restore(v);
            }
            DIMMED.clear();
            for (Map.Entry<View, Shade> entry : SHADES.entrySet()) {
                View target = entry.getKey();
                if (target != null) entry.getValue().restore(target);
            }
            SHADES.clear();
            if (!STYLES.isEmpty()) {
                for (Map.Entry<TextView, Style> entry : STYLES.entrySet()) {
                    TextView text = entry.getKey();
                    if (text != null) entry.getValue().restore(text);
                }
                STYLES.clear();
            }
            if (!LAYOUTS.isEmpty()) {
                for (Map.Entry<View, LayoutStyle> entry : LAYOUTS.entrySet()) {
                    View view = entry.getKey();
                    if (view != null) entry.getValue().restore(view);
                }
                LAYOUTS.clear();
            }
            return;
        }
        apply(pager, 0, 0);
    }

    private static boolean homePager(ViewGroup pager) {
        // Several pagers inherit dispatchDraw from the same base. Only the concrete
        // HomepageViewPagerAssem pager verified in 48.4.2 owns these view IDs.
        for (Class<?> type = pager.getClass(); type != ViewGroup.class && type != null;
                type = type.getSuperclass()) {
            if ("X.0615".equals(type.getName())) return true;
        }
        return false;
    }

    // IDs from the 48.4.2 home feed hierarchy. Names such as "title" and "desc"
    // are reused by other panels, so require a matching video branch first.
    private static final int CAPTION = 1, ACTIONS = 2, LABEL = 3;
    private static final int HEADER = 4, TABS = 5, VIDEO = 6, STICKERS = 7;

    private static int role(int parentRole, int id) {
        switch (id) {
            case 0x7f0a8624: return HEADER; // title_bar_container
            case 0x7f0a8843: return VIDEO; // top_widget_container
            case 0x7f0a9955: return STICKERS; // video_sticker_container_area
            case 0x7f0a6dd0: // wxg, video author row
            case 0x7f0a1a0a: return CAPTION; // h9s, video caption
            case 0x7f0a3bf0: return ACTIONS; // nlb
        }
        if (parentRole == HEADER && id == 0x7f0a6d86) {
            return TABS; // wvg, feed tabs; exclude other title bars and their controls
        } else if (parentRole == VIDEO) {
            switch (id) {
                case 0x7f0a9133: // tv_post_time is also a sibling of the author row
                case 0x7f0a1a04: // h9m holds the anonymous translation action
                case 0x7f0a425a: // osq, FeedBottomLabelLayout
                case 0x7f0a2b73: // ki9, disclosure
                case 0x7f0a9878: // video_caption_layout, auto captions
                case 0x7f0a2baa: // feed_multi_tag_layout, including content disclosures
                case 0x7f0a8903: // translation_status_view, also used in comments
                    return LABEL;
            }
        } else if (parentRole == STICKERS && id == 0x7f0a84c8) {
            return LABEL; // text_translate on video stickers
        } else if (parentRole == CAPTION) {
            switch (id) {
                case 0x7f0a1fcf: // desc
                case 0x7f0a8605: // title
                case 0x7f0a9133: // tv_post_time
                case 0x7f0a8e13: // tv_desc
                case 0x7f0a8e19: // tv_desc_txt_only
                case 0x7f0a0dca: // ez1, inline caption actions including anonymous translation labels
                case 0x7f0a9351: // tv_toggle
                case 0x7f0a88f0: // translate_button_container
                case 0x7f0a88ef: // translate_button
                case 0x7f0a0292: // cve, alternate action beside the caption toggle
                case 0x7f0a1369: // g0x, secondary caption action
                case 0x7f0a5300: // rwy, secondary caption text
                    return LABEL;
            }
        } else if (parentRole == ACTIONS) {
            switch (id) {
                case 0x7f0a210e: // ikb, like count
                case 0x7f0a1837: // gx6, comment count
                case 0x7f0a2b13: // kfn, bookmark count
                case 0x7f0a7483: // y6t, share count
                    return LABEL;
            }
        }
        return parentRole;
    }

    private static void apply(ViewGroup group, int parentRole, int depth) {
        if (depth > 80) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View view = group.getChildAt(i);
            if (view == null || view.getVisibility() != View.VISIBLE) continue;
            int id = view.getId();
            // The generic wxg id also appears on sheets and the root of DetailActivity.
            int role = id == 0x7f0a6dd0 && !"InteractLinearLayout".equals(view.getClass().getSimpleName())
                    ? 0 : role(parentRole, id);
            // The compact disclosure below a caption is an anonymous text child
            // of nl8 -> h8b. Other panels reuse the same row ID.
            if (parentRole == VIDEO && id == 0x7f0a19d4 && group.getId() == 0x7f0a3bec) {
                role = LABEL;
                liftAlpha(view);
                Shade.apply(view, 0);
            }
            // Spoken captions are attached and removed between video cell binds. On
            // 48.4.2 they live under ytp -> g0j -> g1k, outside video_caption_layout.
            if (parentRole == VIDEO && id == 0x7f0a135b && group.getId() == 0x7f0a77f7
                    && view instanceof ViewGroup) Watch.install((ViewGroup) view, VIDEO);
            if (parentRole == VIDEO && id == 0x7f0a1389 && group.getId() == 0x7f0a1381
                    && group.getParent() instanceof View && ((View) group.getParent()).getId() == 0x7f0a135b
                    && "X.08dT".equals(view.getClass().getName())) {
                role = LABEL;
                Shade.apply(view, 0);
            }
            // Only the repost label gets a backing. Its avatar and reshare
            // button are independent controls inside the same animated row.
            if (parentRole == VIDEO && id == View.NO_ID && view instanceof TextView
                    && "03Im".equals(group.getClass().getSimpleName())
                    && group.getParent() instanceof View && "0OKY".equals(group.getParent().getClass().getSimpleName())
                    && group.getParent().getParent() instanceof View
                    && group.getParent().getParent().getParent() instanceof View
                    && ((View) group.getParent().getParent().getParent()).getId() == 0x7f0a6b5e) {
                role = LABEL;
                Shade.apply(view, 0);
            }
            if (role == TABS && id == 0x7f0a6d86 && view instanceof ViewGroup) {
                clearFeedHeader((ViewGroup) view);
                Watch.install((ViewGroup) view, TABS);
            }
            if (parentRole == VIDEO && id == 0x7f0a3bec && view instanceof ViewGroup) {
                Watch.install((ViewGroup) view, VIDEO); // nl8: disclosure, author, caption, translation
            }
            if (parentRole == VIDEO && id == 0x7f0a3bf0 && view instanceof ViewGroup) {
                Shade.apply(view, 3);
                Watch.install((ViewGroup) view, ACTIONS);
            }
            if (role == TABS && (id == android.R.id.text1 || "X.06O4".equals(view.getClass().getName())
                    || "X.06P8".equals(view.getClass().getName()))) liftAlpha(view);
            if (role == TABS && group.getId() == 0x7f0a6d86 && (id == 0x7f0a35b1 || id == 0x7f0a35b4)
                    && view instanceof android.widget.ImageView) Shade.iconShadow(view);
            if (role == LABEL && view instanceof TextView) {
                liftAlpha(view);
                if (withinCaptions(view)) Shade.apply(view, 0);
            }
            if (role == LABEL && (id == 0x7f0a2b73 || id == 0x7f0a9133 || id == 0x7f0a88ef
                    || id == 0x7f0a2baa || (view instanceof TextView && id == View.NO_ID
                    && group.getParent() instanceof View && group.getParent().getParent() instanceof View
                    && ((View) group.getParent().getParent()).getId() == 0x7f0a1a04))) Shade.apply(view, 0);
            if (id == 0x7f0a3252 && view.getParent() instanceof View && ((View) view.getParent()).getId() == 0x7f0a9a4f
                    && view.getHeight() > 0 && view.getHeight() < group.getHeight() / 2) Shade.apply(view, 2);
            if (view instanceof ViewGroup) {
                if (id != 0x7f0a2d2e && id != 0x7f0a29c6 && !ThemeNativeTargets.isOwned(view)) {
                    apply((ViewGroup) view, role, depth + 1);
                }
            } else if (view instanceof TextView && (role == LABEL ||
                    // TUX assigns android.R.id.text1 to all four titles on 48.4.2.
                    (role == TABS && (view.getBackground() == null || "TuxTextView".equals(view.getClass().getSimpleName())) &&
                            (id == android.R.id.text1 || id == View.NO_ID || (id >>> 24) == 0)))) {
                TextView text = (TextView) view;
                Style style = STYLES.get(text);
                if (style == null) {
                    style = new Style(text);
                    STYLES.put(text, style);
                }
                style.apply(text);
            } else if (role == LABEL && "X.08dT".equals(view.getClass().getName())) {
                LayoutStyle.apply(view);
            }
        }
    }

    // The title container spans the entire player. Clear only the tab strip
    // and its status-bar decorations, leaving the tab text and indicator intact.
    private static void clearFeedHeader(ViewGroup tabs) {
        if (tabs.getBackground() != null) Shade.apply(tabs, CLEAR);
        if (!(tabs.getParent() instanceof ViewGroup)) return;
        ViewGroup wrapper = (ViewGroup) tabs.getParent();
        if (wrapper.getId() != View.NO_ID || !(wrapper.getParent() instanceof ViewGroup)) return;
        ViewGroup header = (ViewGroup) wrapper.getParent();
        if (header.getId() != 0x7f0a8624 || !(header.getParent() instanceof ViewGroup)) return;
        ViewGroup feed = (ViewGroup) header.getParent();
        if (feed.getId() != 0x7f0a2d3a) return;
        if (wrapper.getBackground() != null) Shade.apply(wrapper, CLEAR);
        for (int i = 0; i < header.getChildCount(); i++) {
            View child = header.getChildAt(i);
            if (child.getId() == 0x7f0a7b2e && child.getBackground() != null) Shade.apply(child, CLEAR);
        }
        for (int i = 0; i < feed.getChildCount(); i++) {
            View child = feed.getChildAt(i);
            if (child.getId() == 0x7f0a867f && child instanceof android.widget.ImageView
                    && child.getAlpha() > 0f) overrideAlpha(child, 0f); // title_shadow
        }
    }

    private static boolean withinCaptions(View view) {
        for (int i = 0; i < 7 && view != null; i++) {
            if (view.getId() == 0x7f0a9878) return true;
            view = view.getParent() instanceof View ? (View) view.getParent() : null;
        }
        return false;
    }

    private static void liftAlpha(View view) {
        float alpha = view.getAlpha();
        if (alpha >= 0.4f && alpha < 1f) overrideAlpha(view, 1f);
    }

    private static void overrideAlpha(View view, float target) {
        Dimmed saved = DIMMED.get(view);
        if (saved == null) {
            saved = new Dimmed();
            DIMMED.put(view, saved);
            view.addOnAttachStateChangeListener(saved);
        }
        saved.alpha = view.getAlpha();
        saved.applied = target;
        view.setAlpha(target);
    }

    private static final class Dimmed implements View.OnAttachStateChangeListener {
        float alpha, applied;
        void restore(View view) {
            view.removeOnAttachStateChangeListener(this);
            if (view.getAlpha() == applied) view.setAlpha(alpha);
        }
        @Override public void onViewAttachedToWindow(View view) { }
        @Override public void onViewDetachedFromWindow(View view) {
            DIMMED.remove(view);
            restore(view);
        }
    }

    // Only rescan the three confirmed overlay subtrees at draw time. Never walk the
    // decor from a listener: the same window can contain comments and other sheets.
    private static final class Watch implements ViewTreeObserver.OnPreDrawListener,
            View.OnAttachStateChangeListener {
        final WeakReference<ViewGroup> ref;
        final int role;

        Watch(ViewGroup view, int role) {
            ref = new WeakReference<>(view);
            this.role = role;
        }

        static void install(ViewGroup view, int role) {
            if (WATCHED.containsKey(view) || !view.isAttachedToWindow()) return;
            Watch watch = new Watch(view, role);
            view.getViewTreeObserver().addOnPreDrawListener(watch);
            view.addOnAttachStateChangeListener(watch);
            WATCHED.put(view, watch);
        }

        @Override public boolean onPreDraw() {
            try {
                ViewGroup view = ref.get();
                if (view == null || !view.isShown()) return true;
                if ("default".equals(ThemeStateStore.currentPreset(view.getContext()))) {
                    refresh(view);
                } else {
                    if (role == TABS) clearFeedHeader(view);
                    if (role == ACTIONS) Shade.apply(view, 3);
                    apply(view, role, 0);
                }
            } catch (Throwable ignored) { }
            return true;
        }

        void remove() {
            View view = ref.get();
            if (view == null) return;
            view.removeOnAttachStateChangeListener(this);
            ViewTreeObserver observer = view.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnPreDrawListener(this);
        }

        @Override public void onViewAttachedToWindow(View view) { }
        @Override public void onViewDetachedFromWindow(View view) {
            WATCHED.remove(view);
            remove();
        }
    }

    // nlb spans the video width, but its four glyphs occupy only the trailing 64dp.
    // Paint behind the controls. Leave likes, saves, avatars and their state colors intact.
    private static final class ActionShade extends Drawable {
        final Paint paint = new Paint();
        final float width;
        ActionShade(View view) { width = view.getResources().getDisplayMetrics().density * 100f; }
        @Override protected void onBoundsChange(Rect bounds) {
            float span = Math.min(width, bounds.width() * 0.30f);
            if (span <= 0f) return;
            Shader horizontal = new LinearGradient(bounds.right - span, 0, bounds.right, 0,
                    new int[] {0, 0x43000000, 0x96000000, 0x8c000000},
                    new float[] {0, 0.32f, 0.68f, 1}, Shader.TileMode.CLAMP);
            if (android.os.Build.VERSION.SDK_INT >= 28 && bounds.height() > 0) {
                Shader mask = new LinearGradient(0, bounds.top, 0, bounds.bottom,
                        new int[] {0, Color.BLACK, Color.BLACK, 0},
                        new float[] {0, 0.19f, 0.84f, 1}, Shader.TileMode.CLAMP);
                horizontal = new android.graphics.ComposeShader(horizontal, mask, android.graphics.PorterDuff.Mode.DST_IN);
            }
            paint.setShader(horizontal);
        }
        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            canvas.drawRect(Math.max(b.left, b.right - width), b.top, b.right, b.bottom, paint);
        }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // Never paint title_bar_container itself. It is the size of the whole player.
    private static final class Shade implements View.OnAttachStateChangeListener {
        Drawable nativeValue, applied;
        ColorStateList nativeTint;
        boolean icon;

        // LIVE and Search have no text paint. The blurred alpha mask is local
        // to each glyph and keeps the original, potentially colored icon above it.
        static void iconShadow(View view) {
            if (android.os.Build.VERSION.SDK_INT < 31 || !view.isHardwareAccelerated()
                    || view.getBackground() != null || SHADES.containsKey(view)) return;
            try {
                float radius = Math.max(1f, view.getResources().getDisplayMetrics().density);
                android.graphics.RenderEffect mask = android.graphics.RenderEffect.createColorFilterEffect(
                        new android.graphics.PorterDuffColorFilter(SHADOW, android.graphics.PorterDuff.Mode.SRC_IN));
                android.graphics.RenderEffect edge = android.graphics.RenderEffect.createBlurEffect(
                        radius, radius, mask, Shader.TileMode.DECAL);
                view.setRenderEffect(android.graphics.RenderEffect.createBlendModeEffect(edge,
                        android.graphics.RenderEffect.createOffsetEffect(0f, 0f), android.graphics.BlendMode.SRC_OVER));
                Shade shade = new Shade();
                shade.icon = true;
                SHADES.put(view, shade);
                view.addOnAttachStateChangeListener(shade);
            } catch (RuntimeException | LinkageError ignored) { }
        }

        static void apply(View view, int type) {
            Shade s = SHADES.get(view);
            if (s == null) {
                s = new Shade();
                SHADES.put(view, s);
                view.addOnAttachStateChangeListener(s);
            } else if (view.getBackground() == s.applied) {
                if (view.getBackgroundTintList() != null) {
                    s.nativeTint = view.getBackgroundTintList();
                    view.setBackgroundTintList(null);
                }
                return;
            }
            s.nativeValue = view.getBackground();
            s.nativeTint = view.getBackgroundTintList();
            Drawable fill;
            if (type == CLEAR) {
                fill = new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT);
            } else if (type == 3) {
                fill = new ActionShade(view);
            } else if (type == 2) {
                fill = new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{0x00000000, 0x85000000, 0xBB000000});
            } else if (type == 1) {
                fill = new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{0x99000000, 0xb8000000, 0xb3000000, 0x53000000});
            } else {
                GradientDrawable label = new GradientDrawable();
                label.setColor(0xa6000000);
                label.setCornerRadius(4 * view.getResources().getDisplayMetrics().density);
                fill = label;
            }
            int l = view.getPaddingLeft(), t = view.getPaddingTop(), r = view.getPaddingRight(), b = view.getPaddingBottom();
            view.setBackground(s.applied = fill);
            if (s.nativeTint != null) view.setBackgroundTintList(null);
            if (l != view.getPaddingLeft() || t != view.getPaddingTop() || r != view.getPaddingRight()
                    || b != view.getPaddingBottom()) view.setPadding(l, t, r, b);
        }

        void restore(View view) {
            view.removeOnAttachStateChangeListener(this);
            if (icon && android.os.Build.VERSION.SDK_INT >= 31) {
                view.setRenderEffect(null);
                return;
            }
            if (view.getBackground() == applied) {
                view.setBackground(nativeValue);
                if (nativeTint != null && view.getBackgroundTintList() == null) view.setBackgroundTintList(nativeTint);
            }
        }

        @Override public void onViewAttachedToWindow(View view) { }
        @Override public void onViewDetachedFromWindow(View view) {
            SHADES.remove(view);
            restore(view);
        }
    }

    // 48.4.2 draws the actual caption with X.08dT.onDraw -> LL:Layout.draw.
    // Keep TikTok's line breaks, text offsets and hit testing intact.
    private static final class LayoutStyle implements View.OnAttachStateChangeListener {
        private static Field layoutField;
        private static boolean unavailable;
        private final TextPaint original = new TextPaint();
        private final ContrastSpan span = new ContrastSpan();
        private WeakReference<Layout> active;
        private boolean inlineInk;

        static void apply(View view) {
            if (unavailable) return;
            Layout layout;
            try {
                if (layoutField == null) {
                    Field field = view.getClass().getDeclaredField("LL");
                    if (field.getType() != Layout.class) {
                        unavailable = true;
                        return;
                    }
                    field.setAccessible(true);
                    layoutField = field;
                }
                layout = (Layout) layoutField.get(view);
            } catch (ReflectiveOperationException | SecurityException ignored) {
                unavailable = true;
                return;
            }
            TextPaint paint = layout == null ? null : layout.getPaint();
            LayoutStyle style = LAYOUTS.get(view);
            if (style != null && style.active != null && style.active.get() != layout) {
                style.release();
            }
            if (paint == null) return;
            if (style == null) {
                style = new LayoutStyle();
                LAYOUTS.put(view, style);
                view.addOnAttachStateChangeListener(style);
                // A custom translation span can paint its own dark glyphs after
                // updateDrawState. Restrict the fallback to this transparent text
                // layer. Never filter the backing, thumbnails or the video.
                if (android.os.Build.VERSION.SDK_INT >= 33 && view.getId() == 0x7f0a1fcf
                        && view.getBackground() == null && view.isHardwareAccelerated()) {
                    try {
                        InlineInk.apply(view);
                        style.inlineInk = true;
                    } catch (RuntimeException | LinkageError ignored) { }
                }
            }
            if (style.active != null && paint.getColor() == Color.WHITE) return;
            style.update(layout, view.getResources().getDisplayMetrics().density);
            view.invalidate();
        }

        private void update(Layout layout, float density) {
            TextPaint paint = layout.getPaint();
            if (active == null) {
                original.set(paint);
                active = new WeakReference<>(layout);
            }
            paint.setColor(Color.WHITE);
            paint.linkColor = Color.WHITE;
            paint.setShadowLayer(Math.max(1f, 2f * density), 0f, Math.max(1f, density), SHADOW);
            CharSequence caption = layout.getText();
            if (caption instanceof Spannable && caption.length() > 0) {
                ((Spannable) caption).setSpan(span, 0, caption.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }

        private void release() {
            Layout layout = active == null ? null : active.get();
            if (layout != null) {
                TextPaint paint = layout.getPaint();
                if (paint.getColor() == Color.WHITE) paint.set(original);
                CharSequence caption = layout.getText();
                if (caption instanceof Spannable) ((Spannable) caption).removeSpan(span);
            }
            active = null;
        }

        void restore(View view) {
            view.removeOnAttachStateChangeListener(this);
            if (inlineInk && android.os.Build.VERSION.SDK_INT >= 33) InlineInk.clear(view);
            release();
            view.invalidate();
        }

        @Override public void onViewAttachedToWindow(View view) { }
        @Override public void onViewDetachedFromWindow(View view) {
            LAYOUTS.remove(view);
            restore(view);
        }
    }

    // Keep colored emoji, translucent shadows and the original antialiasing.
    private static final class InlineInk {
        static void apply(View view) {
            android.graphics.RuntimeShader shader = new android.graphics.RuntimeShader(
                    "uniform shader src; half4 main(float2 p) { half4 c = src.eval(p);" +
                    "if (c.a < 0.72) return c; float3 rgb = c.rgb / c.a;" +
                    "float hi = max(max(rgb.r,rgb.g),rgb.b); float lo = min(min(rgb.r,rgb.g),rgb.b);" +
                    "float mask = smoothstep(0.72,0.93,c.a)*(1.0-smoothstep(0.20,0.45,hi))" +
                    "*(1.0-smoothstep(0.09,0.18,hi-lo));" +
                    "return half4(mix(rgb,float3(1.0),mask)*c.a,c.a); }");
            view.setRenderEffect(android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "src"));
        }
        static void clear(View view) { view.setRenderEffect(null); }
    }

    // TikTok captions may have clickable ranges and foreground spans whose draw state
    // overrides TextView.setTextColor(). Add only a paint override, after the native spans.
    private static final class ContrastSpan extends CharacterStyle {
        @Override public void updateDrawState(TextPaint paint) {
            paint.setColor(Color.WHITE);
        }
    }

    private static final class Style implements View.OnAttachStateChangeListener {
        final ContrastSpan span = new ContrastSpan();
        ColorStateList text, links;
        int shadow;
        float radius, dx, dy;
        WeakReference<CharSequence> lastCaption;

        Style(TextView view) {
            text = view.getTextColors();
            links = view.getLinkTextColors();
            saveShadow(view);
            view.addOnAttachStateChangeListener(this);
        }

        @Override public void onViewAttachedToWindow(View view) { }

        @Override public void onViewDetachedFromWindow(View view) {
            STYLES.remove(view);
            restore((TextView) view);
        }

        private void saveShadow(TextView view) {
            shadow = view.getShadowColor();
            radius = view.getShadowRadius();
            dx = view.getShadowDx();
            dy = view.getShadowDy();
        }

        void apply(TextView view) {
            if (view.getCurrentTextColor() != Color.WHITE) {
                text = view.getTextColors();
                view.setTextColor(Color.WHITE);
            }
            ColorStateList linkColors = view.getLinkTextColors();
            if (linkColors != null && linkColors.getColorForState(view.getDrawableState(),
                    linkColors.getDefaultColor()) != Color.WHITE) {
                links = linkColors;
                view.setLinkTextColor(Color.WHITE);
            }
            float density = view.getResources().getDisplayMetrics().density;
            float blur = Math.max(1f, 2f * density);
            float offset = Math.max(1f, density);
            if (view.getShadowColor() != SHADOW || view.getShadowRadius() != blur ||
                    view.getShadowDx() != 0f || view.getShadowDy() != offset) {
                saveShadow(view);
                view.setShadowLayer(blur, 0f, offset, SHADOW);
            }

            CharSequence caption = view.getText();
            if (!(caption instanceof Spanned) || caption.length() == 0) return;
            Spanned rich = (Spanned) caption;
            if (rich.getSpanStart(span) == 0 && rich.getSpanEnd(span) == rich.length()) return;
            if (lastCaption != null && lastCaption.get() == caption) return;
            if (rich.getSpans(0, rich.length(), CharacterStyle.class).length == 0) {
                lastCaption = new WeakReference<>(caption);
                return;
            }
            // Preserve links and the model's text without copying NoCopySpan watchers.
            SpannableStringBuilder copy = new SpannableStringBuilder(caption);
            copy.setSpan(span, 0, copy.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            view.setText(copy, TextView.BufferType.SPANNABLE);
            lastCaption = new WeakReference<>(view.getText());
        }

        void restore(TextView view) {
            view.removeOnAttachStateChangeListener(this);
            if (view.getCurrentTextColor() == Color.WHITE) view.setTextColor(text);
            if (links != null && view.getLinkTextColors() != null &&
                    view.getLinkTextColors().getDefaultColor() == Color.WHITE) {
                view.setLinkTextColor(links);
            }
            if (view.getShadowColor() == SHADOW) view.setShadowLayer(radius, dx, dy, shadow);
            CharSequence value = view.getText();
            if (value instanceof Spannable) ((Spannable) value).removeSpan(span);
        }
    }
}
