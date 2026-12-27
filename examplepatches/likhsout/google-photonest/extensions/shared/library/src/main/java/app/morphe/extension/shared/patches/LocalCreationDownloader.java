package app.morphe.extension.shared.patches;

import android.accounts.*;
import android.annotation.SuppressLint;
import android.content.*;
import android.graphics.Bitmap;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import java.io.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.net.HttpURLConnection;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

import app.morphe.extension.shared.diagnostics.SafeLog;
import app.morphe.extension.shared.patches.storage.LocalLibraryIndex;
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings;
import app.morphe.extension.shared.requests.TrustedGoogleMedia;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;

/** Intercepts saving memory/MFY/hero collages locally into {@code Pictures/Google Photos} and hosts DCIM decoupling hooks. */
public class LocalCreationDownloader {
    public static boolean isPatchIncluded() { return false; }
    public static boolean isDcimControlIncluded() { return false; }
    public static final String ACTION_CLEAR_SAVED_MEMORIES = "app.morphe.action.CLEAR_SAVED_MEMORIES";

    private static final String TAG = "LocalCreationDownloader", PREFS_NAME = "morphe_saved_creations",
            PREF_KEY_DCIM_DECOUPLING = "morphe_dcim_decoupling_enabled";
    private static final int MAX_TRACKED_CREATIONS = 256;
    private static final long MIN_TS_MS = 946684800000L;
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Set<String> sSavedKeys = Collections.synchronizedSet(new HashSet<>()),
            sSavingKeys = Collections.synchronizedSet(new HashSet<>());
    private static final Pattern ID_VALUE_PATTERN = Pattern.compile("idValue=(\\d+)"),
            MEDIA_KEY_SHORT_PATTERN = Pattern.compile("(?:mediaKey='|dedupKey='|itm:)([A-Za-z0-9_-]{10,})"),
            FIFE_URL_PATTERN = Pattern.compile("https?://[a-zA-Z0-9.-]*googleusercontent\\.com/[^'\"\\s,\\]\\}]+"),
            GENERAL_URL_PATTERN = Pattern.compile("https?://[^'\"\\s,\\]\\}]+"),
            MEDIA_KEY_LONG_PATTERN = Pattern.compile("(?:mediaKey='|itm:)([A-Za-z0-9_-]{20,})");

