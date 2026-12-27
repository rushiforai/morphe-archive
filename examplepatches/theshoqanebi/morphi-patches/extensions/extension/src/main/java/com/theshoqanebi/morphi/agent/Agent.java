package com.theshoqanebi.morphi.agent;

import android.content.Context;
import android.net.TrafficStats;
import android.os.SystemClock;
import android.util.Log;
import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * The connection to Data Explorer. The agent only makes outgoing requests, so
 * the app never opens a port. File requests arrive as heartbeat answers.
 *
 * <p>It runs either inside the open app, where the user confirms a code, or in
 * a process of its own after Data Explorer woke it with a ticket.
 */
final class Agent implements Runnable {
    static final String VERSION = "0.2.0";
    private static final int PROTOCOL = 1;
    private static final int MAX_WAIT_MS = 20000;
    private static final int PENDING_WAIT_MS = 2000;
    private static final int MAX_REGISTRATIONS = 3;
    private static final int MAX_DELAY_MS = 15000;

    /** A woken agent has no reason to exist without Data Explorer. */
    private static final int WOKEN_GIVE_UP_MS = 30000;

    private final Context context;
    private final Settings settings;
    private final LocalHttp http;
    private final Credentials credentials;
    private final FileServer files;

    /** Null in the agent's own process, which has no screen. */
    private final PairingPrompt prompt;

    private final JSONArray capabilities = new JSONArray();
    private final boolean woken;
    private Ticket ticket;
    private int registrations;
    private Turn turn;
    private volatile boolean stopping;

    Agent(Context context, Settings settings, int port, PairingPrompt prompt, Ticket ticket) {
        this.context = context;
        this.settings = settings;
        this.prompt = prompt;
        this.ticket = ticket;
        this.woken = ticket != null;
        this.http = new LocalHttp(port);
        if (settings.writable) capabilities.put("write");
        if (settings.writable && settings.explorerCertificate != null) capabilities.put("stopApp");
        this.credentials = new Credentials(context, VERSION + " " + capabilities);
        this.files =
                new FileServer(
                        new Directories(context),
                        settings.writable,
                        woken ? new AppStopper(context) : null);
    }

    /** Finishes the current request, then ends [run]. */
    void stop() {
        synchronized (this) {
            stopping = true;
            notifyAll();
        }
        http.cancel();
    }

    @Override
    public void run() {
        TrafficStats.setThreadStatsTag(0x4d6f);
        try {
            turn = new Turn(credentials.directory(), woken, http::cancel);
            boolean again = true;
            while (again) {
                http.allow();
                if (stopping) return;
                turn.take();
                // The other process may have registered meanwhile.
                credentials.reload();
                again = serve();
                if (!again && woken) disconnect();
                turn.release();
            }
        } catch (IOException e) {
            Log.w(AgentProvider.TAG, "Agent error", e);
        } catch (InterruptedException e) {
            // The process is ending.
        } finally {
            if (turn != null) turn.close();
        }
    }

    /** Returns true if the other process took over, false to end. */
    private boolean serve() throws IOException, InterruptedException {
        long delay = 1000;
        long lastContact = SystemClock.elapsedRealtime();
        while (!stopping) {
            if (turn.isLost()) {
                if (prompt != null) prompt.dismiss();
                return true;
            }
            try {
                if (!connect()) return false;
                if (!heartbeat()) return false;
                delay = 1000;
                lastContact = SystemClock.elapsedRealtime();
                continue;
            } catch (HttpFailure e) {
                boolean revoked = e.code.equals("revoked");
                if (revoked || e.code.equals("unknown_client")) {
                    credentials.forget();
                    if (prompt != null) prompt.dismiss();
                    // Without a ticket, ask again only when the user next opens the app.
                    if (revoked && ticket == null) {
                        Log.i(AgentProvider.TAG, "Access was revoked");
                        return false;
                    }
                    if (woken) continue;
                } else {
                    Log.w(AgentProvider.TAG, "Data Explorer refused: " + e.code);
                }
            } catch (IOException e) {
                if (!stopping) Log.d(AgentProvider.TAG, "Data Explorer is not reachable");
            } catch (JSONException | RuntimeException e) {
                Log.w(AgentProvider.TAG, "Agent error", e);
            }
            if (woken && SystemClock.elapsedRealtime() - lastContact > WOKEN_GIVE_UP_MS) {
                return false;
            }
            if (!turn.isLost()) pause(delay);
            delay = Math.min(delay * 2, MAX_DELAY_MS);
        }
        return false;
    }

