package dev.jason.gboardpatches.extension.toolbarroundchips;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Runtime for Toolbar Round Chips patch (GboardSamsung v4.24.0 DELTA).
 * Adds Second Toolbar Row Round Chips + Live Color Sampling:
 * - createSecondToolbarChipDrawable hook
 * - 1x1 sampleRenderedColor for live color sampling
 * - 41dp menu grid diameter
 */
public final class GboardToolbarRoundChipsRuntime {
    private static final String TAG = "GboardToolbarRoundChipsRuntime";

    // GboardSamsung v4.24.0 constants
    private static final int MENU_GRID_DIAMETER_DP = 41;
    private static final int SAMPLE_RENDERED_COLOR_SIZE = 1;

    // Cached references
    private static volatile View secondToolbarView = null;
    private static volatile ImageView menuGridButton = null;

    // Paint for rendering
    private static Paint chipPaint = null;
    private static int sampledColor = Color.TRANSPARENT;

    private GboardToolbarRoundChipsRuntime() {
    }

    /**
     * Hook: Called after SoftKey bind for toolbar round chips.
     * This is the existing hook from the soft key family composer.
     */
    public static void afterSoftKeyBind(View softKeyView) {
        if (softKeyView == null) return;

        // Check if this is a toolbar/menu grid button
        if (isMenuGridButton(softKeyView)) {
            menuGridButton = (ImageView) softKeyView;
            applyMenuGridChipDrawable(softKeyView);
        }

        // Check if this is a second toolbar chip
        if (isSecondToolbarChip(softKeyView)) {
            applySecondToolbarChipDrawable(softKeyView);
        }
    }

    /**
     * Creates the Second Toolbar Chip Drawable (GboardSamsung v4.24.0 hook).
     * This creates adaptive circular backgrounds for second toolbar icons.
     */
    public static Drawable createSecondToolbarChipDrawable(Context context, int iconResId, boolean isActive) {
        if (context == null) return null;

        Resources res = context.getResources();
        int diameterPx = dpToPx(context, MENU_GRID_DIAMETER_DP);
        int radius = diameterPx / 2;

        // Create bitmap for the chip
        Bitmap bitmap = Bitmap.createBitmap(diameterPx, diameterPx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        if (chipPaint == null) {
            chipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            chipPaint.setStyle(Paint.Style.FILL);
        }

        // Use sampled color for live color sampling if available
        int chipColor = sampledColor != Color.TRANSPARENT ? sampledColor :
            (isActive ? 0xFF6200EE : 0xFF3700B3); // M3 Expressive purple palette

        chipPaint.setColor(chipColor);
        canvas.drawCircle(radius, radius, radius, chipPaint);

        // Draw icon in center if provided
        if (iconResId != 0) {
            try {
                Drawable icon = res.getDrawable(iconResId, context.getTheme());
                if (icon != null) {
                    int iconSize = diameterPx / 2;
                    int iconLeft = (diameterPx - iconSize) / 2;
                    int iconTop = (diameterPx - iconSize) / 2;
                    icon.setBounds(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize);
                    icon.draw(canvas);
                }
            } catch (Throwable ignored) {
            }
        }

        return new BitmapDrawable(res, bitmap);
    }

    /**
     * Samples a 1x1 pixel color from the rendered toolbar for live color sampling.
     * This enables the chip to adapt to the current theme/background.
     */
    public static int sampleRenderedColor(View toolbarView) {
        if (toolbarView == null) return Color.TRANSPARENT;

        try {
            // Create 1x1 bitmap to sample color
            Bitmap bitmap = Bitmap.createBitmap(SAMPLE_RENDERED_COLOR_SIZE, SAMPLE_RENDERED_COLOR_SIZE, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);

            // Draw the toolbar region onto the 1x1 bitmap
            toolbarView.draw(canvas);

            // Get the sampled color
            int color = bitmap.getPixel(0, 0);
            sampledColor = color;

            return color;
        } catch (Throwable t) {
            return Color.TRANSPARENT;
        }
    }

    /**
     * Applies the menu grid chip drawable with 41dp diameter.
     */
    private static void applyMenuGridChipDrawable(View buttonView) {
        if (buttonView == null) return;

        Context context = buttonView.getContext();
        Drawable chipDrawable = createSecondToolbarChipDrawable(context, 0, false);

        if (chipDrawable != null) {
            // Set as background for the menu grid button
            buttonView.setBackground(chipDrawable);

            // Force 41dp diameter
            int diameterPx = dpToPx(context, MENU_GRID_DIAMETER_DP);
            ViewGroup.LayoutParams params = buttonView.getLayoutParams();
            if (params != null) {
                params.width = diameterPx;
                params.height = diameterPx;
                buttonView.setLayoutParams(params);
            }
        }
    }

    /**
     * Applies the second toolbar chip drawable for regular toolbar icons.
     */
    private static void applySecondToolbarChipDrawable(View chipView) {
        if (chipView == null) return;

        Context context = chipView.getContext();
        // Get icon resource if available
        int iconResId = getIconResourceId(chipView);
        Drawable chipDrawable = createSecondToolbarChipDrawable(context, iconResId, true);

        if (chipDrawable != null) {
            chipView.setBackground(chipDrawable);
        }
    }

    /**
     * Checks if a view is the menu grid button (typically has grid-like icon).
     */
    private static boolean isMenuGridButton(View view) {
        if (view == null) return false;

        try {
            // Check via reflection for menu grid identification
            Class<?> clazz = view.getClass();
            Method getIconMethod = clazz.getMethod("getDrawable");
            if (getIconMethod != null) {
                Drawable drawable = (Drawable) getIconMethod.invoke(view);
                if (drawable != null) {
                    // Menu grid typically has a grid-like icon
                    String className = drawable.getClass().getSimpleName().toLowerCase();
                    return className.contains("grid") || className.contains("menu");
                }
            }
        } catch (Throwable ignored) {
        }

        // Fallback: check content description or class name
        String className = view.getClass().getSimpleName().toLowerCase();
        return className.contains("menu") && className.contains("grid");
    }

    /**
     * Checks if a view is a second toolbar chip.
     */
    private static boolean isSecondToolbarChip(View view) {
        if (view == null) return false;

        // Check if this is in the second toolbar row
        ViewParent parent = view.getParent();
        while (parent != null) {
            String parentClass = parent.getClass().getSimpleName().toLowerCase();
            if (parentClass.contains("second") && parentClass.contains("toolbar")) {
                return true;
            }
            if (parentClass.contains("toolbar") && parentClass.contains("row")) {
                // Check if it's the second row
                return isSecondToolbarRow(parent);
            }
            parent = parent.getParent();
        }

        return false;
    }

    /**
     * Checks if a toolbar parent is the second row.
     */
    private static boolean isSecondToolbarRow(ViewParent parent) {
        // This would need more sophisticated detection
        // For now, return false to avoid false positives
        return false;
    }

    /**
     * Gets the icon resource ID from a view via reflection.
     */
    private static int getIconResourceId(View view) {
        try {
            Class<?> clazz = view.getClass();
            Field iconResField = clazz.getDeclaredField("mIconResId");
            iconResField.setAccessible(true);
            return iconResField.getInt(view);
        } catch (Throwable ignored) {
        }
        return 0;
    }

    /**
     * Converts dp to pixels.
     */
    private static int dpToPx(Context context, int dp) {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, metrics);
    }

    /**
     * Cleans up static references (call on keyboard destruction).
     */
    public static void cleanup() {
        secondToolbarView = null;
        menuGridButton = null;
        sampledColor = Color.TRANSPARENT;
    }
}