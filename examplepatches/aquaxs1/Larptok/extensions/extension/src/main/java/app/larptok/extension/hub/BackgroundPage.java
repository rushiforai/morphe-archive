package app.larptok.extension.hub;

import app.larptok.extension.i18n.Tr;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;

import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;
import app.larptok.extension.custom.BackgroundView;
import app.larptok.extension.custom.Backgrounds;

/** Backgrounds in the Hub: what kind, colors, pattern, file, opacity, and where it sits. */
final class BackgroundPage extends HubPage {
    static final String TITLE = "Hintergrund";
    private static final int REQUEST_FILE = 0x4c42;
    private static final int[] PALETTE = {0xFF000000, 0xFF161823, 0xFFFFFFFF, 0xFFFE2C55, 0xFF25F4EE, 0xFF7B2FF7,
            0xFFF107A3, 0xFF0F6FFF, 0xFF3BE37A, 0xFFFFD23F, 0xFFFF8A00, 0xFF8B5E3C, 0xFFFFC0CB, 0xFF0B3D2E};

    private LinearLayout body;
    private Preview preview;

    BackgroundPage(LarptokHubActivity activity, Ui ui) {
        super(activity, ui);
    }

    @Override
    String title() {
        return TITLE;
    }

    @Override
    View content() {
        body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        fill();
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(body);
        return scroll;
    }

