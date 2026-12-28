/*
 * Copyright 2026 Save Instants contributors
 */
package app.saveinstants.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;

/** Supplies AndroidView content to the Instants toolbar's Compose layout. */
public final class InstantsControls {
    private static final int TOOLBAR_END_SPACE_DP = 100;
    private static final WeakHashMap<View, WeakReference<Object>> FRAGMENTS = new WeakHashMap<>();
    private static final Function1<Context, View> FACTORY = Control::new;
    private static final Function1<Control, Unit> DOWNLOAD = control -> control.update(false);
    private static final Function1<Control, Unit> GALLERY = control -> control.update(true);

    private InstantsControls() {}

    // The patch writes the Compose adapter and the two fragment model accessors.
    public static void compose(Object composer, Object mode) {}
    private static Object viewerModel(Object fragment) { return null; }
    private static boolean resumed(Object fragment) { return false; }
    private static Object cameraModel(Object fragment) { return null; }

    public static void bind(Object fragment, View root) {
        FRAGMENTS.put(root, new WeakReference<>(fragment));
    }

    static Object factory() {
        return FACTORY;
    }

    static Object updater(Object mode) {
        return "CAMERA".equals(((Enum<?>) mode).name()) ? GALLERY : DOWNLOAD;
    }

    private static Object fragmentOf(View view) {
        for (View current = view; current != null; ) {
            WeakReference<Object> fragment = FRAGMENTS.get(current);
            if (fragment != null) return fragment.get();
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    static final class Control extends FrameLayout {
        private final ImageButton button;
        private final Drawable downloadIcon = new DownloadIcon();
        private final Drawable downloadBackground;
        private final GradientDrawable galleryBackground = new GradientDrawable();
        private final ViewTreeObserver.OnGlobalLayoutListener onLayout = this::refreshVisibility;
        private final ViewTreeObserver.OnGlobalFocusChangeListener onFocus =
                (previous, current) -> refreshVisibility();
        private boolean gallery;

        Control(Context context) {
            super(context);
            button = new ImageButton(context);
            button.setScaleType(ImageButton.ScaleType.CENTER_INSIDE);
            button.setOnClickListener(view -> click());
            button.setOnLongClickListener(view -> gallery && CameraGallery.discardPick(this));
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            downloadBackground = new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), null, mask);
            // Leave room for Instagram's camera and archive actions at the end of the same box.
            setPaddingRelative(0, 0, Dim.dp(TOOLBAR_END_SPACE_DP), 0);
            galleryBackground.setShape(GradientDrawable.OVAL);
            galleryBackground.setColor(0xCC202124);
            addView(button, new LayoutParams(Dim.dp(44), Dim.dp(44), Gravity.CENTER_VERTICAL | Gravity.START));
            button.setVisibility(INVISIBLE);
        }

        private Unit update(boolean showGallery) {
            if (gallery && !showGallery) CameraGallery.leave(this);
            gallery = showGallery;
            if (gallery) {
                showSelection(CameraGallery.selection(this));
            } else {
                button.setPadding(0, 0, 0, 0);
                button.setBackground(downloadBackground);
                button.setClipToOutline(false);
                button.setScaleType(ImageButton.ScaleType.CENTER);
                button.clearColorFilter();
                button.setImageDrawable(downloadIcon);
                button.setContentDescription(L10n.t(getContext(), "Download this Instant"));
            }
            refreshVisibility();
            return Unit.INSTANCE;
        }

        void showSelection(GalleryPicker.Selection selection) {
            if (!gallery) return;
            int pad = selection == null ? Dim.dp(10) : 0;
            button.setPadding(pad, pad, pad, pad);
            button.setBackground(galleryBackground);
            button.setClipToOutline(true);
            if (selection == null) {
                button.setScaleType(ImageButton.ScaleType.CENTER_INSIDE);
                button.setImageResource(android.R.drawable.ic_menu_gallery);
                button.setColorFilter(Color.WHITE);
                button.setContentDescription(L10n.t(getContext(), "Choose an Instant from the gallery"));
            } else {
                button.setScaleType(ImageButton.ScaleType.CENTER_CROP);
                button.clearColorFilter();
                button.setImageBitmap(selection.preview);
                button.setContentDescription(L10n.t(getContext(), selection.file == null
                        ? "Photo selected. Tap the shutter to post."
                        : "Video selected. Hold the shutter to post."));
            }
        }

        private void click() {
            if (!canShow(getRootWindowInsets())) return;
            Object fragment = fragmentOf(this);
            if (fragment == null) return;
            if (gallery) CameraGallery.open(this, cameraModel(fragment));
            else Viewer.download(getContext(), viewerModel(fragment));
        }

        private boolean canShow(WindowInsets insets) {
            if (!isAttachedToWindow() || !hasWindowFocus() || !Utils.settingsReady()) return false;
            if (gallery ? !CameraGallery.available() || !Settings.CAMERA_GALLERY.get()
                        : !Viewer.available() || !Settings.SHOW_VIEWER_BUTTON.get()) return false;
            Object fragment = fragmentOf(this);
            if (fragment == null || !resumed(fragment)) return false;
            View focus = getRootView().findFocus();
            if (focus instanceof EditText && focus.isShown()) return false;
            if (insets == null) return true;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                return !insets.isVisible(WindowInsets.Type.ime());
            }
            return legacyKeyboardClosed(insets);
        }

        @SuppressWarnings("deprecation")
        private boolean legacyKeyboardClosed(WindowInsets insets) {
            Rect visible = new Rect();
            getWindowVisibleDisplayFrame(visible);
            return getRootView().getHeight() - visible.bottom <= insets.getStableInsetBottom() + Dim.dp(80);
        }

        private void refreshVisibility() {
            button.setVisibility(canShow(getRootWindowInsets()) ? VISIBLE : INVISIBLE);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            getViewTreeObserver().addOnGlobalLayoutListener(onLayout);
            getViewTreeObserver().addOnGlobalFocusChangeListener(onFocus);
            refreshVisibility();
        }

        @Override
        protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnGlobalLayoutListener(onLayout);
            getViewTreeObserver().removeOnGlobalFocusChangeListener(onFocus);
            if (gallery) CameraGallery.leave(this);
            super.onDetachedFromWindow();
        }

        @Override
        public void onWindowFocusChanged(boolean focused) {
            super.onWindowFocusChanged(focused);
            refreshVisibility();
        }

        @Override
        public WindowInsets onApplyWindowInsets(WindowInsets insets) {
            button.setVisibility(canShow(insets) ? VISIBLE : INVISIBLE);
            return super.onApplyWindowInsets(insets);
        }
    }

    /** White arrow and baseline with the same rounded strokes as the reference. */
    private static final class DownloadIcon extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        DownloadIcon() {
            paint.setColor(Color.WHITE);
            paint.setStrokeWidth(2.1f);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            int save = canvas.save();
            canvas.translate(bounds.left, bounds.top);
            canvas.scale(bounds.width() / 24f, bounds.height() / 24f);
            canvas.drawLine(12, 2.5f, 12, 15, paint);
            canvas.drawLine(7, 10, 12, 15, paint);
            canvas.drawLine(12, 15, 17, 10, paint);
            canvas.drawLine(3, 21.5f, 21, 21.5f, paint);
            canvas.restoreToCount(save);
        }

        @Override public int getIntrinsicWidth() { return Dim.dp(24); }
        @Override public int getIntrinsicHeight() { return Dim.dp(24); }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
