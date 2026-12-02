package app.pvlang.extension.primevideo;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Called from Prime Video bytecode injected by LanguageBadgePatch.
 * <p>
 * App classes are accessed via reflection (names are not obfuscated in 3.0.481.1257),
 * so the extension does not need stub classes to compile.
 * Every public method catches all exceptions: the patch must never crash the app UI.
 */
@SuppressWarnings("unused")
public final class LanguageBadges {

    /** Patch version – shown in Settings next to the app version and in the startup toast. */
    static final String PATCH_VERSION = displayVersion(app.pvlang.extension.BuildConfig.MOD_VERSION);
    static final String MOD_NAME = "Prime-Video-Filters-Languages";

    /**
     * Versioning: internally always X.Y.0 (semantic-release), displayed without trailing zeros:
     * "1.0.0" -> "1", "1.1.0" -> "1.1", "2.0.0" -> "2". A pre-release suffix is kept ("1.1.0-dev.2" -> "1.1-dev.2").
     */
    static String displayVersion(String version) {
        if (version == null || version.isEmpty()) return "?";
        int dash = version.indexOf('-');
        String core = dash >= 0 ? version.substring(0, dash) : version;
        String suffix = dash >= 0 ? version.substring(dash) : "";
        String[] parts = core.split("\\.");
        int last = parts.length - 1;
        while (last > 0 && "0".equals(parts[last])) last--;
        StringBuilder sb = new StringBuilder(parts[0]);
        for (int i = 1; i <= last; i++) sb.append('.').append(parts[i]);
        return sb.append(suffix).toString();
    }

    private static final String TAG = "PVLang";
    private static final String PREFS = "pvlang_language_cache";
    private static final long TTL_MILLIS = 7L * 24 * 60 * 60 * 1000;

    private static final String BADGE_CLASS = "com.amazon.pv.ui.card.TitleCardBadge";
    private static final String COLOR_CLASS = "com.amazon.pv.ui.badge.PVUILabelBadge$Color";
    /** PRIMARY = white background, dark text – most visible on the dark UI (SECONDARY was semi-transparent). */
    private static final String DEFAULT_COLOR = "PRIMARY";

    /** Text label – used only in diagnostics and as a fallback when the detail page icons cannot be drawn. */
    private static final String AUDIO_LABEL = "AUDIO";
    private static final String SUBTITLE_LABEL = "SUBS";
    private static final String NONE_LABEL = "NONE";

    /** Diagnostic toasts (first firing of each hook). Keep disabled once the hooks are confirmed to work. */
    private static final boolean DIAGNOSTIC_TOASTS = false;
    private static final int MAX_HEADER_TOASTS = 3;
    private static final java.util.concurrent.atomic.AtomicInteger HEADER_TOASTS = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicBoolean DETAIL_TOAST_SHOWN = new java.util.concurrent.atomic.AtomicBoolean();
    private static final java.util.concurrent.atomic.AtomicBoolean TILE_TOAST_SHOWN = new java.util.concurrent.atomic.AtomicBoolean();
    private static final java.util.concurrent.atomic.AtomicBoolean EMPTY_HEADER_TOAST_SHOWN = new java.util.concurrent.atomic.AtomicBoolean();
    private static volatile Context appContext;

    /** Result for a single title. */
    static final class LangInfo {
        final boolean audio;
        final boolean subtitles;
        final long timestamp;

        LangInfo(boolean audio, boolean subtitles, long timestamp) {
            this.audio = audio;
            this.subtitles = subtitles;
            this.timestamp = timestamp;
        }

        String serialize() {
            return (audio ? "1" : "0") + "," + (subtitles ? "1" : "0") + "," + timestamp;
        }

