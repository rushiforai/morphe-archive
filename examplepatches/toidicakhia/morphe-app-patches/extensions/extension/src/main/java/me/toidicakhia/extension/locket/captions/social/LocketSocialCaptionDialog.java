package me.toidicakhia.extension.locket.captions.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import me.toidicakhia.extension.locket.settings.FeatureStringSetting;

/** Local input fields only: no Instagram account linking or Map geocoding is claimed. */
final class LocketSocialCaptionDialog {
    private final Activity activity;
    private final LinearLayout rows;

    private LocketSocialCaptionDialog(Activity activity) {
        this.activity = activity;
        this.rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(18 * activity.getResources().getDisplayMetrics().density);
        rows.setPadding(pad, 0, pad, 0);
    }

    static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LocketSocialCaptionDialog dialog = new LocketSocialCaptionDialog(activity);
        Switch mapEnabled = dialog.toggle("Enable Map caption", LocketSocialCaptionSettings.MAP_LOCATION_CAPTION.get());
        EditText mapUrl = dialog.input("Map URL", LocketSocialCaptionSettings.MAP_URL);
        EditText latitude = dialog.input("Signed latitude", LocketSocialCaptionSettings.MAP_LATITUDE);
        EditText longitude = dialog.input("Signed longitude", LocketSocialCaptionSettings.MAP_LONGITUDE);
        EditText mapLabel = dialog.input("Map label", LocketSocialCaptionSettings.MAP_LABEL);
        Switch instagramEnabled = dialog.toggle("Enable Instagram-branded caption",
                LocketSocialCaptionSettings.INSTAGRAM_CAPTION.get());
        EditText instagram = dialog.input("Instagram username or opaque ID",
                LocketSocialCaptionSettings.INSTAGRAM_USERNAME);
        EditText instagramId = dialog.input("Optional opaque ID", LocketSocialCaptionSettings.INSTAGRAM_ID);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(dialog.rows);
        AlertDialog alert = new AlertDialog.Builder(activity)
                .setTitle("Social captions · static captions only")
                .setMessage("Inputs are validated locally before use. Map captions use your URL or coordinates; " +
                        "Instagram captions display your supplied text as a Locket static_content caption.")
                .setView(scroll)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();
        alert.setOnShowListener(ignored -> alert.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            boolean mapInvalid = mapEnabled.isChecked() && MapLocationCaption.create(new MapLocationCaption.Spec(
                    mapUrl.getText().toString(), latitude.getText().toString(),
                    longitude.getText().toString(), mapLabel.getText().toString())) == null;
            boolean instagramInvalid = instagramEnabled.isChecked() && InstagramCaption.create(
                    new InstagramCaption.Spec(instagram.getText().toString(),
                            instagramId.getText().toString())) == null;
            if (mapInvalid) {
                mapUrl.setError("Enter a valid supported Map URL, or signed latitude and longitude.");
                return;
            }
            if (instagramInvalid) {
                instagram.setError("Enter a valid Instagram username or opaque ID.");
                return;
            }
            LocketSocialCaptionSettings.MAP_LOCATION_CAPTION.set(activity, mapEnabled.isChecked());
            LocketSocialCaptionSettings.MAP_URL.set(activity, mapUrl.getText().toString());
            LocketSocialCaptionSettings.MAP_LATITUDE.set(activity, latitude.getText().toString());
            LocketSocialCaptionSettings.MAP_LONGITUDE.set(activity, longitude.getText().toString());
            LocketSocialCaptionSettings.MAP_LABEL.set(activity, mapLabel.getText().toString());
            LocketSocialCaptionSettings.INSTAGRAM_CAPTION.set(activity, instagramEnabled.isChecked());
            LocketSocialCaptionSettings.INSTAGRAM_USERNAME.set(activity, instagram.getText().toString());
            LocketSocialCaptionSettings.INSTAGRAM_ID.set(activity, instagramId.getText().toString());
            LocketSocialCaptions.onSettingsChanged();
            alert.dismiss();
        }));
        alert.show();
    }

    private Switch toggle(String title, boolean checked) {
        Switch toggle = new Switch(activity);
        toggle.setText(title);
        toggle.setChecked(checked);
        // Do not expose controls for unselected independent patch entries.
        boolean installed = title.startsWith("Enable Map")
                ? LocketSocialCaptionSettings.MAP_LOCATION_CAPTION.isApplied()
                : LocketSocialCaptionSettings.INSTAGRAM_CAPTION.isApplied();
        if (!installed) {
            toggle.setVisibility(android.view.View.GONE);
        }
        rows.addView(toggle);
        return toggle;
    }

    private EditText input(String hint, FeatureStringSetting setting) {
        EditText field = new EditText(activity);
        field.setHint(hint);
        field.setText(setting.get());
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        if (!setting.isApplied()) field.setVisibility(android.view.View.GONE);
        rows.addView(field);
        return field;
    }
}
