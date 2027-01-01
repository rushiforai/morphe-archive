package app.ra1nify.f4t.extension.twitter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parsed notification model. */
final class NotificationModel {

    String sortIndex = "";
    String entryId = "";
    String notificationId = "";
    String message = "";
    String contextText = "";
    String url = "";
    String iconName = "";
    long timestampMs;

    private static final Pattern RICH_TEXT_PATTERN =
            Pattern.compile("richMessage=RichText\\(text=(.*?),\\s*entities=", Pattern.DOTALL);
    private static final Pattern CONTEXT_TEXT_PATTERN =
            Pattern.compile("contextText=(?:RichText\\(text=)?(.*?)(?:,\\s*entities=|\\)|,\\s*[a-zA-Z]+\\=)",
                    Pattern.DOTALL);
    private static final Pattern URL_PATTERN =
            Pattern.compile("ExternalUrl\\(url=([^),]+)");
    private static final Pattern ANY_URL_PATTERN =
            Pattern.compile("https?://[^,\\)\\]\\s\"']+");
    private static final Pattern EPOCH_SECONDS_PATTERN =
            Pattern.compile("epochSeconds=(\\d+)");
    private static final Pattern EPOCH_MS_PATTERN =
            Pattern.compile("epochMilliseconds=(\\d+)");

    static NotificationModel fromItem(Object item) {
        if (item == null) return null;
        if (item instanceof NotificationModel) return (NotificationModel) item;
        if (item instanceof TweetModel) return fromTweet((TweetModel) item);
        String raw;
        try {
            raw = item.toString();
        } catch (Throwable ignored) {
            return null;
        }
        if (raw == null) return null;
        if (raw.contains("TimelineNotificationFragment(")) {
            int marker = raw.indexOf("TimelineNotificationFragment(");
            int open = raw.indexOf('(', marker);
            String block = extractParenBlock(raw, open);
            if (!block.isEmpty()) {
                return fromGraphqlBlock("TimelineNotificationFragment" + block);
            }
            return null;
        }
        if (!raw.contains("UrtNotification(")) return null;

        NotificationModel model = new NotificationModel();
        model.sortIndex = extractSimple(raw, "sortIndex");
        model.entryId = extractSimple(raw, "entryId");
        model.notificationId = extractSimple(raw, "TimelineNotification\\(id");
        if (model.notificationId.isEmpty()) {
            model.notificationId = extractSimple(raw, "id");
        }
        model.iconName = extractSimple(raw, "icon");

        Matcher urlMatcher = URL_PATTERN.matcher(raw);
        if (urlMatcher.find()) {
            model.url = urlMatcher.group(1).trim();
        }

        Matcher msgMatcher = RICH_TEXT_PATTERN.matcher(raw);
        if (msgMatcher.find()) {
            model.message = msgMatcher.group(1).trim();
        }

        Matcher ctxMatcher = CONTEXT_TEXT_PATTERN.matcher(raw);
        if (ctxMatcher.find()) {
            String ctx = ctxMatcher.group(1).trim();
            if (!"null".equals(ctx) && !ctx.isEmpty() && !ctx.equals(model.message)) {
                model.contextText = ctx;
            }
        }

        String ts = extractSimple(raw, "timestamp");
        model.timestampMs = parseIsoTimestamp(ts);

        if (model.message.isEmpty() && model.contextText.isEmpty()
                && model.iconName.isEmpty() && model.url.isEmpty()) {
            return null;
        }
        model.applyFallbackLabel();
        return model;
    }

