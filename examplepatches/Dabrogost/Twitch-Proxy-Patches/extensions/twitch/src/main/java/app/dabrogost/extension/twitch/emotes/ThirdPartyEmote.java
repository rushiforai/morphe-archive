package app.dabrogost.extension.twitch.emotes;

/**
 * Immutable metadata model for a single 7TV, BTTV, or FFZ emote.
 */
public final class ThirdPartyEmote {
    public static final String SYNTHETIC_PREFIX = "m3p_";
    public static final String ZERO_WIDTH_PREFIX = "mzw_";
    public static final String ICON_PREFIX = "m3p_icon_";

    public enum Provider {
        SEVENTV("7tv", "7TV"),
        BTTV("bttv", "BTTV"),
        FFZ("ffz", "FFZ");

        public final String prefix;
        public final String displayName;

        Provider(String prefix, String displayName) {
            this.prefix = prefix;
            this.displayName = displayName;
        }

        public static Provider fromPrefix(String prefix) {
            if ("7tv".equals(prefix)) {
                return SEVENTV;
            }
            if ("bttv".equals(prefix)) {
                return BTTV;
            }
            if ("ffz".equals(prefix)) {
                return FFZ;
            }
            return null;
        }
    }

    public enum Scope {
        CHANNEL("Channel"),
        GLOBAL("Global");

        public final String label;

        Scope(String label) {
            this.label = label;
        }
    }

    public final Provider provider;
    public final Scope scope;
    public final String rawId;
    public final String code;
    public final String syntheticId;
    public final boolean animated;
    public final boolean zeroWidth;
    public final String author;
    public final int width;
    public final int height;
    public final String animatedUrl1x;
    public final String animatedUrl2x;
    public final String animatedUrl3x;
    public final String staticUrl1x;
    public final String staticUrl2x;
    public final String staticUrl3x;

    public ThirdPartyEmote(
            Provider provider,
            Scope scope,
            String rawId,
            String code,
            boolean animated,
            boolean zeroWidth,
            String author,
            int width,
            int height,
            String animatedUrl1x,
            String animatedUrl2x,
            String animatedUrl3x,
            String staticUrl1x,
            String staticUrl2x,
            String staticUrl3x
    ) {
        this.provider = provider;
        this.scope = scope;
        this.rawId = rawId;
        this.code = code;
        this.syntheticId = buildSyntheticId(provider, rawId);
        this.animated = animated;
        this.zeroWidth = zeroWidth;
        this.author = author;
        this.width = width;
        this.height = height;
        this.animatedUrl1x = animatedUrl1x;
        this.animatedUrl2x = animatedUrl2x;
        this.animatedUrl3x = animatedUrl3x;
        this.staticUrl1x = staticUrl1x;
        this.staticUrl2x = staticUrl2x;
        this.staticUrl3x = staticUrl3x;
    }

    public static String buildSyntheticId(Provider provider, String rawId) {
        return SYNTHETIC_PREFIX + provider.prefix + "_" + sanitizeId(rawId);
    }

    public static boolean isSyntheticId(String id) {
        return id != null && (id.startsWith(SYNTHETIC_PREFIX) || id.startsWith(ZERO_WIDTH_PREFIX));
    }

    public static String providerIconUrl(Provider provider) {
        return "https://static-cdn.jtvnw.net/emoticons/v2/"
                + ICON_PREFIX + provider.prefix + "/static/dark/2.0";
    }

    private static String sanitizeId(String rawId) {
        if (rawId == null || rawId.isEmpty()) {
            return "unknown";
        }
        StringBuilder sb = new StringBuilder(rawId.length());
        for (int i = 0; i < rawId.length(); i++) {
            char c = rawId.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')) {
                sb.append(c);
            }
        }
        return sb.length() > 0 ? sb.toString() : "unknown";
    }

    public String urlFor(int scale, boolean wantAnimated) {
        if (wantAnimated && animated) {
            String u = pickScale(scale, animatedUrl1x, animatedUrl2x, animatedUrl3x);
            if (u != null && !u.isEmpty()) {
                return u;
            }
        }
        String s = pickScale(scale, staticUrl1x, staticUrl2x, staticUrl3x);
        if (s != null && !s.isEmpty()) {
            return s;
        }
        return pickScale(scale, animatedUrl1x, animatedUrl2x, animatedUrl3x);
    }

    private static String pickScale(int scale, String u1, String u2, String u3) {
        if (scale >= 3) {
            if (u3 != null && !u3.isEmpty()) return u3;
            if (u2 != null && !u2.isEmpty()) return u2;
            return u1;
        }
        if (scale == 2) {
            if (u2 != null && !u2.isEmpty()) return u2;
            if (u3 != null && !u3.isEmpty()) return u3;
            return u1;
        }
        if (u1 != null && !u1.isEmpty()) return u1;
        if (u2 != null && !u2.isEmpty()) return u2;
        return u3;
    }

    public String displayOwnerTitle() {
        String base = provider.displayName + " " + scope.label;
        if (author != null && !author.trim().isEmpty()) {
            return provider.displayName + " (" + author.trim() + ")";
        }
        return base;
    }
}
