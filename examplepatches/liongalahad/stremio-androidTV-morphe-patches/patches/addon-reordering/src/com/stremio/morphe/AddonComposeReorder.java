package com.stremio.morphe;

import android.content.Context;
import android.graphics.Canvas;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.stremio.morphe.AddonReorderBridge.MAIN;
import static com.stremio.morphe.AddonReorderBridge.NETWORK;
import static com.stremio.morphe.AddonReorderBridge.allInstalled;
import static com.stremio.morphe.AddonReorderBridge.authKey;
import static com.stremio.morphe.AddonReorderBridge.call;
import static com.stremio.morphe.AddonReorderBridge.fieldValue;
import static com.stremio.morphe.AddonReorderBridge.indexOfUrl;
import static com.stremio.morphe.AddonReorderBridge.persistOrder;
import static com.stremio.morphe.AddonReorderBridge.sameUrl;
import static com.stremio.morphe.AddonReorderBridge.toast;
import static com.stremio.morphe.AddonReorderBridge.transportUrl;
import static com.stremio.morphe.AddonReorderBridge.urls;

/** Installed addons in Stremio 1.13.1 render from a Compose view model shared by both layouts. */
public final class AddonComposeReorder {
    private static final String TAG = "MorpheAddons";
    private static WeakReference<Object> screenModel = new WeakReference<>(null);
    private static WeakReference<View> screenView = new WeakReference<>(null);
    private static Context context;
    private static Object visualRevision;
    private static int revision;
    private static Edit active;
    private static String pressedUrl;

    private AddonComposeReorder() {}

