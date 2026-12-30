package app.voidhack.extension.applemusic.library;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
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

    private UnavailableRepairService service;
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
                label(screen == Screen.CONFIRM ? "confirm_title" : "page_title"), this::back);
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
                if (diagnosticLog.isEmpty()) {
                    page.message(outcome, label("rescan"), this::startScan);
                } else {
                    page.message(outcome, label("rescan"), this::startScan, label("save_log"), this::saveLog);
                }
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
        diagnosticLog = "";
        resetTimeline("library");
        begin(label("progress_library"));
        worker.execute(() -> {
            UnavailableRepairService next = null;
            try {
                next = new UnavailableRepairService(cancelled);
                UnavailableRepairService active = next;
                UnavailableModels.ScanResult result = active.scan((stage, count, total) -> {
                    currentStage = stage;
                    currentCompleted = count;
                    currentTotal = total;
                    recordProgress(stage, count, total);
                    setProgress(formatStageProgress(stage, count, total));
                });
                deliver(() -> {
                    busy = false;
                    service = active;
                    scan = result;
                    screen = Screen.LIST;
                    render();
                });
            } catch (CancellationException exception) {
                finishWith(label("scan_stopped"));
            } catch (Exception exception) {
                finishWith(reportFailure("scan", next, exception));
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
        diagnosticLog = "";
        resetTimeline("adding");
        begin(label("progress_adding", 0, targets.size()));
        worker.execute(() -> {
            UnavailableRepairService active = service != null ? service : new UnavailableRepairService(cancelled);
            try {
                UnavailableModels.RepairSummary summary = active.repair(targets, removeAfter, (stage, count, total) -> {
                    currentStage = stage;
                    currentCompleted = count;
                    currentTotal = total;
                    recordProgress(stage, count, total);
                    setProgress(formatStageProgress(stage, count, total));
                });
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
                    recordDiagnosticSummary("repair", active, summary.lastError);
                }
                finishWith(text.toString());
            } catch (CancellationException exception) {
                finishWith(label("scan_stopped"));
            } catch (Exception exception) {
                finishWith(reportFailure("repair", active, exception));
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
        deliver(() -> {
            busy = false;
            outcome = value;
            screen = Screen.RESULT;
            render();
        });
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

    private void recordDiagnosticSummary(String action, UnavailableRepairService currentService, String diagnostic) {
        List<String> snapshot;
        synchronized (this) {
            long elapsed = SystemClock.elapsedRealtime() - operationStartMs;
            if (events.size() < MAX_EVENTS) events.add("+" + elapsed + "ms WARN " + diagnostic);
            else events.set(MAX_EVENTS - 1, "+" + elapsed + "ms WARN " + diagnostic);
            snapshot = new ArrayList<>(events);
        }
        SimpleDateFormat utc = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        utc.setTimeZone(TimeZone.getTimeZone("UTC"));
        int totalSongs = currentService == null ? -1 : currentService.lastLibrarySongs();
        int unavailable = currentService == null ? -1 : currentService.lastUnavailableSongs();
        diagnosticLog = LibraryMetadata.formatLogReport(
                utc.format(new Date()), appVersion(),
                "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")",
                Locale.getDefault().toLanguageTag(), action, totalSongs, unavailable, snapshot, diagnostic, null);
    }

    private String reportFailure(String action, UnavailableRepairService currentService, Exception exception) {
        String diagnostic = LibraryMetadata.diagnostic(currentStage, currentCompleted, currentTotal, exception);
        List<String> snapshot;
        synchronized (this) {
            long elapsed = SystemClock.elapsedRealtime() - operationStartMs;
            if (events.size() < MAX_EVENTS) events.add("+" + elapsed + "ms ERROR " + diagnostic);
            else events.set(MAX_EVENTS - 1, "+" + elapsed + "ms ERROR " + diagnostic);
            snapshot = new ArrayList<>(events);
        }
        SimpleDateFormat utc = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        utc.setTimeZone(TimeZone.getTimeZone("UTC"));
        int totalSongs = currentService == null ? -1 : currentService.lastLibrarySongs();
        int unavailable = currentService == null ? -1 : currentService.lastUnavailableSongs();
        diagnosticLog = LibraryMetadata.formatLogReport(
                utc.format(new Date()), appVersion(),
                "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")",
                Locale.getDefault().toLanguageTag(), action, totalSongs, unavailable, snapshot, diagnostic, exception);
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
