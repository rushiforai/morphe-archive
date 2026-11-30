package dev.filmcraft.extension.neofilm;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * In-app FilmCraft Settings modal accessible from NeoFilm → Settings → FilmCraft.
 *
 * Designed to match NeoFilm's dark charcoal (#0F0F11 / #151518 / #1C1C1F) and signature
 * amber (#FF6D00 / #FF9E40 / #D4AF37) aesthetic using standard Android Views (API 26+)
 * so it remains immune to obfuscated Jetpack Compose ABI changes while persisting live
 * runtime preferences through {@link NeoFilmPrefs}.
 */
@SuppressWarnings("unused")
public final class FilmCraftSettingsDialog {
    // Exact NeoFilm charcoal & amber palette
    private static final int COLOR_BG_SCRIM = 0xFF0F0F11;
    private static final int COLOR_BG_SHEET = 0xFF151518;
    private static final int COLOR_BG_CARD = 0xFF1C1C1F;
    private static final int COLOR_BG_INPUT = 0xFF121215;
    private static final int COLOR_BG_PILL = 0xFF232329;
    private static final int COLOR_BORDER = 0xFF2C2C33;
    private static final int COLOR_DIVIDER = 0xFF28282D;

    private static final int COLOR_AMBER = 0xFFFF6D00;
    private static final int COLOR_AMBER_LIGHT = 0xFFFF9E40;
    private static final int COLOR_AMBER_BG = 0x26FF6D00;
    private static final int COLOR_AMBER_BORDER = 0x80FF6D00;
    private static final int COLOR_GOLD = 0xFFD4AF37;

    private static final int COLOR_GREEN_TEXT = 0xFF66D99A;
    private static final int COLOR_GREEN_BG = 0x1F34C759;
    private static final int COLOR_WARN_TEXT = 0xFFFFB74D;
    private static final int COLOR_WARN_BG = 0x22FF9800;
    private static final int COLOR_DANGER_TEXT = 0xFFFF7B72;
    private static final int COLOR_DANGER_BORDER = 0x77FF6B6B;

    private static final int COLOR_TEXT_PRIMARY = 0xFFF2F2F7;
    private static final int COLOR_TEXT_SECONDARY = 0xFF9898A0;
    private static final int COLOR_TEXT_DIM = 0xFF72727A;

    private static final String[] EXPORT_PLACEHOLDERS = new String[] {
        "{date}", "{time}", "{yyyy}", "{MM}", "{dd}",
        "{HH}", "{mm}", "{ss}", "{preset}", "{seq}", "{source}", "{ts}"
    };

    private static final String[] ALBUM_PRESETS = new String[] {
        "Pictures/NeoFilm", "DCIM/NeoFilm", "Pictures/FilmRoll"
    };

    private FilmCraftSettingsDialog() {
    }

    public static void show(Context context) {
        if (context == null) {
            return;
        }
        NeoFilmPrefs.init(context);
        Activity activity = findActivity(context);
        Context uiCtx = activity != null ? activity : context;
        if (activity != null && (activity.isFinishing() || activity.isDestroyed())) {
            return;
        }

        try {
            final Dialog dialog = new Dialog(uiCtx);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(true);
            dialog.setCanceledOnTouchOutside(true);

            final float d = uiCtx.getResources().getDisplayMetrics().density;
            final LinearLayout sheetRoot = new LinearLayout(uiCtx);
            sheetRoot.setOrientation(LinearLayout.VERTICAL);
            sheetRoot.setBackground(roundedRect(COLOR_BG_SHEET, COLOR_BORDER, 18 * d, Math.max(1, Math.round(d))));

            // Top header (sticky)
            sheetRoot.addView(buildHeader(uiCtx, d, dialog));
            sheetRoot.addView(makeHorizontalDivider(uiCtx, d, COLOR_BORDER));

            // Scrollable categories container (rebuilt cleanly on reset!)
            final ScrollView scrollView = new ScrollView(uiCtx);
            scrollView.setVerticalScrollBarEnabled(true);
            scrollView.setFillViewport(true);
            final LinearLayout sectionsHost = new LinearLayout(uiCtx);
            sectionsHost.setOrientation(LinearLayout.VERTICAL);
            int padH = dp(d, 16);
            int padV = dp(d, 14);
            sectionsHost.setPadding(padH, padV, padH, dp(d, 22));
            scrollView.addView(sectionsHost, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            );
            sheetRoot.addView(scrollView, scrollLp);

            final Runnable[] rebuildHolder = new Runnable[1];
            rebuildHolder[0] = new Runnable() {
                @Override
                public void run() {
                    sectionsHost.removeAllViews();
                    populateSections(uiCtx, d, sectionsHost, rebuildHolder[0]);
                }
            };
            rebuildHolder[0].run();

            dialog.setContentView(sheetRoot);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawableResource(android.R.color.transparent);
                DisplayMetrics dm = uiCtx.getResources().getDisplayMetrics();
                int targetW = Math.min(Math.round(dm.widthPixels * 0.94f), dp(d, 520));
                int targetH = Math.round(dm.heightPixels * 0.86f);
                window.setLayout(targetW, targetH);
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }

            dialog.show();
        } catch (Exception e) {
            Toast.makeText(uiCtx, "FilmCraft settings error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static View buildHeader(Context ctx, float d, final Dialog dialog) {
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(d, 18), dp(d, 14), dp(d, 14), dp(d, 14));

        // Distinctive amber FilmCraft emblem box
        TextView emblem = new TextView(ctx);
        emblem.setText("◈");
        emblem.setTextColor(COLOR_AMBER_LIGHT);
        emblem.setTextSize(17f);
        emblem.setGravity(Gravity.CENTER);
        emblem.setBackground(roundedRect(COLOR_AMBER_BG, COLOR_AMBER_BORDER, 9 * d, Math.max(1, Math.round(d))));
        LinearLayout.LayoutParams emblemLp = new LinearLayout.LayoutParams(dp(d, 34), dp(d, 34));
        emblemLp.setMargins(0, 0, dp(d, 12), 0);
        header.addView(emblem, emblemLp);

        LinearLayout titleCol = new LinearLayout(ctx);
        titleCol.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(ctx);
        title.setText("FILMCRAFT");
        title.setTextColor(COLOR_TEXT_PRIMARY);
        title.setTextSize(15f);
        title.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        title.setLetterSpacing(0.10f);
        titleCol.addView(title);

        TextView subtitle = new TextView(ctx);
        subtitle.setText("CUSTOM PATCHES  •  v" + FilmCraftConfig.FILMCRAFT_VERSION);
        subtitle.setTextColor(COLOR_TEXT_SECONDARY);
        subtitle.setTextSize(10.5f);
        subtitle.setTypeface(Typeface.MONOSPACE);
        subtitle.setLetterSpacing(0.06f);
        titleCol.addView(subtitle);

        header.addView(titleCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView closeBtn = new TextView(ctx);
        closeBtn.setText("✕");
        closeBtn.setTextColor(COLOR_TEXT_PRIMARY);
        closeBtn.setTextSize(13f);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setBackground(roundedRect(COLOR_BG_PILL, COLOR_BORDER, 8 * d, Math.max(1, Math.round(d))));
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        header.addView(closeBtn, new LinearLayout.LayoutParams(dp(d, 32), dp(d, 32)));

        return header;
    }

    private static void populateSections(
        final Context ctx,
        final float d,
        final LinearLayout host,
        final Runnable onResetRebuild
    ) {
        if (FilmCraftConfig.isFeedbackPatchInstalled()) {
            addSection(ctx, d, host, "CAMERA FEEDBACK", "● IMMEDIATE", true, buildFeedbackCard(ctx, d));
        }
        if (FilmCraftConfig.isExportPatchInstalled()) {
            addSection(ctx, d, host, "PHOTO EXPORT", "● IMMEDIATE", true, buildExportCard(ctx, d));
        }
        if (FilmCraftConfig.isPreferencesPatchInstalled()) {
            addSection(ctx, d, host, "CAMERA PREFERENCES", "↻ RESTORE ON RESTART", false, buildPreferencesCard(ctx, d));
        }
        if (FilmCraftConfig.isCameraInfoPatchInstalled()) {
            addSection(ctx, d, host, "CAMERA HARDWARE", "● IMMEDIATE", true, buildHardwareCard(ctx, d));
        }
        if (FilmCraftConfig.isAnalogPatchInstalled()) {
            addSection(ctx, d, host, "ANALOG IMPERFECTIONS", "● IMMEDIATE", true, buildAnalogCard(ctx, d));
        }
        if (FilmCraftConfig.isColorLabPatchInstalled()) {
            LinearLayout card = createCard(ctx, d);
            populateColorLabCard(ctx, d, card);
            addSection(ctx, d, host, "COLOR LAB", "NEXT RENDER", true, card);
        }
        if (FilmCraftConfig.isFreeOnlyPatchInstalled()) {
            addSection(ctx, d, host, "FREE-ONLY MODE", "↻ REOPEN / RESTART", false, buildFreeOnlyCard(ctx, d));
        }
        addSection(ctx, d, host, "UPDATES & COMPATIBILITY", null, true, buildCompatibilityCard(ctx, d));
        addSection(ctx, d, host, "ABOUT FILMCRAFT", null, true, buildAboutCard(ctx, d, onResetRebuild));
    }

    private static void addSection(
        Context ctx,
        float d,
        LinearLayout host,
        String title,
        String badgeText,
        boolean badgeImmediate,
        LinearLayout card
    ) {
        LinearLayout headerRow = new LinearLayout(ctx);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams hdrLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        hdrLp.setMargins(dp(d, 6), host.getChildCount() == 0 ? 0 : dp(d, 16), dp(d, 4), dp(d, 6));

        TextView label = new TextView(ctx);
        label.setText(title);
        label.setTextColor(COLOR_TEXT_SECONDARY);
        label.setTextSize(11f);
        label.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        label.setLetterSpacing(0.10f);
        headerRow.addView(label, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        if (badgeText != null) {
            TextView badge = new TextView(ctx);
            badge.setText(badgeText);
            badge.setTextSize(9.5f);
            badge.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            badge.setTextColor(badgeImmediate ? COLOR_GREEN_TEXT : COLOR_WARN_TEXT);
            badge.setBackground(roundedRect(
                badgeImmediate ? COLOR_GREEN_BG : COLOR_WARN_BG,
                0x00000000,
                6 * d,
                0
            ));
            badge.setPadding(dp(d, 7), dp(d, 3), dp(d, 7), dp(d, 3));
            headerRow.addView(badge);
        }

        host.addView(headerRow, hdrLp);
        host.addView(card);
    }

    // -------------------------------------------------------------------------
    // Category 1: Camera feedback
    // -------------------------------------------------------------------------

    private static LinearLayout buildFeedbackCard(final Context ctx, final float d) {
        LinearLayout card = createCard(ctx, d);

        addSliderRow(
            ctx, d, card,
            "Shutter volume",
            "Playback volume for shutter & preview audio",
            0, 100, NeoFilmPrefs.getShutterVolumePercent(), "%",
            new IntConsumer() {
                @Override
                public void accept(int value) {
                    NeoFilmPrefs.setShutterVolumePercent(ctx, value);
                }
            }
        );

        card.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addSliderRow(
            ctx, d, card,
            "Shutter pitch",
            "SoundPool playback speed (85% deep • 100% normal • 115% crisp)",
            50, 150, NeoFilmPrefs.getShutterPitchPercent(), "%",
            new IntConsumer() {
                @Override
                public void accept(int value) {
                    NeoFilmPrefs.setShutterPitchPercent(ctx, value);
                }
            }
        );

        card.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, card,
            "Reload sound",
            "Play film-roll reload audio when switching film stocks",
            !NeoFilmPrefs.isDisableReloadSound(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setDisableReloadSound(ctx, !enabled);
                }
            }
        );

        card.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        // Haptic feedback style segmented selector
        LinearLayout hapticBlock = new LinearLayout(ctx);
        hapticBlock.setOrientation(LinearLayout.VERTICAL);
        hapticBlock.setPadding(0, dp(d, 8), 0, dp(d, 4));

        hapticBlock.addView(makeRowTitle(ctx, "Haptic feedback style"));
        hapticBlock.addView(makeRowSubtitle(ctx, "Tap a profile to apply and preview tactile strength"));

        LinearLayout chipRow = new LinearLayout(ctx);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams chipRowLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        chipRowLp.setMargins(0, dp(d, 8), 0, 0);

        final String[] labels = new String[] { "DEFAULT", "LIGHT", "HEAVY", "OFF" };
        final int[] codes = new int[] {
            CameraFeedbackHook.HAPTIC_DEFAULT,
            CameraFeedbackHook.HAPTIC_LIGHT,
            CameraFeedbackHook.HAPTIC_HEAVY,
            CameraFeedbackHook.HAPTIC_OFF
        };
        final TextView[] buttons = new TextView[labels.length];
        final int currentStyle = NeoFilmPrefs.getHapticStyle();

        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            final TextView btn = new TextView(ctx);
            btn.setText(labels[i]);
            btn.setTextSize(10.5f);
            btn.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            btn.setGravity(Gravity.CENTER);
            btn.setPadding(dp(d, 6), dp(d, 8), dp(d, 6), dp(d, 8));
            styleSegmentChip(btn, codes[i] == currentStyle, d);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            lp.setMargins(i == 0 ? 0 : dp(d, 6), 0, 0, 0);
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int selected = codes[idx];
                    NeoFilmPrefs.setHapticStyle(ctx, selected);
                    for (int j = 0; j < buttons.length; j++) {
                        styleSegmentChip(buttons[j], j == idx, d);
                    }
                    CameraFeedbackHook.performCustomHaptic(v, selected);
                }
            });
            buttons[i] = btn;
            chipRow.addView(btn, lp);
        }

        hapticBlock.addView(chipRow, chipRowLp);
        card.addView(hapticBlock);

        return card;
    }

    // -------------------------------------------------------------------------
    // Category 2: Photo export
    // -------------------------------------------------------------------------

    private static LinearLayout buildExportCard(final Context ctx, final float d) {
        LinearLayout card = createCard(ctx, d);

        // Filename template + live preview + placeholder chips
        LinearLayout tplBlock = new LinearLayout(ctx);
        tplBlock.setOrientation(LinearLayout.VERTICAL);
        tplBlock.setPadding(0, dp(d, 4), 0, dp(d, 8));

        tplBlock.addView(makeRowTitle(ctx, "Custom filename template"));
        tplBlock.addView(makeRowSubtitle(ctx, "Applies to camera, RAW DNG, Darkroom, Studio & Collage exports"));

        final EditText templateInput = makeDarkEditText(ctx, d, NeoFilmPrefs.getExportTemplate(), "NeoFilm_{date}_{time}_{preset}_{seq}");
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        inputLp.setMargins(0, dp(d, 8), 0, dp(d, 8));
        tplBlock.addView(templateInput, inputLp);

        // Live example preview box
        LinearLayout previewBox = new LinearLayout(ctx);
        previewBox.setOrientation(LinearLayout.VERTICAL);
        previewBox.setPadding(dp(d, 10), dp(d, 8), dp(d, 10), dp(d, 8));
        previewBox.setBackground(roundedRect(COLOR_BG_INPUT, COLOR_BORDER, 8 * d, Math.max(1, Math.round(d))));

        TextView previewLabel = new TextView(ctx);
        previewLabel.setText("LIVE EXAMPLE PREVIEW");
        previewLabel.setTextColor(COLOR_TEXT_DIM);
        previewLabel.setTextSize(9.5f);
        previewLabel.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        previewLabel.setLetterSpacing(0.08f);
        previewBox.addView(previewLabel);

        final TextView previewValue = new TextView(ctx);
        previewValue.setText(ExportFilenameHook.previewFilename(ctx, NeoFilmPrefs.getExportTemplate()));
        previewValue.setTextColor(COLOR_AMBER_LIGHT);
        previewValue.setTextSize(12f);
        previewValue.setTypeface(Typeface.MONOSPACE);
        previewValue.setPadding(0, dp(d, 3), 0, 0);
        previewBox.addView(previewValue);

        tplBlock.addView(previewBox);

        templateInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String text = s != null ? s.toString().trim() : "";
                previewValue.setText(ExportFilenameHook.previewFilename(ctx, text));
                if (!text.isEmpty() && !text.contains("/") && !text.contains("\\")) {
                    NeoFilmPrefs.setExportTemplate(ctx, text);
                }
            }
        });

        // Interactive placeholder chips + compact reference
        TextView refHeader = new TextView(ctx);
        refHeader.setText("PLACEHOLDERS (TAP TO INSERT)");
        refHeader.setTextColor(COLOR_TEXT_DIM);
        refHeader.setTextSize(9.5f);
        refHeader.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        refHeader.setLetterSpacing(0.06f);
        refHeader.setPadding(0, dp(d, 10), 0, dp(d, 5));
        tplBlock.addView(refHeader);

        HorizontalScrollView chipScroll = new HorizontalScrollView(ctx);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tokenRow = new LinearLayout(ctx);
        tokenRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < EXPORT_PLACEHOLDERS.length; i++) {
            final String token = EXPORT_PLACEHOLDERS[i];
            TextView chip = new TextView(ctx);
            chip.setText(token);
            chip.setTextColor(COLOR_AMBER_LIGHT);
            chip.setTextSize(10.5f);
            chip.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            chip.setBackground(roundedRect(COLOR_AMBER_BG, COLOR_AMBER_BORDER, 6 * d, Math.max(1, Math.round(d))));
            chip.setPadding(dp(d, 8), dp(d, 5), dp(d, 8), dp(d, 5));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, dp(d, 6), 0);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int start = Math.max(templateInput.getSelectionStart(), 0);
                    int end = Math.max(templateInput.getSelectionEnd(), 0);
                    Editable ed = templateInput.getText();
                    if (ed != null) {
                        ed.replace(Math.min(start, end), Math.max(start, end), token);
                    }
                }
            });
            tokenRow.addView(chip, lp);
        }
        chipScroll.addView(tokenRow);
        tplBlock.addView(chipScroll);

        TextView refLegend = new TextView(ctx);
        refLegend.setText(
            "{date}=yyyyMMdd  {time}=HHmmss  {yyyy}/{MM}/{dd}  {HH}/{mm}/{ss}\n" +
            "{preset}=active film  {seq}=0001 counter  {source}=CAM/RAW/DARKROOM/EXPORT/COLLAGE  {ts}=epoch ms"
        );
        refLegend.setTextColor(COLOR_TEXT_DIM);
        refLegend.setTextSize(10f);
        refLegend.setLineSpacing(2 * d, 1.05f);
        refLegend.setPadding(0, dp(d, 6), 0, 0);
        tplBlock.addView(refLegend);

        card.addView(tplBlock);
        card.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        // Export album configuration
        LinearLayout albumBlock = new LinearLayout(ctx);
        albumBlock.setOrientation(LinearLayout.VERTICAL);
        albumBlock.setPadding(0, dp(d, 8), 0, dp(d, 8));

        albumBlock.addView(makeRowTitle(ctx, "Export album"));
        albumBlock.addView(makeRowSubtitle(ctx, "MediaStore gallery directory (must begin with Pictures/ or DCIM/)"));

        final EditText albumInput = makeDarkEditText(ctx, d, NeoFilmPrefs.getExportAlbum(), "Pictures/NeoFilm");
        LinearLayout.LayoutParams albumLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        albumLp.setMargins(0, dp(d, 8), 0, dp(d, 4));
        albumBlock.addView(albumInput, albumLp);

        final TextView albumStatus = new TextView(ctx);
        albumStatus.setText("Active album: " + NeoFilmPrefs.getExportAlbum());
        albumStatus.setTextColor(COLOR_GREEN_TEXT);
        albumStatus.setTextSize(10.5f);
        albumStatus.setTypeface(Typeface.MONOSPACE);
        albumBlock.addView(albumStatus);

        albumInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String candidate = s != null ? s.toString().trim() : "";
                if (NeoFilmPrefs.setExportAlbum(ctx, candidate)) {
                    albumStatus.setText("Active album: " + NeoFilmPrefs.getExportAlbum());
                    albumStatus.setTextColor(COLOR_GREEN_TEXT);
                } else {
                    albumStatus.setText("Must begin with Pictures/ or DCIM/ (e.g. Pictures/NeoFilm)");
                    albumStatus.setTextColor(COLOR_WARN_TEXT);
                }
            }
        });

        LinearLayout presetRow = new LinearLayout(ctx);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        prLp.setMargins(0, dp(d, 8), 0, 0);
        for (int i = 0; i < ALBUM_PRESETS.length; i++) {
            final String preset = ALBUM_PRESETS[i];
            TextView pill = new TextView(ctx);
            pill.setText(preset);
            pill.setTextColor(COLOR_TEXT_PRIMARY);
            pill.setTextSize(10f);
            pill.setTypeface(Typeface.MONOSPACE);
            pill.setGravity(Gravity.CENTER);
            pill.setBackground(roundedRect(COLOR_BG_PILL, COLOR_BORDER, 6 * d, Math.max(1, Math.round(d))));
            pill.setPadding(dp(d, 6), dp(d, 6), dp(d, 6), dp(d, 6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            lp.setMargins(i == 0 ? 0 : dp(d, 6), 0, 0, 0);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    albumInput.setText(preset);
                    albumInput.setSelection(preset.length());
                }
            });
            presetRow.addView(pill, lp);
        }
        albumBlock.addView(presetRow, prLp);

        card.addView(albumBlock);
        card.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        // JPEG quality slider
        addSliderRow(
            ctx, d, card,
            "JPEG quality",
            "Compression quality for camera, Darkroom & Studio JPEG exports",
            70, 100, NeoFilmPrefs.getJpegQuality(), "%",
            new IntConsumer() {
                @Override
                public void accept(int value) {
                    NeoFilmPrefs.setJpegQuality(ctx, value);
                }
            }
        );

        return card;
    }

    // -------------------------------------------------------------------------
    // Category 3: Camera preferences
    // -------------------------------------------------------------------------

    private static LinearLayout buildPreferencesCard(final Context ctx, final float d) {
        LinearLayout card = createCard(ctx, d);

        addToggleRow(
            ctx, d, card,
            "Remember zoom",
            "Preserve the last active zoom ratio between app launches (clamped to lens bounds)",
            NeoFilmPrefs.isRememberZoomEnabled(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setRememberZoomEnabled(ctx, enabled);
                }
            }
        );

        card.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, card,
            "Remember flash",
            "Preserve whether flash was enabled between launches (ignored on lenses without flash)",
            NeoFilmPrefs.isRememberFlashEnabled(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setRememberFlashEnabled(ctx, enabled);
                }
            }
        );

        TextView note = new TextView(ctx);
        note.setText("Saving toggles apply immediately; startup restoration takes effect on next app launch.");
        note.setTextColor(COLOR_TEXT_DIM);
        note.setTextSize(10.5f);
        note.setPadding(0, dp(d, 6), 0, dp(d, 2));
        card.addView(note);

        return card;
    }

    // -------------------------------------------------------------------------
    // Category 4: Camera hardware
    // -------------------------------------------------------------------------

    private static LinearLayout buildHardwareCard(final Context ctx, final float d) {
        LinearLayout card = createCard(ctx, d);

        TextView desc = makeRowSubtitle(ctx, "Inspect real Camera2 sensors, physical lenses, focal lengths, RAW/manual capabilities, ISO/shutter ranges, and Camera2 Extensions.");
        desc.setPadding(0, dp(d, 2), 0, dp(d, 10));
        card.addView(desc);

        LinearLayout btnRow = new LinearLayout(ctx);
        btnRow.setOrientation(LinearLayout.VERTICAL);

        Button openBtn = createActionButton(ctx, d, "OPEN HARDWARE DIAGNOSTICS", COLOR_AMBER_BG, COLOR_AMBER_BORDER, COLOR_AMBER_LIGHT);
        openBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CameraInfoDialog.show(ctx);
            }
        });
        btnRow.addView(openBtn, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        Button copyBtn = createActionButton(ctx, d, "COPY HARDWARE REPORT", COLOR_BG_PILL, COLOR_BORDER, COLOR_TEXT_PRIMARY);
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        copyLp.setMargins(0, dp(d, 8), 0, 0);
        copyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CameraInfoDialog.copyReportToClipboard(ctx);
            }
        });
        btnRow.addView(copyBtn, copyLp);

        card.addView(btnRow);
        return card;
    }

    // -------------------------------------------------------------------------
    // Category 5: Analog imperfections
    // -------------------------------------------------------------------------

    private static LinearLayout buildAnalogCard(final Context ctx, final float d) {
        LinearLayout card = createCard(ctx, d);

        final LinearLayout subContainer = new LinearLayout(ctx);
        subContainer.setOrientation(LinearLayout.VERTICAL);

        boolean masterOn = NeoFilmPrefs.isAnalogEnabled();
        addToggleRow(
            ctx, d, card,
            "Enable analog imperfections",
            "Master switch for organic 35mm aging during photo capture and Darkroom rendering",
            masterOn,
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setAnalogEnabled(ctx, enabled);
                    subContainer.setAlpha(enabled ? 1.0f : 0.45f);
                }
            }
        );

        card.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));
        subContainer.setAlpha(masterOn ? 1.0f : 0.45f);
        Button profile = createActionButton(ctx, d, "Profile · " + NeoFilmPrefs.profile.label,
            COLOR_BG_PILL, COLOR_BORDER, COLOR_TEXT_PRIMARY);
        profile.setOnClickListener(v -> {
            NeoFilmPrefs.AgingProfile[] profiles = NeoFilmPrefs.AgingProfile.values();
            String[] labels = new String[profiles.length];
            for (int i = 0; i < profiles.length; i++) labels[i] = profiles[i].label;
            new AlertDialog.Builder(ctx).setTitle("Analog profile")
                .setSingleChoiceItems(labels, NeoFilmPrefs.profile.ordinal(), (dialog, index) -> {
                    NeoFilmPrefs.setProfile(ctx, profiles[index]);
                    profile.setText("Profile · " + profiles[index].label);
                    dialog.dismiss();
                }).show();
        });
        subContainer.addView(profile);
        for (NeoFilmPrefs.AgingEffect effect : NeoFilmPrefs.AgingEffect.values()) {
            addSliderRow(ctx, d, subContainer, effect.label + " intensity", "Scale this effect within the profile",
                0, 100, effect.level, "%", value -> effect.set(ctx, value));
        }


        addSliderRow(
            ctx, d, subContainer,
            "Intensity",
            "Master aging strength (0 disables effect • 35% classic 35mm)",
            0, 100, NeoFilmPrefs.getAnalogIntensity(), "%",
            new IntConsumer() {
                @Override
                public void accept(int value) {
                    NeoFilmPrefs.setAnalogIntensity(ctx, value);
                }
            }
        );

        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Color drift",
            "Subtle per-shot warm, cool, or archival emulsion color cast",
            NeoFilmPrefs.isAnalogColorDriftEnabled(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setAnalogColorDriftEnabled(ctx, enabled);
                }
            }
        );

        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Organic dust",
            "Resolution-scaled micro-dust specks and delicate cellulose fibers",
            NeoFilmPrefs.isAnalogOrganicDustEnabled(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setAnalogOrganicDustEnabled(ctx, enabled);
                }
            }
        );

        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Edge patina",
            "Asymmetric warm edge discoloration mimicking vintage camera light seals",
            NeoFilmPrefs.isAnalogEdgePatinaEnabled(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setAnalogEdgePatinaEnabled(ctx, enabled);
                }
            }
        );

        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Optical vignette",
            "Subtle off-center corner falloff characteristic of rangefinder lenses",
            NeoFilmPrefs.isAnalogOpticalVignetteEnabled(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setAnalogOpticalVignetteEnabled(ctx, enabled);
                }
            }
        );

        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Randomize every render",
            "Regenerate fresh aging on each Darkroom preview/export instead of deterministic per-shot seeds",
            NeoFilmPrefs.isAnalogRandomizeEveryRender(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setAnalogRandomizeEveryRender(ctx, enabled);
                }
            }
        );

        card.addView(subContainer);
        return card;
    }

    // -------------------------------------------------------------------------
    // Color Lab
    // -------------------------------------------------------------------------

    private static void populateColorLabCard(Context ctx, float d, LinearLayout card) {
        card.removeAllViews();
        addToggleRow(ctx, d, card, "Enable Color Lab", "Apply the active film look on the next render",
            NeoFilmPrefs.isColorLabEnabled(), enabled -> {
                NeoFilmPrefs.setColorLabEnabled(ctx, enabled);
                ColorLabSelection.applySettings();
            });
        addToggleRow(ctx, d, card, "Show FilmCraft filters in native film selectors",
            "List FilmCraft looks in Camera and Darkroom", NeoFilmPrefs.isColorLabVisible(),
            visible -> NeoFilmPrefs.setColorLabVisible(ctx, visible));
        ColorLab.Settings settings = NeoFilmPrefs.getColorLab();
        Button lookButton = createActionButton(ctx, d, "Film look · " + settings.look.label,
            COLOR_BG_PILL, COLOR_BORDER, COLOR_TEXT_PRIMARY);
        lookButton.setOnClickListener(view -> {
            ColorLab.Look[] looks = ColorLab.Look.values();
            String[] labels = new String[looks.length];
            for (int i = 0; i < looks.length; i++) {
                labels[i] = looks[i].label;
            }
            ColorLab.Settings current = NeoFilmPrefs.getColorLab();
            new AlertDialog.Builder(ctx).setTitle("Film look")
                .setSingleChoiceItems(labels, current.look.ordinal(), (dialog, index) -> {
                    NeoFilmPrefs.updateColorLab(ctx, latest -> new ColorLab.Settings(
                        looks[index], latest.strength, latest.warmth, latest.fade));
                    ColorLabSelection.applySettings();
                    lookButton.setText("Film look · " + looks[index].label);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
        });
        card.addView(lookButton);

        addSliderRow(ctx, d, card, "Strength", "Blend the selected look with the original colors",
            0, 100, settings.strength, "%", value -> {
                NeoFilmPrefs.updateColorLab(ctx, current -> new ColorLab.Settings(current.look, value, current.warmth, current.fade));
                ColorLabSelection.scheduleRefresh();
            });
        addSliderRow(ctx, d, card, "Warmth", "Shift midtones from cool to warm",
            -100, 100, settings.warmth, "", value -> {
                NeoFilmPrefs.updateColorLab(ctx, current -> new ColorLab.Settings(current.look, current.strength, value, current.fade));
                ColorLabSelection.scheduleRefresh();
            });
        addSliderRow(ctx, d, card, "Fade", "Lift blacks and deepen the matte finish",
            0, 100, settings.fade, "%", value -> {
                NeoFilmPrefs.updateColorLab(ctx, current -> new ColorLab.Settings(current.look, current.strength, current.warmth, value));
                ColorLabSelection.scheduleRefresh();
            });
        Button save = createActionButton(ctx, d, "Save recipe", COLOR_BG_PILL, COLOR_BORDER, COLOR_TEXT_PRIMARY);
        save.setOnClickListener(view -> showColorLabRecipes(ctx, true, null));
        card.addView(save);

        Button load = createActionButton(ctx, d, "Load recipe", COLOR_BG_PILL, COLOR_BORDER, COLOR_TEXT_PRIMARY);
        load.setOnClickListener(view -> showColorLabRecipes(ctx, false, () -> populateColorLabCard(ctx, d, card)));
        card.addView(load);

        Button reset = createActionButton(ctx, d, "Reset Color Lab settings", COLOR_BG_PILL, COLOR_BORDER, COLOR_TEXT_PRIMARY);
        reset.setOnClickListener(view -> new AlertDialog.Builder(ctx)
            .setTitle("Reset Color Lab settings?")
            .setMessage("Restore the master switch and active controls to their defaults. Saved recipes are kept.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Reset", (dialog, which) -> {
                NeoFilmPrefs.resetColorLab(ctx);
                ColorLabSelection.applySettings();
                populateColorLabCard(ctx, d, card);
            }).show());
        card.addView(reset);
    }

    private static void showColorLabRecipes(Context ctx, boolean saving, Runnable onLoaded) {
        ColorLab.Settings[] recipes = new ColorLab.Settings[ColorLab.RECIPE_COUNT];
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < recipes.length; i++) {
            recipes[i] = NeoFilmPrefs.getColorLabRecipe(ctx, i);
            if (saving || recipes[i] != null) slots.add(i);
        }
        if (slots.isEmpty()) {
            Toast.makeText(ctx, "Save a recipe first", Toast.LENGTH_SHORT).show();
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        ArrayAdapter<Integer> adapter = new ArrayAdapter<Integer>(builder.getContext(),
                android.R.layout.simple_list_item_2, android.R.id.text1, slots) {
            @Override
            public View getView(int position, View recycled, ViewGroup parent) {
                View row = super.getView(position, recycled, parent);
                int slot = slots.get(position);
                ColorLab.Settings recipe = recipes[slot];
                TextView title = row.findViewById(android.R.id.text1);
                TextView details = row.findViewById(android.R.id.text2);
                title.setText("Recipe " + (slot + 1) + " · " + (recipe == null ? "Empty" : recipe.look.label));
                details.setVisibility(recipe == null ? View.GONE : View.VISIBLE);
                if (recipe != null) {
                    details.setText("Strength " + recipe.strength + "% · Warmth " + recipe.warmth
                        + " · Fade " + recipe.fade + "%");
                }
                return row;
            }
        };
        builder.setTitle(saving ? "Save Color Lab recipe" : "Load Color Lab recipe")
            .setAdapter(adapter, (dialog, position) -> {
                int slot = slots.get(position);
                if (saving) {
                    ColorLab.Settings current = NeoFilmPrefs.getColorLab();
                    Runnable saveRecipe = () -> {
                        NeoFilmPrefs.saveColorLabRecipe(ctx, slot, current);
                        Toast.makeText(ctx, "Saved recipe " + (slot + 1), Toast.LENGTH_SHORT).show();
                    };
                    if (recipes[slot] == null) {
                        saveRecipe.run();
                    } else {
                        new AlertDialog.Builder(ctx).setTitle("Replace recipe " + (slot + 1) + "?")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Replace", (confirm, which) -> saveRecipe.run())
                            .show();
                    }
                } else {
                    NeoFilmPrefs.setColorLab(ctx, recipes[slot]);
                    ColorLabSelection.applySettings();
                    onLoaded.run();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    // -------------------------------------------------------------------------
    // Category 6: Free-only mode
    // -------------------------------------------------------------------------

    private static LinearLayout buildFreeOnlyCard(final Context ctx, final float d) {
        LinearLayout card = createCard(ctx, d);

        // Read-only real entitlement status banner (never modifies entitlement)
        boolean isPro = FreeOnlyModeHook.isObservedProUser();
        TextView entitlementBanner = new TextView(ctx);
        entitlementBanner.setText(isPro
            ? "ENTITLEMENT: NEOFILM PRO ACTIVE — Free-only mode paused automatically to preserve Pro features."
            : "ENTITLEMENT: FREE — Decluttering unavailable Pro prompts. Restore Purchases remains in About & Support.");
        entitlementBanner.setTextColor(isPro ? COLOR_GOLD : COLOR_TEXT_SECONDARY);
        entitlementBanner.setTextSize(10.5f);
        entitlementBanner.setTypeface(Typeface.MONOSPACE);
        entitlementBanner.setBackground(roundedRect(COLOR_BG_INPUT, COLOR_BORDER, 8 * d, Math.max(1, Math.round(d))));
        entitlementBanner.setPadding(dp(d, 10), dp(d, 8), dp(d, 10), dp(d, 8));
        LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        bannerLp.setMargins(0, 0, 0, dp(d, 8));
        card.addView(entitlementBanner, bannerLp);

        final LinearLayout subContainer = new LinearLayout(ctx);
        subContainer.setOrientation(LinearLayout.VERTICAL);

        boolean masterOn = NeoFilmPrefs.isFreeOnlyMasterEnabled();
        addToggleRow(
            ctx, d, card,
            "Enable Free-only mode",
            "Master toggle for hiding unavailable Pro clutter while preserving real entitlements",
            masterOn,
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setFreeOnlyMasterEnabled(ctx, enabled);
                    subContainer.setAlpha(enabled ? 1.0f : 0.45f);
                }
            }
        );

        card.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));
        subContainer.setAlpha(masterOn ? 1.0f : 0.45f);

        addToggleRow(
            ctx, d, subContainer,
            "Hide Pro promotional popups",
            "Suppresses automatic onboarding and unsolicited paywall popups",
            NeoFilmPrefs.isHideProPopups(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setHideProPopups(ctx, enabled);
                }
            }
        );
        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Hide upgrade banners",
            "Hides the NEOFILM PRO upgrade banner card in Settings",
            NeoFilmPrefs.isHideUpgradeBanners(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setHideUpgradeBanners(ctx, enabled);
                }
            }
        );
        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Hide locked film presets",
            "Filters out Pro-locked film stocks & empty mood tabs in Camera and Darkroom pickers",
            NeoFilmPrefs.isHideLockedPresets(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setHideLockedPresets(ctx, enabled);
                }
            }
        );
        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Hide unavailable Recipe Lab controls",
            "Hides Pro-locked Import LUT action & Save trigger once the free recipe slot is used",
            NeoFilmPrefs.isHideUnavailableRecipeControls(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setHideUnavailableRecipeControls(ctx, enabled);
                }
            }
        );
        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Hide unavailable Darkroom features",
            "Hides Pro-only Import .CUBE LUT menu action in Darkroom",
            NeoFilmPrefs.isHideUnavailableDarkroomFeatures(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setHideUnavailableDarkroomFeatures(ctx, enabled);
                }
            }
        );
        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Hide prominent upgrade buttons",
            "Hides Pro-only Custom Stamp row and locked hardware/sound style tiles in Settings",
            NeoFilmPrefs.isHideUpgradeButtons(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setHideUpgradeButtons(ctx, enabled);
                }
            }
        );
        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Remove redundant premium badges",
            "Removes Pro badge icons & PRO pill tags across Camera, Film Selector, Darkroom, Studio & Settings",
            NeoFilmPrefs.isRemovePremiumBadges(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setRemovePremiumBadges(ctx, enabled);
                }
            }
        );
        subContainer.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        addToggleRow(
            ctx, d, subContainer,
            "Remove empty spaces",
            "Collapses dividers, spacers, and empty slots left behind by hidden Pro elements",
            NeoFilmPrefs.isCollapseEmptySpaces(),
            new BooleanConsumer() {
                @Override
                public void accept(boolean enabled) {
                    NeoFilmPrefs.setCollapseEmptySpaces(ctx, enabled);
                }
            }
        );

        TextView note = new TextView(ctx);
        note.setText("Close and reopen screens (or restart NeoFilm) to refresh cached Jetpack Compose lists.");
        note.setTextColor(COLOR_TEXT_DIM);
        note.setTextSize(10.5f);
        note.setPadding(0, dp(d, 8), 0, dp(d, 2));
        subContainer.addView(note);

        card.addView(subContainer);
        return card;
    }

    // -------------------------------------------------------------------------
    // Category 7: About FilmCraft
    // -------------------------------------------------------------------------

    private static LinearLayout buildCompatibilityCard(Context ctx, float d) {
        LinearLayout card = createCard(ctx, d);
        String installed = "Unknown";
        boolean supported = false;
        try {
            android.content.pm.PackageInfo info = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            installed = info.versionName + " (build " + info.versionCode + ")";
            supported = "com.zerodev.neofilm".equals(info.packageName)
                && FilmCraftConfig.COMPATIBLE_NEOFILM_VERSION.equals(info.versionName) && info.versionCode == 52;
        } catch (android.content.pm.PackageManager.NameNotFoundException ignored) {}
        addKeyValueRow(ctx, d, card, "Installed NeoFilm", installed);
        addKeyValueRow(ctx, d, card, "FilmCraft version", FilmCraftConfig.FILMCRAFT_VERSION);
        addKeyValueRow(ctx, d, card, "Supported NeoFilm", FilmCraftConfig.COMPATIBLE_NEOFILM_VERSION + " (build 52)");
        addKeyValueRow(ctx, d, card, "Compatibility", supported ? "Supported" : "Unverified");
        String repo = "https://github.com/Idoatelunch/NeoFilm-patches";
        addWebLink(ctx, d, card, "NeoFilm on Google Play", "https://play.google.com/store/apps/details?id=com.zerodev.neofilm");
        addWebLink(ctx, d, card, "FilmCraft releases", repo + "/releases");
        addWebLink(ctx, d, card, "Compatibility documentation", repo + "/blob/dev/docs/COMPATIBILITY.md");
        return card;
    }

    private static void addWebLink(Context ctx, float d, LinearLayout card, String label, String url) {
        Button button = createActionButton(ctx, d, label, COLOR_BG_PILL, COLOR_BORDER, COLOR_TEXT_PRIMARY);
        button.setOnClickListener(v -> {
            try {
                ctx.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)));
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(ctx, "No app available to open this link", Toast.LENGTH_SHORT).show();
            }
        });
        card.addView(button);
    }

    private static LinearLayout buildAboutCard(
        final Context ctx,
        final float d,
        final Runnable onResetRebuild
    ) {
        LinearLayout card = createCard(ctx, d);

        LinearLayout patchesBlock = new LinearLayout(ctx);
        patchesBlock.setOrientation(LinearLayout.VERTICAL);
        patchesBlock.setPadding(0, dp(d, 8), 0, dp(d, 8));
        patchesBlock.addView(makeRowTitle(ctx, "Installed patches"));

        List<String> installed = FilmCraftConfig.getInstalledPatchNames();
        StringBuilder sb = new StringBuilder();
        if (installed.isEmpty()) {
            sb.append("• None detected");
        } else {
            for (int i = 0; i < installed.size(); i++) {
                if (i > 0) sb.append('\n');
                sb.append("• ").append(installed.get(i));
            }
        }
        TextView patchList = new TextView(ctx);
        patchList.setText(sb.toString());
        patchList.setTextColor(COLOR_TEXT_SECONDARY);
        patchList.setTextSize(11.5f);
        patchList.setTypeface(Typeface.MONOSPACE);
        patchList.setLineSpacing(2 * d, 1.12f);
        patchList.setPadding(0, dp(d, 5), 0, 0);
        patchesBlock.addView(patchList);
        card.addView(patchesBlock);

        card.addView(makeHorizontalDivider(ctx, d, COLOR_DIVIDER));

        Button resetBtn = createActionButton(
            ctx, d,
            "RESET FILMCRAFT SETTINGS TO DEFAULTS",
            0x1AFF5252,
            COLOR_DANGER_BORDER,
            COLOR_DANGER_TEXT
        );
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        resetLp.setMargins(0, dp(d, 10), 0, dp(d, 2));
        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmReset(ctx, d, onResetRebuild);
            }
        });
        card.addView(resetBtn, resetLp);

        return card;
    }

    private static void confirmReset(final Context ctx, final float d, final Runnable onResetRebuild) {
        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(d, 18), dp(d, 16), dp(d, 18), dp(d, 14));
        body.setBackground(roundedRect(COLOR_BG_SHEET, COLOR_BORDER, 14 * d, Math.max(1, Math.round(d))));

        TextView heading = new TextView(ctx);
        heading.setText("RESET FILMCRAFT SETTINGS?");
        heading.setTextColor(COLOR_AMBER_LIGHT);
        heading.setTextSize(13.5f);
        heading.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        heading.setLetterSpacing(0.06f);
        body.addView(heading);

        TextView msg = new TextView(ctx);
        msg.setText(
            "All FilmCraft preferences will return to their Morphe patch-time defaults.\n\n" +
            "Your photos, saved NeoFilm and Color Lab recipes, export counter, and NeoFilm app settings are kept."
        );
        msg.setTextColor(COLOR_TEXT_SECONDARY);
        msg.setTextSize(12.5f);
        msg.setPadding(0, dp(d, 8), 0, dp(d, 14));
        body.addView(msg);

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);

        final AlertDialog confirm = new AlertDialog.Builder(ctx)
            .setView(body)
            .setCancelable(true)
            .create();

        Button cancelBtn = createActionButton(ctx, d, "CANCEL", COLOR_BG_PILL, COLOR_BORDER, COLOR_TEXT_PRIMARY);
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirm.dismiss();
            }
        });

        Button okBtn = createActionButton(ctx, d, "RESET DEFAULTS", 0x26FF5252, COLOR_DANGER_BORDER, COLOR_DANGER_TEXT);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NeoFilmPrefs.resetFilmCraftSettings(ctx);
                confirm.dismiss();
                if (onResetRebuild != null) {
                    onResetRebuild.run();
                }
                Toast.makeText(ctx, "FilmCraft settings reset to patch defaults", Toast.LENGTH_SHORT).show();
            }
        });

        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cancelLp.setMargins(0, 0, dp(d, 8), 0);
        actions.addView(cancelBtn, cancelLp);
        actions.addView(okBtn);
        body.addView(actions);

        if (confirm.getWindow() != null) {
            confirm.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        confirm.show();
    }

    // -------------------------------------------------------------------------
    // Reusable styled UI builders
    // -------------------------------------------------------------------------

    private static LinearLayout createCard(Context ctx, float d) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedRect(COLOR_BG_CARD, COLOR_BORDER, 14 * d, Math.max(1, Math.round(d))));
        card.setPadding(dp(d, 14), dp(d, 10), dp(d, 14), dp(d, 10));
        return card;
    }

    private static void addSliderRow(
        Context ctx,
        float d,
        LinearLayout parent,
        String title,
        String subtitle,
        final int minVal,
        final int maxVal,
        int initialVal,
        final String suffix,
        final IntConsumer onChanged
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(d, 6), 0, dp(d, 6));

        LinearLayout top = new LinearLayout(ctx);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = makeRowTitle(ctx, title);
        top.addView(titleView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        final TextView valueView = new TextView(ctx);
        int clamped = Math.max(minVal, Math.min(maxVal, initialVal));
        valueView.setText(clamped + suffix);
        valueView.setTextColor(COLOR_AMBER_LIGHT);
        valueView.setTextSize(12f);
        valueView.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        valueView.setBackground(roundedRect(COLOR_AMBER_BG, COLOR_AMBER_BORDER, 6 * d, Math.max(1, Math.round(d))));
        valueView.setPadding(dp(d, 8), dp(d, 3), dp(d, 8), dp(d, 3));
        top.addView(valueView);
        row.addView(top);

        if (subtitle != null && !subtitle.isEmpty()) {
            row.addView(makeRowSubtitle(ctx, subtitle));
        }

        SeekBar seekBar = new SeekBar(ctx);
        seekBar.setMax(maxVal - minVal);
        seekBar.setProgress(clamped - minVal);
        if (seekBar.getProgressDrawable() != null) {
            seekBar.getProgressDrawable().setColorFilter(COLOR_AMBER, PorterDuff.Mode.SRC_IN);
        }
        if (seekBar.getThumb() != null) {
            seekBar.getThumb().setColorFilter(COLOR_AMBER_LIGHT, PorterDuff.Mode.SRC_IN);
        }
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                int actual = minVal + progress;
                valueView.setText(actual + suffix);
                if (fromUser && onChanged != null) {
                    onChanged.accept(actual);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
            }
        });

        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        sbLp.setMargins(-dp(d, 6), dp(d, 6), -dp(d, 6), 0);
        row.addView(seekBar, sbLp);
        parent.addView(row);
    }

    private static void addToggleRow(
        Context ctx,
        float d,
        LinearLayout parent,
        String title,
        String subtitle,
        boolean initialValue,
        final BooleanConsumer onChanged
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(d, 8), 0, dp(d, 8));

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setPadding(0, 0, dp(d, 10), 0);
        textCol.addView(makeRowTitle(ctx, title));
        if (subtitle != null && !subtitle.isEmpty()) {
            textCol.addView(makeRowSubtitle(ctx, subtitle));
        }
        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        final Switch sw = new Switch(ctx);
        sw.setChecked(initialValue);
        styleSwitch(sw);
        sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                if (onChanged != null) {
                    onChanged.accept(isChecked);
                }
            }
        });
        row.addView(sw);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sw.setChecked(!sw.isChecked());
            }
        });

        parent.addView(row);
    }

    private static void addKeyValueRow(Context ctx, float d, LinearLayout parent, String key, String value) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(d, 8), 0, dp(d, 8));

        TextView k = makeRowTitle(ctx, key);
        row.addView(k, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView v = new TextView(ctx);
        v.setText(value);
        v.setTextColor(COLOR_AMBER_LIGHT);
        v.setTextSize(12f);
        v.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        row.addView(v);

        parent.addView(row);
    }

    private static void styleSwitch(Switch sw) {
        int[][] states = new int[][] {
            new int[] { android.R.attr.state_checked },
            new int[] {}
        };
        sw.setThumbTintList(new ColorStateList(states, new int[] { COLOR_AMBER_LIGHT, 0xFFB0B0B8 }));
        sw.setTrackTintList(new ColorStateList(states, new int[] { 0x66FF6D00, 0xFF34343C }));
    }

    private static void styleSegmentChip(TextView chip, boolean selected, float d) {
        chip.setTextColor(selected ? COLOR_AMBER_LIGHT : COLOR_TEXT_SECONDARY);
        chip.setBackground(roundedRect(
            selected ? COLOR_AMBER_BG : COLOR_BG_PILL,
            selected ? COLOR_AMBER_BORDER : COLOR_BORDER,
            8 * d,
            Math.max(1, Math.round(d))
        ));
    }

    private static EditText makeDarkEditText(Context ctx, float d, String initial, String hint) {
        EditText edit = new EditText(ctx);
        edit.setText(initial != null ? initial : "");
        edit.setHint(hint);
        edit.setHintTextColor(COLOR_TEXT_DIM);
        edit.setTextColor(COLOR_TEXT_PRIMARY);
        edit.setTextSize(12.5f);
        edit.setTypeface(Typeface.MONOSPACE);
        edit.setSingleLine(true);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        edit.setBackground(roundedRect(COLOR_BG_INPUT, COLOR_BORDER, 8 * d, Math.max(1, Math.round(d))));
        edit.setPadding(dp(d, 10), dp(d, 9), dp(d, 10), dp(d, 9));
        return edit;
    }

    private static TextView makeRowTitle(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(COLOR_TEXT_PRIMARY);
        tv.setTextSize(13.5f);
        tv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        return tv;
    }

    private static TextView makeRowSubtitle(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(COLOR_TEXT_SECONDARY);
        tv.setTextSize(11.5f);
        tv.setPadding(0, 3, 0, 0);
        return tv;
    }

    private static Button createActionButton(
        Context ctx,
        float d,
        String label,
        int bgColor,
        int borderColor,
        int textColor
    ) {
        Button btn = new Button(ctx);
        btn.setText(label);
        btn.setTextColor(textColor);
        btn.setTextSize(11.5f);
        btn.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        btn.setLetterSpacing(0.06f);
        btn.setAllCaps(true);
        btn.setMinHeight(0);
        btn.setMinimumHeight(dp(d, 40));
        btn.setPadding(dp(d, 14), dp(d, 9), dp(d, 14), dp(d, 9));
        btn.setBackground(roundedRect(bgColor, borderColor, 9 * d, Math.max(1, Math.round(d))));
        return btn;
    }

    private static View makeHorizontalDivider(Context ctx, float d, int color) {
        View divider = new View(ctx);
        divider.setBackgroundColor(color);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            Math.max(1, Math.round(d))
        ));
        return divider;
    }

    private static GradientDrawable roundedRect(int fillColor, int strokeColor, float radiusPx, int strokePx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setCornerRadius(radiusPx);
        if (strokePx > 0) {
            gd.setStroke(strokePx, strokeColor);
        }
        return gd;
    }

    private static int dp(float density, int value) {
        return Math.round(value * density);
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        for (int i = 0; i < 8 && current != null; i++) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            if (current instanceof ContextWrapper) {
                current = ((ContextWrapper) current).getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    private interface IntConsumer {
        void accept(int value);
    }

    private interface BooleanConsumer {
        void accept(boolean value);
    }
}
