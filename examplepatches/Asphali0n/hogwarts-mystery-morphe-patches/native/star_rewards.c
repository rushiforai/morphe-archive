// Multiplies the reward chosen after a star activity. Replaces duDebugDrawTileCachePolyMesh, an unused debug routine.
typedef struct { void *begin, *end, *cap; } Vec;              // std::vector<Requirement>, returned through a hidden pointer
typedef struct { _Alignas(16) char b[0x3b0]; } RewardInfo;    // sizeof(Bpc::RewardInfo) == 0x3a8
#define H __attribute__((visibility("hidden")))
extern H void addRewardInfo(char *reward, const char *info, int resolve);
extern H void multiplyRewardsUniform(char *info, float factor);
extern H Vec getRequirements(const char *info);
extern H void copyRewardInfo(char *dst, const char *src);
extern H void destroyRewardInfo(char *info);
extern H long getAmount(const char *wallet, const void *type, int strict);
extern H void setAmount(char *wallet, const void *type, long amount, int strict);
extern H char STAR_CALLBACK_VTABLE[];                          // callback given by ScenarioHudView::showActivityCompleteRewards

// Last four bytes of the compiled code. The patch overwrites them with the multiplier chosen in Morphe.
extern H const volatile float MULTIPLIER;
__asm__(".section .text.z,\"ax\"\n.balign 4\n.globl MULTIPLIER\n.hidden MULTIPLIER\nMULTIPLIER: .float 10.0\n.text\n");

static void scale(char *info) {
    char *wallet = info + 0x60;
    multiplyRewardsUniform(info, MULTIPLIER);
}

// Replaces the addRewardInfo call of InteractionActionState::afterCompleteScript for the chosen reward.
__attribute__((used, section(".text.a"))) void award(char *reward, const char *info, int resolve) {
    addRewardInfo(reward, info, resolve);
    scale(*(char **)(reward + 0x20) - 0x3a8);                  // the copy that was just appended
}

// Replaces the getRequirements call of ActivityRewardVC::onViewLoaded, which fills the three buttons.
__attribute__((used, section(".text.b"))) Vec shown(const char *info, const char *view) {
    void **callback = *(void ***)(view + 0x1a0);
    if (!callback || *callback != (void *)STAR_CALLBACK_VTABLE) return getRequirements(info);
    RewardInfo copy;
    copyRewardInfo(copy.b, info);
    scale(copy.b);
    Vec v = getRequirements(copy.b);
    destroyRewardInfo(copy.b);
    return v;
}
#ifdef __aarch64__
__asm__(".section .text.c,\"ax\"\n.globl shown_stub\nshown_stub: mov x1, x20\n b shown\n");
#else
__asm__(".section .text.c,\"ax\"\n.globl shown_stub\nshown_stub: movq -0x1c0(%rbp), %rdx\n subq $0x158, %rdx\n jmp shown\n");
#endif
