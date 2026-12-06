/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.wchill.fix.login

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.registersUsed

@Suppress("unused")
val modifyLoginWebViewPatch = patch(
    name = "Modify login WebView",
    description = "Modify the WebView used for logging into Reddit to prevent login issues.",
    default = true,
) {
    dependsOn(sharedExtensionPatch)
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        Fingerprint(
            filters = listOf(methodCall(definingClass = "Landroid/webkit/WebView;", name = "loadUrl")),
            custom = { _, classDef ->
                !classDef.type.startsWith("Lapp/mix/") &&
                    !classDef.type.startsWith("Lapp/morphe/")
            },
        ).matchAllMethodIndicesForEach { index ->
            val registers = getInstruction(index).registersUsed
            val method = "Lapp/mix/extension/syncforreddit/oauth/ModifyWebViewPatch;->loadUrl"
            replaceInstruction(
                index,
                if (registers.size == 2) {
                    "invoke-static { v${registers[0]}, v${registers[1]} }, $method(Landroid/webkit/WebView;Ljava/lang/String;)V"
                } else {
                    "invoke-static { v${registers[0]}, v${registers[1]}, v${registers[2]} }, $method(Landroid/webkit/WebView;Ljava/lang/String;Ljava/util/Map;)V"
                },
            )
        }
    }
}
