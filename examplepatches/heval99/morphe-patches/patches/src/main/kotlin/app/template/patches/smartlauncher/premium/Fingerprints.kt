/*
 * Ported from MrCool-888/mrcool-patches (GPL-3.0), adapted from hoo-dles/morphe-patches
 * (copyright 2026 Hoo-dles, GPL-3.0). See the commit trailer and NOTICE.
 */

package app.template.patches.smartlauncher.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

// The PurchasableItems holder's static initializer: "unlockpro" first, then the "lifetime"
// item built and stored. The second SPUT_OBJECT names the lifetime item field.
object PurchaseItemsCtor : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    strings = listOf("unlockpro"),
    filters = listOf(
        string("lifetime"),
        opcode(Opcode.INVOKE_DIRECT_RANGE),
        opcode(Opcode.SPUT_OBJECT),
        opcode(Opcode.NEW_INSTANCE),
    ),
)

object HasChangedIntentFingerprint : Fingerprint(
    classFingerprint = PurchaseItemsCtor,
    strings = listOf("ginlemon.action.hasPremiumAccessChanged"),
)

// The item's own setter/getter, matched inside the PurchasableItem class.
object PurchasableItemSetFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "V",
)

object PurchasableItemGetFingerprint : Fingerprint(
    parameters = listOf(),
    returnType = "Z",
)

// Play Billing returns no purchases for a sideloaded app; this refresh treats the empty list
// as authoritative and revokes the local licence. Its last boolean is the revoke flag.
// 2026-11-30 (6.6 build 029): the first parameter is an R8-renamed class (Lk19; in 026, La79; in
// 029), so it is matched as any object; the method reads the "billing_legacy_grants" preferences,
// which pins it to the refresh (the only (L, ArrayList, Z, App)V in 029).
object LicenseRefreshFingerprint : Fingerprint(
    parameters = listOf(
        "L",
        "Ljava/util/ArrayList;",
        "Z",
        "Lginlemon/flower/App;",
    ),
    returnType = "V",
    strings = listOf("billing_legacy_grants"),
)

object GetAppFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(),
    returnType = "Lginlemon/flower/App;",
)
