package app.southstar21.extension.reddit.bar;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.Objects;

import app.southstar21.extension.reddit.Bridge;
import app.southstar21.extension.reddit.RedditHooks;
import app.southstar21.extension.shared.bar.BarIcon;

/** The account's picture for its tab, round, loaded the way Reddit loads its own. */
final class Avatar {
    /** Bigger than the bar ever shows it. */
    private static final int SIZE_PX = 144;

    private static String url;
    private static Context context;
    private static Target target;
    private static BarIcon icon;
    private static boolean changed;

    private Avatar() {
    }

    /** The picture to show, or null for none. Reddit may say so from any thread. */
    static void show(String newUrl) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (Objects.equals(url, newUrl)) return;
            url = newUrl;
            target = null;
            icon = null;
            changed = true;
            load();
        });
    }

    static void start(Activity activity) {
        if (context != null) return;
        context = activity.getApplicationContext();
        load();
    }

    private static void load() {
        if (context == null || url == null) return;
        try {
            target = new Target(context);
            Bridge.load(context, url, target);
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, "The account's picture can't be loaded", t);
        }
    }

    /** Null until it's there. */
    static BarIcon icon() {
        return icon;
    }

    static boolean takeChanged() {
        boolean was = changed;
        changed = false;
        return was;
    }

    /** In no window: only what the picture is loaded into. */
    @SuppressLint("AppCompatCustomView")
    private static final class Target extends ImageView {
        Target(Context context) {
            super(context);
            setLayoutParams(new ViewGroup.LayoutParams(SIZE_PX, SIZE_PX));
            setScaleType(ScaleType.CENTER_CROP);
        }

        @Override
        public void setImageDrawable(Drawable drawable) {
            super.setImageDrawable(drawable);
            if (drawable == null || target != this) return;
            try {
                icon = new Round(copy(drawable));
                changed = true;
                RedditPage.look();
            } catch (Throwable t) {
                Log.e(RedditHooks.TAG, "The account's picture can't be shown", t);
            }
        }
    }

    /** A bitmap of its own: the loader may use its one again for something else. */
    private static Bitmap copy(Drawable drawable) {
        Bitmap bitmap = Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888);
        int w = Math.max(1, drawable.getIntrinsicWidth()), h = Math.max(1, drawable.getIntrinsicHeight());
        // Filled, and a picture higher than wide (a whole snoovatar) from its top, where the head is.
        float k = Math.max(SIZE_PX / (float) w, SIZE_PX / (float) h);
        Canvas canvas = new Canvas(bitmap);
        canvas.translate((SIZE_PX - w * k) / 2f, 0);
        canvas.scale(k, k);
        drawable.setBounds(0, 0, w, h);
        drawable.draw(canvas);
        return bitmap;
    }

    private static final class Round extends BarIcon {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final BitmapShader shader;
        private final Matrix fit = new Matrix();

        Round(Bitmap picture) {
            shader = new BitmapShader(picture, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            paint.setShader(shader);
        }

        @Override
        public void draw(Canvas canvas, int size, int ink, boolean selected) {
            fit.setScale(size / (float) SIZE_PX, size / (float) SIZE_PX);
            shader.setLocalMatrix(fit);
            canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint);
        }
    }
}
