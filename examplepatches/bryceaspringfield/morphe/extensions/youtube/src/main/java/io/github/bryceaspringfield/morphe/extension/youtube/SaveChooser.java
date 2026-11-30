package io.github.bryceaspringfield.morphe.extension.youtube;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Makes the action bar's Save button open the Save to... sheet. A tap on a video not yet saved saves it to Watch
 * later at once, and a tap on a saved video opens the sheet; so a short tap on the unsaved button is turned into
 * those two taps, and the Watch later row the first one checked is unchecked again in the sheet, leaving the choice
 * to the user. The button is found by its description (English and Spanish), each time the window lays out.
 * The Save row of the player's More actions sheet (classic action bar) also saves to Watch later at once and shows a
 * snackbar whose Change button opens the sheet: a tap on that row taps Change for the user, then unchecks Watch later.
 * The sheet is a window of its own, so every window the app opens is scanned too.
 */
public final class SaveChooser {

    private static final String[] UNSAVED = {"save to playlist", "guardar en playlist", "guardar en una playlist", "guardar",
            "add to playlist", "añadir a lista de reproducción", "añadir a una lista", "agregar a lista", "agregar a una lista"};
    /** The More actions sheet's row (its description names a playlist; the action bar's button says Save). */
    private static final String[] MENU_ROW = {"add to playlist", "añadir a", "agregar a"};
    private static final String[] SAVED = {"saved", "guardado", "guardada"};
    private static final String[] WATCH_LATER = {"watch later", "ver más tarde"};
    private static final String[] CHANGE = {"change", "cambiar"};
    /** Views already hooked; a view tag needs an app resource ID, which this extension has none of. */
    private static final java.util.Set<View> HOOKED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    private static boolean registered;
    private static long lastScan;
    /** The resumed activity's window, to tell its buttons from the rows of a sheet window. */
    private static View activityRoot;
    private static int windowCount;

    private SaveChooser() {
    }

    static synchronized void register() {
        if (registered) return;
        registered = true;
        try {
            ((Application) Utils.getContext().getApplicationContext()).registerActivityLifecycleCallbacks(new Callbacks());
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: Save chooser not registered", t);
        }
    }

    private static String desc(View v) {
        CharSequence d = v.getContentDescription();
        return d == null ? "" : d.toString().toLowerCase(Locale.ROOT).trim();
    }

    private static boolean isOneOf(String d, String[] options, boolean prefix) {
        for (String o : options) if (prefix ? d.startsWith(o) : d.equals(o)) return true;
        return false;
    }

