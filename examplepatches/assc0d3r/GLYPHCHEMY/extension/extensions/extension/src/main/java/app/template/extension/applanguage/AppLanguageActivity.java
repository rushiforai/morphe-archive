package app.template.extension.applanguage;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodSubtype;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import app.template.extension.ui.GboardUi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Gboard settings screen "App keyboard language": every app with a launcher icon, and next to it
 * the keyboard language Gboard should switch to in that app (or "Default" to leave it alone). The
 * languages offered are the keyboards enabled in Gboard on this phone.
 *
 * Scrolling stays smooth because the icons are not loaded up front: each one is drawn once into a
 * small bitmap on a background thread, kept in a cache, and rows only ever draw plain bitmaps.
 */
public class AppLanguageActivity extends Activity {
    private static final class AppItem {
        String pkg;
        String label;
        ResolveInfo info;
    }

    private static final class Holder {
        ImageView icon;
        TextView name;
        TextView pkg;
        TextView choice;
        int kind = -1;
    }

    private final List<AppItem> allApps = new ArrayList<>();
    private final List<AppItem> shown = new ArrayList<>();
    private final List<String> optionTags = new ArrayList<>();
    private final List<String> optionNames = new ArrayList<>();
    private Map<String, String> chosen = new HashMap<>();
    private final ExecutorService iconPool = Executors.newFixedThreadPool(2);
    private final Set<String> pendingIcons = new HashSet<>();
    private LruCache<String, Bitmap> iconCache;
    private GboardUi ui;
    private int iconPx;
    private BaseAdapter adapter;
    private ListView listView;
    private boolean refreshPosted;
    private TextView status;
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        ui = GboardUi.begin(this);
        super.onCreate(savedInstanceState);
        setTitle("App keyboard language");
        ui.configureWindow();

