package app.morphe.extension.chmate;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.os.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Bounded read-only metadata acquisition for visible native thread-list rows. */
public final class SiteThreadMetadata {
    private static final ExecutorService IO=Executors.newFixedThreadPool(2);
    private static final Map<String,Long> CACHE=Collections.synchronizedMap(new LinkedHashMap<String,Long>(128,.75f,true){protected boolean removeEldestEntry(Map.Entry<String,Long> e){return size()>2000;}});
    private static final Map<String,Long> FAILED=Collections.synchronizedMap(new LinkedHashMap<String,Long>(128,.75f,true){protected boolean removeEldestEntry(Map.Entry<String,Long> e){return size()>2000;}});
    private static final Set<String> PENDING=ConcurrentHashMap.newKeySet();
    private static final Map<Object,String> ADAPTERS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<String,Field> FIELDS=new ConcurrentHashMap<>();
    private static final ThreadLocal<Binding> CURRENT=new ThreadLocal<>();
    private static final AtomicBoolean REFRESH=new AtomicBoolean();
    private static final AtomicInteger WRITES=new AtomicInteger();
    private static final Map<String,Set<String>> LISTINGS=Collections.synchronizedMap(new LinkedHashMap<String,Set<String>>(32,.75f,true){protected boolean removeEldestEntry(Map.Entry<String,Set<String>> e){return size()>64;}});
    private static Database database;
    private static final class Binding {final SiteBoardGateway gateway;final String board;long thread;int count;Binding(SiteBoardGateway gateway,String board){this.gateway=gateway;this.board=board;}}
    private static final class Database extends SQLiteOpenHelper {
        Database(Context context){super(context,"haiagaru-site-metadata.db",null,1);}
        public void onCreate(SQLiteDatabase db){db.execSQL("CREATE TABLE creation(board TEXT NOT NULL,thread TEXT NOT NULL,created INTEGER NOT NULL,visited INTEGER NOT NULL,PRIMARY KEY(board,thread))");db.execSQL("CREATE INDEX creation_age ON creation(visited)");}
        public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion){}
    }
    private static synchronized void initialize(Context context){
        if(database!=null)return;database=new Database(context.getApplicationContext());
        IO.execute(()->{try(Cursor rows=database.getReadableDatabase().rawQuery("SELECT board,thread,created FROM creation ORDER BY visited DESC LIMIT 2000",null)){while(rows.moveToNext())CACHE.putIfAbsent(rows.getString(0)+":"+rows.getString(1),rows.getLong(2));refresh();}catch(RuntimeException unavailable){/* Cache absence does not affect the native reader. */}});
    }
    private static Field field(Object object,String name)throws Exception{String key=object.getClass().getName()+":"+name;Field found=FIELDS.get(key);if(found!=null)return found;found=object.getClass().getDeclaredField(name);found.setAccessible(true);FIELDS.put(key,found);return found;}
    public static void begin(Object adapter){
        CURRENT.remove();
        if(adapter==null)return;
        String type=adapter.getClass().getName();
        String member=type.equals("o.m8a")?"r":type.equals("o.getWriteBytesTotal")?"g":type.equals("o.zzavb")?"c":null;
        if(member==null)return;
        Context context=Haiagaru.applicationContextForExtension();
        if(context==null)return;
        try{
            Object info=field(adapter,member).get(adapter);
            if(info==null)return;
            String[] members=ExternalBoardEditor.infoFields().split(",");
            if(members.length!=2)return;
            String host=(String)field(info,members[0]).get(info);
            String path=(String)field(info,members[1]).get(info);
            SiteBoardGateway gateway=SiteBoardGateway.get(context);
            String key=gateway.registeredKey(host,path);
            if(key==null)return;
            initialize(context);
            CURRENT.set(new Binding(gateway,key));
            ADAPTERS.put(adapter,key);
        }catch(Exception ignored){/* Only the exact registered site namespace is eligible. */}
    }
    public static void subject(Object row){
        Binding state=CURRENT.get();if(state==null||row==null)return;
        String type=row.getClass().getName(),id=type.equals("o.MaxAdViewImplExternalSyntheticLambda1")?"e":type.equals("o.CertificateChainCleaner")?"b":type.equals("o.setSkipText")?"d":null,count=type.equals("o.MaxAdViewImplExternalSyntheticLambda1")?"a":type.equals("o.CertificateChainCleaner")?"e":type.equals("o.setSkipText")?"b":null;
        if(id==null)return;try{state.thread=field(row,id).getLong(row);state.count=field(row,count).getInt(row);String source=SiteThreadIds.source(Long.toString(state.thread));String key=state.board+":"+source;if(!CACHE.containsKey(key))acquire(state.gateway,state.board,source);}catch(Exception ignored){state.thread=0;state.count=0;}
    }
    static String currentBoard(){Binding binding=CURRENT.get();return binding==null?null:binding.board;}
    /** Fetch dates for the whole returned list, including rows outside the visible viewport. */
    static void listing(Context context,SiteBoardGateway gateway,String board,List<SiteBoardProtocol.Topic> topics){
        if(context==null)return;initialize(context);Set<String> ids=new HashSet<>();
        for(SiteBoardProtocol.Topic topic:topics)ids.add(topic.id);
        LISTINGS.put(board,ids);
        if (gateway.tanukiBoard(board)) {
            rememberTanukiListing(board, ids);
            return;
        }
        for(SiteBoardProtocol.Topic topic:topics)if(cachedCreation(board,topic.id)==0)acquire(gateway,board,topic.id);
    }

    private static void rememberTanukiListing(String board, Set<String> ids) {
        Map<String, Long> changed = new LinkedHashMap<>();
        long now = System.currentTimeMillis() / 1000;
        for (String thread : ids) {
            long created = TanukiProtocol.creationTime(thread, now);
            if (created == 0) continue;
            Long previous = CACHE.put(board + ":" + thread, created);
            if (previous == null || previous != created) changed.put(thread, created);
        }
        if (changed.isEmpty()) return;
        persist(board, changed);
        refresh();
    }
    static String sortBoard(List<?> rows){
        String bound=currentBoard();if(bound!=null)return bound;
        Set<String> ids=new HashSet<>();
        for(Object row:rows)try{long[] values=SiteMomentumSort.row(row);if(values!=null&&values[0]>SiteThreadIds.BASE&&values[0]<SiteThreadIds.BASE*2)ids.add(Long.toString(values[0]-SiteThreadIds.BASE));}catch(Exception ignored){}
        if(ids.isEmpty())return null;
        String match=null;synchronized(LISTINGS){for(Map.Entry<String,Set<String>> entry:LISTINGS.entrySet())if(entry.getValue().containsAll(ids)){if(match!=null)return null;match=entry.getKey();}}
        return match;
    }
    static Map<String,Long> creationSnapshot(){
        Context context=Haiagaru.applicationContextForExtension();if(context!=null)initialize(context);
        synchronized(CACHE){return new HashMap<>(CACHE);}
    }
    static long cachedCreation(String key,String id){
        Long value=CACHE.get(key+":"+id);return value==null?0:value;
    }
    public static long popupEpoch(long original,Object responses){
        if(original<=SiteThreadIds.BASE||original>=SiteThreadIds.BASE*2)return original;
        // The popup already owns the loaded responses; use their original header,
        // including when there was no preceding list render or metadata cache.
        if(responses instanceof List<?>){
            List<?> rows=(List<?>)responses;
            for(int i=0;i<Math.min(1,rows.size());i++){
                Object row=rows.get(i);if(row==null)continue;
                String name=row.getClass().getName();String date=name.equals("o.KeJ11")?"p":name.equals("o.BouncyCastleSocketAdapterCompanion")?"t":null;
                if(date==null)continue;
                try{long parsed=SiteThreadDates.parse((String)field(row,date).get(row));if(parsed>0)return parsed;}catch(Exception ignored){}
            }
        }
        return epoch(original);
    }
    public static long epoch(long original){
        try{
            String source=SiteThreadIds.source(Long.toString(original));
            Binding state=CURRENT.get();
            if(state!=null){Long created=CACHE.get(state.board+":"+source);return created==null?original:created;}
            // External-board thread IDs live in ChMate's non-date namespace. The
            // title popup formats them outside the list adapter's board scope, so
            // resolve only a unique cached creation date across registered sites.
            if(original<=SiteThreadIds.BASE||original>=SiteThreadIds.BASE*2)return original;
            synchronized(CACHE){
                return SiteThreadDates.uniqueCachedDate(CACHE,source,original);
            }
        }catch(Exception unknown){return original;}
    }
    public static long momentum(long original){Binding state=CURRENT.get();if(state==null||state.thread<SiteThreadIds.BASE)return original;long created=epoch(state.thread);return created==state.thread?0:SiteThreadDates.momentum(state.count,created,System.currentTimeMillis()/1000);}
    public static void end(){CURRENT.remove();}
    static void remember(String board,String thread,long created){
        if(created<=0||!board.matches(SiteBoardGateway.KEY_PATTERN))return;Context context=Haiagaru.applicationContextForExtension();if(context==null)return;initialize(context);String key=board+":"+thread;Long previous=CACHE.put(key,created);if(previous!=null&&previous==created)return;
        persist(board, Collections.singletonMap(thread, created));
        refresh();
    }
    private static void persist(String board, Map<String, Long> dates) {
        IO.execute(() -> {
            try {
                SQLiteDatabase db = database.getWritableDatabase();
                db.beginTransaction();
                try {
                    long visited = System.currentTimeMillis();
                    ContentValues values = new ContentValues();
                    values.put("board", board);
                    values.put("visited", visited);
                    for (Map.Entry<String, Long> date : dates.entrySet()) {
                        values.put("thread", date.getKey());
                        values.put("created", date.getValue());
                        db.insertWithOnConflict("creation", null, values, SQLiteDatabase.CONFLICT_REPLACE);
                    }
                    int writes = WRITES.addAndGet(dates.size());
                    if (writes / 200 != (writes - dates.size()) / 200)
                        db.execSQL("DELETE FROM creation WHERE rowid NOT IN (SELECT rowid FROM creation ORDER BY visited DESC LIMIT 20000)");
                    db.setTransactionSuccessful();
                } finally {
                    db.endTransaction();
                }
            } catch (RuntimeException unavailable) { /* RAM cache is still usable. */ }
        });
    }
    private static void acquire(SiteBoardGateway gateway,String board,String thread){
        String key=board+":"+thread;Long retry=FAILED.get(key);if(retry!=null&&retry>SystemClock.elapsedRealtime()||PENDING.size()>=200||!PENDING.add(key))return;
        IO.execute(()->{try{
            if(!gateway.boardEnabled(board))return;
            try(Cursor row=database.getReadableDatabase().rawQuery("SELECT created FROM creation WHERE board=? AND thread=?",new String[]{board,thread})){if(row.moveToFirst()){CACHE.put(key,row.getLong(0));refresh();return;}}
            long created=gateway.creationTime(board,thread);if(created>0){FAILED.remove(key);remember(board,thread,created);}else FAILED.put(key,SystemClock.elapsedRealtime()+15*60*1000);
        }catch(Exception unavailable){FAILED.put(key,SystemClock.elapsedRealtime()+15*60*1000);}finally{PENDING.remove(key);}});
    }
    private static void refresh(){
        if(!REFRESH.compareAndSet(false,true))return;new Handler(Looper.getMainLooper()).postDelayed(()->{REFRESH.set(false);Map<Object,String> adapters;synchronized(ADAPTERS){adapters=new HashMap<>(ADAPTERS);}for(Map.Entry<Object,String> entry:adapters.entrySet()){Object adapter=entry.getKey();if(adapter!=null)try{SiteMomentumSort.refresh(adapter,entry.getValue());adapter.getClass().getMethod("notifyDataSetChanged").invoke(adapter);}catch(Exception ignored){/* The next ordinary rebind still reads the cache. */}}},500);
    }
    private SiteThreadMetadata(){}
}
