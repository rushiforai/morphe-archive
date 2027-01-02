package app.mapsvoice.extension.livecard.nowplaying;

import static app.mapsvoice.words.Words.t;

import app.mapsvoice.extension.livecard.BottomDock;
import app.mapsvoice.extension.livecard.MapCentre;
import app.mapsvoice.extension.livecard.MapsLift;
import app.mapsvoice.extension.livecard.carinfo.CarInfo;
import app.mapsvoice.extension.livecard.carinfo.CarInfoCard;
import app.mapsvoice.extension.livecard.Order;
import app.mapsvoice.extension.livecard.PageDots;
import app.mapsvoice.extension.livecard.PullBar;
import app.mapsvoice.extension.livecard.SkipMotion;
import app.mapsvoice.extension.livecard.Spring;
import app.mapsvoice.extension.livecard.nowplaying.youtubemusic.YouTubeLyrics;

import android.animation.ArgbEvaluator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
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

import java.util.ArrayList;
import java.util.List;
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
    private static final int CLOSE_INSET_DP = 17;
    /** Previous / next: their touch areas (the icon is drawn in the middle, see {@link #skipButton}). */
    private static final int SKIP_DP = 64;
    /** Space between the card and the edges of Maps' screen. */
    private static final int EDGE_DP = 24;
    /**
     * The space at the large and small card's sides and bottom, to the play button and the progress line, as in
     * Google's own media card in Maps (2026); the title, lyrics and icon row keep {@link #PAD_DP}.
     */
    private static final int SIDE_DP = 14;
    /** The play button's least width; it is about a third of the card wide (see {@link Columns}). */
    private static final int PLAY_MIN_DP = 96;
    /** Like, shuffle and repeat: their touch areas, and the icon's box in them (it shows about 25 dp, like Google's). */
    private static final int ACTION_DP = 64, ACTION_ICON_DP = 30;
    /** Previous / next: the space around the icon in its touch area. */
    private static final int SKIP_PAD_DP = 12;

    private final Player player;
    private final boolean lyricsOn;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final SharedPreferences preferences;

    /** How much larger than the card the backdrop picture is drawn, so its own edges stay outside. */
    private static final float ART_OVERSCAN = 1.04f;
    private final ImageView art, appIcon;
    private final GradientDrawable scrim = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[3]);
    private final View expandedCard, thirdCard, art0, scrim0;
    /** Closed: the card is a slim bar at the screen's edge (its own outline); this is its (empty) content. */
    private final View closedView;
    /** The bar beside the open card (on Maps' screen, next to the card). */
    private final PullBar pullBar;
    private final TextView title, artist, thirdTitle, thirdArtist, elapsed, total;
    private final ScrollView lyricsScroll;
    private final LinearLayout lyricsList;
    private final View lyricsSpace;
    private final WavyProgress progress;
    private final MorphButton play, thirdPlay;
    private final ImageView previous, next, thirdPrevious, thirdNext;
    /** The small card's picture: small, at the right of its title (a note when the song has none). */
    private final ImageView thirdArt;
    /**
     * 1 while the small card shows, 0 for the large one (springing between them as the card changes size): the small
     * card always has the frosted background, so the picture behind fades into it as the card turns small.
     */
    private float thirdV;
    private Spring thirdSpring;
    private final Icon previousIcon, nextIcon;
    /** Above the progress line: like, shuffle and repeat (the music app's own actions, see {@link #showActions}). */
    private final ActionButton like, shuffle, repeat;
    /**
     * Behind the scrim: the picture blurred to a soft wash of its colours, shown with the cover (instead of one flat
     * colour), as Google's own media card does. Layer 0 of the scrim view's background, under the scrim.
     */
    private final LayerDrawable scrimLayers;
    private FrostedDrawable glow;

    // The large card's layouts (swipe it sideways, or Settings → Album art): the album art behind the whole card, or a
    // square cover at its top with the music app's icon on its corner, the lyrics under it and the title under them.

    /** The cover's space (it lays the square cover out at its top left), the square, the picture and its badge. */
    private final CoverBox coverBox;
    private final FrameLayout coverSquare;
    private final ImageView cover;
    /** The cover while it grows into the picture behind the card (or back), drawn in the card itself. */
    private final ImageView coverGhost;
    private float ghostRadius;
    private final View handleView;
    /** The cover layout is chosen. */
    private boolean coverLayout;
    /** 0 = album art behind the card, 1 = cover (springs between them). */
    private float layoutV;
    /** The layout change: Material 3 Expressive's default spatial spring, a little softer (it moves the whole card). */
    private final Spring layoutSpring = new Spring(new float[]{0.85f, 300f}, 0.001f, this::layoutFrame);
    /** The large card's contents following a sideways swipe a little. */
    private final Spring swipeX = new Spring(new float[]{0.9f, 700f}, 0.5f, this::swipeFrame);   // barely overshoots

    private void swipeFrame(float v) {
        if (!morphing) swiped().setTranslationX(v);
    }

    // The Car info page ("Live card: Car info"): the last page of the card, after the music apps'. It shows in place of
    // the music card's contents; the card's place, sizes, bar and closing are shared. Off, the card is as without it.

    /** The page is the one chosen (kept). With no song it shows anyway: it is the only page. */
    private static final String CAR_FRONT_KEY = "car_info_front";
    private CarInfoCard carInfo;
    /** The page's contents, or null (off, or not loaded yet). */
    private View carView;
    private boolean carFront, hasSong;
    /** The page shows (not a music app's). */
    private boolean car;

    /** The card has a Car info page now. */
    private boolean carOn() {
        return carView != null && CarInfo.on(preferences);
    }

    /** What a sideways swipe moves: the large card's contents, or with a Car info page whatever shows. */
    private View swiped() {
        return carOn() && !closed ? shownContent() : expandedCard;
    }

    /** A sideways swipe changes the page: on the large card, and with a Car info page on the small one too. */
    private boolean swipes() {
        return !closed && !morphing && (!shownThird || carOn());
    }

    /** Settings (or the start): loads the page when it is on. */
    private void carSetting() {
        if (CarInfo.on(preferences) && carInfo == null) {
            carInfo = new CarInfoCard(getContext(), preferences, new CarInfoCard.Host() {
                @Override
                public void onCarInfoReady(View view) {
                    carView = view;
                    carInfo.setFont(font(false), font(true));
                    view.setVisibility(GONE);
                    addView(view, indexOfChild(closedView), new LayoutParams(LayoutParams.MATCH_PARENT,
                            LayoutParams.MATCH_PARENT));
                    carChanged();
                }

                @Override
                public void onCarInfoButton() {
                    tapOk = false;
                }

                @Override
                public void onCarInfoClose() {
                    // With the music card shown too, only the car card goes; the music card takes all the room.
                    if (splitOn()) {
                        setSplit(false);
                        setCarFront(false);
                    } else setClosed(true);
                }

                @Override
                public void onCarInfoSplit() {
                    setSplit(true);        // first, so that the music card comes in beside the car card (moveSplit)
                    setCarFront(false);
                }
            });
            carInfo.load();
        }
        carChanged();
    }

    /** Which page shows, and whether the card shows at all, after the song, the page or the setting changed. */
    private void carChanged() {
        boolean now = carOn() && !splitWanted() && (carFront || !hasSong);
        if (now != car) {
            if (morphing) finishMorph();
            swipeX.stop();
            shownContent().setTranslationX(0f);
            if ((bare || !portrait() && size == FULL) && !closed) morph(() -> {   // the music card is smaller than Car info
                car = now;
                carLook();
            });
            else {
                car = now;
                carLook();
                applySize();
            }
        }
        showCard(hasSong || carOn());
        applySplitLook();
        showSplitButtons();
        carActive();
    }

    /** The card's own colours under the page that shows. */
    private void carLook() {
        boolean light = car && !carInfo.dark();
        appDots.setColors(light ? 0x1F000000 : 0x33000000, light ? 0xFF1F1F1F : Color.WHITE);
        showClosedContent();
        applyBackground();
    }

    /** A swipe to the Car info page, or back to the music. */
    private void setCarFront(boolean front) {
        carFront = front;
        preferences.edit().putBoolean(CAR_FRONT_KEY, front).apply();
        carChanged();
        updateDots(true);
    }

    /** The car is read only while its page is on the screen. */
    private void carActive() {
        if (carInfo == null) return;
        carInfo.setSize(splitOn() ? (splitCarThird ? "third" : "two_thirds")
                : isThird() ? "third" : sizeHere() == TWO_THIRDS ? "two_thirds" : "full");
        carInfo.setShape(portrait() && !splitOn(), portrait() && splitOn());
        carInfo.setActive((car || splitOn()) && !closed && getVisibility() == VISIBLE && getWindowVisibility() == VISIBLE
                && isAttachedToWindow());
    }

    // Two cards at a time (owner, 2026-12-20): the music card and Car info, one above the other on the card's side,
    // instead of swiping between them. They share the card's place, room and closing; each gets part of its height, set
    // by dragging the line between them (it snaps to a third, a half or two thirds; a double tap: half), and a long
    // press on that line swaps them. Their buttons: the split button (music card's top row, car card's title row) shows
    // the other card too; a card's X then takes it away and the other gets all the room. With too little room for both
    // the music card shows alone (small) until there is room again; with no song, the car card shows alone.

    private static final String SPLIT_KEY = "split", SPLIT_SHARE_KEY = "split_share", SPLIT_CAR_TOP_KEY = "split_car_top";
    /** The space between the two cards, where their line is. */
    private static final int SPLIT_GAP_DP = 16;
    /** The large Car info card's least height (its title, battery and fuel); below it, its small card. */
    private boolean splitChosen, carOnTop;
    private boolean closeHapticFired;
    /** While the line between the cards is dragged: the music card's part of the height. */
    private float musicShare = 0.5f;

    // Sizes (owner, 2026-12-21): every card has the same three heights, a third, two thirds and all of the card's full
    // height, so that a third, the gap between two cards and two thirds make the full height. One card: a tap goes to
    // the next size; two cards: the one tapped takes the two thirds.
    static final int THIRD = 0, TWO_THIRDS = 1, FULL = 2;
    private static final String SIZE_KEY = "size", SPLIT_CAR_TWO_THIRDS_KEY = "split_car_two_thirds";
    /** One card's size. */
    private int size = FULL;
    /** Two cards: Car info has the two thirds (else the music card has). */
    private boolean carTwoThirds;
    /** The music card shows its two-thirds look: no like, shuffle and repeat row, no lyrics. */
    private boolean twoThirdsLook;
    private View actionsRow;
    /** Which card was touched (two cards). */
    private boolean tapOnCar;

    /** A third of the card's [full] height. */
    private int third(int full) {
        return Math.max(0, (full - 2 * dp(SPLIT_GAP_DP)) / 3);
    }

    private int twoThirds(int full) {
        return 2 * third(full) + dp(SPLIT_GAP_DP);
    }

    /** One card at two thirds of [full]: the music never gets less than it shows (its title and cover were cut off; owner, 2027-01-01). */
    private int twoThirdsCard(int full) {
        return car ? twoThirds(full) : Math.max(twoThirds(full), Math.min(full, minExpandedHeight()));
    }

    // A song without lyrics (owner, 2026-12-27): the music card is at most a third, its larger sizes would be mostly empty.
    // The chosen size is kept, for the next song that has them and for Car info. With lyrics turned off nothing changes.

    /** How long a song may take to get its lyrics before it counts as one without. */
    private static final long BARE_MS = 4000;
    /** The song has no lyrics. A new song keeps the last one's until it is known. */
    private boolean bare;
    private String bareSong;
    /** The car's radio plays: it has no length and no lyrics, so its card is always a third (owner, 2026-12-30). */
    private boolean radio;
    private final Runnable foundBare = () -> setBare(true);

    /** Lyrics came ([has]), or there are none for now. */
    private void lyricsKnown(boolean has) {
        if (radio) {
            bareSong = "";
            main.removeCallbacks(foundBare);
            if (!bare) main.post(() -> { if (radio) setBare(true); });
            return;
        }
        String song = has || lyricsTitle == null || !lyricsWanted() ? null : lyricsTitle + "\n" + lyricsArtist;
        if (song != null && song.equals(bareSong)) return;   // waiting already, or known
        bareSong = song;
        main.removeCallbacks(foundBare);
        if (song != null) main.postDelayed(foundBare, BARE_MS);
        else if (bare) main.post(() -> { if (bareSong == null) setBare(false); });
    }

    private void setBare(boolean now) {
        if (bare == now) return;
        if (dragging || dividing || morphing && !(radio && now)) {   // once the finger is off, or the card has its new shape
            main.postDelayed(() -> { if (now == (bareSong != null)) setBare(now); }, 400);
            return;
        }
        Log.i("MapsNowPlaying", now ? "card: a third at most, no lyrics" : "card: as chosen");
        if (closed || car || !hasSong) {
            bare = now;
            applySize();   // its contents too: the radio came up as the large card, with a seek bar (owner, 2026-12-30)
        } else if (splitOn() && !morphing) {
            moveSplit(() -> {
                bare = now;
                applySize();
            });
        } else morph(() -> bare = now);
    }

    /** The music card shows alone, kept at a third. */
    private boolean bareHere() {
        return bare && !car && !splitOn();
    }

    /** Two cards: Car info has the two thirds, chosen or because the song has no lyrics. */
    private boolean carLarger() {
        return carTwoThirds || bare;
    }

    /** One card's height at a third: never less than its rows. */
    private int thirdHeight() {
        if (portrait()) return portraitThird();
        return Math.max(third(fullHeight()), thirdContentHeight());
    }

    /** The music card's look follows its size: its two-thirds look has fewer rows. */
    private void applyTwoThirdsLook() {
        boolean upright = portrait();
        boolean m = !car && (splitOn() ? !upright && !carLarger() : sizeHere() == TWO_THIRDS && !isThird());
        applyLowLook(upright);
        applyWideLook(upright && !splitOn() && !isThird() && openWidth() >= dp(WIDE_MIN_DP));
        // The cover beside the title: smaller at two thirds (owner, 2026-12-21 mockup).
        if (headerCover != null) {
            int c = dp(wideLook ? WIDE_COVER_DP : (m || (upright && !splitOn() && !isThird())) ? HEADER_COVER_DP : HEADER_COVER_FULL_DP);
            ViewGroup.LayoutParams lp = headerCover.getLayoutParams();
            if (lp != null && lp.width != c) {
                lp.width = lp.height = c;
                headerCover.setLayoutParams(lp);
                minExpandedW = -1;   // measured with the other cover: too low for the lyrics
            }
        }
        if (lyricsButton != null) lyricsButton.setVisibility(m ? GONE : VISIBLE);
        if (m == twoThirdsLook) return;
        twoThirdsLook = m;
        showLyrics();
    }

    /** The large card's contents are as tall as its size; while it changes size they are cut at the top, not squeezed. */
    private void sizeExpanded() {
        ViewGroup.LayoutParams bp = expandedCard.getLayoutParams();
        int expandedH = fullHeight();
        if (portrait()) {
            if (splitOn()) splitRegions(expandedH);
            // A small card shows: the large one (perhaps fading out) keeps its height.
            if (isThird() && bp != null && bp.height > 0) expandedH = bp.height;
        } else if (splitOn()) {
            splitRegions(expandedH);
            expandedH = Math.max(1, musicH);
        } else if (sizeHere() == TWO_THIRDS) expandedH = twoThirdsCard(expandedH);
        if (bp != null && bp.height != expandedH) {
            bp.height = expandedH;
            expandedCard.setLayoutParams(bp);
        }
        // The small card fills its third (header at top, controls at bottom, lyric space between).
        int min = splitOn() ? 0 : thirdHeight();
        if (thirdCard.getMinimumHeight() != min) thirdCard.setMinimumHeight(min);
    }

    /** A tap on one of the two cards: it takes the two thirds. */
    private void tapSplit(boolean onCar) {
        if (portrait()) return;   // side by side, both have the same size
        if (!NowPlayingSettings.TapResize.on(preferences) || carTwoThirds == onCar || bare) return;
        moveSplit(() -> {
            carTwoThirds = onCar;
            preferences.edit().putBoolean(SPLIT_CAR_TWO_THIRDS_KEY, carTwoThirds).apply();
            applySize();
        });
    }
    private ImageView splitButton;
    /** Where the two cards are (pixels from the card's top) and whether each is small; set by {@link #splitRegions}. */
    private int musicTop, musicH, carTop, carH;
    private boolean splitMusicThird, splitCarThird;
    private final Path musicClip = new Path(), carClip = new Path();
    private final Paint splitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean dividing, dividerMoved, dividerSwapped;
    private float dividerDownY;
    private long dividerUpTime;
    private final Runnable dividerHeld = this::swapCards;

    // The two cards move to their places (owner, 2026-12-21: a smoother way into two cards): showing the other card,
    // a tap, the line snapping or the cards swapping. The regions splitRegions works out are where they go; the ones
    // drawn (shown*) run there from where they were. Each card is laid out at its new size at once and shows through
    // its moving region; a card that wasn't there fades in.
    private final Spring splitSpring = new Spring(new float[]{0.9f, 420f}, 0.001f, this::splitFrame);
    private float splitT = 1f;
    /** Where the regions start: music top and height, car top and height (pixels from the card's top). */
    private final float[] splitFrom = new float[4];
    private int shownMusicTop, shownMusicH, shownCarTop, shownCarH;
    /** Fading in: 1 the car card, 2 the music card, 0 neither. */
    private int splitFading;

    private void splitFrame(float t) {
        splitT = t;
        float in = clamp(t * 1.6f);
        if (splitFading == 1 && carView != null) carView.setAlpha(in);
        if (splitFading == 2) {
            for (View v : new View[]{expandedCard, thirdCard, scrim0}) v.setAlpha(in);
            art0.setAlpha(in * artShown());
        }
        if (!splitSpring.running()) {
            splitT = 1f;
            if (carView != null) carView.setAlpha(1f);
            for (View v : new View[]{expandedCard, thirdCard, scrim0}) v.setAlpha(1f);
            art0.setAlpha(artShown());
            splitFading = 0;
        }
        requestLayout();
        invalidate();
    }

    /**
     * Runs [change] (it may show the other card, or move or swap the cards) and moves the regions from where they were
     * to their new places.
     */
    private void moveSplit(Runnable change) {
        boolean before = splitOn() && !morphing && getHeight() > 0;
        boolean carAlone = car;
        int oldH = getHeight();
        float oldY = getTranslationY(), oldX = getTranslationX();
        int oldW = getWidth();
        int[] fromX = {shownMusicLeft, shownMusicW, shownCarLeft, shownCarW};
        float[] from = before ? new float[]{shownMusicTop, shownMusicH, shownCarTop, shownCarH} : null;
        change.run();
        if (!splitOn() || morphing || !isAttachedToWindow()) {
            splitSpring.stop();
            splitT = 1f;
            return;
        }
        // Where the old card was, in the new card's pixels (it may have moved or grown).
        float shift = oldY - getTranslationY(), shiftX = oldX - getTranslationX();
        if (from == null && portrait()) {
            if (oldH <= 0) return;
            // The card that was alone draws in to its place; the other one fades in at its own.
            from = new float[]{musicTop - shift, musicH, carTop - shift, carH};
            fromX = new int[]{Math.round(musicLeft - shiftX), musicW, Math.round(carLeft - shiftX), carW};
            int alone = carAlone ? 2 : 0;
            from[alone] = 0;
            from[alone + 1] = oldH;
            fromX[alone] = 0;
            fromX[alone + 1] = oldW;
            splitFading = carAlone ? 2 : 1;
            if (carAlone) for (View v : new View[]{expandedCard, thirdCard, art0, scrim0}) v.setAlpha(0f);
            else if (carView != null) carView.setAlpha(0f);
        } else if (from == null) {
            if (oldH <= 0) return;                      // nothing was shown: no motion
            // One card had all the room; the other starts as a line at its edge.
            if (carAlone) from = new float[]{carOnTop ? oldH : 0, 0, 0, oldH};
            else from = new float[]{0, oldH, carOnTop ? 0 : oldH, 0};
            splitFading = carAlone ? 2 : 1;
            if (carAlone) for (View v : new View[]{expandedCard, thirdCard, art0, scrim0}) v.setAlpha(0f);   // see splitFrame
            else if (carView != null) carView.setAlpha(0f);
        }
        from[0] += shift;
        from[2] += shift;
        System.arraycopy(from, 0, splitFrom, 0, 4);
        for (int i = 0; i < 4; i++) splitFromX[i] = fromX[i] + (i % 2 == 0 ? Math.round(shiftX) : 0);
        splitSpring.snapTo(0f);
        splitSpring.animateTo(1f);
    }


    /** The line between the cards held: the two swap places. */
    private void swapCards() {
        if (!dividing || dividerMoved) return;
        dividerSwapped = true;
        performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
        moveSplit(() -> {
            carOnTop = !carOnTop;
            preferences.edit().putBoolean(SPLIT_CAR_TOP_KEY, carOnTop).apply();
            requestLayout();
            invalidate();
        });
    }

    /** Both cards are chosen and can show: Car info is on and a song plays. */
    private boolean splitWanted() {
        return splitChosen && carView != null && CarInfo.on(preferences) && hasSong;
    }

    /** Both cards show now: chosen, open, and with room for both. */
    private boolean splitOn() {
        return splitWanted() && !closed && !forcedThird && !forcedClosed;
    }

    private void setSplit(boolean on) {
        if (splitChosen == on) return;
        if (on) {
            moveSplit(() -> applySplit(true));
            return;
        }
        applySplit(false);
    }

    private void applySplit(boolean on) {
        splitChosen = on;
        preferences.edit().putBoolean(SPLIT_KEY, on).apply();
        Log.i("MapsNowPlaying", on ? "card: music and Car info together" : "card: one card");
        carChanged();
        applySize();
        updateDots(true);
    }

    /** The split buttons show where they can add the other card. */
    private void showSplitButtons() {
        if (splitButton != null) splitButton.setVisibility(carOn() && !splitChosen ? VISIBLE : GONE);
        if (carInfo != null) carInfo.setCanSplit(hasSong && !splitOn());
    }

    /** The two cards look apart: the card itself is clear, each is drawn on its own (see dispatchDraw). */
    private void applySplitLook() {
        boolean on = splitOn();
        if (getClipToOutline() == on) setClipToOutline(!on);
        invalidateOutline();
        applyBackground();
        requestLayout();
        invalidate();
    }

    private int carThirdHeight() {
        return (int) (dp(CAR_THIRD_DP) * Math.max(1f, getResources().getConfiguration().fontScale));
    }

    private int carExpandedHeight() {
        return (int) (dp(CAR_EXPANDED_DP) * Math.max(1f, getResources().getConfiguration().fontScale));
    }

    /** The least height for both: the small music card, the gap and the small car card. */
    private int splitMin() {
        return thirdContentHeight() + dp(SPLIT_GAP_DP) + carThirdHeight();
    }

    /** Shares the card's height [h] between the two cards: each large where its part is tall enough, else small. */
    private void splitRegions(int h) {
        if (portrait()) {
            portraitRegions(h);
            return;
        }
        int gap = dp(SPLIT_GAP_DP), room = Math.max(0, h - gap), carMin = carThirdHeight(), u = third(h);
        // A third and two thirds; while the line is dragged, where the finger is.
        int music = dividing && dividerMoved && !radio ? Math.round(musicShare * room) : carLarger() ? u : room - u;
        music = Math.max(Math.min(music, room - carMin), Math.min(thirdContentHeight(), room));
        boolean thirdCard = music * 2 < room;
        int carPart = room - music;
        musicH = music;
        carH = carPart;
        musicTop = carOnTop ? carPart + gap : 0;
        carTop = carOnTop ? 0 : music + gap;
        splitMusicThird = thirdCard;
        boolean carThird = !thirdCard;
        if (carThird != splitCarThird) {
            splitCarThird = carThird;
            if (carInfo != null) post(this::carActive);
        }
        boolean l = !thirdCard && music < fullExpandedHeight();
        if (l != lean) {
            lean = l;
            post(() -> { if (lyricsScroll != null) lyricsBox(); });
        }
        if (splitT < 1f) {
            shownMusicTop = Math.round(lerp(splitFrom[0], musicTop, splitT));
            shownMusicH = Math.max(0, Math.round(lerp(splitFrom[1], musicH, splitT)));
            shownCarTop = Math.round(lerp(splitFrom[2], carTop, splitT));
            shownCarH = Math.max(0, Math.round(lerp(splitFrom[3], carH, splitT)));
        } else {
            shownMusicTop = musicTop;
            shownMusicH = musicH;
            shownCarTop = carTop;
            shownCarH = carH;
        }
        float radius = dp(CORNER_DP);
        int w = getWidth() > 0 ? getWidth() : openWidth();
        musicClip.reset();
        musicClip.addRoundRect(new RectF(0, shownMusicTop, w, shownMusicTop + shownMusicH), radius, radius, Path.Direction.CW);
        carClip.reset();
        carClip.addRoundRect(new RectF(0, shownCarTop, w, shownCarTop + shownCarH), radius, radius, Path.Direction.CW);
        // Continuous morph between big (2/3) and small (1/3) so the album art and icon never get sliced or vanish.
        if (!morphing && !closed) {
            int fullMusic = Math.max(u + 1, room - u);
            float p = clamp((shownMusicH - u) / (float) (fullMusic - u));
            float closeFadeM = dividing && dividerMoved && musicShare <= 0.16f ? 0.35f : 1f;
            float closeFadeC = dividing && dividerMoved && musicShare >= 0.84f ? 0.35f : 1f;
            if (p <= 0.001f) {
                expandedCard.setVisibility(GONE);
                expandedCard.setAlpha(1f);
                expandedCard.setScaleX(1f);
                expandedCard.setScaleY(1f);
                this.thirdCard.setVisibility(VISIBLE);
                this.thirdCard.setAlpha(closeFadeM);
                this.thirdCard.setScaleX(1f);
                this.thirdCard.setScaleY(1f);
            } else if (p >= 0.999f) {
                this.thirdCard.setVisibility(GONE);
                this.thirdCard.setAlpha(1f);
                this.thirdCard.setScaleX(1f);
                this.thirdCard.setScaleY(1f);
                expandedCard.setVisibility(VISIBLE);
                expandedCard.setAlpha(closeFadeM);
                expandedCard.setScaleX(1f);
                expandedCard.setScaleY(1f);
            } else {
                float expandedA = smoothStep(0.32f, 0.85f, p);
                float thirdA = 1f - smoothStep(0.15f, 0.68f, p);
                float expandedS = 0.93f + 0.07f * expandedA;
                float thirdS = 0.94f + 0.06f * thirdA;
                expandedCard.setVisibility(VISIBLE);
                expandedCard.setAlpha(expandedA * closeFadeM);
                expandedCard.setScaleX(expandedS);
                expandedCard.setScaleY(expandedS);
                this.thirdCard.setVisibility(VISIBLE);
                this.thirdCard.setAlpha(thirdA * closeFadeM);
                this.thirdCard.setScaleX(thirdS);
                this.thirdCard.setScaleY(thirdS);
            }
            if (carView != null) carView.setAlpha(closeFadeC);
        }
    }

    /** Whether a touch is on the car card, or on the line between the two. */
    private boolean onCarPart(MotionEvent e) {
        return splitOn() && e.getY() >= carTop && e.getY() < carTop + carH
                && (!portrait() || e.getX() >= carLeft && e.getX() < carLeft + carW);
    }

    private boolean onDivider(MotionEvent e) {
        if (portrait()) return false;   // each as tall as what it shows: nothing to share out
        int gapTop = carOnTop ? carTop + carH : musicTop + musicH;
        return splitOn() && e.getY() >= gapTop - dp(10) && e.getY() <= gapTop + dp(SPLIT_GAP_DP) + dp(10);
    }

    /** Dragging the line between the cards: their heights follow; let go, it snaps to the nearest stop. */
    private void divide(MotionEvent e) {
        int gap = dp(SPLIT_GAP_DP), room = Math.max(1, getHeight() - gap);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dividing = true;
                dividerMoved = dividerSwapped = false;
                dividerDownY = e.getY();
                main.postDelayed(dividerHeld, ViewConfiguration.getLongPressTimeout());
                break;
            case MotionEvent.ACTION_MOVE:
                if (dividerSwapped) break;
                if (!dividerMoved && Math.abs(e.getY() - dividerDownY) > slop) dividerMoved = true;
                if (dividerMoved) {
                    main.removeCallbacks(dividerHeld);
                    float upper = (e.getY() - gap / 2f) / room;
                    musicShare = Math.max(0.10f, Math.min(0.90f, carOnTop ? 1 - upper : upper));
                    boolean closeMusic = musicShare <= 0.16f;
                    boolean closeCar = musicShare >= 0.84f;
                    if ((closeMusic || closeCar) && !closeHapticFired) {
                        closeHapticFired = true;
                        performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
                    } else if (!closeMusic && !closeCar) {
                        closeHapticFired = false;
                    }
                    float musicAlpha = closeMusic ? 0.35f : 1f;
                    float carAlpha = closeCar ? 0.35f : 1f;
                    art0.setAlpha(musicAlpha * artShown());
                    scrim0.setAlpha(musicAlpha);
                    if (carView != null) carView.setAlpha(carAlpha);
                    requestLayout();
                    invalidate();
                }
                break;
            default:
                main.removeCallbacks(dividerHeld);
                dividing = false;
                closeHapticFired = false;
                expandedCard.setAlpha(1f);
                thirdCard.setAlpha(1f);
                art0.setAlpha(artShown());
                scrim0.setAlpha(1f);
                if (carView != null) carView.setAlpha(1f);
                if (dividerSwapped || e.getActionMasked() == MotionEvent.ACTION_CANCEL) break;
                if (!dividerMoved) break;
                // Let go: dragging all the way into a 1/3 card closes it and gives the other card the full height.
                if (musicShare <= 0.16f) {
                    setCarFront(true);
                    setSplit(false);
                    break;
                }
                if (musicShare >= 0.84f) {
                    setCarFront(false);
                    setSplit(false);
                    break;
                }
                // Otherwise, the card with more of the height takes the two thirds.
                final boolean toCar = musicShare < 0.5f;
                moveSplit(() -> {
                    carTwoThirds = toCar;
                    preferences.edit().putBoolean(SPLIT_CAR_TWO_THIRDS_KEY, carTwoThirds).apply();
                    applySize();
                    requestLayout();
                    invalidate();
                });
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        if (morphing && morphSplit) {
            float r = Math.max(0f, radiusNow);
            float openA = content == closedView ? (1f - smoothStep(0f, 0.45f, morphT)) : morphStays ? 1f
                    : smoothStep(0.05f, 0.55f, morphT);
            int alpha = Math.round(255 * clamp(openA));
            if (closed || oldContent == closedView) {
                splitPaint.setColor(closedColor);
                splitPaint.setAlpha(Math.round(255 * (1f - openA)));
                canvas.drawRoundRect(
                        morphNow.left - morphBox.left,
                        morphNow.top - morphBox.top,
                        morphNow.right - morphBox.left,
                        morphNow.bottom - morphBox.top,
                        r, r, splitPaint);
            }
            splitPaint.setColor(scrimBackground);
            splitPaint.setAlpha(alpha);
            canvas.drawRoundRect(morphMusicRect, r, r, splitPaint);
            splitPaint.setColor(carInfo != null ? carInfo.color() : Color.DKGRAY);
            splitPaint.setAlpha(alpha);
            canvas.drawRoundRect(morphCarRect, r, r, splitPaint);
            splitPaint.setAlpha(255);
        } else if (morphing) {
            int bg = closed ? closedColor : car && carInfo != null ? carInfo.color() : scrimBackground;
            splitPaint.setColor(bg);
            splitPaint.setAlpha(255);
            canvas.drawRoundRect(
                    morphNow.left - morphBox.left,
                    morphNow.top - morphBox.top,
                    morphNow.right - morphBox.left,
                    morphNow.bottom - morphBox.top,
                    Math.max(0f, radiusNow),
                    Math.max(0f, radiusNow),
                    splitPaint);
        } else if (splitOn()) {
            float radius = dp(CORNER_DP);
            int w = getWidth();
            splitPaint.setColor(scrimBackground);
            splitPaint.setAlpha(splitFading == 2 ? Math.round(255 * clamp(splitT * 1.6f)) : 255);
            canvas.drawRoundRect(musicX(), shownMusicTop, musicX() + musicWide(w), shownMusicTop + shownMusicH, radius, radius, splitPaint);
            splitPaint.setColor(carInfo != null ? carInfo.color() : Color.DKGRAY);
            splitPaint.setAlpha(splitFading == 1 ? Math.round(255 * clamp(splitT * 1.6f)) : 255);
            canvas.drawRoundRect(carX(), shownCarTop, carX() + carWide(w), shownCarTop + shownCarH, radius, radius, splitPaint);
            splitPaint.setAlpha(255);
        }
        super.dispatchDraw(canvas);
        if (splitOn() && !morphing && !portrait()) {
            // The line between them: a short pill in the middle of the gap, to drag.
            float y = (carOnTop ? shownCarTop + shownCarH : shownMusicTop + shownMusicH) + dp(SPLIT_GAP_DP) / 2f;
            float half = dp(24), thick = dp(4);
            splitPaint.setColor(dividing ? 0xFFFFFFFF : 0xCCFFFFFF);
            splitPaint.setShadowLayer(dp(2), 0, dp(1), 0x66000000);
            canvas.drawRoundRect(getWidth() / 2f - half, y - thick / 2, getWidth() / 2f + half, y + thick / 2, thick / 2, thick / 2,
                    splitPaint);
            splitPaint.clearShadowLayer();
        }
    }

    @Override
    protected boolean drawChild(Canvas canvas, View child, long drawingTime) {
        if ((!splitOn() && !(morphing && morphSplit)) || child == closedView) return super.drawChild(canvas, child, drawingTime);
        canvas.save();
        canvas.clipPath(child == carView ? carClip : musicClip);
        boolean drawn = super.drawChild(canvas, child, drawingTime);
        canvas.restore();
        return drawn;
    }

    private void showCard(boolean show) {
        boolean appearing = show && getVisibility() != VISIBLE;
        setVisibility(show ? VISIBLE : GONE);
        if (appearing) {
            appear.snapTo(0f);
            appear.animateTo(1f);
        }
    }

    /** The card's contents, one of which shows (two while it changes shape). */
    private View[] contents() {
        return carView == null ? new View[]{expandedCard, thirdCard, closedView} : new View[]{expandedCard, thirdCard, carView, closedView};
    }
    /** Which Live card shows (the dots at the top right, from two cards on; it hides by itself). */
    private final PageDots appDots;
    /** The closed tab's contents: the music card's cover and play or pause, or Car info's battery and fuel. */
    private LinearLayout closedContent;
    private ImageView closedCover;
    private Icon closedPlayIcon;
    private View[] closedMusic;
    private TextView closedBattery, closedFuel;
    private Icon closedBoltIcon, closedFuelIcon;
    /** The card's side is known (the inside padding is set). */
    private boolean sideKnown;
    private boolean swiping;
    private int scrimColorNow = Color.BLACK;

    private MediaMetadata metadata;
    private PlaybackState state;
    private Bundle extras;
    private long duration;
    private boolean closed;
    /** Small, medium or large (NowPlayingSettings.Styles); a tap goes to the next one that is on in Maps' Settings. */
    private int style;
    private final SharedPreferences.OnSharedPreferenceChangeListener stylesChanged = (prefs, key) -> {
        if (MapCentre.KEY.equals(key) || NowPlayingSettings.Portrait.KEY.equals(key)) {
            place();   // in portrait the cards may go to the bottom, or back to the side
            trackCentre();
            return;
        }
        if (NowPlayingSettings.LiveApps.ORDER_KEY.equals(key)) {
            syncCarOnTopFromOrder();
            updateDots(true);
            return;
        }
        if (carInfo != null) carInfo.onPreferenceChanged(key);
        if (CarInfo.KEY.equals(key)) {
            if (CarInfo.on(prefs)) setCarFront(true);   // just turned on: it shows first
            carSetting();
            return;
        }
        if (NowPlayingSettings.LiveApps.MUSIC_KEY.equals(key)) {
            refreshApps();   // the music card was turned on or off
            return;
        }
        if (NowPlayingSettings.Lyrics.KEY.equals(key)) {
            lyricsId = null;
            showLyrics();
            return;
        }
        if (!NowPlayingSettings.Styles.KEY.equals(key)) return;
        uprightSizes();
        int allowed = NowPlayingSettings.Styles.allowed(style, enabledStyles());
        if (allowed != style) setStyle(allowed);
    };
    /** Lyrics turned off with the card's lyrics button (kept). */
    private boolean lyricsHidden;
    /** The small layout is showing (chosen, or the screen is too short for the big one). */
    private boolean shownThird;
    private ImageView lyricsButton;
    /** Switches between the card's Layouts (shown when its app has two or more on). */
    private ImageView layoutButton;
    private Icon layoutIcon;
    /** The cover beside the title (owner, 2026-12-21: the new look), and the title and artist's column. */
    private ImageView headerCover;
    private LinearLayout headerTexts;
    private static final int HEADER_COVER_DP = 88, HEADER_COVER_FULL_DP = 120;
    /** The small card's lyric: the line being sung, up to two lines (owner, 2026-12-21). */
    private TextView thirdLyric;
    /** The same beside the title, where the small card is wide (see {@link #applySideLyric}). */
    private TextView sideLyric;
    private View thirdTop;
    private boolean sideOn;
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
    /**
     * Material 3 Expressive's spatial spring with no bounce (damping 1), for moves that end against the screen's edge:
     * the card closing into its bar.
     */
    private static final float[] DOCK_SPRING = {1f, 420f};
    /** Closed: the same circle as Maps' settings and speaker buttons (size, colour, shadow), read from Maps. */
    private static final int TAB_DARK = 0xFF2D2F33, TAB_LIGHT = 0xFFF8F8F8;
    private int closedColor = TAB_DARK;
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
    /** Where the card is across its side's room (0 to 1). Up and down it is always in the middle of its room. */
    private float fx;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            updateTime();
            if (ownLyrics != null && ownLyrics.synced) light(ownLyrics.indexAt(Player.position(state)));
            if (getVisibility() == VISIBLE && Player.isPlaying(state)) main.postDelayed(this, TICK_MS);
        }
    };

    NowPlayingCard(Context context, Player player) {
        super(context);
        this.player = player;
        this.lyricsOn = NowPlaying.lyricsEnabled();
        this.preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
        // Remove legacy "compact" fallback: default to FULL when "style" is missing.
        int saved = NowPlayingSettings.Styles.index(preferences.getString("style", ""));
        if (saved < 0) saved = NowPlayingSettings.Styles.FULL;
        style = NowPlayingSettings.Styles.allowed(saved, NowPlayingSettings.Styles.enabled(preferences));
        lyricsHidden = preferences.getBoolean("lyrics_hidden", false);
        coverLayout = true;
        layoutV = coverLayout ? 1f : 0f;
        closed = preferences.getBoolean("closed", false);
        if (!closed && multiWindow(context)) closed = forcedClosed = true;   // Maps opened in split screen
        splitChosen = preferences.getBoolean(SPLIT_KEY, false);
        carOnTop = preferences.getBoolean(SPLIT_CAR_TOP_KEY, false);
        syncCarOnTopFromOrder();
        size = preferences.getInt(SIZE_KEY, style == NowPlayingSettings.Styles.THIRD ? THIRD : FULL);
        if (size < THIRD || size > FULL) size = FULL;
        uprightSize = preferences.getInt(UPRIGHT_SIZE_KEY, size) == THIRD ? THIRD : TWO_THIRDS;
        uprightSizes();
        carTwoThirds = preferences.getBoolean(SPLIT_CAR_TWO_THIRDS_KEY, false);
        fx = preferences.getFloat("x", -1);
        thirdFy = snapY(preferences.getFloat(THIRD_Y_KEY, 0.5f));
        // Always on the side away from Maps' controls (1.16.0): the "near" side of older versions isn't used.
        nearSide = false;

        setTag(TAG_VIEW);
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                if (morphing) {
                    float r = Math.min(Math.max(0f, radiusNow), Math.min(morphNow.width(), morphNow.height()) / 2f);
                    outline.setRoundRect(Math.round(morphNow.left - morphBox.left),
                            Math.round(morphNow.top - morphBox.top), Math.round(morphNow.right - morphBox.left),
                            Math.round(morphNow.bottom - morphBox.top), r);
                    return;
                }
                if (closed) {   // the slim bar, inside the wider touch area
                    RectF bar = barRect(view.getWidth(), view.getHeight());
                    outline.setRoundRect(Math.round(bar.left), Math.round(bar.top), Math.round(bar.right),
                            Math.round(bar.bottom), dp(BAR_CORNER_DP));
                    return;
                }
                float radius = Math.min(dp(CORNER_DP), Math.min(view.getWidth(), view.getHeight()) / 2f);
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                if (splitOn()) outline.setAlpha(0f);   // two cards: the gap between them casts no shadow
            }
        });
        setElevation(restElevation());
        setClickable(true);   // touches on the card don't reach the map
        setVisibility(GONE);

        // The picture, and a scrim over it (lighter at the top, where the picture shows).
        art = new ImageView(context);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        addView(art, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        // A little larger than the card: many pictures have a thin light or dark edge of their own, which showed as a
        // line along the card's top (where the scrim is lightest) and sometimes its bottom.
        art.setScaleX(ART_OVERSCAN);
        art.setScaleY(ART_OVERSCAN);
        artAlpha = new Spring(Spring.EFFECTS_DEFAULT, 0.002f, a -> {
            if (!morphing) art.setAlpha(artShown());
            paintGlow();
            showThirdArt(a);
        });
        thirdSpring = new Spring(Spring.EFFECTS_DEFAULT, 0.002f, v -> {
            thirdV = v;
            if (!morphing) art.setAlpha(artShown());
            paintScrim();
        });
        View scrimView = new View(context);
        scrimLayers = new LayerDrawable(new Drawable[]{new ColorDrawable(Color.TRANSPARENT), scrim});
        scrimView.setBackground(scrimLayers);
        addView(scrimView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        art0 = art;
        scrim0 = scrimView;
        // Changing layout, the cover grows into the picture behind the card (and back): drawn by this copy of it, right
        // in the card (clipped by the card's rounded outline), while the cover itself is hidden.
        coverGhost = new ImageView(context);
        coverGhost.setScaleType(ImageView.ScaleType.CENTER_CROP);
        coverGhost.setClipToOutline(true);
        coverGhost.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), Math.max(0f, ghostRadius));
            }
        });
        coverGhost.setPivotX(0f);
        coverGhost.setPivotY(0f);
        coverGhost.setVisibility(GONE);
        addView(coverGhost, new LayoutParams(1, 1, Gravity.TOP | Gravity.LEFT));

        // Big.
        LinearLayout expandedLayout = new LinearLayout(context);
        expandedLayout.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(PAD_DP), side = dp(SIDE_DP);
        expandedLayout.setPadding(side, pad, side, side);
        // At the card's bottom, as tall as the large card: while the card changes size it is cut off at the top,
        // not squeezed, and its controls stay where the small card's are.
        addView(expandedLayout, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.BOTTOM));
        expandedCard = expandedLayout;

        // The handle: everything above the progress line (drag to move, tap to make small).
        LinearLayout handle = new LinearLayout(context);
        handle.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        handleParams.leftMargin = handleParams.rightMargin = pad - side;   // the title and lyrics keep PAD_DP
        expandedLayout.addView(handle, handleParams);
        LinearLayout top = topRow = new LinearLayout(context);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.TOP);
        handle.addView(top, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        appIcon = new ImageView(context);
        top.addView(appIcon, new LinearLayout.LayoutParams(dp(32), dp(32)));
        top.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1f));
        // Nothing else in the top row (owner, 2026-12-21: the new look, no buttons there). The pill and the page dots
        // are the card's own (over both cards, see pill); closing is the pull bar beside the card.
        handleView = handle;

        // The cover layout's square cover (rounded, Material 3's large shape), in the middle; the app's icon stays at the
        // top left, where the other layout has it.
        coverBox = new CoverBox(context);
        // While the cover shrinks to make room for the lyrics, it is drawn at its old size over its new, smaller box:
        // the box must not cut it off, and it is drawn above the lyrics' room (no shadow: the box has no background).
        coverBox.setClipChildren(false);
        coverBox.setTranslationZ(1f);
        // Its parents must not cut it either: they would crop it to the new box (a wide strip with its bottom gone).
        handle.setClipChildren(false);
        expandedLayout.setClipChildren(false);
        coverSquare = new FrameLayout(context);
        coverSquare.setClipToOutline(true);
        coverSquare.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(COVER_CORNER_DP));
            }
        });
        coverSquare.setPivotX(0f);
        coverSquare.setPivotY(0f);
        cover = new ImageView(context);
        cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        cover.setBackgroundColor(0x33FFFFFF);
        coverSquare.addView(cover, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        coverBox.addView(coverSquare);
        LinearLayout.LayoutParams coverParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f);
        coverParams.topMargin = dp(4);
        coverParams.bottomMargin = dp(COVER_GAP_DP);   // room between the cover and the lyrics or title
        handle.addView(coverBox, coverParams);
        coverBox.setVisibility(GONE);   // the cover is beside the title now (header)
        LinearLayout header = headerRow = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        headerParams.topMargin = dp(12);
        handle.addView(header, headerParams);
        headerCover = new ImageView(context);
        headerCover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        headerCover.setBackgroundColor(0x26FFFFFF);
        headerCover.setClipToOutline(true);
        headerCover.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(COVER_CORNER_DP));
            }
        });
        header.addView(headerCover, new LinearLayout.LayoutParams(dp(HEADER_COVER_DP), dp(HEADER_COVER_DP)));
        headerTexts = new LinearLayout(context);
        headerTexts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams headerTextsParams = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        headerTextsParams.leftMargin = dp(16);
        header.addView(headerTexts, headerTextsParams);
        // The room between the icon and the title: the lyrics, or the picture when there are none.
        lyricsSpace = new View(context);
        handle.addView(lyricsSpace, new LinearLayout.LayoutParams(1, 0, 1f));
        lyricsScroll = new ScrollView(context) {
            @Override
            protected float getTopFadingEdgeStrength() {
                return 0f;   // the line being sung is at the top: only the lines to come fade
            }
        };
        lyricsScroll.setVerticalScrollBarEnabled(false);
        lyricsScroll.setOverScrollMode(OVER_SCROLL_NEVER);
        lyricsScroll.setVerticalFadingEdgeEnabled(true);
        lyricsScroll.setFadingEdgeLength(dp(FADE_DP));
        // The box cuts the song to its own size. Its parents can't do it: they let the shrinking cover draw outside
        // its box (setClipChildren(false) above), and without this the whole song showed over the title and buttons.
        lyricsScroll.setOutlineProvider(ViewOutlineProvider.BOUNDS);
        lyricsScroll.setClipToOutline(true);
        lyricsList = new LinearLayout(context);
        lyricsList.setOrientation(LinearLayout.VERTICAL);
        lyricsScroll.addView(lyricsList, new ScrollView.LayoutParams(ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT));
        // All the room between the header and the seek bar (owner, 2026-12-21: as many lines as fit).
        LinearLayout.LayoutParams lyricsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        lyricsParams.topMargin = dp(12);
        lyricsParams.bottomMargin = dp(4);
        handle.addView(lyricsScroll, lyricsParams);
        lyricsScroll.setVisibility(GONE);
        // Turned back on (or resized), the lyrics open at the line being sung: hidden, they could not follow it, and
        // scrolling there from where they stopped showed the earlier lines above it as if it had just started.
        lyricsScroll.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (b - t != ob - ot && b - t > 0) keepLine();
        });
        lyricsBox();
        applySpace();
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
                // After this layout pass: changing the list's padding during it made Android lay it out twice.
                lyricsScroll.post(this::padLyrics);
                if (litLine >= 0) {
                    keepLine();   // the line being sung stays at the top: no jump
                    lyricsScroll.post(this::keepLine);
                }
            }
        });

        title = scrolling(context, 24, TEXT, true);
        boldText(title);
        artist = scrolling(context, 16, TEXT_DIM, false);
        headerTexts.addView(title);
        headerTexts.addView(artist);

        // Like, shuffle and repeat, on the same columns as play, previous and next under them.
        Columns actions = columns(context);
        like = actionButton(context, Icon.LIKE, t("Like"), this::toggleLike);
        shuffle = actionButton(context, Icon.SHUFFLE, t("Shuffle"), this::toggleShuffle);
        repeat = actionButton(context, Icon.REPEAT, t("Repeat"), this::nextRepeat);
        actions.addColumn(like, dp(ACTION_DP), dp(ACTION_DP));
        actions.addColumn(shuffle, dp(ACTION_DP), dp(ACTION_DP));
        actions.addColumn(repeat, dp(ACTION_DP), dp(ACTION_DP));
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(ACTION_DP));
        // Room above, as Google's card has, and the icons in the middle between the artist and the progress line:
        // the progress line's own box has 14 dp above its wave, so it is 14 dp closer.
        actionsParams.topMargin = dp(24);
        expandedLayout.addView(actions, actionsParams);
        actionsRow = actions;
        actions.setVisibility(GONE);   // no like, shuffle and repeat row any more (owner, 2026-12-21: fewer buttons)

        progress = new WavyProgress(context);
        // A tall strip, so it is easy to catch and drag while driving (owner, 2026-12-21).
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(44));
        progressParams.topMargin = dp(10);
        expandedLayout.addView(progress, progressParams);

        LinearLayout times = new LinearLayout(context);
        times.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams timesParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        timesParams.leftMargin = timesParams.rightMargin = pad - side;
        expandedLayout.addView(times, timesParams);
        elapsed = text(context, 12, TEXT_DIM, false);
        total = text(context, 12, TEXT_DIM, false);
        total.setGravity(Gravity.END);
        times.addView(elapsed, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        times.addView(total, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        progress.setOnSeek((pos, done) -> {
            elapsed.setText(time(pos));
            if (done) player.seekTo(pos);
        });

        // Play/pause (a big morphing pill), previous, next: on Google's columns (play at the left edge, previous in the
        // middle, next as far from the right edge as play's centre is from the left).
        Columns controls = columns(context);
        LinearLayout.LayoutParams controlsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(72));
        // Clear of the seek bar's times, so a seek never lands on play/pause (owner, 2026-12-21: "too near").
        controlsParams.topMargin = dp(20);
        expandedLayout.addView(controls, controlsParams);
        play = new MorphButton(context, new Icon(Icon.PLAY, 0xFF003544));
        // The symbol's triangle about a third of the button's height, as on Google's card.
        int playPad = dp(14);
        play.setPadding(playPad, playPad, playPad, playPad);
        play.setOnClickListener(v -> player.playPause());
        controls.addColumn(play, Columns.ANCHOR, dp(72));
        previousIcon = new Icon(Icon.PREVIOUS, TEXT);
        previous = skipButton(context, previousIcon, t("Previous"), -1, () -> player.previous());
        controls.addColumn(previous, dp(SKIP_DP), dp(SKIP_DP));
        nextIcon = new Icon(Icon.NEXT, TEXT);
        next = skipButton(context, nextIcon, t("Next"), 1, () -> player.next());
        controls.addColumn(next, dp(SKIP_DP), dp(SKIP_DP));

        // Small: title, artist and play/pause.
        LinearLayout thirdLayout = new LinearLayout(context);
        thirdLayout.setOrientation(LinearLayout.VERTICAL);
        // A little tighter at the top than the large card; its sides and bottom like the large card's.
        thirdLayout.setPadding(side, pad - dp(4), side, side);
        addView(thirdLayout, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        thirdCard = thirdLayout;
        LinearLayout thirdTop = new LinearLayout(context);
        thirdTop.setOrientation(LinearLayout.HORIZONTAL);
        thirdTop.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams thirdTopParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        thirdTopParams.leftMargin = thirdTopParams.rightMargin = pad - side;
        thirdLayout.addView(thirdTop, thirdTopParams);
        thirdTop.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout thirdTexts = new LinearLayout(context);
        thirdTexts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams thirdTextsParams = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        thirdTextsParams.rightMargin = dp(4);
        thirdTitle = scrolling(context, 20, TEXT, true);
        boldText(thirdTitle);
        thirdArtist = scrolling(context, 15, TEXT_DIM, false);
        thirdTexts.addView(thirdTitle);
        thirdTexts.addView(thirdArtist);
        thirdArt = new ImageView(context);
        thirdArt.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thirdArt.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(THIRD_ART_CORNER_DP));
            }
        });
        thirdArt.setClipToOutline(true);
        // The picture at the left, as on the larger sizes (owner, 2026-12-21: one layout at every size); no X.
        LinearLayout.LayoutParams thirdArtParams = new LinearLayout.LayoutParams(dp(THIRD_ART_DP), dp(THIRD_ART_DP));
        thirdArtParams.rightMargin = dp(14);
        thirdArtParams.gravity = Gravity.CENTER_VERTICAL;
        thirdTop.addView(thirdArt, thirdArtParams);
        thirdTop.addView(thirdTexts, thirdTextsParams);
        this.thirdTop = thirdTop;
        sideLyric = new TextView(context);
        sideLyric.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        sideLyric.setTextColor(TEXT);
        sideLyric.setMaxLines(3);
        sideLyric.setEllipsize(android.text.TextUtils.TruncateAt.END);
        sideLyric.setLineSpacing(0, 1.05f);
        sideLyric.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams sideLyricParams = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.MATCH_PARENT, 1.4f);
        sideLyricParams.leftMargin = dp(20);
        thirdTop.addView(sideLyric, sideLyricParams);
        sideLyric.setVisibility(GONE);
        // The line being sung, wrapping onto a second line when long (owner, 2026-12-21: no cut-off lines).
        // Fixed 2-row minimum space so the title, artist, cover and buttons never shift when lyrics appear or wrap.
        thirdLyric = new TextView(context);
        boldText(thirdLyric);
        thirdLyric.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        thirdLyric.setTextColor(TEXT);
        thirdLyric.setMinLines(2);
        thirdLyric.setMaxLines(2);
        thirdLyric.setEllipsize(android.text.TextUtils.TruncateAt.END);
        thirdLyric.setLineSpacing(0, 1.05f);
        thirdLyric.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams thirdLyricParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        thirdLyricParams.leftMargin = thirdLyricParams.rightMargin = pad - side;
        thirdLyricParams.topMargin = dp(8);
        thirdLayout.addView(thirdLyric, thirdLyricParams);
        thirdLyric.setVisibility(INVISIBLE);

        Columns thirdControls = columns(context);
        LinearLayout.LayoutParams thirdControlsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(64));
        thirdControlsParams.topMargin = dp(6);
        thirdLayout.addView(thirdControls, thirdControlsParams);
        thirdPlay = new MorphButton(context, new Icon(Icon.PLAY, 0xFF003544));
        int thirdPlayPad = dp(12.5f);
        thirdPlay.setPadding(thirdPlayPad, thirdPlayPad, thirdPlayPad, thirdPlayPad);
        thirdPlay.setOnClickListener(v -> player.playPause());
        thirdControls.addColumn(thirdPlay, Columns.ANCHOR, dp(64));
        thirdPrevious = skipButton(context, new Icon(Icon.PREVIOUS, TEXT), t("Previous"), -1, () -> player.previous());
        thirdControls.addColumn(thirdPrevious, dp(SKIP_DP), dp(SKIP_DP));
        thirdNext = skipButton(context, new Icon(Icon.NEXT, TEXT), t("Next"), 1, () -> player.next());
        thirdControls.addColumn(thirdNext, dp(SKIP_DP), dp(SKIP_DP));

        // Closed: a slim bar at the screen's edge (tap it, or pull it toward the map, to open the card; drag it up or
        // down to move it). The bar is the card's own shape; this empty view only says what it is.
        // Closed (owner, 2026-12-21: the new look): a tab at the screen's edge that shows what is inside, the song's
        // cover and play or pause for the music card, the battery and fuel for Car info; tap it to open the card.
        FrameLayout closedFrame = new FrameLayout(context);
        closedFrame.setContentDescription(t("Open the card"));
        closedContent = new LinearLayout(context);
        closedContent.setOrientation(LinearLayout.VERTICAL);
        closedContent.setGravity(Gravity.CENTER);
        closedContent.setPadding(dp(8), dp(10), dp(8), dp(10));
        closedFrame.addView(closedContent, new FrameLayout.LayoutParams(dp(BAR_W), dp(BAR_H)));
        closedCover = new ImageView(context);
        closedCover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        closedCover.setClipToOutline(true);
        closedCover.setBackgroundColor(0xFF4A5056);   // behind the note of a song without a cover: white on the light tab
        closedCover.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(8));
            }
        });
        closedContent.addView(closedCover, new LinearLayout.LayoutParams(dp(36), dp(36)));
        closedPlayIcon = new Icon(Icon.PLAY, Color.WHITE);
        ImageView closedPlay = new ImageView(context);
        closedPlay.setImageDrawable(closedPlayIcon);
        LinearLayout.LayoutParams closedPlayParams = new LinearLayout.LayoutParams(dp(20), dp(20));
        closedPlayParams.topMargin = dp(4);
        closedContent.addView(closedPlay, closedPlayParams);
        closedMusic = new View[]{closedCover, closedPlay};
        closedBattery = text(context, 13, Color.WHITE, true);
        closedFuel = text(context, 13, Color.WHITE, true);
        closedBattery.setGravity(Gravity.CENTER_VERTICAL);
        closedFuel.setGravity(Gravity.CENTER_VERTICAL);
        closedBoltIcon = new Icon(Icon.BOLT, Color.WHITE);
        closedFuelIcon = new Icon(Icon.FUEL, Color.WHITE);
        for (Icon i : new Icon[]{closedBoltIcon, closedFuelIcon}) i.setBounds(0, 0, dp(14), dp(14));
        closedBattery.setCompoundDrawablesRelative(closedBoltIcon, null, null, null);
        closedFuel.setCompoundDrawablesRelative(closedFuelIcon, null, null, null);
        closedBattery.setCompoundDrawablePadding(dp(4));
        closedFuel.setCompoundDrawablePadding(dp(4));
        LinearLayout.LayoutParams closedBatteryParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        LinearLayout.LayoutParams closedFuelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        closedFuelParams.topMargin = dp(6);
        closedContent.addView(closedBattery, closedBatteryParams);
        closedContent.addView(closedFuel, closedFuelParams);
        closedView = closedFrame;
        addView(closedView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        // The page indicators (Material 3 Expressive): in the card's padding, so they never cover its contents.
        appDots = new PageDots(context, false);
        appDots.setSlim(lowLook);
        appDots.setColors(0x33000000, Color.WHITE);
        // At the top right, in line with the app's icon (owner, 2026-12-21: the pill has the middle). In portrait there is no
        // pill, and they are smaller, in the empty strip along the top (owner, 2026-12-27: they lay on the tyre pressure).
        LayoutParams appDotsParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        appDotsParams.topMargin = dp(PAD_DP + 8);
        appDotsParams.rightMargin = dp(PAD_DP);
        addView(appDots, appDotsParams);
        appDots.set(1, 0, false);   // hidden until two apps have a card

        // Open: the bar beside the card, on its side facing the map; pull it toward the screen's edge to close.
        pullBar = new PullBar(context);
        pullBar.setListener(new PullBar.Listener() {
            @Override
            public void onPull(float dx) {
                pullTo(dx);
            }

            @Override
            public void onRelease(float dx, float velocity) {
                pullEnd(dx, velocity);
            }
        });

        // Taps (drags anywhere on the card move it: onInterceptTouchEvent).
        // A tap anywhere on the card but its buttons and seek bar changes its style (dispatchTouchEvent).
        java.util.Collections.addAll(notTaps, play, previous, next, thirdPlay, thirdPrevious, thirdNext, progress, like,
                shuffle, repeat);
        if (lyricsButton != null) notTaps.add(lyricsButton);
        if (layoutButton != null) notTaps.add(layoutButton);
        showLayoutButton();
        applyColors(ArtColors.DEFAULT, false);
        applySize();
        addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (r - l != or - ol || b - t != ob - ot) place();
        });
        app.mapsvoice.extension.livecard.carinfo.CarInfoCard.loadFonts(context, fonts -> {
            googleSans = fonts;
            Log.i("MapsNowPlaying", "font: Google Sans");
            applyFonts();
        });
    }

    // Player.

    @Override
    public void onPlayerChanged(MediaMetadata m, PlaybackState s, Bundle e) {
        cardsChanged();
        metadata = m;
        state = s;
        extras = e;
        String songTitle = Player.title(m);
        int st = s == null ? PlaybackState.STATE_NONE : s.getState();
        boolean show = !TextUtils.isEmpty(songTitle) && st != PlaybackState.STATE_NONE
                && st != PlaybackState.STATE_STOPPED && st != PlaybackState.STATE_ERROR;
        RadioStation station = show ? RadioStation.of(player.connectedPackage(), songTitle, m) : null;
        radio = station != null;
        if (radio && !bare && (closed || car || !hasSong)) {   // comes in small, instead of shrinking right away
            bare = true;
            applySize();
        }
        hasSong = show;
        carChanged();   // shows or hides the card too
        if (!show) {
            main.removeCallbacks(tick);
            return;
        }

        String songArtist = first(m, MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_ALBUM_ARTIST,
                MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
        // Morphe's lyrics can show the sung line as the session's title ("lyrics in media session"): YouTube Music
        // then also sends the real title and artist.
        String realTitle = extra(SessionExtras.KEY_TITLE), realArtist = extra(SessionExtras.KEY_ARTIST);
        if (!TextUtils.isEmpty(realTitle)) {
            songTitle = realTitle;
            songArtist = realArtist;
        }
        if (radio) {
            songTitle = station.name;
            songArtist = station.band;
        }
        boolean hasArtist = !TextUtils.isEmpty(songArtist);
        lyricsTitle = songTitle;
        lyricsArtist = songArtist;
        mediaId = m.getString(MediaMetadata.METADATA_KEY_MEDIA_ID);
        // Only what changed: setting the same text again restarted the scrolling title and laid the card out again
        // (the lyrics too), every time the app resent its state, as it does on every tap of a button.
        text(title, songTitle);
        text(thirdTitle, songTitle);
        text(artist, hasArtist ? songArtist : "");
        text(thirdArtist, hasArtist ? songArtist : "");
        visible(artist, hasArtist ? VISIBLE : GONE);
        visible(thirdArtist, hasArtist ? VISIBLE : GONE);

        duration = radio ? 0 : Math.max(0, m.getLong(MediaMetadata.METADATA_KEY_DURATION));
        visible(progress, radio ? INVISIBLE : VISIBLE);   // nothing to seek in
        progress.setEnabled(duration > 0 && Player.can(s, PlaybackState.ACTION_SEEK_TO));
        text(total, duration > 0 ? time(duration) : "");

        boolean playing = Player.isPlaying(s);
        play.setPlaying(playing);
        thirdPlay.setPlaying(playing);
        if (closedPlayIcon != null) closedPlayIcon.setKind(playing ? Icon.PAUSE : Icon.PLAY);
        enable(previous, Player.can(s, PlaybackState.ACTION_SKIP_TO_PREVIOUS));
        enable(next, Player.can(s, PlaybackState.ACTION_SKIP_TO_NEXT));
        enable(thirdPrevious, Player.can(s, PlaybackState.ACTION_SKIP_TO_PREVIOUS));
        enable(thirdNext, Player.can(s, PlaybackState.ACTION_SKIP_TO_NEXT));

        showActions(s, m);
        showAppIcon();
        showArt(m);
        updateTime();
        showLyrics();
        main.removeCallbacks(tick);
        if (playing && !radio) main.postDelayed(tick, TICK_MS);
        if (!morphing && !closed && !car && isThird() != shownThird) applySize();   // never one size with the other's contents
    }

    /** Sets [t] only if it differs (setting the same text again lays the card out again). */
    private static void text(TextView v, CharSequence t) {
        if (!TextUtils.equals(v.getText(), t)) v.setText(t);
    }

    private static void visible(View v, int visibility) {
        if (v.getVisibility() != visibility) v.setVisibility(visibility);
    }

    private void updateTime() {
        if (metadata == null) return;
        long pos = radio ? 0 : Player.position(state);
        if (duration > 0) pos = Math.min(pos, duration);
        progress.set(pos, duration, Player.isPlaying(state));
        if (!progress.isDragging()) text(elapsed, radio ? "" : time(pos));
    }

    private void showAppIcon() {
        String pkg = player.connectedPackage();
        if (pkg == null || pkg.equals(iconPackage)) return;
        iconPackage = pkg;
        try {
            Drawable icon = getContext().getPackageManager().getApplicationIcon(pkg);
            appIcon.setImageDrawable(icon);
            appIcon.setVisibility(VISIBLE);
        } catch (Throwable t) {
            appIcon.setVisibility(INVISIBLE);
        }
    }

    // Like, shuffle and repeat: the music app's own actions. Apps offer them for car screens as custom actions in their
    // playback state (found by their names, as each app names them its own way); shuffle and repeat can also be the
    // compat library's commands, and like a thumb rating. What the app doesn't offer is dimmed. Whether each is on is
    // read from the action's name when it says (like "Shuffle on", "Remove from Liked Songs"), else kept from the taps.

    private static final String COMPAT_SHUFFLE = "android.support.v4.media.session.action.SET_SHUFFLE_MODE";
    private static final String COMPAT_SHUFFLE_ARG = "android.support.v4.media.session.action.ARGUMENT_SHUFFLE_MODE";
    private static final String COMPAT_REPEAT = "android.support.v4.media.session.action.SET_REPEAT_MODE";
    private static final String COMPAT_REPEAT_ARG = "android.support.v4.media.session.action.ARGUMENT_REPEAT_MODE";
    /** The compat library's playback state actions (it passes them on in the framework state's actions). */
    private static final long COMPAT_CAN_REPEAT = 1L << 18, COMPAT_CAN_SHUFFLE = 1L << 21;
    /** Repeat modes, as the compat library numbers them. */
    private static final int REPEAT_OFF = 0, REPEAT_ONE = 1, REPEAT_ALL = 2;
    private PlaybackState.CustomAction likeAction, shuffleAction, repeatAction;
    private boolean liked, shuffleOn;
    private int repeatMode = REPEAT_OFF;
    /** The song [liked] is for (a new song starts not liked, unless its app says otherwise). */
    private String likedFor;

    /** A row of three on the button columns (see {@link Columns}). */
    private Columns columns(Context context) {
        return new Columns(context, dp(SIDE_DP), dp(PLAY_MIN_DP));
    }

    private ActionButton actionButton(Context context, int kind, String description, Runnable action) {
        ActionButton b = new ActionButton(context, new Icon(kind, TEXT), TEXT, kind != Icon.LIKE, description);
        int p = Math.round((dp(ACTION_DP) - dp(ACTION_ICON_DP)) / 2f);
        b.setPadding(p, p, p, p);
        b.setOnClickListener(v -> {
            b.popIcon();
            action.run();
        });
        b.setAvailable(false);
        return b;
    }

    /** The buttons for this playback state and song: which the app offers, and whether each is on. */
    private void showActions(PlaybackState s, MediaMetadata m) {
        // Whole words only (see CustomActions.find): "star" must not take Spotify's START_RADIO, which restarts the song.
        // "collection": Spotify's ADD_TO_COLLECTION / REMOVE_FROM_COLLECTION.
        likeAction = CustomActions.find(s,
                new String[]{"like", "thumb", "heart", "favorite", "favourite", "save", "star", "collection", "unlike"},
                new String[]{"dislike", "thumbs down", "thumb down", "unstar", "radio", "start"});
        shuffleAction = CustomActions.find(s, new String[]{"shuffle"}, null);
        repeatAction = CustomActions.find(s, new String[]{"repeat", "loop"}, null);
        long actions = s == null ? 0 : s.getActions();

        String song = m == null ? null : m.getString(MediaMetadata.METADATA_KEY_MEDIA_ID);
        if (song == null && m != null) song = m.getString(MediaMetadata.METADATA_KEY_TITLE);
        if (!Objects.equals(song, likedFor)) {
            likedFor = song;
            liked = false;
        }
        android.media.Rating rating = m == null ? null : m.getRating(MediaMetadata.METADATA_KEY_USER_RATING);
        if (rating != null && rating.getRatingStyle() == android.media.Rating.RATING_THUMB_UP_DOWN && rating.isRated()) {
            liked = rating.isThumbUp();
        }
        Boolean said = CustomActions.stateIn(likeAction, true);
        if (said != null) liked = said;
        said = CustomActions.stateIn(shuffleAction, false);
        if (said != null) shuffleOn = said;
        if (repeatAction != null) {
            String name = CustomActions.name(repeatAction);
            Boolean on = CustomActions.stateIn(repeatAction, false);
            if (name.contains("one") || name.contains("1") || name.contains("single")) repeatMode = REPEAT_ONE;
            else if (on != null) repeatMode = on ? REPEAT_ALL : REPEAT_OFF;
        }

        boolean canRate = (actions & PlaybackState.ACTION_SET_RATING) != 0 && rating != null
                && rating.getRatingStyle() == android.media.Rating.RATING_THUMB_UP_DOWN;
        like.setAvailable(likeAction != null || canRate);
        shuffle.setAvailable(shuffleAction != null || (actions & COMPAT_CAN_SHUFFLE) != 0);
        repeat.setAvailable(repeatAction != null || (actions & COMPAT_CAN_REPEAT) != 0);
        applyActionLooks(true);
    }

    private void applyActionLooks(boolean animate) {
        like.setOn(liked, animate);
        like.setContentDescription(t(liked ? "Liked. Tap to unlike" : "Like"));
        shuffle.setOn(shuffleOn, animate);
        shuffle.setContentDescription(t(shuffleOn ? "Shuffle on" : "Shuffle off"));
        repeat.setKind(repeatMode == REPEAT_ONE ? Icon.REPEAT_ONE : Icon.REPEAT);
        repeat.setOn(repeatMode != REPEAT_OFF, animate);
        repeat.setContentDescription(t(repeatMode == REPEAT_ONE ? "Repeat one" : repeatMode == REPEAT_ALL ? "Repeat all"
                : "Repeat off"));
    }

    private void toggleLike() {
        if (!like.isAvailable()) return;
        if (likeAction != null) {
            player.sendCustomAction(likeAction.getAction(), likeAction.getExtras());
        } else {
            player.rate(android.media.Rating.newThumbRating(!liked));
        }
        liked = !liked;
        applyActionLooks(true);
    }

    private void toggleShuffle() {
        if (!shuffle.isAvailable()) return;
        if (shuffleAction != null) {
            player.sendCustomAction(shuffleAction.getAction(), shuffleAction.getExtras());
        } else {
            Bundle args = new Bundle();
            args.putInt(COMPAT_SHUFFLE_ARG, shuffleOn ? 0 : 1);   // SHUFFLE_MODE_NONE / SHUFFLE_MODE_ALL
            player.sendCustomAction(COMPAT_SHUFFLE, args);
        }
        shuffleOn = !shuffleOn;
        applyActionLooks(true);
    }

    /** Repeat: off, all, one, off again (the order music apps use). */
    private void nextRepeat() {
        if (!repeat.isAvailable()) return;
        int next = repeatMode == REPEAT_OFF ? REPEAT_ALL : repeatMode == REPEAT_ALL ? REPEAT_ONE : REPEAT_OFF;
        if (repeatAction != null) {
            player.sendCustomAction(repeatAction.getAction(), repeatAction.getExtras());
        } else {
            Bundle args = new Bundle();
            args.putInt(COMPAT_REPEAT_ARG, next);
            player.sendCustomAction(COMPAT_REPEAT, args);
        }
        repeatMode = next;
        applyActionLooks(true);
    }

    // Picture and colours.

    /**
     * The song's picture. Known by what it shows, not by which bitmap carries it: music apps resend their song (a new
     * copy of the same picture) whenever their state changes, as on every tap of like, shuffle or play, and taking that
     * for a new picture redid its colours and blur and faded it in again, which made the card stutter. Its colours and
     * frosted blur are worked out away from the main thread.
     */
    private void showArt(MediaMetadata m) {
        final Bitmap bitmap = Art.bitmapOf(m);
        final String uri = Art.uriOf(m);
        String key = bitmap != null ? "bitmap:" + contentKey(bitmap) : uri;
        if (key != null && key.equals(artKey)) return;
        artKey = key;
        if (bitmap == null && uri == null) {
            setArt(null, ArtColors.of(null), null);
            return;
        }
        final Context app = getContext().getApplicationContext();
        NowPlaying.background(() -> {
            Bitmap shown = bitmap;
            if (shown == null) shown = Art.cached(uri);
            if (shown == null) shown = Art.load(app, uri);
            final Bitmap art = shown;
            ArtColors c = ArtColors.of(art);
            FrostedDrawable frost = FrostedDrawable.of(art);
            main.post(() -> {
                if (key == null ? artKey == null : key.equals(artKey)) setArt(art, c, frost);
            });
        });
    }

    /** What a picture shows, in short: its size and 64 of its pixels (the same picture resent gives the same key). */
    private static String contentKey(Bitmap b) {
        try {
            if (b.getConfig() == Bitmap.Config.HARDWARE) return "id" + System.identityHashCode(b);
            int w = b.getWidth(), h = b.getHeight();
            long hash = 17;
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 8; x++) {
                    hash = hash * 31 + b.getPixel((2 * x + 1) * w / 16, (2 * y + 1) * h / 16);
                }
            }
            return w + "x" + h + ":" + Long.toHexString(hash);
        } catch (Throwable t) {
            return "id" + System.identityHashCode(b);
        }
    }

    private void setArt(Bitmap bitmap, ArtColors c, FrostedDrawable frost) {
        // No picture: no drawable at all (an empty bitmap drawable only made Android warn).
        art.setImageDrawable(bitmap == null ? null : new BitmapDrawable(getResources(), bitmap));
        cover.setImageDrawable(bitmap == null ? null : new BitmapDrawable(getResources(), bitmap));
        if (headerCover != null) headerCover.setImageDrawable(bitmap == null ? new Icon(radio ? Icon.RADIO : Icon.NOTE, TEXT_DIM)
                : new BitmapDrawable(getResources(), bitmap));
        if (closedCover != null) closedCover.setImageDrawable(bitmap == null ? new Icon(radio ? Icon.RADIO : Icon.NOTE, TEXT_DIM)
                : new BitmapDrawable(getResources(), bitmap));
        coverGhost.setImageDrawable(bitmap == null ? null : new BitmapDrawable(getResources(), bitmap));
        if (bitmap == null) {   // no picture: a note (or a radio) on a soft tile
            thirdArt.setImageDrawable(new Icon(radio ? Icon.RADIO : Icon.NOTE, TEXT_DIM));
            thirdArt.setBackgroundColor(0x26FFFFFF);
            int p = dp(13);
            thirdArt.setPadding(p, p, p, p);
            showThirdArt(1f);
        } else {
            thirdArt.setImageDrawable(new BitmapDrawable(getResources(), bitmap));
            thirdArt.setBackground(null);
            thirdArt.setPadding(0, 0, 0, 0);
        }
        glow = frost;
        scrimLayers.setDrawable(0, glow != null ? glow : new ColorDrawable(Color.TRANSPARENT));
        paintGlow();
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
        scrimColorNow = scrimColor;
        paintScrim();
        progress.setColors(accent, track);
        play.setColors(accent, onAccent);
        thirdPlay.setColors(accent, onAccent);
    }

    /**
     * The scrim: lighter at the top where the picture shows. With the cover, a light veil over the frosted picture
     * ({@link FrostedDrawable}): clear at the top, a little deeper at the bottom where the buttons are.
     */
    private void paintScrim() {
        float c = frost();
        scrim.setColors(new int[]{withAlpha(scrimColorNow, Math.round(lerp(0x59, 0x00, c))),
                withAlpha(scrimColorNow, Math.round(lerp(0xB3, 0x33, c))),
                withAlpha(scrimColorNow, Math.round(lerp(0xF0, 0x80, c)))});
        scrimBackground = scrimColorNow;
        paintGlow();
        applyBackground();
    }

    /** The blurred picture behind the cover's scrim: shown with the cover, fading in with the picture. */
    private void paintGlow() {
        if (glow != null) glow.setAlpha(Math.round(255 * frost() * clamp(artAlpha.value())));
    }

    /** How frosted the background is: 1 with the cover and on the small card, 0 with the picture behind. */
    private float frost() {
        return Math.max(clamp(layoutV), clamp(thirdV));
    }

    /** How much of the picture behind the card shows: none with the cover or on the small card. */
    private float artShown() {
        return clamp(artAlpha.value()) * (1f - frost());
    }

    /** The small card's picture comes in with the song's: fading in as it grows from a little smaller. */
    private void showThirdArt(float a) {
        if (thirdArt == null) return;
        float v = clamp(a);
        thirdArt.setAlpha(v);
        float scale = 0.85f + 0.15f * a;   // the spring's own motion
        thirdArt.setScaleX(scale);
        thirdArt.setScaleY(scale);
    }

    /** The small card turned large or small: the background springs between the picture and frosted glass. */
    private void thirdLookChanged(boolean animate) {
        if (thirdSpring == null) return;
        float to = shownThird && !closed ? 1f : 0f;
        if (animate && isAttachedToWindow()) thirdSpring.animateTo(to);
        else thirdSpring.snapTo(to);
    }

    // ---- The large card's layouts

    private static final int COVER_CORNER_DP = 16, COVER_MIN_DP = 112, COVER_GAP_DP = 16;
    /** The small card's picture: its size and corners. */
    private static final int THIRD_ART_DP = 52, THIRD_ART_CORNER_DP = 10;

    private void refreshApps() {
        player.refreshApps();
    }

    /** The layout is always cover (the layout toggle was removed). */
    private String currentLayout() {
        return "cover";
    }

    /** Layout toggle removed: keep cover layout. */
    private void nextLayout() {
        setCoverLayout(true);
        showLayoutButton();
    }

    /** Only one layout exists now: keep the button hidden. */
    private void showLayoutButton() {
        if (layoutButton == null) return;
        layoutButton.setVisibility(GONE);
    }

    /** Changes the layout (cover or backdrop), with its animation. */
    private void setCoverLayout(boolean on) {
        if (on == coverLayout) return;
        coverLayout = on;
        // The large card's least height is the same in every layout (minBigHeight): its height stays.
        // On: the room for the cover opens (the title and lyrics spring down) and the cover grows in. Off: the cover
        // shrinks away first, then the room closes the same way (layoutFrame).
        if (on) {
            flip(() -> {
                coverBox.setVisibility(VISIBLE);
                applySpace();
                lyricsBox();
            });
        }
        layoutSpring.animateTo(on ? 1f : 0f);
        View parent = (View) getParent();
        if (parent != null && !closed && !shownThird) {
            if (!fitStyle(parent, true)) post(this::place);   // the large card may need to be a little taller
        }
    }

    /** One frame of the layout change: the cover grows in (a little past its size, then back), the picture fades. */
    private void layoutFrame(float v) {
        layoutV = v;
        float shown = clamp(v);
        applyCoverTransform();
        if (!morphing) art.setAlpha(artShown());
        paintScrim();
        if (!coverLayout && !layoutSpring.running() && v <= 0.001f && coverBox.getVisibility() == VISIBLE) {
            flip(() -> {   // the rest springs up into its room
                coverBox.setVisibility(GONE);
                applySpace();
                lyricsBox();
            });
        }
    }

    /** A sideways swipe on the large card: its contents follow a little. */
    private void swipeTo(float dx) {
        boolean further = pages().size() > 1;   // there is another card
        swipeX.stop();
        // A rubber band: it follows less the further it goes, and never more than a hint of movement.
        float max = dp(further ? 28 : 10);
        float pull = Math.abs(dx) * (further ? 0.35f : 0.12f);
        swiped().setTranslationX(Math.signum(dx) * max * (1f - (float) Math.exp(-pull / max)));
    }

    /**
     * The swipe let go: far enough (or flung) toward another app's card, the card shows it (its contents come in from
     * that side); else they spring back.
     */
    private void swipeEnd(float dx, float velocity) {
        swiping = false;
        swipeX.snapTo(swiped().getTranslationX());
        boolean far = Math.abs(dx) > dp(56) || Math.abs(dx) > dp(16) && Math.abs(velocity) > dp(600);
        int step = dx < 0 ? 1 : -1;
        if (far && chooseCard(step)) swipeX.snapTo(dp(40) * step);
        swipeX.animateTo(0f);
        if (far) appDots.flash();
    }

    /** The next page that way: another music app's, or Car info. After the last comes the first, and back. */
    private boolean chooseCard(int step) {
        List<String> pages = pages();
        if (pages.size() < 2) return false;
        String next = pages.get(Math.floorMod(cardIndex() + step, pages.size()));
        if (CarInfo.KEY.equals(next)) {
            setCarFront(true);
            return true;
        }
        if (!player.choose(next)) return false;
        if (car) setCarFront(false);
        return true;
    }

    /**
     * The Live cards there are, in the order of the settings: the package of each app with a song (playing or paused),
     * and Car info's key.
     */
    private List<String> pages() {
        List<String> pages = new ArrayList<>(player.songApps());
        String active = player.activePackage();
        if (hasSong && active != null && !pages.contains(active)) pages.add(active);
        if (carOn() && !splitOn()) pages.add(CarInfo.KEY);   // shown with the music, not swiped to
        List<String> order = NowPlayingSettings.LiveApps.order(preferences);
        pages.sort(java.util.Comparator.comparingInt(page -> {
            return order.indexOf(CarInfo.KEY.equals(page) ? page : NowPlayingSettings.LiveApps.MUSIC);
        }));
        return pages;
    }

    /** The dots showing which card this is: only with two or more, and on the small card only with a Car info page. */
    private void updateDots(boolean flash) {
        showClosedContent();
        boolean expanded = !closed && (!shownThird || carOn()) && getVisibility() == VISIBLE;
        if (!expanded) {
            appDots.hideNow();
            return;
        }
        appDots.set(pages().size(), cardIndex(), flash);   // from two on
    }

    /** The closed tab: the music card's cover and play/pause, or Car info's battery and fuel, in the bar's colours. */
    private void showClosedContent() {
        if (closedContent == null) return;
        boolean onCar = splitChosen ? carLarger() : car;
        for (View v : closedMusic) v.setVisibility(onCar ? GONE : VISIBLE);
        int battery = carInfo == null ? -1 : carInfo.battery(), fuel = carInfo == null ? -1 : carInfo.fuel();
        closedBattery.setVisibility(onCar ? VISIBLE : GONE);
        closedFuel.setVisibility(onCar ? VISIBLE : GONE);
        if (onCar) {
            closedBattery.setText(battery >= 0 ? battery + "%" : "–");
            closedFuel.setText(fuel >= 0 ? fuel + "%" : "–");
            closedContent.setContentDescription(t("Open Car info: battery {0}, fuel {1}",
                    battery >= 0 ? battery + "%" : t("unknown"), fuel >= 0 ? fuel + "%" : t("unknown")));
        } else closedContent.setContentDescription(t("Open the music card"));
        // On the bar's colour: dark by day, light at night.
        int ink = closedColor == TAB_LIGHT ? 0xFF1F1F1F : Color.WHITE;
        closedBattery.setTextColor(ink);
        closedFuel.setTextColor(ink);
        if (closedPlayIcon != null) closedPlayIcon.setColor(ink);
        if (closedBoltIcon != null) {
            closedBoltIcon.setColor(ink);
            closedFuelIcon.setColor(ink);
        }
        int c = closed && !morphing ? VISIBLE : GONE;
        if (closedContent.getVisibility() != c) closedContent.setVisibility(c);
    }

    /** Where the page shown is among {@link #pages}. */
    private int cardIndex() {
        return Math.max(0, pages().indexOf(car ? CarInfo.KEY : player.activePackage()));
    }

    /** The number of apps with a card may have changed: the pill follows. */
    private void cardsChanged() {
        if (!closed && (!shownThird || carOn())) updateDots(false);
    }

    // Lyrics: the lyrics YouTube Music's Morphe "Third-party lyrics" has for the song, sent in the session's extras;
    // when it has none (or isn't there), the lyrics YouTube Music itself shows ({@link YouTubeLyrics}). Settings →
    // Lyrics can use only one of the two. With none, the song's picture shows instead.

    /** The song the lyrics are for (its real title and artist), and its media id (YouTube Music: its video id). */
    private String lyricsTitle, lyricsArtist, mediaId;
    /** YouTube Music's own lyrics shown now, or null. */
    private YouTubeLyrics.Result ownLyrics;

    private void showLyrics() {
        ownLyrics = null;
        if (radio || !lyricsWanted()) {
            lyricsKnown(false);
            lyricsId = null;
            setLyricsShown(false);
            return;
        }
        // The choice is only there for a patched YouTube Music (Settings hides it else).
        String source = player.activePatched() ? NowPlayingSettings.Lyrics.source(preferences) : NowPlayingSettings.Lyrics.BOTH;
        String[] lines = null;
        long[] times = null;
        boolean synced = false;
        String id = null;
        int index = -1;
        // Lyrics the music app sends (YouTube Music: Morphe's Third-party lyrics; Spotify: its own lyrics). The source
        // choice is YouTube Music's.
        if (!NowPlayingSettings.Lyrics.YOUTUBE.equals(source) || !isYouTubeMusic()) {
            String state = extra(SessionExtras.KEY_STATE);
            synced = SessionExtras.SYNCED.equals(state);
            if (synced || SessionExtras.UNSYNCED.equals(state)) {
                lines = stringArray(SessionExtras.KEY_LINES);
                times = longArray(SessionExtras.KEY_TIMES);
                id = extra(SessionExtras.KEY_LYRICS_ID);
                index = intExtra(SessionExtras.KEY_INDEX);
            }
        }
        if ((lines == null || lines.length == 0) && !NowPlayingSettings.Lyrics.THIRD_PARTY.equals(source)
                && isYouTubeMusic()) {
            YouTubeLyrics.Result own = YouTubeLyrics.get(lyricsTitle, lyricsArtist, mediaId, duration, this::showLyrics);
            if (own != null && own.lines != null) {
                ownLyrics = own;
                lines = own.lines;
                times = own.times;
                synced = own.synced;
                id = "youtube:" + own.key;
                index = own.indexAt(Player.position(state));
            }
        }
        lyricsKnown(lines != null && lines.length > 0);
        if (lines == null || lines.length == 0) {
            lyricsId = null;
            setLyricsShown(false);
            return;
        }
        if (!Objects.equals(id, lyricsId) || synced != lyricsSynced) {
            lyricsId = id;
            lyricsSynced = synced;
            buildLyrics(lines, times, synced);
        }
        setLyricsShown(true);
        if (synced) light(index);
        showThirdLyric();
    }

    private boolean isYouTubeMusic() {
        String pkg = player.connectedPackage();
        return MusicApps.YOUTUBE_MUSIC.equals(MusicApps.of(pkg));
    }

    /** The small card's lyric: the line being sung (timed lyrics only), else nothing. */
    private void showThirdLyric() {
        if (thirdLyric == null) return;
        CharSequence line = null;
        if (lyricsSynced && lyricsScroll.getVisibility() == VISIBLE && !hidingLyrics
                && litLine >= 0 && litLine < lyricsList.getChildCount()) {
            line = ((TextView) lyricsList.getChildAt(litLine)).getText();
        }
        boolean show = line != null && line.toString().trim().length() > 0;
        if (show) thirdLyric.setText(line.toString().trim());
        int v = show ? VISIBLE : INVISIBLE;
        if (sideOn) v = GONE;
        if (thirdLyric.getVisibility() != v) thirdLyric.setVisibility(v);
        showSideLyric();
    }

    /** Beside the title: the line being sung and the next one, dimmed, as on the larger card. */
    private void showSideLyric() {
        boolean has = sideOn && lyricsSynced && lyricsScroll.getVisibility() == VISIBLE && !hidingLyrics;
        if (has) {
            String now = lyricAt(litLine), next = lyricAt(litLine + 1);
            android.text.SpannableStringBuilder both = new android.text.SpannableStringBuilder(now);
            if (now.length() > 0) both.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, now.length(), 0);
            if (next.length() > 0) {
                if (now.length() > 0) both.append('\n');
                int at = both.length();
                both.append(next);
                both.setSpan(new android.text.style.ForegroundColorSpan(LYRIC_DIM), at, both.length(), 0);
            }
            if (!both.toString().contentEquals(sideLyric.getText())) sideLyric.setText(both);
        }
        int v = has ? VISIBLE : GONE;
        if (sideLyric.getVisibility() != v) sideLyric.setVisibility(v);
    }

    private String lyricAt(int i) {
        return i < 0 || i >= lyricsList.getChildCount() ? "" : ((TextView) lyricsList.getChildAt(i)).getText().toString().trim();
    }

    /**
     * Portrait's small card where it is wide: its lyrics beside the title, as on the larger one, not squeezed in between the title
     * and the buttons (owner, 2026-12-27). Its height stays the same.
     */
    private void applySideLyric(boolean on) {
        if (sideLyric == null || on == sideOn) return;
        sideOn = on;
        LinearLayout.LayoutParams top = (LinearLayout.LayoutParams) thirdTop.getLayoutParams();
        top.height = on ? 0 : LinearLayout.LayoutParams.WRAP_CONTENT;
        top.weight = on ? 1f : 0f;
        thirdTop.setLayoutParams(top);
        showThirdLyric();
    }

    /** Lyrics on the card: the patch option, the card's lyrics button, and room for them on this screen. */
    private boolean lyricsWanted() {
        return lyricsOn && !lyricsHidden;   // at two thirds too (owner, 2026-12-21)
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
        lyricsButton.setContentDescription(t(lyricsHidden ? "Show lyrics" : "Hide lyrics"));
    }

    /**
     * Lyrics on or off (Material 3 Expressive): on, the room opens (the cover shrinks to make it, everything else springs
     * to its place) and the lyrics rise and fade in; off, they fade out quickly, then the room closes the same way.
     */
    private void setLyricsShown(boolean shown) {
        if (!shown && thirdLyric != null) {
            thirdLyric.setVisibility(sideOn ? GONE : INVISIBLE);
            sideLyric.setVisibility(GONE);
        }
        boolean visible = lyricsScroll.getVisibility() == VISIBLE;
        boolean showing = visible && !hidingLyrics;
        if (shown == showing) return;
        if (shown && !visible) atLineWhenShown();
        if (!animatable()) {
            hidingLyrics = false;
            lyricsReveal.snapTo(shown ? 1f : 0f);
            lyricsScroll.setVisibility(shown ? VISIBLE : GONE);
            applySpace();
            return;
        }
        if (shown) {
            hidingLyrics = false;
            if (!visible) {
                lyricsReveal.snapTo(0f);
                flip(() -> {
                    lyricsScroll.setVisibility(VISIBLE);
                    applySpace();
                });
            }
            lyricsReveal.animateTo(1f, Spring.SPATIAL_DEFAULT);
        } else {
            hidingLyrics = true;
            lyricsReveal.animateTo(0f, Spring.EFFECTS_FAST);
        }
    }

    /** The room above the title: free space in the first layout (the picture shows there), none with the cover. */
    private void applySpace() {
        // Without lyrics the free room keeps the seek bar and buttons at the bottom.
        int space = wideLook || lyricsScroll.getVisibility() == VISIBLE ? GONE : VISIBLE;
        if (lyricsSpace.getVisibility() != space) lyricsSpace.setVisibility(space);
    }

    private boolean hidingLyrics;
    private float revealV = 1f, lyricsFlipY;
    private final Spring lyricsReveal = new Spring(Spring.SPATIAL_DEFAULT, 0.002f, this::revealFrame);

    private void revealFrame(float v) {
        revealV = v;
        lyricsScroll.setAlpha(clamp(v));
        applyLyricsTransform();
        if (hidingLyrics && !lyricsReveal.running() && v <= 0.01f) {
            hidingLyrics = false;
            flip(() -> {
                lyricsScroll.setVisibility(GONE);
                applySpace();
            });
        }
    }

    /**
     * The lyrics turned back on open at the line being sung, before they are drawn: hidden, they stopped where they were,
     * and scrolling from there showed earlier lines fading in and then moving away.
     */
    private void atLineWhenShown() {
        final ViewTreeObserver observer = lyricsScroll.getViewTreeObserver();
        observer.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (lyricsScroll.getViewTreeObserver().isAlive()) {
                    lyricsScroll.getViewTreeObserver().removeOnPreDrawListener(this);
                }
                scrolledAt = 0;
                keepLine();
                lyricsScroll.smoothScrollBy(0, 0);   // stops a scroll toward the line started meanwhile
                return true;
            }
        });
    }

    private void applyLyricsTransform() {
        lyricsScroll.setTranslationY(lyricsFlipY + dp(16) * (1f - revealV));
    }

    // Moves inside the large card (lyrics on or off, the layout changing) spring from where things were to where they
    // are now (Material 3 Expressive spatial spring): the cover and texts are laid out at their new places at once and
    // drawn moved back to the old ones, then spring there.

    private final Spring flipSpring = new Spring(Spring.SPATIAL_DEFAULT, 0.002f, this::flipFrame);
    private View[] flipViews = new View[0];
    private float[] flipDx = new float[0], flipDy = new float[0], flipS = new float[0];
    private float coverFlipX, coverFlipY, coverFlipScale = 1f;

    private boolean animatable() {
        return !morphing && !closed && !shownThird && isShown() && expandedCard.getWidth() > 0;
    }

    /** Runs [change] (a layout change in the large card) and springs what moved from its old place to its new one. */
    private void flip(Runnable change) {
        if (!animatable()) {
            change.run();
            return;
        }
        final View[] views = {coverSquare, lyricsScroll, title, artist};
        final float[][] before = new float[views.length][];
        for (int i = 0; i < views.length; i++) before[i] = shownBox(views[i]);
        change.run();
        final ViewTreeObserver observer = expandedCard.getViewTreeObserver();
        observer.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (expandedCard.getViewTreeObserver().isAlive()) expandedCard.getViewTreeObserver().removeOnPreDrawListener(this);
                flipViews = views;
                flipDx = new float[views.length];
                flipDy = new float[views.length];
                flipS = new float[views.length];
                for (int i = 0; i < views.length; i++) {
                    float[] after = layoutBox(views[i]);
                    flipS[i] = 1f;
                    if (before[i] == null || after == null) continue;
                    flipDx[i] = before[i][0] - after[0];
                    flipDy[i] = before[i][1] - after[1];
                    if (views[i] == coverSquare && after[2] > 0) flipS[i] = before[i][2] / after[2];
                }
                flipSpring.snapTo(0f);
                flipSpring.animateTo(1f);
                return true;
            }
        });
    }

    /** [v]'s place in the large card as laid out (x, y, width), or null when it isn't shown. */
    private float[] layoutBox(View v) {
        if (v.getVisibility() != VISIBLE || v.getWidth() == 0 || !(expandedCard instanceof ViewGroup)) return null;
        Rect r = new Rect(0, 0, v.getWidth(), v.getHeight());
        ((ViewGroup) expandedCard).offsetDescendantRectToMyCoords(v, r);
        return new float[]{r.left, r.top, r.width()};
    }

    /** Where [v] is drawn now (its place moved by a running spring), or null. */
    private float[] shownBox(View v) {
        float[] box = layoutBox(v);
        if (box == null) return null;
        if (v == coverSquare) {
            box[0] += v.getTranslationX();
            box[1] += v.getTranslationY();
            box[2] *= v.getScaleX();
        } else {
            box[0] += v.getTranslationX();
            box[1] += v == lyricsScroll ? lyricsFlipY : v.getTranslationY();
        }
        return box;
    }

    private void flipFrame(float v) {
        float k = 1f - v;
        for (int i = 0; i < flipViews.length; i++) {
            View view = flipViews[i];
            if (view == coverSquare) {
                coverFlipX = flipDx[i] * k;
                coverFlipY = flipDy[i] * k;
                coverFlipScale = lerp(flipS[i], 1f, v);
                applyCoverTransform();
            } else if (view == lyricsScroll) {
                lyricsFlipY = flipDy[i] * k;
                applyLyricsTransform();
            } else {
                view.setTranslationX(flipDx[i] * k);
                view.setTranslationY(flipDy[i] * k);
            }
        }
    }


    /**
     * The cover's scale and place. Changing layout it is a container transform (Material 3 Expressive): at
     * [layoutV] 1 the cover is in its place; toward 0 it grows, centred, until it covers the whole card the way the
     * picture behind the card does (the same crop), its corners turning into the card's, so it becomes that picture.
     * Meanwhile a copy of it in the card itself ({@link #coverGhost}) draws it, so nothing inside the card has to stop
     * clipping. In its place, its move when lyrics go on or off (the flip) applies.
     */
    private void applyCoverTransform() {
        int side = coverSquare.getWidth();
        float v = layoutV;
        boolean growing = side > 0 && getWidth() > 0 && v < 0.999f && coverBox.getVisibility() == VISIBLE;
        if (growing) {
            Rect place = new Rect(0, 0, side, side);
            offsetDescendantRectToMyCoords(coverSquare, place);
            float full = Math.max(getWidth(), getHeight()) / (float) side;   // covers the card
            float s = lerp(full, 1f, v);
            LayoutParams lp = (LayoutParams) coverGhost.getLayoutParams();
            if (lp.width != side || lp.height != side) {
                lp.width = side;
                lp.height = side;
                coverGhost.setLayoutParams(lp);
            }
            coverGhost.setScaleX(s);
            coverGhost.setScaleY(s);
            coverGhost.setTranslationX(lerp((getWidth() - side * full) / 2f, place.left, v));
            coverGhost.setTranslationY(lerp((getHeight() - side * full) / 2f, place.top, v));
            float radius = lerp(dp(CORNER_DP), dp(COVER_CORNER_DP) * s, clamp(v)) / s;   // the card's corners, as drawn
            if (Math.abs(radius - ghostRadius) > 0.5f) {
                ghostRadius = radius;
                coverGhost.invalidateOutline();
            }
            coverGhost.setAlpha(clamp(v / 0.3f));   // fades only once it covers the card: the picture behind takes over
            if (coverGhost.getVisibility() != VISIBLE) coverGhost.setVisibility(VISIBLE);
            coverSquare.setAlpha(0f);
        } else {
            if (coverGhost.getVisibility() != GONE) coverGhost.setVisibility(GONE);
            coverSquare.setAlpha(v >= 0.999f ? 1f : 0f);
        }
        coverSquare.setPivotX(0f);
        coverSquare.setPivotY(0f);
        coverSquare.setScaleX(coverFlipScale);
        coverSquare.setScaleY(coverFlipScale);
        coverSquare.setTranslationX(coverFlipX);
        coverSquare.setTranslationY(coverFlipY);
    }


    private void buildLyrics(String[] lines, long[] times, boolean synced) {
        lyricsList.removeAllViews();
        litLine = -1;
        scrolledAt = 0;
        for (int i = 0; i < lines.length; i++) {
            // Long lines wrap, nothing is cut off.
            TextView t = lyricsText(TextUtils.isEmpty(lines[i]) ? "♪" : lines[i], lyricsSp);
            t.setTextColor(synced ? LYRIC_DIM : TEXT_DIM);
            lyricsList.addView(t, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
        }
        padLyrics();
        lyricsScroll.scrollTo(0, 0);
    }

    // The lyrics show in a box of three lines (two with the cover), the line being sung at its top in bold and the
    // lines to come under it, dimmer and fading at the bottom. A line that wraps takes two of the box's lines.

    /** The lyrics' text size: 20 sp, 18 sp with the cover. */
    private float lyricsSp = 20f;
    /** The fade at the bottom of the lyrics box. */
    private static final int FADE_DP = 20;
    private final android.util.SparseIntArray lineHeights = new android.util.SparseIntArray();

    /** One line of lyrics at [sp], with its padding (px). */
    private int lyricsLine(float sp) {
        int key = Math.round(sp * 10);
        int known = lineHeights.get(key, -1);
        if (known > 0) return known;
        TextView t = lyricsText("Ag", sp);
        t.measure(MeasureSpec.makeMeasureSpec(dp(300), MeasureSpec.AT_MOST),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        lineHeights.put(key, t.getMeasuredHeight());
        return t.getMeasuredHeight();
    }

    private int lyricsLines() {
        return lean ? 1 : coverLayout ? 2 : 3;
    }

    /**
     * The large card on a short room (owner, 2026-12-20: at 240 dpi both cards stayed small): one line of lyrics, and in
     * the cover layout a smaller cover, instead of turning small. Set by {@link #largeHeight}.
     */
    private boolean lean;
    /** A cover this small still shows the picture; the large card's least height counts it in the cover layout. */
    private static final int LEAN_COVER_DP = 56;

    /** The lyrics' text size: the same in both layouts, so switching never rewraps them. */
    private float lyricsSize() {
        return 20f;
    }

    /** The lyrics box's height: its lines at its text size. */
    private int lyricsBoxHeight() {
        return lyricsLines() * lyricsLine(lyricsSize());
    }

    /** Sizes the lyrics box and its text for the layout. */
    private void lyricsBox() {
        float sp = lyricsSize();
        if (sp != lyricsSp) {
            lyricsSp = sp;
            for (int i = 0; i < lyricsList.getChildCount(); i++) {
                ((TextView) lyricsList.getChildAt(i)).setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            }
        }
        // Its height: all the room between the header and the seek bar (its weight), since 2026-12-21. Beside the title: whole lines.
        if (wideLook && portrait() && lyricsScroll.getLayoutParams().height != wideLyrics()) {
            lyricsScroll.getLayoutParams().height = wideLyrics();
            lyricsScroll.requestLayout();
        }
    }

    private TextView lyricsText(String text, float sp) {
        TextView t = new TextView(getContext());
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTypeface(fontWeight(MEDIUM));
        t.setLineSpacing(0, 1.1f);
        t.setText(text);
        t.setPadding(0, dp(5), 0, dp(5));
        return t;
    }

    /** Timed lyrics get room below, so the last line can be at the top of the box too. */
    private void padLyrics() {
        int pad = lyricsSynced ? lyricsScroll.getHeight() : 0;
        if (lyricsList.getPaddingBottom() != pad) lyricsList.setPadding(0, 0, 0, pad);
    }

    /** Lights the line being sung (bright and bold) and scrolls it to the top of the box. */
    private void light(int index) {
        if (index == litLine) return;
        if (litLine >= 0 && litLine < lyricsList.getChildCount()) {
            TextView old = (TextView) lyricsList.getChildAt(litLine);
            old.setTextColor(LYRIC_DIM);
            old.setTypeface(fontWeight(MEDIUM));
        }
        litLine = index;
        if (index >= 0 && index < lyricsList.getChildCount()) {
            TextView now = (TextView) lyricsList.getChildAt(index);
            now.setTextColor(TEXT);
            now.setTypeface(fontWeight(BOLD));
        }
        showThirdLyric();
        if (!touchingLyrics) {   // a new line ends reading by hand
            scrolledAt = 0;
            main.removeCallbacks(backToLine);
        }
        lyricsScroll.post(() -> follow(true));
    }

    /** Scrolls the line being sung to the top at once, even while reading by hand was a moment ago. */
    private void keepLine() {
        if (litLine < 0 || litLine >= lyricsList.getChildCount() || lyricsScroll.getHeight() == 0) return;
        int y = lyricsList.getChildAt(litLine).getTop();
        if (lyricsScroll.getScrollY() != y) lyricsScroll.scrollTo(0, Math.max(0, y));
    }

    private void follow(boolean smooth) {
        if (SystemClock.uptimeMillis() - scrolledAt < READ_MS - 50) return;   // the user is reading by hand
        if (lyricsScroll.getHeight() == 0) return;
        int y = 0;
        if (litLine >= 0 && litLine < lyricsList.getChildCount()) {
            y = lyricsList.getChildAt(litLine).getTop();   // the line being sung at the top, the next ones under it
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

    /** Keeps split-view top/bottom order in sync with the Cards order in BYD Settings. */
    private void syncCarOnTopFromOrder() {
        List<String> order = NowPlayingSettings.LiveApps.order(preferences);
        int carAt = order.indexOf(CarInfo.KEY);
        if (carAt < 0) return;
        int musicAt = order.size();
        for (int i = 0; i < order.size(); i++) {
            String id = order.get(i);
            if (!CarInfo.KEY.equals(id) && NowPlayingSettings.LiveApps.musicOn(preferences)) {
                musicAt = Math.min(musicAt, i);
            }
        }
        boolean wantTop = carAt < musicAt;
        if (wantTop != carOnTop) {
            carOnTop = wantTop;
            preferences.edit().putBoolean(SPLIT_CAR_TOP_KEY, carOnTop).apply();
            requestLayout();
            invalidate();
        }
    }

    /** A tap: the next enabled size (1/3 -> 2/3 -> 3/3 -> 1/3). */
    private void nextStyle() {
        if (!NowPlayingSettings.TapResize.on(preferences)) return;   // Settings → Tap to change size: off
        if (bareHere()) return;
        if (portrait()) {   // portrait has two sizes, and keeps its own choice: landscape's stays as it is
            int to = isThird() ? TWO_THIRDS : THIRD;
            if (!uprightOn[to]) return;
            morph(() -> {
                uprightSize = to;
                preferences.edit().putInt(UPRIGHT_SIZE_KEY, to).apply();
            });
            return;
        }
        boolean[] on = enabledStyles();
        if (!car) {
            on[TWO_THIRDS] = on[TWO_THIRDS] || on[FULL];
            on[FULL] = false;
            int next = NowPlayingSettings.Styles.next(sizeHere(), on);
            if (next != size) setSize(next);
            return;
        }
        int next = NowPlayingSettings.Styles.next(size, on);
        if (next != size) setSize(next);
    }

    private void setStyle(int to) {
        setSize(to);
    }

    private void setSize(int to) {
        morph(() -> {
            size = to;
            style = to;
            preferences.edit().putInt(SIZE_KEY, size)
                    .putString("style", NowPlayingSettings.Styles.name(style)).apply();
        });
    }

    /** Closed with its X, or opened with a tap on the round button. */
    private void setClosed(boolean close) {
        if (closed == close) return;
        if (!close && inSplitScreen()) return;   // split screen: the card stays closed
        morph(() -> {
            closed = close;
            forcedClosed = false;
            insist = false;
            View parent = (View) getParent();
            if (!close && parent != null && parent.getWidth() > 0) {
                // Opened where not even the small card fits: it opens on the other side for now.
                insist = !portrait() && room(parent, nearSide) < thirdContentHeight();
                forcedThird = wantedFit(parent) == FIT_THIRD;
            }
            preferences.edit().putBoolean("closed", closed).apply();
        });
    }

    private View shownContent() {
        return closed ? closedView : car ? carView : shownThird ? thirdCard : expandedCard;
    }

    private boolean morphSplit;
    /** Both cards stay, only their place changes: they don't fade. */
    private boolean morphStays;
    private float morphT;
    private int morphOpenW, morphOpenH;
    private final RectF morphMusicRect = new RectF(), morphCarRect = new RectF();

    private void morph(Runnable change) {
        boolean shown = getVisibility() == VISIBLE && isAttachedToWindow() && getWidth() > 0 && getParent() != null;
        boolean beforeSplit = splitOn();
        RectF from = morphing ? new RectF(morphNow) : new RectF(getTranslationX(), getTranslationY(),
                getTranslationX() + getWidth(), getTranslationY() + getHeight());
        if (!morphing && closed) {   // from the bar itself, not its touch area
            RectF bar = barRect(getWidth(), getHeight());
            bar.offset(getTranslationX(), getTranslationY());
            from = bar;
        }
        float fromRadius = morphing ? radiusNow : restRadius(getWidth(), getHeight());
        float fromElevation = getElevation();
        View before = morphing ? content : shownContent();
        if (morphing && oldContent != null && oldContent != before) resetContent(oldContent, GONE);
        change.run();
        applyTwoThirdsLook();
        sizeExpanded();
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
        if (fx < 0) fx = 1f;
        float tx = b[0] + clamp(fx) * (b[1] - b[0]), ty = placeY(b);
        posX.stop();
        posY.stop();
        morphFrom.set(from);
        morphTo.set(tx, ty, tx + w, ty + h);
        if (closed) {   // to the bar itself
            RectF bar = barRect(w, h);
            morphTo.set(tx + bar.left, ty + bar.top, tx + bar.right, ty + bar.bottom);
        }
        radiusFrom = fromRadius;
        radiusTo = restRadius(w, h);
        elevationFrom = fromElevation;
        elevationTo = restElevation();
        // The box: both shapes fit in it all the way through.
        RectF union = new RectF(morphFrom);
        union.union(morphTo);
        morphBox.set((int) Math.floor(union.left), (int) Math.floor(union.top), (int) Math.ceil(union.right),
                (int) Math.ceil(union.bottom));

        boolean afterSplit = splitOn();
        morphSplit = (beforeSplit || afterSplit) && carView != null;
        shownThird = isThird();
        thirdLookChanged(true);
        content = shownContent();
        oldContent = before != content ? before : null;
        if (morphSplit) {
            RectF openRect = closed ? morphFrom : morphTo;
            morphOpenW = Math.max(1, Math.round(openRect.width()));
            morphOpenH = Math.max(1, Math.round(openRect.height()));
            splitRegions(morphOpenH);
            morphStays = beforeSplit && afterSplit && portrait();
            View musicView = splitMusicThird ? thirdCard : expandedCard;
            View otherMusic = splitMusicThird ? expandedCard : thirdCard;
            otherMusic.setVisibility(GONE);
            musicView.setVisibility(VISIBLE);
            carView.setVisibility(VISIBLE);
            closedView.setVisibility(closed || oldContent == closedView ? VISIBLE : GONE);
            art0.setVisibility(VISIBLE);
            scrim0.setVisibility(VISIBLE);
        } else {
            for (View v : contents()) {
                v.setVisibility(v == content || v == oldContent ? VISIBLE : GONE);
            }
            boolean hideMusicBg = car || splitOn();
            art0.setVisibility(hideMusicBg ? GONE : VISIBLE);
            scrim0.setVisibility(hideMusicBg ? GONE : VISIBLE);
        }
        carActive();
        ViewGroup.LayoutParams p = getLayoutParams();
        p.width = morphBox.width();
        p.height = morphBox.height();
        setLayoutParams(p);
        setTranslationX(morphBox.left);
        setTranslationY(morphBox.top);

        appDots.hideNow();
        morphing = false;   // the one before is over: its last frame would put the card at rest in the middle of this one
        morphSpring.snapTo(0f);
        morphing = true;
        morphT = 0f;
        setElevation(0f);   // avoid RenderThread shadow lag over the union morphBox
        applyBackground();
        // Closing slides the card into its bar at the screen's edge without overshooting (it would hit the edge and
        // bounce back); opening and size changes keep the expressive bounce.
        morphSpring.animateTo(1f, closed ? DOCK_SPRING : Spring.SPATIAL_DEFAULT);
        morphFrame(0f);
    }

    /** One frame of the transform: [t] runs 0 to 1 (a little past 1 as the spring settles). */
    private void morphFrame(float t) {
        if (!morphing) return;
        morphT = t;
        morphNow.set(lerp(morphFrom.left, morphTo.left, t), lerp(morphFrom.top, morphTo.top, t),
                lerp(morphFrom.right, morphTo.right, t), lerp(morphFrom.bottom, morphTo.bottom, t));
        radiusNow = lerp(radiusFrom, radiusTo, clamp(t));
        invalidateOutline();
        if (morphSplit) {
            boolean closing = content == closedView;
            float openA = closing ? (1f - smoothStep(0f, 0.42f, t)) : morphStays ? 1f : smoothStep(0.14f, 0.66f, t);
            float tabA = closing ? smoothStep(0.18f, 0.68f, t) : (1f - smoothStep(0f, 0.35f, t));
            float left = morphNow.left - morphBox.left;
            float top = morphNow.top - morphBox.top;
            float sx = morphNow.width() / Math.max(1f, morphOpenW);
            float sy = morphNow.height() / Math.max(1f, morphOpenH);
            // Each card's rounded region smoothly interpolates between the closed tab and its real split slot.
            boolean upright = portrait();
            float musicL = upright ? left + musicLeft * sx : left, carL = upright ? left + carLeft * sx : left;
            morphMusicRect.set(
                    musicL,
                    top + musicTop * sy,
                    musicL + (upright ? musicW : morphOpenW) * sx,
                    top + (musicTop + musicH) * sy);
            morphCarRect.set(
                    carL,
                    top + carTop * sy,
                    carL + (upright ? carW : morphOpenW) * sx,
                    top + (carTop + carH) * sy);
            float r = Math.max(0f, radiusNow);
            musicClip.reset();
            musicClip.addRoundRect(morphMusicRect, r, r, Path.Direction.CW);
            carClip.reset();
            carClip.addRoundRect(morphCarRect, r, r, Path.Direction.CW);
            // Position each card at its real slot (top or bottom), never pinned to the union bottom.
            float scale = 0.94f + 0.06f * openA;
            View musicView = splitMusicThird ? thirdCard : expandedCard;
            for (View v : new View[]{musicView, art0, scrim0}) {
                v.setPivotX(v.getWidth() / 2f);
                v.setPivotY(v.getHeight() / 2f);
                v.setScaleX(v == musicView ? scale : 1f);
                v.setScaleY(v == musicView ? scale : 1f);
                v.setTranslationX(upright ? musicL - musicLeft : left);
                v.setTranslationY(morphMusicRect.top - musicTop);
                v.setAlpha(v == art0 ? openA * artShown() : openA);
            }
            if (carView != null) {
                carView.setPivotX(carView.getWidth() / 2f);
                carView.setPivotY(carView.getHeight() / 2f);
                carView.setScaleX(scale);
                carView.setScaleY(scale);
                carView.setTranslationX(upright ? carL - carLeft : left);
                carView.setTranslationY(morphCarRect.top - carTop);
                carView.setAlpha(openA);
            }
            if (closed || oldContent == closedView) closedView.setAlpha(tabA);
            invalidate();
            if (!morphSpring.running()) finishMorph();
            return;
        }
        // Smooth Material 3 Expressive overlapping fade-through with subtle scale so elements glide instead of vanishing.
        float out = 1f - smoothStep(0f, 0.40f, t);
        float in = oldContent == null && content != closedView ? 1f : smoothStep(0.16f, 0.68f, t);
        ride(oldContent, out, 0.96f + 0.04f * out);
        ride(content, in, 0.95f + 0.05f * in);
        if (car || splitOn()) {
            if (carView != null) {
                if (car) followShape(carView);
                carView.setAlpha(content == closedView ? out : oldContent == closedView ? in : 1f);
            }
        }
        // The picture and its scrim follow the shape only for a single music card (never across split view).
        if (!car && !splitOn()) {
            followShape(art0);
            followShape(scrim0);
            float art = content == closedView ? out : oldContent == closedView ? in : 1f;
            art0.setAlpha(art * artShown());
            scrim0.setAlpha(art);
        }
        if (!morphSpring.running()) finishMorph();
    }

    /** Keeps [v] on the moving shape with smooth alpha and subtle scale. */
    private void ride(View v, float alpha, float scale) {
        if (v == null) return;
        v.setAlpha(alpha);
        if (v != closedView) {
            v.setPivotX(v.getWidth() / 2f);
            v.setPivotY(v.getHeight());
            v.setScaleX(scale);
            v.setScaleY(scale);
            v.setTranslationX(morphNow.left - morphBox.left);
            v.setTranslationY(morphNow.bottom - morphBox.bottom);
        }
    }

    /** Cubic smoothstep easing from 0 to 1 between [edge0] and [edge1]. */
    private static float smoothStep(float edge0, float edge1, float x) {
        float t = clamp((x - edge0) / Math.max(0.0001f, edge1 - edge0));
        return t * t * (3f - 2f * t);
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
        if (closedContent != null) closedContent.post(this::showClosedContent);
        fillCard(art0);
        fillCard(scrim0);
        if (carView != null) fillCard(carView);
        morphing = false;
        morphSplit = false;
        morphSpring.stop();
        resetContent(expandedCard, expandedCard.getVisibility());
        resetContent(thirdCard, thirdCard.getVisibility());
        if (carView != null) resetContent(carView, carView.getVisibility());
        if (oldContent != null) resetContent(oldContent, GONE);
        if (content != null) resetContent(content, VISIBLE);
        oldContent = null;
        art0.setTranslationX(0f);
        art0.setTranslationY(0f);
        art0.setScaleX(1f);
        art0.setScaleY(1f);
        art0.setAlpha(artShown());
        scrim0.setTranslationX(0f);
        scrim0.setTranslationY(0f);
        scrim0.setScaleX(1f);
        scrim0.setScaleY(1f);
        scrim0.setAlpha(1f);
        setElevation(restElevation() + dp(10) * Math.max(0f, liftV));
        applySize();
        applyBackground();
        updateDots(true);
        redrawAll(this);
    }

    /**
     * Has [v] and everything in it drawn again. The icons and the wave are drawn shapes (paths); the screen's renderer
     * can drop those (Maps going to the background, a size change) while the views keep their last drawing, and then
     * the buttons' icons and the wave are missing until something draws them again. Text and plain shapes are not
     * affected.
     */
    private static void redrawAll(View v) {
        v.invalidate();
        if (v instanceof ImageView) {
            android.graphics.drawable.Drawable d = ((ImageView) v).getDrawable();
            if (d != null) d.invalidateSelf();
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) redrawAll(g.getChildAt(i));
        }
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) redrawAll(this);   // back on screen: everything drawn anew
        carActive();
    }

    private float restRadius(int w, int h) {
        return closed ? dp(BAR_CORNER_DP) : Math.min(dp(CORNER_DP), Math.min(w, h) / 2f);
    }

    private float restElevation() {
        return closed ? closedElevation : dp(8);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    // Closed: a slim bar at the edge of Maps' screen, like a drag handle (Material 3 Expressive), on the side the card
    // was on, with space between it and the edge. Its touch area is much wider and taller than the bar.

    /** The bar: {@link #BAR_W} x {@link #BAR_H} dp, {@link #BAR_EDGE} dp from the screen's edge. Touch area in dp. */
    // A tab with the card's contents since 2026-12-21 (owner: the battery and fuel, or the cover, at a glance).
    private static final int BAR_W = 76, BAR_H = 88, BAR_CORNER_DP = 24, BAR_TOUCH_W = 108, BAR_TOUCH_H = 160;
    /** The closed bar's space from the screen's edge: the same as the open bar's from the card. */
    private static final int BAR_EDGE = PullBar.GAP_DP;
    /** The card (and so its bar) is at the right edge of Maps' screen. */
    private boolean edgeRight = true;

    /** The card's side changed (or is first known): the same padding all around. */
    private void sideChanged() {
        sideKnown = true;
        int pad = dp(PAD_DP), side = dp(SIDE_DP);
        if (lowLook) expandedCard.setPadding(side, dp(16), side, dp(12));
        else expandedCard.setPadding(side, pad, side, side);
        minExpandedW = -1;
    }

    /** The bar inside a closed card's touch area of [w] x [h]: at the side of the screen's edge. */
    private RectF barRect(int w, int h) {
        float bw = dp(BAR_W), bh = Math.min(h, dp(BAR_H));
        float left = edgeRight ? w - dp(BAR_EDGE) - bw : dp(BAR_EDGE);
        float top = (h - bh) / 2f;
        return new RectF(left, top, left + bw, top + bh);
    }

    /**
     * The closed tab is light by day and dark at night, as the car (owner, 2027-01-01: it was the other way round). The thin bar
     * beside the open card: near black by day, light grey at night, so it shows on the map. At most twice a second unless [now].
     */
    private void mapsLook(boolean now) {
        long time = SystemClock.uptimeMillis();
        if (!now && time - lookedAt < 500) return;
        lookedAt = time;
        boolean night = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        int tab = night ? TAB_DARK : TAB_LIGHT;
        boolean other = tab != closedColor;
        closedColor = tab;
        closedElevation = dp(2);
        pullBar.setColor(night ? 0xFFE3E3E3 : 0xFF1F1F1F);
        if (other) showClosedContent();   // its icons and figures in the other ink
        if (closed && !morphing) setElevation(restElevation() + dp(10) * Math.max(0f, liftV));
        applyBackground();
    }

    private int scrimBackground = Color.BLACK;

    /**
     * The card's own background: the song's colour while open; closed, the bar's colour.
     */
    private void applyBackground() {
        setBackgroundColor(closed && !morphing ? closedColor : (splitOn() || morphing) ? Color.TRANSPARENT
                : car ? carInfo.color() : scrimBackground);
    }

    /**
     * Closed, the bar is at the screen's edge, where Android's back gesture starts: the bar's whole touch area is kept
     * out of that gesture, so a pull on the bar opens the card instead of going back.
     */
    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (closedContent != null && closed) {
            RectF bar = barRect(right - left, bottom - top);
            closedContent.layout(Math.round(bar.left), Math.round(bar.top), Math.round(bar.right), Math.round(bar.bottom));
        }
        if (splitOn() && !morphing) {
            int w = right - left;
            // At their new sizes, where their regions are now (see moveSplit); the clips cut what is outside.
            boolean upright = portrait();
            int musicX = musicX(), music = musicX + (upright ? musicW : w), carX = carX();
            for (View v : new View[]{art0, scrim0}) v.layout(musicX, shownMusicTop, musicX + musicWide(w), shownMusicTop + shownMusicH);
            expandedCard.layout(musicX, shownMusicTop, music, shownMusicTop + musicH);
            thirdCard.layout(musicX, shownMusicTop, music, shownMusicTop + musicH);
            if (carView != null) carView.layout(carX, shownCarTop, carX + (upright ? carW : w), shownCarTop + carH);
            appDots.setTranslationY(shownMusicTop);
            appDots.setTranslationX(upright ? musicLeft + musicW - w : 0f);   // on the music card
        } else if (morphing && morphSplit) {
            boolean upright = portrait();
            int musicX = upright ? musicLeft : 0, music = musicX + (upright ? musicW : morphOpenW);
            int carX = upright ? carLeft : 0;
            for (View v : new View[]{art0, scrim0, expandedCard, thirdCard}) v.layout(musicX, musicTop, music, musicTop + musicH);
            if (carView != null) carView.layout(carX, carTop, carX + (upright ? carW : morphOpenW), carTop + carH);
            if (appDots.getTranslationY() != 0f) appDots.setTranslationY(0f);
        } else if (appDots.getTranslationY() != 0f) appDots.setTranslationY(0f);
        if (!splitOn() && appDots.getTranslationX() != 0f) appDots.setTranslationX(0f);
        if (!morphing && portrait()) {   // in the empty strip along the card's top, in its middle
            boolean both = splitOn();
            int x = both ? musicLeft : 0, w = both ? musicW : right - left;
            appDots.setTranslationX(x + (w - appDots.getWidth()) / 2f - appDots.getLeft());
            appDots.setTranslationY((both ? shownMusicTop : 0) + dp(1) - appDots.getTop());
        }
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            setSystemGestureExclusionRects(closed ? java.util.Collections.singletonList(
                    new Rect(0, 0, right - left, bottom - top)) : java.util.Collections.<Rect>emptyList());
        }
    }

    @Override
    protected void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (carInfo != null) {   // before its view hears of it
            carInfo.onConfigurationChanged();
            carLook();
        }
        post(() -> mapsLook(true));   // day / night
        portraitThirdH = 0;
        minExpandedW = -1;   // text size or density changed: measure the large card's contents again
        post(this::place);
    }

    private void applySize() {
        if (morphing) return;
        portraitLook = portrait();
        shownThird = isThird();
        applyTwoThirdsLook();
        thirdLookChanged(isAttachedToWindow() && !closed);
        expandedCard.setVisibility(!closed && !car && !shownThird ? VISIBLE : GONE);
        thirdCard.setVisibility(!closed && !car && shownThird ? VISIBLE : GONE);
        if (carView != null) carView.setVisibility(!closed && (car || splitOn()) ? VISIBLE : GONE);
        art0.setVisibility(closed || car ? GONE : VISIBLE);
        scrim0.setVisibility(closed || car ? GONE : VISIBLE);
        closedView.setVisibility(closed ? VISIBLE : GONE);
        for (View v : contents()) v.setAlpha(1f);
        if (carView != null && splitOn()) carView.setTranslationX(0f);
        applySplitLook();
        showSplitButtons();
        invalidateOutline();
        carActive();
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
    private boolean expandedFits() {
        int[] sc = screen();
        return sc == null || roomH(sc) >= minExpandedHeight();
    }

    /**
     * Small for now (the large style is chosen): where the card is there isn't room for the large card
     * (say navigation started there). Large again when there is room.
     */
    private boolean forcedThird;

    /**
     * Closed for now (it was open): Maps is in split screen, or not even the small card fits where it is (Maps'
     * navigation cards grew, or a search's results cover that side). Open again when there is room. Never saved: the
     * card's own closed state is.
     */
    private boolean forcedClosed;

    /**
     * Opened by hand while it doesn't fit on its side ({@link #nearSide}): it stays open, on the other side, until it
     * fits on its own side again.
     */
    private boolean insist;

    /** On the side of Maps' controls now. */
    private boolean near() {
        return nearSide && !insist;
    }

    private boolean isThird() {
        if (portrait()) return splitOn() || sizeHere() == THIRD || forcedThird;
        if (splitOn()) {
            splitRegions(fullHeight());
            return splitMusicThird;
        }
        return sizeHere() == THIRD || forcedThird || !expandedFits();
    }

    private int minExpandedW = -1, minExpandedH;
    private float minExpandedKey;

    /**
     * The large card's least height: all it shows - the icon row, title, artist, progress line, times and controls,
     * at this screen's text size - plus two lines of lyrics when lyrics are on. The large card is never shorter, so
     * nothing on it is ever cut off or squeezed; where there isn't that much room, the small card shows instead.
     */
    private int minExpandedHeight() {
        // The Car info page has its own least height: its parts that don't fit are scrolled to, so only its title and the
        // battery and fuel must. Measuring the music card here kept the car card small for good on a denser screen
        // (owner, 2026-12-20: Maps at 240 dpi).
        if (car) return (int) (dp(CAR_EXPANDED_DP) * Math.max(1f, getResources().getConfiguration().fontScale));
        if (expandedCard == null || lyricsScroll == null || lyricsSpace == null) return dp(290);
        return minExpandedHeight(openWidth());
    }

    /** The music card's, [w] wide (px). */
    private int minExpandedHeight(int w) {
        if (expandedCard == null || lyricsScroll == null || lyricsSpace == null) return dp(290);
        applyLowLook(portrait());
        // Measured again when the width or the screen's density or text size changes.
        float key = getResources().getDisplayMetrics().density * 100 + getResources().getConfiguration().fontScale;
        if (w == minExpandedW && key == minExpandedKey) return minExpandedH;
        minExpandedKey = key;
        int lyrics = lyricsScroll.getVisibility(), space = lyricsSpace.getVisibility();
        lyricsScroll.setVisibility(GONE);
        lyricsSpace.setVisibility(GONE);
        expandedCard.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        int h = expandedCard.getMeasuredHeight();
        lyricsScroll.setVisibility(lyrics);
        lyricsSpace.setVisibility(space);
        minExpandedW = w;
        // Lyrics (with a little fade above and below, and their margins) and, in the cover layout, the cover: the room
        // the roomier layout needs, so the card is as tall in every layout (changing layout never changes its height).
        int line = lyricsLine(lyricsSize());
        // The header (cover, title, artist) is measured above; the lyrics take the room left: three lines to be roomy,
        // one at the least (owner, 2026-12-21: the new look).
        fullExpandedH = h + (lyricsOn ? 3 * line + dp(16) : 0);
        minExpandedH = h + (lyricsOn ? line + dp(16) : 0);
        return minExpandedH;
    }

    private int fullExpandedH;

    /** The large card's height with all its lyrics lines and a full cover. */
    private int fullExpandedHeight() {
        if (car) return minExpandedHeight();
        minExpandedHeight();
        return Math.max(fullExpandedH, minExpandedH);
    }

    /** The small Car info page's height, at the usual text size; the large one's least height. */
    private static final int CAR_THIRD_DP = 204, CAR_EXPANDED_DP = 250;

    /** The small card's height at the open width. */
    private int thirdContentHeight() {
        if (car) return (int) (dp(CAR_THIRD_DP) * Math.max(1f, getResources().getConfiguration().fontScale));
        applyLowLook(portrait());
        boolean side = sideOn;
        applySideLyric(false);   // the same height with the lyrics beside the title
        int min = thirdCard.getMinimumHeight();
        if (min != 0) thirdCard.setMinimumHeight(0);   // its rows' own height, not the third it is given
        thirdCard.measure(MeasureSpec.makeMeasureSpec(portrait() ? dp(PAIR_MIN_DP) : openWidth(), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        int h = thirdCard.getMeasuredHeight();
        if (min != 0) thirdCard.setMinimumHeight(min);
        applySideLyric(side);
        return h;
    }

    /**
     * The width the card is heading to, big or small: 400 dp, or 55% of a wide screen if that is less (not under
     * 320 dp); a narrow screen (under 600 dp, like a phone upright) gets all its width. Closed: Maps' button size.
     */
    private int targetWidth() {
        return closed ? dp(BAR_TOUCH_W) : openWidth();
    }

    /** The open card's width (big or small). */
    private int openWidth() {
        int[] sc = screen();
        if (sc == null) return dp(400);
        if (portrait()) return dock()[2];
        int room = roomW(sc);
        if (sc[0] < dp(600)) return Math.max(1, room);
        int want = Math.min(dp(400), Math.max(dp(320), (int) (sc[0] * 0.55f)));
        return Math.max(1, Math.min(want, room));
    }

    /** Large: see {@link #largeHeight}. Small: as tall as its rows. */
    private int targetHeight() {
        if (closed) return dp(BAR_TOUCH_H);
        if (portrait()) return portraitHeight();
        if (splitOn()) return fullHeight();
        if (isThird()) return thirdHeight();
        if (sizeHere() == TWO_THIRDS) return twoThirdsCard(fullHeight());
        return fullHeight();
    }

    /**
     * The large card: as tall as Maps' screen allows (its height without the edge spaces), like Google's own media
     * card; never under what it shows ({@link #minBigHeight}: where that doesn't fit, the small card shows). With
     * "Move the map aside" off Maps' Google logo stays where it is, so a card over it stops above it.
     */
    private int fullHeight() {
        int[] sc = screen();
        if (sc == null) return Math.max(dp(FULL_MIN_DP), minExpandedHeight());
        if (portrait()) return portraitHeight();
        int want = roomH(sc);
        View parent = (View) getParent();
        if (parent != null && parent.getWidth() > 0) {
            // Only the free height on its side: a panel of Maps' there (say the trip card while navigating) shortens
            // the card instead of turning it small, while what it shows still fits.
            float free = room(parent, near());
            if (free > 0) want = Math.min(want, (int) free);
        }
        if (parent != null && !MapCentre.enabled(preferences)) {
            Rect logo = logoRect(parent);
            int w = openWidth();
            float x = edgeRight ? parent.getWidth() - w - dp(EDGE_DP) : dp(EDGE_DP);
            if (logo != null && logo.left < x + w && logo.right > x) {
                want = Math.min(want, logo.top - buttonGap() - dp(EDGE_DP));
            }
        }
        if (splitOn()) return Math.max(1, Math.max(want, Math.min(splitMin(), roomH(sc))));
        int h = Math.max(1, Math.max(want, Math.min(minExpandedHeight(), roomH(sc))));
        boolean l = !car && h < fullExpandedHeight();
        if (l != lean) {
            lean = l;
            post(() -> { if (lyricsScroll != null) lyricsBox(); });
        }
        return h;
    }

    /** The card's width at rest. */
    int width() {
        return targetWidth();
    }

    /** The card's height at rest; small: as tall as its rows. */
    int height() {
        return targetHeight();   // a third, two thirds or the full height: never its contents' own
    }

    // Portrait (owner, 2026-12-26: "our live cards look horrible on portrait"). With the screen upright the cards lie at the
    // bottom of the map, only as tall as what they show, and the map moves up (MapCentre.mapBottom); at the side they were
    // stretched over the whole height. They have the whole width (owner, 2026-12-27; two cards too since 1.5.0), side by side and
    // both small when there are two: Maps' buttons there go above them (MapsLift). They never lie on anything of Maps' (BottomDock, MapCentre.taken): they go beside it, else above it, else
    // they turn small, else they close to their tab. Everything here is only asked while portrait() says so.

    /** The least width of Maps' screen for it, and height; two cards side by side need PAIR_MIN_DP each. */
    private static final int PORTRAIT_W_DP = 640, PORTRAIT_H_DP = 800, PAIR_MIN_DP = 290, WIDE_MIN_DP = 520;
    /** One card's larger size, at the usual text size. */
    private static final int MEDIUM_DP = 220;
    /** Portrait has only 1/3 and 2/3 (owner, 2026-12-27: 2/3 is the highest there); its own choice, kept. */
    private static final String UPRIGHT_SIZE_KEY = "portrait_size";
    private int uprightSize = TWO_THIRDS;
    /** Which of the two are on in the settings; 3/3 on counts as 2/3 here. */
    private final boolean[] uprightOn = {true, true};

    private void uprightSizes() {
        boolean[] on = enabledStyles();
        uprightOn[THIRD] = on[THIRD];
        uprightOn[TWO_THIRDS] = on[TWO_THIRDS] || on[FULL];
    }

    /** One card's size, in portrait or landscape. */
    private int sizeHere() {
        if (bareHere()) return THIRD;
        if (!portrait()) return !car && size == FULL ? TWO_THIRDS : size;
        return uprightOn[uprightSize] ? uprightSize : uprightSize == THIRD ? TWO_THIRDS : THIRD;
    }
    /** The small Car info page there (its battery and fuel in fewer lines), at the usual text size. */
    private static final int CAR_LOW_DP = 142;
    /** Between the cards and Maps' buttons and panels, and above the cards, where their bar is. */
    private static final int DOCK_GAP_DP = 16, BAR_ROOM_DP = 20, LIFT_GAP_DP = 24;
    /** The look the card was last put together for. */
    private boolean portraitLook;
    /** Two cards: side by side, else (no room) one above the other. */
    private boolean pairStacked;
    private int musicLeft, musicW, carLeft, carW, shownMusicLeft, shownMusicW, shownCarLeft, shownCarW;
    private final int[] splitFromX = new int[4];
    /** What of Maps' the cards keep off, as last seen and (once it stays so) as used. */
    private List<int[]> seenThere, takenThere = new java.util.ArrayList<>();
    private long lookedAround;
    /** When it changed the last times, and until when the cards stay put (see {@link #lookAround}). */
    private final long[] changedAt = new long[8];
    private int changes;
    private long calmUntil;
    private int portraitThirdH;

    /** The cards go to the bottom: an upright screen that is large enough, not shared with another app. */
    private boolean portrait() {
        int[] sc = screen();
        return sc != null && sc[1] > sc[0] * 1.15f && sc[0] >= dp(PORTRAIT_W_DP) && sc[1] >= dp(PORTRAIT_H_DP)
                && NowPlayingSettings.Portrait.on(preferences) && MapCentre.enabled(preferences) && !inSplitScreen();
    }

    /** The small cards' height: the taller of the music card's rows and Car info's. */
    private int portraitThird() {
        if (portraitThirdH <= 0) {
            applyLowLook(true);
            boolean onCar = car;
            car = false;
            int music = thirdContentHeight();
            car = onCar;
            thirdCard.requestLayout();   // measured narrower than it is shown
            portraitThirdH = Math.max(music, (int) (dp(CAR_LOW_DP) * Math.max(1f, getResources().getConfiguration().fontScale)));
        }
        return portraitThirdH;
    }

    private int portraitHeight() {
        if (splitOn()) return pairStacked ? 2 * portraitThird() + dp(SPLIT_GAP_DP) : portraitThird();
        return isThird() ? portraitThird() : portraitHeight(sizeHere());
    }

    private int portraitHeight(int size) {
        if (size == THIRD) return portraitThird();
        float text = Math.max(1f, getResources().getConfiguration().fontScale);
        int want = Math.round(dp(MEDIUM_DP) * text);
        if (!car && !splitOn()) {
            // Its width at the usual height, not openWidth(): that asks for this height again, without end (1.5.1-dev.3 crashed).
            int w = dockAt(want)[2];
            if (w < dp(WIDE_MIN_DP)) want = Math.max(want, minExpandedHeight(w) + (lyricsOn ? lyricsLine(lyricsSize()) : 0));   // two whole lines
        }
        return Math.min(want, Math.round(screen()[1] * 0.45f));
    }

    /** {left, top, width} for cards [height] tall and at least [least] dp wide, or null. */
    private int[] dockFor(int height, int least) {
        int[] sc = screen();
        return BottomDock.place(sc[0], sc[1], dp(EDGE_DP), dp(DOCK_GAP_DP), Math.round(sc[1] * 0.3f), height, dp(least),
                liftFits(height) ? stayThere : takenThere);
    }

    /** Whether both cards fit, side by side or else one above the other. */
    private boolean fitPair() {
        int pair = 2 * PAIR_MIN_DP + SPLIT_GAP_DP;
        boolean beside = dockFor(portraitThird(), pair) != null;
        if (splitWanted()) pairStacked = !beside;
        return beside || dockFor(2 * portraitThird() + dp(SPLIT_GAP_DP), PAIR_MIN_DP) != null;
    }

    /** {left, top, width} of the open cards now. With no room anywhere (they close in a moment): right at the bottom. */
    private int[] dock() {
        return dockAt(portraitHeight());
    }

    /** The same for cards [height] tall; never asks for their height itself (see {@link #portraitHeight(int)}). */
    private int[] dockAt(int height) {
        boolean both = splitOn();
        if (both) fitPair();
        int least = both ? pairStacked ? PAIR_MIN_DP : 2 * PAIR_MIN_DP + SPLIT_GAP_DP : isThird() || !car ? PAIR_MIN_DP : WIDE_MIN_DP;
        int[] at = dockFor(height, least);
        if (at != null) {
            if (!both && !car) {
                int w = Math.max(Math.min(at[2], dp(PAIR_MIN_DP)), at[2] / 2);
                return new int[]{at[0] + (at[2] - w) / 2, at[1], w};
            }
            return at;
        }
        int[] sc = screen();
        int w = Math.min(roomW(sc), dp(400));
        return new int[]{sc[0] - dp(EDGE_DP) - w, sc[1] - dp(EDGE_DP) - height, w};
    }

    /** See {@link #wantedFit}. */
    private int portraitFit() {
        if (splitWanted() ? fitPair() : dockFor(portraitHeight(sizeHere()), sizeHere() == THIRD || !car ? PAIR_MIN_DP : WIDE_MIN_DP) != null) return FIT_CHOSEN;
        return dockFor(portraitThird(), PAIR_MIN_DP) != null ? FIT_THIRD : FIT_CLOSED;
    }

    /** Looks at what of Maps' is on the screen; used once two looks agree (Maps' panels slide in and out). */
    private void lookAround(View parent) {
        boolean on = portrait();
        MapCentre.atBottom(on);
        if (!on) {
            seenThere = null;
            takenThere = new java.util.ArrayList<>();
            liftViews = new java.util.ArrayList<>();
            return;
        }
        long time = SystemClock.uptimeMillis();
        if (seenThere != null && time - lookedAround < 250) return;
        lookedAround = time;
        List<int[]> now = new java.util.ArrayList<>();
        for (Rect r : onParent(parent, MapCentre.taken(this))) now.add(new int[]{r.left, r.top, r.right, r.bottom});
        boolean first = seenThere == null, settled = BottomDock.same(now, seenThere);
        seenThere = now;
        boolean calm = time < calmUntil && BottomDock.within(now, takenThere);
        if ((first || settled) && !calm && !BottomDock.same(now, takenThere)) {
            // Something of Maps' that comes and goes all the time must not make the cards jump with it: for a while they keep
            // off every place it was seen at.
            long before = changedAt[changes % changedAt.length];
            changedAt[changes++ % changedAt.length] = time;
            if (before > 0 && time - before < 12_000) {
                calmUntil = time + 10_000;
                now = new java.util.ArrayList<>(now);
                for (int[] t : takenThere) if (!BottomDock.within(java.util.Collections.singletonList(t), now)) now.add(t);
            }
            takenThere = now;
            findLift(parent);
            fittedFor = -1;   // fit the cards again
        } else if (!settled) {
            main.removeCallbacks(fitAgain);
            main.postDelayed(fitAgain, 260);   // even if nothing on the screen draws
        }
    }

    // Maps' trip card (the arrival time) lies at the bottom of the screen: it goes above our cards (owner, 2026-12-27), and the
    // buttons over it with it (MapsLift). The buttons go up without a trip card too (the zoom buttons and the
    // Google logo left the cards only the room between them). Where that can't be, say the screen is too short, our cards go above it instead.

    /** What moves up, what stays, the highest top and the lowest bottom among what moves, and the highest it can go. */
    private List<View> liftViews = new java.util.ArrayList<>();
    private List<int[]> stayThere = new java.util.ArrayList<>();
    private int liftTop, liftBottom, liftLimit;
    /** One of Maps' panels is at the bottom; without one, only buttons are. */
    private boolean liftPanel;
    private float liftNow;
    private final Spring liftSpring = new Spring(Spring.SPATIAL_DEFAULT, 0.5f, v -> {
        liftNow = v;
        invalidate();
    });

    /** After {@link #takenThere} changed: whether one of Maps' panels is at the bottom, and what can move up. */
    private void findLift(View parent) {
        liftViews = new java.util.ArrayList<>();
        stayThere = new java.util.ArrayList<>();
        List<View> views = MapCentre.takenViews();
        int height = parent.getHeight(), part = Math.round(height * 0.4f);
        if (views.size() != takenThere.size()) return;
        boolean bottom = false;
        for (int i = 0; i < views.size(); i++) {
            int[] t = takenThere.get(i);
            // A list or search results where things would move: nothing does. One that stays above that is only in the way there:
            // Maps' search box is in its "scene card", which counts as a list, and kept everything in its place in the car.
            if (views.get(i) == null && t[3] > part) return;
            bottom |= MapCentre.takenPanel(i) && t[1] > part && t[3] > height * 0.75f;
        }
        List<View> up = new java.util.ArrayList<>();
        int top = height, low = 0, limit = Math.round(height * 0.12f);
        int[] at = new int[2];
        parent.getLocationInWindow(at);
        int parentTop = at[1];
        for (int i = 0; i < views.size(); i++) {
            int[] t = takenThere.get(i);
            if (t[1] <= part || views.get(i) == null) {
                stayThere.add(t);
                limit = Math.max(limit, t[3] + dp(DOCK_GAP_DP));
                continue;
            }
            top = Math.min(top, t[1]);
            low = Math.max(low, t[3]);
            // With what it is in, while that is only its own small holder at the bottom: a holder would cut it off.
            View v = views.get(i);
            while (v.getParent() instanceof ViewGroup && v.getParent() != parent) {
                View holder = (View) v.getParent();
                holder.getLocationInWindow(at);
                if (holder.getHeight() > height * 0.45f || at[1] - parentTop + MapsLift.of(holder) <= part) break;
                v = holder;
            }
            if (v.getParent() instanceof View && v.getParent() != parent) {
                ((View) v.getParent()).getLocationInWindow(at);
                limit = Math.max(limit, at[1] - parentTop);
            }
            if (!up.contains(v)) up.add(v);
        }
        // Each once: not what is in another one that moves.
        for (View v : up) {
            boolean inside = false;
            for (Object p = v.getParent(); p instanceof View; p = ((View) p).getParent()) inside |= up.contains(p);
            if (!inside) liftViews.add(v);
        }
        liftPanel = bottom;
        liftTop = top;
        liftBottom = low;
        liftLimit = limit;
        Log.i("MapsNowPlaying", "card: " + (bottom ? "Maps' panel" : "no panel of Maps'") + " at the bottom, " + liftViews.size() + " of Maps' views can go above the cards");
    }

    /**
     * They go above cards [height] tall: there is room for it, and Maps' panel is there or something is in the way of
     * cards as wide as the screen.
     */
    private boolean liftFits(int height) {
        if (!liftPanel && liftBottom <= screen()[1] - dp(EDGE_DP) - height - dp(DOCK_GAP_DP)) return false;
        return !liftViews.isEmpty() && liftTop - height - dp(LIFT_GAP_DP) >= liftLimit;
    }

    /** How far up they belong now (px). */
    private int liftWanted() {
        if (closed || dragging || getVisibility() != VISIBLE || !portrait() || pendingFit >= 0 && liftNow == 0) return 0;
        int height = portraitHeight();
        return liftFits(height) ? height + dp(LIFT_GAP_DP) : 0;
    }

    private void liftMaps() {
        try {
            int want = dragging ? Math.round(liftSpring.target()) : liftWanted();
            if (want > 0) MapsLift.set(liftViews);
            if (Math.round(liftSpring.target()) != want) liftSpring.animateTo(want);
            MapsLift.apply(Math.max(0, Math.round(liftNow)));
            if (want == 0 && !liftSpring.running()) MapsLift.set(new java.util.ArrayList<>());
        } catch (Throwable error) {
            Log.w("MapsNowPlaying", "Maps' trip card", error);
        }
    }

    /** Two cards: where each is, and where it is drawn while they move ({@link #moveSplit}). */
    private void portraitRegions(int h) {
        int gap = dp(SPLIT_GAP_DP), w = dock()[2];
        int half = pairStacked ? w : (w - gap) / 2, each = pairStacked ? (h - gap) / 2 : h;
        boolean carFirst = carOnTop;
        musicW = carW = half;
        musicH = carH = each;
        musicLeft = pairStacked || !carFirst ? 0 : w - half;
        carLeft = pairStacked || carFirst ? 0 : w - half;
        musicTop = pairStacked && carFirst ? h - each : 0;
        carTop = pairStacked && !carFirst ? h - each : 0;
        splitMusicThird = true;
        if (!splitCarThird) {
            splitCarThird = true;
            if (carInfo != null) post(this::carActive);
        }
        float t = splitT < 1f ? splitT : 1f;
        shownMusicTop = Math.round(lerp(splitFrom[0], musicTop, t));
        shownMusicH = Math.max(0, Math.round(lerp(splitFrom[1], musicH, t)));
        shownCarTop = Math.round(lerp(splitFrom[2], carTop, t));
        shownCarH = Math.max(0, Math.round(lerp(splitFrom[3], carH, t)));
        shownMusicLeft = Math.round(lerp(splitFromX[0], musicLeft, t));
        shownMusicW = Math.max(0, Math.round(lerp(splitFromX[1], musicW, t)));
        shownCarLeft = Math.round(lerp(splitFromX[2], carLeft, t));
        shownCarW = Math.max(0, Math.round(lerp(splitFromX[3], carW, t)));
        if (morphing) return;   // the clips follow the moving shape
        float radius = dp(CORNER_DP);
        musicClip.reset();
        musicClip.addRoundRect(new RectF(shownMusicLeft, shownMusicTop, shownMusicLeft + shownMusicW, shownMusicTop + shownMusicH),
                radius, radius, Path.Direction.CW);
        carClip.reset();
        carClip.addRoundRect(new RectF(shownCarLeft, shownCarTop, shownCarLeft + shownCarW, shownCarTop + shownCarH),
                radius, radius, Path.Direction.CW);
        if (closed) return;
        expandedCard.setVisibility(GONE);
        thirdCard.setVisibility(VISIBLE);
    }

    /** Where the music card and Car info are drawn across the card, of [w]: all of it but in portrait. */
    private int musicX() {
        return portrait() ? shownMusicLeft : 0;
    }

    private int musicWide(int w) {
        return portrait() ? shownMusicW : w;
    }

    private int carX() {
        return portrait() ? shownCarLeft : 0;
    }

    private int carWide(int w) {
        return portrait() ? shownCarW : w;
    }

    // Portrait's cards are low (owner, 2026-12-27: "can we reduce their portrait mode heights?"): the same rows, closer together,
    // the buttons 52 to 56 dp tall, and the small card's lyric on one line, which moves past when it is long (never cut off).

    private boolean lowLook;

    private void applyLowLook(boolean on) {
        if (on == lowLook || thirdLyric == null || thirdNext == null) return;
        lowLook = on;
        lyricsScroll.setFadingEdgeLength(dp(on ? WIDE_FADE_DP : FADE_DP));   // whole lines there, see portraitHeight
        if (appDots != null) appDots.setSlim(on);
        int side = dp(SIDE_DP), pad = dp(PAD_DP);
        expandedCard.setPadding(side, on ? dp(16) : pad, side, on ? dp(12) : side);
        row(progress, on ? 40 : 44, on ? 0 : 10);
        row((View) play.getParent(), on ? 56 : 72, on ? 12 : 20);
        button(play, on ? 56 : 72, on ? 11 : 14);
        thirdCard.setPadding(side, on ? dp(12) : pad - dp(4), side, on ? dp(10) : side);
        ViewGroup.LayoutParams art = thirdArt.getLayoutParams();
        art.width = art.height = dp(on ? 48 : THIRD_ART_DP);
        thirdArt.setLayoutParams(art);
        row((View) thirdPlay.getParent(), on ? 52 : 64, on ? 4 : 6);
        button(thirdPlay, on ? 52 : 64, on ? 10 : 12.5f);
        for (ImageView skip : new ImageView[]{previous, next, thirdPrevious, thirdNext}) {
            boolean third = skip == thirdPrevious || skip == thirdNext;
            int tall = on ? third ? 52 : 56 : SKIP_DP, above = on ? third ? 6 : 8 : SKIP_PAD_DP;   // the icon keeps its size
            skip.getLayoutParams().height = dp(tall);
            skip.setPadding(dp(SKIP_PAD_DP), dp(above), dp(SKIP_PAD_DP), dp(above));
        }
        ((LinearLayout.LayoutParams) thirdLyric.getLayoutParams()).topMargin = dp(on ? 4 : 8);
        thirdLyric.setSingleLine(on);
        thirdLyric.setMinLines(on ? 1 : 2);
        thirdLyric.setMaxLines(on ? 1 : 2);
        thirdLyric.setEllipsize(on ? TextUtils.TruncateAt.MARQUEE : TextUtils.TruncateAt.END);
        thirdLyric.setMarqueeRepeatLimit(SCROLLS);
        thirdLyric.setSelected(on);   // it moves while selected
        minExpandedW = -1;
        portraitThirdH = 0;
        requestLayout();
    }

    /** A row's height and the space above it (dp). */
    private void row(View v, int height, int above) {
        LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) v.getLayoutParams();
        p.height = dp(height);
        p.topMargin = dp(above);
        v.setLayoutParams(p);
    }

    private void button(View v, int height, float inside) {
        v.getLayoutParams().height = dp(height);
        int p = dp(inside);
        v.setPadding(p, p, p, p);
    }

    // The large music card across the screen: the cover, title and artist at the left, the lyrics at their right.

    private LinearLayout topRow, headerRow;
    private boolean wideLook;

    private static final int WIDE_COVER_DP = 64, WIDE_TOP_DP = 4;
    /** Only over the padding under the last line. */
    private static final int WIDE_FADE_DP = 6;

    private void applyWideLook(boolean on) {
        if (headerRow == null) return;
        if (topRow != null) topRow.setVisibility(on ? GONE : VISIBLE);   // no row for the app's icon alone
        if (on == wideLook) return;
        wideLook = on;
        minExpandedW = -1;
        LinearLayout handle = (LinearLayout) handleView;
        LinearLayout.LayoutParams row = (LinearLayout.LayoutParams) headerRow.getLayoutParams();
        row.height = on ? 0 : LinearLayout.LayoutParams.WRAP_CONTENT;
        row.weight = on ? 1f : 0f;
        row.topMargin = dp(on ? WIDE_TOP_DP : 12);
        headerRow.setLayoutParams(row);
        ((ViewGroup) lyricsScroll.getParent()).removeView(lyricsScroll);
        LinearLayout.LayoutParams lyrics;
        if (on) {
            lyrics = new LinearLayout.LayoutParams(0, wideLyrics(), 1.4f);
            lyrics.leftMargin = dp(20);
            headerRow.addView(lyricsScroll, lyrics);
        } else {   // as it is built
            lyrics = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
            lyrics.topMargin = dp(12);
            lyrics.bottomMargin = dp(4);
            handle.addView(lyricsScroll, lyrics);
        }
        lyricsScroll.setFadingEdgeLength(dp(on || lowLook ? WIDE_FADE_DP : FADE_DP));
        applySpace();
    }

    /**
     * The lyrics' height there (px): whole lines, as many as fit, so the next line is never cut in half (owner, 2026-12-27: the
     * fade lay over all of it). The rest of the card, {@link #applyLowLook}: its padding, the progress line, the buttons.
     */
    private int wideLyrics() {
        int line = lyricsLine(lyricsSize());
        int room = portraitHeight(TWO_THIRDS) - dp(16 + WIDE_TOP_DP + 40 + 12 + 56 + 12);
        return Math.max(1, room / line) * line;
    }

    // Touches: a tap switches the size, a sideways swipe on the large card switches its layout, the bar beside it
    // closes it. Dragged up or down, the small card moves to the top, middle or bottom of its room (the nearest when let
    // go); the large card gives a little and springs back to the middle.

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchDown(e);
                swiping = false;
                if (!closed && (!shownThird || carOn())) {
                    appDots.flash();   // a touch shows which app's card this is
                }
                downOnSeek = !closed && !car && !shownThird && inside(progress, e);
                downOnLyrics = !closed && (onCarPart(e) || !shownThird && car   // the large Car info page scrolls too
                        || lyricsScroll.getVisibility() == VISIBLE && inside(lyricsScroll, e));
                return false;
            case MotionEvent.ACTION_MOVE:
                if (dragging || swiping || pullDone) return true;
                float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                if (Math.hypot(dx, dy) <= slop || downOnSeek) return false;
                if (swipes() && Math.abs(dx) > Math.abs(dy) * 1.3f) {
                    startSwipe(e);   // sideways on the large card: the next or last layout
                    return true;
                }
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
                if (pullDone) return true;
                if (swipeVelocity != null) swipeVelocity.addMovement(e);
                if (swiping) {
                    swipeTo(e.getRawX() - downX);
                    return true;
                }
                if (!dragging && Math.hypot(e.getRawX() - downX, e.getRawY() - downY) > slop) {
                    float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                    if (swipes() && Math.abs(dx) > Math.abs(dy) * 1.3f) startSwipe(e);
                    else startDrag(e);
                }
                if (dragging) dragTo(startTX + e.getRawX() - downX, startTY + e.getRawY() - downY);
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (swiping) {
                    float v = 0;
                    if (swipeVelocity != null) {
                        swipeVelocity.addMovement(e);
                        swipeVelocity.computeCurrentVelocity(1000);
                        v = swipeVelocity.getXVelocity();
                    }
                    boolean cancel = e.getActionMasked() == MotionEvent.ACTION_CANCEL;
                    swipeEnd(cancel ? 0 : e.getRawX() - downX, cancel ? 0 : v);
                }
                if (swipeVelocity != null) {
                    swipeVelocity.recycle();
                    swipeVelocity = null;
                }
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
        // The line between the two cards: dragged, double-tapped or held (see divide).
        if (dividing || action == MotionEvent.ACTION_DOWN && onDivider(e)) {
            divide(e);
            return true;
        }
        if (action == MotionEvent.ACTION_DOWN) {
            tapX = e.getRawX();
            tapY = e.getRawY();
            tapTime = e.getEventTime();
            draggedThisTouch = false;
            tapOk = !closed && !onControl(e);
            tapOnCar = onCarPart(e);
            tapOpen = closed;
            removeCallbacks(cardHeld);
            if (tapOk) postDelayed(cardHeld, android.view.ViewConfiguration.getLongPressTimeout());
        } else if (action == MotionEvent.ACTION_MOVE) {
            if (Math.hypot(e.getRawX() - tapX, e.getRawY() - tapY) > slop) {
                tapOk = tapOpen = false;
                removeCallbacks(cardHeld);
            }
        } else if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_DOWN) {
            tapOk = tapOpen = false;
            removeCallbacks(cardHeld);
        }
        if (action == MotionEvent.ACTION_UP) removeCallbacks(cardHeld);
        boolean handled = super.dispatchTouchEvent(e);
        if (action == MotionEvent.ACTION_UP && tapOk && !draggedThisTouch && e.getEventTime() - tapTime < 500) {
            tapOk = false;
            // Two cards: the music card takes two thirds or a third (its large or small card), not a size of its own
            // (owner, 2026-12-21: a tap tried to make it large and the split put it back at once).
            if (splitOn()) tapSplit(tapOnCar);
            else nextStyle();
        }
        if (action == MotionEvent.ACTION_UP && tapOpen && !draggedThisTouch && e.getEventTime() - tapTime < 500) {
            tapOpen = false;
            setClosed(false);   // a tap on the bar opens the card
        }
        return handled;
    }

    /** This touch started on the closed bar (a tap opens the card). */
    private boolean tapOpen;

    /**
     * A card held (owner, 2026-12-21: the cards have no buttons any more, so two cards couldn't be opened): one card shows
     * the other too, music and Car info one above the other; with two, the one held stays alone.
     */
    private final Runnable cardHeld = this::holdCard;

    private void holdCard() {
        if (!tapOk || closed || morphing || draggedThisTouch) return;
        tapOk = false;   // the finger lifting is not a tap
        if (splitOn()) {
            setCarFront(tapOnCar);   // the card held is the one left
            setSplit(false);
        } else {
            if (carView == null || !CarInfo.on(preferences) || !hasSong) return;   // the other card has nothing to show
            setSplit(true);
            if (!splitOn()) {   // no room for both here: not chosen either (it would come by itself later)
                applySplit(false);
                return;
            }
        }
        performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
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
        pullDone = false;
        // A touch on the card is the card's: Maps' map took the finger's moves for itself (it panned the map) before
        // the card had seen enough of them to know it was a drag.
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
    }

    /** This touch already opened the card with a pull: the rest of it does nothing. */
    private boolean pullDone;

    private android.view.VelocityTracker swipeVelocity;

    private void startSwipe(MotionEvent e) {
        swiping = true;
        draggedThisTouch = true;
        downX = e.getRawX();   // from where the finger is now (no jump by the touch slop)
        downY = e.getRawY();
        if (swipeVelocity != null) swipeVelocity.recycle();
        swipeVelocity = android.view.VelocityTracker.obtain();
        swipeVelocity.addMovement(e);
        appDots.flash();
        getParent().requestDisallowInterceptTouchEvent(true);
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
        if (closed) {
            // A short pull toward the map opens the card at once (the bar only comes a little way with the finger);
            // toward the edge it barely gives.
            float in = edgeRight ? b[0] - x : x - b[0];
            boolean stays = inSplitScreen();
            if (in >= dp(PULL_OPEN_DP) && !stays) {
                pullDone = true;
                dragging = false;
                lift.animateTo(0f);
                setClosed(false);
                return;
            }
            float shown = in <= 0 ? Math.max(-dp(8), in / 4f) : stays ? Math.min(dp(8), in / 4f) : in * 0.5f;
            setTranslationX(b[0] + (edgeRight ? -shown : shown));
            setTranslationY(stretchY(y, b));
            return;
        }
        float[] xs = sideXs();
        if (xs == null) {
            // Only one place: sideways it gives a little (a quarter of the finger's way, 32 dp at most) and springs back.
            float side = Math.max(-dp(32), Math.min(dp(32), (x - b[1]) / 4f));
            setTranslationX(b[1] + side);
        } else {
            // Freely between the two places (stretching a little past them); let go, it goes to the nearer one.
            setTranslationX(resist(x, Math.min(xs[0], xs[1]), Math.max(xs[0], xs[1])));
        }
        setTranslationY(stretchY(y, b));
    }

    /** {away x, near x} for this card, or null when it only fits away from Maps' controls. */
    private float[] sideXs() {
        if (!nearSide) return null;   // one side only: away from Maps' controls
        View parent = (View) getParent();
        ViewGroup.LayoutParams p = getLayoutParams();
        int w = p != null && p.width > 0 ? p.width : getWidth();
        int h = p != null && p.height > 0 ? p.height : getHeight();
        if (parent == null || w <= 0 || h <= 0) return null;
        // The large card can go there if the small one fits: it turns small there (fitStyle).
        if (!closed && !isThird()) h = Math.min(h, thirdContentHeight());
        float[] near = nearBounds(parent, w, h);
        if (near == null) return null;
        return new float[]{awayBounds(parent, w, h)[0], near[0]};
    }

    /** The middle of the card's room, up and down. */
    private static float centreY(float[] b) {
        return b[2] + 0.5f * (b[3] - b[2]);
    }

    /** Where the open small card sits up and down in its room: 0 top, 0.5 middle, 1 bottom (saved). */
    private static final String THIRD_Y_KEY = "third_y";
    private float thirdFy = 0.5f;

    /** The small card moves up and down (top, middle or bottom); the large card and the closed bar stay in the middle. */
    private boolean movesUpDown() {
        return !closed && !portrait() && isThird();
    }

    /**
     * The card's place up and down: the small card at the top, middle or bottom of its room, the rest in the middle.
     * The room already keeps the edge space ({@link #EDGE_DP}) and stays clear of Maps' panels and Google logo.
     */
    private float placeY(float[] b) {
        return movesUpDown() ? b[2] + thirdFy * (b[3] - b[2]) : centreY(b);
    }

    /** The nearest of top (0), middle (0.5) and bottom (1). */
    private static float snapY(float f) {
        return f < 0.25f ? 0f : f > 0.75f ? 1f : 0.5f;
    }

    /**
     * Dragged up or down. The small card follows the finger anywhere in its room (stretching a little past it); the
     * rest give a little (a quarter of the finger's way, 24 dp at most) and spring back.
     */
    private float stretchY(float y, float[] b) {
        if (movesUpDown()) return resist(y, b[2], b[3]);
        float c = centreY(b);
        return c + Math.max(-dp(24), Math.min(dp(24), (y - c) / 4f));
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
        ViewGroup.LayoutParams p = getLayoutParams();
        if (portraitLook && portrait() && !closed && p != null && (p.width != width() || p.height != height())) {
            morph(() -> { });   // more or less room beside Maps' buttons and panels: it springs to its new width too
            return true;
        }
        float[] b = bounds();
        if (b == null) return false;
        float y = placeY(b);
        float dx = Math.abs(b[0] - getTranslationX()), dy = Math.abs(y - getTranslationY());
        if (dx < 1 && dy < 1) return false;
        posX.snapTo(getTranslationX());
        posY.snapTo(getTranslationY());
        posX.animateTo(b[0]);
        posY.animateTo(y);
        return true;
    }

    private boolean closedMoving() {
        return posX.running() || posY.running();
    }

    private void endDrag() {
        dragging = false;
        lift.animateTo(0f);
        if (closed) {
            float[] b = bounds();
            if (b != null) {
                float in = edgeRight ? b[0] - getTranslationX() : getTranslationX() - b[0];
                if (in >= dp(PULL_OPEN_DP) && !inSplitScreen()) {   // pulled out far enough: the card opens from the bar
                    setClosed(false);
                    return;
                }
            }
        }
        float[] xs = sideXs();
        boolean near = xs != null && Math.abs(getTranslationX() - xs[1]) < Math.abs(getTranslationX() - xs[0]);
        if (near != near()) {
            nearSide = near;
            insist = false;
            preferences.edit().putBoolean(NEAR_KEY, near).apply();
            View parent = (View) getParent();
            if (parent != null && fitStyle(parent, true)) return;   // small or large for that side, moving there
        }
        float[] b = bounds();
        if (b == null) return;
        float x = Math.max(b[0], Math.min(b[1], getTranslationX()));
        if (movesUpDown() && b[3] > b[2]) {   // the small card: to the nearest of top, middle and bottom
            thirdFy = snapY((getTranslationY() - b[2]) / (b[3] - b[2]));
            preferences.edit().putFloat(THIRD_Y_KEY, thirdFy).apply();
        }
        float y = placeY(b);
        fx = b[1] > b[0] ? (x - b[0]) / (b[1] - b[0]) : 1f;
        preferences.edit().putFloat("x", fx).apply();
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
        if (!closed && (isThird() != shownThird || portrait() != portraitLook)) {   // the screen changed: big no longer fits, or fits again
            applySize();
            return;
        }
        ViewGroup.LayoutParams p = getLayoutParams();
        if (p != null && (p.width != width() || p.height != height())) {
            p.width = width();
            p.height = height();
            setLayoutParams(p);
        }
        sizeExpanded();
        if (dragging || posX.running() || posY.running() || pendingFit >= 0) return;
        float[] b = bounds();
        if (b == null) return;
        if (fx < 0) fx = 1f;
        setTranslationX(b[0] + clamp(fx) * (b[1] - b[0]));
        setTranslationY(placeY(b));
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
    /** The large card's height (less where the screen is shorter, more where what it shows needs it). */
    private static final int FULL_MIN_DP = 480;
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

    /**
     * The same, for a card [w] x [h]: the near side if it is chosen, else the away side. An open card that doesn't fit
     * on the near side doesn't hop to the other one: it turns small or closes there ({@link #fitStyle}).
     */
    private float[] bounds(int w, int h) {
        View parent = (View) getParent();
        if (parent == null || parent.getWidth() == 0) return null;
        if (w <= 0 || h <= 0) return null;
        if (!closed && portrait()) {
            awayX(parent, w);   // the side its bar goes to
            int[] at = dock();
            return new float[]{at[0], at[0], at[1], at[1]};
        }
        float[] side = near() ? nearBounds(parent, w, h) : null;
        if (side == null && near() && !closed) {
            float[] free = nearSpace(parent, w);
            if (free != null) side = new float[]{free[0], free[1], free[1]};
        }
        if (side == null) side = awayBounds(parent, w, h);
        return new float[]{side[0], side[0], side[1], side[2]};
    }

    /**
     * Away from Maps' controls: {x, min y, max y}, in the tallest space there that none of Maps' panels or search
     * results cover; anywhere on that side when the card fits in no such space.
     */
    private float[] awayBounds(View parent, int w, int h) {
        int m = dp(EDGE_DP);
        float x = awayX(parent, w);
        float minY = m, maxY = Math.max(m, parent.getHeight() - h - m);
        float[] free = awaySpace(parent, w);
        if (free[1] - free[0] >= h) {
            minY = free[0];
            maxY = free[1] - h;
        }
        // Above Maps' Google logo when it is under the card, with the space Maps leaves between its round buttons.
        // Found by its id: if Google removes or renames it, the card just keeps its usual space from the edge.
        Rect logo = logoRect(parent);
        if (logo != null && logo.left < x + w && logo.right > x) {
            maxY = Math.max(minY, Math.min(maxY, logo.top - buttonGap() - h));
        }
        return new float[]{x, minY, maxY};
    }

    private float awayX(View parent, int w) {
        boolean right = cardOnRight(parent);
        if (right != edgeRight || !sideKnown) {
            edgeRight = right;
            pullBar.setSide(right);
            invalidateOutline();
            sideChanged();
        }
        if (closed) return right ? parent.getWidth() - w : 0;   // the bar keeps its own space from the edge
        int m = dp(EDGE_DP);
        return right ? Math.max(m, parent.getWidth() - w - m) : m;
    }

    /** Away from Maps' controls, for a card [w] wide: {top, bottom} of the tallest free space there. */
    private float[] awaySpace(View parent, int w) {
        float x = awayX(parent, w);
        java.util.List<Rect> inWay = new java.util.ArrayList<>();
        for (Rect p : onParent(parent, MapCentre.panels(this))) if (p.left < x + w && p.right > x) inWay.add(p);
        for (Rect p : onParent(parent, MapCentre.lists(this))) if (p.left < x + w && p.right > x) inWay.add(p);
        float[] gap = tallestGap(inWay, parent.getHeight());
        int m = dp(EDGE_DP);
        return new float[]{gap[0] + m, gap[1] - m};
    }

    /** Places in Maps' window, on Maps' screen (the card's parent). */
    private static java.util.List<Rect> onParent(View parent, java.util.List<Rect> places) {
        int[] at = new int[2];
        parent.getLocationInWindow(at);
        java.util.List<Rect> out = new java.util.ArrayList<>();
        for (Rect r : places) {
            Rect p = new Rect(r);
            p.offset(-at[0], -at[1]);
            out.add(p);
        }
        return out;
    }

    /** {top, bottom} of the tallest part of 0..[height] that none of [inWay] covers. */
    private static float[] tallestGap(java.util.List<Rect> inWay, int height) {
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
        return new float[]{bestTop, bestBottom};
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
        java.util.List<Rect> panels = onParent(parent, MapCentre.panels(this));
        java.util.List<Rect> buttons = onParent(parent, MapCentre.roundButtons(this));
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
        for (Rect p : onParent(parent, MapCentre.lists(this))) if (p.left < x + w && p.right > x) inWay.add(p);
        for (Rect b : buttons) if (b.left < x + w && b.right > x) inWay.add(b);
        Rect logo = logoRect(parent);
        if (logo != null && logo.left < x + w && logo.right > x) inWay.add(new Rect(logo));
        float[] gap = tallestGap(inWay, height);
        float top = gap[0] + m, bottom = gap[1] - m;
        if (bottom - top < dp(48)) return null;
        return new float[]{x, top, bottom};
    }

    // How the open card fits where it is: as chosen, small for now, or closed for now.
    private static final int FIT_CHOSEN = 0, FIT_THIRD = 1, FIT_CLOSED = 2;
    /** How long the room must stay too small, or big enough again, before the card changes (Maps' panels animate). */
    private static final long FIT_SHRINK_MS = 300, FIT_GROW_MS = 700;
    /** The change waiting for that (FIT_...), or -1. */
    private int pendingFit = -1;
    private long pendingSince, fittedFor;
    private final Runnable fitAgain = this::trackCentre;

    /** The free height for the open card on the side of Maps' controls ([near]) or the other one. */
    private float room(View parent, boolean near) {
        float[] free = near ? nearSpace(parent, openWidth()) : null;
        if (near) return free == null ? 0 : free[2] - free[1];
        free = awaySpace(parent, openWidth());
        return Math.max(0, free[1] - free[0]);
    }

    // Split screen (owner, 2026-12-24): beside another app Maps is too narrow for an open card (it pushed Maps' search
    // box and navigation card off the screen), so the card stays closed there and opens again in full screen.

    /** Under this part of the screen's width or height, Maps' window is taken as split screen. */
    private static final float SPLIT_SCREEN_PART = 0.75f;
    /** Asking Android is a call to the system on Android 10: at once when the window's size changes, else this rarely. */
    private static final long SPLIT_SCREEN_ASK_MS = 1000;
    private boolean splitScreen;
    private int splitScreenW = -1, splitScreenH = -1;
    private long splitScreenAt;

    /** Maps shares the screen with another app. */
    private boolean inSplitScreen() {
        View root = getRootView();
        int w = root.getWidth(), h = root.getHeight();
        long time = SystemClock.uptimeMillis();
        if (w != splitScreenW || h != splitScreenH || time - splitScreenAt >= SPLIT_SCREEN_ASK_MS) {
            splitScreenW = w;
            splitScreenH = h;
            splitScreenAt = time;
            splitScreen = multiWindow(getContext()) || partOfScreen(w, h);
        }
        return splitScreen;
    }

    private static boolean multiWindow(Context context) {
        try {
            return context instanceof android.app.Activity && ((android.app.Activity) context).isInMultiWindowMode();
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * By size, for a car whose own split screen isn't Android's. Larger than the screen: it is turning, not split.
     * BYD Destroyer Launcher's split screen (1.0.7) gives each app a screen of its own, just as large as its part, so the
     * size that counts is always the car's own screen's.
     */
    private boolean partOfScreen(int w, int h) {
        android.view.Display display = getDisplay();
        if (display == null || w <= 0 || h <= 0) return false;
        if (display.getDisplayId() != android.view.Display.DEFAULT_DISPLAY) {
            android.hardware.display.DisplayManager displays =
                    getContext().getSystemService(android.hardware.display.DisplayManager.class);
            android.view.Display car = displays == null ? null : displays.getDisplay(android.view.Display.DEFAULT_DISPLAY);
            if (car != null) display = car;
        }
        android.graphics.Point screen = new android.graphics.Point();
        display.getRealSize(screen);
        return w <= screen.x && h <= screen.y
                && (w < screen.x * SPLIT_SCREEN_PART || h < screen.y * SPLIT_SCREEN_PART);
    }

    /** The split screen state the card was last fitted for. */
    private boolean fittedSplitScreen;

    private int wantedFit(View parent) {
        if (inSplitScreen()) return FIT_CLOSED;
        if (portrait()) return portraitFit();
        boolean both = splitWanted();
        boolean expanded = both || !bareHere() && style != NowPlayingSettings.Styles.THIRD && expandedFits();
        float room = room(parent, near());
        if (both && room >= splitMin()) return FIT_CHOSEN;
        if (!both && expanded && room >= fullHeight()) return FIT_CHOSEN;
        if (room >= thirdContentHeight() || insist) return expanded ? FIT_THIRD : FIT_CHOSEN;
        return FIT_CLOSED;
    }

    /**
     * Where Maps' panels or search results leave no room for the large card, it turns small; where not even the small
     * one fits, it closes to the round button. It goes back when there is room again. The chosen style, side and
     * closed state don't change. [now]: at once (the card was just dragged there). True if the card changes now.
     */
    private boolean fitStyle(View parent, boolean now) {
        if (closed && !forcedClosed || morphing || dragging) {
            pendingFit = -1;
            return false;
        }
        MapCentre.panels(this);
        boolean split = inSplitScreen();
        if (!now && pendingFit < 0 && fittedFor == MapCentre.lookedUpAt() && split == fittedSplitScreen) return false;
        fittedSplitScreen = split;
        fittedFor = MapCentre.lookedUpAt();
        if (insist && room(parent, nearSide) >= thirdContentHeight()) insist = false;
        int want = wantedFit(parent);
        int is = forcedClosed ? FIT_CLOSED : forcedThird ? FIT_THIRD : FIT_CHOSEN;
        if (want == is) {
            pendingFit = -1;
            return false;
        }
        long time = SystemClock.uptimeMillis();
        // Split screen comes at once and stays: no waiting with an open card over a narrow map.
        long wait = now || split ? 0 : want > is ? FIT_SHRINK_MS : FIT_GROW_MS;
        if (want != pendingFit) {
            pendingFit = want;
            pendingSince = time;
        }
        if (time - pendingSince < wait) {
            main.removeCallbacks(fitAgain);
            main.postDelayed(fitAgain, wait - (time - pendingSince));   // even if nothing on the screen draws
            return false;
        }
        pendingFit = -1;
        Log.i("MapsNowPlaying", want == FIT_CLOSED ? split ? "card: closed for now (split screen)"
                : "card: closed for now (no room for it there)"
                : want == FIT_THIRD ? "card: small for now (no room for the large one there)" : "card: as chosen again");
        morph(() -> {
            forcedClosed = want == FIT_CLOSED;
            forcedThird = want == FIT_THIRD;
            closed = forcedClosed;
        });
        return true;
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
        if (!closed) applySideLyric(portrait() && (splitOn() ? musicW : MeasureSpec.getSize(widthSpec)) >= dp(WIDE_MIN_DP));
        ViewGroup.LayoutParams p = getLayoutParams();
        boolean wrap = p != null && p.height == ViewGroup.LayoutParams.WRAP_CONTENT;
        if (wrap && shownThird && !closed && MeasureSpec.getMode(widthSpec) == MeasureSpec.EXACTLY) {
            thirdCard.measure(widthSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            heightSpec = MeasureSpec.makeMeasureSpec(car ? thirdContentHeight() : thirdCard.getMeasuredHeight(),
                    MeasureSpec.EXACTLY);
        }
        super.onMeasure(widthSpec, heightSpec);
        if (splitOn() && !morphing) {
            int w = getMeasuredWidth();
            splitRegions(getMeasuredHeight());
            boolean upright = portrait();
            int exactW = MeasureSpec.makeMeasureSpec(upright ? musicW : w, MeasureSpec.EXACTLY);
            int exactCar = upright ? MeasureSpec.makeMeasureSpec(carW, MeasureSpec.EXACTLY) : exactW;
            int shownW = upright ? MeasureSpec.makeMeasureSpec(Math.max(0, shownMusicW), MeasureSpec.EXACTLY) : exactW;
            int music = MeasureSpec.makeMeasureSpec(Math.max(0, musicH), MeasureSpec.EXACTLY);
            // The picture fills the region as it is now (see moveSplit); the contents are at their new size.
            int shown = MeasureSpec.makeMeasureSpec(Math.max(0, shownMusicH), MeasureSpec.EXACTLY);
            for (View v : new View[]{art0, scrim0}) v.measure(shownW, shown);
            expandedCard.measure(exactW, music);
            thirdCard.measure(exactW, music);
            if (carView != null) carView.measure(exactCar, MeasureSpec.makeMeasureSpec(Math.max(0, carH), MeasureSpec.EXACTLY));
        } else if (morphing && morphSplit) {
            boolean upright = portrait();
            int exactW = MeasureSpec.makeMeasureSpec(Math.max(0, upright ? musicW : morphOpenW), MeasureSpec.EXACTLY);
            int exactCar = upright ? MeasureSpec.makeMeasureSpec(Math.max(0, carW), MeasureSpec.EXACTLY) : exactW;
            int music = MeasureSpec.makeMeasureSpec(Math.max(0, musicH), MeasureSpec.EXACTLY);
            for (View v : new View[]{art0, scrim0, expandedCard, thirdCard}) v.measure(exactW, music);
            if (carView != null) carView.measure(exactCar, MeasureSpec.makeMeasureSpec(Math.max(0, carH), MeasureSpec.EXACTLY));
        }
    }

    // Attached / detached.

    /** Maps' map centre stays clear of the open card (Settings → Now playing card → Map centre). */
    private final ViewTreeObserver.OnPreDrawListener followCentre = () -> {
        look(false);
        return true;
    };

    /**
     * How often the card looks where it and Maps' panels are while nothing of it moves: it asked on every drawn frame (Faster
     * Maps; owner, 2026-12-30). While it moves, is moved, or holds Maps' trip card up, still on every frame.
     */
    private static final long LOOK_MS = 100;
    private final Runnable lookLater = () -> look(true);
    private long centreAt;
    private boolean lookingLater, lookedClosed;
    private float lookedX, lookedY;
    private int lookedW, lookedH, lookedShown;

    private void look(boolean now) {
        long time = SystemClock.uptimeMillis(), wait = centreAt + LOOK_MS - time;
        if (!now && wait > 0 && still()) {
            if (!lookingLater) {   // the last change is seen too, even if nothing draws any more
                lookingLater = true;
                main.postDelayed(lookLater, wait);
            }
            return;
        }
        main.removeCallbacks(lookLater);
        lookingLater = false;
        centreAt = time;
        fits(time);
        positionBar();
        trackCentre();
        liftMaps();
        lookedX = getTranslationX();
        lookedY = getTranslationY();
        lookedW = getWidth();
        lookedH = getHeight();
        lookedClosed = closed;
        lookedShown = getVisibility();
    }

    private long fitsAt;

    /**
     * The card at rest shows the contents that belong to its size. The large one's were seen in a small card, cut off at the top,
     * after a pause (owner, 2027-01-01): whatever leaves it like that, it is put right here, at most once a second.
     */
    private void fits(long time) {
        if (closed || car || dragging || time - fitsAt < 1000 || getVisibility() != VISIBLE || getHeight() == 0 || splitOn()) return;
        if (morphing) {
            if (morphSpring.running()) return;
            fitsAt = time;
            Log.i("MapsNowPlaying", "card: the change of size hung, finished");
            post(this::finishMorph);
            return;
        }
        boolean small = isThird(), large = expandedCard.getVisibility() == VISIBLE;
        if (small != large && small == (thirdCard.getVisibility() == VISIBLE)
                && (small || getHeight() >= Math.min(fullHeight(), minExpandedHeight()))) return;
        fitsAt = time;
        Log.i("MapsNowPlaying", "card: contents of another size (" + getHeight() + " px, " + (large ? "large" : "small") + "), put right");
        post(this::applySize);
    }

    /** Nothing of the card moves, and it is as it was at the last look. */
    private boolean still() {
        return !morphing && !dragging && Float.isNaN(pullBase) && !closedMoving() && !liftSpring.running() && liftNow == 0
                && lookedX == getTranslationX() && lookedY == getTranslationY() && lookedW == getWidth()
                && lookedH == getHeight() && lookedClosed == closed && lookedShown == getVisibility();
    }

    // The bar beside the open card, on its side facing the map. Pulled toward the screen's edge, the card follows
    // (part of the way) and closes to its bar there once pulled far enough or flung.

    /** How far to pull the closed bar out (toward the map), or the open card's bar in (toward the edge), in dp. */
    private static final int PULL_OPEN_DP = 20, PULL_CLOSE_DP = 28;
    private float pullBase = Float.NaN;
    private final Spring barShown = new Spring(Spring.EFFECTS_DEFAULT, 0.002f, this::barAlpha);

    private void barAlpha(float v) {
        pullBar.setAlpha(clamp(v));
        pullBar.setVisibility(v > 0.01f ? VISIBLE : GONE);
    }

    private void pullTo(float dx) {
        if (closed || morphing || dragging) return;
        if (Float.isNaN(pullBase)) {
            posX.stop();
            if (portrait()) posY.stop();
            pullBase = portrait() ? getTranslationY() : getTranslationX();
            lift.animateTo(1f, Spring.SPATIAL_FAST);
        }
        if (dx >= dp(PULL_CLOSE_DP)) {   // a short pull toward the edge closes the card at once
            pullBase = Float.NaN;
            lift.animateTo(0f);
            setClosed(true);
            return;
        }
        float move = dx > 0 ? dx * 0.5f : Math.max(-dp(12), dx / 4f);   // toward the edge it follows, back it resists
        if (portrait()) setTranslationY(pullBase + move);
        else setTranslationX(pullBase + (edgeRight ? move : -move));
    }

    private void pullEnd(float dx, float velocity) {
        boolean pulled = !Float.isNaN(pullBase);
        pullBase = Float.NaN;
        lift.animateTo(0f);
        if (!closed && (dx > dp(PULL_CLOSE_DP) || dx > dp(16) && velocity > dp(700))) {
            setClosed(true);
            return;
        }
        if (pulled) settle();   // not far enough: back to its place
    }

    /** Puts the bar beside the card (on Maps' screen) and shows it while the card is open. */
    private void positionBar() {
        try {
            if (!(getParent() instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) getParent();
            if (pullBar.getParent() != parent) {
                if (pullBar.getParent() instanceof ViewGroup) ((ViewGroup) pullBar.getParent()).removeView(pullBar);
                parent.addView(pullBar, new FrameLayout.LayoutParams(dp(PullBar.TOUCH_W), dp(PullBar.TOUCH_H),
                        Gravity.TOP | Gravity.LEFT));
                barShown.snapTo(0f);
            }
            boolean show = getVisibility() == VISIBLE && !closed && !morphing && getWidth() > 0;
            float left, top, right, bottom;
            if (morphing) {
                left = morphNow.left;
                top = morphNow.top;
                right = morphNow.right;
                bottom = morphNow.bottom;
            } else {
                left = getTranslationX();
                top = getTranslationY();
                right = left + getWidth();
                bottom = top + getHeight();
            }
            float x = edgeRight ? left - dp(PullBar.TOUCH_W) : right;
            float y = (top + bottom) / 2f - dp(PullBar.TOUCH_H) / 2f;
            boolean upright = portrait();
            int barW = dp(upright ? PullBar.TOUCH_H : PullBar.TOUCH_W), barH = dp(upright ? PullBar.TOUCH_W : PullBar.TOUCH_H);
            ViewGroup.LayoutParams bp = pullBar.getLayoutParams();
            if (bp != null && (bp.width != barW || bp.height != barH)) {
                bp.width = barW;
                bp.height = barH;
                pullBar.setLayoutParams(bp);
            }
            pullBar.setAbove(upright);
            if (upright) {   // above the cards, in the middle
                x = (left + right - barW) / 2f;
                y = top - barH + dp(PullBar.ABOVE_IN_DP);
            }
            // Hidden where it would lie on one of Maps' panels or search results (they can reach up to the card);
            // kept while the finger is on it.
            if (show && !upright && Float.isNaN(pullBase) && barOverMaps(parent, edgeRight ? left : right, (top + bottom) / 2f)) show = false;
            if (barShown.target() != (show ? 1f : 0f)) barShown.animateTo(show ? 1f : 0f);
            if (pullBar.getTranslationX() != x) pullBar.setTranslationX(x);
            if (pullBar.getTranslationY() != y) pullBar.setTranslationY(y);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Whether the bar's pill, beside the card's inner edge at [cardEdge] and centred on [centreY], would cover one of
     * Maps' panels or search results (with a little space around it).
     */
    private boolean barOverMaps(ViewGroup parent, float cardEdge, float centreY) {
        int gap = dp(PullBar.GAP_DP), w = dp(PullBar.PILL_W), h = dp(PullBar.PILL_H), room = dp(4);
        float pillLeft = edgeRight ? cardEdge - gap - w : cardEdge + gap;
        Rect pill = new Rect(Math.round(pillLeft) - room, Math.round(centreY - h / 2f) - room,
                Math.round(pillLeft + w) + room, Math.round(centreY + h / 2f) + room);
        for (java.util.List<Rect> places : java.util.Arrays.asList(MapCentre.panels(this), MapCentre.lists(this))) {
            for (Rect p : onParent(parent, places)) if (Rect.intersects(p, pill)) return true;
        }
        return false;
    }

    /** Where the card is now, for Maps' map centre; skipped while it moves (the end of the motion counts). */
    private void trackCentre() {
        try {
            if (morphing || dragging || posX.running()) return;
            View parent = (View) getParent();
            if (parent != null && parent.getWidth() > 0) {
                findMapsFont();
                lookAround(parent);
                if (fitStyle(parent, false)) return;   // changing size: the card's place follows
                // Maps' controls or panels moved (say navigation started): the card springs to its place.
                if (pendingFit < 0 && !posY.running() && settle()) return;   // the map centre follows once the card is there
            }
            MapCentre.track(this, !closed && getVisibility() == VISIBLE, preferences, portrait() ? dp(BAR_ROOM_DP) : -1, liftWanted());
        } catch (Throwable error) {
            Log.w("MapsNowPlaying", "map centre", error);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        carFront = preferences.getBoolean(CAR_FRONT_KEY, false);
        player.addListener(this);
        carSetting();
        preferences.registerOnSharedPreferenceChangeListener(stylesChanged);
        getViewTreeObserver().addOnPreDrawListener(followCentre);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(followCentre);
        main.removeCallbacks(lookLater);
        lookingLater = false;
        MapCentre.clear(this);
        if (carInfo != null) carInfo.setActive(false);
        player.removeListener(this);
        preferences.unregisterOnSharedPreferenceChangeListener(stylesChanged);
        main.removeCallbacks(tick);
        main.removeCallbacks(fitAgain);
        main.removeCallbacks(foundBare);
        bareSong = null;
        pendingFit = -1;
        main.removeCallbacks(backToLine);
        if (morphing) finishMorph();
        liftSpring.snapTo(0f);
        for (Spring spring : new Spring[]{colorSpring, artAlpha, appear, lift, posX, posY, morphSpring, barShown, layoutSpring, swipeX,
                lyricsReveal, flipSpring}) {
            spring.stop();
        }
        final View bar = pullBar;
        if (bar.getParent() instanceof ViewGroup) {
            final ViewGroup barParent = (ViewGroup) bar.getParent();
            barParent.post(() -> barParent.removeView(bar));   // not while Maps' screen is detaching its views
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

    /**
     * How often a line that is too long scrolls by, then it rests until its text changes: scrolling for as long as the song
     * played drew the card anew on every frame (Faster Maps; owner, 2026-12-30).
     */
    private static final int SCROLLS = 3;

    /** A line that scrolls sideways when it is too long (song titles and artists), instead of ending in "…". */
    private TextView scrolling(Context context, int sp, int color, boolean bold) {
        TextView t = text(context, sp, color, bold);
        t.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        t.setMarqueeRepeatLimit(SCROLLS);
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
        t.setTypeface(font(bold));
        texts.put(t, bold ? MEDIUM : REGULAR);
        if (bold) t.setPadding(0, 0, 0, dp(4));
        return t;
    }

    static final int REGULAR = MapsFont.REGULAR, MEDIUM = MapsFont.MEDIUM;
    private static final int BOLD = MapsFont.BOLD;

    /** Song titles: bold. */
    private void boldText(TextView t) {
        texts.put(t, BOLD);
        t.setTypeface(fontWeight(BOLD));
    }

    // The font: the one Maps' own text uses (Maps asks Google Play services for Google Sans and falls back to a
    // system font without them), copied from a text of Maps on the screen; Android's sans-serif until one is found.

    /** The card's texts and the weight of each (regular, medium, or bold for the titles). */
    private final java.util.Map<TextView, Integer> texts = new java.util.HashMap<>();
    private Typeface mapsFont;
    private long fontLookedAt;
    private int fontTries;

    private Typeface font(boolean mediumWeight) {
        return fontWeight(mediumWeight ? MEDIUM : REGULAR);
    }

    /** Google Sans from the card module (400, 500, 700), once loaded; null before. */
    private Typeface[] googleSans;

    /** Google Sans at [weight] (400 regular, 500 medium, 700 bold); Maps' font or Android's until it is loaded. */
    private Typeface fontWeight(int weight) {
        if (googleSans != null) return googleSans[weight >= BOLD ? 2 : weight >= MEDIUM ? 1 : 0];
        return MapsFont.weighted(mapsFont, weight);
    }

    /** Gives the card's texts (and Car info) the font now. */
    private void applyFonts() {
        for (java.util.Map.Entry<TextView, Integer> t : texts.entrySet()) {
            t.getKey().setTypeface(fontWeight(t.getValue()));
        }
        if (carInfo != null) carInfo.setFont(font(false), font(true));
        for (int i = 0; i < lyricsList.getChildCount(); i++) {
            ((TextView) lyricsList.getChildAt(i)).setTypeface(fontWeight(i == litLine ? BOLD : MEDIUM));
        }
        lineHeights.clear();
        lyricsBox();
        minExpandedW = -1;
        portraitThirdH = 0;
        requestLayout();
    }

    /** Looks for Maps' font (at most once a second until found) and gives it to the card's texts. */
    private void findMapsFont() {
        if (mapsFont != null || googleSans != null) return;
        long now = SystemClock.uptimeMillis();
        if (now - fontLookedAt < 1000) return;
        fontLookedAt = now;
        try {
            TextView sample = MapsFont.mapsText(getRootView(), 0);
            if (sample == null) {
                if (++fontTries == 120) Log.i("MapsNowPlaying", "font: no Google Sans on Maps' screen, Android's font");
                return;
            }
            mapsFont = sample.getTypeface();
            MapsFont.found(mapsFont);
            Log.i("MapsNowPlaying", "font: Maps' own (from " + MapCentre.name(sample) + " \"" + sample.getText() + "\")");
            applyFonts();
        } catch (Throwable ignored) {
        }
    }

    private ImageView closeButton(Context context) {
        ImageView b = iconButton(context, new Icon(Icon.CLOSE, TEXT), t("Close the music card"));
        b.setPadding(dp(12), dp(12), dp(12), dp(12));
        b.setOnClickListener(v -> {
            // With Car info shown too, only the music card goes: the car card takes all the room.
            if (splitOn()) {
                setSplit(false);
                setCarFront(true);
            } else setClosed(true);
        });
        return b;
    }

    /**
     * A previous / next button: just its icon (28 dp in a 64 dp touch area); pressed, a shape shows behind it and
     * morphs (see SkipMotion); tapped, the icon nudges the way it skips.
     */
    private ImageView skipButton(Context context, Icon icon, String description, int direction, Runnable action) {
        ImageView b = new ImageView(context);
        b.setImageDrawable(icon);
        int p = dp(SKIP_PAD_DP);
        b.setPadding(p, p, p, p);
        b.setContentDescription(description);
        b.setClickable(true);
        b.setFocusable(true);
        SkipMotion motion = SkipMotion.attach(b, direction, icon::setShift);
        b.setOnClickListener(v -> {
            motion.skipped();
            action.run();
        });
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
