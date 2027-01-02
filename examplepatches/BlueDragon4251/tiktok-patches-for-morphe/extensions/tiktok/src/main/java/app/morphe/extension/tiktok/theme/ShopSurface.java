package app.morphe.extension.tiktok.theme;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsetsController;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/** TikTok 48.4.2. The shop inbox is native. The tracked order uses a separate Lynx renderer. */
final class ShopSurface {
    private ShopSurface() { }

    static void apply(Activity activity) {
        try {
            String name = activity.getClass().getName();
            boolean inbox = name.endsWith(".MessageCenterActivity");
            if (!inbox && (Build.VERSION.SDK_INT < 30
                    || !"com.bytedance.hybrid.spark.page.SparkActivity".equals(name))) return;
            View root = activity.getWindow().getDecorView();
            boolean enabled = !activity.isFinishing()
                    && !"default".equals(ThemeStateStore.currentPreset(activity))
                    && ThemeEngine.isDarkUi(activity);
            if (inbox) notices(root, enabled);
            else Orders.apply(root, enabled);
        } catch (RuntimeException | LinkageError ignored) { }
    }

    private static final Map<View, WeakReference<Notices>> LISTS = new WeakHashMap<>();
    private static long shopLaunchUntil;

    static void departing(Activity activity) {
        shopLaunchUntil = 0;
        if (activity == null || !activity.getClass().getName().endsWith(".MessageCenterActivity")) return;
        try {
            View root = activity.getWindow().peekDecorView();
            WeakReference<Notices> ref = LISTS.get(root);
            if (ref != null && ref.get() != null) shopLaunchUntil = SystemClock.uptimeMillis() + 4000L;
        } catch (RuntimeException | LinkageError ignored) { }
    }

    private static void notices(View root, boolean enabled) {
        WeakReference<Notices> ref = LISTS.get(root);
        Notices previous = ref == null ? null : ref.get();
        View page = enabled ? root.findViewById(0x7f0a1ab4) : null;
        View nav = page == null ? null : page.findViewById(0x7f0a5249);
        View title = nav == null ? null : nav.findViewById(0x7f0a5257);
        // Only compare the static navigation label. The message body and seller rows are untouched.
        View host = title instanceof TextView && "TikTok Shop".contentEquals(((TextView) title).getText())
                ? page.findViewById(0x7f0a4e2e) : null;
        View list = host == null ? null : host.findViewById(0x7f0a4e28);
        if (previous != null && previous.list != list) {
            previous.release();
            LISTS.remove(root);
            previous = null;
        }
        if (!(list instanceof ViewGroup)) return;
        if (previous == null) {
            previous = new Notices((ViewGroup) list);
            LISTS.put(root, new WeakReference<>(previous));
        }
        previous.ink = ThemeEngine.textColor(root.getContext());
        previous.refresh();
    }

    private static final class Notices implements View.OnLayoutChangeListener {
        final ViewGroup list;
        final Map<TextView, ColorStateList> original = new WeakHashMap<>();
        int ink;

        Notices(ViewGroup list) {
            this.list = list;
            list.addOnLayoutChangeListener(this);
        }

        @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                                             int oldL, int oldT, int oldR, int oldB) {
            try { refresh(); } catch (RuntimeException | LinkageError ignored) { }
        }

        void refresh() {
            for (int i = 0; i < Math.min(list.getChildCount(), 32); i++) {
                View row = list.getChildAt(i);
                View label;
                if (row.getId() == 0x7f0a5474) {
                    View content = row.findViewById(0x7f0a5460);
                    label = content == null ? null : content.findViewById(0x7f0a5464);
                } else {
                    label = row.findViewById(0x7f0a933b);
                }
                if (!(label instanceof TextView) || !label.isShown()) continue;
                TextView text = (TextView) label;
                int current = text.getCurrentTextColor();
                if (current == ink) continue;
                int high = Math.max(Color.red(current), Math.max(Color.green(current), Color.blue(current)));
                int low = Math.min(Color.red(current), Math.min(Color.green(current), Color.blue(current)));
                if (high < 160 && high - low <= 48 && Color.alpha(current) > 40) {
                    original.put(text, text.getTextColors());
                } else if (!original.containsKey(text)) continue;
                text.setTextColor(ink);
            }
        }

