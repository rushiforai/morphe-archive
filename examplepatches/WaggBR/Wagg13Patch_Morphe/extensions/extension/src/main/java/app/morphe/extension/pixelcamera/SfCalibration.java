// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfCalibration.java
package app.morphe.extension.pixelcamera;

import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.params.ColorSpaceTransform;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;

/**
 * Calibrazione colore OnePlus per HDR+.
 *
 * Il driver del OnePlus 15 dichiara per ogni camera fisica colorTransform1/2 uguali ai file OnePlus
 * /odm/etc/camera/dng/ColorMatrix1/2 (illuminante 1 = D65, 2 = Standard A: le forward matrix calcolate con questa
 * coppia sono le più plausibili), ma forwardMatrix1/2 uguali per tutte le camere (valori generici /128), non
 * calibrati: HDR+ converte i colori con una matrice generica.
 *
 * Qui si danno a HDR+ le forward matrix calcolate dalle matrici OnePlus di ogni obiettivo
 * (metodo DNG: FM = Bradford(illuminante -> D50) · inv(CM) · diag(neutro)), con gli illuminanti del driver.
 */
final class SfCalibration {
    private SfCalibration() {}

    private static final String TAG = "EuthopiarCalib";

    /** ColorMatrix1 (D65) e ColorMatrix2 (luce A) da /odm/etc/camera/dng, per camera fisica. */
    private static final Map<String, double[][]> CM = new HashMap<>();

    static {
        CM.put("2", new double[][] { // principale (infinitimain)
                {0.850467, -0.276103, -0.083560, -0.415717, 1.248413, 0.208739, -0.097189, 0.226710, 0.511519},
                {1.226334, -0.541471, -0.020712, -0.414097, 1.419562, 0.356118, -0.037601, 0.178113, 0.726016}});
        CM.put("3", new double[][] { // grandangolo (infinitiultrawide)
                {0.944674, -0.158385, -0.098456, -0.431274, 1.268615, 0.203658, -0.094561, 0.347835, 0.510010},
                {1.338373, -0.402117, -0.020623, -0.398696, 1.398250, 0.368727, -0.012221, 0.296862, 0.729867}});
        CM.put("4", new double[][] { // tele (infinititele)
                {0.861461, -0.177067, -0.097588, -0.415675, 1.335970, 0.127704, -0.102700, 0.320028, 0.545297},
                {1.149438, -0.377398, -0.029711, -0.415396, 1.467744, 0.224352, -0.028896, 0.254917, 0.755012}});
    }

    private static final double[] XYZ_A = {1.09850, 1.0, 0.35585};
    private static final double[] XYZ_D65 = {0.95047, 1.0, 1.08883};
    private static final double[] XYZ_D50 = {0.96422, 1.0, 0.82521};
    private static final double[][] BRADFORD = {
            {0.8951, 0.2664, -0.1614}, {-0.7502, 1.7135, 0.0367}, {0.0389, -0.0685, 1.0296}};

    private static final Map<String, ColorSpaceTransform[]> FM = new HashMap<>();

    static boolean enabled() {
        return SfSettings.bool(SfSettings.OP_CALIBRATION, true);
    }

    /** Valore calibrato per la chiave e la camera fisica, o null se non va cambiato. */
    static Object override(CameraCharacteristics.Key<?> key, String camera, Object value) {
        if (camera == null || !CM.containsKey(camera) || !enabled()) return null;
        try {
            if (key.equals(CameraCharacteristics.SENSOR_REFERENCE_ILLUMINANT1)) {
                return CameraCharacteristics.SENSOR_REFERENCE_ILLUMINANT1_D65;
            }
            if (key.equals(CameraCharacteristics.SENSOR_REFERENCE_ILLUMINANT2)) {
                return (byte) CameraCharacteristics.SENSOR_REFERENCE_ILLUMINANT1_STANDARD_A;
            }
            if (key.equals(CameraCharacteristics.SENSOR_COLOR_TRANSFORM1)) return transform(CM.get(camera)[0]);
            if (key.equals(CameraCharacteristics.SENSOR_COLOR_TRANSFORM2)) return transform(CM.get(camera)[1]);
            if (key.equals(CameraCharacteristics.SENSOR_FORWARD_MATRIX1)) return forward(camera)[0];
            if (key.equals(CameraCharacteristics.SENSOR_FORWARD_MATRIX2)) return forward(camera)[1];
        } catch (Throwable t) {
            Log.w(TAG, "calibrazione non applicata per " + key.getName() + ": " + t);
        }
        return null;
    }

