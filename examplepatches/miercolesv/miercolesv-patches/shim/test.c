#define HOST_TEST
#include "pmshim.c"
#include <stdio.h>
static double ph = 0; static long produced_in = 0; static double tone = 440;
static int32_t fake_cb(void *s, void *u, void *audio, int32_t n) {
    (void)s; (void)u; float *a = audio;
    for (int i = 0; i < n; i++) { float v = (float)(0.4 * sin(ph)); ph += 2 * M_PI * tone / 44100; a[2*i] = v; a[2*i+1] = v; }
    produced_in += n; return 0;
}
static int32_t ch2(void *s) { (void)s; return 2; } static int32_t ffl(void *s) { (void)s; return 2; }
static void fake_set(void *b, data_cb_t cb, void *u) { ((void**)b)[0] = (void*)cb; ((void**)b)[1] = u; }
int main(int argc, char **argv) {
    double r = argc > 1 ? atof(argv[1]) : 1.25; if (argc > 2) tone = atof(argv[2]);
    real_set_data_cb = fake_set; real_get_channels = ch2; real_get_format = ffl;
    void *builder[2]; pm_set_data_cb(builder, fake_cb, NULL);
    data_cb_t cb = (data_cb_t)builder[0]; void *ctx = builder[1];
    Java_p_PitchModRate_setRatio(NULL, NULL, (float)r);
    int N = 44100 * 4; float *out = malloc(N * 8); long outn = 0;
    while (outn < N) { int n = N - outn < 192 ? N - outn : 192; cb(NULL, ctx, out + outn * 2, n); outn += n; }
    // dominant frequency via zero crossings + SNR via fitting a sine at expected freq
    int M = 88200, zc = 0; for (int i = N - M; i < N - 1; i++) if ((out[2*i] < 0) != (out[2*i+2] < 0)) zc++;
    double f = tone * r, sc = 0, ss = 0, cc = 0, sx = 0, cx = 0, xx = 0;
    for (int i = N - M; i < N; i++) { double w = 2*M_PI*f*i/44100, s = sin(w), c = cos(w), x = out[2*i]; sx += s*x; cx += c*x; xx += x*x; ss += s*s; cc += c*c; sc += s*c; }
    double det = ss*cc - sc*sc, a = (sx*cc - cx*sc)/det, b = (cx*ss - sx*sc)/det, sig = a*sx + b*cx, noise = xx - sig;
    double rms=sqrt(xx/M);
    printf("rms=%.4f (in 0.2828) ", rms);
    printf("r=%.3f tone=%.0f in/out=%.4f freq=%.1f (expect %.1f) SNR=%.1f dB\n", r, tone, (double)produced_in/outn, zc/4.0, f, 10*log10(sig/(noise > 1e-20 ? noise : 1e-20)));
    return 0;
}
