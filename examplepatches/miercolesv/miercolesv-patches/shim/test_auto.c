#define HOST_TEST
#include "pmshim.c"
// Hook decision logic: which engine requests are turned into 1.0.
static double got[8]; static size_t gotn;
static void fake_speed(void *self, double s) { (void)self; got[0] = s; gotn = 1; }
static void fake_auto(void *self, const vec_t *v) { (void)self; gotn = (v->e - v->b) / ENT; for (size_t i = 0; i < gotn; i++) memcpy(&got[i], v->b + i*ENT + 0x10, 8); }
static int fails;
static void expect(const char *what, double want) { int ok = fabs(got[0] - want) < 1e-9; if (!ok) fails++; printf("%-44s engine got %.5f  %s\n", what, got[0], ok ? "ok" : "FAIL"); }
int main(void) {
    for (int i = 0; i < NHOOK; i++) hooks[i].orig = hooks[i].automation ? (void *)fake_auto : (void *)fake_speed;
    int obj;
    wrap_speed(0, &obj, 1.5);                      expect("podcast 1.5 (unknown speed)", 1.5);
    Java_p_PitchModRate_addSongSpeed(NULL, NULL, 0.86310f);
    wrap_speed(2, &obj, 0.86309934);               expect("saved song 0.8631 via setPlaybackSpeed", 1.0);
    wrap_speed(0, &obj, 1.5);                      expect("podcast 1.5 after song registered", 1.5);
    char buf[2*ENT] = {0}; double sp = 0.86309934; memcpy(buf + 0x10, &sp, 8); memcpy(buf + ENT + 0x10, &sp, 8);
    vec_t v = { buf, buf + 2*ENT, buf + 2*ENT };
    wrap_auto(3, &obj, &v);                        expect("saved song via speed automation", 1.0);
    double ramp = 1.1; memcpy(buf + ENT + 0x10, &ramp, 8);
    wrap_auto(3, &obj, &v);                        expect("ramp automation (DJ transition)", 0.86309934);
    double other = 1.25; memcpy(buf + 0x10, &other, 8); memcpy(buf + ENT + 0x10, &other, 8);
    wrap_auto(5, &obj, &v);                        expect("automation, unknown speed 1.25", 1.25);
    Java_p_PitchModRate_setPreview(NULL, NULL);
    wrap_speed(1, &obj, 1.2085);                   expect("preview 1.2085", 1.0);
    for (int i = 0; i < 200; i++) wrap_auto(4, &obj, &v);   // copy ring wraps around
    expect("automation during preview (ring x200)", 1.0);
    printf("%s\n", fails ? "FAILED" : "all ok");
    return fails;
}
