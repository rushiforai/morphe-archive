package app.prism.integration.twitter.settings;

import static app.prism.integration.twitter.settings.PrismSettingsWidgets.add;
import static app.prism.integration.twitter.settings.PrismSettingsWidgets.dp;
import static app.prism.integration.twitter.settings.PrismSettingsWidgets.text;

import android.app.Fragment;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import app.prism.integration.twitter.api.PrismCaptureJob;
import app.prism.integration.twitter.api.PrismConnection;
import app.prism.integration.twitter.api.PrismConnectionClient;
import app.prism.integration.twitter.api.PrismConnectionStore;
import app.prism.integration.twitter.api.PrismHttpException;
import java.io.IOException;
import java.net.ProtocolException;
import java.net.URI;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Hosted by Piko's settings activity through its custom-screen registration API. */
@SuppressWarnings("deprecation")
public final class PrismSettingsFragment extends Fragment {
    private static final Executor WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Screen screen;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        Screen current = new Screen(inflater.getContext());
        screen = current;
        current.connect.setOnClickListener(view -> connect(current));
        current.primary.setOnClickListener(view -> {
            if (current.nameChanged()) rename(current);
            else test(current);
        });
        current.name.setOnEditorActionListener((field, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE || !current.nameChanged()) return false;
            if (current.primary.isEnabled()) rename(current);
            return true;
        });
        current.disconnect.setOnClickListener(view -> disconnect(current));
        current.code.setOnEditorActionListener((field, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE || !current.connect.isEnabled()) return false;
            connect(current);
            return true;
        });
        run(current, "loading", "storage_unreadable", store -> Status.from(store.load(), null));
        return current.root;
    }

    @Override
    public void onDestroyView() {
        if (screen != null) screen.code.setText("");
        screen = null;
        super.onDestroyView();
    }

    private void connect(Screen current) {
        String name = current.deviceName();
        String code = current.code.getText().toString();
        run(current, "pairing", "storage_unreadable", store -> {
            PrismConnection existing = store.load();
            if (existing != null) return Status.from(existing, null);

            PrismConnection paired;
            try {
                paired = new PrismConnectionClient().pair(code, name);
            } catch (IllegalArgumentException invalid) {
                return Status.from(null, "code_invalid");
            } catch (PrismHttpException error) {
                return Status.from(null, error.statusCode() == 410 ? "code_expired" : "pairing_failed");
            } catch (ProtocolException error) {
                return Status.from(null, "pairing_failed");
            } catch (IOException error) {
                return Status.from(null, "pairing_network_failed");
            }

            try {
                store.save(paired);
            } catch (IOException error) {
                return Status.unreadable("pairing_save_failed");
            }
            return Status.from(paired, "pairing_complete");
        });
    }

    private void rename(Screen current) {
        String name = current.deviceName();
        run(current, "renaming", "storage_unreadable", store -> {
            PrismConnection saved = store.load();
            if (saved == null) return Status.from(null, null);
            PrismConnection updated;
            try {
                updated = new PrismConnectionClient().rename(saved, name);
            } catch (PrismHttpException error) {
                return Status.from(saved, error.statusCode() == 401 ? "connection_rejected" : "rename_failed");
            } catch (IOException error) {
                return Status.from(saved, "rename_failed");
            }
            try {
                store.save(updated);
            } catch (IOException error) {
                return Status.from(saved, "rename_local_failed");
            }
            return Status.from(updated, "renamed");
        });
    }

    private void test(Screen current) {
        run(current, "checking", "storage_unreadable", store -> {
            PrismConnection saved = store.load();
            if (saved == null) return Status.from(null, null);
            try {
                new PrismConnectionClient().testConnection(saved);
                return Status.from(saved, "check_success");
            } catch (PrismHttpException error) {
                return Status.from(saved, error.statusCode() == 401 ? "connection_rejected" : "check_failed");
            } catch (ProtocolException error) {
                return Status.from(saved, "check_failed");
            } catch (IOException error) {
                return Status.from(saved, "check_network_failed");
            }
        });
    }

    private void disconnect(Screen current) {
        Context app = current.root.getContext().getApplicationContext();
        run(current, "disconnecting", "disconnect_failed", store -> {
            store.clear();
            PrismCaptureJob.clearPending(app);
            return Status.from(null, "disconnected");
        });
    }

    private void run(Screen current, String progress, String storageError, Operation operation) {
        if (current.busy) return;
        current.setBusy(progress);
        Context app = current.root.getContext().getApplicationContext();
        WORKER.execute(() -> {
            Status result;
            try {
                result = operation.run(new PrismConnectionStore(app));
            } catch (IOException error) {
                result = Status.unreadable(storageError);
            }
            Status completed = result;
            MAIN.post(() -> {
                if (screen == current) current.render(completed);
            });
        });
    }

    private interface Operation {
        Status run(PrismConnectionStore store) throws IOException;
    }

    private static final class Status {
        final URI origin;
        final String name;
        final boolean unreadable;
        final String message;

        private Status(PrismConnection connection, boolean unreadable, String message) {
            origin = connection == null ? null : connection.origin();
            name = connection == null ? PrismConnection.DEFAULT_NAME : connection.name();
            this.unreadable = unreadable;
            this.message = message;
        }

        static Status from(PrismConnection connection, String message) {
            return new Status(connection, false, message);
        }

        static Status unreadable(String message) {
            return new Status(null, true, message);
        }
    }

    private static final class Screen {
        final ScrollView root;
        final TextView title;
        final TextView details;
        final TextView preview;
        final TextView feedback;
        final TextView nameLabel;
        final EditText name;
        final EditText code;
        final TextView connect;
        final TextView primary;
        final TextView disconnect;
        Status state;
        boolean busy;

        Screen(Context context) {
            root = new ScrollView(context);
            root.setFillViewport(true);
            root.setBackgroundColor(PrismSettingsWidgets.backgroundColor(context));

            LinearLayout body = new LinearLayout(context);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setFocusableInTouchMode(true);
            body.setPadding(dp(context, 20), dp(context, 16), dp(context, 20), dp(context, 16));
            root.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            title = PrismSettingsWidgets.titleText(context);
            title.setAccessibilityHeading(true);
            details = PrismSettingsWidgets.summaryText(context);
            preview = PrismSettingsWidgets.summaryText(context);
            feedback = PrismSettingsWidgets.summaryText(context);
            feedback.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            nameLabel = PrismSettingsWidgets.summaryText(context);
            nameLabel.setText(text(context, "device_name"));
            name = PrismSettingsWidgets.textInput(context, PrismConnection.DEFAULT_NAME, InputType.TYPE_CLASS_TEXT);
            name.setId(View.generateViewId());
            nameLabel.setLabelFor(name.getId());
            name.setSingleLine(true);
            name.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
            code = PrismSettingsWidgets.textInput(context, text(context, "pairing_code"),
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            code.setSingleLine(true);
            code.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
            code.setSaveEnabled(false);
            code.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
            connect = PrismSettingsWidgets.sheetButton(context, text(context, "connect"));
            primary = PrismSettingsWidgets.sheetButton(context, text(context, "test"));
            disconnect = PrismSettingsWidgets.dialogButton(context, text(context, "disconnect"));
            connect.setMinHeight(dp(context, 48));
            primary.setMinHeight(dp(context, 48));
            disconnect.setMinHeight(dp(context, 48));

            add(body, title, 0);
            add(body, details, 6);
            add(body, nameLabel, 16);
            add(body, name, 4);
            add(body, code, 12);
            add(body, preview, 8);
            add(body, connect, 12);
            add(body, primary, 12);
            add(body, disconnect, 8);
            add(body, feedback, 12);
            body.requestFocus();
            var watcher = new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence value, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable value) {
                    if (!busy) showFeedback(null);
                    updatePreview();
                }
            };
            name.addTextChangedListener(watcher);
            code.addTextChangedListener(watcher);
        }

        void setBusy(String message) {
            busy = true;
            updateControls();
            showFeedback(message);
        }

        void render(Status result) {
            if (state == null || !state.name.equals(result.name) || (state.origin != null && result.origin == null)) {
                name.setText(result.name);
                name.setSelection(name.length());
            }
            state = result;
            busy = false;
            if (result.origin != null || result.unreadable) code.setText("");
            updateControls();
            showFeedback(result.message);
        }

        private void updateControls() {
            Context context = root.getContext();
            boolean paired = state != null && state.origin != null;
            boolean unreadable = state != null && state.unreadable;
            boolean unpaired = state != null && !paired && !unreadable;
            setVisible(title, state != null);
            setVisible(details, state != null && !unreadable);
            setVisible(nameLabel, paired || unpaired);
            setVisible(name, paired || unpaired);
            name.setImeOptions((paired ? EditorInfo.IME_ACTION_DONE : EditorInfo.IME_ACTION_NEXT)
                    | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
            name.setEnabled(!busy);
            setVisible(code, unpaired);
            setVisible(connect, unpaired);
            setVisible(primary, paired);
            setVisible(disconnect, paired || unreadable);
            if (state != null) {
                title.setText(text(context, paired ? "paired" : unreadable ? "unavailable" : "connect_title"));
                details.setText(paired ? state.origin.toString() : text(context, "pairing_help"));
            }
            disconnect.setText(text(context, unreadable ? "reset" : "disconnect"));
            code.setEnabled(!busy);
            disconnect.setEnabled(!busy);
            updatePreview();
        }

        String deviceName() {
            return PrismConnection.normalizeName(name.getText().toString());
        }

        boolean nameChanged() {
            return state != null && state.origin != null && !state.name.equals(deviceName());
        }

        private void updatePreview() {
            boolean valid = PrismConnection.validName(deviceName());
            name.setError(!valid && name.length() > 0 ? text(root.getContext(), "invalid_name") : null);
            primary.setText(text(root.getContext(), nameChanged() ? "save_name" : "test"));
            primary.setEnabled(!busy && valid);
            String value = code.getText().toString().trim();
            boolean entered = state != null && state.origin == null && !state.unreadable && !value.isEmpty();
            URI origin = null;
            if (entered) {
                try {
                    origin = PrismConnectionClient.pairingOrigin(value);
                } catch (IllegalArgumentException ignored) {
                    // Keep incomplete codes editable until they have a valid instance address.
                }
            }
            if (origin != null) preview.setText(text(root.getContext(), "instance_preview", origin));
            setVisible(preview, origin != null);
            connect.setEnabled(entered && valid && !busy);
        }

        private void showFeedback(String message) {
            feedback.setText(message == null ? "" : text(root.getContext(), message));
            setVisible(feedback, message != null);
        }
    }

    private static void setVisible(View view, boolean visible) {
        view.setVisibility(visible ? View.VISIBLE : View.GONE);
    }
}
