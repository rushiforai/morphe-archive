// ignite_inline_patch.cpp — see ignite_inline_patch.h.
//
// ELF32 / ARM (Thumb). Finds libignite's load bias via dl_iterate_phdr, then
// overwrites the entry of the chapteringAdBreak parser (FUN_00dd00c0 on 6.24.7)
// with a 6-byte Thumb stub that forces the parsed flag to false:
//
//     movs r1, #0        ; 2100   r1 = 0
//     strb r1, [r0]      ; 7001   *out = 0   (out == r0 on entry)
//     bx   lr            ; 4770   return r0 (out pointer preserved -> ABI intact)
//
// The parser's ABI is repl(out_ptr /*r0*/, opts /*r1*/) -> out_ptr; the single
// caller (FUN_00841374) uses the returned pointer as the flag byte address, so
// preserving r0 is required. The original's internal parse object is entirely
// stack-local, so skipping it has no external side effect. Because false is the
// value a normal (non-ad) play-from-utc already carries, forcing it universally
// strips only the mid-roll insertion and leaves ordinary playback/seek untouched.

#include "ignite_inline_patch.h"

#include <android/log.h>
#include <cstdint>
#include <cstring>
#include <link.h>
#include <sys/mman.h>
#include <unistd.h>

#define TAG "PVNativeHook"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

