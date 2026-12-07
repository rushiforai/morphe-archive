package app.morphe.extension.ghome.events;

import static app.morphe.extension.shared.StringRef.str;

import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.ghome.settings.CameraSettings;
import app.morphe.extension.ghome.settings.MorpheSettingsActivity;

/**
 * Under "End of video history" in a camera's event list: how much this device keeps, with a button
 * to that camera's Morphe settings.
 */
@SuppressWarnings("unused")
public final class EndOfHistoryView extends LinearLayout {
    private final TextView summary;

    public EndOfHistoryView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
        setPadding(0, dp(8), 0, dp(24));

        // Morphe header: what this device keeps, with a button to the camera's settings.
        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), 0, dp(4), 0);
        TextView tag = new TextView(context);
        tag.setText("Morphe");
        tag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tag.setTypeface(Typeface.DEFAULT_BOLD);
        tag.setTextColor(color(android.R.attr.textColorPrimary));
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(dp(10));
        pill.setColor(color(android.R.attr.colorAccent) & 0x33FFFFFF);
        tag.setBackground(pill);
        tag.setPadding(dp(8), dp(2), dp(8), dp(2));
        header.addView(tag);
        summary = new TextView(context);
        summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summary.setTextColor(color(android.R.attr.textColorSecondary));
        summary.setPadding(dp(8), 0, dp(8), 0);
        header.addView(summary, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        Button change = new Button(context, null, android.R.attr.borderlessButtonStyle);
        change.setText(str("morphe_ghome_change"));
        change.setAllCaps(false);
        change.setTextColor(color(android.R.attr.colorAccent));
        change.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), MorpheSettingsActivity.class);
            intent.putExtra(MorpheSettingsActivity.EXTRA_DEVICE_ID, EventSaver.lastDeviceId());
            v.getContext().startActivity(intent);
        });
        header.addView(change);
        addView(header, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        update();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) update();
    }

    private void update() {
        String deviceId = EventSaver.lastDeviceId();
        boolean events = CameraSettings.keepEventHistory(deviceId);
        boolean clips = CameraSettings.saveEventVideos(deviceId);
        summary.setText(!events && !clips ? str("morphe_ghome_end_nothing_saved") : str("morphe_ghome_end_saved",
                events ? str("morphe_ghome_end_events", CameraSettings.duration(CameraSettings.eventHistoryHours(deviceId))) : str("morphe_ghome_end_no_events"),
                clips ? str("morphe_ghome_end_clips", CameraSettings.duration(CameraSettings.eventVideoHours(deviceId))) : str("morphe_ghome_end_no_clips")));
    }

    private int color(int attr) {
        TypedArray array = getContext().obtainStyledAttributes(new int[]{attr});
        try {
            return array.getColor(0, 0xFF808080);
        } finally {
            array.recycle();
        }
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
