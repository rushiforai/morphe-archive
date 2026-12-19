package app.dabrogost.extension.twitch.chat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

/** Base class is rewritten to Twitch's bundled Fragment class by chatFeaturesBasePatch. */
public final class ChatFeaturesSettingsPageFragment {
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
        return ChatFeaturesSettingsPage.createView(this);
    }
}
