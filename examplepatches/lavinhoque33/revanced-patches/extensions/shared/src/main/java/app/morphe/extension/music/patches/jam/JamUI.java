/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3014
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.music.patches.jam;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.ResultReceiver;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.patches.PatchStatus;
import app.morphe.extension.shared.runtime.JamProtocol;
import app.morphe.extension.shared.runtime.RuntimeClient;
import app.morphe.extension.shared.runtime.RuntimeProtocol;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.music.patches.jam.ipc.BridgeProtocol;
import app.morphe.extension.music.patches.jam.ipc.IJamCompanion;
import app.morphe.extension.music.patches.jam.ipc.Trust;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import org.json.JSONObject;

/** Player-integrated UI, with one live shared-state feed per YTM process. */
public final class JamUI {

    private static final boolean ENABLED = Settings.JAM_ENABLED.get();
    static final Handler main = new Handler(Looper.getMainLooper());
    private static final ExecutorService commands =
            Executors.newSingleThreadExecutor(),
            updates = Executors.newSingleThreadExecutor();
    private static final Set<Consumer<JSONObject>> observers = new HashSet<>();
    private record Companion(IJamCompanion service, String runtimeCap) {}
    private static volatile Companion companion;
    private static boolean polling, inFlight;
    private static JamConnection connection;
    static volatile JSONObject latest = new JSONObject();
    private static final AtomicLong stateEpoch = new AtomicLong(0);
    private static volatile boolean joining;
    static int pending;

    static boolean participant() {
        String role = JamPanel.role(latest);
        return (
                joining ||
                        "Joining".equals(role) ||
                        "Participant".equals(role) ||
                        JamMirror.active()
        );
    }

    static void unsupported() {
        Utils.runOnMainThread(() ->
                Utils.showToastLong(str("morphe_music_jam_unsupported"))
        );
    }

    private static void publish(JSONObject value) {
        latest = value;
        JSONObject session = value.optJSONObject("session");
        if (
                session != null && !"Participant".equals(session.optString("role"))
        ) {
            // Restore immediately even if the native queue bridge was recreated or is unavailable.
            JamArtwork.clear();
        }
        JamClock.accept(value);
        JamMirror.accept(application, value);
        notifyState();
    }

    static void notifyState() {
        for (Consumer<JSONObject> listener : new ArrayList<>(observers))
            listener.accept(latest);
    }

    private static Context application;
    private static final String COMPANION_PACKAGE = "companionPackage",
            COMPANION_SERVICE = ".JamService",
            COMPANION_ACTIVITY = ".MainActivity";
    private static final String RUNTIME_CAP = "runtimeCap";
    private static final String RUNTIME_UNAVAILABLE = "morphe_music_jam_runtime_unavailable";
    private static final String PAIRING_REQUIRED = "morphe_music_jam_runtime_pairing_required";
    private static String pendingPair;

