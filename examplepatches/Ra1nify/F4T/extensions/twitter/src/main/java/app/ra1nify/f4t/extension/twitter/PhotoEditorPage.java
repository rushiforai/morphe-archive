package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Harpy-styled photo editor page supporting center crop presets, 90-degree CW rotation,
 * horizontal flip, brightness/contrast/saturation adjustments, and grayscale mode.
 */
final class PhotoEditorPage implements HarpyPage {

    interface Host {
        void onPhotoEditorCancel();

        void onPhotoEditorSaved(Uri editedUri);
    }

    private static final String TAG = "F4THarpy";
    private static final int MAX_EDIT_DIMENSION = 2048;
    private static final int MAX_PREVIEW_DIMENSION = 1080;
    private static final int JPEG_QUALITY = 92;

    private static final int ASPECT_FREE = 0;
    private static final int ASPECT_1_1 = 1;
    private static final int ASPECT_4_3 = 2;
    private static final int ASPECT_16_9 = 3;
    private static final int ASPECT_3_4 = 4;

    private static final int TOOL_NONE = 0;
    private static final int TOOL_DRAW = 1;
    private static final int TOOL_REDACT = 2;

    private static final int OVERLAY_DRAW = 0;
    private static final int OVERLAY_TEXT = 1;
    private static final int OVERLAY_REDACT = 2;

    private static final int FILTER_ORIGINAL = 0;
    private static final int FILTER_VIVID = 1;
    private static final int FILTER_WARM = 2;
    private static final int FILTER_COOL = 3;
    private static final int FILTER_VINTAGE = 4;
    private static final int FILTER_DRAMATIC = 5;
    private static final int FILTER_FADE = 6;
    private static final int FILTER_MONO = 7;
    private static final int FILTER_COUNT = 8;                                  // 0..7 ids above

    private static final String[] FILTER_NAMES = {
            "Original", "Vivid", "Warm", "Cool", "Vintage", "Dramatic", "Fade", "Mono"
    };
    private static final String[] FILTER_I18N_KEYS = {
            "photo_editor.filter_original", "photo_editor.filter_vivid",
            "photo_editor.filter_warm", "photo_editor.filter_cool",
            "photo_editor.filter_vintage", "photo_editor.filter_dramatic",
            "photo_editor.filter_fade", "photo_editor.filter_mono"
    };

    private static final class OverlayItem {
        int type;
        float[] points;
        float x1;
        float y1;
        float x2;
        float y2;
        String text;
        float x;
        float y;

        OverlayItem copy() {
            OverlayItem c = new OverlayItem();
            c.type = type;
            c.points = points != null ? points.clone() : null;
            c.x1 = x1;
            c.y1 = y1;
            c.x2 = x2;
            c.y2 = y2;
            c.text = text;
            c.x = x;
            c.y = y;
            return c;
        }
    }

    private static final int[] ASPECT_IDS = {
            ASPECT_FREE, ASPECT_1_1, ASPECT_4_3, ASPECT_16_9, ASPECT_3_4
    };
    private static final float[] ASPECT_RATIOS = {
            0f, 1f, 4f / 3f, 16f / 9f, 3f / 4f
    };

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final Uri sourceUri;

    private LinearLayout rootView;
    private View headerBar;
    private ImageView cancelIcon;
    private TextView titleView;
    private ImageView saveIcon;
    private FrameLayout saveButton;
    private FrameLayout previewContainer;
    private ImageView previewImage;
    private FrameLayout loadingOverlay;
    private HarpySpinner spinner;
    private LinearLayout controlsCard;
    private TextView cropLabel;
    private TextView adjustLabel;
    private final TextView[] aspectPills = new TextView[ASPECT_IDS.length];
    private LinearLayout rotateButton;
    private ImageView rotateIcon;
    private TextView rotateText;
    private LinearLayout flipButton;
    private TextView flipText;
    private LinearLayout resetButton;
    private ImageView resetIcon;
    private TextView resetText;
    private TextView grayscalePill;

    private TextView brightnessLabel;
    private TextView brightnessValue;
    private SeekBar brightnessBar;
    private TextView contrastLabel;
    private TextView contrastValue;
    private SeekBar contrastBar;
    private TextView saturationLabel;
    private TextView saturationValue;
    private SeekBar saturationBar;

    private OverlayView overlayView;
    private final List<OverlayItem> overlayItems = new ArrayList<>();
    private final TextView[] filterPills = new TextView[FILTER_COUNT];
    private TextView filterHeaderLabel;
    private TextView toolHeaderLabel;
    private TextView enhancePill;
    private TextView textToolPill;
    private TextView drawToolPill;
    private TextView redactToolPill;
    private TextView clearOverlayPill;

    private Bitmap sourceBitmap;
    private Bitmap previewBaseBitmap;
    private Bitmap transformedPreviewBitmap;

    private int selectedAspect = ASPECT_FREE;
    private int rotationDegrees;
    private boolean flipHorizontal;
    private int brightness; // -100..+100
    private int contrast = 100; // 0..200
    private int saturation = 100; // 0..200
    private boolean grayscale;
    private int filterIndex = FILTER_ORIGINAL;
    private int activeTool = TOOL_NONE;

    private boolean loading;
    private boolean saving;
    private boolean destroyed;

    PhotoEditorPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx, Uri sourceUri) {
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

        headerBar = buildHeader();
        rootView.addView(headerBar, new LinearLayout.LayoutParams(-1, -2));

        previewContainer = new FrameLayout(activity);
        previewContainer.setBackground(roundedShape(0xFF0A0A0D, 12f));
        applyRoundedClip(previewContainer, 12f);

        previewImage = new ImageView(activity);
        previewImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previewContainer.addView(previewImage, new FrameLayout.LayoutParams(-1, -1));

        overlayView = new OverlayView(activity);
        overlayView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        previewContainer.addView(overlayView, new FrameLayout.LayoutParams(-1, -1));

        loadingOverlay = new FrameLayout(activity);
        loadingOverlay.setBackgroundColor(HarpyTheme.withAlpha(0xFF000000, 0x88));
        spinner = new HarpySpinner(activity, theme);
        loadingOverlay.addView(spinner, new FrameLayout.LayoutParams(
                dp(36), dp(36), Gravity.CENTER));
        previewContainer.addView(loadingOverlay, new FrameLayout.LayoutParams(-1, -1));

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

        controlsCard = new LinearLayout(activity);
        controlsCard.setOrientation(LinearLayout.VERTICAL);
        controlsCard.setPadding(dp(14), dp(12), dp(14), dp(14));
        controlsCard.setBackground(roundedShape(theme.card, 12f));

        controlsCard.addView(buildCropSection());
        controlsCard.addView(buildTransformRow(), topMarginParams(12));
        controlsCard.addView(buildFilterSection(), topMarginParams(14));
        controlsCard.addView(buildToolSection(), topMarginParams(14));
        controlsCard.addView(buildAdjustSection(), topMarginParams(14));

        controlsWrap.addView(controlsCard, new LinearLayout.LayoutParams(-1, -2));
        controlsScroll.addView(controlsWrap, new ScrollView.LayoutParams(-1, -2));

        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(-1, -2);
        rootView.addView(controlsScroll, scrollLp);

        applyThemeStyles();
        updateActionStates();
        loadSourceBitmap();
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
        HarpyA11y.button(cancelBtn, HarpyI18n.t("photo_editor.cancel", "Cancel"));
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (saving) return;
                if (host != null) host.onPhotoEditorCancel();
            }
        });
        header.addView(cancelBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));

        titleView = new TextView(activity);
        titleView.setText(HarpyI18n.t("photo_editor.title", "Edit photo"));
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
        HarpyA11y.button(saveButton, HarpyI18n.t("photo_editor.save", "Save"));
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveEditedPhoto();
            }
        });
        header.addView(saveButton, new LinearLayout.LayoutParams(dp(44), dp(44)));
        return header;
    }

    private View buildCropSection() {
        LinearLayout section = new LinearLayout(activity);
        section.setOrientation(LinearLayout.VERTICAL);

        LinearLayout labelRow = new LinearLayout(activity);
        labelRow.setOrientation(LinearLayout.HORIZONTAL);
        labelRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView cropIcon = HarpyIcons.create(activity, HarpyIcons.Icon.CROP, dp(16), theme.subtext);
        HarpyA11y.decorative(cropIcon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        iconLp.rightMargin = dp(6);
        labelRow.addView(cropIcon, iconLp);

        cropLabel = new TextView(activity);
        cropLabel.setText(HarpyI18n.t("photo_editor.crop", "Crop"));
        cropLabel.setTextSize(13 + theme.fontDelta);
        cropLabel.setTypeface(Fonts.comfortaa(activity, true));
        cropLabel.setTextColor(theme.subtext);
        labelRow.addView(cropLabel, new LinearLayout.LayoutParams(-2, -2));
        section.addView(labelRow);

        HorizontalScrollView pillScroll = new HorizontalScrollView(activity);
        pillScroll.setHorizontalScrollBarEnabled(false);
        pillScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout pillRow = new LinearLayout(activity);
        pillRow.setOrientation(LinearLayout.HORIZONTAL);
        pillRow.setGravity(Gravity.CENTER_VERTICAL);

        String[] labels = {
                HarpyI18n.t("photo_editor.aspect_free", "Free"),
                "1:1",
                "4:3",
                "16:9",
                "3:4"
        };
        for (int i = 0; i < ASPECT_IDS.length; i++) {
            final int aspectId = ASPECT_IDS[i];
            TextView pill = buildPill(labels[i]);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (loading || saving || sourceBitmap == null) return;
                    if (selectedAspect != aspectId) {
                        selectedAspect = aspectId;
                        updateAspectPillStyles();
                        rebuildTransformedPreview();
                    }
                }
            });
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) plp.leftMargin = dp(8);
            pillRow.addView(pill, plp);
            aspectPills[i] = pill;
        }
        pillScroll.addView(pillRow, new HorizontalScrollView.LayoutParams(-2, -2));
        section.addView(pillScroll, topMarginParams(8));
        return section;
    }

    private View buildTransformRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        rotateIcon = HarpyIcons.create(activity, HarpyIcons.Icon.REFRESH, dp(16), theme.text);
        rotateText = new TextView(activity);
        rotateButton = buildActionChip(rotateIcon, rotateText,
                HarpyI18n.t("photo_editor.rotate", "Rotate 90\u00B0"));
        rotateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loading || saving || sourceBitmap == null) return;
                rotationDegrees = (rotationDegrees + 90) % 360;
                rebuildTransformedPreview();
            }
        });
        row.addView(rotateButton, new LinearLayout.LayoutParams(0, -2, 1f));

        flipText = new TextView(activity);
        flipButton = buildActionChip(null, flipText,
                HarpyI18n.t("photo_editor.flip", "Flip H"));
        flipButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loading || saving || sourceBitmap == null) return;
                flipHorizontal = !flipHorizontal;
                updateTransformChipStyles();
                rebuildTransformedPreview();
            }
        });
        LinearLayout.LayoutParams flipLp = new LinearLayout.LayoutParams(0, -2, 1f);
        flipLp.leftMargin = dp(8);
        row.addView(flipButton, flipLp);

        resetIcon = HarpyIcons.create(activity, HarpyIcons.Icon.REPLAY, dp(16), theme.text);
        resetText = new TextView(activity);
        resetButton = buildActionChip(resetIcon, resetText,
                HarpyI18n.t("photo_editor.reset", "Reset"));
        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loading || saving || sourceBitmap == null) return;
                resetAllAdjustments();
            }
        });
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(0, -2, 1f);
        resetLp.leftMargin = dp(8);
        row.addView(resetButton, resetLp);
        return row;
    }

    private View buildFilterSection() {
        LinearLayout section = new LinearLayout(activity);
        section.setOrientation(LinearLayout.VERTICAL);

        LinearLayout labelRow = new LinearLayout(activity);
        labelRow.setOrientation(LinearLayout.HORIZONTAL);
        labelRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.FILTER, dp(16), theme.subtext);
        HarpyA11y.decorative(icon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        iconLp.rightMargin = dp(6);
        labelRow.addView(icon, iconLp);

        filterHeaderLabel = new TextView(activity);
        filterHeaderLabel.setText(HarpyI18n.t("photo_editor.filters", "Filters"));
        filterHeaderLabel.setTextSize(13 + theme.fontDelta);
        filterHeaderLabel.setTypeface(Fonts.comfortaa(activity, true));
        filterHeaderLabel.setTextColor(theme.subtext);
        labelRow.addView(filterHeaderLabel, new LinearLayout.LayoutParams(-2, -2));
        section.addView(labelRow);

        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < FILTER_COUNT; i++) {
            final int index = i;
            TextView pill = buildPill(HarpyI18n.t(FILTER_I18N_KEYS[i], FILTER_NAMES[i]));
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (loading || saving || sourceBitmap == null) return;
                    if (filterIndex == index) return;
                    filterIndex = index;
                    updateFilterPillStyles();
                    applyColorFilterToPreview();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) lp.leftMargin = dp(6);
            row.addView(pill, lp);
            filterPills[i] = pill;
        }
        scroll.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
        section.addView(scroll, topMarginParams(8));
        return section;
    }

    private View buildToolSection() {
        LinearLayout section = new LinearLayout(activity);
        section.setOrientation(LinearLayout.VERTICAL);

        LinearLayout labelRow = new LinearLayout(activity);
        labelRow.setOrientation(LinearLayout.HORIZONTAL);
        labelRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.EDIT, dp(16), theme.subtext);
        HarpyA11y.decorative(icon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        iconLp.rightMargin = dp(6);
        labelRow.addView(icon, iconLp);

        toolHeaderLabel = new TextView(activity);
        toolHeaderLabel.setText(HarpyI18n.t("photo_editor.tools", "Tools"));
        toolHeaderLabel.setTextSize(13 + theme.fontDelta);
        toolHeaderLabel.setTypeface(Fonts.comfortaa(activity, true));
        toolHeaderLabel.setTextColor(theme.subtext);
        labelRow.addView(toolHeaderLabel, new LinearLayout.LayoutParams(0, -2, 1f));

        enhancePill = buildPill(HarpyI18n.t("photo_editor.enhance", "Enhance"));
        enhancePill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loading || saving || sourceBitmap == null) return;
                applyAutoEnhance();
            }
        });
        labelRow.addView(enhancePill, new LinearLayout.LayoutParams(-2, -2));
        section.addView(labelRow);

        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        textToolPill = buildPill(HarpyI18n.t("photo_editor.add_text", "Text"));
        textToolPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loading || saving || sourceBitmap == null) return;
                showAddTextDialog();
            }
        });
        row.addView(textToolPill, new LinearLayout.LayoutParams(-2, -2));

        drawToolPill = buildPill(HarpyI18n.t("photo_editor.draw", "Draw"));
        drawToolPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loading || saving || sourceBitmap == null) return;
                setActiveTool(activeTool == TOOL_DRAW ? TOOL_NONE : TOOL_DRAW);
            }
        });
        LinearLayout.LayoutParams drawLp = new LinearLayout.LayoutParams(-2, -2);
        drawLp.leftMargin = dp(6);
        row.addView(drawToolPill, drawLp);

        redactToolPill = buildPill(HarpyI18n.t("photo_editor.redact", "Blur"));
        redactToolPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loading || saving || sourceBitmap == null) return;
                setActiveTool(activeTool == TOOL_REDACT ? TOOL_NONE : TOOL_REDACT);
            }
        });
        LinearLayout.LayoutParams redactLp = new LinearLayout.LayoutParams(-2, -2);
        redactLp.leftMargin = dp(6);
        row.addView(redactToolPill, redactLp);

        undoOverlayPill = buildPill(HarpyI18n.t("photo_editor.undo", "Undo"));
        undoOverlayPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (overlayItems.isEmpty()) return;
                overlayItems.remove(overlayItems.size() - 1);
                refreshOverlayState();
            }
        });
        LinearLayout.LayoutParams undoLp = new LinearLayout.LayoutParams(-2, -2);
        undoLp.leftMargin = dp(6);
        row.addView(undoOverlayPill, undoLp);

        clearOverlayPill = buildPill(HarpyI18n.t("photo_editor.clear_marks", "Clear"));
        clearOverlayPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (overlayItems.isEmpty()) return;
                overlayItems.clear();
                refreshOverlayState();
            }
        });
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(-2, -2);
        clearLp.leftMargin = dp(6);
        row.addView(clearOverlayPill, clearLp);

        scroll.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
        section.addView(scroll, topMarginParams(8));
        return section;
    }

    private TextView undoOverlayPill;

    private void setActiveTool(int tool) {
        activeTool = tool;
        updateToolStyles();
        overlayView.setActiveTool(tool);
    }

    private void showAddTextDialog() {
        final android.widget.EditText input = new android.widget.EditText(activity);
        input.setSingleLine(false);
        input.setMaxLines(3);
        input.setBackground(roundedShape(theme.card, 10f));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        input.setTextSize(15);
        input.setTextColor(theme.text);
        input.setHintTextColor(theme.subtext);
        input.setHint(HarpyI18n.t("photo_editor.text_hint", "add text"));
        final HarpyDialog[] holder = new HarpyDialog[1];
        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("photo_editor.text_title", "add text"))
                .view(input)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("compose.add", "add"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String value = input.getText() != null
                                        ? input.getText().toString().trim() : "";
                                if (!value.isEmpty()) {
                                    OverlayItem item = new OverlayItem();
                                    item.type = OVERLAY_TEXT;
                                    item.text = value;
                                    item.x = 0.5f;
                                    item.y = 0.5f;
                                    overlayItems.add(item);
                                    refreshOverlayState();
                                }
                                if (holder[0] != null) holder[0].dismiss();
                            }
                        })
                .show();
    }

    private void refreshOverlayState() {
        if (overlayView != null) overlayView.invalidate();
        updateToolStyles();
        updateActionStates();
    }

    private void applyAutoEnhance() {
        if (previewBaseBitmap == null) return;
        int sw = 64;
        int sh = 64;
        Bitmap sample;
        if (previewBaseBitmap.getWidth() <= sw && previewBaseBitmap.getHeight() <= sh) {
            sample = previewBaseBitmap;
        } else {
            sample = Bitmap.createScaledBitmap(previewBaseBitmap, sw, sh, true);
        }
        try {
            int w = sample.getWidth();
            int h = sample.getHeight();
            int[] pixels = new int[w * h];
            sample.getPixels(pixels, 0, w, 0, 0, w, h);
            int[] luminance = new int[pixels.length];
            for (int i = 0; i < pixels.length; i++) {
                int p = pixels[i];
                int r = (p >> 16) & 0xFF;
                int g = (p >> 8) & 0xFF;
                int b = p & 0xFF;
                luminance[i] = (r * 77 + g * 150 + b * 29) >> 8;
            }
            java.util.Arrays.sort(luminance);
            int p5 = luminance[Math.max(0, (int) (luminance.length * 0.05f))];
            int p95 = luminance[Math.min(luminance.length - 1,
                    (int) (luminance.length * 0.95f))];
            int range = Math.max(24, p95 - p5);
            int newContrast = Math.round(100f * 210f / range);
            newContrast = Math.max(100, Math.min(180, newContrast));
            int mid = (p5 + p95) / 2;
            float contrastScale = newContrast / 100f;
            int newBrightness = Math.round((128f - mid) * contrastScale * 0.55f);
            newBrightness = Math.max(-45, Math.min(45, newBrightness));
            int newSaturation = Math.max(saturation, 112);
            newSaturation = Math.min(150, newSaturation);
            brightness = newBrightness;
            contrast = newContrast;
            saturation = newSaturation;
            if (brightnessBar != null) brightnessBar.setProgress(brightness + 100);
            if (contrastBar != null) contrastBar.setProgress(contrast);
            if (saturationBar != null) saturationBar.setProgress(saturation);
            updateAdjustmentLabels();
            applyColorFilterToPreview();
        } catch (Throwable ignored) {
        } finally {
            if (sample != null && sample != previewBaseBitmap) recycleSafely(sample);
        }
    }

    private ColorMatrix buildFilterColorMatrix() {
        ColorMatrix m = new ColorMatrix();
        switch (filterIndex) {
            case FILTER_VIVID:
                m.setSaturation(1.45f);
                break;
            case FILTER_WARM:
                m.set(new float[]{
                        1.12f, 0f, 0f, 0f, 12f,
                        0f, 1.02f, 0f, 0f, 2f,
                        0f, 0f, 0.88f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                });
                break;
            case FILTER_COOL:
                m.set(new float[]{
                        0.88f, 0f, 0f, 0f, 0f,
                        0f, 1.0f, 0f, 0f, 2f,
                        0f, 0f, 1.14f, 0f, 12f,
                        0f, 0f, 0f, 1f, 0f
                });
                break;
            case FILTER_VINTAGE:
                m.set(new float[]{
                        0.88f, 0.18f, 0.10f, 0f, 14f,
                        0.10f, 0.84f, 0.10f, 0f, 8f,
                        0.06f, 0.14f, 0.72f, 0f, 4f,
                        0f, 0f, 0f, 1f, 0f
                });
                break;
            case FILTER_DRAMATIC: {
                float c = 1.32f;
                float t = (1f - c) * 127.5f;
                m.set(new float[]{
                        c, 0f, 0f, 0f, t,
                        0f, c, 0f, 0f, t,
                        0f, 0f, c, 0f, t,
                        0f, 0f, 0f, 1f, 0f
                });
                break;
            }
            case FILTER_FADE: {
                float c = 0.82f;
                float t = (1f - c) * 127.5f + 12f;
                m.set(new float[]{
                        c, 0f, 0f, 0f, t,
                        0f, c, 0f, 0f, t,
                        0f, 0f, c, 0f, t,
                        0f, 0f, 0f, 1f, 0f
                });
                break;
            }
            case FILTER_MONO:
                m.setSaturation(0f);
                break;
            default:
                break;
        }
        return m;
    }

    private void updateFilterPillStyles() {
        for (int i = 0; i < filterPills.length; i++) {
            TextView pill = filterPills[i];
            if (pill == null) continue;
            boolean active = i == filterIndex;
            int fg = active ? theme.onPrimary : theme.text;
            pill.setTextColor(fg);
            pill.setBackground(roundedShape(active ? theme.primary : theme.alternateCard, 12f));
            HarpyA11y.tab(pill, pill.getText(), active);
            pill.setEnabled(!loading && !saving && sourceBitmap != null);
        }
    }

    private void updateToolStyles() {
        boolean ready = !loading && !saving && sourceBitmap != null;
        if (enhancePill != null) {
            enhancePill.setTextColor(theme.text);
            enhancePill.setBackground(roundedShape(theme.alternateCard, 12f));
            HarpyA11y.button(enhancePill, enhancePill.getText());
        }
        if (textToolPill != null) {
            textToolPill.setTextColor(theme.text);
            textToolPill.setBackground(roundedShape(theme.alternateCard, 12f));
        }
        if (drawToolPill != null) {
            boolean active = activeTool == TOOL_DRAW;
            drawToolPill.setTextColor(active ? theme.onPrimary : theme.text);
            drawToolPill.setBackground(roundedShape(
                    active ? theme.primary : theme.alternateCard, 12f));
            HarpyA11y.tab(drawToolPill, drawToolPill.getText(), active);
        }
        if (redactToolPill != null) {
            boolean active = activeTool == TOOL_REDACT;
            redactToolPill.setTextColor(active ? theme.onPrimary : theme.text);
            redactToolPill.setBackground(roundedShape(
                    active ? theme.primary : theme.alternateCard, 12f));
            HarpyA11y.tab(redactToolPill, redactToolPill.getText(), active);
        }
        boolean hasOverlays = !overlayItems.isEmpty();
        if (undoOverlayPill != null) {
            undoOverlayPill.setTextColor(theme.text);
            undoOverlayPill.setBackground(roundedShape(theme.alternateCard, 12f));
            undoOverlayPill.setAlpha(hasOverlays && ready ? 1f : 0.4f);
            undoOverlayPill.setEnabled(hasOverlays && ready);
        }
        if (clearOverlayPill != null) {
            clearOverlayPill.setTextColor(theme.text);
            clearOverlayPill.setBackground(roundedShape(theme.alternateCard, 12f));
            clearOverlayPill.setAlpha(hasOverlays && ready ? 1f : 0.4f);
            clearOverlayPill.setEnabled(hasOverlays && ready);
        }
        if (textToolPill != null) textToolPill.setEnabled(ready);
        if (drawToolPill != null) drawToolPill.setEnabled(ready);
        if (redactToolPill != null) redactToolPill.setEnabled(ready);
        if (enhancePill != null) enhancePill.setEnabled(ready);
    }

    private View buildAdjustSection() {
        LinearLayout section = new LinearLayout(activity);
        section.setOrientation(LinearLayout.VERTICAL);

        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView slidersIcon = HarpyIcons.create(activity, HarpyIcons.Icon.SLIDERS,
                dp(16), theme.subtext);
        HarpyA11y.decorative(slidersIcon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        iconLp.rightMargin = dp(6);
        headerRow.addView(slidersIcon, iconLp);

        adjustLabel = new TextView(activity);
        adjustLabel.setText(HarpyI18n.t("photo_editor.adjust", "Adjust"));
        adjustLabel.setTextSize(13 + theme.fontDelta);
        adjustLabel.setTypeface(Fonts.comfortaa(activity, true));
        adjustLabel.setTextColor(theme.subtext);
        headerRow.addView(adjustLabel, new LinearLayout.LayoutParams(0, -2, 1f));

        grayscalePill = buildPill(HarpyI18n.t("photo_editor.grayscale", "Grayscale"));
        grayscalePill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loading || saving || sourceBitmap == null) return;
                grayscale = !grayscale;
                updateGrayscalePillStyle();
                applyColorFilterToPreview();
            }
        });
        headerRow.addView(grayscalePill, new LinearLayout.LayoutParams(-2, -2));
        section.addView(headerRow);

        brightnessLabel = new TextView(activity);
        brightnessValue = new TextView(activity);
        brightnessBar = new SeekBar(activity);
        brightnessBar.setMax(200);
        brightnessBar.setProgress(100);
        section.addView(buildSliderRow(
                brightnessLabel,
                HarpyI18n.t("photo_editor.brightness", "Brightness"),
                brightnessValue,
                brightnessBar,
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        brightness = progress - 100;
                        updateAdjustmentLabels();
                        applyColorFilterToPreview();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }), topMarginParams(8));

        contrastLabel = new TextView(activity);
        contrastValue = new TextView(activity);
        contrastBar = new SeekBar(activity);
        contrastBar.setMax(200);
        contrastBar.setProgress(100);
        section.addView(buildSliderRow(
                contrastLabel,
                HarpyI18n.t("photo_editor.contrast", "Contrast"),
                contrastValue,
                contrastBar,
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        contrast = progress;
                        updateAdjustmentLabels();
                        applyColorFilterToPreview();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }), topMarginParams(6));

        saturationLabel = new TextView(activity);
        saturationValue = new TextView(activity);
        saturationBar = new SeekBar(activity);
        saturationBar.setMax(200);
        saturationBar.setProgress(100);
        section.addView(buildSliderRow(
                saturationLabel,
                HarpyI18n.t("photo_editor.saturation", "Saturation"),
                saturationValue,
                saturationBar,
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        saturation = progress;
                        updateAdjustmentLabels();
                        applyColorFilterToPreview();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }), topMarginParams(6));

        updateAdjustmentLabels();
        return section;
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

    private TextView buildPill(String text) {
        TextView pill = new TextView(activity);
        pill.setText(text);
        pill.setTextSize(12 + theme.fontDelta);
        pill.setTypeface(Fonts.comfortaa(activity, true));
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(12), dp(6), dp(12), dp(6));
        pill.setClickable(true);
        pill.setFocusable(true);
        return pill;
    }

    private LinearLayout buildActionChip(ImageView icon, TextView labelView, String text) {
        LinearLayout chip = new LinearLayout(activity);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(8), dp(8), dp(8), dp(8));
        chip.setClickable(true);
        chip.setFocusable(true);
        if (icon != null) {
            HarpyA11y.decorative(icon);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(15), dp(15));
            ilp.rightMargin = dp(5);
            chip.addView(icon, ilp);
        }
        labelView.setText(text);
        labelView.setTextSize(12 + theme.fontDelta);
        labelView.setTypeface(Fonts.comfortaa(activity, true));
        labelView.setSingleLine(true);
        labelView.setEllipsize(TextUtils.TruncateAt.END);
        chip.addView(labelView, new LinearLayout.LayoutParams(-2, -2));
        HarpyA11y.button(chip, text);
        return chip;
    }

    private void loadSourceBitmap() {
        if (sourceUri == null) {
            setLoading(false);
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("photo_editor.load_failed", "Failed to load image"), false);
            return;
        }
        setLoading(true);
        updateActionStates();
        final Uri uri = sourceUri;
        WORKER.execute(new Runnable() {
            @Override
            public void run() {
                final Bitmap decoded = decodeOrientedBitmap(uri, MAX_EDIT_DIMENSION);
                final Bitmap previewBase = decoded != null
                        ? downscaleIfNeeded(decoded, MAX_PREVIEW_DIMENSION)
                        : null;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed) {
                            recycleSafely(previewBase != decoded ? previewBase : null);
                            recycleSafely(decoded);
                            return;
                        }
                        setLoading(false);
                        if (decoded == null) {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("photo_editor.load_failed",
                                            "Failed to load image"), false);
                            updateActionStates();
                            return;
                        }
                        sourceBitmap = decoded;
                        previewBaseBitmap = previewBase != null ? previewBase : decoded;
                        rebuildTransformedPreview();
                        updateActionStates();
                    }
                });
            }
        });
    }

    private Bitmap decodeOrientedBitmap(Uri uri, int maxDim) {
        InputStream boundsStream = null;
        InputStream exifStream = null;
        InputStream decodeStream = null;
        Bitmap raw = null;
        try {
            boundsStream = openUriStream(uri);
            if (boundsStream == null) return null;
            BitmapFactory.Options boundsOpts = new BitmapFactory.Options();
            boundsOpts.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(boundsStream, null, boundsOpts);
            closeQuietly(boundsStream);
            boundsStream = null;

            int width = boundsOpts.outWidth;
            int height = boundsOpts.outHeight;
            if (width <= 0 || height <= 0) return null;

            int orientation = ExifInterface.ORIENTATION_NORMAL;
            try {
                exifStream = openUriStream(uri);
                if (exifStream != null) {
                    ExifInterface exif = new ExifInterface(exifStream);
                    orientation = exif.getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL);
                }
            } catch (Throwable ignored) {
                orientation = ExifInterface.ORIENTATION_NORMAL;
            } finally {
                closeQuietly(exifStream);
                exifStream = null;
            }

            int sampleSize = calculateInSampleSize(width, height, maxDim);
            decodeStream = openUriStream(uri);
            if (decodeStream == null) return null;
            BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
            decodeOpts.inSampleSize = sampleSize;
            decodeOpts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            raw = BitmapFactory.decodeStream(decodeStream, null, decodeOpts);
            closeQuietly(decodeStream);
            decodeStream = null;
            if (raw == null) return null;

            Bitmap oriented = applyExifOrientation(raw, orientation);
            if (oriented != raw) {
                recycleSafely(raw);
            }
            Bitmap scaled = downscaleIfNeeded(oriented, maxDim);
            if (scaled != oriented) {
                recycleSafely(oriented);
            }
            return scaled;
        } catch (Throwable t) {
            Log.w(TAG, "photo decode failed: " + uri, t);
            recycleSafely(raw);
            return null;
        } finally {
            closeQuietly(boundsStream);
            closeQuietly(exifStream);
            closeQuietly(decodeStream);
        }
    }

    private InputStream openUriStream(Uri uri) {
        if (uri == null) return null;
        try {
            String scheme = uri.getScheme();
            if (scheme == null || "file".equalsIgnoreCase(scheme)) {
                String path = uri.getPath();
                if (path != null && !path.isEmpty()) {
                    return new FileInputStream(path);
                }
            }
            ContentResolver resolver = activity.getContentResolver();
            return resolver != null ? resolver.openInputStream(uri) : null;
        } catch (Throwable t) {
            Log.w(TAG, "open stream failed: " + uri, t);
            return null;
        }
    }

    private static int calculateInSampleSize(int width, int height, int maxDim) {
        int longest = Math.max(width, height);
        int sample = 1;
        while ((longest / sample) > maxDim * 2) {
            sample *= 2;
        }
        return Math.max(1, sample);
    }

    private static Bitmap downscaleIfNeeded(Bitmap src, int maxDim) {
        if (src == null) return null;
        int w = src.getWidth();
        int h = src.getHeight();
        int longest = Math.max(w, h);
        if (longest <= maxDim) return src;
        float scale = (float) maxDim / (float) longest;
        int outW = Math.max(1, Math.round(w * scale));
        int outH = Math.max(1, Math.round(h * scale));
        Bitmap scaled = Bitmap.createScaledBitmap(src, outW, outH, true);
        return scaled != null ? scaled : src;
    }

    private static Bitmap applyExifOrientation(Bitmap src, int orientation) {
        if (src == null) return null;
        Matrix matrix = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.setScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.setRotate(180f);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.setRotate(180f);
                matrix.postScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                matrix.setRotate(90f);
                matrix.postScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.setRotate(90f);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                matrix.setRotate(-90f);
                matrix.postScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.setRotate(-90f);
                break;
            default:
                return src;
        }
        try {
            Bitmap transformed = Bitmap.createBitmap(
                    src, 0, 0, src.getWidth(), src.getHeight(), matrix, true);
            return transformed != null ? transformed : src;
        } catch (Throwable ignored) {
            return src;
        }
    }

    private void rebuildTransformedPreview() {
        if (previewBaseBitmap == null || previewImage == null) return;
        Bitmap oldPreview = transformedPreviewBitmap;
        transformedPreviewBitmap = buildTransformedBitmap(
                previewBaseBitmap, rotationDegrees, flipHorizontal, selectedAspect, false);
        previewImage.setImageBitmap(transformedPreviewBitmap);
        applyColorFilterToPreview();
        if (oldPreview != null && oldPreview != transformedPreviewBitmap
                && oldPreview != previewBaseBitmap && oldPreview != sourceBitmap) {
            recycleSafely(oldPreview);
        }
    }

    private Bitmap buildTransformedBitmap(Bitmap base, int rotDeg, boolean flipH,
                                          int aspectId, boolean applyFilters) {
        int bw = base.getWidth();
        int bh = base.getHeight();
        Bitmap rotated = base;
        if (rotDeg != 0 || flipH) {
            Matrix matrix = new Matrix();
            if (flipH) matrix.postScale(-1f, 1f);
            if (rotDeg != 0) matrix.postRotate(rotDeg);
            rotated = Bitmap.createBitmap(base, 0, 0, bw, bh, matrix, true);
        }

        int rw = rotated.getWidth();
        int rh = rotated.getHeight();
        int cropX = 0;
        int cropY = 0;
        int cropW = rw;
        int cropH = rh;

        float ratio = aspectRatioFor(aspectId);
        if (ratio > 0f && rw > 0 && rh > 0) {
            float currentRatio = (float) rw / (float) rh;
            if (currentRatio > ratio) {
                cropW = Math.max(1, Math.round(rh * ratio));
                cropX = Math.max(0, (rw - cropW) / 2);
            } else if (currentRatio < ratio) {
                cropH = Math.max(1, Math.round(rw / ratio));
                cropY = Math.max(0, (rh - cropH) / 2);
            }
        }

        Bitmap cropped = rotated;
        if (cropX != 0 || cropY != 0 || cropW != rw || cropH != rh) {
            cropped = Bitmap.createBitmap(rotated, cropX, cropY, cropW, cropH);
            if (rotated != base) recycleSafely(rotated);
        }

        if (!applyFilters) {
            if (cropped == base) {
                return base.copy(Bitmap.Config.ARGB_8888, false);
            }
            return cropped;
        }

        Bitmap out = Bitmap.createBitmap(
                cropped.getWidth(), cropped.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setColorFilter(new ColorMatrixColorFilter(buildColorMatrix()));
        canvas.drawBitmap(cropped, 0f, 0f, paint);
        if (cropped != base) recycleSafely(cropped);
        return out;
    }

    private ColorMatrix buildColorMatrix() {
        ColorMatrix result = new ColorMatrix();
        float sat = grayscale ? 0f : (saturation / 100f);
        result.setSaturation(sat);

        float c = contrast / 100f;
        float translate = (-0.5f * c + 0.5f) * 255f + brightness;
        ColorMatrix contrastBrightness = new ColorMatrix(new float[]{
                c, 0f, 0f, 0f, translate,
                0f, c, 0f, 0f, translate,
                0f, 0f, c, 0f, translate,
                0f, 0f, 0f, 1f, 0f
        });
        result.postConcat(contrastBrightness);
        if (filterIndex != FILTER_ORIGINAL) {
            result.postConcat(buildFilterColorMatrix());
        }
        return result;
    }

    private void applyColorFilterToPreview() {
        if (previewImage == null) return;
        if (brightness == 0 && contrast == 100 && saturation == 100 && !grayscale
                && filterIndex == FILTER_ORIGINAL) {
            previewImage.clearColorFilter();
        } else {
            previewImage.setColorFilter(new ColorMatrixColorFilter(buildColorMatrix()));
        }
    }

    private void resetAllAdjustments() {
        selectedAspect = ASPECT_FREE;
        rotationDegrees = 0;
        flipHorizontal = false;
        brightness = 0;
        contrast = 100;
        saturation = 100;
        grayscale = false;
        filterIndex = FILTER_ORIGINAL;
        activeTool = TOOL_NONE;
        overlayItems.clear();
        if (overlayView != null) {
            overlayView.cancelGesture();
            overlayView.setActiveTool(TOOL_NONE);
            overlayView.invalidate();
        }

        if (brightnessBar != null) brightnessBar.setProgress(100);
        if (contrastBar != null) contrastBar.setProgress(100);
        if (saturationBar != null) saturationBar.setProgress(100);

        updateAspectPillStyles();
        updateTransformChipStyles();
        updateGrayscalePillStyle();
        updateFilterPillStyles();
        updateAdjustmentLabels();
        updateToolStyles();
        rebuildTransformedPreview();
    }

    private void saveEditedPhoto() {
        if (loading || saving || sourceBitmap == null) return;
        saving = true;
        setLoading(true);
        updateActionStates();

        final Bitmap base = sourceBitmap;
        final int rot = rotationDegrees;
        final boolean flip = flipHorizontal;
        final int aspect = selectedAspect;
        final ColorMatrix matrixCopy = buildColorMatrix();
        final List<OverlayItem> overlaysCopy = new ArrayList<>();
        for (OverlayItem item : overlayItems) {
            if (item != null) overlaysCopy.add(item.copy());
        }

        WORKER.execute(new Runnable() {
            @Override
            public void run() {
                File outFile = null;
                Bitmap rendered = null;
                FileOutputStream fos = null;
                try {
                    Bitmap transformed = buildTransformedBitmap(base, rot, flip, aspect, false);
                    rendered = Bitmap.createBitmap(
                            transformed.getWidth(),
                            transformed.getHeight(),
                            Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(rendered);
                    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                    paint.setColorFilter(new ColorMatrixColorFilter(matrixCopy));
                    canvas.drawBitmap(transformed, 0f, 0f, paint);
                    if (transformed != base) recycleSafely(transformed);
                    renderOverlays(rendered, canvas, overlaysCopy);

                    outFile = new File(activity.getCacheDir(),
                            "harpy_edited_" + System.currentTimeMillis() + ".jpg");
                    fos = new FileOutputStream(outFile);
                    boolean ok = rendered.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos);
                    fos.flush();
                    if (!ok || !outFile.exists() || outFile.length() == 0L) {
                        if (outFile.exists()) {
                            //noinspection ResultOfMethodCallIgnored
                            outFile.delete();
                        }
                        outFile = null;
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "photo save failed", t);
                    if (outFile != null && outFile.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        outFile.delete();
                    }
                    outFile = null;
                } finally {
                    closeQuietly(fos);
                    recycleSafely(rendered);
                }

                final File savedFile = outFile;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        saving = false;
                        if (destroyed) return;
                        setLoading(false);
                        updateActionStates();
                        if (savedFile == null) {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("photo_editor.save_failed",
                                            "Failed to save image"), false);
                            return;
                        }
                        if (host != null) {
                            host.onPhotoEditorSaved(Uri.fromFile(savedFile));
                        }
                    }
                });
            }
        });
    }

    private void updateAdjustmentLabels() {
        if (brightnessValue != null) {
            brightnessValue.setText((brightness > 0 ? "+" : "") + brightness);
        }
        if (contrastValue != null) {
            contrastValue.setText(contrast + "%");
        }
        if (saturationValue != null) {
            saturationValue.setText(grayscale ? "0%" : (saturation + "%"));
        }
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
        if (controlsCard != null) controlsCard.setBackground(roundedShape(theme.card, 12f));
        if (cropLabel != null) cropLabel.setTextColor(theme.subtext);
        if (adjustLabel != null) adjustLabel.setTextColor(theme.subtext);
        if (filterHeaderLabel != null) filterHeaderLabel.setTextColor(theme.subtext);
        if (toolHeaderLabel != null) toolHeaderLabel.setTextColor(theme.subtext);
        if (brightnessLabel != null) brightnessLabel.setTextColor(theme.text);
        if (brightnessValue != null) brightnessValue.setTextColor(theme.primary);
        if (contrastLabel != null) contrastLabel.setTextColor(theme.text);
        if (contrastValue != null) contrastValue.setTextColor(theme.primary);
        if (saturationLabel != null) saturationLabel.setTextColor(theme.text);
        if (saturationValue != null) saturationValue.setTextColor(theme.primary);
        styleSeekBar(brightnessBar);
        styleSeekBar(contrastBar);
        styleSeekBar(saturationBar);
        updateAspectPillStyles();
        updateTransformChipStyles();
        updateGrayscalePillStyle();
        updateFilterPillStyles();
        updateToolStyles();
    }

    private void styleSeekBar(SeekBar bar) {
        if (bar == null) return;
        bar.setProgressTintList(ColorStateList.valueOf(theme.primary));
        bar.setThumbTintList(ColorStateList.valueOf(theme.primary));
        bar.setProgressBackgroundTintList(
                ColorStateList.valueOf(HarpyTheme.withAlpha(theme.text, 0x33)));
    }

    private void updateAspectPillStyles() {
        for (int i = 0; i < aspectPills.length; i++) {
            TextView pill = aspectPills[i];
            if (pill == null) continue;
            boolean active = ASPECT_IDS[i] == selectedAspect;
            stylePill(pill, active);
            HarpyA11y.tab(pill, pill.getText(), active);
        }
    }

    private void updateTransformChipStyles() {
        if (rotateButton != null) {
            rotateButton.setBackground(HarpyButtons.rippleSurface(activity, theme,
                    HarpyTheme.withAlpha(theme.text, 0x10),
                    HarpyTheme.withAlpha(theme.divider, 0x44), Math.max(1, dp(1)), 10,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        }
        if (rotateIcon != null) HarpyIcons.setColor(rotateIcon, theme.text);
        if (rotateText != null) rotateText.setTextColor(theme.text);

        if (flipButton != null) {
            int bg = flipHorizontal ? theme.primary : HarpyTheme.withAlpha(theme.text, 0x10);
            int stroke = flipHorizontal ? 0 : HarpyTheme.withAlpha(theme.divider, 0x44);
            int fg = flipHorizontal ? theme.onPrimary : theme.text;
            flipButton.setBackground(HarpyButtons.rippleSurface(activity, theme,
                    bg, stroke, stroke == 0 ? 0 : Math.max(1, dp(1)), 10,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
            if (flipText != null) flipText.setTextColor(fg);
        }

        if (resetButton != null) {
            resetButton.setBackground(HarpyButtons.rippleSurface(activity, theme,
                    HarpyTheme.withAlpha(theme.text, 0x10),
                    HarpyTheme.withAlpha(theme.divider, 0x44), Math.max(1, dp(1)), 10,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        }
        if (resetIcon != null) HarpyIcons.setColor(resetIcon, theme.text);
        if (resetText != null) resetText.setTextColor(theme.text);
    }

    private void updateGrayscalePillStyle() {
        if (grayscalePill == null) return;
        stylePill(grayscalePill, grayscale);
        HarpyA11y.tab(grayscalePill, grayscalePill.getText(), grayscale);
    }

    private void stylePill(TextView pill, boolean active) {
        if (active) {
            pill.setTextColor(theme.onPrimary);
            pill.setBackground(HarpyButtons.rippleSurface(activity, theme, theme.primary,
                    0, 0, 16, HarpyTheme.withAlpha(theme.onPrimary, 0x3D)));
        } else {
            pill.setTextColor(theme.text);
            pill.setBackground(HarpyButtons.rippleSurface(activity, theme,
                    Color.TRANSPARENT, HarpyTheme.withAlpha(theme.divider, 0x66),
                    Math.max(1, dp(1)), 16,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        }
    }

    private void setLoading(boolean value) {
        loading = value;
        if (loadingOverlay != null) {
            loadingOverlay.setVisibility(value ? View.VISIBLE : View.GONE);
        }
    }

    private void updateActionStates() {
        boolean ready = !loading && !saving && sourceBitmap != null;
        HarpyButtons.setEnabled(saveButton, ready);
        HarpyButtons.setEnabled(rotateButton, ready);
        HarpyButtons.setEnabled(flipButton, ready);
        HarpyButtons.setEnabled(resetButton, ready);
        HarpyButtons.setEnabled(grayscalePill, ready);
        for (TextView pill : aspectPills) {
            HarpyButtons.setEnabled(pill, ready);
        }
        if (brightnessBar != null) brightnessBar.setEnabled(ready);
        if (contrastBar != null) contrastBar.setEnabled(ready);
        if (saturationBar != null) saturationBar.setEnabled(ready);
        updateFilterPillStyles();
        updateToolStyles();
    }

    private static float aspectRatioFor(int aspectId) {
        for (int i = 0; i < ASPECT_IDS.length; i++) {
            if (ASPECT_IDS[i] == aspectId) return ASPECT_RATIOS[i];
        }
        return 0f;
    }

    @Override
    public boolean onBackPressed() {
        if (saving) return true;
        if (host != null) {
            host.onPhotoEditorCancel();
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
        if (previewImage != null) previewImage.setImageBitmap(null);
        Bitmap oldTransformed = transformedPreviewBitmap;
        Bitmap oldPreviewBase = previewBaseBitmap;
        Bitmap oldSource = sourceBitmap;
        transformedPreviewBitmap = null;
        previewBaseBitmap = null;
        sourceBitmap = null;
        if (oldTransformed != null && oldTransformed != oldPreviewBase
                && oldTransformed != oldSource) {
            recycleSafely(oldTransformed);
        }
        if (oldPreviewBase != null && oldPreviewBase != oldSource) {
            recycleSafely(oldPreviewBase);
        }
        recycleSafely(oldSource);
    }

    private void renderOverlays(Bitmap rendered, Canvas canvas, List<OverlayItem> items) {
        if (rendered == null || canvas == null || items == null || items.isEmpty()) return;
        int width = rendered.getWidth();
        int height = rendered.getHeight();
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (OverlayItem item : items) {
            if (item == null) continue;
            if (item.type == OVERLAY_DRAW) {
                drawStrokeOnCanvas(canvas, paint, item, 0f, 0f, width, height);
            } else if (item.type == OVERLAY_TEXT) {
                drawTextOnCanvas(canvas, paint, item, 0f, 0f, width, height);
            }
        }
        for (OverlayItem item : items) {
            if (item == null || item.type != OVERLAY_REDACT) continue;
            pixelateRegion(rendered, item.x1, item.y1, item.x2, item.y2);
        }
    }

    private static void drawStrokeOnCanvas(Canvas canvas, Paint paint, OverlayItem item,
                                           float left, float top, float width, float height) {
        if (item.points == null || item.points.length < 4) return;
        Path path = new Path();
        float px = left + item.points[0] * width;
        float py = top + item.points[1] * height;
        path.moveTo(px, py);
        for (int i = 2; i + 1 < item.points.length; i += 2) {
            float x = left + item.points[i] * width;
            float y = top + item.points[i + 1] * height;
            path.lineTo(x, y);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0xFFFFD54F);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(Math.max(3f, 0.014f * Math.min(width, height)));
        paint.setColorFilter(null);
        canvas.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private static void drawTextOnCanvas(Canvas canvas, Paint paint, OverlayItem item,
                                         float left, float top, float width, float height) {
        if (item.text == null || item.text.isEmpty()) return;
        float cx = left + item.x * width;
        float cy = top + item.y * height;
        float textSize = Math.max(12f, 0.085f * Math.min(width, height));
        paint.setStyle(Paint.Style.FILL);
        paint.setColorFilter(null);
        paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(textSize);
        String[] lines = item.text.split("\n");
        float lineHeight = textSize * 1.2f;
        float maxWidth = 0f;
        for (String line : lines) {
            maxWidth = Math.max(maxWidth, paint.measureText(line));
        }
        float totalHeight = lineHeight * lines.length;
        float topY = cy - totalHeight / 2f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x88000000);
        float padX = textSize * 0.25f;
        canvas.drawRoundRect(new RectF(cx - maxWidth / 2f - padX,
                topY - textSize * 0.15f, cx + maxWidth / 2f + padX,
                topY + totalHeight + textSize * 0.1f), textSize * 0.18f, textSize * 0.18f, paint);
        paint.setColor(Color.WHITE);
        for (int i = 0; i < lines.length; i++) {
            canvas.drawText(lines[i], cx, topY + textSize + i * lineHeight, paint);
        }
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(android.graphics.Typeface.DEFAULT);
    }

    private static void pixelateRegion(Bitmap bitmap, float n1, float m1, float n2, float m2) {
        if (bitmap == null) return;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width <= 0 || height <= 0) return;
        float minX = Math.min(n1, n2);
        float maxX = Math.max(n1, n2);
        float minY = Math.min(m1, m2);
        float maxY = Math.max(m1, m2);
        int left = Math.max(0, Math.min(width - 1, Math.round(minX * width)));
        int top = Math.max(0, Math.min(height - 1, Math.round(minY * height)));
        int right = Math.max(0, Math.min(width, Math.round(maxX * width)));
        int bottom = Math.max(0, Math.min(height, Math.round(maxY * height)));
        if (right - left < 2 || bottom - top < 2) return;
        int block = Math.max(8, Math.min(width, height) / 42);
        int sampleStep = Math.max(1, block / 4);
        for (int by = top; by < bottom; by += block) {
            int bh = Math.min(block, bottom - by);
            for (int bx = left; bx < right; bx += block) {
                int bw = Math.min(block, right - bx);
                long sumR = 0L;
                long sumG = 0L;
                long sumB = 0L;
                int count = 0;
                for (int y = by; y < by + bh; y += sampleStep) {
                    for (int x = bx; x < bx + bw; x += sampleStep) {
                        int p = bitmap.getPixel(x, y);
                        sumR += (p >> 16) & 0xFF;
                        sumG += (p >> 8) & 0xFF;
                        sumB += p & 0xFF;
                        count++;
                    }
                }
                if (count <= 0) continue;
                int color = 0xFF000000
                        | ((int) (sumR / count) << 16)
                        | ((int) (sumG / count) << 8)
                        | (int) (sumB / count);
                int[] pixels = new int[bw * bh];
                for (int i = 0; i < pixels.length; i++) pixels[i] = color;
                bitmap.setPixels(pixels, 0, bw, bx, by, bw, bh);
            }
        }
    }

    private final class OverlayView extends View {
        private final Paint previewPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF imageRect = new RectF();
        private int tool = TOOL_NONE;
        private final List<Float> pendingPoints = new ArrayList<>();
        private boolean pendingDraw;
        private boolean pendingRedact;
        private float redactStartX;
        private float redactStartY;
        private float redactEndX;
        private float redactEndY;
        private int draggingTextIndex = -1;

        OverlayView(Context context) {
            super(context);
            previewPaint.setStrokeCap(Paint.Cap.ROUND);
            previewPaint.setStrokeJoin(Paint.Join.ROUND);
            setFocusable(false);
        }

        void setActiveTool(int tool) {
            this.tool = tool;
            if (tool != TOOL_NONE) cancelGesture();
        }

        void cancelGesture() {
            pendingDraw = false;
            pendingRedact = false;
            pendingPoints.clear();
            draggingTextIndex = -1;
            invalidate();
        }

        private boolean computeImageRect() {
            int vw = getWidth();
            int vh = getHeight();
            if (vw <= 0 || vh <= 0) return false;
            int iw = 0;
            int ih = 0;
            if (transformedPreviewBitmap != null) {
                iw = transformedPreviewBitmap.getWidth();
                ih = transformedPreviewBitmap.getHeight();
            } else if (previewImage != null && previewImage.getDrawable() != null) {
                iw = previewImage.getDrawable().getIntrinsicWidth();
                ih = previewImage.getDrawable().getIntrinsicHeight();
            }
            if (iw <= 0 || ih <= 0) return false;
            float scale = Math.min((float) vw / (float) iw, (float) vh / (float) ih);
            float dw = iw * scale;
            float dh = ih * scale;
            float left = (vw - dw) / 2f;
            float top = (vh - dh) / 2f;
            imageRect.set(left, top, left + dw, top + dh);
            return true;
        }

        private float normX(float x) {
            if (imageRect.width() <= 0f) return 0f;
            return Math.max(0f, Math.min(1f, (x - imageRect.left) / imageRect.width()));
        }

        private float normY(float y) {
            if (imageRect.height() <= 0f) return 0f;
            return Math.max(0f, Math.min(1f, (y - imageRect.top) / imageRect.height()));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (!computeImageRect()) return;
            canvas.save();
            canvas.clipRect(imageRect);
            for (OverlayItem item : overlayItems) {
                if (item == null || item.type == OVERLAY_REDACT) continue;
                if (item.type == OVERLAY_DRAW) {
                    drawStrokeOnCanvas(canvas, previewPaint, item,
                            imageRect.left, imageRect.top, imageRect.width(), imageRect.height());
                } else if (item.type == OVERLAY_TEXT) {
                    drawTextOnCanvas(canvas, previewPaint, item,
                            imageRect.left, imageRect.top, imageRect.width(), imageRect.height());
                }
            }
            for (OverlayItem item : overlayItems) {
                if (item == null || item.type != OVERLAY_REDACT) continue;
                drawRedactPreview(canvas, item.x1, item.y1, item.x2, item.y2);
            }
            if (pendingDraw && pendingPoints.size() >= 4) {
                float[] pts = new float[pendingPoints.size()];
                for (int i = 0; i < pts.length; i++) pts[i] = pendingPoints.get(i);
                OverlayItem temp = new OverlayItem();
                temp.type = OVERLAY_DRAW;
                temp.points = pts;
                drawStrokeOnCanvas(canvas, previewPaint, temp,
                        imageRect.left, imageRect.top, imageRect.width(), imageRect.height());
            }
            if (pendingRedact) {
                drawRedactPreview(canvas, redactStartX, redactStartY, redactEndX, redactEndY);
            }
            canvas.restore();
        }

        private void drawRedactPreview(Canvas canvas, float n1, float m1, float n2, float m2) {
            float x1 = imageRect.left + Math.min(n1, n2) * imageRect.width();
            float x2 = imageRect.left + Math.max(n1, n2) * imageRect.width();
            float y1 = imageRect.top + Math.min(m1, m2) * imageRect.height();
            float y2 = imageRect.top + Math.max(m1, m2) * imageRect.height();
            RectF r = new RectF(x1, y1, x2, y2);
            previewPaint.setStyle(Paint.Style.FILL);
            previewPaint.setColor(0xD9000000);
            previewPaint.setColorFilter(null);
            canvas.drawRect(r, previewPaint);
            previewPaint.setStyle(Paint.Style.STROKE);
            previewPaint.setStrokeWidth(1f);
            previewPaint.setColor(0x33FFFFFF);
            int step = Math.max(6, dp(6));
            canvas.save();
            canvas.clipRect(r);
            for (float x = x1 - (y2 - y1); x < x2; x += step) {
                canvas.drawLine(x, y2, x + (y2 - y1), y1, previewPaint);
            }
            canvas.restore();
            previewPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (loading || saving || sourceBitmap == null) return false;
            if (!computeImageRect()) return false;
            float nx = normX(event.getX());
            float ny = normY(event.getY());
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    if (tool == TOOL_DRAW) {
                        pendingDraw = true;
                        pendingPoints.clear();
                        pendingPoints.add(nx);
                        pendingPoints.add(ny);
                        invalidate();
                        return true;
                    }
                    if (tool == TOOL_REDACT) {
                        pendingRedact = true;
                        redactStartX = nx;
                        redactStartY = ny;
                        redactEndX = nx;
                        redactEndY = ny;
                        invalidate();
                        return true;
                    }
                    float best = 0.16f;
                    int found = -1;
                    for (int i = overlayItems.size() - 1; i >= 0; i--) {
                        OverlayItem item = overlayItems.get(i);
                        if (item == null || item.type != OVERLAY_TEXT) continue;
                        float dx = item.x - nx;
                        float dy = item.y - ny;
                        float dist = (float) Math.sqrt(dx * dx + dy * dy);
                        if (dist < best) {
                            best = dist;
                            found = i;
                        }
                    }
                    if (found >= 0) {
                        draggingTextIndex = found;
                        return true;
                    }
                    return false;
                }
                case MotionEvent.ACTION_MOVE: {
                    if (pendingDraw) {
                        pendingPoints.add(nx);
                        pendingPoints.add(ny);
                        invalidate();
                        return true;
                    }
                    if (pendingRedact) {
                        redactEndX = nx;
                        redactEndY = ny;
                        invalidate();
                        return true;
                    }
                    if (draggingTextIndex >= 0 && draggingTextIndex < overlayItems.size()) {
                        OverlayItem item = overlayItems.get(draggingTextIndex);
                        item.x = nx;
                        item.y = ny;
                        invalidate();
                        return true;
                    }
                    break;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (pendingDraw) {
                        pendingDraw = false;
                        if (pendingPoints.size() >= 4) {
                            OverlayItem item = new OverlayItem();
                            item.type = OVERLAY_DRAW;
                            item.points = new float[pendingPoints.size()];
                            for (int i = 0; i < item.points.length; i++) {
                                item.points[i] = pendingPoints.get(i);
                            }
                            overlayItems.add(item);
                        }
                        pendingPoints.clear();
                        refreshOverlayState();
                        return true;
                    }
                    if (pendingRedact) {
                        pendingRedact = false;
                        if (Math.abs(redactEndX - redactStartX) > 0.015f
                                || Math.abs(redactEndY - redactStartY) > 0.015f) {
                            OverlayItem item = new OverlayItem();
                            item.type = OVERLAY_REDACT;
                            item.x1 = redactStartX;
                            item.y1 = redactStartY;
                            item.x2 = redactEndX;
                            item.y2 = redactEndY;
                            overlayItems.add(item);
                        }
                        refreshOverlayState();
                        return true;
                    }
                    if (draggingTextIndex >= 0) {
                        draggingTextIndex = -1;
                        return true;
                    }
                    break;
                }
                default:
                    break;
            }
            return super.onTouchEvent(event);
        }
    }

    private GradientDrawable roundedShape(int color, float radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dp(radiusDp));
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

    private static void closeQuietly(Closeable closeable) {
        if (closeable == null) return;
        try {
            closeable.close();
        } catch (Throwable ignored) {
        }
    }
}
