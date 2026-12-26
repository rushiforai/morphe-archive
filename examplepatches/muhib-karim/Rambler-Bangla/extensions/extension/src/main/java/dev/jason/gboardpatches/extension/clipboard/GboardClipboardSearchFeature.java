package dev.jason.gboardpatches.extension.clipboard;

import android.app.Activity;
import android.content.Context;
import android.view.WindowManager;
import java.util.Collections;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Opens clipboard history search inside the existing Patches settings activity. */
public final class GboardClipboardSearchFeature implements GboardPatchesSettingsContract.Feature {
    private final String title, summary;

    public GboardClipboardSearchFeature(Context context) {
        title = GboardSettingsText.get(context, R.string.gboard_clipboard_search_title);
        summary = GboardSettingsText.get(context, R.string.gboard_clipboard_search_summary);
    }

    @Override public String getEntryTitle() { return title; }
    @Override public String getEntrySummary() { return summary; }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        GboardPatchesSettingsContract.Row row = new GboardPatchesSettingsContract.CustomViewRow(h -> {
            Context viewContext = h.getContext();
            if (viewContext instanceof Activity activity) {
                activity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            }
            return new GboardClipboardSearchView(viewContext).build();
        });
        return new GboardPatchesSettingsContract.Screen(title, GboardSettingsText.get(ctx, R.string.gboard_patches_header_badge), title, summary,
                Collections.emptyList(), Collections.singletonList(new GboardPatchesSettingsContract.Section(null, Collections.singletonList(row))));
    }
}
