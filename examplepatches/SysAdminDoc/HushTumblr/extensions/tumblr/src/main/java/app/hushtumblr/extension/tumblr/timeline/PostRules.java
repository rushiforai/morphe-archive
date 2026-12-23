/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import androidx.annotation.Nullable;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.BooleanSetting;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;
import app.hushtumblr.extension.tumblr.settings.TextSettings;

/**
 * The post switches of the timeline filter: Hide reblogs, Hide video posts, Hide photo posts, Hide
 * text posts, Hide posts with these words and Hide filtered posts. {@link TimelineFilter} asks
 * {@link #now} once a page and hands each item's payload to {@link #removes}. Hide your own reblogs
 * and Hide liked posts act on dashboard pages only, so {@link DashboardPosts} has them.
 *
 * <p>A post is read through {@link HushPost}, which the post bridge patch adds to Tumblr's post
 * model. Anything else is kept, a campaign in your own Blaze dashboard included: it carries your
 * post, but it isn't a post in a feed. Anything that can't be read is kept too.
 *
 * <p>A post's kind comes from all of its blocks, the ones in its reblog trail and its own: any
 * video block makes it a video post, any image block without a video makes it a photo post, and
 * everything else is a text post. A post with no blocks at all has no kind and stays.
 *
 * <p>A filtered post is one Tumblr would cover with "This post contains filtered content": its
 * {@link HushFilteredPost} note names a tag or word from your own Tumblr filters.
 */
public final class PostRules {
    static final String VIDEO_BLOCK = "com.tumblr.rumblr.model.post.blocks.VideoBlock";
    static final String IMAGE_BLOCK = "com.tumblr.rumblr.model.post.blocks.ImageBlock";

