package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ChatHeadActionTest {
    @Test
    public void redirectsLivePhotoAndVideoCameraOnAndroid11Plus() {
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            30, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 1, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 2, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 3, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 7, ChatHeadAction.DEFAULT_EDITOR_MODES));
    }

    @Test
    public void keepsGalleryPhotoAndVideoEditorInsideMiniChat() {
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 4, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 5, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 9, new int[] { 4, 5, 9 }));
    }

    @Test
    public void ignoresPreAndroid11AndNonCameraViews() {
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            29, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, "com.zing.zalo.ui.chat.ChatView", 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, null, 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
    }

    @Test
    public void handlesNullEditorModesDefensively() {
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 0, null));
    }
}
