package app.zaxor.extension.zalo.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SettingsSearchTest {
    @Test
    public void normalizesVietnameseDiacriticsAndMappedD() {
        assertEquals("an trang thai dang ghi am", SettingsSearch.normalize("Ẩn trạng thái đang ghi âm"));
        assertEquals("doi ten muc cai dat", SettingsSearch.normalize("Đổi tên mục cài đặt"));
        assertEquals("khien che tin nhan chong nhin trom",
            SettingsSearch.normalize("  Khiên   che  tin   nhắn chống nhìn trộm  "));
        assertEquals("", SettingsSearch.normalize(null));
        assertEquals("", SettingsSearch.normalize("   "));
    }

    @Test
    public void matchesMultiTokenVietnameseWithoutAccentsAndEnglish() {
        String label = "Khiên che tin nhắn chống nhìn trộm blur shield anti snooping";
        assertTrue(SettingsSearch.matches(label, ""));
        assertTrue(SettingsSearch.matches(label, "khien tin nhan"));
        assertTrue(SettingsSearch.matches(label, "CHONG NHIN TROM"));
        assertTrue(SettingsSearch.matches(label, "blur shield"));
        assertTrue(SettingsSearch.matches(label, "che blur"));
        assertFalse(SettingsSearch.matches(label, "khien sticker"));
        assertFalse(SettingsSearch.matches("", "blur"));
    }

    @Test
    public void matchesVietnameseDStrokeEquivalently() {
        assertTrue(SettingsSearch.matches("Đánh dấu đã xem", "danh dau da xem"));
        assertTrue(SettingsSearch.matches("Ẩn trạng thái đã nhận", "an da nhan"));
        assertTrue(SettingsSearch.matches("Chạm 2 lần để gửi nhãn dán", "cham 2 lan de gui nhan dan"));
    }
}
