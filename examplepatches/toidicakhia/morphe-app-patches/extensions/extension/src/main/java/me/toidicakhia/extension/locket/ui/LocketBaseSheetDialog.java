/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Java / Android API 27+ / Shared bottom-sheet Dialog base unifying lifecycle, insets, animations & swipe-to-dismiss

package me.toidicakhia.extension.locket.ui;

import android.app.Activity;
import android.app.Dialog;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import java.lang.ref.WeakReference;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Shared bottom-sheet {@link Dialog} base handling {@link WeakReference}-guarded host lifecycle
 * checks, unified edge-to-edge system-bar/IME insets, entrance/exit animations, and slop-guarded
 * swipe-to-dismiss.
 */
public abstract class LocketBaseSheetDialog extends Dialog {

    private final WeakReference<Activity> hostActivityRef;
    protected final LocketTheme theme;
    protected final LocketSheetComponents ui;

    protected View backdropView;
    protected View sheetContainer;

    private float dragStartRawY;
    private boolean isDraggingSheet;
    private boolean dismissed;
    private boolean isDismissing;

    protected LocketBaseSheetDialog(Activity hostActivity, LocketTheme theme) {
        super(hostActivity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivityRef = new WeakReference<>(hostActivity);
        this.theme = theme != null ? theme : new LocketTheme(hostActivity);
        this.ui = new LocketSheetComponents(this.theme);
        LocketStrings.setLanguage(LocketSettings.resolveEffectiveLanguage());
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
    }

    /**
     * Returns the host {@link Activity} if still alive (not GC'd, finishing, or destroyed),
     * or {@code null} otherwise.
     */
    protected final Activity getHostActivity() {
        Activity host = hostActivityRef.get();
        if (host == null || host.isFinishing() || host.isDestroyed()) {
            return null;
        }
        return host;
    }

    protected final boolean isHostAlive() {
        return getHostActivity() != null;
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

    protected void onSheetShown() {}

    protected void onShowFailed(RuntimeException error) {}

    protected void onSheetStarted() {}

    protected void onSheetDismissed() {}

    @Override
    public void show() {
        Activity host = getHostActivity();
        if (host == null) {
            return;
        }
        dismissed = false;
        isDismissing = false;
        try {
            super.show();
            LocketUiKit.trackDialogForLifecycle(host, this);
            onSheetShown();
        } catch (RuntimeException error) {
            onShowFailed(error);
            LocketLogger.w(
                    "LocketSheet",
                    getClass().getSimpleName() + " show failed: " + error.getClass().getSimpleName(),
                    error);
        }
    }

    @Override
    public void dismiss() {
        if (dismissed) {
            return;
        }
        dismissed = true;
        isDismissing = true;
        if (sheetContainer != null) {
            sheetContainer.animate().cancel();
        }
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
        onSheetDismissed();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.applyBottomSheetWindowInsets(getWindow(), backdropView, sheetContainer,
                getTopInsetGapPx(), getMinBottomInsetPadPx(), includeImeInsets());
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
            if (sheetContainer == null || isDismissing || dismissed) {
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
                case MotionEvent.ACTION_UP: {
                    if (!isDraggingSheet) {
                        return false;
                    }
                    float dy = Math.max(0f, event.getRawY() - dragStartRawY);
                    isDraggingSheet = false;
                    if (dy >= dismissThreshold) {
                        isDismissing = true;
                        LocketSheetComponents.animateSheetDismiss(sheetContainer, this::dismiss);
                    } else {
                        LocketSheetComponents.animateSheetSnapBack(sheetContainer);
                    }
                    return true;
                }
                case MotionEvent.ACTION_CANCEL: {
                    if (!isDraggingSheet) {
                        return false;
                    }
                    isDraggingSheet = false;
                    LocketSheetComponents.animateSheetSnapBack(sheetContainer);
                    return true;
                }
                default:
                    return false;
            }
        });
    }
}
