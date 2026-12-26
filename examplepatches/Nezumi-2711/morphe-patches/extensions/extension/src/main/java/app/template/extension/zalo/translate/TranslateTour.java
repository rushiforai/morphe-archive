package app.template.extension.zalo.translate;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.template.extension.zalo.ui.TourScreen;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Translating messages playing by itself, for What's new: "Translate" in Zalo's message menu, the switch between
 * the translation and the original, then the chat's automatic translation. Zalo's screens are drawn to its
 * measures, with its own icons, colours and labels; the messages are made up and nothing is sent.
 */
public final class TranslateTour extends TourScreen {
    private static final int SLIDE_MS = 280;
    private static final int PURPLE = 0xFF7A5AF0;
    private static final int BLUE = 0xFF0068FF;
    /** Zalo's message menu, in its order: icon, colour, string, and Vietnamese and English for a renamed string. */
    private static final String[][] MENU = {
        { "reply", "pu50", "str_item_cm_reply_msg", "Trả lời", "Reply" },
        { "share", "b50", "forward", "Chuyển tiếp", "Forward" },
        { "my_documents", "skb60", "", "Lưu vào My Documents", "Save to My Documents" },
        { "copy", "b60", "str_copy_collection_msg", "Sao chép", "Copy" },
        { "pin", "or50", "str_action_create_topic_cm", "Ghim", "Pin" },
        { "clock_1", "r70", "str_menu_item_remind_chat_msg", "Nhắc hẹn", "Remind" },
        { "bubble_multiselect", "b70", "str_cm_select_multi", "Chọn nhiều", "Multiple select" },
        { "create_quick_reply", "b60", "str_quick_message_creating_title", "Tạo tin nhắn nhanh", "Create quick message" },
        { "translator", "accent_green_icon", "str_cm_translate", "Dịch", "Translate" },
        { "speaker", "accent_purple_icon", "str_item_cm_text_to_speech", "Đọc văn bản", "Speak" },
        { "info_circle", "ng70", "str_item_cm_view_chat_details", "Chi tiết", "Details" },
        { "delete", "r60", "delete", "Xóa", "Delete" },
    };
    private static final int TRANSLATE = 8;

    private final int ink;
    private final int soft;
    /** Behind the messages: plain white, unlike Zalo's other pages. */
    private final int page;
    private LinearLayout chat;
    private View avatar;
    private View options;
    private FrameLayout popup;
    private View menu;
    private View translate;
    private FrameLayout info;
    private View infoContent;
    private CompoundButton auto;

    public TranslateTour(Context context, boolean dark, boolean vi) {
        super(context, dark, vi, 384);
        ink = ZaloUi.primaryText(context, dark);
        soft = ZaloUi.secondaryText(dark);
        page = dark ? ZaloUi.surface(context, true) : 0xFFFFFFFF;
        // Its white page would melt into the dialog.
        GradientDrawable border = new GradientDrawable();
        border.setCornerRadius(px(12));
        border.setStroke(px(1), ZaloUi.divider(context, dark));
        setForeground(border);
        build();
    }

    // ==================== story ====================

