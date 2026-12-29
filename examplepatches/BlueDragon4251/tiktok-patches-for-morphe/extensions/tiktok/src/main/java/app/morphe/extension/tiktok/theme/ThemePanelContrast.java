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
            ThemePanelContrast panel = new ThemePanelContrast(root.getContext());
            // Search can reset the same navigation inset even if Friends is off screen.
            panel.bottomInset(root);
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
                plane(strip);
                playlist((ViewGroup) strip, 0);
            }
            return;
        }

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

    private void suggestions(View host) {
        View header = host.findViewById(0x7f0a8824);
        View list = host.findViewById(0x7f0a2f54);
        if (header == null || list == null || header.getParent() != list.getParent()) return;
        View search = header.findViewById(0x7f0a294b);
        if (search instanceof EditText) editor((EditText) search);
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
            Saved state = CHANGES.get(view);
            if (state == null) state = save(view);
            if (state.buttonEffect && state.layerBg == surface && state.layerFg == text) return;
            android.graphics.RuntimeShader shader = new android.graphics.RuntimeShader(
                    "uniform shader src; uniform float3 bg; uniform float3 fg;" +
                    "half4 main(float2 p){ half4 c=src.eval(p); if(c.a < 0.02) return c;" +
                    "float3 rgb=c.rgb/c.a; float v = min(min(rgb.r,rgb.g),rgb.b);" +
                    "return half4(mix(bg,fg,smoothstep(0.45,0.70,v))*c.a,c.a); }");
            shader.setFloatUniform("bg", Color.red(surface)/255f, Color.green(surface)/255f, Color.blue(surface)/255f);
            shader.setFloatUniform("fg", Color.red(text)/255f, Color.green(text)/255f, Color.blue(text)/255f);
            view.setRenderEffect(android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "src"));
            state.layerBg = surface;
            state.layerFg = text;
            state.buttonEffect = true;
        }
        static void clear(View view) { view.setRenderEffect(null); }
    }

    private void editor(EditText field) {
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
                if (window == owner || !window.isShown() || !window.isAttachedToWindow()
                        || !owner.getContext().getPackageName().equals(window.getContext().getPackageName())) continue;
                if (!searchSheet(owner, window)) {
                    shareControls(window);
                }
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
        View heading = named(window, "wup");
        if (!(heading instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) heading;
        if (!child(group, "tv_title") || !child(group, "oig") || !child(group, "o1b")) return;
        ThemePanelContrast panel = new ThemePanelContrast(window.getContext());
        for (int i = 0; i < group.getChildCount(); i++) {
            View button = group.getChildAt(i);
            if (button instanceof ImageView && ("oig".equals(name(button)) || "o1b".equals(name(button)))) {
                panel.icon((ImageView) button, true);
            }
        }
    }

    private static View named(View root, String entry) {
        int id = root.getResources().getIdentifier(entry, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    static void recognizeDialog(View window) {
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
                    shareControls(window);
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

    private static String name(View view) {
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
        for (int i = 0; i < group.getChildCount(); i++) {
            if (id.equals(name(group.getChildAt(i)))) return true;
        }
        return false;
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

    private void tintBacking(View view) {
        if (view.getBackground() == null) return;
        ColorStateList current = view.getBackgroundTintList();
        Saved state = CHANGES.get(view);
        boolean ours = state != null && state.fill != null && state.fill == current;
        if (ours && current.getDefaultColor() == surface) return;
        if (current != null && !ours && !neutral(current.getDefaultColor())) return;
        if (state == null) state = save(view);
        if (state.plane != null && state.plane == view.getBackground()) return;
        if (!ours) state.nativeFill = current;
        view.setBackgroundTintList(state.fill = ColorStateList.valueOf(surface));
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
        if (!view.isHardwareAccelerated() || view.getBackground() != null) return;
        Saved state = CHANGES.get(view);
        if (state.layer && state.layerFg == color && view.getLayerType() == View.LAYER_TYPE_HARDWARE) return;
        if (!state.layer && view.getLayerType() != View.LAYER_TYPE_NONE) return;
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
        Saved state = CHANGES.get(view);
        Drawable current = view.getBackground();
        int color = surface | 0xff000000;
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
        boolean layer, buttonEffect;
        SearchLens lens;
        ColorStateList nativeHint, hint;
        ColorDrawable plane;
        Drawable nativePlane;
        void restore(View view) {
            if (layer && view.getLayerType() == View.LAYER_TYPE_HARDWARE) view.setLayerType(View.LAYER_TYPE_NONE, null);
            if (lens != null) view.getOverlay().remove(lens);
            if ((buttonEffect || liveWidth > 0) && Build.VERSION.SDK_INT >= 33) LiveInk.clear(view);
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
            if (hint != null && ((EditText) view).getHintTextColors() == hint) {
                ((EditText) view).setHintTextColor(nativeHint);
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
