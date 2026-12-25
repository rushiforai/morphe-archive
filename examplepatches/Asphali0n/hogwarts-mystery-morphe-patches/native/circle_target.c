// Focus circle: a target that reaches much further out, drawn and graded alike.
// Placed inside btConeTwistConstraint::calcAngleInfo, which nothing refers to.
#define H __attribute__((visibility("hidden")))
#define USED H __attribute__((used))
#define INNER 43.75f                                                       // inner dotted circle, where the game's image has it
#define OUTER 100.0f                                                       // outer dotted circle; it was 56.5. The moving line spans 20 to 110
#define MARGIN 5.0f                                                        // the line still touches the outer circle
#define LIT 0x90
#define DIM 0x38
typedef struct { void **vt; } Node;
typedef struct { float x, y; } Vec2;
typedef struct { char pad0[0x18]; float min, max; char byAnswer, bonus, inTheZone, pad1[0x88 - 0x23]; float points; } Grade;
typedef struct { char pad[0x18]; Grade **begin, **end; } GradeSet;
#define V(o, slot, type) ((type)((o)->vt[(slot) / 8]))
#define AT(p, off, type) (*(type *)((char *)(p) + (off)))
#ifdef __x86_64__
#define NAMES 0x338                                                        // AugmentedNode inside View
#else
#define NAMES 0x328
#endif
extern H const Grade *getGradeForAmount(const GradeSet *set, float amount);
extern H void createCircle(Node **out, const void *size, const float *color, float radius, float width);   // CircleNode::create
extern H Vec2 center(void);                                                // ScreenUtils::safeAreaCenterInPoints
extern H Node *createDrawNode(float lineWidth);
extern H void drawSegment(Node *node, const Vec2 *from, const Vec2 *to, float halfWidth, const float *color);
extern H void setTag(Node *node, int tag);
extern H Node *getChildByTag(Node *node, int tag);
extern H Node *getSprite(void *names, const void *name, void *parent);     // AugmentedNode::getChild<Sprite*>
enum { GREEN = 0x5a01, RED };

// The grade of the zone where a tap succeeds; the game marks it "inTheZone". from: the smallest radius that succeeds.
static const Grade *zone(const GradeSet *set, float *from) {
    const Grade *best = 0;
    if (set) for (Grade **g = set->begin; g != set->end; g++) if ((*g)->inTheZone) {
        if (!best || (*g)->min < *from) *from = (*g)->min;
        if (!best || (*g)->points > best->points) best = *g;
    }
    return best;
}
static void light(char *vc, int tag, int opacity) {
    Node *view = AT(vc, 0x30, Node *), *band = view ? getChildByTag(view, tag) : 0;
    if (band) V(band, 0x420, void (*)(void *, int))(band, opacity);
}
static __attribute__((noinline)) const Grade *grade(const GradeSet *set, float radius, int *succeeds) {
    float from = 0;
    const Grade *best = zone(set, &from);
    if ((*succeeds = best && radius >= from && radius <= OUTER + MARGIN)) return best;
    return getGradeForAmount(set, radius);
}
// Replace getGradeForAmount in FocusVC: elsewhere, while the line moves, and when the player taps.
USED const Grade *plainGrade(const GradeSet *set, float radius) { int s; return grade(set, radius, &s); }
USED const Grade *movingGrade(const GradeSet *set, float radius, char *vc) {
    int s; const Grade *g = grade(set, radius, &s);
    light(vc, GREEN, s ? LIT : DIM);
    return g;
}
USED const Grade *tapGrade(const GradeSet *set, float radius, char *vc) {
    int s; const Grade *g = grade(set, radius, &s);
    light(vc, GREEN, s ? LIT : 0); light(vc, RED, s ? 0 : LIT);
    return g;
}

