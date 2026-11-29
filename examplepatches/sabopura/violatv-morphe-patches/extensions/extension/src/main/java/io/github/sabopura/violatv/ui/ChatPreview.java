package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;

import java.util.List;

import io.github.sabopura.violatv.chat.ChatSample;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Settings;

/**
 * The chat's preview: the lines of ChatSample, newest at the bottom as in the chat, in Twitch's chat type at
 * 14sp times the chosen size, on the chat's background (black with the AMOLED background on).
 */
final class ChatPreview extends PreviewFrame {
    private final TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint();
    private final Drawable kappa;

    ChatPreview(Context context, Palette palette, TwitchStyle style, boolean japanese) {
        super(context, palette, style, japanese);
        kappa = style.image("golden_kappa");
        paint.setTypeface(style.chat);
    }

    @Override
    int heightDp() {
        return 176;
    }

    @Override
    void draw(Canvas canvas, RectF box) {
        int text = palette.dark ? 0xFFEFEFF1 : 0xFF0E0E10;
        fill.setColor(Settings.working(Features.INTERFACE_AMOLED) && palette.dark ? Color.BLACK : palette.dark ? 0xFF18181B : Color.WHITE);
        canvas.drawRect(box, fill);
        float size = 14 * ChatSample.scale() * getResources().getDisplayMetrics().scaledDensity;
        paint.setTextSize(size);
        int width = Math.round(box.width() - dp(16));
        List<ChatSample.Line> lines = ChatSample.lines(japanese, text);
        float bottom = box.bottom - dp(4);
        for (int i = lines.size() - 1; i >= 0 && bottom > box.top; i--) {
            CharSequence words = line(lines.get(i), size);
            StaticLayout layout = StaticLayout.Builder.obtain(words, 0, words.length(), paint, width)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(dp(2), ChatSample.spacing()).build();
            // As Twitch's rows: at least 24dp high, 3dp above and below the text, and the room the spacing adds.
            float height = Math.max(dp(24), layout.getHeight() + dp(6)) + 2 * ChatSample.gap(size);
            fill.setColor(lines.get(i).background);
            canvas.drawRect(box.left, bottom - height, box.right, bottom, fill);
            canvas.save();
            canvas.translate(box.left + dp(8), bottom - height + (height - layout.getHeight()) / 2);
            layout.draw(canvas);
            canvas.restore();
            bottom -= height;
        }
    }

    /** [line] as the chat's text: coloured words, the name in bold, badges and emotes as pictures. */
    private CharSequence line(ChatSample.Line line, float size) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        for (ChatSample.Part part : line.parts) {
            int start = out.length();
            boolean picture = part.kind == ChatSample.BADGE || part.kind == ChatSample.EMOTE || part.kind == ChatSample.THIRD_PARTY_EMOTE;
            out.append(picture ? "￼" : part.text);
            if (picture) out.setSpan(new ImageSpan(picture(part, size)), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (picture) out.append(' ');
            if (!picture) out.setSpan(new ForegroundColorSpan(part.color), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (part.kind == ChatSample.NAME) out.setSpan(new StyleSpan(Typeface.BOLD), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (part.struck) out.setSpan(new StrikethroughSpan(), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return out;
    }

    /** A badge is a rounded square in its colour; Twitch's emote its own picture; a third-party one a laughing face. */
    private Drawable picture(ChatSample.Part part, float size) {
        Drawable picture;
        int side;
        if (part.kind == ChatSample.BADGE) {
            GradientDrawable badge = new GradientDrawable();
            badge.setColor(part.color);
            badge.setCornerRadius(dp(3));
            picture = badge;
            side = Math.round(size * 1.15f);
        } else {
            picture = part.kind == ChatSample.EMOTE && kappa != null ? kappa : new Face();
            side = Math.round(size * 1.8f);
        }
        picture.setBounds(0, 0, side, side);
        return picture;
    }

    /** A stand-in for a third-party emote: a round yellow face, laughing. */
    static final class Face extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        @Override
        public void draw(Canvas canvas) {
            float side = getBounds().width();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFF5C33B);
            canvas.drawCircle(side / 2, side / 2, side * 0.46f, paint);
            paint.setColor(0xFF5A3A00);
            canvas.drawArc(new RectF(side * 0.25f, side * 0.42f, side * 0.75f, side * 0.82f), 0, 180, true, paint);
            canvas.drawCircle(side * 0.35f, side * 0.36f, side * 0.06f, paint);
            canvas.drawCircle(side * 0.65f, side * 0.36f, side * 0.06f, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
