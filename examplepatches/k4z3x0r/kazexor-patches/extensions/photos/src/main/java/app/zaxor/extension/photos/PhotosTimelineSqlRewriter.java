/*
 * Portions derived from https://github.com/Akash-Sriram/morphe-google-photos @bed01b4c (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosTimelineSqlRewriter.java
// Java / Android API 26+ / SQLite lexical tokenizer & parenthesis-depth-aware timeline clause rewriter

package app.zaxor.extension.photos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * KazeXor SQLite lexical tokenizer and parenthesis-depth-aware predicate rewriter
 * for {@link PhotosTimelineFilter}.
 *
 * <p>Unlike brittle substring/regex replacement pipelines, this rewriter tokenizes SQLite input
 * (respecting string literals, quoted identifiers, comments, and nested parentheses) so literals
 * and {@code NOT (...)} clauses are never corrupted while supporting arbitrary formatting across
 * Google Photos releases.
 */
public final class PhotosTimelineSqlRewriter {

    public static final String DEFAULT_CAMERA_BUCKET_ID = "-1739773001";

    enum TokenKind {
        WORD,
        STRING_LITERAL,
        QUOTED_IDENT,
        NUMBER,
        OPERATOR,
        LPAREN,
        RPAREN,
        DOT,
        COMMA,
        WHITESPACE,
        COMMENT
    }

    static final class SqlToken {
        final TokenKind kind;
        final String text;
        final String upper;
        final int start;
        final int end;

        SqlToken(TokenKind kind, String text, int start, int end) {
            this.kind = kind;
            this.text = text;
            this.upper = kind == TokenKind.WORD ? text.toUpperCase(Locale.ROOT) : text;
            this.start = start;
            this.end = end;
        }

        boolean isSignificant() {
            return kind != TokenKind.WHITESPACE && kind != TokenKind.COMMENT;
        }
    }

    private PhotosTimelineSqlRewriter() {
    }

    /** Computes AOSP MediaStore BUCKET_ID (lowercase normalized path hash). */
    public static String computeMediaStoreBucketId(String dirPath) {
        if (dirPath == null || dirPath.trim().isEmpty()) return "";
        String norm = dirPath.trim().replace('\\', '/');
        while (norm.endsWith("/") && norm.length() > 1) {
            norm = norm.substring(0, norm.length() - 1);
        }
        return Integer.toString(norm.toLowerCase(Locale.ROOT).hashCode());
    }

