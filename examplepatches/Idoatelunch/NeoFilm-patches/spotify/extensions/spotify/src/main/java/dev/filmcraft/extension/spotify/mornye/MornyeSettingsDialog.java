package dev.filmcraft.extension.spotify.mornye;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * In-app Spotify-styled dialog providing Queue/Progress, BYO Mornye Provider Registries
 * & Extensions, and Downloader Settings without requiring extra AndroidManifest activities.
 */
public final class MornyeSettingsDialog {
    private static final int BG = Color.parseColor("#121212");
    private static final int CARD = Color.parseColor("#1E1E1E");
    private static final int PILL = Color.parseColor("#2E2E2E");
    private static final int ACCENT = Color.parseColor("#1DB954");
    private static final int TEXT = Color.parseColor("#FFFFFF");
    private static final int MUTED = Color.parseColor("#B3B3B3");
    private static final int DANGER = Color.parseColor("#E5534B");

    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "FilmCraftMornye-UI");
        t.setDaemon(true);
        return t;
    });

    private final Activity activity;
    private final Context ctx;
    private final MornyeDownloadManager manager;
    private final Handler main = new Handler(Looper.getMainLooper());
    private int activeTab = 0;
    private LinearLayout contentContainer;
    private LinearLayout queueRoot;
    private LinearLayout queueListContainer;
    private LinearLayout queueEmptyCard;
    private final java.util.Map<String, JobRowViews> jobRows = new java.util.HashMap<>();
    private final List<String> renderedJobIds = new ArrayList<>();
    private final Button[] tabButtons = new Button[3];
    private final Runnable queueListener = () -> {
        if (activeTab == 0 && contentContainer != null) updateQueue();
    };

    private static final class JobRowViews {
        final LinearLayout card;
        final TextView title;
        final TextView meta;
        final TextView status;
        final ProgressBar progressBar;
        final TextView error;
        final TextView output;
        final LinearLayout actions;
        String lastTitle = "";
        String lastMeta = "";
        String lastStatus = "";
        int lastStatusColor;
        int lastProgress = -1;
        boolean lastIndeterminate;
        boolean lastShowProgress;
        String lastError = "";
        String lastOutput = "";
        String lastActionKey = "";

        JobRowViews(LinearLayout card, TextView title, TextView meta, TextView status,
                    ProgressBar progressBar, TextView error, TextView output, LinearLayout actions) {
            this.card = card;
            this.title = title;
            this.meta = meta;
            this.status = status;
            this.progressBar = progressBar;
            this.error = error;
            this.output = output;
            this.actions = actions;
        }
    }

    private MornyeSettingsDialog(Activity activity) {
        this.activity = activity;
        this.ctx = activity.getApplicationContext();
        this.manager = MornyeDownloadManager.get(ctx);
    }

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        new MornyeSettingsDialog(activity).open();
    }

    private void open() {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(14), dp(16), dp(12));

        TextView header = text("SongCraft Mornye", 20, TEXT, true);
        root.addView(header);
        TextView sub = text("On-device Mornye downloader · bring your own extension registries", 12, MUTED, false);
        sub.setPadding(0, dp(2), 0, dp(8));
        root.addView(sub);

        Button guideBtn = pillButton("Instructions (Recommended)", CARD, ACCENT, v -> MornyeAppHooks.openInstructions(activity));
        GradientDrawable guideBg = roundRect(CARD, 18);
        guideBg.setStroke(dp(1), ACCENT);
        guideBtn.setBackground(guideBg);
        guideBtn.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.bottomMargin = dp(10);
        guideBtn.setLayoutParams(glp);
        root.addView(guideBtn);

        LinearLayout tabs = new LinearLayout(activity);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        String[] labels = { "Queue", "Providers", "Settings" };
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            Button b = new Button(activity);
            b.setText(labels[i]);
            b.setAllCaps(false);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
            lp.setMargins(i == 0 ? 0 : dp(4), 0, i == 2 ? 0 : dp(4), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> selectTab(idx));
            tabButtons[i] = b;
            tabs.addView(b);
        }
        root.addView(tabs);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(420));
        slp.topMargin = dp(10);
        scroll.setLayoutParams(slp);

        contentContainer = new LinearLayout(activity);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(contentContainer);
        root.addView(scroll);

        AlertDialog dialog = new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                .setView(root)
                .setPositiveButton("Close", null)
                .create();
        dialog.setOnDismissListener(d -> manager.removeListener(queueListener));
        manager.addListener(queueListener);
        selectTab(0);
        dialog.show();
    }

    private void selectTab(int idx) {
        activeTab = idx;
        for (int i = 0; i < tabButtons.length; i++) {
            Button b = tabButtons[i];
            if (b == null) continue;
            b.setBackground(roundRect(i == idx ? ACCENT : CARD, 18));
            b.setTextColor(i == idx ? Color.BLACK : TEXT);
        }
        if (idx == 0) renderQueue();
        else if (idx == 1) renderProviders();
        else renderSettings();
    }

    private void renderQueue() {
        contentContainer.removeAllViews();
        if (queueRoot == null) {
            queueRoot = new LinearLayout(activity);
            queueRoot.setOrientation(LinearLayout.VERTICAL);

            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.addView(pillButton("+ Manual Track", ACCENT, Color.BLACK, v -> promptManualTrack()));
            actions.addView(spacerW(6));
            actions.addView(pillButton("Cancel All", PILL, TEXT, v -> manager.cancelAll()));
            actions.addView(spacerW(6));
            actions.addView(pillButton("Clear Done", PILL, TEXT, v -> manager.clearCompleted()));
            queueRoot.addView(actions);
            queueRoot.addView(spacerH(10));

            queueEmptyCard = card();
            queueEmptyCard.addView(text("No downloads queued yet.", 14, TEXT, true));
            queueEmptyCard.addView(text("Open any track, album, or playlist menu in Spotify and tap \"Download with Mornye\", or use \"+ Manual Track\" above.", 12, MUTED, false));
            queueRoot.addView(queueEmptyCard);

            queueListContainer = new LinearLayout(activity);
            queueListContainer.setOrientation(LinearLayout.VERTICAL);
            queueRoot.addView(queueListContainer);
        }
        contentContainer.addView(queueRoot);
        updateQueue();
    }

    private void updateQueue() {
        if (queueListContainer == null || queueEmptyCard == null) return;
        List<MornyeModels.DownloadJob> list = manager.snapshotJobs();
        if (list.isEmpty()) {
            queueEmptyCard.setVisibility(View.VISIBLE);
            if (queueListContainer.getChildCount() > 0) queueListContainer.removeAllViews();
            renderedJobIds.clear();
            jobRows.clear();
            return;
        }
        queueEmptyCard.setVisibility(View.GONE);

        List<String> nextIds = new ArrayList<>(list.size());
        java.util.Set<String> keep = new java.util.HashSet<>(list.size() * 2);
        for (MornyeModels.DownloadJob job : list) {
            nextIds.add(job.id);
            keep.add(job.id);
        }
        if (!nextIds.equals(renderedJobIds)) {
            queueListContainer.removeAllViews();
            jobRows.keySet().retainAll(keep);
            for (MornyeModels.DownloadJob job : list) {
                JobRowViews row = jobRows.get(job.id);
                if (row == null) {
                    row = createJobRow();
                    jobRows.put(job.id, row);
                }
                if (row.card.getParent() instanceof ViewGroup) {
                    ((ViewGroup) row.card.getParent()).removeView(row.card);
                }
                queueListContainer.addView(row.card);
            }
            renderedJobIds.clear();
            renderedJobIds.addAll(nextIds);
        }
        for (MornyeModels.DownloadJob job : list) {
            JobRowViews row = jobRows.get(job.id);
            if (row != null) bindJobRow(row, job);
        }
    }

    private JobRowViews createJobRow() {
        LinearLayout card = card();
        TextView title = text("", 14, TEXT, true);
        TextView meta = text("", 12, MUTED, false);
        TextView status = text("", 11, ACCENT, false);
        ProgressBar pb = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
        plp.topMargin = dp(6);
        plp.bottomMargin = dp(6);
        pb.setLayoutParams(plp);
        pb.setVisibility(View.GONE);
        TextView error = text("", 11, DANGER, false);
        error.setVisibility(View.GONE);
        TextView output = text("", 11, MUTED, false);
        output.setVisibility(View.GONE);
        LinearLayout row = new LinearLayout(activity);
        row.setPadding(0, dp(6), 0, 0);
        row.setVisibility(View.GONE);
        card.addView(title);
        card.addView(meta);
        card.addView(status);
        card.addView(pb);
        card.addView(error);
        card.addView(output);
        card.addView(row);
        return new JobRowViews(card, title, meta, status, pb, error, output, row);
    }

    private void bindJobRow(JobRowViews row, MornyeModels.DownloadJob job) {
        String title = job.track.displayTitle();
        if (!title.equals(row.lastTitle)) {
            row.title.setText(title);
            row.lastTitle = title;
        }
        String meta = job.track.artist
                + (job.track.album.isEmpty() ? "" : " · " + job.track.album)
                + (job.service.isEmpty() ? "" : " [" + job.service + "]");
        if (!meta.equals(row.lastMeta)) {
            row.meta.setText(meta);
            row.lastMeta = meta;
        }
        String statusLine = job.status.name()
                + (job.stage.isEmpty() ? "" : " (" + job.stage + ")")
                + (job.bytesTotal > 0 ? " · " + MornyeDownloadManager.formatBytes(job.bytesReceived)
                    + " / " + MornyeDownloadManager.formatBytes(job.bytesTotal) : "")
                + (job.bytesTotal <= 0 && job.bytesReceived > 0
                    ? " · " + MornyeDownloadManager.formatBytes(job.bytesReceived) : "")
                + (job.speedMbps > 0 ? String.format(Locale.US, " · %.2f MB/s", job.speedMbps) : "");
        int statusColor = job.status == MornyeModels.Status.FAILED ? DANGER : ACCENT;
        if (!statusLine.equals(row.lastStatus)) {
            row.status.setText(statusLine);
            row.lastStatus = statusLine;
        }
        if (statusColor != row.lastStatusColor) {
            row.status.setTextColor(statusColor);
            row.lastStatusColor = statusColor;
        }

        boolean showProgress = job.isActive();
        if (showProgress != row.lastShowProgress) {
            row.progressBar.setVisibility(showProgress ? View.VISIBLE : View.GONE);
            row.lastShowProgress = showProgress;
        }
        if (showProgress) {
            boolean indet = job.progress <= 0 && job.status != MornyeModels.Status.QUEUED;
            int pct = (int) Math.round(Math.max(0.0, Math.min(1.0, job.progress)) * 100.0);
            if (indet != row.lastIndeterminate) {
                row.progressBar.setIndeterminate(indet);
                row.lastIndeterminate = indet;
            }
            if (!indet && pct != row.lastProgress) {
                row.progressBar.setProgress(pct);
                row.lastProgress = pct;
            }
        }

        if (!job.error.equals(row.lastError)) {
            row.error.setText(job.error);
            row.error.setVisibility(job.error.isEmpty() ? View.GONE : View.VISIBLE);
            row.lastError = job.error;
        }
        String outText = job.outputPath.isEmpty() ? "" : "Saved: " + job.outputPath;
        if (!outText.equals(row.lastOutput)) {
            row.output.setText(outText);
            row.output.setVisibility(outText.isEmpty() ? View.GONE : View.VISIBLE);
            row.lastOutput = outText;
        }

        String actionKey;
        if (job.isActive()) {
            actionKey = "cancel:" + job.id;
        } else if (job.status == MornyeModels.Status.FAILED
                && "verification_required".equalsIgnoreCase(job.errorType)
                && !job.service.isEmpty()) {
            actionKey = "verify:" + job.id + ":" + job.service;
        } else if (job.status == MornyeModels.Status.FAILED || job.status == MornyeModels.Status.CANCELLED) {
            actionKey = "retry:" + job.id;
        } else {
            actionKey = "none";
        }
        if (!actionKey.equals(row.lastActionKey)) {
            row.actions.removeAllViews();
            row.lastActionKey = actionKey;
            if (job.isActive()) {
                row.actions.addView(pillButton("Cancel", DANGER, TEXT, v -> manager.cancel(job.id)));
            } else if (actionKey.startsWith("verify:")) {
                String verifyService = job.service;
                String jobId = job.id;
                row.actions.addView(pillButton("Verify", ACCENT, Color.BLACK, v ->
                        MornyeVerificationDialog.show(activity, verifyService, (ok, msg) -> {
                            toast(msg);
                            if (ok) manager.markVerifiedAndRetry(jobId, verifyService);
                        })));
                row.actions.addView(spacerW(6));
                row.actions.addView(pillButton("Retry", PILL, TEXT, v -> manager.retry(jobId)));
            } else if (actionKey.startsWith("retry:")) {
                row.actions.addView(pillButton("Retry", ACCENT, Color.BLACK, v -> manager.retry(job.id)));
            }
            row.actions.setVisibility(row.actions.getChildCount() > 0 ? View.VISIBLE : View.GONE);
        }
    }

    private void renderProviders() {
        contentContainer.removeAllViews();

        LinearLayout engineCard = card();
        engineCard.addView(text("Mornye Rust Engine", 14, TEXT, true));
        TextView status = text("Checking native engine...", 12, MUTED, false);
        engineCard.addView(status);
        contentContainer.addView(engineCard);

        LinearLayout regCard = card();
        regCard.addView(text("Extension Registries (BYO)", 14, TEXT, true));
        regCard.addView(text("Add GitHub repo URLs or HTTPS registry.json links. Nothing is preinstalled.", 11, MUTED, false));
        List<String> regs = MornyeConfig.getRegistryUrls(ctx);
        for (String url : regs) {
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView tv = text(url, 11, TEXT, false);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(tv);
            row.addView(pillButton("Remove", DANGER, TEXT, v -> {
                List<String> next = new ArrayList<>(MornyeConfig.getRegistryUrls(ctx));
                next.remove(url);
                MornyeConfig.setRegistryUrls(ctx, next);
                manager.syncEngineSettings();
                renderProviders();
            }));
            regCard.addView(row);
        }
        LinearLayout regActions = new LinearLayout(activity);
        regActions.setPadding(0, dp(8), 0, 0);
        regActions.addView(pillButton("+ Add Registry", ACCENT, Color.BLACK, v -> promptAddRegistry()));
        regActions.addView(spacerW(6));
        regActions.addView(pillButton("Install Local File", PILL, TEXT, v -> promptInstallLocalPackage()));
        regCard.addView(regActions);
        LinearLayout regActions2 = new LinearLayout(activity);
        regActions2.setPadding(0, dp(6), 0, 0);
        regActions2.addView(pillButton("Refresh Catalog", PILL, TEXT, v -> loadCatalogInto(status)));
        regCard.addView(regActions2);
        contentContainer.addView(regCard);

        LinearLayout installedCard = card();
        installedCard.addView(text("Installed Extensions", 14, TEXT, true));
        TextView instHint = text("Loading...", 12, MUTED, false);
        installedCard.addView(instHint);
        contentContainer.addView(installedCard);

        IO.execute(() -> {
            boolean ok = manager.ensureEngineInitialized();
            String instRaw = ok ? MornyeNative.listInstalled() : "";
            main.post(() -> {
                if (activeTab != 1) return;
                if (!ok) {
                    status.setText("Error: " + manager.getLastEngineError());
                    status.setTextColor(DANGER);
                    instHint.setText("Native engine unavailable.");
                    return;
                }
                status.setText("Ready (Mornye v" + MornyeDownloadManager.MORNYE_COMPAT_VERSION + " · libfilmcraft_mornye.so)");
                status.setTextColor(ACCENT);
                populateInstalled(installedCard, instHint, instRaw);
            });
        });
    }

    private void populateInstalled(LinearLayout card, TextView hint, String rawJson) {
        try {
            JSONArray arr = parseExtensionArray(rawJson);
            if (arr.length() == 0) {
                hint.setText("No extensions installed yet. Add a Mornye registry or install a .mornye-ext / .sflx file.");
                return;
            }
            card.removeView(hint);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject ext = arr.getJSONObject(i);
                String id = ext.optString("name", ext.optString("id", ""));
                String display = ext.optString("display_name", id);
                String ver = ext.optString("version", "");
                boolean enabled = ext.optBoolean("enabled", true);
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(0, dp(6), 0, dp(6));
                row.addView(text(display + (ver.isEmpty() ? "" : " v" + ver), 13, TEXT, true));
                row.addView(text(id + (enabled ? " · enabled" : " · disabled"), 11, MUTED, false));
                LinearLayout btns = new LinearLayout(activity);
                btns.setPadding(0, dp(4), 0, 0);
                btns.addView(pillButton(enabled ? "Disable" : "Enable", PILL, TEXT, v -> IO.execute(() -> {
                    MornyeNative.setExtensionEnabled(id, !enabled);
                    main.post(this::renderProviders);
                })));
                btns.addView(spacerW(6));
                btns.addView(pillButton("Set First", PILL, ACCENT, v -> IO.execute(() -> {
                    List<String> prio = new ArrayList<>(MornyeConfig.getProviderPriority(ctx));
                    prio.remove(id);
                    prio.add(0, id);
                    MornyeConfig.setProviderPriority(ctx, prio);
                    MornyeNative.setProviderPriority("download", MornyeConfig.writeStringList(prio));
                    main.post(() -> {
                        toast("Priority: " + id + " first");
                        renderProviders();
                    });
                })));
                btns.addView(spacerW(6));
                btns.addView(pillButton("Remove", DANGER, TEXT, v -> IO.execute(() -> {
                    MornyeNative.removeExtension(id);
                    main.post(this::renderProviders);
                })));
                row.addView(btns);
                LinearLayout btns2 = new LinearLayout(activity);
                btns2.setPadding(0, dp(4), 0, 0);
                btns2.addView(pillButton("Configure", PILL, TEXT, v -> openExtensionSettings(id, display)));
                btns2.addView(spacerW(6));
                btns2.addView(pillButton("Verify", PILL, ACCENT, v ->
                        MornyeVerificationDialog.show(activity, id, (ok, msg) -> toast(msg))));
                btns2.addView(spacerW(6));
                btns2.addView(pillButton("Check", PILL, TEXT, v -> IO.execute(() -> {
                    String h = MornyeNative.checkExtensionHealth(id);
                    main.post(() -> toast(display + ": " + shortStatus(h)));
                })));
                row.addView(btns2);
                card.addView(row);
            }
        } catch (Exception e) {
            hint.setText("Could not parse installed list: " + e.getMessage());
        }
    }

    private void loadCatalogInto(TextView statusView) {
        statusView.setText("Refreshing registries...");
        statusView.setTextColor(MUTED);
        IO.execute(() -> {
            if (!manager.ensureEngineInitialized()) {
                String err = manager.getLastEngineError();
                main.post(() -> {
                    statusView.setText("Error: " + err);
                    statusView.setTextColor(DANGER);
                    toast("Engine init failed: " + err);
                });
                return;
            }
            MornyeNative.setRegistryUrls(MornyeConfig.writeStringList(MornyeConfig.getRegistryUrls(ctx)));
            String raw = MornyeNative.fetchCatalog(true);
            main.post(() -> showCatalogPicker(raw, statusView));
        });
    }

    private void showCatalogPicker(String rawJson, TextView statusView) {
        try {
            JSONObject obj = new JSONObject(rawJson);
            if (obj.has("ok") && !obj.optBoolean("ok", true)) {
                String err = obj.optString("error", "Catalog request failed");
                statusView.setText("Catalog error: " + err);
                statusView.setTextColor(DANGER);
                toast("Catalog error: " + err);
                return;
            }
            JSONArray sources = obj.optJSONArray("sources");
            StringBuilder sourceErrors = new StringBuilder();
            if (sources != null) {
                for (int i = 0; i < sources.length(); i++) {
                    JSONObject s = sources.optJSONObject(i);
                    if (s == null) continue;
                    String err = s.optString("error", "").trim();
                    if (!err.isEmpty()) {
                        if (sourceErrors.length() > 0) sourceErrors.append("; ");
                        sourceErrors.append(s.optString("name", s.optString("registry_url", "registry")))
                                .append(": ").append(err);
                    }
                }
            }
            JSONArray exts = obj.optJSONArray("extensions");
            if (exts == null || exts.length() == 0) {
                String msg = sourceErrors.length() > 0
                        ? "Registry error: " + sourceErrors
                        : "No extensions found in configured registries.";
                statusView.setText(msg);
                statusView.setTextColor(sourceErrors.length() > 0 ? DANGER : MUTED);
                toast(msg);
                return;
            }
            if (sourceErrors.length() > 0) {
                statusView.setText("Loaded " + exts.length() + " extensions (warnings: " + sourceErrors + ")");
                statusView.setTextColor(MUTED);
            } else {
                statusView.setText("Ready (" + exts.length() + " extensions available)");
                statusView.setTextColor(ACCENT);
            }
            String[] labels = new String[exts.length()];
            for (int i = 0; i < exts.length(); i++) {
                JSONObject e = exts.getJSONObject(i);
                labels[i] = e.optString("display_name", e.optString("id", "?"))
                        + " v" + e.optString("version", "")
                        + " (" + e.optString("registry_name", "") + ")";
            }
            new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                    .setTitle("Install from registry")
                    .setItems(labels, (d, which) -> {
                        try {
                            JSONObject e = exts.getJSONObject(which);
                            String id = e.optString("id", "");
                            String reg = e.optString("registry_url", "");
                            installFromRegistry(id, reg);
                        } catch (Exception ignored) {
                        }
                    })
                    .setNegativeButton("Close", null)
                    .show();
        } catch (Exception e) {
            statusView.setText("Catalog error: " + e.getMessage());
            statusView.setTextColor(DANGER);
            toast("Catalog error: " + e.getMessage());
        }
    }

    private void installFromRegistry(String id, String registryUrl) {
        toast("Downloading " + id + "...");
        IO.execute(() -> {
            File tmpDir = new File(ctx.getCacheDir(), "mornye/ext_dl");
            if (!tmpDir.isDirectory()) tmpDir.mkdirs();
            String dlRaw = MornyeNative.downloadExtension(id, tmpDir.getAbsolutePath(), registryUrl);
            try {
                JSONObject dl = new JSONObject(dlRaw);
                if (!dl.optBoolean("ok", false)) {
                    main.post(() -> toast("Download failed: " + dl.optString("error", dlRaw)));
                    return;
                }
                String pkgPath = dl.getJSONObject("data").getString("path");
                String instRaw = MornyeNative.installExtension(pkgPath);
                main.post(() -> {
                    toast("Installed " + id + ": " + shortStatus(instRaw));
                    renderProviders();
                });
            } catch (Exception e) {
                main.post(() -> toast("Install error: " + e.getMessage()));
            }
        });
    }

    private void renderSettings() {
        contentContainer.removeAllViews();

        LinearLayout card = card();
        card.addView(text("Audio & Output", 14, TEXT, true));
        card.addView(choiceRow("Quality", MornyeConfig.getQuality(ctx), MornyeConfig.QUALITY_OPTIONS,
                val -> MornyeConfig.setQuality(ctx, val)));
        card.addView(choiceRow("Format", MornyeConfig.getOutputFormat(ctx), MornyeConfig.FORMAT_OPTIONS,
                val -> MornyeConfig.setOutputFormat(ctx, val)));
        card.addView(choiceRow("Filename", MornyeConfig.getFilenameTemplate(ctx), MornyeConfig.FILENAME_PRESETS,
                val -> MornyeConfig.setFilenameTemplate(ctx, val)));
        card.addView(textRow("Music Folder", MornyeConfig.getRelativeMusicDir(ctx),
                val -> MornyeConfig.setRelativeMusicDir(ctx, val)));
        card.addView(textRow("Preferred Provider ID", MornyeConfig.getPreferredService(ctx),
                val -> MornyeConfig.setPreferredService(ctx, val)));
        contentContainer.addView(card);

        LinearLayout opts = card();
        opts.addView(text("Behavior & Network", 14, TEXT, true));
        opts.addView(switchRow("Album subfolders", MornyeConfig.isAlbumSubfolders(ctx),
                v -> MornyeConfig.setAlbumSubfolders(ctx, v)));
        opts.addView(switchRow("Embed metadata & cover art", MornyeConfig.isEmbedMetadata(ctx),
                v -> MornyeConfig.setEmbedMetadata(ctx, v)));
        opts.addView(switchRow("Embed lyrics (if provider returns)", MornyeConfig.isEmbedLyrics(ctx),
                v -> MornyeConfig.setEmbedLyrics(ctx, v)));
        opts.addView(switchRow("Try fallback providers", MornyeConfig.isUseFallback(ctx),
                v -> MornyeConfig.setUseFallback(ctx, v)));
        opts.addView(switchRow("Skip existing files", MornyeConfig.isSkipDuplicates(ctx),
                v -> MornyeConfig.setSkipDuplicates(ctx, v)));
        opts.addView(choiceRow("Concurrency", String.valueOf(MornyeConfig.getMaxConcurrency(ctx)),
                new String[] { "1", "2", "3" },
                val -> MornyeConfig.setMaxConcurrency(ctx, Integer.parseInt(val))));
        opts.addView(switchRow("Allow private/LAN networks", MornyeConfig.isAllowPrivateNetwork(ctx), v -> {
            MornyeConfig.setAllowPrivateNetwork(ctx, v);
            manager.syncEngineSettings();
        }));
        opts.addView(switchRow("Allow HTTP fallback (insecure)", MornyeConfig.isAllowHttpFallback(ctx), v -> {
            MornyeConfig.setAllowHttpFallback(ctx, v);
            manager.syncEngineSettings();
        }));
        contentContainer.addView(opts);
    }

    private void openExtensionSettings(String id, String display) {
        IO.execute(() -> {
            String raw = MornyeNative.getExtensionDetails(id);
            main.post(() -> {
                try {
                    JSONObject obj = new JSONObject(raw);
                    if (!obj.optBoolean("ok", false)) {
                        toast("Failed to load settings: " + obj.optString("error", raw));
                        return;
                    }
                    JSONObject data = obj.getJSONObject("data");
                    JSONObject manifest = data.optJSONObject("manifest");
                    JSONObject current = data.optJSONObject("settings");
                    if (current == null) current = new JSONObject();
                    JSONArray schema = manifest != null ? manifest.optJSONArray("settings") : null;
                    if (schema == null || schema.length() == 0) {
                        toast(display + " has no configurable settings.");
                        return;
                    }
                    showExtensionSettingsEditor(id, display, schema, current);
                } catch (Exception e) {
                    toast("Settings parse error: " + e.getMessage());
                }
            });
        });
    }

    private void showExtensionSettingsEditor(String id, String display, JSONArray schema, JSONObject current) {
        ScrollView scroll = new ScrollView(activity);
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(10), dp(16), dp(10));
        scroll.addView(form);

        List<Runnable> collectors = new ArrayList<>();
        JSONObject updated = new JSONObject();
        try {
            java.util.Iterator<String> keys = current.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (!k.startsWith("_")) updated.put(k, current.get(k));
            }
        } catch (Exception ignored) {
        }

        for (int i = 0; i < schema.length(); i++) {
            JSONObject field = schema.optJSONObject(i);
            if (field == null) continue;
            String key = field.optString("key", "");
            if (key.isEmpty()) continue;
            String type = field.optString("type", "string").toLowerCase(Locale.US);
            String label = field.optString("label", key);
            String desc = field.optString("description", "");
            boolean secret = field.optBoolean("secret", false) || "secret".equals(type) || "password".equals(type);

            form.addView(text(label, 13, TEXT, true));
            if (!desc.isEmpty()) form.addView(text(desc, 11, MUTED, false));

            if ("boolean".equals(type) || "bool".equals(type)) {
                boolean val = current.has(key) ? current.optBoolean(key) : field.optBoolean("default", false);
                Switch sw = new Switch(activity);
                sw.setChecked(val);
                sw.setTextColor(TEXT);
                int[][] states = new int[][] {
                        new int[] { android.R.attr.state_checked },
                        new int[] {}
                };
                sw.setThumbTintList(new ColorStateList(states, new int[] { ACCENT, Color.parseColor("#D0D0D0") }));
                sw.setTrackTintList(new ColorStateList(states, new int[] { Color.parseColor("#661DB954"), Color.parseColor("#44FFFFFF") }));
                form.addView(sw);
                collectors.add(() -> {
                    try { updated.put(key, sw.isChecked()); } catch (Exception ignored) {}
                });
            } else if ("select".equals(type) || (field.optJSONArray("options") != null && field.optJSONArray("options").length() > 0)) {
                JSONArray opts = field.optJSONArray("options");
                int count = opts != null ? opts.length() : 0;
                if (count > 0) {
                    String[] labels = new String[count];
                    String[] values = new String[count];
                    for (int oi = 0; oi < count; oi++) {
                        Object rawOpt = opts.opt(oi);
                        if (rawOpt instanceof JSONObject) {
                            JSONObject optObj = (JSONObject) rawOpt;
                            String v = optObj.optString("value", optObj.optString("id", ""));
                            values[oi] = v;
                            labels[oi] = optObj.optString("label", v);
                        } else {
                            String v = String.valueOf(rawOpt);
                            values[oi] = v;
                            labels[oi] = v;
                        }
                    }
                    String initialVal = current.has(key) ? current.optString(key, "") : field.optString("default", values[0]);
                    final int[] picked = new int[] { 0 };
                    for (int oi = 0; oi < values.length; oi++) {
                        if (values[oi].equals(initialVal)) {
                            picked[0] = oi;
                            break;
                        }
                    }
                    Button picker = pillButton(labels[picked[0]], PILL, ACCENT, null);
                    picker.setOnClickListener(v ->
                            new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                                    .setTitle(label)
                                    .setSingleChoiceItems(labels, picked[0], (d, which) -> {
                                        picked[0] = which;
                                        picker.setText(labels[which]);
                                        d.dismiss();
                                    })
                                    .show());
                    form.addView(picker);
                    collectors.add(() -> {
                        try { updated.put(key, values[picked[0]]); } catch (Exception ignored) {}
                    });
                } else {
                    String val = current.has(key) ? current.optString(key, "") : field.optString("default", "");
                    EditText et = editText(key);
                    et.setText(val);
                    form.addView(et);
                    collectors.add(() -> {
                        try { updated.put(key, et.getText().toString().trim()); } catch (Exception ignored) {}
                    });
                }
            } else {
                String val = current.has(key) ? current.optString(key, "") : field.optString("default", "");
                EditText et = editText(key);
                if (secret) {
                    et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    et.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
                }
                et.setText(val);
                form.addView(et);
                collectors.add(() -> {
                    String txt = et.getText().toString().trim();
                    try {
                        if ("number".equals(type) || "int".equals(type) || "integer".equals(type)) {
                            updated.put(key, txt.isEmpty() ? 0 : Double.parseDouble(txt));
                        } else {
                            updated.put(key, txt);
                        }
                    } catch (Exception ignored) {
                        try { updated.put(key, txt); } catch (Exception ignored2) {}
                    }
                });
            }
            form.addView(spacerH(8));
        }

        new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                .setTitle(display + " Settings")
                .setView(scroll)
                .setPositiveButton("Save", (d, w) -> {
                    for (Runnable r : collectors) r.run();
                    IO.execute(() -> {
                        String res = MornyeNative.updateExtensionSettings(id, updated.toString());
                        main.post(() -> toast(display + ": " + shortStatus(res)));
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void promptAddRegistry() {
        EditText input = editText("https://github.com/owner/repo or registry.json URL");
        new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                .setTitle("Add Mornye Registry")
                .setView(input)
                .setPositiveButton("Add", (d, w) -> {
                    String rawUrl = input.getText().toString().trim();
                    if (rawUrl.isEmpty()) return;
                    toast("Resolving registry URL...");
                    IO.execute(() -> {
                        if (!manager.ensureEngineInitialized()) {
                            String err = manager.getLastEngineError();
                            main.post(() -> toast("Engine init failed: " + err));
                            return;
                        }
                        String resRaw = MornyeNative.resolveRegistryUrl(rawUrl);
                        try {
                            JSONObject res = new JSONObject(resRaw);
                            if (!res.optBoolean("ok", false)) {
                                String err = res.optString("error", "Invalid registry URL");
                                main.post(() -> toast("Registry error: " + err));
                                return;
                            }
                            String resolved = res.getJSONObject("data").getString("url");
                            List<String> list = new ArrayList<>(MornyeConfig.getRegistryUrls(ctx));
                            if (!list.contains(resolved)) list.add(resolved);
                            MornyeConfig.setRegistryUrls(ctx, list);
                            manager.syncEngineSettings();
                            main.post(() -> {
                                toast("Added registry: " + resolved);
                                if (activeTab == 1) renderProviders();
                            });
                        } catch (Exception e) {
                            main.post(() -> toast("Registry error: " + e.getMessage()));
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void promptInstallLocalPackage() {
        EditText input = editText("/path/to/extension.mornye-ext or .sflx");
        new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                .setTitle("Install Local Mornye Extension")
                .setView(input)
                .setPositiveButton("Install", (d, w) -> {
                    String path = input.getText().toString().trim();
                    if (path.isEmpty()) return;
                    IO.execute(() -> {
                        if (!manager.ensureEngineInitialized()) {
                            main.post(() -> toast("Engine init failed: " + manager.getLastEngineError()));
                            return;
                        }
                        String res = MornyeNative.installExtension(path);
                        main.post(() -> {
                            toast(shortStatus(res));
                            renderProviders();
                        });
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void promptManualTrack() {
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(8), dp(16), dp(4));
        EditText title = editText("Track title");
        EditText artist = editText("Artist");
        EditText album = editText("Album (optional)");
        EditText isrc = editText("ISRC (optional)");
        form.addView(title);
        form.addView(artist);
        form.addView(album);
        form.addView(isrc);
        new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                .setTitle("Queue Track with Mornye")
                .setView(form)
                .setPositiveButton("Queue", (d, w) -> {
                    MornyeModels.TrackSpec spec = new MornyeModels.TrackSpec();
                    spec.title = title.getText().toString().trim();
                    spec.artist = artist.getText().toString().trim();
                    spec.album = album.getText().toString().trim();
                    spec.albumArtist = spec.artist;
                    spec.isrc = isrc.getText().toString().trim().toUpperCase(Locale.US);
                    if (spec.title.isEmpty()) {
                        toast("Enter a track title");
                        return;
                    }
                    manager.enqueueTrack(spec, true);
                    renderQueue();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static JSONArray parseExtensionArray(String raw) throws Exception {
        String trimmed = raw == null ? "[]" : raw.trim();
        if (trimmed.startsWith("[")) return new JSONArray(trimmed);
        JSONObject obj = new JSONObject(trimmed);
        if (obj.has("extensions")) return obj.getJSONArray("extensions");
        return new JSONArray();
    }

    private static String shortStatus(String raw) {
        try {
            JSONObject o = new JSONObject(raw);
            if (o.has("error")) return o.getString("error");
            if (o.has("display_name")) return "OK (" + o.getString("display_name") + ")";
            return o.optBoolean("ok", true) ? "OK" : raw;
        } catch (Exception e) {
            return raw;
        }
    }

    private View choiceRow(String label, String current, String[] options, Consumer<String> onPick) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));
        TextView lbl = text(label, 13, TEXT, false);
        lbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(lbl);
        row.addView(pillButton(current, PILL, ACCENT, v ->
                new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                        .setTitle(label)
                        .setSingleChoiceItems(options, Arrays.asList(options).indexOf(current), (d, which) -> {
                            onPick.accept(options[which]);
                            d.dismiss();
                            renderSettings();
                        })
                        .show()));
        return row;
    }

    private View textRow(String label, String current, Consumer<String> onSave) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));
        TextView lbl = text(label, 13, TEXT, false);
        lbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(lbl);
        String shown = (current == null || current.isEmpty()) ? "(default)" : current;
        row.addView(pillButton(shown, PILL, TEXT, v -> {
            EditText input = editText(label);
            input.setText(current);
            new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                    .setTitle(label)
                    .setView(input)
                    .setPositiveButton("Save", (d, w) -> {
                        onSave.accept(input.getText().toString().trim());
                        renderSettings();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }));
        return row;
    }

    private View switchRow(String label, boolean checked, Consumer<Boolean> onToggle) {
        Switch sw = new Switch(activity);
        sw.setText(label);
        sw.setTextColor(TEXT);
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sw.setChecked(checked);
        sw.setPadding(0, dp(6), 0, dp(6));
        int[][] states = new int[][] {
                new int[] { android.R.attr.state_checked },
                new int[] {}
        };
        sw.setThumbTintList(new ColorStateList(states, new int[] { ACCENT, Color.parseColor("#D0D0D0") }));
        sw.setTrackTintList(new ColorStateList(states, new int[] { Color.parseColor("#661DB954"), Color.parseColor("#44FFFFFF") }));
        sw.setOnCheckedChangeListener((b, isChecked) -> onToggle.accept(isChecked));
        return sw;
    }

    private interface Consumer<T> {
        void accept(T value);
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(activity);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(roundRect(CARD, 12));
        c.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        c.setLayoutParams(lp);
        return c;
    }

    private TextView text(String content, float sp, int color, boolean bold) {
        TextView tv = new TextView(activity);
        tv.setText(content);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
        return tv;
    }

    private EditText editText(String hint) {
        EditText et = new EditText(activity);
        et.setHint(hint);
        et.setTextColor(TEXT);
        et.setHintTextColor(MUTED);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        return et;
    }

    private Button pillButton(String label, int bg, int fg, View.OnClickListener click) {
        Button b = new Button(activity);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        b.setTextColor(fg);
        b.setBackground(roundRect(bg, 14));
        b.setPadding(dp(10), dp(4), dp(10), dp(4));
        b.setMinimumHeight(0);
        b.setMinHeight(0);
        b.setMinimumWidth(0);
        b.setMinWidth(0);
        b.setOnClickListener(click);
        return b;
    }

    private View spacerW(int dpVal) {
        View v = new View(activity);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(dpVal), 1));
        return v;
    }

    private View spacerH(int dpVal) {
        View v = new View(activity);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(dpVal)));
        return v;
    }

    private GradientDrawable roundRect(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, activity.getResources().getDisplayMetrics()));
    }

    private void toast(String msg) {
        main.post(() -> Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show());
    }
}
