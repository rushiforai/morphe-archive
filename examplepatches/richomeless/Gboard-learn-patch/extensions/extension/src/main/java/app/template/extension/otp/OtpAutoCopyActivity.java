package app.template.extension.otp;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Gboard settings screen "OTP auto copy": every app with a launcher icon and a switch. Gboard
 * copies the verification code from the notifications of the apps that are switched on.
 * The first group shows whether Gboard has notification access and opens the system screen for it.
 *
 * Apps that were on when the screen opened are listed first; switching an app does not move it,
 * so the list never jumps under your finger. Icons are loaded lazily on a background thread, like
 * in the "App keyboard language" screen.
 */
public class OtpAutoCopyActivity extends Activity {
    private static final class AppItem {
        String pkg;
        String label;
        ResolveInfo info;
    }

    private static final class Holder {
        ImageView icon;
        TextView name;
        TextView pkg;
        GboardUi.M3Switch toggle;
        int kind = -1;
        String boundPkg;
    }

    private final List<AppItem> allApps = new ArrayList<>();
    private final List<AppItem> shown = new ArrayList<>();
    private Set<String> allowed = new HashSet<>();
    /** The apps that were on when the screen opened: they are listed first. */
    private Set<String> onTop = new HashSet<>();
    private final ExecutorService iconPool = Executors.newFixedThreadPool(2);
    private final Set<String> pendingIcons = new HashSet<>();
    private LruCache<String, Bitmap> iconCache;
    private GboardUi ui;
    private int iconPx;
    private BaseAdapter adapter;
    private ListView listView;
    private boolean refreshPosted;
    private TextView status;
    private TextView accessSummary;
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ui = GboardUi.begin(this);
        super.onCreate(savedInstanceState);
        setTitle("OTP auto copy");
        ui.configureWindow();

        iconPx = ui.dp(40);
        iconCache = new LruCache<String, Bitmap>(8 * 1024 * 1024) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount();
            }
        };

        allowed = new HashSet<>(OtpStore.read(this));
        onTop = new HashSet<>(allowed);

        LinearLayout root = ui.root("OTP auto copy");
        LinearLayout header = ui.listHeader();

        header.addView(ui.hint("Gboard copies the verification code from the notifications of the "
                + "apps you switch on below. Changes apply at once."));

        header.addView(ui.sectionHeader("Notification access"));
        LinearLayout accessRow = ui.row(GboardUi.ICON_NONE, "Allow Gboard to read notifications",
                "Checking...");
        accessRow.setBackground(ui.rowBackground(GboardUi.KIND_SINGLE));
        accessRow.setOnClickListener(v -> openAccessSettings());
        accessSummary = findSummary(accessRow);
        header.addView(accessRow, ui.headerParams(0, 0));

        header.addView(ui.sectionHeader("Apps"));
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
        header.addView(search, ui.headerParams(0, 12));

        status = ui.hint("Loading apps...");
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, ui.dp(24), 0, ui.dp(24));
        header.addView(status);

        ListView list = new ListView(this);
        listView = list;
        ui.attachList(root, list, header);
        adapter = new AppAdapter();
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            int index = position - list.getHeaderViewsCount();
            if (index >= 0 && index < shown.size()) {
                toggle(shown.get(index));
            }
        });

        setContentView(root);
        loadApps();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAccess();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        iconPool.shutdownNow();
    }

    // ---- Notification access ----

    /** The summary line of a row made by GboardUi.row without an icon. */
    private static TextView findSummary(LinearLayout row) {
        View first = row.getChildAt(0);
        if (first instanceof LinearLayout) {
            View second = ((LinearLayout) first).getChildAt(1);
            if (second instanceof TextView) {
                return (TextView) second;
            }
        }
        return null;
    }

    private boolean accessGranted() {
        try {
            if (Build.VERSION.SDK_INT >= 27) {
                NotificationManager manager = getSystemService(NotificationManager.class);
                return manager != null && manager.isNotificationListenerAccessGranted(
                        new ComponentName(this, OtpNotificationListener.class));
            }
            String enabled = Settings.Secure.getString(
                    getContentResolver(), "enabled_notification_listeners");
            return enabled != null && enabled.contains(getPackageName());
        } catch (Throwable t) {
            return false;
        }
    }

    private void refreshAccess() {
        if (accessSummary == null) {
            return;
        }
        boolean granted = accessGranted();
        accessSummary.setText(granted
                ? "Allowed. Codes are copied from the apps that are switched on."
                : "Not allowed yet. Tap to allow it. If Android says \"Restricted setting\", open "
                + "Gboard's App info, tap the three dots and choose Allow restricted settings.");
        accessSummary.setTextColor(granted ? ui.textSecondary : ui.accent);
    }

    private void openAccessSettings() {
        try {
            Intent intent;
            if (Build.VERSION.SDK_INT >= 30) {
                intent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS);
                intent.putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                        new ComponentName(this, OtpNotificationListener.class).flattenToString());
            } else {
                intent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
            }
            startActivity(intent);
        } catch (Throwable t) {
            try {
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
            } catch (Throwable ignored) {
                // No settings screen to open.
            }
        }
    }

    // ---- Apps ----

    private void toggle(AppItem item) {
        if (!allowed.remove(item.pkg)) {
            allowed.add(item.pkg);
        }
        OtpStore.write(this, allowed);
        adapter.notifyDataSetChanged();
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
                boolean ca = onTop.contains(a.pkg);
                boolean cb = onTop.contains(b.pkg);
                if (ca != cb) {
                    return ca ? -1 : 1;
                }
                return a.label.compareToIgnoreCase(b.label);
            }
        });
        adapter.notifyDataSetChanged();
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
            LinearLayout row = new LinearLayout(OtpAutoCopyActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(ui.dp(64));
            row.setPaddingRelative(ui.dp(16), ui.dp(12), ui.dp(16), ui.dp(12));

            holder.icon = new ImageView(OtpAutoCopyActivity.this);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                    ui.dp(40), ui.dp(40));
            iconParams.setMarginEnd(ui.dp(16));
            row.addView(holder.icon, iconParams);

            LinearLayout texts = new LinearLayout(OtpAutoCopyActivity.this);
            texts.setOrientation(LinearLayout.VERTICAL);
            holder.name = ui.text("", 16, ui.textPrimary);
            GboardUi.ellipsize(holder.name);
            holder.pkg = ui.text("", 12, ui.textSecondary);
            GboardUi.ellipsize(holder.pkg);
            texts.addView(holder.name);
            texts.addView(holder.pkg);
            row.addView(texts, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            holder.toggle = ui.switchView(false);
            LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            switchParams.setMarginStart(ui.dp(12));
            row.addView(holder.toggle, switchParams);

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
            boolean on = allowed.contains(item.pkg);
            // Animate only when this very row flips; a recycled row just shows its state.
            boolean sameApp = item.pkg.equals(holder.boundPkg);
            holder.toggle.setChecked(on, sameApp && holder.toggle.isChecked() != on);
            holder.boundPkg = item.pkg;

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
