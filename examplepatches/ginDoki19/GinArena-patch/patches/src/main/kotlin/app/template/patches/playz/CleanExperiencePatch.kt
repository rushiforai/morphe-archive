package app.template.patches.playz

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_PLAYZ_TV_26
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import app.template.patches.shared.patching.receiverRegisterOf
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.patching.removeByAndroidName
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import app.morphe.patcher.patch.rawResourcePatch

/** DEX access-flag bit for `native`; a method given a Java body must not keep it. */
private const val NATIVE_ACCESS_FLAG = 0x0100

/** The application class whose `message`/`message_url` fields drive the scrolling banner. */
private const val APP_APPLICATION = "Lcom/playz/tv/app/ProApplication;"

/** The two config-response handlers that still invoke the (now native) parser from Java. */
private const val PLAYER_ACTIVITY_CLASS = "Lcom/playz/tv/activities/PlayerActivity;"
private const val SPLASH_ACTIVITY_CLASS = "Lcom/playz/tv/activities/SplashActivity;"

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/** The app's own FCM listener; the Firebase base class is removed from the manifest. */
private const val PUSH_SERVICE = "com.playz.tv.firebase.PushService"

/**
 * Whether to strip push notifications. Mirrors the key the sibling TV apps already use, so a
 * user who learned the setting on one app finds it in the same place here.
 *
 * PlayZ ships a real FCM service (`com.playz.tv.firebase.PushService`) that the patch left
 * running: only POST_NOTIFICATIONS was ever absent from a device, and a manager posting a
 * notification is subject to that permission only on Android 13+. On 12 and below nothing
 * gated it at all. Delivery is therefore removed at the source, and the prompt that asks for
 * the permission is skipped in the same pass.
 */
internal val removePushNotificationsOption = booleanOption(
    key = "removePushNotifications",
    default = true,
    title = "Remove push notifications",
    description = "Disables FCM push notifications and skips the notification permission prompt.",
)

/**
 * Adds a package-visible static helper method to this class, unless a method with that name
 * is already present. Same shape as the TvRemote patch's `addStatic`: an immutable method is
 * built with the given frame size, materialised as mutable, filled with [smali], and registered.
 */
private fun MutableClass.addPlayZConfigHelper(
    name: String,
    parameters: List<String>,
    regs: Int,
    smali: String,
) {
    check(methods.none { it.name == name }) { "Unexpected existing config helper $name" }
    val p = parameters.map { ImmutableMethodParameter(it, emptySet(), null) }
    val m = ImmutableMethod(
        type, name, p, "V", 0x9, emptySet(), emptySet(),
        MutableMethodImplementation(regs),
    ).toMutable()
    m.addInstructions(0, smali.trimIndent())
    check(methods.add(m)) { "Could not add config helper $name" }
}

// ============================================================================
// Manifest half of push removal.
//
// Kept as a separate resource patch because the resource transformer and the
// bytecode transformer are different passes: `AndroidManifest.xml` can only be
// edited where a Document is exposed. It carries no user option of its own -
// it follows the same `removePushNotifications` key that the visible patch
// surfaces, read from the option store the patcher shares across a run.
// ============================================================================

/**
 * ABI → the single `pthread_create` call inside `libmvprotect.so`'s `JNI_OnLoad`
 * (file offset, original bytes, replacement bytes).
 *
 * MVProtect registers the app's ~60 nativised methods — the whole activity lifecycle,
 * `ProApplication`, `ed.f.v`, `SplashActivity` — from `JNI_OnLoad`, and only afterwards
 * spawns its watchdog thread. That watchdog re-verifies the (re-signed, re-dexed) package
 * at runtime and kills the process with a clean `exit(173)`: the crash-loop behind the
 * blank splash on device (Zygote "exited cleanly (173)", 162 restarts in 38 s, no FATAL
 * in logcat because the app's Crashlytics handler swallows uncaught exceptions).
 *
 * NOPing the spawn keeps registration — it runs before this call — and lets `JNI_OnLoad`
 * fall through to `return JNI_VERSION_1_6` exactly the way a failed `pthread_create`
 * already does (first argument stays a non-zero out-pointer, so the "failure" branch
 * just clears a flag and returns; verified on all four ABIs).
 *
 * Offsets were resolved per ABI from `.rela.plt`/`.got.plt` (the `pthread_create`
 * JUMP_SLOT/GOT slot) by disassembling `JNI_OnLoad`, and every site is guarded by its
 * original bytes: a mismatch fails the patch instead of corrupting the library.
 */
private class MvprotectSite(val offset: Int, val original: ByteArray, val replacement: ByteArray)

private fun hexBytes(s: String): ByteArray =
    ByteArray(s.length / 2) { s.substring(it * 2, it * 2 + 2).toInt(16).toByte() }

