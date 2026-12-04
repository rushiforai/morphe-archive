#include <algorithm>
#include <cmath>
#include <cstdint>
#include <cstdlib>
#include <cstring>
#include <dlfcn.h>
#include <sys/mman.h>
#include <unistd.h>
#include <vector>
#include <android/log.h>
#include <GLES/gl.h>

#include "arm64_hook.h"
#include "hud_draw.h"

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "DJMod", __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "DJMod", __VA_ARGS__)

// ============================================================================
// 0. Embedded binary feature config (patched in-place by Morphe patches)
// ============================================================================
struct ModConfig {
    char     magic[8];       // "DJMODCFG"
    uint32_t endless_fall;   // 1 = Endless Fall & 3-Lives enabled
    uint32_t foldable_view;  // 1 = Foldable Seamless Cylindrical Wide View enabled
};

// Default to both enabled for standalone local builds; Morphe base patch clears
// them to 0 and each user-selected Morphe patch flips its own flag to 1.
extern "C" __attribute__((used, visibility("default")))
volatile ModConfig g_mod_cfg = {
    {'D', 'J', 'M', 'O', 'D', 'C', 'F', 'G'},
    1u,
    1u,
};

// ============================================================================
// 1. Proxy forwarding to libDoodleJump_orig.so (12 JNI exports, zero-overhead)
// ============================================================================
static void* g_orig_handle = nullptr;
static uintptr_t g_base = 0;

extern "C" __attribute__((visibility("hidden"))) void* g_jni_ptrs[12] = {};

#define DEFINE_JNI_PROXY(IDX, NAME)                                            \
    extern "C" __attribute__((visibility("default"), naked)) void NAME() {     \
        asm volatile(                                                          \
            "adrp x16, g_jni_ptrs\n"                                           \
            "add  x16, x16, :lo12:g_jni_ptrs\n"                                \
            "ldr  x16, [x16, #" #IDX "*8]\n"                                   \
            "br   x16\n"                                                       \
        );                                                                     \
    }

DEFINE_JNI_PROXY(0,  Java_com_limasky_doodlejumpandroid_MainApplication_initializeNativeAudio)
DEFINE_JNI_PROXY(1,  Java_com_limasky_doodlejumpandroid_AdsMediationManager_isAudioMuted)
DEFINE_JNI_PROXY(2,  Java_com_limasky_doodlejumpandroid_AudioTrack_readAndDecodeOgg)
DEFINE_JNI_PROXY(3,  Java_com_limasky_doodlejumpandroid_MainApplication_setUpBreakpad)
DEFINE_JNI_PROXY(4,  Java_com_limasky_doodlejumpandroid_Util_plca)
DEFINE_JNI_PROXY(5,  Java_com_limasky_doodlejumpandroid_NotificationCenter_updateScheduler)
DEFINE_JNI_PROXY(6,  Java_com_limasky_doodlejumpandroid_NotificationCenter_sendMessageNative)
DEFINE_JNI_PROXY(7,  Java_com_limasky_doodlejumpandroid_NotificationCenter_runGameLoopNative)
DEFINE_JNI_PROXY(8,  Java_com_limasky_doodlejumpandroid_NotificationCenter_initSensors)
DEFINE_JNI_PROXY(9,  Java_com_limasky_doodlejumpandroid_NotificationCenter_surfaceChangedSensors)
DEFINE_JNI_PROXY(10, Java_com_limasky_doodlejumpandroid_NotificationCenter_pauseSensors)
DEFINE_JNI_PROXY(11, Java_com_limasky_doodlejumpandroid_NotificationCenter_resumeSensors)

static const char* kJniNames[12] = {
    "Java_com_limasky_doodlejumpandroid_MainApplication_initializeNativeAudio",
    "Java_com_limasky_doodlejumpandroid_AdsMediationManager_isAudioMuted",
    "Java_com_limasky_doodlejumpandroid_AudioTrack_readAndDecodeOgg",
    "Java_com_limasky_doodlejumpandroid_MainApplication_setUpBreakpad",
    "Java_com_limasky_doodlejumpandroid_Util_plca",
    "Java_com_limasky_doodlejumpandroid_NotificationCenter_updateScheduler",
    "Java_com_limasky_doodlejumpandroid_NotificationCenter_sendMessageNative",
    "Java_com_limasky_doodlejumpandroid_NotificationCenter_runGameLoopNative",
    "Java_com_limasky_doodlejumpandroid_NotificationCenter_initSensors",
    "Java_com_limasky_doodlejumpandroid_NotificationCenter_surfaceChangedSensors",
    "Java_com_limasky_doodlejumpandroid_NotificationCenter_pauseSensors",
    "Java_com_limasky_doodlejumpandroid_NotificationCenter_resumeSensors",
};

// ============================================================================
// 2. Game struct offsets & function RVAs (Doodle Jump 3.11.40 arm64-v8a)
// ============================================================================
namespace offsets {
// Function RVAs (Ghidra VA - 0x100000)
constexpr uintptr_t kConvertTouch      = 0x2dff80;
constexpr uintptr_t kResetLevel        = 0x2ee3b0;
constexpr uintptr_t kRecyclePlatform   = 0x2f36b0;
constexpr uintptr_t kRecycleBonus      = 0x2f9054;
constexpr uintptr_t kAsCollectible     = 0x2e68c0; // CollectibleObject* (void* special), null if not one
constexpr uintptr_t kMultiObjectProxyVtbl = 0x742e50; // vptr of MultiObjectProxy (platform +0x40 egg+coin group)
constexpr uintptr_t kRecycleMonster    = 0x2f9218;
constexpr uintptr_t kRecycleUFO        = 0x2f9538;
constexpr uintptr_t kUpdateGameplay    = 0x2f5c60;
constexpr uintptr_t kScrollWorld       = 0x2f9c88;
constexpr uintptr_t kTriggerGameOver   = 0x2fb658;
constexpr uintptr_t kCheckCollisions   = 0x2fbeb0;
constexpr uintptr_t kRenderWorld       = 0x305d20;
constexpr uintptr_t kRenderHUD         = 0x30d6ac;
constexpr uintptr_t kDrawSprite        = 0x34ca2c; // (sprite, w1, flipX, x, y): binds sprite+0 and draws one textured quad
constexpr uintptr_t kCullOffscreen     = 0x30eeb4;
constexpr uintptr_t kSetupScreen       = 0x33c83c;
constexpr uintptr_t kAudioPlay         = 0x343920;
constexpr uintptr_t kAudioStop         = 0x343994;
constexpr uintptr_t kPlatformReset     = 0x343bec;
constexpr uintptr_t kPlatformSetType   = 0x343cb8;
constexpr uintptr_t kPlatformSetAttach = 0x344754; // (plat, item|nullptr): sets plat+0x40 and the item's owner
constexpr uintptr_t kPlatformInit      = 0x343b08; // platform constructor body, called on a zeroed 0xb8 object
constexpr uintptr_t kPlatformVtableGot = 0x7aad80; // GOT slot holding the platform vtable base (vptr = slot + 0x10)
constexpr size_t    kPlatformObjSize   = 0xb8;     // game ctor 0x31d518 allocates 100 of these into the pool
constexpr uintptr_t kSetScaleX         = 0x3465e0;
constexpr uintptr_t kSetScaleY         = 0x3465ec;
constexpr uintptr_t kGetTopInset       = 0x346604;
constexpr uintptr_t kGetScreenHeight   = 0x3466ac;
constexpr uintptr_t kSetAspectRatio    = 0x3466f4;
constexpr uintptr_t kSetLogicalWidth   = 0x346700;
constexpr uintptr_t kSetLogicalHeight  = 0x34670c;
constexpr uintptr_t kRunGameLoopNative = 0x3820c0;

// GOT / Data RVAs
constexpr uintptr_t kGotGlOrthof       = 0x7ac280;
constexpr uintptr_t kScreenMetrics     = 0x7e6e30;

// Game struct (&DAT_008e6e60) field offsets
constexpr size_t kDt                 = 0x34;   // float
constexpr size_t kPhase              = 0x40;   // int (6 = playing, 7 = gameover, 10 = falling)
constexpr size_t kIsPlaying          = 0x44;   // int
constexpr size_t kIsFallingDead      = 0x90;   // int
constexpr size_t kDoodlerY           = 0x6f0;  // float (screen space Y, 0 = bottom)
constexpr size_t kIsFalling          = 0x6f4;  // int
constexpr size_t kDoodlerVy          = 0x6f8;  // float
constexpr size_t kScore              = 0x740;  // float
constexpr size_t kScreenRectPtr      = 0x73a8; // float* [x, y, w, h]
constexpr size_t kWorldY             = 0x73c8; // float
constexpr size_t kIsBlackHole        = 0x73f0; // int
constexpr size_t kIsAbductedUFO      = 0x73f4; // int
constexpr size_t kIsHitMonsterDizzy  = 0x73f8; // int
constexpr size_t kIsHitOtherHazard   = 0x73fc; // int
constexpr size_t kDeathAnimState     = 0x740c; // int
constexpr size_t kPlatformsBegin     = 0x74d0; // void**
constexpr size_t kPlatformsEnd       = 0x74d8; // void**
constexpr size_t kPlatformsCap       = 0x74e0; // void**
constexpr size_t kPoolBegin          = 0x74e8; // void**
constexpr size_t kPoolEnd            = 0x74f0; // void**
constexpr size_t kPoolCap            = 0x74f8; // void**
constexpr size_t kBonusesBegin       = 0x7500; // void** (item +0x1c = float y)
constexpr size_t kBonusesEnd         = 0x7508; // void**
constexpr size_t kBonusPoolBegin     = 0x7518; // void**
constexpr size_t kBonusPoolEnd       = 0x7520; // void**
constexpr size_t kBlackHolesBegin    = 0x7560; // void** (item +0x04 = float y)
constexpr size_t kBlackHolesEnd      = 0x7568; // void**
constexpr size_t kBlackHolePoolBegin = 0x7578; // void**
constexpr size_t kBlackHolePoolEnd   = 0x7580; // void**
constexpr size_t kBlackHolePoolCap   = 0x7588; // void**
constexpr size_t kUFOsBegin          = 0x7590; // void** (item +0x20 = float y)
constexpr size_t kUFOsEnd            = 0x7598; // void**
constexpr size_t kUFOPoolBegin       = 0x75a8; // void**
constexpr size_t kUFOPoolEnd         = 0x75b0; // void**
constexpr size_t kMonstersBegin      = 0x75c0; // void** (item +0x44 = float y)
constexpr size_t kMonstersEnd        = 0x75c8; // void**
constexpr size_t kMonsterPoolBegin   = 0x75d8; // void**
constexpr size_t kMonsterPoolEnd     = 0x75e0; // void**
constexpr size_t kSpecialsBegin      = 0x7638; // void** (theme objects, e.g. Winter icicle platforms)
constexpr size_t kSpecialsEnd        = 0x7640; // void**
constexpr size_t kSpikePlatPool      = 0x76b0; // void** free list of kind-8 specials (spike/icicle platforms)
constexpr size_t kHazardPool         = 0x76c8; // void** free list of kind-9 specials (hazards)
constexpr size_t kCollectibleManager = 0x76e0;// per-kind pools: begin +24*kind, end +24*kind+8
constexpr size_t kThemeId            = 0x2c0;  // int (0xd = Winter/Ice)
constexpr size_t kUfoAudioTrack      = 0x6b40; // AudioTrack (+0x18 = uint8_t isPlaying)
constexpr size_t kMonsterAudioTrack  = 0x6cc8; // AudioTrack (+0x18 = uint8_t isPlaying)
constexpr size_t kSoundEnabled       = 0x98f0; // int (2 = sound enabled)
constexpr size_t kActiveUFOCount     = 0x74c8; // int
constexpr size_t kActiveMonsterCount = 0x74cc; // int
constexpr size_t kProtectedPlatform  = 0x8580; // void*

// PlatformObject field offsets
constexpr size_t kPlatType      = 0x50; // int (0=green, 1=moving, 2=brown, 10=white, ...)
constexpr size_t kPlatMoveMode  = 0x60; // int
constexpr size_t kPlatX         = 0x64; // float
constexpr size_t kPlatY         = 0x68; // float (screen space Y)
constexpr size_t kPlatMoveSpeed = 0x78; // float
constexpr size_t kPlatBroken    = 0x90; // int (non-zero if broken/destroyed)
} // namespace offsets

