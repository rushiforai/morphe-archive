// Based on SysAdminDoc/HushMessenger (GPL-3.0), extensions/messenger/src/main/java/app/hushmessenger/extension/Settings.java:
// the enabled() rule (installed && !paused && !safe mode && choice) and the privacy-safe hook-failure record
// (exception class and first own frame, never the message); modified 2026-10-14: rewritten for minSdk 23 as an
// immutable snapshot behind a volatile field, a patch-time registry with per-feature defaults and dependencies,
// commit() writes and fail-open semantics.

package app.template.extension.hevalcontrols;

import android.content.Context;
import android.os.Build;
import android.os.UserManager;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The Heval Controls settings engine. Patched hooks call {@link #isEnabled(String)}:
 * <pre>
 * const-string vX, "app.feature"
 * invoke-static/range {vX .. vX}, Lapp/template/extension/hevalcontrols/HevalSettings;->isEnabled(Ljava/lang/String;)Z
 * move-result vX
 * if-eqz vX, :stock
 * </pre>
 * Rules, in order:
 * <ol>
 * <li>Before the engine is initialised (no context yet): the feature's registered default.</li>
 * <li>Engine failure, global pause or safe mode: false (stock behaviour) for every feature.</li>
 * <li>Unknown id, unsupported registry, or a dependency that is off or missing: false.</li>
 * <li>Otherwise the user's choice, or the registered default when there is none.</li>
 * </ol>
 * Any exception answers false. "Fail-open" here means the app keeps working and falls back to
 * stock behaviour; it never means a modification is forced on.
 *
 * <p>List features ({@link Feature#isList()}) hold a set of picked keys instead of a switch. App
 * hooks read them with {@link #getHidden(String)} / {@link #isHidden(String, String)}, which follow
 * the same rules: before the engine starts, on engine failure, pause, safe mode, an unknown id or a
 * dependency that is off, the set is empty (stock). {@code isEnabled(listId)} answers whether the
 * effective set is non-empty. The picker lists the options that app extensions supply through
 * {@link #registerOptions(String, Map)} (static seeds, this process only) and
 * {@link #reportOptionsSeen(String, String, String)} (persisted, at most {@value #MAX_OPTIONS} per
 * list), each optionally with an icon from {@link #setOptionIconProvider} (in memory, never saved).
 */
@SuppressWarnings("unused")
public final class HevalSettings {
    private static final String TAG = "HevalControls";

    /** Preference key prefix of a feature choice: {@code f.<featureId>}. */
    public static final String FEATURE_PREFIX = "f.";
    /** Preference key prefix of a list feature's picked keys (a string set): {@code l.<featureId>}. */
    public static final String LIST_PREFIX = "l.";
    /**
     * Preference key prefix of what a list that can be turned around ({@link #ONLY_SUFFIX}) holds in the way it is not
     * used in right now: {@code x.<featureId>}. {@code l.<featureId>} always is the list in use.
     */
    public static final String OTHER_PREFIX = "x.";
    /** The same list in {@link #applyChoices} and in a settings text: {@code <listId>.other}. */
    static final String OTHER_SUFFIX = ".other";
    /**
     * Preference key prefix of a list feature's seen options (a string set of
     * {@code key TAB label} entries): {@code o.<featureId>}.
     */
    public static final String OPTIONS_PREFIX = "o.";
    /**
     * Preference key prefix of the groups of a list feature's seen options (a string set of
     * {@code key TAB group} entries): {@code g.<featureId>}. See {@link #reportOptionGroup}.
     */
    public static final String GROUPS_PREFIX = "g.";
    /** What the key of a picked whole group starts with, see {@link #groupKey}. */
    public static final String GROUP_KEY = "@";
    /** At most this many persisted options per list; later new keys are dropped, unless the user picked them. */
    public static final int MAX_OPTIONS = 2000;
    /** At most this many picked keys per list. */
    public static final int MAX_HIDDEN = 500;
    /** Longest accepted key; longer keys are ignored. */
    public static final int MAX_KEY_LENGTH = 100;
    /** Longer labels are cut to this length. */
    static final int MAX_LABEL_LENGTH = 120;
    /** Seen options are written in batches, this long after the first new one. */
    private static final long OPTIONS_FLUSH_DELAY_MS = 1500;
    static final String KEY_PAUSED = "_paused";
    static final String KEY_SAFE_MODE = "_safe_mode";
    static final String KEY_THEME = "_theme";
    /** When the app was restarted from Patch settings while the match filters were off, see {@link #setShowingHidden}. */
    static final String KEY_SHOW_HIDDEN = "_show_hidden_at";
    /** The section of the match filters, the same in every sports app (HevalGroup.MATCH_FILTERS in the patches). */
    static final String MATCH_FILTERS = "Match filters";
    /** Switches of that section which hide nothing themselves: they add the "hide" entries to the app's own menus. */
    private static final Set<String> HIDE_MENUS = Collections.unmodifiableSet(new HashSet<>(
            java.util.Arrays.asList("flashscore.hide_competitions", "sofascore.quick_hide")));
    /** A restart from Patch settings takes a few seconds; a start later than this is a new one. */
    static final long RESTART_WINDOW_MS = 20 * 1000L;

    public static final String THEME_SYSTEM = "system";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";
    public static final String THEME_AMOLED = "amoled";

    /** What the settings screen shows for a feature. */
    public enum State { ENABLED, DISABLED, RESTART_REQUIRED, UNSUPPORTED, FAILED, BUILD_TIME_ONLY }

    private static final Object LOCK = new Object();
    /** Null until the engine is initialised. Immutable once published. */
    private static volatile Snapshot snapshot;
    /** The first snapshot of this process: what start-only hooks read. */
    private static volatile Snapshot baseline;
    /** Strong reference: it is also the SharedPreferences change listener (see PrefsStore). */
    private static volatile Store store;
    /** Whether the match filters are off for now, see {@link #setShowingHidden}. Of this process only. */
    private static volatile boolean showingHidden;
    /** What {@link #showingHidden} was when this process started. */
    private static volatile boolean startedShowingHidden;
    private static volatile String initSource = "none";
    private static volatile String engineError;
    private static final Map<String, String> failures = new ConcurrentHashMap<>();
    /** Static options per list, from {@link #registerOptions}. Each value is immutable. */
    private static final Map<String, Map<String, String>> seeds = new ConcurrentHashMap<>();
    /** Option icons per list, from {@link #setOptionIconProvider}. In memory only. */
    private static final Map<String, OptionIconProvider> iconProviders = new ConcurrentHashMap<>();
    /** Names of option groups per list, from {@link #setOptionGroupProvider}. In memory only. */
    private static final Map<String, OptionGroupProvider> groupProviders = new ConcurrentHashMap<>();
    /** The longest icon {@link #optionIcon} passes on (a tag-sequence flag is 14 chars). */
    public static final int MAX_ICON_LENGTH = 32;
    /** The longest image URL {@link #optionImageUrl} passes on. */
    public static final int MAX_IMAGE_URL_LENGTH = 512;
    private static final String HTTPS = "https://";
    /** Seen options and groups not yet persisted, per preference key ({@code o.<id>}, {@code g.<id>}). */
    private static final Map<String, ConcurrentHashMap<String, String>> pendingOptions = new ConcurrentHashMap<>();
    private static final AtomicBoolean flushScheduled = new AtomicBoolean();
    /** Tests: flush seen options on the calling thread. */
    static volatile boolean synchronousOptionsFlush;

    // ---------------------------------------------------------------------------------------
    // Hot path
    // ---------------------------------------------------------------------------------------

    /**
     * Whether the patched behaviour of {@code featureId} should run. No file IO, no allocation
     * once the engine is ready: one volatile read, one HashMap lookup and one lock-free reach-mark read.
     */
    public static boolean isEnabled(String featureId) {
        return markUse(featureId, effectiveEnabled(featureId));
    }

    /**
     * {@link #isEnabled(String)} without the hook-reach mark: for the settings screen, diagnostics and
     * other readers that are not the patched hook (they would make every feature look reached).
     */
    public static boolean effectiveEnabled(String featureId) {
        try {
            Snapshot current = snapshot;
            if (current == null) {
                current = initLazily();
                if (current == null) return Registry.get().defaultFor(featureId);
            }
            Boolean on = current.effective.get(featureId);
            return on != null && on;
        } catch (Throwable failure) {
            return false;
        }
    }

    // Hook reach this process (2026-12-18): TRUE once a hook ran with the feature on, FALSE while it was
    // only consulted switched off. One lock-free get per call after the first; memory only, no IO.
    // Only isEnabled / getHidden / isHidden mark; the UI and diagnostics read through effective*().
    private static final java.util.concurrent.ConcurrentHashMap<String, Boolean> USE =
            new java.util.concurrent.ConcurrentHashMap<>();

    private static boolean markUse(String featureId, boolean on) {
        if (featureId != null) {
            Boolean seen = USE.get(featureId);
            if (seen == null) {
                Boolean raced = USE.putIfAbsent(featureId, on);
                if (raced != null && on && !raced) USE.put(featureId, Boolean.TRUE);
            } else if (on && !seen) {
                USE.put(featureId, Boolean.TRUE);
            }
        }
        return on;
    }

    /** "used", "reached_off" or "not_reached" for diagnostics: whether a hook consulted the feature this process. */
    public static String useOf(String featureId) {
        Boolean seen = featureId == null ? null : USE.get(featureId);
        return seen == null ? "not_reached" : seen ? "used" : "reached_off";
    }

    static void resetUseForTests() {
        USE.clear();
    }

    /**
     * The keys the user picked in list feature {@code listId} that should be hidden right now.
     * Empty (stock) before the engine starts, on engine failure, pause, safe mode, for an unknown
     * id, a switch id or a dependency that is off. The set is immutable and shared: no file IO and
     * no allocation once the engine is ready. A change replaces it, so keep no long-lived copy.
     */
    public static Set<String> getHidden(String listId) {
        Set<String> hidden = effectiveHidden(listId);
        markUse(listId, !hidden.isEmpty());
        return hidden;
    }

    /** {@link #getHidden(String)} without the hook-reach mark (settings screen, diagnostics). */
    public static Set<String> effectiveHidden(String listId) {
        try {
            Snapshot current = snapshot;
            if (current == null) {
                current = initLazily();
                if (current == null) return Collections.emptySet();
            }
            Set<String> hidden = current.hidden.get(listId);
            return hidden != null ? hidden : Collections.<String>emptySet();
        } catch (Throwable failure) {
            return Collections.emptySet();
        }
    }

    /** Whether {@code key} is hidden in list feature {@code listId} right now. Never throws. */
    public static boolean isHidden(String listId, String key) {
        try {
            return key != null && getHidden(listId).contains(key);
        } catch (Throwable failure) {
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Initialisation
    // ---------------------------------------------------------------------------------------

    /** Called by the init provider before Application.onCreate. Idempotent and thread-safe. */
    public static void init(Context context) {
        init(context, "provider");
    }

    /**
     * Called by the Patch settings screen's onCreate. Records "screen" when the screen is what
     * started the engine (a Root Mount install has no init provider); otherwise the first source stays.
     */
    public static void initFromScreen(Context context) {
        init(context, "screen");
    }

    /**
     * Starts the engine. Returns null, publishing nothing, while the user is still locked (direct boot:
     * a directBootAware host can run before first unlock, when its private storage cannot be read).
     * Callers then answer the feature's default and ask again on a later call, once unlocked.
     */
    static Snapshot init(Context context, String source) {
        Snapshot current = snapshot;
        if (current != null) return current;
        synchronized (LOCK) {
            if (snapshot != null) return snapshot;
            if (userLocked(context)) return null;
            Store created;
            try {
                Context app = context.getApplicationContext();
                created = new PrefsStore(app != null ? app : context);
            } catch (Throwable failure) {
                // The user may have locked between the check and the read: still not a failure.
                if (userLocked(context)) return null;
                return publishFailure(failure, source);
            }
            return attach(created, source);
        }
    }

    /** How long a "locked" answer is reused, so a hook on every touch does not ask the system each time. */
    private static final long LOCKED_RECHECK_MS = 1000;
    private static volatile long lockedAt;
    /** Tests: overrides the system's answer (null = ask the system). */
    static volatile Boolean userUnlockedForTests;

    /** Whether the user is locked (before first unlock, API 24+). Any error counts as unlocked: the old behaviour. */
    private static boolean userLocked(Context context) {
        Boolean forced = userUnlockedForTests;
        if (forced != null) return !forced;
        if (Build.VERSION.SDK_INT < 24) return false;
        try {
            long now = System.nanoTime() / 1000000L;
            long last = lockedAt;
            if (last != 0 && now - last < LOCKED_RECHECK_MS) return true;
            UserManager users = (UserManager) context.getSystemService(Context.USER_SERVICE);
            if (users == null || users.isUserUnlocked()) {
                lockedAt = 0;
                return false;
            }
            lockedAt = now == 0 ? 1 : now;
            return true;
        } catch (Throwable failure) {
            return false;
        }
    }

    /** First hook before the provider ran (or in a process without it): find the context lazily. */
    private static Snapshot initLazily() {
        Context app = AppContext.currentApplication();
        // Null inside Application.attachBaseContext: answer the default and retry on the next call.
        if (app == null) return null;
        return init(app, "lazy");
    }

    private static Snapshot attach(Store created, String source) {
        store = created;
        initSource = source;
        showingHidden = startedShowingHidden = restartedShowingHidden(created, System.currentTimeMillis());
        created.setOnChange(new Runnable() {
            @Override
            public void run() {
                rebuild();
            }
        });
        Snapshot built = build(created);
        baseline = built;
        snapshot = built;
        // Options seen before the engine started are written now.
        if (!pendingOptions.isEmpty()) scheduleOptionsFlush();
        return built;
    }

    private static Snapshot publishFailure(Throwable failure, String source) {
        engineError = describe(failure);
        Log.e(TAG, "Settings engine unavailable, every feature stays stock: " + engineError);
        initSource = source;
        Snapshot failed = Snapshot.failed();
        baseline = failed;
        snapshot = failed;
        return failed;
    }

    /** Rebuilds the snapshot after the store changed. */
    static void rebuild() {
        synchronized (LOCK) {
            Store current = store;
            if (current != null) snapshot = build(current);
        }
    }

    private static Snapshot build(Store source) {
        try {
            Snapshot built = Snapshot.from(Registry.get(), source.readAll(), showingHidden);
            engineError = null;
            return built;
        } catch (Throwable failure) {
            engineError = describe(failure);
            Log.e(TAG, "Settings could not be read, every feature stays stock: " + engineError);
            return Snapshot.failed();
        }
    }

    // ---------------------------------------------------------------------------------------
    // Writes (settings screen, crash guard). Synchronous commit(), then an immediate rebuild.
    // ---------------------------------------------------------------------------------------

    /** Saves a feature choice. Unknown, build-time-only, list and page ids are ignored (false). */
    public static boolean setEnabled(String featureId, boolean enabled) {
        Feature feature = Registry.get().feature(featureId);
        if (feature == null || feature.buildTimeOnly || !feature.isSwitch()) return false;
        if (turnedAroundBy(Registry.get(), featureId) != null) return applyChoices(Collections.singletonMap(featureId, enabled), null);
        return write(Collections.<String, Object>singletonMap(FEATURE_PREFIX + featureId, enabled), null);
    }

    public static boolean setPaused(boolean paused) {
        return write(Collections.<String, Object>singletonMap(KEY_PAUSED, paused), null);
    }

    /** Whether {@code feature} leaves matches out of the app's lists. Spoiler and quiet hours settings never do. */
    public static boolean isMatchFilter(Feature feature) {
        return MATCH_FILTERS.equals(feature.category) && !feature.buildTimeOnly && !feature.isPage() && !HIDE_MENUS.contains(feature.id);
    }

    /** Whether the user set up any match filter. */
    public static boolean hasMatchFilters() {
        for (Feature feature : Registry.get().features()) {
            // Turning a list around does nothing by itself.
            if (isMatchFilter(feature) && isChosen(feature.id) && Requirements.met(feature)
                    && turnedAroundBy(Registry.get(), feature.id) == null) return true;
        }
        return false;
    }

    /** Whether the match filters are off for now. */
    public static boolean isShowingHidden() {
        return showingHidden;
    }

    /**
     * Turns the match filters off until {@code false} or the end of this process (2026-12-27). Nothing is saved, so the
     * filters can't stay off by accident, and only settings of {@link #MATCH_FILTERS} answer differently: marked scores
     * stay covered and quiet hours stay quiet.
     */
    public static void setShowingHidden(boolean showing) {
        synchronized (LOCK) {
            showingHidden = showing;
            Store current = store;
            if (current == null) return;
            // A stamp left from the last restart would turn them off again if the app restarts soon.
            if (!showing && hasRestartStamp(current)) write(Collections.<String, Object>emptyMap(), Collections.singletonList(KEY_SHOW_HIDDEN));
            else snapshot = build(current);
        }
    }

    /** Before the app restarts itself: some apps keep the lists they built, so "for now" has to live through that restart. */
    public static void keepShowingHidden() {
        if (showingHidden) write(Collections.<String, Object>singletonMap(KEY_SHOW_HIDDEN, String.valueOf(System.currentTimeMillis())), null);
    }

    private static boolean hasRestartStamp(Store source) {
        try {
            return source.readAll().containsKey(KEY_SHOW_HIDDEN);
        } catch (Throwable unreadable) {
            return false;
        }
    }

    static boolean restartedShowingHidden(Store source, long now) {
        try {
            Object at = source.readAll().get(KEY_SHOW_HIDDEN);
            if (!(at instanceof String)) return false;
            long since = now - Long.parseLong((String) at);
            return since >= 0 && since < RESTART_WINDOW_MS;
        } catch (Throwable unreadable) {
            return false;
        }
    }

    public static boolean setSafeMode(boolean safeMode) {
        return write(Collections.<String, Object>singletonMap(KEY_SAFE_MODE, safeMode), null);
    }

    public static boolean setTheme(String theme) {
        if (!THEME_SYSTEM.equals(theme) && !THEME_LIGHT.equals(theme) && !THEME_DARK.equals(theme)
                && !THEME_AMOLED.equals(theme)) return false;
        return write(Collections.<String, Object>singletonMap(KEY_THEME, theme), null);
    }

    /**
     * Saves the picked keys of list feature {@code listId}; an empty set removes the choice
     * (stock). Invalid keys (empty, longer than {@value #MAX_KEY_LENGTH}, or holding a tab or line
     * break) are dropped. False for an unknown or switch id, more than {@value #MAX_HIDDEN} keys, or
     * a failed write.
     */
    public static boolean setHidden(String listId, Set<String> keys) {
        Feature feature = Registry.get().feature(listId);
        if (feature == null || !feature.isList()) return false;
        Set<String> clean = new HashSet<>();
        if (keys != null) {
            for (String key : keys) if (isValidKey(key)) clean.add(key);
        }
        if (clean.size() > MAX_HIDDEN) return false;
        if (clean.isEmpty()) return write(null, Collections.singletonList(LIST_PREFIX + listId));
        return write(Collections.<String, Object>singletonMap(LIST_PREFIX + listId, clean), null);
    }

    /** Adds {@code key} to, or removes it from, the picked keys of list feature {@code listId}. */
    public static boolean setHidden(String listId, String key, boolean hidden) {
        if (!isValidKey(key)) return false;
        synchronized (LOCK) {
            Set<String> next = new HashSet<>(pickedHidden(listId));
            if (hidden ? !next.add(key) : !next.remove(key)) return true;
            return setHidden(listId, next);
        }
    }

    /** Empties the picked keys of list feature {@code listId} (stock). */
    public static boolean clearHidden(String listId) {
        return setHidden(listId, Collections.<String>emptySet());
    }

    /**
     * Saves many choices in one write (profiles and import). {@code switches} maps a runtime
     * switch's id to its choice; {@code lists} maps a list's id to its picked keys, where an empty
     * set removes the choice (stock). Unknown ids, build-time-only features, a switch id in
     * {@code lists} or the other way round, invalid keys and lists over {@value #MAX_HIDDEN} keys are
     * skipped. Of the switches that form one choice ({@link Feature#choice}) only one ends up on: an older
     * profile turns its option on without knowing the option that was added and picked since. False when
     * nothing valid was given or the write failed.
     */
    public static boolean applyChoices(Map<String, Boolean> switches, Map<String, Set<String>> lists) {
        synchronized (LOCK) {
            return applyChoices(Registry.get(), switches, lists);
        }
    }

    private static boolean applyChoices(Registry registry, Map<String, Boolean> switches, Map<String, Set<String>> lists) {
        Map<String, Object> puts = new HashMap<>();
        List<String> removes = new ArrayList<>();
        if (switches != null) {
            for (Map.Entry<String, Boolean> entry : switches.entrySet()) {
                Feature feature = registry.feature(entry.getKey());
                if (feature == null || feature.buildTimeOnly || !feature.isSwitch() || entry.getValue() == null) continue;
                puts.put(FEATURE_PREFIX + feature.id, entry.getValue());
            }
            keepOnePerChoice(registry, puts);
        }
        if (lists != null) {
            for (Map.Entry<String, Set<String>> entry : lists.entrySet()) {
                String id = entry.getKey();
                boolean other = id != null && id.endsWith(OTHER_SUFFIX);
                Feature feature = registry.feature(other ? id.substring(0, id.length() - OTHER_SUFFIX.length()) : id);
                if (feature == null || !feature.isList()) continue;
                Set<String> clean = new HashSet<>();
                if (entry.getValue() != null) {
                    for (String key : entry.getValue()) if (isValidKey(key)) clean.add(key);
                }
                if (clean.size() > MAX_HIDDEN) continue;
                save((other ? OTHER_PREFIX : LIST_PREFIX) + feature.id, clean, puts, removes);
            }
        }
        keepAListPerWay(registry, puts, removes);
        if (puts.isEmpty() && removes.isEmpty()) return false;
        return write(puts, removes);
    }

    private static void save(String key, Set<String> picks, Map<String, Object> puts, List<String> removes) {
        if (picks.isEmpty()) removes.add(key);
        else puts.put(key, picks);
    }

    /**
     * "Only show picked countries" and "Hide countries" are opposite lists: 200 hidden countries must not become the only
     * ones shown (2026-12-26). So a list keeps its picks for each way, and turning it around puts the ones in use aside and
     * brings the others back. A profile or an import that turns it around and brings its own picks does the same with the
     * user's. Older versions of the patches just don't know the picks that are aside.
     */
    private static void keepAListPerWay(Registry registry, Map<String, Object> puts, List<String> removes) {
        for (Feature list : registry.features()) {
            String only = FEATURE_PREFIX + list.id + ONLY_SUFFIX;
            if (!list.isList() || !puts.containsKey(only) || puts.get(only).equals(isChosen(list.id + ONLY_SUFFIX))) continue;
            String used = LIST_PREFIX + list.id, other = OTHER_PREFIX + list.id;
            if (!puts.containsKey(other) && !removes.contains(other)) save(other, new HashSet<>(pickedHidden(list.id)), puts, removes);
            if (!puts.containsKey(used) && !removes.contains(used)) save(used, new HashSet<>(pickedOtherWay(list.id)), puts, removes);
        }
    }

    /** The list feature that switch {@code featureId} turns around, or null. */
    static Feature turnedAroundBy(Registry registry, String featureId) {
        if (featureId == null || !featureId.endsWith(ONLY_SUFFIX)) return null;
        Feature list = registry.feature(featureId.substring(0, featureId.length() - ONLY_SUFFIX.length()));
        return list != null && list.isList() ? list : null;
    }

    /** For every choice that {@code puts} turns an option on of, turns its other options off. */
    private static void keepOnePerChoice(Registry registry, Map<String, Object> puts) {
        Set<String> decided = new HashSet<>();
        for (Feature picked : registry.features()) {
            if (!picked.isSwitch() || picked.choice.isEmpty()) continue;
            if (!Boolean.TRUE.equals(puts.get(FEATURE_PREFIX + picked.id))) continue;
            // The same key as SettingsLayout: one choice row per section and title.
            if (!decided.add(Groups.of(picked).key + '\n' + picked.category + '\n' + picked.choice)) continue;
            for (Feature other : registry.features()) {
                if (other.id.equals(picked.id) || !other.isSwitch() || !other.choice.equals(picked.choice)
                        || !other.category.equals(picked.category) || !Groups.of(other).key.equals(Groups.of(picked).key)) continue;
                if (puts.containsKey(FEATURE_PREFIX + other.id) || isChosen(other.id)) puts.put(FEATURE_PREFIX + other.id, false);
            }
        }
    }

    /** Every feature back to its default and the pause off. Safe mode and theme are kept. */
    public static boolean resetAll() {
        synchronized (LOCK) {
            Store current = store;
            if (current == null) return false;
            List<String> removes = new ArrayList<>();
            try {
                for (String key : current.readAll().keySet()) {
                    // Picked list keys go too; seen options are not a choice and stay.
                    if (isChoiceKey(key)) removes.add(key);
                }
            } catch (Throwable failure) {
                return false;
            }
            return write(null, removes);
        }
    }

    /** The settings {@code featureIds} back to their defaults, in one write; the pause and every other choice stay. */
    public static boolean reset(Collection<String> featureIds) {
        List<String> removes = new ArrayList<>();
        for (String id : featureIds) {
            removes.add(FEATURE_PREFIX + id);
            removes.add(LIST_PREFIX + id);
            removes.add(OTHER_PREFIX + id);
        }
        return !removes.isEmpty() && write(null, removes);
    }

    /** Whether {@code feature} is on its default: an untouched switch or an empty list. Always true for pages and patch-time rows. */
    public static boolean isOnDefault(Feature feature) {
        if (feature.isList()) return pickedHidden(feature.id).isEmpty() && pickedOtherWay(feature.id).isEmpty();
        return !feature.isSwitch() || feature.buildTimeOnly || isChosen(feature.id) == feature.defaultEnabled;
    }

    /**
     * The saved choices and the pause exactly as stored, for {@link #restoreChoices}; null when they can't be
     * read. A setting the user never touched is not in it, so an undo leaves it on its default.
     */
    public static Map<String, Object> savedChoices() {
        synchronized (LOCK) {
            Store current = store;
            if (current == null) return null;
            try {
                Map<String, Object> saved = new HashMap<>();
                for (Map.Entry<String, ?> entry : current.readAll().entrySet()) {
                    if (!isChoiceKey(entry.getKey())) continue;
                    Object value = entry.getValue();
                    // The store may hand out its own set, which must not change with it.
                    saved.put(entry.getKey(), value instanceof Set ? new HashSet<>((Set<?>) value) : value);
                }
                return saved;
            } catch (Throwable failure) {
                return null;
            }
        }
    }

    /** Puts back what {@link #savedChoices()} returned, in one write; choices made since are dropped. */
    public static boolean restoreChoices(Map<String, Object> saved) {
        if (saved == null) return false;
        synchronized (LOCK) {
            Map<String, Object> now = savedChoices();
            if (now == null) return false;
            List<String> removes = new ArrayList<>();
            for (String key : now.keySet()) if (!saved.containsKey(key)) removes.add(key);
            return write(new HashMap<>(saved), removes);
        }
    }

    private static boolean isChoiceKey(String key) {
        return key.startsWith(FEATURE_PREFIX) || key.startsWith(LIST_PREFIX) || key.startsWith(OTHER_PREFIX) || KEY_PAUSED.equals(key);
    }

    private static boolean write(Map<String, Object> puts, List<String> removes) {
        synchronized (LOCK) {
            Store current = store;
            if (current == null) return false;
            boolean saved;
            try {
                saved = current.commit(puts, removes);
            } catch (Throwable failure) {
                Log.e(TAG, "Settings could not be saved: " + describe(failure));
                saved = false;
            }
            snapshot = build(current);
            return saved;
        }
    }

    // ---------------------------------------------------------------------------------------
    // List options (what the picker offers)
    // ---------------------------------------------------------------------------------------

    /**
     * Static options for the picker of list feature {@code listId}, for example a bundled list of
     * countries. Kept in memory for this process only and merged with earlier calls; call it from
     * code that runs at process start (an Application hook or the extension's class initialiser)
     * so the picker has them. Labels of seen options win over these. Never throws.
     */
    public static void registerOptions(String listId, Map<String, String> keyToLabel) {
        try {
            if (listId == null || keyToLabel == null) return;
            synchronized (seeds) {
                Map<String, String> merged = new HashMap<>();
                Map<String, String> existing = seeds.get(listId);
                if (existing != null) merged.putAll(existing);
                for (Map.Entry<String, String> entry : keyToLabel.entrySet()) {
                    String key = entry.getKey();
                    if (!isValidKey(key) || (merged.size() >= MAX_OPTIONS && !merged.containsKey(key))) continue;
                    merged.put(key, cleanLabel(entry.getValue(), key));
                }
                seeds.put(listId, Collections.unmodifiableMap(merged));
            }
        } catch (Throwable ignored) {
            // Never let an options report fail a hook.
        }
    }

    /**
     * Records that the app showed option {@code key} with {@code label} in list feature
     * {@code listId}, so the picker can offer it. Persisted (at most {@value #MAX_OPTIONS} per
     * list, written in the background in batches). Cheap for an option already known with the same
     * label: two map lookups, no IO. Unknown and switch ids are ignored. Never throws.
     */
    public static void reportOptionsSeen(String listId, String key, String label) {
        report(OPTIONS_PREFIX, listId, key, label);
    }

    /**
     * Records the group of option {@code key}: one or two levels, {@code "football"} or
     * {@code "football/women"}. A list with a group for any option is shown as a tree. Persisted and
     * as cheap as {@link #reportOptionsSeen(String, String, String)}. Never throws.
     */
    public static void reportOptionGroup(String listId, String key, String group) {
        if (group == null || group.isEmpty() || group.length() >= MAX_KEY_LENGTH) return;
        report(GROUPS_PREFIX, listId, key, group);
    }

    /** The group of option {@code key} for the picker: the reported one, else what the app's provider says. Never throws. */
    public static String optionGroup(String listId, String key, String label) {
        String group = optionGroup(listId, key);
        if (group != null || key == null) return group;
        try {
            return optionGroupProvider(listId).groupOf(key, label);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** The key that picks everything in {@code group}, seen or not: {@code "@football/women"}. */
    public static String groupKey(String group) {
        return GROUP_KEY + group;
    }

    /** The last reported group of option {@code key}, or null. */
    public static String optionGroup(String listId, String key) {
        if (listId == null || key == null) return null;
        Map<String, String> pending = pendingOptions.get(GROUPS_PREFIX + listId);
        String group = pending == null ? null : pending.get(key);
        if (group != null) return group;
        Snapshot current = snapshot;
        Map<String, String> saved = current == null ? null : current.groups.get(listId);
        return saved == null ? null : saved.get(key);
    }

    private static void report(String prefix, String listId, String key, String label) {
        try {
            if (listId == null || !isValidKey(key)) return;
            String clean = cleanLabel(label, key);
            String prefKey = prefix + listId;
            Snapshot current = snapshot;
            if (current != null) {
                Map<String, String> saved = (GROUPS_PREFIX.equals(prefix) ? current.groups : current.options).get(listId);
                if (saved != null) {
                    String known = saved.get(key);
                    if (clean.equals(known)) return;
                    if (known == null && saved.size() >= MAX_OPTIONS && !pickedHidden(listId).contains(key)) return;
                }
            }
            ConcurrentHashMap<String, String> pending = pendingOptions.get(prefKey);
            if (pending != null && clean.equals(pending.get(key))) return;
            Feature feature = Registry.get().feature(listId);
            if (feature == null || !feature.isList()) return;
            if (pending == null) {
                synchronized (pendingOptions) {
                    pending = pendingOptions.get(prefKey);
                    if (pending == null) {
                        pending = new ConcurrentHashMap<>();
                        pendingOptions.put(prefKey, pending);
                    }
                }
            }
            if (pending.size() >= MAX_OPTIONS && !pending.containsKey(key)) return;
            pending.put(key, clean);
            scheduleOptionsFlush();
        } catch (Throwable ignored) {
            // Never let an options report fail a hook.
        }
    }

    /** {@link #reportOptionsSeen(String, String, String)} for several options at once. */
    public static void reportOptionsSeen(String listId, Map<String, String> keyToLabel) {
        try {
            if (keyToLabel == null) return;
            for (Map.Entry<String, String> entry : keyToLabel.entrySet()) {
                reportOptionsSeen(listId, entry.getKey(), entry.getValue());
            }
        } catch (Throwable ignored) {
            // Never let an options report fail a hook.
        }
    }

    /**
     * Every option of list feature {@code listId}, key to label, unsorted: the static seeds, the
     * persisted and pending seen options (their labels win), and every picked key (labelled by its
     * key when no option names it), so a picked key can always be unpicked. A picked group is named
     * by its levels ("Football · Women").
     */
    public static Map<String, String> options(String listId) {
        Map<String, String> all = new HashMap<>();
        if (listId == null) return all;
        Map<String, String> seeded = seeds.get(listId);
        if (seeded != null) all.putAll(seeded);
        Snapshot current = snapshot;
        if (current != null) {
            Map<String, String> saved = current.options.get(listId);
            if (saved != null) all.putAll(saved);
        }
        Map<String, String> pending = pendingOptions.get(OPTIONS_PREFIX + listId);
        if (pending != null) all.putAll(pending);
        for (String key : pickedHidden(listId)) {
            if (!all.containsKey(key)) all.put(key, key.startsWith(GROUP_KEY) ? groupTitle(listId, key.substring(1)) : key);
        }
        return all;
    }

    /**
     * Names the groups of a list's options for the picker. Called by the picker while it loads, never
     * by a hook. A group is {@code "football"} or {@code "football/women"}; the names are of its last level.
     */
    public interface OptionGroupProvider {
        /** The group of an option no list reported one for, or null. */
        String groupOf(String key, String label);

        /** "Women" for {@code "football/women"}, or null to show the group's own text. */
        String groupLabel(String group);

        /** The name of the row that picks the whole group ("All women's football"), or null to offer none. */
        String wholeGroupLabel(String group);

        /** An {@code app:<drawable>} icon, or null for none. */
        String groupIcon(String group);

        /** Smaller comes first; equal ones are sorted by name. */
        int groupOrder(String group);
    }

    /** Whether the patch that brings feature {@code id} is in. */
    public static boolean isPatchedIn(String id) {
        try {
            return id != null && Registry.get().feature(id) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** What the id of the switch that turns a list around ends with, after the list's own id. */
    public static final String ONLY_SUFFIX = "_only";

    /** Whether list {@code listId} is turned around: its picks are what stays. */
    public static boolean isOnly(String listId) {
        return listId != null && isEnabled(listId + ONLY_SUFFIX);
    }

    /** Sets the group names of list feature {@code listId} (null removes them), in memory like the icons. Never throws. */
    public static void setOptionGroupProvider(String listId, OptionGroupProvider provider) {
        try {
            if (listId == null) return;
            if (provider == null) groupProviders.remove(listId);
            else groupProviders.put(listId, provider);
        } catch (Throwable ignored) {
            // Names are cosmetic.
        }
    }

    /** The group provider of {@code listId}; the plain names of {@link CompetitionKinds} until the app set its own. */
    public static OptionGroupProvider optionGroupProvider(String listId) {
        OptionGroupProvider provider = listId == null ? null : groupProviders.get(listId);
        return provider == null ? CompetitionKinds.PLAIN : provider;
    }

    /** The name of the last level of {@code group}; its own text when nothing names it. Never throws. */
    public static String groupLabel(String listId, String group) {
        try {
            OptionGroupProvider provider = optionGroupProvider(listId);
            String label = provider.groupLabel(group);
            if (label != null && !label.trim().isEmpty()) return cleanLabel(label, group);
        } catch (Throwable ignored) {
            // The group's own text below.
        }
        return group.substring(group.lastIndexOf('/') + 1);
    }

    /** "Football · Women" for {@code "football/women"}. */
    public static String groupTitle(String listId, String group) {
        int slash = group.indexOf('/');
        String last = groupLabel(listId, group);
        return slash <= 0 ? last : groupLabel(listId, group.substring(0, slash)) + " \u00b7 " + last;
    }

    /**
     * Supplies the icon of a picker option: a short text drawn before its label, such as an emoji
     * flag ({@link OptionIcons}). Called by the picker while it loads, never by a hook.
     */
    public interface OptionIconProvider {
        /** The icon of option {@code key}, or null for none. */
        String iconFor(String key);
    }

    /**
     * An icon provider that also names an image for an option, such as a flag on the app's own image
     * server. The picker shows {@link #iconFor} at once and swaps in the image once it has loaded
     * (off the main thread, cached); a failed load keeps the text icon. A separate interface rather
     * than a default method, so a provider built without it keeps working however the extensions
     * were desugared. Register it with {@link #setOptionIconProvider}.
     */
    public interface OptionImageProvider extends OptionIconProvider {
        /** The https URL of option {@code key}'s image, or null for none. */
        String imageUrlFor(String key);
    }

    /**
     * Sets the icon provider of list feature {@code listId} (null removes it). Kept in memory for
     * this process only, like {@link #registerOptions}: icons are never saved and never change what
     * is hidden. Register it from the same process-start code as the seeds. Never throws.
     */
    public static void setOptionIconProvider(String listId, OptionIconProvider provider) {
        try {
            if (listId == null) return;
            if (provider == null) iconProviders.remove(listId);
            else iconProviders.put(listId, provider);
        } catch (Throwable ignored) {
            // Icons are cosmetic.
        }
    }

    /**
     * The icon of option {@code key} of list feature {@code listId}, trimmed, or null: when no
     * provider is set, or it answers null, blank, longer than {@value #MAX_ICON_LENGTH} chars or with
     * a tab or line break, or it throws. Never throws.
     */
    public static String optionIcon(String listId, String key) {
        try {
            if (listId == null || key == null) return null;
            OptionIconProvider provider = iconProviders.get(listId);
            if (provider == null) return null;
            String icon = provider.iconFor(key);
            if (icon == null) return null;
            icon = icon.trim();
            if (icon.isEmpty() || icon.length() > MAX_ICON_LENGTH) return null;
            for (int i = 0; i < icon.length(); i++) {
                char c = icon.charAt(i);
                if (c == '\t' || c == '\n' || c == '\r') return null;
            }
            return icon;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * The image URL of option {@code key} of list feature {@code listId}, trimmed, or null: when the
     * list's provider is not an {@link OptionImageProvider}, or it answers null, a URL that is not
     * {@code https://<host>...}, longer than {@value #MAX_IMAGE_URL_LENGTH} chars or with a character
     * outside printable ASCII (spaces included), or it throws. Never throws.
     */
    public static String optionImageUrl(String listId, String key) {
        try {
            if (listId == null || key == null) return null;
            OptionIconProvider provider = iconProviders.get(listId);
            if (!(provider instanceof OptionImageProvider)) return null;
            String url = ((OptionImageProvider) provider).imageUrlFor(key);
            if (url == null) return null;
            url = url.trim();
            if (url.length() > MAX_IMAGE_URL_LENGTH || !url.regionMatches(true, 0, HTTPS, 0, HTTPS.length())) return null;
            for (int i = 0; i < url.length(); i++) {
                char c = url.charAt(i);
                if (c <= ' ' || c > '~') return null;
            }
            // A host must follow the scheme: "https://", "https:///x" and "https://@x" have none.
            int hostEnd = HTTPS.length();
            while (hostEnd < url.length() && "/?#@".indexOf(url.charAt(hostEnd)) < 0) hostEnd++;
            if (hostEnd == HTTPS.length()) return null;
            return url;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void scheduleOptionsFlush() {
        if (!flushScheduled.compareAndSet(false, true)) return;
        if (synchronousOptionsFlush) {
            flushScheduled.set(false);
            flushOptions();
            return;
        }
        try {
            Thread writer = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(OPTIONS_FLUSH_DELAY_MS);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                    }
                    // Cleared before the batch is read, so an option reported during the write
                    // schedules another flush instead of waiting for this one.
                    flushScheduled.set(false);
                    flushOptions();
                }
            }, "HevalControls-options");
            writer.setDaemon(true);
            writer.start();
        } catch (Throwable failure) {
            flushScheduled.set(false);
        }
    }

    /** Merges the pending seen options into the store. Kept pending until the engine has a store. */
    static void flushOptions() {
        try {
            synchronized (LOCK) {
                Store current = store;
                if (current == null || pendingOptions.isEmpty()) return;
                Map<String, ?> values = current.readAll();
                Map<String, Object> puts = new HashMap<>();
                Map<String, Map<String, String>> batch = new HashMap<>();
                for (Map.Entry<String, ConcurrentHashMap<String, String>> entry : pendingOptions.entrySet()) {
                    String prefKey = entry.getKey();
                    Map<String, String> taken = new HashMap<>(entry.getValue());
                    if (taken.isEmpty()) continue;
                    batch.put(prefKey, taken);
                    Map<String, String> merged = new LinkedHashMap<>(readOptions(values.get(prefKey)));
                    boolean changed = false;
                    for (Map.Entry<String, String> option : taken.entrySet()) {
                        String key = option.getKey(), label = option.getValue();
                        if (label.equals(merged.get(key))) continue;
                        if (!merged.containsKey(key) && merged.size() >= MAX_OPTIONS && !pickedHidden(prefKey.substring(2)).contains(key)) continue;
                        merged.put(key, label);
                        changed = true;
                    }
                    if (changed) puts.put(prefKey, encodeOptions(merged));
                }
                if (!puts.isEmpty() && !write(puts, null)) return;
                // Persisted (or already known, or over the cap): no longer pending. An entry whose
                // label changed since the batch was read stays for the next flush.
                for (Map.Entry<String, Map<String, String>> entry : batch.entrySet()) {
                    ConcurrentHashMap<String, String> pending = pendingOptions.get(entry.getKey());
                    if (pending == null) continue;
                    for (Map.Entry<String, String> option : entry.getValue().entrySet()) {
                        pending.remove(option.getKey(), option.getValue());
                    }
                }
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Seen options could not be saved: " + describe(failure));
        }
    }

    /** A key a list can hold: non-empty, at most {@value #MAX_KEY_LENGTH} chars, no tab or line break. */
    static boolean isValidKey(String key) {
        if (key == null || key.isEmpty() || key.length() > MAX_KEY_LENGTH) return false;
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (c == '\t' || c == '\n' || c == '\r') return false;
        }
        return true;
    }

    /** The label without tabs or line breaks, trimmed and cut; the key when it is empty. */
    static String cleanLabel(String label, String key) {
        if (label == null) return key;
        boolean clean = !label.isEmpty() && label.length() <= MAX_LABEL_LENGTH
                && label.charAt(0) > ' ' && label.charAt(label.length() - 1) > ' ';
        for (int i = 0; clean && i < label.length(); i++) {
            char c = label.charAt(i);
            if (c == '\t' || c == '\n' || c == '\r') clean = false;
        }
        if (clean) return label;
        String fixed = label.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim();
        if (fixed.length() > MAX_LABEL_LENGTH) fixed = fixed.substring(0, MAX_LABEL_LENGTH).trim();
        return fixed.isEmpty() ? key : fixed;
    }

    static Set<String> encodeOptions(Map<String, String> options) {
        Set<String> encoded = new HashSet<>();
        for (Map.Entry<String, String> entry : options.entrySet()) {
            encoded.add(entry.getKey() + '\t' + entry.getValue());
        }
        return encoded;
    }

    /** Stored seen options; malformed entries are skipped. Never null. */
    static Map<String, String> readOptions(Object value) {
        if (!(value instanceof Set)) return Collections.emptyMap();
        Map<String, String> options = new HashMap<>();
        for (Object entry : (Set<?>) value) {
            if (!(entry instanceof String) || options.size() >= MAX_OPTIONS + MAX_HIDDEN) continue;
            String text = (String) entry;
            int tab = text.indexOf('\t');
            if (tab <= 0) continue;
            String key = text.substring(0, tab);
            if (isValidKey(key)) options.put(key, cleanLabel(text.substring(tab + 1), key));
        }
        return Collections.unmodifiableMap(options);
    }

    /** Stored picked keys; invalid entries are skipped. Never null. */
    static Set<String> readKeys(Object value) {
        if (!(value instanceof Set)) return Collections.emptySet();
        Set<String> keys = new HashSet<>();
        for (Object key : (Set<?>) value) {
            if (key instanceof String && isValidKey((String) key) && keys.size() < MAX_HIDDEN) keys.add((String) key);
        }
        return keys.isEmpty() ? Collections.<String>emptySet() : Collections.unmodifiableSet(keys);
    }

    // ---------------------------------------------------------------------------------------
    // Hook failures (privacy-safe)
    // ---------------------------------------------------------------------------------------

    /**
     * For extension helpers that caught an exception in a hook (and returned the stock value).
     * Keeps the exception class and the first Heval frame only, never the message, which could
     * hold user content.
     */
    public static void reportFailure(String featureId, Throwable failure) {
        try {
            if (featureId == null || failure == null) return;
            String description = describe(failure);
            failures.put(featureId, description);
            Log.w(TAG, "Feature " + featureId + " failed and fell back to stock: " + description);
        } catch (Throwable ignored) {
            // Never let failure reporting fail a hook.
        }
    }

    /** "<exception class> at <Class.method:line>" for the first app.template.extension frame. */
    static String describe(Throwable failure) {
        StackTraceElement[] stack = failure.getStackTrace();
        StackTraceElement frame = stack == null || stack.length == 0 ? null : stack[0];
        if (stack != null) {
            for (StackTraceElement element : stack) {
                if (element.getClassName().startsWith("app.template.extension.")) {
                    frame = element;
                    break;
                }
            }
        }
        if (frame == null) return failure.getClass().getName();
        String className = frame.getClassName();
        return failure.getClass().getName() + " at " + className.substring(className.lastIndexOf('.') + 1)
                + "." + frame.getMethodName() + (frame.getLineNumber() >= 0 ? ":" + frame.getLineNumber() : "");
    }

    // ---------------------------------------------------------------------------------------
    // Read API for the settings screen and diagnostics
    // ---------------------------------------------------------------------------------------

    /** Whether the engine has a snapshot (it may be a failed one). */
    public static boolean isReady() {
        return snapshot != null;
    }

    public static boolean isPaused() {
        Snapshot current = snapshot;
        return current != null && current.paused;
    }

    public static boolean isSafeMode() {
        Snapshot current = snapshot;
        return current != null && current.safeMode;
    }

    /** Whether the engine could not read its settings, so every feature is stock. */
    public static boolean isEngineFailed() {
        Snapshot current = snapshot;
        return current != null && current.failed;
    }

    /** The exception class of the last engine failure, or null. */
    public static String engineError() {
        return engineError;
    }

    /** "provider", "screen", "lazy", "test" or "none". */
    public static String initSource() {
        return initSource;
    }

    public static String theme() {
        Snapshot current = snapshot;
        return current == null ? THEME_SYSTEM : current.theme;
    }

    /** The saved choice (or the default), ignoring pause, safe mode and dependencies. */
    public static boolean isChosen(String featureId) {
        Snapshot current = snapshot;
        if (current == null) return Registry.get().defaultFor(featureId);
        Boolean chosen = current.chosen.get(featureId);
        return chosen != null && chosen;
    }

    /** The picked keys of a list feature, ignoring pause, safe mode and dependencies. Never null. */
    public static Set<String> pickedHidden(String listId) {
        Snapshot current = snapshot;
        if (current == null || listId == null) return Collections.emptySet();
        Set<String> picked = current.picked.get(listId);
        return picked != null ? picked : Collections.<String>emptySet();
    }

    /** What list {@code listId} holds for the way it is not used in right now (hiding or only showing). Never null. */
    public static Set<String> pickedOtherWay(String listId) {
        Snapshot current = snapshot;
        Set<String> picked = current == null || listId == null ? null : current.other.get(listId);
        return picked != null ? picked : Collections.<String>emptySet();
    }

    /** The last hook failure of a feature in this process, or null. */
    public static String failureOf(String featureId) {
        return featureId == null ? null : failures.get(featureId);
    }

    /** Failures of hooks that serve several settings (e.g. "sofascore.hide_main_tab"), by the id they reported. */
    public static Map<String, String> sharedFailures() {
        Map<String, String> shared = new java.util.TreeMap<>(failures);
        for (Feature feature : Registry.get().features()) shared.remove(feature.id);
        return shared;
    }

    /** The first dependency of a feature that this APK does not have, or null. */
    public static String missingDependency(Feature feature) {
        Registry registry = Registry.get();
        for (String dependency : feature.dependencies) {
            if (registry.feature(dependency) == null) return dependency;
        }
        return null;
    }

    public static State stateOf(Feature feature) {
        if (feature.buildTimeOnly) return State.BUILD_TIME_ONLY;
        if (missingDependency(feature) != null) return State.UNSUPPORTED;
        if (failures.containsKey(feature.id)) return State.FAILED;
        if (feature.restartRequired && restartPending(feature.id)) return State.RESTART_REQUIRED;
        return effectiveEnabled(feature.id) ? State.ENABLED : State.DISABLED;
    }

    /** How many settings that need a restart now answer differently from process start; see {@link #rowOf} for what counts as one. */
    public static int pendingRestartCount() {
        Set<String> rows = new HashSet<>();
        // One tap on "Show hidden matches for now" is one change, however many filters it turns off.
        boolean shown = startedShowingHidden != showingHidden;
        for (Feature feature : Registry.get().features()) {
            if (feature.restartRequired && !feature.buildTimeOnly && restartPending(feature.id)) {
                rows.add(shown && isMatchFilter(feature) ? KEY_SHOW_HIDDEN : rowOf(feature));
            }
        }
        return rows.size();
    }

    /** What features shown as one row have in common: the options of one choice, a list and the switch that turns it around. */
    static String rowOf(Feature feature) {
        Feature list = turnedAroundBy(Registry.get(), feature.id);
        return list != null ? list.id : feature.choice.isEmpty() ? feature.id : feature.category + '\t' + feature.choice;
    }

    private static boolean restartPending(String featureId) {
        Snapshot now = snapshot, start = baseline;
        if (now == null || start == null) return false;
        return now.isOn(featureId) != start.isOn(featureId) || !now.hiddenOf(featureId).equals(start.hiddenOf(featureId));
    }

    // ---------------------------------------------------------------------------------------
    // Snapshot
    // ---------------------------------------------------------------------------------------

    /** Everything a hook needs, computed once per change. Never mutated after publication. */
    static final class Snapshot {
        final boolean paused, safeMode, failed;
        final String theme;
        /** The user's choice or default per registered runtime feature. */
        final Map<String, Boolean> chosen;
        /** Only the features that are on right now (Boolean.TRUE). A list is on when it hides something. */
        final Map<String, Boolean> effective;
        /** The picked keys per list feature (empty included), ignoring pause and safe mode. */
        final Map<String, Set<String>> picked;
        /** What a list holds for the way it is not used in, see {@link #OTHER_PREFIX}. */
        final Map<String, Set<String>> other;
        /** The keys to hide right now, only for the lists that are on. */
        final Map<String, Set<String>> hidden;
        /** Persisted seen options per list feature that has any. */
        final Map<String, Map<String, String>> options;
        /** Persisted option groups per list feature that has any. */
        final Map<String, Map<String, String>> groups;

        private Snapshot(boolean paused, boolean safeMode, boolean failed, String theme,
                         Map<String, Boolean> chosen, Map<String, Boolean> effective,
                         Map<String, Set<String>> picked, Map<String, Set<String>> other, Map<String, Set<String>> hidden,
                         Map<String, Map<String, String>> options, Map<String, Map<String, String>> groups) {
            this.paused = paused;
            this.safeMode = safeMode;
            this.failed = failed;
            this.theme = theme;
            this.chosen = chosen;
            this.effective = effective;
            this.picked = picked;
            this.other = other;
            this.hidden = hidden;
            this.options = options;
            this.groups = groups;
        }

        static Snapshot failed() {
            return new Snapshot(false, false, true, THEME_SYSTEM,
                    Collections.<String, Boolean>emptyMap(), Collections.<String, Boolean>emptyMap(),
                    Collections.<String, Set<String>>emptyMap(), Collections.<String, Set<String>>emptyMap(),
                    Collections.<String, Set<String>>emptyMap(),
                    Collections.<String, Map<String, String>>emptyMap(), Collections.<String, Map<String, String>>emptyMap());
        }

        static Snapshot from(Registry registry, Map<String, ?> values, boolean showingHidden) {
            boolean paused = Boolean.TRUE.equals(values.get(KEY_PAUSED));
            boolean safeMode = Boolean.TRUE.equals(values.get(KEY_SAFE_MODE));
            Object savedTheme = values.get(KEY_THEME);
            String theme = savedTheme instanceof String ? (String) savedTheme : THEME_SYSTEM;

            Map<String, Boolean> chosen = new HashMap<>();
            Map<String, Set<String>> picked = new HashMap<>();
            Map<String, Set<String>> other = new HashMap<>();
            Map<String, Map<String, String>> options = new HashMap<>();
            Map<String, Map<String, String>> groups = new HashMap<>();
            for (Feature feature : registry.features()) {
                if (feature.isList()) {
                    // A wrong type reads as nothing picked (stock).
                    Set<String> keys = readKeys(values.get(LIST_PREFIX + feature.id));
                    picked.put(feature.id, keys);
                    chosen.put(feature.id, !keys.isEmpty());
                    Set<String> aside = readKeys(values.get(OTHER_PREFIX + feature.id));
                    if (!aside.isEmpty()) other.put(feature.id, aside);
                    Map<String, String> seen = readOptions(values.get(OPTIONS_PREFIX + feature.id));
                    if (!seen.isEmpty()) options.put(feature.id, seen);
                    Map<String, String> grouped = readOptions(values.get(GROUPS_PREFIX + feature.id));
                    if (!grouped.isEmpty()) groups.put(feature.id, grouped);
                    continue;
                }
                // A page row is never on and has no saved choice.
                Object value = feature.buildTimeOnly || feature.isPage() ? null : values.get(FEATURE_PREFIX + feature.id);
                // Unknown keys in the store are never read; a wrong type falls back to the default.
                chosen.put(feature.id, value instanceof Boolean ? (Boolean) value : feature.defaultEnabled);
            }

            Map<String, Boolean> effective = new HashMap<>();
            Map<String, Set<String>> hidden = new HashMap<>();
            if (!paused && !safeMode && registry.decoded.supported) {
                for (Feature feature : registry.features()) {
                    if (showingHidden && isMatchFilter(feature)) continue;
                    if (resolve(registry, feature, chosen, new HashSet<String>())) {
                        effective.put(feature.id, Boolean.TRUE);
                        if (feature.isList()) hidden.put(feature.id, picked.get(feature.id));
                    }
                }
            }
            return new Snapshot(paused, safeMode, false, theme,
                    Collections.unmodifiableMap(chosen), Collections.unmodifiableMap(effective),
                    Collections.unmodifiableMap(picked), Collections.unmodifiableMap(other), Collections.unmodifiableMap(hidden),
                    Collections.unmodifiableMap(options), Collections.unmodifiableMap(groups));
        }

        /** On when chosen and every dependency resolves on; a missing or cyclic dependency is off. */
        private static boolean resolve(Registry registry, Feature feature, Map<String, Boolean> chosen, Set<String> visiting) {
            if (!Boolean.TRUE.equals(chosen.get(feature.id)) || !visiting.add(feature.id)) return false;
            for (String dependencyId : feature.dependencies) {
                Feature dependency = registry.feature(dependencyId);
                if (dependency == null || !resolve(registry, dependency, chosen, visiting)) return false;
            }
            visiting.remove(feature.id);
            return true;
        }

        boolean isOn(String featureId) {
            return Boolean.TRUE.equals(effective.get(featureId));
        }

        Set<String> hiddenOf(String featureId) {
            Set<String> keys = hidden.get(featureId);
            return keys != null ? keys : Collections.<String>emptySet();
        }
    }

    // ---------------------------------------------------------------------------------------
    // Tests
    // ---------------------------------------------------------------------------------------

    static void initForTests(Store testStore) {
        synchronized (LOCK) {
            attach(testStore, "test");
        }
    }

    static void resetForTests() {
        synchronized (LOCK) {
            snapshot = null;
            baseline = null;
            store = null;
            showingHidden = startedShowingHidden = false;
            initSource = "none";
            engineError = null;
            failures.clear();
            seeds.clear();
            iconProviders.clear();
            groupProviders.clear();
            pendingOptions.clear();
            flushScheduled.set(false);
            synchronousOptionsFlush = false;
            userUnlockedForTests = null;
            lockedAt = 0;
        }
    }

    private HevalSettings() { }
}
