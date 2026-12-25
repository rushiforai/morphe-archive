// Multiplies the friendship experience a character receives, where it is granted and on the screens that announce it.
// Placed inside btGjkEpaSolver2::SignedDistance (sphere version), which nothing refers to.
#define H __attribute__((visibility("hidden")))
#define USED H __attribute__((used))
#define AT(p, off, type) (*(type *)((char *)(p) + (off)))
typedef struct { char *state; long *count; } StatePtr;                     // std::shared_ptr<CompanionState>
typedef struct { long applies, amount; } Result;
// CompanionState. Each number is stored as value, value ^ key, key.
#define XP(s) AT(s, 0x20, long)
#define LEVEL(s) AT(s, 0x38, long)
#define ONGOING(s) AT(s, 0xa0, long)                                       // progress towards the next reward, once at the maximum level
#define CHOSEN(s) ((char *)(s) + 0x120)                                    // the reward the player picked for it
extern H char *getLocal(const char *caller);                               // HPPlayer
extern H void getState(StatePtr *out, const void *states, const void *id); // CompanionStates::getUnlockedCompanionState
extern H int shouldMultiplyCharisma(void *manager, const char *info, const char *reward);
extern H float getCharismaMult(void *manager);
extern H long getMaxLevel(const char *state), getTotalXPRequiredForMax(const char *state), getExpectedThreshold(const char *state);
extern H int getThresholdForCurrentYear(const char *state);
extern H int isEmpty(const char *reward);
extern H long getBaseXp(const void *study, const void *id);                // IdleStudyState::getBaseXpRewardForCompanion

// Last four bytes of the compiled code. The patch overwrites them with the multiplier chosen in Morphe.
extern H const volatile int MULTIPLIER;
__asm__(".section .text.z,\"ax\"\n.balign 4\n.globl MULTIPLIER\n.hidden MULTIPLIER\nMULTIPLIER: .long 10\n.text\n");

// The game applies one reward per gain after the maximum level, and its screens loop over every threshold crossed. So a gain
// goes up to the maximum level, or after it crosses one threshold at most. It is never smaller than the original one.
// charisma: what the game multiplies the result by. granting: without a picked reward, a threshold crossed only because of the
// patch would give nothing, so the gain stops just before it.
static long scaled(const char *id, long amount, float charisma, int granting) {
    int multiplier = MULTIPLIER;
    if (amount <= 0 || multiplier <= 1) return amount;
    StatePtr p = { 0, 0 };
    getState(&p, AT(getLocal("friendship"), 0x888, void *), id);
    if (!p.state) return amount;
    long result = (amount > 0x7fffffff ? 0x7fffffff : amount) * multiplier, most;
    if (LEVEL(p.state) < getMaxLevel(p.state)) {
        most = (long)((double)(getTotalXPRequiredForMax(p.state) - XP(p.state)) / charisma) + 1;
    } else {
        long left = getExpectedThreshold(p.state) - ONGOING(p.state), next = getThresholdForCurrentYear(p.state) - 3;
        if (granting && isEmpty(CHOSEN(p.state))) next = -2;
        most = (long)((double)(left + next) / charisma);
    }
    if (p.count) __atomic_fetch_sub(p.count + 1, 1, __ATOMIC_ACQ_REL);     // the player's list still owns the state
    if (result > most) result = most;
    return result > amount ? result : amount;
}
// Replaces the shouldMultiplyCharisma calls that follow the reading of an amount of friendship experience.
USED Result gain(void *manager, const char *info, const char *reward, long amount, int granting) {
    Result r;
    r.applies = shouldMultiplyCharisma(manager, info, reward) & 1;
    r.amount = scaled(info + 0x20, amount, r.applies ? getCharismaMult(manager) : 1, granting);
    return r;
}
// CompanionXPRewardVC: before the "+N" label is made from the amount.
USED void announce(char *vc, const char *reward) {
    AT(vc, 0x138, long) = gain(AT(getLocal("friendship"), 0x8f8, void *), **(char ***)(vc + 0x2d0), reward, AT(vc, 0x138, long), 0).amount;
}
// Replaces getBaseXpRewardForCompanion for the progress bars of study sessions.
USED long studyXp(const void *study, const char *id) { return scaled(id, getBaseXp(study, id), 1, 0); }

#ifdef __x86_64__
#define GAIN(name, reg, granting) ".globl " name "\n" name ": subq $8,%rsp\nmovq %" reg ",%rcx\nmovl $" granting ",%r8d\ncall gain\nmovq %rdx,%" reg "\naddq $8,%rsp\nret\n"
__asm__(".section .text.a,\"ax\"\n" GAIN("grantStub", "r13", "1") GAIN("socialStub", "r15", "0") GAIN("dateStub", "r13", "0") GAIN("dateViewStub", "r12", "0")
        ".globl labelStub\nlabelStub: pushq %rdi\npushq %rsi\npushq %rdx\nmovq %rbx,%rdi\nmovq -0x50(%rbp),%rsi\ncall announce\npopq %rdx\npopq %rsi\npopq %rdi\njmp toString\n.text\n");
#else
#define GAIN(name, reg, granting) ".globl " name "\n" name ": stp x29,x30,[sp,#-16]!\nmov x3," reg "\nmov w4,#" granting "\nbl gain\nmov " reg ",x1\nldp x29,x30,[sp],#16\nret\n"
__asm__(".section .text.a,\"ax\"\n" GAIN("grantStub", "x26", "1") GAIN("socialStub", "x22", "0") GAIN("dateViewStub", "x26", "0")
        ".globl dateStub\n.set dateStub,socialStub\n"
        ".globl labelStub\nlabelStub: stp x29,x30,[sp,#-48]!\nstp x8,x0,[sp,#16]\nstr x1,[sp,#32]\nmov x0,x19\nldr x1,[sp,#56]\nbl announce\nldr x1,[sp,#32]\nldp x8,x0,[sp,#16]\nldp x29,x30,[sp],#48\nb toString\n.text\n");
// getUnlockedCompanionState returns through x8
__asm__(".section .text.b,\"ax\"\n.globl getState\ngetState: mov x8,x0\nmov x0,x1\nmov x1,x2\nb gameGetState\n.text\n");
#endif
