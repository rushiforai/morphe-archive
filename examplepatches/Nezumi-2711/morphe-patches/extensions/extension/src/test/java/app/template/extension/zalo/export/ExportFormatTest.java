package app.template.extension.zalo.export;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.TimeZone;

public class ExportFormatTest {
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");
    private static final TimeZone HCM = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");
    /** 2026-12-10 03:04:05 UTC. */
    private static final long TIME = 1_796_871_845_000L;

    private static ExportFormat.Entry entry(int type, String text) {
        ExportFormat.Entry entry = new ExportFormat.Entry();
        entry.type = type;
        entry.text = text;
        entry.timeMillis = TIME;
        entry.senderUid = "123";
        entry.senderName = "An";
        return entry;
    }

    private static final java.text.SimpleDateFormat TIME_UTC = ExportFormat.format("HH:mm", UTC);

    @Test
    public void otherPersonsMessageIsALeftBubbleWithEscapedText() {
        assertEquals("<div class=\"m\"><div class=\"b\">a &lt;b&gt; &amp; &quot;c&quot; &#39;d&#39;"
                + "<div class=\"t\">03:04</div></div></div>\n",
            ExportFormat.message(entry(0, "a <b> & \"c\" 'd'"), false, true, TIME_UTC));
    }

    @Test
    public void ownMessageIsARightBubbleAndGroupsShowTheSender() {
        ExportFormat.Entry mine = entry(0, "hi");
        mine.mine = true;
        assertTrue(ExportFormat.message(mine, true, true, TIME_UTC).startsWith("<div class=\"m me\"><div class=\"b\">"));
        assertTrue(ExportFormat.message(entry(0, "hi"), true, true, TIME_UTC)
            .startsWith("<div class=\"m\"><div class=\"n\">An</div><div class=\"b\">"));
    }

    @Test
    public void systemNoticeIsACenteredLine() {
        assertEquals("<div class=\"s\">[Thông báo] Cuộc gọi nhóm đã kết thúc · 03:04</div>\n",
            ExportFormat.message(entry(20, "Cuộc gọi nhóm đã kết thúc"), true, true, TIME_UTC));
    }

    @Test
    public void timeUsesTheGivenTimeZone() {
        assertTrue(ExportFormat.message(entry(0, "hi"), false, false, ExportFormat.format("HH:mm", HCM)).contains(">10:04<"));
    }

    @Test
    public void exportedPhotoIsAnImageLinkWithCaption() {
        ExportFormat.Entry photo = entry(ExportFormat.PHOTO, "");
        photo.photo = "media/1.jpg";
        photo.title = "sunset";
        assertTrue(ExportFormat.message(photo, false, true, TIME_UTC).contains(
            "<a href=\"media/1.jpg\"><img src=\"media/1.jpg\" loading=\"lazy\" alt=\"Ảnh\"></a>sunset"));
    }

    @Test
    public void missingPhotoIsAPlaceholder() {
        assertTrue(ExportFormat.message(entry(ExportFormat.PHOTO_GROUP, ""), false, true, TIME_UTC)
            .contains("[Ảnh] (không còn trên máy)"));
        assertTrue(ExportFormat.message(entry(ExportFormat.PHOTO, ""), false, false, TIME_UTC)
            .contains("[Photo] (not on this device)"));
    }

    @Test
    public void urlsBecomeLinksAndStayEscaped() {
        assertEquals("see <a href=\"https://a.com/?x=1&amp;y=2\">https://a.com/?x=1&amp;y=2</a> &lt;ok&gt;",
            ExportFormat.linkify("see https://a.com/?x=1&y=2 <ok>"));
        assertEquals("javascript:alert(1)", ExportFormat.linkify("javascript:alert(1)"));
    }

