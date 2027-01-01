package app.voidhack.extension.applemusic.unavailable;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.LibraryDaap;
import app.voidhack.extension.applemusic.metadata.LibraryMetadata;
import app.voidhack.extension.applemusic.settings.SettingsSection;

import android.app.Activity;
import android.app.Fragment;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public final class UnavailableRepair extends Fragment {
    private static final String TAG = "AppleMusicUnavailableRepair";
    private static final int SAVE_LOG = 0x5644;
    private static final int MAX_EVENTS = 80;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final AtomicBoolean cancelled = new AtomicBoolean();
    private final Set<Long> selected = new HashSet<>();
    private final Map<Long, String> chosenOptionIds = new HashMap<>();
    private final List<String> events = new ArrayList<>();

    private final UnavailableRepairService service = new UnavailableRepairService(cancelled);
    private UnavailableModels.ScanResult scan;
    private UnavailableRepairPage page;
    private UnavailablePreviewPlayer previewPlayer;
    private boolean busy, visible;
    private boolean hideUnmatched = false;
    private boolean removeOriginals = true;
    private Runnable completion;
    private String progressText = "", outcome = "", query = "";
    private volatile String diagnosticLog = "";
    private String pendingLog;
    private volatile String currentStage = "library";
    private volatile int currentCompleted, currentTotal;
    private volatile long operationStartMs;
    private Context resources;
    private Screen screen = Screen.INTRO;

    private enum Screen { INTRO, LIST, CONFIRM, RESULT }

    public UnavailableRepair() {}

    public static void open(Activity activity) {
        UnavailableRepair fragment = (UnavailableRepair) activity.getFragmentManager().findFragmentByTag(TAG);
        if (fragment == null) {
            fragment = new UnavailableRepair();
            activity.getFragmentManager().beginTransaction().add(fragment, TAG).commit();
            activity.getFragmentManager().executePendingTransactions();
        }
        UnavailableRepair current = fragment;
        current.visible = true;
        activity.getWindow().getDecorView().post(current::render);
    }

    public static void contributeSettings(SettingsSection section) {
        section.addEntry(UnavailableStrings.text(section.activity, "scan_action"),
                () -> open(section.activity));
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        resources = getActivity().getApplicationContext();
        previewPlayer = new UnavailablePreviewPlayer(resources);
        setRetainInstance(true);
        if (state != null) {
            pendingLog = state.getString("pendingLog");
            diagnosticLog = state.getString("diagnosticLog", "");
            if (!diagnosticLog.isEmpty()) {
                outcome = state.getString("outcome", "");
                visible = state.getBoolean("visible");
                screen = Screen.RESULT;
            }
        }
    }

    @Override public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("pendingLog", pendingLog);
        if (!busy && screen == Screen.RESULT && !diagnosticLog.isEmpty()) {
            state.putString("diagnosticLog", diagnosticLog);
            state.putString("outcome", outcome);
            state.putBoolean("visible", visible);
        }
    }

    @Override public void onResume() {
        super.onResume();
        if (completion != null) {
            Runnable action = completion;
            completion = null;
            action.run();
        } else if (visible) {
            render();
        }
    }

    @Override public void onPause() {
        stopPreview();
        super.onPause();
    }
    @Override public void onDetach() { stopPreview(); dismiss(); super.onDetach(); }
    @Override public void onDestroy() { stopPreview(); cancelled.set(true); worker.shutdown(); super.onDestroy(); }

    private void render() {
        if (!visible || getActivity() == null || getActivity().isFinishing()) return;
        dismiss();
        page = new UnavailableRepairPage(getActivity(),
                label(screen == Screen.CONFIRM ? "confirm_title" : "page_title"), screen != Screen.CONFIRM, this::back);
        if (busy) {
            page.progress(progressText, this::stop);
            return;
        }
        switch (screen) {
            case INTRO:
                page.message(label("intro"), label("scan"), this::startScan);
                break;
            case LIST:
                if (scan == null) {
                    screen = Screen.INTRO;
                    render();
                    return;
                }
                page.candidates(scan, selected, chosenOptionIds, query, hideUnmatched, previewPlayer,
                        value -> query = value,
                        value -> hideUnmatched = value,
                        this::resumeScan, this::startScan, diagnosticLog.isEmpty() ? null : this::saveLog,
                        service.limits()::remainingMs,
                        () -> { stopPreview(); screen = Screen.CONFIRM; render(); });
                break;
            case CONFIRM:
                List<UnavailableModels.Selection> currentSelections = selections();
                if (currentSelections.isEmpty()) {
                    screen = Screen.LIST;
                    render();
                    return;
                }
                page.review(currentSelections, removeOriginals, previewPlayer,
                        value -> removeOriginals = value, this::startRepair);
                break;
            case RESULT:
                page.result(outcome, this::startScan, scan != null && scan.pendingCount > 0 ? this::resumeScan : null,
                        diagnosticLog.isEmpty() ? null : this::saveLog);
                break;
        }
    }

    private void back() {
        if (busy) { stop(); return; }
        if (screen == Screen.CONFIRM) {
            screen = Screen.LIST;
            render();
        } else {
            visible = false;
            dismiss();
        }
    }

    private void startScan() {
        selected.clear();
        chosenOptionIds.clear();
        query = "";
        hideUnmatched = false;
        scan = null;
        runScan(null);
    }

    private void resumeScan() {
        if (scan != null && scan.checkpoint != null) runScan(scan.checkpoint);
    }

    private void runScan(UnavailableModels.ScanCheckpoint checkpoint) {
        diagnosticLog = "";
        resetTimeline(checkpoint == null ? "library" : "resume");
        begin(label(checkpoint == null ? "progress_library" : "resume"));
        worker.execute(() -> {
            try {
                UnavailableRepairService.Progress progress = new UnavailableRepairService.Progress() {
                    @Override public void update(String stage, int count, int total) {
                        currentStage = stage;
                        currentCompleted = count;
                        currentTotal = total;
                        recordProgress(stage, count, total);
                        setProgress(formatStageProgress(stage, count, total));
                    }

                    @Override public void waiting(long seconds) {
                        String status = formatStageProgress(currentStage, currentCompleted, currentTotal);
                        setProgress(seconds == 0 ? status : label("progress_limited", seconds, status));
                    }
                };
                UnavailableModels.ScanResult result = checkpoint == null
                        ? service.scan(progress) : service.resume(checkpoint, progress);
                if (result.pendingCount > 0 && service.limits().lastLimit() != null) {
                    String diagnostic = "stage=" + currentStage + " (" + currentCompleted + "/" + currentTotal
                            + ") pause=" + result.pauseReason + " | " + service.limits().lastLimit().getMessage();
                    recordDiagnosticSummary("scan", result, diagnostic, null);
                }
                deliver(() -> {
                    busy = false;
                    scan = result;
                    screen = Screen.LIST;
                    render();
                });
            } catch (CancellationException exception) {
                finishWith(label("scan_stopped"));
            } catch (Exception exception) {
                finishWith(reportFailure("scan", exception));
            }
        });
    }

    private List<UnavailableModels.Selection> selections() {
        List<UnavailableModels.Selection> out = new ArrayList<>();
        if (scan == null) return out;
        for (UnavailableModels.Candidate candidate : scan.candidates) {
            if (!selected.contains(candidate.track.persistentId)) continue;
            UnavailableModels.ReplacementOption opt = candidate.selectedOption(chosenOptionIds.get(candidate.track.persistentId));
            if (opt != null) {
                out.add(new UnavailableModels.Selection(candidate.track, opt));
            }
        }
        return out;
    }

    private void startRepair() {
        List<UnavailableModels.Selection> targets = selections();
        if (targets.isEmpty()) {
            screen = Screen.LIST;
            render();
            return;
        }
        boolean removeAfter = removeOriginals;
        UnavailableModels.ScanResult reviewed = scan;
        if (reviewed.pendingCount == 0) diagnosticLog = "";
        resetTimeline("adding");
        begin(label("progress_adding", 0, targets.size()));
        worker.execute(() -> {
            try {
                UnavailableModels.RepairSummary summary = service.repair(targets, removeAfter, (stage, count, total) -> {
                    currentStage = stage;
                    currentCompleted = count;
                    currentTotal = total;
                    recordProgress(stage, count, total);
                    setProgress(formatStageProgress(stage, count, total));
                });
                UnavailableModels.ScanResult remaining = reviewed;
                if (reviewed.checkpoint != null) {
                    reviewed.checkpoint.reconcile(summary);
                    remaining = service.assemble(reviewed.checkpoint, reviewed.pauseReason);
                }
                StringBuilder text = new StringBuilder();
                text.append(label("repair_result_header", summary.repaired));
                if (summary.reusedFromLibrary > 0) {
                    text.append('\n').append(label("repair_result_reused", summary.reusedFromLibrary));
                }
                if (summary.playlistsUpdated > 0) {
                    text.append('\n').append(label("repair_result_playlists", summary.playlistsUpdated));
                }
                if (summary.favoritesRestored > 0) {
                    text.append('\n').append(label("repair_result_favorites", summary.favoritesRestored));
                }
                if (summary.originalsRemoved > 0) {
                    text.append('\n').append(label("repair_result_removed", summary.originalsRemoved));
                }
                if (summary.failed > 0) {
                    text.append('\n').append(label("repair_result_failed", summary.failed));
                }
                if (summary.notProcessed > 0) {
                    text.append('\n').append(label("repair_result_unprocessed", summary.notProcessed));
                }
                text.append("\n\n").append(label("repair_result_footer"));
                if (!summary.lastError.isEmpty()) {
                    text.append("\n\nDetails: ").append(summary.lastError);
                    recordDiagnosticSummary("repair", reviewed, summary.lastError, null);
                }
                UnavailableModels.ScanResult reconciled = remaining;
                deliver(() -> {
                    selected.removeAll(summary.repairedPids);
                    chosenOptionIds.keySet().removeAll(summary.repairedPids);
                    scan = reconciled;
                    showResult(text.toString());
                });
            } catch (CancellationException exception) {
                finishWith(label("scan_stopped"));
            } catch (Exception exception) {
                finishWith(reportFailure("repair", exception));
            }
        });
    }

    private String formatStageProgress(String stage, int count, int total) {
        if ("library".equals(stage) || "storefront".equals(stage)) {
            return label("progress_" + stage);
        }
        return label("progress_" + stage, count, total);
    }

    private void saveLog() {
        String payload = diagnosticLog;
        if (payload.isEmpty() || pendingLog != null || getActivity() == null) return;
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain");
        String date = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(new Date());
        intent.putExtra(Intent.EXTRA_TITLE, "apple-music-unavailable-repair-log-" + date + ".txt");
        pendingLog = payload;
        try {
            startActivityForResult(intent, SAVE_LOG);
        } catch (RuntimeException exception) {
            pendingLog = null;
            PatchLog.w(TAG, "Could not open log save dialog: " + LibraryMetadata.causeName(exception));
            toast("log_save_failed");
        }
    }

    @Override public void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != SAVE_LOG) return;
        String payload = pendingLog;
        pendingLog = null;
        if (result != Activity.RESULT_OK) return;
        Uri uri = data == null ? null : data.getData();
        if (uri == null || payload == null) {
            toast("log_save_failed");
            return;
        }
        ContentResolver resolver = resources.getContentResolver();
        worker.execute(() -> {
            try (OutputStream output = resolver.openOutputStream(uri, "wt")) {
                if (output == null) throw new IOException("open_destination");
                output.write(payload.getBytes(StandardCharsets.UTF_8));
            } catch (IOException | RuntimeException exception) {
                PatchLog.w(TAG, "Could not write diagnostic log: " + LibraryMetadata.causeName(exception));
                main.post(() -> toast("log_save_failed"));
                return;
            }
            main.post(() -> toast("log_saved"));
        });
    }

    private void begin(String message) {
        stopPreview();
        busy = true;
        cancelled.set(false);
        progressText = message;
        render();
    }

    private void stop() {
        cancelled.set(true);
        setProgress(label("stopping"));
    }

    private void setProgress(String value) {
        main.post(() -> {
            progressText = cancelled.get() ? label("stopping") : value;
            if (busy && page != null) page.setProgress(progressText);
        });
    }

    private void finishWith(String value) {
        deliver(() -> showResult(value));
    }

    private void showResult(String value) {
        busy = false;
        outcome = value;
        screen = Screen.RESULT;
        render();
    }

    private void deliver(Runnable action) {
        main.post(() -> {
            if (!isResumed()) completion = action;
            else action.run();
        });
    }

    private void toast(String name) {
        if (resources != null) Toast.makeText(resources, label(name), Toast.LENGTH_SHORT).show();
    }

    private synchronized void resetTimeline(String initialStage) {
        operationStartMs = SystemClock.elapsedRealtime();
        currentStage = initialStage;
        currentCompleted = 0;
        currentTotal = 0;
        events.clear();
        events.add("+0ms stage=" + initialStage + " start");
    }

    private synchronized void recordProgress(String stage, int completed, int total) {
        long elapsed = SystemClock.elapsedRealtime() - operationStartMs;
        String entry = "+" + elapsed + "ms stage=" + stage + (total > 0 ? " " + completed + "/" + total : "");
        if (events.size() < MAX_EVENTS) events.add(entry);
        else events.set(MAX_EVENTS - 1, entry);
    }

    private void recordDiagnosticSummary(String action, UnavailableModels.ScanResult result,
                                         String diagnostic, Throwable error) {
        List<String> snapshot;
        synchronized (this) {
            long elapsed = SystemClock.elapsedRealtime() - operationStartMs;
            String event = "+" + elapsed + "ms " + (error == null ? "WARN " : "ERROR ") + diagnostic;
            if (events.size() < MAX_EVENTS) events.add(event);
            else events.set(MAX_EVENTS - 1, event);
            snapshot = new ArrayList<>(events);
        }
        SimpleDateFormat utc = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        utc.setTimeZone(TimeZone.getTimeZone("UTC"));
        diagnosticLog = UnavailableDiagnostics.formatLogReport(
                utc.format(new Date()), appVersion(),
                "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")",
                Locale.getDefault().toLanguageTag(), action, service, result, snapshot, diagnostic, error);
    }

    private String reportFailure(String action, Exception exception) {
        String diagnostic = LibraryMetadata.diagnostic(currentStage, currentCompleted, currentTotal, exception);
        recordDiagnosticSummary(action, scan, diagnostic, exception);
        PatchLog.w(TAG, "Unavailable track " + action + " failed: " + diagnostic + "\n" + LibraryMetadata.stackSummary(exception));
        return errorMessage(exception) + "\n\nDetails: " + diagnostic;
    }

    private String errorMessage(Exception exception) {
        if (exception instanceof LibraryDaap.Failure && ((LibraryDaap.Failure) exception).kind == LibraryDaap.Kind.IDENTITY) {
            return label("auth_failed");
        }
        return label("request_failed");
    }

    private String appVersion() {
        if (resources == null) return "unknown";
        try {
            PackageInfo info = resources.getPackageManager().getPackageInfo(resources.getPackageName(), 0);
            return info.versionName + " (" + info.getLongVersionCode() + ")";
        } catch (Exception exception) {
            return "unknown";
        }
    }

    private String label(String name, Object... args) { return UnavailableStrings.text(resources, name, args); }
    private void stopPreview() {
        if (previewPlayer != null) {
            previewPlayer.setListener(null);
            previewPlayer.stop();
        }
    }
    private void dismiss() {
        stopPreview();
        if (page != null) { page.dismiss(); page = null; }
    }
}
