package app.morphe.extension.newx.settings;

import androidx.annotation.Nullable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.crimera.settings.SettingsNode;
import app.morphe.extension.crimera.settings.SettingsRegistry;

/**
 * Enriches Piko's in-app {@code SettingsSearchIndex} with searchable entries for the internal
 * controls, providers, formats, and actions that live inside NewX's custom settings screens.
 *
 * <p>Each synthetic entry points back to the owning {@link SettingsNode.CustomScreen} (or
 * {@link SettingsNode.Action}) already registered in {@link SettingsRegistry}, so tapping a
 * search result directly opens that custom screen. Only screens present in the active catalog
 * are indexed, and repeated calls to {@link #install()} are idempotent and deduplicated.
 */
public final class NewXSettingsSearchEnhancer {
    static final String HIERARCHY_SEPARATOR = " \u2192 ";

    static final String ID_TRANSLATOR = "newx.translation.translator";
    static final String ID_POST_FILTER = "newx.content.post_filtering";
    static final String ID_VERIFIED_WHITELIST = "newx.content.verified_account_whitelist";
    static final String ID_TOPIC_FILTER = "newx.content.topic_filtering.manage";
    static final String ID_DOWNLOAD_OPTIONS = "newx.content.inline_download.options";
    static final String ID_NAVBAR_EDITOR = "newx.navigation.editor";
    static final String ID_DRAWER_EDITOR = "newx.drawer.editor";
    static final String ID_PROFILE_TABS_EDITOR = "newx.profile.tabs.editor";
    static final String ID_FEATURE_SWITCHES = "newx.advanced.feature_switches.manage";
    static final String ID_GALLERY_CACHE_STATS = "newx.advanced.debug_tools.gallery_cache_stats";
    static final String ID_BOOKMARK_FOLDERS = "newx.bookmarks.open_folders";
    static final String GROUP_WITHHELD_BYPASS = "newx.content.withheld_bypass";

    private static final String SEARCH_INDEX_CLASS =
            "app.morphe.extension.crimera.settings.SettingsSearchIndex";
    private static final String SEARCH_RESULT_CLASS =
            "app.morphe.extension.crimera.settings.SettingsSearchIndex$Result";

    private static final Object LOCK = new Object();
    @Nullable private static volatile List<?> lastEnhancedResults;

    /** Static descriptor for a searchable sub-screen feature or keyword group. */
    static final class SyntheticEntry {
        final String targetId;
        @Nullable final String groupFallbackId;
        final String title;
        final String summary;
        final String keywords;

        SyntheticEntry(
                String targetId,
                @Nullable String groupFallbackId,
                String title,
                String summary,
                String keywords
        ) {
            this.targetId = targetId;
            this.groupFallbackId = groupFallbackId;
            this.title = title;
            this.summary = summary;
            this.keywords = keywords;
        }
    }

    /** Anchor representing a registered item/custom screen inside the catalog hierarchy. */
    static final class ScreenAnchor {
        final String id;
        final String title;
        final String breadcrumb;
        @Nullable final SettingsNode.Item item;

        ScreenAnchor(
                String id,
                String title,
                String breadcrumb,
                @Nullable SettingsNode.Item item
        ) {
            this.id = id;
            this.title = title == null ? "" : title;
            this.breadcrumb = breadcrumb == null ? "" : breadcrumb;
            this.item = item;
        }
    }