template <typename T>
inline T& field(void* base, size_t off) {
    return *reinterpret_cast<T*>(static_cast<uint8_t*>(base) + off);
}

// ============================================================================
// 3. Mod configuration & runtime state
// ============================================================================
static constexpr int   kMaxLives            = 3;
static constexpr int   kLifeRecoverStep     = 10000;   // +1 life per 10,000 clean climb since last damage
static constexpr float kLowerScrollY        = 150.0f;
static constexpr float kFloorBounceY        = 28.0f;
static constexpr float kNormalJumpVy        = 9.0f;
static constexpr float kMonsterKnockbackVy  = -6.5f;   // push downward away from monster/UFO
static constexpr float kMonsterKnockbackDy  = 12.0f;
static constexpr float kFallDamage1LifeDist = 750.0f;  // ~1.5 screens -> -1 life
static constexpr float kFallDamage2LifeDist = 1750.0f; // ~3.5 screens -> -2 lives
static constexpr float kInvulnDuration      = 2.0f;
static constexpr float kFoldableMinAspect   = 1.80f;   // Trigger on screens wider than ~9:16
static constexpr float kFoldableTargetH     = 600.0f;  // Tall phone logical vertical height

struct SavedPlatform {
    float worldY;
    float x;
    int   type;
    int   moveMode;
    float moveSpeed;
};

struct Vec2 {
    float x;
    float y;
};

// Endless Fall & 3-Lives state
static std::vector<SavedPlatform> g_belowScreen;
#ifdef DJ_DIAG
#include <cstdio>
// Ring of recent platform save/restore/spawn events, dumped when overlapping platforms appear.
struct DiagEv { char tag; int type; float x, wy, py, wnow; void* p; };
static DiagEv g_ev[256]; static unsigned g_evN = 0;
static void diag_ev(char tag, int type, float x, float wy, float py, float wnow, void* p) {
    g_ev[g_evN++ & 255] = DiagEv{tag, type, x, wy, py, wnow, p};
}
static void diag_dump_ring() {
    unsigned start = g_evN > 256 ? g_evN - 256 : 0;
    for (unsigned i = start; i < g_evN; ++i) {
        const DiagEv& e = g_ev[i & 255];
        __android_log_print(ANDROID_LOG_INFO, "DJDiag", "EV#%u %c t=%d x=%.1f wy=%.1f py=%.1f wnow=%.1f p=%p",
                            i, e.tag, e.type, e.x, e.wy, e.py, e.wnow, e.p);
    }
}
#endif
static const void* g_doodlerSprite = nullptr;  // sprite renderWorld last drew for the Doodler
static int   g_lives             = kMaxLives;
static float g_lifeRecoverTarget = 0.0f;
static float g_peakScore         = 0.0f;
static float g_invulnTimer    = 0.0f;
static float g_damageFlash    = 0.0f;
static bool  g_scrollingDown  = false;
static bool  g_trackingFall   = false;
static float g_fallStartWorld = 0.0f;
static bool  g_gameOverArmed  = false;
// Set when vanilla triggerGameOver ends the run (phase 7). A revive item (resurrect barrel,
// ninja/pirates resurrect) returns the same run to phase 6 without resetLevel.
static bool  g_runEnded      = false;

// Foldable Seamless Cylindrical View state
static float g_fullW   = 320.0f;
static float g_extraX  = 0.0f;
static float g_targetH = 0.0f;

// Original / helper function pointers
using VoidGameFn        = void (*)(void*);
using RenderHudFn       = void (*)(void*, int);
using ScrollWorldFn     = void (*)(void*, float);
using RecyclePlatformFn = void (*)(void*, void*);
using PlatformResetFn   = void (*)(void*);
using PlatformSetTypeFn = void (*)(void*, int);
using GetFloatFn        = float (*)();
using SetFloatFn        = void (*)(float);
using SetupScreenFn     = void (*)(int, int);
using ConvertTouchFn    = Vec2 (*)(void*, const Vec2*);
using GlOrthofFn        = void (*)(GLfloat, GLfloat, GLfloat, GLfloat, GLfloat, GLfloat);
using AudioPlayFn       = void (*)(void*, float);
using AudioStopFn       = void (*)(void*);

static VoidGameFn        orig_resetLevel      = nullptr;
static VoidGameFn        orig_updateGameplay  = nullptr;
static VoidGameFn        orig_cullOffscreen   = nullptr;
static VoidGameFn        orig_checkCollisions = nullptr;
static VoidGameFn        orig_renderWorld     = nullptr;
static RenderHudFn       orig_renderHUD       = nullptr;
static VoidGameFn        orig_triggerGameOver = nullptr;
static SetupScreenFn     orig_setupScreen     = nullptr;
static ConvertTouchFn    orig_convertTouch    = nullptr;
static GlOrthofFn        orig_glOrthof        = nullptr;

static ScrollWorldFn     fn_scrollWorld       = nullptr;
static RecyclePlatformFn fn_recyclePlatform   = nullptr;
static RecyclePlatformFn fn_recycleBonus      = nullptr;
static RecyclePlatformFn fn_recycleMonster    = nullptr;
static RecyclePlatformFn fn_recycleUFO        = nullptr;
static PlatformResetFn   fn_platformReset     = nullptr;
static PlatformSetTypeFn fn_platformSetType   = nullptr;
static RecyclePlatformFn fn_platformSetAttach = nullptr;
using AsCollectibleFn = void* (*)(void*);
static AsCollectibleFn   fn_asCollectible     = nullptr;
static GetFloatFn        fn_getScreenHeight   = nullptr;
static GetFloatFn        fn_getTopInset       = nullptr;
static SetFloatFn        fn_setAspectRatio    = nullptr;
static SetFloatFn        fn_setLogicalWidth   = nullptr;
static SetFloatFn        fn_setLogicalHeight  = nullptr;
static SetFloatFn        fn_setScaleX         = nullptr;
static SetFloatFn        fn_setScaleY         = nullptr;
static AudioPlayFn       fn_audioPlay         = nullptr;
static AudioStopFn       fn_audioStop         = nullptr;

// ============================================================================
// 4. Endless Fall & 3-Lives helpers + hooks
// ============================================================================
// Insert `plat` into `game`'s active platforms vector keeping ascending Y order,
// so platforms[0] is always the lowest (for cullOffscreen) and platforms.back() is always highest.
static void insert_platform_sorted(void* game, void* plat) {
    auto*& begin = field<void**>(game, offsets::kPlatformsBegin);
    auto*& end   = field<void**>(game, offsets::kPlatformsEnd);
    auto*& cap   = field<void**>(game, offsets::kPlatformsCap);

    size_t count = static_cast<size_t>(end - begin);
    size_t capacity = static_cast<size_t>(cap - begin);

    if (count >= capacity) {
        fn_recyclePlatform(game, plat);
        return;
    }

    float py = field<float>(plat, offsets::kPlatY);
    size_t pos = 0;
    while (pos < count) {
        void* cur = begin[pos];
        if (cur && field<float>(cur, offsets::kPlatY) >= py) {
            break;
        }
        ++pos;
    }

    if (pos < count) {
        std::memmove(begin + pos + 1, begin + pos, (count - pos) * sizeof(void*));
    }
    begin[pos] = plat;
    end = begin + count + 1;
}

static uint32_t g_rng_state = 0x13579bdfu;
static float next_rand_x() {
    g_rng_state = g_rng_state * 1664525u + 1013904223u;
    float u = static_cast<float>((g_rng_state >> 8) & 0xFFFFu) / 65535.0f;
    return 36.0f + u * 248.0f;
}

// Polymorphic helpers for game+0x7638 theme objects across all 17 themes:
//   vtable+0x10: int   getType(void* obj)  (3=trap, 8=spike/icicle plat, 9=hazard, 12=special plat)
//   vtable+0x20: float getY(void* obj)
static int special_get_type(void* obj) {
    auto** vtbl = *reinterpret_cast<void***>(obj);
    if (!vtbl || !vtbl[2]) return -1;
    using Fn = int (*)(void*);
    return reinterpret_cast<Fn>(vtbl[2])(obj);
}

static float special_get_y(void* obj) {
    auto** vtbl = *reinterpret_cast<void***>(obj);
    if (!vtbl || !vtbl[4]) return -9999.0f;
    using Fn = float (*)(void*);
    return reinterpret_cast<Fn>(vtbl[4])(obj);
}

// Object kind (vfunc 0x10); for collectibles it also indexes the manager's pools.
static int special_get_kind(void* obj) {
    auto** vtbl = *reinterpret_cast<void***>(obj);
    if (!vtbl || !vtbl[2]) return -1;
    using Fn = int (*)(void*);
    return reinterpret_cast<Fn>(vtbl[2])(obj);
}

static float special_get_x(void* obj, int stype) {
    return (stype == 9) ? field<float>(obj, 0x28) : field<float>(obj, 0x18);
}

// Picks an X coordinate in [36, 284] at `target_y` that does not overlap any
// existing platform (all types), special theme object (all 17 themes), monster,
// UFO, or black hole.
static float pick_non_overlapping_x(void* game, float target_y) {
    void** p_begin  = field<void**>(game, offsets::kPlatformsBegin);
    void** p_end    = field<void**>(game, offsets::kPlatformsEnd);
    void** m_begin  = field<void**>(game, offsets::kMonstersBegin);
    void** m_end    = field<void**>(game, offsets::kMonstersEnd);
    void** u_begin  = field<void**>(game, offsets::kUFOsBegin);
    void** u_end    = field<void**>(game, offsets::kUFOsEnd);
    void** bh_begin = field<void**>(game, offsets::kBlackHolesBegin);
    void** bh_end   = field<void**>(game, offsets::kBlackHolesEnd);
    void** s_begin  = field<void**>(game, offsets::kSpecialsBegin);
    void** s_end    = field<void**>(game, offsets::kSpecialsEnd);

    float best_x = next_rand_x();
    float best_clearance = -1.0f;

    for (int attempt = 0; attempt < 12; ++attempt) {
        float cx = (attempt == 0) ? best_x : next_rand_x();
        float min_clear = 9999.0f;

        for (void** it = p_begin; it < p_end; ++it) {
            void* p = *it;
            if (!p) continue;
            float py = field<float>(p, offsets::kPlatY);
            if (std::fabs(py - target_y) < 28.0f) {
                float dx = std::fabs(field<float>(p, offsets::kPlatX) - cx);
                if (dx < min_clear) min_clear = dx;
            }
        }
        for (void** it = m_begin; it < m_end; ++it) {
            void* m = *it;
            if (!m) continue;
            if (std::fabs(field<float>(m, 0x44) - target_y) < 48.0f) {
                float dx = std::fabs(field<float>(m, 0x40) - cx);
                if (dx < min_clear) min_clear = dx;
            }
        }
        for (void** it = u_begin; it < u_end; ++it) {
            void* u = *it;
            if (!u) continue;
            if (std::fabs(field<float>(u, 0x20) - target_y) < 52.0f) {
                float dx = std::fabs(field<float>(u, 0x1c) - cx);
                if (dx < min_clear) min_clear = dx;
            }
        }
        for (void** it = bh_begin; it < bh_end; ++it) {
            void* bh = *it;
            if (!bh) continue;
            if (std::fabs(field<float>(bh, 0x04) - target_y) < 52.0f) {
                float dx = std::fabs(field<float>(bh, 0x00) - cx);
                if (dx < min_clear) min_clear = dx;
            }
        }
        for (void** it = s_begin; it < s_end; ++it) {
            void* s = *it;
            if (!s) continue;
            int stype = special_get_type(s);
            float sy  = special_get_y(s);
            float sx  = special_get_x(s, stype);
            if (sx >= -40.0f && sx <= 360.0f && std::fabs(sy - target_y) < 40.0f) {
                float dx = std::fabs(sx - cx);
                if (dx < min_clear) min_clear = dx;
            }
        }

        if (min_clear >= 76.0f) {
            return cx; // completely clear!
        }
        if (min_clear > best_clearance) {
            best_clearance = min_clear;
            best_x = cx;
        }
    }
    return best_x;
}