    @Override
    protected void build() {
        screen.removeAllViews();
        screen.setBackgroundColor(page);
        chat = new LinearLayout(context);
        chat.setOrientation(LinearLayout.VERTICAL);
        chat.setGravity(Gravity.BOTTOM);
        chat.setPadding(0, 0, 0, px(10));
        screen.addView(chat, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        avatar = avatar(34, 14);
        FrameLayout.LayoutParams beside = at(9, 0, 34, 34);
        beside.gravity = Gravity.BOTTOM;
        beside.bottomMargin = px(10);
        screen.addView(avatar, beside);
        Bubble first = new Bubble("今夜、夕食に行ける？", vi ? "Tối nay đi ăn được không?" : "Can you make it to dinner tonight?", true);
        chat.addView(first);
        screen.addView(chatHeader());
        popup = popup(first.text(first.original));
        popup.setAlpha(0);
        screen.addView(popup);
        info = info();
        info.setVisibility(INVISIBLE);
        screen.addView(info);
        addFinger();
    }

    @Override
    protected void play() {
        Bubble first = (Bubble) chat.getChildAt(0);
        press(() -> first.original, 550);
        then(0, () -> popup.animate().alpha(1).setDuration(200).start());
        // The menu is taller than the picture.
        then(1200, () -> menu.animate().translationY(-px(152)).setDuration(600).start());
        then(800, () -> { });
        tap(() -> translate);
        then(0, () -> popup.animate().alpha(0).setDuration(160).start());
        then(200, first::waiting);
        then(800, first::translated);
        then(1500, () -> { });
        tap(() -> first.link);
        then(0, () -> first.show(true));
        then(1300, () -> { });
        tap(() -> first.link);
        then(0, () -> first.show(false));
        then(1000, () -> { });

        tap(() -> options);
        then(0, () -> {
            info.setTranslationX(screen.getWidth());
            info.setVisibility(VISIBLE);
            info.animate().translationX(0).setDuration(SLIDE_MS).start();
        });
        then(650, () -> infoContent.animate().translationY(-px(208)).setDuration(700).start());
        then(1000, () -> { });
        tap(() -> auto);
        then(0, () -> auto.setChecked(true));
        then(750, () -> info.animate().translationX(screen.getWidth()).setDuration(SLIDE_MS).start());

        then(800, () -> { });
        arrive(new Bubble("駅の前で会おう。", vi ? "Gặp nhau trước nhà ga nhé." : "Let's meet in front of the station.", false));
        then(900, () -> { });
        arrive(new Bubble("10分くらい遅れそう！", vi ? "Chắc mình trễ khoảng 10 phút!" : "I'll be about 10 minutes late!", false));
        repeat(2500);
    }

    /** A new message, translated on its own. */
    private void arrive(Bubble bubble) {
        then(0, () -> {
            chat.addView(bubble);
            bubble.setAlpha(0);
            bubble.animate().alpha(1).setDuration(300).start();
        });
        then(350, bubble::waiting);
        then(600, bubble::translated);
    }

    // ==================== chat ====================

    /** A received message; its parts lie on top of each other and fade as it changes size. */
    private final class Bubble extends FrameLayout {
        final TextView original;
        final TextView translation;
        final TextView pending;
        TextView link;
        private final TextView showOriginal;
        private final TextView showTranslation;
        private final TextView google;
        private ValueAnimator resize;

        Bubble(String message, String translated, boolean firstOfGroup) {
            super(TranslateTour.this.context);
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(dark ? 0xFF2A2D31 : 0xFFEFF1F6);
            float top = px(firstOfGroup ? 16 : 4);
            float round = px(16);
            float tight = px(4);
            shape.setCornerRadii(new float[] { top, top, round, round, round, round, tight, tight });
            setBackground(shape);
            original = part(message, 16, ink, 12, 8);
            translation = part(translated, 16, ink, 12, 8);
            int line = 11;
            int blue = ZaloUi.attrColor(context, "brand_text", BLUE);
            pending = part("•••  " + string("str_translation_loading", "Đang dịch", "Translating"), line, soft, 12, 42);
            showOriginal = link = part(vi ? "Xem bản gốc" : "Show original", line, blue, 12, 42);
            showTranslation = part(vi ? "Xem bản dịch" : "Show translation", line, blue, 12, 42);
            google = label("Google", line, soft);
            google.setPadding(px(6), 0, px(7), 0);
            Drawable icon = icon("translator_line_16", soft);
            if (icon != null) icon.setBounds(0, 0, px(15), px(15));
            google.setCompoundDrawables(icon, null, null, null);
            google.setCompoundDrawablePadding(px(4));
            google.setBackground(rounded(dark ? 0xFF34373C : 0xFFF6F6F7, 9));
            LayoutParams badge = fixed(google, 0, 37);
            badge.height = px(24);
            badge.gravity = Gravity.END;
            badge.rightMargin = px(10);
            addView(google, badge);
            for (View hidden : new View[] { translation, pending, showOriginal, showTranslation, google }) hidden.setAlpha(0);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width(original) + px(24), px(36));
            params.leftMargin = px(46);
            params.topMargin = px(2);
            setLayoutParams(params);
        }

        private TextView part(String value, float size, int color, int left, int top) {
            TextView text = label(value, size, color);
            addView(text, fixed(text, left, top));
            return text;
        }

        String text(TextView part) {
            return part.getText().toString();
        }

        void waiting() {
            fade(pending, 1);
            resize(Math.max(width(original), width(pending)) + px(24), px(64));
        }

        void translated() {
            fade(pending, 0);
            fade(google, 1);
            show(false);
        }

        void show(boolean source) {
            TextView shown = source ? original : translation;
            link = source ? showTranslation : showOriginal;
            fade(original, source ? 1 : 0);
            fade(translation, source ? 0 : 1);
            fade(showOriginal, source ? 0 : 1);
            fade(showTranslation, source ? 1 : 0);
            resize(Math.max(width(shown) + px(24), width(link) + width(google) + px(36)), px(72));
        }

        private int width(View part) {
            return part.getLayoutParams().width;
        }

        private void resize(int width, int height) {
            ViewGroup.LayoutParams params = getLayoutParams();
            int fromWidth = params.width;
            int fromHeight = params.height;
            if (resize != null) resize.cancel();
            resize = ValueAnimator.ofFloat(0, 1).setDuration(250);
            resize.addUpdateListener(animation -> {
                float part = (float) animation.getAnimatedValue();
                params.width = Math.round(fromWidth + (width - fromWidth) * part);
                params.height = Math.round(fromHeight + (height - fromHeight) * part);
                requestLayout();
            });
            resize.start();
        }
    }

