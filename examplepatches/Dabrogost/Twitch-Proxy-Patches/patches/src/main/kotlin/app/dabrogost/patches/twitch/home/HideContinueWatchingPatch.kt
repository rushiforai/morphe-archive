package app.dabrogost.patches.twitch.home

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.enableGqlFilterFlag
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.hasToStringLiteral
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.dabrogost.patches.twitch.common.twitchGqlFilterBasePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideContinueWatchingPatch = bytecodePatch(
    name = "Hide Continue Watching",
    description = "Hides the Continue Watching section from the Following feed.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch)

    execute {
        // 1. GQL filter for ContinueWatchingFeedVod, ResumeWatchingVideosQuery, and feed queries with viewedVideos
        enableGqlFilterFlag("isHideContinueWatchingEnabled")

        // 2. Native Following feed ResumeWatching section (Lj4i;):
        //    Force both the stored vods list (Lj4i;->a) to empty in <init> and isEmpty() (Lj4i;->a()Z) to true,
        //    so callers inspecting either the List field directly or isEmpty() omit the section.
        val resumeWatchingClass = findSingleClass("Following ResumeWatching section") { cls ->
            cls.hasToStringLiteral("ResumeWatching(vods=")
        }
        val ctor = resumeWatchingClass.methods.firstOrNull {
            it.name == "<init>" && it.parameters.size == 1 && it.parameters[0].type == "Ljava/util/List;"
        } ?: throw PatchException("<init>(List) constructor not found on ${resumeWatchingClass.type}")
        val isEmptyMethod = resumeWatchingClass.methods.firstOrNull {
            it.parameters.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("isEmpty() method not found on ${resumeWatchingClass.type}")

        ctor.addInstructions(
            0,
            """
            invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object p1
            """.trimIndent(),
        )

        replaceMethodBody(
            targetClass = resumeWatchingClass,
            method = isEmptyMethod,
            localsCount = 1,
            smaliBody = """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
    }
}
