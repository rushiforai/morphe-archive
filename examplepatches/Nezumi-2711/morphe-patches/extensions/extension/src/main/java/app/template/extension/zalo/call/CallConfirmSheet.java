package app.template.extension.zalo.call;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.animation.ValueAnimator;
import android.content.Context;
import android.provider.Settings;
import android.view.animation.LinearInterpolator;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The bottom sheet of "Confirm before calling": avatar, name, call kind, a full-width accent "Call" button and
 * a "Cancel" text button. Themed like other Nezumi surfaces (dark mode, Custom accent color). Back, tap outside
 * and swipe down all cancel. The pure text helpers are unit tested.
 */
final class CallConfirmSheet {
    private CallConfirmSheet() { }

    private static final String TAG = "CallConfirmSheet";
    private static final Patch PATCH = Patch.CONFIRM_BEFORE_CALLING;
    private static final int AVATAR_DP = 72;

    /** What the sheet shows. */
    static final class Spec {
        String name;
        String avatarUrl;
        boolean vi;
        boolean group;
        boolean video;
        /** Group size, 0 when unknown. */
        int members;
    }

    // ---- Pure helpers (unit tested) ----

    static String displayName(boolean vi, String name) {
        String shown = name == null ? "" : name.trim();
        return shown.isEmpty() ? (vi ? "Cuộc gọi" : "Call") : shown;
    }

    static String subtitle(boolean vi, boolean group, boolean video, int members) {
        if (group) {
            String base = vi ? "Cuộc gọi nhóm" : "Group call";
            if (members <= 0) return base;
            return base + " · " + members + (vi ? " thành viên" : " members");
        }
        if (video) return vi ? "Cuộc gọi video" : "Video call";
        return vi ? "Cuộc gọi thoại" : "Voice call";
    }

    /** Small caption above the avatar. */
    static String caption(boolean vi) {
        return vi ? "XÁC NHẬN CUỘC GỌI" : "CONFIRM CALL";
    }

    /** Reassurance shown in the hint box. */
    static String hint(boolean vi) {
        return vi ? "Người nhận sẽ thấy cuộc gọi dù bạn tắt ngay"
            : "They will see the call even if you hang up right away";
    }

    /** {@code color} with its alpha replaced by {@code percent} (0..100) of full opacity. */
    static int withAlphaPercent(int color, int percent) {
        int clamped = Math.max(0, Math.min(100, percent));
        return (color & 0x00FFFFFF) | (Math.round(clamped * 2.55f) << 24);
    }

    /** Icon name that matches the call type (badge on the avatar, Call button). */
    static String kindIconName(boolean group, boolean video) {
        return group ? "group" : video ? "video" : "call";
    }

    /**
     * Initials of a name: the first character of the first word and, for several words, of the last word
     * (Vietnamese given name). Works on whole code points, so an emoji is never cut in half. Empty for a blank name.
     */
    static String initials(String name) {
        if (name == null) return "";
        String[] words = name.trim().split("\\s+");
        if (words.length == 0 || words[0].isEmpty()) return "";
        String first = firstCodePoint(words[0]);
        if (words.length == 1) return first;
        return first + firstCodePoint(words[words.length - 1]);
    }

    private static String firstCodePoint(String word) {
        int point = word.codePointAt(0);
        return new String(Character.toChars(point)).toUpperCase(Locale.ROOT);
    }

    /** Power-of-two subsample factor that keeps the decoded image at least {@code target} px on both sides. */
    static int sampleSize(int width, int height, int target) {
        int sample = 1;
        if (width <= 0 || height <= 0 || target <= 0) return sample;
        while (width / (sample * 2) >= target && height / (sample * 2) >= target) sample *= 2;
        return sample;
    }

    // ---- Sheet ----

