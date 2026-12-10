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
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val QUICK_COMMENT_VIEW =
    "Lcom/zing/zalo/social/features/feed_interaction/quick_comment/QuickCommentView;"
private const val FEED_DETAILS_VIEW =
    "Lcom/zing/zalo/social/presentation/detail/feed_detail/FeedDetailsView;"
private const val IMAGE_COMMENT_VIEW =
    "Lcom/zing/zalo/social/presentation/detail/photo_detail/ImageCommentView;"
private const val UPDATE_STATUS_VIEW =
    "Lcom/zing/zalo/social/features/update_feed/post_feed/presentation/fpf/UpdateStatusView;"
private const val QUICK_PICKER_VIEW =
    "Lcom/zing/zalo/ui/picker/QuickPickerView;"
private const val WALL_COMMENT_PHOTO_PICKER =
    "Lapp/zaxor/extension/zalo/social/WallCommentPhotoPicker;"

private object QuickCommentOnActivityResultFingerprint : Fingerprint(
    definingClass = QUICK_COMMENT_VIEW,
    name = "onActivityResult",
    returnType = "V",
    parameters = listOf("I", "I", "Landroid/content/Intent;"),
    filters = listOf(
        literal(1002),
        methodCall(returnType = "Ljava/util/ArrayList;", parameters = listOf("Landroid/content/Intent;")),
    ),
)

private fun resolveGalleryPresenterCallback(
    hostClassDesc: String,
    onActivityResult: MutableMethod,
): Pair<FieldReference, MethodReference> {
    val arInsns = onActivityResult.implementation!!.instructions.toList()
    val extractorIdx = arInsns.indexOfFirst { ins ->
        ins.opcode == Opcode.INVOKE_STATIC &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                ref.returnType == "Ljava/util/ArrayList;" &&
                    ref.parameterTypes.map { it.toString() } == listOf("Landroid/content/Intent;")
            } == true
    }
    check(extractorIdx >= 1) { "Failed to locate gallery result extractor in $hostClassDesc.onActivityResult" }

    val presenterField = ((extractorIdx + 1 until minOf(arInsns.size, extractorIdx + 10)) + (0 until extractorIdx).reversed())
        .firstNotNullOfOrNull { idx ->
            val ins = arInsns[idx]
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == hostClassDesc) ref else null
        }
    val presenterCallback = (extractorIdx + 1 until minOf(arInsns.size, extractorIdx + 16)).firstNotNullOfOrNull { idx ->
        val ins = arInsns[idx]
        if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_INTERFACE) return@firstNotNullOfOrNull null
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
        if (presenterField != null &&
            ref.definingClass == presenterField.type &&
            ref.returnType == "V" &&
            (ref.parameterTypes.map { it.toString() } == listOf("Ljava/util/ArrayList;") ||
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/util/List;"))
        ) ref else null
    }
    check(presenterField != null && presenterCallback != null) {
        "Failed to resolve $hostClassDesc presenter media callback"
    }
    return presenterField to presenterCallback
}

private fun hookD8SafeVoidExits(
    method: MutableMethod,
    entrySmali: String,
    exitZeroArgMethod: String,
) {
    val insns = method.implementation!!.instructions.toList()
    val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }.reversed()
    check(returnIndices.isNotEmpty()) { "${method.definingClass}->${method.name} has no RETURN_VOID" }
    for (retIdx in returnIndices) {
        method.replaceInstruction(
            retIdx,
            "invoke-static {}, $WALL_COMMENT_PHOTO_PICKER->$exitZeroArgMethod()V",
        )
        method.addInstruction(retIdx + 1, "return-void")
    }
    method.addInstructions(0, entrySmali)
}

