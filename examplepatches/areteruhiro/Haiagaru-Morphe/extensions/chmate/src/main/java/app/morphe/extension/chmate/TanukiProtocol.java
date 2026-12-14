package app.morphe.extension.chmate;

import java.io.IOException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.FormElement;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.select.Elements;

/** Converts Tanuki's mobile HTML into records for the existing ChMate reader and composer. */
final class TanukiProtocol {
    static final String KIND = "tanuki";
    static final String HOST = "b.2ch2.net";
    static final String BOARD = "zatsudan";
    private static final String NOHARA_HOST = "v.2ch2.net";
    private static final String NOHARA_BOARD = "nohara";
    static final String NOHARA_HOME = "https://" + NOHARA_HOST + "/" + NOHARA_BOARD + "/";
    static final String HOME = "https://" + HOST + "/" + BOARD + "/";
    private static final int MAX_REPLIES = 2500;
    private static final Pattern THREAD = Pattern.compile("/test/read\\.cgi/(zatsudan|nohara)/([1-9][0-9]{9})(?:/([0-9ln-]*)i?/?)?");
    private static final Pattern INDEX_ITEM = Pattern.compile("([1-9][0-9]{9})/i/?");
    private static final Pattern COUNT = Pattern.compile("^(.*?)\\s*[（(]([0-9]{1,6})[）)]$");
    private static final Pattern PAGER = Pattern.compile("[0-9]+\\s*/\\s*[0-9]+頁\\s*[（(]([0-9]{1,4})件[）)]");
    private static final Pattern HEADER = Pattern.compile(
            "^([0-9]{1,4})\\s*[:：]\\s*(.*?)\\s*((?:[0-9]{2,4}/)?[0-9]{1,2}/[0-9]{1,2}\\s+[0-9]{1,2}:[0-9]{2}(?::[0-9]{2})?)(.*)$");
    private static final Pattern CLOSED_HEADER = Pattern.compile(
            "^([1-9][0-9]{0,3})\\s*[:：]\\s*[0-9]{1,4} Over [0-9]{1,4} Thread(?: ---)?$");
    private static final Pattern POST_SUCCESS = Pattern.compile("success(?::[1-9][0-9]{0,5})?");
    private static final Pattern DECLARED_CHARSET = Pattern.compile("(?i)charset\\s*=\\s*([A-Z0-9_-]+)");
    private static final ZoneId JST = ZoneId.of("Asia/Tokyo");

    static String boardForHost(String host) {
        if (HOST.equalsIgnoreCase(host)) return BOARD;
        if (NOHARA_HOST.equalsIgnoreCase(host)) return NOHARA_BOARD;
        return null;
    }

    static String boardName(SiteBoardProtocol.Board board) {
        return NOHARA_BOARD.equals(board.path) ? "たぬき（nohara）" : "雑談たぬき";
    }

    static String threadUrl(SiteBoardProtocol.Board board, String id) {
        return "https://" + board.host + "/test/read.cgi/" + board.path + "/" + id + "/";
    }

    static String threadId(String path, String board) {
        Matcher match = THREAD.matcher(path);
        return match.matches() && board.equals(match.group(1)) ? match.group(2) : null;
    }

    static String responseSelector(String path) {
        Matcher match = THREAD.matcher(path);
        if (!match.matches() || match.group(3) == null) return "";
        return match.group(3);
    }

    /** Both supported boards use the creation time in Unix seconds as the thread key. */
    static long creationTime(String id, long now) {
        if (id == null || !id.matches("[1-9][0-9]{9}")) return 0;
        long seconds = Long.parseLong(id);
        return seconds <= now + 300 ? seconds : 0;
    }

    static List<SiteBoardProtocol.Topic> topics(SiteBoardProtocol.Board board, String html) throws IOException {
        Document document = Jsoup.parse(html, board.indexUrl());
        LinkedHashMap<String, SiteBoardProtocol.Topic> topics = new LinkedHashMap<>();
        for (Element anchor : document.select("a[href]")) {
            URI target;
            try { target = URI.create(anchor.absUrl("href")); }
            catch (IllegalArgumentException invalid) { continue; }
            if (!allowedOrigin(target) || !board.host.equalsIgnoreCase(target.getHost())) continue;
            String id = threadId(target.getPath(), board.path);
            if (id == null) {
                Matcher item = INDEX_ITEM.matcher(target.getPath().replaceFirst("^/" + board.path + "/(?:i/)?", ""));
                if (!item.matches()) continue;
                id = item.group(1);
            }
            Element label = anchor.clone();
            label.select("i").remove();
            Matcher match = COUNT.matcher(label.text());
            if (!match.matches() || match.group(1).trim().isEmpty()) continue;
            int count = Integer.parseInt(match.group(2));
            if (count > 0) topics.putIfAbsent(id, new SiteBoardProtocol.Topic(id, match.group(1).trim(), count));
        }
        if (topics.isEmpty()) throw new IOException("たぬき板のスレ一覧を確認できません");
        return new ArrayList<>(topics.values());
    }

