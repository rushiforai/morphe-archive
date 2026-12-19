package app.dabrogost.extension.twitch.emotes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

/** Base class is rewritten to Twitch's bundled Fragment class by ThirdPartyEmotesPatch. */
public final class ThirdPartyEmotesSettingsPageFragment {
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
        return ThirdPartyEmotesSettingsPage.createView(this);
    }
}
