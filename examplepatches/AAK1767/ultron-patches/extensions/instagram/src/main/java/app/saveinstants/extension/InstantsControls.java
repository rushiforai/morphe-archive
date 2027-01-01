/*
 * Copyright 2026 Save Instants contributors
 */
package app.saveinstants.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ProgressBar;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;

/** Supplies a single action to the Instants toolbar's Compose row. */
public final class InstantsControls {
    private static final int DOWNLOAD_ENABLED = 1;
    private static final int GALLERY_ENABLED = 2;
    private static final int ACTION_SIZE_DP = 48;
    private static final int ICON_SIZE_DP = 24;
    private static final WeakHashMap<View, WeakReference<Object>> FRAGMENTS = new WeakHashMap<>();
    private static final Function1<Context, View> FACTORY = Control::new;
    private static final Function1<Control, Unit> DOWNLOAD = control -> control.update(false);
    private static final Function1<Control, Unit> GALLERY = control -> control.update(true);
    private static Object visibilityState;

    private InstantsControls() {}

    // The patch connects these to the host toolbar, snapshot state and fragment models.
    public static void compose(Object composer, Object mode) {}
    private static Object newVisibilityState(int value) { return null; }
    private static int readVisibilityState(Object state) { return 0; }
    private static void writeVisibilityState(Object state, int value) {}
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

    static boolean visible(Object mode) {
        if (!(mode instanceof Enum<?>) || !Utils.settingsReady()) return false;
        if (visibilityState == null) visibilityState = newVisibilityState(enabledActions());
        int actions = readVisibilityState(visibilityState);
        switch (((Enum<?>) mode).name()) {
            case "CAMERA":
                return (actions & GALLERY_ENABLED) != 0;
            case "CONSUMPTION":
                return (actions & DOWNLOAD_ENABLED) != 0;
            default:
                return false;
        }
    }

    static void settingsChanged() {
        if (visibilityState != null) writeVisibilityState(visibilityState, enabledActions());
    }