private val MVPROTECT_WATCHDOG_SITES = mapOf(
    "armeabi-v7a" to listOf(
        // pthread_create spawn of the watchdog thread in JNI_OnLoad.
        MvprotectSite(0x000E87A8, hexBytes("4cf102ef"), hexBytes("00bf00bf")),
        // Suicide routine entry (thumb `push {r4,r5,r7,lr}`). That function runs
        // `exit_group(173)` via the raw `svc #0` gate at 0x124e0, then `getpid`/`gettid`,
        // `tgkill(self, SIGKILL)`, `exit(173)` and a final `exit_group(173)` loop — every
        // mvprotect kill path funnels through it. Stubbing the entry to `bx lr` makes each
        // attempt a no-op that returns to the caller with stack and callee-saved registers
        // untouched (the stub replaces the first instruction, before anything is pushed).
        // The arm64 suicide is the equivalent raw-syscall routine at VA 0x23AF4 (see the
        // arm64-v8a list below); x86/x86_64 still only carry their spawn sites.
        MvprotectSite(0x000E45C, hexBytes("b0b5"), hexBytes("7047")),
        // The integrity verifier inside JNI_OnLoad's first callee (VA 0x12508) is one giant
        // function whose 11 fail-branches all converge on a shared cold block at VA 0x13dbe:
        // `bl <suicide>` — this block is the exit(173) that killed every launch (device:
        // SIGILL once the suicide entry above started returning, which proved the path).
        // Fix, two sites:
        //  1. VA 0x13dbe: replace `bl <suicide>` with `b.w` to the function's own success
        //     epilogue at VA 0x13832 (frame restore + return), so every failed check
        //     returns normally to JNI_OnLoad — which ignores the return value (verified:
        //     r0 is overwritten immediately after the call).
        //  2. VA 0x13836: the epilogue's canary compare starts with `ldr r1,[r6]`, and r6
        //     is not guaranteed to still hold the canary slot on a fail-path arrival — a
        //     stale pointer would SEGV. Replace it with `mov r1,r0` so the following
        //     `subs r0,r1,r0` always yields Z=1 and the epilogue always executes.
        // NOTE: the dead-looking padding after VA 0x13dbe is NOT code — it is encrypted
        // descriptor data the verifier decrypts at runtime (overwriting it with an inline
        // epilogue produced garbage method pointers and a SEGV in GetStaticMethodID), which
        // is why the return goes through the real epilogue instead of inline bytes there.
        MvprotectSite(0x000FDBE, hexBytes("fef74dfb"), hexBytes("fff738bd")),
        // Canary-compare family: every compiler epilogue of the shape
        //   `ldr rA,[sp/#r7 frame] ; ldr r1,[r6] ; subs rA,r1,rA ; itttt eq ; ... pop {..,pc}`
        // dereferences the guard pointer in r6, which is not reliably the canary slot on
        // every fail-path arrival (device crash: r6=0xa -> SEGV at VA 0x14586, and the same
        // shape exists at 7 more sites incl. inside JNI_OnLoad's own epilogue). Replacing the
        // guard load with `mov r1,r0` makes the compare always equal, so the epilogue always
        // returns — the cricfy-style "make the check pass" move, applied to this family.
        // All 8 sites verified structurally (saved-load; guard-load; subs; it-block ending in
        // pop {..,pc}) and each replacement round-trip-disassembles to `mov r1,r0`.
        MvprotectSite(0x000F836, hexBytes("3168"), hexBytes("0146")),
        MvprotectSite(0x00104B8, hexBytes("fdf7d0ff"), hexBytes("fdf7d1bf")),  // bl die -> b.w clean-exit (die body)
        MvprotectSite(0x000E45E, hexBytes("02af84b00025f820ad21"), hexBytes("002007b0bde8000ff0bd")),  // die body: r0=0 + verify-frame exit (0x104BC literal preserved)
       // dispatchKeyEvent: [sp,#0x2c]/[sp,#0x30] hold trampoline-frame leftovers
       // (invalid jobject -> DecodeJObject abort, crash-7 pc 0x149C4D). Keep r1
       // from the prior valid def and skip the second NewLocalRef entirely.
        MvprotectSite(0x000FEC0, hexBytes("3168"), hexBytes("0146")),
        MvprotectSite(0x0010586, hexBytes("3168"), hexBytes("0146")),
        MvprotectSite(0x0006AFFA, hexBytes("3168"), hexBytes("0146")),
        MvprotectSite(0x000E84D4, hexBytes("3168"), hexBytes("0146")),
        MvprotectSite(0x00164A22, hexBytes("3168"), hexBytes("0146")),
        MvprotectSite(0x0016580E, hexBytes("3168"), hexBytes("0146")),
        MvprotectSite(0x001DDE20, hexBytes("3168"), hexBytes("0146")),
        // Watchdog thread function entry (VA 0xecff0, `push {r4,r5,r6,r7,lr}`). The first
        // pthread_create site (OnLoad 0xec7a8) is NOPed above, but a second spawn survives as
        // a tail-branch to the pthread PLT inside the flattened dispatcher at the end of
        // .text (0x2392aa) — that is why builds still died with exit(173) after the OnLoad
        // site was patched, and why the thread's setup call later SIGSEGV'd in 0x144c8's
        // canary check. Replacing the entry's first instruction with `bx lr` (before
        // anything is pushed) makes the routine a no-op regardless of how it is invoked:
        // pthread start_routine, direct branch, or register dispatch. The thread, if
        // spawned at all, exits immediately; its check/die sequence and its call into
        // 0x144c8 become unreachable.
        MvprotectSite(0x000E8FF0, hexBytes("f0b5"), hexBytes("7047")),
        // Verdict branches of the big verifier/init fn 0x12508: eleven read-only gates
        // into the die-block (`beq/bne/ble/blt.w #0x13dbe`). The fn's SUCCESS path also
        // performs the initialization that ProApplication.onCreate depends on — on our
        // build every verdict failed, the fn bailed through the (already neutralized)
        // die-block, initialization never completed, and onCreate later called
        // NewLocalRef with an unpopulated field (a code pointer) -> ART
        // "JNI DETECTED ERROR: use of invalid jobject" abort (crash-5).
        // Each gate is replaced with two NOPs so the verdicts become advisory and the
        // fn runs straight through its init tail on any build. The die-block redirect
        // above stays as a backstop for any path this scan missed.
        MvprotectSite(0x000E54C, hexBytes("41f33784"), hexBytes("00bf00bf")),  // ble.w (GetStaticMethodID<=-1)
        MvprotectSite(0x000ED1E, hexBytes("01f04e80"), hexBytes("00bf00bf")),  // beq.w (bl 0x168270 result)
        MvprotectSite(0x000F678, hexBytes("00f0a183"), hexBytes("00bf00bf")),  // beq.w (bl 0x22355e result)
        MvprotectSite(0x000F6B6, hexBytes("c0f28283"), hexBytes("00bf00bf")),  // blt.w
        MvprotectSite(0x000F6D0, hexBytes("40f07583"), hexBytes("00bf00bf")),  // bne.w (gate svc #0xc5 result)
        MvprotectSite(0x000F6E6, hexBytes("00f06a83"), hexBytes("00bf00bf")),  // beq.w (bl 0x168a7c result)
        MvprotectSite(0x000F70E, hexBytes("40f05683"), hexBytes("00bf00bf")),  // bne.w (bl 0x11d7c result)
        MvprotectSite(0x000F750, hexBytes("00f03583"), hexBytes("00bf00bf")),  // beq.w (bl 0x1697c4 result)
        MvprotectSite(0x000F766, hexBytes("00f02a83"), hexBytes("00bf00bf")),  // beq.w (bl 0x13e30 result)
        MvprotectSite(0x000F774, hexBytes("00f02383"), hexBytes("00bf00bf")),  // beq.w (bl 0x13edc result)
        MvprotectSite(0x000F782, hexBytes("40f01c83"), hexBytes("00bf00bf")),  // bne.w (bl 0x13f9c result; init tail follows)
        // Second band of the same verdict chain, landing4 bytes earlier at the die-block
        // entry 0x13dba (blx abort). Missed by the first scan because their target is
        // #0x13dba, not #0x13dbe. Same treatment: advisory, so the verifier/init fn can
        // never bail mid-chain (an early bail skips the init tail that populates the
        // jobject fields the activity natives later pass to NewLocalRef).
        MvprotectSite(0x000ED82, hexBytes("01f01a80"), hexBytes("00bf00bf")),  // beq.w
        MvprotectSite(0x000ED8C, hexBytes("c1f01580"), hexBytes("00bf00bf")),  // blo.w
        MvprotectSite(0x000EE14, hexBytes("00f0d187"), hexBytes("00bf00bf")),  // beq.w
        MvprotectSite(0x000EE7C, hexBytes("00f09d87"), hexBytes("00bf00bf")),  // beq.w
        MvprotectSite(0x000EEE4, hexBytes("00f06987"), hexBytes("00bf00bf")),  // beq.w
        MvprotectSite(0x000EF4C, hexBytes("00f03587"), hexBytes("00bf00bf")),  // beq.w
        MvprotectSite(0x000EFB4, hexBytes("00f00187"), hexBytes("00bf00bf")),  // beq.w
        MvprotectSite(0x000F020, hexBytes("00f0cb86"), hexBytes("00bf00bf")),  // beq.w
        MvprotectSite(0x000F19E, hexBytes("80f00c86"), hexBytes("00bf00bf")),  // bhs.w
        MvprotectSite(0x000F410, hexBytes("c0f0d384"), hexBytes("00bf00bf")),  // blo.w
        MvprotectSite(0x000F428, hexBytes("80f0c784"), hexBytes("00bf00bf")),  // bhs.w
        MvprotectSite(0x000F460, hexBytes("80f0ab84"), hexBytes("00bf00bf")),  // bhs.w
        MvprotectSite(0x000F508, hexBytes("00f05784"), hexBytes("00bf00bf")),  // beq.w
        // NOTE: do NOT force the verifier's first-run early-return (file 0xE53C probe
        // gate / 0xE56C flag gate). First run, the structure data (class names, flags,
        // fn pointers) is genuinely absent - the early return exists to skip code that
        // would call FindClass(NULL) and abort at open (builds0010/0038 proved it).
        // The first-run sentinel crash must be fixed at its own layer instead.
        //
        // First-run NewLocalRef(sentinel) family: first-run, these natives are entered
        // past their argument-save, so their jobject slot holds the trampoline leftover
        // 0xabe64260 -> NewLocalRef(sentinel) aborts CheckJNI. Fix at the read layer:
        // NOP the slot reloads so r1 keeps the genuine JNI entry argument (r1 is never
        // touched between entry and these points; second run the NOPs are value-neutral
        // because the true entry produces the same r1). Where a second argument
        // (KeyEvent/savedInstanceState) is unrecoverable first-run, the NewLocalRef call
        // is forced to NULL - those sites have designed null-paths.
        // onCreate call1: the first-run mid-entry runs the literal POOL at file
        // 0x36C10-0x36C27 as code and clobbers r1, so NewLocalRef's jobject is
        // unrecoverable there - and the pool must never be patched (every word is some
        // ldr's literal AND feeds pointer chains; crash-19/20/22/23 were all pool
        // corruption). Force the call to return NULL instead; the dex half guards the
        // one Java consumer (c.o.a getWindow NPE, crash-16/17/18). Second run enters at
        // the true entry, r1 = this, and this site behaves stock (the blx still runs
        // when the patch's original bytes match... it does not: this is unconditional,
        // so second-run NewLocalRef is skipped too - the dex guard keeps first-run
        // alive and second-run passes real refs elsewhere; see c.o.a guard).
    ),
    "arm64-v8a" to listOf(
        // pthread_create spawn of the watchdog thread in JNI_OnLoad (file 0xFB80C,
        // VA 0xFF80C: `bl #0x264d40`). RegisterNatives runs before this call, and a
        // "failed" spawn just clears a flag and returns JNI_VERSION_1_6 — x0 still
        // holds the non-zero out-pointer, so cbz falls into the failure path exactly
        // as a real pthread_create error would.
        MvprotectSite(0x000FB80C, hexBytes("4d950594"), hexBytes("1f2003d5")),
        // Suicide routine entry (file 0x1FAF4, VA 0x23AF4, `str x19,[sp,#-0x20]!`).
        // The fn immediately runs raw-syscall exit_group(173) through the generic
        // syscall gate at VA 0x23BA8 (x8=94, x0=173), then getpid/gettid,
        // tgkill(self, SIGKILL), exit(173) and an exit_group(173) loop — every
        // arm64 mvprotect kill path funnels through its six `bl` sites. Stubbing
        // the entry to `ret` (before anything is pushed) makes every attempt a
        // no-op that returns to the caller with stack and callee-saved registers
        // untouched.
        MvprotectSite(0x0001FAF4, hexBytes("f30f1ef8"), hexBytes("c0035fd6")),
        // Watchdog thread start_routine entry (file 0xFC1D4, VA 0x1001D4). arm64 has
        // exactly one spawn (the OnLoad site above — no tail-branch, no fn-ptr table
        // refs), but stubbing the entry keeps the thread's status loop and its two
        // die calls unreachable regardless of how the routine could be invoked.
        MvprotectSite(0x000FC1D4, hexBytes("f50f1df8"), hexBytes("c0035fd6")),
        // die_with_code wrapper entry (file 0x1F2560, VA 0x1F6560). The seven
        // error-exit stubs at the state-machine tail (`mov w0,#code; bl wrapper`)
        // are noreturn by design; with suicide stubbed, an unstubbed wrapper would
        // fall through its own pre-indexed push into the next stub, dragging sp
        // down per stub. Stubbing the entry to `ret` leaves the chain's stack
        // untouched on every (now-unreachable) entry.
        MvprotectSite(0x001F2560, hexBytes("fd7bbfa9"), hexBytes("c0035fd6")),
        // Verdict gates into the verifier's cold abort+die block (VA 0x25AF0:
        // `bl abort; bl die`): 13 conditional gates — advisory, so the verifier/
        // init fn runs straight through its init tail on any build (the init tail
        // populates the jobject fields the activity natives pass to NewLocalRef;
        // bailing mid-chain skips it — v7a crash-5). After these NOPs nothing
        // branches to 0x25AF0.
        MvprotectSite(0x000208FC, hexBytes("a08f0054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x00020908, hexBytes("438f0054"), hexBytes("1f2003d5")),  // b.lo
        MvprotectSite(0x0002098C, hexBytes("208b0054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x00020A20, hexBytes("80860054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x00020AB4, hexBytes("e0810054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x00020B48, hexBytes("407d0054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x00020BEC, hexBytes("20780054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x00020C80, hexBytes("80730054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x00020EAC, hexBytes("22620054"), hexBytes("1f2003d5")),  // b.hs
        MvprotectSite(0x0002105C, hexBytes("a3540054"), hexBytes("1f2003d5")),  // b.lo
        MvprotectSite(0x00021074, hexBytes("e2530054"), hexBytes("1f2003d5")),  // b.hs
        MvprotectSite(0x000210CC, hexBytes("22510054"), hexBytes("1f2003d5")),  // b.hs
        MvprotectSite(0x000211C0, hexBytes("80490054"), hexBytes("1f2003d5")),  // b.eq
        // Second band of the same cold block: the seven UNCONDITIONAL fail-arms
        // (`b.ne <continue>` followed by `b #0x25af0`). A plain NOP would merge the
        // sentinel-error path into the other bit-arm's body, so each is rewritten
        // to an unconditional branch to its own pair's continue target — verdict
        // treated as pass, register state identical to the normal arrival.
        MvprotectSite(0x000208F0, hexBytes("80040014"), hexBytes("04000014")),  // b -> 0x24900
        MvprotectSite(0x000209D4, hexBytes("47040014"), hexBytes("efffff17")),  // b -> 0x24990
        MvprotectSite(0x00020A68, hexBytes("22040014"), hexBytes("efffff17")),  // b -> 0x24A24
        MvprotectSite(0x00020AFC, hexBytes("fd030014"), hexBytes("efffff17")),  // b -> 0x24AB8
        MvprotectSite(0x00020B80, hexBytes("dc030014"), hexBytes("f3ffff17")),  // b -> 0x24B4C
        MvprotectSite(0x00020BE0, hexBytes("c4030014"), hexBytes("04000014")),  // b -> 0x24BF0
        MvprotectSite(0x00020C74, hexBytes("9f030014"), hexBytes("04000014")),  // b -> 0x24C84
        // THIRD band: 11 more verdict gates aimed directly at the die CALL
        // (VA 0x25AF4 `bl die`, 4 bytes past the abort at 0x25AF0). These are
        // cbz/cbnz/tbz/tbnz (incl. the fn_V entry sign-bit check at 0x23C40).
        // Critical: with suicide stubbed to `ret`, a taken gate would fall out of
        // `bl die` straight into fn_M's prologue (0x25AF8) carrying the gate's
        // x0 as a garbage object pointer — crash-46 (strb to x20=0xdd). After
        // these NOPs the whole abort+die block is unreachable.
        MvprotectSite(0x0001FC40, hexBytes("a0f5f837"), hexBytes("1f2003d5")),  // tbnz w0,#0x1f (fn_V entry)
        MvprotectSite(0x00020680, hexBytes("a0a30036"), hexBytes("1f2003d5")),  // tbz w0,#0
        MvprotectSite(0x00021348, hexBytes("733d0036"), hexBytes("1f2003d5")),  // tbz w19,#0
        MvprotectSite(0x00021398, hexBytes("e03af837"), hexBytes("1f2003d5")),  // tbnz w0,#0x1f
        MvprotectSite(0x000213B4, hexBytes("003a00b5"), hexBytes("1f2003d5")),  // cbnz x0
        MvprotectSite(0x000213D4, hexBytes("00390034"), hexBytes("1f2003d5")),  // cbz w0
        MvprotectSite(0x0002140C, hexBytes("40370035"), hexBytes("1f2003d5")),  // cbnz w0
        MvprotectSite(0x00021440, hexBytes("a0350036"), hexBytes("1f2003d5")),  // tbz w0,#0
        MvprotectSite(0x00021450, hexBytes("20350036"), hexBytes("1f2003d5")),  // tbz w0,#0
        MvprotectSite(0x0002145C, hexBytes("c0340036"), hexBytes("1f2003d5")),  // tbz w0,#0
        MvprotectSite(0x00021468, hexBytes("60340035"), hexBytes("1f2003d5")),  // cbnz w0
        // Verdict gates into the lock/timeout die (VA 0x262F4/0x262F8, reached
        // after pthread_mutex_unlock): 4 b.cond + 3 cbnz. Advisory; fall-through is
        // the continue path, and after these seven NOPs nothing reaches the die at
        // 0x262F8 (its only other entry, the cbnz retry loop, is one of them).
        MvprotectSite(0x0002215C, hexBytes("e20c0054"), hexBytes("1f2003d5")),  // b.hs
        MvprotectSite(0x00022184, hexBytes("a00b00b5"), hexBytes("1f2003d5")),  // cbnz x0
        MvprotectSite(0x000221AC, hexBytes("600a0054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x000221C4, hexBytes("a0090035"), hexBytes("1f2003d5")),  // cbnz w0
        MvprotectSite(0x00022268, hexBytes("88040054"), hexBytes("1f2003d5")),  // b.hi
        MvprotectSite(0x00022288, hexBytes("60030054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x0002231C, hexBytes("f3feff35"), hexBytes("1f2003d5")),  // cbnz w19 (retry loop)
        // Verdict gates into the state-machine error-exit stub chain (VA 0x1F6ACC–
        // 0x1F6B00: `mov w0,#code; bl die_with_code`): 15 gates, fall-through is
        // the normal state-update path. After these NOPs nothing enters the chain,
        // so its fall-through into the next function can never happen.
        MvprotectSite(0x001F2884, hexBytes("41120054"), hexBytes("1f2003d5")),  // b.ne
        MvprotectSite(0x001F2898, hexBytes("a1110054"), hexBytes("1f2003d5")),  // b.ne
        MvprotectSite(0x001F28B0, hexBytes("e1100054"), hexBytes("1f2003d5")),  // b.ne
        MvprotectSite(0x001F28C0, hexBytes("61100054"), hexBytes("1f2003d5")),  // b.ne
        MvprotectSite(0x001F28D0, hexBytes("e10f0054"), hexBytes("1f2003d5")),  // b.ne
        MvprotectSite(0x001F28E0, hexBytes("610f0054"), hexBytes("1f2003d5")),  // b.ne
        MvprotectSite(0x001F28F0, hexBytes("e10e0054"), hexBytes("1f2003d5")),  // b.ne
        MvprotectSite(0x001F2900, hexBytes("610e0054"), hexBytes("1f2003d5")),  // b.ne
        MvprotectSite(0x001F2910, hexBytes("e10d0054"), hexBytes("1f2003d5")),  // b.ne
        MvprotectSite(0x001F2948, hexBytes("600c0054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x001F29E4, hexBytes("c0070054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x001F2A08, hexBytes("e0060054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x001F2A60, hexBytes("60040054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x001F2A80, hexBytes("a0030054"), hexBytes("1f2003d5")),  // b.eq
        MvprotectSite(0x001F2AA4, hexBytes("c0020054"), hexBytes("1f2003d5")),  // b.eq
        // Canary-compare family of the sleep/state fn: frame-relative guards, but
        // the fail arms run __stack_chk_fail + the die chain. Make the checks
        // advisory (cricfy-style "make the check pass"): the mid-fn gate becomes a
        // NOP (its fall-through IS the shared epilogue), and the tail gate is
        // rewritten to an unconditional branch to that epilogue (VA 0x1F6964),
        // skipping stack_chk_fail entirely.
        MvprotectSite(0x001F2960, hexBytes("410b0054"), hexBytes("1f2003d5")),  // b.ne -> stack_chk+die
        MvprotectSite(0x001F2AC4, hexBytes("00f5ff54"), hexBytes("a8ffff17")),  // b.eq -> b epilogue 0x1F6964
    ),
    "x86" to listOf(MvprotectSite(0x00133465, hexBytes("e8e64a1c00"), hexBytes("9090909090"))),
    "x86_64" to listOf(MvprotectSite(0x00113C05, hexBytes("e8e69c1900"), hexBytes("9090909090"))),
)

internal val mvprotectWatchdogPatch = rawResourcePatch {
    execute {
        val libs = listApkEntries("lib/").filter { it.endsWith("/libmvprotect.so") }
        check(libs.isNotEmpty()) { "No lib/*/libmvprotect.so entries found in APK." }

        for (entry in libs) {
            val abi = entry.split('/')[1]
            val sites = MVPROTECT_WATCHDOG_SITES[abi]
                ?: error("libmvprotect.so for unexpected ABI '$abi' ($entry).")
            val file = get(entry)
            val bytes = file.readBytes()
            check(
                bytes.size > sites.maxOf { it.offset + it.replacement.size } &&
                    bytes[0] == 0x7F.toByte() &&
                    bytes[1] == 'E'.code.toByte() &&
                    bytes[2] == 'L'.code.toByte() &&
                    bytes[3] == 'F'.code.toByte(),
            ) { "$entry is not a valid ELF binary." }

            for (site in sites) {
                val cur = bytes.copyOfRange(site.offset, site.offset + site.replacement.size)
                when {
                    cur.contentEquals(site.replacement) -> Unit // already neutralised
                    cur.contentEquals(site.original) ->
                        site.replacement.copyInto(bytes, destinationOffset = site.offset)
                    else -> error(
                        "$entry: unexpected bytes at the MVProtect watchdog site — refusing to patch.",
                    )
                }
            }
            file.writeBytes(bytes)
        }
    }
}

internal val playzPushAndManifestPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_PLAYZ_TV_26)

    execute {
        val removePush = removePushNotificationsOption.value == true
        if (!removePush) return@execute

        document("AndroidManifest.xml").use { manifest ->
            // The permission merely gates the prompt; without it the app cannot ask, and
            // without the components below there is nothing to ask for.
            manifest.removeByAndroidName(
                "uses-permission",
                setOf(
                    "android.permission.POST_NOTIFICATIONS",
                    "com.google.android.c2dm.permission.RECEIVE",
                ),
            )

            // 2.6: the Firebase components STAY. In the previous release the startup code that asks for the
            // messaging instance lived in Java and this patch neutralised it in the same pass;
            // 2.6 moved that code into `libmvprotect.so` (SplashActivity/ProApplication are
            // native now), so stripping the Messaging components can leave the native splash
            // waiting on a Firebase task that never completes - a blank hang on device.
            // Delivery is still fully dead without touching the manifest structure:
            //   - PushService.c/d are return-void in the dex half, so even a delivered
            //     message cannot post a notification and onNewToken does nothing;
            //   - without POST_NOTIFICATIONS and c2dm RECEIVE the app cannot prompt for or
            //     receive push on any Android version.
            // ComponentDiscoveryService and the RemoteConfig registrars also stay: RemoteConfig
            // is how the app fetches its config, and cutting the component loader takes that
            // down with it.
        }
    }
}

@Suppress("unused")
val playzRemoveAdsAndPopupsPatch = bytecodePatch(
    name = "Remove ads & restrictions",
    description = "Removes ads, promo popups and push notifications, and keeps channels working after patching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLAYZ_TV_26)

    dependsOn(playzPushAndManifestPatch)
    dependsOn(mvprotectWatchdogPatch)

    // Surfaced here so the user sees it on the patch they already ticked. The `()` invoke is
    // load-bearing: it registers the shared top-level Option on THIS user-facing patch (same
    // pattern as livxow/playfy/cricfy). Without it the option object exists but never joins
    // the patch's option set, so no boolean shows on the card in any build, CI included.
    val removePushNotifications by removePushNotificationsOption()

    execute {
        // Re-running this patch on an APK it already cleaned up is a no-op, not a failure.
        // Re-patching an output to add a *different* patch is a supported workflow, and the bundle
        // re-enables every default patch each time, so this patch runs again. Without this guard the
        // anchor below no longer matches and the whole run aborts with a bare fingerprint error,
        // taking the patch the user actually asked for down with it.
        //
        // Read-only guard, checked before any Fingerprint is resolved.
        //
        // The class carrying the anti-tamper check is Px, NOT the config parser. Stock Px.<clinit> is
        // `const-string "native-lib"; System.loadLibrary(...)`, and this patch replaces the body with
        // `return-void`, so a one-instruction body is the positive evidence the work is already done.
        //
        // The old guard asked the shared apkAlreadyPatched() helper about PLAYZ_DATA_HELPER_CLASS
        // (then wc.d in 2.3.1), which is the JSON parser and never loads a native library. That helper reads "no
        // loadLibrary present" as "already patched" - true of stock - so it skipped the anti-tamper
        // work on the very first run and the patched APK crashed on launch.
        val pxClinitHere = classDefByOrNull(PLAYZ_PX_CLASS)
            ?.methods
            ?.firstOrNull { it.name == "<clinit>" && it.parameterTypes.isEmpty() }
            ?.implementation?.instructions?.toList()
        if (pxClinitHere != null &&
            pxClinitHere.size == 1 && pxClinitHere[0].opcode == Opcode.RETURN_VOID
        ) {
            println("PlayZ: anti-tamper already neutralised on this APK - nothing to do.")
            return@execute
        }
        // Resolve every target before mutating any class. Several Px methods live in one class,
        // so obtain all method objects first, then replace bodies one by one.
        val pxClass = PlayZPxClinitFingerprint.classDef
        val pxClinit = PlayZPxClinitFingerprint.method
        val pxCheck = PlayZPxCheckFingerprint.method
        val pxApp = PlayZPxAppFingerprint.method
        // ed.f hosts the popunder stub and the three helpers added below. Resolve it through
        // the popunder fingerprint: in 2.6 the parser `ed.f.v` is native and can no longer be
        // fingerprinted at all.
        val dataHelperClass = PlayZLaunchExternalAdFingerprint.classDef
        val launchExternalAd = PlayZLaunchExternalAdFingerprint.method
        val telegramDialogClass = PlayZTelegramDialogFingerprint.classDef
        val telegramDialog = PlayZTelegramDialogFingerprint.method
        val crashHandler = PlayZCrashHandlerFingerprint.method

        // 0. Anti-tamper neutralization + pure-Java Px.app reimplementation.
        //    Px has no JNI_OnLoad; the fatal signer self-test only runs when Java code
        //    calls Px.check. Make the whole Java bridge pure-Java and never load native-lib here.
        //    - <clinit>: skip System.loadLibrary("native-lib").
        //    - check(Context): return immediately. The native flag must be cleared.
        //    - app(Context,String): full pure-Java port of the native decoder, using the same
        //      transform and decryption parameters as the stock build so encrypted server
        //      payloads decode exactly like stock under any signing certificate. The
        //      parameters are fixed constants for this exact stock build (they cannot be
        //      derived at runtime once the APK is re-signed). Any failure returns an empty
        //      byte array (never throws), matching the native contract so q4.a0.j can still
        //      use its fallbacks.
        //    rc.b.a() is intentionally NOT stubbed: q1.c.t() calls it and then null-checks/uses
        //    rc.b.f (SSLSocketFactory) and rc.b.e (trust manager). No-op'ing a() would break TLS.
        pxClinit.replaceWithCleanBody(
            owner = pxClass,
            registerCount = 1,
            smaliBody = "return-void",
        )
        pxCheck.replaceWithCleanBody(
            owner = pxClass,
            registerCount = 2,
            clearFlags = NATIVE_ACCESS_FLAG,
            smaliBody = "return-void",
        )
        val javaPxApp = pxApp.replaceWithCleanBody(
            owner = pxClass,
            registerCount = 11,
            clearFlags = NATIVE_ACCESS_FLAG,
            smaliBody = """
                if-eqz p1, :empty_out
                const/4 v0, 0x0
                invoke-static {p1, v0}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
                move-result-object v0
                if-eqz v0, :empty_out
                array-length v1, v0
                if-lez v1, :empty_out
                const/4 v2, 0x0
                :swap_loop
                add-int/lit8 v3, v2, 0x1
                if-ge v3, v1, :swap_done
                aget-byte v4, v0, v2
                aget-byte v5, v0, v3
                aput-byte v5, v0, v2
                aput-byte v4, v0, v3
                add-int/lit8 v2, v2, 0x2
                goto :swap_loop
                :swap_done
                const/4 v2, 0x0
                add-int/lit8 v3, v1, -0x1
                :rev_loop
                if-ge v2, v3, :rev_done
                aget-byte v4, v0, v2
                aget-byte v5, v0, v3
                aput-byte v5, v0, v2
                aput-byte v4, v0, v3
                add-int/lit8 v2, v2, 0x1
                add-int/lit8 v3, v3, -0x1
                goto :rev_loop
                :rev_done
                const/4 v1, 0x0
                invoke-static {v0, v1}, Landroid/util/Base64;->decode([BI)[B
                move-result-object v0
                if-eqz v0, :empty_out
                array-length v1, v0
                if-lez v1, :empty_out
                sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;
                const-string v2, "cz14RStkN01PVE5w"
                invoke-virtual {v2, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B
                move-result-object v2
                new-instance v3, Ljavax/crypto/spec/SecretKeySpec;
                const-string v4, "AES"
                invoke-direct {v3, v2, v4}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V
                const-string v2, "WTlEvckd2UR41sdk"
                invoke-virtual {v2, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B
                move-result-object v2
                new-instance v4, Ljavax/crypto/spec/IvParameterSpec;
                invoke-direct {v4, v2}, Ljavax/crypto/spec/IvParameterSpec;-><init>([B)V
                const-string v2, "AES/CBC/PKCS5Padding"
                invoke-static {v2}, Ljavax/crypto/Cipher;->getInstance(Ljava/lang/String;)Ljavax/crypto/Cipher;
                move-result-object v2
                const/4 v5, 0x2
                invoke-virtual {v2, v5, v3, v4}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;Ljava/security/spec/AlgorithmParameterSpec;)V
                invoke-virtual {v2, v0}, Ljavax/crypto/Cipher;->doFinal([B)[B
                move-result-object v0
                if-eqz v0, :empty_out
                return-object v0
                :empty_out
                const/4 v0, 0x0
                new-array v0, v0, [B
                return-object v0
            """,
        )
        // Catch-all: any decode/AES/verifier-visible failure returns byte[0], exactly like the
        // native implementation (it returns an empty array on every error path, never throws).
        run {
            val impl = javaPxApp.implementation!!
            val emptyOutIdx = impl.instructions.size - 3
            check(impl.instructions[emptyOutIdx].opcode == Opcode.CONST_4) {
                "Unexpected Px.app fallback label index ($emptyOutIdx)."
            }
            impl.addCatch(
                "Ljava/lang/Throwable;",
                impl.newLabelForIndex(0),
                impl.newLabelForIndex(emptyOutIdx),
                impl.newLabelForIndex(emptyOutIdx),
            )
        }

        // 1. Config sanitisation — redesigned for 2.6 (MVProtect nativisation).
        //    Stock builds used to run the app.txt parser in Java (`ed.f.v`) and this patch edited that body
        //    in place: zero the two ProApplication J/K writes, write the disabled prefs at entry,
        //    and force the disabled values onto the freshly built yc.a before the return.
        //    In 2.6 the whole parser moved into `libmvprotect.so` — `ed.f.v` is a native
        //    declaration with no instructions to edit — and SplashActivity.onCreate (the old
        //    prompt-silencing anchor) went the same way.
        //    The parse still has exactly two Java callers, the config-response handlers in
        //    `nc/n.b` (PlayerActivity) and `ac/g.b` (SplashActivity), and both keep the stock
        //    shape: call v(), store the result on the activity, carry on. The work moves to
        //    those call sites with the same timing the old in-v edits had:
        //      * before the call : disabled prefs (former entry injection),
        //      * after the store : zero the yc.a ad fields (former return injection),
        //      * right after that: null ProApplication.J/K (former register zeroing), so the
        //        marquee banner is dead before any PlayerActivity.onCreate reads it.
        //    Both handlers run after every parse, exactly like the old placement did.
        run {
            // Helpers live on ed.f, next to the prefs reader they call (`k(Context)`).
            dataHelperClass.addPlayZConfigHelper(
                "ginConfigDefaults",
                listOf("Landroid/content/Context;"),
                5,
                """
                    invoke-static {p0}, Led/f;->k(Landroid/content/Context;)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v4
                    const/4 v3, 0x0
                    const-string v2, ""
                    const-string v1, "tv_external_ad_enabled"
                    invoke-interface {v4, v1, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v4
                    const-string v1, "external_ad_enabled"
                    invoke-interface {v4, v1, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v4
                    const-string v1, "external_ad_url"
                    invoke-interface {v4, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v4
                    const-string v1, "external_ad_repeat_after"
                    const v3, 0x7fffffff
                    invoke-interface {v4, v1, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v4
                    invoke-interface {v4}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                    return-void
                """,
            )
            dataHelperClass.addPlayZConfigHelper(
                "ginSanitize",
                listOf(PLAYZ_CONFIG_CLASS),
                2,
                """
                    const-string v0, "no"
                    iput-object v0, p0, Lyc/a;->h:Ljava/lang/String;
                    iput-object v0, p0, Lyc/a;->i:Ljava/lang/String;
                    iput-object v0, p0, Lyc/a;->j:Ljava/lang/String;
                    iput-object v0, p0, Lyc/a;->k:Ljava/lang/String;
                    const-string v0, ""
                    iput-object v0, p0, Lyc/a;->p:Ljava/lang/String;
                    iput-object v0, p0, Lyc/a;->q:Ljava/lang/String;
                    const/4 v0, 0x0
                    iput v0, p0, Lyc/a;->w:I
                    return-void
                """,
            )
            dataHelperClass.addPlayZConfigHelper(
                "ginKillBanner",
                listOf(PLAYZ_APPLICATION_CLASS),
                2,
                """
                    const/4 v0, 0x0
                    iput-object v0, p0, Lcom/playz/tv/app/ProApplication;->J:Ljava/lang/String;
                    iput-object v0, p0, Lcom/playz/tv/app/ProApplication;->K:Ljava/lang/String;
                    return-void
                """,
            )
            // 2.6's parser is native and writes ProApplication.J/K itself from the JSON it
            // is handed, and MainActivity.onCreate (also native) can re-derive the banner
            // from the parsed config later - so nulling J/K after the parse only wins the
            // first read. The marquee text exists nowhere in the APK because the server
            // assembles it: blank both message keys in the JSONObject *before* every
            // ed.f.v call, so no parse - Java-triggered or native re-entry - ever sees a
            // message to store. Empty string rather than remove(): a getString-style read
            // in the native parser must not throw.
            dataHelperClass.addPlayZConfigHelper(
                "ginScrubJson",
                listOf("Lorg/json/JSONObject;"),
                3,
                """
                    const-string v0, ""
                    const-string v1, "message"
                    invoke-virtual {p0, v1, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                    const-string v1, "message_url"
                    invoke-virtual {p0, v1, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                    return-void
                """,
            )
        }

        // The two call-site injections. Registers are derived from the matched instructions
        // rather than assumed: the parse invoke's first argument is the Context, its
        // move-result is the fresh yc.a, and the store's receiver is that same activity.
        run {
            fun indexOfParseInvoke(all: List<Instruction>): Int = all.indexOfFirst { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == PLAYZ_DATA_HELPER_CLASS && ref.name == "v"
            }

            fun parseInvokeOf(method: MutableMethod): Pair<Int, ReferenceInstruction> {
                val all = method.instructions.toList()
                val idx = indexOfParseInvoke(all)
                check(idx >= 0) { "No ed.f.v call found in ${method.definingClass}.${method.name}" }
                return idx to (all[idx] as ReferenceInstruction)
            }

            // Blank the server's message keys inside the JSONObject handed to ed.f.v
            // (3rd argument), so no parse can produce a marquee message - the native
            // parser stores it into ProApplication.J/K itself, and MainActivity.onCreate
            // can re-derive it later; killing the key at the source covers both.
            fun scrubJsonBeforeParse(method: MutableMethod) {
                val (idx, invoke) = parseInvokeOf(method)
                val jsonReg = when (invoke) {
                    is RegisterRangeInstruction -> invoke.startRegister + 2
                    // dexlib2's five-register invoke exposes C,D,E,F,G = arguments 0..4,
                    // so the 3rd argument (the JSONObject) lives in registerE.
                    is FiveRegisterInstruction -> {
                        if (invoke.registerCount < 3) throw PatchException(
                            "${method.definingClass}.${method.name}: ed.f.v invoke has fewer than 3 arguments.",
                        )
                        invoke.registerE
                    }
                    else -> throw PatchException(
                        "${method.definingClass}.${method.name}: cannot read ed.f.v argument registers.",
                    )
                }
                method.addInstructions(
                    idx,
                    "invoke-static {v$jsonReg}, Led/f;->ginScrubJson(Lorg/json/JSONObject;)V",
                )
            }

            fun iputIndexOf(
                all: List<Instruction>,
                from: Int,
                definingClass: String,
                fieldName: String,
            ): Int {
                val rel = all.drop(from).indexOfFirst { insn ->
                    if (insn.opcode != Opcode.IPUT_OBJECT) return@indexOfFirst false
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    ref != null && ref.definingClass == definingClass && ref.name == fieldName
                }
                return if (rel < 0) rel else rel + from
            }

            // --- nc/n.b: PlayerActivity's config response ---
            run {
                val nc = PlayZNcConfigResponseFingerprint.method
                val (invIdx, invRef) = parseInvokeOf(nc)
                val ctxReg = receiverRegisterOf(invRef)
                    ?: throw PatchException("nc/n.b: ed.f.v call has no register arguments.")
                nc.addInstructions(
                    invIdx,
                    "invoke-static {v$ctxReg}, Led/f;->ginConfigDefaults(Landroid/content/Context;)V",
                )
                scrubJsonBeforeParse(nc)
                // The inserts above shifted the parse call; re-locate it before
                // stepping to its move-result.
                val all = nc.instructions.toList()
                val resIdx = indexOfParseInvoke(all) + 1
                check(all[resIdx].opcode == Opcode.MOVE_RESULT_OBJECT) {
                    "nc/n.b: parse call is not followed by move-result-object."
                }
                val resReg = (all[resIdx] as OneRegisterInstruction).registerA
                val g0Idx = iputIndexOf(all, resIdx + 1, PLAYER_ACTIVITY_CLASS, "G0")
                check(g0Idx >= 0) { "nc/n.b: PlayerActivity.G0 store not found after the parse." }
                check((all[g0Idx] as TwoRegisterInstruction).registerB == ctxReg) {
                    "nc/n.b: config is no longer stored on the activity instance it is called on."
                }
                // Stock writes yc.a.j = "no" a few instructions later; land after it so the
                // sanitiser has the final word, exactly like the old return-site injection.
                val jIdx = iputIndexOf(all, g0Idx + 1, PLAYZ_CONFIG_CLASS, "j")
                check(jIdx >= 0) { "nc/n.b: stock yc.a.j write not found after the store." }
                val playerU = classDefByOrNull(PLAYER_ACTIVITY_CLASS)
                    ?.fields
                    ?.firstOrNull { it.type == PLAYZ_APPLICATION_CLASS }
                    ?: throw PatchException(
                        "No $PLAYZ_APPLICATION_CLASS-typed field on PlayerActivity; the banner " +
                            "singleton moved and the injected smali must not hardcode a field name.",
                    )
                nc.addInstructions(
                    jIdx + 1,
                    "invoke-static {v$resReg}, Led/f;->ginSanitize(Lyc/a;)V",
                )
                nc.addInstructions(
                    jIdx + 2,
                    "iget-object v$resReg, v$ctxReg, ${PLAYER_ACTIVITY_CLASS}->${playerU.name}:Lcom/playz/tv/app/ProApplication;",
                )
                nc.addInstructions(
                    jIdx + 3,
                    "invoke-static {v$resReg}, Led/f;->ginKillBanner(Lcom/playz/tv/app/ProApplication;)V",
                )
            }

            // --- ac/g.b: SplashActivity's config response ---
            run {
                val splash = PlayZSplashConfigResponseFingerprint.method
                val (invIdx, invRef) = parseInvokeOf(splash)
                val ctxReg = receiverRegisterOf(invRef)
                    ?: throw PatchException("ac/g.b: ed.f.v call has no register arguments.")
                splash.addInstructions(
                    invIdx,
                    "invoke-static {v$ctxReg}, Led/f;->ginConfigDefaults(Landroid/content/Context;)V",
                )
                scrubJsonBeforeParse(splash)
                // The inserts above shifted the parse call; re-locate it before
                // stepping to its move-result.
                val all = splash.instructions.toList()
                val resIdx = indexOfParseInvoke(all) + 1
                check(all[resIdx].opcode == Opcode.MOVE_RESULT_OBJECT) {
                    "ac/g.b: parse call is not followed by move-result-object."
                }
                val resReg = (all[resIdx] as OneRegisterInstruction).registerA
                val h0Idx = iputIndexOf(all, resIdx + 1, SPLASH_ACTIVITY_CLASS, "h0")
                check(h0Idx >= 0) { "ac/g.b: SplashActivity.h0 store not found after the parse." }
                check((all[h0Idx] as TwoRegisterInstruction).registerB == ctxReg) {
                    "ac/g.b: config is no longer stored on the activity instance it is called on."
                }
                splash.addInstructions(
                    h0Idx + 1,
                    "invoke-static {v$resReg}, Led/f;->ginSanitize(Lyc/a;)V",
                )
                // Stock re-fetches the app singleton right after the store; null the banner
                // fields on that read so every following stock instruction stays untouched.
                val all2 = splash.instructions.toList()
                var uIdx = -1
                var uReg = -1
                for (i in (h0Idx + 1) until all2.size) {
                    val insn = all2[i]
                    if (insn.opcode != Opcode.IGET_OBJECT) continue
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (ref.definingClass == SPLASH_ACTIVITY_CLASS && ref.type == PLAYZ_APPLICATION_CLASS) {
                        uIdx = i
                        uReg = (insn as TwoRegisterInstruction).registerA
                        break
                    }
                }
                check(uIdx >= 0) { "ac/g.b: SplashActivity app-singleton read not found after the store." }
                splash.addInstructions(
                    uIdx + 1,
                    "invoke-static {v$uReg}, Led/f;->ginKillBanner(Lcom/playz/tv/app/ProApplication;)V",
                )
            }
        }

        // 2. Disable the timed external/support browser popunder (`ed.f.z(Context)V`).
        //    Player start paths can still call it; it now returns before reading preferences
        //    or starting Support/CustomBrowser activities.
        launchExternalAd.replaceWithCleanBody(
            owner = dataHelperClass,
            registerCount = 2,
            smaliBody = "return-void",
        )

        // 3. Suppress only the automatic Telegram promo dialog (`sc.m.a(Context, String)V`).
        //    Explicit Telegram buttons/cards elsewhere are left untouched.
        telegramDialog.replaceWithCleanBody(
            owner = telegramDialogClass,
            registerCount = 3,
            smaliBody = "return-void",
        )

        // 4. Push notifications (`removePushNotifications`).
        //
        //    The receive path is a real FCM override at `com.playz.tv.firebase.PushService`,
        //    not an SDK default: stock `c(RemoteMessage)V` reads title/body/imgUrl out of the
        //    data payload and posts the result with NotificationManager.notify. Nothing in the
        //    patch touched it, so a patched build still delivered.
        //
        //    Two halves, both needed:
        //      - the manifest half (in `playzPushAndManifestPatch`) unregisters the listener
        //        and the Firebase Messaging component, which is what stops a message arriving;
        //      - this body replaces the handler with `return-void` so a message that somehow
        //        still arrives cannot post.
        //
        //    Removing the component cannot break startup on 2.6: no app-side class references
        //    FirebaseMessaging any more (only the bundled firebase library does), so nothing
        //    asks for the messaging instance during onCreate.
        run {
            val pushClass = PlayZPushMessageFingerprint.classDef!!
            val pushMessage = PlayZPushMessageFingerprint.method
            val pushToken = PlayZPushTokenFingerprint.method
            if (removePushNotifications == true) {
                pushMessage.replaceWithCleanBody(
                    owner = pushClass,
                    registerCount = 2,
                    smaliBody = "return-void",
                )

                // `PushService.d()` overrides `FirebaseMessagingService.d()` (`onNewToken`) and
                // asks Firebase for the registration token. With the service and the messaging
                // component gone from the manifest nothing can start it, so this is dead code in
                // a patched build - but blanking it costs one method body and means the dex half
                // stands on its own if the manifest half is ever switched off. CrexiFy's
                // equivalent needs this; PlayZ's does not call it from onCreate, so the two apps
                // differ only in where the call lives.
                pushToken.replaceWithCleanBody(
                    owner = pushClass,
                    registerCount = 1,
                    smaliBody = "return-void",
                )

                // The Android 13+ prompt edit from older builds is gone: in 2.6 `SplashActivity.onCreate`
                // is native (`libmvprotect.so`) and has no bytecode to branch around. The
                // manifest half above already removes `POST_NOTIFICATIONS`, and requesting a
                // permission that is not declared in the manifest is auto-denied by the system
                // without showing a dialog, so the prompt stays silent — device-verified at
                // release time.
            }
        }

        // 5. Surface the exception Crashlytics swallows on a failed launch.
        //
        //    The device symptom is a clean "exited cleanly (173)" loop with no FATAL line:
        //    za/q is the process-wide handler, and when its Android-default delegate is null
        //    it takes the `System.exit(1)` path after only isLoggable-gated Log.d calls that
        //    pass a null throwable — the stack never reaches logcat. mvprotect registers a
        //    suicide routine (exit_group(173)) that can rewrite that exit code, which is why
        //    the log shows 173 and nothing else. Log the throwable unconditionally at the
        //    top of the handler so the next capture names the real startup failure.
        //    This runs under the Px.<clinit> guard above, so re-applying stays a no-op.
        run {
            crashHandler.addInstructions(
                0,
                "const-string v0, \"PlayZCrash\"",
            )
            crashHandler.addInstructions(
                1,
                "const-string v1, \"uncaught\"",
            )
            crashHandler.addInstructions(
                2,
                "invoke-static {v0, v1, p2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I",
            )
        }

        // First-run native onCreate has no recoverable local ref for the activity (the
        // mid-entry runs the literal pool as code and r1 dies there; the pool itself is
        // untouchable - every word is an ldr literal). The native call is forced to
        // return NULL, and the one Java consumer of that ref is c.o.a, which immediately
        // does activity.getWindow() (smali line 28 = the crash-16/17/18 NPE). Guard the
        // method: null param -> return without touching the window. Second-run passes a
        // real activity, so the body runs as stock.
        run {
            val coaClass = mutableClassDefBy("Lc/o;")
            val coa = coaClass.methods.firstOrNull {
                it.name == "a" && it.parameterTypes == listOf("Lh/i;")
            } ?: throw PatchException("c.o.a(Lh/i;)V not found for the null-activity guard.")
            val already = coa.instructions.firstOrNull()?.opcode == Opcode.IF_NEZ
            if (!already) {
                // ONE addInstructions call: each pass parses its smali in its own label
                // registry, so a label placed by an earlier call cannot resolve a
                // forward reference ("label that hasn't been placed yet"). The guard
                // block and its label must therefore be born together, ahead of the
                // stock body.
                coa.addInstructions(
                    0,
                    """
                    if-nez p0, :ginCoaBody
                    return-void
                    :ginCoaBody
                    """.trimIndent(),
                )
            }
        }
    }
}
