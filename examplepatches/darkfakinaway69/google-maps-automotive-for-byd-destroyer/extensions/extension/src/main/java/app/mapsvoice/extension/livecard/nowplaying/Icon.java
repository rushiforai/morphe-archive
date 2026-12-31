package app.mapsvoice.extension.livecard.nowplaying;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * The card's icons: Google's Material Symbols (Rounded, weight 400), the icons of Material 3 / Compose Material 3,
 * exactly as Google publishes them (Apache License 2.0), drawn from their SVG paths on the symbols' 960-unit grid,
 * filling the icon's box. Play, pause, previous, next, the note and the layout button use the filled style.
 */
final class Icon extends Drawable {
    static final int PLAY = 0, PAUSE = 1, PREVIOUS = 2, NEXT = 3, NOTE = 4, CLOSE = 5, LYRICS = 6;
    /** The layout button (one symbol for every layout). */
    static final int LAYOUT_BACKDROP = 7, LAYOUT_COVER = 8;
    /** The buttons above the progress line: like (outline / filled when liked), shuffle, repeat (all / one). */
    static final int LIKE = 9, LIKED = 10, SHUFFLE = 11, REPEAT = 12, REPEAT_ONE = 13;
    /** Two cards, one above the other: shows the Car info card too. */
    static final int SPLIT = 14;
    /** The closed Car info tab (owner, 2026-12-21): the battery's bolt and a solid fuel pump, as on the card. */
    static final int BOLT = 15, FUEL = 16;
    /** The radio's picture on the music card: it sends none. */
    static final int RADIO = 17;
    private static final String SVG_RADIO = "M160-80q-33 0-56.500-23.500T80-160v-480q0-27 15-47.500t37-28.500l504-204 28 68-332 132h468q33 0 56.500 23.500"
            + "T880-640v480q0 33-23.500 56.500T800-80zM320-160q50 0 85-35t35-85-35-85-85-35-85 35-35 85 35 85 85 35z"
            + "M160-480h480v-80h80v80h80v-160H160z";
    private static final String SVG_BOLT = "M520-880L160-400L440-400L400-80L760-560L480-560Z";
    private static final String SVG_FUEL = "M240-840h240q80 0 80 80v640H160v-640q0-80 80-80zM260-740v160h200v-160z"
            + "M560-560h64q80 0 80 80v200q0 40 40 40t40-40v-336L692-708l56-56 92 92q24 24 24 56v336q0 120-120 120t-120-120v-200H560z";

