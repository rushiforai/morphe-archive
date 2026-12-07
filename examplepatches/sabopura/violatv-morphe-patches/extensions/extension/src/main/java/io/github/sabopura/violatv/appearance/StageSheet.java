package io.github.sabopura.violatv.appearance;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.ScreenDialogs;
import io.github.sabopura.violatv.playback.Tools;

/**
 * Clear Stage's More sheet: every player tool that can be used now, four to a line, each with what it is set to. A
 * tap closes the sheet and runs the tool (a tool that flips in place, danmaku or mute, flips and stays). Edit pins
 * turns the taps into pinning: the tool tapped takes the older pin's place in the message bar, and the choice is
 * saved. The sheet rises in 280 ms and leaves in 200 ms (at once while Android's animations are off), without bounce.
 */
final class StageSheet {
    private static final int FEATURE = Features.INTERFACE_CLEAR_STAGE;
    private static final PathInterpolator RISE = new PathInterpolator(0.2f, 0, 0, 1);
    private static final PathInterpolator LEAVE = new PathInterpolator(0.4f, 0, 1, 1);
    static final int COLUMNS = 4;
    static final int CARD_DP = 100;

    private final Context context;
    private final Runnable closed;
    private final StageColors colors;
    private final Dialog dialog;
    private final LinearLayout sheet;
    private final LinearLayout grid;
    private final TextView title;
    private final TextView edit;
    private final LinearLayout foot;
    private final TextView note;
    private final List<StageButton> cards = new ArrayList<>();
    private boolean editing;
    private boolean leaving;
    /** What runs once the sheet has gone (the tool tapped). */
    private Runnable then;

