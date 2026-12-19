package app.template.extension.extension;

import static app.template.extension.extension.OverlayTheme.dp;
import static app.template.extension.extension.OverlayTheme.round;
import static app.template.extension.extension.OverlayTheme.text;
import static app.template.extension.extension.OverlayTheme.toast;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Clean native Settings bottom sheet: AI Assistant switch (off by default),
 * dropdown selectors for Provider, Model (live-fetched + searchable picker),
 * and Response Style, plus API key input and Test/Save actions.
 */
final class SettingsSheet {

    private SettingsSheet() {}

    static void show(final Activity activity, final Runnable onSaved) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final OverlayTheme theme = OverlayTheme.of(activity);
        AiSettings.Config initial = AiSettings.load(activity);

        final LinearLayout sheet = new LinearLayout(activity);
        final Dialog dialog = OverlayTheme.newBottomSheetDialog(activity, theme, sheet);

        TextView title = text(activity, 18, true, theme.onSurface);
        title.setText("Settings");
        TextView subtitle = text(activity, 12, false, theme.subtle);
        subtitle.setText("AI assistant & preferences");
        TextView close = OverlayTheme.closeButton(activity, theme, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        });
        close.setLayoutParams(new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 48)));
        LinearLayout top = OverlayTheme.sheetHeader(activity, theme, title, subtitle, close);
        OverlayTheme.attachSheetDragDismiss(activity, dialog, sheet, top);
        sheet.addView(top);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), dp(activity, 18));

        final boolean[] enabled = {initial.enabled};
        final AiSettings.Provider[] prov = {initial.provider};
        final AiSettings.ResponseMode[] mode = {initial.responseMode};
        final String[] keys = {initial.geminiKey, initial.openrouterKey};
        final String[] models = {initial.geminiModel, initial.openrouterModel};
        final boolean[] showKey = {false};
        @SuppressWarnings("unchecked")
        final List<String>[] fetched = new List[]{
            AiSettings.cachedModels(activity, AiSettings.Provider.GEMINI),
            AiSettings.cachedModels(activity, AiSettings.Provider.OPENROUTER)
        };

        // 1. AI Assistant Switch row
        LinearLayout enableRow = new LinearLayout(activity);
        enableRow.setOrientation(LinearLayout.HORIZONTAL);
        enableRow.setGravity(Gravity.CENTER_VERTICAL);
        enableRow.setBackground(round(dp(activity, 12), theme.chip));
        enableRow.setPadding(dp(activity, 14), dp(activity, 12), dp(activity, 12), dp(activity, 12));

        LinearLayout enableLabels = new LinearLayout(activity);
        enableLabels.setOrientation(LinearLayout.VERTICAL);
        TextView enableTitle = text(activity, 14, true, theme.onSurface);
        enableTitle.setText("AI Assistant");
        TextView enableSub = text(activity, 11, false, theme.subtle);
        enableSub.setText("Show Ask AI & product verdict");
        enableLabels.addView(enableTitle);
        enableLabels.addView(enableSub);
        enableRow.addView(enableLabels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final Switch aiSwitch = new Switch(activity);
        aiSwitch.setChecked(enabled[0]);
        aiSwitch.setThumbTintList(ColorStateList.valueOf(enabled[0] ? theme.accent : theme.subtle));
        aiSwitch.setTrackTintList(ColorStateList.valueOf((theme.accent & 0x00FFFFFF) | 0x44000000));
        enableRow.addView(aiSwitch);
        LinearLayout.LayoutParams erLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        erLp.bottomMargin = dp(activity, 12);
        content.addView(enableRow, erLp);

        // 2. AI Configuration Group (shown when Switch is ON)
        final LinearLayout aiGroup = new LinearLayout(activity);
        aiGroup.setOrientation(LinearLayout.VERTICAL);

        // 2a. Provider dropdown row
        final TextView provValue = dropdownPill(activity, theme);
        aiGroup.addView(settingRow(activity, theme, "AI Provider", provValue), rowSpacing(activity, 10));

        // 2b. API Key row
        aiGroup.addView(sectionLabel(activity, theme, "API Key (stored locally)"));
        LinearLayout keyRow = new LinearLayout(activity);
        keyRow.setOrientation(LinearLayout.HORIZONTAL);
        keyRow.setGravity(Gravity.CENTER_VERTICAL);
        keyRow.setBackground(round(dp(activity, 10), theme.chip));
        keyRow.setPadding(dp(activity, 12), dp(activity, 4), dp(activity, 6), dp(activity, 4));

        final EditText keyInput = new EditText(activity);
        keyInput.setBackground(null);
        keyInput.setTextColor(theme.onSurface);
        keyInput.setHintTextColor(theme.subtle);
        keyInput.setTextSize(14);
        keyInput.setSingleLine(true);
        keyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        keyRow.addView(keyInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView toggleVis = text(activity, 12, true, theme.accent);
        toggleVis.setText("Show");
        toggleVis.setPadding(dp(activity, 10), dp(activity, 8), dp(activity, 10), dp(activity, 8));
        keyRow.addView(toggleVis);
        aiGroup.addView(keyRow, rowSpacing(activity, 12));

        // 2c. Model dropdown + Fetch button
        aiGroup.addView(sectionLabel(activity, theme, "Model"));
        LinearLayout modelRow = new LinearLayout(activity);
        modelRow.setOrientation(LinearLayout.HORIZONTAL);
        modelRow.setGravity(Gravity.CENTER_VERTICAL);

        final TextView modelPicker = dropdownPill(activity, theme);
        modelPicker.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        modelPicker.setPadding(dp(activity, 12), dp(activity, 11), dp(activity, 12), dp(activity, 11));
        modelRow.addView(modelPicker, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView fetchBtn = text(activity, 12, true, theme.onAccent);
        fetchBtn.setText("↻ Fetch");
        fetchBtn.setGravity(Gravity.CENTER);
        fetchBtn.setBackground(round(dp(activity, 10), theme.accent));
        fetchBtn.setPadding(dp(activity, 14), dp(activity, 11), dp(activity, 14), dp(activity, 11));
        LinearLayout.LayoutParams fbLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fbLp.leftMargin = dp(activity, 8);
        modelRow.addView(fetchBtn, fbLp);
        aiGroup.addView(modelRow, rowSpacing(activity, 12));

        // 2d. Response Style dropdown row
        final TextView styleValue = dropdownPill(activity, theme);
        aiGroup.addView(settingRow(activity, theme, "Response Style", styleValue), rowSpacing(activity, 10));

        // Status banner
        final TextView status = text(activity, 12, false, theme.subtle);
        status.setPadding(dp(activity, 2), dp(activity, 2), dp(activity, 2), dp(activity, 8));
        status.setVisibility(View.GONE);
        aiGroup.addView(status);

        content.addView(aiGroup);

        // 3. Action buttons: Test Key (when AI enabled) + Save
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = dp(activity, 4);

        final TextView testBtn = text(activity, 13, true, theme.onSurface);
        testBtn.setText("Test Key");
        testBtn.setGravity(Gravity.CENTER);
        testBtn.setBackground(round(dp(activity, 10), theme.chip));
        testBtn.setPadding(dp(activity, 12), dp(activity, 12), dp(activity, 12), dp(activity, 12));
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tbLp.rightMargin = dp(activity, 8);
        actions.addView(testBtn, tbLp);

        final TextView saveBtn = text(activity, 13, true, theme.onAccent);
        saveBtn.setText("Save");
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setBackground(round(dp(activity, 10), theme.accent));
        saveBtn.setPadding(dp(activity, 12), dp(activity, 12), dp(activity, 12), dp(activity, 12));
        actions.addView(saveBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(actions, actLp);

        scroll.addView(content);
        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        final AiSettings.Provider[] lastProv = {null};
        final Runnable syncUi = new Runnable() {
            @Override public void run() {
                aiGroup.setVisibility(enabled[0] ? View.VISIBLE : View.GONE);
                testBtn.setVisibility(enabled[0] ? View.VISIBLE : View.GONE);
                aiSwitch.setThumbTintList(ColorStateList.valueOf(enabled[0] ? theme.accent : theme.subtle));

                int idx = prov[0] == AiSettings.Provider.OPENROUTER ? 1 : 0;
                provValue.setText(prov[0].label + "  ▾");
                styleValue.setText(mode[0].label + "  ▾");
                if (lastProv[0] != prov[0]) {
                    lastProv[0] = prov[0];
                    keyInput.setHint(idx == 1 ? "sk-or-v1-..." : "AIza...");
                    keyInput.setText(keys[idx]);
                    keyInput.setSelection(keyInput.getText().length());
                }

                String activeModel = models[idx];
                if (activeModel.isEmpty()) {
                    modelPicker.setText(fetched[idx].isEmpty() ? "Tap ↻ Fetch or select  ▾" : "Select model (" + fetched[idx].size() + ")  ▾");
                    modelPicker.setTextColor(theme.subtle);
                } else {
                    modelPicker.setText(activeModel + "  ▾");
                    modelPicker.setTextColor(theme.onSurface);
                }
            }
        };

        final Runnable triggerFetch = new Runnable() {
            @Override public void run() {
                final AiSettings.Provider p = prov[0];
                final int idx = p == AiSettings.Provider.OPENROUTER ? 1 : 0;
                String currentKey = keyInput.getText().toString().trim();
                keys[idx] = currentKey;
                if (p == AiSettings.Provider.GEMINI && currentKey.isEmpty()) {
                    status.setText("Enter your Gemini API key first, then tap ↻ Fetch.");
                    status.setTextColor(0xFFD93025);
                    status.setVisibility(View.VISIBLE);
                    return;
                }
                fetchBtn.setEnabled(false);
                fetchBtn.setText("…");
                status.setText("Fetching models from " + p.label + "...");
                status.setTextColor(theme.subtle);
                status.setVisibility(View.VISIBLE);
                AiClient.fetchModels(p, currentKey, new AiClient.ModelsCallback() {
                    @Override public void onResult(List<String> list, String error) {
                        fetchBtn.setEnabled(true);
                        fetchBtn.setText("↻ Fetch");
                        if (error != null) {
                            status.setText("✗ " + error);
                            status.setTextColor(0xFFD93025);
                            return;
                        }
                        fetched[idx] = list;
                        AiSettings.saveCachedModels(activity, p, list);
                        if (models[idx].isEmpty() && !list.isEmpty()) {
                            models[idx] = list.get(0);
                        }
                        status.setText("✓ Loaded " + list.size() + " models");
                        status.setTextColor(0xFF188038);
                        if (prov[0] == p) syncUi.run();
                    }
                });
            }
        };

        aiSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                enabled[0] = isChecked;
                syncUi.run();
            }
        });
        enableRow.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { aiSwitch.toggle(); }
        });

        provValue.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                PopupMenu pm = new PopupMenu(activity, provValue);
                pm.getMenu().add(0, 0, 0, AiSettings.Provider.GEMINI.label);
                pm.getMenu().add(0, 1, 1, AiSettings.Provider.OPENROUTER.label);
                pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override public boolean onMenuItemClick(MenuItem item) {
                        int oldIdx = prov[0] == AiSettings.Provider.OPENROUTER ? 1 : 0;
                        keys[oldIdx] = keyInput.getText().toString().trim();
                        prov[0] = item.getItemId() == 1 ? AiSettings.Provider.OPENROUTER : AiSettings.Provider.GEMINI;
                        status.setVisibility(View.GONE);
                        syncUi.run();
                        if (prov[0] == AiSettings.Provider.OPENROUTER && fetched[1].isEmpty()) {
                            triggerFetch.run();
                        }
                        return true;
                    }
                });
                pm.show();
            }
        });

        styleValue.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                PopupMenu pm = new PopupMenu(activity, styleValue);
                pm.getMenu().add(0, 0, 0, AiSettings.ResponseMode.CONCISE.label);
                pm.getMenu().add(0, 1, 1, AiSettings.ResponseMode.DETAILED.label);
                pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override public boolean onMenuItemClick(MenuItem item) {
                        mode[0] = item.getItemId() == 1 ? AiSettings.ResponseMode.DETAILED : AiSettings.ResponseMode.CONCISE;
                        syncUi.run();
                        return true;
                    }
                });
                pm.show();
            }
        });

        fetchBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { triggerFetch.run(); }
        });

        modelPicker.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final int idx = prov[0] == AiSettings.Provider.OPENROUTER ? 1 : 0;
                showModelPickerDialog(activity, prov[0], fetched[idx], new ModelPicked() {
                    @Override public void onPicked(String modelId) {
                        models[idx] = modelId;
                        syncUi.run();
                    }
                });
            }
        });

        toggleVis.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                showKey[0] = !showKey[0];
                int sel = keyInput.getSelectionEnd();
                keyInput.setInputType(InputType.TYPE_CLASS_TEXT | (showKey[0]
                    ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    : InputType.TYPE_TEXT_VARIATION_PASSWORD));
                if (sel >= 0) keyInput.setSelection(Math.min(sel, keyInput.getText().length()));
                toggleVis.setText(showKey[0] ? "Hide" : "Show");
            }
        });

        testBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                AiSettings.Config cfg = buildConfig(prov[0], keys, models, keyInput, mode[0], enabled[0]);
                if (!cfg.hasApiKeyOnly()) {
                    status.setText("Enter an API key first.");
                    status.setTextColor(0xFFD93025);
                    status.setVisibility(View.VISIBLE);
                    return;
                }
                if (cfg.activeModel().isEmpty()) {
                    triggerFetch.run();
                    return;
                }
                testBtn.setEnabled(false);
                status.setText("Testing " + cfg.provider.label + " (" + cfg.activeModel() + ")...");
                status.setTextColor(theme.subtle);
                status.setVisibility(View.VISIBLE);
                AiClient.testConnection(cfg, new AiClient.Callback() {
                    @Override public void onResult(String reply, String error) {
                        testBtn.setEnabled(true);
                        if (error != null) {
                            status.setText("✗ " + error);
                            status.setTextColor(0xFFD93025);
                        } else {
                            status.setText("✓ Connected (" + cfg.activeModel() + ")");
                            status.setTextColor(0xFF188038);
                        }
                    }
                });
            }
        });

        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                AiSettings.Config cfg = buildConfig(prov[0], keys, models, keyInput, mode[0], enabled[0]);
                AiSettings.save(activity, cfg);
                toast(activity, cfg.enabled
                    ? (cfg.hasKey() ? "AI enabled · " + cfg.activeModel() : "AI enabled")
                    : "AI disabled");
                dialog.dismiss();
                if (onSaved != null) onSaved.run();
            }
        });

        syncUi.run();
        dialog.setContentView(sheet);
        OverlayTheme.showBottomSheetWindow(activity, dialog, 0f, true);
    }

    private interface ModelPicked {
        void onPicked(String modelId);
    }

    private static void showModelPickerDialog(final Activity activity, AiSettings.Provider prov,
                                              final List<String> allModels,
                                              final ModelPicked callback) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(activity, 16), dp(activity, 12), dp(activity, 16), dp(activity, 8));

        final EditText search = new EditText(activity);
        search.setHint("Filter models or enter custom ID…");
        search.setSingleLine(true);
        search.setTextSize(14);
        box.addView(search);

        final List<String> filtered = new ArrayList<>();
        final ArrayAdapter<String> adapter = new ArrayAdapter<>(
            activity, android.R.layout.simple_list_item_1, filtered);
        ListView lv = new ListView(activity);
        lv.setAdapter(adapter);
        LinearLayout.LayoutParams lvLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 280));
        lvLp.topMargin = dp(activity, 8);
        box.addView(lv, lvLp);

        final Runnable refilter = new Runnable() {
            @Override public void run() {
                String q = search.getText().toString().trim().toLowerCase(Locale.US);
                filtered.clear();
                for (String m : allModels) {
                    if (q.isEmpty() || m.toLowerCase(Locale.US).contains(q)) {
                        filtered.add(m);
                    }
                }
                if (filtered.isEmpty() && !q.isEmpty()) {
                    filtered.add("Use custom: " + search.getText().toString().trim());
                }
                adapter.notifyDataSetChanged();
            }
        };
        refilter.run();
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { refilter.run(); }
        });

        final AlertDialog dlg = new AlertDialog.Builder(activity)
            .setTitle(prov.label + " Models")
            .setView(box)
            .setPositiveButton("Use typed", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int which) {
                    String typed = search.getText().toString().trim();
                    if (!typed.isEmpty()) callback.onPicked(typed);
                }
            })
            .setNegativeButton("Cancel", null)
            .create();

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> parent, View view, int pos, long id) {
                String pick = filtered.get(pos);
                if (pick.startsWith("Use custom: ")) pick = pick.substring("Use custom: ".length());
                callback.onPicked(pick);
                dlg.dismiss();
            }
        });
        dlg.show();
    }

    private static AiSettings.Config buildConfig(AiSettings.Provider prov, String[] keys, String[] models,
                                                 EditText keyInput, AiSettings.ResponseMode mode, boolean enabled) {
        int idx = prov == AiSettings.Provider.OPENROUTER ? 1 : 0;
        keys[idx] = keyInput.getText().toString().trim();
        return new AiSettings.Config(prov, keys[0], keys[1], models[0], models[1], mode, enabled);
    }

    private static LinearLayout settingRow(Activity activity, OverlayTheme theme, String label, View control) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 2), dp(activity, 2), dp(activity, 2), dp(activity, 2));
        TextView lbl = text(activity, 13, true, theme.onSurface);
        lbl.setText(label);
        row.addView(lbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(control);
        return row;
    }

    private static TextView dropdownPill(Activity activity, OverlayTheme theme) {
        TextView tv = text(activity, 12, true, theme.onSurface);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        GradientDrawable bg = round(dp(activity, 10), theme.chip);
        bg.setStroke(Math.max(1, dp(activity, 1)), theme.stroke);
        tv.setBackground(bg);
        tv.setPadding(dp(activity, 12), dp(activity, 9), dp(activity, 12), dp(activity, 9));
        return tv;
    }

    private static LinearLayout.LayoutParams rowSpacing(Activity activity, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, bottomDp);
        return lp;
    }

    private static TextView sectionLabel(Activity activity, OverlayTheme theme, String label) {
        TextView tv = text(activity, 12, true, theme.subtle);
        tv.setText(label);
        tv.setPadding(dp(activity, 2), 0, 0, dp(activity, 6));
        return tv;
    }
}
