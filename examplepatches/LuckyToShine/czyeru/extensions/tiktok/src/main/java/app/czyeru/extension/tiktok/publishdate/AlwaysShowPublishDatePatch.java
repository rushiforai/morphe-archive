/*
 * Thanks to lyyako for the original implementation and help with this patch.
 *
 * Originally adapted for TikTok 43.8.3; ported to TikTok 46.2.3:
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.czyeru.extension.tiktok.publishdate;

import app.czyeru.extension.tiktok.settings.Settings;
import android.content.Context;
import android.text.format.DateUtils;
import com.ss.android.ugc.aweme.feed.model.Aweme;
import java.text.DateFormat;
import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.download.SavedVideoMark;
import app.czyeru.extension.tiktok.download.StoryShareSave;
import app.czyeru.extension.tiktok.settings.SettingsStatus;

public final class AlwaysShowPublishDatePatch {
    private AlwaysShowPublishDatePatch() {
    }

    public static boolean showPostTimeForMainFeeds(boolean original) {
        return Settings.ALWAYS_SHOW_PUBLISH_DATE.get() ? false : original;
    }

    // Merged from Hushfeed at b05529fe9.
    /**
     * The posting time a post ID carries, in Unix seconds, or 0 when it isn't one. An account's
     * ID carries the time it was made the same way, except musical.ly's short ones, which give 0.
     */
    public static long fromId(String id, long nowMillis) {
        if (id == null) {
            return 0;
        }
        long value;
        try {
            value = Long.parseLong(id.trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
        long seconds = value >>> ID_TIME_SHIFT;
        return plausible(seconds, nowMillis) ? seconds : 0;
    }

    // Merged from Hushfeed at b05529fe9.
    /** A post ID's top 32 bits are its posting time in Unix seconds. */
    private static final int ID_TIME_SHIFT = 32;

    private static boolean plausible(long seconds, long nowMillis) {
        return seconds >= EARLIEST_POST_SECONDS && seconds <= nowMillis / 1000 + CLOCK_SLACK_SECONDS;
    }

    // Merged from Hushfeed at b05529fe9.
    /** 2016-01-01 UTC. Nothing on TikTok was posted before it, so an earlier time isn't one. */
    static final long EARLIEST_POST_SECONDS = 1_451_606_400L;

    /** A phone clock a day behind still sees every post as already made. */
    private static final long CLOCK_SLACK_SECONDS = 86_400L;
}
