package app.voidhack.extension.applemusic.tablet;

/** Pure-JVM layout and immersive system-bar policies for split-view Now Playing. */
public final class SplitControlsPolicy {
    public static final float NATIVE_TOP_INSET = 0.08f;
    public static final float COMPACT_TOP_INSET = 0.015625f;
    public static final float TABLET_TOP_INSET = 0.24f;

    /** Matches View.SYSTEM_UI_FLAG_HIDE_NAVIGATION (0x2). */
    public static final int FLAG_HIDE_NAVIGATION = 0x0002;

    /** Matches View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION (0x1002). */
    public static final int FLAG_LYRICS_IMMERSIVE = 0x1002;

    private SplitControlsPolicy() {}

    public static boolean useTabletLayout(int width, int height) {
        return width > height;
    }

    /** All coordinates are window-relative, with system insets already removed. */
    public static int headerViewportHeight(int windowTop, int windowBottom, int listTop, int miniPlayerTop) {
        int top = Math.max(windowTop, listTop);
        int bottom = miniPlayerTop > top ? Math.min(windowBottom, miniPlayerTop) : windowBottom;
        return Math.max(1, bottom - top);
    }

    /** Shared by the XML playlist header and the Compose album page. All sizes are dp. */
    public static final class HeaderFit {
        public final boolean compact;
        public final float edge, top, bottom, artwork, column, button, gap, play;
        public final float metadata, actionSpacing;
        public final boolean tightText, hideDescription, headerFirst;

        // Window shape is independent of the list's dimensions after insets and playback.
        public HeaderFit(boolean landscape, float width, float height) {
            compact = landscape && (width < 720 || height < 362);
            edge = compact ? Math.max(12, Math.min(24, (width - 280) / 12)) : 32;
            top = compact ? Math.max(4, Math.min(10, (height - 100) / 20)) : 14;
            bottom = compact ? Math.max(6, Math.min(24, (height - 100) / 8)) : 48;
            float content = Math.max(1, height - top - bottom);
            float inner = width - 3 * edge;
            float minimumColumn = Math.min(220, Math.max(0, inner - 88));
            artwork = compact ? Math.min(content, Math.max(56, Math.min(300,
                    Math.min(inner * .4f, inner - minimumColumn)))) : 300;
            column = Math.max(1, inner - artwork);
            gap = column < 288 ? 4 : 8;
            float diameter = height < 112 ? 36 : height < 160 || column < 220 ? 40 : 48;
            button = compact ? Math.min(diameter, Math.max(24, (column - 100) / 2)) : 48;
            play = Math.min(160, Math.max(1, column - 2 * button - 4 * gap));
            // Leave a full action row below the text even when the cover is shorter.
            actionSpacing = compact && height < 140 ? 2 : 14;
            metadata = Math.max(1, content - button - actionSpacing);
            tightText = compact && (height < 220 || column < 240);
            hideDescription = compact && height < 190;
            headerFirst = landscape && (compact || height < 450);
        }

        // Compose's structural equality policy suppresses writes on unchanged layout passes.
        @Override public boolean equals(Object other) {
            if (!(other instanceof HeaderFit)) return false;
            HeaderFit fit = (HeaderFit) other;
            if (compact != fit.compact || headerFirst != fit.headerFirst) return false;
            return !compact || (edge == fit.edge && top == fit.top && bottom == fit.bottom
                    && artwork == fit.artwork && column == fit.column && button == fit.button
                    && metadata == fit.metadata && actionSpacing == fit.actionSpacing
                    && tightText == fit.tightText && hideDescription == fit.hideDescription);
        }

        @Override public int hashCode() {
            return compact ? java.util.Objects.hash(edge, top, bottom, artwork, column, button,
                    metadata, actionSpacing, tightText, hideDescription) : Boolean.hashCode(headerFirst);
        }
    }

    public static boolean compactNavigation(float widthDp, float heightDp) {
        return widthDp < 720f || heightDp < 480f;
    }

    public static float topNavPadding(float widthDp, float padding) {
        // Allow for independent rounding of the tab gutters at fractional densities.
        return Math.min(padding, Math.max(4f, padding - (480f - widthDp) / 7f));
    }

    /** Reserve Back, Share and More even if Compose has already removed one of them. */
    public static final class NavigationRegion {
        private final float gap;
        private final float density;
        private int diameter;
        private final int width;
        private float left;
        private float right;

        public NavigationRegion(int width, int insetLeft, int insetRight, float density, boolean rtl) {
            this.density = density;
            diameter = Math.round(38f * density);
            gap = 8f * density;
            this.width = width;
            left = insetLeft + (rtl ? 98f : 48f) * density + gap;
            right = width - insetRight - (rtl ? 48f : 98f) * density - gap;
        }

        public void includeAction(float actionLeft, float actionRight, int height) {
            diameter = Math.min(diameter, height);
            includeAction(actionLeft, actionRight);
        }

        public void includeAction(float actionLeft, float actionRight) {
            if (actionLeft + actionRight < width) {
                left = Math.max(left, actionRight + gap);
            } else {
                right = Math.min(right, actionLeft - gap);
            }
        }

