package org.ungoogled.ui;

import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Locale;

/**
 * Immutable navigation snapshot parsed via cached reflection from Maps' live guided route (Lbmgp;).
 * Produces optical junction geometry and roundabout metadata for TurnPreviewRenderer.
 * Pure Java / Android SDK only (no androidx.* or j$.util.* dependencies).
 */
final class TurnPreviewData {
    private static final String TAG = "UA-TURN-DATA";

    static final int M_STRAIGHT = 0;
    static final int M_DEPART = 1;
    static final int M_LEFT = 2;
    static final int M_RIGHT = 3;
    static final int M_SLIGHT_LEFT = 4;
    static final int M_SLIGHT_RIGHT = 5;
    static final int M_SHARP_LEFT = 6;
    static final int M_SHARP_RIGHT = 7;
    static final int M_UTURN_LEFT = 8;
    static final int M_UTURN_RIGHT = 9;
    static final int M_MERGE_LEFT = 10;
    static final int M_MERGE_RIGHT = 11;
    static final int M_FORK_LEFT = 12;
    static final int M_FORK_RIGHT = 13;
    static final int M_ROUNDABOUT = 14;
    static final int M_DESTINATION = 15;
    static final int M_OFF_RAMP_LEFT = 16;
    static final int M_OFF_RAMP_RIGHT = 17;
    static final int M_DESTINATION_LEFT = 18;
    static final int M_DESTINATION_RIGHT = 19;
    static final int M_MERGE = 20;
    static final int M_UNSUPPORTED = -1;

    static final int ROUNDABOUT_UTURN_MIN_DEG = 350;
    static final int ROUNDABOUT_MIN_SWEEP_DEG = 10;
    static final int ROUNDABOUT_MAX_SWEEP_DEG = 349;
    static final float MIN_TURN_DEFLECTION_DEG = 10f;
    static final float MAX_TURN_DEFLECTION_DEG = 170f;
    static final float MAX_MERGE_DEFLECTION_DEG = 160f;

    private static final int MAX_RB_POLY_VERTS = 160;
    private static final double MAX_RB_POLY_METERS = 500.0;
    private static final double RB_POLY_VS_RAW_MAX_DIFF_DEG = 90.0;

    private static final int MAX_RB_ARM_VERTS = 64;
    private static final double RB_ARM_ENTRY_MAX_SKIP_M = 55.0;
    private static final double RB_ARM_EXIT_MAX_SKIP_M = 45.0;
    private static final double RB_ARM_CHORD_M = 20.0;
    private static final double RB_ARM_MIN_CHORD_M = 12.0;
    private static final double RB_ARM_WIN_M = 14.0;
    private static final double RB_ARM_STEP_M = 3.0;
    private static final double RB_ARM_RATE_DEG_PER_M = 0.60;
    private static final double RB_ARM_MIN_WIN_BEND_DEG = 7.0;
    private static final double RB_ARM_SPARSE_MAX_SEG_M = 32.0;
    private static final double RB_ARM_MAX_BEND_DEG = 75.0;

    private static final int MAX_MAP_APPROACH_VERTS = 128;
    private static final double MAP_APPROACH_CONE_DEG = 18.0;
    private static final double MAP_APPROACH_MIN_CUT_M = 22.0;
    private static final double MAP_APPROACH_CUT_BEND_DEG = 45.0;
    private static final double MAP_APPROACH_CUT_ALIGNED_M = 18.0;

    static final int UNIT_METRIC = 0;
    static final int UNIT_IMPERIAL_FEET = 1;
    static final int UNIT_IMPERIAL_YARDS = 2;

    static boolean isDestination(int m) {
        return m == M_DESTINATION || m == M_DESTINATION_LEFT || m == M_DESTINATION_RIGHT;
    }

    static boolean isBranchManeuver(int m) {
        return m == M_FORK_LEFT || m == M_FORK_RIGHT
                || m == M_OFF_RAMP_LEFT || m == M_OFF_RAMP_RIGHT
                || m == M_MERGE_LEFT || m == M_MERGE_RIGHT
                || m == M_MERGE;
    }

    static boolean isChainableNext(int m) {
        return m != M_STRAIGHT && m != M_ROUNDABOUT && m != M_DEPART && !isDestination(m)
                && m != M_UNSUPPORTED && m != M_UTURN_LEFT && m != M_UTURN_RIGHT
                && m != M_MERGE;
    }

    static final int PREFETCH_STEP_COUNT = 3;
    static final MapPreview[] EMPTY_MAP_PREVIEWS = new MapPreview[0];

    static boolean isChainedTurn(int m, boolean allowDimBranch, boolean hasNext,
            int nextManeuver, int nextDistM, float turnDeg, float nextTurnDeg) {
        if (m == M_STRAIGHT || m == M_MERGE || m == M_ROUNDABOUT || isDestination(m)) return false;
        if (allowDimBranch && isBranchManeuver(m)) return false;
        if (m == M_DEPART || m == M_UTURN_LEFT || m == M_UTURN_RIGHT) return false;
        if (!hasNext || nextManeuver == M_UNSUPPORTED) return false;
        if (nextDistM > 120) return false;
        if (!isChainableNext(nextManeuver)) return false;
        return Math.abs(turnDeg) <= 150f && Math.abs(nextTurnDeg) <= 150f;
    }

    static float computeTurnSpanMeters(boolean hasChainStep, int chainDistM) {
        return hasChainStep ? clampFloat(110f + chainDistM * 0.9f, 125f, 210f) : 120f;
    }

    static int[] selectPrefetchStepIndices(int[] maneuvers, String[] rawTypes,
            int startIdx, int maxCount) {
        if (maneuvers == null || rawTypes == null || startIdx < 0 || maxCount <= 0) {
            return new int[0];
        }
        int limit = Math.min(maneuvers.length, rawTypes.length);
        int[] picked = new int[maxCount];
        int count = 0;
        for (int i = startIdx + 1; i < limit && count < maxCount; i++) {
            String type = rawTypes[i];
            if ("NAME_CHANGE".equals(type)) continue;
            if ("ROUNDABOUT_EXIT".equals(type) && i > 0 && isRoundaboutEntry(rawTypes[i - 1])) {
                continue;
            }
            int m = maneuvers[i];
            if (m == M_DEPART || m == M_UNSUPPORTED) continue;
            picked[count++] = i;
            if (isDestination(m)) break;
        }
        int[] out = new int[count];
        System.arraycopy(picked, 0, out, 0, count);
        return out;
    }

    static final double WORLD_SIZE = 1073741824.0;
    static final double EARTH_CIRCUMFERENCE_M = 40075016.68557849;

    static double worldFracX(int x) {
        return (((x & 0x3FFFFFFFL) + 0x20000000L) & 0x3FFFFFFFL) / WORLD_SIZE;
    }

    static double worldFracY(int y) {
        return 0.5 - y / WORLD_SIZE;
    }

    static double wrappedDeltaWorld(double toWx, double fromWx) {
        double d = toWx - fromWx;
        while (d > 0.5) d -= 1.0;
        while (d <= -0.5) d += 1.0;
        return d;
    }

    static double worldYToLatRad(int y) {
        return 2.0 * Math.atan(Math.exp(y * (Math.PI / 536870912.0))) - Math.PI * 0.5;
    }

    static double metersPerWorld(int y) {
        return EARTH_CIRCUMFERENCE_M * Math.max(0.05, Math.cos(worldYToLatRad(y)));
    }

    private static int compactRingPoints(double[] xs, double[] ys, int count,
            double[] outXs, double[] outYs) {
        int limit = Math.min(count, Math.min(xs.length, ys.length));
        int n = 0;
        for (int i = 0; i < limit; i++) {
            double x = xs[i];
            double y = ys[i];
            if (!Double.isFinite(x) || !Double.isFinite(y)) continue;
            if (n == 0 || Math.hypot(x - outXs[n - 1], y - outYs[n - 1]) >= 0.5) {
                outXs[n] = x;
                outYs[n] = y;
                n++;
            }
        }
        return n;
    }

    // Isolates the contiguous ring sub-arc curving in the expected roundabout direction so
    // straight approach legs or opposite-curving splitter-island flares don't skew circle fitting.
    private static void trimRingSubarc(double[] xs, double[] ys, int n,
            boolean leftHand, int[] outBounds) {
        // A three-point arc needs both endpoints to fit a circle, even on a large ring.
        if (n <= 3) {
            outBounds[0] = 0;
            outBounds[1] = Math.max(0, n - 1);
            return;
        }
        double ringSign = leftHand ? -1.0 : 1.0;
        int segCount = n - 1;
        double[] segDx = new double[segCount];
        double[] segDy = new double[segCount];
        double[] segLen = new double[segCount];
        for (int k = 0; k < segCount; k++) {
            segDx[k] = xs[k + 1] - xs[k];
            segDy[k] = ys[k + 1] - ys[k];
            segLen[k] = Math.hypot(segDx[k], segDy[k]);
        }
        double[] turns = new double[n];
        for (int i = 1; i < n - 1; i++) {
            if (segLen[i - 1] < 1e-6 || segLen[i] < 1e-6) continue;
            double cr = segDx[i - 1] * segDy[i] - segDy[i - 1] * segDx[i];
            double dt = segDx[i - 1] * segDx[i] + segDy[i - 1] * segDy[i];
            turns[i] = ringSign * Math.atan2(cr, dt);
        }

        double eps = 0.03;
        double bestSum = 0.0;
        int bestStart = -1;
        int bestEnd = -1;
        double curSum = 0.0;
        int curStart = 1;
        for (int i = 1; i < n - 1; i++) {
            double val = turns[i] - eps;
            if (curSum + val <= 0.0) {
                curSum = 0.0;
                curStart = i + 1;
            } else {
                curSum += val;
                if (curSum > bestSum) {
                    bestSum = curSum;
                    bestStart = curStart;
                    bestEnd = i;
                }
            }
        }
        if (bestStart < 0 || bestSum < 0.15) {
            outBounds[0] = 0;
            outBounds[1] = n - 1;
            return;
        }
        while (bestStart < bestEnd && turns[bestStart] <= eps) bestStart++;
        while (bestEnd > bestStart && turns[bestEnd] <= eps) bestEnd--;

        double medSeg = 12.0;
        int innerSegs = bestEnd - bestStart;
        if (innerSegs > 0) {
            double[] lens = new double[innerSegs];
            System.arraycopy(segLen, bestStart, lens, 0, innerSegs);
            Arrays.sort(lens);
            medSeg = lens[innerSegs / 2];
        }
        double maxFlank = Math.max(18.0, medSeg * 2.2);
        // Include the rim boundary vertex unless its flanking segment is a long straight leg.
        int lo = (bestStart - 1 >= 0 && segLen[bestStart - 1] <= maxFlank) ? bestStart - 1 : bestStart;
        int hi = (bestEnd + 1 < n && segLen[bestEnd] <= maxFlank) ? bestEnd + 1 : bestEnd;
        if (hi - lo + 1 < 3) {
            if (lo > 0 && (hi == n - 1 || segLen[lo - 1] <= segLen[hi])) {
                lo--;
            } else if (hi < n - 1) {
                hi++;
            }
        }
        outBounds[0] = lo;
        outBounds[1] = hi;
    }

