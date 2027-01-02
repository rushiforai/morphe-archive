package app.nogoogle.gboard.voice;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Path;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

import app.nogoogle.gboard.Look;

/** The button of the voice typing window that changes the microphone. It shows the one in use. */
final class MicrophoneButton {
    private final ImageView view;
    private final Microphone mic;

    /** @param done the window's Done button, which can be an icon: this one goes next to it, or at the start of a row of text buttons */
    MicrophoneButton(Microphone mic, View done, ColorStateList color) {
        this.mic = mic;
        Context c = done.getContext();
        view = new ImageView(c, null, android.R.attr.borderlessButtonStyle);
        view.setImageTintList(color);
        view.setBackground(Look.press(c, color.getDefaultColor()));
        view.setScaleType(ImageView.ScaleType.CENTER);
        view.setOnClickListener(v -> mic.toggle());
        view.setVisibility(View.GONE);
        ViewGroup row = (ViewGroup) done.getParent();
        row.addView(view, done instanceof Button ? 0 : row.indexOfChild(done),
                new LinearLayout.LayoutParams(Look.dp(c, 56), ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /** Only there while a Bluetooth headset is connected. */
    void update() {
        boolean bluetooth = mic.isBluetooth();
        view.setImageDrawable(Look.lines(view.getContext(), bluetooth ? bluetoothSign() : phone()));
        view.setContentDescription(bluetooth ? "Bluetooth microphone. Change to the phone's" : "Phone's microphone. Change to Bluetooth");
        view.setVisibility(mic.hasHeadset() ? View.VISIBLE : View.GONE);
    }

    void hide() {
        view.setVisibility(View.GONE);
    }

    private static Path bluetoothSign() {
        Path sign = new Path();
        sign.moveTo(6.5f, 7.5f);
        sign.lineTo(17, 16.5f);
        sign.lineTo(12, 21);
        sign.lineTo(12, 3);
        sign.lineTo(17, 7.5f);
        sign.lineTo(6.5f, 16.5f);
        return sign;
    }

    private static Path phone() {
        Path phone = new Path();
        phone.addRoundRect(6.5f, 3, 17.5f, 21, 2, 2, Path.Direction.CW);
        phone.moveTo(10.5f, 17.5f);
        phone.lineTo(13.5f, 17.5f);
        return phone;
    }
}