static bool list_contains(void* game, size_t begin_off, size_t end_off, const void* item) {
    void** b = field<void**>(game, begin_off);
    void** e = field<void**>(game, end_off);
    for (void** it = b; it < e; ++it) if (*it == item) return true;
    return false;
}

// The bonus riding `plat`, if it is a live entry of the bonus list (springs, propellers, ...).
static void* platform_bonus(void* game, void* plat) {
    void* att = field<void*>(plat, 0x40);
    if (att && list_contains(game, offsets::kBonusesBegin, offsets::kBonusesEnd, att)) return att;
    return nullptr;
}

// Remove `item` from the bonus list and return it to the game's bonus pool.
static void drop_bonus(void* game, void* item) {
    auto*& b = field<void**>(game, offsets::kBonusesBegin);
    auto*& e = field<void**>(game, offsets::kBonusesEnd);
    void** dst = b;
    for (void** it = b; it < e; ++it) if (*it != item) *dst++ = *it;
    if (dst == e) return;
    e = dst;
    fn_recycleBonus(game, item);
}

// Detach the bonus riding `plat` (so recyclePlatform cannot also pool it) and recycle it.
static void strip_bonus(void* game, void* plat, void* item) {
    fn_platformSetAttach(plat, nullptr);
    drop_bonus(game, item);
}

// The game builds exactly 100 platforms at startup and its generator pops pool.back()
// without an empty check, so recycling is about pool supply, not memory. Grow the pool
// the same way the game does, so platforms carrying items can stay alive off-screen.
static int g_extraPlatforms = 0;
static constexpr int kMaxExtraPlatforms = 400;
static void ensure_pool_headroom(void* game) {
    auto*& b = field<void**>(game, offsets::kPoolBegin);
    auto*& e = field<void**>(game, offsets::kPoolEnd);
    auto*& c = field<void**>(game, offsets::kPoolCap);
#ifndef DJ_POOL_MIN_FREE
#define DJ_POOL_MIN_FREE 32  // diag builds raise this to exercise the growth path immediately
#endif
    if ((e - b) >= DJ_POOL_MIN_FREE || g_extraPlatforms >= kMaxExtraPlatforms) return;
    using InitFn = void (*)(void*);
    auto init = reinterpret_cast<InitFn>(g_base + offsets::kPlatformInit);
    uintptr_t vptr = *reinterpret_cast<uintptr_t*>(g_base + offsets::kPlatformVtableGot) + 0x10;
    for (int i = 0; i < 32 && g_extraPlatforms < kMaxExtraPlatforms; ++i) {
        if (e == c) {  // grow like std::vector (game frees with operator delete == free)
            size_t n = static_cast<size_t>(e - b), cap = n ? n * 2 : 64;
            void** nb = static_cast<void**>(std::malloc(cap * sizeof(void*)));
            if (!nb) return;
            if (n) std::memcpy(nb, b, n * sizeof(void*));
            std::free(b);
            b = nb; e = nb + n; c = nb + cap;
        }
        void* p = std::calloc(1, offsets::kPlatformObjSize);
        if (!p) return;
        *reinterpret_cast<uintptr_t*>(p) = vptr;
        init(p);
        *e++ = p;
        ++g_extraPlatforms;
    }
    __android_log_print(ANDROID_LOG_INFO, "DJMod", "pool grown: extra=%d free=%d", g_extraPlatforms, (int)(e - b));
}

static void* pop_platform_from_pool(void* game) {
    auto*& pool_begin = field<void**>(game, offsets::kPoolBegin);
    auto*& pool_end   = field<void**>(game, offsets::kPoolEnd);
    if (pool_end <= pool_begin) return nullptr;
    pool_end -= 1;
    return *pool_end;
}

// Helper to spawn a single-use disappearing platform (type 3).
// When `fade_in` is true, uses Doodle Jump's native smooth opacity fade-in (fadeState=2).
static void spawn_single_use_bridge(void* game, float new_y, bool fade_in) {
    void* p = pop_platform_from_pool(game);
    if (!p) return;
    fn_platformReset(p);
    fn_platformSetType(p, 3); // single-use disappearing platform
    field<float>(p, offsets::kPlatX)         = pick_non_overlapping_x(game, new_y);
#ifdef DJ_DIAG
    diag_ev('B', 3, field<float>(p, offsets::kPlatX), field<float>(game, offsets::kWorldY) + new_y, new_y,
            field<float>(game, offsets::kWorldY), p);
#endif
    field<float>(p, offsets::kPlatY)         = new_y;
    field<int>(p, offsets::kPlatMoveMode)    = 0;
    field<float>(p, offsets::kPlatMoveSpeed) = 0.0f;
    if (fade_in) {
        field<float>(p, 0x58) = 0.0f;
        field<int>(p, 0x5c)   = 2; // native fade-in (alpha += 0.1/tick until >= 1.0)
    }
    insert_platform_sorted(game, p);
}

// Highest world Y the Doodler has reached this run (world Y = kWorldY + screen Y).
static float g_peakClimbWorldY = 0.0f;

// Keeps already-climbed height climbable after a fall: bridges any vertical gap > 130 units
// (max jump height is ~168) that the fall left behind (used single-use or broken platforms,
// killed monsters, used springs). Only gaps whose upper platform lies at or below the peak
// the Doodler reached are touched, so unclimbed level sections stay exactly as generated
// (some expect jumping off monsters).
// 1. Off-screen first (zero visible pop-in): scans up to screen_top + 300 and bridges such
//    gaps above the visible top edge (y >= screen_top + 6), plus keeps the top edge populated
//    at screen_top + 10 while that is still below the peak.
// 2. Softlock rescue only when falling (vy < 0): if an unreachable >135-unit gap still
//    sits directly above the Doodler, smoothly fades in single-use bridges.
static void ensure_reachable_gaps(void* game) {
    float* rect = field<float*>(game, offsets::kScreenRectPtr);
    float screen_top = rect ? (rect[1] + rect[3]) : 600.0f;
    float doodler_y  = field<float>(game, offsets::kDoodlerY);
    float doodler_vy = field<float>(game, offsets::kDoodlerVy);
    float world_y    = field<float>(game, offsets::kWorldY);
    if (world_y + doodler_y > g_peakClimbWorldY) g_peakClimbWorldY = world_y + doodler_y;
    // Screen Y at or below which a platform counts as already climbed past.
    const float climbed_y = g_peakClimbWorldY - world_y + 20.0f;

    auto*& pool_b = field<void**>(game, offsets::kPoolBegin);
    auto*& pool_e = field<void**>(game, offsets::kPoolEnd);
    if ((pool_e - pool_b) <= 12) return; // keep healthy pool headroom

    // Collect Y coordinates of all currently landable platforms up to screen_top + 300
    float solid_y[64];
    int n_solid = 0;
    void** begin = field<void**>(game, offsets::kPlatformsBegin);
    void** end   = field<void**>(game, offsets::kPlatformsEnd);
    for (void** it = begin; it < end && n_solid < 64; ++it) {
        void* p = *it;
        if (!p) continue;
        int type   = field<int>(p, offsets::kPlatType);
        int broken = field<int>(p, offsets::kPlatBroken);
        if (type == 2 || broken != 0) continue;
        if (type == 3) {
            int fade_state = field<int>(p, 0x5c);
            float& alpha   = field<float>(p, 0x58);
            if (fade_state == 0 && alpha > 1.0f) alpha = 1.0f;
            if (fade_state != 2 && alpha <= 0.05f) continue;
        }
        float py = field<float>(p, offsets::kPlatY);
        if (py >= -20.0f && py <= screen_top + 300.0f) {
            solid_y[n_solid++] = py;
        }
    }
    // Also count all landable special theme platforms in game+0x7638 across all themes
    // (type 8 = spike/icicle platforms, type 12 = special landable theme platforms)
    {
        void** s_begin = field<void**>(game, offsets::kSpecialsBegin);
        void** s_end   = field<void**>(game, offsets::kSpecialsEnd);
        for (void** it = s_begin; it < s_end && n_solid < 64; ++it) {
            void* s = *it;
            if (!s) continue;
            int stype = special_get_type(s);
            if (stype != 8 && stype != 12) continue;
            float sy = special_get_y(s);
            if (sy >= -20.0f && sy <= screen_top + 300.0f) {
                solid_y[n_solid++] = sy;
            }
        }
    }
    // A live monster is a step too: the level expects bouncing off it. Killed ones are gone.
    {
        void** m_begin = field<void**>(game, offsets::kMonstersBegin);
        void** m_end   = field<void**>(game, offsets::kMonstersEnd);
        for (void** it = m_begin; it < m_end && n_solid < 64; ++it) {
            void* m = *it;
            if (!m || field<uint8_t>(m, 0x6d) == 0) continue;
            float my = field<float>(m, 0x44);
            if (my >= -20.0f && my <= screen_top + 300.0f) solid_y[n_solid++] = my;
        }
    }
    if (n_solid < 1) return;
    std::sort(solid_y, solid_y + n_solid);

    int added = 0;
    for (int i = 0; i + 1 < n_solid && added < 4; ++i) {
        float y0 = solid_y[i];
        float y1 = solid_y[i + 1];
        float gap = y1 - y0;
        if (gap <= 130.0f) continue;
        if (y1 > climbed_y) break;  // sorted: this and every later gap is unclimbed level

        // Case 1: Gap extends above screen_top -> bridge strictly OFF-SCREEN above screen_top!
        if (y1 >= screen_top + 6.0f) {
            float first_y = std::max(screen_top + 6.0f, y0 + 105.0f);
            if (first_y - y0 <= 130.0f && first_y < y1 - 20.0f) {
                while (first_y < y1 - 120.0f && added < 4 && (pool_e - pool_b) > 12) {
                    spawn_single_use_bridge(game, first_y, false);
                    first_y += 105.0f;
                    added++;
                }
                if (first_y < y1 - 20.0f && added < 4 && (pool_e - pool_b) > 12) {
                    spawn_single_use_bridge(game, first_y, false);
                    added++;
                }
                continue;
            }
        }

        // Case 2: On-screen softlock rescue — ONLY when falling (vy < 0) and trapped below
        // an unreachable (>135) gap directly above the Doodler. Uses smooth native fade-in.
        if (doodler_vy < 0.0f && gap > 135.0f &&
            y0 <= doodler_y + 30.0f && y1 > doodler_y + 30.0f) {
            int pieces = static_cast<int>(gap / 110.0f);
            if (pieces < 1) pieces = 1;
            if (pieces > 3) pieces = 3;
            for (int k = 1; k <= pieces && added < 4; ++k) {
                if ((pool_e - pool_b) <= 12) break;
                float new_y = y0 + gap * (static_cast<float>(k) / static_cast<float>(pieces + 1));
                spawn_single_use_bridge(game, new_y, true);
                added++;
            }
        }
    }

    // Keep the top edge populated strictly off-screen (screen_top + 10)
    float top_y = solid_y[n_solid - 1];
    if (top_y <= screen_top - 105.0f && screen_top + 10.0f <= climbed_y && added < 4 &&
        (pool_e - pool_b) > 12) {
        spawn_single_use_bridge(game, screen_top + 10.0f, false);
    }
}

