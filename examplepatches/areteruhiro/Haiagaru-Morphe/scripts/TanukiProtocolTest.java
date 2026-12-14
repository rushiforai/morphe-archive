package app.morphe.extension.chmate;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class TanukiProtocolTest {
    private static final String ID = "1797028049";
    private static final String URL = "https://b.2ch2.net/test/read.cgi/zatsudan/" + ID + "/";
    private static final String FORM = "<form action='/test/bbs.cgi?guid=on' method='post' accept-charset='UTF-8'>"
            + "<input type=hidden name=bbs value=zatsudan><input type=hidden name=key value=" + ID + ">"
            + "<input type=hidden name=session value=fixture><input name=FROM><input name=mail>"
            + "<textarea name=MESSAGE></textarea><input type=submit name=submit value=投稿></form>";

    public static void main(String[] args) throws Exception {
        SiteBoardProtocol.Board board = SiteBoardProtocol.address(URL);
        check(board.thread.equals(ID) && board.replyFormUrl(ID).equals(URL + "1-"), "thread address");
        String mobileLink = "https://b.2ch2.net/test/read.cgi/zatsudan/1797121416/l7i";
        check("1797121416".equals(SiteBoardProtocol.address(mobileLink).thread)
                && "l7".equals(TanukiProtocol.responseSelector(URI.create(mobileLink).getPath())),
                "mobile suffix preserves last-seven selector on the native URL");
        check(TanukiProtocol.responseSelector(URI.create(URL + "i").getPath()).isEmpty()
                && "21-".equals(TanukiProtocol.responseSelector(URI.create(URL + "21-i/").getPath())),
                "mobile and desktop range selectors");
        List<SiteBoardProtocol.Topic> topics = SiteBoardProtocol.topics(board,
                "<a href='" + URL + "i'><i>NEW</i> テスト (3)</a><a href='" + URL + "i'>重複 (4)</a>");
        check(topics.size() == 1 && topics.get(0).count == 3, "unique thread list");
        long now = 1_797_200_000L;
        long recent = TanukiProtocol.creationTime(ID, now);
        long old = TanukiProtocol.creationTime("1781151116", now);
        check(recent == 1_797_028_049L && old == 1_781_151_116L, "both boards use the thread's creation epoch");
        check(TanukiProtocol.creationTime("1999999999", now) == 0
                && TanukiProtocol.creationTime("12345", now) == 0, "future or invalid thread ID");
        check(SiteThreadDates.momentum(20, recent, now) > SiteThreadDates.momentum(100, old, now),
                "newer thread can outrank older thread with more replies");
        String metadata = "<title>スレ名 - 雑談たぬき</title><font>1/1頁 (3件)</font>";
        Charset windows31j = Charset.forName("windows-31j");
        String fragment = row(3, "<a resnum='1'>1</a><br>二行目<script>discard()</script>") + row(1, "最初のレス");
        check(fragment.equals(TanukiProtocol.decodeReplies(fragment.getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8)), "correctly declared UTF-8 reply fragment");
        check(fragment.equals(TanukiProtocol.decodeReplies(fragment.getBytes(windows31j), windows31j)),
                "correctly declared Windows-31J reply fragment");
        reject(() -> TanukiProtocol.decodeReplies(new byte[]{(byte) 0x82}, StandardCharsets.UTF_8),
                "truncated character is not stored as a replacement character");
        SiteBoardProtocol.ThreadPage page = TanukiProtocol.thread(board, ID, metadata + row(1, "古い内容"),
                url -> TanukiProtocol.decodeReplies(fragment.getBytes(windows31j), StandardCharsets.UTF_8));
        String dat = new String(SiteNativeData.dat(board, page, value -> value, value -> value), windows31j);
        check(dat.lines().count() == 3 && dat.contains("あぼーん"), "deleted slot and stable DAT numbering");
        check(dat.contains("最初のレス") && dat.contains("&gt;&gt;1<br>二行目") && !dat.contains("discard()"), "anchor, line break and sanitize");
        reject(() -> TanukiProtocol.thread(board, ID, metadata + row(1, "本文"), url -> row(1, "本文")), "incomplete reply response");
        reject(() -> TanukiProtocol.thread(board, ID, metadata + row(3, "本文"),
                url -> row(2, "本文")), "missing beginning does not overwrite a partial cache");
        String closed = "<div><font><a>2003</a>:2001 Over 2000 Thread ---</font>"
                + "<br>受付終了<hr></div>";
        var longPage = TanukiProtocol.thread(board, ID,
                metadata.replace("1/1頁 (3件)", "2/101頁 (2003件)") + row(1, "先頭"),
                url -> row(2002, "最終投稿") + closed);
        check(longPage.entries.size() == 2003 && longPage.entries.get(2002).body.contains("受付終了"),
                "keep the final closed-thread notice and its native response number");
        SitePostProtocol.Plan plan = SitePostProtocol.reply(board, ID, FORM, "投稿者", "sage", ">>1\n返信", "");
        check(plan.fields.get("MESSAGE").equals(">>1\n返信") && plan.fields.get("session").equals("fixture")
                && plan.url.equals("https://b.2ch2.net/test/bbs.cgi?guid=on"), "reply form fields");
        reject(() -> SitePostProtocol.reply(board, ID, FORM.replace("/test/bbs.cgi", "https://example.invalid/test/bbs.cgi"),
                "", "", "返信", ""), "foreign POST refused");
        reject(() -> SitePostProtocol.reply(board, ID, FORM.replace("value=" + ID, "value=1797020000"),
                "", "", "返信", ""), "different thread refused");
        reject(() -> SitePostProtocol.reply(board, ID, FORM.replace("name=session", "name=missing"),
                "", "", "返信", ""), "missing session refused");
        check(SitePostProtocol.success(board, ID, 200, null, "success:4") &&
                !SitePostProtocol.success(board, ID, 403, null, "success:4") &&
                !SitePostProtocol.success(board, ID, 200, null, "<html>確認</html>"), "strict success");
        check(!TanukiProtocol.requestPath(URI.create("https://b.2ch2.net/test/bbs.cgi?other=1"), true), "unknown POST query refused");
        String noharaId = "1781151116";
        String noharaUrl = "https://v.2ch2.net/test/read.cgi/nohara/" + noharaId + "/";
        SiteBoardProtocol.Board nohara = SiteBoardProtocol.address(noharaUrl + "i");
        check(nohara.thread.equals(noharaId) && nohara.threadUrl(noharaId).equals(noharaUrl)
                && nohara.indexUrl().equals("https://v.2ch2.net/nohara/i/")
                && !SiteBoardProtocol.matchesRegisteredBoard(board, nohara, null), "nohara board and thread routing");
        check(SiteBoardProtocol.topics(nohara, "<a href='" + noharaUrl + "i'>テスト (3)</a>"
                + "<a href='" + URL + "i'>別の板 (3)</a>").size() == 1, "nohara list stays on its host");
        reject(() -> SiteBoardProtocol.address(noharaUrl.replace("v.2ch2.net", "b.2ch2.net")), "wrong board host refused");
        SiteBoardProtocol.ThreadPage noharaPage = TanukiProtocol.thread(nohara, noharaId,
                metadata + row(1, "本文").replace(URL, noharaUrl), url -> {
                    check(url.startsWith("https://v.2ch2.net/test/ajax/get_res.v3.cgi/nohara/" + noharaId + "/"),
                            "nohara AJAX endpoint");
                    return row(3, "<a resnum='1'>1</a><br>返信").replace(URL, noharaUrl);
                });
        check(noharaPage.entries.size() == 3 && noharaPage.entries.get(2).body.contains("&gt;&gt;1<br>返信"),
                "nohara DAT records retain response numbers and anchors");
        String noharaForm = FORM.replace("zatsudan", "nohara").replace(ID, noharaId);
        check(SitePostProtocol.reply(nohara, noharaId, noharaForm, "", "", "返信", "").url
                .equals("https://v.2ch2.net/test/bbs.cgi?guid=on"), "reply stays on nohara host");
        reject(() -> SitePostProtocol.reply(nohara, noharaId,
                noharaForm.replace("/test/bbs.cgi", "https://b.2ch2.net/test/bbs.cgi"), "", "", "返信", ""),
                "POST to another Tanuki host refused");
        String splitForm = "<table><form action='/test/bbs.cgi?guid=on' method='post'>"
                + "<tr><td><textarea name=MESSAGE></textarea></td></tr></table>"
                + "<input type=hidden name=bbs value=nohara><input type=hidden name=key value=" + noharaId + ">"
                + "<input type=hidden name=session value=fixture></form>";
        check(SitePostProtocol.reply(nohara, noharaId, splitForm, "", "", "test", "")
                .fields.get("session").equals("fixture"), "use parser-owned controls outside the form subtree");
        SitePostProtocol.Plan mobile = SitePostProtocol.reply(nohara, noharaId,
                "<meta charset='Shift_JIS'>" + splitForm.replace("<form ", "<form id=form1 "),
                "", "", "返信", "");
        check(mobile.charset.equals("UTF-8") && "1".equals(mobile.fields.get("sjis_skip"))
                && "ajax".equals(mobile.fields.get("mode")), "mobile form uses UTF-8 AJAX");
        check(TanukiProtocol.postSucceeded(200, "success") && !TanukiProtocol.postSucceeded(200, "error:success"),
                "only accept an explicit AJAX success marker");
        check(TanukiProtocol.postRejection(200, "<b>エラー：</b>携帯端末情報を取得できませんでした。") != null
                && TanukiProtocol.postRejection(200, "<b>確認してください</b>") == null,
                "a terminal identity rejection remains a failed post and has a specific explanation");
        check(TanukiProtocol.readRejection(403).contains("HTTP 403") && TanukiProtocol.readRejection(503).contains("HTTP 503"),
                "distinguish upstream rejection and unavailability");
        check(SitePostProtocol.reply(nohara, noharaId,
                "<meta http-equiv='Content-Type' content='text/html; charset=Shift_JIS'>" + splitForm,
                "", "", "返信", "").charset.equals("windows-31j"), "use the site's declared form encoding");
        reject(() -> SitePostProtocol.reply(nohara, noharaId,
                splitForm.replace("<input type=hidden name=session value=fixture></form>",
                        "</form><form><input type=hidden name=session value=other></form>"),
                "", "", "test", ""), "session from another form refused");
        check(!TanukiProtocol.requestPath(URI.create("https://v.2ch2.net/test/ajax/get_res.v3.cgi/zatsudan/"
                + ID + "/?pre=0&now=20"), false), "wrong board reply endpoint refused");
        System.out.println("PASS Tanuki native DAT, form validation and outcome");
    }

    private static String row(int number, String body) {
        return "<div><font><a href='" + URL + number + "'>" + number
                + "</a>:名無し 12/13 19:20 ID:test</font><br>" + body + "<hr></div>";
    }

    private interface Task { void run() throws IOException; }

    private static void reject(Task task, String label) throws Exception {
        try { task.run(); }
        catch (IOException expected) { return; }
        throw new AssertionError(label);
    }

    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }
}
