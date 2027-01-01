package app.voidhack.extension.applemusic.glass;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RecordingCanvas;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

import app.voidhack.extension.applemusic.appearance.SettingsPage;

import java.util.ArrayList;
import java.util.List;
import app.voidhack.extension.applemusic.diagnostics.PatchLog;

/** Only the artwork goes into the backdrop. The interactive controls draw above it. */
final class GlassPreview extends FrameLayout {
    private final RenderNode artwork = new RenderNode("Liquid Glass preview artwork");
    private final float density = getResources().getDisplayMetrics().density;
    private final List<View> surfaces = new ArrayList<>();
    private GlassAppearance appearance;
    private int track;

    GlassPreview(SettingsPage page, boolean tablet, boolean split) {
        super(page.activity);
        appearance = GlassPreferences.load(getContext());
        setBackground(page.round(page.cardFill, 18));
        setClipToOutline(true);
        setClipChildren(false);
        setWillNotDraw(false);

        int bottom = page.dp(14);
        LayoutParams mini = new LayoutParams(-1, dimension("miniplayer_height"), Gravity.BOTTOM);
        mini.bottomMargin = bottom;
        if (tablet) {
            GlassPreviewTabs tabs = new GlassPreviewTabs(page, this, split);
            LayoutParams navigation = new LayoutParams(-2, page.dp(48), Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            navigation.setMargins(bottom, bottom, bottom, 0);
            addView(tabs, navigation);
            addView(new GlassPreviewPlayer(page, this, split), mini);
            addView(tabs.drawer, new LayoutParams(-1, -1));
        } else {
            int margin = dimension("endMargin");
            LayoutParams navigation = new LayoutParams(-1, dimension("navigation_tabs_height"),
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            navigation.setMargins(margin, 0, margin, bottom);
            GlassPreviewNavigation.install(page, this, navigation);
            mini.bottomMargin += navigation.height + dimension("miniplayer_to_navtabs_spacing");
            addView(new GlassPreviewPlayer(page, this, split), mini);
        }
    }

    private int dimension(String name) {
        return getResources().getDimensionPixelSize(getResources().getIdentifier(name, "dimen",
                getContext().getPackageName()));
    }

    int maxWidth() {
        return dimension("mini_player_max_width") + 2 * dimension("mini_player_horizontal_margin");
    }

    GlassBackdrop backdrop(View surface) {
        try {
            GlassBackdrop backdrop = new GlassBackdrop(artwork, this, surface, () -> appearance);
            surfaces.add(surface);
            return backdrop;
        } catch (IllegalArgumentException failure) {
            PatchLog.w(LiquidGlass.TAG, "Preview shader unavailable", failure);
            return null;
        }
    }

    void show(GlassAppearance appearance) {
        this.appearance = appearance;
        for (View surface : surfaces) surface.invalidate();
    }

    void changeTrack(int track) {
        if (this.track == track) return;
        this.track = track;
        artwork.discardDisplayList();
        invalidate();
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        artwork.discardDisplayList();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (!canvas.isHardwareAccelerated()) return;
        if (!artwork.hasDisplayList()) recordArtwork();
        canvas.drawRenderNode(artwork);
    }

    // Record once per layout. The label, grooves and sleeve give the blur both fine and broad detail.
    private void recordArtwork() {
        int w = getWidth(), h = getHeight();
        artwork.setPosition(0, 0, w, h);
        RecordingCanvas canvas = artwork.beginRecording();
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int[] colors = GlassPreviewPlayer.COLORS[track];
        paint.setShader(new LinearGradient(0, 0, w, h, colors, null, Shader.TileMode.CLAMP));
        canvas.drawPaint(paint);
        float x = w * 0.5f + h * 0.29f, y = h * 0.36f, r = h * 0.9f;
        int black = 0xff11101e;
        paint.setShader(new SweepGradient(x, y, new int[]{black, 0xff595077, black, 0xff23203b,
                black, 0xff806075, black, 0xff23203b, black}, null));
        canvas.drawCircle(x, y, r, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0x32ffffff);
        paint.setStrokeWidth(0.6f * density);
        for (float groove = r * 0.4f; groove < r * 0.99f; groove += density * 3f) {
            canvas.drawCircle(x, y, groove, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setAlpha(255);
        paint.setShader(new LinearGradient(x, y - r * 0.35f, x, y + r * 0.35f,
                colors[0], colors[1], Shader.TileMode.CLAMP));
        canvas.drawCircle(x, y, r * 0.34f, paint);
        paint.setShader(null);
        paint.setColor(black);
        canvas.drawCircle(x, y, r * 0.032f, paint);
        artwork.endRecording();
    }

    @Override protected void onDetachedFromWindow() {
        artwork.discardDisplayList();
        super.onDetachedFromWindow();
    }
}
