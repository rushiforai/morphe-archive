package app.template.extension.ninjavpn;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.LinearLayout;
import app.template.extension.shared.settings.MorpheSettings;
import app.template.extension.shared.settings.MorpheSettingsActivity;
import app.template.extension.shared.settings.MorpheTheme;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

/** Ninja VPN's native Morphe settings page. */
public final class NinjaSettingsActivity extends MorpheSettingsActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        MorpheSettings.init(this, NinjaSettings.definitions());
        super.onCreate(savedInstanceState);
    }

    @Override
    protected MorpheTheme theme() {
        return MorpheTheme.fromHostTheme(this);
    }

    @Override
    protected String appTitle() {
        return "Morphe settings";
    }

    @Override
    protected void buildContent(LinearLayout root) {
        section("Server list");
        toggle(
                NinjaSettings.NATIVE_CONTROLS,
                "Native server controls",
                "Show a star and a hide button on every server row. Turn off to restore "
                        + "the stock list and hide both customisations.",
                installed(NinjaSettings.NATIVE_CONTROLS),
                true);
        toggle(
                NinjaSettings.HIDE_PRO_SERVERS,
                "Hide Pro servers",
                "Remove servers the edge marks paid/Pro from the home list. Turn off "
                        + "to show them again (they still connect only if the edge allows).",
                installed(NinjaSettings.HIDE_PRO_SERVERS),
                true);
        optionRow(
                "Manage favourites",
                summary(NinjaFavourites.favouriteCountries(), "None"),
                installed(NinjaSettings.FAVOURITE_COUNTRIES),
                this::manageFavourites);
        optionRow(
                "Manage hidden servers",
                summary(NinjaFavourites.hiddenCountries(), "None"),
                installed(NinjaSettings.HIDDEN_COUNTRIES),
                this::manageHidden);
        button("Reset server customisations", this::confirmReset);
        note("Favourites are pinned above the rest of the list in the order shown here; "
                + "hidden servers disappear from the home list, and Pro-flagged servers "
                + "are filtered while Hide Pro servers is on. The edge manifest itself "
                + "is untouched: this never makes a Pro server connectable.");

        section("Static changes");
        note("Ads, Firebase Analytics, the app event upload, consent/referrer/rating "
                + "prompts and dead WorkManager components are removed at patch time. "
                + "They are not runtime switches.");

        pauseControl();
        backupControls();
        aboutControls();
    }

    private void manageFavourites() {
        showMultiChoice(
                "Favourite servers",
                NinjaFavourites.favouriteCountries(),
                true,
                NinjaFavourites::setFavourites);
    }

    private void manageHidden() {
        showMultiChoice(
                "Hidden servers",
                NinjaFavourites.hiddenCountries(),
                false,
                NinjaFavourites::setHidden);
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle("Reset server customisations?")
                .setMessage("Favourites and hidden servers are cleared. The native controls "
                        + "switch is left unchanged.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", (dialog, which) -> {
                    NinjaFavourites.clearCustomisations();
                    recreate();
                })
                .show();
    }

    /**
     * Multi-choice picker. For ordered lists (favourites) the existing order is kept for
     * every still-checked code and newly checked codes are appended alphabetically.
     */
    private void showMultiChoice(
            String title,
            List<String> current,
            boolean ordered,
            Consumer<List<String>> onSave) {
        List<String> options = countryOptions();
        String[] labels = new String[options.size()];
        boolean[] checked = new boolean[options.size()];
        for (int index = 0; index < options.size(); index++) {
            String code = options.get(index);
            labels[index] = code + " - " + displayName(code);
            checked[index] = current.contains(code);
        }

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMultiChoiceItems(labels, checked,
                        (dialog, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton("Save", (dialog, which) -> {
                    Set<String> selected = new HashSet<>();
                    for (int index = 0; index < options.size(); index++) {
                        if (checked[index]) selected.add(options.get(index));
                    }
                    List<String> result = new ArrayList<>();
                    if (ordered) {
                        for (String code : current) {
                            if (selected.contains(code)) result.add(code);
                        }
                    }
                    for (String code : options) {
                        if (selected.contains(code) && !result.contains(code)) result.add(code);
                    }
                    onSave.accept(result);
                    recreate();
                })
                .setNeutralButton("Clear", (dialog, which) -> {
                    onSave.accept(new ArrayList<>());
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private List<String> countryOptions() {
        List<String> codes = new ArrayList<>(Arrays.asList(Locale.getISOCountries()));
        codes.sort(Comparator.comparing(this::displayName));
        return codes;
    }

    private String summary(List<String> codes, String empty) {
        if (codes == null || codes.isEmpty()) return empty;
        StringBuilder builder = new StringBuilder();
        int shown = Math.min(codes.size(), 5);
        for (int index = 0; index < shown; index++) {
            if (index > 0) builder.append(", ");
            String code = codes.get(index);
            builder.append(code).append(" (").append(displayName(code)).append(")");
        }
        if (codes.size() > shown) builder.append(" +").append(codes.size() - shown).append(" more");
        return builder.toString();
    }

    private String displayName(String code) {
        try {
            String name = new Locale("", code).getDisplayCountry(Locale.getDefault());
            return name == null || name.isEmpty() ? code : name;
        } catch (Throwable ignored) {
            return code;
        }
    }

    private static boolean installed(String key) {
        return NinjaSettingsStatus.installed(key);
    }

    @Override
    protected String aboutText() {
        return "Morphe patches for Ninja VPN\n"
                + "Native server favourites and hiding, ad/telemetry removal and manifest debloat.\n"
                + "Premium entitlement is validated by the VPN service and stays untouched.";
    }

    @Override
    protected void onQuickSetup(String name) {
        // Individual controls remain the primary interface.
    }
}
