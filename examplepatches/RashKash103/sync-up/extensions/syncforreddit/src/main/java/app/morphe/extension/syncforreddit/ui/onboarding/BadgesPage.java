package app.morphe.extension.syncforreddit.ui.onboarding;

import android.view.ViewGroup;

/**
 * Where the badge saying a preview is a video, a GIF, or an album is drawn.
 *
 * @noinspection unused
 */
public class BadgesPage extends ChoicePage {
    static final String KEY = "sync_up_media_badge";

    public BadgesPage(ViewGroup parent) {
        super(parent);
    }

    @Override
    public int getIconRes() {
        return Pages.icon(itemView.getContext(), "sync_up_ic_badge", "outline_info_24");
    }

    @Override
    public String getTitle() {
        return "Media badges";
    }

    @Override
    String key() {
        return KEY;
    }

    @Override
    String fallback() {
        return "sync";
    }

    @Override
    String pictures() {
        return "sync_up_onboarding_badges_";
    }

    @Override
    String[][] choices() {
        return new String[][]{
                {"sync", "Middle", "A round badge in the middle of the picture, as Sync draws "
                        + "it."},
                {"words", "Corner, in words", "A small badge in the corner, saying what it is "
                        + "and how long it runs, so the picture can be seen."},
                {"icons", "Corner, as icons", "A small badge in the corner, with an icon where "
                        + "one says it plainly, so the picture can be seen."},
        };
    }
}
