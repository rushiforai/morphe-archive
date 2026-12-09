// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/UsernameLookupBypassPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Play Integrity username-search fallback on non-root builds
//
// Upstream concept & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (locket.cam + fetchUserV2 username fallback protocol)

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_USERNAME_LOOKUP_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.indexAfterSettingsInitOrSuper
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.mainApplicationOnCreateFingerprint
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

/**
 * Structurally fingerprints FirebaseFunctions' callable HTTP dispatcher
 * `(URL, Object, HttpsCallableContext, HttpsCallOptions) -> Task` referencing
 * `"X-Firebase-AppCheck"` and `"Authorization"` (zero hardcoded R8 names).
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
 * Mechanism: When Firebase App Check token is empty on a re-signed non-root APK, intercepts
 * `/getUserByUsername` and resolves `@username -> uid -> fetchUserV2` via `LocketUsernameLookup`,
 * wrapping the payload in the dynamically discovered `HttpsCallableResult` class.
 * Constraint: Live toggleable in Akira Patches Settings; genuine App Check builds pass through untouched.
 */
@Suppress("unused")
val usernameLookupBypassPatch = patch(
    name = "Bypass Play Integrity for username search",
    description = "Fixes @username friend search on non-root patched APKs without Play Integrity by resolving via locket.cam & fetchUserV2 when App Check is unavailable. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.USERNAME_LOOKUP_BYPASS)

        val callMethod = firebaseFunctionsCallFingerprint.method
        val locals = callMethod.localRegisterCount()
        if (locals < 1) {
            throw PatchException(
                "${callMethod.definingClass}->${callMethod.name} requires >= 1 local register for UsernameLookupBypass.",
            )
        }
        val contextClassType = callMethod.parameterTypes[2].toString()
        val insns = callMethod.instructions
        val appCheckGetter = findContextTokenGetterNear(insns, contextClassType, "X-Firebase-AppCheck")
            ?: throw PatchException("Could not locate App Check token getter on $contextClassType.")
        val authGetter = findContextTokenGetterNear(insns, contextClassType, "Authorization")
            ?: throw PatchException("Could not locate Auth token getter on $contextClassType.")
        if (appCheckGetter == authGetter) {
            throw PatchException(
                "Ambiguous FirebaseFunctions context token getters on $contextClassType: both App Check and Auth resolved to '$appCheckGetter'.",
            )
        }

        // Dynamically discover FirebaseFunctions' HttpsCallableResult wrapper class (`<init>(Object)V`).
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
                        !ref.definingClass.endsWith("Exception;") &&
                        !ref.definingClass.endsWith("Registrar;")
                    ) {
                        candidateResultTypes.add(ref.definingClass)
                    }
                }
            }
        }
        val matchingWrappers = candidateResultTypes.filter { type ->
            val cls = runCatching { mutableClassDefBy(type) }.getOrNull() ?: return@filter false
            if (AccessFlags.INTERFACE.isSet(cls.accessFlags) || AccessFlags.ABSTRACT.isSet(cls.accessFlags)) {
                return@filter false
            }
            if (cls.superclass != "Ljava/lang/Object;") {
                return@filter false
            }
            val hasObjGetter = cls.methods.any { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name != "toString" &&
                    m.name != "clone" &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "Ljava/lang/Object;"
            }
            val hasObjField = cls.fields.any { f ->
                !AccessFlags.STATIC.isSet(f.accessFlags) && f.type == "Ljava/lang/Object;"
            }
            hasObjGetter && hasObjField
        }
        val resultWrapperType = matchingWrappers.singleOrNull() ?: throw PatchException(
            "Expected 1 Firebase HttpsCallableResult wrapper class, found ${matchingWrappers.size} " +
                "(matching=$matchingWrappers, candidates=$candidateResultTypes).",
        )

        val resultJavaClass = resultWrapperType.substring(1, resultWrapperType.length - 1).replace('/', '.')
        val appOnCreate = mainApplicationOnCreateFingerprint.method
        if (appOnCreate.localRegisterCount() < 1) {
            throw PatchException("MainApplication.onCreate has no spare local register for configureResultClass.")
        }
        appOnCreate.addInstructions(
            appOnCreate.indexAfterSettingsInitOrSuper(),
            """
                const-string v0, "$resultJavaClass"
                invoke-static {v0}, $LOCKET_USERNAME_LOOKUP_CLASS->configureResultClass(Ljava/lang/String;)V
            """.trimIndent(),
        )

        val p3Raw = locals + 3
        val hookSmali = if (p3Raw <= 15) {
            """
                invoke-virtual {p3}, $contextClassType->$appCheckGetter()Ljava/lang/String;
                move-result-object v0
                invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :lp_username_stock
                invoke-virtual {p3}, $contextClassType->$authGetter()Ljava/lang/String;
                move-result-object v0
                invoke-static {p1, p2, v0}, $LOCKET_USERNAME_LOOKUP_CLASS->lookup(Ljava/net/URL;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :lp_username_stock
                check-cast v0, Lcom/google/android/gms/tasks/Task;
                return-object v0
                :lp_username_stock
                nop
            """.trimIndent()
        } else {
            if (locals < 3) {
                throw PatchException(
                    "FirebaseFunctions callable dispatcher requires >= 3 local registers when p3=$p3Raw > 15.",
                )
            }
            """
                invoke-virtual/range {p3 .. p3}, $contextClassType->$appCheckGetter()Ljava/lang/String;
                move-result-object v0
                invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
                move-result v0
                if-eqz v0, :lp_username_stock
                invoke-virtual/range {p3 .. p3}, $contextClassType->$authGetter()Ljava/lang/String;
                move-result-object v0
                move-object/from16 v1, p1
                move-object/from16 v2, p2
                invoke-static {v1, v2, v0}, $LOCKET_USERNAME_LOOKUP_CLASS->lookup(Ljava/net/URL;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :lp_username_stock
                check-cast v0, Lcom/google/android/gms/tasks/Task;
                return-object v0
                :lp_username_stock
                nop
            """.trimIndent()
        }
        callMethod.addInstructions(0, hookSmali)
    }
}

private fun findContextTokenGetterNear(
    insns: List<Instruction>,
    contextClassType: String,
    headerLiteral: String,
): String? {
    val strIdx = insns.indexOfFirst { ins ->
        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == headerLiteral
    }
    if (strIdx < 0) return null
    val start = (strIdx - 14).coerceAtLeast(0)
    val end = (strIdx + 6).coerceAtMost(insns.size - 1)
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
