/*
 * Modified by lavin33, 2026-12-04.
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-27.
 * Written by lavinhoque33, 2026-11-26.
 */
package app.morphe.extension.music.patches.downloads;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import app.morphe.extension.music.patches.downloads.DownloadsPageLogic.Layout;
import app.morphe.extension.music.patches.downloads.LibraryLandingLogic.BrowseFailure;
import app.morphe.extension.music.patches.downloads.LibraryLandingLogic.Target;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

/** Adds playable local copies to the plain offline Library using the app's native tab and adapter. */
@SuppressWarnings("unused")
public final class LibraryLanding {
    public interface Page {
        @Nullable
        byte[] rvxLandingCommand();

        void rvxLandingMarkNoCache();

        boolean rvxLandingTakeNoCache();
    }

    public interface Holder {
        byte[] rvxContentBytes();

        boolean rvxLandingNoCache();
    }

    public interface Adapter {
        List<?> rvxLandingContents();

        @Nullable
        byte[] rvxLandingRenderBytes(Object renderer);

        boolean rvxLandingReplace(int index, byte[] rendererBytes);

        void rvxLandingAppend(int index, byte[] rendererBytes);
    }

    public interface Host {
        boolean rvxLive();

        boolean rvxLandingSelected();

        boolean rvxLandingFromDisk();

        @Nullable
        Object rvxLandingModel();

        @Nullable
        Object rvxLandingAdapter();
    }

    public interface LocalSection {
        void rvxApplyLibrarySection(byte[] section);
    }

    public interface ErrorPanel {
        void rvxDismissLandingError();
    }

    public interface ChipHost extends Host {
        @Nullable ViewGroup rvxLandingHeaderContainer();

        @Nullable Object rvxLandingReadHeader(Object holder);

        @Nullable byte[] rvxLandingHeaderWire(Object holder);
        @Nullable byte[] rvxLandingObservedCommandWire(Object command);
        byte[] rvxLandingElementsWire(Object elements);
    }

    public interface ChipAdapter extends Adapter {
        void rvxLandingBindHeader(Object payload);
    }

    private static final LibraryLandingLogic.RowsCache cache = new LibraryLandingLogic.RowsCache();
    private static final LibraryLandingLogic.NativeHeaders headers = new LibraryLandingLogic.NativeHeaders();

    // The bind and publish hooks run on main. The native request/commit hook can also revoke from its own thread.
    private static final AtomicLong contentEpoch = new AtomicLong();
    private static final AtomicLong requestEpoch = new AtomicLong();
    private static long pageEpoch;
    private static WeakReference<ChipHost> libraryHost = new WeakReference<>(null);
    private static final LibraryLandingLogic.RowsCache songs = new LibraryLandingLogic.RowsCache();
    private static final LibraryLandingLogic.RowsCache playlists = new LibraryLandingLogic.RowsCache();
    private static WeakReference<Object> localFilter = new WeakReference<>(null);
    private static Layout localLayout = Layout.NONE;

    private record FilterWait(LibraryLandingLogic.RowsCache rows, int revision, Runnable apply) {}

    @Nullable private static FilterWait pendingFilter;
    private static WeakReference<Object> loadingAdapter = new WeakReference<>(null);
    private static WeakReference<ChipHost> reconnectHost = new WeakReference<>(null);
    private static WeakReference<Object> libraryAdapter = new WeakReference<>(null);
    @Nullable
    private static volatile LibraryLandingLogic.Ownership pending;

    private LibraryLanding() {}

    public static void homeSectionWrapped() {
        Logger.printDebug(() -> "LibraryLanding: wrapped raw offline Home section");
    }

    /** Readiness for markers, not an acknowledgement of a Downloads response. */
    static boolean hasBuilt() {
        return cache.rowsFor(DownloadsPage.copiesGeneration()) != null;
    }

    /** A newer page bind revokes the previous lease even if the app reuses the model and adapter objects. */
    public static void pageStarted() {
        if (!Utils.isCurrentlyOnMainThread()) return;
        pageEpoch++;
        pendingFilter = null;
        libraryHost.clear();
        libraryAdapter.clear();
        loadingAdapter.clear();
        localFilter.clear();
        pending = null;
    }

