/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/UsernameLookupBypassPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Bypass Play Integrity for username search on non-root builds
// Clean-room dynamic fingerprint patch inspired by toidicakhia/morphe-app-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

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
import app.zaxor.patches.locket.shared.mainApplicationOnCreateFingerprint
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Dynamically fingerprints FirebaseFunctions' callable HTTP dispatcher
 * `(URL, Object, HttpsCallableContext, HttpsCallOptions) -> Task` referencing
 * `"X-Firebase-AppCheck"` and `"Authorization"` (zero hardcoded R8 class or method names).
 */
private val firebaseFunctionsCallFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/google/android/gms/tasks/Task;",
    strings = listOf("X-Firebase-AppCheck", "Authorization"),
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/google/firebase/functions/") &&
            method.parameterTypes.size == 4 &&
            method.parameterTypes[0].toString() == "Ljava/net/URL;" &&
            method.parameterTypes[1].toString() == "Ljava/lang/Object;"
    },
)

/**
 * Attachment: FirebaseFunctions callable dispatcher (`(URL, Object, Context, Options) -> Task`).
 * Mechanism: When App Check is unavailable on a re-signed non-root APK, intercepts
 * `/getUserByUsername` and resolves `@username -> uid -> fetchUserV2` via `LocketUsernameLookup`,
 * wrapping the response in the dynamically discovered `HttpsCallableResult` class.
 */
@Suppress("unused")
val usernameLookupBypassPatch = patch(
    name = "Bypass Play Integrity for username search",
    description = "Fixes @username friend search on non-root patched APKs without Play Integrity by resolving via locket.cam & fetchUserV2 when App Check is unavailable. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.USERNAME_LOOKUP_BYPASS)

        val callMethod = firebaseFunctionsCallFingerprint.method
        if (callMethod.localRegisterCount() < 1) {
            throw PatchException(
                "${callMethod.definingClass}->${callMethod.name} requires >= 1 local register for UsernameLookupBypass.",
            )
        }
        val contextClassType = callMethod.parameterTypes[2].toString()

        // 1. Dynamically discover which methods on `HttpsCallableContext` supply App Check & Auth tokens
        //    by inspecting the exact getter called immediately before `"X-Firebase-AppCheck"` and `"Authorization"`.
        val insns = callMethod.instructions
        val appCheckGetter = findContextGetterNearString(insns, contextClassType, "X-Firebase-AppCheck")
            ?: throw PatchException("Could not locate App Check token getter on $contextClassType.")
        val authGetter = findContextGetterNearString(insns, contextClassType, "Authorization")
            ?: throw PatchException("Could not locate Auth token getter on $contextClassType.")

        // 2. Dynamically discover the `HttpsCallableResult` wrapper class (e.g. `LCd/s;`) constructed
        //    inside `com/google/firebase/functions/` with `<init>(Ljava/lang/Object;)V`.
        val candidateResultTypes = LinkedHashSet<String>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Lcom/google/firebase/functions/")) return@classDefForEach
            for (m in classDef.methods) {
                val impl = m.implementation ?: continue
                for (ins in impl.instructions) {
                    if (ins.opcode != Opcode.INVOKE_DIRECT) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.name == "<init>" &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
                        !ref.definingClass.startsWith("Ljava/") &&
                        !ref.definingClass.startsWith("Landroid/") &&
                        !ref.definingClass.startsWith("Lcom/google/firebase/functions/")
                    ) {
                        candidateResultTypes.add(ref.definingClass)
                    }
                }
            }
        }
        val resultWrapperType = candidateResultTypes.firstOrNull { type ->
            val cls = runCatching { mutableClassDefBy(type) }.getOrNull() ?: return@firstOrNull false
            val hasObjGetter = cls.methods.any { m ->
                m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/Object;"
            }
            val hasObjField = cls.fields.any { f -> f.type == "Ljava/lang/Object;" }
            hasObjGetter && hasObjField
        } ?: throw PatchException(
            "Could not locate Firebase HttpsCallableResult wrapper class (candidates=$candidateResultTypes).",
        )

        val resultJavaClassName = resultWrapperType.substring(1, resultWrapperType.length - 1).replace('/', '.')
        val appOnCreate = mainApplicationOnCreateFingerprint.method
        appOnCreate.addInstructions(
            appOnCreate.indexAfterSuperCall("onCreate"),
            """
                const-string v0, "$resultJavaClassName"
                invoke-static {v0}, $LOCKET_USERNAME_LOOKUP_CLASS->configureResultClass(Ljava/lang/String;)V
            """.trimIndent(),
        )

        // 3. Hook callable dispatcher: when App Check token is empty, delegate /getUserByUsername to fallback.
        val locals = callMethod.localRegisterCount()
        if (locals < 1) {
            throw PatchException("FirebaseFunctions callable dispatcher requires >= 1 local register.")
        }
        val p3Raw = locals + 3
        val hookSmali = if (p3Raw <= 15) {
            """
                invoke-virtual {p3}, $contextClassType->$appCheckGetter()Ljava/lang/String;
                move-result-object v0
                invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :cond_zaxor_username_stock
                invoke-virtual {p3}, $contextClassType->$authGetter()Ljava/lang/String;
                move-result-object v0
                invoke-static {p1, p2, v0}, $LOCKET_USERNAME_LOOKUP_CLASS->lookup(Ljava/net/URL;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :cond_zaxor_username_stock
                check-cast v0, Lcom/google/android/gms/tasks/Task;
                return-object v0
                :cond_zaxor_username_stock
            """.trimIndent()
        } else {
            if (locals < 3) {
                throw PatchException("FirebaseFunctions callable dispatcher requires >= 3 local registers when p3=$p3Raw > 15.")
            }
            """
                invoke-virtual/range { p3 .. p3 }, $contextClassType->$appCheckGetter()Ljava/lang/String;
                move-result-object v0
                invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :cond_zaxor_username_stock
                invoke-virtual/range { p3 .. p3 }, $contextClassType->$authGetter()Ljava/lang/String;
                move-result-object v0
                move-object/from16 v1, p1
                move-object/from16 v2, p2
                invoke-static {v1, v2, v0}, $LOCKET_USERNAME_LOOKUP_CLASS->lookup(Ljava/net/URL;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :cond_zaxor_username_stock
                check-cast v0, Lcom/google/android/gms/tasks/Task;
                return-object v0
                :cond_zaxor_username_stock
            """.trimIndent()
        }
        callMethod.addInstructions(0, hookSmali)
    }
}

private fun findContextGetterNearString(
    insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
    contextClassType: String,
    headerLiteral: String,
): String? {
    val strIdx = insns.indexOfFirst { ins ->
        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == headerLiteral
    }
    if (strIdx < 0) return null
    val start = (strIdx - 14).coerceAtLeast(0)
    val end = (strIdx + 6).coerceAtMost(insns.size - 1)
    // Prefer the closest context getter before the header literal; fall back to forward window if reordered.
    for (i in strIdx downTo start) {
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref.definingClass == contextClassType &&
            ref.parameterTypes.isEmpty() &&
            ref.returnType == "Ljava/lang/String;"
        ) {
            return ref.name
        }
    }
    for (i in strIdx..end) {
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref.definingClass == contextClassType &&
            ref.parameterTypes.isEmpty() &&
            ref.returnType == "Ljava/lang/String;"
        ) {
            return ref.name
        }
    }
    return null
}
