// Replaces both NameFilter::allowName functions: every name is accepted, except an empty or blank one, as in the original.
// Each is compiled into the start of the function it replaces. NameFilter::allowWord is only called by them.
#define USED __attribute__((used, noinline))
static inline __attribute__((always_inline)) int filled(const unsigned char *s) { // std::string (libc++)
    long size = s[0] & 1 ? *(long *)(s + 8) : s[0] >> 1;
    const unsigned char *text = s[0] & 1 ? *(const unsigned char **)(s + 16) : s + 1;
    for (long i = 0; i < size; i++) if (text[i] > ' ') return 1;
    return 0;
}
USED int allowName(void *filter, const unsigned char *name) { return filled(name); }
USED int allowNames(void *filter, const unsigned char *first, const unsigned char *last) { return filled(first) && filled(last); }