static constexpr float kPlatformParkMargin  = 1700.0f; // item sits above its platform, so it stays inside the 1800 shield
static constexpr ptrdiff_t kCollectiblePoolMinFree = 6; // never let parked coins drain a manager pool
static constexpr float kEntityPersistMargin = 1800.0f; // Keep bonuses/monsters/UFOs/black holes alive ~3 screens above & below

// Keep looping Monster & UFO proximity sounds strictly synced to on-screen visibility
// so off-screen hazards never keep making noise, and resume cleanly when they re-enter view.
static void sync_ambient_hazard_sounds(void* game) {
    if (!fn_audioStop || !fn_audioPlay) return;

    float* rect = field<float*>(game, offsets::kScreenRectPtr);
    float screen_top = rect ? (rect[1] + rect[3]) : 600.0f;
    bool active_play = (field<int>(game, offsets::kPhase) == 6 &&
                        field<int>(game, offsets::kIsPlaying) == 1 &&
                        field<int>(game, offsets::kIsFallingDead) == 0 &&
                        field<int>(game, offsets::kIsBlackHole) == 0 &&
                        !g_gameOverArmed);
    bool sound_enabled = active_play && (field<int>(game, offsets::kSoundEnabled) == 2);

    bool monster_visible = false;
    void** m_begin = field<void**>(game, offsets::kMonstersBegin);
    void** m_end   = field<void**>(game, offsets::kMonstersEnd);
    for (void** it = m_begin; it < m_end; ++it) {
        void* m = *it;
        if (!m || field<uint8_t>(m, 0x6d) == 0) continue;
        float my = field<float>(m, 0x44);
        if (my >= -40.0f && my <= screen_top + 40.0f) {
            monster_visible = true;
            break;
        }
    }
    void* monster_track = static_cast<uint8_t*>(game) + offsets::kMonsterAudioTrack;
    uint8_t monster_playing = field<uint8_t>(monster_track, 0x18);
    if (!monster_visible && monster_playing != 0) {
        fn_audioStop(monster_track);
    } else if (monster_visible && sound_enabled && monster_playing == 0) {
        fn_audioPlay(monster_track, 1.0f);
    }

    bool ufo_visible = false;
    void** u_begin = field<void**>(game, offsets::kUFOsBegin);
    void** u_end   = field<void**>(game, offsets::kUFOsEnd);
    for (void** it = u_begin; it < u_end; ++it) {
        void* u = *it;
        if (!u) continue;
        float uy = field<float>(u, 0x20);
        if (uy >= -40.0f && uy <= screen_top + 40.0f) {
            ufo_visible = true;
            break;
        }
    }
    void* ufo_track = static_cast<uint8_t*>(game) + offsets::kUfoAudioTrack;
    uint8_t ufo_playing = field<uint8_t>(ufo_track, 0x18);
    if (!ufo_visible && ufo_playing != 0) {
        fn_audioStop(ufo_track);
    } else if (ufo_visible && sound_enabled && ufo_playing == 0) {
        fn_audioPlay(ufo_track, 1.0f);
    }
}

static void scroll_down_with_history(void* game, float scroll_down) {
    g_scrollingDown = true;

    fn_scrollWorld(game, -scroll_down);

    float* rect = field<float*>(game, offsets::kScreenRectPtr);
    float screen_top = rect ? (rect[1] + rect[3]) : 600.0f;

    auto*& begin = field<void**>(game, offsets::kPlatformsBegin);
    auto*& end   = field<void**>(game, offsets::kPlatformsEnd);
    void* protected_plat = field<void*>(game, offsets::kProtectedPlatform);

    // Keep platforms above the screen alive up to screen_top + 1200 unless pool headroom
    // drops <= 16, so a short fall + climb back up preserves the platforms & attached items above.
    while ((end - begin) > 1) {
        void* top_plat = *(end - 1);
        if (!top_plat || top_plat == protected_plat) break;
        float py = field<float>(top_plat, offsets::kPlatY);
        ptrdiff_t pool_free = field<void**>(game, offsets::kPoolEnd) - field<void**>(game, offsets::kPoolBegin);
        float plat_cull_y = (pool_free <= 16) ? (screen_top + 40.0f) : (screen_top + 1200.0f);
        if (py > plat_cull_y) {
            end -= 1;
            void* riding = platform_bonus(game, top_plat);
            if (riding) strip_bonus(game, top_plat, riding);
            fn_recyclePlatform(game, top_plat);
        } else {
            break;
        }
    }

    // Only recycle non-platform entities far above the screen (screen_top + 1800) or if the
    // active list grows unusually large, so falling briefly and climbing back up keeps them intact.
    // Note: entity pools start empty (allocated on demand), so never gate on pool_free!
    const float far_top_y = screen_top + kEntityPersistMargin;

    {
        auto*& b_begin = field<void**>(game, offsets::kBonusesBegin);
        auto*& b_end   = field<void**>(game, offsets::kBonusesEnd);
        float b_cull_y = ((b_end - b_begin) >= 24) ? (screen_top + 120.0f) : far_top_y;
        void** dst = b_begin;
        for (void** it = b_begin; it < b_end; ++it) {
            void* item = *it;
            if (item && field<float>(item, 0x1c) > b_cull_y) {
                for (void** pit = begin; pit < end; ++pit) {
                    if (*pit && field<void*>(*pit, 0x40) == item) {
                        field<void*>(*pit, 0x40) = nullptr;
                    }
                }
                fn_recycleBonus(game, item);
            } else {
                *dst++ = item;
            }
        }
        b_end = dst;
    }

    {
        auto*& m_begin = field<void**>(game, offsets::kMonstersBegin);
        auto*& m_end   = field<void**>(game, offsets::kMonstersEnd);
        float m_cull_y = ((m_end - m_begin) >= 8) ? (screen_top + 120.0f) : far_top_y;
        void** dst = m_begin;
        for (void** it = m_begin; it < m_end; ++it) {
            void* item = *it;
            if (item && field<float>(item, 0x44) > m_cull_y) {
                if (field<uint8_t>(item, 0x6d) != 0) {
                    int& cnt = field<int>(game, offsets::kActiveMonsterCount);
                    if (cnt > 0) cnt -= 1;
                }
                fn_recycleMonster(game, item);
            } else {
                *dst++ = item;
            }
        }
        m_end = dst;
    }

    {
        auto*& u_begin = field<void**>(game, offsets::kUFOsBegin);
        auto*& u_end   = field<void**>(game, offsets::kUFOsEnd);
        float u_cull_y = ((u_end - u_begin) >= 8) ? (screen_top + 120.0f) : far_top_y;
        void** dst = u_begin;
        for (void** it = u_begin; it < u_end; ++it) {
            void* item = *it;
            if (item && field<float>(item, 0x20) > u_cull_y) {
                int& cnt = field<int>(game, offsets::kActiveUFOCount);
                if (cnt > 0) cnt -= 1;
                fn_recycleUFO(game, item);
            } else {
                *dst++ = item;
            }
        }
        u_end = dst;
    }

    {
        auto*& bh_begin = field<void**>(game, offsets::kBlackHolesBegin);
        auto*& bh_end   = field<void**>(game, offsets::kBlackHolesEnd);
        auto*& bh_pend  = field<void**>(game, offsets::kBlackHolePoolEnd);
        auto*& bh_pcap  = field<void**>(game, offsets::kBlackHolePoolCap);
        float bh_cull_y = ((bh_end - bh_begin) >= 8) ? (screen_top + 120.0f) : far_top_y;
        void** dst = bh_begin;
        for (void** it = bh_begin; it < bh_end; ++it) {
            void* item = *it;
            if (item && field<float>(item, 0x04) > bh_cull_y && bh_pend < bh_pcap) {
                *bh_pend++ = item;
            } else {
                *dst++ = item;
            }
        }
        bh_end = dst;
    }

    sync_ambient_hazard_sounds(game);

    float cur_world_y = field<float>(game, offsets::kWorldY);
    ensure_pool_headroom(game);
    int restored = 0;
    while (!g_belowScreen.empty() && restored < 24) {
        const SavedPlatform& sp = g_belowScreen.back();
        if (sp.worldY < cur_world_y - 6.0f) {
            break;
        }
        void* p = pop_platform_from_pool(game);
        if (!p) break;

        fn_platformReset(p);
        fn_platformSetType(p, sp.type);
        field<float>(p, offsets::kPlatX)         = sp.x;
        field<float>(p, offsets::kPlatY)         = sp.worldY - cur_world_y;
        field<int>(p, offsets::kPlatMoveMode)    = sp.moveMode;
        field<float>(p, offsets::kPlatMoveSpeed) = sp.moveSpeed;

        insert_platform_sorted(game, p);
#ifdef DJ_DIAG
        diag_ev('R', sp.type, sp.x, sp.worldY, sp.worldY - cur_world_y, cur_world_y, p);
#endif
        g_belowScreen.pop_back();
        restored++;
    }

    // Safety net: never allow a large empty gap at the bottom while falling down
    // (e.g. after a broken-platform section or fast jetpack/rocket ascent).
    {
        auto*& b = field<void**>(game, offsets::kPlatformsBegin);
        auto*& e = field<void**>(game, offsets::kPlatformsEnd);
        float min_y = 9999.0f;
        for (void** it = b; it < e; ++it) {
            if (*it) {
                float py = field<float>(*it, offsets::kPlatY);
                if (py < min_y) min_y = py;
            }
        }
        // Spawn strictly below the visible area (y = -12) whenever the lowest landable
        // platform has risen >= 105 units above the bottom edge while falling down.
        // Skip it when a saved platform sits just below: it is restored within a few frames and
        // would land on top of the bridge.
        bool saved_just_below = !g_belowScreen.empty() && g_belowScreen.back().worldY >= cur_world_y - 120.0f;
        if (min_y >= 105.0f && cur_world_y > 10.0f && !saved_just_below &&
            (field<void**>(game, offsets::kPoolEnd) - field<void**>(game, offsets::kPoolBegin)) > 12) {
            spawn_single_use_bridge(game, -12.0f, false);
        }
    }

    ensure_reachable_gaps(game);
    g_scrollingDown = false;
}

static void apply_fall_damage(void* game, int dmg) {
    if (dmg <= 0 || g_lives <= 0) return;
    g_lives = std::max(0, g_lives - dmg);
    g_damageFlash = 0.6f;
    LOGI("Fall damage: -%d life (remaining: %d)", dmg, g_lives);
    if (g_lives > 0) {
        float cur_score = std::max(0.0f, field<float>(game, offsets::kScore));
        g_lifeRecoverTarget = cur_score + static_cast<float>(kLifeRecoverStep);
    } else {
        // Trigger vanilla's normal falling-death transition so sound, cleanup,
        // hook_triggerGameOver (peak score), and the Game Over menu all run cleanly.
        g_gameOverArmed = true;
        field<float>(game, offsets::kDoodlerY)  = 0.0f;
        field<float>(game, offsets::kDoodlerVy) = -9.0f;
        field<int>(game, offsets::kIsFalling)   = 1;
        field<int>(game, 0x7498)                = 0; // disable collisions while dying
    }
}

static void hook_resetLevel(void* game) {
    g_doodlerSprite = nullptr;
    g_belowScreen.clear();  // extra platforms persist: the game object (ctor at 0x33cc90) lives for the whole app session
    g_peakClimbWorldY   = 0.0f;
    g_lives             = kMaxLives;
    g_lifeRecoverTarget = 0.0f;
    g_peakScore         = 0.0f;
    g_invulnTimer    = 0.0f;
    g_damageFlash    = 0.0f;
    g_scrollingDown  = false;
    g_trackingFall   = false;
    g_fallStartWorld = 0.0f;
    g_gameOverArmed  = false;
    g_runEnded       = false;
    orig_resetLevel(game);
}

