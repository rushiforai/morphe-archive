package fr.jakubiak.extension.cloud;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** Screen to choose the cloud server. Built in code because extensions carry no resources. */
@SuppressWarnings("unused")
public final class CloudSettingsActivity extends Activity {
    private Switch enabled;
    private Switch https;
    private EditText host;
    private EditText port;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTitle("Cloud server");

        // The activity is reachable from other apps, so it takes no input from the intent:
        // nothing changes unless the user presses the save button.
        CloudRedirect.Config config = CloudRedirect.load(this);

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(24);
        form.setPadding(padding, padding, padding, padding);

        enabled = toggle(form, "Use a custom server", config.enabled);
        host = field(form, "Server address", config.host,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        host.setHint("cloud.example.com");
        port = field(form, "Port", String.valueOf(config.port), InputType.TYPE_CLASS_NUMBER);
        https = toggle(form, "Use HTTPS", config.https);

        TextView note = new TextView(this);
        note.setText("Saving restarts the app. Log out before switching to another server. "
                + "Without HTTPS, your documents and login tokens are sent unencrypted.");
        note.setPadding(0, dp(16), 0, dp(16));
        form.addView(note);

        Button save = new Button(this);
        save.setText("Save and restart");
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                save();
            }
        });
        form.addView(save);

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(form);
        setContentView(scroll);
    }

    private void save() {
        String address = host.getText().toString().trim();
        String portText = port.getText().toString().trim();
        boolean secure = https.isChecked();

        // Accept a pasted URL and split it into its parts.
        int schemeEnd = address.indexOf("://");
        if (schemeEnd >= 0) {
            String scheme = address.substring(0, schemeEnd);
            if (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https")) {
                host.setError("Only http and https are supported");
                return;
            }
            secure = scheme.equalsIgnoreCase("https");
            address = address.substring(schemeEnd + 3);
        }
        if (address.endsWith("/")) address = address.substring(0, address.length() - 1);
        int colon = address.lastIndexOf(':');
        if (address.startsWith("[")) {
            int end = address.indexOf(']');
            if (end < 0) {
                host.setError("Missing ]");
                return;
            }
            if (end + 1 < address.length() && address.charAt(end + 1) == ':') {
                portText = address.substring(end + 2);
            } else if (end + 1 != address.length()) {
                host.setError("Enter only a host name or IP address");
                return;
            }
            address = address.substring(1, end);
        } else if (colon >= 0 && colon == address.indexOf(':')) {
            portText = address.substring(colon + 1);
            address = address.substring(0, colon);
        }

        boolean use = enabled.isChecked();
        if (use && !address.matches("[A-Za-z0-9._:-]+")) {
            host.setError("Enter a host name or IP address, without a path");
            return;
        }
        int number;
        try {
            number = Integer.parseInt(portText);
        } catch (NumberFormatException e) {
            number = 0;
        }
        if (number < 1 || number > 65535) {
            port.setError("1 to 65535");
            return;
        }

        if (!CloudRedirect.save(this, new CloudRedirect.Config(use, address, number, secure))) {
            host.setError("Could not save");
            return;
        }
        restart();
    }

    /** Hooks are installed once per process, so a new process applies the settings. */
    private void restart() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
        Runtime.getRuntime().exit(0);
    }

    private Switch toggle(ViewGroup parent, String label, boolean checked) {
        Switch view = new Switch(this);
        view.setText(label);
        view.setChecked(checked);
        view.setPadding(0, dp(12), 0, dp(12));
        parent.addView(view);
        return view;
    }

    private EditText field(ViewGroup parent, String label, String value, int inputType) {
        TextView title = new TextView(this);
        title.setText(label);
        title.setPadding(0, dp(12), 0, 0);
        parent.addView(title);

        EditText view = new EditText(this);
        view.setInputType(inputType);
        view.setSingleLine(true);
        view.setText(value);
        parent.addView(view);
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
