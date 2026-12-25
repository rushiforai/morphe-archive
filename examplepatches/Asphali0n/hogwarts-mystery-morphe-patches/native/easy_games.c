// Card pairs, sorting and flying targets made much easier. Placed inside dtObstacleAvoidanceDebugData::normalizeSamples,
// which nothing refers to.
#define H __attribute__((visibility("hidden")))
#define USED H __attribute__((used))
#define AT(p, off, type) (*(type *)((char *)(p) + (off)))
typedef struct { char pad0[0x18]; float min, max; char pad1[2], inTheZone, pad2[0x88 - 0x23]; float points; } Grade;
typedef struct { char pad[0x18]; Grade **begin, **end; } GradeSet;
extern H void setDuration(void *clock, float seconds, int flag);                          // ClockLabel
extern H void startClock(void *clock, long milliseconds, long other);                     // ClockLabel::start
extern H void *getClock(void *node, const void *name, void *parent);                      // AugmentedNode::getChild
extern H const Grade *getGradeForAmount(const GradeSet *set, float amount);
extern H int ballInGoal(void *ball);                                                      // DragFocusAnimatedModel::isOverlappingWithTarget
extern H int playerOnTarget(void *vc, void *target);                                      // DragFocusVC::isLinkOverlappingTarget

// MemoryMatchVC and SwipeSortVC: three times the time.
USED void cardsClock(void *clock, float seconds, int flag) { setDuration(clock, seconds * 3, flag); }
USED void sortingClock(void *clock, long milliseconds, long other) { startClock(clock, milliseconds * 3, other); }

// DragFocusVC: twice the time, for the clock on screen and for the one that ends the round.
USED void targetsClock(void *clock, float seconds, int flag) { setDuration(clock, seconds * 2, flag); }
USED void *targetsTimer(void *node, const void *name, void *parent, char *vc) {
    AT(vc, 0x220, float) *= 2;
    return getClock(node, name, parent);
}

// DragFocusTarget: a hit gets the best grade of those the game marks "inTheZone", whatever the size of the ring, which
// stays green.
USED const Grade *anyHitIsBest(const GradeSet *set, float amount) {
    const Grade *best = 0;
    for (Grade **g = set->begin; g != set->end; g++)
        if ((*g)->inTheZone && (!best || (*g)->points > best->points)) best = *g;
    return best ? best : getGradeForAmount(set, amount);
}

// Keeper: being in front of the goal before the ball arrives used to count as a miss. It now waits for the ball.
USED int keeperWaits(void *vc, void *target) {
    void *ball = AT(vc, 0x240, void *);
    return ball && ballInGoal(ball) & 1 && playerOnTarget(vc, target) & 1;
}
#ifdef __x86_64__
__asm__(".section .text.a,\"ax\"\n.globl timerEntry\ntimerEntry: movq %r15,%rcx\njmp targetsTimer\n.text\n");
#else
__asm__(".section .text.a,\"ax\"\n.globl timerEntry\ntimerEntry: mov x3,x21\nb targetsTimer\n.text\n");
#endif
