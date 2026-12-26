// Multiplies the friendship and romance experience a character receives, where it is granted and on the screens that announce it.
// Placed inside btGjkEpaSolver2::SignedDistance (sphere version), which nothing refers to.
#define H __attribute__((visibility("hidden")))
#define USED H __attribute__((used))
#define AT(p, off, type) (*(type *)((char *)(p) + (off)))
typedef struct { char *state; long *count; } StatePtr;                     // std::shared_ptr<CompanionState>
typedef struct { long applies, amount; } Result;
// CompanionState. Each number is stored as value, value ^ key, key.
#define XP(s) AT(s, 0x20, long)
#define LEVEL(s) AT(s, 0x38, long)
#define ROMANCE_XP(s) AT(s, 0x70, long)
#define ROMANCE_LEVEL(s) AT(s, 0x88, int)
#define ONGOING(s) AT(s, 0xa0, long)                                       // friendship progress towards the next reward, once at the maximum level
#define CHOSEN(s) ((char *)(s) + 0x120)                                    // the reward the player picked for it
#define ROMANCE_CHOSEN(s) ((char *)(s) + 0x190)
#define REQUIRED(level) AT(level, 0x20, long)                              // RomanceLevel: total experience that completes it
extern H char *getLocal(const char *caller);                               // HPPlayer
extern H void getState(StatePtr *out, const void *states, const void *id); // CompanionStates::getUnlockedCompanionState
extern H void getAnyState(StatePtr *out, const void *states, const void *id); // getLockedOrUnlockedCompanionState: a date can come before friendship
extern H int shouldMultiplyCharisma(void *manager, const char *info, const char *reward);
extern H float getCharismaMult(void *manager);
extern H long getMaxLevel(const char *state), getTotalXPRequiredForMax(const char *state), getExpectedThreshold(const char *state);
extern H int getThresholdForCurrentYear(const char *state);
extern H int getMaxRomanceLevelIndex(const char *state), canEarnRomXp(const char *state, int level), getRomOngoingRewardXpSize(const char *state);
extern H const char *getRomanceLevelForIndex(const char *state, int level);
extern H int isEmpty(const char *reward);
extern H long getBaseXp(const void *study, const void *id);                // IdleStudyState::getBaseXpRewardForCompanion
extern H void romancePopup(void *vc, const void *id, int xp, const void *text, int charisma); // RomanceXPRewardVC::RomanceXPRewardVC

// Last eight bytes of the compiled code. The patch overwrites them with the multipliers chosen in Morphe: friendship, romance.
extern H const volatile int MULTIPLIERS[2];
__asm__(".section .text.z,\"ax\"\n.balign 4\n.globl MULTIPLIERS\n.hidden MULTIPLIERS\nMULTIPLIERS: .long 10, 10\n.text\n");

enum { GRANTING = 1, ROMANCE = 2 };

// The most a gain may give. After the maximum level it crosses one threshold at most: the game's screens loop over every one, and
// friendship gives one reward per gain. granting: without a picked reward, a threshold crossed only because of the patch would give
// nothing, so the gain stops just before it. charisma: what the game multiplies the result by.
static long afterMaximum(long left, long next, const char *chosen, float charisma, int kind) {
    return (long)((double)(left + ((kind & GRANTING) && isEmpty(chosen) ? -2 : next - 3)) / charisma);
}
static long friendshipRoom(const char *s, float charisma, int kind) {
    if (LEVEL(s) < getMaxLevel(s)) return (long)((double)(getTotalXPRequiredForMax(s) - XP(s)) / charisma) + 1;
    return afterMaximum(getExpectedThreshold(s) - ONGOING(s), getThresholdForCurrentYear(s), CHOSEN(s), charisma, kind);
}
// ahead: experience of the same screen that is granted before this one. Romance levels can be locked by the story: the game drops
// what goes past a locked one, so the gain stops there.
static long romanceRoom(const char *s, long ahead, float charisma, int kind) {
    int level = ROMANCE_LEVEL(s), max = getMaxRomanceLevelIndex(s);
    long total = ROMANCE_XP(s) + ahead, goal = 0;
    if (level >= max && max > 0) goal = REQUIRED(getRomanceLevelForIndex(s, max - 1));
    while (level < max && canEarnRomXp(s, level) & 1) goal = REQUIRED(getRomanceLevelForIndex(s, level++));
    if (level < max || total < goal) return (long)((double)(goal - total) / charisma) + 1;
    if (!(canEarnRomXp(s, max) & 1)) return 0;
    long size = getRomOngoingRewardXpSize(s);
    return size <= 0 ? 0 : afterMaximum(size - (total - goal) % size, size, ROMANCE_CHOSEN(s), charisma, kind);
}
// Never smaller than the original amount.
static long scaled(const char *id, long amount, long ahead, float charisma, int kind) {
    int multiplier = MULTIPLIERS[kind >> 1];
    if (amount <= 0 || multiplier <= 1) return amount;
    StatePtr p = { 0, 0 };
    void *states = AT(getLocal("companion"), 0x888, void *);
    if (kind & ROMANCE) getAnyState(&p, states, id); else getState(&p, states, id);
    if (!p.state) return amount;
    long result = (amount > 0x7fffffff ? 0x7fffffff : amount) * multiplier;
    long most = kind & ROMANCE ? romanceRoom(p.state, ahead, charisma, kind) : friendshipRoom(p.state, charisma, kind);
    if (p.count) __atomic_fetch_sub(p.count + 1, 1, __ATOMIC_ACQ_REL);     // the player's list still owns the state
    if (result > most) result = most;
    return result > amount ? result : amount;
}
// Replaces the shouldMultiplyCharisma calls that follow the reading of one amount of experience.
USED Result gain(void *manager, const char *info, const char *reward, long amount, int kind) {
    Result r;
    r.applies = shouldMultiplyCharisma(manager, info, reward) & 1;
    r.amount = scaled(info + 0x20, amount, 0, r.applies ? getCharismaMult(manager) : 1, kind);
    return r;
}
// The same for a date: xp is friendship, romance, romance bonus. The game grants the bonus separately, after the rest.
USED long date(void *manager, const char *info, const char *reward, long *xp) {
    Result r = gain(manager, info, reward, xp[0], 0);
    float charisma = r.applies ? getCharismaMult(manager) : 1;
    xp[0] = r.amount;
    xp[1] = scaled(info + 0x20, xp[1], 0, charisma, ROMANCE);
    xp[2] = scaled(info + 0x20, xp[2], (long)((float)xp[1] * charisma), charisma, ROMANCE);
    return r.applies;
}
// CompanionXPRewardVC: before the "+N" label is made from the amount.
USED void announce(char *vc, const char *reward) {
    AT(vc, 0x138, long) = gain(AT(getLocal("companion"), 0x8f8, void *), **(char ***)(vc + 0x2d0), reward, AT(vc, 0x138, long), 0).amount;
}
// Replaces the constructor of the romance popup, which applies the charisma bonus itself.
USED void popup(void *vc, const char *id, int xp, const void *text, int charisma) {
    romancePopup(vc, id, (int)scaled(id, xp, 0, charisma & 1 ? getCharismaMult(AT(getLocal("companion"), 0x8f8, void *)) : 1, ROMANCE), text, charisma);
}
// Replaces getBaseXpRewardForCompanion for the progress bars of study sessions.
USED long studyXp(const void *study, const char *id) { return scaled(id, getBaseXp(study, id), 0, 1, 0); }

