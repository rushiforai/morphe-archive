// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.extension.botslab;

import java.io.*;
import java.util.*;

/** IDs are internal patch keys, never filenames or addresses supplied by preferences. */
final class Choices {
    static final String[][] GROUPS = {
        {"Điều hướng", "Navigation"},
        {"Thanh công cụ", "Toolbar"},
        {"Menu bên", "Side menu"},
        {"Đề xuất dịch vụ", "Subscriptions and services"},
        {"Quảng cáo", "Advertising"},
        {"Quyền riêng tư", "Privacy"},
        {"Camera", "Camera"},
        {"Giao diện", "Appearance"}
    };
    static final List<Choices> ALL=new ArrayList<>();
    static final int UI=0, CONFIG=1, GATE=2, TAB=3;
    final String id, vi, en;
    final List<String> keys;
    final int group, kind;
    private Choices(int group, int kind, String id, String vi, String en, String... linked) {
        this.group=group; this.kind=kind; this.id=id; this.vi=vi; this.en=en;
        keys=new ArrayList<>();
        keys.add(id);
        Collections.addAll(keys,linked);
        ALL.add(this);
    }
    static {
        new Choices(0,UI,"STORE","Ẩn Cửa hàng","Hide Store");
        new Choices(0,UI,"SUPPORT","Ẩn Hỗ trợ","Hide Support");
        new Choices(0,UI,"ACTIVITY","Ẩn Hoạt động","Hide Activity");
        new Choices(0,UI,"SECURE_TAB","Ẩn thẻ Secure+","Hide Secure+ tab");
        new Choices(0,UI,"INTELLIGENCE","Ẩn Cloud Intelligence","Hide Cloud Intelligence");
        new Choices(0,CONFIG,"hasAilab","Ẩn AI Lab","Hide AI Lab");
        new Choices(1,UI,"INBOX","Ẩn Trung tâm tin nhắn","Hide Message Center");
        new Choices(1,CONFIG,"home_feedback_button","Ẩn Phản hồi","Hide Feedback");
        new Choices(1,CONFIG,"home_multi_screen_preview","Ẩn chế độ xem nhiều camera","Hide multi-camera preview");
        new Choices(1,CONFIG,"home_small_view","Ẩn chế độ xem thu gọn","Hide compact view");
        new Choices(1,CONFIG,"home_add_scene","Ẩn Thêm ngữ cảnh","Hide Add scene");
        new Choices(2,UI,"ORDERS","Ẩn Đơn hàng của tôi","Hide My orders","my_order");
        new Choices(2,UI,"TERMS","Ẩn Điều khoản & Thỏa thuận","Hide Terms & Agreements");
        new Choices(2,UI,"ABOUT","Ẩn Giới thiệu về Botslab","Hide About Botslab");
        new Choices(3,UI,"OFFERS","Ẩn ưu đãi đăng ký và nhắc gia hạn","Hide subscription offers and renewal prompts",
                "SHIELD","BANNERS","REMINDERS","HOMEBASE","CAMERA","DOORBELL","LIVE_OFFER","DEVICE_OFFERS");
        new Choices(3,CONFIG,"camera_device_abroad_insurance","Ẩn bảo hành mở rộng","Hide extended warranty");
        new Choices(3,CONFIG,"AI_STORE","Ẩn cửa hàng và dịch vụ AI","Hide AI store and services","common_aiskills_service");
        new Choices(4,UI,"HOME_ADS","Ẩn biểu ngữ và quảng cáo nổi","Hide banners and floating ads",
                "LIVE_BANNERS","FLOATING","RECORDER","PROFILE_BANNERS","ad_fold_banner");
        new Choices(4,CONFIG,"app_amazon_config","Tắt lời mời đánh giá","Disable review requests");
        new Choices(4,GATE,"INLINE","Ẩn quảng cáo trong nội dung và xen kẽ","Hide inline and interstitial ads","INTERSTITIAL");
        new Choices(5,UI,"MARKETING","Tắt nhận ưu đãi và quảng cáo","Opt out of offers and ads");
        new Choices(5,GATE,"REPORTS","Tắt báo cáo sử dụng Qihoo","Disable Qihoo usage reporting");
        new Choices(6,TAB,"TAB_LIVE","Ẩn thẻ Trực tiếp","Hide Live tab");
        new Choices(6,TAB,"TAB_CLOUD","Ẩn thẻ Lưu trữ đám mây","Hide Cloud storage tab");
        new Choices(6,TAB,"TAB_SD","Ẩn thẻ Ghi lên thẻ","Hide SD card recording tab");
    }

