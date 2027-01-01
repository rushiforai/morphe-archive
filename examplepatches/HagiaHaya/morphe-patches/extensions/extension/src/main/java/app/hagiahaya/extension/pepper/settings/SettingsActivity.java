package app.hagiahaya.extension.pepper.settings;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.LocaleManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.LocaleList;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntConsumer;

import app.hagiahaya.extension.pepper.PriceErrorAlertsPatch;
import app.hagiahaya.extension.shared.Logger;

/**
 * Settings of the patches, opened from the settings of Pepper.
 * Built from framework views, because the AndroidX classes of the app are obfuscated.
 */
@SuppressWarnings("unused")
public final class SettingsActivity extends Activity {

    /**
     * The minimum discounts of price error alerts to choose from, in percent. 0 turns them off.
     */
    private static final int[] PRICE_ERROR_DISCOUNTS = {0, 70, 80, 90, 95};

    /**
     * The intervals of the background search for Flamedeers to choose from, in minutes. 0 turns it off.
     */
    private static final int[] FLAMEDEER_SEARCH_INTERVALS = {0, 2, 5, 10, 15};

    private static final int MULTI_LINE_INPUT_MIN_LINES = 3;

    private static final String TITLE = "HagiaHaya Patches";

    /**
     * Language tags of the app languages offered, besides the system default.
     */
    private static final String[] LANGUAGE_TAGS = {"pl", "en"};

    private static final String[] LANGUAGE_NAMES = {"Polski", "English"};

    /**
     * Values of the switches the app runs with, until it restarts.
     */
    private static final Map<String, Boolean> runningValues = new HashMap<>();

    private boolean polish;

    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
        super.onCreate(savedInstanceState);

        // The default locale follows the language chosen for the app.
        polish = "pl".equals(Locale.getDefault().getLanguage());

