package app.voidhack.extension.applemusic.quality;

import static app.voidhack.extension.applemusic.quality.AudioQualityModels.*;

final class PlaybackBadge {
    final long queueId;
    final String mediaId;
    final int variant;
    final int depth;
    final int rate;
    final String codec;
    final boolean binaural;

    PlaybackBadge(long queueId, String mediaId, int variant, int depth, int rate, String codec, boolean binaural) {
        this.queueId = queueId;
        this.mediaId = mediaId;
        this.variant = variant;
        this.depth = depth;
        this.rate = rate;
        this.codec = codec;
        this.binaural = binaural;
    }

    static boolean validItem(long queue, String media) {
        return queue != -1 && media != null && !media.isEmpty() && !"0".equals(media) && !"-1".equals(media);
    }

    boolean matches(PlaybackBadge other) {
        return other != null && queueId == other.queueId && mediaId.equals(other.mediaId);
    }

    static long eventQueue(Object period) {
        return period instanceof Long id && id > 0 ? id : -1L;
    }

    boolean compatibleWith(int otherVariant, String otherCodec) {
        String a = normalizeCodecLabel(codec);
        String b = normalizeCodecLabel(otherCodec);
        if (!a.isEmpty() && !b.isEmpty() && !a.equals(b)) return false;
        if (variant < 0 || otherVariant < 0 || variant == otherVariant) return true;
        // HLS can omit its sample rate, so Exo reports plain Lossless for Hi-Res ALAC.
        return (variant == VARIANT_LOSSLESS || variant == VARIANT_HI_RES_LOSSLESS)
                && (otherVariant == VARIANT_LOSSLESS || otherVariant == VARIANT_HI_RES_LOSSLESS);
    }

    static PlaybackBadge decoded(long queue, String media, long eventQueue, int downloadVariant,
            int bits, int sampleRate, String mime, String group) {
        if (!validItem(queue, media) || sampleRate <= 0 || eventQueue != queue) return null;
        boolean binaural = group != null && group.contains("binaural");
        int variant;
        switch (resolveTier(VARIANT_UNKNOWN, mime, sampleRate)) {
            case HI_RES_LOSSLESS: variant = VARIANT_HI_RES_LOSSLESS; break;
            case LOSSLESS: variant = VARIANT_LOSSLESS; break;
            case DOLBY_ATMOS: variant = VARIANT_DOLBY_ATMOS; break;
            case DOLBY_AUDIO: variant = VARIANT_DOLBY_AUDIO; break;
            case HIGH_QUALITY:
                if (!binaural && downloadVariant >= VARIANT_LOSSLESS) return null;
                variant = group != null && group.contains("audio-stereo-256")
                        ? VARIANT_HIGH_QUALITY : VARIANT_HIGH_EFFICIENCY;
                break;
            default: return null;
        }
        return new PlaybackBadge(queue, media, variant, bits, sampleRate, mime, binaural);
    }

    boolean isAac() {
        return (variant == VARIANT_HIGH_EFFICIENCY || variant == VARIANT_HIGH_QUALITY)
                && "AAC".equals(normalizeCodecLabel(codec));
    }

    private boolean absent() {
        return variant < 0 && codec == null && rate <= 0 && depth <= 0;
    }

    boolean hasFormat() {
        return variant >= 0 || rate > 0 || (codec != null && !codec.isEmpty());
    }

    boolean needsRenderer() {
        return absent() || (variant < VARIANT_LOSSLESS && codec != null && !codec.isEmpty());
    }

    PlaybackBadge resolve(PlaybackBadge previous, PlaybackBadge live, PlaybackBadge saved, boolean playing) {
        if (!needsRenderer()) return this;
        if (matches(live) && (absent() || live.variant >= VARIANT_LOSSLESS || isAac())) return live;
        if (matches(previous) && previous.variant >= VARIANT_LOSSLESS) return previous;
        if (!playing && absent() && matches(saved)) return saved;
        return this;
    }

    boolean showAac(boolean nativeVisible, boolean currentQueue, boolean verified) {
        return !nativeVisible && currentQueue && verified && isAac() && !binaural;
    }
}
