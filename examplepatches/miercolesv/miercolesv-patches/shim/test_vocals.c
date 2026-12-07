// Host test of the vocals (center cut) stage.
// Input: "vocal" 440 Hz + 1320 Hz in the center (same in L and R), "guitar" 1000 Hz only
// in L, "keys" 1500 Hz only in R, "bass" 60 Hz in the center.
// Prints each part's level in L and R (dB) for mode 0 (normal), 1 (remove), 2 (only vocals).
#define HOST_TEST
#include "pmshim.c"
#include <stdio.h>
#define RATE 48000
static long t = 0;
static int32_t fake_cb(void *s, void *u, void *audio, int32_t n) {
    (void)s; (void)u; float *a = audio;
    for (int i = 0; i < n; i++, t++) {
        double x = 2 * M_PI * t / RATE;
        double vocal = 0.25 * sin(440 * x) + 0.1 * sin(1320 * x + 0.3), bass = 0.2 * sin(60 * x);
        a[2 * i] = (float)(vocal + bass + 0.15 * sin(1000 * x));
        a[2 * i + 1] = (float)(vocal + bass + 0.15 * sin(1500 * x + 1.0));
    }
    return 0;
}
static int32_t ch2(void *s) { (void)s; return 2; }
static int32_t ffl(void *s) { (void)s; return 2; }
static int32_t rate(void *s) { (void)s; return RATE; }
static void fake_set(void *b, data_cb_t cb, void *u) { ((void **)b)[0] = (void *)cb; ((void **)b)[1] = u; }

// amplitude of frequency f in channel q of out[from..to) by least-squares sine fit
static double amp(const float *out, int q, int from, int to, double f) {
    double ss = 0, cc = 0, sc = 0, sx = 0, cx = 0;
    for (int i = from; i < to; i++) {
        double w = 2 * M_PI * f * i / RATE, s = sin(w), c = cos(w), x = out[2 * i + q];
        ss += s * s; cc += c * c; sc += s * c; sx += s * x; cx += c * x;
    }
    double det = ss * cc - sc * sc, a = (sx * cc - cx * sc) / det, b = (cx * ss - sx * sc) / det;
    return sqrt(a * a + b * b);
}
static double db(double a, double ref) { return 20 * log10((a > 1e-9 ? a : 1e-9) / ref); }

int main(void) {
    real_set_data_cb = fake_set; real_get_channels = ch2; real_get_format = ffl; real_get_rate = rate;
    const char *name[] = {"normal", "remove vocals", "only vocals"};
    for (int mode = 0; mode <= 2; mode++) {
        void *builder[2]; t = 0;
        pm_set_data_cb(builder, fake_cb, NULL);
        data_cb_t cb = (data_cb_t)builder[0]; void *ctx = builder[1];
        Java_p_PitchModRate_setVocals(NULL, NULL, 1, mode);
        int N = RATE * 3; float *out = malloc((size_t)N * 8);
        for (int done = 0; done < N; done += 192) cb(NULL, ctx, out + done * 2, 192);
        int from = RATE, to = N;   // skip latency and ramp
        printf("%-14s  vocal440 L %6.1f R %6.1f | vocal1320 L %6.1f | bass60 L %6.1f | guitarL %6.1f | keysR %6.1f dB\n", name[mode],
               db(amp(out, 0, from, to, 440), 0.25), db(amp(out, 1, from, to, 440), 0.25), db(amp(out, 0, from, to, 1320), 0.1),
               db(amp(out, 0, from, to, 60), 0.2), db(amp(out, 0, from, to, 1000), 0.15), db(amp(out, 1, from, to, 1500), 0.15));
        free(out);
    }
    return 0;
}
