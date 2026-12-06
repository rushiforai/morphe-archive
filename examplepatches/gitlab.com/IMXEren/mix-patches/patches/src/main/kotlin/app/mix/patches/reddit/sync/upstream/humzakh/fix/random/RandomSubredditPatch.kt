/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.random

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/mix/extension/syncforreddit/feeds/RandomSubredditExtension;"

val randomSubredditPatch = patch(
    name = "Fix r/random",
    description = "Restores random subreddit functionality by fetching from an alternative API.",
    default = true,
) {
    dependsOn(sharedExtensionPatch)
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        RandomRequestBuildUrlFingerprint.method.addInstructions(
            0,
            """
                if-nez p1, :nsfw

                const-string t0, "https://api.redditrand.com/reddit-runner/rand?nsfw=0"
                return-object t0

                :nsfw
                const-string t0, "https://api.redditrand.com/reddit-runner/rand?nsfw=1"
                return-object t0
            """
        )

        ParseRandomNetworkResponseFingerprint.method.addInstructions(
            0,
            """
                # p1 is com.android.volley.NetworkResponse
                iget-object t0, p1, Lcom/android/volley/NetworkResponse;->data:[B

                invoke-static { t0 }, $EXTENSION_CLASS_DESCRIPTOR->parseRandomResponse([B)Ljava/lang/String;
                move-result-object t0

                if-eqz t0, :fallback

                const/4 t1, 0x0
                invoke-static { t0, t1 }, Lcom/android/volley/Response;->success(Ljava/lang/Object;Lcom/android/volley/Cache${'$'}Entry;)Lcom/android/volley/Response;
                move-result-object t0
                return-object t0

            """,
            ExternalLabel("fallback", ParseRandomNetworkResponseFingerprint.method.getInstruction(0))
        )
    }
}
