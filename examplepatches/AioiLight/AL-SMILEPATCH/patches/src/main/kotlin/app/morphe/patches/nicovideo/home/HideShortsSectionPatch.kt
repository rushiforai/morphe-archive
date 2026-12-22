package app.morphe.patches.nicovideo.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * The Shorts shelves on the home feed and on the watch page.
 *
 * Home (general top), verified in 9.20.0 (485), 9.21.0 (486),
 * 9.22.0 (487) and 9.22.1 (488), classes5.dex in all of them:
 *
 * - The general top screen (GeneralTopFragment / its view model) drives a
 *   stateful feed builder whose method a() assembles the whole home feed
 *   as an ArrayList of section items (billboard, personal area, video
 *   sections, spacers, ...) and returns it as an immutable list. The
 *   view model's load coroutine calls a() and stores the result in the
 *   UI state, which the fragment renders.
 * - One of the section items is the Shorts shelf: a data class whose
 *   generated toString is "RecommendShortVideo(recommendVideos=...,
 *   recommendId=...)". It is a single list item holding the whole shelf
 *   (header + horizontal video row). a() builds it from the parsed
 *   recommend-shorts API response when that response contains more than
 *   five videos, and adds it to the feed list. It is constructed at
 *   exactly one site in the whole app: inside a().
 * - This patch replaces the single ArrayList.add that appends the shelf
 *   item in a() with a nop, so the shelf never enters the feed list and
 *   can never be rendered.
 *
 * Watch page, verified in 9.22.0 (487) and 9.22.1 (488); the shelf does
 * not exist in 9.20.0 / 9.21.0 at all:
 *
 * - Below the action row the watch page shows a related-items list. Its
 *   items form a sealed interface (Ad, EventVideo, Marquee,
 *   RecommendVideo, SeriesNextVideo, ShortCarousel, Waku, ...). The
 *   Shorts shelf is the ShortCarousel item: a data class whose
 *   generated toString is "ShortCarousel(videoList=..., recommendId=...)"
 *   holding the whole shelf (header + horizontal video row) as one item.
 * - A coroutine lambda in the player fragment assembles the list from
 *   per-section lists (recommend videos, short carousel, event videos,
 *   waku, marquee, series next, ads), drops the empty ones, and stores
 *   the result in the UI state. The ShortCarousel section list is
 *   listOf(ShortCarousel(...)) when the recommend-shorts response is
 *   present, and the empty list otherwise. The item is constructed at
 *   three sites in the app: this creation site, plus two list-transform
 *   lambdas that copy existing ShortCarousel items to update their
 *   inner videos' state. Only the creation site wraps the item in
 *   listOf(...) (a static (Object) -> List call).
 * - This patch replaces that listOf(item) call (and its move-result)
 *   with a fresh empty ArrayList, so the ShortCarousel section list is
 *   empty and is dropped by the assembler's own empty-section filter,
 *   exactly as when the server returns no shorts. No other section
 *   (related videos, banner ad, comments, ...) is touched.
 * - Because the item class does not exist before 9.22.0, the watch-page
 *   part is optional: if the ShortCarousel fingerprint does not match,
 *   it is skipped and only the home shelf is hidden. If the item class
 *   exists but its creation site cannot be found, the patch refuses to
 *   apply rather than guessing.
 *
 * In both places the item is still constructed (pure, side effect free)
 * and the fetched data stays available to everything else (e.g. the
 * Shorts player); only the shelves disappear.
 *
 * Fingerprint design: no obfuscated names anywhere. Each shelf uses two
 * dependent fingerprints:
 * - Stage 1 identifies the shelf item class through the stable string
 *   in its generated toString. That string is part of the Kotlin data
 *   class contract (verified: exactly one method in all dexes matches,
 *   in each version where the class exists).
 * - Stage 2 identifies the builder method by an ordered instruction
 *   pattern around the item construction, resolving the item class
 *   lazily from stage 1 (verified unique in all dexes of each version
 *   in scope).
 * The patch body then re-derives the exact instruction to replace from
 * the matched method's own instructions and asserts the pattern before
 * replacing it.
 */
object RecommendShortVideoItemFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("RecommendShortVideo(recommendVideos=", StringComparisonType.EQUALS),
    ),
)

object ShortsShelfBuilderFingerprint : Fingerprint(
    isStatic = false,
    parameters = listOf(),
    filters = listOf(
        newInstance({ RecommendShortVideoItemFingerprint.classDef.type }),
        methodCall(
            definingClass = { RecommendShortVideoItemFingerprint.classDef.type },
            name = "<init>",
        ),
        methodCall(
            definingClass = "Ljava/util/ArrayList;",
            name = "add",
        ),
    ),
)

object ShortCarouselItemFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("ShortCarousel(videoList=", StringComparisonType.EQUALS),
    ),
)

object WatchShortsShelfBuilderFingerprint : Fingerprint(
    isStatic = false,
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        newInstance({ ShortCarouselItemFingerprint.classDef.type }),
        methodCall(
            definingClass = { ShortCarouselItemFingerprint.classDef.type },
            name = "<init>",
        ),
        // listOf(item): the Kotlin singleton-list factory, whose class
        // and name are obfuscated, so it is matched by signature only.
        methodCall(
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "Ljava/util/List;",
            opcode = Opcode.INVOKE_STATIC,
        ),
    ),
)

