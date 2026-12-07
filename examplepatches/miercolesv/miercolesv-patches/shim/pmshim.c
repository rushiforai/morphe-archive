// pmshim: vinyl-style song speed for Spotify (speed and pitch move together).
//
// Loaded as a dependency of liborbit-jni-spotify.so, whose dlsym import is renamed to
// pmsym, so AAudio lookups pass through here.
//
// Songs with a saved speed:
//   * The engine is told speed 1.0 instead of the song's speed. setPlaybackSpeed and
//     setSpeedAutomation vtable entries of the three time-stretchers are wrapped; a
//     request is neutralized when it matches a saved song speed seen in the queue
//     (from Java) or comes from the speed preview.
//   * The AAudio data callback resamples Spotify's output by the audible song's speed
//     (from Java) with a windowed-sinc filter: tempo and pitch move together.
// Podcasts and normal playback pass through untouched.
//
// Vocals (center cut, after the resampler, stereo only): an STFT splits each block into
// frequency bins; per bin the part common to left and right (the center, where lead vocals
// usually sit) is estimated as C = (L+R) * alpha, alpha = 0.5 - 0.5*sqrt(|L-R|^2/|L+R|^2)
// (the "Center Cut" estimate). Mode 1 removes it (instrumental, stays stereo), mode 2 keeps
// only it (a cappella). Bins below ~120 Hz are left alone in mode 1 (bass and kick are
// centered too). Adds N = 2048 frames of latency while active.
#include <dlfcn.h>
#include <math.h>
#include <pthread.h>
#include <stdatomic.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>
#include <sys/mman.h>
#include <time.h>
#include <unistd.h>
#ifdef HOST_TEST
#include <stdio.h>
typedef void JNIEnv; typedef void *jclass; typedef float jfloat; typedef int jint;
#define JNIEXPORT
#define JNICALL
#define LOGI(...) (fprintf(stderr, __VA_ARGS__), fputc(10, stderr))
#else
#include <jni.h>
#include <android/log.h>
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "PitchMod", __VA_ARGS__)
#endif

typedef int32_t (*data_cb_t)(void *stream, void *user, void *audio, int32_t frames);
typedef void (*set_data_cb_t)(void *builder, data_cb_t cb, void *user);
typedef int32_t (*get_i32_t)(void *stream);
static set_data_cb_t real_set_data_cb;
static get_i32_t real_get_channels, real_get_format, real_get_rate;
static _Atomic double g_ratio = 1.0;       // resample ratio = speed of the audible song
static _Atomic int64_t g_preview_until;    // ms; speed preview neutralization window
static _Atomic int g_cc_on;                // center-cut stage running (some song uses it)
static _Atomic int g_cc_mode;              // 0 normal, 1 remove vocals, 2 only vocals

static int64_t now_ms(void) {
    struct timespec ts; clock_gettime(CLOCK_MONOTONIC, &ts);
    return (int64_t)ts.tv_sec * 1000 + ts.tv_nsec / 1000000;
}

// Saved song speeds seen in the queue (from Java). Engine requests for these speeds are
// neutralized to 1.0; anything else (podcasts) passes through.
#define NSPEED 32
static double song_speeds[NSPEED];
static int song_speed_next;
static pthread_mutex_t speeds_mu = PTHREAD_MUTEX_INITIALIZER;

static int is_song_speed(double s) {
    int hit = 0;
    pthread_mutex_lock(&speeds_mu);
    for (int i = 0; i < NSPEED; i++) if (song_speeds[i] > 0 && fabs(song_speeds[i] - s) < 2e-4) { hit = 1; break; }
    pthread_mutex_unlock(&speeds_mu);
    return hit;
}

