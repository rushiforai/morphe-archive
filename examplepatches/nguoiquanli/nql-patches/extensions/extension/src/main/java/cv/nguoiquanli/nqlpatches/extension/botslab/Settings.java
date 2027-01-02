// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.extension.botslab;

import android.app.*;
import android.content.*;
import android.content.pm.ApplicationInfo;
import android.os.*;
import android.widget.Toast;

import org.json.JSONObject;
import java.io.*;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Flutter startup, Settings and the embedded browser callbacks. */
public final class Settings {
    private static final String ROOT="nql_botslab/";
    private static final String ARG="--aot-shared-library-name=";
    private static final String LIB="lib/arm64-v8a/libapp.so";
    private static final Set<String> installed=new HashSet<>();
    private static volatile Set<String> disabled=Collections.emptySet();
    private static volatile WeakReference<Activity> foreground=new WeakReference<>(null);
    private static Application app;
    private static SharedPreferences prefs;
    private static File active;
    private static boolean aot;
    private static Dialog page;
    private static int theme;
    private static volatile String webStyle;
    public static void web(android.webkit.WebView view) {
        if (webStyle!=null) DarkSurfaces.web(view,webStyle);
    }
    static boolean hasThemes() { return aot && installed.contains("BLACK") && installed.contains("GRAY"); }
    static int theme() { return theme; }
    private static boolean localize() { return aot && installed.contains("VI") && vi(app); }
    private static boolean custom(Set<String> off,int style) {
        return aot && (localize() || style!=0 || Choices.tabs(installed,off)!=0 || !Choices.restore(installed,off).isEmpty());
    }
    // Flutter paints its own settings screen. The Android night-mode bit can be
    // dark even when the foreground Flutter route explicitly requests dark icons.
    private static volatile boolean darkSurface;

    private Settings() {}
    public static boolean enabled(String key) { return !disabled.contains(key); }

