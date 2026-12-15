package app.template.extension.zalo.update;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.template.extension.zalo.modernui.ChatStyle;
import app.template.extension.zalo.ui.ZaloUi;

/** The chat screens of the What's new carousel; Modern UI colours and corners come from {@link ChatStyle}. */
final class ChatMock extends MockScreen {
    // Measured on Zalo 26.12.01 (light theme).
    private static final int CLASSIC_CHAT_BACKGROUND = 0xFFE3E9F0;
    private static final int CLASSIC_SENT = 0xFFD6ECFD;
    private static final int PDF_TOP = 0xFFE05044;
    private static final int PDF_BOTTOM = 0xFFE8817B;
    private static final int ON_DEVICE_GREEN = 0xFF56A260;
    private static final int META_GREY = 0xFF6F7071;

    ChatMock(Context context, boolean dark, boolean vietnamese, boolean modern) {
        super(context, dark, vietnamese, modern);
    }

    @Override
    void draw(WhatsNew.Mock mock, LinearLayout content) {
        if (mock == WhatsNew.Mock.TIME_CHAT) timeChat(content);
        else fileChat(content);
    }

    /** A one-to-one chat with a sent text and a sent PDF. */
    private void fileChat(LinearLayout content) {
        LinearLayout body = chatScreen(content);
        int sent = sentFill();
        View text = textBubble(null, sentShape(sent, true, false));
        body.addView(text, alignedWrap(Gravity.END));
        View file = fileBubble(sent);
        LinearLayout.LayoutParams fileParams = alignedWrap(Gravity.END);
        fileParams.topMargin = px(modern ? 2 : 6);
        body.addView(file, fileParams);
        slots.put("file", file);
        body.addView(status(), alignedWrap(Gravity.END));
    }

    /**
     * Modern UI hides the time under text messages until one is tapped (modernui.ModernFooter): a received
     * and a sent message, and a tap on the sent one that shows "10:33" under it, then hides it again.
     */
    private void timeChat(LinearLayout content) {
        LinearLayout body = chatScreen(content);
        body.setPadding(px(12), px(8), px(12), px(10));

        // Received: the avatar beside the last bubble of the run.
        LinearLayout received = row();
        received.setGravity(Gravity.BOTTOM);
        received.addView(avatar(), new LinearLayout.LayoutParams(px(28), px(28)));
        LinearLayout.LayoutParams questionParams = wrap();
        questionParams.leftMargin = px(6);
        received.addView(textBubble(vietnamese ? "Mai họp lúc mấy giờ?" : "What time is the meeting tomorrow?",
            shape(ChatStyle.receivedFill(dark, false), false, true, true)), questionParams);
        body.addView(received, wrap());

        // Sent, with the time it reveals: 11sp, flush with the bubble's right edge.
        LinearLayout message = column();
        message.setGravity(Gravity.END);
        FrameLayout bubble = new FrameLayout(context);
        bubble.addView(textBubble(vietnamese ? "9 giờ nhé" : "9 o'clock", sentShape(sentFill(), true, true)));
        int ink = ZaloUi.primaryText(context, dark);
        View touch = circle((ink & 0x00FFFFFF) | 0x40000000, 30);
        bubble.addView(touch, new FrameLayout.LayoutParams(px(30), px(30), Gravity.CENTER));
        message.addView(bubble, wrap());
        TextView time = label("10:33", 11, ChatStyle.footerColor(dark));
        time.setPadding(0, px(3), px(4), 0);
        message.addView(time, wrap());
        LinearLayout.LayoutParams messageParams = alignedWrap(Gravity.END);
        messageParams.topMargin = px(8);
        body.addView(message, messageParams);
        slots.put("message", message);
        loopTap(touch, time);
    }

