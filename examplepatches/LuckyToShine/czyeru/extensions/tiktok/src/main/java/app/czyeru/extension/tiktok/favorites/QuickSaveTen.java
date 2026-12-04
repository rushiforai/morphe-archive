package app.czyeru.extension.tiktok.favorites;

import android.app.Dialog;
import android.content.res.Resources;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.tiktok.playlists.PinnedCollections;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;

/** The collections popup from holding the Favorites button: up to 15 rows, scrolling when they don't fit. */
@SuppressWarnings("unused")
public final class QuickSaveTen {
    private static final int TIKTOK_LIMIT = 3;
    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 15;
    /** Kept clear of the panel: system bars and a margin. */
    private static final int SCREEN_RESERVE_DP = 96;
    private static final int MARGIN_DP = 8;
    private static final int EDGE_DP = 40;
    private static final int STEP_DP = 5;

    private static WeakReference<Panel> active = new WeakReference<>(null);

    private QuickSaveTen() {
    }

    private static int limit() {
        if (!SettingsStatus.quickSaveTenEnabled || !Settings.QUICK_SAVE_TEN.get()) {
            return TIKTOK_LIMIT;
        }
        try {
            return Math.max(TIKTOK_LIMIT, Math.min(MAX_LIMIT, Integer.parseInt(Settings.QUICK_SAVE_COUNT.get())));
        } catch (NumberFormatException ignored) {
            return DEFAULT_LIMIT;
        }
    }

    /** In place of TikTok's take(3). */
    public static List<Object> first(Iterable<?> collections) {
        int limit = limit();
        List<Object> result = new ArrayList<>(limit);
        for (Object collection : PinnedCollections.orderDetails(collections)) {
            if (result.size() == limit) {
                break;
            }
            result.add(collection);
        }
        return result;
    }

    /** The size TikTok compares with 4 to end the panel with "see all" instead of "create new". */
    public static int sizeForSeeAll(int size) {
        return size <= limit() ? Math.min(size, TIKTOK_LIMIT) : size;
    }

    /** Every return of the panel's show, before its first layout. */
    public static void onShown(Object shown) {
        try {
            if (!Settings.QUICK_SAVE_TEN.get() || !(shown instanceof Dialog) || !((Dialog) shown).isShowing()) {
                return;
            }
            Dialog dialog = (Dialog) shown;
            Window window = dialog.getWindow();
            View content = window == null ? null : window.findViewById(android.R.id.content);
            LinearLayout rows = findRows(content);
            // A collection and its divider each take a child, and the last row takes one.
            if (rows == null || rows.getParent() instanceof ScrollView
                    || rows.getChildCount() <= 2 * TIKTOK_LIMIT + 1) {
                return;
            }

            Resources resources = rows.getResources();
            float density = resources.getDisplayMetrics().density;
            int screen = Math.round(resources.getConfiguration().screenHeightDp * density);
            int available = screen - Math.round(SCREEN_RESERVE_DP * density);
            int unspecified = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            rows.measure(unspecified, unspecified);
            int natural = rows.getMeasuredHeight();
            int height = Math.min(natural, available);

            if (natural > available) {
                ViewGroup parent = (ViewGroup) rows.getParent();
                int index = parent.indexOfChild(rows);
                ViewGroup.LayoutParams params = rows.getLayoutParams();
                params.height = available;
                ScrollView scroll = new ScrollView(rows.getContext());
                scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
                parent.removeView(rows);
                scroll.addView(rows, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                parent.addView(scroll, index, params);
                active = new WeakReference<>(new Panel(dialog, scroll, density));
                // The scroll view lives as long as the panel, and keeps its state with it.
                scroll.setTag(active.get());
            }

            // TikTok centered the full height on the button, which can leave the screen.
            WindowManager.LayoutParams attributes = window.getAttributes();
            int margin = Math.round(MARGIN_DP * density);
            int lowest = screen - Math.round(SCREEN_RESERVE_DP * density / 2) - height;
            attributes.y = Math.max(margin, Math.min(attributes.y + (natural - height) / 2, lowest));
            window.setAttributes(attributes);
        } catch (Throwable throwable) {
            Logger.printException(() -> "Quick-save panel setup failed", throwable);
        }
    }

    /** Start of the panel's touch handling, which a held finger on the Favorites button also drives. */
    public static void onTouch(Object dialog, MotionEvent event) {
        try {
            Panel panel = active.get();
            if (panel != null && panel.dialog.get() == dialog && event != null) {
                panel.onTouch(event);
            }
        } catch (Throwable throwable) {
            Logger.printException(() -> "Quick-save panel scroll failed", throwable);
        }
    }

    private static LinearLayout findRows(View view) {
        if (view instanceof LinearLayout && ((LinearLayout) view).getOrientation() == LinearLayout.VERTICAL) {
            return (LinearLayout) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                LinearLayout rows = findRows(group.getChildAt(index));
                if (rows != null) {
                    return rows;
                }
            }
        }
        return null;
    }

