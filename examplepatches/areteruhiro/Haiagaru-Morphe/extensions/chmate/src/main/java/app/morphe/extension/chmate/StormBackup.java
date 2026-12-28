package app.morphe.extension.chmate;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.AtomicFile;
import io.realm.DynamicRealm;
import io.realm.DynamicRealmObject;
import io.realm.Realm;
import io.realm.RealmConfiguration;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.nio.charset.Charset;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Reads Shitaraba Storm's private backup copy and merges its native-format DAT files. */
final class StormBackup implements Closeable {
    private static final String REALM_FILE = "default.realm";
    private static final String STORM_SETTINGS = "settings/jp.everystorm.shitarabastorm_preferences.xml";
    private static final Pattern DATA_PATH = Pattern.compile("dat/([A-Za-z0-9][A-Za-z0-9_.-]{0,39})/([A-Za-z0-9_-]+(?:/[0-9]+)?)/([0-9]{9,10})[.](dat|json)");
    private static final Pattern BOARD_PATH = Pattern.compile("[A-Za-z0-9_-]+(?:/[0-9]+)?");
    private static final long MAX_REALM_BYTES = 256L * 1024 * 1024;
    static final long MAX_DAT_BYTES = 32L * 1024 * 1024;
    private static final Charset EUC_JP = Charset.forName("EUC-JP");
    private static final Charset MS932 = Charset.forName("MS932");
    private final File archive;
    private final Map<String, ThreadData> threads = new LinkedHashMap<>();
    private final Map<String, Integer> favoriteBoards = new LinkedHashMap<>();
    private final Set<String> registeredBoards = new LinkedHashSet<>();
    private final Map<String, String> boardCategories = new HashMap<>();
    private final Map<String, String> boardTitles = new LinkedHashMap<>();
    private static final Set<String> legacyBbs = new HashSet<>(Arrays.asList("shitaraba", "5ch.net", "sc", "open2ch", "machi"));
    private final Map<String, String> boardServers = new HashMap<>();
    private final List<NgData> ngRules = new ArrayList<>();
    private final List<JSONObject> advancedNg = new ArrayList<>();
    private final StormSavedData savedData = new StormSavedData();
    private int unsupportedRows;

    private static final class ThreadData {
        final String url;
        final String sourceKey;
        boolean extra;
        int state;
        String title = "";
        String datEntry;
        long opened, posted;
        int star, read, count, datCount;
        final Set<Integer> aa = new HashSet<>(), plain = new HashSet<>(), localNg = new HashSet<>(), writing = new HashSet<>();
        final Map<Integer, JSONArray> markedResponses = new HashMap<>();
        boolean numbered;

        ThreadData(String key, String url) { this.sourceKey = key; this.url = url; }
    }

    private static final class NgData {
        final String category, pattern, scope;
        final short flags;
        final long timestamp;
        NgData(String category, String pattern, String scope, short flags, long timestamp) {
            this.category=category;this.pattern=pattern;this.scope=scope;this.flags=flags;this.timestamp=timestamp;
        }
    }

    static boolean recognizes(File file) {
        try (ZipFile zip = new ZipFile(file)) {
            return zip.getEntry(REALM_FILE) != null && zip.getEntry(STORM_SETTINGS) != null;
        } catch (IOException ignored) { return false; }
    }

    private StormBackup(File archive) { this.archive = archive; }

    static StormBackup read(Context context, File archive) throws Exception {
        StormBackup backup = new StormBackup(archive);
        boolean success = false;
        try (ZipFile zip = new ZipFile(archive)) {
            backup.readRealm(context, zip);
            backup.readDat(zip);
            ZipEntry search = zip.getEntry("settings/search.xml");
            if (search != null && !search.isDirectory()) {
                if (search.getSize() < 0 || search.getSize() > 2 * 1024 * 1024)
                    throw new IOException("検索履歴が大きすぎます");
                try (InputStream input = zip.getInputStream(search)) { backup.savedData.readSearchHistory(input); }
            }
            if (backup.threads.isEmpty() && backup.favoriteBoards.isEmpty() && backup.registeredBoards.isEmpty() && backup.ngRules.isEmpty() && backup.advancedNg.isEmpty() && backup.savedData.isEmpty())
                throw new IOException("したらばの復元対象スレ・お気に入り板がありません");
            success = true;
            return backup;
        } finally { if (!success) backup.close(); }
    }

