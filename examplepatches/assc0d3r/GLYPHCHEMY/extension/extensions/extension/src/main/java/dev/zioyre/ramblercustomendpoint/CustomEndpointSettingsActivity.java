package dev.zioyre.ramblercustomendpoint;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import dev.zioyre.ramblercustomendpoint.bridge.RamblerEnhancementsBridge;
import dev.zioyre.ramblercustomendpoint.net.HealthChecker;

/**
 * Standalone settings screen (registered with {@code exported="false"}), opened from the
 * "Custom Endpoint" row injected into Gboard's Rambler / Voice typing settings. Built entirely
 * in code so the extension carries no resources.
 */
public final class CustomEndpointSettingsActivity extends Activity {
    static final String[] MODE_VALUES = {
        CustomEndpointSettings.MODE_AUTO, CustomEndpointSettings.MODE_STT_LLM,
        CustomEndpointSettings.MODE_VOXTRAL,
    };
    static final String[] MODE_LABELS = {"Auto (Server Default)", "STT + LLM", "Voxtral"};
    static final String[] SILENCE_LABELS = {"Off", "2 seconds", "3 seconds", "5 seconds", "10 seconds"};

    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean loading;

    private RadioButton googleRadio;
    private RadioButton customRadio;
    private EditText urlField;
    private EditText tokenField;
    private Spinner modeSpinner;
    private EditText languageField;
    private Switch partialsSwitch;
    private Switch cleanupSwitch;
    private Spinner silenceSpinner;
    private EditText instructionField;
    private Switch reuseRulesSwitch;
    private Switch appContextSwitch;
    private Switch appendOnlySwitch;
    private Switch dictionarySwitch;
    private Switch pipelineSwitch;
    private Switch overlaySwitch;
    private Switch fallbackToGoogleSwitch;
    private TextView urlError;
    private TextView testResult;
    private TextView lastErrorView;
    private Button testButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Rambler Custom Endpoint");
        setContentView(buildContent());
        bind(CustomEndpointSettings.read(this));
        refreshLastError();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshLastError();
    }

    @Override
    protected void onPause() {
        persist();
        super.onPause();
    }

    private View buildContent() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        root.setPadding(pad, pad, pad, dp(32));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(header("Voice typing backend"));
        RadioGroup backend = new RadioGroup(this);
        googleRadio = new RadioButton(this);
        googleRadio.setId(View.generateViewId());
        googleRadio.setText("Google Rambler (default)");
        customRadio = new RadioButton(this);
        customRadio.setId(View.generateViewId());
        customRadio.setText("Custom Self-Hosted Endpoint");
        backend.addView(googleRadio);
        backend.addView(customRadio);
        backend.setOnCheckedChangeListener((group, id) -> persist());
        root.addView(backend);
        root.addView(note("When the custom endpoint is selected, the Rambler mic key and "
                + "Spacebar long-press stream audio only to your gateway — nothing is sent to Google."));

        root.addView(header("Gateway"));
        urlField = field("Gateway WebSocket URL", "wss://gateway.example.com/v1/rambler/stream",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI, root);
        urlError = note("");
        urlError.setTextColor(0xFFD93025);
        root.addView(urlError);
        tokenField = field("Auth Bearer Token (optional)", "token",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, root);
        CheckBox showToken = new CheckBox(this);
        showToken.setText("Show token");
        showToken.setOnCheckedChangeListener((b, show) -> {
            int sel = tokenField.getSelectionEnd();
            tokenField.setInputType(InputType.TYPE_CLASS_TEXT | (show
                    ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    : InputType.TYPE_TEXT_VARIATION_PASSWORD));
            tokenField.setSelection(Math.max(0, sel));
        });
        root.addView(showToken);

        testButton = new Button(this);
        testButton.setText("Test Connection");
        testButton.setOnClickListener(v -> testConnection());
        root.addView(testButton);
        testResult = note("");
        testResult.setTypeface(Typeface.MONOSPACE);
        root.addView(testResult);
        lastErrorView = note("");
        lastErrorView.setTextColor(0xFFD93025);
        lastErrorView.setVisibility(View.GONE);
        root.addView(lastErrorView);

        root.addView(header("Recognition"));
        root.addView(label("Pipeline mode"));
        modeSpinner = spinner(MODE_LABELS, root);
        languageField = field("Language hint (auto, en, zh-TW, …)", "auto",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, root);
        partialsSwitch = toggle("Streaming partials (composing preview)", root);
        cleanupSwitch = toggle("LLM cleanup", root);
        root.addView(label("Silence auto-stop"));
        silenceSpinner = spinner(SILENCE_LABELS, root);

        root.addView(header("Privacy & context"));
        instructionField = field("Custom instruction", "Keep it concise and natural.",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, root);
        instructionField.setMinLines(2);
        boolean re = RamblerEnhancementsBridge.isInstalled();
        reuseRulesSwitch = toggle("Reuse Rambler Enhancements rules if installed"
                + (re ? " (detected)" : " (not detected)"), root);
        appContextSwitch = toggle("Forward app context (app name, field type, hint)", root);
        appendOnlySwitch = toggle("Append-only (never send text around the cursor)", root);
        dictionarySwitch = toggle("Forward personal dictionary words", root);
        pipelineSwitch = toggle("Apply Rambler Enhancements text pipeline (snippets, replace, voice send)"
                + (re ? "" : " — not detected"), root);
        overlaySwitch = toggle("Fallback status pill (only if Gboard's native Rambler header is unavailable)", root);
        fallbackToGoogleSwitch = toggle("Fall back to Google Rambler if gateway fails", root);
        root.addView(note("Off by default for privacy. When enabled, if your gateway is unreachable "
                + "or errors, Gboard starts stock Google Rambler automatically (Google will receive "
                + "that dictation's audio)."));
        root.addView(note("Password fields and fields that opt out of personalized learning never "
                + "forward surrounding text or hints, regardless of these settings."));

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                persist();
            }
        };
        urlField.addTextChangedListener(watcher);
        tokenField.addTextChangedListener(watcher);
        languageField.addTextChangedListener(watcher);
        instructionField.addTextChangedListener(watcher);
        return scroll;
    }

    private void bind(CustomEndpointSettings.Snapshot s) {
        loading = true;
        (s.enabled ? customRadio : googleRadio).setChecked(true);
        urlField.setText(s.url);
        tokenField.setText(s.token);
        modeSpinner.setSelection(indexOf(MODE_VALUES, s.mode));
        languageField.setText(s.language);
        partialsSwitch.setChecked(s.streamingPartials);
        cleanupSwitch.setChecked(s.cleanup);
        int si = 0;
        for (int i = 0; i < CustomEndpointSettings.SILENCE_TIMEOUT_CHOICES_MS.length; i++) {
            if (CustomEndpointSettings.SILENCE_TIMEOUT_CHOICES_MS[i] == s.silenceTimeoutMs) {
                si = i;
            }
        }
        silenceSpinner.setSelection(si);
        instructionField.setText(s.customInstruction);
        reuseRulesSwitch.setChecked(s.reuseRamblerEnhancementsRules);
        appContextSwitch.setChecked(s.forwardAppContext);
        appendOnlySwitch.setChecked(s.appendOnly);
        dictionarySwitch.setChecked(s.forwardDictionaryWords);
        pipelineSwitch.setChecked(s.ramblerEnhancementsTextPipeline);
        overlaySwitch.setChecked(s.statusOverlay);
        fallbackToGoogleSwitch.setChecked(s.fallbackToGoogle);
        loading = false;
        validateUrl();
    }

    private CustomEndpointSettings.Snapshot collect() {
        return new CustomEndpointSettings.Snapshot(
                customRadio.isChecked(),
                urlField.getText().toString(),
                tokenField.getText().toString(),
                MODE_VALUES[Math.max(0, modeSpinner.getSelectedItemPosition())],
                languageField.getText().toString(),
                partialsSwitch.isChecked(),
                cleanupSwitch.isChecked(),
                CustomEndpointSettings.SILENCE_TIMEOUT_CHOICES_MS[
                        Math.max(0, silenceSpinner.getSelectedItemPosition())],
                instructionField.getText().toString(),
                reuseRulesSwitch.isChecked(),
                appContextSwitch.isChecked(),
                appendOnlySwitch.isChecked(),
                dictionarySwitch.isChecked(),
                pipelineSwitch.isChecked(),
                overlaySwitch.isChecked(),
                fallbackToGoogleSwitch.isChecked());
    }

    void persist() {
        if (loading || customRadio == null) {
            return;
        }
        CustomEndpointSettings.write(this, collect());
        validateUrl();
    }

    private void validateUrl() {
        String raw = urlField.getText().toString().trim();
        String msg = "";
        if (raw.isEmpty()) {
            msg = customRadio.isChecked() ? "A gateway URL is required for the custom endpoint." : "";
        } else {
            try {
                EndpointUrl e = EndpointUrl.parse(raw);
                msg = "→ " + e.streamUrl();
                urlError.setTextColor(0xFF5F6368);
                urlError.setText(msg);
                return;
            } catch (IllegalArgumentException ex) {
                msg = ex.getMessage();
            }
        }
        urlError.setTextColor(0xFFD93025);
        urlError.setText(msg);
    }

    private void refreshLastError() {
        if (lastErrorView == null) {
            return;
        }
        String last = CustomEndpointSettings.readLastError(this);
        if (last.isEmpty()) {
            lastErrorView.setVisibility(View.GONE);
        } else {
            lastErrorView.setText("Last dictation error: " + last);
            lastErrorView.setVisibility(View.VISIBLE);
        }
    }

    private void testConnection() {
        persist();
        final CustomEndpointSettings.Snapshot s = collect();
        final EndpointUrl endpoint = EndpointUrl.parseOrNull(s.url);
        if (endpoint == null) {
            testResult.setText("✗ Enter a valid ws:// or wss:// URL first");
            return;
        }
        testButton.setEnabled(false);
        testResult.setText("Testing " + endpoint.healthUrl() + " …");
        Thread t = new Thread(() -> {
            final HealthChecker.Result r = HealthChecker.check(endpoint, s.token, 8000);
            main.post(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                testButton.setEnabled(true);
                testResult.setText(r.describe());
            });
        }, "rce-health");
        t.setDaemon(true);
        t.start();
    }

    // --- tiny view helpers --------------------------------------------------------------------

    private TextView header(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(0xFF1A73E8);
        tv.setPadding(0, dp(20), 0, dp(6));
        return tv;
    }

    private TextView label(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tv.setPadding(0, dp(10), 0, dp(2));
        return tv;
    }

    private TextView note(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setAlpha(0.8f);
        tv.setPadding(0, dp(2), 0, dp(4));
        return tv;
    }

    private EditText field(String labelText, String hint, int inputType, LinearLayout parent) {
        parent.addView(label(labelText));
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setInputType(inputType);
        et.setSingleLine((inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0);
        et.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        parent.addView(et, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return et;
    }

    private Switch toggle(String text, LinearLayout parent) {
        Switch sw = new Switch(this);
        sw.setText(text);
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        sw.setPadding(0, dp(8), 0, dp(8));
        sw.setOnCheckedChangeListener((CompoundButton b, boolean checked) -> persist());
        parent.addView(sw, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return sw;
    }

    private Spinner spinner(String[] labels, LinearLayout parent) {
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(adapter);
        sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                persist();
            }

            @Override
            public void onNothingSelected(AdapterView<?> p) {
            }
        });
        parent.addView(sp);
        return sp;
    }

    private static int indexOf(String[] values, String v) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(v)) {
                return i;
            }
        }
        return 0;
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }
}
