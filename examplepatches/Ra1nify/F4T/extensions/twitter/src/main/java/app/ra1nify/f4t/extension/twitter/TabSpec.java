package app.ra1nify.f4t.extension.twitter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Persistent descriptor for one customizable Home tab (either one of the 4 default
 * tabs or a user-added Twitter List tab, up to MAX_LIST_TABS=10).
 */
final class TabSpec {

    static final String TYPE_DEFAULT = "default";
    static final String TYPE_LIST = "list";
    static final int MAX_LIST_TABS = 10;

    static final int PAGE_TIMELINE = 1;
    static final int PAGE_MEDIA = 2;
    static final int PAGE_MENTIONS = 3;
    static final int PAGE_SEARCH = 4;
    static final int PAGE_MESSAGES = 5;
    static final int PAGE_COMMUNITIES = 6;

    static final String[] PICKER_ICON_KEYS = {
            "HOME", "PHOTO", "AT", "SEARCH", "LIST_BULLET",
            "HEART", "BOOKMARK", "FEATHER", "PERSON", "PERSON_2", "GRID_2X2",
            "BAR_CHART", "BUBBLE_LEFT", "LETTER"
    };

    String id;
    String type;
    int pageIndex;
    String listId;
    // Legacy single-language name: fallback for list tabs and pre-migration data.
    String name;
    // Per-language custom names keyed by resolved lang ("en-US" / "zh-CN").
    // Key present with "" means icon-only in that language; absent means unset.
    final Map<String, String> namesByLang = new LinkedHashMap<>();
    String iconKey;
    boolean hidden;

    TabSpec(String id, String type, int pageIndex, String listId,
            String name, String iconKey, boolean hidden) {
        this.id = id != null ? id : "";
        this.type = type != null ? type : TYPE_DEFAULT;
        this.pageIndex = pageIndex;
        this.listId = listId != null ? listId : "";
        this.name = name != null ? name : "";
        this.iconKey = iconKey != null ? iconKey : "LIST_BULLET";
        this.hidden = hidden;
    }

    boolean isList() {
        return TYPE_LIST.equals(type);
    }

    TabSpec copy() {
        TabSpec out = new TabSpec(id, type, pageIndex, listId, name, iconKey, hidden);
        out.namesByLang.putAll(namesByLang);
        return out;
    }

    static String defaultKeyForPage(int pageIndex) {
        switch (pageIndex) {
            case PAGE_TIMELINE:
                return "timeline";
            case PAGE_MEDIA:
                return "media";
            case PAGE_MENTIONS:
                return "mentions";
            case PAGE_SEARCH:
                return "search";
            case PAGE_MESSAGES:
                return "messages";
            case PAGE_COMMUNITIES:
                return "communities";
            default:
                return "";
        }
    }

    String localizedDefaultName() {
        String key = defaultKeyForPage(pageIndex);
        return HarpyI18n.t("tab." + key, key);
    }

    /** Name for the currently resolved language; "" means icon-only there. */
    String displayName() {
        String lang = HarpyI18n.getResolvedLang();
        if (namesByLang.containsKey(lang)) {
            String value = namesByLang.get(lang);
            return value != null ? value : "";
        }
        String legacy = name != null ? name : "";
        if (isList()) {
            return legacy;
        }
        if (!namesByLang.isEmpty()) {
            // Customized/migrated in another language only: fall back to default.
            return localizedDefaultName();
        }
        if (legacy.isEmpty() || legacy.equalsIgnoreCase(defaultKeyForPage(pageIndex))) {
            return localizedDefaultName();
        }
        return legacy;
    }

    void setNameForCurrentLang(String value) {
        namesByLang.put(HarpyI18n.getResolvedLang(), value != null ? value : "");
    }

    /**
     * One-time migration of the legacy single name into per-language buckets.
     * List names are language-independent, so they seed every bucket; a default
     * tab's custom legacy name seeds only the currently resolved language.
     * Returns true when any bucket was created.
     */
    boolean migrateLegacyNames() {
        if (!namesByLang.isEmpty()) return false;
        String legacy = name != null ? name : "";
        if (isList()) {
            namesByLang.put(HarpyI18n.LANG_EN_US, legacy);
            namesByLang.put(HarpyI18n.LANG_ZH_CN, legacy);
            return true;
        }
        if (!legacy.isEmpty() && legacy.equalsIgnoreCase(defaultKeyForPage(pageIndex))) {
            return false;
        }
        namesByLang.put(HarpyI18n.getResolvedLang(), legacy);
        return true;
    }

    static boolean migrateLegacyNames(List<TabSpec> specs) {
        boolean changed = false;
        if (specs == null) return false;
        for (TabSpec spec : specs) {
            if (spec != null && spec.migrateLegacyNames()) {
                changed = true;
            }
        }
        return changed;
    }

