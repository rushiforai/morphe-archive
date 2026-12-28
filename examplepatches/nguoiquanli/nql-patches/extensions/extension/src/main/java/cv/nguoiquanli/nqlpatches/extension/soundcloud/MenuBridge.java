package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.app.Activity;
import android.content.*;
import cv.nguoiquanli.nqlpatches.extension.soundcloud.audio.PlaybackBridge;
import android.view.*;
import android.widget.Toast;
import android.util.Log;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;

/** Menu controls and identity-based routing for the separate Download file row. */
public final class MenuBridge {
    private static volatile WeakReference<Activity> activity = new WeakReference<>(null);
    private static final ThreadLocal<Object> track = new ThreadLocal<>();
    private static final ThreadLocal<Object> trackItem = new ThreadLocal<>();
    private static final ArrayList<Row> rows = new ArrayList<>();
    private static final class Row {
        final WeakReference<Object> item; final Object urn; final String title;
        Row(Object item, Object urn, String title) { this.item=new WeakReference<>(item); this.urn=urn; this.title=title; }
    }
    private MenuBridge() {}
    private static WeakReference<android.app.Dialog> menuWindow = new WeakReference<>(null);
    static void onDialogShown(android.app.Dialog dialog) {
        menuWindow = new WeakReference<>(dialog);
    }
    private static void closeTrackMenu(Activity host) {
        android.app.Dialog dialog = menuWindow.get();
        if (dialog == null || !dialog.isShowing() || dialog.getWindow()==null) return;
        Window window = dialog.getWindow();
        View decor=window.peekDecorView();
        if (decor==null || !decor.hasWindowFocus()) return;
        Activity owner=dialog.getOwnerActivity();
        if (owner==null) owner=MorpheSettingsMenu.findActivity(dialog.getContext());
        if (owner!=null && owner!=host) return;
        menuWindow.clear();
        dialog.dismiss();
    }
    public static void onResume(Activity value) {
        activity = new WeakReference<>(value);
    }
    private static String language(String english, String vietnameseText, String russian) {
        String code = Locale.getDefault().getLanguage();
        return "vi".equals(code) ? vietnameseText : "ru".equals(code) ? russian : english;
    }
    private static final Map<MenuItem,String> controls = new WeakHashMap<>();
    private static final Map<MenuItem,Boolean> requestedState = new WeakHashMap<>();
    private static final Map<View,Integer> castViews = new WeakHashMap<>();
    private static MenuItem bind(MenuItem item, String key, boolean requested) {
        if (item != null) {
            controls.put(item,key);
            requestedState.put(item,requested);
            item.setVisible(requested && !PatchMenu.active(key));
        }
        return item;
    }
    static void refreshControls() {
        for (MenuItem item : new ArrayList<>(controls.keySet())) {
            String key = controls.get(item);
            if (key!=null) item.setVisible(Boolean.TRUE.equals(requestedState.get(item)) && !PatchMenu.active(key));
        }
        for (View view : new ArrayList<>(castViews.keySet())) if (view!=null)
            view.setVisibility(PatchMenu.active("cast") ? View.GONE : castViews.get(view));
    }
    public static MenuItem forceInboxHidden(MenuItem value, boolean requested) { return bind(value,"inbox",requested); }
    public static MenuItem forceNotificationsHidden(MenuItem value, boolean requested) { return bind(value,"notifications",requested); }
    public static void hideMenu(MenuItem value) {
        if (value!=null) bind(value,"cast",requestedState.containsKey(value) ? requestedState.get(value) : value.isVisible());
    }
    public static void hideView(View value) {
        if (value==null) return;
        if (!castViews.containsKey(value)) castViews.put(value,value.getVisibility());
        if (PatchMenu.active("cast")) value.setVisibility(View.GONE);
    }
    public static void setTrackForMenu(Object value) { track.set(value); }
    public static void setTrackItemForMenu(Object value) { trackItem.set(value); }
    private static Object get(Object value, String name) {
        if(value == null) return null;
        try { Method m = value.getClass().getMethod(name); return m.invoke(value); }
        catch(ReflectiveOperationException | RuntimeException ignored) { return null; }
    }
    /** Find the native title by its resource value, never by an obfuscated field name. */
    private static Field titleField(Object item, Context context) throws ReflectiveOperationException {
        Field found = null;
        for(Class<?> type = item.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for(Field f : type.getDeclaredFields()) {
                if(Modifier.isStatic(f.getModifiers()) || f.getType() != int.class) continue;
                f.setAccessible(true);
                try {
                    String name = context.getResources().getResourceEntryName(f.getInt(item));
                    if(!"menu_add_to_downloads".equals(name)) continue;
                    if(found != null) throw new IllegalStateException("Ambiguous native title field");
                    found = f;
                } catch(android.content.res.Resources.NotFoundException ignored) {}
            }
        }
        if(found == null) throw new NoSuchFieldException("Native Download title resource");
        return found;
    }
    private static void remember(Object item, Object urn, String title) {
        synchronized(rows) {
            for(Iterator<Row> i = rows.iterator(); i.hasNext();) if(i.next().item.get() == null) i.remove();
            if(rows.size() >= 128) rows.remove(0);
            rows.add(new Row(item, urn, title));
        }
    }
    static boolean isFileRow(Object value) {
        synchronized(rows) {
            for (Row row : rows) if (row.item.get() == value) return true;
            return false;
        }
    }
    public static List<?> ensureTrackMenu(List<?> original) {
        Object model = track.get(); track.remove();
        Object itemModel = trackItem.get(); trackItem.remove();
        Activity context = activity.get();
        if(original == null || model == null || context == null || context.isFinishing()) return original;
        try {
            Object removal = null;
            Object nativeItem = null;
            int position = -1;
            for(int i = 0; i < original.size(); i++) {
                Object value = original.get(i);
                if(value != null && value.getClass().getName().endsWith("TrackMenuItem$RemoveFromDownload")) {
                    removal = value;
                    position = i;
                }
                if(value != null && value.getClass().getName().endsWith("TrackMenuItem$SelectiveDownload")) {
                    if(nativeItem != null) throw new IllegalStateException("Ambiguous Download row");
                    nativeItem = value; position = i;
                }
            }
            // Downloaded/hidden native state: create just the external row from the known model schema.
            Class<?> rowType = nativeItem != null ? nativeItem.getClass() : Class.forName(
                "com.soundcloud.android.features.bottomsheet.track.TrackMenuItem$SelectiveDownload", false, model.getClass().getClassLoader());
            Object urn = get(itemModel, "getUrn");
            if(urn == null) urn = get(model, "getUrn");
            if(urn == null) urn = get(model, "getTrackUrn");
            if(urn == null) throw new IllegalStateException("Track URN unavailable");
            Object state = itemModel == null ? null : get(itemModel, "getOfflineState");
            if(removal != null || (state instanceof Enum && "DOWNLOADED".equals(((Enum<?>)state).name()))) {
                // Reuse SoundCloud's click handler, confirmation and offline state updates.
                if(removal == null) {
                    Class<?> type = Class.forName(rowType.getName().replace("$SelectiveDownload", "$RemoveFromDownload"),
                            false, rowType.getClassLoader());
                    removal = type.getConstructor(urn.getClass()).newInstance(urn);
                }
                ArrayList<Object> normalized = new ArrayList<>();
                position = -1;
                for(Object value : original) {
                    if(value != null && (value == nativeItem ||
                            value.getClass().getName().endsWith("TrackMenuItem$RemoveFromDownload"))) {
                        if(position < 0) position = normalized.size();
                    } else normalized.add(value);
                }
                if(position < 0) position = 0;
                normalized.add(position, removal);
                original = normalized;
            }
            Object name = get(itemModel,"getTitle");
            if (name==null) name = get(model,"getTitle");
            int label = context.getResources().getIdentifier("menu_download_file_lucida", "string", context.getPackageName());
            if(label == 0) throw new IllegalStateException("Download file label unavailable");
            int offlineLabel = context.getResources().getIdentifier("menu_download_offline_patch", "string", context.getPackageName());
            if(offlineLabel == 0) throw new IllegalStateException("Download offline label unavailable");
            ArrayList<Constructor<?>> choices = new ArrayList<>();
            for(Constructor<?> c : rowType.getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if(p.length < 2 || p.length > 5 || !p[0].isInstance(urn)) continue;
                boolean supported = true;
                for(int j = 1; j < p.length; j++) if(p[j] != boolean.class) supported = false;
                if(!supported) continue;
                choices.add(c);
            }
            if(choices.size() != 1) throw new IllegalStateException("Unsupported Download row constructor");
            Constructor<?> ctor = choices.get(0); ctor.setAccessible(true);
            Object restored = nativeItem, external = null;
            Field title = null;
            int bits = ctor.getParameterTypes().length - 1;
            for(int mask = 0; mask < (1 << bits); mask++) {
                Object[] args = new Object[bits + 1]; args[0] = urn;
                for(int j = 0; j < bits; j++) args[j + 1] = (mask & (1 << j)) != 0;
                Object candidate = ctor.newInstance(args);
                try {
                    Field candidateTitle = titleField(candidate, context);
                    if(restored == null && (nativeItem == null || !candidate.equals(nativeItem))) restored = candidate;
                    if(external == null && (nativeItem == null || !candidate.equals(nativeItem)) &&
                            (restored == null || !candidate.equals(restored))) {
                        external = candidate; title = candidateTitle;
                    }
                } catch(NoSuchFieldException ignored) { }
            }
            if(restored == null || external == null || title == null)
                throw new IllegalStateException("Cannot create two distinct Download rows");
            title.setInt(external, label);
            ArrayList<Object> result = new ArrayList<>(original);
            if(removal == null) {
                titleField(restored, context).setInt(restored, offlineLabel);
                if(nativeItem == null) {
                    position = 0;
                    result.add(position, restored);
                }
            }
            result.add(position + 1, external);
            remember(external,urn,name==null?null:name.toString());
            return result;
        } catch(ReflectiveOperationException | RuntimeException e) {
            Log.e("SoundCloudPatch", "Cannot create Download file row", e);
            toast(context, language("Download file: unsupported menu structure", "Tải tệp: cấu trúc menu chưa được hỗ trợ", "Меню загрузки не поддерживается"));
            return original;
        }
    }
    public static boolean handleMenuTap(Object owner) {
        if(owner == null) return false;
        try {
            // A merged lambda may capture several objects. Consume only an exact generated row identity.
            int inspected = 0;
            for(Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for(Field f : c.getDeclaredFields()) {
                    if(++inspected > 48) return false;
                    if(Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                    f.setAccessible(true); Object value = f.get(owner);
                    Row matched = null;
                    synchronized(rows) {
                        for(Row row : rows) if(row.item.get() == value && value != null) { matched = row; break; }
                    }
                    if (matched != null) {
                        Activity host = activity.get();
                        if (host!=null && !host.isFinishing() && !host.isDestroyed()) {
                            try { closeTrackMenu(host); }
                            catch (RuntimeException e) { Log.w("SoundCloudPatch","Cannot dismiss track menu",e); }
                            Row selected=matched;
                            host.getWindow().getDecorView().post(()->{
                                if (!host.isFinishing() && !host.isDestroyed())
                                    PlaybackBridge.download(host,selected.urn,selected.title);
                            });
                        }
                        return true;
                    }
                    if(value != null && value.getClass().getName().endsWith("TrackMenuItem$SelectiveDownload")) {
                        toast(activity.get(), language("Saving for offline use…", "Đang tải ngoại tuyến…", "Скачивание…"));
                        return false;
                    }
                }
            }
        } catch(ReflectiveOperationException | RuntimeException e) { Log.e("SoundCloudPatch", "Cannot handle file row", e); }
        return false;
    }
    public static void tapPlaylistMenu(Object owner) {
        if(owner == null) return;
        for(Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for(Field f : c.getDeclaredFields()) {
                if(Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                try {
                    f.setAccessible(true); Object value = f.get(owner);
                    if(value != null && (value.getClass().getName().endsWith("PlaylistMenuItem$Download") ||
                        value.getClass().getName().endsWith("PlaylistMenuItem$Downloaded"))) {
                        toast(activity.get(), value.getClass().getName().endsWith("PlaylistMenuItem$Downloaded")
                            ? language("Already saved offline", "Đã tải ngoại tuyến", "Уже скачано")
                            : language("Saving for offline use…", "Đang tải ngoại tuyến…", "Скачивание…")); return;
                    }
                } catch(ReflectiveOperationException | RuntimeException ignored) {}
            }
        }
    }
    private static void toast(Context c, String text) {
        if(c != null) new android.os.Handler(android.os.Looper.getMainLooper()).post(
            () -> Toast.makeText(c.getApplicationContext(), text, Toast.LENGTH_SHORT).show());
    }
}
