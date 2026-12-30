package app.southstar21.extension.shared.bar;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Outline;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;

import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;

/**
 * The bar as it is set now, for a menu: the real one, over a picture, answering taps and drags. It
 * follows the settings by itself, and draws only while something moves.
 */
@SuppressLint("ViewConstructor")
final class BarStage extends FrameLayout {
    private static final int RADIUS_DP = 26;
    /** When the page sliding in settles (uptime ms), see {@link BarMenu#pageSlides}. */
    static long slideEndsAt;

    private final ImageView under;
    private BarPreview preview;
    private Bitmap picture;
    private boolean dark;
    private final Runnable settingsChanged = this::changed;
    private final Runnable start = this::start;

    BarStage(Activity activity, boolean dark) {
        super(activity);
        this.dark = dark;
        float density = activity.getResources().getDisplayMetrics().density;
        setBackgroundColor(dark ? SystemColors.PREVIEW_DARK : 0xFFE3E5EC);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), RADIUS_DP * density);
            }
        });
        setClipToOutline(true);
        // Until the bar is there, and it's what shows while the page slides in.
        under = new ImageView(activity);
        under.setScaleType(ImageView.ScaleType.CENTER_CROP);
        addView(under, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        StylePicture.detailed(bitmap -> {
            picture = bitmap;
            under.setImageBitmap(bitmap);
            startSoon();
        });
    }

    private void changed() {
        if (preview != null) preview.changed();
    }

    void hold(boolean hold) {
        if (hold) removeCallbacks(start);
        else startSoon();
    }

    BarPreview preview() {
        return preview;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        BarStyle.watch(settingsChanged);
        changed();
        startSoon();
    }

    @Override
    protected void onDetachedFromWindow() {
        BarStyle.unwatch(settingsChanged);
        removeCallbacks(start);
        super.onDetachedFromWindow();
    }

    /** Once the page has slid in: made during the slide, the bar's first frames would hold it up. */
    private void startSoon() {
        if (preview != null || picture == null || !isAttachedToWindow()) return;
        removeCallbacks(start);
        postDelayed(start, Math.max(0, slideEndsAt - SystemClock.uptimeMillis() - 70));
    }

    private void start() {
        if (preview != null || !isAttachedToWindow()) return;
        preview = BarPreview.stage((Activity) getContext(), BarStyle::get, picture);
        // The strip has its own corners.
        preview.setClipToOutline(false);
        preview.setDark(dark);
        preview.setAlpha(0f);
        addView(preview, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        preview.animate().alpha(1f).setDuration(Motion.SHORT).start();
    }
}
