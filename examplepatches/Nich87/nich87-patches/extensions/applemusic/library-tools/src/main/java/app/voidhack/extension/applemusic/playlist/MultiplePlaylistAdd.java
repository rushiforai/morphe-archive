package app.voidhack.extension.applemusic.playlist;

import android.content.Context;
import android.os.Bundle;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.CompoundButton;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Bridges the native playlist picker to a small, stateful multi-playlist selection mode. */
public final class MultiplePlaylistAdd {
    private static final String NATIVE_SELECT = "voidhackNativeSelectPlaylist";
    private static final Map<Object, State> STATES = new WeakHashMap<>();
    private static final Set<Object> CANCELLED_OPERATIONS =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<View, Row> ROWS = new WeakHashMap<>();
    private static final Map<String, RecentAdditions> RECENT_ADDITIONS = new HashMap<>();
    private static final PlaylistSelection.Dialogs DIALOGS = new PlaylistSelection.Dialogs();
    private static final long RECENT_ADDITIONS_TTL_MS = 5 * 60 * 1000L;

    private MultiplePlaylistAdd() {}

    public static synchronized void onViewCreated(Object fragment) {
        // Native saves run in viewLifecycleOwner's scope. A cancelled view may
        // never deliver a result, so its marker must not consume the next save.
        CANCELLED_OPERATIONS.remove(fragment);
        State state = ensureState(fragment);
        if (state == null) return;
        applyRecentAdditions(fragment);
        updateUi(state.session);
    }

    public static synchronized void onDestroyView(Object fragment) {
        State state = STATES.remove(fragment);
        if (state == null) return;
        if (state.session.processing()) {
            CANCELLED_OPERATIONS.add(fragment);
            state.session.cancel();
            DIALOGS.clearPendingFolder(state.session);
            updateUi(state.session);
        }
        Object parent = invokeNoArg(fragment, "getParentFragment");
        if (Boolean.TRUE.equals(invokeNoArg(fragment, "isRemoving"))
                || Boolean.TRUE.equals(invokeNoArg(parent, "isRemoving"))) {
            DIALOGS.clearPendingFolder(state.session);
        }
        ROWS.entrySet().removeIf(entry -> {
            if (entry.getValue().owner != state) return false;
            entry.getValue().restore(entry.getKey());
            return true;
        });
    }

    public static synchronized void onPlaylistClicked(Object fragment, Object playlist) {
        State state = ensureState(fragment);
        if (state == null) {
            invokeNativeSelect(fragment, playlist);
            return;
        }
        if (state.session.processing()) return;
        if (isFolder(playlist)) {
            DIALOGS.enterFolder(state.session);
            if (!invokeNativeSelect(fragment, playlist)) DIALOGS.enterFolder(null);
            return;
        }
        Long pid = persistentId(playlist);
        if (pid == null) {
            invokeNativeSelect(fragment, playlist);
            return;
        }
        if (!state.session.contains(pid) && isAlreadyAdded(fragment, state.session, pid)) return;
        state.session.toggle(pid, playlist);
        updateUi(state.session);
    }

    public static synchronized boolean onPositiveOptionClicked(Object fragment, Object menuItem) {
        State state = STATES.get(fragment);
        if (state == null || !(menuItem instanceof MenuItem)) return false;
        Context context = (Context) invokeNoArg(fragment, "getContext");
        if (context == null) return false;
        int positiveId = context.getResources().getIdentifier(
                "menu_item_positive_option", "id", context.getPackageName());
        if (positiveId == 0 || ((MenuItem) menuItem).getItemId() != positiveId) return false;
        confirmSelection(fragment);
        return true;
    }

    static synchronized void confirmSelection(Object fragment) {
        State state = STATES.get(fragment);
        if (state != null && state.session.canConfirm()) {
            state.session.begin();
            updateUi(state.session);
            startNext(fragment, state);
        }
    }

    public static synchronized boolean onNativeAddResult(Object fragment, boolean success) {
        if (CANCELLED_OPERATIONS.remove(fragment)) return false;
        State state = STATES.get(fragment);
        if (state == null || !state.session.processing()) return success;
        Long addedPid = success ? persistentId(state.session.current()) : null;
        boolean dismiss = state.session.complete(success);
        if (success && addedPid != null) {
            rememberRecentAddition(fragment, addedPid);
            publishAlreadyAdded(fragment, state.session, addedPid);
        }
        updateUi(state.session);
        if (success && dismiss) refreshNativePlaylistQuery(fragment);
        if (state.session.processing()) startNext(fragment, state);
        return dismiss;
    }

    private static void startNext(Object fragment, State state) {
        if (!invokeNativeSelect(fragment, state.session.current())) {
            state.session.complete(false);
            updateUi(state.session);
        }
    }

