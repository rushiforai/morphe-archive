/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/UsernameLookupBypassPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Clean-room KazeXor Firebase callable username fallback binder

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_USERNAME_LOOKUP_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.indexAfterSuperCall
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.resolveMainApplicationOnCreateMethod
import app.zaxor.patches.locket.shared.LocketPolicyKernel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val FIREBASE_FUNCTIONS_PREFIX = "Lcom/google/firebase/functions/"
private const val GMS_TASK_TYPE = "Lcom/google/android/gms/tasks/Task;"
private const val HEADER_APP_CHECK = "X-Firebase-AppCheck"
private const val HEADER_AUTH = "Authorization"

private val callableHttpDispatcherFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = GMS_TASK_TYPE,
    strings = listOf(HEADER_APP_CHECK, HEADER_AUTH),
    custom = { method, classDef ->
        classDef.type.startsWith(FIREBASE_FUNCTIONS_PREFIX) &&
            method.parameterTypes.size == 4 &&
            method.parameterTypes[0].toString() == "Ljava/net/URL;" &&
            method.parameterTypes[1].toString() == "Ljava/lang/Object;"
    },
)

private data class CallableContextTokens(
    val contextType: String,
    val appCheckGetterName: String,
    val authGetterName: String,
)

private object CallableContextInspector {

    fun inspect(insns: List<Instruction>, contextType: String): CallableContextTokens {
        val appCheck = resolveStringGetterForHeader(insns, contextType, HEADER_APP_CHECK)
            ?: throw PatchException("Missing App Check token getter on $contextType.")
        val auth = resolveStringGetterForHeader(insns, contextType, HEADER_AUTH)
            ?: throw PatchException("Missing Authorization token getter on $contextType.")
        return CallableContextTokens(contextType, appCheck, auth)
    }

    private fun resolveStringGetterForHeader(
        insns: List<Instruction>,
        ownerType: String,
        headerName: String,
    ): String? {
        val anchor = insns.indexOfFirst { ins ->
            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == headerName
        }
        if (anchor < 0) return null

        val backwardWindow = (anchor downTo (anchor - 14).coerceAtLeast(0))
        val forwardWindow = (anchor..(anchor + 6).coerceAtMost(insns.lastIndex))
        return scanWindow(insns, ownerType, backwardWindow)
            ?: scanWindow(insns, ownerType, forwardWindow)
    }

    private fun scanWindow(insns: List<Instruction>, ownerType: String, indices: IntProgression): String? {
        for (idx in indices) {
            val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass == ownerType &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == "Ljava/lang/String;"
            ) {
                return ref.name
            }
        }
        return null
    }

    fun resolveCallableResultJavaClassName(): String {
        val candidates = LinkedHashSet<String>()
        classDefForEach { cls ->
            if (!cls.type.startsWith(FIREBASE_FUNCTIONS_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                for (ins in impl.instructions) {
                    if (ins.opcode != Opcode.INVOKE_DIRECT) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.name == "<init>" &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
                        !ref.definingClass.startsWith("Ljava/") &&
                        !ref.definingClass.startsWith("Landroid/") &&
                        !ref.definingClass.startsWith(FIREBASE_FUNCTIONS_PREFIX)
                    ) {
                        candidates += ref.definingClass
                    }
                }
            }
        }
        val descriptor = candidates.firstOrNull { type ->
            val cls = runCatching { mutableClassDefBy(type) }.getOrNull() ?: return@firstOrNull false
            cls.fields.any { it.type == "Ljava/lang/Object;" } &&
                cls.methods.any { it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;" }
        } ?: throw PatchException("Unable to resolve HttpsCallableResult wrapper type (candidates=$candidates).")

        return descriptor.removePrefix("L").removeSuffix(";").replace('/', '.')
    }

    fun buildInterceptorSmali(tokens: CallableContextTokens, localCount: Int): String {
        val p3Absolute = localCount + 3
        if (p3Absolute <= 15) {
            return """
                invoke-virtual {p3}, ${tokens.contextType}->${tokens.appCheckGetterName}()Ljava/lang/String;
                move-result-object v0
                invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :cond_kazexor_username_stock
                invoke-virtual {p3}, ${tokens.contextType}->${tokens.authGetterName}()Ljava/lang/String;
                move-result-object v0
                invoke-static {p1, p2, v0}, $LOCKET_USERNAME_LOOKUP_CLASS->lookup(Ljava/net/URL;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :cond_kazexor_username_stock
                check-cast v0, $GMS_TASK_TYPE
                return-object v0
                :cond_kazexor_username_stock
            """.trimIndent()
        }
        if (localCount < 3) {
            throw PatchException("Callable dispatcher needs >= 3 local registers when p3=$p3Absolute > 15.")
        }
        return """
            invoke-virtual/range { p3 .. p3 }, ${tokens.contextType}->${tokens.appCheckGetterName}()Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
            move-result v0
            if-eqz v0, :cond_kazexor_username_stock
            invoke-virtual/range { p3 .. p3 }, ${tokens.contextType}->${tokens.authGetterName}()Ljava/lang/String;
            move-result-object v0
            move-object/from16 v1, p1
            move-object/from16 v2, p2
            invoke-static {v1, v2, v0}, $LOCKET_USERNAME_LOOKUP_CLASS->lookup(Ljava/net/URL;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :cond_kazexor_username_stock
            check-cast v0, $GMS_TASK_TYPE
            return-object v0
            :cond_kazexor_username_stock
        """.trimIndent()
    }
}

internal val usernameLookupBypassPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindFeaturePolicy(PatchFeatureId.USERNAME_LOOKUP_BYPASS)

        val dispatcher = callableHttpDispatcherFingerprint.methodOrNull ?: return@execute
        val locals = dispatcher.localRegisterCount()
        if (locals < 1) {
            throw PatchException(
                "${dispatcher.definingClass}->${dispatcher.name} requires >= 1 local register for UsernameLookupBypass.",
            )
        }

        val tokens = CallableContextInspector.inspect(
            insns = dispatcher.instructions,
            contextType = dispatcher.parameterTypes[2].toString(),
        )
        val resultJavaName = CallableContextInspector.resolveCallableResultJavaClassName()

        val appOnCreate = resolveMainApplicationOnCreateMethod()
        appOnCreate.addInstructions(
            appOnCreate.indexAfterSuperCall("onCreate"),
            """
                const-string v0, "$resultJavaName"
                invoke-static {v0}, $LOCKET_USERNAME_LOOKUP_CLASS->configureResultClass(Ljava/lang/String;)V
            """.trimIndent(),
        )

        dispatcher.addInstructions(0, CallableContextInspector.buildInterceptorSmali(tokens, locals))
    }
}
