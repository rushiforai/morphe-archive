package app.voidhack.extension.applemusic.effects;

import android.app.Activity;
import android.view.MotionEvent;
import android.graphics.drawable.GradientDrawable;
import android.graphics.RectF;
import android.graphics.Path;
import android.graphics.Paint;
import android.graphics.Canvas;
import android.content.Context;
import android.app.Application;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.voidhack.extension.applemusic.tablet.LandscapeLyricsPreview;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Adds the effects button to the player's bottom row. */
public final class ReverbUi implements Application.ActivityLifecycleCallbacks {
    private static final String GHOST = "voidhack_cast_ghost";
    private static final String TAG = "voidhack_reverb";
    private static final String PANEL_TAG = "voidhack_fx_panel";

    // Các bảng FX đang mở. Bảng tự ghi tên vào đây, không phải dò lại trong cây giao diện.
    private static final java.util.Set<View> OPEN =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /** Gọi từ khung trượt của trình phát: true thì khung không được nhận cú kéo. */
    public static boolean blocksSheet(View sheet) {
        // Đang thu nhỏ thì vẫn phải vuốt mở được.
        if (sheet == null || sheet.getTop() > sheet.getHeight() / 5) return false;
        for (View panel : OPEN) {
            if (!panel.isShown()) continue;
            for (android.view.ViewParent p = panel.getParent(); p != null; p = p.getParent()) {
                if (p == sheet) return true;
            }
        }
        return false;
    }

    private static boolean streamBlocked;

