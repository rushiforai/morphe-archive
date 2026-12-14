package app.xposed.patches.twitter.badges

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import app.xposed.patches.twitter.Constants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MODIFIER = "Landroidx/compose/ui/Modifier;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val STRING = "Ljava/lang/String;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"

internal object NewXApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/x/android/XApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal object NewXGraphqlApiClassFingerprint : Fingerprint(
    strings = listOf("GraphqlApiImpl", "GraphqlApiImpl-unresolved-"),
)

internal object NewXGraphqlApiConstructorFingerprint : Fingerprint(
    classFingerprint = NewXGraphqlApiClassFingerprint,
    name = "<init>",
    returnType = "V",
)

internal object NewXProfileAboutMetadataToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf(
        "ProfileAboutMetadata(basedInCountry=",
        ", appSource=",
        ", affiliateData=",
        ", isLocationAccurate=",
    ),
)

internal object NewXAffiliateDataToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("AffiliateData(url=", ", username="),
)

internal object AboutFieldsExtensionFingerprint : Fingerprint(
    definingClass = HOOKS_CLASS,
    name = "aboutFields",
)

internal object NewXUserEventReporterFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/x/thrift/clientapp/gen/LogEvent;", "Z"),
    strings = listOf("Skipping event with empty event name", "android:"),
)

internal object NewXAffiliateBadgeToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("Affiliate(contentDescription=", ", badgeImageUrl=", ", onClickOpenUrl="),
)

/** Single-line user header (timeline posts, replies, quotes). */
internal object NewXUserHeaderSingleLineFingerprint : Fingerprint(
    definingClass = "Lcom/x/ui/common/user/",
    isStatic = true,
    returnType = "V",
    strings = listOf("badgeLayoutId"),
    custom = { method, _ ->
        val params = method.parameterTypes.map { it.toString() }
        params.size >= 14 &&
            params[0] == STRING &&
            params[1] == MODIFIER &&
            params[2].startsWith("Lkotlinx/collections/immutable/") &&
            params[3] == STRING &&
            COMPOSER in params &&
            params.takeLast(3) == listOf("I", "I", "I")
    },
)

/** Two-line user header (focal post detail, media viewer, tooltips). */
internal object NewXUserHeaderTwoLineFingerprint : Fingerprint(
    definingClass = "Lcom/x/ui/common/user/",
    isStatic = true,
    returnType = "V",
    custom = { method, _ ->
        val params = method.parameterTypes.map { it.toString() }
        params.size >= 14 &&
            params[0] == STRING &&
            params[1] == STRING &&
            params[2].startsWith("Lkotlinx/collections/immutable/") &&
            params[3] == MODIFIER &&
            COMPOSER in params &&
            params.takeLast(3) == listOf("I", "I", "I")
    },
)

/** FocalPostState.toString(); names the TimelinePostState interface field. */
internal object NewXFocalPostStateToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("FocalPostState(timelinePostState="),
)

/** AvailablePost.toString(); names the post author field. */
internal object NewXAvailablePostToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("AvailablePost(entryId=", ", author="),
)

internal object NewXMutableIntStateToStringFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/runtime/",
    name = "toString",
    strings = listOf("MutableIntState(value="),
)

internal object NewXModifierCompanionToStringFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/",
    name = "toString",
    interfaces = listOf(MODIFIER),
    strings = listOf("Modifier"),
)

internal object NewXDrawContentFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/node/",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("Attempting to drawContent for a `null` node.", StringComparisonType.STARTS_WITH),
    ),
)

internal object NewXDrawParamsToStringFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/graphics/drawscope/",
    name = "toString",
    strings = listOf("DrawParams(density=", ", canvas=", ", size="),
)

/** Modifier.size(width, height): constructs SizeElement(w, h, w, h, enforceIncoming = true). */
internal object NewXModifierSizeFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/foundation/layout/",
    isStatic = true,
    returnType = MODIFIER,
    parameters = listOf(MODIFIER, "F", "F"),
    custom = { method, _ ->
        val insns = method.implementation?.instructions?.toList().orEmpty()
        val hasSizeInit = insns.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.name == "<init>" &&
                ref.parameterTypes.map { it.toString() } == listOf("F", "F", "F", "F", "Z")
        }
        val enforcesIncoming = insns.any { insn ->
            insn.opcode == Opcode.CONST_4 && (insn as NarrowLiteralInstruction).narrowLiteral == 1
        }
        hasSizeInit && enforcesIncoming
    },
)

/** Modifier.clickable$default(modifier, enabled, onClickLabel, role, interactionSource, onClick, mask). */
internal object NewXModifierClickableFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/foundation/",
    isStatic = true,
    returnType = MODIFIER,
    custom = { method, _ ->
        val params = method.parameterTypes.map { it.toString() }
        params.size == 7 &&
            params[0] == MODIFIER &&
            params[1] == "Z" &&
            params[2] == STRING &&
            params[3].startsWith("Landroidx/compose/ui/semantics/") &&
            params[4].startsWith("Landroidx/compose/foundation/interaction/") &&
            params[5] == FUNCTION0 &&
            params[6] == "I"
    },
)

internal object NewXBoxFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/foundation/layout/",
    isStatic = true,
    returnType = "V",
    parameters = listOf(MODIFIER, COMPOSER, "I"),
)

internal object NewXSmallPersistentVectorFingerprint : Fingerprint(
    definingClass = "Lkotlinx/collections/immutable/implementations/immutableList/",
    name = "<init>",
    parameters = listOf("[Ljava/lang/Object;"),
    returnType = "V",
)
