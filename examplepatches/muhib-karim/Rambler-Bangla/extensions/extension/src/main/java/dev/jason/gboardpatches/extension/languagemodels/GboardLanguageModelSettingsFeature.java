package dev.jason.gboardpatches.extension.languagemodels;

import android.content.*;
import java.util.*;
import org.json.JSONObject;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.languagemodels.GboardLanguageModelCatalog.Family;
import dev.jason.gboardpatches.extension.settings.*;
import static dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardLanguageModelSettingsFeature implements Feature {
    private static final int[][] FAMILY_RES = {
            {R.string.language_models_hmm_title, R.string.language_models_hmm_help},
            {R.string.language_models_delight_title, R.string.language_models_delight_help},
            {R.string.language_models_nwp_title, R.string.language_models_nwp_help},
            {R.string.language_models_key_correction_title, R.string.language_models_key_correction_help},
            {R.string.language_models_saft_title, R.string.language_models_saft_help},
            {R.string.language_models_mozc_title, R.string.language_models_mozc_help},
            {R.string.language_models_mozc_spell_title, R.string.language_models_mozc_spell_help},
            {R.string.language_models_grammar_title, R.string.language_models_grammar_help},
            {R.string.language_models_langid_title, R.string.language_models_langid_help}};
    private final Context context;

    public GboardLanguageModelSettingsFeature(Context context) { this.context = context; }
    private String t(int id) { return GboardSettingsText.get(context, id); }
    @Override public String getEntryTitle() { return t(R.string.language_models_entry_title); }
    @Override public String getEntrySummary() { return t(R.string.language_models_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.KEYBOARD; }
    @Override public String getEntryTone() { return "teal"; }
    @Override public String getRootSectionKey() { return ROOT_SECTION_VOICE_INPUT; }

    @Override public String getEntryBadge(Context ctx) {
        var st = GboardLanguageModelSettings.read(GboardPatchesSettings.preferencesOrNull(ctx));
        return (st != null ? st.enabled : GboardLanguageModelSettings.DEFAULT_ENABLED) ? "On" : "APK";
    }

    @Override public List<Feature> getNavigationChildren() {
        return Arrays.asList(new ModelStatusFeature(), new GboardDictionaryLanguagesFeature(context, ""), new GboardLanguageModelAboutFeature(context));
    }

    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_LANGUAGE_MODELS);
    }

    @Override public Screen buildScreen(FeatureHost host) {
        String title = t(R.string.language_models_title);
        var state = readOrDefault();
        return new Screen(title, t(R.string.gboard_patches_header_badge), title, getEntrySummary(), Collections.emptyList(), Arrays.asList(
                new Section("", Collections.singletonList(new ToggleRow(title, t(R.string.language_models_enabled_help), true, state.enabled,
                        v -> GboardLanguageModelSettings.write(context, null, null, v)).setRestartRequired(GboardLanguageModelSettings.ENABLED))),
                new Section(t(R.string.language_models_actual_title), Collections.singletonList(new NavigationRow(
                        t(R.string.language_models_details), t(R.string.language_models_details_help), true, () -> openFeature(host, new ModelStatusFeature())))),
                modelSection(R.string.language_models_group_suggestions, host, state, Family.HMM, Family.DELIGHT, Family.NWP, Family.MOZC),
                modelSection(R.string.language_models_group_correction, host, state, Family.KEY_CORRECTION, Family.MOZC_SPELL, Family.GRAMMAR),
                modelSection(R.string.language_models_group_auxiliary, host, state, Family.SAFT, Family.LANG_ID),
                new Section(t(R.string.language_models_about), Collections.singletonList(new NavigationRow(
                        t(R.string.language_models_about), t(R.string.language_models_about_summary), "9", true,
                        () -> openFeature(host, new GboardLanguageModelAboutFeature(context)))))),
                RefreshPolicy.none(), PanelStyle.FLAT);
    }

    private GboardLanguageModelSettings.Snapshot readOrDefault() {
        var s = GboardLanguageModelSettings.read(GboardPatchesSettings.preferencesOrNull(context));
        return s != null ? s : GboardLanguageModelSettings.fromValues(Collections.emptyMap());
    }

    private Section modelSection(int heading, FeatureHost host, GboardLanguageModelSettings.Snapshot state, Family... families) {
        List<Row> rows = new ArrayList<>();
        for (Family f : families) {
            String ch = state.effectiveChoice(f);
            rows.add(new SelectorRow(t(FAMILY_RES[f.ordinal()][0]), t(FAMILY_RES[f.ordinal()][1]) + "\n" + sourceLabel(ch),
                    selectionValue(f, ch), state.enabled, () -> choose(host, f, state.choice(f))).setRestartRequired(f.preferenceKey()));
            if (f == Family.DELIGHT) rows.add(new NavigationRow(t(R.string.language_models_dictionary_languages),
                    t(R.string.language_models_dictionary_languages_help), true, () -> openFeature(host, new GboardDictionaryLanguagesFeature(context, ""))));
        }
        return new Section(t(heading), rows);
    }

    private final class ModelStatusFeature implements Feature {
        private SharedPreferences corePrefs, reportPrefs;
        private SharedPreferences.OnSharedPreferenceChangeListener listener;
        @Override public String getEntryTitle() { return t(R.string.language_models_details); }
        @Override public String getEntrySummary() { return t(R.string.language_models_details_help); }
        @Override public boolean updatesDuringKeyboardPreview() { return true; }

        @Override public void onVisible(FeatureHost host) {
            if (listener != null) return;
            listener = (p, k) -> {
                if (k == null || "status".equals(k) || GboardLanguageModelSettings.OBSERVATION_ENABLED.equals(k)
                        || GboardLanguageModelSettings.OBSERVATION_SESSION.equals(k)) {
                    try { refresh(host); } catch (Throwable ignored) {}
                }
            };
            try {
                GboardLanguageModelObservationControl.initialize(context);
                if ((corePrefs = GboardPatchesSettings.preferencesOrNull(context)) != null) corePrefs.registerOnSharedPreferenceChangeListener(listener);
                if ((reportPrefs = GboardLanguageModelStatusStore.preferences(context)) != null) reportPrefs.registerOnSharedPreferenceChangeListener(listener);
            } catch (Throwable unavailable) { onHidden(host); }
        }

        @Override public void onHidden(FeatureHost host) {
            if (listener == null) return;
            try { if (corePrefs != null) corePrefs.unregisterOnSharedPreferenceChangeListener(listener); } catch (Throwable ignored) {}
            try { if (reportPrefs != null) reportPrefs.unregisterOnSharedPreferenceChangeListener(listener); } catch (Throwable ignored) {}
            corePrefs = reportPrefs = null; listener = null;
        }

        @Override public Screen buildScreen(FeatureHost host) {
            return new Screen(getEntryTitle(), "", getEntryTitle(), getEntrySummary(), statusBlocks(readOrDefault()), Arrays.asList(
                    new Section("", Collections.singletonList(new ToggleRow(t(R.string.language_models_observation_title),
                            t(R.string.language_models_observation_help), true,
                            GboardLanguageModelSettings.observation(GboardPatchesSettings.preferencesOrNull(context)).enabled(), v -> {
                                boolean was = GboardLanguageModelSettings.observation(GboardPatchesSettings.preferencesOrNull(context)).enabled();
                                if (!GboardLanguageModelSettings.writeObservation(context, v)) throw new IllegalStateException("Observation setting not saved");
                                refresh(host);
                                if (v && !was) try { requestTargetRestart(host); } catch (Throwable u) {
                                    showMessage(host, t(R.string.language_models_observation_restart_failed));
                                }
                            }))),
                    new Section(t(R.string.language_models_about), Collections.singletonList(new DetailRow(
                            t(R.string.language_models_detection_scope), t(R.string.language_models_detection_scope_help), true)))),
                    RefreshPolicy.none(), PanelStyle.FLAT).setMasterToggleFirst(true);
        }
    }

    private void choose(FeatureHost host, Family f, String cur) {
        List<String> vals = GboardLanguageModelCatalog.choices(f);
        String[] labels = vals.stream().map(v -> label(f, v)).toArray(String[]::new);
        showChoiceDialog(host, t(FAMILY_RES[f.ordinal()][0]), labels, vals.toArray(new String[0]), cur, null, null, v -> {
            if (!GboardLanguageModelSettings.write(context, f, v, null)) throw new IllegalStateException("Model selection not saved");
            refresh(host);
        });
    }

    private String sourceLabel(String ch) {
        return GboardLanguageModelCatalog.APK.equals(ch) ? t(R.string.language_models_apk)
                : (GboardLanguageModelCatalog.NWP_2023.equals(ch) || GboardLanguageModelCatalog.S25.equals(ch)) ? t(R.string.language_models_nwp_2023) : "Pixel 11 XL";
    }

    private String selectionValue(Family f, String ch) {
        if (f == Family.MOZC_SPELL && GboardLanguageModelCatalog.APK.equals(ch)) return t(R.string.language_models_not_configured);
        return (f == Family.NWP && GboardLanguageModelCatalog.PIXEL.equals(ch)) ? t(R.string.language_models_disabled)
                : GboardLanguageModelCatalog.displayVersion(f, ch);
    }

    private String label(Family f, String ch) {
        String ver = selectionValue(f, ch);
        if (GboardLanguageModelCatalog.APK.equals(ch)) return t(R.string.language_models_apk) + " · " + ver;
        if (GboardLanguageModelCatalog.NWP_2023.equals(ch) || GboardLanguageModelCatalog.S25.equals(ch)) return t(R.string.language_models_nwp_2023) + " · " + ver;
        return f == Family.NWP ? t(R.string.language_models_pixel_disabled) : "Pixel · " + ver;
    }

    private List<StatusBlock> oneBlock(int title, int body, StatusTone tone) {
        return Collections.singletonList(tone == null ? new StatusBlock(t(title), t(body)) : new StatusBlock(t(title), t(body), tone));
    }

    private List<StatusBlock> statusBlocks(GboardLanguageModelSettings.Snapshot sel) {
        var obs = GboardLanguageModelSettings.observation(GboardPatchesSettings.preferencesOrNull(context));
        if (!obs.enabled()) return oneBlock(R.string.language_models_observation_title, R.string.language_models_observation_off, null);
        JSONObject st = GboardLanguageModelStatusStore.read(context);
        if (!obs.session().equals(st.optString("observation_session"))) return oneBlock(R.string.language_models_observation_wait_title, R.string.language_models_observation_wait, null);
        if (!sel.signature().equals(st.optString("signature")) || st.optInt("pid") <= 0) return oneBlock(R.string.language_models_observation_wait_title, R.string.language_models_restart_help, StatusTone.INFO);
        JSONObject models = st.optJSONObject("models");
        if (models == null || models.length() == 0) return oneBlock(R.string.language_models_observation_wait_title, R.string.language_models_observation_wait, null);
        List<String> names = new ArrayList<>();
        models.keys().forEachRemaining(names::add);
        Collections.sort(names);
        List<StatusBlock> out = new ArrayList<>();
        for (String name : names) {
            JSONObject m = models.optJSONObject(name);
            Family f = m == null ? null : GboardLanguageModelCatalog.forId(m.optString("family"));
            if (f == null) continue;
            String tag = m.optString("locale"), k = m.optString("stage");
            String lang = Locale.forLanguageTag("en-840".equals(tag) ? "en-US" : tag).getDisplayName(context.getResources().getConfiguration().getLocales().get(0));
            String stage = t("loaded".equals(k) ? R.string.language_models_loaded : "enrolled".equals(k) ? R.string.language_models_enrolled
                    : "ready".equals(k) ? R.string.language_models_nwp_ready : R.string.language_models_submitted);
            long ver = m.optLong("version"), exp = GboardLanguageModelContentVersions.expected(context, f, sel.effectiveChoice(f), tag);
            boolean mismatch = exp > 0 && exp != ver;
            String sum = f.name() + " · " + tag + "\n" + stage + (f == Family.KEY_CORRECTION ? "\n" + m.optString("pack") + (ver > 0 ? "\n" + t(R.string.language_models_hash_identity) : "") : "")
                    + (mismatch ? "\n" + context.getString(R.string.language_models_expected_version, exp) : "");
            out.add(new StatusBlock(lang + " · " + (ver > 0 ? Long.toString(ver) : t(R.string.language_models_unknown_version)),
                    sum, mismatch ? StatusTone.INFO : StatusTone.NEUTRAL));
        }
        return out;
    }
}