    /** Taps {@code touch} on a loop while on screen, showing then hiding {@code revealed}; still when animations are off. */
    private void loopTap(View touch, View revealed) {
        touch.setAlpha(0f);
        if (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) return;
        revealed.setAlpha(0f);
        Runnable loop = new Runnable() {
            @Override public void run() {
                if (!root.isAttachedToWindow()) return;
                boolean show = revealed.getAlpha() < 0.5f;
                touch.setScaleX(0.6f);
                touch.setScaleY(0.6f);
                touch.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180)
                    .withEndAction(() -> {
                        touch.animate().alpha(0f).setDuration(220).start();
                        revealed.animate().alpha(show ? 1f : 0f).setDuration(200).start();
                    }).start();
                root.postDelayed(this, show ? 2200 : 1200);
            }
        };
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.postDelayed(loop, 600);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                view.removeCallbacks(loop);
            }
        });
    }

    // ==================== parts ====================

    /** Page colour, header, an empty bottom-aligned message list (returned) and the composer. */
    private LinearLayout chatScreen(LinearLayout content) {
        root.setBackgroundColor(page());
        content.addView(screenHeader(vietnamese ? "Minh Anh" : "Alex", true, new String[] { "call", "video", "list_1" }),
            matchWrap());
        LinearLayout body = column();
        body.setGravity(Gravity.BOTTOM);
        body.setPadding(px(12), px(8), px(12), px(6));
        content.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        content.addView(composer(), matchWrap());
        return body;
    }

    private int page() {
        return modern ? ZaloUi.flatHeader(context, dark)[0] : dark ? ZaloUi.section(context, true) : CLASSIC_CHAT_BACKGROUND;
    }

    private int sentFill() {
        int accent = ZaloUi.accentColor(dark);
        if (modern) return ChatStyle.sentFill(accent, page(), dark);
        // shortcut: classic dark sent fill estimated, not measured; measure it if the classic dark mock matters.
        return dark ? ChatStyle.blend(accent, page(), 0.25f) : CLASSIC_SENT;
    }

    /** A text bubble on {@code shape}: {@code text}, or a grey line standing in for one when null. */
    private View textBubble(String text, GradientDrawable shape) {
        int ink = ZaloUi.primaryText(context, dark);
        LinearLayout box = column();
        box.setPadding(px(12), px(8), px(12), px(8));
        box.setBackground(shape);
        box.addView(text == null ? bar(170, 7, ink, 130, 0) : label(text, 14, ink));
        return box;
    }

    private View avatar() {
        return circle(dark ? 0xFF3A3D42 : 0xFFD5DAE1, 28);
    }

    /** Zalo's file bubble: PDF badge, file name, "PDF • size", "Đã có trên máy". */
    private View fileBubble(int fill) {
        LinearLayout bubble = row();
        bubble.setPadding(px(12), px(10), px(14), px(10));
        bubble.setBackground(sentShape(fill, false, true));
        bubble.addView(pdfBadge(), new LinearLayout.LayoutParams(px(36), px(44)));
        LinearLayout texts = column();
        texts.setPadding(px(10), 0, 0, 0);
        TextView name = label(vietnamese ? "Báo cáo quý 4.pdf" : "Q4 report.pdf", 14, ZaloUi.primaryText(context, dark));
        name.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(name, wrap());
        texts.addView(label("PDF • 1,4 MB", 12, dark ? ZaloUi.secondaryText(true) : META_GREY), wrap());
        LinearLayout saved = row();
        saved.addView(zds("check_circle", ON_DEVICE_GREEN), new LinearLayout.LayoutParams(px(14), px(14)));
        TextView savedText = label(vietnamese ? "Đã có trên máy" : "On this device", 12, ON_DEVICE_GREEN);
        savedText.setPadding(px(4), 0, 0, 0);
        saved.addView(savedText, wrap());
        texts.addView(saved, wrap());
        bubble.addView(texts, wrap());
        return bubble;
    }
    /** Zalo's red PDF file badge. */
    private View pdfBadge() {
        TextView badge = label("PDF", 11, 0xFFFFFFFF);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] { PDF_TOP, PDF_BOTTOM });
        fill.setCornerRadius(px(5));
        badge.setBackground(fill);
        return badge;
    }
    /** Under the last sent message: classic pills (time, "Đã gửi"); Modern UI a plain status line. */
    private View status() {
        String sentLabel = vietnamese ? "Đã gửi" : "Sent";
        TextView status;
        if (modern) {
            status = label(sentLabel, 11, ZaloUi.secondaryText(dark));
            status.setPadding(0, px(3), px(4), 0);
        } else {
            status = label("✓ " + sentLabel, 11, 0xFFFFFFFF);
            status.setPadding(px(8), px(2), px(8), px(2));
            status.setBackground(round(0xFFB5B9BD, 10));
            LinearLayout wrapper = column();
            wrapper.setPadding(0, px(4), 0, 0);
            wrapper.addView(status, wrap());
            return wrapper;
        }
        return status;
    }
    /** The composer: sticker, the field (a pill in Modern UI), Aa, more, voice to text, gallery. */
    private LinearLayout composer() {
        LinearLayout input = row();
        input.setBackgroundColor(ZaloUi.surface(context, dark));
        input.setPadding(px(6), px(6), px(6), px(6));
        int ink = ZaloUi.primaryText(context, dark);
        input.addView(zds("face_smile", ink), new LinearLayout.LayoutParams(px(32), px(32)));
        TextView field = label(vietnamese ? "Tin nhắn" : "Message", 14, ZaloUi.secondaryText(dark));
        field.setGravity(Gravity.CENTER_VERTICAL);
        field.setPadding(px(modern ? 12 : 6), 0, px(8), 0);
        if (modern) field.setBackground(round(ChatStyle.receivedFill(dark, false), 18));
        LinearLayout.LayoutParams fieldParams = new LinearLayout.LayoutParams(0, px(34), 1);
        fieldParams.leftMargin = px(4);
        input.addView(field, fieldParams);
        TextView format = label("Aa", 15, ink);
        format.setTypeface(Typeface.DEFAULT_BOLD);
        format.setGravity(Gravity.CENTER);
        input.addView(format, new LinearLayout.LayoutParams(px(32), px(32)));
        for (String icon : new String[] { "more_horizontal", "voice_to_text", "photo" }) {
            input.addView(zds(icon, ink), new LinearLayout.LayoutParams(px(30), px(32)));
        }
        slots.put("input", input);
        return input;
    }

    private GradientDrawable sentShape(int fill, boolean first, boolean last) {
        return shape(fill, true, first, last);
    }

    /**
     * A bubble: classic 12dp corners; Modern UI's 18dp, narrowed to 4dp on the sender's side where the run
     * continues ({@link ChatStyle#corners}). {@code first}/{@code last}: its place in the run.
     */
    private GradientDrawable shape(int fill, boolean sent, boolean first, boolean last) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        if (modern) shape.setCornerRadii(ChatStyle.corners(px(18), px(4), sent, first, last));
        else shape.setCornerRadius(px(12));
        return shape;
    }
}
