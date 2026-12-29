package app.voidhack.extension.applemusic.quality;

import android.content.Context;
import java.util.Locale;

final class DownsampleText {
    private DownsampleText() {}

    static String get(Context context, String key) {
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        int i;
        switch (locale.getLanguage()) {
            case "vi": i = 0; break;
            case "ja": i = 2; break;
            case "ko": i = 3; break;
            case "zh":
                boolean traditional = "Hant".equals(locale.getScript()) || "TW".equals(locale.getCountry())
                    || "HK".equals(locale.getCountry());
                i = traditional ? 5 : 4;
                break;
            default: i = 1;
        }
        String[] texts;
        switch (key) {
            case "title": texts = new String[] {"Cho phép giảm mẫu bài hát", "Allow Downsampling song", "曲のダウンサンプリングを許可", "곡 다운샘플링 허용", "允许歌曲降采样", "允許歌曲降取樣"}; break;
            case "desc": texts = new String[] {"Khi bài hát có bit/kHz vượt khả năng của thiết bị đầu ra, Apple Music sẽ chọn luồng cao nhất mà thiết bị xử lý được (không dưới 48 kHz). Áp dụng từ bài tiếp theo.", "When a song exceeds the bit depth/kHz your output device can handle, Apple Music picks the highest stream the device can process (never below 48 kHz). Applies from the next song.", "曲のビット/kHzが出力デバイスの処理能力を超える場合、デバイスが処理できる最高のストリームを選びます（48 kHz未満にはなりません）。次の曲から適用されます。", "곡의 비트/kHz가 출력 장치의 처리 한계를 넘으면 장치가 처리할 수 있는 가장 높은 스트림을 선택합니다(48 kHz 미만으로는 내리지 않음). 다음 곡부터 적용됩니다.", "当歌曲的位深/kHz超出输出设备的处理能力时，Apple Music 会选择设备能处理的最高音质流（不低于 48 kHz）。从下一首歌开始生效。", "當歌曲的位元深度/kHz超出輸出裝置的處理能力時，Apple Music 會選擇裝置能處理的最高音質串流（不低於 48 kHz）。從下一首歌開始生效。"}; break;
            default: return key;
        }
        return texts[i];
    }
}
