package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.time.LocalDate;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** A date sticker baked into a photo draft from the review screen. */
public final class LocketCountdownSticker {
    private static final String TAG = "LocketCountdownSticker";
    private static final String BUTTON_TAG = "locket_countdown_sticker_button";
    private static WeakReference<Activity> hostRef = new WeakReference<>(null);
    private static boolean open;

    private LocketCountdownSticker() {}

    public static void apply(Activity activity) {
        hostRef = new WeakReference<>(activity);
        LocketCaptureBridge.addListener(LocketCountdownSticker::syncButton);
        syncButton();
    }

    public static void syncButton() {
        Activity activity = hostRef.get();
        if (!LocketUiKit.isActivityAlive(activity)) return;
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        View button = content.findViewWithTag(BUTTON_TAG);
        boolean show = LocketSettings.COUNTDOWN_STICKER.isActive()
                && LocketCaptureBridge.currentPhoto() != null;
        if (!show) {
            if (button != null) content.removeView(button);
            return;
        }
        if (button != null) return;
        TextView add = new TextView(activity);
        add.setTag(BUTTON_TAG);
        add.setText(LocketStrings.t("locket.countdown_sticker_short"));
        add.setTextSize(12f);
        add.setTextColor(0xFFFFFFFF);
        add.setGravity(Gravity.CENTER);
        add.setMinHeight(LocketUiKit.dp(activity, 48));
        add.setPadding(LocketUiKit.dp(activity, 12), 0, LocketUiKit.dp(activity, 12), 0);
        add.setBackground(LocketUiKit.roundedRect(0xD91A1A1D, LocketUiKit.dp(activity, 18),
                LocketUiKit.dp(activity, 1), 0x44FFFFFF));
        LocketUiKit.setButtonRole(add);
        add.setOnClickListener(v -> open(activity));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        params.setMarginEnd(LocketUiKit.dp(activity, 34));
        params.topMargin = LocketUiKit.dp(activity, 112) + LocketPhotoEditor.topInset(activity);
        content.addView(add, params);
    }

