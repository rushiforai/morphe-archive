package app.template.extension.flashscore;

import android.content.Intent;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Runtime hook of "Clean shared links" (feature flashscore.clean_share_links). Answers the stock
 * value when the switch is off or on any error.
 */
@SuppressWarnings("unused")
public final class ShareLinks {

    static final String FEATURE = "flashscore.clean_share_links";

    private ShareLinks() { }

    /**
     * Replaces the news share's {@code Intent.putExtra(String, String)} call for EXTRA_TEXT (same
     * registers, the intent first): with the switch on, the app link (an AppsFlyer OneLink) and the
     * line that introduces it are removed from the text and the article address loses its utm
     * parameters ({@link OneLinkCleaner}). Any other key is passed through.
     */
    public static Intent putExtra(Intent intent, String key, String value) {
        String text = value;
        try {
            if (Intent.EXTRA_TEXT.equals(key) && HevalSettings.isEnabled(FEATURE)) {
                text = OneLinkCleaner.clean(value);
            }
        } catch (Throwable failure) {
            text = value;
        }
        return intent.putExtra(key, text);
    }
}
