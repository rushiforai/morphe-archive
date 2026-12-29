package id.ikuradachi.onmitsu.extension.crunchyroll;

import android.R;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** The line under the season name that shows, and lets the user change, the AniList match. */
@SuppressLint({"ViewConstructor", "AppCompatCustomView"})
@SuppressWarnings("unused")
public final class AniListSeasonLine extends TextView {
    private static final String TAG = "OnmitsuAniList";
    private static final int THEME = R.style.Theme_DeviceDefault_Dialog_Alert;

    private static final ColorStateList BUTTON_COLORS = new ColorStateList(
            new int[][]{{-R.attr.state_enabled}, {}}, new int[]{0xFF606060, 0xFFFF640A});

    private final Activity page;
    private final View picker;
    private String seasonId;
    private String seasonTitle;
    private boolean busy;
    private String lastError;
    private int requestToken;

    /** Called when an anime page shows a season; must never throw. */
    public static void onSeasonSelected(Activity page, Object season) {
        try {
            View picker = page.findViewById(
                    page.getResources().getIdentifier("season_picker", "id", page.getPackageName()));
            if (picker == null) return;
            ViewGroup parent = (ViewGroup) picker.getParent();
            AniListSeasonLine line = parent.findViewWithTag(TAG);
            if (line == null) {
                line = new AniListSeasonLine(page, picker);
                parent.addView(line, parent.indexOfChild(picker) + 1);
            }
            String nextId = (String) season.getClass().getMethod("getId").invoke(season);
            line.seasonTitle = (String) season.getClass().getMethod("getTitle").invoke(season);
            boolean changed = nextId == null ? line.seasonId != null : !nextId.equals(line.seasonId);
            line.seasonId = nextId;
            if (changed) {
                line.requestToken++;
                line.busy = false;
                line.lastError = null;
            }
            if (!line.busy) line.refresh();
        } catch (Throwable t) {
            Log.w(TAG, "could not show the AniList line", t);
        }
    }