    private void readRealm(Context context, ZipFile zip) throws Exception {
        ZipEntry entry = zip.getEntry(REALM_FILE);
        if (entry == null || entry.isDirectory() || entry.getSize() <= 0 || entry.getSize() > MAX_REALM_BYTES)
            throw new IOException("したらばStormのデータベースがありません、またはサイズが不正です");
        File copy = File.createTempFile("storm-", ".realm", context.getCacheDir());
        try {
            try (InputStream in = zip.getInputStream(entry); FileOutputStream out = new FileOutputStream(copy)) {
                copyBounded(in, out, MAX_REALM_BYTES, entry.getSize());
            }
            // Realm may upgrade the format; it operates solely on this disposable local copy.
            Realm.init(context.getApplicationContext());
            RealmConfiguration config = new RealmConfiguration.Builder().directory(copy.getParentFile())
                    .name(copy.getName()).build();
            try (DynamicRealm realm = DynamicRealm.getInstance(config)) {
                if (!realm.getSchema().contains("ThreadEntity") || !realm.getSchema().contains("BoardEntity"))
                    throw new IOException("したらばStormのデータベース形式が対応していません");
                for (DynamicRealmObject row : realm.where("BoardEntity").findAll()) {
                    String bbs=row.getString("bbs"),path=row.getString("path"),server=row.getString("server");
                    int star=clamp(row.getLong("rating"),5);
                    boardServers.put(bbs+"/"+path,server);
                    String address=threadUrl(bbs,server,path,1790000000L);
                    if (!nativeCandidate(address)) continue;
                    String url=boardUrl(address);
                    boardTitles.put(url,text(row,"name"));
                    if(star>0)favoriteBoards.put(url,star);
                    if (row.getLong("order") == Integer.MAX_VALUE) {
                        registeredBoards.add(url);
                        boardCategories.put(url, text(row, "category"));
                    }
                }
                for (DynamicRealmObject row : realm.where("ThreadEntity").findAll()) {
                    String bbs=row.getString("bbs"),path=row.getString("path"),server=row.getString("server");
                    long id=row.getLong("created");
                    String address=threadUrl(bbs,server,path,id);
                    if (bbs == null || path == null || !BOARD_PATH.matcher(path).matches() || id < 100000000L || id > 9999999999L) {
                        unsupportedRows++; continue;
                    }
                    boardServers.put(bbs+"/"+path,server);
                    ThreadData thread=threads.computeIfAbsent(bbs+"/"+path+"/"+id, key->new ThreadData(key, address));
                    thread.extra = !legacyBbs.contains(bbs);
                    thread.state = row.getInt("state");
                    thread.title=text(row,"title");
                    thread.opened=date(row,"lastReadingTime");
                    thread.posted=date(row,"lastWriteTime");
                    thread.star=clamp(row.getLong("mark"),5);
                    thread.count=clamp(row.getLong("count"),1000000);
                    int acquired=clamp(row.getLong("acquisitionCount"),1000000);
                    int unread=clamp(row.getLong("unreadCount"),1000000);
                    thread.read=thread.opened>0?Math.max(0,Math.min(acquired,thread.count-unread)):0;
                    if(threads.size()>SikiSyncSnapshot.MAX_ROWS)throw new IOException("復元対象スレが多すぎます");
                }
                if (realm.getSchema().contains("NgEntity")) for (DynamicRealmObject row : realm.where("NgEntity").findAll()) {
                    String category = text(row, "target").toUpperCase(Locale.ROOT);
                    boolean nativeCategory = Arrays.asList("WORD", "ID", "NAME", "BE").contains(category);
                    boolean advanced = !nativeCategory || row.getBoolean("idAlso")
                            || row.getBoolean("slipAlso") || row.getBoolean("nameLegacy");
                    importNg(row, category, "word", advanced);
                }
                if (realm.getSchema().contains("NgThreadEntity")) for (DynamicRealmObject row : realm.where("NgThreadEntity").findAll())
                    importNg(row, "THREAD", "value", false);
                if(realm.getSchema().contains("FolderEntity"))for(DynamicRealmObject row:realm.where("FolderEntity").findAll())
                    savedData.addFolder(row);
                if(realm.getSchema().contains("ResponseEntity"))for(DynamicRealmObject row:realm.where("ResponseEntity").findAll()){
                    String url=threadUrl(row.getString("bbs"),row.getString("server"),row.getString("path"),row.getLong("created"));
                    if(url==null||!savedData.addResponse(row,url))unsupportedRows++;
                }
                if(realm.getSchema().contains("ThreadGroupEntity"))for(DynamicRealmObject row:realm.where("ThreadGroupEntity").findAll())
                    if(!savedData.addGroup(row, scopeBoard(context, text(row,"scope"))))unsupportedRows++;
            }
        } catch (io.realm.exceptions.RealmError error) {
            throw new IOException("したらばStormのデータベース形式を開けません。対応するバックアップか確認してください", error);
        } catch (LinkageError error) {
            throw new IOException("Stormバックアップの復元には追加ライブラリが必要です。MorpheのHaiagaru設定でhaiagaru-storm-realm-runtime.zipを選び、再パッチしてください", error);
        } finally {
            // The private temporary copy may have Realm lock/management sidecars.
            File parent = copy.getParentFile();
            File[] siblings = parent.listFiles((dir, name) -> name.equals(copy.getName()) || name.startsWith(copy.getName() + "."));
            if (siblings != null) for (File sibling : siblings) deleteTemporary(sibling);
        }
    }

