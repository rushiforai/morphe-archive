package dev.utaa.linimal.extension.features.theme;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class AmoledThemeHooksTest {
    private static final String CHAT = "jp.naver.line.android.activity.chathistory.ChatHistoryActivity";
    private static final String PICKER = "com.linecorp.line.media.picker.MediaPickerActivity";
    private static final String CAMERA = "com.linecorp.line.camera.LineMixCamera";

    @Test
    public void skipsCameraAndPickerWithoutDisablingChat() {
        assertFalse(AmoledThemeHooks.shouldApplyToActivity(PICKER));
        assertFalse(AmoledThemeHooks.shouldApplyToActivity(CAMERA));
        assertTrue(AmoledThemeHooks.shouldApplyToActivity(CHAT));
    }

    @Test
    public void skipsMissingActivityNames() {
        assertFalse(AmoledThemeHooks.shouldApplyToActivity(null));
        assertFalse(AmoledThemeHooks.shouldApplyToActivity(""));
    }

    @Test
    public void keepsOrdinaryScreensIncludingUnrelatedPickers() {
        assertTrue(AmoledThemeHooks.shouldApplyToActivity(
                "jp.naver.line.android.activity.main.MainActivity"));
        assertTrue(AmoledThemeHooks.shouldApplyToActivity(
                "dev.utaa.linimal.extension.settings.LinimalSettingsActivity"));
        assertTrue(AmoledThemeHooks.shouldApplyToActivity(
                "com.linecorp.line.profile.picker.UserProfileMediaPickerActivity"));
    }
}
