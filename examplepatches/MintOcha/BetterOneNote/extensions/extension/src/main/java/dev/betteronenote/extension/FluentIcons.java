package dev.betteronenote.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Renders official Microsoft Fluent UI System Icons (24px regular, MIT license)
 * directly from SVG path data with zero external dependencies and cached Path geometry.
 */
public final class FluentIcons {
    private static final float VIEWBOX = 24f;
    private static final ConcurrentHashMap<String, Path> PATH_CACHE = new ConcurrentHashMap<>();

    // Official Microsoft Fluent UI System Icons (24_regular) — exact SVG path data
    // Shared cloud outline with bottom-right circular badge cutout
    private static final String CLOUD_BADGED_BASE =
        "M12 4.5C9.58676 4.5 7.61684 6.39994 7.50502 8.78512C7.48627 9.18524 7.15641 9.5 6.75585 9.5H6.5C4.84315 9.5 3.5 10.8431 3.5 12.5C3.5 14.1569 4.84315 15.5 6.5 15.5H10.0764C10.0261 15.826 10 16.1599 10 16.5C10 16.6682 10.0064 16.835 10.0189 17H6.5C4.01472 17 2 14.9853 2 12.5C2 10.1564 3.79155 8.23125 6.07981 8.01936C6.54808 5.17188 9.02022 3 12 3C14.9798 3 17.4519 5.17189 17.9202 8.01936C20.2085 8.23125 22 10.1564 22 12.5C22 12.6664 21.991 12.8307 21.9734 12.9925C21.5031 12.2601 20.8898 11.6283 20.1729 11.1365C19.6764 10.165 18.6659 9.5 17.5 9.5H17.2442C16.8436 9.5 16.5137 9.18524 16.495 8.78512C16.3832 6.39994 14.4132 4.5 12 4.5Z";

    private static final String CLOUD_BADGE_CIRCLE =
        "M22 16.5C22 19.5376 19.5376 22 16.5 22C13.4624 22 11 19.5376 11 16.5C11 13.4624 13.4624 11 16.5 11C19.5376 11 22 13.4624 22 16.5Z";

    // ic_fluent_cloud_checkmark_24_regular — inner checkmark glyph
    private static final String BADGE_CHECKMARK =
        "M19.8536 14.1464C19.6583 13.9512 19.3417 13.9512 19.1464 14.1464L15.5 17.7929L13.8536 16.1464C13.6583 15.9512 13.3417 15.9512 13.1464 16.1464C12.9512 16.3417 12.9512 16.6583 13.1464 16.8536L15.1464 18.8536C15.3417 19.0488 15.6583 19.0488 15.8536 18.8536L19.8536 14.8536C20.0488 14.6583 20.0488 14.3417 19.8536 14.1464Z";

    // ic_fluent_cloud_arrow_up_24_regular — inner up-arrow glyph
    private static final String BADGE_ARROW_UP =
        "M16 19.5C16 19.7761 16.2239 20 16.5 20C16.7761 20 17 19.7761 17 19.5V14.7071L18.6464 16.3536C18.8417 16.5488 19.1583 16.5488 19.3536 16.3536C19.5488 16.1583 19.5488 15.8417 19.3536 15.6464L16.8536 13.1464C16.6583 12.9512 16.3417 12.9512 16.1464 13.1464L13.6464 15.6464C13.4512 15.8417 13.4512 16.1583 13.6464 16.3536C13.8417 16.5488 14.1583 16.5488 14.3536 16.3536L16 14.7071V19.5Z";

    // ic_fluent_cloud_error_24_regular — inner exclamation stem + dot
    private static final String BADGE_EXCLAMATION =
        "M16.5 13C16.2239 13 16 13.2239 16 13.5V17.5C16 17.7761 16.2239 18 16.5 18C16.7761 18 17 17.7761 17 17.5V13.5C17 13.2239 16.7761 13 16.5 13Z"
            + "M16.5 20.125C16.8452 20.125 17.125 19.8452 17.125 19.5C17.125 19.1548 16.8452 18.875 16.5 18.875C16.1548 18.875 15.875 19.1548 15.875 19.5C15.875 19.8452 16.1548 20.125 16.5 20.125Z";

