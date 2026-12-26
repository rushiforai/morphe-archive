// Moves the player to another house once, while the saved game is being loaded.
// Replaces the end of duDebugDrawTileCachePolyMesh, a debug routine nothing refers to (star_rewards.c uses its start).
typedef unsigned char Str[24];                                  // libc++ std::string
typedef struct { void **begin, **end, **cap; } Goals;           // std::vector<Goal const*>, returned through a hidden pointer
typedef struct Node { struct Node *left, *right, *parent; long black; } Node;   // std::map / std::set node
#define H __attribute__((visibility("hidden")))
#define AT(p, o, T) (*(T *)((char *)(p) + (o)))
extern H void pointsLoaded(void *points);                       // HousePointsManager::onPlayerLoaded, the call replaced
extern H void *getLocalPlayer(const char *caller);
extern H void clearTeamCompositions(void *quidditchManager);
extern H int hasHouse(const void *avatar);
extern H void *getHouse(int house);
extern H void setHouse(void *avatar, const void *house);
extern H void *goalManager(void);
extern H Goals getAllGoals(const void *manager);
extern H void *getGoal(const void *manager, const Str *id);
extern H void *getGoalChain(const void *goal);
extern H void *getCurrentQuidditchGoal(const void *progress);
extern H const Str *getPersistentStringValue(const void *cache, const Str *key);
extern H int evaluate(const void *predicate);
extern H Node *findString(const void *set, const Str *key);
extern H void insertString(void *set, const Str *key, const Str *value);
extern H void *operatorNew(unsigned long size);
extern H void operatorDelete(void *p);
extern H const Str *const OPPONENT_KEY;                         // persistent value set by the setOpponentHouse script

// Last four bytes of the compiled code. The patch overwrites them: 0 Gryffindor, 1 Ravenclaw, 2 Hufflepuff, 3 Slytherin,
// -1 no change.
extern H const volatile int HOUSE;
__asm__(".section .text.z,\"ax\"\n.balign 4\n.globl HOUSE\n.hidden HOUSE\nHOUSE: .long 0x55aa55aa\n.text\n");

enum { AVATAR = 0x838, PROGRESS = 0x2e0, REPLAY_PROGRESS = 0x2f0, PROJECTS = 0x408, SCENARIO = 0x9c0, VALUES = 0x650, QUIDDITCH = 0x998 };
enum { GOAL_ID = 0x10, GOAL_CONDITION = 0x1c0, HOUSE_ID = 8, HOUSE_COMMON_ROOM = 0x80, SCENARIO_LOCATION = 0x200 };

static const char *chars(const Str *s, unsigned long *n) {
    const unsigned char *p = *s;
    if (p[0] & 1) { *n = *(const unsigned long *)(p + 8); return *(const char *const *)(p + 16); }
    *n = p[0] >> 1;
    return (const char *)p + 1;
}

static __attribute__((noinline)) int same(const Str *a, const Str *b) {
    unsigned long n, m;
    const char *x = chars(a, &n), *y = chars(b, &m);
    if (n != m) return 0;
    while (n--) if (x[n] != y[n]) return 0;
    return 1;
}

// The condition of a quest is a Lua text. One that depends on the house names it ("house", "House").
static __attribute__((noinline)) int mentionsHouse(const void *goal) {
    unsigned long n;
    const char *s = chars(&AT(goal, GOAL_CONDITION, const Str), &n);
    for (unsigned long i = 0; i + 4 <= n; i++) if (s[i] == 'o' && s[i + 1] == 'u' && s[i + 2] == 's' && s[i + 3] == 'e') return 1;
    return 0;
}

static __attribute__((noinline)) int houseQuestRunning(const char *progress) {
    if (!progress) return 0;
    const Node *end = (const Node *)(progress + 0x18);
    for (const Node *n = AT(progress, 0x10, Node *); n != end; ) {
        const void *goal = AT(n, 0x20, void *);
        if (goal && mentionsHouse(goal)) return 1;
        if (n->right) for (n = n->right; n->left; ) n = n->left;
        else { while (n->parent->left != n) n = n->parent; n = n->parent; }
    }
    return 0;
}

static __attribute__((noinline)) int completed(const char *progress, const Str *id) {
    return findString(progress + 0x40, id) != (const Node *)(progress + 0x48);
}

// 1 when the quest exists for the old house only, 2 for the new house only, 0 otherwise.
static __attribute__((noinline)) int side(void *avatar, void *old, void *new, const void *goal) {
    if (!mentionsHouse(goal)) return 0;
    int before = evaluate((const char *)goal + GOAL_CONDITION) & 1;
    AT(avatar, 8, void *) = new;
    int after = evaluate((const char *)goal + GOAL_CONDITION) & 1;
    AT(avatar, 8, void *) = old;
    return before == after ? 0 : before ? 1 : 2;
}

