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
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import app.prism.integration.twitter.api.PrismTitlePreferences;
import app.prism.integration.twitter.api.PrismTitleTemplate;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@SuppressWarnings("deprecation")
public final class PrismTitleTemplateFragment extends Fragment {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Executor WORKER = Executors.newSingleThreadExecutor();
    private static final String DRAFT = "prismTitleDraft";

    private Editor editor;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        Editor current = new Editor(inflater.getContext());
        editor = current;
        String draft = state == null ? null : state.getString(DRAFT);
        current.save.setOnClickListener(view -> save(current));
        current.input.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE || !current.save.isEnabled()) return false;
            save(current);
            return true;
        });

        WORKER.execute(() -> {
            String saved = PrismTitlePreferences.load(current.appContext);
            MAIN.post(() -> {
                if (editor != current) return;
                current.saved = saved;
                current.input.setText(draft == null ? saved : draft);
                current.input.setSelection(current.input.length());
                current.refresh();
            });
        });
        return current.root;
    }

    @Override
    public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (editor != null && editor.saved != null) state.putString(DRAFT, editor.input.getText().toString());
    }

    @Override
    public void onDestroyView() {
        editor = null;
        super.onDestroyView();
    }

    private void save(Editor current) {
        if (!current.save.isEnabled()) return;
        String template = current.template();
        current.saving = true;
        current.refresh();
        WORKER.execute(() -> {
            boolean saved = PrismTitlePreferences.save(current.appContext, template);
            MAIN.post(() -> {
                if (editor != current) return;
                if (saved) current.saved = template;
                current.saving = false;
                current.refresh();
                current.feedback.setText(text(current.root.getContext(), saved ? "template_saved" : "template_save_failed"));
            });
        });
    }

    private static final class Editor {
        final Context appContext;
        final ScrollView root;
        final EditText input;
        final LinearLayout tokens;
        final TextView preview;
        final TextView save;
        final TextView feedback;
        String saved;
        boolean saving;

        Editor(Context context) {
            appContext = context.getApplicationContext();
            root = new ScrollView(context);
            root.setFillViewport(true);
            root.setBackgroundColor(PrismSettingsWidgets.backgroundColor(context));

            LinearLayout body = new LinearLayout(context);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setFocusableInTouchMode(true);
            body.setPadding(dp(context, 20), dp(context, 16), dp(context, 20), dp(context, 16));
            root.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            var heading = PrismSettingsWidgets.titleText(context);
            heading.setText(text(context, "template"));
            heading.setAccessibilityHeading(true);
            var help = PrismSettingsWidgets.summaryText(context);
            help.setText(text(context, "template_help"));
            input = PrismSettingsWidgets.textInput(context, PrismTitleTemplate.DEFAULT, InputType.TYPE_CLASS_TEXT);
            input.setSingleLine(true);
            input.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
            var placeholders = new HorizontalScrollView(context);
            tokens = new LinearLayout(context);
            tokens.addView(placeholder(context, "{username}"));
            tokens.addView(placeholder(context, "{display_name}"));
            placeholders.addView(tokens);
            preview = PrismSettingsWidgets.summaryText(context);
            save = PrismSettingsWidgets.sheetButton(context, text(context, "template_save"));
            save.setMinHeight(dp(context, 48));
            feedback = PrismSettingsWidgets.summaryText(context);
            feedback.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);

            add(body, heading, 0);
            add(body, help, 6);
            add(body, input, 16);
            add(body, placeholders, 0);
            add(body, preview, 8);
            add(body, save, 12);
            add(body, feedback, 12);
            body.requestFocus();
            input.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence value, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable value) {
                    feedback.setText("");
                    refresh();
                }
            });
            refresh();
        }

        private TextView placeholder(Context context, String token) {
            var button = PrismSettingsWidgets.dialogButton(context, token);
            button.setAllCaps(false);
            button.setMinHeight(dp(context, 48));
            button.setOnClickListener(view -> {
                input.requestFocus();
                int start = input.getSelectionStart();
                int end = input.getSelectionEnd();
                input.getText().replace(Math.min(start, end), Math.max(start, end), token);
            });
            return button;
        }

        String template() {
            String value = input.getText().toString().trim();
            return value.isEmpty() ? PrismTitleTemplate.DEFAULT : value;
        }

        void refresh() {
            Context context = root.getContext();
            String template = template();
            boolean valid = PrismTitleTemplate.isValid(template);
            input.setEnabled(saved != null && !saving);
            for (int i = 0; i < tokens.getChildCount(); i++) {
                tokens.getChildAt(i).setEnabled(input.isEnabled());
            }
            save.setEnabled(saved != null && !saving && valid && !template.equals(saved));
            preview.setText(valid
                    ? text(context, "template_preview", PrismTitleTemplate.render(template, "example", "Example Name"))
                    : text(context, "template_invalid"));
        }
    }
}
