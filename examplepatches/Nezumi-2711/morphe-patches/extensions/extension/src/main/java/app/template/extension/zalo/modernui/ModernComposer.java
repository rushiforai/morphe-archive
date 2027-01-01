package app.template.extension.zalo.modernui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Modern UI chat, phase 4 (composer and background).
 *
 * <p>Composer: {@link #style} runs at the end of the {@code ChatInputBar} constructor. The message field
 * (the EditText {@code chatinput_text}, which sits between the button groups) gets a pill-shaped background in
 * the received-bubble fill, and invisible spacer drawables at both sides keep the text off the pill's rounded
 * ends (the field has no side padding of its own, and Zalo resets its padding when the input mode changes,
 * which spacers survive). Zalo's buttons, layout and the input row are not touched; the send icon is already
 * tinted with the accent attribute ({@code icn_send} fills {@code ?AppPrimaryColor}). The 1px separator on top of
 * the bar goes: the pill, not a line, carries the composer. With "Floating chat composer" on, {@link FloatingComposer}
 * takes over once the bar is attached.
 *
 * <p>Background (Q30): {@link #background} is asked for every drawable {@code ChatFrameLayout} is about to draw
 * as the chat background. In the Light theme a plain colour equal to Zalo's default chat background becomes
 * white; wallpapers, chat themes (bitmaps) and Dark/AMOLED stay.
 */
public final class ModernComposer {
    private ModernComposer() { }

    private static final String TAG = "ModernComposer";
    private static final int STOCK_LIGHT_BACKGROUND = 0xFFE2E9F1;

    // ==================== composer ====================

    /**
     * End of {@code ChatInputBar.<init>}: {@code bar} is the ChatInputBar, {@code belowSeparator} the view Zalo
     * adds right after its top separator (field {@code w}), or null.
     */
    public static void style(ViewGroup bar, View belowSeparator) {
        try {
            Context context = bar.getContext();
            ModernChat.Look look = ModernChat.look(context);
            if (!look.enabled) return;
            int inputId = context.getResources().getIdentifier("chatinput_text", "id", context.getPackageName());
            View found = inputId == 0 ? null : bar.findViewById(inputId);
            if (!(found instanceof TextView)) {
                NezumiLog.w(Patch.MODERN_UI, TAG, "message field not found, keeping the stock composer");
                return;
            }
            TextView input = (TextView) found;
            input.setBackground(new PillDrawable(look.received, ZaloUi.px(context, ChatStyle.PILL_RADIUS_DP),
                ZaloUi.px(context, ChatStyle.PILL_INSET_VERTICAL_DP)));
            addTextInset(input, ZaloUi.px(context, ChatStyle.PILL_TEXT_INSET_DP));
            softenSeparator(bar, belowSeparator);
            FloatingComposer.attach(bar);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "composer styling failed, keeping the stock composer", failure);
        }
    }

    /** Spacer compound drawables at the left and right, unless the field already has some. */
    private static void addTextInset(TextView input, int width) {
        Drawable[] drawables = input.getCompoundDrawables();
        if (drawables[0] != null || drawables[2] != null) return;
        input.setCompoundDrawables(spacer(width), drawables[1], spacer(width), drawables[3]);
    }

    static Drawable spacer(int width) {
        ColorDrawable spacer = new ColorDrawable(0);
        spacer.setBounds(0, 0, width, 1);
        return spacer;
    }

    /** The separator is the child that precedes the view Zalo adds after it: a 1px strip of the bar's width. */
    private static void softenSeparator(ViewGroup bar, View below) {
        if (below == null) return;
        int index = bar.indexOfChild(below) - 1;
        if (index < 0) return;
        View separator = bar.getChildAt(index);
        ViewGroup.LayoutParams params = separator.getLayoutParams();
        if (params != null && params.height == 1 && !(separator instanceof ViewGroup)) {
            separator.setBackgroundColor(0);
        }
    }

    /** A rounded rectangle in the drawable's bounds, inset at the top and bottom, as round as it can be. */
    static final class PillDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float radius;
        private final float inset;

        PillDrawable(int color, float radius, float inset) {
            paint.setColor(color);
            this.radius = radius;
            this.inset = inset;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float vertical = ChatStyle.pillInset(bounds.height(), inset);
            rect.set(bounds.left, bounds.top + vertical, bounds.right, bounds.bottom - vertical);
            float corner = ChatStyle.pillRadius(rect.height(), radius);
            canvas.drawRoundRect(rect, corner, corner, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    // ==================== background ====================

    /**
     * {@code ChatFrameLayout} constructor and {@code setImageBackground(Drawable)}: the drawable the chat is
     * about to get as its background, or white in its place (Light, no chat theme).
     */
    public static Drawable background(View chat, Drawable drawable) {
        try {
            if (drawable == null) return null;
            Context context = chat.getContext();
            ModernChat.Look look = ModernChat.look(context);
            if (!look.enabled) return drawable;
            boolean plain = drawable instanceof ColorDrawable;
            int color = plain ? ((ColorDrawable) drawable).getColor() : 0;
            int stock = ZaloUi.attrColor(context, "CSCPrimaryBackground", STOCK_LIGHT_BACKGROUND);
            return ChatStyle.swapsBackground(look.dark, plain, color, stock | 0xFF000000)
                ? new ColorDrawable(ChatStyle.CHAT_BACKGROUND_LIGHT) : drawable;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "chat background failed, keeping Zalo's", failure);
            return drawable;
        }
    }
}
