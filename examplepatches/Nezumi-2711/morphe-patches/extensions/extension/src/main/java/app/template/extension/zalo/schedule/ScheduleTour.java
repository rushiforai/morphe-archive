package app.template.extension.zalo.schedule;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Calendar;

import app.template.extension.zalo.modernui.ModernHeader;
import app.template.extension.zalo.ui.TourScreen;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Scheduling a message playing by itself, for What's new: the chat, "Schedule message" in its more menu, the page to
 * write it, the time sheet, and the message sent. The chat is drawn to Zalo's measures with its own icons; the page
 * and the sheet are the real ones. Nothing is stored or sent.
 */
public final class ScheduleTour extends TourScreen {
    private static final int SLIDE_MS = 280;
    private static final int WIDTH = 384;
    private static final int BAR = 48;
    /** One row of the more menu and the top of the next. */
    private static final int PANEL = 124;

    private LinearLayout chat;
    /** The message bar with the more menu under it, below the picture until it opens. */
    private View bottom;
    private ImageView more;
    private View schedule;
    private View editor;
    private EditText edit;
    private View chooseTime;
    private View dim;
    private ScheduleTimeDialog sheet;

    public ScheduleTour(Context context, boolean dark, boolean vi) {
        super(context, dark, vi, WIDTH);
        // Its pages would melt into the dialog.
        GradientDrawable border = rounded(0, 12);
        border.setStroke(px(1), ZaloUi.divider(context, dark));
        setForeground(border);
        build();
    }

    // ==================== story ====================

