package app.morphe.extension.chmate;

import android.content.ContentValues;
import android.content.Context;
import android.app.Activity;
import android.app.AlertDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.Intent;
import android.net.Uri;
import android.util.JsonReader;
import android.util.JsonToken;
import android.util.JsonWriter;
import android.widget.Toast;
import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Bounded, content-free Siki/ChMate exchange for thread history, favorites and read positions. */
final class SikiSyncSnapshot {
    static final String FORMAT = "siki-haiagaru-sync";
    static final int VERSION = 2;
    static final int MAX_BYTES = 8 * 1024 * 1024;
    static final int MAX_ROWS = 10000;
    static final int HISTORY = 1, FAVORITES = 2, READ_POSITION = 4, ALL_FIELDS = 7;
    private static final java.util.regex.Pattern THREAD = java.util.regex.Pattern.compile(
            "^/(test|bbs)/read\\.cgi/((?:(?<=/bbs/read\\.cgi/)[A-Za-z0-9_-]+/)?[A-Za-z0-9_-]+)/([0-9]{1,18})(?:/([0-9]+))?/?$");

    private static final java.util.regex.Pattern MACHI_THREAD = java.util.regex.Pattern.compile(
            "^/(bbs)/read\\.cgi/([A-Za-z0-9_-]+)/([0-9]{1,18})(?:/([0-9]+))?/?$");

    private static java.util.regex.Matcher threadMatcher(URI uri) {
        String host=uri.getHost();
        boolean machi=host!=null&&(host.equalsIgnoreCase("machi.to")||host.toLowerCase(Locale.ROOT).endsWith(".machi.to"));
        return (machi?MACHI_THREAD:THREAD).matcher(uri.getRawPath());
    }

    static final class Entry {
        final String url, title;
        final long lastOpenedAtMs, positionUpdatedAtMs;
        final int bookmarkStar, readCount;
        Entry(String url, String title, long opened, int star, int readCount, long positionAt) {
            this.url=url; this.title=title; this.lastOpenedAtMs=opened;
            this.bookmarkStar=star; this.readCount=readCount; this.positionUpdatedAtMs=positionAt;
        }
    }

    static final class Details {
        final Entry thread;
        final int responseCount;
        final long postedAtMs;
        final Set<Integer> ownResponses;

        Details(Entry thread, int responseCount, long postedAtMs) {
            this(thread, responseCount, postedAtMs, Collections.emptySet());
        }

        Details(Entry thread, int responseCount, long postedAtMs, Set<Integer> ownResponses) {
            this.thread = thread;
            this.responseCount = responseCount;
            this.postedAtMs = postedAtMs;
            this.ownResponses = ownResponses;
        }
    }

    private SikiSyncSnapshot() {}

