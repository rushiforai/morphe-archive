package app.morphe.extension.newx.misc;

import androidx.annotation.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.morphe.extension.newx.utils.NewXUtils;
import app.morphe.extension.newx.utils.ToStringParser;

/**
 * Renders the user-configurable inline download filename template.
 *
 * <p>Token names are stable, model-derived names rather than R8-renamed descriptors, so they
 * survive app refactors. {@code userName} is the editor-facing name for the post author's handle
 * (NewX's {@code screenName} field); the legacy {@code screenName} token is still accepted so
 * templates saved before the rename keep rendering.
 */
public final class DownloadFileName {
    static final String TEMPLATE_SETTING = DownloadSettings.FILENAME_TEMPLATE;
    static final String DEFAULT_TEMPLATE = "{userName}_{id}";

    static final String TOKEN_ID = "id";
    static final String TOKEN_USER_ID = "userId";
    static final String TOKEN_USER_NAME = "userName";
    /** Pre-rename token for the same value, kept so saved templates still render. */
    static final String TOKEN_SCREEN_NAME_LEGACY = "screenName";
    static final String TOKEN_NAME = "name";
    static final String TOKEN_DISPLAY_NAME = "displayName";
    static final String TOKEN_TIMESTAMP = "timestamp";
    static final String TOKEN_DATE = "date";
    static final String TOKEN_MEDIA_INDEX = "mediaIndex";
    /** Resolution of the media being saved, e.g. {@code 1920x1080}. */
    static final String TOKEN_RESOLUTION = "resolution";
    static final String TOKEN_EXTENSION = "ext";

    /** Filesystem-safe UTF-8 byte ceiling (ext4/F2FS limit is 255 bytes; leave headroom). */
    static final int MAX_FILENAME_UTF8_BYTES = 250;

    /** Tokens offered as chips in the template editor, in insertion order. */
    private static final String[] EDITOR_TOKENS = {
            TOKEN_ID,
            TOKEN_USER_ID,
            TOKEN_USER_NAME,
            TOKEN_NAME,
            TOKEN_TIMESTAMP,
            TOKEN_DATE,
            TOKEN_MEDIA_INDEX,
            TOKEN_RESOLUTION,
            TOKEN_EXTENSION,
    };

    /** Tokens that differ between two posts, which is what keeps neighbours from colliding. */
    private static final String[] POST_TOKENS = {
            TOKEN_ID,
            TOKEN_TIMESTAMP,
    };

    private static final String UNKNOWN_TOKEN_MESSAGE = "piko_newx_download_filename_error_unknown";

    private DownloadFileName() {
    }

    public static List<String> editorTokens() {
        List<String> tokens = new ArrayList<>(EDITOR_TOKENS.length);
        Collections.addAll(tokens, EDITOR_TOKENS);
        return Collections.unmodifiableList(tokens);
    }

    /** Post-level template values, resolved once per download action. */
    public static final class PostContext {
        final String id;
        final String userId;
        final String screenName;
        final String name;
        final String timestamp;
        final String date;
        final String sourcePostIdentifier;
        final String sourceUserIdentifier;
        final String sourceUserDisplayName;

        PostContext(
                String id,
                String userId,
                String screenName,
                String name,
                String timestamp,
                String sourcePostIdentifier,
                String sourceUserIdentifier,
                String sourceUserDisplayName
        ) {
            this.id = id;
            this.userId = userId;
            this.screenName = screenName;
            this.name = name;
            this.timestamp = timestamp;
            this.date = extractDate(timestamp);
            this.sourcePostIdentifier = sourcePostIdentifier;
            this.sourceUserIdentifier = sourceUserIdentifier;
            this.sourceUserDisplayName = sourceUserDisplayName;
        }

        public static PostContext from(Object post) {
            return fromText(post == null ? null : post.toString());
        }

