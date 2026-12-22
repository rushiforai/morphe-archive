/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.blockauthor

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef

internal const val BLOCK_API_CLASS = "Lcom/ss/android/ugc/aweme/profile/api/BlockApi;"
internal const val BLOCK_SERVICE_CLASS = "Lcom/ss/android/ugc/aweme/profile/api/BlockApi\$BlockService;"
internal const val BLOCK_STRUCT_CLASS = "Lcom/ss/android/ugc/aweme/profile/model/BlockStruct;"
internal const val BLOCK_PAGER_CLASS = "Lcom/ss/android/ugc/aweme/common/widget/VerticalViewPager;"
private const val BLOCK_BASE_RESPONSE = "Lcom/ss/android/ugc/aweme/base/api/BaseResponse;"

/**
 * What BlockAuthorService and BlockFeedAdvance reach by reflection, read off the build being
 * patched. The extension finds all of it at run time, so a build that reshaped any of it would
 * otherwise get a button that does nothing. Returns what moved, or null when everything is there.
 *
 * - `BlockApi$BlockService.block(user_id, sec_user_id, block_type, source)`, the request
 *   PineDrama's own profile menu sends through `LX/0MBX` on 48.2.3, and the static field in
 *   `BlockApi` that holds PineDrama's instance of it, which the button reuses so the request is
 *   built, signed and routed the way the menu's is.
 * - `BlockStruct`, the answer, keeps its `status_code` in BaseResponse.
 * - The feed pager's position, scroll state and page change, which move to the next video after
 *   a confirmed block.
 */
internal fun blockContractProblem(classOf: (String) -> ClassDef?): String? {
    val service = classOf(BLOCK_SERVICE_CLASS) ?: return "BlockApi\$BlockService is gone"
    val blocks = service.methods.count {
        it.name == "block" && it.parameterTypes.map(CharSequence::toString) ==
            listOf("Ljava/lang/String;", "Ljava/lang/String;", "I", "I")
    }
    if (blocks != 1) return "BlockService no longer declares one block(String, String, int, int)"
    val api = classOf(BLOCK_API_CLASS) ?: return "BlockApi is gone"
    if (api.fields.none { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == BLOCK_SERVICE_CLASS }) {
        return "BlockApi no longer keeps PineDrama's BlockService in a static field"
    }
    val answer = classOf(BLOCK_STRUCT_CLASS) ?: return "BlockStruct is gone"
    if (answer.superclass != BLOCK_BASE_RESPONSE) return "BlockStruct no longer extends BaseResponse"
    val base = classOf(BLOCK_BASE_RESPONSE)
    if (base?.fields?.none { it.name == "status_code" && it.type == "I" } != false) {
        return "BaseResponse has no status_code"
    }
    val pager = classOf(BLOCK_PAGER_CLASS) ?: return "VerticalViewPager is gone"
    return blockPagerProblem(pager)
}

/** The four pager members BlockFeedAdvance calls, each public, on the instance and with a body. */
internal fun blockPagerProblem(pager: ClassDef): String? {
    listOf(
        Triple("getCurrentItem", emptyList(), "I"),
        Triple("getScrollState", emptyList(), "I"),
        Triple("setCurrentItem", listOf("I"), "V"),
        Triple("canScrollVertically", listOf("I"), "Z"),
    ).forEach { (name, parameters, result) ->
        val found = pager.methods.count {
            it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters &&
                it.returnType == result && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
        }
        if (found != 1) return "VerticalViewPager no longer declares $name(${parameters.joinToString()})$result"
    }
    return null
}

@Suppress("unused")
val blockAuthorPatch = bytecodePatch(
    name = "Block author button",
    description = "Adds a button on videos that blocks the creator in one tap, the same block " +
        "PineDrama's profile menu sends. With Feed filter it can also add a button that hides the " +
        "creator only on your phone and one that skips the video's sound. Starts off. Turn it on " +
        "in HushPine settings > Feed screen.",
) {
    category("Interaction")
    // The creator on screen comes from the current video hooks, and Feed screen's rows from the
    // settings patch.
    dependsOn(settingsPatch, sharedExtensionPatch, currentVideoPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        blockContractProblem { classDefByOrNull(it) }?.let { problem ->
            throw PatchException("Block author button: $problem. Read the class on the new build.")
        }
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableBlockAuthor()V",
        )
    }
}
