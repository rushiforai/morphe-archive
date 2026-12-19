package app.template.extension.zalo.modernui;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.lang.reflect.Field;

import app.template.extension.zalo.navigation.LiquidGlassNav;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Restyles the Settings search box (SearchSettingView) to look like Zalo's own global search bar
 * (layout_global_search_actionbar): Zalo builds this one in code for a blue header, with white text,
 * cursor, clear icon and a white-outline background, none of which suit the white header.
 */
final class SearchBoxStyle {
    private SearchBoxStyle() { }

    private static final int ZDS_BLUE_BACKGROUND = 0;
    private static final int BOX_HEIGHT_DP = 32;
    private static final int BOX_SIDE_DP = 8;
    private static final int BOX_VERTICAL_DP = 4;
    private static final int ICON_DP = 16;
    private static final int TEXT_START_DP = 24;
    /** Room at the field's end for the clear button (its touch area; the icon sits inside it). */
    private static final int CLEAR_AREA_DP = 40;
    private static final String SEARCH_ICON_TAG = "nezumi-search-box-icon";

    // ==================== pure logic ====================

    /** Only a header that is no longer the blue one (restyled white) and has Modern UI's header on gets the box restyled. */
    static boolean shouldRestyle(boolean headerEnabled, int backgroundType) {
        return headerEnabled && backgroundType != ZDS_BLUE_BACKGROUND;
    }

    /** Fallback box fill (layer_background). */
    static int boxFallback(boolean dark) {
        return dark ? 0xFF2A2A2C : 0xFFF1F3F5;
    }

    /** Typed text color fallback (text_primary). */
    static int textFallback(boolean dark) {
        return dark ? 0xFFFFFFFF : 0xFF141415;
    }

    /** Hint color fallback (text_disabled). */
    static int hintFallback(boolean dark) {
        return dark ? 0x99FFFFFF : 0xFF8E9399;
    }

    /** Search icon fallback (icon_primary). */
    static int iconFallback(boolean dark) {
        return dark ? 0xFFFFFFFF : 0xFF141415;
    }

    /** Clear icon fallback (icon_tertiary). */
    static int clearFallback(boolean dark) {
        return dark ? 0x99FFFFFF : 0xFF8E9399;
    }

    /** Cursor fallback (input_field_caret). */
    static int caretFallback(boolean dark) {
        return dark ? 0xFF3D8BFF : 0xFF0068FF;
    }

    // ==================== Settings search box ====================

    /**
     * SearchSettingView.f6 after Zalo styled the box, to the global search bar's look. {@code view} is the
     * SearchSettingView: its ZdsActionBar (found by type, whatever the field is called) holds the search
     * layout as its custom middle item, which is where the EditText and the clear button are.
     */
    static void restyle(Object view) throws ReflectiveOperationException {
        View bar = findBar(view);
        if (bar == null) return;
        Context context = bar.getContext();
        boolean enabled = NezumiPrefs.modernUi(context);
        int backgroundType = (Integer) bar.getClass().getMethod("getBackgroundType").invoke(bar);
        if (!shouldRestyle(enabled, backgroundType)) return;
        EditText field = findEditText(bar);
        if (field == null || !(field.getParent() instanceof ViewGroup)) return;
        ViewGroup box = (ViewGroup) field.getParent();
        boolean dark = ZaloUi.isDarkMode(context);

        field.setTextColor(ZaloUi.attrColor(context, "text_primary", textFallback(dark)));
        field.setHintTextColor(ZaloUi.attrColor(context, "text_disabled", hintFallback(dark)));
        tintCursor(field, ZaloUi.attrColor(context, "input_field_caret", caretFallback(dark)));

        box.setBackground(boxBackground(box, context, dark));
        ViewGroup.LayoutParams boxParams = box.getLayoutParams();
        if (boxParams != null) {
            boxParams.height = LiquidGlassNav.dp(box, BOX_HEIGHT_DP);
            // Zalo's 6dp start margin leaves a wider gap after the back button than the global search bar.
            if (boxParams instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) boxParams;
                // Setting a relative margin makes the end one relative too; keep Zalo's 8dp end margin.
                int end = margins.getMarginEnd();
                margins.setMarginStart(0);
                margins.setMarginEnd(end);
            }
            box.setLayoutParams(boxParams);
        }
        box.setPaddingRelative(LiquidGlassNav.dp(box, BOX_SIDE_DP), LiquidGlassNav.dp(box, BOX_VERTICAL_DP),
                LiquidGlassNav.dp(box, BOX_SIDE_DP), LiquidGlassNav.dp(box, BOX_VERTICAL_DP));