    private static final List<SyntheticEntry> ENTRIES = Collections.unmodifiableList(Arrays.asList(
            // Translator (TranslatorFragment)
            entry(
                    ID_TRANSLATOR,
                    "Translation providers (Google, DeepL, OpenAI, Claude, Gemini, Ollama)",
                    "Select or add Google, FxTwitter, DeepL, DeepLX, OpenAI, Anthropic Claude, Gemini, Bing, Lingva, LibreTranslate, Ollama, or On-device translators",
                    "translate translator provider google translate fxtwitter deepl deeplx openai chatgpt gpt anthropic claude gemini deepseek openrouter groq bing microsoft lingva libretranslate ollama local llm on-device on device mlkit custom provider"
            ),
            entry(
                    ID_TRANSLATOR,
                    "Custom AI prompt, API key & model",
                    "Configure custom system prompt, OpenAI-compatible endpoint URL, model name, and API key",
                    "custom system prompt prompt instruction openai compatible base url endpoint api key model name local server test connection"
            ),
            entry(
                    ID_TRANSLATOR,
                    "Target & excluded languages",
                    "Pick target translation language, device language, or languages excluded from auto-translation",
                    "target language device language excluded languages skip languages ignore language bcp47 auto translate chinese japanese korean spanish french german arabic russian hindi portuguese"
            ),
            entry(
                    ID_TRANSLATOR,
                    "Bilingual, article, quoted post & DM translation",
                    "Configure bilingual display, inline translation, article auto-translate, quoted post, DM, bio, community notes, and notifications translation",
                    "bilingual dual language original text inline translation auto translate article auto-translate quoted post translation quote tweet dm translation direct messages bio community notes notifications google fallback translation cache"
            ),

            // Post Filter (PostFilterFragment)
            entry(
                    ID_POST_FILTER,
                    "Keyword, whole word & regex post filters",
                    "Filter timeline posts using keywords, phrases, whole word matching, case sensitivity, or regular expressions",
                    "post filter keyword keywords phrases mute words block words substring whole word exact match regex regular expression pattern case sensitive content text"
            ),
            entry(
                    ID_POST_FILTER,
                    "Filter by @handle, display name, URL & media type",
                    "Match posts by @username handle, author display name, embedded URL/domain, or image/video media type",
                    "post filter @handle handle username author display name url domain link website media type image photo video gif mute account"
            ),
            entry(
                    ID_POST_FILTER,
                    "Bulk add, import & export post filter rules",
                    "Add multiple filter rules at once or import and export post-filter rules as JSON",
                    "post filter bulk add multiline batch import export json backup restore rules"
            ),

            // Download Options (DownloadOptionsFragment)
            entry(
                    ID_DOWNLOAD_OPTIONS,
                    "Custom download folders & author subfolder",
                    "Pick custom SAF folders for images and videos, enable @author subfolders, and choose file conflict handling",
                    "download folder custom folder saf storage directory images folder videos folder author subfolder username subfolder save location conflict overwrite rename skip redirect native download"
            ),
            entry(
                    ID_DOWNLOAD_OPTIONS,
                    "Download filename format & template tokens",
                    "Customize saved filenames with template tokens such as {userName}, {id}, {date}, and {index}",
                    "filename format template naming pattern tokens username id date index preview custom filename"
            ),
            entry(
                    ID_DOWNLOAD_OPTIONS,
                    "GIF export quality, WebP, M4A audio & lossless PNG",
                    "Export GIFs as MP4, animated GIF, or animated WebP with quality presets, extract M4A audio, or download lossless PNG/WebP",
                    "gif export quality mp4 gif animated webp animated webp compact balanced high audio extraction m4a audio only lossless png original quality image resolution video quality 1080p 720p"
            ),
            entry(
                    ID_DOWNLOAD_OPTIONS,
                    "External downloader (Seal, YTDLnis, 1DM)",
                    "Send post or media URLs to Seal, YTDLnis, 1DM, 1DM+, ADM, or the Android share chooser",
                    "external downloader seal ytdlnis yt-dlp 1dm 1dm+ adm download manager share chooser handoff"
            ),

            // NavBar Editor (NavBarEditorFragment)
            entry(
                    ID_NAVBAR_EDITOR,
                    "Reorder, hide & replace navigation tabs",
                    "Drag to reorder bottom navigation tabs, hide tabs, replace destinations, hide badges, or reset defaults",
                    "navbar nav bar bottom navigation editor reorder tabs drag drop hide tabs show tabs replace destinations drawer shortcut hide badges reset navigation"
            ),

            // Drawer Editor (DrawerEditorFragment)
            entry(
                    ID_DRAWER_EDITOR,
                    "Hide drawer items & customize drawer shortcuts",
                    "Hide navigation drawer items and toggle Messages, Grok, Notifications, and X Enhanced shortcuts",
                    "drawer editor side menu hide drawer items grok theme toggle shortcuts messages notifications piko settings reset drawer"
            ),

            // Profile Tabs Editor (ProfileTabsEditorFragment)
            entry(
                    ID_PROFILE_TABS_EDITOR,
                    "Hide & reorder profile tabs",
                    "Drag to reorder or hide Posts, Replies, Highlights, Articles, Media, and Likes tabs on profiles",
                    "profile tabs editor hide profile tabs reorder profile tabs posts replies highlights articles media likes photos videos reset profile tabs"
            ),

            // Feature Switches (FeatureSwitchFragment)
            entry(
                    ID_FEATURE_SWITCHES,
                    "Override feature flags & experiments",
                    "Search, override, and reset internal X feature switches (boolean, int, long, float, double, string, list)",
                    "feature switches feature flags override flags experiments boolean int long float double string list unseen new flags reset overrides"
            ),
            entry(
                    ID_FEATURE_SWITCHES,
                    "Import & export feature switch overrides",
                    "Back up or restore custom feature switch override presets as JSON",
                    "feature switches import export json backup restore overrides"
            ),

            // Bookmark Folders (OpenBookmarkFoldersAction -> BookmarkFoldersScreen)
            entry(
                    ID_BOOKMARK_FOLDERS,
                    "Local bookmark folders & JSON/Markdown export",
                    "Organize saved posts into local folders and export or import bookmarks as JSON or Markdown",
                    "bookmark folders local folders saved posts organize collections export json export markdown archive import backup auto-download bookmarks"
            ),

            // Verified Account Whitelist (VerifiedAccountWhitelistFragment)
            entry(
                    ID_VERIFIED_WHITELIST,
                    "Blue check & verified account whitelist",
                    "Whitelist verified @handles or user IDs so their posts are never hidden",
                    "verified account whitelist blue check whitelist blue checkmark allowlist exempt handle username user id gold business government"
            ),

            // For You Topic Filter (ForYouTopicFilterFragment)
            entry(
                    ID_TOPIC_FILTER,
                    "For You feed topics & snooze bypass",
                    "Filter the For You home timeline to selected topics without native snooze expiration",
                    "for you topic filter topics interest home feed snooze bypass topic selector"
            ),

            // Gallery Cache Stats (GalleryCacheStatsFragment)
            entry(
                    ID_GALLERY_CACHE_STATS,
                    "Thumbnail disk cache & hit-rate stats",
                    "Inspect media gallery thumbnail disk cache usage, session hit rate, and clear cached thumbnails",
                    "gallery cache stats thumbnail disk cache hit rate storage usage clear cache media cache"
            ),

            // Withheld Bypass (relay URL, proxy, fallback API & setup guide)
            new SyntheticEntry(
                    "newx.content.withheld_bypass.relay_url",
                    GROUP_WITHHELD_BYPASS,
                    "Withheld bypass, relay URL & proxy",
                    "Bypass geo-blocked or country-withheld posts and Spaces via relay URL, proxy, or fallback API",
                    "withheld bypass country withheld geo-blocked censorship legal demand relay url selective relay proxy socks5 http proxy fallback api fxtwitter cloudflare workers deno deploy lambda spaces vpn"
            )
    ));