    /** Cho hook của khung trượt: quyết định lúc chạm xuống, giữ nguyên suốt cú vuốt đó. */
    public static boolean blocksTouch(View sheet, MotionEvent event) {
        if (sheet == null || event == null) return false;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            int[] origin = new int[2];
            sheet.getRootView().getLocationOnScreen(origin);
            streamBlocked = blocksAt(sheet, event.getRawX() - origin[0], event.getRawY() - origin[1]);
        }
        return streamBlocked;
    }

    /** Màn dọc khoá nửa dưới; màn ngang chỉ cho vuốt trên artwork. x, y tính theo cửa sổ. */
    public static boolean blocksAt(View sheet, float x, float y) {
        if (!blocksSheet(sheet)) return false;
        if (sheet.getRootView().getWidth() > sheet.getRootView().getHeight()) {
            // Bảng FX luôn khoá, kể cả khi nằm đè lên khung artwork.
            return inPanel(sheet, (int) x, (int) y) || !onArtwork(sheet, (int) x, (int) y);
        }
        float boundary = sheet.getRootView().getHeight() / 2f;
        return y >= boundary;
    }

    private static boolean inPanel(View sheet, int x, int y) {
        android.graphics.Rect seen = new android.graphics.Rect();
        for (View panel : OPEN) {
            if (panel.getRootView() == sheet.getRootView() && panel.isShown()
                    && panel.getGlobalVisibleRect(seen) && seen.contains(x, y)) return true;
        }
        return false;
    }

    private static final String[] ARTWORK = {"fullplayerSongImage", "artwork_image", "artwork_container"};

    private static boolean onArtwork(View view, int x, int y) {
        if (!view.isShown()) return false;
        android.graphics.Rect seen = new android.graphics.Rect();
        for (String name : ARTWORK) {
            int id = view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
            if (id != 0 && view.getId() == id && view.getGlobalVisibleRect(seen) && seen.contains(x, y)) return true;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (onArtwork(group.getChildAt(i), x, y)) return true;
            }
        }
        return false;
    }

    /** Có bảng FX đang nhìn thấy trên màn hình của activity này. */
    public static boolean isOpen(Activity activity) {
        View decor = activity.getWindow().getDecorView();
        android.graphics.Rect seen = new android.graphics.Rect();
        for (View panel : OPEN) {
            if (panel.getRootView() == decor && panel.isShown() && panel.getGlobalVisibleRect(seen)) return true;
        }
        return false;
    }
    private static final int INACTIVE = 0x99FFFFFF;
    private static final int ACTIVE = 0xFFFA2D48;

    private static int accent(Context context) {
        // The same light or dark tone as the app's tabs; forcing dark gave a pale variant.
        boolean dark = (context.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        return app.voidhack.extension.applemusic.appearance.MaterialYouAccent.forSurface(context, dark, ACTIVE);
    }

    private static boolean installed;

    /** True when the Music effect patch was applied. */
    public static boolean installed() {
        return installed;
    }

    public static void install(Application app) {
        installed = true;
        FxSettings.load(app);
        app.registerActivityLifecycleCallbacks(new ReverbUi());
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) {
        View root = activity.getWindow().getDecorView();
        root.getViewTreeObserver().addOnPreDrawListener(() -> {
            place(activity, root);
            keepBackGestureOff(root);
            if (android.os.Build.VERSION.SDK_INT >= 33) claimBack(activity, root);
            return true;
        });
    }

    /** Windows whose edges are currently reserved for the FX sliders. */
    private static final java.util.Map<View, android.graphics.Rect> EXCLUDED = new java.util.WeakHashMap<>();

    /**
     * A fast swipe that starts beside a slider is read by Android as Back, which shrinks and
     * collapses the player. A SeekBar reserves its own area against that; do the same for the
     * whole panel, edge to edge, while it is open.
     */
    private static void keepBackGestureOff(View root) {
        if (android.os.Build.VERSION.SDK_INT < 29) return;
        android.graphics.Rect wanted = null;
        for (View panel : OPEN) {
            if (panel.getRootView() != root || !panel.isShown()) continue;
            android.graphics.Rect seen = new android.graphics.Rect();
            if (!panel.getGlobalVisibleRect(seen)) continue;
            // A collapsing or off-screen player must not hold the edges.
            if (seen.height() < panel.getHeight() * panel.getScaleY() / 2) continue;
            wanted = new android.graphics.Rect(0, seen.top, root.getWidth(), seen.bottom);
        }
        android.graphics.Rect current = EXCLUDED.get(root);
        if (java.util.Objects.equals(current, wanted)) return;
        if (wanted == null) {
            EXCLUDED.remove(root);
            root.setSystemGestureExclusionRects(java.util.Collections.emptyList());
        } else {
            EXCLUDED.put(root, wanted);
            root.setSystemGestureExclusionRects(java.util.Collections.singletonList(wanted));
        }
    }

    /** Windows where Back currently belongs to the FX panel; holds the registered callback. */
    private static final java.util.Map<View, Object> BACK = new java.util.WeakHashMap<>();

    /**
     * Android caps the excluded edge height, so a swipe can still become Back and shrink the
     * player. While a panel is on screen, Back closes that panel and never reaches the player.
     */
    private static void claimBack(Activity activity, View root) {
        boolean wanted = EXCLUDED.containsKey(root);
        if (wanted == BACK.containsKey(root)) return;
        android.window.OnBackInvokedDispatcher dispatcher = activity.getOnBackInvokedDispatcher();
        if (!wanted) {
            dispatcher.unregisterOnBackInvokedCallback((android.window.OnBackInvokedCallback) BACK.remove(root));
            return;
        }
        java.lang.ref.WeakReference<Activity> owner = new java.lang.ref.WeakReference<>(activity);
        android.window.OnBackInvokedCallback callback = () -> {
            Activity current = owner.get();
            if (current != null) closeAll(current);
        };
        dispatcher.registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_OVERLAY, callback);
        BACK.put(root, callback);
    }

    private static void closeAll(Activity activity) {
        View decor = activity.getWindow().getDecorView();
        for (View panel : new java.util.ArrayList<>(OPEN)) {
            if (panel.getRootView() != decor || !(panel.getParent() instanceof ViewGroup controls)) continue;
            View button = controls.findViewWithTag(TAG);
            if (button instanceof TextView text) closeFx(activity, controls, panel, text);
        }
    }

    private static View named(Activity activity, View root, String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static void place(Activity activity, View root) {
        int id = activity.getResources().getIdentifier("media_route_button", "id", activity.getPackageName());
        if (id != 0) placeAll(activity, root, id);
    }

    private static void placeAll(Activity activity, View view, int id) {
        if (view.getId() == id) {
            placeRow(activity, view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) placeAll(activity, group.getChildAt(i), id);
        }
    }

    private static void placeRow(Activity activity, View cast) {
        if (!(cast.getParent() instanceof ViewGroup)) return;
        ViewGroup row = (ViewGroup) cast.getParent();
        // Only the player's ConstraintLayout tolerates an unconstrained child.
        if (!row.getClass().getName().endsWith("ConstraintLayout")) return;
        View lyrics = named(activity, row, "player_lyrics");
        if (lyrics == null || lyrics.getParent() != row) return;
        TextView button = (TextView) row.findViewWithTag(TAG);
        View queue = named(activity, row, "player_queue");
        if (queue == null || queue.getParent() != row) return;
        float density = activity.getResources().getDisplayMetrics().density;
        int size = Math.round(44 * density);
        View ghost = row.findViewWithTag(GHOST);
        if (button == null) {
            button = new TextView(activity);
            button.setTag(TAG);
            button.setText("FX");
            button.setTextColor(INACTIVE);
            button.setTextSize(16);
            button.setGravity(Gravity.CENTER);
            button.setContentDescription("Effects");
            TextView finalButton = button;
            button.setOnClickListener(v -> toggle(activity, finalButton));
            matchFont(activity, button);
            // A touch heavier than the artist-name font it otherwise matches, so it
            // reads at the same visual weight as the lyrics/cast/queue icons beside it.
            button.getPaint().setFakeBoldText(true);
            row.addView(button, new ViewGroup.LayoutParams(size, size));
            View placeholder = new CastIcon(activity);
            placeholder.setTag(GHOST);
            row.addView(placeholder, new ViewGroup.LayoutParams(size, size));
            return;
        }
        if (ghost == null) return;
        fitPanel(activity, row, lyrics);
        boolean castVisible = cast.getVisibility() == View.VISIBLE && cast.getWidth() > 0;
        // The phone landscape player spaces the whole row itself, FX included.
        if (!arrangedByLandscape(row)) {
            // Four equal steps: lyrics, FX, cast, queue. Lyrics and queue stay put.
            float first = lyrics.getLeft() + lyrics.getWidth() / 2f;
            float step = (queue.getLeft() + queue.getWidth() / 2f - first) / 3;
            float middle = lyrics.getTop() + lyrics.getHeight() / 2f;
            button.setX(first + step - button.getWidth() / 2f);
            button.setY(middle - button.getHeight() / 2f);
            if (castVisible) cast.setTranslationX(first + 2 * step - cast.getLeft() - cast.getWidth() / 2f);
            ghost.setX(first + 2 * step - ghost.getWidth() / 2f);
            ghost.setY(middle - ghost.getHeight() / 2f);
        }
        int wanted = castVisible ? View.INVISIBLE : View.VISIBLE;
        if (ghost.getVisibility() != wanted) ghost.setVisibility(wanted);
        // Follow the row's fade, which the lyrics button shares.
        if (button.getAlpha() != lyrics.getAlpha()) button.setAlpha(lyrics.getAlpha());
        float grey = lyrics.getAlpha() * 0.35f;
        if (ghost.getAlpha() != grey) ghost.setAlpha(grey);
    }

    private static boolean arrangedByLandscape(ViewGroup row) {
        if (!(row.getParent() instanceof ViewGroup page) || page.getWidth() <= page.getHeight()) return false;
        return page.findViewWithTag(LandscapeLyricsPreview.TAG) != null
                && LandscapeLyricsPreview.isPhonePreview(page);
    }

    /** Greyed stand-in shown while the app hides its cast button. */
    private static final class CastIcon extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        CastIcon(Context context) {
            super(context);
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.STROKE);
            setContentDescription("Cast unavailable");
        }

        @Override protected void onDraw(Canvas canvas) {
            float u = getWidth() / 44f;
            paint.setStrokeWidth(2 * u);
            Path screen = new Path();
            screen.moveTo(12 * u, 18 * u);
            screen.lineTo(12 * u, 14 * u);
            screen.lineTo(32 * u, 14 * u);
            screen.lineTo(32 * u, 30 * u);
            screen.lineTo(25 * u, 30 * u);
            canvas.drawPath(screen, paint);
            for (int r = 2; r <= 10; r += 4) {
                canvas.drawArc(new RectF((12 - r) * u, (30 - r) * u, (12 + r) * u, (30 + r) * u),
                        270, 90, false, paint);
            }
        }
    }

    /** A drag that starts anywhere in the panel must not pull the player down. */
    private static final class DragGuard extends LinearLayout {
        DragGuard(Context context) {
            super(context);
        }

        @Override public boolean dispatchTouchEvent(MotionEvent event) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            super.dispatchTouchEvent(event);
            return true;
        }
    }

    /** Thick capsule bar like the player's progress bar. */
    private static final class Capsule extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final IntConsumer changed;
        private final int max;
        private int value;

        private final int ink;

        Capsule(Context context, int ink, int max, int value, IntConsumer changed) {
            super(context);
            this.ink = ink & 0x00FFFFFF;
            this.max = max;
            this.changed = changed;
            this.value = Math.max(0, Math.min(max, value));
        }

        /** Moves the bar without saving. */
        void show(int next) {
            value = Math.max(0, Math.min(max, next));
            invalidate();
        }

        void set(int next) {
            value = Math.max(0, Math.min(max, next));
            changed.accept(value);
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            float height = 8 * getResources().getDisplayMetrics().density;
            float top = (getHeight() - height) / 2, radius = height / 2;
            RectF track = new RectF(0, top, getWidth(), top + height);
            paint.setColor(0x26000000 | ink);
            canvas.drawRoundRect(track, radius, radius, paint);
            canvas.save();
            canvas.clipRect(0, 0, getWidth() * value / (float) max, getHeight());
            paint.setColor(0xCC000000 | ink);
            canvas.drawRoundRect(track, radius, radius, paint);
            canvas.restore();
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            getParent().requestDisallowInterceptTouchEvent(true);
            if (event.getAction() != MotionEvent.ACTION_CANCEL) set(Math.round(event.getX() / getWidth() * max));
            return true;
        }
    }

    /** iOS-style switch. */
    private static final class Toggle extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean on;

        Toggle(Context context, boolean initial, Consumer<Boolean> changed) {
            super(context);
            on = initial;
            setContentDescription("Only for this song");
            setOnClickListener(v -> {
                on = !on;
                invalidate();
                changed.accept(on);
            });
        }

        @Override protected void onDraw(Canvas canvas) {
            float radius = getHeight() / 2f;
            paint.setColor(on ? accent(getContext()) : 0xFF48484A);
            canvas.drawRoundRect(new RectF(0, 0, getWidth(), getHeight()), radius, radius, paint);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(on ? getWidth() - radius : radius, radius, radius * 0.86f, paint);
        }
    }

    /** Copies the typeface and letter spacing of the artist line, so custom fonts apply too. */
    private static void matchFont(Activity activity, View target) {
        TextView source = firstText(named(activity, activity.getWindow().getDecorView(), "subtitle"));
        if (source != null) copyFont(source, target);
    }

    private static TextView firstText(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = firstText(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void copyFont(TextView source, View target) {
        if (target instanceof TextView) {
            TextView text = (TextView) target;
            text.setTypeface(source.getTypeface());
            text.setLetterSpacing(source.getLetterSpacing());
        } else if (target instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) target;
            for (int i = 0; i < group.getChildCount(); i++) copyFont(source, group.getChildAt(i));
        }
    }

    private static TextView label(Activity activity, String text, int sp, int color) {
        TextView view = new TextView(activity);
        view.setText(text);
        view.setTextSize(sp);
        view.setTextColor(color);
        return view;
    }

    /** The transport buttons the panel stands in for. Everything else stays on screen. */
    private static final String[] TRANSPORT = {"previous_rewind", "play_pause", "next_fast_forward"};

    private static void toggle(Activity activity, TextView button) {
        // The button's own row is the player_controls that is on screen.
        if (!(button.getParent() instanceof ViewGroup)) return;
        ViewGroup controls = (ViewGroup) button.getParent();
        View existing = controls.findViewWithTag(PANEL_TAG);
        if (existing != null) {
            closeFx(activity, controls, existing, button);
        } else {
            openFx(activity, controls, button);
        }
    }

    private static void openFx(Activity activity, ViewGroup controls, TextView button) {
        View panel = buildPanel(activity);
        panel.setTag(PANEL_TAG);
        OPEN.add(panel);
        panel.setAlpha(0f);
        // Swallow touches so the hidden transport buttons underneath cannot be pressed.
        panel.setClickable(true);
        controls.addView(panel, new ViewGroup.LayoutParams(controls.getWidth(), -2));
        fadeTransport(activity, controls, 0f);
        panel.animate().alpha(1f).setDuration(180).start();
        button.setTextColor(accent(activity));
    }

    private static void closeFx(Activity activity, ViewGroup controls, View panel, TextView button) {
        panel.setTag(null);
        OPEN.remove(panel);
        fadeTransport(activity, controls, 1f);
        panel.animate().alpha(0f).setDuration(180).withEndAction(() -> controls.removeView(panel)).start();
        button.setTextColor(INACTIVE);
    }

    private static View progress(View view) {
        if (view instanceof android.widget.ProgressBar) return view;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = progress(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void fadeTransport(Activity activity, View controls, float alpha) {
        for (String name : TRANSPORT) {
            View view = named(activity, controls, name);
            if (view != null) view.animate().alpha(alpha).setDuration(180).start();
        }
    }

    /** Keeps the panel between the time/BPM lines and the bottom button row. */
    private static void fitPanel(Activity activity, ViewGroup controls, View bottomRow) {
        View panel = controls.findViewWithTag(PANEL_TAG);
        View seek = named(activity, controls, "seek_bar_controls");
        if (panel == null || seek == null || panel.getHeight() == 0) return;
        int[] origin = new int[2], at = new int[2];
        controls.getLocationInWindow(origin);
        float top = seek.getBottom();
        View decor = activity.getWindow().getDecorView();
        View[] below = {named(activity, controls, "audio_badge_with_text"),
                decor.findViewWithTag("voidhack_tempo_key")};
        for (View view : below) {
            if (view == null || !view.isShown()) continue;
            view.getLocationInWindow(at);
            float bottom = at[1] - origin[1] + view.getHeight();
            if (bottom > top && bottom < bottomRow.getTop()) top = bottom;
        }
        float space = bottomRow.getY() - top;
        if (space <= 0) return;
        float scale = Math.min(1f, space / panel.getHeight());
        panel.setPivotX(0);
        panel.setPivotY(0);
        panel.setScaleX(scale);
        panel.setScaleY(scale);
        // As wide as the seek bar on screen, also when the panel had to shrink.
        View bar = progress(seek);
        View edge = bar != null && bar.getWidth() > 0 ? bar : seek;
        edge.getLocationInWindow(at);
        float left = at[0] - origin[0] + edge.getPaddingLeft();
        int width = Math.round((edge.getWidth() - edge.getPaddingLeft() - edge.getPaddingRight()) / scale);
        ViewGroup.LayoutParams params = panel.getLayoutParams();
        if (width > 0 && Math.abs(params.width - width) > 1) {
            params.width = width;
            panel.setLayoutParams(params);
        }
        panel.setX(left);
        panel.setY(top + (space - panel.getHeight() * scale) / 2);
    }

    /** Compact Speed/Reverb/"Only for this song" panel, sized to sit where player_controls was. */
    private static View buildPanel(Activity activity) {
        boolean vi = "vi".equals(activity.getResources().getConfiguration().getLocales().get(0).getLanguage());
        float density = activity.getResources().getDisplayMetrics().density;
        // The player background is always dark artwork colour, whatever the system theme is.
        int primary = Color.WHITE;
        int secondary = 0xB3FFFFFF;
        int bar = Math.round(38 * density), gap = Math.round(4 * density);
        // The touch area reaches into the neighbouring rows, so the panel does not grow.
        int overlap = Math.round(5 * density);
        LinearLayout box = new DragGuard(activity);
        box.setOrientation(LinearLayout.VERTICAL);

        // Speed runs from 0.50x to 1.50x.
        TextView speedText = label(activity, "", 15, secondary);
        TextView reverbText = label(activity, "", 15, secondary);
        Capsule[] bars = new Capsule[2];
        Runnable show = () -> {
            speedText.setText(String.format(Locale.ROOT, "%s  %.2f×", vi ? "Tốc độ và cao độ" : "Speed and pitch", FxSettings.speed() / 100f));
            reverbText.setText("Reverb  " + FxSettings.reverb() + "%");
        };
        bars[0] = new Capsule(activity, primary, 100, FxSettings.speed() - 50, value -> {
            FxSettings.set(value + 50, FxSettings.reverb());
            show.run();
        });
        bars[1] = new Capsule(activity, primary, 100, FxSettings.reverb(), value -> {
            FxSettings.set(FxSettings.speed(), value);
            show.run();
        });
        String reset = vi ? "Đặt lại" : "Reset";
        LinearLayout.LayoutParams speedBar = new LinearLayout.LayoutParams(-1, bar);
        speedBar.topMargin = speedBar.bottomMargin = -overlap;
        LinearLayout.LayoutParams reverbBar = new LinearLayout.LayoutParams(speedBar);
        box.addView(compactHeader(activity, speedText, reset, () -> bars[0].set(50)), -1, -2);
        box.addView(bars[0], speedBar);
        box.addView(compactHeader(activity, reverbText, reset, () -> bars[1].set(0)), -1, -2);
        box.addView(bars[1], reverbBar);

        if (FxSettings.knowsSong()) {
            LinearLayout only = new LinearLayout(activity);
            only.setGravity(Gravity.CENTER_VERTICAL);
            only.setPadding(0, gap, 0, 0);
            only.addView(label(activity, vi ? "Chỉ cho bài này" : "Only for this song", 15, primary),
                    new LinearLayout.LayoutParams(0, -2, 1));
            only.addView(new Toggle(activity, FxSettings.onlyThisSong(), on -> {
                FxSettings.setOnlyThisSong(on);
                // Turning it off brings back the shared values.
                bars[0].show(FxSettings.speed() - 50);
                bars[1].show(FxSettings.reverb());
                show.run();
            }), Math.round(40 * density), Math.round(24 * density));
            box.addView(only, -1, -2);
        }
        show.run();
        matchFont(activity, box);
        return box;
    }

    /** Label + small Reset pill on one line, no section title. */
    private static View compactHeader(Activity activity, TextView title, String reset, Runnable action) {
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        TextView button = label(activity, reset, 12, Color.WHITE);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(0x33FFFFFF);
        pill.setCornerRadius(14 * density);
        button.setBackground(pill);
        int x = Math.round(10 * density), y = Math.round(3 * density);
        button.setPadding(x, y, x, y);
        button.setOnClickListener(v -> action.run());
        row.addView(button);
        return row;
    }

    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityResumed(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
    @Override public void onActivityDestroyed(Activity activity) {}
}
