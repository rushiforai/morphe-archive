package app.template.extension.trivia;

import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import app.template.extension.artwork.ArtworkHooks;
import com.google.android.material.tabs.TabLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

public final class ImdbTrivia {
    private static final ImdbTitleTab[] PRELOAD_ORDER = {
            ImdbTitleTab.TRIVIA, ImdbTitleTab.TECHNICAL_SPECS, ImdbTitleTab.PARENTS_GUIDE
    };
    private static final int CACHE_SIZE = 4 * PRELOAD_ORDER.length;
    private static final long CACHE_TTL_MS = 10 * 60 * 1000L;
    private static final Map<String, ImdbTriviaPage.Result> CACHE = new LinkedHashMap<>(4, 0.75f, true);
    private static final long PARTIAL_TTL_MS = 60_000L;
    private static final Map<String, ImdbTriviaPage.Result> PARTIAL = new LinkedHashMap<>(4, 0.75f, true);
    private static final Map<Fragment, Long> VIEW_CREATED = new WeakHashMap<>();
    private static final Map<Fragment, FilmPage> PAGES = new WeakHashMap<>();
    private static final Map<String, Request> ACTIVE = new LinkedHashMap<>();
    private static boolean available;
    private static boolean restoringSelection;

    private ImdbTrivia() {}

    public static void markAvailable() {
        available = true;
    }

    public static boolean tabAvailable(String key) {
        for (ImdbTitleTab tab : ImdbTitleTab.values()) {
            if (tab.key.equals(key)) return available;
        }
        return true;
    }

