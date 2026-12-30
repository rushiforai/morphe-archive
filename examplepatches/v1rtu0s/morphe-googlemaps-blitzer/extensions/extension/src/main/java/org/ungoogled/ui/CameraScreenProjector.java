package org.ungoogled.ui;

import android.graphics.Rect;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;

/**
 * Overlay geo-to-screen 5-tier projector, Mercator viewport math, map SurfaceView/TextureView
 * discovery, and shared road-pin geometry helpers for MobileCameraOverlay views.
 */
final class CameraScreenProjector {
    private CameraScreenProjector() {}

    private static final int[] SURFACE_LOC_A = new int[2];
    private static final int[] SURFACE_LOC_B = new int[2];
    private static WeakReference<View> cachedMapSurfaceRef = new WeakReference<>(null);

    static void projectViewportPoint(double lat, double lng,
                                     double camLat, double camLng,
                                     float zoom, float bearingDeg, float tiltDeg,
                                     float density, float pivotX, float pivotY, float focalPx,
                                     float[] out) {
        projectViewportPoint(lat, lng, camLat, camLng, zoom, bearingDeg, tiltDeg,
                density, 1.0f, pivotX, pivotY, focalPx, out);
    }

    static void projectViewportPoint(double lat, double lng,
                                     double camLat, double camLng,
                                     float zoom, float bearingDeg, float tiltDeg,
                                     float density, float scaleMul, float pivotX, float pivotY, float focalPx,
                                     float[] out) {
        double worldPx = 256.0 * density * scaleMul * Math.pow(2.0, zoom);
        double u0 = (camLng + 180.0) / 360.0;
        double v0 = mercY(camLat);
        double du = (lng + 180.0) / 360.0 - u0;
        if (du > 0.5) du -= 1.0;
        else if (du < -0.5) du += 1.0;
        double dv = mercY(lat) - v0;
        double dx0 = du * worldPx;
        double dy0 = dv * worldPx;

        double theta = -Math.toRadians(bearingDeg);
        double cosT = Math.cos(theta), sinT = Math.sin(theta);
        double gx = dx0 * cosT - dy0 * sinT;
        double gy = dx0 * sinT + dy0 * cosT;

        if (tiltDeg < 1.2f) {
            out[0] = pivotX + (float) gx;
            out[1] = pivotY + (float) gy;
            out[2] = 1f;
            out[3] = 1f;
            return;
        }

        double alpha = Math.toRadians(Math.min(72.0f, tiltDeg));
        double sinA = Math.sin(alpha);
        double cosA = Math.cos(alpha);
        double ty = -gy; // positive = ahead along heading
        double zCam = focalPx + ty * sinA;
        if (zCam <= focalPx * 0.14) {
            out[0] = pivotX + (float) gx;
            out[1] = pivotY + (float) (gy + focalPx * 0.5);
            out[2] = 0f;
            out[3] = 0f;
            return;
        }
        float scale = (float) (focalPx / zCam);
        out[0] = pivotX + (float) (gx * scale);
        out[1] = pivotY - (float) (ty * cosA * scale);
        out[2] = scale;
        out[3] = 1f;
    }

    static double mercY(double latDeg) {
        double clamped = Math.max(-85.0511, Math.min(85.0511, latDeg));
        return 0.5 - Math.log(Math.tan(Math.PI / 4.0 + Math.toRadians(clamped) * 0.5)) / (2.0 * Math.PI);
    }

    static float roadPinBaseRadiusDp(boolean isPrimary, boolean isNav) {
        float base = isPrimary ? 13.5f : (isNav ? 10.8f : 9.8f);
        return base * MobileSpeedCameras.overlayMarkerScale();
    }

    static float roadPinStemLenDp(boolean isPrimary, boolean isNav) {
        if (isNav) {
            return isPrimary ? 9.5f : 6.0f;
        }
        return isPrimary ? 3.2f : 1.8f;
    }

    static float roadPinHeadOffsetDp(boolean isPrimary, boolean isNav) {
        float baseR = roadPinBaseRadiusDp(isPrimary, isNav);
        float stemLen = roadPinStemLenDp(isPrimary, isNav);
        return stemLen + baseR * 0.85f;
    }

    /** Zero-allocation 5-tier geo-to-screen projector shared by MapSpotlightView & NavRoadMarkersView. */
    static final class ScreenProjector {
        private final double[] affineParams = new double[9];
        private final double[] homParams = new double[11];
        private final float[] nativeXY = new float[2];

