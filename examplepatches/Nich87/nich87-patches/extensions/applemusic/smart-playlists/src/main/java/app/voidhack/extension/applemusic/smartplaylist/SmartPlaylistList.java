package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.MusicReflection;
import app.voidhack.extension.applemusic.shared.DownloadStatePolicy;
import app.voidhack.extension.applemusic.shared.LibraryStrings;


import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistIcon.Symbol;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistSheet.Action;

import static app.voidhack.extension.applemusic.shared.MusicReflection.call;

/** A prefix on the native Playlists data source, shared by ordinary and search results. */
public final class SmartPlaylistList {
    private static final String TAG = "SmartPlaylists";
    private static final Map<Object, SmartPlaylistList> sources = new WeakHashMap<>();
    private static final Map<Object, Long> loaded = new WeakHashMap<>();
    private static final Map<Object, Boolean> nativeCreation = new WeakHashMap<>();
    private static Object bypass;
    private static final SmartPlaylistStore.Listener LISTENER = () -> {
        synchronized (sources) {
            for (SmartPlaylistList list : new ArrayList<>(sources.values())) {
                Object model = list.model.get();
                if (model != null) reload(model, true);
            }
        }
    };

    static {
        SmartPlaylistStore.addListener(LISTENER);
    }

    private final WeakReference<Object> model;
    private final String search;
    private final long revision = SmartPlaylistStore.revision();
    private final List<SmartPlaylist> rules = new ArrayList<>();
    private final List<Object> items = new ArrayList<>();

    private SmartPlaylistList(Object model, String search) {
        this.search = search;
        this.model = new WeakReference<>(model);
    }

    private static boolean eligible(Object model) throws ReflectiveOperationException {
        if (model == null || !Integer.valueOf(4).equals(call(model, "getPageContentType"))) return false;
        Enum<?> section = (Enum<?>) call(model, "getDetailTypeSection");
        return section != null && "PLAYLISTS".equals(section.name())
                && Long.valueOf(0).equals(call(model, "getParentPidForNewPlaylists"))
                && !(Boolean) call(model, "isAddItemToPlaylistMode")
                && !(Boolean) call(model, "isAddMusicToPlaylistMode")
                && !(Boolean) call(model, "isDownloadedMusicMode")
                && !(Boolean) call(model, "isOnlyFavoriteFilterActive");
    }

