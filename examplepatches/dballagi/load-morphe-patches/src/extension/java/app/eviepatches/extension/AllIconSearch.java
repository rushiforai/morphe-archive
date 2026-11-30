package app.eviepatches.extension;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class AllIconSearch {
    private static final Map<Object, List<Object>> PENDING = new WeakHashMap<>();

    private AllIconSearch() {}

    public static void attach(Object fragment, View root) {
        root.post(() -> {
            try {
                Field field = fragment.getClass().getDeclaredField("mIconPackManager");
                field.setAccessible(true);
                Object manager = field.get(fragment);
                List<?> registered = (List<?>) manager.getClass().getMethod("getAllIconPacks").invoke(manager);
                List<Object> packs = new ArrayList<>();
                for (Object pack : registered) {
                    if (!(Boolean) pack.getClass().getMethod("isSystemDefault").invoke(pack)) packs.add(pack);
                }
                if (packs.size() < 2) return;
                Context context = root.getContext();
                RelativeLayout container = root.findViewById(EvieAppearance.id(context, "container"));
                TextView action = new TextView(context);
                action.setId(View.generateViewId());
                action.setText("Search all icon packs");
                action.setTextSize(16);
                action.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                action.setTextColor(Color.WHITE);
                action.setShadowLayer(dp(context, 2), 0, dp(context, 1), 0x80000000);
                action.setGravity(Gravity.CENTER_VERTICAL);
                action.setFocusable(true);
                action.setPadding(dp(context, 24), 0, dp(context, 24), 0);
                android.util.TypedValue ripple = new android.util.TypedValue();
                context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true);
                action.setBackgroundResource(ripple.resourceId);
                RelativeLayout.LayoutParams layout = new RelativeLayout.LayoutParams(-1, dp(context, 56));
                layout.addRule(RelativeLayout.BELOW, EvieAppearance.id(context, "change_icon_title"));
                container.addView(action, layout);
                View list = root.findViewById(EvieAppearance.id(context, "recycler_view"));
                RelativeLayout.LayoutParams listLayout = (RelativeLayout.LayoutParams) list.getLayoutParams();
                listLayout.addRule(RelativeLayout.BELOW, action.getId());
                list.setLayoutParams(listLayout);
                action.setOnClickListener(view -> open(fragment, context, packs));
            } catch (ReflectiveOperationException error) {
                report(root.getContext(), "Could not list icon packs.", error);
            }
        });
    }

    private static void open(Object parent, Context context, List<Object> packs) {
        try {
            Class<?> type = Class.forName("com.voxel.simplesearchlauncher.appoptions.IconPickerFragment");
            Object picker = type.getConstructor().newInstance();
            PENDING.put(picker, packs);
            Class<?> stack = Class.forName("com.voxel.simplesearchlauncher.fragment.LauncherStackableFragment");
            Method push = stack.getDeclaredMethod("pushStackFragment", stack);
            push.setAccessible(true);
            push.invoke(parent, picker);
        } catch (ReflectiveOperationException error) {
            report(context, "Could not open all icon packs.", error);
        }
    }

    public static boolean bind(Object fragment, View root) {
        List<Object> packs = PENDING.remove(fragment);
        if (packs == null) return false;
        try {
            new Picker(fragment, root, packs).show();
        } catch (ReflectiveOperationException error) {
            report(root.getContext(), "Could not open all icon packs.", error);
        }
        return true;
    }

    private static void report(Context context, String message, Exception error) {
        Log.e("EviePatches", message, error);
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static final class Pack {
        final String label;
        final Object filter;
        final Method drawable;

        Pack(Context context, Object pack) throws ReflectiveOperationException {
            Class<?> type = pack.getClass();
            label = (String) type.getMethod("getLabel").invoke(pack);
            String name = (String) type.getMethod("getPackageName").invoke(pack);
            int version = (Integer) type.getMethod("getVersionCode").invoke(pack);
            Class<?> filterType = Class.forName("com.evie.common.iconpack.IconPackFilter");
            filter = filterType.getConstructor(Context.class, String.class, int.class)
                    .newInstance(context, name, version);
            drawable = filterType.getMethod("loadDrawable", String.class);
        }

        List<String> icons() throws ReflectiveOperationException {
            Method list = filter.getClass().getMethod("getDrawableList");
            list.invoke(filter);
            filter.getClass().getMethod("verifyDrawableList").invoke(filter);
            List<?> names = (List<?>) list.invoke(filter);
            List<String> result = new ArrayList<>(names.size());
            for (Object name : names) result.add(String.class.cast(name));
            filter.getClass().getMethod("releaseMemory").invoke(filter);
            return result;
        }
    }

    private static final class Row {
        final Pack pack;
        final List<String> icons;
        final int count;

        Row(Pack pack, List<String> icons, int count) {
            this.pack = pack;
            this.icons = icons;
            this.count = count;
        }
    }

    private static final class Picker {
        final Object fragment;
        final View root;
        final Context context;
        final List<Object> registered;
        final Handler main = new Handler(Looper.getMainLooper());
        final ExecutorService worker = Executors.newSingleThreadExecutor();
        final Map<Pack, List<String>> packs = new LinkedHashMap<>();
        final List<Row> rows = new ArrayList<>();
        final int columns;
        final Results adapter = new Results();
        final Runnable update = this::search;
        EditText query;
        TextView status;
        TextView summary;
        Future<?> pending;
        boolean closed;
        boolean loaded;
        int generation;

        Picker(Object fragment, View root, List<Object> registered) throws ReflectiveOperationException {
            this.fragment = fragment;
            this.root = root;
            this.context = root.getContext();
            this.registered = registered;
            Class<?> state = Class.forName("com.voxel.launcher3.LauncherAppState");
            Object grid = state.getMethod("getDynamicGrid").invoke(state.getMethod("getInstance").invoke(null));
            Object profile = grid.getClass().getMethod("getDeviceProfile").invoke(grid);
            columns = ((Number) profile.getClass().getField("numBaseColumns").get(profile)).intValue();
            if (columns < 1) throw new IllegalStateException("Invalid Evie icon grid column count.");
        }

        void show() {
            root.setOnClickListener(view -> {});
            root.findViewById(EvieAppearance.id(context, "loading")).setVisibility(View.GONE);
            View title = root.findViewById(EvieAppearance.id(context, "title_bar"));
            View bar = root.findViewById(EvieAppearance.id(context, "search_bar"));
            View packItem = title.findViewById(EvieAppearance.id(context, "list_item"));
            ((TextView) packItem.findViewById(EvieAppearance.id(context, "text"))).setText("All icon packs");
            ((ImageView) packItem.findViewById(EvieAppearance.id(context, "icon")))
                    .setImageResource(android.R.drawable.ic_menu_search);
            summary = packItem.findViewById(EvieAppearance.id(context, "text2"));
            summary.setText("Loading icon packs...");
            query = bar.findViewById(EvieAppearance.id(context, "search_src_text"));
            query.setHint("Search all icon packs");
            query.setTextColor(Color.BLACK);
            query.setHintTextColor(Color.GRAY);
            ImageView clear = bar.findViewById(EvieAppearance.id(context, "search_close_btn"));
            clear.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            clear.setImageTintList(android.content.res.ColorStateList.valueOf(Color.GRAY));
            clear.setOnClickListener(view -> query.setText(""));
            Runnable hide = () -> {
                bar.setVisibility(View.INVISIBLE);
                title.setVisibility(View.VISIBLE);
            };
            View.OnClickListener expand = view -> {
                title.setVisibility(View.INVISIBLE);
                bar.setVisibility(View.VISIBLE);
                query.requestFocus();
                ((InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE))
                        .showSoftInput(query, InputMethodManager.SHOW_IMPLICIT);
            };
            title.findViewById(EvieAppearance.id(context, "search_button")).setOnClickListener(expand);
            bar.findViewById(EvieAppearance.id(context, "search_button")).setOnClickListener(expand);
            query.setOnFocusChangeListener((view, focused) -> {
                if (!focused && query.length() == 0) hide.run();
            });
            hide.run();
            if (EvieAppearance.available(context)) EvieAppearance.searchText(root);
            View original = root.findViewById(EvieAppearance.id(context, "recycler_view"));
            ViewGroup content = (ViewGroup) original.getParent();
            int position = content.indexOfChild(original);
            FrameLayout results = new FrameLayout(context);
            content.removeView(original);
            content.addView(results, position, original.getLayoutParams());
            status = new TextView(context);
            status.setTextColor(Color.WHITE);
            status.setTextSize(16);
            status.setGravity(Gravity.CENTER);
            status.setText("Loading icon packs...");
            results.addView(status, new FrameLayout.LayoutParams(-1, -1));
            ListView list = new ListView(context);
            list.setDivider(null);
            list.setAdapter(adapter);
            results.addView(list, new FrameLayout.LayoutParams(-1, -1));
            list.setEmptyView(status);
            list.setOnScrollListener(new AbsListView.OnScrollListener() {
                public void onScroll(AbsListView view, int first, int visible, int total) {}
                public void onScrollStateChanged(AbsListView view, int state) {
                    if (state == SCROLL_STATE_TOUCH_SCROLL) {
                        query.clearFocus();
                        ((InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE))
                                .hideSoftInputFromWindow(query.getWindowToken(), 0);
                    }
                }
            });
            View.OnAttachStateChangeListener lifecycle = new View.OnAttachStateChangeListener() {
                public void onViewAttachedToWindow(View view) {}
                public void onViewDetachedFromWindow(View view) {
                    closed = true;
                    main.removeCallbacksAndMessages(null);
                    worker.shutdownNow();
                    root.removeOnAttachStateChangeListener(this);
                }
            };
            root.addOnAttachStateChangeListener(lifecycle);
            query.addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
                public void onTextChanged(CharSequence value, int start, int before, int count) {}
                public void afterTextChanged(Editable value) {
                    generation++;
                    main.removeCallbacks(update);
                    main.postDelayed(update, 200);
                }
            });
            worker.execute(() -> {
                try {
                    Map<Pack, List<String>> loadedPacks = new LinkedHashMap<>();
                    for (Object registeredPack : registered) {
                        if (Thread.currentThread().isInterrupted()) return;
                        Pack pack = new Pack(context, registeredPack);
                        loadedPacks.put(pack, pack.icons());
                    }
                    main.post(() -> {
                        if (closed) return;
                        packs.putAll(loadedPacks);
                        loaded = true;
                        search();
                    });
                } catch (ReflectiveOperationException | Resources.NotFoundException error) {
                    main.post(() -> {
                        if (closed) return;
                        status.setText("Could not load icon packs. Close and try again.");
                        summary.setText("Could not load icon packs");
                        report(context, "Could not load icon packs.", error);
                    });
                }
            });
        }

        void search() {
            if (closed || !loaded) return;
            if (pending != null) pending.cancel(true);
            int requested = generation;
            String text = query.getText().toString();
            pending = worker.submit(() -> {
                Map<Pack, List<String>> matches = IconSearch.grouped(text, packs);
                List<Row> result = new ArrayList<>();
                int count = 0;
                for (Map.Entry<Pack, List<String>> entry : matches.entrySet()) {
                    if (Thread.currentThread().isInterrupted()) return;
                    List<String> icons = entry.getValue();
                    count += icons.size();
                    result.add(new Row(entry.getKey(), null, icons.size()));
                    for (int i = 0; i < icons.size(); i += columns) {
                        result.add(new Row(entry.getKey(), icons.subList(i, Math.min(i + columns, icons.size())), 0));
                    }
                }
                int total = count;
                main.post(() -> {
                    if (closed || requested != generation) return;
                    rows.clear();
                    rows.addAll(result);
                    status.setText("No matching icons");
                    summary.setText(total + " icons in " + matches.size() + " packs");
                    adapter.notifyDataSetChanged();
                });
            });
        }

        void choose(Drawable drawable) {
            try {
                Bitmap bitmap = (Bitmap) Class.forName("com.voxel.launcher3.Utilities")
                        .getMethod("createIconBitmap", Drawable.class, Context.class).invoke(null, drawable, context);
                Intent result = new Intent().putExtra("ICON", bitmap);
                fragment.getClass().getMethod("setResultCode", int.class).invoke(fragment, -1);
                fragment.getClass().getMethod("setResultIntent", Intent.class).invoke(fragment, result);
                fragment.getClass().getMethod("runExitAnimation").invoke(fragment);
            } catch (ReflectiveOperationException error) {
                report(context, "Could not apply this icon.", error);
            }
        }

        private final class Results extends BaseAdapter {
            public int getCount() { return rows.size(); }
            public Row getItem(int position) { return rows.get(position); }
            public long getItemId(int position) { return position; }
            public boolean areAllItemsEnabled() { return false; }
            public boolean isEnabled(int position) { return false; }
            public int getViewTypeCount() { return 2; }
            public int getItemViewType(int position) { return rows.get(position).icons == null ? 0 : 1; }

            public View getView(int position, View recycled, ViewGroup parent) {
                Row row = rows.get(position);
                if (row.icons == null) {
                    TextView header = recycled == null ? new TextView(context) : (TextView) recycled;
                    header.setTextSize(14);
                    header.setTextColor(Color.WHITE);
                    header.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                    header.setPadding(dp(context, 16), dp(context, 20), dp(context, 16), dp(context, 8));
                    header.setText(row.pack.label + " (" + row.count + ")");
                    return header;
                }
                LinearLayout grid;
                if (recycled == null) {
                    grid = new LinearLayout(context);
                    for (int i = 0; i < columns; i++) {
                        ImageView icon = new IconView(context);
                        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        icon.setFocusable(true);
                        icon.setPadding(dp(context, 5), dp(context, 5), dp(context, 5), dp(context, 5));
                        grid.addView(icon, new LinearLayout.LayoutParams(0, 0, 1));
                    }
                } else {
                    grid = (LinearLayout) recycled;
                }
                for (int i = 0; i < columns; i++) {
                    IconView icon = (IconView) grid.getChildAt(i);
                    ViewGroup.LayoutParams layout = icon.getLayoutParams();
                    int width = parent.getWidth();
                    layout.height = (width > 0 ? width : context.getResources().getDisplayMetrics().widthPixels) / columns;
                    icon.setLayoutParams(layout);
                    if (icon.pending != null) icon.pending.cancel(true);
                    icon.setImageDrawable(null);
                    icon.setOnClickListener(null);
                    Object token = new Object();
                    icon.setTag(token);
                    icon.setVisibility(i < row.icons.size() ? View.VISIBLE : View.INVISIBLE);
                    if (i >= row.icons.size()) continue;
                    String name = row.icons.get(i);
                    icon.setContentDescription(row.pack.label + ": " + name);
                    icon.pending = worker.submit(() -> {
                        try {
                            Drawable drawable = (Drawable) row.pack.drawable.invoke(row.pack.filter, name);
                            if (drawable == null) throw new Resources.NotFoundException(name);
                            main.post(() -> {
                                if (closed || icon.getTag() != token) return;
                                icon.setImageDrawable(drawable);
                                icon.setOnClickListener(view -> choose(drawable));
                            });
                        } catch (ReflectiveOperationException | Resources.NotFoundException error) {
                            main.post(() -> {
                                if (closed || icon.getTag() != token) return;
                                report(context, "Could not load icon: " + name, error);
                            });
                        }
                    });
                }
                return grid;
            }
        }

        private static final class IconView extends ImageView {
            Future<?> pending;

            IconView(Context context) {
                super(context);
            }
        }
    }
}