        iconPx = ui.dp(40);
        iconCache = new LruCache<String, Bitmap>(8 * 1024 * 1024) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount();
            }
        };

        chosen = AppLanguageStore.read(this);
        loadOptions();

        LinearLayout root = ui.root("App keyboard language");

        root.addView(ui.hint("Pick the keyboard language Gboard switches to in each app. "
                + "\"Default\" leaves the keyboard as it is."), ui.wrapParams(0, 0));

        EditText search = ui.searchField("Search apps");
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                query = s.toString().trim().toLowerCase(Locale.ROOT);
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        root.addView(search, ui.wrapParams(0, 12));

        status = ui.hint("Loading apps...");
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, ui.dp(24), 0, ui.dp(24));
        root.addView(status, ui.wrapParams(0, 0));

        ListView list = new ListView(this);
        listView = list;
        adapter = new AppAdapter();
        list.setAdapter(adapter);
        list.setDivider(new ColorDrawable(Color.TRANSPARENT));
        list.setDividerHeight(ui.dp(2));
        list.setSelector(new ColorDrawable(Color.TRANSPARENT));
        list.setVerticalScrollBarEnabled(false);
        list.setClipToPadding(false);
        list.setPadding(0, 0, 0, ui.dp(24));
        list.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < shown.size()) {
                chooseLanguage(shown.get(position));
            }
        });
        root.addView(list, ui.fillParams());

        ui.applySystemBarInsets(root, true);
        setContentView(root);
        loadApps();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        iconPool.shutdownNow();
    }

    private void loadOptions() {
        Set<String> seen = new HashSet<>();
        for (InputMethodSubtype subtype : KeyboardLanguages.enabledKeyboards(this)) {
            String tag = KeyboardLanguages.tagOf(subtype);
            if (seen.add(tag.toLowerCase(Locale.ROOT))) {
                optionTags.add(tag);
                optionNames.add(languageName(tag));
            }
        }
    }

    private static String languageName(String tag) {
        String name = Locale.forLanguageTag(tag).getDisplayName();
        return name == null || name.isEmpty() ? tag : name;
    }

    /** Loads only names; icons are loaded lazily, row by row, while the list is shown. */
    private void loadApps() {
        new Thread(() -> {
            List<AppItem> found = new ArrayList<>();
            try {
                PackageManager pm = getPackageManager();
                Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
                Set<String> seen = new HashSet<>();
                for (ResolveInfo info : pm.queryIntentActivities(launcher, 0)) {
                    String pkg = info.activityInfo.packageName;
                    if (pkg.equals(getPackageName()) || !seen.add(pkg)) {
                        continue;
                    }
                    AppItem item = new AppItem();
                    item.pkg = pkg;
                    CharSequence label = info.loadLabel(pm);
                    item.label = label == null ? pkg : label.toString();
                    item.info = info;
                    found.add(item);
                }
            } catch (Throwable ignored) {
                // Show whatever was found.
            }
            runOnUiThread(() -> {
                if (isDestroyed()) {
                    return;
                }
                allApps.clear();
                allApps.addAll(found);
                status.setVisibility(View.GONE);
                applyFilter();
            });
        }).start();
    }

    private void applyFilter() {
        shown.clear();
        for (AppItem item : allApps) {
            if (query.isEmpty() || item.label.toLowerCase(Locale.ROOT).contains(query)
                    || item.pkg.toLowerCase(Locale.ROOT).contains(query)) {
                shown.add(item);
            }
        }
        Collections.sort(shown, new Comparator<AppItem>() {
            @Override
            public int compare(AppItem a, AppItem b) {
                boolean ca = chosen.containsKey(a.pkg);
                boolean cb = chosen.containsKey(b.pkg);
                if (ca != cb) {
                    return ca ? -1 : 1;
                }
                return a.label.compareToIgnoreCase(b.label);
            }
        });
        adapter.notifyDataSetChanged();
    }

    private void chooseLanguage(AppItem item) {
        String[] names = new String[optionNames.size() + 1];
        names[0] = "Default";
        for (int i = 0; i < optionNames.size(); i++) {
            names[i + 1] = optionNames.get(i);
        }
        int checked = 0;
        String current = chosen.get(item.pkg);
        if (current != null) {
            for (int i = 0; i < optionTags.size(); i++) {
                if (optionTags.get(i).equalsIgnoreCase(current)) {
                    checked = i + 1;
                    break;
                }
            }
        }
        AlertDialog dialog = new AlertDialog.Builder(this, ui.dialogTheme())
                .setTitle(item.label)
                .setSingleChoiceItems(names, checked, (d, which) -> {
                    if (which == 0) {
                        chosen.remove(item.pkg);
                    } else {
                        chosen.put(item.pkg, optionTags.get(which - 1));
                    }
                    AppLanguageStore.write(this, chosen);
                    d.dismiss();
                    applyFilter();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        dialog.show();
        ui.styleDialog(dialog);
    }

    private String choiceLabel(String pkg) {
        String tag = chosen.get(pkg);
        if (tag == null) {
            return "Default";
        }
        for (int i = 0; i < optionTags.size(); i++) {
            if (optionTags.get(i).equalsIgnoreCase(tag)) {
                return optionNames.get(i);
            }
        }
        return languageName(tag);
    }

    // ---- Icons ----

    private Bitmap renderIcon(AppItem item) {
        Drawable drawable = item.info.loadIcon(getPackageManager());
        Bitmap bitmap = Bitmap.createBitmap(iconPx, iconPx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, iconPx, iconPx);
        drawable.draw(canvas);
        return bitmap;
    }

    private void requestIcon(final AppItem item) {
        synchronized (pendingIcons) {
            if (!pendingIcons.add(item.pkg)) {
                return; // Already on its way.
            }
        }
        try {
            iconPool.execute(() -> {
                try {
                    iconCache.put(item.pkg, renderIcon(item));
                } catch (Throwable ignored) {
                    // Leave the placeholder.
                }
                synchronized (pendingIcons) {
                    pendingIcons.remove(item.pkg);
                }
                runOnUiThread(this::scheduleRefresh);
            });
        } catch (Throwable ignored) {
            // The activity is closing.
        }
    }

    /** Several icons usually arrive together: refresh the visible rows once, not once per icon. */
    private void scheduleRefresh() {
        if (isDestroyed() || refreshPosted) {
            return;
        }
        refreshPosted = true;
        listView.postDelayed(() -> {
            refreshPosted = false;
            if (!isDestroyed()) {
                adapter.notifyDataSetChanged();
            }
        }, 60);
    }

    // ---- List ----

    private final class AppAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return shown.size();
        }

        @Override
        public Object getItem(int position) {
            return shown.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        private View createRow(Holder holder) {
            LinearLayout row = new LinearLayout(AppLanguageActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(ui.dp(72));
            row.setPaddingRelative(ui.dp(16), ui.dp(10), ui.dp(20), ui.dp(10));

            holder.icon = new ImageView(AppLanguageActivity.this);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                    ui.dp(40), ui.dp(40));
            iconParams.setMarginEnd(ui.dp(16));
            row.addView(holder.icon, iconParams);

            LinearLayout texts = new LinearLayout(AppLanguageActivity.this);
            texts.setOrientation(LinearLayout.VERTICAL);
            holder.name = ui.text("", 16, ui.textPrimary);
            GboardUi.ellipsize(holder.name);
            holder.pkg = ui.text("", 12, ui.textSecondary);
            GboardUi.ellipsize(holder.pkg);
            texts.addView(holder.name);
            texts.addView(holder.pkg);
            row.addView(texts, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            holder.choice = ui.text("", 14, ui.textSecondary);
            GboardUi.ellipsize(holder.choice);
            holder.choice.setMaxWidth(ui.dp(140));
            holder.choice.setPaddingRelative(ui.dp(12), 0, 0, 0);
            row.addView(holder.choice);

            row.setTag(holder);
            return row;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Holder holder;
            View row;
            if (convertView != null && convertView.getTag() instanceof Holder) {
                row = convertView;
                holder = (Holder) convertView.getTag();
            } else {
                holder = new Holder();
                row = createRow(holder);
            }

            int count = shown.size();
            int kind = count == 1 ? GboardUi.KIND_SINGLE
                    : position == 0 ? GboardUi.KIND_TOP
                    : position == count - 1 ? GboardUi.KIND_BOTTOM : GboardUi.KIND_MIDDLE;
            if (holder.kind != kind) {
                row.setBackground(ui.rowBackground(kind));
                holder.kind = kind;
            }

            AppItem item = shown.get(position);
            holder.name.setText(item.label);
            holder.pkg.setText(item.pkg);
            boolean isChosen = chosen.containsKey(item.pkg);
            holder.choice.setText(choiceLabel(item.pkg));
            holder.choice.setTextColor(isChosen ? ui.accent : ui.textSecondary);

            Bitmap cached = iconCache.get(item.pkg);
            if (cached != null) {
                holder.icon.setImageBitmap(cached);
            } else {
                holder.icon.setImageDrawable(null);
                requestIcon(item);
            }
            return row;
        }
    }
}
