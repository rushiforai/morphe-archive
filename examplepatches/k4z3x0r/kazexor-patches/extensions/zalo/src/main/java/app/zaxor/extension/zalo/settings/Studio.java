/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import app.zaxor.extension.zalo.chat.*;
import app.zaxor.extension.zalo.messages.OfficialAccounts;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import static app.zaxor.extension.zalo.settings.Wave901.*;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Local controls for the pinned Lab capability. No settings are forced on install. */
public final class Studio implements ConversationMenuRegistry.Contributor {
    static final String PREFIX="lab901d_";
    static final String TINT_KEY = PREFIX + "tint";
    static final String CONTRAST_KEY = LocalPolicy.P + "contrast";
    static final String[][] OPTIONS={
        {"dial","50 speed dial slots","50 số quay nhanh"},
        {"gif","Stop GIF picker playback","Tắt tự phát GIF trong bảng chọn"},
        {"oa","Hide OA unread counts","Ẩn số tin OA chưa đọc"},
        {"stranger","Hide stranger unread counts","Ẩn số tin người lạ chưa đọc"},
        {"skip","Show the friend request Skip button","Hiện nút bỏ qua lời mời kết bạn"},
        {"grid","Four-column media grid","Kho ảnh bốn cột"},
        {"scripts","Chinese, Japanese and Korean OCR","OCR thêm chữ Trung, Nhật và Hàn"},
        {"font","Rich text sizes from 11 to 28","Cỡ chữ định dạng từ 11 đến 28"},
        {"birthday","New birthday hub layout","Giao diện sinh nhật mới"},
        {"cache","Limit sticker cache to 10%","Giới hạn bộ nhớ đệm sticker ở 10%"},
        {"undo","Delay text sends by 7 seconds","Chờ 7 giây trước khi gửi chữ"},
        {"ocr","Search recent chat images offline","Tìm chữ trong ảnh gần đây trên máy"},
        {"photos","Export recent photos by chat","Xuất ảnh gần đây theo hội thoại"},
        {"dupes","Find duplicate photos and videos","Tìm ảnh và video trùng lặp"},
        {"pdf","Export recent messages to PDF","Xuất tin nhắn gần đây ra PDF"},
        {"translate","Translate drafts and messages","Dịch bản nháp và tin nhắn"},
        {"chatphoto","Camera and pasted photos by chat","Ảnh chụp và ảnh dán theo hội thoại"},
        {"tint","Per-chat bubble colors","Màu bong bóng theo hội thoại"},
        {"adaptive","Reduce preloading on battery saver or thermal stress","Giảm tải trước khi tiết kiệm pin hoặc máy nóng"},
        {"eco","Reduce autoplay and feed preloading","Tiết kiệm pin và dữ liệu khi xem bảng tin"},
        {"calendar","Message calendar and daily counts","Lịch và thống kê tin theo ngày"},
        {"size","Measure recent chat attachments","Thống kê tệp gần đây theo hội thoại"},
        {"quiet","Timed chat notification mute","Hẹn giờ tắt thông báo từng nhóm"},
        {"shelf","Five drafts per chat and reply templates","Năm bản nháp mỗi chat và mẫu trả lời"},
        {"toolbar","Custom composer shortcuts","Thanh công cụ soạn tin tùy chỉnh"},
        {"guard","Confirm photo and file sends in every chat","Xác nhận gửi ảnh và tệp trong mọi hội thoại"},
        {"backup","Daily private X0R settings snapshot","Sao lưu cài đặt X0R hằng ngày trên máy"}
    };
    static final String[] SHORTCUTS={"translate","timestamp","bullet","upper","lower","count"};
    static final String[] EN={"Translate draft","Insert date and time","Bullet","Uppercase","Lowercase","Character count"};
    static final String[] VI={"Dịch bản nháp","Chèn ngày giờ","Gạch đầu dòng","Viết hoa","Viết thường","Đếm ký tự"};
    static final Studio MENU=new Studio();
    static final int ITEM=0x5a4c4432;
    static final String[] ACTIONS={"calendar","size","photos","dupes","ocr","pdf","tint","quiet","translate","profile","chatphoto"};
    static boolean enabled(Context c,String id){return id.equals("profile")?LocalPolicy.onHere(c,id):on(c,PREFIX+id);}
    static String title(Context c,String id){if(id.equals("profile"))return Transparency.name(c,LocalPolicy.P+id);for(String[] o:OPTIONS)if(o[0].equals(id))return label(c,o[1],o[2]);return id;}
    static void button(LinearLayout box,Context c,boolean dark,String name,Runnable action){
        View v=ZaloUi.row(c,name,ZaloUi.zdsIcon(c,"settings",dark),true,dark,null);box.addView(v);v.setOnClickListener(x->action.run());
    }
    public static void rows(LinearLayout box,Context c,SharedPreferences prefs,boolean dark,String lang){
        Transparency.rows(box,c,prefs,dark,lang);
        ZaloUi.addGroup(box,c,tr(lang,"Contacts and media","Danh bạ và đa phương tiện"),dark);
        for(int i=0;i<OPTIONS.length;i++){
            String[] o=OPTIONS[i];if(i==10)ZaloUi.addGroup(box,c,tr(lang,"Conversation tools","Công cụ hội thoại"),dark);
            String en=i<10?"Reopen the screen or restart Zalo after a change.":"Long press a conversation and choose Chat tools.";
            String vi=i<10?"Mở lại màn hình hoặc khởi động lại Zalo sau khi đổi.":"Nhấn giữ hội thoại rồi chọn Công cụ chat.";
            switch(o[0]){
                case "undo": en="Cancel from the countdown. Keep this chat open.";vi="Có thể hủy trong lúc đếm ngược. Giữ nguyên màn hình chat.";break;
                case "translate":en="Confirm before sending selected text to Google Translate.";vi="Xác nhận trước khi gửi nội dung cần dịch tới Google Dịch.";break;
                case "shelf": en="Open composer shortcuts. Use {name}, {date} and {time}.";vi="Mở công cụ soạn tin. Dùng {name}, {date} và {time}.";break;
                case "toolbar":en="Choose actions below, then reopen the chat.";vi="Chọn thao tác bên dưới rồi mở lại chat.";break;
                case "guard":en="Uses the existing attachment confirmation dialog.";vi="Dùng hộp thoại xác nhận tệp đính kèm có sẵn.";break;
                case "backup":en="At startup, keep three snapshots in app storage. Uninstalling removes them.";vi="Khi mở ứng dụng, giữ ba bản trong dữ liệu riêng. Gỡ ứng dụng sẽ mất chúng.";break;
                case "adaptive": en="Check system conditions when Zalo requests preload or autoplay.";vi="Kiểm tra trạng thái máy khi Zalo yêu cầu tải trước hoặc tự phát.";break;
                case "eco":en="Stop feed video, GIF and sticker autoplay and reduce preloading.";vi="Tắt tự phát video, GIF, sticker và hạn chế tải trước bảng tin.";break;
            }
            if (standaloneConversationStyle() && "tint".equals(o[0])) continue;
            if (!LocalNotificationRules.isApplied() || !"quiet".equals(o[0])) row(box,c,prefs,dark,lang,PREFIX+o[0],o[1],o[2],en,vi);
        }
        if(available("lab901d_toolbar")) button(box,c,dark,tr(lang,"Choose composer shortcuts","Chọn nút soạn tin"),()->{
            Activity a=ZaloEnv.topActivity(c);if(a==null)return;
            boolean[] chosen=new boolean[SHORTCUTS.length];String[] names=new String[chosen.length];
            for(int i=0;i<chosen.length;i++){chosen[i]=prefs.getBoolean(PREFIX+"button_"+i,true);names[i]=tr(lang,EN[i],VI[i]);}
            new AlertDialog.Builder(a).setTitle(tr(lang,"Composer shortcuts","Nút soạn tin")).setMultiChoiceItems(names,chosen,(d,j,b)->chosen[j]=b)
                .setPositiveButton(android.R.string.ok,(d,w)->{SharedPreferences.Editor ed=prefs.edit();for(int j=0;j<chosen.length;j++)ed.putBoolean(PREFIX+"button_"+j,chosen[j]);ed.apply();})
                .setNegativeButton(android.R.string.cancel,null).show();
        });
        if(available("lab901d_backup")) button(box,c,dark,tr(lang,"Manage private snapshots","Quản lý bản sao lưu trên máy"),()->ArchiveTools.snapshots(ZaloEnv.topActivity(c)));
    }
    static void conversationStyleRows(LinearLayout box, Context c, SharedPreferences prefs, boolean dark, String lang) {
        if (!standaloneConversationStyle()) return;
        ZaloUi.addGroup(box, c, tr(lang, "Conversation appearance", "Giao diện hội thoại"), dark);
        row(box, c, prefs, dark, lang, TINT_KEY, "Per-chat bubble colors", "Màu bong bóng theo hội thoại",
            "Long press a conversation and choose Chat tools.", "Nhấn giữ hội thoại rồi chọn Công cụ chat.");
        Transparency.bubbleContrastRows(box, c, prefs, dark, lang);
    }
    static String control(String k){if(k==null)return null;return switch(k){
        case "contacttab@max_speed_dial" -> "dial";
        case "features@chat.auto_play_gif.panel" -> "gif";
        case "features@unread_count@enable_for_oa" -> "oa";
        case "features@unread_count@enable_for_stranger" -> "stranger";
        case "contacttab@skip_button_friendrequest" -> "skip";
        case "mediastore@defaultMediaLayout" -> "grid";
        case "chat@message@rtf_configs@rtf_font_size_min","chat@message@rtf_configs@rtf_font_size_max" -> "font";
        case "contacttab@birthdayhub@enable_new_ui" -> "birthday";
        case "android@aquery@sticker_cache@max_size_percent" -> "cache";
        default -> null;};}
    static int setting(String key,int original,boolean active){
        String id=control(key);if(id==null||!active)return original;
        return switch(id){case "dial" -> Math.max(50,original);case "skip","birthday" -> 1;case "grid" -> 2;
            case "font" -> key.endsWith("_min")?11:28;case "cache" -> Math.min(10,original);default -> 0;};
    }
    public static int config(String key,int original){
        try{String id=control(key);if(id==null)return original;Context c=ctx();boolean active=enabled(c,id);if(active)Transparency.hit(id);return setting(key,original,active||("gif".equals(id)&&eco()));}
        catch(RuntimeException|LinkageError ex){return original;}
    }
    public static String scripts(String key){try{if(!"ai_vision@ocr_extra_scripts".equals(key)||!enabled(ctx(),"scripts"))return null;Transparency.hit("scripts");return "latin,chinese,japanese,korean";}catch(RuntimeException ex){return null;}}
    private static volatile long sampledAt = -1;
    private static volatile boolean conserve;
    static boolean reduceLoad(boolean saver, int thermal) {
        return saver || thermal >= app.zaxor.aurora.AuroraPerformanceGovernor.THERMAL_MODERATE;
    }
    public static boolean eco() {
        try {
            Context context = ctx();
            if (enabled(context, "eco")) { Transparency.hit("eco"); return true; }
            if (!enabled(context, "adaptive")) return false;
            long now = SystemClock.elapsedRealtime();
            if (sampledAt < 0 || now - sampledAt >= 15000) {
                app.zaxor.aurora.AuroraPerformanceGovernor.adapt(context, null);
                conserve = reduceLoad(app.zaxor.aurora.AuroraPerformanceGovernor.isLastPowerSaveMode(),
                    app.zaxor.aurora.AuroraPerformanceGovernor.getLastThermalStatus());
                sampledAt = now;
            }
            if (conserve) Transparency.hit("adaptive");
            return conserve;
        } catch (RuntimeException | LinkageError ignored) { return false; }
    }
    public static boolean guard(Context c,String id){try{if(c==null||!ConversationTools.valid(id))return false;if(enabled(c,"guard")){Transparency.hit("guard");return true;}return LocalPolicy.profile(c,id,2);}catch(RuntimeException|LinkageError ignored){return false;}}
    static String key(String kind,String ac,String id){String t=ConversationTools.token(ac,id);return t==null?null:PREFIX+kind+"_"+t;}
    static boolean quiet(long until,long now){return until>now&&until-now<=7L*86400000;}
    public static boolean muted(Object profile,Object message){
        try{Context c=ctx();if(LocalNotificationRules.isApplied()||message==null||!enabled(c,"quiet"))return false;
            Method m=OfficialAccounts.class.getDeclaredMethod("messageThreadUid",Object.class);m.setAccessible(true);
            String k=key("until",account(),(String)m.invoke(null,message));boolean active=k!=null&&quiet(ZaxorPrefs.of(c).getLong(k,0),System.currentTimeMillis());if(active)Transparency.hit("quiet");return active;
        }catch(Exception|LinkageError ignored){return false;}
    }
    static boolean accessible(Context c,String ac,String id){return c!=null&&ConversationTools.valid(ac)&&ConversationTools.valid(id)&&ac.equals(account())&&!BiometricLock.isChatLocked(c,id)&&!ZaxorPrefs.isMasterPaused(c);}
    public static void register(){ConversationMenuRegistry.register(MENU);}
    public void appendItems(List<Object> list,Object menu,Context c,String id,Object model){
        try{for(String action:ACTIONS)if(enabled(c,action)&&accessible(c,account(),id)){
            list.add(ConversationMenuRegistry.createItem(menu,ITEM,c.getDrawable(android.R.drawable.ic_menu_manage),label(c,"Chat tools","Công cụ chat")));break;}}
        catch(Exception|LinkageError ignored){}
    }
    public boolean handleClick(int item,Object menu,Context c,String id,Object model){
        if(item!=ITEM)return false;Activity a=ZaloEnv.topActivity(c);String ac=account();if(a==null||!accessible(a,ac,id))return true;
        CalendarJump jump = enabled(a, "calendar") ? CalendarJump.capture(a, menu, ac, id) : null;
        ArrayList<String> actions=new ArrayList<>(),names=new ArrayList<>();
        for(String action:ACTIONS)if(enabled(c,action)){actions.add(action);names.add(title(a,action));}
        new AlertDialog.Builder(a).setTitle(label(a,"Chat tools","Công cụ chat")).setItems(names.toArray(new String[0]),(d,i)->{
            String action=actions.get(i);if(!accessible(a,ac,id)||!enabled(a,action))return;
            if (action.equals("chatphoto")) { ChatPhotoPolicy.choose(a, ac, id); return; }
            Transparency.hit(action);
            if (action.equals("profile")) LocalPolicy.configure(a, ac, id);
            else if (action.equals("quiet") || action.equals("tint")) choose(a, ac, id, action);
            else if (action.equals("calendar")) ArchiveTools.open(a, ac, id, action, jump);
            else ArchiveTools.open(a, ac, id, action);
        }).show();return true;
    }
    static void choose(Activity a,String ac,String id,String action){
        boolean tint=action.equals("tint");String[] names=tint?new String[]{label(a,"Default","Mặc định"),label(a,"Blue","Xanh lam"),label(a,"Mint","Xanh ngọc"),label(a,"Lilac","Tím nhạt"),label(a,"Peach","Cam đào")}:
            new String[]{label(a,"Unmute","Bật lại thông báo"),"15 min","1 h","8 h","24 h","7 d"};
        new AlertDialog.Builder(a).setTitle(title(a,action)).setItems(names,(d,i)->{
            if(!accessible(a,ac,id)||!enabled(a,action))return;
            SharedPreferences.Editor ed=ZaxorPrefs.of(a).edit();
            if(tint)ed.putInt(key("tint",ac,id),i);else ed.putLong(key("until",ac,id),i==0?0:System.currentTimeMillis()+60000L*new int[]{0,15,60,480,1440,10080}[i]);
            ed.apply();note(a,label(a,"Saved. Reopen the chat.","Đã lưu. Mở lại hội thoại."));
        }).show();
    }
    private static final class ChatBinding {
        final WeakReference<Object> owner;
        final String account;
        ChatBinding(Object owner, String account) {
            this.owner = new WeakReference<>(owner);
            this.account = account;
        }
    }
    private static final WeakHashMap<View, ChatBinding> chats = new WeakHashMap<>();
    static Object chatOwner(View child) {
        return chatOwner(child, account());
    }
    static Object chatOwner(View child, String activeAccount) {
        if (!knownAccount(activeAccount)) return null;
        for (View v = child; v != null; v = v.getParent() instanceof View parent ? parent : null) {
            ChatBinding binding = chats.get(v);
            // A stale nested chat must not fall back to an outer window's owner.
            if (binding != null) return binding.account.equals(activeAccount) ? binding.owner.get() : null;
        }
        return null;
    }
    private static boolean knownAccount(String account) {
        return ConversationTools.valid(account) && !"default".equals(account);
    }
    public static void chat(Object chat, View root) {
        bindChat(chat, root, account());
    }
    static void bindChat(Object chat, View root, String account) {
        if (root == null) return;
        // Record a boundary even for unidentified sessions, so a recycled nested chat
        // cannot inherit identity from the enclosing activity.
        chats.put(root, new ChatBinding(chat, knownAccount(account) ? account : ""));
    }
    static final int[] LIGHT={0,0xffc9e6ff,0xffc8f3e1,0xffe5d7ff,0xffffdec6},DARK={0,0xff21445f,0xff164a3b,0xff463260,0xff603b29};
    static int shade(int n,boolean dark){return n<1||n>=LIGHT.length?0:(dark?DARK:LIGHT)[n];}
    /** Supply a color to the shared renderer without drawing or mutating pooled drawables. */
    public static int bubbleColor(View row, int original, int sideColor, boolean dark) {
        try {
            if (chats.isEmpty() || !row.isAttachedToWindow()) return sideColor;
            Context context = row.getContext();
            boolean tint = enabled(context, "tint");
            boolean contrast = LocalPolicy.onHere(context, "contrast");
            if (!tint && !contrast) return sideColor;
            String ac = account();
            Object owner = chatOwner(row, ac);
            if (owner == null) return sideColor;
            String id = MessageReminders.extractConvIdFromChatView(owner);
            if (!accessible(context, ac, id)) return sideColor;
            int result = bubbleColorFromPrefs(context, tint ? key("tint", ac, id) : null,
                contrast, original, sideColor, dark);
            if (!ac.equals(account()) || owner != chatOwner(row, ac)
                    || !id.equals(MessageReminders.extractConvIdFromChatView(owner))) return sideColor;
            if (contrast) Transparency.hit("contrast");
            return result;
        } catch (RuntimeException | LinkageError unavailable) {
            return sideColor;
        }
    }

    static int bubbleColorFromPrefs(Context context, String tintKey, boolean contrast,
            int original, int sideColor, boolean dark) {
        // Each option has its own fallback. A restored value of the wrong type
        // should not disable the other option or the independently set global color.
        int local = tintKey != null ? shade(ZaxorPrefs.integer(context, tintKey, 0), dark) : 0;
        int strength = contrast ? ZaxorPrefs.integer(context, LocalPolicy.P + "strength", 2) : 0;
        return composeBubbleColor(original, sideColor, local, dark, strength);
    }

    static int composeBubbleColor(int original, int sideColor, int local, boolean dark, int strength) {
        if ((original >>> 24) == 0) return 0;
        int selected = local != 0 ? local : sideColor;
        if (strength < 1 || strength > 3) return selected;
        return LocalPolicy.contrast(selected == 0 ? original : selected, dark, strength);
    }
}
