package app.mapsvoice.extension.nowplaying;

import android.animation.ArgbEvaluator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.RectF;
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
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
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
        if (MapCentre.KEY.equals(key)) {
            trackCentre();
            return;
        }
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
        if (!this.morphing) setElevation(restElevation() + dp(10) * Math.max(0f, v));
    });
    /** Springing into place after a drag. */
    private final Spring posX = new Spring(Spring.SPATIAL_DEFAULT, 0.5f, this::setTranslationX);
    private final Spring posY = new Spring(Spring.SPATIAL_DEFAULT, 0.5f, this::setTranslationY);
    // Open / close / small <-> large: a Material 3 Expressive container transform. The card's box is set once for
    // the whole motion (no layout on every frame); its visible shape - outline, clip and shadow - springs from the old
    // bounds and corners to the new ones on a spatial spring, while the old contents fade out over the first third of
    // the motion and the new ones fade in after it (fade through), riding with the shape.
    private boolean morphing;
    private final RectF morphFrom = new RectF(), morphTo = new RectF(), morphNow = new RectF();
    private final Rect morphBox = new Rect();
    private float radiusFrom, radiusTo, radiusNow, elevationFrom, elevationTo;
    /** The contents coming in and the ones going out. */
    private View content, oldContent;
    private final Spring morphSpring = new Spring(Spring.SPATIAL_DEFAULT, 0.001f, this::morphFrame);
    /** Closed: the same circle as Maps' settings and speaker buttons (size, colour, shadow), read from Maps. */
    private int closedSize, closedColor = Color.WHITE;
    private float closedElevation;
    private long lookedAt;

    private final int slop;
    private float downX, downY, startTX, startTY;
    private boolean dragging, downOnSeek, downOnLyrics;
    /** Buttons and the seek bar: a tap on them is theirs, not a style change. */
    private final java.util.List<View> notTaps = new java.util.ArrayList<>();
    private float tapX, tapY;
    private long tapTime;
    private boolean tapOk, draggedThisTouch;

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
        nearSide = preferences.getBoolean(NEAR_KEY, false);

        setTag(TAG_VIEW);
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                if (morphing) {
                    outline.setRoundRect(Math.round(morphNow.left - morphBox.left),
                            Math.round(morphNow.top - morphBox.top), Math.round(morphNow.right - morphBox.left),
                            Math.round(morphNow.bottom - morphBox.top), Math.max(0f, radiusNow));
                    return;
                }
                // Closed: a circle.
                float radius = closed ? Math.min(view.getWidth(), view.getHeight()) / 2f
                        : Math.min(dp(CORNER_DP), Math.min(view.getWidth(), view.getHeight()) / 2f);
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        closedSize = dp(64);
        setElevation(restElevation());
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
        smallLayout.setOrientation(LinearLayout.VERTICAL);
        // A little tighter top and bottom than the large card.
        smallLayout.setPadding(pad, pad - dp(4), pad, pad - dp(4));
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
                LinearLayout.LayoutParams.MATCH_PARENT, dp(64));
        smallControlsParams.topMargin = dp(6);
        smallLayout.addView(smallControls, smallControlsParams);
        smallPlay = new MorphButton(context, new Icon(Icon.PLAY, 0xFF003544));
        smallPlay.setPadding(dp(19), dp(19), dp(19), dp(19));
        smallPlay.setOnClickListener(v -> player.playPause());
        smallControls.addView(smallPlay, new LinearLayout.LayoutParams(dp(120), dp(64)));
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
        bubble.setContentDescription("Open the music card");
        addView(bubble, new LayoutParams(closedSize, closedSize, Gravity.TOP | Gravity.LEFT));
        bubblePadding();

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
            // The round button (card closed) shows the music app's icon as it is now: only its foreground (YouTube
            // Music: the red circle and play mark), not the white tile behind it, at the size Maps' icons have.
            Drawable bubbleImage = getContext().getPackageManager().getApplicationIcon(pkg);
            bubbleAdaptive = bubbleImage instanceof android.graphics.drawable.AdaptiveIconDrawable
                    && ((android.graphics.drawable.AdaptiveIconDrawable) bubbleImage).getForeground() != null;
            if (bubbleAdaptive) {
                bubbleImage = new IconFace(((android.graphics.drawable.AdaptiveIconDrawable) bubbleImage).getForeground());
            }
            bubble.setImageDrawable(bubbleImage);
            bubblePadding();
        } catch (Throwable t) {
            appIcon.setVisibility(INVISIBLE);
            bubbleAdaptive = false;
            bubble.setImageDrawable(bubbleIcon);
            bubblePadding();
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
        scrimBackground = scrimColor;
        applyBackground();
        progress.setColors(accent, track);
        play.setColors(accent, onAccent);
        smallPlay.setColors(accent, onAccent);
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

    private View shownContent() {
        return closed ? bubble : shownCompact ? small : big;
    }

    private void morph(Runnable change) {
        boolean shown = getVisibility() == VISIBLE && isAttachedToWindow() && getWidth() > 0 && getParent() != null;
        RectF from = morphing ? new RectF(morphNow) : new RectF(getTranslationX(), getTranslationY(),
                getTranslationX() + getWidth(), getTranslationY() + getHeight());
        float fromRadius = morphing ? radiusNow : restRadius(getWidth(), getHeight());
        float fromElevation = getElevation();
        View before = morphing ? content : shownContent();
        if (morphing && oldContent != null && oldContent != before) resetContent(oldContent, GONE);
        change.run();
        if (closed) mapsLook(true);
        if (!shown) {
            finishMorph();
            return;
        }
        int w = targetWidth(), h = targetHeight();
        float[] b = bounds(w, h);
        if (b == null) {
            finishMorph();
            return;
        }
        if (fx < 0 || fy < 0) {
            fx = 1f;
            fy = NowPlaying.position().startsWith("bottom") ? 1f : 0f;
        }
        float tx = b[0] + clamp(fx) * (b[1] - b[0]), ty = b[2] + clamp(fy) * (b[3] - b[2]);
        posX.stop();
        posY.stop();
        morphFrom.set(from);
        morphTo.set(tx, ty, tx + w, ty + h);
        radiusFrom = fromRadius;
        radiusTo = restRadius(w, h);
        elevationFrom = fromElevation;
        elevationTo = restElevation();
        // The box: both shapes fit in it all the way through.
        RectF union = new RectF(morphFrom);
        union.union(morphTo);
        morphBox.set((int) Math.floor(union.left), (int) Math.floor(union.top), (int) Math.ceil(union.right),
                (int) Math.ceil(union.bottom));

        shownCompact = isCompact();
        content = shownContent();
        oldContent = before != content ? before : null;
        for (View v : new View[]{big, small, bubble}) {
            v.setVisibility(v == content || v == oldContent ? VISIBLE : GONE);
        }
        art0.setVisibility(VISIBLE);
        scrim0.setVisibility(VISIBLE);
        ViewGroup.LayoutParams p = getLayoutParams();
        p.width = morphBox.width();
        p.height = morphBox.height();
        setLayoutParams(p);
        setTranslationX(morphBox.left);
        setTranslationY(morphBox.top);

        morphSpring.snapTo(0f);
        morphing = true;
        applyBackground();
        morphSpring.animateTo(1f);
        morphFrame(0f);
    }

    /** One frame of the transform: [t] runs 0 to 1 (a little past 1 as the spring settles). */
    private void morphFrame(float t) {
        if (!morphing) return;
        morphNow.set(lerp(morphFrom.left, morphTo.left, t), lerp(morphFrom.top, morphTo.top, t),
                lerp(morphFrom.right, morphTo.right, t), lerp(morphFrom.bottom, morphTo.bottom, t));
        radiusNow = lerp(radiusFrom, radiusTo, clamp(t));
        setElevation(lerp(elevationFrom, elevationTo, clamp(t)) + dp(10) * Math.max(0f, liftV));
        invalidateOutline();
        // Fade through: out over the first third, in from just before the middle.
        float out = clamp(1f - t / 0.33f), in = clamp((t - 0.3f) / 0.45f);
        ride(oldContent, out);
        ride(content, in);
        // The picture and its scrim follow the shape (cropped to it as it changes, not to the whole box).
        followShape(art0);
        followShape(scrim0);
        float art = content == bubble ? out : oldContent == bubble ? in : 1f;
        art0.setAlpha(art * clamp(artAlpha.value()));
        scrim0.setAlpha(art);
        if (!morphSpring.running()) finishMorph();
    }

    /** Keeps [v] on the moving shape: the card's contents at its bottom, the round button at its centre. */
    private void ride(View v, float alpha) {
        if (v == null) return;
        v.setAlpha(alpha);
        if (v == bubble) {
            v.setTranslationX(morphNow.centerX() - morphBox.left - closedSize / 2f);
            v.setTranslationY(morphNow.centerY() - morphBox.top - closedSize / 2f);
            float scale = 0.7f + 0.3f * alpha;   // the icon grows into place
            v.setScaleX(scale);
            v.setScaleY(scale);
        } else {
            v.setTranslationX(morphNow.left - morphBox.left);
            v.setTranslationY(morphNow.bottom - morphBox.bottom);
        }
    }

    private void resetContent(View v, int visibility) {
        v.setAlpha(1f);
        v.setTranslationX(0f);
        v.setTranslationY(0f);
        v.setScaleX(1f);
        v.setScaleY(1f);
        v.setVisibility(visibility);
    }

    private void followShape(View v) {
        LayoutParams lp = (LayoutParams) v.getLayoutParams();
        int w = Math.max(1, Math.round(morphNow.width())), h = Math.max(1, Math.round(morphNow.height()));
        if (lp.width != w || lp.height != h || lp.gravity != (Gravity.TOP | Gravity.LEFT)) {
            lp.width = w;
            lp.height = h;
            lp.gravity = Gravity.TOP | Gravity.LEFT;
            v.setLayoutParams(lp);
        }
        v.setTranslationX(morphNow.left - morphBox.left);
        v.setTranslationY(morphNow.top - morphBox.top);
    }

    private void fillCard(View v) {
        LayoutParams lp = (LayoutParams) v.getLayoutParams();
        if (lp.width != LayoutParams.MATCH_PARENT || lp.height != LayoutParams.MATCH_PARENT || lp.gravity != -1) {
            lp.width = LayoutParams.MATCH_PARENT;
            lp.height = LayoutParams.MATCH_PARENT;
            lp.gravity = -1;
            v.setLayoutParams(lp);
        }
        v.setTranslationX(0f);
        v.setTranslationY(0f);
    }

    /** The end of a transform (or none was shown): the plain card at its place. */
    private void finishMorph() {
        fillCard(art0);
        fillCard(scrim0);
        morphing = false;
        morphSpring.stop();
        if (oldContent != null) resetContent(oldContent, GONE);
        if (content != null) resetContent(content, VISIBLE);
        oldContent = null;
        art0.setAlpha(clamp(artAlpha.value()));
        scrim0.setAlpha(1f);
        setElevation(restElevation() + dp(10) * Math.max(0f, liftV));
        applyCompact();
        applyBackground();
    }

    private float restRadius(int w, int h) {
        return closed ? Math.min(w, h) / 2f : Math.min(dp(CORNER_DP), Math.min(w, h) / 2f);
    }

    private float restElevation() {
        return closed ? closedElevation : dp(8);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /**
     * Closed: the look of Maps' round settings button - its size, its colour as it draws (white by day, dark at
     * night) and its shadow. At most twice a second unless [now]; keeps 64 dp, white / dark grey if Maps' button
     * can't be read.
     */
    private void mapsLook(boolean now) {
        long time = SystemClock.uptimeMillis();
        if (!now && time - lookedAt < 500) return;
        lookedAt = time;
        View parent = (View) getParent();
        int size = dp(64);
        float elevation = dp(3);
        int color = 0;
        try {
            if (parent != null && (settingsButton == null || !settingsButton.isAttachedToWindow())) {
                settingsButton = mapsView(parent, "map_buttons_view_settings_button");
                speakerButton = mapsView(parent, "map_buttons_view_mute_container");
            }
            if (settingsButton != null && settingsButton.isShown()) {
                Rect r = shapeOf((ViewGroup) parent, settingsButton);
                if (r.width() > dp(24) && Math.abs(r.width() - r.height()) <= r.width() / 10) size = r.width();
                // The view that draws the circle (it has the round outline): the button, or its first child.
                View circle = settingsButton;
                if (!outlineOf(settingsButton) && settingsButton instanceof ViewGroup
                        && ((ViewGroup) settingsButton).getChildCount() > 0) {
                    circle = ((ViewGroup) settingsButton).getChildAt(0);
                }
                float e = circle.getElevation() + circle.getTranslationZ();
                if (e == 0) e = settingsButton.getElevation() + settingsButton.getTranslationZ();
                if (e > 0) elevation = e;
                if (android.os.Build.VERSION.SDK_INT >= 28) {
                    closedAmbient = circle.getOutlineAmbientShadowColor();
                    closedSpot = circle.getOutlineSpotShadowColor();
                }
            }
        } catch (Throwable ignored) {
        }
        // Fixed colours: white by day, Google's dark grey at night.
        boolean night = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        color = night ? 0xFF303134 : Color.WHITE;
        closedColor = color | 0xFF000000;
        closedElevation = elevation;
        bubbleBackground.setColor(closedColor);
        // The music note (no app icon): dark on a light button, light on a dark one.
        bubbleIcon.setColor(Color.luminance(closedColor) > 0.5f ? 0xFF3C4043 : 0xFFE8EAED);
        if (size != closedSize) {
            closedSize = size;
            ViewGroup.LayoutParams lp = bubble.getLayoutParams();
            lp.width = size;
            lp.height = size;
            bubble.setLayoutParams(lp);
            bubblePadding();
        }
        if (closed && !morphing) setElevation(restElevation() + dp(10) * Math.max(0f, liftV));
        applyBackground();
    }

    /**
     * The icon inside the round button: about the size of Maps' own button icons. An app icon's foreground layer has
     * its own margin built in (its logo is the middle half of it), so it fills the button.
     */
    private void bubblePadding() {
        int pad = bubbleAdaptive ? 0 : Math.round(closedSize * 0.22f);
        bubble.setPadding(pad, pad, pad, pad);
    }

    private boolean bubbleAdaptive;
    private int scrimBackground = Color.BLACK;
    private int closedAmbient = Color.BLACK, closedSpot = Color.BLACK;

    /**
     * The card's own background: the song's colour while open; closed, the round button's colour, so no ring of the
     * song's colour shows round the edge of the circle. Closed, the shadow also has Maps' buttons' shadow colours.
     */
    private void applyBackground() {
        boolean round = closed && !morphing;
        setBackgroundColor(round ? closedColor : scrimBackground);
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            setOutlineAmbientShadowColor(round ? closedAmbient : Color.BLACK);
            setOutlineSpotShadowColor(round ? closedSpot : Color.BLACK);
        }
    }

    /**
     * An app icon's foreground layer drawn the way the launcher shows the icon: the launcher shows its middle 72 of
     * 108 parts, so the logo here has the same size against the round button as against the icon's own circle.
     */
    private static final class IconFace extends Drawable {
        private final Drawable face;

        IconFace(Drawable face) {
            this.face = face;
        }

        @Override
        protected void onBoundsChange(Rect b) {
            int dx = b.width() / 4, dy = b.height() / 4;
            face.setBounds(b.left - dx, b.top - dy, b.right + dx, b.bottom + dy);
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            int saved = canvas.save();
            canvas.clipRect(getBounds());
            face.draw(canvas);
            canvas.restoreToCount(saved);
        }

        @Override
        public int getIntrinsicWidth() {
            int w = face.getIntrinsicWidth();
            return w <= 0 ? -1 : w * 2 / 3;
        }

        @Override
        public int getIntrinsicHeight() {
            int h = face.getIntrinsicHeight();
            return h <= 0 ? -1 : h * 2 / 3;
        }

        @Override
        public void setAlpha(int alpha) {
            face.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter filter) {
            face.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    @Override
    protected void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        post(() -> mapsLook(true));   // day / night
        minBigW = -1;   // text size or density changed: measure the large card's contents again
        post(this::place);
    }

    private void applyCompact() {
        if (morphing) return;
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

    /**
     * The big card fits this screen's height (a short screen, like a phone on its side, gets the small one): there is
     * room for all it shows (see {@link #minBigHeight}).
     */
    private boolean bigFits() {
        int[] sc = screen();
        return sc == null || roomH(sc) >= minBigHeight();
    }

    /**
     * Small for now (the large style is chosen): on the side of Maps' controls there isn't room for the large card
     * (say navigation started there). Large again when there is room.
     */
    private boolean forcedSmall;

    private boolean isCompact() {
        return style == NowPlayingSettings.Styles.SMALL || forcedSmall || !bigFits();
    }

    private int minBigW = -1, minBigH;

    /**
     * The large card's least height: all it shows - the icon row, title, artist, progress line, times and controls,
     * at this screen's text size - plus two lines of lyrics when lyrics are on. The large card is never shorter, so
     * nothing on it is ever cut off or squeezed; where there isn't that much room, the small card shows instead.
     */
    private int minBigHeight() {
        if (big == null || lyricsScroll == null || lyricsSpace == null) return dp(290);
        int w = openWidth();
        if (w == minBigW) return minBigH;
        int lyrics = lyricsScroll.getVisibility(), space = lyricsSpace.getVisibility();
        lyricsScroll.setVisibility(GONE);
        lyricsSpace.setVisibility(GONE);
        big.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        int h = big.getMeasuredHeight();
        lyricsScroll.setVisibility(lyrics);
        lyricsSpace.setVisibility(space);
        minBigW = w;
        minBigH = h + (lyricsOn ? dp(56) : 0);
        return minBigH;
    }

    /** The small card's height at the open width. */
    private int smallHeight() {
        small.measure(MeasureSpec.makeMeasureSpec(openWidth(), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        return small.getMeasuredHeight();
    }

    /**
     * The width the card is heading to, big or small: 400 dp, or 55% of a wide screen if that is less (not under
     * 320 dp); a narrow screen (under 600 dp, like a phone upright) gets all its width. Closed: Maps' button size.
     */
    private int targetWidth() {
        return closed ? closedSize : openWidth();
    }

    /** The open card's width (big or small). */
    private int openWidth() {
        int[] sc = screen();
        if (sc == null) return dp(400);
        int room = roomW(sc);
        if (sc[0] < dp(600)) return Math.max(1, room);
        int want = Math.min(dp(400), Math.max(dp(320), (int) (sc[0] * 0.55f)));
        return Math.max(1, Math.min(want, room));
    }

    /** Large: 440 dp tall, at most the screen's height. Small: as tall as its rows. */
    private int targetHeight() {
        if (closed) return closedSize;
        if (isCompact()) return smallHeight();
        return largeHeight();
    }

    /**
     * The large card: as tall as the free space between Maps' navigation card and trip card, less the space above and
     * below ({@link #LARGE_KEY}, measured while navigating and kept); 440 dp until that is known. Never under what it
     * shows ({@link #minBigHeight}), and at most the room on the screen.
     */
    private int largeHeight() {
        int want = dp(440);
        int measured = preferences.getInt(LARGE_KEY, 0);
        if (measured > 0) want = Math.min(want, measured);
        want = Math.max(want, minBigHeight());
        int[] sc = screen();
        if (sc != null) want = Math.min(want, roomH(sc));
        return Math.max(1, want);
    }

    /** The card's width at rest. */
    int width() {
        return targetWidth();
    }

    /** The card's height at rest; small: as tall as its rows. */
    int height() {
        return isCompact() && !closed ? ViewGroup.LayoutParams.WRAP_CONTENT : targetHeight();
    }

    // Moving: drag the card up or down from anywhere on it (not the seek bar or the lyrics, which scroll). It stays at
    // one side of Maps' screen (away from Maps' own controls), lifts a little while held, stretches a little past the top and bottom, and springs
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
        if (morphing) finishMorph();   // a drag mid-transform: the new shape at once, then it moves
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
        float[] xs = sideXs();
        if (xs == null) {
            // Only one place: sideways it gives a little (a quarter of the finger's way, 32 dp at most) and springs back.
            float side = Math.max(-dp(32), Math.min(dp(32), (x - b[1]) / 4f));
            setTranslationX(b[1] + side);
        } else {
            // Freely between the two places (stretching a little past them); let go, it goes to the nearer one.
            setTranslationX(resist(x, Math.min(xs[0], xs[1]), Math.max(xs[0], xs[1])));
        }
        setTranslationY(resist(y, b[2], b[3]));
    }

    /** {away x, near x} for this card, or null when it only fits away from Maps' controls. */
    private float[] sideXs() {
        View parent = (View) getParent();
        ViewGroup.LayoutParams p = getLayoutParams();
        int w = p != null && p.width > 0 ? p.width : getWidth();
        int h = p != null && p.height > 0 ? p.height : getHeight();
        if (parent == null || w <= 0 || h <= 0) return null;
        // The large card can go there if the small one fits: it turns small there (fitStyle).
        if (!closed && !isCompact()) h = Math.min(h, smallHeight());
        float[] near = nearBounds(parent, w, h);
        if (near == null) return null;
        return new float[]{awayBounds(parent, w, h)[0], near[0]};
    }

    private static float resist(float v, float min, float max) {
        if (v < min) return min - (min - v) / 3f;
        if (v > max) return max + (v - max) / 3f;
        return v;
    }

    /**
     * Maps' controls or panels moved: the card springs to its place now (its side, and up or down inside its space).
     * True if it is on its way.
     */
    private boolean settle() {
        if (dragging || morphing || closedMoving()) return false;
        float[] b = bounds();
        if (b == null) return false;
        float y = Math.max(b[2], Math.min(b[3], getTranslationY()));
        float dx = Math.abs(b[0] - getTranslationX()), dy = Math.abs(y - getTranslationY());
        if (dx < 1 && dy < 1) return false;
        posX.snapTo(getTranslationX());
        posY.snapTo(getTranslationY());
        posX.animateTo(b[0]);
        posY.animateTo(y);
        fy = b[3] > b[2] ? (y - b[2]) / (b[3] - b[2]) : 0f;
        return true;
    }

    private boolean closedMoving() {
        return posX.running() || posY.running();
    }

    private void endDrag() {
        dragging = false;
        lift.animateTo(0f);
        float[] xs = sideXs();
        boolean near = xs != null && Math.abs(getTranslationX() - xs[1]) < Math.abs(getTranslationX() - xs[0]);
        if (near != nearSide) {
            nearSide = near;
            preferences.edit().putBoolean(NEAR_KEY, near).apply();
            View parent = (View) getParent();
            fittedAt = 0;
            if (parent != null && fitStyle(parent)) return;   // small or large for that side, moving there
        }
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
        if (morphing) return;
        if (closed) mapsLook(false);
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


    /** The side the card last found Maps' controls away from (kept, for when none is on the screen). */
    private static final String SIDE_KEY = "card_on_right";

    /**
     * The card's side: away from Maps' own controls (its navigation card, search box and round buttons), measured where
     * they are on the screen, so the card never sits on them. When none is shown, the side it found last (the first
     * time: the right, or the driving side set in versions before 1.14.1).
     */
    private boolean cardOnRight(View parent) {
        boolean right = preferences.getBoolean(SIDE_KEY,
                !"right".equals(preferences.getString(NowPlayingSettings.OLD_DRIVE_KEY, "left")));
        try {
            Boolean controlsRight = MapCentre.controlsOnRight(this);
            if (controlsRight != null && controlsRight == right) {
                right = !controlsRight;
                preferences.edit().putBoolean(SIDE_KEY, right).apply();
            }
        } catch (Throwable ignored) {
        }
        return right;
    }

    // The card's two places: away from Maps' own controls (the default), or on their side ("near", dragged there),
    // between Maps' panels there - below the navigation card and above the trip card while navigating - so it never
    // covers them. A drag sideways past the middle between the two moves it; Maps keeps the choice.

    /** The card is on the side of Maps' controls (dragged there). Kept. */
    private static final String NEAR_KEY = "near_side";
    /** The large card's height: the free space between Maps' navigation and trip cards, less the padding (px). */
    private static final String LARGE_KEY = "large_height";
    private boolean nearSide;

    /**
     * Where the card's top left can be (min x, max x, min y, max y): at one side of Maps' screen, up or down - see
     * {@link #cardOnRight} and {@link #nearSide}.
     */
    private float[] bounds() {
        ViewGroup.LayoutParams p = getLayoutParams();
        int w = p != null && p.width > 0 ? p.width : getWidth();
        int h = p != null && p.height > 0 ? p.height : getHeight();
        return bounds(w, h);
    }

    /** The same, for a card [w] x [h]: the near side if it is chosen and the card fits there, else the away side. */
    private float[] bounds(int w, int h) {
        View parent = (View) getParent();
        if (parent == null || parent.getWidth() == 0) return null;
        if (w <= 0 || h <= 0) return null;
        float[] side = nearSide ? nearBounds(parent, w, h) : null;
        if (side == null) side = awayBounds(parent, w, h);
        return new float[]{side[0], side[0], side[1], side[2]};
    }

    /** Away from Maps' controls: {x, min y, max y}. */
    private float[] awayBounds(View parent, int w, int h) {
        int m = dp(EDGE_DP);
        float x = cardOnRight(parent) ? Math.max(m, parent.getWidth() - w - m) : m;
        float maxY = Math.max(m, parent.getHeight() - h - m);
        // Above Maps' Google logo when it is under the card, with the space Maps leaves between its round buttons.
        // Found by its id: if Google removes or renames it, the card just keeps its usual space from the edge.
        Rect logo = logoRect(parent);
        if (logo != null && logo.left < x + w && logo.right > x) {
            maxY = Math.max(m, Math.min(maxY, logo.top - buttonGap() - h));
        }
        return new float[]{x, m, maxY};
    }

    /**
     * On the side of Maps' controls: {x, min y, max y}, or null when the card doesn't fit there. Its outer edge lines
     * up with Maps' panels there (else just past Maps' round buttons); up and down, it keeps to the tallest free space
     * between Maps' panels, with the usual space from them.
     */
    private float[] nearBounds(View parent, int w, int h) {
        float[] free = nearSpace(parent, w);
        if (free == null || free[2] - free[1] < h) return null;
        return new float[]{free[0], free[1], free[2] - h};
    }

    /** On the side of Maps' controls, for a card [w] wide: {x, top, bottom} of the tallest free space there. */
    private float[] nearSpace(View parent, int w) {
        int width = parent.getWidth(), height = parent.getHeight(), m = dp(EDGE_DP);
        boolean right = !cardOnRight(parent);
        int[] at = new int[2];
        parent.getLocationInWindow(at);
        java.util.List<Rect> panels = new java.util.ArrayList<>();
        for (Rect r : MapCentre.panels(this)) {
            Rect p = new Rect(r);
            p.offset(-at[0], -at[1]);
            panels.add(p);
        }
        java.util.List<Rect> buttons = new java.util.ArrayList<>();
        for (Rect r : MapCentre.roundButtons(this)) {
            Rect p = new Rect(r);
            p.offset(-at[0], -at[1]);
            buttons.add(p);
        }
        // Sideways: lined up with the outer edge of Maps' panels on that side, else past its round buttons.
        float x = Float.NaN;
        for (Rect p : panels) {
            if (right != (p.centerX() * 2 > width)) continue;
            float px = right ? p.right - w : p.left;
            x = Float.isNaN(x) ? px : right ? Math.max(x, px) : Math.min(x, px);
        }
        if (Float.isNaN(x)) {
            float edge = right ? width : 0;
            for (Rect b : buttons) {
                if (right != (b.centerX() * 2 > width)) continue;
                edge = right ? Math.min(edge, b.left - buttonGap()) : Math.max(edge, b.right + buttonGap());
            }
            x = right ? Math.min(width - w - m, edge - w) : Math.max(m, edge);
        }
        x = Math.max(m, Math.min(width - w - m, x));
        // Up and down: the tallest free space between what is in the card's way there.
        java.util.List<Rect> inWay = new java.util.ArrayList<>();
        for (Rect p : panels) if (p.left < x + w && p.right > x) inWay.add(p);
        for (Rect b : buttons) if (b.left < x + w && b.right > x) inWay.add(b);
        Rect logo = logoRect(parent);
        if (logo != null && logo.left < x + w && logo.right > x) inWay.add(new Rect(logo));
        inWay.sort((a, b) -> Integer.compare(a.top, b.top));
        float bestTop = 0, bestBottom = 0, from = 0;
        for (Rect r : inWay) {
            if (r.top - from > bestBottom - bestTop) {
                bestTop = from;
                bestBottom = r.top;
            }
            from = Math.max(from, r.bottom);
        }
        if (height - from > bestBottom - bestTop) {
            bestTop = from;
            bestBottom = height;
        }
        float top = bestTop + m, bottom = bestBottom - m;
        if (bottom - top < dp(48)) return null;
        return new float[]{x, top, bottom};
    }

    /**
     * While navigating (Maps' navigation card shown): the free space between Maps' panels on their side, less the
     * padding, becomes the large card's height. Kept, so the large card has that height whenever it shows.
     */
    private long measuredAt;

    private long fittedAt;

    /**
     * On the side of Maps' controls: the large card turns small when there isn't room for it there (say navigation
     * started), and large again when there is. The chosen style doesn't change. True if the card changes now.
     */
    private boolean fitStyle(View parent) {
        if (closed || morphing || dragging) return false;
        long now = android.os.SystemClock.uptimeMillis();
        if (now - fittedAt < 300) return false;
        fittedAt = now;
        boolean large = style == NowPlayingSettings.Styles.LARGE && bigFits();
        boolean small;
        if (!large || !nearSide) {
            small = false;
        } else {
            float[] free = nearSpace(parent, openWidth());
            float room = free == null ? 0 : free[2] - free[1];
            if (room >= largeHeight()) small = false;
            else if (room >= smallHeight()) small = true;
            else small = forcedSmall;   // neither fits there: the card goes to the other side as it is
        }
        if (small == forcedSmall) return false;
        Log.i("MapsNowPlaying", small ? "large card: small for now (no room for it there)" : "large card again");
        morph(() -> forcedSmall = small);
        return true;
    }

    private void measureLargeHeight(View parent) {
        try {
            long now = android.os.SystemClock.uptimeMillis();
            if (now - measuredAt < 500) return;
            measuredAt = now;
            Rect nav = MapCentre.navCardRect(this);
            if (nav == null) return;
            // Right under Maps' navigation card, down to the next of Maps' panels under it (its trip card). Nothing
            // under it (no trip card, a panel open over it): not measured this time.
            int below = Integer.MAX_VALUE;
            for (Rect p : MapCentre.panels(this)) {
                if (p.left < nav.right && p.right > nav.left && p.top >= nav.bottom - dp(4)) below = Math.min(below, p.top);
            }
            if (below == Integer.MAX_VALUE) return;
            int measured = Math.min(dp(440), below - nav.bottom - 2 * dp(EDGE_DP));
            if (measured <= 0) return;
            int saved = preferences.getInt(LARGE_KEY, 0);
            if (Math.abs(measured - saved) < dp(4)) return;
            preferences.edit().putInt(LARGE_KEY, measured).apply();
            Log.i("MapsNowPlaying", "large card height: " + measured + " px (the space between Maps' panels)");
            if (!closed && !isCompact()) morph(() -> { });
        } catch (Throwable error) {
            Log.w("MapsNowPlaying", "large card height", error);
        }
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

    /** Maps' map centre stays clear of the open card (Settings → Now playing card → Map centre). */
    private final ViewTreeObserver.OnPreDrawListener followCentre = () -> {
        trackCentre();
        return true;
    };

    /** Where the card is now, for Maps' map centre; skipped while it moves (the end of the motion counts). */
    private void trackCentre() {
        try {
            if (morphing || dragging || posX.running()) return;
            View parent = (View) getParent();
            if (parent != null && parent.getWidth() > 0) {
                measureLargeHeight(parent);
                if (fitStyle(parent)) return;   // turning small or large again: the card's place follows
                // Maps' controls or panels moved (say navigation started): the card springs to its place.
                if (!posY.running() && settle()) return;   // the map centre follows once the card is there
            }
            MapCentre.track(this, !closed && getVisibility() == VISIBLE, preferences);
        } catch (Throwable error) {
            Log.w("MapsNowPlaying", "map centre", error);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        player.addListener(this);
        preferences.registerOnSharedPreferenceChangeListener(stylesChanged);
        getViewTreeObserver().addOnPreDrawListener(followCentre);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(followCentre);
        MapCentre.clear(this);
        player.removeListener(this);
        preferences.unregisterOnSharedPreferenceChangeListener(stylesChanged);
        main.removeCallbacks(tick);
        main.removeCallbacks(backToLine);
        if (morphing) finishMorph();
        for (Spring spring : new Spring[]{colorSpring, artAlpha, appear, lift, posX, posY, morphSpring}) {
            spring.stop();
        }
        main.removeCallbacks(backToLine);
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
