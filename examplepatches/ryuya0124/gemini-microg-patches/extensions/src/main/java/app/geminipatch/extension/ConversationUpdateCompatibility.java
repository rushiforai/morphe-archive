package app.geminipatch.extension;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Locale;
import java.util.Objects;

/** Removes only the identified conversation-version warning from a copy of a native response. */
public final class ConversationUpdateCompatibility {
    private static final String ENGLISH_TITLE = "conversation requires an update";
    private static final String ENGLISH_BODY = "this conversation was created with a newer version of gemini";
    private static final String JAPANESE_TITLE = "会話するには更新が必要です";
    private static final String JAPANESE_BODY = "この会話は新しいバージョンのgeminiを使用して作成されました";

    private ConversationUpdateCompatibility() {}

    public static Object filter(Object original, String profile) {
        if (original == null) return null;
        String[] parts = profile.split(":", -1);
        Class<?> type = original.getClass();
        if (!type.getName().equals(parts[0])) return original;
        try {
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

    private static Object filterField(Object original, Field presence, Field warning, int bit, String[] parts)
            throws ReflectiveOperationException {
        int mask = presence.getInt(original);
        if ((mask & bit) == 0) return original;
        Object punt = warning.get(original);
        if (punt == null || !punt.getClass().getName().equals(parts[1])) return original;
        Class<?> type = punt.getClass();
        if (type.getField(parts[5]).getInt(punt) != 1) return original;
        String title = (String) type.getField(parts[3]).get(punt);
        String body = (String) type.getField(parts[4]).get(punt);
        if (!matchesUpdate(title, body)) return original;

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

    private static boolean matchesUpdate(String title, String body) {
        if (title == null || body == null || title.length() > 4096 || body.length() > 4096) return false;
        if (title.trim().toLowerCase(Locale.ROOT).equals(ENGLISH_TITLE)) {
            return body.trim().toLowerCase(Locale.ROOT).startsWith(ENGLISH_BODY);
        }
        return title.trim().equals(JAPANESE_TITLE)
                && body.replace(" ", "").replace("\u3000", "").replace("\n", "").replace("\r", "")
                .toLowerCase(Locale.ROOT).startsWith(JAPANESE_BODY);
    }
}
