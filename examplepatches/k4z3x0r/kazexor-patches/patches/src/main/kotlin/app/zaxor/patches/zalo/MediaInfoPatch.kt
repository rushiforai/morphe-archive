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

private const val BASE_IMAGE_VIEWER = "Lcom/zing/zalo/ui/imageviewer/BaseImageViewer;"
private const val BASE_CHAT_IMAGE_VIEWER = "Lcom/zing/zalo/ui/imageviewer/BaseChatImageViewer;"
private const val ITEM_ALBUM_MOBILE = "Lcom/zing/zalo/control/ItemAlbumMobile;"
private const val MEDIA_STORE_ITEM = "Lcom/zing/zalo/control/MediaStoreItem;"

private object BaseImageViewerCreatedFingerprint : Fingerprint(
    definingClass = BASE_IMAGE_VIEWER,
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private object BaseImageViewerPageSelectedFingerprint : Fingerprint(
    definingClass = BASE_IMAGE_VIEWER,
    name = "onPageSelected",
    returnType = "V",
    parameters = listOf("I"),
)

@Suppress("unused")
val mediaInfoPatch = patch(
    name = "Media info",
    description = "Inspect real file size, pixel dimensions (MP), video duration/bitrate, JPEG EXIF/GPS status, and Original/HD quality verdict from the message long-press menu and a live badge inside the full-screen media viewer.",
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
        registerApplied(PatchId.MEDIA_INFO, selfReportedHook = true)

        // 1. Message long-press menu entry via shared MessageMenuHook.
        installSharedMessageMenuHook(PatchId.MEDIA_INFO)
        enableMessageMenuContributor("isMediaInfoPatchApplied")

        // 2. Structurally resolve BaseImageViewer's active ItemAlbumMobile field and page-refresh method (C7)
        //    from BaseImageViewer.onPageSelected(I)V (zero hardcoded obfuscated names).
        check(BaseImageViewerCreatedFingerprint.matchAll(1..1).size == 1)
        check(BaseImageViewerPageSelectedFingerprint.matchAll(1..1).size == 1)

        val viewerCls = mutableClassDefBy(BASE_IMAGE_VIEWER)
        val itemField = viewerCls.fields.single { it.type == ITEM_ALBUM_MOBILE }
        val pageSelectedInsns = BaseImageViewerPageSelectedFingerprint.method.implementation!!.instructions.toList()
        val itemWriteIdx = pageSelectedInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.IPUT_OBJECT &&
                ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                    it.definingClass == BASE_IMAGE_VIEWER && it.name == itemField.name && it.type == ITEM_ALBUM_MOBILE
                } == true
        }
        check(itemWriteIdx >= 0) { "BaseImageViewer.onPageSelected missing ItemAlbumMobile field write" }
        val refreshCallRef = pageSelectedInsns.drop(itemWriteIdx + 1).firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
            ((ins as ReferenceInstruction).reference as? MethodReference)?.takeIf {
                it.definingClass == BASE_IMAGE_VIEWER && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
        }
        checkNotNull(refreshCallRef) { "BaseImageViewer.onPageSelected missing refresh call after ItemAlbumMobile update" }
        val refreshMethod = viewerCls.methods.single {
            it.name == refreshCallRef.name && it.parameterTypes.isEmpty() && it.returnType == "V"
        }

        // Structurally resolve ItemAlbumMobile's Size (R), MediaStoreItem (s1), local path (l),
        // MediaStoreItem's local_sharable_path field (n), and Message's attachment field (F1).
        val itemCls = classDefBy(ITEM_ALBUM_MOBILE)
        val sizeField = itemCls.fields.single { it.type == "Landroid/util/Size;" }
        val mediaStoreField = itemCls.fields.single { it.type == MEDIA_STORE_ITEM }

        // Resolve ItemAlbumMobile url field from toString() (", url='"), then local path field as the
        // immediately following ItemAlbumMobile String field written in writeToParcel(Parcel, I).
        val toStringInsns = itemCls.methods.single {
            it.name == "toString" && it.parameterTypes.isEmpty()
        }.implementation!!.instructions.toList()
        val urlStrIdx = toStringInsns.indexOfFirst { ins ->
            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains("url='") == true
        }
        check(urlStrIdx >= 0) { "ItemAlbumMobile.toString missing url=' marker" }
        val urlFieldName = toStringInsns.drop(urlStrIdx + 1).firstNotNullOf { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOf null
            ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                it.definingClass == ITEM_ALBUM_MOBILE && it.type == "Ljava/lang/String;"
            }?.name
        }
        val parcelInsns = itemCls.methods.single {
            it.name == "writeToParcel" && it.parameterTypes.size == 2
        }.implementation!!.instructions.toList()
        val urlParcelIdx = parcelInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.IGET_OBJECT &&
                ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                    it.definingClass == ITEM_ALBUM_MOBILE && it.name == urlFieldName && it.type == "Ljava/lang/String;"
                } == true
        }
        check(urlParcelIdx >= 0) { "ItemAlbumMobile.writeToParcel missing url field $urlFieldName" }
        val itemLocalPathField = parcelInsns.drop(urlParcelIdx + 1).firstNotNullOf { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOf null
            ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                it.definingClass == ITEM_ALBUM_MOBILE && it.type == "Ljava/lang/String;" && it.name != urlFieldName
            }?.name
        }

        // Resolve MediaStoreItem's "local_sharable_path" String field structurally from its JSON constructor.
        val mediaStoreCls = classDefBy(MEDIA_STORE_ITEM)
        val mediaStorePathField = mediaStoreCls.methods.firstNotNullOfOrNull { m ->
            val insns = m.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
            val keyIdx = insns.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "local_sharable_path"
            }
            if (keyIdx < 0) return@firstNotNullOfOrNull null
            insns.subList(keyIdx + 1, minOf(insns.size, keyIdx + 16)).firstNotNullOfOrNull { ins ->
                if (ins.opcode != Opcode.IPUT_OBJECT) return@firstNotNullOfOrNull null
                ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                    it.definingClass == MEDIA_STORE_ITEM && it.type == "Ljava/lang/String;"
                }?.name
            }
        } ?: error("MediaInfoPatch: MediaStoreItem local_sharable_path field not found")

        // Resolve Message's rich attachment field (F1: Lrf4;) from BaseChatImageViewer.k8(Lh04;, ...).
        val chatViewerCls = classDefBy(BASE_CHAT_IMAGE_VIEWER)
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
        } ?: error("MediaInfoPatch: Message attachment field not found in BaseChatImageViewer")

        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedViewerItemField", itemField.name)
        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedItemSizeField", sizeField.name)
        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedItemLocalPathField", itemLocalPathField)
        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedItemMediaStoreField", mediaStoreField.name)
        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedMediaStorePathField", mediaStorePathField)
        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedMessageAttachField", msgAttachField)

        // 3. Hook BaseImageViewer.I5(View, Bundle) right after invoke-super (uses 0 local registers).
        val viewerCreated = BaseImageViewerCreatedFingerprint.method
        val createdInsns = viewerCreated.implementation!!.instructions.toList()
        val superIdx = createdInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_SUPER &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.name == viewerCreated.name
        }
        check(superIdx >= 0) { "BaseImageViewer.onViewCreated missing invoke-super" }
        viewerCreated.addInstructions(
            superIdx + 1,
            "invoke-static/range {p0 .. p1}, $MEDIA_INFO_INSPECTOR->attachImageViewer(Ljava/lang/Object;Landroid/view/View;)V",
        )

        // 4. Hook BaseImageViewer.C7()V at entry (uses 0 local registers) to refresh badge on open & every swipe.
        refreshMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $MEDIA_INFO_INSPECTOR->onImageViewerPageChanged(Ljava/lang/Object;)V",
        )

        registerTouched(PatchId.MEDIA_INFO, viewerCreated)
        registerTouched(PatchId.MEDIA_INFO, refreshMethod)
        attachZaxorSettings("attachMediaInfo")
    }
}
