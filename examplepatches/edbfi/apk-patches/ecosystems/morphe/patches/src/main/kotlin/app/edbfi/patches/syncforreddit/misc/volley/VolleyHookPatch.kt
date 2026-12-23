// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.volley

import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.extension.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Lets the extension answer a Volley request before the app sends it; a null answer sends the app's request. */
internal val volleyHookPatch =
    patch {
        dependsOn(extensionPatch)

        execute {
            val performRequest = PerformRequestFingerprint.matchSingle().method
            // The hook's result goes in v0, which must be a local, not the request parameter.
            if ((performRequest.implementation?.registerCount ?: 0) < 3) throw PatchException("performRequest has no local register")
            // performRequest asks Sync's helper for its client just before it sends: the answers use the same one.
            val getters = performRequest.instructions.filter { it.opcode == Opcode.INVOKE_STATIC }.mapNotNull { it.getReference<MethodReference>() }
                .filter { it.returnType == "Lokhttp3/OkHttpClient;" && it.parameterTypes.isEmpty() }
            val getter = getters.singleOrNull() ?: throw PatchException("Expected one client getter in performRequest, found ${getters.size}")
            val client = ClientFingerprint.matchSingle().method
            if ((client.implementation?.registerCount ?: 0) < 1) throw PatchException("${client.name} has no register")

            client.addInstructions(
                0,
                """
                    invoke-static { }, ${getter.definingClass}->${getter.name}()Lokhttp3/OkHttpClient;
                    move-result-object v0
                    return-object v0
                """,
            )
            performRequest.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $EXTENSION/VolleyHook;->perform(Lcom/android/volley/Request;)Lcom/android/volley/NetworkResponse;
                    move-result-object v0
                    if-eqz v0, :original
                    return-object v0
                """,
                ExternalLabel("original", performRequest.getInstruction(0)),
            )
        }
    }
