/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.friends;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.CheckBox;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.privacy.LocketPrivateUpload;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketModal;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * Keeps pinned friends and groups first in the friend list, recipient strip, History friend
 * picker and chat inbox. Hooked into the constructors of the screen states ({@code Llg6;},
 * {@code La5e;}, {@code Lqq7;}, {@code Lb78;}), so every rebuild of a list is already sorted.
 */
public final class LocketPins {
    private static final String TAG = "LocketPins";
    private static final int MAX_OWNERS = 16;
    private static final Set<String> STATE_CLASSES =
            new LinkedHashSet<>(Arrays.asList("lg6", "a5e", "qq7", "b78"));

    private static final Map<String, String> GROUPS = new LinkedHashMap<>();
    private static final List<WeakReference<Object>> OWNERS = new ArrayList<>();

    /** A sorted list that remembers the stock order, so unpinning puts a row back. */
    private static final class SortedList extends ArrayList<Object> {
        private static final long serialVersionUID = 1L;
        private final transient List<?> stock;

        SortedList(List<?> stock) {
            super(stock.size());
            this.stock = stock;
        }
    }

    private LocketPins() {}

    static Set<String> parse(String raw) {
        Set<String> ids = new LinkedHashSet<>();
        if (raw != null) {
            for (String part : raw.split(",")) {
                String id = part.trim();
                if (!id.isEmpty()) {
                    ids.add(id);
                }
            }
        }
        return ids;
    }

    /** Pinned friend uids and group ids, in the order they were pinned. */
    public static Set<String> pinnedIds() {
        return parse(LocketSettings.PINNED_IDS.get());
    }

    public static boolean isPinned(String id) {
        return id != null && pinnedIds().contains(id);
    }

    /** Pins or unpins {@code id}; returns whether it is pinned afterwards. */
    public static boolean toggle(Context context, String id) {
        if (id == null || id.isEmpty()) {
            return false;
        }
        Set<String> ids = pinnedIds();
        boolean pinned = ids.add(id);
        if (!pinned) {
            ids.remove(id);
        }
        LocketSettings.PINNED_IDS.set(context, String.join(",", ids));
        LocketPreferences.flush(context);
        refreshLists();
        return pinned;
    }

    /** Known friends (id to name), then groups, for pickers. Groups appear once the inbox loaded. */
    public static Map<String, String> knownPeople(boolean includeGroups) {
        Map<String, String> people = new LinkedHashMap<>(LocketFriendRows.friends());
        if (includeGroups) {
            synchronized (GROUPS) {
                people.putAll(GROUPS);
            }
        }
        return people;
    }

    private static void rememberGroups(List<?> rows) {
        for (Object row : rows) {
            if (row != null && "k68".equals(row.getClass().getName())) {
                String name = LocketFriendRows.readString(row, "c");
                synchronized (GROUPS) {
                    GROUPS.put(idOf(row), name == null || name.isEmpty() ? idOf(row) : name);
                }
            }
        }
    }

    /** Multi-select sheet of friends and groups; replaces the pinned set on save. */
    public static void showManager(Activity activity) {
        showPicker(activity, LocketStrings.t("locket.manage_pins"), knownPeople(true), pinnedIds(), ids -> {
            LocketSettings.PINNED_IDS.set(activity, String.join(",", ids));
            LocketPreferences.flush(activity);
            refreshLists();
        });
    }

