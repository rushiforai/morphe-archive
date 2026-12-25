/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.MotionEvent;
import android.widget.*;
import app.zaxor.aurora.AuroraI18n;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import static app.zaxor.extension.locket.LocketPatchFeature.*;
import static app.zaxor.extension.locket.LocketSettings.isActive;

/** Local edits only. Never sends, posts or writes to a source URI. */
public final class LocketStudioActivity extends Activity {
    private static final int PICK = 1, SECOND = 2, LUT = 3, SAVE = 4, VIDEO = 5, MUTE = 6;
    private static final LocketPatchFeature[] TOOLS = { GALLERY_IMPORT, REAR_UNMIRROR, EXPOSURE_FOCUS,
            FILM_FILTERS, LUT_GRADING, DUAL_PHOTOBOOTH, DATE_STAMP, DOODLE_STICKER, DRAFTS_VAULT,
            FILM_STRIP, STUDIO_SHARE, LOCAL_JPEG_MODEL };
    private ImageView preview;
    private LinearLayout controls;
    private TextView status;
    private Bitmap image;
    private Uri video;
    private Thread worker;
    private boolean vi, draw, mosaic;
    private static final int GRID = 7, INSET = 8, STICKER = 9, FILM_STRIP_PICK = 17, SHARE_JPEG = 18, MODEL_JPEG = 19;
    private String pendingCameraModel;
    static final String WIDGET_FRAMES = "app.zaxor.extension.locket.WIDGET_FRAMES";
    private static final int FRAME_PNG = 10, MOTION_PICK = 11, MOTION_EXPORT = 12, ANNIVERSARY_FOLDER = 13, TRIM_PICK = 14, LYRICS_AUDIO = 15, PHOTO_REEL = 16;
    private android.app.AlertDialog lyricsDialog;
    private android.os.CancellationSignal anniversaryScan;
    private static final String MOTION_CLIP = "motionClip";
    private static final String MOTION_SOURCE = "motionSource";
    private File motionClip;
    private Uri[] clipSources;

    private enum ClipKind {
        MOTION(GALLERY_IMPORT, "Reading Motion Photo…", "Đang đọc Motion Photo…",
                "Motion Photo video could not be read", "Không đọc được video từ Motion Photo",
                "Motion Photo video saved", "Đã lưu video Motion Photo"),
        TRIM(VIDEO_FX, "Preparing video clip…", "Đang chuẩn bị đoạn video…",
                "Could not cut this video range", "Không cắt được khoảng video này",
                "Trimmed video saved", "Đã lưu đoạn video"),
        REEL(VIDEO_FX, "Encoding photo reel…", "Đang mã hóa video ảnh…",
                "Could not encode the reel on this device", "Không mã hóa được video ảnh trên thiết bị này",
                "Photo reel saved", "Đã lưu video ảnh");

        final LocketPatchFeature feature;
        final String preparing, preparingVi, error, errorVi, saved, savedVi;
        ClipKind(LocketPatchFeature feature, String preparing, String preparingVi, String error, String errorVi,
                 String saved, String savedVi) {
            this.feature = feature;
            this.preparing = preparing;
            this.preparingVi = preparingVi;
            this.error = error;
            this.errorVi = errorVi;
            this.saved = saved;
            this.savedVi = savedVi;
        }

        static ClipKind of(File clip) {
            String name = clip == null ? "" : clip.getName();
            return name.startsWith("lk-reel-clip-") ? REEL : name.startsWith("lk-trim-clip-") ? TRIM : MOTION;
        }
    }

    private static final String FRAME_TARGET = "frameTarget";
    private static final String FRAME_REQUEST = "frameRequest";
    private boolean widgetFrameMode;
    private int frameTarget;
    private int pendingFrameTarget;
    private boolean previewingFilm;
    private Object filmBackCallback;
    private float lastX, lastY;

    private static boolean photos() {
        for (LocketPatchFeature f : TOOLS) if (isActive(f)) return true;
        return false;
    }

