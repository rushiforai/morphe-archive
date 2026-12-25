// Graded spell traces: a skip button that earns the best grade. Placed inside duDebugDrawTileCacheLayerRegions, an unused debug routine, after native/spell_skip.c.
#define H __attribute__((visibility("hidden")))
#define ENTRY __attribute__((used, section(".text.a")))
typedef struct { char pad0[0x18]; float min, max; char correctAnswer, bonus, inTheZone, pad1[0x88 - 0x23]; float points; char pad2[0xb0 - 0x8c], passed; } Grade;
typedef struct { char pad[0x18]; Grade **begin, **end; } GradeSet;
extern H const Grade *getFinalGrade(char *tracing);
extern H const void *gestureAt(const void *gestures, char *index, const char *a, const char *b, const char *c, int line);

#ifdef __x86_64__                                     // the tracing node is 0x30 bytes longer there
#define GRADES 0xbe8
#define SCORE(tracing) (*(float *)((tracing) + 0xc08))
#else
#define GRADES 0xbb8
#define SCORE(tracing) (*(float *)((tracing) + 0xbd8))
#endif

// Only if no range of the set contains 0. The game's own marks of a success come first (inTheZone or correctAnswer, then passed), then the points.
static int rank(const Grade *g) { return g->inTheZone | g->correctAnswer ? 2 : g->passed != 0; }
static const Grade *best(const GradeSet *set) {
    const Grade *b = 0;
    if (set) for (Grade **g = set->begin; g != set->end; g++)
        if (!b || rank(*g) > rank(b) || (rank(*g) == rank(b) && (*g)->points > b->points)) b = *g;
    return b;
}

// Replaces the first call of the skip button's handler: marks a graded trace as skipped.
ENTRY const void *skipping(const void *gestures, char *index, const char *a, const char *b, const char *c, int line) {
    char *vc = index - 0x160, *tracing = *(char **)(vc + 0x158);
    if (tracing && *(int *)(vc + 0x1c4) == 1) SCORE(tracing) = -1.0f;
    return gestureAt(gestures, index, a, b, c, line);
}

// Replaces getFinalGrade in GestureCheckVC::onGesturePassed. The score is the largest distance to the line, so a skipped
// trace gets the grade of a perfect one. A traced spell keeps the grade it earned.
ENTRY const Grade *finalGrade(char *tracing) {
    int skipped = SCORE(tracing) < 0;
    if (skipped) SCORE(tracing) = 0;                  // onProjectEnd may read the grade again
    const Grade *g = getFinalGrade(tracing);
    return g || !skipped ? g : best(*(GradeSet **)(tracing + GRADES));
}
