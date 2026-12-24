package app.morphe.extension.qconcursos.patches;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Navigates to a random unresolved question in the current notebook using only the
 * notebook's own local data (qc.db + in-session UI state) and the "Ir para questão" dialog.
 * Zero additional HTTP requests.
 */
public final class RandomQuestionNavigator {

    private static final int MAX_AUTO_HOPS = 5;
    private static final int POLL_INTERVAL_MS = 120;
    private static final int MAX_DIALOG_WAIT_TICKS = 22; // ~2.6s

    private final Random random = new Random();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Map<String, Set<Integer>> sessionResolvedByNotebook = new HashMap<>();

    private boolean navigating = false;
    private int pendingTargetIndex = -1;
    private int hopCount = 0;
    private int dialogWaitTicks = 0;
    private boolean textFilled = false;
    private String activeNotebookKey = null;

    public boolean isNavigating() {
        return navigating;
    }

    public void onQuestionObserved(Activity activity, SemanticsSnapshot.QuestionData data) {
        if (data == null || data.currentIndex <= 0 || data.totalCount <= 0) {
            return;
        }
        String nbKey = notebookKey(data);
        if (data.isResolved) {
            markResolved(nbKey, data.currentIndex);
        }

        // If we just landed on our target question via auto-jump, verify it's unresolved
        if (pendingTargetIndex > 0 && data.currentIndex == pendingTargetIndex && !navigating) {
            int landed = pendingTargetIndex;
            pendingTargetIndex = -1;
            if (data.isResolved && hopCount < MAX_AUTO_HOPS) {
                markResolved(nbKey, landed);
                hopCount++;
                // Automatically pick another unresolved question
                QconcursosBridge.triggerRandomRetry();
            } else {
                hopCount = 0;
            }
        }
    }

    public void startRandomNavigation(
            Activity activity,
            AccessibilityNodeProvider bridge,
            SemanticsSnapshot snapshot,
            SemanticsSnapshot.QuestionData currentData,
            boolean isRetry
    ) {
        if (activity == null || bridge == null || snapshot == null || currentData == null) {
            return;
        }
        if (navigating) {
            return;
        }
        if (!isRetry) {
            hopCount = 0;
        }

        if (currentData.totalCount <= 1) {
            Toast.makeText(activity, "Este caderno possui apenas 1 questão.", Toast.LENGTH_SHORT).show();
            return;
        }

        String nbKey = notebookKey(currentData);
        activeNotebookKey = nbKey;
        if (currentData.isResolved) {
            markResolved(nbKey, currentData.currentIndex);
        }

        List<Integer> candidates = computeUnresolvedCandidates(activity, currentData, nbKey);
        if (candidates.isEmpty()) {
            Toast.makeText(
                    activity,
                    "Todas as questões não resolvidas deste caderno já foram concluídas!",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int targetIndex = candidates.get(random.nextInt(candidates.size()));

        SemanticsSnapshot.Node goToBtn = snapshot.findGoToQuestionButton();
        if (goToBtn == null) {
            Toast.makeText(activity, "Botão \"Ir para questão\" não encontrado na tela.", Toast.LENGTH_SHORT).show();
            return;
        }

        navigating = true;
        pendingTargetIndex = targetIndex;
        dialogWaitTicks = 0;
        textFilled = false;

        Toast.makeText(
                activity,
                "Indo para questão " + targetIndex + " de " + currentData.totalCount + "...",
                Toast.LENGTH_SHORT
        ).show();

        // Step 1: Tap "Ir para questão"
        bridge.performAction(goToBtn.id, AccessibilityNodeInfo.ACTION_CLICK, null);

        // Step 2: Poll Semantics tree until the number input dialog appears, fill & submit
        mainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                pollAndCompleteDialog(activity, targetIndex);
            }
        }, POLL_INTERVAL_MS);
    }

    private void pollAndCompleteDialog(final Activity activity, final int targetIndex) {
        if (!navigating) {
            return;
        }
        dialogWaitTicks++;
        if (dialogWaitTicks > MAX_DIALOG_WAIT_TICKS) {
            navigating = false;
            pendingTargetIndex = -1;
            Toast.makeText(activity, "Não foi possível preencher \"Ir para questão\".", Toast.LENGTH_SHORT).show();
            return;
        }

        AccessibilityNodeProvider bridge = QconcursosBridge.getLastBridge();
        SemanticsSnapshot snap = QconcursosBridge.captureFreshSnapshot();
        if (bridge == null || snap == null) {
            scheduleNextPoll(activity, targetIndex);
            return;
        }

        SemanticsSnapshot.Node editable = snap.findEditableNode();
        if (!textFilled) {
            if (editable != null) {
                Log.i("QconcursosBridge", "RandomNav: filling editable id=" + editable.id + " with " + targetIndex);
                bridge.performAction(editable.id, AccessibilityNodeInfo.ACTION_FOCUS, null);
                Bundle args = new Bundle();
                args.putCharSequence(
                        AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                        String.valueOf(targetIndex)
                );
                bridge.performAction(editable.id, AccessibilityNodeInfo.ACTION_SET_TEXT, args);
                textFilled = true;
            }
            scheduleNextPoll(activity, targetIndex);
            return;
        }

        // Text was filled on previous tick — now click confirm button
        SemanticsSnapshot.Node confirmBtn = snap.findConfirmJumpButton(editable);
        if (confirmBtn != null) {
            Log.i("QconcursosBridge", "RandomNav: clicking confirm id=" + confirmBtn.id + " text=" + confirmBtn.text);
            bridge.performAction(confirmBtn.id, AccessibilityNodeInfo.ACTION_CLICK, null);
            navigating = false;
            return;
        }

        scheduleNextPoll(activity, targetIndex);
    }

    private void scheduleNextPoll(final Activity activity, final int targetIndex) {
        mainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                pollAndCompleteDialog(activity, targetIndex);
            }
        }, POLL_INTERVAL_MS);
    }

    private List<Integer> computeUnresolvedCandidates(
            Activity activity,
            SemanticsSnapshot.QuestionData currentData,
            String nbKey
    ) {
        Set<Integer> sessionResolved = sessionResolvedByNotebook.get(nbKey);
        List<Integer> candidates = new ArrayList<>();

        // 1. Prefer exact local notebook data from qc.db (zero requests)
        LocalNotebookStore.NotebookUnresolvedResult local =
                LocalNotebookStore.findUnresolvedInLocalNotebook(
                        activity,
                        currentData.questionId,
                        currentData.totalCount
                );

        if (local != null && local.totalCount > 0) {
            for (int pos : local.unresolvedPositions) {
                if (pos == currentData.currentIndex) continue;
                if (sessionResolved != null && sessionResolved.contains(pos)) continue;
                candidates.add(pos);
            }
            return candidates;
        }

        // 2. Online notebook fallback: use totalCount from UI + session-known resolved set
        int total = currentData.totalCount;
        for (int i = 1; i <= total; i++) {
            if (i == currentData.currentIndex) continue;
            if (sessionResolved != null && sessionResolved.contains(i)) continue;
            candidates.add(i);
        }
        return candidates;
    }

    private void markResolved(String nbKey, int index) {
        if (nbKey == null || index <= 0) return;
        Set<Integer> set = sessionResolvedByNotebook.get(nbKey);
        if (set == null) {
            set = new HashSet<>();
            sessionResolvedByNotebook.put(nbKey, set);
        }
        set.add(index);
    }

    private static String notebookKey(SemanticsSnapshot.QuestionData data) {
        return "nb_" + data.totalCount + "_" + (data.materia != null ? data.materia : "");
    }
}