        /**
         * Builds the context from an already-materialized post toString. A single call site can
         * resolve every field off one string instead of rebuilding the (large) data class
         * toString once per token.
         */
        public static PostContext fromText(String postText) {
            return new PostContext(
                    NewXUtils.rawSourcePostId(postText),
                    NewXUtils.rawSourceUserId(postText),
                    NewXUtils.rawSourceScreenName(postText),
                    NewXUtils.rawSourceDisplayName(postText),
                    normalizeTimestamp(rawSourceTimestamp(postText)),
                    NewXUtils.rawSourceMediaField(postText, "sourcePostIdentifier"),
                    NewXUtils.rawSourceMediaField(postText, "sourceUserIdentifier"),
                    NewXUtils.rawSourceMediaField(postText, "sourceUserDisplayName")
            );
        }

        /**
         * Stand-in values for the editor preview. Deliberately atypical so a user can tell the
         * preview apart from a real download.
         */
        static PostContext sample() {
            return new PostContext(
                    "1234567890123456789",
                    "1234567890",
                    "jack",
                    "Jack",
                    "2026-01-31-123456",
                    "1234567890123456789",
                    "jack",
                    "Jack"
            );
        }

        @Nullable
        String value(String token) {
            switch (token) {
                case TOKEN_ID:
                    return id;
                case TOKEN_USER_ID:
                    return userId;
                case TOKEN_USER_NAME:
                case TOKEN_SCREEN_NAME_LEGACY:
                    return screenName;
                case TOKEN_NAME:
                case TOKEN_DISPLAY_NAME:
                    return name;
                case TOKEN_TIMESTAMP:
                    return timestamp;
                case TOKEN_DATE:
                    return date;
                case "sourcePostIdentifier":
                    return sourcePostIdentifier;
                case "sourceUserIdentifier":
                    return sourceUserIdentifier;
                case "sourceUserDisplayName":
                    return sourceUserDisplayName;
                default:
                    return null;
            }
        }

        static boolean isKnownToken(String token) {
            return token.equals(TOKEN_ID)
                    || token.equals(TOKEN_USER_ID)
                    || token.equals(TOKEN_USER_NAME)
                    || token.equals(TOKEN_SCREEN_NAME_LEGACY)
                    || token.equals(TOKEN_NAME)
                    || token.equals(TOKEN_DISPLAY_NAME)
                    || token.equals(TOKEN_TIMESTAMP)
                    || token.equals(TOKEN_DATE)
                    || token.equals("sourcePostIdentifier")
                    || token.equals("sourceUserIdentifier")
                    || token.equals("sourceUserDisplayName")
                    || token.equals(TOKEN_MEDIA_INDEX)
                    || token.equals(TOKEN_RESOLUTION)
                    || token.equals(TOKEN_EXTENSION);
        }
    }

    /**
     * Renders a filename for one media item. Unknown tokens are left literal so a typo surfaces in
     * the resulting filename instead of silently collapsing into a collision loop.
     */
    public static String render(
            @Nullable String template,
            PostContext post,
            int index,
            int mediaCount,
            @Nullable String extension
    ) {
        return render(template, post, index, mediaCount, extension, null);
    }

