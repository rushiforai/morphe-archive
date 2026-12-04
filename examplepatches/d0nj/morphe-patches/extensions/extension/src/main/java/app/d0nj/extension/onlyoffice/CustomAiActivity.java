package app.d0nj.extension.onlyoffice;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

public final class CustomAiActivity extends Activity {

    private static final String[] LABELS = {
        "Chat completions",
        "Responses",
        "Messages",
        "Gemini",
    };
    private static final String[] VALUES = {
        "chat",
        "responses",
        "messages",
        "gemini",
    };

    private EditText urlField;
    private EditText modelField;
    private Spinner protocolField;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTitle("Custom AI provider");

        int pad = dp(20);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, pad);

        urlField = field(layout, "Base URL", "https://api.example.com/v1");
        protocolField = spinner(layout);
        modelField = field(layout, "Model ID", "optional");

        Button save = new Button(this);
        save.setText("Save");
        save.setOnClickListener(view -> save());
        layout.addView(save, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);

        SharedPreferences prefs = CustomAi.prefs(this);
        urlField.setText(prefs.getString("url", ""));
        modelField.setText(prefs.getString("model", ""));
        String protocol = prefs.getString("protocol", "chat");
        for (int i = 0; i < VALUES.length; i++) {
            if (VALUES[i].equals(protocol)) {
                protocolField.setSelection(i);
                break;
            }
        }

        getWindow().setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        );
    }

    private void save() {
        int index = protocolField.getSelectedItemPosition();
        String protocol = index >= 0 && index < VALUES.length ? VALUES[index] : "chat";
        CustomAi.prefs(this).edit()
            .putString("url", urlField.getText().toString().trim())
            .putString("protocol", protocol)
            .putString("model", modelField.getText().toString().trim())
            .apply();
        finish();
    }

    private EditText field(LinearLayout layout, String label, String hint) {
        TextView text = new TextView(this);
        text.setText(label);
        layout.addView(text, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setSingleLine(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = dp(12);
        layout.addView(field, params);
        return field;
    }

    private Spinner spinner(LinearLayout layout) {
        TextView text = new TextView(this);
        text.setText("Protocol");
        layout.addView(text, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, LABELS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = dp(12);
        layout.addView(spinner, params);
        return spinner;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