    /** A native request or content commit on the owned adapter supersedes an outstanding Library shelf. */
    public static void adapterChanging(Object adapter) {
        if (ownsPendingAdapter(adapter)) contentEpoch.incrementAndGet();
    }

    public static void reloadRequested(Object adapter) {
        if (!(adapter instanceof Adapter)) return;
        ChipHost host = libraryHost.get();
        if (Utils.isCurrentlyOnMainThread() && host instanceof ErrorPanel && host.rvxLandingAdapter() == adapter) {
            localFilter.clear();
            pendingFilter = null;
            if (streamModeOffline()) prepareSongs();
        }
        requestEpoch.incrementAndGet();
        adapterChanging(adapter);
    }

    /** Failed online continuations do not run the ordinary native section commit hook. */
    public static void reloadObserved(Object host, @Nullable String token, @Nullable Object nativeCommand) {
        if (!Utils.isCurrentlyOnMainThread() || !(host instanceof ChipHost owner)) return;
        Layout layout = DownloadsPageLogic.layoutOf(token);
        if (layout != Layout.NONE && streamModeEnabled()) {
            rememberLibrary(owner);
            if (layout == Layout.SONGS && owner.rvxLandingAdapter() == loadingAdapter.get()) {
                localFilter = new WeakReference<>(owner.rvxLandingAdapter());
                localLayout = layout;
            }
            buildRows(DownloadsPage.copiesGeneration());
        } else if (pendingFilter == null && !DownloadsPageLogic.isLibraryToken(token) && streamModeOffline()
                && owner == libraryHost.get() && owner.rvxLandingAdapter() instanceof LocalSection adapter) {
            // Elements may not have laid out the new chip selection when the continuation fails.
            ViewGroup chips = owner.rvxLandingHeaderContainer();
            if (chips != null) {
                Runnable apply = filterCommit(owner, chips, adapter, token);
                chips.postOnAnimation(() -> chips.post(apply));
            }
        }
        Logger.printDebug(() -> {
            var chipHost = (ChipHost) host;
            byte[] command = nativeCommand == null ? null : chipHost.rvxLandingObservedCommandWire(nativeCommand);
            Object plain = Utils.isCurrentlyOnMainThread() ? headers.plainPayload(host) : null;
            byte[] elements = plain == null ? null : chipHost.rvxLandingElementsWire(plain);
            return "LibraryLanding: reload-origin host=" + System.identityHashCode(host)
                    + " downloads-layout=" + DownloadsPageLogic.layoutOf(token)
                    + " target=" + LibraryLandingLogic.commandTarget(command)
                    + " command-wire=" + LibraryLandingLogic.wireShape(command)
                    + " reload-wire=" + LibraryLandingLogic.reloadShape(command, elements);
        });
    }

    private static void rememberLibrary(ChipHost owner) {
        libraryHost = new WeakReference<>(owner);
        libraryAdapter = new WeakReference<>(owner.rvxLandingAdapter());
    }

    static boolean hasSongRows() {
        return songs.rowsFor(DownloadsPage.copiesGeneration()) != null;
    }

    static void networkChanged(boolean online) {
        ChipHost host = libraryHost.get();
        if (host == null || !host.rvxLive()) return;
        if (!online) {
            if (streamModeOffline()) prepareSongs();
        } else if (localFilter.get() != null && localFilter.get() == host.rvxLandingAdapter()
                && host instanceof DownloadsPage.PageHost page) {
            localFilter.clear();
            // Refresh repeats the last successful continuation, which may be the unfiltered Library.
            // Reopen the landing and reselect the filter on the new connected header instead.
            DownloadsPage.plainLibraryShown();
            if (localLayout != Layout.NONE) reconnectHost = new WeakReference<>(host);
            if (!OfflineReplay.dispatchCommand(OfflineLibraryLogic.browseCommand("FEmusic_library_landing"))) {
                reconnectHost.clear();
                page.rvxRefreshPage();
            }
        }
    }

