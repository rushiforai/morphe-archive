package io.github.wertos97.extension.hudview;

/**
 * Holds the Waze map viewport homography captured from MapVisibleAreaChanged events.
 * The four viewport corners (geographic coordinates) are mapped to the normalized screen
 * rectangle [0,1]x[0,1]; projecting route points through the same matrix gives exactly the
 * geometry, layout and zoom of the ordinary Waze map view.
 */
final class HudMapCamera {
    private static final HudMapCamera INSTANCE = new HudMapCamera();
    private static final long MIN_UPDATE_INTERVAL_MS = 33L;

    static HudMapCamera get() {
        return INSTANCE;
    }

    private static final class Matrix {
        final double h11, h12, h13;
        final double h21, h22, h23;
        final double h31, h32;
        final double refLat, refLon;

        Matrix(double[] h, double refLat, double refLon) {
            this.h11 = h[0];
            this.h12 = h[1];
            this.h13 = h[2];
            this.h21 = h[3];
            this.h22 = h[4];
            this.h23 = h[5];
            this.h31 = h[6];
            this.h32 = h[7];
            this.refLat = refLat;
            this.refLon = refLon;
        }
    }

    private volatile Matrix matrix;
    private volatile long lastAttemptMs;

    private HudMapCamera() {
    }

    boolean hasMatrix() {
        return matrix != null;
    }

    void update(byte[] data) {
        long now = System.currentTimeMillis();
        if (now - lastAttemptMs < MIN_UPDATE_INTERVAL_MS) return;
        lastAttemptMs = now;
        try {
            Object event = Proto.parse("com.waze.jni.protos.map.MapVisibleAreaChanged", data);
            if (event == null) return;
            Object area = Proto.invoke(event, "getNewArea");
            if (area == null) return;
            Object poly = Proto.invoke(area, "getViewportCornersPolygon");
            if (poly == null) return;
            double[] tl = readPosition(Proto.invoke(poly, "getTopLeft"));
            double[] tr = readPosition(Proto.invoke(poly, "getTopRight"));
            double[] bl = readPosition(Proto.invoke(poly, "getBottomLeft"));
            double[] br = readPosition(Proto.invoke(poly, "getBottomRight"));
            if (tl == null || tr == null || bl == null || br == null) return;

            double refLat = (tl[0] + tr[0] + bl[0] + br[0]) * 0.25;
            double refLon = (tl[1] + tr[1] + bl[1] + br[1]) * 0.25;
            double[] wx = new double[4];
            double[] wy = new double[4];
            double[][] corners = {tl, tr, bl, br};
            for (int i = 0; i < 4; i++) {
                wx[i] = Geo.eastMeters(refLat, refLon, corners[i][0], corners[i][1]);
                wy[i] = Geo.northMeters(refLat, refLon, corners[i][0], corners[i][1]);
            }
            double[] u = {0.0, 1.0, 0.0, 1.0};
            double[] v = {0.0, 0.0, 1.0, 1.0};
            double[] h = solveHomography(wx, wy, u, v);
            if (h == null) return;
            matrix = new Matrix(h, refLat, refLon);
        } catch (Throwable ignored) {
        }
    }

    /** Projects lat/lon into normalized map-viewport coordinates [0,1]x[0,1]. */
    boolean project(double lat, double lon, float[] out) {
        Matrix m = matrix;
        if (m == null) return false;
        double x = Geo.eastMeters(m.refLat, m.refLon, lat, lon);
        double y = Geo.northMeters(m.refLat, m.refLon, lat, lon);
        double den = m.h31 * x + m.h32 * y + 1.0;
        // The homography is normalized to den=1 at the viewport centre; ground points in
        // front of the camera keep a positive denominator, points at/behind the horizon do not.
        if (den <= 1e-7) return false;
        double u = (m.h11 * x + m.h12 * y + m.h13) / den;
        double v = (m.h21 * x + m.h22 * y + m.h23) / den;
        if (!Double.isFinite(u) || !Double.isFinite(v)) return false;
        out[0] = (float) u;
        out[1] = (float) v;
        return true;
    }

    private static double[] readPosition(Object pos) throws Exception {
        if (pos == null) return null;
        int rawLat = Proto.invokeInt(pos, "getLatitude");
        int rawLon = Proto.invokeInt(pos, "getLongitude");
        if (rawLat == 0 && rawLon == 0) return null;
        double lat = rawLat / 1000000.0;
        double lon = rawLon / 1000000.0;
        if (lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) return null;
        return new double[]{lat, lon};
    }

    private static double[] solveHomography(double[] x, double[] y, double[] u, double[] v) {
        double[][] a = new double[8][9];
        for (int i = 0; i < 4; i++) {
            double X = x[i], Y = y[i], U = u[i], V = v[i];
            int r = i * 2;
            a[r][0] = X; a[r][1] = Y; a[r][2] = 1.0;
            a[r][3] = 0; a[r][4] = 0; a[r][5] = 0;
            a[r][6] = -U * X; a[r][7] = -U * Y; a[r][8] = U;
            a[r + 1][0] = 0; a[r + 1][1] = 0; a[r + 1][2] = 0;
            a[r + 1][3] = X; a[r + 1][4] = Y; a[r + 1][5] = 1.0;
            a[r + 1][6] = -V * X; a[r + 1][7] = -V * Y; a[r + 1][8] = V;
        }
        // Gauss-Jordan with partial pivoting.
        for (int col = 0; col < 8; col++) {
            int pivot = col;
            double best = Math.abs(a[pivot][col]);
            for (int row = col + 1; row < 8; row++) {
                double val = Math.abs(a[row][col]);
                if (val > best) {
                    best = val;
                    pivot = row;
                }
            }
            if (best < 1e-12) return null;
            if (pivot != col) {
                double[] tmp = a[pivot];
                a[pivot] = a[col];
                a[col] = tmp;
            }
            double div = a[col][col];
            for (int k = col; k <= 8; k++) a[col][k] /= div;
            for (int row = 0; row < 8; row++) {
                if (row == col) continue;
                double factor = a[row][col];
                if (factor == 0.0) continue;
                for (int k = col; k <= 8; k++) a[row][k] -= factor * a[col][k];
            }
        }
        double[] h = new double[8];
        for (int i = 0; i < 8; i++) h[i] = a[i][8];
        return h;
    }
}