    private NewXSettingsSearchEnhancer() {
    }

    private static SyntheticEntry entry(
            String targetId,
            String title,
            String summary,
            String keywords
    ) {
        return new SyntheticEntry(targetId, null, title, summary, keywords);
    }

    /** Returns the immutable list of synthetic sub-screen search definitions. */
    static List<SyntheticEntry> allEntries() {
        return ENTRIES;
    }

    /**
     * Installs synthetic search entries only if {@link SettingsRegistry} has already been loaded.
     * Safe to invoke from {@link NewXSettingsHost#install()} before {@code SettingsRegistry.load()}.
     */
    public static void installIfLoaded() {
        if (!SettingsRegistry.isLoaded()) return;
        install();
    }

    /**
     * Populates {@code SettingsSearchIndex} (if not yet populated) and appends deduplicated
     * synthetic search results pointing to each registered NewX custom screen.
     *
     * <p>Thread-safe, idempotent, and fail-safe if the registry is not yet loaded or if upstream
     * internal classes change.
     */
    public static void install() {
        if (!SettingsRegistry.isLoaded()) return;
        synchronized (LOCK) {
            try {
                Class<?> indexClass = Class.forName(SEARCH_INDEX_CLASS);
                Method resultsMethod = indexClass.getDeclaredMethod("results");
                resultsMethod.setAccessible(true);
                List<?> currentResults = (List<?>) resultsMethod.invoke(null);
                if (currentResults == null) return;
                if (currentResults == lastEnhancedResults) return;

                Field cachedField = indexClass.getDeclaredField("cachedResults");
                cachedField.setAccessible(true);

                List<SettingsNode.Category> catalog = SettingsRegistry.catalog();
                AnchorLookup lookup = collectAnchors(catalog);
                List<Object> merged = enhanceResultList(
                        currentResults,
                        lookup.byItemId,
                        lookup.byGroupId
                );

                List<Object> unmodifiable = Collections.unmodifiableList(merged);
                cachedField.set(null, unmodifiable);
                lastEnhancedResults = unmodifiable;
            } catch (Throwable throwable) {
                logFailure(throwable);
            }
        }
    }