/**
 * Hide Shorts section.
 *
 * Removes the "ショート" (Shorts) shelf from the home (general top)
 * feed and, on app versions that have it (9.22.0+), from the watch
 * page's related-items list, by dropping each shelf item where its
 * list is built.
 */
@Suppress("unused")
val hideShortsSectionPatch = patch(
    name = "Hide Shorts section",
    description = "Removes the Shorts (ショート) carousel items.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    execute {
        fun registersOf(
            instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
            index: Int,
        ): List<Int> {
            val insn = instructions[index] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected instruction format at $index in shorts shelf builder")
            return listOf(
                insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG,
            ).take(insn.registerCount)
        }

        fun findConstruction(
            instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
            itemType: String,
            what: String,
        ): Pair<Int, Int> {
            // new-instance of the shelf item class; must be unique in the method.
            val newIndices = instructions.indices.filter { i ->
                instructions[i].opcode == Opcode.NEW_INSTANCE &&
                    ((instructions[i] as? ReferenceInstruction)?.reference as? TypeReference)?.type == itemType
            }
            if (newIndices.size != 1) {
                throw PatchException(
                    "$what shelf item construction count is ${newIndices.size}, expected 1",
                )
            }
            val newIndex = newIndices[0]
            val itemRegister = (instructions[newIndex] as OneRegisterInstruction).registerA

            // Its <init> call (first register is the new instance), shortly after.
            var initIndex = -1
            for (i in newIndex + 1 until minOf(newIndex + 9, instructions.size)) {
                val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
                if (instructions[i].opcode == Opcode.INVOKE_DIRECT &&
                    ref?.definingClass == itemType && ref.name == "<init>" &&
                    registersOf(instructions, i).firstOrNull() == itemRegister
                ) {
                    initIndex = i
                    break
                }
            }
            if (initIndex < 0) {
                throw PatchException("$what shelf item <init> not found in builder method")
            }
            return initIndex to itemRegister
        }

        // ---- Home (general top) shelf ----
        run {
            val itemType = RecommendShortVideoItemFingerprint.classDef.type
            val method = ShortsShelfBuilderFingerprint.method
            val instructions = method.implementation!!.instructions

            val (initIndex, itemRegister) = findConstruction(instructions, itemType, "Home")

            // The ArrayList.add that appends the item (second register is the item).
            var addIndex = -1
            for (i in initIndex + 1 until minOf(initIndex + 5, instructions.size)) {
                val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
                if (instructions[i].opcode == Opcode.INVOKE_VIRTUAL &&
                    ref?.definingClass == "Ljava/util/ArrayList;" && ref.name == "add" &&
                    registersOf(instructions, i).getOrNull(1) == itemRegister
                ) {
                    addIndex = i
                    break
                }
            }
            if (addIndex < 0) {
                throw PatchException("Home shorts shelf list add not found in builder method")
            }

            // The add's boolean result must be unused for a bare nop to be safe.
            val nextOpcode = instructions.getOrNull(addIndex + 1)?.opcode
            if (nextOpcode == Opcode.MOVE_RESULT || nextOpcode == Opcode.MOVE_RESULT_OBJECT ||
                nextOpcode == Opcode.MOVE_RESULT_WIDE
            ) {
                throw PatchException("Home shorts shelf list add result is used; refusing to remove it")
            }

            method.replaceInstruction(addIndex, "nop")
        }

        // ---- Watch page shelf (9.22.0+ only; skipped when absent) ----
        val watchItemType = ShortCarouselItemFingerprint.classDefOrNull?.type
        if (watchItemType != null) {
            val method = WatchShortsShelfBuilderFingerprint.methodOrNull
                ?: throw PatchException(
                    "ShortCarousel item exists but its watch page creation site was not found",
                )
            val instructions = method.implementation!!.instructions

            val (initIndex, itemRegister) = findConstruction(instructions, watchItemType, "Watch page")

            // The listOf(item) call wrapping the shelf item as its section list.
            var listOfIndex = -1
            for (i in initIndex + 1 until minOf(initIndex + 5, instructions.size)) {
                val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
                if (instructions[i].opcode == Opcode.INVOKE_STATIC &&
                    ref?.returnType == "Ljava/util/List;" &&
                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") &&
                    registersOf(instructions, i) == listOf(itemRegister)
                ) {
                    listOfIndex = i
                    break
                }
            }
            if (listOfIndex < 0) {
                throw PatchException("Watch page shorts shelf listOf not found in builder method")
            }

            // Its result register: the section list. Replace
            //   invoke-static listOf(item) / move-result-object vR
            // with
            //   new-instance vR, ArrayList / invoke-direct vR, ArrayList.<init>()
            // so the section list is empty and dropped by the assembler's
            // own empty-section filter.
            val resultInsn = instructions.getOrNull(listOfIndex + 1)
            if (resultInsn?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Watch page shorts shelf listOf result is not moved; refusing to replace it")
            }
            val resultRegister = (resultInsn as OneRegisterInstruction).registerA

            method.replaceInstruction(
                listOfIndex,
                "new-instance v$resultRegister, Ljava/util/ArrayList;",
            )
            method.replaceInstruction(
                listOfIndex + 1,
                "invoke-direct { v$resultRegister }, Ljava/util/ArrayList;-><init>()V",
            )
        }
    }
}
