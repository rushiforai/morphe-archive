package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import app.ra1nify.f4t.extension.twitter.backend.HarpyLoginTransport;

/**
 * Harpy-owned login client for X's OCF task protocol. All transport goes through
 * the host-free HarpyLoginTransport facade (host Retrofit Call.Factory);
 * no custom API key is used and no stock login UI is involved.
 */
final class StockLoginClient {

    private static final String TAG = "F4TLogin";
    private static final String TASK_URL = "https://api.x.com/1.1/onboarding/task.json";
    private static final String GUEST_URL = "https://api.x.com/1.1/guest/activate.json";

    private static volatile String cachedGuestToken;
    private static volatile long cachedGuestTokenAt;
    // Single lock for pendingInputs, chainSubtasks and the guest-token cache.
    private static final Object STATE_LOCK = new Object();

    interface Callback {
        void onStep(LoginStep step);

        void onSuccess(LoginAccount account);

        void onError(String message, boolean retryable);
    }

    static final class LoginLink {
        String id = "";
        String label = "";
        String type = "";
        String url = "";
        String subtaskId = "";
    }

    static final class LoginAction {
        String label = "";
        LoginLink link;
    }

    static final class LoginOption {
        String id = "";
        String label = "";
    }

    static final class LoginRecommendation {
        long userId;
        String name = "";
        String screenName = "";
        String avatarUrl = "";
        String socialText = "";
        boolean checkedByDefault;
    }

    static final class LoginMediaSource {
        String subtaskId = "";
        String key = "";
        String style = "";
    }

    static final class LoginStep {
        String kind = "";
        String subtaskId = "";
        String title = "";
        String subtitle = "";
        String hint = "";
        String prefill = "";
        String email = "";
        String phone = "";
        String countryCode = "";
        boolean secret;
        int maxLength;
        LoginLink nextLink;
        LoginLink skipLink;
        LoginLink cancelLink;
        LoginLink failLink;
        final List<LoginAction> actions = new ArrayList<>();
        final List<LoginOption> options = new ArrayList<>();
        String dataType = "";
        long waitTimeMs;
        String raw = "";
        // Signup / onboarding fields.
        String identifierMode = "";
        String nameHint = "";
        String emailHint = "";
        String phoneHint = "";
        String birthdayHint = "";
        String birthdayExplanation = "";
        boolean ignoreBirthday;
        LoginLink emailNextLink;
        String jsInstrumentationUrl = "";
        long jsInstrumentationTimeoutMs;
        String reviewName = "";
        String reviewEmail = "";
        String reviewPhone = "";
        String reviewBirthday = "";
        LoginLink editNameLink;
        LoginLink editEmailLink;
        LoginLink editPhoneLink;
        LoginLink editBirthdayLink;
        String provider = "";
        String state = "";
        long flowAccountUserId;
        final List<LoginRecommendation> recommendations = new ArrayList<>();
        final List<LoginMediaSource> mediaSources = new ArrayList<>();
    }

    static final class LoginAccount {
        long userId;
        String name = "";
        String screenName = "";
        String oauthToken = "";
        String oauthTokenSecret = "";
        String knownDeviceToken = "";
        String authToken = "";
        String raw = "";
    }

    private final Context context;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ConcurrentHashMap<String, JSONObject> submittedInputs =
            new ConcurrentHashMap<>();
    private final List<JSONObject> pendingInputs = new ArrayList<>();
    private final List<JSONObject> chainSubtasks = new ArrayList<>();
    private Callback callback;
    private Object callFactory;
    private String flowToken;
    private String att;
    private String lastPayload;
    private volatile boolean hostGuestSeeded;
    private boolean busy;
    private volatile boolean cancelled;
    private boolean succeeded;
    private int flowGeneration;
    private LoginAccount savedAccount;

    StockLoginClient(Context context) {
        this.context = context != null ? context.getApplicationContext() : null;
    }

