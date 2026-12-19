package app.dabrogost.extension.twitch.chat;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe store and pure IRC/GQL message tracker for:
 * <ul>
 *   <li>Preserving and tracking deleted messages ({@code CLEARMSG}) and user timeouts/bans
 *       ({@code CLEARCHAT}) so chat rows stay visible and styled ({@code Mod}, {@code Strikethrough},
 *       or {@code Grey}).</li>
 *   <li>Tracking the logged-in viewer's identity ({@code login} + {@code displayName}) and reply
 *       targets for whole-row mention highlighting with a custom color.</li>
 * </ul>
 */
public final class ChatFeaturesStore {
    private static final int MAX_RECENT_MESSAGES = 600;
    private static final int MAX_DELETED_MESSAGES = 300;
    private static final int MAX_DELETED_USERS = 150;
    private static final int MAX_MENTIONED_REPLIES = 200;

    private static final Object LOCK = new Object();
    private static final Deque<ChatMsgRecord> RECENT_MESSAGES = new ArrayDeque<>(MAX_RECENT_MESSAGES);
    private static final Map<String, ChatMsgRecord> RECENT_BY_ID = new ConcurrentHashMap<>();
    private static final Deque<DeletedRecord> DELETED_MESSAGES = new ArrayDeque<>(MAX_DELETED_MESSAGES);
    private static final ConcurrentHashMap<String, DeletedUserRecord> DELETED_USERS = new ConcurrentHashMap<>();
    private static final Deque<ReplyMentionRecord> MENTIONED_REPLIES = new ArrayDeque<>(MAX_MENTIONED_REPLIES);

    private static volatile String currentUserLogin;
    private static volatile String currentUserDisplayName;
    private static volatile Runnable onStateChangedListener;

    private ChatFeaturesStore() {
    }

    public enum ModerationKind {
        DELETE,
        TIMEOUT,
        BAN
    }

    public static final class ChatMsgRecord {
        public final String msgId;
        public final String roomId;
        public final String loginLower;
        public final String displayNameLower;
        public final String body;
        public final String normalizedWords;
        public final String replyParentLoginLower;
        public final long observedAtMs;

        ChatMsgRecord(
                String msgId,
                String roomId,
                String loginLower,
                String displayNameLower,
                String body,
                String replyParentLoginLower,
                long observedAtMs
        ) {
            this.msgId = msgId;
            this.roomId = roomId;
            this.loginLower = loginLower;
            this.displayNameLower = displayNameLower;
            this.body = body;
            this.normalizedWords = normalizeForMatch(body);
            this.replyParentLoginLower = replyParentLoginLower;
            this.observedAtMs = observedAtMs;
        }
    }

    public static final class DeletedRecord {
        public final ModerationKind kind;
        public final int durationSeconds;
        public final String loginLower;
        public final String displayNameLower;
        public final String rawBody;
        public final String normalizedWords;
        public final long deletedAtMs;

        public DeletedRecord(
                ModerationKind kind,
                int durationSeconds,
                String loginLower,
                String displayNameLower,
                String rawBody,
                long deletedAtMs
        ) {
            this.kind = kind;
            this.durationSeconds = durationSeconds;
            this.loginLower = loginLower;
            this.displayNameLower = displayNameLower;
            this.rawBody = rawBody;
            this.normalizedWords = normalizeForMatch(rawBody);
            this.deletedAtMs = deletedAtMs;
        }

        public String modBadgeLabel() {
            switch (kind) {
                case BAN:
                    return "Banned";
                case TIMEOUT:
                    if (durationSeconds > 0) {
                        return "Timed out " + formatDurationShort(durationSeconds);
                    }
                    return "Timed out";
                case DELETE:
                default:
                    return "Deleted";
            }
        }
    }

    private static final class DeletedUserRecord {
        final ModerationKind kind;
        final int durationSeconds;
        final String loginLower;
        final String displayNameLower;
        final long cutoffAtMs;

        DeletedUserRecord(
                ModerationKind kind,
                int durationSeconds,
                String loginLower,
                String displayNameLower,
                long cutoffAtMs
        ) {
            this.kind = kind;
            this.durationSeconds = durationSeconds;
            this.loginLower = loginLower;
            this.displayNameLower = displayNameLower;
            this.cutoffAtMs = cutoffAtMs;
        }

