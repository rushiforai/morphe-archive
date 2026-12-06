/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.translation;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import app.mix.extension.syncforreddit.settings.SyncPreferences;
import app.morphe.extension.shared.Utils;

/**
 * Translation choices for one post or comment, opened by holding its translate icon. Only turning off
 * auto-translate and leaving a language alone change the settings.
 */
final class TranslationMenu {
    private static final int SHOW = 0;
    private static final int TARGET = 1;
    private static final int SERVICE = 2;
    private static final int AUTO_OFF = 3;

    private TranslationMenu() {
    }

    /** Shows the menu for the post or comment [id] whose icon [view] was held. */
    static boolean show(View view, String id) {
        Context context = view.getContext();
        String[] languageNames = Translation.array(context, Translation.LANGUAGE_NAMES);
        String[] languageCodes = Translation.array(context, Translation.LANGUAGE_CODES);
        String[] serviceNames = Translation.array(context, Translation.SERVICE_NAMES);
        String[] serviceValues = Translation.array(context, Translation.SERVICE_VALUES);
        int language = Math.max(0, Arrays.asList(languageCodes).indexOf(AutoTranslation.target(id)));
        int service = AutoTranslation.online(id) ? Math.max(0, Arrays.asList(serviceValues).indexOf(Translation.GOOGLE)) : 0;
        String source = language(AutoTranslation.source(id));
        List<String> items = new ArrayList<>(Arrays.asList(
                AutoTranslation.showsOriginal(id) ? "Show translation" : "Show original",
                "Translate to: " + languageNames[language],
                "Translate with: " + serviceNames[service],
                "Turn off auto-translate"));
        if (source != null) items.add("Don't auto-translate " + Translation.name(context, source));
        new AlertDialog.Builder(context)
                .setTitle("Translation")
                .setItems(items.toArray(new String[0]), (dialog, which) -> {
                    switch (which) {
                        case SHOW -> AutoTranslation.switchOriginal(id);
                        case TARGET -> choose(context, "Translate to", languageNames, language,
                                chosen -> AutoTranslation.choose(id, languageCodes[chosen], AutoTranslation.online(id)));
                        case SERVICE -> choose(context, "Translate with", serviceNames, service,
                                chosen -> AutoTranslation.choose(id, AutoTranslation.target(id), Translation.GOOGLE.equals(serviceValues[chosen])));
                        case AUTO_OFF -> {
                            SyncPreferences.active().edit().putBoolean(AutoTranslation.AUTO_KEY, false).apply();
                            AutoTranslation.redrawAll();
                        }
                        default -> {
                            Set<String> skipped = Translation.skipped();
                            skipped.add(source);
                            Translation.setSkipped(skipped);
                            AutoTranslation.redrawAll();
                        }
                    }
                })
                .show();
        return true;
    }

    /** The listed language code of a detected [source], or null when it isn't listed. */
    private static String language(String source) {
        if (source == null) return null;
        String code = Translation.code(source);
        return Arrays.asList(Translation.array(Utils.getContext(), Translation.LANGUAGE_CODES)).contains(code) ? code : null;
    }

    /** Asks for one of [labels], starting at [current]. */
    private static void choose(Context context, String title, String[] labels, int current, Chosen chosen) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setSingleChoiceItems(labels, current, (dialog, which) -> {
                    dialog.dismiss();
                    chosen.index(which);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // java.util.function needs Android 7.
    private interface Chosen {
        void index(int which);
    }
}
