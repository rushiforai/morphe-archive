package app.frostedglass.extension.network;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import app.frostedglass.extension.hub.UniversalHub;

/**
 * In-app Network Inspector & 1-Tap Domain Blocker (#10):
 * - Installs a lightweight ProxySelector wrapper that logs outgoing hosts from OkHttp,
 *   HttpURLConnection, Retrofit, Glide, Volley, etc. (even in obfuscated apps).
 * - Blocks user-selected domains instantly via a local dead-end proxy (127.0.0.1:1).
 * - Registers its own "Network" tab in UniversalHub with 1-tap Block/Unblock per host.
 */
public final class NetworkInspectorManager {

    private static final String PREFS = "network_inspector_prefs";
    private static final String KEY_BLOCK_ENABLED = "block_enabled";
    private static final String KEY_BLOCKED_DOMAINS = "blocked_domains";
    private static final int MAX_LOGGED_HOSTS = 150;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final Object LOCK = new Object();
    private static final LinkedHashMap<String, HostStats> HOST_LOG = new LinkedHashMap<>();
    private static volatile Set<String> blockedDomains = new HashSet<>();
    private static volatile boolean blockingEnabled = true;

    private static final List<Proxy> BLOCK_PROXY_LIST = Collections.singletonList(
            new Proxy(Proxy.Type.HTTP, InetSocketAddress.createUnresolved("127.0.0.1", 1))
    );

    private NetworkInspectorManager() {
    }

    public static void install(Application app) {
        if (app == null || !INSTALLED.compareAndSet(false, true)) {
            return;
        }

        loadPrefs(app);
        installProxySelector();

        UniversalHub.ensureInstalled(app);
        UniversalHub.registerTab(new UniversalHub.TabProvider() {
            @Override
            public String getTabTitle() {
                return "Network";
            }

            @Override
            public int getOrder() {
                return 40;
            }

            @Override
            public View createContentView(Activity activity, Runnable refreshHub) {
                return buildNetworkTab(activity, refreshHub);
            }
        });
    }

