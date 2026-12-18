/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.morphe.extension.instagram.patches.dm;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import app.morphe.extension.shared.Logger;

/**
 * Lightweight chat RecyclerView message reader and smooth-top scroller used by
 * {@link ChatReelsNotice} to jump back to a message sent after a chat reel.
 */
final class ChatListScrollHelper {
    private static final int WALK_BUDGET = 400_000;
    private static final int ROW_BUDGET = 2_000;
    private static final int ROW_DEPTH = 6;
    private static final int ADAPTER_DEPTH = 8;
    private static final int MAX_ELEMENTS = 50_000;
    private static final int LIST_DEPTH = 3;
    private static final int LIST_LOOKS = 2_000;
    private static final int TOP_TRIES = 6;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Class<?>, Field[]> FIELDS = new HashMap<>();

    interface Reader {
        boolean isMessage(Object candidate);

        @Nullable String id(Object message);

        @Nullable String time(Object message);

        boolean sentByViewer(Object message);
    }

    static final class Entry {
        final int position;
        @Nullable final String id;
        final long millis;
        final boolean viewer;

        Entry(int position, @Nullable String id, long millis, boolean viewer) {
            this.position = position;
            this.id = id;
            this.millis = millis;
            this.viewer = viewer;
        }
    }

    private ChatListScrollHelper() {
    }

    static long millis(@Nullable String stored) {
        if (stored == null) return 0;
        String digits = stored.trim();
        if (digits.isEmpty() || digits.length() > 18) return 0;
        long value;
        try {
            value = Long.parseLong(digits);
        } catch (NumberFormatException ignored) {
            return 0;
        }
        if (value <= 0) return 0;
        if (value >= 100_000_000_000_000L) return value / 1000;
        if (value >= 100_000_000_000L) return value;
        return value * 1000;
    }

