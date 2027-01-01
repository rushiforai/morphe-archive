/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.chat;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import kotlin.jvm.functions.Function0;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

/** Adapter for the direct and group conversation models in Locket 2.6.2 (688). */
final class LocketChatExportSource {
    static final class GroupPage {
        final Long cursor;
        final boolean loaded;
        final boolean exhausted;
        final boolean stalled;

        GroupPage(Long cursor, boolean loaded, boolean exhausted, boolean stalled) {
            this.cursor = cursor;
            this.loaded = loaded;
            this.exhausted = exhausted;
            this.stalled = stalled;
        }

        Long cursor() { return cursor; }
        boolean loaded() { return loaded; }
        boolean exhausted() { return exhausted; }
        boolean stalled() { return stalled; }
    }

    static final class Page {
        final String id;
        final String title;
        final List<?> messages;
        final Object cursor;
        final boolean loading;
        final boolean canLoadMore;
        final boolean complete;
        final boolean failed;

        Page(String id, String title, List<?> messages, Object cursor, boolean loading,
                boolean canLoadMore, boolean complete, boolean failed) {
            this.id = id;
            this.title = title;
            this.messages = messages;
            this.cursor = cursor;
            this.loading = loading;
            this.canLoadMore = canLoadMore;
            this.complete = complete;
            this.failed = failed;
        }

        String id() { return id; }
        String title() { return title; }
        List<?> messages() { return messages; }
        Object cursor() { return cursor; }
        boolean loading() { return loading; }
        boolean canLoadMore() { return canLoadMore; }
        boolean complete() { return complete; }
        boolean failed() { return failed; }
    }

    // The group UI state omits the repository cursor, exhaustion and stall flags.
    // Equal UI states may be conflated by StateFlow even when the cursor advances.
    private static final Map<Object, GroupPage> GROUP_PAGES = Collections.synchronizedMap(new WeakHashMap<>());

    private final Object vm;
    private final boolean group;
    private final Function0<?> loadOlder;

    LocketChatExportSource(Object vm, boolean group) throws ReflectiveOperationException {
        this.vm = vm;
        this.group = group;
        // The same callbacks used by the stock conversation list's load-more trigger.
        Class<?> callback = Reflect.findClass(group ? "e87" : "wl1", vm.getClass().getClassLoader());
        loadOlder = (Function0<?>) (group
                ? Reflect.constructor(callback, vm.getClass(), byte.class).newInstance(vm, (byte) 2)
                : Reflect.constructor(callback, Object.class, byte.class).newInstance(vm, (byte) 17));
    }

    static void rememberGroupPage(Object state, Object row) throws ReflectiveOperationException {
        GROUP_PAGES.put(state, new GroupPage((Long) field(row, "e"), flag(row, "f"),
                flag(row, "g"), flag(row, "h")));
    }

    void loadOlder() {
        loadOlder.invoke();
    }

    Page read() throws ReflectiveOperationException {
        return group ? readGroup() : readDirect();
    }

    private Page readDirect() throws ReflectiveOperationException {
        Object screen = flowValue(field(vm, "g"));
        String id = string(vm, "e");
        if (id == null) id = string(screen, "k"); // Conversation created by the first send.
        Object state = field(screen, "a");
        String cursor = string(state, "g");
        boolean loading = flag(state, "b");
        boolean more = flag(state, "c") && cursor != null;
        boolean online = !flag(state, "d") && !flag(state, "h");
        boolean complete = !flag(state, "c") && (id == null
                || (online && Boolean.TRUE.equals(field(state, "f"))));
        return new Page(id, "", list(state, "a"), cursor, loading, more, complete,
                field(state, "e") != null && !more);
    }

    private Page readGroup() throws ReflectiveOperationException {
        Object state = flowValue(field(vm, "o"));
        Object groupInfo = field(state, "a");
        Object raw = field(vm, "R");
        GroupPage page = GROUP_PAGES.get(raw);
        boolean loading = flag(state, "c") || jobActive(field(vm, "N"));
        boolean failed = page != null && page.stalled();
        if (groupInfo == null) {
            return new Page(string(vm, "b"), "", List.of(), null, loading, false, false,
                    failed || field(state, "e") != null);
        }
        boolean unavailable = flag(groupInfo, "j") || flag(groupInfo, "l");
        boolean more = page != null && !page.exhausted() && flag(state, "d");
        boolean complete = page != null && page.loaded() && page.exhausted() && field(state, "e") == null;
        return new Page(string(vm, "b"), string(groupInfo, "b"), list(state, "b"),
                page == null ? null : page.cursor(), loading, more, complete,
                failed || unavailable || (field(state, "e") != null && !more));
    }

