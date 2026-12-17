/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4891
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.casting;

import static app.morphe.extension.shared.ui.Dim.dp;
import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.text.NumberFormat;

import app.morphe.extension.shared.cast.CastDeviceFinder;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.ui.SheetBottomDialog;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

/** Lists local speakers and provides a separate entry point to the standard Google Cast menu. */
final class SpeakerBottomSheet {
    private static final int SHEET_COLOR = 0xDE212121;
    private static final int ROW_COLOR = 0x18FFFFFF;
    private static final int ICON_BACKGROUND_COLOR = 0x20FFFFFF;
    private static final int PRIMARY_TEXT_COLOR = Color.WHITE;
    private static final int SECONDARY_TEXT_COLOR = 0xFFCCCCCC;
    private static final int ACCENT_COLOR = 0xFF66B9FF;
    private static final int DISCONNECT_COLOR = 0xFFFF817A;
    private static final int SLIDE_ANIMATION_MILLIS = 200;
    private static final int MAX_LIST_HEIGHT_PERCENT = 40;
    private static final int MAX_VOLUME = 100;
    private static final int ANDROID_17 = 37;

    private static final String ICON_SPEAKER = "rvx_music_casting_speaker";
    private static final String ICON_VOLUME = "rvx_music_casting_volume";
    private static final String ICON_CAST = "rvx_music_casting_cast";
    private static final String ICON_CHEVRON = "rvx_music_casting_chevron";

    @Nullable
    private static SpeakerBottomSheet currentSheet;

    private final Context context;
    private final SheetBottomDialog.SlideDialog dialog;
    private final TextView statusView;
    private final FrameLayout activeCard;
    private final TextView speakersHeader;
    private final LinearLayout deviceList;
    private final ScrollView speakerScroll;
    private final LinearLayout permissionActions;
    private final NumberFormat volumeFormat = NumberFormat.getPercentInstance();
    private final ViewTreeObserver.OnWindowFocusChangeListener permissionObserver = hasFocus -> {
        if (hasFocus) refreshDiscovery();
    };

    @Nullable
    private Speaker displayedDevice;
    @Nullable
    private SeekBar volumeSeekBar;
    @Nullable
    private TextView volumeLabel;
    @Nullable
    private CastDeviceFinder castDeviceFinder;
    @Nullable
    private Runnable afterDismiss;

    static void show(View castButton) {
        if (currentSheet == null) {
            new SpeakerBottomSheet(castButton).open();
        }
    }

    private SpeakerBottomSheet(View castButton) {
        context = castButton.getContext();

        LinearLayout sheet = SheetBottomDialog.createMainLayout(context, SHEET_COLOR);
        sheet.setPadding(dp(20), 0, dp(20), dp(24));
        dialog = SheetBottomDialog.createSlideDialog(context, sheet, SLIDE_ANIMATION_MILLIS);
        dialog.setOnDismissListener(d -> close());

        sheet.addView(text(str("rvx_music_casting_sheet_title"), 19, PRIMARY_TEXT_COLOR, true),
                withMargins(dp(16), 0));
        statusView = text("", 13, SECONDARY_TEXT_COLOR, false);
        sheet.addView(statusView, withMargins(dp(2), dp(12)));

        activeCard = new FrameLayout(context);
        activeCard.setVisibility(View.GONE);
        sheet.addView(activeCard, withMargins(0, dp(16)));

        speakersHeader = text(str("rvx_music_casting_speakers_header"), 12, SECONDARY_TEXT_COLOR, true);
        speakersHeader.setAllCaps(true);
        sheet.addView(speakersHeader, withMargins(0, dp(8)));

        deviceList = new LinearLayout(context);
        deviceList.setOrientation(LinearLayout.VERTICAL);
        speakerScroll = createSpeakerScroll();
        speakerScroll.addView(deviceList);
        sheet.addView(speakerScroll, matchWidth());

        permissionActions = createPermissionActions();
        permissionActions.setVisibility(View.GONE);
        sheet.addView(permissionActions, matchWidth());

        View googleCastRow = row(ICON_CAST, str("rvx_music_casting_google_cast"),
                str("rvx_music_casting_google_cast_summary"), chevron());
        googleCastRow.setOnClickListener(v ->
                dismissThen(() -> castButton.post(() -> CastingPatch.openCastDialog(castButton))));
        sheet.addView(googleCastRow, withMargins(dp(8), 0));
    }