        private Object nativeCam;
        private boolean useHom, useAffine, useCtr, useVpFallback, hasTilt;
        private double ctrLat, ctrLng;
        private double worldPx, u0, v0, cosT, sinT, sinA, cosA;
        private float density, scaleMul, pivX, pivY, vpFallbackPivY, activePivY, focalPx, minPersp, maxPersp;

        void prepare(MobileSpeedCameras.MapViewport vp, Rect mapRect, float fallbackDensity,
                     boolean navFallbackPivot, float minPersp, float maxPersp) {
            this.minPersp = minPersp;
            this.maxPersp = maxPersp;
            this.nativeCam = MapsCameraBridge.resolveNativeProjector(vp, mapRect);
            this.useHom = false;
            this.useAffine = false;
            this.useCtr = false;
            this.ctrLat = 0.0;
            this.ctrLng = 0.0;
            if (nativeCam == null) {
                if (vp.tilt >= 1.5f) {
                    useHom = MapsCameraBridge.queryVerifiedTiltedHomography(mapRect, vp, homParams);
                } else {
                    useAffine = MapsCameraBridge.queryVerifiedAffineGeoTransform(mapRect, vp, affineParams);
                    if (!useAffine) {
                        useHom = MapsCameraBridge.queryVerifiedTiltedHomography(mapRect, vp, homParams);
                    }
                }
                if (!useHom && !useAffine) {
                    double[] ctrGeo = MapsCameraBridge.queryCenterPointGeo(mapRect, 16f, vp);
                    if (ctrGeo != null) {
                        ctrLat = ctrGeo[0];
                        ctrLng = ctrGeo[1];
                        useCtr = true;
                    }
                }
            }
            this.useVpFallback = (nativeCam == null && !useHom && !useAffine && !useCtr);
            this.density = vp.density > 0f ? vp.density : fallbackDensity;
            float sm = MapsCameraBridge.lastMeasuredScaleRatio();
            this.scaleMul = (sm < 0.42f || sm > 2.35f) ? 1.0f : sm;
            this.pivX = mapRect.exactCenterX();
            this.pivY = mapRect.exactCenterY();
            this.vpFallbackPivY = navFallbackPivot
                    ? (mapRect.top + mapRect.height() * MapsCameraBridge.navPivotYFrac())
                    : pivY;
            this.focalPx = mapRect.height() * 1.48f;

            if (useCtr || useVpFallback) {
                double camLat = useCtr ? ctrLat : vp.lat;
                double camLng = useCtr ? ctrLng : vp.lng;
                this.activePivY = useCtr ? pivY : vpFallbackPivY;
                this.worldPx = 256.0 * density * scaleMul * Math.pow(2.0, vp.zoom);
                this.u0 = (camLng + 180.0) / 360.0;
                this.v0 = mercY(camLat);
                double theta = -Math.toRadians(vp.bearing);
                this.cosT = Math.cos(theta);
                this.sinT = Math.sin(theta);
                this.hasTilt = vp.tilt >= 1.2f;
                if (this.hasTilt) {
                    double alpha = Math.toRadians(Math.min(72.0f, vp.tilt));
                    this.sinA = Math.sin(alpha);
                    this.cosA = Math.cos(alpha);
                } else {
                    this.sinA = 0.0;
                    this.cosA = 1.0;
                }
            }

            String tier = nativeCam != null ? "nativeGts"
                    : (useHom ? "homography"
                    : (useAffine ? "affine"
                    : (useCtr ? "centerPt" : "vpFallback")));
            float diagX = useAffine ? (float) affineParams[0] : pivX;
            float diagY = useAffine ? (float) affineParams[1] : (useVpFallback ? vpFallbackPivY : pivY);
            MapsCameraBridge.recordProjectionDiag(tier, vp.source, diagX, diagY);
        }