    private static synchronized ColorSpaceTransform[] forward(String camera) {
        ColorSpaceTransform[] f = FM.get(camera);
        if (f == null) {
            double[][] cm = CM.get(camera);
            double[] fm1 = forwardMatrix(cm[0], XYZ_D65), fm2 = forwardMatrix(cm[1], XYZ_A);
            f = new ColorSpaceTransform[] {transform(fm1), transform(fm2)};
            FM.put(camera, f);
            Log.i(TAG, "camera " + camera + ": forward matrix calcolate " + java.util.Arrays.toString(fm1)
                    + " / " + java.util.Arrays.toString(fm2));
        }
        return f;
    }

    /** FM = Bradford(ill -> D50) · inv(CM) · diag(CM · XYZ_ill), scalata perché FM · (1,1,1) = D50. */
    static double[] forwardMatrix(double[] cm, double[] ill) {
        double[] inv = invert(cm);
        double[] neutral = mulVec(cm, ill);
        double[] diag = {neutral[0], 0, 0, 0, neutral[1], 0, 0, 0, neutral[2]};
        double[] fm = mul(bradford(ill, XYZ_D50), mul(inv, diag));
        double[] white = mulVec(fm, new double[] {1, 1, 1});
        double s = XYZ_D50[1] / white[1];
        for (int i = 0; i < 9; i++) fm[i] *= s;
        return fm;
    }

    private static double[] bradford(double[] src, double[] dst) {
        double[] b = flat(BRADFORD), bi = invert(b);
        double[] s = mulVec(b, src), d = mulVec(b, dst);
        double[] scale = {d[0] / s[0], 0, 0, 0, d[1] / s[1], 0, 0, 0, d[2] / s[2]};
        return mul(bi, mul(scale, b));
    }

    private static double[] flat(double[][] m) {
        double[] r = new double[9];
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) r[i * 3 + j] = m[i][j];
        return r;
    }

    private static double[] mul(double[] a, double[] b) {
        double[] r = new double[9];
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                for (int k = 0; k < 3; k++) r[i * 3 + j] += a[i * 3 + k] * b[k * 3 + j];
        return r;
    }

    private static double[] mulVec(double[] a, double[] v) {
        double[] r = new double[3];
        for (int i = 0; i < 3; i++) for (int k = 0; k < 3; k++) r[i] += a[i * 3 + k] * v[k];
        return r;
    }

    private static double[] invert(double[] m) {
        double a = m[0], b = m[1], c = m[2], d = m[3], e = m[4], f = m[5], g = m[6], h = m[7], i = m[8];
        double A = e * i - f * h, B = -(d * i - f * g), C = d * h - e * g;
        double det = a * A + b * B + c * C;
        return new double[] {
                A / det, -(b * i - c * h) / det, (b * f - c * e) / det,
                B / det, (a * i - c * g) / det, -(a * f - c * d) / det,
                C / det, -(a * h - b * g) / det, (a * e - b * d) / det};
    }

    private static ColorSpaceTransform transform(double[] m) {
        int[] r = new int[18];
        for (int i = 0; i < 9; i++) {
            r[i * 2] = (int) Math.round(m[i] * 10000);
            r[i * 2 + 1] = 10000;
        }
        return new ColorSpaceTransform(r);
    }
}
