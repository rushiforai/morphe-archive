package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.Arrays;

import io.github.sabopura.violatv.appearance.CustomFonts;
import io.github.sabopura.violatv.appearance.Nocturne;
import io.github.sabopura.violatv.appearance.MenuVisibility;
import io.github.sabopura.violatv.playback.Tools;
import io.github.sabopura.violatv.appearance.ReadableNames;
import io.github.sabopura.violatv.appearance.StageIcon;
import io.github.sabopura.violatv.appearance.StreamTint;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Settings;

/**
 * The preview of the appearance: a stream, its channel's row with Subscribe, three chat lines and the message
 * field, in Twitch's colours and Roobert, or in the Nocturne look's ink, lilac and Inter. One chatter's dark blue
 * shows the readable names: on, it is as light as the background needs; off, as the chatter picked it. With the
 * black background (AMOLED) also on, the screen is black, as it is in the app. With Clear Stage on, the pinned tools
 * and More sit in the message bar, or in a row of their own above it that takes the third chat line's place. With
 * Stream Tint on, the screen, the surfaces and the accent take on the dusk's hue at the slider's strength, with its
 * glow under the video at night.
 */
final class NocturnePreview extends PreviewFrame {
    /** The chatters' colours: a dark blue that reads poorly on dark backgrounds, a green and a pink that read well. */
    static final int[] NAME_COLORS = {0xFF1E2A8C, 0xFF3BB273, 0xFFE0559B};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF shape = new RectF();

    NocturnePreview(Context context, Palette palette, TwitchStyle style, boolean japanese) {
        super(context, palette, style, japanese);
    }

    @Override
    int heightDp() {
        return 236;
    }

    /** The colours of the preview: the screen, a surface, three texts, the accent and its text. */
    static int[] colors(boolean nocturne, boolean dark, boolean black) {
        int[] colors = nocturne
            ? dark ? new int[] {Nocturne.BG, Nocturne.S1, Nocturne.TX1, Nocturne.TX2, Nocturne.TX3, Nocturne.ACC, Nocturne.ACC_TX}
                : new int[] {Nocturne.DAY_BG, Nocturne.DAY_S1, Nocturne.DAY_TX1, Nocturne.DAY_TX2, Nocturne.DAY_TX3, Nocturne.DAY_ACC, Nocturne.DAY_ACC_TX}
            : dark ? new int[] {0xFF18181B, 0xFF26262C, 0xFFEFEFF1, 0xFFDEDEE3, 0xFFADADB8, 0xFF9147FF, Color.WHITE}
                : new int[] {Color.WHITE, 0xFFE6E6EA, 0xFF0E0E10, 0xFF1F1F23, 0xFF53535F, 0xFF9147FF, Color.WHITE};
        if (black && dark) colors[0] = Color.BLACK;
        return colors;
    }

    /** [c] (as [colors] gives them) with Stream Tint's hue at the slider's strength, while it is on; the glow is c[7]. */
    static int[] tinted(int[] c, boolean dark) {
        if (!Settings.working(Features.INTERFACE_STREAM_TINT)) return c;
        int[] tinted = Arrays.copyOf(c, 8);
        // A black screen (AMOLED) stays black in the app, as Stream Tint leaves black alone.
        if (c[0] != Color.BLACK) tinted[0] = StreamTint.preview(c[0], 0, dark, c[2], c[3], c[4]);
        tinted[1] = StreamTint.preview(c[1], 1, dark, c[2], c[3], c[4]);
        tinted[5] = StreamTint.preview(c[5], 2, dark, c[6]);
        tinted[7] = c[0] == Color.BLACK ? 0 : StreamTint.previewGlow(tinted[0], dark, c[2], c[3], c[4]);
        return tinted;
    }

    /** The colour a chatter's name is drawn in on [background]. */
    static int name(int color, int background) {
        boolean readable = Settings.working(Features.INTERFACE_NOCTURNE) && Settings.working(Features.INTERFACE_READABLE_NAMES);
        return readable ? ReadableNames.readable(color, StreamTint.under(background)) : color;
    }

