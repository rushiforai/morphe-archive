package app.morphe.patches.ltlk

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch

private val patchClassLoader = object {}.javaClass.classLoader

private val LOTTIE_ASSETS = listOf(
    "box_white_open_ko-KR.json",
    "box_black_open_ko-KR.json",
    "box_gold_open_ko-KR.json",
    "box_white_float_ko-KR.json",
    "box_black_float_ko-KR.json",
    "box_gold_float_ko-KR.json",
)

@Suppress("unused")
val fastAnimationPatch = resourcePatch(
    name = "Fast animation",
    description = "Replaces the reward box lottie animations (open / float) with ones that finish instantly.",
    default = true,
) {
    compatibleWith(ltlkCompatibility)

    execute {
        LOTTIE_ASSETS.forEach { name ->
            val input = patchClassLoader.getResourceAsStream("ltlk/assets/$name")
                ?: throw PatchException("Bundled asset not found: $name")

            val target = get("assets/$name", false)
            target.parentFile?.mkdirs()
            input.use { stream -> target.outputStream().use { out -> stream.copyTo(out) } }
        }
    }
}