    @Test
    public void replyQuoteAndRecallAreShown() {
        ExportFormat.Entry reply = entry(0, "ok");
        reply.quote = "gặp\nlúc 5h \"nhé\"";
        reply.recalledKept = true;
        String html = ExportFormat.message(reply, false, true, TIME_UTC);
        assertTrue(html.contains("<div class=\"q\">gặp lúc 5h &#39;nhé&#39;</div><span class=\"r\">[Đã thu hồi]</span> ok"));
    }

    @Test
    public void imageTypeIsReadFromTheFirstBytes() {
        assertEquals("jpg", ExportFormat.imageExtension(new byte[] {(byte) 0xff, (byte) 0xd8, (byte) 0xff, 0}, 4));
        assertEquals("png", ExportFormat.imageExtension(new byte[] {(byte) 0x89, 'P', 'N', 'G'}, 4));
        assertEquals("gif", ExportFormat.imageExtension("GIF89a".getBytes(), 6));
        assertEquals("webp", ExportFormat.imageExtension("RIFF0000WEBPVP8 ".getBytes(), 16));
        assertEquals("heic", ExportFormat.imageExtension("0000ftypheic".getBytes(), 12));
        assertEquals(null, ExportFormat.imageExtension("hello world!".getBytes(), 12));
        assertEquals(null, ExportFormat.imageExtension(new byte[] {(byte) 0xff, (byte) 0xd8}, 2));
    }

    @Test
    public void ownMessagesAreYouOrBan() {
        ExportFormat.Entry mine = entry(0, "a");
        mine.mine = true;
        assertEquals("Bạn", ExportFormat.sender(mine, true));
        assertEquals("You", ExportFormat.sender(mine, false));
    }

    @Test
    public void unknownSenderFallsBackToUid() {
        ExportFormat.Entry unknown = entry(0, "a");
        unknown.senderName = "  ";
        assertEquals("uid:123", ExportFormat.sender(unknown, true));
        unknown.senderUid = null;
        assertEquals("uid:?", ExportFormat.sender(unknown, true));
    }

    @Test
    public void mediaBecomesPlaceholders() {
        assertEquals("[Ảnh]", ExportFormat.body(entry(ExportFormat.PHOTO, "Hình ảnh"), true));
        assertEquals("[Photo] sunset", withTitle(entry(ExportFormat.PHOTO, ""), "sunset", false));
        assertEquals("[Sticker]", ExportFormat.body(entry(ExportFormat.STICKER, "x"), true));
        assertEquals("[Tin nhắn thoại]", ExportFormat.body(entry(ExportFormat.VOICE, ""), true));
        assertEquals("[Video]", ExportFormat.body(entry(ExportFormat.VIDEO, ""), false));
        assertEquals("[GIF]", ExportFormat.body(entry(ExportFormat.GIF, ""), true));
        assertEquals("[Location]", ExportFormat.body(entry(ExportFormat.LOCATION, ""), false));
    }

    private static String withTitle(ExportFormat.Entry entry, String title, boolean vi) {
        entry.title = title;
        return ExportFormat.body(entry, vi);
    }

    @Test
    public void fileShowsItsName() {
        ExportFormat.Entry file = entry(ExportFormat.FILE, "File report.pdf");
        file.title = "report.pdf";
        assertEquals("[File: report.pdf]", ExportFormat.body(file, true));
        file.folder = true;
        assertEquals("[Thư mục: report.pdf]", ExportFormat.body(file, true));
        assertEquals("[Folder: report.pdf]", ExportFormat.body(file, false));
    }

    @Test
    public void linkShowsUrlAndTitle() {
        ExportFormat.Entry link = entry(ExportFormat.RECOMMENDED, "https://example.com/a");
        link.action = "recommened.link";
        assertEquals("https://example.com/a", ExportFormat.body(link, true));
        link.title = "Example";
        assertEquals("Example (https://example.com/a)", ExportFormat.body(link, true));
        link.href = "https://example.com/b";
        assertEquals("Example (https://example.com/b)", ExportFormat.body(link, true));
    }

