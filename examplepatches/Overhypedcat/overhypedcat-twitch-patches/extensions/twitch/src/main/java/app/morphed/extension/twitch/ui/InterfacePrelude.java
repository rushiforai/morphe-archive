package app.morphed.extension.twitch.ui;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.List;

import app.morphed.extension.twitch.App;
import app.morphed.extension.twitch.patches.DebugLog;
import app.morphed.extension.twitch.settings.PatchSettings;

/**
 * The Interface page's changes to Twitch's React Native screens (Home, the stream and its chat): a short script that
 * runs before Twitch's own and leaves out what's switched off by its test id, before React lays the screen out, so
 * nothing leaves a gap. It is made from the switches each time React Native starts; a change of them restarts React
 * Native's screens (Twitch's own reload) when the Interface page closes.
 */
public final class InterfacePrelude {
    /**
     * Each change the script makes: its setting, then the test ids it leaves out: "=id" that id, "^id" every id that
     * starts with it, "~id" every id that has it; or a text: '"text' an element or a toast that says just that.
     */
    static final String[][] RULES = {
            {PatchSettings.HIDE_STORIES, "=feed-shelf-content"},
            // (Gift a Sub and Subscribe over the video: only in full screen's layout with chat beside it)
            {PatchSettings.HIDE_PLAYER_GIFTS, "=column-chat-video-overlay-buttons"},
            // (the top gifters strip; the stack of the hype train, predictions, polls and the pinned message)
            {PatchSettings.HIDE_CHAT_TOP, "=chat-top-banner-carousel", "=chat-top-of-chat"},
            // (on-screen celebrations; power-up message effects)
            {PatchSettings.HIDE_CELEBRATIONS, "~celebration", "^chat-message-effect-"},
            // (the message a double tap on the stream gives as it switches chat's layout: English in every language;
            // the snackbar box it sits in is drawn right after it, and only this message's box goes)
            {PatchSettings.HIDE_CHAT_MODE_MESSAGE, "\"Changed to No Chat", "\"Changed to Column Chat", "\"Changed to Chat Overlay",
                    ">snackbar-toast"},
    };
    /** What the script is called in React Native's logs and errors. */
    static final String SOURCE_URL = "morphed-interface.js";
    /** How many test ids debug mode logs at most a start (rows' ids carry channel names: no end otherwise). */
    static final int SEEN_MAX = 3000;
    /** How many elements after a left-out text its box (a ">" rule) may come: React makes a parent after its children. */
    static final int BOX_REACH = 8;

    /** How long React Native's JS thread is held at most for Twitch's script to be queued behind this one. */
    static final long HOLD_MS = 5000;
    /** How long the hold has at most to reach React Native's JS thread (it waits behind work queued earlier). */
    static final long PARK_MS = 2000;
    /** Restarts made here count as starts of Home for this long. */
    static final long RESTART_MS = 30_000;
    static final String SLOW = "Twitch's screens took over " + HOLD_MS / 1000 + " s to load, this start may show errors";
    /** Marks a host whose start took no script (before the rules it was to take): a change of them restarts it. */
    static final String FAILED = "!";

    /** React Native's hosts, each with the rules it last started with ("" for none): what a change restarts. */
    private static final Map<Object, String> HOSTS = new WeakHashMap<>();
    /** The hosts restarted here, and when: their next start (soon after) is a start of Home again. */
    private static final Map<Object, Long> RESTARTING = new WeakHashMap<>();
    /** Each instance's hold on its JS thread, let go once Twitch's script is queued (loaded). */
    private static final Map<Object, CountDownLatch> HOLDS = new WeakHashMap<>();
    /** The exact test ids the last start left out, and when it started: what InterfaceTweaks checks are gone. */
    private static volatile Set<String> leftOut = java.util.Collections.emptySet();
    private static volatile long startedAt;
    /** Whether the Interface patch is in (it calls load): without it, nothing here or in InterfaceTweaks acts. */
    private static volatile boolean patched;
    private static boolean started;
    /** What went wrong, or null: shown on the Interface row until the next start of React Native. */
    private static volatile String problem;
    /** What InterfaceTweaks found wrong on a screen, or null: shown when nothing went wrong with the start itself. */
    private static volatile String screenProblem;

    private InterfacePrelude() {
    }