        // Zalo's field is 30dp high with a 48dp end margin for its clear button.
        ViewGroup.LayoutParams fieldParams = field.getLayoutParams();
        if (fieldParams instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) fieldParams;
            params.height = ViewGroup.LayoutParams.MATCH_PARENT;
            params.setMarginStart(LiquidGlassNav.dp(box, TEXT_START_DP));
            params.setMarginEnd(LiquidGlassNav.dp(box, CLEAR_AREA_DP));
            field.setLayoutParams(params);
        }

        addSearchIcon(box, context, ZaloUi.attrColor(context, "icon_primary", iconFallback(dark)));
        styleClearButton(box, context, ZaloUi.attrColor(context, "icon_tertiary", clearFallback(dark)));
    }

    /** Zalo's global search bar background (layer_background fill, 8dp corners), or the same by hand. */
    private static Drawable boxBackground(View box, Context context, boolean dark) {
        int id = context.getResources().getIdentifier("global_search_searchbar_background", "drawable", context.getPackageName());
        if (id != 0) {
            try {
                Drawable drawable = context.getDrawable(id);
                if (drawable != null) return drawable;
            } catch (RuntimeException ignored) {
                // fall through to the hand-built shape
            }
        }
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(ZaloUi.attrColor(context, "layer_background", boxFallback(dark)));
        shape.setCornerRadius(LiquidGlassNav.dp(box, 8));
        return shape;
    }

    private static Drawable drawable(Context context, String name) {
        int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
        if (id == 0) return null;
        try {
            Drawable drawable = context.getDrawable(id);
            return drawable == null ? null : drawable.mutate();
        } catch (RuntimeException failure) {
            return null;
        }
    }

    private static void addSearchIcon(ViewGroup box, Context context, int color) {
        for (int i = 0; i < box.getChildCount(); i++) {
            if (SEARCH_ICON_TAG.equals(box.getChildAt(i).getTag())) return;
        }
        Drawable icon = drawable(context, "zds_ic_search_line_16");
        if (icon == null) return;
        ImageView image = new ImageView(context);
        image.setTag(SEARCH_ICON_TAG);
        image.setImageDrawable(icon);
        image.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        int size = LiquidGlassNav.dp(box, ICON_DP);
        box.addView(image, 0, new FrameLayout.LayoutParams(size, size, Gravity.START | Gravity.CENTER_VERTICAL));
    }

    /**
     * Zalo's clear ImageView (the only ImageView besides ours): the circle-close icon in icon_tertiary, its
     * visibility left to Zalo. Its 48dp touch area is narrowed to 40dp with the 16dp icon centered, which
     * puts the icon about 12dp from the box's end; the box's 8dp padding is offset to land on the
     * reference's 8dp.
     */
    private static void styleClearButton(ViewGroup box, Context context, int color) {
        ImageView clear = findClear(box);
        if (clear == null) return;
        Drawable icon = drawable(context, "zds_ic_close_circle_solid_16");
        if (icon != null) clear.setImageDrawable(icon);
        clear.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        clear.setScaleType(ImageView.ScaleType.CENTER);
        ViewGroup.LayoutParams params = clear.getLayoutParams();
        if (params != null) {
            params.width = LiquidGlassNav.dp(box, CLEAR_AREA_DP);
            clear.setLayoutParams(params);
        }
        // The reference's icon is 24dp with 4dp padding, 8dp from the end: a 16dp icon centered in
        // 40dp is 12dp in, so pull the touch area 4dp outward.
        clear.setTranslationX(LiquidGlassNav.dp(box, 4) * (box.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? -1 : 1));
    }

    private static ImageView findClear(View view) {
        if (view instanceof ImageView && !SEARCH_ICON_TAG.equals(view.getTag())) return (ImageView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ImageView found = findClear(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * Cursor in input_field_caret (the global search bar's); the stock white one is invisible on white. API
     * 29+ only. The stock drawable is tinted in place rather than replaced: Editor caches the drawable it loaded
     * when Zalo set the white cursor, and setTextCursorDrawable does not reload a cached one.
     */
    private static void tintCursor(EditText field, int color) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;
        Drawable cursor = field.getTextCursorDrawable();
        if (cursor == null) return;
        cursor.mutate().setTint(color);
        field.invalidate();
    }

    private static EditText findEditText(View view) {
        if (view instanceof EditText) return (EditText) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                EditText found = findEditText(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static View findBar(Object view) throws IllegalAccessException {
        for (Class<?> type = view.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getType().getName().endsWith(".ZdsActionBar")) continue;
                field.setAccessible(true);
                Object value = field.get(view);
                if (value instanceof View) return (View) value;
            }
        }
        return null;
    }
}
