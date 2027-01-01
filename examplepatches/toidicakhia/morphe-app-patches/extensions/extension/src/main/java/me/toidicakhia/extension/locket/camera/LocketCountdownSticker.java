package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.time.LocalDate;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** A customizable, resizable date/countdown sticker baked into a photo draft from the review screen. */
public final class LocketCountdownSticker {
    private static final String TAG = "LocketCountdownSticker";

    static final float MIN_SCALE = 0.45f;
    static final float MAX_SCALE = 1.45f;
    static final float DEFAULT_SCALE = 0.78f;

    private static final int MODE_COUNTDOWN = 0;
    private static final int MODE_MILESTONE = 1;
    private static final int MODE_DATE_ONLY = 2;

    private static final int STYLE_GLASS = 0;
    private static final int STYLE_LIGHT = 1;
    private static final int STYLE_SOLID = 2;
    private static final int STYLE_MINIMAL = 3;

    private static final String[] STYLE_LABELS = {"Glass", "Light", "Solid", "Minimal"};
    private static final int[] ACCENT_COLORS = {
        0xFFFFFFFF,
        0xFFFFB800,
        0xFFFF5A5F,
        0xFF38BDF8,
        0xFF34D399,
        0xFFA78BFA,
    };

    private static WeakReference<Activity> hostRef = new WeakReference<>(null);
    private static boolean open;

    private LocketCountdownSticker() {}

    public static void apply(Activity activity) {
        hostRef = new WeakReference<>(activity);
        LocketCaptureBridge.addListener(LocketCountdownSticker::syncButton);
        // Wait until Locket has set its content, which would replace the button.
        new Handler(Looper.getMainLooper()).post(LocketCountdownSticker::syncButton);
    }

    public static void syncButton() {
        Activity activity = hostRef.get();
        LocketReviewButtons.sync(activity, LocketReviewButtons.POSITION_STICKER,
                LocketSettings.COUNTDOWN_STICKER.isActive(), "locket.countdown_sticker_short", () -> open(activity));
    }

