package app.southstar21.extension.instagram.liquidglass;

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

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;

/**
 * The Style page's strip of Instagram: the real header and the user's real bar, as they are set
 * now, over a picture. The bar answers taps and drags. It draws only while something moves.
 */
@SuppressLint("ViewConstructor")
public final class StyleStage extends FrameLayout {
    public static final int HEIGHT_DP = 204, RADIUS_DP = 26;
    /** The preview's empty status bar, which stays above the strip's edge. */
    private static final int HIDDEN_DP = 22;

    private final float density;
    private final ImageView under;
    private NavbarPreview preview;
    private Bitmap picture;

    public StyleStage(Activity activity, boolean dark) {
        super(activity);
        density = activity.getResources().getDisplayMetrics().density;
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
        addView(under, stageParams());
    }

    private LayoutParams stageParams() {
        LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Dims.dp(density, HEIGHT_DP + HIDDEN_DP));
        lp.topMargin = -Dims.dp(density, HIDDEN_DP);
        return lp;
    }

    /** The picture it stands on; the bar comes with it. */
    public void setPicture(Bitmap bitmap) {
        picture = bitmap;
        under.setImageBitmap(bitmap);
        startSoon();
    }

    /** The style, or something of it, changed: the header and the bar follow. */
    public void changed() {
        if (preview != null) preview.studioChanged();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startSoon();
    }

    /** Once the page has slid in: made during the slide, the bar's first frames would hold it up. */
    private void startSoon() {
        if (preview != null || picture == null || !isAttachedToWindow()) return;
        removeCallbacks(start);
        postDelayed(start, Math.max(0, BarCard.slideEndsAt - SystemClock.uptimeMillis() - 70));
    }

    private final Runnable start = this::start;

    private void start() {
        if (preview != null || !isAttachedToWindow()) return;
        preview = NavbarPreview.styleStage((Activity) getContext(), new Now(), picture);
        // The strip has its own corners.
        preview.setClipToOutline(false);
        LayoutParams bar = (LayoutParams) preview.bar.getLayoutParams();
        bar.bottomMargin = Dims.dp(density, 4);
        preview.setAlpha(0f);
        addView(preview, stageParams());
        preview.animate().alpha(1f).setDuration(Motion.SHORT).start();
    }

    /** The user's settings, as they are at the moment. */
    private static final class Now implements NavbarPreview.Studio {
        @Override
        public boolean on() {
            return InstagramStyle.glassy(InstagramStyle.HEADER);
        }

        @Override
        public boolean buttons() {
            return LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS.get();
        }

        @Override
        public boolean clear() {
            return false;
        }

        @Override
        public boolean whiteTitle() {
            return LiquidGlassNavBarPatch.WHITE_HEADER_TITLE.get();
        }

        @Override
        public boolean fullScreen() {
            return false;
        }

        @Override
        public boolean frostedStrip() {
            return false;
        }

        @Override
        public boolean shareButtons() {
            return false;
        }

        @Override
        public boolean commentsField() {
            return false;
        }
    }
}