#ifdef DJ_DIAG
// Logs every collectible handed back to the manager, with the caller, to find who removes coins.
using RecycleFn = void (*)(void* mgr, void* obj);
static RecycleFn orig_recycleCollectible = nullptr;
static void hook_recycleCollectible(void* mgr, void* obj) {
    uintptr_t caller = reinterpret_cast<uintptr_t>(__builtin_return_address(0)) - g_base;
    if (obj) {
        int k = special_get_kind(obj);
        long pfree = -1;
        if (k >= 0 && k <= 16) {
            uint8_t* pool = static_cast<uint8_t*>(mgr) + 24 * k;
            pfree = static_cast<long>(*reinterpret_cast<void***>(pool + 8) - *reinterpret_cast<void***>(pool));
        }
        __android_log_print(ANDROID_LOG_INFO, "DJDiag", "RECYCLE caller=0x%lx kind=%d y=%.1f obj=%p poolfree=%ld",
                            static_cast<unsigned long>(caller), k, special_get_y(obj), obj, pfree);
    }
    orig_recycleCollectible(mgr, obj);
}
#endif

// The free list a game+0x7638 special returns to when culled ({begin, end} pointers), or null
// when it is not one we keep below the screen: spike/icicle platforms (kind 8), hazards (kind 9)
// and collectibles (per-kind pools in the collectible manager).
static uint8_t* special_free_list(void* game, void* s) {
    int kind = special_get_kind(s);
    if (kind == 8) return static_cast<uint8_t*>(game) + offsets::kSpikePlatPool;
    if (kind == 9) return static_cast<uint8_t*>(game) + offsets::kHazardPool;
    if (kind >= 0 && kind <= 12 && fn_asCollectible(s))
        return static_cast<uint8_t*>(game) + offsets::kCollectibleManager + 24 * kind;
    return nullptr;
}

// Spawners pop these free lists without an empty check, so leave headroom in them.
static bool free_list_has_headroom(uint8_t* pool) {
    void** b = *reinterpret_cast<void***>(pool);
    void** e = *reinterpret_cast<void***>(pool + 8);
    return (e - b) >= kCollectiblePoolMinFree;
}

// Collectibles standing on `plat`, written to out[0..max) (count returned). Platform +0x40 holds
// a bonus, a single collectible, or a MultiObjectProxy (kind 10, e.g. an Easter egg with a coin)
// whose children vector sits at +0x10/+0x18. Only children still in the specials list count.
static int platform_coins(void* game, void* plat, void** out, int max) {
    void* att = field<void*>(plat, 0x40);
    if (!att || max <= 0) return 0;
    if (*reinterpret_cast<void**>(att) == reinterpret_cast<void*>(g_base + offsets::kMultiObjectProxyVtbl)) {
        int n = 0;
        void** b = field<void**>(att, 0x10);
        void** e = field<void**>(att, 0x18);
        for (void** it = b; it < e && n < max; ++it) {
            void* c = *it;
            if (c && list_contains(game, offsets::kSpecialsBegin, offsets::kSpecialsEnd, c) &&
                fn_asCollectible(c)) out[n++] = c;
        }
        return n;
    }
    if (list_contains(game, offsets::kSpecialsBegin, offsets::kSpecialsEnd, att) && fn_asCollectible(att)) {
        out[0] = att;
        return 1;
    }
    return 0;
}

