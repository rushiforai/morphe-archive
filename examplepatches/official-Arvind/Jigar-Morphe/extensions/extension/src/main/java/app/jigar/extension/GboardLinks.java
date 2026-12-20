/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gboard: removes tracking parts from links the moment they are copied, so the clipboard, Gboard's clip history and
 * every paste carry the clean link.
 *
 * The rules are ClearURLs' (github.com/ClearURLs/Rules, LGPL-3.0): a copy ships inside the patched app, and once a
 * day the keyboard asks ClearURLs for a newer one. Only links change; any other text in the clip is left as it was.
 * Referral and affiliate codes (ClearURLs' "referral marketing" list) are kept, as ClearURLs does by default.
 */
public final class GboardLinks {
    /** Switch: clean links when copied. */
    public static final String SWITCH = "gboard_clean_links";
    /** Switch: fetch ClearURLs' newest rules once a day. */
    public static final String UPDATE = "gboard_clean_links_update";

    private static final String ASSET = "jigar/clearurls.json";
    private static final String CACHE = "jigar_clearurls.json";
    private static final String HASH_KEY = "gboard_clean_links_hash";
    private static final String CHECKED_KEY = "gboard_clean_links_checked";
    private static final String RULES_URL = "https://rules2.clearurls.xyz/data.minify.json";
    private static final String HASH_URL = "https://rules2.clearurls.xyz/rules.minify.hash";
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    /** A clip longer than this is a document, not something copied to share: left alone. */
    private static final int MAX_CLIP = 20_000;
    /** One rule gets this long on one link; a rule that runs longer is treated as not matching. */
    private static final long RULE_BUDGET_NS = 50_000_000L;
    private static final Pattern LINK = Pattern.compile("https?://[^\\s<>\"'`]+", Pattern.CASE_INSENSITIVE);

    private static volatile boolean started;
    private static volatile List<Provider> providers;
    private static volatile String lastCleaned;

    private GboardLinks() {}

    // region rules

    private static final class Provider {
        Pattern url;
        final List<Pattern> exceptions = new ArrayList<>();
        final List<Pattern> redirections = new ArrayList<>();
        final List<Pattern> raw = new ArrayList<>();
        final List<Pattern> fields = new ArrayList<>();
    }

    /** Parses ClearURLs' data file; throws if it is not one. */
    static List<Provider> parse(String json) throws Exception {
        JSONObject all = new JSONObject(json).getJSONObject("providers");
        List<Provider> list = new ArrayList<>();
        java.util.Iterator<String> names = all.keys();
        while (names.hasNext()) {
            JSONObject entry = all.getJSONObject(names.next());
            // A "complete provider" is a site ClearURLs blocks outright; a copied link to it is not ours to change.
            if (entry.optBoolean("completeProvider", false)) continue;
            try {
                Provider provider = new Provider();
                provider.url = Pattern.compile(entry.getString("urlPattern"), Pattern.CASE_INSENSITIVE);
                add(provider.exceptions, entry.optJSONArray("exceptions"), "", "");
                add(provider.redirections, entry.optJSONArray("redirections"), "", "");
                add(provider.raw, entry.optJSONArray("rawRules"), "", "");
                add(provider.fields, entry.optJSONArray("rules"), "^", "$");
                list.add(provider);
            } catch (Exception skipped) {
                // One pattern Java cannot read costs that site its cleaning, not the whole list.
            }
        }
        if (list.size() < 10) throw new IllegalStateException("only " + list.size() + " sites in the rules");
        return list;
    }

    private static void add(List<Pattern> into, JSONArray from, String before, String after) throws Exception {
        if (from == null) return;
        for (int i = 0; i < from.length(); i++) {
            into.add(Pattern.compile(before + from.getString(i) + after, Pattern.CASE_INSENSITIVE));
        }
    }

    private static List<Provider> rules(Context context) {
        List<Provider> loaded = providers;
        if (loaded != null) return loaded;
        synchronized (GboardLinks.class) {
            if (providers != null) return providers;
            try {
                File cached = new File(context.getFilesDir(), CACHE);
                if (cached.isFile()) providers = parse(read(new java.io.FileInputStream(cached)));
            } catch (Throwable error) {
                JigarLog.error(null, "Gboard link rules: the downloaded copy did not load, using the built-in one", error);
            }
            if (providers == null) {
                try {
                    providers = parse(read(context.getAssets().open(ASSET)));
                } catch (Throwable error) {
                    JigarLog.error(null, "Gboard link rules: the built-in copy did not load", error);
                    providers = new ArrayList<>();
                }
            }
            return providers;
        }
    }

    // endregion

    // region cleaning

    /** A CharSequence that gives up once its time is spent, so a slow rule cannot freeze the keyboard. */
    private static final class Budget implements CharSequence {
        private final CharSequence text;
        private final long deadline;

        Budget(CharSequence text, long deadline) {
            this.text = text;
            this.deadline = deadline;
        }

        @Override public char charAt(int index) {
            if (System.nanoTime() > deadline) throw new IllegalStateException("rule took too long");
            return text.charAt(index);
        }
        @Override public int length() { return text.length(); }
        @Override public CharSequence subSequence(int start, int end) {
            return new Budget(text.subSequence(start, end), deadline);
        }
        @Override public String toString() { return text.toString(); }
    }

    private static Matcher match(Pattern pattern, String text) {
        return pattern.matcher(new Budget(text, System.nanoTime() + RULE_BUDGET_NS));
    }

    private static boolean finds(Pattern pattern, String text) {
        try {
            return match(pattern, text).find();
        } catch (IllegalStateException slow) {
            return false;
        }
    }

    /** Every link in the text cleaned; anything else unchanged. */
    public static String clean(Context context, String text) {
        List<Provider> list = rules(context);
        if (list.isEmpty() || text == null) return text;
        Matcher links = LINK.matcher(text);
        StringBuilder out = new StringBuilder();
        int last = 0;
        boolean changed = false;
        while (links.find()) {
            String link = links.group();
            // A link at the end of a sentence keeps its full stop or bracket outside the cleaning.
            int end = link.length();
            while (end > 0 && ".,;:!?)]}".indexOf(link.charAt(end - 1)) >= 0) end--;
            String trail = link.substring(end);
            String clean = cleanLink(list, link.substring(0, end), 0) + trail;
            out.append(text, last, links.start()).append(clean);
            last = links.end();
            if (!clean.equals(link)) changed = true;
        }
        if (!changed) return text;
        return out.append(text.substring(last)).toString();
    }

    private static String cleanLink(List<Provider> list, String url, int depth) {
        for (Provider provider : list) {
            if (!finds(provider.url, url)) continue;
            boolean excepted = false;
            for (Pattern exception : provider.exceptions) {
                if (finds(exception, url)) { excepted = true; break; }
            }
            if (excepted) continue;
            // A wrapped link (youtube.com/redirect?q=..., l.instagram.com/?u=...) becomes the link it wraps.
            for (Pattern redirection : provider.redirections) {
                try {
                    Matcher found = match(redirection, url);
                    if (found.find() && found.groupCount() >= 1 && found.group(1) != null && depth < 3) {
                        String target = Uri.decode(found.group(1));
                        if (target.startsWith("http://") || target.startsWith("https://")) {
                            return cleanLink(list, target, depth + 1);
                        }
                    }
                } catch (IllegalStateException slow) {
                    // treated as no match
                }
            }
            for (Pattern raw : provider.raw) {
                try {
                    url = match(raw, url).replaceAll("");
                } catch (IllegalStateException slow) {
                    // treated as no match
                }
            }
            url = dropFields(url, provider.fields);
        }
        return url;
    }

    /** Removes the query and fragment fields whose name a rule matches; the rest of the link is kept as written. */
    private static String dropFields(String url, List<Pattern> fields) {
        if (fields.isEmpty()) return url;
        int hash = url.indexOf('#');
        String fragment = hash >= 0 ? url.substring(hash + 1) : null;
        String head = hash >= 0 ? url.substring(0, hash) : url;
        int question = head.indexOf('?');
        String query = question >= 0 ? head.substring(question + 1) : null;
        String base = question >= 0 ? head.substring(0, question) : head;
        String newQuery = query == null ? null : keep(query, fields);
        String newFragment = fragment == null || !fragment.contains("=") ? fragment : keep(fragment, fields);
        StringBuilder out = new StringBuilder(base);
        if (newQuery != null && !newQuery.isEmpty()) out.append('?').append(newQuery);
        if (newFragment != null && !newFragment.isEmpty()) out.append('#').append(newFragment);
        return out.toString();
    }

    private static String keep(String part, List<Pattern> fields) {
        StringBuilder kept = new StringBuilder();
        for (String pair : part.split("&")) {
            if (pair.isEmpty()) continue;
            int equals = pair.indexOf('=');
            String name = Uri.decode(equals >= 0 ? pair.substring(0, equals) : pair);
            boolean drop = false;
            for (Pattern field : fields) {
                try {
                    if (match(field, name).matches()) { drop = true; break; }
                } catch (IllegalStateException slow) {
                    // treated as no match
                }
            }
            if (drop) continue;
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        return kept.toString();
    }

    // endregion

    // region clipboard

    /**
     * Called from Gboard's flag lookup, which runs in the keyboard as soon as it starts: listens for new clips once
     * per process. Android lets only the selected keyboard read the clipboard in the background, so cleaning works
     * while Gboard (Jigar) is the keyboard in use.
     */
    public static void start() {
        if (started) return;
        try {
            final Context context = JigarLog.application();
            if (context == null) return;
            started = true;
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    final ClipboardManager clipboard =
                            (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (clipboard == null) return;
                    clipboard.addPrimaryClipChangedListener(() -> onClip(context, clipboard));
                } catch (Throwable error) {
                    JigarLog.error(null, "Gboard link cleaning could not start", error);
                }
            });
            new Thread(() -> update(context), "jigar-link-rules").start();
        } catch (Throwable error) {
            JigarLog.error(null, "Gboard link cleaning could not start", error);
        }
    }

    /**
     * Replaces Gboard's own read of the clipboard (the read that feeds its paste suggestion and its clip history):
     * the clip comes back with its links cleaned, so the keyboard never shows or stores the tracked link.
     */
    public static ClipData primaryClip(ClipboardManager clipboard) {
        ClipData clip = clipboard.getPrimaryClip();
        try {
            if (clip == null || clip.getItemCount() != 1 || !JigarSwitches.imo(SWITCH, true)) return clip;
            ClipDescription description = clip.getDescription();
            if (sensitive(description)) return clip;
            CharSequence raw = clip.getItemAt(0).getText();
            if (raw == null || raw.length() == 0 || raw.length() > MAX_CLIP) return clip;
            String text = raw.toString();
            if (!LINK.matcher(text).find()) return clip;
            Context context = JigarLog.application();
            if (context == null) return clip;
            String clean = clean(context, text);
            if (clean.equals(text)) return clip;
            return new ClipData(new ClipDescription(description == null ? null : description.getLabel(),
                    new String[] {ClipDescription.MIMETYPE_TEXT_PLAIN}), new ClipData.Item(clean));
        } catch (Throwable error) {
            JigarLog.error(null, "Gboard link cleaning failed", error);
            return clip;
        }
    }

    private static void onClip(final Context context, final ClipboardManager clipboard) {
        try {
            if (!JigarSwitches.imo(SWITCH, true)) return;
            final ClipData clip = clipboard.getPrimaryClip();
            if (clip == null || clip.getItemCount() != 1) return;
            final ClipDescription description = clip.getDescription();
            if (sensitive(description)) return;
            CharSequence raw = clip.getItemAt(0).getText();
            if (raw == null || raw.length() == 0 || raw.length() > MAX_CLIP) return;
            final String text = raw.toString();
            if (text.equals(lastCleaned) || !LINK.matcher(text).find()) return;
            new Thread(() -> {
                try {
                    String clean = clean(context, text);
                    if (clean.equals(text)) return;
                    lastCleaned = clean;
                    CharSequence label = description == null ? null : description.getLabel();
                    clipboard.setPrimaryClip(ClipData.newPlainText(label, clean));
                    JigarLog.debug("gboard links: cleaned a copied link");
                    forgetOriginal(context, text);
                } catch (Throwable error) {
                    JigarLog.error(null, "Gboard link cleaning failed", error);
                }
            }, "jigar-link-clean").start();
        } catch (Throwable error) {
            JigarLog.error(null, "Gboard link cleaning failed", error);
        }
    }

    private static boolean sensitive(ClipDescription description) {
        if (description == null) return false;
        PersistableBundle extras = description.getExtras();
        return extras != null && (extras.getBoolean("android.content.extra.IS_SENSITIVE", false)
                || extras.getBoolean("android.content.extra.IS_REMOTE_DEVICE", false));
    }

    /**
     * Gboard saves the link it saw first; the clean copy arrives a moment later. Removes the tracked one from the
     * clip history (never a pinned clip), twice, since Gboard may store it after this runs.
     */
    private static void forgetOriginal(final Context context, final String original) {
        final Handler handler = new Handler(Looper.getMainLooper());
        Runnable delete = () -> new Thread(() -> {
            try {
                Uri clips = new Uri.Builder().scheme("content")
                        .authority(context.getPackageName() + ".clipboard_content").appendPath("clips").build();
                context.getContentResolver().delete(clips, "text = ? AND (item_type & 1) = 0", new String[] {original});
            } catch (Throwable error) {
                JigarLog.error(null, "Gboard link cleaning: could not tidy the clip history", error);
            }
        }, "jigar-link-history").start();
        handler.postDelayed(delete, 1_500L);
        handler.postDelayed(delete, 6_000L);
    }

    // endregion

    // region daily update

    /**
     * Once a day: reads ClearURLs' 64-character fingerprint, downloads the rules only when it changed, and keeps
     * them only if they match that fingerprint and load. Any failure keeps the rules already in use.
     */
    private static void update(Context context) {
        try {
            if (!JigarSwitches.imo(UPDATE, true)) return;
            android.content.SharedPreferences store = JigarPrefs.store(context);
            long now = System.currentTimeMillis();
            if (now - store.getLong(CHECKED_KEY, 0L) < DAY_MS) return;
            String hash = new String(fetch(HASH_URL, 1024), StandardCharsets.UTF_8).trim().toLowerCase(Locale.ROOT);
            if (!hash.matches("[0-9a-f]{64}")) throw new IllegalStateException("unexpected fingerprint");
            if (!hash.equals(store.getString(HASH_KEY, ""))) {
                byte[] data = fetch(RULES_URL, 2 * 1024 * 1024);
                if (!hash.equals(sha256(data))) throw new IllegalStateException("rules do not match their fingerprint");
                List<Provider> fresh = parse(new String(data, StandardCharsets.UTF_8));
                File target = new File(context.getFilesDir(), CACHE);
                File temp = new File(context.getFilesDir(), CACHE + ".new");
                try (FileOutputStream out = new FileOutputStream(temp)) {
                    out.write(data);
                }
                if (!temp.renameTo(target)) throw new IllegalStateException("could not save the rules");
                providers = fresh;
                store.edit().putString(HASH_KEY, hash).apply();
                JigarLog.debug("gboard links: rules updated, " + fresh.size() + " sites");
            }
            store.edit().putLong(CHECKED_KEY, now).apply();
        } catch (Throwable error) {
            JigarLog.debug("gboard links: rule update skipped (" + error.getMessage() + ")");
        }
    }

    private static byte[] fetch(String address, int limit) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(15_000);
        connection.setReadTimeout(15_000);
        connection.setInstanceFollowRedirects(true);
        try {
            if (connection.getResponseCode() != 200) throw new IllegalStateException("HTTP " + connection.getResponseCode());
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                    if (out.size() > limit) throw new IllegalStateException("file too large");
                }
                return out.toByteArray();
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String sha256(byte[] data) throws Exception {
        StringBuilder hex = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(data)) hex.append(String.format(Locale.ROOT, "%02x", b));
        return hex.toString();
    }

    private static String read(InputStream in) throws Exception {
        try (InputStream stream = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = stream.read(buffer)) != -1) out.write(buffer, 0, read);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    // endregion
}
