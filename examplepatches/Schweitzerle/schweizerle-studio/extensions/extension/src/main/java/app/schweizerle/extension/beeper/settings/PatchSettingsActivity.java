package app.schweizerle.extension.beeper.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

import app.schweizerle.extension.beeper.Landscape;
import app.schweizerle.extension.beeper.PatchSettings;
import app.schweizerle.extension.beeper.SchemeColors;

import static app.schweizerle.extension.beeper.settings.Options.*;

/**
 * The studio: a live picture of Beeper, below it either the looks or one of Beeper's screens. The
 * tabs at the bottom are the only navigation, a part of a screen opens inside its tab. Everything
 * is a draft until it is applied, and the draft survives recreation.
 */
public final class PatchSettingsActivity extends Activity implements ToolPanel.Host, StageView.Listener {
    private static final int ICON_DP = 44, APPLY_DP = 116;
    private static final float PANEL_DP = 284f, PANEL_SHARE = .35f;
    /** Opacity of a step that is not possible right now. */
    private static final float FAINT = .32f;

    private Draft active, draft;
    private History history;
    private LookStore store;
    private Tool.Screen screen = Tool.Screen.LOOKS;
    /** The opened part of the screen, or null. */
    private Tool tool;
    /** Whether the stage shows dark mode. The studio itself follows Beeper. */
    private boolean night;
    private StageView stage;
    private ToolPanel panel;
    private ScrollView scroll;
    private TabStrip dock;
    private TextView lookName, apply;
    private SectionIcon undo, redo, theme;