static void hook_cullOffscreen(void* game) {
    if (g_scrollingDown) {
        return;
    }

    ensure_pool_headroom(game);

    void* protected_plat = field<void*>(game, offsets::kProtectedPlatform);
    float cur_world_y = field<float>(game, offsets::kWorldY);

    // Platforms carrying a bonus (spring, propeller, ...) stay alive below the screen together
    // with their item, down to kPlatformParkMargin. Vanilla cull only inspects the lowest platform
    // and stops at the first one on screen, so take them out of the list across orig_cullOffscreen
    // and put them back afterwards. Past the margin, strip the item and save the bare platform.
    // The same goes for platforms carrying a coin: vanilla cull knocks the coin loose (it tumbles
    // away under gravity) before recycling the platform. Keep such a platform together with its coin.
    void* parked[64];
    int n_parked = 0;
    void* coin_plats[64];  // parked platforms carrying coins/eggs, one entry per collectible
    void* plat_coins[64];
    int n_coin_plats = 0;
    {
        auto*& pb = field<void**>(game, offsets::kPlatformsBegin);
        auto*& pe = field<void**>(game, offsets::kPlatformsEnd);
        ptrdiff_t n_bonus = field<void**>(game, offsets::kBonusesEnd) - field<void**>(game, offsets::kBonusesBegin);
        void** dst = pb;
        for (void** it = pb; it < pe; ++it) {
            void* p = *it;
            float py = p ? field<float>(p, offsets::kPlatY) : 0.0f;
            void* riding = (p && p != protected_plat && py < -6.0f) ? platform_bonus(game, p) : nullptr;
            if (riding) {
                // Bonus shield below caps at 24 active bonuses; park only when the item is shielded too.
                if (py >= -kPlatformParkMargin && n_bonus < 24 && n_parked < 64) {
                    parked[n_parked++] = p;
                    continue;
                }
                strip_bonus(game, p, riding);
                n_bonus -= 1;
            } else if (p && p != protected_plat && py < -6.0f && py >= -kPlatformParkMargin &&
                       n_parked < 64) {
                void* coins[8];
                int nc = platform_coins(game, p, coins, n_coin_plats + 8 <= 64 ? 8 : 64 - n_coin_plats);
                bool ok = nc > 0;
                for (int k = 0; k < nc && ok; ++k) {
                    uint8_t* pool = special_free_list(game, coins[k]);
                    ok = pool && free_list_has_headroom(pool);
                }
                if (ok) {
                    for (int k = 0; k < nc; ++k) {
                        coin_plats[n_coin_plats] = p;
                        plat_coins[n_coin_plats++] = coins[k];
                    }
                    parked[n_parked++] = p;
                    continue;
                }
            }
            *dst++ = p;
        }
        pe = dst;
    }

    void** begin = field<void**>(game, offsets::kPlatformsBegin);
    void** end   = field<void**>(game, offsets::kPlatformsEnd);
    // Below-screen platforms to remember for the way back down. Vanilla cull removes them only
    // from the bottom of the list, so one further up can sit below the screen for several frames
    // (or fall through it after breaking); record each one once, when the cull really removes it.
    struct CullCandidate { void* plat; SavedPlatform sp; };
    CullCandidate cand[64];
    int n_cand = 0;
    for (void** it = begin; it < end && n_cand < 64; ++it) {
        void* p = *it;
        if (!p || p == protected_plat) continue;
        float py = field<float>(p, offsets::kPlatY);
        if (py >= -6.0f) continue;

        int type = field<int>(p, offsets::kPlatType);
        int broken = field<int>(p, offsets::kPlatBroken);
        if (type == 2 && broken != 0) continue;
        if (type == 3 && field<int>(p, 0x5c) != 0) continue; // don't save already-used single-use platforms

        CullCandidate& c = cand[n_cand++];
        c.plat         = p;
        c.sp.worldY    = cur_world_y + py;
        c.sp.x         = field<float>(p, offsets::kPlatX);
        c.sp.type      = type;
        c.sp.moveMode  = field<int>(p, offsets::kPlatMoveMode);
        c.sp.moveSpeed = field<float>(p, offsets::kPlatMoveSpeed);
    }

    // Keep bonuses, alive monsters, UFOs, and black holes persistent below the screen
    // (up to -kEntityPersistMargin) so they remain underneath if the player falls back down.
    // Temporarily shift preserved items by +5000 across orig_cullOffscreen so vanilla skips them,
    // and explicitly recycle items that have fallen past -kEntityPersistMargin.
    // Note: entity pools start empty (allocated on demand), so cap by active count, never pool_free!
    constexpr float kShieldShift = 5000.0f;
    struct ShieldedY { float* ptr; };
    ShieldedY shielded[128];
    int n_shielded = 0;

    auto shield_list = [&](size_t begin_off, size_t end_off, size_t y_off,
                           ptrdiff_t max_active, bool check_alive_6d) {
        void** b = field<void**>(game, begin_off);
        void** e = field<void**>(game, end_off);
        if ((e - b) >= max_active) return;
        for (void** it = b; it < e && n_shielded < 128; ++it) {
            void* item = *it;
            if (!item) continue;
            if (check_alive_6d && field<uint8_t>(item, 0x6d) == 0) continue;
            float& y = field<float>(item, y_off);
            if (y < 0.0f && y >= -kEntityPersistMargin) {
                y += kShieldShift;
                shielded[n_shielded++].ptr = &y;
            }
        }
    };

    shield_list(offsets::kBonusesBegin,    offsets::kBonusesEnd,    0x1c, 24, false);
    shield_list(offsets::kMonstersBegin,   offsets::kMonstersEnd,   0x44, 8,  true);
    shield_list(offsets::kUFOsBegin,       offsets::kUFOsEnd,       0x20, 8,  false);
    shield_list(offsets::kBlackHolesBegin, offsets::kBlackHolesEnd, 0x04, 8,  false);

    // Coins (CollectibleObject), spike/icicle platforms (kind 8) and hazards (kind 9) live in the
    // specials list, sorted by y. Vanilla cull pops the list front while its y < 0 and returns
    // them to their free lists, so falling back down found them gone. Take collectibles of that below-screen front run
    // (down to kEntityPersistMargin) out across orig_cullOffscreen and put them back in front,
    // in their original order. The manager pools pop without an empty check, so stop parking
    // while that kind's pool would drop under kCollectiblePoolMinFree.
    void* parked_specials[48];
    int n_parked_specials = 0;
    {
        auto*& sb = field<void**>(game, offsets::kSpecialsBegin);
        auto*& se = field<void**>(game, offsets::kSpecialsEnd);
        void** run_end = sb;
        while (run_end < se && *run_end && special_get_y(*run_end) < 0.0f) ++run_end;
        // Prefer the collectibles nearest the screen: walk the run top-down.
        bool keep[48] = {};
        int run_len = static_cast<int>(run_end - sb);
        if (run_len > 48) run_len = 48;  // only the top 48 of an unusually long run are candidates
        void** run_begin = run_end - run_len;
        for (int i = run_len - 1; i >= 0; --i) {
            void* s = run_begin[i];
            // A coin on a parked platform always stays with it (its free list was checked above).
            if (std::find(plat_coins, plat_coins + n_coin_plats, s) != plat_coins + n_coin_plats) {
                keep[i] = true;
                continue;
            }
            if (special_get_y(s) < -kEntityPersistMargin) continue;
            uint8_t* pool = special_free_list(game, s);
            if (pool && free_list_has_headroom(pool)) keep[i] = true;
        }
        void** dst = run_begin;
        for (int i = 0; i < run_len; ++i) {
            if (keep[i]) parked_specials[n_parked_specials++] = run_begin[i];
            else *dst++ = run_begin[i];
        }
        if (n_parked_specials) {
            std::memmove(dst, run_end, static_cast<size_t>(se - run_end) * sizeof(void*));
            se = dst + (se - run_end);
        }
        // A below-screen coin left out (past the 48 candidates) goes back to its pool now; unlink
        // it so its parked platform never knocks a recycled object loose later.
        for (int j = 0; j < n_coin_plats; ++j) {
            void* c = plat_coins[j];
            if (special_get_y(c) < 0.0f &&
                std::find(parked_specials, parked_specials + n_parked_specials, c) ==
                    parked_specials + n_parked_specials) {
                field<void*>(coin_plats[j], 0x40) = nullptr;
            }
        }
    }

#ifdef DJ_DIAG
    // Egg/coin attachment trace: once per object as it nears the bottom, who carries it.
    static void* s_seen[64]; static int s_seenN = 0;
    static void* s_tumbled[64]; static int s_tumN = 0;
    auto diag_scan = [&](const char* tag, bool tumble_only) {
        void** sb = field<void**>(game, offsets::kSpecialsBegin);
        void** se = field<void**>(game, offsets::kSpecialsEnd);
        auto log_obj = [&](void* s) {
            int k = special_get_kind(s);
            if (k < 0 || k > 16 || !fn_asCollectible(s)) return;
            float y = special_get_y(s);
            uint8_t tum = field<uint8_t>(s, 0x68);
            bool seen = std::find(s_seen, s_seen + s_seenN, s) != s_seen + s_seenN;
            bool tseen = std::find(s_tumbled, s_tumbled + s_tumN, s) != s_tumbled + s_tumN;
            if (tumble_only) {
                if (!tum || tseen) return;
                s_tumbled[s_tumN++ % 64] = s; if (s_tumN >= 64) s_tumN = 0;
            } else {
                if (y > 40.0f || seen) return;
                s_seen[s_seenN++ % 64] = s; if (s_seenN >= 64) s_seenN = 0;
            }
            void* owner = nullptr; int where = 0;
            for (void** it = field<void**>(game, offsets::kPlatformsBegin); it < field<void**>(game, offsets::kPlatformsEnd); ++it)
                if (*it && field<void*>(*it, 0x40) == s) { owner = *it; where = 1; break; }
            if (!owner) for (int i = 0; i < n_parked; ++i) if (field<void*>(parked[i], 0x40) == s) { owner = parked[i]; where = 2; break; }
            bool sp = std::find(parked_specials, parked_specials + n_parked_specials, s) != parked_specials + n_parked_specials;
            __android_log_print(ANDROID_LOG_INFO, "DJDiag",
                "%s kind=%d y=%.1f tum=%d sp=%d owner=%p where=%d oy=%.1f otype=%d prot=%d",
                tag, k, y, tum, sp ? 1 : 0, owner, where,
                owner ? field<float>(owner, offsets::kPlatY) : 0.0f,
                owner ? field<int>(owner, offsets::kPlatType) : -1,
                owner == protected_plat ? 1 : 0);
        };
        for (void** it = sb; it < se; ++it) if (*it) log_obj(*it);
        for (int i = 0; i < n_parked_specials; ++i) log_obj(parked_specials[i]);
    };
    {
        static void* s_attSeen[32]; static int s_attN = 0;
        for (void** it = field<void**>(game, offsets::kPlatformsBegin); it < field<void**>(game, offsets::kPlatformsEnd); ++it) {
            void* p = *it;
            if (!p || field<float>(p, offsets::kPlatY) > 20.0f) continue;
            void* att = field<void*>(p, 0x40);
            if (!att) continue;
            if (std::find(s_attSeen, s_attSeen + 32, att) != s_attSeen + 32) continue;
            s_attSeen[s_attN++ % 32] = att; if (s_attN >= 32) s_attN = 0;
            uintptr_t vt = reinterpret_cast<uintptr_t>(*reinterpret_cast<void**>(att)) - g_base;
            bool insp = list_contains(game, offsets::kSpecialsBegin, offsets::kSpecialsEnd, att);
            bool inb = list_contains(game, offsets::kBonusesBegin, offsets::kBonusesEnd, att);
            char buf[256]; int n = 0;
            for (int off = 0; off < 0x140 && n < 200; off += 8) {
                void* q = field<void*>(att, off);
                if (q && list_contains(game, offsets::kSpecialsBegin, offsets::kSpecialsEnd, q))
                    n += snprintf(buf + n, sizeof(buf) - n, " +0x%x->k%d", off, special_get_kind(q));
            }
            buf[n] = 0;
            __android_log_print(ANDROID_LOG_INFO, "DJDiag", "ATT plat=%p py=%.1f ptype=%d att=%p vt=0x%lx insp=%d inb=%d kind=%d refs:%s",
                p, field<float>(p, offsets::kPlatY), field<int>(p, offsets::kPlatType), att,
                static_cast<unsigned long>(vt), insp, inb, insp ? special_get_kind(att) : -1, buf);
        }
    }
    diag_scan("NEAR", false);
    diag_scan("TUMBLE_PRE", true);
#endif
    orig_cullOffscreen(game);

#ifdef DJ_DIAG
    diag_scan("TUMBLE_POST", true);
#endif

    for (int i = 0; i < n_cand; ++i) {
        if (list_contains(game, offsets::kPlatformsBegin, offsets::kPlatformsEnd, cand[i].plat)) continue;
        const SavedPlatform& sp = cand[i].sp;
        // Insert in sorted ascending worldY order (avoiding near-duplicate entries)
        auto ins = std::lower_bound(
            g_belowScreen.begin(), g_belowScreen.end(), sp.worldY,
            [](const SavedPlatform& a, float wy) { return a.worldY < wy; });
        bool dup = (ins != g_belowScreen.end() &&
                    std::fabs(ins->worldY - sp.worldY) < 2.0f && std::fabs(ins->x - sp.x) < 4.0f) ||
                   (ins != g_belowScreen.begin() &&
                    std::fabs((ins - 1)->worldY - sp.worldY) < 2.0f && std::fabs((ins - 1)->x - sp.x) < 4.0f);
        if (!dup) g_belowScreen.insert(ins, sp);
#ifdef DJ_DIAG
        diag_ev(dup ? 'd' : 'S', sp.type, sp.x, sp.worldY, sp.worldY - cur_world_y, cur_world_y, cand[i].plat);
#endif
    }

    if (n_parked_specials) {
        // Slots were freed above and the cull only shrinks the list, so this never overflows.
        auto*& sb = field<void**>(game, offsets::kSpecialsBegin);
        auto*& se = field<void**>(game, offsets::kSpecialsEnd);
        std::memmove(sb + n_parked_specials, sb, static_cast<size_t>(se - sb) * sizeof(void*));
        std::memcpy(sb, parked_specials, static_cast<size_t>(n_parked_specials) * sizeof(void*));
        se += n_parked_specials;
    }

    for (int i = 0; i < n_shielded; ++i) {
        *shielded[i].ptr -= kShieldShift;
    }
    for (int i = 0; i < n_parked; ++i) {
        insert_platform_sorted(game, parked[i]);  // slots were freed above, so this never overflows
    }
#ifdef DJ_DIAG
    static int s_lastParked = -1;
    if (n_parked != s_lastParked) {
        s_lastParked = n_parked;
        __android_log_print(ANDROID_LOG_INFO, "DJDiag", "PARK n=%d poolfree=%d saved=%d", n_parked,
                            (int)(field<void**>(game, offsets::kPoolEnd) - field<void**>(game, offsets::kPoolBegin)),
                            (int)g_belowScreen.size());
    }
    static int s_frame = 0;
    if (n_parked_specials && (++s_frame % 10) == 0) {
        __android_log_print(ANDROID_LOG_INFO, "DJDiag", "TRACK worldY=%.1f parked0_y=%.1f n=%d",
                            field<float>(game, offsets::kWorldY), special_get_y(parked_specials[0]),
                            n_parked_specials);
    }
    static int s_lastSpecParked = -1;
    if (n_parked_specials != s_lastSpecParked) {
        s_lastSpecParked = n_parked_specials;
        void** sb = field<void**>(game, offsets::kSpecialsBegin);
        void** se = field<void**>(game, offsets::kSpecialsEnd);
        __android_log_print(ANDROID_LOG_INFO, "DJDiag", "SPECPARK n=%d specials=%d front_y=%.1f front_kind=%d",
                            n_parked_specials, (int)(se - sb),
                            (se > sb && *sb) ? special_get_y(*sb) : 0.0f,
                            (se > sb && *sb) ? special_get_kind(*sb) : -1);
    }
#endif

#ifdef DJ_DIAG
    {
        static int s_dumps = 0;
        static int s_cool = 0;
        if (s_cool > 0) --s_cool;
        void** b = field<void**>(game, offsets::kPlatformsBegin);
        void** e = field<void**>(game, offsets::kPlatformsEnd);
        int hits = 0;
        for (void** i = b; i < e; ++i) {
            if (!*i) continue;
            for (void** j = i + 1; j < e; ++j) {
                if (!*j) continue;
                float dy = std::fabs(field<float>(*i, offsets::kPlatY) - field<float>(*j, offsets::kPlatY));
                float dx = std::fabs(field<float>(*i, offsets::kPlatX) - field<float>(*j, offsets::kPlatX));
                if (dy < 10.0f && dx < 20.0f) {
                    if (s_cool == 0 && hits < 12) {
                        __android_log_print(ANDROID_LOG_INFO, "DJDiag",
                            "OVERLAP a=%p t=%d x=%.1f y=%.1f br=%d u5c=%d mm=%d | b=%p t=%d x=%.1f y=%.1f br=%d u5c=%d mm=%d wnow=%.1f",
                            *i, field<int>(*i, offsets::kPlatType), field<float>(*i, offsets::kPlatX), field<float>(*i, offsets::kPlatY),
                            field<int>(*i, offsets::kPlatBroken), field<int>(*i, 0x5c), field<int>(*i, offsets::kPlatMoveMode),
                            *j, field<int>(*j, offsets::kPlatType), field<float>(*j, offsets::kPlatX), field<float>(*j, offsets::kPlatY),
                            field<int>(*j, offsets::kPlatBroken), field<int>(*j, 0x5c), field<int>(*j, offsets::kPlatMoveMode),
                            cur_world_y);
                    }
                    ++hits;
                }
            }
        }
        if (hits && s_cool == 0) {
            if (s_dumps < 3) { ++s_dumps; diag_dump_ring(); }
            s_cool = 300;
        }
    }
#endif

    // Explicitly recycle any preserved entities that fell beyond -kEntityPersistMargin
    {
        auto*& b_begin = field<void**>(game, offsets::kBonusesBegin);
        auto*& b_end   = field<void**>(game, offsets::kBonusesEnd);
        void** dst = b_begin;
        for (void** it = b_begin; it < b_end; ++it) {
            void* item = *it;
            if (item && field<float>(item, 0x1c) < -kEntityPersistMargin) {
                fn_recycleBonus(game, item);
            } else {
                *dst++ = item;
            }
        }
        b_end = dst;
    }
    {
        auto*& m_begin = field<void**>(game, offsets::kMonstersBegin);
        auto*& m_end   = field<void**>(game, offsets::kMonstersEnd);
        void** dst = m_begin;
        for (void** it = m_begin; it < m_end; ++it) {
            void* item = *it;
            if (item && field<float>(item, 0x44) < -kEntityPersistMargin) {
                if (field<uint8_t>(item, 0x6d) != 0) {
                    int& cnt = field<int>(game, offsets::kActiveMonsterCount);
                    if (cnt > 0) cnt -= 1;
                }
                fn_recycleMonster(game, item);
            } else {
                *dst++ = item;
            }
        }
        m_end = dst;
    }
    {
        auto*& u_begin = field<void**>(game, offsets::kUFOsBegin);
        auto*& u_end   = field<void**>(game, offsets::kUFOsEnd);
        void** dst = u_begin;
        for (void** it = u_begin; it < u_end; ++it) {
            void* item = *it;
            if (item && field<float>(item, 0x20) < -kEntityPersistMargin) {
                int& cnt = field<int>(game, offsets::kActiveUFOCount);
                if (cnt > 0) cnt -= 1;
                fn_recycleUFO(game, item);
            } else {
                *dst++ = item;
            }
        }
        u_end = dst;
    }
    {
        auto*& bh_begin = field<void**>(game, offsets::kBlackHolesBegin);
        auto*& bh_end   = field<void**>(game, offsets::kBlackHolesEnd);
        auto*& bh_pend  = field<void**>(game, offsets::kBlackHolePoolEnd);
        auto*& bh_pcap  = field<void**>(game, offsets::kBlackHolePoolCap);
        void** dst = bh_begin;
        for (void** it = bh_begin; it < bh_end; ++it) {
            void* item = *it;
            if (item && field<float>(item, 0x04) < -kEntityPersistMargin && bh_pend < bh_pcap) {
                *bh_pend++ = item;
            } else {
                *dst++ = item;
            }
        }
        bh_end = dst;
    }
}

