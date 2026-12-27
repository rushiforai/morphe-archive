// Multiplies the reward picked on the "Choose your reward" screen (ActivityRewardVC): stars, creatures, stamp cards, seasons,
// friendship and romance. Replaces duDebugDrawTileCacheContours, an unused debug routine.
typedef struct { void *begin, *end, *cap; } Vec;              // std::vector<Requirement>, returned through a hidden pointer
typedef struct { _Alignas(16) char b[0x3b0]; } RewardInfo;    // sizeof(Bpc::RewardInfo) == 0x3a8
#define H __attribute__((visibility("hidden")))
#define USED H __attribute__((used))
extern H void addRewardInfo(char *reward, const char *info, int resolve);
extern H void multiplyRewardsUniform(char *info, float factor);
extern H Vec getRequirements(const char *info);
extern H void copyRewardInfo(char *dst, const char *src);
extern H void destroyRewardInfo(char *info);
extern H const char *findReward(const char *id);              // RewardInfoFactory::tryGetResolvedReward
extern H void makeReward(char *out, const char *info);        // Reward::Reward(RewardInfo const&): holds its own copy of info
extern H void rewardForId(char *out, const char *id);         // Reward::rewardForId: points to the shared definition

// Where these calls of the game return to, when they come from the callback of the reward screen.
extern H const char CREATURE_GRANT[], MAIL_GRANT[], MAIL_SHOW[];

// Last four bytes of the compiled code. The patch overwrites them with the multiplier chosen in Morphe.
extern H const volatile float MULTIPLIER;
__asm__(".section .text.z,\"ax\"\n.balign 4\n.globl MULTIPLIER\n.hidden MULTIPLIER\nMULTIPLIER: .float 10.0\n.text\n");

static void scale(char *info) { multiplyRewardsUniform(info, MULTIPLIER); }

// Stars. Replaces the addRewardInfo call of InteractionActionState::afterCompleteScript for the chosen reward.
USED void award(char *reward, const char *info, int resolve) {
    addRewardInfo(reward, info, resolve);
    scale(*(char **)(reward + 0x20) - 0x3a8);                  // the copy that was just appended
}

// Replaces getRequirements calls that read amounts to show. Every user of the screen is multiplied, so the buttons always are.
USED Vec shown(const char *info) {
    RewardInfo copy;
    copyRewardInfo(copy.b, info);
    scale(copy.b);
    Vec v = getRequirements(copy.b);
    destroyRewardInfo(copy.b);
    return v;
}
USED Vec shownFrom(const char *info, const char *caller) { return caller == MAIL_SHOW ? shown(info) : getRequirements(info); }

// Replaces rewardForId calls that lead to the grant. The shared definition is copied, never modified.
USED char *picked(char *out, const char *id) {
    const char *info = findReward(id);
    if (info) {
        makeReward(out, info);
        scale(*(char **)(out + 0x18));
    } else rewardForId(out, id);
    return out;
}
// Creatures and stamp cards are granted by functions that other screens use too, so their caller decides.
USED char *pickedFrom(char *out, const char *id, const char *caller) {
    if (caller == CREATURE_GRANT || caller == MAIL_GRANT) return picked(out, id);
    rewardForId(out, id);
    return out;
}

// The ...From stubs run in the game's function before it changes its frame pointer again: its return address is next to it.
#ifdef __aarch64__
__asm__(".section .text.a,\"ax\"\n"
        ".globl pickedStub\npickedStub: mov x1,x0\nmov x0,x8\nb picked\n"
        ".globl pickedFromStub\npickedFromStub: mov x1,x0\nmov x0,x8\nldr x2,[x29,#8]\nb pickedFrom\n"
        ".globl shownFromStub\nshownFromStub: ldr x1,[x29,#8]\nb shownFrom\n"
        ".globl rewardForId\nrewardForId: mov x8,x0\nmov x0,x1\nb gameRewardForId\n.text\n");
#else
__asm__(".section .text.a,\"ax\"\n"
        ".globl pickedStub\n.set pickedStub,picked\n"
        ".globl pickedFromStub\npickedFromStub: movq 8(%rbp),%rdx\njmp pickedFrom\n"
        ".globl shownFromStub\nshownFromStub: movq 8(%rbp),%rdx\njmp shownFrom\n.text\n");
#endif
