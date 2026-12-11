/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val imageOcrPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.ON_DEVICE_IMAGE_OCR, selfReportedHook = true)

        // 1. Message long-press menu entry via shared MessageMenuHook.
        installSharedMessageMenuHook(PatchId.ON_DEVICE_IMAGE_OCR)
        enableMessageMenuContributor("isImageOcrPatchApplied")

        // 2. Structurally resolve BaseImageViewer / ItemAlbumMobile / MediaStoreItem fields via shared anchor.
        val viewer = ZaloImageViewerAnchor.resolveMetadata("ImageOcrPatch")
        bakeStringStub(IMAGE_OCR_TOOL, "bakedViewerItemField", viewer.viewerItemField)
        bakeStringStub(IMAGE_OCR_TOOL, "bakedItemLocalPathField", viewer.itemLocalPathField)
        bakeStringStub(IMAGE_OCR_TOOL, "bakedItemMediaStoreField", viewer.itemMediaStoreField)
        bakeStringStub(IMAGE_OCR_TOOL, "bakedMediaStorePathField", viewer.mediaStorePathField)
        bakeStringStub(IMAGE_OCR_TOOL, "bakedMessageAttachField", viewer.messageAttachField)

        // 3. Hook BaseImageViewer lifecycle (onViewCreated after super + refresh entry, 0 local registers).
        ZaloImageViewerAnchor.hookViewerLifecycle(viewer, IMAGE_OCR_TOOL, "ImageOcrPatch")

        registerTouched(PatchId.ON_DEVICE_IMAGE_OCR, viewer.viewerCreated)
        registerTouched(PatchId.ON_DEVICE_IMAGE_OCR, viewer.refreshMethod)
        attachZaxorSettings("attachImageOcr")
    }
}
