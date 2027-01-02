package io.github.kelsios.artistfix;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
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
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static io.github.kelsios.artistfix.Look.createRoundedDrawable;
import static io.github.kelsios.artistfix.Look.dp;
import static io.github.kelsios.artistfix.Look.dpf;
import static io.github.kelsios.artistfix.Look.text;
import static io.github.kelsios.artistfix.Look.wrapRipple;

/**
 * Asks which artist is meant when TIDAL files several under one profile. A small bar offers the
 * question; the picker then shows covers and titles, because the names are all the same.
 */
public final class ArtistPicker {

    private static final String TAG = "TidalArtistFix";
    private static final long BAR_MS = 9_000L;
    private static final int COVERS = 3;
    private static final int TITLES = 4;
    /** More lines at once would make typing slow. */
    private static final int SONGS_SHOWN = 60;

    private static WeakReference<View> shownBar = new WeakReference<>(null);
    /** Created when the picker opens for the first time. */
    private static ExecutorService loader;

    private ArtistPicker() {
    }

    // ---- Bar ----

    static void offerChoice(String artistId, String name) {
        bar(text("Several artists called " + name + " share this page",
                        "Mehrere Künstler namens " + name + " teilen sich diese Seite"),
                text("Choose", "Auswählen"),
                activity -> show(activity, artistId, null));
    }

    /** After the page has been corrected. Usually it has refreshed itself already. */
    static void tellCorrected(ArtistFinding finding, ArtistScreen.Outcome outcome) {
        if (outcome == ArtistScreen.Outcome.NOT_IN_FRONT) {
            return;
        }
        String id = finding.artistId;
        if (outcome == ArtistScreen.Outcome.FAILED) {
            bar(text(finding.name + ": corrected. Leave the page and come back to see it.",
                    finding.name + ": korrigiert. Verlasse die Seite kurz, um es zu sehen."), null, null);
            return;
        }
        List<String> parts = new ArrayList<>();
        if (finding.fromLibrary) {
            parts.add(text("showing the one from your library", "zeige den aus deiner Sammlung"));
        } else if (finding.hidden() > 0) {
            parts.add(finding.hidden() + text(" by others hidden", " von anderen ausgeblendet"));
        }
        if (finding.added() > 0) {
            parts.add(finding.added() + text(" missing added", " fehlende ergänzt"));
        }
        if (finding.addedSongs() > 0 && finding.added() == 0) {
            parts.add(finding.addedSongs() + text(" songs added to the credits", " Titel zu den Mitwirkungen ergänzt"));
        }
        boolean choosable = finding.groups.size() > 1 || finding.added() > 0 || finding.addedSongs() > 0;
        bar(finding.name + ": " + (parts.isEmpty() ? text("updated", "aktualisiert") : TextUtils.join(", ", parts)),
                choosable ? text("Change", "Ändern") : null,
                choosable ? activity -> show(activity, id, null) : null);
    }

    private interface OnActivity {
        void run(Activity activity);
    }

