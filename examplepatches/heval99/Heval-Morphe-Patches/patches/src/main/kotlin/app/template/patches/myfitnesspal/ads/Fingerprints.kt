package app.template.patches.myfitnesspal.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val ENTITLEMENTS = "Lcom/myfitnesspal/queryenvoy/domain/model/subscriptions/entitlements/"
internal const val FEATURE = "${ENTITLEMENTS}Feature;"
internal const val ENTITLEMENT = "${ENTITLEMENTS}Entitlement;"

/**
 * The entitlement check every ad decision goes through, `hasFeature(feature): Boolean`: it maps the
 * feature to its Entitlement and answers `entitlement == Entitled`. Found by shape (returns Boolean,
 * takes one Feature, compares with `Entitlement.Entitled` using if-ne); the sibling `isVisible`
 * check compares with `Hidden` and the interface declaration has no body.
 */
internal object FeatureEntitledFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(FEATURE),
    filters = listOf(
        fieldAccess(definingClass = ENTITLEMENT, name = "Entitled", opcode = Opcode.SGET_OBJECT),
        opcode(Opcode.IF_NE),
    ),
    custom = { method, _ -> method.implementation != null },
)

/**
 * The flow collector that turns the server's feature map into the "ad free" Boolean (the state the
 * banner gate collects): it reads `Feature.AdFree` from the map and emits `entitlement == Entitled`.
 * The Flow `emit` name is part of the kotlinx API; the AdFree read is unique to this method.
 */
internal object AdFreeFlowEmitFingerprint : Fingerprint(
    name = "emit",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(definingClass = FEATURE, name = "AdFree", opcode = Opcode.SGET_OBJECT),
        fieldAccess(definingClass = ENTITLEMENT, name = "Entitled", opcode = Opcode.SGET_OBJECT),
    ),
    custom = { method, _ -> method.implementation != null },
)