    // ic_fluent_arrow_sync_24_regular — crisp circular sync arrows (rotates cleanly while syncing)
    private static final String ARROW_SYNC =
        "M16.2506 5.18011C15.9994 5.50947 16.0627 5.9801 16.3921 6.23128C18.1804 7.59515 19.25 9.70821 19.25 12C19.25 15.736 16.4242 18.812 12.7933 19.2071L13.4697 18.5303C13.7626 18.2374 13.7626 17.7626 13.4697 17.4697C13.2034 17.2034 12.7867 17.1792 12.4931 17.3971L12.409 17.4697L10.409 19.4697C10.1427 19.7359 10.1185 20.1526 10.3364 20.4462L10.409 20.5303L12.409 22.5303C12.7019 22.8232 13.1768 22.8232 13.4697 22.5303C13.7359 22.2641 13.7601 21.8474 13.5423 21.5538L13.4697 21.4697L12.7194 20.7208C17.2154 20.355 20.75 16.5903 20.75 12C20.75 9.23526 19.4582 6.68321 17.3017 5.03856C16.9724 4.78738 16.5017 4.85075 16.2506 5.18011Z"
            + "M10.5303 1.46967C10.2374 1.76256 10.2374 2.23744 10.5303 2.53033L11.2796 3.27923C6.78409 3.6456 3.25 7.41008 3.25 12C3.25 14.6445 4.43126 17.0974 6.43081 18.7491C6.75016 19.0129 7.22289 18.9679 7.48669 18.6485C7.75048 18.3292 7.70545 17.8564 7.3861 17.5926C5.72793 16.2229 4.75 14.1922 4.75 12C4.75 8.26436 7.57532 5.18861 11.2057 4.79301L10.5303 5.46967C10.2374 5.76256 10.2374 6.23744 10.5303 6.53033C10.8232 6.82322 11.2981 6.82322 11.591 6.53033L13.591 4.53033C13.8839 4.23744 13.8839 3.76256 13.591 3.46967L11.591 1.46967C11.2981 1.17678 10.8232 1.17678 10.5303 1.46967Z";

    // ic_fluent_cloud_off_24_regular — offline slashed cloud
    private static final String CLOUD_OFF =
        "M3.28034 2.21968C2.98745 1.92678 2.51257 1.92677 2.21968 2.21966C1.92678 2.51255 1.92677 2.98743 2.21966 3.28032L6.85339 7.91414C6.47198 8.54894 6.20466 9.26014 6.07981 10.0194C3.79155 10.2313 2 12.1564 2 14.5C2 16.9853 4.01472 19 6.5 19H17.5C17.6415 19 17.7815 18.9935 17.9197 18.9807L20.7194 21.7805C21.0123 22.0734 21.4872 22.0734 21.7801 21.7805C22.073 21.4876 22.073 21.0127 21.7801 20.7198L3.28034 2.21968Z"
            + "M16.4391 17.5H6.5C4.84315 17.5 3.5 16.1569 3.5 14.5C3.5 12.8431 4.84315 11.5 6.5 11.5H6.75585C7.15641 11.5 7.48627 11.1852 7.50502 10.7851C7.53463 10.1537 7.69446 9.55623 7.95827 9.01904L16.4391 17.5Z"
            + "M20.5 14.5C20.5 15.2822 20.2007 15.9944 19.7103 16.5285L20.7716 17.5898C21.5331 16.7838 22 15.6964 22 14.5C22 12.1564 20.2085 10.2313 17.9202 10.0194C17.4519 7.17189 14.9798 5 12 5C10.9031 5 9.875 5.29431 8.99031 5.80828L10.1011 6.91911C10.6781 6.65018 11.3215 6.5 12 6.5C14.4132 6.5 16.3832 8.39994 16.495 10.7851C16.5137 11.1852 16.8436 11.5 17.2442 11.5H17.5C19.1569 11.5 20.5 12.8431 20.5 14.5Z";

    // ic_fluent_lock_closed_24_regular — read-only / password-locked section
    private static final String LOCK_CLOSED =
        "M12 1C14.7614 1 17 3.23858 17 6V8.00977C18.6781 8.13743 20 9.5392 20 11.25V18.75C20 20.5449 18.5449 22 16.75 22H7.25C5.45507 22 4 20.5449 4 18.75V11.25C4 9.5392 5.3219 8.13743 7 8.00977V6C7 3.23858 9.23858 1 12 1Z"
            + "M7.25 9.5C6.2835 9.5 5.5 10.2835 5.5 11.25V18.75C5.5 19.7165 6.2835 20.5 7.25 20.5H16.75C17.7165 20.5 18.5 19.7165 18.5 18.75V11.25C18.5 10.2835 17.7165 9.5 16.75 9.5H7.25Z"
            + "M12 13.75C12.6904 13.75 13.25 14.3096 13.25 15C13.25 15.6904 12.6904 16.25 12 16.25C11.3096 16.25 10.75 15.6904 10.75 15C10.75 14.3096 11.3096 13.75 12 13.75Z"
            + "M12 2.5C10.067 2.5 8.5 4.067 8.5 6V8H15.5V6C15.5 4.067 13.933 2.5 12 2.5Z";

