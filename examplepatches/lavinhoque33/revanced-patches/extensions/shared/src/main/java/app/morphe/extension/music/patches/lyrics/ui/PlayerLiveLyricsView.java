/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5527
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.lyrics.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.music.patches.lyrics.Lyrics;
import app.morphe.extension.music.patches.lyrics.LyricsManager;
import app.morphe.extension.music.patches.lyrics.LyricsPanelInstaller;
import app.morphe.extension.music.patches.lyrics.LyricsPresentation.StripFrame;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

/**
 * The line being sung, below the song title and artist of the full player. The patch adds it to the
 * player layout, hidden. It follows the lyrics clock of {@link LyricsManager}, the same one the
 * miniplayer and the panel use, and shows what the panel's translation and romanization modes show.
 *
 * <p>It stays hidden while the setting is off, while there are no synced lyrics for the track (including
 * while they load or a track change is pending), and while the lyrics panel is what the user sees.
 * Its colors are the title's and the artist's, so it follows the player's theme without knowing it.
 */
public final class PlayerLiveLyricsView extends LinearLayout implements LyricsManager.Listener {

    private static final long PLAYING_TICK_MS = 150;
    private static final long WAITING_TICK_MS = 400;
    private static final long COLLAPSED_PLAYER_TICK_MS = 1000;
    /** The player can gain or lose a Lyrics tab or button while the strip shows, so the tap target is looked up again. */
    private static final long TAP_TARGET_RECHECK_MS = 2000;
    private static final long LINE_FADE_MS = 160;
    private static final float LINE_FADE_FROM_ALPHA = 0.35f;
    private static final float INSTRUMENTAL_ALPHA = 0.6f;
    private static final float MAIN_ALPHA_OF_TITLE = 0.85f;
    private static final float MAIN_SIZE_OF_ARTIST = 1.1f;
    private static final int MIN_TEXT_SP = 10;
    private static final int FALLBACK_COLOR = Color.WHITE;

    /** Views of the player layouts in use. Main thread only. */
    private static final Set<PlayerLiveLyricsView> VIEWS =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static int titleId;
    private static int artistId;

    private final TextView mainView;
    private final TextView secondaryView;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::onTick;

    /** The frame on screen, null while the strip is hidden. */
    @Nullable
    private StripFrame shown;
    private long lastTapTargetCheckUptimeMs;
    private boolean running;
    private float styledArtistSizePx;
    private final boolean artworkOverlay;
    private boolean artworkOverlayVisible;

