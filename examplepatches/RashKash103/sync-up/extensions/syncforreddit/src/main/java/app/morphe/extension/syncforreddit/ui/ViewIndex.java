package app.morphe.extension.syncforreddit.ui;

import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.Nullable;

/**
 * Every view of a window carrying one of the ids a style asks for, found in one walk.
 *
 * <p>A style asks for the views of several dozen ids before every frame. Walking the window once
 * for each of them was most of what a style cost while scrolling, so the window is walked once,
 * the first time a frame asks, and the rest of that frame is answered from it. Between
 * {@link #begin} and {@link #end} only, on the drawing thread; a view added part of the way
 * through a frame is found on the next, which adding it always brings.
 */
public final class ViewIndex {
    /** Whether the walk stops at a list, for a style that dresses no part of a list's rows. */
    private final boolean stopsAtLists;

    /** The views found, by id. Holds an entry for every id ever asked for. */
    private final SparseArray<ArrayList<View>> found = new SparseArray<>();

    @Nullable
    private View root;
    private boolean walked;

    public ViewIndex(boolean stopsAtLists) {
        this.stopsAtLists = stopsAtLists;
    }

    /** A frame starts dressing this window. */
    public void begin(View root) {
        clear();
        this.root = root;
    }

    /** The frame is dressed: nothing is held past it. */
    public void end() {
        root = null;
        clear();
    }

    private void clear() {
        walked = false;
        for (int at = 0; at < found.size(); at++) {
            // A new list rather than an emptied one, since a caller may still hold the old.
            if (!found.valueAt(at).isEmpty()) found.setValueAt(at, new ArrayList<>());
        }
    }

    /** @return The views under this one carrying the id, which is not to be changed. */
    public List<View> all(View under, int id) {
        if (id == 0 || id == View.NO_ID) return new ArrayList<>();
        if (under != root) {
            ArrayList<View> here = new ArrayList<>();
            collect(under, id, here);
            return here;
        }
        ArrayList<View> known = found.get(id);
        if (known == null) {
            known = new ArrayList<>();
            found.put(id, known);
            // Asked for the first time after this frame's walk: found by itself this once.
            if (walked) collect(under, id, known);
        }
        if (!walked) {
            walked = true;
            walk(under);
            known = found.get(id);
        }
        return known;
    }

    private void walk(View view) {
        int id = view.getId();
        if (id != View.NO_ID) {
            ArrayList<View> wanted = found.get(id);
            if (wanted != null) wanted.add(view);
        }
        if (view instanceof ViewGroup && !(stopsAtLists && isList(view))) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) walk(group.getChildAt(at));
        }
    }

    private void collect(View view, int id, List<View> into) {
        if (view.getId() == id) into.add(view);
        if (view instanceof ViewGroup && !(stopsAtLists && isList(view))) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                collect(group.getChildAt(at), id, into);
            }
        }
    }

    /** Whether each class of view is a list, which its name says. */
    private static final Map<Class<?>, Boolean> LISTS = new HashMap<>();

    private static boolean isList(View view) {
        Class<?> type = view.getClass();
        Boolean list = LISTS.get(type);
        if (list == null) {
            list = type.getName().endsWith("RecyclerView");
            LISTS.put(type, list);
        }
        return list;
    }
}