    boolean available(Set<String> installed) {
        return kind==TAB ? installed.contains("TABS_7") : !Collections.disjoint(keys,installed);
    }

    void toggle(Set<String> off,boolean on) {
        if (on) off.removeAll(keys); else off.addAll(keys);
    }

    // A fresh install keeps all pages visible. When upgrading, preserve the old
    // strip setting and respect explicit opt-outs within a newly grouped control.
    static Set<String> load(Set<String> installed,Set<String> saved,boolean individual,boolean aot) {
        Set<String> off=new HashSet<>();
        for (Choices c:ALL) if ((aot || c.kind==GATE) && c.available(installed)) {
            boolean disabled;
            if ((c.id.equals("TERMS") || c.id.equals("ABOUT")) && (saved==null || !saved.contains("SIDEBAR_SET"))) {
                disabled=true;
            } else if (c.kind==TAB && !individual) {
                disabled=saved==null || saved.contains("CAMERA_TABS");
            } else {
                disabled=saved!=null && !Collections.disjoint(c.keys,saved);
            }
            if (disabled) c.toggle(off,false);
        }
        return off;
    }

    static int tabs(Set<String> installed,Set<String> off) {
        if (!installed.contains("TABS_7")) return 0;
        return (off.contains("TAB_LIVE")?0:1) | (off.contains("TAB_CLOUD")?0:2) | (off.contains("TAB_SD")?0:4);
    }

    static List<String> restore(Set<String> installed, Set<String> disabled) {
        boolean nav=false, drawer=false, activeNav=false, activeDrawer=false;
        List<String> result=new ArrayList<>();
        for (Choices c:ALL) if (c.kind!=GATE && c.kind!=TAB) for (String key:c.keys) if (installed.contains(key)) {
            boolean off=disabled.contains(key);
            if (off) result.add(key);
            if (c.kind==UI && c.group==0) { nav=true; activeNav|=!off; }
            if (key.equals("ORDERS") || key.equals("TERMS") || key.equals("ABOUT") || key.equals("OFFERS")) {
                drawer=true; activeDrawer|=!off;
            }
        }
        // Restore optional branches before restoring their shared instruction block.
        if (drawer && !activeDrawer && installed.contains("ROW_LOOP")) result.add("ROW_LOOP");
        if (nav && !activeNav && installed.contains("SINGLE_TAB")) result.add("SINGLE_TAB");
        return result;
    }

    static void undo(RandomAccessFile image, String recipe) throws IOException {
        edit(image,recipe,2,1);
    }

    static void apply(RandomAccessFile image, String recipe) throws IOException {
        edit(image,recipe,1,2);
    }

    private static void edit(RandomAccessFile image,String recipe,int before,int after) throws IOException {
        for (String line:recipe.trim().split("\n")) {
            String[] f=line.split(" ");
            if (f.length!=3) throw new IOException("Malformed setting");
            long pc=Long.parseLong(f[0],16);
            if ((pc&3)!=0 || pc<0 || pc>image.length()-4) throw new IOException("Invalid setting");
            image.seek(pc);
            if (Integer.reverseBytes(image.readInt())!=(int)Long.parseLong(f[before],16))
                throw new IOException("Stale Botslab image");
            image.seek(pc);
            image.writeInt(Integer.reverseBytes((int)Long.parseLong(f[after],16)));
        }
    }
}
