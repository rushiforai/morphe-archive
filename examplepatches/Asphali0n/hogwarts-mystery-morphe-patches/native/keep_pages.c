// Pages (notebook_page) can be spent at any balance and are never deducted.
// Replaces duDebugDrawTileCacheLayerAreas, an unused debug routine.
typedef struct { _Alignas(8) unsigned char b[24]; } Str;         // libc++ std::string
typedef struct { Str type, id; long extra; long left; float worth; unsigned char ok; long bought, earned; } Result;  // Bpc::inventoryResult_t
#define H __attribute__((visibility("hidden")))
extern H Result removeInventory(void *player, const Str *type, const Str *id, long count, int quiet);
extern H long inventoryCount(const void *player, const Str *type, const Str *id);
extern H const Str *getInventoryType(const Str *id);
extern H void updateProgress(const Str *message, const Str *id, long count, long unused);
extern H void copyString(Str *to, const Str *from);
extern H const Str *const PAGE, *const SPENT;                    // Bpc::NOTEBOOK_PAGE, Bpc::SPENT_INVENTORY_MESSAGE

static int isPage(const Str *s) {
    const Str *p = PAGE;
    unsigned long n = s->b[0] & 1 ? ((const unsigned long *)s)[1] : s->b[0] >> 1, m = p->b[0] & 1 ? ((const unsigned long *)p)[1] : p->b[0] >> 1;
    const unsigned char *a = s->b[0] & 1 ? ((unsigned char *const *)s)[2] : s->b + 1, *c = p->b[0] & 1 ? ((unsigned char *const *)p)[2] : p->b + 1;
    if (n != m || !n) return 0;
    while (n--) if (a[n] != c[n]) return 0;
    return 1;
}

// Replaces the removeInventory call of HPPlayer::spend.
__attribute__((used, section(".text.a"))) Result pay(void *player, const Str *type, const Str *id, long count, int quiet) {
    if (!isPage(id)) return removeInventory(player, type, id, count, quiet);
    Result r = {0};
    copyString(&r.type, type);
    copyString(&r.id, id);
    r.ok = 1;
    updateProgress(SPENT, id, count, 0);                         // the purchase still counts as pages spent
    return r;
}

// Replaces the removeInventory call that turns pages into notebooks in PageNotebookExchangeVC.
__attribute__((used, section(".text.b"))) Result exchange(void *player, const Str *id, long count) {
    return pay(player, getInventoryType(id), id, count, 0);
}

// Replaces the inventoryCount call of HPPlayer::canAfford.
__attribute__((used, section(".text.c"))) long afford(const void *player, const Str *type, const Str *id) {
    return isPage(id) ? 0x7fffffffffffL : inventoryCount(player, type, id);
}
