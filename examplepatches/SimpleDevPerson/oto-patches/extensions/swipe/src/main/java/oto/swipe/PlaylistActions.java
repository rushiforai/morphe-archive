package oto.swipe;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class PlaylistActions {
    private static final int REMOVE_FROM_PLAYLIST = 0x7f0a052f;
    private static final ThreadLocal<Removal> REMOVAL = new ThreadLocal<>();
    private static PlaylistActions instance;
    private final Class<?> mainActivity;
    private final Class<?> playlistAdapter;
    private final Field boundAdapter;
    private final Field fragment;
    private final Method bindingPosition;
    private final Method headerCount;
    private final Method editable;
    private final Method songs;
    private final Method remove;
    private final Method picker;

    private PlaylistActions(ClassLoader loader) throws ReflectiveOperationException {
        mainActivity = Class.forName("a\u030e", false, loader);
        playlistAdapter = Class.forName("o\u0360", false, loader);
        Class<?> holder = Class.forName("\u043e\u0338", false, loader);
        boundAdapter = holder.getField("a\u0312");
        bindingPosition = holder.getMethod("a\u0305");
        headerCount = playlistAdapter.getMethod("a\u031b");
        fragment = playlistAdapter.getField("a\u031a");
        Class<?> playlist = fragment.getType();
        editable = playlist.getMethod("a\u032d");
        songs = playlist.getMethod("a\u0322");
        remove = playlist.getMethod("a\u030d", MenuItem.class);
        picker = Class.forName("i\u0367", false, loader).getMethod("a\u0307", mainActivity, ArrayList.class);
    }

    static PlaylistActions get(Object holder) throws ReflectiveOperationException {
        if (instance == null) instance = new PlaylistActions(holder.getClass().getClassLoader());
        return instance;
    }

    Object playlistFor(Object holder) throws ReflectiveOperationException {
        Object adapter = boundAdapter.get(holder);
        return playlistAdapter.isInstance(adapter) ? fragment.get(adapter) : null;
    }

    boolean choose(View row, Object song) throws ReflectiveOperationException {
        Context context = row.getContext();
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            context = ((ContextWrapper) context).getBaseContext();
        }
        if (!mainActivity.isInstance(context) || ((Activity) context).isFinishing()) return false;
        picker.invoke(null, context, new ArrayList<>(Collections.singletonList(song)));
        return true;
    }

    boolean remove(View row, Object holder, Object song, Object playlist) throws ReflectiveOperationException {
        if (playlistFor(holder) != playlist || !(boolean) editable.invoke(playlist)) return false;
        int position = (int) bindingPosition.invoke(holder) - (int) headerCount.invoke(boundAdapter.get(holder));
        List<?> items = (List<?>) songs.invoke(playlist);
        if (position < 0 || position >= items.size() || !Objects.equals(items.get(position), song)) return false;
        MenuItem action = new PopupMenu(row.getContext(), row).getMenu().add(0, REMOVE_FROM_PLAYLIST, 0, "");
        REMOVAL.set(new Removal(playlist, position));
        try {
            return (boolean) remove.invoke(playlist, action);
        } finally {
            REMOVAL.remove();
        }
    }

    // Let Oto update and persist the playlist using exactly the swiped adapter position.
    public static ArrayList<Integer> removalIndices(Object playlist, ArrayList<Integer> selected) {
        Removal removal = REMOVAL.get();
        if (removal == null || removal.playlist != playlist) return selected;
        return new ArrayList<>(Collections.singletonList(removal.position));
    }

    private static final class Removal {
        final Object playlist;
        final int position;

        Removal(Object playlist, int position) {
            this.playlist = playlist;
            this.position = position;
        }
    }
}
