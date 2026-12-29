package org.ungoogled.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;

/** Pure-Canvas V2 renderer: 2D heading-up map snapshot (156 dp) with route overlay and live vehicle puck. */
final class TurnPreviewMapRenderer {
    static final int TILES_READY = 0;
    static final int TILES_LOADING = 1;
    static final int TILES_FAILED = 2;
    static final int TILES_PARTIAL_READY = 3;

    private static final float BASE_WIDTH_DP = 156f;
    private static final int MAX_TILES = 16;
    private static final int MAX_RAW_VERTS = 160;
    private static final int MAX_DISP_VERTS = 192;
    private static final int GROUND_DAY = 0xFFD6DEE6;
    private static final int GROUND_NIGHT = 0xFF1B2028;
    private static final int ROUTE_CASING_DAY = 0xFF0B47A1;
    private static final int ROUTE_CASING_NIGHT = 0xFF092E6E;
    private static final int ROUTE_DAY = 0xFF1A73E8;
    private static final int ROUTE_NIGHT = 0xFF4D90FE;
    private static final int ROUTE_DRIVEN_CASING_DAY = 0xFF6E7781;
    private static final int ROUTE_DRIVEN_CASING_NIGHT = 0xFF323A44;
    private static final int ROUTE_DRIVEN_DAY = 0xFFA8B1BA;
    private static final int ROUTE_DRIVEN_NIGHT = 0xFF747D87;
    private static final int PIN_RED = 0xFFEA4335;
    private static final int PIN_INNER = 0xFFB31412;
    private static final int DIVIDER = 0x26FFFFFF;
    private static final int SHADOW = 0x38000000;

    static final float MIN_SPEED_MPS = 4.5f;
    static final float MAX_SPEED_MPS = 25.0f;
    static final float DEFAULT_SPEED_MPS = 10.0f;
    static final long EXIT_ARM_MS = 1800L;
    static final long EXIT_EXTRA_MS = 600L;
    static final long EXIT_MIN_URGENT_MS = 350L;
    static final long FADE_MS = 280L;

    static float interpolateDistM(float fromM, float toM, long elapsedMs, long durationMs) {
        float t = clampF((float) elapsedMs / (float) Math.max(1L, durationMs), 0f, 1f);
        return fromM + (toM - fromM) * t;
    }

    static float updateSpeedEma(float currentMps, float prevDistM, float nextDistM, float dtSec) {
        float current = clampF(currentMps, MIN_SPEED_MPS, MAX_SPEED_MPS);
        if (!Float.isFinite(dtSec) || dtSec < 0.15f || dtSec > 3.5f) return current;
        float inst = (prevDistM - nextDistM) / dtSec;
        if (inst < 1.5f || inst > 35f) return current;
        return clampF(current * 0.6f + inst * 0.4f, MIN_SPEED_MPS, MAX_SPEED_MPS);
    }

    static long computeExitArmTargetMs(int nextStepDistM, float speedMps) {
        float sp = clampF(speedMps, MIN_SPEED_MPS, MAX_SPEED_MPS);
        if (nextStepDistM <= 0 || nextStepDistM >= 60) return EXIT_ARM_MS;
        long urgentCap = Math.round(((nextStepDistM * 0.35f) / sp) * 1000f);
        return Math.max(EXIT_MIN_URGENT_MS, Math.min(EXIT_ARM_MS, urgentCap));
    }

    static long computeExitExtraWaitMs(int nextStepDistM) {
        return (nextStepDistM > 0 && nextStepDistM < 60) ? 200L : EXIT_EXTRA_MS;
    }

    static boolean isExitCleared(TurnPreviewData.MapPreview map, float currentDistM) {
        if (map == null || map.polyCount <= 0) return true;
        int aIdx = clampI(map.anchorIdx, 0, map.polyCount - 1);
        int eIdx = clampI(map.exitIdx, aIdx, map.polyCount - 1);
        float vehCum = map.polyCumM[aIdx] - currentDistM;
        float clearCum = map.polyCumM[eIdx] - 0.5f;
        if (aIdx == eIdx && (map.maneuver == TurnPreviewData.M_UTURN_LEFT
                || map.maneuver == TurnPreviewData.M_UTURN_RIGHT)) {
            clearCum = map.polyCumM[eIdx] + 4.0f;
        }
        return vehCum >= clearCum;
    }

    static final float CHEVRON_CURB_DIST_DP = 3.5f;
    static final double CHEVRON_MAX_TURN_RAD = 1.05;

    static float resolveDrivenStartS(float upcomingFrom, boolean startInPadded, boolean isExiting,
            float minTrailPx) {
        if (upcomingFrom <= minTrailPx || (!startInPadded && !isExiting)) {
            return upcomingFrom;
        }
        return 0f;
    }

    static boolean shouldSuppressChevron(double dA) {
        return Math.abs(dA) > CHEVRON_MAX_TURN_RAD;
    }

    static int classifyTileStatesWithCoarse(int total, int crispHits, int crispLoading,
            int crispFocusState, int effectiveHits, int anyLoading,
            boolean effectiveFocusHit, boolean focusHardFailed) {
        if (total <= 0) return TILES_FAILED;
        if (crispHits >= total) return TILES_READY;
        if (crispFocusState == TurnPreviewTileStore.STATE_HIT && crispHits * 2 >= total) {
            return crispLoading == 0 ? TILES_READY : TILES_PARTIAL_READY;
        }
        if (effectiveFocusHit && effectiveHits * 2 >= total) {
            return anyLoading > 0 ? TILES_PARTIAL_READY : TILES_READY;
        }
        if (focusHardFailed || (anyLoading == 0 && effectiveHits * 2 < total)) {
            return TILES_FAILED;
        }
        return TILES_LOADING;
    }

    static boolean tileIntersectsRotatedRect(double u0, double v0, double tileSize,
            double cosB, double sinB, float halfW, float topDy, float botDy) {
        double u1 = u0 + tileSize;
        double v1 = v0 + tileSize;
        double dx00 = u0 * cosB + v0 * sinB;
        double dy00 = -u0 * sinB + v0 * cosB;
        double dx10 = u1 * cosB + v0 * sinB;
        double dy10 = -u1 * sinB + v0 * cosB;
        double dx01 = u0 * cosB + v1 * sinB;
        double dy01 = -u0 * sinB + v1 * cosB;
        double dx11 = u1 * cosB + v1 * sinB;
        double dy11 = -u1 * sinB + v1 * cosB;
        double minDx = Math.min(Math.min(dx00, dx10), Math.min(dx01, dx11));
        double maxDx = Math.max(Math.max(dx00, dx10), Math.max(dx01, dx11));
        double minDy = Math.min(Math.min(dy00, dy10), Math.min(dy01, dy11));
        double maxDy = Math.max(Math.max(dy00, dy10), Math.max(dy01, dy11));
        return maxDx > -halfW - 1.0 && minDx < halfW + 1.0
                && maxDy > topDy - 1.0 && minDy < botDy + 1.0;
    }