    public static boolean isSafeBucketId(String raw) {
        if (raw == null || raw.isEmpty() || raw.length() > 20) return false;
        int start = raw.charAt(0) == '-' ? 1 : 0;
        if (start == raw.length()) return false;
        for (int i = start; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    static String joinBuckets(Set<String> bucketIds) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (String b : bucketIds) {
            if (b == null) continue;
            String trimmed = b.trim();
            if (!isSafeBucketId(trimmed)) continue;
            if (!first) sb.append(',');
            sb.append(trimmed);
            first = false;
        }
        return sb.toString();
    }

    /** Finite-state SQLite lexer preserving exact character offsets for surgical rewriting. */
    static List<SqlToken> tokenizeSql(String sql) {
        List<SqlToken> tokens = new ArrayList<>();
        if (sql == null || sql.isEmpty()) return tokens;
        int len = sql.length();
        int i = 0;
        while (i < len) {
            char c = sql.charAt(i);
            if (Character.isWhitespace(c)) {
                int s = i;
                while (i < len && Character.isWhitespace(sql.charAt(i))) i++;
                tokens.add(new SqlToken(TokenKind.WHITESPACE, sql.substring(s, i), s, i));
                continue;
            }
            if (c == '-' && i + 1 < len && sql.charAt(i + 1) == '-') {
                int s = i;
                i += 2;
                while (i < len && sql.charAt(i) != '\n') i++;
                tokens.add(new SqlToken(TokenKind.COMMENT, sql.substring(s, i), s, i));
                continue;
            }
            if (c == '/' && i + 1 < len && sql.charAt(i + 1) == '*') {
                int s = i;
                i += 2;
                while (i + 1 < len && !(sql.charAt(i) == '*' && sql.charAt(i + 1) == '/')) i++;
                i = Math.min(len, i + 2);
                tokens.add(new SqlToken(TokenKind.COMMENT, sql.substring(s, i), s, i));
                continue;
            }
            if (c == '\'') {
                int s = i++;
                while (i < len) {
                    if (sql.charAt(i) == '\'') {
                        if (i + 1 < len && sql.charAt(i + 1) == '\'') {
                            i += 2;
                        } else {
                            i++;
                            break;
                        }
                    } else {
                        i++;
                    }
                }
                tokens.add(new SqlToken(TokenKind.STRING_LITERAL, sql.substring(s, i), s, i));
                continue;
            }
            if (c == '"' || c == '`' || c == '[') {
                char close = (c == '[') ? ']' : c;
                int s = i++;
                while (i < len && sql.charAt(i) != close) i++;
                if (i < len) i++;
                tokens.add(new SqlToken(TokenKind.QUOTED_IDENT, sql.substring(s, i), s, i));
                continue;
            }
            if (c == '(') {
                tokens.add(new SqlToken(TokenKind.LPAREN, "(", i, i + 1));
                i++;
                continue;
            }
            if (c == ')') {
                tokens.add(new SqlToken(TokenKind.RPAREN, ")", i, i + 1));
                i++;
                continue;
            }
            if (c == '.') {
                tokens.add(new SqlToken(TokenKind.DOT, ".", i, i + 1));
                i++;
                continue;
            }
            if (c == ',') {
                tokens.add(new SqlToken(TokenKind.COMMA, ",", i, i + 1));
                i++;
                continue;
            }
            if (c >= '0' && c <= '9') {
                int s = i++;
                while (i < len && ((sql.charAt(i) >= '0' && sql.charAt(i) <= '9') || sql.charAt(i) == '.')) i++;
                tokens.add(new SqlToken(TokenKind.NUMBER, sql.substring(s, i), s, i));
                continue;
            }
            if (isIdentStart(c)) {
                int s = i++;
                while (i < len && isIdentPart(sql.charAt(i))) i++;
                tokens.add(new SqlToken(TokenKind.WORD, sql.substring(s, i), s, i));
                continue;
            }
            if ((c == '!' || c == '<' || c == '>') && i + 1 < len && sql.charAt(i + 1) == '=') {
                tokens.add(new SqlToken(TokenKind.OPERATOR, sql.substring(i, i + 2), i, i + 2));
                i += 2;
                continue;
            }
            if (c == '<' && i + 1 < len && sql.charAt(i + 1) == '>') {
                tokens.add(new SqlToken(TokenKind.OPERATOR, "<>", i, i + 2));
                i += 2;
                continue;
            }
            tokens.add(new SqlToken(TokenKind.OPERATOR, String.valueOf(c), i, i + 1));
            i++;
        }
        return tokens;
    }

    private static boolean isIdentStart(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    private static boolean isIdentPart(char c) {
        return isIdentStart(c) || (c >= '0' && c <= '9');
    }

    private static List<SqlToken> significantTokens(List<SqlToken> all) {
        List<SqlToken> out = new ArrayList<>(all.size());
        for (SqlToken t : all) {
            if (t.isSignificant()) out.add(t);
        }
        return out;
    }

    private static boolean isWord(List<SqlToken> sig, int idx, String upperWord) {
        return idx >= 0 && idx < sig.size()
                && sig.get(idx).kind == TokenKind.WORD
                && upperWord.equals(sig.get(idx).upper);
    }

    private static boolean isOp(List<SqlToken> sig, int idx, String op) {
        return idx >= 0 && idx < sig.size()
                && sig.get(idx).kind == TokenKind.OPERATOR
                && op.equals(sig.get(idx).text);
    }

    private static boolean isNum(List<SqlToken> sig, int idx, String num) {
        return idx >= 0 && idx < sig.size()
                && sig.get(idx).kind == TokenKind.NUMBER
                && num.equals(sig.get(idx).text);
    }

    private static boolean isDot(List<SqlToken> sig, int idx) {
        return idx >= 0 && idx < sig.size() && sig.get(idx).kind == TokenKind.DOT;
    }

    private static boolean isLParen(List<SqlToken> sig, int idx) {
        return idx >= 0 && idx < sig.size() && sig.get(idx).kind == TokenKind.LPAREN;
    }

    private static boolean isRParen(List<SqlToken> sig, int idx) {
        return idx >= 0 && idx < sig.size() && sig.get(idx).kind == TokenKind.RPAREN;
    }

    /**
     * Checks whether a column at [colIdx] is optionally qualified as `table.col` (matching one of
     * [allowedTables] when non-null) and returns the starting index of the column reference.
     */
    private static int columnRefStart(List<SqlToken> sig, int colIdx, String... allowedTables) {
        if (colIdx >= 2 && isDot(sig, colIdx - 1) && sig.get(colIdx - 2).kind == TokenKind.WORD) {
            if (allowedTables == null || allowedTables.length == 0) {
                return colIdx - 2;
            }
            String tbl = sig.get(colIdx - 2).upper;
            for (String allowed : allowedTables) {
                if (allowed.equals(tbl)) return colIdx - 2;
            }
            return -1;
        }
        return colIdx;
    }

    /**
     * Determines via token-stream structural analysis whether [sql] targets a specific folder
     * bucket, individual item, memory carousel, or edit/upload queue (which must bypass timeline
     * folder filtering). Never mis-triggers on quoted string literals or comments.
     */
    public static boolean isFolderQuery(String sql) {
        if (sql == null || sql.isEmpty()) return false;
        List<SqlToken> sig = significantTokens(tokenizeSql(sql));
        int n = sig.size();
        for (int i = 0; i < n; i++) {
            SqlToken t = sig.get(i);
            if (t.kind != TokenKind.WORD) continue;
            String w = t.upper;

            if ("BUCKET_ID".equals(w)) {
                // Exclude burst_media.bucket_id IS NULL (timeline burst grouping predicate)
                boolean precededByBurst = i >= 2 && isDot(sig, i - 1) && isWord(sig, i - 2, "BURST_MEDIA");
                if (!precededByBurst && (isOp(sig, i + 1, "=") || isWord(sig, i + 1, "IN"))) {
                    return true;
                }
            } else if ("IN_PRIMARY_STORAGE".equals(w) && isWord(sig, i + 1, "IN")) {
                return true;
            } else if (("MEDIA_STORE_ID".equals(w) || "LOCAL_MEDIA_STORE_ID".equals(w))
                    && (isOp(sig, i + 1, "=") || isWord(sig, i + 1, "IN"))) {
                return true;
            } else if ("FROM".equals(w) && isWord(sig, i + 1, "MEMORIES")) {
                return true;
            } else if ("MEMORY_KEY".equals(w) && i >= 2 && isDot(sig, i - 1) && isWord(sig, i - 2, "MEMORIES")
                    && isWord(sig, i + 1, "IN")) {
                return true;
            } else if ("_ID".equals(w) && i >= 2 && isDot(sig, i - 1) && isWord(sig, i - 2, "MEDIA")
                    && (isOp(sig, i + 1, "=") || isWord(sig, i + 1, "IN"))) {
                return true;
            } else if ("MEDIA_KEY".equals(w) && i >= 2 && isDot(sig, i - 1) && isWord(sig, i - 2, "REMOTE_MEDIA")
                    && (isOp(sig, i + 1, "=") || isWord(sig, i + 1, "IN"))) {
                return true;
            } else if ("WHERE".equals(w) && isWord(sig, i + 1, "LOCAL_MEDIA") && isDot(sig, i + 2)
                    && (isWord(sig, i + 3, "DESIRED_STATE") || isWord(sig, i + 3, "STATE"))) {
                return true;
            } else if ("FROM".equals(w) && isWord(sig, i + 1, "EDITS") && isWord(sig, i + 2, "WHERE")
                    && isWord(sig, i + 3, "STATUS") && isOp(sig, i + 4, "=")) {
                return true;
            }
        }
        return false;
    }

    private static final class SpanEdit implements Comparable<SpanEdit> {
        final int start;
        final int end;
        final String replacement;

        SpanEdit(int start, int end, String replacement) {
            this.start = start;
            this.end = end;
            this.replacement = replacement;
        }

        @Override
        public int compareTo(SpanEdit o) {
            int cmp = Integer.compare(this.start, o.start);
            return cmp != 0 ? cmp : Integer.compare(this.end, o.end);
        }
    }

    private static String applyEdits(String src, List<SpanEdit> edits) {
        if (edits.isEmpty()) return src;
        Collections.sort(edits);
        StringBuilder out = new StringBuilder(src.length() + 128);
        int cursor = 0;
        for (SpanEdit e : edits) {
            if (e.start < cursor) continue; // skip overlapping edit safely
            out.append(src, cursor, e.start);
            out.append(e.replacement);
            cursor = e.end;
        }
        out.append(src, cursor, src.length());
        return out.toString();
    }

    /**
     * Token-aware negation check walking backwards past any number of opening parentheses so
     * `NOT owner_package_name IN(...)`, `NOT (media.owner_package_name IN(...))`, and
     * `NOT ((owner_package_name IN(...)))` are all preserved intact.
     */
    private static boolean isPrecededBySqlNot(List<SqlToken> sig, int exprStartIdx) {
        int probe = exprStartIdx - 1;
        while (probe >= 0 && isLParen(sig, probe)) {
            probe--;
        }
        return isWord(sig, probe, "NOT");
    }

    /**
     * Neutralizes stock screenshot/app-package bypasses (`[media.|local_media.]owner_package_name IN(...)`)
     * while preserving negated `NOT (...)` clauses and ignoring string literals/comments.
     */
    static String neutralizeOwnerPackageBypass(String sql) {
        if (sql == null || sql.isEmpty()) return sql;
        List<SqlToken> sig = significantTokens(tokenizeSql(sql));
        List<SpanEdit> edits = new ArrayList<>();
        for (int i = 0; i < sig.size(); i++) {
            if (!isWord(sig, i, "OWNER_PACKAGE_NAME")) continue;
            if (!isWord(sig, i + 1, "IN") || !isLParen(sig, i + 2)) continue;
            int startTok = columnRefStart(sig, i, "MEDIA", "LOCAL_MEDIA");
            if (startTok < 0) continue;
            if (isPrecededBySqlNot(sig, startTok)) continue;
            int charOffset = sig.get(startTok).start;
            edits.add(new SpanEdit(charOffset, charOffset, "0=1 AND "));
        }
        return applyEdits(sql, edits);
    }

    /**
     * Removes stock `OR [media.]has_local = 1` and `OR ([media.]has_local = 1 AND [media.]in_camera_folder = 0)`
     * branches via token-stream pattern matching (resilient to whitespace/newlines).
     */
    private static String stripLocalBypassDisjuncts(String sql) {
        List<SqlToken> sig = significantTokens(tokenizeSql(sql));
        List<SpanEdit> edits = new ArrayList<>();
        int n = sig.size();
        for (int i = 0; i < n; i++) {
            if (!isWord(sig, i, "OR")) continue;
            // Form 1: OR [media.]has_local = 1
            int afterHasLocal = matchColumnEqualsNumber(sig, i + 1, "HAS_LOCAL", "1", "MEDIA");
            if (afterHasLocal > 0) {
                int spanStart = expandLeadingSpace(sql, sig.get(i).start);
                int spanEnd = sig.get(afterHasLocal - 1).end;
                edits.add(new SpanEdit(spanStart, spanEnd, ""));
                i = afterHasLocal - 1;
                continue;
            }
            // Form 2: OR ( [media.]has_local = 1 AND [media.]in_camera_folder = 0 )
            if (isLParen(sig, i + 1)) {
                int p1 = matchColumnEqualsNumber(sig, i + 2, "HAS_LOCAL", "1", "MEDIA");
                if (p1 > 0 && isWord(sig, p1, "AND")) {
                    int p2 = matchColumnEqualsNumber(sig, p1 + 1, "IN_CAMERA_FOLDER", "0", "MEDIA");
                    if (p2 > 0 && isRParen(sig, p2)) {
                        int spanStart = expandLeadingSpace(sql, sig.get(i).start);
                        int spanEnd = sig.get(p2).end;
                        edits.add(new SpanEdit(spanStart, spanEnd, ""));
                        i = p2;
                    }
                }
            }
        }
        return applyEdits(sql, edits);
    }

    private static int expandLeadingSpace(String sql, int start) {
        int s = start;
        while (s > 0 && (sql.charAt(s - 1) == ' ' || sql.charAt(s - 1) == '\t')) {
            s--;
        }
        return s;
    }

    private static int matchColumnEqualsNumber(
            List<SqlToken> sig, int pos, String colUpper, String numText, String... optionalTables) {
        int colPos = pos;
        if (pos + 2 < sig.size() && isDot(sig, pos + 1) && sig.get(pos).kind == TokenKind.WORD) {
            boolean tableOk = optionalTables.length == 0;
            for (String t : optionalTables) {
                if (t.equals(sig.get(pos).upper)) {
                    tableOk = true;
                    break;
                }
            }
            if (!tableOk) return -1;
            colPos = pos + 2;
        }
        if (isWord(sig, colPos, colUpper) && isOp(sig, colPos + 1, "=") && isNum(sig, colPos + 2, numText)) {
            return colPos + 3;
        }
        return -1;
    }

    /**
     * Rewrites a timeline SQL query according to the user's selected device folder bucket IDs.
     * Returns {@code sql} unmodified if it is null, empty, or a non-timeline folder/item query.
     */
    public static String rewriteTimelineSqlQuery(String sql, Set<String> selectedBuckets) {
        if (sql == null || sql.isEmpty() || isFolderQuery(sql)) {
            return sql;
        }

        Set<String> safeSelected = selectedBuckets != null
                ? selectedBuckets
                : Collections.singleton(DEFAULT_CAMERA_BUCKET_ID);
        boolean includeCamera = false;
        Set<String> customNonCamera = new LinkedHashSet<>();
        for (String b : safeSelected) {
            if (b == null) continue;
            String trimmed = b.trim();
            if (!isSafeBucketId(trimmed)) continue;
            if (DEFAULT_CAMERA_BUCKET_ID.equals(trimmed)) {
                includeCamera = true;
            } else {
                customNonCamera.add(trimmed);
            }
        }
        boolean hideCamera = !includeCamera;
        boolean hasCustom = !customNonCamera.isEmpty();

        // Phase 1: Neutralize owner_package_name & has_local screenshot bypasses cleanly via token stream
        String rewritten = neutralizeOwnerPackageBypass(sql);
        rewritten = stripLocalBypassDisjuncts(rewritten);

        String customPredicate = null;
        if (hasCustom) {
            String buckets = joinBuckets(customNonCamera);
            // Looked up per row on purpose: an IN (SELECT ...) list reads the whole table before the first page shows.
            customPredicate = "(EXISTS (SELECT 1 FROM local_media lm WHERE lm.dedup_key = media.dedup_key "
                    + "AND lm.bucket_id IN (" + buckets + ") "
                    + "AND (lm.state = 0 OR lm.state IS NULL) "
                    + "AND (lm.desired_state != 2 OR lm.desired_state IS NULL) "
                    + "AND (lm.trash_timestamp IS NULL OR lm.trash_timestamp = 0)) "
                    + "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) "
                    + "AND media.is_deleted = 0)";
        }

        // Phase 2: Build outer visibility conjunction preserving active cloud items & allowed folders
        String cloudVisibility = "(((media.canonical_media_key IS NOT NULL "
                + "AND EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state = 0)) "
                + "OR (media.has_local = 0 "
                + "AND NOT EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state != 0))) "
                + "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) "
                + "AND media.is_deleted = 0)";

        StringBuilder outerClause = new StringBuilder("(").append(cloudVisibility);
        if (!hideCamera) {
            Set<String> allowedAll = new LinkedHashSet<>(customNonCamera);
            allowedAll.add(DEFAULT_CAMERA_BUCKET_ID);
            outerClause.append(" OR (media.in_camera_folder = 1 AND NOT EXISTS (")
                    .append("SELECT 1 FROM local_media lm WHERE lm.dedup_key = media.dedup_key AND lm.bucket_id NOT IN (")
                    .append(joinBuckets(allowedAll))
                    .append(") AND LOWER(COALESCE(lm.folder_name, '')) != 'camera'))");
        }
        if (customPredicate != null) {
            outerClause.append(" OR ").append(customPredicate);
        }
        outerClause.append(")");
        String topLevelGate = outerClause.toString();

        // Phase 3: Rewrite camera-folder flags & anchor outer gate using token stream at parenthesis depth 0
        rewritten = rewriteCameraPredicates(rewritten, hideCamera, hasCustom ? joinBuckets(customNonCamera) : null);
        rewritten = anchorTopLevelGate(rewritten, topLevelGate);

        // Phase 4: Include custom folders inside is_hidden = 0 checks
        if (customPredicate != null) {
            rewritten = expandIsHiddenForCustomFolders(rewritten, customPredicate);
        }

        return rewritten;
    }

    /**
     * Rewrites a timeline SQL query in {@code BLOCKLIST} mode, hiding local items belonging to any
     * of {@code blockedBuckets} from the main timeline while preserving cloud-only photos, burst
     * grouping, and direct per-folder queries ({@link #isFolderQuery(String)}).
     */
    public static String rewriteTimelineSqlBlocklist(String sql, Set<String> blockedBuckets) {
        if (sql == null || sql.isEmpty() || blockedBuckets == null || blockedBuckets.isEmpty() || isFolderQuery(sql)) {
            return sql;
        }
        String blockedCsv = joinBuckets(blockedBuckets);
        if (blockedCsv.isEmpty()) {
            return sql;
        }
        boolean blockCamera = false;
        for (String b : blockedBuckets) {
            if (b != null && DEFAULT_CAMERA_BUCKET_ID.equals(b.trim())) {
                blockCamera = true;
                break;
            }
        }

        // Neutralize stock screenshot/app-package bypasses so blocked screenshot buckets cannot leak back
        String rewritten = neutralizeOwnerPackageBypass(sql);
        if (blockCamera) {
            rewritten = rewriteCameraPredicatesForBlocklist(rewritten, blockedCsv);
        }

        String blockGate = "(NOT EXISTS ("
                + "SELECT 1 FROM local_media lm WHERE lm.dedup_key = media.dedup_key AND lm.bucket_id IN (" + blockedCsv + ") "
                + "AND (lm.state = 0 OR lm.state IS NULL) "
                + "AND (lm.trash_timestamp IS NULL OR lm.trash_timestamp = 0)))";

        return anchorTopLevelGate(rewritten, blockGate);
    }

    private static String rewriteCameraPredicatesForBlocklist(String sql, String blockedCsv) {
        List<SqlToken> sig = significantTokens(tokenizeSql(sql));
        List<SpanEdit> edits = new ArrayList<>();
        int n = sig.size();
        for (int i = 0; i < n; i++) {
            if (isWord(sig, i, "LOCAL_MEDIA") && isDot(sig, i + 1)
                    && isWord(sig, i + 2, "IN_CAMERA_FOLDER")
                    && isOp(sig, i + 3, "=") && isNum(sig, i + 4, "1")) {
                edits.add(new SpanEdit(sig.get(i).start, sig.get(i + 4).end,
                        "(local_media.in_camera_folder = 1 AND local_media.bucket_id NOT IN (" + blockedCsv + "))"));
                i += 4;
            }
        }
        return applyEdits(sql, edits);
    }

    private static String rewriteCameraPredicates(String sql, boolean hideCamera, String customBucketsCsv) {
        if (!hideCamera && customBucketsCsv == null) return sql;
        List<SqlToken> sig = significantTokens(tokenizeSql(sql));
        List<SpanEdit> edits = new ArrayList<>();
        int n = sig.size();
        for (int i = 0; i < n; i++) {
            // Pattern A: local_media.in_camera_folder = 1
            if (isWord(sig, i, "LOCAL_MEDIA") && isDot(sig, i + 1)
                    && isWord(sig, i + 2, "IN_CAMERA_FOLDER")
                    && isOp(sig, i + 3, "=") && isNum(sig, i + 4, "1")) {
                int s = sig.get(i).start;
                int e = sig.get(i + 4).end;
                String rep;
                if (hideCamera && customBucketsCsv != null) {
                    rep = "local_media.bucket_id IN (" + customBucketsCsv + ")";
                } else if (hideCamera) {
                    rep = "local_media.in_camera_folder = -1";
                } else {
                    rep = "(local_media.in_camera_folder = 1 OR local_media.bucket_id IN (" + customBucketsCsv + "))";
                }
                edits.add(new SpanEdit(s, e, rep));
                i += 4;
                continue;
            }
            // Pattern B: +local_in_camera_folder = 1 (when hiding camera)
            if (hideCamera && isOp(sig, i, "+") && isWord(sig, i + 1, "LOCAL_IN_CAMERA_FOLDER")
                    && isOp(sig, i + 2, "=") && isNum(sig, i + 3, "1")) {
                edits.add(new SpanEdit(sig.get(i).start, sig.get(i + 3).end, "+local_in_camera_folder = -1"));
                i += 3;
            }
        }
        return applyEdits(sql, edits);
    }

    /**
     * Anchors [topLevelGate] into the outer WHERE clause at parenthesis depth 0 (preferring
     * `burst_media.bucket_id IS NULL`, falling back to outer `media.is_deleted = 0`).
     */
    private static String anchorTopLevelGate(String sql, String topLevelGate) {
        List<SqlToken> sig = significantTokens(tokenizeSql(sql));
        int depth = 0;
        int burstAnchorPos = -1;
        int deletedAnchorPos = -1;

        for (int i = 0; i < sig.size(); i++) {
            SqlToken t = sig.get(i);
            if (t.kind == TokenKind.LPAREN) {
                depth++;
                continue;
            }
            if (t.kind == TokenKind.RPAREN) {
                depth = Math.max(0, depth - 1);
                continue;
            }
            if (depth != 0) continue;

            if (burstAnchorPos < 0
                    && isWord(sig, i, "BURST_MEDIA") && isDot(sig, i + 1)
                    && isWord(sig, i + 2, "BUCKET_ID")
                    && isWord(sig, i + 3, "IS") && isWord(sig, i + 4, "NULL")) {
                burstAnchorPos = sig.get(i + 4).end;
            }
            if (deletedAnchorPos < 0
                    && isWord(sig, i, "MEDIA") && isDot(sig, i + 1)
                    && isWord(sig, i + 2, "IS_DELETED")
                    && isOp(sig, i + 3, "=") && isNum(sig, i + 4, "0")) {
                deletedAnchorPos = sig.get(i + 4).end;
            }
        }

        int insertAt = burstAnchorPos >= 0 ? burstAnchorPos : deletedAnchorPos;
        if (insertAt < 0) return sql;
        return sql.substring(0, insertAt) + " AND " + topLevelGate + sql.substring(insertAt);
    }

    /**
     * Expands outer `[+][media.]is_hidden = 0` checks to admit selected custom folders without
     * touching nested subqueries or string literals.
     */
    private static String expandIsHiddenForCustomFolders(String sql, String customPredicate) {
        List<SqlToken> sig = significantTokens(tokenizeSql(sql));
        List<SpanEdit> edits = new ArrayList<>();
        int depth = 0;
        for (int i = 0; i < sig.size(); i++) {
            SqlToken t = sig.get(i);
            if (t.kind == TokenKind.LPAREN) {
                depth++;
                continue;
            }
            if (t.kind == TokenKind.RPAREN) {
                depth = Math.max(0, depth - 1);
                continue;
            }
            if (depth != 0) continue;

            int startIdx = i;
            int cursor = i;
            if (isOp(sig, cursor, "+")) cursor++;
            if (isWord(sig, cursor, "MEDIA") && isDot(sig, cursor + 1)) cursor += 2;
            if (isWord(sig, cursor, "IS_HIDDEN") && isOp(sig, cursor + 1, "=") && isNum(sig, cursor + 2, "0")) {
                int s = sig.get(startIdx).start;
                int e = sig.get(cursor + 2).end;
                String origClause = sql.substring(s, e);
                edits.add(new SpanEdit(s, e, "(" + origClause + " OR " + customPredicate + ")"));
                i = cursor + 2;
            }
        }
        return applyEdits(sql, edits);
    }
}