        /** Writes {sx, sy, persp} into outXYP (length >= 3) and returns true when projected in front of camera. */
        boolean project(double lat, double lng, float[] outXYP) {
            outXYP[2] = 1.0f;
            if (nativeCam != null && MapsCameraBridge.projectNativeGeoToScreen(nativeCam, lat, lng, nativeXY)) {
                outXYP[0] = nativeXY[0];
                outXYP[1] = nativeXY[1];
                return true;
            }
            if (useHom && MapsCameraBridge.projectHomography(homParams, lat, lng, nativeXY)) {
                outXYP[0] = nativeXY[0];
                outXYP[1] = nativeXY[1];
                return true;
            }
            if (useAffine) {
                double du = (lng + 180.0) / 360.0 - affineParams[2];
                if (du > 0.5) du -= 1.0; else if (du < -0.5) du += 1.0;
                double dv = mercY(lat) - affineParams[3];
                outXYP[0] = (float) (affineParams[0] + affineParams[4] * du + affineParams[5] * dv);
                outXYP[1] = (float) (affineParams[1] + affineParams[6] * du + affineParams[7] * dv);
                return true;
            }
            if (!useCtr && !useVpFallback) {
                return false;
            }
            double du = (lng + 180.0) / 360.0 - u0;
            if (du > 0.5) du -= 1.0;
            else if (du < -0.5) du += 1.0;
            double dx0 = du * worldPx;
            double dy0 = (mercY(lat) - v0) * worldPx;
            double gx = dx0 * cosT - dy0 * sinT;
            double gy = dx0 * sinT + dy0 * cosT;
            if (!hasTilt) {
                outXYP[0] = pivX + (float) gx;
                outXYP[1] = activePivY + (float) gy;
                outXYP[2] = 1.0f;
                return true;
            }
            double ty = -gy;
            double zCam = focalPx + ty * sinA;
            if (zCam <= focalPx * 0.14) {
                return false;
            }
            float scale = (float) (focalPx / zCam);
            outXYP[0] = pivX + (float) (gx * scale);
            outXYP[1] = activePivY - (float) (ty * cosA * scale);
            outXYP[2] = Math.max(minPersp, Math.min(maxPersp, scale));
            return true;
        }
    }

    static void resolveMapSurfaceRect(ViewGroup decor, View targetView, Rect out) {
        int tw = targetView.getWidth();
        int th = targetView.getHeight();
        out.set(0, 0, tw, th);
        if (decor == null || tw <= 0 || th <= 0) return;
        int minW = Math.round(tw * 0.55f);
        int minH = Math.round(th * 0.40f);
        View best = cachedMapSurfaceRef.get();
        if (best == null || !best.isAttachedToWindow() || best.getVisibility() != View.VISIBLE || !best.isShown()
                || best.getWidth() < minW || best.getHeight() < minH || best.getRootView() != decor) {
            best = findPrimaryMapSurface(decor, minW, minH);
            cachedMapSurfaceRef = new WeakReference<>(best);
        }
        if (best != null && best.getWidth() > 0 && best.getHeight() > 0) {
            best.getLocationOnScreen(SURFACE_LOC_A);
            targetView.getLocationOnScreen(SURFACE_LOC_B);
            int l = SURFACE_LOC_A[0] - SURFACE_LOC_B[0];
            int t = SURFACE_LOC_A[1] - SURFACE_LOC_B[1];
            out.set(l, t, l + best.getWidth(), t + best.getHeight());
        }
    }

    static View findPrimaryMapSurface(View v, int minW, int minH) {
        if (MobileCameraOverlay.isOurOverlayView(v) || v.getVisibility() != View.VISIBLE || !v.isShown()) return null;
        if ((v instanceof SurfaceView || v instanceof TextureView)
                && v.getWidth() >= minW && v.getHeight() >= minH) {
            return v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            View best = null;
            long bestArea = 0L;
            for (int i = 0; i < g.getChildCount(); i++) {
                View cand = findPrimaryMapSurface(g.getChildAt(i), minW, minH);
                if (cand != null) {
                    long area = (long) cand.getWidth() * cand.getHeight();
                    if (area > bestArea) {
                        bestArea = area;
                        best = cand;
                    }
                }
            }
            return best;
        }
        return null;
    }

    static View findPrimaryMapSurfaceAny(View v) {
        if (v == null || MobileCameraOverlay.isOurOverlayView(v)) return null;
        if (v instanceof SurfaceView || v instanceof TextureView) {
            return v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            View best = null;
            long bestArea = -1L;
            for (int i = 0; i < g.getChildCount(); i++) {
                View cand = findPrimaryMapSurfaceAny(g.getChildAt(i));
                if (cand != null) {
                    long area = (long) cand.getWidth() * cand.getHeight();
                    if (area > bestArea) {
                        bestArea = area;
                        best = cand;
                    }
                }
            }
            return best;
        }
        return null;
    }
}
