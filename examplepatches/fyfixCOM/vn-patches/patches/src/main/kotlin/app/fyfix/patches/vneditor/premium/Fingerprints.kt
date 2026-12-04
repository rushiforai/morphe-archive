package app.fyfix.patches.vneditor.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

/*
 * Fingerprint strategy for VN (com.frontrow.vlog):
 *
 * VN's Pro entitlement is consulted in a couple of client-side gates. We match
 * them structurally instead of by exact obfuscated class name so the patches
 * survive R8 renames across app updates:
 *
 *  - PremiumServiceImpl.e() is a keep-name facade over PremiumManage
 *    (confirmed stable from 2.12.0 through 2.22.1).
 *  - PremiumManage.isPro is matched through the persistent "FORCE_PRO"
 *    SharedPreferences key it reads (the class itself is renamed by R8,
 *    e.g. o50.m.c in 2.2x builds).
 *
 * Originally developed against VN 2.12.0 in Paresh-Maheshwari/paresh-patches
 * (GPL-3.0) and reworked by riky-dev to survive obfuscation; adapted here.
 */

/** PremiumServiceImpl.e() — stable keep-name facade over PremiumManage. */
object PremiumServiceIsProFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/vlog/service/PremiumServiceImpl;",
    name = "e",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
)

/** PremiumManage.isPro — matched via the FORCE_PRO SharedPreferences key. */
object PremiumManageIsProFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("FORCE_PRO"),
)

/** MainFragmentBottomNavigatorLayout.setShowProItem — Pro/crown tab gate. */
object SetShowProItemFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/vlog/ui/widget/MainFragmentBottomNavigatorLayout;",
    name = "setShowProItem",
    returnType = "V",
    parameters = listOf("Z"),
)
