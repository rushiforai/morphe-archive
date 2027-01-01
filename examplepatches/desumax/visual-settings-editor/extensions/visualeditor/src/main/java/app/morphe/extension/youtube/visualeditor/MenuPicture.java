/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.visualeditor;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewTreeObserver;
import android.view.Window;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * The editor's menu as it last stood, kept as a picture. The settings screen the editor opens over wears it, so
 * Android's own opening motion brings the menu in at once, where an empty screen came in and stayed until the page
 * was loaded. The page then takes its place without a motion of its own. After an update the last build's picture still
 * serves, once: the menu rests a moment later and a new one is taken. No picture that fits (the first visit, another
 * theme or screen size): the editor opens as it did, empty screen first.
 */
final class MenuPicture {
    private static final String FOLDER = "visual_editor_menu", LOOK = "menu_look";
    /** The longest the first frame waits for the picture (reading takes about 30 ms, beside the making of the screen). */
    private static final long READ_MS = 200;
    /** The screen under the editor that wears the picture now; null: none does. */
    @Nullable private static volatile View wearer;
    /** A tap on the picture, which the page gets once it is there. */
    @Nullable private static float[] tap;
    private static float downX, downY;
    /** The picture on its way (its screen and look); "": none. Only the latest asked for is kept. */
    private static volatile String asked = "";

    private MenuPicture() {
    }

    /** (not the cache: a phone short of room empties that, and the next opening began with an empty screen again) */
    private static File folder(Activity activity) {
        File folder = new File(activity.getNoBackupFilesDir(), FOLDER), before = new File(activity.getCacheDir(), FOLDER);
        if (before.exists() && !folder.exists()) before.renameTo(folder); // (up to 0.1.57)
        return folder;
    }

