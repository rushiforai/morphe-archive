/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.cache

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod

@Suppress("unused")
val fixUserInfoCacheRacePatch = patch(
    name = "Fix random crash",
    description = "Fixes an occasional crash while browsing Reddit.",
) {
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        mutableClassDefBy(OauthHasGoldResponseFingerprint.originalClassDef).addMethod(
            name = "getCacheKey",
            returnType = "Ljava/lang/String;",
            smali = """
                invoke-super {p0}, Lcom/android/volley/Request;->getCacheKey()Ljava/lang/String;
                move-result-object v0
                const-string v1, "#has_gold"
                invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """,
        )
    }
}
