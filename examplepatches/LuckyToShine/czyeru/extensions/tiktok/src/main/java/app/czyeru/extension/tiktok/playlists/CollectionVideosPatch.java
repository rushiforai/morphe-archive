package app.czyeru.extension.tiktok.playlists;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.download.CollectionSave;
import app.czyeru.extension.tiktok.search.ListSearch;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;

/** Inside a collection: the order of its videos, and buttons to open a random one and to download them. */
@SuppressWarnings({"unused", "unchecked", "rawtypes"})
public final class CollectionVideosPatch {
    private static final String ASSEM = ".CollectionContentAssem";
    private static final int BUTTON_DP = 48;
    private static final int BUTTON_END_DP = 16;
    private static final int BUTTON_BOTTOM_DP = 96;
    private static final int BUTTON_GAP_DP = 12;

    private static final Random random = new Random();
    private static final Set<View> lists = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> listsWithButton = Collections.newSetFromMap(new WeakHashMap<>());

    private CollectionVideosPatch() {
    }

    /**
     * Where a page is added to the collection's state. Taps and swipes read that state too, so
     * they follow the same order as the grid.
     */
    public static void onVideosLoaded(List items) {
        try {
            if (items != null && SettingsStatus.collectionVideoSortEnabled) {
                CollectionVideoOrder.sort(items, Settings.COLLECTION_VIDEO_SORT.get());
            }
        } catch (Throwable throwable) {
            Logger.printException(() -> "Sort collection videos failed", throwable);
        }
    }

    private static boolean randomEnabled() {
        return SettingsStatus.randomCollectionVideoEnabled && Settings.RANDOM_COLLECTION_VIDEO.get();
    }

    private static boolean downloadEnabled() {
        return SettingsStatus.downloadCollectionEnabled && Settings.DOWNLOAD_COLLECTION.get();
    }

    /** Start of CollectionContentAssem.onViewCreated(View), with the list. */
    public static void onListViewCreated(View list) {
        if (list != null && (randomEnabled() || downloadEnabled())) {
            lists.add(list);
        }
    }

    /** Start of the adapter's onBindBasicViewHolder(ViewHolder, int). */
    public static void onBind(Object adapter, Object holder, int position) {
        try {
            // Only an opened collection has a header row. The "add videos" page has none.
            if (position != 0 || lists.isEmpty()
                    || CollectionVideoOrder.aid(CollectionVideoOrder.aweme(
                            FavoritePlaylistsPatch.getItem(adapter, 0))) != null) {
                return;
            }
            for (View list : new ArrayList<>(lists)) {
                if (ListSearch.call(list, "getAdapter") == adapter && listsWithButton.add(list)) {
                    // Views must not be added during a layout.
                    list.post(() -> addButtons(list, adapter));
                }
            }
        } catch (Throwable throwable) {
            Logger.printException(() -> "Random collection video hook failed", throwable);
        }
    }

    private static void addButtons(View list, Object adapter) {
        int row = 0;
        if (randomEnabled()) {
            addButton(list, "🎲", "Play a random video", row++, view -> openRandom(view, adapter));
        }
        if (downloadEnabled()) {
            addButton(list, "⬇️", "Download this collection", row, view -> download(list, adapter));
        }
    }

    private static void addButton(View list, String icon, String spoken, int row, View.OnClickListener tapped) {
        try {
            FrameLayout frame = null;
            for (ViewParent parent = list.getParent(); parent instanceof View; parent = parent.getParent()) {
                if (parent instanceof FrameLayout) {
                    frame = (FrameLayout) parent;
                    break;
                }
            }
            if (frame == null) {
                return;
            }

            Context context = list.getContext();
            float density = context.getResources().getDisplayMetrics().density;
            TextView button = new TextView(context);
            button.setText(icon);
            button.setTextSize(22);
            button.setGravity(Gravity.CENTER);
            button.setContentDescription(spoken);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(0xCC161823);
            button.setBackground(circle);
            button.setElevation(6 * density);
            button.setOnClickListener(tapped);

            int size = Math.round(BUTTON_DP * density);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size, Gravity.BOTTOM | Gravity.END);
            params.setMarginEnd(Math.round(BUTTON_END_DP * density));
            params.bottomMargin = Math.round((BUTTON_BOTTOM_DP + row * (BUTTON_DP + BUTTON_GAP_DP)) * density);
            FrameLayout host = frame;
            host.addView(button, params);
            list.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View view) {
                    button.setVisibility(View.VISIBLE);
                }

