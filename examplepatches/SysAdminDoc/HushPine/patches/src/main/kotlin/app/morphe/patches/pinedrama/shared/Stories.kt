/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.shared

import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.packageMetadata


/** TikTok's story service. Every TikTok build has it; PineDrama 47.5.3 dropped it with the rest of its stories. */
internal const val STORY_API_CLASS = "Lcom/ss/android/ugc/aweme/story/api/StoryApi;"

/**
 * Whether this build has stories. A declared PineDrama build must, so a missing story service fails
 * [patch] there. Any other build (PineDrama 47.5.3 has no stories) leaves [what] out with a note.
 */
internal fun shipsStories(patch: String, what: String): Boolean {
    if (classDefByOrNull(STORY_API_CLASS) != null) return true
    // PineDrama ships without TikTok's stories module, so story sub-hooks stay optional here.
    println("[$patch] Left out $what on ${packageMetadata.buildName}: it has no stories.")
    return false
}
