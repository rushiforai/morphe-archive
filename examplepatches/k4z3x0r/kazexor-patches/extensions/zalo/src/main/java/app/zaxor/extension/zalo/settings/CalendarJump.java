/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.os.Parcel;
import android.os.Parcelable;
import app.zaxor.extension.zalo.chat.ChatExporter;
import app.zaxor.extension.zalo.chat.ChatExporter.Record;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.IdentityHashMap;
import java.util.function.BooleanSupplier;

/** A single calendar session. Neither the host nor the message IDs are cached globally. */
final class CalendarJump {
    private final String chat;
    private final BooleanSupplier accessible;
    private final long pausedAt = ZaloEnv.lastActivityPausedAtMs();
    private final WeakReference<Object> navigator;
    private final Method window, route;
    private final Constructor<?> parameters;
    private final IdentityHashMap<Record, Parcelable> ids = new IdentityHashMap<>();

    CalendarJump(String chat, Object navigator, Method window, Method route,
            Constructor<?> parameters, BooleanSupplier accessible) {
        this.accessible = accessible;
        this.chat = chat;
        this.navigator = new WeakReference<>(navigator);
        this.window = window;
        this.route = route;
        this.parameters = parameters;
    }

    static CalendarJump capture(Activity activity, Object menu, String account, String chat) {
        String[] names = ChatExporter.bakedCalendarRoute().split("\\|", -1);
        if (names.length != 6 || menu == null || !supported(chat)) return null;
        try {
            ClassLoader loader = menu.getClass().getClassLoader();
            Class<?> base = Class.forName(names[0], false, loader);
            Field field = base.getDeclaredField(names[1]);
            field.setAccessible(true);
            Object host = field.get(menu);
            Class<?> type = field.getType();
            if (host == null || !type.getName().equals(names[2])) return null;
            Method window = type.getMethod("getWindow");
            if (window.invoke(host) != activity.getWindow()) return null;
            Class<?> owner = Class.forName(names[3], false, loader);
            Class<?> param = Class.forName("com.zing.zalo.ui.chat.transfer.ChatOpenParam", false, loader);
            Class<?> id = Class.forName("com.zing.zalo.data.entity.chat.message.MessageId", false, loader);
            Class<?> ref = Class.forName("com.zing.zalo.ui.chat.transfer.ChatWindowReference", false, loader);
            Method route = owner.getDeclaredMethod(chat.startsWith("group_") ? names[5] : names[4],
                String.class, type, param);
            if (!Modifier.isStatic(route.getModifiers()) || route.getReturnType() != void.class) return null;
            route.setAccessible(true);
            Constructor<?> ctor = param.getConstructor(boolean.class, id, ref, String.class, String.class);
            return new CalendarJump(chat, host, window, route, ctor,
                () -> ArchiveTools.visible(activity, account, chat, "calendar") && !BiometricLock.isLockOverlayShowing());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return null;
        }
    }

    static boolean supported(String chat) {
        return chat != null && chat.matches("(?:group_)?[1-9][0-9]{0,18}");
    }

    private static boolean positiveId(String value) {
        return value != null && value.matches("[1-9][0-9]{0,19}");
    }

    void remember(Record row, Object id) {
        if (id instanceof Parcelable value && parameters.getParameterTypes()[1].isInstance(id)) ids.put(row, value);
    }

    // Pinned 261201901 MessageId.writeToParcel writes client ID, global ID, owner and sender.
    static boolean matches(Parcelable id, String chat) {
        if (id == null || !supported(chat)) return false;
        Parcel data = Parcel.obtain();
        try {
            id.writeToParcel(data, 0);
            data.setDataPosition(0);
            String client = data.readString(), global = data.readString(), owner = data.readString();
            if (data.dataAvail() == 0) return false;
            data.readString();
            return data.dataAvail() == 0 && chat.equals(owner)
                && (positiveId(client) || positiveId(global));
        } catch (RuntimeException | LinkageError invalid) {
            return false;
        } finally {
            data.recycle();
        }
    }

    boolean available(Activity activity, Record row) {
        try {
            Object host = navigator.get();
            return host != null && accessible.getAsBoolean() && pausedAt == ZaloEnv.lastActivityPausedAtMs()
                && activity.getWindow() != null
                && window.invoke(host) == activity.getWindow() && matches(ids.get(row), chat);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return false;
        }
    }

    boolean open(Activity activity, Record row) {
        Object host = navigator.get();
        if (host == null || !available(activity, row)) return false;
        try {
            Object param = parameters.newInstance(false, ids.get(row), null, "", "");
            ids.clear();
            route.invoke(null, chat, host, param);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return false;
        }
    }
}
