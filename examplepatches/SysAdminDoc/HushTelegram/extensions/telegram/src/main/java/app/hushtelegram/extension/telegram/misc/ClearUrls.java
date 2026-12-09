/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;

/**
 * Link cleaning by the ClearURLs rule list ({@link ClearUrlsData}), the way the ClearURLs add-on reads
 * it: a provider whose address pattern matches a link, and none of whose exceptions do, has its raw
 * rules cut out of the link and every query tag its rules or referral rules name removed. Its
 * redirections say where a link that only redirects really goes. A provider the list marks complete
 * (one the add-on blocks outright) is never blocked here; its redirections still count.
 *
 * <p>Nothing is fetched: the list is the one the build carries, or a rules file in the same format
 * picked from the phone (#142), which then takes its place until Use the built-in list. A pattern
 * this phone's regex engine refuses is skipped, its provider kept. Links longer than
 * {@link #LONGEST} are left alone, so no rule runs long over one.
 *
 * <p>A picked file is held to more. It has to be a ClearURLs list within {@link #FILE_BYTES},
 * {@link #MOST_SITES} sites and {@link #MOST_PATTERNS} patterns; a pattern longer than
 * {@link #PATTERN_LENGTH}, or one {@link PatternGuard} says could run long, is skipped and
 * counted. Its rules run only on links up to {@link #LONGEST_PICKED}, each pattern is timed, one
 * that takes over {@link #SLOW_NANOS} is set aside for the rest of the session, and a link whose
 * patterns have taken {@link #BUDGET_NANOS} in all is cleaned no further.
 */
public final class ClearUrls {
    private ClearUrls() {}

    /** The longest link the rules run over. */
    static final int LONGEST = 4096;
    /** How many redirects deep one link is followed. */
    static final int HOPS = 3;

    /** Where a picked rules file is kept, in Telegram's own files that aren't backed up. */
    static final String FILE = "hushtelegram_clearurls.json";
    /** The first line of the kept file, before its site and skipped counts. */
    private static final String HEADER = "hushtelegram-clearurls 1";
    /** The largest rules file read. ClearURLs' own data.min.json is about a tenth of this. */
    static final int FILE_BYTES = 1024 * 1024;
    static final int MOST_SITES = 2000;
    static final int MOST_PATTERNS = 20_000;
    static final int PATTERN_LENGTH = 1000;
    /** The longest link a picked file's rules run over. */
    static final int LONGEST_PICKED = 1 << PatternGuard.LINK_BITS;
    /** One pattern of a picked file taking longer than this on one link is set aside. */
    static final long SLOW_NANOS = 20_000_000L;
    /** A link a picked file's patterns have spent this long on is cleaned no further. */
    static final long BUDGET_NANOS = 100_000_000L;
    /** The time a picked file's patterns are measured with. */
    static LongSupplier clock = System::nanoTime;

    /** The lists a provider's patterns come in, in the order the file gives them. */
    private static final String[] LISTS = {"rules", "referralMarketing", "rawRules", "exceptions", "redirections"};

    static final class Provider {
        final String name;
        final Pattern address;
        final List<Pattern> exceptions;
        final List<Pattern> tags;
        final List<Pattern> raw;
        final List<Pattern> redirections;

        Provider(String name, Pattern address, List<Pattern> exceptions, List<Pattern> tags, List<Pattern> raw,
                 List<Pattern> redirections) {
            this.name = name;
            this.address = address;
            this.exceptions = exceptions;
            this.tags = tags;
            this.raw = raw;
            this.redirections = redirections;
        }

        boolean covers(String link) {
            return covers(Run.UNTIMED, link);
        }

        boolean covers(Run run, String link) {
            if (!run.find(address, link)) return false;
            for (Pattern exception : exceptions) if (run.find(exception, link)) return false;
            return !run.stopped();
        }
    }

    /** The providers, read once, and how many patterns were refused or skipped. */
    public static final class Rules {
        final List<Provider> providers;
        final int refused;
        /** Read from a picked file, whose patterns are timed. */
        final boolean picked;
        /** A picked file's patterns that took too long once, skipped from then on. */
        final Set<Pattern> slow = Collections.newSetFromMap(new ConcurrentHashMap<>());

        Rules(List<Provider> providers, int refused) {
            this(providers, refused, false);
        }

        Rules(List<Provider> providers, int refused, boolean picked) {
            this.providers = providers;
            this.refused = refused;
            this.picked = picked;
        }

