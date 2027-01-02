package io.github.kelsios.artistfix;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * A small dot to the left of the artist's name that says what is known about the page. Colour and
 * shape both differ, so it does not depend on telling colours apart.
 *
 * <p>Drawn over the page's own view: no extra view, no touches taken from TIDAL, and it comes and goes
 * with the page. It moves along with the name when the page scrolls. While nothing is drawn on the
 * screen, this does nothing either.
 */
public final class ArtistDot extends Drawable
        implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {

    public enum State {
        /** Pulsing: being checked right now. */
        CHECKING(0xFF64B5F6),
        /** Filled: this page has been corrected. */
        CORRECTED(0xFF66BB6A),
        /** Ring: checked, and shown the way TIDAL has it. */
        UNCHANGED(0xFFB0BEC5),
        /** Dot in a ring: several artists, and the user has to choose. */
        CHOICE(0xFFFFB74D),
        /** Red ring: TIDAL or Apple could not be reached. */
        FAILED(0xFFEF5350);

        final int color;

        State(int color) {
            this.color = color;
        }
    }

    private static final String TAG = "TidalArtistFix";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final float SIZE_DP = 18f;
    /** Between the middle of the dot and the name. */
    private static final float GAP_DP = 9.5f;
    private static final float EDGE_DP = 7f;
    /** The name in the title is taller than this, and other mentions of the artist are not. */
    private static final float TITLE_DP = 27f;
    private static final float LINE_DP = 44f;
    /** TIDAL's bar at the top covers the name when it scrolls away. */
    private static final float BAR_DP = 64f;
    private static final float FADE_DP = 10f;
    private static final long PULSE_MS = 700L;
    /** The pulse only draws when it reaches the next of this many steps. */
    private static final int PULSE_STEPS = 12;
    private static final long RETRY_MS = 150L;
    private static final int RETRIES = 10;
    private static final long SEARCH_MS = 250L;
    private static final long VERIFY_MS = 500L;
    private static final long REPORT_MS = 6_000L;

    /** One per page view that is still alive. Only used on the main thread. */
    private static final Map<View, ArtistDot> DOTS = new WeakHashMap<>();
    /** What the log says last. The same artist may be open several times. */
    private static final Map<String, State> REPORTED = new HashMap<>();
    /** Set when this version of the app cannot be read, so it is not tried over and over. */
    private static boolean notSupported;
    private static boolean reported;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private final String artistId;
    private final WeakReference<View> page;
    private WeakReference<View> composeView = new WeakReference<>(null);
    private ComposeText title;
    private long searchedAtMs;
    private long verifiedAtMs;
    private boolean searchPlanned;
    private final long sinceMs = SystemClock.uptimeMillis();
    private State state;
    private ValueAnimator pulse;
    private int step = PULSE_STEPS;
    /** The middle of the dot, and how much of it is visible. */
    private float x;
    private float y;
    private float visible;

    private ArtistDot(float density, String artistId, View page) {
        this.density = density;
        this.artistId = artistId;
        this.page = new WeakReference<>(page);
    }

    /** For the explanation in the settings. */
    public static Drawable sample(State state, float density) {
        ArtistDot dot = new ArtistDot(density, "", null);
        dot.state = state;
        return dot;
    }

    static boolean isOn() {
        return ArtistFixInterceptor.isEnabled()
                && Prefs.isOn(Prefs.DOT);
    }

    /** Brings the artist's dot up to date. Can be called from any thread. */
    static void update(String artistId) {
        MAIN.post(() -> update(artistId, RETRIES));
    }

    /** After a change in the settings. */
    static void updateAll(String openArtistId) {
        MAIN.post(() -> {
            for (ArtistDot dot : new ArrayList<>(DOTS.values())) {
                dot.set(isOn() ? ArtistFixInterceptor.stateOf(dot.artistId) : null);
            }
            if (!openArtistId.isEmpty()) {
                update(openArtistId, 0);
            }
        });
    }

    private static void update(String artistId, int retries) {
        try {
            State state = isOn() && !notSupported ? ArtistFixInterceptor.stateOf(artistId) : null;
            for (ArtistDot dot : new ArrayList<>(DOTS.values())) {
                if (dot.artistId.equals(artistId)) {
                    dot.set(state);
                    dot.searchSoon(0L);
                }
            }
            if (state == null || !ArtistFixInterceptor.isLastPage(artistId)) {
                return;
            }
            View page = ArtistScreen.pageView(artistId);
            if (page == null) {
                // TIDAL starts loading before the page is on the screen.
                if (retries > 0) {
                    MAIN.postDelayed(() -> update(artistId, retries - 1), RETRY_MS);
                }
                return;
            }
            ArtistDot dot = DOTS.get(page);
            if (dot == null || !dot.artistId.equals(artistId)) {
                if (dot != null) {
                    dot.set(null);
                }
                dot = new ArtistDot(page.getResources().getDisplayMetrics().density, artistId, page);
                DOTS.put(page, dot);
                dot.set(state);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not show the dot", t);
        }
    }

    /** @param next null to remove the dot */
    private void set(State next) {
        View view = page.get();
        if (view == null || next == state) {
            return;
        }
        boolean isNew = state == null;
        state = next;
        if (next != null && !next.equals(REPORTED.put(artistId, next))) {
            Trace.i(artistId + ": the dot shows " + next);
        }
        stopPulse();
        if (next == null) {
            view.removeOnAttachStateChangeListener(this);
            view.getViewTreeObserver().removeOnPreDrawListener(this);
            view.getOverlay().remove(this);
            return;
        }
        if (isNew) {
            view.addOnAttachStateChangeListener(this);
            view.getOverlay().add(this);
            if (view.isAttachedToWindow()) {
                view.getViewTreeObserver().addOnPreDrawListener(this);
            }
        }
        startPulse();
        invalidateSelf();
        view.invalidate();
    }

    @Override
    public void onViewAttachedToWindow(View view) {
        view.getViewTreeObserver().addOnPreDrawListener(this);
        startPulse();
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        view.getViewTreeObserver().removeOnPreDrawListener(this);
        stopPulse();
    }

    // ---- Following the name ----

    /** Called before every frame, so it has to be quick: usually a few calls, no search. */
    @Override
    public boolean onPreDraw() {
        View view = page.get();
        if (view != null && state != null && view.isShown()) {
            try {
                follow(view);
            } catch (ComposeText.NotSupported e) {
                notSupported = true;
                Log.w(TAG, "No dot, because this version of TIDAL is built differently: " + e.getMessage());
                MAIN.post(() -> set(null));
            } catch (Throwable t) {
                notSupported = true;
                Log.w(TAG, "No dot", t);
                MAIN.post(() -> set(null));
            }
        }
        return true;
    }

    private void follow(View view) throws ComposeText.NotSupported {
        View compose = composeView.get();
        if (compose == null || !compose.isAttachedToWindow()) {
            compose = findComposeView(view, 0);
            composeView = new WeakReference<>(compose);
            title = null;
            if (compose == null) {
                return;
            }
        }
        ComposeText.settle(compose);
        long now = SystemClock.uptimeMillis();
        if (title != null && now - verifiedAtMs > VERIFY_MS) {
            verifiedAtMs = now;
            title = title.isStillThere() ? title : null;
        }
        int left = 0;
        int top = 0;
        for (View v = compose; v != null && v != view; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            left += v.getLeft();
            top += v.getTop();
        }
        float covered = barBottom(view);
        float[] at = title == null ? null : title.place();
        if (at == null) {
            title = search(compose, now);
            at = title == null ? null : title.place();
            if (at != null && top + at[1] + at[3] < covered) {
                // That is the name in the bar itself.
                title = null;
                at = null;
            }
        }
        if (at == null) {
            move(view, x, y, 0f);
            return;
        }
        float dotX = Math.max(EDGE_DP * density, left + at[0] - GAP_DP * density);
        // The middle of the first line, if the name needs several.
        int lines = Math.max(1, Math.round(at[3] / (LINE_DP * view.getResources().getConfiguration().fontScale * density)));
        float dotY = top + at[1] + at[3] / lines / 2f;
        move(view, dotX, dotY, Math.max(0f, Math.min(1f, (dotY - covered) / (FADE_DP * density))));
    }

    /** Not for every frame, because it goes through the whole page. */
    private ComposeText search(View compose, long now) throws ComposeText.NotSupported {
        String name = ArtistFixInterceptor.nameOf(artistId);
        if (name.isEmpty()) {
            return null;
        }
        if (now - searchedAtMs < SEARCH_MS) {
            // This may have been the last frame for a while.
            searchSoon(searchedAtMs + SEARCH_MS - now);
            return null;
        }
        searchedAtMs = now;
        ComposeText found = ComposeText.find(compose, name, TITLE_DP * density);
        if (!reported && (found != null || now - sinceMs > REPORT_MS)) {
            reported = true;
            float[] at = found == null ? null : found.place();
            Trace.i("Dot: name in the title " + (at == null ? "not found" : "found at " + Math.round(at[0] / density) + ", "
                    + Math.round(at[1] / density) + " dp, " + Math.round(at[3] / density) + " dp tall"));
        }
        return found;
    }

    private void searchSoon(long delayMs) {
        if (state == null || title != null || searchPlanned) {
            return;
        }
        searchPlanned = true;
        MAIN.postDelayed(() -> {
            searchPlanned = false;
            View view = page.get();
            if (view != null && state != null) {
                view.invalidate();
            }
        }, delayMs);
    }

    private static View findComposeView(View view, int depth) {
        if (view.getClass().getName().endsWith(".AndroidComposeView")) {
            return view;
        }
        if (view instanceof ViewGroup && depth < 6) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findComposeView(group.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void move(View view, float newX, float newY, float newVisible) {
        if (Math.abs(newX - x) < 0.5f && Math.abs(newY - y) < 0.5f && newVisible == visible) {
            return;
        }
        boolean wasVisible = visible > 0f;
        x = newX;
        y = newY;
        visible = newVisible;
        if (wasVisible || visible > 0f) {
            int half = Math.round(SIZE_DP / 2f * density);
            // Redraws the old and the new place.
            setBounds(Math.round(x) - half, Math.round(y) - half, Math.round(x) + half, Math.round(y) + half);
            invalidateSelf();
            view.invalidate();
        }
    }

    @SuppressWarnings("deprecation")
    private float barBottom(View view) {
        // Not getLocationInWindow(), because the page may still be sliding in.
        int above = 0;
        for (Object v = view; v instanceof View; v = ((View) v).getParent()) {
            above += ((View) v).getTop();
        }
        WindowInsets insets = view.getRootWindowInsets();
        int statusBar = insets == null ? 0 : Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? insets.getInsets(WindowInsets.Type.statusBars()).top : insets.getSystemWindowInsetTop();
        return Math.max(0, statusBar - above) + BAR_DP * density;
    }

    // ---- Pulse ----

    private void startPulse() {
        View view = page.get();
        if (state != State.CHECKING || pulse != null || view == null || !view.isAttachedToWindow()) {
            return;
        }
        pulse = ValueAnimator.ofInt(PULSE_STEPS, 2);
        pulse.setDuration(PULSE_MS);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.addUpdateListener(animation -> {
            int now = (Integer) animation.getAnimatedValue();
            if (now != step) {
                step = now;
                invalidateSelf();
            }
        });
        pulse.start();
    }

    private void stopPulse() {
        if (pulse != null) {
            pulse.cancel();
            pulse = null;
        }
        step = PULSE_STEPS;
    }

    // ---- Drawing ----

    @Override
    public void draw(Canvas canvas) {
        if (state == null) {
            return;
        }
        boolean sample = artistId.isEmpty();
        float cx = sample ? getBounds().exactCenterX() : x;
        float cy = sample ? getBounds().exactCenterY() : y;
        float strength = sample ? 1f : visible;
        if (strength <= 0f) {
            return;
        }
        // A faint edge, because the artist's picture can be behind it.
        float radius = state == State.CHOICE ? 5.8f : 4.4f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF000000);
        paint.setAlpha(Math.round(0x50 * strength));
        canvas.drawCircle(cx, cy, (radius + 1f) * density, paint);

        paint.setColor(state.color);
        paint.setAlpha(Math.round(255 * strength * (state == State.CHECKING ? step / (float) PULSE_STEPS : 1f)));
        if (state != State.UNCHANGED && state != State.FAILED) {
            canvas.drawCircle(cx, cy, (state == State.CHOICE ? 2.4f : 4.4f) * density, paint);
        }
        if (state != State.CHECKING && state != State.CORRECTED) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.6f * density);
            canvas.drawCircle(cx, cy, (radius - 0.8f) * density, paint);
        }
    }

    @Override
    public int getIntrinsicWidth() {
        return Math.round(SIZE_DP * density);
    }

    @Override
    public int getIntrinsicHeight() {
        return Math.round(SIZE_DP * density);
    }

    @Override
    public void setAlpha(int alpha) {
        // Not needed.
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        // Not needed.
    }

    @SuppressWarnings("deprecation")
    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