    /** play_arrow, filled */
    private static final String SVG_PLAY_ARROW_FILL =
            "M320-273v-414q0-17 12-28.5t28-11.5q5 0 10.5 1.5T381-721l326 207q9 6 13.5 15t4.5 19q0 10-4.5 19T707-446L381-239q-5 3-10.5 4.5T360-233q-16 0-28-11.5T320-273Z";
    /** pause, filled */
    private static final String SVG_PAUSE_FILL =
            "M640-200q-33 0-56.5-23.5T560-280v-400q0-33 23.5-56.5T640-760q33 0 56.5 23.5T720-680v400q0 33-23.5 56.5T640-200Zm-320 0q-33 0-56.5-23.5T240-280v-400q0-33 23.5-56.5T320-760q33 0 56.5 23.5T400-680v400q0 33-23.5 56.5T320-200Z";
    /** skip_previous, filled */
    private static final String SVG_SKIP_PREVIOUS_FILL =
            "M220-280v-400q0-17 11.5-28.5T260-720q17 0 28.5 11.5T300-680v400q0 17-11.5 28.5T260-240q-17 0-28.5-11.5T220-280Zm458-1L430-447q-9-6-13.5-14.5T412-480q0-10 4.5-18.5T430-513l248-166q5-4 11-5t11-1q16 0 28 11t12 29v330q0 18-12 29t-28 11q-5 0-11-1t-11-5Z";
    /** skip_next, filled */
    private static final String SVG_SKIP_NEXT_FILL =
            "M660-280v-400q0-17 11.5-28.5T700-720q17 0 28.5 11.5T740-680v400q0 17-11.5 28.5T700-240q-17 0-28.5-11.5T660-280Zm-440-35v-330q0-18 12-29t28-11q5 0 11 1t11 5l248 166q9 6 13.5 14.5T548-480q0 10-4.5 18.5T530-447L282-281q-5 4-11 5t-11 1q-16 0-28-11t-12-29Z";
    /** music_note, filled */
    private static final String SVG_MUSIC_NOTE_FILL =
            "M287-167q-47-47-47-113t47-113q47-47 113-47 23 0 42.5 5.5T480-418v-382q0-17 11.5-28.5T520-840h160q17 0 28.5 11.5T720-800v80q0 17-11.5 28.5T680-680H560v400q0 66-47 113t-113 47q-66 0-113-47Z";
    /** close */
    private static final String SVG_CLOSE =
            "M480-424 284-228q-11 11-28 11t-28-11q-11-11-11-28t11-28l196-196-196-196q-11-11-11-28t11-28q11-11 28-11t28 11l196 196 196-196q11-11 28-11t28 11q11 11 11 28t-11 28L536-480l196 196q11 11 11 28t-11 28q-11 11-28 11t-28-11L480-424Z";
    /** lyrics */
    private static final String SVG_LYRICS =
            "M280-400h80q17 0 28.5-11.5T400-440q0-17-11.5-28.5T360-480h-80q-17 0-28.5 11.5T240-440q0 17 11.5 28.5T280-400Zm480-80q-50 0-85-35t-35-85q0-50 35-85t85-35q11 0 21 2t19 5v-167q0-17 11.5-28.5T840-920h80q17 0 28.5 11.5T960-880q0 17-11.5 28.5T920-840h-40v240q0 50-35 85t-85 35Zm-480-40h200q17 0 28.5-11.5T520-560q0-17-11.5-28.5T480-600H280q-17 0-28.5 11.5T240-560q0 17 11.5 28.5T280-520Zm0-120h200q17 0 28.5-11.5T520-680q0-17-11.5-28.5T480-720H280q-17 0-28.5 11.5T240-680q0 17 11.5 28.5T280-640Zm320 400H240l-92 92q-6 6-13 9t-15 3q-16 0-28-11.5T80-177v-623q0-33 23.5-56.5T160-880h440q33 0 56.5 23.5T680-800v17q-24 11-44 27t-36 36v-80H160v527l47-47h393v-160q16 20 36 36t44 27v97q0 33-23.5 56.5T600-240Zm-440-80v-480 480Z";
    /** space_dashboard, filled */
    private static final String SVG_SPACE_DASHBOARD_FILL =
            "M200-120q-33 0-56.5-23.5T120-200v-560q0-33 23.5-56.5T200-840h160q33 0 56.5 23.5T440-760v560q0 33-23.5 56.5T360-120H200Zm400 0q-33 0-56.5-23.5T520-200v-200q0-33 23.5-56.5T600-480h160q33 0 56.5 23.5T840-400v200q0 33-23.5 56.5T760-120H600Zm0-440q-33 0-56.5-23.5T520-640v-120q0-33 23.5-56.5T600-840h160q33 0 56.5 23.5T840-760v120q0 33-23.5 56.5T760-560H600Z";
    /** thumb_up from the Material Symbols Rounded font (fill 0; weight 400, grade 0, 24 px), from its outline points */
    private static final String SVG_THUMB_UP =
            "M840 -640Q872 -640 896 -616Q920 -592 920 -560L920 -480Q920 -473 918 -465Q916 -457 914 -450L794 -168Q785 -148 764 -134Q743 -120 720 -120L280 -120Q280 -120 280 -120Q280 -120 280 -120L280 -640Q280 -640 280 -640Q280 -640 280 -640L520 -878Q535 -893 555.5 -895.5Q576 -898 595 -888Q614 -878 623 -860Q632 -842 627 -823L582 -640L840 -640ZM360 -606L360 -200Q360 -200 360 -200Q360 -200 360 -200L720 -200Q720 -200 720 -200Q720 -200 720 -200L840 -480L840 -560Q840 -560 840 -560Q840 -560 840 -560L480 -560L534 -780L360 -606ZM160 -120Q127 -120 103.5 -143.5Q80 -167 80 -200L80 -560Q80 -593 103.5 -616.5Q127 -640 160 -640L280 -640Q280 -640 280 -640Q280 -640 280 -640L280 -560L160 -560Q160 -560 160 -560Q160 -560 160 -560L160 -200Q160 -200 160 -200Q160 -200 160 -200L280 -200L280 -120Q280 -120 280 -120Q280 -120 280 -120L160 -120ZM360 -200L360 -606L360 -606L360 -560L360 -560Q360 -560 360 -560Q360 -560 360 -560L360 -480L360 -200Q360 -200 360 -200Q360 -200 360 -200L360 -200Q360 -200 360 -200Q360 -200 360 -200Z";
    /** thumb_up, from the same font at fill 1: the same points, so the two blend as the symbol fills in */
    private static final String SVG_THUMB_UP_FILL =
            "M840 -640Q872 -640 896 -616Q920 -592 920 -560L920 -480Q920 -473 918.5 -465Q917 -457 914 -450L794 -168Q785 -148 764 -134Q743 -120 720 -120L400 -120Q367 -120 343.5 -143.5Q320 -167 320 -200L320 -607Q320 -623 326.5 -637.5Q333 -652 344 -663L561 -879Q576 -893 596.5 -896Q617 -899 636 -889Q655 -879 663.5 -861Q672 -843 667 -824L622 -640L840 -640ZM400 -606L400 -200Q400 -200 400 -200Q400 -200 400 -200L720 -200Q720 -200 720 -200Q720 -200 720 -200L840 -480L840 -560Q840 -560 840 -560Q840 -560 840 -560L520 -560L574 -780L400 -606ZM160 -120Q127 -120 103.5 -143.5Q80 -167 80 -200L80 -560Q80 -593 103.5 -616.5Q127 -640 160 -640L160 -640Q193 -640 216.5 -616.5Q240 -593 240 -560L240 -560L240 -560Q240 -560 240 -560Q240 -560 240 -560L240 -200Q240 -200 240 -200Q240 -200 240 -200L240 -200L240 -200Q240 -167 216.5 -143.5Q193 -120 160 -120L160 -120ZM400 -200L400 -606L574 -780L520 -560L840 -560Q840 -560 840 -560Q840 -560 840 -560L840 -480L720 -200Q720 -200 720 -200Q720 -200 720 -200L400 -200Q400 -200 400 -200Q400 -200 400 -200Z";
    /** shuffle */
    private static final String SVG_SHUFFLE =
            "M600-160q-17 0-28.5-11.5T560-200q0-17 11.5-28.5T600-240h64l-99-99q-12-12-11.5-28.5T566-396q12-12 28.5-12t28.5 12l97 98v-62q0-17 11.5-28.5T760-400q17 0 28.5 11.5T800-360v160q0 17-11.5 28.5T760-160H600Zm-428-12q-11-11-11-28t11-28l492-492h-64q-17 0-28.5-11.5T560-760q0-17 11.5-28.5T600-800h160q17 0 28.5 11.5T800-760v160q0 17-11.5 28.5T760-560q-17 0-28.5-11.5T720-600v-64L228-172q-11 11-28 11t-28-11Zm-1-560q-11-11-11-28t11-28q11-11 27.5-11t28.5 11l168 167q11 11 11.5 27.5T395-565q-11 11-28 11t-28-11L171-732Z";
    /** repeat */
    private static final String SVG_REPEAT =
            "m274-200 34 34q12 12 11.5 28T308-110q-12 12-28.5 12.5T251-109L148-212q-6-6-8.5-13t-2.5-15q0-8 2.5-15t8.5-13l103-103q12-12 28.5-11.5T308-370q11 12 11.5 28T308-314l-34 34h406v-120q0-17 11.5-28.5T720-440q17 0 28.5 11.5T760-400v120q0 33-23.5 56.5T680-200H274Zm412-480H280v120q0 17-11.5 28.5T240-520q-17 0-28.5-11.5T200-560v-120q0-33 23.5-56.5T280-760h406l-34-34q-12-12-11.5-28t11.5-28q12-12 28.5-12.5T709-851l103 103q6 6 8.5 13t2.5 15q0 8-2.5 15t-8.5 13L709-589q-12 12-28.5 11.5T652-590q-11-12-11.5-28t11.5-28l34-34Z";
    /** repeat_one */
    private static final String SVG_REPEAT_ONE =
            "M460-540h-30q-13 0-21.5-8.5T400-570q0-13 8.5-21.5T430-600h50q17 0 28.5 11.5T520-560v170q0 13-8.5 21.5T490-360q-13 0-21.5-8.5T460-390v-150ZM274-200l34 34q12 12 11.5 28T308-110q-12 12-28.5 12.5T251-109L148-212q-6-6-8.5-13t-2.5-15q0-8 2.5-15t8.5-13l103-103q12-12 28.5-11.5T308-370q11 12 11.5 28T308-314l-34 34h406v-120q0-17 11.5-28.5T720-440q17 0 28.5 11.5T760-400v120q0 33-23.5 56.5T680-200H274Zm412-480H280v120q0 17-11.5 28.5T240-520q-17 0-28.5-11.5T200-560v-120q0-33 23.5-56.5T280-760h406l-34-34q-12-12-11.5-28t11.5-28q12-12 28.5-12.5T709-851l103 103q6 6 8.5 13t2.5 15q0 8-2.5 15t-8.5 13L709-589q-12 12-28.5 11.5T652-590q-11-12-11.5-28t11.5-28l34-34Z";

