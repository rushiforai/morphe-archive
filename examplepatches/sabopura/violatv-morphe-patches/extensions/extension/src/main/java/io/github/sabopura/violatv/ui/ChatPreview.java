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
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;

import java.util.ArrayList;
import java.util.List;

import io.github.sabopura.violatv.appearance.CustomFonts;
import io.github.sabopura.violatv.chat.ChatSample;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Settings;

/**
 * The chat's preview: the lines of ChatSample, newest at the bottom as in the chat, in Twitch's chat type at
 * 14sp times the chosen size, on the chat's background (black with the AMOLED background on). It is as high as
 * the lines need, so that every line shows with the largest sizes too.
 */
final class ChatPreview extends PreviewFrame {
    private final TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint();
    private final Drawable kappa;

    ChatPreview(Context context, Palette palette, TwitchStyle style, boolean japanese) {
        super(context, palette, style, japanese);
        kappa = style.image("golden_kappa");
        paint.setTypeface(CustomFonts.displayFace(style.chat));
    }

    /** The least height of the lines' box; the box grows when the lines need more room. */
    @Override
    int heightDp() {
        return 176;
    }

    /** As high as all the lines need with the sizes chosen now, so none is cut off at the top. */
    @Override
    int openHeight(int width) {
        return frameHeight(layouts(lines(), width - dp(36)));
    }

    @Override
    void draw(Canvas canvas, RectF box) {
        fill.setColor(Settings.working(Features.INTERFACE_AMOLED) && palette.dark ? Color.BLACK : palette.dark ? 0xFF18181B : Color.WHITE);
        canvas.drawRect(box, fill);
        List<ChatSample.Line> lines = lines();
        List<StaticLayout> layouts = layouts(lines, box.width());
        float bottom = box.bottom - dp(4);
        for (int i = lines.size() - 1; i >= 0; i--) {
            StaticLayout layout = layouts.get(i);
            float height = rowHeight(layout);
            fill.setColor(lines.get(i).background);
            canvas.drawRect(box.left, bottom - height, box.right, bottom, fill);
            if (lines.get(i).mark != 0) {
                fill.setColor(lines.get(i).mark);
                canvas.drawRect(box.left, bottom - height, box.left + dp(ChatSample.MARK_DP), bottom, fill);
            }
            canvas.save();
            canvas.translate(box.left + dp(8), bottom - height + (height - layout.getHeight()) / 2);
            layout.draw(canvas);
            canvas.restore();
            bottom -= height;
        }
        // The settings only redraw the preview after a change, and a size picked since may need another height.
        if (frameHeight(layouts) != open()) requestLayout();
    }

    private List<ChatSample.Line> lines() {
        return ChatSample.lines(japanese, palette.dark ? 0xFFEFEFF1 : 0xFF0E0E10);
    }

    /** [lines] in Twitch's chat type at 14sp times the chosen size, laid out for a box [boxWidth] pixels wide. */
    private List<StaticLayout> layouts(List<ChatSample.Line> lines, float boxWidth) {
        float size = 14 * ChatSample.scale() * getResources().getDisplayMetrics().scaledDensity;
        paint.setTextSize(size);
        int width = Math.max(1, Math.round(boxWidth - dp(16)));
        List<StaticLayout> layouts = new ArrayList<>();
        for (ChatSample.Line line : lines) {
            CharSequence words = line(line, size);
            layouts.add(StaticLayout.Builder.obtain(words, 0, words.length(), paint, width)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(dp(2), ChatSample.spacing()).build());
        }
        return layouts;
    }

    /** As Twitch's rows: at least 24dp high, 3dp above and below the text, and the room the spacing adds. */
    private float rowHeight(StaticLayout layout) {
        return Math.max(dp(24), layout.getHeight() + dp(6)) + 2 * ChatSample.gap(layout.getPaint().getTextSize());
    }

    /** The preview's height for [layouts]: its label and margins (32dp), and a box that holds every row and 4dp above and below. */
    private int frameHeight(List<StaticLayout> layouts) {
        float rows = dp(8);
        for (StaticLayout layout : layouts) rows += rowHeight(layout);
        return Math.round(dp(32) + Math.max(dp(heightDp()), rows));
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
            if (part.kind == ChatSample.TRANSLATION) out.setSpan(new RelativeSizeSpan(ChatSample.TRANSLATION_SIZE), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return out;
    }

    /**
     * A badge is a rounded square in its colour; Twitch's emote its own picture; a third-party one a laughing face. Each is
     * as large as the chat draws it: badges 18dp, Twitch's emotes 24dp and third-party ones 1.6 times the height Twitch
     * gives the text (the chat sizes its text as chosen only after the emotes are made), each times the size chosen for it.
     */
    private Drawable picture(ChatSample.Part part, float size) {
        Drawable picture;
        int side;
        if (part.kind == ChatSample.BADGE) {
            GradientDrawable badge = new GradientDrawable();
            badge.setColor(part.color);
            badge.setCornerRadius(dp(3));
            picture = badge;
            side = Math.round(dp(18) * ChatSample.badgeScale());
        } else if (part.kind == ChatSample.EMOTE) {
            picture = kappa != null ? kappa : new Face();
            side = Math.round(dp(24) * ChatSample.emoteScale());
        } else {
            picture = new Face();
            side = Math.round(size / ChatSample.scale() * 1.6f * ChatSample.emoteScale());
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
