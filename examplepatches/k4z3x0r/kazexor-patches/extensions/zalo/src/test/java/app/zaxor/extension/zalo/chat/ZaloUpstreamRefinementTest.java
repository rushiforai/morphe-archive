/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public final class ZaloUpstreamRefinementTest {
    @Test
    public void documentViewerRecognizesSupportedFormats() {
        assertTrue(ZaxorDocumentViewer.isSupportedDocument("application/pdf", "report.pdf"));
        assertTrue(ZaxorDocumentViewer.isSupportedDocument("text/plain", "notes.txt"));
        assertTrue(ZaxorDocumentViewer.isSupportedDocument("", "readme.md"));
        assertTrue(ZaxorDocumentViewer.isSupportedDocument("application/json", "config.json"));
        assertTrue(ZaxorDocumentViewer.isSupportedDocument("text/html", "invoice.html"));
        assertFalse(ZaxorDocumentViewer.isSupportedDocument("application/vnd.android.package-archive", "app.apk"));
        assertFalse(ZaxorDocumentViewer.isSupportedDocument("image/png", "photo.png"));
    }

    @Test
    public void fileOpenerLeavesNonApkUntouched() {
        assertFalse(ZaxorFileOpener.filterApkCheck(false));
    }

    @Test
    public void longTextSenderPreservesDisabledOriginalLimit() {
        assertTrue(LongTextFileSender.maxComposerChars(10_000) == 10_000);
    }

    @Test
    public void fakeGroupRoleDefaultsToOriginalWhenNoContext() {
        assertFalse(FakeGroupRoleController.filterIsAdmin(false));
        assertTrue(FakeGroupRoleController.filterIsAdmin(true));
        assertFalse(FakeGroupRoleController.filterIsOwner(false));
        assertTrue(FakeGroupRoleController.filterIsOwner(true));
    }
}
