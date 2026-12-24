package app.template.extension.zalo.call;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CallConfirmSheetTest {
    @Test
    public void subtitles() {
        assertEquals("Cuộc gọi thoại", CallConfirmSheet.subtitle(true, false, false, 0));
        assertEquals("Cuộc gọi video", CallConfirmSheet.subtitle(true, false, true, 0));
        assertEquals("Voice call", CallConfirmSheet.subtitle(false, false, false, 0));
        assertEquals("Video call", CallConfirmSheet.subtitle(false, false, true, 0));
        assertEquals("Cuộc gọi nhóm · 5 thành viên", CallConfirmSheet.subtitle(true, true, false, 5));
        assertEquals("Group call · 12 members", CallConfirmSheet.subtitle(false, true, true, 12));
        assertEquals("Cuộc gọi nhóm", CallConfirmSheet.subtitle(true, true, false, 0));
        assertEquals("Group call", CallConfirmSheet.subtitle(false, true, false, -1));
    }

    @Test
    public void captionAndHint() {
        assertEquals("XÁC NHẬN CUỘC GỌI", CallConfirmSheet.caption(true));
        assertEquals("CONFIRM CALL", CallConfirmSheet.caption(false));
        assertEquals("Người nhận sẽ thấy cuộc gọi dù bạn tắt ngay", CallConfirmSheet.hint(true));
        assertEquals("They will see the call even if you hang up right away", CallConfirmSheet.hint(false));
    }

    @Test
    public void alphaAndIcons() {
        assertEquals(0xFF123456, CallConfirmSheet.withAlphaPercent(0x00123456, 100));
        assertEquals(0x00123456, CallConfirmSheet.withAlphaPercent(0xFF123456, 0));
        assertEquals(0x14123456, CallConfirmSheet.withAlphaPercent(0xFF123456, 8));
        assertEquals(0xFF123456, CallConfirmSheet.withAlphaPercent(0x00123456, 500));
        assertEquals("group", CallConfirmSheet.kindIconName(true, true));
        assertEquals("video", CallConfirmSheet.kindIconName(false, true));
        assertEquals("call", CallConfirmSheet.kindIconName(false, false));
    }

    @Test
    public void names() {
        assertEquals("Lợi", CallConfirmSheet.displayName(true, " Lợi "));
        assertEquals("Cuộc gọi", CallConfirmSheet.displayName(true, ""));
        assertEquals("Call", CallConfirmSheet.displayName(false, null));
        assertEquals("Call", CallConfirmSheet.displayName(false, "   "));
    }
}