    static int evaluatePlan(TilePlan plan, boolean mapNight, TurnPreviewTileStore store) {
        if (plan == null || plan.visCount <= 0 || store == null) return TILES_FAILED;
        int crispRamHits = 0;
        int crispKnownLocal = 0;
        boolean focusRamHit = false;
        boolean focusKnownLocal = false;
        for (int i = 0; i < plan.visCount; i++) {
            boolean ramHit = store.peek(plan.zInt, plan.visWrappedTx[i], plan.visTy[i], mapNight) != null;
            boolean knownLocal = ramHit
                    || store.isKnownOnDisk(plan.zInt, plan.visWrappedTx[i], plan.visTy[i], mapNight, false);
            if (ramHit) crispRamHits++;
            if (knownLocal) crispKnownLocal++;
            if (i == 0) {
                focusRamHit = ramHit;
                focusKnownLocal = knownLocal;
            }
        }
        if (crispRamHits >= plan.visCount) return TILES_READY;
        int coarseLoading = 0;
        if (plan.zInt > 1 && !(focusRamHit && crispRamHits * 2 >= plan.visCount)) {
            boolean needCoarseNetwork = !(focusKnownLocal && crispKnownLocal * 2 >= plan.visCount);
            for (int p = 0; p < plan.coarseCount; p++) {
                if (store.peekCoarse(plan.zInt - 1, plan.coarseWrappedPtx[p],
                        plan.coarsePty[p], mapNight) != null) {
                    plan.coarseStates[p] = TurnPreviewTileStore.STATE_HIT;
                } else if (needCoarseNetwork) {
                    int st = store.request(plan.zInt - 1, plan.coarseWrappedPtx[p],
                            plan.coarsePty[p], mapNight, true,
                            TurnPreviewTileStore.PRIO_COARSE + p, 0L);
                    plan.coarseStates[p] = st;
                    if (st == TurnPreviewTileStore.STATE_LOADING) coarseLoading++;
                } else {
                    plan.coarseStates[p] = -1;
                }
            }
        }
        int crispHits = 0;
        int crispLoading = 0;
        int crispFocusState = TurnPreviewTileStore.STATE_LOADING;
        for (int i = 0; i < plan.visCount; i++) {
            int priority = i == 0 ? TurnPreviewTileStore.PRIO_CURRENT_FOCUS
                    : TurnPreviewTileStore.PRIO_CURRENT_BASE + i;
            int st = store.request(plan.zInt, plan.visWrappedTx[i], plan.visTy[i], mapNight,
                    false, priority, 0L);
            plan.crispStates[i] = st;
            if (i == 0) crispFocusState = st;
            if (st == TurnPreviewTileStore.STATE_HIT) crispHits++;
            else if (st == TurnPreviewTileStore.STATE_LOADING) crispLoading++;
        }
        int effectiveHits = 0;
        boolean effectiveFocusHit = false;
        for (int i = 0; i < plan.visCount; i++) {
            int p = plan.visCoarseIdx[i];
            boolean hit = plan.crispStates[i] == TurnPreviewTileStore.STATE_HIT
                    || (p >= 0 && p < plan.coarseCount
                    && plan.coarseStates[p] == TurnPreviewTileStore.STATE_HIT);
            if (hit) {
                effectiveHits++;
                if (i == 0) effectiveFocusHit = true;
            }
        }
        int p0 = plan.visCount > 0 ? plan.visCoarseIdx[0] : -1;
        int p0State = (p0 >= 0 && p0 < plan.coarseCount) ? plan.coarseStates[p0] : -1;
        boolean focusHardFailed = !effectiveFocusHit
                && plan.crispStates[0] == TurnPreviewTileStore.STATE_FAILED
                && (p0State == TurnPreviewTileStore.STATE_FAILED || p0State == -1);
        int anyLoading = crispLoading + coarseLoading;
        return classifyTileStatesWithCoarse(plan.visCount, crispHits, crispLoading,
                crispFocusState, effectiveHits, anyLoading, effectiveFocusHit, focusHardFailed);
    }

    static void prewarm(TurnPreviewData.MapPreview map, float cardW, float density,
            boolean mapNight, boolean isCurrent, int priorityBase, long validGen,
            TurnPreviewTileStore store) {
        if (map == null || cardW <= 0f || density <= 0f || store == null) return;
        TilePlan plan = new TilePlan();
        plan.compute(map, cardW, density);
        if (plan.visCount <= 0) return;
        if (isCurrent) {
            evaluatePlan(plan, mapNight, store);
            return;
        }
        for (int i = 0; i < plan.visCount; i++) {
            store.request(plan.zInt, plan.visWrappedTx[i], plan.visTy[i], mapNight,
                    false, priorityBase + i, validGen);
        }
    }

    static final class TilePlan {
        int zInt;
        double focusWx;
        double focusWy;
        double metersPerWorld;
        double tileSizePx;
        float pxPerM;
        int visCount;
        final int[] visTx = new int[MAX_TILES];
        final int[] visTy = new int[MAX_TILES];
        final int[] visWrappedTx = new int[MAX_TILES];
        final float[] visDistSq = new float[MAX_TILES];
        final int[] visCoarseIdx = new int[MAX_TILES];
        final int[] crispStates = new int[MAX_TILES];
        int coarseCount;
        final int[] coarsePtx = new int[MAX_TILES];
        final int[] coarsePty = new int[MAX_TILES];
        final int[] coarseWrappedPtx = new int[MAX_TILES];
        final int[] coarseStates = new int[MAX_TILES];

        void compute(TurnPreviewData.MapPreview map, float cardW, float densityF) {
            visCount = 0;
            coarseCount = 0;
            if (map == null || cardW <= 0f) return;
            float dens = densityF > 0f ? densityF : 1f;
            float mapH = Math.max(1f, Math.round(cardW * 0.87f));
            metersPerWorld = TurnPreviewData.metersPerWorld(map.focusY);
            focusWx = TurnPreviewData.worldFracX(map.focusX);
            focusWy = TurnPreviewData.worldFracY(map.focusY);
            pxPerM = cardW / Math.max(1f, map.spanMeters);
            float mapWDp = cardW / dens;
            double zFrac = Math.log((metersPerWorld / Math.max(1f, map.spanMeters))
                    * (mapWDp / 256.0)) / Math.log(2.0);
            int z = (int) Math.round(zFrac);
            if (z < 14) z = 14;
            if (z > 19) z = 19;
            zInt = z;
            tileSizePx = (metersPerWorld / (double) (1 << zInt)) * pxPerM;
            int totalVisible = collectVisible(map, cardW, mapH);
            while (totalVisible > MAX_TILES && zInt > 14) {
                zInt--;
                tileSizePx = (metersPerWorld / (double) (1 << zInt)) * pxPerM;
                totalVisible = collectVisible(map, cardW, mapH);
            }
            sortFocusFirst();
            buildCoarseParents();
        }

        private int collectVisible(TurnPreviewData.MapPreview map, float mapW, float mapH) {
            visCount = 0;
            int totalVisible = 0;
            int nTiles = 1 << zInt;
            double rad = Math.toRadians(map.bearingDeg);
            double sinB = Math.sin(rad);
            double cosB = Math.cos(rad);
            float halfW = mapW * 0.5f;
            float topDy = -map.anchorYFrac * mapH;
            float botDy = (1f - map.anchorYFrac) * mapH;
            double denom = nTiles * tileSizePx;
            double minWx = Double.MAX_VALUE;
            double maxWx = -Double.MAX_VALUE;
            double minWy = Double.MAX_VALUE;
            double maxWy = -Double.MAX_VALUE;
            for (int c = 0; c < 4; c++) {
                float dxPx = (c == 0 || c == 3) ? -halfW : halfW;
                float dyPx = (c < 2) ? topDy : botDy;
                double uPx = dxPx * cosB - dyPx * sinB;
                double vPx = dxPx * sinB + dyPx * cosB;
                double wx = focusWx + uPx / denom;
                double wy = focusWy + vPx / denom;
                if (wx < minWx) minWx = wx;
                if (wx > maxWx) maxWx = wx;
                if (wy < minWy) minWy = wy;
                if (wy > maxWy) maxWy = wy;
            }
            int minTx = (int) Math.floor(minWx * nTiles);
            int maxTx = (int) Math.floor(maxWx * nTiles);
            int minTy = Math.max(0, (int) Math.floor(minWy * nTiles));
            int maxTy = Math.min(nTiles - 1, (int) Math.floor(maxWy * nTiles));
            if (maxTx < minTx) maxTx = minTx;
            if (maxTy < minTy) maxTy = minTy;
            int focusTileTx = (int) Math.floor(focusWx * nTiles);
            int focusTileTy = clampI((int) Math.floor(focusWy * nTiles), 0, nTiles - 1);
            double fxPx = focusWx * nTiles * tileSizePx;
            double fyPx = focusWy * nTiles * tileSizePx;
            for (int ty = minTy; ty <= maxTy; ty++) {
                for (int tx = minTx; tx <= maxTx; tx++) {
                    boolean isFocus = tx == focusTileTx && ty == focusTileTy;
                    if (!isFocus) {
                        double u0 = tx * tileSizePx - fxPx;
                        double v0 = ty * tileSizePx - fyPx;
                        if (!tileIntersectsRotatedRect(u0, v0, tileSizePx, cosB, sinB,
                                halfW, topDy, botDy)) {
                            continue;
                        }
                    }
                    totalVisible++;
                    if (visCount < MAX_TILES) {
                        int idx = visCount++;
                        visTx[idx] = tx;
                        visTy[idx] = ty;
                        visWrappedTx[idx] = Math.floorMod(tx, nTiles);
                        if (isFocus) {
                            visDistSq[idx] = -1f;
                        } else {
                            double cx = (tx + 0.5) * tileSizePx - fxPx;
                            double cy = (ty + 0.5) * tileSizePx - fyPx;
                            visDistSq[idx] = (float) (cx * cx + cy * cy);
                        }
                    } else if (isFocus) {
                        visTx[0] = tx;
                        visTy[0] = ty;
                        visWrappedTx[0] = Math.floorMod(tx, nTiles);
                        visDistSq[0] = -1f;
                    }
                }
            }
            return totalVisible;
        }