static void hook_updateGameplay(void* game) {
    float dt = field<float>(game, offsets::kDt);
    if (dt <= 0.0f || dt > 0.25f) dt = 1.0f / 60.0f;

    if (g_invulnTimer > 0.0f) g_invulnTimer = std::max(0.0f, g_invulnTimer - dt);
    if (g_damageFlash > 0.0f) g_damageFlash = std::max(0.0f, g_damageFlash - dt);

    int phase        = field<int>(game, offsets::kPhase);
    int is_playing   = field<int>(game, offsets::kIsPlaying);
    int falling_dead = field<int>(game, offsets::kIsFallingDead);
    int black_hole   = field<int>(game, offsets::kIsBlackHole);
    int hit_hazard   = field<int>(game, offsets::kIsHitMonsterDizzy) |
                       field<int>(game, offsets::kIsAbductedUFO) |
                       field<int>(game, offsets::kIsHitOtherHazard);

    // Vanilla revive: the run that triggerGameOver ended is playing again. Give back one life
    // (it regenerates like any other) so Endless Fall resumes instead of staying disarmed.
    if (g_runEnded && phase == 6 && falling_dead == 0 && black_hole == 0 && hit_hazard == 0) {
        g_runEnded          = false;
        g_gameOverArmed     = false;
        g_lives             = std::max(g_lives, 1);
        g_lifeRecoverTarget = std::max(0.0f, field<float>(game, offsets::kScore)) +
                              static_cast<float>(kLifeRecoverStep);
        g_invulnTimer       = kInvulnDuration;
        g_trackingFall      = false;
        LOGI("Revive detected (phase 6 after game over) -> lives=%d, Endless Fall re-armed", g_lives);
    }

    if (phase == 6 && is_playing == 1 && falling_dead == 0 && black_hole == 0 &&
        hit_hazard == 0 && g_lives > 0 && !g_gameOverArmed) {
        float& dy = field<float>(game, offsets::kDoodlerY);
        float& vy = field<float>(game, offsets::kDoodlerVy);
        float& wy = field<float>(game, offsets::kWorldY);

        if (dy < kLowerScrollY && vy < 0.0f && wy > 0.0f) {
            float want_down = kLowerScrollY - dy;
            float scroll_down = std::min(want_down, wy);
            if (scroll_down > 0.0f) {
                dy += scroll_down;
                scroll_down_with_history(game, scroll_down);
            }
        }

        if (wy <= 1.0f && dy < kFloorBounceY && vy < 0.0f) {
            if (g_trackingFall) {
                float fall_dist = g_fallStartWorld - (wy + dy);
                g_trackingFall = false;
                if (fall_dist > kFallDamage2LifeDist) {
                    apply_fall_damage(game, 2);
                } else if (fall_dist > kFallDamage1LifeDist) {
                    apply_fall_damage(game, 1);
                }
            }
            if (g_lives > 0 && !g_gameOverArmed) {
                dy = kFloorBounceY;
                vy = kNormalJumpVy;
                field<int>(game, offsets::kIsFalling) = 0;
            }
        }
    }

    orig_updateGameplay(game);

    sync_ambient_hazard_sounds(game);

    if (field<int>(game, offsets::kPhase) == 6 &&
        field<int>(game, offsets::kIsPlaying) == 1 &&
        field<int>(game, offsets::kIsFallingDead) == 0 &&
        field<int>(game, offsets::kIsBlackHole) == 0 &&
        !g_gameOverArmed) {
        ensure_reachable_gaps(game);
    }

    float& score = field<float>(game, offsets::kScore);
    if (score < 0.0f) score = 0.0f;
    if (score > g_peakScore) g_peakScore = score;
    if (g_lives > 0 && g_lives < kMaxLives && score >= g_lifeRecoverTarget) {
        g_lives += 1;
        LOGI("Life recovered after +%d clean climb (score=%.0f, lives=%d)",
             kLifeRecoverStep, score, g_lives);
        if (g_lives < kMaxLives) {
            g_lifeRecoverTarget = score + static_cast<float>(kLifeRecoverStep);
        }
    }

    if (field<int>(game, offsets::kPhase) == 6 &&
        field<int>(game, offsets::kIsPlaying) == 1 &&
        field<int>(game, offsets::kIsFallingDead) == 0 &&
        field<int>(game, offsets::kIsBlackHole) == 0 &&
        !g_gameOverArmed) {
        float dy = field<float>(game, offsets::kDoodlerY);
        float vy = field<float>(game, offsets::kDoodlerVy);
        float wy = field<float>(game, offsets::kWorldY);

        if (vy < 0.0f) {
            if (!g_trackingFall) {
                g_trackingFall = true;
                g_fallStartWorld = wy + dy;
            }
        } else if (vy > 0.0f && g_trackingFall) {
            float fall_dist = g_fallStartWorld - (wy + dy);
            g_trackingFall = false;
            if (fall_dist > kFallDamage2LifeDist) {
                apply_fall_damage(game, 2);
            } else if (fall_dist > kFallDamage1LifeDist) {
                apply_fall_damage(game, 1);
            }
        }
    }
}

static void hook_checkCollisions(void* game) {
    int prev_monster    = field<int>(game, offsets::kIsHitMonsterDizzy);
    int prev_ufo        = field<int>(game, offsets::kIsAbductedUFO);
    int prev_other      = field<int>(game, offsets::kIsHitOtherHazard);
    int prev_coll_en    = field<int>(game, 0x7498);
    int prev_8670       = field<int>(game, 0x8670);
    int prev_8678       = field<int>(game, 0x8678);
    int prev_96a8       = field<int>(game, 0x96a8);

    orig_checkCollisions(game);

    if (field<int>(game, offsets::kIsBlackHole) != 0) {
        return;
    }

    int now_monster = field<int>(game, offsets::kIsHitMonsterDizzy);
    int now_ufo     = field<int>(game, offsets::kIsAbductedUFO);
    int now_other   = field<int>(game, offsets::kIsHitOtherHazard);

    bool new_hit = (prev_monster == 0 && now_monster != 0) ||
                   (prev_ufo     == 0 && now_ufo     != 0) ||
                   (prev_other   == 0 && now_other   != 0);

    if (!new_hit) return;

    auto cancel_ko = [&]() {
        field<int>(game, offsets::kIsHitMonsterDizzy) = 0;
        field<int>(game, offsets::kIsAbductedUFO)     = 0;
        field<int>(game, offsets::kIsHitOtherHazard)  = 0;
        field<int>(game, offsets::kDeathAnimState)    = 0;
        field<int>(game, offsets::kIsFallingDead)     = 0;
        field<int>(game, offsets::kIsPlaying)         = 1;
        // Push the Doodler back downward away from the monster/UFO instead of phasing through it
        float& dy = field<float>(game, offsets::kDoodlerY);
        float& vy = field<float>(game, offsets::kDoodlerVy);
        dy = std::max(kFloorBounceY, dy - kMonsterKnockbackDy);
        vy = std::min(vy, kMonsterKnockbackVy);
        field<int>(game, offsets::kIsFalling) = 1;
        field<int>(game, 0x7498) = (prev_coll_en != 0) ? prev_coll_en : 1; // re-enable collisions!
        field<int>(game, 0x8670) = prev_8670;
        field<int>(game, 0x8678) = prev_8678;
        field<int>(game, 0x96a8) = prev_96a8;
        field<int>(game, 0x74a4) = 0;
        field<void*>(game, 0x74b0) = nullptr;
        field<int>(game, 0x8eb8) = 0;
        field<int>(game, 0x9140) = 0;
        field<int>(game, 0x95e0) = 0;
        field<int>(game, 0x95e4) = 0;
        field<float>(game, 0x790c) = 0.0f;
        g_trackingFall = false;
    };

    if (g_invulnTimer > 0.0f) {
        cancel_ko();
        return;
    }

    g_lives = std::max(0, g_lives - 1);
    g_damageFlash = 0.6f;
    LOGI("Monster/UFO hit -> -1 life (remaining: %d)", g_lives);

    if (g_lives > 0) {
        float cur_score = std::max(0.0f, field<float>(game, offsets::kScore));
        g_lifeRecoverTarget = cur_score + static_cast<float>(kLifeRecoverStep);
        g_invulnTimer = kInvulnDuration;
        cancel_ko();
    } else {
        // Out of lives: disarm Endless Fall immediately so vanilla KO ends the run right away
        g_gameOverArmed = true;
    }
}

static void hook_triggerGameOver(void* game) {
    float& score = field<float>(game, offsets::kScore);
    if (g_peakScore > score) {
        score = g_peakScore;
    }
    orig_triggerGameOver(game);
    g_runEnded = true;
    LOGI("Game over (phase=%d, lives=%d)", field<int>(game, offsets::kPhase), g_lives);
}

// The Doodler is drawn by renderWorld through drawSprite from a few call sites that pick the
// sprite by theme, costume and pose (base set at game+0x70c0, costume table at game+0x9010).
// Remember the sprite it actually drew so the lives HUD shows the same skin.
using DrawSpriteFn = void (*)(const void*, int, int, float, float);
static DrawSpriteFn orig_drawSprite = nullptr;
static const uintptr_t kDoodlerDrawReturns[] = {0x308480, 0x3094ec, 0x309880, 0x30bc94, 0x30bce0};
static void hook_drawSprite(const void* sprite, int a, int flip, float x, float y) {
    uintptr_t rva = reinterpret_cast<uintptr_t>(__builtin_return_address(0)) - g_base;
    for (uintptr_t r : kDoodlerDrawReturns) {
        if (rva == r) { g_doodlerSprite = sprite; break; }
    }
#ifdef DJ_DIAG
    if (rva >= 0x305d20 && rva < 0x30bebc) {
        static uintptr_t seen[256];
        static int n_seen = 0;
        uintptr_t key = (rva << 24) ^ (reinterpret_cast<uintptr_t>(sprite) & 0xffffff);
        bool found = false;
        for (int i = 0; i < n_seen; ++i) if (seen[i] == key) { found = true; break; }
        if (!found && n_seen < 256 && sprite) {
            seen[n_seen++] = key;
            const auto* p = static_cast<const uint8_t*>(sprite);
            __android_log_print(ANDROID_LOG_INFO, "DJDiag", "DOODLER caller=0x%lx sprite=%p tex=%u hw=%.1f hh=%.1f",
                                (unsigned long)rva, sprite, *reinterpret_cast<const unsigned*>(p),
                                *reinterpret_cast<const float*>(p + 0x28), *reinterpret_cast<const float*>(p + 0x2c));
        }
    }
#endif
    orig_drawSprite(sprite, a, flip, x, y);
}

static void hook_renderHUD(void* game, int flag) {
    // The vanilla score is height based and drops while Endless Fall scrolls back down.
    // Show the run's peak instead: vanilla renderHUD prints game+0x740 (read at 0x30e450),
    // so swap it in only for the draw and restore the live value for game logic.
    float& score = field<float>(game, offsets::kScore);
    const float live_score = score;
    if (g_peakScore > score) score = g_peakScore;
    orig_renderHUD(game, flag);
    score = live_score;

    int phase = field<int>(game, offsets::kPhase);
    if (phase == 6 || phase == 10) {
        float* rect = field<float*>(game, offsets::kScreenRectPtr);
        float screen_left  = rect ? rect[0] : 0.0f;
        float screen_width = rect ? rect[2] : 320.0f;
        float screen_h     = fn_getScreenHeight ? fn_getScreenHeight() : 533.0f;
        float top_inset    = fn_getTopInset ? fn_getTopInset() : 0.0f;

        // Active theme's Doodler sprite table at game+0x9010 ([row*4 + dir], dir=1 facing right)
        void** sprite_table = field<void**>(game, 0x9010);
        const void* doodler_sprite = nullptr;
        if (sprite_table) {
            doodler_sprite = sprite_table[1] ? sprite_table[1] : sprite_table[0];
        }
        if (!doodler_sprite) doodler_sprite = field<void*>(game, 0x70c0);
        if (g_doodlerSprite) doodler_sprite = g_doodlerSprite;  // what renderWorld actually drew this frame

        hud_draw::render_overlay(
            g_lives, kMaxLives,
            screen_left, screen_width, screen_h, top_inset,
            g_invulnTimer, g_damageFlash, doodler_sprite, g_extraX);
    }
}

