// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.capcut;

import org.junit.Test;
import static org.junit.Assert.*;

public class ExportScopeTest {
    @Test public void includesBothExportScreens() {
        assertTrue(ExportScope.includes("com.vega.export.edit.view.ExportActivity"));
        assertTrue(ExportScope.includes("com.vega.export.edit.view.ImageExportActivity"));
    }
    @Test public void excludesEditorAndUnrelatedExports() {
        assertFalse(ExportScope.includes("com.vega.edit.editpage.activity.EditActivity"));
        assertFalse(ExportScope.includes("com.vega.export.template.view.TemplateExportActivity"));
        assertFalse(ExportScope.includes("com.vega.main.MainActivity"));
        assertFalse(ExportScope.includes(null));
    }
    @Test public void storagePreflightUsesHalfGigabyteThreshold() {
        assertEquals(512L * 1024L * 1024L, CreatorSettings.minimumFreeBytes());
        assertTrue(CreatorSettings.storageWarningRequired(0));
        assertTrue(CreatorSettings.storageWarningRequired(CreatorSettings.minimumFreeBytes() - 1));
        assertFalse(CreatorSettings.storageWarningRequired(CreatorSettings.minimumFreeBytes()));
        assertFalse(CreatorSettings.storageWarningRequired(-1));
    }
}
