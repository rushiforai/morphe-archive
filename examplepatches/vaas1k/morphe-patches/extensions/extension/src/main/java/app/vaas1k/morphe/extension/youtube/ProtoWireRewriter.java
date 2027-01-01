package app.vaas1k.morphe.extension.youtube;

import android.os.Looper;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import app.morphe.extension.youtube.patches.VideoInformation;

/**
 * Walks YouTube Elements protobuf payloads in memory and replaces server-truncated titles or
 * descriptions (ending with "…", "...", or "...more" / "See more" / "Read more") with the full
 * text fetched via {@link VideoFullTextFetcher}, re-encoding enclosing length-delimited fields.
 */
final class ProtoWireRewriter {
    private static final int MAX_DEPTH = 24;
    private static final int MIN_CANDIDATE_CHARS = 15;
    private static final int MIN_PREFIX_CHARS = 10;

    private static final byte[] MARKER_VI = "/vi/".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] MARKER_VI_WEBP = "/vi_webp/".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] MARKER_ELLIPSIS_UTF8 = "\u2026".getBytes(StandardCharsets.UTF_8);
    private static final byte[] MARKER_THREE_DOTS = "...".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] MARKER_VIDEO_METADATA = "video_metadata".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] MARKER_DESC_BODY = "description_body".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] MARKER_DESC_RICH_TEXT = "description_rich_text".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] MARKER_DESC_BODY_STATE =
            "structured-description-body-state-id".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] MARKER_VIDEO_DESC_HEADER =
            "video_description_header".getBytes(StandardCharsets.US_ASCII);

    private static final String[] TRUNCATION_ACTION_SUFFIXES = {
            "see more",
            "read more",
            "show more",
            "читать далее",
            "читать дальше",
            "показать ещё",
            "показать еще",
            "more",
            "ещё",
            "еще"
    };

    private ProtoWireRewriter() {
    }

    static byte[] rewriteIfTruncated(byte[] protoBytes) {
        if (protoBytes == null || protoBytes.length < 24) {
            return protoBytes;
        }

        boolean hasWatchOrDescContext = containsBytes(protoBytes, 0, protoBytes.length, MARKER_VIDEO_METADATA)
                || containsBytes(protoBytes, 0, protoBytes.length, MARKER_DESC_BODY)
                || containsBytes(protoBytes, 0, protoBytes.length, MARKER_DESC_RICH_TEXT)
                || containsBytes(protoBytes, 0, protoBytes.length, MARKER_DESC_BODY_STATE)
                || containsBytes(protoBytes, 0, protoBytes.length, MARKER_VIDEO_DESC_HEADER);

        String rootFallbackVideoId = null;
        if (hasWatchOrDescContext) {
            ExpandReadMore.ensureDescriptionExpanded();
            try {
                String currentId = VideoInformation.getVideoId();
                if (VideoFullTextFetcher.isValidVideoId(currentId)) {
                    rootFallbackVideoId = currentId;
                    VideoFullTextFetcher.prefetch(currentId);
                }
            } catch (Throwable ignored) {
            }
        }

        // Fast pre-check with zero allocations: skip payloads that have no truncation marker or
        // no video context at all.
        boolean hasEllipsis = containsBytes(protoBytes, 0, protoBytes.length, MARKER_ELLIPSIS_UTF8)
                || containsBytes(protoBytes, 0, protoBytes.length, MARKER_THREE_DOTS);
        if (!hasEllipsis) {
            return protoBytes;
        }

        boolean hasVi = containsBytes(protoBytes, 0, protoBytes.length, MARKER_VI)
                || containsBytes(protoBytes, 0, protoBytes.length, MARKER_VI_WEBP);

        if (!hasVi && !hasWatchOrDescContext) {
            return protoBytes;
        }

        boolean allowBlocking = Looper.myLooper() != Looper.getMainLooper();
        byte[] rewritten = rewriteMessage(protoBytes, 0, protoBytes.length, rootFallbackVideoId,
                allowBlocking, 0);
        return rewritten != null ? rewritten : protoBytes;
    }

    /**
     * Rewrites a protobuf message slice {@code data[start..end)}.
     * Returns {@code null} if nothing inside changed (or if invalid wire format).
     */
    private static byte[] rewriteMessage(
            byte[] data,
            int start,
            int end,
            String inheritedVideoId,
            boolean allowBlocking,
            int depth
    ) {
        if (depth > MAX_DEPTH || start >= end) {
            return null;
        }

        // Validate that [start, end) parses cleanly as a protobuf message before attempting edits.
        if (!isValidProtoMessage(data, start, end)) {
            return null;
        }

        // Determine unique videoId for this subtree if present.
        String uniqueId = findUniqueVideoId(data, start, end);
        String activeVideoId = (uniqueId != null)
                ? (uniqueId.isEmpty() ? null : uniqueId)
                : inheritedVideoId;

        boolean changed = false;
        ByteArrayOutputStream out = null;

        int pos = start;
        while (pos < end) {
            int segStart = pos;
            long tag = readVarint(data, pos, end);
            if (tag <= 0) {
                return null;
            }
            pos = skipVarint(data, pos, end);
            int wireType = (int) (tag & 7L);

            if (wireType == 0) {
                int next = skipVarint(data, pos, end);
                if (next < 0) return null;
                pos = next;
                if (changed) {
                    out.write(data, segStart, pos - segStart);
                }
            } else if (wireType == 1) {
                if (pos + 8 > end) return null;
                pos += 8;
                if (changed) {
                    out.write(data, segStart, pos - segStart);
                }
            } else if (wireType == 5) {
                if (pos + 4 > end) return null;
                pos += 4;
                if (changed) {
                    out.write(data, segStart, pos - segStart);
                }
            } else if (wireType == 2) {
                long lenLong = readVarint(data, pos, end);
                if (lenLong < 0 || lenLong > end - pos) return null;
                int vStart = skipVarint(data, pos, end);
                if (vStart < 0) return null;
                int len = (int) lenLong;
                int vEnd = vStart + len;
                if (vEnd > end) return null;
                pos = vEnd;

                byte[] replacementPayload = null;

                // 1) Check if this length-delimited field is a candidate truncated UTF-8 string.
                if (activeVideoId != null && len >= MIN_CANDIDATE_CHARS) {
                    String candidate = decodeCandidateUtf8(data, vStart, vEnd);
                    if (candidate != null) {
                        String fullText = maybeResolveFullText(candidate, activeVideoId, allowBlocking);
                        if (fullText != null) {
                            replacementPayload = fullText.getBytes(StandardCharsets.UTF_8);
                        }
                    }
                }

                // 2) Otherwise recurse into sub-message if it looks nested.
                if (replacementPayload == null && len >= 4 && depth < MAX_DEPTH) {
                    replacementPayload = rewriteMessage(data, vStart, vEnd, activeVideoId,
                            allowBlocking, depth + 1);
                }

                if (replacementPayload != null) {
                    if (!changed) {
                        changed = true;
                        out = new ByteArrayOutputStream((end - start) + 256);
                        out.write(data, start, segStart - start);
                    }
                    writeVarint(out, tag);
                    writeVarint(out, replacementPayload.length);
                    out.write(replacementPayload, 0, replacementPayload.length);
                } else if (changed) {
                    out.write(data, segStart, pos - segStart);
                }
            } else {
                return null;
            }
        }

        return changed ? out.toByteArray() : null;
    }

    private static String maybeResolveFullText(String s, String videoId, boolean allowBlocking) {
        String prefix = extractTruncationPrefix(s);
        if (prefix == null || prefix.length() < MIN_PREFIX_CHARS) {
            return null;
        }

        VideoFullTextFetcher.VideoText meta = VideoFullTextFetcher.getOrFetch(videoId, allowBlocking);
        if (meta == null) {
            return null;
        }

        if (meta.title != null && meta.title.length() > s.length()
                && startsWithNormalized(meta.title, prefix)) {
            return meta.title;
        }
        if (meta.description != null && meta.description.length() > s.length()
                && startsWithNormalized(meta.description, prefix)) {
            return meta.description;
        }
        return null;
    }

    private static String extractTruncationPrefix(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim();
        if (s.length() < MIN_CANDIDATE_CHARS) {
            return null;
        }
        // Reject URLs, template/entity keys, or identifier tokens.
        if (s.contains("://") || s.contains("eml-fe") || s.contains("googleapis.com")
                || s.contains("/vi/")) {
            return null;
        }

        String lower = s.toLowerCase(Locale.ROOT);
        boolean matchedSuffix = false;

        for (String action : TRUNCATION_ACTION_SUFFIXES) {
            if (lower.endsWith(action)) {
                int cut = s.length() - action.length();
                // Require separator (whitespace, ellipsis, dots, or NBSP) before action word unless it's "more" after "..."
                if (cut > 0) {
                    char before = s.charAt(cut - 1);
                    if (Character.isWhitespace(before) || before == '\u2026' || before == '.'
                            || before == '\u00A0') {
                        s = s.substring(0, cut).trim();
                        matchedSuffix = true;
                        break;
                    }
                }
            }
        }

        // Strip trailing ellipsis ("…" or "...")
        while (s.endsWith("\u2026") || s.endsWith("...")) {
            matchedSuffix = true;
            if (s.endsWith("\u2026")) {
                s = s.substring(0, s.length() - 1).trim();
            } else {
                s = s.substring(0, s.length() - 3).trim();
            }
        }

        if (!matchedSuffix || s.length() < MIN_PREFIX_CHARS) {
            return null;
        }
        return s;
    }

    private static boolean startsWithNormalized(String full, String prefix) {
        if (full.startsWith(prefix)) {
            return true;
        }
        String normFull = collapseWhitespace(full);
        String normPrefix = collapseWhitespace(prefix);
        return normFull.startsWith(normPrefix);
    }

    private static String collapseWhitespace(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        boolean prevSpace = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c) || c == '\u00A0') {
                if (!prevSpace && sb.length() > 0) {
                    sb.append(' ');
                    prevSpace = true;
                }
            } else {
                sb.append(c);
                prevSpace = false;
            }
        }
        if (prevSpace && sb.length() > 0) {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    /**
     * Decodes {@code data[start..end)} as strict UTF-8 text if it contains only valid printable/whitespace
     * characters and ends with an ellipsis or truncation action cue.
     */
    private static String decodeCandidateUtf8(byte[] data, int start, int end) {
        if (!containsBytes(data, start, end, MARKER_ELLIPSIS_UTF8)
                && !containsBytes(data, start, end, MARKER_THREE_DOTS)) {
            // Also allow explicit trailing action suffixes ("see more", "read more", etc.)
            // only if ASCII/UTF-8 letters exist cleanly.
            boolean hasAsciiMore = endsWithIgnoreCaseAscii(data, start, end, "more")
                    || endsWithIgnoreCaseUtf8(data, start, end);
            if (!hasAsciiMore) {
                return null;
            }
        }

        try {
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT);
            CharBuffer cb = decoder.decode(ByteBuffer.wrap(data, start, end - start));
            String str = cb.toString();
            if (str.length() < MIN_CANDIDATE_CHARS) {
                return null;
            }
            for (int i = 0; i < str.length(); i++) {
                char c = str.charAt(i);
                if (c < 0x20 && c != '\n' && c != '\r' && c != '\t') {
                    return null;
                }
            }
            return str;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean endsWithIgnoreCaseAscii(byte[] data, int start, int end, String suffix) {
        int sLen = suffix.length();
        // Trim trailing ASCII spaces
        int e = end;
        while (e > start && data[e - 1] <= ' ' && data[e - 1] > 0) {
            e--;
        }
        if (e - start < sLen) {
            return false;
        }
        for (int i = 0; i < sLen; i++) {
            byte b = data[e - sLen + i];
            char c = (char) (b & 0xFF);
            if (Character.toLowerCase(c) != suffix.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    private static boolean endsWithIgnoreCaseUtf8(byte[] data, int start, int end) {
        // Quick byte check for Cyrillic 'ещё'/'еще'/'далее'/'дальше' final letters
        if (end - start < 6) {
            return false;
        }
        int e = end;
        while (e > start && data[e - 1] == ' ') {
            e--;
        }
        return e >= start + 2 && (data[e - 2] & 0xFF) == 0xD1;
    }

    /**
     * Scans {@code data[start..end)} for {@code /vi/<id>} or {@code /vi_webp/<id>}.
     * Returns:
     * - {@code null} if no videoId URL is found,
     * - {@code ""} (empty string) if multiple distinct videoIds exist (e.g., shelf container),
     * - the 11-character videoId if exactly 1 unique videoId exists.
     */
    private static String findUniqueVideoId(byte[] data, int start, int end) {
        String found = null;
        found = scanVideoIdMarker(data, start, end, MARKER_VI, found);
        if ("".equals(found)) {
            return "";
        }
        found = scanVideoIdMarker(data, start, end, MARKER_VI_WEBP, found);
        return found;
    }

    private static String scanVideoIdMarker(byte[] data, int start, int end, byte[] marker, String current) {
        int mLen = marker.length;
        int limit = end - mLen - 11;
        for (int i = start; i <= limit; i++) {
            boolean match = true;
            for (int j = 0; j < mLen; j++) {
                if (data[i + j] != marker[j]) {
                    match = false;
                    break;
                }
            }
            if (!match) {
                continue;
            }
            int idStart = i + mLen;
            if (!isVideoIdBytes(data, idStart)) {
                continue;
            }
            // Next char after 11-byte ID (if within bounds) should be '/' or end of field
            int after = idStart + 11;
            if (after < end && data[after] != '/') {
                continue;
            }
            String id = new String(data, idStart, 11, StandardCharsets.US_ASCII);
            if (current == null) {
                current = id;
            } else if (!current.equals(id)) {
                return "";
            }
            i = after;
        }
        return current;
    }

    private static boolean isVideoIdBytes(byte[] data, int offset) {
        for (int i = 0; i < 11; i++) {
            int b = data[offset + i] & 0xFF;
            if (!((b >= 'A' && b <= 'Z') || (b >= 'a' && b <= 'z')
                    || (b >= '0' && b <= '9') || b == '-' || b == '_')) {
                return false;
            }
        }
        return true;
    }

    private static boolean containsBytes(byte[] data, int start, int end, byte[] needle) {
        int nLen = needle.length;
        if (nLen == 0 || end - start < nLen) {
            return false;
        }
        byte first = needle[0];
        int max = end - nLen;
        for (int i = start; i <= max; i++) {
            if (data[i] != first) {
                continue;
            }
            boolean match = true;
            for (int j = 1; j < nLen; j++) {
                if (data[i + j] != needle[j]) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return true;
            }
        }
        return false;
    }

    private static boolean isValidProtoMessage(byte[] data, int start, int end) {
        int pos = start;
        int fieldCount = 0;
        while (pos < end) {
            long tag = readVarint(data, pos, end);
            if (tag <= 0) {
                return false;
            }
            long fieldNum = tag >>> 3;
            int wireType = (int) (tag & 7L);
            if (fieldNum == 0 || fieldNum > 536_870_911L) {
                return false;
            }
            pos = skipVarint(data, pos, end);
            if (pos < 0) {
                return false;
            }
            switch (wireType) {
                case 0:
                    pos = skipVarint(data, pos, end);
                    if (pos < 0) return false;
                    break;
                case 1:
                    if (pos + 8 > end) return false;
                    pos += 8;
                    break;
                case 2:
                    long lenLong = readVarint(data, pos, end);
                    if (lenLong < 0) return false;
                    pos = skipVarint(data, pos, end);
                    if (pos < 0 || lenLong > end - pos) return false;
                    pos += (int) lenLong;
                    break;
                case 5:
                    if (pos + 4 > end) return false;
                    pos += 4;
                    break;
                default:
                    return false;
            }
            fieldCount++;
        }
        return pos == end && fieldCount > 0;
    }

    private static long readVarint(byte[] data, int pos, int end) {
        long result = 0L;
        int shift = 0;
        while (pos < end && shift < 64) {
            int b = data[pos++] & 0xFF;
            result |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                return result;
            }
            shift += 7;
        }
        return -1L;
    }

    private static int skipVarint(byte[] data, int pos, int end) {
        int limit = Math.min(end, pos + 10);
        while (pos < limit) {
            if ((data[pos++] & 0x80) == 0) {
                return pos;
            }
        }
        return -1;
    }

    private static void writeVarint(ByteArrayOutputStream out, long value) {
        long v = value;
        while ((v & ~0x7FL) != 0L) {
            out.write((int) ((v & 0x7F) | 0x80));
            v >>>= 7;
        }
        out.write((int) v);
    }
}