    /** The families whose switches are here. A heading never goes with one of their posts. */
    static final Set<String> FAMILIES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            FamilyNames.HIDE_REBLOGS, FamilyNames.HIDE_VIDEO_POSTS, FamilyNames.HIDE_PHOTO_POSTS, FamilyNames.HIDE_TEXT_POSTS,
            FamilyNames.HIDE_POSTS_WITH_WORDS, FamilyNames.HIDE_FILTERED_POSTS)));

    /**
     * {@code PostState} names for posts Tumblr hasn't published to feeds: drafts, queued posts,
     * inbox submissions, processing videos and flagged review posts (#35). Feed filters leave
     * these alone so managing your own drafts and queue still shows every post.
     */
    static final Set<String> UNPUBLISHED_STATES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "DRAFT", "QUEUED", "SUBMISSION", "TRANSCODING", "DISABLED")));

    enum Kind { VIDEO, PHOTO, TEXT }

    /** Tumblr blog-name pattern (lowercase ASCII letters, digits, hyphens, up to 64 chars). */
    private static final Pattern BLOG_NAME = Pattern.compile("[a-z0-9-]{1,64}");

    final boolean reblogs;
    final boolean keepTaggedReblogs;
    final boolean keepReblogsWithContent;
    final boolean keepCommunityReblogs;
    final Set<String> reblogAllowedBlogs;
    final boolean video;
    final boolean photo;
    final boolean text;
    /** The phrases to look for, in NFC and ROOT lower case. Empty when the switch is off or the list is. */
    final List<String> words;
    final List<String> allowedWords;
    final boolean wordsCurrentText;
    final boolean wordsReblogTrail;
    final boolean wordsTags;
    final boolean wordsSummary;
    final boolean filtered;

    PostRules(boolean reblogs, boolean keepTaggedReblogs, boolean keepReblogsWithContent,
              boolean keepCommunityReblogs, boolean video, boolean photo, boolean text, List<String> words, List<String> allowedWords, boolean wordsCurrentText,
              boolean wordsReblogTrail, boolean wordsTags, boolean wordsSummary, boolean filtered) {
        this(reblogs, keepTaggedReblogs, keepReblogsWithContent, keepCommunityReblogs, Collections.emptySet(),
                video, photo, text, words, allowedWords, wordsCurrentText, wordsReblogTrail, wordsTags, wordsSummary, filtered);
    }

    PostRules(boolean reblogs, boolean keepTaggedReblogs, boolean keepReblogsWithContent,
              boolean keepCommunityReblogs, Set<String> reblogAllowedBlogs, boolean video, boolean photo, boolean text,
              List<String> words, List<String> allowedWords, boolean wordsCurrentText,
              boolean wordsReblogTrail, boolean wordsTags, boolean wordsSummary, boolean filtered) {
        this.reblogs = reblogs;
        this.keepTaggedReblogs = keepTaggedReblogs;
        this.keepReblogsWithContent = keepReblogsWithContent;
        this.keepCommunityReblogs = keepCommunityReblogs;
        this.reblogAllowedBlogs = reblogAllowedBlogs;
        this.video = video;
        this.photo = photo;
        this.text = text;
        this.words = words;
        this.allowedWords = allowedWords;
        this.wordsCurrentText = wordsCurrentText;
        this.wordsReblogTrail = wordsReblogTrail;
        this.wordsTags = wordsTags;
        this.wordsSummary = wordsSummary;
        this.filtered = filtered;
    }

    /** Which kind each block class is, null for neither, so a class is looked up once. */
    private static final Map<Class<?>, Kind> BLOCK_KINDS = new ConcurrentHashMap<>();

    /** The last word list read and what it parsed to, so a page doesn't parse it again. */
    @Nullable
    private static volatile Parsed parsed;
    @Nullable
    private static volatile Parsed allowedParsed;
    @Nullable
    private static volatile ParsedBlogs allowedBlogsParsed;

    /** The post switches on now, or null when none is. Throws for TimelineFilter to report. */
    @Nullable
    static PostRules now() {
        boolean reblogs = on(PatchFamily.Capability.REBLOG_POSTS, FamilyNames.HIDE_REBLOGS, Settings.HIDE_REBLOGS);
        boolean video = on(PatchFamily.Capability.VIDEO_POSTS, FamilyNames.HIDE_VIDEO_POSTS, Settings.HIDE_VIDEO_POSTS);
        boolean photo = on(PatchFamily.Capability.PHOTO_POSTS, FamilyNames.HIDE_PHOTO_POSTS, Settings.HIDE_PHOTO_POSTS);
        boolean text = on(PatchFamily.Capability.TEXT_POSTS, FamilyNames.HIDE_TEXT_POSTS, Settings.HIDE_TEXT_POSTS);
        boolean current = Settings.WORDS_CURRENT_TEXT.get(), trail = Settings.WORDS_REBLOG_TRAIL.get();
        boolean tags = Settings.WORDS_TAGS.get(), summary = Settings.WORDS_SUMMARY.get();
        boolean wordFilter = on(PatchFamily.Capability.POST_WORDS, FamilyNames.HIDE_POSTS_WITH_WORDS,
                Settings.HIDE_POSTS_WITH_WORDS);
        List<String> words = wordFilter && (current || trail || tags || summary)
                ? wordList(TextSettings.HIDDEN_WORDS.get()) : Collections.emptyList();
        boolean filtered = on(PatchFamily.Capability.FILTERED_POSTS, FamilyNames.HIDE_FILTERED_POSTS,
                Settings.HIDE_FILTERED_POSTS);
        if (!reblogs && !video && !photo && !text && words.isEmpty() && !filtered) return null;
        List<String> allowed = words.isEmpty() ? Collections.emptyList() : cachedWordList(TextSettings.ALLOWED_WORDS.get(), true);
        Set<String> allowedBlogs = reblogs ? cachedBlogSet(TextSettings.REBLOG_ALLOWED_BLOGS.get()) : Collections.emptySet();
        return new PostRules(reblogs, reblogs && Settings.KEEP_TAGGED_REBLOGS.get(),
                reblogs && Settings.KEEP_REBLOGS_WITH_CONTENT.get(),
                reblogs && Settings.KEEP_COMMUNITY_REBLOGS.get(), allowedBlogs, video, photo, text,
                words, allowed, current, trail, tags, summary, filtered);
    }

    /** Whether [capability]'s hook is in and [family]'s switch is on. */
    static boolean on(PatchFamily.Capability capability, String family, BooleanSetting setting) {
        if (!capability.installed()) return false;
        HookStatus.invoked(family);
        return setting.get();
    }

    /** The first switch that's on, the family a failure is reported under. */
    String owner() {
        if (reblogs) return FamilyNames.HIDE_REBLOGS;
        if (video) return FamilyNames.HIDE_VIDEO_POSTS;
        if (photo) return FamilyNames.HIDE_PHOTO_POSTS;
        if (text) return FamilyNames.HIDE_TEXT_POSTS;
        if (!words.isEmpty()) return FamilyNames.HIDE_POSTS_WITH_WORDS;
        return FamilyNames.HIDE_FILTERED_POSTS;
    }

    /**
     * The patch name of the first switch that takes out the post in [payload], an item's data, or
     * null to keep it: anything that isn't a post, and a post that can't be read.
     */
    @Nullable
    String removes(@Nullable Object payload) {
        if (isFeedFilterExempt(payload)) return null;
        if (filtered && isFiltered(payload)) return FamilyNames.HIDE_FILTERED_POSTS;
        HushPost post = postOf(payload);
        if (post == null) return null;
        List<?> trail = reblogs || video || photo || text || !words.isEmpty() && wordsReblogTrail
                ? post.hushTrail() : null;
        if (reblogs && isReblog(post, trail) && !(keepTaggedReblogs && hasCurrentTags(post))
                && !(keepReblogsWithContent && hasCurrentContent(post))
                && !(keepCommunityReblogs && isCommunityPost(payload))
                && !isAllowedReblogBlog(post)) return FamilyNames.HIDE_REBLOGS;
        if (video || photo || text) {
            Kind kind = kindOf(post, trail);
            if (video && kind == Kind.VIDEO) return FamilyNames.HIDE_VIDEO_POSTS;
            if (photo && kind == Kind.PHOTO) return FamilyNames.HIDE_PHOTO_POSTS;
            if (text && kind == Kind.TEXT) return FamilyNames.HIDE_TEXT_POSTS;
        }
        if (!words.isEmpty() && hiddenByWords(post, trail)) return FamilyNames.HIDE_POSTS_WITH_WORDS;
        return null;
    }

    /** Whether Tumblr would cover [payload] for a tag or word in your filters. */
    static boolean isFiltered(@Nullable Object payload) {
        Object note = payload instanceof HushFilteredPost ? ((HushFilteredPost) payload).hushFiltered() : null;
        if (!(note instanceof HushFiltered)) return false;
        HushFiltered filtered = (HushFiltered) note;
        return hasAny(filtered.hushFilteredTags()) || hasAny(filtered.hushFilteredContent());
    }

    private static boolean hasAny(@Nullable List<?> list) {
        if (list != null) for (Object entry : list) {
            if (entry != null) return true;
        }
        return false;
    }

    /**
     * Whether [payload] is a post made on a blog of yours: Tumblr's can_edit, which the paid post
     * bridge reads. A post without that field, or one the bridge can't read, isn't yours.
     */
    static boolean isOwn(@Nullable Object payload) {
        return payload instanceof HushPaidPost && ((HushPaidPost) payload).hushCanEdit();
    }

    /** Whether Tumblr sent [payload] as a post the signed-in account had liked. */
    static boolean isLiked(@Nullable Object payload) {
        return payload instanceof HushLikedPost && ((HushLikedPost) payload).hushLiked();
    }

    /** Whether Tumblr sent [payload] as a post shared to a community. */
    static boolean isCommunityPost(@Nullable Object payload) {
        return payload instanceof HushCommunityPost && ((HushCommunityPost) payload).hushCommunity() != null;
    }

    /**
     * Whether Tumblr sent [payload] as a post shared to a community the signed-in account is a
     * member of: the community's is_member. A community the bridge can't read isn't one.
     */
    static boolean isJoinedCommunityPost(@Nullable Object payload) {
        Object community = payload instanceof HushCommunityPost ? ((HushCommunityPost) payload).hushCommunity() : null;
        return community instanceof HushCommunityInfo && ((HushCommunityInfo) community).hushCommunityMember();
    }

    /** The post [payload] is, or null when it isn't one. */
    @Nullable
    static HushPost postOf(@Nullable Object payload) {
        return payload instanceof HushPost ? (HushPost) payload : null;
    }

    /** Whether [payload] is an unpublished post (draft, queue, submission, processing or review). */
    static boolean isUnpublished(@Nullable Object payload) {
        Object state = payload instanceof HushPostState ? ((HushPostState) payload).hushState() : null;
        return state instanceof Enum<?> && UNPUBLISHED_STATES.contains(((Enum<?>) state).name());
    }

    /** Whether [payload] is a commented post returned for a blog's Comments tab. */
    static boolean isCommentTabPost(@Nullable Object payload) {
        return payload instanceof HushPostState && ((HushPostState) payload).hushReplyPreview() != null;
    }

    /** Whether feed post filters leave [payload] alone (unpublished posts and blog Comments tab items). */
    static boolean isFeedFilterExempt(@Nullable Object payload) {
        return isUnpublished(payload) || isCommentTabPost(payload);
    }

    /** A reblog says which post it reblogs, and carries the posts before it in its trail. */
    static boolean isReblog(HushPost post, @Nullable List<?> trail) {
        String from = post.hushRebloggedFrom();
        return (from != null && !from.isEmpty()) || (trail != null && !trail.isEmpty());
    }

    /** Only tags on this reblog count. A trail entry's tags aren't the current author's contribution. */
    static boolean hasCurrentTags(HushPost post) {
        List<?> tags = post.hushTags();
        if (tags == null) return false;
        for (Object tag : tags) {
            if (tag instanceof String && ((String) tag).codePoints()
                    .anyMatch(point -> !Character.isWhitespace(point) && !Character.isSpaceChar(point))) return true;
        }
        return false;
    }

    /** Only blocks added on this reblog count. What the trail carries is someone else's contribution. */
    static boolean hasCurrentContent(HushPost post) {
        List<?> own = post.hushContent();
        if (own == null) return false;
        for (Object block : own) {
            if (block != null) return true;
        }
        return false;
    }

    /** The kind of [post] from all of its blocks, or null when it has none. */
    @Nullable
    static Kind kindOf(HushPost post, @Nullable List<?> trail) {
        boolean any = false;
        boolean image = false;
        for (List<?> blocks : blockLists(post, trail)) {
            for (Object block : blocks) {
                if (block == null) continue;
                any = true;
                Kind kind = blockKind(block.getClass());
                if (kind == Kind.VIDEO) return Kind.VIDEO;
                if (kind == Kind.PHOTO) image = true;
            }
        }
        if (!any) return null;
        return image ? Kind.PHOTO : Kind.TEXT;
    }

    /** The trail entries' blocks, then the post's own. */
    private static List<List<?>> blockLists(HushPost post, @Nullable List<?> trail) {
        List<List<?>> lists = new ArrayList<>();
        if (trail != null) {
            for (Object entry : trail) {
                List<?> blocks = entry instanceof HushTrail ? ((HushTrail) entry).hushContent() : null;
                if (blocks != null) lists.add(blocks);
            }
        }
        List<?> own = post.hushContent();
        if (own != null) lists.add(own);
        return lists;
    }

    /** VIDEO for a video block of any sort, PHOTO for an image block, TEXT for anything else. */
    static Kind blockKind(Class<?> type) {
        Kind known = BLOCK_KINDS.get(type);
        if (known != null) return known;
        Kind kind = Kind.TEXT;
        for (Class<?> at = type; at != null; at = at.getSuperclass()) {
            if (VIDEO_BLOCK.equals(at.getName())) {
                kind = Kind.VIDEO;
                break;
            }
            if (IMAGE_BLOCK.equals(at.getName())) {
                kind = Kind.PHOTO;
                break;
            }
        }
        BLOCK_KINDS.put(type, kind);
        return kind;
    }

    /** A post field the word rules can read, in the order they read them. */
    public enum WordField { CURRENT_TEXT, REBLOG_TRAIL, TAGS, SUMMARY }

    /** Where a word rule matched: the first selected field holding a phrase, and that phrase as parsed. */
    static final class WordHit {
        final WordField field;
        final String phrase;

        WordHit(WordField field, String phrase) {
            this.field = field;
            this.phrase = phrase;
        }
    }

    /**
     * The first of [words] in [post]'s selected fields, or null when none is there. Only selected
     * fields can deny a post or make an exception to that word denial, and an unselected field is
     * never read. {@link WordPreview} asks the same of a made-up post.
     */
    @Nullable
    WordHit wordHit(HushPost post, @Nullable List<?> trail, List<String> words) {
        if (words.isEmpty()) return null;
        WordHit[] hit = new WordHit[1];
        readFields(post, trail, (field, text) -> {
            String phrase = firstMatch(text, words);
            if (phrase != null) hit[0] = new WordHit(field, phrase);
            return phrase != null;
        });
        return hit[0];
    }

    /**
     * Whether one of {@link #words} is in [post]'s selected fields and none of {@link #allowedWords}
     * is, the answer two {@link #wordHit} calls give, with each text read and put in matching form
     * once for both lists.
     */
    boolean hiddenByWords(HushPost post, @Nullable List<?> trail) {
        if (words.isEmpty()) return false;
        boolean[] found = new boolean[2];
        readFields(post, trail, (field, text) -> {
            if (text == null || text.isEmpty()) return false;
            String lower = matchingText(text);
            if (holdsAny(lower, allowedWords)) {
                found[1] = true;
                return true;
            }
            if (!found[0] && holdsAny(lower, words)) found[0] = true;
            // Past the first hidden word only an allowed one can change the answer.
            return found[0] && allowedWords.isEmpty();
        });
        return found[0] && !found[1];
    }

    /** One selected field's text, handed over in the order the word rules read them. */
    private interface FieldText {
        /** Looks at [text] from [field], and answers true when the rest needn't be read. */
        boolean enough(WordField field, @Nullable String text);
    }

    /** Hands [post]'s selected fields' texts to [look] in order, until it has seen enough. */
    private void readFields(HushPost post, @Nullable List<?> trail, FieldText look) {
        if (wordsCurrentText && readBlocks(post.hushContent(), WordField.CURRENT_TEXT, look)) return;
        if (wordsReblogTrail && trail != null) {
            for (Object entry : trail) {
                if (entry instanceof HushTrail && readBlocks(((HushTrail) entry).hushContent(), WordField.REBLOG_TRAIL, look))
                    return;
            }
        }
        List<?> tags = wordsTags ? post.hushTags() : null;
        if (tags != null) {
            for (Object tag : tags) {
                if (tag != null && look.enough(WordField.TAGS, tag.toString())) return;
            }
        }
        if (wordsSummary) look.enough(WordField.SUMMARY, post.hushSummary());
    }

    private static boolean readBlocks(@Nullable List<?> blocks, WordField field, FieldText look) {
        if (blocks != null) for (Object block : blocks) {
            if (block instanceof HushText && look.enough(field, ((HushText) block).hushText())) return true;
        }
        return false;
    }

    /** Whether [lower], already in matching form, holds any of [words] as whole words. */
    private static boolean holdsAny(String lower, List<String> words) {
        for (String word : words) {
            if (containsWord(lower, word)) return true;
        }
        return false;
    }

    /** Whether [text] holds any of [words], canonically and ignoring case, each as whole words. */
    static boolean matches(@Nullable String text, List<String> words) {
        return firstMatch(text, words) != null;
    }

    /** The first of [words] that [text] holds as {@link #matches} reads it, or null. */
    @Nullable
    static String firstMatch(@Nullable String text, List<String> words) {
        if (text == null || text.isEmpty()) return null;
        String lower = matchingText(text);
        for (String word : words) {
            if (containsWord(lower, word)) return word;
        }
        return null;
    }

    /**
     * Whether [phrase] is in [text] with no word continuation before or after it, so "cat" finds
     * "Cat pics" and "my cat." but not "category". Both are in NFC and ROOT lower case.
     * Letters, Unicode digits, combining marks and connector punctuation such as underscores
     * continue a word. Other punctuation and symbols, including emoji, separate words. Chinese,
     * Japanese, Thai and their like put no space between words, so a phrase in one of those
     * scripts is found wherever it stands, and a Korean one with a particle on its end. This is
     * a code-point boundary policy, not language-specific segmentation.
     */
    static boolean containsWord(String text, String phrase) {
        if (phrase.isEmpty()) return false;
        int from = 0;
        while (true) {
            int at = text.indexOf(phrase, from);
            if (at < 0) return false;
            int end = at + phrase.length();
            boolean starts = at == 0 || startsWord(text.codePointBefore(at), phrase.codePointAt(0));
            boolean ends = end == text.length() || endsWord(phrase.codePointBefore(phrase.length()), text.codePointAt(end));
            if (starts && ends) return true;
            from = at + 1;
        }
    }

    private static boolean startsWord(int before, int first) {
        return !continuesWord(before) || unspaced(before) || unspaced(first) || hangul(before) != hangul(first);
    }

    private static boolean endsWord(int last, int after) {
        if (!continuesWord(after)) return true;
        // A mark belongs to the letter it follows, in every script.
        return !isMark(after) && (unspaced(last) || unspaced(after) || hangul(last) || hangul(after));
    }

    private static boolean continuesWord(int point) {
        return Character.isLetterOrDigit(point) || isMark(point)
                || Character.getType(point) == Character.CONNECTOR_PUNCTUATION;
    }

    private static boolean isMark(int point) {
        int type = Character.getType(point);
        return type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK;
    }

    /** Whether [point] is of a script written with no space between words. */
    private static boolean unspaced(int point) {
        if (point < 0x0E00) return false;
        Character.UnicodeScript script = Character.UnicodeScript.of(point);
        return script == Character.UnicodeScript.HAN || script == Character.UnicodeScript.HIRAGANA
                || script == Character.UnicodeScript.KATAKANA || script == Character.UnicodeScript.THAI
                || script == Character.UnicodeScript.LAO || script == Character.UnicodeScript.KHMER
                || script == Character.UnicodeScript.MYANMAR;
    }

    /** Korean puts spaces between words, and its particles straight on the end of one. */
    private static boolean hangul(int point) {
        return point >= 0x1100 && Character.UnicodeScript.of(point) == Character.UnicodeScript.HANGUL;
    }

    /**
     * Canonical equivalence and existing case handling, without accent or compatibility folding.
     * Text already in NFC, as most is, isn't copied by a normalization that changes nothing.
     */
    static String matchingText(String text) {
        String lower = nfc(text).toLowerCase(Locale.ROOT);
        return nfc(lower);
    }

    private static String nfc(String text) {
        return Normalizer.isNormalized(text, Normalizer.Form.NFC) ? text : Normalizer.normalize(text, Normalizer.Form.NFC);
    }

    /** What the typed lists are split at: a line break, or a comma, the ones East Asian keyboards type included. */
    public static final String LIST_BREAKS = "[,，、\\n\\r]";

    /**
     * The phrases in [saved]: one a line or split by commas, trimmed, in NFC and ROOT lower case,
     * each once, in the order they were written. Blank entries are dropped.
     */
    public static List<String> wordList(@Nullable String saved) {
        return cachedWordList(saved, false);
    }

    /** One bounded cache for each saved list avoids reparsing either list on the next page. */
    private static List<String> cachedWordList(@Nullable String saved, boolean allow) {
        if (saved == null || saved.trim().isEmpty()) return Collections.emptyList();
        Parsed last = allow ? allowedParsed : parsed;
        if (last != null && last.saved.equals(saved)) return last.words;
        List<String> list = parseWords(saved);
        Parsed next = new Parsed(saved, list);
        if (allow) allowedParsed = next;
        else parsed = next;
        return list;
    }

    /** [saved] parsed as {@link #wordList} does, without touching the saved lists' cache. */
    public static List<String> parseWords(@Nullable String saved) {
        if (saved == null || saved.trim().isEmpty()) return Collections.emptyList();
        Set<String> words = new LinkedHashSet<>();
        for (String entry : saved.split(LIST_BREAKS)) {
            String word = matchingText(entry.trim());
            if (!word.isEmpty()) words.add(word);
        }
        return Collections.unmodifiableList(new ArrayList<>(words));
    }

    private boolean isAllowedReblogBlog(HushPost post) {
        if (reblogAllowedBlogs.isEmpty()) return false;
        String blog = normalizeBlogName(post.hushBlogName());
        return blog != null && reblogAllowedBlogs.contains(blog);
    }

    /**
     * Normalizes a Tumblr blog name: trims whitespace, lowercases, strips optional leading '@' and
     * optional trailing ".tumblr.com", and validates against Tumblr's hostname rules. Returns null
     * if blank or malformed.
     */
    @Nullable
    public static String normalizeBlogName(@Nullable String raw) {
        if (raw == null) return null;
        String name = raw.trim().toLowerCase(Locale.ROOT);
        if (name.startsWith("@")) name = name.substring(1).trim();
        if (name.endsWith(".tumblr.com")) name = name.substring(0, name.length() - ".tumblr.com".length()).trim();
        if (name.isEmpty() || name.startsWith("-") || name.endsWith("-") || !BLOG_NAME.matcher(name).matches()) {
            return null;
        }
        return name;
    }

    /**
     * Validates a blog-allowlist string (newline or comma separated) as saved by its editor or read
     * from a settings backup. Returns the canonical newline-joined lowercased list (empty string if
     * no entries), or null if any non-blank token is not a valid Tumblr blog name.
     */
    @Nullable
    public static String validateBlogList(@Nullable String raw) {
        if (raw == null) return null;
        if (raw.trim().isEmpty()) return "";
        Set<String> blogs = new LinkedHashSet<>();
        for (String entry : raw.split(LIST_BREAKS)) {
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) continue;
            String normalized = normalizeBlogName(trimmed);
            if (normalized == null) return null;
            blogs.add(normalized);
        }
        return String.join("\n", blogs);
    }

    /**
     * Valid normalized blog names in [saved], deduplicated in order. Malformed entries are ignored
     * so corrupted preferences never throw during feed filtering.
     */
    public static List<String> blogList(@Nullable String saved) {
        if (saved == null || saved.trim().isEmpty()) return Collections.emptyList();
        Set<String> blogs = new LinkedHashSet<>();
        for (String entry : saved.split(LIST_BREAKS)) {
            String normalized = normalizeBlogName(entry);
            if (normalized != null) blogs.add(normalized);
        }
        return Collections.unmodifiableList(new ArrayList<>(blogs));
    }

    private static Set<String> cachedBlogSet(@Nullable String saved) {
        if (saved == null || saved.trim().isEmpty()) return Collections.emptySet();
        ParsedBlogs last = allowedBlogsParsed;
        if (last != null && last.saved.equals(saved)) return last.blogs;
        Set<String> blogs = Collections.unmodifiableSet(new LinkedHashSet<>(blogList(saved)));
        allowedBlogsParsed = new ParsedBlogs(saved, blogs);
        return blogs;
    }

    private static final class Parsed {
        final String saved;
        final List<String> words;

        Parsed(String saved, List<String> words) {
            this.saved = saved;
            this.words = words;
        }
    }

    private static final class ParsedBlogs {
        final String saved;
        final Set<String> blogs;

        ParsedBlogs(String saved, Set<String> blogs) {
            this.saved = saved;
            this.blogs = blogs;
        }
    }
}
