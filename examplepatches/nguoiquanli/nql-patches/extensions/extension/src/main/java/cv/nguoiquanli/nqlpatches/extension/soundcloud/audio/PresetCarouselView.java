package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import cv.nguoiquanli.nqlpatches.extension.soundcloud.MorpheSettingsMenu;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Infinite circular iOS-like Snap-Center EQ preset carousel with dynamic center expansion,
 * soft multi-stop edge fades, localized built-in names, and tactile spring feedback.
 */
final class PresetCarouselView extends LinearLayout {

    interface Listener {
        void onPresetCentered(AudioProfileStore.EqPreset preset);

        void onDeletePresetRequested(AudioProfileStore.EqPreset preset);

        void onAddPresetRequested();
    }

    private final int ACCENT;
    private final int ACCENT_TEXT;
    private static final int COPIES = 9;
    private static final int MID_COPY = COPIES / 2;

    private final float density;
    private final boolean dark;
    private Listener listener;

    private final VectorActionButton deleteBtn;
    private final VectorActionButton addBtn;
    private final SnapScrollView scrollView;
    private final LinearLayout trackRow;
    private final View leftSpacer;
    private final View rightSpacer;

    private final List<AudioProfileStore.EqPreset> items = new ArrayList<>();
    private final List<TextView> itemViews = new ArrayList<>();
    private boolean circularMode;
    private int centeredPhysIdx = -1;
    private boolean presetMatched = true;
    private boolean pendingInitialJump;
    private boolean suppressSnapCallback;
    private long lastHapticAt;
    private int lastHapticLogical = -1;

    private ValueAnimator snapAnimator;

    PresetCarouselView(Context context, boolean dark, int cardBgColor) {
        super(context);
        ACCENT = MorpheSettingsMenu.resolveAccentColor(context);
        ACCENT_TEXT = ACCENT;
        this.dark = dark;
        this.density = context.getResources().getDisplayMetrics().density;

        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);

        deleteBtn = new VectorActionButton(context, false, 0xFFFF6B6B);
        deleteBtn.setContentDescription("Delete preset");
        deleteBtn.setOnClickListener(v -> {
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            AudioProfileStore.EqPreset p = getCenteredPreset();
            if (p != null && listener != null) {
                listener.onDeletePresetRequested(p);
            }
        });
        addView(deleteBtn, new LayoutParams(dp(34), dp(34)));