    static int dp(Context c, int value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    static boolean usesRuntime(Context c) {
        return RuntimeProtocol.MUSIC.equals(c.getPackageName()) && !PatchStatus.GmsCoreSupport();
    }

    static String capability(Context c) {
        return c.getSharedPreferences("jam", 0).getString(usesRuntime(c) ? RUNTIME_CAP : "cap", "");
    }

    private static boolean trustedRuntime(Context c) {
        return RuntimeClient.supportsJam() && RuntimeProtocol.trusted(c, RuntimeProtocol.PACKAGE);
    }

    /** Negotiation can finish after the player starts, or after a runtime upgrade. */
    public static void runtimeReady(Context context) {
        if (!ENABLED || !usesRuntime(context)) return;
        Utils.runOnMainThread(() -> {
            if (application != null && !capability(application).isEmpty()) bind(application);
        });
    }

    static String companionPackage(Context c) {
        String value = c
                .getSharedPreferences("jam", 0)
                .getString(COMPANION_PACKAGE, Trust.COMPANION);
        return validPackage(value) ? value : Trust.COMPANION;
    }

    private static boolean validPackage(String value) {
        return (
                value != null &&
                        value.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")
        );
    }

    private static ComponentName companionComponent(Context c, String name) {
        String pkg = companionPackage(c);
        return new ComponentName(pkg, pkg + name);
    }

    static void configureCompanion(Context c) {
        if (usesRuntime(c)) return;
        EditText input = CustomDialog.createEditText(c);
        input.setSingleLine();
        input.setText(companionPackage(c));
        input.setSelectAllOnFocus(true);
        input.setHint(str("morphe_music_jam_package_example"));
        input.setPadding(
                dp(c, 24),
                input.getPaddingTop(),
                dp(c, 24),
                input.getPaddingBottom()
        );
        Pair<Dialog, LinearLayout> ui = createDialog(
                c,
                str("morphe_music_jam_companion_package_title"),
                str("morphe_music_jam_package_message"),
                input,
                str("morphe_music_jam_cancel")
        );
        Dialog dialog = ui.first;
        addDialogButton(ui, str("morphe_music_jam_use_package"), false, () -> {
            String value = input.getText().toString().trim();
            if (!validPackage(value)) {
                input.setError(str("morphe_music_jam_invalid_package"));
                return;
            }
            resetCompanion();
            c.getSharedPreferences("jam", 0)
                    .edit()
                    .putString(COMPANION_PACKAGE, value)
                    .remove("cap")
                    .apply();
            latest = new JSONObject();
            dialog.dismiss();
            Utils.showToastLong(str("morphe_music_jam_package_saved"));
        });
        dialog.show();
    }

    private static void resetCompanion() {
        JamConnection old = connection;
        connection = null;
        companion = null;
        if (old != null) {
            old.ready.completeExceptionally(new IllegalStateException(str("morphe_music_jam_disconnected")));
            old.unbind();
        }
    }

    static Activity activity(Context c) {
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return Utils.getActivity();
    }

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    public static boolean enabled() {
        return ENABLED;
    }

    /** A connected companion can route queue commands asynchronously, even while its UI is idle. */
    public static boolean ownsQueue() {
        return ENABLED && (canRouteQueue(companion) || participant() || sessionActive());
    }

    private static boolean canRouteQueue(Companion target) {
        if (target == null) return false;
        JSONObject state = latest;
        return target.runtimeCap() == null || state.has("session") || !state.has("error");
    }

    public static void install(Activity a) {
        if (!ENABLED) return;
        Utils.runOnMainThread(() -> {
            try {
                application = a.getApplicationContext();
                if (!capability(a).isEmpty()) {
                    bind(a);
                    if (!usesRuntime(a)) ensurePolling();
                }
            } catch (Exception error) {
                Logger.printInfo(() -> "Could not initialize Jam UI", error);
            }
        });
    }

    static void observe(Context c, Consumer<JSONObject> observer) {
        if (!ENABLED) return;
        observers.add(observer);
        observer.accept(latest);
        application = c.getApplicationContext();
        bind(c);
        if (!usesRuntime(c) || companion != null) pollNow();
    }

    static void unobserve(Consumer<JSONObject> observer) {
        observers.remove(observer);
    }

    private static boolean feedEnabled() {
        return application != null && !capability(application).isEmpty();
    }

    private static boolean sessionActive() {
        JSONObject session = latest.optJSONObject("session");
        String role =
                session == null ? "Idle" : session.optString("role", "Idle");
        return !"Idle".equals(role);
    }

    private static void ensurePolling() {
        if (!polling) {
            polling = true;
            main.post(poll);
        }
    }

    private static void pollNow() {
        polling = true;
        main.removeCallbacks(poll);
        main.post(poll);
    }

    // The utility wraps callbacks on another handler, preventing pollNow() from canceling them.
    private static final Runnable poll = new Runnable() {
        public void run() {
            try {
                Companion source = companion;
                if (application != null && usesRuntime(application) && source == null) {
                    polling = false;
                    return;
                }
                if ((!observers.isEmpty() || feedEnabled()) && !inFlight && source != null) {
                    inFlight = true;
                    final long epoch = stateEpoch.get();
                    updates.execute(() -> {
                        JSONObject value;
                        try {
                            value = companionCall(application, source, new JSONObject().put("op", "VIEW"));
                        } catch (Exception e) {
                            value = JamBridgeService.error(str("morphe_music_jam_disconnected"));
                        }
                        JSONObject received = value;
                        Utils.runOnMainThread(() -> {
                            inFlight = false;
                            if (source != companion || epoch != stateEpoch.get() || joining) return;
                            publish(received);
                            if (source.runtimeCap() != null && !received.optBoolean("ok", true)) {
                                main.removeCallbacks(this);
                                polling = false;
                            }
                        });
                    });
                }
                if (observers.isEmpty() && !feedEnabled()) {
                    polling = false;
                    return;
                }
                main.postDelayed(
                        this,
                        sessionActive() || !observers.isEmpty() ? 400 : 3000
                );
            } catch (Exception error) {
                polling = false;
                Logger.printInfo(() -> "Could not poll Jam state", error);
            }
        }
    };

    private static void bind(Context c) {
        if (connection != null) return;
        String cap = capability(c);
        if (cap.isEmpty()) return;

        Context app = c.getApplicationContext();
        boolean root = usesRuntime(app);
        if (root && !trustedRuntime(app)) {
            RuntimeClient.refresh(app);
            publish(JamBridgeService.error(str(RUNTIME_UNAVAILABLE)));
            return;
        }

        Intent intent = new Intent().setComponent(root
                ? new ComponentName(RuntimeProtocol.PACKAGE, JamProtocol.RELAY)
                : companionComponent(app, COMPANION_SERVICE));
        JamConnection attempt = new JamConnection(app, root ? cap : null);
        connection = attempt;
        try {
            if (app.bindService(intent, attempt, Context.BIND_AUTO_CREATE)) {
                if (root) attempt.awaitRegistration();
                return;
            }
        } catch (RuntimeException e) {
            if (!root) Logger.printInfo(() -> "Could not bind Jam companion", e);
        }
        attempt.failed();
    }

    private static final class JamConnection implements ServiceConnection {
        private final Context app;
        private final String runtimeCap;
        private CompletableFuture<Companion> ready = new CompletableFuture<>();
        private final Runnable registrationTimeout = () -> {
            if (connection == this && !ready.isDone()) failed();
        };

        JamConnection(Context app, String runtimeCap) {
            this.app = app;
            this.runtimeCap = runtimeCap;
        }

        private void awaitRegistration() {
            main.removeCallbacks(registrationTimeout);
            main.postDelayed(registrationTimeout, 10000);
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            if (connection != this) return;
            CompletableFuture<Companion> current = ready;
            if (runtimeCap == null) {
                connected(binder);
                return;
            }

            awaitRegistration();
            Utils.runOnBackgroundThread(() -> {
                boolean registered;
                try {
                    // Android may reconnect this binding before the general capability handshake completes.
                    if (!RuntimeProtocol.trusted(app, RuntimeProtocol.PACKAGE)) throw new SecurityException();
                    registered = JamProtocol.register(binder, runtimeCap, JamBridgeService.runtimeBridge(app));
                } catch (Exception e) {
                    main.post(() -> {
                        if (connection == this && ready == current) failed();
                    });
                    return;
                }

                main.post(() -> {
                    if (connection != this || ready != current) return;
                    if (registered) {
                        Log.i("RVXRuntime", "Jam Music relay registered");
                        connected(binder);
                    } else {
                        invalidatePairing(app, runtimeCap);
                    }
                });
            });
        }

        private void connected(IBinder binder) {
            main.removeCallbacks(registrationTimeout);
            companion = new Companion(IJamCompanion.Stub.asInterface(binder), runtimeCap);
            ready.complete(companion);
            pollNow();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            if (connection != this) return;
            companion = null;
            ready.completeExceptionally(new IllegalStateException(str("morphe_music_jam_disconnected")));
            ready = new CompletableFuture<>();
            // Android retains this binding and reconnects it automatically.
            notifyState();
        }

        @Override
        public void onBindingDied(ComponentName name) {
            if (connection != this) return;
            failed();
            if (runtimeCap == null) Utils.runOnMainThreadDelayed(() -> bind(app), 1500);
        }

        @Override
        public void onNullBinding(ComponentName name) {
            if (connection == this) failed();
        }

        private void failed() {
            resetCompanion();
            if (runtimeCap != null) {
                Log.w("RVXRuntime", "Jam Music relay unavailable");
                publish(JamBridgeService.error(str(RUNTIME_UNAVAILABLE)));
            }
        }

        private void unbind() {
            main.removeCallbacks(registrationTimeout);
            try {
                app.unbindService(this);
            } catch (IllegalArgumentException e) {
                if (runtimeCap == null) Logger.printInfo(() -> "Jam companion was already unbound", e);
            }
        }
    }

    private static void invalidatePairing(Context context, String cap) {
        if (!Trust.equal(capability(context), cap)) return;
        context.getSharedPreferences("jam", 0).edit().remove(RUNTIME_CAP).apply();
        resetCompanion();
        stateEpoch.incrementAndGet();
        joining = false;
        JSONObject state = JamBridgeService.error(str(PAIRING_REQUIRED));
        try {
            state.put("session", new JSONObject().put("role", "Idle").put("paired", false));
        } catch (org.json.JSONException e) {
            throw new IllegalStateException(e);
        }
        publish(state);
    }

    private static JSONObject companionCall(Context context, Companion target, JSONObject request) throws Exception {
        JSONObject envelope = BridgeProtocol.advertise(new JSONObject(request.toString()));
        String cap = target.runtimeCap();
        JSONObject response = BridgeProtocol.validate(new JSONObject(target.service().call(
                cap == null ? capability(context) : cap, envelope.toString())));
        if (cap == null) return response;
        if (response.optBoolean("pairingStale")) {
            main.post(() -> {
                if (target == companion) invalidatePairing(context, cap);
            });
            return JamBridgeService.error(str(PAIRING_REQUIRED));
        }

        // Layer may return exception text. Never feed it into the Music UI or toast logging.
        if (response.has("error") || !response.optBoolean("ok", true)) {
            String message = response.optBoolean("layerUnavailable")
                    ? "morphe_music_jam_runtime_layer_unavailable" : "morphe_music_jam_runtime_operation_failed";
            response.put("error", str(message));
        }
        return response;
    }

    static JSONObject command(String operation) {
        try {
            return new JSONObject()
                    .put("op", operation)
                    .put("id", UUID.randomUUID().toString());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static void call(Context c, JSONObject request, Consumer<JSONObject> done) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            Utils.runOnMainThread(() -> call(c, request, done));
            return;
        }
        application = c.getApplicationContext();
        boolean root = usesRuntime(c);
        if (root && capability(c).isEmpty()) {
            done.accept(JamBridgeService.error(str(PAIRING_REQUIRED)));
            return;
        }
        bind(c);
        JamConnection active = connection;
        if (root && active == null) {
            done.accept(JamBridgeService.error(str(RUNTIME_UNAVAILABLE)));
            return;
        }
        CompletableFuture<Companion> awaiting = active == null ? null : active.ready;
        final String operation = request.optString("op");
        final long epoch;
        if (
                "JOIN".equals(operation) ||
                        "END".equals(operation) ||
                        "HOST".equals(operation)
        ) {
            stateEpoch.incrementAndGet();
            joining = "JOIN".equals(operation);
            if (joining) {
                try {
                    publish(
                            new JSONObject().put(
                                    "session",
                                    new JSONObject().put("role", "Joining")
                            )
                    );
                } catch (Exception error) {
                    Logger.printInfo(() -> "Could not display Jam join", error);
                }
            }
        }
        epoch = stateEpoch.get();
        pending++;
        notifyState();
        ("END".equals(request.optString("op")) ? updates : commands).execute(
                () -> {
                    JSONObject value;
                    try {
                        if (awaiting == null) throw new IllegalStateException(str("morphe_music_jam_disconnected"));
                        Companion service = awaiting.get(5, TimeUnit.SECONDS);
                        if (epoch != stateEpoch.get()) throw new IllegalStateException(
                                str("morphe_music_jam_cancelled")
                        );
                        if (root && service != companion) {
                            throw new IllegalStateException(str("morphe_music_jam_disconnected"));
                        }
                        value = companionCall(c, service, request);
                    } catch (Exception e) {
                        value = JamBridgeService.error(root ? str("morphe_music_jam_disconnected") : e.getMessage());
                    }
                    JSONObject response = value;
                    Utils.runOnMainThread(() -> {
                        pending = Math.max(0, pending - 1);
                        if (epoch != stateEpoch.get()) {
                            notifyState();
                            return;
                        }
                        // Discard VIEW replies sampled before this lifecycle acknowledgement.
                        if (
                                "JOIN".equals(operation) ||
                                        "HOST".equals(operation) ||
                                        "END".equals(operation)
                        ) stateEpoch.incrementAndGet();
                        if ("JOIN".equals(operation)) joining = false;
                        if (response.has("session")) publish(response);
                        else if (
                                ("END".equals(operation) &&
                                        response.optBoolean("ok")) ||
                                        ("JOIN".equals(operation) && !response.optBoolean("ok"))
                        ) {
                            try {
                                publish(
                                        new JSONObject().put(
                                                "session",
                                                new JSONObject()
                                                        .put("role", "Idle")
                                                        .put("paired", true)
                                        )
                                );
                            } catch (Exception error) {
                                Logger.printInfo(
                                        () -> "Could not restore Jam state",
                                        error
                                );
                            }
                        }
                        if (
                                response.optBoolean("ok") &&
                                        "GUEST_EDITS".equals(request.optString("op"))
                        ) {
                            try {
                                JSONObject state = latest.optJSONObject("session");
                                if (state != null) state.put(
                                        "allowGuestEdits",
                                        request.optBoolean("allow")
                                );
                            } catch (Exception error) {
                                Logger.printInfo(
                                        () -> "Could not update Jam guest edit state",
                                        error
                                );
                            }
                        }
                        done.accept(response);
                        if (response.optBoolean("ok")) pollNow();
                        notifyState();
                    });
                }
        );
    }

    static void edit(Context c, JSONObject request) {
        call(c, request, r -> {
            if (!r.optBoolean("ok")) Utils.showToastLong(r.optString("error"));
        });
    }

    /** Shared dialog styling with custom content and actions that may keep validation open. */
    static Pair<Dialog, LinearLayout> createDialog(
            Context c,
            String title,
            String message,
            View content,
            String closeLabel
    ) {
        Pair<Dialog, LinearLayout> ui = CustomDialog.create(
                c,
                title,
                message,
                null,
                closeLabel,
                () -> {},
                null,
                null,
                null,
                false
        );
        if (content != null) {
            ScrollView scroll = new ScrollView(c);
            scroll.setFillViewport(true);
            scroll.addView(content);
            // Insert before the helper's closing button row.
            ui.second.addView(
                    scroll,
                    ui.second.getChildCount() - 1,
                    new LinearLayout.LayoutParams(-1, -2)
            );
        }
        return ui;
    }

    static void addDialogButton(
            Pair<Dialog, LinearLayout> ui,
            String label,
            boolean dismiss,
            Runnable action
    ) {
        Button button = CustomDialog.createButton(
                ui.second.getContext(),
                ui.first,
                label,
                action,
                false,
                dismiss
        );
        button.setMinHeight(dp(ui.second.getContext(), 48));
        button.setSingleLine(false);
        button.setEllipsize(null);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                -1,
                -2
        );
        params.topMargin = dp(ui.second.getContext(), 8);
        ui.second.addView(button, ui.second.getChildCount() - 1, params);
    }

