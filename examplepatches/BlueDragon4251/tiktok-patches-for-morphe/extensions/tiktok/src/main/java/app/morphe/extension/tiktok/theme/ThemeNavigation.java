package app.morphe.extension.tiktok.theme;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.BitmapDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.tiktok.plus.editor.EditorSurface;

/** UI-thread state for a single native bar. Only the verified 48.4.2 slots get foreground overrides. */
final class ThemeNavigation {
    static final int PROFILE_HEADER = 0x7f0a5249; // rs0
    private static final int TITLE_BAR = 0x7f0a861f;
    static final int CONTENT = 0x7f0a5268; // rsu
    static final int BOTTOM = 0x7f0a4c3e; // qn7
    private static final int TITLE = 0x7f0a5257, SUBTITLE = 0x7f0a5270;

    static boolean isHeader(View view) {
        if (!(view instanceof ViewGroup)) return false;
        int id = view.getId();
        return (id == PROFILE_HEADER || id == TITLE_BAR || id == 0x7f0a865c
                || (id == 0x7f0a524a && view.getParent() instanceof View
                && ((View) view.getParent()).findViewById(0x7f0a8005) != null)
                || (id == 0x7f0a5242 && view.getParent() instanceof View
                && ((View) view.getParent()).findViewById(0x7f0a4b46) != null))
                && "TuxNavBar".equals(view.getClass().getSimpleName())
                && view.findViewById(CONTENT) instanceof ViewGroup;
    }

    private static boolean tab(int id) {
        // qmz, qmy, qn0 and qn1. Leave the create button (qmv) and badges alone.
        return id == 0x7f0a4c36 || id == 0x7f0a4c35 || id == 0x7f0a4c37 || id == 0x7f0a4c38;
    }

    private String preset;
    private int configuration, options;
    int background, surface, divider;
    private ColorStateList primary, secondary;
    private ColorFilter primaryIcon, secondaryIcon;
    private Paint primaryLayer, secondaryLayer;
    private final Map<View, Ink> overrides = new WeakHashMap<>();
    private final Map<ImageView, Boolean> glyphs = new WeakHashMap<>();
    private final Map<TextView, Boolean> titles = new WeakHashMap<>();

    // Resolving a palette and creating filters for every child on every draw would be expensive.
    void refresh(Context context, String current) {
        int mode = context.getResources().getConfiguration().uiMode;
        int key = 0;
        if ("custom".equals(current)) {
            key = ThemeSettings.CUSTOM_BACKGROUND.get().hashCode();
            key = key * 31 + ThemeSettings.CUSTOM_SURFACE.get().hashCode();
            key = key * 31 + ThemeSettings.CUSTOM_TEXT.get().hashCode();
        } else if ("liquid_glass".equals(current)) {
            key = 31 * ThemeSettings.GLASS_TINT.get().hashCode() + ThemeSettings.GLASS_OPACITY_PERCENT.get();
        }
        if (current.equals(preset) && mode == configuration && key == options) return;
        background = ThemeEngine.backgroundColor(context);
        surface = ThemeEngine.surfaceColor(context);
        divider = ThemeEngine.dividerColor(context);
        int text = ThemeEngine.textColor(context);
        int muted = ThemeEngine.secondaryTextColor(context);
        primary = ColorStateList.valueOf(text);
        secondary = ColorStateList.valueOf(muted);
        primaryIcon = new PorterDuffColorFilter(text, PorterDuff.Mode.SRC_IN);
        secondaryIcon = new PorterDuffColorFilter(muted, PorterDuff.Mode.SRC_IN);
        primaryLayer = null;
        secondaryLayer = null;
        configuration = mode;
        options = key;
        preset = current;
    }

    void tabs(View root) {
        if (root.getId() != BOTTOM || !(root instanceof ViewGroup)) return;
        ViewGroup bar = (ViewGroup) root;
        for (int i = 0; i < bar.getChildCount(); i++) {
            View item = bar.getChildAt(i);
            if (tab(item.getId())) visit(item, item, false, 0);
        }
    }

    // X.06Mo has both getTabTitleView and getCountDotView. Only the former is a navigation label.
    private boolean isTitle(View item, TextView label) {
        Boolean known = titles.get(label);
        if (known != null) return known;
        boolean title;
        try {
            Method getter = item.getClass().getMethod("getTabTitleView");
            getter.setAccessible(true);
            title = getter.invoke(item) == label;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            title = false;
        }
        titles.put(label, title);
        return title;
    }

