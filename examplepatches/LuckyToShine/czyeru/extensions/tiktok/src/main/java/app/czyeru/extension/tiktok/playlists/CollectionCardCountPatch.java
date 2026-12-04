package app.czyeru.extension.tiktok.playlists;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Locale;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;

/**
 * Video count and pin mark in the top end corner of every collection card (Favorites > Collections).
 * <p>
 * Two and three column grids bind the same card, layout c71: a CardView, which is a FrameLayout,
 * with the name as its only text.
 */
@SuppressWarnings("unused")
public final class CollectionCardCountPatch {
    /** Collection item view type. */
    private static final int COLLECTION_VIEW_TYPE = 2;

    /** The card's own inset for its name and icons. */
    private static final int INSET_DP = 8;

    private static final String PIN = "\uD83D\uDCCC";

    private CollectionCardCountPatch() {
    }

    private static final class CountView extends TextView {
        CountView(Context context) {
            super(context);
        }
    }

    /** Start of the adapter's onBindBasicViewHolder(ViewHolder, int). */
    public static void onBindCell(Object adapter, Object holder, int position) {
        try {
            View itemView = FavoritePlaylistsPatch.getItemView(holder);
            FrameLayout card = findCard(itemView);
            if (card == null) {
                return;
            }

            Object item = FavoritePlaylistsPatch.getItem(adapter, position);
            boolean collection = FavoritePlaylistsPatch.getViewType(item) == COLLECTION_VIEW_TYPE;
            Object detail = collection ? FavoritePlaylistsPatch.getCollectionDetail(item) : null;
            String id = detail == null ? null : CollectionListPatch.getId(detail);
            if (detail != null && CollectionCardMenu.enabled()) {
                itemView.setOnLongClickListener(view -> CollectionCardMenu.open(view, detail, () -> {
                    show(card, item, detail);
                    CollectionCovers.show(card, id);
                }));
            }
            show(card, item, detail);
            CollectionCovers.show(card, id);
        } catch (Throwable throwable) {
            Logger.printException(() -> "Collection card count failed", throwable);
        }
    }

    private static void show(FrameLayout card, Object item, Object detail) {
        try {
            boolean pinned = detail != null && PinnedCollections.enabled() && PinnedCollections.isPinned(detail);
            Long total = detail != null && SettingsStatus.collectionCardCountEnabled
                    && Settings.COLLECTION_CARD_COUNT.get() ? FavoritePlaylistsPatch.getVideoCount(item) : null;

            CountView count = null;
            for (int index = 0; index < card.getChildCount(); index++) {
                if (card.getChildAt(index) instanceof CountView) {
                    count = (CountView) card.getChildAt(index);
                }
            }
            if (total == null && !pinned) {
                if (count != null) {
                    count.setText("");
                    count.setVisibility(View.GONE);
                }
                return;
            }

            if (count == null) {
                TextView name = findText(card);
                if (name == null) {
                    return;
                }
                count = create(card, name);
            }
            String number = total == null ? "" : format(total);
            String spoken = total == null ? "" : total == 1 ? "1 video" : total + " videos";
            count.setText(!pinned ? number : number.isEmpty() ? PIN : PIN + " " + number);
            count.setContentDescription(!pinned ? spoken : spoken.isEmpty() ? "Pinned" : "Pinned, " + spoken);
            count.setVisibility(View.VISIBLE);
        } catch (Throwable throwable) {
            Logger.printException(() -> "Collection card count failed", throwable);
        }
    }

    private static CountView create(FrameLayout card, TextView name) {
        CountView count = new CountView(card.getContext());
        count.setTextSize(TypedValue.COMPLEX_UNIT_PX, name.getTextSize());
        count.setTypeface(name.getTypeface());
        count.setTextColor(name.getTextColors());
        count.setSingleLine(true);
        count.setIncludeFontPadding(false);
        float density = card.getResources().getDisplayMetrics().density;
        count.setShadowLayer(3 * density, 0, density, 0xB3000000);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END
        );
        int inset = Math.round(INSET_DP * density);
        params.topMargin = inset;
        params.setMarginEnd(inset);
        card.addView(count, params);
        return count;
    }

    /** 12, 1.2K, 3.4M. Cuts off instead of rounding up, so 999,999 stays 999K. */
    static String format(long value) {
        if (value < 1000) {
            return Long.toString(Math.max(value, 0));
        }
        long unit = value < 1_000_000 ? 1000 : 1_000_000;
        long tenths = value / (unit / 10);
        String number = tenths % 10 == 0 || tenths >= 1000
                ? Long.toString(tenths / 10)
                : String.format(Locale.ROOT, "%d.%d", tenths / 10, tenths % 10);
        return number + (unit == 1000 ? "K" : "M");
    }

    static FrameLayout findCard(View view) {
        if (view instanceof FrameLayout && view.getClass().getName().endsWith(".CardView")) {
            return (FrameLayout) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                FrameLayout card = findCard(group.getChildAt(index));
                if (card != null) {
                    return card;
                }
            }
        }
        return null;
    }

    private static TextView findText(View view) {
        if (view instanceof TextView) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView text = findText(group.getChildAt(index));
                if (text != null) {
                    return text;
                }
            }
        }
        return null;
    }
}