    /**
     * React Native begins loading Twitch's script (the start of ReactInstance.loadJSBundle): this one goes first.
     * React Native lets go of the calls it buffered until a script ran as soon as the first one has: its JS thread is
     * held until Twitch's script is queued too (loaded, at the method's end), so they reach Twitch's. Never throws: a
     * failure leaves Twitch's screens as they are and says why on the Interface row.
     */
    public static void load(Object reactInstance) {
        patched = true;
        leftOut = java.util.Collections.emptySet(); // (no check with the last start's ids from here)
        startedAt = SystemClock.uptimeMillis();
        setProblem(null);
        Object host = null;
        String rulesKey = "";
        try {
            Context context = App.application();
            if (context == null) throw new IllegalStateException("no app context");
            host = host(reactInstance);
            boolean home;
            synchronized (HOSTS) {
                Long restarted = host == null ? null : RESTARTING.remove(host);
                home = !started || (restarted != null && SystemClock.uptimeMillis() - restarted < RESTART_MS);
                started = true;
            }
            if (home) InterfaceTweaks.newStart(); // (Home opens on its first tab again)
            List<String[]> rules = on();
            rulesKey = key(rules);
            boolean debug = DebugMode.isOn(context);
            if (host == null) setProblem("Twitch's screens weren't found, a change applies when Twitch starts again");
            startedAt = SystemClock.uptimeMillis();
            leftOut = exactIds(rules);
            if (rules.isEmpty() && !debug) {
                if (host != null) started(host, key(rules));
                return; // (nothing to do: Twitch's script runs as it is)
            }
            File file = write(context, script(rules, debug));
            hold(reactInstance);
            // (private in the app: React Native's own Java calls it, this goes past that)
            Method run = reactInstance.getClass().getDeclaredMethod("loadJSBundleFromFile", String.class, String.class);
            run.setAccessible(true);
            run.invoke(reactInstance, file.getAbsolutePath(), SOURCE_URL);
            if (host != null) started(host, key(rules));
            DebugLog.log("Interface: script loaded (" + rules.size() + " changes on)");
        } catch (Throwable t) {
            if (t instanceof InterruptedException) Thread.currentThread().interrupt();
            loaded(reactInstance);
            if (host != null) started(host, FAILED + rulesKey);
            leftOut = java.util.Collections.emptySet();
            Throwable cause = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null
                    ? t.getCause() : t;
            String why = "Twitch's screens couldn't take the changes: " + describe(cause);
            setProblem(why);
            Log.e(App.TAG, "Interface script failed", cause);
            DebugLog.log("Interface: " + why);
        }
    }

    /** Twitch's script is queued (the end of ReactInstance.loadJSBundle): React Native's JS thread goes on. */
    public static void loaded(Object reactInstance) {
        CountDownLatch hold;
        synchronized (HOLDS) {
            hold = HOLDS.remove(reactInstance);
        }
        if (hold != null) hold.countDown();
    }