    // region Lifecycle

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        night = SchemeColors.isKnown() ? SchemeColors.isDark()
                : (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES;
        Palette.use(night);
        store = new LookStore(this);
        active = new Draft(PatchSettings.preferences(this).getAll());
        history = saved == null ? new History(active) : (History) saved.getSerializable("history");
        draft = history.move(0);
        if (saved != null) {
            screen = Tool.Screen.named(saved.getString("screen"));
            tool = Tool.named(saved.getString("tool"));
            if (tool != null) screen = tool.screen;
            night = saved.getBoolean("night");
        }
        getWindow().setDecorFitsSystemWindows(false);
        if (Build.VERSION.SDK_INT >= 33) getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::back);
        build();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        history.record(draft);
        out.putSerializable("history", history);
        out.putString("screen", screen.name());
        out.putString("tool", tool == null ? null : tool.name());
        out.putBoolean("night", night);
    }

    @Override
    public void onBackPressed() {
        back();
    }

    /** From a part to its screen, from there out of the studio. */
    private void back() {
        if (tool != null) {
            onOpen(null);
            return;
        }
        if (active.data.equals(draft.data)) {
            finish();
            return;
        }
        dialog().setTitle("Look übernehmen?")
                .setMessage("Du hast " + currentName() + " noch nicht übernommen.")
                .setNegativeButton("Verwerfen", (dialog, which) -> finish())
                .setNeutralButton("Weiter bearbeiten", null)
                .setPositiveButton("Übernehmen", (dialog, which) -> applyDraft()).show();
    }

    private AlertDialog.Builder dialog() {
        return new AlertDialog.Builder(this, Palette.dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);
    }

    private void applyDraft() {
        if (!active.data.equals(draft.data)) {
            if (!draft.save(PatchSettings.preferences(this).edit())) {
                Toast.makeText(this, "Speichern fehlgeschlagen", Toast.LENGTH_LONG).show();
                return;
            }
            PatchSettings.applyToHost();
        }
        finish();
    }

    // endregion
    // region Layout

    private void build() {
        Configuration size = getResources().getConfiguration();
        boolean wide = size.screenWidthDp > size.screenHeightDp && size.screenWidthDp >= 560;
        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(Palette.BACKGROUND);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets edges = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            v.setPadding(edges.left, edges.top, edges.right, edges.bottom);
            return insets;
        });
        root.addView(topBar());
        stage = new StageView(this, draft, active, screen, night, this);
        stage.setBackground(Ui.rounded(this, Palette.FIELD, 0, 26));
        stage.setForeground(Ui.rounded(this, 0, Palette.HAIRLINE, 26));
        LinearLayout desk = Ui.column(this);
        scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(Ui.dp(this, 22));
        int panelHeight = Ui.dp(this, Math.min(PANEL_DP, size.screenHeightDp * PANEL_SHARE));
        LinearLayout sheet = Ui.column(this);
        sheet.setBackgroundColor(Palette.CARD);
        sheet.addView(scroll, wide ? new LinearLayout.LayoutParams(Ui.MATCH, 0, 1)
                : new LinearLayout.LayoutParams(Ui.MATCH, panelHeight));
        sheet.addView(dock(), new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP));
        desk.addView(sheet, wide ? new LinearLayout.LayoutParams(Ui.MATCH, 0, 1) : new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP));
        LinearLayout.LayoutParams stageSize = wide ? new LinearLayout.LayoutParams(0, Ui.MATCH, 1)
                : new LinearLayout.LayoutParams(Ui.MATCH, 0, 1);
        stageSize.setMargins(Ui.dp(this, 14), 0, Ui.dp(this, 14), Ui.dp(this, 14));
        LinearLayout body = root;
        if (wide) {
            body = Ui.row(this);
            root.addView(body, new LinearLayout.LayoutParams(Ui.MATCH, 0, 1));
        }
        body.addView(stage, stageSize);
        body.addView(desk, wide ? new LinearLayout.LayoutParams(0, Ui.MATCH, 1) : new LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP));
        buildPanel();
        stage.prepare(tool);
        updateActions();
        setContentView(root);
        root.post(this::styleSystemBars);
    }

    private void styleSystemBars() {
        int bars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        WindowInsetsController system = getWindow().getInsetsController();
        if (system != null) system.setSystemBarsAppearance(Palette.dark ? 0 : bars, bars);
    }

    private View topBar() {
        LinearLayout bar = Ui.row(this);
        bar.setPadding(Ui.dp(this, 16), Ui.dp(this, 6), Ui.dp(this, 14), Ui.dp(this, 10));
        bar.addView(new MarkView(this), Ui.dp(this, 30), Ui.dp(this, 30));
        LinearLayout names = Ui.column(this);
        names.setPadding(Ui.dp(this, 11), 0, 0, 0);
        TextView title = Ui.label(this, "Studio", 18, Palette.INK);
        title.setTypeface(Ui.MEDIUM);
        title.setAccessibilityHeading(true);
        names.addView(title);
        lookName = Ui.label(this, "", 13, Palette.MUTED);
        lookName.setSingleLine();
        lookName.setEllipsize(TextUtils.TruncateAt.END);
        names.addView(lookName);
        bar.addView(names, Ui.weight());
        undo = icon(SectionIcon.Glyph.UNDO, "Rückgängig", v -> step(-1));
        redo = icon(SectionIcon.Glyph.REDO, "Wiederholen", v -> step(1));
        theme = icon(SectionIcon.Glyph.THEME, "Vorschau in Hell oder Dunkel", v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            night = !night;
            stage.theme(night, .72f, 0f);
            buildPanel();
            updateActions();
        });
        bar.addView(undo);
        bar.addView(redo);
        bar.addView(theme);
        apply = Ui.label(this, "", 14.5f, Palette.ACCENT);
        apply.setTypeface(Ui.MEDIUM);
        apply.setGravity(Gravity.CENTER);
        apply.setMinimumHeight(Ui.dp(this, 44));
        // As wide as its longest word, so nothing beside it moves when that changes.
        apply.setMinimumWidth(Ui.dp(this, APPLY_DP));
        apply.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), 0);
        apply.setOnClickListener(v -> applyDraft());
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(Ui.WRAP, Ui.WRAP);
        size.leftMargin = Ui.dp(this, 6);
        bar.addView(apply, size);
        return bar;
    }

    private View dock() {
        Tool.Screen[] all = Tool.Screen.values();
        String[] titles = new String[all.length];
        SectionIcon.Glyph[] glyphs = new SectionIcon.Glyph[all.length];
        for (int i = 0; i < all.length; i++) {
            titles[i] = all[i].title;
            glyphs[i] = all[i].glyph;
        }
        dock = new TabStrip(this, titles, glyphs, index -> open(all[index], null));
        dock.select(screen.ordinal(), false);
        return dock;
    }

    private SectionIcon icon(SectionIcon.Glyph glyph, String name, View.OnClickListener click) {
        SectionIcon icon = new SectionIcon(this, glyph);
        icon.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, ICON_DP), Ui.dp(this, ICON_DP)));
        icon.setContentDescription(name);
        icon.setOnClickListener(click);
        return icon;
    }

    private void buildPanel() {
        panel = new ToolPanel(this, this, night);
        scroll.removeAllViews();
        scroll.addView(panel);
        panel.show(screen, tool);
    }

    // endregion
    // region Navigation

    @Override
    public void onPick(Tool picked) {
        if (picked != tool) stage.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        open(picked.screen, picked);
    }

    @Override
    public void onPick(Tool.Screen picked) {
        stage.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        open(picked, null);
    }

    @Override
    public void onOpen(Tool part) {
        open(screen, part);
    }

    /** Shows a tab, or one part in it. */
    private void open(Tool.Screen next, Tool part) {
        boolean moved = next != screen, changed = moved || part != tool;
        int direction = moved ? Integer.signum(next.compareTo(screen)) : part == null ? -1 : 1;
        screen = next;
        tool = part;
        stage.prepare(tool);
        if (moved) {
            dock.select(screen.ordinal(), true);
            stage.reveal(draft, screen, (screen.ordinal() + .5f) / Tool.Screen.values().length, 1f);
        } else {
            stage.focus(tool);
        }
        if (!changed) return;
        panel.show(screen, tool);
        scroll.scrollTo(0, 0);
        slideIn(direction);
    }

    private void slideIn(int direction) {
        panel.animate().cancel();
        if (!Landscape.motion(true)) return;
        panel.setTranslationX(Ui.dp(this, 22) * direction);
        panel.setAlpha(.2f);
        panel.animate().translationX(0).alpha(1).setDuration(210).start();
    }

    private static void usable(View button, boolean now) {
        button.setEnabled(now);
        button.setAlpha(now ? 1f : FAINT);
    }

    private void step(int direction) {
        draft = history.move(direction);
        stage.reveal(draft, screen, .5f, 0f);
        panel.refresh();
        updateActions();
    }

    @Override
    public Draft draft() {
        return draft;
    }

    @Override
    public void onLive(Draft next) {
        draft = next;
        if (stage.isComparing()) stage.compare(false);
        stage.update(draft);
        updateActions();
    }

    @Override
    public void onCommit() {
        history.record(draft);
        panel.refreshPictures();
        updateActions();
    }

    @Override
    public void onPick(Draft next) {
        // Other effects in the same look: a wave shows how much is going on now.
        boolean ripples = screen == Tool.Screen.LOOKS && !Variants.effectsOf(next).equals(Variants.effectsOf(draft));
        draft = next;
        history.record(draft);
        stage.compare(false);
        if (tool == Tool.CHAT_SCENE) stage.revealFromAvatar(draft);
        else stage.reveal(draft, screen, .5f, 1f);
        if (ripples) stage.ripple();
        panel.refresh();
        updateActions();
    }

    private void updateActions() {
        boolean changed = !active.data.equals(draft.data);
        apply.setText(changed ? "Übernehmen" : "Fertig");
        apply.setTextColor(changed ? Palette.ON_ACCENT : Palette.ACCENT);
        apply.setBackground(Ui.rounded(this, changed ? Palette.ACCENT : Palette.BUTTON, 0, 13));
        // Both appear together, so that neither moves to where a finger is about to tap again.
        int steps = history.canUndo() || history.canRedo() ? View.VISIBLE : View.GONE;
        undo.setVisibility(steps);
        redo.setVisibility(steps);
        usable(undo, history.canUndo());
        usable(redo, history.canRedo());
        theme.setSelected(night);
        theme.setStateDescription(night ? "Dunkel" : "Hell");
        lookName.setText(stage.isComparing() ? "Vorher" : currentName());
    }

    // endregion
    // region Looks

    @Override
    public List<LookStore.Look> looks() {
        return store.all();
    }

    private String currentName() {
        return LookStore.nameOf(draft, store.all());
    }

    @Override
    public void onSaveLook() {
        int free = store.freeSlot();
        if (free >= 0) {
            saveTo(free);
            return;
        }
        String[] names = new String[LookStore.SLOTS];
        for (int slot = 0; slot < names.length; slot++) names[slot] = LookStore.name(slot);
        dialog().setTitle("Welchen Look ersetzen?").setItems(names, (dialog, slot) -> saveTo(slot))
                .setNegativeButton("Abbrechen", null).show();
    }

    private void saveTo(int slot) {
        Toast.makeText(this, store.save(slot, draft)
                ? "„" + LookStore.name(slot) + "“ gesichert: Postfach, Chat und Menüs. Langer Druck löscht ihn."
                : "Speichern fehlgeschlagen", Toast.LENGTH_LONG).show();
        panel.show(screen, tool);
        updateActions();
    }

    @Override
    public void onRemoveLook(LookStore.Look look) {
        dialog().setTitle(look.name + " löschen?").setMessage("Der gesicherte Look wird von diesem Gerät entfernt.")
                .setNegativeButton("Abbrechen", null)
                .setPositiveButton("Löschen", (dialog, which) -> {
                    store.remove(look.slot);
                    panel.show(screen, tool);
                    updateActions();
                }).show();
    }

    // endregion
}
