/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.graphics.Bitmap;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayDeque;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.ui.PinPageArrows;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.ResourceType;
import app.hushpinterest.extension.shared.ResourceUtils;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * The full screen button on a pin page (#48): the shown pin's picture, full screen in View. A
 * sideways swipe there turns the page's own pager under the viewer and shows the pin it comes to,
 * passing over videos, so closing lands on the last pin seen. Pinterest loads a page's pin when the
 * page comes up, so a pin that isn't there yet is waited for a moment. A page that never gets one
 * turns the pager back to where the swipe began.
 */
public final class PinPageViewer {
    private PinPageViewer() {}

    /** The id a fragment is tagged on its own view with, an androidx name that stays. */
    static final String TAG = "fragment_container_view_tag";
    /** How far over the pager its screen's own view can sit. */
    private static final int UP = 3;
    /** How long a page may take to load its pin, and how often it's asked. */
    static final int WAIT_MS = 3000;
    static final int POLL_MS = 100;
    /** How many videos and pages without a pin one swipe passes over. */
    static final int MOST_PASSED = 8;
    /** Views looked at for the page's picture before it opens without one. */
    private static final int MOST_VIEWS = 400;
    /** How far a picture's shape may be off the pin's own and still be the pin's. */
    private static final float SHAPE = 0.05f;

    /** What {@link #pin} answers for a page of some other kind. */
    private static final Object NOT_A_PIN = new Object();

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** The tag's id for a test, whose resources don't have it. */
    static int tagForTests;

    /** The button's tap, with its pager and the view the pager's [screen] built. */
    public static void open(@Nullable View screen, ViewGroup pager) {
        Object pages = pages(screen, pager);
        Object front = pages == null ? null : front(pages);
        Object pin = front == null ? null : pin(front);
        PinMedia.Resolution media = pin == null || pin == NOT_A_PIN ? null : PinMedia.resolve(pin);
        if (!PinViewer.offered(media)) {
            boolean video = media != null && PinMedia.kind(media) == PinMedia.Kind.VIDEO;
            counted(video ? "full screen asked for on a video"
                    : pages == null ? "full screen found no pin pages" : "full screen found no pin on its page");
            Utils.showToastShort(video ? L10n.t("Full screen shows pictures only, not videos.")
                    : L10n.t("Couldn't open this pin."));
            return;
        }
        Page page = new Page(pages, pager);
        if (PinViewer.fromPage(pin, pager.getContext(), page.preview(pin), page)) counted("full screen opened from a pin page");
    }

    private static void counted(String what) {
        HookStatus.counted(FamilyNames.SWIPE_TO_CLOSE_PINS, what);
    }

    /**
     * The screen that holds the pin pages: the first one tagged on [screen], on [pager] or on a view
     * right over it that can say which page is in front. Null when there's none.
     */
    @Nullable
    private static Object pages(@Nullable View screen, View pager) {
        int tag = tag(pager);
        if (tag == 0) return null;
        Object own = screen == null ? null : screen.getTag(tag);
        if (method(own, "getActiveFragment") != null) return own;
        View at = pager;
        for (int up = 0; up <= UP && at != null; up++) {
            Object tagged = at.getTag(tag);
            if (method(tagged, "getActiveFragment") != null) return tagged;
            ViewParent parent = at.getParent();
            at = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    private static int tag(View view) {
        return tagForTests != 0 ? tagForTests : ResourceUtils.getIdentifier(view.getContext(), ResourceType.ID, TAG);
    }

    /** The page in front, or null while the pager has none. */
    @Nullable
    private static Object front(Object pages) {
        return ask(pages, "getActiveFragment");
    }

    /** [page]'s pin, null while it isn't loaded, or {@link #NOT_A_PIN} for a page that has none. */
    @Nullable
    private static Object pin(Object page) {
        return method(page, "getPin") == null ? NOT_A_PIN : ask(page, "getPin");
    }

    @Nullable
    private static Method method(@Nullable Object target, String name) {
        if (target == null) return null;
        try {
            return target.getClass().getMethod(name);
        } catch (NoSuchMethodException none) {
            return null;
        }
    }

    @Nullable
    private static Object ask(Object target, String name) {
        Method method = method(target, name);
        if (method == null) return null;
        try {
            method.setAccessible(true);
            return method.invoke(target);
        } catch (IllegalAccessException | InvocationTargetException | RuntimeException failure) {
            HookStatus.threw(FamilyNames.SWIPE_TO_CLOSE_PINS, "read the pin page in front", failure);
            return null;
        }
    }

    /** One pin page's pager as the viewer's pins. */
    static final class Page implements PinViewer.Pins {
        private final Object pages;
        private final ViewGroup pager;
        @Nullable private Ask asking;

        Page(Object pages, ViewGroup pager) {
            this.pages = pages;
            this.pager = pager;
        }

        @Override
        public void next(String id, int step, PinViewer.Found found) {
            left();
            asking = new Ask(step < 0 ? -1 : 1, found);
            asking.turn();
        }

        /**
         * A copy of the picture the page in front shows, the largest one on it in the pin's own
         * shape. Null when none is, as while it loads.
         */
        @Override
        @Nullable
        public Bitmap preview(@Nullable Object pin) {
            try {
                View page = view(front(pages));
                ImageView largest = page == null ? null : picture(page, PinFacts.imageSize(pin));
                return largest == null ? null
                        : GridDownloads.copyOf(largest.getDrawable(), largest.getResources(), PinViewer.PREVIEW_SIDE);
            } catch (RuntimeException failure) {
                HookStatus.threw(FamilyNames.SWIPE_TO_CLOSE_PINS, "copy the pin page's picture", failure);
                return null;
            }
        }

        /** A swipe that's still looking when the viewer closes leaves the pin the viewer showed. */
        @Override
        public void left() {
            Ask was = asking;
            asking = null;
            if (was != null) was.back();
        }

        /** The child of the pager [front] built, or null. */
        @Nullable
        private View view(@Nullable Object front) {
            int tag = tag(pager);
            if (front == null || tag == 0) return null;
            for (int i = 0; i < pager.getChildCount(); i++) {
                View child = pager.getChildAt(i);
                if (child.getTag(tag) == front) return child;
            }
            return null;
        }

        @Nullable
        private static ImageView picture(View page, @Nullable int[] size) {
            ImageView largest = null;
            float largestArea = 0;
            ArrayDeque<View> pending = new ArrayDeque<>();
            pending.add(page);
            for (int looked = 0; looked < MOST_VIEWS && !pending.isEmpty(); looked++) {
                View view = pending.removeFirst();
                if (view.getVisibility() != View.VISIBLE) continue;
                if (view instanceof ImageView) {
                    RectF at = PinchZoom.onScreen((ImageView) view);
                    float area = at == null || !shaped(((ImageView) view).getDrawable(), size) ? 0 : at.width() * at.height();
                    if (area > largestArea) {
                        largest = (ImageView) view;
                        largestArea = area;
                    }
                } else if (view instanceof ViewGroup) {
                    ViewGroup group = (ViewGroup) view;
                    for (int i = 0; i < group.getChildCount(); i++) pending.addLast(group.getChildAt(i));
                }
            }
            return largest;
        }

        /** True when [drawn] has the shape of a [size] picture, or there's no size to go by. */
        private static boolean shaped(Drawable drawn, @Nullable int[] size) {
            if (size == null || size.length != 2 || size[0] <= 0 || size[1] <= 0) return true;
            float own = (float) size[0] / size[1];
            float shown = (float) drawn.getIntrinsicWidth() / drawn.getIntrinsicHeight();
            return Math.abs(shown - own) <= own * SHAPE;
        }

        /** One swipe's way through the pager to the next picture. */
        private final class Ask implements Runnable {
            private final int direction;
            private final PinViewer.Found found;
            /** The page the swipe began on, which giving up turns back to. */
            @Nullable private final Object home = front(pages);
            private int turned;
            private int passed;
            private long until;

            Ask(int direction, PinViewer.Found found) {
                this.direction = direction;
                this.found = found;
            }

            /** Turns one page on and looks at it, or gives up where the pager can't. */
            void turn() {
                Object before = front(pages);
                // A pager Pinterest has locked scrolls neither way, but would still take the key.
                boolean locked = !pager.canScrollHorizontally(-1) && !pager.canScrollHorizontally(1);
                if (locked || !PinPageArrows.page(pager, direction)) {
                    answer(null);
                    return;
                }
                turned++;
                if (front(pages) == before) {
                    counted("full screen turned a page and saw no new one");
                    answer(null);
                    return;
                }
                until = SystemClock.uptimeMillis() + WAIT_MS;
                run();
            }

            @Override
            public void run() {
                if (asking != this) return;
                Object front = front(pages);
                Object pin = front == null ? null : pin(front);
                if (pin == null) {
                    if (SystemClock.uptimeMillis() < until) {
                        MAIN.postDelayed(this, POLL_MS);
                    } else {
                        counted("full screen gave up on a pin that didn't load");
                        answer(null);
                    }
                    return;
                }
                if (pin != NOT_A_PIN && PinViewer.offered(PinMedia.resolve(pin))) {
                    answer(pin);
                } else if (++passed > MOST_PASSED) {
                    answer(null);
                } else {
                    turn();
                }
            }

            private void answer(@Nullable Object pin) {
                asking = null;
                if (pin == null) back();
                found.found(pin);
            }

            /** Turns the pager back to the page the swipe began on. */
            void back() {
                MAIN.removeCallbacks(this);
                for (; turned > 0 && front(pages) != home; turned--) {
                    if (!PinPageArrows.page(pager, -direction)) return;
                }
            }
        }
    }
}