    private static void open(Activity activity) {
        LocketCaptureBridge.Photo photo = LocketCaptureBridge.currentPhoto();
        if (photo == null || open) return;
        open = true;
        new Thread(() -> {
            Bitmap square = null;
            try {
                Bitmap source = LocketPhotoEditor.decodeUpright(photo.file, 1920);
                if (source != null) {
                    LocketCropMath crop = new LocketCropMath(source.getWidth(), source.getHeight());
                    try {
                        Object draftCrop = LocketDraftReflect.readField(photo.draft, "g");
                        crop.start((Float) LocketDraftReflect.readField(draftCrop, "a"),
                                (Float) LocketDraftReflect.readField(draftCrop, "b"),
                                (Float) LocketDraftReflect.readField(draftCrop, "c"));
                    } catch (Throwable ignored) {
                        crop.start(0.5f, 0.5f, 1f);
                    }
                    square = LocketPhotoEditor.render(source, crop);
                    source.recycle();
                }
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Could not read photo", error);
            }
            Bitmap source = square;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (source == null || !LocketUiKit.isActivityAlive(activity)) {
                    open = false;
                    LocketUiKit.toast(activity, LocketStrings.t("locket.photo_edit_failed"));
                    return;
                }
                showEditor(activity, photo, source);
            });
        }, "locket-sticker-open").start();
    }

    private static void showEditor(Activity activity, LocketCaptureBridge.Photo photo, Bitmap source) {
        State state = new State();
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF101012);
        int pad = LocketUiKit.dp(activity, 16);
        root.setPadding(pad, pad + LocketPhotoEditor.topInset(activity),
                pad, pad + LocketPhotoEditor.bottomInset(activity));

        Preview preview = new Preview(activity, source, state);
        root.addView(preview, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        EditText title = new EditText(activity);
        title.setSingleLine(true);
        title.setFilters(new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(32)});
        title.setHint(LocketStrings.t("locket.sticker_title_hint"));
        title.setTextColor(0xFFFFFFFF);
        title.setHintTextColor(0xFFAAAAAA);
        title.setText(state.title);
        title.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                state.title = s.toString().trim();
                preview.invalidate();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        root.addView(title);

        TextView mode = LocketUiKit.buildModalButton(activity, "locket.countdown_mode",
                LocketUiKit.BUTTON_TEXT_SECONDARY, () -> {});
        mode.setOnClickListener(v -> {
            state.milestone = !state.milestone;
            mode.setText(LocketStrings.t(state.milestone ? "locket.milestone_mode" : "locket.countdown_mode"));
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
        choices.addView(mode, new LinearLayout.LayoutParams(0, LocketUiKit.dp(activity, 48), 1f));
        choices.addView(date, new LinearLayout.LayoutParams(0, LocketUiKit.dp(activity, 48), 1f));
        root.addView(choices);

        Dialog dialog = LocketPhotoEditor.fullScreenDialog(activity, root);
        TextView cancel = LocketUiKit.buildModalButton(activity, "locket.cancel",
                LocketUiKit.BUTTON_TEXT_SECONDARY, dialog::dismiss);
        TextView done = LocketUiKit.buildModalButton(activity, "locket.done",
                LocketUiKit.BUTTON_PRIMARY, () -> {
                    Bitmap output = source.copy(Bitmap.Config.ARGB_8888, true);
                    drawSticker(new Canvas(output), output.getWidth(), output.getHeight(), state);
                    LocketCaptureBridge.install(activity, output, photo, null);
                    dialog.dismiss();
                });
        root.addView(LocketUiKit.createActionBar(activity, cancel, done));
        dialog.setOnDismissListener(ignored -> open = false);
        if (!LocketUiKit.showIfAlive(activity, dialog)) open = false;
    }

    private static final class State {
        LocalDate date = LocalDate.now().plusDays(7);
        String title = "";
        boolean milestone;
        float x = 0.5f;
        float y = 0.72f;
    }

    private static final class Preview extends View {
        private final Bitmap source;
        private final State state;
        private final Paint photoPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private float left, top, width, height;

        Preview(Context context, Bitmap source, State state) {
            super(context);
            this.source = source;
            this.state = state;
            setContentDescription(LocketStrings.t("locket.sticker_drag_hint"));
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float scale = Math.min(getWidth() / (float) source.getWidth(),
                    getHeight() / (float) source.getHeight());
            width = source.getWidth() * scale;
            height = source.getHeight() * scale;
            left = (getWidth() - width) / 2f;
            top = (getHeight() - height) / 2f;
            canvas.save();
            canvas.translate(left, top);
            canvas.scale(scale, scale);
            canvas.drawBitmap(source, 0, 0, photoPaint);
            drawSticker(canvas, source.getWidth(), source.getHeight(), state);
            canvas.restore();
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN
                    || event.getActionMasked() == MotionEvent.ACTION_MOVE) {
                if (width <= 0 || height <= 0) return false;
                state.x = LocketStickerDate.clamp((event.getX() - left) / width);
                state.y = LocketStickerDate.clamp((event.getY() - top) / height);
                invalidate();
                return true;
            }
            if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                performClick();
                return true;
            }
            return true;
        }

        @Override public boolean performClick() {
            super.performClick();
            return true;
        }
    }

    private static void drawSticker(Canvas canvas, int imageWidth, int imageHeight, State state) {
        float unit = Math.min(imageWidth, imageHeight);
        float cardWidth = unit * 0.67f;
        float cardHeight = unit * 0.29f;
        float centerX = Math.max(cardWidth / 2f, Math.min(imageWidth - cardWidth / 2f, state.x * imageWidth));
        float centerY = Math.max(cardHeight / 2f, Math.min(imageHeight - cardHeight / 2f, state.y * imageHeight));
        float left = centerX - cardWidth / 2f;
        float top = centerY - cardHeight / 2f;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xE81A1A22);
        canvas.drawRoundRect(left, top, left + cardWidth, top + cardHeight, unit * .045f, unit * .045f, paint);
        paint.setColor(0xFFFFFFFF);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        paint.setTextSize(unit * .045f);
        String title = state.title.isEmpty()
                ? LocketStrings.t(state.milestone ? "locket.milestone_mode" : "locket.countdown_mode")
                : state.title;
        canvas.drawText(android.text.TextUtils.ellipsize(title, new android.text.TextPaint(paint),
                cardWidth * .86f, android.text.TextUtils.TruncateAt.END).toString(),
                centerX, top + cardHeight * .27f, paint);
        paint.setTextSize(unit * .105f);
        long days = LocketStickerDate.days(LocalDate.now(), state.date, state.milestone);
        canvas.drawText(Long.toString(days), centerX, top + cardHeight * .64f, paint);
        paint.setTextSize(unit * .035f);
        String suffix = LocketStrings.t(state.milestone ? "locket.sticker_days_since" : "locket.sticker_days_left");
        canvas.drawText(suffix + "  ·  " + state.date, centerX, top + cardHeight * .86f, paint);
    }
}
