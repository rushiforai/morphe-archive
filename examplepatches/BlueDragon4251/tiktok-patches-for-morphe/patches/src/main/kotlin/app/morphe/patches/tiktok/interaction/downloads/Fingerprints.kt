/*
 * Sticker source discovery adapted from:
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/tiktok/interaction/downloads/Fingerprints.kt
 */
package app.morphe.patches.tiktok.interaction.downloads

import app.morphe.patches.tiktok.shared.discovery.TikTokFingerprint as Fingerprint
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object AclCommonShareFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    definingClass = "/ACLCommonShare;",
    name = "getCode",
)

internal object AclCommonShare2Fingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    definingClass = "/ACLCommonShare;",
    name = "getShowType",
)

internal object AclCommonShare3Fingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    definingClass = "/ACLCommonShare;",
    name = "getTranscode",
)

internal object DownloadUriFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/net/Uri;",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf("/", "/Camera", "/Camera/", "video/mp4"),
)

internal object AwemeGetVideoFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Lcom/ss/android/ugc/aweme/feed/model/Video;",
    custom = { method, classDef ->
        classDef.endsWith("/Aweme;") &&
            method.name == "getVideo" &&
            method.parameterTypes.isEmpty()
    },
)

internal object CommentImageWatermarkFingerprint : Fingerprint(
    strings = listOf("[tiktok_logo]"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.INVOKE_VIRTUAL && it.getReference<MethodReference>()?.toString() ==
                "Landroid/graphics/Canvas;->drawBitmap(Landroid/graphics/Bitmap;FFLandroid/graphics/Paint;)V"
        } == true
    },
    parameters = listOf("Landroid/graphics/Bitmap;"),
    returnType = "V",
)

internal object StickerPreviewBinderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "L",
        "Z",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
    ),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        if (instructions == null) {
            false
        } else {
            var readsUrlModel = false
            var ownsSmartImageView = false
            var readsViewLayout = false
            var resolvesViewIds = false

            instructions.forEach { instruction ->
                instruction.getReference<FieldReference>()?.let { field ->
                    when (field.type) {
                        "Lcom/ss/android/ugc/aweme/base/model/UrlModel;" -> readsUrlModel = true
                        "Lcom/bytedance/lighten/loader/SmartImageView;" -> ownsSmartImageView = true
                    }
                }

                instruction.getReference<MethodReference>()?.let { reference ->
                    if (reference.definingClass == "Landroid/view/View;" &&
                        reference.name == "getLayoutParams"
                    ) {
                        readsViewLayout = true
                    }
                    if (reference.definingClass == "Landroid/view/View;" &&
                        reference.name == "findViewById"
                    ) {
                        resolvesViewIds = true
                    }
                }
            }

            readsUrlModel && ownsSmartImageView && readsViewLayout && resolvesViewIds
        }
    },
)

private const val PREVIEW_STICKER_ITEM = "Lcom/ss/android/ugc/aweme/im/common/model/StickerItem;"
private const val PREVIEW_COMMENT_STICKER = "Lcom/ss/android/ugc/aweme/comment/model/CommentStickerStruct;"

/**
 * Where the tapped comment sticker's StickerItem comes from in the preview coroutine: the
 * coroutine's own CommentStickerStruct field, read right into the static converter that builds
 * the item (0hUa.LLJJIJIIJIL and 0Hgs.LIZ on TikTok 47.9.3). The converter only reads the
 * struct, so calling it again before each bind hands the extension the same sticker.
 */
internal data class StickerPreviewSource(val struct: FieldReference, val convert: MethodReference)

internal fun Method.stickerPreviewSource(): StickerPreviewSource? {
    val instructions = implementation?.instructions?.toList() ?: return null
    return instructions.indices.mapNotNull { index ->
        val call = instructions[index].takeIf { it.opcode == Opcode.INVOKE_STATIC } as? FiveRegisterInstruction
            ?: return@mapNotNull null
        val convert = call.getReference<MethodReference>()?.takeIf {
            it.returnType == PREVIEW_STICKER_ITEM && it.parameterTypes.map(CharSequence::toString) == listOf(PREVIEW_COMMENT_STICKER)
        } ?: return@mapNotNull null
        val read = instructions.getOrNull(index - 1)?.takeIf { it.opcode == Opcode.IGET_OBJECT } as? TwoRegisterInstruction
            ?: return@mapNotNull null
        val struct = read.getReference<FieldReference>()?.takeIf {
            it.definingClass == definingClass && it.type == PREVIEW_COMMENT_STICKER && read.registerA == call.registerC
        } ?: return@mapNotNull null
        StickerPreviewSource(struct, convert)
    }.distinct().singleOrNull()
}

// 48.4.2 moved the preview into the comment coroutine. Validate both the
// converter and a call to the actual bound preview method before injection.
internal object InlineStickerPreviewFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, owner ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            owner.fields.any { it.type == PREVIEW_COMMENT_STICKER } &&
            method.stickerPreviewSource() != null &&
            method.implementation?.instructions?.any {
                val ref = it.getReference<MethodReference>()
                ref != null && ref.returnType == "V" && ref.parameterTypes.size == 4 &&
                    ref.parameterTypes.drop(1) == listOf("Z", "Ljava/lang/String;", "Ljava/util/Map;")
            } == true
    },
)

internal object StickerPreviewSourceFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/ss/android/ugc/aweme/im/common/model/StickerItem;",
        "Landroid/view/View;",
        "Z",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
    ),
    custom = { method, _ ->
        val references = method.implementation?.instructions
            ?.mapNotNull { it.getReference<MethodReference>() }
            ?: emptyList()

        references.any {
            it.definingClass == "Lcom/ss/android/ugc/aweme/im/common/model/SetSticker;" &&
                it.name == "getSetId" &&
                it.returnType == "Ljava/lang/Long;"
        } && references.any {
            it.definingClass == "Lcom/ss/android/ugc/aweme/im/common/model/SetSticker;" &&
                it.name == "getStaticUrl"
        }
    },
)

internal object DownloadSuccessCoroutineFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(
        "DownloadAction@71a5.startDownload\$globalListener\$1\$onSuccess\$1",
        "filePath",
        "fileExist",
    ),
    custom = { method, _ -> method.name == "invokeSuspend" },
)