    interface Fetch { String get(String url) throws IOException; }

    static String decodeReplies(byte[] bytes, Charset declared) throws IOException {
        if (!StandardCharsets.UTF_8.equals(declared)) return new String(bytes, declared);
        ByteBuffer input = ByteBuffer.wrap(bytes);
        try {
            return declared.newDecoder().decode(input).toString();
        } catch (CharacterCodingException invalidUtf8) {
            // The reply fragment on b.2ch2.net can declare UTF-8 while sending Windows-31J.
            input.rewind();
            try {
                return Charset.forName("windows-31j").newDecoder().decode(input).toString();
            } catch (CharacterCodingException invalidWindows31j) {
                throw new IOException("たぬき板の追加レスの文字コードを確認できません", invalidWindows31j);
            }
        }
    }

    static SiteBoardProtocol.ThreadPage thread(SiteBoardProtocol.Board board, String id, String html, Fetch fetch)
            throws IOException {
        Document initial = Jsoup.parse(html, board.replyFormUrl(id));
        String title = initial.title().replaceFirst("\\s*[-－|｜]\\s*雑談たぬき\\s*$", "").trim();
        Matcher pager = PAGER.matcher(initial.body().text());
        if (title.isEmpty() || !pager.find()) throw new IOException("たぬき板のスレ情報を確認できません");
        int count = Integer.parseInt(pager.group(1));
        if (count < 1 || count > MAX_REPLIES) throw new IOException("たぬき板のレス件数を確認できません");

        TreeMap<Integer, SiteBoardProtocol.Entry> entries = new TreeMap<>();
        readRows(board, initial, entries);
        if (entries.size() < count) {
            String repliesUrl = "https://" + board.host + "/test/ajax/get_res.v3.cgi/" + board.path + "/" + id
                    + "/?pre=0&now=" + Math.min(MAX_REPLIES, (count / 20 + 2) * 20);
            Document replies = Jsoup.parse(fetch.get(repliesUrl), board.replyFormUrl(id));
            if (readRows(board, replies, entries) == 0) throw new IOException("たぬき板のレスを取得できません");
        }
        if (entries.isEmpty() || entries.firstKey() != 1 || entries.lastKey() < count)
            throw new IOException("たぬき板のレスを最後まで取得できません。再読み込みしてください");

        // ChMate uses DAT line numbers as response numbers. Keep deleted rows in place.
        List<SiteBoardProtocol.Entry> ordered = new ArrayList<>(entries.lastKey());
        for (int number = 1; number <= entries.lastKey(); number++) {
            SiteBoardProtocol.Entry entry = entries.get(number);
            if (entry == null) entry = new SiteBoardProtocol.Entry(
                    Integer.toString(number), "あぼーん", "", "あぼーん", java.util.Collections.emptyList());
            ordered.add(entry);
        }
        return new SiteBoardProtocol.ThreadPage(title, ordered);
    }