    public static String render(
            @Nullable String template,
            PostContext post,
            int index,
            int mediaCount,
            @Nullable String extension,
            @Nullable String resolution
    ) {
        String pattern = template == null || template.trim().isEmpty() ? DEFAULT_TEMPLATE : template;
        if (post.userId == null && pattern.contains("{" + TOKEN_USER_ID + "}")) {
            pattern = pattern.replace("{" + TOKEN_USER_ID + "}", "{" + TOKEN_USER_NAME + "}");
        }
        String resolvedExtension = sanitizeExtension(extension, "bin");
        String extToken = "{" + TOKEN_EXTENSION + "}";
        String dotExtToken = "." + extToken;
        boolean hasExplicitExt = pattern.contains(extToken);
        boolean needsIndexSuffix = mediaCount > 1 && !pattern.contains("{" + TOKEN_MEDIA_INDEX + "}");
        String indexSuffix = needsIndexSuffix ? "_" + (index + 1) : "";

        // Separate stem and extension before sanitizing so missing tokens before `.{ext}` (e.g.
        // `{userName}_{id}_{resolution}.{ext}`) never collapse `_.ext` into `_ext`, and multi-media
        // suffixes always land before `.ext`.
        if (!hasExplicitExt || pattern.endsWith(dotExtToken)) {
            String stemPattern = pattern.endsWith(dotExtToken)
                    ? pattern.substring(0, pattern.length() - dotExtToken.length())
                    : pattern;
            String stem = sanitizeSegment(
                    renderTokens(stemPattern, post, index, resolvedExtension, resolution),
                    null
            );
            if (stem == null) {
                stem = fallbackStem(post);
            }
            String tail = indexSuffix + "." + resolvedExtension;
            return assembleWithByteCap(stem, tail);
        }

        int dotExtIndex = pattern.lastIndexOf(dotExtToken);
        if (dotExtIndex >= 0) {
            String beforePattern = pattern.substring(0, dotExtIndex);
            String afterPattern = pattern.substring(dotExtIndex + dotExtToken.length());
            String before = sanitizeSegment(
                    renderTokens(beforePattern, post, index, resolvedExtension, resolution),
                    null
            );
            if (before == null) {
                before = fallbackStem(post);
            }
            String after = sanitizeSegment(
                    renderTokens(afterPattern, post, index, resolvedExtension, resolution),
                    null
            );
            String tail = indexSuffix + "." + resolvedExtension + (after != null ? "_" + after : "");
            return assembleWithByteCap(before, tail);
        }

        // Template placed `{ext}` without a preceding dot (e.g. `{id}-{ext}`).
        String stem = sanitizeSegment(
                renderTokens(pattern, post, index, resolvedExtension, resolution),
                null
        );
        if (stem == null) {
            stem = fallbackStem(post);
        }
        return assembleWithByteCap(stem, indexSuffix);
    }

    private static String fallbackStem(PostContext post) {
        return sanitizeSegment(post.screenName, "twitter") + "_"
                + sanitizeSegment(post.id, "post");
    }

    private static String assembleWithByteCap(String stem, String tail) {
        int tailBytes = tail.getBytes(StandardCharsets.UTF_8).length;
        int maxStemBytes = Math.max(1, MAX_FILENAME_UTF8_BYTES - tailBytes);
        String cappedStem = stripTrailingSeparators(truncateUtf8(stem, maxStemBytes));
        if (cappedStem.isEmpty()) {
            cappedStem = "file";
        }
        return cappedStem + tail;
    }

    static String truncateUtf8(String value, int maxBytes) {
        if (value == null || maxBytes <= 0) return "";
        if (value.getBytes(StandardCharsets.UTF_8).length <= maxBytes) return value;
        StringBuilder out = new StringBuilder(Math.min(value.length(), maxBytes));
        int bytes = 0;
        int offset = 0;
        while (offset < value.length()) {
            int codePoint = value.codePointAt(offset);
            int cpBytes = utf8Length(codePoint);
            if (bytes + cpBytes > maxBytes) break;
            out.appendCodePoint(codePoint);
            bytes += cpBytes;
            offset += Character.charCount(codePoint);
        }
        return out.toString();
    }

    private static int utf8Length(int codePoint) {
        if (codePoint <= 0x7F) return 1;
        if (codePoint <= 0x7FF) return 2;
        if (codePoint <= 0xFFFF) return 3;
        return 4;
    }

    /** Preview text for the editor, using the sample context. */
    public static String preview(@Nullable String template) {
        return render(template, PostContext.sample(), 0, 2, "jpg", "1920x1080");
    }

    /** Template validation outcomes. */
    public enum Outcome {
        OK,
        EMPTY,
        UNCLOSED,
        UNKNOWN_TOKEN,
        STATIC,
    }

    /** Validation result: the outcome plus the token that caused it, if any. */
    public static final class Validation {
        public final Outcome outcome;
        @Nullable
        public final String token;

        Validation(Outcome outcome, @Nullable String token) {
            this.outcome = outcome;
            this.token = token;
        }
    }