        DeletedRecord toDeletedRecord() {
            return new DeletedRecord(kind, durationSeconds, loginLower, displayNameLower, "", cutoffAtMs);
        }
    }

    private static final class ReplyMentionRecord {
        final String senderLoginLower;
        final String senderDisplayLower;
        final String normalizedWords;
        final long observedAtMs;

        ReplyMentionRecord(
                String senderLoginLower,
                String senderDisplayLower,
                String normalizedWords,
                long observedAtMs
        ) {
            this.senderLoginLower = senderLoginLower;
            this.senderDisplayLower = senderDisplayLower;
            this.normalizedWords = normalizedWords;
            this.observedAtMs = observedAtMs;
        }
    }

    public static final class ParsedChatLine {
        public final String senderPrimaryLower;
        public final String senderAltLoginLower;
        public final String bodyText;
        public final int bodyStart;
        public final int bodyEnd;

        public ParsedChatLine(
                String senderPrimaryLower,
                String senderAltLoginLower,
                String bodyText,
                int bodyStart,
                int bodyEnd
        ) {
            this.senderPrimaryLower = senderPrimaryLower;
            this.senderAltLoginLower = senderAltLoginLower;
            this.bodyText = bodyText;
            this.bodyStart = bodyStart;
            this.bodyEnd = bodyEnd;
        }

        public boolean matchesUser(String loginLower, String displayLower) {
            if (loginLower != null && !loginLower.isEmpty()) {
                if (loginLower.equals(senderPrimaryLower) || loginLower.equals(senderAltLoginLower)) {
                    return true;
                }
            }
            if (displayLower != null && !displayLower.isEmpty()) {
                if (displayLower.equals(senderPrimaryLower) || displayLower.equals(senderAltLoginLower)) {
                    return true;
                }
            }
            return false;
        }
    }

    public static void setOnStateChangedListener(Runnable listener) {
        onStateChangedListener = listener;
    }

    public static void clearForTests() {
        synchronized (LOCK) {
            RECENT_MESSAGES.clear();
            RECENT_BY_ID.clear();
            DELETED_MESSAGES.clear();
            DELETED_USERS.clear();
            MENTIONED_REPLIES.clear();
        }
        currentUserLogin = null;
        currentUserDisplayName = null;
    }

    public static String getCurrentUserLogin() {
        return currentUserLogin;
    }

    public static String getCurrentUserDisplayName() {
        return currentUserDisplayName;
    }

    public static void setCurrentUserIdentity(String login, String displayName) {
        boolean changed = false;
        if (login != null) {
            String trimmed = login.trim();
            if (!trimmed.isEmpty() && !trimmed.toLowerCase(Locale.US).startsWith("justinfan")) {
                if (!trimmed.equalsIgnoreCase(currentUserLogin)) {
                    currentUserLogin = trimmed.toLowerCase(Locale.US);
                    changed = true;
                }
            }
        }
        if (displayName != null) {
            String trimmed = displayName.trim();
            if (!trimmed.isEmpty() && !trimmed.toLowerCase(Locale.US).startsWith("justinfan")) {
                if (!trimmed.equalsIgnoreCase(currentUserDisplayName)) {
                    currentUserDisplayName = trimmed;
                    changed = true;
                }
            }
        }
        if (changed) {
            notifyStateChanged();
        }
    }

    // -------------------------------------------------------------------------
    // 1. Incoming IRC WebSocket frame processing
    // -------------------------------------------------------------------------