        private void sortFocusFirst() {
            for (int i = 1; i < visCount; i++) {
                float d = visDistSq[i];
                int tx = visTx[i];
                int ty = visTy[i];
                int wtx = visWrappedTx[i];
                int j = i - 1;
                while (j >= 0 && visDistSq[j] > d) {
                    visDistSq[j + 1] = visDistSq[j];
                    visTx[j + 1] = visTx[j];
                    visTy[j + 1] = visTy[j];
                    visWrappedTx[j + 1] = visWrappedTx[j];
                    j--;
                }
                visDistSq[j + 1] = d;
                visTx[j + 1] = tx;
                visTy[j + 1] = ty;
                visWrappedTx[j + 1] = wtx;
            }
        }

        private void buildCoarseParents() {
            coarseCount = 0;
            for (int i = 0; i < MAX_TILES; i++) {
                visCoarseIdx[i] = -1;
                crispStates[i] = TurnPreviewTileStore.STATE_LOADING;
                coarseStates[i] = -1;
            }
            if (zInt <= 1 || visCount <= 0) return;
            int nTiles = 1 << zInt;
            int parentTiles = Math.max(1, nTiles >> 1);
            for (int i = 0; i < visCount; i++) {
                int ptx = Math.floorDiv(visTx[i], 2);
                int pty = Math.floorDiv(visTy[i], 2);
                int found = -1;
                for (int p = 0; p < coarseCount; p++) {
                    if (coarsePtx[p] == ptx && coarsePty[p] == pty) { found = p; break; }
                }
                if (found < 0 && coarseCount < MAX_TILES) {
                    found = coarseCount++;
                    coarsePtx[found] = ptx;
                    coarsePty[found] = pty;
                    coarseWrappedPtx[found] = Math.floorMod(ptx, parentTiles);
                    coarseStates[found] = -1;
                }
                visCoarseIdx[i] = found;
            }
        }
    }

    static float mapShapedUturnVehDispS(float vehCum, float startCum, float routeEndCum,
            float anchorS, float exitS, float dispAnchorS, float dispExitS,
            float dispTotalS, float pxPerM) {
        float archSpanM = Math.max(0f, exitS - anchorS);
        float visualArchM = pxPerM > 0.01f ? (dispExitS - dispAnchorS) / pxPerM : 8f;
        float vStart = anchorS;
        float vEnd = exitS;
        if (archSpanM < visualArchM) {
            float targetSpanM = clampF(visualArchM, 6f, 16f);
            float padM = Math.max(0f, (targetSpanM - archSpanM) * 0.5f);
            vStart = Math.max(startCum, anchorS - padM);
            vEnd = Math.min(routeEndCum, exitS + padM);
        }
        if (vehCum <= vStart) {
            float inSpan = vStart - startCum;
            float fIn = inSpan > 0.01f ? clampF((vehCum - startCum) / inSpan, 0f, 1f) : 1f;
            return dispAnchorS * fIn;
        } else if (vehCum >= vEnd) {
            float outSpan = routeEndCum - vEnd;
            float fOut = outSpan > 0.01f ? clampF((vehCum - vEnd) / outSpan, 0f, 1f) : 1f;
            return dispExitS + (dispTotalS - dispExitS) * fOut;
        } else {
            float span = vEnd - vStart;
            float fArc = span > 0.01f ? clampF((vehCum - vStart) / span, 0f, 1f) : 0.5f;
            return dispAnchorS + (dispExitS - dispAnchorS) * fArc;
        }
    }

    static boolean shouldTrimUturnVertex(float qy, float yClip, float distFromApexM,
            float shiftedX, float cx, float maxDx) {
        return qy <= yClip && (distFromApexM <= 20f || Math.abs(shiftedX - cx) <= maxDx);
    }

    private static float minDistSqToPolyline(float x, float y, float[] dispX, float[] dispY,
            int dispCount, float[] outNearXY) {
        float bestD2 = Float.MAX_VALUE;
        float nearX = x;
        float nearY = y;
        for (int i = 1; i < dispCount; i++) {
            float ax = dispX[i - 1], ay = dispY[i - 1];
            float vx = dispX[i] - ax, vy = dispY[i] - ay;
            float len2 = vx * vx + vy * vy;
            float t = len2 > 1e-9f ? clampF(((x - ax) * vx + (y - ay) * vy) / len2, 0f, 1f) : 0f;
            float px = ax + vx * t, py = ay + vy * t;
            float dx = x - px, dy = y - py;
            float d2 = dx * dx + dy * dy;
            if (d2 < bestD2) {
                bestD2 = d2;
                nearX = px;
                nearY = py;
            }
        }
        if (outNearXY != null) {
            outNearXY[0] = nearX;
            outNearXY[1] = nearY;
        }
        return bestD2;
    }

    static void nudgeBadgeOffRoute(float bx, float by, float[] dispX, float[] dispY, int dispCount,
            float minClearance, float maxNudge, float left, float top, float right, float bottom,
            float[] outXY) {
        float bestD2 = minDistSqToPolyline(bx, by, dispX, dispY, dispCount, outXY);
        float nearX = outXY[0];
        float nearY = outXY[1];
        float bx2 = bx, by2 = by;
        float d = (float) Math.sqrt(bestD2);
        if (dispCount >= 2 && d < minClearance && d > 1e-3f) {
            float toNearX = (nearX - bx) / d;
            float toNearY = (nearY - by) / d;
            float searchR2 = (minClearance * 2.2f) * (minClearance * 2.2f);
            boolean wrapped = false;
            // Don't push a badge centered inside a curved roundabout ring toward an opposite arc gap.
            for (int i = 1; i < dispCount; i++) {
                float ax = dispX[i - 1], ay = dispY[i - 1];
                float vx = dispX[i] - ax, vy = dispY[i] - ay;
                float len2 = vx * vx + vy * vy;
                float t = len2 > 1e-9f ? clampF(((bx - ax) * vx + (by - ay) * vy) / len2, 0f, 1f) : 0f;
                float rx = (ax + vx * t) - bx;
                float ry = (ay + vy * t) - by;
                float r2 = rx * rx + ry * ry;
                if (r2 > 1e-6f && r2 <= searchR2) {
                    float r = (float) Math.sqrt(r2);
                    float dot = (rx / r) * toNearX + (ry / r) * toNearY;
                    if (dot <= -0.35f) {
                        wrapped = true;
                        break;
                    }
                }
            }
            if (!wrapped) {
                float push = Math.min(maxNudge, minClearance - d);
                float candX = bx - toNearX * push;
                float candY = by - toNearY * push;
                float candD2 = minDistSqToPolyline(candX, candY, dispX, dispY, dispCount, null);
                if ((float) Math.sqrt(candD2) > d + 0.5f) {
                    bx2 = candX;
                    by2 = candY;
                }
            }
        }
        if (right > left) bx2 = clampF(bx2, left, right);
        if (bottom > top) by2 = clampF(by2, top, bottom);
        outXY[0] = bx2;
        outXY[1] = by2;
    }

    static int resolveV2BorderColor(boolean uiNight, boolean mapNight) {
        if (uiNight == mapNight) {
            return uiNight ? TurnPreviewRenderer.CARD_BORDER_NIGHT : TurnPreviewRenderer.CARD_BORDER_DAY;
        }
        return uiNight ? 0x42000000 : 0x47FFFFFF;
    }

    static int resolveV2DividerColor(boolean uiNight, boolean mapNight) {
        if (uiNight == mapNight) return DIVIDER;
        return uiNight ? 0x59000000 : 0x40FFFFFF;
    }

