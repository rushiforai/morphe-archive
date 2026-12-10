package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class ChatEntityExtractorTest {

    @Test
    public void extractsBankAccountsPhonesLinksAndTrackingCodesAccurately() {
        List<ChatEntityExtractor.MessageSnippet> msgs = Arrays.asList(
            new ChatEntityExtractor.MessageSnippet("Anh Nam", 1000L,
                "Chuyển khoản giúp mình Techcombank 1903 4567 8901 23 nhé, SĐT +84 912.345.678"),
            new ChatEntityExtractor.MessageSnippet("Shop", 2000L,
                "Mã vận đơn SPXVN048291047281 và GHTK S1928374.MB1.A2, xem đơn tại https://spx.vn/track/1234567890."),
            new ChatEntityExtractor.MessageSnippet("Lừa đảo", 3000L,
                "Cập nhật VNeID tại https://vneid-capnhat.xyz/VNeID.apk ngay!"),
            new ChatEntityExtractor.MessageSnippet("Kế toán", 4000L,
                "Ngày 20260410 thanh toán STK Vietcombank 0011004298765, gọi 1900 1234 nếu cần hỗ trợ"),
            new ChatEntityExtractor.MessageSnippet("Shipper", 5000L,
                "Đơn GHN mã vận đơn GYN8A4BC đang giao, gọi 0987-654-321")
        );

        List<ChatEntityExtractor.Entity> all = ChatEntityExtractor.extractEntities(msgs);

        List<ChatEntityExtractor.Entity> banks = ChatEntityExtractor.filterEntities(all, ChatEntityExtractor.TYPE_BANK, "");
        assertEquals(2, banks.size());
        assertEquals("0011004298765", banks.get(0).value);
        assertEquals("Vietcombank", banks.get(0).label);
        assertEquals("19034567890123", banks.get(1).value);
        assertEquals("Techcombank", banks.get(1).label);

        List<ChatEntityExtractor.Entity> phones = ChatEntityExtractor.filterEntities(all, ChatEntityExtractor.TYPE_PHONE, "");
        assertEquals(3, phones.size());
        assertEquals("0987654321", phones.get(0).value);
        assertEquals("19001234", phones.get(1).value);
        assertEquals("0912345678", phones.get(2).value);

        List<ChatEntityExtractor.Entity> links = ChatEntityExtractor.filterEntities(all, ChatEntityExtractor.TYPE_LINK, "");
        assertEquals(2, links.size());
        assertEquals("https://vneid-capnhat.xyz/VNeID.apk", links.get(0).value);
        assertTrue("Phishing link must be flagged", links.get(0).suspiciousLink);
        assertEquals("https://spx.vn/track/1234567890", links.get(1).value);
        assertFalse("Official SPX link must not be flagged", links.get(1).suspiciousLink);

        List<ChatEntityExtractor.Entity> tracks = ChatEntityExtractor.filterEntities(all, ChatEntityExtractor.TYPE_TRACKING, "");
        assertEquals(3, tracks.size());
        assertEquals("GYN8A4BC", tracks.get(0).value);
        assertEquals("GHN", tracks.get(0).label);
        assertEquals("SPXVN048291047281", tracks.get(1).value);
        assertEquals("SPX Express", tracks.get(1).label);
        assertEquals("S1928374.MB1.A2", tracks.get(2).value);
        assertEquals("GHTK", tracks.get(2).label);
    }

    @Test
    public void deduplicatesNewestFirstAndSupportsDiacriticInsensitiveSearch() {
        List<ChatEntityExtractor.MessageSnippet> msgs = Arrays.asList(
            new ChatEntityExtractor.MessageSnippet("Cũ", 100L, "STK MBBank 999988887777"),
            new ChatEntityExtractor.MessageSnippet("Mới", 500L, "Gửi lại STK MBBank 9999 8888 7777")
        );
        List<ChatEntityExtractor.Entity> res = ChatEntityExtractor.extractEntities(msgs);
        assertEquals(1, res.size());
        assertEquals("Mới", res.get(0).sender);
        assertEquals("999988887777", res.get(0).value);

        List<ChatEntityExtractor.Entity> matched = ChatEntityExtractor.filterEntities(res, ChatEntityExtractor.TYPE_ALL, "moi");
        assertEquals(1, matched.size());
    }

    @Test
    public void ignoresPlainNumbersWithoutBankContext() {
        List<ChatEntityExtractor.Entity> res = ChatEntityExtractor.extractFromSingleText(
            "Tổng đơn hàng 123456789 đồng giao ngày 20261210");
        assertTrue("Plain order totals without bank context should not produce STK entries", res.isEmpty());
    }
}
