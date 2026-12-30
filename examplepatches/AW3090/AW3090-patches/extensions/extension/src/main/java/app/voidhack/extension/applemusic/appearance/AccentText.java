package app.voidhack.extension.applemusic.appearance;

import android.content.Context;
import java.util.Locale;

/** Accent color page strings in the app's language; other languages fall back to English. */
public final class AccentText {
    private AccentText() {}

    public static String get(Context context, String key) {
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
        return row(key)[i];
    }

    private static String[] row(String key) {
        switch (key) {
            case "title": return new String[] {
                "Màu nhấn Material You",
                "Material You Accent",
                "Material You アクセントカラー",
                "Material You 강조 색상",
                "Material You 强调色",
                "Material You 強調色"};
            case "system_summary": return new String[] {
                "Material You (hệ thống)",
                "Material You (system)",
                "Material You（システム）",
                "Material You (시스템)",
                "Material You（系统）",
                "Material You（系統）"};
            case "current": return new String[] {
                "Màu hiện tại",
                "Current color",
                "現在の色",
                "현재 색상",
                "当前颜色",
                "目前顏色"};
            case "follow_system": return new String[] {
                "Theo hệ thống (Material You)",
                "Follow system (Material You)",
                "システムに合わせる（Material You）",
                "시스템 설정 따름 (Material You)",
                "跟随系统（Material You）",
                "跟隨系統（Material You）"};
            case "unset": return new String[] {
                "Mặc định (chưa chọn)",
                "Default (not selected)",
                "デフォルト（未選択）",
                "기본값 (선택 안 함)",
                "默认（未选择）",
                "預設（未選擇）"};
            case "custom": return new String[] {
                "Chọn màu tùy chỉnh",
                "Custom color",
                "カスタムカラー",
                "사용자 지정 색상",
                "自定义颜色",
                "自訂顏色"};
            case "hint": return new String[] {
                "#RRGGBB, ví dụ #12AB67",
                "#RRGGBB, e.g. #12AB67",
                "#RRGGBB（例：#12AB67）",
                "#RRGGBB, 예: #12AB67",
                "#RRGGBB，例如 #12AB67",
                "#RRGGBB，例如 #12AB67"};
            case "save": return new String[] {
                "Lưu",
                "Save",
                "保存",
                "저장",
                "保存",
                "儲存"};
            case "invalid": return new String[] {
                "Mã màu không hợp lệ, cần dạng #RRGGBB",
                "Invalid color code, use #RRGGBB",
                "無効なカラーコードです。#RRGGBB の形式で入力してください",
                "잘못된 색상 코드입니다. #RRGGBB 형식으로 입력하세요",
                "颜色代码无效，请使用 #RRGGBB 格式",
                "色碼無效，請使用 #RRGGBB 格式"};
            case "saved": return new String[] {
                "Đã lưu. Khởi động lại Apple Music để áp dụng toàn bộ.",
                "Saved. Restart Apple Music to apply it everywhere.",
                "保存しました。すべてに反映するには Apple Music を再起動してください。",
                "저장했습니다. 전체에 적용하려면 Apple Music을 다시 시작하세요.",
                "已保存。重新启动 Apple Music 以完全生效。",
                "已儲存。重新啟動 Apple Music 以完全套用。"};
            case "use_system": return new String[] {
                "Dùng màu hệ thống",
                "Use system color",
                "システムの色を使う",
                "시스템 색상 사용",
                "使用系统颜色",
                "使用系統顏色"};
            case "reset": return new String[] {
                "Đã về màu hệ thống. Khởi động lại Apple Music để áp dụng.",
                "System color restored. Restart Apple Music to apply.",
                "システムの色に戻しました。反映するには Apple Music を再起動してください。",
                "시스템 색상으로 되돌렸습니다. 적용하려면 Apple Music을 다시 시작하세요.",
                "已恢复系统颜色。重新启动 Apple Music 以生效。",
                "已恢復系統顏色。重新啟動 Apple Music 以套用。"};
            case "footer": return new String[] {
                "Một số màn hình cần mở lại Apple Music để đổi màu, vì giao diện đã được vẽ sẵn lúc mở app.",
                "Some screens change color only after you reopen Apple Music, because they are drawn when the app starts.",
                "一部の画面はアプリの起動時に描画されるため、Apple Music を開き直すと色が変わります。",
                "일부 화면은 앱을 시작할 때 그려지므로 Apple Music을 다시 열어야 색상이 바뀝니다.",
                "部分界面在应用启动时已绘制完成，需重新打开 Apple Music 才会变色。",
                "部分畫面在 App 啟動時已繪製完成，需重新開啟 Apple Music 才會變色。"};
            default: throw new IllegalArgumentException(key);
        }
    }
}