    private static boolean computeCircumcircle(double ax, double ay, double bx, double by,
            double cx, double cy, boolean leftHand, double[] outUxr) {
        double cross = (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
        if (!Double.isFinite(cross) || cross == 0.0) return false;
        if (leftHand ? cross > 0.0 : cross < 0.0) return false;
        double d = 2.0 * (ax * (by - cy) + bx * (cy - ay) + cx * (ay - by));
        if (!Double.isFinite(d) || Math.abs(d) < 1e-9) return false;
        double a2 = ax * ax + ay * ay;
        double b2 = bx * bx + by * by;
        double c2 = cx * cx + cy * cy;
        double ux = (a2 * (by - cy) + b2 * (cy - ay) + c2 * (ay - by)) / d;
        double uy = (a2 * (cx - bx) + b2 * (ax - cx) + c2 * (bx - ax)) / d;
        if (!Double.isFinite(ux) || !Double.isFinite(uy)) return false;
        double r = Math.hypot(ax - ux, ay - uy);
        if (!Double.isFinite(r) || r < 3.5 || r > 120.0) return false;
        outUxr[0] = ux;
        outUxr[1] = uy;
        outUxr[2] = r;
        return true;
    }

    private static boolean kasaCircleFit(double[] xs, double[] ys, int n, double[] outUxr) {
        if (n < 3) return false;
        double mx = 0.0;
        double my = 0.0;
        for (int i = 0; i < n; i++) {
            mx += xs[i];
            my += ys[i];
        }
        mx /= n;
        my /= n;
        double suu = 0.0, svv = 0.0, suv = 0.0;
        double suuu = 0.0, svvv = 0.0, suvv = 0.0, svuu = 0.0;
        for (int i = 0; i < n; i++) {
            double u = xs[i] - mx;
            double v = ys[i] - my;
            double uu = u * u;
            double vv = v * v;
            suu += uu;
            svv += vv;
            suv += u * v;
            suuu += uu * u;
            svvv += vv * v;
            suvv += u * vv;
            svuu += v * uu;
        }
        double det = suu * svv - suv * suv;
        if (!Double.isFinite(det) || Math.abs(det) < 1e-9) return false;
        double rhs1 = 0.5 * (suuu + suvv);
        double rhs2 = 0.5 * (svvv + svuu);
        double ux = mx + (rhs1 * svv - rhs2 * suv) / det;
        double uy = my + (suu * rhs2 - suv * rhs1) / det;
        if (!Double.isFinite(ux) || !Double.isFinite(uy)) return false;
        double rSum = 0.0;
        for (int i = 0; i < n; i++) {
            rSum += Math.hypot(xs[i] - ux, ys[i] - uy);
        }
        double r = rSum / n;
        if (!Double.isFinite(r) || r < 3.5 || r > 120.0) return false;
        outUxr[0] = ux;
        outUxr[1] = uy;
        outUxr[2] = r;
        return true;
    }

    private static double arcSweepAroundCenter(double[] xs, double[] ys, int n,
            double ux, double uy, boolean leftHand) {
        double ringSign = leftHand ? -1.0 : 1.0;
        double total = 0.0;
        for (int i = 0; i < n - 1; i++) {
            double a0 = Math.atan2(ys[i] - uy, xs[i] - ux);
            double a1 = Math.atan2(ys[i + 1] - uy, xs[i + 1] - ux);
            double da = wrap180Rad(a1 - a0);
            if (Math.abs(Math.abs(da) - Math.PI) < 1e-4) {
                da = ringSign * Math.PI;
            }
            total += ringSign * da;
        }
        return total;
    }

    private static double wrap180Rad(double rad) {
        double d = rad;
        while (d > Math.PI) d -= 2.0 * Math.PI;
        while (d <= -Math.PI) d += 2.0 * Math.PI;
        return d;
    }

    static boolean estimateRoundaboutCenter(double[] xs, double[] ys, int count,
            boolean leftHand, double[] outCenterDiam) {
        if (xs == null || ys == null || count < 3 || outCenterDiam == null || outCenterDiam.length < 3) {
            return false;
        }
        int limit = Math.min(count, Math.min(xs.length, ys.length));
        if (limit < 3) return false;
        double[] cxs = new double[limit];
        double[] cys = new double[limit];
        int cn = compactRingPoints(xs, ys, limit, cxs, cys);
        if (cn < 3) return false;

        int[] bounds = new int[2];
        trimRingSubarc(cxs, cys, cn, leftHand, bounds);
        int lo = bounds[0];
        int m = bounds[1] - lo + 1;
        if (m < 3) return false;
        double[] rx = new double[m];
        double[] ry = new double[m];
        System.arraycopy(cxs, lo, rx, 0, m);
        System.arraycopy(cys, lo, ry, 0, m);

        int kCount = Math.min(m, 12);
        int[] idxs = new int[kCount];
        if (m <= 12) {
            for (int k = 0; k < m; k++) idxs[k] = k;
        } else {
            for (int k = 0; k < 12; k++) {
                idxs[k] = (int) Math.round(k * (m - 1) / 11.0);
            }
        }

        double[] cand = new double[3];
        boolean hasBest = false;
        double bestUx = 0.0, bestUy = 0.0, bestR = 0.0, bestTol = 0.0;
        int bestInliers = 0;
        double bestErrSum = Double.MAX_VALUE;
        double bestScore = -Double.MAX_VALUE;

        for (int a = 0; a < kCount; a++) {
            for (int b = a + 1; b < kCount; b++) {
                for (int c = b + 1; c < kCount; c++) {
                    int i0 = idxs[a];
                    int i1 = idxs[b];
                    int i2 = idxs[c];
                    if (!computeCircumcircle(rx[i0], ry[i0], rx[i1], ry[i1], rx[i2], ry[i2],
                            leftHand, cand)) {
                        continue;
                    }
                    double ux = cand[0];
                    double uy = cand[1];
                    double r = cand[2];
                    double tol = Math.max(2.2, Math.min(5.5, r * 0.25));
                    int inliers = 0;
                    double errSum = 0.0;
                    for (int k = 0; k < m; k++) {
                        double dev = Math.abs(Math.hypot(rx[k] - ux, ry[k] - uy) - r);
                        if (dev <= tol) {
                            inliers++;
                            errSum += dev;
                        }
                    }
                    if (inliers < 3) continue;
                    double score = inliers * 100.0 - errSum / inliers;
                    if (score > bestScore) {
                        hasBest = true;
                        bestScore = score;
                        bestUx = ux;
                        bestUy = uy;
                        bestR = r;
                        bestTol = tol;
                        bestInliers = inliers;
                        bestErrSum = errSum;
                    }
                }
            }
        }
        if (!hasBest) return false;

        double[] inXs = new double[m];
        double[] inYs = new double[m];
        int inCount = 0;
        for (int k = 0; k < m; k++) {
            if (Math.abs(Math.hypot(rx[k] - bestUx, ry[k] - bestUy) - bestR) <= bestTol) {
                inXs[inCount] = rx[k];
                inYs[inCount] = ry[k];
                inCount++;
            }
        }
        double ux = bestUx;
        double uy = bestUy;
        double r = bestR;
        double[] ref = new double[3];
        if (kasaCircleFit(inXs, inYs, inCount, ref)) {
            double refTol = Math.max(2.2, Math.min(5.5, ref[2] * 0.25));
            int refInliers = 0;
            double refErrSum = 0.0;
            for (int k = 0; k < m; k++) {
                double dev = Math.abs(Math.hypot(rx[k] - ref[0], ry[k] - ref[1]) - ref[2]);
                if (dev <= refTol) {
                    refInliers++;
                    refErrSum += dev;
                }
            }
            if (refInliers > bestInliers || (refInliers == bestInliers && refErrSum <= bestErrSum)) {
                ux = ref[0];
                uy = ref[1];
                r = ref[2];
            }
        }

        double finalTol = Math.max(2.8, Math.min(6.5, r * 0.30));
        int validCount = 0;
        for (int k = 0; k < m; k++) {
            if (Math.abs(Math.hypot(rx[k] - ux, ry[k] - uy) - r) <= finalTol) {
                inXs[validCount] = rx[k];
                inYs[validCount] = ry[k];
                validCount++;
            }
        }
        if (validCount < Math.max(3, (m * 3 + 4) / 5)) return false;

        double sweep = arcSweepAroundCenter(inXs, inYs, validCount, ux, uy, leftHand);
        double minSweep = Math.toRadians(r <= 25.0 ? 35.0 : 45.0);
        if (sweep < minSweep) return false;

        outCenterDiam[0] = ux;
        outCenterDiam[1] = uy;
        outCenterDiam[2] = r * 2.0;
        return true;
    }

    static void estimateRoundaboutCenterFallback(double[] xs, double[] ys, int count,
            boolean leftHand, double[] outCenterDiam) {
        computeRoundaboutCenterFallback(xs, ys, count, leftHand, outCenterDiam);
    }

    private static boolean computeRoundaboutCenterFallback(double[] xs, double[] ys, int count,
            boolean leftHand, double[] outCenterDiam) {
        if (xs == null || ys == null || count <= 0 || outCenterDiam == null || outCenterDiam.length < 3) {
            return false;
        }
        int limit = Math.min(count, Math.min(xs.length, ys.length));
        if (limit <= 0) return false;
        double[] cxs = new double[limit];
        double[] cys = new double[limit];
        int cn = compactRingPoints(xs, ys, limit, cxs, cys);
        if (cn == 0) return false;
        if (cn == 1) {
            outCenterDiam[0] = cxs[0];
            outCenterDiam[1] = cys[0];
            outCenterDiam[2] = 0.0;
            return false;
        }

        int[] bounds = new int[2];
        trimRingSubarc(cxs, cys, cn, leftHand, bounds);
        int lo = bounds[0];
        int m = bounds[1] - lo + 1;
        double[] rx;
        double[] ry;
        if (m >= 2) {
            rx = new double[m];
            ry = new double[m];
            System.arraycopy(cxs, lo, rx, 0, m);
            System.arraycopy(cys, lo, ry, 0, m);
        } else {
            rx = cxs;
            ry = cys;
            m = cn;
        }

        double minX = rx[0], maxX = rx[0], minY = ry[0], maxY = ry[0];
        for (int i = 1; i < m; i++) {
            if (rx[i] < minX) minX = rx[i];
            if (rx[i] > maxX) maxX = rx[i];
            if (ry[i] < minY) minY = ry[i];
            if (ry[i] > maxY) maxY = ry[i];
        }
        double bboxSpan = Math.max(maxX - minX, maxY - minY);
        double bboxDiag = Math.hypot(maxX - minX, maxY - minY);

        int segCount = m - 1;
        double[] mxs = new double[segCount];
        double[] mys = new double[segCount];
        double[] nxs = new double[segCount];
        double[] nys = new double[segCount];
        double[] ws = new double[segCount];
        double sumW = 0.0;
        double mx = 0.0;
        double my = 0.0;
        double nxBar = 0.0;
        double nyBar = 0.0;
        for (int k = 0; k < segCount; k++) {
            double dx = rx[k + 1] - rx[k];
            double dy = ry[k + 1] - ry[k];
            double len = Math.hypot(dx, dy);
            if (len < 1e-6) continue;
            // RHT circles CCW -> inward normal is left (-dy, dx); LHT circles CW -> right (dy, -dx).
            double nx = leftHand ? (dy / len) : (-dy / len);
            double ny = leftHand ? (-dx / len) : (dx / len);
            double smx = 0.5 * (rx[k] + rx[k + 1]);
            double smy = 0.5 * (ry[k] + ry[k + 1]);
            mxs[k] = smx;
            mys[k] = smy;
            nxs[k] = nx;
            nys[k] = ny;
            ws[k] = len;
            sumW += len;
            mx += len * smx;
            my += len * smy;
            nxBar += len * nx;
            nyBar += len * ny;
        }
        if (sumW < 1e-6) {
            outCenterDiam[0] = (minX + maxX) * 0.5;
            outCenterDiam[1] = (minY + maxY) * 0.5;
            outCenterDiam[2] = bboxDiag;
            return false;
        }
        mx /= sumW;
        my /= sumW;
        nxBar /= sumW;
        nyBar /= sumW;

        // Solve C = P + R*(-n) in least-squares form so the center stays exact across 90..360 deg arcs
        // instead of pushing along the entry->exit chord normal (which inverts when sweep > 180 deg).
        double num = 0.0;
        double den = 0.0;
        for (int k = 0; k < segCount; k++) {
            if (ws[k] <= 0.0) continue;
            double wn = ws[k] / sumW;
            double dmx = mxs[k] - mx;
            double dmy = mys[k] - my;
            double dnx = nxs[k] - nxBar;
            double dny = nys[k] - nyBar;
            num += wn * (dmx * dnx + dmy * dny);
            den += wn * (dnx * dnx + dny * dny);
        }
        if (den >= 0.06) {
            double rEst = -num / den;
            if (Double.isFinite(rEst) && rEst >= 1.5) {
                double rUse = Math.min(120.0, Math.max(1.5,
                        Math.min(rEst, Math.max(28.0, bboxSpan * 1.2))));
                outCenterDiam[0] = mx + rUse * nxBar;
                outCenterDiam[1] = my + rUse * nyBar;
                outCenterDiam[2] = Math.max(bboxSpan, rUse * 2.0);
                return true;
            }
        }

        double nMag = Math.hypot(nxBar, nyBar);
        double chord = Math.hypot(rx[m - 1] - rx[0], ry[m - 1] - ry[0]);
        if (nMag >= 0.25 && chord >= 2.0) {
            double offset = Math.max(10.0, Math.min(28.0, chord * 0.42));
            outCenterDiam[0] = mx + (nxBar / nMag) * offset;
            outCenterDiam[1] = my + (nyBar / nMag) * offset;
            outCenterDiam[2] = Math.max(chord, offset * 2.0);
            return false;
        }
        outCenterDiam[0] = (minX + maxX) * 0.5;
        outCenterDiam[1] = (minY + maxY) * 0.5;
        outCenterDiam[2] = bboxDiag;
        return false;
    }

    private static final double MAP_WINDOW_HALF_M = 240.0;

    static int[] resolveMapWindowBounds(double[] cumMeters, int totalVerts, int entryV, int exitV, double halfM) {
        int startV = entryV;
        int endV = exitV;
        while (startV > 0 && cumMeters[entryV] - cumMeters[startV] < halfM) {
            startV--;
        }
        while (endV < totalVerts - 1 && cumMeters[endV] - cumMeters[exitV] < halfM) {
            endV++;
        }
        return new int[] {startV, endV};
    }

    static int interpolateGmmX(int x0, int x1, double t) {
        long dx = (long) x1 - (long) x0;
        if (dx > 0x20000000L) dx -= 0x40000000L;
        else if (dx < -0x20000000L) dx += 0x40000000L;
        return x0 + (int) Math.round(dx * t);
    }

    static int resolveUturnExitIdx(int[] polyX, int[] polyY, double[] polyCum, int count,
            int anchorIdx, double anchorUpm, float bearingDeg) {
        int bestIdx = anchorIdx;
        double bestTurn = -1.0;
        for (int i = anchorIdx; i < count - 1; i++) {
            if (polyCum[i] - polyCum[anchorIdx] > 60.0) break;
            double segLen = Math.hypot(deltaX(polyX[i + 1], polyX[i], anchorUpm),
                    ((long) polyY[i + 1] - (long) polyY[i]) / anchorUpm);
            if (segLen < 0.5) continue;
            double segB = Math.toDegrees(Math.atan2(
                    deltaX(polyX[i + 1], polyX[i], anchorUpm),
                    ((long) polyY[i + 1] - (long) polyY[i]) / anchorUpm));
            double turn = Math.abs(wrap180(segB - bearingDeg));
            if (turn >= 125.0) return i;
            if (polyCum[i] - polyCum[anchorIdx] <= 45.0 && turn > bestTurn) {
                bestTurn = turn;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    private static void offsetDestinationPin(int baseX, int baseY, int destManeuver,
            double destBearingDeg, int[] outXY) {
        int px = baseX;
        int py = baseY;
        if (destManeuver == M_DESTINATION_RIGHT || destManeuver == M_DESTINATION_LEFT) {
            int sign = destManeuver == M_DESTINATION_RIGHT ? 1 : -1;
            double rad = Math.toRadians(destBearingDeg);
            double eastM = sign * 6.0 * Math.cos(rad);
            double northM = -sign * 6.0 * Math.sin(rad);
            double upm = WORLD_SIZE / metersPerWorld(baseY);
            px = baseX + (int) Math.round(eastM * upm);
            py = baseY + (int) Math.round(northM * upm);
        }
        outXY[0] = px;
        outXY[1] = py;
    }

    static final class MapPreview {
        final int maneuver;
        final int focusX;
        final int focusY;
        final int anchorX;
        final int anchorY;
        final float bearingDeg;
        final float spanMeters;
        final float anchorYFrac;
        final int[] polyX;
        final int[] polyY;
        final float[] polyCumM;
        final int polyCount;
        final int anchorIdx;
        final int exitIdx;
        final int entryVertex;
        final int exitVertex;
        final boolean isRoundabout;
        final boolean roundaboutCenterResolved;
        final String roundaboutExit;
        final boolean hasPin;
        final int pinX;
        final int pinY;
        final long key;

        MapPreview(int maneuver, int focusX, int focusY, int anchorX, int anchorY,
                float bearingDeg, float spanMeters, float anchorYFrac,
                int[] polyX, int[] polyY, float[] polyCumM, int polyCount,
                int anchorIdx, int exitIdx, int entryVertex, int exitVertex,
                boolean isRoundabout, String roundaboutExit,
                boolean hasPin, int pinX, int pinY, long key) {
            this(maneuver, focusX, focusY, anchorX, anchorY, bearingDeg, spanMeters, anchorYFrac,
                    polyX, polyY, polyCumM, polyCount, anchorIdx, exitIdx, entryVertex, exitVertex,
                    isRoundabout, false, roundaboutExit, hasPin, pinX, pinY, key);
        }

        MapPreview(int maneuver, int focusX, int focusY, int anchorX, int anchorY,
                float bearingDeg, float spanMeters, float anchorYFrac,
                int[] polyX, int[] polyY, float[] polyCumM, int polyCount,
                int anchorIdx, int exitIdx, int entryVertex, int exitVertex,
                boolean isRoundabout, boolean roundaboutCenterResolved, String roundaboutExit,
                boolean hasPin, int pinX, int pinY, long key) {
            this.maneuver = maneuver;
            this.focusX = focusX;
            this.focusY = focusY;
            this.anchorX = anchorX;
            this.anchorY = anchorY;
            this.bearingDeg = bearingDeg;
            this.spanMeters = spanMeters;
            this.anchorYFrac = anchorYFrac;
            this.polyX = polyX;
            this.polyY = polyY;
            this.polyCumM = polyCumM;
            this.polyCount = polyCount;
            this.anchorIdx = anchorIdx;
            this.exitIdx = exitIdx;
            this.entryVertex = entryVertex;
            this.exitVertex = exitVertex;
            this.isRoundabout = isRoundabout;
            this.roundaboutCenterResolved = roundaboutCenterResolved;
            this.roundaboutExit = roundaboutExit;
            this.hasPin = hasPin;
            this.pinX = pinX;
            this.pinY = pinY;
            this.key = key;
        }
    }

    static final class Snapshot {
        static final Snapshot ENDED = new Snapshot(true, null);
        static final Snapshot HIDDEN = new Snapshot(false, null);

        final boolean ended;
        final TurnPreviewData data;

        private Snapshot(boolean ended, TurnPreviewData data) {
            this.ended = ended;
            this.data = data;
        }
    }

    static final class StepInfo {
        final int maneuver;
        final int distMeters;
        final String distText;
        final int roundaboutSweepDeg;
        final boolean isRoundaboutUturn;
        final float turnDeg;
        final boolean leftHandTraffic;

        StepInfo(int maneuver, int distMeters, int roundaboutSweepDeg, boolean isRoundaboutUturn,
                float turnDeg, boolean leftHandTraffic, int unitMode) {
            this.maneuver = maneuver;
            this.distMeters = Math.max(0, distMeters);
            this.distText = formatDistance(this.distMeters, unitMode);
            this.roundaboutSweepDeg = roundaboutSweepDeg;
            this.isRoundaboutUturn = isRoundaboutUturn;
            this.turnDeg = turnDeg;
            this.leftHandTraffic = leftHandTraffic;
        }

        boolean sameDisplay(StepInfo other) {
            if (other == null) return false;
            return maneuver == other.maneuver
                    && roundaboutSweepDeg == other.roundaboutSweepDeg
                    && isRoundaboutUturn == other.isRoundaboutUturn
                    && Math.round(turnDeg * 10f) == Math.round(other.turnDeg * 10f)
                    && leftHandTraffic == other.leftHandTraffic
                    && distText.equals(other.distText);
        }
    }

    final int rawStepNumber;
    final int displayStepNumber;
    final StepInfo[] steps;
    final int stepCount;
    final boolean isRoundabout;
    final String roundaboutExit;
    final int roundaboutSweepDeg;
    final boolean isRoundaboutUturn;
    final boolean leftHandTraffic;
    final boolean allowDimBranch;
    final boolean hasChainStep;
    final int unitMode;
    final float vehicleDistM;
    final MapPreview mapPreview;
    final MapPreview nextMapPreview;
    final MapPreview[] upcomingMapPreviews;

    private static volatile Fields cachedFields;
    private static volatile boolean fieldsFailed;
    private static volatile boolean parseErrorLogged;

    private static final Object MAP_CACHE_LOCK = new Object();
    private static WeakReference<Object> cachedRouteRef;
    private static int cachedS0Idx = -1;
    private static int cachedS1Idx = -1;
    private static int cachedS0Vertex = -1;
    private static MapPreview cachedCurMap;
    private static MapPreview cachedNextMap;
    private static MapPreview[] cachedUpcomingMaps = EMPTY_MAP_PREVIEWS;
    private static boolean cachedMapValid;

    private TurnPreviewData(
            int rawStepNumber,
            int displayStepNumber,
            StepInfo[] steps,
            int stepCount,
            boolean isRoundabout,
            String roundaboutExit,
            int roundaboutSweepDeg,
            boolean isRoundaboutUturn,
            boolean leftHandTraffic,
            boolean allowDimBranch,
            boolean hasChainStep,
            int unitMode,
            float vehicleDistM,
            MapPreview mapPreview,
            MapPreview nextMapPreview) {
        this.rawStepNumber = rawStepNumber;
        this.displayStepNumber = displayStepNumber;
        this.steps = steps;
        this.stepCount = stepCount;
        this.isRoundabout = isRoundabout;
        this.roundaboutExit = roundaboutExit;
        this.roundaboutSweepDeg = roundaboutSweepDeg;
        this.isRoundaboutUturn = isRoundaboutUturn;
        this.leftHandTraffic = leftHandTraffic;
        this.allowDimBranch = allowDimBranch;
        this.hasChainStep = hasChainStep;
        this.unitMode = unitMode;
        this.vehicleDistM = vehicleDistM;
        this.mapPreview = mapPreview;
        this.nextMapPreview = nextMapPreview;
        this.upcomingMapPreviews = nextMapPreview != null
                ? new MapPreview[] {nextMapPreview} : EMPTY_MAP_PREVIEWS;
    }

    TurnPreviewData(
            int rawStepNumber,
            int displayStepNumber,
            StepInfo[] steps,
            int stepCount,
            boolean isRoundabout,
            String roundaboutExit,
            int roundaboutSweepDeg,
            boolean isRoundaboutUturn,
            boolean leftHandTraffic,
            boolean allowDimBranch,
            boolean hasChainStep,
            int unitMode,
            float vehicleDistM,
            MapPreview mapPreview,
            MapPreview[] upcomingMapPreviews) {
        this.rawStepNumber = rawStepNumber;
        this.displayStepNumber = displayStepNumber;
        this.steps = steps;
        this.stepCount = stepCount;
        this.isRoundabout = isRoundabout;
        this.roundaboutExit = roundaboutExit;
        this.roundaboutSweepDeg = roundaboutSweepDeg;
        this.isRoundaboutUturn = isRoundaboutUturn;
        this.leftHandTraffic = leftHandTraffic;
        this.allowDimBranch = allowDimBranch;
        this.hasChainStep = hasChainStep;
        this.unitMode = unitMode;
        this.vehicleDistM = vehicleDistM;
        this.mapPreview = mapPreview;
        this.upcomingMapPreviews = upcomingMapPreviews != null
                ? upcomingMapPreviews : EMPTY_MAP_PREVIEWS;
        this.nextMapPreview = this.upcomingMapPreviews.length > 0
                ? this.upcomingMapPreviews[0] : null;
    }

    boolean sameDisplay(TurnPreviewData other) {
        if (other == null) return false;
        if (rawStepNumber != other.rawStepNumber
                || displayStepNumber != other.displayStepNumber
                || stepCount != other.stepCount
                || isRoundabout != other.isRoundabout
                || roundaboutSweepDeg != other.roundaboutSweepDeg
                || isRoundaboutUturn != other.isRoundaboutUturn
                || leftHandTraffic != other.leftHandTraffic
                || allowDimBranch != other.allowDimBranch
                || hasChainStep != other.hasChainStep
                || unitMode != other.unitMode
                || !roundaboutExit.equals(other.roundaboutExit)) {
            return false;
        }
        for (int i = 0; i < stepCount; i++) {
            if (!steps[i].sameDisplay(other.steps[i])) return false;
        }
        long myKey = mapPreview == null ? 0L : mapPreview.key;
        long otherKey = other.mapPreview == null ? 0L : other.mapPreview.key;
        if (myKey != otherKey) return false;
        if (mapPreview != null
                && Math.min(vehicleDistM, other.vehicleDistM) <= mapPreview.spanMeters * 0.95f) {
            if (Math.round(vehicleDistM * 2f) != Math.round(other.vehicleDistM * 2f)) return false;
        }
        return true;
    }

    /**
     * Reads one guidance snapshot. {@code ended} is true only when navigation has
     * genuinely stopped (null route, next destination reached, or route completed);
     * a transient reroute or new-route request is {@code HIDDEN}, so the long-press
     * stock toggle survives it.
     */
    static Snapshot read(Object guidedRoute, int unitMode) {
        return read(guidedRoute, unitMode, false);
    }

    private static void clearMapCache() {
        synchronized (MAP_CACHE_LOCK) {
            cachedRouteRef = null;
            cachedCurMap = null;
            cachedNextMap = null;
            cachedUpcomingMaps = EMPTY_MAP_PREVIEWS;
            cachedS0Idx = -1;
            cachedS1Idx = -1;
            cachedS0Vertex = -1;
            cachedMapValid = false;
        }
    }

    static Snapshot read(Object guidedRoute, int unitMode, boolean includeMapPreview) {
        if (guidedRoute == null) {
            clearMapCache();
            return Snapshot.ENDED;
        }
        Fields f = resolveFields(guidedRoute);
        if (f == null) return Snapshot.HIDDEN;
        try {
            return parseWithFields(guidedRoute, f, unitMode, includeMapPreview);
        } catch (ReflectiveOperationException | RuntimeException e) {
            if (!parseErrorLogged) {
                parseErrorLogged = true;
                Log.w(TAG, "Cannot parse Maps route state for TurnPreview", e);
            }
            return Snapshot.HIDDEN;
        }
    }

    /** Lightweight check for genuine trip completion (matches {@link Snapshot#ended} in {@link #read}). */
    static boolean isEnded(Object guidedRoute) {
        if (guidedRoute == null) {
            clearMapCache();
            return true;
        }
        Fields f = resolveFields(guidedRoute);
        if (f == null) return false;
        try {
            if (f.rerouting.getBoolean(guidedRoute)
                    || f.newRouteRequested.getBoolean(guidedRoute)) {
                return false;
            }
            if (f.nextDestinationReached.getBoolean(guidedRoute)) {
                clearMapCache();
                return true;
            }
            Object progress = f.progress.invoke(guidedRoute);
            boolean ended = progress == null || f.routeCompleted.getBoolean(progress);
            if (ended) clearMapCache();
            return ended;
        } catch (ReflectiveOperationException | RuntimeException e) {
            if (!parseErrorLogged) {
                parseErrorLogged = true;
                Log.w(TAG, "Cannot parse Maps route state for TurnPreview", e);
            }
            return false;
        }
    }

    private static Fields resolveFields(Object guidedRoute) {
        if (fieldsFailed) return null;
        Fields f = cachedFields;
        if (f == null) {
            try {
                f = new Fields(guidedRoute.getClass());
                cachedFields = f;
            } catch (ReflectiveOperationException e) {
                if (!fieldsFailed) {
                    fieldsFailed = true;
                    Log.w(TAG, "Cannot read Maps route fields for TurnPreview", e);
                }
                return null;
            }
        }
        return f;
    }

    private static Snapshot parseWithFields(Object guidedRoute, Fields f, int unitMode,
            boolean includeMapPreview)
            throws ReflectiveOperationException {
        if (f.rerouting.getBoolean(guidedRoute)
                || f.newRouteRequested.getBoolean(guidedRoute)) {
            return Snapshot.HIDDEN;
        }
        if (f.nextDestinationReached.getBoolean(guidedRoute)) {
            clearMapCache();
            return Snapshot.ENDED;
        }
        Object progress = f.progress.invoke(guidedRoute);
        if (progress == null || f.routeCompleted.getBoolean(progress)) {
            clearMapCache();
            return Snapshot.ENDED;
        }

        Object route = f.route.get(progress);
        Object curStep = f.curStep.get(progress);
        if (route == null || curStep == null) return Snapshot.HIDDEN;

        Object[] steps = (Object[]) f.steps.get(route);
        if (steps == null || steps.length == 0) return Snapshot.HIDDEN;

        int metersToNext = f.metersToNextStep.getInt(progress);
        int metersRemaining = f.metersRemaining.getInt(progress);
        if (metersToNext < 0 && metersRemaining < 0) return Snapshot.HIDDEN;

        int rawStepNumber = f.stepNumber.getInt(curStep);
        int curIdx = -1;
        if (rawStepNumber >= 0 && rawStepNumber < steps.length && steps[rawStepNumber] == curStep) {
            curIdx = rawStepNumber;
        } else {
            for (int i = 0; i < steps.length; i++) {
                if (steps[i] == curStep) {
                    curIdx = i;
                    break;
                }
            }
        }
        if (curIdx < 0) return Snapshot.HIDDEN;

        String curType = enumName(f.maneuverType.get(curStep));
        int startIdx = curIdx;
        if (("DEPART".equals(curType) || ("MANEUVER_UNKNOWN".equals(curType) && curIdx == 0))
                && startIdx + 1 < steps.length) {
            startIdx++;
        }

        double[] cumMeters = (double[]) f.cumMeters.get(route);
        double metersFromStart = f.metersFromStart.getDouble(progress);
        Object polyView = f.polyView.invoke(route);

        Object s0Obj = steps[startIdx];
        String mType0 = enumName(f.maneuverType.get(s0Obj));
        String side0 = enumName(f.turnSide.get(s0Obj));
        String shape0 = enumName(f.turnShape.get(s0Obj));
        boolean lht0 = "LEFT".equals(enumName(f.drivingSide.get(s0Obj)));
        int s0Vertex = f.polylineVertexOffset.getInt(s0Obj);
        int m0 = resolveStepManeuver(mType0, side0, shape0, lht0, polyView, s0Vertex, s0Obj, f);
        if (m0 == M_UNSUPPORTED) return Snapshot.HIDDEN;

        int dist0;
        if (startIdx == curIdx && metersToNext >= 0) {
            dist0 = metersToNext;
        } else if (cumMeters != null && s0Vertex >= 0 && s0Vertex < cumMeters.length
                && Double.isFinite(metersFromStart) && metersFromStart >= 0) {
            dist0 = Math.max(0, (int) Math.round(cumMeters[s0Vertex] - metersFromStart));
        } else if (metersToNext > 0) {
            dist0 = metersToNext;
        } else {
            dist0 = Math.max(0, f.distanceFromPrevStepMeters.getInt(s0Obj));
        }

        if (isDestination(m0) && (dist0 <= 20 || (metersRemaining >= 0 && metersRemaining <= 20))) {
            return Snapshot.HIDDEN;
        }

        Object rawPrevStep = startIdx > 0 ? steps[startIdx - 1] : null;
        Object rawNextStep = startIdx + 1 < steps.length ? steps[startIdx + 1] : null;
        int displayStepNumber = f.stepNumber.getInt(s0Obj);
        int rbSweep0 = 0;
        boolean rbUturn0 = false;
        if (m0 == M_ROUNDABOUT) {
            rbSweep0 = resolveRoundaboutSweep(steps, startIdx,
                    mType0, side0, shape0, lht0, polyView, f);
            rbUturn0 = "TURN_UTURN".equals(shape0) || rbSweep0 >= ROUNDABOUT_UTURN_MIN_DEG;
            if (!rbUturn0) {
                rbSweep0 = clamp(rbSweep0, ROUNDABOUT_MIN_SWEEP_DEG, ROUNDABOUT_MAX_SWEEP_DEG);
            }
        }
        float turn0Deg = resolveSanitizedTurnDeg(polyView, s0Vertex, s0Obj, m0, f);

        StepInfo[] outSteps = new StepInfo[2];
        outSteps[0] = new StepInfo(m0, dist0, rbSweep0, rbUturn0, turn0Deg, lht0, unitMode);
        int countSteps = 1;

        int nextStepIdx = -1;
        if (!isDestination(m0)) {
            int prevV = s0Vertex;
            int legDist = 0;
            for (int k = startIdx + 1; k < steps.length; k++) {
                Object cand = steps[k];
                int leg = f.distanceFromPrevStepMeters.getInt(cand);
                int v = f.polylineVertexOffset.getInt(cand);
                if (leg <= 0 && cumMeters != null && prevV >= 0 && v > prevV && v < cumMeters.length) {
                    leg = Math.max(0, (int) Math.round(cumMeters[v] - cumMeters[prevV]));
                }
                legDist += Math.max(0, leg);
                if (v >= 0) prevV = v;
                String candType = enumName(f.maneuverType.get(cand));
                if (k == startIdx + 1 && isRoundaboutEntry(mType0)
                        && "ROUNDABOUT_EXIT".equals(candType)) {
                    continue;
                }
                if ("NAME_CHANGE".equals(candType)) continue;
                String candSide = enumName(f.turnSide.get(cand));
                String candShape = enumName(f.turnShape.get(cand));
                boolean candLht = "LEFT".equals(enumName(f.drivingSide.get(cand)));
                int candM = resolveStepManeuver(candType, candSide, candShape, candLht, polyView, v, cand, f);
                if (candM != M_UNSUPPORTED) {
                    nextStepIdx = k;
                    int rbSweep1 = 0;
                    boolean rbUturn1 = false;
                    if (candM == M_ROUNDABOUT) {
                        rbSweep1 = resolveRoundaboutSweep(steps, k,
                                candType, candSide, candShape, candLht, polyView, f);
                        rbUturn1 = "TURN_UTURN".equals(candShape) || rbSweep1 >= ROUNDABOUT_UTURN_MIN_DEG;
                        if (!rbUturn1) {
                            rbSweep1 = clamp(rbSweep1, ROUNDABOUT_MIN_SWEEP_DEG, ROUNDABOUT_MAX_SWEEP_DEG);
                        }
                    }
                    float turn1Deg = resolveSanitizedTurnDeg(polyView, v, cand, candM, f);
                    outSteps[1] = new StepInfo(candM, legDist, rbSweep1, rbUturn1, turn1Deg, candLht, unitMode);
                    countSteps = 2;
                }
                break;
            }
        }

        boolean isRoundabout = m0 == M_ROUNDABOUT;
        String roundaboutExit = isRoundabout ? resolveRoundaboutExit(s0Obj, rawNextStep, mType0, f) : "";
        if (isRoundabout && roundaboutExit.isEmpty() && "ROUNDABOUT_EXIT".equals(mType0) && rawPrevStep != null) {
            String prevType0 = enumName(f.maneuverType.get(rawPrevStep));
            if (isRoundaboutEntry(prevType0)) {
                roundaboutExit = resolveRoundaboutExit(rawPrevStep, s0Obj, prevType0, f);
            }
        }
        int roundaboutSweepDeg = outSteps[0].roundaboutSweepDeg;
        boolean isRoundaboutUturn = outSteps[0].isRoundaboutUturn;
        boolean leftHandTraffic = outSteps[0].leftHandTraffic;
        boolean allowDimBranch = "FORK".equals(mType0)
                || "OFF_RAMP".equals(mType0)
                || "MERGE".equals(mType0);
        boolean hasChainStep = isChainedTurn(m0, allowDimBranch, countSteps >= 2 && outSteps[1] != null,
                outSteps[1] != null ? outSteps[1].maneuver : M_UNSUPPORTED,
                outSteps[1] != null ? outSteps[1].distMeters : 0,
                turn0Deg, outSteps[1] != null ? outSteps[1].turnDeg : 0f);

        float vehicleDistM = (float) dist0;
        if (cumMeters != null && s0Vertex >= 0 && s0Vertex < cumMeters.length
                && Double.isFinite(metersFromStart) && metersFromStart >= 0) {
            double signedM = cumMeters[s0Vertex] - metersFromStart;
            if (signedM < -MAP_WINDOW_HALF_M) signedM = -MAP_WINDOW_HALF_M;
            vehicleDistM = (float) signedM;
        }

        MapPreview curMap = null;
        MapPreview nextMap = null;
        MapPreview[] upcomingMaps = EMPTY_MAP_PREVIEWS;
        if (includeMapPreview) {
            boolean cacheHit;
            synchronized (MAP_CACHE_LOCK) {
                Object routeRefGet = cachedRouteRef != null ? cachedRouteRef.get() : null;
                cacheHit = routeRefGet == route && cachedS0Idx == startIdx && cachedS1Idx == nextStepIdx
                        && cachedS0Vertex == s0Vertex && cachedMapValid;
                if (cacheHit) {
                    curMap = cachedCurMap;
                    nextMap = cachedNextMap;
                    upcomingMaps = cachedUpcomingMaps;
                }
            }
            if (!cacheHit) {
                curMap = buildMapPreview(steps, startIdx, m0, mType0, true,
                        polyView, cumMeters, f, hasChainStep,
                        countSteps >= 2 && outSteps[1] != null ? outSteps[1].distMeters : 0,
                        roundaboutExit);
                int[] maneuvers = new int[steps.length];
                Arrays.fill(maneuvers, M_UNSUPPORTED);
                String[] rawTypes = new String[steps.length];
                rawTypes[startIdx] = mType0;
                maneuvers[startIdx] = m0;
                for (int i = startIdx + 1, found = 0; i < steps.length && found < PREFETCH_STEP_COUNT; i++) {
                    String rt = enumName(f.maneuverType.get(steps[i]));
                    rawTypes[i] = rt;
                    if ("NAME_CHANGE".equals(rt)) {
                        maneuvers[i] = M_STRAIGHT;
                        continue;
                    }
                    if ("ROUNDABOUT_EXIT".equals(rt) && isRoundaboutEntry(rawTypes[i - 1])) {
                        maneuvers[i] = M_ROUNDABOUT;
                        continue;
                    }
                    int rm = resolveStepManeuver(rt, enumName(f.turnSide.get(steps[i])),
                            enumName(f.turnShape.get(steps[i])),
                            "LEFT".equals(enumName(f.drivingSide.get(steps[i]))),
                            polyView, f.polylineVertexOffset.getInt(steps[i]), steps[i], f);
                    maneuvers[i] = rm;
                    if (rm != M_DEPART && rm != M_UNSUPPORTED) {
                        found++;
                        if (isDestination(rm)) break;
                    }
                }
                int[] upcomingIdx = selectPrefetchStepIndices(maneuvers, rawTypes,
                        startIdx, PREFETCH_STEP_COUNT);
                MapPreview[] built = new MapPreview[upcomingIdx.length];
                int builtCount = 0;
                for (int u = 0; u < upcomingIdx.length; u++) {
                    int idx = upcomingIdx[u];
                    Object nObj = steps[idx];
                    int nm = maneuvers[idx];
                    String nType = rawTypes[idx];
                    String nExit = nm == M_ROUNDABOUT
                            ? resolveRoundaboutExit(nObj, idx + 1 < steps.length ? steps[idx + 1] : null, nType, f)
                            : "";
                    float nTurnDeg = resolveSanitizedTurnDeg(polyView,
                            f.polylineVertexOffset.getInt(nObj), nObj, nm, f);
                    boolean nAllowDim = "FORK".equals(nType)
                            || "OFF_RAMP".equals(nType) || "MERGE".equals(nType);
                    int nNextIdx = -1;
                    int nNextM = M_UNSUPPORTED;
                    int nNextDist = 0;
                    float nNextTurnDeg = 0f;
                    if (!isDestination(nm)) {
                        int legDist = 0;
                        int prevV = f.polylineVertexOffset.getInt(nObj);
                        for (int k = idx + 1; k < steps.length; k++) {
                            Object cand = steps[k];
                            int leg = f.distanceFromPrevStepMeters.getInt(cand);
                            int v = f.polylineVertexOffset.getInt(cand);
                            if (leg <= 0 && cumMeters != null && prevV >= 0 && v > prevV
                                    && v < cumMeters.length) {
                                leg = Math.max(0, (int) Math.round(cumMeters[v] - cumMeters[prevV]));
                            }
                            legDist += Math.max(0, leg);
                            if (v >= 0) prevV = v;
                            String candType = enumName(f.maneuverType.get(cand));
                            if (k == idx + 1 && isRoundaboutEntry(nType)
                                    && "ROUNDABOUT_EXIT".equals(candType)) {
                                continue;
                            }
                            if ("NAME_CHANGE".equals(candType)) continue;
                            int candM = resolveStepManeuver(candType, enumName(f.turnSide.get(cand)),
                                    enumName(f.turnShape.get(cand)),
                                    "LEFT".equals(enumName(f.drivingSide.get(cand))),
                                    polyView, v, cand, f);
                            if (candM != M_UNSUPPORTED) {
                                nNextIdx = k;
                                nNextM = candM;
                                nNextDist = legDist;
                                nNextTurnDeg = resolveSanitizedTurnDeg(polyView, v, cand, candM, f);
                            }
                            break;
                        }
                    }
                    boolean nChained = isChainedTurn(nm, nAllowDim, nNextIdx >= 0,
                            nNextM, nNextDist, nTurnDeg, nNextTurnDeg);
                    MapPreview builtMap = buildMapPreview(steps, idx, nm, nType, false,
                            polyView, cumMeters, f, nChained, nNextDist, nExit);
                    if (builtMap != null) built[builtCount++] = builtMap;
                }
                if (builtCount == 0) {
                    upcomingMaps = EMPTY_MAP_PREVIEWS;
                } else if (builtCount == built.length) {
                    upcomingMaps = built;
                } else {
                    MapPreview[] trimmed = new MapPreview[builtCount];
                    System.arraycopy(built, 0, trimmed, 0, builtCount);
                    upcomingMaps = trimmed;
                }
                nextMap = upcomingMaps.length > 0 ? upcomingMaps[0] : null;
                synchronized (MAP_CACHE_LOCK) {
                    cachedRouteRef = new WeakReference<>(route);
                    cachedS0Idx = startIdx;
                    cachedS1Idx = nextStepIdx;
                    cachedS0Vertex = s0Vertex;
                    cachedCurMap = curMap;
                    cachedNextMap = nextMap;
                    cachedUpcomingMaps = upcomingMaps;
                    cachedMapValid = true;
                }
            }
        }

        return new Snapshot(false, new TurnPreviewData(
                rawStepNumber,
                displayStepNumber,
                outSteps,
                countSteps,
                isRoundabout,
                roundaboutExit,
                roundaboutSweepDeg,
                isRoundaboutUturn,
                leftHandTraffic,
                allowDimBranch,
                hasChainStep,
                unitMode,
                vehicleDistM,
                curMap,
                upcomingMaps));
    }

    private static MapPreview buildMapPreview(
            Object[] steps,
            int stepIdx,
            int m,
            String mType,
            boolean current,
            Object polyView,
            double[] cumMeters,
            Fields f,
            boolean hasChainStep,
            int chainDistM,
            String roundaboutExitStr) throws ReflectiveOperationException {
        if (m == M_DEPART || m == M_UNSUPPORTED || "NAME_CHANGE".equals(mType)) return null;
        if (polyView == null || stepIdx < 0 || stepIdx >= steps.length) return null;
        int totalVerts = (Integer) f.polyCount.invoke(polyView);
        if (totalVerts < 2) return null;
        int sVertex = f.polylineVertexOffset.getInt(steps[stepIdx]);
        if (sVertex < 0 || sVertex >= totalVerts) return null;

        Object anchorPt = f.polyGet.invoke(polyView, sVertex);
        if (anchorPt == null) return null;
        int anchorX = f.ptX.getInt(anchorPt);
        int anchorY = f.ptY.getInt(anchorPt);
        double anchorUpm = (Double) f.ptUnitsPerMeter.invoke(anchorPt);
        if (!Double.isFinite(anchorUpm) || anchorUpm <= 0.1) anchorUpm = 26.8;

        int entryV = sVertex;
        int exitV = sVertex;
        int entryStepIdx = stepIdx;
        Object entryStep = steps[stepIdx];
        boolean leftHand = "LEFT".equals(enumName(f.drivingSide.get(steps[stepIdx])));

        if (m == M_ROUNDABOUT) {
            Object prevSt = stepIdx > 0 ? steps[stepIdx - 1] : null;
            Object nextSt = stepIdx + 1 < steps.length ? steps[stepIdx + 1] : null;
            String prevType = prevSt != null ? enumName(f.maneuverType.get(prevSt)) : "";
            String nextType = nextSt != null ? enumName(f.maneuverType.get(nextSt)) : "";
            if ("ROUNDABOUT_EXIT".equals(mType) && prevSt != null && isRoundaboutEntry(prevType)) {
                int prevV = f.polylineVertexOffset.getInt(prevSt);
                if (prevV >= 0 && prevV < sVertex) {
                    entryV = prevV;
                    exitV = sVertex;
                    entryStepIdx = stepIdx - 1;
                    entryStep = prevSt;
                }
            } else if (isRoundaboutEntry(mType) && nextSt != null && "ROUNDABOUT_EXIT".equals(nextType)) {
                int nextV = f.polylineVertexOffset.getInt(nextSt);
                if (nextV > sVertex && nextV < totalVerts) {
                    exitV = nextV;
                }
            } else if (isRoundaboutEntry(mType)) {
                double inDegTmp = samplePolylineBearing(polyView, entryV, false, f);
                int nextValidV = -1;
                if (nextSt != null) {
                    int nv = f.polylineVertexOffset.getInt(nextSt);
                    if (nv > sVertex && nv < totalVerts) nextValidV = nv;
                }
                RoundaboutExitEstimate est = estimateRoundaboutExit(
                        polyView, entryV, nextValidV, inDegTmp, leftHand, f);
                if (est != null && est.exitVertex > entryV && est.exitVertex < totalVerts) {
                    exitV = est.exitVertex;
                }
            }
        }

        boolean useCum = cumMeters != null && cumMeters.length == totalVerts;
        int startV = entryV;
        int endV = exitV;
        if (useCum) {
            int[] bounds = resolveMapWindowBounds(cumMeters, totalVerts, entryV, exitV, MAP_WINDOW_HALF_M);
            startV = bounds[0];
            endV = bounds[1];
        } else {
            double acc = 0.0;
            Object prevPt = f.polyGet.invoke(polyView, entryV);
            if (prevPt != null) {
                int prevX = f.ptX.getInt(prevPt);
                int prevY = f.ptY.getInt(prevPt);
                while (startV > 0 && acc < MAP_WINDOW_HALF_M) {
                    Object pt = f.polyGet.invoke(polyView, startV - 1);
                    if (pt == null) break;
                    int px = f.ptX.getInt(pt);
                    int py = f.ptY.getInt(pt);
                    acc += Math.hypot(deltaX(px, prevX, anchorUpm),
                            ((long) py - (long) prevY) / anchorUpm);
                    prevX = px;
                    prevY = py;
                    startV--;
                }
            }
            acc = 0.0;
            prevPt = f.polyGet.invoke(polyView, exitV);
            if (prevPt != null) {
                int prevX = f.ptX.getInt(prevPt);
                int prevY = f.ptY.getInt(prevPt);
                while (endV < totalVerts - 1 && acc < MAP_WINDOW_HALF_M) {
                    Object pt = f.polyGet.invoke(polyView, endV + 1);
                    if (pt == null) break;
                    int px = f.ptX.getInt(pt);
                    int py = f.ptY.getInt(pt);
                    acc += Math.hypot(deltaX(px, prevX, anchorUpm),
                            ((long) py - (long) prevY) / anchorUpm);
                    prevX = px;
                    prevY = py;
                    endV++;
                }
            }
        }

        int maxVerts = 160;
        int spanVerts = Math.max(1, endV - startV + 1);
        int[] tmpX = new int[spanVerts];
        int[] tmpY = new int[spanVerts];
        double[] tmpCum = new double[spanVerts];
        int[] tmpVert = new int[spanVerts];
        int count = 0;
        double cumAcc = 0.0;
        double lastX = 0.0;
        double lastY = 0.0;
        boolean haveLast = false;
        double minSpacingSq = 2.25;

        for (int v = startV; v <= endV; v++) {
            Object pt = f.polyGet.invoke(polyView, v);
            if (pt == null) continue;
            int px = f.ptX.getInt(pt);
            int py = f.ptY.getInt(pt);
            double ex = deltaX(px, anchorX, anchorUpm);
            double ny = ((long) py - (long) anchorY) / anchorUpm;
            boolean mustKeep = v == startV || v == endV || v == entryV || v == sVertex || v == exitV;
            if (haveLast && !mustKeep) {
                double dx = ex - lastX;
                double dy = ny - lastY;
                if (dx * dx + dy * dy < minSpacingSq) continue;
            }
            if (!useCum && haveLast) {
                cumAcc += Math.hypot(ex - lastX, ny - lastY);
            }
            double vm = useCum ? cumMeters[v] : cumAcc;
            tmpX[count] = px;
            tmpY[count] = py;
            tmpCum[count] = vm;
            tmpVert[count] = v;
            count++;
            lastX = ex;
            lastY = ny;
            haveLast = true;
        }
        int entryPos0 = -1;
        int exitPos0 = -1;
        for (int i = 0; i < count; i++) {
            if (tmpVert[i] == entryV) entryPos0 = i;
            if (tmpVert[i] == exitV) exitPos0 = i;
        }
        boolean clippedEnd = false;
        if (entryPos0 >= 1 && tmpCum[entryPos0] - tmpCum[0] > MAP_WINDOW_HALF_M) {
            double loTarget = tmpCum[entryPos0] - MAP_WINDOW_HALF_M;
            int drop = 0;
            while (drop < entryPos0 - 1 && tmpCum[drop + 1] <= loTarget) {
                drop++;
            }
            if (drop > 0) {
                System.arraycopy(tmpX, drop, tmpX, 0, count - drop);
                System.arraycopy(tmpY, drop, tmpY, 0, count - drop);
                System.arraycopy(tmpCum, drop, tmpCum, 0, count - drop);
                System.arraycopy(tmpVert, drop, tmpVert, 0, count - drop);
                count -= drop;
                entryPos0 -= drop;
                if (exitPos0 >= 0) exitPos0 -= drop;
            }
            if (count >= 2) {
                double span0 = tmpCum[1] - tmpCum[0];
                double t0 = span0 > 0.001 ? (loTarget - tmpCum[0]) / span0 : 0.0;
                if (t0 < 0.0) t0 = 0.0;
                if (t0 > 1.0) t0 = 1.0;
                tmpX[0] = interpolateGmmX(tmpX[0], tmpX[1], t0);
                tmpY[0] = tmpY[0] + (int) Math.round((tmpY[1] - tmpY[0]) * t0);
                tmpCum[0] = loTarget;
                tmpVert[0] = -1;
            }
        }
        if (exitPos0 >= 0 && exitPos0 < count - 1 && tmpCum[count - 1] - tmpCum[exitPos0] > MAP_WINDOW_HALF_M) {
            double hiTarget = tmpCum[exitPos0] + MAP_WINDOW_HALF_M;
            while (count > exitPos0 + 2 && tmpCum[count - 2] >= hiTarget) {
                count--;
            }
            if (count >= 2) {
                double span1 = tmpCum[count - 1] - tmpCum[count - 2];
                double t1 = span1 > 0.001 ? (hiTarget - tmpCum[count - 2]) / span1 : 0.0;
                if (t1 < 0.0) t1 = 0.0;
                if (t1 > 1.0) t1 = 1.0;
                tmpX[count - 1] = interpolateGmmX(tmpX[count - 2], tmpX[count - 1], t1);
                tmpY[count - 1] = tmpY[count - 2]
                        + (int) Math.round((tmpY[count - 1] - tmpY[count - 2]) * t1);
                tmpCum[count - 1] = hiTarget;
                tmpVert[count - 1] = -1;
                clippedEnd = true;
            }
        }
        if (count < 2) return null;

        if (count > maxVerts) {
            int entryPos = -1;
            int anchorPos = -1;
            int exitPos = -1;
            for (int i = 0; i < count; i++) {
                if (tmpVert[i] == entryV) entryPos = i;
                if (tmpVert[i] == sVertex) anchorPos = i;
                if (tmpVert[i] == exitV) exitPos = i;
            }
            boolean[] keep = new boolean[count];
            int mustCount = 0;
            int[] mustIdx = {0, count - 1, entryPos, anchorPos, exitPos};
            for (int k = 0; k < mustIdx.length; k++) {
                int mi = mustIdx[k];
                if (mi >= 0 && mi < count && !keep[mi]) {
                    keep[mi] = true;
                    mustCount++;
                }
            }
            int budget = maxVerts - mustCount;
            int nonMust = count - mustCount;
            if (budget > 0 && nonMust > 0) {
                int seen = 0;
                int picked = 0;
                for (int i = 0; i < count && picked < budget; i++) {
                    if (keep[i]) continue;
                    seen++;
                    if ((long) seen * budget >= (long) picked * nonMust) {
                        keep[i] = true;
                        picked++;
                    }
                }
            }
            int[] selX = new int[maxVerts];
            int[] selY = new int[maxVerts];
            double[] selCum = new double[maxVerts];
            int[] selVert = new int[maxVerts];
            int out = 0;
            for (int i = 0; i < count && out < maxVerts; i++) {
                if (!keep[i]) continue;
                selX[out] = tmpX[i];
                selY[out] = tmpY[i];
                selCum[out] = tmpCum[i];
                selVert[out] = tmpVert[i];
                out++;
            }
            tmpX = selX;
            tmpY = selY;
            tmpCum = selCum;
            tmpVert = selVert;
            count = out;
            if (count < 2) return null;
        }

        int anchorIdx = -1;
        int entryIdx = -1;
        int exitIdx = -1;
        for (int i = 0; i < count; i++) {
            if (tmpVert[i] == sVertex) anchorIdx = i;
            if (tmpVert[i] == entryV) entryIdx = i;
            if (tmpVert[i] == exitV) exitIdx = i;
        }
        if (anchorIdx < 0 || entryIdx < 0) return null;
        if (exitIdx < 0) exitIdx = anchorIdx;

        int[] polyX = new int[count];
        int[] polyY = new int[count];
        float[] polyCumM = new float[count];
        System.arraycopy(tmpX, 0, polyX, 0, count);
        System.arraycopy(tmpY, 0, polyY, 0, count);
        double baseCum = tmpCum[0];
        for (int i = 0; i < count; i++) {
            polyCumM[i] = (float) Math.max(0.0, tmpCum[i] - baseCum);
        }

        int entryX = polyX[entryIdx];
        int entryY = polyY[entryIdx];
        float spanMeters;
        float anchorYFrac;
        int focusX = anchorX;
        int focusY = anchorY;
        int pinX = anchorX;
        int pinY = anchorY;
        boolean hasPin = false;
        int[] pinBuf = new int[2];

        boolean roundaboutCenterResolved = false;

        if (m == M_ROUNDABOUT) {
            int ringCount = exitIdx - entryIdx + 1;
            if (ringCount >= 3) {
                double[] xs = new double[ringCount];
                double[] ys = new double[ringCount];
                for (int i = 0; i < ringCount; i++) {
                    xs[i] = deltaX(polyX[entryIdx + i], entryX, anchorUpm);
                    ys[i] = ((long) polyY[entryIdx + i] - (long) entryY) / anchorUpm;
                }
                double[] center = new double[3];
                if (estimateRoundaboutCenter(xs, ys, ringCount, leftHand, center)) {
                    roundaboutCenterResolved = true;
                } else {
                    roundaboutCenterResolved = computeRoundaboutCenterFallback(xs, ys, ringCount, leftHand, center);
                }
                double upm = WORLD_SIZE / metersPerWorld(entryY);
                focusX = entryX + (int) Math.round(center[0] * upm);
                focusY = entryY + (int) Math.round(center[1] * upm);
                double diam = center[2];
                spanMeters = clampFloat((float) (diam * 3.2), 140f, 260f);
            } else {
                spanMeters = 165f;
            }
            anchorYFrac = 0.50f;
        } else if (m == M_FORK_LEFT || m == M_FORK_RIGHT
                || m == M_OFF_RAMP_LEFT || m == M_OFF_RAMP_RIGHT
                || m == M_MERGE_LEFT || m == M_MERGE_RIGHT
                || m == M_MERGE) {
            spanMeters = 165f;
            anchorYFrac = 0.56f;
        } else if (m == M_UTURN_LEFT || m == M_UTURN_RIGHT) {
            spanMeters = 115f;
            anchorYFrac = 0.42f;
        } else if (isDestination(m)) {
            spanMeters = 105f;
            anchorYFrac = 0.56f;
        } else {
            spanMeters = computeTurnSpanMeters(hasChainStep, chainDistM);
            anchorYFrac = 0.56f;
        }

        double bearingD = resolveMapApproachBearing(
                steps, entryStepIdx, entryV, m == M_ROUNDABOUT, leftHand,
                spanMeters, anchorYFrac, polyView, f);
        if (!Double.isFinite(bearingD)) {
            bearingD = samplePolylineBearing(polyView, entryV, false, f);
        }
        if (!Double.isFinite(bearingD)) {
            float ib = f.incomingBearing.getFloat(entryStep);
            if (Float.isFinite(ib) && ib >= 0f) bearingD = ib;
        }
        if (!Double.isFinite(bearingD)) {
            bearingD = samplePolylineBearing(polyView, entryV, true, f);
        }
        if (!Double.isFinite(bearingD)) bearingD = 0.0;
        while (bearingD < 0.0) bearingD += 360.0;
        while (bearingD >= 360.0) bearingD -= 360.0;
        float bearingDeg = (float) bearingD;

        if (m == M_UTURN_LEFT || m == M_UTURN_RIGHT) {
            exitIdx = resolveUturnExitIdx(tmpX, tmpY, tmpCum, count, anchorIdx, anchorUpm, bearingDeg);
        }
        if (isDestination(m)) {
            hasPin = true;
            offsetDestinationPin(anchorX, anchorY, m, bearingDeg, pinBuf);
            pinX = pinBuf[0];
            pinY = pinBuf[1];
        }

        if (!hasPin && !clippedEnd && endV == totalVerts - 1) {
            Object lastSt = null;
            for (int li = steps.length - 1; li > stepIdx; li--) {
                String lt = enumName(f.maneuverType.get(steps[li]));
                if ("NAME_CHANGE".equals(lt)) continue;
                lastSt = steps[li];
                break;
            }
            if (lastSt != null) {
                String lastType = enumName(f.maneuverType.get(lastSt));
                boolean lastLht = "LEFT".equals(enumName(f.drivingSide.get(lastSt)));
                int lastM = maneuver(lastType, enumName(f.turnSide.get(lastSt)),
                        enumName(f.turnShape.get(lastSt)), lastLht);
                if (isDestination(lastM)) {
                    int lastV = f.polylineVertexOffset.getInt(lastSt);
                    if (lastV >= exitV && lastV < totalVerts) {
                        int bx = anchorX;
                        int by = anchorY;
                        boolean haveDestPt = false;
                        if (lastV == endV) {
                            bx = polyX[count - 1];
                            by = polyY[count - 1];
                            haveDestPt = true;
                        } else {
                            Object lp = f.polyGet.invoke(polyView, lastV);
                            if (lp != null) {
                                bx = f.ptX.getInt(lp);
                                by = f.ptY.getInt(lp);
                                haveDestPt = true;
                            }
                        }
                        if (haveDestPt) {
                            double destB = samplePolylineBearing(polyView, lastV, false, f);
                            if (!Double.isFinite(destB)) {
                                float ib2 = f.incomingBearing.getFloat(lastSt);
                                if (Float.isFinite(ib2) && ib2 >= 0f) destB = ib2;
                            }
                            if (!Double.isFinite(destB)) destB = bearingDeg;
                            offsetDestinationPin(bx, by, lastM, destB, pinBuf);
                            hasPin = true;
                            pinX = pinBuf[0];
                            pinY = pinBuf[1];
                        }
                    }
                }
            }
        }

        if (hasPin) {
            double pinUpm = WORLD_SIZE / metersPerWorld(focusY);
            double pinEastM = deltaX(pinX, focusX, pinUpm);
            double pinNorthM = ((long) pinY - (long) focusY) / pinUpm;
            double bRad = Math.toRadians(bearingDeg);
            double forwardM = pinEastM * Math.sin(bRad) + pinNorthM * Math.cos(bRad);
            float[] vpAdjust = new float[] {spanMeters, anchorYFrac};
            adjustViewportForPinHeadroom(forwardM, vpAdjust);
            spanMeters = vpAdjust[0];
            anchorYFrac = vpAdjust[1];
        }

        String rbExit = roundaboutExitStr != null ? roundaboutExitStr : "";
        long key = 1469598103934665603L;
        key = (key ^ (long) m) * 1099511628211L;
        key = (key ^ (long) anchorX) * 1099511628211L;
        key = (key ^ (long) anchorY) * 1099511628211L;
        key = (key ^ (long) focusX) * 1099511628211L;
        key = (key ^ (long) focusY) * 1099511628211L;
        key = (key ^ (long) polyX[exitIdx]) * 1099511628211L;
        key = (key ^ (long) polyY[exitIdx]) * 1099511628211L;
        key = (key ^ (long) Math.round(bearingDeg * 10f)) * 1099511628211L;
        key = (key ^ (long) Math.round(spanMeters)) * 1099511628211L;
        key = (key ^ (long) rbExit.hashCode()) * 1099511628211L;
        key = (key ^ (hasPin ? 1L : 0L)) * 1099511628211L;
        key = (key ^ (long) pinX) * 1099511628211L;
        key = (key ^ (long) pinY) * 1099511628211L;
        key = (key ^ (long) count) * 1099511628211L;
        key = (key ^ (long) polyX[0]) * 1099511628211L;
        key = (key ^ (long) polyY[0]) * 1099511628211L;
        key = (key ^ (long) polyX[count - 1]) * 1099511628211L;
        key = (key ^ (long) polyY[count - 1]) * 1099511628211L;
        if (key == 0L) key = 1L;

        boolean isRb = m == M_ROUNDABOUT;
        return new MapPreview(m, focusX, focusY, anchorX, anchorY, bearingDeg,
                spanMeters, anchorYFrac, polyX, polyY, polyCumM, count,
                anchorIdx, exitIdx, entryV, exitV, isRb, roundaboutCenterResolved,
                rbExit, hasPin, pinX, pinY, key);
    }

    private static boolean isRoundaboutEntry(String type) {
        return "ROUNDABOUT_ENTER".equals(type) || "ROUNDABOUT_ENTER_AND_EXIT".equals(type);
    }

    private static int resolveRoundaboutExitNumber(Object s0Obj, Object nextSt, String stepType0, Fields f)
            throws ReflectiveOperationException {
        int exitNum = f.roundaboutTurnNumber.getInt(s0Obj);
        if (exitNum <= 0 && isRoundaboutEntry(stepType0) && nextSt != null
                && "ROUNDABOUT_EXIT".equals(enumName(f.maneuverType.get(nextSt)))) {
            exitNum = f.roundaboutTurnNumber.getInt(nextSt);
        }
        return exitNum;
    }

    private static String resolveRoundaboutExit(Object s0Obj, Object nextSt, String stepType0, Fields f)
            throws ReflectiveOperationException {
        int exitNum = resolveRoundaboutExitNumber(s0Obj, nextSt, stepType0, f);
        if (exitNum > 0) {
            return Integer.toString(exitNum);
        }

        Object exitCue = f.exitNumber.get(s0Obj);
        if (exitCue == null && isRoundaboutEntry(stepType0) && nextSt != null) {
            if ("ROUNDABOUT_EXIT".equals(enumName(f.maneuverType.get(nextSt)))) {
                exitCue = f.exitNumber.get(nextSt);
            }
        }
        return extractDigits(cueText(exitCue, f));
    }

    static void adjustViewportForPinHeadroom(double forwardM, float[] inOutSpanAndAnchorY) {
        float baseSpan = inOutSpanAndAnchorY[0];
        float anchorY = inOutSpanAndAnchorY[1];
        if (!Double.isFinite(forwardM) || forwardM <= 0.0 || baseSpan <= 1f) return;
        double mapH = 136.0; // round(156 * 0.87)
        double pinSyDp = anchorY * mapH - forwardM * (156.0 / baseSpan);
        // Only protect pins visible in / clipped at the top edge (-12dp matches hasPinOnScreen check).
        if (pinSyDp < -12.0 || pinSyDp >= 30.0) return;
        double availDp = anchorY * mapH - 30.0;
        if (availDp <= 8.0) return;
        float neededSpan = (float) (forwardM * 156.0 / availDp);
        if (neededSpan <= 220f) {
            inOutSpanAndAnchorY[0] = clampFloat(neededSpan, baseSpan, 220f);
        } else {
            inOutSpanAndAnchorY[0] = 220f;
            double neededAnchorY = (30.0 + forwardM * (156.0 / 220.0)) / mapH;
            inOutSpanAndAnchorY[1] = clampFloat((float) neededAnchorY, anchorY, 0.62f);
        }
    }

    static int clampRoundaboutPolylineSweep(double sweep, int exitNum, boolean farSide) {
        if (sweep < ROUNDABOUT_MIN_SWEEP_DEG) {
            return (exitNum == 1 || (exitNum <= 0 && !farSide))
                    ? ROUNDABOUT_MIN_SWEEP_DEG
                    : 360;
        }
        return clamp((int) Math.round(sweep), ROUNDABOUT_MIN_SWEEP_DEG, 360);
    }

    private static final class RoundaboutExitEstimate {
        final int exitVertex;
        final double outDeg;

        RoundaboutExitEstimate(int exitVertex, double outDeg) {
            this.exitVertex = exitVertex;
            this.outDeg = outDeg;
        }
    }

    private static int resolveRoundaboutSweep(
            Object[] steps,
            int stepIdx,
            String mType,
            String side,
            String shape,
            boolean leftHand,
            Object polyView,
            Fields f) throws ReflectiveOperationException {
        if ("TURN_UTURN".equals(shape)) {
            return 360;
        }
        Object prevSt = stepIdx > 0 ? steps[stepIdx - 1] : null;
        Object st = steps[stepIdx];
        Object nextSt = stepIdx + 1 < steps.length ? steps[stepIdx + 1] : null;
        String prevType = prevSt != null ? enumName(f.maneuverType.get(prevSt)) : "";
        String nextType = nextSt != null ? enumName(f.maneuverType.get(nextSt)) : "";
        int rawAngle = f.roundaboutTurnAngle.getInt(st);
        boolean hasRaw = rawAngle >= 1 && rawAngle <= 360;
        int exitNum = resolveRoundaboutExitNumber(st, nextSt, mType, f);
        boolean farSide = (leftHand && "SIDE_RIGHT".equals(side))
                || (!leftHand && "SIDE_LEFT".equals(side));
        int enterV = f.polylineVertexOffset.getInt(st);
        int nextV = nextSt != null ? f.polylineVertexOffset.getInt(nextSt) : -1;

        boolean exactPair = isRoundaboutEntry(mType) && nextSt != null
                && "ROUNDABOUT_EXIT".equals(nextType);
        boolean exactPrev = "ROUNDABOUT_EXIT".equals(mType) && prevSt != null
                && isRoundaboutEntry(prevType);
        if (exactPair && !hasRaw) {
            int na = f.roundaboutTurnAngle.getInt(nextSt);
            if (na >= 1 && na <= 360) {
                rawAngle = na;
                hasRaw = true;
            }
        } else if (exactPrev) {
            if (exitNum <= 0) {
                exitNum = resolveRoundaboutExitNumber(prevSt, st, prevType, f);
            }
            if (!hasRaw) {
                int pa = f.roundaboutTurnAngle.getInt(prevSt);
                if (pa >= 1 && pa <= 360) {
                    rawAngle = pa;
                    hasRaw = true;
                }
            }
        }

        // Prefer true polyline geometry first; Maps' Lycx.f is often absent (-1) or quantized to 45/90 deg.
        double inDeg = Double.NaN;
        double outDeg = Double.NaN;
        boolean polyMeasured = false;
        boolean estimated = false;
        if (exactPair) {
            int inStopV = findArmStopVertex(steps, stepIdx, -1, enterV, f);
            int outStopV = findArmStopVertex(steps, stepIdx + 1, 1, nextV, f);
            inDeg = resolveRoundaboutArmBearing(polyView, enterV, false, inStopV, leftHand, st, f);
            outDeg = resolveRoundaboutArmBearing(polyView, nextV, true, outStopV, leftHand, nextSt, f);
            polyMeasured = true;
        } else if (exactPrev) {
            int prevEnterV = f.polylineVertexOffset.getInt(prevSt);
            int inStopV = findArmStopVertex(steps, stepIdx - 1, -1, prevEnterV, f);
            int outStopV = findArmStopVertex(steps, stepIdx, 1, enterV, f);
            inDeg = resolveRoundaboutArmBearing(polyView, prevEnterV, false, inStopV, leftHand, prevSt, f);
            outDeg = resolveRoundaboutArmBearing(polyView, enterV, true, outStopV, leftHand, st, f);
            polyMeasured = true;
        } else if ("ROUNDABOUT_ENTER_AND_EXIT".equals(mType)) {
            int inStopV = findArmStopVertex(steps, stepIdx, -1, enterV, f);
            inDeg = resolveRoundaboutArmBearing(polyView, enterV, false, inStopV, leftHand, st, f);
            if (Double.isFinite(inDeg)) {
                RoundaboutExitEstimate est = estimateRoundaboutExit(
                        polyView, enterV, nextV, inDeg, leftHand, f);
                if (est != null) {
                    int outStopV = findArmStopVertex(steps, stepIdx, 1, est.exitVertex, f);
                    outDeg = resolveRoundaboutArmBearing(
                            polyView, est.exitVertex, true, outStopV, leftHand, null, f);
                    if (!Double.isFinite(outDeg)) {
                        outDeg = est.outDeg;
                    }
                    polyMeasured = true;
                    estimated = true;
                }
            }
        }

        if (polyMeasured && Double.isFinite(inDeg) && Double.isFinite(outDeg)) {
            double signedTurn = wrap180(outDeg - inDeg);
            double sweep = leftHand ? (180.0 + signedTurn) : (180.0 - signedTurn);
            while (sweep <= 0.0) sweep += 360.0;
            while (sweep > 360.0) sweep -= 360.0;
            int polySweep = clampRoundaboutPolylineSweep(sweep, exitNum, farSide);
            if (!estimated || !hasRaw
                    || Math.abs(wrap180(polySweep - rawAngle)) <= RB_POLY_VS_RAW_MAX_DIFF_DEG) {
                return polySweep;
            }
            return rawAngle;
        }

        if (hasRaw) {
            return rawAngle;
        }

        // Exact fallback table matching Maps trw.run when neither polyline nor Lycx.f gives an angle.
        switch (shape) {
            case "TURN_STRAIGHT":
                return 180;
            case "TURN_UTURN":
                return 360;
            case "TURN_SHARP":
                return farSide ? 315 : 45;
            case "TURN_SLIGHT":
            case "TURN_KEEP":
                return farSide ? 225 : 135;
            case "TURN_NORMAL":
                return farSide ? 270 : 90;
            default:
                if ("SIDE_LEFT".equals(side)) return leftHand ? 90 : 270;
                if ("SIDE_RIGHT".equals(side)) return leftHand ? 270 : 90;
                return 180;
        }
    }

    private static int findArmStopVertex(Object[] steps, int fromIdx, int dir, int anchorV, Fields f)
            throws ReflectiveOperationException {
        if (anchorV < 0) return -1;
        for (int i = fromIdx + dir; i >= 0 && i < steps.length; i += dir) {
            Object cand = steps[i];
            if (cand == null) continue;
            if ("NAME_CHANGE".equals(enumName(f.maneuverType.get(cand)))) continue;
            int v = f.polylineVertexOffset.getInt(cand);
            if (v < 0) continue;
            if (dir < 0 && v < anchorV) return v;
            if (dir > 0 && v > anchorV) return v;
        }
        return -1;
    }

    // Samples a roundabout entry/exit arm in travel direction, skipping contiguous splitter-island flares.
    private static double resolveRoundaboutArmBearing(
            Object polyView,
            int vertex,
            boolean forward,
            int stopVertex,
            boolean leftHand,
            Object fallbackStep,
            Fields f) throws ReflectiveOperationException {
        if (polyView != null && vertex >= 0) {
            int totalVerts = (Integer) f.polyCount.invoke(polyView);
            if (vertex < totalVerts) {
                Object anchor = f.polyGet.invoke(polyView, vertex);
                if (anchor != null) {
                    int ax = f.ptX.getInt(anchor);
                    int ay = f.ptY.getInt(anchor);
                    double upm = (Double) f.ptUnitsPerMeter.invoke(anchor);
                    if (!Double.isFinite(upm) || upm <= 0.1) upm = 26.8;

                    int limitIdx = forward
                            ? (stopVertex > vertex ? Math.min(stopVertex, totalVerts - 1) : totalVerts - 1)
                            : (stopVertex >= 0 && stopVertex < vertex ? stopVertex : 0);
                    int dir = forward ? 1 : -1;
                    double maxSkip = forward ? RB_ARM_EXIT_MAX_SKIP_M : RB_ARM_ENTRY_MAX_SKIP_M;
                    double maxCollect = maxSkip + RB_ARM_CHORD_M + RB_ARM_WIN_M + 10.0;

                    double[] xs = new double[MAX_RB_ARM_VERTS];
                    double[] ys = new double[MAX_RB_ARM_VERTS];
                    xs[0] = 0.0;
                    ys[0] = 0.0;
                    int count = 1;
                    double totalDist = 0.0;
                    for (int v = vertex + dir;
                            (dir > 0 ? v <= limitIdx : v >= limitIdx) && count < MAX_RB_ARM_VERTS;
                            v += dir) {
                        Object pt = f.polyGet.invoke(polyView, v);
                        if (pt == null) continue;
                        double x = deltaX(f.ptX.getInt(pt), ax, upm);
                        double y = ((long) f.ptY.getInt(pt) - ay) / upm;
                        double seg = Math.hypot(x - xs[count - 1], y - ys[count - 1]);
                        if (seg >= 0.5) {
                            xs[count] = x;
                            ys[count] = y;
                            totalDist += seg;
                            count++;
                            if (totalDist >= maxCollect) break;
                        }
                    }
                    if (count >= 2) {
                        double deg = computeRoundaboutArmBearing(xs, ys, count, forward, leftHand, maxSkip, null);
                        if (Double.isFinite(deg)) return deg;
                    }
                }
            }
        }
        if (fallbackStep != null) {
            return forward
                    ? resolveStepOutgoingBearing(polyView, vertex, fallbackStep, f)
                    : resolveStepIncomingBearing(polyView, vertex, fallbackStep, f);
        }
        return Double.NaN;
    }

    // Points xs/ys start at the roundabout rim (index 0) and walk away from the ring in meters (E, N).
    static double computeRoundaboutArmBearing(
            double[] xs,
            double[] ys,
            int count,
            boolean forward,
            boolean leftHand,
            double maxSkip,
            double[] outMeta) {
        if (outMeta != null && outMeta.length >= 2) {
            outMeta[0] = Double.NaN;
            outMeta[1] = 0.0;
        }
        if (xs == null || ys == null || count < 2) return Double.NaN;

        double[] cxs = new double[count];
        double[] cys = new double[count];
        double[] cum = new double[count];
        cxs[0] = xs[0];
        cys[0] = ys[0];
        cum[0] = 0.0;
        int cn = 1;
        for (int i = 1; i < count; i++) {
            double seg = Math.hypot(xs[i] - cxs[cn - 1], ys[i] - cys[cn - 1]);
            if (seg >= 0.5) {
                cxs[cn] = xs[i];
                cys[cn] = ys[i];
                cum[cn] = cum[cn - 1] + seg;
                cn++;
            }
        }
        double total = cum[cn - 1];
        if (cn < 2 || total < 1.0) return Double.NaN;

        double[] p1 = new double[2];
        double[] p2 = new double[2];
        double b0 = travelArmBearing(cxs, cys, cum, cn, 0.0, Math.min(total, 15.0), forward, p1, p2);
        if (!Double.isFinite(b0)) return Double.NaN;

        double skipCap = Math.min(maxSkip, Math.max(0.0, total - RB_ARM_MIN_CHORD_M));
        double skip = 0.0;
        double d = 0.0;
        for (int iter = 0; iter < 40 && d < skipCap; iter++) {
            double w1End = Math.min(total, d + RB_ARM_WIN_M);
            double w2End = Math.min(total, w1End + RB_ARM_WIN_M);
            double len1 = w1End - d;
            double len2 = w2End - w1End;
            if (len1 >= 6.0 && len2 >= 6.0
                    && !hasSharpArmKink(cxs, cys, cum, cn, d, w2End, RB_ARM_MAX_BEND_DEG)) {
                double bNear = travelArmBearing(cxs, cys, cum, cn, d, w1End, forward, p1, p2);
                double bFar = travelArmBearing(cxs, cys, cum, cn, w1End, w2End, forward, p1, p2);
                if (Double.isFinite(bNear) && Double.isFinite(bFar)) {
                    double bend = flareBendDeg(bNear, bFar, forward, leftHand);
                    double span = 0.5 * (len1 + len2);
                    if (bend >= Math.max(RB_ARM_MIN_WIN_BEND_DEG, RB_ARM_RATE_DEG_PER_M * span)
                            && bend <= RB_ARM_MAX_BEND_DEG) {
                        double candSkip = Math.min(skipCap, w1End);
                        double candB = travelArmBearing(cxs, cys, cum, cn, candSkip,
                                Math.min(total, candSkip + RB_ARM_CHORD_M), forward, p1, p2);
                        if (Double.isFinite(candB)
                                && flareBendDeg(b0, candB, forward, leftHand) <= RB_ARM_MAX_BEND_DEG) {
                            skip = Math.max(skip, candSkip);
                            d += RB_ARM_STEP_M;
                            continue;
                        }
                    }
                }
            }

            // Advance past a single simplified straight flare segment longer than RB_ARM_WIN_M.
            int k = segIndexAt(cum, cn, skip);
            double segLen = cum[k] - cum[k - 1];
            if (k < cn - 1 && segLen > RB_ARM_WIN_M && segLen <= RB_ARM_SPARSE_MAX_SEG_M
                    && cum[k] > skip && cum[k] <= skipCap) {
                double bSeg = travelArmBearing(cxs, cys, cum, cn, cum[k - 1], cum[k], forward, p1, p2);
                double bAfter = travelArmBearing(cxs, cys, cum, cn, cum[k],
                        Math.min(total, cum[k] + RB_ARM_WIN_M), forward, p1, p2);
                if (Double.isFinite(bSeg) && Double.isFinite(bAfter)) {
                    double bend = flareBendDeg(bSeg, bAfter, forward, leftHand);
                    double need = Math.max(10.0, 0.40 * segLen);
                    if (bend >= need && bend <= RB_ARM_MAX_BEND_DEG) {
                        double candSkip = cum[k];
                        double candB = travelArmBearing(cxs, cys, cum, cn, candSkip,
                                Math.min(total, candSkip + RB_ARM_CHORD_M), forward, p1, p2);
                        if (Double.isFinite(candB)
                                && flareBendDeg(b0, candB, forward, leftHand) <= RB_ARM_MAX_BEND_DEG) {
                            skip = candSkip;
                            d = candSkip;
                            continue;
                        }
                    }
                }
            }
            break;
        }

        double endS = Math.min(total, skip + RB_ARM_CHORD_M);
        for (int j = 1; j < cn - 1; j++) {
            if (cum[j] > skip + 6.0 && cum[j] < endS
                    && (cum[j] - cum[j - 1]) >= 3.0 && (cum[j + 1] - cum[j]) >= 3.0) {
                double b1 = sampleBearing(cxs, cys, j - 1, j);
                double b2 = sampleBearing(cxs, cys, j, j + 1);
                if (Math.abs(wrap180(b2 - b1)) > RB_ARM_MAX_BEND_DEG) {
                    endS = cum[j];
                    break;
                }
            }
        }
        if (endS - skip < 1.0) {
            skip = 0.0;
            endS = total;
        }
        double result = travelArmBearing(cxs, cys, cum, cn, skip, endS, forward, p1, p2);
        if (outMeta != null && outMeta.length >= 2) {
            outMeta[0] = b0;
            outMeta[1] = skip;
        }
        return result;
    }

    private static int segIndexAt(double[] cum, int cn, double s) {
        for (int k = 1; k < cn; k++) {
            if (s < cum[k] || k == cn - 1) return k;
        }
        return cn - 1;
    }

    private static void sampleArmAt(double[] xs, double[] ys, double[] cum, int cn, double s, double[] outXy) {
        if (s <= 0.0) {
            outXy[0] = xs[0];
            outXy[1] = ys[0];
            return;
        }
        if (s >= cum[cn - 1]) {
            outXy[0] = xs[cn - 1];
            outXy[1] = ys[cn - 1];
            return;
        }
        int lo = 0;
        int hi = cn - 1;
        while (lo + 1 < hi) {
            int mid = (lo + hi) >>> 1;
            if (cum[mid] <= s) lo = mid;
            else hi = mid;
        }
        double span = cum[hi] - cum[lo];
        double t = span > 1e-9 ? (s - cum[lo]) / span : 0.0;
        outXy[0] = xs[lo] + t * (xs[hi] - xs[lo]);
        outXy[1] = ys[lo] + t * (ys[hi] - ys[lo]);
    }

    private static double travelArmBearing(
            double[] xs, double[] ys, double[] cum, int cn,
            double a, double b, boolean forward, double[] p1, double[] p2) {
        sampleArmAt(xs, ys, cum, cn, a, p1);
        sampleArmAt(xs, ys, cum, cn, b, p2);
        double dx = forward ? (p2[0] - p1[0]) : (p1[0] - p2[0]);
        double dy = forward ? (p2[1] - p1[1]) : (p1[1] - p2[1]);
        if (Math.hypot(dx, dy) < 1e-6) return Double.NaN;
        double deg = Math.toDegrees(Math.atan2(dx, dy));
        return deg < 0.0 ? deg + 360.0 : deg;
    }

    // Positive when the near-rim segment curves in the expected splitter-island flare direction.
    private static double flareBendDeg(double bNear, double bFar, boolean forward, boolean leftHand) {
        double forwardBend = forward ? wrap180(bFar - bNear) : wrap180(bNear - bFar);
        return leftHand ? -forwardBend : forwardBend;
    }

    private static boolean hasSharpArmKink(
            double[] xs, double[] ys, double[] cum, int cn,
            double loS, double hiS, double maxKinkDeg) {
        for (int j = 1; j < cn - 1; j++) {
            if (cum[j] <= loS || cum[j] >= hiS) continue;
            if ((cum[j] - cum[j - 1]) < 3.0 || (cum[j + 1] - cum[j]) < 3.0) continue;
            double b1 = sampleBearing(xs, ys, j - 1, j);
            double b2 = sampleBearing(xs, ys, j, j + 1);
            if (Math.abs(wrap180(b2 - b1)) > maxKinkDeg) return true;
        }
        return false;
    }

    private static RoundaboutExitEstimate estimateRoundaboutExit(
            Object polyView,
            int enterV,
            int nextV,
            double inDeg,
            boolean leftHand,
            Fields f) throws ReflectiveOperationException {
        if (polyView == null || enterV < 0) return null;
        int totalVerts = (Integer) f.polyCount.invoke(polyView);
        if (enterV >= totalVerts - 1) return null;
        Object anchor = f.polyGet.invoke(polyView, enterV);
        if (anchor == null) return null;

        int ax = f.ptX.getInt(anchor);
        int ay = f.ptY.getInt(anchor);
        double upm = (Double) f.ptUnitsPerMeter.invoke(anchor);
        if (!Double.isFinite(upm) || upm <= 0.1) upm = 26.8;

        int endV = (nextV > enterV && nextV < totalVerts) ? nextV : (totalVerts - 1);
        double[] xs = new double[MAX_RB_POLY_VERTS];
        double[] ys = new double[MAX_RB_POLY_VERTS];
        int[] origIdx = new int[MAX_RB_POLY_VERTS];
        xs[0] = 0.0;
        ys[0] = 0.0;
        origIdx[0] = enterV;
        int count = 1;
        double totalDist = 0.0;

        for (int v = enterV + 1; v <= endV && count < MAX_RB_POLY_VERTS; v++) {
            Object pt = f.polyGet.invoke(polyView, v);
            if (pt == null) continue;
            double x = deltaX(f.ptX.getInt(pt), ax, upm);
            double y = ((long) f.ptY.getInt(pt) - ay) / upm;
            double stepDist = Math.hypot(x - xs[count - 1], y - ys[count - 1]);
            if (stepDist >= 1.5 || (v == endV && stepDist >= 1.0)) {
                totalDist += stepDist;
                xs[count] = x;
                ys[count] = y;
                origIdx[count] = v;
                count++;
                if (totalDist >= MAX_RB_POLY_METERS) break;
            }
        }

        int exitSample = findRoundaboutExitSample(xs, ys, count, inDeg, leftHand);
        if (exitSample < 0 || exitSample >= count - 1) return null;

        int bestJ = -1;
        for (int j = exitSample + 1; j < count; j++) {
            double d = Math.hypot(xs[j] - xs[exitSample], ys[j] - ys[exitSample]);
            if (d >= 1.0) {
                bestJ = j;
                if (d >= 15.0) break;
            }
        }
        if (bestJ < 0) return null;

        return new RoundaboutExitEstimate(
                origIdx[exitSample],
                sampleBearing(xs, ys, exitSample, bestJ));
    }

    // Finds the first vertex after entering the ring where the polyline straightens onto an exit road.
    static int findRoundaboutExitSample(
            double[] xs,
            double[] ys,
            int count,
            double inDeg,
            boolean leftHand) {
        if (count < 2) return -1;
        double[] cum = new double[count];
        for (int i = 1; i < count; i++) {
            cum[i] = cum[i - 1] + Math.hypot(xs[i] - xs[i - 1], ys[i] - ys[i - 1]);
        }

        double ringSign = leftHand ? 1.0 : -1.0;
        boolean enteredRing = false;
        for (int k = 0; k < count - 1; k++) {
            double firstSeg = cum[k + 1] - cum[k];
            if (!enteredRing) {
                if (k == 0) {
                    if (firstSeg >= 25.0
                            && Math.abs(wrap180(sampleBearing(xs, ys, 0, 1) - inDeg)) >= 18.0) {
                        enteredRing = true;
                    } else {
                        continue;
                    }
                } else if (Math.abs(wrap180(sampleBearing(xs, ys, k - 1, k) - inDeg)) >= 18.0) {
                    enteredRing = true;
                } else {
                    continue;
                }
            }

            if (firstSeg >= 22.0) {
                double b0 = sampleBearing(xs, ys, k, k + 1);
                int k2 = advanceArc(cum, count, k + 1, 15.0);
                if (k2 < 0) {
                    return k;
                }
                double raw = wrap180(sampleBearing(xs, ys, k + 1, k2) - b0);
                double dRing = ringSign * raw;
                double span = (cum[k2] - cum[k]) * 0.5;
                boolean continuesRing = dRing >= 18.0 || (dRing >= 0.48 * span && dRing >= 8.0);
                if (!continuesRing) {
                    return k;
                }
                continue;
            }

            int kEnd = advanceArc(cum, count, k, 22.0);
            if (kEnd < 0) {
                double rem = cum[count - 1] - cum[k];
                if (rem >= 12.0 && maxPerpDev(xs, ys, k, count - 1) <= 0.65) {
                    double chord = Math.hypot(xs[count - 1] - xs[k], ys[count - 1] - ys[k]);
                    if (rem / Math.max(1e-6, chord) <= 1.02) {
                        return k;
                    }
                }
                break;
            }

            double arc = cum[kEnd] - cum[k];
            double chord = Math.hypot(xs[kEnd] - xs[k], ys[kEnd] - ys[k]);
            if (arc / Math.max(1e-6, chord) > 1.02) continue;
            if (maxPerpDev(xs, ys, k, kEnd) > 0.72) continue;

            int km = advanceArc(cum, count, k, arc * 0.5);
            if (km > k && km < kEnd) {
                double raw01 = wrap180(sampleBearing(xs, ys, km, kEnd) - sampleBearing(xs, ys, k, km));
                double d01 = ringSign * raw01;
                if (Math.abs(raw01) > 10.0 || (d01 >= 0.48 * (arc * 0.5) && d01 >= 5.0)) {
                    continue;
                }
            }

            int kNext = advanceArc(cum, count, kEnd, 14.0);
            if (kNext >= 0) {
                double rawn = wrap180(sampleBearing(xs, ys, kEnd, kNext) - sampleBearing(xs, ys, k, kEnd));
                double dn = ringSign * rawn;
                double span = (cum[kNext] - cum[k]) * 0.5;
                if (Math.abs(rawn) > 16.0 || (dn >= 0.48 * span && dn >= 8.0)) {
                    continue;
                }
            }
            return k;
        }
        return -1;
    }

    private static int advanceArc(double[] cum, int count, int start, double distMeters) {
        double target = cum[start] + distMeters;
        int j = start + 1;
        while (j < count && cum[j] < target) {
            j++;
        }
        return j < count ? j : -1;
    }

    private static double maxPerpDev(double[] xs, double[] ys, int a, int b) {
        double ax = xs[a], ay = ys[a];
        double vx = xs[b] - ax, vy = ys[b] - ay;
        double len = Math.hypot(vx, vy);
        if (len < 1e-6) return Double.POSITIVE_INFINITY;
        double max = 0.0;
        for (int i = a + 1; i < b; i++) {
            double dev = Math.abs((xs[i] - ax) * vy - (ys[i] - ay) * vx) / len;
            if (dev > max) max = dev;
        }
        return max;
    }

    private static double sampleBearing(double[] xs, double[] ys, int a, int b) {
        double deg = Math.toDegrees(Math.atan2(xs[b] - xs[a], ys[b] - ys[a]));
        return deg < 0.0 ? deg + 360.0 : deg;
    }

    // Resolves a stable heading-up bearing for V2 from the dominant straight approach run before entryV.
    private static double resolveMapApproachBearing(
            Object[] steps,
            int entryStepIdx,
            int entryV,
            boolean isRoundabout,
            boolean leftHand,
            float spanMeters,
            float anchorYFrac,
            Object polyView,
            Fields f) throws ReflectiveOperationException {
        if (polyView == null || entryV < 0) return Double.NaN;
        int totalVerts = (Integer) f.polyCount.invoke(polyView);
        if (entryV >= totalVerts) return Double.NaN;
        Object anchor = f.polyGet.invoke(polyView, entryV);
        if (anchor == null) return Double.NaN;

        int ax = f.ptX.getInt(anchor);
        int ay = f.ptY.getInt(anchor);
        double upm = (Double) f.ptUnitsPerMeter.invoke(anchor);
        if (!Double.isFinite(upm) || upm <= 0.1) upm = 26.8;

        double windowM = isRoundabout
                ? Math.max(75.0, Math.min(100.0, spanMeters * 0.50))
                : Math.max(50.0, Math.min(80.0, (1.0 - anchorYFrac) * 0.87 * spanMeters * 1.25));
        int stopV = findArmStopVertex(steps, entryStepIdx, -1, entryV, f);
        int limitIdx = (stopV >= 0 && stopV < entryV) ? stopV : 0;
        double collectLimit = windowM + 10.0;

        double[] xs = new double[MAX_MAP_APPROACH_VERTS];
        double[] ys = new double[MAX_MAP_APPROACH_VERTS];
        xs[0] = 0.0;
        ys[0] = 0.0;
        int count = 1;
        double totalDist = 0.0;
        for (int v = entryV - 1; v >= limitIdx && count < MAX_MAP_APPROACH_VERTS; v--) {
            Object pt = f.polyGet.invoke(polyView, v);
            if (pt == null) continue;
            double x = deltaX(f.ptX.getInt(pt), ax, upm);
            double y = ((long) f.ptY.getInt(pt) - ay) / upm;
            double seg = Math.hypot(x - xs[count - 1], y - ys[count - 1]);
            if (seg >= 0.5) {
                xs[count] = x;
                ys[count] = y;
                totalDist += seg;
                count++;
                // Append the crossing vertex before breaking so a single long segment is never dropped.
                if (totalDist >= collectLimit) break;
            }
        }
        return computeMapApproachBearing(xs, ys, count, windowM, isRoundabout, leftHand);
    }

    // Points xs/ys start at entryV (index 0) and walk backwards along the approach in meters (E, N).
    static double computeMapApproachBearing(
            double[] xs,
            double[] ys,
            int count,
            double windowM,
            boolean isRoundabout,
            boolean leftHand) {
        if (xs == null || ys == null || count < 2) return Double.NaN;
        double[] cxs = new double[count];
        double[] cys = new double[count];
        double[] cum = new double[count];
        cxs[0] = xs[0];
        cys[0] = ys[0];
        cum[0] = 0.0;
        int cn = 1;
        for (int i = 1; i < count; i++) {
            double seg = Math.hypot(xs[i] - cxs[cn - 1], ys[i] - cys[cn - 1]);
            if (seg >= 0.5) {
                cxs[cn] = xs[i];
                cys[cn] = ys[i];
                cum[cn] = cum[cn - 1] + seg;
                cn++;
            }
        }
        double total = cum[cn - 1];
        if (cn < 2 || total < 1.0) return Double.NaN;

        double effLimit = Math.min(total, windowM);
        double startS = 0.0;
        if (isRoundabout) {
            double[] rbMeta = new double[2];
            computeRoundaboutArmBearing(cxs, cys, cn, false, leftHand, RB_ARM_ENTRY_MAX_SKIP_M, rbMeta);
            if (Double.isFinite(rbMeta[1]) && rbMeta[1] > 0.0 && effLimit - rbMeta[1] >= 12.0) {
                startS = rbMeta[1];
            }
        }

        double[] segS0 = new double[cn - 1];
        double[] segS1 = new double[cn - 1];
        double[] segLen = new double[cn - 1];
        double[] segB = new double[cn - 1];
        int segCount = 0;
        for (int i = 0; i < cn - 1; i++) {
            if (cum[i] >= effLimit) break;
            if (cum[i + 1] <= startS) continue;
            double s0 = Math.max(cum[i], startS);
            double s1 = Math.min(cum[i + 1], effLimit);
            double len = s1 - s0;
            if (len < 0.25) continue;
            double b = Math.toDegrees(Math.atan2(cxs[i] - cxs[i + 1], cys[i] - cys[i + 1]));
            if (b < 0.0) b += 360.0;
            segS0[segCount] = s0;
            segS1[segCount] = s1;
            segLen[segCount] = len;
            segB[segCount] = b;
            segCount++;
        }

        double[] p1 = new double[2];
        double[] p2 = new double[2];
        if (segCount == 0) {
            return travelArmBearing(cxs, cys, cum, cn, startS, effLimit, false, p1, p2);
        }

        // Stop before an unannounced sharp corner once a coherent straight run precedes it.
        double truncS = effLimit;
        double minCutS = startS + MAP_APPROACH_MIN_CUT_M;
        if (effLimit > minCutS + 6.0) {
            for (double s = minCutS; s < effLimit - 4.0; s += 3.0) {
                double bNear = travelArmBearing(cxs, cys, cum, cn, Math.max(startS, s - 12.0), s, false, p1, p2);
                double bFar = travelArmBearing(cxs, cys, cum, cn, s, Math.min(effLimit, s + 12.0), false, p1, p2);
                if (!Double.isFinite(bNear) || !Double.isFinite(bFar)) continue;
                double diff = wrap180(bNear - bFar);
                boolean isFlareDir = leftHand ? diff < 0.0 : diff > 0.0;
                if (isRoundabout && startS == 0.0 && s <= RB_ARM_ENTRY_MAX_SKIP_M
                        && isFlareDir && Math.abs(diff) <= RB_ARM_MAX_BEND_DEG) {
                    continue;
                }
                if (Math.abs(diff) > MAP_APPROACH_CUT_BEND_DEG) {
                    double aligned = 0.0;
                    for (int i = 0; i < segCount; i++) {
                        double overlap = Math.min(segS1[i], s + 1.0) - segS0[i];
                        if (overlap > 0.0 && Math.abs(wrap180(segB[i] - bNear)) <= 20.0) {
                            aligned += overlap;
                        }
                    }
                    if (aligned >= MAP_APPROACH_CUT_ALIGNED_M) {
                        truncS = s;
                        break;
                    }
                }
            }
        }

        int usedCount = 0;
        for (int i = 0; i < segCount; i++) {
            if (segS0[i] >= truncS) break;
            double ns1 = Math.min(segS1[i], truncS);
            double nlen = ns1 - segS0[i];
            if (nlen < 0.25) continue;
            segS1[usedCount] = ns1;
            segS0[usedCount] = segS0[i];
            segLen[usedCount] = nlen;
            segB[usedCount] = segB[i];
            usedCount++;
        }
        if (usedCount == 0) {
            return travelArmBearing(cxs, cys, cum, cn, startS, truncS, false, p1, p2);
        }

        double bestW = -1.0;
        double bestA = segB[0];
        for (int j = 0; j < usedCount; j++) {
            double cand = segB[j];
            double w = 0.0;
            for (int i = 0; i < usedCount; i++) {
                double d = Math.abs(wrap180(segB[i] - cand));
                if (d < MAP_APPROACH_CONE_DEG) {
                    double mid = 0.5 * (segS0[i] + segS1[i]);
                    double posW = (isRoundabout && startS == 0.0 && mid > 18.0) ? 1.08
                            : (mid > startS + 15.0 ? 1.03 : 1.0);
                    w += segLen[i] * posW * (1.0 - d / MAP_APPROACH_CONE_DEG);
                }
            }
            if (w > bestW) {
                bestW = w;
                bestA = cand;
            }
        }

        double sx = 0.0;
        double sy = 0.0;
        for (int i = 0; i < usedCount; i++) {
            double d = Math.abs(wrap180(segB[i] - bestA));
            if (d < MAP_APPROACH_CONE_DEG) {
                double mid = 0.5 * (segS0[i] + segS1[i]);
                double posW = (isRoundabout && startS == 0.0 && mid > 18.0) ? 1.08
                        : (mid > startS + 15.0 ? 1.03 : 1.0);
                double wt = segLen[i] * posW * (1.0 - d / MAP_APPROACH_CONE_DEG);
                double rad = Math.toRadians(segB[i]);
                sx += wt * Math.sin(rad);
                sy += wt * Math.cos(rad);
            }
        }
        if (Math.hypot(sx, sy) < 1e-6) return bestA;
        double deg = Math.toDegrees(Math.atan2(sx, sy));
        return deg < 0.0 ? deg + 360.0 : deg;
    }

    static float sanitizeTurnAngleDeg(int maneuver, double rawSignedDeg) {
        float fallback = (float) Math.toDegrees(turnDeltaRad(maneuver));
        if (maneuver == M_STRAIGHT || maneuver == M_DEPART
                || maneuver == M_ROUNDABOUT || maneuver == M_MERGE || isDestination(maneuver)) {
            return 0f;
        }
        if (maneuver == M_UTURN_LEFT || maneuver == M_UTURN_RIGHT) {
            return fallback;
        }
        if (!Double.isFinite(rawSignedDeg)) return fallback;
        float deg = (float) rawSignedDeg;
        switch (maneuver) {
            case M_LEFT:
            case M_SLIGHT_LEFT:
            case M_FORK_LEFT:
            case M_OFF_RAMP_LEFT:
            case M_SHARP_LEFT:
                // Recover wrap180 overshoot past -180 deg before checking wrong-side/degenerate turns.
                if (deg >= 150f) return -MAX_TURN_DEFLECTION_DEG;
                if (deg > -4f) return fallback;
                return clampFloat(deg, -MAX_TURN_DEFLECTION_DEG, -MIN_TURN_DEFLECTION_DEG);
            case M_RIGHT:
            case M_SLIGHT_RIGHT:
            case M_FORK_RIGHT:
            case M_OFF_RAMP_RIGHT:
            case M_SHARP_RIGHT:
                if (deg <= -150f) return MAX_TURN_DEFLECTION_DEG;
                if (deg < 4f) return fallback;
                return clampFloat(deg, MIN_TURN_DEFLECTION_DEG, MAX_TURN_DEFLECTION_DEG);
            case M_MERGE_LEFT:
            case M_MERGE_RIGHT: {
                // On-ramps often straighten in the opposite sign of turnSide; use magnitude and lock side to maneuver.
                float absDeg = Math.abs(deg);
                if (absDeg < 4f) return fallback;
                float dir = maneuver == M_MERGE_LEFT ? -1f : 1f;
                return dir * clampFloat(absDeg, MIN_TURN_DEFLECTION_DEG, MAX_MERGE_DEFLECTION_DEG);
            }
            default:
                return fallback;
        }
    }

    private static float resolveSanitizedTurnDeg(
            Object polyView,
            int vertex,
            Object stepObj,
            int maneuver,
            Fields f) throws ReflectiveOperationException {
        if (maneuver == M_ROUNDABOUT || maneuver == M_STRAIGHT || maneuver == M_DEPART
                || maneuver == M_MERGE || maneuver == M_UTURN_LEFT || maneuver == M_UTURN_RIGHT
                || isDestination(maneuver)) {
            return sanitizeTurnAngleDeg(maneuver, 0.0);
        }
        double raw = resolveStepTurnDeg(polyView, vertex, stepObj, maneuver, f);
        return sanitizeTurnAngleDeg(maneuver, raw);
    }

    private static double resolveStepTurnDeg(
            Object polyView,
            int vertex,
            Object stepObj,
            int maneuver,
            Fields f) throws ReflectiveOperationException {
        double inDeg = resolveStepIncomingBearing(polyView, vertex, stepObj, f);
        double outDeg = resolveStepOutgoingBearing(polyView, vertex, stepObj, f);
        if (Double.isFinite(inDeg) && Double.isFinite(outDeg)) {
            return wrap180(outDeg - inDeg);
        }
        return Math.toDegrees(turnDeltaRad(maneuver));
    }

    private static double resolveStepIncomingBearing(
            Object polyView,
            int vertex,
            Object stepObj,
            Fields f) throws ReflectiveOperationException {
        double polyB = samplePolylineBearing(polyView, vertex, false, f);
        if (Double.isFinite(polyB)) return polyB;
        float b = f.incomingBearing.getFloat(stepObj);
        return Float.isFinite(b) && b >= 0f ? b : Double.NaN;
    }

    private static double resolveStepOutgoingBearing(
            Object polyView,
            int vertex,
            Object stepObj,
            Fields f) throws ReflectiveOperationException {
        double polyB = samplePolylineBearing(polyView, vertex, true, f);
        if (Double.isFinite(polyB)) return polyB;
        float b = f.outgoingBearing.getFloat(stepObj);
        return Float.isFinite(b) && b >= 0f ? b : Double.NaN;
    }

    private static double samplePolylineBearing(
            Object polyView,
            int vertex,
            boolean forward,
            Fields f) throws ReflectiveOperationException {
        if (polyView == null || vertex < 0) return Double.NaN;
        int totalVerts = (Integer) f.polyCount.invoke(polyView);
        if (vertex >= totalVerts) return Double.NaN;
        Object anchor = f.polyGet.invoke(polyView, vertex);
        if (anchor == null) return Double.NaN;

        int ax = f.ptX.getInt(anchor);
        int ay = f.ptY.getInt(anchor);
        double upm = (Double) f.ptUnitsPerMeter.invoke(anchor);
        if (!Double.isFinite(upm) || upm <= 0.1) upm = 26.8;

        double bestDx = 0.0, bestDy = 0.0, bestDist = 0.0;
        int step = forward ? 1 : -1;
        int limit = Math.min(24, forward ? (totalVerts - 1 - vertex) : vertex);
        for (int k = 1; k <= limit; k++) {
            Object pt = f.polyGet.invoke(polyView, vertex + k * step);
            if (pt == null) continue;
            double dx = deltaX(f.ptX.getInt(pt), ax, upm);
            double dy = ((long) f.ptY.getInt(pt) - ay) / upm;
            if (!forward) {
                dx = -dx;
                dy = -dy;
            }
            double dist = Math.hypot(dx, dy);
            if (dist >= 1.0) {
                bestDx = dx;
                bestDy = dy;
                bestDist = dist;
                if (dist >= 15.0) break;
            }
        }
        if (bestDist < 1.0) return Double.NaN;
        double deg = Math.toDegrees(Math.atan2(bestDx, bestDy));
        return deg < 0.0 ? deg + 360.0 : deg;
    }

    private static double wrap180(double deg) {
        double d = deg;
        while (d > 180.0) d -= 360.0;
        while (d <= -180.0) d += 360.0;
        return d;
    }

    static float distPointToSegment(float px, float py, float ax, float ay, float bx, float by) {
        float vx = bx - ax;
        float vy = by - ay;
        float lenSq = vx * vx + vy * vy;
        if (lenSq <= 1e-6f) return (float) Math.hypot(px - ax, py - ay);
        float t = clampFloat(((px - ax) * vx + (py - ay) * vy) / lenSq, 0f, 1f);
        float cx = ax + t * vx;
        float cy = ay + t * vy;
        return (float) Math.hypot(px - cx, py - cy);
    }

    private static float cross(float ax, float ay, float bx, float by, float cx, float cy) {
        return (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
    }

    private static boolean onSegment(float ax, float ay, float bx, float by, float px, float py) {
        return px >= Math.min(ax, bx) - 1e-4f && px <= Math.max(ax, bx) + 1e-4f
                && py >= Math.min(ay, by) - 1e-4f && py <= Math.max(ay, by) + 1e-4f;
    }

    static boolean segmentsIntersect(float ax, float ay, float bx, float by,
            float cx, float cy, float dx, float dy) {
        float d1 = cross(cx, cy, dx, dy, ax, ay);
        float d2 = cross(cx, cy, dx, dy, bx, by);
        float d3 = cross(ax, ay, bx, by, cx, cy);
        float d4 = cross(ax, ay, bx, by, dx, dy);
        if (((d1 > 0f && d2 < 0f) || (d1 < 0f && d2 > 0f))
                && ((d3 > 0f && d4 < 0f) || (d3 < 0f && d4 > 0f))) {
            return true;
        }
        if (Math.abs(d1) < 1e-6f && onSegment(cx, cy, dx, dy, ax, ay)) return true;
        if (Math.abs(d2) < 1e-6f && onSegment(cx, cy, dx, dy, bx, by)) return true;
        if (Math.abs(d3) < 1e-6f && onSegment(ax, ay, bx, by, cx, cy)) return true;
        if (Math.abs(d4) < 1e-6f && onSegment(ax, ay, bx, by, dx, dy)) return true;
        return false;
    }

    private static float turnDeltaRad(int maneuver) {
        switch (maneuver) {
            case M_LEFT: return (float) (-Math.PI / 2.0);
            case M_RIGHT: return (float) (Math.PI / 2.0);
            case M_SLIGHT_LEFT:
            case M_FORK_LEFT:
            case M_OFF_RAMP_LEFT:
            case M_MERGE_LEFT: return (float) Math.toRadians(-42.0);
            case M_SLIGHT_RIGHT:
            case M_FORK_RIGHT:
            case M_OFF_RAMP_RIGHT:
            case M_MERGE_RIGHT: return (float) Math.toRadians(42.0);
            case M_SHARP_LEFT: return (float) Math.toRadians(-132.0);
            case M_SHARP_RIGHT: return (float) Math.toRadians(132.0);
            case M_UTURN_LEFT: return (float) Math.toRadians(-175.0);
            case M_UTURN_RIGHT: return (float) Math.toRadians(175.0);
            default: return 0f;
        }
    }

    private static double deltaX(int x1, int x0, double upm) {
        long dx = (long) x1 - (long) x0;
        if (dx > 0x20000000L) dx -= 0x40000000L;
        else if (dx < -0x20000000L) dx += 0x40000000L;
        return dx / upm;
    }

    static String formatDistance(int meters, int unitMode) {
        int m = Math.max(0, meters);
        Locale locale = Locale.getDefault();
        if (unitMode == UNIT_IMPERIAL_FEET) {
            if (m < 153) {
                float ft = m * 3.28084f;
                int r = ft < 100f ? Math.round(ft / 10f) * 10 : Math.round(ft / 50f) * 50;
                return r + " ft";
            }
            return formatMiles(m, locale);
        }
        if (unitMode == UNIT_IMPERIAL_YARDS) {
            if (m < 153) {
                float yd = m * 1.0936133f;
                int r = yd < 100f ? Math.round(yd / 10f) * 10 : Math.round(yd / 50f) * 50;
                return r + " yd";
            }
            return formatMiles(m, locale);
        }
        if (m < 100) {
            int rounded = Math.round(m / 5f) * 5;
            return rounded + " m";
        }
        if (m < 995) {
            int rounded = Math.round(m / 10f) * 10;
            return rounded + " m";
        }
        if (m < 10000) {
            int tenths = Math.round(m / 100f);
            if (tenths % 10 == 0) {
                return (tenths / 10) + " km";
            }
            return String.format(locale, "%.1f km", tenths / 10f);
        }
        return Math.round(m / 1000f) + " km";
    }

    private static String formatMiles(int meters, Locale locale) {
        float miles = meters / 1609.344f;
        if (miles < 9.95f) {
            int tenths = Math.round(miles * 10f);
            if (tenths % 10 == 0) {
                return (tenths / 10) + " mi";
            }
            return String.format(locale, "%.1f mi", tenths / 10f);
        }
        return Math.round(miles) + " mi";
    }

    private static String cueText(Object cue, Fields f) throws ReflectiveOperationException {
        if (cue == null) return "";
        String shortStr = (String) f.cueShortName.invoke(cue);
        if (shortStr != null && !shortStr.trim().isEmpty()) return shortStr.trim();
        String fullStr = (String) f.cueFullName.invoke(cue);
        return fullStr != null ? fullStr.trim() : "";
    }

    private static String extractDigits(String s) {
        if (s == null || s.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(3);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(c);
            } else if (sb.length() > 0) {
                break;
            }
        }
        return sb.toString();
    }

    private static int resolveStepManeuver(
            String type,
            String side,
            String shape,
            boolean leftHand,
            Object polyView,
            int vertex,
            Object stepObj,
            Fields f) throws ReflectiveOperationException {
        boolean left = "SIDE_LEFT".equals(side);
        boolean right = "SIDE_RIGHT".equals(side);
        double rawSignedTurnDeg = Double.NaN;
        if (!left && !right
                && ("FORK".equals(type) || "OFF_RAMP".equals(type) || "ON_RAMP".equals(type)
                        || "TURN".equals(type) || "COUNTED_TURN".equals(type))
                && !"TURN_STRAIGHT".equals(shape)
                && !"TURN_MERGE".equals(shape)
                && !"TURN_UTURN".equals(shape)) {
            double inDeg = resolveStepIncomingBearing(polyView, vertex, stepObj, f);
            double outDeg = resolveStepOutgoingBearing(polyView, vertex, stepObj, f);
            if (Double.isFinite(inDeg) && Double.isFinite(outDeg)) {
                rawSignedTurnDeg = wrap180(outDeg - inDeg);
            }
        }
        return maneuver(type, side, shape, leftHand, rawSignedTurnDeg);
    }

    static int maneuver(String type, String side, String shape, boolean leftHand) {
        return maneuver(type, side, shape, leftHand, Double.NaN);
    }

    static int maneuver(String type, String side, String shape, boolean leftHand, double rawSignedTurnDeg) {
        boolean left = "SIDE_LEFT".equals(side);
        boolean right = "SIDE_RIGHT".equals(side);
        boolean inferredLeft = !left && !right && Double.isFinite(rawSignedTurnDeg) && rawSignedTurnDeg <= -4.0;
        boolean inferredRight = !left && !right && Double.isFinite(rawSignedTurnDeg) && rawSignedTurnDeg >= 4.0;
        switch (type) {
            case "DEPART":
                return M_DEPART;
            case "STRAIGHT":
            case "NAME_CHANGE":
                return M_STRAIGHT;
            case "LANE_CHANGE":
                return left ? M_SLIGHT_LEFT : right ? M_SLIGHT_RIGHT : M_STRAIGHT;
            case "ROUNDABOUT_ENTER":
            case "ROUNDABOUT_EXIT":
            case "ROUNDABOUT_ENTER_AND_EXIT":
                return M_ROUNDABOUT;
            case "DESTINATION":
                return left ? M_DESTINATION_LEFT : right ? M_DESTINATION_RIGHT : M_DESTINATION;
            case "UTURN":
                return left ? M_UTURN_LEFT : right ? M_UTURN_RIGHT
                        : (leftHand ? M_UTURN_RIGHT : M_UTURN_LEFT);
            case "FORK":
                return (left || inferredLeft) ? M_FORK_LEFT
                        : (right || inferredRight) ? M_FORK_RIGHT : M_STRAIGHT;
            case "MERGE":
                return left ? M_MERGE_LEFT : right ? M_MERGE_RIGHT : M_MERGE;
            case "OFF_RAMP":
                if ("TURN_STRAIGHT".equals(shape)) return M_STRAIGHT;
                if ("TURN_UTURN".equals(shape)) {
                    return left ? M_UTURN_LEFT : right ? M_UTURN_RIGHT
                            : (leftHand ? M_UTURN_RIGHT : M_UTURN_LEFT);
                }
                if ("TURN_SHARP".equals(shape)) {
                    // Traffic handedness cannot tell us which side the exit is on.
                    return (left || inferredLeft) ? M_SHARP_LEFT
                            : (right || inferredRight) ? M_SHARP_RIGHT : M_UNSUPPORTED;
                }
                if (left || inferredLeft) return M_OFF_RAMP_LEFT;
                if (right || inferredRight) return M_OFF_RAMP_RIGHT;
                return M_STRAIGHT;
            case "ON_RAMP":
            case "TURN":
            case "COUNTED_TURN": {
                if ("TURN_STRAIGHT".equals(shape)) return M_STRAIGHT;
                if ("TURN_MERGE".equals(shape)) {
                    return left ? M_MERGE_LEFT : right ? M_MERGE_RIGHT : M_MERGE;
                }
                if ("TURN_UTURN".equals(shape)) {
                    return left ? M_UTURN_LEFT : right ? M_UTURN_RIGHT
                            : (leftHand ? M_UTURN_RIGHT : M_UTURN_LEFT);
                }
                boolean useLeft = left || (!right && inferredLeft);
                boolean useRight = right || (!left && inferredRight);
                if (!useLeft && !useRight) {
                    return ("ON_RAMP".equals(type) || Double.isFinite(rawSignedTurnDeg))
                            ? M_STRAIGHT : M_UNSUPPORTED;
                }
                switch (shape) {
                    case "TURN_SLIGHT":
                    case "TURN_KEEP":
                        return useLeft ? M_SLIGHT_LEFT : M_SLIGHT_RIGHT;
                    case "TURN_SHARP":
                        return useLeft ? M_SHARP_LEFT : M_SHARP_RIGHT;
                    case "TURN_FORK":
                        return useLeft ? M_FORK_LEFT : M_FORK_RIGHT;
                    default:
                        return useLeft ? M_LEFT : M_RIGHT;
                }
            }
            default:
                return M_UNSUPPORTED;
        }
    }

    private static String enumName(Object value) {
        return value instanceof Enum<?> ? ((Enum<?>) value).name() : "";
    }

    private static float clampFloat(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    // Obfuscated field/method names verified against Google Maps 26.44.06.1006895251.
    private static final class Fields {
        final Field rerouting, newRouteRequested, nextDestinationReached;
        final Method progress;
        final Field route, curStep, metersToNextStep, metersFromStart, metersRemaining, routeCompleted;
        final Field steps, cumMeters;
        final Method polyView, polyCount, polyGet;
        final Field ptX, ptY;
        final Method ptUnitsPerMeter;
        final Field maneuverType, turnSide, turnShape, roundaboutTurnAngle, roundaboutTurnNumber,
                stepNumber, polylineVertexOffset, distanceFromPrevStepMeters,
                incomingBearing, outgoingBearing, exitNumber, drivingSide;
        final Method cueShortName, cueFullName;

        Fields(Class<?> guidedRoute) throws ReflectiveOperationException {
            progress = method(guidedRoute, "e");
            rerouting = field(guidedRoute, "g");
            newRouteRequested = field(guidedRoute, "h");
            nextDestinationReached = field(guidedRoute, "i");

            Class<?> progressCls = progress.getReturnType();
            route = field(progressCls, "b");
            curStep = field(progressCls, "d");
            metersToNextStep = field(progressCls, "i");
            metersFromStart = field(progressCls, "l");
            metersRemaining = field(progressCls, "m");
            routeCompleted = field(progressCls, "s");

            Class<?> routeCls = route.getType();
            steps = field(routeCls, "j");
            cumMeters = field(routeCls, "D");
            polyView = method(routeCls, "D");

            Class<?> polyCls = polyView.getReturnType();
            polyCount = method(polyCls, "a");
            polyGet = method(polyCls, "b", int.class);

            Class<?> projectionCls = field(progressCls, "u").getType();
            Field projPos = field(projectionCls, "a");
            Class<?> ptCls = projPos.getType();
            ptX = field(ptCls, "a");
            ptY = field(ptCls, "b");
            ptUnitsPerMeter = method(ptCls, "f");

            Class<?> stepCls = curStep.getType();
            maneuverType = field(stepCls, "c");
            turnSide = field(stepCls, "d");
            turnShape = field(stepCls, "e");
            roundaboutTurnAngle = field(stepCls, "f");
            roundaboutTurnNumber = field(stepCls, "g");
            stepNumber = field(stepCls, "h");
            polylineVertexOffset = field(stepCls, "j");
            distanceFromPrevStepMeters = field(stepCls, "k");
            incomingBearing = field(stepCls, "n");
            outgoingBearing = field(stepCls, "o");
            exitNumber = field(stepCls, "v");
            drivingSide = field(stepCls, "I");

            Class<?> cueCls = exitNumber.getType();
            cueShortName = method(cueCls, "f");
            cueFullName = method(cueCls, "e");
        }

        private static Field field(Class<?> type, String name) throws ReflectiveOperationException {
            Field f = type.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        }

        private static Method method(Class<?> type, String name, Class<?>... args) throws ReflectiveOperationException {
            Method m = type.getDeclaredMethod(name, args);
            m.setAccessible(true);
            return m;
        }
    }
}