// Was the step of the chain that holds this quest already done with the old house's version?
static __attribute__((noinline)) int doneByOldHouse(void *avatar, void *old, void *new, const char *progress, const void *manager, const void *goal) {
    const char *chain = getGoalChain(goal);
    if (!chain) return 0;
    for (char **step = AT(chain, 0x10, char **); step != AT(chain, 0x18, char **); step += 3) {
        const char *r;
        for (r = step[0]; r != step[1] && !same((const Str *)r, &AT(goal, GOAL_ID, const Str)); r += 0x20);
        if (r == step[1]) continue;
        for (r = step[0]; r != step[1]; r += 0x20) {
            if (!completed(progress, (const Str *)r)) continue;
            const void *other = getGoal(manager, (const Str *)r);
            if (other && side(avatar, old, new, other) == 1) return 1;
        }
    }
    return 0;
}

// The house to join, or null when there is nothing to change: option not used, character not sorted yet (the story does
// it), or already in that house.
static __attribute__((noinline)) void *target(const char *player) {
    void *avatar = HOUSE >= 0 && player ? AT(player, AVATAR, void *) : 0;
    if (!avatar || !AT(avatar, 8, void *) || !AT(player, PROGRESS, char *) || !(hasHouse(avatar) & 1)) return 0;
    void *new = getHouse(HOUSE);
    return new == AT(avatar, 8, void *) ? 0 : new;
}

// Anything that began with the old house is finished with it. The change is tried again at the next launch.
// 0: nothing to wait for, 1: activity, 2: quest that depends on the house, 3: common room, 4: Quidditch quest.
// Also called by change_character.c, which tells the player.
__attribute__((used, noinline)) H int waiting(const char *player) {
    const void *new = target(player);
    if (!new) return 0;
    const void *old = AT(AT(player, AVATAR, char *), 8, void *);
    const char *progress = AT(player, PROGRESS, char *), *projects = AT(player, PROJECTS, char *);
    if (projects && AT(projects, 0x10, long)) return 1;
    if (houseQuestRunning(progress) || houseQuestRunning(AT(player, REPLAY_PROGRESS, char *))) return 2;
    const char *state = AT(player, SCENARIO, char *), *scenario = state ? AT(state, 0x18, char *) : 0;
    if (scenario && same((const Str *)(scenario + SCENARIO_LOCATION), &AT(old, HOUSE_COMMON_ROOM, const Str))) return 3;
    if (getCurrentQuidditchGoal(progress) && same(getPersistentStringValue(player + VALUES, OPPONENT_KEY), &AT(new, HOUSE_ID, const Str))) return 4;
    return 0;
}

static __attribute__((noinline)) void change(void) {
    char *player = getLocalPlayer("house");
    void *new = target(player);
    if (!new || waiting(player)) return;
    void *avatar = AT(player, AVATAR, void *), *old = AT(avatar, 8, void *);
    char *progress = AT(player, PROGRESS, char *);

    // Steps already done with the old house's quest count as done for the new house's quest, or later quests that
    // require it would stay locked. Same bookkeeping as the game's unused cheatHandleHouseChange.
    const void *manager = goalManager();
    Goals all = getAllGoals(manager);
    void **last = all.begin;
    for (void **g = all.begin; g != all.end; g++) {
        const void *goal = *g;
        if (goal && mentionsHouse(goal) && !completed(progress, &AT(goal, GOAL_ID, const Str)) &&
            findString(progress + 0x28, &AT(goal, GOAL_ID, const Str)) == (const Node *)(progress + 0x30) &&
            side(avatar, old, new, goal) == 2 && doneByOldHouse(avatar, old, new, progress, manager, goal)) *last++ = (void *)goal;
    }
    for (void **g = all.begin; g != last; g++) {
        const Str *id = &AT(*g, GOAL_ID, const Str);
        insertString(progress + 0x40, id, id);
        void **n = operatorNew(24);                             // std::list<Goal const*>::push_back
        void **back = AT(progress, 0x58, void **);
        n[0] = back; n[1] = progress + 0x58; n[2] = *g;
        back[1] = n;
        AT(progress, 0x58, void **) = n;
        AT(progress, 0x68, long)++;
    }
    if (all.begin) operatorDelete(all.begin);
    setHouse(avatar, new);
    // The saved teams have the player in the old house's one. The game makes new ones when a match needs them.
    if (AT(player, QUIDDITCH, void *)) clearTeamCompositions(AT(player, QUIDDITCH, void *));
}

__attribute__((used, section(".text.a"))) void loaded(void *points) {
    change();
    pointsLoaded(points);
}