    private static void deleteTemporary(File file) {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) for (File child : files) deleteTemporary(child);
        }
        file.delete();
    }

    private String scopeBoard(Context context, String scope) throws Exception {
        if (scope.isEmpty()) return null;
        if (!scope.startsWith("board://")) return null;
        String key = scope.substring(8).replaceFirst("/+$", "");
        int separator = key.indexOf('/');
        if (separator <= 0) return null;
        String address = threadUrl(key.substring(0, separator), boardServers.get(key),
                key.substring(separator + 1), 1790000000L);
        if (!nativeCandidate(address)) return null;
        try { return nativeName(context, RuntimeVersion.get(context), address); }
        catch (Exception unavailable) { return null; }
    }

    private void importNg(DynamicRealmObject row, String category, String field, boolean advanced) throws Exception {
        String scope = text(row, "scope");
        String pattern = text(row, field);
        if (pattern.isEmpty() || pattern.length() > 10000 || ngRules.size() + advancedNg.size() >= SikiSyncSnapshot.MAX_ROWS) {
            unsupportedRows++;
            return;
        }
        boolean regex = row.getBoolean("regex");
        if (regex) try { Pattern.compile(pattern); } catch (java.util.regex.PatternSyntaxException invalid) {
            unsupportedRows++;
            return;
        }
        boolean thread = category.equals("THREAD");
        boolean chain = !thread && row.getBoolean("chain");
        boolean hidden = !thread && row.getBoolean("transparent");
        String nativeScope = null;
        if (!scope.isEmpty()) {
            if (scope.startsWith("board://")) {
                String key = scope.substring(8).replaceFirst("/+$", "");
                int slash = key.indexOf('/');
                if (slash > 0) nativeScope = threadUrl(key.substring(0, slash), boardServers.get(key), key.substring(slash + 1), 1790000000L);
            }
            advanced |= !nativeCandidate(nativeScope);
        }
        boolean enabled = row.getBoolean("enable");
        long created = Math.max(0, row.getLong("createdAt"));
        if (advanced) {
            if (!Arrays.asList("WORD", "ID", "NAME", "BE", "SLIP", "TRIP", "LEVEL", "URL", "MAIL", "HOST", "THREAD").contains(category)
                    || !scope.matches("(?:(?:bbs|board|thread)://[A-Za-z0-9_./-]+)?")) {
                unsupportedRows++;
                return;
            }
            advancedNg.add(new JSONObject().put("id", row.getUUID("id").toString())
                    .put("scope", scope).put("target", category).put("word", pattern)
                    .put("label", thread ? "" : text(row, "label")).put("chain", chain).put("transparent", hidden)
                    .put("regex", regex).put("enable", enabled).put("createdAt", created)
                    .put("idAlso", !thread && row.getBoolean("idAlso")).put("slipAlso", !thread && row.getBoolean("slipAlso"))
                    .put("nameLegacy", !thread && row.getBoolean("nameLegacy")));
            return;
        }
        short flags = WacchoiSuffixNg.registrationFlags((short) 0, regex, enabled, chain, hidden);
        ngRules.add(new NgData(category, pattern, nativeScope, flags, created));
    }

    private void readDat(ZipFile zip) throws Exception {
        Enumeration<? extends ZipEntry> entries=zip.entries();
        Set<String> names=new HashSet<>();
        while(entries.hasMoreElements()){
            ZipEntry entry=entries.nextElement();
            Matcher match=DATA_PATH.matcher(entry.getName());
            if(!match.matches()||entry.isDirectory())continue;
            if(!names.add(entry.getName())||entry.getSize()<=0||entry.getSize()>MAX_DAT_BYTES)
                throw new IOException("本文ファイルが重複しているか、サイズが不正です");
            String bbs=match.group(1),path=match.group(2);
            long id=Long.parseLong(match.group(3));
            if (threads.size() >= SikiSyncSnapshot.MAX_ROWS && !threads.containsKey(bbs+"/"+path+"/"+id))
                throw new IOException("復元対象スレが多すぎます");
            String key=bbs+"/"+path+"/"+id;
            String url=threadUrl(bbs,boardServers.get(bbs+"/"+path),path,id);
            ThreadData thread=threads.get(key);
            if(thread==null){
                thread=new ThreadData(key, url);
                thread.extra = !legacyBbs.contains(bbs);
                threads.put(key,thread);
            }
            if("json".equals(match.group(4))){
                readMarks(zip,entry,thread);
                continue;
            }
            boolean numbered="shitaraba".equals(bbs)||"machi".equals(bbs);
            int last=0;
            Charset charset = "shitaraba".equals(bbs) ? EUC_JP : MS932;
            try (BufferedReader reader = thread.extra ? StormOfflineLogs.reader(zip.getInputStream(entry), charset)
                    : new BufferedReader(new InputStreamReader(zip.getInputStream(entry), charset))) {
                String line;
                while((line=reader.readLine())!=null){
                    String[] parts=line.split("<>",-1);
                    if (last == 0 && thread.extra && parts.length == 7 && parts[0].matches("[0-9]{1,7}"))
                        numbered = true;
                    if(parts.length!=(numbered?7:5))throw new IOException("本文形式が不正です");
                    int number=last+1;
                    if(numbered){
                        if(!parts[0].matches("[0-9]{1,7}"))throw new IOException("したらばのレス番号が不正です");
                        number=Integer.parseInt(parts[0]);
                    }
                    if(number<=last||number>1000000)throw new IOException("レス番号が不正です");
                    last=number;
                    int titleField=numbered?5:4;
                    if(thread.title.isEmpty()&&!parts[titleField].isEmpty())thread.title=parts[titleField];
                }
            }
            thread.numbered = numbered;
            thread.datEntry=entry.getName();
            thread.datCount=last;
            thread.count=Math.max(thread.count,last);
            if(threads.size()>SikiSyncSnapshot.MAX_ROWS)throw new IOException("復元対象スレが多すぎます");
        }
        for (ThreadData thread : threads.values()) importMarkedResponses(zip, thread);
    }

    private void readMarks(ZipFile zip,ZipEntry entry,ThreadData thread)throws Exception{
        if(entry.getSize()>512*1024)throw new IOException("レス個別設定が大きすぎます");
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try(InputStream in=zip.getInputStream(entry)){copyBounded(in,bytes,512*1024,entry.getSize());}
        JSONObject marks=new JSONObject(bytes.toString("UTF-8"));
        for(Iterator<String> keys=marks.keys();keys.hasNext();){
            String key=keys.next();
            if(!key.matches("[0-9]{1,7}")){unsupportedRows++;continue;}
            int number=Integer.parseInt(key);
            if(number<1||number>1000000){unsupportedRows++;continue;}
            JSONArray values=marks.getJSONArray(key);
            for(int i=0;i<values.length();i++){
                String value=values.getString(i);
                switch (value) {
                    case "AA": thread.aa.add(number); break;
                    case "Text": thread.plain.add(number); break;
                    case "LocalNG": thread.localNg.add(number); break;
                    case "Writing": thread.writing.add(number); break;
                    case "Bookmark":
                    case "Reply":
                    case "ThreadMaster":
                    case "DetectedAA":
                        JSONArray existing = thread.markedResponses.get(number);
                        if (existing == null) {
                            existing = new JSONArray();
                            thread.markedResponses.put(number, existing);
                        }
                        existing.put(value);
                        break;
                    default: unsupportedRows++;
                }
            }
        }
    }

    private void importMarkedResponses(ZipFile zip, ThreadData thread) throws Exception {
        if (thread.markedResponses.isEmpty() || thread.url == null) return;
        if (thread.datEntry == null) {
            unsupportedRows += thread.markedResponses.size();
            return;
        }
        Charset charset = thread.datEntry.startsWith("dat/shitaraba/") ? EUC_JP : MS932;
        int restored = 0, number = 0;
        InputStream input = zip.getInputStream(zip.getEntry(thread.datEntry));
        try (BufferedReader reader = thread.extra ? StormOfflineLogs.reader(input, charset)
                : new BufferedReader(new InputStreamReader(input, charset))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("<>", -1);
                int start = thread.numbered ? 1 : 0;
                number = thread.numbered ? Integer.parseInt(parts[0]) : number + 1;
                JSONArray marks = thread.markedResponses.get(number);
                if (marks == null) continue;
                String title = thread.title.isEmpty() ? thread.url : thread.title;
                savedData.addMarkedResponse(new ResponseArchiveEntry(thread.url + number, title,
                        number, parts[start], parts[start + 2], parts[start + 3], parts[start + 1]),
                        new JSONObject().put("marks", marks));
                restored++;
            }
        }
        unsupportedRows += thread.markedResponses.size() - restored;
    }

    String summary() {
        int dat=0,stars=0,marks=0,dropped=0;
        for(ThreadData thread:threads.values()){
            if(thread.datEntry!=null)dat++;
            if(thread.star>0)stars++;
            if(thread.state == 1 || thread.state == 2) dropped++;
            marks+=thread.aa.size()+thread.plain.size()+thread.localNg.size()+thread.writing.size()+thread.markedResponses.size();
        }
        return "したらばStormのバックアップを検出しました。\n\nスレ・閲覧履歴 "+threads.size()
                +"件\n本文ログ "+dat+"件（DAT落ち・削除状態 "+dropped+"件）\nお気に入りスレ "+stars+"件\nお気に入り板 "+favoriteBoards.size()
                +"件\n個別登録板 "+registeredBoards.size()+"件\nNG設定 "+(ngRules.size()+advancedNg.size())+"件\nレス個別設定 "+marks+"件"+savedData.summary()
                +"\n\n履歴・お気に入り・既読位置・NGをChMate標準一覧に追加します。本文は新規追加または既存内容と一致する場合に追記します。"
                +(unsupportedRows==0?"":"\n変換できない条件・掲示板など "+unsupportedRows+"件は読み込みません。");
    }

    synchronized int apply(Context context) throws Exception {
        File recoveryDir = new File(context.getFilesDir(), "haiagaru-sync-recovery");
        if (!recoveryDir.isDirectory() && !recoveryDir.mkdirs()) throw new IOException("復元前の退避領域を作成できません");
        File recovery = HaiagaruBackupArchive.capture(context, HaiagaruSyncSnapshot.BOOKMARKS | (ngRules.isEmpty()?0:HaiagaruSyncSnapshot.NG) | (advancedNg.isEmpty()?0:HaiagaruSyncSnapshot.SETTINGS) | savedData.backupFlags());
        if (!recovery.renameTo(new File(recoveryDir, "before-storm-" + UUID.randomUUID() + ".zip"))) {
            recovery.delete();
            throw new IOException("復元前の履歴を退避できません");
        }

        List<SikiSyncSnapshot.Entry> entries = new ArrayList<>();
        Map<String, SikiSyncSnapshot.Details> details = new HashMap<>();
        for (ThreadData row : threads.values()) {
            if (!nativeCandidate(row.url)) continue;
            SikiSyncSnapshot.Entry thread = new SikiSyncSnapshot.Entry(row.url, row.title, row.opened,
                    row.star, row.read, row.opened);
            entries.add(thread);
            details.put(SikiSyncSnapshot.identity(row.url), new SikiSyncSnapshot.Details(thread, row.count, row.posted));
        }
        SikiSyncSnapshot.apply(context, entries, false, details);
        Map<String, Integer> includedBoards = new LinkedHashMap<>(favoriteBoards);
        for (String board : registeredBoards) if (!includedBoards.containsKey(board)) includedBoards.put(board, 0);
        if (!includedBoards.isEmpty()) SikiSyncSnapshot.boardFavorites(context, includedBoards);

        String version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        File datDir = new File(HaiagaruSyncSnapshot.externalRoot(context), "dat");
        if (!datDir.isDirectory() && !datDir.mkdirs()) throw new IOException("本文ログの保存先を作成できません");
        int restored = 0;
        try (ZipFile zip = new ZipFile(archive);
             SQLiteDatabase db = SQLiteDatabase.openDatabase(context.getDatabasePath("roidon.sqlite").getPath(), null, SQLiteDatabase.OPEN_READWRITE)) {
            boolean hasServerResponseCount = false;
            try (Cursor columns = db.rawQuery("PRAGMA table_info(bookmarks)", null)) {
                while (columns.moveToNext()) {
                    if ("server_res_count".equals(columns.getString(1))) {
                        hasServerResponseCount = true;
                        break;
                    }
                }
            }
            for (ThreadData row : threads.values()) {
                if (row.extra || row.state != 0 || !nativeCandidate(row.url)) {
                    File target = StormOfflineLogs.save(context, row.sourceKey, row.url, row.title, row.state,
                            row.opened, row.star, row.read, row.count, row.datCount, row.numbered,
                            row.aa, row.plain, row.writing, row.localNg, row.markedResponses);
                    if (row.datEntry != null) {
                        ZipEntry entry = zip.getEntry(row.datEntry);
                        if (!target.isFile() || target.length() == 0
                                || entry.getSize() > target.length() && isPrefix(target, zip, entry))
                            restoreDat(target, zip, entry);
                    }
                }
                if (!nativeCandidate(row.url)) { restored++; continue; }
                String nativeName;
                try { nativeName = nativeName(context, version, row.url); }
                catch (Exception unavailable) { if (row.extra) { restored++; continue; } throw unavailable; }
                String threadPath = row.url.substring(0,row.url.length()-1);
                long id = Long.parseLong(threadPath.substring(threadPath.lastIndexOf('/')+1));
                String[] key = {nativeName, Long.toString(id)};
                try (Cursor check = db.rawQuery("SELECT b.access,d.server FROM bookmarks b LEFT JOIN boards d ON b.name=d.name "
                        + "WHERE b.name=? AND b.created=?", key)) {
                    if (!check.moveToFirst()) { if (row.extra) restored++; continue; }
                    if (row.extra) {
                        String resolved;
                        try { resolved = RefreshTargetHistory.url(context, version, nativeName, id, check.getString(1)); }
                        catch (Exception unavailable) { restored++; continue; }
                        if (!Objects.equals(SikiSyncSnapshot.identity(row.url), SikiSyncSnapshot.identity(resolved))) {
                            restored++;
                            continue;
                        }
                    }
                    if ((row.state == 1 || row.state == 2) && check.getLong(0) <= row.opened)
                        db.execSQL("UPDATE bookmarks SET state=COALESCE(state,0)|1 WHERE name=? AND created=?", key);
                }
                if(row.datEntry!=null){
                    File target=new File(datDir,nativeName+"_"+id+".dat");
                    ZipEntry entry=zip.getEntry(row.datEntry);
                    if(!target.isFile()||target.length()==0||entry.getSize()>target.length()&&isPrefix(target,zip,entry)){
                        restoreDat(target,zip,entry);
                    }
                    ContentValues values=new ContentValues();
                    values.put("res_count",row.datCount);
                    if (hasServerResponseCount) {
                        try (Cursor current = db.rawQuery("SELECT COALESCE(server_res_count,0) FROM bookmarks WHERE name=? AND created=?", key)) {
                            if (current.moveToFirst())
                                values.put("server_res_count", Math.max(current.getInt(0), row.count));
                        }
                    }
                    db.update("bookmarks",values,"name=? AND created=?",key);
                }
                if(!row.aa.isEmpty())ThreadWatchOwnPosts.setFlags(context,nativeName,Long.toString(id),row.aa,6,2,true);
                if(!row.localNg.isEmpty())ThreadWatchOwnPosts.setFlags(context,nativeName,Long.toString(id),row.localNg,8,8,true);
                if(!row.plain.isEmpty())ThreadWatchOwnPosts.setFlags(context,nativeName,Long.toString(id),row.plain,6,4,true);
                ThreadWatchOwnPosts.mark(context, nativeName, Long.toString(id), row.writing);
                restored++;
            }
            // Update display names only for boards actually imported.
            Set<String> relevantBoards=new HashSet<>(includedBoards.keySet());
            for(ThreadData row:threads.values())if(nativeCandidate(row.url))relevantBoards.add(boardUrl(row.url));
            for(String url:relevantBoards){
                String title=boardTitles.get(url);
                if(title==null||title.isEmpty())continue;
                java.net.URI address=java.net.URI.create(url);
                String path=address.getPath().substring(1,address.getPath().length()-1);
                String endpoint=path.contains("/")||"machi.to".equals(address.getHost())?"/bbs/read.cgi/":"/test/read.cgi/";
                String name;
                try { name = nativeName(context,version,"https://"+address.getHost()+endpoint+path+"/1790000000/"); }
                catch (Exception unavailable) { continue; }
                ContentValues values=new ContentValues();values.put("title",title);
                db.update("boards",values,"name=? AND (title IS NULL OR title='' OR title=?)",new String[]{name,path});
                String category = boardCategories.get(url);
                if (category != null && !category.isEmpty()) {
                    ContentValues grouping = new ContentValues();
                    grouping.put("category", category);
                    db.update("boards", grouping, "name=? AND category=?", new String[]{name, "同期"});
                }
            }
        }
        applyNg(context,version);
        StormNg.merge(context, advancedNg);
        savedData.apply(context);
        if (restored == 0 && !threads.isEmpty()) throw new IOException("ChMate標準履歴に登録できるスレがありません");
        return restored;
    }

    private static String nativeName(Context context, String version, String url) throws Exception {
        Class<?> type = Class.forName("jp.syoboi.a2chMate.client.BBSUrlInfo", false, context.getClassLoader());
        Object info = type.getMethod(version.contains("191") || version.contains("226") ? "c" : "d", String.class)
                .invoke(null, url);
        if (info == null) throw new IOException("したらばの板IDを変換できません");
        String name = RefreshTargets.nativeBoard(info, version).toString();
        if (name.isEmpty() || name.contains("/") || name.contains("\\"))
            throw new IOException("したらばの板IDが不正です");
        return name;
    }

    private void applyNg(Context context,String version)throws Exception{
        Map<String,List<NgData>> byCategory=new LinkedHashMap<>();
        for(NgData rule:ngRules)byCategory.computeIfAbsent(rule.category,k->new ArrayList<>()).add(rule);
        for(Map.Entry<String,List<NgData>> group:byCategory.entrySet()){
            NativeNgStore store=new NativeNgStore(context,group.getKey());
            List<NativeNgStore.Entry> current=store.entries();
            List<Object> updated=new ArrayList<>();
            Set<String> keys=new HashSet<>();
            for(NativeNgStore.Entry row:current){
                updated.add(row.nativeItem);keys.add(ngKey(row.pattern,row.board,row.flags));
            }
            for(NgData rule:group.getValue()){
                String board=rule.scope==null?null:nativeName(context,version,rule.scope);
                if(keys.add(ngKey(rule.pattern,board,rule.flags)))
                    updated.add(store.item(rule.pattern,rule.flags,rule.timestamp,board));
            }
            if(updated.size()!=current.size())store.replace(current,updated);
        }
    }

    private static String ngKey(String pattern,String scope,short flags){return pattern+Character.toString(0)+scope+Character.toString(0)+flags;}

    /** Only extend a byte-identical existing prefix, preserving locally modified or newer logs. */
    private static boolean isPrefix(File target,ZipFile zip,ZipEntry entry)throws IOException{
        try(InputStream current=new BufferedInputStream(new FileInputStream(target));
            InputStream incoming=new BufferedInputStream(zip.getInputStream(entry))){
            int next;
            while((next=current.read())!=-1)if(incoming.read()!=next)return false;
            return true;
        }
    }

    private static void restoreDat(File target,ZipFile zip,ZipEntry entry)throws IOException{
        AtomicFile atomic=new AtomicFile(target);
        FileOutputStream out=atomic.startWrite();
        try{
            try(InputStream in=zip.getInputStream(entry)){copyBounded(in,out,MAX_DAT_BYTES,entry.getSize());}
            atomic.finishWrite(out);out=null;
            if(entry.getTime()>0)target.setLastModified(entry.getTime());
        }finally{if(out!=null)atomic.failWrite(out);}
    }

    private static String threadUrl(String bbs,String server,String path,long id){
        if(path==null||!BOARD_PATH.matcher(path).matches()||id<100000000L||id>9999999999L)return null;
        if("shitaraba".equals(bbs)&&path.contains("/"))
            return "https://jbbs.shitaraba.net/bbs/read.cgi/"+path+"/"+id+"/";
        if(path.contains("/")||server==null)return null;
        String endpoint="/test/read.cgi/";
        switch(bbs){
            case "bbspink": if(!server.matches("[A-Za-z0-9-]+[.]bbspink[.]com"))return null;break;
            case "5ch.net": if(!server.matches("[A-Za-z0-9-]+[.]5ch[.](?:net|io)"))return null;break;
            case "sc": if(!server.matches("[A-Za-z0-9-]+[.]2ch[.]sc"))return null;break;
            case "open2ch": if(!server.matches("[A-Za-z0-9-]+[.]open2ch[.]net"))return null;break;
            case "machi": if(!server.matches("(?:[A-Za-z0-9-]+[.])?machi[.]to"))return null;endpoint="/bbs/read.cgi/";break;
            default: break;
        }
        return SikiSyncSnapshot.canonicalUrl("https://"+server+endpoint+path+"/"+id+"/");
    }

    private static boolean nativeCandidate(String url) {
        return url != null && SikiSyncSnapshot.nativeRegistrationHost(java.net.URI.create(url).getHost());
    }

    private static String boardUrl(String thread){
        return thread.replace("/bbs/read.cgi/","/").replace("/test/read.cgi/","/").replaceFirst("[0-9]+/$","");
    }

    private static String text(DynamicRealmObject row, String key) {
        String value = row.getString(key);
        return value == null ? "" : value;
    }

    private static long date(DynamicRealmObject row, String key) {
        java.util.Date date = row.getDate(key);
        return date == null ? 0 : Math.max(0, date.getTime());
    }

    private static int clamp(long value, int max) { return (int)Math.max(0, Math.min(max, value)); }

    private static void copyBounded(InputStream input, OutputStream output, long limit, long expected) throws IOException {
        byte[] buffer = new byte[65536];
        long total = 0;
        int read;
        while ((read = input.read(buffer)) != -1) {
            if ((total += read) > limit) throw new IOException("したらばStormのファイルサイズが上限を超えています");
            output.write(buffer, 0, read);
        }
        if (total != expected) throw new IOException("したらばStormのバックアップが途中で切れています");
    }

    @Override public void close() { archive.delete(); }
}