    // ic_fluent_tablet_24_regular — local-only notebook stored on device
    private static final String TABLET_LOCAL =
        "M19.7488 4C20.9915 4 21.9988 5.00736 21.9988 6.25V17.7523C21.9988 18.9949 20.9915 20.0023 19.7488 20.0023H4.25C3.00736 20.0023 2 18.9949 2 17.7523V6.25C2 5.00736 3.00736 4 4.25 4H19.7488Z"
            + "M19.7488 5.5H4.25C3.83579 5.5 3.5 5.83579 3.5 6.25V17.7523C3.5 18.1665 3.83579 18.5023 4.25 18.5023H19.7488C20.163 18.5023 20.4988 18.1665 20.4988 17.7523V6.25C20.4988 5.83579 20.163 5.5 19.7488 5.5Z"
            + "M10.25 15.5004H13.75C14.1642 15.5004 14.5 15.8362 14.5 16.2504C14.5 16.6301 14.2178 16.9439 13.8518 16.9936L13.75 17.0004H10.25C9.83579 17.0004 9.5 16.6647 9.5 16.2504C9.5 15.8707 9.78215 15.5569 10.1482 15.5073L10.25 15.5004H13.75H10.25Z";

    // ic_fluent_warning_24_regular — merge conflict warning triangle
    private static final String WARNING_CONFLICT =
        "M9.13848 3.70711C10.3664 1.43126 13.6315 1.43104 14.8592 3.70711L21.6024 16.209C22.7697 18.374 21.2016 21.0014 18.742 21.002H5.25469C2.79486 21.0017 1.22681 18.3742 2.39433 16.209L9.13848 3.70711Z"
            + "M13.5389 4.41902C12.8779 3.1935 11.119 3.19371 10.4578 4.41902L3.71464 16.921C3.08599 18.0867 3.93027 19.5017 5.25469 19.502H18.742C20.0661 19.5014 20.9105 18.0866 20.2821 16.921L13.5389 4.41902Z"
            + "M11.9998 15.0001C12.5521 15.0001 12.9998 15.4478 12.9998 16.0001C12.9998 16.5523 12.5521 17.0001 11.9998 17.0001C11.4477 16.9999 10.9999 16.5522 10.9998 16.0001C10.9998 15.4479 11.4476 15.0002 11.9998 15.0001Z"
            + "M11.9998 7.50007C12.414 7.50007 12.7498 7.83586 12.7498 8.25007V12.7501C12.7498 13.1642 12.414 13.5001 11.9998 13.5001C11.5857 13.4999 11.2499 13.1642 11.2498 12.7501V8.25007C11.2498 7.83593 11.5857 7.5002 11.9998 7.50007Z";

    private FluentIcons() {}

    public static int semanticColor(int syncState, boolean dark) {
        switch (syncState) {
            case BetterPageBridge.SYNC_ACTIVE:
                return dark ? 0xFF64D2FF : 0xFF007AFF;
            case BetterPageBridge.SYNC_PENDING:
                return dark ? 0xFFF59E0B : 0xFFD97706;
            case BetterPageBridge.SYNC_ERROR:
                return dark ? 0xFFFF5A4E : 0xFFDC2626;
            case BetterPageBridge.SYNC_CONFLICT:
                return dark ? 0xFFFF8A3D : 0xFFEA580C;
            case BetterPageBridge.SYNC_OFFLINE:
                return dark ? 0xFFB0B0BE : 0xFF6A6A78;
            case BetterPageBridge.SYNC_READ_ONLY:
                return dark ? 0xFFD6A44A : 0xFF9A6700;
            case BetterPageBridge.SYNC_LOCAL:
                return dark ? 0xFF9E9EAE : 0xFF666676;
            default:
                return dark ? 0xFF30C454 : 0xFF248A3D;
        }
    }

