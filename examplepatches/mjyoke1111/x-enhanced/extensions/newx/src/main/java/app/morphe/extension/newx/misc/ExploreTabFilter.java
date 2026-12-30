package app.morphe.extension.newx.misc;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.morphe.extension.crimera.settings.SettingsRegistry;

/**
 * Filters NewX Explore (URP) tabs, Notification tabs, and Search tabs according to user
 * preferences while guaranteeing that at least one tab always remains visible so pagers never
 * receive an empty list.
 */
@SuppressWarnings("unused")
public final class ExploreTabFilter {
    public static final String EXPLORE_FOR_YOU = "for_you";
    public static final String EXPLORE_TRENDING = "trending";
    public static final String EXPLORE_NEWS = "news";
    public static final String EXPLORE_SPORTS = "sports";
    public static final String EXPLORE_ENTERTAINMENT = "entertainment";

    public static final String SEARCH_TOP = "Top";
    public static final String SEARCH_LATEST = "Latest";
    public static final String SEARCH_PEOPLE = "People";
    public static final String SEARCH_MEDIA = "Media";
    public static final String SEARCH_LISTS = "Lists";

    private ExploreTabFilter() {}

    /**
     * Parses a URP {@code ScribeConfig(page=..., section=...)} string and extracts the {@code page}
     * attribute, or {@code null} if unavailable.
     */
    @Nullable
    public static String parseScribePage(@Nullable String scribeConfigText) {
        if (scribeConfigText == null) {
            return null;
        }
        String prefix = "page=";
        int start = scribeConfigText.indexOf(prefix);
        if (start < 0) {
            return null;
        }
        start += prefix.length();
        int end = scribeConfigText.indexOf(',', start);
        if (end < 0) {
            end = scribeConfigText.indexOf(')', start);
        }
        if (end < 0) {
            end = scribeConfigText.length();
        }
        String value = scribeConfigText.substring(start, end).trim();
        return value.isEmpty() || "null".equals(value) ? null : value;
    }

    /**
     * Parses a URP {@code ScribeConfig(page=..., section=...)} string and extracts the
     * {@code section} attribute, or {@code null} if unavailable.
     */
    @Nullable
    public static String parseScribeSection(@Nullable String scribeConfigText) {
        if (scribeConfigText == null) {
            return null;
        }
        String prefix = "section=";
        int start = scribeConfigText.indexOf(prefix);
        if (start < 0) {
            return null;
        }
        start += prefix.length();
        int end = scribeConfigText.indexOf(')', start);
        if (end < 0) {
            end = scribeConfigText.length();
        }
        String value = scribeConfigText.substring(start, end).trim();
        return value.isEmpty() || "null".equals(value) ? null : value;
    }

    /**
     * Maps a URP tab's title and optional scribe section onto a canonical Explore tab key, or
     * returns {@code null} for unrecognized/custom tabs.
     */
    @Nullable
    public static String canonicalExploreTabKey(
            @Nullable String title,
            @Nullable String scribeSection
    ) {
        String fromSection = matchCanonicalExploreToken(scribeSection);
        if (fromSection != null) {
            return fromSection;
        }
        return matchCanonicalExploreToken(title);
    }