        static LangInfo parse(String value) {
            if (value == null) return null;
            String[] parts = value.split(",");
            if (parts.length != 3) return null;
            try {
                return new LangInfo("1".equals(parts[0]), "1".equals(parts[1]), Long.parseLong(parts[2]));
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }

    private static final Map<String, LangInfo> CACHE = new ConcurrentHashMap<>();
    private static final Set<String> LOGGED = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    private static final ThreadLocal<Object> CURRENT_TILE = new ThreadLocal<>();
    private static final ThreadLocal<Object> CURRENT_HEADER = new ThreadLocal<>();
    private static final ThreadLocal<Object> CURRENT_ROVER = new ThreadLocal<>();
    private static final java.util.concurrent.atomic.AtomicBoolean ROVER_TOAST_SHOWN = new java.util.concurrent.atomic.AtomicBoolean();

    private static volatile SharedPreferences prefs;
    private static volatile boolean prefsLoaded;

    private static final Map<String, Method> METHODS = new ConcurrentHashMap<>();
    private static volatile Constructor<?> badgeConstructor;
    private static volatile Field badgeTextField;
    private static volatile Field badgeColorField;
    private static volatile Object defaultColor;

    private LanguageBadges() {
    }

    // region Diagnostics

    private static final Set<String> TRACED = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Set<String> ERRORS = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    /** Called at the start of traced methods; toast only on the first call for a given label. */
    public static void trace(String label) {
        try {
            if (TRACED.add(label)) {
                Log.i(TAG, "trace " + label);
                toast("PVLang trace: " + label, false);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Every return from VersionPreference.Companion.findClientVersionForApplication(Context).
     * Appends the patch version and diagnostics only for settings screens – other callers
     * (e.g. the payment WebView) get the original version number.
     */
    public static Object decorateClientVersion(Object version) {
        try {
            if (!calledFromSettings()) return version;
            StringBuilder sb = new StringBuilder();
            sb.append(version == null ? "" : version.toString());
            sb.append("\n").append(MOD_NAME).append(' ').append(PATCH_VERSION);
            sb.append("\n").append(TileIcons.accessSummary())
                    .append(", from detail page: ").append(LanguageFetcher.ACCESS_FETCHED.get());
            sb.append("\nlists: to watch ").append(UserLists.size(UserLists.WATCH))
                    .append(", hidden ").append(UserLists.size(UserLists.HIDDEN))
                    .append(", removed from lists: ").append(UserLists.REMOVED.get());
            // Only when something went wrong – normally invisible.
            if (!ERRORS.isEmpty()) {
                sb.append("\nerrors: ").append(join(ERRORS));
            }
            return sb.toString();
        } catch (Throwable t) {
            Log.e(TAG, "decorateClientVersion", t);
            return version;
        }
    }

    private static boolean calledFromSettings() {
        for (StackTraceElement frame : new Throwable().getStackTrace()) {
            if (frame.getClassName().startsWith("com.amazon.avod.feature.settings.")) return true;
        }
        return false;
    }

    private static String join(Collection<String> items) {
        StringBuilder sb = new StringBuilder();
        for (String item : items) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(item);
        }
        return sb.toString();
    }

    private static void reportError(String where, Throwable t) {
        Log.e(TAG, where, t);
        if (ERRORS.add(where)) {
            toast("PVLang ERROR in " + where + ": " + t, true);
        }
    }

    // endregion

    // region Hooks

    /** Start of Application.onCreate(): toast confirming that the patched build is running. */
    public static void onApplicationCreate(Object application) {
        try {
            if (application instanceof Context) {
                appContext = ((Context) application).getApplicationContext() != null
                        ? ((Context) application).getApplicationContext()
                        : (Context) application;
            }
            Panel.install(appContext);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    loadPreferencesOnce();
                    toast("PVLang " + PATCH_VERSION + " active • language " + targetLanguage().toUpperCase(Locale.ROOT)
                            + " • cached: " + CACHE.size() + " titles", true);
                } catch (Throwable t) {
                    Log.e(TAG, "startup toast", t);
                }
            }, 3000);
            Log.i(TAG, "PVLang patch active");
        } catch (Throwable t) {
            reportError("onApplicationCreate", t);
        }
    }

    /** End of the primary HeaderModel constructor: stores languages in the cache. */
    public static void onHeaderModel(Object headerModel) {
        trace("HeaderModel.<init>");
        try {
            LangInfo info = computeFromHeader(headerModel, true);
            if (info == null) return;
            for (String id : headerIds(headerModel)) {
                put(id, info);
            }
        } catch (Throwable t) {
            reportError("onHeaderModel", t);
        }
    }

    /** Start of DetailPageHeroViewModel.getTitleCardBadge(HeaderModel). */
    public static void enterDetailBadge(Object headerModel) {
        trace("hook getTitleCardBadge(HeaderModel)");
        CURRENT_HEADER.set(headerModel);
    }