    /**
     * Inspects an incoming WebSocket text frame for viewer identity ({@code 001},
     * {@code GLOBALUSERSTATE}, {@code USERSTATE}), records recent {@code PRIVMSG}s, and—when
     * {@code cfg.showDeleted} is active—intercepts and suppresses {@code CLEARMSG} and
     * user-targeted {@code CLEARCHAT} lines so messages remain visible in chat.
     *
     * @return {@code null} if every line in the frame was suppressed, otherwise the remaining text.
     */
    public static String processIrcWebSocketFrame(String frame, ChatFeaturesConfig.Snapshot cfg) {
        if (frame == null || frame.isEmpty() || cfg == null) {
            return frame;
        }
        if (frame.charAt(0) == '{') {
            return frame;
        }
        boolean hasRelevant = frame.contains("PRIVMSG ")
                || frame.contains("CLEARMSG ")
                || frame.contains("CLEARCHAT ")
                || frame.contains("GLOBALUSERSTATE")
                || frame.contains("USERSTATE ")
                || frame.contains(" 001 ");
        if (!hasRelevant) {
            return frame;
        }

        String[] lines = frame.split("\r\n", -1);
        List<String> kept = null;
        boolean suppressedAny = false;
        boolean recordedModeration = false;
        long now = System.currentTimeMillis();

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            boolean suppressThisLine = false;

            if (!line.isEmpty()) {
                if (line.contains(" 001 ")) {
                    observeWelcomeLogin(line);
                } else if (line.contains(" GLOBALUSERSTATE") || line.contains(" USERSTATE ")) {
                    observeUserState(line);
                } else if (line.charAt(0) == '@' && line.contains(" PRIVMSG ")) {
                    observePrivmsg(line, now);
                } else if (cfg.showDeleted && line.contains(" CLEARMSG ")) {
                    if (handleClearMsg(line, now)) {
                        suppressThisLine = true;
                        recordedModeration = true;
                    }
                } else if (cfg.showDeleted && line.contains(" CLEARCHAT ")) {
                    if (handleClearChat(line, now)) {
                        suppressThisLine = true;
                        recordedModeration = true;
                    }
                }
            }

            if (suppressThisLine) {
                if (!suppressedAny) {
                    suppressedAny = true;
                    kept = new ArrayList<>(lines.length);
                    for (int prev = 0; prev < i; prev++) {
                        kept.add(lines[prev]);
                    }
                }
            } else if (suppressedAny) {
                kept.add(line);
            }
        }

        if (recordedModeration) {
            notifyStateChanged();
        }