        int longest() {
            return picked ? LONGEST_PICKED : LONGEST;
        }
    }

    /**
     * One link's pass over the rules. A picked file's patterns are timed: one that runs long is set
     * aside, and once the link has used its budget nothing more matches.
     */
    static final class Run {
        static final Run UNTIMED = new Run(null);

        @Nullable private final Rules timed;
        private long spent;
        private boolean stopped;

        Run(@Nullable Rules timed) {
            this.timed = timed;
        }

        static Run over(Rules rules) {
            return rules.picked ? new Run(rules) : UNTIMED;
        }

        boolean stopped() {
            return stopped;
        }

        boolean find(Pattern pattern, String text) {
            if (timed == null) return pattern.matcher(text).find();
            if (skips(pattern)) return false;
            long start = clock.getAsLong();
            boolean found = pattern.matcher(text).find();
            took(pattern, start);
            return found && !stopped;
        }

        boolean matches(Pattern pattern, String text) {
            if (timed == null) return pattern.matcher(text).matches();
            if (skips(pattern)) return false;
            long start = clock.getAsLong();
            boolean matched = pattern.matcher(text).matches();
            took(pattern, start);
            return matched && !stopped;
        }

        String cut(Pattern pattern, String text) {
            if (timed == null) return pattern.matcher(text).replaceAll("");
            if (skips(pattern)) return text;
            long start = clock.getAsLong();
            String cut = pattern.matcher(text).replaceAll("");
            took(pattern, start);
            return stopped ? text : cut;
        }

        /** A matcher that found [pattern] in [text], or null. */
        @Nullable
        Matcher found(Pattern pattern, String text) {
            Matcher matcher = pattern.matcher(text);
            if (timed == null) return matcher.find() ? matcher : null;
            if (skips(pattern)) return null;
            long start = clock.getAsLong();
            boolean found = matcher.find();
            took(pattern, start);
            return found && !stopped ? matcher : null;
        }

        private boolean skips(Pattern pattern) {
            return stopped || timed.slow.contains(pattern);
        }