    private static <K, V> Map<K, V> lruMap() {
        return Collections.synchronizedMap(new LinkedHashMap<K, V>(32, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<K, V> e) { return size() > MAX_TRACKED_CREATIONS; }
        });
    }

    private static final Map<String, Object> sCardMediaMap = lruMap(), sIdMediaMap = lruMap(), sCardWsfMap = lruMap();
    private static final Map<String, String> sIdCardMap = lruMap();
    private static final Map<Object, Object> sWsfMediaMap = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, String> sWsfCardMap = Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile Boolean sDcimDecouplingEnabled;
    private static volatile boolean sReceiverRegistered, sStatusInterfaceResolved;
    private static volatile Context sAppContext;
    private static volatile WeakReference<Object> sCurrentMfyMixin, sCurrentPresenter;
    private static volatile Object sCurrentMfyDelegate;
    private static Class<?> sCachedStatusInterface;

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE); }

    private static Context resolveAppContext(Context hint) {
        Context app = hint != null ? hint.getApplicationContext() : getApplicationContext();
        if (app != null) { sAppContext = app; ensureReceiverRegistered(app); }
        return app;
    }

    private static void copyStream(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[16384]; int len;
        while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
        out.flush();
    }

    private static void finishSaveToast(Context app, boolean ok) {
        MorpheUiPrimitives.toast(app, ok ? "Saved creation to Google Photos" : "Failed to save creation");
    }

    private static void pruneSavedKeys(boolean removeCardKeys) {
        synchronized (sSavedKeys) {
            for (Iterator<String> it = sSavedKeys.iterator(); it.hasNext(); ) {
                String k = it.next();
                if (removeCardKeys ? k.startsWith("card_") : !(k.startsWith("card_") || sCardMediaMap.containsKey(k))) it.remove();
            }
        }
    }

    public static synchronized void clearMfySavedRegistry(Context context) {
        Context ctx = resolveAppContext(context);
        if (ctx != null) {
            SharedPreferences p = prefs(ctx); SharedPreferences.Editor ed = p.edit();
            for (String key : p.getAll().keySet()) {
                if (key.startsWith("card_")) { String raw = key.substring(5); ed.remove(key).remove(raw); sSavedKeys.remove(key); sSavedKeys.remove(raw); }
                else if (sCardMediaMap.containsKey(key)) { ed.remove(key); sSavedKeys.remove(key); sSavedKeys.remove("card_" + key); }
            }
            ed.commit();
            try {
                File[] accts = new File(ctx.getFilesDir(), "accountstorage").listFiles();
                if (accts != null) for (File acct : accts) {
                    File pb = new File(acct, "protodb/made_for_you_creation_initial_data.pb");
                    if (pb.exists() && pb.delete()) SafeLog.i(TAG, "Deleted MFY initial data pb: " + pb.getAbsolutePath());
                }
            } catch (Throwable t) { SafeLog.w(TAG, "Error deleting mfy initial data pb", t); }
        }
        pruneSavedKeys(true);
        synchronized (sCardMediaMap) { for (String id : new ArrayList<>(sCardMediaMap.keySet())) sSavedKeys.remove(id); }
        sCardMediaMap.clear(); sWsfMediaMap.clear(); sIdMediaMap.clear(); sIdCardMap.clear(); sWsfCardMap.clear(); sCardWsfMap.clear();

        Object mixin = sCurrentMfyMixin != null ? sCurrentMfyMixin.get() : null;
        if (mixin != null) writeStateFlow(getStateFlowObject(mixin, getBoundMfyMixinStateFlowField()), new HashMap<>());
        Object pres = sCurrentPresenter != null ? sCurrentPresenter.get() : sCurrentMfyDelegate;
        if (pres != null) MAIN_HANDLER.post(() -> {
            updatePresenterSets(pres, null, null, false);
            updatePresenterStateFlow(pres, null, null, false);
            invokePresenterRefresh(pres);
        });
        SafeLog.i(TAG, "Cleared MFY saved creations registry.");
    }

    public static synchronized void clearStorySavedRegistry(Context context) {
        Context ctx = resolveAppContext(context);
        if (ctx != null) {
            SharedPreferences p = prefs(ctx); SharedPreferences.Editor ed = p.edit();
            for (String key : p.getAll().keySet()) if (!key.startsWith("card_") && !sCardMediaMap.containsKey(key)) ed.remove(key);
            ed.commit();
        }
        pruneSavedKeys(false);
        SafeLog.i(TAG, "Cleared Story saved creations registry.");
    }

    public static synchronized void clearSavedRegistry(Context context) { clearMfySavedRegistry(context); clearStorySavedRegistry(context); }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private static void ensureReceiverRegistered(Context context) {
        if (sReceiverRegistered || context == null) return;
        synchronized (LocalCreationDownloader.class) {
            if (sReceiverRegistered) return;
            try {
                Context app = context.getApplicationContext();
                BroadcastReceiver rec = new BroadcastReceiver() {
                    @Override public void onReceive(Context c, Intent i) {
                        if (i != null && ACTION_CLEAR_SAVED_MEMORIES.equals(i.getAction())) {
                            clearSavedRegistry(c);
                            MAIN_HANDLER.post(() -> MorpheUiPrimitives.toast(c, "Morphe: Saved memories registry reset"));
                        }
                    }
                };
                IntentFilter f = new IntentFilter(ACTION_CLEAR_SAVED_MEMORIES);
                if (Build.VERSION.SDK_INT >= 33) app.registerReceiver(rec, f, Context.RECEIVER_NOT_EXPORTED);
                else app.registerReceiver(rec, f);
                sReceiverRegistered = true;
            } catch (Throwable t) { SafeLog.w(TAG, "Failed registering clear receiver", t); }
        }
    }

    public static boolean onSaveRequested(Object mixin, Object mediaList) {
        if (mixin == null || !(mediaList instanceof Collection)) return false;
        Collection<?> items = (Collection<?>) mediaList;
        if (items.isEmpty()) return false;
        try {
            Context app = resolveAppContext((Context) findFieldValByType(mixin, Context.class));
            boolean allSaved = true, hasItem = false;
            for (Object media : items) { if (media != null) { hasItem = true; if (!isCreationSaved(media)) allSaved = false; } }
            if (!hasItem) return false;
            if (allSaved) { notifySaveSuccess(mixin, mediaList, SystemClock.elapsedRealtime()); notifyStoryUi(mixin); return true; }
            long startMs = SystemClock.elapsedRealtime();
            Set<String> saving = new HashSet<>();
            for (Object media : items) if (media != null) {
                String ik = extractItemKey(media); if (ik != null) saving.add(ik);
                CreationTime t = extractCreationTime(media); if (t != null && t.utcMs > 0) saving.add("file_" + getOfficialCollageFileName(t));
            }
            sSavingKeys.addAll(saving); notifySaveStarted(mixin, mediaList); notifyStoryUi(mixin);

            EXECUTOR.execute(() -> {
                int ok = 0; for (Object media : items) if (media != null && app != null && saveSingleItem(app, media)) ok++;
                int saved = ok;
                MAIN_HANDLER.post(() -> {
                    sSavingKeys.removeAll(saving);
                    if (saved > 0) {
                        for (Object media : items) if (media != null) {
                            CreationTime t = extractCreationTime(media);
                            recordSavedItem(app, extractItemKey(media), null, (t != null && t.utcMs > 0) ? getOfficialCollageFileName(t) : null);
                        }
                        notifySaveSuccess(mixin, mediaList, startMs); notifyStoryUi(mixin);
                    }
                    finishSaveToast(app, saved > 0);
                });
            });
            return true;
        } catch (Throwable t) { SafeLog.e(TAG, "Error during onSaveRequested", t); return false; }
    }

    private static void completeMfySavedUi(Object pres, Object mfyMixin, String id) {
        recordCardSaved(id);
        if (pres != null) updateMfyCardTileState(pres, id, true, false);
        updateMfySaveStatus(mfyMixin, id, true);
        MAIN_HANDLER.postDelayed(() -> {
            if (pres != null) { updateMfyCardTileState(pres, id, true, true); invokePresenterRefresh(pres); }
            updateMfySaveStatus(mfyMixin, id, null);
        }, 700);
    }

    public static boolean onMfySaveRequested(Object mfyMixin, Object mediaItem, String id) {
        if (mfyMixin == null || mediaItem == null) return false;
        try {
            sCurrentMfyMixin = new WeakReference<>(mfyMixin);
            Context app = resolveAppContext((Context) findFieldValByType(mfyMixin, Context.class));
            Object pres = sCurrentPresenter != null ? sCurrentPresenter.get() : sCurrentMfyDelegate;
            if (pres != null) updateMfyCardTileState(pres, id, false, false);
            updateMfySaveStatus(mfyMixin, id, false);
            if (isCreationSaved(mediaItem) || isCardSaved(id)) { completeMfySavedUi(pres, mfyMixin, id); return true; }
            CreationTime t = extractCreationTime(mediaItem);
            if (app != null) recordSavedItem(app, extractItemKey(mediaItem), id, (t != null && t.utcMs > 0) ? getOfficialCollageFileName(t) : null);
            EXECUTOR.execute(() -> {
                if (app == null) return;
                boolean ok = saveSingleItem(app, mediaItem);
                MAIN_HANDLER.post(() -> {
                    finishSaveToast(app, ok);
                    if (ok) completeMfySavedUi(pres, mfyMixin, id);
                    else {
                        if (pres != null) updateMfyCardTileState(pres, id, null, false);
                        updateMfySaveStatus(mfyMixin, id, null);
                    }
                });
            });
            return true;
        } catch (Throwable t) { SafeLog.e(TAG, "Error during onMfySaveRequested", t); return false; }
    }

    // Patch-time bound MFY & MediaUriProvider symbols (rewritten via returnEarly; keep names exact).
    private static String getBoundStatusInterfaceClass() { return ""; }
    private static String getBoundSavedStatusClass() { return ""; }
    private static String getBoundSavedStatusField() { return "a"; }
    private static String getBoundSavingStatusClass() { return ""; }
    private static String getBoundSavingStatusField() { return "a"; }
    private static String getBoundTileStatusField() { return "f"; }
    private static String getBoundTileCtorFields() { return ""; }
    private static String getBoundStateWrapperCtorFields() { return ""; }
    private static String getBoundMfyMixinStateFlowField() { return "b"; }
    private static String getBoundMfyMixinPendingMapField() { return "d"; }
    private static String getBoundStateFlowGetMethod() { return "e"; }
    private static String getBoundStateFlowSetMethod() { return "f"; }
    private static String getBoundPresenterStateFlowField() { return "m"; }
    private static String getBoundPresenterRefreshMethod() { return "l"; }
    private static String getBoundPresenterPendingSetField() { return "E"; }
    private static String getBoundPresenterSavedSetField() { return "j"; }
    private static String getBoundPresenterMediaMapField() { return "k"; }
    private static String getBoundMediaUriProviderClass() { return ""; }
    private static String getBoundQualityEnumClass() { return ""; }
    private static String getBoundQualityOriginalField() { return "d"; }

    private static Object getFieldValue(Object target, String name) {
        if (target == null || name == null || name.isEmpty()) return null;
        try { Field f = target.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(target); }
        catch (Throwable ignored) { return null; }
    }

    private static Field findFieldOfType(Object owner, Class<?> type) {
        if (owner == null) return null;
        for (Field f : owner.getClass().getDeclaredFields()) if (type.isAssignableFrom(f.getType())) { f.setAccessible(true); return f; }
        return null;
    }

    private static Object findFieldValByType(Object owner, Class<?> type) {
        Field f = findFieldOfType(owner, type);
        if (f == null) return null;
        try { return f.get(owner); } catch (Throwable ignored) { return null; }
    }

    private static Object invokeZeroArg(Object target, String... names) {
        if (target == null) return null;
        for (String n : names) if (n != null && !n.isEmpty()) try {
            Method m = target.getClass().getMethod(n); m.setAccessible(true); return m.invoke(target);
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object unwrapWrapper(Object w) { Object v = invokeZeroArg(w, "a", "get"); return v != null ? v : w; }

    private static boolean hasMethod(Class<?> c, String n, Class<?>... p) {
        try { c.getMethod(n, p); return true; } catch (NoSuchMethodException e) { return false; }
    }

    private static Object getStateFlowObject(Object owner, String boundField) {
        if (owner == null) return null;
        Object bound = getFieldValue(owner, boundField);
        if (bound != null) return bound;
        for (Field f : owner.getClass().getDeclaredFields()) try {
            f.setAccessible(true); Object v = f.get(owner);
            if (v != null && ((hasMethod(v.getClass(), getBoundStateFlowGetMethod()) && hasMethod(v.getClass(), getBoundStateFlowSetMethod(), Object.class))
                    || (hasMethod(v.getClass(), "getValue") && hasMethod(v.getClass(), "setValue", Object.class)))) return v;
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object readStateFlow(Object flow) { return invokeZeroArg(flow, getBoundStateFlowGetMethod(), "getValue"); }

    private static boolean writeStateFlow(Object flow, Object value) {
        if (flow == null) return false;
        for (String n : new String[]{getBoundStateFlowSetMethod(), "setValue"}) try {
            flow.getClass().getMethod(n, Object.class).invoke(flow, value); return true;
        } catch (Throwable ignored) {}
        return false;
    }

    private static void invokePresenterRefresh(Object pres) {
        if (pres != null) try { pres.getClass().getMethod(getBoundPresenterRefreshMethod(), boolean.class).invoke(pres, false); } catch (Throwable ignored) {}
    }

    private static Class<?> getStatusInterface(ClassLoader cl) {
        if (sStatusInterfaceResolved) return sCachedStatusInterface;
        for (String iface : ToolkitBindings.candidates(getBoundStatusInterfaceClass(), "tac", "ssf", "slm", "soc")) {
            try { sCachedStatusInterface = Class.forName(iface, true, cl); break; } catch (Throwable ignored) {}
        }
        sStatusInterfaceResolved = true;
        return sCachedStatusInterface;
    }

    private static Object resolveStatusObject(boolean saved) {
        ClassLoader cl = LocalCreationDownloader.class.getClassLoader();
        Class<?> iface = getStatusInterface(cl);
        List<String> clsList = saved ? ToolkitBindings.candidates(getBoundSavedStatusClass(), "tab", "sse", "sob", "sll")
                : ToolkitBindings.candidates(getBoundSavingStatusClass(), "taa", "ssd", "soa", "slk");
        String fn = saved ? getBoundSavedStatusField() : getBoundSavingStatusField();
        if (fn == null || fn.isEmpty()) fn = "a";
        for (String cn : clsList) try {
            Class<?> c = Class.forName(cn, true, cl);
            if (Parcelable.class.isAssignableFrom(c) && (iface == null || iface.isAssignableFrom(c))) {
                Field f = c.getDeclaredField(fn); f.setAccessible(true); Object v = f.get(null); if (v != null) return v;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static String extractCardIdFromSna(Object sna) {
        if (sna == null) return null;
        Object a = getFieldValue(sna, "a");
        if (a instanceof String) return (String) a;
        return (String) findFieldValByType(sna, String.class);
    }

    private static Object rebuildWithCtor(Object orig, String[] fields, String overrideField, boolean overrideList, Object overrideVal) {
        if (orig == null) return null;
        try {
            Class<?> c = orig.getClass(); Object[] args = new Object[fields.length];
            for (int i = 0; i < fields.length; i++) {
                String fn = fields[i];
                if (overrideField != null && fn.equals(overrideField)) args[i] = overrideVal;
                else { Field f = c.getDeclaredField(fn); f.setAccessible(true); args[i] = (overrideList && List.class.isAssignableFrom(f.getType())) ? overrideVal : f.get(orig); }
            }
            for (Constructor<?> ctor : c.getConstructors()) if (ctor.getParameterTypes().length == args.length) { ctor.setAccessible(true); return ctor.newInstance(args); }
        } catch (Throwable t) { SafeLog.w(TAG, "Failed rebuilding object via ctor", t); }
        return null;
    }

    public static void updateMfyCardTileState(Object pres, String cardId, Boolean saved, boolean remove) {
        if (pres == null || cardId == null) return;
        try {
            Object flow = getStateFlowObject(pres, getBoundPresenterStateFlowField()), curSny = readStateFlow(flow);
            Field aF = findFieldOfType(curSny, List.class); if (aF == null) return;
            List<?> tiles = (List<?>) aF.get(curSny); if (tiles == null || tiles.isEmpty()) return;
            String to = getBoundTileCtorFields(), wo = getBoundStateWrapperCtorFields();
            String[] tf = (to != null && !to.isEmpty()) ? to.split(",") : new String[]{"a", "b", "c", "h", "d", "e", "f", "g"};
            String[] wf = (wo != null && !wo.isEmpty()) ? wo.split(",") : new String[]{"d", "a", "b", "c"};
            Object stObj = saved != null ? resolveStatusObject(saved) : null;
            List<Object> newTiles = new ArrayList<>(); boolean found = false;
            for (Object tile : tiles) {
                if (tile == null) continue;
                if (cardId.equals(extractCardIdFromSna(tile))) {
                    found = true;
                    if (!remove) { Object up = rebuildWithCtor(tile, tf, getBoundTileStatusField(), false, stObj); newTiles.add(up != null ? up : tile); }
                } else newTiles.add(tile);
            }
            if (found) { Object ns = rebuildWithCtor(curSny, wf, null, true, newTiles); if (ns != null) writeStateFlow(flow, ns); }
        } catch (Throwable t) { SafeLog.w(TAG, "Error in updateMfyCardTileState", t); }
    }

    private static Map<Object, Object> copySanitizedStatusMap(Object cur) {
        Map<Object, Object> nm = (cur instanceof Map) ? new HashMap<>((Map<?, ?>) cur) : new HashMap<>();
        Class<?> iface = getStatusInterface(LocalCreationDownloader.class.getClassLoader());
        for (Iterator<Map.Entry<Object, Object>> it = nm.entrySet().iterator(); it.hasNext(); ) {
            Object v = it.next().getValue();
            if (!(v instanceof Parcelable) || (iface != null && !iface.isInstance(v))) it.remove();
        }
        return nm;
    }

    public static void onMfyMixinBound(Object mfyMixin) {
        if (mfyMixin == null) return;
        try {
            sCurrentMfyMixin = new WeakReference<>(mfyMixin);
            Context ctx = getApplicationContext(); if (ctx == null) return;
            Map<String, ?> all = prefs(ctx).getAll(); if (all == null || all.isEmpty()) return;
            Object flow = getStateFlowObject(mfyMixin, getBoundMfyMixinStateFlowField()), savedObj = resolveStatusObject(true);
            if (flow == null || !(savedObj instanceof Parcelable)) return;
            Map<Object, Object> nm = copySanitizedStatusMap(readStateFlow(flow)); boolean changed = false;
            for (String k : all.keySet()) {
                if (k.startsWith("card_")) { nm.put(k.substring(5), savedObj); changed = true; }
                else if (k.startsWith("itm:")) { nm.put(k, savedObj); changed = true; }
            }
            if (changed) writeStateFlow(flow, nm);
        } catch (Throwable t) { SafeLog.w(TAG, "Error in onMfyMixinBound", t); }
    }

    private static void updateMfySaveStatus(Object mfyMixin, String id, Boolean saved) {
        if (mfyMixin == null || id == null) return;
        try {
            Object flow = getStateFlowObject(mfyMixin, getBoundMfyMixinStateFlowField());
            if (flow != null) {
                Map<Object, Object> nm = copySanitizedStatusMap(readStateFlow(flow));
                if (saved == null) nm.remove(id);
                else { Object st = resolveStatusObject(saved); if (st instanceof Parcelable) nm.put(id, st); }
                writeStateFlow(flow, nm);
            }
            Object pending = getFieldValue(mfyMixin, getBoundMfyMixinPendingMapField());
            if (pending instanceof Map) ((Map<?, ?>) pending).remove(id);
        } catch (Throwable t) { SafeLog.w(TAG, "Could not update MFY status for " + id, t); }
    }

    public static boolean isCardSaved(String cardId) {
        if (cardId == null) return false;
        if (sSavedKeys.contains("card_" + cardId) || sSavedKeys.contains(cardId)) return true;
        Context ctx = getApplicationContext();
        if (ctx != null) {
            SharedPreferences p = prefs(ctx);
            if (p.getBoolean("card_" + cardId, false) || p.getBoolean(cardId, false)) { sSavedKeys.add("card_" + cardId); sSavedKeys.add(cardId); return true; }
        }
        return false;
    }

    public static void recordCardSaved(String cardId) {
        if (cardId == null) return;
        sSavedKeys.add("card_" + cardId); sSavedKeys.add(cardId);
        Context ctx = getApplicationContext();
        if (ctx != null) try { prefs(ctx).edit().putBoolean("card_" + cardId, true).putBoolean(cardId, true).commit(); } catch (Throwable ignored) {}
    }

    public static void onMfyDelegateInit(Object delegate) { if (delegate != null) { sCurrentMfyDelegate = delegate; sCurrentPresenter = new WeakReference<>(delegate); } }
    public static Object onMfyLoadCreations(Object snnDelegate, Object sngResult) { return sngResult; }

    public static boolean shouldFilterMfyCard(Object pres, String cardId, Object mediaItem) {
        onMfyDelegateInit(pres);
        if (cardId == null) return false;
        if (mediaItem != null) sCardMediaMap.put(cardId, mediaItem);
        try {
            if (isCreationSaved(mediaItem) || isCardSaved(cardId)) { recordCardSaved(cardId); updatePresenterSets(pres, cardId, null, true); return true; }
        } catch (Throwable t) { SafeLog.w(TAG, "Error in shouldFilterMfyCard", t); }
        return false;
    }

    public static void onCheckHeroCardSaved(Object pres, String cardId, Object mediaItem) { shouldFilterMfyCard(pres, cardId, mediaItem); }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void updatePresenterSets(Object pres, Object cardId, Object wsf, boolean saved) {
        if (pres == null) return;
        try {
            String pPend = getBoundPresenterPendingSetField();
            for (Field f : pres.getClass().getDeclaredFields()) {
                f.setAccessible(true); Object setObj = f.get(pres); if (setObj == null) continue;
                boolean isE = pPend.equals(f.getName()), isJ = getBoundPresenterSavedSetField().equals(f.getName());
                if (!isE && !isJ && !Set.class.isAssignableFrom(f.getType()) && !f.getType().getName().contains("KeySetView")) continue;
                boolean add = (isE && !saved) || (!isE && saved), clr = !isE && !saved && cardId == null && wsf == null;
                if (setObj instanceof Set) {
                    Set set = (Set) setObj;
                    if (add) { if (cardId != null) set.add(cardId); if (wsf != null) set.add(wsf); }
                    else { if (cardId != null) set.remove(cardId); if (wsf != null) set.remove(wsf); if (clr) set.clear(); }
                } else try {
                    String target = add ? "add" : "remove";
                    for (Method sm : setObj.getClass().getMethods()) if (sm.getParameterTypes().length == 1 && target.equals(sm.getName())) {
                        if (cardId != null) sm.invoke(setObj, cardId); if (wsf != null) sm.invoke(setObj, wsf); break;
                    }
                    if (clr) setObj.getClass().getMethod("clear").invoke(setObj);
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) { SafeLog.w(TAG, "Error updating presenter sets", t); }
    }

    private static void updatePresenterStateFlow(Object pres, Object cardId, Object wsf, boolean saved) {
        if (pres == null) return;
        try {
            Object stObj = resolveStatusObject(saved), flow = getStateFlowObject(pres, getBoundPresenterStateFlowField()), qln = readStateFlow(flow);
            Field aF = findFieldOfType(qln, List.class); List<?> list = aF != null ? (List<?>) aF.get(qln) : null;
            if (list == null) return;
            boolean changed = false; List<Object> newList = new ArrayList<>();
            for (Object card : list) {
                if (card == null) continue;
                boolean match = cardId == null && wsf == null && !saved;
                if (!match) for (Field cf : card.getClass().getDeclaredFields()) {
                    cf.setAccessible(true); Object cv = cf.get(card);
                    if ((wsf != null && wsf.equals(cv)) || (cardId != null && cardId.equals(cv))) match = true;
                }
                if (match && stObj != null) for (Field cf : card.getClass().getDeclaredFields()) {
                    if (cf.getType().isInstance(stObj)) { cf.setAccessible(true); cf.set(card, stObj); changed = true; }
                }
                newList.add(card);
            }
            if (changed) { aF.set(qln, newList); writeStateFlow(flow, qln); }
        } catch (Throwable t) { SafeLog.w(TAG, "Error updating presenter StateFlow", t); }
    }

    public static void onCreateHeroSaveRequested(Object pres, Object wsf) {
        if (pres == null || wsf == null) return;
        try {
            sCurrentPresenter = new WeakReference<>(pres);
            Object mediaItem = sWsfMediaMap.get(wsf); String cid = sWsfCardMap.get(wsf);
            if (mediaItem == null) { Object km = getFieldValue(pres, getBoundPresenterMediaMapField()); if (km instanceof Map) mediaItem = ((Map<?, ?>) km).get(wsf); }
            if (mediaItem == null || cid == null) {
                Matcher m = ID_VALUE_PATTERN.matcher(wsf.toString());
                if (m.find()) { String iv = m.group(1); if (mediaItem == null) mediaItem = sIdMediaMap.get(iv); if (cid == null) cid = sIdCardMap.get(iv); }
            }
            if (cid == null || mediaItem == null) {
                Object qln = readStateFlow(getStateFlowObject(pres, getBoundPresenterStateFlowField()));
                List<?> list = (List<?>) findFieldValByType(qln, List.class);
                if (list != null) for (Object card : list) if (card != null) {
                    boolean matches = false; String foundId = null;
                    for (Field cf : card.getClass().getDeclaredFields()) {
                        cf.setAccessible(true); Object cv = cf.get(card);
                        if (wsf.equals(cv)) matches = true; else if (cv instanceof String && ((String) cv).startsWith("itm:")) foundId = (String) cv;
                    }
                    if (matches && foundId != null) { cid = foundId; if (mediaItem == null) mediaItem = sCardMediaMap.get(foundId); }
                }
            }
            if (mediaItem == null && cid != null) mediaItem = sCardMediaMap.get(cid);
            if (cid == null) cid = mediaItem != null ? extractItemKey(mediaItem) : ("hero_" + Math.abs(wsf.toString().hashCode()));
            updatePresenterSets(pres, cid, wsf, false); updatePresenterStateFlow(pres, cid, wsf, false);
            Object mixin = sCurrentMfyMixin != null ? sCurrentMfyMixin.get() : null;
            if (mixin != null) updateMfySaveStatus(mixin, cid, false);
            Context app = resolveAppContext((Context) findFieldValByType(pres, Context.class));
            if (app == null || mediaItem == null) return;
            Object finalMedia = mediaItem; String finalCid = cid;
            EXECUTOR.execute(() -> {
                boolean ok = saveSingleItem(app, finalMedia);
                MAIN_HANDLER.post(() -> {
                    if (ok) {
                        recordCardSaved(finalCid); updatePresenterSets(pres, finalCid, wsf, true); updatePresenterStateFlow(pres, finalCid, wsf, true);
                        Object curMixin = sCurrentMfyMixin != null ? sCurrentMfyMixin.get() : null;
                        if (curMixin != null) updateMfySaveStatus(curMixin, finalCid, true);
                        invokePresenterRefresh(pres);
                    }
                    finishSaveToast(app, ok);
                });
            });
        } catch (Throwable t) { SafeLog.w(TAG, "Error in onCreateHeroSaveRequested", t); }
    }

    public static class CreationTime {
        public final long utcMs, tzOffsetMs;
        public CreationTime(long utcMs, long tzOffsetMs) { this.utcMs = utcMs; this.tzOffsetMs = tzOffsetMs; }
        public String formatLocalFileName() { return fmtTs(utcMs, tzOffsetMs != 0 ? new SimpleTimeZone((int) tzOffsetMs, "photo_tz") : TimeZone.getDefault(), "yyyyMMdd_HHmmss"); }
        public String formatUtcFileName() { return fmtTs(utcMs, TimeZone.getTimeZone("UTC"), "yyyyMMdd_HHmmss"); }
    }

    private static String fmtTs(long ms, TimeZone tz, String pat) { SimpleDateFormat sdf = new SimpleDateFormat(pat, Locale.US); sdf.setTimeZone(tz); return sdf.format(new Date(ms)); }

    private static boolean hasSavedFile(SharedPreferences prefs, File dir, String key, String fn) {
        if (fn != null && !new File(dir, fn).exists()) return false;
        if (sSavedKeys.contains(key)) return true;
        if (prefs != null && (prefs.getBoolean(key, false) || prefs.getBoolean(key + "_saved", false))) {
            sSavedKeys.add(key); return true;
        }
        return false;
    }

    public static boolean isCreationSaved(Object mediaItem) {
        if (mediaItem == null) return false;
        try {
            Context ctx = resolveAppContext(null); String key = extractItemKey(mediaItem); CreationTime t = extractCreationTime(mediaItem);
            String fn = (t != null && t.utcMs > 0) ? getOfficialCollageFileName(t) : null,
                    afn = (t != null && t.utcMs > 0) ? ("IMG_" + t.formatLocalFileName() + "-ANIMATION.mp4") : null;
            if ((key != null && sSavingKeys.contains(key)) || (fn != null && sSavingKeys.contains("file_" + fn))
                    || (afn != null && sSavingKeys.contains("file_" + afn))) return false;
            File gp = getGooglePhotosDir(); SharedPreferences p = ctx != null ? prefs(ctx) : null;
            return (fn != null && hasSavedFile(p, gp, "file_" + fn, fn))
                    || (afn != null && hasSavedFile(p, gp, "file_" + afn, afn))
                    || (key != null && hasSavedFile(p, gp, key, fn));
        } catch (Throwable t) { SafeLog.w(TAG, "Error in isCreationSaved", t); return false; }
    }

    public static File getGooglePhotosDir() { return new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Google Photos"); }
    public static String getOfficialCollageFileName(CreationTime t) { return "IMG_" + t.formatLocalFileName() + "-COLLAGE.jpg"; }
    public static String getOfficialCollageFileName(long ts) { return "IMG_" + fmtTs(ts, TimeZone.getDefault(), "yyyyMMdd_HHmmss") + "-COLLAGE.jpg"; }
    public static String getFileNameForKey(String key) { return "Collage_" + sanitizeFileName(key) + ".jpg"; }
    private static String sanitizeFileName(String s) { return (s == null || s.isEmpty()) ? "item" : s.replaceAll("[^a-zA-Z0-9._-]", "_"); }

    private static CreationTime parseBwolTimestamp(Object h) {
        if (h == null) return null;
        long utc = 0, tz = 0, maxF = System.currentTimeMillis() + 86400000L * 365L;
        Object e = getFieldValue(h, "e"), f = getFieldValue(h, "f");
        if (e instanceof Number) utc = ((Number) e).longValue();
        if (f instanceof Number) tz = ((Number) f).longValue();
        if (utc > MIN_TS_MS && utc < maxF) return new CreationTime(utc, tz);
        Object res = invokeZeroArg(h, "a");
        if (res instanceof Number) { long ts = ((Number) res).longValue(); if (ts > MIN_TS_MS && ts < maxF) return new CreationTime(ts, tz); }
        return null;
    }

    public static CreationTime extractCreationTime(Object media) {
        if (media == null) return new CreationTime(System.currentTimeMillis(), 0);
        CreationTime direct = parseBwolTimestamp(invokeZeroArg(media, "h"));
        if (direct != null) return direct;
        long maxF = System.currentTimeMillis() + 86400000L * 365L;
        for (Method m : media.getClass().getMethods()) {
            if (m.getParameterTypes().length != 0) continue;
            String rn = m.getReturnType().getSimpleName(), mn = m.getName().toLowerCase(Locale.US);
            try {
                if ("bwol".equals(rn) || "bwze".equals(rn) || rn.contains("Timestamp")) { CreationTime t = parseBwolTimestamp(m.invoke(media)); if (t != null) return t; }
                else if ((m.getReturnType() == long.class || m.getReturnType() == Long.class) && (mn.contains("time") || mn.contains("date"))) {
                    long ts = ((Number) m.invoke(media)).longValue(); if (ts > MIN_TS_MS && ts < maxF) return new CreationTime(ts, 0);
                }
            } catch (Throwable ignored) {}
        }
        return new CreationTime(System.currentTimeMillis(), 0);
    }

    public static long extractCreationTimestamp(Object media) { return extractCreationTime(media).utcMs; }

    public static String extractItemKey(Object media) {
        if (media == null) return null;
        try {
            Method eM = media.getClass().getMethod("e");
            if (eM.getReturnType() == long.class || eM.getReturnType() == Long.class) {
                long id = ((Number) eM.invoke(media)).longValue(); if (id != 0 && id != -1) return "id_" + id;
            }
        } catch (Throwable ignored) {}
        Object fVal = invokeZeroArg(media, "f");
        if (fVal != null && fVal.toString().length() > 5) return "dedup_" + sanitizeFileName(fVal.toString());
        Matcher sm = MEDIA_KEY_SHORT_PATTERN.matcher(String.valueOf(media));
        if (sm.find()) return "key_" + sm.group(1);
        for (Method m : media.getClass().getMethods()) if (m.getParameterTypes().length == 0 && m.getReturnType() == String.class) {
            String n = m.getName().toLowerCase(Locale.US);
            if (n.contains("key") || n.contains("dedup") || "i".equals(n)) try {
                String v = (String) m.invoke(media); if (v != null && v.length() > 5 && !v.contains("com.google") && !v.contains("@")) return v;
            } catch (Throwable ignored) {}
        }
        for (Field f : media.getClass().getDeclaredFields()) try {
            f.setAccessible(true);
            if (f.getType() == String.class) {
                String n = f.getName().toLowerCase(Locale.US), v = (String) f.get(media);
                if ((n.contains("key") || n.contains("dedup")) && v != null && v.length() > 5 && !v.contains("com.google") && !v.contains("@")) return v;
            } else if (f.getType() == long.class) { long v = f.getLong(media); if (v > 0) return "id_" + v; }
        } catch (Throwable ignored) {}
        return "item_" + Math.abs(media.toString().hashCode());
    }

    private static String extractKeyFromUri(Uri uri) {
        String p = uri != null ? uri.getPath() : null; if (p == null) return null;
        int sl = p.lastIndexOf('/');
        if (sl >= 0 && sl < p.length() - 1) {
            String seg = p.substring(sl + 1); int eq = seg.indexOf('='); if (eq > 0) seg = seg.substring(0, eq);
            if (seg.length() > 10) return seg;
        }
        return null;
    }

    private static void injectExifTimestamp(File file, CreationTime time) {
        try {
            ExifInterface exif = new ExifInterface(file.getAbsolutePath());
            String ds = fmtTs(time.utcMs, time.tzOffsetMs != 0 ? new SimpleTimeZone((int) time.tzOffsetMs, "photo_tz") : TimeZone.getDefault(), "yyyy:MM:dd HH:mm:ss");
            exif.setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, ds); exif.setAttribute(ExifInterface.TAG_DATETIME, ds); exif.setAttribute(ExifInterface.TAG_DATETIME_DIGITIZED, ds);
            if (Build.VERSION.SDK_INT >= 29 && time.tzOffsetMs != 0) {
                int mins = (int) (time.tzOffsetMs / 60000);
                String off = String.format(Locale.US, "%+03d:%02d", mins / 60, Math.abs(mins % 60));
                try { exif.setAttribute("OffsetTimeOriginal", off); exif.setAttribute("OffsetTime", off); exif.setAttribute("OffsetTimeDigitized", off); } catch (Throwable ignored) {}
            }
            exif.saveAttributes();
        } catch (Throwable t) { SafeLog.w(TAG, "Failed embedding EXIF attributes", t); }
    }

    private static boolean saveSingleItem(Context ctx, Object mediaItem) {
        Uri mediaUri = resolveMediaUri(ctx, mediaItem); ContentResolver cr = ctx.getContentResolver();
        String mime = mediaUri != null ? cr.getType(mediaUri) : null; if (mime == null) mime = "image/jpeg";
        boolean isVid = mime.startsWith("video/"); String ext = isVid ? ".mp4" : ".jpg";
        if (isVid && ("video/mpeg".equals(mime) || "video/mp4".equals(mime))) mime = "video/mp4";
        CreationTime t = extractCreationTime(mediaItem);
        String fn = isVid ? ("IMG_" + t.formatLocalFileName() + "-ANIMATION.mp4") : ("IMG_" + t.formatLocalFileName() + "-COLLAGE.jpg");
        File target = new File(getGooglePhotosDir(), fn), tmp = null;
        try {
            tmp = File.createTempFile("morphe_creation_", ext, ctx.getCacheDir());
            boolean loaded = tryLoadWithGlide(ctx, mediaItem, mediaUri, tmp);
            if (!loaded && mediaUri != null) {
                if (("http".equalsIgnoreCase(mediaUri.getScheme()) || "https".equalsIgnoreCase(mediaUri.getScheme())) && !TrustedGoogleMedia.isMediaUrl(mediaUri.toString()))
                    throw new IOException("Untrusted media URL blocked");
                try (InputStream in = openMediaStream(ctx, cr, mediaUri); OutputStream out = new FileOutputStream(tmp)) {
                    if (in != null) { copyStream(in, out); loaded = tmp.length() > 0; }
                }
            }
            if (!loaded || tmp.length() == 0) return false;
            if (!isVid) injectExifTimestamp(tmp, t);

            Uri tblUri = isVid ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            String basePfx = fn.substring(0, fn.lastIndexOf('.'));
            try { cr.delete(tblUri, "(" + MediaStore.MediaColumns.DISPLAY_NAME + "=? OR " + MediaStore.MediaColumns.DISPLAY_NAME + " LIKE ?) AND " + MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ?", new String[]{fn, basePfx + " (%)%", "%Google Photos%"}); } catch (Throwable ignored) {}
            try {
                if (target.exists()) target.delete();
                File[] dups = getGooglePhotosDir().listFiles((d, n) -> n.startsWith(basePfx + " (") && n.endsWith(ext));
                if (dups != null) for (File df : dups) df.delete();
            } catch (Throwable ignored) {}

            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fn); cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/Google Photos");
                cv.put(MediaStore.MediaColumns.DATE_ADDED, t.utcMs / 1000); cv.put(MediaStore.MediaColumns.DATE_MODIFIED, t.utcMs / 1000);
                cv.put(isVid ? MediaStore.Video.Media.DATE_TAKEN : MediaStore.Images.Media.DATE_TAKEN, t.utcMs);
                cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri ins = cr.insert(tblUri, cv); if (ins == null) return false;
                try (InputStream fin = new FileInputStream(tmp); OutputStream out = cr.openOutputStream(ins)) { if (out == null) return false; copyStream(fin, out); }
                cv.clear(); cv.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cv.put(isVid ? MediaStore.Video.Media.DATE_TAKEN : MediaStore.Images.Media.DATE_TAKEN, t.utcMs);
                cv.put(MediaStore.MediaColumns.DATE_ADDED, t.utcMs / 1000); cv.put(MediaStore.MediaColumns.DATE_MODIFIED, t.utcMs / 1000);
                cr.update(ins, cv, null, null);
                if (target.exists()) target.setLastModified(t.utcMs);
            } else {
                File dir = getGooglePhotosDir(); if (!dir.exists() && !dir.mkdirs()) return false;
                try (InputStream fin = new FileInputStream(tmp); OutputStream out = new FileOutputStream(target)) { copyStream(fin, out); }
                target.setLastModified(t.utcMs);
            }
            MediaScannerConnection.scanFile(ctx, new String[]{target.getAbsolutePath()}, new String[]{mime}, null);
            recordSavedItem(ctx, extractItemKey(mediaItem), extractKeyFromUri(mediaUri), fn);
            return true;
        } catch (Throwable e) { SafeLog.e(TAG, "Error streaming creation to local storage", e); return false; }
        finally { if (tmp != null && tmp.exists()) tmp.delete(); }
    }

    private static void recordSavedItem(Context ctx, String ik, String uk, String fn) {
        if (ik != null) sSavedKeys.add(ik); if (uk != null) sSavedKeys.add(uk); if (fn != null) sSavedKeys.add("file_" + fn);
        Context app = ctx != null ? ctx.getApplicationContext() : getApplicationContext(); if (app == null) return;
        try {
            SharedPreferences.Editor ed = prefs(app).edit();
            if (ik != null) ed.putBoolean(ik, true).putBoolean(ik + "_saved", true);
            if (uk != null) ed.putBoolean(uk, true).putBoolean(uk + "_saved", true);
            if (fn != null) ed.putBoolean("file_" + fn, true);
            ed.commit();
        } catch (Throwable ignored) {}
    }

    private static Method findGlideAsMethod(Object rm, String obf, String full) {
        for (String n : new String[]{obf, full}) try { return rm.getClass().getMethod(n); } catch (Throwable ignored) {}
        for (Method m : rm.getClass().getMethods()) if (m.getParameterTypes().length == 0 && (obf.equals(m.getName()) || "meu".equals(m.getReturnType().getSimpleName()))) return m;
        return null;
    }

    private static boolean tryLoadWithGlide(Context ctx, Object mediaItem, Uri mediaUri, File tmp) {
        if (ctx == null || tmp == null) return false;
        try {
            Class<?> gc = null;
            for (String g : ToolkitBindings.candidates(ToolkitBindings.getGlideSingletonClass(), "mdm", "com.bumptech.glide.Glide")) try { gc = Class.forName(g); break; } catch (Throwable ignored) {}
            if (gc == null) return false;
            Method wm = null;
            for (Method m : gc.getMethods()) if (Modifier.isStatic(m.getModifiers()) && m.getParameterTypes().length == 1 && m.getParameterTypes()[0] == Context.class && !m.getReturnType().equals(gc) && !m.getReturnType().equals(void.class)) { wm = m; break; }
            if (wm == null) for (String n : new String[]{"e", "with"}) try { wm = gc.getMethod(n, Context.class); break; } catch (Throwable ignored) {}
            Object rm = wm != null ? wm.invoke(null, ctx) : null; if (rm == null) return false;
            List<Object> targets = new ArrayList<>(); if (mediaItem != null) targets.add(mediaItem); if (mediaUri != null) { targets.add(mediaUri.toString()); targets.add(mediaUri); }
            for (int mode = 0; mode < 2; mode++) {
                boolean asFile = mode == 0;
                Method asM = findGlideAsMethod(rm, asFile ? "d" : "b", asFile ? "asFile" : "asBitmap");
                if (asM != null) for (Object model : targets) try { Object rb = asM.invoke(rm); if (rb != null && submitGlide(rb, model, tmp, asFile)) return true; } catch (Throwable ignored) {}
            }
        } catch (Throwable t) { SafeLog.w(TAG, "tryLoadWithGlide failed", t); }
        return false;
    }

    private static Method findLoadMethod(Object rb, Object model) {
        Class<?> mc = model.getClass(); Method fb = null;
        for (Method m : rb.getClass().getMethods()) {
            if (m.getParameterTypes().length != 1 || !m.getReturnType().isAssignableFrom(rb.getClass())) continue;
            Class<?> pt = m.getParameterTypes()[0]; String n = m.getName();
            if (pt.isAssignableFrom(mc) && ("k".equals(n) || "l".equals(n) || "i".equals(n) || "load".equals(n))) return m;
            if (pt == Object.class && fb == null) fb = m;
        }
        return fb;
    }

    private static boolean submitGlide(Object rb, Object model, File tmp, boolean expectFile) throws Exception {
        Method loadM = findLoadMethod(rb, model); if (loadM == null) return false;
        Object lb = loadM.invoke(rb, model); if (lb == null) lb = rb;
        Method sub = null;
        try { sub = lb.getClass().getMethod("u", int.class, int.class); } catch (Throwable t) {
            for (Method m : lb.getClass().getMethods()) if (m.getParameterTypes().length == 2 && m.getParameterTypes()[0] == int.class && m.getParameterTypes()[1] == int.class && Future.class.isAssignableFrom(m.getReturnType())) { sub = m; break; }
        }
        Object fut = sub != null ? sub.invoke(lb, Integer.MIN_VALUE, Integer.MIN_VALUE) : null;
        if (!(fut instanceof Future)) return false;
        Object res = ((Future<?>) fut).get(20, TimeUnit.SECONDS);
        if (expectFile && res instanceof File && ((File) res).exists() && ((File) res).length() > 0) {
            try (InputStream in = new FileInputStream((File) res); OutputStream out = new FileOutputStream(tmp)) { copyStream(in, out); }
            return tmp.length() > 0;
        }
        if (!expectFile && res instanceof Bitmap) {
            try (OutputStream out = new FileOutputStream(tmp)) { ((Bitmap) res).compress(Bitmap.CompressFormat.JPEG, 95, out); out.flush(); }
            return tmp.length() > 0;
        }
        return false;
    }

    public static String getAuthToken(Context context) { return getAuthToken(context, null); }

    public static String getAuthToken(Context context, String preferredName) {
        if (context == null) context = sAppContext != null ? sAppContext : getApplicationContext();
        if (context == null) return null;
        try {
            AccountManager am = AccountManager.get(context);
            Account[] accs = am.getAccountsByType(GmsCoreSupportPatch.getEffectiveGmsCoreVendorGroupId());
            if (accs == null || accs.length == 0) accs = am.getAccountsByType("com.google");
            if (accs == null || accs.length == 0) return null;
            String email = preferredName;
            if (email == null || email.trim().isEmpty()) try {
                SharedPreferences pa = context.getSharedPreferences("accounts", Context.MODE_PRIVATE);
                int k = pa.getInt("key.active-account-key", -99);
                if (k >= 0) email = pa.getString(k + ".account_name", null);
            } catch (Throwable ignored) {}
            List<Account> ordered = new ArrayList<>();
            if (email != null) for (Account a : accs) if (a.name != null && a.name.equalsIgnoreCase(email.trim())) ordered.add(a);
            if (email == null && accs.length == 1) ordered.add(accs[0]);
            Bundle opts = new Bundle(); try { opts.putString("androidPackageName", context.getPackageName()); } catch (Throwable ignored) {}
            for (Account acc : ordered) for (String sc : new String[]{
                    "oauth2:https://www.googleapis.com/auth/photos",
                    "oauth2:https://www.googleapis.com/auth/photos.image.readonly",
                    "oauth2:openid https://www.googleapis.com/auth/mobileapps.native https://www.googleapis.com/auth/photos.native"}) try {
                Bundle b = am.getAuthToken(acc, sc, opts, false, null, null).getResult(4, TimeUnit.SECONDS);
                String tok = b != null ? b.getString(AccountManager.KEY_AUTHTOKEN) : null;
                if (tok != null && !tok.isEmpty()) return tok;
            } catch (Throwable ignored) {}
        } catch (Throwable t) { SafeLog.w(TAG, "Failed getting auth token", t); }
        return null;
    }

    public static void invalidateAuthToken(Context ctx, String token) {
        if (token == null || token.isEmpty()) return;
        if (ctx == null) ctx = sAppContext != null ? sAppContext : getApplicationContext();
        if (ctx == null) return;
        try { AccountManager am = AccountManager.get(ctx); if (am != null) { am.invalidateAuthToken("com.google", token); am.invalidateAuthToken(GmsCoreSupportPatch.getEffectiveGmsCoreVendorGroupId(), token); } } catch (Throwable ignored) {}
    }

    private static InputStream openMediaStream(Context ctx, ContentResolver cr, Uri uri) throws Exception {
        String sc = uri.getScheme();
        if (!"http".equalsIgnoreCase(sc) && !"https".equalsIgnoreCase(sc)) return cr.openInputStream(uri);
        String u = uri.toString();
        if (u.contains("googleusercontent.com") || u.contains("lh3.google")) {
            int eq = u.lastIndexOf('='), sl = u.indexOf('/', u.indexOf("://") + 3);
            if (eq > 0 && eq > sl) {
                String sfx = u.substring(eq);
                u = (!sfx.contains("&") && !sfx.contains("?")) ? (u.substring(0, eq) + "=d") : u.replaceAll("=s\\d+", "=d").replaceAll("=w\\d+-h\\d+", "=d");
            } else u += "=d";
        }
        if (!TrustedGoogleMedia.isMediaUrl(u)) throw new IOException("Untrusted media URL blocked");
        String tok = getAuthToken(ctx);
        HttpURLConnection conn = TrustedGoogleMedia.open(u, tok);
        if (conn.getResponseCode() >= 400) {
            conn.disconnect(); conn = TrustedGoogleMedia.open(uri.toString(), tok);
            if (conn.getResponseCode() >= 400 && tok != null) { conn.disconnect(); conn = TrustedGoogleMedia.open(uri.toString(), null); }
        }
        HttpURLConnection active = conn;
        try { return new FilterInputStream(conn.getInputStream()) { @Override public void close() throws IOException { try { super.close(); } finally { active.disconnect(); } } }; }
        catch (Exception e) { conn.disconnect(); throw e; }
    }

    private static Uri tryResolveViaProvider(Object prov, Object mediaItem, String[] qualCls) {
        if (prov == null || mediaItem == null) return null;
        prov = unwrapWrapper(prov);
        try {
            for (Method pm : prov.getClass().getMethods()) {
                Class<?>[] pt = pm.getParameterTypes();
                if (pt.length == 1 && pt[0].isInstance(mediaItem) && Uri.class.isAssignableFrom(pm.getReturnType())) { Uri u = (Uri) pm.invoke(prov, mediaItem); if (u != null) return u; }
            }
        } catch (Throwable ignored) {}
        for (String qcn : qualCls) try {
            Class<?> qc = Class.forName(qcn); Object ov = null; String of = getBoundQualityOriginalField();
            if (of != null && !of.isEmpty()) try { ov = qc.getField(of).get(null); } catch (Throwable ignored) {}
            if (ov == null && qc.isEnum() && qc.getEnumConstants() != null) for (Object c : qc.getEnumConstants()) if (c != null && "ORIGINAL".equals(c.toString())) { ov = c; break; }
            if (ov != null) for (Method pm : prov.getClass().getMethods()) {
                Class<?>[] pt = pm.getParameterTypes();
                if (pt.length == 3 && pt[0].isInstance(mediaItem) && Uri.class.isAssignableFrom(pm.getReturnType())) {
                    try { Uri u = (Uri) pm.invoke(prov, mediaItem, ov, 0); if (u != null) return u; } catch (Throwable ignored) {}
                }
            }
        } catch (ClassNotFoundException ignored) {}
        return null;
    }

    private static Uri resolveMediaUri(Context ctx, Object mediaItem) {
        String bm = ToolkitBindings.getServiceLocatorMethod();
        List<String> provCls = ToolkitBindings.candidates(getBoundMediaUriProviderClass());
        String[] qualCls = ToolkitBindings.candidates(getBoundQualityEnumClass()).toArray(new String[0]);
        for (String bn : ToolkitBindings.candidates(ToolkitBindings.getServiceLocatorClass())) try {
            Class<?> bc = Class.forName(bn);
            for (String pn : provCls) try {
                Class<?> pc = Class.forName(pn); Object prov = null;
                for (String mn : new String[]{bm, "e", "i", "b"}) if (mn != null && !mn.isEmpty() && prov == null) try { prov = bc.getMethod(mn, Context.class, Class.class).invoke(null, ctx, pc); } catch (Throwable ignored) {}
                Uri u = tryResolveViaProvider(prov, mediaItem, qualCls); if (u != null) return u;
            } catch (ClassNotFoundException ignored) {}
            try {
                Object bi = bc.getMethod("a", Context.class).invoke(null, ctx);
                if (bi != null) for (Field bf : bi.getClass().getDeclaredFields()) if (Map.class.isAssignableFrom(bf.getType())) {
                    bf.setAccessible(true); Map<?, ?> map = (Map<?, ?>) bf.get(bi); if (map == null) continue;
                    for (Object v : map.values()) {
                        if (v instanceof Map) for (Object iv : ((Map<?, ?>) v).values()) { Uri u = tryResolveViaProvider(iv, mediaItem, qualCls); if (u != null) return u; }
                        else { Uri u = tryResolveViaProvider(v, mediaItem, qualCls); if (u != null) return u; }
                    }
                }
            } catch (Throwable ignored) {}
        } catch (ClassNotFoundException ignored) {}
        try {
            for (Method m : mediaItem.getClass().getMethods()) if (m.getParameterTypes().length == 0 && Uri.class.isAssignableFrom(m.getReturnType())) {
                Uri u = (Uri) m.invoke(mediaItem); if (u != null && u.toString().length() > 0) return u;
            }
            Uri uf = (Uri) findFieldValByType(mediaItem, Uri.class);
            if (uf != null && uf.toString().length() > 0) return uf;
            String str = mediaItem.toString();
            for (Pattern p : new Pattern[]{FIFE_URL_PATTERN, GENERAL_URL_PATTERN}) { Matcher m = p.matcher(str); if (m.find()) return Uri.parse(m.group()); }
            Matcher km = MEDIA_KEY_LONG_PATTERN.matcher(str); if (km.find()) return Uri.parse("https://lh3.googleusercontent.com/" + km.group(1) + "=d");
            String url = extractUrlFromObject(mediaItem, 0, new HashSet<>()); if (url != null && !url.isEmpty()) return Uri.parse(url);
        } catch (Throwable t) { SafeLog.w(TAG, "Error resolving media URI", t); }
        return null;
    }

    private static String extractUrlFromObject(Object obj, int depth, Set<Object> visited) {
        if (obj == null || depth > 4 || !visited.add(obj)) return null;
        if (obj instanceof String || obj instanceof Uri) { String s = obj.toString(); return (s.startsWith("http://") || s.startsWith("https://")) ? s : null; }
        try { String str = obj.toString(); if (str != null && str.contains("googleusercontent.com")) { Matcher fm = FIFE_URL_PATTERN.matcher(str); if (fm.find()) return fm.group(); } } catch (Throwable ignored) {}
        if (obj instanceof Iterable || obj instanceof Map) {
            for (Object item : obj instanceof Iterable ? (Iterable<?>) obj : ((Map<?, ?>) obj).values()) {
                String res = extractUrlFromObject(item, depth + 1, visited); if (res != null) return res;
            }
            return null;
        }
        Class<?> clazz = obj.getClass(); String cn = clazz.getName();
        if (cn.startsWith("java.lang.") || cn.startsWith("android.os.")) return null;
        for (Method m : clazz.getMethods()) if (m.getParameterTypes().length == 0 && (m.getReturnType() == String.class || Uri.class.isAssignableFrom(m.getReturnType()))) {
            String mn = m.getName().toLowerCase(Locale.US);
            if (mn.contains("url") || mn.contains("uri") || mn.contains("link") || mn.contains("fife") || "a".equals(mn) || "b".equals(mn))
                try { String res = extractUrlFromObject(m.invoke(obj), depth + 1, visited); if (res != null) return res; } catch (Throwable ignored) {}
        }
        for (Field f : clazz.getDeclaredFields()) try { f.setAccessible(true); String res = extractUrlFromObject(f.get(obj), depth + 1, visited); if (res != null) return res; } catch (Throwable ignored) {}
        return null;
    }

    private static Context getApplicationContext() {
        if (sAppContext != null) return sAppContext;
        try { Object app = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null); if (app instanceof Context) return sAppContext = ((Context) app).getApplicationContext(); } catch (Throwable ignored) {}
        return null;
    }

    private static void notifySaveStarted(Object mixin, Object mediaList) {
        if (mixin == null || mediaList == null) return;
        for (Method m : mixin.getClass().getDeclaredMethods()) if ("c".equals(m.getName()) && m.getParameterTypes().length == 1) {
            try { m.setAccessible(true); m.invoke(mixin, mediaList); return; } catch (Throwable ignored) {}
        }
        for (Method m : mixin.getClass().getDeclaredMethods()) if (m.getReturnType() == void.class && m.getParameterTypes().length == 1
                && (m.getParameterTypes()[0].isInstance(mediaList) || m.getParameterTypes()[0].isAssignableFrom(mediaList.getClass()))) {
            try { m.setAccessible(true); m.invoke(mixin, mediaList); return; } catch (Throwable ignored) {}
        }
    }

    private static void notifySaveSuccess(Object mixin, Object mediaList, long startTimeMs) {
        if (mixin == null) return;
        Bundle bundle = new Bundle(); ArrayList<Parcelable> pl = new ArrayList<>();
        if (mediaList instanceof Iterable) for (Object o : (Iterable<?>) mediaList) if (o instanceof Parcelable) pl.add((Parcelable) o);
        bundle.putParcelableArrayList("com.google.android.apps.photos.core.media_list", pl);
        bundle.putLong("launch_realtime_millis", startTimeMs);
        for (Method m : mixin.getClass().getDeclaredMethods()) if (m.getParameterTypes().length == 0 && m.getReturnType() == void.class && m.getName().length() == 1) {
            try { m.setAccessible(true); m.invoke(mixin); break; } catch (Throwable ignored) {}
        }
        for (Method m : mixin.getClass().getDeclaredMethods()) if (m.getParameterTypes().length == 1 && m.getParameterTypes()[0] == Bundle.class && m.getReturnType() == void.class) {
            try { m.setAccessible(true); m.invoke(mixin, bundle); break; } catch (Throwable ignored) {}
        }
        try {
            for (Field f : mixin.getClass().getDeclaredFields()) {
                f.setAccessible(true); Object un = unwrapWrapper(f.get(mixin));
                if (un instanceof Iterable) for (Object l : (Iterable<?>) un) applySavedToListener(l);
                else applySavedToListener(un);
            }
        } catch (Throwable t) { SafeLog.w(TAG, "Error in forceSetListenersSaved", t); }
    }

    private static void applySavedToListener(Object obj) {
        if (obj == null) return;
        try {
            updateAojcInstance(obj);
            for (Field lf : obj.getClass().getDeclaredFields()) { lf.setAccessible(true); Object t = lf.get(obj); if (t != null && t != obj) updateAojcInstance(t); }
        } catch (Throwable ignored) {}
    }

    private static void updateAojcInstance(Object cand) {
        if (cand == null) return;
        Class<?> clazz = cand.getClass(); Field boolF = null, enumF = null; Object savedVal = null;
        for (Field f : clazz.getDeclaredFields()) {
            if (f.getType() == boolean.class) boolF = f;
            else if (f.getType().isEnum()) { Object[] c = f.getType().getEnumConstants(); if (c != null && c.length == 3) { enumF = f; savedVal = c[2]; } }
        }
        if (boolF == null || enumF == null || savedVal == null) return;
        try {
            boolF.setAccessible(true); boolF.setBoolean(cand, true); enumF.setAccessible(true); enumF.set(cand, savedVal);
            for (Method m : clazz.getDeclaredMethods()) if (m.getParameterTypes().length == 1 && m.getParameterTypes()[0] == enumF.getType() && m.getReturnType() == void.class) {
                m.setAccessible(true); m.invoke(cand, savedVal); break;
            }
        } catch (Throwable t) { SafeLog.w(TAG, "Failed updating aojc", t); }
    }

    private static void notifyStoryUi(Object mixin) {
        if (mixin == null) return;
        try {
            for (Field f : mixin.getClass().getDeclaredFields()) {
                f.setAccessible(true); Object t = unwrapWrapper(f.get(mixin)); if (t == null) continue;
                if (invokeZeroArg(t, "s", "advance") != null) return;
            }
        } catch (Throwable t) { SafeLog.w(TAG, "Could not notify story UI: " + t.getMessage()); }
    }

    public static Object safeSlm(Object cand, Object skm) {
        if (cand == null) return null;
        Class<?> iface = getStatusInterface(LocalCreationDownloader.class.getClassLoader());
        if (cand instanceof Parcelable && (iface == null || iface.isInstance(cand))) return cand;
        if (skm != null) try {
            String sf = getBoundTileStatusField();
            for (Field f : skm.getClass().getDeclaredFields()) if (f.getName().equals(sf) || Parcelable.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true); Object orig = f.get(skm);
                if (orig instanceof Parcelable && (iface == null || iface.isInstance(orig))) return orig;
            }
        } catch (Throwable t) { SafeLog.w(TAG, "safeSlm fallback error: " + t.getMessage()); }
        return null;
    }

    public static boolean getDefaultDcimDecoupling() { return true; }

    public static boolean isDcimDecouplingEnabled() {
        if (!isDcimControlIncluded()) return false;
        Boolean cached = sDcimDecouplingEnabled; if (cached != null) return cached;
        boolean en = getDefaultDcimDecoupling();
        try { Context ctx = getApplicationContext(); if (ctx != null) en = LocalLibraryIndex.morphePrefs(ctx).getBoolean(PREF_KEY_DCIM_DECOUPLING, en); } catch (Throwable ignored) {}
        return sDcimDecouplingEnabled = en;
    }

    public static void setDcimDecouplingEnabled(Context ctx, boolean en) {
        sDcimDecouplingEnabled = en;
        try { Context app = ctx != null ? ctx.getApplicationContext() : getApplicationContext(); if (app != null) LocalLibraryIndex.morphePrefs(app).edit().putBoolean(PREF_KEY_DCIM_DECOUPLING, en).apply(); } catch (Throwable ignored) {}
    }

    public static boolean resolveDecoupledCameraFlag(boolean orig) { return !isDcimDecouplingEnabled() && orig; }
    public static Integer resolveBucketId(Integer bucketId) { return bucketId != null ? bucketId : -1739773001; }
    public static int resolveBucketIdInt(Integer bucketId) { return bucketId != null ? bucketId.intValue() : -1739773001; }
}