    /** Shared multi-choice dialog. Ids that are selected but no longer known are kept. */
    public static void showPicker(Activity activity, String title, Map<String, String> people,
            Set<String> selected, Consumer<Set<String>> onSave) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        if (people.isEmpty()) {
            LocketUiKit.toast(activity, LocketStrings.t("locket.friends_not_loaded"));
            return;
        }
        Set<String> result = new LinkedHashSet<>(selected);
        LocketModal modal = new LocketModal(activity, title, null);
        ColorStateList tint = new ColorStateList(new int[][] {{android.R.attr.state_checked}, {}},
                new int[] {LocketUiKit.COLOR_ACCENT, LocketUiKit.COLOR_TEXT_SECONDARY});
        for (Map.Entry<String, String> person : people.entrySet()) {
            String id = person.getKey();
            CheckBox row = new CheckBox(activity);
            row.setText(person.getValue());
            row.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
            row.setTypeface(LocketFonts.brandSemiBold(activity));
            row.setTextSize(15);
            row.setButtonTintList(tint);
            row.setMinHeight(LocketUiKit.dp(activity, LocketUiKit.TOUCH_TARGET_DP));
            row.setChecked(result.contains(id));
            row.setOnCheckedChangeListener((view, checked) -> {
                if (checked) result.add(id);
                else result.remove(id);
            });
            modal.body().addView(row);
        }
        modal.addAction("locket.save", LocketUiKit.BUTTON_PRIMARY, () -> onSave.accept(result));
        modal.addAction("locket.cancel", LocketUiKit.BUTTON_TEXT_SECONDARY, null);
        modal.show();
    }

    /** Hook: returns {@code list} with pinned entries first and everything else in its own order. */
    public static List<?> sort(List<?> list) {
        if (list != null) {
            rememberGroups(list);
        }
        if (list == null || list.size() < 2 || !LocketSettings.PIN_FRIENDS.isActive()) {
            return list;
        }
        try {
            return sort(list, new ArrayList<>(pinnedIds()));
        } catch (Throwable error) {
            LocketLogger.w(TAG, "sort skipped", error);
            return list;
        }
    }

    static List<?> sort(List<?> input, List<String> pinned) {
        List<?> list = input instanceof SortedList && ((SortedList) input).stock != null
                ? ((SortedList) input).stock
                : input;
        if (pinned.isEmpty()) {
            return list;
        }
        List<List<Object>> buckets = new ArrayList<>();
        for (int i = 0; i <= pinned.size(); i++) {
            buckets.add(new ArrayList<>());
        }
        SortedList sorted = new SortedList(list);
        for (Object row : list) {
            String id = idOf(row);
            if (LocketPrivateUpload.ONLY_ME.equals(id)) {
                sorted.add(row);
                continue;
            }
            int rank = pinned.indexOf(id);
            buckets.get(rank < 0 ? pinned.size() : rank).add(row);
        }
        for (List<Object> bucket : buckets) {
            sorted.addAll(bucket);
        }
        return sorted;
    }

    /** Friend uid or group id of a list row; direct chats ({@code Li68;}) keep the peer uid in b. */
    public static String idOf(Object row) {
        if (row == null) {
            return null;
        }
        try {
            ReflectField field = Reflect.field(row.getClass(), "i68".equals(row.getClass().getName()) ? "b" : "a");
            Object value = field.get(row);
            return value instanceof String ? (String) value : null;
        } catch (Throwable error) {
            return null;
        }
    }

    /** Hook: remembers a view model whose state flows are re-emitted after a pin changes. */
    public static void trackOwner(Object owner) {
        if (owner == null) {
            return;
        }
        synchronized (OWNERS) {
            OWNERS.removeIf(ref -> ref.get() == null || ref.get() == owner);
            if (OWNERS.size() >= MAX_OWNERS) {
                OWNERS.remove(0);
            }
            OWNERS.add(new WeakReference<>(owner));
        }
    }

    /** Rebuilds the current list states so an open screen re-sorts at once. */
    public static void refreshLists() {
        List<WeakReference<Object>> owners;
        synchronized (OWNERS) {
            owners = new ArrayList<>(OWNERS);
        }
        Set<Object> done = Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for (WeakReference<Object> ref : owners) {
            Object owner = ref.get();
            if (owner == null) {
                continue;
            }
            for (ReflectField field : Reflect.declaredFields(owner.getClass())) {
                try {
                    Object flow = field.get(owner);
                    if (flow != null && "zhc".equals(flow.getClass().getName())) {
                        flow = Reflect.field(flow.getClass(), "a").get(flow);
                    }
                    if (flow != null && "bwe".equals(flow.getClass().getName()) && done.add(flow)) {
                        reemit(flow);
                    }
                } catch (Throwable error) {
                    LocketLogger.w(TAG, "list refresh skipped", error);
                }
            }
        }
    }

    private static void reemit(Object flow) throws ReflectiveOperationException {
        Object state = Reflect.method(flow.getClass(), "getValue").invoke(flow);
        if (state == null || !STATE_CLASSES.contains(state.getClass().getName())) {
            return;
        }
        Object copy = copyOf(state);
        if (copy != null) {
            ReflectMethod update = Reflect.method(flow.getClass(), "m", Object.class, Object.class);
            update.invoke(flow, null, copy);
        }
    }

    /** Re-runs the full constructor of an immutable state class with its own field values. */
    static Object copyOf(Object state) throws ReflectiveOperationException {
        List<ReflectField> fields = new ArrayList<>();
        for (ReflectField field : Reflect.declaredFields(state.getClass())) {
            if (!field.isStatic()) {
                fields.add(field);
            }
        }
        // Fields are named a, b, ... z, A, B, ... in constructor order.
        fields.sort((x, y) -> Integer.compare(order(x.getName()), order(y.getName())));
        for (ReflectConstructor constructor : Reflect.declaredConstructors(state.getClass())) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length != fields.size()) {
                continue;
            }
            Object[] args = new Object[types.length];
            boolean matches = true;
            for (int i = 0; i < types.length && matches; i++) {
                matches = types[i] == fields.get(i).getType();
                args[i] = fields.get(i).get(state);
            }
            if (matches) {
                return constructor.newInstance(args);
            }
        }
        return null;
    }

    private static int order(String name) {
        char c = name.charAt(0);
        return name.length() * 1000 + (Character.isLowerCase(c) ? c : c + 100);
    }
}
