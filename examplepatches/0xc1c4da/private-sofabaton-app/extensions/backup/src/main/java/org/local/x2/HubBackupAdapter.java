package org.local.x2;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import org.json.*;

/** Worker-thread facade over the stock single-listener, main-thread transport. */
final class HubBackupAdapter implements AutoCloseable {
    private static final Semaphore OWNER = new Semaphore(1);
    private final HubPort port;
    private final Executor main;
    private final String identity;
    private final Consumer<String> progress;
    private final long timeout;
    private volatile boolean cancelled;
    private boolean closed;
    volatile int acknowledged;
    volatile boolean dispatched;

    HubBackupAdapter(HubPort port, Executor main, String identity, Consumer<String> progress, long timeout)
            throws IOException {
        if (identity == null || !OWNER.tryAcquire()) throw new IOException("Disconnected or busy");
        this.port = port;
        this.main = main;
        this.identity = identity;
        this.progress = progress;
        this.timeout = timeout;
    }

    void cancel() { cancelled = true; }

    void check() throws InterruptedException {
        if (cancelled || closed) throw new InterruptedException();
    }

    private String call(Consumer<HubPort.Reply> request) throws Exception {
        check();
        CompletableFuture<String> result = new CompletableFuture<>();
        main.execute(() -> {
            try {
                if (result.isDone() || cancelled || !identity.equals(port.identity())) {
                    result.completeExceptionally(new IOException("Hub changed or interrupted"));
                    return;
                }
                request.accept(new HubPort.Reply() {
                    public void done(String json) {
                        if (json != null && identity.equals(port.identity())) result.complete(json);
                        else failed("");
                    }
                    public void failed(String reason) {
                        result.completeExceptionally(new IOException("Incomplete X2 response"));
                    }
                });
            } catch (RuntimeException e) {
                result.completeExceptionally(e);
            }
        });
        try {
            return result.get(timeout, TimeUnit.MILLISECONDS);
        } finally {
            result.cancel(false);
        }
    }

    @Override public void close() {
        if (closed) return;
        closed = true;
        cancelled = true;
        main.execute(() -> {
            try { port.cancel(); } finally { OWNER.release(); }
        });
    }

    private String read(String section, int id) throws Exception {
        return call(reply -> port.read(section,id,reply));
    }

    Snapshot snapshot() throws Exception {
        Snapshot result = Snapshot.connected(identity);
        JSONArray devices = new JSONArray(read("devices",0));
        JSONArray activities = new JSONArray(read("activities",0));
        Snapshot.require(devices.length() <= Snapshot.LIMIT && activities.length() <= Snapshot.LIMIT);
        int budget = Archive.MAX_BYTES;
        for (int i=0; i<devices.length()+activities.length(); i++) {
            boolean activity = i >= devices.length();
            JSONObject h = activity ? activities.getJSONObject(i-devices.length()) : devices.getJSONObject(i);
            progress.accept("Reading X2: " + (i+1) + " / " + (devices.length()+activities.length()));
            int id = Snapshot.field(h,"deviceid");
            if (!activity && !Snapshot.portable(Snapshot.field(h,"librarytype"))) {
                result.add(new Snapshot.Item(h,false,true));
                continue;
            }
            Map<String,JSONArray> parts = new LinkedHashMap<>();
            for (String part : Snapshot.PARTS) {
                if (part.equals("keys")) {
                    if (activity) break;
                    h.put("powermode",Integer.parseInt(read("power",id)));
                }
                String json = read(part,id);
                budget -= json.length();
                Snapshot.require(budget >= 0);
                parts.put(part,new JSONArray(json));
            }
            result.add(Snapshot.Item.from(h,activity,parts));
        }
        result.validate();
        check();
        return result;
    }

    interface SafetyCopy { void saveAndVerify(Snapshot current) throws Exception; }

    void apply(Merge plan, SafetyCopy safety) throws Exception {
        if (!plan.ready()) throw new IllegalStateException();
        check();
        safety.saveAndVerify(plan.target);
        progress.accept("Rechecking the connected X2…");
        if (!snapshot().encode().equals(plan.target.encode())) throw new IOException("Target changed");
        for (Merge.Write write : plan.writes) {
            progress.accept("Writing X2: " + (acknowledged+1) + " / " + plan.writes.size());
            String ack = call(reply -> {
                dispatched = true;
                port.write(write.section,write.json,reply);
            });
            if (!"true".equals(ack)) throw new IOException("Missing acknowledgement");
            acknowledged++;
        }
        progress.accept("Verifying X2 configuration…");
        if (!snapshot().encode().equals(plan.expected.encode())) throw new IOException("Read-back changed");
        if (!"true".equals(call(port::sync))) throw new IOException("Sync failed");
    }
}