    public static void prepare(Context screenContext, Object viewModel, Object composer) {
        if (screenModel.get() == viewModel) return;
        if (active != null) finish(active, true);
        screenModel = new WeakReference<>(viewModel);
        context = screenContext.getApplicationContext();
        pressedUrl = null;
        try {
            if (visualRevision == null) {
                visualRevision = type("i91").getMethod("J", Object.class).invoke(null, 0);
            }
            Object localView = type("xc").getField("f").get(null);
            View view = (View) type("rp2").getMethod("k", type("yp5")).invoke(composer, localView);
            screenView = new WeakReference<>(view);
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View attached) {}

                @Override
                public void onViewDetachedFromWindow(View detached) {
                    detached.removeOnAttachStateChangeListener(this);
                    if (screenView.get() == detached) release(screenModel.get());
                }
            });
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(TAG, "Could not bind addon screen lifecycle");
        }
    }

    public static void release(Object viewModel) {
        if (viewModel == null || screenModel.get() != viewModel) return;
        if (active != null) finish(active, true);
        screenModel.clear();
        screenView.clear();
        pressedUrl = null;
    }

    /** Called only for the stock combined-clickable modifier. Other cards keep their modifier. */
    public static Object decorate(Object modifier, Object click) {
        Object descriptor = descriptor(click);
        if (descriptor == null) return modifier;
        String url = transportUrl(descriptor);
        try {
            Object key = callback("nn2", args -> onKey(url,
                    (KeyEvent) fieldValue(args[0], "a")));
            Object draw = callback("nn2", args -> {
                drawOutline(args[0], url);
                return unit();
            });
            return modifierCall("pe8", "q", modifierCall("lb4", "I", modifier, key), draw);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(TAG, "Could not bind addon card modifiers");
            return modifier;
        }
    }

    public static Object longClick(Object click) {
        Object descriptor = descriptor(click);
        if (descriptor == null) return null;
        try {
            return callback("ln2", args -> {
                begin(transportUrl(descriptor));
                return unit();
            });
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(TAG, "Could not bind addon long press");
            return null;
        }
    }

    private static void begin(String url) {
        if (active != null || context == null) return;
        try {
            Object state = fieldValue(screenModel.get(), "c");
            Object model = call(state, "getValue");
            if (!isInstalledCatalog(model)) {
                toast(context, "Open Installed to change addon order.");
                return;
            }
            Object catalog = fieldValue(model, "c");
            Object ready = call(catalog, "getContent");
            Object addons = call(ready, "getValue");
            List<?> rows = (List<?>) call(addons, "getItems");
            if (rows.size() < 2) {
                toast(context, "At least two addons are needed to reorder.");
                return;
            }
            int index = indexOfUrl(rows, url);
            if (index < 0 || !allInstalled(rows) || urls(rows) == null) {
                toast(context, "This addon list cannot be reordered.");
                return;
            }
            String auth = authKey(context);
            if (auth == null) {
                toast(context, "Sign in to reorder addons.");
                return;
            }
            active = new Edit(context, state, model, catalog, ready, addons, rows, url, index, auth);
            active.initialRelease = sameUrl(url, pressedUrl);
            AddonComposeBack.register(screenView.get());
            invalidate();
        } catch (Exception e) {
            Log.w(TAG, "Could not read installed addon rows");
            toast(context, "Addon reordering is unavailable.");
        }
    }

    private static boolean isInstalledCatalog(Object model) throws Exception {
        Object catalogs = fieldValue(model, "b");
        if (!(catalogs instanceof List<?>)) return false;
        for (Object catalog : (List<?>) catalogs) {
            if (Boolean.TRUE.equals(call(catalog, "getSelected"))) {
                return "Installed".equals(call(catalog, "getName"));
            }
        }
        return false;
    }

    private static boolean onKey(String url, KeyEvent event) {
        if (event == null) return false;
        int key = event.getKeyCode();
        boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
        boolean up = event.getAction() == KeyEvent.ACTION_UP;
        boolean confirm = key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER
                || key == KeyEvent.KEYCODE_NUMPAD_ENTER || key == KeyEvent.KEYCODE_SPACE;
        Edit edit = active;
        if (confirm && (edit == null || edit.initialRelease)) {
            if (down) pressedUrl = url;
            if (up) {
                pressedUrl = null;
                if (edit != null) edit.initialRelease = false;
            }
            // Let the stock combined-clickable finish the press that entered reorder mode.
            return false;
        }
        if (edit == null) return false;
        if (confirm || key == KeyEvent.KEYCODE_BACK) {
            if (up && !edit.saving) {
                if (confirm) save(edit); else cancel(edit);
            }
            return true;
        }
        if (key == KeyEvent.KEYCODE_DPAD_UP || key == KeyEvent.KEYCODE_DPAD_DOWN) {
            if (!edit.saving && down && event.getRepeatCount() == 0) {
                move(edit, key == KeyEvent.KEYCODE_DPAD_UP ? -1 : 1);
            }
            return true;
        }
        return edit.saving || key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT;
    }

    private static void move(Edit edit, int delta) {
        int target = edit.index + delta;
        if (target < 0 || target >= edit.rows.size()) return;
        try {
            ArrayList<Object> reordered = new ArrayList<>(edit.rows);
            Collections.swap(reordered, edit.index, target);
            Object addons = call(edit.addons, "copy", reordered, call(edit.addons, "getUnknownFields"));
            Object ready = edit.ready.getClass().getConstructor(edit.addons.getClass()).newInstance(addons);
            Object catalog = call(edit.catalog, "copy", call(edit.catalog, "getRequest"), ready,
                    call(edit.catalog, "getUnknownFields"));
            Method copy = edit.original.getClass().getMethod("a", edit.original.getClass(), List.class,
                    List.class, edit.catalog.getClass(), type("com.stremio.core.types.addon.ResourceRequest"),
                    int.class);
            // The default argument mask retains the filters and request from the stock model.
            Object model = copy.invoke(null, edit.original, null, null, catalog, null, 0x0b);
            if (!edit.replace(edit.preview, model)) {
                finish(edit, false);
                toast(edit.context, "The installed addon list changed; reorder cancelled.");
                return;
            }
            edit.preview = model;
            edit.rows = reordered;
            edit.index = target;
            invalidate();
        } catch (Exception e) {
            Log.w(TAG, "Could not preview addon order");
            finish(edit, true);
            toast(edit.context, "Addon reordering is unavailable.");
        }
    }

    private static void cancel(Edit edit) {
        finish(edit, true);
        toast(edit.context, "Addon reorder cancelled.");
    }

    public static boolean consumeBack() {
        Edit edit = active;
        if (edit == null) return false;
        if (!edit.saving) cancel(edit);
        return true;
    }

    public static boolean dispatchBack(KeyEvent event) {
        if (active == null || event.getKeyCode() != KeyEvent.KEYCODE_BACK) return false;
        if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled()) consumeBack();
        return true;
    }

    private static void save(Edit edit) {
        if (edit.original.equals(edit.preview)) {
            finish(edit, false);
            toast(edit.context, "Addon order unchanged.");
            return;
        }
        List<String> desired = urls(edit.rows);
        if (desired == null || !edit.isCurrent()) {
            finish(edit, true);
            toast(edit.context, "The installed addon list changed; reorder cancelled.");
            return;
        }
        edit.saving = true;
        invalidate();
        Object model = screenModel.get();
        NETWORK.execute(() -> {
            boolean saved;
            try {
                persistOrder(edit.context, edit.auth, desired);
                saved = true;
            } catch (Exception e) {
                saved = false;
            }
            boolean committed = saved;
            MAIN.post(() -> {
                if (active == edit) {
                    finish(edit, !committed);
                    toast(edit.context, committed ? "Addon order saved."
                            : "Could not save addon order; the list was restored.");
                }
                if (committed && edit.auth.equals(authKey(edit.context))) {
                    AddonComposeRefresh.refresh(model);
                }
            });
        });
    }

    private static void finish(Edit edit, boolean restore) {
        AddonComposeBack.unregister();
        active = null;
        try {
            if (restore && edit.preview != edit.original) edit.replace(edit.preview, edit.original);
        } catch (Exception e) {
            Log.w(TAG, "Could not restore the addon preview");
        }
        invalidate();
    }

    private static void drawOutline(Object scope, String url) throws Exception {
        call(scope, "a");  // Draw the stock card first.
        if (visualRevision != null) call(visualRevision, "getValue");
        Edit edit = active;
        if (edit == null || !sameUrl(url, edit.url)) return;
        long size = (Long) call(scope, "e");
        int width = Math.round(Float.intBitsToFloat((int) (size >> 32)));
        int height = Math.round(Float.intBitsToFloat((int) size));
        Object canvas = call(call(scope, "g0"), "y");
        Object nativeCanvas = fieldValue(canvas, "a");
        if (nativeCanvas instanceof Canvas) {
            AddonReorderBridge.ReorderOutline outline = edit.outline;
            outline.setBounds(0, 0, width, height);
            outline.draw((Canvas) nativeCanvas);
        }
    }

    private static void invalidate() {
        try {
            if (active != null) {
                active.outline.setDirections(active.index > 0, active.index < active.rows.size() - 1);
                active.outline.setSaving(active.saving);
            }
            if (visualRevision != null) call(visualRevision, "setValue", ++revision);
        } catch (Exception e) {
            Log.w(TAG, "Could not invalidate the addon outline");
        }
    }

    private static Object descriptor(Object click) {
        return click != null && "o8".equals(click.getClass().getName()) ? fieldValue(click, "y") : null;
    }

    private static Object modifierCall(String owner, String name, Object modifier, Object callback)
            throws ReflectiveOperationException {
        return type(owner).getMethod(name, type("gm4"), type("nn2")).invoke(null, modifier, callback);
    }

    private static Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName(name);
    }

    private static Object unit() throws ReflectiveOperationException {
        return type("yq7").getField("a").get(null);
    }

    private static Object callback(String type, Callback callback) throws ClassNotFoundException {
        Class<?> target = type(type);
        return Proxy.newProxyInstance(target.getClassLoader(), new Class<?>[]{target}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "invoke": return callback.invoke(args);
                case "equals": return proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                default: return "AddonReorderCallback";
            }
        });
    }

    private interface Callback {
        Object invoke(Object[] args) throws Exception;
    }

    private static final class Edit {
        final Context context;
        final Object state;
        final Object original;
        final Object catalog;
        final Object ready;
        final Object addons;
        final String url;
        final String auth;
        final AddonReorderBridge.ReorderOutline outline;
        Object preview;
        List<?> rows;
        int index;
        boolean initialRelease;
        boolean saving;

        Edit(Context context, Object state, Object model, Object catalog, Object ready, Object addons,
                List<?> rows, String url, int index, String auth) {
            this.context = context;
            this.state = state;
            this.original = model;
            this.preview = model;
            this.catalog = catalog;
            this.ready = ready;
            this.addons = addons;
            this.rows = rows;
            this.url = url;
            this.index = index;
            this.auth = auth;
            this.outline = new AddonReorderBridge.ReorderOutline(context, false, false);
        }

        boolean replace(Object previous, Object next) throws Exception {
            // StateFlow.compareAndSet prevents rollback from overwriting a newer Core emission.
            return Boolean.TRUE.equals(call(state, "j", previous, next));
        }

        boolean isCurrent() {
            try {
                return preview.equals(call(state, "getValue"));
            } catch (Exception e) {
                return false;
            }
        }
    }
}
