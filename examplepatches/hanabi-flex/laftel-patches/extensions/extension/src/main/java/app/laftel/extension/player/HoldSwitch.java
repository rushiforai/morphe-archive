package app.laftel.extension.player;

import android.content.Context;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import app.laftel.extension.shared.SwitchDrawable;
import app.laftel.extension.shared.Utils;

/**
 * In-player switch of the press-and-hold speed-up (Long press speed patch), on the bottom-right
 * row of {@link PlayerOverlay}: the label "길게 눌러 배속" and a small on/off switch. It changes the
 * gesture's hold time at once (see {@link SpeedBoost}); a press already in progress is not affected.
 */
final class HoldSwitch {

    static final String LABEL = "길게 눌러 배속";

    private HoldSwitch() {
    }

    static View create(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        TextView view = MenuButtons.button(context);
        view.setText(LABEL);
        SwitchDrawable track = new SwitchDrawable(density);
        // Absolute (right), not relative: a relative drawable is left out of the width until the
        // layout direction is resolved, and the row was then placed 36dp too far right (menu-3).
        view.setCompoundDrawablesWithIntrinsicBounds(null, null, track, null);
        view.setCompoundDrawablePadding(Math.round(6 * density));
        show(view, track);
        // Announced as a switch with its state.
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                info.setChecked(SpeedBoost.isHoldOn());
            }
        });
        view.setOnClickListener(v -> {
            try {
                if (!MenuButtons.isVisible(v)) return;
                boolean on = !SpeedBoost.isHoldOn();
                if (!SpeedBoost.setHoldOn(on)) {
                    Toast.makeText(view.getContext(), "설정을 저장하지 못했습니다.", Toast.LENGTH_SHORT).show();
                }
                show(view, track);
            } catch (Throwable ex) {
                Utils.logException("Hold switch failure", ex);
            }
        });
        // The value may change while the row is not on screen.
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                show(view, track);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
            }
        });
        return view;
    }

    private static void show(TextView view, SwitchDrawable track) {
        boolean on = SpeedBoost.isHoldOn();
        track.setOn(on);
        view.setTextColor(on ? 0xFFFFFFFF : 0xB3FFFFFF);
        view.setContentDescription(LABEL + ", " + SpeedBoost.activeLabel() + (on ? ", 켜짐" : ", 꺼짐"));
    }
}