    /** Rebinding can change the playlist, folder status or owning picker. */
    public static synchronized void onRowBound(Object fragment, Object playlist, Object binding) {
        State state = ensureState(fragment);
        if (state != null) applyRecentAdditions(fragment);
        View root = bindingRoot(binding);
        if (root == null) return;
        int checkBoxId = root.getResources().getIdentifier(
                "edit_mode_item_check", "id", root.getContext().getPackageName());
        CompoundButton checkBox = root.findViewById(checkBoxId);
        if (checkBox == null) return;
        // RecyclerView saves the row delegate, then installs its own after binding.
        // Wrapping that delegate on a rebind would make them call each other.
        ROWS.remove(root);
        if (root.getAccessibilityDelegate() == null) root.setAccessibilityDelegate(Row.ACCESSIBILITY);
        Long pid = persistentId(playlist);
        boolean eligible = state != null && pid != null && !isFolder(playlist);
        // Barrier starts GONE, which would always apply the zero gone margin.
        // Keep it invisible so the text retains its 8dp inset next to the button.
        int barrierId = root.getResources().getIdentifier(
                "end_barrier", "id", root.getContext().getPackageName());
        View barrier = root.findViewById(barrierId);
        if (barrier != null) barrier.setVisibility(eligible ? View.INVISIBLE : View.GONE);
        if (!eligible) {
            checkBox.setVisibility(View.GONE);
            checkBox.setChecked(false);
            root.setActivated(false);
            return;
        }
        Row row = new Row(state, pid, checkBox);
        ROWS.put(root, row);
        row.render(root);
    }