    /**
     * Holds the instance's JS thread (at most HOLD_MS) until loaded; returns once the hold runs there. React Native's
     * scheduler runs what's queued to it in one go until none is left: queued before the hold runs, this script would
     * run in that go, ahead of the hold; queued after, it waits behind it.
     */
    private static void hold(Object reactInstance) throws ReflectiveOperationException, InterruptedException {
        Object queues = fieldOfType(reactInstance, "ReactQueueConfiguration");
        if (queues == null) throw new IllegalStateException("React Native's queues weren't found");
        Object js = queues.getClass().getMethod("getJSQueueThread").invoke(queues);
        CountDownLatch hold = new CountDownLatch(1), parked = new CountDownLatch(1);
        synchronized (HOLDS) {
            HOLDS.put(reactInstance, hold);
        }
        Runnable wait = () -> {
            parked.countDown();
            try {
                if (!hold.await(HOLD_MS, TimeUnit.MILLISECONDS)) {
                    setProblem(SLOW); // (stays: the start ran without the order kept)
                    DebugLog.log("Interface: " + problem);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        js.getClass().getMethod("runOnQueue", Runnable.class).invoke(js, wait);
        if (!parked.await(PARK_MS, TimeUnit.MILLISECONDS)) {
            throw new IllegalStateException("React Native's JS thread was busy for over " + PARK_MS / 1000 + " s, the changes wait for the next start");
        }
    }

    /** The script in a file of its own content's name: a file being read is never written over. */
    private static File write(Context context, String script) throws java.io.IOException {
        byte[] bytes = script.getBytes(StandardCharsets.UTF_8);
        File file = new File(context.getCacheDir(), "morphed-interface-" + Integer.toHexString(script.hashCode()) + ".js");
        if (file.length() == bytes.length) return file;
        File part = new File(file.getPath() + "." + Thread.currentThread().getId() + ".part"); // (each start its own)
        try {
            try (FileOutputStream out = new FileOutputStream(part)) {
                out.write(bytes);
            }
            if (!part.renameTo(file)) throw new java.io.IOException("couldn't write " + file.getName());
        } finally {
            part.delete(); // (gone once renamed; else what's left of it)
        }
        return file;
    }

    static String describe(Throwable t) {
        return t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ": " + t.getMessage());
    }

    public static boolean patched() {
        return patched;
    }

    /** What went wrong with the Interface changes since React Native last started, or null. */
    public static String problem() {
        String start = problem;
        return start != null ? start : screenProblem;
    }

    private static final Object PROBLEM = new Object();

    private static void setProblem(String what) {
        synchronized (PROBLEM) {
            problem = what;
            if (what == null) screenProblem = null;
        }
    }

    /** What InterfaceTweaks reported starting with this is gone again. */
    static void cleared(String start) {
        synchronized (PROBLEM) {
            if (screenProblem != null && screenProblem.startsWith(start)) screenProblem = null;
        }
    }

    /** InterfaceTweaks found something wrong on a screen: shown until its cause goes or React Native starts again. */
    static void report(String what) {
        synchronized (PROBLEM) {
            if (what.equals(screenProblem)) return;
            screenProblem = what;
        }
        DebugLog.log("Interface: " + what);
    }

    /** The exact test ids left out by the last start, once it has had time to draw (else none). */
    static Set<String> leftOutNow() {
        return SystemClock.uptimeMillis() - startedAt < 3000 ? java.util.Collections.<String>emptySet() : leftOut;
    }

    /**
     * The Interface page closed: each of React Native's hosts that started with other rules than the switches make
     * now restarts (Twitch's own reload), so its screens start with them.
     */
    public static void applyChanges() {
        String wanted = key(on());
        int restarted = 0;
        synchronized (HOSTS) {
            for (Map.Entry<Object, String> started : new ArrayList<>(HOSTS.entrySet())) {
                String had = started.getValue();
                if (had.equals(wanted) || had.equals(FAILED + wanted)) continue; // (a failed start retried only on a change)
                Object host = started.getKey();
                try {
                    RESTARTING.put(host, SystemClock.uptimeMillis());
                    host.getClass().getMethod("reload", String.class).invoke(host, "Interface changes");
                    restarted++;
                } catch (Throwable t) {
                    RESTARTING.remove(host);
                    Throwable cause = t.getCause() != null ? t.getCause() : t;
                    setProblem("Twitch's screens couldn't restart: " + describe(cause));
                    Log.e(App.TAG, "React Native reload failed", cause);
                }
            }
        }
        if (restarted > 0) DebugLog.log("Interface: changes made, " + restarted + " React Native hosts restarted");
    }

    /** A host started with these rules. */
    static void started(Object host, String key) {
        synchronized (HOSTS) {
            HOSTS.put(host, key);
        }
    }

    /** The rules' settings, as one string: two starts with the same are alike. */
    static String key(List<String[]> rules) {
        StringBuilder key = new StringBuilder();
        for (String[] rule : rules) key.append(rule[0]).append(',');
        return key.toString();
    }

    static Set<String> exactIds(List<String[]> rules) {
        Set<String> ids = new java.util.HashSet<>();
        for (String[] rule : rules) {
            for (int i = 1; i < rule.length; i++) {
                if (rule[i].charAt(0) == '=') ids.add(rule[i].substring(1));
            }
        }
        return ids;
    }

    /** The rules of the switches that are on. */
    static List<String[]> on() {
        List<String[]> on = new ArrayList<>();
        for (String[] rule : RULES) {
            if (PatchSettings.get(rule[0])) on.add(rule);
        }
        return on;
    }

    /**
     * The script: it wraps the module system's define (__d, set by Twitch's script), so every module's exports are
     * seen as it's made; React's createElement and the JSX runtime's jsx and jsxs are wrapped to make nothing of an
     * element whose testID is left out, or that says a text left out (as a prop the element shows, or its one child),
     * and of the box (a ">" rule's test id) such a text sits in, made within BOX_REACH elements after it;
     * React Native's ToastAndroid is wrapped to show no toast that says one. With debug on, each test id is logged the
     * first time it's drawn, and each text left out as it is.
     */
    static String script(List<String[]> rules, boolean debug) {
        StringBuilder exact = new StringBuilder(), starts = new StringBuilder(), has = new StringBuilder();
        StringBuilder texts = new StringBuilder(), boxes = new StringBuilder();
        for (String[] rule : rules) {
            for (int i = 1; i < rule.length; i++) {
                char kind = rule[i].charAt(0);
                StringBuilder into = kind == '=' ? exact : kind == '^' ? starts : kind == '"' ? texts
                        : kind == '>' ? boxes : has;
                if (into.length() > 0) into.append(',');
                into.append(quote(rule[i].substring(1)));
            }
        }
        return "(function(g){'use strict';\n"
                + "var EXACT={};[" + exact + "].forEach(function(id){EXACT[id]=1;});\n"
                + "var STARTS=[" + starts + "],HAS=[" + has + "],DEBUG=" + debug + ",SEEN={},seen=0;\n"
                + "var TEXT={},TEXTS=0;[" + texts + "].forEach(function(t){TEXT[t]=1;TEXTS++;});\n"
                + "var BOX={},boxed=0;[" + boxes + "].forEach(function(id){BOX[id]=1;});\n"
                + "function log(m){try{if(typeof g.nativeLoggingHook==='function')g.nativeLoggingHook('TwitchMorphed '+m,1);}catch(e){}}\n"
                + "function said(v){if(typeof v==='string')return TEXT[v]===1;return Array.isArray(v)&&v.length===1&&said(v[0]);}\n"
                + "function saysOut(p,c){if(TEXTS===0)return false;var t=null;\n"
                + " if(c!==undefined&&said(c))t=c;else if(p!=null){var k=['children','message','text','title','label'];\n"
                + "  for(var i=0;i<k.length&&t===null;i++)if(said(p[k[i]]))t=p[k[i]];}\n"
                + " if(t===null)return false;log('left out the element saying '+t);return true;}\n"
                + "function out(p){if(p==null)return false;var id=p.testID;if(typeof id!=='string')return false;\n"
                + " if(DEBUG&&!SEEN[id]&&seen<" + SEEN_MAX + "){SEEN[id]=1;seen++;log('testID '+id);}\n"
                + " if(EXACT[id]===1)return true;var i;for(i=0;i<STARTS.length;i++)if(id.indexOf(STARTS[i])===0)return true;\n"
                + " for(i=0;i<HAS.length;i++)if(id.indexOf(HAS[i])>=0)return true;return false;}\n"
                + "function wrap(e,name){var f=e[name];if(typeof f!=='function'||f.__morphed)return;\n"
                + " var w=function(t,p){if(out(p))return null;\n"
                + "  if(boxed>0){boxed--;if(p!=null&&BOX[p.testID]===1){boxed=0;log('left out its box '+p.testID);return null;}}\n"
                + "  if(saysOut(p,arguments.length===3?arguments[2]:undefined)){boxed=" + BOX_REACH + ";return null;}\n"
                + "  return f.apply(this,arguments);};w.__morphed=true;\n"
                + " try{e[name]=w;}catch(x){log('could not wrap '+name+': '+x);}}\n"
                + "function quiet(e,name){var f=e[name];if(typeof f!=='function'||f.__morphed)return;\n"
                + " var w=function(m){if(said(m)){log('left out the toast saying '+m);return;}return f.apply(this,arguments);};w.__morphed=true;\n"
                + " try{e[name]=w;}catch(x){log('could not wrap '+name+': '+x);}}\n"
                + "function toasts(e){if(TEXTS===0||e==null||typeof e!=='object')return;\n"
                + " if(typeof e.show==='function'&&typeof e.showWithGravity==='function'){quiet(e,'show');quiet(e,'showWithGravity');quiet(e,'showWithGravityAndOffset');}}\n"
                + "function patch(e){if(e==null||(typeof e!=='object'&&typeof e!=='function'))return;\n"
                + " toasts(e);toasts(e.default);\n"
                + " if(typeof e.jsx==='function'&&typeof e.jsxs==='function'){wrap(e,'jsx');wrap(e,'jsxs');}\n"
                + " if(typeof e.createElement==='function'&&typeof e.cloneElement==='function'&&e.Component)wrap(e,'createElement');}\n"
                + "function factory(f){if(typeof f!=='function')return f;return function(){var r=f.apply(this,arguments);\n"
                + " try{var m=arguments[4];if(m)patch(m.exports);}catch(x){log('module check failed: '+x);}return r;};}\n"
                + "var define;Object.defineProperty(g,'__d',{configurable:true,get:function(){return define;},\n"
                + " set:function(d){define=typeof d!=='function'?d:function(){arguments[0]=factory(arguments[0]);return d.apply(this,arguments);};}});\n"
                + "log('interface script on');\n"
                + "})(typeof globalThis!=='undefined'?globalThis:this);\n";
    }

    /** A JS string literal of s (test ids: plain, but quoted fully all the same). */
    static String quote(String s) {
        StringBuilder out = new StringBuilder("'");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\'' || c == '\\') out.append('\\').append(c);
            else if (c < 0x20 || c > 0x7e) out.append(String.format("\\u%04x", (int) c));
            else out.append(c);
        }
        return out.append('\'').toString();
    }

    /** The host (ReactHostImpl) behind a React Native instance: its context's host field, found by type. */
    private static Object host(Object reactInstance) throws IllegalAccessException {
        Object context = fieldOfType(reactInstance, "BridgelessReactContext");
        return context == null ? null : fieldOfType(context, "ReactHostImpl");
    }

    private static Object fieldOfType(Object owner, String typeName) throws IllegalAccessException {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getType().getSimpleName().equals(typeName)) continue;
                field.setAccessible(true);
                return field.get(owner);
            }
        }
        return null;
    }
}
