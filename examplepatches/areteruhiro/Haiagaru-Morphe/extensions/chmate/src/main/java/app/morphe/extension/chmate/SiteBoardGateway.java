package app.morphe.extension.chmate;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.CookieManager;
import java.io.*;
import java.net.*;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;
import org.json.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

/** Opt-in loopback transport for ChMate's standard subject/DAT/posting reader. */
public final class SiteBoardGateway {
    static final String PREFS="haiagaru.site-boards";
    static final String BLOCK_BAKUSAI_COOKIES="blockBakusaiCookies";
    static final String EXTEND_BAKUSAI_LIST_TIMEOUT = "extendBakusaiListTimeout";
    static final String EXTEND_BAKUSAI_THREAD_TIMEOUT = "extendBakusaiThreadTimeout";
    static final String BAKUSAI_THREAD_TIMEOUT_SECONDS = "bakusaiThreadTimeoutSeconds";
    static final int MAX_BAKUSAI_THREAD_TIMEOUT_SECONDS = 600;
    static final String BAKUSAI_PARTIAL_PREVIEW = "bakusaiPartialResponsePreview";
    static final String CACHE_BAKUSAI_THREAD_PAGES = "cacheBakusaiThreadPages";
    static final String NOTIFY_BAKUSAI_THREAD_FETCH = "notifyBakusaiThreadFetch";
    static final String BACKGROUND_BAKUSAI_THREAD_FETCH = "backgroundBakusaiThreadFetch";
    static final String PACE_BAKUSAI_LIST = "paceBakusaiList";
    static final boolean BAKUSAI_LIST_PACING_DEFAULT = false;
    static final String BAKUSAI_LIST_INTERVAL = "bakusaiListIntervalMs";
    static final int MAX_BAKUSAI_LIST_INTERVAL = 10_000;

    int bakusaiListInterval() {
        if (!prefs.getBoolean(PACE_BAKUSAI_LIST, BAKUSAI_LIST_PACING_DEFAULT)) return 0;
        return configuredBakusaiListInterval();
    }

    int configuredBakusaiListInterval() {
        return Math.max(1, Math.min(MAX_BAKUSAI_LIST_INTERVAL,
                prefs.getInt(BAKUSAI_LIST_INTERVAL, BAKUSAI_READ_INTERVAL_MS)));
    }
    int configuredBakusaiThreadTimeoutSeconds() {
        return Math.max(1, Math.min(MAX_BAKUSAI_THREAD_TIMEOUT_SECONDS,
                prefs.getInt(BAKUSAI_THREAD_TIMEOUT_SECONDS, BAKUSAI_READ_TIMEOUT_MS / 1000)));
    }
    static boolean backupSetting(String key){
        return "enabled".equals(key)||"boards".equals(key)||BLOCK_BAKUSAI_COOKIES.equals(key)||EXTEND_BAKUSAI_LIST_TIMEOUT.equals(key)||EXTEND_BAKUSAI_THREAD_TIMEOUT.equals(key)||BAKUSAI_THREAD_TIMEOUT_SECONDS.equals(key)||BAKUSAI_PARTIAL_PREVIEW.equals(key)||CACHE_BAKUSAI_THREAD_PAGES.equals(key)||NOTIFY_BAKUSAI_THREAD_FETCH.equals(key)||BACKGROUND_BAKUSAI_THREAD_FETCH.equals(key)||PACE_BAKUSAI_LIST.equals(key)||BAKUSAI_LIST_INTERVAL.equals(key)||key.startsWith("boardEnabled:")||key.startsWith("listLimit:")||key.startsWith("cookies:")
            ||key.startsWith("bbs.haiagaru_")&&key.endsWith(".enable");
    }
    static final String KEY_PATTERN="h(?:[bfat])?[a-f0-9]{32}";
    private static final Pattern SAVED_BOARD_KEY = Pattern.compile(KEY_PATTERN);
    private static final Pattern SITE_THREAD_ID = Pattern.compile("[1-9][0-9]{0,11}");
    private static final Pattern ANIMANCH_CATEGORY = Pattern.compile("/category[1-9][0-9]{0,3}/");

