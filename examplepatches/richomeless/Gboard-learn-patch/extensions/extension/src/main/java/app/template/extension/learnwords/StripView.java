package app.template.extension.learnwords;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * The suggestion strip: one bar drawn over Gboard's own suggestion row while at least one
 * learned word matches what is being typed. Same overlay idea as the Simple Calculator patch of
 * jasonwu1994/Gboard-patches (GPL-3.0): find the keyboard panel inside Gboard's InputView and
 * put the bar at its top. Main thread only.
 */
final class StripView {
    static final String TAG = "gboard-learn-strip";
    private static final String INPUT_VIEW_SUFFIX = ".inputview.InputView";
    private static final int STRIP_HEIGHT_DP = 44;
    private static final int TOP_OFFSET_DP = 2;
    // Gboard's own mic (left) and toolbar/grid (right) buttons live at the two ends of the
    // suggestion row: the bar stays between them so they remain visible and usable.
    private static final int SIDE_INSET_DP = 56;

    interface OnPick {
        void pick(String word);
    }

    private static WeakReference<View> lastRoot = new WeakReference<>(null);
    private static List<String> lastWords = new ArrayList<>();
    private static boolean lastRtl;

    private StripView() {
    }

    /** Gboard's InputView (a FrameLayout) inside the keyboard window, or null. */
    static FrameLayout findHost(InputMethodService service) {
        if (service == null || service.getWindow() == null) {
            return null;
        }
        Window window = service.getWindow().getWindow();
        return window == null ? null : findInputView(window.getDecorView(), 0);
    }

