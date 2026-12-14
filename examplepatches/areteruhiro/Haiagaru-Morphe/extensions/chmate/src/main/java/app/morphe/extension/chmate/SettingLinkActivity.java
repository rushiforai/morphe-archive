package app.morphe.extension.chmate;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Incoming toggle actions use the existing settings controls and require explicit confirmation. */
public final class SettingLinkActivity extends HaiagaruComposeActivity {
    private final Map<String, SettingLinkEntry> matches = new HashMap<>();
    private final Set<String> ambiguous = new HashSet<>();
    private final List<SettingLinkEntry> entries = new ArrayList<>();
    private final Map<String, SettingLinkRequest> selected = new LinkedHashMap<>();
    private final Map<String, Boolean> desiredValues = new HashMap<>();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private SettingLinkRequest request;
    private SettingLinkBatch batch;
    private LinearLayout root, list;
    private TextView status;
    private EditText search;
    private Button copySelected;
    private CheckBox selectedOnly;
    private String outcome;
    private boolean changed;
    private String restoreQuery = "";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) {
            outcome = state.getString("outcome");
            changed = state.getBoolean("changed");
            restoreQuery = state.getString("query", "");
            ArrayList<String> saved = state.getStringArrayList("selected");
            if (saved != null) for (String url : saved) {
                SettingLinkRequest selection = SettingLinkRequest.parse(url);
                selected.put(key(selection.category, selection.name), selection);
            }
        }
        try {
            if (getIntent().getData() != null) {
                String input = getIntent().getData().toString();
                if (SettingsProfileLink.isProfile(input)) {
                    SettingsProfiles.loadLink(this, input);
                    return;
                }
                if (SettingLinkBatch.isBatch(input)) batch = SettingLinkBatch.parse(input);
                else request = SettingLinkRequest.parse(input);
            }
        } catch (IllegalArgumentException invalid) {
            error(invalid.getMessage());
            return;
        }
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
        root.addView(button("閉じる", this::finish));
        status = new TextView(this);
        status.setText("設定項目を読み込んでいます…");
        root.addView(status);
        HaiagaruUi.showModel(this, request == null && batch == null ? "設定リンクを作成" : "設定リンク", root);

        Set<String> categories = new LinkedHashSet<>();
        if (batch != null) for (SettingLinkRequest change : batch.changes) addRelatedCategories(categories, change.category);
        else if (request != null && !request.category.isEmpty()) addRelatedCategories(categories, request.category);
        else for (SettingsSections.Category category : SettingsSections.Category.values()) categories.add(category.name());
        List<String> loading = new ArrayList<>(categories);
        handler.post(() -> load(loading, 0));
    }

    private void load(List<String> categories, int index) {
        if (isFinishing() || isDestroyed()) return;
        if (index < categories.size()) {
            String category = categories.get(index);
            try {
                entries.addAll(SettingLinkCatalog.category(this, category));
            } catch (RuntimeException failure) {
                android.util.Log.w("Haiagaru", "Setting link category unavailable: " + category, failure);
            }
            handler.postDelayed(() -> load(categories, index + 1), 16);
            return;
        }
        for (SettingLinkEntry entry : entries) {
            if (!entry.toggle()) continue;
            String key = key(entry.category, entry.batchId());
            if (matches.putIfAbsent(key, entry) != null) ambiguous.add(key);
            desiredValues.put(key, ((CompoundButton) entry.control).isChecked());
        }
        for (SettingLinkRequest choice : selected.values()) {
            if (choice.value != null) desiredValues.put(key(choice.category, choice.name), choice.value);
        }
        if (outcome != null) status.setText(outcome);
        else if (batch != null) confirm(batch.changes);
        else if (request != null) {
            SettingLinkEntry entry = resolve(request);
            if (entry == null) error("この版・構成では対応する設定を1件に絞れません。");
            else if (request.value == null) openSetting(entry);
            else confirm(Collections.singletonList(request));
        } else catalog();
    }

    private static String key(String category, String name) {
        return category + ":" + SettingLinkRequest.normalize(name);
    }

    private static void addRelatedCategories(Set<String> categories, String category) {
        categories.add(category);
        categories.addAll(movedCategories(category));
    }

    private static List<String> movedCategories(String category) {
        switch (category) {
            case "GENERAL": return Arrays.asList("LANGUAGE", "TABLET", "NOTIFICATIONS", "EXTERNAL");
            case "ADVANCED": return Arrays.asList("TABLET", "EXTERNAL");
            case "DISPLAY": return Arrays.asList("TABLET", "NOTIFICATIONS");
            case "ARCHIVE": return Collections.singletonList("TABLET");
            default: return Collections.emptyList();
        }
    }

    private SettingLinkEntry resolve(SettingLinkRequest change) {
        if (batch != null) {
            String key = key(change.category, change.name);
            if (ambiguous.contains(key)) return null;
            SettingLinkEntry direct = matches.get(key);
            if (direct != null) return direct;
            SettingLinkEntry moved = null;
            for (String category : movedCategories(change.category)) {
                String candidate = key(category, change.name);
                if (ambiguous.contains(candidate)) return null;
                SettingLinkEntry entry = matches.get(candidate);
                if (entry == null) continue;
                if (moved != null) return null;
                moved = entry;
            }
            return moved;
        }
        SettingLinkEntry found = null;
        for (SettingLinkEntry entry : entries) if (entry.matches(change)) {
            if (found != null) return null;
            found = entry;
        }
        if (found != null) return found;
        List<String> destinations = movedCategories(change.category);
        for (SettingLinkEntry entry : entries) {
            if (!destinations.contains(entry.category) || !entry.matchesName(change)) continue;
            if (found != null) return null;
            found = entry;
        }
        return found;
    }

    private void confirm(List<SettingLinkRequest> changes) {
        List<SettingLinkEntry> resolved = new ArrayList<>();
        Set<String> targets = new HashSet<>();
        for (SettingLinkRequest change : changes) {
            SettingLinkEntry entry = resolve(change);
            if (entry == null || !entry.toggle() || !targets.add(key("", entry.locator()))) {
                error("適用できるトグルを特定できませんでした。リンク元とHaiagaruの版や設定言語を確認してください。");
                return;
            }
            resolved.add(entry);
        }
        status.setText("変更内容を確認してください。「適用」を押すとまとめて変更します。");
        LinearLayout preview = scrollList();
        boolean available = true;
        for (int i = 0; i < changes.size(); i++) {
            SettingLinkEntry entry = resolved.get(i);
            CompoundButton control = (CompoundButton) entry.control;
            boolean canChange = entry.available() || control.isChecked() == changes.get(i).value;
            available &= canChange;
            TextView row = new TextView(this);
            row.setText(title(entry) + "\n現在：" + stateLabel(control.isChecked())
                    + "　→　変更後：" + stateLabel(changes.get(i).value)
                    + (canChange ? "" : "\n現在変更できません。親の設定などを確認してください。"));
            int verticalPadding = Math.round(8 * getResources().getDisplayMetrics().density);
            row.setPadding(0, verticalPadding, 0, verticalPadding);
            preview.addView(row);
        }
        if (resolved.size() == 1) root.addView(button("設定を開く", () -> openSetting(resolved.get(0))));
        Button apply = new Button(this);
        apply.setText("適用");
        apply.setEnabled(available);
        apply.setOnClickListener(view -> {
            apply.setEnabled(false);
            applyChanges(changes, resolved);
            preview.removeAllViews();
            if (preview.getParent() instanceof View) ((View) preview.getParent()).setVisibility(View.GONE);
        });
        root.addView(apply);
    }

    private void applyChanges(List<SettingLinkRequest> changes, List<SettingLinkEntry> resolved) {
        List<String> failures = new ArrayList<>();
        // Apply enabled targets first, then turn off targets in reverse order so a child can be
        // disabled before a parent when the parent was selected first.
        for (boolean enable : new boolean[]{true, false}) {
            for (int index = 0; index < changes.size(); index++) {
                int i = enable ? index : changes.size() - 1 - index;
                if (changes.get(i).value != enable) continue;
                SettingLinkEntry entry = resolved.get(i);
                CompoundButton control = (CompoundButton) entry.control;
                if (control.isChecked() == enable) continue;
                try {
                    if (entry.available()) {
                        changed = true;
                        control.performClick();
                    }
                } catch (RuntimeException failure) {
                    android.util.Log.w("Haiagaru", "Could not complete setting link action", failure);
                    failures.add(entry.label);
                    continue;
                }
                if (control.isChecked() != enable) failures.add(entry.label);
            }
        }
        outcome = failures.isEmpty()
                ? changes.size() + "件の設定を適用しました。\n反映方法は元の設定画面の説明に従ってください。"
                : "一部の設定を適用できませんでした。設定画面で確認してください。\n" + android.text.TextUtils.join("\n", failures);
        status.setText(outcome);
    }

    private void catalog() {
        status.setText("項目の「リンクに含める」を選び、トグルで共有するON／OFFを指定します。項目を長押しすると設定文字列をコピーできます。");
        search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("設定名で検索");
        search.setText(restoreQuery);
        root.addView(search);
        selectedOnly = new CheckBox(this);
        selectedOnly.setText("選択済みだけ表示");
        root.addView(selectedOnly);
        list = scrollList();
        copySelected = button("", this::copyBatch);
        root.addView(copySelected);
        selectedOnly.setOnCheckedChangeListener((v, checked) -> render());
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { render(); }
            public void afterTextChanged(Editable value) {}
        });
        render();
    }

    private LinearLayout scrollList() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        return content;
    }

    private void render() {
        boolean review = selectedOnly.isChecked();
        copySelected.setEnabled(!selected.isEmpty());
        copySelected.setText("選択した設定リンクをコピー（" + selected.size() + "件）");
        list.removeAllViews();
        String query = search.getText().toString();
        int shown = 0;
        String previousCategory = null;
        for (SettingLinkEntry entry : entries) {
            String key = key(entry.category, entry.batchId());
            SettingLinkRequest choice = selected.get(key);
            if (review ? choice == null : !SettingsSections.matches(title(entry) + " " + entry.category, query)) continue;
            if (shown++ >= 60) {
                TextView more = new TextView(this);
                more.setText("設定名を入力して絞り込んでください。");
                list.addView(more);
                break;
            }
            if (!entry.category.equals(previousCategory)) {
                TextView heading = new TextView(this);
                heading.setText(SettingLinkRequest.categoryTitle(entry.category));
                heading.setTextSize(16);
                heading.setTypeface(heading.getTypeface(), android.graphics.Typeface.BOLD);
                int vertical = Math.round(8 * getResources().getDisplayMetrics().density);
                heading.setPadding(0, vertical, 0, vertical);
                list.addView(heading);
                previousCategory = entry.category;
            }
            if (entry.toggle() && !ambiguous.contains(key)) addToggleRow(entry, key);
            else {
                Button row = button(entry.label, () -> copyActions(entry));
                row.setOnLongClickListener(view -> { copySettingString(entry, null); return true; });
                list.addView(row);
            }
        }
    }

    private void addToggleRow(SettingLinkEntry entry, String key) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        int horizontal = Math.round(8 * getResources().getDisplayMetrics().density);
        row.setPadding(horizontal, 0, horizontal, horizontal);

        TextView label = new TextView(this);
        label.setText(entry.label);
        label.setTextSize(16);
        label.setPadding(0, horizontal, 0, horizontal / 2);
        label.setOnClickListener(view -> copyActions(entry));
        label.setOnLongClickListener(view -> {
            copySettingString(entry, desiredValues.getOrDefault(key, ((CompoundButton) entry.control).isChecked()));
            return true;
        });
        row.addView(label);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        CheckBox include = new CheckBox(this);
        include.setText("リンクに含める");
        include.setChecked(selected.containsKey(key));
        Switch target = new Switch(this);
        target.setTextOn("オン");
        target.setTextOff("オフ");
        target.setShowText(true);
        target.setChecked(desiredValues.getOrDefault(key, ((CompoundButton) entry.control).isChecked()));
        controls.addView(include, new LinearLayout.LayoutParams(0, -2, 1));
        controls.addView(target, new LinearLayout.LayoutParams(-2, -2));
        row.addView(controls);

        include.setOnCheckedChangeListener((button, checked) -> {
            if (checked && selected.size() >= SettingLinkBatch.MAX_ITEMS && !selected.containsKey(key)) {
                button.setChecked(false);
                Toast.makeText(this, "設定は最大" + SettingLinkBatch.MAX_ITEMS + "件です。", Toast.LENGTH_SHORT).show();
                return;
            }
            if (checked) selected.put(key, selectedChange(entry, target.isChecked()));
            else selected.remove(key);
            render();
        });
        target.setOnCheckedChangeListener((button, checked) -> {
            desiredValues.put(key, checked);
            if (selected.containsKey(key)) selected.put(key, selectedChange(entry, checked));
            render();
        });
        row.setOnLongClickListener(view -> {
            copySettingString(entry, target.isChecked());
            return true;
        });
        list.addView(row);
        View divider = new View(this);
        divider.setBackgroundColor(0x33000000);
        list.addView(divider, new LinearLayout.LayoutParams(-1, Math.max(1, Math.round(getResources().getDisplayMetrics().density))));
    }

    private SettingLinkRequest selectedChange(SettingLinkEntry entry, boolean value) {
        return new SettingLinkRequest(entry.batchId(), entry.category, value);
    }

    private void copySettingString(SettingLinkEntry entry, Boolean value) {
        try {
            String command = new SettingLinkRequest(entry.label, entry.category, value).command();
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("Haiagaru設定", command));
            Toast.makeText(this, "設定文字列をコピーしました", Toast.LENGTH_SHORT).show();
        } catch (RuntimeException failure) {
            Toast.makeText(this, "設定文字列をコピーできませんでした", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyBatch() {
        try {
            if (selected.size() == 1) {
                SettingLinkRequest choice = selected.values().iterator().next();
                SettingLinkEntry entry = matches.get(key(choice.category, choice.name));
                if (entry == null) throw new IllegalArgumentException("設定を特定できませんでした。");
                SettingLinkRequest readable = new SettingLinkRequest(entry.label, entry.category, choice.value);
                chooseFormat(readable.url(), readable.command());
                return;
            }
            String url = new SettingLinkBatch(new ArrayList<>(selected.values())).url();
            chooseFormat(url, url);
        } catch (IllegalArgumentException invalid) {
            Toast.makeText(this, invalid.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void copyActions(SettingLinkEntry entry) {
        String[] actions = entry.toggle() ? new String[]{"設定を開く", "オンにする", "オフにする"} : new String[]{"設定を開く"};
        new HaiagaruDialog.Builder(this).setTitle(entry.label).setItems(actions, (dialog, index) -> {
            SettingLinkRequest link = new SettingLinkRequest(entry.label, entry.category, index == 0 ? null : index == 1);
            chooseFormat(link.url(), link.command());
        }).setNegativeButton("キャンセル", null).show();
    }

    private void chooseFormat(String url, String postingText) {
        String[] formats = url.equals(postingText)
                ? new String[]{"設定リンクURL（書き込みにも使用）", "AndroidインテントURL"}
                : new String[]{"設定リンクURL", "書き込み用の文字列", "AndroidインテントURL"};
        new HaiagaruDialog.Builder(this).setTitle("リンクの形式").setItems(formats, (dialog, format) -> {
            String text = format == 0 ? url : format < formats.length - 1 ? postingText
                    : new Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage(getPackageName()).toUri(Intent.URI_INTENT_SCHEME);
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("Haiagaru設定リンク", text));
            Toast.makeText(this, "設定リンクをコピーしました", Toast.LENGTH_SHORT).show();
        }).setNegativeButton("キャンセル", null).show();
    }

    private Button button(String label, Runnable action) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(label);
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private static String title(SettingLinkEntry entry) {
        return entry.label + "\n" + SettingsSections.Category.valueOf(entry.category).ja;
    }

    private static String stateLabel(boolean enabled) {
        return enabled ? "オン" : "オフ";
    }

    private void openSetting(SettingLinkEntry entry) {
        startActivity(NativeSettingsPage.categoryIntent(this, entry.category, entry.label));
        finish();
    }

    private void error(String text) {
        new HaiagaruDialog.Builder(this).setTitle("設定リンクを開けません").setMessage(text)
                .setPositiveButton("閉じる", (dialog, which) -> finish())
                .setOnCancelListener(dialog -> finish()).show();
    }

    @Override public void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("outcome", outcome);
        out.putBoolean("changed", changed);
        if (search != null) out.putString("query", search.getText().toString());
        ArrayList<String> links = new ArrayList<>();
        for (SettingLinkRequest selection : selected.values()) links.add(selection.url());
        out.putStringArrayList("selected", links);
    }

    @Override public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (changed && !isChangingConfigurations()) Haiagaru.settingsClosed();
        super.onDestroy();
    }
}
