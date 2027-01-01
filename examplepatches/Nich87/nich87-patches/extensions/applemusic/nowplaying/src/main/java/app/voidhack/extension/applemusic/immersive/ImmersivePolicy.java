package app.voidhack.extension.applemusic.immersive;

final class ImmersivePolicy {
    static final long MISSING_ARTWORK_GRACE_MS = 750L;

    enum Artwork { NATIVE, COVER, SPLIT_COVER }

    enum Media { STATIC, SQUARE_MOTION, TALL_MOTION, MUSIC_VIDEO }

    static Media media(boolean tall, float surfaceAlpha, float imageAlpha, boolean squareMotion) {
        if (tall) return Media.TALL_MOTION;
        if (squareMotion) return Media.SQUARE_MOTION;
        // Native video fades the image out and the texture in. A newly inflated card
        // can have both children at alpha 1 with the image covering the texture.
        if (surfaceAlpha > .05f && imageAlpha < .99f) return Media.MUSIC_VIDEO;
        return Media.STATIC;
    }

    static boolean interactive(boolean reserved, boolean clickable, boolean longClickable, boolean touchFocusable) {
        return reserved || clickable || longClickable || touchFocusable;
    }

    static boolean invisibleChrome(boolean owned, float alpha) {
        return owned && alpha <= .05f;
    }

    static boolean active(boolean enabled, boolean resumed, boolean shown, boolean focused) {
        return enabled && resumed && shown && focused;
    }

    static boolean prepareOnSlide(float offset) { return offset > .01f; }

    static boolean prepareOnState(int state, float offset) {
        return state != 4 && state != 5 && (state == 1 || state == 3 || prepareOnSlide(offset));
    }

    static int ambientChannel(float channel) {
        return Math.round(.35f * channel);
    }

