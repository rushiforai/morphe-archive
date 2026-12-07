package app.fyfix.patches.vneditor.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/*
 * Fingerprint strategy for VN (com.frontrow.vlog):
 *
 * VN's Pro entitlement is consulted in a couple of client-side gates. They
 * are matched structurally so the patches survive R8 renames across updates:
 *
 *  - PremiumManage.isPro is matched through the persistent "FORCE_PRO"
 *    SharedPreferences key it reads (the class itself is renamed by R8,
 *    e.g. o50.m.c in 2.2x builds). This is the core gate.
 *  - Facades that re-expose the entitlement are matched through their call
 *    into PremiumManage instead of by method name: PremiumServiceImpl's
 *    boolean getter in 2.2x builds, and the keep-named "isPremium" in
 *    2.12.x. Matching a facade by name only is not an option — the method
 *    was named "e" up to 2.22.1 and R8 renamed it in 2.26.2, which is what
 *    broke the 1.2.0 release (issue #2).
 *
 * Originally developed against VN 2.12.0 in Paresh-Maheshwari/paresh-patches
 * (GPL-3.0) and reworked by riky-dev to survive obfuscation; adapted here.
 */

/** PremiumManage.isPro — matched via the FORCE_PRO SharedPreferences key. The core gate. */
object PremiumManageIsProFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("FORCE_PRO"),
)

/**
 * PremiumServiceImpl boolean getter — facade over PremiumManage, matched
 * structurally through its call into the core gate's class.
 *
 * The filter resolves through [PremiumManageIsProFingerprint], so that
 * fingerprint must have matched before this one is used. Only use it after
 * a successful [PremiumManageIsProFingerprint.matchOrNull], see [vnPremiumPatch].
 */
object PremiumServiceIsProFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/vlog/service/PremiumServiceImpl;",
    isStatic = false,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = { PremiumManageIsProFingerprint.originalClassDef })
    ),
)

/**
 * Same facade as [PremiumServiceIsProFingerprint], for builds where
 * PremiumManage is not renamed and keeps its source name.
 */
object PremiumServiceIsProByNameFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/vlog/service/PremiumServiceImpl;",
    isStatic = false,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Lcom/frontrow/credit/ui/premium/PremiumManage;")
    ),
)

/**
 * Historic facade name ("e", stable from 2.12.0 through 2.22.1, renamed by
 * R8 in 2.26.2). Kept as a last resort for builds where the structural
 * filters cannot match.
 */
object PremiumServiceLegacyNameFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/vlog/service/PremiumServiceImpl;",
    name = "e",
    isStatic = false,
    returnType = "Z",
    parameters = listOf(),
)

/** 2.12.x keep-named facade, from Paresh-Maheshwari/paresh-patches. */
object IsPremiumFingerprint : Fingerprint(
    name = "isPremium",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Lcom/frontrow/credit/ui/premium/PremiumManage;")
    ),
)

/** MainFragmentBottomNavigatorLayout.setShowProItem — Pro/crown tab gate. */
object SetShowProItemFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/vlog/ui/widget/MainFragmentBottomNavigatorLayout;",
    name = "setShowProItem",
    returnType = "V",
    parameters = listOf("Z"),
)