    private static int enabledActions() {
        int download = Viewer.available() && Settings.SHOW_VIEWER_BUTTON.get() ? DOWNLOAD_ENABLED : 0;
        int gallery = CameraGallery.available() && Settings.CAMERA_GALLERY.get() ? GALLERY_ENABLED : 0;
        return download | gallery;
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
        private final ProgressBar progress;
        private final Drawable downloadIcon;
        private final Drawable galleryIcon;
        private final ViewTreeObserver.OnGlobalLayoutListener onLayout = this::refreshVisibility;
        private GalleryPicker.Selection shownSelection;
        private boolean loading;
        private boolean gallery;

        Control(Context context) {
            super(context);
            downloadIcon = toolbarIcon("instagram_download_pano_outline_24", SettingsIcons.DOWNLOADS);
            galleryIcon = toolbarIcon("instagram_camera_gallery_pano_outline_24_swappable", SettingsIcons.FEED);
            int size = dp(ACTION_SIZE_DP);
            button = new ImageButton(context);
            button.setScaleType(ImageButton.ScaleType.FIT_CENTER);
            button.setFocusable(true);
            button.setOnClickListener(view -> click());
            button.setOnLongClickListener(view -> gallery && activeFragment() != null && CameraGallery.discardPick(this));
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), null, mask));
            addView(button, new LayoutParams(size, size, Gravity.CENTER));
            progress = new ProgressBar(context, null, android.R.attr.progressBarStyleSmall);
            progress.setIndeterminateTintList(ColorStateList.valueOf(Color.WHITE));
            progress.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            progress.setVisibility(GONE);
            addView(progress, new LayoutParams(dp(20), dp(20), Gravity.CENTER));
            render();
        }

        private Drawable toolbarIcon(String name, String fallback) {
            int id = getResources().getIdentifier(name, "drawable", getContext().getPackageName());
            Drawable icon = id == 0 ? SettingsIcons.icon(getContext(), fallback, Color.WHITE)
                    : getContext().getDrawable(id).mutate();
            icon.setTint(Color.WHITE);
            return icon;
        }

        private int dp(int value) {
            return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                    value, getResources().getDisplayMetrics()));
        }

        private Unit update(boolean showGallery) {
            if (gallery != showGallery) {
                if (gallery) CameraGallery.detach(this);
                gallery = showGallery;
                shownSelection = null;
                loading = false;
                render();
            }
            attachGallery();
            refreshVisibility();
            return Unit.INSTANCE;
        }

        private void attachGallery() {
            if (!gallery || !isAttachedToWindow()) return;
            Object fragment = fragmentOf(this);
            if (fragment != null) CameraGallery.attach(this, cameraModel(fragment));
        }

        void showSelection(GalleryPicker.Selection selection, boolean preparing) {
            if (!gallery || (shownSelection == selection && loading == preparing)) return;
            shownSelection = selection;
            loading = preparing;
            render();
        }

        private void render() {
            boolean hasSelection = gallery && shownSelection != null;
            int iconSize = hasSelection ? 28 : ICON_SIZE_DP;
            int padding = (dp(ACTION_SIZE_DP) - dp(iconSize)) / 2;
            button.setPadding(padding, padding, padding, padding);
            progress.setVisibility(loading ? VISIBLE : GONE);
            button.setEnabled(!loading);
            button.setLongClickable(hasSelection && !loading);
            button.setSelected(hasSelection);
            Drawable icon = gallery ? galleryIcon : downloadIcon;
            if (hasSelection) icon = new PreviewIcon(shownSelection.preview);
            button.setImageDrawable(loading ? null : icon);
            String action = L10n.t(getContext(), gallery ? "Choose an Instant from the gallery" : "Download this Instant");
            String status = null;
            if (loading) {
                status = L10n.t(getContext(), "Preparing media");
            } else if (hasSelection) {
                status = L10n.t(getContext(), shownSelection.file == null
                        ? "Photo selected. Tap the shutter to post." : "Video selected. Hold the shutter to post.");
            }
            button.setTooltipText(action);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                button.setContentDescription(action);
                button.setStateDescription(status);
            } else {
                button.setContentDescription(status == null ? action : status);
            }
        }

        private Object activeFragment() {
            if (!isAttachedToWindow() || !hasWindowFocus() || !Utils.settingsReady()) return null;
            Object fragment = fragmentOf(this);
            return fragment != null && resumed(fragment) ? fragment : null;
        }

        private void click() {
            Object fragment = activeFragment();
            if (fragment == null) return;
            if (gallery) {
                Object model = cameraModel(fragment);
                if (model == null) Utils.showToastShort(L10n.t("The Instants camera is still starting"));
                else CameraGallery.open(this, model);
            } else if (Settings.SHOW_VIEWER_BUTTON.get() && !keyboardVisible(getRootWindowInsets())) {
                Viewer.download(getContext(), viewerModel(fragment));
            }
        }

        @SuppressWarnings("deprecation")
        private boolean keyboardVisible(WindowInsets insets) {
            if (insets == null) return false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                return insets.isVisible(WindowInsets.Type.ime());
            }
            Rect visible = new Rect();
            getWindowVisibleDisplayFrame(visible);
            View root = getRootView();
            int[] position = new int[2];
            root.getLocationOnScreen(position);
            return position[1] + root.getHeight() - visible.bottom > insets.getStableInsetBottom() + dp(80);
        }

        private void refreshVisibility() {
            refreshVisibility(getRootWindowInsets());
        }

        private void refreshVisibility(WindowInsets insets) {
            int visibility = !gallery && keyboardVisible(insets) ? INVISIBLE : VISIBLE;
            if (button.getVisibility() != visibility) button.setVisibility(visibility);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            getViewTreeObserver().addOnGlobalLayoutListener(onLayout);
            attachGallery();
            refreshVisibility();
        }

        @Override
        protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnGlobalLayoutListener(onLayout);
            if (gallery) CameraGallery.detach(this);
            super.onDetachedFromWindow();
        }

        @Override
        public void onWindowFocusChanged(boolean focused) {
            super.onWindowFocusChanged(focused);
            if (focused) attachGallery();
        }

        @Override
        public WindowInsets onApplyWindowInsets(WindowInsets insets) {
            refreshVisibility(insets);
            return super.onApplyWindowInsets(insets);
        }

        private final class PreviewIcon extends Drawable {
            private final Bitmap bitmap;
            private final BitmapShader shader;
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

            PreviewIcon(Bitmap bitmap) {
                this.bitmap = bitmap;
                shader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            }

            @Override protected void onBoundsChange(Rect bounds) {
                float scale = Math.max((float) bounds.width() / bitmap.getWidth(),
                        (float) bounds.height() / bitmap.getHeight());
                Matrix matrix = new Matrix();
                matrix.setScale(scale, scale);
                matrix.postTranslate(bounds.exactCenterX() - bitmap.getWidth() * scale / 2,
                        bounds.exactCenterY() - bitmap.getHeight() * scale / 2);
                shader.setLocalMatrix(matrix);
            }

            @Override public void draw(Canvas canvas) {
                Rect bounds = getBounds();
                float stroke = dp(1);
                float radius = (Math.min(bounds.width(), bounds.height()) - stroke) / 2;
                paint.setStyle(Paint.Style.FILL);
                paint.setShader(shader);
                canvas.drawCircle(bounds.exactCenterX(), bounds.exactCenterY(), radius, paint);
                paint.setShader(null);
                paint.setColor(Color.WHITE);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(stroke);
                canvas.drawCircle(bounds.exactCenterX(), bounds.exactCenterY(), radius, paint);
            }

            @Override public int getIntrinsicWidth() { return dp(28); }
            @Override public int getIntrinsicHeight() { return dp(28); }
            @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
            @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        }
    }
}
