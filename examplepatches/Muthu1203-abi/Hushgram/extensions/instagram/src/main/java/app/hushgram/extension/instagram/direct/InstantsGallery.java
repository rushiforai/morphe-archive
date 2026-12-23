/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * The hooks, where the camera's square sits and the way a photo goes in follow Melo's Upload instants
 * from gallery by vippium. See NOTICE.
 * https://github.com/kuntal-devrat/Melo
 */
package app.hushgram.extension.instagram.direct;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ImageDecoder;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.io.IOException;

import app.hushgram.extension.instagram.settings.FamilyNames;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.L10n;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.diagnostics.HookStatus;
import app.hushgram.extension.shared.ui.Dim;

/**
 * Gallery photos in Instants: a gallery button on the Instants camera. The photo picked shows in the
 * camera's square, where a pinch and a drag frame it, and the next tap on the shutter sends it.
 *
 * <p>The shutter works as it always does. Instagram takes its photo, and as it hands the photo on to
 * be sent, the patch asks {@link #swap}, which answers the framed gallery photo instead. With nothing
 * picked, the switch off, or anything going wrong, the camera's own photo goes on untouched.
 *
 * <p>The patch says when an Instants camera is made and when it's done with. In between, a look every
 * {@link #LOOK_MS} finds the camera's view on screen and keeps the button where it belongs, since
 * Instagram slides the camera away for its archive and back without saying so.
 */
public final class InstantsGallery {
    /** How often the camera is looked for while one is open. */
    static final long LOOK_MS = 350;

    /** The view holding the camera, under Instagram's own name for it. */
    static final String CAMERA = "camera_container_view";

    /** Counted for each photo picked, and for each sent. Fixed text. */
    static final String PICKED = "photo picked";
    static final String SENT = "photo sent";

    private static final String FAMILY = FamilyNames.GALLERY_INSTANTS;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** A photo waiting for the shutter. */
    static final class Pick {
        final Bitmap photo;
        final InstantFrame frame;

        Pick(Bitmap photo) {
            this.photo = photo;
            this.frame = new InstantFrame(photo.getWidth(), photo.getHeight());
        }
    }

    // Guarded by the class.
    private static int cameras;
    /** Goes up each time a camera opens or the last closes, so a photo read for an earlier one is dropped. */
    private static int session;
    @Nullable private static Pick pick;

    // The main thread's.
    @Nullable private static Views views;

    private InstantsGallery() {
    }