    @Test
    public void recommendedActionsAreToldApart() {
        ExportFormat.Entry card = entry(ExportFormat.RECOMMENDED, "");
        card.action = "recommened.user";
        card.title = "Bình";
        assertEquals("[Danh thiếp] Bình", ExportFormat.body(card, true));
        card.action = "recommened.misscall";
        assertEquals("[Missed call]", ExportFormat.body(card, false));
        card.action = "recommened.calltime";
        assertEquals("[Cuộc gọi]", ExportFormat.body(card, true));
        card.action = "recommened.other";
        card.title = "";
        assertEquals("[Tin nhắn loại 12]", ExportFormat.body(card, true));
    }

    @Test
    public void recalledMessages() {
        assertEquals("[Đã thu hồi]", ExportFormat.body(entry(ExportFormat.RECALLED, "x"), true));
    }

    @Test
    public void unknownTypeKeepsItsNumberAndText() {
        assertEquals("[Tin nhắn loại 99]", ExportFormat.body(entry(99, ""), true));
        assertEquals("[Message type 99] hello", ExportFormat.body(entry(99, "hello"), false));
    }

    @Test
    public void headerListsNameTypeTimeCountAndNote() {
        String vi = ExportFormat.header("Nhóm <A>", true, TIME, 42, 7, 3, true, UTC);
        assertTrue(vi.startsWith("<!DOCTYPE html>\n<html lang=\"vi\"><head><meta charset=\"utf-8\">"));
        assertTrue(vi.contains("<title>Nhóm &lt;A&gt;</title>"));
        assertTrue(vi.contains("<p>Cuộc trò chuyện: Nhóm &lt;A&gt;</p>"));
        assertTrue(vi.contains("<p>Loại: Nhóm</p>"));
        assertTrue(vi.contains("<p>Thời gian xuất: 2026-12-10 03:04 (UTC)</p>"));
        assertTrue(vi.contains("<p>Số tin nhắn: 42</p>"));
        assertTrue(vi.contains("<p>Ảnh đã kèm: 7 · Ảnh không còn trên máy: 3</p>"));
        assertTrue(vi.contains("Chỉ gồm tin nhắn đã đồng bộ trên thiết bị này"));
        assertTrue(vi.endsWith("<main>\n"));
        String en = ExportFormat.header("An", false, TIME, -1, 0, 0, false, UTC);
        assertTrue(en.contains("<p>Type: 1-1</p>"));
        assertTrue(en.contains("<p>Messages: ?</p>"));
        assertTrue(en.contains("Only messages synced to this device are included"));
    }

    @Test
    public void fileNameHasChatNameAndLocalTimestamp() {
        assertEquals("Zalo_An_20261210-0304.zip", ExportFormat.fileName("An", TIME, UTC));
        assertEquals("Zalo_An_20261210-1004.zip", ExportFormat.fileName("An", TIME, HCM));
    }

    @Test
    public void sanitizeRemovesPathAndReservedCharacters() {
        assertEquals("a_b_c", ExportFormat.sanitize("a/b\\c"));
        assertEquals("Nhóm_học_tập", ExportFormat.sanitize("  Nhóm   học tập "));
        assertEquals("chat", ExportFormat.sanitize("???"));
        assertEquals("chat", ExportFormat.sanitize(null));
        assertEquals("chat", ExportFormat.sanitize("..."));
        assertFalse(ExportFormat.sanitize("a:b*c?d\"e<f>g|h\ni").matches(".*[:*?\"<>|\n].*"));
    }

    @Test
    public void sanitizeLimitsLengthWithoutSplittingEmoji() {
        StringBuilder name = new StringBuilder();
        for (int index = 0; index < 100; index++) name.append("😀");
        String result = ExportFormat.sanitize(name.toString());
        assertEquals(60, result.codePointCount(0, result.length()));
        assertTrue(Character.isHighSurrogate(result.charAt(0)) && Character.isLowSurrogate(result.charAt(1)));
    }
}