        setTitle(TITLE);
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(list);
        scrollView.setClipToPadding(false);
        // The app is drawn edge to edge, so the content starts behind the status bar
        // and the action bar, which the top inset includes. Keep it clear of them
        // and of the navigation bar.
        scrollView.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            }
            return insets;
        });
        setContentView(scrollView);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Dark system bar icons on the light theme.
            final boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
            final int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            getWindow().getInsetsController().setSystemBarsAppearance(night ? 0 : lightBars, lightBars);
        }

        addFeatures();
        addDealFilters();
        addCommentFilter();
        addPriceErrorAlerts();
        addPrivacy();
        addFlamedeerHunt();
        addLanguage();
        addRestart();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void addFeatures() {
        addHeader(text("Funkcje", "Features"));

        if (PatchedFeatures.removeAds()) {
            addSwitch(Settings.REMOVE_ADS,
                    text("Usuń reklamy", "Remove ads"),
                    text("Bez reklam między okazjami i na stronach okazji.",
                            "No ads between deals and on the deal pages."));
        }
        if (PatchedFeatures.sanitizeDealLinks()) {
            addSwitch(Settings.SANITIZE_DEAL_LINKS,
                    text("Bezpośrednie linki do sklepów", "Sanitize deal links"),
                    text("Otwiera strony sklepów i linki z opisów i komentarzy bez przekierowań śledzących i linków afiliacyjnych.",
                            "Opens store pages and the links of descriptions and comments without tracking redirects and affiliate links."));
        }
        if (PatchedFeatures.sanitizeSharingLinks()) {
            addSwitch(Settings.SANITIZE_SHARING_LINKS,
                    text("Czyste linki do udostępniania", "Sanitize sharing links"),
                    text("Udostępnia bezpośredni link do okazji, a nie link śledzący.",
                            "Shares the direct link to a deal instead of a tracking link."));
        }
        if (PatchedFeatures.showPriceWithShipping()) {
            addSwitch(Settings.PRICE_WITH_SHIPPING,
                    text("Cena z dostawą", "Price with shipping"),
                    text("Dodaje do kosztów dostawy cenę razem z dostawą, np. + 9,99zł = 59,98zł.",
                            "Adds the price with shipping to the shipping costs, such as + 9.99 = 59.98."));
        }
        if (PatchedFeatures.unlockCustomAppIcons()) {
            addSwitch(Settings.UNLOCK_CUSTOM_APP_ICONS,
                    text("Odblokuj ikony aplikacji", "Unlock custom app icons"),
                    text("Wszystkie ikony, także sezonowe, niezależnie od poziomu w Pepper Club.",
                            "All icons, including the seasonal ones, regardless of the Pepper Club level."));
        }
        if (PatchedFeatures.spoofContributorLevel()) {
            addContributorLevel();
        }
        if (PatchedFeatures.enableDebugMenu()) {
            addSwitch(Settings.DEBUG_MENU,
                    text("Menu debugowania", "Debug menu"),
                    text("Ukryte menu deweloperów Peppera w prawym górnym rogu ekranu głównego. "
                                    + "Niektóre jego opcje mogą zepsuć aplikację.",
                            "The hidden menu of the developers of Pepper at the top right of the home screen. "
                                    + "Some of its actions can break the app."));
        }
    }

    private void addFlamedeerMode() {
        String[] modes = {
                text("Tylko w aplikacji", "Only in the app"),
                text("Powiadomienie", "Notify"),
                text("Łap automatycznie", "Catch automatically"),
        };
        String description = text(
                "Co zrobić, gdy pojawi się Ognisty Renifer z Polowania na Ogniste Renifery. "
                        + "Poza trybem „Tylko w aplikacji” renifer znaleziony, gdy aplikacja jest w tle, "
                        + "daje powiadomienie.",
                "What to do when a Flamedeer of the Flamedeer hunt shows up. "
                        + "Unless only in the app, a Flamedeer found while the app is in the background "
                        + "gets a notification.");

        TextView[] summary = new TextView[1];
        View row = addRow(text("Ogniste Renifery", "Flamedeers"),
                modes[Settings.getFlamedeerMode()] + "\n" + description, null, view ->
                        new AlertDialog.Builder(this)
                                .setTitle(text("Ogniste Renifery", "Flamedeers"))
                                .setSingleChoiceItems(modes, Settings.getFlamedeerMode(), (dialog, which) -> {
                                    Settings.setFlamedeerMode(which);
                                    summary[0].setText(modes[which] + "\n" + description);
                                    dialog.dismiss();
                                })
                                .show());
        summary[0] = row.findViewWithTag("summary");
    }

    private void addContributorLevel() {
        String[] levels = {
                text("Zdobyty", "Earned"),
                text("Srebro", "Silver"),
                text("Złoto", "Gold"),
                text("Platyna", "Platinum"),
        };
        addChoice(text("Poziom w Pepper Club", "Pepper Club level"),
                text("Zmienia tylko poziom wyświetlany w aplikacji. Nagrody przyznaje Pepper.",
                        "Only changes the level the app shows. Pepper still grants the rewards of the level earned."),
                levels, Settings.getContributorLevel(), Settings::setContributorLevel);
    }

    private void addDealFilters() {
        if (!PatchedFeatures.filterDeals()) {
            return;
        }

        addHeader(text("Filtry okazji", "Deal filters"));

        String names = text("Jedna na linię, * zastępuje dowolny tekst, np. Allegro*.",
                "One per line, * stands for any text, such as Amazon*.");
        addText(Settings.FILTER_KEYWORDS, text("Słowa kluczowe", "Keywords"),
                text("Ukrywa okazje i dyskusje z tymi słowami w tytule. Jedno na linię, "
                                + "* zastępuje dowolny tekst.",
                        "Hides deals and discussions with these words in the title. One per line, "
                                + "* stands for any text."),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        addText(Settings.FILTER_MERCHANTS, text("Sklepy", "Stores"),
                text("Ukrywa okazje z tych sklepów. ", "Hides deals from these stores. ") + names,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        addText(Settings.FILTER_USERS, text("Użytkownicy", "Members"),
                text("Ukrywa okazje i dyskusje tych użytkowników. ", "Hides the deals and discussions of these members. ")
                        + names,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        addText(Settings.FILTER_CATEGORIES, text("Kategorie", "Categories"),
                text("Ukrywa okazje, których główna kategoria to jedna z tych. ",
                        "Hides deals whose main category is one of these. ") + names,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        addText(Settings.FILTER_MAX_PRICE, text("Najwyższa cena", "Highest price"),
                text("Ukrywa droższe okazje.", "Hides deals that cost more."),
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        addText(Settings.FILTER_MIN_TEMPERATURE, text("Najniższa temperatura", "Lowest temperature"),
                text("Ukrywa okazje z niższą temperaturą, np. 0 ukrywa zimne.",
                        "Hides deals with a lower temperature, such as 0 to hide cold ones."),
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
    }

    private void addCommentFilter() {
        if (!PatchedFeatures.filterComments()) {
            return;
        }

        addHeader(text("Komentarze", "Comments"));
        addText(Settings.COMMENT_FILTER_WORDS, text("Ukryj komentarze ze słowami", "Hide comments with words"),
                text("Ukrywa komentarze, i odpowiedzi na nie, z tymi słowami. Jedno na linię, "
                                + "* zastępuje dowolny tekst.",
                        "Hides comments, and the replies to them, with these words. One per line, "
                                + "* stands for any text."),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
    }

    private void addPriceErrorAlerts() {
        if (!PatchedFeatures.priceErrorAlerts()) {
            return;
        }

        addHeader(text("Powiadomienia", "Notifications"));

        int[] discounts = PRICE_ERROR_DISCOUNTS;
        String[] discountNames = new String[discounts.length];
        int selected = 0;
        for (int i = 0; i < discounts.length; i++) {
            discountNames[i] = discounts[i] == 0 ? text("Wyłączone", "Off") : "-" + discounts[i] + "%";
            if (discounts[i] == Settings.getInt(Settings.PRICE_ERROR_DISCOUNT)) {
                selected = i;
            }
        }
        addChoice(text("Błędy cenowe", "Price errors"),
                text("Powiadamia o nowych okazjach z co najmniej taką zniżką. Sprawdza co 10 minut, "
                                + "także w tle, dopóki Android nie zamknie aplikacji.",
                        "Notifies of new deals with at least this discount. Checks every 10 minutes, "
                                + "also in the background, until Android closes the app."),
                discountNames, selected, which -> {
                    Settings.setInt(Settings.PRICE_ERROR_DISCOUNT, discounts[which]);
                    PriceErrorAlertsPatch.updateSchedule();
                });
    }

    /**
     * Adds a row that shows a setting entered as text, and lets the user change it in a dialog.
     */
    private void addText(String key, String title, String description, int inputType) {
        TextView[] summary = new TextView[1];
        View row = addRow(title, textSummary(key, description), null, view -> {
            EditText input = new EditText(this);
            input.setInputType(inputType);
            input.setText(Settings.getString(key));
            if ((inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0) {
                input.setMinLines(MULTI_LINE_INPUT_MIN_LINES);
                input.setGravity(Gravity.TOP | Gravity.START);
            }
            FrameLayout container = new FrameLayout(this);
            container.setPadding(dp(20), dp(8), dp(20), 0);
            container.addView(input);

            new AlertDialog.Builder(this)
                    .setTitle(title)
                    .setView(container)
                    .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                        Settings.setString(key, input.getText().toString().trim());
                        summary[0].setText(textSummary(key, description));
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });
        summary[0] = row.findViewWithTag("summary");
    }

    private String textSummary(String key, String description) {
        String value = Settings.getString(key).trim().replace("\n", ", ");
        return (value.isEmpty() ? text("Brak", "None") : value) + "\n" + description;
    }

    private void addPrivacy() {
        if (!PatchedFeatures.blockTracking()) {
            return;
        }

        addHeader(text("Prywatność", "Privacy"));
        addSwitch(Settings.RANDOM_DEVICE_ID, false,
                text("Losowy identyfikator urządzenia", "Random device ID"),
                text("Wysyła losowy identyfikator zamiast wyliczonego z Android ID. Pepper zobaczy "
                                + "nowe urządzenie, więc powiadomienia mogą wymagać ponownego włączenia.",
                        "Sends a random ID instead of one derived from the Android ID. Pepper sees a new "
                                + "device, so notifications may need to be turned on again."));
    }

    private void addFlamedeerHunt() {
        if (!PatchedFeatures.catchFlamedeer()) {
            return;
        }

        addHeader(text("Polowanie na Ogniste Renifery", "Flamedeer hunt"));

        String[] modes = {
                text("Tylko w aplikacji", "Only in the app"),
                text("Powiadomienie", "Notify"),
                text("Łap automatycznie", "Catch automatically"),
        };
        addChoice(text("Gdy pojawi się renifer", "When a Flamedeer shows up"),
                text("Poza trybem „Tylko w aplikacji” renifer znaleziony, gdy aplikacja jest w tle, "
                                + "daje powiadomienie.",
                        "Unless only in the app, a Flamedeer found while the app is in the background "
                                + "gets a notification."),
                modes, Settings.getFlamedeerMode(), Settings::setFlamedeerMode);

        int[] intervals = FLAMEDEER_SEARCH_INTERVALS;
        String[] intervalNames = {
                text("Wyłączone", "Off"),
                text("Co 2 minuty", "Every 2 minutes"),
                text("Co 5 minut", "Every 5 minutes"),
                text("Co 10 minut", "Every 10 minutes"),
                text("Co 15 minut", "Every 15 minutes"),
        };
        int interval = 0;
        for (int i = 0; i < intervals.length; i++) {
            if (intervals[i] == Settings.getFlamedeerSearchInterval()) {
                interval = i;
            }
        }
        addChoice(text("Szukaj w tle", "Search in the background"),
                text("Gdy trwa polowanie, a aplikacja przez ten czas niczego nie pobrała, pyta Peppera "
                                + "o renifera, także w tle. Pepper sprawdza zwycięzców pod kątem nadużyć.",
                        "While a hunt runs and the app made no request for this long, it asks Pepper "
                                + "for a Flamedeer, also in the background. Pepper checks winners for abuse."),
                intervalNames, interval, which -> Settings.setFlamedeerSearchInterval(intervals[which]));

        addRow(text("Moja kolekcja", "My collection"),
                text("Złapane renifery i kolekcje na stronie Peppera.",
                        "The Flamedeers caught and the collections, on the website of Pepper."),
                null, view -> openFlamedeerCollection());
    }

    /**
     * Opens the collection of the user in the app, which shows pages of the website it has no screen for.
     */
    private void openFlamedeerCollection() {
        final int domainId = getResources().getIdentifier("domain_full_name", "string", getPackageName());
        String domain = domainId != 0 ? getString(domainId) : "www.pepper.pl";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://" + domain + "/flamedeer"));
        try {
            startActivity(new Intent(intent).setPackage(getPackageName()));
        } catch (ActivityNotFoundException ex) {
            startActivity(intent);
        }
    }

    /**
     * Adds a row that shows the choice made, and lets the user make another in a dialog.
     */
    private void addChoice(String title, String description, String[] choices, int selected, IntConsumer onChoice) {
        int[] current = {selected};
        TextView[] summary = new TextView[1];
        View row = addRow(title, choices[selected] + "\n" + description, null, view ->
                new AlertDialog.Builder(this)
                        .setTitle(title)
                        .setSingleChoiceItems(choices, current[0], (dialog, which) -> {
                            current[0] = which;
                            onChoice.accept(which);
                            summary[0].setText(choices[which] + "\n" + description);
                            dialog.dismiss();
                        })
                        .show());
        summary[0] = row.findViewWithTag("summary");
    }

    /**
     * Pepper declares its languages, so Android 13 and newer can switch the language of the app alone.
     */
    private void addLanguage() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }

        addHeader(text("Język", "Language"));

        LocaleManager localeManager = getSystemService(LocaleManager.class);
        String[] choices = {text("Domyślny systemu", "System default"), LANGUAGE_NAMES[0], LANGUAGE_NAMES[1]};

        LocaleList appLocales = localeManager.getApplicationLocales();
        int selected = 0;
        if (!appLocales.isEmpty()) {
            String language = appLocales.get(0).getLanguage();
            for (int i = 0; i < LANGUAGE_TAGS.length; i++) {
                if (LANGUAGE_TAGS[i].equals(language)) {
                    selected = i + 1;
                }
            }
        }

        String summary = choices[selected];
        if (!hasPolishTranslation()) {
            summary += "\n" + text("Ta wersja aplikacji nie zawiera polskiego tłumaczenia.",
                    "This build of the app has no Polish translation.");
        }

        int current = selected;
        addRow(text("Język aplikacji", "App language"), summary, null, view ->
                new AlertDialog.Builder(this)
                        .setTitle(text("Język aplikacji", "App language"))
                        .setSingleChoiceItems(choices, current, (dialog, which) -> {
                            dialog.dismiss();
                            // Android recreates the activities of the app in the new language.
                            localeManager.setApplicationLocales(which == 0
                                    ? LocaleList.getEmptyLocaleList()
                                    : LocaleList.forLanguageTags(LANGUAGE_TAGS[which - 1]));
                        })
                        .show());
    }

    /**
     * @return If the app has Polish strings, which are in a split APK that may be missing.
     */
    private boolean hasPolishTranslation() {
        try {
            final int stringId = getResources().getIdentifier("custom_app_icon", "string", getPackageName());
            if (stringId == 0) {
                return true;
            }

            Configuration configuration = new Configuration(getResources().getConfiguration());
            configuration.setLocale(Locale.forLanguageTag("pl"));
            String polishText = createConfigurationContext(configuration).getString(stringId);

            configuration.setLocale(Locale.ROOT);
            String defaultText = createConfigurationContext(configuration).getString(stringId);

            return !polishText.equals(defaultText);
        } catch (Exception ex) {
            Logger.printException(() -> "hasPolishTranslation failure", ex);
            return true;
        }
    }

    private void addRestart() {
        addHeader("");
        addRow(text("Uruchom ponownie", "Restart Pepper"),
                text("Zmiany funkcji zaczną działać po ponownym uruchomieniu aplikacji.",
                        "Changes to the features take effect after restarting the app."),
                null, view -> restart());
    }

    /**
     * Asks to restart Pepper, as the patches read most settings when the app starts
     * or when they show something.
     */
    private void askToRestart() {
        new AlertDialog.Builder(this)
                .setTitle(text("Wymagane ponowne uruchomienie", "Restart required"))
                .setMessage(text("Uruchom ponownie Peppera, aby zastosować zmianę.",
                        "Restart Pepper to apply the change."))
                .setPositiveButton(text("Uruchom ponownie", "Restart"), (dialog, which) -> restart())
                .setNegativeButton(text("Później", "Later"), null)
                .show();
    }

    private void restart() {
        try {
            Intent launchIntent = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (launchIntent != null && launchIntent.getComponent() != null) {
                startActivity(Intent.makeRestartActivityTask(launchIntent.getComponent()));
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Failed to restart", ex);
        }
        System.exit(0);
    }

    private void addSwitch(String key, String title, String summary) {
        addSwitch(key, true, title, summary);
    }

    private void addSwitch(String key, boolean defaultValue, String title, String summary) {
        Switch toggle = new Switch(this);
        final boolean enabled = Settings.getBoolean(key, defaultValue);
        // Settings only change here, so the first value seen is the one the app runs with.
        runningValues.putIfAbsent(key, enabled);
        toggle.setChecked(enabled);
        toggle.setOnCheckedChangeListener((button, checked) -> {
            Settings.setEnabled(key, checked);
            // Switching back to the value the app runs with needs no restart.
            if (checked != runningValues.get(key)) {
                askToRestart();
            }
        });
        // The row toggles the switch, which would otherwise take the click.
        toggle.setClickable(false);
        toggle.setFocusable(false);

        addRow(title, summary, toggle, view -> toggle.toggle());
    }

    private View addRow(String title, String summary, View widget, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));
        row.setPadding(dp(20), dp(12), dp(20), dp(12));
        row.setBackgroundResource(attribute(android.R.attr.selectableItemBackground));
        row.setOnClickListener(onClick);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView titleView = new TextView(this);
        titleView.setTextAppearance(attribute(android.R.attr.textAppearanceListItem));
        titleView.setText(title);
        texts.addView(titleView);

        TextView summaryView = new TextView(this);
        summaryView.setTextAppearance(attribute(android.R.attr.textAppearanceListItemSecondary));
        summaryView.setTextColor(color(android.R.attr.textColorSecondary));
        summaryView.setText(summary);
        summaryView.setTag("summary");
        texts.addView(summaryView);

        if (widget != null) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMarginStart(dp(16));
            row.addView(widget, params);
        }

        list.addView(row);
        return row;
    }

    private void addHeader(String title) {
        TextView header = new TextView(this);
        header.setText(title);
        header.setTextAppearance(attribute(android.R.attr.textAppearanceListItemSmall));
        header.setTextColor(color(android.R.attr.colorAccent));
        header.setPadding(dp(20), dp(20), dp(20), dp(4));
        list.addView(header);
    }

    private int attribute(int attribute) {
        TypedValue value = new TypedValue();
        getTheme().resolveAttribute(attribute, value, true);
        return value.resourceId;
    }

    private ColorStateList color(int attribute) {
        TypedValue value = new TypedValue();
        getTheme().resolveAttribute(attribute, value, true);
        return value.resourceId != 0
                ? getColorStateList(value.resourceId)
                : ColorStateList.valueOf(value.data);
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    private String text(String polishText, String englishText) {
        return polish ? polishText : englishText;
    }
}
