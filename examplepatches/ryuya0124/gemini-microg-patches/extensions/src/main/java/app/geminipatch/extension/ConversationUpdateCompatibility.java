package app.geminipatch.extension;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Removes only the identified conversation-version warning from a copy of a native response. */
public final class ConversationUpdateCompatibility {
    // The notice language can differ from the app locale. Keep title and body in pairs.
    private static final String[][] UPDATE_TEXT = {
        {"conversation requires an update", "this conversation was created with a newer version of gemini"},
        {"update required for this chat", "this chat was created in a newer version of gemini"},
        {"צריך עדכון בשביל השיחה הזאת", "השיחה הזו נוצרה בגרסה חדשה יותר של gemini."},
        {"이 채팅을 계속하려면 업데이트가 필요합니다", "이 채팅은 최신 버전의 gemini에서 생성되었습니다."},
        {"für diesen chat ist ein update erforderlich", "dieser chat wurde mit einer neueren version von gemini erstellt."},
        {"se requiere una actualización para este chat", "este chat se creó en una versión más reciente de gemini."},
        {"mise à jour requise pour cette discussion", "cette discussion a été créée dans une version plus récente de gemini."},
        {"此对话需要更新", "此对话是在较新版本的 gemini 中创建的。"},
        {"يجب تحديث التطبيق لمواصلة هذه المحادثة", "تم إنشاء هذه المحادثة في إصدار أحدث من gemini."}
    };
    private static final String JAPANESE_TITLE = "会話するには更新が必要です";
    private static final String JAPANESE_BODY = "この会話は新しいバージョンのgeminiを使用して作成されました";

    private ConversationUpdateCompatibility() {}

    public static Object filter(Object original, String profile) {
        if (original == null) return null;
        String[] parts = profile.split(":", -1);
        Class<?> type = original.getClass();
        if (!type.getName().equals(parts[0])) return original;
        try {
            traceHistory(original, parts);
            Field presence = type.getField(parts[2]);
            Object response = original;
            for (int i = 6; i < parts.length; i += 2) {
                response = filterField(response, presence, type.getField(parts[i]), Integer.parseInt(parts[i + 1]), parts);
            }
            return response;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return original;
        }
    }

    // Only when explicitly enabled for a test session. Never log account, conversation or message data.
    private static void traceHistory(Object original, String[] parts) {
        if (parts.length != 8 || !android.util.Log.isLoggable("GPChatProbe", android.util.Log.DEBUG)) return;
        try {
            Class<?> type = original.getClass();
            Object list = type.getField("c").get(original);
            String rows = !(list instanceof java.util.List) ? "unknown"
                    : ((java.util.List<?>) list).isEmpty() ? "empty" : "present";
            String notice = "none";
            if ((type.getField(parts[2]).getInt(original) & Integer.parseInt(parts[7])) != 0) {
                Object warning = type.getField(parts[6]).get(original);
                notice = "other";
                if (warning != null && warning.getClass().getName().equals(parts[1])) {
                    String title = (String) warning.getClass().getField(parts[3]).get(warning);
                    String body = (String) warning.getClass().getField(parts[4]).get(warning);
                    if (isUpdate(warning, parts)) notice = "update";
                    else if (isMobileNotice(title, body)) notice = "mobile";
                }
            }
            android.util.Log.d("GPChatProbe", "history rows=" + rows + " notice=" + notice);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            android.util.Log.d("GPChatProbe", "history format=unknown");
        }
    }