static void place(Node *view, Node *node) {
    Vec2 at = center();
    V(view, 0x1c8, void (*)(void *, void *))(view, node);                  // addChild
    V(node, 0x90, void (*)(void *, const Vec2 *))(node, &at);              // setPosition
}
static __attribute__((noinline)) void band(Node *view, const void *size, const float *color, int tag, int opacity) {
    Node *node = 0;
    createCircle(&node, size, color, (INNER + OUTER) / 2, OUTER - INNER);
    if (!node) return;
    place(view, node);
    setTag(node, tag);
    V(node, 0x420, void (*)(void *, int))(node, opacity);
    V(node, 0, void (*)(void *))(node);                                    // release; the view keeps it
}
static __attribute__((noinline)) void dottedCircle(Node *lines, float radius, int dashes, float cos, float sin) {   // of half a period
    static const float white[4] = { 1, 1, 1, 0.8f };
    Vec2 a = { radius, 0 }, b;
    for (int i = 0; i < 2 * dashes; i++, a = b) {
        b.x = a.x * cos - a.y * sin; b.y = a.x * sin + a.y * cos;
        if (!(i & 1)) drawSegment(lines, &a, &b, 1.0f, white);
    }
}
static __attribute__((noinline)) void hide(char *view, const char *text, int length) {
    struct { char size, text[23]; } name;
    name.size = length * 2;
    for (int i = 0; i <= length; i++) name.text[i] = text[i];
    Node *sprite = getSprite(view + NAMES, &name, 0);
    if (sprite) V(sprite, 0x420, void (*)(void *, int))(sprite, 0);
}
USED void drawTarget(char *vc, const void *size) {
    Node *view = AT(vc, 0x30, Node *), *lines;
    float from;
    if (!view || !zone(AT(vc, 0x1a8, GradeSet *), &from)) return;
    static const float green[4] = { 0.2f, 0.85f, 0.3f, 1 }, red[4] = { 0.9f, 0.15f, 0.1f, 1 };
    hide((char *)view, "circleGoal", 10);                                  // the game's image holds both circles, so it cannot be widened
    hide((char *)view, "circleGoalGreen", 15);
    hide((char *)view, "circleGoalRed", 13);
    hide((char *)view, "circleBg", 8);
    band(view, size, green, GREEN, DIM);
    band(view, size, red, RED, 0);
    if (!(lines = createDrawNode(2.0f))) return;
    dottedCircle(lines, INNER, 17, 0.98297310f, 0.18374952f);              // cos and sin of pi / 17
    dottedCircle(lines, OUTER, 39, 0.99675730f, 0.08046657f);              // cos and sin of pi / 39
    place(view, lines);
}
// lineEntry replaces the CircleNode::create call that makes the moving line: draws the target, then makes the line.
#ifdef __x86_64__
__asm__(".section .text.a,\"ax\"\n.globl lineEntry\nlineEntry: pushq %rdi\npushq %rsi\npushq %rdx\nsubq $16,%rsp\nmovss %xmm0,(%rsp)\nmovss %xmm1,4(%rsp)\n"
        "movq %rbx,%rdi\ncall drawTarget\nmovss (%rsp),%xmm0\nmovss 4(%rsp),%xmm1\naddq $16,%rsp\npopq %rdx\npopq %rsi\npopq %rdi\njmp createCircle\n"
        ".globl movingEntry\nmovingEntry: movq %rbx,%rsi\njmp movingGrade\n.globl tapEntry\ntapEntry: movq %rbx,%rsi\njmp tapGrade\n"
        ".balign 4\n.globl SECONDS\nSECONDS: .float 8.0\n.text\n");
#else
__asm__(".section .text.a,\"ax\"\n.globl lineEntry\nlineEntry: stp x29,x30,[sp,#-48]!\nstp x8,x0,[sp,#16]\nstr x1,[sp,#32]\nstp s0,s1,[sp,#40]\n"
        "mov x1,x0\nmov x0,x19\nbl drawTarget\nldp s0,s1,[sp,#40]\nldr x1,[sp,#32]\nldp x8,x0,[sp,#16]\nldp x29,x30,[sp],#48\nb gameCreate\n"
        ".globl createCircle\ncreateCircle: mov x8,x0\nmov x0,x1\nmov x1,x2\nb gameCreate\n"
        ".globl movingEntry\nmovingEntry: mov x1,x19\nb movingGrade\n.globl tapEntry\ntapEntry: mov x1,x19\nb tapGrade\n.text\n");
#endif
