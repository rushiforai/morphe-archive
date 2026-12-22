package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

/** The signed-out view's pill and settings row, drawn with Reddit's own components. */
final class SignedOutCompose {
    private SignedOutCompose() {}

    static View badge(Activity activity, String key, boolean brand) {
        String text = activity.getString(SignedOutEntry.stringId(activity, key));
        FrameLayout target = new FrameLayout(activity);
        target.setContentDescription(text);
        target.setClickable(false);
        target.setFocusable(false);
        View view = RedditCompose.create(activity);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        RedditCompose.content(view, (composer, flags) -> {
            RedditCompose.renderBadge(text, brand, composer);
            return RedditCompose.unit();
        });
        target.addView(view, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        return target;
    }

    // Dialog windows do not inherit the Activity's tree owners.
    static void inheritOwners(Activity activity, View root) {
        View decor = activity.getWindow().getDecorView();
        for (String key : new String[]{"view_tree_lifecycle_owner", "view_tree_saved_state_registry_owner",
                "view_tree_view_model_store_owner", "view_tree_on_back_pressed_dispatcher_owner"}) {
            int id = ChatSearchUi.resource(activity, "id", key);
            root.setTag(id, decor.getTag(id));
        }
    }

    static View settingsRow(Activity activity) {
        return SettingsToggle.create(activity, SignedOutSettings::label,
                SignedOutSettings::isAutoOpenMatureEnabled, SignedOutSettings::setAutoOpenMatureEnabled);
    }

    static View searchRow(Activity activity) {
        return SettingsToggle.create(activity, SignedOutSettings::searchLabel,
                SignedOutSettings::searchesSignedOut, SignedOutSettings::setSearchesSignedOut);
    }
}
