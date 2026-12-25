// Widens the green zone of the tapping bar (FastTapVC) when its screen opens, before the game draws the zone.
// The same two values place the zone on screen and decide whether the cursor is in it.
#define H __attribute__((visibility("hidden")))
extern H void setBarDirection(void *bar, int direction);
H __attribute__((used)) void widen(void *bar, int direction, char *vc) {
    char *config = *(char **)(vc + 0x138);
    float *bottom = (float *)(config + 0x18), *top = (float *)(config + 0x1c);   // 0 is the bottom of the bar, 1 the top
    if (*bottom > 0.15f) *bottom = 0.15f;                                         // the cursor starts at 0, so tapping stays necessary
    *top = 1.0f;                                                                  // the cursor cannot go higher
    setBarDirection(bar, direction);
}
#ifdef __x86_64__
__asm__(".section .text.a,\"ax\"\n.globl entry\nentry: movq %rbx,%rdx\njmp widen\n.text\n");
#else
__asm__(".section .text.a,\"ax\"\n.globl entry\nentry: mov x2,x19\nb widen\n.text\n");
#endif
