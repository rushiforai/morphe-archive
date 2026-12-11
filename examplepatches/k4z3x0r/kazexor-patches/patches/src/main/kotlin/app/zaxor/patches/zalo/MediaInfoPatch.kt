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

internal val mediaInfoPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.MEDIA_INFO, selfReportedHook = true)

        // 1. Message long-press menu entry via shared MessageMenuHook.
        installSharedMessageMenuHook(PatchId.MEDIA_INFO)
        enableMessageMenuContributor("isMediaInfoPatchApplied")

        // 2. Structurally resolve BaseImageViewer / ItemAlbumMobile / MediaStoreItem metadata via shared anchor.
        val viewer = ZaloImageViewerAnchor.resolveMetadata("MediaInfoPatch")
        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedViewerItemField", viewer.viewerItemField)
        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedItemSizeField", viewer.itemSizeField)
        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedItemLocalPathField", viewer.itemLocalPathField)
        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedItemMediaStoreField", viewer.itemMediaStoreField)
        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedMediaStorePathField", viewer.mediaStorePathField)
        bakeStringStub(MEDIA_INFO_INSPECTOR, "bakedMessageAttachField", viewer.messageAttachField)

        // 3. Hook BaseImageViewer lifecycle (onViewCreated after super + refresh entry, 0 local registers).
        ZaloImageViewerAnchor.hookViewerLifecycle(viewer, MEDIA_INFO_INSPECTOR, "MediaInfoPatch")

        registerTouched(PatchId.MEDIA_INFO, viewer.viewerCreated)
        registerTouched(PatchId.MEDIA_INFO, viewer.refreshMethod)
        attachZaxorSettings("attachMediaInfo")
    }
}
