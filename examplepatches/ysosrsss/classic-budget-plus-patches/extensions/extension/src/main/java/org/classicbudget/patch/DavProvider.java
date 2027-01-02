package org.classicbudget.patch;

import android.content.*;
import java.io.*;
import org.json.*;
import com.youneedabudget.ynab.core.cloud.c;
import com.youneedabudget.ynab.core.cloud.z;

public final class DavProvider implements c {
    private z accessor;
    public static Context context() { return com.youneedabudget.ynab.core.app.d.i(); }
    public static File configFile() { return new File(context().getFilesDir(),"webdav-test.json"); }
    public static boolean authenticationBlocked() {
        Context ctx=context();if(ctx==null)return false;
        SharedPreferences stop=ctx.getSharedPreferences("dav-auth-stop",0);
        if(!stop.getBoolean("blocked",false))return false;
        return stop.getInt("status",0)!=429 || waits(stop.getLong("until",0),System.currentTimeMillis());
    }
    static int authenticationStatus() {
        Context ctx = context();
        return ctx == null ? 0 : ctx.getSharedPreferences("dav-auth-stop", 0).getInt("status", 0);
    }
    /** When the pause after "too many requests" ends; 0 when there is none. */
    static long pausedUntil() {
        Context ctx = context();
        if (ctx == null || authenticationStatus() != 429) return 0;
        long until = ctx.getSharedPreferences("dav-auth-stop", 0).getLong("until", 0);
        return waits(until, System.currentTimeMillis()) ? until : 0;
    }
    static final long SHORTEST = 60000L, LONGEST = 3600000L;
    /** Whether a pause still lasts. One longer than the longest means that the phone's clock was moved back; versions up to 1.0.8-dev.7 kept no end. */
    static boolean waits(long until, long now) {
        return until > now && until - now <= LONGEST;
    }
    /**
     * How long to wait after HTTP 429: what the server says in Retry-After (seconds or a date), from a minute to an hour;
     * without it 5 minutes, twice as long for each refusal [before] this one, up to an hour.
     */
    static long pause(String retryAfter, int before, long now) {
        String said = retryAfter == null ? "" : retryAfter.trim();
        long wait = 0;
        if (said.matches("[0-9]{1,9}")) {
            wait = Long.parseLong(said) * 1000;
        } else if (!said.isEmpty()) {
            java.text.SimpleDateFormat date = new java.text.SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", java.util.Locale.US);
            java.util.Date end = date.parse(said, new java.text.ParsePosition(0));
            if (end != null) wait = Math.max(1, end.getTime() - now);
        }
        if (wait == 0) wait = 300000L << Math.min(Math.max(before, 0), 4);
        return Math.max(SHORTEST, Math.min(LONGEST, wait));
    }
    public static void clearAuthenticationBlock() {
        context().getSharedPreferences("dav-auth-stop",0).edit().clear().commit();
    }
    /** The next attempt while the app still runs; otherwise the first sync after the pause is that attempt. */
    private static final Runnable RESUME = new Runnable() { public void run() {
        Context ctx = context();
        if (ctx != null && authenticationStatus() == 429 && !authenticationBlocked()) SyncHealth.retry(ctx, SyncHealth.selected(ctx));
    }};
    /** A wrong password (401) stops the sync until the user corrects it; too many requests (429) only for a time. */
    public static synchronized void blockAuthentication(final int status, String retryAfter) {
        final Context ctx=context();if(ctx==null)return;
        SharedPreferences stop=ctx.getSharedPreferences("dav-auth-stop",0);
        android.os.Handler screen=new android.os.Handler(android.os.Looper.getMainLooper());
        if(status==429) {
            long now=System.currentTimeMillis(), last=stop.getLong("until",0);
            if(authenticationStatus()==429 && waits(last,now)) return;   // another request of the same sync
            int before=authenticationStatus()==429 && last>0 && Math.abs(now-last)<=LONGEST ? stop.getInt("refusals",0) : 0;
            long wait=pause(retryAfter,before,now);
            stop.edit().putBoolean("blocked",true).putInt("status",status).putLong("until",now+wait).putInt("refusals",before+1).commit();
            screen.removeCallbacks(RESUME);
            screen.postDelayed(RESUME,wait+2000);
            if(before>0) return;   // said once, not at every attempt
        } else {
            stop.edit().clear().putBoolean("blocked",true).putInt("status",status).commit();
        }
        screen.post(new Runnable(){public void run(){
            android.widget.Toast.makeText(ctx,status==401?PlusLang.tr("WebDAV: check the login and the app password. Sync is stopped until then.","WebDAV: sprawdź login i hasło aplikacji. Do tego czasu synchronizacja stoi.")
                :PlusLang.tr("WebDAV: too many requests for the server. Sync will start again by itself after a pause.","WebDAV: za dużo żądań dla serwera. Synchronizacja ruszy sama po przerwie."),android.widget.Toast.LENGTH_LONG).show();
        }});
    }
    public static void diagnostic(Throwable error) {
        try {
            JSONObject result=new JSONObject();JSONArray causes=new JSONArray();
            for(Throwable e=error;e!=null;e=e.getCause()) {
                JSONObject cause=new JSONObject();cause.put("type",e.getClass().getName());
                if(e instanceof LinkageError)cause.put("linkage",e.getMessage());
                JSONArray frames=new JSONArray();for(StackTraceElement f:e.getStackTrace())frames.put(f.getClassName()+"."+f.getMethodName()+":"+f.getLineNumber());
                cause.put("frames",frames);causes.put(cause);
            }
            result.put("causes",causes);FileOutputStream out=context().openFileOutput("dav-diagnostic.json",0);
            try{out.write(result.toString().getBytes("UTF-8"));}finally{out.close();}
        }catch(Throwable ignored){}
    }
    public static JSONObject config() throws Exception {
        FileInputStream in=new FileInputStream(configFile()); ByteArrayOutputStream out=new ByteArrayOutputStream();
        try { byte[] b=new byte[4096]; int n; while((n=in.read(b))!=-1) { if(out.size()+n>16384)throw new IOException("Configuration too large");out.write(b,0,n); } }
        finally { in.close(); }
        JSONObject config=new JSONObject(new String(out.toByteArray(),"UTF-8"));
        if(config.has("server")) {
            // Any https WebDAV server; TEST builds keep the folder inside YNAB4_PLUS_TEST.
            DavClient.configure(DavClient.join(config.getString("server"),config.getString("folder")));
        } else if(!"https://app.koofr.net/dav/Koofr/".equals(config.getString("base_url")) || !"YNAB4_PLUS_TEST/__write_budget_lab__".equals(config.getString("test_root")))
            throw new IOException("Only TEST configuration is permitted");
        if(config.getString("username").length()==0 || config.getString("app_password").length()==0)throw new IOException("Missing configuration");
        return config;
    }
    public void a() { accessor=null; }
    public void a(Context context) { context.startActivity(new Intent(context,WebDavSetupActivity.class)); }
    public void b(Context context) {
        configFile().delete(); accessor=null;
        android.support.v4.b.f.a(context).a(new Intent("com.youneedabudget.ynab.intent.action.DROPBOX_UNLINKED"));
    }
    public boolean b() { try { config();return true; } catch(Exception e) { return false; } }
    public synchronized z c() {
        if(accessor==null) try { accessor=new WriteAccessor(context(),config()); }
        catch(Throwable e) { diagnostic(e);throw new IllegalStateException("WebDAV is not configured"); }
        return accessor;
    }
}
