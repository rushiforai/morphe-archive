package dev.materialtidal.extension.tidal.widget;

/**
 * Pure-JVM responsive size-tier solver and geometry helper for MaterialTidal's
 * 4 scalable M3-Expressive homescreen widgets.
 */
public final class ExpressiveWidgetLayoutSolver {

    public enum WidgetFamily {
        PILL,
        CARD,
        ART,
        SPLIT
    }

    public enum SizeTier {
        PILL_COMPACT("mt_widget_pill_compact"),
        PILL_STANDARD("mt_widget_pill_medium"),
        PILL_WIDE("mt_widget_pill_wide"),
        CARD_MEDIUM("mt_widget_card_medium"),
        CARD_LARGE("mt_widget_card_large"),
        ART_SQUARE("mt_widget_art_square"),
        ART_WIDE("mt_widget_art_wide"),
        SPLIT_COMPACT("mt_widget_split_compact"),
        SPLIT_CARD("mt_widget_split_card");

        public final String layoutName;

        SizeTier(String layoutName) {
            this.layoutName = layoutName;
        }
    }

    private static final int MAX_BITMAP_SIDE_PX = 560;
    private static final int MAX_BITMAP_PIXELS = 260_000;

    private ExpressiveWidgetLayoutSolver() {
    }

    /**
     * Maps a widget family and current cell/dp dimensions into the optimal responsive layout tier.
     */
    public static SizeTier resolveTier(WidgetFamily family, int widthDp, int heightDp) {
        int w = Math.max(80, widthDp);
        int h = Math.max(48, heightDp);

        switch (family) {
            case PILL:
                if (h >= 120 && w >= 220) {
                    return SizeTier.CARD_MEDIUM;
                }
                if (w < 200) {
                    return SizeTier.PILL_COMPACT;
                }
                if (w < 300) {
                    return SizeTier.PILL_STANDARD;
                }
                return SizeTier.PILL_WIDE;

            case CARD:
                if (h < 105) {
                    if (w < 200) {
                        return SizeTier.PILL_COMPACT;
                    }
                    return w < 300 ? SizeTier.PILL_STANDARD : SizeTier.PILL_WIDE;
                }
                return h >= 190 ? SizeTier.CARD_LARGE : SizeTier.CARD_MEDIUM;

            case ART:
                if (w < 205 || h < 105) {
                    return SizeTier.ART_SQUARE;
                }
                return SizeTier.ART_WIDE;

            case SPLIT:
                if (h < 105) {
                    return SizeTier.SPLIT_COMPACT;
                }
                return SizeTier.SPLIT_CARD;

            default:
                return SizeTier.PILL_STANDARD;
        }
    }

    /**
     * Computes memory-safe pixel dimensions for canvas-rendered RemoteViews bitmaps so
     * Binder IPC stays well below Android's TransactionTooLargeException limit.
     */
    public static int[] computeSafeBitmapPx(int widthDp, int heightDp, float density) {
        float d = Math.max(1f, Math.min(4f, density));
        int wPx = Math.max(48, Math.round(Math.max(60, widthDp) * d));
        int hPx = Math.max(48, Math.round(Math.max(44, heightDp) * d));

        int maxSide = Math.max(wPx, hPx);
        if (maxSide > MAX_BITMAP_SIDE_PX) {
            float scale = (float) MAX_BITMAP_SIDE_PX / (float) maxSide;
            wPx = Math.max(32, Math.round(wPx * scale));
            hPx = Math.max(32, Math.round(hPx * scale));
        }

        long totalPixels = (long) wPx * (long) hPx;
        if (totalPixels > MAX_BITMAP_PIXELS) {
            double scale = Math.sqrt((double) MAX_BITMAP_PIXELS / (double) totalPixels);
            wPx = Math.max(32, (int) Math.floor(wPx * scale));
            hPx = Math.max(32, (int) Math.floor(hPx * scale));
        }

        return new int[]{wPx, hPx};
    }

    /**
     * Converts a TIDAL cover UUID or raw URL into a 640x640 CDN artwork URL.
     */
    public static String resolveTidalCoverUrl(String coverUuidOrUrl) {
        if (coverUuidOrUrl == null) {
            return null;
        }
        String trimmed = coverUuidOrUrl.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        return "https://resources.tidal.com/images/" + trimmed.replace('-', '/') + "/640x640.jpg";
    }
}