    /** Whether the switch is on. Off until the settings are ready. Never throws. */
    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.GALLERY_INSTANTS.get();
        } catch (Throwable failure) {
            return false;
        }
    }

    // What the patch calls. None throws.

    /** An Instants camera is being made. */
    public static void opened() {
        try {
            HookStatus.invoked(FAMILY);
            synchronized (InstantsGallery.class) {
                cameras++;
                session++;
                pick = null;
            }
            MAIN.removeCallbacks(LOOK);
            MAIN.post(LOOK);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "camera opened", failure);
        }
    }

    /** An Instants camera is done with. */
    public static void closed() {
        try {
            synchronized (InstantsGallery.class) {
                cameras = Math.max(0, cameras - 1);
                // The next camera may open before the last one is let go.
                if (cameras > 0) return;
                session++;
                pick = null;
            }
            MAIN.removeCallbacks(LOOK);
            MAIN.post(InstantsGallery::takeOff);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "camera closed", failure);
        }
    }

    /** The photo Instagram goes on with: the one picked, as it was framed, else [taken], the camera's own. */
    @Nullable
    public static Bitmap swap(@Nullable Bitmap taken) {
        try {
            if (!on()) return taken;
            Pick sent;
            synchronized (InstantsGallery.class) {
                sent = pick;
                pick = null;
            }
            if (sent == null) return taken;
            MAIN.post(LOOK_ONCE);
            Bitmap photo;
            synchronized (sent) {
                photo = sent.frame.cut(sent.photo);
            }
            HookStatus.counted(FAMILY, SENT);
            return photo;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "photo swap", failure);
            return taken;
        }
    }

    // The photo picked.

    /** Reads the photo at [uri] off the main thread and puts it in the camera's square. */
    static void picked(Context context, Uri uri) {
        int asked;
        synchronized (InstantsGallery.class) {
            asked = session;
        }
        Utils.runOnBackgroundThread(() -> {
            Bitmap photo;
            try {
                photo = read(context, uri);
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "photo read", failure);
                notOpened();
                return;
            }
            if (offer(photo, asked)) MAIN.post(LOOK_ONCE);
        });
    }

    /** Makes [photo] the one the shutter sends, unless the camera of [asked] is gone. */
    static boolean offer(Bitmap photo, int asked) {
        synchronized (InstantsGallery.class) {
            if (cameras == 0 || asked != session) return false;
            pick = new Pick(photo);
        }
        HookStatus.counted(FAMILY, PICKED);
        return true;
    }

    /** The photo the right way up, no longer than twice what's sent on its short side. */
    private static Bitmap read(Context context, Uri uri) throws IOException {
        return ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.getContentResolver(), uri), (decoder, info, source) -> {
            // In plain memory, so it can be drawn from while cutting the square.
            decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
            int width = info.getSize().getWidth();
            int height = info.getSize().getHeight();
            decoder.setTargetSampleSize(sample(width, height));
        });
    }

    /** How many times smaller a photo of [width] by [height] is read, so a pinch still has detail to show. */
    static int sample(int width, int height) {
        int sample = 1;
        while (Math.min(width, height) / (sample * 2) >= InstantFrame.MAX_SIDE || Math.max(width, height) / sample > 4096) sample *= 2;
        return sample;
    }

    /** Says the photo couldn't be opened. */
    static void notOpened() {
        Utils.showToastShort(L10n.t("Couldn't open the picture"));
    }

    private static void drop() {
        synchronized (InstantsGallery.class) {
            pick = null;
        }
        LOOK_ONCE.run();
    }

    // What shows over the camera. All on the main thread.

    private static final Runnable LOOK_ONCE = InstantsGallery::look;

    private static final Runnable LOOK = new Runnable() {
        @Override
        public void run() {
            look();
            synchronized (InstantsGallery.class) {
                if (cameras == 0) return;
            }
            MAIN.removeCallbacks(this);
            MAIN.postDelayed(this, LOOK_MS);
        }
    };

    /** Puts the button and the photo picked over the camera on screen, or takes them off when there's none. */
    static void look() {
        try {
            Pick waiting;
            boolean open;
            synchronized (InstantsGallery.class) {
                open = cameras > 0;
                waiting = pick;
            }
            Activity activity = Utils.getActivity();
            if (!open || !on() || activity == null || activity.isFinishing() || activity.isDestroyed()) {
                takeOff();
                return;
            }
            View content = activity.findViewById(android.R.id.content);
            ViewGroup camera = content instanceof FrameLayout ? camera(content) : null;
            if (camera == null) {
                takeOff();
                return;
            }
            if (views != null && (views.root != content || views.camera != camera)) takeOff();
            if (views == null) views = new Views(activity, (FrameLayout) content, camera);
            views.show(waiting);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "camera button", failure);
            takeOff();
        }
    }

    private static void takeOff() {
        Views gone = views;
        views = null;
        if (gone != null) gone.remove();
    }

    /** The camera's view under [root] when it's on screen, else null. */
    @Nullable
    private static ViewGroup camera(View root) {
        @SuppressLint("DiscouragedApi")
        int id = root.getResources().getIdentifier(CAMERA, "id", root.getContext().getPackageName());
        if (id == 0) {
            HookStatus.missingViewId(FAMILY, CAMERA);
            return null;
        }
        View first = root.findViewById(id);
        return first == null ? null : first instanceof ViewGroup && onScreen(first) ? (ViewGroup) first : shown(root, id);
    }

    /** Another screen under this one can hold a camera of its own, so the one that shows is looked for. */
    @Nullable
    private static ViewGroup shown(View under, int id) {
        if (!(under instanceof ViewGroup) || under.getVisibility() != View.VISIBLE) return null;
        ViewGroup group = (ViewGroup) under;
        if (group.getId() == id && onScreen(group)) return group;
        for (int at = group.getChildCount() - 1; at >= 0; at--) {
            ViewGroup found = shown(group.getChildAt(at), id);
            if (found != null) return found;
        }
        return null;
    }

    private static boolean onScreen(View view) {
        return view.isAttachedToWindow() && view.isShown() && view.getWidth() > 0 && view.getHeight() > 0
                && view.getGlobalVisibleRect(new Rect());
    }

    /**
     * Where Instagram draws the camera's square inside a camera view of [width] by [height]: its left,
     * its top and its side. Instagram draws it by these same parts of the view, with no view of its own.
     */
    static int[] square(int width, int height) {
        return new int[] {
                Math.round(width * 0.0389f), Math.round(height * 0.2125f),
                Math.round(Math.min(width * 0.9222f, height * 0.6917f)),
        };
    }

    /** What's put over one camera. */
    private static final class Views {
        final FrameLayout root;
        final ViewGroup camera;
        private final ImageButton gallery;
        /** The photo picked, under the camera's own rounded frame. */
        private final ImageView photo;
        /** Over the photo, for the pinch and the drag. */
        private final View fingers;
        private final ImageButton cancel;
        @Nullable private Pick shown;
        private int side = 1;

        Views(Activity activity, FrameLayout root, ViewGroup camera) {
            this.root = root;
            this.camera = camera;
            gallery = button(activity, true, L10n.t(activity, "Pick a photo from your gallery"), Color.TRANSPARENT,
                    view -> InstantsPicker.open(activity));
            cancel = button(activity, false, L10n.t(activity, "Cancel"), 0xFF1E1F22, view -> drop());
            photo = new ImageView(activity);
            photo.setBackgroundColor(Color.BLACK);
            photo.setScaleType(ImageView.ScaleType.MATRIX);
            photo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            fingers = new View(activity);
            frameBy(fingers);
        }

        private static ImageButton button(Context context, boolean picture, String label, int color, View.OnClickListener tap) {
            ImageButton button = new ImageButton(context);
            button.setImageDrawable(new Mark(picture));
            button.setPadding(Dim.dp(12), Dim.dp(12), Dim.dp(12), Dim.dp(12));
            GradientDrawable disc = new GradientDrawable();
            disc.setShape(GradientDrawable.OVAL);
            disc.setColor(color);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x4DFFFFFF), disc, mask));
            button.setContentDescription(label);
            button.setOnClickListener(tap);
            return button;
        }

        void show(@Nullable Pick waiting) {
            int[] at = new int[2];
            int[] origin = new int[2];
            camera.getLocationInWindow(at);
            root.getLocationInWindow(origin);
            int left = at[0] - origin[0];
            int top = at[1] - origin[1];
            int[] square = square(camera.getWidth(), camera.getHeight());
            int button = Dim.dp(48);
            // In the header above the camera, left of Instagram's own button at its end.
            put(gallery, left + camera.getWidth() - 2 * button - Dim.dp(12), Math.max(0, top - button - Dim.dp(4)), button, button);

            if (waiting == null || square[2] <= 0) {
                shown = null;
                detach(photo);
                detach(fingers);
                detach(cancel);
                return;
            }
            side = square[2];
            if (shown != waiting) photo.setImageBitmap(waiting.photo);
            shown = waiting;
            int place = overCamera();
            if (place >= 0) {
                // Over the camera's picture and under the frame Instagram draws around its square.
                if (photo.getParent() != camera) {
                    detach(photo);
                    camera.addView(photo, place, new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                }
                draw(square[0], square[1]);
            } else {
                put(photo, left + square[0], top + square[1], side, side);
                draw(0, 0);
            }
            put(fingers, left + square[0], top + square[1], side, side);
            int bottom = top + square[1] + side;
            int shutter = root.getHeight() - Dim.dp(212);
            int middle = bottom + Math.max(Dim.dp(6), (shutter - bottom - button) / 2);
            put(cancel, (root.getWidth() - button) / 2, Math.min(middle, root.getHeight() - button), button, button);
        }

        /** The place just over the camera's picture and its focus ring, or -1 when they aren't there by name. */
        private int overCamera() {
            int place = -1;
            for (int at = 0; at < camera.getChildCount(); at++) {
                int id = camera.getChildAt(at).getId();
                if (id == View.NO_ID) continue;
                try {
                    String name = camera.getResources().getResourceEntryName(id);
                    if ("camera_view".equals(name) || "focus_view".equals(name)) place = at + 1;
                } catch (Resources.NotFoundException unnamed) {
                    // One made in code has no name.
                }
            }
            return place;
        }

        /** Draws the photo so the part framed fills the square at [left], [top] of its view. */
        private void draw(int left, int top) {
            if (shown == null) return;
            InstantFrame frame = shown.frame;
            Matrix matrix = new Matrix();
            float scale;
            synchronized (shown) {
                scale = side / frame.side();
                matrix.setTranslate(-frame.left(), -frame.top());
            }
            matrix.postScale(scale, scale);
            matrix.postTranslate(left, top);
            photo.setImageMatrix(matrix);
        }

        private void redraw() {
            int[] square = square(camera.getWidth(), camera.getHeight());
            if (photo.getParent() == camera) draw(square[0], square[1]);
            else draw(0, 0);
        }

        /** Two fingers zoom, one drags, two taps put it back in the middle. */
        @SuppressLint("ClickableViewAccessibility") // The shutter sends it as it is, with no gesture needed.
        private void frameBy(View area) {
            GestureDetector drag = new GestureDetector(area.getContext(), new GestureDetector.SimpleOnGestureListener() {
                @Override public boolean onDown(MotionEvent event) {
                    return true;
                }

                @Override public boolean onScroll(MotionEvent from, MotionEvent to, float x, float y) {
                    frame(frame -> frame.drag(-x / side, -y / side));
                    return true;
                }

                @Override public boolean onDoubleTap(MotionEvent event) {
                    frame(InstantFrame::reset);
                    return true;
                }
            });
            drag.setIsLongpressEnabled(false);
            ScaleGestureDetector pinch = new ScaleGestureDetector(area.getContext(), new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override public boolean onScale(ScaleGestureDetector fingers) {
                    float factor = fingers.getScaleFactor();
                    float x = fingers.getFocusX() / side;
                    float y = fingers.getFocusY() / side;
                    frame(frame -> frame.pinch(factor, x, y));
                    return true;
                }
            });
            pinch.setQuickScaleEnabled(false);
            area.setOnTouchListener((view, event) -> {
                // Instagram's own swipe between its screens would take the drag.
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN && view.getParent() != null) {
                    view.getParent().requestDisallowInterceptTouchEvent(true);
                }
                pinch.onTouchEvent(event);
                drag.onTouchEvent(event);
                return true;
            });
        }

        private void frame(java.util.function.Consumer<InstantFrame> change) {
            Pick framed = shown;
            if (framed == null) return;
            synchronized (framed) {
                change.accept(framed.frame);
            }
            redraw();
        }

        /** Puts [view] over the screen at [left], [top], only touching it when something changed. */
        private void put(View view, int left, int top, int width, int height) {
            FrameLayout.LayoutParams now = view.getParent() == root ? (FrameLayout.LayoutParams) view.getLayoutParams() : null;
            if (now != null && now.leftMargin == left && now.topMargin == top && now.width == width && now.height == height) return;
            FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(width, height, Gravity.TOP | Gravity.LEFT);
            place.leftMargin = left;
            place.topMargin = top;
            if (now != null) {
                view.setLayoutParams(place);
                return;
            }
            detach(view);
            root.addView(view, place);
        }

        void remove() {
            detach(gallery);
            detach(photo);
            detach(fingers);
            detach(cancel);
            photo.setImageDrawable(null);
        }

        private static void detach(View view) {
            if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
        }
    }

    /** The two buttons' marks, drawn so nothing is added to the app's resources: a picture, or an X. */
    private static final class Mark extends Drawable {
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean picture;

        Mark(boolean picture) {
            this.picture = picture;
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeCap(Paint.Cap.ROUND);
            line.setStrokeJoin(Paint.Join.ROUND);
            line.setColor(Color.WHITE);
        }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            canvas.save();
            canvas.translate(bounds.left, bounds.top);
            canvas.scale(bounds.width() / 24f, bounds.height() / 24f);
            line.setStrokeWidth(2f);
            if (picture) {
                canvas.drawRoundRect(3f, 3f, 21f, 21f, 4.5f, 4.5f, line);
                canvas.drawCircle(8.5f, 8.5f, 1.6f, line);
                Path hills = new Path();
                hills.moveTo(4f, 18f);
                hills.lineTo(9f, 13.5f);
                hills.lineTo(12f, 16f);
                hills.lineTo(16f, 11.5f);
                hills.lineTo(20.5f, 16f);
                canvas.drawPath(hills, line);
            } else {
                canvas.drawLine(5f, 5f, 19f, 19f, line);
                canvas.drawLine(19f, 5f, 5f, 19f, line);
            }
            canvas.restore();
        }

        @Override public int getIntrinsicWidth() {
            return Dim.dp(24);
        }

        @Override public int getIntrinsicHeight() {
            return Dim.dp(24);
        }

        @Override public void setAlpha(int alpha) {
            line.setAlpha(alpha);
        }

        @Override public void setColorFilter(@Nullable ColorFilter filter) {
            line.setColorFilter(filter);
        }

        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static synchronized int sessionForTests() {
        return session;
    }

    @Nullable
    static synchronized Pick pickForTests() {
        return pick;
    }

    /** Back to how a fresh start finds it. */
    static void resetForTests() {
        MAIN.removeCallbacksAndMessages(null);
        synchronized (InstantsGallery.class) {
            cameras = 0;
            session = 0;
            pick = null;
        }
        takeOff();
    }
}
