package app.yydarlinker.aicaptions.host;

import app.yydarlinker.aicaptions.CaptionAuxiliaryCue;
import app.yydarlinker.aicaptions.CaptionSourceUnits;
import app.yydarlinker.aicaptions.CaptionSourceUnits.Unit;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/** Main-thread state for one source/target pair. Only the first missing input enters IO. */
final class AuxOnlineWindow {
    private static final ThreadPoolExecutor IO = new ThreadPoolExecutor(1, 1, 0,
            TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(1), job -> {
                Thread thread = new Thread(job, "caption-online");
                thread.setDaemon(true);
                return thread;
            });
    private static AuxOnlineClient client = new AuxOnlineClient();

    private record Entry(String text, long expires) {}
    private final LinkedHashMap<String, Entry> cache = new LinkedHashMap<>(128, .75f, true);
    private final String target;
    private final Consumer<Runnable> post;
    private final Runnable refresh;
    private final Consumer<AuxOnlineClient.Event> report;
    private CaptionSourceUnits snapshot;
    private AuxOnlineClient.Call active;
    private String input, lastState;
    private Future<?> future;

    AuxOnlineWindow(String target, Consumer<Runnable> post, Runnable refresh,
            Consumer<AuxOnlineClient.Event> report) {
        this.report = report;
        this.target = target;
        this.post = post;
        this.refresh = refresh;
    }

    void cancel() {
        lastState = null;
        if (active == null) return;
        report.accept(new AuxOnlineClient.Event("cancel", "superseded", 0, 0));
        active.cancel();
        active = null;
        future.cancel(true);
        IO.remove((Runnable) future);
    }

    List<CaptionAuxiliaryCue> advance(CaptionSourceUnits next, long at) {
        if (snapshot != null) {
            // A seek invalidates in-flight work but can reuse text within the same source.
            boolean replaced = snapshot.session() != next.session()
                    || !snapshot.sourceIdentity().equals(next.sourceIdentity())
                    || !snapshot.sourceLanguage().equals(next.sourceLanguage());
            if (replaced || snapshot.generation() != next.generation()) cancel();
            if (replaced) cache.clear();
        }
        snapshot = next;
        long now = System.nanoTime();
        Unit first = null;
        int count = 0;
        var cues = new ArrayList<CaptionAuxiliaryCue>(3);
        for (Unit unit : next.units()) {
            if (unit.startMs() > at + 8000 || count == 3) break;
            String text = unit.sourceText();
            if (unit.endMs() <= at || text == null || text.isBlank()) continue;
            count++;
            var entry = cache.get(text);
            if (entry == null || now >= entry.expires) {
                if (first == null) first = unit;
            } else if (!entry.text.isEmpty()) {
                cues.add(new CaptionAuxiliaryCue(unit.unitId(), unit.startMs(), unit.endMs(),
                        entry.text, false, null));
            }
        }
        if (active != null && (first == null || !first.sourceText().equals(input))) cancel();
        if (first != null && active == null) start(first);
        String state = !cues.isEmpty() ? "ready" : count == 0 ? "empty"
                : active != null ? "queued" : "unavailable";
        if (!state.equals(lastState)) {
            lastState = state;
            report.accept(new AuxOnlineClient.Event("window", state, 0, 0));
        }
        return cues;
    }

    private void start(Unit unit) {
        var events = new ArrayList<AuxOnlineClient.Event>(2);
        var call = new AuxOnlineClient.Call(events::add);
        var task = new AuxOnlineClient.Task(unit.unitId(), snapshot.sourceLanguage(), target, unit.sourceText());
        input = task.inputText();
        active = call;
        try {
            future = IO.submit(() -> {
                String result = client.translate(task, call);
                post.accept(() -> {
                    if (active != call) return;
                    active = null;
                    events.forEach(report);
                    cache.put(task.inputText(), new Entry(result, result.isEmpty()
                            ? System.nanoTime() + TimeUnit.SECONDS.toNanos(10) : Long.MAX_VALUE));
                    if (cache.size() > 128) cache.remove(cache.keySet().iterator().next());
                    refresh.run();
                });
            });
        } catch (RejectedExecutionException busy) {
            report.accept(new AuxOnlineClient.Event("queue", "full", 0, 0));
            active = null;
        }
    }
}