// ============================================================================
// 5. Foldable / Wide Screen Seamless Cylindrical Wrap-Around View hooks
// ============================================================================
static void hook_setupScreen(int pixelW, int pixelH) {
    orig_setupScreen(pixelW, pixelH);

    if (pixelW <= 0 || pixelH <= 0) {
        g_extraX = 0.0f;
        g_fullW  = 320.0f;
        return;
    }

    float aspect = static_cast<float>(pixelH) / static_cast<float>(pixelW);
    if (aspect < kFoldableMinAspect) {
        g_targetH = kFoldableTargetH;
        g_fullW   = g_targetH * (static_cast<float>(pixelW) / static_cast<float>(pixelH));
        g_extraX  = (g_fullW - 320.0f) * 0.5f;

        void* metrics = reinterpret_cast<void*>(g_base + offsets::kScreenMetrics);
        // Keep logical playfield & UI rect at [0, 0, 320, g_targetH] so wrap physics and menus
        // stay centered and unclipped with full vertical visibility.
        field<float>(metrics, 0x0c) = g_targetH;
        field<float>(metrics, 0x1c) = g_targetH;

        if (fn_setAspectRatio)   fn_setAspectRatio(g_targetH / 320.0f);
        if (fn_setLogicalWidth)  fn_setLogicalWidth(320.0f);
        if (fn_setLogicalHeight) fn_setLogicalHeight(g_targetH);
        if (fn_setScaleX)        fn_setScaleX(static_cast<float>(pixelW) / g_fullW);
        if (fn_setScaleY)        fn_setScaleY(static_cast<float>(pixelH) / g_targetH);

        LOGI("Foldable view active: %dx%d (aspect=%.2f) -> logical 320x%.0f, fullW=%.1f, extraX=%.1f",
             pixelW, pixelH, aspect, g_targetH, g_fullW, g_extraX);
    } else {
        g_extraX  = 0.0f;
        g_fullW   = 320.0f;
        g_targetH = 320.0f * aspect;
    }
}

static Vec2 hook_convertTouch(void* metrics, const Vec2* raw_px) {
    Vec2 res = orig_convertTouch(metrics, raw_px);
    if (g_extraX > 1.0f && raw_px) {
        float pixelW = field<float>(metrics, 0x20);
        if (pixelW > 0.0f) {
            res.x = raw_px->x * (g_fullW / pixelW) - g_extraX;
        }
    }
    return res;
}

static void hook_glOrthof(GLfloat left, GLfloat right, GLfloat bottom, GLfloat top,
                          GLfloat zNear, GLfloat zFar) {
    if (g_extraX > 1.0f && std::fabs(left) < 1.0f && std::fabs(right - 320.0f) < 1.0f) {
        left  -= g_extraX;
        right += g_extraX;
    }
    orig_glOrthof(left, right, bottom, top, zNear, zFar);
}

static void draw_wrap_margin_shading(float extra_x, float height) {
    GLboolean tex_enabled   = glIsEnabled(GL_TEXTURE_2D);
    GLboolean blend_enabled = glIsEnabled(GL_BLEND);

    glDisable(GL_TEXTURE_2D);
    glEnable(GL_BLEND);
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
    glEnableClientState(GL_VERTEX_ARRAY);
    glDisableClientState(GL_TEXTURE_COORD_ARRAY);

    // Subtle darkening on wrapped side panels so the active 0..320 playfield reads clearly
    hud_draw::draw_rect(-extra_x, 0.0f, extra_x, height, 0.0f, 0.0f, 0.0f, 0.14f);
    hud_draw::draw_rect(320.0f,   0.0f, extra_x, height, 0.0f, 0.0f, 0.0f, 0.14f);

    // Thin subtle seam lines at x = 0 and x = 320
    hud_draw::draw_rect(-0.75f,   0.0f, 1.5f, height, 0.0f, 0.0f, 0.0f, 0.22f);
    hud_draw::draw_rect(319.25f,  0.0f, 1.5f, height, 0.0f, 0.0f, 0.0f, 0.22f);

    glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    glEnableClientState(GL_TEXTURE_COORD_ARRAY);
    if (tex_enabled) glEnable(GL_TEXTURE_2D);
    if (!blend_enabled) glDisable(GL_BLEND);
    glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
}

static void hook_renderWorld(void* game) {
    if (g_extraX <= 1.0f) {
        orig_renderWorld(game);
        return;
    }

    static bool s_in_wrap = false;
    if (s_in_wrap) {
        orig_renderWorld(game);
        return;
    }

    s_in_wrap = true;
    glMatrixMode(GL_MODELVIEW);

    // Left wrapped copy (world shifted by -320)
    glPushMatrix();
    glTranslatef(-320.0f, 0.0f, 0.0f);
    orig_renderWorld(game);
    glPopMatrix();

    // Right wrapped copy (world shifted by +320)
    glPushMatrix();
    glTranslatef(320.0f, 0.0f, 0.0f);
    orig_renderWorld(game);
    glPopMatrix();

    // Subtle shading + wrap boundary guides on the side extensions
    float h = fn_getScreenHeight ? fn_getScreenHeight() : kFoldableTargetH;
    draw_wrap_margin_shading(g_extraX, h);

    // Center active world rendered last so the real Doodler & active playfield are always on top
    orig_renderWorld(game);

    s_in_wrap = false;
}

static bool patch_got_slot(uintptr_t got_addr, void* replacement, void** out_orig) {
    uintptr_t page_sz = static_cast<uintptr_t>(sysconf(_SC_PAGESIZE));
    if (page_sz < 4096) page_sz = 4096;
    uintptr_t page_start = got_addr & ~(page_sz - 1);

    if (mprotect(reinterpret_cast<void*>(page_start), page_sz, PROT_READ | PROT_WRITE) != 0) {
        return false;
    }
    auto** slot = reinterpret_cast<void**>(got_addr);
    *out_orig = *slot;
    *slot = replacement;
    mprotect(reinterpret_cast<void*>(page_start), page_sz, PROT_READ);
    return true;
}

// ============================================================================
// 6. Constructor: load libDoodleJump_orig.so & install enabled feature hooks
// ============================================================================
__attribute__((constructor))
static void djmod_init() {
    g_orig_handle = dlopen("libDoodleJump_orig.so", RTLD_NOW | RTLD_GLOBAL);
    if (!g_orig_handle) {
        LOGE("dlopen(libDoodleJump_orig.so) failed: %s", dlerror());
        return;
    }

    for (int i = 0; i < 12; ++i) {
        g_jni_ptrs[i] = dlsym(g_orig_handle, kJniNames[i]);
        if (!g_jni_ptrs[i]) {
            LOGE("dlsym(%s) failed", kJniNames[i]);
        }
    }

    if (!g_jni_ptrs[7]) {
        LOGE("Cannot compute libDoodleJump_orig.so base address");
        return;
    }

    g_base = reinterpret_cast<uintptr_t>(g_jni_ptrs[7]) - offsets::kRunGameLoopNative;
    LOGI("libDoodleJump_orig.so base=0x%lx cfg=(endless_fall=%u, foldable_view=%u)",
         static_cast<unsigned long>(g_base), g_mod_cfg.endless_fall, g_mod_cfg.foldable_view);

    fn_scrollWorld       = reinterpret_cast<ScrollWorldFn>(g_base + offsets::kScrollWorld);
    fn_recyclePlatform   = reinterpret_cast<RecyclePlatformFn>(g_base + offsets::kRecyclePlatform);
    fn_recycleBonus      = reinterpret_cast<RecyclePlatformFn>(g_base + offsets::kRecycleBonus);
    fn_asCollectible     = reinterpret_cast<AsCollectibleFn>(g_base + offsets::kAsCollectible);
    fn_recycleMonster    = reinterpret_cast<RecyclePlatformFn>(g_base + offsets::kRecycleMonster);
    fn_recycleUFO        = reinterpret_cast<RecyclePlatformFn>(g_base + offsets::kRecycleUFO);
    fn_platformReset     = reinterpret_cast<PlatformResetFn>(g_base + offsets::kPlatformReset);
    fn_platformSetAttach = reinterpret_cast<RecyclePlatformFn>(g_base + offsets::kPlatformSetAttach);
    fn_platformSetType   = reinterpret_cast<PlatformSetTypeFn>(g_base + offsets::kPlatformSetType);
    fn_getScreenHeight   = reinterpret_cast<GetFloatFn>(g_base + offsets::kGetScreenHeight);
    fn_getTopInset       = reinterpret_cast<GetFloatFn>(g_base + offsets::kGetTopInset);
    fn_setAspectRatio    = reinterpret_cast<SetFloatFn>(g_base + offsets::kSetAspectRatio);
    fn_setLogicalWidth   = reinterpret_cast<SetFloatFn>(g_base + offsets::kSetLogicalWidth);
    fn_setLogicalHeight  = reinterpret_cast<SetFloatFn>(g_base + offsets::kSetLogicalHeight);
    fn_setScaleX         = reinterpret_cast<SetFloatFn>(g_base + offsets::kSetScaleX);
    fn_setScaleY         = reinterpret_cast<SetFloatFn>(g_base + offsets::kSetScaleY);
    fn_audioPlay         = reinterpret_cast<AudioPlayFn>(g_base + offsets::kAudioPlay);
    fn_audioStop         = reinterpret_cast<AudioStopFn>(g_base + offsets::kAudioStop);

    bool ok = true;
    if (g_mod_cfg.endless_fall != 0) {
        ok &= arm64_hook::install(reinterpret_cast<void*>(g_base + offsets::kResetLevel),      hook_resetLevel,      &orig_resetLevel);
        ok &= arm64_hook::install(reinterpret_cast<void*>(g_base + offsets::kUpdateGameplay),  hook_updateGameplay,  &orig_updateGameplay);
        ok &= arm64_hook::install(reinterpret_cast<void*>(g_base + offsets::kCullOffscreen),   hook_cullOffscreen,   &orig_cullOffscreen);
        ok &= arm64_hook::install(reinterpret_cast<void*>(g_base + offsets::kCheckCollisions), hook_checkCollisions, &orig_checkCollisions);
        ok &= arm64_hook::install(reinterpret_cast<void*>(g_base + offsets::kRenderHUD),       hook_renderHUD,       &orig_renderHUD);
        ok &= arm64_hook::install(reinterpret_cast<void*>(g_base + offsets::kDrawSprite),      hook_drawSprite,      &orig_drawSprite);
        ok &= arm64_hook::install(reinterpret_cast<void*>(g_base + offsets::kTriggerGameOver), hook_triggerGameOver, &orig_triggerGameOver);
#ifdef DJ_DIAG
        ok &= arm64_hook::install(reinterpret_cast<void*>(g_base + 0x2e66ac), hook_recycleCollectible, &orig_recycleCollectible);
#endif
    }

    if (g_mod_cfg.foldable_view != 0) {
        ok &= arm64_hook::install(reinterpret_cast<void*>(g_base + offsets::kSetupScreen),  hook_setupScreen,  &orig_setupScreen);
        ok &= arm64_hook::install(reinterpret_cast<void*>(g_base + offsets::kConvertTouch), hook_convertTouch, &orig_convertTouch);
        ok &= arm64_hook::install(reinterpret_cast<void*>(g_base + offsets::kRenderWorld),  hook_renderWorld,  &orig_renderWorld);
        ok &= patch_got_slot(g_base + offsets::kGotGlOrthof, reinterpret_cast<void*>(hook_glOrthof),
                             reinterpret_cast<void**>(&orig_glOrthof));
    }

    LOGI("DJMod hooks installed: %s", ok ? "ALL OK" : "SOME FAILED");
}
