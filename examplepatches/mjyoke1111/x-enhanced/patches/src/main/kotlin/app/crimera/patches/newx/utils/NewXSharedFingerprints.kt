package app.crimera.patches.newx.utils

import app.crimera.patches.common.parameterDescriptors
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.newx.models.ResolvedNewXInlineActionModels
import app.crimera.patches.newx.models.ResolvedNewXPostModels
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.literal
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val MAIN_ACTIVITY_DESCRIPTOR = "Lcom/x/android/main/MainActivity;"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private val STATIC_INVOKES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

internal object NewXMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_DESCRIPTOR,
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

internal object NewXMainActivityOnResumeFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_DESCRIPTOR,
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
)

internal object NewXUrlEntityFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/text/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("UrlEntity(displayUrl=")),
)

internal fun newXIconClinitFingerprint(drawableId: Long): Fingerprint =
    Fingerprint(
        definingClass = "Lcom/x/icons/",
        name = "<clinit>",
        returnType = "V",
        parameters = emptyList(),
        filters = listOf(literal(drawableId)),
    )

internal fun resolveNewXPostActionDispatch(
    postModels: ResolvedNewXPostModels,
    inlineActionModels: ResolvedNewXInlineActionModels,
    labelPrefix: String,
): MethodReference {
    val ensureBookmarkedMatch =
        requireExactlyOne(
            "NewX bookmark ensureBookmarked method",
            Fingerprint(
                returnType = "V",
                filters = listOf(string("BOOKMARK")),
                custom = { method, _ ->
                    method.parameterDescriptors().firstOrNull() == postModels.contextualPostDescriptor
                },
            ).scopedMatchAll(),
        )
    val calls =
        ensureBookmarkedMatch.originalMethod.instructions
            .mapNotNull { instruction ->
                if (instruction.opcode !in STATIC_INVOKES) return@mapNotNull null
                val ref = instruction.getReference<MethodReference>() ?: return@mapNotNull null
                val params = ref.parameterTypes.map(CharSequence::toString)
                if (ref.returnType == "V" &&
                    postModels.contextualPostDescriptor in params &&
                    inlineActionModels.postActionTypeDescriptor in params &&
                    STRING_DESCRIPTOR in params
                ) {
                    ref
                } else {
                    null
                }
            }.distinctBy(MethodReference::toString)
    return requireExactlyOne(
        "$labelPrefix in ${ensureBookmarkedMatch.originalMethod}",
        calls,
    )
}