    static boolean drawViewContentScaled(Canvas canvas, View view, float x, float y, float size) {
        if (canvas == null || view == null || view.getVisibility() != View.VISIBLE
                || view.getWidth() <= 0 || view.getHeight() <= 0 || size <= 0f) {
            return false;
        }
        if (view instanceof android.widget.ImageView
                && ((android.widget.ImageView) view).getDrawable() == null) {
            return false;
        }
        int pl = view.getPaddingLeft();
        int pt = view.getPaddingTop();
        int cw = view.getWidth() - pl - view.getPaddingRight();
        int ch = view.getHeight() - pt - view.getPaddingBottom();
        if (cw <= 0 || ch <= 0) return false;
        float sc = size / (float) Math.max(cw, ch);
        float drawW = cw * sc;
        float drawH = ch * sc;
        float dx = x + (size - drawW) * 0.5f - pl * sc;
        float dy = y + (size - drawH) * 0.5f - pt * sc;
        int prevDensity = canvas.getDensity();
        int save = canvas.save();
        try {
            canvas.clipRect(x, y, x + size, y + size);
            canvas.translate(dx, dy);
            canvas.scale(sc, sc);
            view.draw(canvas);
            return true;
        } catch (RuntimeException e) {
            return false;
        } finally {
            canvas.restoreToCount(save);
            canvas.setDensity(prevDensity);
        }
    }

    private final TurnPreviewRenderer shared;
    private float density;
    private float textDensity;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    private final RectF cardRect = new RectF();
    private final RectF pillRect = new RectF();
    private final RectF laneRect = new RectF();
    private final RectF mapRect = new RectF();
    private final RectF stripRect = new RectF();
    private final RectF tmpRect = new RectF();
    private final Path clipPath = new Path();
    private final Path routePath = new Path();
    private final Path pinPath = new Path();
    private final Path chevPath = new Path();
    private final float[] projPts = new float[2];
    private final float[] ptA = new float[2];
    private final float[] ptB = new float[2];
    private final float[] ptV = new float[2];
    private final float[] pt0 = new float[2];
    private final float[] pt1 = new float[2];
    private final float[] ptC = new float[2];
    private final float[] rawX = new float[MAX_RAW_VERTS];
    private final float[] rawY = new float[MAX_RAW_VERTS];
    private final float[] dispX = new float[MAX_DISP_VERTS];
    private final float[] dispY = new float[MAX_DISP_VERTS];
    private final float[] dispCum = new float[MAX_DISP_VERTS];
    private final CharSequence[] textBuf = new CharSequence[1];
    private boolean lastDrawReachedEnd;

    private int zInt;
    private double focusWx;
    private double focusWy;
    private float pxPerM;
    private double metersPerWorld;
    private double tileSizePx;
    private final TilePlan uiPlan = new TilePlan();

    private int dispCount;
    private float dispTotalS;
    private float dispCasingW;
    private float dispFillW;
    private boolean dispNarrowUturn;
    private float dispAnchorS;
    private float dispExitS;
    private boolean dispShapedUturn;
    private float dispPinShiftX;

    boolean lastReachedEnd() {
        return lastDrawReachedEnd;
    }

    void resetLastReachedEnd() {
        lastDrawReachedEnd = false;
    }

    TurnPreviewMapRenderer(TurnPreviewRenderer shared, float density, float scaledDensity) {
        this.shared = shared;
        updateMetrics(density, scaledDensity);
        fillPaint.setStyle(Paint.Style.FILL);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        bitmapPaint.setStyle(Paint.Style.FILL);
    }

    void updateMetrics(float density, float scaledDensity) {
        this.density = density > 0f ? density : 1f;
        float sd = scaledDensity > 0f ? scaledDensity : this.density;
        this.textDensity = Math.min(sd, this.density * 1.15f);
    }

    private float dp(float v) {
        return v * density;
    }

    private float sp(float v) {
        return v * textDensity;
    }

    private static float clampF(float v, float min, float max) {
        return v < min ? min : (v > max ? max : v);
    }

    private static int clampI(int v, int min, int max) {
        return v < min ? min : (v > max ? max : v);
    }

    float computeLayout(TurnPreviewData data, Rect anchor, int overlayW, int overlayH,
            boolean showNextPill, View laneView, boolean rtl,
            RectF outCard, RectF outPill, RectF outLane) {
        outCard.setEmpty();
        outPill.setEmpty();
        outLane.setEmpty();
        if (data == null || data.stepCount == 0 || anchor == null || anchor.width() <= 0
                || overlayW <= 0 || overlayH <= 0) {
            return 0f;
        }
        float densityF = density > 0f ? density : 1f;
        float availHDp = Math.max(1f, (overlayH - anchor.top) / densityF);
        float cardScale = clampF(availHDp / 480f, 0.72f, 1.0f);
        float margin = dp(8f);
        float leftBound;
        float rightBound;
        float maxAvailW;
        if (rtl) {
            rightBound = Math.min(overlayW - margin, anchor.right);
            maxAvailW = rightBound - margin;
            leftBound = margin;
        } else {
            leftBound = Math.max(margin, anchor.left);
            rightBound = leftBound;
            maxAvailW = overlayW - leftBound - margin;
        }
        if (maxAvailW < dp(64f)) return 0f;

        float targetW = (overlayW > overlayH) ? Math.min(anchor.width(), dp(380f)) : anchor.width();
        float fullCardW = clampF(targetW, Math.min(anchor.width(), maxAvailW), maxAvailW);
        float cardW = Math.min(fullCardW, dp(BASE_WIDTH_DP) * cardScale);
        if (cardW <= 0f) return 0f;
        float s = cardW / dp(BASE_WIDTH_DP);
        float mapH = Math.round(cardW * 0.87f);
        float stripH = clampF(Math.round(dp(40f) * s), Math.round(dp(34f)), Math.round(dp(44f)));
        float cardH = mapH + stripH;
        float cardLeft = rtl
                ? clampF(rightBound - cardW, margin, Math.max(margin, overlayW - cardW - margin))
                : leftBound;
        float top = anchor.top;
        outCard.set(cardLeft, top, cardLeft + cardW, top + cardH);
        float bottom = outCard.bottom;

        if (showNextPill && data.stepCount >= 2) {
            float pillW = cardW;
            float pillH = dp(34f) * s;
            float pillTop = bottom + dp(5f) * s;
            float pillLeft = rtl ? (outCard.right - pillW) : cardLeft;
            outPill.set(pillLeft, pillTop, pillLeft + pillW, pillTop + pillH);
            bottom = outPill.bottom;
        }

        if (laneView != null && laneView.getWidth() > 0 && laneView.getHeight() > 0) {
            float maxLaneW = Math.min(fullCardW, maxAvailW);
            if (maxLaneW > dp(16f)) {
                float lw = laneView.getWidth() * s;
                float lh = laneView.getHeight() * s;
                float laneW = clampF(lw + dp(16f) * s,
                        Math.min(cardW, maxLaneW), maxLaneW);
                float laneTop = bottom + dp(4f) * s;
                float laneLeft = rtl
                        ? clampF(outCard.right - laneW, margin,
                                Math.max(margin, overlayW - laneW - margin))
                        : clampF(cardLeft, margin,
                                Math.max(margin, overlayW - laneW - margin));
                outLane.set(laneLeft, laneTop, laneLeft + laneW, laneTop + lh);
            }
        }
        return s;
    }

    private void computeViewport(TurnPreviewData.MapPreview map, RectF card, float s) {
        uiPlan.compute(map, card.width(), density);
        zInt = uiPlan.zInt;
        focusWx = uiPlan.focusWx;
        focusWy = uiPlan.focusWy;
        pxPerM = uiPlan.pxPerM;
        metersPerWorld = uiPlan.metersPerWorld;
        tileSizePx = uiPlan.tileSizePx;
    }

    int evaluateTiles(TurnPreviewData.MapPreview map, RectF card, float s,
            boolean mapNight, TurnPreviewTileStore store) {
        if (map == null || card == null || card.isEmpty() || store == null) return TILES_FAILED;
        computeViewport(map, card, s);
        return evaluatePlan(uiPlan, mapNight, store);
    }

    void prefetch(TurnPreviewData.MapPreview map, RectF card, float s,
            boolean mapNight, TurnPreviewTileStore store) {
        prefetch(map, card, s, mapNight, TurnPreviewTileStore.PRIO_PREFETCH_STEP1, 0L, store);
    }

    void prefetch(TurnPreviewData.MapPreview map, RectF card, float s,
            boolean mapNight, int priorityBase, long validGen, TurnPreviewTileStore store) {
        if (map == null || card == null || card.isEmpty() || store == null) return;
        TilePlan plan = new TilePlan();
        plan.compute(map, card.width(), density);
        for (int i = 0; i < plan.visCount; i++) {
            store.request(plan.zInt, plan.visWrappedTx[i], plan.visTy[i], mapNight,
                    false, priorityBase + i, validGen);
        }
    }