    /**
     * Merges synthetic search entries into {@code baseResults} using safe reflection on
     * {@code SettingsSearchIndex$Result}, deduplicating by {@code (item.id, title, path)}.
     */
    static List<Object> enhanceResultList(
            List<?> baseResults,
            Map<String, ScreenAnchor> anchorsById,
            Map<String, ScreenAnchor> groupFallbackAnchors
    ) throws ReflectiveOperationException {
        Class<?> resultClass = Class.forName(SEARCH_RESULT_CLASS);
        Constructor<?> resultCtor = resultClass.getDeclaredConstructor(
                SettingsNode.Item.class,
                String.class,
                String.class,
                String.class,
                String.class
        );
        resultCtor.setAccessible(true);

        Field itemField = resultClass.getDeclaredField("item");
        Field titleField = resultClass.getDeclaredField("title");
        Field pathField = resultClass.getDeclaredField("path");
        itemField.setAccessible(true);
        titleField.setAccessible(true);
        pathField.setAccessible(true);

        List<Object> merged = new ArrayList<>(baseResults.size() + ENTRIES.size());
        Set<String> seenKeys = new HashSet<>(baseResults.size() * 2 + ENTRIES.size());

        for (Object existing : baseResults) {
            if (existing == null) continue;
            merged.add(existing);
            SettingsNode.Item existingItem = (SettingsNode.Item) itemField.get(existing);
            String existingItemId = existingItem == null ? "" : existingItem.id;
            String existingTitle = (String) titleField.get(existing);
            String existingPath = (String) pathField.get(existing);
            seenKeys.add(dedupKey(existingItemId, existingTitle, existingPath));
        }

        for (SyntheticEntry entry : ENTRIES) {
            ScreenAnchor anchor = resolveAnchor(entry, anchorsById, groupFallbackAnchors);
            if (anchor == null) continue;

            String breadcrumb = appendPath(anchor.breadcrumb, anchor.title);
            String anchorItemId = anchor.item == null ? "" : anchor.item.id;
            String key = dedupKey(anchorItemId, entry.title, breadcrumb);
            if (!seenKeys.add(key)) continue;

            String searchText = buildSearchKeywords(
                    entry.title,
                    entry.summary,
                    breadcrumb,
                    entry.keywords,
                    anchor.id
            );
            Object syntheticResult = resultCtor.newInstance(
                    anchor.item,
                    entry.title,
                    entry.summary,
                    breadcrumb,
                    searchText
            );
            merged.add(syntheticResult);
        }

        return merged;
    }

    @Nullable
    private static ScreenAnchor resolveAnchor(
            SyntheticEntry entry,
            Map<String, ScreenAnchor> anchorsById,
            Map<String, ScreenAnchor> groupFallbackAnchors
    ) {
        ScreenAnchor direct = anchorsById.get(entry.targetId);
        if (direct != null) return direct;
        if (entry.groupFallbackId != null && groupFallbackAnchors != null) {
            return groupFallbackAnchors.get(entry.groupFallbackId);
        }
        return null;
    }

