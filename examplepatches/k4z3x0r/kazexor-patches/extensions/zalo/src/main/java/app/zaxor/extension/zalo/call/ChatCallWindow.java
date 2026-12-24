/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.call;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.IBinder;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/** A child of the originating chat window, including a service-hosted mini chat. */
public final class ChatCallWindow {
    private ChatCallWindow() { }
    private static final WeakHashMap<Object, WeakReference<View>> roots = new WeakHashMap<>();

    private static final WeakHashMap<View, WeakReference<Dialog>> dialogs = new WeakHashMap<>();

    public static void bind(Object chat, View root) {
        if (chat != null && root != null) roots.put(chat, new WeakReference<>(root));
    }

    static View root(Object chat) {
        WeakReference<View> ref = roots.get(chat);
        return ref == null ? null : ref.get();
    }

    static boolean valid(Object chat, View source, IBinder token) {
        return source != null && source == root(chat) && token != null && source.isAttachedToWindow()
            && source.getWindowToken() == token && source.isShown() && source.getWindowVisibility() == View.VISIBLE;
    }

    static Dialog show(Object chat, boolean dark, String[] text, Runnable approved) {
        View source = root(chat);
        IBinder token = source == null ? null : source.getWindowToken();
        if (!valid(chat, source, token)) return null;
        WeakReference<Dialog> ref = dialogs.get(source);
        Dialog current = ref == null ? null : ref.get();
        if (current != null && current.isShowing()) return current;
        Context context = source.getContext();
        AtomicBoolean used = new AtomicBoolean();
        AlertDialog dialog = new AlertDialog.Builder(context, dark ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert)
            .setTitle(text[0]).setMessage(text[1]).setNegativeButton(text[2], null)
            .setPositiveButton(text[3], (d, ignored) -> {
                if (used.compareAndSet(false, true) && valid(chat, source, token)) approved.run();
            }).create();
        Window window = dialog.getWindow();
        if (window == null) return null;
        WindowManager.LayoutParams attrs = window.getAttributes();
        attrs.type = WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
        attrs.token = token;
        window.setAttributes(attrs);
        View.OnAttachStateChangeListener listener = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { }
            @Override public void onViewDetachedFromWindow(View v) {
                used.set(true);
                if (dialog.isShowing()) dialog.dismiss();
                v.removeOnAttachStateChangeListener(this);
            }
        };
        dialog.setOnDismissListener(d -> source.removeOnAttachStateChangeListener(listener));
        try {
            dialog.show();
            dialogs.put(source, new WeakReference<>(dialog));
            source.addOnAttachStateChangeListener(listener);
            return dialog;
        } catch (WindowManager.BadTokenException | WindowManager.InvalidDisplayException | SecurityException invalid) {
            return null;
        }
    }
}