// ---------------------------------------------------------------------------
// Engine hooks: vtable slots of setPlaybackSpeed / setSpeedAutomation of the three time
// stretchers. No objects are remembered or called later: each request is translated on the
// spot, so destroyed objects are never touched.
//
// The slots differ per Spotify build. The Morphe patch finds them in liborbit (ElfHook.kt:
// the Advanced stretcher's methods by their log strings, the other two by the same vtable
// layout) and writes them into pm_hook_table below, found by its "PMHOOKS1" marker. Each
// entry is (slot, expected target), offsets from liborbit's load base; 0 means no hook. The
// built-in values are Spotify 9.2.2.2593's. A slot is only replaced if it holds the
// expected target, so a wrong table disables the hook instead of hooking something else.

typedef void (*set_speed_t)(void *self, double speed);
typedef struct { char *b, *e, *c; } vec_t;
typedef void (*set_auto_t)(void *self, const vec_t *v);
typedef struct { void *orig; int automation; const char *name; } hook_t;
static hook_t hooks[] = {
    { 0, 0, "Advanced.setPlaybackSpeed" },
    { 0, 0, "Chipmunk.setPlaybackSpeed" },
    { 0, 0, "TimeStretcher.setPlaybackSpeed" },
    { 0, 1, "Advanced.setSpeedAutomation" },
    { 0, 1, "Chipmunk.setSpeedAutomation" },
    { 0, 1, "TimeStretcher.setSpeedAutomation" },
};
#define NHOOK (int)(sizeof hooks / sizeof hooks[0])

typedef struct { char magic[8]; uint64_t e[6][2]; } hook_table_t;
__attribute__((used, aligned(8))) volatile hook_table_t pm_hook_table = { "PMHOOKS1", {
    { 0x16dc220, 0xc78bec }, { 0x16dcac0, 0xc8ad50 }, { 0x16dcc50, 0xc8be08 },
    { 0x16dc210, 0xc78a78 }, { 0x16dcab0, 0xc8ad40 }, { 0x16dcc40, 0xc8bd94 },
} };
static __thread int in_hook;

static void wrap_speed(int h, void *self, double s) {
    set_speed_t orig = (set_speed_t)hooks[h].orig;
    if (in_hook || fabs(s - 1.0) < 1e-4) { orig(self, s); return; }
    int neutral = now_ms() < atomic_load(&g_preview_until) || is_song_speed(s);
    if (neutral) LOGI("%s(%.4f) -> 1.0 (resampled instead)", hooks[h].name, s);
    in_hook = 1;
    orig(self, neutral ? 1.0 : s);
    in_hook = 0;
}

// Saved song speeds arrive as a speed automation: std::vector of 24-byte changes with
// the speed as a double at +0x10. A constant speed that is a known song speed is
// replaced by 1.0; ramps (DJ transitions) and other speeds pass through. Copies are kept in a ring so the engine never sees a
// dangling pointer even if it holds on to the data.
#define ENT 24
#define NCOPY 64
static char *copies[NCOPY];
static int copy_next;
static pthread_mutex_t copies_mu = PTHREAD_MUTEX_INITIALIZER;

static void wrap_auto(int h, void *self, const vec_t *v) {
    set_auto_t orig = (set_auto_t)hooks[h].orig;
    size_t n = v ? (size_t)(v->e - v->b) / ENT : 0;
    if (in_hook || !n) { orig(self, v); return; }
    double s0; memcpy(&s0, v->b + 0x10, 8);
    for (size_t i = 1; i < n; i++) { double s; memcpy(&s, v->b + i * ENT + 0x10, 8); if (fabs(s - s0) > 1e-4) { orig(self, v); return; } }
    if (fabs(s0 - 1.0) < 1e-4 || !(s0 > 0.25 && s0 < 4.0)) { orig(self, v); return; }
    if (!(now_ms() < atomic_load(&g_preview_until) || is_song_speed(s0))) { orig(self, v); return; }
    char *ones = malloc(n * ENT);
    if (!ones) { orig(self, v); return; }
    memcpy(ones, v->b, n * ENT);
    const double one = 1.0;
    for (size_t i = 0; i < n; i++) memcpy(ones + i * ENT + 0x10, &one, 8);
    pthread_mutex_lock(&copies_mu);
    free(copies[copy_next]); copies[copy_next] = ones; copy_next = (copy_next + 1) % NCOPY;
    pthread_mutex_unlock(&copies_mu);
    LOGI("%s(%zu x %.4f) -> 1.0 (resampled instead)", hooks[h].name, n, s0);
    vec_t nv = { ones, ones + n * ENT, ones + n * ENT };
    in_hook = 1;
    orig(self, &nv);
    in_hook = 0;
}