@Suppress("unused")
val wallCommentGooglePhotosPatch = patch(
    name = "Wall comment Google Photos picker",
    description = "Adds a high-contrast, theme-adaptive Google Photos / Android System Photo Picker button " +
        "next to the default gallery icon when commenting on Wall & Personal Profile posts and when " +
        "creating new Wall posts (Issue #20).",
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
        registerApplied(PatchId.WALL_COMMENT_GOOGLE_PHOTOS_PICKER)
        val hookedMethods = mutableListOf<MutableMethod>()

        // 1) QuickCommentView — Timeline / Wall quick-comment sheet
        val qcvClass = mutableClassDefBy(QUICK_COMMENT_VIEW)
        val layoutBuilder = qcvClass.methods.single { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/widget/LinearLayout;") &&
                m.implementation != null
        }
        check(QuickCommentOnActivityResultFingerprint.matchAll(1..1).size == 1) {
            "Failed to match QuickCommentView.onActivityResult"
        }
        val (qcvPresenterField, qcvCallback) = resolveGalleryPresenterCallback(
            QUICK_COMMENT_VIEW,
            QuickCommentOnActivityResultFingerprint.method,
        )
        bakeStringStub(WALL_COMMENT_PHOTO_PICKER, "bakedPresenterFieldName", qcvPresenterField.name)
        bakeStringStub(WALL_COMMENT_PHOTO_PICKER, "bakedPresenterOnMediaMethodName", qcvCallback.name)

        // Capture (p0, p1) at index 0 before D8/R8 reuses parameter registers (v14/v15) for unrelated locals,
        // and replace every RETURN_VOID branch-label-safely with zero-arg attachPending() + return-void (fixes Issue #22).
        hookD8SafeVoidExits(
            layoutBuilder,
            "invoke-static/range {p0 .. p1}, $WALL_COMMENT_PHOTO_PICKER->rememberCommentRoot(Ljava/lang/Object;Landroid/widget/LinearLayout;)V",
            "attachPending",
        )
        hookedMethods += layoutBuilder

        // 2) FeedDetailsView — Wall post detail & commenting on posts from Personal Profile pages
        val fdvClass = mutableClassDefBy(FEED_DETAILS_VIEW)
        val fdvLayout = fdvClass.methods.single { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name != "onClick" &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/view/View;") &&
                m.implementation?.instructions?.let { insns ->
                    insns.any { ins ->
                        ins.opcode == Opcode.SGET &&
                            ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.name == "btnGallery"
                    } && insns.any { ins ->
                        ins.opcode == Opcode.INVOKE_VIRTUAL &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == "findViewById"
                    }
                } == true
        }
        val fdvOnActivityResult = fdvClass.methods.single { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name == "onActivityResult" &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("I", "I", "Landroid/content/Intent;") &&
                m.implementation != null
        }
        val (fdvPresenterField, fdvCallback) = resolveGalleryPresenterCallback(FEED_DETAILS_VIEW, fdvOnActivityResult)
        bakeStringStub(WALL_COMMENT_PHOTO_PICKER, "bakedDetailPresenterFieldName", fdvPresenterField.name)
        bakeStringStub(WALL_COMMENT_PHOTO_PICKER, "bakedDetailPresenterOnMediaMethodName", fdvCallback.name)
        hookD8SafeVoidExits(
            fdvLayout,
            "invoke-static/range {p0 .. p1}, $WALL_COMMENT_PHOTO_PICKER->rememberDetailRoot(Ljava/lang/Object;Landroid/view/View;)V",
            "attachPendingDetail",
        )
        hookedMethods += fdvLayout

        // 3) ImageCommentView — Full-screen photo/album post comments on Wall & Personal Profile pages
        val icvClass = mutableClassDefBy(IMAGE_COMMENT_VIEW)
        val icvLayout = icvClass.methods.single { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name != "onClick" &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/view/View;") &&
                m.implementation?.instructions?.let { insns ->
                    insns.any { ins ->
                        ins.opcode == Opcode.SGET &&
                            ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.name == "btnGallery"
                    } && insns.any { ins ->
                        ins.opcode == Opcode.INVOKE_VIRTUAL &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == "findViewById"
                    }
                } == true
        }
        val icvOnActivityResult = icvClass.methods.single { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name == "onActivityResult" &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("I", "I", "Landroid/content/Intent;") &&
                m.implementation != null
        }
        val (icvPresenterField, icvCallback) = resolveGalleryPresenterCallback(IMAGE_COMMENT_VIEW, icvOnActivityResult)
        bakeStringStub(WALL_COMMENT_PHOTO_PICKER, "bakedImagePresenterFieldName", icvPresenterField.name)
        bakeStringStub(WALL_COMMENT_PHOTO_PICKER, "bakedImagePresenterOnMediaMethodName", icvCallback.name)
        hookD8SafeVoidExits(
            icvLayout,
            "invoke-static/range {p0 .. p1}, $WALL_COMMENT_PHOTO_PICKER->rememberImageCommentRoot(Ljava/lang/Object;Landroid/view/View;)V",
            "attachPendingImageComment",
        )
        hookedMethods += icvLayout

        // 4) UpdateStatusView — Creating new Wall posts (Timeline & Personal Profile)
        val usvClass = mutableClassDefBy(UPDATE_STATUS_VIEW)
        val usvInitViews = usvClass.methods.single { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.SGET &&
                        ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.name == "btn_post_attach_photo"
                } == true
        }
        val usvInsns = usvInitViews.implementation!!.instructions.toList()
        val attachPhotoSgetIdx = usvInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.SGET &&
                ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.name == "btn_post_attach_photo"
        }
        check(attachPhotoSgetIdx >= 1) { "Failed to locate btn_post_attach_photo binding in UpdateStatusView" }

        val statusRootField = (attachPhotoSgetIdx - 1 downTo maxOf(0, attachPhotoSgetIdx - 5)).firstNotNullOfOrNull { idx ->
            val ins = usvInsns[idx]
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == UPDATE_STATUS_VIEW && ref.type == "Landroid/view/View;") ref else null
        }
        val statusAttachPhotoField = (attachPhotoSgetIdx + 1 until minOf(usvInsns.size, attachPhotoSgetIdx + 8)).firstNotNullOfOrNull { idx ->
            val ins = usvInsns[idx]
            if (ins.opcode != Opcode.IPUT_OBJECT) return@firstNotNullOfOrNull null
            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == UPDATE_STATUS_VIEW) ref else null
        }
        val statusPhotoUpdater = usvClass.methods.single { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;") &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == QUICK_PICKER_VIEW &&
                                ref.parameterTypes.map { it.toString() } == listOf("Ljava/util/List;", "Ljava/util/List;")
                        } == true
                } == true
        }
        val statusSelectedPhotosField = statusPhotoUpdater.implementation!!.instructions.firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == UPDATE_STATUS_VIEW && ref.type == "Ljava/util/ArrayList;") ref else null
        }
        check(statusRootField != null && statusAttachPhotoField != null && statusSelectedPhotosField != null) {
            "Failed to resolve UpdateStatusView photo composer metadata"
        }

        bakeStringStub(WALL_COMMENT_PHOTO_PICKER, "bakedStatusRootViewFieldName", statusRootField.name)
        bakeStringStub(WALL_COMMENT_PHOTO_PICKER, "bakedStatusAttachPhotoFieldName", statusAttachPhotoField.name)
        bakeStringStub(WALL_COMMENT_PHOTO_PICKER, "bakedStatusSelectedPhotosFieldName", statusSelectedPhotosField.name)
        bakeStringStub(WALL_COMMENT_PHOTO_PICKER, "bakedStatusOnMediaMethodName", statusPhotoUpdater.name)
        hookD8SafeVoidExits(
            usvInitViews,
            "invoke-static/range {p0 .. p0}, $WALL_COMMENT_PHOTO_PICKER->rememberStatusComposer(Ljava/lang/Object;)V",
            "attachPendingStatusComposer",
        )
        hookedMethods += usvInitViews

        // Declare Google Photos packages in <queries> for Android 11+ (API 30+) package visibility
        document("AndroidManifest.xml").use { doc ->
            val queries = doc.getElementsByTagName("queries").item(0) as? Element
                ?: (doc.documentElement.appendChild(doc.createElement("queries")) as Element)
            val existing = queries.getElementsByTagName("package")
            val declared = (0 until existing.length)
                .map { (existing.item(it) as Element).getAttribute("android:name") }
                .toSet()
            for (pkg in listOf("com.google.android.apps.photos", "app.morphe.android.apps.photos")) {
                if (pkg !in declared) {
                    val pkgEl = doc.createElement("package")
                    pkgEl.setAttribute("android:name", pkg)
                    queries.appendChild(pkgEl)
                }
            }
        }

        attachZaxorSettings("attachWallCommentGooglePhotos")
        registerHooks(PatchId.WALL_COMMENT_GOOGLE_PHOTOS_PICKER, *hookedMethods.toTypedArray())
    }
}
