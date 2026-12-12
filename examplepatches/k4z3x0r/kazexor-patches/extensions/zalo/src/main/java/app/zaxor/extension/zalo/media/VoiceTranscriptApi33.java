/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/media/VoiceTranscriptApi33.java
// Java / Android API 33+ Outlined Helper (AnimalSniffer API 26 safe) / On-device PCM pipe SpeechRecognizer

package app.zaxor.extension.zalo.media;

import android.content.Context;
import android.content.Intent;
import android.media.AudioFormat;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;

/**
 * Outlined Android 13+ (API 33) {@link SpeechRecognizer} helper using {@code EXTRA_AUDIO_SOURCE}
 * so the main class {@link VoiceTranscriptTool} passes AnimalSniffer Android API 26 verification
 * cleanly without referencing API 33+ symbols on older Android versions.
 */
final class VoiceTranscriptApi33 {
    private VoiceTranscriptApi33() { }

    static boolean isSupported() {
        return Build.VERSION.SDK_INT >= 33;
    }

    static SpeechRecognizer createRecognizer(Context context) {
        if (Build.VERSION.SDK_INT >= 33 && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) {
            return SpeechRecognizer.createOnDeviceSpeechRecognizer(context);
        }
        return SpeechRecognizer.createSpeechRecognizer(context);
    }

    static Intent buildAudioPipeIntent(ParcelFileDescriptor readEnd, int sampleRateHz, String languageTag) {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        if (languageTag != null && !languageTag.isEmpty()) {
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag);
        }
        if (Build.VERSION.SDK_INT >= 33) {
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, readEnd);
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1);
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, AudioFormat.ENCODING_PCM_16BIT);
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, sampleRateHz);
        }
        return intent;
    }
}
