/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.notinterested

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patches.pinedrama.interaction.blockauthor.blockAuthorPatch
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

private const val AWEME = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"
private const val STRING = "Ljava/lang/String;"
internal const val SERVICE_MANAGER = "Lcom/ss/android/ugc/aweme/framework/services/ServiceManager;"
internal const val PROFILE_SERVICE = "Lcom/ss/android/ugc/aweme/profile/IProfileService;"
internal const val PROFILE_SERVICE_IMPL = "Lcom/ss/android/ugc/profile/platform/framework/service/ProfileServiceImpl;"
internal const val SHARE_DEPEND_SERVICE = "Lcom/ss/android/ugc/aweme/share/ShareDependService;"
internal const val DISLIKE_ENDPOINT = "/aweme/v1/commit/dislike/item/"
private val DISLIKE_PARAMETERS = listOf(AWEME, "I", STRING, "I", "I")

private fun Method.parameters() = parameterTypes.map(CharSequence::toString)

/** `disLikeAweme(Aweme, int channel, String commitType, int, int)`, which returns the video's id. */
internal fun Method.isDislike() = name == "disLikeAweme" && returnType == STRING && parameters() == DISLIKE_PARAMETERS

private fun MethodReference.isDislike() = name == "disLikeAweme" && returnType == STRING &&
    parameterTypes.map(CharSequence::toString) == DISLIKE_PARAMETERS

private fun Method.calls(): List<MethodReference> =
    implementation?.instructions?.mapNotNull { it.getReference<MethodReference>() }.orEmpty()

private fun Method.invokes(opcode: Opcode): List<MethodReference> =
    implementation?.instructions?.filter { it.opcode == opcode }?.mapNotNull { it.getReference<MethodReference>() }.orEmpty()

/**
 * Whether [method] is the share sheet's Not interested request: the `(int, Aweme, String)String`
 * member of PineDrama's ShareDependService that hands the video to `disLikeAweme`. The share row
 * (`key()` "dislike", LX/0W07 on 48.3.3) sends it through its item dislike model's worker as
 * `LJIL(channel, aweme, commitType)` (LX/0VvR on 48.3.3).
 */
internal fun isShareRowDislike(method: Method, classDef: ClassDef) =
    SHARE_DEPEND_SERVICE in classDef.interfaces && method.returnType == STRING &&
        method.parameters() == listOf("I", AWEME, STRING) && method.calls().any { it.isDislike() }

internal object ShareRowDislikeFingerprint : Fingerprint(
    returnType = STRING,
    parameters = listOf("I", AWEME, STRING),
    custom = { method, classDef -> isShareRowDislike(method, classDef) },
)

/**
 * What NotInterested reaches by reflection, read off the build being patched, or what moved.
 * The button sends the request PineDrama's share sheet sends for Not interested, through the same
 * service: `ServiceManager.get().getService(IProfileService).disLikeAweme(...)`. Its implementation
 * hands that to a static that builds the request (ad ids, commit type, channel, common params) and
 * calls the Retrofit method carrying [DISLIKE_ENDPOINT] (LX/0Xzl.LIZ and LX/0Cx2.LIZ on 48.3.3).
 * [shareRow] is the share sheet's own call, or null when no build member matched it.
 */
internal fun notInterestedContractProblem(classOf: (String) -> ClassDef?, shareRow: Method?): String? {
    val manager = classOf(SERVICE_MANAGER) ?: return "ServiceManager is gone"
    if (manager.methods.none {
            it.name == "get" && it.parameterTypes.isEmpty() && it.returnType == SERVICE_MANAGER &&
                AccessFlags.STATIC.isSet(it.accessFlags)
        }
    ) return "ServiceManager no longer has a static get()"
    if (manager.methods.none {
            it.name == "getService" && it.parameters() == listOf("Ljava/lang/Class;") &&
                it.returnType == "Ljava/lang/Object;"
        }
    ) return "ServiceManager no longer has getService(Class)"
    val service = classOf(PROFILE_SERVICE) ?: return "IProfileService is gone"
    if (service.methods.count { it.isDislike() } != 1) {
        return "IProfileService no longer declares one disLikeAweme(Aweme, int, String, int, int)"
    }
    if (shareRow == null) return "the share sheet's Not interested no longer calls disLikeAweme"
    val implementation = classOf(PROFILE_SERVICE_IMPL) ?: return "ProfileServiceImpl is gone"
    val dislike = implementation.methods.singleOrNull { it.isDislike() && it.implementation != null }
        ?: return "ProfileServiceImpl no longer implements disLikeAweme"
    val sends = dislike.invokes(Opcode.INVOKE_STATIC).any { helper ->
        val body = classOf(helper.definingClass)?.methods?.firstOrNull {
            it.name == helper.name && it.parameters() == helper.parameterTypes.map(CharSequence::toString) &&
                it.returnType == helper.returnType
        } ?: return@any false
        body.invokes(Opcode.INVOKE_INTERFACE).any { call ->
            classOf(call.definingClass)?.methods?.any { method ->
                method.name == call.name && method.parameters() == call.parameterTypes.map(CharSequence::toString) &&
                    method.annotations.any { annotation ->
                        annotation.elements.any { (it.value as? StringEncodedValue)?.value == DISLIKE_ENDPOINT }
                    }
            } == true
        }
    }
    if (!sends) return "ProfileServiceImpl.disLikeAweme no longer reaches $DISLIKE_ENDPOINT"
    return null
}

@Suppress("unused")
val notInterestedPatch = bytecodePatch(
    name = "Not interested button",
    description = "Adds a button on videos that tells PineDrama you're not interested in one tap, " +
        "the same feedback its share sheet's Not interested sends, so it can show you fewer like it. " +
        "Starts off. Turn it on in HushPine settings > Feed screen.",
) {
    category("Feed")
    // The button sits with the block controls, which come with Block author button.
    dependsOn(settingsPatch, sharedExtensionPatch, blockAuthorPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        notInterestedContractProblem({ classDefByOrNull(it) }, ShareRowDislikeFingerprint.method)?.let { problem ->
            throw PatchException("Not interested button: $problem. Read the share sheet's Not interested on the new build.")
        }
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableNotInterested()V",
        )
    }
}
