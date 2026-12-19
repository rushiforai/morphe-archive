package app.israel.cinema;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;
import app.israel.theme.Theme;
import app.israel.theme.ThemeEngine;
import java.io.File;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Puts the stage behind Spotify's main screen, the effects in front of it, and the star tab that
 * opens the Hub on its edge. Nothing here throws into Spotify: if a part can't be set up, Spotify
 * runs without it.
 */
public final class IsraelCinema implements Application.ActivityLifecycleCallbacks {
    private static final String TAG = "IsraelCinema";
    /** Where Spicetify keeps the theme's image. While it exists, Spicetify makes Spotify's pages see-through. */
    private static final String THEME_IMAGE = "spicetify_background";
    private static final int PERMISSION_REQUEST = 0x1948;
    private static boolean introShown;

    private final Activity activity;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private Settings settings;
    private Palette palette;
    private FxView view;
    private Stage stage;
    private Stage edges;
    private Director director;
    private BassListener bass;
    private NowPlaying song;
    private Hub hub;
    private boolean resumed;
    private String lastTitle = "";
    private Bitmap lastArt;

    private IsraelCinema(Activity activity) {
        this.activity = activity;
    }

    /** The patch calls this at the start of SpotifyMainActivity.onCreate. */
    public static void install(Activity activity) {
        try {
            ThemeEngine.start(activity);
            ThemeEngine.applyTo(activity);
            activity.getApplication().registerActivityLifecycleCallbacks(new IsraelCinema(activity));
        } catch (Throwable e) {
            Log.w(TAG, "Israel Cinema could not start", e);
        }
    }

    @Override
    public void onActivityResumed(Activity which) {
        if (which != activity) return;
        resumed = true;
        try {
            if (director == null) build();
            if (director == null) return;
            director.start();
            song.start();
            update();
            if (!introShown) {
                introShown = true;
                if (settings.intro) director.intro();
                if (settings.firstRun()) {
                    Toast.makeText(activity, "Tap the star on the right edge to open the Israel Hub", Toast.LENGTH_LONG).show();
                }
            }
        } catch (Throwable e) {
            Log.w(TAG, "Israel Cinema could not be shown", e);
        }
    }

    @SuppressLint("DiscouragedApi") // Spotify's view IDs aren't known when this is compiled.
    private View find(String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        return id == 0 ? null : activity.findViewById(id);
    }

    private void build() {
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        settings = new Settings(activity);
        palette = Palette.load(activity);
        View main = find("main_content");
        View player = find("now_playing_bar_layout");
        Log.i(TAG, "main_content " + (main != null) + ", mini player " + (player != null));

        boolean seeThrough = ThemeEngine.active() ? ThemeEngine.seeThrough()
                : new File(activity.getFilesDir(), THEME_IMAGE).exists();
        if (main != null && seeThrough) {
            stage = new Stage(main, palette, settings, true);
            main.setBackground(stage);
            edges = new Stage(content, palette, settings, false);
            activity.getWindow().setBackgroundDrawable(edges);
            content.setBackground(null);
        }

        view = new FxView(activity, palette, settings, player, stage == null);
        director = new Director(settings, view, stage, edges, main, player);
        view.attach(director);
        // Above Spotify's own raised views, without a shadow of its own.
        view.setOutlineProvider(null);
        view.setTranslationZ(1000);
        content.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        bass = new BassListener(hit -> {
            // adb shell setprop log.tag.IsraelCinema DEBUG
            if (Log.isLoggable(TAG, Log.DEBUG)) {
                Log.d(TAG, "hit level " + hit.level + (hit.cinema ? " cinema" : "") + (hit.drop ? " drop" : ""));
            }
            if (resumed && settings.bass) director.hit(hit);
        });
        song = new NowPlaying(activity, this::update);
        hub = new Hub(activity, palette, settings, song, bass, new Hub.Actions() {
            @Override public void settingsChanged() {
                update();
                director.wake();
            }

            @Override public void askForBass() {
                activity.requestPermissions(new String[] {Manifest.permission.RECORD_AUDIO}, PERMISSION_REQUEST);
            }

            @Override public void chooseTheme(Theme theme, boolean behind) {
                bass.stop();
                ThemeEngine.choose(activity, theme, behind);
            }

            @Override public void previewLadder() { director.previewLadder(); }
            @Override public void previewDrop() { director.previewDrop(); }
        });
        EdgeTab tab = new EdgeTab();
        int height = Math.round(58 * density());
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(Math.round(26 * density()), height, Gravity.END);
        place.topMargin = Math.round(settings.tabPosition * activity.getResources().getDisplayMetrics().heightPixels);
        content.addView(tab, place);
    }