    /** Every return from DetailPageHeroViewModel.getTitleCardBadge(HeaderModel). */
    public static Object exitDetailBadge(Object originalBadge) {
        Object header = CURRENT_HEADER.get();
        CURRENT_HEADER.remove();
        try {
            if (header == null) return originalBadge;
            LangInfo info = computeFromHeader(header, false);
            if (DETAIL_TOAST_SHOWN.compareAndSet(false, true)) {
                toast("PVLang: detail page hook works"
                        + (info == null ? " (no language data)" : " → " + markerText(info, true)), false);
            }
            if (info == null) return originalBadge;
            int access = entitlementFromHeader(header);
            for (String id : headerIds(header)) {
                if (access != TileIcons.UNKNOWN) break;
                access = TileIcons.entitlement(id);
            }
            return decorate(originalBadge, TileIcons.encode(info, access));
        } catch (Throwable t) {
            reportError("exitDetailBadge", t);
            return originalBadge;
        }
    }

    /** Start of DetailPageHeroViewModel.getTitleCardBadge() (Rover variant). */
    public static void enterRoverBadge(Object heroViewModel) {
        trace("hook getTitleCardBadge() Rover");
        CURRENT_ROVER.set(heroViewModel);
    }

    /** Every return from DetailPageHeroViewModel.getTitleCardBadge() (Rover variant). */
    public static Object exitRoverBadge(Object originalBadge) {
        Object viewModel = CURRENT_ROVER.get();
        CURRENT_ROVER.remove();
        try {
            if (viewModel == null) return originalBadge;
            Object header = readField(viewModel, "detailPageHeader");
            if (header == null) {
                if (ROVER_TOAST_SHOWN.compareAndSet(false, true)) {
                    toast("PVLang Rover: no detailPageHeader", false);
                }
                return originalBadge;
            }
            Object detailPageId = invokeOrNull(header, "getDetailPageId");
            Object metadata = findTitleAssetMetadata(header);
            LangInfo info = metadata == null ? null : computeFromTitleAssetMetadata(metadata, String.valueOf(detailPageId));

            if (ROVER_TOAST_SHOWN.compareAndSet(false, true)) {
                if (metadata == null) {
                    toast("PVLang Rover: no TitleAssetMetadata in header\nid=" + detailPageId
                            + "\ndatums: " + datumClassNames(header), true);
                } else {
                    toast("PVLang Rover: detail page hook works\nid=" + detailPageId
                            + "\n→ " + (info == null ? "no language lists" : markerText(info, true)), true);
                }
            }

            if (info == null) return originalBadge;
            String id = detailPageId instanceof String ? (String) detailPageId : null;
            if (id != null) put(id, info);
            return decorate(originalBadge, TileIcons.encode(info, TileIcons.entitlement(id)));
        } catch (Throwable t) {
            reportError("exitRoverBadge", t);
            return originalBadge;
        }
    }

    /** Start of TitleCardViewModel.getTitleCardBadge(). */
    public static void enterTileBadge(Object titleCardViewModel) {
        trace("tile hook getTitleCardBadge()");
        CURRENT_TILE.set(titleCardViewModel);
    }

    /** Every return from TitleCardViewModel.getTitleCardBadge(). */
    public static Object exitTileBadge(Object originalBadge) {
        Object viewModel = CURRENT_TILE.get();
        CURRENT_TILE.remove();
        try {
            if (viewModel == null) return originalBadge;
            // Compose state read: the tile is redrawn when new data arrives in the background.
            LanguageFetcher.readRefreshState();
            Object titleId = invoke(viewModel, "getTitleId");
            if (!(titleId instanceof String)) return originalBadge;
            // Tiles get icons (TileIcons) instead of text – here we only pass the ASIN on to the
            // card call that follows right after, and schedule a fetch if the data is missing.
            TileIcons.setEntitlement((String) titleId, entitlementOf(viewModel));
            UserLists.rememberViewModel((String) titleId, viewModel);
            TileIcons.setPendingTitle((String) titleId);
            // Search results often carry no availability message – the detail page fetch fills it in.
            if (get((String) titleId) == null
                    || TileIcons.entitlement((String) titleId) == TileIcons.UNKNOWN) {
                LanguageFetcher.enqueue((String) titleId, viewModel);
            }
            return originalBadge;
        } catch (Throwable t) {
            reportError("exitTileBadge", t);
            return originalBadge;
        }
    }

