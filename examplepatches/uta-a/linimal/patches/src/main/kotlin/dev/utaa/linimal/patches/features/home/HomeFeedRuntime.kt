package dev.utaa.linimal.patches.features.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import dev.utaa.linimal.patches.util.BOOLEAN
import dev.utaa.linimal.patches.util.ComposeCoreRuntimeTypes
import dev.utaa.linimal.patches.util.INT
import dev.utaa.linimal.patches.util.STRING
import dev.utaa.linimal.patches.util.VOID

private const val MATOME_PAYLOAD_ANCHOR = "GcsHomeFeedMatomeSingle(item="

/**
 * Home26 Feed の各 module renderer が共通で受け取る feed module state interface（26.16.0 では `Lsg2/h;`）を、
 * `GcsHomeFeedMatomeSingle` の renderer シグネチャ `(String, payload, state, Composer, int)V` から導出します。
 */
internal fun BytecodePatchContext.resolveHomeFeedModuleState(compose: ComposeCoreRuntimeTypes): String? {
    val payloadType = Fingerprint(strings = listOf(MATOME_PAYLOAD_ANCHOR))
        .matchAllOrNull()
        .orEmpty()
        .map { it.originalClassDef.type }
        .toSet()
        .singleOrNull() ?: return null

    val renderers = Fingerprint(
        returnType = VOID,
        custom = { method, _ ->
            val params = method.parameterTypes.map(CharSequence::toString)
            params.size == 5 &&
                params[0] == STRING &&
                params[1] == payloadType &&
                params[3] == compose.composer &&
                params[4] == INT &&
                params[2] != compose.composer &&
                !params[2].startsWith("Ljava/") &&
                classDefByOrNull(params[2])?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } == true
        },
        filters = listOf(
            methodCall(
                definingClass = compose.composerImpl,
                name = compose.shouldExecuteMethod,
                parameters = listOf(INT, BOOLEAN),
                returnType = BOOLEAN,
                opcode = Opcode.INVOKE_VIRTUAL,
            ),
            methodCall(
                definingClass = compose.composerImpl,
                name = compose.skipToGroupEndMethod,
                parameters = emptyList(),
                returnType = VOID,
                opcode = Opcode.INVOKE_VIRTUAL,
            ),
            methodCall(
                definingClass = compose.composerImpl,
                name = compose.endRestartGroupMethod,
                parameters = emptyList(),
                returnType = compose.endRestartGroupResult,
                opcode = Opcode.INVOKE_VIRTUAL,
            ),
        ),
    ).matchAllOrNull().orEmpty()

    return renderers.singleOrNull()?.originalMethod?.parameterTypes?.get(2)?.toString()
}
