// Hides the paid offers that the game opens by itself.
// Placed over BundleModalManager::evaluateStartupModals, which opens bundle offers on startup and does nothing any more.
#define H __attribute__((visibility("hidden")))
#define AT(p, off, type) (*(type *)((char *)(p) + (off)))
extern H int canShowModal(const char *config);                             // FeaturedModalConfig::canShowModal

__asm__(".section .text.a,\"ax\"\nret\n.balign 16\n.text\n");             // evaluateStartupModals

// A lower case word list, each ended by a zero. The last ones only count for what a button of the modal does.
extern H const char WORDS[], BUTTON_WORDS[], END[];
__asm__(".section .text.z,\"ax\"\n.globl WORDS\n.hidden WORDS\nWORDS: .asciz \"bundle\",\"iap\",\"offer\",\"sale\",\"purchas\",\"subscri\",\"discount\",\"premium\"\n"
        ".globl BUTTON_WORDS\n.hidden BUTTON_WORDS\nBUTTON_WORDS: .asciz \"store\",\"shop\"\n.globl END\n.hidden END\nEND:\n.text\n");

static long size(const unsigned char *s) { return s[0] & 1 ? AT(s, 8, long) : s[0] >> 1; } // std::string (libc++)
static int mentions(const unsigned char *s, const char *end) {
    const unsigned char *text = s[0] & 1 ? AT(s, 16, const unsigned char *) : s + 1;
    long n = size(s);
    for (const char *w = WORDS; w < end; w++) {
        long length = 0;
        while (w[length]) length++;
        for (long i = 0; i + length <= n; i++) {
            long k = 0;
            while (k < length && (text[i + k] | 0x20) == w[k]) k++;
            if (k == length) return 1;
        }
        w += length;
    }
    return 0;
}
// Replaces canShowModal where the game looks for a modal to open without a tap.
__attribute__((used)) H int showAutomatically(const char *config) {
    if (mentions((void *)(config + 8), BUTTON_WORDS)                       // id
        || mentions((void *)(config + 0x78), BUTTON_WORDS)                 // layout file
        || size((void *)(config + 0x200))) return 0;                       // customIAPBundleGroup
    for (const unsigned char *s = AT(config, 0x60, void *), *end = AT(config, 0x68, void *); s != end; s += 24) // buttons: action, parameter
        if (mentions(s, END)) return 0;
    return canShowModal(config);
}