                @Override
                public void onViewDetachedFromWindow(View view) {
                    button.setVisibility(View.GONE);
                }
            });
        } catch (Throwable throwable) {
            Logger.printException(() -> "Collection button failed", throwable);
        }
    }

    /** The videos the list shows now, without header rows. */
    private static List<Object> videos(Object adapter) {
        List<Object> videos = new ArrayList<>();
        Object data = ListSearch.call(adapter, "getData");
        if (data instanceof List) {
            for (Object item : (List) data) {
                Object aweme = CollectionVideoOrder.aweme(item);
                if (CollectionVideoOrder.aid(aweme) != null) {
                    videos.add(aweme);
                }
            }
        }
        return videos;
    }

    private static void download(View list, Object adapter) {
        try {
            CollectionSave.choose(list, collectionName(adapter), () -> videos(adapter));
        } catch (Throwable throwable) {
            Logger.printException(() -> "Download collection failed", throwable);
            Utils.showToastShort("Could not start the download");
        }
    }

    /** The name off the page's CollectionDetail. */
    private static String collectionName(Object adapter) throws Exception {
        for (Object page : pages(adapter)) {
            for (Method method : page.getClass().getMethods()) {
                if (method.getParameterTypes().length == 0
                        && method.getReturnType().getName().endsWith(".CollectionDetail")) {
                    method.setAccessible(true);
                    Object name = CollectionListPatch.readField(method.invoke(page), "name");
                    if (name instanceof String && !((String) name).trim().isEmpty()) {
                        return (String) name;
                    }
                }
            }
        }
        return "Collection";
    }

    private static void openRandom(View button, Object adapter) {
        try {
            List<Object> videos = videos(adapter);
            if (videos.isEmpty()) {
                Utils.showToastShort("No videos to choose from");
                return;
            }
            Object aweme = videos.get(random.nextInt(videos.size()));
            if (!open(adapter, button, aweme)) {
                Utils.showToastShort("Could not open a random video");
            }
        } catch (Throwable throwable) {
            Logger.printException(() -> "Open random collection video failed", throwable);
            Utils.showToastShort("Could not open a random video");
        }
    }

    /** The values of the assem's lazy fields, one of which is the collection's page. */
    private static List<Object> pages(Object adapter) throws Exception {
        List<Object> pages = new ArrayList<>();
        for (Field field : adapter.getClass().getDeclaredFields()) {
            if (!field.getType().getName().endsWith(ASSEM)) {
                continue;
            }
            field.setAccessible(true);
            Object assem = field.get(adapter);
            if (assem == null) {
                continue;
            }
            for (Field lazy : assem.getClass().getDeclaredFields()) {
                lazy.setAccessible(true);
                Object page = ListSearch.call(lazy.get(assem), "getValue");
                if (page != null) {
                    pages.add(page);
                }
            }
        }
        return pages;
    }

    /** What a tap on a video does: the page's only (View, Aweme) method. */
    private static boolean open(Object adapter, View from, Object aweme) throws Exception {
        for (Object page : pages(adapter)) {
            for (Method method : page.getClass().getMethods()) {
                Class<?>[] types = method.getParameterTypes();
                if (types.length == 2 && types[0] == View.class && types[1].isInstance(aweme)
                        && method.getReturnType() == void.class) {
                    method.setAccessible(true);
                    method.invoke(page, from, aweme);
                    return true;
                }
            }
        }
        return false;
    }
}