        FrameLayout scrollContainer = new FrameLayout(context);
        scrollContainer.setClipToOutline(true);
        scrollContainer.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(12));
            }
        });

        scrollView = new SnapScrollView(context);
        scrollView.setHorizontalScrollBarEnabled(false);
        scrollView.setOverScrollMode(OVER_SCROLL_NEVER);

        trackRow = new LinearLayout(context);
        trackRow.setOrientation(HORIZONTAL);
        trackRow.setGravity(Gravity.CENTER_VERTICAL);

        leftSpacer = new View(context);
        rightSpacer = new View(context);

        scrollView.addView(trackRow, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)));
        scrollContainer.addView(scrollView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));

        int fadeRgb = cardBgColor & 0x00FFFFFF;
        int midFade = fadeRgb | 0xD8000000;
        View leftFade = new View(context);
        leftFade.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{cardBgColor, midFade, fadeRgb}
        ));
        scrollContainer.addView(leftFade, new FrameLayout.LayoutParams(
                dp(38), dp(40), Gravity.START));

        View rightFade = new View(context);
        rightFade.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{fadeRgb, midFade, cardBgColor}
        ));
        scrollContainer.addView(rightFade, new FrameLayout.LayoutParams(
                dp(38), dp(40), Gravity.END));

        LayoutParams scrollLp = new LayoutParams(0, dp(40), 1f);
        scrollLp.leftMargin = dp(6);
        scrollLp.rightMargin = dp(6);
        addView(scrollContainer, scrollLp);

        addBtn = new VectorActionButton(context, true, dark ? 0xFFFFFFFF : 0xFF1A1A1A);
        addBtn.setContentDescription("Add preset");
        addBtn.setOnClickListener(v -> {
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (listener != null) listener.onAddPresetRequested();
        });
        addView(addBtn, new LayoutParams(dp(34), dp(34)));
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    void setPresetMatched(boolean matched) {
        if (this.presetMatched != matched) {
            this.presetMatched = matched;
            updateVisualEmphasis();
        }
    }

    void setPresets(List<AudioProfileStore.EqPreset> list, String selectedId) {
        cancelSnapAnim();
        items.clear();
        if (list != null) items.addAll(list);
        itemViews.clear();
        trackRow.removeAllViews();

        int n = items.size();
        deleteBtn.setEnabled(n > 0);
        deleteBtn.setAlpha(n > 0 ? 1f : 0.3f);

        if (n == 0) {
            circularMode = false;
            centeredPhysIdx = -1;
            pendingInitialJump = false;
            return;
        }

        int targetLogical = -1;
        int flatLogical = -1;
        for (int i = 0; i < n; i++) {
            String id = items.get(i).id;
            if ("flat".equals(id)) flatLogical = i;
            if (selectedId != null && !selectedId.isEmpty() && id.equals(selectedId)) {
                targetLogical = i;
            }
        }
        presetMatched = selectedId != null && !selectedId.isEmpty() && targetLogical >= 0;
        if (targetLogical < 0) {
            targetLogical = flatLogical >= 0 ? flatLogical : 0;
        }

        Context ctx = getContext();
        circularMode = n >= 2;
        if (circularMode) {
            int totalCopies = COPIES * n;
            for (int phys = 0; phys < totalCopies; phys++) {
                final int physIdx = phys;
                AudioProfileStore.EqPreset p = items.get(phys % n);
                String displayName = AudioProfileStore.getPresetDisplayName(ctx, p);
                TextView tv = buildItemView(displayName, physIdx);
                trackRow.addView(tv, makeItemLp());
                itemViews.add(tv);
            }
            centeredPhysIdx = MID_COPY * n + targetLogical;
        } else {
            trackRow.addView(leftSpacer, new LinearLayout.LayoutParams(dp(100), dp(36)));
            String displayName = AudioProfileStore.getPresetDisplayName(ctx, items.get(0));
            TextView tv = buildItemView(displayName, 0);
            trackRow.addView(tv, makeItemLp());
            itemViews.add(tv);
            trackRow.addView(rightSpacer, new LinearLayout.LayoutParams(dp(100), dp(36)));
            centeredPhysIdx = 0;
        }
        lastHapticLogical = centeredPhysIdx % n;

        pendingInitialJump = true;
        post(() -> {
            if (!circularMode) updateSingleSpacers();
            if (pendingInitialJump && scrollView.getWidth() > 0 && !trackRow.isLayoutRequested()) {
                pendingInitialJump = false;
                jumpCenterIndex(centeredPhysIdx);
            }
        });
    }

    private TextView buildItemView(String name, final int physIdx) {
        TextView tv = new TextView(getContext());
        tv.setText(name);
        tv.setSingleLine(true);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        // Compact horizontal padding so unselected items sit tight together.
        tv.setPadding(dp(11), dp(6), dp(11), dp(6));
        tv.setOnClickListener(v -> smoothCenterIndex(physIdx, true));
        return tv;
    }

    private LinearLayout.LayoutParams makeItemLp() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
    }

    AudioProfileStore.EqPreset getCenteredPreset() {
        if (items.isEmpty() || centeredPhysIdx < 0) return null;
        return items.get(centeredPhysIdx % items.size());
    }

    private void updateSingleSpacers() {
        if (circularMode) return;
        int svW = scrollView.getWidth();
        if (svW <= 0) return;
        int half = svW / 2;
        ViewGroup.LayoutParams lpL = leftSpacer.getLayoutParams();
        ViewGroup.LayoutParams lpR = rightSpacer.getLayoutParams();
        if (lpL != null && lpR != null && (lpL.width != half || lpR.width != half)) {
            lpL.width = half;
            lpR.width = half;
            leftSpacer.setLayoutParams(lpL);
            rightSpacer.setLayoutParams(lpR);
        }
    }

    private void cancelSnapAnim() {
        if (snapAnimator != null) {
            snapAnimator.cancel();
            snapAnimator = null;
        }
    }

    private void animateScrollTo(int targetX) {
        cancelSnapAnim();
        int startX = scrollView.getScrollX();
        if (Math.abs(targetX - startX) <= 1) {
            scrollView.scrollTo(targetX, 0);
            updateVisualEmphasis();
            return;
        }
        snapAnimator = ValueAnimator.ofInt(startX, targetX);
        snapAnimator.setDuration(260L);
        snapAnimator.setInterpolator(new DecelerateInterpolator(2.0f));
        snapAnimator.addUpdateListener(anim -> scrollView.scrollTo((Integer) anim.getAnimatedValue(), 0));
        snapAnimator.start();
    }

    private void jumpCenterIndex(int physIdx) {
        if (physIdx < 0 || physIdx >= itemViews.size() || scrollView.getWidth() <= 0) return;
        cancelSnapAnim();
        centeredPhysIdx = physIdx;
        int x = targetScrollXFor(physIdx);
        suppressSnapCallback = true;
        scrollView.scrollTo(x, 0);
        suppressSnapCallback = false;
        updateVisualEmphasis();
    }

    private void smoothCenterIndex(int physIdx, boolean notify) {
        if (physIdx < 0 || physIdx >= itemViews.size()) return;
        int n = items.size();
        int prevLogical = centeredPhysIdx >= 0 ? (centeredPhysIdx % n) : -1;
        int nextLogical = physIdx % n;

        centeredPhysIdx = physIdx;
        presetMatched = true;
        lastHapticLogical = nextLogical;
        int x = targetScrollXFor(physIdx);
        suppressSnapCallback = !notify;
        animateScrollTo(x);
        updateVisualEmphasis();
        if (notify && prevLogical != nextLogical) {
            tick();
            if (listener != null) {
                listener.onPresetCentered(items.get(nextLogical));
            }
        }
        if (!notify) {
            postDelayed(() -> suppressSnapCallback = false, 280L);
        }
    }

    private int targetScrollXFor(int physIdx) {
        View child = itemViews.get(physIdx);
        int childCenter = (child.getLeft() + child.getRight()) / 2;
        return Math.max(0, childCenter - scrollView.getWidth() / 2);
    }

    private void snapToNearest() {
        if (itemViews.isEmpty()) return;
        int n = items.size();
        int viewCenter = scrollView.getScrollX() + scrollView.getWidth() / 2;
        int bestIdx = 0;
        int bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < itemViews.size(); i++) {
            View v = itemViews.get(i);
            int c = (v.getLeft() + v.getRight()) / 2;
            int d = Math.abs(c - viewCenter);
            if (d < bestDist) {
                bestDist = d;
                bestIdx = i;
            }
        }

        int prevLogical = centeredPhysIdx >= 0 ? (centeredPhysIdx % n) : -1;
        int nextLogical = bestIdx % n;

        int canonicalIdx = circularMode ? (MID_COPY * n + nextLogical) : bestIdx;
        if (circularMode && bestIdx != canonicalIdx) {
            int shift = targetScrollXFor(canonicalIdx) - targetScrollXFor(bestIdx);
            scrollView.scrollBy(shift, 0);
            bestIdx = canonicalIdx;
        }

        centeredPhysIdx = bestIdx;
        if (prevLogical != nextLogical) {
            presetMatched = true;
        }
        animateScrollTo(targetScrollXFor(bestIdx));
        updateVisualEmphasis();

        if (prevLogical != nextLogical && !suppressSnapCallback) {
            if (lastHapticLogical != nextLogical) {
                lastHapticLogical = nextLogical;
                tick();
            }
            if (listener != null) {
                listener.onPresetCentered(items.get(nextLogical));
            }
        }
    }

    private void recenterIfNeededOnTouchDown() {
        if (!circularMode || items.isEmpty() || centeredPhysIdx < 0) return;
        int n = items.size();
        int logical = centeredPhysIdx % n;
        int canonical = MID_COPY * n + logical;
        if (centeredPhysIdx != canonical) {
            int shift = targetScrollXFor(canonical) - targetScrollXFor(centeredPhysIdx);
            scrollView.scrollBy(shift, 0);
            centeredPhysIdx = canonical;
            updateVisualEmphasis();
        }
    }

    private void updateVisualEmphasis() {
        int svW = scrollView.getWidth();
        int viewCenter = scrollView.getScrollX() + svW / 2;
        float halfW = Math.max(1f, svW * 0.44f);
        float maxSpread = 5.5f * density;

        int nearestIdx = -1;
        float nearestDist = Float.MAX_VALUE;

        for (int i = 0; i < itemViews.size(); i++) {
            TextView tv = itemViews.get(i);
            float c = (tv.getLeft() + tv.getRight()) * 0.5f;
            float dx = c - viewCenter;
            float absDx = Math.abs(dx);
            if (absDx < nearestDist) {
                nearestDist = absDx;
                nearestIdx = i;
            }
            float distNorm = svW > 0 ? Math.min(1f, absDx / halfW) : (i == centeredPhysIdx ? 0f : 1f);
            float focus = 1f - distNorm;
            float smoothFocus = focus * focus * (3f - 2f * focus);

            float scale = 0.87f + 0.17f * smoothFocus;
            tv.setScaleX(scale);
            tv.setScaleY(scale);
            tv.setAlpha(0.50f + 0.50f * smoothFocus);

            // Push immediate neighbors slightly outward while keeping distant items tight.
            float spread = (float) Math.sin(distNorm * Math.PI) * maxSpread;
            tv.setTranslationX(dx < 0 ? -spread : (dx > 0 ? spread : 0f));
        }

        // Haptic tick as items glide past center during drag/fling.
        if (nearestIdx >= 0 && !items.isEmpty() && !suppressSnapCallback && scrollView.isUserInteracting()) {
            int logical = nearestIdx % items.size();
            if (logical != lastHapticLogical) {
                lastHapticLogical = logical;
                tick();
            }
        }

        int pillIdx = (nearestIdx >= 0 && svW > 0) ? nearestIdx : centeredPhysIdx;
        for (int i = 0; i < itemViews.size(); i++) {
            TextView tv = itemViews.get(i);
            boolean activeCenter = (i == pillIdx);
            if (activeCenter && presetMatched) {
                tv.setTextColor(ACCENT_TEXT);
                tv.setTypeface(Typeface.DEFAULT_BOLD);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(((ACCENT & 0xffffff) | 0x20000000));
                bg.setCornerRadius(dp(16));
                bg.setStroke(dp(1), ((ACCENT & 0xffffff) | 0xB8000000));
                tv.setBackground(bg);
            } else if (activeCenter) {
                tv.setTextColor(dark ? 0xEEFFFFFF : 0xDD1A1A1E);
                tv.setTypeface(Typeface.DEFAULT_BOLD);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(dark ? 0x14FFFFFF : 0x10000000);
                bg.setCornerRadius(dp(16));
                bg.setStroke(dp(1), dark ? 0x2EFFFFFF : 0x20000000);
                tv.setBackground(bg);
            } else {
                tv.setTextColor(dark ? 0xCCFFFFFF : 0xBB1E1E24);
                tv.setTypeface(Typeface.DEFAULT);
                tv.setBackground(null);
            }
        }
    }

    private void tick() {
        long now = SystemClock.uptimeMillis();
        if (now - lastHapticAt < 28L) return;
        lastHapticAt = now;
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    private int dp(float v) {
        return (int) (v * density + 0.5f);
    }

    private final class VectorActionButton extends View {
        private final boolean isPlus;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        VectorActionButton(Context context, boolean isPlus, int iconColor) {
            super(context);
            this.isPlus = isPlus;
            bgPaint.setStyle(Paint.Style.FILL);
            bgPaint.setColor(dark ? 0xFF16161B : 0xFFECECF0);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(1.0f * density);
            strokePaint.setColor(dark ? 0xFF282830 : 0x16000000);
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeWidth(1.9f * density);
            iconPaint.setColor(iconColor);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    animate().scaleX(0.88f).scaleY(0.88f).setDuration(80L).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    animate().scaleX(1.0f).scaleY(1.0f).setDuration(140L)
                            .setInterpolator(new OvershootInterpolator(1.2f)).start();
                    break;
            }
            return super.onTouchEvent(event);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float rBg = Math.min(cx, cy) - 0.5f * density;
            canvas.drawCircle(cx, cy, rBg, bgPaint);
            canvas.drawCircle(cx, cy, rBg, strokePaint);

            float r = 5.2f * density;
            if (isPlus) {
                canvas.drawLine(cx - r, cy, cx + r, cy, iconPaint);
                canvas.drawLine(cx, cy - r, cx, cy + r, iconPaint);
            } else {
                float d = r * 0.85f;
                canvas.drawLine(cx - d, cy - d, cx + d, cy + d, iconPaint);
                canvas.drawLine(cx - d, cy + d, cx + d, cy - d, iconPaint);
            }
        }
    }

    private final class SnapScrollView extends HorizontalScrollView {
        private int lastScrollCheckX;
        private boolean touching;
        private boolean flinging;
        private final Runnable scrollerTask = new Runnable() {
            @Override
            public void run() {
                int newX = getScrollX();
                if (Math.abs(lastScrollCheckX - newX) <= 1) {
                    flinging = false;
                    snapToNearest();
                } else {
                    lastScrollCheckX = newX;
                    postDelayed(this, 60L);
                }
            }
        };

        SnapScrollView(Context context) {
            super(context);
        }

        boolean isUserInteracting() {
            return touching || flinging;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (!circularMode && w > 0) {
                post(PresetCarouselView.this::updateSingleSpacers);
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            int w = r - l;
            if (w <= 0) return;
            if (!circularMode && leftSpacer.getWidth() != w / 2) {
                post(PresetCarouselView.this::updateSingleSpacers);
                return;
            }
            if (pendingInitialJump && centeredPhysIdx >= 0 && !touching) {
                pendingInitialJump = false;
                final int idx = centeredPhysIdx;
                jumpCenterIndex(idx);
                post(() -> jumpCenterIndex(idx));
            }
        }

        @Override
        protected void onScrollChanged(int l, int t, int oldl, int oldt) {
            super.onScrollChanged(l, t, oldl, oldt);
            updateVisualEmphasis();
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                touching = true;
                flinging = false;
                cancelSnapAnim();
                pendingInitialJump = false;
                removeCallbacks(scrollerTask);
                recenterIfNeededOnTouchDown();
            } else if (action == MotionEvent.ACTION_MOVE) {
                touching = true;
                removeCallbacks(scrollerTask);
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                touching = false;
                lastScrollCheckX = getScrollX();
                removeCallbacks(scrollerTask);
                postDelayed(scrollerTask, 65L);
            }
            return super.onTouchEvent(ev);
        }

        @Override
        public void fling(int velocityX) {
            int maxFling = Math.max(1200, getWidth() * 5);
            int clamped = Math.max(-maxFling, Math.min(maxFling, velocityX));
            flinging = true;
            super.fling(clamped);
            if (!touching) {
                lastScrollCheckX = getScrollX();
                removeCallbacks(scrollerTask);
                postDelayed(scrollerTask, 70L);
            }
        }
    }
}