package me.toidicakhia.extension.tdtu;

import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

/**
 * Notification channel metadata sanitizer replacing placeholder channel name/description strings.
 */
@SuppressWarnings("unused")
public final class TdtuNotificationHook {

    private static final String PLACEHOLDER_CHANNEL_NAME = "your channel name";
    private static final String PLACEHOLDER_CHANNEL_DESCRIPTION = "your channel description";

    private TdtuNotificationHook() {
    }

    public static void sanitizeChannelDetails(Object details) {
        if (details == null) {
            return;
        }
        replaceIfPlaceholder(
                details,
                "name",
                PLACEHOLDER_CHANNEL_NAME,
                TdtuRuntimeConfig.notificationChannelName
        );
        replaceIfPlaceholder(
                details,
                "description",
                PLACEHOLDER_CHANNEL_DESCRIPTION,
                TdtuRuntimeConfig.notificationChannelDescription
        );
    }

    private static void replaceIfPlaceholder(
            Object target,
            String fieldName,
            String placeholder,
            String replacement
    ) {
        if (replacement == null || replacement.isEmpty()) {
            return;
        }
        try {
            ReflectField field = Reflect.findField(target.getClass(), fieldName);
            if (field == null) {
                return;
            }
            Object value = field.get(target);
            if (value instanceof String && placeholder.equalsIgnoreCase(((String) value).trim())) {
                field.set(target, replacement);
            }
        } catch (Throwable ignored) {
        }
    }
}
