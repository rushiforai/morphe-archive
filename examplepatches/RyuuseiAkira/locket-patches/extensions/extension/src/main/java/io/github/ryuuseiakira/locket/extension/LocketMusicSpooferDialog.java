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
public final class LocketMusicSpooferDialog extends Dialog {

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

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;

    private View rootView;
    private View sheetView;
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
     * Validates a custom album art URL: requires {@code https://}, rejects embedded userinfo,
     * and rejects loopback, link-local, RFC1918, ULA, or raw non-public IP literals.
     */
    public static String sanitizeArtUrl(String rawUrl) {
        if (rawUrl == null) {
            return "";
        }
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_URL_LEN) {
            return "";
        }
        try {
            java.net.URI uri = new java.net.URI(trimmed);
            String scheme = uri.getScheme();
            if (scheme == null || !"https".equalsIgnoreCase(scheme)) {
                return "";
            }
            if (uri.getRawUserInfo() != null) {
                return "";
            }
            String host = uri.getHost();
            if (host == null || host.isEmpty()) {
                return "";
            }
            if (isPrivateOrLocalHost(host)) {
                return "";
            }
            return trimmed;
        } catch (java.net.URISyntaxException | IllegalArgumentException ignored) {
            return "";
        }
    }

    private static boolean isPrivateOrLocalHost(String rawHost) {
        String host = rawHost.trim().toLowerCase(Locale.US);
        if (host.startsWith("[") && host.endsWith("]") && host.length() >= 2) {
            host = host.substring(1, host.length() - 1);
        }
        while (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        if (host.isEmpty()
                || "localhost".equals(host)
                || host.endsWith(".localhost")
                || host.endsWith(".local")
                || host.endsWith(".internal")) {
            return true;
        }
        // IPv6 literal checks (loopback ::1, unspecified ::, link-local fe80::/10, ULA fc00::/7, IPv4-mapped ::ffff:)
        if (host.indexOf(':') >= 0) {
            if ("::1".equals(host) || "::".equals(host) || "0:0:0:0:0:0:0:1".equals(host)
                    || host.startsWith("fe8") || host.startsWith("fe9")
                    || host.startsWith("fea") || host.startsWith("feb")
                    || host.startsWith("fc") || host.startsWith("fd")
                    || host.startsWith("::ffff:")) {
                return true;
            }
            return false;
        }
        // Reject integer/hex IP encodings or single-label hostnames without dots.
        if (host.indexOf('.') < 0) {
            return true;
        }
        String[] parts = host.split("\\.");
        if (parts.length == 4) {
            int[] octets = new int[4];
            boolean allNumeric = true;
            for (int i = 0; i < 4; i++) {
                if (parts[i].isEmpty() || parts[i].length() > 3) {
                    allNumeric = false;
                    break;
                }
                int val = 0;
                for (int j = 0; j < parts[i].length(); j++) {
                    char ch = parts[i].charAt(j);
                    if (ch < '0' || ch > '9') {
                        allNumeric = false;
                        break;
                    }
                    val = val * 10 + (ch - '0');
                }
                if (!allNumeric || val > 255) {
                    allNumeric = false;
                    break;
                }
                octets[i] = val;
            }
            if (allNumeric) {
                int a = octets[0];
                int b = octets[1];
                if (a == 0 || a == 10 || a == 127) {
                    return true;
                }
                if (a == 169 && b == 254) {
                    return true;
                }
                if (a == 172 && b >= 16 && b <= 31) {
                    return true;
                }
                if (a == 192 && b == 168) {
                    return true;
                }
                if (a == 100 && b >= 64 && b <= 127) {
                    return true;
                }
            }
        }
        return false;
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
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = new LocketTheme(activity);
        this.ui = new LocketSheetComponents(this.theme);
        this.onChanged = onChanged;
        this.selectedProvider = getProvider();
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        setContentView(buildContentView());
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.applyBottomSheetWindowInsets(
                getWindow(), rootView, sheetView, theme.dp(48), theme.dp(24), true);
        LocketSheetComponents.animateSheetEntrance(sheetView, theme.dp(48), 190L);
    }

    @Override
    protected void onStop() {
        clearActiveRef();
        super.onStop();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            refreshAccessStatusUi();
        }
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            LocketLifecycle.registerDialog(this);
        } catch (RuntimeException t) {
            LocketLifecycle.unregisterDialog(this);
            clearActiveRef();
            LocketPatchesLogger.warn("Dialog", "LocketMusicSpooferDialog show failed: " + t.getClass().getSimpleName());
        }
    }

    @Override
    public void dismiss() {
        clearActiveRef();
        LocketLifecycle.unregisterDialog(this);
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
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
        this.rootView = root;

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
        this.sheetView = sheet;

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
