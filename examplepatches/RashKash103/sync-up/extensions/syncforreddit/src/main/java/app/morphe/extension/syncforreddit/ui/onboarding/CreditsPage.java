package app.morphe.extension.syncforreddit.ui.onboarding;

import android.content.Intent;
import android.net.Uri;
import android.view.ViewGroup;

import androidx.preference.Preference;

import com.laurencedawson.reddit_sync.ui.viewholders.onboarding.AbstractOnboardingViewHolder;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.syncforreddit.settings.Credits;

/**
 * Who made Sync Up, where it lives, which version this is, and where to support it.
 *
 * @noinspection unused
 */
public class CreditsPage extends AbstractOnboardingViewHolder {
    static final String XML = "sync_up_onboarding_credits";
    private static final String KO_FI = "https://ko-fi.com/rkashem";

    public CreditsPage(ViewGroup parent) {
        super(parent);
    }

    @Override
    public int getIconRes() {
        return Pages.icon(itemView.getContext(), "sync_up_ic_heart",
                "outline_favorite_24", "outline_info_24");
    }

    @Override
    public String getTitle() {
        return "Sync Up";
    }

    @Override
    public String getDescription() {
        return "Sync Up keeps Sync working after Reddit's API changes, and adds what you've seen "
                + "on these pages. If you like the Sync Up patches, please consider supporting "
                + "them on Ko-fi.";
    }

    @Override
    protected void setup() {
        Pages.markAsOurs(itemView);
        if (ResourceUtils.getIdentifier(ResourceType.XML, XML) != 0) {
            Embedded.screen(itemView, new CreditsScreen());
        }
    }

    public static class CreditsScreen extends pa.d {
        @Override
        public void C3(android.os.Bundle state, String rootKey) {
            t3(ResourceUtils.getIdentifier(ResourceType.XML, XML));
            super.C3(state, rootKey);
            Credits.settle(this);
            Preference kofi = y("sync_up_kofi");
            if (kofi != null) {
                kofi.A0(tapped -> {
                    try {
                        Intent going = new Intent(Intent.ACTION_VIEW, Uri.parse(KO_FI));
                        going.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        tapped.k().startActivity(going);
                    } catch (Exception ex) {
                        Logger.printInfo(() -> "onboarding: could not open Ko-fi: " + ex);
                    }
                    return true;
                });
            }
        }
    }
}
