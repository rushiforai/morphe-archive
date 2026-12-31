package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.audiofx.LoudnessEnhancer;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Utils;

/**
 * How loud Maps speaks (in the patch "BYD navigation volume", its switch "byd_navigation_volume"): a Settings row that
 * makes the spoken directions and alert sounds quieter than the car's lowest volume step does.
 * <p>
 * Maps plays each prompt at the player's full volume and lifts it by 10 dB, so it stays louder than music at every step
 * of the car's volume. The row sets the player's own volume, which Android applies before that lift: 100% is Maps' own
 * level, the default, and each 10% less is 3 dB quieter, 27 dB at 10%. A change counts from the next prompt. Music and the
 * car's volumes stay as they are.
 */
@SuppressWarnings("unused")
public final class VoiceVolume {
    private static final String TAG = "MorpheBydAudio";
    private static final String PREFERENCES = "morphe_voice_volume", KEY_PERCENT = "percent";
    static final int FULL = 100, LOWEST = 10, STEP = 10;
    private static final float DB_PER_STEP = 3;
    /** Maps' lift for a prompt, in hundredths of a dB (its normal voice level). */
    private static final int MAPS_LIFT = 1000;

    // For the report: the prompts played in this process, and the volume of the last one.
    private static volatile int prompts;
    private static volatile float lastVolume = -1;

    private VoiceVolume() {
    }

    /** Injection point: replaces the MediaPlayer.setVolume with which Maps starts a prompt or an alert sound. */
    public static void setVolume(MediaPlayer player, float left, float right) {
        float factor = 1;
        try {
            if (SafeMode.on(SafeMode.BYD_NAVIGATION_VOLUME)) factor = factor(percent(Utils.getContext()));
            prompts++;
            if (lastVolume != left * factor) ReportLog.i(TAG, "prompts at player volume " + left * factor);
            lastVolume = left * factor;
        } catch (Throwable error) {
            ReportLog.w(TAG, "voice volume not read, prompt at Maps' own", error);
        }
        // Outside the try block, so Maps still sees its own call's exceptions.
        player.setVolume(left * factor, right * factor);
    }

    /** The player's volume for [percent]: 1 at 100, 3 dB less for each step below. Plain Java. */
    static float factor(int percent) {
        if (percent >= FULL) return 1;
        return (float) Math.pow(10, -DB_PER_STEP * (FULL - percent) / STEP / 20);
    }

    static int percent(Context context) {
        int stored = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getInt(KEY_PERCENT, FULL);
        return Math.max(LOWEST, Math.min(FULL, stored));
    }

