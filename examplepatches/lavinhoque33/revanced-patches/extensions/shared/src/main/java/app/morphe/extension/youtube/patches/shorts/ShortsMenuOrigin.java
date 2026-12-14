/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.shorts;

import android.view.View;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.ResourceUtils;

/** Identifies the Shorts player's own overflow anchor, not just the player behind a menu. */
public final class ShortsMenuOrigin {
    static final String SENDER_VIEW = "com.google.android.libraries.youtube.rendering.elements.sender_view";

    private static final class NativeIds {
        static final int SHORTS_ROOT = id("reel_watch_fragment_root");
        static final int TOOLBAR = id("toolbar");
        static final int APP_BAR = id("appbar_layout");
        static final int[] PLAYER_HEADERS = {
                id("reel_static_header_group"),
                id("reel_header_options_container"),
                id("reel_player_header_container"),
                id("reel_player_top_section"),
                id("elements_top_bar_container"),
        };
        static final int[] PANEL_ROOTS = {
                id("reel_engagement_panel_overlay_root"),
                id("engagement_panel"),
                id("engagement_panel_content"),
                id("engagement_panel_wrapper"),
                id("app_engagement_panel"),
        };
    }

    private ShortsMenuOrigin() {
    }

    public static boolean isPlayerAnchor(@Nullable View anchor) {
        return isPlayerAnchor(anchor, NativeIds.SHORTS_ROOT, NativeIds.PLAYER_HEADERS, NativeIds.PANEL_ROOTS,
                NativeIds.TOOLBAR, NativeIds.APP_BAR);
    }

    static boolean isPlayerAnchor(@Nullable View anchor, int shortsRoot, int[] playerHeaders, int[] panelRoots,
                                  int toolbar, int appBar) {
        // In the Shorts feed the activity toolbar is a sibling of the reel, not part of its header.
        boolean insideToolbar = false;
        boolean insideAppBar = false;
        boolean insideHeader = false;
        boolean insideShorts = false;
        for (View view = anchor; view != null; view = view.getParent() instanceof View parent ? parent : null) {
            int id = view.getId();
            if (id <= 0) {
                continue;
            }
            if (contains(panelRoots, id)) {
                return false;
            }
            insideToolbar |= id == toolbar;
            insideAppBar |= insideToolbar && id == appBar;
            insideHeader |= contains(playerHeaders, id);
            insideShorts |= id == shortsRoot;
        }

        return insideAppBar || (insideHeader && insideShorts);
    }

    /**
     * Native sheet fragment associations, not a pending flag that another menu can consume.
     * The first normal row is a template for this build only.
     */
    static final class Sheets {
        private static final class Binding {
            Object template;
            boolean hasCustomRows;
        }

        private final Map<Object, Binding> bindings = new WeakHashMap<>();

        void bind(Object sheet, boolean playerMenu) {
            if (playerMenu) {
                bindings.put(sheet, new Binding());
            } else {
                bindings.remove(sheet);
            }
        }

        boolean hasCustomRows(Object sheet) {
            Binding binding = bindings.get(sheet);
            return binding != null && binding.hasCustomRows;
        }

        void markCustomRowsAdded(Object sheet) {
            bindings.get(sheet).hasCustomRows = true;
        }

        void rememberTemplate(Object sheet, @Nullable Object item, boolean elementTransformer) {
            if (elementTransformer || item == null) {
                return;
            }

            Binding binding = bindings.get(sheet);
            if (binding != null && binding.template == null) {
                binding.template = item;
            }
        }

        @Nullable
        Object takeTemplate(Object sheet) {
            Binding binding = bindings.get(sheet);
            if (binding == null) {
                return null;
            }

            Object template = binding.template;
            binding.template = null;
            binding.hasCustomRows = false;
            return template;
        }
    }

    private static boolean contains(int[] ids, int id) {
        for (int candidate : ids) {
            if (candidate == id) {
                return true;
            }
        }
        return false;
    }

    private static int id(String name) {
        return ResourceUtils.getIdIdentifier(name);
    }
}