    private static final class AnchorLookup {
        final Map<String, ScreenAnchor> byItemId = new LinkedHashMap<>();
        final Map<String, ScreenAnchor> byGroupId = new LinkedHashMap<>();
    }

    private static AnchorLookup collectAnchors(List<SettingsNode.Category> catalog) {
        AnchorLookup lookup = new AnchorLookup();
        if (catalog == null) return lookup;
        for (SettingsNode.Category category : catalog) {
            if (category == null || !category.visible) continue;
            String categoryTitle = safeString(category.title);
            collectGroupChildren(category, categoryTitle, lookup);
        }
        return lookup;
    }

    private static void collectGroupChildren(
            SettingsNode.Group group,
            String currentPath,
            AnchorLookup lookup
    ) {
        if (group.children == null) return;
        ScreenAnchor firstVisibleItem = null;
        ScreenAnchor firstCustomScreen = null;

        for (SettingsNode child : group.children) {
            if (child == null || !child.visible) continue;
            if (child instanceof SettingsNode.Group nestedGroup) {
                String nestedPath = appendPath(currentPath, safeString(nestedGroup.title));
                collectGroupChildren(nestedGroup, nestedPath, lookup);
            } else if (child instanceof SettingsNode.Item item) {
                ScreenAnchor anchor = new ScreenAnchor(
                        item.id,
                        safeString(item.title),
                        currentPath,
                        item
                );
                lookup.byItemId.putIfAbsent(item.id, anchor);
                if (firstVisibleItem == null) {
                    firstVisibleItem = anchor;
                }
                if (firstCustomScreen == null && item instanceof SettingsNode.CustomScreen) {
                    firstCustomScreen = anchor;
                }
            }
        }

        ScreenAnchor fallback = firstCustomScreen != null ? firstCustomScreen : firstVisibleItem;
        if (fallback != null) {
            lookup.byGroupId.putIfAbsent(group.id, fallback);
        }
    }

    static String appendPath(@Nullable String basePath, @Nullable String segment) {
        if (basePath == null || basePath.isEmpty()) {
            return segment == null ? "" : segment;
        }
        if (segment == null || segment.isEmpty()) {
            return basePath;
        }
        return basePath + HIERARCHY_SEPARATOR + segment;
    }

    static String dedupKey(
            @Nullable String itemId,
            @Nullable String title,
            @Nullable String path
    ) {
        String safeId = itemId == null ? "" : itemId.trim().toLowerCase(Locale.ROOT);
        String safeTitle = title == null ? "" : title.trim().toLowerCase(Locale.ROOT);
        String safePath = path == null ? "" : path.trim().toLowerCase(Locale.ROOT);
        return safeId + "\u0000" + safeTitle + "\u0000" + safePath;
    }

    static String buildSearchKeywords(
            @Nullable String title,
            @Nullable String summary,
            @Nullable String breadcrumb,
            @Nullable String keywords,
            @Nullable String targetId
    ) {
        StringBuilder builder = new StringBuilder();
        appendToken(builder, title);
        appendToken(builder, summary);
        appendToken(builder, breadcrumb);
        appendToken(builder, keywords);
        appendToken(builder, targetId);
        return builder.toString();
    }

    private static void appendToken(StringBuilder builder, @Nullable String value) {
        if (value == null || value.isEmpty()) return;
        if (builder.length() > 0) builder.append(' ');
        builder.append(value);
    }

    private static String safeString(@Nullable Object value) {
        if (value == null) return "";
        try {
            String text = value.toString();
            return text == null ? "" : text;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void logFailure(Throwable throwable) {
        try {
            NewXLogger.printException(
                    () -> "Failed to enhance NewX settings search index",
                    throwable
            );
        } catch (Throwable ignored) {
        }
    }

    /** Test-only hook to clear the memoized list reference between isolated test runs. */
    static void resetForTests() {
        synchronized (LOCK) {
            lastEnhancedResults = null;
        }
    }
}
