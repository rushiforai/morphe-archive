package app.southstar21.extension.instagram.menu;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.instagram.menu.ProfileSettingsButton;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.instagram.menu.WhatsNew;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Button in the profile page's top bar, next to the Threads and menu buttons, that opens
 * the southstar21 Patches menu.
 */
@SuppressLint("ViewConstructor")
public final class ProfileSettingsButton extends View {
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knob = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;

    private ProfileSettingsButton(Activity activity) {
        super(activity);
        density = activity.getResources().getDisplayMetrics().density;
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeWidth(1.8f * density);
        knob.setStyle(Paint.Style.STROKE);
        knob.setStrokeWidth(1.8f * density);
        setContentDescription(Tr.t("southstar21 Patches"));
        setClickable(true);
        setOnClickListener(v -> SettingsMenu.show(activity, this));
    }

    /**
     * Adds the button to the profile top bar if it's showing and doesn't have it yet.
     * Cheap enough to call repeatedly: Instagram rebuilds that bar on some refreshes.
     */
    public static void ensureInstalled(Activity activity) {
        Resources res = activity.getResources();
        int buttonsId = res.getIdentifier("right_action_bar_buttons", "id", "com.instagram.android");
        if (buttonsId == 0) return;
        View found = activity.findViewById(buttonsId);
        if (!(found instanceof LinearLayout)) return;
        LinearLayout buttons = (LinearLayout) found;
        for (int i = 0; i < buttons.getChildCount(); i++) {
            if (buttons.getChildAt(i) instanceof ProfileSettingsButton) return;
        }
        if (buttons.getChildCount() == 0) return;

        // Same size as Instagram's own buttons in this bar. Their layout params can be
        // match_parent/weighted, so use the measured width.
        View ref = buttons.getChildAt(0);
        float density = res.getDisplayMetrics().density;
        int width = ref.getWidth() > 0 ? ref.getWidth() : Dims.dp(density, 48);
        ProfileSettingsButton button = new ProfileSettingsButton(activity);
        button.setColor(iconColor(activity));
        buttons.addView(button, 0, new LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /** Look's color for the bar's icons, or the profile username's, which Instagram uses for them too. */
    private static int iconColor(Activity activity) {
        int look = app.southstar21.extension.instagram.look.TopBarIcons.color(activity);
        if (look != 0) return look;
        int titleId = activity.getResources().getIdentifier("action_bar_title", "id", "com.instagram.android");
        View title = titleId == 0 ? null : activity.findViewById(titleId);
        if (title instanceof TextView) return ((TextView) title).getCurrentTextColor();
        int mode = activity.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return mode == android.content.res.Configuration.UI_MODE_NIGHT_YES ? Color.WHITE : Color.BLACK;
    }

    private void setColor(int color) {
        line.setColor(color);
        knob.setColor(color);
        invalidate();
    }

    /** Dims while pressed and fades back on release, like a bar button on iOS. */
    @Override
    public boolean onTouchEvent(android.view.MotionEvent event) {
        switch (event.getActionMasked()) {
            case android.view.MotionEvent.ACTION_DOWN:
                animate().cancel();
                setAlpha(0.3f);
                break;
            case android.view.MotionEvent.ACTION_UP:
            case android.view.MotionEvent.ACTION_CANCEL:
                animate().alpha(1f).setDuration(250).start();
                break;
            default:
                break;
        }
        return super.onTouchEvent(event);
    }

    /** A "sliders" icon: three lines with a knob on each, a little under Instagram's 24dp box like its neighbours. */
    @Override
    protected void onDraw(Canvas canvas) {
        float size = 22 * density;
        WhatsNew.drawSliders(canvas, (getWidth() - size) / 2f, (getHeight() - size) / 2f, size, line, knob, null);
    }
}
