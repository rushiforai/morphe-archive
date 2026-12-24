package app.x70ny0.extension.pressreader;

import android.content.Context;
import android.util.Log;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import zm.i0;
import zm.o0;
import zm.u1;

/**
 * Issue repository lookup for the PressReader 7.3 apps. The stock lookup only knows issues the
 * server handed to this account. When the user opens a date that is missing, this creates a local
 * copy of a known issue with the requested date, so the app asks the server for that day's licence
 * and content the same way it does for a granted issue. Nothing is stored on the server and
 * nothing here needs an account.
 *
 * A synthetic issue is only created for the date the user asked to open: the patch arms the date
 * at the open handlers (h2.f / h2.c / h2.e) before the lookup, and lookups for other dates (the
 * grid binding, background sync) return null. That keeps the download service from activating and
 * downloading every listed edition at once.
 *
 * The app's own classes are obfuscated, so they are reached by reflection through the small
 * {@link #callStatic}, {@link #call}, {@link #getField}, {@link #getStaticField} and
 * {@link #newInstance} helpers below. Public methods are called directly; non-public fields are
 * read and written through the field helpers, which set the member accessible.
 */
@SuppressWarnings("unused")
public final class Issues {
    private static final String TAG = "x70ny0";
    private static final String ISSUE_SUFFIX = "00000000001001";
    private static volatile String armedKey;
    private static volatile java.lang.ref.WeakReference<Object> lastActivity =
        new java.lang.ref.WeakReference<>(null);

    /** Remembers the foreground activity that asked for an issue without retaining it. */
    public static void rememberActivity(Object activity) {
        if (activity != null) lastActivity = new java.lang.ref.WeakReference<>(activity);
    }

    private static Object currentActivity() {
        java.lang.ref.WeakReference<Object> ref = lastActivity;
        return ref == null ? null : ref.get();
    }