        public NavigationFit fit(int barLeft, int barWidth, int barHeight, int tabsHeight, int windowHeight) {
            // Anchor all tabs to the 64dp detail toolbar. The tabs themselves use
            // ?actionBarSize (56dp or 64dp), and some pages expose no action views.
            float offsetY = Math.max(0f, (Math.round(64f * density) - tabsHeight) / 2f);
            boolean compact = compactNavigation(width / density, windowHeight / density)
                    || barWidth > right - left;
            if (!compact && barLeft >= left && barLeft + barWidth <= right) {
                return new NavigationFit(offsetY);
            }
            if (compact && offsetY > 0f) {
                // Match Compose's integer top edge for odd pixel diameters.
                float inset = (barHeight - diameter) / 2f;
                offsetY = (float) Math.floor(inset + offsetY) - inset;
            }
            return new NavigationFit(barLeft, barLeft + barWidth, this, 0f, offsetY,
                    barHeight, compact ? diameter : barHeight);
        }
    }

    /** Keep the pill centered whenever possible, then shift it before shrinking it. */
    public static final class NavigationFit {
        public final float scale;
        public final float offset;
        public final float offsetY;
        public final boolean clearsActions;

        private NavigationFit(float offsetY) {
            scale = 1f;
            offset = 0f;
            this.offsetY = offsetY;
            clearsActions = true;
        }

        public NavigationFit(int width, int left, int right, int insetLeft, int insetRight,
                             float density, boolean rtl) {
            this(left, right, new NavigationRegion(width, insetLeft, insetRight, density, rtl),
                    0f, 0f, 0f, 0f);
        }

        public NavigationFit(int left, int right, NavigationRegion region,
                             float barCenterY, float actionCenterY, float barHeight, float actionHeight) {
            this(region.width, left, right, region.left, region.right,
                    barCenterY, actionCenterY, barHeight, actionHeight);
        }

        /** Fits the pill between the measured floating actions instead of guessed dp margins. */
        public NavigationFit(int width, int left, int right, float availableLeft, float availableRight,
                             float barCenterY, float actionCenterY, float barHeight, float actionHeight) {
            availableLeft = Math.max(0f, availableLeft);
            availableRight = Math.min(width, availableRight);
            float size = right - left;
            if (size <= 0f) {
                scale = 1f;
                offset = 0f;
                offsetY = actionCenterY - barCenterY;
                clearsActions = false;
                return;
            }
            float heightScale = barHeight > 0 && actionHeight > 0 ? actionHeight / barHeight : 1f;
            float widthScale = Math.max(1f, availableRight - availableLeft) / size;
            scale = Math.min(1f, Math.min(widthScale, heightScale));
            float halfWidth = size * scale / 2f;
            float center = width / 2f;
            if (center - halfWidth < availableLeft || center + halfWidth > availableRight) {
                center = (availableLeft + availableRight) / 2f;
            }
            offset = center - (left + right) / 2f;
            offsetY = actionCenterY - barCenterY;
            clearsActions = center - halfWidth >= availableLeft - 0.001f
                    && center + halfWidth <= availableRight + 0.001f;
        }

        /** Compatibility constructor for callers that only need horizontal fitting. */
        public NavigationFit(int width, int left, int right, float availableLeft, float availableRight,
                             float barCenterY, float actionCenterY) {
            this(width, left, right, availableLeft, availableRight,
                    barCenterY, actionCenterY, 0f, 0f);
        }
    }

    public static boolean protectsCollapseStart(boolean hitsSing, int smallestWidthDp,
            boolean windowInLandscape, java.util.function.BooleanSupplier hitsLowerControls) {
        return hitsSing || (smallestWidthDp >= 600 && windowInLandscape && hitsLowerControls.getAsBoolean());
    }

    /** Visible root-relative bounds of the tablet controls column below transport. */
    public static final class CollapseZone {
        private int left;
        private int right;
        private final int bottom;
        private int transportBottom = Integer.MIN_VALUE;
        private int actionTop = Integer.MAX_VALUE;

        public CollapseZone(int left, int right, int bottom) {
            this.left = left;
            this.right = right;
            this.bottom = bottom;
        }

        public void includeHorizontalSpan(int left, int right) {
            this.left = Math.min(this.left, left);
            this.right = Math.max(this.right, right);
        }

        public void includeSplitColumn(boolean rtl, int pageLeft, int pageRight,
                int columnLeft, int columnRight) {
            includeHorizontalSpan(rtl ? columnLeft : pageLeft, rtl ? pageRight : columnRight);
        }

        public void includeTransportBottom(int bottom) {
            transportBottom = Math.max(transportBottom, bottom);
        }

        public void includeActionTop(int top) {
            actionTop = Math.min(actionTop, top);
        }

        public boolean contains(int x, int y) {
            int top = transportBottom == Integer.MIN_VALUE ? actionTop : transportBottom;
            return x >= left && x < right && y >= top && y < bottom;
        }
    }

    /** Returns the timed-lyrics top inset fraction for the current viewport. */
    public static float lyricsTopInsetFraction(
            boolean splitInstalled, int smallestScreenWidthDp, int screenWidthDp) {
        if (!splitInstalled) return NATIVE_TOP_INSET;
        if (smallestScreenWidthDp >= 600 && screenWidthDp >= 720) {
            return TABLET_TOP_INSET;
        }
        return COMPACT_TOP_INSET;
    }

    /**
     * Computes updated {@code decorView.getSystemUiVisibility()} flags matching Apple Music's own
     * lyrics immersive toggle ({@code f1.g(..., LYRICS)} / {@code PlayerLyricsViewFragment.x2}).
     */
    public static int applySystemNavHidden(int currentFlags, boolean hide) {
        boolean isHidden = (currentFlags & FLAG_HIDE_NAVIGATION) == FLAG_HIDE_NAVIGATION;
        if (hide) {
            return isHidden ? currentFlags : (currentFlags | FLAG_LYRICS_IMMERSIVE);
        }
        return isHidden ? (currentFlags & ~FLAG_LYRICS_IMMERSIVE) : currentFlags;
    }
}