    // ---- Settings row ----

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("Voice volume", "ความดังเสียงนำทาง", "Volumen de la voz");
    }

    /** Injection point: the row subtitle, the level now. */
    public static String getSettingsSummary(Context context) {
        AppLanguage.Language language = UiDensityPatch.language(context);
        if (!SafeMode.on(context, SafeMode.BYD_NAVIGATION_VOLUME)) {
            return language.choose("100% for now (back on in ", "100% ชั่วคราว (เปิดคืนใน ", "100% por ahora (se reactiva en ")
                    + ReportPatch.reportPlace(context, language) + ")";
        }
        return label(percent(context), language);
    }

    private static String label(int percent, AppLanguage.Language language) {
        if (percent == FULL) return language.choose("100% (Maps' own level)", "100% (ปกติของ Maps)", "100% (nivel propio de Maps)");
        return percent + "%";
    }

    /** Injection point: the row's click action. */
    public static Runnable getSettingsAction(Context context, View container) {
        String[] subtitle = {getSettingsSummary(context)};
        return () -> {
            Activity activity = UiDensityPatch.findActivity(context);
            if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
            if (activity == null || activity.isFinishing()) {
                ReportLog.w(TAG, "no activity for the voice volume's settings: " + context);
                return;
            }
            new Chooser(activity, container, subtitle).dialog.show();
        };
    }

    /** The dialog: - and + around the level. Each tap is stored and played at once. */
    private static final class Chooser {
        final M3.Dialog dialog;
        private final Activity host;
        private final AppLanguage.Language language;
        private final boolean on;
        private final TextView value;
        private final Button quieter, louder;
        private int percent;

        Chooser(Activity host, View container, String[] subtitle) {
            this.host = host;
            language = UiDensityPatch.language(host);
            on = SafeMode.on(host, SafeMode.BYD_NAVIGATION_VOLUME);
            M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
            Context themed = builder.getContext();
            M3.Colors colors = builder.colors();

            value = M3.text(themed, 28, colors.onSurface, true);
            value.setGravity(Gravity.CENTER);
            value.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            quieter = stepButton(themed, colors, false);
            louder = stepButton(themed, colors, true);
            LinearLayout row = new LinearLayout(themed);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(quieter);
            row.addView(value, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            row.addView(louder);

            TextView help = M3.text(themed, 14, colors.onSurfaceVariant, false);
            help.setLineSpacing(0, 1.2f);
            help.setPadding(0, M3.px(themed, 16), 0, M3.px(themed, 8));
            String place = ReportPatch.reportPlace(host, language);
            help.setText(on ? language.choose("Makes Maps' spoken directions and alerts quieter than the volume set in the car. Music stays as it is."
                            + " Each tap plays a sample.",
                    "ลดเสียงบอกทางและเสียงเตือนของ Maps ให้เบากว่าระดับเสียงที่ตั้งในรถ เสียงเพลงไม่เปลี่ยน ทุกครั้งที่กดจะมีเสียงตัวอย่าง",
                    "Baja las indicaciones de voz y los avisos de Maps respecto al volumen del coche. La música no cambia."
                            + " Cada toque reproduce una muestra.")
                    : language.choose("Off now. This level is used once it is switched on again in " + place + ".",
                    "ตอนนี้ปิดอยู่ จะใช้ค่านี้เมื่อเปิดอีกครั้งใน " + place,
                    "Ahora está desactivado. Este nivel se usará cuando lo reactives en " + place + "."));

            LinearLayout content = new LinearLayout(themed);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(M3.px(themed, 24), 0, M3.px(themed, 24), 0);
            content.addView(row);
            content.addView(help);
            ScrollView scroll = new ScrollView(themed);
            scroll.addView(content);
            dialog = builder.setView(scroll)
                    .setPositiveButton(language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null)
                    .setOnDismissListener(closed -> {
                        Sample.stop();
                        // Maps keeps its Settings screen, so the row's subtitle is changed in place.
                        String now = getSettingsSummary(host);
                        View name = PositionArrow.findText(container != null ? container : host.getWindow().getDecorView(), getSettingsTitle(host));
                        TextView below = ZoomButtons.subtitleBeside(name, subtitle[0]);
                        if (below != null) {
                            below.setText(now);
                            subtitle[0] = now;
                        }
                        ReportBuilder.saveSnapshot(host.getApplicationContext(), true);
                    })
                    .create();
            percent = percent(host);
            update();
        }

        private Button stepButton(Context themed, M3.Colors colors, boolean up) {
            Button button = M3.button(themed, colors, up ? "+" : "−", M3.OUTLINED);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
            button.setMinWidth(M3.px(themed, 88));
            button.setMinHeight(M3.px(themed, 56));
            button.setContentDescription(up ? language.choose("Louder", "ดังขึ้น", "Más alto") : language.choose("Quieter", "เบาลง", "Más bajo"));
            button.setOnClickListener(view -> choose(percent + (up ? STEP : -STEP)));
            return button;
        }

        private void choose(int now) {
            percent = Math.max(LOWEST, Math.min(FULL, now));
            host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putInt(KEY_PERCENT, percent).apply();
            ReportLog.i(TAG, "voice volume set to " + percent + "%");
            update();
            if (on) Sample.play(host.getApplicationContext(), factor(percent));
        }

        private void update() {
            value.setText(percent + "%");
            quieter.setEnabled(percent > LOWEST);
            louder.setEnabled(percent < FULL);
        }
    }

    /**
     * Two short notes, about as loud as Maps' voice, played as Maps plays a prompt: the same stream, lift and pause of the
     * music, at the level chosen. On its own thread, so a slow audio server does not hold up the dialog.
     */
    private static final class Sample {
        private static final int RATE = 24_000;
        private static final double SECONDS = .6, LEVEL = .24;
        private static ExecutorService thread;
        // The sample's thread.
        private static MediaPlayer player;
        private static LoudnessEnhancer lift;
        private static AudioManager audio;
        private static AudioFocusRequest focus;

        static void play(Context context, float factor) {
            run(() -> {
                end();
                File file = new File(context.getCacheDir(), "morphe_voice_sample.wav");
                if (!file.isFile()) write(file);
                AudioAttributes voice = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();
                MediaPlayer now = new MediaPlayer();
                player = now;
                BydNavigationAudioPatch.setAudioStreamType(now, AudioManager.STREAM_MUSIC);
                now.setDataSource(file.getPath());
                BydNavigationAudioPatch.setAudioAttributes(now, voice);
                now.prepare();
                now.setVolume(factor, factor);
                try {
                    lift = new LoudnessEnhancer(now.getAudioSessionId());
                    lift.setEnabled(true);
                    lift.setTargetGain(MAPS_LIFT);
                } catch (RuntimeException error) {
                    // Maps goes without it too.
                    ReportLog.w(TAG, "no lift for the sample", error);
                }
                audio = context.getSystemService(AudioManager.class);
                focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK).setAudioAttributes(voice)
                        .setOnAudioFocusChangeListener(change -> { }).build();
                audio.requestAudioFocus(focus);
                now.setOnCompletionListener(done -> run(() -> {
                    if (player == now) end();
                }));
                now.start();
            });
        }

        static void stop() {
            if (thread != null) run(Sample::end);
        }

        private interface Work {
            void run() throws Exception;
        }

        // Main thread.
        private static synchronized void run(Work work) {
            if (thread == null) thread = Executors.newSingleThreadExecutor();
            thread.execute(() -> {
                try {
                    work.run();
                } catch (Throwable error) {
                    ReportLog.w(TAG, "voice volume's sample not played", error);
                    end();
                }
            });
        }

        private static void end() {
            try {
                if (lift != null) lift.release();
                if (player != null) player.release();
                if (focus != null) audio.abandonAudioFocusRequest(focus);
            } catch (RuntimeException error) {
                ReportLog.w(TAG, "voice volume's sample not ended", error);
            }
            lift = null;
            player = null;
            focus = null;
        }

        // A 16-bit mono WAV file, written once: G5, then C6 over its end, each fading out.
        private static void write(File file) throws IOException {
            int count = (int) (RATE * SECONDS);
            ByteBuffer wav = ByteBuffer.allocate(44 + 2 * count).order(ByteOrder.LITTLE_ENDIAN);
            wav.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + 2 * count).put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII))
                    .putInt(16).putShort((short) 1).putShort((short) 1).putInt(RATE).putInt(2 * RATE).putShort((short) 2).putShort((short) 16)
                    .put("data".getBytes(StandardCharsets.US_ASCII)).putInt(2 * count);
            for (int i = 0; i < count; i++) {
                double at = (double) i / RATE;
                wav.putShort((short) Math.round(Short.MAX_VALUE * LEVEL * (note(784, at, .3) + note(1047, at - .2, .4))));
            }
            File temporary = new File(file.getPath() + ".tmp");
            try (OutputStream out = new FileOutputStream(temporary)) {
                out.write(wav.array());
            }
            if (!temporary.renameTo(file)) throw new IOException("sample not saved");
        }

        // A sine of [hertz] from 0 to [length] seconds: 10 ms in, then level, then out over its last 60%.
        private static double note(double hertz, double at, double length) {
            if (at < 0 || at >= length) return 0;
            double level = Math.min(1, Math.min(at / .01, (length - at) / (.6 * length)));
            return level * Math.sin(2 * Math.PI * hertz * at);
        }
    }

    /** For the problem report (main process), with the volumes of the streams a prompt can use. */
    static JSONObject report(Context context) throws JSONException {
        AudioManager audio = context.getSystemService(AudioManager.class);
        return new JSONObject()
                .put("percent", percent(context))
                .put("prompts", prompts)
                .put("player_volume", lastVolume >= 0 ? Math.round(lastVolume * 1000) / 1000.0 : JSONObject.NULL)
                .put("navigation_stream", volume(audio, BydNavigationAudioPatch.STREAM_NAVI))
                .put("music_stream", volume(audio, AudioManager.STREAM_MUSIC));
    }

    private static Object volume(AudioManager audio, int stream) {
        try {
            return new JSONObject().put("now", audio.getStreamVolume(stream)).put("max", audio.getStreamMaxVolume(stream));
        } catch (JSONException | RuntimeException error) {
            // Android has no stream 14 of its own.
            return JSONObject.NULL;
        }
    }
}
