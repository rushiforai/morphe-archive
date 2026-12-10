/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val OCR_BASE_IMAGE_VIEWER = "Lcom/zing/zalo/ui/imageviewer/BaseImageViewer;"
private const val OCR_BASE_CHAT_IMAGE_VIEWER = "Lcom/zing/zalo/ui/imageviewer/BaseChatImageViewer;"
private const val OCR_ITEM_ALBUM_MOBILE = "Lcom/zing/zalo/control/ItemAlbumMobile;"
private const val OCR_MEDIA_STORE_ITEM = "Lcom/zing/zalo/control/MediaStoreItem;"

private object OcrImageViewerCreatedFingerprint : Fingerprint(
    definingClass = OCR_BASE_IMAGE_VIEWER,
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private object OcrImageViewerPageSelectedFingerprint : Fingerprint(
    definingClass = OCR_BASE_IMAGE_VIEWER,
    name = "onPageSelected",
    returnType = "V",
    parameters = listOf("I"),
)

@Suppress("unused")
val imageOcrPatch = patch(
    name = "On-device image OCR",
    description = "Zero-bloat on-device text & VietQR bank-account extraction from Zalo photos via message long-press menu and a quick OCR pill inside the full-screen image viewer, with 1-tap copy and Google Lens fallback.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(
            AppTarget(version = "26.12.01", minSdk = 32),
            AppTarget(version = null, minSdk = 26, isExperimental = true),
        ),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.ON_DEVICE_IMAGE_OCR, selfReportedHook = true)

        // 1. Message long-press menu entry via shared MessageMenuHook.
        installSharedMessageMenuHook(PatchId.ON_DEVICE_IMAGE_OCR)
        enableMessageMenuContributor("isImageOcrPatchApplied")

        // 2. Structurally resolve BaseImageViewer / ItemAlbumMobile / MediaStoreItem fields.
        check(OcrImageViewerCreatedFingerprint.matchAll(1..1).size == 1)
        check(OcrImageViewerPageSelectedFingerprint.matchAll(1..1).size == 1)

        val viewerCls = mutableClassDefBy(OCR_BASE_IMAGE_VIEWER)
        val itemField = viewerCls.fields.single { it.type == OCR_ITEM_ALBUM_MOBILE }
        val pageSelectedInsns = OcrImageViewerPageSelectedFingerprint.method.implementation!!.instructions.toList()
        val itemWriteIdx = pageSelectedInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.IPUT_OBJECT &&
                ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                    it.definingClass == OCR_BASE_IMAGE_VIEWER && it.name == itemField.name && it.type == OCR_ITEM_ALBUM_MOBILE
                } == true
        }
        check(itemWriteIdx >= 0) { "ImageOcrPatch: BaseImageViewer.onPageSelected missing ItemAlbumMobile field write" }
        val refreshCallRef = pageSelectedInsns.drop(itemWriteIdx + 1).firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
            ((ins as ReferenceInstruction).reference as? MethodReference)?.takeIf {
                it.definingClass == OCR_BASE_IMAGE_VIEWER && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
        }
        checkNotNull(refreshCallRef) { "ImageOcrPatch: BaseImageViewer.onPageSelected missing refresh call" }
        val refreshMethod = viewerCls.methods.single {
            it.name == refreshCallRef.name && it.parameterTypes.isEmpty() && it.returnType == "V"
        }

        val itemCls = classDefBy(OCR_ITEM_ALBUM_MOBILE)
        val mediaStoreField = itemCls.fields.single { it.type == OCR_MEDIA_STORE_ITEM }

        val toStringInsns = itemCls.methods.single {
            it.name == "toString" && it.parameterTypes.isEmpty()
        }.implementation!!.instructions.toList()
        val urlStrIdx = toStringInsns.indexOfFirst { ins ->
            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains("url='") == true
        }
        check(urlStrIdx >= 0) { "ImageOcrPatch: ItemAlbumMobile.toString missing url=' marker" }
        val urlFieldName = toStringInsns.drop(urlStrIdx + 1).firstNotNullOf { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOf null
            ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                it.definingClass == OCR_ITEM_ALBUM_MOBILE && it.type == "Ljava/lang/String;"
            }?.name
        }
        val parcelInsns = itemCls.methods.single {
            it.name == "writeToParcel" && it.parameterTypes.size == 2
        }.implementation!!.instructions.toList()
        val urlParcelIdx = parcelInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.IGET_OBJECT &&
                ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                    it.definingClass == OCR_ITEM_ALBUM_MOBILE && it.name == urlFieldName && it.type == "Ljava/lang/String;"
                } == true
        }
        check(urlParcelIdx >= 0) { "ImageOcrPatch: ItemAlbumMobile.writeToParcel missing url field" }
        val itemLocalPathField = parcelInsns.drop(urlParcelIdx + 1).firstNotNullOf { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOf null
            ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                it.definingClass == OCR_ITEM_ALBUM_MOBILE && it.type == "Ljava/lang/String;" && it.name != urlFieldName
            }?.name
        }

        val mediaStoreCls = classDefBy(OCR_MEDIA_STORE_ITEM)
        val mediaStorePathField = mediaStoreCls.methods.firstNotNullOfOrNull { m ->
            val insns = m.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
            val keyIdx = insns.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "local_sharable_path"
            }
            if (keyIdx < 0) return@firstNotNullOfOrNull null
            insns.subList(keyIdx + 1, minOf(insns.size, keyIdx + 16)).firstNotNullOfOrNull { ins ->
                if (ins.opcode != Opcode.IPUT_OBJECT) return@firstNotNullOfOrNull null
                ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                    it.definingClass == OCR_MEDIA_STORE_ITEM && it.type == "Ljava/lang/String;"
                }?.name
            }
        } ?: error("ImageOcrPatch: MediaStoreItem local_sharable_path field not found")

        val chatViewerCls = classDefBy(OCR_BASE_CHAT_IMAGE_VIEWER)
        val msgAttachField = chatViewerCls.methods.firstNotNullOfOrNull { m ->
            val insns = m.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
            if (m.parameterTypes.size < 4 || m.returnType != "V") return@firstNotNullOfOrNull null
            val firstParam = m.parameterTypes[0].toString()
            if (!firstParam.startsWith("L") || firstParam.startsWith("Ljava/") || firstParam.startsWith("Landroid/") || firstParam.startsWith("Lcom/zing/")) {
                return@firstNotNullOfOrNull null
            }
            for (i in 0 until insns.size - 1) {
                if (insns[i].opcode == Opcode.IGET_OBJECT && insns[i + 1].opcode == Opcode.INSTANCE_OF) {
                    val fref = (insns[i] as ReferenceInstruction).reference as? FieldReference ?: continue
                    if (fref.definingClass == firstParam && fref.type.startsWith("L")
                            && !fref.type.startsWith("Ljava/") && !fref.type.startsWith("Landroid/")) {
                        return@firstNotNullOfOrNull fref.name
                    }
                }
            }
            null
        } ?: error("ImageOcrPatch: Message attachment field not found")

        bakeStringStub(IMAGE_OCR_TOOL, "bakedViewerItemField", itemField.name)
        bakeStringStub(IMAGE_OCR_TOOL, "bakedItemLocalPathField", itemLocalPathField)
        bakeStringStub(IMAGE_OCR_TOOL, "bakedItemMediaStoreField", mediaStoreField.name)
        bakeStringStub(IMAGE_OCR_TOOL, "bakedMediaStorePathField", mediaStorePathField)
        bakeStringStub(IMAGE_OCR_TOOL, "bakedMessageAttachField", msgAttachField)

        // 3. Hook BaseImageViewer.I5(View, Bundle) right after invoke-super (uses 0 local registers).
        val viewerCreated = OcrImageViewerCreatedFingerprint.method
        val createdInsns = viewerCreated.implementation!!.instructions.toList()
        val superIdx = createdInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_SUPER &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.name == viewerCreated.name
        }
        check(superIdx >= 0) { "ImageOcrPatch: BaseImageViewer.onViewCreated missing invoke-super" }
        viewerCreated.addInstructions(
            superIdx + 1,
            "invoke-static/range {p0 .. p1}, $IMAGE_OCR_TOOL->attachImageViewer(Ljava/lang/Object;Landroid/view/View;)V",
        )

        // 4. Hook BaseImageViewer refresh at entry (uses 0 local registers).
        refreshMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $IMAGE_OCR_TOOL->onImageViewerPageChanged(Ljava/lang/Object;)V",
        )

        registerTouched(PatchId.ON_DEVICE_IMAGE_OCR, viewerCreated)
        registerTouched(PatchId.ON_DEVICE_IMAGE_OCR, refreshMethod)
        attachZaxorSettings("attachImageOcr")
    }
}