    void start(Object factory, Callback cb) {
        final int generation;
        synchronized (this) {
            flowGeneration++;
            generation = flowGeneration;
            cancelled = false;
            succeeded = false;
            callback = cb;
            callFactory = factory;
            flowToken = null;
            att = null;
            lastPayload = null;
            hostGuestSeeded = false;
            savedAccount = null;
            submittedInputs.clear();
            synchronized (STATE_LOCK) {
                pendingInputs.clear();
                chainSubtasks.clear();
            }
            busy = true;
        }
        if (factory == null) {
            fail("login transport unavailable", false);
            return;
        }
        HarpyLoginTransport.runBackground(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGeneration(generation)) return;
                HarpyLoginTransport.ensureOAuth2BearerGrant(callFactory);
                ensureGuestToken(false);
                HarpyLoginTransport.primeHardwareAttestation(callFactory);
                try {
                    JSONObject payload = new JSONObject();
                    payload.put("flow_name", "login");
                    payload.put("subtask_inputs", new JSONArray());
                    payload.put("subtask_versions", buildSubtaskVersions());
                    sendPayload(payload, generation);
                } catch (Throwable t) {
                    failForGeneration(generation,
                            "login request build failed: " + t.getMessage(), true);
                }
            }
        });
    }

    private int currentGeneration() {
        synchronized (this) {
            return flowGeneration;
        }
    }

    private boolean isCurrentGeneration(int generation) {
        synchronized (this) {
            return generation == flowGeneration && !cancelled;
        }
    }

    void retry() {
        final String payload;
        final int generation;
        synchronized (this) {
            if (busy || cancelled) return;
            payload = lastPayload;
            generation = flowGeneration;
            busy = true;
        }
        if (payload == null) {
            fail("no login request to retry", false);
            return;
        }
        HarpyLoginTransport.runBackground(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGeneration(generation)) return;
                synchronized (STATE_LOCK) {
                    pendingInputs.clear();
                }
                ensureGuestToken(true);
                executePayload(payload, generation);
            }
        });
    }

    void cancel() {
        synchronized (this) {
            cancelled = true;
            callback = null;
        }
    }

    /** Sends one SubtaskInput with the supplied input field object and clicked link. */
    void submit(final String kind, final String subtaskId, final JSONObject inputFields,
                final LoginLink clickedLink) {
        if (cancelled) return;
        final int generation = currentGeneration();
        try {
            String sid = subtaskId != null ? subtaskId : "";
            if (inputFields != null && !sid.isEmpty()) {
                try {
                    submittedInputs.put(sid, new JSONObject(inputFields.toString()));
                } catch (Throwable ignored) {
                }
            }
            JSONObject subtaskInput = new JSONObject();
            subtaskInput.put("subtask_id", sid);
            subtaskInput.put(kind, inputFields);
            submitRaw(subtaskInput, clickedLink, generation);
        } catch (Throwable t) {
            fail("login input build failed: " + t.getMessage(), false);
        }
    }

    /** Handles the collected input/link on the background thread. */
    private void submitRaw(final JSONObject subtaskInput, final LoginLink clickedLink,
                           final int generation) {
        synchronized (this) {
            if (busy || cancelled) return;
            busy = true;
        }
        HarpyLoginTransport.runBackground(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGeneration(generation)) return;
                handleActionFromBackground(subtaskInput, clickedLink, generation);
            }
        });
    }

    private void handleActionFromBackground(JSONObject subtaskInput, LoginLink link,
                                            int generation) {
        if (!isCurrentGeneration(generation)) return;
        addPendingInput(subtaskInput);
        if (link != null && "SUBTASK".equalsIgnoreCase(link.type)) {
            String targetId = firstNonEmpty(link.subtaskId, link.id);
            JSONObject target = findChainSubtask(targetId);
            if (target != null) {
                Log.i(TAG, "login local subtask target=" + targetId);
                processSubtask(target, generation);
                return;
            }
            Log.w(TAG, "login local subtask target not found id=" + targetId);
        }
        sendPendingInputs(generation);
    }

    private void addPendingInput(JSONObject input) {
        if (input == null) return;
        synchronized (STATE_LOCK) {
            String sid = input.optString("subtask_id", "");
            if (!sid.isEmpty()) {
                for (int i = 0; i < pendingInputs.size(); i++) {
                    JSONObject existing = pendingInputs.get(i);
                    if (existing != null
                            && sid.equals(existing.optString("subtask_id", ""))) {
                        pendingInputs.set(i, input);
                        return;
                    }
                }
            }
            pendingInputs.add(input);
        }
    }

    private void rememberChainSubtask(JSONObject item) {
        if (item == null) return;
        synchronized (STATE_LOCK) {
            String id = item.optString("subtask_id", "");
            if (!id.isEmpty()) {
                for (int i = chainSubtasks.size() - 1; i >= 0; i--) {
                    JSONObject existing = chainSubtasks.get(i);
                    if (existing != null && id.equals(existing.optString("subtask_id", ""))) {
                        chainSubtasks.remove(i);
                    }
                }
            }
            chainSubtasks.add(item);
        }
    }

    private JSONObject findChainSubtask(String id) {
        if (id == null || id.isEmpty()) return null;
        synchronized (STATE_LOCK) {
            for (int i = chainSubtasks.size() - 1; i >= 0; i--) {
                JSONObject item = chainSubtasks.get(i);
                if (item != null && id.equals(item.optString("subtask_id", ""))) return item;
            }
            return null;
        }
    }

    private void sendPendingInputs(int generation) {
        if (!isCurrentGeneration(generation)) return;
        try {
            JSONArray inputs = new JSONArray();
            synchronized (STATE_LOCK) {
                for (int i = 0; i < pendingInputs.size(); i++) {
                    JSONObject input = pendingInputs.get(i);
                    if (input != null) inputs.put(input);
                }
                pendingInputs.clear();
            }
            JSONObject payload = buildRequestPayload(inputs);
            sendPayload(payload, generation);
        } catch (Throwable t) {
            failForGeneration(generation,
                    "login continuation failed: " + t.getMessage(), false);
        }
    }

    private JSONObject buildRequestPayload(JSONArray inputs) throws Exception {
        JSONObject payload = new JSONObject();
        final String token;
        synchronized (this) {
            token = flowToken;
        }
        if (token != null && !token.isEmpty()) payload.put("flow_token", token);
        payload.put("subtask_inputs", inputs != null ? inputs : new JSONArray());
        payload.put("subtask_versions", buildSubtaskVersions());
        return payload;
    }

    private void sendPayload(JSONObject payload, int generation) {
        String encoded = payload.toString();
        synchronized (this) {
            lastPayload = encoded;
        }
        executePayload(encoded, generation);
    }

    private void executePayload(final String payload, final int generation) {
        executePayload(payload, true, generation);
    }

    private void executePayload(final String payload, boolean allowGuestRefreshForAuth,
                                final int generation) {
        if (!isCurrentGeneration(generation)) return;
        // Avoid duplicating X-Guest-Token when com.x.oauth.d already adds it via addHeader.
        String guestHeader = hostGuestSeeded ? null : currentGuestToken();
        String url = TASK_URL;
        HarpyLoginTransport.HttpResult res = HarpyLoginTransport.postLoginJson(
                callFactory, url, payload, att, guestHeader);
        if (!isCurrentGeneration(generation)) return;
        if (res != null && res.att != null && !res.att.isEmpty()) {
            att = res.att;
        }
        if (res == null) {
            Log.w(TAG, "login task network failure");
            failForGeneration(generation,
                    HarpyI18n.t("login.network_failure", "login network failure"), true);
            return;
        }
        Log.i(TAG, "login task http=" + res.code + " ok=" + res.ok);
        if (!res.ok) {
            if (allowGuestRefreshForAuth && (res.code == 401 || res.code == 403)) {
                Log.i(TAG, "login task auth rejected; refreshing guest token");
                ensureGuestToken(true);
                if (isCurrentGeneration(generation)) {
                    executePayload(payload, false, generation);
                }
                return;
            }
            String message = extractErrorMessage(res);
            if (message == null || message.isEmpty()) {
                message = res.code == 0
                        ? "network error"
                        : ("login failed (HTTP " + res.code + ")");
            }
            boolean retryable = res.code == 0 || res.code == 408 || res.code == 429
                    || res.code >= 500;
            Log.w(TAG, "task http error code=" + res.code
                    + " hostGuest=" + hostGuestSeeded
                    + " guestHdr=" + (guestHeader != null && !guestHeader.isEmpty())
                    + " attHdr=" + (att != null && !att.isEmpty())
                    + " url=" + url
                    + " msg=" + message);
            failForGeneration(generation, message, retryable);
            return;
        }
        JSONObject json = res.json;
        if (json == null) {
            failForGeneration(generation,
                    HarpyI18n.t("login.response_not_json", "login response was not JSON"),
                    true);
            return;
        }
        if (json.has("flow_token")) {
            String ft = json.optString("flow_token", "");
            if (!ft.isEmpty()) flowToken = ft;
        }
        JSONObject error = json.optJSONObject("error");
        if (error != null) {
            String msg = firstNonEmpty(error.optString("error_string", ""),
                    error.optString("message", ""),
                    error.optString("error_code", ""), "login failed");
            failForGeneration(generation, msg, false);
            return;
        }
        JSONArray errors = json.optJSONArray("errors");
        if (errors != null && errors.length() > 0) {
            JSONObject firstError = errors.optJSONObject(0);
            String msg = firstError != null ? firstError.optString("message", "") : "";
            if (!msg.isEmpty()) {
                failForGeneration(generation, msg, false);
                return;
            }
        }
        JSONArray subtasks = json.optJSONArray("subtasks");
        if (subtasks == null || subtasks.length() == 0) {
            String status = json.optString("status", "");
            failForGeneration(generation, status.isEmpty()
                    ? HarpyI18n.t("login.ended_unexpectedly", "login ended unexpectedly")
                    : HarpyI18n.tf("login.ended_unexpectedly_status",
                            "login ended unexpectedly (%s)", status), false);
            return;
        }
        JSONObject first = null;
        for (int i = 0; i < subtasks.length(); i++) {
            JSONObject item = subtasks.optJSONObject(i);
            if (item == null) continue;
            rememberChainSubtask(item);
            if (first == null) first = item;
        }
        if (first == null) {
            failForGeneration(generation, "login response had no subtask", false);
            return;
        }
        processSubtask(first, generation);
    }

    private void processSubtask(JSONObject subtask, int generation) {
        if (!isCurrentGeneration(generation)) return;
        String kind = findKind(subtask);
        JSONObject body = kind != null ? subtask.optJSONObject(kind) : null;
        if (body == null) body = new JSONObject();
        if ("open_account".equals(kind)) {
            LoginAccount account = parseAccount(body);
            saveAccount(account, parseLink(body, "next_link"), generation);
            return;
        }
        if ("check_logged_in_account".equals(kind)) {
            handleCheckLoggedInAccount(subtask, body, generation);
            return;
        }
        if ("app_attestation".equals(kind)) {
            handleAppAttestation(subtask, body, generation);
            return;
        }
        if ("app_locale_update".equals(kind)) {
            handleAppLocaleUpdate(subtask, generation);
            return;
        }
        if ("wait_spinner".equals(kind)) {
            long waitMs = 0L;
            if (!body.isNull("wait_time_ms")) {
                waitMs = body.optLong("wait_time_ms", 0L);
            }
            if (waitMs < 0L) waitMs = 0L;
            if (waitMs > 15000L) waitMs = 15000L;
            if (waitMs > 0L) {
                try {
                    Thread.sleep(waitMs);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
            if (!isCurrentGeneration(generation)) return;
            handleActionFromBackground(null, parseLink(body, "next_link"), generation);
            return;
        }
        if ("fetch_persisted_data".equals(kind)) {
            LoginLink failLink = parseLink(body, "fail_link");
            LoginLink nextLink = parseLink(body, "next_link");
            LoginLink target = failLink != null ? failLink : nextLink;
            try {
                JSONObject fields = new JSONObject();
                fields.put("link", target != null && target.id != null ? target.id : "");
                JSONObject input = new JSONObject();
                input.put("subtask_id", firstNonEmpty(subtask.optString("subtask_id", ""),
                        body.optString("subtask_id", "")));
                input.put("fetch_persisted_data", fields);
                handleActionFromBackground(input, target, generation);
            } catch (Throwable t) {
                failForGeneration(generation,
                        "persisted data failed: " + t.getMessage(), false);
            }
            return;
        }
        if ("open_home_timeline".equals(kind) || "end_flow".equals(kind)
                || "update_users".equals(kind) || "open_link".equals(kind)) {
            if (savedAccount != null) {
                finishSuccess(generation, savedAccount);
            } else {
                failForGeneration(generation,
                        HarpyI18n.t("login.finished_without_credentials",
                                "login finished without account credentials"), false);
            }
            return;
        }
        if (kind == null || kind.isEmpty()) {
            failForGeneration(generation, "unsupported login response", false);
            return;
        }
        if (!isSupportedKind(kind)) {
            Log.w(TAG, "unsupported login subtask kind=" + kind);
            failForGeneration(generation, unsupportedMessage(kind), false);
            return;
        }
        LoginStep step = parseStep(subtask, kind, body);
        emitStep(step, generation);
    }

    private void handleAppAttestation(JSONObject subtask, JSONObject body, int generation) {
        LoginLink nextLink = parseLink(body, "next_link");
        if (nextLink == null || nextLink.id == null || nextLink.id.isEmpty()) {
            failForGeneration(generation, "attestation step had no next link", false);
            return;
        }
        String token = HarpyLoginTransport.acquireHostAttestationToken(callFactory);
        if (!isCurrentGeneration(generation)) return;
        if (token == null || token.trim().isEmpty()) {
            Log.w(TAG, "host attestation token unavailable");
            failForGeneration(generation,
                    "device attestation check failed; try again", true);
            return;
        }
        try {
            JSONObject linkObj = new JSONObject();
            linkObj.put("link", nextLink.id);
            JSONObject fields = new JSONObject();
            fields.put("link", linkObj);
            fields.put("attestation_token", token.trim());
            JSONObject input = new JSONObject();
            input.put("subtask_id", firstNonEmpty(subtask.optString("subtask_id", ""),
                    body.optString("subtask_id", "")));
            input.put("app_attestation", fields);
            handleActionFromBackground(input, nextLink, generation);
        } catch (Throwable t) {
            failForGeneration(generation,
                    "attestation continuation failed: " + t.getMessage(), false);
        }
    }

    private void handleCheckLoggedInAccount(JSONObject subtask, JSONObject body,
                                            int generation) {
        LoginLink falseLink = parseLink(body, "false_link");
        if (falseLink == null || falseLink.id == null || falseLink.id.isEmpty()) {
            failForGeneration(generation, "check login step had no link", false);
            return;
        }
        try {
            JSONObject fields = new JSONObject();
            fields.put("link", falseLink.id);
            JSONObject input = new JSONObject();
            input.put("subtask_id", firstNonEmpty(subtask.optString("subtask_id", ""),
                    body.optString("subtask_id", "")));
            input.put("check_logged_in_account", fields);
            handleActionFromBackground(input, falseLink, generation);
        } catch (Throwable t) {
            failForGeneration(generation,
                    "check login step failed: " + t.getMessage(), false);
        }
    }

    private void handleAppLocaleUpdate(JSONObject subtask, int generation) {
        try {
            String sid = firstNonEmpty(subtask.optString("subtask_id", ""),
                    subtask.optJSONObject("app_locale_update") != null
                            ? subtask.optJSONObject("app_locale_update")
                            .optString("subtask_id", "") : "");
            JSONObject input = new JSONObject();
            input.put("subtask_id", sid);
            handleActionFromBackground(input, null, generation);
        } catch (Throwable t) {
            failForGeneration(generation,
                    "locale update failed: " + t.getMessage(), false);
        }
    }

    private void saveAccount(final LoginAccount account, final LoginLink nextLink,
                             final int generation) {
        if (!isCurrentGeneration(generation)) return;
        if (account == null || account.userId <= 0L
                || account.oauthToken.isEmpty() || account.oauthTokenSecret.isEmpty()) {
            failForGeneration(generation,
                    "login response did not include a usable session", false);
            return;
        }
        HarpyAccount.saveLoggedInAccount(context, account.userId, account.name,
                account.screenName, account.oauthToken, account.oauthTokenSecret,
                account.knownDeviceToken,
                new HarpyAccount.LoginSaveCallback() {
                    @Override
                    public void onSaved(long userId, String name, String screenName) {
                        if (!isCurrentGeneration(generation)) return;
                        LoginAccount out = new LoginAccount();
                        out.userId = userId;
                        out.name = name;
                        out.screenName = screenName;
                        out.oauthToken = account.oauthToken;
                        out.oauthTokenSecret = account.oauthTokenSecret;
                        out.knownDeviceToken = account.knownDeviceToken;
                        savedAccount = out;
                        if (nextLink != null && nextLink.id != null
                                && !nextLink.id.isEmpty()) {
                            continueAfterAccount(out, nextLink, generation);
                            return;
                        }
                        finishSuccess(generation, out);
                    }

                    @Override
                    public void onError(String message) {
                        failForGeneration(generation,
                                message != null ? message : "could not save login session",
                                false);
                    }
                });
    }

    private void continueAfterAccount(final LoginAccount account, final LoginLink nextLink,
                                      final int generation) {
        if (account == null || nextLink == null) return;
        HarpyLoginTransport.runBackground(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGeneration(generation)) return;
                String type = nextLink.type != null ? nextLink.type.trim() : "";
                if ("SUBTASK".equalsIgnoreCase(type)) {
                    String targetId = firstNonEmpty(nextLink.subtaskId, nextLink.id);
                    JSONObject target = findChainSubtask(targetId);
                    if (target != null) {
                        synchronized (StockLoginClient.this) {
                            busy = true;
                        }
                        processSubtask(target, generation);
                        return;
                    }
                    finishSuccess(generation, account);
                    return;
                }
                if (!type.isEmpty() && !"TASK".equalsIgnoreCase(type)) {
                    finishSuccess(generation, account);
                    return;
                }
                synchronized (StockLoginClient.this) {
                    busy = true;
                }
                try {
                    synchronized (STATE_LOCK) {
                        pendingInputs.clear();
                    }
                    JSONArray inputs = new JSONArray();
                    JSONObject payload = buildRequestPayload(inputs);
                    sendPayload(payload, generation);
                } catch (Throwable t) {
                    failForGeneration(generation,
                            "login continuation failed: " + t.getMessage(), true);
                }
            }
        });
    }

    private void finishSuccess(final int generation, final LoginAccount out) {
        synchronized (this) {
            if (generation != flowGeneration) return;
            busy = false;
            succeeded = true;
        }
        if (cancelled) return;
        main.post(new Runnable() {
            @Override
            public void run() {
                if (generation != currentGeneration() || cancelled) return;
                Callback cb = callback;
                if (cb != null) cb.onSuccess(out);
            }
        });
    }

    private LoginStep parseStep(JSONObject subtask, String kind, JSONObject body) {
        LoginStep step = new LoginStep();
        step.kind = kind != null ? kind : "";
        step.subtaskId = firstNonEmpty(subtask.optString("subtask_id", ""),
                body.optString("subtask_id", ""));
        step.raw = subtask.toString();
        step.title = firstNonEmpty(rich(body, "primary_text"),
                headerRich(body, "primary_text"), rich(body, "header"));
        step.subtitle = firstNonEmpty(rich(body, "secondary_text"),
                rich(body, "detail_text"), joinRich(body.optJSONArray("detail_texts")),
                headerRich(body, "secondary_text"));
        step.hint = firstNonEmpty(plain(body, "hint"), plain(body, "hint_text"),
                rich(body, "hint_text"), rich(body, "hint"));
        step.prefill = "enter_text".equals(kind) ? plain(body, "default_text") : "";
        step.secret = "enter_password".equals(kind);
        step.maxLength = body.optInt("max_length", 0);
        step.email = resolveDataReference(body, "email");
        step.phone = resolveDataReference(body, "phone_number");
        step.countryCode = resolveCountryCode(body);
        step.nextLink = parseLink(body, "next_link");
        step.skipLink = parseLink(body, "skip_link");
        step.cancelLink = parseLink(body, "cancel_link");
        step.failLink = parseLink(body, "fail_link");
        step.jsInstrumentationTimeoutMs = body.optLong("timeout_ms", 0L);
        if ("cta".equals(kind)) {
            step.title = firstNonEmpty(headerRich(body, "primary_text"),
                    rich(body, "primary_text"), rich(body, "header"));
            step.subtitle = firstNonEmpty(rich(body, "secondary_text"),
                    rich(body, "detail_text"), rich(body, "footer_text"),
                    headerRich(body, "secondary_text"));
            addAction(step, parseLink(body, "primary_action_link"), step.title);
            addAction(step, parseLink(body, "secondary_action_link"), "");
            JSONArray buttons = body.optJSONArray("buttons");
            if (buttons != null) {
                for (int i = 0; i < buttons.length(); i++) {
                    JSONObject b = buttons.optJSONObject(i);
                    if (b == null) continue;
                    LoginLink link = parseLinkObject(b.optJSONObject("navigation_link"));
                    if (link != null) {
                        addAction(step, link, firstNonEmpty(link.label, ""));
                    }
                }
            }
        } else if ("alert_dialog".equals(kind)) {
            if (step.nextLink == null) step.nextLink = parseLink(body, "dismiss_link");
            if (step.nextLink == null) step.nextLink = parseLink(body, "cancel_link");
        } else if ("choice_selection".equals(kind)) {
            parseChoices(step, body);
        } else if ("action_list".equals(kind)) {
            parseActionList(step, body);
        } else if ("one_tap".equals(kind)) {
            step.title = firstNonEmpty(step.title,
                    HarpyI18n.t("login.title_identifier", "sign in with X"));
            addAction(step, step.nextLink, HarpyI18n.t("login.skip_google",
                    "continue without Google"));
        } else if ("sign_up".equals(kind)) {
            parseSignupStep(step, body);
        } else if ("sign_up_review".equals(kind)) {
            parseSignupReviewStep(step, body);
        } else if ("enter_date".equals(kind)) {
            step.title = firstNonEmpty(step.title,
                    headerRich(body, "primary_text"), rich(body, "primary_text"));
            step.subtitle = firstNonEmpty(step.subtitle,
                    rich(body, "detail_text"), headerRich(body, "secondary_text"));
            step.hint = firstNonEmpty(step.hint, plain(body, "hint_text"),
                    rich(body, "hint_text"));
            step.prefill = resolveDateReference(body, "date");
        } else if ("single_sign_on".equals(kind)) {
            step.provider = body.optString("provider", "");
            step.state = body.optString("state", "");
            if (step.skipLink == null) {
                step.skipLink = step.cancelLink != null ? step.cancelLink : step.failLink;
            }
        } else if ("in_app_notification".equals(kind)) {
            JSONObject msg = body.optJSONObject("message");
            if (msg != null) {
                step.subtitle = firstNonEmpty(step.subtitle,
                        rich(msg, "text"), plain(msg, "text"));
            }
            step.waitTimeMs = body.optLong("wait_time_ms", 0L);
        } else if ("js_instrumentation".equals(kind)) {
            step.jsInstrumentationUrl = body.optString("url", "");
        } else if ("user_recommendations_list".equals(kind)) {
            step.title = firstNonEmpty(step.title,
                    HarpyI18n.t("login.recommendations_title",
                            "follow recommendations"));
            parseRecommendations(step, body);
        } else if ("user_recommendations_urt".equals(kind)) {
            step.title = firstNonEmpty(step.title,
                    HarpyI18n.t("login.recommendations_title",
                            "follow recommendations"));
        } else if ("upload_media".equals(kind)) {
            step.title = firstNonEmpty(step.title,
                    HarpyI18n.t("login.title_upload_media", "profile photo"));
            JSONArray sources = body.optJSONArray("sources");
            if (sources != null) {
                for (int i = 0; i < sources.length(); i++) {
                    JSONObject source = sources.optJSONObject(i);
                    if (source == null) continue;
                    LoginMediaSource media = new LoginMediaSource();
                    JSONObject ref = source.optJSONObject("media_data_reference");
                    if (ref != null) {
                        media.subtaskId = ref.optString("subtask_id", "");
                        media.key = ref.optString("key", "");
                    }
                    media.style = source.optString("style", "");
                    step.mediaSources.add(media);
                }
            }
        }
        if (savedAccount != null) {
            step.flowAccountUserId = savedAccount.userId;
        }
        return step;
    }

    private void parseSignupStep(LoginStep step, JSONObject body) {
        step.title = firstNonEmpty(plain(body, "primary_text"),
                rich(body, "primary_text"), step.title);
        step.subtitle = firstNonEmpty(plain(body, "secondary_text"),
                rich(body, "secondary_text"), step.subtitle);
        step.identifierMode = body.optString("allowed_identifiers", "");
        step.nameHint = firstNonEmpty(plain(body, "name_hint"),
                rich(body, "name_hint"));
        step.emailHint = firstNonEmpty(plain(body, "email_hint"),
                rich(body, "email_hint"));
        step.phoneHint = firstNonEmpty(plain(body, "phone_hint"),
                rich(body, "phone_hint"));
        step.hint = firstNonEmpty(plain(body, "phone_email_hint"),
                rich(body, "phone_email_hint"), step.hint);
        step.birthdayHint = firstNonEmpty(plain(body, "birthday_hint"),
                rich(body, "birthday_hint"));
        step.birthdayExplanation = firstNonEmpty(
                plain(body, "birthday_explanation"),
                rich(body, "birthday_explanation"));
        step.ignoreBirthday = body.optBoolean("ignore_birthday", false);
        step.emailNextLink = parseLink(body, "email_next_link");
        JSONObject js = body.optJSONObject("js_instrumentation");
        if (js != null) step.jsInstrumentationUrl = js.optString("url", "");
        if (step.nextLink == null) step.nextLink = parseLink(body, "next_link");
    }

    private void parseSignupReviewStep(LoginStep step, JSONObject body) {
        step.title = firstNonEmpty(rich(body, "primary_text"),
                plain(body, "primary_text"), step.title);
        step.subtitle = firstNonEmpty(rich(body, "detail_text"),
                plain(body, "detail_text"), step.subtitle);
        step.reviewName = resolveDataReference(body, "name");
        step.reviewEmail = resolveDataReference(body, "email");
        step.reviewPhone = resolveDataReference(body, "phone_number");
        step.reviewBirthday = resolveDateReference(body, "birthday");
        step.emailNextLink = parseLink(body, "email_next_link");
        LoginLink phoneNext = parseLink(body, "phone_next_link");
        if (step.emailNextLink != null && !step.reviewEmail.isEmpty()) {
            step.nextLink = step.emailNextLink;
        } else if (phoneNext != null) {
            step.nextLink = phoneNext;
        } else if (step.emailNextLink != null) {
            step.nextLink = step.emailNextLink;
        }
        step.editNameLink = parseLink(body, "name_edit_link");
        step.editEmailLink = parseLink(body, "email_edit_link");
        step.editPhoneLink = parseLink(body, "phone_edit_link");
        step.editBirthdayLink = parseLink(body, "birthday_edit_link");
    }

    private void parseRecommendations(LoginStep step, JSONObject body) {
        JSONArray groups = body.optJSONArray("groups");
        if (groups == null) return;
        for (int i = 0; i < groups.length(); i++) {
            JSONObject group = groups.optJSONObject(i);
            if (group == null) continue;
            JSONArray items = group.optJSONArray("items");
            if (items == null) continue;
            for (int j = 0; j < items.length(); j++) {
                JSONObject item = items.optJSONObject(j);
                if (item == null) continue;
                JSONObject user = item.optJSONObject("user");
                LoginRecommendation rec = new LoginRecommendation();
                rec.userId = parseLong(item.opt("user_id"));
                if (rec.userId <= 0L) rec.userId = parseLong(item.optString("user_id_str", ""));
                if (rec.userId <= 0L && user != null) {
                    rec.userId = parseLong(user.opt("id"));
                    if (rec.userId <= 0L) rec.userId = parseLong(user.optString("id_str", ""));
                }
                if (user != null) {
                    rec.name = user.optString("name", "");
                    rec.screenName = user.optString("screen_name", "");
                    rec.avatarUrl = firstNonEmpty(user.optString("profile_image_url_https", ""),
                            user.optString("profile_image_url", ""));
                }
                rec.socialText = item.optString("social_text", "");
                rec.checkedByDefault = item.optBoolean("checked_by_default", false);
                if (rec.userId > 0L) step.recommendations.add(rec);
            }
        }
    }

    private void addAction(LoginStep step, LoginLink link, String fallbackLabel) {
        if (link == null || link.id == null || link.id.isEmpty()) return;
        for (int i = 0; i < step.actions.size(); i++) {
            LoginAction existing = step.actions.get(i);
            if (existing.link != null && link.id.equals(existing.link.id)) return;
        }
        LoginAction action = new LoginAction();
        action.link = link;
        action.label = firstNonEmpty(link.label, fallbackLabel);
        step.actions.add(action);
    }

    private void parseChoices(LoginStep step, JSONObject body) {
        JSONArray choices = body.optJSONArray("choices");
        if (choices == null) return;
        for (int i = 0; i < choices.length(); i++) {
            JSONObject c = choices.optJSONObject(i);
            if (c == null) continue;
            LoginOption option = new LoginOption();
            option.id = c.optString("id", "");
            option.label = firstNonEmpty(rich(c, "text"), plain(c, "text"),
                    plain(c, "label"), option.id);
            if (!option.id.isEmpty()) step.options.add(option);
        }
    }

    private void parseActionList(LoginStep step, JSONObject body) {
        JSONArray items = body.optJSONArray("action_items");
        if (items == null) return;
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            JSONObject data = item.optJSONObject("action_data");
            if (data == null) continue;
            JSONObject textData = data.optJSONObject("text_data");
            JSONObject linkData = data.optJSONObject("link_data");
            String label = textData != null
                    ? firstNonEmpty(rich(textData, "text"), plain(textData, "text")) : "";
            LoginLink link = null;
            if (linkData != null) {
                link = parseLinkObject(linkData.optJSONObject("link"));
                if (link == null) {
                    String linkId = firstNonEmpty(linkData.optString("link_id", ""),
                            linkData.optString("link", ""));
                    if (!linkId.isEmpty()) {
                        link = new LoginLink();
                        link.id = linkId;
                    }
                }
            }
            if (link == null || link.id == null || link.id.isEmpty()) continue;
            if (label.isEmpty()) label = firstNonEmpty(link.label, link.id);
            if (label.isEmpty()) continue;
            LoginAction action = new LoginAction();
            action.label = label;
            action.link = link;
            step.actions.add(action);
        }
    }

    private void emitStep(final LoginStep step, final int generation) {
        synchronized (this) {
            if (generation != flowGeneration) return;
            busy = false;
        }
        final Callback cb = callback;
        if (cb == null || cancelled) return;
        Log.i(TAG, "login step kind=" + step.kind + " subtask=" + step.subtaskId
                + " actions=" + step.actions.size());
        main.post(new Runnable() {
            @Override
            public void run() {
                if (generation == currentGeneration() && !cancelled && callback != null) {
                    callback.onStep(step);
                }
            }
        });
    }

    private void fail(final String message, final boolean retryable) {
        failForGeneration(currentGeneration(), message, retryable);
    }

    private void failForGeneration(final int generation, final String message,
                                   final boolean retryable) {
        synchronized (this) {
            if (generation != flowGeneration) return;
            busy = false;
        }
        final String msg = message != null && !message.isEmpty() ? message : "login failed";
        final Callback cb = callback;
        if (cb == null || cancelled) return;
        main.post(new Runnable() {
            @Override
            public void run() {
                if (generation == currentGeneration() && !cancelled && callback != null) {
                    callback.onError(msg, retryable);
                }
            }
        });
    }

    private String currentGuestToken() {
        synchronized (STATE_LOCK) {
            long age = System.currentTimeMillis() - cachedGuestTokenAt;
            if (cachedGuestToken != null && !cachedGuestToken.isEmpty()
                    && age < 3600_000L) {
                return cachedGuestToken;
            }
            return null;
        }
    }

    private void ensureGuestToken(boolean force) {
        if (force) {
            synchronized (STATE_LOCK) {
                cachedGuestToken = null;
                cachedGuestTokenAt = 0L;
            }
            hostGuestSeeded = false;
            HarpyLoginTransport.clearHostGuestToken(callFactory);
        }
        if (hostGuestSeeded) return;
        String token = currentGuestToken();
        if (token == null) {
            try {
                HarpyLoginTransport.clearHostGuestToken(callFactory);
                HarpyLoginTransport.HttpResult res = HarpyLoginTransport
                        .activateGuest(callFactory, GUEST_URL);
                if (res != null && res.ok && res.json != null) {
                    token = firstNonEmpty(res.json.optString("guest_token", ""),
                            res.json.optString("guestToken", ""));
                    if (!token.isEmpty()) {
                        synchronized (STATE_LOCK) {
                            cachedGuestToken = token;
                            cachedGuestTokenAt = System.currentTimeMillis();
                        }
                    }
                } else if (res != null) {
                    Log.w(TAG, "guest activate failed code=" + res.code
                            + " err=" + res.error);
                }
            } catch (Throwable t) {
                Log.w(TAG, "guest activate error", t);
            }
        }
        if (token != null && !token.isEmpty()) {
            hostGuestSeeded = HarpyLoginTransport.seedHostGuestToken(callFactory, token);
            Log.i(TAG, "guest token acquired hostSeeded=" + hostGuestSeeded);
        }
    }

    private static JSONObject buildSubtaskVersions() throws Exception {
        JSONObject v = new JSONObject();
        putVersion(v, "generic_urt", 3);
        putVersion(v, "standard", 1);
        putVersion(v, "open_home_timeline", 1);
        putVersion(v, "app_locale_update", 1);
        putVersion(v, "enter_date", 1);
        putVersion(v, "email_verification", 3);
        putVersion(v, "deregister_device", 1);
        putVersion(v, "enter_password", 5);
        putVersion(v, "enter_text", 5);
        putVersion(v, "one_tap", 2);
        putVersion(v, "cta", 7);
        putVersion(v, "single_sign_on", 1);
        putVersion(v, "fetch_persisted_data", 1);
        putVersion(v, "enter_username", 3);
        putVersion(v, "web_modal", 2);
        putVersion(v, "fetch_temporary_password", 1);
        putVersion(v, "menu_dialog", 1);
        putVersion(v, "sign_up_review", 5);
        putVersion(v, "user_recommendations_urt", 3);
        putVersion(v, "in_app_notification", 1);
        putVersion(v, "sign_up", 2);
        putVersion(v, "typeahead_search", 1);
        putVersion(v, "user_recommendations_list", 4);
        putVersion(v, "cta_inline", 1);
        putVersion(v, "contacts_live_sync_permission_prompt", 3);
        putVersion(v, "choice_selection", 5);
        putVersion(v, "js_instrumentation", 1);
        putVersion(v, "alert_dialog_suppress_client_events", 1);
        putVersion(v, "privacy_options", 1);
        putVersion(v, "topics_selector", 1);
        putVersion(v, "wait_spinner", 3);
        putVersion(v, "tweet_selection_urt", 1);
        putVersion(v, "end_flow", 1);
        putVersion(v, "settings_list", 7);
        putVersion(v, "open_external_link", 1);
        putVersion(v, "phone_verification", 5);
        putVersion(v, "security_key", 3);
        putVersion(v, "select_banner", 2);
        putVersion(v, "upload_media", 1);
        putVersion(v, "web", 2);
        putVersion(v, "alert_dialog", 1);
        putVersion(v, "open_account", 2);
        putVersion(v, "action_list", 2);
        putVersion(v, "enter_phone", 2);
        putVersion(v, "open_link", 1);
        putVersion(v, "show_code", 1);
        putVersion(v, "update_users", 1);
        putVersion(v, "check_logged_in_account", 1);
        putVersion(v, "enter_email", 2);
        putVersion(v, "select_avatar", 4);
        putVersion(v, "location_permission_prompt", 2);
        putVersion(v, "notifications_permission_prompt", 4);
        return v;
    }

    private static void putVersion(JSONObject o, String key, int value) throws Exception {
        o.put(key, value);
    }

    private static String findKind(JSONObject subtask) {
        if (subtask == null) return "";
        String[] known = new String[]{
                "open_account", "cta", "enter_username", "enter_password", "enter_email",
                "enter_phone", "enter_text", "enter_account_identifier", "email_verification",
                "phone_verification", "alert_dialog", "choice_selection", "action_list",
                "open_home_timeline", "end_flow", "wait_spinner", "fetch_persisted_data",
                "app_attestation", "app_locale_update", "js_instrumentation", "passkey", "one_tap",
                "single_sign_on", "open_link", "web_modal", "sign_up", "sign_up_review",
                "generic_urt", "standard", "username_entry", "password_entry",
                "enter_date", "select_avatar", "select_banner", "upload_media",
                "user_recommendations_list", "user_recommendations_urt",
                "contacts_live_sync_permission_prompt", "in_app_notification",
                "check_logged_in_account", "update_users", "open_external_link"
        };
        for (String k : known) {
            Object v = subtask.opt(k);
            if (v instanceof JSONObject) return k;
        }
        java.util.Iterator<String> keys = subtask.keys();
        while (keys.hasNext()) {
            String k = keys.next();
            if ("callbacks".equals(k) || "subtask_id".equals(k)
                    || "subtask_back_navigation".equals(k)) continue;
            Object v = subtask.opt(k);
            if (v instanceof JSONObject) return k;
        }
        return "";
    }

    private static boolean isSupportedKind(String kind) {
        return "cta".equals(kind)
                || "enter_username".equals(kind)
                || "enter_password".equals(kind)
                || "enter_email".equals(kind)
                || "enter_phone".equals(kind)
                || "enter_text".equals(kind)
                || "email_verification".equals(kind)
                || "phone_verification".equals(kind)
                || "alert_dialog".equals(kind)
                || "choice_selection".equals(kind)
                || "action_list".equals(kind)
                || "one_tap".equals(kind)
                || "single_sign_on".equals(kind)
                || "sign_up".equals(kind)
                || "sign_up_review".equals(kind)
                || "enter_date".equals(kind)
                || "select_avatar".equals(kind)
                || "select_banner".equals(kind)
                || "upload_media".equals(kind)
                || "user_recommendations_list".equals(kind)
                || "user_recommendations_urt".equals(kind)
                || "contacts_live_sync_permission_prompt".equals(kind)
                || "in_app_notification".equals(kind)
                || "js_instrumentation".equals(kind);
    }

    private static String unsupportedMessage(String kind) {
        if ("passkey".equals(kind)) {
            return HarpyI18n.t("login.unsupported_passkey",
                    "passkey login is not supported in Harpy yet");
        }
        if ("js_instrumentation".equals(kind)) {
            return HarpyI18n.t("login.unsupported_device_check",
                    "X requested a device integrity check that Harpy cannot complete yet");
        }
        if ("web_modal".equals(kind) || "open_link".equals(kind)) {
            return HarpyI18n.t("login.unsupported_web_step",
                    "this login step requires a web verification page");
        }
        return HarpyI18n.tf("login.unsupported_step",
                "unsupported login step: %s", kind);
    }

    private static LoginAccount parseAccount(JSONObject body) {
        LoginAccount account = new LoginAccount();
        account.raw = body.toString();
        JSONObject user = body.optJSONObject("user");
        if (user != null) {
            account.userId = parseLong(user.opt("id"));
            if (account.userId <= 0L) {
                account.userId = parseLong(user.optString("id_str", ""));
            }
            account.name = firstNonEmpty(user.optString("name", ""),
                    user.optString("screen_name", ""));
            account.screenName = firstNonEmpty(user.optString("screen_name", ""),
                    user.optString("screenName", ""));
            if (account.name.isEmpty()) account.name = account.screenName;
        }
        account.authToken = body.optString("auth_token", "");
        account.oauthToken = body.optString("oauth_token", "");
        account.oauthTokenSecret = body.optString("oauth_token_secret", "");
        account.knownDeviceToken = body.optString("known_device_token", "");
        return account;
    }

    private static long parseLong(Object v) {
        if (v == null) return 0L;
        if (v instanceof Number) return ((Number) v).longValue();
        try {
            return Long.parseLong(String.valueOf(v).trim());
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static LoginLink parseLink(JSONObject parent, String key) {
        if (parent == null) return null;
        return parseLinkObject(parent.optJSONObject(key));
    }

    private static LoginLink parseLinkObject(JSONObject obj) {
        if (obj == null) return null;
        LoginLink link = new LoginLink();
        link.id = firstNonEmpty(obj.optString("link_id", ""), obj.optString("linkId", ""));
        link.label = firstNonEmpty(obj.optString("label", ""), plain(obj, "label"));
        link.type = firstNonEmpty(obj.optString("link_type", ""),
                obj.optString("linkType", ""));
        link.url = obj.optString("url", "");
        link.subtaskId = obj.optString("subtask_id", "");
        if (link.id.isEmpty() && link.url.isEmpty()) return null;
        return link;
    }

    private String resolveDataReference(JSONObject body, String key) {
        if (body == null) return "";
        Object raw = body.opt(key);
        if (raw instanceof String) return (String) raw;
        if (!(raw instanceof JSONObject)) return "";
        JSONObject wrapper = (JSONObject) raw;
        String direct = optStr(wrapper, "_string");
        if (direct.isEmpty()) direct = optStr(wrapper, "string");
        if (!direct.isEmpty()) return direct;
        JSONObject ref = wrapper.optJSONObject("subtask_data_reference");
        if (ref == null) return "";
        String sid = ref.optString("subtask_id", "");
        String refKey = ref.optString("key", "");
        if (sid.isEmpty() || refKey.isEmpty()) return "";
        JSONObject prev = submittedInputs.get(sid);
        String val = prev != null ? optStr(prev, refKey) : "";
        if (!val.isEmpty()) return val;
        for (JSONObject candidate : submittedInputs.values()) {
            if (candidate == null) continue;
            val = optStr(candidate, refKey);
            if (!val.isEmpty()) return val;
        }
        String[] fallbackKeys = new String[]{
                "email", "username", "phone_number", "phone", "text"
        };
        if (prev != null) {
            for (String k : fallbackKeys) {
                val = optStr(prev, k);
                if (!val.isEmpty()) return val;
            }
            java.util.Iterator<String> keys = prev.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if ("link".equals(k)) continue;
                val = optStr(prev, k);
                if (!val.isEmpty()) return val;
            }
        }
        for (JSONObject candidate : submittedInputs.values()) {
            if (candidate == null) continue;
            for (String k : fallbackKeys) {
                val = optStr(candidate, k);
                if (!val.isEmpty()) return val;
            }
        }
        return "";
    }

    private String resolveDateReference(JSONObject body, String key) {
        if (body == null) return "";
        Object raw = body.opt(key);
        if (!(raw instanceof JSONObject)) return "";
        JSONObject wrapper = (JSONObject) raw;
        String direct = formatOcfDate(wrapper);
        if (!direct.isEmpty()) return direct;
        JSONObject ref = wrapper.optJSONObject("subtask_data_reference");
        if (ref == null) return "";
        String sid = ref.optString("subtask_id", "");
        String refKey = ref.optString("key", "");
        JSONObject prev = !sid.isEmpty() && !refKey.isEmpty()
                ? submittedInputs.get(sid) : null;
        if (prev != null) {
            Object val = prev.opt(refKey);
            if (val instanceof JSONObject) {
                String formatted = formatOcfDate((JSONObject) val);
                if (!formatted.isEmpty()) return formatted;
            }
        }
        for (JSONObject candidate : submittedInputs.values()) {
            if (candidate == null) continue;
            if (!refKey.isEmpty()) {
                Object val = candidate.opt(refKey);
                if (val instanceof JSONObject) {
                    String formatted = formatOcfDate((JSONObject) val);
                    if (!formatted.isEmpty()) return formatted;
                }
            }
            Object birthday = candidate.opt("birthday");
            if (birthday instanceof JSONObject) {
                String formatted = formatOcfDate((JSONObject) birthday);
                if (!formatted.isEmpty()) return formatted;
            }
        }
        return "";
    }

    private static String formatOcfDate(JSONObject o) {
        if (o == null) return "";
        int year = o.optInt("year", 0);
        int month = o.optInt("month", 0);
        int day = o.optInt("day", 0);
        if (year <= 0 || month <= 0 || day <= 0) return "";
        return year + "-" + pad2(month) + "-" + pad2(day);
    }

    private static String pad2(int value) {
        return value < 10 ? "0" + value : String.valueOf(value);
    }

    private static String resolveCountryCode(JSONObject body) {
        if (body == null) return "";
        String def = plain(body, "default_country_code");
        JSONArray codes = body.optJSONArray("country_codes");
        String first = "";
        if (codes != null) {
            for (int i = 0; i < codes.length(); i++) {
                JSONObject c = codes.optJSONObject(i);
                if (c == null) continue;
                String id = c.optString("id", "");
                if (id.isEmpty()) continue;
                if (first.isEmpty()) first = id;
                if (!def.isEmpty() && def.equals(id)) return id;
            }
        }
        if (!def.isEmpty()) return def;
        return first;
    }

    private static String headerRich(JSONObject body, String key) {
        if (body == null) return "";
        JSONObject header = body.optJSONObject("header");
        if (header == null) return "";
        return rich(header, key);
    }

    private static String optStr(JSONObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.isNull(key)) return "";
        return obj.optString(key, "");
    }

    private static String rich(JSONObject obj, String key) {
        if (obj == null) return "";
        Object v = obj.opt(key);
        if (v == null || v == JSONObject.NULL) return "";
        if (v instanceof JSONObject) {
            JSONObject o = (JSONObject) v;
            return firstNonEmpty(optStr(o, "text"), plain(o, "text"));
        }
        if (v instanceof String) return (String) v;
        return "";
    }

    private static String joinRich(JSONArray arr) {
        if (arr == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length(); i++) {
            Object v = arr.opt(i);
            String text = "";
            if (v instanceof JSONObject) {
                text = optStr((JSONObject) v, "text");
            } else if (v instanceof String) {
                text = (String) v;
            }
            if (text == null || text.isEmpty()) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(text);
        }
        return sb.toString();
    }

    private static String plain(JSONObject obj, String key) {
        if (obj == null) return "";
        Object v = obj.opt(key);
        if (v == null || v == JSONObject.NULL) return "";
        if (v instanceof JSONObject) {
            JSONObject o = (JSONObject) v;
            return firstNonEmpty(optStr(o, "text"), optStr(o, "string"),
                    optStr(o, "_string"));
        }
        if (v instanceof JSONArray) return joinRich((JSONArray) v);
        return String.valueOf(v);
    }

    private static String firstNonEmpty(String... values) {
        if (values == null) return "";
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) return v.trim();
        }
        return "";
    }

    private static String extractErrorMessage(HarpyLoginTransport.HttpResult res) {
        if (res == null) return "";
        if (res.json != null) {
            JSONObject error = res.json.optJSONObject("error");
            if (error != null) {
                String msg = firstNonEmpty(error.optString("error_string", ""),
                        error.optString("message", ""), error.optString("error_code", ""));
                if (!msg.isEmpty()) return msg;
            }
            JSONArray errors = res.json.optJSONArray("errors");
            if (errors != null && errors.length() > 0) {
                JSONObject first = errors.optJSONObject(0);
                if (first != null) {
                    String msg = first.optString("message", "");
                    if (!msg.isEmpty()) return msg;
                }
            }
            String msg = firstNonEmpty(res.json.optString("error", ""),
                    res.json.optString("message", ""), res.json.optString("detail", ""));
            if (!msg.isEmpty() && !msg.startsWith("{")) return msg;
        }
        if (res.error != null && !res.error.isEmpty() && res.code == 0) return res.error;
        return "";
    }
}
