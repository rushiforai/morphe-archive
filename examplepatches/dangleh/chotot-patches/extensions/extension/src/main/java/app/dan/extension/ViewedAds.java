package app.dan.extension;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * "Hide viewed ads" for the home "Dành cho bạn" feed.
 *
 * Storage: list_id -> epoch day, insertion ordered (oldest first), capped at {@link #MAX_ENTRIES}
 * and expired after {@link #MAX_AGE_DAYS}. Persisted as a flat binary file of
 * (long listId, int day) pairs: 12 bytes per entry, about 60 KB when full.
 * In memory a full map is roughly 5,000 x ~70 bytes = ~350 KB.
 *
 * Hooks (all fail open: on any error the app's original data is used):
 *  - AdViewParams.<init>            -> {@link #onAdOpened} (new property ad view)
 *  - AVUpdateCurrentDisplayingAdUseCase.invoke -> {@link #onAdDisplayed} (goods, vehicle, ...)
 *  - personalized adapter bind      -> {@link #onFeedItemBound} (optional "seen in feed")
 *  - recommendation request         -> {@link #excludeIds} adds recent ids to exclude_list_ids
 *  - page result (s18.<init>)       -> {@link #filterPage} drops stragglers, refills short pages
 */
@SuppressWarnings("unused")
public final class ViewedAds {
    private static final String TAG = "DanPatches";
    private static final String FILE = "dan_viewed_ads.bin";
    private static final int FILE_VERSION = 1;

    static final int MAX_ENTRIES = 5000;
    static final int MAX_AGE_DAYS = 30;
    /** Ids sent to the server per request: ~10 chars each, keeps the URL around 2 KB. */
    static final int MAX_SERVER_EXCLUDES = 200;
    /** A page shorter than this after filtering triggers loading the next page. */
    static final int SHORT_PAGE = 8;

    private static final LinkedHashMap<Long, Integer> entries = new LinkedHashMap<>();
    private static volatile boolean loaded;
    private static final ExecutorService io = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "dan-viewed-ads");
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static boolean saveScheduled;

    private ViewedAds() {
    }

    // ---- settings ---------------------------------------------------------------------

    static boolean enabled() {
        return PatchSettings.getBool(PatchSettings.KEY_HIDE_VIEWED, true);
    }

    static boolean recordOpened() {
        return PatchSettings.getBool(PatchSettings.KEY_RECORD_OPENED, true);
    }

    static boolean recordSeen() {
        return PatchSettings.getBool(PatchSettings.KEY_RECORD_SEEN, false);
    }

    // ---- storage ----------------------------------------------------------------------

    /** Called from PatchSettings.init(): load off the main thread. */
    static void preload() {
        io.execute(ViewedAds::ensureLoaded);
    }

    private static int today() {
        return (int) (System.currentTimeMillis() / 86_400_000L);
    }

    private static File file() {
        Application app = PatchSettings.application();
        return app == null ? null : new File(app.getFilesDir(), FILE);
    }

    private static void ensureLoaded() {
        if (loaded) return;
        synchronized (entries) {
            if (loaded) return;
            File f = file();
            if (f != null && f.exists()) {
                int minDay = today() - MAX_AGE_DAYS;
                try (DataInputStream in = new DataInputStream(
                        new BufferedInputStream(new FileInputStream(f)))) {
                    if (in.readInt() == FILE_VERSION) {
                        int n = in.readInt();
                        for (int i = 0; i < n; i++) {
                            long id = in.readLong();
                            int day = in.readInt();
                            if (day >= minDay) entries.put(id, day);
                        }
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "viewed ads: load failed, starting empty", t);
                    entries.clear();
                }
            }
            trimLocked();
            loaded = true;
        }
    }

    private static void trimLocked() {
        Iterator<Map.Entry<Long, Integer>> it = entries.entrySet().iterator();
        int minDay = today() - MAX_AGE_DAYS;
        while (it.hasNext()) {
            Map.Entry<Long, Integer> e = it.next();
            if (entries.size() > MAX_ENTRIES || e.getValue() < minDay) it.remove();
            else break; // oldest first: the rest are newer
        }
    }

    private static void scheduleSave() {
        synchronized (entries) {
            if (saveScheduled) return;
            saveScheduled = true;
        }
        // Batch writes: at most one write every 5 seconds.
        main.postDelayed(() -> io.execute(ViewedAds::save), 5000);
    }

    private static void save() {
        File f = file();
        if (f == null) return;
        long[] ids;
        int[] days;
        synchronized (entries) {
            saveScheduled = false;
            ids = new long[entries.size()];
            days = new int[entries.size()];
            int i = 0;
            for (Map.Entry<Long, Integer> e : entries.entrySet()) {
                ids[i] = e.getKey();
                days[i] = e.getValue();
                i++;
            }
        }
        File tmp = new File(f.getPath() + ".tmp");
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(tmp)))) {
            out.writeInt(FILE_VERSION);
            out.writeInt(ids.length);
            for (int i = 0; i < ids.length; i++) {
                out.writeLong(ids[i]);
                out.writeInt(days[i]);
            }
        } catch (Throwable t) {
            Log.w(TAG, "viewed ads: save failed", t);
            return;
        }
        if (!tmp.renameTo(f)) Log.w(TAG, "viewed ads: rename failed");
    }

    static void record(long listId) {
        if (listId <= 0) return;
        ensureLoaded();
        synchronized (entries) {
            entries.remove(listId); // re-insert to make it the newest
            entries.put(listId, today());
            trimLocked();
        }
        scheduleSave();
    }

    static boolean contains(long listId) {
        if (!loaded) return false; // never block the UI waiting for the file
        synchronized (entries) {
            return entries.containsKey(listId);
        }
    }

    static int size() {
        ensureLoaded();
        synchronized (entries) {
            return entries.size();
        }
    }

    static void clear() {
        synchronized (entries) {
            entries.clear();
            loaded = true;
        }
        io.execute(() -> {
            File f = file();
            if (f != null) f.delete();
        });
    }

    // ---- hooks ------------------------------------------------------------------------

    /** AdViewParams(adId, vertical, sellerId, listId, ...): every ad detail screen. */
    public static void onAdOpened(String adId, Long listId) {
        try {
            if (listId != null && enabled() && recordOpened()) {
                Log.d(TAG, "viewed ads: opened (params) " + listId);
                record(listId);
            }
        } catch (Throwable t) {
            Log.w(TAG, "viewed ads: onAdOpened", t);
        }
    }

    private static Method acGetListId;

    /**
     * AVUpdateCurrentDisplayingAdUseCase.invoke(position, CoreDataACAd): called by the ad detail
     * pager (AdViewPagePresenter) when an ad becomes the visible page. Covers goods, vehicle and
     * the other types hosted by AdViewPageFragment; neighbours preloaded by the pager are not
     * recorded until the user swipes to them.
     */
    public static void onAdDisplayed(Object acAd) {
        try {
            if (acAd == null || !enabled() || !recordOpened()) return;
            if (acGetListId == null) acGetListId = acAd.getClass().getMethod("getListId");
            long id = ((Number) acGetListId.invoke(acAd)).longValue();
            Log.d(TAG, "viewed ads: opened " + id);
            record(id);
        } catch (Throwable t) {
            Log.w(TAG, "viewed ads: onAdDisplayed", t);
        }
    }

    private static Method getAdModels, getAdModel, getListId;

    /** HomePagePersonalizedAdListAdapter.onBindViewHolder(holder, position). */
    public static void onFeedItemBound(Object adapter, Object holder, int position) {
        if (!enabled() || !recordSeen()) return;
        try {
            if (getAdModels == null) getAdModels = adapter.getClass().getMethod("getAdModels");
            List<?> items = (List<?>) getAdModels.invoke(adapter);
            if (items == null || position < 0 || position >= items.size()) return;
            Object item = items.get(position);
            if (getAdModel == null) getAdModel = item.getClass().getMethod("getAdModel");
            Object ad = getAdModel.invoke(item);
            if (ad == null) return;
            record(listIdOf(ad));
        } catch (Throwable t) {
            Log.w(TAG, "viewed ads: onFeedItemBound", t);
        }
    }

    private static long listIdOf(Object adModel) throws Exception {
        if (getListId == null) getListId = adModel.getClass().getMethod("getListId");
        return ((Number) getListId.invoke(adModel)).longValue();
    }

    /**
     * HmpRecommendationAdsRepositoryImpl.fetchRecommendationAds(limit, offset, excludeListIds, ...).
     * Keeps the app's own ids (ads already shown in home collections) and appends the most
     * recently viewed ids, so the server fills the page with other ads.
     */
    public static List<Long> excludeIds(List<Long> original) {
        try {
            if (!enabled()) return original;
            ensureLoaded();
            List<Long> merged = new ArrayList<>();
            if (original != null) merged.addAll(original);
            synchronized (entries) {
                List<Long> all = new ArrayList<>(entries.keySet());
                Collections.reverse(all); // newest first
                int added = 0;
                for (Long id : all) {
                    if (added >= MAX_SERVER_EXCLUDES) break;
                    if (!merged.contains(id)) {
                        merged.add(id);
                        added++;
                    }
                }
            }
            Log.d(TAG, "viewed ads: exclude_list_ids " + (original == null ? 0 : original.size())
                    + " app + " + (merged.size() - (original == null ? 0 : original.size())) + " viewed");
            return merged;
        } catch (Throwable t) {
            Log.w(TAG, "viewed ads: excludeIds", t);
            return original;
        }
    }

    /**
     * s18(viewModel, page, continuation): the coroutine that appends a fetched page.
     * The view model sets hasNext = !page.isEmpty(), so a page is never emptied here: if every
     * item was viewed, the first one is kept. Short pages ask for the next page right away,
     * because the list may not be long enough to trigger the scroll listener.
     */
    public static List<?> filterPage(Object viewModel, List<?> page) {
        try {
            if (!enabled() || page == null || page.isEmpty()) return page;
            ensureLoaded();
            List<Object> kept = new ArrayList<>(page.size());
            for (Object ad : page) {
                if (!contains(listIdOf(ad))) kept.add(ad);
            }
            int removed = page.size() - kept.size();
            if (removed == 0) return page;
            if (kept.isEmpty()) kept.add(page.get(0));
            Log.d(TAG, "viewed ads: hid " + removed + "/" + page.size());
            if (kept.size() < SHORT_PAGE && viewModel != null) {
                main.postDelayed(() -> {
                    try {
                        viewModel.getClass().getMethod("loadNext").invoke(viewModel);
                    } catch (Throwable t) {
                        Log.w(TAG, "viewed ads: loadNext", t);
                    }
                }, 600);
            }
            return kept;
        } catch (Throwable t) {
            Log.w(TAG, "viewed ads: filterPage", t);
            return page;
        }
    }
}
