package app.bin0culars.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

final class PostSheetDragLayout extends FrameLayout {

    private final View sheet;
    private final View pill;
    private final int touchSlop;
    private final int topDragZonePx;
    private final float dismissVelocityPxPerSec;
    private final int[] locationBuffer = new int[2];

    private VelocityTracker velocityTracker;
    private float downX;
    private float downY;
    private float downRawX;
    private float downRawY;
    private boolean isDragging;
    private boolean ignoreGesture;

    PostSheetDragLayout(Context context, View sheet) {
        super(context);
        this.sheet = sheet;

        float density = context.getResources().getDisplayMetrics().density;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.topDragZonePx = Math.round(72f * density);
        this.dismissVelocityPxPerSec = 1000f * density;

        this.pill = new View(context);
        LayoutParams pillLp = new LayoutParams(
                Math.round(36f * density),
                Math.round(4f * density),
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        pillLp.topMargin = Math.round(8f * density);

        int textColorSecondary = resolveColor(context, android.R.attr.textColorSecondary);
        int baseAlpha = Color.alpha(textColorSecondary);
        int alpha = Math.round((baseAlpha != 0 ? baseAlpha : 255) * 0.45f);
        int pillColor = Color.argb(
                alpha,
                Color.red(textColorSecondary),
                Color.green(textColorSecondary),
                Color.blue(textColorSecondary));

        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setShape(GradientDrawable.RECTANGLE);
        pillBg.setCornerRadius(2f * density);
        pillBg.setColor(pillColor);

        pill.setBackground(pillBg);
        pill.setElevation(4f * density);
        pill.setClickable(false);
        pill.setFocusable(false);
        pill.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        addView(pill, pillLp);
    }

    @Override
    public void onViewAdded(View child) {
        super.onViewAdded(child);
        if (pill != null && child != pill) {
            pill.bringToFront();
        }
    }

    @Override
    public WindowInsets dispatchApplyWindowInsets(WindowInsets insets) {
        if (insets == null) {
            return super.dispatchApplyWindowInsets(null);
        }
        // Root already pads for the status bar, so strip top inset before the post toolbar sees it.
        WindowInsets stripped = insets.replaceSystemWindowInsets(
                insets.getSystemWindowInsetLeft(),
                0,
                insets.getSystemWindowInsetRight(),
                insets.getSystemWindowInsetBottom());
        return super.dispatchApplyWindowInsets(stripped);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (ev.getPointerCount() > 1) {
            ignoreGesture = true;
            recycleVelocityTracker();
            return false;
        }

        switch (action) {
            case MotionEvent.ACTION_DOWN:
                isDragging = false;
                ignoreGesture = false;
                downX = ev.getX();
                downY = ev.getY();
                downRawX = ev.getRawX();
                downRawY = ev.getRawY();
                recycleVelocityTracker();
                trackMovement(ev);
                return false;

            case MotionEvent.ACTION_MOVE:
                if (ignoreGesture) {
                    return false;
                }
                if (isDragging) {
                    return true;
                }
                trackMovement(ev);
                if (shouldStartDrag(ev)) {
                    startDrag();
                    return true;
                }
                return false;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isDragging = false;
                ignoreGesture = false;
                recycleVelocityTracker();
                return false;

            default:
                return false;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (ev.getPointerCount() > 1) {
            return isDragging;
        }

        switch (action) {
            case MotionEvent.ACTION_DOWN:
                isDragging = false;
                ignoreGesture = false;
                downX = ev.getX();
                downY = ev.getY();
                downRawX = ev.getRawX();
                downRawY = ev.getRawY();
                recycleVelocityTracker();
                trackMovement(ev);
                return true;

            case MotionEvent.ACTION_MOVE:
                if (ignoreGesture) {
                    return false;
                }
                trackMovement(ev);
                if (!isDragging && shouldStartDrag(ev)) {
                    startDrag();
                }
                if (isDragging) {
                    float translation = Math.max(0f, ev.getRawY() - downRawY - touchSlop);
                    sheet.setTranslationY(translation);
                    return true;
                }
                return false;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (isDragging) {
                    finishDrag();
                    return true;
                }
                ignoreGesture = false;
                recycleVelocityTracker();
                return false;

            default:
                return false;
        }
    }

    private boolean shouldStartDrag(MotionEvent ev) {
        float dy = ev.getY() - downY;
        float dx = Math.abs(ev.getX() - downX);
        if (dy <= touchSlop || dy <= 1.5f * dx) {
            return false;
        }
        return downY <= topDragZonePx || !canChildScrollUp(this, downRawX, downRawY);
    }

    private void startDrag() {
        isDragging = true;
        sheet.animate().cancel();
        ViewParent parent = getParent();
        if (parent != null) {
            parent.requestDisallowInterceptTouchEvent(true);
        }
    }

    private void finishDrag() {
        isDragging = false;
        float velocityY = 0f;
        if (velocityTracker != null) {
            velocityTracker.computeCurrentVelocity(1000);
            velocityY = velocityTracker.getYVelocity();
        }
        recycleVelocityTracker();

        int sheetHeight = sheet.getHeight();
        boolean shouldDismiss = (sheetHeight > 0 && sheet.getTranslationY() > sheetHeight * 0.25f)
                || velocityY > dismissVelocityPxPerSec;
        if (shouldDismiss) {
            dismissAnimated();
        } else {
            sheet.animate()
                    .translationY(0f)
                    .setDuration(200)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    void dismissAnimated() {
        sheet.animate().cancel();
        int sheetHeight = sheet.getHeight();
        if (sheetHeight > 0) {
            float remaining = sheetHeight - sheet.getTranslationY();
            long duration = Math.max(120L, (long) (220 * remaining / sheetHeight));
            sheet.animate()
                    .translationY(sheetHeight)
                    .setDuration(duration)
                    .setInterpolator(new DecelerateInterpolator())
                    .withEndAction(() -> {
                        // Hide before Reddit's own close animation resets translationY back to 0.
                        sheet.setVisibility(View.INVISIBLE);
                        dismissSheet();
                    })
                    .start();
        } else {
            dismissSheet();
        }
    }

    static Activity findActivity(Context context) {
        Context ctx = context;
        while (ctx instanceof ContextWrapper) {
            if (ctx instanceof Activity) {
                return (Activity) ctx;
            }
            Context base = ((ContextWrapper) ctx).getBaseContext();
            if (base == ctx) {
                break;
            }
            ctx = base;
        }
        return null;
    }

    private void dismissSheet() {
        Activity activity = findActivity(getContext());
        if (activity != null) {
            activity.onBackPressed();
        }
    }

    private void trackMovement(MotionEvent ev) {
        if (velocityTracker == null) {
            velocityTracker = VelocityTracker.obtain();
        }
        // Offset to screen coordinates so sheet translation does not cancel out finger velocity.
        MotionEvent rawEvent = MotionEvent.obtain(ev);
        rawEvent.offsetLocation(ev.getRawX() - ev.getX(), ev.getRawY() - ev.getY());
        velocityTracker.addMovement(rawEvent);
        rawEvent.recycle();
    }

    private void recycleVelocityTracker() {
        if (velocityTracker != null) {
            velocityTracker.recycle();
            velocityTracker = null;
        }
    }

    private boolean canChildScrollUp(View view, float rawX, float rawY) {
        if (view.getVisibility() != View.VISIBLE) {
            return false;
        }
        if (view != this) {
            view.getLocationOnScreen(locationBuffer);
            int left = locationBuffer[0];
            int top = locationBuffer[1];
            int right = left + view.getWidth();
            int bottom = top + view.getHeight();
            if (rawX < left || rawX >= right || rawY < top || rawY >= bottom) {
                return false;
            }
            if (view.canScrollVertically(-1)) {
                return true;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                if (canChildScrollUp(group.getChildAt(i), rawX, rawY)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int resolveColor(Context context, int attr) {
        TypedValue typedValue = new TypedValue();
        if (context.getTheme().resolveAttribute(attr, typedValue, true)) {
            if (typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return typedValue.data;
            }
            if (typedValue.resourceId != 0) {
                try {
                    return context.getColor(typedValue.resourceId);
                } catch (Throwable ignored) {
                }
            }
        }
        return 0;
    }
}
