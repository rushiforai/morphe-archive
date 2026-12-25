package app.zaxor.extension.zalo.chat;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class MediaReviewTest {
    @Test public void detectsLocalNamesOnly() {
        for (String name : Arrays.asList("CCCD_123.jpg", "Căn cước.png", "Sao_kê.jpg", "Hộ chiếu.jpeg",
                "ScreenShot-2026.png", "Ảnh chụp màn hình.jpg", "Bank Statement 1.jpg", "CMND.jpg")) {
            assertTrue(name, ConfirmSendGuard.needsReview(name));
        }
        assertFalse(ConfirmSendGuard.needsReview("/passport/trip.jpg?token=cccd"));
        assertFalse(ConfirmSendGuard.needsReview("passportable.jpg"));
        assertFalse(ConfirmSendGuard.needsReview(null));
        assertEquals("pic.jpg", ConfirmSendGuard.extractSafeDisplayName("content://media/pic.jpg?token=/secret#ABC"));
    }

    @Test public void warnsForLaterItemWithoutEchoingNames() {
        String result = ConfirmSendGuard.reviewMedia(Arrays.asList("trip.jpg", "CCCD_123.jpg"), "trip.jpg", true);
        assertTrue(result.contains("Kiểm tra ảnh trước khi gửi"));
        assertFalse(result.contains("123"));
        assertTrue(ConfirmSendGuard.reviewMedia(Collections.nCopies(101, "a"), "a", false).contains("100"));
        assertEquals("Photo / Video: trip.jpg", ConfirmSendGuard.reviewMedia(Collections.singletonList("trip.jpg"), "trip.jpg", false));
    }

    @Test public void rejectsUnresolvedAndChangedRecipients() {
        assertTrue(ConfirmSendGuard.sameRecipient("a", "a", "b", "b"));
        assertFalse(ConfirmSendGuard.sameRecipient("a", "c", "b", "b"));
        assertFalse(ConfirmSendGuard.sameRecipient("a", "a", "b", "c"));
        assertFalse(ConfirmSendGuard.sameRecipient(null, null, "b", "b"));
        assertFalse(ConfirmSendGuard.sameRecipient("a", "a", "", ""));
    }

    @Test public void editedDurationIsConfinedToOneSynchronousDispatch() {
        java.util.List<Integer> board = Arrays.asList(7, 11, 13);
        assertEquals(5000, ConfirmSendGuard.editedDuration(5000));
        assertSame(board, ConfirmSendGuard.editedWaveform(board));
        assertTrue(ConfirmSendGuard.withEditedDuration(1350, () -> {
            assertEquals(1350, ConfirmSendGuard.editedDuration(5000));
            assertTrue(ConfirmSendGuard.editedWaveform(board).isEmpty());
            assertFalse(ConfirmSendGuard.withEditedDuration(1500, () -> true));
            return true;
        }));
        assertSame(board, ConfirmSendGuard.editedWaveform(board));
        assertEquals(5000, ConfirmSendGuard.editedDuration(5000));
        assertEquals(3, board.size());
    }

    @Test public void invalidOrFailedClipCannotChangeNextNote() {
        assertFalse(ConfirmSendGuard.withEditedDuration(99, () -> { throw new AssertionError(); }));
        assertFalse(ConfirmSendGuard.withEditedDuration(91001, () -> { throw new AssertionError(); }));
        assertFalse(ConfirmSendGuard.withEditedDuration(100, () -> false));
        try {
            ConfirmSendGuard.withEditedDuration(2200, () -> { throw new IllegalStateException(); });
            fail();
        } catch (IllegalStateException expected) { /* dispatch failed */ }
        assertEquals(4300, ConfirmSendGuard.editedDuration(4300));
        assertNull(ConfirmSendGuard.editedWaveform(null));
    }
}