    private void project(TurnPreviewData.MapPreview map, int px, int py,
            float focusSx, float focusSy, double cosB, double sinB) {
        double wx = TurnPreviewData.worldFracX(px);
        double wy = TurnPreviewData.worldFracY(py);
        double eastM = TurnPreviewData.wrappedDeltaWorld(wx, focusWx) * metersPerWorld;
        double northM = (focusWy - wy) * metersPerWorld;
        double rightM = eastM * cosB - northM * sinB;
        double fwdM = eastM * sinB + northM * cosB;
        projPts[0] = focusSx + (float) (rightM * pxPerM);
        projPts[1] = focusSy - (float) (fwdM * pxPerM);
    }

    private boolean sampleRawAtCum(TurnPreviewData.MapPreview map, float targetCum, float[] outXY) {
        int n = Math.min(map.polyCount, MAX_RAW_VERTS);
        if (n < 2) return false;
        if (targetCum <= map.polyCumM[0]) {
            outXY[0] = rawX[0];
            outXY[1] = rawY[0];
            return true;
        }
        if (targetCum >= map.polyCumM[n - 1]) {
            outXY[0] = rawX[n - 1];
            outXY[1] = rawY[n - 1];
            return true;
        }
        for (int i = 1; i < n; i++) {
            if (map.polyCumM[i] >= targetCum) {
                float c0 = map.polyCumM[i - 1];
                float c1 = map.polyCumM[i];
                float t = c1 > c0 ? (targetCum - c0) / (c1 - c0) : 0f;
                if (t < 0f) t = 0f;
                if (t > 1f) t = 1f;
                outXY[0] = rawX[i - 1] + (rawX[i] - rawX[i - 1]) * t;
                outXY[1] = rawY[i - 1] + (rawY[i] - rawY[i - 1]) * t;
                return true;
            }
        }
        outXY[0] = rawX[n - 1];
        outXY[1] = rawY[n - 1];
        return true;
    }

    private float currentDispLength() {
        if (dispCount <= 0) return 0f;
        float len = 0f;
        for (int i = 1; i < dispCount; i++) {
            len += (float) Math.hypot(dispX[i] - dispX[i - 1], dispY[i] - dispY[i - 1]);
        }
        return len;
    }

    private void appendDisp(float x, float y) {
        if (dispCount >= MAX_DISP_VERTS) return;
        dispX[dispCount] = x;
        dispY[dispCount] = y;
        dispCount++;
    }

    private void buildDisplayPolyline(TurnPreviewData.MapPreview map,
            float focusSx, float focusSy, double cosB, double sinB, float s) {
        int srcCount = Math.min(map.polyCount, TurnPreviewData.isDestination(map.maneuver)
                ? (map.anchorIdx + 1) : map.polyCount);
        if (srcCount > MAX_RAW_VERTS) srcCount = MAX_RAW_VERTS;
        if (srcCount < 0) srcCount = 0;
        for (int i = 0; i < srcCount; i++) {
            project(map, map.polyX[i], map.polyY[i], focusSx, focusSy, cosB, sinB);
            rawX[i] = projPts[0];
            rawY[i] = projPts[1];
        }
        dispCasingW = dp(9.0f) * s;
        dispFillW = dp(5.6f) * s;
        dispNarrowUturn = false;
        dispShapedUturn = false;
        dispAnchorS = 0f;
        dispExitS = 0f;
        dispPinShiftX = 0f;
        dispCount = 0;

        boolean isUturn = map.maneuver == TurnPreviewData.M_UTURN_LEFT
                || map.maneuver == TurnPreviewData.M_UTURN_RIGHT;
        if (isUturn && srcCount >= 3) {
            int aI = clampI(map.anchorIdx, 0, srcCount - 1);
            int eI = clampI(map.exitIdx, aI, srcCount - 1);
            float inX = rawX[aI];
            float outX = rawX[eI];
            if (Math.abs(inX - outX) < dp(0.5f) * s) {
                if (sampleRawAtCum(map, Math.max(map.polyCumM[0], map.polyCumM[aI] - 15f), ptA)) {
                    inX = ptA[0];
                }
                if (sampleRawAtCum(map,
                        Math.min(map.polyCumM[srcCount - 1], map.polyCumM[eI] + 15f), ptB)) {
                    outX = ptB[0];
                }
            }
            float rawSep = Math.abs(inX - outX);
            float dir;
            if (rawSep >= dp(2f) * s) {
                dir = inX >= outX ? 1f : -1f;
            } else {
                dir = map.maneuver == TurnPreviewData.M_UTURN_RIGHT ? -1f : 1f;
            }
            boolean narrow = rawSep < dp(12.5f) * s;
            float minSep = dp(11.5f) * s;
            float halfShift = narrow ? Math.max(0f, minSep - rawSep) * 0.5f : 0f;
            dispNarrowUturn = narrow;
            dispCasingW = dp(narrow ? 7.6f : 9.0f) * s;
            dispFillW = dp(narrow ? 4.8f : 5.6f) * s;
            if (rawSep < dp(40f) * s) {
                float yApex = rawY[aI];
                for (int i = aI + 1; i <= eI; i++) {
                    if (rawY[i] < yApex) yApex = rawY[i];
                }
                float xIn = rawX[aI] + dir * halfShift;
                float xOut = rawX[eI] - dir * halfShift;
                float r = clampF(Math.abs(xIn - xOut) * 0.5f, dp(4.5f) * s, dp(22f) * s);
                float cx = (xIn + xOut) * 0.5f;
                float cy = yApex + r;
                float yClip = cy + dp(0.5f) * s;
                for (int i = 0; i <= aI; i++) {
                    float qy = rawY[i];
                    float shiftedX = rawX[i] + dir * halfShift;
                    boolean trim = i > 0 && shouldTrimUturnVertex(qy, yClip,
                            map.polyCumM[aI] - map.polyCumM[i], shiftedX, cx, r + dp(4f) * s);
                    if (trim) {
                        if (rawY[i - 1] > yClip) {
                            float denom = qy - rawY[i - 1];
                            float t = denom != 0f ? clampF((yClip - rawY[i - 1]) / denom, 0f, 1f) : 1f;
                            appendDisp((rawX[i - 1] + (rawX[i] - rawX[i - 1]) * t)
                                    + dir * halfShift, yClip);
                        }
                        continue;
                    }
                    if (i == aI && qy < cy) qy = cy;
                    appendDisp(shiftedX, qy);
                }
                if (dispCount == 0 || Math.hypot(dispX[dispCount - 1] - xIn,
                        dispY[dispCount - 1] - cy) > dp(0.5f) * s) {
                    appendDisp(xIn, cy);
                }
                dispAnchorS = currentDispLength();
                double a0 = dir > 0f ? 0.0 : -Math.PI;
                double a1 = dir > 0f ? -Math.PI : 0.0;
                for (int k = 1; k <= 12; k++) {
                    double aa = a0 + (a1 - a0) * (double) k / 12.0;
                    appendDisp(cx + (float) (r * Math.cos(aa)), cy + (float) (r * Math.sin(aa)));
                }
                dispExitS = currentDispLength();
                boolean appendedOut = false;
                for (int i = eI + 1; i < srcCount; i++) {
                    float qy = rawY[i];
                    boolean isLast = i == srcCount - 1;
                    float shiftedX = rawX[i] - dir * halfShift;
                    boolean trim = !isLast && shouldTrimUturnVertex(qy, yClip,
                            map.polyCumM[i] - map.polyCumM[eI], shiftedX, cx, r + dp(4f) * s);
                    if (trim) continue;
                    if (!appendedOut && i > eI + 1 && rawY[i - 1] <= yClip
                            && qy > yClip) {
                        float denom = qy - rawY[i - 1];
                        float t = denom != 0f ? clampF((yClip - rawY[i - 1]) / denom, 0f, 1f) : 0f;
                        appendDisp((rawX[i - 1] + (rawX[i] - rawX[i - 1]) * t)
                                - dir * halfShift, yClip);
                    }
                    if (isLast && qy < cy + dp(1f) * s) qy = cy + dp(1f) * s;
                    appendDisp(shiftedX, qy);
                    appendedOut = true;
                }
                if (!appendedOut && eI < srcCount - 1) {
                    appendDisp(rawX[srcCount - 1] - dir * halfShift,
                            Math.max(cy + dp(1f) * s, rawY[srcCount - 1]));
                }
                dispShapedUturn = true;
                dispPinShiftX = -dir * halfShift;
            }
        }

        if (!dispShapedUturn) {
            dispCount = 0;
            for (int i = 0; i < srcCount; i++) {
                appendDisp(rawX[i], rawY[i]);
            }
        }
        dispCum[0] = 0f;
        for (int i = 1; i < dispCount; i++) {
            dispCum[i] = dispCum[i - 1]
                    + (float) Math.hypot(dispX[i] - dispX[i - 1], dispY[i] - dispY[i - 1]);
        }
        dispTotalS = dispCount > 0 ? dispCum[dispCount - 1] : 0f;
    }

