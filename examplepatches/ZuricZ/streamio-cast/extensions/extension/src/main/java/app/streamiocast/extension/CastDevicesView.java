package app.streamiocast.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/**
 * The device list in the style of the standard Cast dialog: "Cast to", a thin bar while it searches,
 * one row per device (TV icon, name, status line), the connected device highlighted, and the actions
 * at the bottom. Dark, with Stremio's accent and font. Framework views only.
 */
final class CastDevicesView extends LinearLayout {
    private static final int CARD = 0xFF1E1C26;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_DIM = 0x99FFFFFF;
    private static final int ICON_BACKGROUND = 0x1FFFFFFF;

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
    private final Typeface regular;
    private final Typeface bold;
    private final ProgressBar searching;
    private final LinearLayout rows;
    private final TextView empty;
    private final TextView stopButton;

    CastDevicesView(Context context, Listener listener) {
        super(context);
        this.listener = listener;
        regular = font(context, "plusjakartasans_medium", Typeface.DEFAULT);
        bold = font(context, "plusjakartasans_bold", Typeface.DEFAULT_BOLD);
        setOrientation(VERTICAL);
        GradientDrawable card = new GradientDrawable();
        card.setColor(CARD);
        card.setCornerRadius(dp(24));
        setBackground(card);
        setClipToOutline(true);

        TextView title = text(20, TEXT, bold);
        title.setText("Cast to");
        title.setPadding(dp(24), dp(22), dp(24), dp(10));
        addView(title);

        searching = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        searching.setIndeterminate(true);
        searching.setIndeterminateTintList(ColorStateList.valueOf(CastRemoteView.ACCENT));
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
        empty = text(14, TEXT_DIM, regular);
        empty.setText("Searching for devices…\nYour phone and the Chromecast need to be on the same Wi-Fi.");
        empty.setPadding(dp(24), dp(14), dp(24), dp(14));
        listFrame.addView(empty);
        scroll.addView(listFrame);
        LayoutParams scrollParams = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
        addView(scroll, scrollParams);

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.setPadding(dp(12), dp(4), dp(12), dp(14));
        actions.addView(action("Play on this phone", v -> listener.onPlayOnPhone()));
        View space = new View(context);
        actions.addView(space, new LayoutParams(0, 1, 1));
        stopButton = action("Stop casting", v -> listener.onStopCasting());
        actions.addView(stopButton);
        actions.addView(action("Cancel", v -> listener.onCancel()));
        addView(actions);

        setDevices(java.util.Collections.emptyList(), true);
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
        empty.setText(scanning
                ? "Searching for devices…\nYour phone and the Chromecast need to be on the same Wi-Fi."
                : "No Cast devices found.\nYour phone and the Chromecast need to be on the same Wi-Fi.");
        searching.setVisibility(scanning ? VISIBLE : INVISIBLE);
        stopButton.setVisibility(casting ? VISIBLE : GONE);
    }

    private View row(Device device) {
        boolean active = device.connected || device.connecting;
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(10), dp(20), dp(10));
        row.setMinimumHeight(dp(64));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, new GradientDrawable() {{
            setColor(0xFFFFFFFF);
        }}));
        row.setOnClickListener(v -> listener.onDevice(device));
        row.setContentDescription(device.name);

        FrameLayout iconFrame = new FrameLayout(getContext());
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(active ? CastRemoteView.ACCENT : ICON_BACKGROUND);
        iconFrame.setBackground(circle);
        ImageView icon = new ImageView(getContext());
        icon.setImageTintList(ColorStateList.valueOf(TEXT));
        int id = drawable("streamiocast_tv");
        if (id == 0) id = drawable("tv");
        if (id != 0) {
            try {
                icon.setImageResource(id);
            } catch (RuntimeException e) {
                Log.w(CastHook.TAG, "Device icon failed", e);
            }
        }
        iconFrame.addView(icon, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        row.addView(iconFrame, new LayoutParams(dp(44), dp(44)));

        LinearLayout texts = new LinearLayout(getContext());
        texts.setOrientation(VERTICAL);
        texts.setPadding(dp(16), 0, 0, 0);
        TextView name = text(16, TEXT, bold);
        name.setText(device.name);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(name);
        TextView status = text(13, active ? CastRemoteView.ACCENT : TEXT_DIM, regular);
        status.setText(device.connecting ? "Connecting…"
                : device.connected ? "Connected"
                : TextUtils.isEmpty(device.description) ? "Available" : device.description);
        status.setSingleLine(true);
        status.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(status);
        row.addView(texts, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        if (device.connecting) {
            ProgressBar spinner = new ProgressBar(getContext());
            spinner.setIndeterminateTintList(ColorStateList.valueOf(CastRemoteView.ACCENT));
            row.addView(spinner, new LayoutParams(dp(22), dp(22)));
        }
        return row;
    }

    private TextView action(String label, OnClickListener click) {
        TextView view = text(14, CastRemoteView.ACCENT, bold);
        view.setText(label);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(dp(48));
        view.setPadding(dp(12), 0, dp(12), 0);
        view.setOnClickListener(click);
        view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, new GradientDrawable() {{
            setColor(0xFFFFFFFF);
            setCornerRadius(dp(20));
        }}));
        return view;
    }

    private int drawable(String name) {
        return getResources().getIdentifier(name, "drawable", getContext().getPackageName());
    }

    private TextView text(int sp, int color, Typeface typeface) {
        TextView view = new TextView(getContext());
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setTypeface(typeface);
        return view;
    }

    private static Typeface font(Context context, String name, Typeface fallback) {
        try {
            int id = context.getResources().getIdentifier(name, "font", context.getPackageName());
            if (id != 0) return context.getResources().getFont(id);
        } catch (RuntimeException e) {
            Log.w(CastHook.TAG, "Font " + name + " failed", e);
        }
        return fallback;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
