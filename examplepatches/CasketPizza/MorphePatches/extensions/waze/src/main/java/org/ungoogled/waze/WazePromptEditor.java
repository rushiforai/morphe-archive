package org.ungoogled.waze;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import static org.ungoogled.waze.WazeAnnouncementScreen.weightedHeight;
import static org.ungoogled.waze.WazeAnnouncementScreen.weightedWidth;

/** The detail page owns its drafts, imports and previews until Save or Back. */
public final class WazePromptEditor {
    static final int ORIGINAL = 0, PRESET = 1, TEXT = 2, AUDIO = 3;
    private static final String MODE = "mode:";
    private final WazeAnnouncementScreen ui;
    private final SharedPreferences prefs;
    private final WazePromptCatalog.Prompt prompt;
    private final List<EditText> phrases = new ArrayList<>();
    private final List<WazePromptAudio> clips, imported = new ArrayList<>();
    private final LinearLayout choices, panel, phraseRows;
    private TextView save;
    private int mode;
    private boolean importing;
    private MediaPlayer preview;
    private TextToSpeech speech;
    private boolean ready;
    private String pending;
    private volatile int generation;

    WazePromptEditor(WazeAnnouncementScreen ui, WazePromptCatalog.Prompt prompt) {
        this.ui = ui;
        this.prefs = ui.prefs;
        this.prompt = prompt;
        clips = WazePromptAudio.load(ui.context, prefs, prompt.id);
        mode = savedMode(prefs, prompt);
        choices = ui.row();
        panel = ui.column();
        phraseRows = ui.column();
        for (String phrase : WazePromptPhrases.load(prefs, prompt.id)) addPhrase(phrase);
        if (phrases.isEmpty()) addPhrase("");
    }

    static int savedMode(SharedPreferences prefs, WazePromptCatalog.Prompt prompt) {
        if (prefs.contains(MODE + prompt.id)) return prefs.getInt(MODE + prompt.id, PRESET);
        if (WazePromptAudio.configured(prefs, prompt.id)) return AUDIO;
        if (!WazeVoicePrompts.customPhrase(prefs, prompt).isEmpty()) return TEXT;
        if (prompt.effect && !WazeVoicePrompts.explicitPreset(prefs, prompt)) return ORIGINAL;
        return PRESET;
    }

    static String summary(SharedPreferences prefs, WazePromptCatalog.Prompt prompt) {
        switch (savedMode(prefs, prompt)) {
            case ORIGINAL: return "Waze original";
            case AUDIO:
                int count = 1;
                while (WazePromptAudio.configured(prefs, prompt.id + ":" + count)) count++;
                return count > 1 ? count + " audio files · Random" : "Audio · " + prefs.getString("audio-name:" + prompt.id, "");
            case TEXT:
                List<String> phrases = WazePromptPhrases.load(prefs, prompt.id);
                return phrases.size() > 1 ? phrases.size() + " phrases · Random" : "Custom · " + WazeVoicePrompts.customPhrase(prefs, prompt);
            default: return "Preset · " + prompt.systemText;
        }
    }

    LinearLayout content() {
        LinearLayout body = ui.column();
        body.addView(ui.header(prompt.group().title, () -> ui.closeEditor(false)));
        ScrollView scroll = new ScrollView(ui.context);
        LinearLayout card = ui.column();
        card.setPadding(ui.dp(16), ui.dp(8), ui.dp(16), ui.dp(24));
        card.addView(ui.text(prompt.label, 24, ui.ink, true));
        LinearLayout controls = ui.row();
        controls.addView(ui.action("▶  Waze original", this::playOriginal), weightedWidth());
        controls.addView(ui.action("■  Stop", this::stopPreview), weightedWidth());
        card.addView(controls);
        card.addView(ui.section("Play during navigation"));
        choices.setBackground(ui.round(ui.surface, 14));
        card.addView(choices);
        card.addView(panel);
        scroll.addView(card);
        body.addView(scroll, weightedHeight());
        LinearLayout footer = ui.row();
        footer.setPadding(ui.dp(12), ui.dp(8), ui.dp(12), ui.dp(8));
        footer.setBackgroundColor(ui.surface);
        footer.addView(ui.action("Cancel", () -> ui.closeEditor(false)), weightedWidth());
        footer.addView(ui.action("▶  Preview", this::previewChoice), weightedWidth());
        save = ui.action("Save", this::save);
        save.setBackground(ui.round(ui.accent, 24));
        save.setTextColor(ui.background);
        footer.addView(save, weightedWidth());
        body.addView(footer);
        refresh();
        return body;
    }

