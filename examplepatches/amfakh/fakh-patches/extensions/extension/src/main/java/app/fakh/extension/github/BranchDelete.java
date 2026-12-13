/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.fakh.extension.shared.AppRuntime;
import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;

/**
 * Deletes branches from the branch picker. An edit button in the picker's header turns each branch's badge into a
 * check box, and a delete button asks GitHub to remove the checked ones. The Compose calls are filled in by the patch.
 */
@SuppressWarnings("unused")
public final class BranchDelete {
    private static final String TAG = "FakhBranchDelete";
    private static final String API = "https://api.github.com";
    private static final int TIMEOUT_MS = 10_000;
    static final String FEATURE = "fakh_delete_branches";
    private static final String UNCHECKED = "☐";
    private static final String DISABLED = "☒";
    private static final String CHECKED = "☑";

    // The checked branches. Used on the main thread only.
    private static final Set<String> SELECTED = new LinkedHashSet<>();
    private static final Map<Object, Select> SELECTS = new WeakHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static boolean editing;
    // Whether the next list is published even when its branches are as they were, to draw the marks again.
    private static boolean redrawNext;
    private static String owner;
    private static String repository;
    // Read when editing starts, since the picker's own list may not hold it.
    private static volatile String defaultBranch;
    private static WeakReference<BranchOrder.Picker> picker = new WeakReference<>(null);
    // The click of the app's Contribute button, which the header slot reports while it is drawn.
    private static Object contribute;
    private static Toast refusalToast;

    /** The branches deleted from here, as "owner/repository#branch": the app's cached lists still hold them. */
    private static final Set<String> GONE = Collections.synchronizedSet(new HashSet<>());

    /** A state of the app's UI toolkit that the header reads, so that it is drawn again when it is written. */
    private static Object state;
    private static int version;
    private static boolean deleting;

    private BranchDelete() {
    }

    /** The picker's view model, which the patch makes implement it. */
    public interface Source extends BranchOrder.Picker {
        /** The branch the picker was opened on. */
        String fakhCurrent();

        /** Reads the first page of branches again. */
        void fakhReload();
    }

    /** The header buttons. The patch makes it the app's composable slot. */
    public static final class Actions {
        final Object original;
        private final boolean visible;

        Actions(Object original) {
            this.original = original;
            this.visible = Features.on(FEATURE);
        }