    private static final class RoutePatterns {
        private static final Pattern CHARSET=Pattern.compile("(?i)charset\\s*=\\s*[\"']?([A-Za-z0-9_-]+)");
        private static final Pattern LOCAL_THREAD=Pattern.compile("/test/read\\.cgi/("+KEY_PATTERN+")/([0-9]{1,12})/([0-9ln-]*)");
        private static final Pattern OPEN_THREAD=Pattern.compile("/test/read\\.cgi/("+KEY_PATTERN+")/([0-9]{1,12})(?:/([0-9ln-]*))?");
        private static final Pattern ATTACH_THREAD=Pattern.compile("/test/read\\.cgi/("+KEY_PATTERN+")/([0-9]{1,12})/(?:[0-9ln-]*)?");
        private static final Pattern LOCAL_BOARD=Pattern.compile("/("+KEY_PATTERN+")/");
        private static final Pattern MEDIA_PATH=Pattern.compile("/m/("+KEY_PATTERN+")/((?:arc/)?img)/([1-9][0-9]{0,11})/([1-9][0-9]{0,11})\\.jpg");
        private static final Pattern STORED_MEDIA=Pattern.compile("/m/([a-f0-9]{64})\\.jpg");
        private static final Pattern BOARD_ROUTE=Pattern.compile("/("+KEY_PATTERN+")/(subject\\.txt|SETTING\\.TXT|dat/([0-9]{1,12})\\.dat)");
        private static final Pattern MENU_CATALOGUE=Pattern.compile("/haiagaru-menu-(edge|bakusai|futaba|animanch|tanuki|2ch2)/");
        private static final Pattern QUOTE_REFERENCE=Pattern.compile(">>[1-9][0-9]{0,5}");
    }
    private static volatile SiteBoardGateway instance;
    private static FutureTask<SavedBoards> boardPreload;
    static final int BAKUSAI_READ_INTERVAL_MS = 2500;
    static final int BAKUSAI_READ_TIMEOUT_MS = 120_000;
    private static final int BAKUSAI_THREAD_RESPONSE_GRACE_MS = 30_000;
    private static final int DEFAULT_UPSTREAM_READ_TIMEOUT_MS = 15_000;
    private static final int EXTENDED_BAKUSAI_UPSTREAM_READ_TIMEOUT_MS = 30_000;
    private static final long BAKUSAI_PAGINATION_BUDGET_MS = 90_000;
    final SharedPreferences prefs;final Transport transport;
    final Map<String,SiteBoardProtocol.Board> boards;
    final BakusaiBoardPages bakusaiBoardPages = new BakusaiBoardPages();
    final Map<String,String> names;
    final Map<String,String> folders;
    private final Map<String,String> newsSources=Collections.synchronizedMap(new LinkedHashMap<>());
    private final LinkedHashMap<String,String> rankingSources=new LinkedHashMap<>();
    private final Map<String,String> animanchCategories=Collections.synchronizedMap(new LinkedHashMap<String,String>(256,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<String,String> e){return size()>4096;}
    });
    private volatile boolean animanchCategoriesLoaded;
    private final Map<String,Pattern> sitePatterns=new HashMap<>();
    private final Map<String,String> images=Collections.synchronizedMap(new LinkedHashMap<String,String>(64,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<String,String> e){return size()>2048;}
    });
    private final Map<String,String> previewSources=Collections.synchronizedMap(new LinkedHashMap<String,String>(64,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<String,String> e){return size()>256;}
    });
    private final android.util.LruCache<String,Map<Integer,AnimanchAction>> animanchActions = new android.util.LruCache<>(16);
    private final Set<String> animanchVotesInFlight = ConcurrentHashMap.newKeySet();
    private final Set<String> posting=ConcurrentHashMap.newKeySet();
    private final Set<Socket> clients=ConcurrentHashMap.newKeySet();
    private final Map<String,Long> sent=new ConcurrentHashMap<>();
    private final Map<String,PendingImage> attachments=new ConcurrentHashMap<>();
    private final Map<String,Confirmation> confirmations=new ConcurrentHashMap<>();
    private static final class PendingImage {final SitePostProtocol.Image image;final long created;PendingImage(SitePostProtocol.Image image){this.image=image;created=android.os.SystemClock.elapsedRealtime();}}
    private static final class Confirmation {final SitePostProtocol.Plan plan;final String alias;final long created;Confirmation(SitePostProtocol.Plan plan,String alias){this.plan=plan;this.alias=alias;created=android.os.SystemClock.elapsedRealtime();}}
    private ServerSocket socket;private ExecutorService workers;private volatile int port;
    private boolean settingNativeFlags;
    private String imageBoardKey;
    private final SharedPreferences.OnSharedPreferenceChangeListener nativeFlags=this::nativeFlagChanged;
    private void nativeFlagChanged(SharedPreferences preferences,String key){
        // Android delivers background commits on the main thread after the write guard ends.
        // Only the visible site switches are activation events. Legacy board flags are
        // retained as data, but registration/migration must never activate a different site.
        if(key==null||settingNativeFlags||!key.startsWith("bbs.haiagaru_site_")||!key.endsWith(".enable"))return;
        synchronized(this){String kind=key.substring("bbs.haiagaru_site_".length(),key.length()-".enable".length());boolean value=prefs.getBoolean(key,false);
            if(!Arrays.asList(SiteBoardMenuProtocol.KINDS).contains(kind))return;
            if(!value)for(Map.Entry<String,SiteBoardProtocol.Board> row:boards.entrySet())if(row.getValue().kind.equals(kind))clearPending(row.getKey());
            boolean any=false;for(String otherKind:SiteBoardMenuProtocol.KINDS)any|=siteEnabled(otherKind);
            prefs.edit().putBoolean("enabled",any).commit();try{if(any)start();else stop();}catch(IOException failure){android.util.Log.w("Haiagaru","Native board activation unavailable",failure);}
        }
    }
    private void clearPending(String key){attachments.keySet().removeIf(k->k.startsWith(key+":"));confirmations.entrySet().removeIf(e->e.getValue().alias.equals(key));}
    interface Transport {
        Response get(String url)throws IOException;
        default Response get(String url, BakusaiReadProgress progress) throws IOException {
            return get(url);
        }
        Response post(SitePostProtocol.Plan plan,String target)throws IOException;
        default Response getThumbnail(Context context,String address)throws IOException{
            return ThumbnailRequestPacing.fetch(context,address,gate->{
                Response response=get(address);
                if(gate!=null)gate.check(response.status,response.retryAfter);
                return response;
            });
        }
        default Response getOpeningThumbnail(Context context,SiteBoardProtocol.Board board,String id)throws IOException{
            Response response=getThumbnail(context,board.threadUrl(id));
            if(response.status!=200)return response;
            String html=OpeningPostHtml.read(new ByteArrayInputStream(response.bytes),response.type,board.threadUrl(id),
                    board.kind,id,prefix->openingHasMedia(board,id,prefix));
            return new Response(200,html.getBytes("UTF-8"),"text/html; charset=UTF-8",null,response.retryAfter);
        }
    }
    static final class Response {
        final int status;final byte[] bytes;final String type,location,retryAfter;
        Response(int status,byte[] bytes,String type,String location){
            this(status,bytes,type,location,null);
        }
        Response(int status,byte[] bytes,String type,String location,String retryAfter){
            this.status=status;this.bytes=bytes;this.type=type;this.location=location;this.retryAfter=retryAfter;
        }
        String text()throws IOException{
            return text(false);
        }
        String text(boolean tanukiReplies)throws IOException{
            String charset="UTF-8";Matcher header=RoutePatterns.CHARSET.matcher(type);
            if(header.find())charset=header.group(1);else{
                Matcher meta=RoutePatterns.CHARSET.matcher(new String(bytes,0,Math.min(bytes.length,8192),"ISO-8859-1"));
                if(meta.find())charset=meta.group(1);
            }
            if(charset.equalsIgnoreCase("Shift_JIS"))charset="windows-31j";
            Charset encoding;
            try{encoding=Charset.forName(charset);}catch(IllegalArgumentException unsupported){throw new IOException("未対応の文字コードです",unsupported);}
            return tanukiReplies ? TanukiProtocol.decodeReplies(bytes,encoding) : new String(bytes,encoding);
        }
    }
    static synchronized void preloadBoards(SharedPreferences prefs) {
        if (instance != null || boardPreload != null) return;
        FutureTask<SavedBoards> task = new FutureTask<>(() -> readSavedBoards(prefs.getString("boards", "[]")));
        Thread thread = new Thread(task, "Haiagaru-board-startup");
        thread.setDaemon(true);
        thread.start();
        boardPreload = task;
    }

    static synchronized void initialize(Context context){
        if(instance!=null)return;
        FutureTask<SavedBoards> pending = boardPreload;
        boardPreload = null;
        instance=new SiteBoardGateway(context.getSharedPreferences(PREFS,0),null,pending);
        instance.repairNativeGamesBoardTitle(context);
        if(instance.enabled())try{instance.start();}catch(IOException failure){android.util.Log.w("Haiagaru","Site board gateway unavailable");}
    }
    static synchronized SiteBoardGateway get(Context context){initialize(context);return instance;}
    SiteBoardGateway(SharedPreferences prefs,Transport supplied){
        this(prefs, supplied, null);
    }

    private SiteBoardGateway(SharedPreferences prefs, Transport supplied, FutureTask<SavedBoards> pending) {
        this.prefs=prefs;transport=supplied==null?new HttpTransport():supplied;
        try{JSONObject saved=new JSONObject(prefs.getString("yamiSources","{}"));Iterator<String> ids=saved.keys();while(ids.hasNext()&&newsSources.size()<256){String id=ids.next(),url=saved.getString(id);if(id.equals(SiteBoardProtocol.address(url).thread))newsSources.put(id,url);}}catch(Exception invalid){android.util.Log.w("Haiagaru","Saved news sources unavailable");}
        SavedBoards savedBoards = restoreBoards(prefs, pending);
        boards = savedBoards.boards;
        names = savedBoards.names;
        folders = savedBoards.folders;
        try{JSONObject saved=new JSONObject(prefs.getString("futabaRankingSources","{}"));Iterator<String> ids=saved.keys();
            while(ids.hasNext()&&rankingSources.size()<600){String id=ids.next(),url=saved.getString(id);SiteBoardProtocol.Board source=SiteBoardProtocol.address(url);
                if(source.kind.equals("futaba")&&source.thread!=null&&id.equals(SiteThreadIds.source(id)))rankingSources.put(id,url);}
        }catch(Exception ignored){}
        SharedPreferences.Editor migration=prefs.edit();boolean changed=false;
        if (!boards.isEmpty()) {
            // One snapshot avoids taking the SharedPreferences lock for each saved board.
            Map<String, ?> savedFlags = prefs.getAll();
            for (String key : boards.keySet()) {
                String nativeKey = nativeFlag(key);
                String legacyKey = "boardEnabled:" + key;
                if (savedFlags.containsKey(nativeKey)
                        || (key.length() != 33 && !savedFlags.containsKey(legacyKey))) continue;
                if (prefs.contains(nativeKey)) continue;
                migration.putBoolean(nativeKey, enabled() && prefs.getBoolean(legacyKey, true));
                changed = true;
            }
        }
        boolean enableNewSites=false;
        boolean explicitlyDisabled=prefs.contains("enabled")&&!enabled();
        for(String kind:SiteBoardMenuProtocol.KINDS)if(!prefs.contains(siteFlag(kind))){
            boolean initial=!explicitlyDisabled&&!TanukiProtocol.KIND.equals(kind);
            migration.putBoolean(siteFlag(kind),initial);enableNewSites|=initial;changed=true;
        }
        // The per-site options are the new opt-in boundary. Seed the transport too
        // when introducing their initial-on defaults; preserve all saved site OFFs.
        if(enableNewSites&&!enabled()){migration.putBoolean("enabled",true);changed=true;}
        if(changed)migration.commit();
        port=prefs.getInt("port",0);prefs.registerOnSharedPreferenceChangeListener(nativeFlags);
    }

    private static final class SavedBoards {
        final String source;
        final Map<String, SiteBoardProtocol.Board> boards = new ConcurrentHashMap<>();
        final Map<String, String> names = new ConcurrentHashMap<>();
        final Map<String, String> folders = new ConcurrentHashMap<>();
        boolean incomplete;

        SavedBoards(String source) { this.source = source; }
    }

    private static SavedBoards restoreBoards(SharedPreferences prefs, FutureTask<SavedBoards> pending) {
        final String stored;
        try {
            stored = prefs.getString("boards", "[]");
        } catch (ClassCastException invalid) {
            android.util.Log.w("Haiagaru", "Saved site board list unavailable");
            return new SavedBoards(null);
        }
        SavedBoards restored = null;
        if (pending != null) {
            try {
                SavedBoards prepared = pending.get();
                // Package migration may have replaced a saved title or folder after preload.
                if (Objects.equals(prepared.source, stored)) restored = prepared;
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } catch (ExecutionException ignored) {
                // Startup can recover through the ordinary parser.
            }
        }
        if (restored == null) restored = readSavedBoards(stored);
        if (restored.incomplete) android.util.Log.w("Haiagaru", "Saved site board list unavailable");
        return restored;
    }

    private static SavedBoards readSavedBoards(String stored) {
        SavedBoards result = new SavedBoards(stored);
        try (android.util.JsonReader reader = new android.util.JsonReader(new java.io.StringReader(stored))) {
            reader.beginArray();
            while (reader.hasNext()) {
                String key = null, url = null, name = null, folder = null;
                reader.beginObject();
                while (reader.hasNext()) {
                    String field = reader.nextName();
                    switch (field) {
                        case "key": key = readBoardString(reader); break;
                        case "url": url = readBoardString(reader); break;
                        case "name": name = readBoardString(reader); break;
                        case "folder": folder = readBoardString(reader); break;
                        default: reader.skipValue(); break;
                    }
                }
                reader.endObject();
                if (key == null || url == null) throw new IOException("Missing saved board fields");
                restoreBoard(result, key, url, name, folder);
            }
            reader.endArray();
            if (reader.peek() != android.util.JsonToken.END_DOCUMENT)
                throw new IOException("Trailing saved board data");
            return result;
        } catch (IOException | RuntimeException legacyFormat) {
            // Older imports can use values accepted by JSONObject but not the generated format.
            result = new SavedBoards(stored);
        }
        try {
            JSONArray saved = new JSONArray(stored);
            for (int index = 0; index < saved.length(); index++) {
                JSONObject row = saved.getJSONObject(index);
                String key = row.getString("key");
                if (!SAVED_BOARD_KEY.matcher(key).matches()) continue;
                restoreBoard(result, key, row.getString("url"), row.optString("name", null), row.optString("folder", null));
            }
        } catch (Exception invalid) {
            result.incomplete = true;
        }
        return result;
    }

    private static String readBoardString(android.util.JsonReader reader) throws IOException {
        if (reader.peek() != android.util.JsonToken.STRING) throw new IOException("Non-string board field");
        return reader.nextString();
    }

    private static void restoreBoard(SavedBoards result, String key, String url, String name, String folder) {
        if (!SAVED_BOARD_KEY.matcher(key).matches()) return;
        try {
            SiteBoardProtocol.Board board = SiteBoardProtocol.savedBoardAddress(url);
            result.boards.put(key, board);
            result.names.put(key, boardName(board, name == null ? "追加掲示板" : name));
            result.folders.put(key, folder == null ? SiteBoardMenuProtocol.title(board.kind) : folder);
        } catch (IOException invalid) {
            // Unsupported addresses were skipped by previous versions too.
        }
    }

    private static boolean isAnimanchGamesBoard(SiteBoardProtocol.Board board) {
        return board.kind.equals("animanch") && board.path.equals("/category32/");
    }

    private static String boardName(SiteBoardProtocol.Board board, String name) {
        if(!SiteBoardProtocol.futabaTag(board).isEmpty()){
            if(name.isEmpty()||name.equals(board.host)||name.equals(board.host+"/"+board.path+"/")||name.equals("追加掲示板")||name.startsWith("http")||name.equals("ふたば "+board.host))
                name="二次元裏";
            return SiteBoardProtocol.futabaTitle(board,name);
        }
        if (board.kind.equals("animanch") && board.path.equals("/") &&
                (name.isEmpty() || name.equals(board.host) || name.equals("追加掲示板") || name.startsWith(AnimanchProtocol.ORIGIN))) return "あにまん";
        if (isAnimanchGamesBoard(board) && (name.isEmpty() || name.equals(board.host)
                || name.equals("追加掲示板"))) return "家庭用ゲーム";
        return name.isEmpty() ? board.host : name;
    }

    private void repairNativeGamesBoardTitle(Context context) {
        if (port == 0) return;
        java.io.File file = context.getDatabasePath("roidon.sqlite");
        if (!file.isFile()) return;
        String server = "127.0.0.1:" + port;
        boolean reuse = FeatureSwitches.prefs(context).getBoolean(ExpertSettings.BOARD_DB, true);
        android.database.sqlite.SQLiteDatabase db = null;
        try {
            for (Map.Entry<String, SiteBoardProtocol.Board> entry : boards.entrySet()) {
                if (!isAnimanchGamesBoard(entry.getValue())&&SiteBoardProtocol.futabaTag(entry.getValue()).isEmpty()) continue;
                String key = entry.getKey();
                String title = names.get(key);
                if (title == null) continue;
                android.content.ContentValues values = new android.content.ContentValues();
                values.put("title", title);
                try {
                    if (db == null) db = android.database.sqlite.SQLiteDatabase.openDatabase(
                            file.getPath(), null, android.database.sqlite.SQLiteDatabase.OPEN_READWRITE);
                    db.update("boards", values, "server=? AND name IN (?,?) AND (title IN (?,?,?) OR title LIKE 'http%')",
                            new String[]{server, android.net.Uri.encode(server + "/" + key), key,
                                    entry.getValue().host, "", "追加掲示板"});
                    SiteBoardProtocol.Board source=entry.getValue();
                    if(!SiteBoardProtocol.futabaTag(source).isEmpty())
                        db.update("boards",values,"server=? AND name IN (?,?) AND (title IN (?,?,?,?) OR title LIKE 'http%')",
                                new String[]{source.host,android.net.Uri.encode(source.host+"/"+source.path),source.path,
                                        source.host,"","追加掲示板",source.host+"/"+source.path+"/"});
                } catch (RuntimeException unavailable) {
                    android.util.Log.w("Haiagaru", "Saved Animanch board title repair unavailable", unavailable);
                    if (reuse && db != null) {
                        try { db.close(); }
                        catch (RuntimeException ignored) { }
                        finally { db = null; }
                    }
                } finally {
                    if (!reuse && db != null) { db.close(); db = null; }
                }
            }
        } finally {
            if (db != null) db.close();
        }
    }

    boolean enabled(){return prefs.getBoolean("enabled",false);}
    static String providerId(String key){return "haiagaru_"+key;}
    static String nativeFlag(String key){return "bbs."+providerId(key)+".enable";}
    static String siteProviderId(String kind){return "haiagaru_site_"+kind;}
    static String siteFlag(String kind){return "bbs."+siteProviderId(kind)+".enable";}
    boolean siteEnabled(String kind){return prefs.getBoolean(siteFlag(kind),false);}
    private boolean effectiveFlag(String key){return prefs.getBoolean(nativeFlag(key),prefs.getBoolean("boardEnabled:"+key,true));}
    private boolean kindHasEnabled(String kind){for(Map.Entry<String,SiteBoardProtocol.Board> row:boards.entrySet())if(row.getValue().kind.equals(kind)&&effectiveFlag(row.getKey()))return true;return false;}
    boolean boardEnabled(String key){SiteBoardProtocol.Board board=boards.get(key);return enabled()&&board!=null&&siteEnabled(board.kind)&&effectiveFlag(key);}
    int listLimit(String key){
        SiteBoardProtocol.Board board=boards.get(key);
        int defaultLimit=board!=null&&board.kind.equals("bakusai")?100:150;
        return Math.max(1,Math.min(500,prefs.getInt("listLimit:"+key,defaultLimit)));
    }
    synchronized void listLimit(String key,int value)throws IOException{
        SiteBoardProtocol.Board board=boards.get(key);
        if(board==null||!(board.kind.equals("futaba")||board.kind.equals("bakusai"))||value<1||value>500)
            throw new IOException("ふたば・爆サイの板のみ1〜500件で設定できます");
        if(!prefs.edit().putInt("listLimit:"+key,value).commit())throw new IOException("表示件数を保存できません");
    }
    synchronized void boardEnabled(String key,boolean value)throws IOException{
        if(!boards.containsKey(key))throw new IOException("登録した板がありません");
        SharedPreferences.Editor edit=prefs.edit();
        // An explicitly disabled master must not enable other legacy registrations incidentally.
        if(value&&!enabled())for(String other:boards.keySet())edit.putBoolean("boardEnabled:"+other,false).putBoolean(nativeFlag(other),false);
        edit.putBoolean("boardEnabled:"+key,value).putBoolean(nativeFlag(key),value);if(value)edit.putBoolean(siteFlag(boards.get(key).kind),true).putBoolean("enabled",true);
        settingNativeFlags=true;try{if(!edit.commit())throw new IOException("設定を保存できません");}finally{settingNativeFlags=false;}
        if(value)try{start();}catch(IOException failure){prefs.edit().putBoolean("boardEnabled:"+key,false).commit();throw failure;}
        else{clearPending(key);String kind=boards.get(key).kind;if(!kindHasEnabled(kind))prefs.edit().putBoolean(siteFlag(kind),false).commit();boolean any=siteEnabled("edge")||siteEnabled("kenmo");for(String other:boards.keySet())any|=effectiveFlag(other);if(!any)enabled(false);}
    }
    private boolean boardEnabled(SiteBoardProtocol.Board board){
        for(Map.Entry<String,SiteBoardProtocol.Board> row:boards.entrySet())if(row.getValue().url.equals(board.url)&&boardEnabled(row.getKey()))return true;
        if(board.thread!=null&&board.threadUrl(board.thread).equals(newsSources.get(board.thread)))for(String key:boards.keySet())if(newsBoard(key)&&boardEnabled(key))return true;return false;
    }
    synchronized void enabled(boolean value)throws IOException{
        SharedPreferences.Editor edit=prefs.edit().putBoolean("enabled",value);for(String key:boards.keySet())edit.putBoolean(nativeFlag(key),value&&prefs.getBoolean("boardEnabled:"+key,true));
        for(String kind:SiteBoardMenuProtocol.KINDS){boolean active=value&&(kind.equals("edge")||kind.equals("kenmo"))&&siteEnabled(kind);if(value)for(Map.Entry<String,SiteBoardProtocol.Board> row:boards.entrySet())if(row.getValue().kind.equals(kind)&&prefs.getBoolean("boardEnabled:"+row.getKey(),true))active=true;edit.putBoolean(siteFlag(kind),active);}
        settingNativeFlags=true;try{if(!edit.commit())throw new IOException("設定を保存できません");}finally{settingNativeFlags=false;}
        if(value)try{start();}catch(IOException failed){prefs.edit().putBoolean("enabled",false).commit();throw failed;}
        else stop();
    }
    synchronized String register(String address,String name)throws IOException{
        SiteBoardProtocol.Board board=SiteBoardProtocol.address(address);String key=null;
        for(Map.Entry<String,SiteBoardProtocol.Board> e:boards.entrySet())if(e.getValue().url.equals(board.url)){key=e.getKey();break;}
        boolean fresh=key==null;if(fresh)key=SiteBoardCatalog.prefix(board.kind)+UUID.randomUUID().toString().replace("-","");
        boards.put(key,SiteBoardProtocol.address(board.url));names.put(key,boardName(board,name.trim()));
        folders.putIfAbsent(key,SiteBoardMenuProtocol.title(board.kind));
        SharedPreferences.Editor save=prefs.edit().putString("boards",savedBoards());if(fresh)save.putBoolean("boardEnabled:"+key,true).putBoolean(nativeFlag(key),true);
        settingNativeFlags=true;try{if(!save.commit())throw new IOException("板を保存できません");}finally{settingNativeFlags=false;}
        if(enabled())start();return key;
    }
    String registeredKey(String host,String key){
        if(host!=null&&host.matches("(?:img|may)\\.2chan\\.net")&&"b".equals(key))try{
            String address=localUrl("https://"+host+"/b/");
            if(address!=null)return URI.create(address).getPath().replace("/","");
        }catch(IOException unavailable){return null;}
        return port>0&&("127.0.0.1:"+port).equals(host)&&key!=null&&boards.containsKey(key)?key:null;
    }
    SiteBoardProtocol.Board postingLimitBoard(String address){
        try{URI uri=URI.create(address);String path=uri.getPath().replaceAll("^/+|/+$","");String key=registeredKey(uri.getRawAuthority(),path);return key==null?null:boards.get(key);}catch(Exception invalid){return null;}
    }
    String postingLimitPage(SiteBoardProtocol.Board board)throws IOException{
        if(!siteEnabled(board.kind))throw new IOException("使用しない板です");
        return page(board.kind.equals("futaba")?board.url+"futaba.htm":board.url);
    }
    String popupBoardKey(String key,String thread){
        SiteBoardProtocol.Board original=boards.get(key);
        if(original==null||!original.kind.equals("animanch")||thread==null)return key;
        String category=animanchCategories().get(thread);
        if(category==null||original.path.equals(category))return key;
        // Prefer the known category only if it is already registered and enabled.
        String target=null;
        for(Map.Entry<String,SiteBoardProtocol.Board> entry:boards.entrySet())
            if(entry.getValue().kind.equals("animanch")&&entry.getValue().path.equals(category)&&boardEnabled(entry.getKey())&&
                    (target==null||entry.getKey().compareTo(target)<0))target=entry.getKey();
        return target==null?key:target;
    }
    String popupBoardUrl(String key,String thread)throws IOException{
        return nativeUrl(popupBoardKey(key,thread),null);
    }
    synchronized String nativeUrl(String key,String thread)throws IOException{
        if(!boardEnabled(key))throw new IOException("この板の「使用する」をオンにしてください");start();
        return thread==null?origin()+"/"+key+"/":origin()+"/test/read.cgi/"+key+"/"+SiteThreadIds.nativeId(thread)+"/";
    }
    /** Resolve only already registered/enabled boards. Never performs a network request. */
    synchronized String localUrl(String address)throws IOException{
        URI uri;try{uri=URI.create(address);}catch(RuntimeException invalid){return null;}
        if("127.0.0.1".equals(uri.getHost())&&uri.getUserInfo()==null&&uri.getRawQuery()==null
                &&("http".equalsIgnoreCase(uri.getScheme())||"https".equalsIgnoreCase(uri.getScheme()))&&(uri.getPort()==-1||uri.getPort()==port)){
            Matcher thread=RoutePatterns.LOCAL_THREAD.matcher(uri.getRawPath());
            Matcher board=RoutePatterns.LOCAL_BOARD.matcher(uri.getRawPath());
            if(thread.matches()&&boards.containsKey(thread.group(1)))return nativeUrl(thread.group(1),sourceThread(thread.group(2)))+thread.group(3);
            if(board.matches()&&boards.containsKey(board.group(1)))return nativeUrl(board.group(1),null);
            return null;
        }
        if(uri.getUserInfo()!=null||uri.getPort()!=-1||!("http".equalsIgnoreCase(uri.getScheme())||"https".equalsIgnoreCase(uri.getScheme())))return null;
        String canonical="https://"+uri.getRawAuthority()+uri.getRawPath()+(uri.getRawQuery()==null?"":"?"+uri.getRawQuery());
        final SiteBoardProtocol.Board source;try{source=SiteBoardProtocol.address(canonical);}catch(IOException other){return null;}
        if(source.kind.equals("futaba")&&source.host.equals("www.2chan.net")&&source.path.equals("script"))return null;
        List<String> keys=new ArrayList<>(boards.keySet());Collections.sort(keys);
        String category=source.kind.equals("animanch")&&source.thread!=null?animanchCategories().get(source.thread):null;
        String selected=null;for(String key:keys)if(boardEnabled(key)&&SiteBoardProtocol.matchesRegisteredBoard(boards.get(key),source,category)){
            if(selected==null||boards.get(key).url.equals(source.url))selected=key;
            if(boards.get(key).url.equals(source.url))break;
        }
        if(selected==null&&source.kind.equals("futaba")&&siteEnabled("futaba")){
            boolean registered=false;
            for(SiteBoardProtocol.Board board:boards.values())if(board.url.equals(source.url)){registered=true;break;}
            if(!registered)selected=register(source.url,isRanking(source)?FutabaRanking.LABEL:"二次元裏");
        }
        if(selected==null&&source.kind.equals(TanukiProtocol.KIND)&&siteEnabled(TanukiProtocol.KIND)){
            boolean registered=false;
            for(SiteBoardProtocol.Board board:boards.values())if(board.url.equals(source.url)){registered=true;break;}
            if(!registered)selected=register(source.url,TanukiProtocol.boardName(source));
        }
        if(selected==null&&source.thread!=null&&source.threadUrl(source.thread).equals(newsSources.get(source.thread)))for(String key:keys)if(newsBoard(key)&&boardEnabled(key)){selected=key;break;}
        if(selected==null&&source.path.equals("yamibaito/"))for(String key:keys)if(newsBoard(key)&&boardEnabled(key)){selected=key;break;}
        if(selected==null&&source.kind.equals("animanch")&&source.thread!=null&&siteEnabled("animanch")){
            // A thread URL does not encode its category. Use a dedicated root board,
            // never guess an unrelated category or block the native parser on network I/O.
            String root=AnimanchProtocol.ORIGIN+"/";
            for(String key:keys)if(boards.get(key).url.equals(root)&&boardEnabled(key)){selected=key;break;}
            if(selected==null){
                boolean rootRegistered=false;for(String key:keys)if(boards.get(key).url.equals(root))rootRegistered=true;
                if(!rootRegistered)selected=register(root,"あにまん");
            }
        }
        if(selected==null)return null;String result=nativeUrl(selected,source.thread);
        if(source.thread!=null&&source.kind.equals(TanukiProtocol.KIND)){
            result+=TanukiProtocol.responseSelector(uri.getPath());
        }else if(source.thread!=null&&source.kind.equals("animanch")){
            String response=AnimanchProtocol.replyNumber(canonical),fragment=uri.getFragment();
            if(response==null&&fragment!=null&&fragment.matches("res[1-9][0-9]{0,5}"))response=fragment.substring(3);
            if(response!=null)result+=response;
        }
        return result;
    }
    /** Called from an I/O worker; never from Android's UI thread. */
    String resolveUnclassifiedAnimanch(String address)throws IOException{
        String id=AnimanchProtocol.threadId(address);
        if(id==null)return localUrl(address);
        if(animanchCategories().get(id)==null){
            try{rememberAnimanchPage(id,page(AnimanchProtocol.ORIGIN+"/board/"+id+"/"));}
            catch(IOException unavailable){/* The root route can still open a cached or restricted thread. */}
        }
        return localUrl(address);
    }
    private synchronized void rememberAnimanchPage(String id,String html){
        AnimanchCategories.Category category=AnimanchCategories.identify(html,id);
        if(category==null)return;
        rememberAnimanch(id,category.path);
        if(!enabled()||!siteEnabled("animanch"))return;
        String address=AnimanchProtocol.ORIGIN+category.path;
        for(SiteBoardProtocol.Board board:boards.values())if(board.url.equals(address))return;
        // Like the existing Animanch root fallback, provision only the verified
        // board route. An existing user-disabled category stays disabled.
        try{register(address,category.name);}catch(IOException unavailable){android.util.Log.w("Haiagaru","Animanch category route unavailable",unavailable);}
    }
    // Only Animanch routes need this cache. Keep its restoration out of app startup.
    private Map<String, String> animanchCategories() {
        if (!animanchCategoriesLoaded) {
            synchronized (animanchCategories) {
                if (!animanchCategoriesLoaded) {
                    try {
                        JSONObject saved = new JSONObject(prefs.getString("animanchCategories", "{}"));
                        Iterator<String> ids = saved.keys();
                        Matcher thread = SITE_THREAD_ID.matcher("");
                        Matcher categoryPath = ANIMANCH_CATEGORY.matcher("");
                        while (ids.hasNext() && animanchCategories.size() < 4096) {
                            String id = ids.next();
                            String category = saved.getString(id);
                            if (thread.reset(id).matches() && categoryPath.reset(category).matches())
                                animanchCategories.put(id, category);
                        }
                    } catch (JSONException | ClassCastException invalid) {
                        android.util.Log.w("Haiagaru", "Saved Animanch categories unavailable");
                    }
                    animanchCategoriesLoaded = true;
                }
            }
        }
        return animanchCategories;
    }

    private void rememberAnimanch(String id,String category){
        if(id==null||!id.matches("[1-9][0-9]{0,11}")||category==null||!category.matches("/category[1-9][0-9]{0,3}/"))return;
        synchronized(animanchCategories()){
            if(category.equals(animanchCategories.get(id)))return;
            animanchCategories.put(id,category);
            prefs.edit().putString("animanchCategories",new JSONObject(animanchCategories).toString()).apply();
        }
    }
    private void rememberAnimanchTopics(SiteBoardProtocol.Board board,List<SiteBoardProtocol.Topic> topics){
        if(!board.kind.equals("animanch")||!board.path.matches("/category[1-9][0-9]{0,3}/"))return;
        synchronized(animanchCategories()){
            boolean changed=false;
            for(SiteBoardProtocol.Topic topic:topics)if(!board.path.equals(animanchCategories.get(topic.id))){animanchCategories.put(topic.id,board.path);changed=true;}
            if(changed)prefs.edit().putString("animanchCategories",new JSONObject(animanchCategories).toString()).apply();
        }
    }
    /** Image getters keep the source label in the response and receive an existing native image route. */
    synchronized String nativeImageUrl(String address)throws IOException{
        final URI uri;try{uri=URI.create(address);}catch(RuntimeException invalid){return null;}
        if(!"https".equals(uri.getScheme())||!"bbs.animanch.com".equals(uri.getHost())||uri.getUserInfo()!=null
                ||uri.getPort()!=-1||uri.getRawQuery()!=null||uri.getRawFragment()!=null
                 ||!uri.getRawPath().matches("/(?:arc/)?img/[1-9][0-9]{0,11}/[1-9][0-9]{0,11}"))return null;
        String key=imageBoardKey;SiteBoardProtocol.Board selected=key==null?null:boards.get(key);
        if(selected==null||!selected.kind.equals("animanch")||!boardEnabled(key)){
            key=null;for(Map.Entry<String,SiteBoardProtocol.Board> entry:boards.entrySet())
                if(entry.getValue().kind.equals("animanch")&&boardEnabled(entry.getKey())){key=entry.getKey();break;}
            imageBoardKey=key;
        }
        if(key==null)return null;start();return origin()+"/m/"+key+uri.getRawPath()+".jpg";
    }
    /** Copy/share conversion does not activate a disabled board or start the gateway. */
    synchronized String originalUrl(String address){
        try{URI uri=URI.create(address);if(!"127.0.0.1".equals(uri.getHost())||uri.getUserInfo()!=null||uri.getRawQuery()!=null||!("http".equals(uri.getScheme())||"https".equals(uri.getScheme())))return address;
            Matcher thread=RoutePatterns.OPEN_THREAD.matcher(uri.getRawPath());
            Matcher board=RoutePatterns.LOCAL_BOARD.matcher(uri.getRawPath());
             Matcher image=RoutePatterns.MEDIA_PATH.matcher(uri.getRawPath());
            if(image.matches()){
                SiteBoardProtocol.Board source=boards.get(image.group(1));
                 if(source!=null&&source.kind.equals("animanch"))return AnimanchProtocol.ORIGIN+"/"+image.group(2)+"/"+image.group(3)+"/"+image.group(4);
            }
            if(thread.matches()){
                SiteBoardProtocol.Board target=boards.get(thread.group(1));if(target==null)return address;String id=sourceThread(thread.group(2));if(isRanking(target)){String result=rankingSource(id);return result==null?address:result;}if(newsBoard(thread.group(1)))return newsSources.containsKey(id)?newsSources.get(id):address;String result=target.threadUrl(id);
                if(target.kind.equals("animanch")&&thread.group(3)!=null&&thread.group(3).matches("[1-9][0-9]{0,5}"))result+="#res"+thread.group(3);return result;
            }
            if(board.matches()&&boards.containsKey(board.group(1)))return boards.get(board.group(1)).url;
        }catch(Exception invalid){/* Leave unrelated/malformed copied text intact. */}return address;
    }
    private String origin(){return "http://127.0.0.1:"+port;}
    private String savedBoards()throws IOException{JSONArray rows=new JSONArray();try{for(Map.Entry<String,SiteBoardProtocol.Board> e:boards.entrySet())rows.put(new JSONObject().put("key",e.getKey()).put("url",e.getValue().url).put("name",names.get(e.getKey())).put("folder",folders.get(e.getKey())));}catch(JSONException invalid){throw new IOException("板を保存できません",invalid);}return rows.toString();}
    private synchronized void reservePort()throws IOException{
        if(port==0){try(ServerSocket reserve=new ServerSocket()){reserve.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"),0));port=reserve.getLocalPort();}if(!prefs.edit().putInt("port",port).commit())throw new IOException("接続先を保存できません");}
    }
    synchronized String siteMenuUrl(String kind)throws IOException{
        if(!Arrays.asList(SiteBoardMenuProtocol.KINDS).contains(kind))throw new IOException("未対応の掲示板です");
        // These sites expose native 2ch-compatible BBS menus and DAT endpoints.
        // Fetch their published menus directly so the native parser sees the same
        // board count and URLs as a regular user-added BBSMENU.
        if(kind.equals("edge")||kind.equals("kenmo"))return SiteBoardMenuProtocol.source(kind,0);
        reservePort();return origin()+"/haiagaru-menu-"+kind+"/";
    }
    synchronized Pattern sitePattern(String kind)throws IOException{
        Pattern cached=sitePatterns.get(kind);if(cached!=null)return cached;
        Pattern direct=SiteBoardPatterns.direct(kind);if(direct!=null){sitePatterns.put(kind,direct);return direct;}
        reservePort();StringBuilder aliases=new StringBuilder(SiteBoardCatalog.prefix(kind)+"[a-f0-9]{32}");for(Map.Entry<String,SiteBoardProtocol.Board> row:boards.entrySet())if(row.getKey().length()==33&&row.getValue().kind.equals(kind))aliases.append('|').append(Pattern.quote(row.getKey()));Pattern result=Pattern.compile(Pattern.quote(origin())+"/(?:"+aliases+")/");sitePatterns.put(kind,result);return result;
    }
    synchronized String registrationUrl(String key)throws IOException{
        if(!boards.containsKey(key))throw new IOException("未登録の板です");
        reservePort();
        return origin()+"/"+key+"/";
    }
    String attachmentTarget(String address)throws IOException{
        try{URI u=URI.create(address);if(!"http".equals(u.getScheme())||!"127.0.0.1".equals(u.getHost())||u.getPort()!=port||u.getUserInfo()!=null)throw new IOException("追加掲示板の投稿先ではありません");
            Matcher thread=RoutePatterns.ATTACH_THREAD.matcher(u.getPath());
            Matcher board=RoutePatterns.LOCAL_BOARD.matcher(u.getPath());String key,id;
            if(thread.matches()){key=thread.group(1);id=sourceThread(thread.group(2));}else if(board.matches()){key=board.group(1);id="new";}else throw new IOException("投稿先を確認できません");
            if(!boardEnabled(key))throw new IOException("この板の「使用する」をオンにしてください");return key+":"+id;
        }catch(IllegalArgumentException error){throw new IOException("投稿先が不正です");}
    }
    void attachment(String target,SitePostProtocol.Image image)throws IOException{
        if(target==null||!target.matches(KEY_PATTERN+":(?:new|[1-9][0-9]{0,11})")||!boardEnabled(target.substring(0,target.indexOf(':'))))throw new IOException("使用しない板です");
        long now=android.os.SystemClock.elapsedRealtime();attachments.entrySet().removeIf(e->now-e.getValue().created>600000);
        if(image==null){attachments.remove(target);return;}if(!attachments.containsKey(target)&&attachments.size()>=4)throw new IOException("添付の待機数が上限です。他の添付を解除してください");attachments.put(target,new PendingImage(image));
    }
    String attachmentName(String target){PendingImage pending=attachments.get(target);return pending==null?"":pending.image.displayName;}
    SitePostProtocol.Image popupAttachment(String target)throws IOException{
        PendingImage pending=attachments.get(target);
        if(pending==null)return null;
        if(android.os.SystemClock.elapsedRealtime()-pending.created>600000)throw new IOException("添付画像を選び直してください");
        return pending.image;
    }
    void clearPopupAttachment(String target,SitePostProtocol.Image image){
        PendingImage pending=attachments.get(target);
        if(pending!=null&&pending.image==image&&attachments.remove(target,pending))
            ThreadCommands.updateSiteAttachmentStatus(target,"");
    }
    synchronized String globalSearchUrl(String id)throws IOException{
        if(id==null||!id.matches("[0-9a-f-]{36}"))throw new IOException("検索結果のIDが不正です");
        start();return origin()+"/haiagaru-global-result/"+id;
    }
    synchronized void start()throws IOException{
        if(socket!=null&&!socket.isClosed())return;
        ServerSocket next=new ServerSocket();next.setReuseAddress(true);
        int saved=prefs.getInt("port",0);if(saved<0||saved>65535){next.close();throw new IOException("保存した接続先が不正です");}
        try{next.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"),saved),16);}
        catch(IOException error){next.close();throw new IOException("保存した板の接続先を開始できません。アプリを再起動してください",error);}
        port=next.getLocalPort();if(port!=saved&&!prefs.edit().putInt("port",port).commit()){next.close();throw new IOException("接続先を保存できません");}
        socket=next;workers=new ThreadPoolExecutor(2,2,30,TimeUnit.SECONDS,new ArrayBlockingQueue<>(16),r->{Thread t=new Thread(r,"Haiagaru-site-request");t.setDaemon(true);return t;});
        HttpsTransport.siteBoardServerListening(port,true);
        ExecutorService pool=workers;Thread accept=new Thread(()->{
            while(!next.isClosed())try{Socket client=next.accept();clients.add(client);try{pool.execute(()->serve(client));}catch(RejectedExecutionException busy){clients.remove(client);client.close();}}
            catch(IOException closed){break;}
        },"Haiagaru-site-listener");accept.setDaemon(true);accept.start();
    }
    synchronized void stop(){if(socket!=null){HttpsTransport.siteBoardServerListening(socket.getLocalPort(),false);try{socket.close();}catch(IOException ignored){}}socket=null;for(Socket client:clients)try{client.close();}catch(IOException ignored){}clients.clear();if(workers!=null)workers.shutdownNow();workers=null;images.clear();attachments.clear();confirmations.clear();}
    private static String line(InputStream in,int limit)throws IOException{
        ByteArrayOutputStream out=new ByteArrayOutputStream();for(int n=0;n<limit;n++){
            int b=in.read();if(b<0)throw new EOFException();if(b=='\n')return out.toString("ISO-8859-1").replaceFirst("\\r$","");out.write(b);
        }throw new IOException("Header too large");
    }
    private void serve(Socket client){
        BakusaiReadProgress bakusaiList = null;
        try{client.setSoTimeout(15000);InputStream input=new BufferedInputStream(client.getInputStream());String[] request=line(input,8192).split(" ");
            if(request.length!=3||!(request[0].equals("GET")||request[0].equals("POST"))){send(client,400,"text/plain",new byte[0]);return;}
            URI target=URI.create(request[1]);if(target.isAbsolute()||target.getRawAuthority()!=null||target.getRawPath().contains("%")){send(client,400,"text/plain",new byte[0]);return;}
            Map<String,String> headers=new HashMap<>();int total=0;for(int n=0;n<64;n++){
                String head=line(input,8192);total+=head.length();if(total>32768)throw new IOException("Headers too large");if(head.isEmpty())break;
                int split=head.indexOf(':');if(split<1)throw new IOException("Invalid header");String key=head.substring(0,split).toLowerCase(Locale.ROOT);
                if(headers.put(key,head.substring(split+1).trim())!=null)throw new IOException("Repeated header");if(n==63)throw new IOException("Too many headers");
            }
            if(!("127.0.0.1:"+port).equals(headers.get("host"))||headers.containsKey("transfer-encoding")
                    ||headers.containsKey("origin")&&!origin().equals(headers.get("origin"))){send(client,403,"text/plain",new byte[0]);return;}
            if(request[0].equals("GET")&&target.getRawPath().matches("/haiagaru-global-result/[0-9a-f-]{36}")&&target.getRawQuery()==null){
                Context app=Haiagaru.applicationContextForExtension();
                GlobalSearchResults.Result result=app==null?null:GlobalTitleSearchService.result(app,target.getRawPath().substring("/haiagaru-global-result/".length()));
                if(result==null){send(client,404,"text/plain",new byte[0]);return;}
                send(client,200,"text/tab-separated-values; charset=UTF-8",result.text.getBytes(java.nio.charset.StandardCharsets.UTF_8));return;
            }
            if(!enabled()){send(client,503,"text/plain; charset=UTF-8","追加掲示板の「使用する」がオフです".getBytes("UTF-8"));return;}
            String path=target.getRawPath();
            Matcher catalogue=RoutePatterns.MENU_CATALOGUE.matcher(path);
            if(request[0].equals("GET")&&catalogue.matches()){
                String kind=catalogue.group(1);if(!siteEnabled(kind)){send(client,403,"text/plain",new byte[0]);return;}
                List<SiteBoardMenuProtocol.Choice> entries=SiteBoardCatalog.load(kind,(service,region)->{if(!enabled()||!siteEnabled(kind))throw new IOException("掲示板の使用がオフです");return menu(service,region);});
                String html=kind.equals("edge")?directCatalogue(entries):importCatalogue(kind,entries);
                send(client,200,"text/html; charset=Shift_JIS",SiteNativeData.wire(html));return;
            }
            Matcher menu=RoutePatterns.LOCAL_BOARD.matcher(path);
            if(request[0].equals("GET")&&menu.matches()&&boardEnabled(menu.group(1))){
                String key=menu.group(1);
                org.jsoup.nodes.Document.OutputSettings escaping=new org.jsoup.nodes.Document.OutputSettings().charset("windows-31j");
                String name=org.jsoup.nodes.Entities.escape(names.get(key),escaping);
                String html="<html><body>\n<B>"+name+"</B><BR>\n<A HREF=\""+registrationUrl(key)+"\">"+name+"</A><BR>\n</body></html>";
                send(client,200,"text/html; charset=Shift_JIS",SiteNativeData.wire(html));return;}
            if(request[0].equals("POST")){
                int length=Integer.parseInt(headers.getOrDefault("content-length","0"));if(length<1||length>262144)throw new IOException("Invalid post size");
                String type=headers.getOrDefault("content-type","");if(!type.toLowerCase(Locale.ROOT).startsWith("application/x-www-form-urlencoded"))throw new IOException("未対応の投稿形式です");
                byte[] body=new byte[length];int used=0;while(used<length){int n=input.read(body,used,length-used);if(n<0)throw new EOFException();used+=n;}
                if(!path.endsWith("/bbs.cgi"))throw new IOException("Unknown post endpoint");
                String charset=type.toLowerCase(Locale.ROOT).contains("utf-8")?"UTF-8":"windows-31j";Map<String,String> form=form(body,charset);
                SiteBoardProtocol.Board board=boards.get(form.get("bbs"));if(board==null||!boardEnabled(form.get("bbs")))throw new IOException("未登録または使用しない板です");
                if(isRanking(board)){postError(client,"勢いランキングからは投稿できません。元の板のスレを開いてください。");return;}
                post(client,board,form);return;
            }
            // The source coordinates remain in the URL so cached DAT images survive restart.
            Matcher stableMedia=RoutePatterns.MEDIA_PATH.matcher(path);
            if(stableMedia.matches()){
                String key=stableMedia.group(1);SiteBoardProtocol.Board sourceBoard=boards.get(key);
                if(!boardEnabled(key)||sourceBoard==null||!sourceBoard.kind.equals("animanch")){send(client,403,"text/plain",new byte[0]);return;}
                String mediaPath=stableMedia.group(2), coordinates="/"+stableMedia.group(3)+"/"+stableMedia.group(4);
                Response r=null;
                for(String candidate:AnimanchImageUrls.candidates(AnimanchProtocol.ORIGIN+"/"+mediaPath+coordinates)){
                    try{r=transport.get(candidate);}catch(IOException unavailable){continue;}
                    if(r!=null&&r.status==200&&r.type!=null&&r.type.toLowerCase(Locale.ROOT).startsWith("image/")&&r.bytes!=null&&r.bytes.length>0)break;
                }
                if(r==null||r.status!=200||r.type==null||!r.type.toLowerCase(Locale.ROOT).startsWith("image/")||r.bytes==null||r.bytes.length==0)
                    throw new IOException("画像を取得できません");
                send(client,200,r.type,r.bytes);return;
            }
            Matcher media=RoutePatterns.STORED_MEDIA.matcher(path);
            if(media.matches()){
                String stored=images.get(media.group(1));if(stored==null){send(client,404,"text/plain",new byte[0]);return;}
                int split=stored.indexOf('\n');if(split<0||!boardEnabled(stored.substring(0,split))){send(client,403,"text/plain",new byte[0]);return;}String source=stored.substring(split+1);
                Response r=transport.get(source);if(r==null||r.status!=200||r.type==null||!r.type.toLowerCase(Locale.ROOT).startsWith("image/")||r.bytes==null||r.bytes.length==0)
                    throw new IOException("画像を取得できません");
                send(client,200,r.type,r.bytes);return;
            }
            Matcher route=RoutePatterns.BOARD_ROUTE.matcher(path);
            if(!route.matches()||!boards.containsKey(route.group(1))){send(client,404,"text/plain",new byte[0]);return;}
            String key=route.group(1);SiteBoardProtocol.Board board=boards.get(key);byte[] data;
            if(!boardEnabled(key)){send(client,403,"text/plain; charset=UTF-8","この板の「使用する」がオフです".getBytes("UTF-8"));return;}
            if(route.group(2).equals("SETTING.TXT"))data=SiteNativeData.wire("BBS_TITLE="+names.get(key).replace('\n',' ')+"\nBBS_NONAME_NAME=名無しさん\nBBS_UNICODE=pass\n");
            else if(route.group(2).equals("subject.txt")){
                if(isRanking(board)){send(client,200,"text/plain; charset=Shift_JIS",SiteNativeData.subject(rankingTopics()));return;}
                if(board.kind.equals("futaba")&&board.host.equals("www.2chan.net")&&board.path.equals("script"))throw new IOException("ふたばの「配布」はスクリプト配布ページのため、スレ一覧はありません。元のURLをブラウザで開いてください");
                if ("bakusai".equals(board.kind)) {
                    BakusaiReadProgress progress = new BakusaiReadProgress(
                            "127.0.0.1:" + port, key, null, board.indexUrl(),
                            prefs.getBoolean(EXTEND_BAKUSAI_LIST_TIMEOUT, false) ? BAKUSAI_READ_TIMEOUT_MS : 0);
                    bakusaiList = progress;
                    try (BakusaiReadProgress ignored = progress) {
                        progress.start();
                        data = subject(key, board, progress);
                    }
                } else {
                    data = subject(key, board, null);
                }
                android.content.Context app=Haiagaru.applicationContextForExtension();if(app!=null)GlobalTitleSearch.rememberSubject(app,registrationUrl(key),new String(data,java.nio.charset.Charset.forName("windows-31j")));
            }
            else{
                String id=sourceThread(route.group(3));
                if(isRanking(board)){
                    String url=rankingSource(id);if(url==null)throw new IOException("スレ一覧を更新してください");
                    SiteBoardProtocol.Board source=SiteBoardProtocol.address(url);
                    SiteBoardProtocol.ThreadPage ranked=thread(source,source.thread,page(url));
                    if(!ranked.entries.isEmpty())SiteThreadMetadata.remember(key,id,SiteThreadDates.parse(ranked.entries.get(0).date));
                    send(client,200,"text/plain; charset=Shift_JIS",SiteNativeData.dat(source,
                            new SiteBoardProtocol.ThreadPage(SiteBoardProtocol.futabaTitle(source,ranked.title),ranked.entries),mediaUrl->mediaUrl,link->link));return;
                }
                SiteBoardProtocol.Board sourceBoard = newsSource(key, id, board);
                SiteBoardProtocol.ThreadPage page;
                if ("bakusai".equals(sourceBoard.kind)) {
                    try (BakusaiReadProgress progress = new BakusaiReadProgress(
                            "127.0.0.1:" + port, key, Long.toString(SiteThreadIds.nativeId(id)),
                            sourceBoard.threadUrl(id), prefs.getBoolean(EXTEND_BAKUSAI_THREAD_TIMEOUT, true)
                                    ? configuredBakusaiThreadTimeoutSeconds() * 1000 : 0)) {
                        progress.start();
                        try {
                            String html = page(sourceBoard.threadUrl(id), progress);
                            if (newsBoard(key)) {
                                sourceBoard = BakusaiNews.canonical(sourceBoard.threadUrl(id), id, html);
                                saveNews(id, sourceBoard.threadUrl(id));
                                prefs.edit().putInt("yamiCount:" + id, SiteBoardProtocol.bakusaiCount(Jsoup.parse(html)) + 1).apply();
                            }
                            java.util.function.Consumer<List<SiteBoardProtocol.Entry>> preview =
                                    prefs.getBoolean(BAKUSAI_PARTIAL_PREVIEW, false) ? progress::publish : null;
                            page = thread(sourceBoard, id, html, progress, preview);
                            progress.completed(page.entries.size());
                        } catch (IOException | RuntimeException failure) {
                            progress.failed();
                            throw failure;
                        }
                    }
                } else {
                    String html = page(sourceBoard.kind.equals("2ch2")?sourceBoard.dataUrl(id):sourceBoard.replyFormUrl(id));
                    if (board.kind.equals("animanch")) rememberAnimanchPage(id, html);
                    page = thread(sourceBoard, id, html);
                }
                SiteBoardProtocol.Board linkBoard = sourceBoard;
                if (!page.entries.isEmpty()) {
                    long created = tanukiBoard(key) ? TanukiProtocol.creationTime(id, System.currentTimeMillis() / 1000)
                            : SiteThreadDates.parse(page.entries.get(0).date);
                    SiteThreadMetadata.remember(key, id, created);
                }
                data=SiteNativeData.dat(board,page,source->{if(board.kind.equals("animanch"))return origin()+"/m/"+key+URI.create(source).getPath()+".jpg";return source;},
                        source->{String other=SiteBoardProtocol.threadIn(linkBoard,source);if(other==null)return source;try{String targetKey=key;if(board.kind.equals("animanch")){String targetCategory=animanchCategories().get(other);if(targetCategory==null)return source;targetKey=null;for(Map.Entry<String,SiteBoardProtocol.Board> entry:boards.entrySet())if(boardEnabled(entry.getKey())&&entry.getValue().kind.equals("animanch")&&entry.getValue().path.equals(targetCategory)){targetKey=entry.getKey();break;}if(targetKey==null)return source;}return origin()+"/test/read.cgi/"+targetKey+"/"+SiteThreadIds.nativeId(other)+"/";}catch(IOException invalid){return source;}});
            }
            send(client,200,"text/plain; charset=Shift_JIS",data);
        }catch(Exception error){
            if (bakusaiList != null) bakusaiList.listFailed();
            android.util.Log.w("Haiagaru","Additional board request failed",error);try{
            String detail=readFailure(error);
            String message=error instanceof BakusaiAccessError?detail:detail.isEmpty()?"取得できませんでした。認証・通信・対応形式を確認してください。":detail+"\n取得できませんでした。認証・通信・対応形式を確認してください。";
            send(client,503,"text/plain; charset=UTF-8",message.getBytes("UTF-8"));
            SiteReadFailureUi.show(error);
        }catch(Exception ignored){}}
        finally{clients.remove(client);try{client.close();}catch(IOException ignored){}}
    }
    private byte[] subject(String key, SiteBoardProtocol.Board board, BakusaiReadProgress progress) throws IOException {
        if (progress != null) return bakusaiSubject(key, board, progress);
        String listing = page(board.kind.equals("2ch2")?board.url+"subject.txt":board.indexUrl());
        List<SiteBoardProtocol.Topic> topics;
        if ("futaba".equals(board.kind)) {
            topics = FutabaCatalogue.topics(board, listing, url -> {
                if (!boardEnabled(key)) throw new IOException("使用しない板です");
                return page(url);
            }, listLimit(key));
            for (SiteBoardProtocol.Topic topic : topics) {
                long created = FutabaCatalogue.creation(board, topic.id);
                if (created > 0) SiteThreadMetadata.remember(key, topic.id, created);
            }
        } else {
            topics = SiteBoardProtocol.topics(board, listing);
        }
        rememberAnimanchTopics(board, topics);
        SiteThreadMetadata.listing(Haiagaru.applicationContextForExtension(), this, key, topics);
        return SiteNativeData.subject(topics);
    }

    private byte[] bakusaiSubject(String key, SiteBoardProtocol.Board board, BakusaiReadProgress progress)
            throws IOException {
        BakusaiBoardPages.Read read = bakusaiBoardPages.begin(key);
        if (read.cachedOnly) return SiteNativeData.subject(read.previous.topics);
        BakusaiCatalogue.Page snapshot = read.previous;
        try {
            String url = read.previous == null ? board.indexUrl() : read.previous.next;
            Document listing = Jsoup.parse(page(url, progress), board.indexUrl());
            if (read.previous == null && (board.path.equals("yamibaito/")
                    || SiteBoardProtocol.webDestination(board, listing) != null)) {
                prefs.edit().putBoolean("yamiBoard:" + key, true).apply();
                return SiteNativeData.subject(newsTopics(), true);
            }
            prefs.edit().remove("yamiBoard:" + key).apply();
            int limit = listLimit(key);
            snapshot = BakusaiCatalogue.read(board, listing, read.previous, limit);
            // A catalogue page commonly contains only 30 threads. Fetch the remaining
            // pages here so loading does not depend on a particular list's scroll callbacks.
            Set<String> visited = new HashSet<>();
            visited.add(url);
            while (snapshot.next != null && snapshot.topics.size() < limit && visited.add(snapshot.next)) {
                if (!boardEnabled(key)) break;
                progress.remaining((limit - snapshot.topics.size() + 29) / 30);
                try {
                    Document next = Jsoup.parse(page(snapshot.next, progress), board.indexUrl());
                    snapshot = BakusaiCatalogue.read(board, next, snapshot, limit);
                } catch (IOException unavailable) {
                    // Preserve the pages already obtained and allow a later retry.
                    progress.listFailed();
                    break;
                }
            }
            progress.remaining(0);
            SiteThreadMetadata.listing(Haiagaru.applicationContextForExtension(), this, key, snapshot.topics);
            return SiteNativeData.subject(snapshot.topics);
        } catch (IOException unavailable) {
            if (read.previous == null) throw unavailable;
            progress.listFailed();
            return SiteNativeData.subject(read.previous.topics);
        } finally {
            bakusaiBoardPages.finish(key, read, snapshot);
        }
    }

    static SiteBoardGateway running() { return instance; }

    String bakusaiBoardKey(String url) {
        if (url == null) return null;
        try {
            String local = url.startsWith(origin() + "/") ? url
                    : url.startsWith("https://bakusai.com/") || url.startsWith("http://bakusai.com/")
                            ? localUrl(url) : null;
            if (local == null) return null;
            Matcher route = RoutePatterns.LOCAL_BOARD.matcher(URI.create(local).getPath());
            if (!route.matches()) return null;
            String key = route.group(1);
            SiteBoardProtocol.Board board = boards.get(key);
            return board != null && "bakusai".equals(board.kind) && boardEnabled(key) ? key : null;
        } catch (IOException | IllegalArgumentException unavailable) {
            return null;
        }
    }

    public static int bakusaiReadTimeout(Object url, int original) {
        if (url == null || original <= 0) return original;
        int timeout = configuredBakusaiReadTimeout(url.toString(), original);
        return timeout == 0 ? original : timeout;
    }

    static int configuredBakusaiReadTimeout(String address) {
        return configuredBakusaiReadTimeout(address, 0);
    }

    private static int configuredBakusaiReadTimeout(String address, int original) {
        SiteBoardGateway gateway = instance;
        if (gateway == null || address == null || !address.startsWith("http://127.0.0.1:")) return 0;
        int port = gateway.port;
        if (!HttpsTransport.isSiteBoardEndpoint(port)) return 0;
        String origin = "http://127.0.0.1:" + port;
        if (!address.startsWith(origin + "/")) return 0;
        int query = address.indexOf('?', origin.length());
        String path = query == -1 ? address.substring(origin.length()) : address.substring(origin.length(), query);
        Matcher route = RoutePatterns.BOARD_ROUTE.matcher(path);
        if (!route.matches() || "SETTING.TXT".equals(route.group(2))) return 0;
        SiteBoardProtocol.Board board = gateway.boards.get(route.group(1));
        if (board == null || !"bakusai".equals(board.kind)) return 0;
        if (route.group(3) == null) {
            return gateway.prefs.getBoolean(EXTEND_BAKUSAI_LIST_TIMEOUT, false)
                    ? Math.max(original, BAKUSAI_READ_TIMEOUT_MS) : 0;
        }
        if (!gateway.prefs.getBoolean(EXTEND_BAKUSAI_THREAD_TIMEOUT, true)) return 0;
        // The local DAT handler has its own acquisition deadline. Let ChMate's socket
        // remain open briefly after that deadline so the handler can return its timeout
        // response instead of ChMate racing it with a generic slow-server error.
        long timeout = gateway.configuredBakusaiThreadTimeoutSeconds() * 1000L
                + BAKUSAI_THREAD_RESPONSE_GRACE_MS;
        return (int) Math.min(Integer.MAX_VALUE, timeout);
    }

    private String page(String url)throws IOException{
        return page(url, null);
    }

    private String page(String url, BakusaiReadProgress progress) throws IOException {
        Response response = progress == null ? transport.get(url) : transport.get(url, progress);
        if (response.status != 200) {
            boolean tanuki = TanukiProtocol.allowedOrigin(URI.create(url));
            throw new IOException(tanuki ? TanukiProtocol.readRejection(response.status) : "HTTP " + response.status);
        }
        return response.text(TanukiProtocol.isRepliesUrl(URI.create(url)));
    }
    private static boolean isRanking(SiteBoardProtocol.Board board){return board!=null&&SiteBoardProtocol.FUTABA_RANKING.equals(board.url);}
    private synchronized String rankingSource(String id){return rankingSources.get(id);}
    private List<SiteBoardProtocol.Topic> rankingTopics()throws IOException{
        List<FutabaRanking.Row> rows=FutabaRanking.parse(page(FutabaRanking.SOURCE));
        ArrayList<SiteBoardProtocol.Topic> topics=new ArrayList<>();
        synchronized(this){
            for(FutabaRanking.Row row:rows){
                String id=FutabaRanking.resultId(row.url);
                while(rankingSources.containsKey(id)&&!rankingSources.get(id).equals(row.url))
                    id=Long.toString(Long.parseLong(id)%9_000_000_000L+1);
                rankingSources.remove(id);rankingSources.put(id,row.url);
                topics.add(new SiteBoardProtocol.Topic(id,"["+(topics.size()+1)+"] "+row.title+"（勢い "+row.speed+"）",row.replies+1));
            }
            while(rankingSources.size()>600)rankingSources.remove(rankingSources.keySet().iterator().next());
            prefs.edit().putString("futabaRankingSources",new JSONObject(rankingSources).toString()).apply();
        }return topics;
    }
    long creationTime(String key,String id)throws IOException{SiteBoardProtocol.Board board=boards.get(key);if(board==null||!boardEnabled(key))throw new IOException("使用しない板です");
        if (TanukiProtocol.KIND.equals(board.kind)) return TanukiProtocol.creationTime(id, System.currentTimeMillis() / 1000);
        if(isRanking(board)){String url=rankingSource(id);if(url==null)throw new IOException("スレ一覧を更新してください");board=SiteBoardProtocol.address(url);id=board.thread;}
        board=newsSource(key,id,board);return SiteThreadDates.opening(board,id,page(board.dataUrl(id)));}
    boolean tanukiBoard(String key) {
        SiteBoardProtocol.Board board = boards.get(key);
        return board != null && TanukiProtocol.KIND.equals(board.kind);
    }
    /** Retrieve opening attachments on an I/O worker. */
    String openingImage(String key,String id)throws IOException{
        List<String> urls=openingImages(key,id,1,null);
        return urls.isEmpty()?null:urls.get(0);
    }
    List<String> openingImages(String key,String id,int limit,Context thumbnailContext)throws IOException{
        if(limit<=0)return Collections.emptyList();
        SiteBoardProtocol.Board board=boards.get(key);
        if(board==null||!boardEnabled(key)||!(board.kind.equals("futaba")||board.kind.equals("animanch")))return Collections.emptyList();
        if(isRanking(board)){
            String url=rankingSource(id);if(url==null)return Collections.emptyList();
            board=SiteBoardProtocol.address(url);id=board.thread;
        }
        Response response=transport.getOpeningThumbnail(thumbnailContext,board,id);
        if(response.status!=200)throw new IOException("HTTP "+response.status);
        String html=response.text();
        SiteBoardProtocol.ThreadPage thread=SiteBoardProtocol.thread(board,id,html);
        if(thread.entries.isEmpty())return Collections.emptyList();
        LinkedHashSet<String> found=new LinkedHashSet<>();
        collectOpeningMedia(found,thread.entries.get(0),board.threadUrl(id),limit);
        // Futaba img/may occasionally have the thread image attached to entry 2.
        if(found.isEmpty()&&board.kind.equals("futaba")&&thread.entries.size()>1)
            collectOpeningMedia(found,thread.entries.get(1),board.threadUrl(id),limit);
        List<String> images=new ArrayList<>(found);
        if(board.kind.equals("futaba")){
            List<String> previews=SiteBoardProtocol.futabaPreviews(board,html,images);
            for(int i=0;i<images.size();i++){
                String source=images.get(i),preview=previews.get(i);
                if(source.equals(preview))previewSources.remove(source);else previewSources.put(source,preview);
            }
        }
        return images;
    }
    private static void collectOpeningMedia(Set<String> found,SiteBoardProtocol.Entry entry,String threadUrl,int limit){
        for(String url:entry.media){
            if(ThreadListThumbnailRules.publicImage(url)&&found.add(url)&&found.size()>=limit)return;
        }
        for(String url:ThreadListThumbnailRules.openingTextMedia(entry.body,threadUrl,limit)){
            if(found.add(url)&&found.size()>=limit)return;
        }
    }
    private static boolean openingHasMedia(SiteBoardProtocol.Board board,String id,String html)throws IOException{
        SiteBoardProtocol.ThreadPage page=SiteBoardProtocol.thread(board,id,html);
        if(page.entries.isEmpty())return false;
        Set<String> media=new LinkedHashSet<>();collectOpeningMedia(media,page.entries.get(0),board.threadUrl(id),1);
        return !media.isEmpty();
    }
    /** Site transport enforces the same origin and authentication rules as native DAT images. */
    byte[] openingImageBytes(Context context,String url)throws IOException{
        String address=previewSources.getOrDefault(url,url);
        if(ImageVpnController.protectedPreview(address)){
            app.morphe.extension.chmate.vpn.nativecore.imagevpn.Image result=
                    ThumbnailRequestPacing.fetch(context,address,gate->ImageVpnController.fetchPreview(address));
            byte[] body=result.getBody();String type=result.getContentType();
            if(body==null||body.length>3*1024*1024||type==null||!type.toLowerCase(Locale.ROOT).startsWith("image/"))
                throw new IOException("VPN経由でサムネイルを取得できません");
            return body;
        }
        Response image=transport.getThumbnail(context,address);
        if(image.status!=200||image.bytes.length>3*1024*1024||!image.type.toLowerCase(Locale.ROOT).startsWith("image/"))throw new IOException("サムネイル画像を取得できません");
        return image.bytes;
    }
    String sourceUrl(String key,String id)throws IOException{SiteBoardProtocol.Board board=boards.get(key);if(board==null||!boardEnabled(key))throw new IOException("使用しない板です");
        if(isRanking(board)){String url=rankingSource(id);if(url==null)throw new IOException("スレ一覧を更新してください");return url;}
        return newsSource(key,id,board).threadUrl(id);}
    private boolean newsBoard(String key){SiteBoardProtocol.Board board=boards.get(key);return board!=null&&(board.path.equals("yamibaito/")||prefs.getBoolean("yamiBoard:"+key,false));}
    private SiteBoardProtocol.Board newsSource(String key,String id,SiteBoardProtocol.Board original)throws IOException{if(!newsBoard(key))return original;String source=newsSources.get(id);if(source==null){newsTopics();source=newsSources.get(id);}if(source==null)throw new IOException("関連ニュースの元スレが見つかりません。一覧を更新してください");return SiteBoardProtocol.address(source);}
    private synchronized void saveNews(String id,String url)throws IOException{if(url.equals(newsSources.get(id)))return;newsSources.put(id,url);while(newsSources.size()>256)newsSources.remove(newsSources.keySet().iterator().next());try{if(!prefs.edit().putString("yamiSources",new JSONObject(newsSources).toString()).commit())throw new IOException("ニュースの元URLを保存できません");}catch(RuntimeException invalid){throw new IOException("ニュースの元URLを保存できません",invalid);}}
    private synchronized void mergeNews(List<BakusaiNews.Item> items)throws IOException{boolean changed=false;for(BakusaiNews.Item item:items)if(!newsSources.containsKey(item.id)){newsSources.put(item.id,item.url);changed=true;}SharedPreferences.Editor edit=prefs.edit();while(newsSources.size()>256){String oldest=newsSources.keySet().iterator().next();newsSources.remove(oldest);edit.remove("yamiCount:"+oldest);}if(changed&&!edit.putString("yamiSources",new JSONObject(newsSources).toString()).commit())throw new IOException("ニュースの元URLを保存できません");}
    private List<SiteBoardProtocol.Topic> newsTopics()throws IOException{SitePostProtocol.Plan plan=BakusaiNews.request();Response response=transport.post(plan,plan.url);if(response.status!=200)throw new IOException("関連ニュースの取得エラー（HTTP "+response.status+"）");List<BakusaiNews.Item> items=BakusaiNews.catalogue(response.text());mergeNews(items);List<SiteBoardProtocol.Topic> topics=new ArrayList<>();for(BakusaiNews.Item item:items)topics.add(new SiteBoardProtocol.Topic(item.id,item.title,prefs.getInt("yamiCount:"+item.id,0)));return topics;}
    private SiteBoardProtocol.ThreadPage thread(SiteBoardProtocol.Board board,String id,String html)throws IOException{
        return thread(board,id,html,null,null);
    }

    private SiteBoardProtocol.ThreadPage thread(SiteBoardProtocol.Board board,String id,String html,
            BakusaiReadProgress progress,
            java.util.function.Consumer<List<SiteBoardProtocol.Entry>> preview)throws IOException{
        if(TanukiProtocol.KIND.equals(board.kind))return TanukiProtocol.thread(board,id,html,url->{
            if(!boardEnabled(board))throw new IOException("使用しない板です");
            return page(url);
        });
        if (board.kind.equals("animanch")) {
            Map<Integer,AnimanchAction> actions = new HashMap<>();
            SiteBoardProtocol.ThreadPage result = AnimanchPagination.thread(board,id,html,url->{
                if(!boardEnabled(board))throw new IOException("使用しない板です");
                return page(url);
            },(address,reply)->{
                if(reply.heart||reply.own||reply.heartCount>=0)
                    actions.put(reply.number,new AnimanchAction(address,reply.heart,reply.own,reply.heartCount));
            });
            synchronized (animanchActions) {
                restoreAnimanchVotes(id, actions);
                animanchActions.put(id,Collections.unmodifiableMap(actions));
            }
            return result;
        }
        if (!"bakusai".equals(board.kind)) return SiteBoardProtocol.thread(board,id,html);
        long budget = BAKUSAI_PAGINATION_BUDGET_MS;
        if (prefs.getBoolean(EXTEND_BAKUSAI_THREAD_TIMEOUT, true)) {
            long timeout = configuredBakusaiThreadTimeoutSeconds() * 1000L;
            // The progress deadline starts before the first page is fetched. Keep every
            // subsequent page inside that same end-to-end window instead of giving the
            // pagination pass a fresh timeout.
            budget = progress == null ? timeout : progress.remainingTimeoutMillis();
        }
        long deadline = android.os.SystemClock.elapsedRealtime() + budget;
        Context app = Haiagaru.applicationContextForExtension();
        final BakusaiThreadPageCache pageCache = app != null
                && prefs.getBoolean(CACHE_BAKUSAI_THREAD_PAGES, true)
                ? new BakusaiThreadPageCache(app) : null;
        return BakusaiPagination.thread(board,id,html,url->{
            if (!boardEnabled(board)) throw new IOException("使用しない板です");
            if (android.os.SystemClock.elapsedRealtime() >= deadline)
                throw new SocketTimeoutException("爆サイの過去ページ取得に時間がかかっています");
            if (pageCache != null) {
                String cached = pageCache.read(url, board, id);
                if (cached != null) {
                    if (progress != null) progress.cachedPage();
                    return cached;
                }
            }
            String fetched = page(url, progress);
            if (pageCache != null) pageCache.write(url, fetched, board, id);
            return fetched;
        }, progress == null ? pages -> {} : progress::remaining, preview);
    }
    static final class AnimanchAction {
        final String page;
        final boolean heart, own;
        volatile int heartCount;
        volatile boolean voted;
        AnimanchAction(String page, boolean heart, boolean own, int heartCount) {
            this.page = page;
            this.heart = heart;
            this.own = own;
            this.heartCount = heartCount;
        }
        String heartLabel() {
            int count = heartCount;
            return (voted ? "❤" : "♡") + (count < 0 ? "" : " " + count);
        }
    }

    Map<Integer,AnimanchAction> animanchActions(String thread) {
        synchronized (animanchActions) {
            Map<Integer,AnimanchAction> actions = animanchActions.get(thread);
            if (actions != null) return actions;
            Map<Integer,AnimanchAction> cached = new HashMap<>();
            restoreAnimanchVotes(thread, cached);
            actions = Collections.unmodifiableMap(cached);
            animanchActions.put(thread, actions);
            return actions;
        }
    }

    private void restoreAnimanchVotes(String thread, Map<Integer,AnimanchAction> actions) {
        for (String saved : prefs.getStringSet("animanchHeart:" + thread, Collections.emptySet())) {
            String[] parts = saved.split(":", 2);
            int number = AnimanchProtocol.heartCount(parts[0]);
            if (number < 1) continue;
            int count = parts.length == 2 ? AnimanchProtocol.heartCount(parts[1]) : -1;
            AnimanchAction action = actions.get(number);
            if (action == null) {
                action = new AnimanchAction("", false, false, count);
                actions.put(number, action);
            }
            if (action.heartCount < 0) action.heartCount = count;
            action.voted = true;
        }
    }

    void runAnimanchAction(String thread, int number, boolean delete, AnimanchAction expected) throws Exception {
        if (delete) {
            sendAnimanchAction(thread, number, true, expected);
            return;
        }
        String vote = thread + ":" + number;
        if (!animanchVotesInFlight.add(vote)) throw new IOException("このレスのハートを処理中です");
        try {
            if (expected.voted) return;
            int count = sendAnimanchAction(thread, number, false, expected);
            synchronized (animanchActions) {
                String key = "animanchHeart:" + thread;
                Set<String> voted = new HashSet<>(prefs.getStringSet(key, Collections.emptySet()));
                String response = Integer.toString(number);
                voted.removeIf(saved -> saved.equals(response) || saved.startsWith(response + ":"));
                voted.add(response + ":" + count);
                prefs.edit().putStringSet(key, voted).apply();
                expected.heartCount = count;
                expected.voted = true;
                Map<Integer,AnimanchAction> latest = animanchActions.get(thread);
                AnimanchAction action = latest == null ? null : latest.get(number);
                if (action != null) {
                    action.heartCount = Math.max(action.heartCount, count);
                    action.voted = true;
                }
            }
        } finally {
            animanchVotesInFlight.remove(vote);
        }
    }

    private int sendAnimanchAction(String thread, int number, boolean delete, AnimanchAction expected) throws Exception {
        Map<Integer,AnimanchAction> current = animanchActions.get(thread);
        if (!siteEnabled("animanch") || current == null || current.get(number) != expected
                || !(delete ? expected.own : expected.heart)) throw new IOException("更新してからやり直してください");
        boolean useCookies=prefs.getBoolean("cookies:bbs.animanch.com",false);
        if (delete && !useCookies)
            throw new IOException("自分のレスを削除するには、設定の「あにまんの認証」で認証情報を利用してください");
        String actionUrl=delete?AnimanchProtocol.ORIGIN+"/debug/core.php":AnimanchProtocol.POST;
        if(useCookies){
            String cookie=CookieManager.getInstance().getCookie(actionUrl);
            if(cookie==null||cookie.isEmpty())
                throw new IOException("あにまんの認証Cookieが操作先にありません。設定から認証をやり直し、「認証情報を利用」を押してください");
        }
        Response pageResponse=transport.get(expected.page);
        String html=pageResponse.text();
        if(pageResponse.status!=200)
            throw new IOException(animanchActionResponseError(pageResponse.status,html));
        if(AnimanchProtocol.cloudflareChallenge(html))
            throw new IOException("Cloudflareの認証確認が必要です。設定からあにまんの認証をやり直してください");
        Document document = Jsoup.parse(html,expected.page);
        Element canonical = document.selectFirst("link[rel=canonical]");
        if (canonical != null && !thread.equals(AnimanchProtocol.threadId(canonical.absUrl("href"))))
            throw new IOException("レスの照合ができませんでした");
        Element post = document.selectFirst("#resList > li#res" + number);
        String token = AnimanchProtocol.actionToken(post,thread,number,delete);
        if (token.isEmpty())
            throw new IOException((delete?"削除":"ハート")+"の操作情報を再取得できませんでした。認証状態を確認してスレを更新してください");
        if(!siteEnabled("animanch"))throw new IOException("あにまん掲示板の使用がオフです");
        SitePostProtocol.Plan plan = new SitePostProtocol.Plan(actionUrl,null,"UTF-8",false,
                Collections.singletonMap(delete?"delete":"vote",token),expected.page);
        Response result = transport.post(plan, actionUrl);
        String answer=result.text();
        if(result.status!=200)throw new IOException(animanchActionResponseError(result.status,answer));
        int count = delete ? -1 : AnimanchProtocol.confirmedHeartCount(answer);
        if(delete?!answer.trim().isEmpty():count<0)
            throw new IOException(animanchActionResponseError(result.status,answer));
        return count;
    }

    private static String animanchActionResponseError(int status,String body){
        if(AnimanchProtocol.cloudflareChallenge(body))
            return "Cloudflareの認証確認が必要です。設定からあにまんの認証をやり直し、「認証情報を利用」を押してください";
        String detail=AnimanchProtocol.postingError(body);
        if(!detail.isEmpty())return detail.substring(1);
        if(status==401||status==403)
            return "あにまんから認証を拒否されました（HTTP "+status+"）。認証をやり直してからスレを更新してください";
        if(status!=200)return "あにまんから操作を拒否されました（HTTP "+status+"）。スレを更新して状態を確認してください";
        return "あにまんから操作結果を確認できませんでした。二重操作を避け、スレを更新して状態を確認してください";
    }

    static String animanchActionFailure(Throwable error){
        if(error instanceof SocketTimeoutException)
            return "あにまんへの通信がタイムアウトしました。スレを更新してからやり直してください";
        String message=error==null?null:error.getMessage();
        if(error instanceof IOException&&message!=null&&!message.trim().isEmpty()
                &&message.length()<=420&&!message.contains("<")&&!message.contains(">")
                &&message.indexOf('\n')<0&&message.indexOf('\r')<0)return message;
        return "あにまんの操作に失敗しました。認証状態とスレの状態を確認し、更新してからやり直してください";
    }

    List<SiteBoardMenuProtocol.Choice> menu(String kind,int region)throws IOException{
        if(kind.equals("edge")||kind.equals(TanukiProtocol.KIND)||kind.equals("2ch2"))return SiteBoardMenuProtocol.parse(kind,"");
        return SiteBoardMenuProtocol.parse(kind,page(SiteBoardMenuProtocol.source(kind,region)));
    }
    private String directCatalogue(List<SiteBoardMenuProtocol.Choice> entries)throws IOException{
        if(entries.size()!=1||!"https://bbs.eddibb.cc/liveedge/".equals(entries.get(0).url))
            throw new IOException("エッヂの板一覧を確認できません");
        return "<html><body>\n<B>エッヂ</B><BR>\n<A HREF=\"https://bbs.eddibb.cc/liveedge/\">エッヂ</A><BR>\n</body></html>";
    }
    synchronized String importCatalogue(String kind,List<SiteBoardMenuProtocol.Choice> entries)throws IOException{
        if(!enabled()||!siteEnabled(kind))throw new IOException("掲示板の使用がオフです");
        Map<String,String> existing=new HashMap<>();for(Map.Entry<String,SiteBoardProtocol.Board> row:boards.entrySet())existing.put(row.getValue().url,row.getKey());
        LinkedHashMap<String,List<String>> sections=new LinkedHashMap<>();SharedPreferences.Editor eligible=prefs.edit();
        for(SiteBoardMenuProtocol.Choice choice:entries){SiteBoardProtocol.Board board=SiteBoardProtocol.address(choice.url);if(!kind.equals(board.kind))throw new IOException("別の掲示板が含まれています");
            String key=existing.get(board.url);if(key==null){key=SiteBoardCatalog.key(board);SiteBoardProtocol.Board collision=boards.get(key);if(collision!=null&&!collision.url.equals(board.url))throw new IOException("板の識別子が重複しました");boards.put(key,board);names.put(key,boardName(board,choice.name));existing.put(board.url,key);}
            String folder=choice.group.isEmpty()?SiteBoardMenuProtocol.title(kind):choice.group;folders.put(key,folder);sections.computeIfAbsent(folder,k->new ArrayList<>()).add(key);
            if(prefs.contains("boardEnabled:"+key)||prefs.contains(nativeFlag(key)))eligible.putBoolean("boardEnabled:"+key,true).putBoolean(nativeFlag(key),true);
        }
        settingNativeFlags=true;try{if(!eligible.putString("boards",savedBoards()).commit())throw new IOException("板一覧を保存できません");}finally{settingNativeFlags=false;}
        org.jsoup.nodes.Document.OutputSettings escaping=new org.jsoup.nodes.Document.OutputSettings().charset("windows-31j");
        // ChMate's native HTML parser recognizes one menu heading or link per line.
        StringBuilder html=new StringBuilder("<html><body>\n");for(Map.Entry<String,List<String>> section:sections.entrySet()){
            html.append("<B>").append(org.jsoup.nodes.Entities.escape(section.getKey(),escaping)).append("</B><BR>\n");
            for(String key:section.getValue())html.append("<A HREF=\"").append(registrationUrl(key)).append("\">").append(org.jsoup.nodes.Entities.escape(names.get(key),escaping)).append("</A><BR>\n");
        }return html.append("</body></html>").toString();
    }
    static String sourceThread(String id)throws IOException{
        return SiteThreadIds.source(id);
    }
    private void post(Socket client,SiteBoardProtocol.Board board,Map<String,String> form)throws IOException{
        String token=form.get("haiagaruConfirm");if(token!=null){confirm(client,board,form,token);return;}
        String id=form.get("key");boolean creating=id==null||id.isEmpty()||id.equals("0");if(!creating){try{id=sourceThread(id);}catch(IOException invalid){postError(client,"投稿先が不正です");return;}}
        String alias=form.get("bbs"),attachmentKey=alias+":"+(creating?"new":id);PendingImage selected=attachments.get(attachmentKey);if(selected!=null&&android.os.SystemClock.elapsedRealtime()-selected.created>600000){attachments.remove(attachmentKey,selected);postError(client,"添付画像の選択から10分経過しました。画像を選び直してください");return;}
        if(newsBoard(alias)){if(creating){postError(client,"関連ニュース一覧からの新規スレ作成には対応していません。元の板を開いてください");return;}board=newsSource(alias,id,board);}
        SitePostProtocol.Image image=selected==null?null:selected.image;
        if(TanukiProtocol.KIND.equals(board.kind)&&(creating||image!=null)){
            postError(client,"雑談たぬきは既存スレへのテキスト返信に対応しています");return;
        }
        String identity=board.url+":"+(creating?"new":id);if(!posting.add(identity)){postError(client,"この投稿先への送信を処理中です");return;}
        try{
            String source=creating?board.kind.equals("bakusai")?"https://bakusai.com/thr_tc0/"+board.path+"tp=1/":board.kind.equals("futaba")?board.url+"futaba.htm":board.url:board.replyFormUrl(id);
            String html;
            try{html=board.kind.equals("2ch2")?"":page(source);}
            catch(IOException unavailable){
                if(!TanukiProtocol.KIND.equals(board.kind))throw unavailable;
                postError(client,"雑談たぬきの投稿フォームを取得できませんでした。本文は送信していません。"+readFailure(unavailable));return;
            }
            String body=form.getOrDefault("MESSAGE","");
            if(newsBoard(alias)){board=BakusaiNews.canonical(source,id,html);saveNews(id,board.threadUrl(id));}
            String name=form.getOrDefault("FROM",""),email=form.getOrDefault("mail",""),password=prefs.getString("password:"+board.url,"");
            SitePostProtocol.Plan plan;
            try{
                if(board.kind.equals("2ch2"))plan=SitePostProtocol.twoch2(board,form,creating?null:id,image);
                else if(creating)plan=SitePostProtocol.create(board,html,form.getOrDefault("subject",""),name,email,body,password,image);
                else{
                    // Validate the current form before fetching older pages for quote translation.
                    SitePostProtocol.Plan reply=SitePostProtocol.reply(board,id,html,name,email,body,password);
                    if(!TanukiProtocol.KIND.equals(board.kind)&&RoutePatterns.QUOTE_REFERENCE.matcher(body).find()){
                        body=SiteNativeData.originalQuotes(body,thread(board,id,html));reply=SitePostProtocol.reply(board,id,html,name,email,body,password);
                    }
                    plan=SitePostProtocol.attach(reply,board,html,image);
                }
            }
            catch(IOException invalid){postError(client,invalid.getMessage());return;}
            // Form tokens change on every GET; compare user content to prevent accidental resends.
            String signature=hash(identity+Arrays.asList(form.getOrDefault("subject",""),name,email,body,password).toString()+(image==null?"":hashBytes(image.bytes)));long now=android.os.SystemClock.elapsedRealtime();
            Long previous=sent.get(signature);if(previous!=null&&now-previous<120000){postError(client,"同じ投稿を直前に送信しました。スレを更新して確認してください");return;}
            if(!boardEnabled(board)){postError(client,"この板の「使用する」がオフです");return;}
            boolean animanch = "animanch".equals(board.kind);
            if (plan.check != null) {
                Response check = transport.post(plan, plan.check);
                String reason = AnimanchProtocol.postingError(check.text());
                if (check.status < 200 || check.status >= 300 || !reason.isEmpty()) {
                    postError(client, "あにまんの投稿前確認で拒否されました（HTTP " + check.status
                            + "）。本文は送信していません。" + reason);
                    return;
                }
            }
            if(!boardEnabled(board)){postError(client,"この板の「使用する」がオフです");return;}
            // Once transmission starts, never automatically retry an uncertain result.
            sent.put(signature,now);if(sent.size()>256)sent.entrySet().removeIf(e->now-e.getValue()>120000);
            if(selected!=null)attachments.remove(attachmentKey,selected);
            Response response=transport.post(plan,plan.url);
            String answer=response.text(),resultId=creating?SitePostProtocol.createdThread(board,response.status,response.location,answer):id;
            if(creating&&resultId==null&&response.status==200){SitePostProtocol.Plan next=SitePostProtocol.confirmation(board,plan,answer);if(next!=null){
                confirmations.entrySet().removeIf(e->now-e.getValue().created>120000);if(confirmations.size()>=4){postError(client,"確認待ちの投稿があります。再送せず確認画面を閉じてください");return;}
                String confirmToken=UUID.randomUUID().toString();confirmations.put(confirmToken,new Confirmation(next,alias));
                StringBuilder hidden=new StringBuilder();for(String key:new String[]{"bbs","key","subject","FROM","mail","MESSAGE"})hidden.append("<input type=hidden name=\"").append(key).append("\" value=\"").append(org.jsoup.nodes.Entities.escape(form.getOrDefault(key,"")).replace("\"","&quot;")).append("\">");
                hidden.append("<input type=hidden name=haiagaruConfirm value=\"").append(confirmToken).append("\">");
                String preview=org.jsoup.nodes.Entities.escape(Jsoup.parse(answer).text());if(preview.length()>5000)preview=preview.substring(0,5000);
                send(client,200,"text/html; charset=Shift_JIS",SiteNativeData.wire("<html><head><title>書き込み確認</title></head><body><!-- 2ch_X:cookie -->"+preview+"<form method=POST action=\"/test/bbs.cgi\">"+hidden+"<input type=submit value=\"内容を確認して投稿する\"></form></body></html>"));return;
            }}
            String rejection=board.kind.equals("futaba")&&response.status==200?SitePostProtocol.futabaRejection(answer):"";
            if(!rejection.isEmpty()){sent.remove(signature);if(selected!=null)attachments.putIfAbsent(attachmentKey,selected);postError(client,rejection);return;}
            if(TanukiProtocol.KIND.equals(board.kind)&&!TanukiProtocol.postSucceeded(response.status,answer)){
                String reason = TanukiProtocol.postRejection(response.status, answer);
                if (reason != null) {
                    postError(client, reason);
                    return;
                }
                postError(client,"たぬき板で投稿成功を確認できませんでした（HTTP "+response.status+"）。スレを更新して確認し、必要に応じて元サイトの投稿フォームを使用してください。");return;
            }
            int animanchNumber = 0;
            if (animanch) {
                String reason = AnimanchProtocol.postingError(answer);
                if (reason.isEmpty() && resultId != null && response.status == 200) {
                    try {
                        animanchNumber = AnimanchProtocol.postedReply(answer, resultId);
                    } catch (IOException ambiguous) {
                        if (!creating && boardEnabled(board)) {
                            int before = AnimanchProtocol.latestReply(html, source).orElse(0);
                            if (before > 0) try {
                                animanchNumber = AnimanchProtocol.confirmedReply(page(source), source, before, body);
                            } catch (IOException unreadable) { /* Leave the outcome unknown. */ }
                        }
                    }
                }
                if (animanchNumber == 0) {
                    postError(client, "あにまんの投稿結果を確認できません（HTTP " + response.status + "）。"
                            + (reason.isEmpty() ? "再送せず、スレを更新して確認してください。" : reason));
                    return;
                }
            } else if (resultId==null||!creating&&!SitePostProtocol.success(board,id,response.status,response.location,answer)) {
                postError(client,"投稿結果を確認できません（HTTP "+response.status+"）。再送せず、板・スレを更新して確認してください。");
                return;
            }
            if(image!=null&&animanch){
                int number=animanchNumber;if(!boardEnabled(board)){postError(client,"本文は送信済みです。「使用する」がオフになったため画像の送信を中止しました。本文を再送しないでください");return;}
                SitePostProtocol.Plan upload=SitePostProtocol.imageUpload(resultId,number,image);Response uploaded=transport.post(upload,upload.url);
                if(uploaded.status<200||uploaded.status>=300){postError(client,"本文は送信済みですが、画像の送信を確認できません。本文を再送せずスレを確認してください");return;}
            }
            send(client,200,"text/html; charset=Shift_JIS",SiteNativeData.wire("<html><head><title>書きこみました。</title></head><body><!-- 2ch_X:true -->書きこみました。</body></html>"));
        }catch(Exception failure){android.util.Log.w("Haiagaru","Additional board posting failed",failure);postError(client,"投稿を完了したか確認できません。スレを更新してください。"+(TanukiProtocol.KIND.equals(board.kind)?readFailure(failure):safe(failure)));}
        finally{posting.remove(identity);}
    }
    private void confirm(Socket client,SiteBoardProtocol.Board board,Map<String,String> form,String token)throws IOException{
        Confirmation pending=confirmations.remove(token);
        if(pending==null||!pending.alias.equals(form.get("bbs"))||!boardEnabled(pending.alias)||android.os.SystemClock.elapsedRealtime()-pending.created>120000){postError(client,"確認画面の期限が切れたか、この板の使用がオフです。板を確認してから操作し直してください");return;}
        String identity=board.url+":new";if(!posting.add(identity)){postError(client,"この板への投稿を処理中です");return;}
        try{Response result=transport.post(pending.plan,pending.plan.url);String id=SitePostProtocol.createdThread(board,result.status,result.location,result.text());if(id==null){postError(client,"投稿結果を確認できません。再送せず板を更新して確認してください");return;}
            send(client,200,"text/html; charset=Shift_JIS",SiteNativeData.wire("<html><head><title>書きこみました。</title></head><body><!-- 2ch_X:true -->書きこみました。</body></html>"));
        }catch(Exception failure){postError(client,"投稿結果を確認できません。再送せず板を更新して確認してください");}finally{posting.remove(identity);}
    }
    private static String safe(Exception error){String message=error.getMessage();return message!=null&&message.matches("HTTP [0-9]{3}")?message:"";}
    private static String readFailure(Exception error){
        String status=safe(error);if(!status.isEmpty())return status.equals("HTTP 403")?status+"：元サイトがアクセスを拒否しました。追加掲示板の認証を確認してください。":status;
        String message=error.getMessage();
        // Only bounded diagnostics from our parsers, never upstream HTML/cookies/URLs.
        return error instanceof IOException&&message!=null&&message.length()<=160
                &&message.matches("(?:対応する|爆サイ|ふたば|レス|本文|あにまん|たぬき板|スレ|取得|使用しない)[^<>\\r\\n]*")?message:"";
    }
    private static void postError(Socket client,String text)throws IOException{send(client,200,"text/html; charset=Shift_JIS",SiteNativeData.wire("<html><head><title>ERROR</title></head><body><!-- 2ch_X:error -->"+org.jsoup.nodes.Entities.escape(text)+"</body></html>"));}
    private static Map<String,String> form(byte[] bytes,String charset)throws IOException{
        LinkedHashMap<String,String> out=new LinkedHashMap<>();for(String part:new String(bytes,"ISO-8859-1").split("&")){
            String[] pair=part.split("=",2);String key=URLDecoder.decode(pair[0],charset),value=URLDecoder.decode(pair.length>1?pair[1]:"",charset);
            if(out.put(key,value)!=null)throw new IOException("Repeated form field");
        }return out;
    }
    private static void send(Socket client,int code,String type,byte[] body)throws IOException{
        OutputStream output=client.getOutputStream();String reason=code==200?"OK":code==404?"Not Found":code==403?"Forbidden":"Service Unavailable";
        output.write(("HTTP/1.1 "+code+" "+reason+"\r\nContent-Type: "+type.replace("\r","").replace("\n","")+"\r\nContent-Length: "+body.length+"\r\nConnection: close\r\nCache-Control: no-store\r\n\r\n").getBytes("US-ASCII"));output.write(body);output.flush();
    }
    private static String hash(String text){try{byte[] digest=MessageDigest.getInstance("SHA-256").digest(text.getBytes("UTF-8"));StringBuilder out=new StringBuilder();for(byte b:digest)out.append(String.format(Locale.ROOT,"%02x",b&255));return out.toString();}catch(Exception impossible){throw new IllegalStateException(impossible);}}
    private static String hashBytes(byte[] bytes){try{byte[] digest=MessageDigest.getInstance("SHA-256").digest(bytes);StringBuilder out=new StringBuilder();for(byte b:digest)out.append(String.format(Locale.ROOT,"%02x",b&255));return out.toString();}catch(Exception impossible){throw new IllegalStateException(impossible);}}
    private final class HttpTransport implements Transport {
        private final SiteSessionCookies sessionCookies=new SiteSessionCookies();
        private final ThumbnailRequestPacing.Gate bakusaiReads=new ThumbnailRequestPacing.Gate(BAKUSAI_READ_INTERVAL_MS);
        @Override public Response get(String url)throws IOException{
            return get(url, null);
        }
        @Override public Response get(String url, BakusaiReadProgress progress) throws IOException {
            return getPreview(null, url, null, null, progress);
        }
        @Override public Response getThumbnail(Context context,String url)throws IOException{
            return getPreview(context,url,null,null,null);
        }
        @Override public Response getOpeningThumbnail(Context context,SiteBoardProtocol.Board board,String id)throws IOException{
            return getPreview(context,board.threadUrl(id),board,id,null);
        }
        private Response getPreview(Context context,String url,SiteBoardProtocol.Board opening,String id,
                BakusaiReadProgress progress)throws IOException{
            for(int hop=0;hop<4;hop++){
                String addressForHop=url;
                boolean bakusai="bakusai.com".equals(ThumbnailRequestPacing.host(addressForHop));
                Response r=bakusai?bakusaiRead(context,addressForHop,null,opening,id,progress):ThumbnailRequestPacing.fetch(context,addressForHop,gate->{
                    Response response=request(addressForHop,null,null,null,null,opening,id);
                    if(gate!=null)gate.check(response.status,response.retryAfter);
                    return response;
                });
                URI address=URI.create(url);
                if(r.status==200&&"bakusai.com".equals(address.getHost())&&address.getPath().startsWith("/thr_res/")&&SiteBoardProtocol.bakusaiEmptyMobile(r.text())){
                    // The public mobile page sometimes omits both article and replies. Try its
                    // desktop representation once; never change the user's stored browser UA.
                    Response desktop=bakusaiRead(context,url,"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/142.0.0.0 Safari/537.36",null,null,progress);
                    if(desktop.status==200&&Jsoup.parse(desktop.text()).selectFirst("#title_thr")!=null)r=desktop;
                }
                if(r.status<300||r.status>=400||r.location==null)return r;
                String target=SiteBoardProtocol.resolve(url,r.location);if(target==null||!URI.create(url).getHost().equals(URI.create(target).getHost()))throw new IOException("別サイトでの確認が必要です");url=target;
            }throw new IOException("移動が多すぎます");
        }
        private Response bakusaiRead(Context context,String url,String userAgent,SiteBoardProtocol.Board opening,String id,
                BakusaiReadProgress progress)throws IOException{
            try{
                boolean listing = context == null && URI.create(url).getPath().startsWith("/thr_tl/");
                long delay = listing ? bakusaiListInterval() : BAKUSAI_READ_INTERVAL_MS;
                return bakusaiReads.fetchWithInterval(delay, !listing || delay != 0,
                        progress == null ? null : progress::waiting, gate -> {
                    if (progress != null) progress.requesting();
                    boolean extend = context == null && opening == null && (listing
                            ? prefs.getBoolean(EXTEND_BAKUSAI_LIST_TIMEOUT, false)
                            : URI.create(url).getPath().startsWith("/thr_res/")
                                    && prefs.getBoolean(EXTEND_BAKUSAI_THREAD_TIMEOUT, true));
                    int readTimeout = extend ? EXTENDED_BAKUSAI_UPSTREAM_READ_TIMEOUT_MS
                            : DEFAULT_UPSTREAM_READ_TIMEOUT_MS;
                    if (extend && !listing) {
                        long remaining = progress == null
                                ? configuredBakusaiThreadTimeoutSeconds() * 1000L
                                : progress.remainingTimeoutMillis();
                        if (remaining <= 0) {
                            throw new SocketTimeoutException("爆サイのスレ本文の取得がタイムアウトしました");
                        }
                        readTimeout = (int) Math.min(Integer.MAX_VALUE, remaining);
                    }
                    Response response;
                    try {
                        response = request(url, null, null, null, userAgent, opening, id, readTimeout);
                    } catch (SocketTimeoutException timeout) {
                        throw new IOException(listing ? "爆サイのスレ一覧の取得がタイムアウトしました"
                                : "爆サイのスレ本文の取得がタイムアウトしました", timeout);
                    }
                    if(response.status==429||response.status==503&&response.retryAfter!=null)gate.defer(response.retryAfter);
                    return response;
                });
            }catch(ThumbnailRequestPacing.Deferred deferred){
                throw new IOException("爆サイからアクセス制限の応答があったため、追加取得を一時停止しました。時間をおいて再取得してください。",deferred);
            }
        }
        @Override public Response post(SitePostProtocol.Plan plan,String target)throws IOException{
            String boundary="Haiagaru-"+UUID.randomUUID().toString();byte[] body=SitePostProtocol.encoded(plan,boundary);
            boolean tanuki=TanukiProtocol.allowedOrigin(URI.create(target));
            String charset=plan.charset;
            return request(target,body,plan.multipart?"multipart/form-data; boundary="+boundary:"application/x-www-form-urlencoded; charset="+charset,plan.referer);
        }
        private Response request(String address,byte[] body,String contentType,String referer)throws IOException{
            return request(address,body,contentType,referer,null);
        }
        private Response request(String address,byte[] body,String contentType,String referer,String overrideUa)throws IOException{
            return request(address,body,contentType,referer,overrideUa,null,null);
        }
        private Response request(String address,byte[] body,String contentType,String referer,String overrideUa,SiteBoardProtocol.Board opening,String id)throws IOException{
            return request(address,body,contentType,referer,overrideUa,opening,id,DEFAULT_UPSTREAM_READ_TIMEOUT_MS);
        }
        private Response request(String address,byte[] body,String contentType,String referer,String overrideUa,
                SiteBoardProtocol.Board opening,String id,int readTimeoutMs)throws IOException{
            URI uri=URI.create(address);String host=uri.getHost();boolean boardMenu="bbs-menu.pages.dev".equals(host)&&body==null&&uri.getRawQuery()==null&&(uri.getPath().matches("/bakusai_bbsmenu/[a-z]+_bbsmenu\\.json")||uri.getPath().equals("/animanch_bbsmenu/bbsmenu.json"));
            boolean tanuki=TanukiProtocol.allowedOrigin(uri)&&TanukiProtocol.requestPath(uri,body!=null);
            String path=uri.getRawPath();
            boolean twoch2=("v.2ch2.net".equals(host)||"b.2ch2.net".equals(host))&&path!=null&&
                    (path.matches("/(?:nohara|zatsudan)/(?:|subject\\.txt|dat/[1-9][0-9]{0,11}\\.dat)")||path.matches("/test/read\\.cgi/(?:nohara|zatsudan)/[1-9][0-9]{0,11}/(?:i|[0-9ln,-]*)?")||path.equals("/test/bbs.cgi"));
            if(!"https".equals(uri.getScheme())||uri.getPort()!=-1||uri.getUserInfo()!=null||!(tanuki||twoch2||boardMenu||SiteBoardProtocol.FUTABA_RANKING.equals(address)||"bakusai.com".equals(host)||"img2.bakusai.com".equals(host)||"bbs.animanch.com".equals(host)||host!=null&&host.matches("[a-z0-9-]+\\.2chan\\.net")))throw new IOException("未対応の接続先です");
            HttpURLConnection c=(HttpURLConnection)uri.toURL().openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(readTimeoutMs);
            boolean blockCookies=SiteAuthenticationPolicy.blockCookies(host,prefs.getBoolean(BLOCK_BAKUSAI_COOKIES,false));
            boolean useCookies=!tanuki&&!blockCookies&&prefs.getBoolean("cookies:"+host,false);
            boolean useSessionCookies=!blockCookies&&(tanuki||host.endsWith(".2chan.net")||host.endsWith(".2ch2.net")||host.equals("bakusai.com"));
            String ua = tanuki ? ViewingUserAgent.nativeBoardAgent(Haiagaru.applicationContextForExtension())
                    : overrideUa != null ? overrideUa : SiteAuthenticationPolicy.userAgent(host, useCookies,
                            prefs.getString("browserUa", System.getProperty("http.agent", "Haiagaru")));
            if (ua != null) c.setRequestProperty("User-Agent", ua);
            if(useCookies){String cookie=CookieManager.getInstance().getCookie(address);if(cookie!=null&&!cookie.isEmpty())c.setRequestProperty("Cookie",cookie);}
            if(useSessionCookies&&c.getRequestProperty("Cookie")==null){String cookie=sessionCookies.header(uri);if(!cookie.isEmpty())c.setRequestProperty("Cookie",cookie);}
            if(body==null){
                String cookie=c.getRequestProperty("Cookie");
                String catalogueCookies=SiteBoardProtocol.catalogueCookies(uri,cookie);
                if(catalogueCookies!=cookie)c.setRequestProperty("Cookie",catalogueCookies);
            }
            try{
                if(body!=null){c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Referer",referer);c.setRequestProperty("Origin","https://"+host);if(tanuki||"bbs.animanch.com".equals(host))c.setRequestProperty("X-Requested-With","XMLHttpRequest");c.setRequestProperty("Content-Type",contentType);c.setFixedLengthStreamingMode(body.length);try(OutputStream output=c.getOutputStream()){output.write(body);}}
                int status=c.getResponseCode();String type=c.getContentType();if(type==null)type="application/octet-stream";
                if(useSessionCookies)sessionCookies.receive(uri,c.getHeaderFields());
                if(useCookies)for(Map.Entry<String,List<String>> h:c.getHeaderFields().entrySet())if("Set-Cookie".equalsIgnoreCase(h.getKey()))for(String value:h.getValue())CookieManager.getInstance().setCookie(address,value);
                InputStream stream=status<400?c.getInputStream():c.getErrorStream();ByteArrayOutputStream data=new ByteArrayOutputStream();
                if(stream!=null&&status==200&&opening!=null)try(InputStream in=new FilterInputStream(stream){
                    @Override public void close()throws IOException{c.disconnect();super.close();}
                }){
                    String retryAfter=c.getHeaderField("Retry-After");
                    String html=OpeningPostHtml.read(in,type,address,opening.kind,id,prefix->openingHasMedia(opening,id,prefix));
                    c.disconnect();
                    return new Response(status,html.getBytes("UTF-8"),"text/html; charset=UTF-8",null,retryAfter);
                }
                if(stream!=null)try(InputStream in=stream){byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1){if(data.size()+n>12*1024*1024)throw new IOException("取得上限を超えました");data.write(buffer,0,n);}}
                return new Response(status,data.toByteArray(),type,c.getHeaderField("Location"),c.getHeaderField("Retry-After"));
            }finally{c.disconnect();}
        }
    }
}
