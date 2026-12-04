package app.template.extension.sofascore;

import app.template.extension.hevalcontrols.HevalSettings;

import java.util.Locale;

/**
 * Runtime hook of "Date order": the app turns every date skeleton ("MMMd", "yMMdd", ...) into a
 * pattern with the locale it is given. While a choice is on, the locale of a well-known date order
 * is used for that lookup only; names of months and days still come from the phone's language.
 */
@SuppressWarnings("unused")
public final class DateOrder {

    static final String DAY_FIRST = "sofascore.date_order_day";
    static final String MONTH_FIRST = "sofascore.date_order_month";
    static final String YEAR_FIRST = "sofascore.date_order_year";

    private DateOrder() { }

    public static Locale locale(Locale stock) {
        try {
            return choose(
                HevalSettings.isEnabled(DAY_FIRST),
                HevalSettings.isEnabled(MONTH_FIRST),
                HevalSettings.isEnabled(YEAR_FIRST),
                stock);
        } catch (Throwable failure) {
            HevalSettings.reportFailure("sofascore.date_order", failure);
            return stock;
        }
    }

    static Locale choose(boolean dayFirst, boolean monthFirst, boolean yearFirst, Locale stock) {
        if (dayFirst) return Locale.UK;
        if (monthFirst) return Locale.US;
        if (yearFirst) return new Locale("sv", "SE");
        return stock;
    }
}