    public static Drawable createSyncIcon(Context ctx, int syncState, int sizeDp, boolean dark) {
        return createSyncIcon(ctx, syncState, sizeDp, dark, dark ? 0xFFE6E6EE : 0xFF2A2A32);
    }

    public static Drawable createSyncIcon(Context ctx, int syncState, int sizeDp, boolean dark, int fg) {
        int sizePx = Math.max(1, Math.round(sizeDp * ctx.getResources().getDisplayMetrics().density));
        int sem = semanticColor(syncState, dark);

        Drawable d;
        switch (syncState) {
            case BetterPageBridge.SYNC_ACTIVE:
                d = new MultiLayerDrawable(sizePx,
                    new Layer(ARROW_SYNC, sem));
                break;
            case BetterPageBridge.SYNC_PENDING:
                d = new MultiLayerDrawable(sizePx,
                    new Layer(CLOUD_BADGED_BASE, fg),
                    new Layer(CLOUD_BADGE_CIRCLE, sem),
                    new Layer(BADGE_ARROW_UP, 0xFFFFFFFF));
                break;
            case BetterPageBridge.SYNC_ERROR:
                d = new MultiLayerDrawable(sizePx,
                    new Layer(CLOUD_BADGED_BASE, fg),
                    new Layer(CLOUD_BADGE_CIRCLE, sem),
                    new Layer(BADGE_EXCLAMATION, 0xFFFFFFFF));
                break;
            case BetterPageBridge.SYNC_CONFLICT:
                d = new MultiLayerDrawable(sizePx,
                    new Layer(WARNING_CONFLICT, sem));
                break;
            case BetterPageBridge.SYNC_OFFLINE:
                d = new MultiLayerDrawable(sizePx,
                    new Layer(CLOUD_OFF, sem));
                break;
            case BetterPageBridge.SYNC_READ_ONLY:
                d = new MultiLayerDrawable(sizePx,
                    new Layer(LOCK_CLOSED, sem));
                break;
            case BetterPageBridge.SYNC_LOCAL:
                d = new MultiLayerDrawable(sizePx,
                    new Layer(TABLET_LOCAL, sem));
                break;
            default: // SYNC_OK
                d = new MultiLayerDrawable(sizePx,
                    new Layer(CLOUD_BADGED_BASE, fg),
                    new Layer(CLOUD_BADGE_CIRCLE, sem),
                    new Layer(BADGE_CHECKMARK, 0xFFFFFFFF));
                break;
        }
        d.setBounds(0, 0, sizePx, sizePx);
        return d;
    }

    private static final class Layer {
        final Path path;
        final int color;

        Layer(String svgPathData, int color) {
            this.path = parseCached(svgPathData);
            this.color = color;
        }
    }

    private static final class MultiLayerDrawable extends Drawable {
        private final int sizePx;
        private final Layer[] layers;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix matrix = new Matrix();
        private final Path scaled = new Path();

        MultiLayerDrawable(int sizePx, Layer... layers) {
            this.sizePx = sizePx;
            this.layers = layers;
            this.paint.setStyle(Paint.Style.FILL);
        }

        @Override
        public int getIntrinsicWidth() { return sizePx; }

        @Override
        public int getIntrinsicHeight() { return sizePx; }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width() > 0 ? b.width() : sizePx;
            float h = b.height() > 0 ? b.height() : sizePx;
            float s = Math.min(w, h);
            float scale = s / VIEWBOX;
            float ox = b.left + (w - s) * 0.5f;
            float oy = b.top + (h - s) * 0.5f;

            matrix.reset();
            matrix.setScale(scale, scale);
            matrix.postTranslate(ox, oy);

            for (Layer layer : layers) {
                scaled.reset();
                layer.path.transform(matrix, scaled);
                scaled.setFillType(Path.FillType.WINDING);
                paint.setColor(layer.color);
                canvas.drawPath(scaled, paint);
            }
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
        @SuppressWarnings("deprecation")
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static Path parseCached(String d) {
        Path existing = PATH_CACHE.get(d);
        if (existing != null) return existing;
        Path parsed = parseSvgPath(d);
        Path prev = PATH_CACHE.putIfAbsent(d, parsed);
        return prev != null ? prev : parsed;
    }

