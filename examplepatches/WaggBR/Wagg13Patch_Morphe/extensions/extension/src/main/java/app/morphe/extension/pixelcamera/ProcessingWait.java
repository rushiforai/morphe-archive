// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.ProcessingWait.java
package app.morphe.extension.pixelcamera;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/**
 * Al posto del toast "Elaborazione in corso": un visualizzatore stile Google Foto con luccichio finché la foto
 * è pronta (o, se non si può, un anello attorno alla miniatura), poi la foto finale compare con una dissolvenza.
 */
@SuppressWarnings("unused")
public final class ProcessingWait {
    private ProcessingWait() {}

    private static final String TAG = "EuthopiarReview";
    private static final long POLL_MS = 250;
    private static final long TIMEOUT_MS = 60_000;
    private static final long RECENT_MS = 20_000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<View> thumbnail = new WeakReference<>(null);
    private static WeakReference<android.graphics.Bitmap> previewBitmap = new WeakReference<>(null);
    private static Waiter current;

    /** Chiamato all'inizio dell'apertura dell'anteprima con la vista della miniatura. */
    public static void setThumbnail(View view) {
        if (view != null) thumbnail = new WeakReference<>(view);
    }

    /** Chiamato all'apertura dell'anteprima con l'immagine della miniatura (può essere null). */
    public static void setPreview(android.graphics.Bitmap bitmap) {
        previewBitmap = new WeakReference<>(bitmap);
    }

    /**
     * La fotocamera ha una sua animazione (la miniatura che si ingrandisce) prima di aprire la foto: con il nostro
     * visualizzatore partirebbero due animazioni. La rendiamo invisibile (continua a girare, ma non si vede).
     */
    public static void muteTransition(View transition) {
        if (transition != null) transition.setAlpha(0f);
    }

    /** Il visualizzatore è stato chiuso dall'utente: si smette di aspettare. */
    static void overlayClosed(ReviewOverlay overlay) {
        if (current != null && current.overlay == overlay) {
            MAIN.removeCallbacks(current);
            current = null;
        }
    }

    /** Chiamato al posto del toast: la foto non è ancora pronta. */
    public static void start(Activity activity, Intent intent) {
        try {
            if (current != null) return; // già in attesa: l'anello sta girando
            current = new Waiter(activity, intent);
            current.begin();
        } catch (Throwable t) {
            current = null;
            Log.e(TAG, "attesa elaborazione non riuscita: " + t);
        }
    }

    /**
     * Chiamato al posto del "return true" di prepareReview (foto già salvata): se l'AI sta ancora lavorando sulla foto,
     * Google Foto la mostrerebbe e poi la ricaricherebbe a metà visione. Allora si aspetta con l'anello.
     */
    public static boolean allowOpen(Activity activity, Intent intent) {
        try {
            Uri fast = SfIsp.readyFastPhoto();
            if (fast != null && current == null) {
                open(activity, fast, thumbnail.get());
                return false;
            }
            if (AiEnhance.anyPending()) {
                start(activity, intent);
                return false;
            }
            // Foto già pronta: si apre normalmente (cresce dalla miniatura), senza sfocatura né puntini.
            Uri data = intent == null ? null : intent.getData();
            String path = data == null ? null : data.getPath();
            if (data != null && "media".equals(data.getAuthority()) && path != null && path.contains("/images/media/")
                    && published(activity.getContentResolver(), data) && current == null) {
                open(activity, data, thumbnail.get());
                return false;
            }
            return true;
        } catch (Throwable t) {
            return true;
        }
    }

    private static final class Waiter implements Runnable {
        private final WeakReference<Activity> activity;
        private final Uri exact; // URI della foto se l'intent la contiene già
        private final long startedAt = SystemClock.uptimeMillis();
        private final long tapWallMs = System.currentTimeMillis();
        private final View view;
        private final Ring ring = new Ring();
        ReviewOverlay overlay;

        Waiter(Activity activity, Intent intent) {
            this.activity = new WeakReference<>(activity);
            Uri data = intent.getData();
            String path = data == null ? null : data.getPath();
            this.exact = data != null && "media".equals(data.getAuthority()) && path != null
                    && path.contains("/images/media/") ? data : null;
            this.view = thumbnail.get();
        }

