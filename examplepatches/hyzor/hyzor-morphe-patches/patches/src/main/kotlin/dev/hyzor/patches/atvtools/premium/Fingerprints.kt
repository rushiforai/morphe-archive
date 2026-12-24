/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the atvTools patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 2.0.0 build 66.
 */

package dev.hyzor.patches.atvtools.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import dev.hyzor.patches.atvtools.shared.Constants.APP
import dev.hyzor.patches.atvtools.shared.Constants.PREMIUM_ACTIVITY
import dev.hyzor.patches.atvtools.shared.Constants.PURCHASE_JSON_PREFIX

/**
 * The Play Billing helper constructor (`LN8/e;-><init>(App, List)V` in build 66).
 *
 * R8 renames the class and the field names, so the fingerprint anchors on the constructor's
 * signature, the two BillingClient library error strings it throws, and the three
 * `iput-object` field stores that wire its `purchases` flow: the product list, the backing
 * `MutableStateFlow`, and the exposed `StateFlow`.
 */
internal object BillingHelperConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(APP, "Ljava/util/List;"),
    strings = listOf(
        "Please provide a valid listener for purchases updates.",
        "Pending purchases for one-time products must be supported.",
    ),
    filters = listOf(
        fieldAccess(type = "Ljava/util/List;", opcode = Opcode.IPUT_OBJECT),
        fieldAccess(type = "Lkotlinx/coroutines/flow/MutableStateFlow;", opcode = Opcode.IPUT_OBJECT),
        fieldAccess(type = "Lkotlinx/coroutines/flow/StateFlow;", opcode = Opcode.IPUT_OBJECT),
    ),
)

/**
 * The Play Billing `Purchase` model (`LH4/j;` in build 66), anchored by its `toString()`
 * literal; the class name is obfuscated and moves between builds.
 */
internal object PurchaseToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(PURCHASE_JSON_PREFIX),
)

/** The premium upsell activity's `onCreate(Bundle)`; finishes the activity when patched. */
internal object PremiumActivityOnCreateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(methodCall(name = "onCreate", opcode = Opcode.INVOKE_SUPER)),
    custom = { _, classDef -> classDef.type == PREMIUM_ACTIVITY },
)