    private void choice(int value, String title) {
        TextView button = ui.action(title, () -> {
            stopPreview();
            mode = value;
            refresh();
        });
        button.setSelected(mode == value);
        if (mode == value) button.setBackground(ui.round(ui.selection, 14));
        else button.setTextColor(ui.secondary);
        choices.addView(button, weightedWidth());
    }

    private void refresh() {
        choices.removeAllViews();
        if (prompt.effect) choice(ORIGINAL, "Original");
        choice(PRESET, "Preset");
        choice(TEXT, "Phrases");
        choice(AUDIO, "Audio");
        save.setEnabled(!importing);
        save.setAlpha(importing ? 0.5f : 1);
        panel.removeAllViews();
        if (mode == ORIGINAL) {
            panel.addView(ui.note("Play the original Waze sound."));
        } else if (mode == PRESET) {
            panel.addView(ui.section("Android text-to-speech"));
            panel.addView(ui.text(prompt.systemText, 18, ui.ink, false));
        } else {
            panel.addView(ui.note("Waze picks one at random each time. Tap ▶ beside an item to hear it."));
            if (mode == TEXT) {
                panel.addView(phraseRows);
                panel.addView(ui.action("+ Add phrase", () -> {
                    EditText field = addPhrase("");
                    field.post(() -> {
                        field.requestFocus();
                        ui.context.getSystemService(InputMethodManager.class).showSoftInput(field, 0);
                    });
                }));
            } else {
                for (WazePromptAudio clip : clips) {
                    TextView label = ui.text(clip.name, 16, ui.ink, false);
                    panel.addView(item(label, clip.name, () -> playClip(clip), () -> {
                        stopPreview();
                        clips.remove(clip);
                        if (imported.remove(clip)) clip.file.delete();
                        if (clips.isEmpty()) mode = prompt.effect ? ORIGINAL : PRESET;
                        refresh();
                    }));
                }
                if (importing) panel.addView(ui.note("Importing audio…"));
                else panel.addView(ui.action("+ Add MP3 or WAV files", this::pickAudio));
            }
        }
    }

    private LinearLayout item(View value, String name, Runnable play, Runnable remove) {
        LinearLayout row = ui.row();
        row.setBackground(ui.round(ui.surface, 12));
        row.setPaddingRelative(ui.dp(12), ui.dp(4), 0, ui.dp(4));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = ui.dp(8);
        row.setLayoutParams(params);
        row.addView(value, weightedWidth());
        TextView listen = ui.action("▶", play);
        listen.setContentDescription("Preview " + name);
        row.addView(listen);
        TextView delete = ui.action("×", remove);
        delete.setTextSize(24);
        delete.setTextColor(ui.secondary);
        delete.setContentDescription("Remove " + name);
        row.addView(delete);
        return row;
    }

