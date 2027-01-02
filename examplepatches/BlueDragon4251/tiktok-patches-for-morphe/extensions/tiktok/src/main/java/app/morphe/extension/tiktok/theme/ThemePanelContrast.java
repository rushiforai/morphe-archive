package app.morphe.extension.tiktok.theme;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/** Repair neutral stock paints inside known TikTok panels. All entry points run on the UI thread. */
final class ThemePanelContrast {
    private enum Area { SCAN, PROFILE, BIO, SIDEBAR, CELL, INBOX, SEARCH, SHARE, PREFS, DIALOG, GRID }
    private static final SparseArray<String> NAMES = new SparseArray<>();
    private static final WeakHashMap<View, Saved> CHANGES = new WeakHashMap<>();
    private static final WeakHashMap<View, Long> NEXT = new WeakHashMap<>();

    static void apply(View root) { run(root, Area.SCAN); }

    static boolean ownsPlane(View view) {
        Saved value = CHANGES.get(view);
        return value != null && value.plane != null && view.getBackground() == value.plane;
    }

    static void sparkInsets(View root, View panel) {
        if (panel.getId() == 0x7f0a6dd0) return;
        ThemePanelContrast theme = new ThemePanelContrast(root.getContext());
        View wrapper = root.findViewById(0x7f0a6dd0);
        if (wrapper != null) theme.plane(wrapper);
        View bar = root.findViewById(android.R.id.navigationBarBackground);
        if (bar != null) theme.plane(bar);
    }

    static void settingsInsets(View root) {
        // On edge-to-edge builds, the areas outside hb_ are drawn by the host, not system bars.
        View host = root.findViewById(0x7f0a625f);
        if (host == null) return;
        ThemePanelContrast panel = new ThemePanelContrast(root.getContext());
        if (panel.activityTabs(host)) return;
        panel.profileViews(host);
        panel.activitySettings(host);
        if (host.findViewById(0x7f0a1a66) == null) return;
        // Some builds inset the ComposeView itself, others inset an unnamed intermediate
        // wrapper. Supply the actual backing plane all the way up to the host.
        View content = host.findViewById(0x7f0a1a66);
        for (int i = 0; i < 6 && content != null; i++) {
            panel.plane(content);
            if (content == host || !(content.getParent() instanceof View)) break;
            content = (View) content.getParent();
        }
    }
    // Activity and New followers use a separate horizontal tab strip above
    // a pager. The status inset belongs to the unnamed page, not the list.
    private boolean activityTabs(View host) {
        View scroll = host.findViewById(0x7f0a4e0d); // qzp
        if (!(scroll instanceof ViewGroup) || !(scroll.getParent() instanceof ViewGroup)
                || !scroll.isShown()) return false;
        ViewGroup page = (ViewGroup) scroll.getParent();
        View tabs = scroll.findViewById(0x7f0a4e0c);
        View pager = page.findViewById(0x7f0a4e0e);
        View back = page.findViewById(0x7f0a4e09);
        if (tabs == null || pager == null || pager.getParent() != page
                || back == null || back.getParent() != page) return false;
        View activity = tabs.findViewById(0x7f0a7ffd);
        View followers = tabs.findViewById(0x7f0a8014);
        if (activity == null || followers == null
                || !(activity.findViewById(0x7f0a7fff) instanceof TextView)
                || !(followers.findViewById(0x7f0a8016) instanceof TextView)) return false;
        plane(host);
        plane(page);
        plane(scroll);
        plane(tabs);
        plane(back);
        tintBacking(activity);
        tintBacking(followers);
        caption(activity, 0x7f0a7fff, text);
        caption(followers, 0x7f0a8016, text);
        symbol(activity, 0x7f0a7ffb, text);
        symbol(back, 0x7f0a4e08, text);
        View marker = activity.findViewById(0x7f0a7ffe);
        if (marker != null) tintBacking(marker, text);
        View second = named(followers, "tab_followers_indicator");
        if (second != null) tintBacking(second, text);
        View all = pager.findViewById(0x7f0a6d46);
        if (all != null && all.findViewById(0x7f0a923b) instanceof TextView) {
            caption(all, 0x7f0a923b, secondary);
            symbol(all, 0x7f0a3818, secondary);
        }
        systemBars(host.getRootView());
        return true;
    }

    // The title and list live in separate branches of the same host. The empty
    // state replaces the entire list, including its adapter and row backgrounds.
    private void profileViews(View host) {
        View header = host.findViewById(0x7f0a865c);
        if (header == null || !(header.getParent() instanceof ViewGroup)) return;
        ViewGroup page = (ViewGroup) header.getParent();
        View list = page.findViewById(0x7f0a9ab9);
        View empty = page.findViewById(0x7f0a7b66);
        boolean rows = list instanceof ViewGroup && list.isShown();
        boolean blank = empty != null && empty.isShown() && empty.findViewById(0x7f0a3731) instanceof ImageView
                && empty.findViewById(0x7f0a8692) instanceof TextView
                && empty.findViewById(0x7f0a4e40) instanceof TextView;
        if (!rows && !blank) return;
        plane(host);
        plane(page);
        if (rows) {
            backTo(list, page);
            ViewGroup group = (ViewGroup) list;
            for (int i = 0; i < group.getChildCount(); i++) {
                View row = group.getChildAt(i);
                if (row.getId() != 0x7f0a655a) continue;
                // Keep the avatar, unread-row shape and the native relation button intact.
                tintBacking(row);
                caption(row, 0x7f0a9072, text);
            }
        }
        if (blank) {
            backTo(empty, page);
            caption(empty, 0x7f0a8692, text);
            caption(empty, 0x7f0a4e40, secondary);
            symbol(empty, 0x7f0a3731, secondary);
        }
        View note = page.findViewById(0x7f0a5427);
        if (note != null) {
            tintBacking(note);
            caption(note, 0x7f0a933b, text);
            symbol(note, 0x7f0a3e3f, text);
        }
        systemBars(host.getRootView());
    }

    private void systemBars(View root) {
        View nav = root.findViewById(android.R.id.navigationBarBackground);
        if (nav != null) plane(nav);
        ThemeEngine.updateSystemBarIconContrast(root, ThemeEngine.backgroundColor(root.getContext()), surface);
    }

    private void caption(View row, int id, int color) {
        View label = row.findViewById(id);
        if (label instanceof TextView && !(label instanceof EditText) && !(label instanceof Button))
            ink((TextView) label, color);
    }

    private void symbol(View row, int id, int color) {
        View image = row.findViewById(id);
        if (image instanceof ImageView) glyph((ImageView) image, color);
    }

    private void backTo(View child, View parent) {
        for (int i = 0; i < 6 && child != null && child != parent; i++) {
            plane(child);
            child = child.getParent() instanceof View ? (View) child.getParent() : null;
        }
    }

    static void avatarPreview(View root) {
        View panel = root.findViewById(0x7f0a284f);
        if (panel == null || panel.findViewById(0x7f0a284e) == null) return;
        View share = panel.findViewById(0x7f0a284b);
        if (share == null || share.getParent() != panel) return;
        ThemePanelContrast theme = new ThemePanelContrast(root.getContext());
        theme.plane(panel);
        theme.symbol(panel, 0x7f0a16f3, theme.text);
        theme.plane(share);
        theme.caption(share, 0x7f0a74d1, theme.text);
        View list = share.findViewById(0x7f0a14fa);
        if (list instanceof ViewGroup) {
            theme.backTo(list, share);
            ViewGroup items = (ViewGroup) list;
            for (int i = 0; i < items.getChildCount(); i++) {
                View row = items.getChildAt(i);
                theme.tintBacking(row);
                theme.caption(row, 0x7f0a7470, theme.text);
            }
        }
        theme.systemBars(root);
    }

    // Activity center uses both an embedded site and native subpages. The same Android
    // host also shows account settings, so require a matching header and its sibling.
    private void activitySettings(View host) {
        View header = host.findViewById(0x7f0a524a); // rs1
        View tabs = host.findViewById(0x7f0a8005); // tab_bar_ads_activity_history
        View body = host.findViewById(0x7f0a2f57); // l96
        if (header != null && tabs != null && body != null && header.getParent() == tabs.getParent()
                && tabs.getParent() == body.getParent() && header.getParent() instanceof View) {
            plane(host);
            plane((View) header.getParent());
            plane(tabs);
            plane(body);
            if (!ThemeNativeTargets.isOwned(header)) ThemeNativeTargets.header(header);
            historyRows(body, 0);
            return;
        }
        header = host.findViewById(0x7f0a5242); // rrt
        View options = host.findViewById(0x7f0a4b46); // qgh
        if (header == null || options == null || !(options.getParent() instanceof View)
                || options.getParent().getParent() != header.getParent()
                || !(header.getParent() instanceof View)
                || options.findViewById(0x7f0a1498) == null
                || options.findViewById(0x7f0a8bb5) == null) return;
        if (!ThemeNativeTargets.isOwned(header)) ThemeNativeTargets.header(header);
        plane(host);
        plane((View) header.getParent());
        tintBacking((View) options.getParent());
        plane(options);
    }

    // Ad history and ad reviews keep separate d1x containers in the same body.
    // findViewById can return a hidden sibling. Handle each visible page during
    // the existing bounded native walk and never descend into web content.
    private void historyPage(ViewGroup page) {
        if (!page.isShown() || !page.isHardwareAccelerated() || !ThemeEngine.isDarkUi(page.getContext())) return;
        for (int i = 0; i < Math.min(page.getChildCount(), 8); i++) {
            View child = page.getChildAt(i);
            if (!(child instanceof ViewGroup) || child.getVisibility() != View.VISIBLE) continue;
            ViewGroup host = (ViewGroup) child;
            for (int j = 0; j < Math.min(host.getChildCount(), 8); j++) {
                View browser = host.getChildAt(j);
                if (browser.getVisibility() != View.VISIBLE
                        || !"WebKitView".equals(browser.getClass().getSimpleName())) continue;
                Saved state = CHANGES.get(page);
                if (state == null) state = save(page);
                int type = page.getLayerType();
                if (type != View.LAYER_TYPE_NONE && !(state.layer && type == View.LAYER_TYPE_HARDWARE)) return;
                if (!state.layer || type == View.LAYER_TYPE_NONE || state.layerBg != surface || state.layerFg != text) {
                    page.setLayerType(View.LAYER_TYPE_HARDWARE, SparkPanel.palette(surface, text));
                    state.layer = true;
                    state.layerBg = surface;
                    state.layerFg = text;
                }
                return;
            }
        }
    }