    /** splitscreen (two rounded boxes, one above the other) */
    private static final String SVG_SPLIT =
            "M760-120H200q-33 0-56.5-23.5T120-200v-240h720v240q0 33-23.5 56.5T760-120Zm0-80v-160H200v160h560ZM120-520v-240q0-33 23.5-56.5T200-840h560q33 0 56.5 23.5T840-760v240H120Zm80-80h560v-160H200v160Z";
    private static final Path[] symbols = new Path[RADIO + 1];   // every kind (it was 15: the bolt and fuel showed as notes)

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Matrix fit = new Matrix();
    private int kind;
    /** How filled the like symbol is (0 = outline, 1 = filled): Material's fill axis, animated as a song is liked. */
    private float fill;
    private static SvgPath thumbOutline, thumbFilled;
    /** How far the icon is drawn to the side of its place (a skip button's nudge), in pixels. */
    private float shift;

    Icon(int kind, int color) {
        this.kind = kind;
        paint.setStyle(Paint.Style.FILL);
        setColor(color);
    }

    void setColor(int color) {
        paint.setColor(color);
        invalidateSelf();
    }

    void setShift(float shift) {
        if (this.shift == shift) return;
        this.shift = shift;
        invalidateSelf();
    }

    void setKind(int kind) {
        if (this.kind == kind) return;
        this.kind = kind;
        invalidateSelf();
    }

