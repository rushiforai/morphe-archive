// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.ReviewOverlay.java
package app.morphe.extension.pixelcamera;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.Random;

/**
 * Visualizzatore "stile Google Foto" dentro la fotocamera, per le foto ancora in elaborazione.
 *
 * Apertura: la foto esce dalla miniatura (angoli arrotondati che si aprono, sfondo che si scurisce).
 * Attesa: come "Processing Pro Res Zoom" di Google Foto, sulla foto brillano tanti piccoli granelli di luce che
 * appaiono e scompaiono a ondate, con una leggera foschia, e in alto c'è la pillola "✦ Elaborazione…".
 * Fine: la foto finale si rivela a partire dal centro con un'onda di scintille, poi i granelli svaniscono.
 * Chiusura: indietro, tocco o trascinamento verso il basso; la foto torna dentro la miniatura.
 */
final class ReviewOverlay {
    private static final String TAG = "EuthopiarReview";
    /** Curva "enfatizzata" di Material 3: parte decisa e si posa dolcemente. */
    private static final PathInterpolator EMPHASIZED = new PathInterpolator(0.2f, 0f, 0f, 1f);
    private static final PathInterpolator EMPHASIZED_ACCELERATE = new PathInterpolator(0.3f, 0f, 0.8f, 0.15f);

    private final Activity activity;
    private final FrameLayout root;      // occupa lo schermo, raccoglie i tocchi
    private final View scrim;            // sfondo nero che compare/scompare
    private final FrameLayout card;      // la "foto": si anima dalla/verso la miniatura
    private final ImageView preview;
    private final RevealImage finalImage;
    private final Sparkles sparkles;
    private final TextView chip;
    private final TextView openButton;
    private final WeakReference<View> from;
    private float cornerRadius;
    private Uri uri;
    /** Le fasi vanno una dopo l'altra: apertura, poi luccichio (almeno MIN_SPARKLE_MS), poi rivelazione. */
    private static final long MIN_SPARKLE_MS = 700;
    private boolean opened;
    private long sparkleStart;
    private Uri pendingReveal;
    private boolean closed;
    private Object backCallback;