    private static void watch(Application application) {
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            public void onActivityResumed(Activity a) {
                foreground=new WeakReference<>(a);
                if (theme!=0) DarkSurfaces.resume(a);
            }
            public void onActivityDestroyed(Activity a) {
                if (foreground.get()==a) foreground.clear();
                if (page!=null && page.getOwnerActivity()==a) { page.dismiss(); page=null; }
            }
            public void onActivityCreated(Activity a, Bundle b) {}
            public void onActivityStarted(Activity a) {}
            public void onActivityPaused(Activity a) {}
            public void onActivityStopped(Activity a) {}
            public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        });
    }

    public static synchronized String[] prepare(Context context,String[] args) {
        if (context==null || args==null) return args;
        try {
            if (app==null) {
                app=(Application) context.getApplicationContext();
                watch(app);
                prefs=app.getSharedPreferences("nql_botslab_settings",Context.MODE_PRIVATE);
                String[] listing=app.getAssets().list("nql_botslab");
                if (listing!=null) Collections.addAll(installed,listing);
                for (String arg:args) if (arg!=null && arg.startsWith(ARG)) aot=true;
                Set<String> off=Choices.load(installed,prefs.getStringSet("off",null),
                        prefs.getBoolean("individualTabs",false),aot);
                int saved=prefs.getInt("theme",0);
                theme=hasThemes() && (saved==1 || saved==2) ? saved : 0;
                if (custom(off,theme)) {
                    File image=image(prefs.getBoolean("slot",false));
                    // On upgrade or eviction never reuse a previous version's image.
                    if (!image.isFile() || image.length()!=prefs.getLong("bytes",-1)
                            || !stamp().equals(prefs.getString("apk",""))) {
                        build(image,off,theme);
                        prefs.edit().putString("apk",stamp()).putLong("bytes",image.length()).apply();
                    }
                    active=image;
                }
                disabled=Collections.unmodifiableSet(off);
                if (theme!=0 && installed.contains("WEB")) {
                    try { webStyle=read(ROOT+"WEB").replace("__THEME__",Integer.toString(theme)); }
                    catch (IOException ignored) {}
                }
            }
            if (active!=null) {
                // Try the current settings image first, retaining the app's own
                // search paths in case the OS rejects a file in the code cache.
                String[] options=new String[args.length+1];
                options[0]=ARG+active.getAbsolutePath();
                System.arraycopy(args,0,options,1,args.length);
                return options;
            }
        } catch (Exception | LinkageError failure) {
            active=null;
            theme=0;
            disabled=Collections.unmodifiableSet(Choices.load(installed,null,false,aot));
            android.util.Log.w("Botslab","Using installed patch defaults",failure);
            Toast.makeText(context,vi(context)?"Đã dùng cấu hình bản vá mặc định":"Using patch defaults",Toast.LENGTH_LONG).show();
        }
        return args;
    }

    static boolean available(Choices c) {
        return c.available(installed) && (c.kind==Choices.GATE || aot);
    }
    static boolean vi(Context c) {
        return "vi".equals(c.getResources().getConfiguration().getLocales().get(0).getLanguage());
    }
    private static String stamp() throws Exception {
        return "ui5:"+localize()+":"+app.getApplicationInfo().sourceDir+"@"+app.getPackageManager().getPackageInfo(app.getPackageName(),0).lastUpdateTime;
    }
    private static String read(String path) throws IOException {
        try (InputStream in=app.getAssets().open(path); ByteArrayOutputStream out=new ByteArrayOutputStream()) {
            byte[] buf=new byte[8192];
            for (int n;(n=in.read(buf))!=-1;) out.write(buf,0,n);
            return out.toString("UTF-8");
        }
    }

    private static File image(boolean slot) {
        return new File(app.getCodeCacheDir(),slot?"nql-botslab-b.so":"nql-botslab-a.so");
    }
    private static void copy(File path,RandomAccessFile out) throws IOException {
        try (ZipFile apk=new ZipFile(path)) {
            ZipEntry entry=apk.getEntry(LIB);
            if (entry==null) return;
            try (InputStream in=apk.getInputStream(entry)) {
                byte[] buf=new byte[128*1024];
                for (int n;(n=in.read(buf))!=-1;) out.write(buf,0,n);
            }
            if (out.length()!=entry.getSize()) throw new IOException("Incomplete library");
        }
    }
    // Only the installed APK supplies code and edit recipes. No path, address
    // or replacement bytes can come from an intent, preferences or a download.
    private static void build(File target,Set<String> off,int style) throws IOException {
        File tmp=File.createTempFile("nql-botslab-",".tmp",app.getCodeCacheDir());
        try {
            try (RandomAccessFile out=new RandomAccessFile(tmp,"rw")) {
                if (!tmp.setReadOnly()) throw new IOException("Cannot protect image");
                ApplicationInfo info=app.getApplicationInfo();
                copy(new File(info.sourceDir),out);
                if (info.splitSourceDirs!=null) for (String path:info.splitSourceDirs)
                    if (out.length()==0) copy(new File(path),out);
                if (out.length()==0) throw new IOException("Missing ARM64 split");
                for (String feature:Choices.restore(installed,off)) Choices.undo(out,read(ROOT+feature));
                int mask=Choices.tabs(installed,off);
                if (mask!=0) Choices.apply(out,read(ROOT+"TABS_"+mask));
                if (localize()) Choices.apply(out,read(ROOT+"VI"));
                if (style!=0) Choices.apply(out,read(ROOT+(style==1?"BLACK":"GRAY")));
                out.getFD().sync();
            }
            if (!tmp.renameTo(target)) throw new IOException("Cannot publish image");
        } finally { tmp.delete(); }
    }

    static synchronized void save(Set<String> off,int style) throws Exception {
        boolean slot=!prefs.getBoolean("slot",false);
        File next=image(slot);
        boolean custom=custom(off,style);
        if (custom) build(next,off,style);
        Set<String> saved=new HashSet<>(off);
        if (installed.contains("TERMS")) saved.add("SIDEBAR_SET");
        if (!prefs.edit().putBoolean("individualTabs",true).putBoolean("slot",slot).putInt("theme",style).putStringSet("off",saved)
                .putString("apk",stamp()).putLong("bytes",custom?next.length():0).commit())
            throw new IOException("Cannot save preferences");
        // Unlink only after committing. An existing mapping stays valid until exit.
        image(!slot).delete();
        if (!custom) next.delete();
    }

    public static ByteBuffer route(String channel,ByteBuffer data) {
        if (!"flutter/platform".equals(channel) || data==null || data.remaining()>2048) return data;
        try {
            String json=StandardCharsets.UTF_8.decode(data.duplicate()).toString();
            if (json.contains("SystemChrome.setSystemUIOverlayStyle")) {
                JSONObject event=new JSONObject(json);
                JSONObject args=event.optJSONObject("args");
                if (args!=null && "SystemChrome.setSystemUIOverlayStyle".equals(event.optString("method"))) {
                    if (theme!=0) {
                        args.put("statusBarIconBrightness","Brightness.light");
                        args.put("statusBarBrightness","Brightness.dark");
                        args.put("systemNavigationBarIconBrightness","Brightness.light");
                        int background=theme==1?0xff000000:0xff161616;
                        args.put("statusBarColor",background);
                        args.put("systemNavigationBarColor",background);
                        args.put("systemNavigationBarDividerColor",background);
                        return ByteBuffer.wrap(event.toString().getBytes(StandardCharsets.UTF_8));
                    }
                    String icons=args.optString("statusBarIconBrightness");
                    if ("Brightness.dark".equals(icons)) darkSurface=false;
                    if ("Brightness.light".equals(icons)) darkSurface=true;
                }
                return data;
            }
            if (!json.contains("debug_mode") || !"debug_mode".equals(new JSONObject(json).optString("method"))) return data;
            new Handler(Looper.getMainLooper()).post(() -> {
                Activity a=foreground.get();
                if (a==null || a.isFinishing() || a.isDestroyed() || (page!=null && page.isShowing())) return;
                page=new SettingsPage(a,disabled,darkSurface).show();
                page.setOnDismissListener(d -> { if (page==d) page=null; });
            });
            // Retain Flutter's native response/cleanup path with a regular platform acknowledgement.
            return ByteBuffer.wrap("{\"method\":\"HapticFeedback.vibrate\",\"args\":\"HapticFeedbackType.selectionClick\"}"
                    .getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) { return data; }
    }
}
