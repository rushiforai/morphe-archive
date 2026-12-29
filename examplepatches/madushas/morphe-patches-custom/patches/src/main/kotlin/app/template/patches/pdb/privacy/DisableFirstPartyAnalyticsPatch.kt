package app.template.patches.pdb.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.pdb.PdbAnchors
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.patchLog
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Pdb's own analytics service (`metrics.personality-database.com`) has two
 * entry points:
 *
 *  - `GET/POST /metrics/ab` — Retrofit interface default helper `c(...)` calling
 *    abstract `b(url, ...)`; several A/B coroutine lambdas call it.
 *  - `POST /metrics/user_events/batch/v2` — private coroutine `q(...)` in the
 *    event-batch lambda, which calls abstract `a(url, body, continuation)`.
 *
 * Both are Kotlin suspend functions that return `kotlin.Unit` on completion.
 * Retrofit intercepts interface calls on its dynamic proxy, so the reliable
 * chokepoint is the two concrete call sites. We resolve the obfuscated `Unit`
 * singleton field from the original tail of the user-events method (in 2.145.0
 * `Ls4j;->a:Ls4j;`/`f12465a`), then replace both method bodies with
 * `sget-object v0, <unitField>; return-object v0`. The callers only compare the
 * result with COROUTINE_SUSPENDED, so an immediate Unit is safe and no HTTP
 * request is made.
 *
 * Account, chat, Soul, push and premium calls are on other endpoints and are
 * untouched. Server-side A/B assignment may differ while uploads are stopped.
 */
@Suppress("unused")
val pdbDisableFirstPartyAnalyticsPatch = bytecodePatch(
    name = "Disable first-party analytics",
    description = "Stops Pdb's own metrics uploads to metrics.personality-database.com " +
        "(/metrics/ab and /metrics/user_events/batch/v2) by short-circuiting the two " +
        "suspend call sites. Account, chat, Soul, push and premium calls are untouched; " +
        "server-side A/B assignment may differ.",
    default = true,
) {
    category("Privacy")
    compatibleWith(PDB_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("${PdbAnchors.EXTENSION_PREFIX}PdbSettingsStatus;", "firstPartyAnalytics")
        val eventsMethod = findMethodWithString(PdbAnchors.METRICS_EVENTS_URL)
        val abMethod = findMethodWithString(PdbAnchors.METRICS_AB_URL)
        val unitField = unitReturnField(eventsMethod)
        val unitReturn = "sget-object v0, ${unitField.definingClass}->${unitField.name}:${unitField.type}\nreturn-object v0"

        for (method in listOf(eventsMethod, abMethod)) {
            val mutable = mutableClassDefBy(method.definingClass).methods.firstOrNull {
                it.name == method.name &&
                    it.returnType == method.returnType &&
                    it.parameterTypes == method.parameterTypes
            } ?: throw PatchException("Pdb analytics target disappeared: ${method.definingClass}->${method.name}")
            mutable.clearBody()
            mutable.addInstructions(0, unitReturn)
            patchLog("Pdb first-party analytics: short-circuited ${method.definingClass}->${method.name}")
        }
    }
}

private fun BytecodePatchContext.findMethodWithString(needle: String): com.android.tools.smali.dexlib2.iface.Method {
    val matches = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
    classDefForEach { def ->
        for (method in def.methods) {
            val impl = method.implementation ?: continue
            val has = impl.instructions.any { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference
                ref is StringReference && ref.string == needle
            }
            if (has) matches += method
        }
    }
    return matches.singleOrNull()
        ?: throw PatchException(
            "Pdb analytics endpoint '$needle' matched ${matches.size} methods — re-audit the 2.145.0 dex",
        )
}

private fun unitReturnField(method: com.android.tools.smali.dexlib2.iface.Method): FieldReference {
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("Pdb analytics method has no body")
    val field = instructions.asReversed().mapNotNull { instruction ->
        if (instruction.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
        (instruction as? ReferenceInstruction)?.reference as? FieldReference
    }.firstOrNull { ref -> ref.type == ref.definingClass }
        ?: throw PatchException("Pdb analytics Unit singleton field not found — re-audit")
    return field
}