    int kind() {
        return kind;
    }

    /** The like symbol's fill (0..1), blending its outline into its filled form. */
    void setFill(float fill) {
        fill = Math.max(0f, Math.min(1f, fill));
        if (this.fill == fill) return;
        this.fill = fill;
        invalidateSelf();
    }

    private static String svg(int kind) {
        switch (kind) {
            case PLAY:
                return SVG_PLAY_ARROW_FILL;
            case PAUSE:
                return SVG_PAUSE_FILL;
            case PREVIOUS:
                return SVG_SKIP_PREVIOUS_FILL;
            case NEXT:
                return SVG_SKIP_NEXT_FILL;
            case NOTE:
                return SVG_MUSIC_NOTE_FILL;
            case CLOSE:
                return SVG_CLOSE;
            case LYRICS:
                return SVG_LYRICS;
            case LAYOUT_BACKDROP:
                return SVG_SPACE_DASHBOARD_FILL;
            case LAYOUT_COVER:
                return SVG_SPACE_DASHBOARD_FILL;
            case LIKE:
                return SVG_THUMB_UP;
            case LIKED:
                return SVG_THUMB_UP_FILL;
            case SHUFFLE:
                return SVG_SHUFFLE;
            case SPLIT:
                return SVG_SPLIT;
            case BOLT:
                return SVG_BOLT;
            case FUEL:
                return SVG_FUEL;
            case RADIO:
                return SVG_RADIO;
            case REPEAT:
                return SVG_REPEAT;
            default:
                return SVG_REPEAT_ONE;
        }
    }

    /** The symbol for [kind], read once from its SVG path (its grid moved from -960..0 to 0..960). */
    private static Path symbol(int kind) {
        if (kind < 0 || kind >= symbols.length) kind = NOTE;
        if (symbols[kind] == null) {
            Path p = SvgPath.parse(svg(kind));
            p.offset(0f, 960f);
            symbols[kind] = p;
        }
        return symbols[kind];
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float s = Math.min(b.width(), b.height());
        if (s <= 0) return;
        fit.setScale(s / 960f, s / 960f);
        fit.postTranslate(b.centerX() - s / 2f + shift, b.centerY() - s / 2f);
        if (kind == LIKE && fill > 0f && fill < 1f) {   // filling in: the outline blended into the filled form
            if (thumbOutline == null) {
                thumbOutline = SvgPath.read(SVG_THUMB_UP);
                thumbFilled = SvgPath.read(SVG_THUMB_UP_FILL);
            }
            if (thumbOutline.blends(thumbFilled)) {
                thumbOutline.blend(thumbFilled, fill, path);
                path.offset(0f, 960f);
                path.transform(fit);
                canvas.drawPath(path, paint);
                return;
            }
        }
        symbol(kind == LIKE && fill >= 1f ? LIKED : kind).transform(fit, path);
        canvas.drawPath(path, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