    /**
     * Validates a template without resolving any string resource, so the contract stays testable
     * and the editor and the settings screen cannot disagree about what is accepted.
     */
    public static Validation validate(@Nullable String template) {
        if (template == null || template.trim().isEmpty()) {
            return new Validation(Outcome.EMPTY, null);
        }

        boolean hasPostToken = false;
        int index = 0;
        while (index < template.length()) {
            int open = template.indexOf('{', index);
            if (open < 0) break;

            int close = template.indexOf('}', open + 1);
            if (close < 0) {
                return new Validation(Outcome.UNCLOSED, null);
            }

            String token = template.substring(open + 1, close);
            if (!PostContext.isKnownToken(token)) {
                return new Validation(Outcome.UNKNOWN_TOKEN, token);
            }
            for (String postToken : POST_TOKENS) {
                if (token.equals(postToken)) hasPostToken = true;
            }
            index = close + 1;
        }

        if (!hasPostToken) {
            return new Validation(Outcome.STATIC, null);
        }
        return new Validation(Outcome.OK, null);
    }

    /** Validator entry point: {@code null} when the template is usable. */
    @Nullable
    public static String validationError(@Nullable String template) {
        Validation validation = validate(template);
        switch (validation.outcome) {
            case EMPTY:
                return stringRef("piko_newx_download_filename_error_empty");
            case UNCLOSED:
                return stringRef("piko_newx_download_filename_error_unclosed");
            case UNKNOWN_TOKEN:
                return formatStringRef(UNKNOWN_TOKEN_MESSAGE, validation.token);
            case STATIC:
                return stringRef("piko_newx_download_filename_error_static");
            default:
                return null;
        }
    }

    private static String renderTokens(
            String pattern,
            PostContext post,
            int index,
            String extension,
            @Nullable String resolution
    ) {
        StringBuilder rendered = new StringBuilder(pattern.length() + 16);
        int cursor = 0;
        while (cursor < pattern.length()) {
            int open = pattern.indexOf('{', cursor);
            if (open < 0) {
                rendered.append(pattern, cursor, pattern.length());
                break;
            }
            rendered.append(pattern, cursor, open);

            int close = pattern.indexOf('}', open + 1);
            if (close < 0) {
                rendered.append(pattern, open, pattern.length());
                break;
            }

            String token = pattern.substring(open + 1, close);
            String value;
            if (token.equals(TOKEN_MEDIA_INDEX)) {
                value = String.valueOf(index + 1);
            } else if (token.equals(TOKEN_EXTENSION)) {
                value = extension;
            } else if (token.equals(TOKEN_RESOLUTION)) {
                value = resolution;
            } else {
                value = post.value(token);
            }

            // A known token the post cannot supply must not leave braces in the filename; an
            // unknown token stays literal so a typo is visible rather than silently collapsing
            // every download onto one name.
            if (value == null && PostContext.isKnownToken(token)) {
                value = "";
            }
            rendered.append(value == null ? pattern.substring(open, close + 1) : value);
            cursor = close + 1;
        }
        return rendered.toString();
    }

    /** Resolves the original post timestamp for reposts before falling back to the outer post. */
    @Nullable
    private static String rawSourceTimestamp(@Nullable String postText) {
        if (postText == null) return null;

        String repostedPost = ToStringParser.fieldValue(postText, "rePostedPost");
        if (repostedPost != null) {
            String repostedCanonical = ToStringParser.fieldValue(repostedPost, "canonicalPost");
            String originalPostText = repostedCanonical != null ? repostedCanonical : repostedPost;
            String originalTimestamp = ToStringParser.fieldValue(originalPostText, "timestamp");
            if (originalTimestamp != null) return originalTimestamp;
        }

        String canonicalPost = ToStringParser.fieldValue(postText, "canonicalPost");
        if (canonicalPost != null) {
            String canonicalTimestamp = ToStringParser.fieldValue(canonicalPost, "timestamp");
            if (canonicalTimestamp != null) return canonicalTimestamp;
        }

        return ToStringParser.fieldValue(postText, "timestamp");
    }