    @Override
    void draw(Canvas canvas, RectF box) {
        boolean nocturne = Settings.working(Features.INTERFACE_NOCTURNE);
        int[] plain = colors(nocturne, palette.dark, Settings.working(Features.INTERFACE_AMOLED));
        int[] c = tinted(plain, palette.dark);
        Typeface regular = CustomFonts.displayFace(nocturne ? style.chat : style.regular);
        Typeface semibold = CustomFonts.displayFace(nocturne ? style.chatSemibold : style.semibold);
        paint.setShader(null);
        paint.setColor(c[0]);
        canvas.drawRect(box, paint);

        // The stream: a dusk over hills, black around it, with the live dot.
        float video = box.top + dp(72);
        paint.setShader(new LinearGradient(0, box.top, 0, video, 0xFF382572, 0xFFFF9877, Shader.TileMode.CLAMP));
        canvas.drawRect(box.left, box.top, box.right, video, paint);
        paint.setShader(null);
        paint.setColor(0xFFFFDEB4);
        canvas.drawCircle(box.left + box.width() * .74f, video - dp(24), dp(14), paint);
        canvas.save();
        canvas.clipRect(box.left, box.top, box.right, video);
        paint.setColor(0xFF864D7D);
        shape.set(box.centerX() - dp(50), video - dp(20), box.right + dp(36), video + dp(50));
        canvas.drawOval(shape, paint);
        paint.setColor(0xFF503569);
        shape.set(box.right - box.width() * .44f, video - dp(14), box.right + box.width() * .35f, video + dp(42));
        canvas.drawOval(shape, paint);
        paint.setColor(0xFF201A39);
        shape.set(box.left - dp(60), video - dp(26), box.centerX() + dp(64), video + dp(30));
        canvas.drawOval(shape, paint);
        canvas.restore();
        if (nocturne) {
            paint.setColor(0xDB161820);
            canvas.drawCircle(box.centerX(), box.top + dp(36), dp(15), paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(0x38FFFFFF);
            canvas.drawCircle(box.centerX(), box.top + dp(36), dp(15), paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            for (int side : new int[]{-1, 1}) {
                float x = box.centerX() + dp(3) * side;
                canvas.drawRect(x - dp(1.5f), box.top + dp(30), x + dp(1.5f), box.top + dp(42), paint);
            }
        }
        paint.setColor(0xFFF4514F);
        canvas.drawCircle(box.left + dp(16), video - dp(12), dp(3), paint);
        paint.setColor(Color.WHITE);
        paint.setTypeface(semibold);
        paint.setTextSize(dp(10));
        canvas.drawText("LIVE", box.left + dp(24), video - dp(8.5f), paint);
        if (c.length > 7 && c[7] >>> 24 != 0) {
            // Stream Tint's glow, fading out under the video.
            paint.setShader(new LinearGradient(0, video, 0, box.bottom, c[7], c[7] & 0xFFFFFF, Shader.TileMode.CLAMP));
            canvas.drawRect(box.left, video, box.right, box.bottom, paint);
            paint.setShader(null);
        }

        // The channel's row.
        float row = video + dp(28);
        // The channel's picture: the stream's dusk colour.
        paint.setColor(0xFF5B4B8A);
        canvas.drawCircle(box.left + dp(30), row, dp(14), paint);
        paint.setColor(c[2]);
        paint.setTextSize(dp(14));
        canvas.drawText("Lumen_Arc", box.left + dp(52), row - dp(2), paint);
        paint.setColor(c[3]);
        paint.setTypeface(regular);
        paint.setTextSize(dp(12));
        canvas.drawText(japanese ? "Starfall Tactics · ランク戦" : "Starfall Tactics · Ranked", box.left + dp(52), row + dp(13), paint);
        String subscribe = japanese ? "サブスク" : "Subscribe";
        paint.setTypeface(semibold);
        paint.setTextSize(dp(12));
        float width = paint.measureText(subscribe) + dp(24);
        shape.set(box.right - dp(14) - width, row - dp(15), box.right - dp(14), row + dp(15));
        paint.setColor(c[5]);
        float curve = dp(nocturne ? 12 : 4);
        canvas.drawRoundRect(shape, curve, curve, paint);
        paint.setColor(c[6]);
        canvas.drawText(subscribe, shape.left + dp(12), row + dp(4), paint);

        boolean stage = Settings.working(Features.INTERFACE_CLEAR_STAGE);
        boolean inRow = stage && "row".equals(Settings.choice(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE));

        // Three chat lines (two under Clear Stage's row).
        String[] names = inRow ? new String[] {"bolt_kai", "mint_owl"} : new String[] {"bolt_kai", "mint_owl", "quill_e"};
        String[] lines = japanese ? new String[] {"今日のルート良いね", "こんばんは", "配信は何時まで？"}
            : new String[] {"the run looks clean", "hi chat", "how long is the stream?"};
        paint.setTextSize(dp(13));
        float line = row + dp(42);
        for (int i = 0; i < names.length; i++) {
            paint.setTypeface(semibold);
            // Made readable as in the app: on the chat's own colour, which Stream Tint's names allow for.
            paint.setColor(name(NAME_COLORS[i], plain[0]));
            canvas.drawText(names[i], box.left + dp(16), line, paint);
            float after = box.left + dp(16) + paint.measureText(names[i] + (nocturne ? " " : ": "));
            paint.setTypeface(regular);
            paint.setColor(c[2]);
            canvas.drawText(lines[i], after, line, paint);
            line += dp(21);
        }

        // The message field, and Clear Stage's tools: two pins and More beside it, or a row above it.
        float corner = dp(nocturne ? 14 : 6);
        // The tools are drawn smaller than in the app (32 for 44), their corners with them.
        float toolCorner = dp(nocturne ? 16 : 3);
        float end = box.right - dp(12);
        if (stage && !inRow) {
            java.util.List<String> tools = new java.util.ArrayList<>();
            String first = Settings.choice(Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN1);
            String second = Settings.choice(Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN2);
            if (!"none".equals(first)) tools.add(first);
            if (!"none".equals(second) && !second.equals(first)) tools.add(second);
            tools.add(StageIcon.MORE);
            for (int i = tools.size() - 1; i >= 0; i--) {
                shape.set(end - dp(32), box.bottom - dp(42), end, box.bottom - dp(10));
                tool(canvas, tools.get(i), c[1], c[2], toolCorner, nocturne);
                end -= dp(32 + 5);
            }
        } else if (inRow) {
            java.util.List<String> tools = new java.util.ArrayList<>();
            for (String tool : Tools.ALL) {
                if (MenuVisibility.shown(tool) && Tools.supported(tool)) tools.add(tool);
            }
            if (tools.size() > 5 || tools.isEmpty()) {
                tools = tools.subList(0, Math.min(4, tools.size()));
                tools.add(StageIcon.MORE);
            }
            float tile = (box.width() - dp(24) - dp(5) * (tools.size() - 1)) / tools.size();
            for (int i = 0; i < tools.size(); i++) {
                float left = box.left + dp(12) + i * (tile + dp(5));
                shape.set(left, box.bottom - dp(70), left + tile, box.bottom - dp(47));
                tool(canvas, tools.get(i), c[1], c[2], toolCorner, nocturne);
            }
        }
        shape.set(box.left + dp(12), box.bottom - dp(42), end, box.bottom - dp(10));
        drawFace(canvas, c[1], stage ? toolCorner : corner, nocturne);
        paint.setColor(c[4]);
        canvas.drawText(japanese ? "メッセージを送信" : "Send a message", shape.left + dp(14), shape.centerY() + dp(4.5f), paint);
    }

    private void drawFace(Canvas canvas, int color, float corner, boolean nocturne) {
        paint.setColor(color);
        canvas.drawRoundRect(shape, corner, corner, paint);
        if (nocturne) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(palette.stageEdge);
            canvas.drawRoundRect(shape, corner, corner, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }

    /** One of Clear Stage's buttons in [shape]: a face of [face] and the tool's line drawing in [ink], up to 20dp. */
    private void tool(Canvas canvas, String tool, int face, int ink, float corner, boolean nocturne) {
        drawFace(canvas, face, corner, nocturne);
        StageIcon icon = new StageIcon(tool, ink);
        float half = Math.min(dp(10), shape.height() / 2 - dp(3));
        icon.setBounds(Math.round(shape.centerX() - half), Math.round(shape.centerY() - half), Math.round(shape.centerX() + half), Math.round(shape.centerY() + half));
        icon.draw(canvas);
    }
}
