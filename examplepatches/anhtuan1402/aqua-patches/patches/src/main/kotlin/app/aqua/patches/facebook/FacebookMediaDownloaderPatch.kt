package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private object FbVideoDataSourceInitFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/video/engine/api/VideoDataSource;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("L"),
)

private object FbMediaGalleryDataCoreInitFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/photos/mediagallery/util/MediaGalleryDataCore;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;", "Ljava/lang/String;", "I", "I"),
)

// Lives in ProfilePictureMediaQuery (590.0) or PaginatedMediaQuery (590.1+).
private object FbProfilePictureUriFingerprint : Fingerprint(
    filters = listOf(
        string("uri"),
        string("imageHigh"),
        string("should_show_profile_picture_guard"),
    ),
    custom = { _, classDef ->
        classDef.type.startsWith("Lcom/facebook/photos/mediafetcher/query/")
    },
)

@Suppress("unused")
val facebookMediaDownloaderPatch = patch(
    name = "One-tap Media Downloader",
    description = "Adds a floating one-tap Aqua download button to save HD Videos, Reels, Stories, and full-resolution Photos directly to Movies/Aqua and Pictures/Aqua.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("mediaDownloaderRegistered")

        // 1. Observe VideoDataSource constructors to capture HD/SD/DASH playable video URIs.
        val vdsMatches = FbVideoDataSourceInitFingerprint.matchAll(1..4)
        vdsMatches.forEach { match ->
            val method = match.method
            val retIndices = method.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            retIndices.asReversed().forEach { idx ->
                method.addInstructions(
                    idx,
                    "invoke-static {p0}, $FB_MEDIA->onVideoDataSourceCreated(Ljava/lang/Object;)V",
                )
            }
        }

        // 2. Observe MediaGalleryDataCore constructor to capture high-resolution photo URIs.
        check(FbMediaGalleryDataCoreInitFingerprint.matchAll(1..1).size == 1)
        val galleryInit = FbMediaGalleryDataCoreInitFingerprint.method
        val galleryRets = galleryInit.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
        galleryRets.asReversed().forEach { idx ->
            galleryInit.addInstructions(
                idx,
                """
                    invoke-static {p2}, $FB_MEDIA->onPhotoUrlObserved(Ljava/lang/String;)V
                    invoke-static {p3}, $FB_MEDIA->onPhotoUrlObserved(Ljava/lang/String;)V
                """.trimIndent(),
            )
        }

        // 3. Observe ProfilePictureMediaQuery to capture full-resolution profile photo URIs.
        check(FbProfilePictureUriFingerprint.matchAll(1..1).size == 1)
        val profileMethod = FbProfilePictureUriFingerprint.method
        val insns = profileMethod.implementation!!.instructions.toList()
        val uriConstIdx = insns.indexOfFirst { insn ->
            (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "uri"
        }
        check(uriConstIdx >= 0) { "Missing \"uri\" string in ProfilePictureMediaQuery" }
        val setStrIdx = (uriConstIdx + 1 until minOf(uriConstIdx + 5, insns.size)).firstOrNull { idx ->
            val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "setString" && ref.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/String;")
        }
        check(setStrIdx != null) { "Missing setString(String, String) after \"uri\" in ProfilePictureMediaQuery" }
        val setStrInsn = insns[setStrIdx] as FiveRegisterInstruction
        val uriReg = setStrInsn.registerE
        val observeCall = if (uriReg < 16) {
            "invoke-static {v$uriReg}, $FB_MEDIA->onPhotoUrlObserved(Ljava/lang/String;)V"
        } else {
            "invoke-static/range {v$uriReg .. v$uriReg}, $FB_MEDIA->onPhotoUrlObserved(Ljava/lang/String;)V"
        }
        profileMethod.addInstructions(setStrIdx, observeCall)

        // 4. Inject native Download button directly into Reels UDDSideBarComponent (beside Like/Comment/Share).
        applyFacebookReelSidebarButton()
    }
}