    static byte[] phonePosts(Context context, Map<String, Details> pcPosts, boolean includePosts, boolean includeCounts,
                             boolean includeBoards, boolean includeMarks) throws Exception {
        String version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        File file = context.getDatabasePath("roidon.sqlite");
        if (!file.isFile()) throw new IOException("ChMateの履歴DBが見つかりません");
        SortedMap<String, org.json.JSONObject> rows = new TreeMap<>();
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY)) {
            Set<String> columns = new HashSet<>();
            try (Cursor cursor = db.rawQuery("PRAGMA table_info(bookmarks)", null)) {
                while (cursor.moveToNext()) columns.add(cursor.getString(1));
            }
            String countColumn = columns.contains("server_res_count") ? "server_res_count" : "res_count";
            String count = includeCounts && columns.contains(countColumn) ? "COALESCE(t." + countColumn + ",0)" : "0";
            if (includeCounts && columns.contains("server_res_count") && columns.contains("res_count"))
                count = "MAX(COALESCE(t.server_res_count,0),COALESCE(t.res_count,0))";
            String postedColumn = includePosts && columns.contains("posted") ? "COALESCE(t.posted,0)" : "0";
            try (Cursor cursor = db.rawQuery("SELECT t.name,t.created,substr(t.title,1,512)," + postedColumn + " AS exported_posted,b.server," + count + " "
                    + "FROM bookmarks t LEFT JOIN boards b ON b.name=t.name WHERE " + postedColumn + ">0 OR " + count + ">0 "
                    + (includeMarks ? "OR t.access>0 OR t.flag>0 " : "")
                    + "ORDER BY exported_posted DESC,t.access DESC LIMIT ?", new String[]{Integer.toString(MAX_ROWS)})) {
                while (cursor.moveToNext()) {
                    String url = nativeThreadUrl(context, version, cursor.getString(0), cursor.getLong(1), cursor.getString(4));
                    if (url == null) continue;
                    long posted = toMillis(cursor.getLong(3));
                    Details received = pcPosts.get(identity(url));
                    if (received != null && posted <= received.postedAtMs) posted = 0;
                    int responseCount = Math.max(0, cursor.getInt(5));
                    Set<Integer> marks = new TreeSet<>();
                    if (includeMarks) {
                        marks.addAll(ThreadWatchOwnPosts.read(context, cursor.getString(0), Long.toString(cursor.getLong(1))));
                        if (received != null) marks.removeAll(received.ownResponses);
                    }
                    if (posted <= 0 && responseCount == 0 && marks.isEmpty()) continue;
                    org.json.JSONObject row = new org.json.JSONObject().put("url", url)
                            .put("title", cursor.isNull(2) ? "" : clean(cursor.getString(2)))
                            .put("responseCount", responseCount).put("postedAtMs", posted);
                    if (!marks.isEmpty()) row.put("ownResponses", new org.json.JSONArray(marks));
                    rows.putIfAbsent(url, row);
                }
            }
        }
        org.json.JSONArray boards = includeBoards ? boardFavorites(context, null) : new org.json.JSONArray();
        if (rows.isEmpty() && boards.length() == 0) return null;
        org.json.JSONObject document = new org.json.JSONObject(new String(encodeDetails(rows.values()), StandardCharsets.UTF_8));
        if (includeBoards) document.put("boardFavorites", boards);
        byte[] data = document.toString().getBytes(StandardCharsets.UTF_8);
        if (data.length > MAX_BYTES) throw invalid();
        return data;
    }

    private static String boardUrl(String thread) {
        if (thread == null) return null;
        URI uri = URI.create(thread);
        java.util.regex.Matcher match = threadMatcher(uri);
        return match.matches() ? uri.getScheme() + "://" + syncHost(uri.getHost()) + "/" + match.group(2) + "/" : null;
    }

    static void collectBoardFavorites(Map<String, Integer> target, byte[] data) throws Exception {
        org.json.JSONObject document = new org.json.JSONObject(new String(data, StandardCharsets.UTF_8));
        org.json.JSONArray boards = document.optJSONArray("boardFavorites");
        if (boards == null) return;
        if (boards.length() > MAX_ROWS) throw invalid();
        for (int i = 0; i < boards.length(); i++) {
            org.json.JSONObject row = boards.getJSONObject(i);
            BoardAddress address = BoardAddress.parse(row.getString("url"));
            URI uri = URI.create(address.url);
            String path = address.path;
            String endpoint = path.contains("/") || (uri.getHost().equals("machi.to") || uri.getHost().endsWith(".machi.to")) ? "/bbs/read.cgi/" : "/test/read.cgi/";
            int star = row.getInt("bookmarkStar");
            String url = boardUrl(canonicalUrl(uri.getScheme() + "://" + uri.getHost() + endpoint + path + "/1790000000/"));
            if (url != null && star >= 1 && star <= 5) target.merge(url, star, Math::max);
        }
        if (target.size() > MAX_ROWS) throw invalid();
    }

    /** Read native board favorites or apply stars to already registered native boards. */
    static org.json.JSONArray boardFavorites(Context context, Map<String, Integer> incoming) throws Exception {
        String version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        org.json.JSONArray rows = new org.json.JSONArray();
        File file = context.getDatabasePath("roidon.sqlite");
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                incoming == null ? SQLiteDatabase.OPEN_READONLY : SQLiteDatabase.OPEN_READWRITE)) {
            Set<String> matched = new HashSet<>();
            try (Cursor cursor = db.rawQuery("SELECT name,server,title,flag FROM boards WHERE server IS NOT NULL "
                    + (incoming == null ? "AND flag>0 LIMIT " + MAX_ROWS : ""), null)) {
                while (cursor.moveToNext()) {
                    String url;
                    try {
                        url = boardUrl(nativeThreadUrl(context, version, cursor.getString(0), 1790000000L, cursor.getString(1)));
                    } catch (Exception ignored) { continue; }
                    if (url == null) continue;
                    int star = cursor.getInt(3);
                    if (incoming == null) {
                        rows.put(new org.json.JSONObject().put("url", url).put("title", clean(cursor.getString(2)))
                                .put("bookmarkStar", Math.min(5, star)));
                    } else if (incoming.getOrDefault(url, 0) > star) {
                        ContentValues values = new ContentValues();
                        values.put("flag", incoming.get(url));
                        db.update("boards", values, "name=? AND flag<?", new String[]{cursor.getString(0), incoming.get(url).toString()});
                    }
                    matched.add(url);
                }
            }
            if (incoming != null) for (Map.Entry<String, Integer> item : incoming.entrySet()) {
                if (matched.contains(item.getKey())) continue;
                BoardAddress address = BoardAddress.parse(item.getKey());
                String host = URI.create(address.url).getHost();
                String endpoint = address.path.contains("/") || host.equals("machi.to") || host.endsWith(".machi.to")
                        ? "/bbs/read.cgi/" : "/test/read.cgi/";
                String sample = canonicalUrl(URI.create(address.url).getScheme() + "://" + host + endpoint + address.path + "/1790000000/");
                registerBoard(context, version, db, sample, item.getValue());
            }
        }
        return rows;
    }

    static boolean nativeRegistrationHost(String host) {
        return host != null && host.matches("(?i)(?:[a-z0-9-]+\\.)*(?:5ch\\.io|5ch\\.net|bbspink\\.com|2ch\\.sc|open2ch\\.net|next2ch\\.net|machi\\.to|shitaraba\\.net|eddibb\\.cc|kenmo\\.org|00c\\.org|jpnkn\\.com|2ch2\\.net)");
    }

    /** Register a recognized native board only after the native ID round-trips to the same public URL. */
    private static Board registerBoard(Context context, String version, SQLiteDatabase db, String sample, int star) {
        if (sample == null) return null;
        try {
            URI uri = URI.create(sample);
            String host = uri.getHost();
            if (!nativeRegistrationHost(host)) return null;
            Class<?> type = Class.forName("jp.syoboi.a2chMate.client.BBSUrlInfo", false, context.getClassLoader());
            Object info = type.getMethod(version.contains("191") || version.contains("226") ? "c" : "d", String.class).invoke(null, sample);
            if (info == null) return null;
            String name = RefreshTargets.nativeBoard(info, version).toString();
            Parts expected = parts(sample);
            String roundTrip = canonicalUrl(RefreshTargetHistory.url(context, version, name, expected.threadKey, host));
            if (!Objects.equals(identity(sample), identity(roundTrip))) return null;
            try (Cursor old = db.query("boards", new String[]{"server"}, "name=?", new String[]{name}, null, null, null)) {
                if (old.moveToFirst()) {
                    return syncHost(old.getString(0)).equals(syncHost(host)) ? new Board(name, old.getString(0)) : null;
                }
            }
            ContentValues row = new ContentValues();
            row.put("name", name);
            row.put("server", host);
            row.put("title", BoardAddress.parse(boardUrl(sample)).path);
            row.put("category", "同期");
            row.put("flag", star);
            return db.insertWithOnConflict("boards", null, row, SQLiteDatabase.CONFLICT_IGNORE) != -1
                    ? new Board(name, host) : null;
        } catch (Exception unavailable) {
            return null;
        }
    }

    static byte[] encodeDetails(Collection<org.json.JSONObject> rows) throws Exception {
        byte[] data = new org.json.JSONObject().put("format", "siki-haiagaru-thread-details").put("version", 1)
                .put("threads", new org.json.JSONArray(rows)).toString().getBytes(StandardCharsets.UTF_8);
        if (data.length > MAX_BYTES) throw invalid();
        return data;
    }

    static byte[] encodePostedWatermarks(Collection<Details> details) throws Exception {
        List<org.json.JSONObject> rows = new ArrayList<>();
        for (Details detail : details) {
            if (detail.postedAtMs > 0 || !detail.ownResponses.isEmpty()) rows.add(new org.json.JSONObject().put("url", detail.thread.url)
                    .put("title", "").put("responseCount", 0).put("postedAtMs", detail.postedAtMs)
                    .put("ownResponses", new org.json.JSONArray(new TreeSet<>(detail.ownResponses))));
        }
        return encodeDetails(rows);
    }

    static void collectDetails(Map<String, Details> target, byte[] bytes) throws Exception {
        org.json.JSONObject document = new org.json.JSONObject(new String(bytes, StandardCharsets.UTF_8));
        if (!"siki-haiagaru-thread-details".equals(document.getString("format")) || document.getInt("version") != 1)
            throw invalid();
        org.json.JSONArray rows = document.getJSONArray("threads");
        if (rows.length() > MAX_ROWS) throw invalid();
        for (int i = 0; i < rows.length(); i++) {
            org.json.JSONObject row = rows.getJSONObject(i);
            String url = canonicalUrl(row.getString("url"));
            String key = identity(url);
            if (key == null) continue;
            int count = row.getInt("responseCount");
            long posted = boundedTime(row.getLong("postedAtMs"));
            if (count < 0) throw invalid();
            Details old = target.get(key);
            Set<Integer> marks = old == null ? new TreeSet<>() : new TreeSet<>(old.ownResponses);
            org.json.JSONArray own = row.optJSONArray("ownResponses");
            if (own != null) {
                if (own.length() > MAX_ROWS) throw invalid();
                for (int j = 0; j < own.length(); j++) {
                    int number = own.getInt(j);
                    if (number < 1 || number > 1_000_000) throw invalid();
                    marks.add(number);
                }
            }
            if (marks.size() > MAX_ROWS) throw invalid();
            Entry thread = new Entry(url, clean(row.optString("title")), 0, 0, -1, 0);
            target.put(key, new Details(old == null ? thread : merge(old.thread, thread),
                    old == null ? count : Math.max(count, old.responseCount),
                    old == null ? posted : Math.max(posted, old.postedAtMs), marks));
            if (target.size() > MAX_ROWS) throw invalid();
        }
    }

    static List<Entry> read(InputStream input) throws IOException {
        byte[] data=readBounded(input);
        Map<String,Entry> unique=new HashMap<>();
        String format=null; int version=-1; String rowsKey=null; int rowCount=0;
        try(JsonReader r=new JsonReader(new InputStreamReader(new ByteArrayInputStream(data), StandardCharsets.UTF_8.newDecoder()))) {
            r.beginObject(); Set<String> keys=new HashSet<>();
            while(r.hasNext()) {
                String key=r.nextName(); if(!keys.add(key)) throw invalid();
                switch(key) {
                    case "format": if(r.peek()!=JsonToken.STRING)throw invalid(); format=r.nextString(); break;
                    case "version": if(r.peek()!=JsonToken.NUMBER)throw invalid(); version=r.nextInt(); break;
                    case "createdAtMs": if(r.peek()!=JsonToken.NUMBER)throw invalid(); boundedTime(r.nextLong()); break;
                    case "threads": case "entries":
                        if(rowsKey!=null)throw invalid(); rowsKey=key; r.beginArray();
                        while(r.hasNext()) {
                            if(++rowCount>MAX_ROWS)throw invalid();
                            Entry e=entry(r, key.equals("entries"));
                            String identity=identity(e.url);
                            if(identity==null)throw invalid();
                            unique.put(identity,merge(unique.get(identity),e));
                        }
                        r.endArray(); break;
                    default: throw invalid();
                }
            }
            r.endObject(); if(r.peek()!=JsonToken.END_DOCUMENT)throw invalid();
        } catch(IllegalArgumentException|IllegalStateException e) { throw invalid(); }
        boolean legacy="siki-haiagaru-reading-history".equals(format)&&version==1;
        if(!(legacy || (FORMAT.equals(format)&&version==VERSION)) || !(legacy ? "entries" : "threads").equals(rowsKey))throw invalid();
        List<Entry> rows=new ArrayList<>(unique.values());
        Collections.sort(rows,(a,b)->Long.compare(b.lastOpenedAtMs,a.lastOpenedAtMs));
        return rows;
    }

    private static Entry entry(JsonReader r, boolean legacy)throws IOException {
        String url=null,title=""; long opened=0,positionAt=0; int star=0,read=-1;
        Set<String> keys=new HashSet<>(); r.beginObject();
        while(r.hasNext()) {
            String k=r.nextName(); if(!keys.add(k))throw invalid();
            switch(k) {
                case "url": if(r.peek()!=JsonToken.STRING)throw invalid();url=r.nextString();break;
                case "title": if(r.peek()!=JsonToken.STRING)throw invalid();title=r.nextString();break;
                case "updatedAtMs": if(r.peek()!=JsonToken.NUMBER)throw invalid();opened=boundedTime(r.nextLong());break;
                case "lastOpenedAtMs": if(r.peek()!=JsonToken.NUMBER)throw invalid();opened=boundedTime(r.nextLong());break;
                case "bookmarkStar": if(r.peek()!=JsonToken.NUMBER)throw invalid();star=r.nextInt();if(star<0||star>5)throw invalid();break;
                case "readCount": if(r.peek()!=JsonToken.NUMBER)throw invalid();read=r.nextInt();if(read < -1)throw invalid();break;
                case "positionUpdatedAtMs": if(r.peek()!=JsonToken.NUMBER)throw invalid();positionAt=boundedTime(r.nextLong());break;
                default: throw invalid();
            }
        }
        r.endObject();
        if(url==null||url.length()>2048||!publicUrl(url)||title.codePointCount(0,title.length())>512)throw invalid();
        url=canonicalUrl(url);if(url==null)throw invalid();
        if(legacy){read=-1;star=0;positionAt=0;}
        if(read>=0&&positionAt==0)positionAt=opened;
        return new Entry(url,title,opened,star,read,positionAt);
    }

    static byte[] snapshot(Context context)throws Exception {
        return encode(snapshotRows(context, false, MAX_ROWS));
    }

    static List<Entry> snapshotRows(Context context, boolean unstarred, int limit)throws Exception {
        String version=context.getPackageManager().getPackageInfo(context.getPackageName(),0).versionName;
        Map<String,Entry> rows=new HashMap<>();
        File file=context.getDatabasePath("roidon.sqlite"); if(!file.isFile())throw new IOException("ChMateの履歴DBが見つかりません");
        try(SQLiteDatabase db=SQLiteDatabase.openDatabase(file.getAbsolutePath(),null,SQLiteDatabase.OPEN_READONLY)) {
            Set<String> cols=new HashSet<>();
            try(Cursor c=db.rawQuery("PRAGMA table_info(bookmarks)",null)){while(c.moveToNext())cols.add(c.getString(1));}
            String[] required={"name","created","title","access","flag","read_count"};
            for(String c:required)if(!cols.contains(c))throw new IOException("ChMateの履歴DB形式が対応していません");
            try(Cursor c=db.rawQuery("SELECT t.name,t.created,substr(t.title,1,512),t.access,t.flag,t.read_count,b.server FROM bookmarks t LEFT JOIN boards b ON b.name=t.name WHERE "+(unstarred ? "t.flag=0 AND t.access>0" : "t.access>0 OR t.flag>0 OR t.read_count>0")+" ORDER BY CASE WHEN t.flag>0 THEN 0 ELSE 1 END,t.access DESC LIMIT "+limit,null)) {
                while(c.moveToNext()) {
                    long created=c.getLong(1);
                    String url=nativeThreadUrl(context,version,c.getString(0),created,c.isNull(6)?null:c.getString(6));
                    if(url==null)continue;
                    long opened=toMillis(c.getLong(3)); int star=(int)Math.max(0,Math.min(5,c.getLong(4)));
                    int read=opened==0 || c.isNull(5) ? -1 : (int)Math.max(-1,Math.min(Integer.MAX_VALUE,c.getLong(5)));
                    Entry e=new Entry(url,c.isNull(2)?"":clean(c.getString(2)),opened,star,read,read>=0?opened:0);
                    String key=identity(url);rows.put(key,merge(rows.get(key),e));
                }
            }
        }
        return new ArrayList<>(rows.values());
    }

    static byte[] merge(Collection<Entry> remote, byte[] local)throws IOException {
        Map<String,Entry> all=new HashMap<>();
        for(Entry e:remote)all.put(identity(e.url),merge(all.get(identity(e.url)),e));
        if(local!=null&&local.length>0)for(Entry e:read(new ByteArrayInputStream(local)))all.put(identity(e.url),merge(all.get(identity(e.url)),e));
        return encode(new ArrayList<>(all.values()));
    }

    static void collect(Map<String,Entry> target, List<Entry> rows) {
        for (Entry entry : rows) {
            String key = identity(entry.url);
            target.put(key, merge(target.get(key), entry));
        }
    }

    static List<Entry> selectFields(Collection<Entry> rows, int fields) {
        List<Entry> selected = new ArrayList<>();
        for (Entry row : rows) {
            long opened = (fields & HISTORY) != 0 ? row.lastOpenedAtMs : 0;
            int star = (fields & FAVORITES) != 0 ? row.bookmarkStar : 0;
            int read = (fields & READ_POSITION) != 0 ? row.readCount : -1;
            if (opened > 0 || star > 0 || read >= 0)
                selected.add(new Entry(row.url, row.title, opened, star, read,
                        read >= 0 ? row.positionUpdatedAtMs : 0));
        }
        return selected;
    }

    static byte[] encode(List<Entry> entries)throws IOException {
        Map<String,Entry> unique=new HashMap<>();
        for(Entry e:entries){String key=identity(e.url);if(key!=null)unique.put(key,merge(unique.get(key),e));}
        if(unique.size()>MAX_ROWS)throw new IOException("同期するスレ数が上限を超えています");
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        try(JsonWriter w=new JsonWriter(new OutputStreamWriter(out,StandardCharsets.UTF_8))) {
            w.beginObject().name("format").value(FORMAT).name("version").value(VERSION)
                    .name("createdAtMs").value(System.currentTimeMillis()).name("threads").beginArray();
            List<Entry> ordered=new ArrayList<>(unique.values());ordered.sort(Comparator.comparing(e->e.url));
            for(Entry e:ordered)w.beginObject().name("url").value(e.url).name("title").value(clean(e.title))
                    .name("lastOpenedAtMs").value(e.lastOpenedAtMs).name("bookmarkStar").value(e.bookmarkStar)
                    .name("readCount").value(e.readCount).name("positionUpdatedAtMs").value(e.positionUpdatedAtMs).endObject();
            w.endArray().endObject();
        }
        if(out.size()>MAX_BYTES)throw new IOException("同期ファイルが8 MiBを超えました");return out.toByteArray();
    }

    static String digest(byte[] data)throws Exception {
        List<Entry> entries=read(new ByteArrayInputStream(data));
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        try(JsonWriter w=new JsonWriter(new OutputStreamWriter(out,StandardCharsets.UTF_8))) {
            w.beginObject().name("format").value(FORMAT).name("version").value(VERSION).name("threads").beginArray();
            entries.sort(Comparator.comparing(e->e.url));
            for(Entry e:entries)w.beginObject().name("url").value(e.url).name("title").value(clean(e.title))
                    .name("lastOpenedAtMs").value(e.lastOpenedAtMs).name("bookmarkStar").value(e.bookmarkStar)
                    .name("readCount").value(e.readCount).name("positionUpdatedAtMs").value(e.positionUpdatedAtMs).endObject();
            w.endArray().endObject();
        }
        return SikiReadingHistory.digest(out.toByteArray());
    }

    /** Merge incoming state into native ChMate bookmarks without removing local rows or favorites. */
    static int apply(Context context,Collection<Entry> incoming)throws Exception {
        return apply(context, incoming, false);
    }

    static int apply(Context context,Collection<Entry> incoming,boolean historyOnly)throws Exception {
        return apply(context, incoming, historyOnly, Collections.emptyMap());
    }

    static int apply(Context context, Collection<Entry> incoming, boolean historyOnly,
                     Map<String, Details> details) throws Exception {
        return apply(context, incoming, historyOnly, details, null);
    }

    static int apply(Context context, Collection<Entry> incoming, boolean historyOnly,
                     Map<String, Details> details, Map<String, String[]> markTargets) throws Exception {
        if(incoming.isEmpty())return 0;
        String version=context.getPackageManager().getPackageInfo(context.getPackageName(),0).versionName;
        File file=context.getDatabasePath("roidon.sqlite"); if(!file.isFile())throw new IOException("ChMateの履歴DBが見つかりません");
        List<Board> boards=new ArrayList<>();
        try(SQLiteDatabase db=SQLiteDatabase.openDatabase(file.getAbsolutePath(),null,SQLiteDatabase.OPEN_READWRITE)) {
            try(Cursor c=db.rawQuery("SELECT name,server FROM boards WHERE server IS NOT NULL",null)){while(c.moveToNext())if(!c.isNull(0)&&!c.isNull(1))boards.add(new Board(c.getString(0),c.getString(1)));}
            Map<String,Board> byAddress = new HashMap<>();
            for (Board board : boards) {
                try {
                    String sample = nativeThreadUrl(context, version, board.name, 1790000000L, board.server);
                    Parts parts = parts(sample);
                    if (parts != null) byAddress.putIfAbsent(parts.boardKey, board);
                } catch (Exception ignored) {
                    // A board without a recognized ChMate route cannot receive a record.
                }
            }
            Set<String> cols=new HashSet<>();try(Cursor c=db.rawQuery("PRAGMA table_info(bookmarks)",null)){while(c.moveToNext())cols.add(c.getString(1));}
            if(!cols.containsAll(Arrays.asList("name","created","access","title","flag","read_count")))throw new IOException("ChMateの履歴DB形式が対応していません");
            // Native ChMate history and posting dates are milliseconds even on an
            // empty database. Older Siki sync builds wrote seconds on first sync.
            String responseColumn = cols.contains("server_res_count") ? "server_res_count" : "res_count";
            boolean hasResponseCount = cols.contains(responseColumn);
            boolean hasPosted = cols.contains("posted");
            String[] selected = {"access", "title", "flag", "read_count",
                    hasResponseCount ? responseColumn : "0", hasPosted ? "posted" : "0"};
            int applied=0;db.beginTransaction();
            try {
                for(Entry e:incoming) {
                    Parts parts=parts(e.url);if(parts==null)continue;
                    Board match=byAddress.get(parts.boardKey);
                    if(match==null) {
                        match = registerBoard(context, version, db, e.url, 0);
                        if (match == null) continue;
                        byAddress.put(parts.boardKey, match);
                    }
                    long nativeThreadKey = match.server.startsWith("127.0.0.1:")
                            ? SiteThreadIds.nativeId(Long.toString(parts.threadKey)) : parts.threadKey;
                    String[] key={match.name,Long.toString(nativeThreadKey)};
                    Details detail = details.get(identity(e.url));
                    if (markTargets != null && detail != null && !detail.ownResponses.isEmpty())
                        markTargets.put(identity(e.url), key);
                    try (Cursor current = db.query("bookmarks", selected,
                            "name=? AND created=?", key, null, null, null)) {
                        boolean exists = current.moveToFirst();
                        long localAccess = exists ? toMillis(current.getLong(0)) : 0;
                        int localStar = exists ? current.getInt(2) : 0;
                        int localRead = exists && !current.isNull(3) ? current.getInt(3) : -1;
                        ContentValues values = new ContentValues();
                        if (!exists || (current.isNull(1) || current.getString(1).isEmpty()) && !e.title.isEmpty())
                            values.put("title", e.title);
                        if ((!historyOnly || localAccess == 0) && (e.lastOpenedAtMs > localAccess ||
                                exists && current.getLong(0) > 0 && current.getLong(0) < 10000000000L && e.lastOpenedAtMs == localAccess))
                            values.put("access", e.lastOpenedAtMs);
                        if (e.bookmarkStar > localStar) values.put("flag", e.bookmarkStar);
                        // ChMate stores the count but no independent timestamp for its mutation.
                        // A sync must never make already read responses unread.
                        if (e.readCount > localRead) values.put("read_count", e.readCount);
                        if (detail != null) {
                            if (hasResponseCount && detail.responseCount > (exists ? current.getInt(4) : 0))
                                values.put(responseColumn, detail.responseCount);
                            if (hasPosted && (detail.postedAtMs > (exists ? toMillis(current.getLong(5)) : 0) ||
                                    exists && current.getLong(5) > 0 && current.getLong(5) < 10000000000L &&
                                            detail.postedAtMs == toMillis(current.getLong(5))))
                                values.put("posted", detail.postedAtMs);
                        }
                        if (exists) {
                            if (values.size() > 0) applied += db.update("bookmarks", values, "name=? AND created=?", key);
                            continue;
                        }
                        values.put("name", match.name);
                        values.put("created", nativeThreadKey);
                        if (!values.containsKey("res_count")) put(values,cols,"res_count",0);
                        if (!values.containsKey("server_res_count")) put(values,cols,"server_res_count",0);
                        if(db.insertWithOnConflict("bookmarks",null,values,SQLiteDatabase.CONFLICT_IGNORE)!=-1)applied++;
                    }
                }
                db.setTransactionSuccessful();
            } finally {db.endTransaction();}
            return applied;
        }
    }

    static void show(Activity activity,List<Entry> entries) {
        if(activity.isFinishing()||activity.isDestroyed())return;
        String[] labels=new String[entries.size()];
        for(int i=0;i<labels.length;i++) {
            Entry e=entries.get(i);String detail=e.title.isEmpty()?e.url:e.title;
            if(e.bookmarkStar>0){StringBuilder stars=new StringBuilder();for(int n=0;n<Math.min(5,e.bookmarkStar);n++)stars.append('★');detail=stars+" "+detail;}
            labels[i]=detail+"\n"+Uri.parse(e.url).getHost();
        }
        AlertDialog.Builder dialog=new AlertDialog.Builder(activity).setTitle("Siki・ChMate同期");
        if(entries.isEmpty())dialog.setMessage("同期スレッドはありません。");
        else dialog.setItems(labels,(d,index)->{
            try{activity.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(entries.get(index).url)).setPackage(activity.getPackageName()));}
            catch(android.content.ActivityNotFoundException error){Toast.makeText(activity,"このURLをChMateで開けませんでした",Toast.LENGTH_LONG).show();}
            activity.finish();
        });
        dialog.setNegativeButton("閉じる",(d,w)->activity.finish()).setOnCancelListener(d->activity.finish()).show();
    }

    private static void put(ContentValues v,Set<String> cols,String name,String value){if(cols.contains(name))v.put(name,value);}
    private static void put(ContentValues v,Set<String> cols,String name,long value){if(cols.contains(name))v.put(name,value);}

    private static final class Board {final String name,server;Board(String n,String s){name=n;server=s;}}
    private static final class Parts {
        final String boardKey;
        final long threadKey;
        Parts(String boardKey, long threadKey) {
            this.boardKey = boardKey;
            this.threadKey = threadKey;
        }
    }

    private static Parts parts(String url) {
        try {
            URI uri = URI.create(url);
            java.util.regex.Matcher match = threadMatcher(uri);
            if (uri.getHost() == null || !match.matches()
                    || "test".equals(match.group(1)) && match.group(2).contains("/")) return null;
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            boolean machi = host.equals("machi.to") || host.endsWith(".machi.to");
            if ("bbs".equals(match.group(1)) && !match.group(2).contains("/") && !machi) return null;
            return new Parts(syncHost(uri.getHost()) + "/" + match.group(1) + "/" + match.group(2),
                    Long.parseLong(match.group(3)));
        } catch (RuntimeException invalid) {
            return null;
        }
    }

    static String identity(String url) {
        Parts parts = parts(url);
        return parts == null ? null : parts.boardKey + "/" + parts.threadKey;
    }

    private static String syncHost(String value) {
        String host = value.toLowerCase(Locale.ROOT);
        return host.endsWith(".5ch.net") ? host.substring(0, host.length() - 4) + ".io" : host;
    }

    static String canonicalUrl(String value) {
        if (!publicUrl(value)) return null;
        URI uri = URI.create(value);
        java.util.regex.Matcher match = threadMatcher(uri);
        if (!match.matches()) return null;
        String host = syncHost(uri.getHost());
        String scheme = host.endsWith(".5ch.io") ? "https" : uri.getScheme();
        return scheme + "://" + host + "/" + match.group(1) + "/read.cgi/" + match.group(2)
                + "/" + Long.parseLong(match.group(3)) + "/";
    }

    private static String original(Context context, String url) {
        return url != null && "127.0.0.1".equals(Uri.parse(url).getHost())
                ? SiteBoardGateway.get(context).originalUrl(url) : url;
    }

    /** A stale or unsupported external board must not abort export of all other threads. */
    private static String nativeThreadUrl(Context context, String version, String name, long id, String server) {
        try {
            if (server != null && server.startsWith("127.0.0.1:")) {
                // The native gateway stores the original board path in its encoded key.
                // Resolve it directly instead of reflecting over thousands of catalogue entries.
                String decoded = java.net.URLDecoder.decode(name, "UTF-8");
                int separator = decoded.indexOf('/');
                if (separator > 0 && decoded.substring(0, separator).equals(server)) {
                    String path = decoded.substring(separator + 1);
                    if (path.matches("[A-Za-z0-9_-]+"))
                        return canonicalUrl(original(context, "http://" + server + "/test/read.cgi/" + path + "/" + id + "/"));
                }
            }
            return canonicalUrl(original(context, RefreshTargetHistory.url(context, version, name, id, server)));
        } catch (Exception unavailable) {
            return null;
        }
    }

    private static Entry merge(Entry a,Entry b){if(a==null)return b;String title=b.lastOpenedAtMs>a.lastOpenedAtMs&&!b.title.isEmpty()?b.title:!a.title.isEmpty()?a.title:b.title;long opened=Math.max(a.lastOpenedAtMs,b.lastOpenedAtMs);int star=Math.max(a.bookmarkStar,b.bookmarkStar);int count=a.readCount;long position=a.positionUpdatedAtMs;if(b.readCount>=0&&(count<0||b.positionUpdatedAtMs>position)){count=b.readCount;position=b.positionUpdatedAtMs;}else if(b.positionUpdatedAtMs==position&&b.readCount>=0)count=Math.max(count,b.readCount);return new Entry(a.url,title,opened,star,count,position);}
    private static long boundedTime(long value)throws IOException{if(value<0||value>253402300799999L)throw invalid();return value;}
    private static long toMillis(long value){if(value<=0)return 0;return value<10000000000L?value*1000:value;}
    private static String clean(String value){if(value==null)return "";return value.replaceAll("[\\x00-\\x1f\\x7f]"," ").trim();}
    private static byte[] readBounded(InputStream in)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1){if(n>MAX_BYTES-b.size())throw invalid();b.write(buffer,0,n);}return b.toByteArray();}
    static boolean publicUrl(String value){if(value==null||value.length()>2048)return false;try{URI u=URI.create(value);String h=u.getHost();return ("https".equals(u.getScheme())||"http".equals(u.getScheme()))&&h!=null&&h.length()<=253&&h.matches("(?i)(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?[.])+[a-z](?:[a-z0-9-]{0,61}[a-z0-9])")&&!h.matches("(?i).*[.](localhost|local|internal)")&&u.getRawUserInfo()==null&&u.getPort()==-1&&u.getRawQuery()==null&&u.getRawFragment()==null&&identity(value)!=null;}catch(Exception e){return false;}}
    private static IOException invalid(){return new IOException("同期ファイルの形式が正しくありません。");}
}
