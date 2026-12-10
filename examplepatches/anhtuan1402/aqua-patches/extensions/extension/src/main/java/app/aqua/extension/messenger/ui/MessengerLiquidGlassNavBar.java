package app.aqua.extension.messenger.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.aqua.extension.glass.DrawnTabs;
import app.aqua.extension.glass.GlassBar;
import app.aqua.extension.messenger.settings.MessengerPrefs;
import app.aqua.extension.messenger.shared.MessengerEnv;
import app.aqua.extension.messenger.shared.MessengerUi;

/**
 * Attaches the real-time GPU Liquid Glass navigation bar ({@link GlassBar}, ported from
 * Prophet1218/Facebook-patches) onto Messenger's {@code MainActivity} with live Aqua Settings
 * toggling, and adds a subtle matching hairline rim onto {@code InboxThreadPreviewDialogFragment}.
 */
@SuppressWarnings("unused")
public final class MessengerLiquidGlassNavBar {
    private static final String TAG = "AquaMsgNav";
    private static final String MAIN_ACTIVITY = "com.facebook.messenger.neue.MainActivity";
    private static final int PREVIEW_TAG = 0x7E5A7213;

    private static final Set<View> ACTIVE_PREVIEWS = Collections.synchronizedSet(
        Collections.newSetFromMap(new WeakHashMap<>())
    );

    private MessengerLiquidGlassNavBar() { }

    public static boolean isEnabled(Context context) {
        return MessengerPrefs.bool(
            context,
            MessengerPrefs.LIQUID_GLASS_NAV_BAR,
            MessengerPrefs.DEFAULT_LIQUID_GLASS_NAV_BAR
        );
    }

    /** Hooked at the end of Messenger's {@code MainActivity} creation ({@code MainActivity_onCreate_end}). */
    public static void onMainActivityCreate(Activity activity) {
        if (activity == null) return;
        GlassBar.attach(
            activity,
            MAIN_ACTIVITY,
            DrawnTabs.MESSENGER,
            MessengerLiquidGlassNavBar::isEnabled,
            false,
            false,
            false
        );
    }

    /** Called on {@code InboxThreadPreviewDialogFragment}'s preview container FrameLayout. */
    public static void stylePreviewCard(View previewContainer) {
        if (previewContainer == null) return;
        try {
            ACTIVE_PREVIEWS.add(previewContainer);
            applyPreviewRim(previewContainer);
        } catch (Throwable failure) {
            Log.w(TAG, "Unable to apply preview card rim", failure);
        }
    }

    /** Called live when the user flips the Liquid Glass switch in Aqua Settings. */
    public static void refreshAll() {
        GlassBar.refreshAll();
        synchronized (ACTIVE_PREVIEWS) {
            for (View preview : ACTIVE_PREVIEWS) {
                if (preview != null) {
                    preview.post(() -> applyPreviewRim(preview));
                }
            }
        }
    }

    private static void applyPreviewRim(View previewContainer) {
        Context ctx = previewContainer.getContext();
        boolean enabled = isEnabled(ctx);
        Object existing = previewContainer.getTag(PREVIEW_TAG);
        CardRimDrawable rim = (existing instanceof CardRimDrawable) ? (CardRimDrawable) existing : null;

        if (!enabled) {
            if (rim != null) {
                previewContainer.getOverlay().remove(rim);
            }
            return;
        }

        boolean dark = MessengerEnv.isDarkMode(ctx, previewContainer);
        if (rim == null) {
            rim = new CardRimDrawable(ctx, 22f);
            previewContainer.setTag(PREVIEW_TAG, rim);
            CardRimDrawable finalRim = rim;
            previewContainer.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) ->
                finalRim.setBounds(0, 0, r - l, b - t)
            );
        }
        rim.setDarkMode(dark);
        rim.setBounds(0, 0, previewContainer.getWidth(), previewContainer.getHeight());
        previewContainer.getOverlay().remove(rim);
        previewContainer.getOverlay().add(rim);
        previewContainer.invalidate();
    }

    /** Subtle hairline border overlay for the chat preview card. */
    private static final class CardRimDrawable extends Drawable {
        private final Context context;
        private final float cornerRadiusDp;
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean darkMode;

        CardRimDrawable(Context context, float cornerRadiusDp) {
            this.context = context;
            this.cornerRadiusDp = cornerRadiusDp;
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        void setDarkMode(boolean dark) {
            if (this.darkMode != dark) {
                this.darkMode = dark;
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.width() <= 0 || bounds.height() <= 0) return;

            float stroke = Math.max(1.0f, MessengerUi.dp(context, 0.9f));
            float half = stroke * 0.5f;
            float radius = MessengerUi.dp(context, cornerRadiusDp);

            rect.set(bounds.left + half, bounds.top + half, bounds.right - half, bounds.bottom - half);
            rimPaint.setStrokeWidth(stroke);
            rimPaint.setColor(darkMode ? 0x26FFFFFF : 0x1A000000);
            canvas.drawRoundRect(rect, radius, radius, rimPaint);
        }

        @Override
        public void setAlpha(int alpha) { }

        @Override
        public void setColorFilter(ColorFilter colorFilter) { }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
