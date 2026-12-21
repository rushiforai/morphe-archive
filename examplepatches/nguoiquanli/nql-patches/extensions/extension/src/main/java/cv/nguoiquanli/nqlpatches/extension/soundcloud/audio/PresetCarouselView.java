package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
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
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Infinite circular Snap-Center EQ preset carousel with smooth gradient edge fades
 * and pixel-matched vector Delete (X) and Add (+) buttons.
 */
final class PresetCarouselView extends LinearLayout {

    interface Listener {
        void onPresetCentered(AudioProfileStore.EqPreset preset);

        void onDeletePresetRequested(AudioProfileStore.EqPreset preset);

        void onAddPresetRequested();
    }

    private static final int ACCENT = 0xFFFF6214;
    private static final int ACCENT_TEXT = 0xFFFF7A33;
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
    private boolean pendingInitialJump;
    private boolean suppressSnapCallback;
    private long lastHapticAt;

    PresetCarouselView(Context context, boolean dark, int cardBgColor) {
        super(context);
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

        int transparentBg = cardBgColor & 0x00FFFFFF;
        View leftFade = new View(context);
        leftFade.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{cardBgColor, transparentBg}
        ));
        scrollContainer.addView(leftFade, new FrameLayout.LayoutParams(
                dp(26), dp(40), Gravity.START));

        View rightFade = new View(context);
        rightFade.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{transparentBg, cardBgColor}
        ));
        scrollContainer.addView(rightFade, new FrameLayout.LayoutParams(
                dp(26), dp(40), Gravity.END));

        LayoutParams scrollLp = new LayoutParams(0, dp(40), 1f);
        scrollLp.leftMargin = dp(4);
        scrollLp.rightMargin = dp(4);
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

    void setPresets(List<AudioProfileStore.EqPreset> list, String selectedId) {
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
        if (targetLogical < 0) {
            targetLogical = flatLogical >= 0 ? flatLogical : 0;
        }

        circularMode = n >= 2;
        if (circularMode) {
            int totalCopies = COPIES * n;
            for (int phys = 0; phys < totalCopies; phys++) {
                final int physIdx = phys;
                AudioProfileStore.EqPreset p = items.get(phys % n);
                TextView tv = buildItemView(p.name, physIdx);
                trackRow.addView(tv, makeItemLp());
                itemViews.add(tv);
            }
            centeredPhysIdx = MID_COPY * n + targetLogical;
        } else {
            trackRow.addView(leftSpacer, new LinearLayout.LayoutParams(dp(100), dp(36)));
            TextView tv = buildItemView(items.get(0).name, 0);
            trackRow.addView(tv, makeItemLp());
            itemViews.add(tv);
            trackRow.addView(rightSpacer, new LinearLayout.LayoutParams(dp(100), dp(36)));
            centeredPhysIdx = 0;
        }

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
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setPadding(dp(14), dp(6), dp(14), dp(6));
        tv.setOnClickListener(v -> smoothCenterIndex(physIdx, true));
        return tv;
    }

    private LinearLayout.LayoutParams makeItemLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        lp.leftMargin = dp(3);
        lp.rightMargin = dp(3);
        return lp;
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

    private void jumpCenterIndex(int physIdx) {
        if (physIdx < 0 || physIdx >= itemViews.size() || scrollView.getWidth() <= 0) return;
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
        int x = targetScrollXFor(physIdx);
        suppressSnapCallback = !notify;
        scrollView.smoothScrollTo(x, 0);
        updateVisualEmphasis();
        if (notify && prevLogical != nextLogical) {
            tick();
            if (listener != null) {
                listener.onPresetCentered(items.get(nextLogical));
            }
        }
        if (!notify) {
            postDelayed(() -> suppressSnapCallback = false, 260L);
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

        int targetX = targetScrollXFor(bestIdx);
        if (Math.abs(scrollView.getScrollX() - targetX) > 2) {
            scrollView.smoothScrollTo(targetX, 0);
        }
        centeredPhysIdx = bestIdx;
        updateVisualEmphasis();

        if (prevLogical != nextLogical && !suppressSnapCallback) {
            tick();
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
        for (int i = 0; i < itemViews.size(); i++) {
            TextView tv = itemViews.get(i);
            int c = (tv.getLeft() + tv.getRight()) / 2;
            float distNorm = svW > 0
                    ? Math.min(1f, Math.abs(c - viewCenter) / (svW * 0.45f))
                    : (i == centeredPhysIdx ? 0f : 1f);
            boolean selected = (i == centeredPhysIdx);

            tv.setScaleX(1.06f - 0.14f * distNorm);
            tv.setScaleY(1.06f - 0.14f * distNorm);

            if (selected) {
                tv.setTextColor(ACCENT_TEXT);
                tv.setTypeface(Typeface.DEFAULT_BOLD);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(dark ? 0xFF1A1411 : 0x18FF6214);
                bg.setCornerRadius(dp(16));
                bg.setStroke(dp(1), 0xB8FF6214);
                tv.setBackground(bg);
            } else {
                int baseAlpha = Math.round((1f - 0.55f * distNorm) * 205f);
                tv.setTextColor(dark
                        ? Color.argb(baseAlpha, 255, 255, 255)
                        : Color.argb(baseAlpha, 30, 30, 34));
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
        private final Runnable scrollerTask = new Runnable() {
            @Override
            public void run() {
                int newX = getScrollX();
                if (Math.abs(lastScrollCheckX - newX) <= 1) {
                    snapToNearest();
                } else {
                    lastScrollCheckX = newX;
                    postDelayed(this, 75L);
                }
            }
        };

        SnapScrollView(Context context) {
            super(context);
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
                postDelayed(scrollerTask, 80L);
            }
            return super.onTouchEvent(ev);
        }

        @Override
        public void fling(int velocityX) {
            int maxFling = Math.max(1200, getWidth() * 6);
            int clamped = Math.max(-maxFling, Math.min(maxFling, velocityX));
            super.fling(clamped);
            if (!touching) {
                lastScrollCheckX = getScrollX();
                removeCallbacks(scrollerTask);
                postDelayed(scrollerTask, 90L);
            }
        }
    }
}