    private boolean tabGlyph(View item, ImageView image) {
        Boolean known = glyphs.get(image);
        if (known != null) return known;
        boolean icon = false;
        try {
            Method getter = item.getClass().getMethod("getTabIcon");
            getter.setAccessible(true);
            icon = getter.invoke(item) == image;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        glyphs.put(image, icon);
        return icon;
    }

    void header(View content) {
        visit(content, null, true, 0);
    }

    private static boolean profileTitle(TextView title) {
        android.view.ViewParent slot = title.getParent();
        if (!(slot instanceof View) || ((View) slot).getId() != 0x7f0a5259) return false;
        android.view.ViewParent bar = slot.getParent();
        return bar instanceof View && ((View) bar).getId() == CONTENT
                && bar.getParent() instanceof View && ((View) bar.getParent()).getId() == PROFILE_HEADER;
    }

    private void visit(View view, View tab, boolean selected, int depth) {
        if (depth > 8) return;
        selected |= view.isSelected() || view.isActivated();
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            if ("AvatarComponentView".equals(group.getClass().getSimpleName())) return;
            for (int i = 0; i < group.getChildCount(); i++) {
                visit(group.getChildAt(i), tab, selected, depth + 1);
            }
        } else if (view instanceof TextView) {
            int id = view.getId();
            TextView label = (TextView) view;
            if (tab != null) {
                if (!isTitle(tab, label)) return;
            } else if (id != TITLE && id != SUBTITLE
                    && (id != View.NO_ID || EditorSurface.presetBackground(label) != null)) {
                return;
            }
            ColorStateList desired = selected && id != SUBTITLE ? primary : secondary;
            // The profile dropdown is part of the title, not a separate image.
            if (id == TITLE && tab == null && android.os.Build.VERSION.SDK_INT >= 24
                    && profileTitle(label)
                    && label.getCompoundDrawableTintList() != desired) {
                android.graphics.drawable.Drawable end = label.getCompoundDrawablesRelative()[2];
                if (end != null && !(end instanceof BitmapDrawable) && !(end instanceof Animatable)) {
                    Ink saved = state(label);
                    if (label.getCompoundDrawableTintList() != saved.appliedEnd)
                        saved.end = label.getCompoundDrawableTintList();
                    label.setCompoundDrawableTintList(desired);
                    saved.appliedEnd = label.getCompoundDrawableTintList();
                }
            }
            ColorStateList current = EditorSurface.presetText(label);
            if (current == desired) return;
            Ink ink = state(view);
            if (current != ink.appliedText) ink.text = current;
            ink.appliedText = EditorSurface.setPresetText(label, desired);
        } else if (view instanceof ImageView) {
            ImageView image = (ImageView) view;
            String type = image.getClass().getSimpleName();
            if ("SmartImageView".equals(type)) return;
            // The profile title slot holds a collapsing avatar. Its placeholder isn't a
            // BitmapDrawable yet, and tinting it would also flatten the photo loaded later.
            if (tab == null && image.getParent() instanceof View
                    && ((View) image.getParent()).getId() == 0x7f0a5259
                    && !"TuxIconView".equals(type)) return;
            // Only 48.4.2's four native tabs may use raster or animated glyphs. Never tint
            // an avatar, the create button, a status badge or a bitmap in a header.
            boolean exact = tab != null && tabGlyph(tab, image);
            boolean nativeIcon = exact || tab != null && "X.06Mo".equals(tab.getClass().getName())
                    && (image.getClass() == ImageView.class || "AppCompatImageView".equals(type)
                    || "TuxIconView".equals(type));
            if (image.getDrawable() == null) return;
            if (!nativeIcon && (image.getDrawable() instanceof BitmapDrawable
                    || image.getDrawable() instanceof Animatable)) return;
            // Generated view IDs use only the low 24 bits. Resource-backed badges stay native.
            if (!exact && image.getId() != View.NO_ID && !"TuxIconView".equals(type)
                    && !(nativeIcon && (image.getId() >>> 24) == 0)) return;
            ColorFilter desired = selected ? primaryIcon : secondaryIcon;
            ColorFilter current = image.getColorFilter();
            Ink ink = state(view);
            if (nativeIcon && image.isHardwareAccelerated() && image.getBackground() == null) {
                // TikTok can repaint the drawable after assigning a filter. Tint only the
                // glyph's alpha mask at composition time, preserving any pre-existing layer.
                int layer = image.getLayerType();
                if (layer == View.LAYER_TYPE_NONE || (layer == View.LAYER_TYPE_HARDWARE && ink.layer != null)) {
                    Paint paint = layerPaint(selected);
                    if (layer == View.LAYER_TYPE_NONE) image.setLayerType(View.LAYER_TYPE_HARDWARE, paint);
                    else if (ink.layer != paint) image.setLayerPaint(paint);
                    ink.layer = paint;
                }
            }
            if (current == desired) return;
            if (current != ink.appliedIcon) ink.icon = current;
            image.setColorFilter(desired);
            ink.appliedIcon = image.getColorFilter();
        }
    }

    private Paint layerPaint(boolean selected) {
        Paint paint = selected ? primaryLayer : secondaryLayer;
        if (paint == null) {
            paint = new Paint();
            paint.setColorFilter(selected ? primaryIcon : secondaryIcon);
            if (selected) primaryLayer = paint;
            else secondaryLayer = paint;
        }
        return paint;
    }

    private Ink state(View view) {
        Ink ink = overrides.get(view);
        if (ink == null) {
            ink = new Ink();
            overrides.put(view, ink);
        }
        return ink;
    }

    void restore() {
        if (overrides.isEmpty()) return;
        for (Map.Entry<View, Ink> entry : overrides.entrySet()) {
            View view = entry.getKey();
            Ink ink = entry.getValue();
            if (view instanceof TextView) {
                TextView label = (TextView) view;
                if (EditorSurface.presetText(label) == ink.appliedText)
                    EditorSurface.setPresetText(label, ink.text);
                if (ink.appliedEnd != null && android.os.Build.VERSION.SDK_INT >= 24
                        && label.getCompoundDrawableTintList() == ink.appliedEnd)
                    label.setCompoundDrawableTintList(ink.end);
            } else if (view instanceof ImageView) {
                if (ink.layer != null && view.getLayerType() == View.LAYER_TYPE_HARDWARE) {
                    view.setLayerType(View.LAYER_TYPE_NONE, null);
                }
                if (((ImageView) view).getColorFilter() == ink.appliedIcon) {
                    ((ImageView) view).setColorFilter(ink.icon);
                }
            }
        }
        overrides.clear();
    }

    private static final class Ink {
        ColorStateList text, appliedText, end, appliedEnd;
        ColorFilter icon, appliedIcon;
        Paint layer;
    }
}
