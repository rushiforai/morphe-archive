package io.github.liongalahad.nuviotv.extension.subtitles.localstoragesubtitles

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LocalSubtitlePickerTest {
    @Test fun `document providers exclude TV stubs and photo-only results`() {
        assertFalse(LocalSubtitlePickerActivity.isDocumentPicker(
            "com.android.tv.frameworkpackagestubs", "com.android.tv.frameworkpackagestubs.Stubs\$DocumentsStub"
        ))
        assertFalse(LocalSubtitlePickerActivity.isDocumentPicker(
            "com.google.android.providers.media.module", "com.android.providers.media.photopicker.PhotoPickerGetContentActivity"
        ))
        assertTrue(LocalSubtitlePickerActivity.isDocumentPicker(
            "com.google.android.documentsui", "com.android.documentsui.picker.PickActivity"
        ))
        assertTrue(LocalSubtitlePickerActivity.isDocumentPicker(
            "me.zhanghai.android.files", "me.zhanghai.android.files.filelist.FileListActivity"
        ))
    }

    @Test fun `caption control follows the setting and engine when native tracks are empty`() {
        LocalSubtitleRuntime.initialize(ApplicationProvider.getApplicationContext())
        LocalSubtitleRuntime.setMpvActive(false)
        try {
            assertTrue(LocalSubtitleRuntime.shouldShowSubtitleControl(false))
            assertFalse(LocalSubtitleRuntime.toggleFeatureEnabled())
            assertFalse(LocalSubtitleRuntime.shouldShowSubtitleControl(false))
            assertTrue(LocalSubtitleRuntime.shouldShowSubtitleControl(true))

            assertTrue(LocalSubtitleRuntime.toggleFeatureEnabled())
            LocalSubtitleRuntime.setMpvActive(true)
            assertFalse(LocalSubtitleRuntime.shouldShowSubtitleControl(false))
            assertTrue(LocalSubtitleRuntime.shouldShowSubtitleControl(true))
        } finally {
            if (!LocalSubtitleRuntime.isFeatureEnabled()) LocalSubtitleRuntime.toggleFeatureEnabled()
            LocalSubtitleRuntime.setMpvActive(false)
        }
    }
}
