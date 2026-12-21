package cv.nguoiquanli.nqlpatches.extension.tuya;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** Exact interface labels only. Keep unknown values and user content intact. */
final class DeviceLabels {
    private static final Pattern SPACE = Pattern.compile("[\\s\\p{Z}]+");
    private static final Pattern INVISIBLE = Pattern.compile("[\\u200b-\\u200f\\ufeff]");
    private static final Pattern FIRMWARE = Pattern.compile(
            "kiểm tra (?:bản )?(?:nâng|ngâng|nâg|cập) (?:cấp|nhật) (?:firmware|phần mềm|chương trình cơ sở)");
    private DeviceLabels() {}

    static String translate(String input) {
        if (input == null || input.isEmpty() || input.length() > 96) return null;
        String key = Normalizer.normalize(input, Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
        key = SPACE.matcher(INVISIBLE.matcher(key).replaceAll("")).replaceAll(" ").trim();
        switch (key) {
            case "split quick controls": return "Tách điều khiển nhanh";
            case "device network": return "Mạng thiết bị";
            case "device review":
            case "phân tích thiết bị": return "Đánh giá thiết bị";
            case "display remote control":
            case "khán giả điều khiển từ xa": return "Hiển thị điều khiển từ xa";
            case "device settings": return "Cài đặt thiết bị";
            case "general settings": return "Cài đặt chung";
            case "accessory management": return "Quản lý phụ kiện";
            case "check for firmware update":
            case "check for firmware updates":
            case "check for firmware upgrade":
            case "check firmware update":
            case "check firmware upgrade":
            case "firmware update":
            case "firmware upgrade":
            case "nâng cấp firmware":
            case "cập nhật firmware": return "Cập nhật phần mềm";
            case "đây là phiên bản mới nhất":
            case "this is the latest version": return "Đã cập nhật";
            case "all on": return "Bật tất cả";
            case "all off": return "Tắt tất cả";
            case "timer": return "Hẹn giờ";
            case "setting":
            case "settings": return "Cài đặt";
            case "on": return "Bật";
            case "off": return "Tắt";
            default: return FIRMWARE.matcher(key).matches() ? "Cập nhật phần mềm" : null;
        }
    }
}
