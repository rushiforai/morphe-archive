package app.waze.elevenlabs.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.text.InputType;
import android.view.ContextThemeWrapper;
import android.util.TypedValue;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ViewGroup;
import android.widget.RadioButton;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Stored configuration and the settings dialog opened from Waze's settings. */
final class ElevenLabsSettings {
    private static final String PREFS = "elevenlabs_voice";
    static final String DEFAULT_MODEL = "eleven_v4_turbo";
    private static final String SAMPLE = "In two hundred meters, turn left onto Main Street.";
    /** Volume range either way, in Mp3Gain steps: 8 × 1.5 dB = 12 dB. */
    private static final int VOLUME_STEPS = 8;

    private ElevenLabsSettings() {}

    /** Immutable snapshot, so one utterance never mixes old and new settings. */
    static final class Config {
        final boolean enabled;
        final String apiKey, voiceId, voiceName, modelId;
        final float stability, similarity, speed;
        /** Volume change in steps of Mp3Gain.DB_PER_STEP; 0 plays ElevenLabs' audio as delivered. */
        final int volumeSteps;

        Config(boolean enabled, String apiKey, String voiceId, String voiceName, String modelId,
                float stability, float similarity, float speed, int volumeSteps) {
            this.enabled = enabled; this.apiKey = apiKey; this.voiceId = voiceId; this.voiceName = voiceName;
            this.modelId = modelId; this.stability = stability; this.similarity = similarity; this.speed = speed;
            this.volumeSteps = volumeSteps;
        }

        boolean usable() { return enabled && !apiKey.isEmpty() && !voiceId.isEmpty(); }
    }

    static Config load(Context context) {
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String model = p.getString("model_id", "");
        return new Config(p.getBoolean("enabled", false), p.getString("api_key", ""), p.getString("voice_id", ""),
                p.getString("voice_name", ""), model.isEmpty() ? DEFAULT_MODEL : model,
                p.getFloat("stability", 0.5f), p.getFloat("similarity", 0.75f), p.getFloat("speed", 1.0f),
                p.getInt("volume_steps", 0));
    }