    private void historyRows(View node, int depth) {
        if (depth > 8 || remaining-- < 1 || node.getVisibility() != View.VISIBLE || node instanceof WebView) return;
        if (node.getId() == 0x7f0a0383) {
            if (node instanceof ViewGroup) historyPage((ViewGroup) node);
            return;
        }
        if (node instanceof TextView) {
            switch (node.getId()) {
                case 0x7f0a8f2c: // date range
                case 0x7f0a8f33: ink((TextView) node, text); break;
                case 0x7f0a8f32:
                case 0x7f0a8f2a: ink((TextView) node, secondary); break;
            }
        } else if (node instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) node;
            if (node.getId() == 0x7f0a6d5e) plane(node);
            else if (!ownsPlane(node)) fill(node, true);
            for (int i = 0; i < group.getChildCount() && remaining > 0; i++) {
                historyRows(group.getChildAt(i), depth + 1);
            }
        }
    }

    static void profile(View root) { run(root, Area.PROFILE); }
    static void sidebar(View root) { run(root, Area.SIDEBAR); }
    static void search(View root) { run(root, Area.SEARCH); }
    // The pager retains off-screen trees. Walk visible hosts, then only these 48.4.2
    // subtrees. In particular, never infer what a chat row is from its contents.
    private static final WeakHashMap<View, Long> SCANS = new WeakHashMap<>();

    // Native targets and the active sheet observer survive SplashActivity decor recreation.
    static void refreshRoot(View root) {
        if (root == null || !root.isAttachedToWindow()) return;
        long now = SystemClock.uptimeMillis();
        Long until = SCANS.get(root);
        if (until != null && until > now) return;
        SCANS.put(root, now + 280);
        visible(root);
    }

    static void visible(View root) {
        try {
            if (root == null || !root.isShown()) return;
            if ("default".equals(ThemeStateStore.currentPreset(root.getContext()))) {
                restore(root);
                return;
            }
            // Only rescan dialogs already identified as post-save or feed action sheets.
            // Their adapters can populate or recycle rows after focus changes.
            Saved state = CHANGES.get(root);
            if (state != null && state.observedSheet && nativeSheet(root)) return;
            ThemePanelContrast panel = new ThemePanelContrast(root.getContext());
            // Search can reset the same navigation inset even if Friends is off screen.
            panel.bottomInset(root);
            View front = ProfileContrast.frontProfile(root);
            panel.detailInset(root, front != null ? front : panel.detailPlayer(root));
            View profileBar = root.findViewById(ThemeNavigation.PROFILE_HEADER);
            if (panel.onscreen(profileBar) && root.hasWindowFocus()) panel.systemBars(root);
            // The chat and search overlays are siblings of the pager. Other pages can
            // retain thousands of views (and consume a recursive scan's visit budget).
            int[] targets = {0x7f0a1523, 0x7f0a4b47, 0x7f0a29ed, 0x7f0a2ef2, 0x7f0a2d3a, 0x7f0a2f69};
            for (int id : targets) {
                try {
                    View hit = root.findViewById(id);
                    if (panel.onscreen(hit)) panel.hosts(hit, 0);
                } catch (RuntimeException | LinkageError ignored) { }
            }
            if (root.findViewById(0x7f0a3be4) != null) panel.playlists(root, 0);
        } catch (RuntimeException | LinkageError ignored) { }
    }

    private final android.graphics.Rect bounds = new android.graphics.Rect();

    private boolean onscreen(View view) {
        return view != null && view.isShown() && view.getAlpha() > 0 && view.getGlobalVisibleRect(bounds);
    }

    private void playlists(View node, int depth) {
        if (remaining-- <= 0 || depth > 42 || !(node instanceof ViewGroup)
                || node.getVisibility() != View.VISIBLE || node instanceof WebView) return;
        if (node.getId() == 0x7f0a3be4) {
            hosts(node, 0);
            return;
        }
        if (node.getId() == 0x7f0a1523 || node.getId() == 0x7f0a2d2e
                || node.getId() == 0x7f0a29ed || node.getId() == 0x7f0a2ef2) return;
        ViewGroup group = (ViewGroup) node;
        for (int i = 0; i < group.getChildCount() && remaining > 0; i++) playlists(group.getChildAt(i), depth + 1);
    }

    private void hosts(View node, int depth) {
        if (remaining-- <= 0 || depth > 54 || !(node instanceof ViewGroup)
                || node.getVisibility() != View.VISIBLE || node.getAlpha() == 0f || node instanceof WebView) return;
        ViewGroup group = (ViewGroup) node;
        int id = node.getId();
        if (id == 0x7f0a2f69) {
            friends(group);
            return;
        }
        if (id == 0x7f0a2d3a && onscreen(node) && group.findViewById(0x7f0a8624) != null) {
            // The tab strip is a sibling of the video pager in the 48.4.2 hierarchy.
            FeedOverlayContrast.refresh(group);
        }
        if (id == 0x7f0a1523) { // gbv, chat overlay
            if (onscreen(node)) {
                View host = node.findViewById(0x7f0a1517);
                if (host != null) conversation(host);
            }
            return;
        }
        if (id == 0x7f0a29ed) { // k8p, painted gutter and staggered cards
            if (onscreen(node)) community(node);
            return;
        }
        if (id == 0x7f0a4b47 && node.findViewById(0x7f0a0189) != null) {
            if (onscreen(node)) suggestions(node);
            return;
        }
        if (id == 0x7f0a2ef2) {
            View prompt = node.findViewById(0x7f0a21f0);
            if (onscreen(prompt)) {
                View action = prompt.findViewById(0x7f0a21eb);
                // The close button belongs to iqc, a sibling of iqf, not its child.
                View row = prompt.getParent() instanceof View ? (View) prompt.getParent() : null;
                View slot = row == null ? null : row.findViewById(0x7f0a21ed);
                View close = slot == null ? null : slot.findViewById(0x7f0a21ec);
                if (action != null) {
                    // TuxButton can draw its own lettering. Keep both the native label
                    // and a platform TextView readable over the same dark backing.
                    if (action instanceof TextView) ink((TextView) action, text);
                    tintBacking(action);
                    if ("TuxButton".equals(action.getClass().getSimpleName())
                            && action.isHardwareAccelerated() && Build.VERSION.SDK_INT >= 33) {
                        LiveInk.button(action, surface, text);
                    }
                }
                if (close instanceof ImageView) glyph((ImageView) close, text);
            }
            return;
        }
        if (id == 0x7f0a3be4) { // playlist strip is outside top_widget_container
            View container = node.findViewById(0x7f0a19d9);
            View strip = container == null ? null : container.findViewById(0x7f0a6dc1);
            if (onscreen(strip) && strip instanceof ViewGroup && strip.findViewById(0x7f0a19d7) != null) {
                feedStrip(strip, node);
                playlist((ViewGroup) strip, 0);
                actionLabel(strip.findViewById(0x7f0a125d), surface | Color.BLACK,
                        ThemeEngine.dividerColor(strip.getContext())); // fto, play all
            }
            // Same host, different content. This is the suggested search below
            // the caption, distinct from a playlist and from the video itself.
            View query = container == null ? null : container.findViewById(0x7f0a2b85);
            if (onscreen(query)) {
                View row = query.findViewById(0x7f0a70cb);
                if (row != null && row.findViewById(0x7f0a70ca) instanceof TextView
                        && row.findViewById(0x7f0a19d1) instanceof ImageView) {
                    feedStrip(query, node);
                    caption(row, 0x7f0a70ca, text);
                    symbol(row, 0x7f0a19d1, text);
                    symbol(query, 0x7f0a7003, text);
                }
            }
            return;
        }

    }

    // Both strips sit over actual video pixels. Avoid stacking opaque parents
    // behind them, but leave the player, seek bar, and widget host alone.
    private void feedStrip(View strip, View host) {
        int alpha = Math.max(158, Math.min(179, Color.alpha(surface)));
        plane(strip, (surface & 0x00ffffff) | (alpha << 24));
        View parent = strip;
        for (int i = 0; i < 5 && parent != host && parent.getParent() instanceof View; i++) {
            parent = (View) parent.getParent();
            if (parent.getBackground() != null) plane(parent, Color.TRANSPARENT);
        }
    }

    // In SplashActivity, search/profile detail uses a separate wxg host. The
    // same ID also labels the author, so resolve it from the seek bar upwards.
    private View detailPlayer(View root) {
        View seek = root.findViewById(0x7f0a71f8); // xp8
        if (seek == null || (seek.findViewById(0x7f0a993f) == null
                && part(seek, "video_seek_bar") == null)) return null;
        View player = seek;
        for (int i = 0; i < 3 && player.getParent() instanceof ViewGroup; i++) {
            player = (View) player.getParent();
            if (player.getId() == 0x7f0a6dd0) break;
        }
        if (player.getId() != 0x7f0a6dd0) return null;
        View feed = detailSlot(player, 0x7f0a69fc); // w7z
        View footer = detailSlot(player, 0x7f0a0dae); // ev_
        if (feed == null || footer == null) return null;
        // A retained player can still have a full visible rect under its sibling.
        View profile = detailProfile(root, player);
        if (profile != null) return profile;
        if (!onscreen(seek) || !onscreen(player) || bounds.width() < root.getWidth() * .85f) return null;
        if (!(feed instanceof ViewGroup) || !onscreen(feed) || !onscreen(footer)) return null;
        // A56 48.4.2 binds the collapsed comment editor deep inside ev_.
        // Resolve its own row even when resource-name lookup is unavailable.
        View wrap = detailSlot(footer, 0x7f0a6d92); // wvs
        View row = detailSlot(wrap, 0x7f0a56f2); // sn9
        View bottom = detailSlot(row, 0x7f0a1ab4); // hdd
        if (bottom == null) bottom = part(part(part(footer, "wvs"), "sn9"), "hdd");
        View strip = detailSlot(bottom, 0x7f0a0dba);
        if (strip == null) strip = part(bottom, "ev1");
        View box = strip == null ? null : strip.findViewById(0x7f0a184c);
        View field = box == null ? null : box.findViewById(0x7f0a184e);
        View top = detailSlot(player, 0x7f0a2f67); // l9l
        View search = part(top, "q9k");
        View query = part(search, "q9m");
        if (!onscreen(query) && !onscreen(field)) return null;

        // Only the detail feed gets the existing author/caption span and shadow rules.
        FeedOverlayContrast.refresh((ViewGroup) feed);
        if (onscreen(query)) {
            tintBacking(query, 0x99000000);
            detailLabel(query.findViewById(0x7f0a922b)); // tv_search_sug_word
            View action = part(search, "tv_bar_search");
            detailLabel(action != null ? action : part(top, "tv_bar_search"));
            View lens = part(query, "oim");
            if (lens instanceof ImageView) icon((ImageView) lens, true, Color.WHITE);
        }
        if (onscreen(field) && field.getParent() == box && onscreen(strip)) {
            // The footer covers the entire video. Only the short input strip may be opaque.
            View fill = box.findViewById(0x7f0a4329); // oyb, preserve rounded corners
            if (fill != null && fill.getParent() == box && strip.getHeight() > 0
                    && strip.getHeight() <= player.getHeight() / 8
                    && strip.getWidth() >= player.getWidth() * .85f) plane(strip);
            if (fill != null) tintBacking(fill, surface | Color.BLACK);
            if (field instanceof TextView) {
                tintBacking(field, surface | Color.BLACK);
                editor((TextView) field);
            }
            View tools = box.findViewById(0x7f0a3720); // mp1
            if (tools == null) tools = part(strip, "mp1");
            if (onscreen(tools)) {
                symbol(tools, 0x7f0a3f88, text); // o_8
                symbol(tools, 0x7f0a3ec0, text); // o4t
                symbol(tools, 0x7f0a3dba, text); // nxq
            }
        }
        return player;
    }

    // The measured player and public profile put their slots one or two
    // levels below each page. Avoid searching the retained feed and profile grid.
    private static View detailSlot(View page, int id) {
        if (!(page instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) page;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getId() == id) return child;
            if (!(child instanceof ViewGroup)) continue;
            ViewGroup wrap = (ViewGroup) child;
            for (int j = 0; j < wrap.getChildCount(); j++) {
                View slot = wrap.getChildAt(j);
                if (slot.getId() == id) return slot;
            }
        }
        return null;
    }

    private View detailProfile(View root, View player) {
        if (!(player.getParent() instanceof ViewGroup)) return null;
        ViewGroup pages = (ViewGroup) player.getParent();
        boolean playerVisible = onscreen(player) && bounds.width() >= root.getWidth() * .85f;
        for (int i = pages.getChildCount() - 1; i >= 0; i--) {
            View profile = pages.getChildAt(i);
            if (profile.getId() != 0x7f0a64fe || !onscreen(profile)
                    || bounds.width() < root.getWidth() * .85f) continue;
            if (playerVisible && (profile.getZ() < player.getZ() ||
                    (profile.getZ() == player.getZ() && i < pages.indexOfChild(player)))) continue;
            View bar = detailSlot(profile, 0x7f0a5249); // rs0
            View body = detailSlot(profile, 0x7f0a1ab4); // hdd
            if (!onscreen(bar) || !onscreen(body)) continue;
            View refresh = detailSlot(body, 0x7f0a69fc);
            View content = detailSlot(refresh, 0x7f0a64fe);
            if (content == null) content = detailSlot(refresh, 0x7f0a6f4e); // alternate x7s
            View identity = detailSlot(content, 0x7f0a6501);
            if (identity == null || !ThemeNativeTargets.header(bar)) continue;
            View status = detailSlot(profile, 0x7f0a7b2e);
            if (onscreen(status)) plane(status, ThemeEngine.backgroundColor(root.getContext()) | Color.BLACK);
            if (onscreen(identity)) {
                detailName(identity.findViewById(0x7f0a6553), text); // vbq
                detailName(identity.findViewById(0x7f0a651c), secondary); // va9
            }
            return profile;
        }
        return null;
    }

    private void detailName(View slot, int color) {
        if (!onscreen(slot)) return;
        if (slot instanceof TextView && !(slot instanceof EditText) && !(slot instanceof Button)) {
            ink((TextView) slot, color);
        } else if (slot instanceof ViewGroup) {
            ViewGroup row = (ViewGroup) slot;
            for (int i = 0; i < row.getChildCount(); i++) {
                View label = row.getChildAt(i);
                if (label instanceof TextView && "TuxTextView".equals(label.getClass().getSimpleName())
                        && onscreen(label)) ink((TextView) label, color);
            }
        }
    }

    private void detailLabel(View view) {
        if (view instanceof TextView && !(view instanceof EditText) && onscreen(view)) {
            ink((TextView) view, Color.WHITE);
            shadow((TextView) view);
        }
    }

    // Only the uncovered navigation inset below the measured player may be
    // painted. Never cover playback pixels, an IME, or a full-height app view.
    static int detailBarHeight(int height, int bottom, int navigation, boolean ime) {
        int gap = height - bottom;
        if (ime || navigation <= 0 || gap <= 0 || gap > height / 8 || gap > navigation + 2) return 0;
        return Math.min(gap, navigation);
    }

    private void detailInset(View root, View player) {
        Saved state = CHANGES.get(root);
        int height = root.getHeight(), size = 0;
        if (player != null && Build.VERSION.SDK_INT >= 30 && root.hasWindowFocus()
                && player.getGlobalVisibleRect(bounds) && bounds.width() >= root.getWidth() * .95f) {
            android.view.WindowInsets insets = root.getRootWindowInsets();
            if (insets != null) {
                size = detailBarHeight(height, bounds.bottom,
                        insets.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom,
                        insets.isVisible(android.view.WindowInsets.Type.ime()));
            }
        }
        if (size == 0) {
            if (state != null) state.removeDetailBar(root);
            return;
        }
        ThemeEngine.updateSystemBarIconContrast(root, ThemeEngine.backgroundColor(root.getContext()), surface);
        if (state == null) state = save(root);
        int color = surface | Color.BLACK;
        if (state.detailBar == null) {
            state.detailBar = new ColorDrawable(color);
            root.getOverlay().add(state.detailBar);
        }
        if (state.detailBar.getColor() != color) state.detailBar.setColor(color);
        state.detailBar.setBounds(0, height - size, root.getWidth(), height);
    }

    private void bottomInset(View root) {
        View fill = root.findViewById(0x7f0a23f8); // j4h under the app's bottom navigation
        View bar = root.findViewById(0x7f0a4c3e);
        if (fill != null && bar != null && fill.getWidth() == bar.getWidth()
                && fill.getHeight() > 0 && fill.getHeight() < root.getHeight() / 8
                && fill.getBottom() == root.getHeight()) plane(fill);
    }

    private void friends(ViewGroup header) {
        View tabs = header.findViewById(0x7f0a802b);
        View actions = header.findViewById(0x7f0a165a);
        if (tabs == null || actions == null || header.findViewById(0x7f0a1627) == null) return;
        View title = tabs.findViewById(0x7f0a8046);
        View search = actions.findViewById(0x7f0a36ff);
        if (title instanceof TextView) {
            ink((TextView) title, Color.WHITE);
            shadow((TextView) title);
        }
        if (search instanceof ImageView) icon((ImageView) search, true, Color.WHITE);
        // The right-hand button slot is the last child of the header. Its icon
        // is rebound during playback. Keep the outline on the stable parent.
        if (search != null && actions.getParent() == header && actions.getVisibility() == View.VISIBLE
                && actions.getWidth() > 0 && actions.getWidth() < header.getWidth() / 4
                && actions.getHeight() > 0 && actions.getRight() >= header.getWidth() * .90f) {
            Saved state = CHANGES.get(header);
            if (state == null) state = save(header);
            if (state.lens == null) {
                state.lens = new SearchLens();
                header.getOverlay().add(state.lens);
            }
            state.lens.setBounds(actions.getLeft(), actions.getTop(), actions.getRight(), actions.getBottom());
        }
        FeedOverlayContrast.friends(header);
        View panel = header.getParent() instanceof View ? (View) header.getParent() : null;
        View pager = panel == null ? null : panel.findViewById(0x7f0a9a26);
        if (pager instanceof ViewGroup && pager.findViewById(0x7f0a19f8) != null) {
            FeedOverlayContrast.refresh((ViewGroup) pager);
        }
    }

    // On the A56 the sort menu is part of the window, outside ku8. It may have
    // two or four choices. No fixed title or language is required.
    static void sortMenu(View root) {
        View host = root.findViewById(0x7f0a1b9d);
        if (host == null || !host.isShown() || !(host.getParent() instanceof View)
                || ((View) host.getParent()).getId() != 0x7f0a6db9) return;
        View box = host.findViewById(0x7f0a10e0);
        if (box == null || !box.isShown() || box.getWidth() > root.getWidth() * .8f) return;
        View content = box.findViewById(0x7f0a1b1d);
        if (!(content instanceof ViewGroup)) return;
        ThemePanelContrast panel = new ThemePanelContrast(root.getContext());
        panel.tintBacking(box);
        panel.plane(content);
        panel.sortRows(content, 0);
    }

    private void sortRows(View view, int depth) {
        if (depth > 10 || view.getVisibility() != View.VISIBLE) return;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            if ("RadiusLayout".equals(view.getClass().getSimpleName())) plane(view);
            else tintBacking(view);
            for (int i = 0; i < Math.min(group.getChildCount(), 8); i++) sortRows(group.getChildAt(i), depth + 1);
        } else if (view instanceof TextView) ink((TextView) view, text);
        else if (view instanceof ImageView) icon((ImageView) view, true);
    }

    private void playlist(ViewGroup strip, int depth) {
        if (depth > 3) return;
        for (int i = 0; i < Math.min(8, strip.getChildCount()); i++) {
            View view = strip.getChildAt(i);
            if (view instanceof ViewGroup) playlist((ViewGroup) view, depth + 1);
            else if (view instanceof TextView && view.getId() == View.NO_ID) ink((TextView) view, text);
            else if (view instanceof ImageView && "TuxIconView".equals(view.getClass().getSimpleName())) {
                icon((ImageView) view, true);
            }
        }
    }

    private void conversation(View host) {
        View list = host.findViewById(0x7f0a69bc);
        View slot = host.findViewById(0x7f0a9471);
        if (list == null || slot == null) return;
        View input = slot.findViewById(0x7f0a3b65);
        if (input instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) input;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child instanceof EditText) editor((EditText) child);
            }
        }
        chatLabels(list, 0);
    }

    private void chatLabels(View view, int depth) {
        if (remaining-- <= 0 || depth > 15 || view.getVisibility() != View.VISIBLE || view instanceof EditText) return;
        if (view instanceof TextView) {
            TextView label = (TextView) view;
            switch (view.getId()) {
                case 0x7f0a501c: // time divider
                case 0x7f0a384e: // read state
                    ink(label, secondary);
                    break;
                case 0x7f0a501e: // system note
                    ink(label, text);
                    break;
                case 0x7f0a1b79: // author on top of a shared video
                    ink(label, Color.WHITE);
                    shadow(label);
                    break;
            }
            return;
        }
        if (!(view instanceof ViewGroup) || view instanceof WebView) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount() && remaining > 0; i++) chatLabels(group.getChildAt(i), depth + 1);
    }

    private void shadow(TextView label) {
        Saved state = CHANGES.get(label);
        if (state == null) state = save(label);
        float radius = 2.5f * label.getResources().getDisplayMetrics().density;
        if (state.radius == radius && label.getShadowRadius() == radius && label.getShadowColor() == Color.BLACK) return;
        state.oldRadius = label.getShadowRadius();
        state.dx = label.getShadowDx();
        state.dy = label.getShadowDy();
        state.oldShadow = label.getShadowColor();
        label.setShadowLayer(state.radius = radius, 0, 1, Color.BLACK);
    }

    private void community(View host) {
        View backing = host.findViewById(0x7f0a29ec);
        View list = host.findViewById(0x7f0a29c6);
        if (backing == null || !(list instanceof ViewGroup) || !onscreen(list)) return;
        ViewGroup grid = (ViewGroup) list;
        plane(backing);
        plane(grid);
        for (int i = 0; i < Math.min(24, grid.getChildCount()); i++) {
            View card = grid.getChildAt(i);
            if (card.getId() != 0x7f0a61df || card.getVisibility() != View.VISIBLE) continue;
            View footer = card.findViewById(0x7f0a29df);
            if (footer == null) continue;
            // Fill the neutral card backing exposed by rounded previews. Never tint
            // an image drawable, which may be bound as the card background itself.
            if (card.getBackground() instanceof ColorDrawable
                    || card.getBackground() instanceof GradientDrawable) fill(card, true);
            plane(footer);
            cardInk(footer, 0x7f0a93f8, text);
            cardInk(footer, 0x7f0a93fb, secondary);
            cardInk(footer, 0x7f0a93f9, secondary);
        }
    }

    private void cardInk(View footer, int id, int color) {
        View label = footer.findViewById(id);
        if (label instanceof TextView) ink((TextView) label, color);
    }

    // The history and autocomplete adapters are siblings of the LIVE renderer.
    // Bind only their native rows. Spans on 08dT carry the highlighted query.
    private void searchRows(View body, int id) {
        View found = body.findViewById(id);
        if (!(found instanceof ViewGroup) || !onscreen(found)) return;
        ViewGroup list = (ViewGroup) found;
        plane(list);
        for (int i = 0; i < list.getChildCount(); i++) {
            View item = list.getChildAt(i);
            if (id == 0x7f0a358b) {
                View row = item.findViewById(0x7f0a70da);
                if (row == null) continue;
                tintBacking(item);
                tintBacking(row);
                caption(row, 0x7f0a93f2, text);
                symbol(row, 0x7f0a70a9, secondary);
                symbol(row, 0x7f0a3e90, secondary);
            } else if (item.getId() == 0x7f0a7ea1) {
                tintBacking(item);
                caption(item, 0x7f0a93f4, text);
                View lens = item.findViewById(0x7f0a7ae1);
                if (lens instanceof ImageView) {
                    tintBacking(lens);
                    glyph((ImageView) lens, text);
                }
                symbol(item, 0x7f0a27e3, secondary);
            } else if (item.getId() == 0x7f0a6de3) {
                tintBacking(item);
                caption(item, 0x7f0a91ca, secondary);
            }
        }
    }

    // The Top page nests a short user list among video cards. The Users page
    // uses the same rows directly in its recycler. Never recolor their photos,
    // relation buttons, thumbnail masks, or the inactive pages retained by the pager.
    private void searchResults(View body) {
        View results = body.findViewById(0x7f0a43c9);
        if (!onscreen(results)) return;
        View tabs = results.findViewById(0x7f0a5358);
        View pages = results.findViewById(0x7f0a9b13);
        if (!(tabs instanceof ViewGroup) || !(pages instanceof ViewGroup)) return;
        // The first result page can already be visible while no tab reports
        // selection. Only use the Top fallback with its own visible user block.
        View first = null;
        if (onscreen(pages.findViewById(0x7f0a70eb)) && pages.getScrollX() == 0
                && tabs.getScrollX() == 0 && !hasSelection(tabs, 0)) {
            first = tabs;
            for (int i = 0; i < 4 && first instanceof ViewGroup; i++) {
                first = ((ViewGroup) first).getChildAt(0);
            }
        }
        searchTabs((ViewGroup) tabs, 0, false, first);
        ViewGroup pager = (ViewGroup) pages;
        for (int i = 0; i < pager.getChildCount(); i++) {
            View page = pager.getChildAt(i);
            if (page.getId() != 0x7f0a7098 || !onscreen(page)) continue;
            View list = page.findViewById(0x7f0a45e9);
            if (!(list instanceof ViewGroup)) continue;
            ViewGroup items = (ViewGroup) list;
            for (int j = 0; j < items.getChildCount(); j++) {
                View item = items.getChildAt(j);
                if (item.getId() == 0x7f0a70eb) {
                    caption(item, 0x7f0a70ea, text);
                    caption(item, 0x7f0a70ed, secondary);
                    symbol(item, 0x7f0a40d0, secondary);
                    View nested = item.findViewById(0x7f0a70e8);
                    if (nested instanceof ViewGroup) userMatches((ViewGroup) nested, 0);
                } else if (item.getId() == 0x7f0a7177) { // xlq: video hit, with or without a description
                    View footer = item.findViewById(0x7f0a1fec);
                    View meta = footer == null ? null : footer.findViewById(0x7f0a0863);
                    if (meta != null && meta.findViewById(0x7f0a0864) instanceof TextView)
                        caption(meta, 0x7f0a9232, secondary); // publish time under the author name
                } else if (item.getId() == View.NO_ID && item instanceof ViewGroup
                        && item.findViewById(0x7f0a7033) != null) {
                    if (!ownsPlane(list)) plane(list);
                    userMatches((ViewGroup) item, 0);
                }
            }
        }
    }

    private static boolean hasSelection(View node, int depth) {
        if (node.isActivated() || node.isSelected()) return true;
        if (!(node instanceof ViewGroup) || depth >= 4) return false;
        ViewGroup group = (ViewGroup) node;
        for (int i = 0; i < group.getChildCount(); i++)
            if (hasSelection(group.getChildAt(i), depth + 1)) return true;
        return false;
    }

    private void searchTabs(ViewGroup tabs, int depth, boolean active, View first) {
        if (depth > 3) return;
        for (int i = 0; i < tabs.getChildCount(); i++) {
            View child = tabs.getChildAt(i);
            boolean selected = child == first || active || child.isSelected() || child.isActivated();
            if (child instanceof TextView && child.getId() == View.NO_ID) {
                ink((TextView) child, selected ? text : secondary);
                tabMarker(tabs.getChildCount() == 1 && "03IB".equals(tabs.getClass().getSimpleName())
                        ? tabs : child, selected);
            } else if (child instanceof ViewGroup) {
                searchTabs((ViewGroup) child, depth + 1, selected, first);
            }
        }
    }

    // rzb draws its own black underline. Anchor the replacement to the actual
    // slot so it follows horizontal scrolling, selection changes and RTL.
    private void tabMarker(View label, boolean selected) {
        Saved state = CHANGES.get(label);
        if (!selected || !label.isShown() || label.getWidth() == 0 || label.getHeight() == 0) {
            if (state != null) state.removeMarker(label);
            return;
        }
        if (state == null) state = save(label);
        if (state.marker == null) {
            state.marker = new ColorDrawable(text);
            label.getOverlay().add(state.marker);
        } else if (state.marker.getColor() != text) state.marker.setColor(text);
        int height = Math.max(1, Math.round(2 * label.getResources().getDisplayMetrics().density));
        state.marker.setBounds(0, Math.max(0, label.getHeight() - height), label.getWidth(), label.getHeight());
    }

    private void userMatches(ViewGroup group, int depth) {
        if (depth > 4) return;
        if (group.getId() == 0x7f0a7033) {
            View labels = group.findViewById(0x7f0a4321);
            if (labels == null) return;
            tintBacking(group);
            caption(labels, 0x7f0a939a, text);
            caption(labels, 0x7f0a8cdf, secondary);
            caption(labels, 0x7f0a8e13, secondary);
            return;
        }
        tintBacking(group);
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup) userMatches((ViewGroup) child, depth + 1);
        }
    }

    private void suggestions(View host) {
        View header = host.findViewById(0x7f0a8824);
        View list = host.findViewById(0x7f0a2f54);
        if (header == null || list == null || header.getParent() != list.getParent()) return;
        View search = header.findViewById(0x7f0a294b);
        if (search instanceof EditText) editor((EditText) search);
        symbol(header, 0x7f0a0f84, secondary); // f_z clears only the typed query
        // The small gap before the suggestion heading belongs to lxw, not to
        // either recycler. It stays white even after me3 and lxs have rebound.
        View suggestions = list.findViewById(0x7f0a330f);
        if (onscreen(suggestions) && suggestions.findViewById(0x7f0a330b) != null
                && suggestions.findViewById(0x7f0a3313) != null) plane(suggestions);
        // Edge-to-edge: qgi is inset at both ends, its l95 parent paints the gaps.
        if (host.getParent() instanceof View) {
            View surround = (View) host.getParent();
            if (surround.getId() == 0x7f0a2f56 && host.getHeight() < surround.getHeight()) plane(surround);
        }
        systemBars(host.getRootView());
        searchRows(list, 0x7f0a358b); // me3, recent searches
        searchRows(list, 0x7f0a69c6); // w6i, typeahead
        searchResults(list);
        View live = list.findViewById(0x7f0a6d95);
        if (!(live instanceof ViewGroup) || !onscreen(live) || !ThemeEngine.isDarkUi(host.getContext())) return;
        ViewGroup items = (ViewGroup) live;
        for (int i = 0; i < items.getChildCount(); i++) {
            View renderer = items.getChildAt(i);
            if ("0BRF".equals(renderer.getClass().getSimpleName()) && Build.VERSION.SDK_INT >= 33) {
                LiveInk.apply(renderer, text);
            }
        }
    }

    // Lynx draws the LIVE title and row labels directly. Keep the avatar column, saturated
    // pixels and transparent pixels intact. The shader never samples the screen or video.
    private static final class LiveInk {
        static void apply(View view, int color) {
            if (!view.isHardwareAccelerated() || view.getWidth() == 0) return;
            Saved state = CHANGES.get(view);
            if (state == null) state = save(view);
            if (state.liveWidth == view.getWidth() && state.liveColor == color) return;
            android.graphics.RuntimeShader shader = new android.graphics.RuntimeShader(
                    "uniform shader src; uniform float width; uniform float dp; uniform float3 ink;" +
                    "half4 main(float2 p) { half4 c = src.eval(p);" +
                    "if(c.a < 0.13 || (p.x < width*0.21 && p.y > width*0.11 && p.y < width*1.16)) return c;" +
                    // First two promoted rows have a horizontal gradient. Compare with
                    // the blank padding in the same column so edges do not become ink.
                    "float y = p.y/dp - 44.0;" +
                    "bool gradient = y >= 0.0 && y < 80.0;" +
                    "if(gradient && abs(mod(y,40.0)-18.0)>10.0) return c;" +
                    "float2 refPos = gradient ? float2(p.x,(48.0+40.0*floor(y/40.0))*dp)" +
                    ":float2(width-2.0,p.y);" +
                    "half4 edge = src.eval(refPos);" +
                    "float delta = length(c.rgb-edge.rgb)+abs(c.a-edge.a);" +
                    "float3 rgb = c.rgb / c.a; float hi = max(max(rgb.r,rgb.g),rgb.b);" +
                    "float lo = min(min(rgb.r,rgb.g),rgb.b);" +
                    "float mask = smoothstep(0.008,0.055,delta)*(1.0-smoothstep(0.20,0.50,hi))" +
                    "*(1.0-smoothstep(0.05,0.18,hi-lo));" +
                    "return half4(mix(rgb,ink,mask)*c.a,c.a); }");
            shader.setFloatUniform("width", (float) view.getWidth());
            shader.setFloatUniform("dp", view.getResources().getDisplayMetrics().density);
            shader.setFloatUniform("ink", Color.red(color)/255f, Color.green(color)/255f, Color.blue(color)/255f);
            view.setRenderEffect(android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "src"));
            state.liveWidth = view.getWidth();
            state.liveColor = color;
        }
        static void button(View view, int surface, int text) {
            palette(view, surface, text, false);
        }

        static void palette(View view, int surface, int text, boolean heading) {
            Saved state = CHANGES.get(view);
            if (state == null) state = save(view);
            if (state.paletteEffect && state.layerBg == surface && state.layerFg == text
                    && state.headingEffect == heading) return;
            // ybb is the complete, flat post-save title strip. Sample its empty
            // margin on the same scanline so both light and dark native glyphs
            // resolve to the requested ink, even after TUX repaints the text.
            android.graphics.RuntimeShader shader = new android.graphics.RuntimeShader(heading ?
                    "uniform shader src; uniform float3 bg; uniform float3 fg;" +
                    "float luma(half4 c){ return dot(c.rgb, float3(0.299,0.587,0.114))/max(0.001,c.a); }" +
                    "half4 main(float2 p){ half4 c=src.eval(p); if(c.a < 0.02) return c;" +
                    "half4 edge=src.eval(float2(2.0,p.y)); if(edge.a < 0.02) return half4(fg*c.a,c.a);" +
                    "float ref=luma(edge); float d=luma(c)-ref;" +
                    "float span=d<0.0 ? ref-0.02 : 0.96-ref;" +
                    "float mask=clamp(abs(d)/max(0.025,span),0.0,1.0);" +
                    "return half4(mix(bg,fg,mask)*c.a,c.a); }" :
                    "uniform shader src; uniform float3 bg; uniform float3 fg;" +
                    "half4 main(float2 p){ half4 c=src.eval(p); if(c.a < 0.02) return c;" +
                    "float3 rgb=c.rgb/c.a; float v = min(min(rgb.r,rgb.g),rgb.b);" +
                    "return half4(mix(bg,fg,smoothstep(0.45,0.70,v))*c.a,c.a); }");
            shader.setFloatUniform("bg", Color.red(surface)/255f, Color.green(surface)/255f, Color.blue(surface)/255f);
            shader.setFloatUniform("fg", Color.red(text)/255f, Color.green(text)/255f, Color.blue(text)/255f);
            view.setRenderEffect(android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "src"));
            state.layerBg = surface;
            state.layerFg = text;
            state.paletteEffect = true;
            state.headingEffect = heading;
        }
        static void clear(View view) { view.setRenderEffect(null); }
    }

    private void editor(TextView field) {
        ink(field, text);
        ColorStateList hint = field.getHintTextColors();
        Saved state = CHANGES.get(field);
        if (hint == null || (state != null && state.hint == hint && hint.getDefaultColor() == secondary)) return;
        if (state == null) state = save(field);
        if (hint != state.hint) state.nativeHint = hint;
        field.setHintTextColor(state.hint = ColorStateList.valueOf(secondary));
    }

    // PopupWindow can be non-focusable, or use an application context even when
    // displayed by the activity. Only opt in to known control groups.
    static void popup(View owner) {
        if (Build.VERSION.SDK_INT < 29 || !owner.isAttachedToWindow()
                || "default".equals(ThemeStateStore.currentPreset(owner.getContext()))) return;
        try {
            for (View window : android.view.inspector.WindowInspector.getGlobalWindowViews()) {
                if (window == owner || !owner.getContext().getPackageName()
                        .equals(window.getContext().getPackageName())) continue;
                ThemeRealtimeUiGuard.watchDialog(owner, window);
                if (!window.isShown() || !window.isAttachedToWindow()) continue;
                if (!nativeSheet(window)) searchSheet(owner, window);
            }
        } catch (RuntimeException | LinkageError ignored) { }
    }

    // The small search sheet uses a self-painted two-row list with no TextViews.
    // Require both the search host and its compact sheet, never transform other dialogs.
    static boolean searchSheet(View owner, View window) {
        View header = owner.findViewById(0x7f0a8824);
        if (header == null || !header.isShown() || header.findViewById(0x7f0a294b) == null
                || !header.getGlobalVisibleRect(new android.graphics.Rect())) return false;
        View sheet = window.findViewById(0x7f0a61b6);
        if (sheet == null || !sheet.isShown() || sheet.getHeight() < window.getHeight() * .12f
                || sheet.getHeight() > window.getHeight() * .26f || sheet.getWidth() < window.getWidth() * .9f
                || !ThemeEngine.isDarkUi(owner.getContext())) return false;
        View body = sheet.findViewById(0x7f0a61ba);
        if (body == null || body.findViewById(0x7f0a27fe) == null || !sheet.isHardwareAccelerated()) return false;
        ThemePanelContrast panel = new ThemePanelContrast(owner.getContext());
        Saved state = CHANGES.get(sheet);
        if (state == null) state = save(sheet);
        if (!state.layer && sheet.getLayerType() != View.LAYER_TYPE_NONE) return false;
        if (!state.layer || state.layerBg != panel.surface || state.layerFg != panel.text) {
            sheet.setLayerType(View.LAYER_TYPE_HARDWARE, SparkPanel.palette(panel.surface, panel.text));
            state.layer = true;
            state.layerBg = panel.surface;
            state.layerFg = panel.text;
        }
        View bar = window.findViewById(android.R.id.navigationBarBackground);
        if (bar != null) panel.plane(bar);
        if (Build.VERSION.SDK_INT >= 30 && window.getWindowInsetsController() != null) {
            window.getWindowInsetsController().setSystemBarsAppearance(0,
                    android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        }
        return true;
    }

    private static void shareControls(View window) {
        View heading = part(window, "wup");
        if (!(heading instanceof ViewGroup) || !heading.isShown()) return;
        View search = directChild(heading, "oig");
        View close = directChild(heading, "o1b");
        if (!(directChild(heading, "tv_title") instanceof TextView)
                || !(search instanceof ImageView) || !(close instanceof ImageView)
                || "default".equals(ThemeStateStore.currentPreset(window.getContext()))) return;
        ThemePanelContrast panel = new ThemePanelContrast(window.getContext());
        panel.shareGlyph((ImageView) search);
        panel.shareGlyph((ImageView) close);
        observeSheet(window);
    }

    // These two TUX buttons redraw their own vector after applying ImageView
    // tint. Composite their alpha masks individually, including ripple-backed
    // buttons. Never put a layer on the header, recipient strip or app icons.
    private void shareGlyph(ImageView button) {
        icon(button, true, text);
        Drawable background = button.getBackground();
        if (background != null && !(background instanceof RippleDrawable)
                && background.getOpacity() == android.graphics.PixelFormat.OPAQUE) return;
        glyphLayer(button, text);
    }

    private static View named(View root, String entry) {
        int id = root.getResources().getIdentifier(entry, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    // Both the account picker and the dialog after saving a video use this
    // shell. Identify the content before changing any part of the window.
    private static boolean nativeSheet(View window) {
        if (repostSheet(window, named(window, "wga"))) return true;
        // The share header and the carousel may coexist. Bind it even on paths
        // that return early, and recheck when the adapter replaces a button.
        shareControls(window);
        View actions = named(window, "q9v");
        if (actions != null && actions.isShown() && above(actions, "yau") != null) {
            View list = named(actions, "cmc");
            if (FeedActionSheet.apply(window, actions, list, named(actions, "ehv"))) {
                // The vertical list can draw before its first cm6 row is bound.
                // Keep transparent gaps and the Friends carousel untouched.
                if (list != null && list.isShown() && above(list, "kzv") != null
                        && !"default".equals(ThemeStateStore.currentPreset(window.getContext()))) {
                    ThemePanelContrast panel = new ThemePanelContrast(window.getContext());
                    panel.fill(actions, true);
                    panel.fill(list, true);
                }
                return true;
            }
        }
        // A window can contain several TuxNavBars, including hidden ones. Start
        // at the actual app carousel and resolve its own enclosing sheet.
        View carousel = window.findViewById(0x7f0a14fa);
        if (carousel instanceof ViewGroup && carousel.isShown()
                && downloadShare(window, (ViewGroup) carousel)) return true;
        // The post-save dialog can initially contain just the toolbar. On
        // this path use only the fixed system title in its dedicated slot.
        View title = window.findViewById(0x7f0a5257);
        if (title instanceof TextView && !(title instanceof EditText) && title.isShown()) {
            View bar = above(title, "ybb");
            if (bar instanceof ViewGroup && bar.findViewById(ThemeNavigation.CONTENT) != null
                    && ("Teilen bei".contentEquals(((TextView) title).getText())
                    || "Share to".contentEquals(((TextView) title).getText()))) {
                if ("default".equals(ThemeStateStore.currentPreset(window.getContext()))) return true;
                ThemePanelContrast panel = new ThemePanelContrast(window.getContext());
                panel.sheetBacking(window, bar);
                panel.downloadHeading((ViewGroup) bar, (TextView) title);
                run(window, Area.SHARE);
                panel.systemBars(window);
                observeSheet(window);
                return true;
            }
        }
        View header = window.findViewById(ThemeNavigation.CONTENT);
        if (header == null) return false;
        View sheet = header;
        for (int i = 0; i < 5 && !"yau".equals(name(sheet)); i++) {
            if (!(sheet.getParent() instanceof View)) return false;
            sheet = (View) sheet.getParent();
        }
        if (!(sheet instanceof ViewGroup) || !"yau".equals(name(sheet))) return false;
        View body = named(sheet, "yax");
        View row = body == null ? null : named(body, "ntz");
        if (row == null || named(row, "e33") == null || !(named(row, "pcf") instanceof TextView)
                || !(row.getParent() instanceof ViewGroup)) return false;
        ThemePanelContrast panel = new ThemePanelContrast(window.getContext());
        // ybb contains just the native title and close button. Both can paint
        // black again after their setters run. Transform that black-on-white
        // layer in one pass, before applying the sheet tint to its ancestors.
        View bar = named(sheet, "ybb");
        boolean nativeBar = bar != null && bar.getParent() == sheet
                && bar.findViewById(ThemeNavigation.CONTENT) == header
                && named(header, "rsd") instanceof TextView && named(header, "rsp") != null
                && Build.VERSION.SDK_INT >= 33 && bar.isHardwareAccelerated();
        if (nativeBar) {
            try {
                LiveInk.button(bar, panel.text, panel.surface | Color.BLACK);
            } catch (RuntimeException | LinkageError unavailable) {
                nativeBar = false;
            }
        }
        if (!nativeBar) panel.sheetHeader(header);
        panel.sheetBacking(window, nativeBar ? sheet : header);
        ViewGroup list = (ViewGroup) row.getParent();
        panel.plane(body);
        panel.plane(list);
        int caption = named(row, "pcf").getId();
        for (int i = 0; i < list.getChildCount(); i++) {
            View item = list.getChildAt(i);
            if (item.getId() != row.getId()) continue;
            panel.tintBacking(item);
            panel.caption(item, caption, panel.text);
            // The add-account vector shares its slot with the other rows' photos.
            View image = named(item, "e33");
            if (image instanceof ImageView
                    && ((ImageView) image).getDrawable() instanceof android.graphics.drawable.VectorDrawable)
                panel.icon((ImageView) image, true);
        }
        panel.systemBars(window);
        panel.sheetInset(window, sheet);
        return true;
    }

    private static void observeSheet(View window) {
        Saved state = CHANGES.get(window);
        if (state == null) state = save(window);
        if (state.observedSheet) return;
        state.observedSheet = true;
        CommentSurface.watch(window);
    }

    static ThemePanelContrast feedSheet(View window) {
        if ("default".equals(ThemeStateStore.currentPreset(window.getContext()))) return null;
        observeSheet(window);
        return new ThemePanelContrast(window.getContext());
    }

    // The repost list lives in its own TUX window, not in the comments recycler.
    // Use the header and list together, independent of locale or account names.
    static boolean repostSheet(View window, View body) {
        if (!(body instanceof ViewGroup) || !"wga".equals(name(body)) || !body.isShown()
                || above(body, "yau") == null) return false;
        View header = directChild(body, "wgb");
        View list = directChild(body, "wg5");
        if (!(header instanceof ViewGroup) || !(list instanceof ViewGroup)) return false;
        ThemePanelContrast panel = feedSheet(window);
        if (panel == null) return true;
        Saved state = CHANGES.get(window);
        if (state.reposts == null || state.reposts.get() != body) {
            state.reposts = new java.lang.ref.WeakReference<>(body);
        }
        panel.tintBacking(body, panel.surface | Color.BLACK);
        panel.tintBacking(header, panel.surface | Color.BLACK);
        panel.repostParts(header, 0);
        panel.plane(list);
        ViewGroup rows = (ViewGroup) list;
        for (int i = 0; i < rows.getChildCount(); i++) {
            View row = rows.getChildAt(i);
            if (row.getVisibility() != View.VISIBLE || !(row instanceof ViewGroup)) continue;
            panel.plane(row);
            panel.repostParts(row, 0);
        }
        View footer = directChild(body, "ey5");
        if (footer instanceof ViewGroup) {
            panel.plane(footer);
            panel.repostParts(footer, 0);
        }
        return true;
    }

    static void repostLayout(View window) {
        Saved state = CHANGES.get(window);
        if (state == null || state.reposts == null) return;
        View body = state.reposts.get();
        if (body == null || body.getRootView() != window || !repostSheet(window, body)) {
            state.reposts = null;
        }
    }

    private void repostParts(View view, int depth) {
        if (depth > 7 || view.getVisibility() != View.VISIBLE || view instanceof EditText) return;
        String id = name(view);
        // Avatar stacks, reactions, and the colored action keep their native states.
        if ("web".equals(id) || "wg6".equals(id) || "j1p".equals(id) || "j1v".equals(id)) return;
        if (view instanceof TextView) {
            if ("title".equals(id) || "username".equals(id) || "wci".equals(id)) {
                ink((TextView) view, text);
            } else if ("zx0".equals(id) || "timestamp".equals(id) || "wg7".equals(id)
                    || "j1s".equals(id)) {
                ink((TextView) view, secondary);
            }
        } else if (view instanceof ImageView) {
            if ("gnx".equals(id)) shareGlyph((ImageView) view);
            else if ("undigg_view".equals(id)) glyph((ImageView) view, secondary);
        } else if (view instanceof ViewGroup) {
            if (depth > 0 && !"wfm".equals(id)) fill(view, true);
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) repostParts(group.getChildAt(i), depth + 1);
        }
    }

    static View above(View view, String id) {
        for (int i = 0; i < 10 && view != null && view.getParent() instanceof View; i++) {
            view = (View) view.getParent();
            if (id.equals(name(view))) return view;
        }
        return null;
    }

    static View part(View group, String name) {
        if (group == null) return null;
        View direct = directChild(group, name);
        return direct != null ? direct : named(group, name);
    }

    private static boolean downloadShare(View window, ViewGroup carousel) {
        View apps = above(carousel, "y66");
        View content = above(apps, "iud");
        View sheet = above(content, "yau");
        View bar = part(sheet, "ybb");
        if (!(bar instanceof ViewGroup) || !bar.isShown()) return false;
        TextView heading = visibleTitle(bar, 0);
        View recipients = part(content, "hd5");
        View title = part(content, "xv6");
        View gap = part(content, "ipe");
        if (heading == null || (!(recipients instanceof ViewGroup)
                && !(title instanceof TextView && gap != null))) return false;
        if ("default".equals(ThemeStateStore.currentPreset(window.getContext()))) return true;
        observeSheet(window);
        ThemePanelContrast panel = new ThemePanelContrast(window.getContext());
        panel.sheetBacking(window, bar);
        panel.downloadHeading((ViewGroup) bar, heading);
        panel.backTo(content, sheet);
        panel.plane(apps);
        panel.plane(carousel);
        for (int i = 0; i < carousel.getChildCount(); i++) {
            panel.caption(carousel.getChildAt(i), 0x7f0a7470, panel.text); // y6a, leave y69 intact
        }
        if (gap != null) panel.plane(gap);
        if (title instanceof TextView) {
            panel.plane(title);
            panel.ink((TextView) title, panel.text);
        }
        if (recipients instanceof ViewGroup) panel.recipientRows((ViewGroup) recipients, false);
        panel.systemBars(window);
        panel.sheetInset(window, sheet);
        return true;
    }

    // A cached toolbar can have the same title id as the currently visible
    // one. Stay inside the confirmed ybb subtree and skip inactive branches.
    private static TextView visibleTitle(View node, int depth) {
        if (depth > 8 || node.getVisibility() != View.VISIBLE || node.getAlpha() == 0f) return null;
        if (node.getId() == 0x7f0a5257 && node instanceof TextView && !(node instanceof EditText))
            return (TextView) node;
        if (node instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) node;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView title = visibleTitle(group.getChildAt(i), depth + 1);
                if (title != null) return title;
            }
        }
        return null;
    }

    private void downloadHeading(ViewGroup bar, TextView label) {
        if (label instanceof EditText) return;
        for (View part = label; part != bar && part.getParent() instanceof View; part = (View) part.getParent()) {
            if (part == label || part.getBackground() != null) plane(part, Color.TRANSPARENT);
        }
        ink(label, text);
        // Keep a readable native fallback if the renderer cannot run AGSL.
        // This strip is below the rounded handle and outside both item lists.
        plane(bar);
        if (Build.VERSION.SDK_INT >= 33 && bar.isHardwareAccelerated()) {
            try {
                LiveInk.palette(bar, surface | Color.BLACK, text, true);
                return;
            } catch (RuntimeException | LinkageError unavailable) { }
        }
        sheetGlyphs(bar.findViewById(0x7f0a5259));
    }

    void feedAction(View row, TextView label, ImageView icon) {
        // cm6 can have its own rounded shape or be transparent above an item decoration.
        // The k9q accessory owns speed selection and auto-scroll, never tint its subtree.
        int base = surface | Color.BLACK;
        if (row.getBackground() == null || ownsPlane(row)) plane(row, base);
        else tintBacking(row, base);
        ink(label, text);
        if (icon != null) glyph(icon, text);
    }

    void feedRecipients(ViewGroup list, TextView heading) {
        ink(heading, text);
        recipientRows(list, true);
    }

    private void recipientRows(ViewGroup list, boolean friends) {
        plane(list);
        int base = surface | Color.BLACK;
        int divider = ThemeEngine.dividerColor(list.getContext());
        for (int i = 0; i < list.getChildCount(); i++) {
            View row = list.getChildAt(i);
            if (friends && row instanceof ViewGroup && "nsk".equals(name(row))) {
                View label = part(row, "upvote_entrance_tv");
                if (label instanceof TextView && !(label instanceof EditText)) {
                    tintBacking(row, base);
                    ink((TextView) label, text);
                    // Only the small trailing chevron. The yellow repost image is in a separate leading slot.
                    ViewGroup entry = (ViewGroup) row;
                    int last = entry.getChildCount() - 1;
                    if (last > 0 && entry.getChildAt(last - 1) == label) {
                        View arrow = entry.getChildAt(last);
                        float limit = 24 * row.getResources().getDisplayMetrics().density;
                        if (arrow instanceof ImageView && name(arrow).isEmpty()
                                && arrow.getVisibility() == View.VISIBLE && arrow.getLeft() >= label.getRight()
                                && arrow.getWidth() > 0 && arrow.getWidth() <= limit
                                && arrow.getHeight() > 0 && arrow.getHeight() <= limit) {
                            glyph((ImageView) arrow, text);
                        }
                    }
                }
                continue;
            }
            if (!"nsj".equals(name(row))) continue;
            tintBacking(row, base);
            caption(row, 0x7f0a5240, text); // rrr
            View line = directChild(row, "n25");
            if (line != null) tintBacking(line, divider);
            // Friends has its own colored confirmation buttons on top of fgb.
            if (!friends) actionLabel(row.findViewById(0x7f0a106f), base, divider);
        }
    }

    private void actionLabel(View button, int base, int neutralTint) {
        if (!(button instanceof TextView) || button instanceof EditText) return;
        tintBacking(button, neutralTint);
        ColorStateList tint = button.getBackgroundTintList();
        int fill = tint == null || button.getBackground() == null ? base : ThemeEngine.compositeOver(
                tint.getColorForState(button.getDrawableState(), tint.getDefaultColor()), base);
        ink((TextView) button, ThemeEngine.ensureContrast(text, fill, 4.5));
    }

    // Retain rounded corners and leave the dimmed area above if1 transparent.
    private void sheetBacking(View window, View part) {
        while (part != null && part != window && !"hkb".equals(name(part))) {
            tintBacking(part, surface | Color.BLACK);
            if ("if1".equals(name(part)) || !(part.getParent() instanceof View)) break;
            part = (View) part.getParent();
        }
    }

    private void sheetHeader(View header) {
        caption(header, 0x7f0a5257, text);
        View close = header.findViewById(0x7f0a5263);
        sheetGlyphs(header.findViewById(0x7f0a5259));
        sheetGlyphs(close);
        if (close instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) close;
            for (int i = 0; i < group.getChildCount(); i++) {
                View control = group.getChildAt(i);
                if (control instanceof ImageView) glyph((ImageView) control, text);
            }
        }
    }

    // A popup can repaint TUX title and close glyphs after their text/tint
    // callbacks. Mask only the two transparent slots in the confirmed picker.
    private void sheetGlyphs(View slot) {
        if (slot == null || !slot.isHardwareAccelerated() || slot.getBackground() != null) return;
        Saved s = CHANGES.get(slot);
        if (s != null && s.layer && s.layerFg == text && slot.getLayerType() == View.LAYER_TYPE_HARDWARE) return;
        if (slot.getLayerType() != View.LAYER_TYPE_NONE && (s == null || !s.layer)) return;
        if (s == null) s = save(slot);
        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setColorFilter(new android.graphics.PorterDuffColorFilter(text, android.graphics.PorterDuff.Mode.SRC_IN));
        slot.setLayerType(View.LAYER_TYPE_HARDWARE, paint);
        s.layer = true;
        s.layerFg = text;
    }

    // Android 15+ edge-to-edge dialog windows can lack a navigationBarBackground.
    // Back only the inset directly below the sheet, never the scrim or the keyboard.
    private void sheetInset(View window, View sheet) {
        Saved state = CHANGES.get(window);
        android.graphics.Rect visible = new android.graphics.Rect();
        int bottom = sheet.getGlobalVisibleRect(visible) ? visible.bottom : 0;
        int height = window.getHeight();
        if (visible.width() < window.getWidth() * .95f || bottom >= height
                || height - bottom > height / 8) {
            if (state != null) state.removeInset(window);
            return;
        }
        if (state == null) state = save(window);
        if (state.inset == null) {
            state.inset = new ColorDrawable(surface | Color.BLACK);
            window.getOverlay().add(state.inset);
        }
        if (state.inset.getColor() != (surface | Color.BLACK)) state.inset.setColor(surface | Color.BLACK);
        state.inset.setBounds(0, bottom, window.getWidth(), height);
    }

    // A heading and the actual menu can arrive in separate layouts less than 240 ms
    // apart. Only the dialog guard's bounded opening passes bypass the normal debounce.
    static void dialogLayout(View owner, View window) {
        NEXT.remove(window);
        if (!nativeSheet(window) && !searchSheet(owner, window)) fixedHeading(window);
    }

    static void recognizeDialog(View window) {
        if (!nativeSheet(window)) fixedHeading(window);
    }

    private static void fixedHeading(View window) {
        // Only fixed TikTok headings, no matching on recipient names or text in input fields.
        java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>();
        queue.add(window);
        for (int i = 0; !queue.isEmpty() && i < 100; i++) {
            View view = queue.removeFirst();
            if (view.getVisibility() != View.VISIBLE || view instanceof WebView
                    || view instanceof EditText) continue;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                // A separate comments window has no fixed heading. Only style its sheet.
                if (commentSheet(group)) {
                    CommentSurface.watch(group.getRootView());
                    return;
                }
                for (int j = 0; j < group.getChildCount() && queue.size() < 100; j++) {
                    queue.addLast(group.getChildAt(j));
                }
            } else if (view instanceof TextView) {
                CharSequence raw = ((TextView) view).getText();
                if (raw == null || raw.length() > 80) continue;
                String title = raw.toString().trim();
                if ("Senden an".equals(title) || "Send to".equals(title) || "Share to".equals(title)) {
                    run(window, Area.SHARE);
                    return;
                }
                if ("Mit Medien".equals(title) || "With media".equals(title)) {
                    ThemePanelContrast panel = new ThemePanelContrast(window.getContext());
                    for (View parent = view; parent != null && parent != window; ) {
                        if (parent.getWidth() > 0 && parent.getHeight() > view.getHeight() * 2
                                && parent.getHeight() < window.getRootView().getResources().getDisplayMetrics().heightPixels * .55f) {
                            panel.tintBacking(parent);
                        }
                        parent = parent.getParent() instanceof View ? (View) parent.getParent() : null;
                    }
                    run(window, Area.DIALOG);
                    return;
                }
                if ("Willkommen im MINT-Feed".equals(title) || "Welcome to the STEM feed".equals(title)
                        || "Dein Avatar, dein Style".equals(title)
                        || "Automatische Anpassung aktivieren".equals(title)
                        || "Abonnieren, um Updates per E-Mail zu erhalten?".equals(title)
                        || "Feedback".equals(title)) {
                    run(window, Area.DIALOG);
                    return;
                }
            }
        }
    }

    private static void run(View root, Area area) {
        if (root == null || !root.isShown()) return;
        try {
            long now = SystemClock.uptimeMillis();
            Long next = NEXT.get(root);
            if (next != null && now < next) return;
            NEXT.put(root, now + 240L);
            Context context = root.getContext();
            if ("default".equals(ThemeStateStore.currentPreset(context))) {
                restore(root);
                return;
            }
            new ThemePanelContrast(context).visit(root, area, 0);
        } catch (RuntimeException | LinkageError ignored) { }
    }

    static void restore(View root) {
        if (root == null || CHANGES.isEmpty()) return;
        View window = root.getRootView();
        Iterator<Map.Entry<View, Saved>> it = CHANGES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<View, Saved> item = it.next();
            View view = item.getKey();
            if (view == null || (view.isAttachedToWindow() && view.getRootView() != window)) continue;
            try { item.getValue().restore(view); } catch (RuntimeException | LinkageError ignored) { }
            it.remove();
        }
    }

    private final int surface, text, secondary;
    private int remaining = 2400;

    private ThemePanelContrast(Context context) {
        surface = ThemeEngine.surfaceColor(context);
        text = ThemeEngine.textColor(context);
        secondary = ThemeEngine.secondaryTextColor(context);
    }

    static String name(View view) {
        int id = view.getId();
        if ((id >>> 24) != 0x7f) return "";
        String cached = NAMES.get(id);
        if (cached != null) return cached;
        try {
            String value = view.getResources().getResourceEntryName(id);
            NAMES.put(id, value);
            return value;
        } catch (Resources.NotFoundException ignored) { return ""; }
    }

    private static boolean child(ViewGroup group, String id) {
        return directChild(group, id) != null;
    }

    private static View directChild(View parent, String id) {
        if (!(parent instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) parent;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (id.equals(name(child))) return child;
        }
        return null;
    }

    // Both the sheet and its nested list are ku8 -> qb_. Only the outer pair
    // directly owns h0g. Do not search through unrelated pages or read user text.
    private static boolean commentSheet(ViewGroup sheet) {
        if (sheet.getId() != 0x7f0a2d2e || !sheet.isShown() || sheet.getAlpha() == 0f) return false;
        for (int i = 0; i < sheet.getChildCount(); i++) {
            View child = sheet.getChildAt(i);
            if (child.getId() != 0x7f0a4a85 || !(child instanceof ViewGroup)
                    || child.getVisibility() != View.VISIBLE) continue;
            ViewGroup column = (ViewGroup) child;
            for (int j = 0; j < column.getChildCount(); j++) {
                if (column.getChildAt(j).getId() == 0x7f0a18b1) return true;
            }
        }
        return false;
    }

    // Require a visible feed header and two staggered columns with actual text below thumbnails.
    // Avoid three-column profile grids, linear chat lists and the vertical player.
    private static boolean communityGrid(ViewGroup grid) {
        int width = grid.getWidth();
        if (width <= 0 || grid.getChildCount() < 3 || grid.getHeight() < width
                || width < grid.getRootView().getWidth() * .9f || !grid.isShown()) return false;
        int left = 0, right = 0, cards = 0;
        for (int i = 0; i < Math.min(10, grid.getChildCount()); i++) {
            View item = grid.getChildAt(i);
            if (!(item instanceof ViewGroup) || item.getVisibility() != View.VISIBLE) continue;
            if (item.getWidth() < width * .44f || item.getWidth() > width * .51f
                    || item.getHeight() < width * .36f) continue;
            if (item.getLeft() < width / 8) left++;
            else if (Math.abs(item.getLeft() - width / 2) < width / 10) right++;
            if (cards < 2 && cardText((ViewGroup) item, 0)) cards++;
        }
        if (left == 0 || right == 0 || cards < 2) return false;
        View header = grid.getRootView().findViewById(0x7f0a8624);
        View tabs = header == null ? null : header.findViewById(0x7f0a6d86);
        return tabs != null && tabs.isShown();
    }

    private static boolean cardText(ViewGroup group, int depth) {
        if (depth > 5) return false;
        for (int i = 0; i < Math.min(group.getChildCount(), 10); i++) {
            View child = group.getChildAt(i);
            if (child instanceof TextView && child.getVisibility() == View.VISIBLE) return true;
            if (child instanceof ViewGroup && cardText((ViewGroup) child, depth + 1)) return true;
        }
        return false;
    }

    // Each g91 row in pfo holds a padded wrapper around g94. The rounded caps are
    // separate from the text background. Match these three levels, including ID-less
    // strips, without changing the icon, toggle, preview pictures or other cells.
    private void preferenceEnds(ViewGroup row) {
        if (row.getId() != 0x7f0a1495 || !(row.getParent() instanceof ViewGroup)
                || ((View) row.getParent()).getId() != 0x7f0a45d0 || row.getWidth() == 0) return;
        for (int i = 0; i < row.getChildCount(); i++) {
            View wrapper = row.getChildAt(i);
            if (!(wrapper instanceof ViewGroup)) continue;
            View cell = wrapper.findViewById(0x7f0a1498);
            if (cell == null || cell.getParent() != wrapper || cell.getHeight() == 0
                    || cell.getWidth() < row.getWidth() * .8f) continue;
            int extra = row.getHeight() - cell.getHeight();
            if (extra <= 0 || extra > 20 * row.getResources().getDisplayMetrics().density) continue;
            tintBacking(row);
            tintBacking(wrapper);
            tintStrips(row, cell.getWidth(), extra);
            tintStrips((ViewGroup) wrapper, cell.getWidth(), extra);
            return;
        }
    }

    private void tintStrips(ViewGroup parent, int width, int extra) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View strip = parent.getChildAt(i);
            if (strip.getId() != View.NO_ID || strip.getWidth() < width * .9f
                    || strip.getHeight() <= 0 || strip.getHeight() > extra
                    || strip instanceof TextView || strip instanceof ImageView
                    || strip.isClickable() || strip instanceof ViewGroup) continue;
            tintBacking(strip);
        }
    }

    private void tintBacking(View view) { tintBacking(view, surface); }

    private void tintBacking(View view, int color) {
        if (view.getBackground() == null) return;
        ColorStateList current = view.getBackgroundTintList();
        Saved state = CHANGES.get(view);
        boolean ours = state != null && state.fill != null && state.fill == current;
        if (ours && current.getDefaultColor() == color) return;
        if (current != null && !ours && !neutral(current.getDefaultColor())) return;
        if (state == null) state = save(view);
        if (state.plane != null && state.plane == view.getBackground()) return;
        if (!ours) state.nativeFill = current;
        view.setBackgroundTintList(state.fill = ColorStateList.valueOf(color));
    }

    private void visit(View view, Area area, int depth) {
        if (remaining-- <= 0 || depth > 64 || view.getVisibility() != View.VISIBLE || view.getAlpha() == 0f
                || view instanceof WebView || view instanceof Button) return;
        String id = name(view);
        String cls = view.getClass().getSimpleName();
        if (view instanceof EditText) {
            if (area == Area.SEARCH && id.equals("k4b")) editor((EditText) view);
            return;
        }
        // Some post-save dialogs are first recognized through the generic
        // share path. The anonymous TuxNavBar would otherwise stop traversal.
        if (area == Area.SHARE && view instanceof ViewGroup && id.equals("ybb")) {
            TextView title = visibleTitle(view, 0);
            if (title != null && view.findViewById(ThemeNavigation.CONTENT) != null
                    && ("Teilen bei".contentEquals(title.getText()) || "Share to".contentEquals(title.getText()))) {
                downloadHeading((ViewGroup) view, title);
                return;
            }
        }
        if (cls.equals("TuxNavBar")) {
            ThemeNativeTargets.header(view);
            return;
        }
        if (cls.equals("TuxButton") || cls.endsWith("Button") || cls.equals("FixedRatioFrameLayout")
                || cls.contains("Avatar") || cls.contains("ComposeView") || cls.startsWith("Interact")
                || cls.equals("VerticalViewPager") || cls.equals("FeedSwipeRefreshLayout")
                || id.equals("video_seek_bar") || id.equals("x8d") || id.equals("h9s") || id.equals("qn7")
                || id.startsWith("chat_") || id.startsWith("message_bubble")) return;

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            if (area == Area.PREFS && id.equals("g91")) preferenceEnds(group);
            // Both the native preferences list and profile drawer use the same TUX text cell.
            if (area == Area.SCAN && communityGrid(group)) {
                area = Area.GRID;
                plane(group);
            } else if (commentSheet(group)) {
                CommentSurface.watch(group.getRootView());
                return;
            } else if (id.equals("pfo") && (child(group, "g91") || child(group, "theme_cell_container"))) {
                area = Area.PREFS;
            } else if (cls.equals("03NF") && group.getParent() instanceof ViewGroup
                    && child((ViewGroup) group.getParent(), "video_language_cell")) {
                // This host also paints an unnamed wrapper between each row and its g94 cell.
                area = Area.CELL;
            } else if ((id.equals("g94") || cls.equals("ConstraintLayout"))
                    && child(group, "title_tv") && (child(group, "tux_textCell_accessory")
                    || (id.equals("g94") && child(group, "subtitle_tv")))) {
                area = Area.CELL;
            } else if (id.equals("v_i") && (area == Area.PROFILE
                    || (group.getParent() instanceof View && name((View) group.getParent()).equals("x7s")))) {
                area = Area.BIO;
            } else if (area == Area.PROFILE && id.equals("text_navigation")) {
                area = Area.BIO;
            } else if (id.equals("l6f") && child(group, "na8") && child(group, "n9d")) {
                area = Area.INBOX;
            } else if (id.equals("y1t") && cls.equals("MultiSelectConstraintLayout")) {
                area = Area.INBOX;
            } else if ((id.equals("co8") && child(group, "top_status") && child(group, "l93"))
                    || (id.equals("lxw") && child(group, "lxs") && child(group, "ly0"))) {
                area = Area.SEARCH;
            } else if (id.equals("share_panel") || id.equals("share_sheet") || cls.endsWith("SharePanel")) {
                area = Area.SHARE;
            }
        }

        // Flat and rounded end caps are separate Views, not children of the text cells.
        if ((id.equals("eqm") || id.equals("eqt")) && view.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) view.getParent();
            if (child(parent, "knc") || child(parent, "wiv")) fill(view, true);
        }
        if (area != Area.SCAN && area != Area.PROFILE) {
            // Exact neutral planes verified on the Galaxy. TUX can paint these white even
            // with no ColorDrawable, so an optional background tint alone is insufficient.
            if ((area == Area.INBOX && (id.equals("v_status_bar") || id.equals("ey0")
                    || id.equals("na8") || id.equals("na6")))
                    || (area == Area.SEARCH && id.equals("lxs"))
                    || (area == Area.CELL && id.equals("g94"))
                    || (area == Area.PREFS && (id.equals("text_container") || id.equals("theme_cell_container")))) {
                plane(view);
            }
            if (area == Area.DIALOG && view instanceof TextView && view.getParent() instanceof ViewGroup) {
                View parent = (View) view.getParent();
                if (parent.getWidth() > view.getRootView().getWidth() * .7f) plane(parent);
            }
            if (view instanceof TextView) {
                label((TextView) view, id, false);
            } else if (view instanceof ImageView && cls.equals("TuxIconView") && isControl(area, id)) {
                icon((ImageView) view, area == Area.SHARE);
            } else if (view instanceof ViewGroup) {
                fill(view, area == Area.CELL || area == Area.PREFS
                        || area == Area.DIALOG || area == Area.SHARE || (area == Area.SEARCH && id.equals("lxs")));
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            // Topmost panels first. Hidden pages can retain thousands of feed descendants.
            for (int i = group.getChildCount() - 1; i >= 0 && remaining > 0; i--) {
                visit(group.getChildAt(i), area, depth + 1);
            }
        }
    }

    private static boolean isControl(Area area, String id) {
        if (area == Area.SHARE || area == Area.DIALOG) return true;
        if (area == Area.SEARCH) return id.equals("ly2") || id.equals("lxo") || id.equals("e9l");
        if (area == Area.INBOX) return id.equals("hso") || id.equals("mua") || id.equals("ipx") || id.equals("nxc");
        return area == Area.CELL || area == Area.BIO || area == Area.SIDEBAR;
    }

    private static boolean neutral(int value) {
        int r = Color.red(value), g = Color.green(value), b = Color.blue(value);
        return Color.alpha(value) >= 45 && Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) <= 48;
    }

    private static int brightness(int value) {
        return (54 * Color.red(value) + 183 * Color.green(value) + 19 * Color.blue(value)) >> 8;
    }

    private boolean unreadable(int nativeColor) {
        return neutral(nativeColor) && Math.abs(brightness(nativeColor) - brightness(surface))
                * Color.alpha(nativeColor) < 105 * 255;
    }

    private void label(TextView view, String id, boolean force) {
        Saved saved = CHANGES.get(view);
        ColorStateList colors = view.getTextColors();
        boolean ours = saved != null && saved.label == colors;
        if (!force && !ours && !unreadable(view.getCurrentTextColor())) return;
        boolean detail = id.equals("subtitle_tv") || id.equals("osy") || id.equals("va8")
                || id.equals("ou_") || id.equals("pg1") || id.equals("na_") || id.equals("lxz")
                || id.equals("ly3") || id.equals("l6d") || id.equals("t0y");
        ink(view, detail ? secondary : text);
    }

    private void ink(TextView view, int wanted) {
        Saved saved = CHANGES.get(view);
        ColorStateList colors = view.getTextColors();
        boolean ours = saved != null && saved.label == colors;
        if (ours && colors.getDefaultColor() == wanted) return;
        if (saved == null) saved = save(view);
        if (!ours) saved.nativeLabel = colors;
        saved.label = new ColorStateList(new int[][] { {-android.R.attr.state_enabled}, {} },
                new int[] { secondary, wanted });
        view.setTextColor(saved.label);
    }

    // TuxIconView can repaint its vector after setImageTintList.
    private static final class SearchLens extends Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        @Override public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect b = getBounds();
            float size = Math.min(b.width(), b.height());
            float x = b.exactCenterX() - size * .034f;
            float y = b.exactCenterY() - size * .034f;
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            for (int pass = 0; pass < 2; pass++) {
                paint.setColor(pass == 0 ? 0xAA000000 : Color.WHITE);
                paint.setStrokeWidth(size * (pass == 0 ? .063f : .033f));
                canvas.drawCircle(x, y, size * .144f, paint);
                canvas.drawLine(x + size * .103f, y + size * .103f, x + size * .206f, y + size * .206f, paint);
            }
        }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    private void glyph(ImageView view, int color) {
        icon(view, true, color);
        if (view.getBackground() == null) glyphLayer(view, color);
    }

    private static void glyphLayer(ImageView view, int color) {
        if (!view.isHardwareAccelerated()) return;
        Saved state = CHANGES.get(view);
        if (state.layer && state.layerFg == color && view.getLayerType() == View.LAYER_TYPE_HARDWARE) return;
        if (view.getLayerType() != View.LAYER_TYPE_NONE
                && !(state.layer && view.getLayerType() == View.LAYER_TYPE_HARDWARE)) return;
        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setColorFilter(state.filter);
        view.setLayerType(View.LAYER_TYPE_HARDWARE, paint);
        state.layer = true;
        state.layerFg = color;
    }

    private void icon(ImageView view, boolean force) { icon(view, force, text); }

    private void icon(ImageView view, boolean force, int text) {
        ColorStateList tint = view.getImageTintList();
        Saved saved = CHANGES.get(view);
        boolean ours = saved != null && saved.icon != null && saved.icon == tint;
        if (!force && !ours && tint != null && !unreadable(tint.getDefaultColor())) return;
        if (saved == null) saved = save(view);
        if (saved.filter == null || saved.filterColor != text) {
            saved.filter = new android.graphics.PorterDuffColorFilter(text, android.graphics.PorterDuff.Mode.SRC_IN);
            saved.filterColor = text;
        }
        if (view.getColorFilter() != saved.filter) {
            if (view.getColorFilter() != saved.appliedFilter) saved.nativeFilter = view.getColorFilter();
            view.setColorFilter(saved.filter);
            saved.appliedFilter = view.getColorFilter();
        }
        if (ours && tint.getDefaultColor() == text) return;
        if (!ours) saved.nativeIcon = tint;
        view.setImageTintList(saved.icon = ColorStateList.valueOf(text));
    }

    private void plane(View view) {
        plane(view, surface | Color.BLACK);
    }

    private void plane(View view, int color) {
        Saved state = CHANGES.get(view);
        Drawable current = view.getBackground();
        if (state != null && state.plane != null && current == state.plane
                && state.plane.getColor() == color && view.getBackgroundTintList() == null) return;
        if (state == null) state = save(view);
        if (state.plane == null || state.plane != current) {
            state.nativePlane = current;
            if (state.fill == null || view.getBackgroundTintList() != state.fill) {
                state.nativeFill = view.getBackgroundTintList();
            }
            state.fill = null;
        }
        int left = view.getPaddingLeft(), top = view.getPaddingTop();
        int right = view.getPaddingRight(), bottom = view.getPaddingBottom();
        if (view.getBackgroundTintList() != null) view.setBackgroundTintList(null);
        view.setBackground(state.plane = new ColorDrawable(color));
        if (view.getPaddingLeft() != left || view.getPaddingRight() != right
                || view.getPaddingTop() != top || view.getPaddingBottom() != bottom) {
            view.setPadding(left, top, right, bottom);
        }
    }

    private void fill(View view, boolean shapes) {
        Drawable drawable = view.getBackground();
        if (drawable == null) return;
        ColorStateList tint = view.getBackgroundTintList();
        Saved saved = CHANGES.get(view);
        boolean ours = saved != null && saved.fill != null && saved.fill == tint;
        if (ours && tint.getDefaultColor() == surface) return;
        if (!ours) {
            if (shapes && drawable instanceof RippleDrawable && ((RippleDrawable) drawable).getNumberOfLayers() > 0)
                drawable = ((RippleDrawable) drawable).getDrawable(0);
            int current;
            if (tint != null) current = tint.getDefaultColor();
            else if (drawable instanceof ColorDrawable) current = ((ColorDrawable) drawable).getColor();
            else if (shapes && Build.VERSION.SDK_INT >= 24 && drawable instanceof GradientDrawable) {
                ColorStateList color = ((GradientDrawable) drawable).getColor();
                if (color == null) return;
                current = color.getDefaultColor();
            } else return;
            if (!neutral(current) || Color.alpha(current) < 210 || Math.abs(brightness(current) - brightness(surface)) < 110) return;
        }
        if (saved == null) saved = save(view);
        if (!ours) saved.nativeFill = tint;
        view.setBackgroundTintList(saved.fill = ColorStateList.valueOf(surface));
    }

    private static Saved save(View view) {
        Saved saved = new Saved();
        CHANGES.put(view, saved);
        return saved;
    }

    // Restore only the values that the panel still owns after a native rebind.
    private static final class Saved {
        ColorStateList nativeLabel, label, nativeIcon, icon, nativeFill, fill;
        android.graphics.ColorFilter filter, appliedFilter, nativeFilter;
        int filterColor, liveWidth, liveColor, oldShadow, layerBg, layerFg;
        float oldRadius, radius, dx, dy;
        boolean layer, paletteEffect, headingEffect, observedSheet;
        java.lang.ref.WeakReference<View> reposts;
        SearchLens lens;
        ColorStateList nativeHint, hint;
        ColorDrawable plane, inset, marker, detailBar;
        Drawable nativePlane;
        void removeMarker(View label) {
            if (marker != null) label.getOverlay().remove(marker);
            marker = null;
        }
        void removeInset(View window) {
            if (inset != null) window.getOverlay().remove(inset);
            inset = null;
        }
        void removeDetailBar(View root) {
            if (detailBar != null) root.getOverlay().remove(detailBar);
            detailBar = null;
        }
        void restore(View view) {
            removeDetailBar(view);
            removeInset(view);
            removeMarker(view);
            if (layer && view.getLayerType() == View.LAYER_TYPE_HARDWARE) view.setLayerType(View.LAYER_TYPE_NONE, null);
            if (lens != null) view.getOverlay().remove(lens);
            if ((paletteEffect || liveWidth > 0) && Build.VERSION.SDK_INT >= 33) LiveInk.clear(view);
            if (radius > 0 && view instanceof TextView) {
                TextView label = (TextView) view;
                if (label.getShadowRadius() == radius && label.getShadowColor() == Color.BLACK) {
                    label.setShadowLayer(oldRadius, dx, dy, oldShadow);
                }
            }
            if (plane != null && view.getBackground() == plane && view.getBackgroundTintList() == null) {
                view.setBackground(nativePlane);
                view.setBackgroundTintList(nativeFill);
            }
            if (hint != null && ((TextView) view).getHintTextColors() == hint) {
                ((TextView) view).setHintTextColor(nativeHint);
            }
            if (label != null && ((TextView) view).getTextColors() == label) ((TextView) view).setTextColor(nativeLabel);
            if (appliedFilter != null && ((ImageView) view).getColorFilter() == appliedFilter) {
                ((ImageView) view).setColorFilter(nativeFilter);
            }
            if (icon != null && ((ImageView) view).getImageTintList() == icon) ((ImageView) view).setImageTintList(nativeIcon);
            if (fill != null && view.getBackgroundTintList() == fill) view.setBackgroundTintList(nativeFill);
        }
    }
}