    public static void attach(Object model, Object source, String search) {
        try {
            if (source == null || !eligible(model)) {
                release(source);
                return;
            }
            Context context = (Context) call(model, "getContext");
            SmartPlaylistPins.capture(context);
            SmartPlaylistList list = new SmartPlaylistList(model, search);
            for (SmartPlaylist rule : SmartPlaylistStore.saved(context)) {
                if (rule.matches(search)) list.rules.add(rule);
            }
            Map<String, Integer> rank = new HashMap<>();
            for (String id : SmartPlaylistStore.pinnedOrder(context)) rank.put(id, rank.size());
            list.rules.sort(Comparator.comparingInt(rule -> rank.getOrDefault(rule.id, Integer.MAX_VALUE)));
            for (SmartPlaylist rule : list.rules) list.items.add(playlist(context, rule));
            synchronized (sources) {
                sources.put(source, list);
                loaded.put(model, list.revision);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            release(source);
            PatchLog.w(TAG, "Cannot add local playlists", error);
        }
    }

    private static Object playlist(Context context, SmartPlaylist rule) throws ReflectiveOperationException {
        Object item = MusicReflection.create("com.apple.android.music.model.Playlist");
        call(item, "setId", rule.itemId());
        call(item, "setPersistentId", 0L);
        call(item, "setTitle", rule.htmlTitle());
        String details = rule.subtitle((key, args) -> LibraryStrings.text(context, "smart_" + key, args));
        if (rule.pinned) {
            details = LibraryStrings.text(context, "smart_pinned_badge") + " · " + details;
            try {
                call(item, "setPinned", true);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // The legacy row model on some builds has no pinned flag.
            }
        }
        call(item, "setSubTitle", details);
        call(item, "setSmart", false);
        call(item, "setOwner", false);
        call(item, "setIsFolder", false);
        call(item, "setInLibrary", true);
        call(item, "setEditable", false);
        call(item, "setShareable", false);
        String coverUrl = SmartPlaylistStore.artworkUrl(context, rule);
        call(item, "setImageUrl", coverUrl);
        if (coverUrl != null) {
            try {
                call(item, "setArtworkToken", coverUrl);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // Older row models do not expose the artwork token.
            }
        }
        return item;
    }

    public static void release(Object source) {
        synchronized (sources) {
            sources.remove(source);
        }
    }

    public static int size(Object source) {
        synchronized (sources) {
            SmartPlaylistList list = sources.get(source);
            return list == null ? 0 : list.items.size();
        }
    }

    public static Object item(Object source, int index) {
        synchronized (sources) {
            SmartPlaylistList list = sources.get(source);
            return list == null || index >= list.items.size() ? null : list.items.get(index);
        }
    }

    public static boolean shouldSuppressEmptyError(Object model, Object source, String search) {
        try {
            if (!eligible(model)) return false;
            boolean hadRows;
            synchronized (sources) {
                SmartPlaylistList list = sources.get(source);
                boolean attached = list != null && list.model.get() == model;
                hadRows = attached && !list.items.isEmpty();
                if (attached && Objects.equals(list.search, search)
                        && list.revision == SmartPlaylistStore.revision()) return hadRows;
            }
            Context context = (Context) call(model, "getContext");
            // A signed-out load can report an empty page without emitting a source.
            // Replace stale rows too, even after the last deletion. The adapter needs a
            // new source to discard its previous rows before Apple shows the empty view.
            if (!hadRows) {
                boolean matches = false;
                for (SmartPlaylist rule : SmartPlaylistStore.saved(context)) {
                    if (rule.matches(search)) {
                        matches = true;
                        break;
                    }
                }
                if (!matches) return false;
            }
            for (Method publish : model.getClass().getDeclaredMethods()) {
                if (!publish.getName().equals("invalidateStructureController")
                        || publish.getParameterCount() != 1) continue;
                Object empty = publish.getParameterTypes()[0]
                        .getConstructor(int.class, Context.class, String.class, List.class)
                        .newInstance(4, context.getApplicationContext(), "", Collections.emptyList());
                publish.setAccessible(true);
                publish.invoke(model, empty);
                return size(empty) > 0;
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot check empty state", error);
        }
        return false;
    }

    public static void beforeLoad(Object model) {
        Long revision;
        synchronized (sources) {
            revision = loaded.get(model);
        }
        if (revision != null && revision != SmartPlaylistStore.revision()) reload(model, false);
    }

    private static void reload(Object model, boolean now) {
        try {
            if (!eligible(model)) return;
            call(model, "setForceReloadData", true);
            if (now) call(model, "loadData");
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot refresh playlists", error);
        }
    }

    private static int newPlaylist(Context context) {
        return LibraryStrings.id(context, "id", "new_playlist");
    }

    public static void prepare(Object fragment, Object model, Menu menu) {
        try {
            if (!eligible(model)) {
                nativeCreation.remove(fragment);
                return;
            }
            MenuItem item = menu.findItem(newPlaylist((Context) call(model, "getContext")));
            if (item == null) return;
            // A guest menu can be prepared before the account's library finishes loading.
            // Leave that result pending so a tap can ask Apple again, without enabling
            // a disabled command or treating our own forced visibility as availability.
            if (item.isEnabled() && !item.isVisible() && !DownloadStatePolicy.ready()) {
                nativeCreation.remove(fragment);
            } else {
                nativeCreation.put(fragment, item.isVisible() && item.isEnabled());
            }
            item.setVisible(true).setEnabled(true);
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot prepare playlist menu", error);
        }
    }

    public static boolean choose(Object fragment, Object model, MenuItem item) {
        if (bypass == item) return false;
        try {
            Activity activity = (Activity) call(fragment, "requireActivity");
            if (item.getItemId() != newPlaylist(activity) || !eligible(model)) return false;
            chooser(activity, fragment, model, item, () -> call(fragment, "onOptionsItemSelected", item));
            return true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot open playlist menu", error);
            return false;
        }
    }

    public static boolean chooseEmpty(Object fragment, Object model, View.OnClickListener listener, View view) {
        if (bypass == listener || !(view instanceof TextView)) return false;
        try {
            Activity activity = (Activity) call(fragment, "requireActivity");
            String label = activity.getString(LibraryStrings.id(activity, "string", "new_playlist_button"));
            if (!label.contentEquals(((TextView) view).getText()) || !eligible(model)) return false;
            chooser(activity, fragment, model, listener, () -> listener.onClick(view));
            return true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot open empty playlist menu", error);
            return false;
        }
    }

    private static boolean canCreate(Activity activity, Object fragment, View root) {
        try {
            Boolean available = nativeCreation.get(fragment);
            if (available != null) return available;
            if (!DownloadStatePolicy.ready()) return false;
            // Probe only new_playlist. No overflow observer or changes to the visible toolbar.
            Menu menu = new PopupMenu(activity, root).getMenu();
            MenuItem item = menu.add(0, newPlaylist(activity), 0, "").setVisible(false);
            call(fragment, "voidhackPrepareNativePlaylistMenu", menu);
            return item.isVisible() && item.isEnabled();
        } catch (ReflectiveOperationException | RuntimeException error) {
            PatchLog.w(TAG, "Cannot refresh playlist creation availability", error);
            return false;
        }
    }

    private static void chooser(Activity activity, Object fragment, Object model, Object action,
                                MusicReflection.Action original) throws ReflectiveOperationException {
        View root = (View) call(fragment, "requireView");
        ArrayList<Action> options = new ArrayList<>();
        if (canCreate(activity, fragment, root)) options.add(new Action(Symbol.ADD, "smart_new_regular", () -> {
            bypass = action;
            try {
                original.run();
            } catch (ReflectiveOperationException | RuntimeException error) {
                PatchLog.w(TAG, "Cannot start playlist creation", error);
            } finally {
                bypass = null;
            }
        }));
        options.add(new Action(Symbol.SMART, "smart_create", () -> create(activity, model, root)));
        if (!SmartPlaylistStore.saved(activity).isEmpty()) {
            options.add(new Action(Symbol.BACKUP, "smart_backup_export", () -> SmartPlaylistBackup.exportAll(activity)));
        }
        options.add(new Action(Symbol.RESTORE, "smart_backup_import",
                () -> SmartPlaylistBackup.importBackup(activity, () -> reload(model, true))));
        SmartPlaylistMenu.showOptions(activity, null, options.toArray(new Action[0]));
    }

    private static void create(Activity activity, Object model, View root) {
        new SmartPlaylistEditor(activity, null, rule -> {
            if (!SmartPlaylistStore.update(activity, null, rule)) return;
            reload(model, true);
            open(root, rule.id);
        });
    }

    private static String ruleId(Object item) {
        if (item == null) return null;
        try {
            return SmartPlaylist.ruleId((String) item.getClass().getMethod("getId").invoke(item));
        } catch (ReflectiveOperationException | RuntimeException error) {
            return null;
        }
    }

    public static boolean onItemClick(View view, Object item) {
        String id = ruleId(item);
        if (id == null) return false;
        open(view, id);
        return true;
    }

    private static void open(View view, String id) {
        try {
            Bundle args = new Bundle();
            args.putString(SmartPlaylistResults.ARGUMENT, id);
            args.putInt("launchMode", 1);
            args.putBoolean("query_collaboration_data", false);
            int destination = LibraryStrings.id(view.getContext(), "id", "action_playlist");
            MusicReflection.invoke(MusicReflection.binding("M9.p", "M9.p", "vge", "wge"),
                    MusicReflection.binding("o", "n"), view, destination, args);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            PatchLog.w(TAG, "Cannot open Apple Music playlist", error);
            Toast.makeText(view.getContext(), LibraryStrings.text(view.getContext(), "smart_failed"), Toast.LENGTH_LONG).show();
        }
    }

    public static boolean onItemLongClick(View view, Object item) {
        String id = ruleId(item);
        if (id == null) return false;
        Context context = view.getContext();
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            context = ((ContextWrapper) context).getBaseContext();
        }
        if (!(context instanceof Activity)) return true;
        SmartPlaylistList list = ownerOf(item);
        if (list != null) {
            for (SmartPlaylist rule : list.rules) {
                if (rule.id.equals(id)) {
                    list.manage((Activity) context, rule);
                    break;
                }
            }
        }
        return true;
    }

    private static SmartPlaylistList ownerOf(Object item) {
        synchronized (sources) {
            for (SmartPlaylistList list : sources.values()) {
                for (Object row : list.items) if (row == item) return list;
            }
        }
        return null;
    }

    private void manage(Activity activity, SmartPlaylist rule) {
        Runnable refresh = () -> reload(model.get(), true);
        SmartPlaylistMenu.show(activity, rule, shuffle -> SmartPlaylistResults.play(activity, rule, shuffle),
                () -> new SmartPlaylistEditor(activity, rule, updated -> {
            if (SmartPlaylistStore.update(activity, rule, updated)) refresh.run();
        }), refresh, refresh);
    }

    static void confirmDelete(Activity activity, SmartPlaylist rule, Runnable deleted) {
        if (activity == null || activity.isDestroyed() || activity.isFinishing()) return;
        SmartPlaylistSheet.showConfirm(activity, LibraryStrings.text(activity, "smart_delete_title", rule.name),
                LibraryStrings.text(activity, "smart_delete_message"), true, () -> {
                    if (SmartPlaylistStore.update(activity, rule, null)) deleted.run();
                }, () -> {}, null);
    }
}