    private static void save(Context context, Config c) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean("enabled", c.enabled).putString("api_key", c.apiKey)
                .putString("voice_id", c.voiceId).putString("voice_name", c.voiceName)
                .putString("model_id", c.modelId).putFloat("stability", c.stability)
                .putFloat("similarity", c.similarity).putFloat("speed", c.speed)
                .putInt("volume_steps", c.volumeSteps).apply();
    }

    /** Favorite voices, in the order they were added. */
    static List<ElevenLabsClient.Choice> favorites(Context context) {
        List<ElevenLabsClient.Choice> out = new ArrayList<>();
        try {
            JSONArray saved = new JSONArray(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getString("favorites", "[]"));
            for (int i = 0; i < saved.length(); i++) {
                JSONObject f = saved.getJSONObject(i);
                out.add(new ElevenLabsClient.Choice(f.getString("id"), f.optString("name", f.getString("id"))));
            }
        } catch (JSONException ignored) { }
        return out;
    }

    private static void saveFavorites(Context context, List<ElevenLabsClient.Choice> favorites) {
        JSONArray saved = new JSONArray();
        try {
            for (ElevenLabsClient.Choice f : favorites) saved.put(new JSONObject().put("id", f.id).put("name", f.name));
        } catch (JSONException impossible) { throw new IllegalStateException(impossible); }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("favorites", saved.toString()).apply();
    }

    static String summary(Context context) {
        Config c = load(context);
        if (!c.enabled) return "Off";
        if (c.apiKey.isEmpty() || c.voiceId.isEmpty()) return "On, needs an API key and voice";
        return "On · " + (c.voiceName.isEmpty() ? c.voiceId : c.voiceName);
    }

    /** Opens the settings dialog. [note] explains what the host app needs for ElevenLabs to speak. */
    static AlertDialog show(Activity activity, String note, Runnable onSaved) {
        // Our own settings activity is translucent and unthemed; give its dialog the system look.
        Context ui = activity instanceof ElevenLabsActivity
                ? new ContextThemeWrapper(activity, android.R.style.Theme_DeviceDefault_DayNight) : activity;
        Config current = load(activity);
        int pad = dp(activity, 20);
        LinearLayout form = new LinearLayout(ui);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(pad, dp(activity, 8), pad, 0);

        CheckBox enabled = new CheckBox(ui);
        enabled.setText("Use ElevenLabs for navigation voice");
        enabled.setChecked(current.enabled);
        form.addView(enabled);
        form.addView(note(ui, note));

        EditText apiKey = field(ui, form, "API key", current.apiKey,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        EditText voiceId = field(ui, form, "Voice ID", current.voiceId, InputType.TYPE_CLASS_TEXT);
        final String[] voiceName = {current.voiceName};
        // The stored name belongs to the ID it was picked with; a hand-typed ID has no name.
        final String[] namedId = {current.voiceId};
        Button pickVoice = button(ui, form, "Choose from my voices");

        // Favorites: tap one to switch to it. The list itself is saved right away; the voice on Save.
        form.addView(label(ui, "Favorite voices"));
        LinearLayout favoriteList = new LinearLayout(ui);
        favoriteList.setOrientation(LinearLayout.VERTICAL);
        form.addView(favoriteList);
        Button addFavorite = button(ui, form, "Add this voice to favorites");
        List<ElevenLabsClient.Choice> favorites = favorites(activity);
        Runnable[] renderFavorites = new Runnable[1];
        renderFavorites[0] = () -> {
            favoriteList.removeAllViews();
            String id = voiceId.getText().toString().trim();
            boolean listed = false;
            for (ElevenLabsClient.Choice favorite : favorites) {
                listed |= favorite.id.equals(id);
                LinearLayout row = new LinearLayout(ui);
                row.setOrientation(LinearLayout.HORIZONTAL);
                RadioButton pick = new RadioButton(ui);
                pick.setText(favorite.name);
                pick.setChecked(favorite.id.equals(id));
                pick.setOnClickListener(v -> {
                    namedId[0] = favorite.id;
                    voiceName[0] = favorite.name;
                    voiceId.setText(favorite.id);
                });
                row.addView(pick, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                Button remove = new Button(ui, null, android.R.attr.borderlessButtonStyle);
                remove.setText("Remove");
                remove.setAllCaps(false);
                remove.setOnClickListener(v -> {
                    favorites.remove(favorite);
                    saveFavorites(activity, favorites);
                    renderFavorites[0].run();
                });
                row.addView(remove);
                favoriteList.addView(row);
            }
            if (favorites.isEmpty()) favoriteList.addView(note(ui, "None yet. Choose a voice, then add it here."));
            addFavorite.setEnabled(!id.isEmpty() && !listed);
        };
        addFavorite.setOnClickListener(v -> {
            String id = voiceId.getText().toString().trim();
            String name = id.equals(namedId[0]) && !voiceName[0].isEmpty() ? voiceName[0] : id;
            favorites.add(new ElevenLabsClient.Choice(id, name));
            saveFavorites(activity, favorites);
            renderFavorites[0].run();
        });
        voiceId.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) { renderFavorites[0].run(); }
        });
        renderFavorites[0].run();

        EditText modelId = field(ui, form, "Model ID", current.modelId, InputType.TYPE_CLASS_TEXT);
        Button pickModel = button(ui, form, "Choose model");

        SeekBar stability = slider(ui, form, "Stability", 0, 100, Math.round(current.stability * 100), v -> v + "%");
        SeekBar similarity = slider(ui, form, "Similarity", 0, 100, Math.round(current.similarity * 100), v -> v + "%");
        SeekBar speed = slider(ui, form, "Speed", 70, 120, Math.round(current.speed * 100),
                v -> String.format(Locale.ROOT, "%.2f×", v / 100f));
        SeekBar volume = slider(ui, form, "Volume", -VOLUME_STEPS, VOLUME_STEPS, current.volumeSteps,
                v -> v == 0 ? "as delivered" : String.format(Locale.ROOT, "%+.1f dB", v * Mp3Gain.DB_PER_STEP));
        form.addView(note(ui, "Raising the volume can distort voices that are already loud."));

        TextView status = note(ui, "Last result: " + ElevenLabsBridge.status());
        Button test = button(ui, form, "Test voice");
        Button clear = button(ui, form, "Clear audio cache (" + megabytes(ElevenLabsClient.cacheSize(activity.getCacheDir())) + ")");
        form.addView(status);

        FormConfig formConfig = () -> {
            String id = voiceId.getText().toString().trim();
            String model = modelId.getText().toString().trim();
            return new Config(enabled.isChecked(), apiKey.getText().toString().trim(), id,
                    id.equals(namedId[0]) ? voiceName[0] : "", model.isEmpty() ? DEFAULT_MODEL : model,
                    stability.getProgress() / 100f, similarity.getProgress() / 100f,
                    (speed.getProgress() + 70) / 100f, volume.getProgress() - VOLUME_STEPS);
        };

        pickVoice.setOnClickListener(v -> choose(activity, ui, status, "Choose a voice",
                () -> ElevenLabsClient.voices(apiKey.getText().toString().trim()), choice -> {
                    voiceId.setText(choice.id);
                    namedId[0] = choice.id;
                    voiceName[0] = choice.name;
                }));
        pickModel.setOnClickListener(v -> choose(activity, ui, status, "Choose a model",
                () -> ElevenLabsClient.models(apiKey.getText().toString().trim()), choice -> modelId.setText(choice.id)));
        test.setOnClickListener(v -> {
            Config config = formConfig.get();
            if (config.apiKey.isEmpty() || config.voiceId.isEmpty()) {
                status.setText("Enter an API key and a voice ID first");
                return;
            }
            status.setText("Synthesizing…");
            ElevenLabsBridge.background(() -> {
                try {
                    File audio = ElevenLabsClient.speech(activity.getCacheDir(), config, SAMPLE);
                    activity.runOnUiThread(() -> {
                        status.setText("Playing sample");
                        playSample(audio, status);
                    });
                } catch (Exception error) {
                    activity.runOnUiThread(() -> status.setText(message(error)));
                }
            });
        });
        clear.setOnClickListener(v -> {
            ElevenLabsBridge.background(() -> {
                ElevenLabsClient.clearCache(activity.getCacheDir());
                activity.runOnUiThread(() -> clear.setText("Clear audio cache (0.0 MB)"));
            });
        });

        ScrollView scroll = new ScrollView(ui);
        scroll.addView(form);
        return new AlertDialog.Builder(ui)
                .setTitle("ElevenLabs voice")
                .setView(scroll)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    save(activity, formConfig.get());
                    ElevenLabsBridge.cancel();
                    if (onSaved != null) onSaved.run();
                })
                .show();
    }

    interface FormConfig { Config get(); }
    interface Loader { List<ElevenLabsClient.Choice> load() throws Exception; }
    interface Picked { void picked(ElevenLabsClient.Choice choice); }
    interface Label { String of(int value); }

    private static void choose(Activity activity, Context ui, TextView status, String title, Loader loader, Picked picked) {
        status.setText("Loading…");
        ElevenLabsBridge.background(() -> {
            try {
                List<ElevenLabsClient.Choice> choices = loader.load();
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (choices.isEmpty()) { status.setText("Nothing to choose from"); return; }
                    status.setText("Loaded " + choices.size());
                    String[] names = new String[choices.size()];
                    for (int i = 0; i < names.length; i++) names[i] = choices.get(i).name;
                    new AlertDialog.Builder(ui).setTitle(title)
                            .setItems(names, (d, which) -> picked.picked(choices.get(which)))
                            .setNegativeButton("Cancel", null).show();
                });
            } catch (Exception error) {
                activity.runOnUiThread(() -> status.setText(message(error)));
            }
        });
    }

    private static void playSample(File audio, TextView status) {
        MediaPlayer player = new MediaPlayer();
        try {
            player.setDataSource(audio.getAbsolutePath());
            player.setOnCompletionListener(MediaPlayer::release);
            player.prepare();
            player.start();
        } catch (Exception error) {
            player.release();
            status.setText("Cannot play sample: " + error.getMessage());
        }
    }

    static String message(Exception error) {
        if (error instanceof ElevenLabsClient.ApiException) return error.getMessage();
        if (error instanceof java.net.UnknownHostException) return "No internet connection";
        if (error instanceof java.net.SocketTimeoutException) return "ElevenLabs timed out";
        return error.getClass().getSimpleName() + (error.getMessage() == null ? "" : ": " + error.getMessage());
    }

    private static EditText field(Context ui, LinearLayout form, String label, String value, int type) {
        form.addView(label(ui, label));
        EditText edit = new EditText(ui);
        edit.setSingleLine(true);
        edit.setInputType(type);
        edit.setText(value);
        form.addView(edit);
        return edit;
    }

    private static Button button(Context ui, LinearLayout form, String text) {
        Button button = new Button(ui);
        button.setText(text);
        button.setAllCaps(false);
        form.addView(button);
        return button;
    }

    private static SeekBar slider(Context ui, LinearLayout form, String name, int min, int max, int value, Label label) {
        TextView title = label(ui, "");
        form.addView(title);
        SeekBar bar = new SeekBar(ui);
        bar.setMax(max - min);
        bar.setProgress(Math.max(0, Math.min(max - min, value - min)));
        title.setText(name + ": " + label.of(bar.getProgress() + min));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int progress, boolean user) { title.setText(name + ": " + label.of(progress + min)); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        form.addView(bar);
        return bar;
    }

    private static TextView label(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setPadding(0, dp(context, 12), 0, 0);
        return view;
    }

    private static TextView note(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        view.setAlpha(0.75f);
        view.setPadding(0, dp(context, 6), 0, dp(context, 6));
        return view;
    }

    private static String megabytes(long bytes) {
        return String.format(Locale.ROOT, "%.1f MB", bytes / 1048576.0);
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