        void begin() {
            Activity act = activity.get();
            try {
                if (act != null && SfSettings.bool(SfSettings.VIEWER, true)) {
                    overlay = ReviewOverlay.show(act, placeholder(), view);
                }
            } catch (Throwable t) {
                Log.e(TAG, "visualizzatore non disponibile, uso l'anello: " + t);
                overlay = null;
            }
            if (overlay == null && view != null) {
                view.post(() -> {
                    ring.setBounds(0, 0, view.getWidth(), view.getHeight());
                    view.getOverlay().add(ring);
                    ring.start(view);
                });
            }
            MAIN.postDelayed(this, POLL_MS);
        }

        private android.graphics.Bitmap placeholder() {
            android.graphics.Bitmap b = previewBitmap.get();
            if (b != null && !b.isRecycled()) return b;
            // Altrimenti si "fotografa" la miniatura: piccola e sfocata, come l'anteprima dei Pixel.
            if (view != null && view.getWidth() > 0 && view.getHeight() > 0) {
                try {
                    android.graphics.Bitmap s = android.graphics.Bitmap.createBitmap(view.getWidth(), view.getHeight(),
                            android.graphics.Bitmap.Config.ARGB_8888);
                    view.draw(new android.graphics.Canvas(s));
                    return s;
                } catch (Throwable ignored) {
                }
            }
            return null;
        }

        private void finish(Uri ready) {
            finish(ready, false);
        }

        private void finish(Uri ready, boolean fast) {
            current = null;
            if (overlay != null) {
                if (overlay.isClosed()) return;
                if (ready != null && fast) overlay.revealAndOpen(ready);
                else if (ready != null) overlay.reveal(ready);
                else overlay.timeout();
                return;
            }
            if (view != null) {
                ring.stop();
                view.getOverlay().remove(ring);
            }
            Activity a = activity.get();
            if (ready != null && a != null && !a.isFinishing()) open(a, ready, view);
        }

        @Override
        public void run() {
            Activity a = activity.get();
            if (a == null || a.isFinishing()) { finish(null); return; }
            Uri ready = null;
            // Foto subito: la foto dello sviluppo veloce è pronta, non si aspetta HDR+.
            Uri fast = SfIsp.readyFastPhoto();
            if (fast != null) { finish(fast, true); return; }
            try {
                ready = exact != null ? (published(a.getContentResolver(), exact) ? exact : null) : newestReady(a);
                // Miglioramento AI ancora in corso su questa foto: l'anello continua a girare.
                if (ready != null && AiEnhance.pending(ContentUris.parseId(ready), modifiedMs(a.getContentResolver(), ready))) {
                    ready = null;
                }
            } catch (Throwable t) {
                Log.e(TAG, "controllo della foto non riuscito: " + t);
            }
            if (ready != null) { finish(ready); return; }
            if (SystemClock.uptimeMillis() - startedAt > TIMEOUT_MS) { finish(null); return; }
            MAIN.postDelayed(this, POLL_MS);
        }

