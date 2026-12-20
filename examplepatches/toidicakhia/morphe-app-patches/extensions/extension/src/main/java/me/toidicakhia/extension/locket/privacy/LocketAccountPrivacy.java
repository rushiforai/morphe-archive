// Covers email / phone number values on the stock settings
// screen with opaque rects, driven by the accessibility semantics tree.
// Best effort: Compose only exposes semantics nodes while an
// accessibility service is attached, so this may be a no-op on some
// devices. Never throws.
package me.toidicakhia.extension.locket.privacy;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketAccountPrivacy {

    private static final Object TAG = new Object();
    private static final long SCAN_DEBOUNCE_MS = 150L;
    private static final Pattern EMAIL =
            Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE =
            Pattern.compile("(\\+?\\d[\\d\\s().-]{6,}\\d)");

    private LocketAccountPrivacy() {
    }

    public static void apply(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || activity.getWindow() == null
                || !LocketSettings.HIDE_ACCOUNT_DETAILS.isActive()) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof FrameLayout)) {
            return;
        }
        FrameLayout decor = (FrameLayout) decorView;
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (!LocketSettings.HIDE_ACCOUNT_DETAILS.isActive()) {
                return;
            }
            attachOrScan(activity, decor);
        });
    }

    public static void invalidate(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || activity.getWindow() == null) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (decor == null) {
            return;
        }
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (LocketSettings.HIDE_ACCOUNT_DETAILS.isActive()) {
                if (decor instanceof FrameLayout) {
                    attachOrScan(activity, (FrameLayout) decor);
                }
            } else {
                View existing = decor.findViewWithTag(TAG);
                if (existing instanceof CoverView) {
                    ((CoverView) existing).clearCoversAndCancel();
                } else if (existing != null) {
                    existing.invalidate();
                }
            }
        });
    }

    private static void attachOrScan(Activity activity, FrameLayout decor) {
        View existing = decor.findViewWithTag(TAG);
        if (existing instanceof CoverView) {
            ((CoverView) existing).scheduleScan();
        } else if (existing == null) {
            CoverView cover = new CoverView(activity);
            cover.setTag(TAG);
            decor.addView(cover, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.invalidate();
        }
    }

    private static final class CoverView extends View {
        private final Paint paint = new Paint();
        private final List<Rect> covers = new ArrayList<>();
        private final Runnable scanRunnable = this::runScan;
        private final ViewTreeObserver.OnGlobalLayoutListener layoutListener = this::scheduleScan;
        private ViewTreeObserver observedTree;

        CoverView(Activity activity) {
            super(activity);
            paint.setColor(0xFF000000);
            setClickable(false);
            setFocusable(false);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ViewTreeObserver vto = getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnGlobalLayoutListener(layoutListener);
                observedTree = vto;
            }
            scheduleScan();
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(scanRunnable);
            ViewTreeObserver vto = observedTree != null && observedTree.isAlive()
                    ? observedTree : getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnGlobalLayoutListener(layoutListener);
            }
            observedTree = null;
            super.onDetachedFromWindow();
        }

        void scheduleScan() {
            removeCallbacks(scanRunnable);
            if (!LocketSettings.HIDE_ACCOUNT_DETAILS.isActive() || Build.VERSION.SDK_INT < 21) {
                if (!covers.isEmpty()) {
                    covers.clear();
                    invalidate();
                }
                return;
            }
            postDelayed(scanRunnable, SCAN_DEBOUNCE_MS);
        }

        void clearCoversAndCancel() {
            removeCallbacks(scanRunnable);
            if (!covers.isEmpty()) {
                covers.clear();
            }
            invalidate();
        }

        private void runScan() {
            if (!isAttachedToWindow()) {
                return;
            }
            if (!LocketSettings.HIDE_ACCOUNT_DETAILS.isActive() || Build.VERSION.SDK_INT < 21) {
                if (!covers.isEmpty()) {
                    covers.clear();
                    invalidate();
                }
                return;
            }
            covers.clear();
            try {
                View root = getRootView();
                if (root != null) {
                    AccessibilityNodeInfo info = root.createAccessibilityNodeInfo();
                    int[] location = new int[2];
                    getLocationOnScreen(location);
                    collect(info, location[0], location[1]);
                }
            } catch (Throwable error) {
                LocketLogger.d("AccountPrivacy", "Semantics scan failed: " + error.getMessage());
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (!LocketSettings.HIDE_ACCOUNT_DETAILS.isActive() || covers.isEmpty()) {
                return;
            }
            for (Rect rect : covers) {
                canvas.drawRect(rect, paint);
            }
        }

        private void collect(AccessibilityNodeInfo node, int offsetX, int offsetY) {
            if (node == null) {
                return;
            }
            try {
                CharSequence text = node.getText();
                if (text != null && isSensitive(text.toString())) {
                    Rect bounds = new Rect();
                    node.getBoundsInScreen(bounds);
                    bounds.offset(-offsetX, -offsetY);
                    if (!bounds.isEmpty()) {
                        covers.add(bounds);
                    }
                }
                for (int i = 0; i < node.getChildCount(); i++) {
                    collect(node.getChild(i), offsetX, offsetY);
                }
            } catch (Throwable ignored) {
            } finally {
                node.recycle();
            }
        }

        private boolean isSensitive(String text) {
            if (EMAIL.matcher(text).find()) {
                return true;
            }
            // Phone-shaped text that is not just a date or a version.
            if (PHONE.matcher(text).find() && text.contains("+")) {
                return true;
            }
            return false;
        }
    }
}