    /**
     * Minimal, allocation-light SVG path parser supporting M/m, L/l, H/h, V/v, C/c, Z/z
     * (exact subset used by Microsoft Fluent UI System Icons).
     */
    private static Path parseSvgPath(String d) {
        Path p = new Path();
        p.setFillType(Path.FillType.WINDING);
        int len = d.length();
        int[] idx = {0};
        float cx = 0f, cy = 0f, sx = 0f, sy = 0f;
        char cmd = 0;

        while (idx[0] < len) {
            skipSep(d, idx, len);
            if (idx[0] >= len) break;
            char ch = d.charAt(idx[0]);
            if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z')) {
                cmd = ch;
                idx[0]++;
                if (cmd == 'Z' || cmd == 'z') {
                    p.close();
                    cx = sx;
                    cy = sy;
                    continue;
                }
            }
            switch (cmd) {
                case 'M': {
                    cx = nextFloat(d, idx, len);
                    cy = nextFloat(d, idx, len);
                    p.moveTo(cx, cy);
                    sx = cx;
                    sy = cy;
                    cmd = 'L';
                    break;
                }
                case 'm': {
                    cx += nextFloat(d, idx, len);
                    cy += nextFloat(d, idx, len);
                    p.moveTo(cx, cy);
                    sx = cx;
                    sy = cy;
                    cmd = 'l';
                    break;
                }
                case 'L': {
                    cx = nextFloat(d, idx, len);
                    cy = nextFloat(d, idx, len);
                    p.lineTo(cx, cy);
                    break;
                }
                case 'l': {
                    cx += nextFloat(d, idx, len);
                    cy += nextFloat(d, idx, len);
                    p.lineTo(cx, cy);
                    break;
                }
                case 'H': {
                    cx = nextFloat(d, idx, len);
                    p.lineTo(cx, cy);
                    break;
                }
                case 'h': {
                    cx += nextFloat(d, idx, len);
                    p.lineTo(cx, cy);
                    break;
                }
                case 'V': {
                    cy = nextFloat(d, idx, len);
                    p.lineTo(cx, cy);
                    break;
                }
                case 'v': {
                    cy += nextFloat(d, idx, len);
                    p.lineTo(cx, cy);
                    break;
                }
                case 'C': {
                    float x1 = nextFloat(d, idx, len);
                    float y1 = nextFloat(d, idx, len);
                    float x2 = nextFloat(d, idx, len);
                    float y2 = nextFloat(d, idx, len);
                    cx = nextFloat(d, idx, len);
                    cy = nextFloat(d, idx, len);
                    p.cubicTo(x1, y1, x2, y2, cx, cy);
                    break;
                }
                case 'c': {
                    float x1 = cx + nextFloat(d, idx, len);
                    float y1 = cy + nextFloat(d, idx, len);
                    float x2 = cx + nextFloat(d, idx, len);
                    float y2 = cy + nextFloat(d, idx, len);
                    cx += nextFloat(d, idx, len);
                    cy += nextFloat(d, idx, len);
                    p.cubicTo(x1, y1, x2, y2, cx, cy);
                    break;
                }
                default:
                    idx[0]++;
                    break;
            }
        }
        return p;
    }

    private static void skipSep(String s, int[] idx, int len) {
        while (idx[0] < len) {
            char c = s.charAt(idx[0]);
            if (c == ' ' || c == ',' || c == '\t' || c == '\n' || c == '\r') {
                idx[0]++;
            } else {
                break;
            }
        }
    }

    private static float nextFloat(String s, int[] idx, int len) {
        skipSep(s, idx, len);
        int start = idx[0];
        if (start >= len) return 0f;
        char c = s.charAt(idx[0]);
        if (c == '+' || c == '-') idx[0]++;
        boolean dotSeen = false;
        while (idx[0] < len) {
            c = s.charAt(idx[0]);
            if (c >= '0' && c <= '9') {
                idx[0]++;
            } else if (c == '.' && !dotSeen) {
                dotSeen = true;
                idx[0]++;
            } else {
                break;
            }
        }
        if (idx[0] < len && (s.charAt(idx[0]) == 'e' || s.charAt(idx[0]) == 'E')) {
            idx[0]++;
            if (idx[0] < len && (s.charAt(idx[0]) == '+' || s.charAt(idx[0]) == '-')) idx[0]++;
            while (idx[0] < len && s.charAt(idx[0]) >= '0' && s.charAt(idx[0]) <= '9') idx[0]++;
        }
        if (idx[0] == start) return 0f;
        try {
            return Float.parseFloat(s.substring(start, idx[0]));
        } catch (NumberFormatException ignored) {
            return 0f;
        }
    }
}
