/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.*;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraReflectCache;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.text.DateFormat;
import java.util.*;
import static app.zaxor.extension.locket.LocketPatchFeature.*;

/** Only the host's current authorized list is searchable. No media or message bodies are persisted. */
public final class LocketMoments {
    private static volatile Snapshot current = new Snapshot(null, null, "");
    private static final Map<Object, Reaction> callbacks = new WeakHashMap<>();
    private static WeakReference<Object> controller = new WeakReference<>(null);
    private static String sendMethod;
    private LocketMoments() {}

    private static final class Snapshot {
        final WeakReference<List<?>> list;
        final String self;
        final String[] fields;
        Snapshot(List<?> list, String self, String layout) {
            this.list = new WeakReference<>(list);
            this.self = self;
            fields = layout.split(",");
        }
        Object field(Object photo, int index) {
            return fields.length == 7 ? AuroraReflectCache.readField(photo, fields[index]) : null;
        }
        String text(Object photo, int index) {
            Object s = field(photo, index);
            return s instanceof String ? (String) s : "";
        }
        Object find(String id) {
            List<?> rows = list.get();
            if (self != null && rows != null && id != null && !id.isEmpty()) {
                for (Object row : rows) if (id.equals(text(row, 0))) return row;
            }
            return null;
        }
        boolean eligible(Object row) {
            return row != null && Boolean.FALSE.equals(field(row, 5)) && field(row, 6) == null;
        }
    }

    public static synchronized void history(List<?> list, String self, String layout) {
        if (!Objects.equals(current.self, self)) {
            callbacks.clear();
            controller.clear();
        }
        if (current.list.get() != list || !Objects.equals(current.self, self)) current = new Snapshot(list, self, layout);
    }

    private static final class Reaction {
        final WeakReference<Object> target;
        final String method;
        Reaction(Object target, String method) { this.target = new WeakReference<>(target); this.method = method; }
    }

    public static synchronized void reaction(Object target, boolean enabled, boolean blocked, Object photo,
                                              Object host, String methods) {
        if (photo == null) return;
        callbacks.remove(photo);
        if (current.self == null || current.self.isEmpty()) return;
        if (!enabled || blocked) {
            callbacks.put(photo, new Reaction(null, null));
            return;
        }
        String[] names = methods.split(",");
        if (names.length != 2) return;
        callbacks.put(photo, new Reaction(target, names[0]));
        controller = new WeakReference<>(host);
        sendMethod = names[1];
        LocketWidgetTap.retry();
    }

    static synchronized boolean heart(String id, boolean widget) {
        if (!LocketSettings.isActive(widget ? WIDGET_LIKE : FEED_LIKE)) return false;
        Snapshot state = current;
        Object row = state.find(id);
        if (!state.eligible(row)) return false;
        Reaction reaction = callbacks.get(row);
        if (reaction != null && reaction.method == null) return false;
        Object target = reaction == null ? null : reaction.target.get();
        try {
            if (target != null) {
                Method call = AuroraReflectCache.findMethod(target.getClass(), reaction.method, Object.class, Object.class, Object.class);
                if (call == null) return false;
                call.invoke(target, "❤️", 0.0d, false);
                return true;
            }
            Object host = controller.get();
            if (widget && host != null && sendMethod != null) {
                Method send = AuroraReflectCache.findMethod(host.getClass(), sendMethod, String.class, String.class,
                        double.class, boolean.class, String.class);
                if (send == null) return false;
                send.invoke(host, id, "❤️", 0.0d, false, null);
                return true;
            }
        } catch (java.lang.reflect.InvocationTargetException uncertain) {
            // Never retry a call which could already have reached the host.
            return true;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return false;
        }
        return false;
    }