    private AniListSeasonLine(Activity page, View picker) {
        super(page);
        this.page = page;
        this.picker = picker;
        setTag(TAG);
        setTextColor(0xFFA0A0A0);
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        setGravity(Gravity.CENTER_VERTICAL);
        setMinHeight(dp(48));
        setPadding(dp(24), 0, dp(24), 0);
        setOnClickListener(view -> onTap());
        // The page hides the picker on other tabs without telling its neighbours.
        picker.addOnLayoutChangeListener((view, l, t, r, b, oldL, oldT, oldR, oldB) -> post(this::updateVisibility));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** Playback or Connected Apps may have changed the match while the page was hidden. */
    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE && seasonId != null && !busy) refresh();
    }

    private void refresh() {
        lastError = null;
        setText(AniListSyncHelper.describe(seasonId));
        updateVisibility();
    }

    private void updateVisibility() {
        boolean show = AniListSyncHelper.user() != null && picker.getVisibility() == VISIBLE
                && (picker.getHeight() > 0 || !picker.isLaidOut());
        setVisibility(show ? VISIBLE : GONE);
    }

    private void onTap() {
        if (busy) return;
        if (lastError != null) {
            showLookupFailedDialog();
        } else {
            runLookup();
        }
    }

    private void runLookup() {
        if (AniListSyncHelper.isDecided(seasonId)) {
            start("AniList: loading titles\u2026");
            AniListSyncHelper.options(seasonId, showing(
                    options -> showOptions(options, AniListSyncHelper.currentEntries(seasonId))));
        } else {
            start("AniList: checking\u2026");
            AniListSyncHelper.check(seasonId, showing(null));
        }
    }

    private void showLookupFailedDialog() {
        boolean off = AniListSyncHelper.isOff(seasonId);
        String message = lastError != null && lastError.startsWith("AniList: busy")
                ? lastError + "."
                : "Could not check this season.";
        show(new AlertDialog.Builder(page, THEME)
                .setTitle("AniList match for \"" + seasonTitle + "\"")
                .setMessage(message)
                .setPositiveButton("Retry", (dialog, which) -> runLookup())
                .setNegativeButton(off ? "Reset to automatic" : "Don't sync this season",
                        (dialog, which) -> choose(off ? null : AniListSyncHelper.OFF)));
    }

    private void start(String text) {
        requestToken++;
        busy = true;
        lastError = null;
        setText(text);
    }

    /** Shows the outcome, unless the user has moved to another season or closed the page. */
    private <T> AniListSyncHelper.Callback<T> showing(Consumer<T> next) {
        int token = requestToken;
        return (result, error) -> {
            if (token != requestToken || page.isFinishing() || page.isDestroyed()) return;
            busy = false;
            refresh();
            if (error != null) {
                lastError = error;
                setText(error);
            } else if (next != null) {
                next.accept(result);
            }
        };
    }

    /** Lets the user tick one or more titles, or turn sync off. */
    private void showOptions(List<AniListSyncHelper.Option> options, Set<Integer> ticked) {
        int off = options.size();
        CharSequence[] rows = new CharSequence[off + 1];
        boolean[] checked = new boolean[off + 1];
        for (int i = 0; i < off; i++) {
            rows[i] = options.get(i).text;
            checked[i] = ticked.contains(options.get(i).id);
        }
        rows[off] = "Don't sync this season";
        checked[off] = ticked.isEmpty() && AniListSyncHelper.isOff(seasonId);
        AlertDialog menu = show(new AlertDialog.Builder(page, THEME)
                .setTitle("AniList match for \"" + seasonTitle + "\"")
                .setMultiChoiceItems(rows, checked, (dialog, which, isChecked) -> {
                    ListView list = ((AlertDialog) dialog).getListView();
                    for (int i = 0; i <= off; i++) {
                        // Titles and "don't sync" exclude each other.
                        if (isChecked && i != which && (i == off || which == off)) {
                            checked[i] = false;
                            list.setItemChecked(i, false);
                        }
                    }
                    ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE)
                            .setEnabled(checked[off] || !ticked(options, checked).isEmpty());
                })
                .setPositiveButton("Save", (dialog, which) -> {
                    Set<Integer> chosen = ticked(options, checked);
                    if (checked[off]) {
                        if (!AniListSyncHelper.isOff(seasonId)) choose(AniListSyncHelper.OFF);
                    } else if (!chosen.equals(AniListSyncHelper.currentEntries(seasonId))) {
                        choose(chosen.toString().replaceAll("[\\[\\] ]", ""));
                    }
                })
                .setNeutralButton("Search another title", (dialog, which) -> {
                    List<AniListSyncHelper.Option> keep = new ArrayList<>();
                    for (int i = 0; i < off; i++) if (checked[i]) keep.add(options.get(i));
                    showSearch(keep);
                })
                .setNegativeButton("Reset to automatic", (dialog, which) -> choose(null)));
        menu.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(checked[off] || !ticked(options, checked).isEmpty());
    }

    private static Set<Integer> ticked(List<AniListSyncHelper.Option> options, boolean[] checked) {
        Set<Integer> ids = new LinkedHashSet<>();
        for (int i = 0; i < options.size(); i++) if (checked[i]) ids.add(options.get(i).id);
        return ids;
    }

    /** Searches for more titles; the ones already ticked stay in the list. */
    private void showSearch(List<AniListSyncHelper.Option> keep) {
        AlertDialog.Builder builder = new AlertDialog.Builder(page, THEME);
        EditText input = new EditText(builder.getContext());
        input.setSingleLine();
        input.setHint("Anime title");
        FrameLayout frame = new FrameLayout(builder.getContext());
        frame.setPadding(dp(20), 0, dp(20), 0);
        frame.addView(input);
        show(builder.setTitle("Search AniList")
                .setView(frame)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    String query = input.getText().toString().trim();
                    if (query.isEmpty()) return;
                    start("AniList: loading titles\u2026");
                    AniListSyncHelper.searchTitles(query, showing(found -> {
                        Set<Integer> ticked = new LinkedHashSet<>();
                        for (AniListSyncHelper.Option option : keep) ticked.add(option.id);
                        List<AniListSyncHelper.Option> options = new ArrayList<>(keep);
                        for (AniListSyncHelper.Option option : found) {
                            if (!ticked.contains(option.id)) options.add(option);
                        }
                        showOptions(options, ticked);
                    }));
                }));
        input.requestFocus();
    }

    /** Crunchyroll's theme makes dialog buttons black, which is unreadable here. */
    private static AlertDialog show(AlertDialog.Builder builder) {
        AlertDialog dialog = builder.show();
        for (int which : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE,
                AlertDialog.BUTTON_NEUTRAL}) {
            TextView button = dialog.getButton(which);
            if (button != null) button.setTextColor(BUTTON_COLORS);
        }
        return dialog;
    }

    private void choose(String choice) {
        start("AniList: checking\u2026");
        AniListSyncHelper.choose(seasonId, choice, showing(null));
    }
}
