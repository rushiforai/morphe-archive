package app.bin0culars.patches.reddit.layout.customfeedsrow

import app.bin0culars.patches.reddit.layout.fullscreenreply.fail
import app.bin0culars.patches.reddit.layout.glassnav.orThrow
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val HEADER_ITEM_TYPE = "Lcom/reddit/screens/drawer/community/HeaderItem;"
internal const val COMMUNITY_ICON_TYPE = "Lcom/reddit/presentation/subreddit/view/CommunityIcon;"
internal const val SUBREDDIT_ICON_URL_TYPE = "Lcom/reddit/presentation/subreddit/view/SubredditIcon\$Url;"
internal const val SUBREDDIT_ICON_DEFAULT_TYPE = "Lcom/reddit/presentation/subreddit/view/SubredditIcon\$Default;"
internal const val PROFILE_VERIFICATION_STATUS_TYPE = "Lcom/reddit/useridentity/ProfileVerificationStatus;"
internal const val STRING_TYPE = "Ljava/lang/String;"

private val COMMUNITY_ROW_PREFIX = listOf(
    "J",
    COMMUNITY_ICON_TYPE,
    STRING_TYPE,
    STRING_TYPE,
    STRING_TYPE,
    STRING_TYPE,
    "Ljava/lang/Boolean;",
    "Z",
)

internal data class DividerSpec(
    val type: String,
    val ctorRef: MethodReference,
)

internal fun MethodReference.toSmali(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

internal fun FieldReference.toSmali(): String =
    "$definingClass->$name:$type"

internal fun Instruction.invokeRefOrNull(op: Opcode, rangeOp: Opcode): MethodReference? {
    if (opcode != op && opcode != rangeOp) return null
    return (this as? ReferenceInstruction)?.reference as? MethodReference
}

internal fun makeHeaderItemConstructorPublic() {
    val headerItemClass = mutableClassDefBy(HEADER_ITEM_TYPE)
    val ctor = headerItemClass.methods.firstOrNull { method ->
        method.name == "<init>" &&
            method.returnType == "V" &&
            method.parameterTypes.map { it.toString() } == listOf(STRING_TYPE, "I", STRING_TYPE, "I")
    }.orThrow("Could not find HeaderItem constructor in $HEADER_ITEM_TYPE")
    ctor.accessFlags = (ctor.accessFlags and AccessFlags.PRIVATE.value.inv()) or AccessFlags.PUBLIC.value
}

internal fun verifyIconAndVerificationClasses() {
    val urlClass = classDefByOrNull(SUBREDDIT_ICON_URL_TYPE)
        .orThrow("Could not find $SUBREDDIT_ICON_URL_TYPE")
    if (urlClass.methods.none {
            it.name == "<init>" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Integer;", STRING_TYPE)
        }
    ) {
        fail("Missing expected constructor in $SUBREDDIT_ICON_URL_TYPE")
    }
    val defaultClass = classDefByOrNull(SUBREDDIT_ICON_DEFAULT_TYPE)
        .orThrow("Could not find $SUBREDDIT_ICON_DEFAULT_TYPE")
    if (defaultClass.methods.none {
            it.name == "<init>" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Z", "Ljava/lang/Integer;")
        }
    ) {
        fail("Missing expected constructor in $SUBREDDIT_ICON_DEFAULT_TYPE")
    }
    val statusClass = classDefByOrNull(PROFILE_VERIFICATION_STATUS_TYPE)
        .orThrow("Could not find $PROFILE_VERIFICATION_STATUS_TYPE")
    if (statusClass.staticFields.none { it.name == "NOT_VERIFIED" && it.type == PROFILE_VERIFICATION_STATUS_TYPE }) {
        fail("Missing NOT_VERIFIED field in $PROFILE_VERIFICATION_STATUS_TYPE")
    }
}

internal fun resolveHeaderModelType(favoritesCall: MethodReference): String {
    val headerModelType = favoritesCall.parameterTypes.getOrNull(2)?.toString()
        .orThrow("Favorites section call missing 3rd parameter: ${favoritesCall.toSmali()}")
    val headerClass = classDefByOrNull(headerModelType)
        .orThrow("Could not find section header model class $headerModelType")
    val expectedParams = listOf("J", HEADER_ITEM_TYPE, "Z", STRING_TYPE, "Z")
    val hasCtor = headerClass.methods.any { method ->
        method.name == "<init>" &&
            method.returnType == "V" &&
            (method.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
            method.parameterTypes.map { it.toString() } == expectedParams
    }
    if (!hasCtor) {
        fail("Section header model $headerModelType missing expected constructor")
    }
    return headerModelType
}

internal fun resolveDividerSpec(favoritesCall: MethodReference): DividerSpec {
    val sectionHelperClass = classDefByOrNull(favoritesCall.definingClass)
        .orThrow("Could not find section helper class ${favoritesCall.definingClass}")
    val expectedParams = favoritesCall.parameterTypes.map { it.toString() }
    val sectionHelper = sectionHelperClass.methods.firstOrNull { method ->
        method.name == favoritesCall.name &&
            method.returnType == favoritesCall.returnType &&
            method.parameterTypes.map { it.toString() } == expectedParams
    }.orThrow("Could not find section helper method ${favoritesCall.toSmali()}")

    val instructions = sectionHelper.implementation?.instructions?.toList().orEmpty()
    val newInstanceIdx = instructions.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE }
    if (newInstanceIdx == -1) {
        fail("Could not find divider NEW_INSTANCE in ${favoritesCall.toSmali()}")
    }
    val dividerType = ((instructions[newInstanceIdx] as? ReferenceInstruction)?.reference as? TypeReference)
        ?.type
        .orThrow("Divider NEW_INSTANCE missing TypeReference in ${favoritesCall.toSmali()}")

    val ctorRef = instructions.drop(newInstanceIdx + 1).firstNotNullOfOrNull { instr ->
        if (instr.opcode == Opcode.INVOKE_DIRECT) {
            ((instr as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { it.name == "<init>" && it.parameterTypes.isEmpty() }
        } else {
            null
        }
    }.orThrow("Could not find divider no-arg <init> after NEW_INSTANCE in ${favoritesCall.toSmali()}")

    return DividerSpec(dividerType, ctorRef)
}

internal fun resolveRowModelConstructor(): MethodReference {
    val matches = mutableListOf<MethodReference>()
    classDefForEach { classDef ->
        val ctors = classDef.methods.filter { method ->
            if (method.name != "<init>" || method.returnType != "V") return@filter false
            if ((method.accessFlags and AccessFlags.PUBLIC.value) == 0) return@filter false
            val params = method.parameterTypes.map { it.toString() }
            params.size in 12..13 &&
                params.take(8) == COMMUNITY_ROW_PREFIX &&
                params[9] == PROFILE_VERIFICATION_STATUS_TYPE &&
                params[10] == STRING_TYPE &&
                params[11] == "Z" &&
                (params.size == 12 || params[12] == "I")
        }
        if (ctors.isNotEmpty()) {
            matches.add(ctors.minBy { it.parameterTypes.size })
        }
    }
    if (matches.size != 1) {
        fail("Expected 1 community row model constructor, found ${matches.size}")
    }
    return matches.single()
}