    private static int readRows(SiteBoardProtocol.Board board, Document page, TreeMap<Integer, SiteBoardProtocol.Entry> to) {
        int found = 0;
        for (Element row : page.select("div.res[n]")) {
            Element numberLink = row.selectFirst("> .info > a.num");
            Element body = row.selectFirst("> .mess");
            Element timestamp = row.selectFirst("> .info date");
            if (numberLink == null || body == null || timestamp == null) continue;
            String label = row.attr("n");
            if (!label.matches("[1-9][0-9]{0,3}") || !label.equals(numberLink.text())) continue;
            int number = Integer.parseInt(label);
            if (number > MAX_REPLIES) continue;
            String posted = timestamp.text();
            Element details = timestamp.parent();
            if (details != null && details.normalName().equals("d")) {
                String text = details.text();
                if (text.startsWith(posted)) posted = text;
            }
            Element author = row.selectFirst("> .info .name");
            to.put(number, replyEntry(board, label, author == null ? "" : author.text(), posted, body.clone()));
            found++;
        }
        for (Element font : page.select("div > font")) {
            Element anchor = font.selectFirst("a");
            if (anchor == null) continue;
            String label = font.text();
            Matcher header = HEADER.matcher(label);
            Matcher closed = CLOSED_HEADER.matcher(label);
            boolean regular = header.matches();
            if (!regular && !closed.matches()) continue;
            String index = regular ? header.group(1) : closed.group(1);
            if (!index.equals(anchor.text())) continue;
            int number = Integer.parseInt(index);
            if (number < 1 || number > MAX_REPLIES) continue;
            Element next = font.nextElementSibling();
            if (next == null || !next.normalName().equals("br")) continue;
            Element body = new Element("div");
            for (Node node = next.nextSibling(); node != null; node = node.nextSibling()) {
                if (node instanceof Element && ((Element) node).normalName().equals("hr")) break;
                if (node instanceof TextNode) body.appendText(((TextNode) node).getWholeText().replaceAll("[\\r\\n]+", ""));
                else body.appendChild(node.clone());
            }
            String author = regular ? header.group(2).trim() : "";
            String posted = regular ? date(header.group(3)) + header.group(4) : "Over Thread";
            to.put(number, replyEntry(board, index, author, posted, body));
            found++;
        }
        return found;
    }

    private static SiteBoardProtocol.Entry replyEntry(SiteBoardProtocol.Board board, String number,
                                                     String name, String posted, Element body) {
        for (Element quote : body.select("a[resnum]")) {
            String target = quote.attr("resnum");
            if (target.matches("[1-9][0-9]{0,4}")) quote.replaceWith(new TextNode(">>" + target));
        }
        return SiteBoardProtocol.entry(board, number, name, posted, body);
    }

    private static String date(String value) {
        int first = value.indexOf('/');
        int second = value.indexOf('/', first + 1);
        if (second >= 0) return first == 2 ? "20" + value : value;
        LocalDate today = LocalDate.now(JST);
        int year = today.getYear();
        String md = value.substring(0, value.indexOf(' '));
        try {
            String[] parts = md.split("/");
            if (LocalDate.of(year, Integer.parseInt(parts[0]), Integer.parseInt(parts[1])).isAfter(today)) year--;
        } catch (RuntimeException invalid) { return value; }
        return year + "/" + value;
    }

    static SitePostProtocol.Plan reply(SiteBoardProtocol.Board board, String id, String html, String name, String email, String text) throws IOException {
        String formUrl = board.replyFormUrl(id);
        Document page = Jsoup.parse(html, formUrl);
        for (Element form : page.select("form[action][method=post]")) {
            String href = SiteBoardProtocol.resolve(formUrl, form.attr("action"));
            if (href == null) continue;
            URI target = URI.create(href);
            if (!allowedOrigin(target) || !board.host.equalsIgnoreCase(target.getHost()) || !requestPath(target, true)) continue;
            if (!(form instanceof FormElement)) continue;
            // The site's table markup can move controls outside the form's DOM subtree.
            // Use the HTML parser's form ownership so all fields still come from this form.
            Elements controls = ((FormElement) form).elements();
            Element message = controls.select("textarea[name=message], textarea[name=MESSAGE]").first();
            if (message == null || message.hasAttr("disabled")) continue;
            if (!controls.select("input[type=checkbox][required]:not([checked]), input[type=password][required]").isEmpty()
                    || form.selectFirst("iframe") != null
                    || form.hasAttr("enctype") && !form.attr("enctype").equalsIgnoreCase("application/x-www-form-urlencoded"))
                throw new IOException("たぬき板の投稿フォームに追加の確認が必要です");

            LinkedHashMap<String, String> fields = new LinkedHashMap<>();
            for (Element input : controls.select("input[type=hidden][name]:not([disabled])")) {
                String key = input.attr("name");
                if (!key.matches("[A-Za-z0-9_]{1,80}") || fields.put(key, input.val()) != null)
                    throw new IOException("たぬき板の投稿フォームを確認できません");
            }
            if (!board.path.equals(fields.get("bbs")) || !id.equals(fields.get("key"))
                    || fields.getOrDefault("session", "").isEmpty())
                throw new IOException("たぬき板の返信先または投稿セッションを確認できません");
            Element submit = controls.select("input[type=submit][name]:not([disabled]),button[type=submit][name]:not([disabled])").first();
            if (submit != null && submit.attr("name").matches("[A-Za-z0-9_]{1,80}"))
                fields.putIfAbsent(submit.attr("name"), submit.val());
            for (Element input : controls.select("input[name]:not([disabled])")) {
                if (input.attr("type").matches("(?i)hidden|submit|checkbox|radio")) continue;
                String key = input.attr("name");
                if (key.equalsIgnoreCase("name") || key.equalsIgnoreCase("from")) fields.put(key, name);
                if (key.equalsIgnoreCase("mail") || key.equalsIgnoreCase("email")) fields.put(key, email);
            }
            fields.put(message.attr("name"), text);
            String charset;
            if ("form1".equals(form.id())) {
                // The public mobile composer serializes this form as UTF-8 AJAX.
                fields.put("sjis_skip", "1");
                fields.put("mode", "ajax");
                charset = "UTF-8";
            } else {
                charset = form.attr("accept-charset").trim();
                if (charset.isEmpty()) charset = documentCharset(page);
                if (charset.equalsIgnoreCase("Shift_JIS")) charset = "windows-31j";
            }
            if (!charset.matches("(?i)utf-8|windows-31j|cp932|shift_jis"))
                throw new IOException("たぬき板の投稿文字コードを確認できません");
            for (String value : fields.values()) {
                if (!Charset.forName(charset).newEncoder().canEncode(value))
                    throw new IOException("たぬき板の投稿フォームで送信できない文字があります");
            }
            return new SitePostProtocol.Plan(href, null, charset, false, fields, formUrl);
        }
        throw new IOException("たぬき板の返信フォームを確認できません");
    }