static void ws0(void *o, double s) { wrap_speed(0, o, s); }
static void ws1(void *o, double s) { wrap_speed(1, o, s); }
static void ws2(void *o, double s) { wrap_speed(2, o, s); }
static void wa3(void *o, const vec_t *v) { wrap_auto(3, o, v); }
static void wa4(void *o, const vec_t *v) { wrap_auto(4, o, v); }
static void wa5(void *o, const vec_t *v) { wrap_auto(5, o, v); }
static void *const wrappers[NHOOK] = { (void *)ws0, (void *)ws1, (void *)ws2, (void *)wa3, (void *)wa4, (void *)wa5 };

#ifndef HOST_TEST
static void install_hooks(uintptr_t base) {
    long pg = sysconf(_SC_PAGESIZE);
    for (int i = 0; i < NHOOK; i++) {
        uint64_t off = pm_hook_table.e[i][0], expect = pm_hook_table.e[i][1];
        if (!off || !expect) { LOGI("hook %s: not found in this Spotify build, skipped", hooks[i].name); continue; }
        uintptr_t *slot = (uintptr_t *)(base + off);
        if (*slot != base + expect) { LOGI("hook %s: unexpected slot value, skipped", hooks[i].name); continue; }
        uintptr_t page = (uintptr_t)slot & ~(uintptr_t)(pg - 1);
        if (mprotect((void *)page, pg, PROT_READ | PROT_WRITE)) { LOGI("hook %s: mprotect failed", hooks[i].name); continue; }
        hooks[i].orig = (void *)*slot;
        *slot = (uintptr_t)wrappers[i];
        mprotect((void *)page, pg, PROT_READ);
        LOGI("hook %s installed", hooks[i].name);
    }
}
#endif

JNIEXPORT void JNICALL Java_p_PitchModRate_setRatio(JNIEnv *env, jclass cls, jfloat r) {
    (void)env; (void)cls;
    double v = r > 0.25f && r < 4.0f ? r : 1.0;
    if (fabs(atomic_exchange(&g_ratio, v) - v) > 1e-6) LOGI("ratio %.4f", v);
}

JNIEXPORT void JNICALL Java_p_PitchModRate_setPreview(JNIEnv *env, jclass cls) {
    (void)env; (void)cls;
    atomic_store(&g_preview_until, now_ms() + 10000);
}

JNIEXPORT void JNICALL Java_p_PitchModRate_setVocals(JNIEnv *env, jclass cls, jint on, jint mode) {
    (void)env; (void)cls;
    int m = mode >= 0 && mode <= 2 ? mode : 0;
    int was_on = atomic_exchange(&g_cc_on, on ? 1 : 0), was_m = atomic_exchange(&g_cc_mode, m);
    if (was_on != (on ? 1 : 0) || was_m != m) LOGI("vocals %s, mode %d", on ? "stage on" : "stage off", m);
}

JNIEXPORT void JNICALL Java_p_PitchModRate_addSongSpeed(JNIEnv *env, jclass cls, jfloat s) {
    (void)env; (void)cls;
    if (!(s > 0.25f && s < 4.0f) || fabsf(s - 1.0f) < 1e-4f) return;
    if (is_song_speed(s)) return;
    pthread_mutex_lock(&speeds_mu);
    song_speeds[song_speed_next] = s; song_speed_next = (song_speed_next + 1) % NSPEED;
    pthread_mutex_unlock(&speeds_mu);
    LOGI("song speed %.5f registered", (double)s);
}

// ---------------------------------------------------------------------------
// Windowed-sinc resampler (per stream context)

#define MAXCH 8
#define TAPS 48                 // per side half-width = TAPS/2 input samples (scaled)
#define PHASES 512
#define INCAP (1 << 15)