    static float regionMean(byte[] luminance, int size, float left, float top, float right, float bottom) {
        int x0 = Math.max(0, Math.min(size - 1, (int) (left * size)));
        int y0 = Math.max(0, Math.min(size - 1, (int) (top * size)));
        int x1 = Math.max(x0 + 1, Math.min(size, (int) Math.ceil(right * size)));
        int y1 = Math.max(y0 + 1, Math.min(size, (int) Math.ceil(bottom * size)));
        int sum = 0;
        for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) sum += luminance[y * size + x] & 255;
        }
        return sum / (255f * (x1 - x0) * (y1 - y0));
    }

    private static float smoothRamp(float brightness, float threshold) {
        float t = Math.max(0f, Math.min(1f, (brightness - threshold) / (1f - threshold)));
        return t * t * (3f - 2f * t);
    }

    static int depthAlpha(float brightness, boolean split) {
        float highlights = smoothRamp(brightness, .55f);
        return Math.round(split ? 24 + 44 * brightness + 142 * highlights
                                : 28 + 52 * brightness + 134 * highlights);
    }

    static int depthOpacity(float quiet) {
        return Math.round(255 * (1 - .70f * quiet));
    }

    static int splitContentOpacity(float quiet, float titleProgress) {
        return Math.max(depthOpacity(quiet), Math.round(255 * Math.max(0f, Math.min(1f, titleProgress))));
    }

    static int titleScrimAlpha(boolean retain, boolean hidden, float brightness) {
        return retain && hidden ? Math.round(255 * smoothRamp(brightness, .35f)) : 0;
    }

    static float retainedAlpha(float nativeAlpha, boolean subtitle, float progress) {
        float target = subtitle ? Math.max(nativeAlpha, .72f) : nativeAlpha * .85f;
        return nativeAlpha + (target - nativeAlpha) * progress;
    }

    static Artwork artwork(boolean enabled, boolean ready, Media media, boolean split) {
        if (!enabled || !ready || media != Media.STATIC) return Artwork.NATIVE;
        return split ? Artwork.SPLIT_COVER : Artwork.COVER;
    }

    // Glide clears the image between tracks and may reuse the same bitmap with new pixels.
    static final class ArtworkSource {
        enum Action { NONE, CANCEL, HOLD, REUSE, PREPARE, APPLY }

        private Object displayedToken, requestedToken;
        private int displayedGen, requestedGen, generation;
        private boolean hasFrame, inFlight, missingPending;

        boolean ready() { return hasFrame; }
        int ticket() { return generation; }

        Action onSource(Object token, int gen) {
            if (token == null) {
                if (requestedToken == null && !inFlight && (!hasFrame || missingPending)) return Action.NONE;
                generation++;
                inFlight = false;
                return missing();
            }
            if (requestedToken == token && requestedGen == gen) return Action.NONE;
            requestedToken = token;
            requestedGen = gen;
            missingPending = false;
            generation++;
            inFlight = !(hasFrame && displayedToken == token && displayedGen == gen);
            return inFlight ? Action.PREPARE : Action.REUSE;
        }

        Action onPrepared(int ticket, Object token, int gen, boolean succeeded) {
            if (generation != ticket || !inFlight) return Action.NONE;
            inFlight = false;
            if (!succeeded) return missing();
            missingPending = false;
            hasFrame = true;
            displayedToken = token;
            displayedGen = gen;
            return Action.APPLY;
        }

        private Action missing() {
            requestedToken = null;
            requestedGen = 0;
            missingPending = hasFrame;
            return missingPending ? Action.HOLD : Action.CANCEL;
        }

        boolean onMissingTimeout() {
            if (!missingPending || requestedToken != null || inFlight) return false;
            dropFrame();
            return true;
        }

        boolean onClear() {
            boolean wasReady = hasFrame;
            generation++;
            requestedToken = null;
            requestedGen = 0;
            inFlight = false;
            dropFrame();
            return wasReady;
        }

        private void dropFrame() {
            missingPending = hasFrame = false;
            displayedToken = null;
            displayedGen = 0;
        }
    }

    static boolean expanded(boolean active, int state, float offset, boolean previouslyExpanded) {
        return active && state == 3 && offset >= (previouslyExpanded ? .96f : .98f);
    }

    static float backdropAlpha(float offset) {
        float t = Math.max(0f, Math.min(1f, (offset - .35f) / .63f));
        return t * t * (3f - 2f * t);
    }

    static boolean phoneLandscape(boolean landscape, int smallestWidthDp) {
        return landscape && smallestWidthDp < 600;
    }

    static boolean autoHide(boolean active, boolean playing, boolean touching, boolean reactionOpen,
                            boolean phoneLandscape, int timeout) {
        return active && playing && !touching && !reactionOpen && !phoneLandscape && timeout > 0;
    }

    // All inputs are physical X coordinates in the player root. NaN denotes an unmeasured edge.
    static float splitFraction(float width, float divider, float artworkEnd, float contentStart, boolean rtl) {
        if (insideColumns(divider, width)) return divider / width;
        if (rtl ? artworkEnd >= contentStart : artworkEnd <= contentStart) {
            float middle = (artworkEnd + contentStart) / 2;
            if (insideColumns(middle, width)) return middle / width;
        }
        return .5f;
    }

    static boolean insideColumns(float x, float width) {
        return width > 0 && x >= .25f * width && x <= .75f * width;
    }

    static final class SplitGeometry {
        final float left, right, featherStart, featherEnd, scrimStart, boundary, contentEdge;

        SplitGeometry(float width, float height, float fraction, boolean rtl) {
            boundary = width * fraction;
            float artworkWidth = rtl ? width - boundary : boundary;
            // On tall foldables, limit the feather's reach into the controls column.
            float span = Math.min(width, Math.max(artworkWidth * 1.12f, Math.min(height * 1.06f, width * .62f)));
            left = rtl ? width - span : 0;
            right = rtl ? width : span;
            featherStart = rtl ? width - artworkWidth * .72f : artworkWidth * .72f;
            featherEnd = rtl ? left : right;
            scrimStart = rtl ? width - artworkWidth * .65f : artworkWidth * .65f;
            contentEdge = rtl ? 0 : width;
        }
    }

    static final class Tap {
        private final int slop;
        private float downX, downY;
        private boolean possible;

        Tap(int slop) { this.slop = slop; }

        void start(float x, float y, boolean eligible) {
            downX = x;
            downY = y;
            possible = eligible;
        }

        boolean track(float x, float y) {
            possible = possible && withinSlop(x - downX, y - downY, slop);
            return possible;
        }

        boolean possible() { return possible; }
        void cancel() { possible = false; }
    }

    private static boolean withinSlop(float dx, float dy, int slop) {
        return dx * dx + dy * dy < (float) slop * slop;
    }

    private ImmersivePolicy() {}
}