    /**
     * Title availability for the user, based on the "entitlement" message in the tile data
     * (the same one the app uses to draw "Included with Prime" / the shopping bag):
     * ENTITLED_ICON, ADS_ICON -> included; OFFER_ICON -> paid; other/missing -> unknown.
     */
    static int entitlementOf(Object viewModel) {
        try {
            Object presentation = Reflect.callOrNull(viewModel, "getMessagePresentation");
            if (presentation != null && presentation.getClass().getName().contains("Optional")) {
                presentation = Reflect.callOrNull(presentation, "orNull");
            }
            return entitlementFromPresentation(presentation);
        } catch (Throwable t) {
            reportError("entitlementOf", t);
            return TileIcons.UNKNOWN;
        }
    }

    /** Slots of MessagePresentationModel that may carry the availability icon, in order of preference. */
    private static final String[] ENTITLEMENT_SLOTS = {
            "getEntitlementMessageSlotCompact", "getEntitlementMessageSlot",
            "getGlanceMessageSlot", "getHighValueMessageSlot", "getInformationalMessageSlot",
    };

    /**
     * Availability from a MessagePresentationModel (tile or detail page header).
     * Search results often lack the entitlement slots, so the remaining message slots are checked too.
     * "Included" wins over "paid" (a title in the plan may also show a rent/buy offer).
     */
    static int entitlementFromPresentation(Object presentation) {
        if (presentation == null) return TileIcons.UNKNOWN;
        int result = TileIcons.UNKNOWN;
        for (String getter : ENTITLEMENT_SLOTS) {
            int state = entitlementFromSlots(Reflect.callOrNull(presentation, getter));
            if (state == TileIcons.ENTITLED) return state;
            if (state == TileIcons.PAID) result = state;
        }
        return result;
    }

    private static int entitlementFromSlots(Object slots) {
        if (!(slots instanceof Collection)) return TileIcons.UNKNOWN;
        int result = TileIcons.UNKNOWN;
        for (Object slot : (Collection<?>) slots) {
            if (slot == null) continue;
            Object imageId = Reflect.callOrNull(slot, "getImageId");
            String name = imageId == null ? "" : String.valueOf(imageId);
            if ("ENTITLED_ICON".equals(name) || "ADS_ICON".equals(name)) return TileIcons.ENTITLED;
            if ("OFFER_ICON".equals(name)) result = TileIcons.PAID;
        }
        return result;
    }

    /**
     * Availability from a detail page HeaderModel (background fetch, classic detail page):
     * EntitlementMessageModel.getEntitlementImage() (ENTITLED / TEXT_AND_BAG), then its MessagePresentationModel.
     */
    static int entitlementFromHeader(Object headerModel) {
        try {
            int state = TileIcons.UNKNOWN;
            Object message = Reflect.callOrNull(headerModel, "getEntitlementMessageModel");
            Object image = message == null ? null : Reflect.callOrNull(message, "getEntitlementImage");
            String name = image == null ? "" : String.valueOf(image);
            if ("ENTITLED".equals(name)) return TileIcons.ENTITLED;
            if ("TEXT_AND_BAG".equals(name)) state = TileIcons.PAID;
            int fromPresentation = entitlementFromPresentation(
                    Reflect.callOrNull(headerModel, "getMessagePresentationModel"));
            return fromPresentation != TileIcons.UNKNOWN ? fromPresentation : state;
        } catch (Throwable t) {
            Log.w(TAG, "entitlementFromHeader: " + t);
            return TileIcons.UNKNOWN;
        }
    }

    // endregion

    // region Data