    /** Extracts the {@code YYYY-MM-DD} calendar date from a normalized timestamp, or null. */
    @Nullable
    private static String extractDate(@Nullable String normalizedTimestamp) {
        if (normalizedTimestamp == null) return null;
        String trimmed = normalizedTimestamp.trim();
        if (trimmed.length() >= 10
                && Character.isDigit(trimmed.charAt(0))
                && trimmed.charAt(4) == '-'
                && trimmed.charAt(7) == '-') {
            return trimmed.substring(0, 10);
        }
        return null;
    }

    /** Kotlin {@code Instant.toString()} is ISO-8601; collapse it into a filename-safe stamp. */
    @Nullable
    private static String normalizeTimestamp(@Nullable String raw) {
        if (raw == null) return null;

        String value = raw.trim();
        if (value.isEmpty()) return null;

        int fraction = value.indexOf('.');
        if (fraction > 0) value = value.substring(0, fraction);
        if (value.endsWith("Z")) value = value.substring(0, value.length() - 1);

        value = value.replace('T', '-').replace(":", "");
        return value.isEmpty() ? null : value;
    }

    /**
     * Shared filename sanitizer. Preserves Unicode letters and digits ({@code \p{L}\p{N}}) while
     * stripping filesystem-illegal characters and preventing parent-directory traversal.
     */
    @Nullable
    public static String sanitizeSegment(@Nullable String value, @Nullable String fallback) {
        if (value == null) return fallback;

        String trimmed = value.trim();
        int len = trimmed.length();
        int i = (!trimmed.isEmpty() && trimmed.charAt(0) == '@') ? 1 : 0;
        StringBuilder sb = new StringBuilder(len);
        while (i < len) {
            int cp = trimmed.codePointAt(i);
            int cc = Character.charCount(cp);
            if (cp == '.') {
                int dotEnd = i + cc;
                while (dotEnd < len && trimmed.charAt(dotEnd) == '.') {
                    dotEnd++;
                }
                if (dotEnd - i >= 2) {
                    appendUnderscore(sb);
                } else {
                    sb.append('.');
                }
                i = dotEnd;
            } else if (cp == '_') {
                appendUnderscore(sb);
                i += cc;
            } else if (cp == '-' || isUnicodeLetterOrNumber(cp)) {
                sb.appendCodePoint(cp);
                i += cc;
            } else {
                appendUnderscore(sb);
                i += cc;
            }
        }
        int outStart = 0;
        int outEnd = sb.length();
        while (outStart < outEnd && isSegmentSeparator(sb.charAt(outStart))) outStart++;
        while (outEnd > outStart && isSegmentSeparator(sb.charAt(outEnd - 1))) outEnd--;
        return outStart >= outEnd ? fallback : sb.substring(outStart, outEnd);
    }

    private static String sanitizeExtension(@Nullable String value, String fallback) {
        if (value == null) return fallback;
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c >= 'A' && c <= 'Z') {
                sb.append((char) (c + ('a' - 'A')));
            } else if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) {
                sb.append(c);
            }
        }
        return sb.length() == 0 ? fallback : sb.toString();
    }

    private static String stripTrailingSeparators(String value) {
        int end = value.length();
        while (end > 0 && isSegmentSeparator(value.charAt(end - 1))) {
            end--;
        }
        return end == value.length() ? value : value.substring(0, end);
    }

    private static boolean isSegmentSeparator(char c) {
        return c == '.' || c == '_' || c == '-';
    }

    private static void appendUnderscore(StringBuilder sb) {
        int len = sb.length();
        if (len == 0 || sb.charAt(len - 1) != '_') {
            sb.append('_');
        }
    }

    private static boolean isUnicodeLetterOrNumber(int codePoint) {
        if (Character.isLetter(codePoint)) return true;
        int type = Character.getType(codePoint);
        return type == Character.DECIMAL_DIGIT_NUMBER
                || type == Character.LETTER_NUMBER
                || type == Character.OTHER_NUMBER;
    }

    private static String stringRef(String name) {
        return app.morphe.extension.shared.StringRef.str(name);
    }

    private static String formatStringRef(String name, Object argument) {
        return app.morphe.extension.shared.StringRef.str(name, argument);
    }
}