typedef struct {
    data_cb_t cb;
    void *user;
    int ch, fmt, active;
    float *in;                  // input ring, interleaved float
    int64_t in_end;             // frames written (absolute)
    double pos;                 // read position (absolute input frame)
    double ratio;               // ratio the filter table was built for
    int half;                   // filter half-width in input samples
    float *table;               // PHASES+1 rows of 2*half taps
    void *tmp; int tmp_cap;
    struct cc_s *cc;            // center-cut state (vocals), created on first use
    int cc_active;
} ctx_t;

static double bessel_i0(double x) {
    double s = 1, t = 1;
    for (int k = 1; k < 30; k++) { t *= (x / (2 * k)) * (x / (2 * k)); s += t; }
    return s;
}

static int build_table(ctx_t *c, double ratio) {
    double cutoff = ratio > 1 ? 0.95 / ratio : 0.95;     // anti-alias when speeding up
    int half = (int)ceil(TAPS / 2 / (ratio > 1 ? 1 / ratio : 1));
    float *t = malloc(sizeof(float) * (PHASES + 1) * 2 * half);
    if (!t) return 0;
    const double beta = 9.0, i0b = bessel_i0(beta);
    for (int p = 0; p <= PHASES; p++) {
        double frac = (double)p / PHASES;
        double sum = 0;
        for (int k = 0; k < 2 * half; k++) {
            double x = (k - half + 1) - frac;                  // distance from read pos
            double w = x / half; w = fabs(w) >= 1 ? 0 : bessel_i0(beta * sqrt(1 - w * w)) / i0b;
            double s = x == 0 ? 1 : sin(M_PI * cutoff * x) / (M_PI * cutoff * x);
            t[p * 2 * half + k] = (float)(cutoff * s * w);
            sum += t[p * 2 * half + k];
        }
        for (int k = 0; k < 2 * half; k++) t[p * 2 * half + k] /= (float)sum;   // unity gain
    }
    free(c->table); c->table = t; c->half = half; c->ratio = ratio;
    return 1;
}

static void reset(ctx_t *c) { c->in_end = 0; c->pos = 0; if (c->in) memset(c->in, 0, sizeof(float) * INCAP * c->ch); }

static int ensure(ctx_t *c, int ch, int fmt) {
    if (ch < 1 || ch > MAXCH || (fmt != 1 && fmt != 2)) return 0;
    if (c->in && c->ch == ch) { c->fmt = fmt; return 1; }
    free(c->in);
    c->ch = ch; c->fmt = fmt;
    c->in = calloc((size_t)INCAP * ch, sizeof(float));
    reset(c);
    return c->in != NULL;
}

static int32_t pull(ctx_t *c, void *stream, int n) {
    int bps = c->fmt == 2 ? 4 : 2, bytes = n * c->ch * bps;
    if (c->tmp_cap < bytes) { free(c->tmp); c->tmp = malloc(bytes); c->tmp_cap = c->tmp ? bytes : 0; }
    if (!c->tmp) return 1;
    int32_t r = c->cb(stream, c->user, c->tmp, n);
    for (int i = 0; i < n; i++) {
        float *dst = &c->in[((c->in_end + i) & (INCAP - 1)) * c->ch];
        if (c->fmt == 2) memcpy(dst, (float *)c->tmp + (size_t)i * c->ch, sizeof(float) * c->ch);
        else for (int k = 0; k < c->ch; k++) dst[k] = ((int16_t *)c->tmp)[(size_t)i * c->ch + k] * (1.0f / 32768.0f);
    }
    c->in_end += n;
    return r;
}

static int32_t pm_data_cb_speed(void *stream, void *user, void *audio, int32_t frames);

