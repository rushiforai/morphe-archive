package app.mapsvoice.extension.nowplaying;

import android.animation.ArgbEvaluator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadata;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;
import java.util.Objects;

/**
 * The card Maps shows on top of the map, in the Material 3 Expressive media style: the song's picture fills the card
 * under a scrim tinted from it; the music app's icon; the lyrics, scrolling with the song (the line being sung lit;
 * tap a line to go to it; lyrics that aren't timed can be scrolled by hand); title and artist;
 * a wavy progress line (drag to seek); a shape-morphing play/pause button, previous and next.
 * <p>
 * Drag it by its picture or title to move it (the place is kept). Tap the picture or title to make it small (title,
 * artist and play/pause) or big again. Its X closes it to a round music button (drag it too; tap it to open the card
 * again). It hides itself while nothing is playing or paused.
 */
@SuppressLint("ViewConstructor")
final class NowPlayingCard extends FrameLayout implements Player.Listener {
    static final String TAG_VIEW = "app.mapsvoice.nowplaying.card";
    static final String PREFERENCES = "maps_now_playing";
    private static final int TEXT = Color.WHITE;
    private static final int TEXT_DIM = 0xCCFFFFFF;
    /** Lyrics lines not being sung. */
    private static final int LYRIC_DIM = 0x73FFFFFF;
    private static final long TICK_MS = 250;
    /** Material 3 extra-large corner. */
    private static final int CORNER_DP = 28;
    /** The same space inside the card on all four sides, big or small (to what you see of each button). */
    private static final int PAD_DP = 24;
    /** How far inside their touch areas the X and next icons are drawn (pulled out by this much to line up). */
    private static final int CLOSE_INSET_DP = 17, NEXT_INSET_DP = 23;
    /** Space between the card and the edges of Maps' screen. */
    private static final int EDGE_DP = 24;

    private final Player player;
    private final boolean lyricsOn;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final SharedPreferences preferences;

