// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketMusicSpooferDialog.java
// Java / Android API 26+ / Interactive Live Now Playing Auto-Sync & Custom Music Spoofer bottom sheet
//
// Upstream concept & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Now Playing live auto-sync + custom track spoofer studio UX concept)

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Interactive configurator for {@link LocketPatchFeature#MUSIC_CAPTION_SPOOFER}.
 *
 * <p>Controls live Now-Playing auto-detection ({@link LocketLiveMusicReader}) plus custom track
 * title, artist, album art URL, and streaming platform badge ({@code spotify}, {@code apple_music},
 * or {@code youtube_music}) applied live with zero restart via {@link LocketOverlayFallback}.
 */
public final class LocketMusicSpooferDialog extends LocketBaseSheetDialog {

    static final String PREF_MUSIC_TITLE = "lp_spoof_music_title";
    static final String PREF_MUSIC_ARTIST = "lp_spoof_music_artist";
    static final String PREF_MUSIC_ART_URL = "lp_spoof_music_art_url";
    static final int MAX_FIELD_LEN = 120;
    static final int MAX_URL_LEN = 512;

    private static final String[][] TRACK_PRESETS = {
            {"Die With A Smile", "Lady Gaga, Bruno Mars", "spotify"},
            {"BIRDS OF A FEATHER", "Billie Eilish", "spotify"},
            {"APT.", "ROSE, Bruno Mars", "apple_music"},
            {"Blinding Lights", "The Weeknd", "spotify"},
            {"Night Changes", "One Direction", "apple_music"},
            {"lofi beats to relax/study to", "Lofi Girl", "youtube_music"},
    };

    private static WeakReference<LocketMusicSpooferDialog> activeDialogRef;

    private final Runnable onChanged;

    private TextView accessStatusView;
    private EditText titleInput;
    private EditText artistInput;
    private EditText artUrlInput;
    private String selectedProvider;

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(Activity activity, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        LocketMusicSpooferDialog existing = activeDialogRef != null ? activeDialogRef.get() : null;
        if (existing != null
                && existing.isShowing()
                && existing.hostActivity == activity
                && !existing.hostActivity.isFinishing()
                && !existing.hostActivity.isDestroyed()) {
            return;
        }
        if (existing != null) {
            try {
                existing.dismiss();
            } catch (RuntimeException ignored) {
            }
        }
        LocketMusicSpooferDialog dialog = new LocketMusicSpooferDialog(activity, onChanged);
        activeDialogRef = new WeakReference<>(dialog);
        dialog.show();
    }

    public static boolean hasCustomTrack() {
        return !getTitle().isEmpty();
    }

    public static String getTitle() {
        return readPref(PREF_MUSIC_TITLE, "").trim();
    }

    public static String getArtist() {
        String artist = readPref(PREF_MUSIC_ARTIST, "").trim();
        return artist.isEmpty() ? "Now Playing" : artist;
    }

    public static String getArtUrl() {
        return sanitizeArtUrl(readPref(PREF_MUSIC_ART_URL, ""));
    }

    /**
     * Validates a custom album art URL: delegates to {@link LocketBackupManager#sanitizeSpoofMusicArtUrl}
     * so dialog input and backup restore enforce identical SSRF and port rules.
     */
    public static String sanitizeArtUrl(String rawUrl) {
        return LocketBackupManager.sanitizeSpoofMusicArtUrl(rawUrl);
    }

    public static String getProvider() {
        return normalizeProvider(
                LocketPatchesSettings.getOptionString(LocketPatchOption.MUSIC_SPOOF_PROVIDER)
        );
    }

    /**
     * Serializes the saved custom track using Locket's real {@code musicCaptionData} schema
     * ({@code song_title}, {@code artist}, {@code icon_url}, {@code spotify_url},
     * {@code apple_music_url}), or returns {@code ""} when no custom title is set.
     */
    public static String buildSpoofedMusicCaptionJson() {
        String title = getTitle();
        if (title.isEmpty()) {
            return "";
        }
        String artist = getArtist();
        String artUrl = getArtUrl();
        String provider = getProvider();
        String openUrl = LocketLiveMusicReader.buildPlatformSearchUrl(provider, title, artist);
        try {
            JSONObject obj = new JSONObject();
            obj.put("song_title", title);
            obj.put("artist", artist);
            obj.put("icon_url", artUrl);
            obj.put("spotify_url", openUrl);
            if (LocketLiveMusicReader.PLATFORM_APPLE_MUSIC.equals(provider)) {
                obj.put("apple_music_url", openUrl);
            }
            return obj.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    static String normalizeProvider(String raw) {
        if (raw == null) {
            return "spotify";
        }
        String clean = raw.trim().toLowerCase(Locale.US);
        if ("apple_music".equals(clean) || "youtube_music".equals(clean)) {
            return clean;
        }
        return "spotify";
    }

    private static String readPref(String key, String fallback) {
        String val = LocketPatchesSettings.getExtraString(key, fallback);
        return val != null ? val : fallback;
    }

    private void savePref(String key, String value) {
        LocketPatchesSettings.setExtraString(hostActivity, key, value != null ? value : "");
    }

    private LocketMusicSpooferDialog(Activity activity, Runnable onChanged) {
        super(activity, null);
        this.onChanged = onChanged;
        this.selectedProvider = getProvider();
        setContentView(buildContentView());
    }

    @Override
    protected int getTopInsetGapPx() {
        return theme.dp(48);
    }

    @Override
    protected int getMinBottomInsetPadPx() {
        return theme.dp(24);
    }

    @Override
    protected void onShowFailed(RuntimeException error) {
        clearActiveRef();
    }

    @Override
    protected void onSheetDismissed() {
        clearActiveRef();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            refreshAccessStatusUi();
        }
    }

    private void clearActiveRef() {
        WeakReference<LocketMusicSpooferDialog> ref = activeDialogRef;
        if (ref != null && ref.get() == this) {
            activeDialogRef = null;
        }
    }

    private View buildContentView() {
        FrameLayout root = new FrameLayout(hostActivity);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        this.backdropView = root;

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(theme.buildSheetBackground());
        sheet.setPadding(theme.dp(20), theme.dp(14), theme.dp(20), theme.dp(24));
        sheet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Consume clicks inside sheet
            }
        });
        this.sheetContainer = sheet;

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
        );
        root.addView(sheet, lp);

        sheet.addView(ui.buildGrabber());

        LinearLayout headerRow = new LinearLayout(hostActivity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView header = new TextView(hostActivity);
        header.setText("Now Playing Music & Auto-Sync");
        header.setTextColor(LocketTheme.COLOR_WHITE);
        header.setTypeface(theme.fontBold);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        header.setPadding(0, theme.dp(4), theme.dp(8), theme.dp(4));
        headerRow.addView(header, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        headerRow.addView(ui.buildCloseButton("Close music spoofer", this::dismiss));
        sheet.addView(headerRow);

        TextView sub = new TextView(hostActivity);
        sub.setText("Live zero-restart sync: auto-detects YouTube Music, ReVanced, Spotify & SoundCloud, or falls back to your custom song below.");
        sub.setTextColor(LocketTheme.COLOR_WHITE_60);
        sub.setTypeface(theme.fontMedium);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setPadding(0, 0, 0, theme.dp(12));
        sheet.addView(sub);

        ScrollView scroll = new ScrollView(hostActivity);
        LinearLayout form = new LinearLayout(hostActivity);
        form.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(form);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Live Auto-Sync status & toggle card
        LinearLayout syncCard = new LinearLayout(hostActivity);
        syncCard.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(LocketTheme.COLOR_CARD_BG);
        cardBg.setCornerRadius(theme.dp(12));
        syncCard.setBackground(cardBg);
        syncCard.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        scLp.bottomMargin = theme.dp(12);
        syncCard.setLayoutParams(scLp);

        LinearLayout toggleRow = new LinearLayout(hostActivity);
        toggleRow.setOrientation(LinearLayout.HORIZONTAL);
        toggleRow.setGravity(Gravity.CENTER_VERTICAL);
        toggleRow.setMinimumHeight(theme.dp(48));
        TextView toggleLabel = new TextView(hostActivity);
        toggleLabel.setText("Auto-sync live playing music");
        toggleLabel.setTextColor(LocketTheme.COLOR_WHITE);
        toggleLabel.setTypeface(theme.fontSemibold);
        toggleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        toggleRow.addView(toggleLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final LocketToggleView liveToggle = new LocketToggleView(
                hostActivity,
                LocketPatchesSettings.getOptionBoolean(LocketPatchOption.MUSIC_AUTO_SYNC_LIVE),
                false
        );
        liveToggle.setOnToggleListener(checked -> {
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.MUSIC_AUTO_SYNC_LIVE, checked);
            if (onChanged != null) {
                onChanged.run();
            }
        });
        toggleRow.setOnClickListener(v -> liveToggle.toggle());
        toggleRow.addView(liveToggle);
        LocketSheetComponents.bindSwitchAccessibility(toggleRow, liveToggle, null);
        syncCard.addView(toggleRow);

        TextView accessStatus = new TextView(hostActivity);
        accessStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        accessStatus.setTypeface(theme.fontMedium);
        accessStatus.setPadding(0, theme.dp(6), 0, 0);
        accessStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        this.accessStatusView = accessStatus;
        refreshAccessStatusUi();
        syncCard.addView(accessStatus);
        form.addView(syncCard);

        TextView customHdr = new TextView(hostActivity);
        customHdr.setText("Custom spoofed track (used when Auto-sync is OFF or no music is playing)");
        customHdr.setTextColor(LocketTheme.COLOR_WHITE_60);
        customHdr.setTypeface(theme.fontSemibold);
        customHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        customHdr.setPadding(0, 0, 0, theme.dp(6));
        form.addView(customHdr);

        titleInput = createField("Song title", readPref(PREF_MUSIC_TITLE, ""), MAX_FIELD_LEN);
        artistInput = createField("Artist name", readPref(PREF_MUSIC_ARTIST, ""), MAX_FIELD_LEN);
        artUrlInput = createField("Album art URL (optional https://...)", readPref(PREF_MUSIC_ART_URL, ""), MAX_URL_LEN);
        form.addView(titleInput);
        form.addView(artistInput);
        form.addView(artUrlInput);

        TextView presetHdr = new TextView(hostActivity);
        presetHdr.setText("Quick presets");
        presetHdr.setTextColor(LocketTheme.COLOR_WHITE_60);
        presetHdr.setTypeface(theme.fontSemibold);
        presetHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        presetHdr.setPadding(0, theme.dp(10), 0, theme.dp(6));
        form.addView(presetHdr);

        for (final String[] preset : TRACK_PRESETS) {
            TextView pill = new TextView(hostActivity);
            pill.setText(preset[0] + " \u2014 " + preset[1]);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setMinimumHeight(theme.dp(44));
            pill.setTextColor(LocketTheme.COLOR_WHITE);
            pill.setTypeface(theme.fontMedium);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            pill.setPadding(theme.dp(12), theme.dp(8), theme.dp(12), theme.dp(8));
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor(LocketTheme.COLOR_CARD_BG);
            pillBg.setCornerRadius(theme.dp(10));
            pill.setBackground(pillBg);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            plp.bottomMargin = theme.dp(6);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    titleInput.setText(preset[0]);
                    artistInput.setText(preset[1]);
                    selectedProvider = normalizeProvider(preset[2]);
                }
            });
            form.addView(pill, plp);
        }

        LinearLayout actions = new LinearLayout(hostActivity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, theme.dp(12), 0, 0);

        TextView clearBtn = createActionButton("Clear", LocketTheme.COLOR_CARD_BG, LocketTheme.COLOR_WHITE);
        clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savePref(PREF_MUSIC_TITLE, "");
                savePref(PREF_MUSIC_ARTIST, "");
                savePref(PREF_MUSIC_ART_URL, "");
                Toast.makeText(hostActivity, "Spoofed track cleared (live)", Toast.LENGTH_SHORT).show();
                if (onChanged != null) {
                    onChanged.run();
                }
                dismiss();
            }
        });

        TextView saveBtn = createActionButton("Save Track", LocketTheme.COLOR_GOLD, 0xFF101010);
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = titleInput.getText().toString().trim();
                String artist = artistInput.getText().toString().trim();
                String rawArtUrl = artUrlInput.getText().toString().trim();
                String artUrl = sanitizeArtUrl(rawArtUrl);
                if (!rawArtUrl.isEmpty() && artUrl.isEmpty()) {
                    Toast.makeText(
                            hostActivity,
                            "Album art URL must be a public https:// URL",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }
                savePref(PREF_MUSIC_TITLE, title);
                savePref(PREF_MUSIC_ARTIST, artist);
                savePref(PREF_MUSIC_ART_URL, artUrl);
                LocketPatchesSettings.setOptionString(
                        hostActivity,
                        LocketPatchOption.MUSIC_SPOOF_PROVIDER,
                        normalizeProvider(selectedProvider)
                );
                Toast.makeText(
                        hostActivity,
                        title.isEmpty() ? "Cleared spoofed track" : "Saved spoofed track (live)",
                        Toast.LENGTH_SHORT
                ).show();
                if (onChanged != null) {
                    onChanged.run();
                }
                dismiss();
            }
        });

        LinearLayout.LayoutParams blp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blp1.rightMargin = theme.dp(8);
        actions.addView(clearBtn, blp1);
        actions.addView(saveBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f));
        form.addView(actions);

        return root;
    }

    private void refreshAccessStatusUi() {
        TextView accessStatus = accessStatusView;
        if (accessStatus == null || hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        boolean granted = LocketMediaListenerService.isPermissionGranted(hostActivity);
        String nowPlaying = granted ? LocketLiveMusicReader.getCurrentLivePreviewLabel(hostActivity) : "";
        if (granted) {
            accessStatus.setText(nowPlaying.isEmpty()
                    ? "Notification Access granted — start a song and tap Now Playing"
                    : "Detected now: " + nowPlaying);
            accessStatus.setTextColor(LocketTheme.COLOR_LIVE_TEXT);
            accessStatus.setOnClickListener(null);
            accessStatus.setClickable(false);
        } else {
            accessStatus.setText("Notification Access not granted — tap here to enable YT Music / Spotify auto-sync");
            accessStatus.setTextColor(LocketTheme.COLOR_GOLD);
            accessStatus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Intent intent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        hostActivity.startActivity(intent);
                    } catch (Throwable ignored) {
                    }
                }
            });
        }
    }

    private EditText createField(String hint, String value, int maxLen) {
        EditText edit = new EditText(hostActivity);
        edit.setHint(hint);
        edit.setContentDescription(hint);
        edit.setMinimumHeight(theme.dp(44));
        edit.setText(value);
        edit.setSingleLine(true);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        edit.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLen)});
        edit.setTextColor(LocketTheme.COLOR_WHITE);
        edit.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        edit.setTypeface(theme.fontMedium);
        edit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        edit.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_CARD_BG);
        bg.setCornerRadius(theme.dp(10));
        edit.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = theme.dp(8);
        edit.setLayoutParams(lp);
        return edit;
    }

    private TextView createActionButton(String label, int bgColor, int fgColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(label);
        btn.setMinimumHeight(theme.dp(48));
        btn.setTextColor(fgColor);
        btn.setTypeface(theme.fontSemibold);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(12));
        btn.setBackground(bg);
        return btn;
    }
}
