package app.template.extension.zalo.voice;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/** "High quality voice messages": the AAC settings Zalo records with. Each method keeps Zalo's own value while off. */
@SuppressWarnings("unused")
public final class VoiceQuality {
    private static final int BIT_RATE = 128_000;
    private static final int SAMPLING_RATE = 44_100;

    private VoiceQuality() { }

    public static int bitRate(int original) {
        return isHigh() ? Math.max(BIT_RATE, original) : original;
    }

    public static int samplingRate(int original) {
        return isHigh() ? Math.max(SAMPLING_RATE, original) : original;
    }

    private static boolean isHigh() {
        return NezumiPrefs.bool(ZaloEnv.appContext(Patch.HIGH_QUALITY_VOICE_MESSAGES), NezumiPrefs.HIGH_QUALITY_VOICE, false);
    }
}
