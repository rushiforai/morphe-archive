/*
 * Shared Credential Manager and Play services availability workarounds for GmsCore (MicroG) routing.
 */

package app.badfella.patches.util

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Play services version above which Credential Manager prefers Identity Credentials APIs GmsCore lacks. */
internal const val GMS_CORE_MAX_APK_VERSION = 252400000

/** Credential Manager type string for Sign in with Google ID tokens. */
internal const val GOOGLE_ID_TOKEN_CREDENTIAL_TYPE =
    "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"

internal fun googleIdTokenCredentialTypeForVendor(vendor: String): String =
    GOOGLE_ID_TOKEN_CREDENTIAL_TYPE.replace("com.google", vendor)

private const val PLAY_SERVICES_UTIL = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;"

private const val CREDENTIAL_PROVIDER_FACTORY = "Landroidx/credentials/CredentialProviderFactory;"

private const val FRAMEWORK_CREDENTIAL_MANAGER = "Landroid/credentials/CredentialManager;"

/**
 * GmsCore is signed with its own key, so availability checks would fail. Report Play services as too old for
 * Credential Manager's Identity Credentials APIs so sign-in falls back to the GmsCore-backed provider path.
 */
internal fun BytecodePatchContext.patchGooglePlayServicesUtilLightForGmsCore() {
    val util = mutableClassDefByOrNull(PLAY_SERVICES_UTIL) ?: return
    util.methods.forEach { method ->
        when (method.name) {
            "isGooglePlayServicesAvailable" -> {
                if (!method.parameterTypes.contains("I")) return@forEach
                val minApkVersionParam = "p${method.parameterTypes.indexOf("I")}"
                method.addInstructions(
                    0,
                    """
                        const v0, $GMS_CORE_MAX_APK_VERSION
                        if-ge $minApkVersionParam, v0, :too_old
                        const/4 v0, 0x0
                        return v0
                        :too_old
                        const/4 v0, 0x2
                        return v0
                    """,
                )
            }
            "ensurePlayServicesAvailable" -> method.addInstructions(0, "return-void")
        }
    }
}

/**
 * Route Credential Manager through the Play services manifest provider, which string routing sends to GmsCore.
 */
internal fun BytecodePatchContext.applyGmsCoreCredentialManagerRouting() {
    val factory = mutableClassDefByOrNull(CREDENTIAL_PROVIDER_FACTORY)
    val bestProvider = factory?.methods?.firstOrNull { it.name == "getBestAvailableProvider\$default" }
    val manifestProvider = factory?.methods?.firstOrNull {
        it.name == "tryCreateClosedSourceProviderFromManifest" && it.parameterTypes.isEmpty()
    }
    if (bestProvider != null && manifestProvider != null) {
        bestProvider.addInstructions(
            0,
            """
                invoke-virtual { p0 }, $CREDENTIAL_PROVIDER_FACTORY->${manifestProvider.name}()${manifestProvider.returnType}
                move-result-object v0
                return-object v0
            """,
        )
        compatPlayServicesCredentialResponses()
        return
    }

    // R8 can rename or inline CredentialProviderFactory (e.g., TickTick). Disabling the Android 14+
    // platform CredentialProviderFrameworkImpl makes CredentialManager fall back to the manifest
    // Play services provider, which string routing sends to GmsCore.
    val frameworkProviders = buildList {
        classDefForEach { cls ->
            if (cls.fields.any { it.type == FRAMEWORK_CREDENTIAL_MANAGER }) {
                add(cls)
            }
        }
    }
    val frameworkClass = frameworkProviders.singleOrNull()
        ?: throw PatchException("CredentialProviderFactory or CredentialProviderFrameworkImpl not found")
    val mutableFramework = mutableClassDefBy(frameworkClass)
    val isAvailable = mutableFramework.methods.singleOrNull {
        it.name == "isAvailableOnDevice" &&
            it.returnType == "Z" &&
            it.parameterTypes.isEmpty() &&
            it.implementation != null
    } ?: mutableFramework.methods.singleOrNull { method ->
        method.returnType == "Z" &&
            method.parameterTypes.isEmpty() &&
            method.implementation?.instructions?.any { insn ->
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type == FRAMEWORK_CREDENTIAL_MANAGER
            } == true
    } ?: throw PatchException("CredentialProviderFrameworkImpl.isAvailableOnDevice not found")
    val implementation = isAvailable.implementation
        ?: throw PatchException("CredentialProviderFrameworkImpl.isAvailableOnDevice has no implementation")
    if (implementation.registerCount < 2) {
        throw PatchException("CredentialProviderFrameworkImpl.isAvailableOnDevice has too few registers: ${implementation.registerCount}")
    }
    isAvailable.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return v0
        """,
    )
    compatPlayServicesCredentialResponses()
}

/**
 * On Android 14+ the library expects framework GetCredentialResponse objects, but GmsCore returns the older Bundle
 * shape. Always parse credential results with the Play services (Api23Impl) path.
 */
internal fun BytecodePatchContext.compatPlayServicesCredentialResponses() {
    val companion = mutableClassDefByOrNull("Landroidx/credentials/provider/PendingIntentHandler\$Companion;") ?: return
    companion.methods.filter {
        it.name in setOf("retrieveGetCredentialResponse", "retrieveGetCredentialException") &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Intent;") && it.implementation != null
    }.forEach { method ->
        val implementation = method.implementation!!
        if (implementation.registerCount - 2 < 1) return@forEach
        val instructions = implementation.instructions.toList()
        val call = instructions.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass.contains("PendingIntentHandler\$Api23Impl") && ref.name.startsWith("extract")
        }
        if (call < 0) return@forEach
        val legacy = (instructions[call] as ReferenceInstruction).reference as MethodReference
        val holder = instructions.subList(0, call).lastOrNull {
            it.opcode == Opcode.SGET_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).type == legacy.definingClass
        }?.let { (it as ReferenceInstruction).reference as FieldReference } ?: return@forEach
        val params = legacy.parameterTypes.joinToString("")
        method.addInstructions(
            0,
            """
                sget-object v0, ${holder.definingClass}->${holder.name}:${holder.type}
                invoke-virtual {v0, p1}, ${legacy.definingClass}->${legacy.name}($params)${legacy.returnType}
                move-result-object v0
                return-object v0
            """,
        )
    }
}