    private static Object filterField(Object original, Field presence, Field warning, int bit, String[] parts)
            throws ReflectiveOperationException {
        int mask = presence.getInt(original);
        if ((mask & bit) == 0) return original;
        Object punt = warning.get(original);
        if (punt == null || !punt.getClass().getName().equals(parts[1])) return original;
        if (!isUpdate(punt, parts)) return original;

        Class<?> responseType = original.getClass();
        Object builder = responseType.getMethod("toBuilder").invoke(original);
        builder.getClass().getMethod("copyOnWrite").invoke(builder);
        Object mutable = builderInstance(builder);
        if (mutable == original || !responseType.isInstance(mutable)) return original;
        presence.setInt(mutable, mask & ~bit);
        warning.set(mutable, null);
        Object result = builder.getClass().getMethod("build").invoke(builder);

        if (presence.getInt(original) != mask || warning.get(original) != punt
                || presence.getInt(result) != (mask & ~bit) || warning.get(result) != null) return original;
        for (Field field : responseType.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.equals(presence) || field.equals(warning)) continue;
            if (!Objects.equals(field.get(original), field.get(result))) return original;
        }
        return result;
    }

    private static Object builderInstance(Object builder) throws ReflectiveOperationException {
        for (Class<?> type = builder.getClass(); type != null; type = type.getSuperclass()) {
            Field instance;
            try {
                instance = type.getDeclaredField("instance");
            } catch (NoSuchFieldException absent) {
                continue;
            }
            instance.setAccessible(true);
            return instance.get(builder);
        }
        throw new NoSuchFieldException("instance");
    }

    // SHOW_THREAD_WITH_PUNT keeps the conversation visible while hiding the composer.
    // HIDE_THREAD_WITH_PUNT, disabled-input disclaimers and other actions must survive.
    private static boolean isUpdate(Object warning, String[] parts) throws ReflectiveOperationException {
        Class<?> type = warning.getClass();
        if (type.getField(parts[5]).getInt(warning) != 1) return false;
        String title = (String) type.getField(parts[3]).get(warning);
        String body = (String) type.getField(parts[4]).get(warning);
        if (isMobileNotice(title, body)) return false;
        return hasAppUpdateAction(warning, parts[3]) || matchesUpdate(title, body);
    }

    private static boolean isMobileNotice(String title, String body) {
        return title != null && body != null
                && "Can't open on mobile".equalsIgnoreCase(title.trim().replace('\u2019', '\''))
                && body.trim().startsWith("To view or edit this conversation, go to the Gemini web app");
    }

    private static boolean hasAppUpdateAction(Object warning, String titleField) {
        try {
            // Older warnings have a single button. Newer ones also have a repeated button field.
            boolean legacy = "b".equals(titleField);
            if (!legacy && !"c".equals(titleField)) return false;
            Class<?> type = warning.getClass();
            if (!((List<?>) type.getField(legacy ? "e" : "g").get(warning)).isEmpty()) return false;
            Object button = type.getField(legacy ? "d" : "e").get(warning);
            if (!legacy) {
                List<?> buttons = (List<?>) type.getField("f").get(warning);
                if (!buttons.isEmpty()) {
                    if (button != null || buttons.size() != 1) return false;
                    button = buttons.get(0);
                }
            }
            if (button == null) return false;
            Object action = button.getClass().getField("d").get(button);
            // The link oneof uses case 2 for Web. Do not inspect unrelated actions.
            if (action == null || action.getClass().getField("b").getInt(action) != 2) return false;
            Object web = action.getClass().getField("c").get(action);
            return web != null && isUpdateDestination((String) web.getClass().getField("c").get(web));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Preserve the verified text fallback if an APK changes the action layout.
            return false;
        }
    }

    private static boolean isUpdateDestination(String url) {
        if (url == null || url.length() > 4096) return false;
        final URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException ignored) {
            return false;
        }
        boolean play = "https".equalsIgnoreCase(uri.getScheme())
                && "play.google.com".equalsIgnoreCase(uri.getRawAuthority())
                && "/store/apps/details".equals(uri.getRawPath());
        boolean market = "market".equalsIgnoreCase(uri.getScheme())
                && "details".equalsIgnoreCase(uri.getRawAuthority()) && "".equals(uri.getRawPath());
        String query = uri.getRawQuery();
        if ((!play && !market) || query == null || uri.getRawFragment() != null) return false;
        String id = null;
        for (String part : query.split("&")) {
            int equals = part.indexOf('=');
            if (equals <= 0 || part.substring(0, equals).contains("%")) return false;
            if (!part.startsWith("id=")) continue;
            if (id != null) return false;
            id = part.substring(equals + 1);
        }
        // Clone patching rewrites standalone package constants. Store links use the original IDs.
        String prefix = "com.google.android.";
        if (id == null || !id.startsWith(prefix)) return false;
        String app = id.substring(prefix.length());
        return "apps.bard".equals(app) || "googlequicksearchbox".equals(app);
    }

    // RTL notices can wrap the Latin product name in direction marks or isolates.
    // Match a normalized copy only. The server may localize the notice independently of the app.
    private static String normalize(String text) {
        StringBuilder result = new StringBuilder(text.length());
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '\u061c' || ch == '\u200e' || ch == '\u200f'
                    || (ch >= '\u202a' && ch <= '\u202e') || (ch >= '\u2066' && ch <= '\u2069')) continue;
            if (Character.isWhitespace(ch) || Character.isSpaceChar(ch)) {
                space = result.length() > 0;
                continue;
            }
            if (space) result.append(' ');
            space = false;
            result.append(ch);
        }
        return result.toString().toLowerCase(Locale.ROOT);
    }

    private static boolean matchesUpdate(String title, String body) {
        if (title == null || body == null || title.length() > 4096 || body.length() > 4096) return false;
        String key = normalize(title);
        if (key.equals(JAPANESE_TITLE)) return normalize(body).replace(" ", "").startsWith(JAPANESE_BODY);
        for (String[] pair : UPDATE_TEXT) {
            if (key.equals(pair[0])) {
                String message = normalize(body);
                if (key.equals("此对话需要更新")) {
                    return message.replace(" ", "").startsWith(pair[1].replace(" ", ""));
                }
                return message.startsWith(pair[1]);
            }
        }
        return false;
    }
}
