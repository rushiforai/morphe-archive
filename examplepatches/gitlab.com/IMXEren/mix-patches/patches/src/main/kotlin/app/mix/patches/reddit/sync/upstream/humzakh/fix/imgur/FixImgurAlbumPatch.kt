/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.imgur

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.OriginalUserAgentFingerprint

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val IMGUR_CLIENT_ID = "546c25a59c58ad7" // Official Imgur App Client ID.
private const val ALBUM_API_URL = "https://api.imgur.com/3/album/"
private const val IMAGE_API_URL = "https://api.imgur.com/3/image/"

private fun getUrlExtractionSmali(fieldClass: String, fieldName: String, baseUrl: String): String = """
    new-instance t0, Ljava/lang/StringBuilder;
    invoke-direct {t0}, Ljava/lang/StringBuilder;-><init>()V
    const-string t1, "$baseUrl"
    invoke-virtual {t0, t1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    iget-object t1, p0, ${fieldClass}->${fieldName}:Ljava/lang/String;

    const-string t2, "-"
    invoke-virtual {t1, t2}, Ljava/lang/String;->lastIndexOf(Ljava/lang/String;)I
    move-result t2
    if-ltz t2, :no_hyphen
    add-int/lit8 t2, t2, 0x1
    invoke-virtual {t1, t2}, Ljava/lang/String;->substring(I)Ljava/lang/String;
    move-result-object t1
    :no_hyphen

    invoke-virtual {t0, t1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {t0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object t0
    return-object t0
""".trimIndent()

private fun getHeadersSmali(userAgentMethod: String) = """
    new-instance t0, Ljava/util/HashMap;
    invoke-direct {t0}, Ljava/util/HashMap;-><init>()V
    const-string t1, "User-Agent"
    invoke-static {}, $userAgentMethod
    move-result-object t2
    invoke-interface {t0, t1, t2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string t1, "Authorization"
    const-string t2, "Client-ID $IMGUR_CLIENT_ID"
    invoke-interface {t0, t1, t2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-object t0
""".trimIndent()

@Suppress("unused")
val fixImgurAlbumPatch = patch(
    name = "Fix imgur links",
    description = "Fixes imgur.com/a/ links to properly display in the image viewer.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch)

    execute {
        val galleryRequest = ImgurGalleryRequestHeadersFingerprint.method
        val galleryUrl = ExternalGalleryUrlFingerprint.method
        val imageRequest = ImgurImageRequestHeadersFingerprint.method
        val imageUrl = ExternalImageUrlFingerprint.method

        galleryUrl.apply {
            val id = mutableClassDefBy(definingClass).fields.single { it.type == "Ljava/lang/String;" }
            addInstructions(0, getUrlExtractionSmali(definingClass, id.name, ALBUM_API_URL))
        }

        val headers = getHeadersSmali(OriginalUserAgentFingerprint.method.toString())
        galleryRequest.addInstructions(0, headers)

        imageUrl.apply {
            val id = mutableClassDefBy(definingClass).fields.single { it.type == "Ljava/lang/String;" }
            addInstructions(0, getUrlExtractionSmali(definingClass, id.name, IMAGE_API_URL))
        }

        imageRequest.addInstructions(0, headers)

        // Imgur's titled links (imgur.com/a/some-title-ID) end in the id, where Sync kept the first word.
        ImgurIdFingerprint.method.apply {
            val split = instructions.indexOfFirst { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "\\-"
            }
            val first = instructions.withIndex().indexOfFirst { (index, instruction) ->
                index > split && instruction.opcode == Opcode.AGET_OBJECT
            }
            check(split >= 0 && first > split) { "Missing Imgur id hyphen split" }
            val read = getInstruction(first) as ThreeRegisterInstruction
            val parts = read.registerB
            val index = read.registerC
            replaceInstruction(first, "array-length v$index, v$parts")
            addInstructions(first + 1, """
                add-int/lit8 v$index, v$index, -0x1
                aget-object v${read.registerA}, v$parts, v$index
            """.trimIndent())
        }
    }
}
