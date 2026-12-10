// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketBaseSheetDialog.java
// Java / Android API 26+ / Shared bottom-sheet Dialog base unifying lifecycle, insets, animations & swipe-to-dismiss

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;

/**
 * Shared bottom-sheet {@link Dialog} base handling {@link LocketLifecycle} registration solely in
 * {@link #show()} and {@link #dismiss()} (never {@link #onStop()}, preventing App Lock bypasses),
 * unified edge-to-edge system-bar/IME insets, entrance animation, and slop-guarded swipe-to-dismiss.
 */
abstract class LocketBaseSheetDialog extends Dialog {

    protected final Activity hostActivity;
    protected final LocketTheme theme;
    protected final LocketSheetComponents ui;

    protected View backdropView;
    protected View sheetContainer;

    private float dragStartRawY;
    private boolean isDraggingSheet;

    protected LocketBaseSheetDialog(Activity hostActivity, LocketTheme theme) {
        super(hostActivity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = hostActivity;
        this.theme = theme != null ? theme : new LocketTheme(hostActivity);
        this.ui = new LocketSheetComponents(this.theme);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
    }

    protected int getTopInsetGapPx() {
        return theme.dp(24);
    }

    protected int getMinBottomInsetPadPx() {
        return 0;
    }

    protected boolean includeImeInsets() {
        return true;
    }

    protected float getEntranceOffsetPx() {
        return theme.dp(48);
    }

    protected long getEntranceDurationMs() {
        return 190L;
    }

    protected int getSwipeDismissThresholdPx() {
        return theme.dp(96);
    }

    protected void onSheetShown() {
    }

    protected void onShowFailed(RuntimeException error) {
    }

    protected void onSheetStarted() {
    }

    protected void onSheetDismissed() {
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            LocketLifecycle.registerDialog(this);
            onSheetShown();
        } catch (RuntimeException t) {
            LocketLifecycle.unregisterDialog(this);
            onShowFailed(t);
            LocketPatchesLogger.warn("Dialog", getClass().getSimpleName() + " show failed: " + t.getClass().getSimpleName());
        }
    }

    @Override
    public void dismiss() {
        LocketLifecycle.unregisterDialog(this);
        onSheetDismissed();
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.applyBottomSheetWindowInsets(
                getWindow(),
                backdropView,
                sheetContainer,
                getTopInsetGapPx(),
                getMinBottomInsetPadPx(),
                includeImeInsets()
        );
        LocketSheetComponents.animateSheetEntrance(sheetContainer, getEntranceOffsetPx(), getEntranceDurationMs());
        onSheetStarted();
    }

    protected final void attachSwipeToDismiss(View handle) {
        if (handle == null) {
            return;
        }
        final int touchSlop = theme.dp(6);
        final int dismissThreshold = getSwipeDismissThresholdPx();
        handle.setOnTouchListener((v, event) -> {
            if (sheetContainer == null) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragStartRawY = event.getRawY();
                    isDraggingSheet = false;
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    float dy = event.getRawY() - dragStartRawY;
                    if (dy > touchSlop) {
                        isDraggingSheet = true;
                    }
                    if (isDraggingSheet) {
                        sheetContainer.setTranslationY(Math.max(0f, dy));
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (!isDraggingSheet) {
                        return false;
                    }
                    float dy = Math.max(0f, event.getRawY() - dragStartRawY);
                    isDraggingSheet = false;
                    if (dy >= dismissThreshold) {
                        LocketSheetComponents.animateSheetDismiss(sheetContainer, this::dismiss);
                    } else {
                        LocketSheetComponents.animateSheetSnapBack(sheetContainer);
                    }
                    return true;
                }
                default:
                    return false;
            }
        });
    }
}
