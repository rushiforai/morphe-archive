/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.preference.Preference;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.telegram.misc.Assistant;
import app.hushtelegram.extension.telegram.misc.AssistantClient;
import app.hushtelegram.extension.telegram.misc.AssistantStore;

/**
 * The two rows under Ask assistant (#133): Assistant service, up to five saved services with their
 * addresses, models and keys, and Assistant prompts, the names the message menu lists and the words
 * behind them. There's no service until the person adds one, and no address is suggested.
 */
final class AssistantEditor {
    static final String SERVICE_KEY = "action_assistant_service";
    static final String PROMPTS_KEY = "action_assistant_prompts";
    /** Tags of the parts a dialog doesn't name itself, for the tests. */
    static final String FETCH = "hushtelegram_assistant_fetch";
    static final String MODELS = "hushtelegram_assistant_models";
    static final String MODEL_SEARCH = "hushtelegram_assistant_model_search";
    /** The voice model field's id. A field's tag is {@link EditorForm}'s, which marks a refused one with it. */
    static final int VOICE_MODEL = View.generateViewId();

    private AssistantEditor() {}

    /** What the service row says under its title. */
    static String serviceSummary() {
        AssistantStore.Service service = AssistantStore.service();
        return service == null ? L10n.t("None yet. Tap to add one with its address and your own key.")
                : L10n.f("Your AI service at %1$s, model %2$s.", service.host(), service.model);
    }

    /** What the prompts row says under its title: their names. */
    static String promptsSummary() {
        List<String> names = new ArrayList<>();
        for (AssistantStore.Prompt prompt : AssistantStore.prompts()) names.add(prompt.name);
        return String.join(", ", names);
    }

    /** Opens the saved services, or the editor for the first one. [own] hears of every dialog opened. */
    static void openServices(Activity activity, Preference row, Consumer<Dialog> own) {
        if (AssistantStore.service() == null) editService(activity, row, own, -1);
        else listServices(activity, row, own);
    }

