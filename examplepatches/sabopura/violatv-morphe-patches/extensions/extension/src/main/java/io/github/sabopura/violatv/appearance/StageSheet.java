package io.github.sabopura.violatv.appearance;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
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
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.ScreenDialogs;
import io.github.sabopura.violatv.playback.Tools;

/**
 * Clear Stage's More sheet. Keep adjustments within thumb reach below the tools.
 * In Edit pins every available tool becomes a pinnable card, including speed and danmaku.
 */
final class StageSheet {
    private static final int FEATURE = Features.INTERFACE_CLEAR_STAGE;
    private static final PathInterpolator RISE = new PathInterpolator(0.2f, 0, 0, 1);
    private static final PathInterpolator LEAVE = new PathInterpolator(0.4f, 0, 1, 1);
    static int columns(int count, int widthDp) {
        if (count <= 3) return Math.max(1, count);
        if (widthDp < 360 && count == 4) return 2;
        if (widthDp < 360 && count == 8) return 3;
        if (count == 4 || count == 7 || count == 8 || count > 8 && widthDp >= 480) return 4;
        return 3;
    }

    // The icon stays at 24dp. Only the three possible lines of text grow (StageButton caps them at 120%).
    static int cardHeightDp(float fontScale) {
        return 100 + Math.round(60 * (Math.max(1f, Math.min(1.2f, fontScale)) - 1));
    }

    private final Context context;
    private final Runnable closed;
    private final StageColors colors;
    private final Dialog dialog;
    private final LinearLayout sheet;
    private final LinearLayout grid;
    private final LinearLayout adjustments;
    private final View player;
    private final Object presenter;
    private StageScale speed;
    private boolean catchUp;
    private final Runnable syncSpeed = this::syncSpeed;
    private final TextView title;
    private final TextView edit;
    private final TextView visibility;
    private boolean managing;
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
        player = Tools.player();
        presenter = Tools.presenter();
        colors = new StageColors(context);
        dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        sheet = new LinearLayout(context);
        sheet.setOrientation(LinearLayout.VERTICAL);
        Configuration config = context.getResources().getConfiguration();
        int side = dp(config.screenWidthDp < 360 ? 8 : 16);
        sheet.setPadding(side, dp(8), side, dp(16));
        GradientDrawable back = new GradientDrawable();
        back.setColor(colors.sheet);
        float corner = dp(24);
        back.setCornerRadii(new float[] {corner, corner, corner, corner, 0, 0, 0, 0});
        sheet.setBackground(back);
        sheet.setClickable(true);

        View handle = new View(context);
        handle.setBackground(StageScale.round(colors.text2 & 0x00FFFFFF | 0x66000000, dp(2)));
        LinearLayout.LayoutParams gripPlace = new LinearLayout.LayoutParams(dp(36), dp(4));
        gripPlace.gravity = Gravity.CENTER_HORIZONTAL;
        gripPlace.bottomMargin = dp(12);
        sheet.addView(handle, gripPlace);

        LinearLayout head = new LinearLayout(context);
        head.setGravity(Gravity.CENTER_VERTICAL);
        title = text(20, colors.text, true);
        head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        visibility = text(14, colors.accent, true);
        visibility.setGravity(Gravity.CENTER);
        visibility.setMinHeight(dp(48));
        visibility.setPadding(dp(6), 0, dp(6), 0);
        visibility.setFocusable(true);
        visibility.setOnClickListener(this::visibilityTapped);
        head.addView(visibility);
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
        adjustments = new LinearLayout(context);
        adjustments.setOrientation(LinearLayout.VERTICAL);
        adjustments.setPadding(dp(2), 0, dp(2), 0);
        ScrollView scroll = new ScrollView(context);
        boolean compact = config.screenHeightDp < 400;
        if (compact) {
            // In split screen even the controls alone may be taller than the window.
            LinearLayout body = new LinearLayout(context);
            body.setOrientation(LinearLayout.VERTICAL);
            body.addView(adjustments);
            body.addView(grid);
            scroll.addView(body);
        } else {
            scroll.addView(grid, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (!compact) sheet.addView(adjustments);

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
            window.setDimAmount(0.24f);
        }
    }