    private float density() {
        return activity.getResources().getDisplayMetrics().density;
    }

    /** Follows the song, the player and the Hub's settings. */
    private void update() {
        if (director == null) return;
        boolean playing = song.playing();
        bass.detector.strict = settings.strict;
        bass.detector.cinemaTop = settings.cinemaTop;
        if (resumed && playing && settings.bass && BassListener.allowed(activity)) bass.start();
        else bass.stop();

        String title = song.title();
        if (!title.isEmpty() && !title.equals(lastTitle)) {
            if (!lastTitle.isEmpty() && resumed) director.songChange();
            lastTitle = title;
            bass.songChanged();
        }
        Bitmap art = song.artwork();
        if (stage != null && art != null && art != lastArt) {
            lastArt = art;
            worker.execute(() -> {
                try {
                    Bitmap soft = Stage.soften(art);
                    activity.runOnUiThread(() -> {
                        stage.setArtwork(soft);
                        edges.setArtwork(soft);
                        director.wake();
                    });
                } catch (RuntimeException | OutOfMemoryError e) {
                    Log.w(TAG, "The artwork backdrop could not be drawn", e);
                }
            });
        }
        director.setPlaying(playing);
        hub.refresh();
    }

    @Override
    public void onActivityPaused(Activity which) {
        if (which != activity) return;
        resumed = false;
        if (director == null) return;
        bass.stop();
        director.stop();
    }

    @Override
    public void onActivityDestroyed(Activity which) {
        if (which != activity) return;
        activity.getApplication().unregisterActivityLifecycleCallbacks(this);
        worker.shutdown();
        if (director == null) return;
        hub.close();
        bass.stop();
        song.stop();
        director.stop();
    }

    @Override public void onActivityCreated(Activity which, Bundle state) {}
    @Override public void onActivityStarted(Activity which) {}
    @Override public void onActivityStopped(Activity which) {}
    @Override public void onActivitySaveInstanceState(Activity which, Bundle state) {}

    /** The glowing star on the screen's edge: tap it for the Hub, or drag it up and down. */
    @SuppressLint("ViewConstructor")
    private final class EdgeTab extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint edge = Star.stroke(Palette.alpha(palette.bright, .45f), density());
        private final Paint star = Star.stroke(palette.bright, 1.6f * density());
        private final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        private float downY;
        private int downMargin;
        private boolean dragging;

        EdgeTab() {
            super(activity);
            fill.setColor(Palette.alpha(palette.surface, .82f));
            setContentDescription("Israel Hub");
            setOutlineProvider(null);
            setTranslationZ(1001);
            setOnClickListener(view -> hub.show());
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            // Dragging the tab shouldn't start Android's back gesture.
            setSystemGestureExclusionRects(Collections.singletonList(new Rect(0, 0, right - left, bottom - top)));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float r = 13 * density();
            Path shape = new Path();
            shape.addRoundRect(density(), density(), getWidth() + r, getHeight() - density(), r, r, Path.Direction.CW);
            canvas.drawPath(shape, fill);
            canvas.drawPath(shape, edge);
            canvas.translate(getWidth() / 2f + density(), getHeight() / 2f);
            canvas.drawPath(Star.path(9 * density() / 80), star);
        }

        @Override
        @SuppressLint("ClickableViewAccessibility") // a tap goes through performClick
        public boolean onTouchEvent(MotionEvent event) {
            FrameLayout.LayoutParams place = (FrameLayout.LayoutParams) getLayoutParams();
            int height = ((View) getParent()).getHeight();
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downY = event.getRawY();
                    downMargin = place.topMargin;
                    dragging = false;
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float moved = event.getRawY() - downY;
                    if (!dragging && Math.abs(moved) < slop) return true;
                    dragging = true;
                    place.topMargin = Math.round(Math.max(height * .08f, Math.min(height * .82f, downMargin + moved)));
                    setLayoutParams(place);
                    return true;
                case MotionEvent.ACTION_UP:
                    if (dragging) {
                        settings.tabPosition = place.topMargin / (float) Math.max(1, height);
                        settings.save();
                    } else {
                        performClick();
                    }
                    return true;
                default:
                    return true;
            }
        }
    }
}
