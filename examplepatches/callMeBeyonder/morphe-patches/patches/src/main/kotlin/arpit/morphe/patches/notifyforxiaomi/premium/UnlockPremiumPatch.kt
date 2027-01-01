package arpit.morphe.patches.notifyforxiaomi.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import arpit.morphe.patches.notifyforxiaomi.shared.Constants.COMPATIBILITY_NOTIFYFORXIAOMI

/**
 * Unlocks PRO/EXT license-gated features by returning licensed constants from the
 * generated license-module entry points, without touching Play Billing.
 *
 * How the gates work (smali-verified): each gated feature calls a module entry
 * `(Context[, Z])I` and compares the returned state against a byte decoded by a
 * static `(I)I` byte-table decoder in the same class. Modules whose licensed
 * callers compare `entry == decoder(validIndex)` return that exact valid byte
 * here (aq4 EXT = 0x5d, e05 PRO = 0x5b, vs4 = 0x58, rs4 = 0x63, cy4 = 0x2e; values
 * extracted from the smali fill-array-data tables, see Fingerprints.kt). Modules
 * whose callers only compare against a blocked byte return -1:
 * decoder tables contain only 0x00..0x7f, so -1 can never equal a blocked (or
 * valid) encoding, and every `== blocked` gate opens. Both the thin entry and,
 * where callers use it directly, the `(Context;Z)I` worker are patched.
 *
 * Three modules encode the same licensed state differently in a second decoder
 * (aq4 `g(63)=0x5a`, e05 `j(76)=0x53`, cy4 `y(118)=0x66` vs primary valid bytes
 * 0x5d/0x5b/0x2e). No single entry return can satisfy both external callers, so
 * those single decoder indices are conditionally aligned to the primary valid
 * byte. The secondary decoders' only external callers are the ones named in
 * Fingerprints.kt; all other indices fall through to the original tables.
 *
 * Why this is necessary on a Morphe re-signed build (smali/code-verified risks):
 * - Each module worker verifies the APK signature SHA-1 against pool-encoded
 *   cert hashes (dev cert B02BD014..., Play cert 82305706...; bytes exist only as
 *   fill-array-data in string-pool classes). Re-signing fails those checks and
 *   every gate locks. Returning constants from the wrappers bypasses the workers
 *   (including the signature logic) entirely.
 * - Play Billing purchase queries are bound to the original signing certificate:
 *   on a re-signed sideload they return no purchases, so stored entitlements
 *   cannot be (re)created locally. The wrappers sidestep this for local features.
 * - Periodic server re-validation (~20 h, a45 purchase-list bitmask + j15) may
 *   clear stored license prefs on the vendor server flow. The patched wrappers
 *   return constants without reading prefs, so local gates stay open regardless.
 *
 * Remaining-license addendum (see notes/remaining-licenses.md): `zp4` (gallery,
 * block byte 0x32 — its t10 decoder-vs-decoder site G(114) vs M(27) is a
 * constant-false decoy on the blocked path only, never reached when licensed),
 * `lm4` (valid byte 35: vk8 `== i(31)`, rf0 `!= d(84)=82` satisfied as-is),
 * `mq4` (blocked byte 105 at every site index), `ap4` (valid byte 80: yh
 * toggle gate; kb6 read as decoy join) and `jn4` (valid byte 85 at both
 * sites). Entries and directly-called workers are patched for each. A second
 * pack/sync addendum covers `wq4` (pack/addons state shared by AppDetail's
 * pack-required item and watchface/button features; context-free `R()` entry
 * included), `ki4` (Google Fit sync, valid byte 21) and `sj4` (Health
 * Connect/Sheets sync, blocked byte 75) — found by sweeping the gate call
 * sites in the detail/sync activities (see Fingerprints.kt). A third
 * addendum covers the aggregator-backed pack gates behind `ae6.l` type 2/3
 * (`ae6.m()` tz4 state, `xz4.n0()`) which drive AppDetail's pack-required
 * banner, and dual-decoder `pv4` (primary byte 22, `D(39)` aligned).
 *
 * Deliberately not patched:
 * - `uu7.a` purchase-signature verification: verified in smali, but useless alone
 *   on a re-signed build (Billing returns no purchases to verify) and unnecessary
 *   once the module wrappers return licensed constants.
 *
 * Server-gated surfaces (watchface upload signed with stored order ids, license
 * restore/registration against mibandnotify.com) may still be refused by the
 * vendor server; this patch only opens local client-side gates.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks PRO/EXT features by returning licensed states from the app's " +
        "license-module entry points (EXT and PRO modules return their valid state " +
        "bytes; blocked-only modules return a sentinel that never matches the blocked " +
        "state). This bypasses the modules' signing-certificate checks, which would " +
        "otherwise lock every gate on a re-signed build. Play Billing purchases are " +
        "not forged: billing and server-side entitlements (e.g. watchface upload) " +
        "remain subject to the vendor server.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NOTIFYFORXIAOMI)

    execute {
        // --- Valid-encoded modules: return the exact valid-state byte. ---
        Aq4ExtEntryFingerprint.method.returnEarly(0x5d)
        Aq4ExtWorkerFingerprint.method.returnEarly(0x5d)
        E05ProEntryFingerprint.method.returnEarly(0x5b)
        E05ProWorkerFingerprint.method.returnEarly(0x5b)
        Vs4EntryFingerprint.method.returnEarly(0x58)
        Rs4EntryFingerprint.method.returnEarly(0x63)
        Cy4EntryFingerprint.method.returnEarly(0x2e)
        // Remaining-license addendum (valid-encoded modules):
        Lm4EntryFingerprint.method.returnEarly(35)
        Lm4WorkerFingerprint.method.returnEarly(35)
        Ap4EntryFingerprint.method.returnEarly(80)
        Ap4WorkerFingerprint.method.returnEarly(80)
        Jn4EntryFingerprint.method.returnEarly(85)
        Jn4WorkerFingerprint.method.returnEarly(85)
        // Pack/sync addendum (valid-encoded modules):
        Wq4EntryFingerprint.method.returnEarly(50)
        Wq4WorkerFingerprint.method.returnEarly(50)
        Wq4StateEntryFingerprint.method.returnEarly(50)
        Ki4SyncEntryFingerprint.method.returnEarly(21)
        // Aggregator/pack addendum (valid-encoded modules):
        Pv4EntryFingerprint.method.returnEarly(22)
        Pv4WorkerFingerprint.method.returnEarly(22)
        Xz4StateEntryFingerprint.method.returnEarly(90)
        Ae6StateEntryFingerprint.method.returnEarly(true)

        // --- Blocked-encoded modules: -1 never equals any decoder table byte. ---
        Xm4BodyLabFingerprint.method.returnEarly(-1)
        Tq4WidgetFingerprint.method.returnEarly(-1)
        Pp4SettingsFingerprint.method.returnEarly(-1)
        Hn4EntryFingerprint.method.returnEarly(-1)
        Fr4WorkoutFingerprint.method.returnEarly(-1)
        Fn4PhoneLostFingerprint.method.returnEarly(-1)
        Cp4EntryFingerprint.method.returnEarly(-1)
        Zx4SleepStatsFingerprint.method.returnEarly(-1)
        Bp4WeightFingerprint.method.returnEarly(-1)
        Kp4CoffeeFingerprint.method.returnEarly(-1)
        Sz4EntryFingerprint.method.returnEarly(-1)
        Rt4MapsFingerprint.method.returnEarly(-1)
        Vq4ModesFingerprint.method.returnEarly(-1)
        Tt4BodyLabStartFingerprint.method.returnEarly(-1)
        Lq4EntryFingerprint.method.returnEarly(-1)
        Vm4BodyLabMeasureFingerprint.method.returnEarly(-1)
        Mr4EntryFingerprint.method.returnEarly(-1)
        Ez4EntryFingerprint.method.returnEarly(-1)
        Ju4GoalFingerprint.method.returnEarly(-1)
        Su4EntryFingerprint.method.returnEarly(-1)
        Wy4WorkoutFingerprint.method.returnEarly(-1)
        Hs4AutoLapFingerprint.method.returnEarly(-1)
        Kt4MapsFingerprint.method.returnEarly(-1)
        Sn4WorkerFingerprint.method.returnEarly(-1)
        Uu4WorkerFingerprint.method.returnEarly(-1)
        Go4WorkerFingerprint.method.returnEarly(-1)
        Sk4HealthConnectFingerprint.method.returnEarly(-1)
        Cu4EntryFingerprint.method.returnEarly(-1)
        // Remaining-license addendum (blocked-encoded modules):
        Zp4GalleryEntryFingerprint.method.returnEarly(-1)
        Zp4GalleryWorkerFingerprint.method.returnEarly(-1)
        Mq4EntryFingerprint.method.returnEarly(-1)
        Mq4WorkerFingerprint.method.returnEarly(-1)
        Sj4SyncEntryFingerprint.method.returnEarly(-1)

        // --- Secondary-decoder alignment: single index -> primary valid byte. ---
        // aq4.g(63): 0x5a -> 0x5d (workout laps caller compares entry == g(63)).
        Aq4SecondaryDecoderFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, 0x3f
                if-ne p0, v0, :morphe_decoder_orig
                const/16 v0, 0x5d
                return v0
                :morphe_decoder_orig
                nop
            """,
        )

        // e05.j(76): 0x53 -> 0x5b (SMS listener compares entry == j(76)).
        E05SecondaryDecoderFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, 0x4c
                if-ne p0, v0, :morphe_decoder_orig
                const/16 v0, 0x5b
                return v0
                :morphe_decoder_orig
                nop
            """,
        )

        // cy4.y(118): 0x66 -> 0x2e (notification settings caller compares == y(118)).
        Cy4SecondaryDecoderFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, 0x76
                if-ne p0, v0, :morphe_decoder_orig
                const/16 v0, 0x2e
                return v0
                :morphe_decoder_orig
                nop
            """,
        )

        // pv4.D(39): 50 -> 22 (WorkoutDetailsActivity caller compares == D(39);
        // LSActivity compares == N(69)=22, the primary valid byte returned above).
        Pv4SecondaryDecoderFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, 0x27
                if-ne p0, v0, :morphe_decoder_orig
                const/16 v0, 0x16
                return v0
                :morphe_decoder_orig
                nop
            """,
        )
    }
}
