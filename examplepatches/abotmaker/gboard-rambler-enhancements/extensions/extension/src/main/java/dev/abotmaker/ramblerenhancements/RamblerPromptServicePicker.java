package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.graphics.Typeface;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * "AI service for this prompt" in both prompt editors. Starts on the usual service, and asks for a
 * key right there when the picked service has none yet.
 */
final class RamblerPromptServicePicker {
    private final Activity activity;
    private final RamblerWaveformDialogs.Palette pal;
    private final List<String> ids = new ArrayList<String>();
    private final List<TextView> pills = new ArrayList<TextView>();
    private final TextView note;
    private final TextView getKey;
    private final EditText keyInput;
    private String selected;

    /** Adds the choice to {@code form}. Without a working AI service there is nothing to choose. */
    RamblerPromptServicePicker(
            Activity activity,
            LinearLayout form,
            RamblerWaveformDialogs.Palette pal,
            String current) {
        this.activity = activity;
        this.pal = pal;
        this.selected = RamblerWritingToolsByokClient.normalizeServiceId(current);
        int dp = RamblerUiKit.dp(activity, 1);
        note = new TextView(activity);
        keyInput = new EditText(activity);
        getKey = RamblerUiKit.createPillButton(activity, "", true, pal, null);

        RamblerWritingToolsByokClient.Config usual =
                RamblerWritingToolsByokClient.readConfig(activity);
        if (!usual.isReady()) {
            return;
        }

        TextView header = new TextView(activity);
        header.setText(RamblerText.get(activity, R.string.rambler_prompt_service_header));
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(pal.accent);
        form.addView(header, spaced(dp * 12));

        RamblerUiKit.FlowRowLayout row = new RamblerUiKit.FlowRowLayout(activity, dp * 8, dp * 8);
        addPill(row, "", RamblerText.format(
                activity, R.string.rambler_prompt_service_usual, usual.serviceName()));
        for (RamblerWritingToolsByokClient.Preset preset : RamblerWritingToolsByokClient.PRESETS) {
            if (!preset.id.equals(usual.presetId())) {
                addPill(row, preset.id, RamblerWritingToolsByokClient.serviceName(preset.id));
            }
        }
        form.addView(row, spaced(dp * 6));

        note.setText(RamblerText.get(activity, R.string.rambler_prompt_service_note));
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        note.setTextColor(pal.secondary);
        form.addView(note, spaced(dp * 6));

        keyInput.setTag("prompt_service_key");
        keyInput.setHint(RamblerText.get(activity, R.string.rambler_wt_byok_api_key_hint));
        keyInput.setSingleLine(true);
        keyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        RamblerUiKit.styleInput(activity, keyInput);
        form.addView(keyInput, spaced(dp * 6));
        LinearLayout.LayoutParams getKeyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        getKeyLp.topMargin = dp * 6;
        form.addView(getKey, getKeyLp);
        refresh();
    }

    private static LinearLayout.LayoutParams spaced(int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = top;
        return lp;
    }

    private void addPill(ViewGroup row, String id, String label) {
        TextView pill = RamblerUiKit.createPillButton(activity, label, false, pal, () -> {
            selected = id;
            keyInput.setText("");
            refresh();
        });
        pill.setTag("prompt_service_" + id);
        ids.add(id);
        pills.add(pill);
        row.addView(pill);
    }

    private boolean needsKey() {
        // The usual service has no pill of its own, so a prompt set to it shows as "Usual".
        return !selected.isEmpty() && ids.contains(selected)
                && RamblerWritingToolsByokClient.readProviderApiKey(activity, selected).isEmpty();
    }

    private void refresh() {
        String shown = ids.contains(selected) ? selected : "";
        for (int i = 0; i < pills.size(); i++) {
            RamblerUiKit.stylePillButton(activity, pills.get(i), ids.get(i).equals(shown), pal);
        }
        note.setVisibility(shown.isEmpty() ? View.GONE : View.VISIBLE);
        int keyVisibility = needsKey() ? View.VISIBLE : View.GONE;
        keyInput.setVisibility(keyVisibility);
        getKey.setVisibility(keyVisibility);
        RamblerWritingToolsByokClient.Preset preset =
                RamblerWritingToolsByokClient.presetById(shown);
        if (preset != null) {
            getKey.setText(preset.displayApiKeyButtonLabel(activity));
            getKey.setOnClickListener(v ->
                    RamblerWritingToolsDialogs.openExternalUrl(activity, preset.apiKeyUrl));
        }
    }

    /** Saves a newly typed key. False, with a message, when the picked service still needs one. */
    boolean saveKey() {
        if (!needsKey()) {
            return true;
        }
        String key = keyInput.getText().toString().trim();
        if (key.isEmpty()) {
            Toast.makeText(
                    activity,
                    RamblerText.format(
                            activity,
                            R.string.rambler_byok_key_missing,
                            RamblerWritingToolsByokClient.serviceName(selected)),
                    Toast.LENGTH_SHORT).show();
            return false;
        }
        return RamblerWritingToolsByokClient.writeProviderApiKeys(
                activity, Collections.singletonMap(selected, key));
    }

    String selected() {
        return selected;
    }

    /**
     * Resolves the AI config to use when testing a prompt right from the editor, including any
     * unsaved key typed into this picker. Returns {@code null} when no usable service is ready.
     */
    RamblerWritingToolsByokClient.Config resolveConfigForTest() {
        RamblerWritingToolsByokClient.Config usual =
                RamblerWritingToolsByokClient.readConfig(activity);
        if (!usual.isReady()) {
            return null;
        }
        if (selected.isEmpty() || selected.equals(usual.presetId())) {
            return usual;
        }
        String typed = keyInput.getText() == null ? "" : keyInput.getText().toString().trim();
        if (needsKey() && !typed.isEmpty()) {
            RamblerWritingToolsByokClient.Preset preset =
                    RamblerWritingToolsByokClient.presetById(selected);
            if (preset != null) {
                return new RamblerWritingToolsByokClient.Config(
                        true, preset.provider, typed, preset.baseUrl, preset.model);
            }
        }
        return RamblerWritingToolsByokClient.forService(activity, usual, selected);
    }
}