    private static String documentCharset(Document page) {
        Element meta = page.selectFirst("meta[charset], meta[http-equiv=content-type]");
        if (meta != null) {
            if (meta.hasAttr("charset")) return meta.attr("charset").trim();
            Matcher declared = DECLARED_CHARSET.matcher(meta.attr("content"));
            if (declared.find()) return declared.group(1);
        }
        return page.charset().name();
    }

    static boolean postSucceeded(int status, String body) {
        return status == 200 && body != null && POST_SUCCESS.matcher(body.trim()).matches();
    }

    static String postRejection(int status, String body) {
        if (status != 200 || body == null || body.length() > 65536) return null;
        String reason = Jsoup.parse(body).body().text();
        if (reason.contains("携帯端末情報を取得できませんでした"))
            return "たぬき板が投稿を拒否しました。投稿欄の「" + ExternalPostingDialog.TANUKI_LABEL
                    + "」から公式フォームを開けます。";
        return null;
    }

    static String readRejection(int status) {
        switch (status) {
            case 403: return "たぬき板が現在の接続からの取得を拒否しました（HTTP 403）。";
            case 429: return "たぬき板へのアクセスが制限されています（HTTP 429）。時間をおいて再読み込みしてください。";
            case 503: return "たぬき板は現在応答できません（HTTP 503）。時間をおいて再読み込みしてください。";
            default: return "たぬき板から正常な応答を取得できませんでした（HTTP " + status + "）。";
        }
    }

    static boolean allowedOrigin(URI uri) {
        return "https".equalsIgnoreCase(uri.getScheme()) && boardForHost(uri.getHost()) != null
                && uri.getUserInfo() == null && uri.getPort() == -1;
    }

    static boolean requestPath(URI uri, boolean posting) {
        String path = uri.getRawPath();
        String query = uri.getRawQuery();
        if (uri.getRawFragment() != null) return false;
        if (posting)
            return "/test/bbs.cgi".equals(path) && (query == null || "guid=on".equalsIgnoreCase(query));
        String board = boardForHost(uri.getHost());
        if (board == null) return false;
        if (isRepliesPath(path, board))
            return query != null && query.matches("pre=0&now=[1-9][0-9]{0,3}");
        return query == null && (("/" + board + "/i/").equals(path) || threadId(path, board) != null);
    }

    static boolean isRepliesUrl(URI uri) {
        return allowedOrigin(uri) && isRepliesPath(uri.getRawPath(), boardForHost(uri.getHost()));
    }

    private static boolean isRepliesPath(String path, String board) {
        return path.matches("/test/ajax/get_res\\.v3\\.cgi/" + board + "/[1-9][0-9]{9}/");
    }

    private TanukiProtocol() {}
}
