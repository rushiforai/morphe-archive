package app.template.extension.runna;

import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.template.extension.shared.settings.MorpheSettings;
import app.template.extension.shared.settings.MorpheSettingsActivity;
import app.template.extension.shared.settings.MorpheTheme;
import java.util.List;
import java.util.Map;

/**
 * Runna's appearance screen: palette cards with live miniature previews, custom
 * swatches and a colour picker.
 *
 * <p>It replaces the plain text lists the settings page used for theme and
 * overlay colours. Every card shows a miniature of the app painted in that
 * palette plus its swatch strip, so a palette is judged as a whole; tapping a
 * card applies it at once and the screen repaints, so the choice is visible
 * before leaving it.</p>
 *
 * <p>The screen wears the palette being edited — {@link #theme()} reads the same
 * table the app theme hook uses — so picking a colour repaints the very screen
 * it is picked in.</p>
 */
public final class RunnaAppearanceActivity extends MorpheSettingsActivity {
    /** Slot order used by every palette row: accent, background, cards, text, secondary. */
    private static final String[] SLOTS = {"accent", "bg", "card", "text", "muted"};

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        MorpheSettings.init(this, RunnaSettings.definitions());
        super.onCreate(savedInstanceState);
    }

    /** The palette currently being edited, so the screen shows the live result. */
    @Override
    protected MorpheTheme theme() {
        String table = MorpheSettings.effectiveString(RunnaSettings.THEME_COLORS, "");
        return RunnaThemePalette.morpheTheme(RunnaThemeRuntime.parseTable(table));
    }

    @Override
    protected String appTitle() {
        return "Appearance";
    }

    @Override
    protected String aboutText() {
        return "Runna appearance\n"
            + "Theme colours and overlay artwork, previewed as they will look.";
    }

    @Override
    protected void onQuickSetup(String name) {
        // Deliberately minimal: preset cards are the primary interface.
    }

    @Override
    protected void buildContent(LinearLayout root) {
        section("Theme");
        note("Tap a palette to try it. Runna picks the colours up when it restarts.");
        themeCards(root);

        section("Custom theme");
        note("Each colour opens a picker wheel; the previews above follow along.");
        customSwatches(root);

        if (RunnaSettingsStatus.installed(RunnaSettings.OVERLAY_COLORS)) {
            section("Overlay artwork");
            note("Gradients, badges and other overlay artwork. Applies when Runna restarts.");
            optionRow("Overlay colours", overlaySummary(), true, this::showOverlayDialog);
        } else {
            note("Install the runtime overlay colours patch to recolour overlay artwork.");
        }

        aboutControls();
    }

    // ------------------------------------------------------------------ cards

    /** The palette cards, each carrying a miniature of the app in its colours. */
    private void themeCards(LinearLayout root) {
        String[] presets = RunnaThemeRuntime.presetNames();
        String table = MorpheSettings.effectiveString(RunnaSettings.THEME_COLORS, "");

        HorizontalScrollView row = new HorizontalScrollView(this);
        row.setHorizontalScrollBarEnabled(false);
        LinearLayout cards = new LinearLayout(this);
        cards.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(cards);
        root.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        for (String preset : presets) {
            String presetTable = RunnaThemeRuntime.presetTable(preset);
            boolean active = RunnaThemeRuntime.isStockTable(table)
                    ? preset == presets[0]
                    : sameTable(presetTable, table);
            cards.addView(paletteCard(preset, paletteOf(presetTable), active), cardParams());
        }
    }

    private View paletteCard(String name, int[] palette, boolean active) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(8);
        card.setPadding(pad, pad, pad, pad);

        TextView label = new TextView(this);
        label.setText(name);
        label.setTextSize(13);
        label.setTextColor(active ? currentTheme().accent : currentTheme().textSecondary);
        label.setTypeface(active ? android.graphics.Typeface.DEFAULT_BOLD : android.graphics.Typeface.DEFAULT);
        label.setPadding(dp(2), 0, dp(2), dp(6));
        card.addView(label);

        RunnaThemePreviewView preview = new RunnaThemePreviewView(this);
        // Palette order from paletteOf: accent, background, cards, text, secondary.
        preview.setPalette(palette[1], palette[2], palette[0], palette[3], palette[4]);
        preview.setSelected(active);
        preview.setCompact(true);
        card.addView(preview, new LinearLayout.LayoutParams(dp(108), dp(150)));

        LinearLayout swatches = new LinearLayout(this);
        swatches.setOrientation(LinearLayout.HORIZONTAL);
        swatches.setGravity(android.view.Gravity.CENTER_VERTICAL);
        for (int colour : palette) {
            View swatch = new View(this);
            swatch.setBackgroundColor(colour);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(16), dp(16));
            params.rightMargin = dp(3);
            swatches.addView(swatch, params);
        }
        card.addView(swatches);

        card.setOnClickListener(v -> {
            try {
                applyTheme(RunnaThemeRuntime.presetTable(name));
            } catch (Throwable failure) {
                toast("Could not apply that palette");
            }
        });
        return card;
    }

    private LinearLayout.LayoutParams cardParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.rightMargin = dp(10);
        params.bottomMargin = dp(6);
        return params;
    }

    /** Five swatch chips, one per slot, each opening the picker wheel. */
    private void customSwatches(LinearLayout root) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        String[] labels = {"Accent", "Background", "Cards", "Text", "Secondary"};
        String[] current = RunnaThemeRuntime.currentValues(
                MorpheSettings.effectiveString(RunnaSettings.THEME_COLORS, ""));

        for (int i = 0; i < SLOTS.length; i++) {
            final String slot = SLOTS[i];
            LinearLayout chip = new LinearLayout(this);
            chip.setOrientation(LinearLayout.VERTICAL);
            chip.setGravity(android.view.Gravity.CENTER_HORIZONTAL);

            View swatch = new View(this);
            swatch.setBackgroundColor(parseColour(current[i]));
            chip.addView(swatch, new LinearLayout.LayoutParams(dp(52), dp(40)));

            TextView label = new TextView(this);
            label.setText(labels[i] + "\n" + current[i]);
            label.setTextSize(10);
            label.setTextColor(currentTheme().textSecondary);
            label.setGravity(android.view.Gravity.CENTER);
            label.setPadding(0, dp(4), 0, 0);
            chip.addView(label);

            final String currentValue = current[i];
            chip.setOnClickListener(v -> pickColour(slot, currentValue));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.rightMargin = dp(6);
            params.bottomMargin = dp(8);
            row.addView(chip, params);
        }
        root.addView(row);
    }

    /** Opens the picker wheel for one slot and stores the chosen value. */
    private void pickColour(String slot, String current) {
        int[] quick = {
            0xFF35CCB6, 0xFF181B21, 0xFF252B34, 0xFFE2E8F0, 0xFF64748B,
            0xFF88C0D0, 0xFF2E3440, 0xFF3B4252, 0xFFECEFF4, 0xFF81A1C1,
            0xFFFF5C8A, 0xFF1E1A21, 0xFF2C2630, 0xFFF3E9EE, 0xFF9A8794,
        };
        new RunnaColourPickerDialog(this, "Pick a colour", parseColour(current), quick)
                .show(colour -> {
                    if (colour < 0) return;
                    String table = MorpheSettings.effectiveString(RunnaSettings.THEME_COLORS, "");
                    Map<String, String> chosen = RunnaThemeRuntime.parseTable(table);
                    String value = RunnaColourMath.toHex(colour);
                    String stock = stockOf(slot);
                    if (stock != null && stock.equalsIgnoreCase(value)) {
                        chosen.remove(slot);
                    } else {
                        chosen.put(slot, value);
                    }
                    applyTheme(encodeTable(chosen));
                });
    }

    private void showOverlayDialog() {
        String[] presets = RunnaOverlayRuntime.presetNames();
        String[] options = new String[presets.length + 2];
        System.arraycopy(presets, 0, options, 0, presets.length);
        options[presets.length] = "Custom palette…";
        options[presets.length + 1] = "Individual overlays…";

        new android.app.AlertDialog.Builder(this)
                .setTitle("Overlay colours")
                .setItems(options, (dialog, which) -> {
                    try {
                        if (which < presets.length) {
                            applyOverlayTable(RunnaOverlayRuntime.presetTable(presets[which]));
                        } else if (which == presets.length) {
                            showOverlayCards();
                        } else {
                            showOverlayListDialog();
                        }
                    } catch (Throwable failure) {
                        toast("Could not apply the overlay colours");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** Lists the app's overlays so a single one can be overridden. */
    private void showOverlayListDialog() {
        List<String> overlays = RunnaOverlayRuntime.overlays(this);
        if (overlays.isEmpty()) {
            toast("No overlays found in this build");
            return;
        }
        String[] labels = new String[overlays.size()];
        String table = MorpheSettings.effectiveString(RunnaSettings.OVERLAY_COLORS, "");
        for (int i = 0; i < overlays.size(); i++) {
            Map<String, String> own = RunnaOverlayRuntime.overridesOf(table, overlays.get(i));
            labels[i] = RunnaOverlayRuntime.overlayLabel(overlays.get(i))
                    + (own.isEmpty() ? "" : "  ·  " + own.size() + " override(s)");
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle("Individual overlays")
                .setItems(labels, (dialog, which) -> showOverlayEditor(overlays.get(which)))
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** Edits one overlay's colour tokens: every colour that asset actually uses. */
    private void showOverlayEditor(String name) {
        List<String> tokens = RunnaOverlayRuntime.overlayColours(this, name);
        if (tokens.isEmpty()) {
            toast("No colours in this overlay");
            return;
        }
        String table = MorpheSettings.effectiveString(RunnaSettings.OVERLAY_COLORS, "");
        Map<String, String> own = RunnaOverlayRuntime.overridesOf(table, name);

        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        body.setPadding(pad, pad / 2, pad, 0);
        scroll.addView(body);

        Map<String, android.widget.EditText> inputs = new java.util.LinkedHashMap<>();
        for (String stock : tokens) {
            TextView label = new TextView(this);
            label.setText(stock);
            label.setTextSize(13);
            label.setPadding(0, pad / 2, 0, dp(2));
            body.addView(label);

            android.widget.EditText input = new android.widget.EditText(this);
            String chosen = own.get(stock.toLowerCase(java.util.Locale.US));
            input.setText(chosen == null ? stock : chosen);
            input.setTextSize(14);
            input.setSingleLine(true);
            body.addView(input);
            inputs.put(stock, input);
        }

        new android.app.AlertDialog.Builder(this)
                .setTitle(RunnaOverlayRuntime.overlayLabel(name))
                .setView(scroll)
                .setPositiveButton("Apply", (dialog, which) -> {
                    try {
                        Map<String, String> mapping = new java.util.LinkedHashMap<>();
                        for (Map.Entry<String, android.widget.EditText> entry : inputs.entrySet()) {
                            String chosen = RunnaOverlayColours.normaliseHex(entry.getValue()
                                    .getText() == null ? "" : entry.getValue().getText().toString());
                            if (chosen == null) {
                                throw new IllegalArgumentException(entry.getKey());
                            }
                            if (chosen.equalsIgnoreCase(entry.getKey())) continue;
                            mapping.put(entry.getKey().toLowerCase(java.util.Locale.US), chosen);
                        }
                        applyOverlayTable(RunnaOverlayRuntime.setOverrides(table, name, mapping));
                    } catch (Throwable failure) {
                        toast("Invalid colour value — use #RRGGBB");
                    }
                })
                .setNeutralButton("Reset", (dialog, which) ->
                        applyOverlayTable(RunnaOverlayRuntime.setOverrides(table, name, null)))
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** Miniature share-gradient cards, one per overlay palette preset. */
    private void showOverlayCards() {
        String table = MorpheSettings.effectiveString(RunnaSettings.OVERLAY_COLORS, "");

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        body.setPadding(pad, pad / 2, pad, 0);

        TextView note = new TextView(this);
        note.setText(RunnaOverlayRuntime.tableSummary(table)
                + "\nEach card previews the share gradient in that palette.");
        note.setTextSize(12);
        note.setTextColor(currentTheme().textSecondary);
        note.setPadding(0, 0, 0, dp(10));
        body.addView(note);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout cards = new LinearLayout(this);
        cards.setOrientation(LinearLayout.HORIZONTAL);
        for (String preset : RunnaOverlayRuntime.presetNames()) {
            String candidate = RunnaOverlayRuntime.presetTable(preset);
            cards.addView(overlayCard(preset, candidate, sameTable(candidate, table)));
        }
        scroll.addView(cards);
        body.addView(scroll);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Overlay palette")
                .setView(body)
                .setNegativeButton("Close", null)
                .show();
    }

    private View overlayCard(String name, String candidate, boolean active) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(8);
        card.setPadding(pad, pad, pad, pad);

        TextView label = new TextView(this);
        label.setText(name);
        label.setTextSize(13);
        label.setTextColor(active ? currentTheme().accent : currentTheme().textSecondary);
        label.setTypeface(active ? android.graphics.Typeface.DEFAULT_BOLD : android.graphics.Typeface.DEFAULT);
        label.setPadding(dp(2), 0, dp(2), dp(6));
        card.addView(label);

        RunnaOverlayPreviewView preview = new RunnaOverlayPreviewView(this, candidate);
        preview.setSelected(active);
        card.addView(preview, new LinearLayout.LayoutParams(dp(120), dp(160)));

        LinearLayout swatches = new LinearLayout(this);
        swatches.setOrientation(LinearLayout.HORIZONTAL);
        for (int colour : preview.swatches()) {
            View swatch = new View(this);
            swatch.setBackgroundColor(colour);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(14), dp(14));
            params.rightMargin = dp(3);
            swatches.addView(swatch, params);
        }
        card.addView(swatches);

        card.setOnClickListener(v -> applyOverlayTable(RunnaOverlayRuntime.presetTable(name)));
        return card;
    }

    // ------------------------------------------------------------------ apply

    /** Stores the table, repaints the screen and says what happens next. */
    private void applyTheme(String table) {
        if (table == null) {
            toast("Invalid colour value");
            return;
        }
        try {
            MorpheSettings.setString(RunnaSettings.THEME_COLORS, table);
            recreate();
            toast(RunnaThemeRuntime.isStockTable(table)
                    ? "Runna's own colours — restart Runna to apply"
                    : "Theme saved — restart Runna to apply");
        } catch (Throwable failure) {
            toast("Could not save the theme");
        }
    }

    /** Stores an overlay table (from a preset, the custom editor or a per-overlay edit). */
    private void applyOverlayTable(String table) {
        if (table == null) {
            toast("Invalid overlay palette");
            return;
        }
        try {
            MorpheSettings.setString(RunnaSettings.OVERLAY_COLORS, table);
            recreate();
            toast("Overlay colours saved — restart Runna to apply");
        } catch (Throwable failure) {
            toast("Could not save the overlay colours");
        }
    }

    // ------------------------------------------------------------------ helpers

    private MorpheTheme currentTheme() {
        return theme();
    }

    /** Slot values for a table: stock values where the table is silent. */
    private int[] paletteOf(String table) {
        String[] values = RunnaThemeRuntime.currentValues(table);
        int[] palette = new int[values.length];
        for (int i = 0; i < values.length; i++) {
            palette[i] = parseColour(values[i]);
        }
        return palette;
    }

    private String stockOf(String slot) {
        for (int i = 0; i < SLOTS.length; i++) {
            if (SLOTS[i].equals(slot)) return RunnaThemeRuntime.SLOT_STOCK[i];
        }
        return null;
    }

    private String encodeTable(Map<String, String> chosen) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, String> entry : chosen.entrySet()) {
            if (!first) json.append(',');
            first = false;
            json.append('"').append(entry.getKey()).append("\":\"")
                    .append(entry.getValue()).append('"');
        }
        return json.append('}').toString();
    }

    private boolean sameTable(String left, String right) {
        return left != null && left.equals(right);
    }

    private String overlaySummary() {
        return RunnaOverlayRuntime.tableSummary(
                MorpheSettings.effectiveString(RunnaSettings.OVERLAY_COLORS, ""));
    }

    private static int parseColour(String hex) {
        int colour = RunnaColourMath.parseHex(hex);
        return colour == RunnaColourMath.INVALID ? 0xFF808080 : colour;
    }
}