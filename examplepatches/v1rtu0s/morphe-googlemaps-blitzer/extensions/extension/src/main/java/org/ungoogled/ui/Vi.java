package org.ungoogled.ui;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Vietnamese for the mod's own screens. The mod writes its texts in English; when the app's language (Maps' own
 * language setting, or the phone's) is Vietnamese, [t] gives the Vietnamese for an English text that is listed
 * here, and the English text itself for any that is not.
 */
public final class Vi {
    private Vi() {
    }

    private static final Map<String, String> VI = new HashMap<>();

    private static void p(String en, String vi) {
        VI.put(en, vi);
    }

    static {
        // Pages and rows.
        p("Customization", "Tùy chỉnh");
        p("Navigation vehicle", "Phương tiện dẫn đường");
        p("Car", "Ô tô");
        p("Motorcycle", "Xe máy");
        p("Applies to the next route", "Áp dụng từ tuyến tiếp theo");
        p("Export debug logs", "Xuất log debug");
        p("Save the last 5 minutes of Maps logs as a ZIP file", "Lưu log của Maps trong 5 phút gần nhất thành tệp ZIP");
        p("Preparing debug logs…", "Đang thu thập log debug…");
        p("Debug logs saved", "Đã lưu log debug");
        p("ZIP saved. No Maps logs in the last 5 minutes.", "Đã lưu ZIP. Maps không có dòng log nào trong 5 phút vừa rồi.");
        p("Could not export debug logs", "Không thể xuất log debug");
        p("Power Saving Options", "Tùy chọn tiết kiệm pin");
        p("Speeding chime", "Chuông cảnh báo quá tốc độ");
        p("UI", "Giao diện");
        p("Hide Telemetry", "Ẩn dữ liệu theo dõi");
        p("Misc Features", "Tính năng khác");
        p("Close", "Đóng");
        p("Cancel", "Hủy");
        p("Off", "Tắt");
        p("On", "Bật");
        p(" & ", " và ");
        p("Restarting Maps to apply", "Đang khởi động lại Maps để áp dụng");

        // UI.
        p("Rectangle Shapes", "Hình chữ nhật");
        p("Changes circle & oval icons to squares & rectangles", "Đổi biểu tượng tròn và bầu dục thành vuông và chữ nhật");
        p("Black theme", "Giao diện đen");
        p("Choosing a theme in Maps settings turns this off", "Chọn giao diện trong cài đặt Maps sẽ tắt mục này");
        p("Light map", "Bản đồ sáng");
        p("Keeps the map light when menus are dark", "Giữ bản đồ sáng khi menu tối");
        p("120 refresh rate", "Tần số quét 120");
        p("Clean navigation map", "Bản đồ dẫn đường tối giản");
        p("Adds a button in navigation to hide place pins and surrounding street names while keeping the current and upcoming turn street names.",
                "Thêm nút khi dẫn đường để ẩn địa điểm và tên đường phụ, vẫn giữ tên đường hiện tại và đoạn sắp rẽ.");

        // Hide telemetry.
        p("Sponsored content", "Nội dung được tài trợ");
        p("Hide sponsored content", "Ẩn nội dung được tài trợ");
        p("Removes promoted pins & sponsored search results", "Xóa ghim quảng cáo và kết quả tìm kiếm được tài trợ");
        p("Explore sheet", "Bảng Khám phá");
        p("Hide explore sheet", "Ẩn bảng Khám phá");
        p("Bottom tabs", "Thanh tab dưới");
        p("Hide bottom tabs", "Ẩn thanh tab dưới");
        p("Suggestions", "Gợi ý");
        p("Hide suggestions", "Ẩn gợi ý");
        p("Hide AI", "Ẩn AI");

        // Misc.
        p("Zoom controls in navigation", "Nút thu phóng khi dẫn đường");
        p("Better offline maps", "Bản đồ ngoại tuyến tốt hơn");
        p("Location source", "Nguồn vị trí");
        p("Android location API", "API vị trí Android");
        p("Maps lacks sign-in support. Patch it again with microG or microG-RE.",
                "Maps chưa được vá để đăng nhập. Hãy vá lại với microG hoặc microG-RE.");
        p("Maps was patched for %s. Install it to sign in.",
                "Maps đã được vá cho %1$s. Hãy cài %1$s để đăng nhập.");
        p("%s is disabled. Enable it to sign in.", "%s đang bị tắt. Hãy bật lại để đăng nhập.");
        p("Sign in to Maps", "Đăng nhập vào Maps");
        p("You can still use Maps without signing in.", "Bạn vẫn có thể dùng Maps mà không cần đăng nhập.");
        p("Get microG-RE", "Tải microG-RE");
        p("Open app settings", "Mở cài đặt ứng dụng");
        p("Not now", "Để sau");
        p("Don't show again", "Không hiện lại");
        p("Google Play Services or microG", "Google Play Services hoặc microG");
        p("Map region", "Khu vực bản đồ");
        p("Automatic", "Tự động");
        p("Automatic (your SIM's country)", "Tự động (quốc gia của SIM)");
        p("Follow playing media", "Theo dõi nhạc đang phát");
        p("Not on a root mount install", "Không có trên bản cài root mount");
        p("Needs notification access", "Cần quyền truy cập thông báo");
        p("Media apps in navigation", "Ứng dụng nhạc khi dẫn đường");
        p("All, the one playing first", "Tất cả, ưu tiên ứng dụng đang phát");

        // Speeding chime.
        p("Past the speed limit", "Vượt tốc độ giới hạn");
        p("When the speedometer turns red", "Khi đồng hồ tốc độ chuyển đỏ");
        p("10 mph or 20 km/h over the limit", "Vượt giới hạn 10 mph hoặc 20 km/h");

        // Power saving.
        p("Power saving mode", "Chế độ tiết kiệm pin");
        p("Enables the power saving mode from pixels for all devices", "Bật chế độ tiết kiệm pin của Pixel cho mọi thiết bị");
        p("Open without locking", "Mở không cần khóa");
        p("A button in navigation opens the power saving screen", "Một nút khi dẫn đường mở màn hình tiết kiệm pin");
        p("Auto-switch when idle", "Tự chuyển khi không dùng");
        p("After 15 seconds", "Sau 15 giây");
        p("After 30 seconds", "Sau 30 giây");
        p("After 1 minute", "Sau 1 phút");
        p("After 2 minutes", "Sau 2 phút");
        p("After ", "Sau ");
        p(" seconds", " giây");
        p("Normal screen near turns", "Màn hình thường khi gần chỗ rẽ");
        p("Back after 30 seconds", "Quay lại sau 30 giây");
        p("Back after 1 minute", "Quay lại sau 1 phút");
        p("Back after 2 minutes", "Quay lại sau 2 phút");
        p("Back after 5 minutes", "Quay lại sau 5 phút");
        p(" m before a turn, ", " m trước chỗ rẽ, ");
        p("back after ", "quay lại sau ");
        p("Speedometer", "Đồng hồ tốc độ");
        p("Your speed and the speed limit on the power saving screen", "Tốc độ của bạn và giới hạn tốc độ trên màn hình tiết kiệm pin");
        p("Lower frame rate", "Giảm tốc độ khung hình");
        p("While navigating", "Khi dẫn đường");
        p("Everywhere", "Mọi nơi");
        p(": 15 fps and 30 Hz, as on the power saving screen", ": 15 fps và 30 Hz, như trên màn hình tiết kiệm pin");
        p("Power saving theme", "Giao diện tiết kiệm pin");
        p("While navigating: the power saving screen's black map", "Khi dẫn đường: bản đồ đen của màn hình tiết kiệm pin");
        p("Everywhere: the power saving screen's black map, roads only, no place names",
                "Mọi nơi: bản đồ đen của màn hình tiết kiệm pin, chỉ có đường, không có tên địa điểm");

        // Android Auto.
        p("Background location for Android Auto", "Vị trí nền cho Android Auto");
        p("Waze Mod background location", "Vị trí nền của Waze Mod");
        p("Tap to open Permissions > Location and select Allow all the time for Waze Mod.",
                "Chưa cấp vị trí nền. Chạm để mở cài đặt Waze Mod, chọn Quyền > Vị trí > Luôn cho phép.");
        p("Background location allowed. Tap to enable precise location for Waze Mod.",
                "Đã cấp vị trí nền. Chạm để bật vị trí chính xác cho Waze Mod.");
        p("Allowed all the time with precise location", "Đã cấp vị trí chính xác và luôn cho phép");
        p("Could not open app settings", "Không thể mở cài đặt ứng dụng");
        p("In Android settings, open Permissions > Location. Choose Allow all the time and enable precise location.",
                "Trong cài đặt Android, mở Quyền > Vị trí. Chọn Luôn cho phép và bật Vị trí chính xác.");
        p("Flash red border when speeding", "Nháy viền đỏ khi quá tốc độ");
        p("Map controls", "Điều khiển bản đồ");
        p("Rotary controls", "Điều khiển bằng núm xoay");
        p("Native Maps controls (experimental)", "Điều khiển gốc của Maps (thử nghiệm)");
        p("Non-touch displays only. Restart Android Auto. Use the arrows, select and back if the host captures the dial.",
                "Chỉ cho màn hình không cảm ứng. Khởi động lại Android Auto. Dùng các nút mũi tên, chọn và quay lại nếu Android Auto giữ sự kiện xoay.");
        p("Search map", "Tìm kiếm trên bản đồ");
        p("Recenter map", "Về vị trí hiện tại");
        p("Start navigation", "Bắt đầu dẫn đường");
        p("Stop navigation", "Dừng dẫn đường");
        p("Waze Mod source", "Nguồn Waze Mod");
        p("Alert source", "Nguồn cảnh báo");
        p("Choose alert source", "Chọn nguồn cảnh báo");
        p("Choose the alert source and manage its access", "Chọn nguồn cảnh báo và quản lý quyền chia sẻ");
        p("Manage alert access", "Quản lý quyền chia sẻ cảnh báo");
        p("VIETMAP LIVE widget", "Widget VIETMAP LIVE");
        p("VIETMAP LIVE 3.4.3 with its stock widget is required", "Cần VIETMAP LIVE 3.4.3 có widget gốc");
        p("Lets Maps read the VIETMAP LIVE 3.4.3 widget", "Cho Maps đọc widget VIETMAP LIVE 3.4.3");
        p("The VIETMAP LIVE widget is connected.", "Đã kết nối widget VIETMAP LIVE.");
        p("Disconnect widget", "Ngắt kết nối widget");
        p("WYN with Share Alerts is not installed", "Chưa cài WYN có Share Alerts");
        p("Lets Maps read speed, speed limit and alerts from WYN", "Cho Maps đọc tốc độ, giới hạn tốc độ và cảnh báo từ WYN");
        p("Allow Maps to read WYN alerts", "Cho phép Maps đọc cảnh báo WYN");
        p("Tap to open WYN's permission screen", "Chạm để mở màn hình cấp quyền của WYN");
        p("Open the phone to let Maps read WYN alerts", "Mở điện thoại để cho phép Maps đọc cảnh báo WYN");
        p("Speed limit on phone", "Biển giới hạn trên điện thoại");
        p("Show on phone map", "Hiện trên bản đồ điện thoại");
        p("Open %s", "Mở %s");
        p("Starting %s…", "Đang khởi động %s…");
        p("Auto-start Waze Mod in background", "Tự động chạy Waze Mod ngầm");
        p("Start Waze when Maps opens on the phone or Android Auto. Only sessions started by Maps stop automatically.",
                "Tự mở Waze khi vào Maps trên điện thoại hoặc Android Auto. Chỉ tự dừng phiên do Maps mở.");
        p("Open Waze Mod for Android Auto alerts", "Mở Waze Mod để nhận cảnh báo trên Android Auto");
        p("Allow location access in Waze Mod when parked", "Khi đã đỗ xe, hãy cấp quyền vị trí cho Waze Mod");
        p("Waze Mod could not start automatically. Tap when parked to open it.",
                "Waze Mod không thể tự khởi động. Khi đã đỗ xe, chạm để mở ứng dụng.");
        p("Mute Waze Mod in background", "Tắt tiếng Waze Mod khi chạy ngầm");
        p("Silence only the Waze session started by Maps", "Chỉ tắt tiếng phiên Waze do Maps mở");
        p("Read only · Tap to allow background startup", "Chỉ đọc · Chạm để cấp quyền chạy nền");
        p("Read only · Update Waze Mod for background startup", "Chỉ đọc · Cập nhật Waze Mod để chạy nền");
        p("Enable %s in background", "Cho %s chạy nền");
        p("Connect %s", "Kết nối %s");
        p("Could not open the alert source", "Không thể mở ứng dụng nguồn cảnh báo");
        p("Upcoming alerts", "Cảnh báo phía trước");
        p(" min", " phút");
        p("Alert size", "Cỡ cảnh báo");
        p("Auto-fit speedometer", "Tự thu nhỏ ô tốc độ");
        p("Shrinks the speedometer when there is less room", "Thu nhỏ ô tốc độ khi vùng hiển thị thiếu chỗ");
        p("Ignore speedometer SafeZone", "Bỏ qua SafeZone của ô tốc độ");
        p("Allows the speedometer to cover cards and buttons", "Cho phép ô tốc độ đè lên thẻ và nút");
        p("Rail (V2)", "Dải (V2)");
        p("List (V1)", "Danh sách (V1)");
        p("Request Waze Mod permission", "Yêu cầu quyền Waze Mod");
        p("Lets Maps read speed, speed limit and alerts from Waze Mod",
                "Cho Maps đọc tốc độ, giới hạn tốc độ và cảnh báo từ Waze Mod");
        p("Waze Mod with the Data API is not installed", "Chưa cài Waze Mod có Data API");
        p("Request xADAS permission", "Yêu cầu quyền xADAS");
        p("Maps is already allowed in xADAS", "Maps đã được cấp quyền trong xADAS");
        p("Allow Maps in xADAS: open its notification or Settings", "Hãy cho phép Maps trong xADAS: mở thông báo hoặc Cài đặt của xADAS");
        p("Turn on sharing with other apps in xADAS Pro Settings first", "Hãy bật chia sẻ với ứng dụng khác trong Cài đặt xADAS Pro trước");
        p("Maps is turned off in xADAS Settings", "Maps đang bị tắt trong Cài đặt xADAS");
        p("Distance to the vehicle ahead. In xADAS Pro turn on sharing with other apps, then allow Maps",
                "Khoảng cách tới xe phía trước. Trong xADAS Pro bật chia sẻ với ứng dụng khác, rồi cho phép Maps");
        p("xADAS is not installed", "Chưa cài xADAS");
        p("Waze Mod", "Waze Mod");
        p("Allowed", "Đã cấp quyền");
        p("Checking access…", "Đang kiểm tra quyền…");
        p("Not allowed yet", "Chưa cấp quyền");
        p("Not allowed, or sharing is off in xADAS Pro", "Chưa cấp quyền, hoặc xADAS Pro đang tắt chia sẻ");
        p("Not installed", "Chưa cài");
        p("Installed, but without the Data API (needs V14 or newer)", "Đã cài, nhưng chưa có Data API (cần V14 trở lên)");
        p("Could not check", "Không kiểm tra được");
        p("Style", "Kiểu");
        p("Position", "Vị trí");
        p("Speedometer size", "Cỡ đồng hồ tốc độ");
        p("Speed dial beside the sign", "Đồng hồ tốc độ cạnh biển báo");
        p("Small speed badge on the sign", "Huy hiệu tốc độ nhỏ trên biển báo");
        p("Show current speed", "Hiện tốc độ hiện tại");
        p("Signs only", "Chỉ biển báo");
        p("Speedometer with alerts (V3)", "Đồng hồ tích hợp cảnh báo (V3)");
        p("Left", "Bên trái");
        p("Right", "Bên phải");
        p("Left edge", "Sát mép trái");
        p("Right edge", "Sát mép phải");
        p("Alert position", "Vị trí cảnh báo");
        p("Top right", "Góc trên bên phải");
        p("Top left", "Góc trên bên trái");
        p("Bottom left", "Góc dưới bên trái");
        p("Bottom right", "Góc dưới bên phải");
        p("Allow Maps to read Waze Mod data", "Cho phép Maps đọc dữ liệu Waze Mod");
        p("Tap to open Waze Mod's permission screen", "Chạm để mở màn hình cấp quyền của Waze Mod");
        p("Open the phone to let Maps read Waze Mod data", "Mở điện thoại để cho phép Maps đọc dữ liệu Waze Mod");
        p("Turn preview card", "Thẻ xem trước ngã rẽ");
        p("Long-press to restore the original banner. V2 sends map tile coordinates to Google and may use mobile data.", "Nhấn giữ để trở về chỉ dẫn gốc. V2 gửi tọa độ ô bản đồ cho Google và có thể dùng dữ liệu di động.");
        p("Junction diagram (V1)", "Sơ đồ ngã rẽ (V1, ngoại tuyến)");
        p("Map snapshot (V2, online tiles)", "Bản đồ ngã rẽ (V2, trực tuyến)");
    }

    /** Whether the app's language is Vietnamese. */
    public static boolean on() {
        return "vi".equals(Locale.getDefault().getLanguage());
    }

    /** [english] in Vietnamese when the app's language is Vietnamese and it is listed here; else [english]. */
    public static String t(String english) {
        if (english == null || !on()) return english;
        String vi = VI.get(english);
        return vi != null ? vi : english;
    }

    /** [t] of each. A new array, or [english] itself when the language is not Vietnamese. */
    public static String[] t(String[] english) {
        if (!on()) return english;
        String[] out = new String[english.length];
        for (int i = 0; i < out.length; i++) out[i] = t(english[i]);
        return out;
    }
}
