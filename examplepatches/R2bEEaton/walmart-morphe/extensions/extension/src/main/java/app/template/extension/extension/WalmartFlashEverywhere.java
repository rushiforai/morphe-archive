package app.template.extension.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

public class WalmartFlashEverywhere {
    private static final String TAG = "WalmartFlashEverywhere";
    public static final String FLASH_BTN_TAG = "walmart_flash_everywhere_btn";
    public static final String CONTAINER_TAG = "walmart_aisle_flash_container";

    /** Tile tag: the item id the row was last bound to (for the countdown ticker). */
    private static final int TAG_KEY_ITEM_ID = 0x7e000011;
    /** Tile tag: original width of Walmart's aisle pin, which we shrink to nothing. */
    private static final int TAG_KEY_PIN_WIDTH = 0x7e000012;

    /**
     * Replaces Walmart's "📍 Aisle AC1" link with a row of
     * [📍 AC1 | 4] shelf tag · FLASH · FIND. The original link button stays inside the row
     * (zero size) so tapping the shelf tag still runs Walmart's own "show on map" click.
     */
    public static void onBindAisle(View tileView, Object itemObj) {
        try {
            if (!(tileView instanceof ViewGroup)) return;
            final ViewGroup vg = (ViewGroup) tileView;
            final Context context = vg.getContext();

            final View aisleView = findAisleView(vg);
            LinearLayout row = ourRow(aisleView);
            if (aisleView == null || aisleView.getVisibility() != View.VISIBLE) {
                if (row != null) row.setVisibility(View.GONE);
                restorePin(vg);
                return;
            }
            if (row == null) {
                row = wrapInRow(aisleView, context);
                if (row == null) return;
            }
            row.setVisibility(View.VISIBLE);
            hidePin(vg);

            final String itemId = extractItemId(itemObj);
            vg.setTag(TAG_KEY_ITEM_ID, itemId);

            // 1. Shelf tag
            LinearLayout tag = (LinearLayout) row.findViewWithTag(ListRowStyle.SHELF_TAG_TAG);
            if (tag == null) {
                tag = ListRowStyle.buildShelfTag(context);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ListRowStyle.chipHeight(context));
                row.addView(tag, lp);
            }
            String[] loc = itemLocation(itemObj);
            if (loc == null) loc = parseAisleText(aisleView);
            ListRowStyle.bindShelfTag(tag, loc[0], loc[1]);
            tag.setOnClickListener(v -> {
                try {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    aisleView.performClick();
                } catch (Throwable t) {
                    Log.e(TAG, "Shelf tag click failed", t);
                }
            });

            // 2. FLASH
            TextView flash = (TextView) row.findViewWithTag(FLASH_BTN_TAG);
            if (flash == null) {
                flash = ListRowStyle.buildChip(context, "FLASH", ListRowStyle.FLASH_BG, ListRowStyle.FLASH_FG,
                        new RadarBeaconDrawable(ListRowStyle.FLASH_FG, context), FLASH_BTN_TAG);
                row.addView(flash, chipLp(context));
            }
            boolean canFlash = itemId != null && !itemId.isEmpty() && !hasNativeFlashButton(vg);
            flash.setVisibility(canFlash ? View.VISIBLE : View.GONE);
            final TextView flashChip = flash;
            flash.setOnClickListener(v -> {
                try {
                    if (WalmartRouteMyList.flashSecondsLeft(itemId) > 0) return;
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    WalmartRouteMyList.flashShelfTagDirectly(context, itemId);
                    renderFlash(vg, flashChip, itemId);
                } catch (Throwable t) {
                    Log.e(TAG, "Error triggering shelf tag flash", t);
                }
            });
            renderFlash(vg, flash, itemId);

            // 3. FIND (only when the Find Item patch says this tile has one)
            updateFindChip(vg);

            final LinearLayout finalRow = row;
            row.post(() -> fitRow(finalRow));
        } catch (Throwable t) {
            Log.e(TAG, "Error in onBindAisle", t);
        }
    }

    /** Called by WalmartFindItemButton once it knows whether this tile can "Find item". */
    static void updateFindChip(View tileView) {
        if (!(tileView instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) tileView;
        Context context = vg.getContext();
        LinearLayout row = ourRow(findAisleView(vg));
        if (row == null) return;
        TextView find = (TextView) row.findViewWithTag(ListRowStyle.FIND_CHIP_TAG);
        boolean show = WalmartFindItemButton.hasFindAction(vg);
        if (find == null) {
            if (!show) return;
            find = ListRowStyle.buildChip(context, "FIND", ListRowStyle.FIND_BG, ListRowStyle.FIND_FG,
                    new ListRowStyle.SearchDrawable(ListRowStyle.FIND_FG, ListRowStyle.dp(context, 2)),
                    ListRowStyle.FIND_CHIP_TAG);
            row.addView(find, chipLp(context));
        }
        find.setVisibility(show ? View.VISIBLE : View.GONE);
        find.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            WalmartFindItemButton.triggerFindItem(vg);
        });
        final LinearLayout finalRow = row;
        row.post(() -> fitRow(finalRow));
    }

    /** True when the tile's shelf-tag row is showing (so Find item lives in it as a chip). */
    static boolean hasRow(View tileView) {
        if (!(tileView instanceof ViewGroup)) return false;
        LinearLayout row = ourRow(findAisleView((ViewGroup) tileView));
        return row != null && row.getVisibility() == View.VISIBLE;
    }

    private static void renderFlash(final View tile, final TextView chip, final String itemId) {
        int left = WalmartRouteMyList.flashSecondsLeft(itemId);
        if (left > 0) {
            chip.setText(left / 60 + ":" + (left % 60 < 10 ? "0" : "") + left % 60);
            chip.setAlpha(0.85f);
            chip.postDelayed(() -> {
                // Stop if the recycled tile now shows another item.
                if (itemId != null && itemId.equals(tile.getTag(TAG_KEY_ITEM_ID)) && chip.isAttachedToWindow()) {
                    renderFlash(tile, chip, itemId);
                }
            }, 1000L);
        } else {
            chip.setText("FLASH");
            chip.setAlpha(1f);
        }
    }

    /** If the row runs past the tile's right edge, FIND (then FLASH) drop their labels. */
    private static void fitRow(LinearLayout row) {
        try {
            View parent = (View) row.getParent();
            if (parent == null) return;
            TextView find = (TextView) row.findViewWithTag(ListRowStyle.FIND_CHIP_TAG);
            TextView flash = (TextView) row.findViewWithTag(FLASH_BTN_TAG);
            if (find != null) ListRowStyle.compactChip(find, false, "FIND");
            int limit = parent.getWidth() - parent.getPaddingRight() - ListRowStyle.dp(row.getContext(), 8);
            row.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            if (row.getLeft() + row.getMeasuredWidth() > limit && find != null && find.getVisibility() == View.VISIBLE) {
                ListRowStyle.compactChip(find, true, "FIND");
            }
            row.requestLayout();
        } catch (Throwable t) {
            Log.w(TAG, "fitRow failed", t);
        }
    }

    private static LinearLayout.LayoutParams chipLp(Context context) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ListRowStyle.chipHeight(context));
        lp.leftMargin = ListRowStyle.dp(context, 6);
        return lp;
    }

    private static LinearLayout ourRow(View aisleView) {
        if (aisleView == null) return null;
        ViewParent vp = aisleView.getParent();
        if (vp instanceof LinearLayout && CONTAINER_TAG.equals(((LinearLayout) vp).getTag())) {
            return (LinearLayout) vp;
        }
        return null;
    }

    /** Puts a horizontal row where Walmart's aisle link was, with the link inside at zero size. */
    private static LinearLayout wrapInRow(View aisleView, Context context) {
        ViewParent vp = aisleView.getParent();
        if (!(vp instanceof ViewGroup)) return null;
        ViewGroup parent = (ViewGroup) vp;
        int idx = parent.indexOfChild(aisleView);
        if (idx < 0) return null;
        ViewGroup.LayoutParams origLp = aisleView.getLayoutParams();
        parent.removeViewAt(idx);

        LinearLayout row = new LinearLayout(context);
        row.setTag(CONTAINER_TAG);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBaselineAligned(false);
        row.setClipChildren(false);
        int pad = ListRowStyle.dp(context, 2);
        row.setPadding(0, pad, 0, pad);
        row.addView(aisleView, new LinearLayout.LayoutParams(0, 0));
        parent.addView(row, idx, origLp);
        return row;
    }

    /** Walmart's little pin before the aisle link: our shelf tag has its own, so shrink it away. */
    private static void hidePin(ViewGroup vg) {
        View pin = findViewByIdName(vg, "lists_item_detail_aisle_imageview");
        if (pin == null) return;
        ViewGroup.LayoutParams lp = pin.getLayoutParams();
        if (lp == null) return;
        if (vg.getTag(TAG_KEY_PIN_WIDTH) == null) vg.setTag(TAG_KEY_PIN_WIDTH, lp.width);
        pin.setAlpha(0f);
        if (lp.width != 1) {
            lp.width = 1;
            pin.setLayoutParams(lp);
        }
    }

    private static void restorePin(ViewGroup vg) {
        Object w = vg.getTag(TAG_KEY_PIN_WIDTH);
        if (!(w instanceof Integer)) return;
        View pin = findViewByIdName(vg, "lists_item_detail_aisle_imageview");
        if (pin == null) return;
        pin.setAlpha(1f);
        ViewGroup.LayoutParams lp = pin.getLayoutParams();
        if (lp != null && lp.width != (Integer) w) {
            lp.width = (Integer) w;
            pin.setLayoutParams(lp);
        }
    }

    /**
     * {aisle, section} from ListItemProduct.productLocation.aisle (Aisle(zone, aisle, section)),
     * or null when the item has no structured location.
     */
    static String[] itemLocation(Object itemObj) {
        try {
            Object product = productOf(itemObj);
            if (product == null) return null;
            Object pl = null;
            for (Method m : product.getClass().getMethods()) {
                if (m.getParameterTypes().length == 0 && m.getReturnType().getName().endsWith(".ProductLocation")) {
                    pl = m.invoke(product);
                    break;
                }
            }
            if (pl == null) return null;
            Object aisle = null;
            for (Method m : pl.getClass().getMethods()) {
                if (m.getParameterTypes().length == 0 && m.getReturnType().getName().endsWith(".Aisle")) {
                    aisle = m.invoke(pl);
                    break;
                }
            }
            if (aisle == null) return null;
            String zone = fieldString(aisle, "a");
            String num = fieldString(aisle, "b");
            String section = fieldString(aisle, "c");
            String label = RouteCartCard.aisleLabel(zone, num);
            if (label.isEmpty()) return null;
            return new String[]{label, section == null ? "" : section.trim()};
        } catch (Throwable t) {
            return null;
        }
    }

    private static String fieldString(Object o, String name) {
        try {
            Field f = o.getClass().getDeclaredField(name);
            f.setAccessible(true);
            Object v = f.get(o);
            return v == null ? "" : v.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    /** Fallback: "Aisle AC1" / "Aisle A35, Section 15" from Walmart's link text. */
    private static String[] parseAisleText(View aisleView) {
        String text = aisleView instanceof TextView ? String.valueOf(((TextView) aisleView).getText()) : "";
        String[] r = RouteCartCard.parseAisleLocation(text);
        if (r[1].isEmpty()) r[0] = r[0].replaceFirst("(?i)^aisle\\s*", "").trim().toUpperCase(Locale.US);
        return r;
    }

    public static void onBindChecklist(Object viewHolder, Object checklistItem) {
        try {
            if (viewHolder == null || checklistItem == null) return;

            Method mG = null;
            for (Method m : checklistItem.getClass().getMethods()) {
                if (m.getName().equals("g") && m.getParameterTypes().length == 0) {
                    mG = m;
                    break;
                }
            }
            if (mG == null) return;
            Object listDetailItem = mG.invoke(checklistItem);
            if (listDetailItem == null) return;

            View itemView = null;
            Class<?> curr = viewHolder.getClass();
            while (curr != null && curr != Object.class && itemView == null) {
                for (Field f : curr.getDeclaredFields()) {
                    if (View.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        try {
                            Object val = f.get(viewHolder);
                            if (val instanceof View) {
                                itemView = (View) val;
                                break;
                            }
                        } catch (Throwable ignored) {}
                    }
                }
                curr = curr.getSuperclass();
            }

            if (itemView == null) return;

            View tileView = itemView;
            if (itemView instanceof ViewGroup) {
                View holder = findViewByIdName((ViewGroup) itemView, "lists_detail_holder");
                if (holder != null) {
                    tileView = holder;
                }
            }

            onBindAisle(tileView, listDetailItem);
        } catch (Throwable t) {
            Log.e(TAG, "Error in onBindChecklist", t);
        }
    }

    private static boolean hasNativeFlashButton(ViewGroup root) {
        if (root == null) return false;
        return checkViewForFlash(root);
    }

    private static boolean checkViewForFlash(View v) {
        if (v == null) return false;
        if (FLASH_BTN_TAG.equals(v.getTag())) return false;
        if (CONTAINER_TAG.equals(v.getTag())) return false;

        // Skip anything inside our own container or pill
        ViewParent vp = v.getParent();
        while (vp instanceof View) {
            Object tag = ((View) vp).getTag();
            if (FLASH_BTN_TAG.equals(tag) || CONTAINER_TAG.equals(tag)) {
                return false;
            }
            vp = vp.getParent();
        }

        // Check native view ID
        if (v.getId() != View.NO_ID) {
            try {
                String entry = v.getResources().getResourceEntryName(v.getId()).toLowerCase(Locale.ROOT);
                if (entry.contains("flash_shelf_label") || entry.contains("shop_to_light") ||
                    entry.contains("native_flash") || entry.contains("esl_flash")) {
                    return true;
                }
            } catch (Throwable ignored) {}
        }

        // Check text or content description for native flash buttons
        if (v instanceof TextView) {
            CharSequence txt = ((TextView) v).getText();
            if (txt != null) {
                String s = txt.toString().toLowerCase(Locale.ROOT);
                if (s.contains("flash shelf") || s.contains("light up")) {
                    return true;
                }
            }
        }

        CharSequence desc = v.getContentDescription();
        if (desc != null) {
            String s = desc.toString().toLowerCase(Locale.ROOT);
            if (s.contains("flash shelf") || s.contains("light up")) {
                return true;
            }
        }

        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (checkViewForFlash(vg.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static View findAisleView(ViewGroup vg) {
        // Direct ID lookups
        View v = findViewByIdName(vg, "lists_item_detail_aisle_button_description");
        if (v != null) return v;

        v = findViewByIdName(vg, "lists_item_detail_aisle");
        if (v != null && v.getVisibility() == View.VISIBLE) return v;

        v = findViewByIdName(vg, "lists_item_detail_location");
        if (v != null && v.getVisibility() == View.VISIBLE) return v;

        v = findViewByIdName(vg, "aisle_button");
        if (v != null && v.getVisibility() == View.VISIBLE) return v;

        v = findViewByIdName(vg, "item_location");
        if (v != null && v.getVisibility() == View.VISIBLE) return v;

        // Try data-binding reflection
        try {
            Object binding = null;
            for (Field f : vg.getClass().getDeclaredFields()) {
                if (f.getType().getName().endsWith("ListsTileDetailViewBinding")) {
                    f.setAccessible(true);
                    binding = f.get(vg);
                    break;
                }
            }
            if (binding != null) {
                Field fI = binding.getClass().getDeclaredField("i");
                fI.setAccessible(true);
                View vI = (View) fI.get(binding);
                if (vI != null && vI.getVisibility() == View.VISIBLE) {
                    return vI;
                }
                Field fJ = binding.getClass().getDeclaredField("j");
                fJ.setAccessible(true);
                View vJ = (View) fJ.get(binding);
                if (vJ != null && vJ.getVisibility() == View.VISIBLE) {
                    return vJ;
                }
            }
        } catch (Throwable ignored) {}

        return null;
    }

    private static Object productOf(Object itemObj) throws Exception {
        if (itemObj == null) return null;
        for (Method m : itemObj.getClass().getMethods()) {
            if ((m.getName().equals("o") || m.getName().equals("getProduct")) && m.getParameterTypes().length == 0
                    && m.getReturnType().getName().endsWith("ListItemProduct")) {
                return m.invoke(itemObj);
            }
        }
        return null;
    }

    private static String extractItemId(Object itemObj) {
        if (itemObj == null) return "";
        try {
            Object product = null;
            for (Method m : itemObj.getClass().getMethods()) {
                if ((m.getName().equals("o") || m.getName().equals("getProduct")) && m.getParameterTypes().length == 0
                        && m.getReturnType().getName().endsWith("ListItemProduct")) {
                    product = m.invoke(itemObj);
                    break;
                }
            }

            String resolvedItemId = "";
            if (product != null) {
                Object idObj = WalmartRouteMyList.tryCallAny(product, "getUsItemId", "s", "getId", "d");
                if (idObj != null) resolvedItemId = idObj.toString();
            }
            if (resolvedItemId.isEmpty()) {
                Object itemObjId = WalmartRouteMyList.tryCallAny(itemObj, "getUsItemId", "s", "getId", "d", "a", "b", "t");
                if (itemObjId != null) resolvedItemId = itemObjId.toString();
            }
            return resolvedItemId;
        } catch (Throwable t) {
            return "";
        }
    }

    private static View findViewByIdName(ViewGroup parent, String resName) {
        if (parent == null || resName == null) return null;
        Context context = parent.getContext();
        int resId = context.getResources().getIdentifier(resName, "id", context.getPackageName());
        if (resId != 0) {
            View v = parent.findViewById(resId);
            if (v != null) return v;
        }
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child.getId() != View.NO_ID) {
                try {
                    String entry = child.getResources().getResourceEntryName(child.getId());
                    if (resName.equals(entry)) return child;
                } catch (Throwable ignored) {}
            }
            if (child instanceof ViewGroup) {
                View found = findViewByIdName((ViewGroup) child, resName);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static int dpToPx(float dp, Context context) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics()
        );
    }

    /**
     * Crisp Canvas-drawn Radar Beacon Icon (Center dot + 2 concentric wave arcs).
     */
    public static class RadarBeaconDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Context context;

        public RadarBeaconDrawable(int color, Context context) {
            this.context = context;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) return;

            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            float size = Math.min(bounds.width(), bounds.height());

            float strokeW = Math.max(dpToPx(1.6f, context), 2.5f);
            paint.setStrokeWidth(strokeW);

            // 1. Center pulsing dot
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cx, cy, strokeW * 1.1f, paint);

            // 2. Inner concentric arcs
            paint.setStyle(Paint.Style.STROKE);
            float r1 = size * 0.28f;
            RectF rect1 = new RectF(cx - r1, cy - r1, cx + r1, cy + r1);
            canvas.drawArc(rect1, 120, 120, false, paint);
            canvas.drawArc(rect1, -60, 120, false, paint);

            // 3. Outer concentric arcs
            float r2 = size * 0.44f;
            RectF rect2 = new RectF(cx - r2, cy - r2, cx + r2, cy + r2);
            canvas.drawArc(rect2, 125, 110, false, paint);
            canvas.drawArc(rect2, -55, 110, false, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
