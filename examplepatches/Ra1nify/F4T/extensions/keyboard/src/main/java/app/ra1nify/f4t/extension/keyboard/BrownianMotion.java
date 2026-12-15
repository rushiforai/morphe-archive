package app.ra1nify.f4t.extension.keyboard;

import android.os.SystemClock;

import java.util.Random;

/**
 * 1:1 port of the Samsung BrownianMotion (with its embedded Perlin noise) that drives the blob
 * effects in the realOS hook: positions are fbm(time) * scale * (0.3 * 1.3333334), with time
 * advancing by frequency * dt per frame.
 */
final class BrownianMotion {

    private static final float POSITION_AMPLITUDE = 0.3f;
    private static final float FBM_NORM = 1.3333334f;
    private static final int FRACTAL_LEVEL = 3;

    /** Samsung BrownianMotion.Perlin.perm (256 entries + the first entry 151 repeated at the end). */
    private static final int[] PERM = {
            151, 160, 137, 91, 90, 15, 131, 13, 201, 95, 96, 53, 194, 233, 7, 225,
            140, 36, 103, 30, 69, 142, 8, 99, 37, 240, 21, 10, 23, 190, 6, 148,
            247, 120, 234, 75, 0, 26, 197, 62, 94, 252, 219, 203, 117, 35, 11, 32,
            57, 177, 33, 88, 237, 149, 56, 87, 174, 20, 125, 136, 171, 168, 68, 175,
            74, 165, 71, 134, 139, 48, 27, 166, 77, 146, 158, 231, 83, 111, 229, 122,
            60, 211, 133, 230, 220, 105, 92, 41, 55, 46, 245, 40, 244, 102, 143, 54,
            65, 25, 63, 161, 1, 216, 80, 73, 209, 76, 132, 187, 208, 89, 18, 169,
            200, 196, 135, 130, 116, 188, 159, 86, 164, 100, 109, 198, 173, 186, 3, 64,
            52, 217, 226, 250, 124, 123, 5, 202, 38, 147, 118, 126, 255, 82, 85, 212,
            207, 206, 59, 227, 47, 16, 58, 17, 182, 189, 28, 42, 223, 183, 170, 213,
            119, 248, 152, 2, 44, 154, 163, 70, 221, 153, 101, 155, 167, 43, 172, 9,
            129, 22, 39, 253, 19, 98, 108, 110, 79, 113, 224, 232, 178, 185, 112, 104,
            218, 246, 97, 228, 251, 34, 242, 193, 238, 210, 144, 12, 191, 179, 162, 241,
            81, 51, 145, 235, 249, 14, 239, 107, 49, 192, 214, 31, 181, 199, 106, 157,
            184, 84, 204, 176, 115, 121, 50, 45, 127, 4, 150, 254, 138, 236, 205, 93,
            222, 114, 67, 29, 24, 72, 243, 141, 128, 195, 78, 66, 215, 61, 156, 180,
            151,
    };

    private final float scaleX;
    private final float scaleY;
    private final float frequency;
    private final float[] time = new float[6];
    private long lastMs;

    float x;
    float y;
    float z;

    BrownianMotion(float scaleX, float scaleY, float frequency) {
        this.scaleX = scaleX;
        this.scaleY = scaleY;
        this.frequency = frequency;
        Random random = new Random();
        for (int i = 0; i < time.length; i++) {
            time[i] = -10000f + random.nextFloat() * 10000f;
        }
        lastMs = SystemClock.uptimeMillis();
    }

    void update() {
        long now = SystemClock.uptimeMillis();
        float dt = lastMs > 0L ? Math.min(0.021f, (now - lastMs) / 1000f) : 0f;
        lastMs = now;
        for (int i = 0; i < 3; i++) time[i] += frequency * dt;
        float norm = POSITION_AMPLITUDE * FBM_NORM;
        x = fbm(time[0], FRACTAL_LEVEL) * scaleX * norm;
        y = fbm(time[1], FRACTAL_LEVEL) * scaleY * norm;
        z = fbm(time[2], FRACTAL_LEVEL) * 1000f * norm;
    }

    private float fbm(float v, int octave) {
        float sum = 0f;
        float amp = 0.5f;
        float xv = v;
        for (int i = 0; i < octave; i++) {
            sum += noise1d(xv) * amp;
            xv *= 2f;
            amp *= 0.5f;
        }
        return sum;
    }

    private float noise1d(float v) {
        int i = (int) Math.floor(v) & 255;
        float f = v - (float) Math.floor(v);
        float a = grad(PERM[i], f);
        float b = grad(PERM[i + 1], f - 1f);
        float t = fade(f);
        return (a + (b - a) * t) * 2f;
    }

    private float fade(float t) {
        return ((((6f * t) - 15f) * t) + 10f) * t * t * t;
    }

    private float grad(int hash, float xv) {
        return (hash & 1) == 0 ? xv : -xv;
    }
}