    private final ImageView art, appIcon;
    private final GradientDrawable scrim = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[3]);
    private final View big, small, art0, scrim0;
    private final ImageView bubble;
    private final GradientDrawable bubbleBackground = new GradientDrawable();
    private final Icon bubbleIcon = new Icon(Icon.NOTE, Color.WHITE);
    private final TextView title, artist, smallTitle, smallArtist, elapsed, total;
    private final ScrollView lyricsScroll;
    private final LinearLayout lyricsList;
    private final View lyricsSpace;
    private final WavyProgress progress;
    private final MorphButton play, smallPlay;
    private final ImageView previous, next, smallPrevious, smallNext;
    private final Icon previousIcon, nextIcon;

    private MediaMetadata metadata;
    private PlaybackState state;
    private Bundle extras;
    private long duration;
    private boolean closed;
    /** Small, medium or large (NowPlayingSettings.Styles); a tap goes to the next one that is on in Maps' Settings. */
    private int style;
    private final SharedPreferences.OnSharedPreferenceChangeListener stylesChanged = (prefs, key) -> {
        if (!NowPlayingSettings.Styles.KEY.equals(key)) return;
        int allowed = NowPlayingSettings.Styles.allowed(style, enabledStyles());
        if (allowed != style) setStyle(allowed);
    };
    /** Lyrics turned off with the card's lyrics button (kept). */
    private boolean lyricsHidden;
    /** The small layout is showing (chosen, or the screen is too short for the big one). */
    private boolean shownCompact;
    private ImageView lyricsButton;
    private String artKey;
    private String iconPackage;
    private String lyricsId;
    private boolean lyricsSynced;
    private int litLine = -1;
    /** When the lyrics were last scrolled by hand (they don't follow the song for a moment after). */
    private long scrolledAt;
    /** How long after a scroll by hand the lyrics go back to the line being sung. */
    private static final long READ_MS = 1500;
    private final Runnable backToLine = () -> follow(true);
    private boolean touchingLyrics;
    private ArtColors colors = ArtColors.DEFAULT, colorsFrom = ArtColors.DEFAULT;
    private final ArgbEvaluator mix = new ArgbEvaluator();

    // Spring motion (Material 3 Expressive): spatial springs bounce a little, effect springs don't.
    /** 0..1 from the last song's colours to this one's. */
    private final Spring colorSpring = new Spring(Spring.EFFECTS_SLOW, 0.002f, this::mixColors);
    private final Spring artAlpha;
    /** The card growing in when a song starts. */
    private final Spring appear = new Spring(Spring.SPATIAL_DEFAULT, 0.001f, v -> {
        appearV = v;
        applyScale();
        setAlpha(clamp(v));
    });
    private float appearV = 1f, liftV;
    /** Held to be moved: a little bigger and higher. */
    private final Spring lift = new Spring(Spring.SPATIAL_DEFAULT, 0.001f, v -> {
        liftV = v;
        applyScale();
        setElevation(dp(8) + dp(10) * Math.max(0f, v));
    });
    /** Springing into place after a drag. */
    private final Spring posX = new Spring(Spring.SPATIAL_DEFAULT, 0.5f, this::setTranslationX);
    private final Spring posY = new Spring(Spring.SPATIAL_DEFAULT, 0.5f, this::setTranslationY);
    /** 0..1 from the size before a morph (small / big / closed) to the new one. */
    private float sizeFromW = -1, sizeFromH = -1, sizeT = 1f;
    /** Critically damped: no overshoot, so the card never gets smaller than its new contents (nothing is cut off). */
    private static final float[] MORPH = {1f, 380f};
    private final Spring sizeSpring = new Spring(MORPH, 0.001f, t -> {
        sizeT = t;
        if (!sizeSpringRunning()) sizeFromW = sizeFromH = -1;   // at rest: the plain size again
        place();
        invalidateOutline();
    });
    /** The contents fading in and the ones fading out (they cross over during a size change). */
    private View content, oldContent;
    private final Spring contentAlpha = new Spring(Spring.EFFECTS_DEFAULT, 0.002f, a -> {
        // Each is mostly visible at the middle, so the controls both styles share don't seem to vanish.
        if (content != null) content.setAlpha(clamp(a / 0.6f));
        if (oldContent != null) {
            oldContent.setAlpha(clamp((1f - a) / 0.6f));
            if (a >= 1f && !contentAlphaRunning()) {
                oldContent.setVisibility(GONE);
                oldContent.setAlpha(1f);
                oldContent = null;
            }
        }
    });

    private boolean contentAlphaRunning() {
        return contentAlpha != null && contentAlpha.running();
    }
    private final int slop;
    private float downX, downY, startTX, startTY;
    private boolean dragging, downOnSeek, downOnLyrics;
    /** Buttons and the seek bar: a tap on them is theirs, not a style change. */
    private final java.util.List<View> notTaps = new java.util.ArrayList<>();
    private float tapX, tapY;
    private long tapTime;
    private boolean tapOk, draggedThisTouch;

    private boolean sizeSpringRunning() {
        return sizeSpring != null && sizeSpring.running();
    }

    private void applyScale() {
        float scale = (0.9f + 0.1f * appearV) * (1f + 0.04f * liftV);
        setScaleX(scale);
        setScaleY(scale);
    }

    /** Where the card is, 0..1 across the room left beside it (-1 = not placed yet: the option's corner). */
    private float fx, fy;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            updateTime();
            if (getVisibility() == VISIBLE && Player.isPlaying(state)) main.postDelayed(this, TICK_MS);
        }
    };

    NowPlayingCard(Context context, Player player) {
        super(context);
        this.player = player;
        this.lyricsOn = NowPlaying.lyricsEnabled();
        this.preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
        // Before styles there was only big / small ("compact").
        int saved = NowPlayingSettings.Styles.index(preferences.getString("style", ""));
        if (saved < 0) {
            saved = preferences.getBoolean("compact", false) ? NowPlayingSettings.Styles.SMALL
                    : NowPlayingSettings.Styles.LARGE;
        }
        style = NowPlayingSettings.Styles.allowed(saved, NowPlayingSettings.Styles.enabled(preferences));
        lyricsHidden = preferences.getBoolean("lyrics_hidden", false);
        closed = preferences.getBoolean("closed", false);
        fx = preferences.getFloat("x", -1);
        fy = preferences.getFloat("y", -1);

        setTag(TAG_VIEW);
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                // Closed: a circle.
                float radius = closed ? Math.min(view.getWidth(), view.getHeight()) / 2f
                        : Math.min(dp(CORNER_DP), Math.min(view.getWidth(), view.getHeight()) / 2f);
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        setElevation(dp(8));
        setClickable(true);   // touches on the card don't reach the map
        setVisibility(GONE);

        // The picture, and a scrim over it (lighter at the top, where the picture shows).
        art = new ImageView(context);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        addView(art, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        artAlpha = new Spring(Spring.EFFECTS_DEFAULT, 0.002f, a -> art.setAlpha(clamp(a)));
        View scrimView = new View(context);
        scrimView.setBackground(scrim);
        addView(scrimView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        art0 = art;
        scrim0 = scrimView;

        // Big.
        LinearLayout bigLayout = new LinearLayout(context);
        bigLayout.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(PAD_DP);
        bigLayout.setPadding(pad, pad, pad, pad);
        // At the card's bottom, as tall as the large card: while the card changes size it is cut off at the top,
        // not squeezed, and its controls stay where the small card's are.
        addView(bigLayout, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.BOTTOM));
        big = bigLayout;

        // The handle: everything above the progress line (drag to move, tap to make small).
        LinearLayout handle = new LinearLayout(context);
        handle.setOrientation(LinearLayout.VERTICAL);
        bigLayout.addView(handle, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout top = new LinearLayout(context);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.TOP);
        handle.addView(top, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        appIcon = new ImageView(context);
        top.addView(appIcon, new LinearLayout.LayoutParams(dp(32), dp(32)));
        top.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1f));
        if (lyricsOn) {
            lyricsButton = iconButton(context, new Icon(Icon.LYRICS, TEXT), "Lyrics on or off");
            lyricsButton.setPadding(dp(14), dp(14), dp(14), dp(14));
            lyricsButton.setOnClickListener(v -> toggleLyrics());
            LinearLayout.LayoutParams lyricsButtonParams = new LinearLayout.LayoutParams(dp(48), dp(48));
            lyricsButtonParams.topMargin = -dp(CLOSE_INSET_DP);
            lyricsButtonParams.rightMargin = dp(4);
            top.addView(lyricsButton, lyricsButtonParams);
            showLyricsButton();
        }
        ImageView close = closeButton(context);
        notTaps.add(close);
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(dp(48), dp(48));
        closeParams.rightMargin = -dp(CLOSE_INSET_DP);
        closeParams.topMargin = -dp(CLOSE_INSET_DP);
        top.addView(close, closeParams);
        // The room between the icon and the title: the lyrics, or the picture when there are none.
        lyricsSpace = new View(context);
        handle.addView(lyricsSpace, new LinearLayout.LayoutParams(1, 0, 1f));
        lyricsScroll = new ScrollView(context);
        lyricsScroll.setVerticalScrollBarEnabled(false);
        lyricsScroll.setOverScrollMode(OVER_SCROLL_NEVER);
        lyricsScroll.setVerticalFadingEdgeEnabled(true);
        lyricsScroll.setFadingEdgeLength(dp(36));
        lyricsList = new LinearLayout(context);
        lyricsList.setOrientation(LinearLayout.VERTICAL);
        lyricsScroll.addView(lyricsList, new ScrollView.LayoutParams(ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams lyricsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        lyricsParams.topMargin = dp(8);
        lyricsParams.bottomMargin = dp(12);
        handle.addView(lyricsScroll, lyricsParams);
        lyricsScroll.setVisibility(GONE);
        lyricsScroll.setOnTouchListener((v, e) -> {
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                touchingLyrics = true;
                scrolledAt = SystemClock.uptimeMillis();
                main.removeCallbacks(backToLine);
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                // Back to the line being sung 1.5 s after the finger lifts, or when the next line starts if sooner.
                touchingLyrics = false;
                scrolledAt = SystemClock.uptimeMillis();
                if (lyricsSynced) main.postDelayed(backToLine, READ_MS);
            }
            return false;
        });
        lyricsScroll.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (b - t != ob - ot) {
                scaleLyrics(b - t);
                padLyrics();
                if (litLine >= 0) lyricsScroll.post(() -> follow(false));
            }
        });

        title = scrolling(context, 24, TEXT, true);
        artist = scrolling(context, 16, TEXT_DIM, false);
        handle.addView(title);
        handle.addView(artist);

        progress = new WavyProgress(context);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(36));
        progressParams.topMargin = dp(8);
        bigLayout.addView(progress, progressParams);

        LinearLayout times = new LinearLayout(context);
        times.setOrientation(LinearLayout.HORIZONTAL);
        bigLayout.addView(times, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        elapsed = text(context, 12, TEXT_DIM, false);
        total = text(context, 12, TEXT_DIM, false);
        total.setGravity(Gravity.END);
        times.addView(elapsed, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        times.addView(total, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        progress.setOnSeek((pos, done) -> {
            elapsed.setText(time(pos));
            if (done) player.seekTo(pos);
        });

        // Play/pause (a big morphing pill), previous, next.
        LinearLayout controls = new LinearLayout(context);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams controlsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(72));
        controlsParams.topMargin = dp(10);
        bigLayout.addView(controls, controlsParams);
        play = new MorphButton(context, new Icon(Icon.PLAY, 0xFF003544));
        play.setPadding(dp(22), dp(22), dp(22), dp(22));
        play.setOnClickListener(v -> player.playPause());
        controls.addView(play, new LinearLayout.LayoutParams(dp(128), dp(72)));
        controls.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1f));
        previousIcon = new Icon(Icon.PREVIOUS, TEXT);
        previous = iconButton(context, previousIcon, "Previous");
        previous.setOnClickListener(v -> player.previous());
        controls.addView(previous, new LinearLayout.LayoutParams(dp(64), dp(64)));
        controls.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1f));
        nextIcon = new Icon(Icon.NEXT, TEXT);
        next = iconButton(context, nextIcon, "Next");
        next.setOnClickListener(v -> player.next());
        LinearLayout.LayoutParams nextParams = new LinearLayout.LayoutParams(dp(64), dp(64));
        nextParams.rightMargin = -dp(NEXT_INSET_DP);
        controls.addView(next, nextParams);

        // Small: title, artist and play/pause.
        LinearLayout smallLayout = new LinearLayout(context);
        smallLayout.setOrientation(LinearLayout.HORIZONTAL);
        smallLayout.setOrientation(LinearLayout.VERTICAL);
        smallLayout.setPadding(pad, pad, pad, pad);
        addView(smallLayout, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        small = smallLayout;
        LinearLayout smallTop = new LinearLayout(context);
        smallTop.setOrientation(LinearLayout.HORIZONTAL);
        smallTop.setGravity(Gravity.TOP);
        smallLayout.addView(smallTop, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        LinearLayout smallTexts = new LinearLayout(context);
        smallTexts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams smallTextsParams = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        smallTextsParams.rightMargin = dp(4);
        smallTop.addView(smallTexts, smallTextsParams);
        smallTitle = scrolling(context, 20, TEXT, true);
        smallArtist = scrolling(context, 15, TEXT_DIM, false);
        smallTexts.addView(smallTitle);
        smallTexts.addView(smallArtist);
        LinearLayout.LayoutParams smallCloseParams = new LinearLayout.LayoutParams(dp(48), dp(48));
        smallCloseParams.rightMargin = -dp(CLOSE_INSET_DP);
        smallCloseParams.topMargin = -dp(CLOSE_INSET_DP);
        ImageView smallClose = closeButton(context);
        notTaps.add(smallClose);
        smallTop.addView(smallClose, smallCloseParams);

        LinearLayout smallControls = new LinearLayout(context);
        smallControls.setOrientation(LinearLayout.HORIZONTAL);
        smallControls.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams smallControlsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(72));
        smallControlsParams.topMargin = dp(10);
        smallLayout.addView(smallControls, smallControlsParams);
        smallPlay = new MorphButton(context, new Icon(Icon.PLAY, 0xFF003544));
        smallPlay.setPadding(dp(22), dp(22), dp(22), dp(22));
        smallPlay.setOnClickListener(v -> player.playPause());
        smallControls.addView(smallPlay, new LinearLayout.LayoutParams(dp(128), dp(72)));
        smallControls.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1f));
        smallPrevious = iconButton(context, new Icon(Icon.PREVIOUS, TEXT), "Previous");
        smallPrevious.setOnClickListener(v -> player.previous());
        smallControls.addView(smallPrevious, new LinearLayout.LayoutParams(dp(64), dp(64)));
        smallControls.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1f));
        smallNext = iconButton(context, new Icon(Icon.NEXT, TEXT), "Next");
        smallNext.setOnClickListener(v -> player.next());
        LinearLayout.LayoutParams smallNextParams = new LinearLayout.LayoutParams(dp(64), dp(64));
        smallNextParams.rightMargin = -dp(NEXT_INSET_DP);
        smallControls.addView(smallNext, smallNextParams);

        // Closed: a round music button (drag to move, tap to open the card).
        bubble = new ImageView(context);
        bubbleBackground.setShape(GradientDrawable.OVAL);
        bubble.setBackground(bubbleBackground);
        bubble.setScaleType(ImageView.ScaleType.FIT_CENTER);
        bubble.setImageDrawable(bubbleIcon);   // until the music app's icon is known
        int bubblePad = dp(16);
        bubble.setPadding(bubblePad, bubblePad, bubblePad, bubblePad);
        bubble.setContentDescription("Open the music card");
        addView(bubble, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        // Taps (drags anywhere on the card move it: onInterceptTouchEvent).
        // A tap anywhere on the card but its buttons and seek bar changes its style (dispatchTouchEvent).
        java.util.Collections.addAll(notTaps, play, previous, next, smallPlay, smallPrevious, smallNext, progress);
        if (lyricsButton != null) notTaps.add(lyricsButton);
        bubble.setOnClickListener(v -> setClosed(false));
        applyColors(ArtColors.DEFAULT, false);
        applyCompact();
        addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (r - l != or - ol || b - t != ob - ot) place();
        });
    }

    // Player.

    @Override
    public void onPlayerChanged(MediaMetadata m, PlaybackState s, Bundle e) {
        metadata = m;
        state = s;
        extras = e;
        String songTitle = m == null ? null : m.getString(MediaMetadata.METADATA_KEY_TITLE);
        int st = s == null ? PlaybackState.STATE_NONE : s.getState();
        boolean show = !TextUtils.isEmpty(songTitle) && st != PlaybackState.STATE_NONE
                && st != PlaybackState.STATE_STOPPED && st != PlaybackState.STATE_ERROR;
        boolean appearing = show && getVisibility() != VISIBLE;
        setVisibility(show ? VISIBLE : GONE);
        if (appearing) {
            appear.snapTo(0f);
            appear.animateTo(1f);
        }
        if (!show) {
            main.removeCallbacks(tick);
            return;
        }

        String songArtist = first(m, MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_ALBUM_ARTIST,
                MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
        // Morphe's lyrics can show the sung line as the session's title ("lyrics in media session"): YouTube Music
        // then also sends the real title and artist.
        String realTitle = extra(NowPlayingAccess.KEY_TITLE), realArtist = extra(NowPlayingAccess.KEY_ARTIST);
        if (!TextUtils.isEmpty(realTitle)) {
            songTitle = realTitle;
            songArtist = realArtist;
        }
        boolean hasArtist = !TextUtils.isEmpty(songArtist);
        title.setText(songTitle);
        smallTitle.setText(songTitle);
        artist.setText(hasArtist ? songArtist : "");
        smallArtist.setText(hasArtist ? songArtist : "");
        artist.setVisibility(hasArtist ? VISIBLE : GONE);
        smallArtist.setVisibility(hasArtist ? VISIBLE : GONE);

        duration = Math.max(0, m.getLong(MediaMetadata.METADATA_KEY_DURATION));
        progress.setEnabled(duration > 0 && Player.can(s, PlaybackState.ACTION_SEEK_TO));
        total.setText(duration > 0 ? time(duration) : "");

        boolean playing = Player.isPlaying(s);
        play.setPlaying(playing);
        smallPlay.setPlaying(playing);
        enable(previous, Player.can(s, PlaybackState.ACTION_SKIP_TO_PREVIOUS));
        enable(next, Player.can(s, PlaybackState.ACTION_SKIP_TO_NEXT));
        enable(smallPrevious, Player.can(s, PlaybackState.ACTION_SKIP_TO_PREVIOUS));
        enable(smallNext, Player.can(s, PlaybackState.ACTION_SKIP_TO_NEXT));

        showAppIcon();
        showArt(m);
        updateTime();
        showLyrics();
        main.removeCallbacks(tick);
        if (playing) main.postDelayed(tick, TICK_MS);
    }

    private void updateTime() {
        if (metadata == null) return;
        long pos = Player.position(state);
        if (duration > 0) pos = Math.min(pos, duration);
        progress.set(pos, duration, Player.isPlaying(state));
        if (!progress.isDragging()) elapsed.setText(time(pos));
    }

    private void showAppIcon() {
        String pkg = player.connectedPackage();
        if (pkg == null || pkg.equals(iconPackage)) return;
        iconPackage = pkg;
        try {
            Drawable icon = getContext().getPackageManager().getApplicationIcon(pkg);
            appIcon.setImageDrawable(icon);
            appIcon.setVisibility(VISIBLE);
            // The round button (card closed) shows the music app's icon as it is now.
            Drawable bubbleImage = getContext().getPackageManager().getApplicationIcon(pkg);
            bubble.setImageDrawable(bubbleImage);
            bubble.setPadding(0, 0, 0, 0);
        } catch (Throwable t) {
            appIcon.setVisibility(INVISIBLE);
            bubble.setImageDrawable(bubbleIcon);
            int pad = dp(16);
            bubble.setPadding(pad, pad, pad, pad);
        }
    }

    // Picture and colours.

    private void showArt(MediaMetadata m) {
        final Bitmap bitmap = Art.bitmapOf(m);
        final String uri = Art.uriOf(m);
        String key = bitmap != null ? "bitmap:" + System.identityHashCode(bitmap) : uri;
        if (key != null && key.equals(artKey)) return;
        artKey = key;
        if (bitmap != null) {
            setArt(bitmap);
            return;
        }
        Bitmap cached = Art.cached(uri);
        if (cached != null) {
            setArt(cached);
            return;
        }
        if (uri == null) {
            setArt(null);
            return;
        }
        final Context app = getContext().getApplicationContext();
        NowPlaying.background(() -> {
            Bitmap loaded = Art.load(app, uri);
            ArtColors c = ArtColors.of(loaded);
            main.post(() -> {
                if (uri.equals(artKey)) setArt(loaded, c);
            });
        });
    }

    private void setArt(Bitmap bitmap) {
        setArt(bitmap, ArtColors.of(bitmap));
    }

    private void setArt(Bitmap bitmap, ArtColors c) {
        art.setImageBitmap(bitmap);
        if (bitmap != null) {
            artAlpha.snapTo(0f);
            artAlpha.animateTo(1f);
        }
        applyColors(c, true);
    }

    /** Scrim, wave and play button in the picture's colours (springing from the last ones). */
    private void applyColors(ArtColors to, boolean animate) {
        if (!animate) {
            colorsFrom = colors = to;
            colorSpring.snapTo(1f);
            return;
        }
        // Start from the colours on screen now, even if the last change hasn't finished.
        colorsFrom = blend(colorsFrom, colors, clamp(colorSpring.value()));
        colors = to;
        colorSpring.snapTo(0f);
        colorSpring.animateTo(1f);
    }

    private void mixColors(float f) {
        f = clamp(f);
        paint((int) mix.evaluate(f, colorsFrom.accent, colors.accent),
                (int) mix.evaluate(f, colorsFrom.onAccent, colors.onAccent),
                (int) mix.evaluate(f, colorsFrom.scrim, colors.scrim),
                (int) mix.evaluate(f, colorsFrom.track, colors.track));
    }

    private ArtColors blend(ArtColors a, ArtColors b, float f) {
        return ArtColors.mixed((int) mix.evaluate(f, a.accent, b.accent), (int) mix.evaluate(f, a.onAccent, b.onAccent),
                (int) mix.evaluate(f, a.scrim, b.scrim), (int) mix.evaluate(f, a.track, b.track));
    }

    private void paint(int accent, int onAccent, int scrimColor, int track) {
        // Lighter at the top so the picture shows; dark enough at the bottom for white text (4.5:1 or more).
        scrim.setColors(new int[]{withAlpha(scrimColor, 0x59), withAlpha(scrimColor, 0xB3),
                withAlpha(scrimColor, 0xF0)});
        setBackgroundColor(scrimColor);
        progress.setColors(accent, track);
        play.setColors(accent, onAccent);
        smallPlay.setColors(accent, onAccent);
        bubbleBackground.setColor(accent);
        bubbleIcon.setColor(onAccent);
    }

    // Lyrics: the lyrics YouTube Music's Morphe "Third-party lyrics" has for the song, sent in the session's extras.
    // Nothing shows while there are none (no Morphe lyrics, turned off, looking, not found): the picture shows instead.

    private void showLyrics() {
        if (!lyricsWanted()) {
            lyricsId = null;
            setLyricsShown(false);
            return;
        }
        String state = extra(NowPlayingAccess.KEY_STATE);
        boolean synced = NowPlayingAccess.SYNCED.equals(state);
        String[] lines = synced || NowPlayingAccess.UNSYNCED.equals(state) ? stringArray(NowPlayingAccess.KEY_LINES)
                : null;
        if (lines == null || lines.length == 0) {
            lyricsId = null;
            setLyricsShown(false);
            return;
        }
        String id = extra(NowPlayingAccess.KEY_LYRICS_ID);
        if (!Objects.equals(id, lyricsId) || synced != lyricsSynced) {
            lyricsId = id;
            lyricsSynced = synced;
            buildLyrics(lines, longArray(NowPlayingAccess.KEY_TIMES), synced);
        }
        setLyricsShown(true);
        if (synced) light(intExtra(NowPlayingAccess.KEY_INDEX));
    }

    /** Lyrics on the card: the patch option, the card's lyrics button, and room for them on this screen. */
    private boolean lyricsWanted() {
        return lyricsOn && !lyricsHidden;
    }

    /** The lyrics button: lyrics on or off, the card keeps its size (the song's picture shows when they are off). */
    private void toggleLyrics() {
        lyricsHidden = !lyricsHidden;
        preferences.edit().putBoolean("lyrics_hidden", lyricsHidden).apply();
        showLyricsButton();
        showLyrics();
    }

    private void showLyricsButton() {
        if (lyricsButton == null) return;
        lyricsButton.setAlpha(lyricsHidden ? 0.45f : 1f);   // dimmed: lyrics off
        lyricsButton.setContentDescription(lyricsHidden ? "Show lyrics" : "Hide lyrics");
    }

    private void setLyricsShown(boolean shown) {
        lyricsScroll.setVisibility(shown ? VISIBLE : GONE);
        lyricsSpace.setVisibility(shown ? GONE : VISIBLE);
    }

    private void buildLyrics(String[] lines, long[] times, boolean synced) {
        lyricsList.removeAllViews();
        litLine = -1;
        scrolledAt = 0;
        for (int i = 0; i < lines.length; i++) {
            TextView t = new TextView(getContext());
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, lyricsSp);
            t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            t.setLineSpacing(0, 1.1f);
            t.setText(TextUtils.isEmpty(lines[i]) ? "♪" : lines[i]);   // long lines wrap, nothing is cut off
            t.setTextColor(synced ? LYRIC_DIM : TEXT_DIM);
            t.setPadding(0, dp(5), 0, dp(5));
            lyricsList.addView(t, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
        }
        padLyrics();
        lyricsScroll.scrollTo(0, 0);
    }

    /** The lyrics' text size for the room they have: 20 sp, smaller where only a line or two fits (down to 15). */
    private float lyricsSp = 20f;

    private void scaleLyrics(int height) {
        float sp = height >= dp(150) ? 20f : height >= dp(100) ? 18f : height >= dp(70) ? 16f : 15f;
        if (sp == lyricsSp) return;
        lyricsSp = sp;
        for (int i = 0; i < lyricsList.getChildCount(); i++) {
            ((TextView) lyricsList.getChildAt(i)).setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        }
    }

    /** Timed lyrics get room above and below, so the first and last lines can be in the middle too. */
    private void padLyrics() {
        int pad = lyricsSynced ? lyricsScroll.getHeight() / 2 : 0;
        if (lyricsList.getPaddingTop() != pad) lyricsList.setPadding(0, pad, 0, pad);
    }

    /** Lights the line being sung and scrolls it to the middle. */
    private void light(int index) {
        if (index == litLine) return;
        if (litLine >= 0 && litLine < lyricsList.getChildCount()) {
            ((TextView) lyricsList.getChildAt(litLine)).setTextColor(LYRIC_DIM);
        }
        litLine = index;
        if (index >= 0 && index < lyricsList.getChildCount()) {
            ((TextView) lyricsList.getChildAt(index)).setTextColor(TEXT);
        }
        if (!touchingLyrics) {   // a new line ends reading by hand
            scrolledAt = 0;
            main.removeCallbacks(backToLine);
        }
        lyricsScroll.post(() -> follow(true));
    }

    private void follow(boolean smooth) {
        if (SystemClock.uptimeMillis() - scrolledAt < READ_MS - 50) return;   // the user is reading by hand
        if (lyricsScroll.getHeight() == 0) return;
        int y = 0;
        if (litLine >= 0 && litLine < lyricsList.getChildCount()) {
            View line = lyricsList.getChildAt(litLine);
            y = line.getTop() + line.getHeight() / 2 - lyricsScroll.getHeight() / 2;
        }
        if (smooth) lyricsScroll.smoothScrollTo(0, Math.max(0, y));
        else lyricsScroll.scrollTo(0, Math.max(0, y));
    }

    private String[] stringArray(String key) {
        try {
            return extras == null ? null : extras.getStringArray(key);
        } catch (Throwable t) {
            return null;
        }
    }

    private long[] longArray(String key) {
        try {
            return extras == null ? null : extras.getLongArray(key);
        } catch (Throwable t) {
            return null;
        }
    }

    private int intExtra(String key) {
        try {
            return extras == null ? -1 : extras.getInt(key, -1);
        } catch (Throwable t) {
            return -1;
        }
    }

    private String extra(String key) {
        try {
            return extras == null ? null : extras.getString(key);
        } catch (Throwable t) {
            return null;
        }
    }

    // Small / big, moving.

    // Small / big / closed: the card's shape morphs from one size to the other while the new contents fade in.

    private boolean[] enabledStyles() {
        return NowPlayingSettings.Styles.enabled(preferences);
    }

    /** A tap: the next style that is on (large → medium → small → large). */
    private void nextStyle() {
        int next = NowPlayingSettings.Styles.next(style, enabledStyles());
        if (next != style) setStyle(next);
    }

    private void setStyle(int to) {
        morph(() -> {
            style = to;
            preferences.edit().putString("style", NowPlayingSettings.Styles.name(style)).apply();
        });
    }

    private void setClosed(boolean close) {
        if (closed == close) return;
        morph(() -> {
            closed = close;
            preferences.edit().putBoolean("closed", closed).apply();
        });
    }

    private void morph(Runnable change) {
        int fromW = getWidth(), fromH = getHeight();
        View before = closed ? bubble : shownCompact ? small : big;
        if (oldContent != null && oldContent != before) oldContent.setVisibility(GONE);
        change.run();
        applyCompact();
        if (fromW <= 0 || fromH <= 0 || getVisibility() != VISIBLE || !isAttachedToWindow()) {
            place();
            return;
        }
        sizeSpring.snapTo(0f);
        sizeFromW = fromW;
        sizeFromH = fromH;
        sizeT = 0f;
        place();
        sizeSpring.animateTo(1f);
        // The old contents fade out while the new ones fade in, as the shape changes.
        content = closed ? bubble : isCompact() ? small : big;
        oldContent = before != content ? before : null;
        if (oldContent != null) oldContent.setVisibility(VISIBLE);
        content.setAlpha(0f);
        contentAlpha.snapTo(0f);
        contentAlpha.animateTo(1f);
    }

    private void applyCompact() {
        shownCompact = isCompact();
        big.setVisibility(!closed && !shownCompact ? VISIBLE : GONE);
        small.setVisibility(!closed && shownCompact ? VISIBLE : GONE);
        art0.setVisibility(closed ? GONE : VISIBLE);
        scrim0.setVisibility(closed ? GONE : VISIBLE);
        bubble.setVisibility(closed ? VISIBLE : GONE);
        for (View v : new View[]{big, small, bubble}) v.setAlpha(1f);
        invalidateOutline();
        place();
    }

    // Sizes for any screen. The big card needs about 300 dp of width (play, previous, next) and 280 dp of height
    // without lyrics; lyrics need about 100 dp more.

    /** Maps' screen size (width, height), or null before it is laid out. */
    private int[] screen() {
        View parent = (View) getParent();
        return parent == null || parent.getWidth() == 0 ? null : new int[]{parent.getWidth(), parent.getHeight()};
    }

    /** Room for the card: Maps' screen without the edge spaces. */
    private int roomW(int[] sc) {
        return sc[0] - 2 * dp(EDGE_DP);
    }

    private int roomH(int[] sc) {
        return sc[1] - 2 * dp(EDGE_DP);
    }

    /** The big card fits this screen's height (a short screen, like a phone on its side, gets the small one). */
    private boolean bigFits() {
        int[] sc = screen();
        return sc == null || roomH(sc) >= dp(290);
    }

    private boolean isCompact() {
        return style == NowPlayingSettings.Styles.SMALL || !bigFits();
    }

    /**
     * The width the card is heading to, big or small: 440 dp, or 60% of a wide screen if that is less (not under
     * 340 dp); a narrow screen (under 600 dp, like a phone upright) gets all its width. Closed: 64 dp.
     */
    private int targetWidth() {
        if (closed) return dp(64);
        int[] sc = screen();
        if (sc == null) return dp(440);
        int room = roomW(sc);
        if (sc[0] < dp(600)) return Math.max(1, room);
        int want = Math.min(dp(440), Math.max(dp(340), (int) (sc[0] * 0.6f)));
        return Math.max(1, Math.min(want, room));
    }

    /** Large: 440 dp tall, at most the screen's height. Small: as tall as its rows. */
    private int targetHeight() {
        if (closed) return dp(64);
        if (isCompact()) {
            small.measure(MeasureSpec.makeMeasureSpec(targetWidth(), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            return small.getMeasuredHeight();
        }
        return largeHeight();
    }

    /** The large card: 440 dp tall, at most the room on the screen. */
    private int largeHeight() {
        int want = dp(440);
        int[] sc = screen();
        if (sc != null) want = Math.min(want, roomH(sc));
        return Math.max(1, want);
    }

    /** The card's width now (part of the way there while it morphs). */
    int width() {
        int to = targetWidth();
        return sizeFromW < 0 ? to : Math.max(1, Math.round(sizeFromW + (to - sizeFromW) * sizeT));
    }

    /** The card's height now; small and at rest: as tall as its rows. */
    int height() {
        if (sizeFromH < 0) return isCompact() && !closed ? ViewGroup.LayoutParams.WRAP_CONTENT : targetHeight();
        int to = targetHeight();
        return Math.max(1, Math.round(sizeFromH + (to - sizeFromH) * sizeT));
    }

    // Moving: drag the card up or down from anywhere on it (not the seek bar or the lyrics, which scroll). It stays at
    // the right of Maps' screen, lifts a little while held, stretches a little past the top and bottom, and springs
    // into place when let go.

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchDown(e);
                downOnSeek = !closed && !shownCompact && inside(progress, e);
                downOnLyrics = !closed && !shownCompact && lyricsScroll.getVisibility() == VISIBLE
                        && inside(lyricsScroll, e);
                return false;
            case MotionEvent.ACTION_MOVE:
                if (dragging) return true;
                float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                if (Math.hypot(dx, dy) <= slop || downOnSeek) return false;
                if (downOnLyrics) return false;   // the lyrics scroll
                startDrag(e);
                return true;
            default:
                return dragging;
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchDown(e);
                downOnSeek = downOnLyrics = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!dragging && Math.hypot(e.getRawX() - downX, e.getRawY() - downY) > slop) startDrag(e);
                if (dragging) dragTo(startTX + e.getRawX() - downX, startTY + e.getRawY() - downY);
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (dragging) endDrag();
                return true;
            default:
                return true;
        }
    }

    /** Sees every touch on the card first, to tell a tap (style change) from a drag, a scroll or a button press. */
    @Override
    public boolean dispatchTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            tapX = e.getRawX();
            tapY = e.getRawY();
            tapTime = e.getEventTime();
            draggedThisTouch = false;
            tapOk = !closed && !onControl(e);
        } else if (action == MotionEvent.ACTION_MOVE) {
            if (Math.hypot(e.getRawX() - tapX, e.getRawY() - tapY) > slop) tapOk = false;
        } else if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_DOWN) {
            tapOk = false;
        }
        boolean handled = super.dispatchTouchEvent(e);
        if (action == MotionEvent.ACTION_UP && tapOk && !draggedThisTouch && e.getEventTime() - tapTime < 500) {
            tapOk = false;
            nextStyle();
        }
        return handled;
    }

    private boolean onControl(MotionEvent e) {
        for (View v : notTaps) {
            if (v.isShown() && inside(v, e)) return true;
        }
        return false;
    }

    private void touchDown(MotionEvent e) {
        downX = e.getRawX();
        downY = e.getRawY();
        dragging = false;
    }

    private void startDrag(MotionEvent e) {
        dragging = true;
        draggedThisTouch = true;
        // Start from where the finger is now, so the card doesn't jump by the touch slop.
        downX = e.getRawX();
        downY = e.getRawY();
        posX.stop();
        posY.stop();
        startTX = getTranslationX();
        startTY = getTranslationY();
        lift.animateTo(1f, Spring.SPATIAL_FAST);
        getParent().requestDisallowInterceptTouchEvent(true);
    }

    /** Follows the finger; past the card's area it only goes a third as far (it stretches). */
    private void dragTo(float x, float y) {
        float[] b = bounds();
        if (b == null) return;
        // Sideways it gives a little (a quarter of the finger's way, 32 dp at most) and springs back when let go.
        float side = Math.max(-dp(32), Math.min(dp(32), (x - b[1]) / 4f));
        setTranslationX(b[1] + side);
        setTranslationY(resist(y, b[2], b[3]));
    }

    private static float resist(float v, float min, float max) {
        if (v < min) return min - (min - v) / 3f;
        if (v > max) return max + (v - max) / 3f;
        return v;
    }

    private void endDrag() {
        dragging = false;
        lift.animateTo(0f);
        float[] b = bounds();
        if (b == null) return;
        float x = Math.max(b[0], Math.min(b[1], getTranslationX()));
        float y = Math.max(b[2], Math.min(b[3], getTranslationY()));
        fx = b[1] > b[0] ? (x - b[0]) / (b[1] - b[0]) : 1f;
        fy = b[3] > b[2] ? (y - b[2]) / (b[3] - b[2]) : 0f;
        preferences.edit().putFloat("x", fx).putFloat("y", fy).apply();
        posX.snapTo(getTranslationX());
        posY.snapTo(getTranslationY());
        posX.animateTo(x);
        posY.animateTo(y);
    }

    private boolean inside(View v, MotionEvent e) {
        if (v.getVisibility() != VISIBLE || v.getWidth() == 0) return false;
        android.graphics.Rect r = new android.graphics.Rect();
        v.getDrawingRect(r);
        offsetDescendantRectToMyCoords(v, r);
        return r.contains((int) e.getX(), (int) e.getY());
    }

    /** Puts the card at its place, inside its area. Called again when Maps' screen or the card changes size. */
    void place() {
        if (!closed && isCompact() != shownCompact) {   // the screen changed: big no longer fits, or fits again
            applyCompact();
            return;
        }
        ViewGroup.LayoutParams p = getLayoutParams();
        if (p != null && (p.width != width() || p.height != height())) {
            p.width = width();
            p.height = height();
            setLayoutParams(p);
        }
        ViewGroup.LayoutParams bp = big.getLayoutParams();
        int bigH = largeHeight();
        if (bp != null && bp.height != bigH) {
            bp.height = bigH;
            big.setLayoutParams(bp);
        }
        if (dragging || posX.running() || posY.running()) return;
        float[] b = bounds();
        if (b == null) return;
        if (fx < 0 || fy < 0) {
            String corner = NowPlaying.position();
            fx = 1f;
            fy = corner.startsWith("bottom") ? 1f : 0f;
        }
        setTranslationX(b[0] + clamp(fx) * (b[1] - b[0]));
        setTranslationY(b[2] + clamp(fy) * (b[3] - b[2]));
    }

    /** Where the card's top left can be (min x, max x, min y, max y): at the right of Maps' screen, up or down. */
    private float[] bounds() {
        View parent = (View) getParent();
        if (parent == null || parent.getWidth() == 0) return null;
        ViewGroup.LayoutParams p = getLayoutParams();
        int w = p != null && p.width > 0 ? p.width : getWidth();
        int h = p != null && p.height > 0 ? p.height : getHeight();
        if (w <= 0 || h <= 0) return null;
        int m = dp(EDGE_DP);
        float maxX = Math.max(m, parent.getWidth() - w - m);
        float minX = maxX;
        float maxY = Math.max(m, parent.getHeight() - h - m);
        // Above Maps' Google logo when it is under the card, with the space Maps leaves between its round buttons.
        // Found by its id: if Google removes or renames it, the card just keeps its usual space from the edge.
        Rect logo = logoRect(parent);
        if (logo != null && logo.left < maxX + w && logo.right > maxX) {
            maxY = Math.max(m, Math.min(maxY, logo.top - buttonGap() - h));
        }
        return new float[]{minX, maxX, m, maxY};
    }

    private View logo, settingsButton, speakerButton;
    private final Rect logoBox = new Rect(), shapeBox = new Rect();
    private final android.graphics.Outline shape = new android.graphics.Outline();

    /** Maps' Google logo on Maps' screen, or null (not found, hidden or empty). */
    private Rect logoRect(View parent) {
        try {
            if (logo == null || !logo.isAttachedToWindow()) logo = mapsView(parent, "map_buttons_view_branding_watermark_container");
            if (logo == null || !logo.isShown() || logo.getWidth() == 0 || logo.getHeight() == 0) return null;
            logo.getDrawingRect(logoBox);
            ((ViewGroup) parent).offsetDescendantRectToMyCoords(logo, logoBox);
            return logoBox;
        } catch (Throwable t) {
            return null;
        }
    }

    /** The space between Maps' settings and speaker buttons (what they show, not their touch areas); 16 dp if unknown. */
    private int buttonGap() {
        try {
            View parent = (View) getParent();
            if (settingsButton == null || !settingsButton.isAttachedToWindow()) {
                settingsButton = mapsView(parent, "map_buttons_view_settings_button");
                speakerButton = mapsView(parent, "map_buttons_view_mute_container");
            }
            if (settingsButton != null && speakerButton != null && settingsButton.isShown() && speakerButton.isShown()) {
                int bottom = shapeOf((ViewGroup) parent, settingsButton).bottom;
                int top = shapeOf((ViewGroup) parent, speakerButton).top;
                if (top > bottom && top - bottom < dp(80)) return top - bottom;
            }
        } catch (Throwable ignored) {
        }
        return dp(16);
    }

    /** What [v] shows (its outline, or its first child's), on Maps' screen. */
    private Rect shapeOf(ViewGroup parent, View v) {
        View shown = v;
        if (!outlineOf(v) && v instanceof ViewGroup && ((ViewGroup) v).getChildCount() > 0) {
            shown = ((ViewGroup) v).getChildAt(0);
            if (!outlineOf(shown)) shown.getDrawingRect(shapeBox);
        }
        parent.offsetDescendantRectToMyCoords(shown, shapeBox);
        return new Rect(shapeBox);
    }

    private boolean outlineOf(View v) {
        shapeBox.setEmpty();
        ViewOutlineProvider provider = v.getOutlineProvider();
        if (provider == null || v.getWidth() == 0) return false;
        shape.setEmpty();
        provider.getOutline(v, shape);
        return shape.getRect(shapeBox) && !shapeBox.isEmpty();
    }

    private View mapsView(View parent, String name) {
        int id = getResources().getIdentifier(name, "id", getContext().getPackageName());
        if (id == 0) id = getResources().getIdentifier(name, "id", "com.google.android.apps.maps");
        return id == 0 ? null : parent.findViewById(id);
    }

    /** Small: as tall as its row (the picture behind it must not make the card grow to its own height). */
    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        ViewGroup.LayoutParams p = getLayoutParams();
        boolean wrap = p != null && p.height == ViewGroup.LayoutParams.WRAP_CONTENT;
        if (wrap && shownCompact && !closed && MeasureSpec.getMode(widthSpec) == MeasureSpec.EXACTLY) {
            small.measure(widthSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            heightSpec = MeasureSpec.makeMeasureSpec(small.getMeasuredHeight(), MeasureSpec.EXACTLY);
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    // Attached / detached.

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        player.addListener(this);
        preferences.registerOnSharedPreferenceChangeListener(stylesChanged);
    }

    @Override
    protected void onDetachedFromWindow() {
        player.removeListener(this);
        preferences.unregisterOnSharedPreferenceChangeListener(stylesChanged);
        main.removeCallbacks(tick);
        main.removeCallbacks(backToLine);
        for (Spring spring : new Spring[]{colorSpring, artAlpha, appear, lift, posX, posY, sizeSpring, contentAlpha}) {
            spring.stop();
        }
        main.removeCallbacks(backToLine);
        sizeFromW = sizeFromH = -1;
        super.onDetachedFromWindow();
    }

    /** The card sits at the top left of Maps' screen and is moved to its place with translation. */
    static FrameLayout.LayoutParams layoutParams(NowPlayingCard card) {
        return new FrameLayout.LayoutParams(card.width(), card.height(), Gravity.TOP | Gravity.LEFT);
    }

    // Helpers.

    private static String first(MediaMetadata m, String... keys) {
        for (String k : keys) {
            String v = m.getString(k);
            if (!TextUtils.isEmpty(v)) return v;
        }
        return null;
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private static void enable(View v, boolean on) {
        v.setEnabled(on);
        v.setAlpha(on ? 1f : 0.38f);   // Material's disabled content opacity
    }

    private static float clamp(float f) {
        return Math.max(0f, Math.min(1f, f));
    }

    private static String time(long ms) {
        long s = ms / 1000;
        if (s >= 3600) return String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60);
        return String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60);
    }

    /** A line that scrolls sideways when it is too long (song titles and artists), instead of ending in "…". */
    private TextView scrolling(Context context, int sp, int color, boolean bold) {
        TextView t = text(context, sp, color, bold);
        t.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        t.setMarqueeRepeatLimit(-1);
        t.setHorizontalFadingEdgeEnabled(true);
        t.setFadingEdgeLength(dp(16));
        t.setSelected(true);   // marquee runs while selected
        return t;
    }

    private TextView text(Context context, int sp, int color, boolean bold) {
        TextView t = new TextView(context);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setIncludeFontPadding(false);
        t.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        if (bold) t.setPadding(0, 0, 0, dp(4));
        return t;
    }

    private ImageView closeButton(Context context) {
        ImageView b = iconButton(context, new Icon(Icon.CLOSE, TEXT), "Close the music card");
        b.setPadding(dp(14), dp(14), dp(14), dp(14));
        b.setOnClickListener(v -> setClosed(true));
        return b;
    }

    private ImageView iconButton(Context context, Icon icon, String description) {
        ImageView b = new ImageView(context);
        b.setImageDrawable(icon);
        int p = dp(18);
        b.setPadding(p, p, p, p);
        b.setContentDescription(description);
        b.setClickable(true);
        b.setFocusable(true);
        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
            b.setBackgroundResource(ripple.resourceId);
        }
        return b;
    }

    int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics()));
    }
}
