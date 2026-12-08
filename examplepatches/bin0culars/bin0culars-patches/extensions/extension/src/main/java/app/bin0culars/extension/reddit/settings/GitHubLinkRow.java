package app.bin0culars.extension.reddit.settings;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

@SuppressWarnings("unused")
public final class GitHubLinkRow implements BinocularsMods.CustomRow {

    public GitHubLinkRow() {
    }

    @Override
    public String getSummary(Context context) {
        return SettingsAssistant.REPO_URL;
    }

    @Override
    public void open(Context context, Runnable onChanged) {
        if (context == null) {
            return;
        }
        SettingsAssistant.startExternalIntent(
                context, null, new Intent(Intent.ACTION_VIEW, Uri.parse(SettingsAssistant.REPO_URL)));
    }
}
