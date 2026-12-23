/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushtumblr.extension.shared;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The generated tables, for a test outside this package. */
public final class L10nTablesForTests {
    private L10nTablesForTests() {
    }

    /** The table for a tag as L10nTranslations keys it ("de", "pt-rbr", "in"), or null. */
    public static Map<String, String> of(String language) {
        return L10nTranslations.of(language);
    }

    /**
     * Each shipped language as a resource qualifier and its table's tag ("pt-rBR", "pt-rbr"), after
     * [first] with no table of their own ("en"), so a language added later is in every test at once.
     */
    public static String[][] shipped(String... first) {
        List<String[]> languages = new ArrayList<>();
        for (String qualifier : first) languages.add(new String[]{qualifier, null});
        for (String tag : L10nTranslations.LANGUAGES) languages.add(new String[]{qualifier(tag), tag});
        return languages.toArray(new String[0][]);
    }

    private static String qualifier(String tag) {
        // aapt2 takes Indonesian's old code only with a region.
        if (tag.equals("in")) return "in-rID";
        int region = tag.indexOf("-r");
        return region < 0 ? tag : tag.substring(0, region + 2) + tag.substring(region + 2).toUpperCase(Locale.ROOT);
    }
}