    private boolean sampleDispAtS(float targetS, float[] outXY) {
        if (dispCount < 2) return false;
        if (targetS <= 0f) {
            outXY[0] = dispX[0];
            outXY[1] = dispY[0];
            return true;
        }
        if (targetS >= dispTotalS) {
            outXY[0] = dispX[dispCount - 1];
            outXY[1] = dispY[dispCount - 1];
            return true;
        }
        int lo = 0;
        int hi = dispCount - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (dispCum[mid] < targetS) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        int i = Math.max(1, lo);
        if (dispCum[i] >= targetS) {
            float c0 = dispCum[i - 1];
            float c1 = dispCum[i];
            float t = c1 > c0 ? (targetS - c0) / (c1 - c0) : 0f;
            if (t < 0f) t = 0f;
            if (t > 1f) t = 1f;
            outXY[0] = dispX[i - 1] + (dispX[i] - dispX[i - 1]) * t;
            outXY[1] = dispY[i - 1] + (dispY[i] - dispY[i - 1]) * t;
            return true;
        }
        outXY[0] = dispX[dispCount - 1];
        outXY[1] = dispY[dispCount - 1];
        return true;
    }

    private void drawDispRange(Canvas canvas, float fromS, float toS, float width, int color) {
        if (width <= 0f || dispCount < 2 || toS - fromS < 0.5f) return;
        routePath.reset();
        if (!sampleDispAtS(fromS, pt0)) return;
        routePath.moveTo(pt0[0], pt0[1]);
        for (int i = 0; i < dispCount; i++) {
            if (dispCum[i] > fromS && dispCum[i] < toS) {
                routePath.lineTo(dispX[i], dispY[i]);
            }
        }
        if (!sampleDispAtS(toS, pt0)) return;
        routePath.lineTo(pt0[0], pt0[1]);
        strokePaint.setColor(color);
        strokePaint.setStrokeWidth(width);
        canvas.drawPath(routePath, strokePaint);
    }

    private boolean isInPaddedMapRect(float x, float y, float pad) {
        return x >= mapRect.left - pad && x <= mapRect.right + pad
                && y >= mapRect.top - pad && y <= mapRect.bottom + pad;
    }

    private float computeDrivenStartS(float upcomingFrom, boolean vehIn, boolean isExiting, float s) {
        if (dispCount < 2 || upcomingFrom <= dp(0.5f) * s) {
            return upcomingFrom;
        }
        float pad = dispCasingW + dp(2f) * s;
        boolean startInPadded = vehIn
                || (sampleDispAtS(upcomingFrom, pt0) && isInPaddedMapRect(pt0[0], pt0[1], pad));
        if (!startInPadded && !isExiting) {
            return upcomingFrom;
        }
        // Once the vehicle has entered the padded viewport (or is exiting), keep the whole
        // driven trail: the caller already clips to mapRect, so loops that briefly leave the
        // viewport must not truncate the already-driven segment.
        return resolveDrivenStartS(upcomingFrom, startInPadded, isExiting, dp(0.5f) * s);
    }

    private void drawRouteChevrons(Canvas canvas, float fromS, float toS, float s, boolean mapNight,
            boolean vehIn, float vx, float vy, boolean hasBadge, float bx, float by,
            boolean hasPin, float px, float py) {
        if (dispCount < 2 || toS - fromS < dp(6f) * s) return;
        float spacing = dp(dispNarrowUturn ? 15f : 18f) * s;
        if (spacing <= 0f) return;
        float hw = dispFillW * 0.34f;
        float len = dispFillW * 0.40f;
        float inset = dp(4f) * s;
        float curbDist = dp(CHEVRON_CURB_DIST_DP) * s;
        float vehR = dp(12f) * s;
        float badgeR = dp(14.5f) * s;
        float pinR = dp(11f) * s;
        float firstS = (float) Math.ceil((fromS + dp(4f) * s) / spacing) * spacing;
        chevPath.reset();
        for (float ss = firstS; ss <= toS; ss += spacing) {
            if (!sampleDispAtS(ss, ptC)) continue;
            float pX = ptC[0];
            float pY = ptC[1];
            if (pX < mapRect.left + inset || pX > mapRect.right - inset
                    || pY < mapRect.top + inset || pY > mapRect.bottom - inset) {
                continue;
            }
            if (!sampleDispAtS(Math.max(0f, ss - curbDist), pt0)) continue;
            pt1[0] = pX;
            pt1[1] = pY;
            if (!sampleDispAtS(Math.min(dispTotalS, ss + curbDist), ptA)) continue;
            float a1 = (float) Math.atan2(pt1[1] - pt0[1], pt1[0] - pt0[0]);
            float a2 = (float) Math.atan2(ptA[1] - pt1[1], ptA[0] - pt1[0]);
            double dA = a2 - a1;
            while (dA > Math.PI) dA -= 2.0 * Math.PI;
            while (dA < -Math.PI) dA += 2.0 * Math.PI;
            if (shouldSuppressChevron(dA)) continue;
            if (vehIn && Math.hypot(pX - vx, pY - vy) < vehR) continue;
            if (hasBadge && Math.hypot(pX - bx, pY - by) < badgeR) continue;
            if (hasPin && (Math.hypot(pX - px, pY - py) < pinR
                    || Math.hypot(pX - px, pY - (py - dp(14f) * s)) < pinR)) {
                continue;
            }
            if (!sampleDispAtS(Math.max(0f, ss - dp(3f) * s), pt0)) continue;
            if (!sampleDispAtS(Math.min(dispTotalS, ss + dp(3f) * s), pt1)) continue;
            float dx = pt1[0] - pt0[0];
            float dy = pt1[1] - pt0[1];
            float dl = (float) Math.hypot(dx, dy);
            if (dl < 0.01f) continue;
            dx /= dl;
            dy /= dl;
            float nx = -dy;
            float ny = dx;
            float tipX = pX + dx * len * 0.5f;
            float tipY = pY + dy * len * 0.5f;
            float backX = pX - dx * len * 0.5f;
            float backY = pY - dy * len * 0.5f;
            chevPath.moveTo(backX - nx * hw, backY - ny * hw);
            chevPath.lineTo(tipX, tipY);
            chevPath.lineTo(backX + nx * hw, backY + ny * hw);
        }
        strokePaint.setColor(mapNight ? 0xD9FFFFFF : 0xC7FFFFFF);
        strokePaint.setStrokeWidth(Math.max(dp(1.15f) * s, dispFillW * 0.25f));
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(chevPath, strokePaint);
    }

    void draw(Canvas canvas, TurnPreviewData data, float displayDistM, String distOverride,
            View maneuverView, Bitmap iconBitmap, boolean isExiting,
            Rect anchor, int overlayW, int overlayH,
            boolean showNextPill, View laneView, boolean night, boolean mapNight, boolean rtl,
            TurnPreviewTileStore store) {
        float s = computeLayout(data, anchor, overlayW, overlayH, showNextPill, laneView, rtl,
                cardRect, pillRect, laneRect);
        if (s <= 0f) return;

        int cardDark = night ? TurnPreviewRenderer.CARD_DARK_NIGHT : TurnPreviewRenderer.CARD_DARK_DAY;
        int cardBorder = night ? TurnPreviewRenderer.CARD_BORDER_NIGHT : TurnPreviewRenderer.CARD_BORDER_DAY;

        drawCardContents(canvas, data, displayDistM, distOverride, maneuverView, iconBitmap, isExiting,
                cardRect, s, night, mapNight, rtl, store);

        if (showNextPill && data.stepCount >= 2 && !pillRect.isEmpty()) {
            shared.drawNextPill(canvas, data.steps[1], pillRect, s, rtl, cardDark, cardBorder);
        }
        if (!laneRect.isEmpty() && laneView != null) {
            shared.drawLaneStrip(canvas, laneView, laneRect, s, cardDark, cardBorder);
        }
    }

