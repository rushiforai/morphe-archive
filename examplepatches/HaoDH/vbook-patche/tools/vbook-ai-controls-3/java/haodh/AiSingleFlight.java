package haodh;

import android.os.Looper;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Semaphore;

/** Process-local leases shared by independent script runtimes. Never expires an active request. */
public final class AiSingleFlight {
    private static final String[] ENGINES = {"197de470c37763badfff4eac96dd2e1b", "6910cba463b7d84ec5281da0045facb2"};
    private static final Map<String, Entry> KEYS = new HashMap<>();
    private static final Map<String, Lease> TOKENS = new HashMap<>();
    private static final int MAX_KEYS = 1024;
    private static final class Entry { final Semaphore gate = new Semaphore(1, true); int refs; }
    private static final class Lease {
        final String engine, key; final Entry entry;
        Lease(String engine, String key, Entry entry) { this.engine=engine; this.key=key; this.entry=entry; }
    }
    private AiSingleFlight() {}
    public static boolean handles(String command) {
        return "HaoDH_AI_capabilities".equals(command) || "HaoDH_AI_lock".equals(command) || "HaoDH_AI_unlock".equals(command);
    }
    private static Object field(Object object, String name) throws ReflectiveOperationException {
        Field f=object.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(object);
    }
    private static String engine(Object bridge) {
        try {
            Object value=field(field(bridge,"c"),"a");
            for (String allowed: ENGINES) if (allowed.equals(value)) return allowed;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("AI bridge context unavailable", e); }
        throw new SecurityException("AI extension not permitted");
    }
    private static String argument(Object[] args, int index, int max) {
        if (args == null || args.length <= index || !(args[index] instanceof String)) throw new IllegalArgumentException("Invalid AI lock argument");
        String value=(String)args[index];
        if(value.length()==0 || value.length()>max || value.indexOf('\u0000')>=0) throw new IllegalArgumentException("Invalid AI lock argument");
        return value;
    }
    public static Object dispatch(Object bridge, String command, Object[] args) {
        String engine=engine(bridge);
        if ("HaoDH_AI_capabilities".equals(command)) return Boolean.TRUE;
        if ("HaoDH_AI_lock".equals(command)) {
            if (Looper.myLooper()!=null && Looper.myLooper()==Looper.getMainLooper()) throw new IllegalStateException("AI acquisition cannot block the UI");
            String book=argument(args,0,512), cache=argument(args,1,64);
            if (!cache.matches("[0-9a-f]{1,8}-[0-9a-f]{1,8}")) throw new IllegalArgumentException("Invalid AI cache key");
            return acquire(engine,book,cache);
        }
        if ("HaoDH_AI_unlock".equals(command)) return release(engine,argument(args,0,36));
        throw new IllegalArgumentException("Unknown AI command");
    }
    static String acquire(String engine, String book, String cache) {
        final String key=engine+"\u0000"+book+"\u0000"+cache;
        final Entry entry;
        synchronized (KEYS) {
            Entry existing=KEYS.get(key);
            if(existing==null) { if(KEYS.size()>=MAX_KEYS) throw new IllegalStateException("Too many active AI requests"); existing=new Entry(); KEYS.put(key,existing); }
            entry=existing; entry.refs++;
        }
        boolean acquired=false;
        try {
            entry.gate.acquire(); acquired=true;
            String token=UUID.randomUUID().toString();
            synchronized(KEYS) { TOKENS.put(token,new Lease(engine,key,entry)); }
            return token;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); throw new IllegalStateException("AI request interrupted",e);
        } finally {
            if(!acquired) synchronized(KEYS) { if(--entry.refs==0) KEYS.remove(key); }
        }
    }
    static boolean release(String engine, String token) {
        synchronized(KEYS) {
            Lease lease=TOKENS.get(token);
            if(lease==null || !lease.engine.equals(engine)) return false;
            TOKENS.remove(token);
            lease.entry.gate.release();
            if(--lease.entry.refs==0) KEYS.remove(lease.key);
            return true;
        }
    }
    static int activeKeys() { synchronized(KEYS) { return KEYS.size(); } }
}
