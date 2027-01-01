package app.template.extension.zalo.chat;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.richtext.RichTextToolbar;
import app.template.extension.zalo.modernui.FloatingComposer;
import app.template.extension.zalo.modernui.HeaderMenu;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Collapse composer buttons: folds the buttons right of the message field (Aa, more, mic, photo) behind a "‹"
 * button, so the field gets their room.
 *
 * <p>Zalo empties and refills the group at any time, so nothing is done once: before every measure of the input
 * bar ({@link #beforeMeasure}) the group is brought to the wanted state from the buttons it has then, changing
 * only what differs. Folded buttons are GONE, and only buttons hidden here are shown again. Whether a chat
 * collapses is decided when its input bar is attached; the mini chat and official accounts keep Zalo's group.
 * On any failure the group is restored.
 */
public final class ComposerCollapse {
    private ComposerCollapse() { }

    private static final String TAG = "ComposerCollapse";
    private static final String CHAT_FRAME = "com.zing.zalo.ui.chat.ChatFrameLayout";
    /** ChatInputBar's input mode with the buttons shown; the others are Send, sticker search and dictation. */
    private static final int MODE_BUTTONS = 0;
    private static final int STATE_KEY = 0x7E4E5A41;
    private static final int GROUP_KEY = 0x7E4E5A42;
    private static final int DOT_KEY = 0x7E4E5A43;
    private static final long ANIMATION_MS = 180L;
    private static final int SLIDE_DP = 24;

    /**
     * Patch-called at the start of {@code ChatInputBar.onMeasure}, before the floating composer's hook;
     * {@code chatType} is the bar's chat type enum.
     */
    public static void beforeMeasure(FrameLayout bar, int mode, Object chatType) {
        try {
            Object tag = bar.getTag(STATE_KEY);
            State state = tag instanceof State ? (State) tag : null;
            if (state == null) {
                if (bar.getParent() == null) return;
                state = new State(bar, chatType);
                bar.setTag(STATE_KEY, state);
                bar.addOnAttachStateChangeListener(state);
                state.load();
            }
            state.apply(mode);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.COLLAPSE_COMPOSER_BUTTONS, TAG, "collapsing the buttons failed", failure);
        }
    }

    /** Patch-called when a button of the bar is tapped or long-pressed, before its action; also by the Aa button. */
    public static void onButton(FrameLayout bar, View button) {
        try {
            Object tag = bar == null ? null : bar.getTag(STATE_KEY);
            if (tag instanceof State) ((State) tag).onButton(button);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.COLLAPSE_COMPOSER_BUTTONS, TAG, "button tap failed", failure);
        }
    }

    /** Patch-called when Zalo turns the red dot of any of its buttons on or off, app-wide. */
    public static void onRedDot(View button, boolean shown) {
        try {
            button.setTag(DOT_KEY, shown);
            Object parent = button.getParent();
            if (!(parent instanceof LinearLayout)) return;
            Object tag = ((View) parent).getTag(GROUP_KEY);
            if (tag instanceof State) ((State) tag).refreshDot();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.COLLAPSE_COMPOSER_BUTTONS, TAG, "red dot failed", failure);
        }
    }

    /** One input bar's buttons. */
    private static final class State implements View.OnAttachStateChangeListener {
        private final FrameLayout bar;
        private final Object chatType;

        private boolean active;
        private boolean dead;
        private boolean foldAa, foldMore, foldMic, foldPhoto;
        private int timeout;
        private boolean vietnamese;

        private Views views;
        private Arrow arrow;
        private Chevron chevron;
        /** Buttons hidden here, with the visibility they had. */
        private final Map<View, Integer> hidden = new WeakHashMap<>();
        /** The buttons behind the arrow now. */
        private final List<View> folded = new ArrayList<>();
        private boolean expanded;
        private int mode;
        private boolean held;
        private View tapped;

        private ValueAnimator animator;
        private final List<View> entering = new ArrayList<>();
        private final List<Drawable> leaving = new ArrayList<>();
        /** Buttons shown before and after, with the place in the input row each comes from. */
        private final Map<View, Float> moving = new WeakHashMap<>();
        private float progress;
        private ViewTreeObserver observer;
        private boolean groupClips;
        private boolean rowClips;
        private final ViewTreeObserver.OnPreDrawListener slideKept = this::slideKept;
        /** Added to the field's right margin while it animates. */
        private int offset;

        private final Runnable tick = this::onTick;
        private final Runnable afterTap = this::onTapped;

        State(FrameLayout bar, Object chatType) {
            this.bar = bar;
            this.chatType = chatType;
        }

        /** Settings and eligibility, read when the bar attaches. */
        void load() {
            Context context = bar.getContext();
            active = !dead && NezumiPrefs.bool(context, NezumiPrefs.COLLAPSE_COMPOSER_BUTTONS, false)
                && bar.getParent() instanceof ViewGroup && CHAT_FRAME.equals(bar.getParent().getClass().getName())
                && ((ViewGroup) bar.getParent()).getContext() instanceof Activity
                && !(chatType instanceof Enum && "SINGLE_PAGE".equals(((Enum<?>) chatType).name()));
            if (!active) return;
            foldAa = NezumiPrefs.bool(context, NezumiPrefs.COLLAPSE_COMPOSER_AA, true);
            foldMore = NezumiPrefs.bool(context, NezumiPrefs.COLLAPSE_COMPOSER_MORE, true);
            foldMic = NezumiPrefs.bool(context, NezumiPrefs.COLLAPSE_COMPOSER_MIC, true);
            foldPhoto = NezumiPrefs.bool(context, NezumiPrefs.COLLAPSE_COMPOSER_PHOTO, true);
            timeout = ComposerFold.timeout(NezumiPrefs.integer(context, NezumiPrefs.COMPOSER_AUTO_COLLAPSE_MS,
                ComposerFold.DEFAULT_TIMEOUT));
            vietnamese = ZaloEnv.isVietnamese(Patch.COLLAPSE_COMPOSER_BUTTONS, context);
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            try {
                boolean was = active;
                load();
                if (was && !active) restore();
                bar.requestLayout();
            } catch (RuntimeException | LinkageError failure) {
                fail(failure);
            }
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            try {
                collapseNow();
            } catch (RuntimeException | LinkageError failure) {
                fail(failure);
            }
        }

        // ---- state ----

        void apply(int next) {
            if (!active || dead) return;
            try {
                mode = next;
                if (views == null) views = Views.find(bar);
                if (views == null) {
                    NezumiLog.w(Patch.COLLAPSE_COMPOSER_BUTTONS, TAG, "composer not laid out as expected, keeping the stock one");
                    dead = true;
                    return;
                }
                if (mode != MODE_BUTTONS) {
                    collapseNow();
                    // Still shown while Zalo animates it out: left as it is until it is gone.
                    if (views.group.getVisibility() == View.VISIBLE) return;
                }
                settle();
            } catch (RuntimeException | LinkageError failure) {
                fail(failure);
            }
        }

        private void collapseNow() {
            cancelAnimation();
            bar.removeCallbacks(tick);
            bar.removeCallbacks(afterTap);
            expanded = false;
            held = false;
            tapped = null;
        }

        /** Absolute values only, so that running again changes nothing. */
        private void settle() {
            arrange();
            widths();
        }

        /** Which buttons and the arrow are shown. */
        private void arrange() {
            LinearLayout group = views.group;
            List<View> buttons = new ArrayList<>();
            for (int index = 0; index < group.getChildCount(); index++) {
                View child = group.getChildAt(index);
                // A button Zalo hides itself is not ours to count or to show.
                if (child != arrow && (child.getVisibility() != View.GONE || hidden.containsKey(child))) buttons.add(child);
            }
            int[] kinds = new int[buttons.size()];
            for (int index = 0; index < kinds.length; index++) kinds[index] = views.kind(buttons.get(index));
            boolean[] folds = ComposerFold.folds(kinds, foldAa, foldMore, foldMic, foldPhoto,
                FloatingComposer.isFloating(bar));
            boolean needed = ComposerFold.arrow(folds);
            if (!needed && expanded) {
                expanded = false;
                bar.removeCallbacks(tick);
            }
            folded.clear();
            for (int index = 0; index < kinds.length; index++) {
                View button = buttons.get(index);
                if (folds[index]) folded.add(button);
                if (folds[index] && !expanded) {
                    if (button.getVisibility() != View.GONE) {
                        hidden.put(button, button.getVisibility());
                        button.setVisibility(View.GONE);
                    }
                } else {
                    unhide(button);
                }
            }
            if (needed) placeArrow(buttons);
            else removeArrow();
        }

        private void unhide(View button) {
            Integer visibility = hidden.remove(button);
            if (visibility != null && button.getVisibility() == View.GONE) button.setVisibility(visibility);
        }

        private void placeArrow(List<View> buttons) {
            LinearLayout group = views.group;
            Context context = bar.getContext();
            if (arrow == null) createArrow(context);
            int width = dimension(context, "input_bar_button_width", ZaloUi.px(context, 42));
            int height = buttons.get(0).getLayoutParams().height;
            if (height <= 0) height = dimension(context, "min_height_input_row", ZaloUi.px(context, 48));
            if (group.indexOfChild(arrow) != 0) {
                detach(arrow);
                group.addView(arrow, 0, new LinearLayout.LayoutParams(width, height));
                group.setTag(GROUP_KEY, this);
            }
            ViewGroup.LayoutParams params = arrow.getLayoutParams();
            if (params.width != width || params.height != height) {
                params.width = width;
                params.height = height;
                arrow.setLayoutParams(params);
            }
            int visibility = expanded ? View.GONE : View.VISIBLE;
            if (arrow.getVisibility() != visibility) arrow.setVisibility(visibility);
            refreshDot();
        }

        private void createArrow(Context context) {
            chevron = new Chevron(context, RichTextToolbar.barIconColor(context));
            arrow = new Arrow(context);
            arrow.setImageDrawable(chevron);
            arrow.setScaleType(ImageView.ScaleType.CENTER);
            TypedValue ripple = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
                arrow.setBackgroundResource(ripple.resourceId);
            }
            int side = ZaloUi.px(context, 8);
            arrow.setPadding(side, 0, side, 0);
            arrow.setOnClickListener(view -> expand());
        }

        private void removeArrow() {
            if (arrow != null) detach(arrow);
        }

        void refreshDot() {
            if (arrow == null) return;
            boolean dot = false;
            for (View button : folded) {
                if (Boolean.TRUE.equals(button.getTag(DOT_KEY))) dot = true;
            }
            chevron.setDot(dot);
            String label = vietnamese ? "Mở thêm nút" : "More buttons";
            if (dot) label += vietnamese ? ", có thông báo mới" : ", new notification";
            if (!label.contentEquals(String.valueOf(arrow.getContentDescription()))) arrow.setContentDescription(label);
        }

        /** The flat composer's widths; the floating one sets its own right after. */
        private void widths() {
            if (FloatingComposer.isFloating(bar)) return;
            LinearLayout group = views.group;
            int width = 0;
            for (int index = 0; index < group.getChildCount(); index++) {
                View child = group.getChildAt(index);
                if (child.getVisibility() == View.GONE) continue;
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) child.getLayoutParams();
                width += params.width + params.leftMargin + params.rightMargin;
            }
            ViewGroup.LayoutParams params = group.getLayoutParams();
            if (params.width != width) {
                params.width = width;
                group.setLayoutParams(params);
            }
            if (mode != MODE_BUTTONS) return;
            ViewGroup.MarginLayoutParams input = (ViewGroup.MarginLayoutParams) views.input.getLayoutParams();
            if (input.rightMargin != width + offset) {
                input.rightMargin = width + offset;
                views.input.setLayoutParams(input);
            }
        }

        private void restore() {
            collapseNow();
            if (views == null) return;
            for (View button : new ArrayList<>(hidden.keySet())) unhide(button);
            folded.clear();
            removeArrow();
            views.group.setTag(GROUP_KEY, null);
            widths();
        }

        private void fail(Throwable failure) {
            NezumiLog.swallowedOnce(Patch.COLLAPSE_COMPOSER_BUTTONS, TAG, "collapsing failed, keeping the stock buttons",
                failure);
            dead = true;
            try {
                restore();
            } catch (RuntimeException | LinkageError again) {
                NezumiLog.swallowedOnce(Patch.COLLAPSE_COMPOSER_BUTTONS, TAG, "restoring the buttons failed", again);
            }
        }

        // ---- expand and collapse ----

        private void expand() {
            try {
                if (!active || dead || expanded || mode != MODE_BUTTONS) return;
                toggle(true);
                held = false;
                if (expanded) bar.postDelayed(tick, timeout);
            } catch (RuntimeException | LinkageError failure) {
                fail(failure);
            }
        }

        private void collapse() {
            bar.removeCallbacks(tick);
            bar.removeCallbacks(afterTap);
            held = false;
            tapped = null;
            if (expanded && mode == MODE_BUTTONS) toggle(false);
        }

        private void onTick() {
            try {
                if (!expanded || dead) return;
                int step = ComposerFold.tick(anyPressed(), held);
                if (step == ComposerFold.COLLAPSE) {
                    collapse();
                    return;
                }
                held = step == ComposerFold.POLL;
                bar.postDelayed(tick, held ? ComposerFold.HOLD_POLL_MS : timeout);
            } catch (RuntimeException | LinkageError failure) {
                fail(failure);
            }
        }

        private boolean anyPressed() {
            for (int index = 0; index < views.group.getChildCount(); index++) {
                if (views.group.getChildAt(index).isPressed()) return true;
            }
            return false;
        }

        void onButton(View button) {
            if (!expanded || views == null || button == arrow || button.getParent() != views.group) return;
            tapped = button;
            bar.removeCallbacks(afterTap);
            // After Zalo's own handler has run.
            bar.post(afterTap);
        }

        /** A long press (mic) still holds the button: collapse once it is let go. */
        private void onTapped() {
            try {
                if (!expanded || dead || tapped == null) return;
                if (tapped.isPressed()) bar.postDelayed(afterTap, ComposerFold.HOLD_POLL_MS);
                else collapse();
            } catch (RuntimeException | LinkageError failure) {
                fail(failure);
            }
        }

        // ---- motion ----

        /** The final layout at once; what comes in slides and fades in, what goes is a fading picture of it. */
        private void toggle(boolean open) {
            cancelAnimation();
            if (!HeaderMenu.animationsOn(bar.getContext())) {
                expanded = open;
                settle();
                return;
            }
            boolean flat = !FloatingComposer.isFloating(bar);
            int oldMargin = ((ViewGroup.MarginLayoutParams) views.input.getLayoutParams()).rightMargin;
            if (open) {
                if (arrow != null) snapshot(arrow);
            } else {
                for (View button : folded) snapshot(button);
            }
            LinearLayout group = views.group;
            for (int index = 0; index < group.getChildCount(); index++) {
                View child = group.getChildAt(index);
                if (child == arrow || child.getVisibility() != View.VISIBLE || folded.contains(child)) continue;
                moving.put(child, (float) group.getLeft() + child.getLeft());
            }
            expanded = open;
            arrange();
            widths();
            if (flat) {
                offset = oldMargin - ((ViewGroup.MarginLayoutParams) views.input.getLayoutParams()).rightMargin;
                widths();
            }
            if (open) entering.addAll(folded);
            else if (arrow != null) entering.add(arrow);
            animate(offset);
        }

        private void animate(int startOffset) {
            float slide = ZaloUi.px(bar.getContext(), SLIDE_DP);
            List<Rect> starts = new ArrayList<>();
            for (Drawable drawable : leaving) starts.add(drawable.copyBounds());
            animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(ANIMATION_MS);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(animation -> {
                try {
                    float t = (float) animation.getAnimatedValue();
                    progress = t;
                    for (View view : entering) {
                        view.setAlpha(t);
                        view.setTranslationX(slide * (1f - t));
                    }
                    for (int index = 0; index < leaving.size(); index++) {
                        Drawable drawable = leaving.get(index);
                        Rect start = starts.get(index);
                        int shift = Math.round(slide * t);
                        drawable.setBounds(start.left + shift, start.top, start.right + shift, start.bottom);
                        drawable.setAlpha(Math.round(255 * (1f - t)));
                    }
                    if (startOffset != 0) {
                        offset = Math.round(startOffset * (1f - t));
                        // Written by the measure, which knows the mode: Zalo may have switched to Send by now.
                        bar.requestLayout();
                    }
                } catch (RuntimeException | LinkageError failure) {
                    fail(failure);
                }
            });
            animator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    cancelAnimation();
                }
            });
            // The first frame before the buttons are drawn in place.
            for (View view : entering) {
                view.setAlpha(0f);
                view.setTranslationX(slide);
            }
            progress = 0f;
            if (!moving.isEmpty()) {
                observer = bar.getViewTreeObserver();
                observer.addOnPreDrawListener(slideKept);
                clip(false);
            }
            animator.start();
        }

        /** While collapsing, a kept button starts outside the group, which is narrow already. */
        private void clip(boolean on) {
            if (!on) {
                groupClips = views.group.getClipChildren();
                rowClips = views.row.getClipChildren();
            }
            views.group.setClipChildren(on && groupClips);
            views.row.setClipChildren(on && rowClips);
        }

        /** Before each frame rather than in the animator: where a kept button ends is known only after the layout. */
        private boolean slideKept() {
            try {
                for (Map.Entry<View, Float> entry : moving.entrySet()) {
                    View view = entry.getKey();
                    float shift = (entry.getValue() - views.group.getLeft() - view.getLeft()) * (1f - progress);
                    if (view.getTranslationX() != shift) view.setTranslationX(shift);
                }
            } catch (RuntimeException | LinkageError failure) {
                fail(failure);
            }
            return true;
        }

        /** Ends the motion where it is going: everything opaque, in place, and no picture left. */
        private void cancelAnimation() {
            ValueAnimator running = animator;
            animator = null;
            if (running != null) {
                running.removeAllListeners();
                running.removeAllUpdateListeners();
                running.cancel();
            }
            for (View view : entering) {
                view.setAlpha(1f);
                view.setTranslationX(0f);
            }
            entering.clear();
            if (observer != null) {
                // The observer of a detached view is merged into another one and no longer usable.
                (observer.isAlive() ? observer : bar.getViewTreeObserver()).removeOnPreDrawListener(slideKept);
                observer = null;
                clip(true);
            }
            for (View view : moving.keySet()) view.setTranslationX(0f);
            moving.clear();
            if (views != null) {
                for (Drawable drawable : leaving) views.row.getOverlay().remove(drawable);
            }
            leaving.clear();
            if (offset != 0) {
                offset = 0;
                bar.requestLayout();
            }
        }

        /** A picture of {@code view} where it is now, over the input row. */
        private void snapshot(View view) {
            if (view.getVisibility() != View.VISIBLE || view.getWidth() <= 0 || view.getHeight() <= 0) return;
            Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
            view.draw(new Canvas(bitmap));
            BitmapDrawable picture = new BitmapDrawable(bar.getResources(), bitmap);
            int left = views.group.getLeft() + view.getLeft();
            int top = views.group.getTop() + view.getTop();
            picture.setBounds(left, top, left + view.getWidth(), top + view.getHeight());
            views.row.getOverlay().add(picture);
            leaving.add(picture);
        }
    }

    /** Zalo's views of one input bar. */
    private static final class Views {
        final View input;
        final ViewGroup row;
        final LinearLayout group;
        private final int more;
        private final int mic;
        private final int photo;

        private Views(View input, ViewGroup row, LinearLayout group) {
            this.input = input;
            this.row = row;
            this.group = group;
            this.more = id(row, "new_chat_input_btn_attach");
            this.mic = id(row, "new_chat_input_btn_show_voice");
            this.photo = id(row, "new_chat_input_btn_show_gallery");
        }

        /** The same views the floating composer uses, or null when the bar is not laid out as expected. */
        static Views find(FrameLayout bar) {
            int id = id(bar, "chatinput_text");
            View input = id == 0 ? null : bar.findViewById(id);
            if (input == null || !(input.getParent() instanceof FrameLayout) || input.getParent().getParent() != bar) {
                return null;
            }
            FrameLayout row = (FrameLayout) input.getParent();
            for (int index = 0; index < row.getChildCount(); index++) {
                View child = row.getChildAt(index);
                if (!(child instanceof LinearLayout) || !(child.getLayoutParams() instanceof FrameLayout.LayoutParams)) continue;
                int gravity = ((FrameLayout.LayoutParams) child.getLayoutParams()).gravity;
                if ((gravity & Gravity.HORIZONTAL_GRAVITY_MASK) == Gravity.RIGHT) {
                    return new Views(input, row, (LinearLayout) child);
                }
            }
            return null;
        }

        int kind(View button) {
            if (RichTextToolbar.TOGGLE_TAG.equals(button.getTag())) return ComposerFold.AA;
            int id = button.getId();
            if (id == View.NO_ID) return ComposerFold.OTHER;
            if (id == more) return ComposerFold.MORE;
            if (id == mic) return ComposerFold.MIC;
            return id == photo ? ComposerFold.PHOTO : ComposerFold.OTHER;
        }

        private static int id(View view, String name) {
            Context context = view.getContext();
            return context.getResources().getIdentifier(name, "id", context.getPackageName());
        }
    }

    private static void detach(View view) {
        if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
    }

    private static int dimension(Context context, String name, int fallback) {
        Resources resources = context.getResources();
        int id = resources.getIdentifier(name, "dimen", context.getPackageName());
        return id == 0 ? fallback : resources.getDimensionPixelSize(id);
    }

    private static final class Arrow extends ImageView {
        Arrow(Context context) {
            super(context);
            setClickable(true);
        }
    }

    /** A line "‹" in the input bar's icon colour, with a red dot at the top right when a folded button has one. */
    private static final class Chevron extends Drawable {
        private static final int DOT_COLOR = 0xFFF5483B;
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float density;
        private boolean dot;

        Chevron(Context context, int color) {
            density = context.getResources().getDisplayMetrics().density;
            line.setColor(color);
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeWidth(1.6f);
            line.setStrokeCap(Paint.Cap.ROUND);
            line.setStrokeJoin(Paint.Join.ROUND);
            dotPaint.setColor(DOT_COLOR);
            path.moveTo(14.5f, 6.5f);
            path.lineTo(9f, 12f);
            path.lineTo(14.5f, 17.5f);
        }

        void setDot(boolean value) {
            if (dot == value) return;
            dot = value;
            invalidateSelf();
        }

        @Override
        public int getIntrinsicWidth() {
            return Math.round(24 * density);
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(24 * density);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            canvas.save();
            canvas.translate(bounds.left, bounds.top);
            canvas.scale(bounds.width() / 24f, bounds.height() / 24f);
            canvas.drawPath(path, line);
            if (dot) canvas.drawCircle(18.5f, 5.5f, 3f, dotPaint);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            line.setAlpha(alpha);
            dotPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            line.setColorFilter(filter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