    private static void fade(View view, float alpha) {
        view.animate().alpha(alpha).setDuration(220).start();
    }

    private View chatHeader() {
        FrameLayout header = header(page);
        header.addView(avatar(28, 13), at(62, 9, 28, 28));
        header.addView(label("Yuki", 16, ink), title(102));
        header.addView(image("call_line_24", ink), at(249, 12, 22, 22));
        header.addView(image("video_line_24", ink), at(297, 12, 22, 22));
        options = image("list_1_line_24", ink);
        header.addView(options, at(345, 12, 22, 22));
        return header;
    }

    // ==================== message menu ====================

    private FrameLayout popup(String message) {
        FrameLayout dim = new FrameLayout(context);
        dim.setBackgroundColor(0xBF000000);
        FrameLayout tall = new FrameLayout(context);
        menu = tall;
        int card = dark ? ZaloUi.attrColor(context, "PopupBackgroundColor", 0xFF26282C) : 0xFFFFFFFF;
        tall.addView(avatar(34, 14), at(9, 8, 34, 34));
        LinearLayout chosen = new LinearLayout(context);
        chosen.setOrientation(LinearLayout.VERTICAL);
        chosen.setPadding(px(12), px(8), px(12), px(6));
        chosen.setBackground(rounded(card, 14));
        chosen.addView(label(message, 16, ink));
        chosen.addView(label("18:05", 11, soft));
        tall.addView(chosen, at(46, 8, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout reactions = new LinearLayout(context);
        reactions.setGravity(Gravity.CENTER_VERTICAL);
        reactions.setPadding(px(6), 0, px(6), 0);
        reactions.setBackground(rounded(card, 12));
        for (String emoji : new String[] { "❤️", "👍", "😆", "😮", "😭", "😡" }) {
            TextView reaction = label(emoji, 26, ink);
            reaction.setGravity(Gravity.CENTER);
            reactions.addView(reaction, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
        TextView more = label("+", 24, soft);
        more.setGravity(Gravity.CENTER);
        more.setBackground(rounded((ink & 0x00FFFFFF) | 0x17000000, 15));
        LinearLayout.LayoutParams moreParams = new LinearLayout.LayoutParams(px(30), px(30));
        moreParams.leftMargin = moreParams.rightMargin = px(8);
        reactions.addView(more, moreParams);
        tall.addView(reactions, at(16, 70, 352, 50));

        FrameLayout grid = new FrameLayout(context);
        grid.setBackground(rounded(card, 13));
        for (int index = 0; index < MENU.length; index++) {
            String[] item = MENU[index];
            int left = 87 * (index % 4);
            int top = 88 * (index / 4);
            View icon = image(item[0] + "_line_32", color(item[1]));
            if (index == TRANSLATE) translate = icon;
            grid.addView(icon, at(left + 29, top + 17, 29, 29));
            TextView name = label(item[2].isEmpty() ? vi ? item[3] : item[4] : string(item[2], item[3], item[4]), 11.5f, ink);
            name.setGravity(Gravity.CENTER_HORIZONTAL);
            name.setMaxLines(2);
            grid.addView(name, at(left + 4, top + 53, 79, 34));
        }
        tall.addView(grid, at(18, 130, 348, 275));
        dim.addView(tall, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, px(420)));
        return dim;
    }

    // ==================== chat info ====================

    private FrameLayout info() {
        FrameLayout info = new FrameLayout(context);
        info.setBackgroundColor(page);
        FrameLayout tall = new FrameLayout(context);
        infoContent = tall;
        tall.addView(avatar(90, 36), at(147, 62, 90, 90));
        TextView name = label("Yuki", 19, ink);
        name.setGravity(Gravity.CENTER);
        tall.addView(name, at(0, 168, 384, 28));
        String[] icons = { "search", "user", "notif" };
        String[] names = vi ? new String[] { "Tìm tin nhắn", "Trang cá nhân", "Tắt thông báo" }
            : new String[] { "Search", "View profile", "Mute" };
        for (int index = 0; index < icons.length; index++) {
            ImageView icon = image(icons[index] + "_line_24", ink);
            icon.setPadding(px(9), px(9), px(9), px(9));
            icon.setBackground(rounded(ZaloUi.section(context, dark), 18));
            tall.addView(icon, at(64 + 110 * index, 215, 36, 36));
            TextView text = label(names[index], 12, ink);
            text.setGravity(Gravity.CENTER);
            tall.addView(text, at(27 + 110 * index, 259, 110, 20));
        }
        auto = option(tall, 298, "translator", vi ? "Tự động dịch bằng Google" : "Auto-translate with Google");
        option(tall, 354, "pin", vi ? "Ghim vào màn hình chia sẻ" : "Pin to share sheet");
        option(tall, 410, "lock", vi ? "Khóa cuộc trò chuyện" : "Lock chat").setVisibility(GONE);
        info.addView(tall, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, px(470)));
        FrameLayout header = header(ZaloUi.section(context, dark));
        header.addView(label(string("str_right_menu_title_info", "Thông tin", "Info"), 16, ink), title(56));
        info.addView(header);
        return info;
    }

    private CompoundButton option(FrameLayout list, int top, String icon, String name) {
        View line = new View(context);
        line.setBackgroundColor(ZaloUi.divider(context, dark));
        list.addView(line, at(56, top, 328, 1));
        list.addView(image(icon + "_line_24", soft), at(18, top + 18, 20, 20));
        TextView text = label(name, 16, ink);
        text.setGravity(Gravity.CENTER_VERTICAL);
        list.addView(text, at(56, top, 260, 56));
        CompoundButton toggle = ZaloUi.zaloSwitch(context, dark);
        FrameLayout end = new FrameLayout(context);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END | Gravity.CENTER_VERTICAL);
        params.rightMargin = px(16);
        end.addView(toggle, params);
        list.addView(end, at(300, top, 84, 56));
        return toggle;
    }

    // ==================== parts ====================

    private FrameLayout header(int color) {
        FrameLayout header = new FrameLayout(context);
        header.setBackgroundColor(color);
        header.addView(image("arrow_left_line_24", ink), at(21, 12, 22, 22));
        View line = new View(context);
        line.setBackgroundColor(ZaloUi.divider(context, dark));
        header.addView(line, at(0, 45, 384, 1));
        header.setLayoutParams(at(0, 0, 384, 46));
        return header;
    }

    private FrameLayout.LayoutParams title(int left) {
        FrameLayout.LayoutParams params = at(left, 0, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.CENTER_VERTICAL;
        return params;
    }

    private TextView avatar(int size, int letter) {
        TextView avatar = label("Y", letter, 0xFFFFFFFF);
        avatar.setTypeface(avatar.getTypeface(), Typeface.BOLD);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(rounded(PURPLE, size / 2f));
        return avatar;
    }

    /** {@code size} in dp: the picture does not follow the phone's font size. */
    private TextView label(String value, float size, int color) {
        TextView text = ZaloUi.text(context, value, dark);
        text.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        text.setTextColor(color);
        text.setIncludeFontPadding(false);
        return text;
    }

    private ImageView image(String name, int color) {
        ImageView image = new ImageView(context);
        image.setImageDrawable(icon(name, color));
        return image;
    }

    /** One of Zalo's line icons, or null when it is gone. */
    private Drawable icon(String name, int color) {
        int id = identifier("zds_ic_" + name, "drawable");
        Drawable icon = id == 0 ? null : context.getDrawable(id);
        if (icon == null) return null;
        icon = icon.mutate();
        icon.setTint(color);
        return icon;
    }

    /** A colour of Zalo's palette or, for the two themed ones, of its theme. */
    private int color(String name) {
        int id = identifier(name, "color");
        return id == 0 ? ZaloUi.attrColor(context, name, soft) : context.getColor(id);
    }

    private String string(String name, String vietnamese, String english) {
        int id = identifier(name, "string");
        return id == 0 ? vi ? vietnamese : english : context.getString(id);
    }

    private int identifier(String name, String type) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    private GradientDrawable rounded(int color, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(px(radius));
        return shape;
    }

    /** In dp, or one of the {@code LayoutParams} constants for a size. */
    private FrameLayout.LayoutParams at(int left, int top, int width, int height) {
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width < 0 ? width : px(width), height < 0 ? height : px(height));
        params.leftMargin = px(left);
        params.topMargin = px(top);
        return params;
    }

    /** At its own size, however small its parent is for now. */
    private FrameLayout.LayoutParams fixed(View view, int left, int top) {
        view.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED);
        FrameLayout.LayoutParams params = at(left, top, 0, 0);
        params.width = view.getMeasuredWidth();
        params.height = view.getMeasuredHeight();
        return params;
    }
}