static int32_t resampled(ctx_t *c, void *stream, void *audio, int frames, double ratio) {
    int32_t res = 0;
    int ch = c->ch, half = c->half;
    for (int i = 0; i < frames; i++) {
        while ((int64_t)c->pos + half + 1 >= c->in_end) { int32_t r = pull(c, stream, 256); if (r) res = r; }
        int64_t ip = (int64_t)floor(c->pos);
        double frac = c->pos - ip;
        int ph = (int)(frac * PHASES);
        float pf = (float)(frac * PHASES - ph);
        const float *t0 = &c->table[ph * 2 * half], *t1 = t0 + 2 * half;
        float acc[MAXCH] = {0};
        for (int k = 0; k < 2 * half; k++) {
            float w = t0[k] + (t1[k] - t0[k]) * pf;
            const float *s = &c->in[((ip - half + 1 + k) & (INCAP - 1)) * ch];
            for (int q = 0; q < ch; q++) acc[q] += w * s[q];
        }
        for (int q = 0; q < ch; q++) {
            if (c->fmt == 2) ((float *)audio)[(size_t)i * ch + q] = acc[q];
            else { float v = acc[q] * 32768.f; ((int16_t *)audio)[(size_t)i * ch + q] = v > 32767.f ? 32767 : v < -32768.f ? -32768 : (int16_t)lrintf(v); }
        }
        c->pos += ratio;
    }
    return res;
}

// ---------------------------------------------------------------------------
// Center cut (STFT, sqrt-Hann, 75% overlap; L and R packed in one complex FFT)

#define CCN 2048
#define CCHOP (CCN / 4)

typedef struct cc_s {
    float in[2][CCN];           // last CCN input frames (L, R)
    float acc[2][CCN];          // overlap-add accumulator
    float out[2][CCHOP];        // finished output for the current hop
    int idx;                    // position within the hop
    float win[CCN];
    float cosv[CCN / 2], sinv[CCN / 2];
    int rev[CCN];
    float re[CCN], im[CCN];
    float rem, iso;             // current (ramped) remove / isolate amounts
    int rate;
} cc_t;

static cc_t *cc_new(int rate) {
    cc_t *c = calloc(1, sizeof(cc_t));
    if (!c) return NULL;
    for (int i = 0; i < CCN; i++) c->win[i] = (float)sqrt(0.5 - 0.5 * cos(2 * M_PI * i / CCN));
    for (int i = 0; i < CCN / 2; i++) { c->cosv[i] = (float)cos(2 * M_PI * i / CCN); c->sinv[i] = (float)sin(2 * M_PI * i / CCN); }
    int bits = 0; while ((1 << bits) < CCN) bits++;
    for (int i = 0; i < CCN; i++) { int r = 0; for (int b = 0; b < bits; b++) if (i & (1 << b)) r |= 1 << (bits - 1 - b); c->rev[i] = r; }
    c->rate = rate > 0 ? rate : 48000;
    return c;
}

static void cc_fft(cc_t *c, int inverse) {
    float *re = c->re, *im = c->im;
    for (int i = 0; i < CCN; i++) { int j = c->rev[i]; if (j > i) { float t = re[i]; re[i] = re[j]; re[j] = t; t = im[i]; im[i] = im[j]; im[j] = t; } }
    for (int len = 2; len <= CCN; len <<= 1) {
        int step = CCN / len, h = len / 2;
        for (int i = 0; i < CCN; i += len)
            for (int k = 0; k < h; k++) {
                float wr = c->cosv[k * step], wi = inverse ? c->sinv[k * step] : -c->sinv[k * step];
                float *ar = &re[i + k], *ai = &im[i + k], *br = &re[i + k + h], *bi = &im[i + k + h];
                float tr = *br * wr - *bi * wi, ti = *br * wi + *bi * wr;
                *br = *ar - tr; *bi = *ai - ti; *ar += tr; *ai += ti;
            }
    }
}