    private static void restoreFilter(ChipHost host, Adapter adapter, Layout filter) {
        ViewGroup chips = host.rvxLandingHeaderContainer();
        int id = ResourceUtils.getStringIdentifier(filter == Layout.PLAYLISTS
                ? "library_playlists_shelf_title" : "library_songs_shelf_title");
        if (chips == null || id == 0) return;
        String title = chips.getResources().getString(id);
        long request = requestEpoch.get();
        long page = pageEpoch;
        var observer = chips.getViewTreeObserver();
        observer.addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            @Override public void onGlobalLayout() {
                boolean current = request == requestEpoch.get() && page == pageEpoch && host.rvxLive()
                        && host.rvxLandingAdapter() == adapter && PlaybackConnectivity.reachable();
                var selection = new ChipSelection();
                if (current) selection.collect(chips, title);
                // Loading chips can still occupy the header when the native tab is first attached.
                if (current && selection.buttons <= 3 && !selection.clearIcon && chips.isAttachedToWindow()) return;
                if (observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
                View button = selection.filterButton;
                if (current && !selection.clearIcon && button != null) {
                    button.post(() -> {
                        if (page == pageEpoch && request == requestEpoch.get() && button.isShown()
                                && host.rvxLive() && host.rvxLandingAdapter() == adapter
                                && PlaybackConnectivity.reachable()) {
                            debug(filter == Layout.PLAYLISTS ? "reselect-online-playlists" : "reselect-online-songs",
                                    host, adapter);
                            button.performClick();
                        }
                    });
                }
            }
        });
    }

    private static void prepareSongs() {
        int revision = DownloadsPage.copiesGeneration();
        if (!songs.startBuild(revision)) return;
        Utils.runOnBackgroundThread(() -> {
            try {
                OfflineCopyStore.loadPlaybackData();
                songRows(revision);
            } catch (Exception ex) {
                songs.failed(revision);
                filterFinished(songs, revision, false);
                Logger.printException(() -> "LibraryLanding: cannot prepare Songs", ex);
            }
        });
    }

    static List<byte[]> songRows(int revision) {
        byte[] shelf = songs.rowsFor(revision);
        if (shelf == null) {
            var items = DownloadsPage.songSections().items();
            shelf = items.isEmpty() ? LibraryLandingLogic.NO_ROWS : items.get(0);
            filterFinished(songs, revision, songs.publish(revision, DownloadsPage.copiesGeneration(), shelf));
        }
        return shelf.length == 0 ? List.of() : List.of(shelf);
    }

    private static Runnable filterCommit(ChipHost host, ViewGroup chips, LocalSection adapter, String token) {
        long request = requestEpoch.get();
        long page = pageEpoch;
        return () -> {
            if (request != requestEpoch.get() || page != pageEpoch || host != libraryHost.get()
                    || chips != host.rvxLandingHeaderContainer()) return;
            byte[] section = disconnectedSection(adapter, token);
            if (section != null) adapter.rvxApplyLibrarySection(section);
        };
    }

    private static void filterFinished(LibraryLandingLogic.RowsCache source, int revision, boolean published) {
        Utils.runOnMainThread(() -> {
            FilterWait waiting = pendingFilter;
            if (waiting == null || waiting.rows() != source || waiting.revision() != revision) return;
            pendingFilter = null;
            if (published || revision != DownloadsPage.copiesGeneration()) waiting.apply().run();
        });
    }

    private static final class ChipSelection {
        int buttons;
        boolean clearIcon;
        @Nullable CharSequence action;

        @Nullable View filterButton;

        void collect(View child, String title) {
            if (child.getVisibility() != View.VISIBLE) return;
            if (child instanceof ImageView && buttons == 1) clearIcon = true;
            if (child.isClickable()) {
                CharSequence description = child.getContentDescription();
                if (description == null) {
                    var node = child.createAccessibilityNodeInfo();
                    if (node != null) {
                        description = node.getContentDescription();
                        node.recycle();
                    }
                }
                if (description != null && description.length() != 0) {
                    buttons++;
                    if (buttons == 2) action = description;
                    if (LibraryLandingLogic.matchesLabel(description, title)) filterButton = child;
                }
            }
            if (child instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), title);
            }
        }

        Layout selectedFilter(ViewGroup chips) {
            String songs = label(chips, "library_songs_shelf_title");
            collect(chips, songs);
            Logger.printDebug(() -> "LibraryLanding: chip actions=" + buttons + " clear=" + clearIcon);
            return LibraryLandingLogic.selectedFilter(buttons, clearIcon, action, songs,
                    label(chips, "library_playlists_shelf_title"));
        }

        private static String label(ViewGroup chips, String name) {
            int id = ResourceUtils.getStringIdentifier(name);
            return id == 0 ? "" : chips.getResources().getString(id);
        }
    }

    /** Recover the selected local filter, or the plain Library after clearing a filter. */
    @Nullable
    public static byte[] disconnectedSection(Object adapter, String token) {
        if (!Utils.isCurrentlyOnMainThread()) return null;
        ChipHost host = libraryHost.get();
        // A Library entered via the native loading chips can retain a parameterized Downloads model even
        // after X. Require its actual live adapter, proven by a Library bind or a local Downloads response.
        if (!(host instanceof ErrorPanel panel) || !host.rvxLive() || host.rvxLandingAdapter() != adapter
                || libraryAdapter.get() != adapter || DownloadsPageLogic.isLibraryToken(token)
                || !streamModeOffline()) return null;
        ViewGroup chips = host.rvxLandingHeaderContainer();
        if (chips == null || chips.getChildCount() == 0) return null;
        var selection = new ChipSelection();
        Layout filter = selection.selectedFilter(chips);
        // Back from a playlist can rebuild the adapter. Check the live unfiltered header, not the adapter
        // that last rendered Downloads. A selected or partially constructed header must stay native.
        if (filter == Layout.NONE && (!LibraryLandingLogic.plainHeader(selection.buttons, selection.clearIcon)
                || host.rvxLandingSelected() || selected(chips))) return null;

        var source = switch (filter) {
            case SONGS -> songs;
            case PLAYLISTS -> playlists;
            default -> cache;
        };
        int revision = DownloadsPage.copiesGeneration();
        byte[] rows = source.rowsFor(revision);
        if (rows == null && adapter instanceof LocalSection local) {
            pendingFilter = new FilterWait(source, revision, filterCommit(host, chips, local, token));
            if (filter == Layout.SONGS) prepareSongs();
            else if (filter == Layout.PLAYLISTS) buildPlaylistRows(revision);
            else buildRows(revision);
        }
        if (rows == null || rows.length == 0) return null;
        byte[] section = DownloadsPageLogic.merge(LibraryLandingLogic.NO_ROWS, List.of(rows));
        if (section == null) return null;
        pendingFilter = null;
        localFilter = new WeakReference<>(adapter);
        localLayout = filter;
        if (filter != Layout.NONE) buildRows(revision);
        panel.rvxDismissLandingError();
        DownloadsPage.plainLibraryShown();
        debug(switch (filter) {
            case SONGS -> "local-songs";
            case PLAYLISTS -> "local-playlists";
            default -> "local-reload";
        }, host, adapter);
        return section;
    }

    private static boolean selected(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            var view = group.getChildAt(i);
            if (view.isSelected() || view.isActivated() || view instanceof ViewGroup child && selected(child)) {
                return true;
            }
        }
        return false;
    }

    private static boolean ownsPendingAdapter(Object adapter) {
        LibraryLandingLogic.Ownership waiting = pending;
        return waiting != null && waiting.adapter() == adapter;
    }

    /** A hidden or destroyed Library view can no longer publish. */
    public static void hostChanging(Object host) {
        requestEpoch.incrementAndGet();
        if (host == libraryHost.get()) pendingFilter = null;
        LibraryLandingLogic.Ownership waiting = pending;
        if (waiting != null && waiting.host() == host) contentEpoch.incrementAndGet();
    }

    public static void modelChanging(Object owner, Object next) {
        if (owner instanceof Host host && host.rvxLandingModel() != next) hostChanging(owner);
    }

    public static void hostHidden(Object host, boolean hidden) {
        if (hidden) {
            if (reconnectHost.get() == host) reconnectHost.clear();
            hostChanging(host);
        }
    }

    /** The native no-cache chip bar normally only contains Downloads and Device files. */
    @Nullable
    public static byte[] loadingSongs(byte[] row) {
        if (!streamModeOffline()) return null;
        int label = ResourceUtils.getStringIdentifier("library_songs_shelf_title");
        if (label == 0) return null;
        return LibraryLandingLogic.loadingSongs(row, Utils.getContext().getString(label));
    }

    public static void loadingHeaderStarted(Object owner) {
        if (!Utils.isCurrentlyOnMainThread() || !(owner instanceof ChipHost host)) return;
        var container = host.rvxLandingHeaderContainer();
        if (container != null) headers.expectLoading(host, container);
    }

    public static int loadingHeaderChildCount(Object container, int childCount) {
        if (childCount == 0 || !Utils.isCurrentlyOnMainThread() || !canKeepLoadingChips()) return childCount;
        Object owner = headers.loadingOwner(container);
        // Let stock build its unselected payload even if the old filter still occupies the chip container.
        return owner != null && headers.forFallback(owner, true, true) == null ? 0 : childCount;
    }

    public static boolean loadingHeaderBuilt(Object container, Object payload) {
        if (!Utils.isCurrentlyOnMainThread() || !(container instanceof ViewGroup view)
                || !(headers.loadingOwner(container) instanceof ChipHost host)) {
            return true;
        }
        if (host.rvxLandingHeaderContainer() == container) headers.rememberLoading(host, payload);
        if (!canKeepLoadingChips()) return true;

        // A warm stock header or another filter may have bound while the local Elements asset loaded.
        return host.rvxLive() && host.rvxLandingHeaderContainer() == view && view.getChildCount() == 0
                && !host.rvxLandingSelected() && host.rvxLandingModel() instanceof Page page
                && LibraryLandingLogic.isPlainCommand(page.rvxLandingCommand());
    }

    private static boolean canKeepLoadingChips() {
        if (!streamModeOffline()) return false;
        var registry = DownloadedMarkers.loadedRegistry();
        return hasOfflineRows() || registry != null && registry.hasTracks();
    }

    public static void freshContentAccepted(Object owner, Object renderer, Object holder) {
        contentAccepted(owner, renderer, holder, Bind.FRESH);
    }

    public static void savedContentAccepted(Object owner, Object renderer) {
        contentAccepted(owner, renderer, null, Bind.SAVED);
    }

    /** Stock applied a RELOAD to the existing adapter without running the fragment's fresh binder. */
    public static void reloadContentAccepted(Object renderer, Object holder) {
        if (!Utils.isCurrentlyOnMainThread() || !(headers.plainAdapterOwner(renderer) instanceof ChipHost host)
                || !host.rvxLive() || host.rvxLandingAdapter() != renderer) return;
        Logger.printDebug(() -> {
            var container = host.rvxLandingHeaderContainer();
            int childCount = container == null ? -1 : container.getChildCount();
            Object payload = host.rvxLandingReadHeader(holder);
            boolean matches = headers.matchesRetainedPlain(host, payload, true);
            return "LibraryLanding: reload-header-shape host=" + System.identityHashCode(host)
                    + " adapter=" + System.identityHashCode(renderer) + " chips=" + childCount
                    + " elements=" + (payload != null) + " equals-fresh=" + matches
                    + " wire=" + LibraryLandingLogic.wireShape(host.rvxLandingHeaderWire(holder));
        });
        contentAccepted(host, renderer, holder, Bind.RELOAD);
    }

    private enum Bind { FRESH, SAVED, RELOAD }

    private static void contentAccepted(Object owner, Object renderer, @Nullable Object holder, Bind source) {
        if (!Utils.isCurrentlyOnMainThread()) return;
        long accepted = contentEpoch.incrementAndGet();
        pending = null;
        try {
            boolean saved = source == Bind.SAVED;
            if (source != Bind.RELOAD) debug(saved ? "saved" : "fresh", owner, renderer);
            if (!(owner instanceof Host host) || !(renderer instanceof Adapter adapter)
                    || !(host.rvxLandingModel() instanceof Page page) || host.rvxLandingAdapter() != adapter) {
                debug("no-owner", owner, renderer);
                return;
            }
            boolean nativeNoCache = source == Bind.FRESH && holder instanceof Holder stock
                    && stock.rvxLandingNoCache() && page.rvxLandingTakeNoCache();
            boolean diskCache = source == Bind.FRESH && host.rvxLandingFromDisk();
            boolean offline = bindEligible(nativeNoCache, diskCache);
            boolean canRememberHeader = source == Bind.FRESH && holder != null && host instanceof ChipHost;
            if ((!offline && !canRememberHeader) || host.rvxLandingSelected()) return;
            Target target = LibraryLandingLogic.commandTarget(page.rvxLandingCommand());
            if (target == Target.OTHER) return;
            if (host instanceof ChipHost chips && source != Bind.RELOAD) {
                rememberLibrary(chips);
                if (nativeNoCache) {
                    loadingAdapter = new WeakReference<>(adapter);
                    localFilter = new WeakReference<>(adapter);
                    localLayout = Layout.NONE;
                }
                if (reconnectHost.get() == chips && source == Bind.FRESH && !offline) {
                    reconnectHost.clear();
                    restoreFilter(chips, adapter, localLayout);
                }
                if (streamModeOffline()) prepareSongs();
            }
            if (canRememberHeader) {
                Object stockHeader = ((ChipHost) host).rvxLandingReadHeader(holder);
                if (stockHeader != null) {
                    headers.rememberPlainResponse(host, stockHeader);
                    headers.rememberPlainAdapter(host, adapter);
                    Logger.printDebug(() -> "LibraryLanding: fresh-header-shape host=" + System.identityHashCode(host)
                            + " wire=" + LibraryLandingLogic.wireShape(((ChipHost) host).rvxLandingHeaderWire(holder)));
                }
            }
            if (!offline) return;
            // The accepted section must prove its own header; a continuation token or visible chips alone cannot.
            if (source == Bind.RELOAD) {
                var chipHost = (ChipHost) host;
                var container = chipHost.rvxLandingHeaderContainer();
                int childCount = container == null ? -1 : container.getChildCount();
                Object payload = chipHost.rvxLandingReadHeader(holder);
                if (!headers.matchesRetainedPlain(host, payload, childCount > 0)) return;
            }

            List<?> contents = adapter.rvxLandingContents();
            int size = contents.size();
            if (saved && size > 2) return;
            Object first = size == 0 ? null : contents.get(0);
            Object last = size < 2 ? null : contents.get(size - 1);
            byte[] messageBytes = first == null || size > 2 ? null : adapter.rvxLandingRenderBytes(first);
            // A retained adapter can already own our appended row after a repeat commit, even with many native rows.
            byte[] lastBytes = last == null ? null : adapter.rvxLandingRenderBytes(last);
            if (LibraryLandingLogic.alreadyPublished(messageBytes, lastBytes)) return;
            boolean empty = messageBytes != null && (size == 1
                    ? LibraryLandingLogic.isEmptyRenderer(messageBytes)
                    : LibraryLandingLogic.isEmptyPair(messageBytes, lastBytes));
            boolean placeholder = empty && (saved || holder instanceof Holder stock
                    && LibraryLandingLogic.hasPlaceholder(stock.rvxContentBytes()));
            // A restored Elements adapter can contain a selected filter even while its model is the Library.
            // Preserve it unless this is the stock placeholder; a fresh bind is tied to the actual browse response.
            if (saved && !placeholder) return;

            PlaybackConnectivity.start();
            int revision = DownloadsPage.copiesGeneration();
            var waiting = new LibraryLandingLogic.Ownership(host, page, adapter, first, last, size, placeholder,
                    pageEpoch, accepted, PlaybackConnectivity.reconnectEpoch(), revision, nativeNoCache, diskCache);
            pending = waiting;
            debug(placeholder ? "accepted-empty" : "accepted-stock-content", host, adapter);
            if (source == Bind.RELOAD) debugBind("accepted-retained-plain", host, page, adapter);
            if (source == Bind.FRESH && target == Target.ELEMENTS_PLAIN) {
                debugBind("accepted-elements-plain", host, page, adapter);
            }
            if (nativeNoCache) debugBind("native-no-cache-bind", host, page, adapter);
            else if (diskCache) debugBind("native-disk-cache-bind", host, page, adapter);
            byte[] rows = cache.rowsFor(revision);
            if (rows == null) {
                buildRows(revision);
            } else {
                // The native binder still has to finish its tab and layout parcel bookkeeping.
                Utils.runOnMainThread(() -> publish(waiting, rows));
            }
        } catch (Exception ex) {
            debug("accept-error", owner, renderer);
        }
    }

    static boolean streamModeOffline() {
        return streamModeEnabled() && !PlaybackConnectivity.osReachable();
    }

    private static boolean bindEligible(boolean nativeNoCache, boolean diskCache) {
        return streamModeEnabled() && LibraryLandingLogic.bindOffline(nativeNoCache, diskCache,
                PlaybackConnectivity.osReachable(), PlaybackConnectivity.upstreamDead());
    }

    private static boolean streamModeEnabled() {
        return OfflineReplay.enabled() && DownloadsPageLogic.mergesStreamCopies(Settings.DOWNLOAD_METHOD.get());
    }

    /** Native persistent browse only calls this after its own cache missed. */
    public static boolean canOpenWithoutCache(Object model, Throwable failure) {
        try {
            if (Utils.isCurrentlyOnMainThread() || !streamModeEnabled() || !(model instanceof Page page)
                    || !LibraryLandingLogic.isPlainCommand(page.rvxLandingCommand())) {
                return false;
            }
            BrowseFailure reason = nativeBrowseFailure(failure);
            if (reason == BrowseFailure.NONE) return false;
            long request = requestEpoch.get();
            if (!prepareOfflineRows(failure) || request != requestEpoch.get()) return false;
            // The stock single-tab envelope accepts an empty section. Insert the shelf only after that
            // adapter binds, so a late native response cannot paint rows into a different chip or session.
            page.rvxLandingMarkNoCache();
            Logger.printDebug(() -> "LibraryLanding: native-no-cache-section reason=" + reason
                    + " model=" + System.identityHashCode(model));
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "LibraryLanding: no-cache section unavailable", ex);
            return false;
        }
    }

    private static BrowseFailure nativeBrowseFailure(Throwable failure) {
        return LibraryLandingLogic.browseFailure(PlaybackConnectivity.osReachable(),
                PlaybackConnectivity.upstreamDead(), failure, Thread.currentThread().isInterrupted());
    }

    static boolean prepareOfflineRows() {
        return prepareOfflineRows(null);
    }

    private static boolean prepareOfflineRows(@Nullable Throwable failure) {
        if (Utils.isCurrentlyOnMainThread() || !canPrepareRows(failure)) return false;
        PlaybackConnectivity.start();
        long epoch = PlaybackConnectivity.reconnectEpoch();
        int revision = DownloadsPage.copiesGeneration();
        byte[] rows = cache.rowsFor(revision);
        if (rows == null && cache.startBuild(revision)) rows = loadRows(revision, Layout.ALL, cache);
        return rows != null && rows.length != 0 && revision == DownloadsPage.copiesGeneration()
                && epoch == PlaybackConnectivity.reconnectEpoch() && canPrepareRows(failure);
    }

    private static boolean canPrepareRows(@Nullable Throwable failure) {
        return failure == null ? streamModeOffline()
                : streamModeEnabled() && nativeBrowseFailure(failure) != BrowseFailure.NONE;
    }

    static boolean offlineRowsReady() {
        return streamModeOffline() && hasOfflineRows();
    }

    private static boolean hasOfflineRows() {
        byte[] rows = cache.rowsFor(DownloadsPage.copiesGeneration());
        return rows != null && rows.length != 0;
    }

    private static void buildPlaylistRows(int revision) {
        if (!playlists.startBuild(revision)) return;
        Utils.runOnBackgroundThread(() -> loadRows(revision, Layout.PLAYLISTS, playlists));
    }

    private static void buildRows(int revision) {
        if (!cache.startBuild(revision)) return;
        Utils.runOnBackgroundThread(() -> {
            byte[] rows = loadRows(revision, Layout.ALL, cache);
            Utils.runOnMainThread(() -> finishBuild(revision, rows));
        });
    }

    @Nullable
    private static byte[] loadRows(int revision, Layout layout, LibraryLandingLogic.RowsCache source) {
        try {
            OfflineCopyStore.loadPlaybackData();
            var sections = DownloadsPage.sectionsOf(layout, false);
            byte[] rows = sections.playable() ? LibraryLandingLogic.shelfItem(sections.items())
                    : LibraryLandingLogic.NO_ROWS;
            if (layout == Layout.ALL && rows != null && rows.length != 0) rows = LibraryLandingLogic.markShelf(rows);
            if (rows != null && source.publish(revision, DownloadsPage.copiesGeneration(), rows)) {
                filterFinished(source, revision, true);
                return rows;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "LibraryLanding: cannot build offline rows", ex);
        }
        source.failed(revision);
        filterFinished(source, revision, false);
        return null;
    }

    private static void finishBuild(int revision, @Nullable byte[] rows) {
        LibraryLandingLogic.Ownership waiting = pending;
        if (waiting == null || waiting.revision() != revision) return;
        if (rows == null) debug("build-rejected", waiting.host(), waiting.adapter());
        publish(waiting, rows);
    }

    private static void publish(LibraryLandingLogic.Ownership waiting, @Nullable byte[] rows) {
        if (pending != waiting) return;
        Host host = (Host) waiting.host();
        Adapter adapter = (Adapter) waiting.adapter();
        try {
            boolean offline = bindEligible(waiting.nativeNoCache(), waiting.diskCache());
            if (!host.rvxLive() || !offline || host.rvxLandingSelected()) {
                debug("no-longer-eligible", host, adapter);
                return;
            }
            List<?> contents = adapter.rvxLandingContents();
            int count = waiting.count();
            Object model = host.rvxLandingModel();
            if (contents.size() != count || !waiting.stillOwns(host, model, host.rvxLandingAdapter(),
                    count == 0 ? null : contents.get(0), count < 2 ? null : contents.get(count - 1),
                    pageEpoch, contentEpoch.get(),
                    PlaybackConnectivity.reconnectEpoch(), DownloadsPage.copiesGeneration())
                    || !LibraryLandingLogic.isPlainCommand(((Page) model).rvxLandingCommand())) {
                debug("lease-rejected", host, adapter);
                return;
            }
            if (rows == null || rows.length == 0) return;
            if (waiting.placeholder()) {
                boolean replaced = adapter.rvxLandingReplace(0, rows) && contents.get(0) != waiting.content();
                debug(replaced ? "replaced" : "native-rejected", host, adapter);
            } else {
                adapter.rvxLandingAppend(count, rows);
                debug(contents.size() == count + 1 ? "appended" : "native-rejected", host, adapter);
            }
            if (waiting.nativeNoCache() && host instanceof ChipHost chipHost && adapter instanceof ChipAdapter chips) {
                ViewGroup container = chipHost.rvxLandingHeaderContainer();
                var header = headers.forFallback(host, true, container != null && container.getChildCount() == 0);
                if (header != null) {
                    chips.rvxLandingBindHeader(header.payload());
                    if (container.getChildCount() > 0) {
                        debug(header.fromPlainResponse()
                                        ? "restored-chip-header-plain" : "restored-chip-header-loading",
                                host, adapter);
                    }
                }
            }
        } catch (Exception ex) {
            debug("publish-error", host, adapter);
        } finally {
            if (pending == waiting) pending = null;
        }
    }


    private static void debugBind(String branch, Host host, Page page, Adapter adapter) {
        Logger.printDebug(() -> "LibraryLanding: " + branch + " host=" + System.identityHashCode(host)
                + " model=" + System.identityHashCode(page) + " adapter=" + System.identityHashCode(adapter));
    }

    private static void debug(String branch, Object host, Object adapter) {
        Logger.printDebug(() -> "LibraryLanding: " + branch + " host=" + System.identityHashCode(host)
                + " adapter=" + System.identityHashCode(adapter));
    }
}