// dateViewStub: the bonus has its own label, which the game reads elsewhere, so what the patch adds to it goes to the romance label.
#ifdef __x86_64__
#define GAIN(name, reg, kind) ".globl " name "\n" name ": subq $8,%rsp\nmovq %" reg ",%rcx\nmovl $" kind ",%r8d\ncall gain\nmovq %rdx,%" reg "\naddq $8,%rsp\nret\n"
__asm__(".section .text.a,\"ax\"\n" GAIN("grantStub", "r13", "1") GAIN("romanceStub", "r15", "3") GAIN("socialStub", "r15", "0") GAIN("dateStub", "r13", "0")
        ".globl dateViewStub\ndateViewStub: pushq %r13\npushq %r12\npushq %rbx\nmovq %rsp,%rcx\ncall date\npopq %rbx\npopq %r12\npopq %rcx\naddq %rcx,%r12\nsubq %r13,%r12\nret\n"
        ".globl dateBarStub\ndateBarStub: pushq %r13\npushq %r12\npushq $0\nmovq %rsp,%rcx\ncall date\npopq %rcx\npopq %r12\npopq %r13\nret\n"
        ".globl labelStub\nlabelStub: pushq %rdi\npushq %rsi\npushq %rdx\nmovq %rbx,%rdi\nmovq -0x50(%rbp),%rsi\ncall announce\npopq %rdx\npopq %rsi\npopq %rdi\njmp toString\n.text\n");
#else
#define GAIN(name, reg, kind) ".globl " name "\n" name ": stp x29,x30,[sp,#-16]!\nmov x3," reg "\nmov w4,#" kind "\nbl gain\nmov " reg ",x1\nldp x29,x30,[sp],#16\nret\n"
__asm__(".section .text.a,\"ax\"\n" GAIN("grantStub", "x26", "1") GAIN("romanceStub", "x20", "3") GAIN("socialStub", "x22", "0")
        ".globl dateStub\n.set dateStub,socialStub\n"
        ".globl dateViewStub\ndateViewStub: stp x29,x30,[sp,#-48]!\nstp x26,x20,[sp,#16]\nstr x27,[sp,#32]\nadd x3,sp,#16\nbl date\nldp x26,x20,[sp,#16]\nldr x1,[sp,#32]\nadd x20,x20,x1\nsub x20,x20,x27\nldp x29,x30,[sp],#48\nret\n"
        ".globl dateBarStub\ndateBarStub: stp x29,x30,[sp,#-48]!\nstp xzr,x24,[sp,#16]\nstr x25,[sp,#32]\nadd x3,sp,#16\nbl date\nldp x24,x25,[sp,#24]\nldp x29,x30,[sp],#48\nret\n"
        ".globl labelStub\nlabelStub: stp x29,x30,[sp,#-48]!\nstp x8,x0,[sp,#16]\nstr x1,[sp,#32]\nmov x0,x19\nldr x1,[sp,#56]\nbl announce\nldr x1,[sp,#32]\nldp x8,x0,[sp,#16]\nldp x29,x30,[sp],#48\nb toString\n.text\n");
// The two state getters return through x8
__asm__(".section .text.b,\"ax\"\n.globl getState\ngetState: mov x8,x0\nmov x0,x1\nmov x1,x2\nb gameGetState\n.globl getAnyState\ngetAnyState: mov x8,x0\nmov x0,x1\nmov x1,x2\nb gameGetAnyState\n.text\n");
#endif