// One STFT frame: analysis of c->in, per-bin center cut, synthesis into c->acc.
static void cc_frame(cc_t *c, int mode) {
    float tr = mode == 1 ? 1.f : 0.f, ti = mode == 2 ? 1.f : 0.f;    // ramp over ~4 hops
    c->rem += (tr - c->rem) * 0.35f; if (fabsf(tr - c->rem) < 1e-3f) c->rem = tr;
    c->iso += (ti - c->iso) * 0.35f; if (fabsf(ti - c->iso) < 1e-3f) c->iso = ti;
    for (int i = 0; i < CCN; i++) { c->re[i] = c->in[0][i] * c->win[i]; c->im[i] = c->in[1][i] * c->win[i]; }
    cc_fft(c, 0);
    const float lo = 100.f, hi = 180.f, binhz = (float)c->rate / CCN;
    for (int k = 0; k <= CCN / 2; k++) {
        int n = (CCN - k) & (CCN - 1);
        // unpack L, R from Z = FFT(l + i r)
        float zr = c->re[k], zi = c->im[k], yr = c->re[n], yi = -c->im[n];        // y = conj(Z[N-k])
        float lr = 0.5f * (zr + yr), li = 0.5f * (zi + yi);
        float rr = 0.5f * (zi - yi), ri = -0.5f * (zr - yr);
        float sr = lr + rr, si = li + ri, dr = lr - rr, di = li - ri;
        float ss = sr * sr + si * si, dd = dr * dr + di * di;
        float alpha = ss > 1e-12f ? 0.5f - 0.5f * sqrtf(dd / ss) : 0.f;
        if (alpha < 0) alpha = 0;
        float cr = sr * alpha, ci = si * alpha;                                  // center estimate
        float f = k * binhz, w = f <= lo ? 0.f : f >= hi ? 1.f : (f - lo) / (hi - lo);
        float a = c->rem * w;                                                    // remove: keep bass
        float olr = lr - a * cr, oli = li - a * ci, orr = rr - a * cr, ori = ri - a * ci;
        olr += c->iso * (w * cr - olr); oli += c->iso * (w * ci - oli);          // isolate: center only
        orr += c->iso * (w * cr - orr); ori += c->iso * (w * ci - ori);
        // repack Z' = L' + i R' at k and N-k
        c->re[k] = olr - ori; c->im[k] = oli + orr;
        if (n != k) { c->re[n] = olr + ori; c->im[n] = -oli + orr; }
    }
    cc_fft(c, 1);
    const float g = 0.5f / CCN;          // 1/N for the inverse FFT, 1/2 for sqrt-Hann^2 at 75% overlap
    for (int i = 0; i < CCN; i++) { c->acc[0][i] += c->re[i] * c->win[i] * g; c->acc[1][i] += c->im[i] * c->win[i] * g; }
}

// Processes interleaved stereo in place (float or int16). Latency CCN - CCHOP + CCHOP frames.
static void cc_process(cc_t *c, void *audio, int frames, int fmt, int mode) {
    for (int i = 0; i < frames; i++) {
        float x[2];
        for (int q = 0; q < 2; q++) x[q] = fmt == 2 ? ((float *)audio)[2 * i + q] : ((int16_t *)audio)[2 * i + q] * (1.0f / 32768.0f);
        for (int q = 0; q < 2; q++) {
            c->in[q][CCN - CCHOP + c->idx] = x[q];
            float y = c->out[q][c->idx];
            if (fmt == 2) ((float *)audio)[2 * i + q] = y;
            else { float v = y * 32768.f; ((int16_t *)audio)[2 * i + q] = v > 32767.f ? 32767 : v < -32768.f ? -32768 : (int16_t)lrintf(v); }
        }
        if (++c->idx == CCHOP) {
            c->idx = 0;
            cc_frame(c, mode);
            for (int q = 0; q < 2; q++) {
                memcpy(c->out[q], c->acc[q], sizeof(float) * CCHOP);
                memmove(c->acc[q], c->acc[q] + CCHOP, sizeof(float) * (CCN - CCHOP));
                memset(c->acc[q] + CCN - CCHOP, 0, sizeof(float) * CCHOP);
                memmove(c->in[q], c->in[q] + CCHOP, sizeof(float) * (CCN - CCHOP));
            }
        }
    }
}

