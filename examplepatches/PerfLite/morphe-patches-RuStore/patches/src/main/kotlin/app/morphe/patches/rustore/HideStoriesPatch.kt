package app.morphe.patches.rustore

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private val storiesEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/stories/impl/domain/StoriesRemoteConfig;",
    name = "isInAppStoryEnabled",
    returnType = "Ljava/lang/Object;",
)

private val inAppStoryInitializeFingerprint = methodFingerprint(
    definingClass = "Lwp2/j;",
    name = "c",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lqp0/d;"),
    strings = listOf("story.initilized", "story_user_id"),
)

@Suppress("unused")
val hideStoriesPatch = bytecodePatch(
    name = "Скрытие историй",
    description = "Отключает блок историй и инициализацию InAppStory SDK.",
    default = false,
) {
    compatibleWith(RUSTORE_COMPATIBILITY)

    execute {
        storiesEnabledFingerprint.method.addInstructions(0, FALSE_RESULT.trimIndent())
        inAppStoryInitializeFingerprint.method.addInstructions(0, UNIT_RESULT.trimIndent())
    }
}
