package app.streamiocast.extension;

import static app.streamiocast.extension.CastUi.ACCENT;
import static app.streamiocast.extension.CastUi.FAINT;
import static app.streamiocast.extension.CastUi.TEXT;
import static app.streamiocast.extension.CastUi.TEXT_DIM;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Collections;
import java.util.List;

/**
 * The device list in the style of the standard Cast dialog: "Cast to", a thin bar while it searches,
 * one row per device (TV icon, name, status line), the connected device highlighted, and the actions
 * at the bottom.
 */
final class CastDevicesView extends LinearLayout {
    private static final String SAME_WIFI = "\nYour phone and the TV or Chromecast need to be on the same Wi-Fi.";

    /** One device row. */
    static final class Device {
        final String id;
        final String name;
        /** Status line under the name; null for "Available". */
        final String description;
        final boolean connected;
        final boolean connecting;

        Device(String id, String name, String description, boolean connected, boolean connecting) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.connected = connected;
            this.connecting = connecting;
        }
    }

    interface Listener {
        void onDevice(Device device);

        void onPlayOnPhone();

        void onStopCasting();

        void onCancel();
    }

    private final Listener listener;
    private final ProgressBar searching;
    private final LinearLayout rows;
    private final TextView empty;
    private final TextView stopButton;
    /** Shown under "No ... found" once the search is over; null for none. */
    private String hint;

    CastDevicesView(Context context, Listener listener) {
        super(context);
        this.listener = listener;
        setOrientation(VERTICAL);
        CastUi.styleCard(this);

        TextView title = CastUi.text(context, 20, TEXT, true);
        title.setText("Cast to");
        title.setPadding(dp(24), dp(22), dp(24), dp(10));
        addView(title);

        searching = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        searching.setIndeterminate(true);
        searching.setIndeterminateTintList(ColorStateList.valueOf(ACCENT));
        LayoutParams barParams = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(4));
        barParams.leftMargin = dp(24);
        barParams.rightMargin = dp(24);
        addView(searching, barParams);

        ScrollView scroll = new ScrollView(context);
        FrameLayout listFrame = new FrameLayout(context);
        rows = new LinearLayout(context);
        rows.setOrientation(VERTICAL);
        rows.setPadding(0, dp(6), 0, dp(6));
        listFrame.addView(rows);
        empty = CastUi.text(context, 14, TEXT_DIM, false);
        empty.setPadding(dp(24), dp(14), dp(24), dp(14));
        listFrame.addView(empty);
        scroll.addView(listFrame);
        addView(scroll, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.setPadding(dp(12), dp(4), dp(12), dp(14));
        actions.addView(CastUi.textButton(context, "Play on this phone", v -> listener.onPlayOnPhone()));
        actions.addView(new View(context), new LayoutParams(0, 1, 1));
        stopButton = CastUi.textButton(context, "Stop casting", v -> listener.onStopCasting());
        actions.addView(stopButton);
        actions.addView(CastUi.textButton(context, "Cancel", v -> listener.onCancel()));
        addView(actions);

        setDevices(Collections.emptyList(), true);
    }

    /** What the search saw, for when it found nothing; call before {@link #setDevices}. */
    void setHint(String hint) {
        this.hint = hint;
    }

    /** Shows the devices; {@code scanning} shows the bar and, with no device, the searching text. */
    void setDevices(List<Device> devices, boolean scanning) {
        rows.removeAllViews();
        boolean casting = false;
        for (Device device : devices) {
            rows.addView(row(device));
            casting |= device.connected || device.connecting;
        }
        empty.setVisibility(devices.isEmpty() ? VISIBLE : GONE);
        String text = (scanning ? "Searching for devices…" : "No TVs or Cast devices found.") + SAME_WIFI;
        if (!scanning && hint != null) text += "\n\n" + hint;
        empty.setText(text);
        searching.setVisibility(scanning ? VISIBLE : INVISIBLE);
        stopButton.setVisibility(casting ? VISIBLE : GONE);
    }

    private View row(Device device) {
        Context context = getContext();
        boolean active = device.connected || device.connecting;
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(10), dp(20), dp(10));
        row.setMinimumHeight(dp(64));
        row.setBackground(CastUi.ripple(null, CastUi.rounded(Color.WHITE, 0)));
        row.setOnClickListener(v -> listener.onDevice(device));
        row.setContentDescription(device.name);

        FrameLayout iconFrame = new FrameLayout(context);
        iconFrame.setBackground(CastUi.circle(active ? ACCENT : FAINT));
        ImageView icon = CastUi.icon(context, "streamiocast_tv", TEXT);
        if (icon.getDrawable() == null) CastUi.setIcon(icon, "tv");
        iconFrame.addView(icon, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        row.addView(iconFrame, new LayoutParams(dp(44), dp(44)));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(VERTICAL);
        texts.setPadding(dp(16), 0, 0, 0);
        texts.addView(line(16, TEXT, true, device.name));
        texts.addView(line(13, active ? ACCENT : TEXT_DIM, false, device.connecting ? "Connecting…"
                : device.connected ? "Connected"
                : TextUtils.isEmpty(device.description) ? "Available" : device.description));
        row.addView(texts, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        if (device.connecting) {
            ProgressBar spinner = new ProgressBar(context);
            spinner.setIndeterminateTintList(ColorStateList.valueOf(ACCENT));
            row.addView(spinner, new LayoutParams(dp(22), dp(22)));
        }
        return row;
    }

    private TextView line(int sp, int color, boolean bold, String text) {
        TextView view = CastUi.text(getContext(), sp, color, bold);
        view.setText(text);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        return view;
    }

    private int dp(int value) {
        return CastUi.dp(getContext(), value);
    }
}