    private static Object action(Class<?> fn, Runnable run) {
        return Proxy.newProxyInstance(fn.getClassLoader(), new Class<?>[]{fn}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "equals": return proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                case "toString": return "Locket gesture";
                case "invoke": run.run(); break;
            }
            return null;
        });
    }

    public static Object photo(Object modifier, Object photo, String binding) {
        if (!LocketSettings.isActive(FEED_LIKE) || !current.eligible(photo)) return modifier;
        String id = current.text(photo, 0);
        if (id.isEmpty()) return modifier;
        try {
            String[] names = binding.split(",");
            Class<?> owner = AuroraReflectCache.findClass(modifier.getClass().getClassLoader(), names[0]);
            if (owner == null) return modifier;
            for (Method m : owner.getDeclaredMethods()) {
                if (!m.getName().equals(names[1]) || m.getParameterTypes().length != 8) continue;
                Class<?> fn = m.getParameterTypes()[5];
                m.setAccessible(true);
                return m.invoke(null, modifier, null, true, null, null, action(fn, () -> heart(id, false)),
                        action(fn, () -> {}), 316 | 64);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { return modifier; }
        return modifier;
    }

    public static Object hold(String body, Object original) {
        if (body == null || body.isEmpty() || !LocketSettings.isActive(CHAT_PEEK)) return original;
        Class<?> fn = AuroraReflectCache.findClass(LocketMoments.class.getClassLoader(), "kotlin.jvm.functions.Function0");
        if (fn == null) return original;
        try {
            return action(fn, () -> {
                Activity host = LocketRuntime.foregroundActivity();
                if (host == null || host.isFinishing() || host.isDestroyed()) return;
                if (!LocketSettings.isActive(CHAT_PEEK)) { invokeOriginal(original); return; }
                AlertDialog.Builder dialog = new AlertDialog.Builder(host).setTitle(CHAT_PEEK.getTitle())
                        .setMessage(body).setNegativeButton(android.R.string.cancel, null);
                if (original != null) dialog.setPositiveButton("…", (d, i) -> invokeOriginal(original));
                dialog.show();
            });
        } catch (RuntimeException unavailable) { return original; }
    }

    private static void invokeOriginal(Object fn) {
        if (fn != null) AuroraReflectCache.invoke(fn, "invoke");
    }

    static String ownerOf(String id) {
        Snapshot state = current;
        Object row = state.find(id);
        return row == null ? "" : state.text(row, 1);
    }

    static boolean matches(String label, String query, int mode, boolean video, boolean starred) {
        return (mode == 0 || mode == 1 && !video || mode == 2 && video || mode == 3 && starred)
                && label.toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));
    }

    private static String bookmark(String account, String id) { return "lk_star_" + account.length() + "_" + account + id; }

    static void show(Activity host) {
        if (!LocketSettings.isActive(HISTORY_LIBRARY)) return;
        LocketAppLock.requireUnlock(host, () -> library(host, current));
    }

    private static void library(Activity host, Snapshot state) {
        List<?> rows = state.list.get();
        if (rows == null || rows.isEmpty() || state.self == null || state.self.isEmpty()) {
            Toast.makeText(host, AuroraI18n.localize("Open History first", "Hãy mở Lịch sử trước"), Toast.LENGTH_SHORT).show();
            return;
        }
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        SearchView search = new SearchView(host);
        search.setIconifiedByDefault(false);
        Spinner mode = new Spinner(host);
        mode.setAdapter(new ArrayAdapter<>(host, android.R.layout.simple_spinner_dropdown_item,
                new String[]{AuroraI18n.localize("All", "Tất cả"), AuroraI18n.localize("Photos", "Ảnh"),
                        AuroraI18n.localize("Videos", "Video"), AuroraI18n.localize("Bookmarks", "Dấu trang")}));
        ListView results = new ListView(host);
        box.addView(search); box.addView(mode); box.addView(results);
        ArrayList<String> ids = new ArrayList<>();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(host, android.R.layout.simple_list_item_1);
        results.setAdapter(adapter);
        DateFormat date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
        Runnable refresh = () -> {
            ids.clear(); adapter.setNotifyOnChange(false); adapter.clear();
            if (state == current && LocketSettings.isActive(HISTORY_LIBRARY)) for (Object row : rows) {
                String id = state.text(row, 0);
                Object time = state.field(row, 3);
                if (id.isEmpty() || !(time instanceof Long)) continue;
                String label = state.text(row, 4) + "  " + date.format(new Date((Long) time * 1000L));
                boolean video = !state.text(row, 2).isEmpty();
                boolean star = "1".equals(LocketSettings.getString(bookmark(state.self, id), ""));
                if (matches(label, search.getQuery().toString(), mode.getSelectedItemPosition(), video, star)) {
                    ids.add(id); adapter.add((star ? "★  " : "☆  ") + (video ? "▶  " : "") + label);
                }
            }
            adapter.notifyDataSetChanged();
        };
        results.setOnItemClickListener((p, v, pos, n) -> {
            if (state != current || !LocketSettings.isActive(HISTORY_LIBRARY)) return;
            String key = bookmark(state.self, ids.get(pos));
            LocketSettings.setString(key, "1".equals(LocketSettings.getString(key, "")) ? null : "1");
            refresh.run();
        });
        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            public boolean onQueryTextChange(String s) { refresh.run(); return true; }
            public boolean onQueryTextSubmit(String s) { refresh.run(); return true; }
        });
        mode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> a, android.view.View v, int index, long id) { refresh.run(); }
            public void onNothingSelected(AdapterView<?> a) {}
        });
        refresh.run();
        new AlertDialog.Builder(host).setTitle(HISTORY_LIBRARY.getTitle()).setView(box)
                .setNegativeButton(android.R.string.cancel, null).show();
    }

    static void chooseFriends(Activity host) {
        if (!LocketSettings.isActive(WIDGET_FRIENDS)) return;
        Snapshot state = current;
        Map<String, String> people = new LinkedHashMap<>();
        List<?> rows = state.list.get();
        if (rows != null) for (Object row : rows) {
            String uid = state.text(row, 1), name = state.text(row, 4);
            if (!uid.isEmpty() && !name.isEmpty() && !uid.equals(state.self)) people.put(uid, name);
        }
        for (LocketFriendBook.Person person : LocketFriendBook.people()) {
            if (person.name != null && !person.name.isEmpty()) people.put(person.uid, person.name);
        }
        if (people.isEmpty()) {
            Toast.makeText(host, AuroraI18n.localize("Open History first", "Hãy mở Lịch sử trước"), Toast.LENGTH_SHORT).show();
            return;
        }
        String[] keys = people.keySet().toArray(new String[0]);
        boolean[] chosen = new boolean[keys.length];
        for (int i = 0; i < keys.length; i++) chosen[i] = LocketWidgetTap.selected(keys[i]);
        new AlertDialog.Builder(host).setTitle(WIDGET_FRIENDS.getTitle())
                .setMultiChoiceItems(people.values().toArray(new String[0]), chosen, (d,i,on) -> chosen[i] = on)
                .setPositiveButton(android.R.string.ok, (d, n) -> {
                    for (int i = 0; i < keys.length; i++) LocketSettings.setString("lk_widget_friend_" + keys[i], chosen[i] ? "1" : null);
                }).setNegativeButton(android.R.string.cancel, null).show();
    }
}