static int32_t pm_data_cb(void *stream, void *user, void *audio, int32_t frames) {
    ctx_t *c = user;
    int32_t r = pm_data_cb_speed(stream, c, audio, frames);
    int on = atomic_load(&g_cc_on);
    int ch = real_get_channels ? real_get_channels(stream) : 2;
    int fmt = real_get_format ? real_get_format(stream) : 1;
    if (!on || ch != 2 || (fmt != 1 && fmt != 2)) {
        if (c->cc_active) { c->cc_active = 0; LOGI("vocals stage bypassed"); }
        return r;
    }
    if (!c->cc) c->cc = cc_new(real_get_rate ? real_get_rate(stream) : 48000);
    if (!c->cc) return r;
    if (!c->cc_active) {
        cc_t *k = c->cc;
        memset(k->in, 0, sizeof k->in); memset(k->acc, 0, sizeof k->acc); memset(k->out, 0, sizeof k->out);
        k->idx = 0; k->rem = k->iso = 0;
        c->cc_active = 1;
        LOGI("vocals stage on (%d Hz)", k->rate);
    }
    cc_process(c->cc, audio, frames, fmt, atomic_load(&g_cc_mode));
    return r;
}

static int32_t pm_data_cb_speed(void *stream, void *user, void *audio, int32_t frames) {
    ctx_t *c = user;
    double ratio = atomic_load(&g_ratio);
    if (!(ratio > 0.25 && ratio < 4.0)) ratio = 1.0;
    int ch = real_get_channels ? real_get_channels(stream) : 2;
    int fmt = real_get_format ? real_get_format(stream) : 1;
    if (fabs(ratio - 1.0) < 1e-4 || !ensure(c, ch, fmt)) {
        if (c->active) { c->active = 0; LOGI("bypass"); }
        return c->cb(stream, c->user, audio, frames);
    }
    if (fabs(c->ratio - ratio) > 1e-6 && !build_table(c, ratio)) return c->cb(stream, c->user, audio, frames);
    if (!c->active) {
        reset(c);
        // prime: history of half-width so the first output frame has context
        c->pos = c->half;
        LOGI("vinyl x%.3f (%d ch, fmt %d, %d taps)", ratio, ch, fmt, 2 * c->half);
        c->active = 1;
    }
    return resampled(c, stream, audio, frames, ratio);
}

static void pm_set_data_cb(void *builder, data_cb_t cb, void *user) {
    if (!cb) { real_set_data_cb(builder, cb, user); return; }
    ctx_t *c = calloc(1, sizeof(ctx_t));
    if (!c) { real_set_data_cb(builder, cb, user); return; }
    c->cb = cb; c->user = user;
    LOGI("audio callback wrapped");
    real_set_data_cb(builder, pm_data_cb, c);
}

#ifndef HOST_TEST
static pthread_once_t hook_once = PTHREAD_ONCE_INIT;
static uintptr_t caller_base;
static void do_install(void) { if (caller_base) install_hooks(caller_base); }
#endif

// Replacement for liborbit's dlsym import (renamed to pmsym).
__attribute__((visibility("default"))) void *pmsym(void *handle, const char *name) {
#ifndef HOST_TEST
    if (!caller_base) {
        Dl_info info;
        if (dladdr(__builtin_return_address(0), &info) && info.dli_fbase) caller_base = (uintptr_t)info.dli_fbase;
    }
    pthread_once(&hook_once, do_install);
#endif
    void *p = dlsym(handle, name);
    if (!p || !name) return p;
    if (!strcmp(name, "AAudioStreamBuilder_setDataCallback")) {
        real_set_data_cb = (set_data_cb_t)p;
        if (!real_get_channels) real_get_channels = (get_i32_t)dlsym(handle, "AAudioStream_getChannelCount");
        if (!real_get_format) real_get_format = (get_i32_t)dlsym(handle, "AAudioStream_getFormat");
        if (!real_get_rate) real_get_rate = (get_i32_t)dlsym(handle, "AAudioStream_getSampleRate");
        return (void *)pm_set_data_cb;
    }
    return p;
}
