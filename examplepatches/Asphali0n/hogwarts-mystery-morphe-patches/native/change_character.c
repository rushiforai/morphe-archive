// Runs once the player's character has loaded: changes its gender, says why a change of house is waiting, and can copy the
// recorded Animagus choices. Replaces FT_Bitmap_Embolden, a FreeType function nothing refers to.
typedef struct { _Alignas(16) char b[0x100]; } Customization;   // larger than Bpc::AvatarCustomization (0xd8)
typedef struct { _Alignas(16) char b[0x100]; } ModalConfig;     // larger than Bpc::HPGenericModalConfig (0x88)
typedef unsigned char Str[24];                                  // libc++ std::string
typedef struct { unsigned long cap, size; const char *data; } LongStr;           // its long form
typedef struct Node { struct Node *left, *right, *parent; long black; Str key; } Node;   // std::map node, then the value
typedef struct { Node *begin, *root; unsigned long size; } Map;
#define H __attribute__((visibility("hidden")))
#define AT(p, o, T) (*(T *)((char *)(p) + (o)))
extern H void setQuidditchCustoms(void *avatar, const void *id);
extern H void setActor(void *avatar, const void *actor);
extern H Customization randomCustomization(int female, int style, long tag, const void *name);
extern H void setCustomization(void *avatar, const Customization *c);
extern H void destroyCustomization(Customization *c);
extern H void ***const ACTORS;                                  // Bpc::HPActorInfoFactory, already in use at this point
extern H char *getLocalPlayer(const char *caller);
extern H int waiting(const char *player);                       // change_house.c
extern H void copyToClipboard(const void *text);
extern H void makeModal(ModalConfig *c, const void *id, const void *title, const void *text, const void *argument);
extern H void destroyModal(ModalConfig *c);
extern H void queueModal(void *greetings, const void *id);
extern H void *operatorNew(unsigned long size);
extern H void operatorDelete(void *p);

// Last eight bytes of the compiled code. The patch overwrites them.
extern H const volatile int GENDER, COPY;                       // 1 female, 0 male, -1 no change; 1 copy the choices
__asm__(".section .text.z,\"ax\"\n.balign 4\n.globl GENDER\n.hidden GENDER\nGENDER: .long 0x55aa55aa\n.globl COPY\n.hidden COPY\nCOPY: .long 0x55aa55aa\n.text\n");

static const Str IDS[2] = {"\x24" "c_avatar_male_base", "\x28" "c_avatar_female_base"};   // same ids as AvatarGenderPickerVC

static __attribute__((noinline)) void changeGender(void **avatar) {
    const char *actor = *avatar;                                // null until a new player has chosen
    int female = GENDER;
    if (female < 0 || !actor || actor[0x38] == female) return;
    void **factory = (void **)ACTORS;
    const char *target = ((const void *(*)(void *, const void *))(*(void ***)factory)[7])(factory, IDS[female]);
    if (!target || target[0x38] != female) return;
    // What AvatarGenderPickerVC does: the actor, then a starter look for it.
    Str name = {0};
    setActor(avatar, target);
    Customization c = randomCustomization(female, 1, 0, name);
    setCustomization(avatar, &c);
    destroyCustomization(&c);
}

// A message in the game's own window. An unknown text key is shown as it is, and "%1%" is replaced by the argument.
static __attribute__((noinline)) void notice(char *player, const void *id, const char *text, const char *end) {
    static const Str TITLE = "\x14" "Personnage", ARGUMENT = "\x06" "%1%";
    LongStr message = { 0x1001, end - text, text };
    ModalConfig c;
    void *greetings = AT(player, 0x8c0, void *);
    if (!greetings) return;
    makeModal(&c, id, TITLE, ARGUMENT, &message);
    queueModal(greetings, id);
    destroyModal(&c);
}

static const char *chars(const unsigned char *p, unsigned long *n) {
    if (p[0] & 1) { *n = ((const LongStr *)p)->size; return ((const LongStr *)p)->data; }
    *n = p[0] >> 1;
    return (const char *)p + 1;
}
static const Node *next(const Node *n) {
    if (n->right) { for (n = n->right; n->left; ) n = n->left; return n; }
    while (n->parent->left != n) n = n->parent;
    return n->parent;
}
static __attribute__((noinline)) int mentionsAnimagus(const char *s, unsigned long n) {
    for (unsigned long i = 0; i + 5 <= n; i++) if ((s[i] | 32) == 'n' && (s[i + 1] | 32) == 'i' && (s[i + 2] | 32) == 'm' && (s[i + 3] | 32) == 'a' && (s[i + 4] | 32) == 'g') return 1;
    return 0;
}
enum { ROOM = 0x18000 };
static __attribute__((noinline)) char *add(char *out, const char *end, const unsigned char *s, char last) {
    unsigned long n;
    const char *p = chars(s, &n);
    if (out + n + 2 > end) return out;
    while (n--) *out++ = *p++;
    *out++ = last;
    return out;
}
// One line for each recorded choice (PredicateDataCache of the player: map of groups, each a map of keys to a count).
static __attribute__((noinline)) char *list(char *out, const char *end, const char *cache, int all) {
    const Map *groups = (const Map *)(cache + 0x18);
    for (const Node *g = groups->begin; g != (const Node *)&groups->root; g = next(g)) {
        const Map *keys = (const Map *)(g + 1);
        for (const Node *k = keys->begin; k != (const Node *)&keys->root; k = next(k)) {
            unsigned long n;
            const char *s = chars(k->key, &n);
            if (*(const long *)(k + 1) > 0 && (all || mentionsAnimagus(s, n))) out = add(add(out, end, g->key, ':'), end, k->key, '\n');
        }
    }
    return out;
}
static __attribute__((noinline)) void copyChoices(char *player) {
    char *text = operatorNew(ROOM), *out = text;
    // Choices, then the counters of the story. Everything if none names the Animagus quest.
    for (int all = 0; all < 2 && out == text; all++) out = list(list(out, text + ROOM - 1, player + 0x650, all), text + ROOM - 1, player + 0x760, all);
    *out = 0;
    LongStr s = { ROOM | 1, out - text, text };
    copyToClipboard(&s);
    operatorDelete(text);
}

static const Str HOUSE_NOTICE = "\x18" "change_house", CHOICES_NOTICE = "\x20" "animagus_choices";
#define SAY(id, text) do { static const char T[] = text; notice(player, id, T, T + sizeof T - 1); } while (0)
// Replaces the setQuidditchCustoms call of HPAvatar::onPlayerLoaded.
__attribute__((used, section(".text.a"))) void loaded(void **avatar, const void *id) {
    changeGender(avatar);
    char *player = getLocalPlayer("character");
    if (player && AT(player, 0x838, void *) == avatar) {
        switch (waiting(player)) {
            case 1: SAY(HOUSE_NOTICE, "Changement de maison en attente : termine l'activité en cours, puis relance le jeu."); break;
            case 2: SAY(HOUSE_NOTICE, "Changement de maison en attente : une quête liée à ta maison est en cours."); break;
            case 3: SAY(HOUSE_NOTICE, "Changement de maison en attente : quitte la salle commune, puis relance le jeu."); break;
            case 4: SAY(HOUSE_NOTICE, "Changement de maison en attente : termine la quête de Quidditch en cours."); break;
        }
        if (COPY == 1) { copyChoices(player); SAY(CHOICES_NOTICE, "Choix d'Animagus copiés. Colle-les dans ta conversation."); }
    }
    setQuidditchCustoms(avatar, id);
}