    static boolean isType(Class<?> type, String name) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            if (c.getName().equals(name)) return true;
        }
        return false;
    }

    static final class ListSource {
        private final View list;
        private final Reader reader;
        @Nullable private List<Entry> lastEntries;

        ListSource(View list, Reader reader) {
            this.list = list;
            this.reader = reader;
        }

        @Nullable
        private Object adapter() {
            try {
                return list.getClass().getMethod("getAdapter").invoke(list);
            } catch (Throwable ignored) {
                return null;
            }
        }

        int count() {
            try {
                Object adapter = adapter();
                if (adapter == null) return 0;
                return (Integer) adapter.getClass().getMethod("getItemCount").invoke(adapter);
            } catch (Throwable ignored) {
                return 0;
            }
        }

        List<Entry> entries() {
            List<Entry> entries = read(adapter(), count(), reader);
            lastEntries = entries;
            return entries;
        }

        @Nullable
        private Object manager() throws Exception {
            return list.getClass().getMethod("getLayoutManager").invoke(list);
        }

        void scrollTo(int position) {
            Set<Integer> messages = new HashSet<>();
            if (lastEntries != null) {
                for (Entry entry : lastEntries) {
                    if (entry.position >= 0) messages.add(entry.position);
                }
            }
            if (!jump(position)) return;
            WeakReference<ListSource> ref = new WeakReference<>(this);
            MAIN.post(new Runnable() {
                private int tries = TOP_TRIES;

                @Override public void run() {
                    ListSource self = ref.get();
                    if (self != null && !self.toTop(position, messages) && --tries > 0) {
                        MAIN.post(this);
                    }
                }
            });
        }

        private boolean toTop(int position, Set<Integer> messages) {
            try {
                Object manager = manager();
                if (manager == null) return true;
                Method find = manager.getClass().getMethod("findViewByPosition", int.class);
                View row = (View) find.invoke(manager, position);
                if (row == null) return false;
                int step = 0;
                for (int side : new int[]{1, -1}) {
                    View next = (View) find.invoke(manager, position + side);
                    if (next != null && next.getTop() < row.getTop()) {
                        step = side;
                        break;
                    }
                }
                View top = row;
                if (step != 0) {
                    for (int at = position + step; !messages.contains(at); at += step) {
                        View above = (View) find.invoke(manager, at);
                        if (above == null || above.getTop() >= top.getTop()) break;
                        top = above;
                    }
                }
                int by = top.getTop() - list.getPaddingTop();
                if (by != 0) list.scrollBy(0, by);
            } catch (Throwable failure) {
                Logger.printException(() -> "ChatReelsNotice scroll to top failure", failure);
            }
            return true;
        }

        private boolean jump(int position) {
            try {
                Object manager = manager();
                if (manager == null) return false;
                manager.getClass().getMethod("scrollToPosition", int.class).invoke(manager, position);
                return true;
            } catch (Throwable failure) {
                Logger.printException(() -> "ChatReelsNotice scrollToPosition failure", failure);
                return false;
            }
        }
    }

    private static List<Entry> read(@Nullable Object adapter, int count, Reader reader) {
        List<Entry> found = new ArrayList<>();
        try {
            for (List<?> rows : rowLists(adapter, count)) {
                found = fromRows(rows, reader);
                if (!found.isEmpty()) break;
            }
            if (found.isEmpty() && adapter != null) {
                int[] budget = {WALK_BUDGET};
                for (Object message : walk(adapter, ADAPTER_DEPTH, reader, budget, null)) {
                    found.add(entry(-1, message, reader));
                }
            }
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatListScrollHelper read failure", failure);
        }
        return ordered(found);
    }

    private static List<Entry> fromRows(List<?> rows, Reader reader) {
        Map<Object, int[]> held = new IdentityHashMap<>();
        List<Object> order = new ArrayList<>();
        int left = WALK_BUDGET;
        for (int row = 0; row < rows.size() && left > 0; row++) {
            int[] budget = {ROW_BUDGET};
            int[] level = new int[1];
            List<Object> messages;
            try {
                messages = walk(rows.get(row), ROW_DEPTH, reader, budget, level);
            } catch (Throwable ignored) {
                continue;
            }
            left -= ROW_BUDGET - budget[0];
            for (Object message : messages) {
                int[] before = held.get(message);
                if (before == null) order.add(message);
                if (before == null || level[0] < before[1]) held.put(message, new int[]{row, level[0]});
            }
        }
        List<Entry> entries = new ArrayList<>();
        for (Object message : order) entries.add(entry(held.get(message)[0], message, reader));
        return entries;
    }

    private static List<Entry> ordered(List<Entry> entries) {
        Map<String, Entry> byId = new LinkedHashMap<>();
        List<Entry> anonymous = new ArrayList<>();
        for (Entry entry : entries) {
            if (entry.id == null) {
                anonymous.add(entry);
                continue;
            }
            Entry before = byId.get(entry.id);
            if (before == null || (before.position < 0 && entry.position >= 0)) byId.put(entry.id, entry);
        }
        List<Entry> all = new ArrayList<>(byId.values());
        all.addAll(anonymous);
        Collections.sort(all, (a, b) -> Long.compare(a.millis, b.millis));
        return all;
    }

    private static Entry entry(int position, Object message, Reader reader) {
        String id = null;
        String time = null;
        boolean viewer = false;
        try {
            id = reader.id(message);
        } catch (Throwable ignored) {
        }
        try {
            time = reader.time(message);
        } catch (Throwable ignored) {
        }
        try {
            viewer = reader.sentByViewer(message);
        } catch (Throwable ignored) {
        }
        return new Entry(position, id, millis(time), viewer);
    }

    private static List<List<?>> rowLists(@Nullable Object adapter, int count) {
        List<List<?>> lists = new ArrayList<>();
        if (adapter == null || count <= 0) return lists;
        try {
            Method current = adapter.getClass().getMethod("getCurrentList");
            Object list = current.invoke(adapter);
            if (list instanceof List && ((List<?>) list).size() == count) lists.add((List<?>) list);
        } catch (Throwable ignored) {
        }
        Map<Object, Boolean> seen = new IdentityHashMap<>();
        if (!lists.isEmpty()) seen.put(lists.get(0), Boolean.TRUE);
        ArrayDeque<Object[]> queue = new ArrayDeque<>();
        queue.add(new Object[]{adapter, 0});
        int looked = 0;
        while (!queue.isEmpty() && looked++ < LIST_LOOKS) {
            Object[] next = queue.poll();
            Object object = next[0];
            int depth = (Integer) next[1];
            if (object == null || seen.put(object, Boolean.TRUE) != null) continue;
            try {
                if (object instanceof List) {
                    if (((List<?>) object).size() == count) lists.add((List<?>) object);
                    continue;
                }
                if (object instanceof Object[]) {
                    Object[] array = (Object[]) object;
                    if (filledTo(array, count)) lists.add(Arrays.asList(array).subList(0, count));
                    continue;
                }
            } catch (Throwable ignored) {
                continue;
            }
            if (depth >= LIST_DEPTH || skipped(object.getClass()) || fenced(object)) continue;
            for (Object value : fieldValues(object)) {
                if (value != null) queue.add(new Object[]{value, depth + 1});
            }
        }
        return lists;
    }

    private static boolean filledTo(Object[] array, int count) {
        if (array.length < count) return false;
        for (int i = 0; i < array.length; i++) {
            if ((array[i] != null) != (i < count)) return false;
        }
        return true;
    }

    private static List<Object> walk(Object root, int depth, Reader reader, int[] budget, @Nullable int[] nearest) {
        List<Object> messages = new ArrayList<>();
        Map<Object, Boolean> seen = new IdentityHashMap<>();
        ArrayDeque<Object[]> queue = new ArrayDeque<>();
        queue.add(new Object[]{root, 0});
        while (!queue.isEmpty() && budget[0] > 0) {
            Object[] next = queue.poll();
            Object object = next[0];
            int level = (Integer) next[1];
            if (nearest != null && !messages.isEmpty() && level > nearest[0]) break;
            if (object == null || seen.put(object, Boolean.TRUE) != null) continue;
            budget[0]--;
            boolean message;
            try {
                message = reader.isMessage(object);
            } catch (Throwable ignored) {
                message = false;
            }
            if (message) {
                messages.add(object);
                if (nearest != null) nearest[0] = level;
                continue;
            }
            if (level >= depth || fenced(object)) continue;
            for (Object element : below(object)) {
                if (element != null) queue.add(new Object[]{element, level + 1});
            }
        }
        return messages;
    }

    private static List<Object> below(Object object) {
        List<Object> below = new ArrayList<>();
        try {
            if (object instanceof Iterable) {
                int taken = 0;
                for (Object element : (Iterable<?>) object) {
                    if (taken++ >= MAX_ELEMENTS) break;
                    below.add(element);
                }
            } else if (object instanceof Map) {
                int taken = 0;
                for (Object element : ((Map<?, ?>) object).values()) {
                    if (taken++ >= MAX_ELEMENTS) break;
                    below.add(element);
                }
            } else if (object instanceof Object[]) {
                Object[] array = (Object[]) object;
                for (int i = 0; i < array.length && i < MAX_ELEMENTS; i++) below.add(array[i]);
            } else if (object instanceof AtomicReference) {
                below.add(((AtomicReference<?>) object).get());
            } else if (!skipped(object.getClass())) {
                below.addAll(fieldValues(object));
            }
        } catch (Throwable ignored) {
        }
        return below;
    }

    private static boolean fenced(Object object) {
        return object instanceof Context || object instanceof View
                || object.getClass().getName().endsWith("UserSession");
    }

    private static List<Object> fieldValues(Object object) {
        List<Object> values = new ArrayList<>();
        Class<?> type = object.getClass();
        Field[] fields;
        synchronized (FIELDS) {
            fields = FIELDS.get(type);
            if (fields == null) {
                List<Field> list = new ArrayList<>();
                for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
                    if (skipped(c)) break;
                    for (Field field : c.getDeclaredFields()) {
                        if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                        if (skipped(field.getType()) && !Iterable.class.isAssignableFrom(field.getType())
                                && !Map.class.isAssignableFrom(field.getType()) && field.getType() != Object.class
                                && !field.getType().isArray() && field.getType() != AtomicReference.class) {
                            continue;
                        }
                        try {
                            field.setAccessible(true);
                            list.add(field);
                        } catch (Throwable ignored) {
                        }
                    }
                }
                fields = list.toArray(new Field[0]);
                FIELDS.put(type, fields);
            }
        }
        for (Field field : fields) {
            try {
                values.add(field.get(object));
            } catch (Throwable ignored) {
            }
        }
        return values;
    }

    private static boolean skipped(Class<?> type) {
        String name = type.getName();
        return type.isEnum() || name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("android.")
                || name.startsWith("androidx.") || name.startsWith("kotlin.") || name.startsWith("kotlinx.")
                || name.startsWith("dalvik.") || name.startsWith("libcore.") || name.startsWith("sun.");
    }
}