    /** Named after everything the page's look depends on that the page itself does not tell (see take), this build first. */
    private static File file(Activity activity) throws Exception {
        long build = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).lastUpdateTime;
        return new File(folder(activity), build + screen(activity));
    }

    /** The picture there is for this theme and screen, of whichever build; null: none. */
    @Nullable
    private static File kept(Activity activity) {
        String screen = screen(activity);
        File[] all = folder(activity).listFiles((folder, name) -> name.endsWith(screen));
        return all == null || all.length == 0 ? null : all[0]; // (take keeps one of each)
    }

    static String screen(Activity activity) {
        Configuration c = activity.getResources().getConfiguration();
        return "_" + c.screenWidthDp + "x" + c.screenHeightDp + "_" + c.densityDpi + "_" + c.fontScale
                + "_" + Integer.toHexString(WebEditorDialog.themeBackground(activity)) + "_" + c.getLocales().toLanguageTags().hashCode()
                + (WebEditorDialog.statusBarHidden() ? "_nobar" : "") + ".png";
    }

    /** This screen's picture goes; those of other themes and sizes stay (the first dark evening threw the light one away, Dec 31). */
    static void drop(Activity activity) {
        asked = "";
        deleteAll(folder(activity), screen(activity), null);
    }

    private static String design(String look) {
        return look.substring(0, Math.max(0, look.indexOf('|')));
    }

    static boolean shown() {
        return wearer != null;
    }

    /** The settings screen is being made and the editor will open over it. */
    @SuppressLint("ClickableViewAccessibility")
    static void show(Activity activity) throws Exception {
        File file = kept(activity);
        if (file == null) return;
        View decor = activity.getWindow().getDecorView();
        tap = null;
        wearer = decor;
        // Read while the rest of the screen is made, and put on before its first frame: Android's motion starts with that
        // one, and the next came only after the editor's window was made (filmed: an empty screen for 0.7 s).
        FutureTask<Bitmap> read = new FutureTask<>(() -> BitmapFactory.decodeFile(file.getPath()));
        Utils.runOnBackgroundThread(read);
        decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                decor.getViewTreeObserver().removeOnPreDrawListener(this);
                if (wearer != decor) return true;
                Bitmap picture = null;
                try {
                    picture = read.get(READ_MS, TimeUnit.MILLISECONDS);
                } catch (Exception ex) {
                    Logger.printDebug(() -> "Visual editor: the menu's picture was not read (" + ex + ")");
                }
                if (picture != null) {
                    decor.setBackground(new BitmapDrawable(activity.getResources(), picture));
                } else if (!read.isDone()) { // a busy phone: a moment late is still sooner than the page
                    Utils.runOnBackgroundThread(() -> {
                        Bitmap late = null;
                        try {
                            late = read.get();
                        } catch (Exception ignored) {
                        }
                        Bitmap found = late;
                        Utils.runOnMainThread(() -> {
                            if (wearer != decor) return;
                            if (found != null) decor.setBackground(new BitmapDrawable(activity.getResources(), found));
                            else file.delete(); // (the page was told of a picture: it stands at once over the empty screen)
                        });
                    });
                } else { // the page grows in as without a picture
                    file.delete();
                    takeOff(WebEditorDialog.themeBackground(activity));
                }
                return true;
            }
        });
        decor.setOnTouchListener((v, e) -> touch(v, e));
    }

    /** A finger on the picture: only a tap is kept. Also from the editor's window, which is over it, unseen, while its page loads. */
    static boolean touch(View on, MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
            downX = e.getX();
            downY = e.getY();
        } else if (e.getActionMasked() == MotionEvent.ACTION_UP
                && Math.hypot(e.getX() - downX, e.getY() - downY) < ViewConfiguration.get(on.getContext()).getScaledTouchSlop()) {
            tap = new float[]{e.getX(), e.getY()};
        }
        return true;
    }

    /** The page is in: the tap made on the picture meanwhile goes to it. */
    static void passTap(View page) {
        float[] at = tap;
        tap = null;
        if (at == null) return;
        int[] corner = new int[2];
        page.getLocationInWindow(corner);
        long now = SystemClock.uptimeMillis();
        for (int action : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP}) {
            MotionEvent e = MotionEvent.obtain(now, now + (action == MotionEvent.ACTION_UP ? 40 : 0), action, at[0] - corner[0], at[1] - corner[1], 0);
            page.dispatchTouchEvent(e);
            e.recycle();
        }
    }

    /** The kept pictures go, but for this one: those of this screen, or all of them (null). */
    private static void deleteAll(File folder, @Nullable String screen, @Nullable File but) {
        File[] all = folder.listFiles((in, name) -> name.endsWith(screen == null ? ".png" : screen) && (but == null || !name.equals(but.getName())));
        if (all != null) for (File f : all) f.delete();
    }

    /** The editor covers the screen, or no editor came: the picture goes. */
    static void takeOff(int background) {
        View on = wearer;
        wearer = null;
        tap = null;
        if (on == null) return;
        on.setOnTouchListener(null);
        on.setBackgroundColor(background);
    }

    /**
     * The menu rests and looks like this (the page's text of all that can change in it): its picture is kept, unless
     * the one there already looks so. An empty look: the menu has another design since, so the kept pictures go.
     */
    static void take(Activity activity, Window window, String look, BooleanSupplier untouched) {
        try {
            SharedPreferences prefs = activity.getSharedPreferences(WebEditorDialog.PREFS, Context.MODE_PRIVATE);
            File file = file(activity);
            String screen = screen(activity), was = prefs.getString(LOOK + screen, null), mine = screen + look;
            if (look.isEmpty()) {
                asked = "";
                deleteAll(folder(activity), null, null);
                return;
            }
            if (mine.equals(asked)) return; // (a short visit after another: the first one's is still being written)
            asked = "";
            if (file.exists() && look.equals(was)) return;
            asked = mine;
            // One for each theme and screen: a phone that turns dark in the evening has one for then too. Another design
            // since the last one here (the look begins with it): the others still show the old one.
            String only = was == null || design(look).equals(design(was)) ? screen : null;
            View decor = window.getDecorView();
            Bitmap picture = Bitmap.createBitmap(decor.getWidth(), decor.getHeight(), Bitmap.Config.ARGB_8888);
            PixelCopy.request(window, picture, result -> {
                if (result != PixelCopy.SUCCESS || !untouched.getAsBoolean()) { // (a finger came down: a pressed card is not the menu at rest)
                    if (mine.equals(asked)) asked = "";
                    return;
                }
                Utils.runOnBackgroundThread(() -> {
                    synchronized (MenuPicture.class) { try {
                        File folder = file.getParentFile(), half = new File(folder, "new");
                        folder.mkdirs();
                        try (FileOutputStream out = new FileOutputStream(half)) {
                            picture.compress(Bitmap.CompressFormat.PNG, 100, out);
                        }
                        if (!mine.equals(asked)) return; // (a newer one is on its way, or the menu changed)
                        if (!half.renameTo(file)) return;
                        prefs.edit().putString(LOOK + screen, look).apply();
                        deleteAll(folder, only, file); // (last: an opening just now finds the old one)
                    } catch (Throwable ex) {
                        Logger.printDebug(() -> "Visual editor: the menu's picture was not kept (" + ex + ")");
                    } finally {
                        if (mine.equals(asked)) asked = "";
                    } }
                });
            }, new Handler(Looper.getMainLooper()));
        } catch (Throwable ex) { // no memory for it, or no surface: the next opening is the plain one
            asked = "";
            Logger.printDebug(() -> "Visual editor: no picture of the menu (" + ex + ")");
        }
    }
}