    /** Builds a notification view from the GraphQL-parsed notification tweet entry. */
    static NotificationModel fromTweet(TweetModel tweet) {
        if (tweet == null || !tweet.isNotification) return null;
        NotificationModel model = new NotificationModel();
        model.notificationId = tweet.notificationId != null ? tweet.notificationId : "";
        model.entryId = tweet.entryId != null ? tweet.entryId : "";
        model.message = tweet.notificationMessage != null ? tweet.notificationMessage : "";
        model.contextText = tweet.notificationContext != null ? tweet.notificationContext : "";
        model.iconName = tweet.notificationIcon != null ? tweet.notificationIcon : "";
        model.url = tweet.notificationUrl != null ? tweet.notificationUrl : "";
        model.timestampMs = tweet.notificationTimestampMs > 0L
                ? tweet.notificationTimestampMs : tweet.createdAtMs;
        if (model.message.isEmpty() && model.contextText.isEmpty()
                && model.iconName.isEmpty() && model.url.isEmpty()
                && tweet.tweetId <= 0L) {
            return null;
        }
        model.applyFallbackLabel();
        return model;
    }

    // Default label when message and context are empty.
    private void applyFallbackLabel() {
        if (message.isEmpty() && contextText.isEmpty()) {
            message = HarpyI18n.t("notif.new_activity", "new activity");
        }
    }

    /** Returns key for newest notification. */
    static String latestKey(List<Object> items) {
        if (items == null || items.isEmpty()) return "";
        for (Object item : items) {
            if (item instanceof TweetModel) {
                TweetModel tweet = (TweetModel) item;
                if (tweet.isNotification) {
                    if (tweet.notificationId != null && !tweet.notificationId.isEmpty()) {
                        return tweet.notificationId;
                    }
                    if (!tweet.entryId.isEmpty()) return tweet.entryId;
                }
                if (tweet.tweetId > 0) return Long.toString(tweet.tweetId);
                if (!tweet.entryId.isEmpty()) return tweet.entryId;
                continue;
            }
            NotificationModel notif = fromItem(item);
            if (notif != null) {
                if (!notif.sortIndex.isEmpty()) return notif.sortIndex;
                if (!notif.notificationId.isEmpty()) return notif.notificationId;
                if (!notif.entryId.isEmpty()) return notif.entryId;
            }
            TweetModel tweet = TweetModel.fromItem(item);
            if (tweet.tweetId > 0) return Long.toString(tweet.tweetId);
            if (!tweet.entryId.isEmpty()) return tweet.entryId;
        }
        return "";
    }

    /** Parses a GraphQL TimelineNotificationFragment toString block. */
    static NotificationModel fromGraphqlBlock(String block) {
        if (block == null || block.isEmpty()) return null;
        int marker = block.indexOf("TimelineNotificationFragment(");
        if (marker < 0) return null;

        NotificationModel model = new NotificationModel();
        model.notificationId = simpleField(block, "TimelineNotificationFragment(id=");
        model.iconName = simpleField(block, ", icon=");

        String richBlock = nestedBlockAfter(block, "rich_message=");
        if (!richBlock.isEmpty()) {
            String textBlock = nestedBlockAfter(richBlock, "TimelineRichText(");
            if (textBlock.isEmpty()) textBlock = nestedBlockAfter(richBlock, "RichText(");
            if (!textBlock.isEmpty()) {
                int textPos = textBlock.lastIndexOf(", text=");
                if (textPos >= 0) {
                    String text = textBlock.substring(textPos + ", text=".length());
                    if (text.endsWith(")")) {
                        text = text.substring(0, text.length() - 1);
                    }
                    model.message = cleanGraphqlText(text);
                }
            }
        }

        String socialBlock = nestedBlockAfter(block, "social_context=");
        if (!socialBlock.isEmpty()) {
            int ctxStart = socialBlock.indexOf("OnTimelineGeneralContext(");
            if (ctxStart < 0) ctxStart = socialBlock.indexOf("TimelineGeneralContext(");
            if (ctxStart >= 0) {
                int open = socialBlock.indexOf('(', ctxStart);
                String ctxBlock = extractParenBlock(socialBlock, open);
                int textPos = ctxBlock.indexOf(", text=");
                if (textPos >= 0) {
                    int start = textPos + ", text=".length();
                    int end = ctxBlock.indexOf(", context_type=", start);
                    if (end < 0 && ctxBlock.endsWith(")")) end = ctxBlock.length() - 1;
                    if (end > start) {
                        model.contextText = cleanGraphqlText(ctxBlock.substring(start, end));
                    }
                }
            }
        }

        String urlBlock = nestedBlockAfter(block, "url=");
        if (!urlBlock.isEmpty()) {
            String apiBlock = nestedBlockAfter(urlBlock, "ApiTimelineUrl(");
            String holder = apiBlock.isEmpty() ? urlBlock : apiBlock;
            model.url = simpleField(holder, "url=");
            if (model.url.isEmpty()) model.url = simpleField(holder, "expanded_url=");
            if (model.url.isEmpty()) {
                Matcher m = ANY_URL_PATTERN.matcher(holder);
                if (m.find()) model.url = cleanUrl(m.group());
            }
        }

        String ts = simpleField(block, "timestamp_ms=");
        if (ts.isEmpty()) {
            int tsPos = block.indexOf(", timestamp_ms=");
            if (tsPos >= 0) {
                ts = block.substring(tsPos + ", timestamp_ms=".length()).trim();
                if (ts.endsWith(")")) ts = ts.substring(0, ts.length() - 1).trim();
            }
        }
        if (!ts.isEmpty()) {
            model.timestampMs = parseTimestamp(ts);
        }

        if (model.message.isEmpty() && model.contextText.isEmpty()
                && model.iconName.isEmpty() && model.url.isEmpty()) {
            return null;
        }
        model.applyFallbackLabel();
        return model;
    }

