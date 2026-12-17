/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.assistant;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.text.SpannableString;
import android.text.util.Linkify;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Logger;

final class AssistantLicenses {
    private static final String APACHE_LICENSE_ASSET = "rvx-assistant-apache-2.0.txt";
    private static final String NOTICES = """
            LiteRT-LM 0.19.1 — The LiteRT-LM Authors
            https://github.com/google-ai-edge/LiteRT-LM

            EmbeddingGemma 2 Text 270M — LiteRT Community
            https://huggingface.co/litert-community/embeddinggemma-2-text-270m-litert-lm

            AndroidX Concurrent Futures — The Android Open Source Project
            Gson — Google LLC
            Kotlin and kotlinx.coroutines — JetBrains s.r.o. and contributors

            The libraries and downloadable model listed above are licensed under Apache License 2.0.
            https://www.apache.org/licenses/LICENSE-2.0

            Gemini Nano on this device uses Google's ML Kit GenAI Prompt SDK. It processes prompts and results
            on your device. Google may collect SDK usage and performance metrics.
            https://developers.google.com/ml-kit/terms
            https://developers.google.com/ml-kit/genai-terms

            Google Play services and GenAI schema — Android Software Development Kit License
            https://developer.android.com/studio/terms

            """;

    private AssistantLicenses() {
    }

    static void show(Context context) {
        StringBuilder text = new StringBuilder(NOTICES);
        try (var reader = new BufferedReader(new InputStreamReader(
                context.getAssets().open(APACHE_LICENSE_ASSET), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line).append('\n');
            }
        } catch (IOException e) {
            Logger.printException(() -> "Could not read Settings assistant Apache license", e);
        }

        SpannableString message = new SpannableString(text);
        Linkify.addLinks(message, Linkify.WEB_URLS);
        CustomDialog.create(context, str("morphe_settings_assistant_licenses"), message,
                null, null, null, null, null, null, false).first.show();
    }
}
