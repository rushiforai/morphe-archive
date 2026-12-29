package app.template.extension.extension;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class WalmartStockBadge {
    private static final String TAG = "WalmartStockBadge";
    private static final String BADGE_TAG = "walmart_stock_badge_view";

    public static void onBindStock(View tileView, Object itemObj) {
        try {
            if (tileView == null || !(tileView instanceof ViewGroup)) {
                return;
            }
            final ViewGroup vg = (ViewGroup) tileView;
            final Context context = vg.getContext();

            // Remove legacy floating badge if present from earlier versions
            View legacyBadge = vg.findViewWithTag(BADGE_TAG);
            if (legacyBadge != null) {
                vg.removeView(legacyBadge);
            }

            // Find title views
            TextView nameView = (TextView) findViewByIdName(vg, "lists_item_detail_name");
            TextView genericNameView = (TextView) findViewByIdName(vg, "lists_item_detail_generic_name");
            TextView titleView = (nameView != null && nameView.getVisibility() == View.VISIBLE) ? nameView : genericNameView;

            if (titleView == null) {
                return;
            }

            if (itemObj == null) {
                resetStock(vg, titleView);
                return;
            }

            // Extract ListItemProduct via itemObj.o() (was A() in v26.38)
            Method methodA = null;
            for (Method m : itemObj.getClass().getMethods()) {
                if ((m.getName().equals("o") || m.getName().equals("getProduct")) && m.getParameterTypes().length == 0
                        && m.getReturnType().getName().endsWith("ListItemProduct")) {
                    methodA = m;
                    break;
                }
            }
            if (methodA == null) {
                resetStock(vg, titleView);
                return;
            }

            Object product = methodA.invoke(itemObj);
            if (product == null) {
                resetStock(vg, titleView);
                return;
            }

            // Extract fields from product
            String statusName = "";
            try {
                Field fStatus = product.getClass().getDeclaredField("b");
                fStatus.setAccessible(true);
                Object statusEnum = fStatus.get(product);
                if (statusEnum != null) {
                    statusName = statusEnum.toString();
                }
            } catch (Throwable t) {
                try {
                    Field fB = product.getClass().getDeclaredField("b");
                    fB.setAccessible(true);
                    Object statusEnum = fB.get(product);
                    if (statusEnum != null) {
                        statusName = statusEnum.toString();
                    }
                } catch (Throwable ignored) {}
            }

            String availMsg = null;
            try {
                Field fC = product.getClass().getDeclaredField("c");
                fC.setAccessible(true);
                availMsg = (String) fC.get(product);
            } catch (Throwable ignored) {}

            double orderLimit = 0.0;
            try {
                Field fO = product.getClass().getDeclaredField("o");
                fO.setAccessible(true);
                orderLimit = fO.getDouble(product);
            } catch (Throwable ignored) {}

            Boolean nearbyStore = null;
            try {
                Field fA = product.getClass().getDeclaredField("a");
                fA.setAccessible(true);
                nearbyStore = (Boolean) fA.get(product);
            } catch (Throwable ignored) {}

            Log.i(TAG, "Item stock info: status=" + statusName + ", msg=" + availMsg + ", limit=" + orderLimit + ", nearby=" + nearbyStore);

            boolean isOut = "OUT_OF_STOCK".equalsIgnoreCase(statusName) ||
                            (availMsg != null && availMsg.toLowerCase().contains("out of stock"));
            boolean isNotAvail = "NOT_AVAILABLE".equalsIgnoreCase(statusName);

            boolean isLowStock = availMsg != null && (
                    availMsg.toLowerCase().contains("left") ||
                    availMsg.toLowerCase().contains("few") ||
                    availMsg.toLowerCase().matches(".*\\b\\d+\\s+left\\b.*")
            );

            // Only out-of-stock / unavailable rows get marked (red wash + prefix); in-stock and
            // low-stock rows look like Walmart's. Long-press the name for the details.
            final String prefix;
            final String toastLabel;
            // No aisle location usually means the store doesn't carry it, so it counts as no stock.
            boolean noAisle = WalmartFlashEverywhere.itemLocation(itemObj) == null
                    && !aisleShown(vg);
            if (isOut) {
                prefix = "Out of stock";
                toastLabel = prefix;
            } else if (noAisle) {
                prefix = "No aisle";
                toastLabel = "No aisle location at this store";
            } else if (isNotAvail) {
                prefix = "Unavailable";
                toastLabel = prefix;
            } else if (isLowStock) {
                prefix = null;
                toastLabel = (availMsg != null && !availMsg.isEmpty()) ? availMsg : "Low stock";
            } else {
                prefix = null;
                if (orderLimit > 0 && orderLimit <= 5) {
                    toastLabel = "In stock (Limit " + (int) orderLimit + ")";
                } else if (availMsg != null && !availMsg.isEmpty()) {
                    toastLabel = "In stock: " + availMsg;
                } else {
                    toastLabel = "In stock";
                }
            }

            applyStock(vg, titleView, prefix);

            // Also attach a quick Toast on click / long click for stock details
            final String finalToast = toastLabel;
            titleView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    Toast.makeText(context, "Stock status: " + finalToast, Toast.LENGTH_SHORT).show();
                    return true;
                }
            });

        } catch (Throwable t) {
            Log.e(TAG, "Error applying stock title highlight", t);
        }
    }

    private static final int TAG_KEY_TITLE_SET = 0x7e000021;  // the text we last put in the title
    private static final int TAG_KEY_TITLE_BASE = 0x7e000022; // Walmart's text underneath it

    private static final int TAG_KEY_STRIP = 0x7e000023;

    /** Walmart's own "Aisle …" link is showing (the item has some location, even unstructured). */
    private static boolean aisleShown(ViewGroup tile) {
        View v = findViewByIdName(tile, "lists_item_detail_aisle_button_description");
        return v != null && v.getVisibility() == View.VISIBLE;
    }

    /**
     * The tile's out-of-stock wash. It lives in the view overlay (not the foreground, which the
     * checklist's tile replaces) and follows the tile's size.
     */
    private static ListRowStyle.RowTintDrawable tint(final ViewGroup tile) {
        Object st = tile.getTag(TAG_KEY_STRIP);
        if (st instanceof ListRowStyle.RowTintDrawable) return (ListRowStyle.RowTintDrawable) st;
        final ListRowStyle.RowTintDrawable d = new ListRowStyle.RowTintDrawable(0);
        d.setBounds(0, 0, tile.getWidth(), tile.getHeight());
        tile.getOverlay().add(d);
        tile.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> d.setBounds(0, 0, r - l, b - t));
        tile.setTag(TAG_KEY_STRIP, d);
        return d;
    }

    /** Out of stock: light red wash over the row plus a red "Out of stock · " before the name. */
    private static void applyStock(ViewGroup tile, TextView tv, String prefix) {
        tint(tile).setWash(prefix == null ? 0 : ListRowStyle.STOCK_OUT_TINT);

        // Undo the old (pre-strip) tinted-pill look in case the view is recycled from it.
        tv.setBackground(null);
        tv.setPadding(0, 0, 0, 0);
        tv.setTextColor(Color.parseColor("#2E2F32"));
        tv.setTypeface(Typeface.DEFAULT_BOLD);

        CharSequence base = walmartTitle(tv);
        if (prefix == null) {
            if (tv.getTag(TAG_KEY_TITLE_SET) != null) tv.setText(base);
            tv.setTag(TAG_KEY_TITLE_SET, null);
            return;
        }
        SpannableStringBuilder sb = new SpannableStringBuilder();
        sb.append(prefix);
        sb.setSpan(new ForegroundColorSpan(ListRowStyle.STOCK_OUT),
                0, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.append(" \u00B7 ");
        sb.append(base);
        tv.setTag(TAG_KEY_TITLE_BASE, base);
        tv.setTag(TAG_KEY_TITLE_SET, sb.toString());
        tv.setText(sb);
    }

    /** The title Walmart bound, without a prefix we added earlier. */
    private static CharSequence walmartTitle(TextView tv) {
        CharSequence cur = tv.getText();
        Object set = tv.getTag(TAG_KEY_TITLE_SET);
        Object base = tv.getTag(TAG_KEY_TITLE_BASE);
        if (set != null && base instanceof CharSequence && set.equals(String.valueOf(cur))) {
            return (CharSequence) base;
        }
        return cur == null ? "" : cur;
    }

    private static void resetStock(ViewGroup tile, TextView tv) {
        Object st = tile.getTag(TAG_KEY_STRIP);
        if (st instanceof ListRowStyle.RowTintDrawable) ((ListRowStyle.RowTintDrawable) st).setWash(0);
        tv.setTypeface(Typeface.DEFAULT);
        tv.setBackground(null);
        tv.setTextColor(Color.parseColor("#2E2F32"));
        tv.setPadding(0, 0, 0, 0);
        if (tv.getTag(TAG_KEY_TITLE_SET) != null) {
            tv.setText(walmartTitle(tv));
            tv.setTag(TAG_KEY_TITLE_SET, null);
        }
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

            onBindStock(tileView, listDetailItem);
        } catch (Throwable t) {
            Log.e(TAG, "Error binding checklist stock highlight", t);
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

    private static int dpToPx(int dp, Context context) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics()
        );
    }
}
