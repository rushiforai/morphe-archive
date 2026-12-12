/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.morphe.extension.youtube.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.preference.Preference;
import android.preference.PreferenceManager;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.voiceovertranslation.CustomProviderConnectionTest;
import app.morphe.extension.youtube.patches.voiceovertranslation.GoogleVoiceOverTranslationPatch;

/**
 * Tapping it sends one small request to the custom OpenAI-compatible provider and shows what came back.
 * Available together with the custom provider fields above it.
 */
@SuppressWarnings({"deprecation", "unused"})
public class VoiceOverTranslationCustomTestPreference extends Preference {
    private final SharedPreferences.OnSharedPreferenceChangeListener listener = (sharedPreferences, key) -> {
        // The settings of the fields above are applied after this listener, so read them one turn later.
        Utils.runOnMainThread(this::updateUI);
    };

    private boolean testing;

    {
        setOnPreferenceClickListener(preference -> {
            runTest();
            return true;
        });
    }

    private void runTest() {
        if (testing) return;

        testing = true;
        CharSequence summaryWhenIdle = getSummary();
        setSummary(str("morphe_vot_custom_test_running"));

        // The request outlives the screen, so the callback must not keep the screen's preference alive.
        WeakReference<VoiceOverTranslationCustomTestPreference> self = new WeakReference<>(this);
        Runnable onFinished = () -> {
            VoiceOverTranslationCustomTestPreference preference = self.get();
            if (preference == null) return;

            preference.testing = false;
            preference.setSummary(summaryWhenIdle);
        };
        // A test started from another instance of this preference is still running: nothing more to wait for.
        if (!CustomProviderConnectionTest.start(findActivity(getContext()), onFinished)) onFinished.run();
    }

    @Nullable
    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return Utils.getActivity();
    }

    private void updateUI() {
        setEnabled(new GoogleVoiceOverTranslationPatch.CustomServiceAvailability().isAvailable());
    }

    @Override
    protected void onAttachedToHierarchy(PreferenceManager preferenceManager) {
        super.onAttachedToHierarchy(preferenceManager);
        updateUI();
        Setting.preferences.preferences.registerOnSharedPreferenceChangeListener(listener);
    }

    @Override
    protected void onPrepareForRemoval() {
        super.onPrepareForRemoval();
        Setting.preferences.preferences.unregisterOnSharedPreferenceChangeListener(listener);
    }

    public VoiceOverTranslationCustomTestPreference(Context context, AttributeSet attrs, int defStyleAttr,
                                                    int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public VoiceOverTranslationCustomTestPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public VoiceOverTranslationCustomTestPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public VoiceOverTranslationCustomTestPreference(Context context) {
        super(context);
    }
}