        /** L'ultima foto di questa app: pronta solo se non è più "pending" e non è più vecchia del tocco. */
        private Uri newestReady(Activity a) {
            Uri images = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            Bundle args = new Bundle();
            args.putInt(MediaStore.QUERY_ARG_MATCH_PENDING, MediaStore.MATCH_INCLUDE);
            args.putString(ContentResolver.QUERY_ARG_SQL_SELECTION, MediaStore.MediaColumns.OWNER_PACKAGE_NAME + "=?");
            args.putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, new String[]{a.getPackageName()});
            args.putStringArray(ContentResolver.QUERY_ARG_SORT_COLUMNS, new String[]{MediaStore.MediaColumns.DATE_MODIFIED});
            args.putInt(ContentResolver.QUERY_ARG_SORT_DIRECTION, ContentResolver.QUERY_SORT_DIRECTION_DESCENDING);
            args.putInt(ContentResolver.QUERY_ARG_LIMIT, 1);
            String[] cols = {MediaStore.MediaColumns._ID, MediaStore.MediaColumns.IS_PENDING,
                    MediaStore.MediaColumns.SIZE, MediaStore.MediaColumns.DATE_MODIFIED};
            try (Cursor c = a.getContentResolver().query(images, cols, args, null)) {
                if (c == null || !c.moveToFirst()) return null;
                boolean pending = c.getInt(1) != 0;
                long size = c.getLong(2);
                long modifiedMs = c.getLong(3) * 1000L;
                if (pending || size <= 0) return null;
                // La foto pronta deve essere recente: altrimenti è quella di prima e si aspetta ancora.
                if (tapWallMs - modifiedMs > RECENT_MS) return null;
                return ContentUris.withAppendedId(images, c.getLong(0));
            }
        }
    }

    private static long modifiedMs(ContentResolver cr, Uri uri) {
        try (Cursor c = cr.query(uri, new String[]{MediaStore.MediaColumns.DATE_MODIFIED}, null, null, null)) {
            return c != null && c.moveToFirst() ? c.getLong(0) * 1000L : 0L;
        } catch (RuntimeException e) {
            return 0L;
        }
    }

    private static boolean published(ContentResolver cr, Uri uri) {
        try (Cursor c = cr.query(uri, new String[]{MediaStore.MediaColumns.IS_PENDING, MediaStore.MediaColumns.SIZE},
                null, null, null)) {
            return c != null && c.moveToFirst() && c.getInt(0) == 0 && c.getLong(1) > 0;
        } catch (RuntimeException e) {
            return false;
        }
    }

    static void openInViewer(Activity a, Uri uri, View from) {
        open(a, uri, from);
    }

    private static void open(Activity a, Uri uri, View from) {
        Intent view = new Intent(Intent.ACTION_VIEW);
        view.setDataAndType(uri, "image/jpeg");
        view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        String pkg = chosenViewer(a);
        if (pkg == null && installed(a, "com.google.android.apps.photos")) pkg = "com.google.android.apps.photos";
        if (pkg != null) view.setPackage(pkg);
        android.os.Bundle anim = null;
        if (from != null && from.isAttachedToWindow() && from.getWidth() > 0) {
            // La foto si apre "crescendo" dalla miniatura, senza la transizione condivisa che rimbalza.
            anim = android.app.ActivityOptions.makeScaleUpAnimation(from, 0, 0, from.getWidth(), from.getHeight()).toBundle();
        }
        try {
            a.startActivity(view, anim);
        } catch (Throwable t) {
            view.setPackage(null);
            try { a.startActivity(view); } catch (Throwable t2) { Log.e(TAG, "impossibile aprire la foto: " + t2); }
        }
    }

    /** Visualizzatore scelto nelle impostazioni delle patch di Akshayykadam, se c'è. */
    private static String chosenViewer(Activity a) {
        try {
            Class<?> c = Class.forName("com.google.android.patch.cameralooks.TomtePhotoViewer", false, a.getClassLoader());
            Method m = c.getMethod("selection", Activity.class, boolean.class);
            return (String) m.invoke(null, a, false);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean installed(Activity a, String pkg) {
        try {
            a.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /** Anello bianco che gira attorno alla miniatura, con un leggero "respiro" della lunghezza dell'arco. */
    private static final class Ring extends Drawable {
        private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();
        private ValueAnimator animator;
        private float phase;

        Ring() {
            track.setStyle(Paint.Style.STROKE);
            track.setColor(0x40FFFFFF);
            arc.setStyle(Paint.Style.STROKE);
            arc.setStrokeCap(Paint.Cap.ROUND);
            arc.setColor(0xFFFFFFFF);
        }

        void start(View host) {
            float stroke = Math.max(4f, host.getResources().getDisplayMetrics().density * 3f);
            track.setStrokeWidth(stroke);
            arc.setStrokeWidth(stroke);
            animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(1400);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setInterpolator(new LinearInterpolator());
            animator.addUpdateListener(an -> {
                phase = (float) an.getAnimatedValue();
                invalidateSelf();
                host.invalidate();
            });
            animator.start();
        }

        void stop() {
            if (animator != null) animator.cancel();
        }

        @Override
        public void draw(Canvas canvas) {
            float inset = arc.getStrokeWidth() / 2f + 1f;
            oval.set(getBounds());
            float size = Math.min(oval.width(), oval.height());
            float cx = oval.centerX(), cy = oval.centerY();
            oval.set(cx - size / 2f + inset, cy - size / 2f + inset, cx + size / 2f - inset, cy + size / 2f - inset);
            canvas.drawOval(oval, track);
            float sweep = 60f + 200f * (float) (0.5 - 0.5 * Math.cos(phase * 2 * Math.PI));
            canvas.drawArc(oval, phase * 360f * 2f - 90f, sweep, false, arc);
        }

        @Override public void setAlpha(int alpha) { arc.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { arc.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