        /** Draws the app's own buttons, then the ones of this patch. Called by Compose with the row scope. */
        public Object draw(Object scope, Object composer, Object changed) {
            // Reading the state makes the header draw again whenever the edit mode or the checked branches change.
            if (state == null) state = newState();
            readState(state);
            boolean editing = BranchDelete.editing;
            int checked = SELECTED.size();
            contribute = null;
            slot(original, scope, composer, changed);
            Object click = contribute;
            contribute = null;
            if (!visible) return null;
            if (editing) {
                // Back leaves the edit mode instead of closing the sheet.
                back(composer, new Click(BranchDelete::stopEdit));
                if (checked > 0) {
                    icon(composer, drawable("ic_trash_24"), new Click(BranchDelete::confirm), drawable("ic_trash_24"), I18n.tr("Delete"));
                }
                // The same key as the pencil: its ripple goes on across the swap instead of being cut off.
                icon(composer, drawable("ic_check_24"), new Click(BranchDelete::stopEdit), drawable("ic_pencil_24"), I18n.tr("Done"));
            } else {
                if (click != null) {
                    icon(composer, drawable("ic_git_pull_request_24"), click, drawable("ic_git_pull_request_24"), I18n.tr("Contribute"));
                }
                icon(composer, drawable("ic_pencil_24"), new Click(BranchDelete::startEdit), drawable("ic_pencil_24"), I18n.tr("Edit"));
            }
            return null;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Actions)) return false;
            Actions actions = (Actions) other;
            return actions.original == original && actions.visible == visible;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(original);
        }
    }

    /** What a row's click does. The patch makes it the app's click callback. */
    public static final class Select {
        private final Object original;

        Select(Object original) {
            this.original = original;
        }

        /** Checks the branch while editing, and otherwise picks it as the app does. */
        public Object select(Object name) {
            if (name instanceof String && tap((String) name)) return null;
            return callback(original, name);
        }
    }

    /** A button's click. The patch makes it the app's click callback. */
    public static final class Click {
        private final Runnable run;

        Click(Runnable run) {
            this.run = run;
        }

        /** Runs the click. */
        public Object invoke() {
            run.run();
            return null;
        }
    }

    // Filled in by the patch: each one calls the app's own function of that shape.

    /** Has the app's back handler call the click while this is drawn. */
    static native void back(Object composer, Object click);

    /** Draws a check box in a row, in the place of its badge. */
    public static native void drawBox(Object composer, int icon);

    /** Makes a state of the app's UI toolkit. */
    static native Object newState();

    /** Reads the state, which subscribes the code that draws to it. */
    static native void readState(Object state);

    /** Writes the state. */
    static native void setState(Object state, int value);

    /** Draws an icon button of the app's top bar. */
    static native void icon(Object composer, int icon, Object click, int key, String description);

    /** Draws the app's own button slot. */
    static native void slot(Object slot, Object scope, Object composer, Object changed);

    /** Calls the app's click callback of a row. */
    static native Object callback(Object callback, Object argument);

    /** Draws the app's Contribute button. */
    static native void contributeButton(Object a, boolean b, Object click, Object c, Object text, Object d,
                                        Object composer, int changed, int defaults);

    /**
     * Called as a picker opens: what the previous one held is dropped.
     *
     * @param opened The picker's view model.
     * @param user   The repository's owner.
     * @param name   The repository's name.
     */
    static void opened(BranchOrder.Picker opened, String user, String name) {
        picker = new WeakReference<>(opened);
        owner = user;
        repository = name;
        editing = false;
        redrawNext = false;
        SELECTED.clear();
        defaultBranch = null;
        contribute = null;
    }

    /**
     * The check box a row's badge is replaced with while editing.
     *
     * @param text The text of the badge.
     * @return The drawable of the app's check box, or 0 when the badge is the app's own.
     */
    public static int box(String text) {
        String name;
        if (CHECKED.equals(text)) name = "fakh_checkbox_on";
        else if (UNCHECKED.equals(text)) name = "fakh_checkbox_off";
        else if (DISABLED.equals(text)) name = "fakh_checkbox_disabled";
        else return 0;
        return drawable(name);
    }

    /** Whether a branch was deleted from here. */
    static boolean gone(String repository, String branch) {
        return !GONE.isEmpty() && GONE.contains(repository + "#" + branch);
    }

    /** Whether the list is published again even when its branches are as they were. */
    static boolean redraw() {
        boolean now = editing || redrawNext;
        redrawNext = false;
        return now;
    }

    /**
     * The mark of a branch's badge.
     *
     * @param name The branch's name.
     * @return A check box while editing, or null when the branch has none.
     */
    static String mark(String name) {
        if (!editing) return null;
        if (!deletable(name)) return DISABLED;
        return SELECTED.contains(name) ? CHECKED : UNCHECKED;
    }

    /**
     * The app's click callback of a row, or one that checks the branch while editing.
     *
     * @param callback The app's callback.
     * @return The callback to give the screen.
     */
    public static Object select(Object callback) {
        if (callback instanceof Select) return callback;
        Select select = SELECTS.get(callback);
        if (select == null) {
            select = new Select(callback);
            SELECTS.put(callback, select);
        }
        return select;
    }

    /**
     * The app's header slot, with the buttons of this patch after it.
     *
     * @param slot The app's slot.
     * @return The slot to give the screen, which differs from the last one when the buttons change.
     */
    public static Object actions(Object slot) {
        return new Actions(slot instanceof Actions ? ((Actions) slot).original : slot);
    }

    /**
     * Stands in for the app's Contribute button: a header icon opens the same screen, so the button is left out.
     * The arguments are the ones of the app's button.
     */
    public static void drawContribute(Object a, boolean b, Object click, Object c, Object text, Object d,
                                      Object composer, int changed, int defaults) {
        if (Features.on(FEATURE)) {
            contribute = click;
        } else {
            contributeButton(a, b, click, c, text, d, composer, changed, defaults);
        }
    }

    /** A branch can be deleted unless GitHub or the picker needs it. */
    private static boolean deletable(String name) {
        return refusal(name) == null;
    }

    /** Why a branch cannot be deleted, or null when it can. */
    private static String refusal(String name) {
        BranchOrder.Picker open = picker.get();
        if (name.equals(defaultBranch)) return "Unable to delete the default branch";
        if (open instanceof Source && name.equals(((Source) open).fakhCurrent())) return "Unable to delete the active branch";
        if (BranchOrder.PINNED.contains(name)) return "Unable to delete a pinned branch";
        return null;
    }

    /**
     * A fill of the branch name's chip: gray while editing for a branch that cannot be deleted.
     *
     * @param name     The branch's name.
     * @param original The chip's own color, as the app packs a color.
     * @return The color to draw.
     */
    public static long chipFill(String name, long original) {
        return editing && !deletable(name) ? gray(true, original) : original;
    }

    /** The color of the text of that chip, gray in the same case. */
    public static long chipText(String name, long original) {
        return editing && !deletable(name) ? gray(false, original) : original;
    }

    /**
     * The text style of a branch name's chip: gray while editing for a branch that cannot be deleted.
     *
     * @param name  The branch's name.
     * @param style The chip's own text style.
     * @return The style to draw.
     */
    public static Object chipStyle(String name, Object style) {
        return editing && !deletable(name) ? restyle(style, gray(false, 0L)) : style;
    }

    /** Has the style's text color replaced. */
    static native Object restyle(Object style, long color);

    private static long gray(boolean fill, long original) {
        Application application = AppRuntime.application();
        boolean night = (application.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        String color = fill ? (night ? "gray_750" : "gray_200") : "textTertiary";
        int id = application.getResources().getIdentifier(color, "color", application.getPackageName());
        // A color is packed with its channels in the high half and the color space (sRGB) in the low one.
        return id == 0 ? original : ((long) application.getColor(id)) << 32;
    }

    private static boolean tap(String name) {
        if (!editing) return false;
        String refusal = refusal(name);
        if (refusal != null) {
            // The next refusal replaces the one still showing instead of waiting behind it.
            if (refusalToast != null) refusalToast.cancel();
            refusalToast = Toast.makeText(AppRuntime.application(), I18n.tr(refusal), Toast.LENGTH_SHORT);
            refusalToast.show();
            return true;
        }
        if (!SELECTED.remove(name)) SELECTED.add(name);
        refresh();
        return true;
    }

    private static void refresh() {
        if (state == null) state = newState();
        setState(state, ++version);
        BranchOrder.Picker open = picker.get();
        if (open != null) open.fakhRefresh();
    }

    private static void startEdit() {
        editing = true;
        SELECTED.clear();
        String token = NativeAssetDownload.token(Uri.parse(API));
        String user = owner;
        String name = repository;
        if (token != null && defaultBranch == null) {
            new Thread(() -> {
                try {
                    String answer = BranchOrder.request(API + "/repos/" + Uri.encode(user) + "/" + Uri.encode(name), token, null);
                    if (answer == null) return;
                    defaultBranch = new org.json.JSONObject(answer).optString("default_branch", null);
                    MAIN.post(BranchDelete::refresh);
                } catch (Exception error) {
                    android.util.Log.w(TAG, "Default branch of " + name, error);
                }
            }).start();
        }
        refresh();
    }

    private static void stopEdit() {
        editing = false;
        redrawNext = true;
        SELECTED.clear();
        refresh();
    }

    private static void confirm() {
        Activity activity = top();
        if (activity == null || SELECTED.isEmpty() || deleting) return;
        List<String> names = new ArrayList<>(SELECTED);
        String title = names.size() == 1 ? I18n.f("Delete %1$s?", names.get(0))
                : I18n.f("Delete %1$s branches?", String.valueOf(names.size()));
        ChoiceSheets.confirmDelete(activity, ChoiceSheets.colors(activity), title,
                new String[0], null, I18n.tr("Delete"),
                () -> delete(activity, names));
    }

    private static void delete(Context context, List<String> names) {
        String token = NativeAssetDownload.token(Uri.parse(API));
        if (token == null) return;
        deleting = true;
        Toast.makeText(context, names.size() == 1 ? I18n.f("Deleting %1$s…", names.get(0))
                : I18n.f("Deleting %1$s branches…", String.valueOf(names.size())), Toast.LENGTH_SHORT).show();
        String user = owner;
        String name = repository;
        new Thread(() -> {
            List<String> failed = new ArrayList<>();
            for (String branch : names) {
                try {
                    if (remove(user, name, branch, token)) GONE.add(user + "/" + name + "#" + branch);
                    else failed.add(branch);
                } catch (IOException error) {
                    android.util.Log.w(TAG, "Delete " + branch, error);
                    failed.add(branch);
                }
            }
            MAIN.post(() -> {
                deleting = false;
                String message = failed.isEmpty()
                        ? names.size() == 1 ? I18n.f("Deleted %1$s", names.get(0))
                        : I18n.f("Deleted %1$s branches", String.valueOf(names.size()))
                        : I18n.f("Could not delete %1$s", String.join(", ", failed));
                Toast.makeText(context, message, Toast.LENGTH_LONG).show();
                BranchOrder.Picker open = picker.get();
                // A branch of another repository's picker is not listed here.
                if (open instanceof Source && name.equals(repository)) {
                    SELECTED.clear();
                    editing = false;
                    redrawNext = true;
                    refresh();
                    ((Source) open).fakhReload();
                }
            });
        }).start();
    }

    /** Asks GitHub to delete one branch. */
    private static boolean remove(String user, String name, String branch, String token) throws IOException {
        StringBuilder path = new StringBuilder(API + "/repos/" + Uri.encode(user) + "/" + Uri.encode(name)
                + "/git/refs/heads");
        for (String part : branch.split("/")) path.append('/').append(Uri.encode(part));
        HttpURLConnection connection = (HttpURLConnection) new URL(path.toString()).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestMethod("DELETE");
        connection.setRequestProperty("Authorization", "Bearer " + token);
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        try {
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_NO_CONTENT) android.util.Log.w(TAG, "HTTP " + code + " for " + branch);
            return code == HttpURLConnection.HTTP_NO_CONTENT;
        } finally {
            connection.disconnect();
        }
    }

    /** The screen the user is on, which the confirmation opens over. */
    private static Activity top() {
        try {
            Object thread = Class.forName("android.app.ActivityThread").getMethod("currentActivityThread").invoke(null);
            Field activities = thread.getClass().getDeclaredField("mActivities");
            activities.setAccessible(true);
            for (Object record : ((Map<?, ?>) activities.get(thread)).values()) {
                Field paused = record.getClass().getDeclaredField("paused");
                paused.setAccessible(true);
                if (paused.getBoolean(record)) continue;
                Field activity = record.getClass().getDeclaredField("activity");
                activity.setAccessible(true);
                return (Activity) activity.get(record);
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            android.util.Log.w(TAG, "Screen", error);
        }
        return null;
    }

    private static int drawable(String name) {
        Application application = AppRuntime.application();
        return application.getResources().getIdentifier(name, "drawable", application.getPackageName());
    }
}