    private static void bar(String message, String action, OnActivity onAction) {
        if (!Prefs.isOn(Prefs.HINTS)) {
            return;
        }
        Look.MAIN.post(() -> {
            try {
                Activity activity = ArtistScreen.activity();
                if (activity != null) {
                    showBar(activity, message, action, onAction);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Could not show the hint", t);
            }
        });
    }

    private static void showBar(Activity activity, String message, String action, OnActivity onAction) {
        remove(shownBar.get());
        float density = activity.getResources().getDisplayMetrics().density;
        Look.Palette palette = new Look.Palette(activity);

        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(density, 18f), dp(density, 10f), dp(density, 10f), dp(density, 10f));
        bar.setBackground(createRoundedDrawable(palette.surfaceHighest, dpf(density, 22f)));
        bar.setElevation(dpf(density, 6f));
        bar.setClickable(true);
        TextView label = label(activity, message, 13.5f, palette.onSurface, false);
        label.setMaxLines(2);
        bar.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (action == null) {
            bar.setMinimumHeight(dp(density, 52f));
            bar.setOnClickListener(v -> remove(bar));
        } else {
            TextView button = button(activity, density, action, palette.primary, palette.onPrimary);
            LinearLayout.LayoutParams buttonLp = wrap();
            buttonLp.setMarginStart(dp(density, 12f));
            bar.addView(button, buttonLp);
            button.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                remove(bar);
                onAction.run(activity);
            });
        }

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        // Above the mini player and the navigation bar.
        lp.setMargins(dp(density, 14f), 0, dp(density, 14f), dp(density, 176f));
        ((ViewGroup) activity.getWindow().getDecorView()).addView(bar, lp);
        shownBar = new WeakReference<>(bar);
        bar.setAlpha(0f);
        bar.setTranslationY(dpf(density, 16f));
        bar.animate().alpha(1f).translationY(0f).setDuration(180L).start();
        Look.MAIN.postDelayed(() -> remove(bar), BAR_MS);
    }

    private static void remove(View bar) {
        if (bar != null && bar.getParent() instanceof ViewGroup) {
            ((ViewGroup) bar.getParent()).removeView(bar);
        }
    }

    // ---- Picker ----

    /**
     * @param onChanged runs after a choice was saved, or null
     */
    public static void show(Activity activity, String artistId, Runnable onChanged) {
        ArtistBook book = ArtistFixInterceptor.book();
        if (book == null) {
            return;
        }
        loader().execute(() -> {
            ArtistFinding finding = book.finding(artistId);
            Look.MAIN.post(() -> {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    if (finding == null || finding.groups.isEmpty()) {
                        ArtistBook.Entry entry = book.entry(artistId);
                        Toast.makeText(activity, entry != null && entry.choice != null
                                ? text("Your choice is kept, and the artist is being checked",
                                "Deine Auswahl ist gespeichert, der Künstler wird noch geprüft")
                                : text("There is nothing to choose on this page",
                                "Auf dieser Seite gibt es nichts auszuwählen"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    showPicker(activity, book, finding, onChanged);
                } catch (Throwable t) {
                    Log.w(TAG, "Could not show the picker", t);
                }
            });
        });
    }

    /** For an artist with several profiles: which of them to change. */
    public static void showProfiles(Activity activity, List<ArtistBook.Entry> profiles, Runnable onChanged) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Context ctx = dialog.getContext();
        float density = ctx.getResources().getDisplayMetrics().density;
        Look.Palette palette = new Look.Palette(ctx);
        String home = ArtistFixInterceptor.homeOf(profiles.get(0).artistId);
        LinearLayout box = box(ctx, density, palette, profiles.get(0).name, text(
                "TIDAL has " + profiles.size() + " profiles for this artist. One of them has the music of all and opens "
                        + "for every link.",
                "TIDAL hat " + profiles.size() + " Profile für diesen Künstler. Eines hat die Musik von allen und öffnet "
                        + "sich für jeden Link."));
        for (ArtistBook.Entry profile : profiles) {
            LinearLayout row = card(ctx, density, palette);
            row.addView(label(ctx, text("Profile ", "Profil ") + profile.artistId
                    + (profile.artistId.equals(home) ? text(" (opens for all)", " (öffnet sich für alle)") : ""), 15f, palette.onSurface, true));
            row.addView(label(ctx, text(profile.hidden + " hidden, " + profile.added + " added",
                    profile.hidden + " ausgeblendet, " + profile.added + " ergänzt"), 12.5f, palette.onSurfaceVar, false));
            row.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                dialog.dismiss();
                show(activity, profile.artistId, onChanged);
            });
            box.addView(row, rowParams(density));
        }
        open(dialog, box, density);
    }

    /** Deletes stored results after asking which. */
    public static void showStorage(Activity activity, Runnable onChanged) {
        loader().execute(() -> {
            String used = storageText();
            Look.MAIN.post(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    showStorage(activity, used, onChanged);
                }
            });
        });
    }

    /** For example "1,043 KB for 35 artists. Most of it: Armin van Buuren 182 KB, …". */
    private static String storageText() {
        ArtistBook book = ArtistFixInterceptor.book();
        List<Map.Entry<String, Long>> sizes = book == null ? new ArrayList<>() : book.sizes();
        StringBuilder out = new StringBuilder(ArtistFixInterceptor.sizeText(ArtistFixInterceptor.storedBytes()))
                .append(text(" for ", " für ")).append(book == null ? 0 : book.size()).append(text(" artists", " Künstler"));
        for (int i = 0; i < Math.min(4, sizes.size()); i++) {
            out.append(i == 0 ? text(". Most of it: ", ". Am meisten: ") : ", ")
                    .append(sizes.get(i).getKey()).append(' ').append(ArtistFixInterceptor.sizeText(sizes.get(i).getValue()));
        }
        return out.append(text(". A new check replaces an artist's old results, so this only grows with new artists.",
                ". Eine neue Prüfung ersetzt die alten Ergebnisse, daher wächst das nur mit neuen Künstlern.")).toString();
    }

    private static void showStorage(Activity activity, String used, Runnable onChanged) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Context ctx = dialog.getContext();
        float density = ctx.getResources().getDisplayMetrics().density;
        Look.Palette palette = new Look.Palette(ctx);
        LinearLayout box = box(ctx, density, palette, text("Delete stored results?", "Gespeicherte Ergebnisse löschen?"),
                used + "\n\n" + text("Artists are checked again when you open them, and the ones you follow also by themselves.",
                        "Künstler werden beim Öffnen neu geprüft, gefolgte auch von selbst."));
        String[][] options = {
                {text("Delete results", "Ergebnisse löschen"),
                        text("Keeps what you chose for artists and releases", "Deine Auswahl bleibt erhalten")},
                {text("Delete everything", "Alles löschen"),
                        text("Also your choices. This cannot be undone.",
                                "Auch deine Auswahl. Das lässt sich nicht rückgängig machen.")},
        };
        for (int i = 0; i < options.length; i++) {
            boolean everything = i == 1;
            LinearLayout row = card(ctx, density, palette);
            row.addView(label(ctx, options[i][0], 15f, palette.onSurface, true));
            row.addView(label(ctx, options[i][1], 12.5f, palette.onSurfaceVar, false));
            row.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                dialog.dismiss();
                loader().execute(() -> {
                    ArtistFixInterceptor.deleteStored(everything);
                    Look.MAIN.post(onChanged);
                });
            });
            box.addView(row, rowParams(density));
        }
        open(dialog, box, density);
    }

    private static LinearLayout box(Context ctx, float density, Look.Palette palette, String title, String hint) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(density, 16f), dp(density, 20f), dp(density, 16f), dp(density, 16f));
        box.setBackground(createRoundedDrawable(palette.surfaceContainer, dpf(density, 28f)));
        TextView titleView = label(ctx, title, 20f, palette.onSurface, true);
        titleView.setPadding(dp(density, 6f), 0, 0, 0);
        box.addView(titleView);
        TextView hintView = label(ctx, hint, 13f, palette.onSurfaceVar, false);
        hintView.setPadding(dp(density, 6f), dp(density, 6f), dp(density, 6f), dp(density, 14f));
        box.addView(hintView);
        return box;
    }

    private static LinearLayout card(Context ctx, float density, Look.Palette palette) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(density, 14f), dp(density, 14f), dp(density, 14f), dp(density, 14f));
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(wrapRipple(createRoundedDrawable(palette.surfaceHigh, dpf(density, 20f)),
                palette.primary, dpf(density, 20f)));
        return card;
    }

    private static void open(Dialog dialog, View content, float density) {
        dialog.setContentView(content);
        dialog.setCanceledOnTouchOutside(true);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = content.getResources().getDisplayMetrics().widthPixels - dp(density, 24f);
            window.setLayout(Math.min(width, dp(density, 480f)), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static void showPicker(Activity activity, ArtistBook book, ArtistFinding finding, Runnable onChanged) {
        ArtistBook.Entry entry = book.entry(finding.artistId);
        boolean open = entry != null && entry.state == ArtistBook.State.MIXED;
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Context ctx = dialog.getContext();
        float density = ctx.getResources().getDisplayMetrics().density;
        Look.Palette palette = new Look.Palette(ctx);

        LinearLayout box = box(ctx, density, palette, finding.groups.size() < 2 ? finding.name
                : text("Which " + finding.name + "?", "Welcher Künstler: " + finding.name + "?"), open
                ? text("TIDAL puts these artists on one page. Turn on the one you mean, or several if they are the same.",
                        "TIDAL führt diese Künstler auf einer Seite. Schalte den gemeinten ein, oder mehrere, "
                                + "wenn sie derselbe sind.")
                : text("Only what is turned on appears on the page. Tap a number of releases to choose them one by one.",
                        "Nur Eingeschaltetes erscheint auf der Seite. Tippe auf die Anzahl, um einzeln auszuwählen."));

        List<ArtistFinding.Group> groups = new ArrayList<>(finding.groups);
        groups.sort((a, b) -> {
            if (a.elsewhere != b.elsewhere) {
                // Known to the user from another profile, so most likely the one who is meant.
                return a.elsewhere ? -1 : 1;
            }
            boolean lastA = ArtistFinding.isUnknown(a.key);
            boolean lastB = ArtistFinding.isUnknown(b.key);
            return lastA != lastB ? (lastA ? 1 : -1) : Double.compare(fame(b), fame(a));
        });
        Set<String> chosen = new LinkedHashSet<>();
        Set<String> shownReleases = new LinkedHashSet<>(finding.shownReleases);
        Set<String> hiddenReleases = new LinkedHashSet<>(finding.hiddenReleases);
        TextView apply = button(ctx, density, text("Show selected", "Auswahl zeigen"), palette.primary, palette.onPrimary);
        apply.setEnabled(false);
        apply.setAlpha(0.4f);

        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        for (ArtistFinding.Group group : groups) {
            boolean on = !open && group.shown;
            if (on) {
                chosen.add(group.key);
            }
            Runnable changed = () -> {
                boolean any = !chosen.isEmpty() || !shownReleases.isEmpty();
                apply.setEnabled(any);
                apply.setAlpha(any ? 1f : 0.4f);
            };
            list.addView(row(ctx, density, palette, group, on, now -> {
                if (now) {
                    chosen.add(group.key);
                } else {
                    chosen.remove(group.key);
                }
                // The switch for all of them starts afresh.
                for (Map<String, Object> release : group.releases) {
                    shownReleases.remove(ArtistPage.id(release));
                    hiddenReleases.remove(ArtistPage.id(release));
                }
                changed.run();
            }, releases -> addReleases(ctx, density, palette, releases, group.releases,
                    () -> chosen.contains(group.key), shownReleases, hiddenReleases, changed)), rowParams(density));
        }
        Set<String> shownSongs = new LinkedHashSet<>(finding.shownSongs);
        Set<String> hiddenSongs = new LinkedHashSet<>(finding.hiddenSongs);
        Runnable changed = () -> {
            apply.setEnabled(true);
            apply.setAlpha(1f);
        };
        if (!open && !(finding.addedReleases().isEmpty() && finding.releasesLeftOut.isEmpty())) {
            list.addView(others(activity, ctx, density, palette, finding.name,
                    text("Releases on other profiles", "Veröffentlichungen auf anderen Profilen"),
                    text("Everything that TIDAL has under other profiles of this name. What may be somebody else's is "
                                    + "left out until you check it.",
                            "Alles, was TIDAL unter anderen Profilen dieses Namens führt. Was von jemand anderem sein "
                                    + "könnte, fehlt, bis du es ankreuzt."),
                    text("Search releases and artists", "Veröffentlichungen und Künstler suchen"),
                    releasesOf(finding), shownReleases, hiddenReleases, changed), rowParams(density));
        }
        if (!open && !(finding.credits.isEmpty() && finding.leftOut.isEmpty())) {
            list.addView(others(activity, ctx, density, palette, finding.name,
                    text("Songs with other artists", "Titel mit anderen Künstlern"),
                    text("Songs that TIDAL files under other profiles of this name. What may be somebody else's is left "
                                    + "out until you check it.",
                            "Titel, die TIDAL unter anderen Profilen dieses Namens führt. Was von jemand anderem sein "
                                    + "könnte, fehlt, bis du es ankreuzt."),
                    text("Search songs and artists", "Titel und Künstler suchen"),
                    songsOf(finding), shownSongs, hiddenSongs, changed), rowParams(density));
        }
        box.addView(scrolling(ctx, list, 0.58f));

        LinearLayout buttons = new LinearLayout(ctx);
        buttons.setGravity(Gravity.END);
        buttons.setPadding(0, dp(density, 14f), 0, 0);
        TextView all = button(ctx, density, text("Show everyone", "Alle zeigen"), palette.surfaceHigh, palette.onSurface);
        buttons.addView(all);
        LinearLayout.LayoutParams applyLp = wrap();
        applyLp.setMarginStart(dp(density, 8f));
        buttons.addView(apply, applyLp);
        box.addView(buttons);

        all.setOnClickListener(v -> {
            Set<String> everyone = new LinkedHashSet<>();
            for (ArtistFinding.Group group : groups) {
                if (!group.elsewhere) {
                    everyone.add(group.key);
                }
            }
            dialog.dismiss();
            save(activity, book, finding.artistId, everyone, new LinkedHashSet<>(), new LinkedHashSet<>(),
                    new LinkedHashSet<>(), new LinkedHashSet<>(), onChanged);
        });
        apply.setOnClickListener(v -> {
            dialog.dismiss();
            save(activity, book, finding.artistId, chosen, shownReleases, hiddenReleases, shownSongs, hiddenSongs, onChanged);
        });

        open(dialog, box, density);
    }

    /** As high as its content, but not more than a share of the screen. */
    private static ScrollView scrolling(Context ctx, View content, float most) {
        ScrollView scroll = new ScrollView(ctx) {
            @Override
            protected void onMeasure(int width, int height) {
                int pixels = (int) (getResources().getDisplayMetrics().heightPixels * most);
                super.onMeasure(width, MeasureSpec.makeMeasureSpec(pixels, MeasureSpec.AT_MOST));
            }
        };
        scroll.setVerticalScrollBarEnabled(true);
        scroll.addView(content);
        return scroll;
    }

    private static String countOf(List<Choosable> all, Set<String> shown, Set<String> hidden) {
        int on = 0;
        for (Choosable one : all) {
            on += one.isOn(shown, hidden) ? 1 : 0;
        }
        int off = all.size() - on;
        return on + text(" added", " ergänzt") + (off > 0 ? ", " + off + text(" left out", " weggelassen") : "");
    }

    /** A song or release that the user can add or remove. */
    private static final class Choosable {
        final String id;
        final String text;
        /** Whether it is on the profile without the user's doing. */
        final boolean normally;
        final boolean onProfile;

        Choosable(String id, String title, String details, boolean normally, boolean onProfile) {
            this.id = id;
            text = title + (details.isEmpty() ? "" : " · " + details);
            this.normally = normally;
            this.onProfile = onProfile;
        }

        boolean isOn(Set<String> shown, Set<String> hidden) {
            return shown.contains(id) || normally && !hidden.contains(id);
        }
    }

    private static List<Choosable> songsOf(ArtistFinding finding) {
        List<Choosable> out = new ArrayList<>();
        for (Map<String, Object> song : finding.credits) {
            String id = ArtistPage.id(song);
            // Something that is only there because the user added it goes back to where it was.
            out.add(new Choosable(id, ArtistPage.text(song, "title"), artistsOf(song), !finding.shownSongs.contains(id), true));
        }
        for (Map<String, Object> song : finding.leftOut) {
            out.add(new Choosable(Json.str(song, "id", ""), Json.str(song, "title", ""), Json.str(song, "by", ""), false, false));
        }
        return out;
    }

    private static List<Choosable> releasesOf(ArtistFinding finding) {
        List<Choosable> out = new ArrayList<>();
        for (boolean added : new boolean[]{true, false}) {
            for (Map<String, Object> release : added ? finding.addedReleases() : finding.releasesLeftOut) {
                String id = ArtistPage.id(release);
                int year = ArtistAlbumMatcher.year(ArtistPage.text(release, "releaseDate"));
                String by = artistsOf(release);
                out.add(new Choosable(id, ArtistPage.text(release, "title"),
                        (year > 0 ? year + (by.isEmpty() ? "" : " · ") : "") + by, added && !finding.shownReleases.contains(id), added));
            }
        }
        return out;
    }

    /** A card that opens the list of what other profiles have. */
    private static View others(Activity activity, Context ctx, float density, Look.Palette palette, String artist,
                               String title, String about, String hint, List<Choosable> all,
                               Set<String> shown, Set<String> hidden, Runnable onChanged) {
        LinearLayout card = card(ctx, density, palette);
        card.addView(label(ctx, title, 15f, palette.onSurface, true));
        TextView count = label(ctx, countOf(all, shown, hidden), 12.5f, palette.onSurfaceVar, false);
        count.setPadding(0, dp(density, 3f), 0, 0);
        card.addView(count);
        TextView look = label(ctx, text("Search, add or remove", "Suchen, ergänzen oder entfernen") + " ▸",
                12.5f, palette.primary, false);
        look.setPadding(0, dp(density, 6f), 0, 0);
        card.addView(look);
        card.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            showOthers(activity, artist, about, hint, all, shown, hidden, () -> {
                count.setText(countOf(all, shown, hidden));
                onChanged.run();
            });
        });
        return card;
    }

    /** Looks through what was added from other profiles, and through what was not. */
    private static void showOthers(Activity activity, String artist, String about, String hint, List<Choosable> all,
                                   Set<String> shown, Set<String> hidden, Runnable onChanged) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Context ctx = dialog.getContext();
        float density = ctx.getResources().getDisplayMetrics().density;
        Look.Palette palette = new Look.Palette(ctx);
        LinearLayout box = box(ctx, density, palette, artist, about);
        EditText search = new EditText(ctx);
        search.setSingleLine(true);
        search.setHint(hint);
        search.setHintTextColor(palette.onSurfaceVar);
        search.setTextColor(palette.onSurface);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setBackground(createRoundedDrawable(palette.surfaceHighest, dpf(density, 16f)));
        search.setPadding(dp(density, 14f), dp(density, 10f), dp(density, 14f), dp(density, 10f));
        box.addView(search, rowParams(density));
        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        Runnable fill = () -> addOthers(ctx, density, palette, list, all, search.getText().toString(), shown, hidden, onChanged);
        fill.run();
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                fill.run();
            }
        });
        box.addView(scrolling(ctx, list, 0.5f));
        LinearLayout buttons = new LinearLayout(ctx);
        buttons.setGravity(Gravity.END);
        buttons.setPadding(0, dp(density, 14f), 0, 0);
        TextView done = button(ctx, density, text("Done", "Fertig"), palette.primary, palette.onPrimary);
        done.setOnClickListener(v -> dialog.dismiss());
        buttons.addView(done);
        box.addView(buttons);
        open(dialog, box, density);
    }

    private static void addOthers(Context ctx, float density, Look.Palette palette, LinearLayout target, List<Choosable> all,
                                  String search, Set<String> shown, Set<String> hidden, Runnable onChanged) {
        target.removeAllViews();
        int found = 0;
        for (boolean onProfile : new boolean[]{true, false}) {
            boolean first = true;
            for (Choosable one : all) {
                if (one.onProfile != onProfile || !ArtistBook.matches(one.text, search) || ++found > SONGS_SHOWN) {
                    continue;
                }
                if (first) {
                    TextView head = label(ctx, onProfile ? text("On the profile", "Auf dem Profil")
                            : text("Left out", "Weggelassen"), 12.5f, palette.primary, true);
                    head.setPadding(0, dp(density, 8f), 0, dp(density, 2f));
                    target.addView(head);
                    first = false;
                }
                CheckBox line = line(ctx, density, palette, one.text);
                line.setChecked(one.isOn(shown, hidden));
                line.setOnCheckedChangeListener((view, on) -> {
                    shown.remove(one.id);
                    hidden.remove(one.id);
                    if (on != one.normally) {
                        (on ? shown : hidden).add(one.id);
                    }
                    onChanged.run();
                });
                target.addView(line);
            }
        }
        if (found == 0 || found > SONGS_SHOWN) {
            TextView more = label(ctx, found == 0 ? text("No match", "Kein Treffer")
                    : (found - SONGS_SHOWN) + text(" more, use the search", " weitere, bitte suchen"), 12.5f, palette.onSurfaceVar, false);
            more.setPadding(0, dp(density, 8f), 0, dp(density, 4f));
            target.addView(more);
        }
    }

    private static String artistsOf(Map<String, Object> track) {
        List<String> out = new ArrayList<>();
        List<Object> artists = Json.arr(ArtistPage.data(track), "artists");
        for (Object artist : artists == null ? new ArrayList<>() : artists) {
            out.add(Json.str(ArtistAlbumMatcher.asMap(artist), "name", ""));
        }
        return TextUtils.join(", ", out);
    }

    private static CheckBox line(Context ctx, float density, Look.Palette palette, String text) {
        CheckBox line = new CheckBox(ctx);
        line.setText(text);
        line.setTextColor(palette.onSurface);
        line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        line.setButtonTintList(ColorStateList.valueOf(palette.primary));
        line.setPadding(dp(density, 8f), dp(density, 6f), 0, dp(density, 6f));
        return line;
    }

    private interface OnSwitch {
        void set(boolean on);
    }

    private interface IsOn {
        boolean get();
    }

    private interface Fill {
        void into(LinearLayout releases);
    }

    private static String countOf(int releases) {
        return releases + (releases == 1 ? text(" release", " Veröffentlichung") : text(" releases", " Veröffentlichungen"));
    }

    /** "12 releases ▾", which shows and hides the list. */
    private static TextView expander(
            Context ctx, float density, Look.Palette palette, String text, LinearLayout list, Fill fill) {
        TextView view = label(ctx, text + " ▾", 12.5f, palette.primary, false);
        view.setPadding(0, dp(density, 6f), dp(density, 20f), dp(density, 6f));
        list.setVisibility(View.GONE);
        view.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            boolean show = list.getVisibility() != View.VISIBLE;
            if (show) {
                fill.into(list);
            }
            list.setVisibility(show ? View.VISIBLE : View.GONE);
            view.setText(text + (show ? " ▴" : " ▾"));
        });
        return view;
    }

    /** One line with a check mark per release. Only what differs from the artist's switch is remembered. */
    private static void addReleases(Context ctx, float density, Look.Palette palette, LinearLayout target,
                                    List<Map<String, Object>> releases, IsOn artist,
                                    Set<String> shown, Set<String> hidden, Runnable onChanged) {
        target.removeAllViews();
        for (Map<String, Object> release : releases) {
            String id = ArtistPage.id(release);
            int year = ArtistAlbumMatcher.year(ArtistPage.text(release, "releaseDate"));
            CheckBox line = line(ctx, density, palette, ArtistPage.text(release, "title") + (year > 0 ? " · " + year : ""));
            line.setChecked(shown.contains(id) || artist.get() && !hidden.contains(id));
            line.setOnCheckedChangeListener((view, on) -> {
                shown.remove(id);
                hidden.remove(id);
                if (on != artist.get()) {
                    (on ? shown : hidden).add(id);
                }
                onChanged.run();
            });
            target.addView(line);
        }
    }

    private static View row(Context ctx, float density, Look.Palette palette, ArtistFinding.Group group,
                            boolean initial, OnSwitch onSwitch, Fill releasesList) {
        LinearLayout row = card(ctx, density, palette);
        List<Map<String, Object>> examples = group.elsewhere ? group.examples : group.releases;

        LinearLayout top = new LinearLayout(ctx);
        top.setGravity(Gravity.CENTER_VERTICAL);
        Set<String> covers = new LinkedHashSet<>();
        Set<String> titles = new LinkedHashSet<>();
        TreeSet<Integer> years = new TreeSet<>();
        for (Map<String, Object> release : examples) {
            // Most popular first; quality versions share title and cover.
            if (titles.add(ArtistPage.text(release, "title")) && covers.size() < COVERS) {
                covers.add(ArtistPage.text(release, "cover"));
            }
            int year = ArtistAlbumMatcher.year(ArtistPage.text(release, "releaseDate"));
            if (year > 0) {
                years.add(year);
            }
        }
        for (String cover : covers) {
            ImageView image = new ImageView(ctx);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setBackground(createRoundedDrawable(palette.surfaceHighest, dpf(density, 10f)));
            image.setClipToOutline(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(density, 60f), dp(density, 60f));
            lp.setMarginEnd(dp(density, 6f));
            top.addView(image, lp);
            loadCover(image, cover);
        }
        top.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));
        boolean[] on = {initial};
        Look.Switch toggle = new Look.Switch(ctx, palette, density, initial);
        toggle.setClickable(false);
        top.addView(toggle, new LinearLayout.LayoutParams(dp(density, 52f), dp(density, 32f)));
        row.addView(top);

        List<String> first = new ArrayList<>(titles).subList(0, Math.min(TITLES, titles.size()));
        TextView names = label(ctx, TextUtils.join(" · ", first), 15f, palette.onSurface, true);
        names.setMaxLines(2);
        names.setEllipsize(TextUtils.TruncateAt.END);
        names.setPadding(0, dp(density, 10f), 0, 0);
        row.addView(names);

        List<String> facts = new ArrayList<>();
        if (ArtistFinding.UNCLEAR.equals(group.key)) {
            facts.add(text("Artist unknown", "Künstler unbekannt"));
        } else if (ArtistFinding.UNLIKELY.equals(group.key)) {
            facts.add(text("Probably someone else", "Wahrscheinlich jemand anderes"));
        } else if (!group.genre.isEmpty()) {
            facts.add(group.genre);
        }
        if (group.elsewhere) {
            facts.add(text("From another TIDAL profile of this name", "Von einem anderen TIDAL-Profil dieses Namens"));
        }
        if (!years.isEmpty()) {
            facts.add(years.first().equals(years.last()) ? "" + years.first() : years.first() + "–" + years.last());
        }
        TextView info = label(ctx, TextUtils.join(" · ", facts), 12.5f, palette.onSurfaceVar, false);
        info.setPadding(0, dp(density, 3f), 0, 0);
        row.addView(info);
        LinearLayout releases = new LinearLayout(ctx);
        releases.setOrientation(LinearLayout.VERTICAL);
        releases.setVisibility(View.GONE);
        if (!group.elsewhere) {
            row.addView(expander(ctx, density, palette, countOf(group.releases.size()), releases, releasesList));
            row.addView(releases);
        }

        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            on[0] = !on[0];
            toggle.setChecked(on[0], true);
            onSwitch.set(on[0]);
            if (releases.getVisibility() == View.VISIBLE) {
                releasesList.into(releases);
            }
        });
        return row;
    }

    private static double fame(ArtistFinding.Group group) {
        List<Map<String, Object>> releases = group.elsewhere ? group.examples : group.releases;
        return releases.isEmpty() ? 0 : ArtistPage.popularity(releases.get(0));
    }

    private static void save(Activity activity, ArtistBook book, String artistId, Set<String> keys,
                             Set<String> shownReleases, Set<String> hiddenReleases,
                             Set<String> shownSongs, Set<String> hiddenSongs, Runnable onChanged) {
        loader().execute(() -> {
            boolean saved = book.choose(artistId, keys, shownReleases, hiddenReleases, shownSongs, hiddenSongs);
            ArtistFixInterceptor.onChosen(artistId);
            Look.MAIN.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                if (!saved) {
                    Toast.makeText(activity, text("Could not save the choice", "Auswahl konnte nicht gespeichert werden"),
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                if (onChanged != null) {
                    onChanged.run();
                }
                ArtistScreen.refresh(artistId, outcome -> {
                    if (outcome == ArtistScreen.Outcome.FAILED) {
                        Toast.makeText(activity, text("Leave the page and come back to see the change",
                                "Verlasse die Seite kurz, um die Änderung zu sehen"), Toast.LENGTH_LONG).show();
                    }
                });
            });
        });
    }

    // ---- Helpers ----

    private static synchronized ExecutorService loader() {
        if (loader == null) {
            loader = Executors.newFixedThreadPool(3, r -> {
                Thread t = new Thread(r, "TidalArtistFix-Picker");
                t.setDaemon(true);
                return t;
            });
        }
        return loader;
    }

    private static void loadCover(ImageView image, String cover) {
        if (!cover.matches("[0-9a-fA-F-]{36}")) {
            return;
        }
        loader().execute(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL("https://resources.tidal.com/images/"
                        + cover.replace('-', '/') + "/160x160.jpg").openConnection();
                conn.setConnectTimeout(4000);
                conn.setReadTimeout(6000);
                try (InputStream in = conn.getInputStream()) {
                    Bitmap bitmap = BitmapFactory.decodeStream(in);
                    Look.MAIN.post(() -> image.setImageBitmap(bitmap));
                }
            } catch (Throwable noCover) {
                // The titles are enough.
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }

    private static TextView label(Context ctx, String text, float size, int color, boolean bold) {
        TextView view = new TextView(ctx);
        view.setText(text);
        view.setTextColor(color);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        if (bold) {
            view.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        }
        return view;
    }

    private static TextView button(Context ctx, float density, String text, int background, int color) {
        TextView view = label(ctx, text, 13.5f, color, true);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(density, 18f), dp(density, 11f), dp(density, 18f), dp(density, 11f));
        view.setBackground(wrapRipple(createRoundedDrawable(background, dpf(density, 100f)),
                color, dpf(density, 100f)));
        return view;
    }

    private static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static LinearLayout.LayoutParams rowParams(float density) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(density, 8f);
        return lp;
    }
}
