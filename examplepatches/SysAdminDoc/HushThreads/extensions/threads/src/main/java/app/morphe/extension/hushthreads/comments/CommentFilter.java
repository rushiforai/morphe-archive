/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Contributed by Cuhosuaxemay (https://github.com/Cuhosuaxemay) in pull requests #21 and #35.
 */
package app.morphe.extension.hushthreads.comments;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;

/**
 * Takes replies that match a saved pattern, or that carry a link while links are hidden, out of a
 * post's replies before Threads builds its rows from them.
 *
 * <p>An opened post asks for its replies and Threads parses the answer's list into rows. The patch
 * hands that list to {@link #filter} first and parses what comes back, so a reply that is taken out
 * was never built, listed or drawn. The switches and the patterns are the user's: one pattern a
 * line, matched whatever the letter case against the text and caption of each post the reply's
 * thread holds, links included as they're written. The link switch is a second rule under the main
 * one, so it takes nothing out while Filter comments is off.
 *
 * <p>A reply's text lives on the posts the reply carries, which are ordinary Threads posts: the
 * patch writes the reads of them in, since Threads renames what it's read with on every release.
 * The typed methods at the bottom answer nothing here; unpatched, every reply stays.
 *
 * <p>While Save replies with a video is on, the list it hands back is also kept, under the post the
 * answer is for, as the replies a saved video's text file lists ({@link LoadedReplies}).
 *
 * <p>Filter feed posts matches feed posts against the same saved patterns, through
 * {@link #postText} and {@link #matchesSaved}, from the feed filter. Either patch writes the reads
 * of a post's text in, so each works without the other.
 */
public final class CommentFilter {
    private CommentFilter() {}

    /**
     * Whether the text carries a web link: a scheme, a www. host, or a bare domain with a path. A
     * bare domain alone (shopee.vn) isn't one, so "e.g." or "3.5" in a reply never reads as a link.
     */
    private static final Pattern LINK = Pattern.compile(
            "(?i)(https?://|www\\.|\\b[a-z0-9-]+\\.[a-z]{2,}/)"
    );

    /**
     * Injected where Threads hands the reply list it parsed from a post's answer. Answers the list
     * without the replies a listed pattern matches, or that carry a link while links are hidden, or
     * the same list when none does, Filter comments is off, HushThreads is paused or anything goes
     * wrong. Never throws.
     */
    public static List<?> filter(List<?> replies) {
        return filterAndKeep(replies, CommentFilter::textOf);
    }

    /** How a reply's text is read: Threads' own post model in the app, a stand-in in tests. */
    interface ReplyText {
        String of(Object reply);
    }

    /** The post the answer being parsed on this thread is for, from {@link #captureResponse} to the list. */
    private static final ThreadLocal<String> ROOT = new ThreadLocal<>();

    /**
     * Injected first thing where Threads parses an opened post's answer, before the reply list
     * reaches {@link #filter}. Notes which post the answer is for, so the list the filter hands back
     * can be kept for a saved video's text file ({@link LoadedReplies}). Later pages can omit the
     * post; only the previous answer to the same loader can supply it, and [source], the function
     * the parse is handed, is that loader's own. Never throws.
     */
    public static void captureResponse(Object response, Object source) {
        capture(response, repliesLoader(source), CommentFilter::repliesRootId);
    }

    /** How the post an answer is for is read: the patch's read in the app, a stand-in in tests. */
    interface RootRead {
        String of(Object response);
    }

    /** {@link #captureResponse} with the answer's post read by [root]. */
    static void capture(Object response, Object coordinator, RootRead root) {
        try {
            ROOT.remove();
            if (!LoadedReplies.wanted() || response == null) return;
            String post = LoadedReplies.rootFor(coordinator, root.of(response));
            if (post != null) ROOT.set(post);
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.FILTER_COMMENTS, "replies answer", t);
        }
    }

    /**
     * {@link #filter(List, ReplyText)}, then the list it hands back kept under the post noted by
     * {@link #capture} for this answer, once. The replies it takes out are never kept.
     */
    static List<?> filterAndKeep(List<?> replies, ReplyText text) {
        List<?> kept = filter(replies, text);
        String root = ROOT.get();
        if (root != null) {
            ROOT.remove();
            LoadedReplies.keep(root, kept);
        }
        return kept;
    }

    /** {@link #filter(List)} with each reply's text read by [text]. */
    static List<?> filter(List<?> replies, ReplyText text) {
        try {
            if (replies == null || replies.isEmpty()) return replies;
            if (!Utils.settingsReady()) return replies;

            if (!Settings.FILTER_COMMENTS.get()) return replies;
            boolean byLinks = Settings.HIDE_COMMENT_LINKS.get();
            List<String> patterns = patterns(CommentSettings.FILTER_COMMENT_PATTERNS.get());
            if (patterns.isEmpty() && !byLinks) return replies;

            HookStatus.invoked(FamilyNames.FILTER_COMMENTS);
            HookStatus.counted(FamilyNames.FILTER_COMMENTS, "reply lists checked");

            List<Object> kept = null;
            int index = 0;
            int removed = 0;
            for (Object reply : replies) {
                if (matches(text.of(reply), patterns, byLinks)) {
                    removed++;
                    if (kept == null) {
                        kept = new ArrayList<>(replies.size());
                        kept.addAll(replies.subList(0, index));
                    }
                } else if (kept != null) {
                    kept.add(reply);
                }
                index++;
            }
            HookStatus.counted(FamilyNames.FILTER_COMMENTS, "replies checked", index);
            if (removed == 0) return replies;

            HookStatus.counted(FamilyNames.FILTER_COMMENTS, "matching replies taken out", removed);
            int taken = removed;
            Logger.printDebug(() -> FamilyNames.FILTER_COMMENTS + ": took " + taken + " of " + replies.size()
                    + " replies out");
            return kept == null ? replies : kept;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.FILTER_COMMENTS, "reply list", t);
            return replies;
        }
    }

    /**
     * The settings' patterns: separated by lines or commas, trimmed, lower-cased, blanks dropped.
     * Hide reposts reads its list of accounts the same way.
     */
    public static List<String> patterns(String saved) {
        if (saved == null || saved.isEmpty()) return Collections.emptyList();
        List<String> patterns = new ArrayList<>();
        int start = 0;
        for (int at = 0; at <= saved.length(); at++) {
            if (at < saved.length() && !separates(saved.charAt(at))) continue;
            String pattern = trimmed(saved.substring(start, at)).toLowerCase(Locale.ROOT);
            if (!pattern.isEmpty()) patterns.add(pattern);
            start = at + 1;
        }
        return patterns;
    }

    /** A line end, a comma, or the comma a Chinese (FF0C), Japanese (3001, FF64) or Arabic (060C) keyboard types. */
    private static boolean separates(char c) {
        return c == ',' || c == '\n' || c == '\r' || c == 0xFF0C || c == 0x3001 || c == 0xFF64 || c == 0x060C;
    }

    /** [text] without the spaces of any width and the invisible marks at its ends, such as the ones pasted names carry. */
    public static String trimmed(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && blank(text.charAt(start))) start++;
        while (end > start && blank(text.charAt(end - 1))) end--;
        return text.substring(start, end);
    }

    private static boolean blank(char c) {
        return c <= ' ' || Character.isSpaceChar(c) || Character.getType(c) == Character.FORMAT;
    }

    /** The saved value {@link #parsed} was read from. */
    private static String parsedFrom;

    /** The saved patterns, parsed once for each value they're saved as. */
    private static List<String> parsed = Collections.emptyList();

    /**
     * The saved patterns, as {@link #patterns} reads them. Filter feed posts asks for them item by
     * item, so they're parsed again only when the saved list changes.
     */
    static synchronized List<String> savedPatterns() {
        String saved = CommentSettings.FILTER_COMMENT_PATTERNS.get();
        if (!Objects.equals(saved, parsedFrom)) {
            parsed = patterns(saved);
            parsedFrom = saved;
        }
        return parsed;
    }

    /** Whether any pattern is saved: with none, Filter feed posts has nothing to look for. */
    public static boolean hasSavedPatterns() {
        return !savedPatterns().isEmpty();
    }

    /**
     * Whether [text], a feed post's, holds one of the saved patterns, whatever the letter case. A
     * web link alone doesn't count here: Hide comments with links is a rule for replies.
     */
    public static boolean matchesSaved(String text) {
        return matches(text, savedPatterns(), false);
    }

    /** Whether [text] holds one of [patterns], or a web link ({@link #LINK}) while [byLinks] is on. */
    static boolean matches(String text, List<String> patterns, boolean byLinks) {
        if (text == null || text.isEmpty()) return false;
        String lower = text.toLowerCase(Locale.ROOT);
        for (String pattern : patterns) {
            if (lower.contains(pattern)) return true;
        }
        return byLinks && LINK.matcher(lower).find();
    }

    /**
     * Whether a reply saying [text] is taken out with the switches as they stand. The decision
     * every reply goes through, on its own so Pause can be shown to reach it.
     */
    public static boolean removes(String text) {
        if (!Utils.settingsReady() || !Settings.FILTER_COMMENTS.get()) return false;
        return matches(text, patterns(CommentSettings.FILTER_COMMENT_PATTERNS.get()), Settings.HIDE_COMMENT_LINKS.get());
    }

    /**
     * Everything a reply says that a pattern is matched against: the text and then the caption of
     * each post its thread holds, in order. Answers an empty string for a reply whose text nothing
     * here could read, so it stays.
     */
    static String textOf(Object reply) {
        try {
            Object items = threadItems(reply);
            if (!(items instanceof List)) return "";
            List<?> threads = (List<?>) items;
            if (threads.isEmpty()) return "";
            StringBuilder text = new StringBuilder();
            for (Object thread : threads) {
                Object media = itemMedia(thread);
                if (media == null) continue;
                append(text, postText(media));
            }
            return text.toString();
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.FILTER_COMMENTS, "reply text", t);
            return "";
        }
    }

    /**
     * Everything one post ({@code com.instagram.feed.media.Media}) says that a pattern is matched
     * against: its text, its caption and the address of a link preview it carries, a line each.
     * Empty when none of them could be read. Filter feed posts matches a feed post by it, and a
     * failure is left to the caller to report.
     */
    public static String postText(Object media) {
        StringBuilder text = new StringBuilder();
        append(text, mediaText(media));
        append(text, mediaCaption(media));
        append(text, mediaLink(media));
        return text.toString();
    }

    private static void append(StringBuilder text, String part) {
        if (part == null || part.isEmpty()) return;
        if (text.length() != 0) text.append('\n');
        text.append(part);
    }

    /**
     * The posts a reply carries, in order: a reply's own text is the text of the post inside it.
     * The patch writes the read of the reply's list in.
     */
    static List<?> threadItems(Object reply) {
        return null;
    }

    /**
     * The post one entry of a reply carries ({@code com.instagram.feed.media.Media}), or null for
     * an entry that carries none. The patch writes the entry's own getter in.
     */
    static Object itemMedia(Object item) {
        return null;
    }

    /**
     * The text the post itself holds, the text Threads draws under the author's handle, or null
     * when the post carries none. The patch writes Threads' own accessor in.
     */
    static String mediaText(Object media) {
        return null;
    }

    /**
     * The post's caption text, which Threads keeps on the same post beside the text above, or null
     * when it carries none. The patch writes the read in.
     */
    static String mediaCaption(Object media) {
        return null;
    }

    /**
     * The address of the link preview a post carries, or null when it carries none. A reply can
     * share a shop link as an attachment, with nothing of the address in its text, and this is the
     * only place that address is written down. The patch writes the reads in.
     */
    static String mediaLink(Object media) {
        return null;
    }

    /**
     * A reply thread's id, which is the id of the reply it opens with, or null. The patch writes
     * Threads' own getter in.
     */
    static String threadId(Object thread) {
        return null;
    }

    /**
     * The id of the post an opened post's answer is for: the id of the thread it answers about, or
     * null. The patch writes the reads in.
     */
    static String repliesRootId(Object response) {
        return null;
    }

    /**
     * The loader the function [source] belongs to, or null when it's another object's or none's.
     * The patch writes the read in.
     */
    static Object repliesLoader(Object source) {
        return null;
    }
}
