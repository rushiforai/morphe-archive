package cv.nguoiquanli.nqlpatches.extension.tuya;

public final class TuyaDeviceLabelsTest {
    static void expect(String input, String output) {
        if (!java.util.Objects.equals(output, DeviceLabels.translate(input)))
            throw new AssertionError(input);
    }
    public static void main(String[] args) {
        expect("Device Settings", "Cài đặt thiết bị");
        expect("General Settings", "Cài đặt chung");
        expect("Split Quick Controls", "Tách điều khiển nhanh");
        expect("Accessory Management", "Quản lý phụ kiện");
        expect("Device Network", "Mạng thiết bị");
        expect("Device Review", "Đánh giá thiết bị");
        expect("Display remote control", "Hiển thị điều khiển từ xa");
        expect("On", "Bật");
        expect("OFF", "Tắt");
        expect("All On", "Bật tất cả");
        expect("All Off", "Tắt tất cả");
        expect("Timer", "Hẹn giờ");
        expect("Setting", "Cài đặt");
        expect("Kiểm tra nâng cấp firmware", "Cập nhật phần mềm");
        expect("Kiểm tra ngâng cấp firmware", "Cập nhật phần mềm");
        expect(" Kiểm tra\u00a0nâng cấp\nfirmware ", "Cập nhật phần mềm");
        expect("Đây là phiên bản mới nhất", "Đã cập nhật");
        expect("Polex1ty", null);
        expect("Đèn phòng bếp", null);
        expect("Device Network 1", null);
        System.out.println("Tuya device labels OK");
    }
}
