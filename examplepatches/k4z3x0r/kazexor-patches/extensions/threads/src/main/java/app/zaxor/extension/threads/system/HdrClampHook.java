/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.content.pm.ActivityInfo;
import android.os.Build;
import android.view.SurfaceControl;
import android.view.SurfaceView;
import android.view.Window;

import java.lang.reflect.Method;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * Intercepts all 5 Android HDR boost call sites inside Threads 457+:
 * <ul>
 *   <li>{@code Window.setColorMode(int)} (API 26+)</li>
 *   <li>{@code Window.setDesiredHdrHeadroom(float)} (API 34+)</li>
 *   <li>{@code SurfaceView.setDesiredHdrHeadroom(float)} (API 35+)</li>
 *   <li>{@code SurfaceControl.Transaction.setDesiredHdrHeadroom(SurfaceControl, float)} (API 35+)</li>
 *   <li>{@code SurfaceControl.Transaction.setExtendedRangeBrightness(SurfaceControl, float, float)} (API 34+)</li>
 * </ul>
 * Uses cached reflective dispatch for API 34/35 framework methods so the class verifies cleanly
 * across Android 9 (API 28) through Android 17 (API 37) regardless of compileSdk.
 */
public final class HdrClampHook {
    private static volatile boolean methodsResolved;
    private static volatile Method mWindowSetDesiredHdrHeadroom;
    private static volatile Method mSurfaceViewSetDesiredHdrHeadroom;
    private static volatile Method mTxSetDesiredHdrHeadroom;
    private static volatile Method mTxSetExtendedRangeBrightness;

    private HdrClampHook() {
    }

    public static void setColorMode(Window window, int colorMode) {
        if (window == null) return;
        if (shouldClampHdr() && colorMode != ActivityInfo.COLOR_MODE_DEFAULT) {
            HookStatus.counted(FamilyNames.DISABLE_HDR_BOOST, "Window.setColorMode clamped to SDR");
            window.setColorMode(ActivityInfo.COLOR_MODE_DEFAULT);
            return;
        }
        window.setColorMode(colorMode);
    }

    public static void setWindowDesiredHdrHeadroom(Window window, float headroom) {
        if (window == null || Build.VERSION.SDK_INT < 34) return;
        float applied = headroom;
        if (shouldClampHdr() && (headroom == 0.0f || headroom > 1.0f)) {
            applied = 1.0f;
            HookStatus.counted(FamilyNames.DISABLE_HDR_BOOST, "Window HDR headroom clamped");
        }
        ensureMethods();
        invokeVoid(mWindowSetDesiredHdrHeadroom, window, applied);
    }

    public static void setSurfaceDesiredHdrHeadroom(SurfaceView surfaceView, float headroom) {
        if (surfaceView == null || Build.VERSION.SDK_INT < 35) return;
        float applied = headroom;
        if (shouldClampHdr() && (headroom == 0.0f || headroom > 1.0f)) {
            applied = 1.0f;
            HookStatus.counted(FamilyNames.DISABLE_HDR_BOOST, "SurfaceView HDR headroom clamped");
        }
        ensureMethods();
        invokeVoid(mSurfaceViewSetDesiredHdrHeadroom, surfaceView, applied);
    }

    public static SurfaceControl.Transaction setTransactionDesiredHdrHeadroom(
            SurfaceControl.Transaction tx, SurfaceControl sc, float headroom) {
        if (tx == null) return null;
        if (Build.VERSION.SDK_INT < 35) return tx;
        float applied = headroom;
        if (shouldClampHdr() && (headroom == 0.0f || headroom > 1.0f)) {
            applied = 1.0f;
            HookStatus.counted(FamilyNames.DISABLE_HDR_BOOST, "SurfaceControl HDR headroom clamped");
        }
        ensureMethods();
        Object res = invokeResult(mTxSetDesiredHdrHeadroom, tx, sc, applied);
        return res instanceof SurfaceControl.Transaction ? (SurfaceControl.Transaction) res : tx;
    }

    public static SurfaceControl.Transaction setTransactionExtendedRangeBrightness(
            SurfaceControl.Transaction tx, SurfaceControl sc, float currentBufferRatio, float desiredRatio) {
        if (tx == null) return null;
        if (Build.VERSION.SDK_INT < 34) return tx;
        float appliedCurrent = currentBufferRatio;
        float appliedDesired = desiredRatio;
        if (shouldClampHdr() && (currentBufferRatio > 1.0f || desiredRatio > 1.0f)) {
            appliedCurrent = 1.0f;
            appliedDesired = 1.0f;
            HookStatus.counted(FamilyNames.DISABLE_HDR_BOOST, "SurfaceControl extended brightness clamped");
        }
        ensureMethods();
        Object res = invokeResult(mTxSetExtendedRangeBrightness, tx, sc, appliedCurrent, appliedDesired);
        return res instanceof SurfaceControl.Transaction ? (SurfaceControl.Transaction) res : tx;
    }

    public static boolean shouldClampHdr() {
        try {
            if (!SettingsStatus.disableHdrBoost()) return false;
            HookStatus.invoked(FamilyNames.DISABLE_HDR_BOOST);
            return Utils.settingsReady() && Settings.DISABLE_HDR_BOOST.get();
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DISABLE_HDR_BOOST, "hdr clamp check", t);
            return false;
        }
    }

    private static void ensureMethods() {
        if (methodsResolved) return;
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                try {
                    mWindowSetDesiredHdrHeadroom = Window.class.getMethod("setDesiredHdrHeadroom", float.class);
                } catch (Throwable ignored) {
                }
                try {
                    mTxSetExtendedRangeBrightness = SurfaceControl.Transaction.class.getMethod(
                            "setExtendedRangeBrightness", SurfaceControl.class, float.class, float.class);
                } catch (Throwable ignored) {
                }
            }
            if (Build.VERSION.SDK_INT >= 35) {
                try {
                    mSurfaceViewSetDesiredHdrHeadroom = SurfaceView.class.getMethod("setDesiredHdrHeadroom", float.class);
                } catch (Throwable ignored) {
                }
                try {
                    mTxSetDesiredHdrHeadroom = SurfaceControl.Transaction.class.getMethod(
                            "setDesiredHdrHeadroom", SurfaceControl.class, float.class);
                } catch (Throwable ignored) {
                }
            }
        } finally {
            methodsResolved = true;
        }
    }

    private static void invokeVoid(Method method, Object target, Object... args) {
        if (method == null) return;
        try {
            method.invoke(target, args);
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DISABLE_HDR_BOOST, method.getName(), t);
        }
    }

    private static Object invokeResult(Method method, Object target, Object... args) {
        if (method == null) return target;
        try {
            return method.invoke(target, args);
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.DISABLE_HDR_BOOST, method.getName(), t);
            return target;
        }
    }
}
