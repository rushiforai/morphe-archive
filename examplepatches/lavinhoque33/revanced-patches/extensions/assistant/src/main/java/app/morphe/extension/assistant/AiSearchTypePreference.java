/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.assistant;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.settings.preference.CustomDialogListPreference;
import app.morphe.extension.shared.settings.search.AiSearchAvailability;
import app.morphe.extension.shared.settings.search.AiSearchType;
import app.morphe.extension.shared.utils.Utils;

/** Model selection and management. Selecting a model never starts its download. */
@SuppressWarnings({"unused", "deprecation"})
public final class AiSearchTypePreference extends CustomDialogListPreference {
    private static final AiSearchType[] TYPES = {
            AiSearchType.NONE, AiSearchType.GEMINI_NANO, AiSearchType.GEMMA_EMBEDDINGS
    };

    public AiSearchTypePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setEntries(new String[]{
                str("morphe_settings_ai_search_type_entry_none"),
                str("morphe_settings_ai_search_type_entry_gemini_nano"),
                str("morphe_settings_ai_search_type_entry_gemma_embeddings")
        });
        String[] values = new String[TYPES.length];
        for (int index = 0; index < TYPES.length; index++) {
            values[index] = TYPES[index].name();
        }
        setEntryValues(values);
    }

    @Override
    public CharSequence getSummary() {
        if (!SettingsAssistant.isAvailable()) {
            return str("morphe_settings_ai_search_summary_unavailable");
        }
        return str(switch (SettingsAssistant.getActiveType()) {
            case NONE -> "morphe_settings_ai_search_type_entry_none";
            case GEMINI_NANO -> "morphe_settings_ai_search_summary_gemini_nano";
            case GEMMA_EMBEDDINGS -> "morphe_settings_ai_search_summary_embedding_gemma";
        });
    }

    @Override
    protected void showDialog(Bundle state) {
        if (!SettingsAssistant.isAvailable()) {
            return;
        }

        Context context = getContext();
        Activity activity = findActivity(context);
        Dialog dialog = createListDialog(context, getTitle().toString(), getEntriesForDialog(), getEntryValues(),
                SettingsAssistant.getActiveType().name(), position -> select(TYPES[position]),
                activity != null ? str("morphe_settings_assistant_manage_model") : null,
                activity != null ? () -> SettingsAssistant.showModelOptions(activity) : null);
        if (activity != null) {
            AssistantDialog.show(activity, dialog, null);
        } else {
            dialog.show();
        }
    }

    @Nullable
    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper wrapper) {
            if (context instanceof Activity activity) {
                return activity;
            }
            context = wrapper.getBaseContext();
        }
        return null;
    }

    private void select(AiSearchType type) {
        if ((type == AiSearchType.GEMINI_NANO && !AiSearchAvailability.isGeminiNanoEligible())
                || (type == AiSearchType.GEMMA_EMBEDDINGS && AssistantLocalModel.isUnsupported())) {
            Utils.showToastShort(str("morphe_settings_ai_search_summary_unavailable"));
            return;
        }

        if (callChangeListener(type.name())) {
            SettingsAssistant.selectType(type);
            setValue(type.name());
        }
    }
}