        if (!suppressedAny) {
            return frame;
        }
        // Check if any non-empty IRC line remains in this frame.
        boolean anyNonEmpty = false;
        for (String k : kept) {
            if (!k.isEmpty()) {
                anyNonEmpty = true;
                break;
            }
        }
        if (!anyNonEmpty) {
            return null;
        }
        StringBuilder sb = new StringBuilder(frame.length());
        for (int i = 0; i < kept.size(); i++) {
            if (i > 0) sb.append("\r\n");
            sb.append(kept.get(i));
        }
        return sb.toString();
    }

    private static void observeWelcomeLogin(String line) {
        int idx = line.indexOf(" 001 ");
        if (idx < 0) return;
        int start = idx + 5;
        int end = line.indexOf(' ', start);
        String nick = end > start ? line.substring(start, end) : line.substring(start);
        setCurrentUserIdentity(nick, null);
    }

    private static void observeUserState(String line) {
        if (line.charAt(0) != '@') return;
        int space = line.indexOf(' ');
        if (space <= 1) return;
        String tags = line.substring(1, space);
        String displayName = unescapeIrcTag(extractTag(tags, "display-name"));
        if (displayName != null && !displayName.isEmpty()) {
            setCurrentUserIdentity(null, displayName);
        }
    }

    private static void observePrivmsg(String line, long nowMs) {
        int tagsEnd = line.indexOf(' ');
        if (tagsEnd <= 1) return;
        String tags = line.substring(1, tagsEnd);
        String rest = line.substring(tagsEnd + 1);

        int cmdIdx = rest.indexOf(" PRIVMSG ");
        if (cmdIdx < 0) return;
        int bodyColon = rest.indexOf(" :", cmdIdx);
        if (bodyColon < 0) return;

        String rawBody = rest.substring(bodyColon + 2);
        String body = rawBody;
        if (rawBody.startsWith("\u0001ACTION ") && rawBody.endsWith("\u0001") && rawBody.length() > 9) {
            body = rawBody.substring(8, rawBody.length() - 1);
        }

        String login = extractPrefixLogin(rest, cmdIdx);
        String displayName = unescapeIrcTag(extractTag(tags, "display-name"));
        String msgId = extractTag(tags, "id");
        String roomId = extractTag(tags, "room-id");
        String replyParentLogin = extractTag(tags, "reply-parent-user-login");

        String loginLower = login != null ? login.toLowerCase(Locale.US) : "";
        String displayLower = displayName != null && !displayName.isEmpty()
                ? displayName.toLowerCase(Locale.US) : loginLower;
        String replyLower = replyParentLogin != null ? replyParentLogin.toLowerCase(Locale.US) : "";

        ChatMsgRecord rec = new ChatMsgRecord(
                msgId, roomId, loginLower, displayLower, body, replyLower, nowMs);

        synchronized (LOCK) {
            while (RECENT_MESSAGES.size() >= MAX_RECENT_MESSAGES) {
                ChatMsgRecord evicted = RECENT_MESSAGES.pollFirst();
                if (evicted != null && evicted.msgId != null) {
                    RECENT_BY_ID.remove(evicted.msgId);
                }
            }
            RECENT_MESSAGES.addLast(rec);
            if (msgId != null && !msgId.isEmpty()) {
                RECENT_BY_ID.put(msgId, rec);
            }

            // Track direct replies to the logged-in user so reply messages get highlighted too
            String myLogin = currentUserLogin;
            if (!replyLower.isEmpty() && myLogin != null && replyLower.equals(myLogin)
                    && !loginLower.equals(myLogin)) {
                while (MENTIONED_REPLIES.size() >= MAX_MENTIONED_REPLIES) {
                    MENTIONED_REPLIES.pollFirst();
                }
                MENTIONED_REPLIES.addLast(new ReplyMentionRecord(
                        loginLower, displayLower, rec.normalizedWords, nowMs));
            }
        }
    }

    private static boolean handleClearMsg(String line, long nowMs) {
        String tags = "";
        String rest = line;
        if (line.charAt(0) == '@') {
            int sp = line.indexOf(' ');
            if (sp <= 1) return false;
            tags = line.substring(1, sp);
            rest = line.substring(sp + 1);
        }
        String targetMsgId = extractTag(tags, "target-msg-id");
        String loginTag = extractTag(tags, "login");
        String loginLower = loginTag != null ? loginTag.toLowerCase(Locale.US) : "";

        String body = "";
        int cmdIdx = rest.indexOf(" CLEARMSG ");
        if (cmdIdx >= 0) {
            int colon = rest.indexOf(" :", cmdIdx);
            if (colon >= 0) {
                body = rest.substring(colon + 2);
            }
        }

        String displayLower = loginLower;
        if (targetMsgId != null && !targetMsgId.isEmpty()) {
            ChatMsgRecord known = RECENT_BY_ID.get(targetMsgId);
            if (known != null) {
                if (loginLower.isEmpty()) loginLower = known.loginLower;
                displayLower = known.displayNameLower;
                if (body.isEmpty()) body = known.body;
            }
        }
        if (loginLower.isEmpty() && body.isEmpty()) {
            return false;
        }

        DeletedRecord rec = new DeletedRecord(
                ModerationKind.DELETE, 0, loginLower, displayLower, body, nowMs);
        synchronized (LOCK) {
            while (DELETED_MESSAGES.size() >= MAX_DELETED_MESSAGES) {
                DELETED_MESSAGES.pollFirst();
            }
            DELETED_MESSAGES.addLast(rec);
        }
        Log.i(ChatFeaturesConfig.TAG, "Preserved deleted message from " + loginLower);
        return true;
    }

    private static boolean handleClearChat(String line, long nowMs) {
        String tags = "";
        String rest = line;
        if (line.charAt(0) == '@') {
            int sp = line.indexOf(' ');
            if (sp <= 1) return false;
            tags = line.substring(1, sp);
            rest = line.substring(sp + 1);
        }
        int cmdIdx = rest.indexOf(" CLEARCHAT ");
        if (cmdIdx < 0) return false;
        int colon = rest.indexOf(" :", cmdIdx);
        if (colon < 0) {
            // Room-wide /clear (no target user) — let room clear pass through normally.
            return false;
        }
        String targetLogin = rest.substring(colon + 2).trim().toLowerCase(Locale.US);
        if (targetLogin.isEmpty()) {
            return false;
        }
        int durationSec = 0;
        String durTag = extractTag(tags, "ban-duration");
        if (durTag != null && !durTag.isEmpty()) {
            try {
                durationSec = Integer.parseInt(durTag.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        ModerationKind kind = durationSec > 0 ? ModerationKind.TIMEOUT : ModerationKind.BAN;

        // Look up user's displayName from recent messages if available
        String displayLower = targetLogin;
        synchronized (LOCK) {
            for (Iterator<ChatMsgRecord> it = RECENT_MESSAGES.descendingIterator(); it.hasNext(); ) {
                ChatMsgRecord r = it.next();
                if (targetLogin.equals(r.loginLower) && !r.displayNameLower.isEmpty()) {
                    displayLower = r.displayNameLower;
                    break;
                }
            }
            if (DELETED_USERS.size() >= MAX_DELETED_USERS) {
                DELETED_USERS.clear();
            }
            DeletedUserRecord userRec = new DeletedUserRecord(
                    kind, durationSec, targetLogin, displayLower, nowMs);
            DELETED_USERS.put(targetLogin, userRec);
            if (!displayLower.equals(targetLogin)) {
                DELETED_USERS.put(displayLower, userRec);
            }
        }
        Log.i(ChatFeaturesConfig.TAG,
                "Preserved messages for " + (kind == ModerationKind.TIMEOUT ? "timed-out" : "banned")
                        + " user " + targetLogin);
        return true;
    }

    // -------------------------------------------------------------------------
    // 2. GraphQL observer for logged-in viewer identity
    // -------------------------------------------------------------------------

    public static void observeGqlResponse(String responseJson) {
        if (responseJson == null || responseJson.isEmpty() || !responseJson.contains("currentUser")) {
            return;
        }
        try {
            Object parsed = new JSONTokener(responseJson.trim()).nextValue();
            if (parsed instanceof JSONObject) {
                extractCurrentUserFromEnvelope((JSONObject) parsed);
            } else if (parsed instanceof JSONArray) {
                JSONArray arr = (JSONArray) parsed;
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject env = arr.optJSONObject(i);
                    if (env != null) {
                        extractCurrentUserFromEnvelope(env);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void extractCurrentUserFromEnvelope(JSONObject env) {
        JSONObject data = env.optJSONObject("data");
        if (data == null) return;
        JSONObject currentUser = data.optJSONObject("currentUser");
        if (currentUser == null) return;
        String login = currentUser.optString("login", "");
        String displayName = currentUser.optString("displayName", "");
        if (!login.isEmpty() || !displayName.isEmpty()) {
            setCurrentUserIdentity(login, displayName);
        }
    }

    // -------------------------------------------------------------------------
    // 3. Rendered chat row parsing & matching (pure & unit-testable)
    // -------------------------------------------------------------------------

    /**
     * Parses Twitch's React Native {@code chat-message-line} text, which isolates username and body
     * with Unicode FSI/PDI ({@code \u2068...\u2069}), e.g.:
     * {@code "\u200e\uFFFC\u2068username\u2069: \u2068message text\u2069 "}.
     */
    public static ParsedChatLine parseRenderedChatLine(CharSequence raw) {
        if (raw == null || raw.length() == 0) {
            return null;
        }
        String text = raw.toString();
        int fsi1 = text.indexOf('\u2068');
        int pdi1 = fsi1 >= 0 ? text.indexOf('\u2069', fsi1 + 1) : -1;
        if (fsi1 >= 0 && pdi1 > fsi1) {
            String rawSender = text.substring(fsi1 + 1, pdi1).trim();
            int fsi2 = text.indexOf('\u2068', pdi1 + 1);
            int pdi2 = fsi2 >= 0 ? text.indexOf('\u2069', fsi2 + 1) : -1;
            if (fsi2 >= 0 && pdi2 > fsi2) {
                return buildParsedLine(rawSender, text.substring(fsi2 + 1, pdi2), fsi2 + 1, pdi2);
            }
            // Fallback: body starts after ": " or " " following pdi1
            int after = pdi1 + 1;
            if (text.startsWith(": ", after)) {
                after += 2;
            } else if (after < text.length() && text.charAt(after) == ' ') {
                after += 1;
            }
            int end = trimTrailingWhitespaceEnd(text, after);
            if (end > after) {
                return buildParsedLine(rawSender, text.substring(after, end), after, end);
            }
            return null;
        }

        // Fallback when isolates aren't present: look for ": "
        int sep = text.indexOf(": ");
        if (sep > 0 && sep + 2 < text.length()) {
            String prefix = text.substring(0, sep);
            String cleanedSender = stripLeadingNonNamePrefix(prefix);
            int bodyStart = sep + 2;
            int bodyEnd = trimTrailingWhitespaceEnd(text, bodyStart);
            if (!cleanedSender.isEmpty() && bodyEnd > bodyStart) {
                return buildParsedLine(cleanedSender, text.substring(bodyStart, bodyEnd), bodyStart, bodyEnd);
            }
        }
        return null;
    }

    private static ParsedChatLine buildParsedLine(
            String rawSender,
            String bodyText,
            int bodyStart,
            int bodyEnd
    ) {
        if (rawSender == null || rawSender.isEmpty()) {
            return null;
        }
        String senderLower = rawSender.toLowerCase(Locale.US);
        String altLogin = "";
        // Localized Twitch display names render as "LocalizedName (login)"
        int openParen = senderLower.lastIndexOf('(');
        int closeParen = senderLower.lastIndexOf(')');
        if (openParen > 0 && closeParen == senderLower.length() - 1 && closeParen > openParen + 1) {
            altLogin = senderLower.substring(openParen + 1, closeParen).trim();
            senderLower = senderLower.substring(0, openParen).trim();
        }
        return new ParsedChatLine(senderLower, altLogin, bodyText, bodyStart, bodyEnd);
    }

    /**
     * Checks whether a rendered chat line corresponds to a suppressed {@code CLEARMSG} or
     * {@code CLEARCHAT} moderation event.
     *
     * @param line        Parsed sender and body from {@code chat-message-line}.
     * @param rowFirstSeenMs Epoch ms when this message row was first observed on screen (used so a
     *                       user's NEW messages sent AFTER a timeout are not marked deleted).
     */
    public static DeletedRecord findDeletedMatch(ParsedChatLine line, long rowFirstSeenMs) {
        if (line == null) {
            return null;
        }
        // 1. Check user-level CLEARCHAT (timeout/ban) with timestamp cutoff
        DeletedUserRecord userRec = lookupDeletedUser(line);
        if (userRec != null && rowFirstSeenMs <= userRec.cutoffAtMs + 1_500L) {
            return userRec.toDeletedRecord();
        }

        // 2. Check message-level CLEARMSG
        String renderedNorm = normalizeForMatch(line.bodyText);
        synchronized (LOCK) {
            for (Iterator<DeletedRecord> it = DELETED_MESSAGES.descendingIterator(); it.hasNext(); ) {
                DeletedRecord rec = it.next();
                if (!line.matchesUser(rec.loginLower, rec.displayNameLower)) {
                    continue;
                }
                if (matchesDeletedBody(renderedNorm, line.bodyText, rec.normalizedWords, rec.rawBody)) {
                    return rec;
                }
            }
        }
        return null;
    }

    private static DeletedUserRecord lookupDeletedUser(ParsedChatLine line) {
        DeletedUserRecord r = DELETED_USERS.get(line.senderPrimaryLower);
        if (r != null) return r;
        if (line.senderAltLoginLower != null && !line.senderAltLoginLower.isEmpty()) {
            return DELETED_USERS.get(line.senderAltLoginLower);
        }
        return null;
    }

    /**
     * Matches rendered body text (where inline emotes are replaced by {@code \uFFFC}) against the
     * raw IRC deleted message body.
     */
    static boolean matchesDeletedBody(
            String renderedNorm,
            String renderedRaw,
            String deletedNorm,
            String deletedRaw
    ) {
        if (renderedNorm.isEmpty()) {
            // Emote-only rendered message (contains only \uFFFC placeholders)
            return renderedRaw != null && renderedRaw.indexOf('\uFFFC') >= 0
                    && deletedRaw != null && !deletedRaw.trim().isEmpty();
        }
        if (renderedNorm.equals(deletedNorm)) {
            return true;
        }
        if (deletedNorm.isEmpty()) {
            return false;
        }
        // Rendered body had emote codes stripped to \uFFFC, so every non-emote word in renderedNorm
        // must appear in order inside deletedNorm.
        String[] renderedWords = renderedNorm.split(" ");
        String[] deletedWords = deletedNorm.split(" ");
        if (renderedWords.length > deletedWords.length) {
            return false;
        }
        int dIdx = 0;
        for (String rw : renderedWords) {
            boolean found = false;
            while (dIdx < deletedWords.length) {
                if (deletedWords[dIdx++].equals(rw)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns {@code true} if {@code line} mentions the logged-in user (either directly by
     * {@code @login}, {@code login}, {@code @displayName}, {@code displayName}, or as a direct
     * Twitch thread reply to the logged-in user). Messages sent by the current user themselves
     * are not highlighted.
     */
    public static boolean isMentioningCurrentUser(ParsedChatLine line) {
        return isMentioningUser(line, currentUserLogin, currentUserDisplayName);
    }

    public static boolean isMentioningUser(
            ParsedChatLine line,
            String userLogin,
            String userDisplayName
    ) {
        if (line == null) {
            return false;
        }
        String loginLower = userLogin != null ? userLogin.trim().toLowerCase(Locale.US) : "";
        String displayLower = userDisplayName != null ? userDisplayName.trim().toLowerCase(Locale.US) : "";
        if (loginLower.isEmpty() && displayLower.isEmpty()) {
            return false;
        }
        // Don't self-highlight the user's own messages
        if (line.matchesUser(loginLower, displayLower)) {
            return false;
        }

        if (containsUserMention(line.bodyText, loginLower)
                || (!displayLower.isEmpty() && !displayLower.equals(loginLower)
                && containsUserMention(line.bodyText, displayLower))) {
            return true;
        }

        // Check tracked direct replies (where reply-parent-user-login == currentUserLogin)
        String renderedNorm = normalizeForMatch(line.bodyText);
        synchronized (LOCK) {
            for (Iterator<ReplyMentionRecord> it = MENTIONED_REPLIES.descendingIterator(); it.hasNext(); ) {
                ReplyMentionRecord r = it.next();
                if (line.matchesUser(r.senderLoginLower, r.senderDisplayLower)
                        && matchesDeletedBody(renderedNorm, line.bodyText, r.normalizedWords, r.normalizedWords)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Case-insensitive token/word-boundary match for {@code @target} or {@code target}. */
    public static boolean containsUserMention(String body, String targetLower) {
        if (body == null || body.isEmpty() || targetLower == null || targetLower.isEmpty()) {
            return false;
        }
        int len = body.length();
        int i = 0;
        while (i < len) {
            while (i < len && Character.isWhitespace(body.charAt(i))) {
                i++;
            }
            int start = i;
            while (i < len && !Character.isWhitespace(body.charAt(i))) {
                i++;
            }
            if (i <= start) continue;
            String token = body.substring(start, i);
            String cleaned = stripMentionPunctuation(token);
            if (cleaned.equalsIgnoreCase(targetLower)) {
                return true;
            }
        }
        return false;
    }

    private static String stripMentionPunctuation(String token) {
        int start = 0;
        int end = token.length();
        // Strip leading wrapper punctuation and optional '@'
        while (start < end && isLeadingMentionWrap(token.charAt(start))) {
            start++;
        }
        if (start < end && token.charAt(start) == '@') {
            start++;
        }
        // Strip trailing punctuation (commas, periods, exclamation, question, quotes, brackets, possessives)
        while (end > start && isTrailingMentionPunct(token.charAt(end - 1))) {
            end--;
        }
        if (end - start > 2 && token.charAt(end - 2) == '\''
                && (token.charAt(end - 1) == 's' || token.charAt(end - 1) == 'S')) {
            end -= 2;
        }
        return token.substring(start, end);
    }

    private static boolean isLeadingMentionWrap(char c) {
        return c == '(' || c == '[' || c == '{' || c == '<'
                || c == '"' || c == '\'' || c == '*' || c == '/'
                || c == '\u200E' || c == '\u2068' || c == '\uFFFC';
    }

    private static boolean isTrailingMentionPunct(char c) {
        return c == ',' || c == '.' || c == '!' || c == '?' || c == ':' || c == ';'
                || c == ')' || c == ']' || c == '}' || c == '>'
                || c == '"' || c == '\'' || c == '*' || c == '\u2069' || c == '\uFFFC';
    }

    private static String normalizeForMatch(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(text.length());
        boolean prevSpace = true;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\uFFFC' || c == '\u200E' || c == '\u200F' || c == '\u2068' || c == '\u2069'
                    || c == '\u034F' || c == '\u200B' || c == '\u200C' || c == '\u200D' || c == '\uFEFF') {
                if (!prevSpace) {
                    sb.append(' ');
                    prevSpace = true;
                }
                continue;
            }
            if (Character.isWhitespace(c)) {
                if (!prevSpace) {
                    sb.append(' ');
                    prevSpace = true;
                }
            } else {
                sb.append(Character.toLowerCase(c));
                prevSpace = false;
            }
        }
        int len = sb.length();
        if (len > 0 && sb.charAt(len - 1) == ' ') {
            sb.setLength(len - 1);
        }
        return sb.toString();
    }

    private static int trimTrailingWhitespaceEnd(String s, int minStart) {
        int end = s.length();
        while (end > minStart && Character.isWhitespace(s.charAt(end - 1))) {
            end--;
        }
        return end;
    }

    private static String stripLeadingNonNamePrefix(String prefix) {
        int idx = prefix.length();
        while (idx > 0) {
            char c = prefix.charAt(idx - 1);
            if (c == '\uFFFC' || c == '\u200E' || c == '\u00A0') {
                break;
            }
            idx--;
        }
        return prefix.substring(idx).trim();
    }

    private static String extractPrefixLogin(String rest, int cmdIdx) {
        if (!rest.startsWith(":")) return "";
        int bang = rest.indexOf('!');
        if (bang > 1 && bang < cmdIdx) {
            return rest.substring(1, bang);
        }
        return "";
    }

    private static String extractTag(String tagsSection, String key) {
        if (tagsSection == null || tagsSection.isEmpty()) return null;
        String prefix = key + "=";
        int start = 0;
        int len = tagsSection.length();
        while (start < len) {
            int semi = tagsSection.indexOf(';', start);
            int end = semi < 0 ? len : semi;
            if (end - start >= prefix.length() && tagsSection.startsWith(prefix, start)) {
                return tagsSection.substring(start + prefix.length(), end);
            }
            if (semi < 0) break;
            start = semi + 1;
        }
        return null;
    }

    private static String unescapeIrcTag(String value) {
        if (value == null || value.indexOf('\\') < 0) {
            return value;
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                switch (next) {
                    case ':': sb.append(';'); break;
                    case 's': sb.append(' '); break;
                    case '\\': sb.append('\\'); break;
                    case 'r': sb.append('\r'); break;
                    case 'n': sb.append('\n'); break;
                    default: sb.append(next); break;
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String formatDurationShort(int seconds) {
        if (seconds < 60) return seconds + "s";
        if (seconds < 3600) {
            int mins = seconds / 60;
            int rem = seconds % 60;
            return rem == 0 ? (mins + "m") : (mins + "m" + rem + "s");
        }
        int hours = seconds / 3600;
        int mins = (seconds % 3600) / 60;
        return mins == 0 ? (hours + "h") : (hours + "h" + mins + "m");
    }

    private static void notifyStateChanged() {
        Runnable listener = onStateChangedListener;
        if (listener != null) {
            try {
                listener.run();
            } catch (Throwable ignored) {
            }
        }
    }
}
