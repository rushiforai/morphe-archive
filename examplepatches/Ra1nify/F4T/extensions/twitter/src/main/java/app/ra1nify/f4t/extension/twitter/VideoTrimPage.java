package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.media.MediaMuxer;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.VideoView;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Harpy-styled video trim and cover frame picker page using pure Android media APIs.
 */
final class VideoTrimPage implements HarpyPage {

    interface Host {
        void onVideoTrimCancel();

        void onVideoTrimSaved(Uri trimmedUri, Uri coverUri);
    }

    private static final String TAG = "F4THarpy";
    private static final int MIN_CLIP_MS = 1000;
    private static final int FULL_RANGE_TOLERANCE_MS = 200;
    private static final int COVER_JPEG_QUALITY = 90;
    private static final int DEFAULT_BUFFER_SIZE = 1024 * 1024;
    private static final long TICK_INTERVAL_MS = 150L;
    private static final int REQUEST_RECORD_AUDIO = 4211;
    private static final int REQUEST_PICK_AUDIO = 4212;

    private static final ExecutorService TRIM_WORKER = Executors.newSingleThreadExecutor();
    private static final ExecutorService FRAME_WORKER = Executors.newSingleThreadExecutor();

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final Uri sourceUri;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicInteger coverRequestId = new AtomicInteger(0);

    private LinearLayout rootView;
    private ImageView cancelIcon;
    private TextView titleView;
    private FrameLayout saveButton;
    private ImageView saveIcon;
    private FrameLayout previewContainer;
    private VideoView videoView;
    private FrameLayout playBadge;
    private ImageView playBadgeIcon;
    private TextView timeOverlay;
    private FrameLayout loadingOverlay;
    private HarpySpinner spinner;

    private LinearLayout trimCard;
    private TextView trimHeaderLabel;
    private TextView rangeSummaryView;
    private TextView startLabel;
    private TextView startValue;
    private SeekBar startBar;
    private TextView endLabel;
    private TextView endValue;
    private SeekBar endBar;

    private LinearLayout coverCard;
    private TextView coverHeaderLabel;
    private TextView useCoverPill;
    private ImageView coverThumb;
    private TextView coverValue;
    private SeekBar coverBar;

    private LinearLayout audioCard;
    private TextView audioHeaderLabel;
    private TextView audioSummaryView;
    private TextView muteAudioPill;
    private TextView voiceoverPill;
    private TextView pickMusicPill;
    private TextView clearAudioPill;
    private boolean muteOriginal;
    private boolean recordingVoiceover;
    private boolean audioImporting;
    private MediaRecorder voiceRecorder;
    private File activeVoiceoverFile;
    private File replacementAudioFile;
    private String replacementAudioLabel = "";

    private int durationMs;
    private int startMs;
    private int endMs;
    private int coverMs;
    private boolean useCover;
    private boolean prepared;
    private boolean saving;
    private boolean destroyed;
    private boolean updatingSliders;
    private Bitmap coverBitmap;

    private final Runnable playbackTicker = new Runnable() {
        @Override
        public void run() {
            if (destroyed || videoView == null || !prepared) return;
            try {
                int pos = videoView.getCurrentPosition();
                if (videoView.isPlaying() && endMs > startMs && pos >= endMs) {
                    videoView.seekTo(startMs);
                    pos = startMs;
                }
                updateTimeOverlay(pos);
                updatePlayBadge(videoView.isPlaying());
            } catch (Throwable ignored) {
            }
            if (!destroyed) {
                mainHandler.postDelayed(this, TICK_INTERVAL_MS);
            }
        }
    };

    VideoTrimPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx, Uri sourceUri) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = topInsetPx;
        this.sourceUri = sourceUri;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        destroyed = false;

        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        rootView.setBackgroundColor(theme.background);

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        rootView.addView(buildHeader(), new LinearLayout.LayoutParams(-1, -2));

        previewContainer = new FrameLayout(activity);
        previewContainer.setBackground(roundedShape(0xFF0A0A0D, 12f));
        applyRoundedClip(previewContainer, 12f);

        videoView = new VideoView(activity);
        previewContainer.addView(videoView, new FrameLayout.LayoutParams(
                -1, -1, Gravity.CENTER));

        playBadge = new FrameLayout(activity);
        playBadge.setBackground(ovalShape(HarpyTheme.withAlpha(0xFF000000, 0x88)));
        playBadgeIcon = HarpyIcons.create(activity, HarpyIcons.Icon.PLAY, dp(24), Color.WHITE);
        HarpyA11y.decorative(playBadgeIcon);
        playBadge.addView(playBadgeIcon, new FrameLayout.LayoutParams(
                dp(24), dp(24), Gravity.CENTER));
        previewContainer.addView(playBadge, new FrameLayout.LayoutParams(
                dp(52), dp(52), Gravity.CENTER));

        timeOverlay = new TextView(activity);
        timeOverlay.setText("0:00 / 0:00");
        timeOverlay.setTextSize(11 + theme.fontDelta);
        timeOverlay.setTypeface(Fonts.openSans(activity, true));
        timeOverlay.setTextColor(Color.WHITE);
        timeOverlay.setPadding(dp(8), dp(4), dp(8), dp(4));
        timeOverlay.setBackground(roundedShape(HarpyTheme.withAlpha(0xFF000000, 0x99), 8f));
        FrameLayout.LayoutParams timeLp = new FrameLayout.LayoutParams(
                -2, -2, Gravity.BOTTOM | Gravity.START);
        timeLp.leftMargin = dp(10);
        timeLp.bottomMargin = dp(10);
        previewContainer.addView(timeOverlay, timeLp);

        loadingOverlay = new FrameLayout(activity);
        loadingOverlay.setBackgroundColor(HarpyTheme.withAlpha(0xFF000000, 0x88));
        spinner = new HarpySpinner(activity, theme);
        loadingOverlay.addView(spinner, new FrameLayout.LayoutParams(
                dp(36), dp(36), Gravity.CENTER));
        previewContainer.addView(loadingOverlay, new FrameLayout.LayoutParams(-1, -1));

        previewContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!prepared || saving || videoView == null) return;
                togglePlayback();
            }
        });
        HarpyA11y.button(previewContainer, HarpyI18n.t("video_trim.play_pause", "Play or pause"));

        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(-1, 0, 1f);
        previewLp.leftMargin = dp(16);
        previewLp.rightMargin = dp(16);
        previewLp.topMargin = dp(8);
        previewLp.bottomMargin = dp(8);
        rootView.addView(previewContainer, previewLp);

        ScrollView controlsScroll = new ScrollView(activity);
        controlsScroll.setVerticalScrollBarEnabled(false);
        controlsScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout controlsWrap = new LinearLayout(activity);
        controlsWrap.setOrientation(LinearLayout.VERTICAL);
        controlsWrap.setPadding(dp(16), dp(4), dp(16), dp(20));

        trimCard = buildTrimCard();
        controlsWrap.addView(trimCard, new LinearLayout.LayoutParams(-1, -2));

        coverCard = buildCoverCard();
        controlsWrap.addView(coverCard, topMarginParams(10));

        audioCard = buildAudioCard();
        controlsWrap.addView(audioCard, topMarginParams(10));

        controlsScroll.addView(controlsWrap, new ScrollView.LayoutParams(-1, -2));
        rootView.addView(controlsScroll, new LinearLayout.LayoutParams(-1, -2));

        applyThemeStyles();
        updateActionStates();
        setupVideoPlayer();
        return rootView;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(8), dp(8), dp(4));

        FrameLayout cancelBtn = new FrameLayout(activity);
        cancelBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        cancelBtn.setClickable(true);
        cancelBtn.setFocusable(true);
        cancelIcon = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE, dp(22), theme.text);
        HarpyA11y.decorative(cancelIcon);
        cancelBtn.addView(cancelIcon, new FrameLayout.LayoutParams(
                dp(22), dp(22), Gravity.CENTER));
        HarpyA11y.button(cancelBtn, HarpyI18n.t("video_trim.cancel", "Cancel"));
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (saving) return;
                if (host != null) host.onVideoTrimCancel();
            }
        });
        header.addView(cancelBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));

        titleView = new TextView(activity);
        titleView.setText(HarpyI18n.t("video_trim.title", "Trim video"));
        titleView.setTextSize(19 + theme.fontDelta);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(theme.text);
        titleView.setGravity(Gravity.CENTER);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1f));

        saveButton = new FrameLayout(activity);
        saveButton.setBackground(HarpyButtons.rippleSurface(activity, theme, theme.primary,
                0, 0, 20, HarpyTheme.withAlpha(theme.onPrimary, 0x3D)));
        saveButton.setClickable(true);
        saveButton.setFocusable(true);
        saveIcon = HarpyIcons.create(activity, HarpyIcons.Icon.CHECK, dp(20), theme.onPrimary);
        HarpyA11y.decorative(saveIcon);
        saveButton.addView(saveIcon, new FrameLayout.LayoutParams(
                dp(20), dp(20), Gravity.CENTER));
        HarpyA11y.button(saveButton, HarpyI18n.t("video_trim.save", "Save"));
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTrimmedVideo();
            }
        });
        header.addView(saveButton, new LinearLayout.LayoutParams(dp(44), dp(44)));
        return header;
    }

    private LinearLayout buildTrimCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(14));

        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView videoIcon = HarpyIcons.create(activity, HarpyIcons.Icon.VIDEO,
                dp(16), theme.subtext);
        HarpyA11y.decorative(videoIcon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        iconLp.rightMargin = dp(6);
        headerRow.addView(videoIcon, iconLp);

        trimHeaderLabel = new TextView(activity);
        trimHeaderLabel.setText(HarpyI18n.t("video_trim.range", "Clip range"));
        trimHeaderLabel.setTextSize(13 + theme.fontDelta);
        trimHeaderLabel.setTypeface(Fonts.comfortaa(activity, true));
        headerRow.addView(trimHeaderLabel, new LinearLayout.LayoutParams(0, -2, 1f));

        rangeSummaryView = new TextView(activity);
        rangeSummaryView.setText("0:00 - 0:00 (0:00)");
        rangeSummaryView.setTextSize(12 + theme.fontDelta);
        rangeSummaryView.setTypeface(Fonts.openSans(activity, true));
        headerRow.addView(rangeSummaryView, new LinearLayout.LayoutParams(-2, -2));
        card.addView(headerRow);

        startLabel = new TextView(activity);
        startValue = new TextView(activity);
        startBar = new SeekBar(activity);
        card.addView(buildSliderRow(
                startLabel,
                HarpyI18n.t("video_trim.start", "Start"),
                startValue,
                startBar,
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        if (updatingSliders || !prepared || !fromUser) return;
                        int minGap = Math.min(MIN_CLIP_MS, durationMs);
                        int maxStart = Math.max(0, endMs - minGap);
                        int clamped = Math.min(progress, maxStart);
                        if (clamped != progress) {
                            updatingSliders = true;
                            seekBar.setProgress(clamped);
                            updatingSliders = false;
                        }
                        startMs = clamped;
                        updateRangeLabels();
                        seekPreviewQuietly(startMs);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                        pauseIfPlaying();
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                        seekPreviewQuietly(startMs);
                    }
                }), topMarginParams(8));

        endLabel = new TextView(activity);
        endValue = new TextView(activity);
        endBar = new SeekBar(activity);
        card.addView(buildSliderRow(
                endLabel,
                HarpyI18n.t("video_trim.end", "End"),
                endValue,
                endBar,
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        if (updatingSliders || !prepared || !fromUser) return;
                        int minGap = Math.min(MIN_CLIP_MS, durationMs);
                        int minEnd = Math.min(durationMs, startMs + minGap);
                        int clamped = Math.max(progress, minEnd);
                        if (clamped != progress) {
                            updatingSliders = true;
                            seekBar.setProgress(clamped);
                            updatingSliders = false;
                        }
                        endMs = clamped;
                        updateRangeLabels();
                        seekPreviewQuietly(endMs);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                        pauseIfPlaying();
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                        seekPreviewQuietly(endMs);
                    }
                }), topMarginParams(6));

        return card;
    }

    private LinearLayout buildCoverCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(14));

        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView photoIcon = HarpyIcons.create(activity, HarpyIcons.Icon.PHOTO,
                dp(16), theme.subtext);
        HarpyA11y.decorative(photoIcon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        iconLp.rightMargin = dp(6);
        headerRow.addView(photoIcon, iconLp);

        coverHeaderLabel = new TextView(activity);
        coverHeaderLabel.setText(HarpyI18n.t("video_trim.cover", "Cover frame"));
        coverHeaderLabel.setTextSize(13 + theme.fontDelta);
        coverHeaderLabel.setTypeface(Fonts.comfortaa(activity, true));
        headerRow.addView(coverHeaderLabel, new LinearLayout.LayoutParams(0, -2, 1f));

        useCoverPill = new TextView(activity);
        useCoverPill.setText(HarpyI18n.t("video_trim.use_cover", "Use cover"));
        useCoverPill.setTextSize(12 + theme.fontDelta);
        useCoverPill.setTypeface(Fonts.comfortaa(activity, true));
        useCoverPill.setGravity(Gravity.CENTER);
        useCoverPill.setPadding(dp(12), dp(6), dp(12), dp(6));
        useCoverPill.setClickable(true);
        useCoverPill.setFocusable(true);
        useCoverPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!prepared || saving) return;
                useCover = !useCover;
                updateUseCoverPillStyle();
            }
        });
        headerRow.addView(useCoverPill, new LinearLayout.LayoutParams(-2, -2));
        card.addView(headerRow);

        LinearLayout bodyRow = new LinearLayout(activity);
        bodyRow.setOrientation(LinearLayout.HORIZONTAL);
        bodyRow.setGravity(Gravity.CENTER_VERTICAL);

        coverThumb = new ImageView(activity);
        coverThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        coverThumb.setBackground(roundedShape(0xFF141418, 8f));
        applyRoundedClip(coverThumb, 8f);
        bodyRow.addView(coverThumb, new LinearLayout.LayoutParams(dp(64), dp(48)));

        LinearLayout sliderWrap = new LinearLayout(activity);
        sliderWrap.setOrientation(LinearLayout.VERTICAL);

        coverValue = new TextView(activity);
        coverValue.setText("0:00");
        coverValue.setTextSize(12 + theme.fontDelta);
        coverValue.setTypeface(Fonts.openSans(activity, true));
        sliderWrap.addView(coverValue, new LinearLayout.LayoutParams(-2, -2));

        coverBar = new SeekBar(activity);
        coverBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (updatingSliders || !prepared || !fromUser) return;
                coverMs = progress;
                if (coverValue != null) coverValue.setText(formatTime(coverMs));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (!prepared) return;
                requestCoverThumbnail(coverMs);
            }
        });
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(-1, -2);
        barLp.topMargin = dp(2);
        sliderWrap.addView(coverBar, barLp);

        LinearLayout.LayoutParams sliderWrapLp = new LinearLayout.LayoutParams(0, -2, 1f);
        sliderWrapLp.leftMargin = dp(12);
        bodyRow.addView(sliderWrap, sliderWrapLp);

        card.addView(bodyRow, topMarginParams(10));
        return card;
    }

    private LinearLayout buildAudioCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(14));

        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView audioIcon = HarpyIcons.create(activity, HarpyIcons.Icon.VOLUME_ON,
                dp(16), theme.subtext);
        HarpyA11y.decorative(audioIcon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        iconLp.rightMargin = dp(6);
        headerRow.addView(audioIcon, iconLp);

        audioHeaderLabel = new TextView(activity);
        audioHeaderLabel.setText(HarpyI18n.t("video_trim.audio", "Audio"));
        audioHeaderLabel.setTextSize(13 + theme.fontDelta);
        audioHeaderLabel.setTypeface(Fonts.comfortaa(activity, true));
        headerRow.addView(audioHeaderLabel, new LinearLayout.LayoutParams(0, -2, 1f));

        audioSummaryView = new TextView(activity);
        audioSummaryView.setTextSize(11 + theme.fontDelta);
        audioSummaryView.setTypeface(Fonts.openSans(activity, true));
        headerRow.addView(audioSummaryView, new LinearLayout.LayoutParams(-2, -2));
        card.addView(headerRow);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        muteAudioPill = buildAudioPill(HarpyI18n.t("video_trim.mute", "Mute"));
        muteAudioPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!prepared || saving || recordingVoiceover) return;
                muteOriginal = !muteOriginal;
                updateAudioUi();
            }
        });
        row.addView(muteAudioPill, new LinearLayout.LayoutParams(0, -2, 1f));

        voiceoverPill = buildAudioPill(HarpyI18n.t("video_trim.voiceover", "Voiceover"));
        voiceoverPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!prepared || saving || audioImporting) return;
                toggleVoiceover();
            }
        });
        LinearLayout.LayoutParams voLp = new LinearLayout.LayoutParams(0, -2, 1f);
        voLp.leftMargin = dp(8);
        row.addView(voiceoverPill, voLp);

        pickMusicPill = buildAudioPill(HarpyI18n.t("video_trim.music", "Music"));
        pickMusicPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!prepared || saving || audioImporting || recordingVoiceover) return;
                pickReplacementAudio();
            }
        });
        LinearLayout.LayoutParams musicLp = new LinearLayout.LayoutParams(0, -2, 1f);
        musicLp.leftMargin = dp(8);
        row.addView(pickMusicPill, musicLp);
        card.addView(row, topMarginParams(10));

        clearAudioPill = buildAudioPill(HarpyI18n.t("video_trim.clear_audio", "Clear audio"));
        clearAudioPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!prepared || saving || recordingVoiceover) return;
                clearReplacementAudio();
            }
        });
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(-1, -2);
        clearLp.topMargin = dp(8);
        card.addView(clearAudioPill, clearLp);
        return card;
    }

    private TextView buildAudioPill(String label) {
        TextView pill = new TextView(activity);
        pill.setText(label);
        pill.setTextSize(12 + theme.fontDelta);
        pill.setTypeface(Fonts.comfortaa(activity, true));
        pill.setGravity(Gravity.CENTER);
        pill.setSingleLine(true);
        pill.setEllipsize(TextUtils.TruncateAt.END);
        pill.setPadding(dp(10), dp(8), dp(10), dp(8));
        pill.setClickable(true);
        pill.setFocusable(true);
        return pill;
    }

    private void updateAudioUi() {
        if (audioSummaryView != null) {
            String summary;
            if (recordingVoiceover) {
                summary = HarpyI18n.t("video_trim.recording", "recording...");
            } else if (audioImporting) {
                summary = HarpyI18n.t("video_trim.audio_importing", "loading audio...");
            } else if (replacementAudioFile != null) {
                String label = replacementAudioLabel != null && !replacementAudioLabel.isEmpty()
                        ? replacementAudioLabel
                        : HarpyI18n.t("video_trim.audio_replacement", "replacement audio");
                summary = HarpyI18n.tf("video_trim.using_audio", "using %s", label);
            } else if (muteOriginal) {
                summary = HarpyI18n.t("video_trim.original_muted", "original muted");
            } else {
                summary = HarpyI18n.t("video_trim.original_audio", "original audio");
            }
            audioSummaryView.setText(summary);
            audioSummaryView.setTextColor(replacementAudioFile != null || muteOriginal
                    ? theme.primary : theme.subtext);
        }
        if (muteAudioPill != null) {
            boolean active = muteOriginal && replacementAudioFile == null;
            styleAudioPill(muteAudioPill, active);
            muteAudioPill.setText(muteOriginal
                    ? HarpyI18n.t("video_trim.muted", "Muted \u2713")
                    : HarpyI18n.t("video_trim.mute", "Mute"));
        }
        if (voiceoverPill != null) {
            voiceoverPill.setText(recordingVoiceover
                    ? HarpyI18n.t("video_trim.stop_voiceover", "Stop recording")
                    : HarpyI18n.t("video_trim.voiceover", "Voiceover"));
            styleAudioPill(voiceoverPill, recordingVoiceover);
        }
        if (pickMusicPill != null) {
            boolean active = replacementAudioFile != null
                    && HarpyI18n.t("video_trim.voiceover_label", "voiceover")
                    .equals(replacementAudioLabel);
            styleAudioPill(pickMusicPill, active);
        }
        boolean ready = prepared && !saving;
        if (muteAudioPill != null) muteAudioPill.setEnabled(ready && !recordingVoiceover);
        if (pickMusicPill != null) {
            pickMusicPill.setEnabled(ready && !audioImporting && !recordingVoiceover);
        }
        if (clearAudioPill != null) {
            boolean hasAudioChange = replacementAudioFile != null || muteOriginal;
            clearAudioPill.setEnabled(ready && hasAudioChange && !recordingVoiceover
                    && !audioImporting);
            clearAudioPill.setAlpha(hasAudioChange ? 1f : 0.5f);
            styleAudioPill(clearAudioPill, false);
        }
    }

    private void styleAudioPill(TextView pill, boolean active) {
        if (pill == null) return;
        pill.setTextColor(active ? theme.onPrimary : theme.text);
        pill.setBackground(HarpyButtons.rippleSurface(activity, theme,
                active ? theme.primary : HarpyTheme.withAlpha(theme.text, 0x10),
                active ? 0 : HarpyTheme.withAlpha(theme.divider, 0x55),
                active ? 0 : Math.max(1, dp(1)), 12,
                HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        HarpyA11y.tab(pill, pill.getText(), active);
    }

    private void toggleVoiceover() {
        if (recordingVoiceover) {
            stopVoiceoverRecording(true);
            return;
        }
        if (Build.VERSION.SDK_INT >= 23 && activity.checkSelfPermission(
                android.Manifest.permission.RECORD_AUDIO)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(
                    new String[] { android.Manifest.permission.RECORD_AUDIO },
                    REQUEST_RECORD_AUDIO);
            return;
        }
        startVoiceoverRecording();
    }

    private void startVoiceoverRecording() {
        if (recordingVoiceover || destroyed) return;
        File out = new File(activity.getCacheDir(),
                "harpy_voiceover_" + System.currentTimeMillis() + ".m4a");
        MediaRecorder recorder = null;
        try {
            recorder = new MediaRecorder();
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setAudioEncodingBitRate(96000);
            recorder.setAudioSamplingRate(44100);
            recorder.setOutputFile(out.getAbsolutePath());
            recorder.prepare();
            recorder.start();
            voiceRecorder = recorder;
            activeVoiceoverFile = out;
            recordingVoiceover = true;
            replacementAudioLabel = HarpyI18n.t("video_trim.voiceover_label", "voiceover");
            updateAudioUi();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("video_trim.voiceover_started", "recording voiceover..."), false);
        } catch (Throwable t) {
            Log.w(TAG, "voiceover record start failed", t);
            if (recorder != null) {
                try {
                    recorder.release();
                } catch (Throwable ignored) {
                }
            }
            deleteQuietly(out);
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("video_trim.voiceover_failed", "could not record voiceover"), false);
        }
    }

    private void stopVoiceoverRecording(boolean keep) {
        MediaRecorder recorder = voiceRecorder;
        voiceRecorder = null;
        File out = activeVoiceoverFile;
        activeVoiceoverFile = null;
        boolean ok = false;
        try {
            if (recorder != null) {
                recorder.stop();
                ok = true;
            }
        } catch (Throwable ignored) {
            ok = false;
        } finally {
            if (recorder != null) {
                try {
                    recorder.release();
                } catch (Throwable ignored) {
                }
            }
        }
        recordingVoiceover = false;
        if (keep && ok && out != null && out.exists() && out.length() > 0L) {
            deleteReplacementFile();
            replacementAudioFile = out;
            replacementAudioLabel = HarpyI18n.t("video_trim.voiceover_label", "voiceover");
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("video_trim.voiceover_saved", "voiceover ready"), false);
        } else if (out != null) {
            deleteQuietly(out);
            if (keep) {
                HarpyToast.show(activity, theme,
                        HarpyI18n.t("video_trim.voiceover_failed",
                                "could not record voiceover"), false);
            }
        }
        updateAudioUi();
    }

    private void pickReplacementAudio() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("audio/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivityForResult(intent, REQUEST_PICK_AUDIO);
        } catch (Throwable ignored) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("video_trim.audio_pick_failed", "no audio picker available"), false);
        }
    }

    private void clearReplacementAudio() {
        deleteReplacementFile();
        replacementAudioFile = null;
        replacementAudioLabel = "";
        muteOriginal = false;
        updateAudioUi();
    }

    private void deleteReplacementFile() {
        if (replacementAudioFile != null) {
            String name = replacementAudioFile.getName();
            if (name.startsWith("harpy_voiceover_") || name.startsWith("harpy_audio_src_")) {
                deleteQuietly(replacementAudioFile);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        if (requestCode != REQUEST_RECORD_AUDIO) return;
        boolean granted = grantResults != null && grantResults.length > 0
                && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED;
        if (granted) {
            startVoiceoverRecording();
        } else {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("video_trim.mic_permission", "microphone permission required"),
                    false);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_PICK_AUDIO) return;
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        String mime = null;
        try {
            mime = activity.getContentResolver().getType(uri);
        } catch (Throwable ignored) {
        }
        if (mime != null && !mime.startsWith("audio/")) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("video_trim.audio_invalid", "choose an audio file"), false);
            return;
        }
        String label = HarpyI18n.t("video_trim.music_label", "music");
        try {
            Cursor cursor = activity.getContentResolver().query(uri, null, null, null, null);
            if (cursor != null) {
                try {
                    int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (cursor.moveToFirst() && idx >= 0) {
                        String name = cursor.getString(idx);
                        if (name != null && !name.trim().isEmpty()) {
                            label = name.trim();
                            if (label.length() > 28) label = label.substring(0, 28) + "\u2026";
                        }
                    }
                } finally {
                    cursor.close();
                }
            }
        } catch (Throwable ignored) {
        }
        final String finalLabel = label;
        audioImporting = true;
        updateAudioUi();
        TRIM_WORKER.execute(new Runnable() {
            @Override
            public void run() {
                final File copied = copyAudioToCache(uri);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        audioImporting = false;
                        if (destroyed) {
                            deleteQuietly(copied);
                            return;
                        }
                        if (copied == null) {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("video_trim.audio_invalid",
                                            "choose an audio file"), false);
                            updateAudioUi();
                            return;
                        }
                        deleteReplacementFile();
                        replacementAudioFile = copied;
                        replacementAudioLabel = finalLabel;
                        updateAudioUi();
                    }
                });
            }
        });
    }

    private File copyAudioToCache(Uri uri) {
        InputStream in = null;
        FileOutputStream out = null;
        File dest = new File(activity.getCacheDir(),
                "harpy_audio_src_" + System.currentTimeMillis() + ".audio");
        try {
            ContentResolver resolver = activity.getContentResolver();
            in = resolver != null ? resolver.openInputStream(uri) : null;
            if (in == null) return null;
            out = new FileOutputStream(dest);
            byte[] buf = new byte[16 * 1024];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            out.flush();
            return dest.length() > 0L ? dest : null;
        } catch (Throwable t) {
            Log.w(TAG, "copyAudioToCache failed", t);
            deleteQuietly(dest);
            return null;
        } finally {
            closeQuietly(in);
            closeQuietly(out);
        }
    }

    private View buildSliderRow(TextView labelView, String labelText, TextView valueView,
                                SeekBar seekBar, SeekBar.OnSeekBarChangeListener listener) {
        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);

        LinearLayout textRow = new LinearLayout(activity);
        textRow.setOrientation(LinearLayout.HORIZONTAL);
        textRow.setGravity(Gravity.CENTER_VERTICAL);

        labelView.setText(labelText);
        labelView.setTextSize(12 + theme.fontDelta);
        labelView.setTypeface(Fonts.openSans(activity, false));
        textRow.addView(labelView, new LinearLayout.LayoutParams(0, -2, 1f));

        valueView.setText("0:00");
        valueView.setTextSize(12 + theme.fontDelta);
        valueView.setTypeface(Fonts.openSans(activity, true));
        textRow.addView(valueView, new LinearLayout.LayoutParams(-2, -2));

        wrap.addView(textRow);

        seekBar.setOnSeekBarChangeListener(listener);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(-1, -2);
        barLp.topMargin = dp(2);
        wrap.addView(seekBar, barLp);
        return wrap;
    }

    private void setupVideoPlayer() {
        if (sourceUri == null) {
            setLoading(false);
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("video_trim.load_failed", "Failed to load video"), false);
            return;
        }
        setLoading(true);
        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                if (destroyed) return;
                prepared = true;
                durationMs = Math.max(0, mp.getDuration());
                startMs = 0;
                endMs = durationMs;
                coverMs = 0;

                updatingSliders = true;
                int safeMax = Math.max(1, durationMs);
                if (startBar != null) {
                    startBar.setMax(safeMax);
                    startBar.setProgress(0);
                }
                if (endBar != null) {
                    endBar.setMax(safeMax);
                    endBar.setProgress(durationMs);
                }
                if (coverBar != null) {
                    coverBar.setMax(safeMax);
                    coverBar.setProgress(0);
                }
                updatingSliders = false;

                setLoading(false);
                updateRangeLabels();
                updateTimeOverlay(0);
                updateActionStates();
                if (coverValue != null) coverValue.setText(formatTime(coverMs));
                requestCoverThumbnail(0);

                try {
                    videoView.seekTo(0);
                } catch (Throwable ignored) {
                }
                updatePlayBadge(false);
                mainHandler.removeCallbacks(playbackTicker);
                mainHandler.post(playbackTicker);
            }
        });
        videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                if (destroyed || !prepared) return;
                seekPreviewQuietly(startMs);
                updatePlayBadge(false);
            }
        });
        videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mp, int what, int extra) {
                if (destroyed) return true;
                setLoading(false);
                prepared = false;
                updateActionStates();
                HarpyToast.show(activity, theme,
                        HarpyI18n.t("video_trim.load_failed", "Failed to load video"), false);
                return true;
            }
        });
        try {
            videoView.setVideoURI(sourceUri);
        } catch (Throwable t) {
            Log.w(TAG, "setVideoURI failed: " + sourceUri, t);
            setLoading(false);
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("video_trim.load_failed", "Failed to load video"), false);
        }
    }

    private void togglePlayback() {
        try {
            if (videoView.isPlaying()) {
                videoView.pause();
                updatePlayBadge(false);
            } else {
                int pos = videoView.getCurrentPosition();
                if (pos < startMs || pos >= endMs - 100) {
                    videoView.seekTo(startMs);
                }
                videoView.start();
                updatePlayBadge(true);
            }
        } catch (Throwable ignored) {
        }
    }

    private void pauseIfPlaying() {
        if (videoView == null) return;
        try {
            if (videoView.isPlaying()) {
                videoView.pause();
                updatePlayBadge(false);
            }
        } catch (Throwable ignored) {
        }
    }

    private void seekPreviewQuietly(int targetMs) {
        if (videoView == null || !prepared) return;
        try {
            videoView.seekTo(Math.max(0, Math.min(durationMs, targetMs)));
            updateTimeOverlay(targetMs);
        } catch (Throwable ignored) {
        }
    }

    private void requestCoverThumbnail(final int frameTimeMs) {
        final int requestId = coverRequestId.incrementAndGet();
        final Uri uri = sourceUri;
        FRAME_WORKER.execute(new Runnable() {
            @Override
            public void run() {
                if (destroyed || requestId != coverRequestId.get()) return;
                Bitmap frame = extractCoverFrame(uri, frameTimeMs);
                final Bitmap result = frame;
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed || requestId != coverRequestId.get()) {
                            recycleSafely(result);
                            return;
                        }
                        if (result == null) return;
                        Bitmap prev = coverBitmap;
                        coverBitmap = result;
                        if (coverThumb != null) coverThumb.setImageBitmap(result);
                        if (prev != null && prev != result) recycleSafely(prev);
                    }
                });
            }
        });
    }

    private Bitmap extractCoverFrame(Uri uri, int timeMs) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(activity, uri);
            return retriever.getFrameAtTime(
                    Math.max(0L, timeMs) * 1000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
        } catch (Throwable t) {
            Log.w(TAG, "extractCoverFrame failed at " + timeMs + "ms", t);
            return null;
        } finally {
            try {
                retriever.release();
            } catch (Throwable ignored) {
            }
        }
    }

    private void saveTrimmedVideo() {
        if (!prepared || saving || sourceUri == null) return;
        if (recordingVoiceover || audioImporting) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("video_trim.audio_busy",
                            "finish recording or loading audio first"), false);
            return;
        }
        pauseIfPlaying();
        saving = true;
        setLoading(true);
        updateActionStates();

        final Uri inputUri = sourceUri;
        final int clipStartMs = startMs;
        final int clipEndMs = endMs;
        final int totalMs = durationMs;
        final boolean wantCover = useCover;
        final int chosenCoverMs = coverMs;
        final boolean muteCopy = muteOriginal;
        final File replacementCopy = replacementAudioFile;

        TRIM_WORKER.execute(new Runnable() {
            @Override
            public void run() {
                Uri coverOutUri = null;
                if (wantCover) {
                    Bitmap frame = extractCoverFrame(inputUri, chosenCoverMs);
                    if (frame != null) {
                        File coverFile = writeCoverJpeg(frame);
                        recycleSafely(frame);
                        if (coverFile != null) {
                            coverOutUri = Uri.fromFile(coverFile);
                        }
                    }
                }

                boolean fullRange = totalMs <= 0
                        || (clipStartMs <= FULL_RANGE_TOLERANCE_MS
                        && clipEndMs >= totalMs - FULL_RANGE_TOLERANCE_MS);
                boolean audioChange = muteCopy || replacementCopy != null;

                Uri resultUri = inputUri;
                String toastMessage = null;
                if (fullRange && !audioChange) {
                    toastMessage = HarpyI18n.t("video_trim.full_range",
                            "Full video selected, original kept");
                } else {
                    File trimmedFile = trimVideoToCache(inputUri, clipStartMs, clipEndMs,
                            muteCopy, replacementCopy);
                    if (trimmedFile != null && trimmedFile.exists() && trimmedFile.length() > 0L) {
                        resultUri = Uri.fromFile(trimmedFile);
                        if (fullRange) {
                            toastMessage = HarpyI18n.t("video_trim.audio_updated",
                                    "Audio updated");
                        }
                    } else {
                        resultUri = inputUri;
                        toastMessage = HarpyI18n.t(fullRange
                                        ? "video_trim.audio_fallback"
                                        : "video_trim.trim_fallback",
                                fullRange
                                        ? "Could not update audio, original kept"
                                        : "Could not trim video, original kept");
                    }
                }

                final Uri finalVideoUri = resultUri;
                final Uri finalCoverUri = coverOutUri;
                final String finalToast = toastMessage;
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        saving = false;
                        if (destroyed) return;
                        setLoading(false);
                        updateActionStates();
                        if (finalToast != null) {
                            HarpyToast.show(activity, theme, finalToast, false);
                        }
                        if (host != null) {
                            host.onVideoTrimSaved(finalVideoUri, finalCoverUri);
                        }
                    }
                });
            }
        });
    }

    private File writeCoverJpeg(Bitmap bitmap) {
        File outFile = new File(activity.getCacheDir(),
                "harpy_cover_" + System.currentTimeMillis() + ".jpg");
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(outFile);
            boolean ok = bitmap.compress(Bitmap.CompressFormat.JPEG, COVER_JPEG_QUALITY, fos);
            fos.flush();
            if (ok && outFile.exists() && outFile.length() > 0L) {
                return outFile;
            }
            if (outFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                outFile.delete();
            }
            return null;
        } catch (Throwable t) {
            Log.w(TAG, "writeCoverJpeg failed", t);
            if (outFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                outFile.delete();
            }
            return null;
        } finally {
            closeQuietly(fos);
        }
    }

    private File trimVideoToCache(Uri uri, int clipStartMs, int clipEndMs,
                                 boolean muteOriginalAudio, File replacementAudio) {
        File tempSource = null;
        File outputFile = new File(activity.getCacheDir(),
                "harpy_trimmed_" + System.currentTimeMillis() + ".mp4");
        MediaExtractor extractor = null;
        MediaExtractor replacementExtractor = null;
        MediaMuxer muxer = null;
        boolean muxerStarted = false;
        try {
            String sourcePath = resolveLocalFilePath(uri);
            if (sourcePath == null) {
                tempSource = copyUriToTempFile(uri);
                if (tempSource == null) return null;
                sourcePath = tempSource.getAbsolutePath();
            }

            extractor = new MediaExtractor();
            extractor.setDataSource(sourcePath);

            int videoTrackIndex = -1;
            int audioTrackIndex = -1;
            MediaFormat videoFormat = null;
            MediaFormat audioFormat = null;

            int trackCount = extractor.getTrackCount();
            for (int i = 0; i < trackCount; i++) {
                MediaFormat format = extractor.getTrackFormat(i);
                String mime = format.getString(MediaFormat.KEY_MIME);
                if (mime == null) continue;
                if (videoTrackIndex < 0 && mime.startsWith("video/")) {
                    videoTrackIndex = i;
                    videoFormat = format;
                } else if (audioTrackIndex < 0 && mime.startsWith("audio/")) {
                    audioTrackIndex = i;
                    audioFormat = format;
                }
            }

            if (videoTrackIndex < 0 && audioTrackIndex < 0 && replacementAudio == null) return null;

            int replacementAudioTrackIndex = -1;
            MediaFormat replacementAudioFormat = null;
            if (replacementAudio != null && replacementAudio.exists()) {
                try {
                    replacementExtractor = new MediaExtractor();
                    replacementExtractor.setDataSource(replacementAudio.getAbsolutePath());
                    int repCount = replacementExtractor.getTrackCount();
                    for (int i = 0; i < repCount; i++) {
                        MediaFormat fmt = replacementExtractor.getTrackFormat(i);
                        String mime = fmt != null ? fmt.getString(MediaFormat.KEY_MIME) : null;
                        if (mime != null && mime.startsWith("audio/")) {
                            replacementAudioTrackIndex = i;
                            replacementAudioFormat = fmt;
                            break;
                        }
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "replacement audio unreadable", t);
                }
            }
            boolean useReplacementAudio = replacementExtractor != null
                    && replacementAudioTrackIndex >= 0 && replacementAudioFormat != null;
            boolean useOriginalAudio = !muteOriginalAudio && !useReplacementAudio
                    && audioTrackIndex >= 0 && audioFormat != null;
            if (videoTrackIndex < 0 && !useOriginalAudio && !useReplacementAudio) {
                deleteQuietly(outputFile);
                return null;
            }

            muxer = new MediaMuxer(outputFile.getAbsolutePath(),
                    MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);

            int rotation = readVideoRotation(sourcePath);
            if (rotation != 0) {
                muxer.setOrientationHint(rotation);
            }

            int muxVideoTrack = videoTrackIndex >= 0 ? muxer.addTrack(videoFormat) : -1;
            int muxAudioTrack = -1;
            if (useOriginalAudio) {
                muxAudioTrack = muxer.addTrack(audioFormat);
            } else if (useReplacementAudio) {
                muxAudioTrack = muxer.addTrack(replacementAudioFormat);
            }
            muxer.start();
            muxerStarted = true;

            long startUs = Math.max(0L, clipStartMs) * 1000L;
            long endUs = Math.max(startUs + 1000L, clipEndMs * 1000L);
            long baseUs = startUs;
            int writtenSamples = 0;

            if (videoTrackIndex >= 0) {
                int maxSize = readMaxInputSize(videoFormat);
                ByteBuffer buffer = ByteBuffer.allocate(maxSize);
                MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();

                extractor.selectTrack(videoTrackIndex);
                extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC);

                long firstPtsUs = -1L;
                long lastWrittenPtsUs = -1L;
                while (true) {
                    buffer.clear();
                    int sampleSize = extractor.readSampleData(buffer, 0);
                    if (sampleSize < 0) break;
                    long sampleTimeUs = extractor.getSampleTime();
                    if (sampleTimeUs > endUs) break;

                    if (firstPtsUs < 0L) {
                        firstPtsUs = sampleTimeUs;
                        baseUs = firstPtsUs;
                    }
                    long relPtsUs = Math.max(0L, sampleTimeUs - baseUs);
                    if (lastWrittenPtsUs >= 0L && relPtsUs < lastWrittenPtsUs) {
                        relPtsUs = lastWrittenPtsUs;
                    }
                    info.offset = 0;
                    info.size = sampleSize;
                    info.presentationTimeUs = relPtsUs;
                    info.flags = mapSampleFlags(extractor.getSampleFlags());
                    muxer.writeSampleData(muxVideoTrack, buffer, info);
                    lastWrittenPtsUs = relPtsUs;
                    writtenSamples++;
                    extractor.advance();
                }
                extractor.unselectTrack(videoTrackIndex);
            }

            if (useOriginalAudio && muxAudioTrack >= 0) {
                int maxSize = readMaxInputSize(audioFormat);
                ByteBuffer buffer = ByteBuffer.allocate(maxSize);
                MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();

                extractor.selectTrack(audioTrackIndex);
                extractor.seekTo(baseUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC);

                long lastWrittenPtsUs = -1L;
                while (true) {
                    buffer.clear();
                    int sampleSize = extractor.readSampleData(buffer, 0);
                    if (sampleSize < 0) break;
                    long sampleTimeUs = extractor.getSampleTime();
                    if (sampleTimeUs > endUs) break;
                    if (sampleTimeUs < baseUs) {
                        extractor.advance();
                        continue;
                    }
                    long relPtsUs = Math.max(0L, sampleTimeUs - baseUs);
                    if (lastWrittenPtsUs >= 0L && relPtsUs < lastWrittenPtsUs) {
                        relPtsUs = lastWrittenPtsUs;
                    }
                    info.offset = 0;
                    info.size = sampleSize;
                    info.presentationTimeUs = relPtsUs;
                    info.flags = mapSampleFlags(extractor.getSampleFlags());
                    muxer.writeSampleData(muxAudioTrack, buffer, info);
                    lastWrittenPtsUs = relPtsUs;
                    writtenSamples++;
                    extractor.advance();
                }
                extractor.unselectTrack(audioTrackIndex);
            } else if (useReplacementAudio && muxAudioTrack >= 0) {
                int maxSize = readMaxInputSize(replacementAudioFormat);
                ByteBuffer buffer = ByteBuffer.allocate(maxSize);
                MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
                long clipDurationUs = Math.max(1000L, endUs - baseUs);

                replacementExtractor.selectTrack(replacementAudioTrackIndex);
                replacementExtractor.seekTo(0L, MediaExtractor.SEEK_TO_CLOSEST_SYNC);

                long lastWrittenPtsUs = -1L;
                while (true) {
                    buffer.clear();
                    int sampleSize = replacementExtractor.readSampleData(buffer, 0);
                    if (sampleSize < 0) break;
                    long sampleTimeUs = replacementExtractor.getSampleTime();
                    if (sampleTimeUs < 0L) {
                        replacementExtractor.advance();
                        continue;
                    }
                    if (sampleTimeUs > clipDurationUs) break;
                    long relPtsUs = Math.max(0L, sampleTimeUs);
                    if (lastWrittenPtsUs >= 0L && relPtsUs < lastWrittenPtsUs) {
                        relPtsUs = lastWrittenPtsUs;
                    }
                    info.offset = 0;
                    info.size = sampleSize;
                    info.presentationTimeUs = relPtsUs;
                    info.flags = mapSampleFlags(replacementExtractor.getSampleFlags());
                    muxer.writeSampleData(muxAudioTrack, buffer, info);
                    lastWrittenPtsUs = relPtsUs;
                    writtenSamples++;
                    replacementExtractor.advance();
                }
                replacementExtractor.unselectTrack(replacementAudioTrackIndex);
            }

            if (writtenSamples == 0) {
                deleteQuietly(outputFile);
                return null;
            }
            muxer.stop();
            muxerStarted = false;
            return outputFile.length() > 0L ? outputFile : null;
        } catch (Throwable t) {
            Log.w(TAG, "trimVideoToCache failed", t);
            deleteQuietly(outputFile);
            return null;
        } finally {
            if (extractor != null) {
                try {
                    extractor.release();
                } catch (Throwable ignored) {
                }
            }
            if (replacementExtractor != null) {
                try {
                    replacementExtractor.release();
                } catch (Throwable ignored) {
                }
            }
            if (muxer != null) {
                if (muxerStarted) {
                    try {
                        muxer.stop();
                    } catch (Throwable ignored) {
                    }
                }
                try {
                    muxer.release();
                } catch (Throwable ignored) {
                }
            }
            deleteQuietly(tempSource);
        }
    }

    private static int readMaxInputSize(MediaFormat format) {
        if (format != null && format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
            try {
                int size = format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE);
                if (size > 0) return Math.max(size, 64 * 1024);
            } catch (Throwable ignored) {
            }
        }
        return DEFAULT_BUFFER_SIZE;
    }

    private static int mapSampleFlags(int extractorFlags) {
        int flags = 0;
        if ((extractorFlags & MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
            flags |= MediaCodec.BUFFER_FLAG_KEY_FRAME;
        }
        if ((extractorFlags & MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME) != 0) {
            flags |= MediaCodec.BUFFER_FLAG_PARTIAL_FRAME;
        }
        return flags;
    }

    private static int readVideoRotation(String path) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(path);
            String value = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
            if (value != null && !value.isEmpty()) {
                return Integer.parseInt(value.trim());
            }
        } catch (Throwable ignored) {
        } finally {
            try {
                retriever.release();
            } catch (Throwable ignored) {
            }
        }
        return 0;
    }

    private static String resolveLocalFilePath(Uri uri) {
        if (uri == null) return null;
        String scheme = uri.getScheme();
        if (scheme == null || "file".equalsIgnoreCase(scheme)) {
            String path = uri.getPath();
            if (path != null && new File(path).canRead()) {
                return path;
            }
        }
        return null;
    }

    private File copyUriToTempFile(Uri uri) {
        InputStream in = null;
        FileOutputStream out = null;
        File tempFile = new File(activity.getCacheDir(),
                "harpy_trim_src_" + System.currentTimeMillis() + ".mp4");
        try {
            String scheme = uri.getScheme();
            if (scheme == null || "file".equalsIgnoreCase(scheme)) {
                in = new FileInputStream(uri.getPath());
            } else {
                ContentResolver resolver = activity.getContentResolver();
                in = resolver != null ? resolver.openInputStream(uri) : null;
            }
            if (in == null) return null;
            out = new FileOutputStream(tempFile);
            byte[] buf = new byte[16 * 1024];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            out.flush();
            return tempFile.length() > 0L ? tempFile : null;
        } catch (Throwable t) {
            Log.w(TAG, "copyUriToTempFile failed: " + uri, t);
            deleteQuietly(tempFile);
            return null;
        } finally {
            closeQuietly(in);
            closeQuietly(out);
        }
    }

    private void updateRangeLabels() {
        int clipLen = Math.max(0, endMs - startMs);
        if (startValue != null) startValue.setText(formatTime(startMs));
        if (endValue != null) endValue.setText(formatTime(endMs));
        if (rangeSummaryView != null) {
            rangeSummaryView.setText(formatTime(startMs) + " - "
                    + formatTime(endMs) + " (" + formatTime(clipLen) + ")");
        }
    }

    private void updateTimeOverlay(int currentMs) {
        if (timeOverlay == null) return;
        int clamped = Math.max(0, Math.min(durationMs, currentMs));
        timeOverlay.setText(formatTime(clamped) + " / " + formatTime(durationMs));
    }

    private void updatePlayBadge(boolean playing) {
        if (playBadge == null || playBadgeIcon == null) return;
        HarpyIcons.setIcon(playBadgeIcon,
                playing ? HarpyIcons.Icon.PAUSE : HarpyIcons.Icon.PLAY,
                dp(24), Color.WHITE);
        playBadge.setAlpha(playing ? 0.35f : 1f);
    }

    private void applyThemeStyles() {
        if (rootView != null) rootView.setBackgroundColor(theme.background);
        if (cancelIcon != null) HarpyIcons.setColor(cancelIcon, theme.text);
        if (titleView != null) titleView.setTextColor(theme.text);
        if (saveButton != null) {
            saveButton.setBackground(HarpyButtons.rippleSurface(activity, theme, theme.primary,
                    0, 0, 20, HarpyTheme.withAlpha(theme.onPrimary, 0x3D)));
        }
        if (saveIcon != null) HarpyIcons.setColor(saveIcon, theme.onPrimary);
        if (spinner != null) spinner.setTheme(theme);

        if (trimCard != null) trimCard.setBackground(roundedShape(theme.card, 12f));
        if (trimHeaderLabel != null) trimHeaderLabel.setTextColor(theme.subtext);
        if (rangeSummaryView != null) rangeSummaryView.setTextColor(theme.primary);
        if (startLabel != null) startLabel.setTextColor(theme.text);
        if (startValue != null) startValue.setTextColor(theme.primary);
        if (endLabel != null) endLabel.setTextColor(theme.text);
        if (endValue != null) endValue.setTextColor(theme.primary);

        if (coverCard != null) coverCard.setBackground(roundedShape(theme.card, 12f));
        if (coverHeaderLabel != null) coverHeaderLabel.setTextColor(theme.subtext);
        if (coverValue != null) coverValue.setTextColor(theme.primary);

        styleSeekBar(startBar);
        styleSeekBar(endBar);
        styleSeekBar(coverBar);
        if (audioCard != null) audioCard.setBackground(roundedShape(theme.card, 12f));
        if (audioHeaderLabel != null) audioHeaderLabel.setTextColor(theme.subtext);
        if (audioSummaryView != null) audioSummaryView.setTextColor(theme.subtext);
        updateUseCoverPillStyle();
        updateAudioUi();
    }

    private void updateUseCoverPillStyle() {
        if (useCoverPill == null) return;
        if (useCover) {
            useCoverPill.setTextColor(theme.onPrimary);
            useCoverPill.setBackground(HarpyButtons.rippleSurface(activity, theme, theme.primary,
                    0, 0, 16, HarpyTheme.withAlpha(theme.onPrimary, 0x3D)));
        } else {
            useCoverPill.setTextColor(theme.text);
            useCoverPill.setBackground(HarpyButtons.rippleSurface(activity, theme,
                    Color.TRANSPARENT, HarpyTheme.withAlpha(theme.divider, 0x66),
                    Math.max(1, dp(1)), 16,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        }
        HarpyA11y.tab(useCoverPill, useCoverPill.getText(), useCover);
    }

    private void styleSeekBar(SeekBar bar) {
        if (bar == null) return;
        bar.setProgressTintList(ColorStateList.valueOf(theme.primary));
        bar.setThumbTintList(ColorStateList.valueOf(theme.primary));
        bar.setProgressBackgroundTintList(
                ColorStateList.valueOf(HarpyTheme.withAlpha(theme.text, 0x33)));
    }

    private void setLoading(boolean value) {
        if (loadingOverlay != null) {
            loadingOverlay.setVisibility(value ? View.VISIBLE : View.GONE);
        }
    }

    private void updateActionStates() {
        boolean ready = prepared && !saving;
        HarpyButtons.setEnabled(saveButton, ready);
        HarpyButtons.setEnabled(useCoverPill, ready);
        if (startBar != null) startBar.setEnabled(ready);
        if (endBar != null) endBar.setEnabled(ready);
        if (coverBar != null) coverBar.setEnabled(ready);
        updateAudioUi();
    }

    private static String formatTime(int ms) {
        int totalSec = Math.max(0, ms / 1000);
        int hours = totalSec / 3600;
        int minutes = (totalSec % 3600) / 60;
        int seconds = totalSec % 60;
        if (hours > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.US, "%d:%02d", minutes, seconds);
    }

    @Override
    public void onHide() {
        pauseIfPlaying();
        mainHandler.removeCallbacks(playbackTicker);
    }

    @Override
    public void onShow() {
        if (!destroyed && prepared) {
            mainHandler.removeCallbacks(playbackTicker);
            mainHandler.post(playbackTicker);
        }
    }

    @Override
    public boolean onBackPressed() {
        if (saving) return true;
        if (host != null) {
            host.onVideoTrimCancel();
            return true;
        }
        return false;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        this.theme = newTheme;
        applyThemeStyles();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        coverRequestId.incrementAndGet();
        mainHandler.removeCallbacks(playbackTicker);
        if (recordingVoiceover && voiceRecorder != null) {
            try {
                voiceRecorder.stop();
            } catch (Throwable ignored) {
            }
        }
        if (voiceRecorder != null) {
            try {
                voiceRecorder.release();
            } catch (Throwable ignored) {
            }
            voiceRecorder = null;
        }
        recordingVoiceover = false;
        deleteQuietly(activeVoiceoverFile);
        activeVoiceoverFile = null;
        deleteReplacementFile();
        replacementAudioFile = null;
        if (videoView != null) {
            try {
                videoView.stopPlayback();
            } catch (Throwable ignored) {
            }
        }
        if (coverThumb != null) coverThumb.setImageBitmap(null);
        recycleSafely(coverBitmap);
        coverBitmap = null;
    }

    private GradientDrawable roundedShape(int color, float radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private GradientDrawable ovalShape(int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(color);
        return gd;
    }

    private void applyRoundedClip(View view, final float radiusDp) {
        final float radiusPx = dp(radiusDp);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radiusPx);
            }
        });
        view.setClipToOutline(true);
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(dpValue);
        return lp;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    private static void recycleSafely(Bitmap bitmap) {
        if (bitmap != null && !bitmap.isRecycled()) {
            try {
                bitmap.recycle();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            try {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void closeQuietly(Closeable closeable) {
        if (closeable == null) return;
        try {
            closeable.close();
        } catch (Throwable ignored) {
        }
    }
}