    /** Shows the sheet on {@code activity} (main thread). {@code onCall} runs on "Call"; {@code onClosed} on every close. */
    static Dialog show(Activity activity, Spec spec, Runnable onCall, Runnable onClosed) {
        boolean dark = ZaloUi.isDarkMode(activity);
        int accent = ZaloUi.accentColor(dark);
        int onAccent = ZaloUi.onAccentColor(dark);
        int secondary = ZaloUi.secondaryText(dark);
        int radius = ZaloUi.px(activity, 20);
        int basePadding = ZaloUi.px(activity, 16);
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        boolean[] decided = { false };

        SheetLayout root = new SheetLayout(activity, () -> dialog.cancel());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        int surface = ZaloUi.dialogColor(activity, dark);
        root.setBackground(new HeaderBackground(surface, withAlphaPercent(accent, dark ? 18 : 11), radius));
        int side = ZaloUi.px(activity, 20);
        root.setPadding(side, ZaloUi.px(activity, 10), side, basePadding);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(side, ZaloUi.px(activity, 10), side, basePadding + insets.getSystemWindowInsetBottom());
            return insets;
        });

        View handle = new View(activity);
        GradientDrawable bar = new GradientDrawable();
        bar.setColor(ZaloUi.divider(activity, dark));
        bar.setCornerRadius(ZaloUi.px(activity, 2));
        handle.setBackground(bar);
        root.addView(handle, new LinearLayout.LayoutParams(ZaloUi.px(activity, 36), ZaloUi.px(activity, 4)));

        TextView caption = ZaloUi.text(activity, caption(spec.vi), dark);
        caption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        caption.setLetterSpacing(0.08f);
        caption.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        caption.setTextColor(dark ? secondary : accent);
        caption.setSingleLine(true);
        caption.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams captionParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        captionParams.topMargin = ZaloUi.px(activity, 16);
        root.addView(caption, captionParams);

        String name = displayName(spec.vi, spec.name);
        String letters = initials(spec.name);
        int avatarPx = ZaloUi.px(activity, AVATAR_DP);
        FrameLayout avatar = new FrameLayout(activity);
        avatar.setClipChildren(false);
        avatar.setClipToPadding(false);
        RippleView ripple = new RippleView(activity, accent, avatarPx / 2f, !animationsOff(activity));
        int rippleSize = Math.round(avatarPx * 1.7f);
        avatar.addView(ripple, new FrameLayout.LayoutParams(rippleSize, rippleSize, Gravity.CENTER));
        FrameLayout disc0 = new FrameLayout(activity);
        GradientDrawable disc = new GradientDrawable();
        disc.setShape(GradientDrawable.OVAL);
        disc.setColor((accent & 0x00FFFFFF) | 0x26000000);
        disc0.setBackground(disc);
        avatar.addView(disc0, new FrameLayout.LayoutParams(avatarPx, avatarPx));
        if (letters.isEmpty()) {
            Drawable icon = ZaloUi.icon(activity, kindIconName(spec.group, false), dark);
            if (icon != null) {
                ImageView glyph = new ImageView(activity);
                glyph.setImageDrawable(icon);
                int pad = ZaloUi.px(activity, 20);
                glyph.setPadding(pad, pad, pad, pad);
                disc0.addView(glyph, new FrameLayout.LayoutParams(avatarPx, avatarPx));
            }
        } else {
            TextView initialsView = ZaloUi.text(activity, letters, dark);
            initialsView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
            initialsView.setTextColor(accent);
            initialsView.setTypeface(Typeface.create(initialsView.getTypeface(), Typeface.BOLD));
            initialsView.setGravity(Gravity.CENTER);
            disc0.addView(initialsView, new FrameLayout.LayoutParams(avatarPx, avatarPx));
        }
        ImageView photo = new ImageView(activity);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        avatar.addView(photo, new FrameLayout.LayoutParams(avatarPx, avatarPx));
        View ring = new View(activity);
        GradientDrawable ringShape = new GradientDrawable();
        ringShape.setShape(GradientDrawable.OVAL);
        ringShape.setStroke(ZaloUi.px(activity, 2), accent);
        ring.setBackground(ringShape);
        avatar.addView(ring, new FrameLayout.LayoutParams(avatarPx, avatarPx));
        Drawable badgeIcon = ZaloUi.icon(activity, kindIconName(spec.group, spec.video), dark);
        if (badgeIcon != null) {
            badgeIcon.setTint(onAccent);
            FrameLayout badge = new FrameLayout(activity);
            GradientDrawable badgeShape = new GradientDrawable();
            badgeShape.setShape(GradientDrawable.OVAL);
            badgeShape.setColor(accent);
            badgeShape.setStroke(ZaloUi.px(activity, 2), surface);
            badge.setBackground(badgeShape);
            ImageView badgeGlyph = new ImageView(activity);
            badgeGlyph.setImageDrawable(badgeIcon);
            int inset = ZaloUi.px(activity, 4);
            badgeGlyph.setPadding(inset, inset, inset, inset);
            badge.addView(badgeGlyph, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            FrameLayout.LayoutParams badgeParams = new FrameLayout.LayoutParams(
                ZaloUi.px(activity, 24), ZaloUi.px(activity, 24), Gravity.BOTTOM | Gravity.END);
            badgeParams.rightMargin = -ZaloUi.px(activity, 4);
            badgeParams.bottomMargin = -ZaloUi.px(activity, 2);
            avatar.addView(badge, badgeParams);
        }
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(avatarPx, avatarPx);
        avatarParams.topMargin = ZaloUi.px(activity, 24);
        root.addView(avatar, avatarParams);

        TextView title = ZaloUi.text(activity, name, dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
        title.setTextColor(ZaloUi.primaryText(activity, dark));
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = ZaloUi.px(activity, 16);
        root.addView(title, titleParams);

        LinearLayout meta = new LinearLayout(activity);
        meta.setOrientation(LinearLayout.HORIZONTAL);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        Drawable kindIcon = ZaloUi.icon(activity, spec.group ? "group" : spec.video ? "video" : "call", dark);
        if (kindIcon != null) {
            ImageView kind = new ImageView(activity);
            kind.setImageDrawable(kindIcon);
            LinearLayout.LayoutParams kindParams = new LinearLayout.LayoutParams(
                ZaloUi.px(activity, 16), ZaloUi.px(activity, 16));
            kindParams.rightMargin = ZaloUi.px(activity, 6);
            meta.addView(kind, kindParams);
        }
        TextView kindText = ZaloUi.text(activity, subtitle(spec.vi, spec.group, spec.video, spec.members), dark);
        kindText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        kindText.setTextColor(secondary);
        kindText.setSingleLine(true);
        meta.addView(kindText);
        LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        metaParams.topMargin = ZaloUi.px(activity, 4);
        root.addView(meta, metaParams);

        LinearLayout hintBox = new LinearLayout(activity);
        hintBox.setOrientation(LinearLayout.HORIZONTAL);
        hintBox.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable hintShape = new GradientDrawable();
        hintShape.setColor(dark ? ZaloUi.section(activity, true) : withAlphaPercent(accent, 8));
        hintShape.setCornerRadius(ZaloUi.px(activity, 12));
        hintBox.setBackground(hintShape);
        hintBox.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 12), ZaloUi.px(activity, 12),
            ZaloUi.px(activity, 12));
        Drawable infoIcon = ZaloUi.icon(activity, "info_circle", dark);
        if (infoIcon != null) {
            infoIcon.setTint(secondary);
            ImageView info = new ImageView(activity);
            info.setImageDrawable(infoIcon);
            LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                ZaloUi.px(activity, 20), ZaloUi.px(activity, 20));
            infoParams.rightMargin = ZaloUi.px(activity, 8);
            hintBox.addView(info, infoParams);
        }
        TextView hintText = ZaloUi.text(activity, hint(spec.vi), dark);
        hintText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        hintText.setTextColor(secondary);
        hintBox.addView(hintText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = ZaloUi.px(activity, 16);
        root.addView(hintBox, hintParams);

        LinearLayout call = new LinearLayout(activity);
        call.setOrientation(LinearLayout.HORIZONTAL);
        call.setGravity(Gravity.CENTER);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(accent);
        pill.setCornerRadius(ZaloUi.px(activity, 25));
        call.setBackground(pill);
        call.setClickable(true);
        Drawable callIcon = ZaloUi.icon(activity, spec.video && !spec.group ? "video" : "call", dark);
        if (callIcon != null) {
            callIcon.setTint(onAccent);
            ImageView glyph = new ImageView(activity);
            glyph.setImageDrawable(callIcon);
            LinearLayout.LayoutParams glyphParams = new LinearLayout.LayoutParams(
                ZaloUi.px(activity, 20), ZaloUi.px(activity, 20));
            glyphParams.rightMargin = ZaloUi.px(activity, 8);
            call.addView(glyph, glyphParams);
        }
        TextView callText = ZaloUi.text(activity, spec.vi ? "Gọi" : "Call", dark);
        callText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        callText.setTypeface(Typeface.create(callText.getTypeface(), Typeface.BOLD));
        callText.setTextColor(onAccent);
        call.addView(callText);
        LinearLayout.LayoutParams callParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(activity, 50));
        callParams.topMargin = ZaloUi.px(activity, 16);
        root.addView(call, callParams);

        TextView cancel = ZaloUi.text(activity, spec.vi ? "Hủy" : "Cancel", dark);
        cancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        cancel.setTextColor(secondary);
        cancel.setGravity(Gravity.CENTER);
        cancel.setClickable(true);
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(activity, 46));
        cancelParams.topMargin = ZaloUi.px(activity, 8);
        root.addView(cancel, cancelParams);

        call.setOnClickListener(view -> {
            if (decided[0]) return;
            decided[0] = true;
            dialog.dismiss();
            onCall.run();
        });
        cancel.setOnClickListener(view -> dialog.cancel());
        dialog.setOnDismissListener(shown -> {
            decided[0] = true;
            ripple.stop();
            onClosed.run();
        });
        dialog.setCanceledOnTouchOutside(true);
        dialog.setContentView(root);

        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setGravity(Gravity.BOTTOM);
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(0.5f);
        window.setWindowAnimations(0);
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View view, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                view.removeOnLayoutChangeListener(this);
                view.setTranslationY(b - t);
                view.animate().translationY(0).setDuration(240).setInterpolator(new DecelerateInterpolator()).start();
            }
        });
        dialog.show();

        if (spec.avatarUrl != null && !spec.avatarUrl.trim().isEmpty()) {
            AvatarLoader.load(spec.avatarUrl.trim(), avatarPx, bitmap -> {
                if (dialog.isShowing()) photo.setImageBitmap(bitmap);
            });
        }
        return dialog;
    }

    /** True when the user turned animations off (animator duration scale 0): rings are drawn static. */
    private static boolean animationsOff(Context context) {
        try {
            return Settings.Global.getFloat(context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        } catch (RuntimeException failure) {
            return false;
        }
    }

    /** Sheet background: rounded surface with a light accent gradient over the top 45%. No allocations on draw. */
    private static final class HeaderBackground extends Drawable {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint tint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path shape = new Path();
        private final float[] radii;
        private final int top;
        private final int surface;
        private float bandBottom;

        HeaderBackground(int surface, int top, float radius) {
            this.surface = surface;
            this.top = top;
            this.radii = new float[] { radius, radius, radius, radius, 0, 0, 0, 0 };
            fill.setColor(surface);
        }

        @Override protected void onBoundsChange(android.graphics.Rect bounds) {
            shape.reset();
            shape.addRoundRect(new RectF(bounds), radii, Path.Direction.CW);
            bandBottom = bounds.top + bounds.height() * 0.45f;
            tint.setShader(new LinearGradient(0, bounds.top, 0, bandBottom, top,
                withAlphaPercent(top, 0), Shader.TileMode.CLAMP));
        }

        @Override public void draw(Canvas canvas) {
            canvas.drawPath(shape, fill);
            canvas.save();
            canvas.clipPath(shape);
            canvas.drawRect(getBounds().left, getBounds().top, getBounds().right, bandBottom, tint);
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Concentric accent rings that grow from the avatar to 1.6x and fade out, staggered, looping. */
    private static final class RippleView extends View {
        private static final int RINGS = 3;
        private static final long PERIOD_MS = 1800;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int color;
        private final float baseRadius;
        private final boolean animated;
        private ValueAnimator animator;
        private float progress = 0.15f;

        RippleView(Context context, int color, float baseRadius, boolean animated) {
            super(context);
            this.color = color;
            this.baseRadius = baseRadius;
            this.animated = animated;
            paint.setStyle(Paint.Style.FILL);
        }

        void start() {
            if (!animated || animator != null) return;
            animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(PERIOD_MS);
            animator.setInterpolator(new LinearInterpolator());
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.addUpdateListener(a -> {
                progress = (float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }

        void stop() {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            start();
        }

        @Override protected void onDetachedFromWindow() {
            stop();
            super.onDetachedFromWindow();
        }

        @Override protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            for (int i = 0; i < RINGS; i++) {
                float phase = (progress + i / (float) RINGS) % 1f;
                float radius = baseRadius * (1f + 0.6f * phase);
                paint.setColor(color);
                paint.setAlpha(Math.round(255f * 0.28f * (1f - phase)));
                canvas.drawCircle(cx, cy, radius, paint);
            }
        }
    }

    /** Vertical sheet that follows a downward drag and cancels once it is dragged far or flung. */
    private static final class SheetLayout extends LinearLayout {
        private final Runnable onSwipeDismiss;
        private final int slop;
        private float downY;
        private boolean dragging;
        private VelocityTracker velocity;

        SheetLayout(Activity activity, Runnable onSwipeDismiss) {
            super(activity);
            this.onSwipeDismiss = onSwipeDismiss;
            this.slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        }

        @Override public boolean onInterceptTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downY = event.getRawY();
                    dragging = false;
                    resetVelocity();
                    velocity = VelocityTracker.obtain();
                    velocity.addMovement(event);
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (velocity != null) velocity.addMovement(event);
                    if (!dragging && event.getRawY() - downY > slop) dragging = true;
                    break;
                case MotionEvent.ACTION_CANCEL:
                case MotionEvent.ACTION_UP:
                    resetVelocity();
                    break;
                default:
                    break;
            }
            return dragging;
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            if (velocity != null) velocity.addMovement(event);
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_MOVE:
                    setTranslationY(Math.max(0f, event.getRawY() - downY));
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    float fling = 0f;
                    if (velocity != null) {
                        velocity.computeCurrentVelocity(1000);
                        fling = velocity.getYVelocity();
                    }
                    resetVelocity();
                    boolean far = getTranslationY() > getHeight() / 3f || fling > 1500f;
                    dragging = false;
                    if (far && event.getActionMasked() == MotionEvent.ACTION_UP) {
                        onSwipeDismiss.run();
                    } else {
                        animate().translationY(0).setDuration(160).start();
                    }
                    return true;
                default:
                    return true;
            }
        }

        private void resetVelocity() {
            if (velocity != null) {
                velocity.recycle();
                velocity = null;
            }
        }
    }

    /** Fetches an avatar off the main thread, circle-crops it and caches it by URL. Failures are ignored. */
    static final class AvatarLoader {
        private AvatarLoader() { }

        interface Callback { void onLoaded(Bitmap bitmap); }

        private static final LruCache<String, Bitmap> CACHE = new LruCache<>(8);
        private static final ExecutorService IO = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "nezumi-call-avatar");
            thread.setDaemon(true);
            return thread;
        });
        private static final Handler MAIN = new Handler(Looper.getMainLooper());
        private static final int MAX_BYTES = 2 * 1024 * 1024;

        static void load(String url, int sizePx, Callback callback) {
            if (!url.startsWith("http://") && !url.startsWith("https://")) return;
            String key = url + "@" + sizePx;
            Bitmap hit = CACHE.get(key);
            if (hit != null) {
                callback.onLoaded(hit);
                return;
            }
            IO.execute(() -> {
                try {
                    Bitmap bitmap = fetch(url, sizePx);
                    if (bitmap == null) return;
                    CACHE.put(key, bitmap);
                    MAIN.post(() -> callback.onLoaded(bitmap));
                } catch (Throwable failure) {
                    NezumiLog.swallowedOnce(PATCH, TAG, "avatar not loaded, initials stay", failure);
                }
            });
        }

        private static Bitmap fetch(String address, int sizePx) throws Exception {
            HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) > 0) {
                    out.write(buffer, 0, read);
                    if (out.size() > MAX_BYTES) return null;
                }
                byte[] data = out.toByteArray();
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, sizePx * 2);
                Bitmap decoded = BitmapFactory.decodeByteArray(data, 0, data.length, options);
                return decoded == null ? null : circle(decoded, sizePx);
            } finally {
                connection.disconnect();
            }
        }

        private static Bitmap circle(Bitmap source, int size) {
            Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            paint.setShader(new BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            float scale = size / (float) Math.min(source.getWidth(), source.getHeight());
            android.graphics.Matrix matrix = new android.graphics.Matrix();
            matrix.setScale(scale, scale);
            matrix.postTranslate((size - source.getWidth() * scale) / 2f, (size - source.getHeight() * scale) / 2f);
            paint.getShader().setLocalMatrix(matrix);
            canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint);
            return out;
        }
    }
}