    static Dialog choiceDialog(
            Context c,
            String title,
            String[] labels,
            java.util.function.IntConsumer selected
    ) {
        Pair<Dialog, LinearLayout> ui = createDialog(
                c,
                title,
                null,
                null,
                str("morphe_music_jam_cancel")
        );
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            addDialogButton(ui, labels[i], true, () -> selected.accept(index));
        }
        return ui.first;
    }

    private static void startLayer(Context c) {
        c.startForegroundService(
                new Intent()
                        .setComponent(companionComponent(c, COMPANION_SERVICE))
                        .putExtra("cap", capability(c))
        );
    }

    public static void open(Context context) {
        if (!ENABLED) {
            Utils.showToastLong(str("morphe_music_jam_enable_patch_first"));
            return;
        }
        try {
            JamPanel.show(context);
        } catch (Exception error) {
            Logger.printInfo(() -> "Could not open Jam panel", error);
        }
    }

    static void host(Context c) {
        try {
            if (!usesRuntime(c)) startLayer(c);
            edit(c, command("HOST"));
        } catch (Exception e) {
            setup(c);
        }
    }

    static void pair(Context c) {
        Activity a = activity(c);
        if (a == null) return;
        try {
            String token = newCapability();
            if (usesRuntime(a)) {
                pairThroughRuntime(a, token);
                return;
            }
            c.getSharedPreferences("jam", 0)
                    .edit()
                    .putString("cap", token)
                    .apply();
            a.startActivityForResult(
                    new Intent(JamProtocol.PAIR)
                            .setComponent(companionComponent(c, COMPANION_ACTIVITY))
                            .putExtra("cap", token),
                    18431
            );
            Utils.runOnMainThreadDelayed(() -> bind(c), 1500);
        } catch (Exception e) {
            Utils.showToastLong(str("morphe_music_jam_install_layer_first"));
        }
    }

    private static String newCapability() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        StringBuilder token = new StringBuilder(64);
        for (byte b : bytes) {
            token.append(Character.forDigit((b & 255) >>> 4, 16));
            token.append(Character.forDigit(b & 15, 16));
        }
        return token.toString();
    }

    private static Intent runtimeActivity(String action) {
        return new Intent(action).setClassName(RuntimeProtocol.PACKAGE, JamProtocol.ACTIVITY);
    }

    static Intent pairingIntent(String token, ResultReceiver receiver) {
        // The runtime cannot load Music's anonymous receiver subclass. Send only its framework Binder proxy.
        Parcel parcel = Parcel.obtain();
        try {
            receiver.writeToParcel(parcel, 0);
            parcel.setDataPosition(0);
            ResultReceiver proxy = ResultReceiver.CREATOR.createFromParcel(parcel);
            return runtimeActivity(JamProtocol.PAIR).putExtra("cap", token).putExtra("result", proxy);
        } finally {
            parcel.recycle();
        }
    }

    private static void pairThroughRuntime(Activity activity, String token) {
        if (!trustedRuntime(activity)) {
            Utils.showToastLong(str(RUNTIME_UNAVAILABLE));
            return;
        }

        Context app = activity.getApplicationContext();
        ResultReceiver result = new ResultReceiver(main) {
            @Override
            protected void onReceiveResult(int code, Bundle data) {
                if (!token.equals(pendingPair)) return;
                pendingPair = null;
                if (code != Activity.RESULT_OK) {
                    Utils.showToastLong(str(code == Activity.RESULT_FIRST_USER
                            ? "morphe_music_jam_runtime_layer_unavailable" : "morphe_music_jam_pairing_denied"));
                    return;
                }
                if (!trustedRuntime(app)) {
                    Utils.showToastLong(str(RUNTIME_UNAVAILABLE));
                    return;
                }
                app.getSharedPreferences("jam", 0).edit().putString(RUNTIME_CAP, token).apply();
                resetCompanion();
                stateEpoch.incrementAndGet();
                application = app;
                bind(app);
            }
        };

        pendingPair = token;
        try {
            activity.startActivityForResult(pairingIntent(token, result), 18431);
        } catch (RuntimeException e) {
            pendingPair = null;
            Utils.showToastLong(str(RUNTIME_UNAVAILABLE));
        }
    }

    static void setup(Context c) {
        if (usesRuntime(c)) {
            openRuntimeActivity(c, JamProtocol.SETUP, 18433);
            return;
        }
        try {
            c.startActivity(
                    new Intent().setComponent(
                            companionComponent(c, COMPANION_ACTIVITY)
                    )
            );
        } catch (Exception e) {
            Utils.showToastLong(str("morphe_music_jam_install_layer_first"));
        }
    }

    private static void openRuntimeActivity(Context c, String action, int requestCode) {
        Activity activity = activity(c);
        if (activity == null) return;
        if (!trustedRuntime(activity)) {
            Utils.showToastLong(str(RUNTIME_UNAVAILABLE));
            return;
        }

        Intent intent = runtimeActivity(action);
        if (JamProtocol.SCAN.equals(action)) {
            String cap = capability(activity);
            if (cap.isEmpty()) {
                Utils.showToastLong(str(PAIRING_REQUIRED));
                return;
            }
            intent.putExtra("cap", cap);
        }
        try {
            activity.startActivityForResult(intent, requestCode);
        } catch (RuntimeException e) {
            Utils.showToastLong(str(RUNTIME_UNAVAILABLE));
        }
    }

    static void join(Context c) {
        LinearLayout content = new LinearLayout(c);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(c, 8), 0, 0);
        TextView hint = new TextView(c);
        hint.setText(str("morphe_music_jam_join_hint"));
        hint.setTextSize(14);
        hint.setTextColor(BaseThemeUtils.getAppForegroundColor());
        hint.setPadding(0, 0, 0, dp(c, 16));
        content.addView(hint);
        EditText input = CustomDialog.createEditText(c);
        input.setHint(str("morphe_music_jam_code_example"));
        input.setSingleLine();
        input.setTextSize(22);
        input.setTypeface(Typeface.MONOSPACE);
        input.setInputType(4097);
        input.setFilters(new android.text.InputFilter[] {
                new android.text.InputFilter.LengthFilter(512),
        });
        content.addView(input, new LinearLayout.LayoutParams(-1, dp(c, 56)));
        Pair<Dialog, LinearLayout> ui = createDialog(
                c,
                str("morphe_music_jam_join_with_code"),
                null,
                content,
                str("morphe_music_jam_cancel")
        );
        Dialog dialog = ui.first;
        addDialogButton(ui, str("morphe_music_jam_scan_qr"), true, () -> {
            if (usesRuntime(c)) {
                openRuntimeActivity(c, JamProtocol.SCAN, 18432);
                return;
            }
            try {
                Activity a = activity(c);
                if (a != null) a.startActivityForResult(
                        new Intent(JamProtocol.SCAN)
                                .setComponent(companionComponent(c, COMPANION_ACTIVITY))
                                .putExtra("cap", capability(c)),
                        18432
                );
            } catch (Exception e) {
                setup(c);
            }
        });
        addDialogButton(ui, str("morphe_music_jam_join"), false, () -> {
            String value = input.getText().toString().trim();
            String normalized = value
                    .replace("-", "")
                    .replace(" ", "")
                    .toUpperCase(Locale.ROOT);
            if (
                    !value.startsWith("morphejam://") &&
                            !normalized.matches("[A-HJ-NP-Z2-9]{8}")
            ) {
                input.setError(str("morphe_music_jam_invalid_invite"));
                return;
            }
            try {
                if (!usesRuntime(c)) startLayer(c);
                call(c, command("JOIN").put("invite", value), r -> {
                    if (!r.optBoolean("ok")) Utils.showToastLong(
                            r.optString("error")
                    );
                });
                dialog.dismiss();
                open(c);
            } catch (Exception e) {
                setup(c);
            }
        });
        dialog.show();
    }

    static void invite(Context c) {
        call(c, command("INVITE"), r -> {
            if (!r.optBoolean("ok")) {
                Utils.showToastLong(r.optString("error"));
                return;
            }
            String code = r.optString("code");
            if (!code.isEmpty()) {
                TextView text = new TextView(c);
                text.setText(code);
                text.setTextSize(32);
                text.setTypeface(android.graphics.Typeface.MONOSPACE);
                text.setGravity(android.view.Gravity.CENTER);
                text.setPadding(24, 32, 24, 32);
                text.setTextIsSelectable(true);
                long minutes = Math.max(
                        1,
                        (r.optLong("codeExpires") -
                                System.currentTimeMillis() +
                                59999) /
                                60000
                );
                text.setTextColor(BaseThemeUtils.getAppForegroundColor());
                Pair<Dialog, LinearLayout> ui = createDialog(
                        c,
                        str("morphe_music_jam_join_your_jam"),
                        String.format(
                                str("morphe_music_jam_code_expires"),
                                minutes
                        ),
                        text,
                        str("morphe_music_jam_done")
                );
                addDialogButton(
                        ui,
                        str("morphe_music_jam_copy_code"),
                        true,
                        () ->
                                (
                                        (ClipboardManager) c.getSystemService(
                                                Context.CLIPBOARD_SERVICE
                                        )
                                ).setPrimaryClip(
                                        ClipData.newPlainText(
                                                str("morphe_music_jam_code_clip"),
                                                code
                                        )
                                )
                );
                addDialogButton(ui, str("morphe_music_jam_show_qr"), true, () ->
                        showQr(c, r)
                );
                ui.first.show();
            } else showQr(c, r);
        });
    }

    private static void showQr(Context c, JSONObject r) {
        byte[] bytes = android.util.Base64.decode(
                r.optString("qr"),
                android.util.Base64.DEFAULT
        );
        ImageView image = new ImageView(c);
        image.setImageBitmap(
                BitmapFactory.decodeByteArray(bytes, 0, bytes.length)
        );
        image.setAdjustViewBounds(true);
        image.setPadding(24, 24, 24, 24);
        Pair<Dialog, LinearLayout> ui = createDialog(
                c,
                str("morphe_music_jam_invite_title"),
                str("morphe_music_jam_invite_message"),
                image,
                str("morphe_music_jam_done")
        );
        addDialogButton(ui, str("morphe_music_jam_copy_link"), true, () ->
                (
                        (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE)
                ).setPrimaryClip(
                        ClipData.newPlainText(
                                str("morphe_music_jam_invitation_clip"),
                                r.optString("invite")
                        )
                )
        );
        ui.first.show();
    }

    @SuppressWarnings("unused")
    public static boolean offer(YouTubeMusicBridge.QueueAccess access, byte[] bytes) {
        try {
            return offerQueueCommand(access, bytes);
        } catch (Exception error) {
            Logger.printInfo(
                    () -> "Could not inspect Jam queue command",
                    error
            );
            if (participant()) {
                unsupported();
                return true;
            }
            return false;
        }
    }

    private static boolean offerQueueCommand(
            YouTubeMusicBridge.QueueAccess access,
            byte[] bytes
    ) {
        if (!ENABLED) return false;
        String[] decoded = QueueCommand.decode(bytes);
        Activity a = Utils.getActivity();
        if (participant()) {
            if (decoded == null) {
                unsupported();
                return true;
            }
            if (a == null || a.isFinishing() || companion == null) {
                Utils.runOnMainThread(() ->
                        Utils.showToastLong(
                                str("morphe_music_jam_reconnecting_toast")
                        )
                );
                return true;
            }
            try {
                edit(a, command(decoded[1]).put("videoId", decoded[0]));
            } catch (Exception error) {
                unsupported();
            }
            return true;
        }
        if (decoded == null || a == null || a.isFinishing()) return false;
        Companion target = companion;
        if (!canRouteQueue(target)) {
            if (JamMirror.active()) {
                Utils.runOnMainThread(() ->
                        Utils.showToastLong(
                                str("morphe_music_jam_reconnecting_toast")
                        )
                );
                return true;
            }
            return false;
        }
        Runnable local = () ->
                access
                        .patch_jamExecutor()
                        .execute(() -> access.patch_jamEnqueue(bytes));
        commands.execute(() -> {
            try {
                JSONObject state = companionCall(
                        a,
                        target,
                        new JSONObject().put("op", "STATE")
                );
                if (!"Participant".equals(state.optString("role"))) {
                    local.run();
                    return;
                }
                call(
                        a,
                        command(decoded[1]).put("videoId", decoded[0]),
                        response ->
                                Utils.showToastLong(
                                        response.optBoolean("ok")
                                                ? str("morphe_music_jam_added_to_jam")
                                                : response.optString("error")
                                )
                );
            } catch (Exception e) {
                Utils.runOnMainThread(() ->
                        Utils.showToastLong(
                                str("morphe_music_jam_unavailable_toast")
                        )
                );
            }
        });
        return true;
    }
}
