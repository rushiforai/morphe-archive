package app.zaxor.extension.instagram;

import android.os.Build;
import android.view.SurfaceControl;

import java.lang.reflect.Method;

/**
 * Out-of-line API 29+ SurfaceControl HDR headroom/brightness bridge so
 * {@link InstagramAppearanceAndSystemHelpers} stays 100% safe to load and verify on minSdk=28.
 */
@SuppressWarnings("unused")
public final class InstagramHdrSurfaceBridge {

    private static volatile boolean resolved;
    private static volatile Method mTxHdrHeadroom;
    private static volatile Method mTxExtBrightness;

    private InstagramHdrSurfaceBridge() {
    }

    private static void ensureResolved() {
        if (resolved) return;
        synchronized (InstagramHdrSurfaceBridge.class) {
            if (resolved) return;
            if (Build.VERSION.SDK_INT >= 29) {
                try {
                    mTxHdrHeadroom = SurfaceControl.Transaction.class.getMethod(
                            "setDesiredHdrHeadroom", SurfaceControl.class, float.class);
                } catch (Throwable ignored) {}
                try {
                    mTxExtBrightness = SurfaceControl.Transaction.class.getMethod(
                            "setExtendedRangeBrightness", SurfaceControl.class, float.class, float.class);
                } catch (Throwable ignored) {}
            }
            resolved = true;
        }
    }

    public static SurfaceControl.Transaction setTransactionDesiredHdrHeadroom(
            SurfaceControl.Transaction tx, SurfaceControl sc, float headroom) {
        if (tx == null || Build.VERSION.SDK_INT < 35) return tx;
        float applied = InstagramSettings.isActive(InstagramPatchFeature.FORCE_SDR_DISPLAY)
                && (headroom == 0.0f || headroom > 1.0f) ? 1.0f : headroom;
        ensureResolved();
        if (mTxHdrHeadroom != null) {
            try {
                Object res = mTxHdrHeadroom.invoke(tx, sc, applied);
                if (res instanceof SurfaceControl.Transaction) {
                    return (SurfaceControl.Transaction) res;
                }
            } catch (Throwable ignored) {}
        }
        return tx;
    }

    public static SurfaceControl.Transaction setTransactionExtendedRangeBrightness(
            SurfaceControl.Transaction tx, SurfaceControl sc, float curRatio, float desiredRatio) {
        if (tx == null || Build.VERSION.SDK_INT < 34) return tx;
        boolean clamp = InstagramSettings.isActive(InstagramPatchFeature.FORCE_SDR_DISPLAY);
        float c = clamp && curRatio > 1.0f ? 1.0f : curRatio;
        float d = clamp && desiredRatio > 1.0f ? 1.0f : desiredRatio;
        ensureResolved();
        if (mTxExtBrightness != null) {
            try {
                Object res = mTxExtBrightness.invoke(tx, sc, c, d);
                if (res instanceof SurfaceControl.Transaction) {
                    return (SurfaceControl.Transaction) res;
                }
            } catch (Throwable ignored) {}
        }
        return tx;
    }
}