namespace pvinline {
namespace {

constexpr const char* kIgnite = "libignite.so";

// (semicoloncolonel change, GPL-3.0) The parser moves in every release (ELF vaddr
// 0xDC00C0 on 6.24.7, 0xDC6450 on 6.24.13, 0xF2DC3C on 6.24.15), so it is found by
// its opening instead of a fixed offset. These 32 bytes hold no address, and they
// are the same in 6.24.13 and 6.24.15, once in each.
constexpr uint8_t kOpening[32] = {
    0xf0, 0xb5, 0x03, 0xaf, 0x4d, 0xf8, 0x04, 0xbd, 0x88, 0xb0, 0x04, 0x46, 0x1b, 0x48, 0x02, 0xad,
    0x0e, 0x46, 0x78, 0x44, 0x00, 0x68, 0x00, 0x68, 0x07, 0x90, 0x00, 0x20, 0x20, 0x70, 0x28, 0x46,
};

// The parser then loads the option's name: ldr r1,[pc,#0x50] / add r0,pc / add r1,pc.
// A match counts only when that address holds this text.
constexpr size_t kLoadNameAt = 0x34;
constexpr uint8_t kLoadName[6] = {0x14, 0x49, 0x78, 0x44, 0x79, 0x44};
constexpr size_t kNameOffsetAt = 0x50;
constexpr size_t kAddPcAt = 0x38;
constexpr char kOptionName[] = "chapteringAdBreak";

// Replacement: movs r1,#0 / strb r1,[r0] / bx lr  (little-endian Thumb).
constexpr uint8_t kStub[6] = {0x00, 0x21, 0x01, 0x70, 0x70, 0x47};

struct Ctx {
    uintptr_t bias;
    uintptr_t text;    // the executable segment
    size_t text_len;
    bool found;
};

int iter_cb(struct dl_phdr_info* info, size_t /*size*/, void* data) {
    auto* ctx = static_cast<Ctx*>(data);
    if (info->dlpi_name == nullptr) return 0;
    if (strstr(info->dlpi_name, kIgnite) == nullptr) return 0;
    ctx->bias = static_cast<uintptr_t>(info->dlpi_addr);
    for (int i = 0; i < info->dlpi_phnum; i++) {
        const auto& segment = info->dlpi_phdr[i];
        if (segment.p_type == PT_LOAD && (segment.p_flags & PF_X) != 0) {
            ctx->text = ctx->bias + segment.p_vaddr;
            ctx->text_len = segment.p_filesz;
            break;
        }
    }
    ctx->found = ctx->text != 0;
    return 1;  // stop
}

#if defined(__arm__)
// Whether the function at this address loads the option's name.
bool loads_option_name(const Ctx& ctx, uintptr_t function) {
    const uintptr_t end = ctx.text + ctx.text_len;
    const uintptr_t literal = ((function + kLoadNameAt + 4) & ~uintptr_t{3}) + kNameOffsetAt;
    if (literal + sizeof(uint32_t) > end) return false;
    if (memcmp((const void*)(function + kLoadNameAt), kLoadName, sizeof(kLoadName)) != 0) return false;
    uint32_t offset;
    memcpy(&offset, (const void*)literal, sizeof(offset));
    const uintptr_t name = function + kAddPcAt + 4 + offset;
    if (name < ctx.text || name + sizeof(kOptionName) > end) return false;
    return memcmp((const void*)name, kOptionName, sizeof(kOptionName)) == 0;
}

// The parser's address, or 0 when it is not found exactly once.
uintptr_t find_parser(const Ctx& ctx) {
    const uintptr_t end = ctx.text + ctx.text_len;
    uintptr_t parser = 0;
    uintptr_t from = ctx.text;
    while (from < end) {
        const void* hit = memmem((const void*)from, end - from, kOpening, sizeof(kOpening));
        if (hit == nullptr) break;
        const auto function = (uintptr_t)hit;
        if ((function & 1) == 0 && loads_option_name(ctx, function)) {
            if (parser != 0) return 0;
            parser = function;
        }
        from = function + 2;
    }
    return parser;
}
#endif  // __arm__

// Make [addr, addr+len) writable+executable, run fn, restore RX, flush icache.
bool patch_bytes(uintptr_t addr, const uint8_t* bytes, size_t len) {
    const uintptr_t pagesize = (uintptr_t)sysconf(_SC_PAGESIZE);
    const uintptr_t first = addr & ~(pagesize - 1);
    const uintptr_t last = (addr + len - 1) & ~(pagesize - 1);
    const size_t span = (last - first) + pagesize;  // 1 or 2 pages
    if (mprotect((void*)first, span, PROT_READ | PROT_WRITE | PROT_EXEC) != 0) {
        LOGE("inline: mprotect RWX failed @%p", (void*)addr);
        return false;
    }
    memcpy((void*)addr, bytes, len);
    __builtin___clear_cache((char*)addr, (char*)(addr + len));
    // Restore R+X (best effort; the write is already complete either way).
    mprotect((void*)first, span, PROT_READ | PROT_EXEC);
    return true;
}

}  // namespace

AdBreakPatch apply_adbreak_patch() {
#if !defined(__arm__)
    // ARM32-Thumb ONLY. The byte patterns are Thumb code, so there is nothing to
    // look for on arm64. Finding the equivalent arm64 parser is separate work; the
    // GOT SGAI strip already removes the ads on arm64, so this secondary mid-roll
    // inline patch is simply not applicable here.
    LOGI("inline: adbreak inline patch not applicable on arm64 — GOT SGAI strip handles ads");
    return AdBreakPatch::kUnavailable;
#else
    Ctx ctx{0, 0, 0, false};
    dl_iterate_phdr(iter_cb, &ctx);
    if (!ctx.found) return AdBreakPatch::kNotLoaded;

    const uintptr_t target = find_parser(ctx);
    if (target == 0) {
        LOGE("inline: chapteringAdBreak parser not found in this version — skipping adbreak patch");
        return AdBreakPatch::kUnavailable;
    }
    if (!patch_bytes(target, kStub, sizeof(kStub))) return AdBreakPatch::kUnavailable;

    LOGI("inline: chapteringAdBreak parser neutralized @%p (bias=%p +0x%x) — mid-roll flag forced false",
         (void*)target, (void*)ctx.bias, (unsigned)(target - ctx.bias));
    return AdBreakPatch::kApplied;
#endif  // __arm__
}

}  // namespace pvinline