    @Nullable
    private static String matchCanonicalExploreToken(@Nullable String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT)
                .replace('-', ' ')
                .replace('_', ' ');
        if (normalized.isEmpty()) {
            return null;
        }
        if ("for you".equals(normalized)
                || "foryou".equals(normalized)
                || normalized.contains("for you")
                || normalized.contains("foryou")) {
            return EXPLORE_FOR_YOU;
        }
        if ("trending".equals(normalized)
                || "trends".equals(normalized)
                || normalized.contains("trending")) {
            return EXPLORE_TRENDING;
        }
        if ("news".equals(normalized) || normalized.startsWith("news ")) {
            return EXPLORE_NEWS;
        }
        if ("sports".equals(normalized) || "sport".equals(normalized)) {
            return EXPLORE_SPORTS;
        }
        if ("entertainment".equals(normalized) || normalized.contains("entertainment")) {
            return EXPLORE_ENTERTAINMENT;
        }
        return null;
    }

    /** Returns {@code true} if the scribe page identifies an Explore / Guide URP screen. */
    public static boolean isExploreScribePage(@Nullable String scribePage) {
        if (scribePage == null) {
            return false;
        }
        String lower = scribePage.trim().toLowerCase(Locale.ROOT);
        return lower.equals("explore")
                || lower.equals("guide")
                || lower.startsWith("explore_")
                || lower.startsWith("guide_");
    }

    /**
     * Pure testable Explore tab filter. Leaves non-Explore URP lists untouched and guarantees at
     * least one tab always remains.
     */
    @NonNull
    public static <T> List<T> filterExploreList(
            @NonNull List<T> tabs,
            @Nullable Set<String> hiddenTabs,
            @NonNull ExploreTabInspector<T> inspector
    ) {
        if (tabs.size() <= 1 || hiddenTabs == null || hiddenTabs.isEmpty()) {
            return tabs;
        }

        boolean hasExploreScribePage = false;
        int matchedExploreCount = 0;
        String[] keys = new String[tabs.size()];
        for (int i = 0; i < tabs.size(); i++) {
            T tab = tabs.get(i);
            String scribe = inspector.scribeConfigOf(tab);
            if (isExploreScribePage(parseScribePage(scribe))) {
                hasExploreScribePage = true;
            }
            String key = canonicalExploreTabKey(inspector.titleOf(tab), parseScribeSection(scribe));
            keys[i] = key;
            if (key != null) {
                matchedExploreCount++;
            }
        }

        // Guard against filtering unrelated URP screens (e.g. Community Notes, Profile Relationships).
        if (!hasExploreScribePage && matchedExploreCount < 2) {
            return tabs;
        }

        ArrayList<T> kept = new ArrayList<>(tabs.size());
        for (int i = 0; i < tabs.size(); i++) {
            String key = keys[i];
            if (key == null || !hiddenTabs.contains(key)) {
                kept.add(tabs.get(i));
            }
        }
        if (kept.isEmpty()) {
            return tabs;
        }
        return kept;
    }

    /**
     * Pure testable Notification tab filter. Always preserves at least one tab.
     */
    @NonNull
    public static <T> List<T> filterNotificationList(
            @NonNull List<T> tabs,
            @Nullable Set<String> hiddenTabs,
            @NonNull NotificationTabInspector<T> inspector
    ) {
        if (tabs.size() <= 1 || hiddenTabs == null || hiddenTabs.isEmpty()) {
            return tabs;
        }
        ArrayList<T> kept = new ArrayList<>(tabs.size());
        for (T tab : tabs) {
            String id = canonicalNotificationTabId(inspector.tabIdOf(tab));
            if (id == null || !hiddenTabs.contains(id)) {
                kept.add(tab);
            }
        }
        if (kept.isEmpty()) {
            return tabs;
        }
        return kept;
    }

    @Nullable
    public static String canonicalNotificationTabId(@Nullable String rawId) {
        if (rawId == null) {
            return null;
        }
        String trimmed = rawId.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if ("all".equalsIgnoreCase(trimmed)) {
            return "All";
        }
        if ("verified".equalsIgnoreCase(trimmed)) {
            return "Verified";
        }
        if ("mentions".equalsIgnoreCase(trimmed)) {
            return "Mentions";
        }
        if ("priority".equalsIgnoreCase(trimmed)) {
            return "Priority";
        }
        return trimmed;
    }

    /**
     * Normalizes a search tab enum name onto its canonical choice key (case-insensitive).
     */
    @Nullable
    public static String canonicalSearchTabId(@Nullable String rawId) {
        if (rawId == null) {
            return null;
        }
        String trimmed = rawId.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if ("top".equalsIgnoreCase(trimmed)) {
            return SEARCH_TOP;
        }
        if ("latest".equalsIgnoreCase(trimmed)) {
            return SEARCH_LATEST;
        }
        if ("people".equalsIgnoreCase(trimmed)) {
            return SEARCH_PEOPLE;
        }
        if ("media".equalsIgnoreCase(trimmed)) {
            return SEARCH_MEDIA;
        }
        if ("lists".equalsIgnoreCase(trimmed)) {
            return SEARCH_LISTS;
        }
        return trimmed;
    }

    private static boolean isSearchTabHidden(
            @Nullable String rawTabType,
            @NonNull Set<String> hiddenTabs
    ) {
        String canonical = canonicalSearchTabId(rawTabType);
        if (canonical == null) {
            return false;
        }
        if (hiddenTabs.contains(canonical)) {
            return true;
        }
        for (String hidden : hiddenTabs) {
            if (hidden != null && canonical.equalsIgnoreCase(hidden.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Pure testable Search tab filter. Matches tab names case-insensitively and always preserves
     * at least one tab so the search tab pager never receives an empty list.
     */
    @NonNull
    public static <T> List<T> filterSearchTabList(
            @NonNull List<T> tabs,
            @Nullable Set<String> hiddenTabs,
            @NonNull SearchTabInspector<T> inspector
    ) {
        if (tabs.size() <= 1 || hiddenTabs == null || hiddenTabs.isEmpty()) {
            return tabs;
        }
        ArrayList<T> kept = new ArrayList<>(tabs.size());
        for (T tab : tabs) {
            if (!isSearchTabHidden(inspector.tabTypeOf(tab), hiddenTabs)) {
                kept.add(tab);
            }
        }
        if (kept.isEmpty()) {
            return tabs;
        }
        return kept;
    }

    @Nullable
    private static String enumNameOf(@Nullable Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Enum<?>) {
            return ((Enum<?>) value).name();
        }
        return value.toString();
    }

    private static boolean sameSearchTabEnum(@NonNull Object first, @NonNull Object second) {
        if (first == second || first.equals(second)) {
            return true;
        }
        String firstName = enumNameOf(first);
        String secondName = enumNameOf(second);
        return firstName != null && secondName != null && firstName.equalsIgnoreCase(secondName);
    }

    /**
     * Pure testable initial search tab resolver. If {@code requestedTab} is present among
     * {@code availableTabs}, keeps it; otherwise selects the first visible tab's enum so search
     * automatically lands on a visible tab when e.g. {@code Top} is hidden.
     */
    @Nullable
    public static <T> Object resolveInitialSearchTab(
            @Nullable Object requestedTab,
            @Nullable List<T> availableTabs,
            @NonNull SearchTabEnumExtractor<? super T> extractor
    ) {
        if (availableTabs == null || availableTabs.isEmpty()) {
            return requestedTab;
        }
        Object firstVisible = null;
        for (T tab : availableTabs) {
            Object tabEnum = extractor.tabEnumOf(tab);
            if (tabEnum == null) {
                continue;
            }
            if (firstVisible == null) {
                firstVisible = tabEnum;
            }
            if (requestedTab != null && sameSearchTabEnum(requestedTab, tabEnum)) {
                return requestedTab;
            }
        }
        return firstVisible != null ? firstVisible : requestedTab;
    }

    /** Hooked into NewX's URP segmented timeline list parser (`com.x.repositories.urp.b->a`). */
    @Nullable
    public static List<Object> filterExploreTabs(@Nullable List<Object> tabs) {
        if (tabs == null || tabs.size() <= 1) {
            return tabs;
        }
        Set<String> hidden =
                SettingsRegistry.getStringSetOrDefault(
                        "newx.navigation.hidden_explore_tabs",
                        Collections.<String>emptySet()
                );
        return filterExploreList(
                tabs,
                hidden,
                new ExploreTabInspector<Object>() {
                    @Override
                    @Nullable
                    public String titleOf(Object tab) {
                        return urpTimelineTitleOf(tab);
                    }

                    @Override
                    @Nullable
                    public String scribeConfigOf(Object tab) {
                        return urpTimelineScribeOf(tab);
                    }
                }
        );
    }

    /**
     * Hooked into NewX's Notification tab array builders (`NotificationsTabComponent.<init>` and
     * its priority-inbox updater). Preserves exact runtime array component type and keeps >= 1 tab.
     */
    @Nullable
    public static Object[] filterNotificationTabArray(@Nullable Object[] tabs) {
        if (tabs == null || tabs.length <= 1) {
            return tabs;
        }
        Set<String> hidden =
                SettingsRegistry.getStringSetOrDefault(
                        "newx.navigation.hidden_notification_tabs",
                        Collections.<String>emptySet()
                );
        if (hidden == null || hidden.isEmpty()) {
            return tabs;
        }
        ArrayList<Object> input = new ArrayList<>(tabs.length);
        Collections.addAll(input, tabs);
        List<Object> kept = filterNotificationList(input, hidden, ExploreTabFilter::notificationTabIdOf);
        if (kept.size() == tabs.length) {
            return tabs;
        }
        Class<?> componentType = tabs.getClass().getComponentType();
        Object[] result = (Object[]) Array.newInstance(
                componentType != null ? componentType : Object.class,
                kept.size()
        );
        for (int i = 0; i < kept.size(); i++) {
            result[i] = kept.get(i);
        }
        return result;
    }

    /**
     * Hooked into NewX's Search results tab array builder right before {@code immutableListOf}.
     * Preserves exact runtime array component type and always keeps at least one tab.
     */
    @Nullable
    public static Object[] filterSearchTabs(@Nullable Object[] tabs) {
        if (tabs == null || tabs.length <= 1) {
            return tabs;
        }
        Set<String> hidden =
                SettingsRegistry.getStringSetOrDefault(
                        "newx.navigation.hidden_search_tabs",
                        Collections.<String>emptySet()
                );
        return filterSearchTabArray(tabs, hidden, ExploreTabFilter::readSearchTabType);
    }

    /** Pure testable array-preserving Search tab filter. */
    @Nullable
    static Object[] filterSearchTabArray(
            @Nullable Object[] tabs,
            @Nullable Set<String> hiddenTabs,
            @NonNull SearchTabInspector<Object> inspector
    ) {
        if (tabs == null || tabs.length <= 1 || hiddenTabs == null || hiddenTabs.isEmpty()) {
            return tabs;
        }
        ArrayList<Object> input = new ArrayList<>(tabs.length);
        Collections.addAll(input, tabs);
        List<Object> kept = filterSearchTabList(input, hiddenTabs, inspector);
        if (kept.size() == tabs.length) {
            return tabs;
        }
        Class<?> componentType = tabs.getClass().getComponentType();
        Object[] result = (Object[]) Array.newInstance(
                componentType != null ? componentType : Object.class,
                kept.size()
        );
        for (int i = 0; i < kept.size(); i++) {
            result[i] = kept.get(i);
        }
        return result;
    }

    /**
     * Hooked at entry to NewX's Search tab pages builder so if the requested initial tab (e.g.
     * {@code Top}) is hidden, the first visible tab is selected automatically.
     */
    @Nullable
    public static Object resolveInitialSearchTab(
            @Nullable Object requestedTab,
            @Nullable List<?> availableTabs
    ) {
        return resolveInitialSearchTab(requestedTab, availableTabs, ExploreTabFilter::readSearchTabEnum);
    }

    /** Array overload for resolving the initial search tab against a filtered tab array. */
    @Nullable
    public static Object resolveInitialSearchTab(
            @Nullable Object requestedTab,
            @Nullable Object[] availableTabs
    ) {
        if (availableTabs == null || availableTabs.length == 0) {
            return requestedTab;
        }
        ArrayList<Object> list = new ArrayList<>(availableTabs.length);
        Collections.addAll(list, availableTabs);
        return resolveInitialSearchTab(requestedTab, list, ExploreTabFilter::readSearchTabEnum);
    }

    /** Patched at build time to read {@code UrpTimeline.title}. */
    @Nullable
    public static String urpTimelineTitleOf(@Nullable Object urpTimeline) {
        return null;
    }

    /** Patched at build time to read {@code UrpTimeline.scribeConfig.toString()}. */
    @Nullable
    public static String urpTimelineScribeOf(@Nullable Object urpTimeline) {
        return null;
    }

    /** Patched at build time to read {@code NotificationsTab.notificationTabType.toString()}. */
    @Nullable
    public static String notificationTabIdOf(@Nullable Object notificationTab) {
        return null;
    }

    /** Patched at build time to read {@code SearchTab.searchType} (the search tab enum). */
    @Nullable
    public static Object readSearchTabEnum(@Nullable Object searchTab) {
        return null;
    }

    /** Reads the canonical enum name of a search tab wrapper. */
    @Nullable
    public static String readSearchTabType(@Nullable Object searchTab) {
        return enumNameOf(readSearchTabEnum(searchTab));
    }

    public interface ExploreTabInspector<T> {
        @Nullable
        String titleOf(T tab);

        @Nullable
        String scribeConfigOf(T tab);
    }

    public interface NotificationTabInspector<T> {
        @Nullable
        String tabIdOf(T tab);
    }

    public interface SearchTabInspector<T> {
        @Nullable
        String tabTypeOf(T tab);
    }

    public interface SearchTabEnumExtractor<T> {
        @Nullable
        Object tabEnumOf(T tab);
    }
}