    private static boolean invokeNativeSelect(Object fragment, Object playlist) {
        if (fragment == null || playlist == null) return false;
        Method method = findMethod(fragment.getClass(), NATIVE_SELECT, 1);
        if (method == null) return false;
        try {
            method.setAccessible(true);
            method.invoke(fragment, playlist);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean supportsPlaylistAdd(Object fragment) {
        Object vm = selectViewModel(fragment);
        if (vm == null) return false;
        Object item = invokeNoArg(vm, "getItemToAddToPlaylist");
        Object multiple = invokeNoArg(vm, "getIsAddingMultipleItems");
        if (item == null && !Boolean.TRUE.equals(multiple)) return false;
        // The same native destination picker is used for a song, an album, a
        // playlist and the multi-item library flow. Keep all of those paths in
        // the selection mode. Folders are navigation targets, not addable items.
        return item == null || !isFolder(item);
    }

    private static Object selectViewModel(Object fragment) {
        for (Method method : allMethods(fragment.getClass())) {
            if (method.getParameterTypes().length != 0) continue;
            if (!method.getReturnType().getName().endsWith("SelectPlaylistViewModel")) continue;
            Object value = invoke(fragment, method);
            if (value != null) return value;
        }
        return null;
    }

    private static Long persistentId(Object object) {
        Object value = invokeNoArg(object, "getPersistentId");
        if (value instanceof Number) return ((Number) value).longValue();
        return null;
    }

    private static boolean isAlreadyAdded(Object fragment, PlaylistSelection session, long pid) {
        if (session.wasAdded(pid)) return true;
        Object model = selectViewModel(fragment);
        Object liveData = model == null ? null : invokeNoArg(model, "getLibraryUserPlaylistWithAddToPlaylistItem");
        Object value = invokeNoArg(liveData, "getValue");
        if (value instanceof Set && containsLong((Set<?>) value, pid)) return true;
        Object source = addedPlaylistResultLiveData(model);
        value = invokeNoArg(source, "getValue");
        return value instanceof Set && containsLong((Set<?>) value, pid);
    }

    private static boolean containsLong(Set<?> values, long pid) {
        for (Object value : values) {
            if (value instanceof Number && ((Number) value).longValue() == pid) return true;
        }
        return false;
    }

    private static void publishAlreadyAdded(Object fragment, PlaylistSelection session, long pid) {
        for (Map.Entry<Object, State> entry : STATES.entrySet()) {
            State state = entry.getValue();
            if (state == null || state.session != session) continue;
            Object model = selectViewModel(entry.getKey());
            Object liveData = addedPlaylistResultLiveData(model);
            if (liveData == null) continue;
            LinkedHashSet<Long> values = new LinkedHashSet<>();
            Object current = invokeNoArg(liveData, "getValue");
            if (current instanceof Set) {
                for (Object value : (Set<?>) current) {
                    if (value instanceof Number) values.add(((Number) value).longValue());
                }
            }
            values.add(pid);
            setLiveDataValue(liveData, values);
        }
    }

    private static Object addedPlaylistResultLiveData(Object model) {
        if (model == null) return null;
        for (Method method : allMethods(model.getClass())) {
            if (method.getParameterTypes().length != 0) continue;
            if (!method.getName().contains("WithAddToPlaylistItemResult")) continue;
            if (!method.getReturnType().getName().equals("androidx.lifecycle.MutableLiveData")) continue;
            return invoke(model, method);
        }
        return null;
    }

    private static void setLiveDataValue(Object liveData, Set<Long> values) {
        if (liveData == null) return;
        // The native add coroutine resumes on the main dispatcher. postValue is used
        // as a fallback for builds that resume the callback from a worker thread.
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invoke(liveData, "setValue", Set.class, values);
        } else {
            invoke(liveData, "postValue", Set.class, values);
        }
    }

    private static void refreshNativePlaylistQuery(Object fragment) {
        Object model = selectViewModel(fragment);
        if (model == null) return;
        Method method = findMethod(model.getClass(), "getRecentAndUserPlaylistFromLibrary", null);
        if (method != null) invoke(model, method, new Object[]{null});
    }

    private static void applyRecentAdditions(Object fragment) {
        pruneRecentAdditions(System.currentTimeMillis());
        String key = itemKey(fragment);
        if (key == null) return;
        RecentAdditions recent = RECENT_ADDITIONS.get(key);
        if (recent == null) return;
        Object model = selectViewModel(fragment);
        Object liveData = addedPlaylistResultLiveData(model);
        if (liveData == null) return;
        LinkedHashSet<Long> values = new LinkedHashSet<>();
        Object current = invokeNoArg(liveData, "getValue");
        if (current instanceof Set) {
            for (Object value : (Set<?>) current) {
                if (value instanceof Number) values.add(((Number) value).longValue());
            }
        }
        if (values.containsAll(recent.playlistIds)) {
            RECENT_ADDITIONS.remove(key);
            return;
        }
        values.addAll(recent.playlistIds);
        setLiveDataValue(liveData, values);
    }

    private static void rememberRecentAddition(Object fragment, long pid) {
        long now = System.currentTimeMillis();
        pruneRecentAdditions(now);
        String key = itemKey(fragment);
        if (key == null) return;
        RecentAdditions recent = RECENT_ADDITIONS.get(key);
        if (recent == null || now - recent.createdAt > RECENT_ADDITIONS_TTL_MS) {
            recent = new RecentAdditions(now);
            RECENT_ADDITIONS.put(key, recent);
        }
        recent.playlistIds.add(pid);
    }

    private static void pruneRecentAdditions(long now) {
        RECENT_ADDITIONS.entrySet().removeIf(entry ->
                now - entry.getValue().createdAt > RECENT_ADDITIONS_TTL_MS);
    }

    private static String itemKey(Object fragment) {
        Object model = selectViewModel(fragment);
        Object item = model == null ? null : invokeNoArg(model, "getItemToAddToPlaylist");
        if (item == null) return null;
        Object persistentId = invokeNoArg(item, "getPersistentId");
        Object id = invokeNoArg(item, "getId");
        boolean hasPersistentId = persistentId instanceof Number
                && ((Number) persistentId).longValue() != 0L;
        if (!hasPersistentId && id == null) return null;
        return "pid=" + (hasPersistentId ? ((Number) persistentId).longValue() : "")
                + ";id=" + (id == null ? "" : id.toString());
    }

    private static boolean isFolder(Object playlist) {
        Object value = invokeNoArg(playlist, "isFolder");
        if (value instanceof Boolean) return (Boolean) value;
        Object attributes = invokeNoArg(playlist, "getLibraryAttributes");
        value = invokeNoArg(attributes, "getIsFolder");
        return value instanceof Boolean && (Boolean) value;
    }

    private static State ensureState(Object fragment) {
        if (fragment == null) return null;
        State state = STATES.get(fragment);
        if (state != null) return state;
        if (!supportsPlaylistAdd(fragment)) return null;
        Object parent = invokeNoArg(fragment, "getParentFragment");
        Object args = invokeNoArg(fragment, "getArguments");
        boolean folder = args instanceof Bundle && ((Bundle) args).getBoolean("intent_key_is_playlist_folder");
        state = new State(DIALOGS.open(parent == null ? fragment : parent, folder));
        STATES.put(fragment, state);
        return state;
    }

    private static void updateUi(PlaylistSelection session) {
        if (session == null) return;
        boolean positiveEnabled = session.canConfirm();
        for (Map.Entry<Object, State> entry : STATES.entrySet()) {
            State state = entry.getValue();
            if (state == null || state.session != session) continue;
            Object parent = invokeNoArg(entry.getKey(), "getParentFragment");
            Object model = dialogHostViewModel(parent);
            if (model != null) {
                invoke(model, "notifyPositiveOptionVisible", boolean.class, true);
                invoke(model, "notifyPositiveOptionEnabled", boolean.class, positiveEnabled);
                // 7.0.x uses a flat tint. The 7.1 selector already dims disabled buttons.
                Object view = invokeNoArg(parent, "getView");
                if (view instanceof View) {
                    View host = (View) view;
                    String pkg = host.getContext().getPackageName();
                    if (host.getResources().getIdentifier("selector_key_color_enabled", "color", pkg) == 0) {
                        int id = host.getResources().getIdentifier("positive_option", "id", pkg);
                        View positive = host.findViewById(id);
                        if (positive != null) positive.setAlpha(positiveEnabled ? 1f : 0.3f);
                    }
                }
            }
        }
        for (Map.Entry<View, Row> entry : ROWS.entrySet()) {
            Row row = entry.getValue();
            if (row.owner != null && row.owner.session == session) row.render(entry.getKey());
        }
    }

    private static Object dialogHostViewModel(Object parent) {
        if (parent == null) return null;
        for (Method method : allMethods(parent.getClass())) {
            if (method.getParameterTypes().length != 0) continue;
            if (!method.getReturnType().getName().equals("com.apple.android.music.collection.DialogHostViewModel")) continue;
            Object value = invoke(parent, method);
            if (value != null) return value;
        }
        return null;
    }

    private static View bindingRoot(Object binding) {
        if (binding == null) return null;
        if (binding instanceof View) return (View) binding;
        Object root = invokeNoArg(binding, "getRoot");
        if (root instanceof View) return (View) root;
        Field field = findField(binding.getClass(), "d");
        if (field == null) return null;
        try {
            field.setAccessible(true);
            Object value = field.get(binding);
            return value instanceof View ? (View) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object invokeNoArg(Object target, String name) {
        if (target == null) return null;
        Method method = findMethod(target.getClass(), name, 0);
        return method == null ? null : invoke(target, method);
    }

    private static Object invoke(Object target, Method method, Object... args) {
        try {
            method.setAccessible(true);
            return method.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object invoke(Object target, String name, Class<?> parameterType, Object value) {
        Method method = findMethod(target.getClass(), name, parameterType);
        if (method == null) return null;
        return invoke(target, method, value);
    }

    private static Method findMethod(Class<?> type, String name, Class<?> parameterType) {
        for (Method method : allMethods(type)) {
            Class<?>[] parameters = method.getParameterTypes();
            if (method.getName().equals(name) && parameters.length == 1
                    && (parameterType == null || parameters[0].equals(parameterType)
                    || (!parameters[0].isPrimitive() && parameters[0].isAssignableFrom(parameterType)))) {
                return method;
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> type, String name, int parameterCount) {
        for (Method method : allMethods(type)) {
            if (method.getName().equals(name) && method.getParameterTypes().length == parameterCount) return method;
        }
        return null;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // Continue through the binding hierarchy.
            }
        }
        return null;
    }

    private static List<Method> allMethods(Class<?> type) {
        List<Method> methods = new ArrayList<>();
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) methods.add(method);
        }
        return methods;
    }

    private static final class State {
        final PlaylistSelection session;

        State(PlaylistSelection session) {
            this.session = session;
        }
    }

    private static final class RecentAdditions {
        final long createdAt;
        final Set<Long> playlistIds = new LinkedHashSet<>();

        RecentAdditions(long createdAt) {
            this.createdAt = createdAt;
        }
    }

    private static final class Row {
        static final View.AccessibilityDelegate ACCESSIBILITY = new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                Row row = ROWS.get(host);
                if (row == null) return;
                info.setCheckable(true);
                info.setChecked(row.owner.session.contains(row.pid));
            }
        };

        final State owner;
        final long pid;
        final WeakReference<CompoundButton> checkBox;

        Row(State owner, long pid, CompoundButton checkBox) {
            this.owner = owner;
            this.pid = pid;
            this.checkBox = new WeakReference<>(checkBox);
        }

        void render(View root) {
            CompoundButton button = checkBox.get();
            if (button == null) return;
            boolean selected = owner.session.contains(pid);
            button.setVisibility(View.VISIBLE);
            button.setChecked(selected);
            root.setActivated(selected);
        }

        void restore(View root) {
            CompoundButton button = checkBox.get();
            if (button != null) {
                button.setVisibility(View.GONE);
                button.setChecked(false);
            }
            root.setActivated(false);
            if (root.getAccessibilityDelegate() == ACCESSIBILITY) root.setAccessibilityDelegate(null);
        }
    }
}
