package dev.zioyre.ramblercustomendpoint.testing;

import dev.zioyre.ramblercustomendpoint.session.DictationSession;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class RecordingCallbacks implements DictationSession.Callbacks {
    public final List<String> log = Collections.synchronizedList(new ArrayList<>());
    public final List<DictationSession.State> states = Collections.synchronizedList(new ArrayList<>());
    public final List<String> partials = Collections.synchronizedList(new ArrayList<>());
    public final List<Integer> levels = Collections.synchronizedList(new ArrayList<>());
    public volatile String finalText;
    public volatile String rawTranscript;
    public volatile String errorCode;
    public volatile String errorMessage;
    public final CountDownLatch terminal = new CountDownLatch(1);

    @Override
    public void onStateChanged(DictationSession s, DictationSession.State state) {
        states.add(state);
        log.add("state:" + state);
        if (state == DictationSession.State.FINISHED || state == DictationSession.State.CANCELLED
                || state == DictationSession.State.FAILED) {
            terminal.countDown();
        }
    }

    @Override
    public void onLevel(DictationSession s, int level) {
        levels.add(level);
    }

    @Override
    public void onPartial(DictationSession s, String stage, String text) {
        partials.add(stage + ":" + text);
        log.add("partial:" + stage);
    }

    @Override
    public void onFinal(DictationSession s, String text, String raw, String mode) {
        finalText = text;
        rawTranscript = raw;
        log.add("final");
    }

    @Override
    public void onError(DictationSession s, String code, String message, boolean retryable) {
        errorCode = code;
        errorMessage = message;
        log.add("error:" + code);
    }

    public boolean await(long ms) throws InterruptedException {
        return terminal.await(ms, TimeUnit.MILLISECONDS);
    }
}
