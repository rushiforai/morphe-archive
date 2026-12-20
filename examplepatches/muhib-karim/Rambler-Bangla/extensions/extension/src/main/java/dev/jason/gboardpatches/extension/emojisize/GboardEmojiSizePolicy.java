package dev.jason.gboardpatches.extension.emojisize;

public final class GboardEmojiSizePolicy {
    public static final String EMOJI_SCALE_SUPPORTED_FLAG = "emoji_scale_supported";

    private GboardEmojiSizePolicy() {}

    public static Object maybeForce(String flagName, Object stockResult, boolean enabled) {
        return enabled && EMOJI_SCALE_SUPPORTED_FLAG.equals(flagName) && Boolean.FALSE.equals(stockResult)
                ? Boolean.TRUE : stockResult;
    }
}