        void release() {
            list.removeOnLayoutChangeListener(this);
            for (Map.Entry<TextView, ColorStateList> entry : original.entrySet()) {
                TextView text = entry.getKey();
                if (text != null && text.getCurrentTextColor() == ink) text.setTextColor(entry.getValue());
            }
            original.clear();
        }
    }

    // Keep WindowInsetsController isolated from the native inbox on pre-30 devices.
    private static final class Orders {
        private static final Map<View, Orders> ACTIVE = new WeakHashMap<>();
        private static final Map<View, Boolean> FROM_SHOP = new WeakHashMap<>();
        private static final int LIGHT = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        final WeakReference<View> cards, header;
        final Map<View, ColorDrawable> layers = new WeakHashMap<>();
        final int nativeIcons;
        int background, surface, ink;

        private Orders(View rows, View bar, WindowInsetsController controller) {
            cards = new WeakReference<>(rows);
            header = new WeakReference<>(bar);
            nativeIcons = controller == null ? 0 : controller.getSystemBarsAppearance() & LIGHT;
        }

        private static View child(View parent, String type) {
            if (!(parent instanceof ViewGroup)) return null;
            ViewGroup group = (ViewGroup) parent;
            for (int i = 0; i < Math.min(group.getChildCount(), 12); i++) {
                View v = group.getChildAt(i);
                if (v.getVisibility() == View.VISIBLE && type.equals(v.getClass().getName())) return v;
            }
            return null;
        }

        private static final String LYNX_VIEW = "com.lynx.tasm.behavior.ui.view.AndroidView";

        // The spinner and then the skeleton mount before the delivery tracker.
        // Only the renderer opened from the verified shop inbox may use this path.
        private static boolean placeholder(View renderer, View content, View column) {
            if (!(renderer instanceof ViewGroup)) return false;
            if (content == null) {
                return ((ViewGroup) renderer).getChildCount() == 2
                        && child(renderer, "X.0E0e") != null && child(renderer, "X.0E5u") != null;
            }
            if (!(column instanceof ViewGroup)) return false;
            ViewGroup group = (ViewGroup) column;
            // The skeleton has one heading and a zero-height second slot.
            if (group.getChildCount() != 2 || child(column, LYNX_VIEW) == null
                    || group.getChildAt(1).getHeight() != 0) return false;
            View skeleton = child(content, LYNX_VIEW);
            return child(child(child(skeleton, "X.0Nba"), "X.0Ni1"), "X.0DWS") != null;
        }

        static void apply(View root, boolean enabled) {
            try {
                bind(root, enabled);
            } catch (RuntimeException | LinkageError ignored) {
                Orders active = ACTIVE.remove(root);
                if (active != null) active.restore(root);
            }
        }

        private static void bind(View root, boolean enabled) {
            if (!FROM_SHOP.containsKey(root)) {
                FROM_SHOP.put(root, shopLaunchUntil > SystemClock.uptimeMillis());
                shopLaunchUntil = 0;
            }
            Orders active = ACTIVE.get(root);
            View frame = enabled ? root.findViewById(0x7f0a0180) : null;
            View renderer = child(child(frame, "X.0BED"), "X.0D60");
            View content = child(child(renderer, "X.1UKl"), "X.1Ohd");
            // The order and recommendation sections live in the same scroller. Only
            // the former has this direct pair of IDs. Never apply to the scroller.
            View rows = content == null ? null : content.findViewById(0x7f0a072f);
            ViewGroup sheet = rows instanceof ViewGroup && rows.getParent() == content ? (ViewGroup) rows : null;
            View slot = sheet == null ? null : sheet.findViewById(0x7f0a177c);
            View column = slot != null && slot.getParent() == sheet ? child(slot, "X.1OJq") : null;
            View header = child(renderer, LYNX_VIEW);
            if (header != null && (header.getTop() != 0 || header.getWidth() != renderer.getWidth()
                    || header.getHeight() >= renderer.getHeight() / 4)) header = null;
            View[] protectedViews = new View[8];
            boolean matched = column instanceof ViewGroup && sheet != null && sheet.isShown()
                    && sheet.isHardwareAccelerated() && tracking((ViewGroup) column, protectedViews);
            if (!matched && Boolean.TRUE.equals(FROM_SHOP.get(root)) && frame instanceof ViewGroup
                    && frame.isHardwareAccelerated() && placeholder(renderer, content, column)) {
                // Discard the temporary full-frame paint as soon as real content
                // mounts. The tracking match above keeps product photos native.
                sheet = (ViewGroup) frame;
                header = null;
                matched = true;
            }
            if (active != null && (!matched || active.cards.get() != sheet || active.header.get() != header)) {
                ACTIVE.remove(root);
                active.restore(root);
                active = null;
            }
            if (!matched) return;
            if (active == null) {
                if (sheet.getLayerType() != View.LAYER_TYPE_NONE
                        || header != null && header.getLayerType() != View.LAYER_TYPE_NONE) return;
                active = new Orders(sheet, header, root.getWindowInsetsController());
                ACTIVE.put(root, active);
            }
            int bg = ThemeEngine.backgroundColor(root.getContext()) | Color.BLACK;
            int fg = ThemeEngine.textColor(root.getContext()) | Color.BLACK;
            int panel = ThemeEngine.compositeOver(ThemeEngine.surfaceColor(root.getContext()), bg);
            if (active.background != bg || active.surface != panel || active.ink != fg
                    || !active.intact(sheet, header, protectedViews)) {
                active.releaseLayers();
                // Use the same alpha-preserving hardware paint as the other Spark pages.
                // A shader that makes transparent pixels opaque hides Lynx's flattened text.
                Paint compensate = SparkPanel.palette(Color.BLACK, Color.WHITE);
                for (View part : protectedViews) if (part != null) active.layer(part, compensate, false);
                active.layer(sheet, SparkPanel.palette(panel, fg), true);
                if (header != null) active.layer(header, SparkPanel.palette(bg, fg), true);
                active.background = bg;
                active.surface = panel;
                active.ink = fg;
            }
            ThemePanelContrast.sparkInsets(root, sheet);
            ThemeEngine.updateSystemBarIconContrast(root, bg, panel);
        }

        private boolean intact(View sheet, View bar, View[] protectedViews) {
            if (!owns(sheet) || bar != null && !owns(bar)) return false;
            int expected = bar == null ? 1 : 2;
            for (View part : protectedViews) {
                if (part != null) {
                    if (!owns(part)) return false;
                    expected++;
                }
            }
            return layers.size() == expected;
        }

        private boolean owns(View view) {
            return layers.containsKey(view) && view.getLayerType() == View.LAYER_TYPE_HARDWARE;
        }

        // Match a horizontal delivery tracker with two stacked action buttons and an item thumbnail.
        private static boolean tracking(ViewGroup column, View[] protectedViews) {
            if (column.getWidth() <= 0) return false;
            boolean actions = false;
            int count = 1;
            int width = column.getWidth();
            for (int i = 0; i < Math.min(column.getChildCount(), 24); i++) {
                View block = column.getChildAt(i);
                if (!(block instanceof ViewGroup)) continue;
                ViewGroup group = (ViewGroup) block;
                for (int j = 0; j < Math.min(group.getChildCount(), 16); j++) {
                    View row = group.getChildAt(j);
                    if (!(row instanceof ViewGroup) || row.getWidth() < width * .8f) continue;
                    ViewGroup card = (ViewGroup) row;
                    View timeline = child(card, "X.0DXh");
                    boolean tracker = timeline != null && timeline.getWidth() >= width * .8f
                            && child(child(timeline, "X.0HNl"), "X.0HNd") != null;
                    int buttons = 0;
                    for (int k = 0; k < Math.min(card.getChildCount(), 20); k++) {
                        View item = card.getChildAt(k);
                        if (item.getVisibility() != View.VISIBLE
                                || !LYNX_VIEW.equals(item.getClass().getName())) continue;
                        if (tracker && item.getTop() >= timeline.getBottom() && item.getWidth() >= width * .75f) {
                            if (++buttons == 1) protectedViews[0] = item;
                            if (buttons == 2) actions = true;
                        } else if (item.getWidth() > width * .14f && item.getWidth() < width * .42f
                                && Math.abs(item.getWidth() - item.getHeight()) <= 3) {
                            if (count == protectedViews.length) return false;
                            protectedViews[count++] = item;
                        }
                    }
                }
            }
            return actions && count > 1;
        }

        private void layer(View target, Paint paint, boolean opaque) {
            if (target.getLayerType() != View.LAYER_TYPE_NONE) return;
            ColorDrawable backing = opaque && target.getBackground() == null
                    ? new ColorDrawable(Color.WHITE) : null;
            layers.put(target, backing);
            if (backing != null) target.setBackground(backing);
            target.setLayerType(View.LAYER_TYPE_HARDWARE, paint);
        }

        private void releaseLayers() {
            for (Map.Entry<View, ColorDrawable> item : layers.entrySet()) {
                View view = item.getKey();
                if (view == null) continue;
                if (view.getLayerType() == View.LAYER_TYPE_HARDWARE) view.setLayerType(View.LAYER_TYPE_NONE, null);
                if (item.getValue() != null && view.getBackground() == item.getValue()) view.setBackground(null);
            }
            layers.clear();
        }

        private void restore(View root) {
            releaseLayers();
            ThemePanelContrast.restore(root);
            WindowInsetsController controller = root.getWindowInsetsController();
            if (controller != null && (controller.getSystemBarsAppearance() & LIGHT) == 0)
                controller.setSystemBarsAppearance(nativeIcons, LIGHT);
        }
    }
}
