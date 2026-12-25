// Gives the best answer of a question the game's own green background, as soon as the answers are shown.
// Placed inside dtNavMeshDataSwapEndian, which nothing refers to.
#define H __attribute__((visibility("hidden")))
#define ENTRY(name) __asm__(".section .text.a,\"ax\"\n.balign 4\n" name)
typedef unsigned long size;
typedef struct { size cap, len; const char *text; } Str;                  // libc++ string, long form
typedef struct { void **vt; } Node;
#define V(o, slot, type) ((type)((*(void ***)(o))[(slot) / 8]))
#define AT(p, off, type) (*(type *)((char *)(p) + (off)))
#ifdef __x86_64__                                                         // the friendship screen is 0x10 bytes longer there
#define PROGRESS 0xbc0
#define CHOICES 0xbd8
#else
#define PROGRESS 0xbb0
#define CHOICES 0xbc8
#endif
extern H void apply(void *node, const void *map, int flag);               // AugmentedNode::apply
extern H Node *getSprite(void *node, const void *name, void *parent);     // AugmentedNode::getChild<Sprite*>
extern H int isLocked(const void *choice);                                // EncounterChoiceInfo::isLocked
extern H char *player(const char *caller);                                // HPPlayer::getLocal
extern H int levelFor(const void *levels, const void *attribute);         // AttributeLevels::levelForAttribute
extern H int recommendedFor(void *progress, const void *attribute);       // EncounterProgress::recommendedLevelForAttribute
extern H const float *encounterGlobals(void);

static __attribute__((noinline)) Node *sprite(void *cell, const char *eightLetters) {
    struct { char size, text[23]; } name;
    name.size = 8 * 2;
    for (int i = 0; i < 9; i++) name.text[i] = eightLetters[i];
    return getSprite(cell, &name, 0);
}

static __attribute__((noinline)) void turnGreen(void *cell) {
    Node *result = sprite(cell, "bgResult"), *active = sprite(cell, "bgActive");
    if (!result || !active) return;
    static const char image[] = "hp_button_choice_green.png";
    Str name;
    name.cap = sizeof image + 5 | 1; name.len = sizeof image - 1;
    __asm__("" : "=r"(name.text) : "0"(image));                           // keeps the address relative to the code
    struct { volatile size word[6]; } noCallback;                         // an empty std::function
    for (int i = 0; i < 6; i++) noCallback.word[i] = 0;
    V(result, 0x658, void (*)(void *, void *, void *, int, int))(result, &name, &noCallback, 5, 0);   // Sprite::loadImage
    V(result, 0x158, void (*)(void *, int))(result, 1);                   // setVisible
    V(active, 0x158, void (*)(void *, int))(active, 0);                   // it is drawn over bgResult
}

// Same sum as SocialEncounterProgress::getChoiceResults, which cannot be called: it also adds the points.
static __attribute__((noinline)) float score(void *progress, void *choice) {
    float bonus = V(progress, 0x80, float (*)(void *, void *, void *))(progress, choice, AT(progress, 0x100, void *));
    int level = levelFor(AT(player(""), 0x880, void *), (char *)choice + 0x48);
    level -= recommendedFor(progress, (char *)choice + 0x48);
    return (float)level * *encounterGlobals() + bonus;
}

// QuizVC: the right answer is the first one of the question; m_displayOrder says where it is shown.
H __attribute__((used)) void quizCell(void *cell, const void *map, int flag, char *vc, size shown) {
    apply(cell, map, flag);
    size *order = AT(vc, 0x490, size *);
    if (shown < (size)(AT(vc, 0x498, size *) - order) && order[shown] == 0) turnGreen(cell);
}

// SocialEncounterView: the choice of the friend is already made, so the points of each answer are known.
H __attribute__((used)) void friendCell(void *cell, const void *map, int flag, char *view, void *choice) {
    apply(cell, map, flag);
    void *progress = AT(view, PROGRESS, void *);
    if (!progress || !AT(progress, 0x100, void *) || isLocked(choice) & 1) return;
    float mine = score(progress, choice);
    for (void **c = AT(view, CHOICES, void **); c != AT(view, CHOICES + 8, void **); c++)
        if (!(isLocked(*c) & 1) && score(progress, *c) > mine) return;
    turnGreen(cell);
}
#ifdef __x86_64__
ENTRY(".globl quizEntry\nquizEntry: movq %r12,%rcx\nmovq %r15,%r8\njmp quizCell\n"
      ".globl friendEntry\nfriendEntry: movq -0x268(%rbp),%rcx\nmovq -0x270(%rbp),%r8\njmp friendCell\n.text\n");
#else
ENTRY(".globl quizEntry\nquizEntry: mov x3,x21\nmov x4,x20\nb quizCell\n"
      ".globl friendEntry\nfriendEntry: mov x3,x20\nmov x4,x28\nb friendCell\n.text\n");
#endif
