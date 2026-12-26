package app.morphe.patches.vix.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val LURA_PLAYER_DESCRIPTOR = "Lcom/akta/luraplayer/api/LuraPlayer;"
internal const val LURA_AD_DESCRIPTOR = "Lcom/akta/luraplayer/api/data/ad/LuraAd;"
internal const val LURA_ADS_CONFIG_DESCRIPTOR = "Lcom/akta/luraplayer/api/configs/ads/LuraAdsConfiguration;"
internal const val LURA_GENERIC_CONFIG_DESCRIPTOR = "Lcom/akta/luraplayer/api/configs/ads/LuraGenericConfiguration;"
internal const val LURA_SERVER_SIDE_CONFIG_DESCRIPTOR = "Lcom/akta/luraplayer/api/configs/ads/LuraServerSideConfiguration;"
internal const val LURA_NON_LINEAR_CONFIG_DESCRIPTOR = "Lcom/akta/luraplayer/api/configs/ads/LuraNonLinearConfiguration;"
internal const val LURA_SGAI_CONFIG_DESCRIPTOR = "Lcom/akta/luraplayer/api/configs/ads/LuraSgaiConfiguration;"
internal const val VIDEO_ITEM_PACKAGE_PREFIX = "Lcom/univision/descarga/presentation/models/video/"

internal object LuraGenericBreaksFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = LURA_GENERIC_CONFIG_DESCRIPTOR,
    parameters = listOf("L"),
    filters = listOf(
        string("Preroll url %s"),
        string("preroll"),
    ),
    custom = { method, _ ->
        method.parameterTypes.singleOrNull()?.startsWith(VIDEO_ITEM_PACKAGE_PREFIX) == true
    },
)

internal object LuraServerSideConfigFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = LURA_SERVER_SIDE_CONFIG_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(
        string("gam"),
        string("lura"),
        string("pod-serve"),
    ),
)

internal object LuraPauseAdGateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("com.google.android.tv"),
        methodCall(definingClass = "Landroid/content/pm/PackageManager;", name = "hasSystemFeature"),
    ),
    custom = { _, classDef ->
        classDef.methods.any { it.returnType == LURA_SERVER_SIDE_CONFIG_DESCRIPTOR }
    },
)

internal object LuraPauseAndPrerollParserFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        string("dfp_cust_params"),
        string("APS stream change -> re-baseline item=%s programId=%s (no refresh)"),
    ),
    custom = { method, _ ->
        method.parameterTypes.singleOrNull()?.startsWith(VIDEO_ITEM_PACKAGE_PREFIX) == true
    },
)

internal object PauseAdsConfigDtoFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("PauseAdsConfigDto(enabled="),
    ),
)

internal object LuraNonLinearConfigFingerprint : Fingerprint(
    returnType = LURA_NON_LINEAR_CONFIG_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(
        string("generic"),
    ),
)

internal object LuraSgaiConfigEnabledFingerprint : Fingerprint(
    definingClass = LURA_SGAI_CONFIG_DESCRIPTOR,
    name = "getEnabled",
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList(),
)

internal object VideoFeaturesDtoFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string(", shouldEnabledAmazonAPS="),
        string(", restrictDataProcessing="),
    ),
)

internal object UpNextUpsellShowFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("upNextUpsellImage"),
        fieldAccess(
            definingClass = "Lcom/univision/descarga/presentation/models/video/VideoEvents;",
            name = "SHOW_UPSELL_UI",
        ),
    ),
)

internal object TvUpNextUpsellShowFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("upNextUpsellSubscribeButton"),
    ),
)

internal object LuraConfigUtilsAdsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = LURA_ADS_CONFIG_DESCRIPTOR,
    filters = listOf(
        string("https://pubads.g.doubleclick.net/gampad/ads?", comparison = StringComparisonType.STARTS_WITH),
        string("pod-serve"),
    ),
)

internal object ImaAdTagUriBuilderFingerprint : Fingerprint(
    definingClass = "Lcom/univision/descarga/videoplayer/AdsWrapper;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("country"),
    ),
)

internal object AktaOnAdStartedFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(LURA_AD_DESCRIPTOR),
    filters = listOf(
        methodCall(definingClass = "Lcom/akta/luraplayer/api/data/ad/LuraAdBreak;", name = "getTotalAds"),
        methodCall(definingClass = LURA_AD_DESCRIPTOR, name = "getSkipOffset"),
    ),
)

internal object BrazeDisplayInAppMessageFingerprint : Fingerprint(
    definingClass = "Lcom/braze/ui/inappmessage/BrazeInAppMessageManager;",
    name = "displayInAppMessage",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lcom/braze/models/inappmessage/IInAppMessage;", "Z", "L"),
)


internal object InAppReviewPromptFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lcom/google/android/play/core/review/c;", name = "a"),
        string("requestReviewFlow(...)"),
    ),
)

internal object CanShowPremiumButtonBridgeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.SYNTHETIC),
    returnType = "Z",
    filters = listOf(
        string("Super calls with default arguments not supported in this target, function: canShowPremiumButton"),
    ),
)

internal fun resolveBooleanFieldFromToString(toStringMethod: Method, label: String): FieldReference {
    val insns = toStringMethod.implementation?.instructions?.toList()
        ?: throw PatchException("No implementation in ${toStringMethod.definingClass}->${toStringMethod.name}")
    val labelIdx = insns.indexOfFirst { insn ->
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            insn.getReference<StringReference>()?.string == label
    }
    if (labelIdx < 0) {
        throw PatchException("Label \"$label\" not found in ${toStringMethod.definingClass}->${toStringMethod.name}")
    }
    val appendBoolIdx = ((labelIdx + 1) until insns.size).firstOrNull { idx ->
        val ref = insns[idx].getReference<MethodReference>()
        ref?.definingClass == "Ljava/lang/StringBuilder;" &&
            ref.name == "append" &&
            ref.parameterTypes.map { it.toString() } == listOf("Z")
    } ?: throw PatchException("StringBuilder.append(Z) not found after \"$label\" in ${toStringMethod.definingClass}->${toStringMethod.name}")
    val appendInsn = insns[appendBoolIdx] as? FiveRegisterInstruction
        ?: throw PatchException("Unexpected append(Z) format in ${toStringMethod.definingClass}->${toStringMethod.name}")
    var reg = appendInsn.registerD
    for (idx in (appendBoolIdx - 1) downTo 0) {
        val insn = insns[idx]
        when (insn.opcode) {
            Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> {
                val move = insn as? TwoRegisterInstruction ?: continue
                if (move.registerA == reg) {
                    reg = move.registerB
                }
            }
            Opcode.IGET_BOOLEAN -> {
                val iget = insn as? OneRegisterInstruction ?: continue
                if (iget.registerA == reg) {
                    return insn.getReference<FieldReference>()
                        ?: throw PatchException("Missing FieldReference on iget-boolean in ${toStringMethod.definingClass}->${toStringMethod.name}")
                }
            }
            else -> Unit
        }
    }
    throw PatchException("Could not resolve boolean field for \"$label\" in ${toStringMethod.definingClass}->${toStringMethod.name}")
}

internal fun findBooleanFieldGetters(classDef: ClassDef, field: FieldReference): List<Method> =
    classDef.methods.filter { method ->
        method.returnType == "Z" &&
            method.parameterTypes.isEmpty() &&
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.IGET_BOOLEAN && insn.getReference<FieldReference>() == field
            } == true
    }