        private void took(Pattern pattern, long start) {
            long took = clock.getAsLong() - start;
            spent += took;
            if (took > SLOW_NANOS && timed.slow.add(pattern)) {
                HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "ClearURLs file patterns set aside as slow");
                Logger.printInfo(() -> "ClearURLs file pattern set aside after " + took / 1_000_000L + " ms");
            }
            if (spent > BUDGET_NANOS && !stopped) {
                stopped = true;
                HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "links the ClearURLs file ran out of time on");
            }
        }
    }

    private static volatile Rules rules;

    /** The rules in use: a picked file's when there's one, else the built-in list. */
    static Rules rules() {
        Rules read = rules;
        if (read != null) return read;
        synchronized (ClearUrls.class) {
            if (rules == null) {
                Rules made = kept(Utils.getContext());
                if (made == null) {
                    made = read(ClearUrlsData.json());
                    // Android's regex engine isn't desktop Java's: a pattern it refuses shows in Diagnostics.
                    for (int i = 0; i < made.refused; i++) {
                        HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "ClearURLs patterns this phone refused");
                    }
                }
                rules = made;
            }
            return rules;
        }
    }

    /** Drops the rules read so far, as a new process would start without them. */
    static void forgetForTests() {
        synchronized (ClearUrls.class) {
            rules = null;
        }
    }

    /** The providers of a list in ClearURLs' format. A list that can't be read gives none. */
    static Rules read(String json) {
        return read(json, false);
    }

    private static Rules read(String json, boolean picked) {
        List<Provider> providers = new ArrayList<>();
        int[] refused = {0};
        try {
            JSONObject list = new JSONObject(json);
            refused[0] += list.optInt("hushtelegramSkipped", 0);
            JSONObject all = list.getJSONObject("providers");
            for (Iterator<String> names = all.keys(); names.hasNext(); ) {
                String name = names.next();
                JSONObject provider = all.optJSONObject(name);
                if (provider == null) continue;
                Pattern address = compile(provider.optString("urlPattern", ""), refused);
                if (address == null) continue;
                List<Pattern> tags = new ArrayList<>();
                for (String rule : strings(provider, "rules")) add(tags, tag(rule), refused);
                for (String rule : strings(provider, "referralMarketing")) add(tags, tag(rule), refused);
                List<Pattern> raw = new ArrayList<>();
                for (String rule : strings(provider, "rawRules")) add(raw, rule, refused);
                List<Pattern> exceptions = new ArrayList<>();
                for (String rule : strings(provider, "exceptions")) add(exceptions, rule, refused);
                List<Pattern> redirections = new ArrayList<>();
                for (String rule : strings(provider, "redirections")) add(redirections, rule, refused);
                providers.add(new Provider(name, address, exceptions, tags, raw, redirections));
            }
        } catch (Exception unreadable) {
            return new Rules(Collections.emptyList(), refused[0] + 1, picked);
        }
        return new Rules(Collections.unmodifiableList(providers), refused[0], picked);
    }

    /** A tag rule as it runs: it has to match a whole tag name. */
    private static String tag(String rule) {
        return "^(?:" + rule + ")$";
    }

    private static List<String> strings(JSONObject provider, String key) {
        JSONArray array = provider.optJSONArray(key);
        List<String> result = new ArrayList<>();
        if (array == null) return result;
        for (int i = 0; i < array.length(); i++) {
            String value = array.optString(i, "");
            if (!value.isEmpty()) result.add(value);
        }
        return result;
    }

    private static void add(List<Pattern> into, String regex, int[] refused) {
        Pattern pattern = compile(regex, refused);
        if (pattern != null) into.add(pattern);
    }

    @Nullable
    private static Pattern compile(String regex, int[] refused) {
        if (regex.isEmpty()) {
            refused[0]++;
            return null;
        }
        try {
            return Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        } catch (IllegalArgumentException refusedHere) {
            // A pattern Android's ICU refuses (PatternSyntaxException is one of these).
            refused[0]++;
            return null;
        }
    }

    /** How picking a rules file went. */
    public enum Loaded { LOADED, NOT_A_LIST, TOO_LARGE, FAILED }

    /** How picking a rules file went, and what the list then holds. */
    public static final class Picked {
        public final Loaded result;
        public final int sites;
        public final int skipped;

        Picked(Loaded result, int sites, int skipped) {
            this.result = result;
            this.sites = sites;
            this.skipped = skipped;
        }
    }

    /** What a picked file reads as: its rules, the text kept for them, and the patterns skipped. */
    static final class Reading {
        final Rules rules;
        final String kept;
        final int skipped;

        Reading(Rules rules, String kept, int skipped) {
            this.rules = rules;
            this.kept = kept;
            this.skipped = skipped;
        }
    }

    /** A file past the caps on sites or patterns. */
    static final class TooLarge extends Exception {
        TooLarge() {
            super(null, null, false, false);
        }
    }

    /**
     * Reads [json] as a rules file someone picked, keeping only the patterns that pass, or null when
     * it isn't a ClearURLs list with at least one site that does.
     */
    @Nullable
    static Reading readPicked(String json) throws TooLarge {
        try {
            JSONObject all = new JSONObject(json).getJSONObject("providers");
            if (all.length() > MOST_SITES) throw new TooLarge();
            JSONObject keep = new JSONObject();
            Map<String, BitSet> known = new HashMap<>();
            int skipped = 0;
            int patterns = 0;
            for (Iterator<String> names = all.keys(); names.hasNext(); ) {
                String name = names.next();
                JSONObject provider = all.optJSONObject(name);
                if (provider == null) continue;
                Object address = provider.opt("urlPattern");
                patterns++;
                if (!(address instanceof String) || !safe((String) address, known)) {
                    skipped++;
                    continue;
                }
                JSONObject kept = new JSONObject();
                kept.put("urlPattern", address);
                for (String list : LISTS) {
                    JSONArray rules = provider.optJSONArray(list);
                    if (rules == null) continue;
                    patterns += rules.length();
                    if (patterns > MOST_PATTERNS) throw new TooLarge();
                    boolean tags = list.equals("rules") || list.equals("referralMarketing");
                    JSONArray good = new JSONArray();
                    for (int i = 0; i < rules.length(); i++) {
                        Object rule = rules.opt(i);
                        if (!(rule instanceof String) || !safe(tags ? tag((String) rule) : (String) rule, known)) {
                            skipped++;
                            continue;
                        }
                        good.put(rule);
                    }
                    if (good.length() > 0) kept.put(list, good);
                }
                keep.put(name, kept);
            }
            if (keep.length() == 0) return null;
            String kept = new JSONObject().put("hushtelegramSkipped", skipped).put("providers", keep).toString();
            Rules read = read(kept, true);
            return read.providers.isEmpty() ? null : new Reading(read, kept, skipped);
        } catch (JSONException notAList) {
            return null;
        }
    }

    /** Whether a picked file's [regex] is one to run: short enough, read by this phone, and quick. */
    private static boolean safe(String regex, Map<String, BitSet> known) {
        if (regex.isEmpty() || regex.length() > PATTERN_LENGTH) return false;
        try {
            Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        } catch (IllegalArgumentException refusedHere) {
            return false;
        }
        return !PatternGuard.couldStall(regex, known);
    }

    /**
     * Reads the rules file at [source] and keeps it as the list in use. Run it off the main thread:
     * it reads and checks the whole file. Nothing is fetched, and a file that doesn't read leaves the
     * list in use as it was.
     */
    public static Picked pick(Context context, Uri source) {
        String json;
        try (InputStream in = context.getContentResolver().openInputStream(source)) {
            if (in == null) return new Picked(Loaded.FAILED, 0, 0);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[64 * 1024];
            for (int read; (read = in.read(buffer)) != -1; ) {
                if (bytes.size() + read > FILE_BYTES) return new Picked(Loaded.TOO_LARGE, 0, 0);
                bytes.write(buffer, 0, read);
            }
            json = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException failure) {
            Logger.printException(() -> "Could not read the ClearURLs file", failure);
            return new Picked(Loaded.FAILED, 0, 0);
        }
        // A byte order mark some editors write isn't JSON.
        if (!json.isEmpty() && json.charAt(0) == (char) 0xfeff) json = json.substring(1);
        Reading reading;
        try {
            reading = readPicked(json);
        } catch (TooLarge tooLarge) {
            return new Picked(Loaded.TOO_LARGE, 0, 0);
        }
        if (reading == null) return new Picked(Loaded.NOT_A_LIST, 0, 0);
        int sites = reading.rules.providers.size();
        synchronized (ClearUrls.class) {
            if (!keep(context, HEADER + " " + sites + " " + reading.skipped + "\n" + reading.kept)) {
                return new Picked(Loaded.FAILED, 0, 0);
            }
            rules = reading.rules;
        }
        return new Picked(Loaded.LOADED, sites, reading.skipped);
    }

    /** Forgets a picked file: the built-in list is used from the next link on. */
    public static boolean useBuiltIn(Context context) {
        synchronized (ClearUrls.class) {
            File file = file(context);
            boolean gone = !file.exists() || file.delete();
            rules = null;
            return gone;
        }
    }

    /**
     * The picked file's site and skipped counts, read from its first line only, or null with no
     * file: the settings page asks without reading the whole list.
     */
    @Nullable
    public static int[] pickedCounts(@Nullable Context context) {
        if (context == null) return null;
        File file = file(context);
        if (!file.isFile()) return null;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String[] header = String.valueOf(in.readLine()).split(" ");
            if (header.length != 4 || !(header[0] + " " + header[1]).equals(HEADER)) return null;
            return new int[]{Integer.parseInt(header[2]), Integer.parseInt(header[3])};
        } catch (IOException | RuntimeException unreadable) {
            return null;
        }
    }

    private static File file(Context context) {
        return new File(context.getNoBackupFilesDir(), FILE);
    }

    /** Writes [text] as the kept file, replacing the old one whole. */
    private static boolean keep(Context context, String text) {
        File file = file(context);
        File part = new File(file.getPath() + ".part");
        try (FileOutputStream out = new FileOutputStream(part)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
            out.getFD().sync();
        } catch (IOException failure) {
            Logger.printException(() -> "Could not keep the ClearURLs file", failure);
            part.delete();
            return false;
        }
        if (part.renameTo(file) || file.delete() && part.renameTo(file)) return true;
        part.delete();
        return false;
    }

    /** The kept file's rules, or null when there's none or it doesn't read. */
    @Nullable
    private static Rules kept(@Nullable Context context) {
        if (context == null) return null;
        File file = file(context);
        if (!file.isFile()) return null;
        String text;
        try (InputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[64 * 1024];
            for (int read; (read = in.read(buffer)) != -1; ) bytes.write(buffer, 0, read);
            text = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException failure) {
            HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "ClearURLs file unreadable, built-in list used");
            return null;
        }
        int line = text.indexOf('\n');
        Rules read = line < 0 || !text.startsWith(HEADER) ? null : read(text.substring(line + 1), true);
        if (read == null || read.providers.isEmpty()) {
            HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "ClearURLs file unreadable, built-in list used");
            return null;
        }
        return read;
    }

    /**
     * Where [link] goes when the list says it only redirects (a search result's /url?q=, a Facebook
     * l.php?u=), followed up to {@link #HOPS} deep, or null when it isn't one. Only an http or https
     * address counts as where it goes.
     */
    @Nullable
    static String target(String link) {
        String current = link;
        boolean moved = false;
        for (int hop = 0; hop < HOPS; hop++) {
            String next = redirect(current);
            if (next == null) break;
            current = next;
            moved = true;
        }
        return moved ? current : null;
    }

    @Nullable
    private static String redirect(String link) {
        Rules in = rules();
        if (link == null || link.length() > in.longest()) return null;
        Run run = Run.over(in);
        for (Provider provider : in.providers) {
            if (run.stopped()) return null;
            if (provider.redirections.isEmpty() || !provider.covers(run, link)) continue;
            for (Pattern redirection : provider.redirections) {
                Matcher matcher = run.found(redirection, link);
                if (matcher == null || matcher.groupCount() < 1 || matcher.group(1) == null) continue;
                String found = decoded(matcher.group(1));
                if (found != null && !found.equals(link)) return found;
            }
        }
        return null;
    }

    /**
     * The address a redirect's tag holds. A tag's value is encoded once, the way a browser following
     * the redirect decodes it, so it's decoded once; a value encoded more than once is decoded until
     * it reads as an http or https address. Null when it never does.
     */
    @Nullable
    static String decoded(String value) {
        String current = value;
        for (int round = 0; round <= HOPS; round++) {
            String next = Uri.decode(current);
            if (web(next)) return next;
            // Decoding made it something a link can't hold (an encoded space), so it already was the address.
            if (web(current)) return current;
            if (next == null || next.equals(current)) return null;
            current = next;
        }
        return null;
    }

    /** Whether [value] is an http or https address with a host and nothing a link can't hold. */
    static boolean web(String value) {
        if (value == null || value.isEmpty() || value.length() > LONGEST) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isWhitespace(c) || Character.isISOControl(c)) return false;
        }
        String lower = value.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false;
        try {
            java.net.URI parsed = new java.net.URI(value);
            return parsed.getHost() != null && !parsed.isOpaque();
        } catch (Exception malformed) {
            return false;
        }
    }

    /**
     * [link] with every tag and raw part the list names for its site removed, or null when the list
     * changes nothing. The rest of the link keeps its exact bytes: other tags, their order, the path
     * and the fragment.
     */
    @Nullable
    static String clean(String link) {
        if (!web(link)) return null;
        Rules in = rules();
        if (link.length() > in.longest()) return null;
        Run run = Run.over(in);
        String current = link;
        for (Provider provider : in.providers) {
            if (run.stopped()) break;
            if ((provider.tags.isEmpty() && provider.raw.isEmpty()) || !provider.covers(run, current)) continue;
            for (Pattern raw : provider.raw) {
                String cut = run.cut(raw, current);
                if (!cut.equals(current) && web(cut)) current = cut;
            }
            String kept = withoutTags(run, current, provider.tags);
            if (kept != null) current = kept;
        }
        return current.equals(link) ? null : current;
    }

    /** [link] with the query tags [tags] match removed, or null when none matched. */
    @Nullable
    static String withoutTags(String link, List<Pattern> tags) {
        return withoutTags(Run.UNTIMED, link, tags);
    }

    @Nullable
    private static String withoutTags(Run run, String link, List<Pattern> tags) {
        if (tags.isEmpty()) return null;
        int question = link.indexOf('?');
        if (question < 0) return null;
        int hash = link.indexOf('#', question);
        String query = hash < 0 ? link.substring(question + 1) : link.substring(question + 1, hash);
        if (query.isEmpty()) return null;
        StringBuilder kept = new StringBuilder();
        boolean removed = false;
        for (String part : query.split("&", -1)) {
            if (part.isEmpty()) continue;
            int equals = part.indexOf('=');
            // The list writes some tags as they appear encoded (%3Futm_source), so the key is tried both ways.
            String raw = equals < 0 ? part : part.substring(0, equals);
            String key = Uri.decode(raw.replace('+', ' '));
            boolean tag = false;
            for (Pattern pattern : tags) {
                if (run.matches(pattern, raw) || run.matches(pattern, key)) {
                    tag = true;
                    break;
                }
            }
            if (tag) {
                removed = true;
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(part);
        }
        if (!removed) return null;
        return link.substring(0, question) + (kept.length() > 0 ? "?" + kept : "") + (hash < 0 ? "" : link.substring(hash));
    }
}