    public PlayerLiveLyricsView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, false);
    }

    public static PlayerLiveLyricsView forArtworkOverlay(Context context) {
        return new PlayerLiveLyricsView(context, null, true);
    }

    private PlayerLiveLyricsView(Context context, @Nullable AttributeSet attrs, boolean artworkOverlay) {
        super(context, attrs);
        this.artworkOverlay = artworkOverlay;
        setOrientation(VERTICAL);
        setVisibility(GONE);
        setPadding(0, Dim.dp4, 0, Dim.dp2);
        // The line changes every few seconds, which a screen reader would announce each time.
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

        mainView = createRow();
        secondaryView = createRow();
        addView(mainView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        addView(secondaryView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        if (!artworkOverlay) {
            setOnClickListener(view -> {
                if (isFeatureOn() && !LyricsPanelInstaller.openLyricsTab()) {
                    updateTapTarget(true);
                }
            });
            setClickable(false);
        }
    }

    /** Applies a change of the live lyrics setting or of the lyrics master switch to the views in use. */
    public static void onSettingsChanged() {
        Utils.runOnMainThreadNowOrLater(() -> {
            for (PlayerLiveLyricsView view : new ArrayList<>(VIEWS)) {
                view.applyFeatureState();
            }
        });
    }

    /** A command becoming available need not wait for the strip's next periodic view lookup. */
    public static void refreshTapTargets() {
        if (!Settings.LYRICS_ENABLED.get()) return;
        Utils.runOnMainThreadNowOrLater(() -> {
            for (PlayerLiveLyricsView view : VIEWS) {
                if (view.isFeatureOn() && view.isShown()) view.updateTapTarget(true);
            }
        });
    }

    public void setArtworkOverlayVisible(boolean visible) {
        if (artworkOverlayVisible == visible) return;
        artworkOverlayVisible = visible;
        applyFeatureState();
    }

    private boolean isFeatureOn() {
        return Settings.LYRICS_ENABLED.get()
                && (artworkOverlay ? artworkOverlayVisible : Settings.LYRICS_PLAYER_LIVE.get());
    }

    private TextView createRow() {
        TextView row = new TextView(getContext());
        row.setMaxLines(1);
        row.setEllipsize(TextUtils.TruncateAt.END);
        row.setIncludeFontPadding(false);
        row.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        return row;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        VIEWS.add(this);
        applyFeatureState();
    }

    @Override
    protected void onDetachedFromWindow() {
        VIEWS.remove(this);
        stop();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        applyFeatureState();
    }

    /** Runs the clock while the feature is on and the app is on screen, and hides the strip otherwise. */
    private void applyFeatureState() {
        try {
            if (isAttachedToWindow() && getWindowVisibility() == VISIBLE && isFeatureOn()) {
                start();
            } else {
                stop();
                hide();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "PlayerLiveLyricsView applyFeatureState failure", ex);
        }
    }

    private void start() {
        if (running) {
            return;
        }
        running = true;
        // Registering reports the current state at once, which shows the strip if it applies.
        LyricsManager.getInstance().addListener(this);
        handler.removeCallbacks(tick);
        handler.post(tick);
    }

    private void stop() {
        if (!running) {
            return;
        }
        running = false;
        handler.removeCallbacks(tick);
        LyricsManager.getInstance().removeListener(this);
    }

    @Override
    public void onLyricsChanged(LyricsManager.State state, @Nullable Lyrics lyrics) {
        refresh();
    }

    private void onTick() {
        if (!running) {
            return;
        }
        refresh();
        if (running) {
            handler.postDelayed(tick, nextTickDelay());
        }
    }

    private long nextTickDelay() {
        if (!(getParent() instanceof View host) || !host.isShown()) {
            return COLLAPSED_PLAYER_TICK_MS;
        }
        return shown != null && LyricsManager.getInstance().isPlaying() ? PLAYING_TICK_MS : WAITING_TICK_MS;
    }

    private void refresh() {
        try {
            if (!isFeatureOn()) {
                applyFeatureState();
                return;
            }

            StripFrame frame = LyricsPanelInstaller.isLyricsPanelVisible()
                    ? null
                    : LyricsManager.getInstance().getStripFrame();
            if (frame == null) {
                hide();
            } else {
                show(frame);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "PlayerLiveLyricsView refresh failure", ex);
        }
    }

    private void hide() {
        if (getVisibility() != GONE) {
            mainView.animate().cancel();
            setVisibility(GONE);
        }
        shown = null;
    }

    private void show(StripFrame frame) {
        final boolean revealed = getVisibility() != VISIBLE;
        if (revealed) {
            setVisibility(VISIBLE);
        }
        updateTapTarget(revealed);
        applyStyle();

        final StripFrame previous = shown;
        if (frame.equals(previous)) {
            return;
        }
        shown = frame;

        final boolean lineChanged = previous == null || !frame.main().equals(previous.main());
        mainView.setText(frame.main());
        showSecondary(frame.secondary());
        if (lineChanged) {
            fadeIn(frame.instrumental() ? INSTRUMENTAL_ALPHA : 1f);
        } else {
            mainView.setAlpha(frame.instrumental() ? INSTRUMENTAL_ALPHA : 1f);
        }
    }

    /** Only a strip with something to open is clickable, so other taps in the title area are left to the player. */
    private void updateTapTarget(boolean force) {
        if (artworkOverlay) return;
        final long now = SystemClock.uptimeMillis();
        if (!force && now - lastTapTargetCheckUptimeMs < TAP_TARGET_RECHECK_MS) {
            return;
        }
        lastTapTargetCheckUptimeMs = now;

        final boolean canOpen = isFeatureOn() && LyricsPanelInstaller.canOpenLyricsTab();
        if (isClickable() != canOpen) {
            setClickable(canOpen);
        }
    }

    private void showSecondary(@Nullable String text) {
        secondaryView.setText(text == null ? "" : text);
        // An empty text keeps its row, so lines without a second reading do not resize the strip.
        secondaryView.setVisibility(text == null ? GONE : text.isEmpty() ? INVISIBLE : VISIBLE);
    }

    private void fadeIn(float targetAlpha) {
        mainView.animate().cancel();
        mainView.setAlpha(LINE_FADE_FROM_ALPHA);
        mainView.animate().alpha(targetAlpha).setDuration(LINE_FADE_MS).start();
    }

    /** Takes colors, size and typeface from the title and artist next to the strip, as the theme changes them. */
    private void applyStyle() {
        if (titleId == 0) {
            titleId = ResourceUtils.getIdentifier(ResourceType.ID, "title");
            artistId = ResourceUtils.getIdentifier(ResourceType.ID, "artist");
        }
        TextView title = hostText(titleId);
        TextView artist = hostText(artistId);

        final int titleColor = title != null ? title.getCurrentTextColor() : FALLBACK_COLOR;
        final int artistColor = artist != null ? artist.getCurrentTextColor() : titleColor;
        setTextColor(mainView, scaleAlpha(titleColor, MAIN_ALPHA_OF_TITLE));
        setTextColor(secondaryView, artistColor);

        if (artist != null && artist.getTextSize() != styledArtistSizePx) {
            styledArtistSizePx = artist.getTextSize();
            applySizes(styledArtistSizePx);
            mainView.setTypeface(artist.getTypeface(), Typeface.BOLD);
            secondaryView.setTypeface(artist.getTypeface());
        }
    }

    @Nullable
    private TextView hostText(int id) {
        return id != 0 && getParent() instanceof View host && host.findViewById(id) instanceof TextView text
                ? text
                : null;
    }

    private static void setTextColor(TextView row, int color) {
        if (row.getCurrentTextColor() != color) {
            row.setTextColor(color);
        }
    }

    /** The rows shrink to fit one line instead of wrapping, so the strip keeps its height. */
    private void applySizes(float artistSizePx) {
        final float minPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, MIN_TEXT_SP,
                getResources().getDisplayMetrics());
        applyAutoSize(mainView, minPx, artistSizePx * MAIN_SIZE_OF_ARTIST);
        applyAutoSize(secondaryView, minPx, artistSizePx);
    }

    private static void applyAutoSize(TextView row, float minPx, float maxPx) {
        final int min = Math.round(minPx);
        final int max = Math.max(min + 1, Math.round(maxPx));
        row.setAutoSizeTextTypeUniformWithConfiguration(min, max, 1, TypedValue.COMPLEX_UNIT_PX);
    }

    private static int scaleAlpha(int color, float factor) {
        return (color & 0x00FFFFFF) | (Math.round(Color.alpha(color) * factor) << 24);
    }
}
