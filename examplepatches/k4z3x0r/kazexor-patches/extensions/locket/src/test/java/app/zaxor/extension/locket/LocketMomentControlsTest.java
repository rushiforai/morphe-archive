/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import org.junit.Before;
import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.*;
import static app.zaxor.extension.locket.LocketPatchFeature.*;

public class LocketMomentControlsTest {
    @Before public void reset() { LocketSettings.resetAllForTests(); }

    @Test public void malformedInputsLeaveNoFailureOrTimeOverride() {
        assertNull(LocketSettings.parseTimeShift("-2147483648"));
        assertEquals(Integer.valueOf(-525600), LocketSettings.parseTimeShift("-525600"));
        assertFalse(LocketSettings.firstFailureReport(null));
        assertFalse(LocketSettings.firstFailureReport("a|b"));
        assertFalse(LocketSettings.firstFailureReport(" "));
        assertTrue(LocketSettings.firstFailureReport("a"));
        assertFalse(LocketSettings.firstFailureReport("a"));
    }

    @Test public void squareImportRespectsDurationRotationAndResolution() {
        assertTrue(LocketGalleryVideo.compatibleSquare(720,720,0,60000000,1080));
        assertFalse(LocketGalleryVideo.compatibleSquare(720,721,0,1,1080));
        assertFalse(LocketGalleryVideo.compatibleSquare(720,720,90,1,1080));
        assertFalse(LocketGalleryVideo.compatibleSquare(720,720,0,60000001,1080));
        assertFalse(LocketGalleryVideo.compatibleSquare(1440,1440,0,1,1080));
    }

    @Test public void searchCombinesTextMediaAndBookmark() {
        assertTrue(LocketMoments.matches("Minh 27/12", " MINH ", 3, false, true));
        assertFalse(LocketMoments.matches("Minh", "", 3, true, false));
        assertTrue(LocketMoments.matches("Minh 27/12", "27/12", 2, true, false));
        assertFalse(LocketMoments.matches("Minh", "", 1, true, true));
    }

    @Test public void filterFailsClosedForUnresolvedOwnersAndObeysPause() {
        LocketSettings.setEnabled(WIDGET_FRIENDS, true);
        assertTrue(LocketWidgetTap.allowed("one"));
        LocketSettings.markApplied(WIDGET_FRIENDS.id);
        assertFalse(LocketWidgetTap.allowed("one"));
        LocketWidgetTap.owner("one", "friend");
        LocketSettings.setString("lk_widget_friend_friend", "1");
        assertTrue(LocketWidgetTap.allowed("one"));
        assertFalse(LocketWidgetTap.allowed("two"));
        LocketSettings.markApplied(WIDGET_PRIVACY.id);
        LocketSettings.setEnabled(WIDGET_PRIVACY, true);
        assertFalse(LocketWidgetTap.allowed("one"));
        LocketSettings.setMasterPaused(true);
        assertTrue(LocketWidgetTap.allowed("two"));
    }

    static final class Photo {
        String id = "photo", owner = "friend", video, name = "Minh";
        long time = 1;
        boolean own;
        Object group;
    }
    static final class Callback {
        int calls;
        public Object react(Object emoji, Object intensity, Object expanded) {
            assertEquals("❤️", emoji); assertEquals(0.0d, intensity); assertEquals(false, expanded);
            calls++; return null;
        }
    }
    @Test public void heartOnlyTargetsCurrentAuthorizedNonGroupPhoto() {
        Photo photo = new Photo();
        Callback callback = new Callback();
        java.util.List<Photo> list = Collections.singletonList(photo);
        LocketMoments.history(list, "account", "id,owner,video,time,name,own,group");
        LocketMoments.reaction(callback, true, false, photo, null, "react,send");
        LocketSettings.markApplied(FEED_LIKE.id);
        assertFalse(LocketMoments.heart("photo", false));
        LocketSettings.setEnabled(FEED_LIKE, true);
        assertFalse(LocketMoments.heart("stale", false));
        assertTrue(LocketMoments.heart("photo", false));
        LocketMoments.reaction(callback, true, true, photo, null, "react,send");
        assertFalse(LocketMoments.heart("photo", false));
        LocketMoments.reaction(callback, true, false, photo, null, "react,send");
        photo.own = true;
        assertFalse(LocketMoments.heart("photo", false));
        photo.own = false; photo.group = new Object();
        assertFalse(LocketMoments.heart("photo", false));
        LocketMoments.history(Collections.emptyList(), null, "");
        assertFalse(LocketMoments.heart("photo", false));
        assertEquals(1, callback.calls);
    }
}