    private void fill() {
        body.removeAllViews();
        String type = Backgrounds.type();
        body.addView(ui.paragraph("Ersetzt die weißen bzw. schwarzen Flächen von TikTok (Profil, Inbox, "
                + "Listen, Menü, Einstellungen, Status- und Tab-Leiste, dieser Hub) durch deinen Hintergrund. "
                + "Hinter Videos bleibt es schwarz. Mit „Aus“ ist alles wieder original."));

        preview = new Preview(activity);
        int height = ui.dp(320);
        int width = Math.round(height * activity.getResources().getDisplayMetrics().widthPixels
                / (float) activity.getResources().getDisplayMetrics().heightPixels);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.setMargins(0, ui.dp(8), 0, ui.dp(4));
        body.addView(preview, params);
        if ("image".equals(type) || "video".equals(type)) {
            android.widget.TextView hint = ui.text("Vorschau: mit einem Finger verschieben, mit zwei zoomen", 13, ui.secondary);
            hint.setGravity(Gravity.CENTER);
            body.addView(hint);
        }

        body.addView(ui.sectionHeader("Art"));
        body.addView(ui.choices(Backgrounds.TYPE_LABELS, Math.max(0, Arrays.asList(Backgrounds.TYPES).indexOf(type)),
                new Ui.Choice() {
                    @Override
                    public void chosen(int index) {
                        String chosen = Backgrounds.TYPES[index];
                        LarptokSettings.setString(Backgrounds.KEY_TYPE, chosen);
                        apply();
                        if (("image".equals(chosen) || "video".equals(chosen)) && !fileMatches(chosen)) pickFile(chosen);
                        body.post(new Runnable() {
                            @Override
                            public void run() {
                                fill();
                            }
                        });
                    }
                }));

        if ("color".equals(type) || "pattern".equals(type)) {
            body.addView(ui.sectionHeader("pattern".equals(type) ? "Musterfarbe" : "Farbe"));
            colorPicker(Backgrounds.KEY_COLOR, Backgrounds.color());
        }
        if ("pattern".equals(type)) {
            body.addView(ui.sectionHeader("Grundfarbe"));
            colorPicker(Backgrounds.KEY_COLOR2, Backgrounds.color2());
            body.addView(ui.sectionHeader("Muster"));
            body.addView(ui.choices(Backgrounds.PATTERN_LABELS,
                    Math.max(0, Arrays.asList(Backgrounds.PATTERNS).indexOf(Backgrounds.pattern())), new Ui.Choice() {
                        @Override
                        public void chosen(int index) {
                            LarptokSettings.setString(Backgrounds.KEY_PATTERN, Backgrounds.PATTERNS[index]);
                            apply();
                        }
                    }));
        }
        if ("image".equals(type) || "video".equals(type)) {
            body.addView(ui.sectionHeader("Datei"));
            final String kind = type;
            LinearLayout row = new LinearLayout(activity);
            row.setPadding(ui.dp(12), 0, ui.dp(12), 0);
            row.addView(ui.button("image".equals(type) ? "Bild/GIF wählen" : "Video wählen", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    pickFile(kind);
                }
            }), weight());
            row.addView(ui.button("Position zurücksetzen", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    LarptokSettings.setFloat(Backgrounds.KEY_SCALE, 1f);
                    LarptokSettings.setFloat(Backgrounds.KEY_DX, 0f);
                    LarptokSettings.setFloat(Backgrounds.KEY_DY, 0f);
                    apply();
                }
            }), weight());
            body.addView(row);
        }
        if (!"none".equals(type)) {
            body.addView(ui.sectionHeader("Deckkraft"));
            body.addView(ui.slider("Sichtbarkeit", 10, 100, Backgrounds.opacity(), "%d %%", new Ui.Slide() {
                @Override
                public void moved(int value) {
                    LarptokSettings.setInt(Backgrounds.KEY_OPACITY, value);
                    apply();
                }
            }));
        }
        body.addView(new View(activity), new LinearLayout.LayoutParams(1, ui.dp(24)));
    }

    private void colorPicker(final String key, int current) {
        int selected = -1;
        for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == current) selected = i;
        body.addView(ui.swatches(PALETTE, selected, new Ui.Choice() {
            @Override
            public void chosen(int index) {
                LarptokSettings.setInt(key, PALETTE[index]);
                apply();
            }
        }));
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(ui.dp(16), ui.dp(4), ui.dp(12), ui.dp(4));
        final EditText hex = ui.input(String.format("#%06X", current & 0xFFFFFF), "#RRGGBB", false);
        hex.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        row.addView(hex, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonParams.setMargins(ui.dp(8), 0, 0, 0);
        row.addView(ui.button("Übernehmen", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    String text = hex.getText().toString().trim();
                    if (!text.startsWith("#")) text = "#" + text;
                    LarptokSettings.setInt(key, Color.parseColor(text) | 0xFF000000);
                    apply();
                    fill();
                } catch (Throwable t) {
                    hex.setError("Farbe wie #FF0050");
                }
            }
        }), buttonParams);
        body.addView(row);
    }

    private LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(ui.dp(4), 0, ui.dp(4), 0);
        return params;
    }

    private void apply() {
        Backgrounds.changed();
        if (preview != null) preview.reload();
    }

    private boolean fileMatches(String kind) {
        File file = Backgrounds.file();
        if (file == null || !file.isFile()) return false;
        return file.getName().startsWith(kind + "_");
    }

    private String pendingKind;

    private void pickFile(String kind) {
        pendingKind = kind;
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("image".equals(kind) ? "image/*" : "video/*");
        try {
            activity.startActivityForResult(pick, REQUEST_FILE);
        } catch (Throwable t) {
            toast("Dateiauswahl nicht verfügbar");
        }
    }

    @Override
    void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_FILE || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        String kind = pendingKind != null ? pendingKind : Backgrounds.type();
        Uri uri = data.getData();
        File target = new File(Backgrounds.dir(), kind + "_" + System.currentTimeMillis());
        try {
            InputStream in = activity.getContentResolver().openInputStream(uri);
            OutputStream out = new FileOutputStream(target);
            try {
                byte[] buffer = new byte[65536];
                int n;
                long total = 0;
                while ((n = in.read(buffer)) > 0) {
                    total += n;
                    if (total > 300L * 1024 * 1024) throw new IllegalStateException("file larger than 300 MB");
                    out.write(buffer, 0, n);
                }
            } finally {
                out.close();
                in.close();
            }
            if ("image".equals(kind) && BackgroundView.loadPicture(target, 512) == null) {
                target.delete();
                toast("Dieses Bild lässt sich nicht lesen");
                return;
            }
            File[] old = Backgrounds.dir().listFiles();
            if (old != null) for (File file : old) if (!file.equals(target)) file.delete();
            LarptokSettings.setString(Backgrounds.KEY_FILE, target.getName());
            LarptokSettings.setString(Backgrounds.KEY_TYPE, kind);
            LarptokSettings.setFloat(Backgrounds.KEY_SCALE, 1f);
            LarptokSettings.setFloat(Backgrounds.KEY_DX, 0f);
            LarptokSettings.setFloat(Backgrounds.KEY_DY, 0f);
            LarptokLog.i("Background file: " + kind);
            apply();
            fill();
        } catch (Throwable t) {
            target.delete();
            LarptokLog.e("Could not import the background", t);
            toast("Import fehlgeschlagen");
        }
    }

    private void toast(String message) {
        Toast.makeText(activity, Tr.t(message), Toast.LENGTH_SHORT).show();
    }

    /** The background as the screen will show it, scaled down; drag and pinch place a picture or video. */
    private final class Preview extends View {
        private final Paint frame = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ScaleGestureDetector pinch;
        private BackgroundView sample;
        private Drawable still;
        private float lastX;
        private float lastY;
        private float scale = Backgrounds.scale();
        private float dx = Backgrounds.dx();
        private float dy = Backgrounds.dy();

        Preview(Context context) {
            super(context);
            frame.setStyle(Paint.Style.STROKE);
            frame.setStrokeWidth(ui.dp(1));
            frame.setColor(ui.divider);
            pinch = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector detector) {
                    scale = Math.max(1f, Math.min(4f, scale * detector.getScaleFactor()));
                    invalidate();
                    return true;
                }
            });
            reload();
        }

        void reload() {
            String type = Backgrounds.type();
            scale = Backgrounds.scale();
            dx = Backgrounds.dx();
            dy = Backgrounds.dy();
            still = null;
            File file = Backgrounds.file();
            if ("image".equals(type) && file != null) still = BackgroundView.loadPicture(file, 1024);
            if ("video".equals(type) && file != null && file.isFile()) {
                MediaMetadataRetriever retriever = new MediaMetadataRetriever();
                try {
                    retriever.setDataSource(file.getPath());
                    Bitmap frame = retriever.getFrameAtTime(0);
                    if (frame != null) still = new BitmapDrawable(getResources(), frame);
                } catch (Throwable ignored) {
                } finally {
                    try {
                        retriever.release();
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (still != null) still.setCallback(this);
            if (sample == null) sample = new BackgroundView(getContext());
            if ("color".equals(type) || "pattern".equals(type)) sample.reload();
            invalidate();
        }

        @Override
        protected boolean verifyDrawable(Drawable who) {
            return who == still || super.verifyDrawable(who);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            canvas.drawColor(ui.dark ? 0xFF000000 : 0xFFFFFFFF);
            String type = Backgrounds.type();
            int save = canvas.saveLayerAlpha(0, 0, getWidth(), getHeight(), Math.round(255 * Backgrounds.opacity() / 100f));
            if ("image".equals(type) || "video".equals(type)) {
                if (still != null) {
                    int iw = Math.max(1, still.getIntrinsicWidth());
                    int ih = Math.max(1, still.getIntrinsicHeight());
                    // Shifts are parts of the screen, so they scale with the preview.
                    Matrix matrix = placementFor(iw, ih, getWidth(), getHeight());
                    still.setBounds(0, 0, iw, ih);
                    canvas.save();
                    canvas.concat(matrix);
                    still.draw(canvas);
                    canvas.restore();
                }
            } else if (!"none".equals(type)) {
                sample.layout(0, 0, getWidth(), getHeight());
                sample.draw(canvas);
            }
            canvas.restoreToCount(save);
            canvas.drawRect(0, 0, getWidth(), getHeight(), frame);
            if (still != null && "image".equals(type)) postInvalidateOnAnimation();
        }

        private Matrix placementFor(int cw, int ch, int w, int h) {
            float cover = Math.max(w / (float) cw, h / (float) ch) * scale;
            Matrix matrix = new Matrix();
            matrix.setScale(cover, cover);
            matrix.postTranslate((w - cw * cover) / 2f + dx * w, (h - ch * cover) / 2f + dy * h);
            return matrix;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            String type = Backgrounds.type();
            if (!"image".equals(type) && !"video".equals(type)) return false;
            getParent().requestDisallowInterceptTouchEvent(true);
            pinch.onTouchEvent(event);
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    lastX = event.getX();
                    lastY = event.getY();
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (!pinch.isInProgress() && event.getPointerCount() == 1) {
                        dx = Math.max(-1f, Math.min(1f, dx + (event.getX() - lastX) / getWidth()));
                        dy = Math.max(-1f, Math.min(1f, dy + (event.getY() - lastY) / getHeight()));
                        invalidate();
                    }
                    lastX = event.getX();
                    lastY = event.getY();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    LarptokSettings.setFloat(Backgrounds.KEY_SCALE, scale);
                    LarptokSettings.setFloat(Backgrounds.KEY_DX, dx);
                    LarptokSettings.setFloat(Backgrounds.KEY_DY, dy);
                    Backgrounds.changed();
                    break;
                default:
                    break;
            }
            return true;
        }
    }
}