    /** Marks the date the user just asked to open. */
    public static void arm(String cid, Date date) {
        if (cid == null || cid.isEmpty() || date == null) {
            armedKey = null;
            return;
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd", Locale.US);
        armedKey = (cid + format.format(date)).toLowerCase(Locale.ROOT);
    }

    public static o0 lookup(i0 repo, String cid, Date date) {
        if (repo == null || cid == null || cid.isEmpty() || date == null) return null;
        try {
            String key;
            synchronized (repo.c) {
                key = (cid + repo.c.format(date)).toLowerCase(Locale.ROOT);
            }
            ArrayList<o0> list = repo.j();
            if (list != null) {
                for (o0 item : list) {
                    String id = item.x();
                    if (id != null && id.toLowerCase(Locale.ROOT).startsWith(key)) {
                        return item;
                    }
                }
            }
            String armed = armedKey;
            if (armed == null || !armed.equals(key)) return null;
            o0 item = synthetic(repo, list, key, cid, date);
            if (item != null) return item;
            if (isJn()) {
                pendingKey = key;
                pendingCid = cid;
                pendingDate = date;
                seedOjogoFromActivity();
            }
            return null;
        } catch (Throwable t) {
            Log.w(TAG, "issue lookup failed", t);
            return null;
        }
    }


    private static o0 synthetic(i0 repo, ArrayList<o0> list, String key, String cid, Date date) {
        if (list == null || list.isEmpty()) return null;
        o0 template = null;
        for (o0 item : list) {
            if (item != null && item.x() != null && item.d != null && !item.d.isEmpty()) {
                template = item;
                break;
            }
        }
        if (template == null) return null;
        String oldId = template.x();
        o0 item = (o0) template.clone();
        if (item == null) return null;

        if (isJn() && key.startsWith(OJOGO_CID)) {
            key = "2103" + key.substring(OJOGO_CID.length());
        }
        String newId = key + ISSUE_SUFFIX;
        long id;
        try {
            id = -Integer.parseInt(newId.substring(4, 12));
        } catch (Throwable t) {
            id = -(long) newId.hashCode();
            if (id >= 0) id = -id;
        }
        item.j = newId;
        // Unique per issue, so the download service and the per-item downloader map never share
        // an entry between two issues.
        item.i = id;
        item.W = id * 100 - 1;
        item.L0 = null;

        ArrayList<String> urls = new ArrayList<>();
        for (Object o : template.d) {
            if (o instanceof String) urls.add(((String) o).replace(oldId, newId));
        }
        if (urls.isEmpty()) return null;
        item.d = urls;
        item.s = new AtomicInteger(0);
        item.e = new AtomicInteger(0);
        item.t = false;
        item.E0 = false;
        item.Q0 = false;
        item.R0 = false;
        item.S0 = false;
        item.w0 = false;
        item.P0 = new u1(item);
        if (isJn()) {
            item.l = "Jornal de Notícias";
            String svc = currentServiceName();
            if (svc != null) item.x0 = svc;
        }
        list.add(item);
        Log.i(TAG, "added issue " + newId);
        // Start the normal single-issue download for just this record, so the download service
        // activates and fetches this date only.
        try {
            item.P0.b();
        } catch (Throwable t) {
            Log.w(TAG, "issue start failed", t);
        }
        watchAndOpen(item, cid, date);
        return item;
    }




    private static final String OJOGO_CID = "2105";
    private static final String JN_PACKAGE = "com.newspaperdirect.jn.android";
    private static volatile boolean ojSeedStarted;
    private static volatile String pendingKey;
    private static volatile String pendingCid;
    private static volatile Date pendingDate;

    private static volatile Boolean jn;

    private static boolean isJn() {
        Boolean cached = jn;
        if (cached != null) return cached;
        Context context = currentContext();
        if (context == null) return false;
        boolean value = JN_PACKAGE.equals(context.getPackageName());
        jn = value;
        return value;
    }

    private static Context currentContext() {
        Object activity = currentActivity();
        if (activity instanceof Context) return (Context) activity;
        try {
            Object l0 = callStatic("lo.l0", "i");
            Object ctx = getField(l0, "c");
            if (ctx instanceof Context) return (Context) ctx;
        } catch (Throwable ignored) {}
        return null;
    }

    private static String currentServiceName() {
        try {
            Object svc = callStatic("dj.e1", "a");
            if (svc != null) {
                Object name = call(svc, "g");
                if (name instanceof String) return (String) name;
            }
        } catch (Throwable ignored) {}
        return "Jornal de Noticias - NI";
    }

    private static String serviceName(Object service) {
        if (service == null) return "";
        try {
            Object v = getField(service, "d");
            return v instanceof String ? (String) v : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String spoofUserAgent(Object service, String ua) {
        if (ua == null) return null;
        if (!"O Jogo".equals(serviceName(service))) return ua;
        return ua.replace(JN_PACKAGE, "com.newspaperdirect.ojogo.android");
    }

    public static String spoofClientInfo(Object service, String body) {
        if (body == null) return null;
        if (!"O Jogo".equals(serviceName(service))) return body;
        String out = body.replace(JN_PACKAGE, "com.newspaperdirect.ojogo.android");
        int a = out.indexOf("<default-service-name>");
        int b = out.indexOf("</default-service-name>", a);
        if (a >= 0 && b > a) {
            out = out.substring(0, a + "<default-service-name>".length()) + "O Jogo" + out.substring(b);
        }
        return out;
    }

    /** Called when the JN publications hub opens. Seeds the O Jogo trial template in this app. */
    public static void seedOjogoForHub(Object fragment) {
        if (fragment == null || ojSeedStarted) return;
        final Context context;
        final Object base;
        try {
            Object ctx = call(fragment, "getContext");
            context = ctx instanceof Context ? (Context) ctx : null;
            Object b = null;
            try {
                b = call(fragment, "getActivityAsBase");
            } catch (Throwable ignored) {}
            if (b == null) b = call(fragment, "getActivity");
            base = b;
        } catch (Throwable t) {
            return;
        }
        if (context == null || !JN_PACKAGE.equals(context.getPackageName()) || base == null) return;
        ojSeedStarted = true;
        Thread t = new Thread(new Runnable() {
            @Override public void run() { runOjogoSeed(context, base); }
        }, "x70ny0-ojseed");
        t.setDaemon(true);
        t.start();
    }

    private static void seedOjogoFromActivity() {
        if (ojSeedStarted) return;
        Context context = currentContext();
        Object base = currentActivity();
        if (context == null || !(base instanceof android.app.Activity)) return;
        ojSeedStarted = true;
        final Context ctx = context;
        final Object b = base;
        Thread t = new Thread(new Runnable() {
            @Override public void run() { runOjogoSeed(ctx, b); }
        }, "x70ny0-ojseed");
        t.setDaemon(true);
        t.start();
    }

    private static boolean hasOjogoTemplate(Object repoObj) {
        try {
            i0 repo = (i0) repoObj;
            ArrayList<o0> list = repo.j();
            if (list == null) return false;
            for (o0 item : list) {
                if (item != null && item.x() != null && item.x().startsWith(OJOGO_CID)
                    && item.d != null && !item.d.isEmpty()) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static final class ServiceRef {
        final Object service;
        final boolean created;

        ServiceRef(Object service, boolean created) {
            this.service = service;
            this.created = created;
        }
    }

    private static ServiceRef ensureOjogoService(Context context) {
        try {
            Object l0 = callStatic("lo.l0", "i");
            Object manager = call(l0, "q");
            Object svc = call(manager, "b", new Class<?>[]{String.class}, "O Jogo");
            if (svc != null) return new ServiceRef(svc, false);
            try {
                Object t0 = call(l0, "f");
                Object created = call(t0, "b", new Class<?>[]{String.class, String.class}, null, "O Jogo");
                if (created != null) return new ServiceRef(created, true);
            } catch (Throwable t) {
                Log.w(TAG, "O Jogo register returned error: " + t);
            }
            svc = call(manager, "b", new Class<?>[]{String.class}, "O Jogo");
            if (svc != null) return new ServiceRef(svc, false);
            Object fromDb = serviceFromDb(context);
            return fromDb != null ? new ServiceRef(fromDb, false) : null;
        } catch (Throwable t) {
            Log.w(TAG, "ensure O Jogo service failed", t);
            return null;
        }
    }

    private static Object serviceFromDb(Context context) {
        android.database.sqlite.SQLiteDatabase db = null;
        android.database.Cursor c = null;
        try {
            java.io.File path = context.getDatabasePath("jn");
            if (path == null || !path.exists()) return null;
            db = android.database.sqlite.SQLiteDatabase.openDatabase(path.getPath(), null,
                android.database.sqlite.SQLiteDatabase.OPEN_READONLY);
            c = db.rawQuery("select id,name,display_name,client_name,url,application_url,user_name,activation_number,activation_type,activation_id,online_view_url,logon_name,full_name,photo_url,account_number from services where name=?", new String[]{"O Jogo"});
            if (c == null || !c.moveToFirst()) return null;
            Object svc = newInstance("com.newspaperdirect.pressreader.android.core.Service");
            setField(svc, "b", c.getLong(0));
            setField(svc, "d", c.getString(1));
            setField(svc, "e", c.getString(2));
            setField(svc, "f", c.getString(3));
            setField(svc, "g", c.getString(4));
            setField(svc, "h", c.getString(5));
            setField(svc, "j", c.getString(6));
            setField(svc, "k", c.getString(7));
            Class<?> enumCls = Class.forName("com.newspaperdirect.pressreader.android.core.Service$a");
            Object type = c.getInt(8) == 1 ? Enum.valueOf((Class) enumCls, "RegisteredUser")
                : Enum.valueOf((Class) enumCls, "DeviceAccount");
            setField(svc, "i", type);
            setField(svc, "l", c.getString(9));
            setField(svc, "m", c.getString(10));
            setField(svc, "p", c.getString(11));
            setField(svc, "q", c.getString(12));
            setField(svc, "r", c.getString(13));
            setField(svc, "c", c.getLong(14));
            return svc;
        } catch (Throwable t) {
            Log.w(TAG, "O Jogo service db fallback failed", t);
            return null;
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
            if (db != null) try { db.close(); } catch (Throwable ignored) {}
        }
    }

    private static void runOjogoSeed(final Context context, final Object base) {
        try {
            Object l0 = callStatic("lo.l0", "i");
            final Object repo = call(l0, "j");
            boolean seeded = hasOjogoTemplate(repo);
            Object temporaryService = null;
            boolean createdService = false;
            try {
                if (!seeded) {
                    ServiceRef ref = ensureOjogoService(context);
                    if (ref == null) return;
                    temporaryService = ref.service;
                    createdService = ref.created;
                    final Object service = temporaryService;
                    long now = System.currentTimeMillis();
                    long[] offsets = new long[]{24L * 60L * 60L * 1000L, 0L};
                    for (int attempt = 0; attempt < offsets.length && !seeded; attempt++) {
                        final Date date = new Date(now - offsets[attempt]);
                        final java.util.concurrent.CountDownLatch started = new java.util.concurrent.CountDownLatch(1);
                        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
                        main.post(new Runnable() {
                            @Override public void run() {
                                try {
                                    Object l0Main = callStatic("lo.l0", "i");
                                    Object m2 = call(l0Main, "o", new Class<?>[]{ Class.forName("dj.p") }, base);
                                    setField(m2, "l", OJOGO_CID);
                                    setField(m2, "m", date);
                                    setField(m2, "o", service);
                                    call(m2, "c");
                                } catch (Throwable t) {
                                    Log.w(TAG, "O Jogo seed order failed", t);
                                } finally {
                                    started.countDown();
                                }
                            }
                        });
                        try { started.await(10, java.util.concurrent.TimeUnit.SECONDS); } catch (Throwable ignored) {}
                        long deadline = System.currentTimeMillis() + 15000L;
                        while (System.currentTimeMillis() < deadline) {
                            if (hasOjogoTemplate(repo)) { seeded = true; break; }
                            try { Thread.sleep(350L); } catch (InterruptedException ignored) { break; }
                        }
                    }
                }
            } finally {
                if (temporaryService != null && createdService) {
                    cleanupOjogoService(context, l0, repo);
                }
                if (seeded) {
                    Log.i(TAG, "seeded O Jogo template for JN");
                } else {
                    ojSeedStarted = false;
                    Log.w(TAG, "O Jogo seed did not complete; service cleaned");
                }
            }
            openPending(repo);
        } catch (Throwable t) {
            Log.w(TAG, "O Jogo seed failed", t);
        }
    }


    private static void cleanupOjogoService(Context context, Object l0, Object repo) {
        try {
            Object manager = call(l0, "q");
            Object jn = call(manager, "b", new Class<?>[]{String.class}, "Jornal de Noticias - NI");
            if (jn == null) jn = call(manager, "b", new Class<?>[]{String.class}, "Jornal de Notícias");
            if (jn == null) {
                Object arr = call(manager, "h");
                if (arr instanceof java.util.ArrayList) {
                    for (Object s : (java.util.ArrayList<?>) arr) {
                        if (s == null) continue;
                        if (!"O Jogo".equals(serviceName(s))) { jn = s; break; }
                    }
                }
            }
            if (jn != null) {
                try {
                    Object l0Obj = callStatic("lo.l0", "i");
                    Object auth = call(l0Obj, "r");
                    Object current = getField(auth, "c");
                    if (current == null || "O Jogo".equals(serviceName(current))) {
                        setField(auth, "c", jn);
                    }
                } catch (Throwable ignored) {}
            }
            // Normal ServiceManager removal: deletes the temporary O Jogo service from memory,
            // database and preferences, and emits gm.a0 so the UI drops the service.
            try {
                call(manager, "j", new Class<?>[]{String.class, boolean.class}, "O Jogo", Boolean.TRUE);
            } catch (Throwable t) {
                Log.w(TAG, "ServiceManager remove failed", t);
            }
            // Fallback cleanup in case the manager method failed.
            try {
                Object mapObj = getField(manager, "e");
                if (mapObj instanceof java.util.Map) {
                    ((java.util.Map<?, ?>) mapObj).remove("O Jogo");
                }
            } catch (Throwable ignored) {}
            try {
                java.io.File path = context.getDatabasePath("jn");
                if (path != null && path.exists()) {
                    android.database.sqlite.SQLiteDatabase db =
                        android.database.sqlite.SQLiteDatabase.openDatabase(path.getPath(), null,
                            android.database.sqlite.SQLiteDatabase.OPEN_READWRITE);
                    try {
                        db.delete("services", "name=?", new String[]{"O Jogo"});
                    } finally {
                        db.close();
                    }
                }
            } catch (Throwable ignored) {}
            // Force the publications hub to reload with the JN service. The temporary service
            // add event already made it load O Jogo; removing it alone only resets a filter.
            if (jn != null) {
                try {
                    Class<?> serviceCls = Class.forName("com.newspaperdirect.pressreader.android.core.Service");
                    Object event = Class.forName("gm.z").getConstructor(serviceCls, serviceCls).newInstance(jn, null);
                    Object bus = getStaticField("vu.c", "b");
                    call(bus, "b", new Class<?>[]{Object.class}, event);
                } catch (Throwable t) {
                    Log.w(TAG, "service reload event failed", t);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "cleanup O Jogo service failed", t);
        }
    }

    private static void openPending(Object repoObj) {
        String key = pendingKey;
        String cid = pendingCid;
        Date date = pendingDate;
        if (key == null || cid == null || date == null) return;
        pendingKey = null;
        try {
            i0 repo = (i0) repoObj;
            ArrayList<o0> list = repo.j();
            if (list == null) return;
            for (o0 item : list) {
                if (item != null && item.x() != null && item.x().toLowerCase(Locale.ROOT).startsWith(key)) return;
            }
            o0 item = synthetic(repo, list, key, cid, date);
            if (item != null) Log.i(TAG, "created pending issue " + key);
        } catch (Throwable t) {
            Log.w(TAG, "pending issue failed", t);
        }
    }

    private static void watchAndOpen(final o0 item, final String cid, final Date date) {
        Thread watcher = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    long deadline = System.currentTimeMillis() + 90000L;
                    while (System.currentTimeMillis() < deadline) {
                        if (item.W() && item.E() >= 100) {
                            final Object activity = currentActivity();
                            if (activity instanceof android.app.Activity) {
                                android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
                                handler.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        try {
                                            Object info = makeInfo(cid, date, null);
                                            callStatic("gp.h2", "e",
                                                new Class<?>[]{ android.app.Activity.class, info.getClass(), Runnable.class, String.class },
                                                activity, info, null, null);
                                        } catch (Throwable t) {
                                            Log.w(TAG, "open issue failed", t);
                                        }
                                    }
                                });
                            }
                            return;
                        }
                        Thread.sleep(400L);
                    }
                } catch (InterruptedException ignored) {
                } catch (Throwable t) {
                    Log.w(TAG, "watch issue failed", t);
                }
            }
        }, "x70ny0-open");
        watcher.setDaemon(true);
        watcher.start();
    }

