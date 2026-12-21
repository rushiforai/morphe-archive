package app.template.patches.onefootball.misc.sharing

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_ONEFOOTBALL
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.freeRegisterProviderChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.stringRef() =
    if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) ((this as ReferenceInstruction).reference as? StringReference)?.string else null

private fun Instruction.calls(owner: String, name: String) =
    methodRef()?.let { it.definingClass == owner && it.name == name } == true

/** Index of the move-result right after the `String.contains("video")` check, after checking the branch that reads it. */
private fun MutableMethod.videoCheckResult(what: String): Int {
    val insns = implementation!!.instructions
    val contains = insns.indexOfFirst { it.calls("Ljava/lang/String;", "contains") }
    val result = insns.getOrNull(contains + 1)
    val branch = insns.getOrNull(contains + 2)
    if (contains < 0 || insns.getOrNull(contains - 1)?.stringRef() != "video" || result?.opcode != Opcode.MOVE_RESULT ||
        (branch?.opcode != Opcode.IF_EQZ && branch?.opcode != Opcode.IF_NEZ) ||
        (branch as OneRegisterInstruction).registerA != (result as OneRegisterInstruction).registerA
    ) {
        throw PatchException("Clean shared links: $what no longer branches on contains(\"video\")")
    }
    return contains + 1
}

// 2026-12-20, 15.155.0: match links are built in one StringBuilder: locale, utcOffset, period and
// variable (the preview image's score key), then "&utm_source=android-app&utm_medium=organic-share
// &utm_campaign=" + the screen name and "&utm_content=match". The link is built twice (preview request,
// then SharingData.url, the shared link); every string built after the utm append goes through
// String.replaceAll("&utm_[^&]*", ""). The video
// link helpers (string and deep link) answer "not a video", so they hand back the link as it came;
// the shareable match deep link loses its four utm_* map entries. Locale and time offset stay.
@Suppress("unused")
val cleanSharedLinksPatch = bytecodePatch(
    name = "Clean shared links",
    description = "Removes tracking from shared links.",
) {
    compatibleWith(COMPATIBILITY_ONEFOOTBALL)

    execute {
        // Validate every site before the first edit.
        val match = MatchSharingDataFingerprint.method
        val matchInsns = match.implementation!!.instructions
        val utmContent = matchInsns.indexOfFirst { it.stringRef() == MATCH_UTM_CONTENT }
        if (utmContent < 0) throw PatchException("Clean shared links: $MATCH_UTM_CONTENT is gone from the match link")
        // The link is built twice from the same utm strings: once for the preview request, once for
        // SharingData.url (what is shared). Clean every string built after the utm append.
        val linkSites = (utmContent + 1 until matchInsns.size).filter {
            matchInsns[it].calls("Ljava/lang/StringBuilder;", "toString")
        }.map { toString ->
            val linkResult = matchInsns.getOrNull(toString + 1)
            if (linkResult?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Clean shared links: a match link string is not kept in a register")
            }
            match.requireNoBranchTargetAt(toString + 2, "Clean shared links (match link)")
            toString to (linkResult as OneRegisterInstruction).registerA
        }
        if (linkSites.size < 2) {
            throw PatchException("Clean shared links: expected the preview and the shared match link, found ${linkSites.size} strings")
        }

        val videoString = VideoUtmStringFingerprint.method
        val videoDeepLink = VideoUtmDeepLinkFingerprint.method
        val stringResult = videoString.videoCheckResult("enrichWithVideoUtm(String)")
        val deepLinkResult = videoDeepLink.videoCheckResult("enrichWithVideoUtm(DeepLinkUri)")
        videoString.requireNoBranchTargetAt(stringResult + 1, "Clean shared links (video link)")
        videoDeepLink.requireNoBranchTargetAt(deepLinkResult + 1, "Clean shared links (video deep link)")

        val shareable = ShareableMatchViewFingerprint.method
        val shareableInsns = shareable.implementation!!.instructions
        val utmPuts = shareableInsns.indices.filter { index ->
            val put = shareableInsns[index]
            put.calls("Ljava/util/HashMap;", "put") && (put as? FiveRegisterInstruction)?.let { call ->
                // The key register was last set by a const-string "utm_..." in the two instructions before.
                (index - 2 until index).any { k ->
                    val key = shareableInsns.getOrNull(k)
                    key?.stringRef()?.startsWith("utm_") == true && (key as OneRegisterInstruction).registerA == call.registerD
                }
            } == true
        }
        if (utmPuts.size != 4 || utmPuts.any {
                shareableInsns[it].location.labels.isNotEmpty() ||
                    shareableInsns.getOrNull(it + 1)?.opcode?.name?.startsWith("move-result") == true
            }
        ) {
            throw PatchException("Clean shared links: expected 4 utm_* entries in the shareable match link, found ${utmPuts.size}")
        }

        // 1. Match links: link = link.replaceAll("&utm_[^&]*", "") right after each StringBuilder.toString(),
        // last site first so the earlier indices stay valid.
        for ((toString, link) in linkSites.sortedByDescending { it.first }) {
            val registers = match.freeRegisterProviderChecked(toString + 2, 3, listOf(link))
            val (copy, regex, empty) = List(3) { registers.getFreeRegister4Bit() }
            match.addInstructionsChecked(
                toString + 2,
                """
                    move-object/from16 v$copy, v$link
                    const-string v$regex, "&utm_[^&]*"
                    const-string v$empty, ""
                    invoke-virtual {v$copy, v$regex, v$empty}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$copy
                    move-object/from16 v$link, v$copy
                """,
            )
        }

        // 2. Video links: the contains("video") result reads false.
        for ((method, result) in listOf(videoString to stringResult, videoDeepLink to deepLinkResult)) {
            val register = (method.implementation!!.instructions[result] as OneRegisterInstruction).registerA
            method.addInstructionChecked(result + 1, "const/16 v$register, 0x0")
        }

        // 3. Shareable match deep link: drop the utm_* puts (their results are unused), last first.
        utmPuts.sortedDescending().forEach { shareable.removeInstruction(it) }
    }
}