    /** Opens the sheet over the stream screen; [closed] runs when it goes (to read the bar's buttons again). */
    static void open(Context context, Runnable closed) {
        StageSheet shown = new StageSheet(context, closed);
        shown.fill();
        shown.dialog.show();
        ScreenDialogs.keep(shown.dialog, FEATURE);
        shown.sheet.postDelayed(shown.syncSpeed, 1000);
        shown.rise();
    }

    // Live playback can automatically return to 1x, or the stream can switch while the sheet is open.
    void syncSpeed() {
        try {
            if (!dialog.isShowing() || leaving) return;
            if (!ClearStage.on() || !Tools.samePlayer(player, presenter)) {
                dialog.dismiss();
                return;
            }
            if (managing) {
                sheet.postDelayed(syncSpeed, 1000);
                return;
            }
            if (catchUp != ((editing || MenuVisibility.includes(Tools.CATCH_UP)) && Tools.available(Tools.CATCH_UP))) fill();
            else if (catchUp) {
                for (StageButton card : cards) {
                    if (Tools.CATCH_UP.equals(card.tool())) card.refreshDetail(Tools.state(Tools.CATCH_UP));
                }
            }
            if (speed != null) speed.show(Tools.state(Tools.SPEED));
            sheet.postDelayed(syncSpeed, 1000);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Lays the cards of the tools that can be used now, and the words of the mode the sheet is in. */
    void fill() {
        boolean inRow = ClearStage.ROW.equals(ClearStage.place());
        if (inRow) editing = false;
        visibility.setVisibility(editing ? View.GONE : View.VISIBLE);
        visibility.setText(colors.text("Show tools", "表示項目"));
        edit.setVisibility(inRow ? View.GONE : View.VISIBLE);
        foot.setVisibility(editing ? View.VISIBLE : View.GONE);
        title.setText(editing ? colors.text("Edit pins", "ピンを編集") : colors.text("Player tools", "プレイヤーの操作"));
        edit.setText(editing ? colors.text("Done", "完了") : colors.text("Pins", "ピン"));
        note.setText(colors.text("Tap a tool to pin or unpin it (up to two).", "タップでピン留め・解除（最大2つ）"));
        List<String> pins = inRow ? java.util.Collections.emptyList() : ClearStage.pins();
        List<String> tools = new ArrayList<>();
        for (String tool : Tools.ALL) {
            if ((editing || MenuVisibility.includes(tool)) && Tools.available(tool)) tools.add(tool);
        }
        boolean hasSpeed = !editing && tools.remove(Tools.SPEED);
        catchUp = tools.contains(Tools.CATCH_UP);
        if (hasSpeed != (speed != null)) {
            adjustments.removeAllViews();
            speed = null;
            if (hasSpeed) speedControl();
        }
        if (speed != null) speed.show(Tools.state(Tools.SPEED));
        if (tools.isEmpty() && !hasSpeed && !editing) {
            cards.clear();
            grid.removeAllViews();
            TextView empty = text(14, colors.text2, false);
            empty.setText(colors.text("No tools to show. Choose Show tools to edit the list.", "表示できる操作がありません。「表示項目」で選べます。"));
            empty.setPadding(dp(8), dp(12), dp(8), dp(18));
            grid.addView(empty);
            return;
        }
        if (cards.size() != tools.size() || tools.isEmpty()) {
            Configuration config = context.getResources().getConfiguration();
            int columns = columns(tools.size(), config.screenWidthDp);
            int height = dp(cardHeightDp(config.fontScale));
            grid.removeAllViews();
            cards.clear();
            LinearLayout line = null;
            for (int i = 0; i < tools.size(); i++) {
                if (i % columns == 0) {
                    line = new LinearLayout(context);
                    grid.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height));
                }
                StageButton card = new StageButton(context, StageButton.CARD, colors);
                card.setOnClickListener(this::cardTapped);
                line.addView(card, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
                cards.add(card);
            }
        }
        for (int i = 0; i < tools.size(); i++) {
            String tool = tools.get(i);
            Boolean pinned = editing ? Boolean.valueOf(pins.contains(tool)) : pins.contains(tool) ? Boolean.TRUE : null;
            cards.get(i).show(tool, Tools.title(tool), Tools.state(tool), Tools.active(tool), pinned);
        }
    }

    private void speedControl() {
        String title = colors.text("Playback speed", "再生速度");
        String tool = Tools.SPEED;
        LinearLayout group = new LinearLayout(context);
        group.setOrientation(LinearLayout.VERTICAL);
        if (Nocturne.on()) {
            group.setBackground(PlayerStyle.face(StageColors.mix(colors.base, colors.face, .35f),
                    StageColors.mix(colors.base, colors.text, .17f), dp(22),
                    context.getResources().getDisplayMetrics().density));
            group.setPadding(dp(12), 0, dp(12), dp(12));
        }
        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = new ImageView(context);
        StageIcon glyph = new StageIcon(tool, colors.text);
        glyph.set(tool, true);
        icon.setImageDrawable(glyph);
        header.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));
        TextView label = text(15, colors.text, true);
        label.setText(title);
        label.setPadding(dp(8), 0, 0, 0);
        header.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        group.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));
        LinearLayout.LayoutParams block = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (context.getResources().getConfiguration().screenHeightDp < 400) block.bottomMargin = dp(8);
        else block.topMargin = dp(8);
        adjustments.addView(group, block);
        TextView reset = text(14, colors.accent, true);
        reset.setText(colors.text("Reset to 1×", "等速に戻す"));
        reset.setGravity(Gravity.CENTER);
        reset.setFocusable(true);
        header.addView(reset, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)));
        TextView value = text(24, colors.text, true);
        value.setGravity(Gravity.CENTER);
        value.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        speed = new StageScale(context, colors, title, Tools.speeds(), value, index -> {
            if (editing || managing || leaving) return;
            if (!ClearStage.on() || !Tools.samePlayer(player, presenter)) {
                dialog.dismiss();
                return;
            }
            Tools.adjustSpeed(player, presenter, index);
            fill();
            closed.run();
        });
        reset.setOnClickListener(speed::reset);
        LinearLayout steps = new LinearLayout(context);
        steps.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        steps.addView(speed.decrease, new LinearLayout.LayoutParams(dp(48), dp(48)));
        steps.addView(value, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        steps.setGravity(Gravity.CENTER_VERTICAL);
        steps.addView(speed.increase, new LinearLayout.LayoutParams(dp(48), dp(48)));
        group.addView(steps);
        LinearLayout.LayoutParams presets = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        presets.topMargin = dp(8);
        group.addView(speed, presets);
    }

    void visibilityTapped(View link) {
        try {
            if (leaving) return;
            managing = !managing;
            cards.clear();
            grid.removeAllViews();
            adjustments.setVisibility(managing ? View.GONE : View.VISIBLE);
            if (managing) {
                title.setText(colors.text("Visible tools", "表示する操作"));
                visibility.setText(colors.text("Done", "完了"));
                edit.setVisibility(View.GONE);
                grid.addView(new MenuVisibility(context));
            } else {
                fill();
                closed.run();
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Edit pins or Done: the taps pin tools, or run them again. */
    void editTapped(View link) {
        try {
            if (leaving) return;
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
            leaving = true;
            sheet.removeCallbacks(syncSpeed);
            closed.run();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    private void tapped(String tool, View card) {
        if (leaving) return;
        if (editing) {
            ClearStage.pin(context, tool);
            card.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
            fill();
            closed.run();
            return;
        }
        if (!ClearStage.on() || !Tools.samePlayer(player, presenter)) {
            dialog.dismiss();
            return;
        }
        if (Tools.flips(tool)) {
            Tools.tap(tool, card);
            fill();
            closed.run();
        } else {
            leave(() -> { if (ClearStage.on() && Tools.samePlayer(player, presenter)) Tools.tap(tool, card); });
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
        CustomFonts.wrap(view);
        view.setTypeface(semibold ? colors.semibold : colors.regular);
        return view;
    }

    private int dp(float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
