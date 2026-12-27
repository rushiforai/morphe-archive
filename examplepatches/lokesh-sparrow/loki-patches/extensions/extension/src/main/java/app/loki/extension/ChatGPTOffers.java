/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The line of text with a button that ChatGPT's server puts under an answer ("You're using the free version of ChatGPT",
 * "Upgrade to Go"). The same slot also carries real notices, so each message is judged by its own content: its name, its
 * texts and what its buttons do.
 */
@SuppressWarnings("unused")
public final class ChatGPTOffers {

    /** Server names and link targets (always English) and the English button texts. */
    private static final Pattern OFFER = Pattern.compile(
            "upsell|upgrade|rejoin|pricing|checkout|paywall|free[ _-]?trial|claim[ _-]?offer|"
                    + "(get|try|join|turn on)[ _-](chatgpt[ _-])?(plus|go|pro)\\b|subscription_");

    private static final int MAX_DEPTH = 4;

    private ChatGPTOffers() {
    }

    /** True when this under-answer message sells a plan and "Hide upgrade prompts" is on. */
    public static boolean hideInline(Object message) {
        try {
            if (message == null || !ChatGPTExtras.hide("chatgpt_promos")) return false;
            StringBuilder content = new StringBuilder();
            collect(message, content, 0);
            boolean offer = OFFER.matcher(content.toString().toLowerCase(Locale.ROOT)).find();
            LokiLog.debug("chatgpt message under answer: " + (offer ? "hidden" : "kept"));
            return offer;
        } catch (Throwable t) {
            LokiLog.note("ChatGPT message under answer: " + t);
            return false;
        }
    }

    /** Every text and enum name inside [value]. ChatGPT renames its classes, so fields are read by type, not by name. */
    private static void collect(Object value, StringBuilder out, int depth) throws IllegalAccessException {
        if (value == null || depth > MAX_DEPTH) return;
        if (value instanceof CharSequence) {
            out.append(value).append('\n');
            return;
        }
        if (value instanceof Enum) {
            out.append(((Enum<?>) value).name()).append('\n');
            return;
        }
        if (value instanceof Collection) {
            for (Object item : (Collection<?>) value) collect(item, out, depth + 1);
            return;
        }
        // Only ChatGPT's own data classes: they sit in the default package after renaming.
        if (value.getClass().getName().indexOf('.') >= 0) return;
        for (Class<?> type = value.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                collect(field.get(value), out, depth + 1);
            }
        }
    }
}
