package app.template.extension.fotmob;

import android.app.Activity;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.template.extension.hevalcontrols.ui.MountHost;

/**
 * The "Patch settings" row on FotMob's Settings screen (SettingsActivity, layout
 * activity_settings). It goes right after the Support row in the "Others" section. The stock rows
 * are includes of settings_line_left_icon (icon, title, subtitle); the new row inflates that same
 * layout, so it keeps the stock padding, background and text styles, with a gear icon. Any error
 * leaves the screen as it is. On a Root Mount install (stock manifest) the screen opens hosted
 * under a stock activity's name (see MountHost); without a host there is no row.
 */
@SuppressWarnings("unused")
public final class HevalControlsEntry {
    private static final String TAG = "Morphe-FotMob";

    /** Marks the added row, so a second call on the same activity adds nothing. */
    static final String ROW_TAG = "heval_controls_row";

    private static final String LABEL = "Patch settings";
    private static final String SUMMARY = "Turn patched features on or off";

    private HevalControlsEntry() {
    }

    /** Patched in right after SettingsActivity.onCreate's setContentView. */
    public static void addRow(Activity activity) {
        try {
            if (activity == null) return;
            if (!MountHost.canOpen(activity)) {
                Log.w(TAG, "Patch settings row not added: the screen cannot be opened on this install (Root Mount without a host?)");
                return;
            }
            Resources resources = activity.getResources();
            String pkg = activity.getPackageName();
            View anchor = byName(activity, resources, pkg, "layout_support");
            if (anchor == null) anchor = byName(activity, resources, pkg, "layout_privacy_policy");
            if (anchor == null) {
                Log.w(TAG, "Patch settings row not added: no Support or Privacy policy row");
                return;
            }
            ViewParent parent = anchor.getParent();
            if (!(parent instanceof LinearLayout) || ((LinearLayout) parent).getOrientation() != LinearLayout.VERTICAL) {
                Log.w(TAG, "Patch settings row not added: the settings rows are not in a vertical LinearLayout");
                return;
            }
            LinearLayout list = (LinearLayout) parent;
            if (list.findViewWithTag(ROW_TAG) != null) return;

            int layout = resources.getIdentifier("settings_line_left_icon", "layout", pkg);
            if (layout == 0) {
                Log.w(TAG, "Patch settings row not added: no settings_line_left_icon layout");
                return;
            }
            View row = LayoutInflater.from(activity).inflate(layout, list, false);
            View title = row.findViewById(resources.getIdentifier("textView_title", "id", pkg));
            if (!(title instanceof TextView)) {
                Log.w(TAG, "Patch settings row not added: the row layout has no title");
                return;
            }
            ((TextView) title).setText(LABEL);
            View subtitle = row.findViewById(resources.getIdentifier("textView_subtitle", "id", pkg));
            if (subtitle instanceof TextView) {
                ((TextView) subtitle).setText(SUMMARY);
                subtitle.setVisibility(View.VISIBLE);
            }
            View icon = row.findViewById(resources.getIdentifier("imageView_icon", "id", pkg));
            if (icon instanceof ImageView) {
                Drawable gear = activity.getDrawable(android.R.drawable.ic_menu_manage);
                if (gear != null) ((ImageView) icon).setImageDrawable(gear.mutate());
            }
            // The stock rows get their margins from the include; copy the anchor's.
            ViewGroup.LayoutParams params = anchor.getLayoutParams();
            if (params instanceof LinearLayout.LayoutParams) {
                row.setLayoutParams(new LinearLayout.LayoutParams((LinearLayout.LayoutParams) params));
            }
            row.setTag(ROW_TAG);
            row.setOnClickListener(new OpenControls());
            list.addView(row, list.indexOfChild(anchor) + 1);
        } catch (Throwable failure) {
            Log.e(TAG, "Patch settings row not added: " + failure.getClass().getName());
        }
    }

    private static View byName(Activity activity, Resources resources, String pkg, String name) {
        int id = resources.getIdentifier(name, "id", pkg);
        return id == 0 ? null : activity.findViewById(id);
    }

    static final class OpenControls implements View.OnClickListener {
        @Override
        public void onClick(View view) {
            if (view != null) MountHost.open(view.getContext());
        }
    }
}
