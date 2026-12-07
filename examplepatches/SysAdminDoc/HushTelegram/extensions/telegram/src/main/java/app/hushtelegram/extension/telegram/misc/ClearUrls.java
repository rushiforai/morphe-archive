/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.net.Uri;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;

/**
 * Link cleaning by the ClearURLs rule list ({@link ClearUrlsData}), the way the ClearURLs add-on reads
 * it: a provider whose address pattern matches a link, and none of whose exceptions do, has its raw
 * rules cut out of the link and every query tag its rules or referral rules name removed. Its
 * redirections say where a link that only redirects really goes. A provider the list marks complete
 * (one the add-on blocks outright) is never blocked here; its redirections still count.
 *
 * <p>Nothing is fetched: the list is the one the build carries. A pattern this phone's regex engine
 * refuses is skipped, its provider kept. Links longer than {@link #LONGEST} are left alone, so no rule
 * runs long over one.
 */
final class ClearUrls {
    private ClearUrls() {}

    /** The longest link the rules run over. */
    static final int LONGEST = 4096;
    /** How many redirects deep one link is followed. */
    static final int HOPS = 3;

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
            if (!address.matcher(link).find()) return false;
            for (Pattern exception : exceptions) if (exception.matcher(link).find()) return false;
            return true;
        }
    }

    /** The providers, read once, and how many patterns were refused. */
    static final class Rules {
        final List<Provider> providers;
        final int refused;

        Rules(List<Provider> providers, int refused) {
            this.providers = providers;
            this.refused = refused;
        }
    }

    private static volatile Rules rules;

    static Rules rules() {
        Rules read = rules;
        if (read != null) return read;
        synchronized (ClearUrls.class) {
            if (rules == null) {
                Rules made = read(ClearUrlsData.json());
                // Android's regex engine isn't desktop Java's: a pattern it refuses shows in Diagnostics.
                for (int i = 0; i < made.refused; i++) {
                    HookStatus.counted(FamilyNames.STRIP_LINK_TRACKING, "ClearURLs patterns this phone refused");
                }
                rules = made;
            }
            return rules;
        }
    }

    /** The providers of a list in ClearURLs' format. A list that can't be read gives none. */
    static Rules read(String json) {
        List<Provider> providers = new ArrayList<>();
        int[] refused = {0};
        try {
            JSONObject all = new JSONObject(json).getJSONObject("providers");
            for (Iterator<String> names = all.keys(); names.hasNext(); ) {
                String name = names.next();
                JSONObject provider = all.optJSONObject(name);
                if (provider == null) continue;
                Pattern address = compile(provider.optString("urlPattern", ""), refused);
                if (address == null) continue;
                List<Pattern> tags = new ArrayList<>();
                for (String rule : strings(provider, "rules")) add(tags, "^(?:" + rule + ")$", refused);
                for (String rule : strings(provider, "referralMarketing")) add(tags, "^(?:" + rule + ")$", refused);
                List<Pattern> raw = new ArrayList<>();
                for (String rule : strings(provider, "rawRules")) add(raw, rule, refused);
                List<Pattern> exceptions = new ArrayList<>();
                for (String rule : strings(provider, "exceptions")) add(exceptions, rule, refused);
                List<Pattern> redirections = new ArrayList<>();
                for (String rule : strings(provider, "redirections")) add(redirections, rule, refused);
                providers.add(new Provider(name, address, exceptions, tags, raw, redirections));
            }
        } catch (Exception unreadable) {
            return new Rules(Collections.emptyList(), refused[0] + 1);
        }
        return new Rules(Collections.unmodifiableList(providers), refused[0]);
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
        if (link == null || link.length() > LONGEST) return null;
        for (Provider provider : rules().providers) {
            if (provider.redirections.isEmpty() || !provider.covers(link)) continue;
            for (Pattern redirection : provider.redirections) {
                Matcher matcher = redirection.matcher(link);
                if (!matcher.find() || matcher.groupCount() < 1 || matcher.group(1) == null) continue;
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
        String current = link;
        for (Provider provider : rules().providers) {
            if ((provider.tags.isEmpty() && provider.raw.isEmpty()) || !provider.covers(current)) continue;
            for (Pattern raw : provider.raw) {
                String cut = raw.matcher(current).replaceAll("");
                if (!cut.equals(current) && web(cut)) current = cut;
            }
            String kept = withoutTags(current, provider.tags);
            if (kept != null) current = kept;
        }
        return current.equals(link) ? null : current;
    }

    /** [link] with the query tags [tags] match removed, or null when none matched. */
    @Nullable
    static String withoutTags(String link, List<Pattern> tags) {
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
                if (pattern.matcher(raw).matches() || pattern.matcher(key).matches()) {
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