    private static Object makeInfo(String cid, Date date, String serviceName) throws Exception {
        Object info = newInstance("com.newspaperdirect.pressreader.android.mylibrary.NewspaperInfo");
        setField(info, "b", cid);
        setField(info, "c", date);
        if (serviceName != null) setField(info, "f", serviceName);
        return info;
    }

    private static volatile boolean seedStarted;

    /**
     * Runs when a newspaper detail page has catalog data. Once per process, if this account has
     * no issue licence record yet, start the normal order/download path for the newest issue in
     * the background. That order pulls the trial licence message (with certificateid and licence
     * URLs) into the issue repository, so any older date can be cloned immediately afterwards.
     */
    public static void seedLatest(Object lambda, Object catalog) {
        if (seedStarted || lambda == null || catalog == null) return;
        try {
            Object fragment = getField(lambda, "h");
            if (fragment == null) return;

            Object args = call(fragment, "getArguments");
            if (args instanceof android.os.Bundle && ((android.os.Bundle) args).getBoolean("IS_HOME", false)) {
                return;
            }

            Object viewModel = getField(fragment, "y");
            if (viewModel == null) return;

            String cid = null;
            Object cidValue = getField(catalog, "q");
            if (cidValue instanceof String) cid = (String) cidValue;
            if (cid == null || cid.isEmpty()) {
                Object value = getField(viewModel, "j");
                if (value instanceof String) cid = (String) value;
            }
            if (cid == null || cid.isEmpty()) return;

            Object dateValue = getField(catalog, "l");
            if (!(dateValue instanceof Date)) return;
            Date date = (Date) dateValue;

            Object l0 = callStatic("lo.l0", "i");
            zm.i0 repo = (zm.i0) call(l0, "j");
            if (repo == null) return;
            ArrayList<o0> list = repo.j();
            if (list != null) {
                for (o0 item : list) {
                    if (item == null) continue;
                    String id = item.x();
                    if (id != null && id.startsWith(cid) && item.d != null && !item.d.isEmpty()) {
                        return;
                    }
                }
            }

            String serviceName = null;
            try {
                Object v = call(catalog, "getServiceName");
                if (v instanceof String) serviceName = (String) v;
            } catch (Throwable ignored) {}

            Class<?> infoClass = Class.forName("com.newspaperdirect.pressreader.android.mylibrary.NewspaperInfo");
            Object info = infoClass.getDeclaredConstructor().newInstance();
            setField(info, "b", cid);
            setField(info, "c", date);
            if (serviceName != null) setField(info, "f", serviceName);

            Class<?> bClass = Class.forName("gp.m2$b");
            Object b = bClass.getConstructor(infoClass).newInstance(info);
            // Do not launch the reader automatically. The normal order path still runs get-issues,
            // get-messages and the download state machine in the background.
            setField(b, "b", Boolean.FALSE);

            Object base = call(fragment, "getActivityAsBase");
            if (base == null) return;
            if (base instanceof Context && !"com.newspaperdirect.ojogo.android".equals(((Context) base).getPackageName())) {
                return;
            }
            callStatic("gp.h2", "f",
                new Class<?>[]{ Class.forName("dj.p"), bClass, Class.forName("com.braze.ui.inappmessage.views.e"), String.class },
                base, b, null, null);
            seedStarted = true;
            Log.i(TAG, "seeding latest issue " + cid);
        } catch (Throwable t) {
            Log.w(TAG, "seed latest failed", t);
        }
    }

