package app.gboardnet.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * "Network access" screen, opened from Gboard settings.
 * Plain framework views on purpose, so it does not depend on Gboard's (obfuscated) UI code.
 */
public final class NetworkGuardSettingsActivity extends Activity {
    private static final int MAX_LOG_ROWS = 100;
    /** Blocked entries of each kind (hosts, Play services actions) shown before "Show more". */
    private static final int MAX_BLOCKED_ROWS = 3;

    private Switch enabledSwitch;
    private Switch gmsSwitch;
    private Switch offlineVoiceSwitch;
    private Switch loggingSwitch;
    private EditText rulesEdit;
    private EditText gmsEdit;
    private LinearLayout blockedList;
    private LinearLayout allowedList;
    private LinearLayout logList;
    private boolean showAllBlocked;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(Build.VERSION.SDK_INT >= 29
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
        super.onCreate(savedInstanceState);
        NetworkGuard.init(this);
        setTitle("Network access");
        setContentView(buildUi());
        loadConfig();
    }

    /** Coming back after using a feature: show what was blocked in the meantime. */
    @Override
    protected void onResume() {
        super.onResume();
        refreshLists();
        refreshLog();
    }

    private View buildUi() {
        int pad = dp(16);
        LinearLayout root = column();
        root.setPadding(pad, pad, pad, pad);

        enabledSwitch = addSwitch(root, "Block network requests");
        gmsSwitch = addSwitch(root, "Block Google Play services requests");
        offlineVoiceSwitch = addSwitch(root, "Prefer offline voice typing (English)");

        root.addView(header("Blocked"));
        root.addView(caption("Something not working? Use it once, come back, and tick what it needs."));
        blockedList = column();
        root.addView(blockedList, matchWrap());

        allowedList = addCollapsed(root, "Allowed");
        buildAdvanced(addCollapsed(root, "Advanced"));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root);
        if (Build.VERSION.SDK_INT >= 30) {
            scroll.setFitsSystemWindows(true);
        }
        return scroll;
    }

    private void buildAdvanced(LinearLayout root) {
        root.addView(header("Allowed hosts"));
        root.addView(caption("One per line: 'example.com', '*.example.com' (with subdomains) or "
                + "'example.com/path/'."));
        rulesEdit = rulesEditor(InputType.TYPE_TEXT_VARIATION_URI, 4);
        root.addView(rulesEdit, matchWrap());

        root.addView(header("Allowed Play services actions"));
        root.addView(caption("One per line, a trailing * matches a prefix."));
        gmsEdit = rulesEditor(0, 2);
        root.addView(gmsEdit, matchWrap());
        root.addView(button("Save", v -> {
            if (saveConfig()) toast("Saved");
            refreshLists();
        }));

        root.addView(header("Request log"));
        loggingSwitch = addSwitch(root, "Log requests");
        LinearLayout logButtons = new LinearLayout(this);
        logButtons.setOrientation(LinearLayout.HORIZONTAL);
        logButtons.addView(button("Refresh", v -> refreshLog()));
        logButtons.addView(button("Clear", v -> {
            NetworkGuard.clearLog(this);
            refreshLog();
        }));
        root.addView(logButtons, matchWrap());
        logList = column();
        root.addView(logList, matchWrap());

        root.addView(header("Reset"));
        root.addView(button("Forget blocked entries", v -> {
            NetworkGuard.clearBlocked(this);
            refreshLists();
        }));
        root.addView(button("Restore defaults", v -> {
            showConfig(NetworkGuard.defaults());
            if (saveConfig()) toast("Defaults restored");
            refreshLists();
        }));
    }

    private void loadConfig() {
        showConfig(NetworkGuard.current());
        View.OnClickListener save = v -> saveConfig();
        enabledSwitch.setOnClickListener(save);
        loggingSwitch.setOnClickListener(save);
        gmsSwitch.setOnClickListener(save);
        offlineVoiceSwitch.setOnClickListener(save);
    }

    private void showConfig(NetworkGuard.Config c) {
        enabledSwitch.setChecked(c.enabled);
        loggingSwitch.setChecked(c.logging);
        rulesEdit.setText(c.rulesText);
        gmsSwitch.setChecked(c.blockGms);
        gmsEdit.setText(c.gmsRulesText);
        offlineVoiceSwitch.setChecked(c.preferOfflineVoice);
    }

    private boolean saveConfig() {
        boolean saved = false;
        try {
            NetworkGuard.save(this, enabledSwitch.isChecked(), loggingSwitch.isChecked(),
                    textOf(rulesEdit).trim(), gmsSwitch.isChecked(), textOf(gmsEdit).trim(),
                    offlineVoiceSwitch.isChecked());
            saved = true;
        } catch (Exception e) {
            Toast.makeText(this, "Could not save: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        return saved;
    }

    /** Not called when a box is ticked, so rows don't jump between the lists under the user's finger. */
    private void refreshLists() {
        NetworkGuard.Config c = new NetworkGuard.Config(true, true, textOf(rulesEdit), true, textOf(gmsEdit), true);
        List<AccessList.Item> hosts = AccessList.items(textOf(rulesEdit),
                NetworkGuard.blocked(this, NetworkGuard.KIND_HOST), host -> c.allowsUrl(host, "/"));
        List<AccessList.Item> gms = AccessList.items(textOf(gmsEdit),
                NetworkGuard.blocked(this, NetworkGuard.KIND_GMS), c::allowsGms);

        allowedList.removeAllViews();
        blockedList.removeAllViews();
        int hidden = addRows(gms, NetworkGuard.KIND_GMS, gmsEdit) + addRows(hosts, NetworkGuard.KIND_HOST, rulesEdit);
        if (blockedList.getChildCount() == 0) blockedList.addView(caption("Nothing blocked yet."));
        if (hidden > 0) {
            blockedList.addView(button("Show " + hidden + " more", v -> {
                showAllBlocked = true;
                refreshLists();
            }));
        }
    }

    /** Returns how many blocked entries were left out. */
    private int addRows(List<AccessList.Item> items, String kind, EditText edit) {
        int blocked = 0;
        int hidden = 0;
        for (AccessList.Item item : items) {
            if (!item.allowed && ++blocked > MAX_BLOCKED_ROWS && !showAllBlocked) {
                hidden++;
                continue;
            }
            CheckBox box = new CheckBox(this);
            String label = describe(item.rule);
            box.setText(label == null ? item.rule : label + "\n" + item.rule);
            box.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            box.setChecked(item.allowed);
            box.setOnClickListener(v -> setAllowed(kind, edit, item.rule, box.isChecked()));
            (item.allowed ? allowedList : blockedList).addView(box, matchWrap());
        }
        return hidden;
    }

    private void setAllowed(String kind, EditText edit, String rule, boolean allowed) {
        String text = textOf(edit);
        edit.setText(allowed ? AccessList.add(text, rule) : AccessList.remove(text, rule));
        // Keep an unticked rule in the list, so it can be ticked again.
        if (!allowed) NetworkGuard.keepListed(this, kind, rule);
        saveConfig();
    }

    /** Plain words for entries whose name doesn't say what they are for. */
    private static String describe(String rule) {
        switch (rule) {
            case "com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.START":
                return "Scan text: install the text recognizer";
            case "com.google.android.chimera.BoundService.START":
                return "Scan text: run the text recognizer";
            case "com.google.android.gms.clearcut.service.START":
                return "Usage logging";
            case "com.google.android.gms.phenotype.service.START":
                return "Remote feature flags";
            case "tenor.googleapis.com":
                return "GIF search and Emoji Kitchen";
            case "*.tenor.com":
            case "media.tenor.co":
            case "media.googleusercontent.com":
                return "GIF and sticker images";
            case "sticker-pa.googleapis.com":
                return "Sticker packs";
            case "translation.googleapis.com":
                return "Translate";
            case "dl.google.com/android/voice/gboard/":
                return "Offline voice typing download";
            case "*.gstatic.com":
                return "Emoji Kitchen images, dictionaries, emoji data";
            default:
                return null;
        }
    }

    private void refreshLog() {
        logList.removeAllViews();
        List<String> lines = NetworkGuard.readLog(this);
        if (lines.isEmpty()) {
            logList.addView(caption("(empty)"));
            return;
        }
        int shown = 0;
        for (int i = lines.size() - 1; i >= 0 && shown < MAX_LOG_ROWS; i--, shown++) {
            final String line = lines.get(i);
            TextView row = new TextView(this);
            row.setText(line);
            row.setTypeface(Typeface.MONOSPACE);
            row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            row.setPadding(0, dp(4), 0, dp(4));
            if (line.contains(" BLOCK ")) {
                row.setTextColor(0xFFD93025);
                row.setOnClickListener(v -> addRuleFromLog(line));
            }
            logList.addView(row, matchWrap());
        }
    }

    /** Log line format: "MM-dd HH:mm:ss BLOCK layer host/path". */
    private void addRuleFromLog(String line) {
        String[] parts = line.split(" ");
        if (parts.length < 5) return;
        String target = parts[4];
        boolean gms = parts[3].equals("gms");
        int slash = target.indexOf('/');
        String rule = gms || slash < 0 ? target : target.substring(0, slash);
        setAllowed(gms ? NetworkGuard.KIND_GMS : NetworkGuard.KIND_HOST, gms ? gmsEdit : rulesEdit, rule, true);
        refreshLists();
        toast("Allowed " + rule);
    }

    // region View helpers

    private static String textOf(EditText edit) {
        return edit.getText().toString().replace("\r", "");
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private Switch addSwitch(LinearLayout parent, String text) {
        Switch s = new Switch(this);
        s.setText(text);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        s.setPadding(0, dp(8), 0, dp(8));
        parent.addView(s, matchWrap());
        return s;
    }

    /** Adds a button that shows or hides the returned column. */
    private LinearLayout addCollapsed(LinearLayout parent, String title) {
        LinearLayout content = column();
        content.setVisibility(View.GONE);
        Button toggle = button(title + " ▾", null);
        toggle.setOnClickListener(v -> {
            boolean open = content.getVisibility() == View.GONE;
            content.setVisibility(open ? View.VISIBLE : View.GONE);
            toggle.setText(title + (open ? " ▴" : " ▾"));
        });
        parent.addView(toggle, withTopMargin(matchWrap(), dp(12)));
        parent.addView(content, matchWrap());
        return content;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private EditText rulesEditor(int inputVariation, int minLines) {
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | inputVariation);
        e.setTypeface(Typeface.MONOSPACE);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        e.setGravity(Gravity.TOP | Gravity.START);
        e.setMinLines(minLines);
        e.setHorizontallyScrolling(false);
        return e;
    }

    private TextView header(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLayoutParams(withTopMargin(matchWrap(), dp(24)));
        return t;
    }

    private TextView caption(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        t.setAlpha(0.75f);
        t.setPadding(0, dp(4), 0, dp(8));
        return t;
    }

    private Button button(String text, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setOnClickListener(listener);
        return b;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static LinearLayout.LayoutParams withTopMargin(LinearLayout.LayoutParams p, int top) {
        p.topMargin = top;
        return p;
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    // endregion
}
