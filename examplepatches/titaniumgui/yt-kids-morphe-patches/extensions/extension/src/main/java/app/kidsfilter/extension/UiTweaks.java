package app.kidsfilter.extension;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Screen adjustments on the main activity:
 * <ul>
 * <li>hides the bottom bar "Sign in" tab (sign-in does not work in a re-signed app);</li>
 * <li>draws "Ask a parent to add channels" over a video list that filtering left empty.</li>
 * </ul>
 * The views are looked up by resource name and checked periodically, because the app
 * creates and rebinds them at its own pace.
 */
final class UiTweaks {

    private static final long INTERVAL_MS = 500;
    private static final String EMPTY_MESSAGE = "Ask a parent to add channels";

    private static final Handler handler = new Handler(Looper.getMainLooper());
    /** Video lists currently showing the message. UI thread only. */
    private static final WeakHashMap<View, Drawable> messages = new WeakHashMap<>();

    private static final WeakHashMap<View, Boolean> watchedLists = new WeakHashMap<>();
    private static int thumbnailId;
    private static int pivotBarId;
    private static int listId;
    private static int spinnerId;

    private UiTweaks() {
    }

    static void start(Activity activity) {
        final WeakReference<Activity> reference = new WeakReference<>(activity);
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                Activity current = reference.get();
                if (current == null || current.isDestroyed()) return;
                try {
                    apply(current);
                } catch (Throwable t) {
                    KidsFilter.logError("screen adjustments failed", t);
                }
                handler.postDelayed(this, INTERVAL_MS);
            }
        }, INTERVAL_MS);
    }

    private static void apply(Activity activity) {
        thumbnailId = id(activity, "pivot_bar_thumbnail");
        pivotBarId = id(activity, "pivot_bar");
        listId = id(activity, "recycler_view");
        spinnerId = id(activity, "loading_spinner");
        walk(activity.getWindow().getDecorView());
        AllowButton.refreshWatchButton();
    }

    private static int id(Activity activity, String name) {
        return activity.getResources().getIdentifier(name, "id", activity.getPackageName());
    }

    private static void walk(View view) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (thumbnailId != 0 && view.getId() == thumbnailId) {
            hideAccountTab(view);
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        if (listId != 0 && view.getId() == listId) {
            watchPlaceholders(group);
            updateMessage(group);
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            walk(group.getChildAt(i));
        }
    }

    /**
     * The account thumbnail only exists in the account ("Sign in") tab. Hides that whole tab:
     * the ancestor that sits in the bottom bar's row (pivot_bar > row > tab).
     */
    private static void hideAccountTab(View thumbnail) {
        View item = thumbnail;
        while (item.getParent() instanceof View) {
            View parent = (View) item.getParent();
            if (parent.getParent() instanceof View
                    && ((View) parent.getParent()).getId() == pivotBarId) {
                item.setVisibility(View.GONE);
                return;
            }
            item = parent;
        }
    }

    private static void updateMessage(ViewGroup list) {
        boolean tiles = false;
        boolean loading = false;
        float minimum = 96 * list.getResources().getDisplayMetrics().density;
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            if (isLoading(child)) {
                loading = true;
            } else if (child.getHeight() >= minimum && child.getWidth() >= minimum) {
                tiles = true;
            }
        }
        // A spinner is only replaced once no further page will be requested.
        boolean show = KidsFilter.hasHiddenContent()
                && !KidsFilter.isParentModeActive()
                && !tiles
                && (!loading || KidsFilter.isPagingStopped())
                && list.getWidth() > 0 && list.getHeight() > 0;
        // Hide the placeholder behind the message. Views are recycled, so always restore.
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            child.setAlpha(show && isLoading(child) ? 0f : 1f);
        }
        Drawable current = messages.get(list);
        if (show) {
            if (current == null) {
                current = new MessageDrawable(list);
                messages.put(list, current);
                list.getOverlay().add(current);
            }
            current.setBounds(0, 0, list.getWidth(), list.getHeight());
            list.invalidate();
        } else if (current != null) {
            list.getOverlay().remove(current);
            messages.remove(list);
        }
    }

    /**
     * The next-page placeholder is a dark card around a spinner. Removes the card, leaving the
     * spinner, before it is ever drawn.
     */
    private static void watchPlaceholders(final ViewGroup list) {
        if (watchedLists.put(list, Boolean.TRUE) != null) return;
        list.getViewTreeObserver().addOnPreDrawListener(() -> {
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                if (isLoading(child)) clearCard(child);
            }
            return true;
        });
    }

    private static void clearCard(View view) {
        if (view.getId() == spinnerId) return;
        if (view.getBackground() != null) view.setBackground(null);
        if (view.getForeground() != null) view.setForeground(null);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                clearCard(group.getChildAt(i));
            }
        }
    }

    private static boolean isLoading(View child) {
        View spinner = spinnerId == 0 ? null : child.findViewById(spinnerId);
        return spinner != null && spinner.getVisibility() == View.VISIBLE;
    }

    private static final class MessageDrawable extends Drawable {
        private final TextPaint paint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
        private final int padding;

        MessageDrawable(View view) {
            paint.setColor(Color.WHITE);
            paint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 22,
                    view.getResources().getDisplayMetrics()));
            paint.setFakeBoldText(true);
            padding = (int) (32 * view.getResources().getDisplayMetrics().density);
        }

        @Override
        public void draw(Canvas canvas) {
            int width = getBounds().width() - 2 * padding;
            if (width <= 0) return;
            StaticLayout layout = StaticLayout.Builder
                    .obtain(EMPTY_MESSAGE, 0, EMPTY_MESSAGE.length(), paint, width)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .build();
            canvas.save();
            // The list's overlay moves with its scroll position.
            canvas.translate(padding, (getBounds().height() - layout.getHeight()) / 2f);
            layout.draw(canvas);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