    private static LangInfo computeFromHeader(Object headerModel, boolean log) throws Exception {
        Object audio = invoke(headerModel, "getAudioLanguages");
        Object subtitles = invoke(headerModel, "getSubtitleLanguages");
        if (!(audio instanceof Collection) || !(subtitles instanceof Collection)) return null;

        Collection<?> audioNames = (Collection<?>) audio;
        Collection<?> subtitleNames = (Collection<?>) subtitles;
        if (audioNames.isEmpty() && subtitleNames.isEmpty()) {
            // No data (e.g. a partial model) – do not store a false "no PL".
            if (log && EMPTY_HEADER_TOAST_SHOWN.compareAndSet(false, true)) {
                toast("PVLang: title data without language lists (" + invokeOrNull(headerModel, "getTitleId") + ")", false);
            }
            return null;
        }

        String language = targetLanguage();
        LangInfo info = new LangInfo(
                LanguageMatcher.containsLanguage(audioNames, language, true),
                LanguageMatcher.containsLanguage(subtitleNames, language, false),
                System.currentTimeMillis());

        if (log) {
            Object titleId = invoke(headerModel, "getTitleId");
            String key = String.valueOf(titleId);
            if (LOGGED.add(key)) {
                Log.i(TAG, "titleId=" + key + " lang=" + language
                        + " audio=" + audioNames + " subtitles=" + subtitleNames
                        + " -> audio=" + info.audio + " subtitles=" + info.subtitles);
                if (HEADER_TOASTS.getAndIncrement() < MAX_HEADER_TOASTS) {
                    Object title = invokeOrNull(headerModel, "getTitle");
                    toast("PVLang: " + (title != null ? title : key)
                            + "\naudio: " + shorten(audioNames)
                            + "\nsubtitles: " + shorten(subtitleNames)
                            + "\n→ " + markerText(info, true), true);
                }
            }
        }
        return info;
    }

    // region Rover (TitleAssetMetadataV1Output)

    private static final String TITLE_ASSET_METADATA_CLASS =
            "com.amazon.avod.alchemist.atoms.model.output.titleAssetMetadata.v1.TitleAssetMetadataV1Output";

    /** Looks for TitleAssetMetadataV1Output in decodedDatums and labeledDecodedDatums of the Rover header. */
    private static Object findTitleAssetMetadata(Object header) {
        for (String getter : new String[]{"getDecodedDatums", "getLabeledDecodedDatums"}) {
            Object map = invokeOrNull(header, getter);
            if (!(map instanceof Map)) continue;
            for (Object value : ((Map<?, ?>) map).values()) {
                if (value != null && TITLE_ASSET_METADATA_CLASS.equals(value.getClass().getName())) {
                    return value;
                }
            }
        }
        return null;
    }

    private static String datumClassNames(Object header) {
        Set<String> names = new LinkedHashSet<>();
        for (String getter : new String[]{"getDecodedDatums", "getLabeledDecodedDatums"}) {
            Object map = invokeOrNull(header, getter);
            if (!(map instanceof Map)) {
                names.add(getter + "=" + (map == null ? "null" : map.getClass().getSimpleName()));
                continue;
            }
            for (Object value : ((Map<?, ?>) map).values()) {
                names.add(value == null ? "null" : value.getClass().getSimpleName());
            }
        }
        return shorten(names);
    }

    /**
     * playbackMetadata.audioTracks / subtitles: fields language (code), displayName, type.
     * Audio description does not count as audio, "forced" subtitles do not count as subtitles.
     */
    private static LangInfo computeFromTitleAssetMetadata(Object metadata, String id) throws Exception {
        Object playback = invokeOrNull(metadata, "getPlaybackMetadata");
        if (playback == null) return null;
        Object audioTracks = invokeOrNull(playback, "getAudioTracks");
        Object subtitles = invokeOrNull(playback, "getSubtitles");
        List<?> audioList = audioTracks instanceof List ? (List<?>) audioTracks : Collections.emptyList();
        List<?> subtitleList = subtitles instanceof List ? (List<?>) subtitles : Collections.emptyList();
        if (audioList.isEmpty() && subtitleList.isEmpty()) return null;

        String language = targetLanguage();
        boolean audio = false;
        boolean subs = false;
        List<String> audioDesc = new ArrayList<>();
        List<String> subDesc = new ArrayList<>();
        for (Object track : audioList) {
            String desc = describeTrack(track);
            audioDesc.add(desc);
            if (!audio && trackMatches(track, language, true)) audio = true;
        }
        for (Object track : subtitleList) {
            String desc = describeTrack(track);
            subDesc.add(desc);
            if (!subs && trackMatches(track, language, false)) subs = true;
        }
        LangInfo info = new LangInfo(audio, subs, System.currentTimeMillis());

        if (LOGGED.add("rover:" + id)) {
            Log.i(TAG, "rover id=" + id + " lang=" + language + " audio=" + audioDesc + " subtitles=" + subDesc
                    + " -> audio=" + audio + " subtitles=" + subs);
            if (HEADER_TOASTS.getAndIncrement() < MAX_HEADER_TOASTS) {
                toast("PVLang Rover: " + id + "\naudio: " + shorten(audioDesc) + "\nsubtitles: " + shorten(subDesc)
                        + "\n→ " + markerText(info, true), true);
            }
        }
        return info;
    }

