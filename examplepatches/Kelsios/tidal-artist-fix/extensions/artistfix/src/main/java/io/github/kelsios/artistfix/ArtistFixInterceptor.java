package io.github.kelsios.artistfix;

import android.content.Context;
import android.telephony.TelephonyManager;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import okhttp3.Headers;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Corrects TIDAL's artist screen. All other traffic passes straight through, and any problem falls
 * back to TIDAL's own page.
 *
 * <p>Opening a page costs nothing extra: it is TIDAL's normal call, corrected with what is already
 * known. An artist that was never checked is checked right after the page has loaded, and the page
 * then refreshes itself if something changes. {@link ArtistScout} checks followed artists in advance.
 *
 * <p>Sits in front of the cache interceptor, so cached pages are corrected too.
 *
 * <p>Only uses OkHttp methods that the existing cache interceptor or OkHttp's own core
 * (BridgeInterceptor, RetryAndFollowUpInterceptor) call, because others may have been removed from
 * TIDAL's shrunk build. {@code Throwable} is caught for the same reason.
 */
public final class ArtistFixInterceptor implements Interceptor {

    private static final String TAG = "TidalArtistFix";
    private static final int LOG_LINE = 1500;
    /** Lets the page itself load first. */
    private static final long CHECK_DELAY_MS = 350L;
    private static final long RETRY_CHECK_MS = 10L * 60_000L;
    /** How long a search may wait for a quick look at its artists, and for how many names and profiles each. */
    private static final long GLANCE_MS = 1500L;
    private static final int MOST_GLANCES = 2;
    private static final int MOST_PROFILES = 10;
    private static final int MOST_VISITS = 12;
    /** Nobody types any further then. */
    private static final long TYPED_MS = 1200L;
    /** By then the app shows what it was sent. */
    private static final long SHOWN_AFTER_MS = 1500L;
    /** When an artist is opened again after this time, TIDAL is asked whether there is anything new. */
    private static final long LOOK_MS = 2L * 60L * 60_000L;

    /** Marks what is planned as a look and not as a check. */
    private static final String LOOK = "look ";

    private static final ArtistFixInterceptor INSTANCE = new ArtistFixInterceptor();

