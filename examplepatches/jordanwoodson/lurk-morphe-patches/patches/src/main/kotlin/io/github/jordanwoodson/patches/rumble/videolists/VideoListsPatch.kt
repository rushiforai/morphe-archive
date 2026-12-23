package io.github.jordanwoodson.patches.rumble.videolists

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_INTERFACE
import io.github.jordanwoodson.patches.rumble.shared.fieldGetter
import io.github.jordanwoodson.patches.rumble.shared.requireNoBranchTo
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.compose.dtoGetterFingerprint
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.requireLowRegisters

private const val DTO = "Lcom/rumble/network/dto"
private const val LIST = "Ljava/util/List;"

/** What a list is, for RumbleInterface.videos: any list of videos, or a video's related videos. */
private const val LIST_KIND = 0
private const val RELATED_KIND = 1

// The lists of videos the server sends (Gson DTOs, found by field name): Home sections, the related endpoint's
// list and a video's own related videos, search results and category pages.
private val VIDEO_LISTS = listOf(
    Triple("Home section videos", dtoGetterFingerprint("$DTO/home/HomeSectionDto;", "videos", LIST), LIST_KIND),
    Triple("Home section items", dtoGetterFingerprint("$DTO/home/HomeSectionDto;", "items", LIST), LIST_KIND),
    Triple("related videos", dtoGetterFingerprint("$DTO/video/RelatedVideoData;", "videos", LIST), RELATED_KIND),
    Triple("video related", dtoGetterFingerprint("$DTO/video/Video;", "related", LIST), RELATED_KIND),
    Triple("search videos", dtoGetterFingerprint("$DTO/search/VideoItems;", "items", LIST), LIST_KIND),
    Triple("category videos", dtoGetterFingerprint("$DTO/discover/CategoryVideoListData;", "items", LIST), LIST_KIND),
)

// The mapper of a claimed Home section: (section, Gson, premium) to Rumble's own model.
private object ClaimedSectionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("$DTO/home/ClaimResponseDto;", "Lcom/google/gson/Gson;", "Z"),
)

/**
 * Passes the server's video lists through RumbleInterface.videos, once, for the patches that leave videos out:
 * Block ads (Boosted videos), Hide premium-only videos, Hide comments and related videos and Hide streams.
 */
internal val videoListsPatch = bytecodePatch(
    description = "Lets the Rumble patches leave videos out of lists.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        VIDEO_LISTS.forEach { (what, fingerprint, kind) ->
            fingerprint.single("$what getter").method.apply {
                // iget-object v0, p0 (= v1): after the read only the list is used, so this's register is free
                // for the kind.
                val getter = fieldGetter("$what getter")
                val list = getter.value
                val scratch = getter.self
                requireLowRegisters("video list kind", scratch)
                addInstructions(
                    1,
                    """
                        const/4 v$scratch, $kind
                        ${invokeStatic("$RUMBLE_INTERFACE->videos(Ljava/util/List;I)Ljava/util/List;", list, scratch)}
                        move-result-object v$list
                    """,
                )
            }
        }

        // Home's sections that load after the page ("claimed"): their items come as JSON, which the mapper reads
        // as a list of videos, categories, creators, playlists or feed items, by the section's kind.
        ClaimedSectionFingerprint.single("claimed Home section").method.apply {
            val code = implementation!!.instructions.toList()
            val lists = code.indices.filter { index ->
                val type = (code[index] as? ReferenceInstruction)?.reference as? TypeReference
                code[index].opcode == Opcode.CHECK_CAST && type?.type == LIST
            }
            if (lists.isEmpty()) throw RUMBLE.error("a claimed Home section has no lists")
            lists.reversed().forEach { index ->
                val list = (code[index] as OneRegisterInstruction).registerA
                requireNoBranchTo(index + 1, "a claimed Home section's list")
                addInstructions(
                    index + 1,
                    """
                        invoke-static/range { v$list .. v$list }, $RUMBLE_INTERFACE->videos($LIST)$LIST
                        move-result-object v$list
                    """,
                )
            }
        }
    }
}