    private ReviewOverlay(Activity activity, View from) {
        this.activity = activity;
        this.from = new WeakReference<>(from);
        Context c = activity;
        root = new FrameLayout(c);
        root.setClickable(true);

        scrim = new View(c);
        scrim.setBackgroundColor(Color.BLACK);
        scrim.setAlpha(0f);
        root.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        card = new FrameLayout(c);
        card.setClipToOutline(true);
        card.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerRadius);
            }
        });
        root.addView(card, new FrameLayout.LayoutParams(-1, -1));

        preview = new ImageView(c);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        card.addView(preview, new FrameLayout.LayoutParams(-1, -1));

        finalImage = new RevealImage(c);
        finalImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        finalImage.setVisibility(View.INVISIBLE);
        card.addView(finalImage, new FrameLayout.LayoutParams(-1, -1));

        sparkles = new Sparkles(c);
        card.addView(sparkles, new FrameLayout.LayoutParams(-1, -1));

        chip = pill(c, "✦  Elaborazione…");
        chip.setAlpha(0f);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        cp.topMargin = dp(56);
        root.addView(chip, cp);

        openButton = pill(c, "Apri in Google Foto");
        openButton.setAlpha(0f);
        openButton.setVisibility(View.GONE);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        bp.bottomMargin = dp(48);
        root.addView(openButton, bp);
        openButton.setOnClickListener(v -> {
            Uri u = uri;
            dismiss(false);
            if (u != null) ProcessingWait.openInViewer(activity, u, null);
        });

        root.setOnClickListener(v -> {
            if (uri != null) dismiss(true);
        });
        installSwipeToClose();
    }

    /** Mostra il visualizzatore con l'anteprima (anche sfocata) mentre la foto è in elaborazione. */
    static ReviewOverlay show(Activity activity, Bitmap placeholder, View from) {
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        ReviewOverlay o = new ReviewOverlay(activity, from);
        if (placeholder != null) {
            o.preview.setImageBitmap(placeholder);
            // La miniatura è quadrata, la foto 3:4: la mostriamo ritagliata in un riquadro 3:4 al centro, dove
            // comparirà la foto finale, così al momento della rivelazione l'inquadratura non salta.
            if (Math.abs(placeholder.getWidth() - placeholder.getHeight()) < 2) {
                int w = decor.getWidth() > 0 ? decor.getWidth() : activity.getResources().getDisplayMetrics().widthPixels;
                o.preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                o.preview.setLayoutParams(new FrameLayout.LayoutParams(w, w * 4 / 3, Gravity.CENTER));
            }
        }
        decor.addView(o.root, new FrameLayout.LayoutParams(-1, -1));
        o.registerBack();
        o.card.setAlpha(0f); // invisibile finché non è posizionata sulla miniatura
        o.root.post(o::animateIn);
        return o;
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Apertura e chiusura

    /** Rettangolo della miniatura rispetto al visualizzatore, o null se non c'è. */
    private RectF thumbnailRect() {
        View v = from.get();
        if (v == null || !v.isAttachedToWindow() || v.getWidth() == 0 || root.getWidth() == 0) return null;
        int[] a = new int[2];
        int[] b = new int[2];
        v.getLocationInWindow(a);
        root.getLocationInWindow(b);
        return new RectF(a[0] - b[0], a[1] - b[1], a[0] - b[0] + v.getWidth(), a[1] - b[1] + v.getHeight());
    }

    private void animateIn() {
        sparkles.setArea(drawnRect(preview));
        float w = root.getWidth(), h = root.getHeight();
        card.setPivotX(w / 2f);
        card.setPivotY(h / 2f);
        RectF t = thumbnailRect();
        float startScale, startTx, startTy, startRadius, startAlpha;
        if (t != null) {
            startScale = Math.max(t.width() / w, t.height() / h);
            startTx = t.centerX() - w / 2f;
            startTy = t.centerY() - h / 2f;
            startRadius = Math.min(w, h) / 2f; // in scala diventa il cerchio della miniatura
            startAlpha = 1f;
        } else {
            startScale = 0.92f;
            startTx = 0f;
            startTy = dp(24);
            startRadius = dp(28);
            startAlpha = 0f;
        }
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(450);
        a.setInterpolator(EMPHASIZED);
        a.addUpdateListener(an -> {
            float f = (float) an.getAnimatedValue();
            float s = lerp(startScale, 1f, f);
            card.setScaleX(s);
            card.setScaleY(s);
            card.setTranslationX(lerp(startTx, 0f, f));
            card.setTranslationY(lerp(startTy, 0f, f));
            card.setAlpha(lerp(startAlpha, 1f, Math.min(1f, f * 2f)));
            cornerRadius = lerp(startRadius, 0f, f);
            card.invalidateOutline();
            scrim.setAlpha(f);
        });
        a.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (closed) return;
                // Si vede la foto, poi diventa sfocata; solo allora partono i puntini luminosi.
                ValueAnimator blurIn = ValueAnimator.ofFloat(0f, 1f);
                blurIn.setStartDelay(150);
                blurIn.setDuration(400);
                blurIn.setInterpolator(EMPHASIZED);
                blurIn.addUpdateListener(an -> setBlur(preview, maxBlur() * (float) an.getAnimatedValue()));
                blurIn.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (closed) return;
                        opened = true;
                        sparkleStart = System.currentTimeMillis();
                        sparkles.startProcessing();
                        chip.animate().alpha(1f).setDuration(250).start();
                        if (pendingReveal != null) {
                            Uri u = pendingReveal;
                            pendingReveal = null;
                            reveal(u);
                        }
                    }
                });
                blurIn.start();
            }
        });
        a.start();
    }

    /** Chiude il visualizzatore; con toThumbnail la foto rientra nella miniatura. */
    private void dismiss(boolean toThumbnail) {
        if (closed) return;
        closed = true;
        unregisterBack();
        ProcessingWait.overlayClosed(this);
        chip.animate().alpha(0f).setDuration(120).start();
        openButton.animate().alpha(0f).setDuration(120).start();
        RectF t = toThumbnail ? thumbnailRect() : null;
        float w = root.getWidth(), h = root.getHeight();
        float startScale = card.getScaleX(), startTx = card.getTranslationX(), startTy = card.getTranslationY();
        float startRadius = cornerRadius, startScrim = scrim.getAlpha(), startAlpha = card.getAlpha();
        float endScale, endTx, endTy, endRadius;
        if (t != null) {
            endScale = Math.max(t.width() / w, t.height() / h);
            endTx = t.centerX() - w / 2f;
            endTy = t.centerY() - h / 2f;
            endRadius = Math.min(w, h) / 2f;
        } else {
            endScale = startScale * 0.9f;
            endTx = startTx;
            endTy = startTy + dp(40);
            endRadius = dp(28);
        }
        boolean fade = t == null;
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(fade ? 220 : 380);
        a.setInterpolator(fade ? EMPHASIZED_ACCELERATE : EMPHASIZED);
        a.addUpdateListener(an -> {
            float f = (float) an.getAnimatedValue();
            float s = lerp(startScale, endScale, f);
            card.setScaleX(s);
            card.setScaleY(s);
            card.setTranslationX(lerp(startTx, endTx, f));
            card.setTranslationY(lerp(startTy, endTy, f));
            cornerRadius = lerp(startRadius, endRadius, f);
            card.invalidateOutline();
            scrim.setAlpha(lerp(startScrim, 0f, f));
            if (fade) card.setAlpha(startAlpha * (1f - f));
            else if (f > 0.85f) card.setAlpha(startAlpha * (1f - f) / 0.15f);
        });
        a.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                sparkles.stopAll();
                ViewGroup p = (ViewGroup) root.getParent();
                if (p != null) p.removeView(root);
            }
        });
        a.start();
    }

    void close() {
        dismiss(true);
    }

    boolean isClosed() {
        return closed;
    }

    /** Trascinando verso il basso la foto rimpicciolisce e segue il dito; lasciando oltre una soglia si chiude. */
    private void installSwipeToClose() {
        final float[] start = new float[2];
        final boolean[] dragging = {false};
        root.setOnTouchListener((v, e) -> {
            if (closed) return true;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    start[0] = e.getRawX();
                    start[1] = e.getRawY();
                    dragging[0] = false;
                    return false; // lascia arrivare il tocco semplice (click)
                case MotionEvent.ACTION_MOVE: {
                    float dy = e.getRawY() - start[1], dx = e.getRawX() - start[0];
                    if (!dragging[0] && dy > dp(12) && Math.abs(dy) > Math.abs(dx)) dragging[0] = true;
                    if (dragging[0]) {
                        float p = Math.min(1f, Math.max(0f, dy / (root.getHeight() * 0.5f)));
                        float s = 1f - 0.35f * p;
                        card.setScaleX(s);
                        card.setScaleY(s);
                        card.setTranslationX(dx * 0.6f);
                        card.setTranslationY(dy * 0.6f);
                        cornerRadius = dp(32) * p / Math.max(0.3f, s);
                        card.invalidateOutline();
                        scrim.setAlpha(1f - p);
                        return true;
                    }
                    return false;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!dragging[0]) return false;
                    dragging[0] = false;
                    if (e.getRawY() - start[1] > dp(120)) {
                        dismiss(true);
                    } else {
                        float r0 = cornerRadius;
                        ValueAnimator back = ValueAnimator.ofFloat(0f, 1f);
                        back.setDuration(300);
                        back.setInterpolator(EMPHASIZED);
                        float s0 = card.getScaleX(), tx0 = card.getTranslationX(), ty0 = card.getTranslationY(),
                                a0 = scrim.getAlpha();
                        back.addUpdateListener(an -> {
                            float f = (float) an.getAnimatedValue();
                            float s = lerp(s0, 1f, f);
                            card.setScaleX(s);
                            card.setScaleY(s);
                            card.setTranslationX(lerp(tx0, 0f, f));
                            card.setTranslationY(lerp(ty0, 0f, f));
                            cornerRadius = lerp(r0, 0f, f);
                            card.invalidateOutline();
                            scrim.setAlpha(lerp(a0, 1f, f));
                        });
                        back.start();
                    }
                    return true;
                default:
                    return false;
            }
        });
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Fine dell'elaborazione

    /** La foto finale è pronta: la carica e la rivela con un'onda di scintille dal centro. */
    /** Dopo la rivelazione apre da solo la foto nel visualizzatore (Google Foto). */
    private boolean autoOpen;

    void revealAndOpen(Uri ready) {
        autoOpen = true;
        reveal(ready);
    }

    void reveal(Uri ready) {
        if (closed) return;
        if (!opened) { pendingReveal = ready; return; }
        long wait = MIN_SPARKLE_MS - (System.currentTimeMillis() - sparkleStart);
        if (wait > 0) {
            root.postDelayed(() -> reveal(ready), wait);
            return;
        }
        uri = ready;
        new Thread(() -> {
            Bitmap bmp = null;
            try {
                bmp = decodeForScreen(ready);
            } catch (Throwable t) {
                Log.e(TAG, "anteprima della foto non caricata: " + t);
            }
            Bitmap result = bmp;
            root.post(() -> {
                if (closed) return;
                if (result != null) finalImage.setImageBitmap(result);
                finalImage.setReveal(1f);
                finalImage.setAlpha(0f);
                setBlur(finalImage, maxBlur());
                finalImage.setVisibility(View.VISIBLE);
                finalImage.post(() -> sparkles.setArea(drawnRect(finalImage)));
                // Piano piano la sfocatura svanisce e la foto migliora fino alla versione finale.
                ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
                a.setDuration(1300);
                a.setInterpolator(new PathInterpolator(0.4f, 0f, 0.2f, 1f));
                a.addUpdateListener(an -> {
                    float f = (float) an.getAnimatedValue();
                    float r = maxBlur() * (1f - f);
                    setBlur(preview, r);
                    setBlur(finalImage, r);
                    finalImage.setAlpha(Math.min(1f, f * 1.6f));
                    sparkles.setFade(1f - f);
                });
                a.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        setBlur(finalImage, 0f);
                        finalImage.setAlpha(1f);
                        sparkles.fadeOut();
                        if (autoOpen) {
                            root.postDelayed(() -> {
                                if (closed) return;
                                Uri u = uri;
                                dismiss(false);
                                if (u != null) ProcessingWait.openInViewer(activity, u, null);
                            }, 150);
                        }
                    }
                });
                a.start();
                chip.animate().alpha(0f).setDuration(250).withEndAction(() -> {
                    openButton.setVisibility(View.VISIBLE);
                    openButton.animate().alpha(1f).setDuration(250).start();
                }).start();
            });
        }, "EuthopiarReviewDecode").start();
    }

    /** Tempo scaduto: smette di brillare e lascia chiudere. */
    void timeout() {
        if (closed) return;
        sparkles.fadeOut();
        chip.setText("Elaborazione non completata");
        root.setOnClickListener(v -> dismiss(true));
    }

    // ---------------------------------------------------------------------------------------------------------------

    private void registerBack() {
        if (Build.VERSION.SDK_INT < 33) return;
        try {
            OnBackInvokedCallback cb = () -> dismiss(true);
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_OVERLAY, cb);
            backCallback = cb;
        } catch (Throwable t) {
            Log.e(TAG, "gesto indietro non registrato: " + t);
        }
    }

    private void unregisterBack() {
        if (Build.VERSION.SDK_INT < 33 || backCallback == null) return;
        try {
            activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback((OnBackInvokedCallback) backCallback);
        } catch (Throwable ignored) {
        }
        backCallback = null;
    }

    private Bitmap decodeForScreen(Uri u) throws Exception {
        int maxSide = Math.max(root.getWidth(), root.getHeight());
        if (maxSide <= 0) maxSide = 2400;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = activity.getContentResolver().openInputStream(u)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2;
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inSampleSize = sample;
        Bitmap bmp;
        try (InputStream in = activity.getContentResolver().openInputStream(u)) {
            bmp = BitmapFactory.decodeStream(in, null, o);
        }
        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try (InputStream in = activity.getContentResolver().openInputStream(u)) {
            orientation = new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        } catch (Throwable ignored) {
        }
        int deg = orientation == ExifInterface.ORIENTATION_ROTATE_90 ? 90
                : orientation == ExifInterface.ORIENTATION_ROTATE_180 ? 180
                : orientation == ExifInterface.ORIENTATION_ROTATE_270 ? 270 : 0;
        if (bmp != null && deg != 0) {
            Matrix m = new Matrix();
            m.postRotate(deg);
            Bitmap r = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
            if (r != bmp) bmp.recycle();
            bmp = r;
        }
        return bmp;
    }

    /** Anteprima piccolissima della foto (per la fase sfocata), o null. */
    static Bitmap smallPreview(Activity activity, Uri u) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = 16;
            Bitmap b;
            try (InputStream in = activity.getContentResolver().openInputStream(u)) {
                b = BitmapFactory.decodeStream(in, null, o);
            }
            return b;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Zona dello schermo dove l'immagine è disegnata (senza le bande nere ai lati). */
    private static RectF drawnRect(ImageView iv) {
        android.graphics.drawable.Drawable d = iv.getDrawable();
        if (d == null || d.getIntrinsicWidth() <= 0 || d.getIntrinsicHeight() <= 0) {
            return new RectF(0, 0, iv.getWidth(), iv.getHeight());
        }
        RectF r = new RectF(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());
        iv.getImageMatrix().mapRect(r);
        return r;
    }

    private TextView pill(Context c, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextColor(Color.WHITE);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        t.setPadding(dp(14), dp(7), dp(16), dp(7));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x66303030);
        bg.setStroke(Math.max(1, dp(1) / 2), 0x33FFFFFF);
        bg.setCornerRadius(dp(18));
        t.setBackground(bg);
        return t;
    }

    private int dp(int v) {
        return Math.round(v * activity.getResources().getDisplayMetrics().density);
    }

    /** Sfocatura dell'immagine (Android 12+): raggio in pixel, 0 = nitida. */
    private static void setBlur(View v, float radius) {
        if (Build.VERSION.SDK_INT < 31) return;
        if (radius < 0.5f) {
            v.setRenderEffect(null);
        } else {
            v.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                    radius, radius, android.graphics.Shader.TileMode.CLAMP));
        }
    }

    private float maxBlur() {
        return dp(20);
    }

    private static float lerp(float a, float b, float f) {
        return a + (b - a) * f;
    }

    // ---------------------------------------------------------------------------------------------------------------

    /** Immagine che si rivela con un cerchio che si allarga dal centro. */
    private static final class RevealImage extends ImageView {
        private final Path clip = new Path();
        private float reveal = 0f;

        RevealImage(Context c) {
            super(c);
        }

        void setReveal(float f) {
            reveal = f;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (reveal >= 1f) { super.onDraw(canvas); return; }
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float r = (float) Math.hypot(cx, cy) * reveal;
            clip.reset();
            clip.addCircle(cx, cy, r, Path.Direction.CW);
            canvas.save();
            canvas.clipPath(clip);
            super.onDraw(canvas);
            canvas.restore();
        }
    }

    /**
     * Granelli di luce: durante l'elaborazione brillano e si spengono a caso, più fitti lungo onde lente che
     * attraversano la foto, sopra una foschia leggera; alla rivelazione si accendono sul fronte dell'onda.
     */
    private static final class Sparkles extends View {
        private static final int COUNT = 1400;
        private final float[] x = new float[COUNT], y = new float[COUNT], phase = new float[COUNT],
                speed = new float[COUNT], size = new float[COUNT];
        private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint haze = new Paint();
        private ValueAnimator clock;
        private float time;
        private float intensity = 0f;      // 0..1, sale all'inizio e scende alla fine
        private float revealFront = -1f;   // 0..1 durante la rivelazione
        private final RectF area = new RectF();

        void setArea(RectF r) {
            area.set(r);
            invalidate();
        }

        Sparkles(Context c) {
            super(c);
            float density = c.getResources().getDisplayMetrics().density;
            Random random = new Random();
            for (int i = 0; i < COUNT; i++) {
                x[i] = random.nextFloat();
                y[i] = random.nextFloat();
                phase[i] = random.nextFloat() * 6.2832f;
                speed[i] = 1.5f + random.nextFloat() * 3.5f;
                size[i] = (0.5f + random.nextFloat() * random.nextFloat() * 1.3f) * density;
            }
            dot.setColor(Color.WHITE);
            haze.setColor(Color.WHITE);
        }

        void startProcessing() {
            if (clock != null) return;
            clock = ValueAnimator.ofFloat(0f, 1f);
            clock.setDuration(1000);
            clock.setRepeatCount(ValueAnimator.INFINITE);
            clock.setInterpolator(new LinearInterpolator());
            final long t0 = System.nanoTime();
            clock.addUpdateListener(a -> {
                time = (System.nanoTime() - t0) / 1e9f;
                invalidate();
            });
            clock.start();
            ValueAnimator in = ValueAnimator.ofFloat(0f, 1f);
            in.setDuration(600);
            in.addUpdateListener(a -> intensity = (float) a.getAnimatedValue());
            in.start();
        }

        private float fade = 1f;

        void setFade(float f) {
            fade = Math.max(0f, Math.min(1f, f));
            invalidate();
        }

        void setRevealFront(float f) {
            revealFront = f;
            if (clock == null) startProcessing();
        }

        void fadeOut() {
            ValueAnimator out = ValueAnimator.ofFloat(intensity, 0f);
            out.setDuration(500);
            out.addUpdateListener(a -> intensity = (float) a.getAnimatedValue());
            out.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    stopAll();
                    setVisibility(GONE);
                }
            });
            out.start();
        }

        void stopAll() {
            if (clock != null) clock.cancel();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (intensity <= 0.001f) return;
            if (getWidth() == 0 || getHeight() == 0) return;
            if (area.isEmpty()) area.set(0, 0, getWidth(), getHeight());
            float left = area.left, top = area.top, w = area.width(), h = area.height();
            boolean revealing = revealFront >= 0f;
            // Foschia leggera che "respira" (solo durante l'attesa), solo sulla foto.
            if (!revealing) {
                int a = (int) (intensity * fade * (14 + 8 * Math.sin(time * 1.6)));
                haze.setAlpha(Math.max(0, a));
                canvas.drawRect(area, haze);
            }
            // Il cerchio della rivelazione parte dal centro dello schermo (come RevealImage).
            float cx = getWidth() / 2f, cy = getHeight() / 2f, maxR = (float) Math.hypot(cx, cy);
            for (int i = 0; i < COUNT; i++) {
                float px = left + x[i] * w, py = top + y[i] * h;
                float a;
                if (revealing) {
                    // Scintille sul fronte del cerchio che si allarga.
                    float r = (float) Math.hypot(px - cx, py - cy) / maxR;
                    float d = Math.abs(r - revealFront);
                    a = Math.max(0f, 1f - d / 0.08f);
                    a *= 0.6f + 0.4f * (float) Math.sin(phase[i] + time * speed[i] * 2f);
                } else {
                    // Brillio casuale, più fitto lungo due onde diagonali lente.
                    float tw = 0.5f + 0.5f * (float) Math.sin(phase[i] + time * speed[i]);
                    tw = tw * tw * tw;
                    float wave1 = 0.5f + 0.5f * (float) Math.sin((x[i] + y[i]) * 5f - time * 1.3f);
                    float wave2 = 0.5f + 0.5f * (float) Math.sin((x[i] - y[i]) * 3.5f + time * 0.9f);
                    a = tw * (0.25f + 0.75f * wave1 * wave2);
                }
                a *= intensity * fade;
                if (a < 0.03f) continue;
                dot.setAlpha((int) (a * 235));
                canvas.drawCircle(px, py, size[i] * (revealing ? 1.3f : 1f), dot);
            }
        }
    }
}