    private static void listServices(Activity activity, Preference row, Consumer<Dialog> own) {
        List<AssistantStore.Service> services = AssistantStore.services();
        String[] labels = new String[services.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = L10n.f("%1$s (%2$s)", L10n.isolate(services.get(i).label()), services.get(i).model);
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(HushTelegramPreferenceFragment.themed(activity))
                .setTitle(L10n.t("Assistant service"))
                .setSingleChoiceItems(labels, AssistantStore.using(), null)
                .setPositiveButton(L10n.t("Edit"), null)
                .setNegativeButton(L10n.t("Close"), null);
        if (services.size() < AssistantStore.MAX_SERVICES) builder.setNeutralButton(L10n.t("Add a service"), null);
        AlertDialog dialog = builder.show();
        ScreenColors.dialog(dialog);
        own.accept(dialog);
        // A tap uses that service and leaves the list open, so Edit always means the one checked.
        dialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
            boolean started = HushTelegramPreferenceFragment.save(dialog, () -> AssistantStore.use(position), landed -> {
                dialog.getListView().setItemChecked(AssistantStore.using(), true);
                if (landed) row.setSummary(serviceSummary());
                else Utils.showToastLong(L10n.t("Couldn't save that. Try again."));
            });
            if (!started) dialog.getListView().setItemChecked(AssistantStore.using(), true);
        });
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(tapped -> {
            dialog.dismiss();
            editService(activity, row, own, AssistantStore.using());
        });
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(tapped -> {
            dialog.dismiss();
            editService(activity, row, own, -1);
        });
    }

    /** The editor for the service at [at], or for a new one with -1. */
    private static void editService(Activity activity, Preference row, Consumer<Dialog> own, int at) {
        AssistantStore.Service saved = at < 0 ? new AssistantStore.Service("", "", "", "") : AssistantStore.services().get(at);
        Context themed = HushTelegramPreferenceFragment.themed(activity);
        EditText name = field(themed, android.R.id.input, L10n.t("Name (optional)"), saved.name,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText address = field(themed, android.R.id.text1, L10n.t("Base URL"), saved.address,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        EditText key = field(themed, android.R.id.edit, L10n.t("API key"), saved.key,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        // A password field invites an autofill service to save it to the cloud; the key stays on this phone.
        key.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        key.setSaveEnabled(false);
        EditText model = field(themed, android.R.id.text2, L10n.t("Model"), saved.model,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        EditText voice = field(themed, VOICE_MODEL, L10n.t("Model for reading voice messages"), saved.voiceModel,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        EditText[] fields = {name, address, key, model, voice};
        for (EditText field : new EditText[]{name, address, key, model}) {
            field.setImeOptions(EditorInfo.IME_ACTION_NEXT | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        }
        // The keyboard is asked to learn nothing from it either.
        key.setImeOptions(key.getImeOptions() | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        voice.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        EditorForm form = new EditorForm(themed, L10n.t("Any service that takes /v1/chat/completions works, one on your own computer too. "
                + "Messages go there only when you pick a prompt, and voice messages only when you have it read them. The key stays on "
                + "this phone and never goes in a settings file. "
                + "Leave it empty if the service needs none."));
        form.add(name, name.getHint().toString());
        form.add(address, address.getHint().toString());
        form.add(key, key.getHint().toString());
        form.add(model, model.getHint().toString());
        TextView fetch = textButton(themed, FETCH, L10n.t("Fetch models"));
        form.add(fetch);
        form.add(voice, voice.getHint().toString());
        // Read as text through the service only toasts while this is empty.
        form.add(L10n.t("Needed to read voice messages with this service."));
        TextView answer = form.answer();

        AlertDialog.Builder builder = new AlertDialog.Builder(themed)
                .setTitle(at < 0 ? L10n.t("Add a service") : L10n.t("Assistant service"))
                .setView(form)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null);
        if (at >= 0) builder.setNeutralButton(L10n.t("Remove"), null);
        AlertDialog dialog = builder.show();
        ScreenColors.dialog(dialog);
        form.keepEdits(dialog);
        own.accept(dialog);
        // The keyboard makes room rather than covering Save and Cancel.
        if (dialog.getWindow() != null) dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        AssistantClient.Call[] fetching = {null};
        Dialog[] picker = {null};
        fetch.setOnClickListener(tapped -> {
            AssistantStore.Service typed = new AssistantStore.Service("", text(address), "", text(key));
            AssistantClient.Validation refused = AssistantClient.validateAddress(typed);
            if (refused != null) {
                form.refuse(fields[refused.field], refused.message);
                return;
            }
            if (fetching[0] != null) fetching[0].cancel();
            enable(fetch, false);
            say(answer, L10n.t("Loading..."));
            fetching[0] = Assistant.fetchModels(typed, names -> {
                enable(fetch, true);
                answer.setVisibility(View.GONE);
                picker[0] = pickModel(activity, names, text(model), model::setText);
            }, why -> {
                enable(fetch, true);
                say(answer, why);
            });
        });
        // The form leaving its window is the one thing every way of closing has in common.
        form.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {}

            @Override public void onViewDetachedFromWindow(View view) {
                if (fetching[0] != null) fetching[0].cancel();
                if (picker[0] != null) picker[0].dismiss();
            }
        });

        // Set after show, so a service that can't be saved keeps the dialog and what was typed.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(tapped -> {
            AssistantStore.Service typed = new AssistantStore.Service(text(name), text(address), text(model), text(key), text(voice));
            AssistantClient.Validation refused = AssistantClient.validate(typed);
            if (refused != null) {
                form.refuse(fields[refused.field], refused.message);
                return;
            }
            save(dialog, () -> AssistantStore.saveService(at, typed), L10n.t("Saved."), () -> row.setSummary(serviceSummary()));
        });
        doneSaves(dialog, voice);
        if (at >= 0) {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(tapped -> save(dialog,
                    () -> AssistantStore.removeService(at), L10n.t("Removed."), () -> row.setSummary(serviceSummary())));
        }
    }

    /** Lists the models the service named, with a search, and hands over the one picked. */
    private static AlertDialog pickModel(Activity activity, List<String> names, String current, Consumer<String> pick) {
        Context context = HushTelegramPreferenceFragment.themed(activity);
        List<String> shown = new ArrayList<>(names);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_list_item_single_choice, shown);
        EditText search = field(context, android.R.id.edit, L10n.t("Search"), "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setTag(MODEL_SEARCH);
        ListView list = new ListView(context);
        list.setTag(MODELS);
        list.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        list.setAdapter(new DialogChoices(adapter, ScreenColors.DEFAULT));
        list.setDivider(null);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int side = dp(context, 20);
        wide.setMarginStart(side);
        wide.setMarginEnd(side);
        content.addView(search, wide);
        content.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(L10n.t("Model"))
                .setView(content)
                .setNegativeButton(L10n.t("Cancel"), null)
                .show();
        ScreenColors.dialog(dialog);
        if (dialog.getWindow() != null) dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        Runnable check = () -> {
            list.clearChoices();
            int at = shown.indexOf(current);
            if (at >= 0) list.setItemChecked(at, true);
        };
        check.run();
        list.setSelection(Math.max(0, shown.indexOf(current)));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable text) {
                String typed = text.toString().trim().toLowerCase(Locale.ROOT);
                shown.clear();
                for (String name : names) if (name.toLowerCase(Locale.ROOT).contains(typed)) shown.add(name);
                adapter.notifyDataSetChanged();
                check.run();
            }
        });
        list.setOnItemClickListener((parent, view, position, id) -> {
            pick.accept(shown.get(position));
            dialog.dismiss();
        });
        return dialog;
    }

    /** Opens the list of prompts. A tap edits one. */
    static void openPrompts(Activity activity, Preference row, Consumer<Dialog> own) {
        List<AssistantStore.Prompt> prompts = AssistantStore.prompts();
        String[] names = new String[prompts.size()];
        for (int i = 0; i < names.length; i++) names[i] = prompts.get(i).name;
        AlertDialog.Builder builder = new AlertDialog.Builder(HushTelegramPreferenceFragment.themed(activity))
                .setTitle(L10n.t("Assistant prompts"))
                .setItems(names, (shown, which) -> editPrompt(activity, row, own, which))
                .setNegativeButton(L10n.t("Close"), null);
        if (names.length < AssistantStore.MAX_PROMPTS) {
            builder.setPositiveButton(L10n.t("Add a prompt"), (shown, which) -> editPrompt(activity, row, own, -1));
        }
        AlertDialog dialog = builder.show();
        ScreenColors.dialog(dialog);
        own.accept(dialog);
    }

    /** The editor for the prompt at [at], or for a new one with -1. */
    private static void editPrompt(Activity activity, Preference row, Consumer<Dialog> own, int at) {
        AssistantStore.Prompt saved = at < 0 ? new AssistantStore.Prompt("", "") : AssistantStore.prompts().get(at);
        Context themed = HushTelegramPreferenceFragment.themed(activity);
        EditText name = field(themed, android.R.id.text1, L10n.t("Name"), saved.name,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        name.setImeOptions(EditorInfo.IME_ACTION_NEXT | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        EditText words = field(themed, android.R.id.edit, L10n.t("Prompt"), saved.text,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        words.setSingleLine(false);
        words.setMinLines(3);
        words.setMaxLines(8);
        words.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        EditorForm form = new EditorForm(themed, L10n.t("The name shows in the message menu. The prompt goes to your service with the messages you picked."));
        form.add(name, name.getHint().toString());
        form.add(words, words.getHint().toString());
        AlertDialog.Builder builder = new AlertDialog.Builder(themed)
                .setTitle(at < 0 ? L10n.t("Add a prompt") : L10n.t("Assistant prompts"))
                .setView(form)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null);
        if (at >= 0) builder.setNeutralButton(L10n.t("Remove"), null);
        AlertDialog dialog = builder.show();
        ScreenColors.dialog(dialog);
        form.keepEdits(dialog);
        own.accept(dialog);
        if (dialog.getWindow() != null) dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(tapped -> {
            AssistantStore.Prompt typed = new AssistantStore.Prompt(text(name), text(words));
            if (typed.name.isEmpty()) form.refuse(name, L10n.t("Type a name."));
            else if (typed.name.length() > AssistantStore.MAX_NAME) form.refuse(name, tooLong(AssistantStore.MAX_NAME));
            else if (typed.text.isEmpty()) form.refuse(words, L10n.t("Type a prompt."));
            else if (typed.text.length() > AssistantStore.MAX_PROMPT) form.refuse(words, tooLong(AssistantStore.MAX_PROMPT));
            else save(dialog, () -> AssistantStore.savePrompt(at, typed), L10n.t("Saved."), () -> row.setSummary(promptsSummary()));
        });
        if (at >= 0) {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(tapped -> save(dialog,
                    () -> AssistantStore.removePrompt(at), L10n.t("Removed."), () -> row.setSummary(promptsSummary())));
        }
    }

    private static String tooLong(int most) {
        return L10n.f("This field is too long. Use %1$d characters or fewer.", most);
    }

    /** Writes off the main thread, then closes the dialog and says so once it has landed. */
    private static void save(AlertDialog dialog, java.util.function.BooleanSupplier write, String said, Runnable then) {
        HushTelegramPreferenceFragment.save(dialog, write, landed -> {
            if (!landed) {
                Utils.showToastLong(L10n.t("Couldn't save that. Try again."));
                return;
            }
            then.run();
            Utils.showToastShort(said);
            dialog.dismiss();
        });
    }

    /** The keyboard's Done is the Save button, and a Save that's waiting takes no second tap. */
    private static void doneSaves(AlertDialog dialog, EditText last) {
        last.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (save.isEnabled()) save.performClick();
            return true;
        });
    }

    private static void say(TextView line, String what) {
        line.setText(what);
        line.setVisibility(View.VISIBLE);
    }

    private static void enable(View button, boolean on) {
        button.setEnabled(on);
        button.setAlpha(on ? 1f : 0.5f);
    }

    private static String text(EditText field) {
        return field.getText().toString();
    }

    static TextView textButton(Context context, String tag, String label) {
        TextView button = new TextView(context);
        button.setTag(tag);
        button.setText(label);
        button.setTextColor(ScreenColors.DEFAULT.accent);
        button.setTextSize(16);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        button.setMinHeight(dp(context, 48));
        button.setBackground(new RippleDrawable(ScreenColors.interactionRipple(ScreenColors.DEFAULT.accent), null, new ColorDrawable(0xFFFFFFFF)));
        button.setFocusable(true);
        button.setClickable(true);
        button.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        return button;
    }

    private static EditText field(Context context, int id, String hint, String text, int type) {
        EditText field = new EditText(context);
        field.setId(id);
        field.setSingleLine(true);
        // A password type turns a field monospace, so the key's hint read unlike the labels and
        // fields around it. The dots don't need it.
        Typeface face = field.getTypeface();
        field.setInputType(type);
        field.setTypeface(face);
        field.setHint(hint);
        field.setText(text);
        return field;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
