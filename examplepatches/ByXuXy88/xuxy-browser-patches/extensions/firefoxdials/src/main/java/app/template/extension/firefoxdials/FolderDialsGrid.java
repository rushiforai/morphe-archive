package app.template.extension.firefoxdials;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.Configuration;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.PointF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Folder tiles, without changing Firefox's native home or its network icon loading. */
final class FolderDialsGrid {
    interface Open { void open(String url); }
    interface SaveOrder { boolean save(List<String> newOrder); }

    private static final ExecutorService ICON_WORK = Executors.newSingleThreadExecutor();
    private final Activity host;
    private final GridView view;
    private final Map<String, String> labels = new HashMap<>();
    private final Map<String, Bitmap> icons = new HashMap<>();
    private final List<String> keys = new ArrayList<>();
    private final int globe, color, secondary, badge, surface, accent;
    private final boolean oled;
    private final TileAdapter adapter;
    private Future<?> loads;
    private Object payload;
    private boolean closed;
    private ViewTreeObserver.OnPreDrawListener pendingMotion;

    FolderDialsGrid(Activity host, List<String> urls, String[] names, Open click, SaveOrder save) {
        this.host = host;
        keys.addAll(urls);
        for (int i = 0; i < urls.size(); ++i) {
            String name = names[i];
            labels.put(urls.get(i), name == null || name.trim().isEmpty() ? urls.get(i) : name);
        }
        globe = host.getResources().getIdentifier("mozac_ic_globe_24", "drawable", host.getPackageName());
        boolean night = (host.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
        oled = useOledPanel(host);
        surface = token(oled ? "fx_mobile_surface" : "fx_mobile_surface_container",
            night ? 0xff272530 : 0xfff0eff5);
        color = token("fx_mobile_on_surface", night ? 0xfff9f8ff : 0xff23212b);
        secondary = token("fx_mobile_on_surface_variant", night ? 0xffc7c3d0 : 0xff595563);
        badge = token("fx_mobile_surface_container_highest", night ? 0xff3f3b4b : 0xffe6e3ec);
        accent = token("fx_mobile_primary", night ? 0xffd0bfff : 0xff594593);

        view = new GridView(host);
        view.setNumColumns(3);
        view.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(16), dp(6), dp(16), dp(6));
        view.setHorizontalSpacing(dp(4));
        view.setVerticalSpacing(dp(4));
        view.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.min(dp((urls.size() + 2) / 3 * 92 + 12),
                host.getResources().getDisplayMetrics().heightPixels * 52 / 100)));
        adapter = new TileAdapter();
        view.setAdapter(adapter);
        view.setOnItemClickListener((parent, tile, position, id) -> click.open(keys.get(position)));
        view.setOnItemLongClickListener((parent, tile, position, id) -> {
            if (keys.size() < 2) return false;
            payload = new Dragged(keys.get(position));
            // No URL in ClipData; the source URL exists only in localState in this window.
            if (tile.startDragAndDrop(ClipData.newPlainText("", ""), new View.DragShadowBuilder(tile),
                    payload, 0)) return true;
            payload = null;
            return false;
        });
        view.setOnDragListener((target, event) -> {
            if (payload == null || event.getLocalState() != payload) return false;
            switch (event.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED:
                case DragEvent.ACTION_DRAG_ENTERED:
                case DragEvent.ACTION_DRAG_LOCATION:
                case DragEvent.ACTION_DRAG_EXITED:
                    return true;
                case DragEvent.ACTION_DROP:
                    int to = view.pointToPosition((int) event.getX(), (int) event.getY());
                    int from = keys.indexOf(((Dragged) payload).key);
                    if (from < 0 || to < 0 || to >= keys.size()) return false;
                    if (from == to) return true;
                    List<String> newOrder = reorder(keys, from, to);
                    if (!save.save(newOrder)) return false;
                    Map<String, PointF> previous = motionEnabled(host) ? capturePositions() : Collections.emptyMap();
                    keys.clear();
                    keys.addAll(newOrder);
                    adapter.notifyDataSetChanged();
                    if (!previous.isEmpty()) animateDrop(previous);
                    return true;
                case DragEvent.ACTION_DRAG_ENDED:
                    payload = null;
                    return true;
                default:
                    return false;
            }
        });
    }

    private static final class Dragged {
        final String key;
        Dragged(String key) { this.key = key; }
    }

    static <T> List<T> reorder(List<T> old, int from, int to) {
        List<T> next = new ArrayList<>(old);
        T moved = next.remove(from);
        next.add(to, moved);
        return next;
    }

    // The title/instructions and grid are kept outside the adapter's focus navigation.
    View body() {
        LinearLayout outer = new LinearLayout(host);
        outer.setOrientation(LinearLayout.VERTICAL);
        if (keys.size() > 1) {
            TextView guidance = new TextView(host);
            guidance.setText("Mantén pulsado y arrastra para reordenar");
            guidance.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            guidance.setTextColor(secondary);
            guidance.setPadding(dp(20), dp(8), dp(20), dp(4));
            outer.addView(guidance);
        }
        outer.addView(view);
        return outer;
    }

    static void configureWindowMotion(Activity host, AlertDialog dialog) {
        Window window = dialog.getWindow();
        if (window == null) return;
        // The installed Firefox APK's WindowAnimationTransition is its own alpha-only
        // dialog enter/exit animation. Use its bundled AppCompat dialog style as fallback. No custom overshoot, zoom, or duplicate view animation.
        if (!motionEnabled(host)) {
            window.setWindowAnimations(0);
            return;
        }
        int style = host.getResources().getIdentifier("WindowAnimationTransition", "style", host.getPackageName());
        if (style == 0) style = host.getResources().getIdentifier("Animation.AppCompat.Dialog", "style", host.getPackageName());
        if (style != 0) window.setWindowAnimations(style);
    }

    private static boolean motionEnabled(Context context) {
        if (!ValueAnimator.areAnimatorsEnabled()) return false;
        try {
            return Settings.Global.getFloat(context.getContentResolver(), Settings.Global.WINDOW_ANIMATION_SCALE, 1f) > 0f &&
                Settings.Global.getFloat(context.getContentResolver(), Settings.Global.TRANSITION_ANIMATION_SCALE, 1f) > 0f;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private Map<String, PointF> capturePositions() {
        Map<String, PointF> points = new HashMap<>();
        for (int i = 0; i < view.getChildCount(); ++i) {
            View child = view.getChildAt(i);
            if (!(child instanceof Tile)) continue;
            Tile tile = (Tile) child;
            if (tile.key != null) points.put(tile.key, new PointF(tile.getX(), tile.getY()));
        }
        return points;
    }

    private void animateDrop(Map<String, PointF> previous) {
        clearPendingMotion();
        ViewTreeObserver observer = view.getViewTreeObserver();
        if (!observer.isAlive()) return;
        pendingMotion = () -> {
            clearPendingMotion();
            if (closed || !motionEnabled(host)) return true;
            int resource = host.getResources().getIdentifier("fast_out_slow_in", "interpolator", host.getPackageName());
            Interpolator easing = resource == 0 ? new PathInterpolator(.4f, 0f, .2f, 1f)
                : AnimationUtils.loadInterpolator(host, resource);
            int durationId = host.getResources().getIdentifier("m3_sys_motion_duration_short3", "integer", host.getPackageName());
            int duration = durationId == 0 ? 150 : host.getResources().getInteger(durationId);
            for (int i = 0; i < view.getChildCount(); ++i) {
                View child = view.getChildAt(i);
                if (!(child instanceof Tile)) continue;
                Tile tile = (Tile) child;
                PointF before = previous.get(tile.key);
                if (before == null) continue;
                float dx = before.x - tile.getLeft(), dy = before.y - tile.getTop();
                if (Math.abs(dx) < 1f && Math.abs(dy) < 1f) continue;
                tile.animate().cancel();
                tile.setTranslationX(dx);
                tile.setTranslationY(dy);
                tile.animate().translationX(0f).translationY(0f).setDuration(duration).setInterpolator(easing).start();
            }
            return true;
        };
        observer.addOnPreDrawListener(pendingMotion);
    }

    private void clearPendingMotion() {
        if (pendingMotion == null) return;
        ViewTreeObserver observer = view.getViewTreeObserver();
        if (observer.isAlive()) observer.removeOnPreDrawListener(pendingMotion);
        pendingMotion = null;
    }

    void style(AlertDialog dialog) {
        Window window = dialog.getWindow();
        if (window != null) {
            GradientDrawable panel = new GradientDrawable();
            panel.setColor(surface);
            panel.setCornerRadius(dp(24));
            window.setBackgroundDrawable(new InsetDrawable(panel, dp(12)));
        }
        int titleId = host.getResources().getIdentifier("alertTitle", "id", "android");
        View title = titleId == 0 ? null : dialog.findViewById(titleId);
        if (title instanceof TextView) ((TextView) title).setTextColor(color);
        for (int action : new int[] {AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL}) {
            if (dialog.getButton(action) != null) dialog.getButton(action).setTextColor(accent);
        }
    }

    /**
     * Match selected Firefox OLED only in normal browsing. This check is repeated in each
     * independent extension; the actual palette lives in one optional OLED resource patch.
     */
    private static boolean useOledPanel(Activity current) {
        try {
            if (current.getResources().getIdentifier("morphe_firefox_oled_surface", "color",
                current.getPackageName()) == 0) return false;
            if (!current.getSharedPreferences("fenix_preferences", Context.MODE_PRIVATE)
                .getBoolean("pref_key_oled_theme", false)) return false;
            Object manager = current.getClass().getMethod("getBrowsingModeManager").invoke(current);
            if (manager == null) return false;
            Object mode = manager.getClass().getMethod("getMode").invoke(manager);
            return mode instanceof Enum<?> && "Normal".equals(((Enum<?>) mode).name());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return false;
        }
    }

    private int token(String name, int fallback) {
        if (oled && name.startsWith("fx_mobile_")) {
            int oledToken = host.getResources().getIdentifier(
                "morphe_firefox_oled_" + name.substring("fx_mobile_".length()), "color", host.getPackageName());
            if (oledToken != 0) return host.getColor(oledToken);
        }
        int id = host.getResources().getIdentifier(name, "color", host.getPackageName());
        return id == 0 ? fallback : host.getColor(id);
    }

    void loadIcons() {
        final Context app = host.getApplicationContext();
        List<String> all = new ArrayList<>(keys);
        loads = ICON_WORK.submit(() -> {
            CachedDialsIcons cache = new CachedDialsIcons(app, all);
            for (String url : all) {
                if (Thread.currentThread().isInterrupted()) return;
                Bitmap bitmap = cache.load(app, url);
                if (bitmap != null) host.runOnUiThread(() -> {
                    if (!closed && !host.isDestroyed()) {
                        icons.put(url, bitmap);
                        // Updating the visible drawable only avoids restarting or flashing the grid.
                        for (int i = 0; i < view.getChildCount(); ++i) {
                            View child = view.getChildAt(i);
                            if (child instanceof Tile && url.equals(((Tile) child).key)) {
                                bindIcon((Tile) child, bitmap);
                                break;
                            }
                        }
                    }
                });
            }
        });
    }

    void close() {
        closed = true;
        payload = null;
        clearPendingMotion();
        for (int i = 0; i < view.getChildCount(); ++i) view.getChildAt(i).animate().cancel();
        if (loads != null) loads.cancel(true);
    }

    private int dp(int value) {
        return Math.round(host.getResources().getDisplayMetrics().density * value);
    }

    private final class TileAdapter extends BaseAdapter {
        @Override public int getCount() { return keys.size(); }
        @Override public String getItem(int position) { return keys.get(position); }
        @Override public long getItemId(int position) { return position; }

        @Override public View getView(int position, View recycled, ViewGroup parent) {
            Tile tile = recycled instanceof Tile ? (Tile) recycled : new Tile();
            tile.animate().cancel();
            tile.setTranslationX(0f);
            tile.setTranslationY(0f);
            tile.key = getItem(position);
            tile.title.setText(labels.get(tile.key));
            bindIcon(tile, icons.get(tile.key));
            return tile;
        }
    }

    private void bindIcon(Tile tile, Bitmap bitmap) {
        Drawable icon = bitmap == null ? (globe == 0 ? host.getDrawable(android.R.drawable.ic_menu_compass) :
            host.getDrawable(globe)) : new BitmapDrawable(host.getResources(), bitmap);
        tile.icon.setImageDrawable(icon);
        if (bitmap == null) tile.icon.setColorFilter(secondary);
        else tile.icon.clearColorFilter();
    }

    private final class Tile extends LinearLayout {
        final ImageView icon;
        final TextView title;
        String key;

        Tile() {
            super(host);
            setOrientation(VERTICAL);
            setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            setPadding(dp(4), dp(6), dp(4), dp(2));
            setLayoutParams(new android.widget.AbsListView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(88)));
            icon = new ImageView(host);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setPadding(dp(8), dp(8), dp(8), dp(8));
            icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(badge);
            icon.setBackground(circle);
            addView(icon, new LayoutParams(dp(48), dp(48)));
            title = new TextView(host);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            title.setEllipsize(TextUtils.TruncateAt.END);
            title.setMaxLines(2);
            title.setGravity(Gravity.CENTER);
            title.setTextColor(color);
            LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            params.topMargin = dp(4);
            addView(title, params);
        }
    }
}

