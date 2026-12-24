// Timer toffees that are never used up, topped up to a minimum when a toffee screen opens.
// Replaces duDebugDrawNavMeshPortals, an unused debug routine.
typedef struct { _Alignas(8) char b[0x58]; } InventoryResult;   // Bpc::inventoryResult_t, returned through a hidden pointer
typedef unsigned char Str[24];                                  // libc++ std::string
#define H __attribute__((visibility("hidden")))
extern H InventoryResult removeInventory(void *player, const Str *type, const Str *id, long count, int flag);
extern H long inventoryCount(const void *player, const Str *type, const Str *id);
extern H long inventoryCountById(const void *player, const Str *id);
extern H void addInventory(void *player, const Str *type, const Str *id, long count, int bought, float price);
extern H void *getLocalPlayer(const char *caller);
extern H void updateTutorialProgress(const Str *a, const Str *b);
extern H const void *getRegularSkipPrice(const void *expedition);
extern H const Str *const TYPE;                                 // HPPlayer::INV_TYPE_BOOSTER_TIMERTOFFEE
extern H const Str *const BASIC, *const PREMIUM, *const ADD;    // TimerSkipVC::BASIC_TIME_SKIP, PREMIUM_TIME_SKIP, HPConstants::booster_timerAdd

// Last four bytes of the compiled code. The patch overwrites them with the minimum chosen in Morphe.
extern H const volatile int MINIMUM;
__asm__(".section .text.z,\"ax\"\n.balign 4\n.globl MINIMUM\n.hidden MINIMUM\nMINIMUM: .long 0x55aa55aa\n.text\n");

static int same(const Str *a, const Str *b) {
    const unsigned char *s[2]; unsigned long n[2]; const Str *v[2] = {a, b};
    for (int i = 0; i < 2; i++) {
        const unsigned char *p = *v[i];
        if (p[0] & 1) { n[i] = *(const unsigned long *)(p + 8); s[i] = *(const unsigned char *const *)(p + 16); }
        else { n[i] = p[0] >> 1; s[i] = p + 1; }
    }
    if (n[0] != n[1]) return 0;
    for (unsigned long i = 0; i < n[0]; i++) if (s[0][i] != s[1][i]) return 0;
    return 1;
}

// Replaces the Player::removeInventory call of HPPlayer::removeInventory. Removing zero reports a success.
__attribute__((used, section(".text.a"))) InventoryResult spend(void *player, const Str *type, const Str *id, long count, int flag) {
    if (same(type, TYPE) && inventoryCount(player, type, id) >= count) count = 0;
    return removeInventory(player, type, id, count, flag);
}

static __attribute__((noinline)) void give(void) {
    void *player = getLocalPlayer("toffees");
    if (!player) return;
    const Str *ids[3] = {BASIC, PREMIUM, ADD};
    for (int i = 0; i < 3; i++) {
        long missing = MINIMUM - inventoryCount(player, TYPE, ids[i]);
        if (missing > 0) addInventory(player, TYPE, ids[i], missing, 0, 0.0f);
    }
}

// Each one replaces a call made while a toffee screen loads, before the screen reads the stock.
__attribute__((used)) void openSkip(const Str *a, const Str *b) { give(); updateTutorialProgress(a, b); }
__attribute__((used)) const void *openExpedition(const void *e) { give(); return getRegularSkipPrice(e); }
__attribute__((used)) long openAddTime(const void *player, const Str *id) { give(); return inventoryCountById(player, id); }