    private synchronized void pause(long ms) throws InterruptedException {
        if (!stopping) wait(ms);
    }

    /** Makes sure there are credentials. Returns false if there is no way to get any. */
    private boolean connect() throws IOException, JSONException {
        boolean known = credentials.load();
        if (woken) {
            // Codes that nobody has compared yet cannot be confirmed here.
            if (known && credentials.confirmed()) return true;
            if (ticket == null) return false;
            try {
                register(ticket);
            } catch (HttpFailure e) {
                ticket = null; // Refused. Without an answer it can be tried again.
                throw e;
            }
            ticket = null;
            return true;
        }
        if (known) return true;
        if (registrations++ >= MAX_REGISTRATIONS) return false;
        register(null);
        return true;
    }

    private void register(Ticket with) throws IOException, JSONException {
        JSONObject body =
                new JSONObject()
                        .put("protocolVersion", PROTOCOL)
                        .put("packageName", context.getPackageName())
                        .put("agentVersion", VERSION)
                        .put("directories", files.describeRoots())
                        .put("capabilities", capabilities);
        JSONObject answer =
                with == null
                        ? http.post("/api/register", body)
                        : http.post("/api/register", body.put("ticketId", with.id), null, with.secret);
        // An answer signed with the ticket proves who is listening on the port.
        credentials.save(answer.getString("clientId"), answer.getString("secret"), with != null);
        Log.i(AgentProvider.TAG, "Registered with Data Explorer");
    }

    /** Returns false if the user refused, which ends the agent for this run. */
    private boolean heartbeat() throws IOException, JSONException, InterruptedException {
        if (!credentials.confirmed()) {
            // Registration proves nothing about who is listening on the port.
            // Until the user has compared the codes, no file is served.
            switch (prompt.ask(Signing.pairingCode(credentials.secret()))) {
                case REFUSED:
                    post("/api/disconnect", new JSONObject());
                    credentials.forget();
                    return false;
                case CONFIRMED:
                    credentials.save(credentials.clientId(), credentials.secret(), true);
                    break;
                default:
                    break;
            }
        }
        boolean serving = credentials.confirmed();
        JSONObject answer =
                http.postCancellable(
                        "/api/heartbeat",
                        new JSONObject().put("waitMs", serving ? MAX_WAIT_MS : PENDING_WAIT_MS),
                        credentials.clientId(),
                        credentials.secret());
        boolean pending = answer.getString("status").equals("pending");
        if (pending && ticket != null) {
            // The user chose this app in Data Explorer just now.
            credentials.forget();
            return true;
        }
        JSONArray requests = answer.getJSONArray("requests");
        for (int i = 0; i < requests.length(); i++) {
            // The app may have been frozen while the agent was woken.
            if (turn.isLost()) return true;
            JSONObject request = requests.getJSONObject(i);
            JSONObject result =
                    serving
                            ? files.answer(request)
                            : new JSONObject()
                                    .put("requestId", request.getString("id"))
                                    .put("error", "Confirm the pairing code in the app first");
            try {
                post("/api/result", result);
            } catch (HttpFailure e) {
                // The request timed out on the other side meanwhile.
                if (!e.code.equals("unknown_request")) throw e;
            }
        }
        // While pending the server answers at once, so pace the requests here.
        if (!serving || pending) pause(500);
        return true;
    }

    private void disconnect() {
        if (!credentials.load()) return;
        try {
            post("/api/disconnect", new JSONObject());
        } catch (IOException | JSONException e) {
            // Data Explorer is gone and will notice the silence.
        }
    }

    private JSONObject post(String path, JSONObject body) throws IOException, JSONException {
        return http.post(path, body, credentials.clientId(), credentials.secret());
    }
}
