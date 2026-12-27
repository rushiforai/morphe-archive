package com.akshaykadam.pixelboard.extension.themes;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Panta's 「液体ガラス」 section of Gboard's theme list, right above the colors. Its cards are made from
 * Gboard's "add a theme" tile; what they show and open is in dev.mozkey.bridge.GlassThemes, called
 * by name because this module does not know that one (without it there is no section).
 */
final class GlassThemeSection {
    private static final String TAG = "PantaGlassSection";
    private static final String TITLE = "液体ガラス";
    private static final int CATEGORY_TYPE_USER = 6;
    private static final Set<Object> ADAPTERS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final WeakHashMap<Object, String> STATES = new WeakHashMap<>();
    private static final WeakHashMap<View, Drawable> CARDS = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> LISTENED = new WeakHashMap<>();
    private static volatile String[] cards;

    private GlassThemeSection() {
    }

    private static Object call(String name, Class<?>[] types, Object... args) throws Exception {
        return Class.forName("dev.mozkey.bridge.GlassThemes").getMethod(name, types).invoke(null, args);
    }

    private static int indexOf(String label) {
        String[] c = cards;
        if (c == null || label == null) return -1;
        for (int i = 0; i < c.length; i++) if (c[i].equals(label)) return i;
        return -1;
    }

    static void sync(Context context, Object peer) {
        try {
            // Another list once the user has added or removed a picture.
            String[] c = cards = (String[]) call("cards", new Class<?>[] {Context.class}, context);
            Object list = GboardCustomThemeRuntime.getCategoryAdapter(peer);
            if (c == null || list == null) return;
            List<String> titles = GboardCustomThemeRuntime.getCategoryTitles(list);
            List<Object> adapters = GboardCustomThemeRuntime.getCategoryItemAdapters(list);
            List<Object> peers = GboardCustomThemeRuntime.getCategoryPeers(list);
            if (titles == null || adapters == null || peers == null) return;
            int at = -1;
            for (int i = 0; i < adapters.size(); i++) if (ADAPTERS.contains(adapters.get(i))) at = i;
            String state = (String) call("state", new Class<?>[] {Context.class}, context);
            if (at >= 0 && state.equals(STATES.get(list))) return;
            List<Object> items = new ArrayList<>();
            for (String label : c) {
                Object tile = GboardCustomThemeRuntime.createAddOrImportTile(label);
                if (tile != null) items.add(tile);
            }
            Object adapter = GboardCustomThemeRuntime.createCategoryItemAdapter(CATEGORY_TYPE_USER, items, peer);
            if (adapter == null || items.isEmpty()) return;
            ADAPTERS.add(adapter);
            if (at >= 0) {
                adapters.set(at, adapter);
            } else {
                // After "Default": before the colors.
                int id = GboardCustomThemeRuntime.getDefaultCategoryTitleResId();
                int i = id != 0 ? titles.indexOf(context.getString(id)) : -1;
                at = i >= 0 ? i + 1 : Math.min(1, adapters.size());
                titles.add(at, TITLE);
                adapters.add(at, adapter);
                peers.add(at, peer);
            }
            STATES.put(list, state);
            GboardCustomThemeRuntime.notifyCategoryDataSetChanged(list);
        } catch (Throwable t) {
            Log.w(TAG, "sync", t);
        }
    }

    /** The tiles' views are used again for other tiles: what is put on them has to go again. */
    static void onBind(String label, View view) {
        try {
            int i = indexOf(label);
            Drawable card = i < 0 ? null
                    : (Drawable) call("card", new Class<?>[] {Context.class, int.class}, view.getContext(), i);
            // Over the tile, not as its foreground: the card there keeps that for itself.
            Drawable was = CARDS.remove(view);
            if (was != null) view.getOverlay().remove(was);
            if (card != null) {
                CARDS.put(view, card);
                view.getOverlay().add(card);
                card.setBounds(0, 0, view.getWidth(), view.getHeight());
                if (LISTENED.put(view, true) == null) {
                    view.addOnLayoutChangeListener((v, l, t, r, bt, ol, ot, or, ob) -> {
                        Drawable d = CARDS.get(v);
                        if (d != null) d.setBounds(0, 0, r - l, bt - t);
                    });
                }
            }
            if (i >= 0) view.setContentDescription(label);
        } catch (Throwable t) {
            Log.w(TAG, "bind", t);
        }
    }

    static boolean onClick(String label, Context context) {
        int i = indexOf(label);
        if (i < 0 || context == null) return false;
        try {
            call("open", new Class<?>[] {Context.class, int.class}, context, i);
        } catch (Throwable t) {
            Log.w(TAG, "open", t);
        }
        return true;
    }
}