    StageSheet(Context context, Runnable closed) {
        this.context = context;
        this.closed = closed;
        colors = new StageColors(context);
        dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        sheet = new LinearLayout(context);
        sheet.setOrientation(LinearLayout.VERTICAL);
        int side = dp(16);
        sheet.setPadding(side, dp(8), side, dp(16));
        GradientDrawable back = new GradientDrawable();
        back.setColor(colors.sheet);
        float corner = dp(24);
        back.setCornerRadii(new float[] {corner, corner, corner, corner, 0, 0, 0, 0});
        sheet.setBackground(back);
        sheet.setClickable(true);

        View handle = new View(context);
        GradientDrawable grip = new GradientDrawable();
        grip.setColor(colors.text2 & 0x00FFFFFF | 0x66000000);
        grip.setCornerRadius(dp(2));
        handle.setBackground(grip);
        LinearLayout.LayoutParams gripPlace = new LinearLayout.LayoutParams(dp(36), dp(4));
        gripPlace.gravity = Gravity.CENTER_HORIZONTAL;
        gripPlace.bottomMargin = dp(12);
        sheet.addView(handle, gripPlace);

        LinearLayout head = new LinearLayout(context);
        head.setGravity(Gravity.CENTER_VERTICAL);
        title = text(20, colors.text, true);
        head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        edit = text(15, colors.accent, true);
        edit.setGravity(Gravity.CENTER);
        edit.setMinHeight(dp(48));
        edit.setMinWidth(dp(48));
        edit.setPadding(dp(8), 0, dp(4), 0);
        edit.setClickable(true);
        edit.setFocusable(true);
        edit.setOnClickListener(this::editTapped);
        head.addView(edit, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams headPlace = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headPlace.leftMargin = dp(4);
        headPlace.bottomMargin = dp(8);
        sheet.addView(head, headPlace);

        grid = new LinearLayout(context);
        grid.setOrientation(LinearLayout.VERTICAL);
        sheet.addView(grid, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        foot = new LinearLayout(context);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        ImageView mark = new ImageView(context);
        mark.setImageDrawable(new StageIcon(StageIcon.PIN, colors.text2));
        foot.addView(mark, new LinearLayout.LayoutParams(dp(18), dp(18)));
        note = text(13, colors.text2, false);
        LinearLayout.LayoutParams notePlace = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        notePlace.leftMargin = dp(8);
        foot.addView(note, notePlace);
        LinearLayout.LayoutParams footPlace = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footPlace.topMargin = dp(12);
        footPlace.leftMargin = dp(4);
        sheet.addView(foot, footPlace);

        FrameLayout frame = new FrameLayout(context);
        frame.addView(sheet, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        dialog.setContentView(frame);
        dialog.setCanceledOnTouchOutside(true);
        dialog.setOnDismissListener(this::dismissed);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.setWindowAnimations(0);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.5f);
        }
    }

    /** Opens the sheet over the stream screen; [closed] runs when it goes (to read the bar's buttons again). */
    static void open(Context context, Runnable closed) {
        StageSheet shown = new StageSheet(context, closed);
        shown.fill();
        shown.dialog.show();
        ScreenDialogs.keep(shown.dialog, FEATURE);
        shown.rise();
    }

    /** Lays the cards of the tools that can be used now, and the words of the mode the sheet is in. */
    void fill() {
        boolean inRow = ClearStage.ROW.equals(ClearStage.place());
        if (inRow) editing = false;
        edit.setVisibility(inRow ? View.GONE : View.VISIBLE);
        foot.setVisibility(inRow ? View.GONE : View.VISIBLE);
        title.setText(editing ? colors.text("Edit pins", "ピンを編集") : colors.text("Player tools", "プレイヤーの操作"));
        edit.setText(editing ? colors.text("Done", "完了") : colors.text("Edit pins", "ピンを編集"));
        note.setText(editing
                ? colors.text("Tap a tool to pin or unpin it (up to two).", "押した操作をピン留め・解除します（2 つまで）。")
                : colors.text("Pinned tools sit by the message box (up to two).", "ピン留めした操作は入力欄の横に並びます（2 つまで）。"));
        List<String> pins = inRow ? java.util.Collections.emptyList() : ClearStage.pins();
        List<String> tools = new ArrayList<>();
        for (String tool : Tools.ALL) {
            if (Tools.available(tool)) tools.add(tool);
        }
        if (cards.size() != tools.size()) {
            grid.removeAllViews();
            cards.clear();
            LinearLayout line = null;
            for (int i = 0; i < tools.size(); i++) {
                if (i % COLUMNS == 0) {
                    line = new LinearLayout(context);
                    grid.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(CARD_DP)));
                }
                StageButton card = new StageButton(context, StageButton.CARD, colors);
                card.setOnClickListener(this::cardTapped);
                line.addView(card, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
                cards.add(card);
            }
            // A last line keeps its cards the width of the others.
            for (int empty = tools.size() % COLUMNS; line != null && empty != 0 && empty < COLUMNS; empty++) {
                line.addView(new View(context), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
            }
        }
        for (int i = 0; i < tools.size(); i++) {
            String tool = tools.get(i);
            Boolean pinned = editing ? Boolean.valueOf(pins.contains(tool)) : pins.contains(tool) ? Boolean.TRUE : null;
            cards.get(i).show(tool, Tools.title(tool), Tools.state(tool), Tools.active(tool), pinned);
        }
    }

    /** Edit pins or Done: the taps pin tools, or run them again. */
    void editTapped(View link) {
        try {
            editing = !editing;
            link.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            fill();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    void cardTapped(View card) {
        try {
            tapped(((StageButton) card).tool(), card);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The sheet went (a tap, back, or a tap outside it): the bar reads its buttons again. */
    void dismissed(DialogInterface gone) {
        try {
            closed.run();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    private void tapped(String tool, View card) {
        if (editing) {
            ClearStage.pin(context, tool);
            card.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
            fill();
            closed.run();
        } else if (Tools.flips(tool)) {
            Tools.tap(tool, card);
            fill();
            closed.run();
        } else {
            leave(() -> Tools.tap(tool, card));
        }
    }

    /** Starts the sheet below the screen; once it has a height, it rises from there. */
    private void rise() {
        if (!ValueAnimator.areAnimatorsEnabled()) return;
        sheet.setTranslationY(dp(480));
        sheet.post(this::rising);
    }

    void rising() {
        sheet.setTranslationY(sheet.getHeight());
        sheet.animate().translationY(0).setDuration(280).setInterpolator(RISE).start();
    }

    /** Lowers the sheet, closes it, then runs [after]. */
    private void leave(Runnable after) {
        if (leaving) return;
        leaving = true;
        then = after;
        if (!ValueAnimator.areAnimatorsEnabled()) {
            gone();
            return;
        }
        sheet.animate().translationY(sheet.getHeight()).setDuration(200).setInterpolator(LEAVE).withEndAction(this::gone).start();
    }

    /** The sheet is down: it closes, and the tool tapped runs. */
    void gone() {
        try {
            dialog.dismiss();
            then.run();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    private TextView text(float size, int color, boolean semibold) {
        TextView view = new TextView(context);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTextColor(color);
        view.setTypeface(semibold ? colors.semibold : colors.regular);
        return view;
    }

    private int dp(float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