    private final AppleCalls apple = new AppleCalls();
    private final TidalCalls tidal = new TidalCalls();
    private final ArtistSearch search = new ArtistSearch();
    private final ArtistParts parts = new ArtistParts();
    /** Lists that look like credits by their address but are something else. */
    private final Set<String> otherLists = Collections.synchronizedSet(new HashSet<String>());
    /** By the list behind the screen. */
    private final Map<String, Visit> visits = Collections.synchronizedMap(new LinkedHashMap<String, Visit>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Visit> eldest) {
            return size() > MOST_VISITS;
        }
    });
    /** Credits of other profiles, for when the screen is opened again. */
    private final RecentAnswers creditLists = new RecentAnswers(1024 * 1024);
    /** Two at a time, so an artist that needs long does not hold up the next one. */
    private final ThreadPoolExecutor checks;
    private final Set<String> running = Collections.synchronizedSet(new HashSet<String>());
    private final Set<String> runningAhead = Collections.synchronizedSet(new HashSet<String>());
    /** For checks in advance. They mostly wait, for each other and for Apple. */
    private final ThreadPoolExecutor aheadChecks;
    /** Opened artists whose check has been started or will be in a moment. */
    private final Set<String> planned = Collections.synchronizedSet(new HashSet<String>());
    private final Map<String, Long> failedChecks = new ConcurrentHashMap<>();
    /** Quick looks for a search, by name. */
    private final Map<String, Future<?>> glances = new ConcurrentHashMap<>();
    private final ThreadPoolExecutor quick;
    /** One at a time for the artist the user is searching for, so it does not hold up one that is opened. */
    private final ThreadPoolExecutor searchedChecks;
    private final Set<String> searchedFor = Collections.synchronizedSet(new HashSet<String>());
    private volatile String typed = "";
    /** Names of artists whose first check is not finished yet. */
    private final Map<String, String> names = new ConcurrentHashMap<>();
    /** Layouts already described in the log. */
    private final Set<String> described = Collections.synchronizedSet(new HashSet<String>());
    private volatile Context context;
    private volatile ArtistBook book;
    private volatile ArtistLibrary library;
    private volatile ArtistScout scout;
    private volatile File dir;
    /** The artist page opened last. */
    private volatile String lastPage = "";
    /** The ID that page was opened with. Another one when the artist has several profiles. */
    private volatile String lastRoute = "";
    /** The artist whose page or list was loaded last, and when. */
    private volatile String lastLoaded = "";
    private volatile long lastLoadedAtMs;

    private ArtistFixInterceptor() {
        checks = pool(2, android.os.Process.THREAD_PRIORITY_DEFAULT);
        aheadChecks = pool(ArtistScout.GROUP, android.os.Process.THREAD_PRIORITY_BACKGROUND);
        quick = pool(MOST_GLANCES, android.os.Process.THREAD_PRIORITY_DEFAULT);
        searchedChecks = pool(1, android.os.Process.THREAD_PRIORITY_DEFAULT);
    }

    private static ThreadPoolExecutor pool(int size, int priority) {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                size, size, 20, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), r -> {
            Thread t = new Thread(() -> {
                android.os.Process.setThreadPriority(priority);
                r.run();
            }, "TidalArtistFix-Check");
            t.setDaemon(true);
            return t;
        });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    public static void onAppCreate(Context context) {
        if (context != null) {
            File dir = new File(context.getFilesDir(), "tidal-artist-fix");
            OldVersion.takeOver(context, dir);
            INSTANCE.context = context;
            INSTANCE.dir = dir;
            INSTANCE.library = new ArtistLibrary(new File(dir, "library.json"));
            INSTANCE.book = new ArtistBook(new File(dir, "artists"));
            INSTANCE.checks.execute(() -> {
                INSTANCE.book.load();
                INSTANCE.library.load();
                removeOldFiles(dir);
                INSTANCE.book.forgetOld(INSTANCE.library.artists(), System.currentTimeMillis());
            });
            ArtistScreen.onAppCreate(context);
            INSTANCE.scout = new ArtistScout(context, INSTANCE);
            INSTANCE.scout.start();
            Log.i(TAG, Trace.isOn() ? "Started" : "Started. The detailed log is off, see Settings, Artist Fix.");
        }
    }

    /** Results of the first versions, which worked with fixed rules. */
    private static void removeOldFiles(File dir) {
        File[] files = dir.listFiles((d, name) -> name.matches("artist[0-9]*-.*"));
        if (files != null) {
            for (File file : files) {
                file.delete();
            }
        }
    }

    /** Null when the patch is not installed. */
    public static ArtistBook book() {
        return INSTANCE.book;
    }

    /** Null when the patch is not installed. */
    public static ArtistLibrary library() {
        return INSTANCE.library;
    }

    /** How many of the followed artists have been checked so far. */
    public static int checkedFollowed() {
        return ArtistScout.checked(INSTANCE.library.artists());
    }

    /** The switch in the settings. */
    public static boolean isEnabled() {
        return Prefs.isOn(Prefs.ENABLED);
    }

    /** After a change in the settings: brings the artist page behind them up to date. */
    public static void refreshOpenPage() {
        if (!INSTANCE.lastPage.isEmpty()) {
            ArtistScreen.refresh(INSTANCE.lastPage, outcome -> {
            });
        }
        refreshDots();
    }

    /** After a change in the settings. */
    public static void refreshDots() {
        ArtistDot.updateAll(INSTANCE.lastPage);
    }

    /** What the dot says about an artist, or null when there is nothing to say. */
    static ArtistDot.State stateOf(String artistId) {
        ArtistBook.Entry entry = INSTANCE.book.entry(artistId);
        // A routine check of a page that is fine as it is does not need to be shown.
        if ((entry == null || !entry.complete || entry.atMs == 0L) && isBeingChecked(artistId)) {
            return ArtistDot.State.CHECKING;
        }
        // Another profile takes the place of this one as soon as it has everything.
        String home = homeOf(artistId);
        if (!home.equals(artistId) && isBeingChecked(home)) {
            return ArtistDot.State.CHECKING;
        }
        if (entry == null) {
            return INSTANCE.failedChecks.containsKey(artistId) ? ArtistDot.State.FAILED : null;
        }
        switch (entry.state) {
            case CORRECTED:
                return ArtistDot.State.CORRECTED;
            case MIXED:
                return ArtistDot.State.CHOICE;
            default:
                // With gaps it is not certain that nothing is wrong.
                return entry.complete ? ArtistDot.State.UNCHANGED : ArtistDot.State.FAILED;
        }
    }

    static boolean isBeingChecked(String artistId) {
        // A look for something new does not count, because mostly there is nothing.
        return INSTANCE.planned.contains(artistId) || INSTANCE.running.contains(artistId)
                || INSTANCE.runningAhead.contains(artistId);
    }

    /** Brings the dot up to date, also when the page that is open is another profile of the artist. */
    private static void showState(String artistId) {
        ArtistDot.update(artistId);
        String open = INSTANCE.lastPage;
        if (!open.equals(artistId) && !open.isEmpty() && homeOf(open).equals(artistId)) {
            ArtistDot.update(open);
        }
    }

    /** The name in the title of the artist's page, or "" when it is not known yet. */
    static String nameOf(String artistId) {
        ArtistBook.Entry entry = INSTANCE.book.entry(artistId);
        return entry != null ? entry.name : INSTANCE.names.getOrDefault(artistId, "");
    }

    public enum Recheck {
        /** Going on in the background now. */
        NOW,
        /** In the background, as soon as there is Wi-Fi and no battery saver. */
        LATER,
        /** Each one when it is opened. */
        WHEN_OPENED
    }

    /** Has every known artist checked again. The user's choices stay. */
    public static Recheck recheckAll() {
        INSTANCE.book.recheckAll();
        INSTANCE.book.forgetMemories();
        INSTANCE.failedChecks.clear();
        INSTANCE.apple.forget();
        INSTANCE.creditLists.clear();
        return INSTANCE.scout.checkNow();
    }

    /** How much space everything here takes up. Reads the file sizes, so not for the main thread. */
    public static long storedBytes() {
        return sizeOf(INSTANCE.dir);
    }

    /** For example "1,043 KB". Megabytes would be too coarse to see a change. */
    public static String sizeText(long bytes) {
        return String.format(Locale.getDefault(), "%,d KB", (bytes + 512L) / 1024L);
    }

    private static long sizeOf(File file) {
        File[] inside = file == null ? null : file.listFiles();
        if (inside == null) {
            return file == null ? 0L : file.length();
        }
        long bytes = 0;
        for (File f : inside) {
            bytes += sizeOf(f);
        }
        return bytes;
    }

    /**
     * Deletes what was found out. Pages are checked again when they are opened or due.
     *
     * @param everything true to delete the user's choices and the copy of the library, too
     */
    static void deleteStored(boolean everything) {
        INSTANCE.book.clear(everything);
        if (everything) {
            INSTANCE.library.clear();
        }
        INSTANCE.failedChecks.clear();
        INSTANCE.apple.forget();
        refreshDots();
    }

    /** To be called when the user has made a choice. */
    static void onChosen(String artistId) {
        INSTANCE.outdate(artistId);
    }

    /** What is kept of an artist's pages is no longer right. */
    private void outdate(String artistId) {
        parts.outdate(artistId);
        ArtistScreen.forget(artistId);
    }

    /** The profile that opens for any of the artist's profiles. */
    static String homeOf(String artistId) {
        return isOneProfile() ? INSTANCE.book.homeOf(artistId, INSTANCE.library.artists()) : artistId;
    }

    /** Profiles to look at so that a link to one of them already leads to the right place the first time. */
    static List<String> relatedUnknown() {
        return isOneProfile() ? INSTANCE.book.relatedUnknown() : Collections.<String>emptyList();
    }

    /** Known artists that still have to be checked again. Profiles that never open are left out. */
    public static List<String> toCheckAgain() {
        List<String> out = INSTANCE.book.toCheckAgain();
        out.removeIf(id -> !homeOf(id).equals(id));
        return out;
    }

    static boolean isLastPage(String artistId) {
        return artistId.equals(INSTANCE.lastPage);
    }

    /** The ID that the screen of an artist's page was opened with. */
    static String routeOf(String artistId) {
        return isLastPage(artistId) && !INSTANCE.lastRoute.isEmpty() ? INSTANCE.lastRoute : artistId;
    }

    static boolean wasLoadedSince(String artistId, long sinceMs) {
        return (artistId.equals(INSTANCE.lastLoaded) || artistId.equals(INSTANCE.lastRoute)) && INSTANCE.lastLoadedAtMs >= sinceMs;
    }

    /**
     * Puts this in front of everything else, also when it is there already, because a client that is made
     * from another one takes over its interceptors.
     */
    static void attach(OkHttpClient.Builder builder) {
        List<Interceptor> all = builder.interceptors();
        if (all.isEmpty() || all.get(0) != INSTANCE) {
            all.remove(INSTANCE);
            all.add(0, INSTANCE);
        }
    }

    /**
     * Takes over the choices and switches of a file.
     *
     * @return for how many artists something is different now
     */
    static int importChoices(ArtistChoices choices) {
        Prefs.setAll(choices.settings);
        List<String> changed = INSTANCE.book.adopt(choices.artists);
        for (String id : changed) {
            INSTANCE.failedChecks.remove(id);
            INSTANCE.outdate(id);
        }
        refreshOpenPage();
        if (!changed.isEmpty()) {
            INSTANCE.scout.checkNow();
        }
        return changed.size();
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        // This sees every call of the app, music and covers included, and only a few of them matter.
        if (book == null || !isTidals(request.url().toString())) {
            return chain.proceed(request);
        }
        Request own = tidal.redirect(chain.call(), request);
        if (own != null) {
            return chain.proceed(own);
        }
        Request home = null;
        try {
            home = atHome(request);
        } catch (Throwable t) {
            Log.w(TAG, "Could not look for the artist's own profile", t);
        }
        if (home == null) {
            return correct(chain, request);
        }
        try {
            Response response = correct(chain, home);
            if (response.code() == 200) {
                return response;
            }
            if (response.body() != null) {
                response.body().close();
            }
        } catch (IOException e) {
            // There may be a copy of the profile that was asked for.
        }
        return correct(chain, request);
    }

    /** "https://api.tidal.com/v2/…", in whatever region. */
    static boolean isTidals(String address) {
        int host = address.indexOf(".tidal.com/v");
        return host > 0 && address.startsWith("https://") && address.indexOf('/', 8) > host;
    }

    /**
     * An artist has one profile here, whichever of TIDAL's a link leads to. Only profiles are swapped
     * for which it is settled that they are the same artist's, and only for one that has everything. That
     * it is time to check that one again does not matter.
     *
     * @return the same request for that profile, or null when it is the right one already
     */
    private Request atHome(Request request) {
        String address = request.url().toString();
        if (book == null || !"GET".equals(request.method())) {
            return null;
        }
        ArtistPageUrl url = ArtistPageUrl.parse(address);
        String id = url != null ? url.artistId : ArtistCredits.oldPageOf(address);
        if (id == null) {
            return null;
        }
        boolean page = url != null && url.moduleId == null;
        if (page) {
            lastRoute = id;
        }
        String home = homeOf(id);
        if (home.equals(id)) {
            return null;
        }
        if (!book.hasEverything(home)) {
            if (page) {
                plan(home, 0L);
            }
            return null;
        }
        if (page) {
            Trace.i(id + ": shown as " + home);
        }
        return TidalCalls.derive(request, url != null ? url.forArtist(home) : ArtistCredits.forArtist(address, home)).build();
    }

    private Response correct(Chain chain, Request request) throws IOException {
        ArtistPageUrl url = null;
        ArtistCorrection correction = null;
        Request corrected = null;
        String searched = null;
        ArtistCorrection oldCredits = null;
        String creditsOf = null;
        // For lists behind "View all": which part of TIDAL's own list is needed, or -1.
        int tidalOffset = 0;
        try {
            if ("GET".equals(request.method())) {
                String address = request.url().toString();
                url = ArtistPageUrl.parse(address);
                boolean page = url != null && url.moduleId == null;
                if (page || address.startsWith("https://api.tidal.com/v")) {
                    tidal.learn(chain.call(), address, page);
                }
                if (url == null && book != null && ArtistSearch.isSearch(address) && isOneProfile()) {
                    searched = address;
                }
                if (url == null && book != null && isEnabled()) {
                    creditsOf = ArtistCredits.oldPageOf(address);
                    if (creditsOf == null) {
                        creditsOf = creditsPartOf(address);
                    }
                    oldCredits = creditsOf == null ? null : book.page(creditsOf);
                    if (creditsOf == null) {
                        noteCredits(address);
                    }
                }
                if (url != null && book != null && isEnabled()
                        && (page || ArtistPage.isCorrectedRow(url.moduleId))) {
                    correction = correctionFor(url, page);
                    if (correction != null && ArtistCredits.isRow(url.moduleId) && !correction.creditsKnown) {
                        correction = null;
                    }
                }
                if (correction != null && isList(url)) {
                    tidalOffset = url.firstPart ? 0 : parts.tidalOffset(listOf(url), url.offset());
                    // When none is needed, any part will do for the frame, and the first one certainly exists.
                    corrected = TidalCalls.derive(request, url.at(Math.max(0, tidalOffset))).build();
                } else if (correction != null) {
                    corrected = TidalCalls.derive(request, ArtistPageUrl.PLAYABLE.equals(url.moduleId)
                            ? url.forArtist(url.artistId, ArtistPage.songsAdded(correction))
                            : url.forArtist(url.artistId)).build();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Leaving the page unchanged", t);
            corrected = null;
            oldCredits = null;
        }
        if (searched != null) {
            return search(chain, request, searched);
        }
        if (oldCredits != null && oldCredits.creditsKnown) {
            return oldCredits(chain, request, creditsOf, oldCredits);
        }
        if (corrected == null) {
            return chain.proceed(request);
        }

        Response response = chain.proceed(corrected);
        ResponseBody body = response.body();
        if (response.code() != 200 || body == null || response.header("Content-Encoding") != null) {
            Log.w(TAG, url.artistId + ": leaving the page unchanged, TIDAL answered " + response.code());
            if (body != null) {
                body.close();
            }
            return chain.proceed(request);
        }
        MediaType type = body.contentType();
        String original = new String(body.bytes(), StandardCharsets.UTF_8);
        long start = System.nanoTime();
        String fixed = null;
        List<String> changes = new ArrayList<>();
        try {
            fixed = url.moduleId == null
                    ? ArtistPage.rewritePage(original, url.artistId, correction, changes)
                    : isList(url)
                    ? list(url, original, correction, tidalOffset, changes)
                    : ArtistPage.rewriteQueue(original, url.firstPart, correction, changes);
        } catch (Throwable t) {
            Log.w(TAG, "Could not correct the page", t);
            fixed = null;
        }
        if (fixed == null) {
            describe(url.artistId, url.moduleId == null ? "page" : url.moduleId, original);
            return chain.proceed(request);
        }
        Trace.i(url.artistId + ": corrected " + changes + " in " + (System.nanoTime() - start) / 1_000_000 + " ms");
        return response.newBuilder()
                .body(ResponseBody.create(type, fixed.getBytes(StandardCharsets.UTF_8)))
                .build();
    }

    /** Says once per kind of address that the app also loads credits from there. Without any numbers. */
    private void noteCredits(String address) {
        String path = address.split("\\?", 2)[0];
        if (path.contains("contribut") || path.contains("credits")) {
            path = path.substring(path.indexOf('/', "https://".length()) + 1).replaceAll("[0-9]+", "N");
            if (described.size() < 40 && described.add(path)) {
                Trace.i("Not corrected: " + path);
            }
        }
    }

    /** Everything behind "View all", but not the songs of the Play button. */
    private static boolean isList(ArtistPageUrl url) {
        return url.moduleId != null && !ArtistPageUrl.PLAYABLE.equals(url.moduleId);
    }

    /**
     * Corrects one part of a list behind "View all". The first one puts the whole list together and keeps
     * what does not fit into a part of TIDAL's size for the next ones.
     *
     * @param tidalOffset which part of TIDAL's own list {@code original} is, or -1 when it is only the frame
     */
    private String list(ArtistPageUrl url, String original, ArtistCorrection correction,
                        int tidalOffset, List<String> changes) {
        String list = listOf(url);
        Map<String, Object> row = Json.parseObject(original);
        List<Object> items = ArtistPage.entriesOf(row, url.moduleId);
        if (items == null) {
            return null;
        }
        List<Object> received = new ArrayList<>(items);
        if (url.firstPart) {
            int most = Math.max(ArtistPageUrl.PART, received.size());
            ArtistPage.rewriteList(items, url.moduleId, true, correction);
            // Of releases everything is known already. Of songs, TIDAL has more.
            parts.begin(list, url.artistId, items,
                    correction.strict || received.size() < ArtistParts.almost(ArtistPageUrl.PART) ? -1
                            : ArtistPage.isReleaseRow(url.moduleId) ? Math.max(most, items.size()) : most, most);
        }
        TidalCalls.Loader loader = newLoader(false);
        ArtistParts.Part part = parts.part(list, url.firstPart ? 0 : url.offset(), at -> {
            List<Object> own = at == tidalOffset && !url.firstPart ? received
                    : ArtistPage.entriesOf(Json.parseObject(loader.apply(url.at(at))), url.moduleId);
            return own == null ? null : ArtistPage.ownEntries(own, url.moduleId, correction);
        });
        items.clear();
        items.addAll(part.items);
        changes.add(url.moduleId + " " + part.range() + " of " + part.total(0));
        return Json.stringify(row);
    }

    private static String listOf(ArtistPageUrl url) {
        return url.moduleId + "/" + url.artistId;
    }

    /**
     * Whose credits a later part of the older screen belongs to, or null. The app keeps the screen for a
     * while, also when it was closed, so the first part may never have been asked for.
     */
    private String creditsPartOf(String address) {
        String path = ArtistCredits.oldPartOf(address);
        if (path == null) {
            return null;
        }
        String known = parts.artistOf(path + ArtistCredits.choiceOf(address));
        String page = ArtistCredits.oldPageFor(address);
        return known != null || page == null || otherLists.contains(path) ? known : ArtistCredits.oldPageOf(page);
    }

    /**
     * The app's screen with everything an artist is credited on. What TIDAL files under other profiles of
     * the artist is fetched from there when the screen is opened, and only as far as it is needed.
     */
    private Response oldCredits(Chain chain, Request request, String artistId, ArtistCorrection correction)
            throws IOException {
        String address = request.url().toString();
        String path = ArtistCredits.oldPartOf(address);
        String choice = path == null ? "" : ArtistCredits.choiceOf(address);
        String key = path + choice;
        int offset = path == null ? 0 : ArtistCredits.offsetOf(address);
        long start = System.currentTimeMillis();
        TidalCalls.Loader loader = newLoader(false);
        lastLoaded = artistId;
        lastLoadedAtMs = start;
        boolean anew = path != null && parts.artistOf(key) == null;
        if (anew) {
            // Finds out whether this is the list of credits, and what is on it.
            String page = ArtistCredits.oldPageFor(address);
            try {
                String json = creditList(page, loader, start);
                String credits = ArtistCredits.oldListOf(json);
                if (path.equals(credits)) {
                    begin(page, json, choice, artistId, correction, loader, start);
                } else if (credits != null && otherLists.add(path)) {
                    Trace.i(artistId + ": another list than the credits is not corrected");
                }
            } catch (RuntimeException malformed) {
                Log.w(TAG, "Could not correct the credits", malformed);
            }
            if (parts.artistOf(key) == null) {
                return chain.proceed(request);
            }
        }
        if (path != null) {
            followScreen(path, key, offset, anew, artistId);
        }
        // When nothing of TIDAL's own list is needed, any part will do for the frame, and the first one exists.
        int tidalOffset = path == null ? 0 : parts.tidalOffset(key, offset);
        Response response = chain.proceed(TidalCalls.derive(request,
                path == null ? address : ArtistCredits.withOffset(address, Math.max(0, tidalOffset))).build());
        ResponseBody body = response.body();
        if (response.code() != 200 || body == null || response.header("Content-Encoding") != null) {
            if (body != null) {
                body.close();
            }
            return chain.proceed(request);
        }
        MediaType type = body.contentType();
        String original = new String(body.bytes(), StandardCharsets.UTF_8);
        String change = "";
        String fixed = null;
        String tag = "";
        try {
            ArtistCredits.OldList list = path != null ? null
                    : begin(address, original, "", artistId, correction, loader, start);
            if (list != null || path != null) {
                String later = path == null ? list.partAddress : address;
                String first = list == null ? original : null;
                int total = list == null ? ArtistCredits.totalOf(original) : list.total;
                ArtistParts.Part part = parts.part(list == null ? key : list.path, offset,
                        at -> at >= total ? Collections.emptyList()
                                : ArtistCredits.ownEntries(at == tidalOffset && first != null ? first
                                : loader.apply(ArtistCredits.withOffset(later, at)), correction));
                fixed = list != null ? list.firstPart(part.items, part.total(total))
                        : ArtistCredits.oldPartWith(original, part.items, offset, part.total(total));
                change = "credits " + part.range() + " of " + part.total(total)
                        + choice.replaceAll("&([^=]*)=[^&]*", " $1");
                if (list != null) {
                    tag = ArtistCredits.tagOf(fixed, part.items);
                    // The call may have been turned into one for the artist's main profile.
                    beginVisit(list, part.items, chain.request().header("If-None-Match"));
                    if (Trace.isOn()) {
                        aheadChecks.execute(() -> showsOriginal(artistId, part.items, list.original, SHOWN_AFTER_MS));
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not correct the credits", t);
            fixed = null;
        }
        if (fixed == null) {
            describe(artistId, "credits screen", original);
            return chain.proceed(request);
        }
        Trace.i(artistId + ": corrected [" + change + "], asked for " + offset + ", with " + loader.calls()
                + " calls in " + (System.currentTimeMillis() - start) + " ms");
        try {
            if (path == null) {
                return withTag(request, type, fixed, tag);
            }
        } catch (Throwable t) {
            Log.w(TAG, "The credits screen keeps TIDAL's version tag", t);
        }
        return response.newBuilder()
                .body(ResponseBody.create(type, fixed.getBytes(StandardCharsets.UTF_8)))
                .build();
    }

    /**
     * The app stores this screen together with TIDAL's version tag. A corrected one with the same tag counts
     * as unchanged, and the app goes on showing what it has stored. So it gets a tag of its own. Built the
     * way the cache interceptor builds its answers.
     */
    private static Response withTag(Request request, MediaType type, String json, String tag) {
        String kind = type == null ? "application/json" : type.toString();
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .headers(new Headers.Builder()
                        .add("Content-Type", kind)
                        .add("ETag", tag)
                        .build())
                .body(ResponseBody.create(type, json.getBytes(StandardCharsets.UTF_8)))
                .build();
    }

    /** What the credits screen shows while the user goes through it. */
    private static final class Visit {
        /** The first part the way TIDAL has it. */
        final List<Object> original;
        /** IDs of the songs on the screen before anything else is loaded. */
        volatile List<String> shown;
        /** The app has said which songs these are. */
        final boolean certain;

        Visit(List<Object> original, List<String> shown, boolean certain) {
            this.original = original;
            this.shown = shown;
            this.certain = certain;
        }
    }

    /**
     * The app has a copy of this screen and goes on showing it until the screen is opened the next time.
     *
     * @param kept the version tag of that copy, or null when there is none
     */
    private void beginVisit(ArtistCredits.OldList list, List<Object> sent, String kept) {
        List<String> named = ArtistCredits.idsInTag(kept);
        boolean tidals = kept != null && !kept.contains("\"mt");
        List<String> shown = named != null ? named : ArtistCredits.idsOf(tidals ? list.original : sent);
        visits.put(list.path, new Visit(list.original, shown, named != null));
        for (String key : parts.startingWith(list.path)) {
            parts.follow(key, shown, ArtistCredits::idOf);
        }
    }

    /**
     * Makes sure that what comes next fits to what the app shows.
     *
     * @param anew the list has just been put together again
     */
    private void followScreen(String path, String key, int offset, boolean anew, String artistId) {
        Visit visit = visits.get(path);
        if (offset == 0) {
            // Another order or role. The app shows exactly what it gets now.
            parts.follow(key, null, ArtistCredits::idOf);
            return;
        }
        if (visit == null) {
            return;
        }
        if (offset == visit.shown.size() && !visit.certain) {
            List<String> original = ArtistCredits.idsOf(visit.original);
            Boolean old = showsOriginal(artistId, parts.first(key), visit.original, 0L);
            if (old != null && old != visit.shown.equals(original)) {
                visit.shown = old ? original : ArtistCredits.idsOf(parts.first(key));
            }
        }
        if (offset == visit.shown.size() || anew) {
            parts.follow(key, visit.shown, ArtistCredits::idOf);
        }
    }

    /** Whether the credits screen shows TIDAL's own beginning instead of the corrected one, or null. Says so in the log. */
    private static Boolean showsOriginal(String artistId, List<Object> corrected, List<Object> original, long delayMs) {
        if (ArtistCredits.idsOf(original).equals(ArtistCredits.idsOf(corrected))) {
            return null;
        }
        try {
            List<String> texts = ArtistScreen.creditsOnScreen(delayMs);
            Boolean old = ArtistCredits.showsOriginal(texts, corrected, original);
            // Mostly it is closed again already.
            Trace.i(artistId + (texts.isEmpty() ? ": the credits screen is not open" : ": the credits screen shows "
                    + (old == null ? "nothing that tells which list it is " : old ? "TIDAL's own list " : "the corrected list ")
                    + texts.subList(0, Math.min(old == null || old ? 24 : 6, texts.size()))));
            return old;
        } catch (Throwable t) {
            Log.w(TAG, "Could not look at the credits screen", t);
            return null;
        }
    }

    private String creditList(String url, TidalCalls.Loader loader, long nowMs) {
        String known = creditLists.get(url, nowMs);
        String found = known != null ? known : loader.apply(url);
        if (known == null && found != null) {
            creditLists.put(url, found, nowMs);
        }
        return found;
    }

    /** Puts the whole list of credits together. Each part is then taken from there. */
    private ArtistCredits.OldList begin(String address, String json, String choice, String artistId,
                                        ArtistCorrection correction, TidalCalls.Loader loader, long nowMs) {
        ArtistCredits.OldList list = ArtistCredits.readOldList(address, json, choice, artistId, correction,
                url -> creditList(url, loader, nowMs),
                urls -> {
                    List<String> open = new ArrayList<>(urls);
                    open.removeIf(url -> creditLists.get(url, nowMs) != null);
                    loader.prepare(open);
                });
        if (list != null) {
            parts.begin(list.path + choice, artistId, list.items, list.tidalStart, list.partSize());
            if (Trace.isOn() && !list.others.isEmpty() && described.add("others " + artistId + correction.atMs)) {
                Trace.i(artistId + ": credits from other profiles, with their place: " + list.others);
            }
        }
        return list;
    }

    private static boolean isOneProfile() {
        return isEnabled() && Prefs.isOn(Prefs.ONE_PROFILE);
    }

    /** Lists every artist once. Whatever goes wrong, the answer is passed on as TIDAL sent it. */
    private Response search(Chain chain, Request request, String address) throws IOException {
        String next = search.next(address);
        Response response = chain.proceed(next.equals(address) ? request : TidalCalls.derive(request, next).build());
        ResponseBody body = response.body();
        if (response.code() != 200 || body == null || response.header("Content-Encoding") != null) {
            return response;
        }
        MediaType type = body.contentType();
        byte[] original = body.bytes();
        byte[] shown = original;
        try {
            String json = new String(original, StandardCharsets.UTF_8);
            glanceAt(ArtistSearch.sameNames(address, json));
            String cleaned = search.rewrite(address, json, ids -> book.duplicates(ids, library.artists()));
            if (cleaned != null) {
                shown = cleaned.getBytes(StandardCharsets.UTF_8);
                Trace.i("Search: listed every artist once");
            } else if (book.mentionsDuplicates(json) && described.add("search")) {
                Log.w(TAG, "Search: an artist is listed twice, but the layout is unknown");
                logLong(ArtistPage.outline(json));
            }
            checkSearched(address, cleaned == null ? json : cleaned);
        } catch (Throwable t) {
            Log.w(TAG, "Leaving the search unchanged", t);
        }
        return response.newBuilder().body(ResponseBody.create(type, shown)).build();
    }

    /**
     * Checks the artist whose name was typed if that has never been done, so that the page is right when
     * it opens, or at least sooner. Not while the user goes on typing.
     */
    private void checkSearched(String address, String json) {
        String text = String.valueOf(ArtistSearch.typedIn(address));
        typed = text;
        String found = ArtistSearch.meant(address, json);
        String id = found == null ? null : homeOf(found);
        if (id == null || !mayCheckNow(id) || !scout.isAllowed(true) || !searchedFor.add(id)) {
            return;
        }
        searchedChecks.execute(() -> {
            try {
                Thread.sleep(TYPED_MS);
                // Once the artist is opened, the usual check takes care of it.
                if (text.equals(typed) && mayCheckNow(id) && !isLastPage(id)) {
                    check(id, null);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Could not check " + id, t);
            } finally {
                searchedFor.remove(id);
            }
        });
    }

    private boolean mayCheckNow(String id) {
        long now = System.currentTimeMillis();
        return canCall() && book.isUnfinished(id) && isDueNow(id, now);
    }

    /** Whether to check an artist that is being opened. */
    private boolean isDueNow(String id, long now) {
        Long failed = failedChecks.get(id);
        return book.isDue(id, now) && (failed == null || ArtistBook.age(now, failed) >= RETRY_CHECK_MS);
    }

    /**
     * Takes a quick look at listed artists of the same name of whom nothing is known yet. A search waits for
     * that, but only for a moment. What comes too late counts for the next one.
     */
    private void glanceAt(Map<String, List<String>> named) {
        long now = System.currentTimeMillis();
        List<Future<?>> looks = new ArrayList<>();
        for (Map.Entry<String, List<String>> same : named.entrySet()) {
            List<String> open = new ArrayList<>(same.getValue());
            open.removeIf(id -> !book.isWorthAGlance(id, now));
            if (open.isEmpty() || looks.size() == MOST_GLANCES || !canCall()) {
                continue;
            }
            List<String> some = new ArrayList<>(open.subList(0, Math.min(MOST_PROFILES, open.size())));
            looks.add(glances.computeIfAbsent(same.getKey(), name -> quick.submit(() -> {
                try {
                    glance(name, some);
                } catch (Throwable t) {
                    Log.w(TAG, "Could not look at " + name, t);
                } finally {
                    glances.remove(name);
                }
            })));
        }
        try {
            for (Future<?> look : looks) {
                look.get(Math.max(1L, now + GLANCE_MS - System.currentTimeMillis()), TimeUnit.MILLISECONDS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException | TimeoutException e) {
            // Next time.
        }
    }

    private void glance(String name, List<String> profiles) {
        long start = System.currentTimeMillis();
        TidalCalls.Loader loader = newLoader(false);
        AppleCalls.Loader appleLoader = apple.new Loader();
        apple.beginOpened();
        try {
            Map<String, ArtistGlance> seen = ArtistGlance.at(profiles, name,
                    ArtistPageUrl.parse("https://api.tidal.com/v2/artist/" + profiles.get(0)), store(),
                    loader, loader::prepare, appleLoader);
            book.putGlances(seen, start);
            List<String> found = new ArrayList<>();
            for (String id : profiles) {
                ArtistGlance profile = seen.get(id);
                found.add(id + ": " + (profile == null ? "unreadable" : profile.releases == 0 ? "empty"
                        : profile.artist.isEmpty() ? "unclear" : profile.artist));
            }
            Trace.i("Quick look at " + profiles.size() + " profiles called " + name + ": " + found + ", "
                    + loader.calls() + " calls to TIDAL, " + appleLoader.usage.calls() + " to Apple, "
                    + (System.currentTimeMillis() - start) + " ms");
        } finally {
            apple.endOpened();
        }
    }

    private ArtistCorrection correctionFor(ArtistPageUrl url, boolean page) {
        String id = url.artistId;
        long now = System.currentTimeMillis();
        ArtistBook.Entry entry = book.entry(id);
        if (!ArtistPageUrl.PLAYABLE.equals(url.moduleId)) {
            lastLoaded = id;
            lastLoadedAtMs = now;
        }
        if (page) {
            lastPage = id;
            // What opens for this profile is another one, and that is the one to keep up to date.
            boolean other = !homeOf(id).equals(id);
            if (!(other ? planned.contains(homeOf(id)) : plan(id, CHECK_DELAY_MS))) {
                if (entry != null && entry.state == ArtistBook.State.MIXED) {
                    ArtistPicker.offerChoice(id, entry.name);
                }
                if (!other) {
                    planLook(id);
                }
            }
            if (ArtistDot.isOn()) {
                ArtistDot.update(id);
            }
        }
        return entry == null ? null : book.page(id);
    }

    /** @return false when the artist does not need to be checked now */
    private boolean plan(String id, long delayMs) {
        if (!isDueNow(id, System.currentTimeMillis())) {
            return false;
        }
        // Once is enough, however often the page is opened in the meantime.
        if (planned.add(id)) {
            checks.execute(() -> {
                try {
                    Thread.sleep(delayMs);
                    check(id, null);
                } catch (Throwable t) {
                    Log.w(TAG, "Could not check " + id, t);
                } finally {
                    planned.remove(id);
                    showState(id);
                }
            });
        }
        return true;
    }

    /**
     * Something new may have come out since the last check, under this profile or another one. The user only
     * notices this if there is: then the artist is checked and the page brought up to date.
     */
    private void planLook(String id) {
        if (!canCall() || !book.isTimeToLook(id, System.currentTimeMillis(), LOOK_MS) || !planned.add(LOOK + id)) {
            return;
        }
        checks.execute(() -> {
            try {
                Thread.sleep(CHECK_DELAY_MS);
                if (Boolean.TRUE.equals(look(id, false))) {
                    plan(id, 0L);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Could not look for anything new by " + id, t);
            } finally {
                planned.remove(LOOK + id);
            }
        });
    }

    /**
     * Asks TIDAL whether there is anything new for an artist. If there is, the artist is due for a check.
     *
     * @return null when TIDAL could not be read
     */
    Boolean look(String id, boolean ahead) {
        ArtistBook.Entry entry = book.entry(id);
        if (entry == null) {
            return false;
        }
        ArtistMemory memory = book.memory(id);
        String news = "checked by an older version";
        if (memory != null) {
            TidalCalls.Loader loader = newLoader(ahead);
            news = ArtistNews.since(memory, id, entry.name,
                    ArtistPageUrl.parse("https://api.tidal.com/v2/artist/" + id), loader, loader::prepare);
            if (news == null) {
                return null;
            }
            // Also when there is something new: a check that finds nothing in it must not be repeated for it.
            book.remember(id, memory);
        }
        if (!news.isEmpty()) {
            Trace.i("New for " + entry.name + " (" + id + "): " + news);
        }
        book.looked(id, !news.isEmpty(), System.currentTimeMillis());
        return !news.isEmpty();
    }

    /** Says once per kind of answer how it is built, but not what it contains. */
    private void describe(String artistId, String kind, String body) {
        Log.w(TAG, artistId + ": leaving the " + kind + " unchanged, unknown layout");
        if (described.add(kind)) {
            logLong(ArtistPage.outline(body));
        }
    }

    /** Android cuts log lines at about 4000 characters. */
    private static void logLong(String text) {
        for (int from = 0; from < text.length() && from < LOG_LINE * 6; from += LOG_LINE) {
            Log.w(TAG, text.substring(from, Math.min(text.length(), from + LOG_LINE)));
        }
    }

    // ---- Checking ----

    boolean canCall() {
        return tidal.isReady() && !tidal.isTooMany(System.currentTimeMillis());
    }

    /** Whether Apple could not be reached a moment ago because there is no connection. */
    boolean isOffline() {
        return apple.isOffline(System.currentTimeMillis());
    }

    TidalCalls.Loader newLoader(boolean ahead) {
        return tidal.new Loader(ahead);
    }

    /**
     * Checks several artists that are not open. They share their calls to Apple, so this takes hardly
     * longer than one.
     *
     * @return the ones that could not be checked
     */
    Set<String> checkAhead(List<String> artistIds) throws InterruptedException {
        long start = System.currentTimeMillis();
        AppleCalls.Usage usage = new AppleCalls.Usage();
        AppleBatch batch = new AppleBatch(artistIds.size(), address -> apple.get(address, true, usage));
        Set<String> failed = Collections.synchronizedSet(new HashSet<String>());
        CountDownLatch done = new CountDownLatch(artistIds.size());
        for (String id : artistIds) {
            aheadChecks.execute(() -> {
                try {
                    // The user may have opened the artist in the meantime.
                    if (book.isDueAhead(id, System.currentTimeMillis()) && !check(id, batch)) {
                        failed.add(id);
                    }
                } catch (Throwable t) {
                    failed.add(id);
                    Log.w(TAG, "Could not check " + id, t);
                } finally {
                    batch.leave();
                    done.countDown();
                }
            });
        }
        done.await();
        Trace.i("Checked " + artistIds.size() + " artists in advance with " + usage.calls() + " calls to Apple in "
                + (System.currentTimeMillis() - start) + " ms, " + usage.waitedMs() + " ms of it waiting");
        return failed;
    }

    /**
     * Finds out what belongs on an artist's page and stores it. Takes a few seconds.
     *
     * @param batch for an artist who is not open: shares the calls to Apple. Otherwise null.
     * @return false when there is no result
     */
    private boolean check(String artistId, AppleBatch batch) {
        boolean ahead = batch != null;
        // An opened artist does not wait for a check in advance.
        if (ahead && running.contains(artistId) || !(ahead ? runningAhead : running).add(artistId)) {
            return true;
        }
        if (!ahead) {
            apple.beginOpened();
        }
        try {
            long start = System.currentTimeMillis();
            ArtistBook.Entry before = book.entry(artistId);
            TidalCalls.Loader loader = newLoader(ahead);
            AppleCalls.Loader appleLoader = apple.new Loader();
            ArtistFinding finding = new ArtistFinder(
                    ArtistPageUrl.parse("https://api.tidal.com/v2/artist/" + artistId),
                    store(),
                    before == null ? null : before.choice,
                    new ArtistFinder.Knowledge() {
                        @Override
                        public ArtistLibrary.Saved saved() {
                            return library.saved();
                        }

                        @Override
                        public List<ArtistBook.Namesake> namesakes(ArtistName name) {
                            return book.namesakes(artistId, name, library.artists());
                        }

                        @Override
                        public ArtistMemory memory() {
                            return book.memory(artistId);
                        }

                        @Override
                        public void onName(String name) {
                            names.put(artistId, name);
                            ArtistDot.update(artistId);
                        }
                    },
                    loader,
                    loader::prepare,
                    ahead ? batch::ask : appleLoader,
                    address -> {
                        // Checks in advance share their calls, so theirs cannot be made any sooner.
                        if (!ahead) {
                            appleLoader.prepare(address);
                        }
                    },
                    ahead,
                    start
            ).run();
            if (finding == null) {
                failedChecks.put(artistId, start);
                Log.w(TAG, "Check " + artistId + ": TIDAL's page could not be read");
                return false;
            }
            if (ahead && !finding.complete && isOffline()) {
                // Nobody is looking, so rather nothing than half a result. It goes on when there is a connection.
                Trace.i("Check " + finding.name + " (" + artistId + "): no connection, again later");
                return false;
            }
            // Also when something is missing: what Apple has said so far is still true.
            book.remember(artistId, finding.memory);
            boolean news = book.put(finding);
            if (news) {
                outdate(artistId);
            }
            ArtistBook.Entry after = book.entry(artistId);
            // The better result from before stays, so there is nothing to show, but this has to be repeated.
            boolean inVain = !finding.complete && after.complete;
            if (inVain) {
                failedChecks.put(artistId, start);
            } else {
                failedChecks.remove(artistId);
            }
            if (finding.unknownLayout != null && described.add("credits")) {
                Log.w(TAG, artistId + ": the credits have an unknown layout");
                logLong(finding.unknownLayout);
            }
            log(finding, after, loader.calls() + " calls to TIDAL, " + (ahead ? "in advance"
                    : appleLoader.usage.calls() + " to Apple, " + (System.currentTimeMillis() - start) + " ms"
                    + (appleLoader.usage.waitedMs() > 0 ? " with " + appleLoader.usage.waitedMs() + " ms of waiting" : "")));
            if (news && isLastPage(artistId)) {
                if (after.state == ArtistBook.State.MIXED) {
                    ArtistPicker.offerChoice(artistId, finding.name);
                } else {
                    ArtistScreen.refresh(artistId, outcome -> ArtistPicker.tellCorrected(finding, outcome));
                }
            }
            meet(artistId, news);
            return !inVain;
        } finally {
            if (!ahead) {
                apple.endOpened();
            }
            (ahead ? runningAhead : running).remove(artistId);
            names.remove(artistId);
            showState(artistId);
        }
    }

    /**
     * Once an artist's main profile has everything, it takes the place of the one that is open.
     *
     * @param loaded the page of {@code artistId} loads again anyway if it is open
     */
    private void meet(String artistId, boolean loaded) {
        String open = lastPage;
        String home = homeOf(open);
        if (home.equals(open) || !artistId.equals(open) && !artistId.equals(home)) {
            return;
        }
        if (!book.hasEverything(home)) {
            plan(home, 0L);
        } else if (artistId.equals(home) || !loaded) {
            ArtistScreen.refresh(open, outcome -> {
            });
        }
    }

    private static void log(ArtistFinding finding, ArtistBook.Entry entry, String effort) {
        if (!Trace.isOn()) {
            return;
        }
        StringBuilder line = new StringBuilder("Check ").append(finding.name).append(" (").append(finding.artistId)
                .append("): ").append(entry.state).append(finding.fromLibrary ? " by library" : "")
                .append(finding.complete ? "" : entry.complete ? ", but with gaps, so the result from before stays" : ", incomplete")
                .append("; ").append(effort)
                .append("; ").append(finding.notes).append("; added ").append(titles(finding.added, 25));
        for (ArtistFinding.Group group : finding.groups) {
            boolean few = group.shown || entry.state == ArtistBook.State.MIXED || finding.groups.size() > 9;
            line.append("; ").append(group.shown ? "shown " : "hidden ").append(group.key).append(' ')
                    .append(group.genre).append(' ').append(group.elsewhere ? "from another profile, e.g. " : "")
                    .append(titles(group.elsewhere ? group.examples : group.releases, few ? 3 : 25));
        }
        Trace.i(line.toString());
    }

    private static String titles(List<Map<String, Object>> releases, int most) {
        List<String> out = new ArrayList<>();
        for (Map<String, Object> release : releases.subList(0, Math.min(most, releases.size()))) {
            out.add(ArtistPage.text(release, "title"));
        }
        return releases.size() + " " + out;
    }

    /** The Apple store of the country the TIDAL account is from, because the catalogues match best. */
    private String store() {
        String[] candidates = {library.country(), "", Locale.getDefault().getCountry()};
        try {
            candidates[1] = ((TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE)).getNetworkCountryIso();
        } catch (Throwable noPhone) {
            // The next one will do.
        }
        for (String candidate : candidates) {
            if (candidate != null && candidate.matches("[A-Za-z]{2}")) {
                return candidate.toLowerCase(Locale.ROOT);
            }
        }
        return "us";
    }
}