    public static void appendTabs(TabLayout tabs, int selected, Fragment details) {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            TabLayout.Tab existing = tabs.getTabAt(i);
            if (existing != null && isImdbTabTag(existing.getTag())) return;
        }
        ImdbTitleTab restored = selected == Integer.MAX_VALUE ? restoredTab(details) : null;
        // FilmSections controls visibility so the editor can preview even the saved-hidden tabs.
        for (ImdbTitleTab kind : ImdbTitleTab.values()) {
            restoringSelection = kind == restored;
            try {
                tabs.addTab(tabs.newTab().setText(kind.label).setTag(kind), restoringSelection);
            } finally {
                restoringSelection = false;
            }
        }
        if (tabs.getSelectedTabPosition() < 0 && tabs.getTabCount() > 0) {
            tabs.selectTab(tabs.getTabAt(0));
        }
    }

    public static boolean isImdbTabTag(Object tag) {
        return tag instanceof ImdbTitleTab;
    }

    public static boolean shouldRestoreTab(Fragment details, Bundle saved) {
        VIEW_CREATED.put(details, SystemClock.elapsedRealtime());
        return saved != null && restoredTab(details) != null;
    }

    private static ImdbTitleTab restoredTab(Fragment details) {
        int container = containerId(details);
        Fragment child = container == 0 ? null : details.getChildFragmentManager().findFragmentById(container);
        if (!(child instanceof TriviaSection)) return null;
        ImdbTitleTab tab = ((TriviaSection) child).titleTab();
        return tab.shown() ? tab : null;
    }

    private static int containerId(Fragment details) {
        return details.getResources().getIdentifier("extra_details_content", "id",
                details.requireContext().getPackageName());
    }

    public static void select(Fragment details, Object film, Object tag) {
        ImdbTitleTab tab = (ImdbTitleTab) tag;
        long started = SystemClock.elapsedRealtime();
        String id = imdbId(film);
        int container = containerId(details);
        if (container == 0) return;
        Log.i(ImdbTriviaPage.TAG, "resolve id=" + id + " elapsedMs=" + (SystemClock.elapsedRealtime() - started));
        FragmentManager children = details.getChildFragmentManager();
        Fragment existing = restoringSelection ? children.findFragmentById(container) : null;
        if (existing instanceof TriviaSection && (film == null || ((TriviaSection) existing).isFor(id, tab))) return;
        children.beginTransaction()
                .replace(container, TriviaSection.create(id, started, tab))
                .commitAllowingStateLoss();
    }

    private static String imdbId(Object film) {
        String id = ArtworkHooks.imdbIdForFilm(film);
        return id != null && id.matches("tt[0-9]{5,15}") ? id : null;
    }

    public static void filmReady(Fragment details, Object film) {
        if (!ImdbTitleTab.TRIVIA.shown() && !ImdbTitleTab.TECHNICAL_SPECS.shown()
                && !ImdbTitleTab.PARENTS_GUIDE.shown()) return;
        String id = imdbId(film);
        if (id != null) {
            FilmPage page = filmPage(details, id);
            if (page != null) page.afterDraw();
        }
    }

    private static FilmPage filmPage(Fragment details, String id) {
        View root = details.getView();
        if (!(root instanceof ViewGroup)) return null;
        FilmPage page = PAGES.get(details);
        if (page != null && page.root == root && Objects.equals(page.id, id)) return page;
        if (page != null) page.dispose();
        page = new FilmPage(details, (ViewGroup) root, id);
        PAGES.put(details, page);
        details.getViewLifecycleOwner().getLifecycle().addObserver(page);
        return page;
    }

    private static final class FilmPage implements LifecycleEventObserver {
        final Fragment details;
        final ViewGroup root;
        final String id;
        boolean started;
        boolean waitingForDraw;
        boolean drawn;
        final EnumSet<ImdbTitleTab> attempted = EnumSet.noneOf(ImdbTitleTab.class);
        final EnumSet<ImdbTitleTab> retries = EnumSet.noneOf(ImdbTitleTab.class);
        boolean disposed;
        boolean preloadBlocked;
        ViewTreeObserver.OnPreDrawListener drawListener;
        final Map<ImdbTitleTab, Request> requests = new LinkedHashMap<>();

        FilmPage(Fragment details, ViewGroup root, String id) {
            this.details = details;
            this.root = root;
            this.id = id;
        }

        void afterDraw() {
            if (drawn || waitingForDraw) return;
            waitingForDraw = true;
            drawListener = () -> {
                removeDrawListener();
                root.post(() -> {
                    if (disposed) return;
                    drawn = true;
                    Long created = VIEW_CREATED.get(details);
                    if (created != null) Log.i(ImdbTriviaPage.TAG, "film_ready id=" + id + " elapsedMs="
                            + (SystemClock.elapsedRealtime() - created));
                    maybePreload();
                });
                return true;
            };
            root.getViewTreeObserver().addOnPreDrawListener(drawListener);
            root.invalidate();
        }

        void removeDrawListener() {
            if (drawListener != null && root.getViewTreeObserver().isAlive()) {
                root.getViewTreeObserver().removeOnPreDrawListener(drawListener);
            }
            drawListener = null;
        }

        ImdbTitleTab nextPreload() {
            if (!started || !drawn || disposed || preloadBlocked || !root.isAttachedToWindow()) return null;
            ImdbTitleTab retry = null;
            for (ImdbTitleTab tab : PRELOAD_ORDER) {
                if (!tab.shown() || attempted.contains(tab) || cached(id, tab) != null
                        || partial(id, tab) != null) continue;
                if (!retries.contains(tab)) return tab;
                if (retry == null) retry = tab;
            }
            return retry;
        }

        void maybePreload() {
            // Reuse the existing single speculative WebView slot across the three tabs.
            if (!ACTIVE.isEmpty()) return;
            ImdbTitleTab tab = nextPreload();
            if (tab == null) return;
            attempted.add(tab);
            attach(this, tab).start(root, true);
        }

        @Override public void onStateChanged(LifecycleOwner owner, Lifecycle.Event event) {
            if (event == Lifecycle.Event.ON_START) {
                started = true;
                maybePreload();
            } else if (event == Lifecycle.Event.ON_STOP) {
                started = false;
                release();
            } else if (event == Lifecycle.Event.ON_DESTROY) {
                dispose();
            }
        }

        void release() {
            if (requests.isEmpty()) return;
            for (Request request : new ArrayList<>(requests.values())) request.remove(this);
            requests.clear();
            resumePreloads();
        }

        void dispose() {
            disposed = true;
            removeDrawListener();
            release();
            if (PAGES.get(details) == this) PAGES.remove(details);
            if (details.getView() == root) {
                details.getViewLifecycleOwner().getLifecycle().removeObserver(this);
            }
        }
    }

    private static void resumePreloads() {
        for (FilmPage owner : new ArrayList<>(PAGES.values())) {
            owner.root.post(owner::maybePreload);
        }
    }

    @FunctionalInterface
    interface Subscriber {
        void onResult(ImdbTriviaPage.Result result);
    }

    // Requests and page lifecycles run on the main thread. Tab views only subscribe to results.
    static Runnable subscribe(Fragment details, String id, ImdbTitleTab tab, Subscriber listener) {
        FilmPage owner = filmPage(details, id);
        if (owner == null) {
            listener.onResult(new ImdbTriviaPage.Result(id, "unavailable", Collections.emptyList()));
            return () -> {};
        }
        owner.attempted.add(tab);
        Request request = attach(owner, tab);
        request.listeners.put(listener, owner);
        ImdbTriviaPage.Result preview = request.preview == null ? partial(id, tab) : request.preview;
        if (preview != null) listener.onResult(preview);
        if (request.page == null) request.start(owner.root, false);
        else request.page.continueLoading();
        return () -> request.listeners.remove(listener);
    }

    private static Request attach(FilmPage owner, ImdbTitleTab tab) {
        String source = tab.source(owner.id);
        Request request = ACTIVE.get(source);
        if (request == null) {
            request = new Request(owner.id, tab);
            ACTIVE.put(source, request);
        }
        owner.requests.put(tab, request);
        request.owners.add(owner);
        return request;
    }

    private static final class Request implements ImdbTriviaPage.Listener {
        final String id;
        final ImdbTitleTab tab;
        final java.util.Set<FilmPage> owners = new java.util.LinkedHashSet<>();
        final Map<Subscriber, FilmPage> listeners = new LinkedHashMap<>();
        ImdbTriviaPage page;
        ImdbTriviaPage.Result preview;
        ViewGroup host;

        Request(String id, ImdbTitleTab tab) {
            this.id = id;
            this.tab = tab;
        }

        void start(ViewGroup host, boolean preload) {
            if (page != null) return;
            this.host = host;
            try {
                page = new ImdbTriviaPage(host, id, this, preload, tab);
                Log.i(ImdbTriviaPage.TAG, "webview_started id=" + id + " preload=" + preload
                        + (tab == ImdbTitleTab.TRIVIA ? "" : " tab=" + tab.key));
                page.start();
            } catch (RuntimeException error) {
                Log.w(ImdbTriviaPage.TAG, "Could not start Android WebView", error);
                if (page != null) page.close();
                done(new ImdbTriviaPage.Result(id, "webview_error", Collections.emptyList()));
            }
        }

        void remove(FilmPage owner) {
            owners.remove(owner);
            listeners.values().removeAll(Collections.singleton(owner));
            if (owners.isEmpty()) {
                cancel();
            } else if (page != null && host == owner.root) {
                host = owners.iterator().next().root;
                page.moveTo(host);
            }
        }

        void cancel() {
            if (page != null) {
                page.close();
                Log.i(ImdbTriviaPage.TAG, "webview_cancelled id=" + id);
            }
            detach();
        }

        void detach() {
            ACTIVE.remove(tab.source(id), this);
            for (FilmPage owner : owners) owner.requests.remove(tab, this);
            owners.clear();
            page = null;
            host = null;
        }

        @Override public void preview(ImdbTriviaPage.Result result) {
            preview = result;
            ArrayList<ImdbTriviaPage.Item> first = new ArrayList<>(result.items);
            if (tab == ImdbTitleTab.TRIVIA) {
                first.sort((a, b) -> Boolean.compare(a.spoiler, b.spoiler));
                if (first.size() > ImdbTriviaPage.PREVIEW_SIZE) {
                    first.subList(ImdbTriviaPage.PREVIEW_SIZE, first.size()).clear();
                }
            }
            PARTIAL.put(tab.source(id), new ImdbTriviaPage.Result(id, "loading", first));
            if (PARTIAL.size() > CACHE_SIZE) PARTIAL.remove(PARTIAL.keySet().iterator().next());
            for (Subscriber listener : new ArrayList<>(listeners.keySet())) listener.onResult(result);
            if (tab == ImdbTitleTab.TRIVIA && page != null && listeners.isEmpty()) {
                for (FilmPage owner : owners) {
                    if (owner.nextPreload() != null) {
                        page.releaseHeldPreview();
                        break;
                    }
                }
            }
        }

        @Override public void done(ImdbTriviaPage.Result result) {
            if (result.status.endsWith("http_403") || result.status.endsWith("http_429")) {
                for (FilmPage owner : owners) owner.preloadBlocked = true;
            } else if (tab != ImdbTitleTab.TRIVIA && page != null && page.isPreloadOnly()
                    && "timeout".equals(result.status) && result.items.isEmpty()) {
                // Give another tab its first turn before retrying a stalled background request.
                for (FilmPage owner : owners) {
                    if (owner.retries.add(tab)) owner.attempted.remove(tab);
                }
            }
            detach();
            remember(result, tab);
            for (Subscriber listener : new ArrayList<>(listeners.keySet())) listener.onResult(result);
            listeners.clear();
            resumePreloads();
        }
    }

    public static void clearCache() {
        CACHE.clear();
        PARTIAL.clear();
        for (Request request : new ArrayList<>(ACTIVE.values())) {
            request.listeners.clear();
            request.cancel();
        }
    }

    private static ImdbTriviaPage.Result partial(String id, ImdbTitleTab tab) {
        String source = tab.source(id);
        ImdbTriviaPage.Result result = PARTIAL.get(source);
        if (result != null && SystemClock.elapsedRealtime() - result.fetchedAt > PARTIAL_TTL_MS) {
            PARTIAL.remove(source);
            return null;
        }
        return result;
    }

    static ImdbTriviaPage.Result cached(String imdbId, ImdbTitleTab tab) {
        String source = tab.source(imdbId);
        ImdbTriviaPage.Result result = CACHE.get(source);
        if (result != null && SystemClock.elapsedRealtime() - result.fetchedAt > CACHE_TTL_MS) {
            CACHE.remove(source);
            return null;
        }
        return result;
    }

    private static void remember(ImdbTriviaPage.Result result, ImdbTitleTab tab) {
        if (!"observed".equals(result.status) && !"empty".equals(result.status)) return;
        String source = tab.source(result.imdbId);
        PARTIAL.remove(source);
        CACHE.put(source, result);
        if (CACHE.size() > CACHE_SIZE) CACHE.remove(CACHE.keySet().iterator().next());
    }
}
