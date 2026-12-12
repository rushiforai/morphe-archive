/*
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 *
 * Ported from the Solid Explorer 3.6.1 "Enable Pro" patch in hoo-dles/morphe-patches
 * (GPLv3), re-resolved for 3.6.4, unchanged in 3.6.5 and re-resolved for 3.7.0b.
 *
 * The `isPro()` condition is adapted from the "Unlock Pro" patch in
 * BholeyKaBhakt/android-patches-xtra (GPLv3).
 */

package dev.hyzor.patches.solidexplorer.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import dev.hyzor.patches.solidexplorer.shared.Constants.LICENSE_DETAILS
import dev.hyzor.patches.solidexplorer.shared.Constants.LICENSE_STATE
import dev.hyzor.patches.solidexplorer.shared.Constants.LICENSING_MANAGER

/**
 * `LicenseDetails.<init>(LicenseState, String, Long, Long, String, int)V` — the record the
 * whole licensing stack reads, so the one place where the licence state can be forged.
 *
 * In 3.7.0b the class is `lc4` in the default package and there is exactly one constructor:
 * the six-argument one, with the trailing `int` carrying Kotlin's default-argument mask
 * inline (in 3.6.5 the five-argument body and a synthetic delegating constructor were
 * separate). The parameters are still pinned so a future synthetic overload cannot be
 * matched by accident.
 *
 * [dev.hyzor.patches.solidexplorer.pro.enableProPatch] needs the obfuscated name of the
 * `LicenseState` field that this constructor writes, so the filter below pins exactly that
 * write instead of the field's single-letter name:
 *
 *   iput-object p1, p0, LicenseDetails;->a:Lpl/solidexplorer/licensing/LicenseState;
 */
object LicenseDetailsCtorFingerprint : Fingerprint(
    definingClass = LICENSE_DETAILS,
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        LICENSE_STATE,
        "Ljava/lang/String;",
        "Ljava/lang/Long;",
        "Ljava/lang/Long;",
        "Ljava/lang/String;",
        "I",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = LICENSE_DETAILS,
            type = LICENSE_STATE,
        ),
    ),
)

/**
 * `LicenseDetails.isPro()Z` — "the state is SUBSCRIBER or PREMIUM_PRO" — the hook's condition.
 *
 * In 3.7.0b it is `lc4.b()`: `ordinal() == 5 || ordinal() == 6`. Fidelity matters here, so
 * the fingerprint is structural rather than the letter: the two sibling predicates on the
 * same class are `a()` (isLicensed: `isPro() || state == LEGACY_PREMIUM`, which calls this
 * method) and `c()` (isStateResolved: three `LicenseState` comparisons, no `ordinal()` call).
 * Only `b()` calls `Enum.ordinal()` against the literals 5 and 6, which are the SUBSCRIBER
 * and PREMIUM_PRO positions in `LicenseState`'s declaration order.
 */
object LicenseDetailsIsProFingerprint : Fingerprint(
    definingClass = LICENSE_DETAILS,
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/lang/Enum;",
            name = "ordinal",
        ),
        literal(5),
        literal(6),
    ),
)

/**
 * `LicensingManager.initialize(...)` — the only place the `isInitialized` flag is set (its
 * sole `sput-boolean`, at the end, next to the `"initialize() done: state="` log line).
 * [enableProPatch] reads the flag's obfuscated field name from that write instead of
 * hard-coding it. The parameters pin the method (`k.d` in 3.7.0b) among the several
 * `Object`-returning suspend functions on the class; `Loa3;` is the licence-state resolver
 * and `Lw61;` the continuation, both obfuscated names in this build.
 */
object LicensingManagerInitializeFingerprint : Fingerprint(
    definingClass = LICENSING_MANAGER,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Landroid/app/Application;",
        "Loa3;",
        "Z",
        "I",
        "Lw61;",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("initialize() done: state="),
        fieldAccess(
            opcode = Opcode.SPUT_BOOLEAN,
            definingClass = LICENSING_MANAGER,
            type = "Z",
        ),
    ),
)

/**
 * `LicensingManager.<clinit>` — seeds the licence `StateFlow` with an `UNKNOWN` record and
 * the other statics. [enableProPatch] appends the `isInitialized = true` write at its end:
 * with the state forged to Pro the manager's own start-up is short-circuited (see the patch
 * docs), so the flag would otherwise stay false forever and every `isApplicable()` reader
 * would keep its feature hidden.
 */
object LicensingManagerClinitFingerprint : Fingerprint(
    definingClass = LICENSING_MANAGER,
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SPUT_OBJECT,
            definingClass = LICENSING_MANAGER,
            type = "Lf28;",
        ),
    ),
)
