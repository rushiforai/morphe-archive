package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.res.Resources;

/**
 * Text and icon names of the filter rows: our own strings by key, Reddit's strings by name, and the label of each
 * choice. A key without a resource falls back to its English text. {@link ActivityFilters} keeps the names callers use.
 */
final class ActivityText {
    private ActivityText() {}

    static String rowIcon(String icon, boolean on) { return on ? icon + "_fill" : icon; }

    static String choiceIcon(int id, int parent) {
        if (parent == ActivityFilters.ITEM_FLAIR) return "icon_tag";
        switch (id) {
            case ActivityFilters.TYPE_TEXT: return "icon_text_post";
            case ActivityFilters.TYPE_IMAGE: return "icon_image";
            case ActivityFilters.TYPE_VIDEO: return "icon_video";
            case ActivityFilters.TYPE_GALLERY: return "icon_gallery";
            case ActivityFilters.TYPE_LINK: return "icon_link";
            case ActivityFilters.TYPE_CROSSPOST: return "icon_crosspost";
            case ActivityFilters.ACT_HIDDEN: return "icon_hide";
            case ActivityFilters.ACT_ARCHIVE: return "icon_archive";
            case ActivityFilters.DATE_CUSTOM: return "icon_calendar";
            case ActivityFilters.ACT_ALL: case ActivityFilters.TYPE_ALL: return "icon_all";
            default: return "icon_radio_button";
        }
    }

    static String activity(ActivityFilters.ActivityMode mode) {
        switch (mode) {
            case HIDDEN: return str("filter_activity_hidden", "Hidden only");
            case ARCHIVE: return str("filter_activity_archive", "Archived only");
            default: return str("filter_activity_all", "All posts");
        }
    }

    static String date(ActivityFilters.DateRange range) {
        switch (range) {
            case DAY: return str("filter_date_day", "Past 24 hours");
            case WEEK: return str("filter_date_week", "Past week");
            case MONTH: return str("filter_date_month", "Past month");
            case YEAR: return str("filter_date_year", "Past year");
            default: return str("filter_date_any", "Any time");
        }
    }

    static String postType(ActivityFilters.PostType type) {
        switch (type) {
            case TEXT: return str("filter_type_text", "Text");
            case IMAGE: return str("filter_type_image", "Image");
            case VIDEO: return str("filter_type_video", "Video");
            case GALLERY: return str("filter_type_gallery", "Gallery");
            case CROSSPOST: return str("filter_type_crosspost", "Crosspost");
            case LINK: return str("filter_type_link", "Link");
            default: return str("filter_type_all", "All types");
        }
    }

    static int stringId(String key, int fallback) {
        Context context = SignedOutSession.appContext();
        if (context == null) return fallback;
        int id = context.getResources().getIdentifier("tweakbox_reddit_" + key, "string", context.getPackageName());
        return id != 0 ? id : fallback;
    }

    static int redditStringId(String name, int fallback) {
        Context context = AppContext.get();
        int id = context == null ? 0 : context.getResources().getIdentifier(name, "string", context.getPackageName());
        return id != 0 ? id : fallback;
    }

    static String redditStr(String name, String fallback) {
        Context context = AppContext.get();
        if (context == null) return fallback;
        Resources res = context.getResources();
        int id = res.getIdentifier(name, "string", context.getPackageName());
        return id != 0 ? res.getString(id) : fallback;
    }

    static String str(String key, String fallback) {
        Context context = AppContext.get();
        if (context == null) return fallback;
        Resources res = context.getResources();
        int id = res.getIdentifier("tweakbox_reddit_" + key, "string", context.getPackageName());
        return id != 0 ? res.getString(id) : fallback;
    }
}
