/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.app.Activity;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;

import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Lets tests outside this package long-press a pin. They need LongPressDownloadTest.NativeMenu as a shadow. */
public final class LongPressDownloadForTests {
    private LongPressDownloadForTests() {}

    /** The buttons a hide switch takes out, as {@link #hidesButton} names them. */
    public static final int SAVE = LongPressDownload.SAVE, SEND = LongPressDownload.SEND, SEARCH = LongPressDownload.SEARCH,
            SEND_APP = LongPressDownload.SEND_APP;

    /** True when View's full-screen picture would get its previous and next arrows. Nothing opens. */
    public static boolean viewerHasArrows() {
        return PinViewer.arrows();
    }

    /** True when the lift that opened a round menu, on no button, left it open. The menu lets go before this returns. */
    public static boolean keepsMenuOpen(Activity activity) {
        LongPressDownloadTest.Menu menu = new LongPressDownloadTest.Menu(activity);
        activity.setContentView(menu);
        menu.layout(new ArrayList<>());
        long down = SystemClock.uptimeMillis();
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500));
        menu.show(new LongPressDownloadTest.Event(Map.of("id", "123456")));
        try {
            return LongPressDownload.menuTouch(menu,
                    MotionEvent.obtain(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, 10, 10, 0)) == 1;
        } finally {
            LongPressDownload.opened(null);
        }
    }

    /** True when a long-pressed pin's menu got the Download button. */
    public static boolean addsDownloadButton() {
        LongPressDownloadTest.Menu menu = new LongPressDownloadTest.Menu(RuntimeEnvironment.getApplication());
        List<Object> buttons = new ArrayList<>();
        buttons.add(new LongPressDownloadTest.Button(menu.getContext()));
        menu.layout(buttons);
        menu.show(new LongPressDownloadTest.Event(Map.of("id", "123456")));
        return menu.items.size() != 2;
    }

    /** True when a long-pressed picture's menu got the View button. Nothing is tapped, so nothing is fetched. */
    public static boolean addsViewButton() { return adds(LongPressDownload.VIEW_TAG); }

    /** The same for the Copy button. */
    public static boolean addsCopyButton() { return adds(LongPressDownload.COPY_TAG); }

    /** The same for the Delete button, on a pin the signed-in account pinned. */
    public static boolean addsDeleteButton() { return adds(LongPressDownload.DELETE_TAG); }

    private static boolean adds(String tag) {
        int label = LongPressDownloadTest.NativeMenu.label, copyLabel = LongPressDownloadTest.NativeMenu.copyLabel;
        LongPressDownloadTest.NativeMenu.label = android.R.string.ok;
        LongPressDownloadTest.NativeMenu.copyLabel = android.R.string.copy;
        int deleteLabel = LongPressDownloadTest.NativeMenu.deleteLabel;
        LongPressDownloadTest.NativeMenu.deleteLabel = LongPressDownloadTest.DELETE;
        Object pin = Map.of("id", "123456", "images",
                Map.of("orig", Map.of("url", "https://i.pinimg.com/originals/123456.jpg")));
        LongPressDownloadTest.NativeMenu.mine.add(pin);
        try {
            LongPressDownloadTest.Menu menu = new LongPressDownloadTest.Menu(RuntimeEnvironment.getApplication());
            List<Object> buttons = new ArrayList<>();
            buttons.add(new LongPressDownloadTest.Button(menu.getContext()));
            menu.layout(buttons);
            menu.show(new LongPressDownloadTest.Event(pin));
            for (Object item : menu.items) {
                if (tag.equals(((android.view.View) item).getTag())) return true;
            }
            return false;
        } finally {
            LongPressDownloadTest.NativeMenu.label = label;
            LongPressDownloadTest.NativeMenu.copyLabel = copyLabel;
            LongPressDownloadTest.NativeMenu.deleteLabel = deleteLabel;
            LongPressDownloadTest.NativeMenu.mine.remove(pin);
        }
    }

    /** True when a long-pressed pin's menu of Save, Send, Search image and Send with an app lost the one of [kind]. */
    public static boolean hidesButton(int kind) {
        LongPressDownloadTest.Menu menu = new LongPressDownloadTest.Menu(RuntimeEnvironment.getApplication());
        List<Object> buttons = new ArrayList<>();
        for (int each : new int[]{SAVE, SEND, SEARCH, SEND_APP}) buttons.add(new LongPressDownloadTest.Button(menu.getContext(), each));
        menu.layout(buttons);
        Object button = buttons.get(kind - SAVE);
        menu.show(new LongPressDownloadTest.Event(Map.of("id", "123456")));
        return !menu.items.contains(button);
    }
}