    private static void scan(View v) {
        if (v.isClickable() && !HOOKED.contains(v)) {
            String d = desc(v);
            if (isOneOf(d, UNSAVED, true) || isOneOf(d, SAVED, true)) {
                HOOKED.add(v);
                v.setOnTouchListener(SaveChooser::onTouch);
            }
        }
        if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) scan(g.getChildAt(i));
    }

    private static boolean onTouch(View v, MotionEvent e) {
        if (!XSettings.SAVE_OPENS_CHOOSER.get()) return false;
        String d = desc(v);
        if (!isOneOf(d, UNSAVED, true) || isOneOf(d, SAVED, true)) return false;
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) return true;
        if (e.getActionMasked() != MotionEvent.ACTION_UP) return true;
        if (e.getEventTime() - e.getDownTime() > 500) return false;
        boolean menuRow = v.getRootView() != activityRoot || isOneOf(d, MENU_ROW, true);
        Logger.printDebug(() -> "YouTube Extras: Save tapped (" + (menuRow ? "More actions row" : "button") + "), opening the playlist sheet");
        View any = activityRoot != null ? activityRoot : v.getRootView();
        v.performClick();
        if (menuRow) clickChangeThenUncheck(any, 0);
        else waitSavedThenOpen(v, 0);
        return true;
    }

    private static void waitSavedThenOpen(View v, int tries) {
        Utils.runOnMainThreadDelayed(() -> {
            View change = null;
            for (View root : rootViews(v)) {
                change = findNamed(root, CHANGE);
                if (change != null) break;
            }
            if (change != null) {
                Logger.printDebug(() -> "YouTube Extras: Save button saved; tapping the snackbar's Change button");
                change.performClick();
                uncheckWatchLater(v.getRootView(), 0);
            } else if (isOneOf(desc(v), SAVED, true)) {
                v.performClick();
                uncheckWatchLater(v.getRootView(), 0);
            } else if (tries < 25) {
                waitSavedThenOpen(v, tries + 1);
            } else {
                Logger.printDebug(() -> "YouTube Extras: Save button never showed saved: " + desc(v));
            }
        }, 150);
    }

    /** After a More actions Save, taps the snackbar's Change button, which opens the sheet, then unchecks Watch later. */
    private static void clickChangeThenUncheck(View anyView, int tries) {
        Utils.runOnMainThreadDelayed(() -> {
            View change = null;
            for (View root : rootViews(anyView)) {
                change = findNamed(root, CHANGE);
                if (change != null) break;
            }
            View selected = null;
            if (change == null) {
                for (View root : rootViews(anyView)) {
                    selected = selectedWatchLater(root);
                    if (selected != null) break;
                }
            }
            if (change != null) {
                Logger.printDebug(() -> "YouTube Extras: tapping the snackbar's Change button");
                change.performClick();
                uncheckWatchLater(anyView, 0);
            } else if (selected != null) {
                Logger.printDebug(() -> "YouTube Extras: the playlist sheet opened with Watch later selected; unchecking it");
                selected.performClick();
            } else if (tries < 20) {
                clickChangeThenUncheck(anyView, tries + 1);
            } else {
                Logger.printDebug(() -> "YouTube Extras: no Change button after the More actions Save");
            }
        }, 150);
    }

    /** The clickable view (or the clickable parent of a view) whose description or text equals one of the names. */
    private static View findNamed(View v, String[] names) {
        if (v == null || !v.isShown()) return null;
        String text = v instanceof android.widget.TextView tv && tv.getText() != null ? tv.getText().toString().toLowerCase(Locale.ROOT).trim() : "";
        if (isOneOf(desc(v), names, false) || isOneOf(text, names, false)) {
            View c = v;
            while (c != null && !c.isClickable()) c = c.getParent() instanceof View p ? p : null;
            if (c != null) return c;
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = findNamed(g.getChildAt(i), names);
                if (r != null) return r;
            }
        }
        return null;
    }

    /** Unchecks the Watch later row of the sheet, which the first tap checked. */
    private static void uncheckWatchLater(View anyView, int tries) {
        Utils.runOnMainThreadDelayed(() -> {
            View row = null;
            View[] roots = rootViews(anyView);
            for (View root : roots) {
                row = findRow(root);
                if (row != null) break;
            }
            // The sheet draws its rows' text itself (no TextView or description): Watch later is the first row of
            // the newest window's list, the one the first tap checked.
            if (row == null && roots.length > 1 && roots[roots.length - 1] != anyView.getRootView()) {
                row = firstListRow(roots[roots.length - 1]);
            }
            if (row != null) {
                Logger.printDebug(() -> "YouTube Extras: unchecking Watch later in the sheet");
                row.performClick();
            } else if (tries < 20) {
                uncheckWatchLater(anyView, tries + 1);
            }
        }, 200);
    }

    private static View[] rootViews(View anyView) {
        try {
            Class<?> wmg = Class.forName("android.view.WindowManagerGlobal");
            Object g = wmg.getMethod("getInstance").invoke(null);
            String[] names = (String[]) wmg.getMethod("getViewRootNames").invoke(g);
            View[] out = new View[names.length];
            for (int i = 0; i < names.length; i++) out[i] = (View) wmg.getMethod("getRootView", String.class).invoke(g, names[i]);
            return out;
        } catch (Throwable t) {
            return new View[]{anyView.getRootView()};
        }
    }

    private static View firstListRow(View v) {
        if (v instanceof ViewGroup g) {
            if (g.getClass().getName().endsWith("RecyclerView")) {
                for (int i = 0; i < g.getChildCount(); i++) {
                    View c = clickableWithoutDescription(g.getChildAt(i));
                    if (c != null) return c;
                }
                return null;
            }
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = firstListRow(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }

    private static View clickableWithoutDescription(View v) {
        if (v.isClickable()) return desc(v).isEmpty() ? v : null;
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                View c = clickableWithoutDescription(g.getChildAt(i));
                if (c != null) return c;
            }
        }
        return null;
    }

    /** The clickable row whose subtree names Watch later (by text or description). */
    private static View selectedWatchLater(View root) {
        View row = findRow(root);
        if (row == null || !row.isShown()) return null;
        String d = desc(row);
        boolean said = (d.contains("selected") && !d.contains("not selected") && !d.contains("unselected"))
                || (d.contains("seleccionad") && !d.contains("no seleccionad"));
        boolean on = said || row.isSelected()
                || (row instanceof android.widget.Checkable c && c.isChecked());
        return on ? row : null;
    }

    private static View findRow(View v) {
        if (v == null) return null;
        String d = desc(v);
        String text = v instanceof android.widget.TextView tv && tv.getText() != null ? tv.getText().toString().toLowerCase(Locale.ROOT) : "";
        boolean names = isOneOf(d, WATCH_LATER, true) || isOneOf(text, WATCH_LATER, false);
        if (names) {
            View c = v;
            while (c != null && !c.isClickable()) c = c.getParent() instanceof View p ? p : null;
            return c;
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = findRow(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }

    /** The card menu Morphe's card layout last read for its save button (the method's argument, same thread). */
    private static Object lastMenu;

    /** Injection point, at the start of Morphe's findWatchLaterCommand: the card's menu. */
    public static void rememberMenu(Object menu) {
        lastMenu = menu;
    }

    private static final int ICON_ADD_TO_PLAYLIST = 46;
    private static final int ICON_PLAYLIST_ADD = 211;
    private static final String[] MENU_SAVE_TEXT = {"save to playlist", "guardar en playlist", "guardar en una playlist",
            "guardar en lista", "añadir a playlist", "añadir a lista", "agregar a playlist", "agregar a lista"};

    /**
     * Injection point, on the command Morphe's feed card save button runs (the menu's Save to Watch later): with the
     * option on, the button opens Save to... for the card's video instead. The sheet with thumbnails (the one the watch
     * page's Save opens) comes from the card menu's own Save to playlist command; the text list (the older dialog) from
     * an add-to-playlist command built here, which is also the fallback where the menu has no such item.
     */
    public static Object cardSaveCommand(Object command) {
        if (command == null) return null;
        try {
            return command.getClass().getName().startsWith("app.morphe.extension.shared.innertube.queue.")
                    ? SharedQueue.card(command) : OldQueue.card(command);
        } catch (Throwable t) {
            Logger.printDebug(() -> "YouTube Extras: card save command kept: " + t);
            return command;
        }
    }

    /** Morphe Patches up to 2.4.0-dev.1 (stable 2.3.0): the queue protos in the YouTube extension. */
    private static final class OldQueue {
        private static String text(app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer.Text t) {
            if (t == null) return "";
            StringBuilder b = new StringBuilder(t.getSimpleText());
            for (var r : t.getRunsList()) b.append(r.getText());
            return b.toString().toLowerCase(Locale.ROOT).trim();
        }

        private static boolean isSaveToPlaylist(app.morphe.extension.youtube.innertube.IconOuterClass.Icon icon,
                                                app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer.Text t) {
            int type = icon == null ? -1 : icon.getYtIconTypeValue();
            if (type == ICON_ADD_TO_PLAYLIST || type == ICON_PLAYLIST_ADD) return true;
            String s = text(t);
            for (String m : MENU_SAVE_TEXT) if (s.startsWith(m)) return true;
            return false;
        }

        /** The item's command where the item is Save to playlist (and has a command), else null. */
        private static app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer.NavigationEndpoint pick(
                app.morphe.extension.youtube.innertube.IconOuterClass.Icon icon,
                app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer.Text text,
                app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer.NavigationEndpoint endpoint) {
            return isSaveToPlaylist(icon, text) && endpoint.getSerializedSize() > 0 ? endpoint : null;
        }

        /** The card menu's own Save to playlist command, which opens the sheet with thumbnails, or null. */
        private static app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer.NavigationEndpoint menuSaveCommand() {
            if (!(lastMenu instanceof app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer.MenuRenderer menu)) return null;
            for (var item : menu.getItemsList()) {
                var found = item.hasMenuServiceItemRenderer() ? pick(item.getMenuServiceItemRenderer().getIcon(),
                        item.getMenuServiceItemRenderer().getText(), item.getMenuServiceItemRenderer().getServiceEndpoint())
                        : item.hasMenuNavigationItemRenderer() ? pick(item.getMenuNavigationItemRenderer().getIcon(),
                        item.getMenuNavigationItemRenderer().getText(), item.getMenuNavigationItemRenderer().getNavigationEndpoint())
                        : item.hasMenuConditionalServiceItemRenderer() ? pick(item.getMenuConditionalServiceItemRenderer().getIcon(),
                        item.getMenuConditionalServiceItemRenderer().getText(), item.getMenuConditionalServiceItemRenderer().getServiceEndpoint())
                        : item.hasMenuConditionalNavigationItemRenderer() ? pick(item.getMenuConditionalNavigationItemRenderer().getIcon(),
                        item.getMenuConditionalNavigationItemRenderer().getText(), item.getMenuConditionalNavigationItemRenderer().getNavigationEndpoint())
                        : null;
                if (found != null) return found;
            }
            return null;
        }

        static Object card(Object command) {
            try {
                if (!XSettings.SAVE_OPENS_CHOOSER.get()
                        || !(command instanceof app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer.NavigationEndpoint e)) {
                    return command;
                }
                var edit = e.getPlaylistEditEndpoint();
                String id = edit.getActionsCount() > 0 ? edit.getActions(0).getAddedVideoId() : null;
                if (id == null || id.isEmpty()) return command;
                if (!"list".equals(XSettings.SAVE_STYLE.get())) {
                    var sheet = menuSaveCommand();
                    if (sheet != null) {
                        if (XSettings.DEBUG.get()) Logger.printDebug(() -> "YouTube Extras: card save button opens the Save to sheet for " + id);
                        return sheet;
                    }
                }
                if (XSettings.DEBUG.get()) Logger.printDebug(() -> "YouTube Extras: card save button opens the Save to list for " + id);
                return app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer.NavigationEndpoint.newBuilder()
                        .setAddToPlaylistEndpoint(app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer
                                .AddToPlaylistEndpoint.newBuilder().setVideoId(id))
                        .build();
            } catch (Throwable t) {
                Logger.printDebug(() -> "YouTube Extras: card save command kept: " + t);
                return command;
            }
        }
    }

    /** Morphe Patches 2.4.0-dev.12 on (YouTube 21.47.483): the queue protos moved to the shared-YouTube extension. Only the copy whose classes the app holds is ever loaded. */
    private static final class SharedQueue {
        private static String text(app.morphe.extension.shared.innertube.queue.PlaylistQueueRenderer.Text t) {
            if (t == null) return "";
            StringBuilder b = new StringBuilder(t.getSimpleText());
            for (var r : t.getRunsList()) b.append(r.getText());
            return b.toString().toLowerCase(Locale.ROOT).trim();
        }

        private static boolean isSaveToPlaylist(app.morphe.extension.shared.innertube.IconOuterClass.Icon icon,
                                                app.morphe.extension.shared.innertube.queue.PlaylistQueueRenderer.Text t) {
            int type = icon == null ? -1 : icon.getYtIconTypeValue();
            if (type == ICON_ADD_TO_PLAYLIST || type == ICON_PLAYLIST_ADD) return true;
            String s = text(t);
            for (String m : MENU_SAVE_TEXT) if (s.startsWith(m)) return true;
            return false;
        }

        /** The item's command where the item is Save to playlist (and has a command), else null. */
        private static app.morphe.extension.shared.innertube.queue.PlaylistQueueRenderer.NavigationEndpoint pick(
                app.morphe.extension.shared.innertube.IconOuterClass.Icon icon,
                app.morphe.extension.shared.innertube.queue.PlaylistQueueRenderer.Text text,
                app.morphe.extension.shared.innertube.queue.PlaylistQueueRenderer.NavigationEndpoint endpoint) {
            return isSaveToPlaylist(icon, text) && endpoint.getSerializedSize() > 0 ? endpoint : null;
        }

        /** The card menu's own Save to playlist command, which opens the sheet with thumbnails, or null. */
        private static app.morphe.extension.shared.innertube.queue.PlaylistQueueRenderer.NavigationEndpoint menuSaveCommand() {
            if (!(lastMenu instanceof app.morphe.extension.shared.innertube.queue.PlaylistQueueRenderer.MenuRenderer menu)) return null;
            for (var item : menu.getItemsList()) {
                var found = item.hasMenuServiceItemRenderer() ? pick(item.getMenuServiceItemRenderer().getIcon(),
                        item.getMenuServiceItemRenderer().getText(), item.getMenuServiceItemRenderer().getServiceEndpoint())
                        : item.hasMenuNavigationItemRenderer() ? pick(item.getMenuNavigationItemRenderer().getIcon(),
                        item.getMenuNavigationItemRenderer().getText(), item.getMenuNavigationItemRenderer().getNavigationEndpoint())
                        : item.hasMenuConditionalServiceItemRenderer() ? pick(item.getMenuConditionalServiceItemRenderer().getIcon(),
                        item.getMenuConditionalServiceItemRenderer().getText(), item.getMenuConditionalServiceItemRenderer().getServiceEndpoint())
                        : item.hasMenuConditionalNavigationItemRenderer() ? pick(item.getMenuConditionalNavigationItemRenderer().getIcon(),
                        item.getMenuConditionalNavigationItemRenderer().getText(), item.getMenuConditionalNavigationItemRenderer().getNavigationEndpoint())
                        : null;
                if (found != null) return found;
            }
            return null;
        }

        static Object card(Object command) {
            try {
                if (!XSettings.SAVE_OPENS_CHOOSER.get()
                        || !(command instanceof app.morphe.extension.shared.innertube.queue.PlaylistQueueRenderer.NavigationEndpoint e)) {
                    return command;
                }
                var edit = e.getPlaylistEditEndpoint();
                String id = edit.getActionsCount() > 0 ? edit.getActions(0).getAddedVideoId() : null;
                if (id == null || id.isEmpty()) return command;
                if (!"list".equals(XSettings.SAVE_STYLE.get())) {
                    var sheet = menuSaveCommand();
                    if (sheet != null) {
                        if (XSettings.DEBUG.get()) Logger.printDebug(() -> "YouTube Extras: card save button opens the Save to sheet for " + id);
                        return sheet;
                    }
                }
                if (XSettings.DEBUG.get()) Logger.printDebug(() -> "YouTube Extras: card save button opens the Save to list for " + id);
                return app.morphe.extension.shared.innertube.queue.PlaylistQueueRenderer.NavigationEndpoint.newBuilder()
                        .setAddToPlaylistEndpoint(app.morphe.extension.shared.innertube.queue.PlaylistQueueRenderer
                                .AddToPlaylistEndpoint.newBuilder().setVideoId(id))
                        .build();
            } catch (Throwable t) {
                Logger.printDebug(() -> "YouTube Extras: card save command kept: " + t);
                return command;
            }
        }
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity a) {
            try {
                hook(a);
            } catch (Throwable t) {
                Logger.printException(() -> "YouTube Extras: Save chooser hook failed", t);
            }
        }

        private void hook(Activity a) {
            View decor = a.getWindow().getDecorView();
            activityRoot = decor;
            watchWindows(decor);
            listen(decor);
        }

        /** Every 500 ms while the activity runs, listens on any new window (a sheet or dialog) the app opened. */
        private void watchWindows(View decor) {
            if (decor != activityRoot) return;
            if (XSettings.SAVE_OPENS_CHOOSER.get()) {
                View[] roots = rootViews(decor);
                if (roots.length != windowCount) {
                    windowCount = roots.length;
                    for (View r : roots) if (r != null) listen(r);
                }
            }
            Utils.runOnMainThreadDelayed(() -> watchWindows(decor), 500);
        }

        private void listen(View decor) {
            if (!HOOKED.add(decor)) return;
            if (decor != activityRoot) scan(decor);
            decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                // Also on feed cards, whose bookmark saves to Watch later at once; scans at most every 300 ms.
                if (!XSettings.SAVE_OPENS_CHOOSER.get()) return;
                long now = android.os.SystemClock.uptimeMillis();
                // A sheet's window is small and scanned at each layout; the activity's at most every 300 ms.
                if (decor == activityRoot) {
                    if (now - lastScan < 300) return;
                    lastScan = now;
                }
                scan(decor);
            });
        }

        @Override public void onActivityCreated(Activity a, Bundle b) {}
        @Override public void onActivityStarted(Activity a) {}
        @Override public void onActivityPaused(Activity a) {
            if (activityRoot == a.getWindow().getDecorView()) activityRoot = null;
        }
        @Override public void onActivityStopped(Activity a) {}
        @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        @Override public void onActivityDestroyed(Activity a) {}
    }
}