    private static String describeTrack(Object track) {
        return invokeOrNull(track, "getLanguage") + "/" + invokeOrNull(track, "getType")
                + "/" + invokeOrNull(track, "getDisplayName");
    }

    private static boolean trackMatches(Object track, String language, boolean audio) {
        Object type = invokeOrNull(track, "getType");
        String typeText = type == null ? "" : type.toString().toLowerCase(Locale.ROOT);
        Object displayName = invokeOrNull(track, "getDisplayName");
        String nameText = displayName == null ? "" : displayName.toString();
        if (audio && (typeText.contains("descri") || LanguageMatcher.isAudioDescription(nameText))) return false;
        if (!audio && typeText.contains("forced")) return false;

        Object code = invokeOrNull(track, "getLanguage");
        if (code != null && LanguageMatcher.matches(LanguageMatcher.normalize(code.toString()),
                language.toLowerCase(Locale.ROOT), LanguageMatcher.candidates(language))) {
            return true;
        }
        return !nameText.isEmpty()
                && LanguageMatcher.containsLanguage(Collections.singletonList(nameText), language, audio);
    }

    private static Object readField(Object target, String fieldName) {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    // endregion

    private static List<String> headerIds(Object headerModel) throws Exception {
        Set<String> ids = new LinkedHashSet<>();
        Object titleId = invoke(headerModel, "getTitleId");
        if (titleId instanceof String) ids.add((String) titleId);
        Object aliases = invoke(headerModel, "getTitleIdAliases");
        if (aliases instanceof Collection) {
            for (Object alias : (Collection<?>) aliases) {
                if (alias instanceof String) ids.add((String) alias);
            }
        }
        return new ArrayList<>(ids);
    }

    static String targetLanguage() {
        // Language chosen in the panel, otherwise the device language.
        String chosen = Settings.languageOverride();
        if (chosen != null && !chosen.isEmpty()) return chosen;
        String language = Locale.getDefault().getLanguage();
        return language == null || language.isEmpty() ? "pl" : language;
    }

    private static void put(String id, LangInfo info) {
        LangInfo previous = CACHE.put(id, info);
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putString(id, info.serialize()).apply();
        }
        if (previous == null || previous.audio != info.audio || previous.subtitles != info.subtitles) {
            LanguageFetcher.scheduleRefresh();
        }
    }

    /** Language changed in the panel: the cached results are for the old language – drop them and fetch again. */
    static void onLanguageChanged() {
        CACHE.clear();
        SharedPreferences preferences = preferences();
        if (preferences != null) preferences.edit().clear().apply();
        LanguageFetcher.resetAttempts();
        LanguageFetcher.refreshNow();
    }

    // region API for LanguageFetcher

    static Context context() {
        Context context = appContext;
        if (context != null) return context;
        try {
            return currentApplication();
        } catch (Throwable t) {
            return null;
        }
    }

    /** Cached data (for TileIcons, called during the draw phase). */
    static LangInfo cached(String id) {
        return get(id);
    }

    static LangInfo infoFromHeader(Object headerModel) throws Exception {
        return computeFromHeader(headerModel, false);
    }

    /** Fetch result for a tile – stored under the tile's ASIN (the key used by exitTileBadge). */
    static void storeFetched(String asin, LangInfo info) {
        put(asin, info);
    }

    /** Fetch errors can be normal (network, unusual titles) – log only, no entry in the "About" screen. */
    static void reportFetchError(Throwable t) {
        Throwable cause = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null
                ? t.getCause() : t;
        Log.w(TAG, "fetch error: " + cause);
    }

    // endregion

    private static LangInfo get(String id) {
        loadPreferencesOnce();
        LangInfo info = CACHE.get(id);
        if (info == null) return null;
        if (System.currentTimeMillis() - info.timestamp > TTL_MILLIS) {
            CACHE.remove(id);
            return null;
        }
        return info;
    }