    static List<TabSpec> defaults() {
        List<TabSpec> list = new ArrayList<>();
        list.add(new TabSpec("timeline", TYPE_DEFAULT, PAGE_TIMELINE, "", "timeline", "HOME", false));
        list.add(new TabSpec("media", TYPE_DEFAULT, PAGE_MEDIA, "", "media", "PHOTO", false));
        list.add(new TabSpec("mentions", TYPE_DEFAULT, PAGE_MENTIONS, "", "mentions", "AT", false));
        list.add(new TabSpec("search", TYPE_DEFAULT, PAGE_SEARCH, "", "search", "SEARCH", false));
        list.add(new TabSpec("communities", TYPE_DEFAULT, PAGE_COMMUNITIES, "", "communities", "PERSON_2", false));
        list.add(new TabSpec("messages", TYPE_DEFAULT, PAGE_MESSAGES, "", "messages", "BUBBLE_LEFT", false));
        return list;
    }

    static int countListTabs(List<TabSpec> specs) {
        int count = 0;
        if (specs != null) {
            for (TabSpec spec : specs) {
                if (spec != null && spec.isList()) count++;
            }
        }
        return count;
    }

    static HarpyIcons.Icon resolveIcon(String key) {
        if (key == null || "AT".equals(key) || "LETTER".equals(key)) return null;
        try {
            return HarpyIcons.Icon.valueOf(key);
        } catch (Throwable ignored) {
            return HarpyIcons.Icon.LIST_BULLET;
        }
    }

    static String resolveGlyph(TabSpec spec) {
        if (spec == null) return "#";
        if ("AT".equals(spec.iconKey)) return "@";
        if ("LETTER".equals(spec.iconKey)) {
            String trimmed = spec.displayName().trim();
            return trimmed.isEmpty() ? "#" : trimmed.substring(0, 1).toUpperCase(java.util.Locale.ROOT);
        }
        return "#";
    }

    static String toJson(List<TabSpec> specs) {
        try {
            JSONArray array = new JSONArray();
            if (specs != null) {
                for (TabSpec s : specs) {
                    JSONObject obj = new JSONObject();
                    obj.put("id", s.id);
                    obj.put("type", s.type);
                    obj.put("pageIndex", s.pageIndex);
                    obj.put("listId", s.listId);
                    obj.put("name", s.name);
                    JSONObject names = new JSONObject();
                    for (Map.Entry<String, String> e : s.namesByLang.entrySet()) {
                        names.put(e.getKey(), e.getValue() != null ? e.getValue() : "");
                    }
                    obj.put("names", names);
                    obj.put("iconKey", s.iconKey);
                    obj.put("hidden", s.hidden);
                    array.put(obj);
                }
            }
            return array.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    static List<TabSpec> fromJson(String json, int legacyHiddenMask) {
        if (json != null && !json.isEmpty()) {
            try {
                JSONArray array = new JSONArray(json);
                List<TabSpec> parsed = new ArrayList<>();
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.optJSONObject(i);
                    if (obj == null) continue;
                    String id = obj.optString("id", "");
                    String type = obj.optString("type", TYPE_DEFAULT);
                    int pageIdx = obj.optInt("pageIndex", -1);
                    String listId = obj.optString("listId", "");
                    String name = obj.optString("name", "");
                    String iconKey = obj.optString("iconKey", "LIST_BULLET");
                    boolean hidden = obj.optBoolean("hidden", false);
                    if (TYPE_LIST.equals(type)) {
                        if (listId.isEmpty()) continue;
                    } else {
                        if (pageIdx < PAGE_TIMELINE || pageIdx > PAGE_COMMUNITIES) continue;
                    }
                    TabSpec parsedSpec = new TabSpec(id, type, pageIdx, listId, name, iconKey, hidden);
                    JSONObject names = obj.optJSONObject("names");
                    if (names != null) {
                        Iterator<String> keys = names.keys();
                        while (keys.hasNext()) {
                            String langKey = keys.next();
                            if (langKey != null && !langKey.isEmpty()) {
                                parsedSpec.namesByLang.put(langKey, names.optString(langKey, ""));
                            }
                        }
                    }
                    parsed.add(parsedSpec);
                }
                if (!parsed.isEmpty()) {
                    boolean hasMessages = false;
                    for (TabSpec spec : parsed) {
                        if (!spec.isList() && spec.pageIndex == PAGE_MESSAGES) {
                            hasMessages = true;
                            break;
                        }
                    }
                    if (!hasMessages) {
                        parsed.add(new TabSpec("messages", TYPE_DEFAULT, PAGE_MESSAGES, "",
                                "messages", "BUBBLE_LEFT", false));
                    }
                    boolean hasCommunities = false;
                    for (TabSpec spec : parsed) {
                        if (!spec.isList() && spec.pageIndex == PAGE_COMMUNITIES) {
                            hasCommunities = true;
                            break;
                        }
                    }
                    if (!hasCommunities) {
                        parsed.add(new TabSpec("communities", TYPE_DEFAULT, PAGE_COMMUNITIES, "",
                                "communities", "PERSON_2", false));
                    }
                    return parsed;
                }
            } catch (Throwable ignored) {
            }
        }
        List<TabSpec> defs = defaults();
        for (TabSpec spec : defs) {
            if (spec.pageIndex != PAGE_TIMELINE) {
                spec.hidden = (legacyHiddenMask & (1 << spec.pageIndex)) != 0;
            }
        }
        return defs;
    }
}