    private static void installProxySelector() {
        try {
            final ProxySelector original = ProxySelector.getDefault();
            ProxySelector.setDefault(new ProxySelector() {
                @Override
                public List<Proxy> select(URI uri) {
                    try {
                        if (uri != null) {
                            String host = uri.getHost();
                            if (host != null && !host.isEmpty()) {
                                String lower = host.toLowerCase(Locale.US);
                                boolean blocked = blockingEnabled && isDomainBlocked(lower);
                                recordHost(lower, blocked);
                                if (blocked) {
                                    return BLOCK_PROXY_LIST;
                                }
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                    if (original != null) {
                        return original.select(uri);
                    }
                    return Collections.singletonList(Proxy.NO_PROXY);
                }

                @Override
                public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                    if (original != null) {
                        try {
                            original.connectFailed(uri, sa, ioe);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void recordHost(String host, boolean wasBlocked) {
        synchronized (LOCK) {
            HostStats stats = HOST_LOG.remove(host);
            if (stats == null) {
                stats = new HostStats(host);
            }
            stats.hits++;
            if (wasBlocked) {
                stats.blockedHits++;
            }
            HOST_LOG.put(host, stats);
            if (HOST_LOG.size() > MAX_LOGGED_HOSTS) {
                String oldest = HOST_LOG.keySet().iterator().next();
                HOST_LOG.remove(oldest);
            }
        }
    }

    private static boolean isDomainBlocked(String lowerHost) {
        Set<String> set = blockedDomains;
        if (set.isEmpty()) {
            return false;
        }
        if (set.contains(lowerHost)) {
            return true;
        }
        int dot = lowerHost.indexOf('.');
        while (dot != -1 && dot + 1 < lowerHost.length()) {
            if (set.contains(lowerHost.substring(dot + 1))) {
                return true;
            }
            dot = lowerHost.indexOf('.', dot + 1);
        }
        return false;
    }

    private static void loadPrefs(Context ctx) {
        SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        blockingEnabled = sp.getBoolean(KEY_BLOCK_ENABLED, true);
        Set<String> saved = sp.getStringSet(KEY_BLOCKED_DOMAINS, null);
        blockedDomains = saved != null ? new HashSet<>(saved) : new HashSet<>();
    }

    private static void saveBlockedDomains(Context ctx, Set<String> updated) {
        blockedDomains = new HashSet<>(updated);
        ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putStringSet(KEY_BLOCKED_DOMAINS, new HashSet<>(updated))
                .apply();
    }

    private static void setBlockingEnabled(Context ctx, boolean enabled) {
        blockingEnabled = enabled;
        ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_BLOCK_ENABLED, enabled)
                .apply();
    }

    private static View buildNetworkTab(Activity activity, Runnable refreshHub) {
        float density = activity.getResources().getDisplayMetrics().density;
        int gap = Math.round(8f * density);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        Switch blockSwitch = new Switch(activity);
        blockSwitch.setText("Enable custom domain blocker");
        blockSwitch.setChecked(blockingEnabled);
        blockSwitch.setPadding(0, gap / 2, 0, gap);
        blockSwitch.setOnCheckedChangeListener((b, checked) -> setBlockingEnabled(activity, checked));
        root.addView(blockSwitch);

        // Manual domain entry row
        LinearLayout addRow = new LinearLayout(activity);
        addRow.setOrientation(LinearLayout.HORIZONTAL);
        addRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText input = new EditText(activity);
        input.setHint("Block domain (e.g. ads.example.com)");
        input.setSingleLine(true);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        input.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        addRow.addView(input);

        Button addBtn = new Button(activity);
        addBtn.setText("Block");
        addBtn.setAllCaps(false);
        addBtn.setOnClickListener(v -> {
            String raw = input.getText().toString().trim().toLowerCase(Locale.US);
            raw = raw.replaceFirst("^https?://", "").replaceFirst("/.*$", "");
            if (raw.contains(".") && raw.length() >= 3) {
                Set<String> next = new HashSet<>(blockedDomains);
                next.add(raw);
                saveBlockedDomains(activity, next);
                Toast.makeText(activity, "Blocked " + raw, Toast.LENGTH_SHORT).show();
                refreshHub.run();
            }
        });
        addRow.addView(addBtn);
        root.addView(addRow);

        // Toolbar row: Refresh + Clear
        LinearLayout actionsRow = new LinearLayout(activity);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setPadding(0, gap / 2, 0, gap);

        Button refreshBtn = new Button(activity);
        refreshBtn.setText("Refresh");
        refreshBtn.setAllCaps(false);
        refreshBtn.setOnClickListener(v -> refreshHub.run());
        actionsRow.addView(refreshBtn);

        Button clearBtn = new Button(activity);
        clearBtn.setText("Clear Log");
        clearBtn.setAllCaps(false);
        clearBtn.setOnClickListener(v -> {
            synchronized (LOCK) {
                HOST_LOG.clear();
            }
            refreshHub.run();
        });
        actionsRow.addView(clearBtn);
        root.addView(actionsRow);

        // Show custom blocked domains count
        TextView summary = new TextView(activity);
        List<HostStats> entries;
        synchronized (LOCK) {
            entries = new ArrayList<>(HOST_LOG.values());
        }
        Collections.reverse(entries); // most recent first
        summary.setText("Contacted hosts (" + entries.size() + ")  \u2022  Blocked rules: " + blockedDomains.size());
        summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        summary.setAlpha(0.8f);
        summary.setPadding(0, 0, 0, gap);
        root.addView(summary);

        if (entries.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText("No outgoing HTTP hosts logged yet. Use the app for a moment, then tap Refresh.");
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            empty.setAlpha(0.7f);
            root.addView(empty);
        } else {
            for (HostStats stat : entries) {
                boolean isBlocked = isDomainBlocked(stat.host);
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(0, Math.round(3f * density), 0, Math.round(3f * density));

                TextView hostText = new TextView(activity);
                String label = stat.host + " (" + stat.hits + ")";
                if (isBlocked) {
                    label = "\uD83D\uDEAB " + label;
                }
                hostText.setText(label);
                hostText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                hostText.setTextColor(isBlocked ? 0xFFFF8A80 : Color.WHITE);
                hostText.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(hostText);

                Button toggleBtn = new Button(activity);
                toggleBtn.setText(isBlocked ? "Unblock" : "Block");
                toggleBtn.setAllCaps(false);
                toggleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                toggleBtn.setOnClickListener(v -> {
                    Set<String> next = new HashSet<>(blockedDomains);
                    if (isBlocked) {
                        next.remove(stat.host);
                    } else {
                        next.add(stat.host);
                    }
                    saveBlockedDomains(activity, next);
                    refreshHub.run();
                });
                row.addView(toggleBtn);
                root.addView(row);
            }
        }

        // Also list any manually blocked domains not currently in the recent log
        for (String blocked : new ArrayList<>(blockedDomains)) {
            boolean inLog = false;
            for (HostStats s : entries) {
                if (s.host.equals(blocked)) {
                    inLog = true;
                    break;
                }
            }
            if (!inLog) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                TextView tv = new TextView(activity);
                tv.setText("\uD83D\uDEAB " + blocked + " (saved rule)");
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                tv.setTextColor(0xFFFF8A80);
                tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(tv);

                Button unblockBtn = new Button(activity);
                unblockBtn.setText("Unblock");
                unblockBtn.setAllCaps(false);
                unblockBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                unblockBtn.setOnClickListener(v -> {
                    Set<String> next = new HashSet<>(blockedDomains);
                    next.remove(blocked);
                    saveBlockedDomains(activity, next);
                    refreshHub.run();
                });
                row.addView(unblockBtn);
                root.addView(row);
            }
        }

        return root;
    }

    private static final class HostStats {
        final String host;
        int hits;
        int blockedHits;

        HostStats(String host) {
            this.host = host;
        }
    }
}