    // Reflection helpers. The app's classes are obfuscated, so they are reached by name. Public
    // methods are invoked directly; fields are made accessible first so non-public ones can be
    // read and written. Each helper throws, so the caller's own try/catch decides what a miss means.

    /** Invokes a public static method, by class name, with no arguments. */
    private static Object callStatic(String className, String method) throws Exception {
        return Class.forName(className).getMethod(method).invoke(null);
    }

    /** Invokes a public static method, by class name, with the given parameter types and arguments. */
    private static Object callStatic(String className, String method, Class<?>[] types, Object... args) throws Exception {
        return Class.forName(className).getMethod(method, types).invoke(null, args);
    }

    /** Invokes a public no-argument method on the target's runtime class. */
    private static Object call(Object target, String method) throws Exception {
        return target.getClass().getMethod(method).invoke(target);
    }

    /** Invokes a public method on the target's runtime class with the given parameter types and arguments. */
    private static Object call(Object target, String method, Class<?>[] types, Object... args) throws Exception {
        return target.getClass().getMethod(method, types).invoke(target, args);
    }

    /** Reads a declared instance field of the target, non-public included. */
    private static Object getField(Object target, String name) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Reads a declared static field of a class named at runtime, non-public included. */
    private static Object getStaticField(String className, String name) throws Exception {
        java.lang.reflect.Field f = Class.forName(className).getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    /** Constructs an instance of a class named at runtime through its no-argument constructor. */
    private static Object newInstance(String className) throws Exception {
        return Class.forName(className).getDeclaredConstructor().newInstance();
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private Issues() {}
}