    static boolean available() { return photos() || isActive(VIDEO_FX); }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LocketSettings.init(this);
        widgetFrameMode = getIntent().getBooleanExtra(WIDGET_FRAMES, false);
        if (state != null && widgetFrameMode) {
            frameTarget = state.getInt(FRAME_TARGET);
            pendingFrameTarget = state.getInt(FRAME_REQUEST);
        }
        if (widgetFrameMode ? !isActive(WIDGET_IMAGE_STYLE) : !available()) { finish(); return; }
        if (state != null && !widgetFrameMode && (isActive(GALLERY_IMPORT) || isActive(VIDEO_FX))) {
            motionClip = LocketMotionPhoto.restore(this, state.getString(MOTION_CLIP));
            String[] sources = state.getStringArray(MOTION_SOURCE);
            if (motionClip != null && sources != null && sources.length > 0 && sources.length <= LocketPhotoReel.MAX_PHOTOS) {
                clipSources = new Uri[sources.length];
                for (int i = 0; i < sources.length; i++) clipSources[i] = Uri.parse(sources[i]);
            }
        }
        vi = LocketSettings.isVietnamese();
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(32, 92, 32, 96);
        status = new TextView(this);
        status.setTextSize(17);
        status.setText(vi ? "Bản sao cục bộ · JPEG tối đa 2048 px" : "Local copy · JPEG up to 2048 px");
        body.addView(status);
        preview = new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setOnTouchListener((v, event) -> stroke(event));
        body.addView(preview, new LinearLayout.LayoutParams(-1, 0, 3));
        ScrollView scroller = new ScrollView(this);
        controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        scroller.addView(controls);
        body.addView(scroller, new LinearLayout.LayoutParams(-1, 0, 2));
        setContentView(body);
        menu();
    }

    private void button(String label, Runnable click) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(label);
        b.setOnClickListener(v -> {
            if (worker == null && (widgetFrameMode ? isActive(WIDGET_IMAGE_STYLE) : available())) click.run();
        });
        controls.addView(b);
    }

    private void frameButton(String en, String translated, LocketStudioEffects.Frame frame) {
        button(AuroraI18n.localize(en, translated), () -> {
            if (isActive(GALLERY_IMPORT)) work(GALLERY_IMPORT, () -> LocketStudioEffects.frame(image, frame),
                    AuroraI18n.localize("Frame ready", "Đã tạo khung ảnh"));
        });
    }

    private void effectButton(String en, String translated, LocketStudioEffects.Effect effect) {
        button(AuroraI18n.localize(en, translated), () -> {
            if (isActive(FILM_FILTERS)) work(FILM_FILTERS, () -> LocketStudioEffects.effect(image, effect),
                    AuroraI18n.localize("Filter applied", "Đã áp dụng bộ lọc"));
        });
    }

    private void captionDialog() {
        if (!isActive(GALLERY_IMPORT)) return;
        Bitmap source = image;
        int width = source == null ? 1080 : source.getWidth();
        int height = source == null ? 1920 : source.getHeight();
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        EditText input = new EditText(this);
        input.setHint(AuroraI18n.localize("Write a caption", "Nhập chú thích"));
        input.setMaxLines(4);
        input.setSaveEnabled(false);
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(160)});
        CheckBox glass = new CheckBox(this);
        glass.setText(AuroraI18n.localize("Glass instead of gradient", "Nền kính thay cho nền chuyển màu"));
        class Sample extends android.view.View {
            LocketStudioEffects.Caption caption;
            Sample(android.content.Context context) { super(context); }
            void refresh() {
                caption = LocketStudioEffects.Caption.compose(source, input.getText().toString(), glass.isChecked());
                invalidate();
            }
            @Override protected void onDraw(Canvas canvas) {
                float scale = Math.min((float) getWidth() / width, (float) getHeight() / height);
                int save = canvas.save();
                canvas.translate((getWidth() - scale * width) / 2f, (getHeight() - scale * height) / 2f);
                canvas.scale(scale, scale);
                LocketStudioEffects.Caption.drawBackground(canvas, source);
                if (caption != null) caption.draw(canvas);
                canvas.restoreToCount(save);
            }
        }
        Sample sample = new Sample(this);
        form.addView(sample, new LinearLayout.LayoutParams(-1, getResources().getDisplayMetrics().heightPixels / 4));
        form.addView(input);
        if (isActive(CAPTION_PHRASES)) {
            Button translate = new Button(this);
            translate.setAllCaps(false);
            translate.setText(CAPTION_PHRASES.getTitle());
            translate.setOnClickListener(v -> LocketCaptionPhrases.show(this, input.getText().toString(), input::setText));
            form.addView(translate);
        }
        form.addView(glass);
        input.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(android.text.Editable text) { sample.refresh(); }
        });
        glass.setOnCheckedChangeListener((button, checked) -> sample.refresh());
        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this).setView(scroll)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(AuroraI18n.localize("Apply", "Áp dụng"), null).show();
        dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (image != source || !isActive(GALLERY_IMPORT) || worker != null) { dialog.dismiss(); return; }
            LocketStudioEffects.Caption chosen = sample.caption;
            if (chosen == null) {
                input.setError(AuroraI18n.localize("Enter text that fits in four lines", "Nhập nội dung vừa bốn dòng"));
                return;
            }
            dialog.dismiss();
            work(GALLERY_IMPORT, () -> chosen.apply(source), AuroraI18n.localize("Caption applied", "Đã thêm chú thích"));
        });
    }

    private void menu() {
        controls.removeAllViews();
        if (widgetFrameMode) {
            widgetFramesMenu();
            return;
        }
        if (image == null && isActive(GALLERY_IMPORT)) {
            button(AuroraI18n.localize("Create a 9:16 text card", "Tạo thẻ chữ 9:16"), this::captionDialog);
        }
        if (isActive(GALLERY_IMPORT) && (image == null || Math.min(image.getWidth(), image.getHeight()) >= 64)) {
            button(AuroraI18n.localize("Create a timed lyrics card", "Tạo thẻ lời nhạc theo mốc"), () -> {
                try {
                    startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                            .setType("audio/*").putExtra(Intent.EXTRA_LOCAL_ONLY, true), LYRICS_AUDIO);
                } catch (android.content.ActivityNotFoundException unavailable) {
                    status.setText(AuroraI18n.localize("Audio picker unavailable", "Không mở được bộ chọn âm thanh"));
                }
            });
        }
        if (isActive(FILM_STRIP)) button(FILM_STRIP.getTitle(), () -> pick(FILM_STRIP_PICK, "image/*"));
        if (photos()) button(vi ? "Chọn ảnh" : "Choose photo", () -> pick(PICK, "image/*"));
        if (isActive(GALLERY_IMPORT)) button(AuroraI18n.localize("Export Motion Photo video", "Xuất video từ Motion Photo"),
                () -> pick(MOTION_PICK, "image/*"));
        if (isActive(GALLERY_IMPORT)) button(AuroraI18n.localize("Find photos from this day", "Tìm ảnh ngày này"),
                this::chooseAnniversaryFolder);
        if (isActive(VIDEO_FX)) {
            button(VIDEO_FX.getTitle(), () -> pick(VIDEO, "video/*"));
            button(AuroraI18n.localize("Trim video", "Cắt đoạn video"), () -> pick(TRIM_PICK, "video/*"));
            button(AuroraI18n.localize("Create photo reel", "Tạo video từ ảnh"), () -> pick(PHOTO_REEL, "image/*"));
        }
        if (isActive(DRAFTS_VAULT) && draft().isFile()) {
            button(vi ? "Mở bản nháp" : "Open draft", () -> work(() -> load(Uri.fromFile(draft()))));
            button(vi ? "Xóa bản nháp" : "Delete draft", () -> new android.app.AlertDialog.Builder(this)
                    .setMessage(vi ? "Xóa bản nháp?" : "Delete draft?")
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(android.R.string.ok, (d, w) -> {
                        if (isActive(DRAFTS_VAULT) && draft().delete()) menu();
                    }).show());
        }
        if (image == null || !photos()) return;
        button(vi ? "Lưu bản sao JPEG" : "Save JPEG copy", () -> create(SAVE, "image/jpeg", ".jpg"));
        if (canLabelJpeg()) button(LOCAL_JPEG_MODEL.getTitle(), this::chooseCameraModel);
        if (isActive(STUDIO_SHARE)) {
            button(AuroraI18n.localize("Save and share JPEG", "Lưu và chia sẻ JPEG"),
                    () -> create(SHARE_JPEG, "image/jpeg", ".jpg"));
        }
        if (isActive(GALLERY_IMPORT) && image.getWidth() != image.getHeight()) {
            button(app.zaxor.aurora.AuroraI18n.localize("Fit square without cropping", "Tạo ảnh vuông không cắt"),
                    () -> {
                        if (isActive(GALLERY_IMPORT)) work(GALLERY_IMPORT, () -> fitSquare(image),
                                app.zaxor.aurora.AuroraI18n.localize("Square copy ready", "Đã tạo bản sao vuông"));
                    });
        }
        if (isActive(GALLERY_IMPORT)) {
            if (Math.min(image.getWidth(), image.getHeight()) >= 64) {
                button(AuroraI18n.localize("Style a caption", "Tạo kiểu chú thích"), this::captionDialog);
            }
            frameButton("9:16 story card", "Thẻ tin 9:16", LocketStudioEffects.Frame.STORY);
            frameButton("Instant print border", "Khung ảnh lấy liền", LocketStudioEffects.Frame.PRINT);
            if (image.getWidth() != image.getHeight()) {
                frameButton("Square with soft background", "Ảnh vuông nền mờ", LocketStudioEffects.Frame.BLUR);
            }
        }
        if (isActive(DRAFTS_VAULT)) button(vi ? "Lưu đè bản nháp" : "Replace draft", () -> work(() -> {
            android.util.AtomicFile file = new android.util.AtomicFile(draft());
            FileOutputStream out = file.startWrite();
            try {
                writePhoto(out);
                file.finishWrite(out);
            } catch (IOException | RuntimeException e) {
                file.failWrite(out);
                throw e;
            }
            return image;
        }));
        if (isActive(REAR_UNMIRROR)) button(REAR_UNMIRROR.getTitle(), () -> work(() -> {
            Matrix mirror = new Matrix();
            mirror.setScale(-1, 1);
            return Bitmap.createBitmap(image, 0, 0, image.getWidth(), image.getHeight(), mirror, true);
        }));
        if (isActive(EXPOSURE_FOCUS)) {
            button(AuroraI18n.localize("Warmer", "Ấm hơn"), () -> tone(1.08f, 1, .92f, 0));
            button(AuroraI18n.localize("Cooler", "Lạnh hơn"), () -> tone(.92f, 1, 1.08f, 0));
            button(vi ? "Sáng hơn" : "Lighter", () -> tone(1, 1, 1, 18));
            button(vi ? "Tối hơn" : "Darker", () -> tone(1, 1, 1, -18));
        }
        if (isActive(FILM_FILTERS)) {
            effectButton("Fine film grain", "Hạt phim mịn", LocketStudioEffects.Effect.GRAIN);
            effectButton("Vignette", "Tối viền", LocketStudioEffects.Effect.VIGNETTE);
            effectButton("Soft edge glow", "Sáng viền dịu", LocketStudioEffects.Effect.GLOW);
            effectButton("Warm light leak", "Vệt sáng ấm", LocketStudioEffects.Effect.LEAK);
            effectButton("Pastel border", "Viền màu pastel", LocketStudioEffects.Effect.RING);
            button(AuroraI18n.localize("Soft portrait", "Làm dịu ảnh chân dung"), this::portraitDialog);
            button(AuroraI18n.localize("Fisheye effect", "Hiệu ứng mắt cá"),
                    () -> photoEffectDialog("Fisheye effect", "Hiệu ứng mắt cá", LocketStudioEffects::fisheye, false));
            button(AuroraI18n.localize("Background blur", "Làm mờ hậu cảnh"),
                    () -> photoEffectDialog("Background blur", "Làm mờ hậu cảnh", LocketStudioEffects::backgroundBlur, false));
            button(vi ? "Phim ấm" : "Warm film", () -> previewFilm(false));
            button(vi ? "Đen trắng" : "Monochrome", () -> previewFilm(true));
        }
        if (isActive(LUT_GRADING)) button(LUT_GRADING.getTitle() + " (.cube)", () -> pick(LUT, "*/*"));
        if (isActive(DUAL_PHOTOBOOTH)) {
            button(DUAL_PHOTOBOOTH.getTitle(), () -> pick(SECOND, "image/*"));
            button(AuroraI18n.localize("Inset photo", "Chèn ảnh ở góc"), () -> pick(INSET, "image/*"));
            button(AuroraI18n.localize("Four-photo grid · choose 3 more", "Ghép 4 ảnh · chọn thêm 3 ảnh"),
                    () -> pick(GRID, "image/*"));
        }
        if (isActive(DATE_STAMP)) button(DATE_STAMP.getTitle(), () -> {
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            float unit = Math.min(image.getWidth(), image.getHeight()) / 20f;
            paint.setTextSize(unit);
            paint.setColor(Color.WHITE);
            paint.setShadowLayer(4, 1, 1, Color.BLACK);
            new Canvas(image).drawText(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()),
                    unit, image.getHeight() - unit, paint);
            preview.invalidate();
        });
        if (isActive(DOODLE_STICKER)) {
            button((draw && !mosaic ? "✓ " : "") + DOODLE_STICKER.getTitle(), () -> {
                draw = mosaic || !draw;
                mosaic = false;
                menu();
            });
            button((mosaic ? "✓ " : "") + AuroraI18n.localize("Mosaic brush", "Cọ khảm điểm ảnh"), () -> {
                mosaic = !mosaic;
                draw = mosaic;
                menu();
            });
            button(AuroraI18n.localize("Center PNG sticker", "Chèn nhãn PNG ở giữa"), () -> pick(STICKER, "image/png"));
        }
    }

    private boolean stroke(MotionEvent e) {
        if (widgetFrameMode || previewingFilm) return false;
        if (!draw || worker != null || image == null || !isActive(DOODLE_STICKER)) return false;
        Matrix inverse = new Matrix();
        if (!preview.getImageMatrix().invert(inverse)) return false;
        float[] xy = {e.getX(), e.getY()};
        inverse.mapPoints(xy);
        if (mosaic) {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN || e.getActionMasked() == MotionEvent.ACTION_MOVE) {
                if (xy[0] >= 0 && xy[0] < image.getWidth() && xy[1] >= 0 && xy[1] < image.getHeight()) {
                    LocketStudioEffects.mosaic(image, xy[0], xy[1]);
                    preview.invalidate();
                }
            }
            return true;
        }
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
            lastX = xy[0]; lastY = xy[1];
        }
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xffffb936);
        paint.setStrokeWidth(Math.max(2, image.getWidth() / 100f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        new Canvas(image).drawLine(lastX, lastY, xy[0], xy[1], paint);
        lastX = xy[0]; lastY = xy[1];
        preview.invalidate();
        return true;
    }

    private File draft() { return new File(getNoBackupFilesDir(), "studio-draft.jpg"); }

    private void pick(int code, String mime) {
        startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType(mime).putExtra(Intent.EXTRA_ALLOW_MULTIPLE, code == GRID || code == PHOTO_REEL || code == FILM_STRIP_PICK), code);
    }

    private boolean canLabelJpeg() {
        return !widgetFrameMode && isActive(LOCAL_JPEG_MODEL) && !isActive(EXIF_SCRUBBER);
    }

    private void chooseCameraModel() {
        if (!canLabelJpeg() || image == null || worker != null || pendingCameraModel != null) return;
        EditText input = new EditText(this);
        input.setSingleLine();
        input.setHint("ASCII · 1–64");
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(64)});
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                .setTitle(LOCAL_JPEG_MODEL.getTitle()).setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null).show();
        dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (!canLabelJpeg() || worker != null || image == null) { dialog.dismiss(); return; }
            String model = LocketLocalJpegModel.normalize(input.getText().toString());
            if (model == null) {
                input.setError("ASCII · 1–64");
                return;
            }
            dialog.dismiss();
            pendingCameraModel = model;
            try {
                create(MODEL_JPEG, "image/jpeg", ".jpg");
            } catch (android.content.ActivityNotFoundException | SecurityException unavailable) {
                pendingCameraModel = null;
                status.setText(android.R.string.cancel);
            }
        });
    }

    private void create(int code, String mime, String suffix) {
        startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType(mime).putExtra(Intent.EXTRA_TITLE, "Locket-" + System.currentTimeMillis() + suffix), code);
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code == MODEL_JPEG) {
            String model = pendingCameraModel;
            pendingCameraModel = null;
            Uri target = data == null ? null : data.getData();
            Bitmap source = image;
            if (result == RESULT_OK && worker == null && model != null && source != null && canLabelJpeg()
                    && target != null && "content".equals(target.getScheme())
                    && android.provider.DocumentsContract.isDocumentUri(this, target)) {
                work(LOCAL_JPEG_MODEL, () -> {
                    LocketLocalJpegModel.export(this, source, target, model, this::canLabelJpeg);
                    return source;
                }, AuroraI18n.localize("JPEG copy saved", "Đã lưu bản sao JPEG"));
            }
            return;
        }
        if (code == ANNIVERSARY_FOLDER) {
            Uri folder = data == null ? null : data.getData();
            if (result == RESULT_OK && !widgetFrameMode && worker == null && isActive(GALLERY_IMPORT)
                    && folder != null && "content".equals(folder.getScheme())
                    && android.provider.DocumentsContract.isTreeUri(folder)) browseAnniversary(folder);
            return;
        }
        if (code == FRAME_PNG) {
            int captured = pendingFrameTarget;
            pendingFrameTarget = 0;
            Uri frame = data == null ? null : data.getData();
            if (result == RESULT_OK && widgetFrameMode && worker == null && isActive(WIDGET_IMAGE_STYLE)
                    && captured > 0 && frame != null && "content".equals(frame.getScheme())) importFrame(frame, captured);
            return;
        }
        if (code == MOTION_EXPORT) {
            File clip = motionClip;
            Uri[] sources = clipSources;
            motionClip = null;
            clipSources = null;
            Uri target = data == null ? null : data.getData();
            ClipKind kind = ClipKind.of(clip);
            if (clip != null && result == RESULT_OK && worker == null && !widgetFrameMode && isActive(kind.feature)
                    && distinctFromSources(sources, target)) {
                work(kind.feature, () -> {
                    try {
                        LocketMotionPhoto.export(this, clip, sources[0], target);
                        return image;
                    } finally {
                        clip.delete();
                    }
                }, AuroraI18n.localize(kind.saved, kind.savedVi));
            } else if (clip != null) clip.delete();
            return;
        }
        if (result != RESULT_OK || data == null || worker != null) return;
        if (code == PHOTO_REEL) {
            if (!widgetFrameMode && isActive(VIDEO_FX)) reelDialog(data.getClipData());
            return;
        }
        if (code == FILM_STRIP_PICK) {
            if (!widgetFrameMode && isActive(FILM_STRIP)) {
                android.content.ClipData clips = data.getClipData();
                if (clips == null || !LocketFilmStrip.validCount(clips.getItemCount())) {
                    status.setText(AuroraI18n.localize("Choose 2 to 4 photos", "Hãy chọn từ 2 đến 4 ảnh"));
                    return;
                }
                Uri[] photos = new Uri[clips.getItemCount()];
                for (int i = 0; i < photos.length; i++) {
                    photos[i] = clips.getItemAt(i).getUri();
                    if (photos[i] == null || !"content".equals(photos[i].getScheme())) return;
                }
                work(FILM_STRIP, () -> LocketFilmStrip.render(photos.length, i -> load(photos[i])),
                        AuroraI18n.localize("Film strip ready", "Đã tạo dải ảnh phim"));
            }
            return;
        }
        if (code == GRID) {
            if (image == null || !isActive(DUAL_PHOTOBOOTH)) return;
            android.content.ClipData clips = data.getClipData();
            if (clips == null || clips.getItemCount() != 3) {
                status.setText(AuroraI18n.localize("Choose exactly 3 more photos", "Hãy chọn thêm đúng 3 ảnh"));
                return;
            }
            Uri[] photos = new Uri[3];
            for (int i = 0; i < photos.length; i++) {
                photos[i] = clips.getItemAt(i).getUri();
                if (photos[i] == null || !"content".equals(photos[i].getScheme())) return;
            }
            work(DUAL_PHOTOBOOTH, () -> grid(photos), AuroraI18n.localize("Collage ready", "Đã ghép ảnh"));
            return;
        }
        if (data.getData() == null) return;
        Uri uri = data.getData();
        if (!"content".equals(uri.getScheme())) return;
        if (widgetFrameMode) return;
        if (code == LYRICS_AUDIO && isActive(GALLERY_IMPORT)) {
            Bitmap source = image;
            lyricsDialog = LocketLyricCardDialog.show(this, uri, source, caption -> {
                if (image == source && isActive(GALLERY_IMPORT)) {
                    work(GALLERY_IMPORT, () -> caption.apply(source),
                            AuroraI18n.localize("Lyrics card ready", "Đã tạo thẻ lời nhạc"));
                }
            });
            return;
        }
        if (code == MOTION_PICK && isActive(GALLERY_IMPORT)) {
            prepareMotionPhoto(uri);
            return;
        }
        if (code == PICK && photos()) work(() -> load(uri));
        if (code == SECOND && image != null && isActive(DUAL_PHOTOBOOTH)) work(DUAL_PHOTOBOOTH, () -> join(load(uri)), AuroraI18n.localize("Collage ready", "Đã ghép ảnh"));
        if (code == INSET && image != null && isActive(DUAL_PHOTOBOOTH)) {
            work(DUAL_PHOTOBOOTH, () -> LocketStudioEffects.overlay(image, load(uri), true), AuroraI18n.localize("Collage ready", "Đã ghép ảnh"));
        }
        if (code == STICKER && image != null && isActive(DOODLE_STICKER)) {
            work(DOODLE_STICKER, () -> LocketStudioEffects.overlay(image, load(uri), false), AuroraI18n.localize("Overlay ready", "Đã chèn nhãn"));
        }
        if (code == LUT && image != null && isActive(LUT_GRADING)) work(LUT_GRADING, () -> grade(uri), AuroraI18n.localize("Filter applied", "Đã áp dụng bộ lọc"));
        if (code == SAVE && image != null && photos()) work(() -> {
            try (OutputStream output = getContentResolver().openOutputStream(uri)) { writePhoto(output); }
            return image;
        });
        if (code == SHARE_JPEG && image != null && isActive(STUDIO_SHARE)
                && android.provider.DocumentsContract.isDocumentUri(this, uri)) {
            work(STUDIO_SHARE, () -> {
                try (OutputStream output = getContentResolver().openOutputStream(uri, "wt")) { writePhoto(output); }
                return image;
            }, AuroraI18n.localize("JPEG copy saved", "Đã lưu bản sao JPEG"), () -> shareJpeg(uri));
        }
        if (code == TRIM_PICK && isActive(VIDEO_FX)) {
            trimDialog(uri);
            return;
        }
        if (code == VIDEO && isActive(VIDEO_FX)) {
            video = uri;
            create(MUTE, "video/mp4", ".mp4");
        }
        if (code == MUTE && video != null && !video.equals(uri) && isActive(VIDEO_FX)) work(() -> {
            LocketVideo.mute(this, video, uri);
            return image;
        });
    }

    static Intent jpegShareIntent(Uri uri) {
        if (uri == null || !"content".equals(uri.getScheme())) throw new IllegalArgumentException("Content URI required");
        Intent send = new Intent(Intent.ACTION_SEND).setType("image/jpeg").putExtra(Intent.EXTRA_STREAM, uri);
        send.setClipData(android.content.ClipData.newRawUri("JPEG", uri));
        return send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    }

    private void shareJpeg(Uri uri) {
        try {
            startActivity(Intent.createChooser(jpegShareIntent(uri), null));
        } catch (android.content.ActivityNotFoundException | SecurityException unavailable) {
            status.setText(AuroraI18n.localize("JPEG saved. Sharing unavailable.", "Đã lưu JPEG. Không thể chia sẻ."));
        }
    }

    private void writePhoto(OutputStream out) throws IOException {
        if (out == null || !image.compress(Bitmap.CompressFormat.JPEG, 92, out)) throw new IOException();
    }

    private interface Edit { Bitmap run() throws IOException; }

    private void work(Edit edit) {
        work(null, edit, vi ? "Đã xử lý trên máy" : "Processed locally");
    }

    private void work(LocketPatchFeature feature, Edit edit, String completed) {
        work(feature, edit, completed, null);
    }

    private void work(LocketPatchFeature feature, Edit edit, String completed, Runnable after) {
        if (worker != null) return;
        status.setText(vi ? "Đang xử lý…" : "Working…");
        worker = new Thread(() -> {
            Bitmap result;
            try {
                result = edit.run();
                if (result != null && !result.isMutable()) result = result.copy(Bitmap.Config.ARGB_8888, true);
            } catch (IOException | RuntimeException | OutOfMemoryError error) {
                runOnUiThread(() -> {
                    worker = null;
                    status.setText(vi ? "Lỗi đọc hoặc ghi. Kiểm tra tệp và dung lượng." : "Read or write failed. Check file and free space.");
                });
                return;
            }
            Bitmap next = result;
            runOnUiThread(() -> {
                worker = null;
                if (isDestroyed() || isFinishing()) return;
                if (feature != null && !isActive(feature)) {
                    status.setText(android.R.string.cancel);
                    menu();
                    return;
                }
                image = next;
                preview.setImageBitmap(image);
                status.setText(completed);
                menu();
                if (widgetFrameMode) status.setText(completed);
                if (after != null) after.run();
            });
        }, "LocketStudio");
        worker.start();
    }

    private void chooseAnniversaryFolder() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                .putExtra(Intent.EXTRA_LOCAL_ONLY, true);
        try {
            startActivityForResult(intent, ANNIVERSARY_FOLDER);
        } catch (android.content.ActivityNotFoundException missingPicker) {
            status.setText(AuroraI18n.localize("Folder picker unavailable", "Không mở được bộ chọn thư mục"));
        }
    }

    private void browseAnniversary(Uri tree) {
        status.setText(AuroraI18n.localize("Checking photo dates…", "Đang kiểm tra ngày của ảnh…"));
        android.os.CancellationSignal cancellation = new android.os.CancellationSignal();
        anniversaryScan = cancellation;
        worker = new Thread(() -> {
            LocketPhotoAnniversary.Results results;
            try {
                java.time.ZoneId zone = java.time.ZoneId.systemDefault();
                results = LocketPhotoAnniversary.scan(getContentResolver(), tree,
                        java.time.LocalDate.now(zone), zone, cancellation);
            } catch (IOException | RuntimeException unavailable) {
                results = null;
            }
            LocketPhotoAnniversary.Results found = results;
            runOnUiThread(() -> {
                worker = null;
                anniversaryScan = null;
                if (cancellation.isCanceled() || isFinishing() || isDestroyed() || !isActive(GALLERY_IMPORT)) return;
                showAnniversaryPhotos(tree, found);
            });
        }, "LocketPhotoAnniversary");
        worker.start();
    }

    private void showAnniversaryPhotos(Uri tree, LocketPhotoAnniversary.Results found) {
        if (found == null) {
            status.setText(AuroraI18n.localize("Could not read that folder", "Không đọc được thư mục này"));
            return;
        }
        if (found.photos.isEmpty()) {
            status.setText(found.limited
                    ? AuroraI18n.localize("No matches in the first 5,000 entries", "Chưa thấy ảnh trong 5.000 mục đầu")
                    : AuroraI18n.localize("No photos from this day in earlier years", "Không có ảnh cùng ngày từ các năm trước"));
            return;
        }
        status.setText(found.limited
                ? AuroraI18n.localize("Showing a limited set of matching photos", "Đang hiện một phần ảnh phù hợp")
                : AuroraI18n.localize("Dates come from filenames or file changes", "Ngày lấy từ tên ảnh hoặc lần sửa tệp"));
        String[] rows = new String[found.photos.size()];
        for (int i = 0; i < rows.length; i++) {
            LocketPhotoAnniversary.Photo photo = found.photos.get(i);
            rows[i] = photo.date + " · " + app.zaxor.aurora.AuroraTextSafety.isolateBiDi(photo.name);
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(AuroraI18n.localize("Photos from this day", "Ảnh ngày này"))
                .setItems(rows, (dialog, which) -> {
                    if (!isActive(GALLERY_IMPORT) || worker != null) return;
                    Uri uri = android.provider.DocumentsContract.buildDocumentUriUsingTree(tree, found.photos.get(which).id);
                    work(GALLERY_IMPORT, () -> load(uri), AuroraI18n.localize("Photo copy ready", "Đã mở bản sao ảnh"));
                })
                .setNegativeButton(android.R.string.cancel, null).show();
    }

    private static boolean distinctFromSources(Uri[] sources, Uri target) {
        if (sources == null || sources.length == 0) return false;
        for (Uri source : sources) if (!LocketMotionPhoto.isExportTarget(source, target)) return false;
        return true;
    }

    private void reelDialog(android.content.ClipData selection) {
        int count = selection == null ? 0 : selection.getItemCount();
        if (count < 2 || count > LocketPhotoReel.MAX_PHOTOS) {
            status.setText(AuroraI18n.localize("Choose 2–8 photos", "Chọn từ 2 đến 8 ảnh"));
            return;
        }
        Uri[] photos = new Uri[count];
        for (int i = 0; i < count; i++) {
            photos[i] = selection.getItemAt(i).getUri();
            if (photos[i] == null || !"content".equals(photos[i].getScheme())) return;
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(AuroraI18n.localize("Photo reel", "Video từ ảnh"))
                .setItems(new String[]{AuroraI18n.localize("Play forward", "Phát theo thứ tự"),
                        AuroraI18n.localize("Boomerang loop", "Lặp tới lui")}, (dialog, mode) ->
                        prepareClip(photos, ClipKind.REEL, () -> LocketPhotoReel.prepare(this, photos, mode == 1, this::load)))
                .setNegativeButton(android.R.string.cancel, null).show();
    }

    private void trimDialog(Uri source) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        TextView instructions = new TextView(this);
        instructions.setText(AuroraI18n.localize("Starts at the next keyframe", "Bắt đầu từ khung khóa kế tiếp"));
        form.addView(instructions);
        EditText begin = timeField(form, "Start time in seconds", "Giây bắt đầu");
        EditText finish = timeField(form, "End time in seconds", "Giây kết thúc");
        begin.setText("0");
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                .setTitle(AuroraI18n.localize("Trim video", "Cắt đoạn video"))
                .setView(form).setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(AuroraI18n.localize("Continue", "Tiếp tục"), null).show();
        dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (!isActive(VIDEO_FX) || worker != null) { dialog.dismiss(); return; }
            long start = LocketVideoTrim.micros(begin.getText().toString());
            long end = LocketVideoTrim.micros(finish.getText().toString());
            if (start < 0 || end <= start) {
                (start < 0 ? begin : finish).setError(AuroraI18n.localize(
                        "Enter increasing times up to 1,800 seconds", "Nhập thời điểm tăng dần, tối đa 1.800 giây"));
                return;
            }
            dialog.dismiss();
            prepareClip(new Uri[]{source}, ClipKind.TRIM, () -> LocketVideoTrim.prepare(this, source, start, end));
        });
    }

    private EditText timeField(LinearLayout form, String label, String labelVi) {
        EditText field = new EditText(this);
        field.setSingleLine(true);
        field.setHint(AuroraI18n.localize(label, labelVi));
        field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(8)});
        form.addView(field);
        return field;
    }

    private void prepareMotionPhoto(Uri source) {
        prepareClip(new Uri[]{source}, ClipKind.MOTION, () -> LocketMotionPhoto.prepare(this, source));
    }

    private interface ClipPreparation { File run() throws IOException; }

    private void prepareClip(Uri[] sources, ClipKind kind, ClipPreparation preparation) {
        if (worker != null || motionClip != null || !isActive(kind.feature)) return;
        status.setText(AuroraI18n.localize(kind.preparing, kind.preparingVi));
        worker = new Thread(() -> {
            File result;
            try {
                result = preparation.run();
            } catch (IOException | RuntimeException | OutOfMemoryError invalid) {
                runOnUiThread(() -> {
                    worker = null;
                    if (!isDestroyed() && !isFinishing()) status.setText(AuroraI18n.localize(kind.error, kind.errorVi));
                });
                return;
            }
            runOnUiThread(() -> {
                worker = null;
                if (isDestroyed() || isFinishing() || !isActive(kind.feature)) {
                    result.delete();
                    return;
                }
                motionClip = result;
                clipSources = sources;
                boolean movie = result.getName().endsWith(".mov");
                try {
                    create(MOTION_EXPORT, movie ? "video/quicktime" : "video/mp4", movie ? ".mov" : ".mp4");
                } catch (android.content.ActivityNotFoundException missingPicker) {
                    motionClip = null;
                    clipSources = null;
                    result.delete();
                    status.setText(AuroraI18n.localize("Save picker unavailable", "Không mở được bộ chọn nơi lưu"));
                }
            });
        }, "LocketMotionPhoto");
        worker.start();
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (widgetFrameMode) {
            outState.putInt(FRAME_TARGET, frameTarget);
            outState.putInt(FRAME_REQUEST, pendingFrameTarget);
        } else if (motionClip != null && clipSources != null) {
            outState.putString(MOTION_CLIP, motionClip.getName());
            String[] sources = new String[clipSources.length];
            for (int i = 0; i < sources.length; i++) sources[i] = clipSources[i].toString();
            outState.putStringArray(MOTION_SOURCE, sources);
        }
    }

    private void widgetFramesMenu() {
        if (!isActive(WIDGET_IMAGE_STYLE)) { finish(); return; }
        int[] ids = LocketWidgetFrames.boundIds(this);
        if (ids.length == 0) {
            status.setText(AuroraI18n.localize("Add a Locket widget to the home screen first",
                    "Hãy thêm tiện ích Locket vào màn hình chính trước"));
            return;
        }
        if (java.util.Arrays.binarySearch(ids, frameTarget) < 0) frameTarget = ids[0];
        int id = frameTarget;
        status.setText(AuroraI18n.localize("Applies on the next widget update", "Có hiệu lực ở lần cập nhật tiện ích tiếp theo"));
        button(AuroraI18n.localize("Choose widget", "Chọn tiện ích"), () -> {
            String[] labels = new String[ids.length];
            for (int i = 0; i < ids.length; i++) labels[i] = widgetLabel(ids[i]);
            new android.app.AlertDialog.Builder(this)
                    .setTitle(AuroraI18n.localize("Choose widget", "Chọn tiện ích"))
                    .setSingleChoiceItems(labels, java.util.Arrays.binarySearch(ids, id), (dialog, which) -> {
                        dialog.dismiss();
                        frameTarget = ids[which];
                        menu();
                    }).setNegativeButton(android.R.string.cancel, null).show();
        });
        button(widgetLabel(id) + " · " + AuroraI18n.localize("Choose PNG frame", "Chọn khung PNG"),
                () -> pickFrame(id));
        Bitmap frame = LocketWidgetFrames.read(this, id);
        preview.setImageBitmap(frame);
        if (frame != null) button(AuroraI18n.localize("Remove frame", "Xóa khung"), () -> {
            if (LocketWidgetFrames.remove(this, id)) menu();
            else status.setText(AuroraI18n.localize("Could not remove the frame", "Không thể xóa khung"));
        });
    }

    private String widgetLabel(int id) {
        return String.format(AuroraI18n.localize("Widget %1$d", "Tiện ích %1$d"), id);
    }

    private void pickFrame(int widgetId) {
        if (pendingFrameTarget != 0 || !LocketWidgetFrames.isBound(this, widgetId)) return;
        pendingFrameTarget = widgetId;
        try {
            pick(FRAME_PNG, "image/png");
        } catch (android.content.ActivityNotFoundException unavailable) {
            pendingFrameTarget = 0;
            status.setText(AuroraI18n.localize("PNG picker unavailable", "Không mở được bộ chọn PNG"));
        }
    }

    private void importFrame(Uri uri, int id) {
        work(WIDGET_IMAGE_STYLE, () -> {
            Bitmap imported;
            try (InputStream source = getContentResolver().openInputStream(uri)) {
                imported = LocketWidgetFrames.decodeFrame(source);
            }
            if (Thread.currentThread().isInterrupted() || !isActive(WIDGET_IMAGE_STYLE)
                    || !LocketWidgetFrames.isBound(this, id)) throw new IOException("Widget no longer available");
            LocketWidgetFrames.store(this, id, imported,
                    () -> !Thread.currentThread().isInterrupted() && isActive(WIDGET_IMAGE_STYLE)
                            && LocketWidgetFrames.isBound(this, id));
            return imported;
        }, AuroraI18n.localize("Widget frame saved", "Đã lưu khung tiện ích"));
    }

    @Override protected void onStop() {
        if (lyricsDialog != null) {
            lyricsDialog.dismiss();
            lyricsDialog = null;
        }
        super.onStop();
    }

    @Override protected void onDestroy() {
        clearFilmBackCallback();
        if (anniversaryScan != null) anniversaryScan.cancel();
        if (worker != null) worker.interrupt();
        if (!isChangingConfigurations() && motionClip != null) motionClip.delete();
        super.onDestroy();
    }

    private Bitmap load(Uri uri) throws IOException {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) { BitmapFactory.decodeStream(in, null, opts); }
        if (opts.outWidth <= 0 || opts.outHeight <= 0 || Math.max(opts.outWidth, opts.outHeight) > 65536) throw new IOException();
        opts.inSampleSize = 1;
        while (Math.max(opts.outWidth, opts.outHeight) > 2048 * opts.inSampleSize) opts.inSampleSize *= 2;
        opts.inMutable = true;
        opts.inJustDecodeBounds = false;
        Bitmap photo;
        try (InputStream in = getContentResolver().openInputStream(uri)) { photo = BitmapFactory.decodeStream(in, null, opts); }
        if (photo == null) throw new IOException();
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) return photo;
            android.media.ExifInterface exif = new android.media.ExifInterface(in);
            int orientation = exif.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, 1);
            Matrix m = new Matrix();
            if (orientation == 2 || orientation == 5 || orientation == 7) m.setScale(-1, 1);
            if (orientation == 4) m.setScale(1, -1);
            if (orientation == 3) m.postRotate(180);
            if (orientation == 6 || orientation == 7) m.postRotate(90);
            if (orientation == 5 || orientation == 8) m.postRotate(-90);
            if (!m.isIdentity()) return Bitmap.createBitmap(photo, 0, 0, photo.getWidth(), photo.getHeight(), m, true);
        } catch (IOException ignored) { /* Some formats have no EXIF reader. */ }
        return photo;
    }

    static ColorMatrix filmMatrix(boolean monochrome, int percent) {
        float mix = Math.max(0, Math.min(100, percent)) / 100f;
        ColorMatrix matrix = new ColorMatrix();
        if (monochrome) {
            matrix.setSaturation(1 - mix);
        } else {
            float[] values = matrix.getArray();
            values[0] += .09f * mix;
            values[12] -= .15f * mix;
            values[4] = values[9] = values[14] = 4 * mix;
        }
        return matrix;
    }

    private void portraitDialog() {
        photoEffectDialog("Soft portrait", "Làm dịu ảnh chân dung", LocketStudioEffects::portrait, true);
    }

    private interface FocusEffect {
        Bitmap apply(Bitmap photo, float x, float y, int strength) throws java.io.InterruptedIOException;
    }

    private void photoEffectDialog(String title, String titleVi, FocusEffect effect, boolean portrait) {
        if (!isActive(FILM_FILTERS) || image == null) return;
        Bitmap original = image;
        float factor = Math.min(1f, 320f / Math.max(original.getWidth(), original.getHeight()));
        Bitmap sample = Bitmap.createScaledBitmap(original, Math.max(1, Math.round(original.getWidth() * factor)),
                Math.max(1, Math.round(original.getHeight() * factor)), true);
        float[] center = {.5f, .5f};
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        ImageView photo = new ImageView(this);
        photo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        content.addView(photo, new LinearLayout.LayoutParams(-1, getResources().getDisplayMetrics().heightPixels / 3));
        TextView tip = new TextView(this);
        tip.setText(AuroraI18n.localize("Tap the photo to set the center", "Chạm vào ảnh để chọn tâm hiệu ứng"));
        content.addView(tip);
        SeekBar amount = new SeekBar(this);
        amount.setMax(100);
        amount.setProgress(45);
        amount.setContentDescription(AuroraI18n.localize("Effect strength", "Cường độ hiệu ứng"));
        content.addView(amount);
        Runnable redraw = () -> {
            try {
                photo.setImageBitmap(effect.apply(sample, center[0], center[1], amount.getProgress()));
            } catch (java.io.InterruptedIOException stopped) {
                Thread.currentThread().interrupt();
            }
        };
        photo.setOnTouchListener((v, event) -> {
            if (event.getAction() != MotionEvent.ACTION_UP) return true;
            float scale = Math.min((float) photo.getWidth() / sample.getWidth(),
                    (float) photo.getHeight() / sample.getHeight());
            float width = scale * sample.getWidth(), height = scale * sample.getHeight();
            if (width <= 0 || height <= 0) return true;
            float px = (event.getX() - (photo.getWidth() - width) / 2f) / width;
            float py = (event.getY() - (photo.getHeight() - height) / 2f) / height;
            if (px < 0f || px > 1f || py < 0f || py > 1f) return true;
            photo.performClick();
            center[0] = px;
            center[1] = py;
            redraw.run();
            return true;
        });
        amount.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar slider, int progress, boolean fromUser) {
                // A single queued update coalesces changes from touch, keyboard and accessibility.
                photo.removeCallbacks(redraw);
                photo.postDelayed(redraw, 60L);
            }
            @Override public void onStartTrackingTouch(SeekBar slider) {}
            @Override public void onStopTrackingTouch(SeekBar slider) {}
        });
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                .setTitle(AuroraI18n.localize(title, titleVi))
                .setView(content).setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(AuroraI18n.localize("Apply", "Áp dụng"), (d, which) -> {
                    if (image != original || !isActive(FILM_FILTERS) || amount.getProgress() == 0) return;
                    float px = center[0], py = center[1];
                    int strength = amount.getProgress();
                    work(FILM_FILTERS, () -> effect.apply(original, px, py, strength), portrait
                            ? AuroraI18n.localize("Portrait effect applied", "Đã áp dụng hiệu ứng chân dung")
                            : AuroraI18n.localize("Lens effect applied", "Đã áp dụng hiệu ứng ống kính"));
                }).show();
        dialog.setOnDismissListener(d -> photo.removeCallbacks(redraw));
        redraw.run();
    }

    private void previewFilm(boolean monochrome) {
        if (!isActive(FILM_FILTERS) || image == null) return;
        previewingFilm = true;
        if (android.os.Build.VERSION.SDK_INT >= 33 && filmBackCallback == null) {
            filmBackCallback = Api33.register(this, this::endFilmPreview);
        }
        controls.removeAllViews();
        TextView label = new TextView(this);
        controls.addView(label);
        SeekBar strength = new SeekBar(this);
        strength.setMax(100);
        strength.setContentDescription(AuroraI18n.localize("Filter strength", "Cường độ bộ lọc"));
        controls.addView(strength);
        strength.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                label.setText((monochrome ? AuroraI18n.localize("Monochrome", "Đen trắng")
                        : AuroraI18n.localize("Warm film", "Phim ấm")) + " · " + value + "%");
                preview.setColorFilter(new ColorMatrixColorFilter(filmMatrix(monochrome, value)));
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        strength.setProgress(100);
        button(AuroraI18n.localize("Apply filter", "Áp dụng bộ lọc"), () -> {
            endFilmPreview();
            if (isActive(FILM_FILTERS) && strength.getProgress() > 0) {
                renderTone(FILM_FILTERS, filmMatrix(monochrome, strength.getProgress()),
                        AuroraI18n.localize("Filter applied", "Đã áp dụng bộ lọc"));
            }
        });
        button(getString(android.R.string.cancel), this::endFilmPreview);
    }

    private void endFilmPreview() {
        previewingFilm = false;
        clearFilmBackCallback();
        preview.clearColorFilter();
        menu();
    }

    @Override protected void onResume() {
        super.onResume();
        if (previewingFilm && !isActive(FILM_FILTERS)) endFilmPreview();
        if (!previewingFilm && controls != null && worker == null) {
            if (!isActive(DOODLE_STICKER)) draw = mosaic = false;
            menu();
        }
    }

    private void clearFilmBackCallback() {
        if (android.os.Build.VERSION.SDK_INT >= 33 && filmBackCallback != null) {
            Api33.unregister(this, filmBackCallback);
            filmBackCallback = null;
        }
    }

    @android.annotation.TargetApi(33)
    private static final class Api33 {
        static Object register(Activity activity, Runnable onBack) {
            android.window.OnBackInvokedCallback callback = onBack::run;
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            return callback;
        }

        static void unregister(Activity activity, Object callback) {
            activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                    (android.window.OnBackInvokedCallback) callback);
        }
    }

    // The activity dispatcher handles gestures on API 33+. Earlier hosts use this method.
    @android.annotation.SuppressLint("GestureBackNavigation")
    @Override public void onBackPressed() {
        if (previewingFilm) endFilmPreview();
        else super.onBackPressed();
    }

    private void tone(float r, float g, float b, float offset) {
        if (!isActive(EXPOSURE_FOCUS)) return;
        renderTone(EXPOSURE_FOCUS, new ColorMatrix(new float[]{r,0,0,0,offset, 0,g,0,0,offset, 0,0,b,0,offset, 0,0,0,1,0}),
                AuroraI18n.localize("Tone applied", "Đã chỉnh màu"));
    }

    private void renderTone(LocketPatchFeature feature, ColorMatrix matrix, String completed) {
        work(feature, () -> {
            Paint paint = new Paint();
            paint.setColorFilter(new ColorMatrixColorFilter(matrix));
            Bitmap out = Bitmap.createBitmap(image.getWidth(), image.getHeight(), Bitmap.Config.ARGB_8888);
            new Canvas(out).drawBitmap(image, null, new Rect(0, 0, out.getWidth(), out.getHeight()), paint);
            return out;
        }, completed);
    }

    private Bitmap grade(Uri uri) throws IOException {
        LocketCube lut;
        try (InputStream in = getContentResolver().openInputStream(uri)) { lut = LocketCube.read(in); }
        Bitmap out = image.copy(Bitmap.Config.ARGB_8888, true);
        int w = out.getWidth();
        int[] row = new int[w];
        for (int y = 0; y < out.getHeight(); y++) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            out.getPixels(row, 0, w, 0, y, w, 1);
            for (int x = 0; x < w; x++) row[x] = lut.color(row[x]);
            out.setPixels(row, 0, w, 0, y, w, 1);
        }
        return out;
    }

    static Bitmap fitSquare(Bitmap source) {
        int width = source.getWidth(), height = source.getHeight();
        int side = Math.max(width, height);
        if (width == height) return source;
        Bitmap square = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(square);
        canvas.drawColor(Color.BLACK);
        int x = (side - width) / 2, y = (side - height) / 2;
        canvas.drawBitmap(source, null, new Rect(x, y, x + width, y + height), null);
        return square;
    }

    private Bitmap grid(Uri[] others) throws IOException {
        int cell = Math.min(1024, Math.max(image.getWidth(), image.getHeight()));
        Bitmap out = Bitmap.createBitmap(cell * 2, cell * 2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.drawColor(Color.BLACK);
        for (int i = 0; i < 4; i++) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            Bitmap photo = i == 0 ? image : load(others[i - 1]);
            int x = i % 2 * cell, y = i / 2 * cell;
            LocketStudioEffects.fit(canvas, photo, new RectF(x, y, x + cell, y + cell));
        }
        return out;
    }

    private Bitmap join(Bitmap second) {
        int height = Math.min(image.getHeight(), second.getHeight());
        float left = image.getWidth() * (float) height / image.getHeight();
        float right = second.getWidth() * (float) height / second.getHeight();
        float scale = Math.min(1, 2048f / (left + right));
        int mid = Math.max(1, (int) (left * scale));
        int width = Math.min(2048, mid + Math.max(1, (int) (right * scale)));
        height = Math.max(1, (int) (height * scale));
        Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        canvas.drawBitmap(image, null, new Rect(0, 0, mid, height), paint);
        canvas.drawBitmap(second, null, new Rect(mid, 0, width, height), paint);
        return out;
    }
}