    private static void loadPreferencesOnce() {
        if (prefsLoaded) return;
        SharedPreferences preferences = preferences();
        if (preferences == null) return;
        synchronized (LanguageBadges.class) {
            if (prefsLoaded) return;
            long now = System.currentTimeMillis();
            for (Map.Entry<String, ?> entry : preferences.getAll().entrySet()) {
                Object value = entry.getValue();
                LangInfo info = LangInfo.parse(value instanceof String ? (String) value : null);
                if (info != null && now - info.timestamp <= TTL_MILLIS) {
                    CACHE.putIfAbsent(entry.getKey(), info);
                }
            }
            prefsLoaded = true;
        }
    }

    private static SharedPreferences preferences() {
        if (prefs != null) return prefs;
        try {
            Context context = currentApplication();
            if (context != null) {
                prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            }
        } catch (Throwable t) {
            Log.w(TAG, "SharedPreferences unavailable", t);
        }
        return prefs;
    }

    private static Application currentApplication() throws Exception {
        @SuppressWarnings("PrivateApi")
        Class<?> activityThread = Class.forName("android.app.ActivityThread");
        return (Application) activityThread.getMethod("currentApplication").invoke(null);
    }

    // endregion

    // region Badge

    static String markerText(LangInfo info, boolean showNegative) {
        // "AUDIO PL", "SUBS PL", "AUDIO+SUBS PL", "NONE PL" (detail page only).
        String code = targetLanguage().toUpperCase(Locale.ROOT);
        String what;
        if (info.audio && info.subtitles) {
            what = AUDIO_LABEL + "+" + SUBTITLE_LABEL;
        } else if (info.audio) {
            what = AUDIO_LABEL;
        } else if (info.subtitles) {
            what = SUBTITLE_LABEL;
        } else if (showNegative) {
            what = NONE_LABEL;
        } else {
            return null;
        }
        return what + " " + code;
    }

    /**
     * Appends the invisible icon code (TileIcons.encode) to the badge text; the PVUILabelBadge hook turns it into icons.
     * Without a server badge a new badge with just the code is created (drawn as icons only).
     */
    private static Object decorate(Object originalBadge, String code) throws Exception {
        if (code == null) return originalBadge;
        initBadgeReflection();
        if (originalBadge == null) {
            return badgeConstructor.newInstance(defaultColor, code);
        }
        Object color = badgeColorField.get(originalBadge);
        Object text = badgeTextField.get(originalBadge);
        return badgeConstructor.newInstance(color != null ? color : defaultColor, (text == null ? "" : text) + code);
    }

    /** Text label for an icon code – fallback when the icons cannot be drawn. */
    static String labelFromCode(String code) {
        if (code == null || code.length() < 3) return null;
        return markerText(new LangInfo(code.charAt(1) == 'A', code.charAt(2) == 'S', 0), true);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void initBadgeReflection() throws Exception {
        if (badgeConstructor != null) return;
        Class<?> badgeClass = Class.forName(BADGE_CLASS);
        Class colorClass = Class.forName(COLOR_CLASS);
        badgeTextField = badgeClass.getField("badgeText");
        badgeColorField = badgeClass.getField("badgeColor");
        defaultColor = Enum.valueOf(colorClass, DEFAULT_COLOR);
        badgeConstructor = badgeClass.getConstructor(colorClass, String.class);
    }

    private static Object invokeOrNull(Object target, String methodName) {
        try {
            return invoke(target, methodName);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String shorten(Collection<?> names) {
        String s = String.valueOf(names);
        return s.length() > 160 ? s.substring(0, 157) + "..." : s;
    }

    /** Toast on the main thread; safe to call from any thread. */
    private static void toast(final String text, final boolean longDuration) {
        if (!DIAGNOSTIC_TOASTS) return;
        try {
            Context context = appContext;
            if (context == null) context = currentApplication();
            if (context == null) return;
            final Context ctx = context;
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    Toast.makeText(ctx, text, longDuration ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT).show();
                } catch (Throwable t) {
                    Log.e(TAG, "toast", t);
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "toast", t);
        }
    }

    private static Object invoke(Object target, String methodName) throws Exception {
        String key = target.getClass().getName() + "#" + methodName;
        Method method = METHODS.get(key);
        if (method == null) {
            method = target.getClass().getMethod(methodName);
            METHODS.put(key, method);
        }
        return method.invoke(target);
    }

    // endregion
}
