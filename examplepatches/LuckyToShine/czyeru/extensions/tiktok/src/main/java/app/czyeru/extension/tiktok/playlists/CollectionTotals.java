package app.czyeru.extension.tiktok.playlists;

import android.content.Context;
import android.content.res.Configuration;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.Date;
import java.util.List;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.SignedInUser;
import app.czyeru.extension.tiktok.privacy.FavoritesLibrary;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;

/** One line above the collections page with how much is saved. */
@SuppressWarnings("unused")
public final class CollectionTotals {
    private static final int HEIGHT_DP = 32;
    private static final int MARGIN_DP = 16;

    private static volatile WeakReference<TextView> shown = new WeakReference<>(null);

    private CollectionTotals() {
    }

    private static boolean enabled() {
        return SettingsStatus.collectionTotalsEnabled && Settings.COLLECTION_TOTALS.get();
    }

    /** Start of CollectionListMainUIAssem.onViewCreated(View). */
    public static void onListViewCreated(View list) {
        if (list == null || !enabled()) return;
        // Posted twice, to come after the search bar's own post and sit below it.
        list.post(() -> list.post(() -> install(list)));
    }

    private static void install(View list) {
        try {
            if (!(list.getParent() instanceof FrameLayout)
                    || !(list.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
                Logger.printDebug(() -> "Collection totals: unsupported list parent " + list.getParent());
                return;
            }
            Context context = list.getContext();
            float density = context.getResources().getDisplayMetrics().density;
            int height = Math.round(HEIGHT_DP * density);
            int margin = Math.round(MARGIN_DP * density);
            boolean dark = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
            TextView line = new TextView(context);
            line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            line.setTextColor(dark ? 0xBFFFFFFF : 0xBF161823);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setSingleLine(true);
            ViewGroup.MarginLayoutParams listParams = (ViewGroup.MarginLayoutParams) list.getLayoutParams();
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, height, Gravity.TOP);
            params.topMargin = listParams.topMargin;
            params.setMarginStart(margin);
            params.setMarginEnd(margin);
            ((FrameLayout) list.getParent()).addView(line, params);
            listParams.topMargin += height;
            list.setLayoutParams(listParams);
            shown = new WeakReference<>(line);

            Context app = context.getApplicationContext();
            Utils.runOnBackgroundThread(() -> {
                FavoritesLibrary.Index index = FavoritesLibrary.load(app);
                if (index == null) return;
                String text = "Your scan of " + DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(index.time))
                        + ": " + text(index.collections.size(), index.videos.size());
                // TikTok's own totals may have arrived first.
                Utils.runOnMainThread(() -> {
                    if (line.length() == 0 && line.getVisibility() == View.VISIBLE) line.setText(text);
                });
            });
        } catch (Throwable throwable) {
            Logger.printException(() -> "Collection totals failed", throwable);
        }
    }

    /** Every loaded page, off the main thread. TikTok gives a total per collection, so all must be loaded. */
    static void onLoaded(List<?> items, boolean hasMore) {
        if (!enabled()) return;
        String user = SignedInUser.id();
        boolean own = false;
        int collections = 0;
        long videos = 0;
        for (Object item : items) {
            if (!CollectionListPatch.isCollection(item)) continue;
            collections++;
            Long total = FavoritePlaylistsPatch.getVideoCount(item);
            videos += total == null ? 0 : total;
            own |= user != null
                    && user.equals(CollectionListPatch.readField(CollectionListPatch.getDetail(item), "uid"));
        }
        if (collections == 0 || own && hasMore) return;
        boolean mine = own;
        String text = text(collections, videos);
        // Late enough for the line to be there, which a fast answer could otherwise be ahead of.
        Utils.runOnMainThreadDelayed(() -> {
            TextView line = shown.get();
            if (line == null) return;
            line.setVisibility(mine ? View.VISIBLE : View.INVISIBLE);
            if (mine) line.setText(text);
        }, 300);
    }

    static String text(long collections, long videos) {
        NumberFormat number = NumberFormat.getIntegerInstance();
        return number.format(collections) + (collections == 1 ? " collection" : " collections") + " · "
                + number.format(videos) + (videos == 1 ? " video" : " videos");
    }
}