    /** Scrolls a panel while the finger that opened it is held near its top or bottom edge. */
    private static final class Panel implements Runnable {
        final WeakReference<Dialog> dialog;
        final WeakReference<ScrollView> scroll;
        final int edge;
        final int step;
        final long shownAt = SystemClock.uptimeMillis();
        final Rect visible = new Rect();
        final int[] onScreen = new int[2];
        MotionEvent last;
        int direction;
        boolean replaying;

        Panel(Dialog dialog, ScrollView scroll, float density) {
            this.dialog = new WeakReference<>(dialog);
            this.scroll = new WeakReference<>(scroll);
            edge = Math.round(EDGE_DP * density);
            step = Math.round(STEP_DP * density);
        }

        void onTouch(MotionEvent event) {
            if (replaying) {
                return;
            }
            // A touch that began on the panel itself scrolls it the usual way.
            ScrollView view = scroll.get();
            if (view == null || event.getActionMasked() != MotionEvent.ACTION_MOVE || event.getDownTime() >= shownAt) {
                stop();
                return;
            }
            view.getLocationOnScreen(onScreen);
            visible.set(onScreen[0], onScreen[1], onScreen[0] + view.getWidth(), onScreen[1] + view.getHeight());
            int x = (int) event.getRawX();
            int y = (int) event.getRawY();
            int next = !visible.contains(x, y) ? 0
                    : y < visible.top + edge ? -1 : y >= visible.bottom - edge ? 1 : 0;
            if (next == 0) {
                stop();
                return;
            }
            if (last != null) {
                last.recycle();
            }
            last = MotionEvent.obtain(event);
            if (direction == 0) {
                view.postOnAnimation(this);
            }
            direction = next;
        }

        void stop() {
            direction = 0;
            ScrollView view = scroll.get();
            if (view != null) {
                view.removeCallbacks(this);
            }
            if (last != null) {
                last.recycle();
                last = null;
            }
        }

        @Override
        public void run() {
            ScrollView view = scroll.get();
            Dialog panel = dialog.get();
            if (direction == 0 || last == null || view == null || panel == null || !panel.isShowing()) {
                stop();
                return;
            }
            try {
                int before = view.getScrollY();
                view.scrollBy(0, direction * step);
                if (view.getScrollY() == before) {
                    stop();
                    return;
                }
                // Another row is under the still finger now, so TikTok highlights that one.
                if (panel instanceof View.OnTouchListener) {
                    replaying = true;
                    ((View.OnTouchListener) panel).onTouch(view, last);
                }
            } catch (Throwable throwable) {
                stop();
                Logger.printException(() -> "Quick-save panel scroll failed", throwable);
                return;
            } finally {
                replaying = false;
            }
            view.postOnAnimation(this);
        }
    }
}