    private static FrameLayout findInputView(View view, int depth) {
        if (view == null || depth > 14) {
            return null;
        }
        if (view instanceof FrameLayout && view.getClass().getName().endsWith(INPUT_VIEW_SUFFIX)) {
            return (FrameLayout) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                FrameLayout found = findInputView(group.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** Shows the bar; returns false when the keyboard panel could not be located. */
    static boolean show(FrameLayout host, List<String> words, boolean rtl, OnPick onPick) {
        View existing = lastRoot.get();
        if (existing != null && existing.getParent() == host && words.equals(lastWords)
                && rtl == lastRtl) {
            return true;
        }
        removeFrom(host);

        Context context = host.getContext();
        int[] hostLocation = new int[2];
        host.getLocationOnScreen(hostLocation);
        int keyboardTop = findKeyboardTop(host, host, hostLocation[1], Integer.MAX_VALUE, 0);
        if (keyboardTop == Integer.MAX_VALUE) {
            return false;
        }

        int stripTop = Math.max(0, keyboardTop - hostLocation[1] + dp(context, TOP_OFFSET_DP));
        int stripHeight = dp(context, STRIP_HEIGHT_DP);

        // Take the colours from Gboard's own row, so the bar looks like part of the keyboard theme.
        int surface = sampleStripColor(host, stripTop, stripHeight, 0);
        if (Color.alpha(surface) == 0) {
            surface = isDarkSystem(context) ? 0xFF2A2B2E : 0xFFF1F3F4;
        }
        boolean lightSurface = luminance(surface) > 0.5f;
        int text = lightSurface ? 0xFF202124 : Color.WHITE;
        int divider = lightSurface ? 0x33000000 : 0x40FFFFFF;

        LinearLayout root = new LinearLayout(context);
        root.setTag(TAG);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setLayoutDirection(rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        root.setClickable(true);
        // Above the keyboard's own views, but flat: no shadow, no rounded corners.
        root.setElevation(dp(context, 24));
        root.setOutlineProvider(null);
        root.setBackgroundColor(surface);

        for (int i = 0; i < words.size(); i++) {
            if (i > 0) {
                View line = new View(context);
                line.setBackgroundColor(divider);
                LinearLayout.LayoutParams lineParams =
                        new LinearLayout.LayoutParams(dp(context, 1), dp(context, 22));
                root.addView(line, lineParams);
            }
            final String word = words.get(i);
            TextView chip = new TextView(context);
            chip.setText(word);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            chip.setTextColor(text);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setEllipsize(TextUtils.TruncateAt.END);
            chip.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
            chip.setPadding(dp(context, 8), 0, dp(context, 8), 0);
            chip.setClickable(true);
            chip.setOnClickListener(v -> onPick.pick(word));
            root.addView(chip, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, stripHeight);
        params.gravity = Gravity.TOP;
        params.topMargin = stripTop;
        params.leftMargin = dp(context, SIDE_INSET_DP);
        params.rightMargin = dp(context, SIDE_INSET_DP);
        host.addView(root, params);
        root.bringToFront();

        lastRoot = new WeakReference<>(root);
        lastWords = new ArrayList<>(words);
        lastRtl = rtl;
        return true;
    }

    static void removeFrom(FrameLayout host) {
        lastRoot = new WeakReference<>(null);
        lastWords = new ArrayList<>();
        if (host == null) {
            return;
        }
        for (int i = host.getChildCount() - 1; i >= 0; i--) {
            View child = host.getChildAt(i);
            if (child != null && TAG.equals(child.getTag())) {
                host.removeViewAt(i);
            }
        }
    }

    /** Top edge (screen y) of the keyboard panel: the highest wide, tall view that reaches the bottom. */
    private static int findKeyboardTop(FrameLayout host, View current, int hostTop,
            int best, int depth) {
        if (current == null || depth > 16 || current.getVisibility() != View.VISIBLE
                || !current.isAttachedToWindow()) {
            return best;
        }
        if (current != host
                && current.getWidth() >= Math.round(host.getWidth() * 0.85f)
                && current.getHeight() >= dp(host.getContext(), 160)) {
            int[] location = new int[2];
            current.getLocationOnScreen(location);
            int hostBottom = hostTop + host.getHeight();
            if (location[1] >= hostTop + host.getHeight() / 3
                    && location[1] + current.getHeight() >= hostBottom - dp(host.getContext(), 48)) {
                best = Math.min(best, location[1]);
            }
        }
        if (current instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) current;
            for (int i = 0; i < group.getChildCount(); i++) {
                best = findKeyboardTop(host, group.getChildAt(i), hostTop, best, depth + 1);
            }
        }
        return best;
    }

    /**
     * The background colour of Gboard's suggestion row, read from what the keyboard window draws
     * there (the window root, not only the input view, because the theme colour is often drawn
     * by a parent). Samples the empty edges of the row, accepts translucent theme colours and
     * flattens them to an opaque colour. Returns {@code fallback} when it cannot be read.
     */
    private static int sampleStripColor(FrameLayout host, int stripTop, int height, int fallback) {
        try {
            View root = host.getRootView();
            int width = root == null ? 0 : root.getWidth();
            if (width <= 0 || height <= 0) {
                return fallback;
            }
            int[] hostInWindow = new int[2];
            host.getLocationInWindow(hostInWindow);
            int top = hostInWindow[1] + stripTop;
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            try {
                Canvas canvas = new Canvas(bitmap);
                canvas.translate(0, -top);
                root.draw(canvas);
                Context context = host.getContext();
                int edge = dp(context, 3);
                int side = dp(context, 6);
                int mid = height / 2;
                int[] xs = {side, width * 3 / 10, width / 2, width * 7 / 10, width - side - 1};
                int[] ys = {edge, mid, height - edge - 1};
                int base = isDarkSystem(context) ? 0 : 255;
                int[] samples = new int[xs.length * ys.length];
                int n = 0;
                for (int y : ys) {
                    for (int x : xs) {
                        int pixel = bitmap.getPixel(Math.max(0, Math.min(width - 1, x)), y);
                        int alpha = Color.alpha(pixel);
                        if (alpha < 16) {
                            continue;
                        }
                        float a = alpha / 255f;
                        int r = Math.round(Color.red(pixel) * a + base * (1f - a));
                        int g = Math.round(Color.green(pixel) * a + base * (1f - a));
                        int b = Math.round(Color.blue(pixel) * a + base * (1f - a));
                        samples[n++] = Color.rgb(r, g, b);
                    }
                }
                int best = fallback;
                int bestCount = 0;
                for (int i = 0; i < n; i++) {
                    int count = 0;
                    for (int j = 0; j < n; j++) {
                        if (samples[j] == samples[i]) {
                            count++;
                        }
                    }
                    if (count > bestCount) {
                        bestCount = count;
                        best = samples[i];
                    }
                }
                return best;
            } finally {
                bitmap.recycle();
            }
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static float luminance(int color) {
        return (0.299f * Color.red(color) + 0.587f * Color.green(color)
                + 0.114f * Color.blue(color)) / 255f;
    }

    private static boolean isDarkSystem(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context context, int value) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.max(1, Math.round(value * density));
    }
}
