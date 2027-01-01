package app.vaas1k.morphe.extension.youtube;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.Toast;

import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.youtube.addon.AddOnApi;
import app.morphe.extension.youtube.patches.VideoInformation;
import app.morphe.extension.youtube.videoplayer.PlayerOverlayButton;

@SuppressWarnings("unused")
public final class GeminiAsk {
    static final BooleanSetting BUTTON = new BooleanSetting("morphe_gemini_button", true);
    static final String ICON = "morphe_gemini_button";

    /** Called from AddOnManager.registerAddOns(). */
    public static void register() {
        // Morphe 2.6+: one overlay API for both the new and the old player style; add-ons pass a null PlayerButton id.
        AddOnApi.addPlayerOverlayButtonsListener(controls ->
                PlayerOverlayButton.addButton(controls, null, ICON, BUTTON::get, GeminiAsk::onClick, null));
    }

    static void onClick(View v) {
        Context context = v.getContext();
        Intent intent = new Intent(Intent.ACTION_SEND).setType("text/plain").setPackage("com.google.android.apps.bard")
                .putExtra(Intent.EXTRA_TEXT, "https://youtu.be/" + VideoInformation.getVideoId());
        // checked up front: YouTube's activity swallows ActivityNotFoundException with its own generic toast
        if (context.getPackageManager().queryIntentActivities(intent, 0).isEmpty()) {
            Toast.makeText(context, "Gemini is not installed", Toast.LENGTH_SHORT).show();
            return;
        }
        context.startActivity(intent);
    }
}
