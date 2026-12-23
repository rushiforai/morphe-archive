package app.template.extension.downloads;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.util.WeakHashMap;

/** Bound only to Opera's interactive save sheet. No cookies or request headers are read. */
public final class ExternalDownload {
    private static final String STORE = "vogelkop.downloads";
    private static final WeakHashMap<Object, Boolean> profiles = new WeakHashMap<>();
    private static final WeakHashMap<Object, ExternalDownload> sheets = new WeakHashMap<>();
    private final Context app;
    private final String origin;
    private final String url;
    private boolean sent;

    private ExternalDownload(Context context, String origin, String url) {
        this.app = context.getApplicationContext();
        this.origin = origin;
        this.url = url;
    }

    public static synchronized void profile(Object observer, boolean offRecord) {
        profiles.put(observer, !offRecord);
    }

    private SharedPreferences prefs() {
        return app.getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    private static String label(String pkg) {
        if (DownloadPolicy.ADM.equals(pkg)) return "ADM";
        if (DownloadPolicy.ONE_DM.equals(pkg)) return "1DM";
        return "Opera";
    }

    private void update(Button button) {
        button.setText("Download with " + label(prefs().getString(origin, "")) + "  ▾");
    }

    private void configure(Button button) {
        String[] ids = {"", DownloadPolicy.ADM, DownloadPolicy.ONE_DM};
        new AlertDialog.Builder(button.getContext())
            .setTitle("Downloads from " + origin)
            .setItems(new String[]{"Opera (default)", "ADM", "1DM"}, (d, i) -> {
                if (i == 0) {
                    prefs().edit().remove(origin).apply();
                    update(button);
                    return;
                }
                new AlertDialog.Builder(button.getContext())
                    .setTitle("Always use " + label(ids[i]) + " for " + origin + "?")
                    .setMessage((DownloadPolicy.ONE_DM.equals(ids[i])
                        ? "Open 1DM and finish setup first. Otherwise it may lose this link.\n\n" : "")
                        + "Only enable for public files. This shares direct links and filenames when you confirm a download. Even links without a query can contain personal information. No cookies or login headers are sent.")
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton("Remember", (dialog, which) -> {
                        prefs().edit().putString(origin, ids[i]).apply();
                        update(button);
                    }).show();
            })
            .setNeutralButton("Reset all sites", (d, i) -> {
                prefs().edit().clear().apply();
                update(button);
            }).show();
    }

    private static LinearLayout column(View v) {
        if (v instanceof LinearLayout && ((LinearLayout)v).getOrientation() == LinearLayout.VERTICAL)
            return (LinearLayout)v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup)v;
            for (int i = 0; i < g.getChildCount(); i++) {
                LinearLayout candidate = column(g.getChildAt(i));
                if (candidate != null) return candidate;
            }
        }
        return null;
    }

    public static synchronized void bind(Object sheet, View root, Object observer, String url) {
        sheets.remove(sheet);
        if (root == null || !Boolean.TRUE.equals(profiles.get(observer))) return;
        String origin = DownloadPolicy.origin(url);
        if (origin == null) return;
        try {
            LinearLayout parent = column(root);
            if (parent == null) return;
            ExternalDownload state = new ExternalDownload(root.getContext(), origin, url);
            Button button = new Button(root.getContext());
            button.setAllCaps(false);
            state.update(button);
            button.setOnClickListener(v -> state.configure(button));
            parent.addView(button, 0, new LinearLayout.LayoutParams(-1, -2));
            sheets.put(sheet, state);
        } catch (RuntimeException unavailable) {
            // Keep the built-in flow when the target UI cannot host the preference.
        }
    }

    public static synchronized boolean handoff(Object sheet, String filename) {
        ExternalDownload state = sheets.get(sheet);
        if (state == null) return false;
        if (state.sent) return true;
        try {
            String pkg = state.prefs().getString(state.origin, "");
            if (!DownloadPolicy.supported(pkg)) return false;
            Intent send = new Intent(Intent.ACTION_SEND).setPackage(pkg)
                .setType("text/plain").putExtra(Intent.EXTRA_TEXT, state.url)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            String title = DownloadPolicy.title(filename);
            if (title != null) send.putExtra(Intent.EXTRA_TITLE, title);
            // 1DM also advertises its browser for text/plain.
            if (DownloadPolicy.ONE_DM.equals(pkg)) {
                send.setClassName(pkg, "idm.internet.download.manager.UrlHandlerDownloader");
            }
            try {
                state.app.startActivity(send);
            } catch (ActivityNotFoundException missingAlias) {
                if (send.getComponent() == null) throw missingAlias;
                state.app.startActivity(send.setComponent(null).setPackage(pkg));
            }
            state.sent = true;
            return true;
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            Toast.makeText(state.app, "Download manager unavailable. Using Opera.", Toast.LENGTH_SHORT).show();
            return false;
        } catch (RuntimeException failed) {
            return false;
        }
    }
}
