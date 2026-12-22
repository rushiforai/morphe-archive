package oto.audiotools;

import android.app.Dialog;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.net.Uri;
import android.graphics.Color;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.format.Formatter;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import oto.settings.OtoDialogs;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class AbxPage extends ToolPage {
    private static final int EXPORT = 2, SAMPLE_MS = 12_000;
    private static final int[] BITRATES = {96, 128, 160, 192, 256, 320};
    private static final int[] TRIALS = {10, 16, 20};
    private static final AudioAttributes ATTRIBUTES = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable sampleEnd = this::stopPreview;
    private final AudioFocusRequest focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(ATTRIBUTES).setOnAudioFocusChangeListener(change -> {
                if (change < 0) stopPreview();
            }, main).build();
    private AudioManager audio;
    private Uri selected;
    private String name;
    private File source;
    private File candidate;
    private MediaPlayer preview;
    private AbxTrials test;
    private AbxTrials.Answer answerReview;
    private TextView playbackLabel;
    private Button answerA, answerB;
    private String songDetail;
    private boolean heardX, ownsFocus, busy;
    private boolean exporting;
    private int bitrate = 128, trials = 16, startMs, durationMs;
    private String status;

    @Override String title() {
        return "Test ABX e compressione";
    }

    @Override void render() {
        if (audio == null) audio = getSystemService(AudioManager.class);
        page.removeAllViews();
        playbackLabel = null;
        answerA = null;
        answerB = null;
        if (busy) {
            row(section(page, "Preparazione"), status, null, null);
            return;
        }
        if (answerReview != null || test != null && !test.complete()) {
            renderTrial();
            return;
        }
        if (test != null) {
            LinearLayout result = section(page, "Risultato");
            row(result, test.score() + " risposte corrette su " + test.total,
                    String.format(Locale.getDefault(), "Probabilità di un risultato almeno così alto per caso %.2f%%",
                            100 * test.probability()), null);
        }
        LinearLayout input = section(page, "Brano e qualità");
        row(input, selected == null ? "Seleziona un brano" : name,
                selected == null ? "Apri la libreria di Oto" : songDetail, view -> pickSong());
        if (selected == null) return;
        row(input, "Qualità AAC", bitrate + " kbps · M4A", view -> choose(true));
        if (status != null) row(input, status, null, null);
        if (candidate == null) {
            row(input, "Prepara il confronto", "Crea una copia temporanea alla qualità scelta.", view -> prepare());
            return;
        }
        LinearLayout abx = section(page, "Confronto alla cieca");
        row(abx, "Numero di prove", Integer.toString(trials), view -> choose(false));
        row(abx, test == null ? "Inizia il test ABX" : "Ripeti il test ABX",
                "Ascolta A, B e X, poi indica a quale campione corrisponde X.", view -> {
                    test = new AbxTrials(trials, new Random());
                    heardX = false;
                    render();
                });
        LinearLayout compression = section(page, "Copia compressa");
        long savings = source.length() - candidate.length();
        String sizes = Formatter.formatFileSize(this, source.length()) + " → "
                + Formatter.formatFileSize(this, candidate.length());
        row(compression, savings > 0 ? "Spazio risparmiato " + Formatter.formatFileSize(this, savings) : "Nessun risparmio di spazio",
                sizes, null);
        if (savings > 0) {
            row(compression, "Esporta copia compressa", null, view -> {
                stopPreview();
                String base = name.replaceFirst("\\.[^.]+$", "");
                createFile(EXPORT, "audio/mp4", base + " (" + bitrate + " kbps).m4a");
            });
        }
    }

    private void renderTrial() {
        int number = answerReview == null ? test.number() : answerReview.number;
        LinearLayout trial = section(page, "Prova " + number + " di " + test.total);
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(test.total);
        progress.setProgress(answerReview == null ? number - 1 : number);
        progress.setContentDescription("Avanzamento del test");
        trial.addView(progress, new LinearLayout.LayoutParams(-1, dp(this, 8)));
        if (answerReview != null) {
            String actual = answerReview.actualB ? "B · Copia AAC" : "A · Originale";
            row(trial, answerReview.correct() ? "Risposta corretta" : "Risposta errata",
                    "X era " + actual + "\nHai scelto " + (answerReview.guessedB ? "B" : "A"), null);
            LinearLayout controls = controls(trial);
            button(controls, test.complete() ? "Vedi risultato" : "Prossima prova", view -> {
                answerReview = null;
                render();
            });
            return;
        }
        playbackLabel = row(trial, "Ascolta i campioni", "A originale · B copia AAC · X da riconoscere", null)
                .findViewById(0x7f0a03c5);
        LinearLayout samples = controls(trial);
        button(samples, "Ascolta A", view -> play(false, false));
        button(samples, "Ascolta B", view -> play(true, false));
        button(samples, "Ascolta X", view -> play(test.xIsB(), true));
        addPosition(trial);
        row(trial, "Ferma l’ascolto", null, view -> stopPreview());
        LinearLayout responses = section(page, "Quale campione è X?");
        LinearLayout answers = controls(responses);
        answerA = button(answers, "X è A", view -> answer(false));
        answerB = button(answers, "X è B", view -> answer(true));
        refreshAnswerButtons();
        row(responses, "Termina il test", null, view -> {
            stopPreview();
            test = null;
            render();
        });
    }

    private LinearLayout controls(LinearLayout group) {
        LinearLayout controls = new LinearLayout(this);
        int padding = dp(this, 12);
        controls.setPaddingRelative(padding, padding, padding, padding);
        group.addView(controls);
        return controls;
    }

    private Button button(LinearLayout group, String text, View.OnClickListener action) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(this, 48));
        button.setMinWidth(0);
        button.setPadding(dp(this, 4), 0, dp(this, 4), 0);
        GradientDrawable background = new GradientDrawable();
        background.setColor(color(this, 0x7f040179, Color.DKGRAY));
        background.setCornerRadius(dp(this, 14));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x337f7f7f), background, null));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
        params.setMarginStart(dp(this, 3));
        params.setMarginEnd(dp(this, 3));
        group.addView(button, params);
        button.setOnClickListener(action);
        return button;
    }

    private void refreshAnswerButtons() {
        if (answerA == null) return;
        answerA.setEnabled(heardX);
        answerB.setEnabled(heardX);
        answerA.setAlpha(heardX ? 1f : .45f);
        answerB.setAlpha(heardX ? 1f : .45f);
    }

    private void addPosition(LinearLayout group) {
        int max = Math.max(0, durationMs - SAMPLE_MS) / 1000;
        if (max == 0) return;
        SeekBar seek = new SeekBar(this);
        TextView position = row(group, "Punto di ascolto", timeLabel(startMs / 1000), null).findViewById(0x7f0a03c2);
        seek.setContentDescription("Punto di inizio dei campioni");
        seek.setMax(max);
        seek.setProgress(startMs / 1000);
        seek.setPaddingRelative(dp(this, 18), 0, dp(this, 18), 0);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                if (fromUser) {
                    if (startMs != value * 1000) {
                        stopPreview();
                        heardX = false;
                        refreshAnswerButtons();
                    }
                    startMs = value * 1000;
                    position.setText(timeLabel(value));
                    bar.setContentDescription(timeLabel(value));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { stopPreview(); }
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        group.addView(seek, new LinearLayout.LayoutParams(-1, dp(this, 42)));
    }

    private static String timeLabel(int seconds) {
        return String.format(Locale.getDefault(), "%d:%02d · campione di 12 secondi", seconds / 60, seconds % 60);
    }

    private void choose(boolean quality) {
        if (test != null && !test.complete()) {
            toast(this, "Termina il test prima di cambiare qualità.");
            return;
        }
        LinearLayout choices = OtoDialogs.form(this);
        Dialog[] dialog = new Dialog[1];
        int[] values = quality ? BITRATES : TRIALS;
        for (int value : values) {
            boolean current = value == (quality ? bitrate : trials);
            row(choices, quality ? value + " kbps" : value + " prove", current ? "Selezionato" : null, view -> {
                dialog[0].dismiss();
                if (quality && value != bitrate) {
                    clearFiles();
                    bitrate = value;
                } else if (!quality) {
                    trials = value;
                }
                render();
            });
        }
        dialog[0] = OtoDialogs.show(this, quality ? "Qualità AAC" : "Numero di prove", null,
                OtoDialogs.scroll(choices), "Annulla", null, null);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || busy) return;
        if (request == EXPORT && candidate != null && data.getData() != null) {
            export(data.getData());
        }
    }

    private void pickSong() {
        busy = true;
        String previousStatus = status;
        status = "Lettura della libreria di Oto…";
        render();
        worker.execute(() -> {
            try {
                List<OtoLibrary.Song> songs = OtoLibrary.snapshot(null);
                ui(() -> {
                    busy = false;
                    status = previousStatus;
                    render();
                    LibraryPicker.show(this, songs, song -> {
                        clearFiles();
                        selected = song.uri;
                        name = song.title;
                        songDetail = song.detail.isEmpty() ? "Brano della libreria" : song.detail;
                        render();
                    });
                });
            } catch (IOException | RuntimeException error) {
                ui(() -> {
                    busy = false;
                    status = previousStatus;
                    render();
                    toast(this, error.getMessage() == null ? "Libreria non disponibile" : error.getMessage());
                });
            }
        });
    }

    private void prepare() {
        busy = true;
        status = "Preparazione della copia AAC…";
        render();
        Uri input = selected;
        String fileName = name;
        int target = bitrate * 1000;
        worker.execute(() -> {
            File original = null, compressed = null;
            boolean completed = false;
            try {
                original = AudioDocuments.stage(getContentResolver(), input, getCacheDir(), fileName);
                compressed = File.createTempFile("oto-abx-", ".m4a", getCacheDir());
                AacCandidate.encode(original, compressed, target);
                boolean copiedTags = copyTags(original, compressed);
                int length = Math.min(duration(original), duration(compressed));
                File readySource = original, readyCandidate = compressed;
                main.post(() -> {
                    if (isDestroyed() || isFinishing()) {
                        readySource.delete();
                        readyCandidate.delete();
                        return;
                    }
                    source = readySource;
                    candidate = readyCandidate;
                    durationMs = length;
                    busy = false;
                    status = copiedTags ? null : "La copia AAC è pronta. Alcuni metadati potrebbero mancare.";
                    render();
                });
                completed = true;
            } catch (Exception error) {
                failure(error, "Impossibile preparare la copia AAC");
            } finally {
                if (!completed) {
                    if (original != null) original.delete();
                    if (compressed != null) compressed.delete();
                }
            }
        });
    }

    private boolean copyTags(File original, File compressed) {
        File tagged = null;
        try {
            PcmDecoder.checkCancelled();
            tagged = File.createTempFile("oto-abx-tags-", ".m4a", getCacheDir());
            Files.copy(compressed.toPath(), tagged.toPath(), StandardCopyOption.REPLACE_EXISTING);
            new NativeTags().copyToAac(original, tagged);
            duration(tagged);
            Files.move(tagged.toPath(), compressed.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException | RuntimeException | ReflectiveOperationException | LinkageError error) {
            return false;
        } finally {
            if (tagged != null) tagged.delete();
        }
    }

    private static int duration(File file) throws IOException {
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        try {
            metadata.setDataSource(file.getAbsolutePath());
            String value = metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            int millis = value == null ? 0 : Integer.parseInt(value);
            if (millis <= 0) throw new IOException("Durata audio non disponibile");
            return millis;
        } finally {
            metadata.release();
        }
    }

    private void export(Uri uri) {
        busy = true;
        exporting = true;
        status = "Esportazione in corso…";
        render();
        File copy = candidate;
        worker.execute(() -> {
            try {
                AudioDocuments.export(getContentResolver(), copy, uri);
                ui(() -> {
                    busy = false;
                    exporting = false;
                    status = "Copia compressa esportata";
                    render();
                });
            } catch (IOException | RuntimeException error) {
                failure(error, "Esportazione non riuscita");
            } finally {
                main.post(() -> {
                    if (isDestroyed() || isFinishing()) copy.delete();
                });
            }
        });
    }

    private void failure(Exception error, String general) {
        ui(() -> {
            busy = false;
            exporting = false;
            status = error instanceof IOException && error.getMessage() != null ? error.getMessage() : general;
            render();
        });
    }

    private void play(boolean compressed, boolean isX) {
        releasePreview();
        if (!ownsFocus) ownsFocus = audio.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        if (!ownsFocus) {
            toast(this, "Audio occupato. Riprova tra poco.");
            return;
        }
        File file = compressed ? candidate : source;
        String sample = isX ? "X" : compressed ? "B" : "A";
        if (playbackLabel != null) playbackLabel.setText("Caricamento di " + sample + "…");
        MediaPlayer player = new MediaPlayer();
        preview = player;
        int position = startMs;
        AbxTrials current = test;
        try {
            player.setAudioAttributes(ATTRIBUTES);
            player.setDataSource(file.getAbsolutePath());
            player.setOnErrorListener((failed, what, extra) -> {
                if (preview == failed) previewFailed();
                return true;
            });
            player.setOnCompletionListener(ended -> {
                if (preview == ended) stopPreview();
            });
            player.setOnPreparedListener(ready -> {
                if (preview != ready) return;
                try {
                    if (position == 0) startSample(ready, current, isX, sample);
                    else ready.seekTo(position, MediaPlayer.SEEK_CLOSEST);
                } catch (IllegalStateException error) {
                    previewFailed();
                }
            });
            player.setOnSeekCompleteListener(ready -> {
                if (preview == ready) startSample(ready, current, isX, sample);
            });
            player.prepareAsync();
        } catch (IOException | RuntimeException error) {
            previewFailed();
        }
    }

    private void startSample(MediaPlayer player, AbxTrials current, boolean isX, String sample) {
        try {
            player.start();
            if (isX && test == current) heardX = true;
            if (playbackLabel != null) playbackLabel.setText("In ascolto · " + sample);
            refreshAnswerButtons();
            main.postDelayed(sampleEnd, SAMPLE_MS);
        } catch (IllegalStateException error) {
            previewFailed();
        }
    }

    private void previewFailed() {
        stopPreview();
        toast(this, "Impossibile riprodurre il campione.");
    }

    private void answer(boolean guessedB) {
        if (!heardX) {
            toast(this, "Ascolta X prima di rispondere.");
            return;
        }
        stopPreview();
        answerReview = test.answer(guessedB);
        heardX = false;
        render();
    }

    private void releasePreview() {
        main.removeCallbacks(sampleEnd);
        if (preview != null) {
            preview.release();
            preview = null;
        }
    }

    private void stopPreview() {
        releasePreview();
        if (playbackLabel != null) playbackLabel.setText("Ascolta i campioni");
        if (ownsFocus) {
            ownsFocus = false;
            audio.abandonAudioFocusRequest(focus);
        }
    }

    private void clearFiles() {
        stopPreview();
        test = null;
        answerReview = null;
        startMs = 0;
        status = null;
        if (source != null) source.delete();
        if (candidate != null && !exporting) candidate.delete();
        source = null;
        candidate = null;
    }

    @Override protected void onStop() {
        stopPreview();
        super.onStop();
    }

    @Override protected void onDestroy() {
        clearFiles();
        super.onDestroy();
    }

    @Override void stopWorker() {
        if (exporting) worker.shutdown();
        else super.stopWorker();
    }
}