    private static int findFieldKey(String raw, String key) {
        int from = 0;
        while (from < raw.length()) {
            int pos = raw.indexOf(key, from);
            if (pos < 0) return -1;
            if (pos == 0) return pos;
            char first = key.charAt(0);
            if (!(Character.isLetterOrDigit(first) || first == '_' || first == '$')) {
                return pos;
            }
            char prev = raw.charAt(pos - 1);
            if (!(Character.isLetterOrDigit(prev) || prev == '_' || prev == '$' || prev == '-')) {
                return pos;
            }
            from = pos + 1;
        }
        return -1;
    }

    private static String simpleField(String raw, String key) {
        int pos = findFieldKey(raw, key);
        if (pos < 0) return "";
        int start = pos + key.length();
        int end = raw.length();
        for (int i = start; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == ',' || c == ')' || c == ']' || c == '}' || c == '\n') {
                end = i;
                break;
            }
        }
        if (end <= start) return "";
        String value = raw.substring(start, end).trim();
        if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) {
            value = value.substring(1, value.length() - 1);
        }
        return "null".equals(value) ? "" : value;
    }

    private static String nestedBlockAfter(String raw, String key) {
        int pos = findFieldKey(raw, key);
        if (pos < 0) return "";
        int keyEnd = pos + key.length();
        if (keyEnd > 0 && keyEnd <= raw.length() && raw.charAt(keyEnd - 1) == '(') {
            return extractParenBlock(raw, keyEnd - 1);
        }
        int limit = Math.min(raw.length(), keyEnd + 240);
        int i = keyEnd;
        while (i < limit) {
            char c = raw.charAt(i);
            if (c == '(') return extractParenBlock(raw, i);
            if (c == ',' || c == ')' || c == ']' || c == '}') return "";
            i++;
        }
        return "";
    }

    private static String extractParenBlock(String raw, int openParen) {
        if (raw == null || openParen < 0 || openParen >= raw.length()) return "";
        int depth = 0;
        for (int i = openParen; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '(') depth++;
            else if (c == ')') {
                depth--;
                if (depth == 0) return raw.substring(openParen, i + 1);
            }
        }
        return "";
    }

    private static String cleanGraphqlText(String raw) {
        if (raw == null) return "";
        String value = raw.trim();
        if ("null".equals(value)) return "";
        return value.replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"");
    }

    private static String cleanUrl(String raw) {
        if (raw == null) return "";
        String value = raw.trim();
        while (!value.isEmpty()
                && (value.endsWith(",") || value.endsWith(")") || value.endsWith("]"))) {
            value = value.substring(0, value.length() - 1);
        }
        return "null".equals(value) ? "" : value;
    }

    private static long parseTimestamp(String raw) {
        if (raw == null || raw.isEmpty()) return 0L;
        String value = raw.trim();
        if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) {
            value = value.substring(1, value.length() - 1).trim();
        }
        if (value.isEmpty() || "null".equals(value)) return 0L;
        if (value.startsWith("Instant(")) {
            Matcher sec = EPOCH_SECONDS_PATTERN.matcher(value);
            if (sec.find()) {
                try {
                    return Long.parseLong(sec.group(1)) * 1000L;
                } catch (NumberFormatException ignored) {
                }
            }
            Matcher ms = EPOCH_MS_PATTERN.matcher(value);
            if (ms.find()) {
                try {
                    return Long.parseLong(ms.group(1));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        try {
            long numeric = Long.parseLong(value);
            if (numeric > 100000000000L) return numeric;
            if (numeric > 1000000000L) return numeric * 1000L;
        } catch (NumberFormatException ignored) {
        }
        return parseIsoTimestamp(value);
    }

    HarpyIcons.Icon resolveIcon() {
        String lower = iconName != null ? iconName.toLowerCase(Locale.ROOT) : "";
        if (lower.contains("heart") || lower.contains("like") || lower.contains("fav")) {
            return HarpyIcons.Icon.HEART_SOLID;
        }
        if (lower.contains("retweet") || lower.contains("repost")) {
            return HarpyIcons.Icon.REPEAT;
        }
        if (lower.contains("reply") || lower.contains("mention") || lower.contains("chat")) {
            return HarpyIcons.Icon.REPLY;
        }
        if (lower.contains("follow") || lower.contains("person") || lower.contains("user")) {
            return HarpyIcons.Icon.PERSON;
        }
        if (lower.contains("community") || lower.contains("birdwatch")
                || lower.contains("note") || lower.contains("shield")) {
            return HarpyIcons.Icon.SHIELD;
        }
        if (lower.contains("mention") || lower.contains("bell")
                || lower.contains("notification") || lower.contains("info")) {
            return HarpyIcons.Icon.INFO;
        }
        return HarpyIcons.Icon.BUBBLE_LEFT;
    }

    private static String extractSimple(String raw, String keyPattern) {
        Matcher m = Pattern.compile(keyPattern + "=([^,\\)\\]]+)").matcher(raw);
        if (!m.find()) return "";
        String val = m.group(1).trim();
        return "null".equals(val) ? "" : val;
    }

    private static long parseIsoTimestamp(String raw) {
        if (raw == null || raw.isEmpty()) return 0L;
        String value = raw.trim();
        try {
            return java.time.Instant.parse(value).toEpochMilli();
        } catch (Throwable ignored) {
        }
        try {
            return java.time.OffsetDateTime.parse(value).toInstant().toEpochMilli();
        } catch (Throwable ignored) {
        }
        try {
            return java.time.LocalDateTime.parse(value)
                    .toInstant(java.time.ZoneOffset.UTC).toEpochMilli();
        } catch (Throwable ignored) {
        }
        String[] patterns = {
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSS",
                "yyyy-MM-dd'T'HH:mm:ss"
        };
        for (String pattern : patterns) {
            try {
                SimpleDateFormat fmt = new SimpleDateFormat(pattern, Locale.US);
                fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date parsed = fmt.parse(value);
                if (parsed != null) return parsed.getTime();
            } catch (Throwable ignored) {
            }
        }
        return 0L;
    }
}