    private static void open(Activity activity) {
        LocketCaptureBridge.Photo photo = LocketCaptureBridge.currentPhoto();
        if (photo == null || open) {
            return;
        }
        open = true;
        new Thread(() -> {
            Bitmap decoded = null;
            float initX = 0.5f;
            float initY = 0.5f;
            float initZoom = 1f;
            try {
                decoded = LocketPhotoEditor.decodeUpright(photo.file, 3000);
                if (decoded != null) {
                    try {
                        Object draftCrop = LocketDraftReflect.readField(photo.draft, "g");
                        initX = (Float) LocketDraftReflect.readField(draftCrop, "a");
                        initY = (Float) LocketDraftReflect.readField(draftCrop, "b");
                        initZoom = (Float) LocketDraftReflect.readField(draftCrop, "c");
                    } catch (Throwable ignored) {
                        initX = 0.5f;
                        initY = 0.5f;
                        initZoom = 1f;
                    }
                }
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Could not read photo", error);
            }
            Bitmap source = decoded;
            float startX = initX;
            float startY = initY;
            float startZoom = initZoom;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (source == null || !LocketUiKit.isActivityAlive(activity)) {
                    if (source != null && !source.isRecycled()) {
                        source.recycle();
                    }
                    open = false;
                    LocketUiKit.toast(activity, LocketStrings.t("locket.photo_edit_failed"));
                    return;
                }
                LocketCropMath photoMath = new LocketCropMath(source.getWidth(), source.getHeight());
                photoMath.start(startX, startY, startZoom);
                showEditor(activity, photo, source, photoMath, startX, startY, startZoom);
            });
        }, "locket-sticker-open").start();
    }

    private static void showEditor(Activity activity, LocketCaptureBridge.Photo photo, Bitmap source,
            LocketCropMath photoMath, float initialRelX, float initialRelY, float initialZoom) {
        State state = new State();
        state.initialRelX = initialRelX;
        state.initialRelY = initialRelY;
        state.initialZoom = initialZoom;
        Typeface boldFont = LocketFonts.brandBold(activity);
        Typeface semiBoldFont = LocketFonts.brandSemiBold(activity);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF101012);
        int pad = LocketUiKit.dp(activity, 14);
        root.setPadding(pad, pad + LocketPhotoEditor.topInset(activity),
                pad, pad + LocketPhotoEditor.bottomInset(activity));

        // Size slider declared before preview so pinch-to-zoom keeps it in sync.
        SeekBar sizeSlider = new SeekBar(activity);
        sizeSlider.setMax(100);
        sizeSlider.setProgress(scaleToProgress(state.scale));
        sizeSlider.setProgressTintList(ColorStateList.valueOf(LocketUiKit.COLOR_ACCENT));
        sizeSlider.setThumbTintList(ColorStateList.valueOf(LocketUiKit.COLOR_ACCENT));

        Preview preview = new Preview(activity, source, photoMath, state, boldFont, semiBoldFont,
                scale -> sizeSlider.setProgress(scaleToProgress(scale)));
        root.addView(preview, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Sticker / Photo target toggle + Reset crop pill bar
        LinearLayout targetRow = new LinearLayout(activity);
        targetRow.setOrientation(LinearLayout.HORIZONTAL);
        targetRow.setGravity(Gravity.CENTER);
        targetRow.setPadding(0, LocketUiKit.dp(activity, 8), 0, LocketUiKit.dp(activity, 2));
        TextView stickerTarget = buildTargetPill(activity, "Sticker", semiBoldFont);
        TextView photoTarget = buildTargetPill(activity, "Photo", semiBoldFont);
        TextView resetCrop = buildTargetPill(activity, "Reset", semiBoldFont);
        TextView[] targetToggle = {stickerTarget, photoTarget};
        stickerTarget.setOnClickListener(v -> {
            state.editPhotoMode = false;
            updateStyleChips(activity, targetToggle, 0);
        });
        photoTarget.setOnClickListener(v -> {
            state.editPhotoMode = true;
            updateStyleChips(activity, targetToggle, 1);
        });
        resetCrop.setTextColor(0xFFE5E5EA);
        resetCrop.setBackground(LocketUiKit.roundedRect(0xFF1C1C22,
                LocketUiKit.dp(activity, 14), LocketUiKit.dp(activity, 1), 0x26FFFFFF));
        resetCrop.setOnClickListener(v -> {
            photoMath.start(state.initialRelX, state.initialRelY, state.initialZoom);
            preview.invalidate();
        });
        updateStyleChips(activity, targetToggle, 0);
        int targetGap = LocketUiKit.dp(activity, 6);
        for (TextView pill : new TextView[] {stickerTarget, photoTarget, resetCrop}) {
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pillLp.setMarginStart(targetGap);
            pillLp.setMarginEnd(targetGap);
            targetRow.addView(pill, pillLp);
        }
        root.addView(targetRow);

        // Size slider row
        LinearLayout sizeRow = new LinearLayout(activity);
        sizeRow.setOrientation(LinearLayout.HORIZONTAL);
        sizeRow.setGravity(Gravity.CENTER_VERTICAL);
        sizeRow.setPadding(0, LocketUiKit.dp(activity, 8), 0, LocketUiKit.dp(activity, 6));
        TextView sizeLabel = new TextView(activity);
        sizeLabel.setText("Size");
        sizeLabel.setTextSize(12f);
        sizeLabel.setTextColor(0xFFB0B0B8);
        sizeLabel.setTypeface(semiBoldFont);
        sizeRow.addView(sizeLabel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sizeSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) {
                    state.scale = progressToScale(progress);
                    preview.invalidate();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {}

            @Override
            public void onStopTrackingTouch(SeekBar bar) {}
        });
        LinearLayout.LayoutParams sliderLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        sliderLp.setMarginStart(LocketUiKit.dp(activity, 8));
        sizeRow.addView(sizeSlider, sliderLp);
        root.addView(sizeRow);

        // Style chips + accent color swatches
        LinearLayout styleRow = new LinearLayout(activity);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        styleRow.setGravity(Gravity.CENTER);
        styleRow.setPadding(0, LocketUiKit.dp(activity, 4), 0, LocketUiKit.dp(activity, 6));
        TextView[] styleButtons = new TextView[STYLE_LABELS.length];
        for (int i = 0; i < STYLE_LABELS.length; i++) {
            final int styleIndex = i;
            TextView chip = new TextView(activity);
            chip.setText(STYLE_LABELS[i]);
            chip.setTextSize(12f);
            chip.setTypeface(semiBoldFont);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(LocketUiKit.dp(activity, 12), LocketUiKit.dp(activity, 6),
                    LocketUiKit.dp(activity, 12), LocketUiKit.dp(activity, 6));
            chip.setOnClickListener(v -> {
                state.style = styleIndex;
                updateStyleChips(activity, styleButtons, state.style);
                preview.invalidate();
            });
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            int gap = LocketUiKit.dp(activity, 4);
            chipLp.setMarginStart(gap);
            chipLp.setMarginEnd(gap);
            styleRow.addView(chip, chipLp);
            styleButtons[i] = chip;
        }
        updateStyleChips(activity, styleButtons, state.style);
        root.addView(styleRow);

        LinearLayout colorRow = new LinearLayout(activity);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        colorRow.setGravity(Gravity.CENTER);
        colorRow.setPadding(0, LocketUiKit.dp(activity, 2), 0, LocketUiKit.dp(activity, 8));
        View[] swatches = new View[ACCENT_COLORS.length];
        int swatchSize = LocketUiKit.dp(activity, 26);
        int swatchGap = LocketUiKit.dp(activity, 6);
        for (int i = 0; i < ACCENT_COLORS.length; i++) {
            final int colorIndex = i;
            View dot = new View(activity);
            dot.setOnClickListener(v -> {
                state.accentColor = ACCENT_COLORS[colorIndex];
                updateColorSwatches(activity, swatches, state.accentColor);
                preview.invalidate();
            });
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(swatchSize, swatchSize);
            dotLp.setMarginStart(swatchGap);
            dotLp.setMarginEnd(swatchGap);
            colorRow.addView(dot, dotLp);
            swatches[i] = dot;
        }
        updateColorSwatches(activity, swatches, state.accentColor);
        root.addView(colorRow);

        // Editable title field
        EditText title = new EditText(activity);
        title.setSingleLine(true);
        title.setFilters(new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(32)});
        title.setHint(LocketStrings.t("locket.sticker_title_hint"));
        title.setTextColor(0xFFFFFFFF);
        title.setHintTextColor(0xFF8E8E98);
        title.setTextSize(14f);
        title.setTypeface(semiBoldFont);
        title.setPadding(LocketUiKit.dp(activity, 14), LocketUiKit.dp(activity, 10),
                LocketUiKit.dp(activity, 14), LocketUiKit.dp(activity, 10));
        title.setBackground(LocketUiKit.roundedRect(0xFF1C1C22,
                LocketUiKit.dp(activity, 12), LocketUiKit.dp(activity, 1), 0x26FFFFFF));
        title.setText(state.title);
        title.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                state.title = s.toString().trim();
                preview.invalidate();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.bottomMargin = LocketUiKit.dp(activity, 8);
        root.addView(title, titleLp);

        // Mode & date row
        TextView mode = LocketUiKit.buildModalButton(activity, "locket.countdown_mode",
                LocketUiKit.BUTTON_TEXT_SECONDARY, () -> {});
        mode.setOnClickListener(v -> {
            state.mode = (state.mode + 1) % 3;
            mode.setText(modeLabel(state.mode));
            preview.invalidate();
        });
        TextView date = LocketUiKit.buildModalButton(activity, "locket.sticker_choose_date",
                LocketUiKit.BUTTON_TEXT_SECONDARY, () -> {});
        date.setText(state.date.toString());
        date.setOnClickListener(v -> {
            LocalDate selected = state.date;
            new DatePickerDialog(activity, (picker, year, month, day) -> {
                state.date = LocalDate.of(year, month + 1, day);
                date.setText(state.date.toString());
                preview.invalidate();
            }, selected.getYear(), selected.getMonthValue() - 1, selected.getDayOfMonth()).show();
        });
        LinearLayout choices = new LinearLayout(activity);
        choices.addView(mode, new LinearLayout.LayoutParams(0, LocketUiKit.dp(activity, 44), 1f));
        choices.addView(date, new LinearLayout.LayoutParams(0, LocketUiKit.dp(activity, 44), 1f));
        root.addView(choices);

        Dialog dialog = LocketPhotoEditor.fullScreenDialog(activity, root);
        TextView cancel = LocketUiKit.buildModalButton(activity, "locket.cancel",
                LocketUiKit.BUTTON_TEXT_SECONDARY, dialog::dismiss);
        TextView done = LocketUiKit.buildModalButton(activity, "locket.done",
                LocketUiKit.BUTTON_PRIMARY, () -> {
                    Bitmap output = LocketPhotoEditor.render(source, photoMath);
                    drawSticker(new Canvas(output), output.getWidth(), output.getHeight(), state,
                            boldFont, semiBoldFont);
                    LocketCaptureBridge.install(activity, output, photo, null);
                    dialog.dismiss();
                });
        root.addView(LocketUiKit.createActionBar(activity, cancel, done));
        dialog.setOnDismissListener(ignored -> {
            open = false;
            if (!source.isRecycled()) {
                source.recycle();
            }
        });
        if (!LocketUiKit.showIfAlive(activity, dialog)) {
            open = false;
            if (!source.isRecycled()) {
                source.recycle();
            }
        }
    }

    private static TextView buildTargetPill(Activity activity, String label, Typeface semiBoldFont) {
        TextView pill = new TextView(activity);
        pill.setText(label);
        pill.setTextSize(12f);
        pill.setTypeface(semiBoldFont);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(LocketUiKit.dp(activity, 12), LocketUiKit.dp(activity, 6),
                LocketUiKit.dp(activity, 12), LocketUiKit.dp(activity, 6));
        return pill;
    }

    private static String modeLabel(int mode) {
        if (mode == MODE_MILESTONE) {
            return LocketStrings.t("locket.milestone_mode");
        }
        if (mode == MODE_DATE_ONLY) {
            return LocketStrings.t("locket.countdown_sticker_short");
        }
        return LocketStrings.t("locket.countdown_mode");
    }

    private static void updateStyleChips(Activity activity, TextView[] chips, int selected) {
        int radius = LocketUiKit.dp(activity, 14);
        int border = LocketUiKit.dp(activity, 1);
        for (int i = 0; i < chips.length; i++) {
            boolean active = i == selected;
            chips[i].setTextColor(active ? 0xFF101012 : 0xFFE5E5EA);
            chips[i].setBackground(LocketUiKit.roundedRect(
                    active ? LocketUiKit.COLOR_ACCENT : 0xFF1C1C22,
                    radius, border, active ? LocketUiKit.COLOR_ACCENT : 0x26FFFFFF));
        }
    }

    private static void updateColorSwatches(Activity activity, View[] swatches, int selectedColor) {
        int radius = LocketUiKit.dp(activity, 13);
        int ring = LocketUiKit.dp(activity, 2);
        for (int i = 0; i < swatches.length; i++) {
            int color = ACCENT_COLORS[i];
            boolean active = color == selectedColor;
            swatches[i].setBackground(LocketUiKit.roundedRect(
                    color, radius, active ? ring : LocketUiKit.dp(activity, 1),
                    active ? 0xFFFFFFFF : 0x44000000));
            swatches[i].setScaleX(active ? 1.15f : 1f);
            swatches[i].setScaleY(active ? 1.15f : 1f);
        }
    }

    static float clampScale(float scale) {
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
    }

    private static int scaleToProgress(float scale) {
        return Math.round((clampScale(scale) - MIN_SCALE) / (MAX_SCALE - MIN_SCALE) * 100f);
    }

    private static float progressToScale(int progress) {
        return clampScale(MIN_SCALE + (progress / 100f) * (MAX_SCALE - MIN_SCALE));
    }

    private static final class State {
        LocalDate date = LocalDate.now().plusDays(7);
        String title = "";
        int mode = MODE_COUNTDOWN;
        int style = STYLE_GLASS;
        int accentColor = 0xFFFFFFFF;
        float scale = DEFAULT_SCALE;
        float x = 0.5f;
        float y = 0.78f;
        boolean editPhotoMode;
        float initialRelX = 0.5f;
        float initialRelY = 0.5f;
        float initialZoom = 1f;
    }

    private interface ScaleListener {
        void onScaleChanged(float scale);
    }

    private static final class Preview extends View {
        private static final float VIRTUAL_CANVAS = 1080f;
        private final Bitmap source;
        private final LocketCropMath photoMath;
        private final State state;
        private final Typeface boldFont;
        private final Typeface semiBoldFont;
        private final ScaleGestureDetector scaleDetector;
        private final Paint photoPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final float hitPadPx;
        private float left, top, side;
        private float lastTouchX, lastTouchY;
        private float lastFocusX, lastFocusY;
        private int activePointer = -1;
        private boolean dragging;
        private boolean gestureTargetsPhoto;

        Preview(Context context, Bitmap source, LocketCropMath photoMath, State state, Typeface boldFont,
                Typeface semiBoldFont, ScaleListener onScale) {
            super(context);
            this.source = source;
            this.photoMath = photoMath;
            this.state = state;
            this.boldFont = boldFont;
            this.semiBoldFont = semiBoldFont;
            this.hitPadPx = LocketUiKit.dp(context, 16);
            setContentDescription(LocketStrings.t("locket.sticker_drag_hint"));
            scaleDetector = new ScaleGestureDetector(context,
                    new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                        @Override
                        public boolean onScaleBegin(ScaleGestureDetector detector) {
                            lastFocusX = detector.getFocusX();
                            lastFocusY = detector.getFocusY();
                            return true;
                        }

                        @Override
                        public boolean onScale(ScaleGestureDetector detector) {
                            if (side <= 0f) {
                                return false;
                            }
                            if (gestureTargetsPhoto) {
                                float focusX = detector.getFocusX();
                                float focusY = detector.getFocusY();
                                float focusDx = (focusX - (left + side / 2f)) / side;
                                float focusDy = (focusY - (top + side / 2f)) / side;
                                photoMath.zoomAround(detector.getScaleFactor(), focusDx, focusDy);
                                photoMath.drag((focusX - lastFocusX) / side, (focusY - lastFocusY) / side);
                                lastFocusX = focusX;
                                lastFocusY = focusY;
                            } else {
                                state.scale = clampScale(state.scale * detector.getScaleFactor());
                                onScale.onScaleChanged(state.scale);
                            }
                            invalidate();
                            return true;
                        }
                    });
        }

        private boolean isInsideSticker(float touchX, float touchY) {
            if (side <= 0f) {
                return false;
            }
            float unit = VIRTUAL_CANVAS * clampScale(state.scale);
            boolean dateOnly = state.mode == MODE_DATE_ONLY;
            float cardW = unit * (dateOnly ? 0.54f : 0.64f);
            float cardH = unit * (dateOnly ? 0.19f : 0.28f);
            float cx = Math.max(cardW / 2f, Math.min(VIRTUAL_CANVAS - cardW / 2f, state.x * VIRTUAL_CANVAS));
            float cy = Math.max(cardH / 2f, Math.min(VIRTUAL_CANVAS - cardH / 2f, state.y * VIRTUAL_CANVAS));
            float s = side / VIRTUAL_CANVAS;
            float sLeft = left + (cx - cardW / 2f) * s - hitPadPx;
            float sRight = left + (cx + cardW / 2f) * s + hitPadPx;
            float sTop = top + (cy - cardH / 2f) * s - hitPadPx;
            float sBottom = top + (cy + cardH / 2f) * s + hitPadPx;
            return touchX >= sLeft && touchX <= sRight && touchY >= sTop && touchY <= sBottom;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            side = Math.min(getWidth(), getHeight());
            if (side <= 0f || source.isRecycled()) {
                return;
            }
            left = (getWidth() - side) / 2f;
            top = (getHeight() - side) / 2f;
            canvas.save();
            canvas.clipRect(left, top, left + side, top + side);
            canvas.drawBitmap(source,
                    LocketPhotoEditor.matrix(photoMath, side, left + side / 2f, top + side / 2f),
                    photoPaint);
            float scale = side / VIRTUAL_CANVAS;
            canvas.translate(left, top);
            canvas.scale(scale, scale);
            drawSticker(canvas, (int) VIRTUAL_CANVAS, (int) VIRTUAL_CANVAS, state, boldFont, semiBoldFont);
            canvas.restore();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (side <= 0f) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    activePointer = event.getPointerId(0);
                    lastTouchX = event.getX(0);
                    lastTouchY = event.getY(0);
                    dragging = true;
                    gestureTargetsPhoto = state.editPhotoMode || !isInsideSticker(lastTouchX, lastTouchY);
                    break;
                case MotionEvent.ACTION_POINTER_DOWN:
                    dragging = false;
                    if (event.getPointerCount() >= 2) {
                        float midX = (event.getX(0) + event.getX(1)) * 0.5f;
                        float midY = (event.getY(0) + event.getY(1)) * 0.5f;
                        gestureTargetsPhoto = state.editPhotoMode || !isInsideSticker(midX, midY);
                        lastFocusX = midX;
                        lastFocusY = midY;
                    }
                    break;
                case MotionEvent.ACTION_POINTER_UP: {
                    int upIndex = event.getActionIndex();
                    int remainingIndex = upIndex == 0 ? 1 : 0;
                    if (remainingIndex < event.getPointerCount()) {
                        activePointer = event.getPointerId(remainingIndex);
                        lastTouchX = event.getX(remainingIndex);
                        lastTouchY = event.getY(remainingIndex);
                        dragging = event.getPointerCount() == 2;
                    }
                    break;
                }
                case MotionEvent.ACTION_MOVE:
                    if (dragging && !scaleDetector.isInProgress() && event.getPointerCount() == 1) {
                        int index = event.findPointerIndex(activePointer);
                        if (index >= 0) {
                            float x = event.getX(index);
                            float y = event.getY(index);
                            float dx = (x - lastTouchX) / side;
                            float dy = (y - lastTouchY) / side;
                            if (gestureTargetsPhoto) {
                                photoMath.drag(dx, dy);
                            } else {
                                state.x = LocketStickerDate.clamp(state.x + dx);
                                state.y = LocketStickerDate.clamp(state.y + dy);
                            }
                            lastTouchX = x;
                            lastTouchY = y;
                            invalidate();
                        }
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    activePointer = -1;
                    performClick();
                    break;
                default:
                    break;
            }
            scaleDetector.onTouchEvent(event);
            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }
    }

    private static void drawSticker(Canvas canvas, int imageWidth, int imageHeight, State state,
            Typeface boldFont, Typeface semiBoldFont) {
        float unit = Math.min(imageWidth, imageHeight) * clampScale(state.scale);
        boolean dateOnly = state.mode == MODE_DATE_ONLY;
        float cardWidth = unit * (dateOnly ? 0.54f : 0.64f);
        float cardHeight = unit * (dateOnly ? 0.19f : 0.28f);
        float centerX = Math.max(cardWidth / 2f, Math.min(imageWidth - cardWidth / 2f, state.x * imageWidth));
        float centerY = Math.max(cardHeight / 2f, Math.min(imageHeight - cardHeight / 2f, state.y * imageHeight));
        float left = centerX - cardWidth / 2f;
        float top = centerY - cardHeight / 2f;
        RectF card = new RectF(left, top, left + cardWidth, top + cardHeight);
        float radius = unit * 0.048f;

        boolean light = state.style == STYLE_LIGHT;
        boolean minimal = state.style == STYLE_MINIMAL;
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (!minimal) {
            int bgColor = light ? 0xEBFFFFFF : (state.style == STYLE_SOLID ? 0xFF141418 : 0xCC16161C);
            bgPaint.setColor(bgColor);
            canvas.drawRoundRect(card, radius, radius, bgPaint);

            Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(Math.max(2f, unit * 0.005f));
            int borderTint = (state.accentColor & 0x00FFFFFF) | (light ? 0x44000000 : 0x4D000000);
            strokePaint.setColor(borderTint);
            canvas.drawRoundRect(card, radius, radius, strokePaint);
        }

        int primaryText = light ? 0xFF141418 : 0xFFFFFFFF;
        int secondaryText = light ? 0xB3141418 : 0xCCFFFFFF;
        int numberColor = (light && state.accentColor == 0xFFFFFFFF) ? 0xFF141418 : state.accentColor;

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextAlign(Paint.Align.CENTER);
        if (minimal) {
            textPaint.setShadowLayer(unit * 0.018f, 0f, unit * 0.006f, 0xCC000000);
        }

        String title = state.title.isEmpty()
                ? (dateOnly ? "" : LocketStrings.t(state.mode == MODE_MILESTONE
                        ? "locket.milestone_mode" : "locket.countdown_mode"))
                : state.title;

        if (dateOnly) {
            if (!title.isEmpty()) {
                textPaint.setColor(secondaryText);
                textPaint.setTypeface(semiBoldFont);
                textPaint.setTextSize(unit * 0.038f);
                canvas.drawText(ellipsize(title, textPaint, cardWidth * 0.86f),
                        centerX, top + cardHeight * 0.36f, textPaint);
            }
            textPaint.setColor(numberColor);
            textPaint.setTypeface(boldFont);
            textPaint.setTextSize(unit * 0.062f);
            float dateY = title.isEmpty() ? (top + cardHeight * 0.62f) : (top + cardHeight * 0.78f);
            canvas.drawText(state.date.toString(), centerX, dateY, textPaint);
            return;
        }

        textPaint.setColor(primaryText);
        textPaint.setTypeface(semiBoldFont);
        textPaint.setTextSize(unit * 0.042f);
        canvas.drawText(ellipsize(title, textPaint, cardWidth * 0.86f),
                centerX, top + cardHeight * 0.26f, textPaint);

        textPaint.setColor(numberColor);
        textPaint.setTypeface(boldFont);
        textPaint.setTextSize(unit * 0.105f);
        boolean milestone = state.mode == MODE_MILESTONE;
        long days = LocketStickerDate.days(LocalDate.now(), state.date, milestone);
        canvas.drawText(Long.toString(days), centerX, top + cardHeight * 0.64f, textPaint);

        textPaint.setColor(secondaryText);
        textPaint.setTypeface(semiBoldFont);
        textPaint.setTextSize(unit * 0.034f);
        String suffix = LocketStrings.t(milestone ? "locket.sticker_days_since" : "locket.sticker_days_left");
        canvas.drawText(ellipsize(suffix + "  ·  " + state.date, textPaint, cardWidth * 0.90f),
                centerX, top + cardHeight * 0.86f, textPaint);
    }

    private static String ellipsize(String text, Paint paint, float maxWidth) {
        return TextUtils.ellipsize(text, new TextPaint(paint), maxWidth, TextUtils.TruncateAt.END).toString();
    }
}
