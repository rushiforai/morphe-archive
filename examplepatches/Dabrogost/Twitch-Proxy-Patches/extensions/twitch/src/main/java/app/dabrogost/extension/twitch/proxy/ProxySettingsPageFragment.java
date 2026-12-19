package app.dabrogost.extension.twitch.proxy;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

/** Base class is rewritten to Twitch's bundled Fragment class by the patch. */
public final class ProxySettingsPageFragment {
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
        return ProxySettingsPage.createView(this);
    }
}