    private ScrollView createSpeakerScroll() {
        ScrollView scroll = new ScrollView(context) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int cap = Dim.getScreenHeight() * MAX_LIST_HEIGHT_PERCENT / 100;
                int height = MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.UNSPECIFIED
                        ? cap : Math.min(cap, MeasureSpec.getSize(heightMeasureSpec));
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST));
            }
        };
        scroll.setVerticalScrollBarEnabled(false);
        return scroll;
    }

    private LinearLayout createPermissionActions() {
        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.VERTICAL);

        TextView allow = action(str("rvx_music_casting_permission_request"), ACCENT_COLOR);
        allow.setOnClickListener(v -> CastDeviceFinder.requestLocalNetworkPermission(this::refreshDiscovery));
        actions.addView(allow, withMargins(0, dp(8)));

        TextView settings = action(str("rvx_music_casting_permission_settings"), PRIMARY_TEXT_COLOR);
        settings.setOnClickListener(v -> context.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.getPackageName(), null))));
        actions.addView(settings, withMargins(0, dp(8)));
        return actions;
    }

    private void open() {
        dialog.show();
        currentSheet = this;
        SpeakerManager.setVolumeListener(this::showVolume);
        SpeakerManager.setRouteListener(this::showDevices);
        refreshDiscovery();

        Window window = dialog.getWindow();
        if (window != null) {
            window.getDecorView().getViewTreeObserver().addOnWindowFocusChangeListener(permissionObserver);
        }
    }

    private void close() {
        Window window = dialog.getWindow();
        if (window != null) {
            window.getDecorView().getViewTreeObserver().removeOnWindowFocusChangeListener(permissionObserver);
        }
        stopDiscovery();
        SpeakerManager.setVolumeListener(null);
        SpeakerManager.setRouteListener(null);
        currentSheet = null;

        if (afterDismiss != null) {
            afterDismiss.run();
        }
    }

    private void dismissThen(Runnable action) {
        if (afterDismiss == null) {
            afterDismiss = action;
            dialog.dismiss();
        }
    }

    private void refreshDiscovery() {
        if (currentSheet != this) return;

        // Older targets retain the implicit local network grant from INTERNET.
        boolean allowed = context.getApplicationInfo().targetSdkVersion < ANDROID_17
                || CastDeviceFinder.hasLocalNetworkPermission(context);
        permissionActions.setVisibility(allowed ? View.GONE : View.VISIBLE);
        speakersHeader.setVisibility(allowed ? View.VISIBLE : View.GONE);
        speakerScroll.setVisibility(allowed ? View.VISIBLE : View.GONE);
        if (allowed) {
            if (castDeviceFinder == null) startDiscovery();
        } else {
            stopDiscovery();
        }
        showDevices();
    }

    private void startDiscovery() {
        CastSpeaker.clearFound();
        castDeviceFinder = new CastDeviceFinder(context, true, device -> {
            CastSpeaker.onFound(device);
            showDevices();
        });
        castDeviceFinder.start();
        SonosDiscovery.setListener(devices -> Utils.runOnMainThread(this::showDevices));
        SonosDiscovery.startSearch();
    }

    private void stopDiscovery() {
        if (castDeviceFinder != null) {
            SonosDiscovery.setListener(null);
            SonosDiscovery.stopSearch();
            castDeviceFinder.stop();
            castDeviceFinder = null;
        }
    }

    private void showDevices() {
        if (currentSheet != this) return;

        Speaker activeDevice = SpeakerManager.getActiveDevice();
        updateActiveCard(activeDevice);
        deviceList.removeAllViews();
        if (castDeviceFinder == null) {
            statusView.setText(str("rvx_music_casting_permission_required"));
            return;
        }

        for (Speaker device : SonosDiscovery.getDevices()) {
            addSpeaker(device, activeDevice);
        }
        for (Speaker device : CastSpeaker.getFound()) {
            addSpeaker(device, activeDevice);
        }

        statusView.setText(activeDevice == null
                ? str(deviceList.getChildCount() == 0
                        ? "rvx_music_casting_searching" : "rvx_music_casting_choose_speaker")
                : str("rvx_music_casting_to", activeDevice.name()));
    }

    private void addSpeaker(Speaker device, @Nullable Speaker activeDevice) {
        boolean isActive = activeDevice != null && activeDevice.id().equals(device.id());
        View trailing = isActive ? text(str("rvx_music_casting_active"), 12, ACCENT_COLOR, true) : chevron();
        View speaker = row(iconName(device), device.name(), device.description(), trailing);
        if (isActive) {
            ((GradientDrawable) speaker.getBackground()).setStroke(dp(1), ACCENT_COLOR);
        } else {
            speaker.setOnClickListener(v -> dismissThen(() -> SpeakerManager.connect(device)));
        }
        deviceList.addView(speaker, withMargins(0, dp(8)));
    }

    private void updateActiveCard(@Nullable Speaker device) {
        if (displayedDevice == device) return;
        displayedDevice = device;

        activeCard.removeAllViews();
        volumeLabel = null;
        volumeSeekBar = null;
        activeCard.setVisibility(device == null ? View.GONE : View.VISIBLE);
        if (device != null) {
            activeCard.addView(activeDeviceCard(device));
        }
    }

    private View activeDeviceCard(Speaker device) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedBackground(ROW_COLOR, 12));
        card.setPadding(dp(14), dp(14), dp(14), dp(10));

        TextView disconnect = action(str("rvx_music_casting_disconnect"), DISCONNECT_COLOR);
        disconnect.setOnClickListener(v -> dismissThen(SpeakerManager::disconnect));
        card.addView(rowContent(iconName(device), device.name(), str("rvx_music_casting_connected"),
                ACCENT_COLOR, disconnect), matchWidth());
        card.addView(volumeControls(), withMargins(dp(10), 0));
        return card;
    }

    private View volumeControls() {
        LinearLayout volumeRow = new LinearLayout(context);
        volumeRow.setGravity(Gravity.CENTER_VERTICAL);
        volumeRow.addView(icon(ICON_VOLUME, SECONDARY_TEXT_COLOR), new LinearLayout.LayoutParams(dp(20), dp(20)));

        int volume = Math.max(0, SpeakerManager.getSpeakerVolume());
        SeekBar seekBar = new SeekBar(context);
        seekBar.setContentDescription(str("rvx_music_casting_volume_label"));
        seekBar.setMax(MAX_VOLUME);
        seekBar.setProgress(volume);
        seekBar.setProgressTintList(ColorStateList.valueOf(PRIMARY_TEXT_COLOR));
        seekBar.setThumbTintList(ColorStateList.valueOf(PRIMARY_TEXT_COLOR));
        volumeRow.addView(seekBar, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView label = text(volumeText(volume), 12, PRIMARY_TEXT_COLOR, true);
        label.setMinWidth(dp(36));
        label.setGravity(Gravity.END);
        volumeRow.addView(label);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) {
                    label.setText(volumeText(progress));
                    SpeakerManager.setSpeakerVolume(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
        volumeSeekBar = seekBar;
        volumeLabel = label;
        return volumeRow;
    }

    private void showVolume(int volume) {
        if (volumeSeekBar != null && volumeLabel != null) {
            volumeSeekBar.setProgress(volume);
            volumeLabel.setText(volumeText(volume));
        }
    }

    private String volumeText(int volume) {
        return volumeFormat.format((double) volume / MAX_VOLUME);
    }

    private static String iconName(Speaker device) {
        return device instanceof CastSpeaker ? ICON_CAST : ICON_SPEAKER;
    }

    private View row(String iconName, String title, String subtitle, View trailing) {
        LinearLayout row = rowContent(iconName, title, subtitle, SECONDARY_TEXT_COLOR, trailing);
        row.setBackground(roundedBackground(ROW_COLOR, 10));
        row.setPadding(dp(14), dp(10), dp(14), dp(10));
        return row;
    }

    private LinearLayout rowContent(String iconName, String title, String subtitle, int subtitleColor, View trailing) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout iconCircle = new FrameLayout(context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(ICON_BACKGROUND_COLOR);
        iconCircle.setBackground(circle);
        iconCircle.addView(icon(iconName, PRIMARY_TEXT_COLOR),
                new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
        row.addView(iconCircle, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = text(title, 15, PRIMARY_TEXT_COLOR, true);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(titleView);
        TextView subtitleView = text(subtitle, 12, subtitleColor, false);
        subtitleView.setMaxLines(2);
        subtitleView.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(subtitleView);
        LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        textsParams.setMarginStart(dp(12));
        textsParams.setMarginEnd(dp(8));
        row.addView(texts, textsParams);

        row.addView(trailing);
        return row;
    }

    private View chevron() {
        View chevron = icon(ICON_CHEVRON, SECONDARY_TEXT_COLOR);
        chevron.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        return chevron;
    }

    private ImageView icon(String drawableName, int color) {
        Drawable drawable = context.getDrawable(ResourceUtils.getDrawableIdentifier(drawableName)).mutate();
        drawable.setTint(color);
        ImageView view = new ImageView(context);
        view.setImageDrawable(drawable);
        return view;
    }

    private TextView action(String label, int color) {
        TextView view = text(label, 13, color, true);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(dp(48));
        view.setBackground(roundedBackground(ICON_BACKGROUND_COLOR, 12));
        view.setPadding(dp(12), dp(6), dp(12), dp(6));
        return view;
    }

    private TextView text(String value, float sizeSp, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return view;
    }

    private static GradientDrawable roundedBackground(int color, int radiusDp) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radiusDp));
        return background;
    }

    private static LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static LinearLayout.LayoutParams withMargins(int top, int bottom) {
        LinearLayout.LayoutParams params = matchWidth();
        params.topMargin = top;
        params.bottomMargin = bottom;
        return params;
    }
}
