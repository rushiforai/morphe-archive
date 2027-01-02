package io.github.kelsios.artistfix;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import static io.github.kelsios.artistfix.Look.createRoundedDrawable;
import static io.github.kelsios.artistfix.Look.dp;
import static io.github.kelsios.artistfix.Look.dpf;
import static io.github.kelsios.artistfix.Look.text;
import static io.github.kelsios.artistfix.Look.wrapRipple;

/** The settings of this patch: a screen of its own that opens from TIDAL's settings. */
final class ArtistSettings {

    private static final String TAG = "TidalArtistFix";
    /** More rows at once would make typing slow. */
    private static final int MOST_ARTISTS = 60;
    private static final long PROGRESS_MS = 1000L;

    private static WeakReference<ArtistSettings> shown = new WeakReference<>(null);

    private final Activity activity;
    private final Dialog dialog;
    private final Look.Palette palette;
    private final float density;
    private final TextView title;
    private final ScrollView scroll;
    private final LinearLayout content;
    private boolean listOfArtists;
    private String search = "";

    static void show(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            ArtistSettings settings = new ArtistSettings(activity);
            shown = new WeakReference<>(settings);
            settings.fill();
            settings.dialog.show();
        } catch (RuntimeException e) {
            Log.w(TAG, "Could not open the settings", e);
        }
    }

    /** After something has changed that is not part of the screen itself. Can be called from any thread. */
    static void refresh() {
        Look.MAIN.post(() -> {
            ArtistSettings settings = shown.get();
            if (settings != null && settings.dialog.isShowing()) {
                settings.fill();
            }
        });
    }

    private ArtistSettings(Activity activity) {
        this.activity = activity;
        dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar) {
            @SuppressWarnings("deprecation")
            @Override
            public void onBackPressed() {
                back();
            }
        };
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Context context = dialog.getContext();
        density = context.getResources().getDisplayMetrics().density;
        palette = new Look.Palette(context);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(palette.surfaceBase);

        LinearLayout bar = new LinearLayout(context);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout back = new FrameLayout(context);
        back.setBackground(wrapRipple(new ColorDrawable(Color.TRANSPARENT), palette.onSurface, dpf(density, 22f)));
        back.setContentDescription(text("Back", "Zurück"));
        back.addView(image(Look.icon(Look.Icon.BACK, palette.onSurface, density)),
                new FrameLayout.LayoutParams(dp(density, 22f), dp(density, 22f), Gravity.CENTER));
        back.setOnClickListener(v -> back());
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(dp(density, 44f), dp(density, 44f));
        backParams.setMarginEnd(dp(density, 6f));
        bar.addView(back, backParams);
        title = label("", 19.5f, palette.onSurface, true);
        title.setMaxLines(1);
        title.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(bar);

        scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        int width = Math.min(context.getResources().getDisplayMetrics().widthPixels, dp(density, 680f));
        scroll.addView(content, new FrameLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setInsets(bar, 0, 0);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                int bars = WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout();
                setInsets(bar, insets.getInsets(bars).top, insets.getInsets(bars | WindowInsets.Type.ime()).bottom);
            } else {
                setOldInsets(bar, insets);
            }
            return insets;
        });
        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            prepare(window);
        }
    }

    @SuppressWarnings("deprecation")
    private void setOldInsets(View bar, WindowInsets insets) {
        setInsets(bar, insets.getSystemWindowInsetTop(), insets.getSystemWindowInsetBottom());
    }

    private void setInsets(View bar, int top, int bottom) {
        bar.setPadding(dp(density, 8f), dp(density, 8f) + top, dp(density, 8f), dp(density, 6f));
        content.setPadding(dp(density, 16f), dp(density, 4f), dp(density, 16f), dp(density, 40f) + bottom);
    }

    /** Draws behind the system bars, like TIDAL itself. */
    @SuppressWarnings("deprecation")
    private void prepare(Window window) {
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        window.setBackgroundDrawable(new ColorDrawable(palette.surfaceBase));
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        window.getDecorView().setSystemUiVisibility(palette.light
                ? flags | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : flags);
    }

    private void back() {
        if (listOfArtists) {
            listOfArtists = false;
            search = "";
            fill();
            scroll.scrollTo(0, 0);
        } else {
            dialog.dismiss();
        }
    }

    private void fill() {
        int before = scroll.getScrollY();
        content.removeAllViews();
        title.setText(listOfArtists ? text("Corrected artists", "Korrigierte Künstler") : "Artist Fix");
        if (listOfArtists) {
            fillArtists();
        } else {
            fillStart();
        }
        scroll.post(() -> scroll.scrollTo(0, before));
    }

    // ---- First page ----

    private void fillStart() {
        ArtistBook book = ArtistFixInterceptor.book();
        ArtistLibrary library = ArtistFixInterceptor.library();
        if (book == null || library == null) {
            return;
        }
        List<List<ArtistBook.Entry>> corrected = book.listByArtist();
        int open = book.waiting();
        List<View> artists = new ArrayList<>();
        artists.add(link(Look.Icon.ARTIST, text("Corrected artists", "Korrigierte Künstler"),
                open > 0 ? text(open + (open == 1 ? " is" : " are") + " waiting for your choice",
                        open + (open == 1 ? " wartet" : " warten") + " auf deine Auswahl")
                        : text("See, search and change your choices", "Ansehen, suchen und Auswahl ändern"),
                String.valueOf(corrected.size()), () -> {
                    listOfArtists = true;
                    fill();
                    scroll.scrollTo(0, 0);
                }));
        artists.add(link(Look.Icon.EXPORT, text("Export choices", "Auswahl exportieren"),
                text("Saves what you chose, and these switches, as a file", "Speichert deine Auswahl und diese Schalter als Datei"),
                String.valueOf(book.choices().size()), () -> ArtistFiles.exportChoices(activity)));
        artists.add(link(Look.Icon.IMPORT, text("Import choices", "Auswahl importieren"),
                text("From such a file. Choices for other artists stay.", "Aus einer solchen Datei. Die Auswahl für andere Künstler bleibt."),
                "", () -> ArtistFiles.importChoices(activity)));
        group(content, artists);

        header(content, text("Pages", "Seiten"));
        List<View> pages = new ArrayList<>();
        pages.add(toggle(Look.Icon.REFRESH, Prefs.ENABLED, text("Correct artist pages", "Künstlerseiten korrigieren"),
                text("Hides albums by other artists of the same name and adds misfiled ones",
                        "Blendet Alben gleichnamiger Künstler aus und ergänzt falsch einsortierte"), ArtistFixInterceptor::refreshOpenPage));
        pages.add(toggle(Look.Icon.MERGE, Prefs.ONE_PROFILE, text("One profile per artist", "Ein Profil pro Künstler"),
                text("When TIDAL has several profiles for an artist, search lists only one, and every link opens it. It has the "
                                + "music of all of them. If you follow one, it is that one.",
                        "Hat TIDAL mehrere Profile für einen Künstler, zeigt die Suche nur eines, und jeder Link öffnet es. Es hat "
                                + "die Musik von allen. Wenn du einem davon folgst, ist es dieses."), null));
        pages.add(toggle(Look.Icon.HINT, Prefs.HINTS, text("Hints on the page", "Hinweise auf der Seite"),
                text("Asks when several artists share a page, and tells you what was changed",
                        "Fragt bei gemischten Seiten nach und meldet Änderungen"), null));
        pages.add(toggle(Look.Icon.DOT, Prefs.DOT, text("Dot on the artist page", "Punkt auf der Künstlerseite"),
                text("Shows the state of the correction, left of the artist's name",
                        "Zeigt links neben dem Namen, wie weit die Korrektur ist"), ArtistFixInterceptor::refreshDots));
        pages.add(legend());
        group(content, pages);

        header(content, text("Checks", "Prüfungen"));
        int followed = library.artists().size();
        List<View> checks = new ArrayList<>();
        checks.add(toggle(Look.Icon.AHEAD, Prefs.AHEAD, text("Check artists in advance", "Künstler vorab prüfen"),
                text("Those you follow and those you search for, so their pages are right at once. Looks for new releases once a "
                                + "day. Also with the screen off while TIDAL plays music.",
                        "Gefolgte und die, nach denen du suchst, damit ihre Seiten sofort stimmen. Sucht einmal am Tag nach "
                                + "Neuem. Auch bei ausgeschaltetem Bildschirm, solange TIDAL Musik spielt.")
                        + (followed == 0 ? "" : " " + text(ArtistFixInterceptor.checkedFollowed() + " of " + followed + " checked.",
                        ArtistFixInterceptor.checkedFollowed() + " von " + followed + " geprüft.")), null));
        checks.add(toggle(Look.Icon.MOBILE, Prefs.MOBILE, text("Also on mobile data", "Auch mit mobilen Daten"),
                text("On the road, checks in advance what was never checked, has gaps or is new, usually less than 1 MB per "
                                + "artist. Everything else waits for Wi-Fi. Artists you open are always checked.",
                        "Prüft unterwegs vorab, was noch nie geprüft wurde, Lücken hat oder neu ist, meist unter 1 MB pro "
                                + "Künstler. Alles andere wartet auf WLAN. Geöffnete Künstler werden immer geprüft."), null));
        LinearLayout again = link(Look.Icon.REFRESH, text("Check all artists again", "Alle Künstler neu prüfen"),
                text("If something looks wrong. Runs in the background, and your choices stay.",
                        "Falls etwas nicht stimmt. Läuft im Hintergrund, deine Auswahl bleibt erhalten."), " ", () -> checkAgain(book));
        checks.add(again);
        LinearLayout storage = link(Look.Icon.STORAGE, text("Storage", "Speicherplatz"),
                text("What the results take up on this device. Tap to delete.", "Ergebnisse auf diesem Gerät ansehen und löschen"),
                " ", () -> ArtistPicker.showStorage(activity, ArtistSettings::refresh));
        checks.add(storage);
        group(content, checks);

        header(content, text("If something goes wrong", "Falls etwas schiefgeht"));
        List<View> problems = new ArrayList<>();
        problems.add(toggle(Look.Icon.LOG, Prefs.LOG, text("Detailed log", "Ausführliches Protokoll"),
                text("Writes down what is decided and why. Only needed to find a problem. Android keeps the last lines in memory, "
                                + "so it does not fill up your storage.",
                        "Schreibt mit, was entschieden wird und warum. Nur nötig, um ein Problem zu finden. Android behält die "
                                + "letzten Zeilen im Arbeitsspeicher, der Speicherplatz wird also nicht voll."),
                () -> Trace.i("The detailed log is on")));
        problems.add(link(Look.Icon.EXPORT, text("Save log", "Protokoll speichern"),
                text("As a text file, to send along when you report a problem. It names the artists that were checked.",
                        "Als Textdatei, um sie bei einem Problem mitzuschicken. Darin stehen die Namen der geprüften Künstler."),
                "", () -> ArtistFiles.saveLog(activity)));
        group(content, problems);
        showProgress(valueOf(again), book);
        TextView size = valueOf(storage);
        new Thread(() -> {
            String used = ArtistFixInterceptor.sizeText(ArtistFixInterceptor.storedBytes());
            Look.MAIN.post(() -> size.setText(used));
        }, "TidalArtistFix-Storage").start();
    }

    private void checkAgain(ArtistBook book) {
        int total = book.size();
        String message;
        switch (ArtistFixInterceptor.recheckAll()) {
            case NOW:
                message = text("Checking " + total + " artists again in the background",
                        total + " Künstler werden jetzt im Hintergrund neu geprüft");
                break;
            case LATER:
                message = text(total + " artists will be checked again once you are on Wi-Fi without battery saver",
                        total + " Künstler werden neu geprüft, sobald WLAN da und der Energiesparmodus aus ist");
                break;
            default:
                message = text(total + " artists will be checked again when you open them",
                        total + " Künstler werden beim nächsten Öffnen neu geprüft");
                break;
        }
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
    }

    /** Counts up while the page is open: "12/40". */
    private void showProgress(TextView value, ArtistBook book) {
        int total = book.size();
        value.setText((total - ArtistFixInterceptor.toCheckAgain().size()) + "/" + total);
        value.postDelayed(() -> {
            if (value.isAttachedToWindow()) {
                showProgress(value, book);
            }
        }, PROGRESS_MS);
    }

    private View legend() {
        LinearLayout box = new LinearLayout(content.getContext());
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(density, 16f), dp(density, 10f), dp(density, 16f), dp(density, 12f));
        for (ArtistDot.State state : ArtistDot.State.values()) {
            LinearLayout line = new LinearLayout(content.getContext());
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setPadding(0, dp(density, 3f), 0, dp(density, 3f));
            LinearLayout.LayoutParams dot = new LinearLayout.LayoutParams(dp(density, 22f), dp(density, 22f));
            dot.setMarginEnd(dp(density, 14f));
            line.addView(image(ArtistDot.sample(state, density)), dot);
            line.addView(label(meaning(state), 12.5f, palette.onSurfaceVar, false));
            box.addView(line);
        }
        return box;
    }

    private static String meaning(ArtistDot.State state) {
        switch (state) {
            case CHECKING:
                return text("Pulsing: being checked right now", "Pulsiert: wird gerade geprüft");
            case CORRECTED:
                return text("Corrected", "Korrigiert");
            case UNCHANGED:
                return text("Checked, shown the way TIDAL has it", "Geprüft, so wie TIDAL sie zeigt");
            case CHOICE:
                return text("Several artists, you need to choose", "Mehrere Künstler, du musst auswählen");
            default:
                return text("Could not be checked, tries again later", "Prüfung nicht möglich, später erneut");
        }
    }

    // ---- List of artists ----

    private void fillArtists() {
        ArtistBook book = ArtistFixInterceptor.book();
        if (book == null) {
            return;
        }
        EditText input = new EditText(content.getContext());
        input.setText(search);
        input.setHint(text("Search artists", "Künstler suchen"));
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setTextColor(palette.onSurface);
        input.setHintTextColor(Look.withAlpha(palette.onSurfaceVar, 0x90));
        input.setPadding(dp(density, 14f), dp(density, 10f), dp(density, 14f), dp(density, 10f));
        input.setBackground(createRoundedDrawable(palette.surfaceHigh, dpf(density, 14f)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(density, 48f));
        params.bottomMargin = dp(density, 10f);
        content.addView(input, params);
        LinearLayout results = new LinearLayout(content.getContext());
        results.setOrientation(LinearLayout.VERTICAL);
        content.addView(results);
        showArtists(results, book);
        Runnable refresh = () -> showArtists(results, book);
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable typed) {
                search = typed.toString();
                results.removeCallbacks(refresh);
                results.postDelayed(refresh, 120L);
            }
        });
    }

    private void showArtists(LinearLayout target, ArtistBook book) {
        target.removeAllViews();
        List<View> open = new ArrayList<>();
        List<View> corrected = new ArrayList<>();
        int found = 0;
        Runnable changed = () -> showArtists(target, book);
        for (List<ArtistBook.Entry> profiles : book.listByArtist()) {
            ArtistBook.Entry entry = profiles.get(0);
            if (!ArtistBook.matches(entry.name, search) || ++found > MOST_ARTISTS) {
                continue;
            }
            boolean mixed = entry.state == ArtistBook.State.MIXED;
            boolean several = profiles.size() > 1;
            (mixed ? open : corrected).add(link(Look.Icon.ARTIST, entry.name, mixed ? "" : entry.top,
                    mixed ? text("Choose", "Auswählen") : several ? profiles.size() + text(" profiles", " Profile") : summary(entry),
                    several ? () -> ArtistPicker.showProfiles(activity, profiles, changed)
                            : () -> ArtistPicker.show(activity, entry.artistId, changed)));
        }
        if (!open.isEmpty()) {
            header(target, text("Several artists on one page", "Mehrere Künstler auf einer Seite"));
            group(target, open);
        }
        if (!corrected.isEmpty()) {
            header(target, text("Corrected (− hidden, + added)", "Korrigiert (− ausgeblendet, + ergänzt)"));
            group(target, corrected);
        }
        if (found == 0) {
            header(target, search.trim().isEmpty() ? text("Nothing corrected yet", "Noch nichts korrigiert") : text("No match", "Kein Treffer"));
        } else if (found > MOST_ARTISTS) {
            header(target, text((found - MOST_ARTISTS) + " more, use the search", (found - MOST_ARTISTS) + " weitere, bitte suchen"));
        }
    }

    private static String summary(ArtistBook.Entry entry) {
        if (entry.state == ArtistBook.State.FINE) {
            return entry.choice != null && !entry.complete ? text("Being completed", "Wird ergänzt") : text("Everyone shown", "Alle sichtbar");
        }
        if (entry.hidden == 0 && entry.added == 0) {
            return text("Songs added", "Titel ergänzt");
        }
        return (entry.hidden > 0 ? "−" + entry.hidden : "") + (entry.hidden > 0 && entry.added > 0 ? "  " : "")
                + (entry.added > 0 ? "+" + entry.added : "");
    }

    // ---- Rows ----

    private void header(LinearLayout target, String words) {
        TextView view = label(words, 13f, palette.onSurfaceVar, true);
        view.setPadding(dp(density, 6f), dp(density, 8f), dp(density, 6f), dp(density, 7f));
        target.addView(view);
    }

    private void group(LinearLayout target, List<View> rows) {
        for (int i = 0; i < rows.size(); i++) {
            View row = rows.get(i);
            boolean last = i == rows.size() - 1;
            row.setBackground(Look.groupRow(palette, density, i == 0, last, row.isClickable()));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = dp(density, last ? 14f : 2f);
            target.addView(row, params);
        }
    }

    private LinearLayout row(Look.Icon icon, String words, String details) {
        LinearLayout row = new LinearLayout(content.getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setPadding(dp(density, 16f), dp(density, 13f), dp(density, 14f), dp(density, 13f));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(density, 22f), dp(density, 22f));
        iconParams.setMarginEnd(dp(density, 14f));
        row.addView(image(Look.icon(icon, palette.onSurfaceVar, density)), iconParams);
        LinearLayout texts = new LinearLayout(content.getContext());
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(label(words, 15f, palette.onSurface, false));
        if (!details.isEmpty()) {
            TextView more = label(details, 12.2f, palette.onSurfaceVar, false);
            more.setPadding(0, dp(density, 2f), dp(density, 8f), 0);
            texts.addView(more);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    private LinearLayout link(Look.Icon icon, String words, String details, String value, Runnable onClick) {
        LinearLayout row = row(icon, words, details);
        TextView end = label(value, 13f, palette.onSurfaceVar, false);
        end.setMaxLines(1);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(dp(density, 8f));
        params.setMarginEnd(dp(density, 4f));
        row.addView(end, params);
        row.addView(image(Look.icon(Look.Icon.NEXT, Look.withAlpha(palette.onSurfaceVar, 0xB0), density)),
                new LinearLayout.LayoutParams(dp(density, 18f), dp(density, 18f)));
        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            onClick.run();
        });
        return row;
    }

    private static TextView valueOf(LinearLayout link) {
        return (TextView) link.getChildAt(2);
    }

    private View toggle(Look.Icon icon, String key, String words, String details, Runnable onChanged) {
        LinearLayout row = row(icon, words, details);
        Look.Switch view = new Look.Switch(content.getContext(), palette, density, Prefs.isOn(key));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(density, 52f), dp(density, 32f));
        params.setMarginStart(dp(density, 8f));
        row.addView(view, params);
        describe(row, words, Prefs.isOn(key));
        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            boolean on = !Prefs.isOn(key);
            Prefs.set(key, on);
            view.setChecked(on, true);
            describe(row, words, on);
            if (onChanged != null) {
                onChanged.run();
            }
        });
        return row;
    }

    private static void describe(View row, String words, boolean on) {
        row.setContentDescription(words + ", " + (on ? text("on", "an") : text("off", "aus")));
    }

    private ImageView image(Drawable drawable) {
        ImageView view = new ImageView(dialog.getContext());
        view.setImageDrawable(drawable);
        return view;
    }

    private TextView label(String words, float size, int color, boolean bold) {
        TextView view = new TextView(dialog.getContext());
        view.setText(words);
        view.setTextColor(color);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTypeface(bold ? Typeface.create("sans-serif-medium", Typeface.BOLD) : Typeface.create("sans-serif", Typeface.NORMAL));
        return view;
    }
}