    void drawFadingCard(Canvas canvas, TurnPreviewData data, float displayDistM, String distOverride,
            Bitmap iconBitmap, RectF targetCard, float s,
            boolean night, boolean mapNight, boolean rtl, TurnPreviewTileStore store) {
        if (canvas == null || data == null || targetCard == null || targetCard.isEmpty() || s <= 0f) return;
        drawCardContents(canvas, data, displayDistM, distOverride, null, iconBitmap, true,
                targetCard, s, night, mapNight, rtl, store);
    }

    private void drawCardContents(Canvas canvas, TurnPreviewData data, float displayDistM, String distOverride,
            View maneuverView, Bitmap iconBitmap, boolean isExiting,
            RectF card, float s, boolean night, boolean mapNight, boolean rtl,
            TurnPreviewTileStore store) {
        int cardBg = night ? TurnPreviewRenderer.CARD_BG_NIGHT : TurnPreviewRenderer.CARD_BG_DAY;
        int cardBorder = resolveV2BorderColor(night, mapNight);
        float rx = dp(18f) * s;

        TurnPreviewData.MapPreview map = data.mapPreview;
        if (map == null) {
            shared.drawCardSurface(canvas, card, rx, cardBg, cardBorder);
            return;
        }

        computeViewport(map, card, s);
        float mapH = Math.round(card.width() * 0.87f);
        float stripHpx = clampF(Math.round(dp(40f) * s), Math.round(dp(34f)), Math.round(dp(44f)));
        mapRect.set(card.left, card.top, card.right, card.top + mapH);
        stripRect.set(card.left, card.bottom - stripHpx, card.right, card.bottom);

        shared.drawCardSurface(canvas, card, rx, cardBg, 0);

        float focusSx = mapRect.centerX();
        float focusSy = mapRect.top + map.anchorYFrac * mapRect.height();
        double rad = Math.toRadians(map.bearingDeg);
        double sinB = Math.sin(rad);
        double cosB = Math.cos(rad);

        canvas.save();
        clipPath.reset();
        clipPath.addRoundRect(card, rx, rx, Path.Direction.CW);
        canvas.clipPath(clipPath);

        fillPaint.setColor(mapNight ? GROUND_NIGHT : GROUND_DAY);
        canvas.drawRect(mapRect, fillPaint);

        canvas.save();
        canvas.clipRect(mapRect);
        if (store != null) {
            int nTiles = 1 << zInt;
            boolean anyMissingCrisp = false;
            for (int i = 0; i < uiPlan.visCount; i++) {
                if (store.peek(zInt, uiPlan.visWrappedTx[i], uiPlan.visTy[i], mapNight) == null) {
                    anyMissingCrisp = true;
                    break;
                }
            }
            canvas.save();
            canvas.translate(focusSx, focusSy);
            canvas.rotate(-map.bearingDeg);
            double fxPx = focusWx * nTiles * tileSizePx;
            double fyPx = focusWy * nTiles * tileSizePx;
            double parentFxPx = focusWx * (nTiles >> 1) * (tileSizePx * 2.0);
            double parentFyPx = focusWy * (nTiles >> 1) * (tileSizePx * 2.0);
            if (anyMissingCrisp && zInt > 1) {
                for (int p = 0; p < uiPlan.coarseCount; p++) {
                    Bitmap bmp = store.peekCoarse(zInt - 1, uiPlan.coarseWrappedPtx[p],
                            uiPlan.coarsePty[p], mapNight);
                    if (bmp == null) continue;
                    float leftPx = (float) (uiPlan.coarsePtx[p] * tileSizePx * 2.0 - parentFxPx);
                    float topPx = (float) (uiPlan.coarsePty[p] * tileSizePx * 2.0 - parentFyPx);
                    float sizePx = (float) (tileSizePx * 2.0) + 0.5f;
                    tmpRect.set(leftPx, topPx, leftPx + sizePx, topPx + sizePx);
                    canvas.drawBitmap(bmp, null, tmpRect, bitmapPaint);
                }
            }
            for (int i = 0; i < uiPlan.visCount; i++) {
                Bitmap bmp = store.peek(zInt, uiPlan.visWrappedTx[i], uiPlan.visTy[i], mapNight);
                if (bmp == null) continue;
                float leftPx = (float) (uiPlan.visTx[i] * tileSizePx - fxPx);
                float topPx = (float) (uiPlan.visTy[i] * tileSizePx - fyPx);
                tmpRect.set(leftPx, topPx, leftPx + (float) tileSizePx + 0.5f,
                        topPx + (float) tileSizePx + 0.5f);
                canvas.drawBitmap(bmp, null, tmpRect, bitmapPaint);
            }
            canvas.restore();
        }

        buildDisplayPolyline(map, focusSx, focusSy, cosB, sinB, s);

        float startCum = map.polyCumM[0];
        float endCum = map.polyCumM[map.polyCount - 1];
        float routeEndCum = TurnPreviewData.isDestination(map.maneuver)
                ? map.polyCumM[map.anchorIdx] : endCum;
        if (routeEndCum < startCum) routeEndCum = startCum;
        float vehCum = map.polyCumM[map.anchorIdx] - displayDistM;
        if (vehCum > routeEndCum) vehCum = routeEndCum;

        float vehDispS = -1f;
        boolean vehIn = false;
        float vx = 0f;
        float vy = 0f;
        if (dispCount >= 2 && vehCum >= startCum && vehCum <= routeEndCum) {
            if (dispShapedUturn) {
                float anchorS = map.polyCumM[map.anchorIdx];
                float exitS = map.polyCumM[map.exitIdx];
                vehDispS = mapShapedUturnVehDispS(vehCum, startCum, routeEndCum,
                        anchorS, exitS, dispAnchorS, dispExitS, dispTotalS, pxPerM);
            } else {
                int n = Math.min(dispCount, map.polyCount);
                if (n >= 2) {
                    if (vehCum <= map.polyCumM[0]) {
                        vehDispS = 0f;
                    } else if (vehCum >= map.polyCumM[n - 1]) {
                        vehDispS = dispTotalS;
                    } else {
                        for (int i = 1; i < n; i++) {
                            if (map.polyCumM[i] >= vehCum) {
                                float c0 = map.polyCumM[i - 1];
                                float c1 = map.polyCumM[i];
                                float t = c1 > c0 ? (vehCum - c0) / (c1 - c0) : 0f;
                                if (t < 0f) t = 0f;
                                if (t > 1f) t = 1f;
                                vehDispS = dispCum[i - 1] + (dispCum[i] - dispCum[i - 1]) * t;
                                break;
                            }
                        }
                    }
                }
            }
            if (vehDispS >= 0f && vehDispS <= dispTotalS
                    && sampleDispAtS(vehDispS, ptV)) {
                vx = ptV[0];
                vy = ptV[1];
                float inset2 = isExiting ? -dp(6f) * s : dp(2f) * s;
                vehIn = vx >= mapRect.left + inset2 && vx <= mapRect.right - inset2
                        && vy >= mapRect.top + inset2 && vy <= mapRect.bottom - inset2;
            }
        }

        boolean hasPinOnScreen = false;
        float pinSx = 0f;
        float pinSy = 0f;
        if (map.hasPin) {
            project(map, map.pinX, map.pinY, focusSx, focusSy, cosB, sinB);
            pinSx = projPts[0];
            if (dispShapedUturn && map.polyCount > 0) {
                int eIdx = clampI(map.exitIdx, 0, Math.min(map.polyCount, MAX_RAW_VERTS) - 1);
                if (Math.abs(projPts[0] - rawX[eIdx]) <= dp(24f) * s) {
                    pinSx += dispPinShiftX;
                }
            }
            pinSy = projPts[1];
            hasPinOnScreen = pinSx >= mapRect.left - dp(12f) * s
                    && pinSx <= mapRect.right + dp(12f) * s
                    && pinSy >= mapRect.top - dp(12f) * s
                    && pinSy <= mapRect.bottom + dp(18f) * s;
        }

        boolean hasBadge = map.isRoundabout && map.roundaboutExit != null
                && !map.roundaboutExit.isEmpty();
        float badgeX = focusSx;
        float badgeY = focusSy;
        if (hasBadge) {
            float badgeR0 = dp(11f) * s;
            float bLeft = mapRect.left + badgeR0 + dp(2f) * s;
            float bTop = mapRect.top + badgeR0 + dp(2f) * s;
            float bRight = mapRect.right - badgeR0 - dp(2f) * s;
            float bBottom = mapRect.bottom - badgeR0 - dp(2f) * s;
            if (map.roundaboutCenterResolved) {
                badgeX = bRight > bLeft ? clampF(focusSx, bLeft, bRight) : focusSx;
                badgeY = bBottom > bTop ? clampF(focusSy, bTop, bBottom) : focusSy;
            } else {
                nudgeBadgeOffRoute(focusSx, focusSy, dispX, dispY, dispCount,
                        badgeR0 + dispFillW * 0.35f, dp(14f) * s,
                        bLeft, bTop, bRight, bBottom, ptC);
                badgeX = ptC[0];
                badgeY = ptC[1];
            }
        }

        int routeFill = mapNight ? ROUTE_NIGHT : ROUTE_DAY;
        int routeCasing = mapNight ? ROUTE_CASING_NIGHT : ROUTE_CASING_DAY;
        int drivenCasing = mapNight ? ROUTE_DRIVEN_CASING_NIGHT : ROUTE_DRIVEN_CASING_DAY;
        int drivenFill = mapNight ? ROUTE_DRIVEN_NIGHT : ROUTE_DRIVEN_DAY;

        if (dispCount >= 2) {
            float upcomingFrom = vehDispS >= 0f ? clampF(vehDispS, 0f, dispTotalS) : 0f;
            float drivenStartS = computeDrivenStartS(upcomingFrom, vehIn, isExiting, s);
            if (upcomingFrom - drivenStartS > 0.5f) {
                drawDispRange(canvas, drivenStartS, upcomingFrom, dispCasingW, drivenCasing);
                drawDispRange(canvas, drivenStartS, upcomingFrom, dispFillW, drivenFill);
            }
            if (dispTotalS - upcomingFrom > 0.5f) {
                drawDispRange(canvas, upcomingFrom, dispTotalS, dispCasingW, routeCasing);
                drawDispRange(canvas, upcomingFrom, dispTotalS, dispFillW, routeFill);
            }
            drawRouteChevrons(canvas, upcomingFrom, dispTotalS - dp(3f) * s, s, mapNight,
                    vehIn, vx, vy, hasBadge, badgeX, badgeY,
                    hasPinOnScreen, pinSx, pinSy);
        }

        if (hasPinOnScreen) {
            float px = pinSx;
            float py = pinSy;
            float pinR = dp(9f) * s;
            float cy = py - dp(17f) * s;
            float off = dp(1f) * s;
            pinPath.reset();
            pinPath.moveTo(px, py + off);
            tmpRect.set(px - pinR, cy - pinR + off, px + pinR, cy + pinR + off);
            pinPath.arcTo(tmpRect, 147.6f, 244.8f, false);
            pinPath.close();
            fillPaint.setColor(SHADOW);
            canvas.drawPath(pinPath, fillPaint);
            pinPath.reset();
            pinPath.moveTo(px, py);
            tmpRect.set(px - pinR, cy - pinR, px + pinR, cy + pinR);
            pinPath.arcTo(tmpRect, 147.6f, 244.8f, false);
            pinPath.close();
            fillPaint.setColor(PIN_RED);
            canvas.drawPath(pinPath, fillPaint);
            strokePaint.setColor(TurnPreviewRenderer.WHITE);
            strokePaint.setStrokeWidth(dp(1.8f) * s);
            canvas.drawPath(pinPath, strokePaint);
            fillPaint.setColor(PIN_INNER);
            canvas.drawCircle(px, cy, dp(3.4f) * s, fillPaint);
        }

        if (hasBadge) {
            float badgeR = dp(11f) * s;
            fillPaint.setColor(SHADOW);
            canvas.drawCircle(badgeX, badgeY + dp(1f) * s, badgeR, fillPaint);
            fillPaint.setColor(cardBg);
            canvas.drawCircle(badgeX, badgeY, badgeR, fillPaint);
            strokePaint.setColor(TurnPreviewRenderer.WHITE);
            strokePaint.setStrokeWidth(dp(2f) * s);
            canvas.drawCircle(badgeX, badgeY, badgeR, strokePaint);
            shared.drawFittedCenteredText(canvas, map.roundaboutExit, badgeX, badgeY,
                    badgeR * 1.5f, sp(13f) * s, sp(9f) * s, TurnPreviewRenderer.WHITE, shared.boldFace);
        }

        lastDrawReachedEnd = isExiting && (vehDispS >= dispTotalS - dp(0.5f) * s || !vehIn);

        if (vehIn) {
            float look = dp(5f) * s;
            float fromC = vehDispS < dispTotalS - dp(1f) * s ? vehDispS : Math.max(0f, dispTotalS - look);
            float toC = vehDispS < dispTotalS - dp(1f) * s ? Math.min(dispTotalS, vehDispS + look) : dispTotalS;
            sampleDispAtS(fromC, pt0);
            sampleDispAtS(toC, pt1);
            float dx = pt1[0] - pt0[0];
            float dy = pt1[1] - pt0[1];
            float len = (float) Math.hypot(dx, dy);
            float ang = 0f;
            if (len >= 0.01f) {
                ang = (float) Math.toDegrees(Math.atan2(dy, dx));
            }
            float haloR = dp(10f) * s;
            fillPaint.setColor(mapNight ? 0x474D90FE : 0x381A73E8);
            canvas.drawCircle(vx, vy, haloR, fillPaint);
            fillPaint.setColor(TurnPreviewRenderer.WHITE);
            canvas.drawCircle(vx, vy, dp(6.2f) * s, fillPaint);
            fillPaint.setColor(routeFill);
            canvas.drawCircle(vx, vy, dp(4.2f) * s, fillPaint);
            canvas.save();
            canvas.translate(vx, vy);
            canvas.rotate(ang);
            pinPath.reset();
            pinPath.moveTo(dp(4.6f) * s, 0f);
            pinPath.lineTo(-dp(1.6f) * s, -dp(2.4f) * s);
            pinPath.lineTo(-dp(1.6f) * s, dp(2.4f) * s);
            pinPath.close();
            fillPaint.setColor(TurnPreviewRenderer.WHITE);
            canvas.drawPath(pinPath, fillPaint);
            canvas.restore();
        }
        canvas.restore();

        fillPaint.setColor(cardBg);
        canvas.drawRect(stripRect, fillPaint);
        fillPaint.setColor(resolveV2DividerColor(night, mapNight));
        canvas.drawRect(stripRect.left, stripRect.top, stripRect.right, stripRect.top + 1f, fillPaint);
        {
            String distStr = distOverride != null ? distOverride
                    : (data.stepCount > 0 && data.steps[0] != null ? data.steps[0].distText : "");
            float iconSize = dp(22f) * s;
            float gap = dp(6f) * s;
            float maxTextW = Math.max(dp(24f) * s, stripRect.width() - dp(16f) * s - iconSize - gap);
            float tw = shared.prepareFittedText(distStr, maxTextW, sp(21f) * s, sp(13.5f) * s, shared.boldFace, textBuf);
            float totalW = iconSize + gap + tw;
            float startX = stripRect.centerX() - totalW * 0.5f;
            float iconX = rtl ? (startX + tw + gap) : startX;
            float textX = rtl ? startX : (startX + iconSize + gap);
            float iconY = stripRect.centerY() - iconSize * 0.5f;
            boolean iconDrawn = false;
            if (iconBitmap != null && !iconBitmap.isRecycled()) {
                tmpRect.set(iconX, iconY, iconX + iconSize, iconY + iconSize);
                canvas.drawBitmap(iconBitmap, null, tmpRect, bitmapPaint);
                iconDrawn = true;
            } else if (drawViewContentScaled(canvas, maneuverView, iconX, iconY, iconSize)) {
                iconDrawn = true;
            }
            if (!iconDrawn && data.stepCount > 0 && data.steps[0] != null) {
                shared.drawManeuverIcon(canvas, data.steps[0], iconX, iconY, iconSize, TurnPreviewRenderer.WHITE, 0.98f);
            }
            if (textBuf[0] != null) {
                shared.drawPreparedText(canvas, textBuf[0], textX, stripRect.centerY(), TurnPreviewRenderer.WHITE);
            }
        }
        canvas.restore();

        strokePaint.setColor(cardBorder);
        strokePaint.setStrokeWidth(dp(1f));
        canvas.drawRoundRect(card, rx, rx, strokePaint);
    }
}
