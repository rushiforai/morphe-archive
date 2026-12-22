/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.misc.repost

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.captchapopup.CALL_SERVER_INTERCEPTOR_DESCRIPTOR
import app.morphe.patches.pinedrama.captchapopup.NETWORK_EXECUTE_CALL_METHOD
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.follow.NETWORK_PARSE_RESPONSE_METHOD
import app.morphe.patches.pinedrama.misc.follow.followDiagnosticsPatch
import app.morphe.patches.pinedrama.misc.follow.insertAll
import app.morphe.patches.pinedrama.misc.follow.planNetworkLancet
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.registerForBuildDetails
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findMutableMethodOf
import app.morphe.util.numberOfParameterRegisters
import com.android.tools.smali.dexlib2.iface.Method

internal const val UPVOTE_API = "Lcom/ss/android/ugc/aweme/upvote/api/UpvoteApi;"
internal const val REPOST_DIAGNOSTICS = "Lapp/morphe/extension/pinedrama/repost/RepostDiagnostics;"
private const val EXTENSION = REPOST_DIAGNOSTICS

/**
 * UpvoteApi.publishUpvote, the repost request, as PineDrama 48.2.3 declares it: item_id first,
 * the note the reader typed second. The hook reads those two, so a build that moves them fails
 * here rather than handing the note to the item id's slot.
 */
internal val PUBLISH_PARAMETERS = listOf(
    "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/Boolean;",
    "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
    "Ljava/lang/Long;", "Ljava/lang/Integer;", "Ljava/lang/String;",
    "Ljava/lang/String;", "Ljava/lang/Boolean;",
)

@Suppress("unused")
val repostDiagnosticsPatch = bytecodePatch(
    name = "Repost diagnostics",
    description = "With diagnostic logging on, notes when you repost a video and what PineDrama " +
        "answered, to help track down reposts that don't stick. Works as soon as you patch it in, " +
        "with no switch.",
    default = true,
) {
    category("Interaction")
    // Follow diagnostics plans its hooks on the same two lancets first; these go in beside them.
    dependsOn(sharedExtensionPatch, followDiagnosticsPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        val publish = classDefByOrNull(UPVOTE_API)?.methods
            ?.filter { it.name == "publishUpvote" && it.implementation != null }.orEmpty()
        val interceptor = classDefByOrNull(CALL_SERVER_INTERCEPTOR_DESCRIPTOR)
        val execute = interceptor?.methods
            ?.filter { it.name == NETWORK_EXECUTE_CALL_METHOD && it.implementation != null }.orEmpty()
        val parse = interceptor?.methods
            ?.filter { it.name == NETWORK_PARSE_RESPONSE_METHOD && it.implementation != null }.orEmpty()
        if (publish.size != 1 || execute.size != 1 || parse.size != 1) {
            throw PatchException(
                "Repost diagnostics: expected one publish and two network lancets, found " +
                    "${publish.size}, ${execute.size}, ${parse.size}.",
            )
        }
        val api = publish.single()
        if (api.parameters.map { it.type } != PUBLISH_PARAMETERS) {
            throw PatchException("Repost diagnostics: UpvoteApi.publishUpvote parameters moved.")
        }
        fun mutable(method: Method) = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
        val executeMethod = mutable(execute.single())
        val parseMethod = mutable(parse.single())
        // Every insertion is worked out before the first one is written.
        val executeHooks = planNetworkLancet(
            executeMethod,
            "com_bytedance_retrofit2_CallServerInterceptor__executeCall\$___twin___",
            "$EXTENSION->onNetworkRequest(Ljava/lang/Object;)V",
            "$EXTENSION->onNetworkResponse(Ljava/lang/Object;Ljava/lang/Object;)V",
            "$EXTENSION->onNetworkThrowable(Ljava/lang/Object;Ljava/lang/Throwable;)V",
        )
        val parseHooks = planNetworkLancet(
            parseMethod,
            "com_bytedance_retrofit2_CallServerInterceptor__parseResponse\$___twin___",
            null,
            "$EXTENSION->onParsedResponse(Ljava/lang/Object;Ljava/lang/Object;)V",
            "$EXTENSION->onParseThrowable(Ljava/lang/Object;Ljava/lang/Throwable;)V",
        )
        executeMethod.insertAll(executeHooks)
        parseMethod.insertAll(parseHooks)
        mutable(api).hookPublishRequest()
        registerForBuildDetails("enableRepostDiagnostics")
    }
}

/**
 * Hands the extension the repost's item_id and note at the request's entry, before PineDrama's
 * own code reuses a parameter register. p1 and p2 are those two: past `this` in p0, and the
 * parameters sit at the top of the frame.
 */
internal fun MutableMethod.hookPublishRequest() {
    val firstParameter = implementation!!.registerCount - numberOfParameterRegisters
    addInstructionsAtControlFlowLabel(
        0,
        "invoke-static/range {v${firstParameter + 1} .. v${firstParameter + 2}}, " +
            "$EXTENSION->onPublishRequested(Ljava/lang/String;Ljava/lang/String;)V",
    )
}