    private EditText addPhrase(String phrase) {
        EditText field = new EditText(ui.context);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(TextToSpeech.getMaxSpeechInputLength())});
        field.setText(phrase);
        field.setTextColor(ui.ink);
        field.setTextSize(16);
        field.setMaxLines(5);
        field.setBackgroundTintList(controlTint(ui.context));
        phrases.add(field);
        phraseRows.addView(item(field, "phrase", () -> {
            String text = field.getText().toString().trim();
            if (text.isEmpty()) field.setError("Enter wording to preview");
            else playSpeech(text);
        }, () -> {
            stopPreview();
            int index = phrases.indexOf(field);
            phrases.remove(index);
            phraseRows.removeViewAt(index);
            if (phrases.isEmpty()) {
                mode = prompt.effect ? ORIGINAL : PRESET;
                addPhrase("");
                refresh();
            } else labelPhrases();
        }));
        labelPhrases();
        return field;
    }

    private void labelPhrases() {
        for (int i = 0; i < phrases.size(); i++) {
            String name = "Phrase " + (i + 1);
            phrases.get(i).setHint(name);
            LinearLayout row = (LinearLayout) phraseRows.getChildAt(i);
            row.getChildAt(1).setContentDescription("Preview " + name);
            row.getChildAt(2).setContentDescription("Remove " + name);
        }
    }

    private List<String> wording() {
        List<String> result = new ArrayList<>();
        for (EditText field : phrases) {
            String text = field.getText().toString().trim();
            if (!text.isEmpty()) result.add(text);
        }
        return result;
    }

    private void pickAudio() {
        stopPreview();
        FilePicker picker = new FilePicker();
        picker.onResult = this::importAudio;
        try {
            ui.activity.getFragmentManager().beginTransaction().add(picker, "waze-prompt-audio-picker").commitNow();
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("audio/*").putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                    .putExtra(Intent.EXTRA_MIME_TYPES,
                            new String[]{"audio/mpeg", "audio/mp3", "audio/wav", "audio/x-wav", "audio/wave"})
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            picker.startActivityForResult(intent, 1);
        } catch (RuntimeException error) {
            picker.remove();
            tell("Could not open the Android audio picker");
        }
    }

    private void importAudio(List<Uri> uris) {
        if (!ui.editing(this) || uris.isEmpty()) return;
        importing = true;
        refresh();
        Context app = ui.activity.getApplicationContext();
        CompletableFuture.supplyAsync(() -> {
            List<WazePromptAudio> loaded = new ArrayList<>();
            for (Uri uri : uris) {
                try {
                    loaded.add(WazePromptAudio.importFile(app, uri));
                } catch (IOException | RuntimeException ignored) {}
            }
            return loaded;
        }).thenAccept(loaded -> ui.activity.runOnUiThread(() -> {
            importing = false;
            if (!ui.editing(this)) {
                for (WazePromptAudio clip : loaded) clip.file.delete();
                return;
            }
            imported.addAll(loaded);
            clips.addAll(loaded);
            if (loaded.size() != uris.size()) tell("Some files could not be imported. Choose playable MP3 or WAV files.");
            refresh();
        }));
    }

    private void save() {
        List<String> words = wording();
        if (mode == TEXT && words.isEmpty()) {
            phrases.get(0).setError("Enter a phrase or choose Preset");
            return;
        }
        if (mode == AUDIO && clips.isEmpty()) {
            tell("Choose an audio file first");
            return;
        }
        SharedPreferences.Editor edit = prefs.edit().putInt(MODE + prompt.id, mode);
        WazeVoicePrompts.setSystemTts(edit, prompt, mode == PRESET);
        // Switching modes shouldn't erase the other choices.
        WazePromptPhrases.save(prefs, edit, prompt.id, words);
        WazePromptAudio.save(prefs, edit, prompt.id, clips);
        edit.apply();
        imported.clear();
        ui.closeEditor(true);
    }

    private void previewChoice() {
        if (mode == ORIGINAL) playOriginal();
        else if (mode == AUDIO) {
            if (clips.isEmpty()) tell("Choose an audio file first");
            else playClip(WazePromptAudio.pick(clips));
        } else {
            String text = mode == TEXT ? WazePromptPhrases.pick(wording()) : prompt.systemText;
            if (text.isEmpty()) phrases.get(0).setError("Enter wording to preview");
            else playSpeech(text);
        }
    }

    private void playOriginal() {
        stopPreview();
        int token = generation;
        WazeVoicePrompts.originalPromptPath(prompt, path -> {
            if (!ui.editing(this) || token != generation) return;
            try {
                preview = WazePromptAudio.defaultPlayer(ui.activity, path, prompt.bundledAsset);
                if (preview != null) startPreview();
                else WazeVoicePrompts.previewNativeSpeech(prompt.systemText, () -> token == generation, () -> {
                    if (token == generation && ui.editing(this)) tell("Waze voice preview is unavailable.");
                });
            } catch (IOException | RuntimeException error) {
                previewFailed();
            }
        });
    }

    private void playClip(WazePromptAudio clip) {
        stopPreview();
        try {
            preview = clip.newPlayer();
            startPreview();
        } catch (IOException | RuntimeException error) {
            previewFailed();
        }
    }

    private void startPreview() {
        MediaPlayer current = preview;
        WazePromptAudio.prepare(current, () -> {
            if (preview == current) stopPreview();
        }, () -> {
            if (preview == current) previewFailed();
        });
    }

    private void previewFailed() {
        stopPreview();
        tell("Could not play this audio");
    }

    private void playSpeech(String text) {
        stopPreview();
        pending = text;
        if (ready) speakPending();
        else if (speech == null) {
            Handler main = new Handler(Looper.getMainLooper());
            try {
                speech = new TextToSpeech(ui.activity.getApplicationContext(), status -> main.post(() -> {
                    if (!ui.editing(this)) return;
                    if (status != TextToSpeech.SUCCESS) {
                        speech.shutdown();
                        speech = null;
                        tell("Android text-to-speech is unavailable");
                        return;
                    }
                    speech.setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
                    ready = true;
                    speakPending();
                }));
            } catch (RuntimeException error) {
                previewFailed();
            }
        }
    }

    private void speakPending() {
        String text = pending;
        pending = null;
        if (text != null && speech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "waze-editor-preview")
                != TextToSpeech.SUCCESS) tell("Android text-to-speech is unavailable");
    }

    private void stopPreview() {
        generation++;
        pending = null;
        if (ready) speech.stop();
        if (preview != null) preview.release();
        preview = null;
    }

    void close() {
        stopPreview();
        if (speech != null) speech.shutdown();
        for (WazePromptAudio clip : imported) clip.file.delete();
    }

    private void tell(String message) {
        Toast.makeText(ui.activity, message, Toast.LENGTH_SHORT).show();
    }

    public static void tintActions(AlertDialog dialog) {
        for (int action : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL}) {
            Button button = dialog.getButton(action);
            if (button == null) continue;
            button.setTextColor(controlTint(button.getContext()));
            button.setBackgroundTintList(trackTint(button.getContext()));
        }
    }

    public static ColorStateList controlTint(Context context) {
        return neutralTint(context, 0xffe5e5e5, 0xff424242, 0xff9e9e9e, 0xff696969);
    }

    public static ColorStateList trackTint(Context context) {
        return neutralTint(context, 0xff666666, 0xffbdbdbd, 0xff484848, 0xffdddddd);
    }

    private static ColorStateList neutralTint(Context context, int nightActive, int dayActive, int nightIdle, int dayIdle) {
        boolean night = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        return new ColorStateList(
                new int[][]{{-android.R.attr.state_enabled}, {android.R.attr.state_checked}, {android.R.attr.state_focused}, {}},
                new int[]{night ? 0xff777777 : 0xffaaaaaa, night ? nightActive : dayActive,
                        night ? nightActive : dayActive, night ? nightIdle : dayIdle});
    }

    public static final class FilePicker extends Fragment {
        private Consumer<List<Uri>> onResult;

        @Override public void onActivityResult(int requestCode, int resultCode, Intent data) {
            super.onActivityResult(requestCode, resultCode, data);
            if (requestCode != 1) return;
            Consumer<List<Uri>> result = onResult;
            onResult = null;
            remove();
            if (result == null || resultCode != Activity.RESULT_OK || data == null) return;
            List<Uri> uris = new ArrayList<>();
            ClipData selection = data.getClipData();
            if (selection == null) {
                if (data.getData() != null) uris.add(data.getData());
            } else {
                for (int i = 0; i < selection.getItemCount(); i++) {
                    Uri uri = selection.getItemAt(i).getUri();
                    if (uri != null && !uris.contains(uri)) uris.add(uri);
                }
            }
            result.accept(uris);
        }

        private void remove() {
            if (isAdded()) getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
        }
    }
}