    @Override
    protected void build() {
        screen.removeAllViews();
        screen.setBackgroundColor(dark ? ZaloUi.section(context, true) : 0xFFE3E9F0);
        chat = new LinearLayout(context);
        chat.setOrientation(LinearLayout.VERTICAL);
        chat.setGravity(Gravity.BOTTOM);
        chat.setPadding(px(12), 0, px(12), px(BAR + 10));
        chat.addView(bubble(vi ? "Mai có cần mang gì không?" : "Do we need anything tomorrow?", "18:05", false));
        screen.addView(chat, fill());
        screen.addView(header());
        bottom = bottom();
        bottom.setTranslationY(px(PANEL));
        screen.addView(bottom, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, px(BAR + PANEL), Gravity.BOTTOM));
        editor = editor();
        editor.setVisibility(INVISIBLE);
        screen.addView(editor, fill());
        dim = new View(context);
        dim.setBackgroundColor(0x99000000);
        dim.setAlpha(0);
        screen.addView(dim, fill());
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DATE, 1);
        tomorrow.set(Calendar.HOUR_OF_DAY, 8);
        tomorrow.set(Calendar.MINUTE, 0);
        sheet = new ScheduleTimeDialog(context, dark, vi, tomorrow.getTimeInMillis(), 0, () -> { }, this::scheduled);
        sheet.box.setVisibility(INVISIBLE);
        // Higher than the picture: as high as it needs to be, moved up as the finger goes down.
        LinearLayout tall = new LinearLayout(context) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            }
        };
        tall.addView(sheet.box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        screen.addView(tall, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addFinger();
    }

    @Override
    protected void play() {
        then(1000, () -> { });
        tap(() -> more);
        then(0, () -> {
            more.setSelected(true);
            bottom.animate().translationY(0).setDuration(SLIDE_MS).start();
            chat.animate().translationY(-px(PANEL)).setDuration(SLIDE_MS).start();
        });
        then(1300, () -> { });
        tap(() -> schedule);
        then(0, () -> {
            editor.setTranslationX(screen.getWidth());
            editor.setVisibility(VISIBLE);
            editor.animate().translationX(0).setDuration(SLIDE_MS).start();
        });
        then(500, () -> { });
        String message = message();
        for (int end = 1; end <= message.length(); end++) {
            String typed = message.substring(0, end);
            then(40, () -> edit.setText(typed));
        }
        then(500, () -> { });
        tap(() -> chooseTime);
        then(0, () -> {
            sheet.box.setTranslationY(screen.getHeight());
            sheet.box.setVisibility(VISIBLE);
            sheet.box.animate().translationY(px(10)).setDuration(SLIDE_MS).start();
            dim.animate().alpha(1).setDuration(SLIDE_MS).start();
        });
        then(1500, this::showSheetEnd);
        then(700, () -> { });
        press("WEEKLY");
        // Laid out again with the weekdays.
        then(100, this::showSheetEnd);
        then(1300, () -> { });
        press("ok");
        repeat(5200);
    }

    private void showSheetEnd() {
        sheet.box.animate().translationY(screen.getHeight() - sheet.box.getHeight()).setDuration(350).start();
    }

    /** The finger, then the button's own action. */
    private void press(Object tag) {
        tap(() -> sheet.box.findViewWithTag(tag));
        then(0, () -> {
            View button = sheet.box.findViewWithTag(tag);
            if (button != null) button.performClick();
        });
    }

    /** Back in the chat, as in the app; then the message is there at its time. */
    private void scheduled(long at, int days) {
        sheet.box.animate().translationY(screen.getHeight()).setDuration(SLIDE_MS).start();
        dim.animate().alpha(0).setDuration(SLIDE_MS).start();
        editor.animate().translationX(screen.getWidth()).setDuration(SLIDE_MS).start();
        more.setSelected(false);
        bottom.setTranslationY(px(PANEL));
        chat.setTranslationY(0);
        TextView toast = label(ScheduleEditor.scheduledFor(context, at, vi), 14, 0xFFFFFFFF);
        toast.setPadding(px(16), px(10), px(16), px(10));
        toast.setBackground(rounded(0xE6303236, 20));
        toast.setAlpha(0);
        FrameLayout.LayoutParams params = at(0, 0, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM;
        params.bottomMargin = px(BAR + 72);
        screen.addView(toast, params);
        toast.animate().alpha(1).setStartDelay(300).setDuration(200).withEndAction(() ->
            toast.animate().alpha(0).setStartDelay(1500).setDuration(200).withEndAction(() -> {
                View sent = bubble(message(), ScheduleLabels.clock(context, at), true);
                sent.setAlpha(0);
                chat.addView(sent);
                sent.animate().alpha(1).setDuration(300).start();
            }).start()).start();
    }

    private String message() {
        return vi ? "Nhớ mang sách nhé!" : "Remember your books!";
    }

    // ==================== chat ====================

    private View header() {
        boolean flat = dark || ModernHeader.pagesUseFlatHeader(context);
        int ink = flat ? ZaloUi.primaryText(context, dark) : 0xFFFFFFFF;
        FrameLayout header = new FrameLayout(context);
        if (flat) header.setBackgroundColor(ZaloUi.surface(context, dark));
        else header.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            new int[] { ZaloUi.brand(0xFF3F7AF6), ZaloUi.brand(0xFF55B9F4) }));
        header.addView(image("arrow_left_line_24", ink), at(20, 12, 24, 24));
        TextView name = label(chatName(), 17, ink);
        name.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(name, at(58, 0, 170, 48));
        header.addView(image("call_line_24", ink), at(248, 12, 24, 24));
        header.addView(image("video_line_24", ink), at(296, 12, 24, 24));
        header.addView(image("list_1_line_24", ink), at(344, 12, 24, 24));
        header.setLayoutParams(at(0, 0, WIDTH, 48));
        return header;
    }

    private String chatName() {
        return vi ? "Nhóm lớp" : "Class group";
    }

    private View bubble(String message, String time, boolean own) {
        LinearLayout bubble = new LinearLayout(context);
        bubble.setOrientation(LinearLayout.VERTICAL);
        bubble.setPadding(px(12), px(8), px(12), px(6));
        bubble.setBackground(rounded(own ? dark ? 0xFF1D3A5C : 0xFFDAEFFD : dark ? 0xFF2A2D31 : 0xFFFFFFFF, 12));
        bubble.addView(label(message, 16, ZaloUi.primaryText(context, dark)));
        TextView sent = label(time, 11, ZaloUi.secondaryText(dark));
        sent.setPadding(0, px(4), 0, 0);
        bubble.addView(sent);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = own ? Gravity.END : Gravity.START;
        params.topMargin = px(6);
        bubble.setLayoutParams(params);
        return bubble;
    }

    private View bottom() {
        int surface = ZaloUi.surface(context, dark);
        FrameLayout bottom = new FrameLayout(context);
        bottom.setBackgroundColor(surface);
        bottom.addView(button("btn_chat_input_emoticon"), at(4, 0, 42, BAR));
        TextView hint = label(vi ? "Tin nhắn" : "Message", 17, ZaloUi.secondaryText(dark));
        hint.setGravity(Gravity.CENTER_VERTICAL);
        bottom.addView(hint, at(50, 0, 150, BAR));
        more = button("btn_chat_input_attach_a14");
        bottom.addView(more, at(238, 0, 42, BAR));
        ImageView voice = button("btn_chat_input_voice");
        voice.setColorFilter(ZaloUi.secondaryText(dark));
        bottom.addView(voice, at(288, 0, 42, BAR));
        bottom.addView(button("btn_chat_input_gallery"), at(338, 0, 42, BAR));
        View line = new View(context);
        line.setBackgroundColor(ZaloUi.divider(context, dark));
        bottom.addView(line, at(0, BAR - 1, WIDTH, 1));
        String[][] items = {
            { "nezumi_ic_menu_schedule", ScheduleHooks.itemName(vi) },
            { "icn_toolbar_more_location", string("str_gridmenu_location", "Vị trí", "Location") },
            { "icn_toolbar_more_document", string("str_function_send_document", "Tài liệu", "Document") },
            { "icn_toolbar_more_reminder", string("str_reminder", "Nhắc hẹn", "Reminder") },
            { "icn_toolbar_more_quickmessage", "" }, { "icn_toolbar_more_poll", "" },
            { "icn_toolbar_more_sharecontact", "" }, { "icn_toolbar_more_doodle", "" } };
        for (int index = 0; index < items.length; index++) {
            int left = WIDTH / 4 * (index % 4);
            int top = BAR + 5 + 94 * (index / 4);
            ImageView icon = button(items[index][0]);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (index == 0) schedule = icon;
            bottom.addView(icon, at(left + 22, top, 53, 53));
            TextView name = label(items[index][1], 12, ZaloUi.primaryText(context, dark));
            name.setGravity(Gravity.CENTER_HORIZONTAL);
            bottom.addView(name, at(left + 4, top + 58, 88, 32));
        }
        return bottom;
    }

    /** One of the pictures of Zalo's message bar and more menu, in its own colours. */
    private ImageView button(String drawable) {
        ImageView button = new ImageView(context);
        int id = identifier(drawable, "drawable");
        Drawable picture = id == 0 ? null : context.getDrawable(id);
        button.setImageDrawable(picture);
        button.setScaleType(ImageView.ScaleType.CENTER);
        return button;
    }

    // ==================== page to write ====================

    /** The page's own views, taken out of a dialog that is never shown. */
    private View editor() {
        Dialog page = ZaloUi.page(context, ScheduleEditor.title(vi), dark);
        ZaloUi.setPageSubtitle(page, chatName());
        LinearLayout content = (LinearLayout) ((View) page.findViewById(android.R.id.content)
            .findViewWithTag("nezumi-list").getParent()).getParent();
        ((ViewGroup) content.getParent()).removeView(content);
        content.setOnApplyWindowInsetsListener(null);
        content.removeViewAt(1);
        edit = ScheduleEditor.field(context, dark, vi);
        // Only a picture: no keyboard.
        edit.setFocusable(false);
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setBackgroundColor(ZaloUi.surface(context, dark));
        body.addView(edit, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        FrameLayout tools = new FrameLayout(context);
        ScheduleEditor.attachTools(tools, edit);
        chooseTime = ZaloUi.button(context, ScheduleEditor.chooseTime(vi), true, dark);
        ScheduleEditor.addBar(body, dark, ScheduleEditor.iconButton(context, dark, "attach", 48, 24, null), tools, chooseTime);
        content.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        return content;
    }

    private static FrameLayout.LayoutParams fill() {
        return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }
}