    static final class Snapshot {
        final String id;
        final boolean group;
        final String title;
        final List<?> messages;

        Snapshot(String id, boolean group, String title, List<?> messages) {
            this.id = id;
            this.group = group;
            this.title = title;
            this.messages = messages;
        }

        String id() { return id; }
        boolean group() { return group; }
        String title() { return title; }
        List<?> messages() { return messages; }

        LocketChatTranscript transcript() throws ReflectiveOperationException {
            List<LocketChatTranscript.Message> parsed = new ArrayList<>(messages.size());
            for (Object message : messages) {
                parsed.add(group ? groupMessage(message) : directMessage(message));
            }
            return new LocketChatTranscript(id, group ? "group" : "direct", title, parsed);
        }
    }

    Snapshot snapshot(Page page) {
        return new Snapshot(orEmpty(page.id()), group, orEmpty(page.title()), List.copyOf(page.messages()));
    }

    static LocketChatTranscript.Message directMessage(Object message) throws ReflectiveOperationException {
        Object reply = field(message, "i");
        String moment = reply == null ? string(message, "f") : string(reply, "a");
        String caption = reply == null ? null : string(reply, "d");
        boolean media = moment != null || string(message, "g") != null;
        return new LocketChatTranscript.Message(string(message, "a"), string(message, "b"),
                directTime(field(message, "d")), orEmpty(string(message, "c")),
                flag(message, "j") ? "removed moment" : media ? "moment" : "text",
                moment, caption, reactions(list(message, "h"), false));
    }

    static LocketChatTranscript.Message groupMessage(Object message) throws ReflectiveOperationException {
        String moment = string(message, "g");
        String kind = flag(message, "f") ? "system" : moment != null ? "moment" : "text";
        return new LocketChatTranscript.Message(string(message, "a"), string(message, "b"),
                Instant.ofEpochMilli(number(message, "d")), orEmpty(string(message, "c")),
                kind, moment, null, reactions(list(message, "i"), true));
    }

    private static List<LocketChatTranscript.Reaction> reactions(List<?> values, boolean group)
            throws ReflectiveOperationException {
        List<LocketChatTranscript.Reaction> result = new ArrayList<>(values.size());
        for (Object value : values) {
            Instant time = group ? Instant.ofEpochMilli(number(value, "c")) : directTime(field(value, "c"));
            result.add(new LocketChatTranscript.Reaction(string(value, "a"), string(value, "b"), time));
        }
        return List.copyOf(result);
    }

    private static Instant directTime(Object time) throws ReflectiveOperationException {
        return Instant.ofEpochSecond(number(time, "a"), number(time, "b"));
    }

    private static Object flowValue(Object flow) throws ReflectiveOperationException {
        return Reflect.method(flow.getClass(), "getValue").invoke(flow);
    }

    private static boolean jobActive(Object job) throws ReflectiveOperationException {
        return job != null && (Boolean) Reflect.method(job.getClass(), "isActive").invoke(job);
    }

    private static Object field(Object model, String name) throws ReflectiveOperationException {
        ReflectField field = Reflect.field(model.getClass(), name);
        return field.get(model);
    }

    private static boolean flag(Object model, String name) throws ReflectiveOperationException {
        return (Boolean) field(model, name);
    }

    private static String string(Object model, String name) throws ReflectiveOperationException {
        return (String) field(model, name);
    }

    private static long number(Object model, String name) throws ReflectiveOperationException {
        return ((Number) field(model, name)).longValue();
    }

    private static List<?> list(Object model, String name) throws ReflectiveOperationException {
        return (List<?>) field(model, name);
    }

    private static String orEmpty(String value) {
        return value == null ? "" : value;
    }
}
