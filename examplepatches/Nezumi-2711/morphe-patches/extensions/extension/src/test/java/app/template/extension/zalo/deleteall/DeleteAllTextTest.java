package app.template.extension.zalo.deleteall;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DeleteAllTextTest {
    @Test
    public void labelsPerTabInBothLanguages() {
        assertEquals("Xóa tất cả ảnh/video", DeleteAllText.label(DeleteAllText.Tab.MEDIA, true));
        assertEquals("Delete all photos & videos", DeleteAllText.label(DeleteAllText.Tab.MEDIA, false));
        assertEquals("Xóa tất cả link", DeleteAllText.label(DeleteAllText.Tab.LINK, true));
        assertEquals("Delete all links", DeleteAllText.label(DeleteAllText.Tab.LINK, false));
        assertEquals("Xóa tất cả file", DeleteAllText.label(DeleteAllText.Tab.FILE, true));
        assertEquals("Delete all files", DeleteAllText.label(DeleteAllText.Tab.FILE, false));
        assertEquals("Xóa tất cả tin nhắn thoại", DeleteAllText.label(DeleteAllText.Tab.VOICE, true));
        assertEquals("Delete all voice messages", DeleteAllText.label(DeleteAllText.Tab.VOICE, false));
    }

    @Test
    public void tabFromTheMediaTypeName() {
        assertEquals(DeleteAllText.Tab.MEDIA, DeleteAllText.Tab.ofType("MEDIA_STORE_TYPE_MEDIA"));
        assertEquals(DeleteAllText.Tab.LINK, DeleteAllText.Tab.ofType("MEDIA_STORE_TYPE_LINK"));
        assertEquals(DeleteAllText.Tab.FILE, DeleteAllText.Tab.ofType("MEDIA_STORE_TYPE_FILE"));
        assertEquals(DeleteAllText.Tab.VOICE, DeleteAllText.Tab.ofType("MEDIA_STORE_TYPE_VOICE"));
        assertNull(DeleteAllText.Tab.ofType("MEDIA_STORE_TYPE_COLLECTION"));
        assertNull(DeleteAllText.Tab.ofType(null));
    }

    @Test
    public void confirmationNamesCountFilterScopeAndIrreversibility() {
        String vi = DeleteAllText.confirmMessage(DeleteAllText.Tab.MEDIA, "FILTER_BY_VIDEO", 37, true);
        assertTrue(vi, vi.contains("37"));
        assertTrue(vi, vi.contains("Chỉ video"));
        assertTrue(vi, vi.contains("khỏi cuộc trò chuyện"));
        assertTrue(vi, vi.contains("Không thể hoàn tác"));
        String en = DeleteAllText.confirmMessage(DeleteAllText.Tab.FILE, "NO_FILTER", 5, false);
        assertTrue(en, en.contains("5 files"));
        assertTrue(en, en.contains("Filter: All"));
        assertTrue(en, en.contains("deleted from the chat"));
        assertTrue(en, en.contains("cannot be undone"));
    }

    @Test
    public void filterTexts() {
        assertEquals("Theo người gửi", DeleteAllText.filter("FILTER_BY_SENDER", true));
        assertEquals("Photos only", DeleteAllText.filter("FILTER_BY_PHOTO", false));
        assertEquals("Tất cả", DeleteAllText.filter(null, true));
    }

    @Test
    public void progressAndResultTexts() {
        assertEquals("Đang xóa 12/120", DeleteAllText.progress(12, 120, true));
        assertEquals("Deleting 12/120", DeleteAllText.progress(12, 120, false));
        assertEquals("Đã xóa 50/120 mục", DeleteAllText.stopped(50, 120, true));
        assertEquals("Deleted 50/120 items", DeleteAllText.stopped(50, 120, false));
    }
}
