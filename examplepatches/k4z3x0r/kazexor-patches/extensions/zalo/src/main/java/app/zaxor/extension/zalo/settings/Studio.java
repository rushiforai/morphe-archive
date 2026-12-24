/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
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
        {"dupes","Find duplicate photos and videos","Tìm ảnh và video trùng lặp"},
        {"pdf","Export recent messages to PDF","Xuất tin nhắn gần đây ra PDF"},
        {"translate","Translate drafts and messages","Dịch bản nháp và tin nhắn"},
        {"tint","Per-chat bubble colors","Màu bong bóng theo hội thoại"},
        {"eco","Reduce autoplay and feed preloading","Tiết kiệm pin và dữ liệu khi xem bảng tin"},
        {"size","Measure recent chat attachments","Thống kê tệp gần đây theo hội thoại"},
        {"quiet","Timed chat notification mute","Hẹn giờ tắt thông báo từng nhóm"},
        {"toolbar","Custom composer shortcuts","Thanh công cụ soạn tin tùy chỉnh"},
        {"guard","Confirm photo and file sends in every chat","Xác nhận gửi ảnh và tệp trong mọi hội thoại"},
        {"backup","Daily private X0R settings snapshot","Sao lưu cài đặt X0R hằng ngày trên máy"}
    };
    static final String[] SHORTCUTS={"translate","timestamp","bullet","upper","lower","count"};
    static final String[] EN={"Translate draft","Insert date and time","Bullet","Uppercase","Lowercase","Character count"};
    static final String[] VI={"Dịch bản nháp","Chèn ngày giờ","Gạch đầu dòng","Viết hoa","Viết thường","Đếm ký tự"};
    static final Studio MENU=new Studio();
    static final int ITEM=0x5a4c4432;
    static final String[] ACTIONS={"size","dupes","ocr","pdf","tint","quiet","translate","profile"};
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
                case "toolbar":en="Choose actions below, then reopen the chat.";vi="Chọn thao tác bên dưới rồi mở lại chat.";break;
                case "guard":en="Uses the existing attachment confirmation dialog.";vi="Dùng hộp thoại xác nhận tệp đính kèm có sẵn.";break;
                case "backup":en="At startup, keep three snapshots in app storage. Uninstalling removes them.";vi="Khi mở ứng dụng, giữ ba bản trong dữ liệu riêng. Gỡ ứng dụng sẽ mất chúng.";break;
                case "eco":en="Stop feed video, GIF and sticker autoplay and reduce preloading.";vi="Tắt tự phát video, GIF, sticker và hạn chế tải trước bảng tin.";break;
            }
            row(box,c,prefs,dark,lang,PREFIX+o[0],o[1],o[2],en,vi);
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
        try{String id=control(key);if(id==null)return original;Context c=ctx();boolean active=enabled(c,id);if(active)Transparency.hit(id);return setting(key,original,active||("gif".equals(id)&&enabled(c,"eco")));}
        catch(RuntimeException|LinkageError ex){return original;}
    }
    public static String scripts(String key){try{if(!"ai_vision@ocr_extra_scripts".equals(key)||!enabled(ctx(),"scripts"))return null;Transparency.hit("scripts");return "latin,chinese,japanese,korean";}catch(RuntimeException ex){return null;}}
    public static boolean eco(){try{boolean active=enabled(ctx(),"eco");if(active)Transparency.hit("eco");return active;}catch(RuntimeException ex){return false;}}
    public static boolean guard(Context c,String id){try{if(c==null||!ConversationTools.valid(id))return false;if(enabled(c,"guard")){Transparency.hit("guard");return true;}return LocalPolicy.profile(c,id,2);}catch(RuntimeException|LinkageError ignored){return false;}}
    static String key(String kind,String ac,String id){String t=ConversationTools.token(ac,id);return t==null?null:PREFIX+kind+"_"+t;}
    static boolean quiet(long until,long now){return until>now&&until-now<=7L*86400000;}
    public static boolean muted(Object profile,Object message){
        try{Context c=ctx();if(message==null||!enabled(c,"quiet"))return false;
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
        ArrayList<String> actions=new ArrayList<>(),names=new ArrayList<>();
        for(String action:ACTIONS)if(enabled(c,action)){actions.add(action);names.add(title(a,action));}
        new AlertDialog.Builder(a).setTitle(label(a,"Chat tools","Công cụ chat")).setItems(names.toArray(new String[0]),(d,i)->{
            String action=actions.get(i);if(!accessible(a,ac,id)||!enabled(a,action))return;
            Transparency.hit(action);if(action.equals("profile"))LocalPolicy.configure(a,ac,id);else if(action.equals("quiet")||action.equals("tint"))choose(a,ac,id,action);else ArchiveTools.open(a,ac,id,action);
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
    private static final WeakHashMap<View,WeakReference<Object>> chats=new WeakHashMap<>();
    public static void chat(Object chat,View root){if(chat!=null&&root!=null)chats.put(root,new WeakReference<>(chat));}
    static final int[] LIGHT={0,0xffc9e6ff,0xffc8f3e1,0xffe5d7ff,0xffffdec6},DARK={0,0xff21445f,0xff164a3b,0xff463260,0xff603b29};
    static int shade(int n,boolean dark){return n<1||n>=LIGHT.length?0:(dark?DARK:LIGHT)[n];}
    private static final class TintAccess {
        static final Method reader,resolve;
        static final Field fill,top;
        static {
            try {
                Class<?> type=app.zaxor.extension.zalo.appearance.ChatTextColor.class;
                reader=MessageReminders.class.getDeclaredMethod("extractConvIdFromChatView",Object.class);
                resolve=type.getDeclaredMethod("ensureFieldsResolved",View.class);
                fill=type.getDeclaredField("bubbleFillField");top=type.getDeclaredField("bubbleTopFillField");
                for(AccessibleObject o:new AccessibleObject[]{reader,resolve,fill,top})o.setAccessible(true);
            }catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
        }
    }
    public static boolean bubble(View v,Drawable drawable,Canvas canvas){
        try{if(v==null||drawable==null||canvas==null||chats.isEmpty()||(!enabled(v.getContext(),"tint")&&!LocalPolicy.onHere(v.getContext(),"contrast")))return false;
            View root=v;while(root!=null&&!chats.containsKey(root))root=root.getParent() instanceof View parent?parent:null;
            if(root==null)return false;Object host=chats.get(root).get();if(host==null)return false;
            Method reader=TintAccess.reader;
            String ac=account(),id=(String)reader.invoke(null,host);Context c=v.getContext();if(!accessible(c,ac,id))return false;
            String k=key("tint",ac,id);boolean dark=(c.getResources().getConfiguration().uiMode&48)==32;int color=enabled(c,"tint")?shade(ZaxorPrefs.of(c).getInt(k,0),dark):0;boolean contrast=LocalPolicy.onHere(c,"contrast");if(color==0&&!contrast)return false;
            TintAccess.resolve.invoke(null,v);
            Field fill=(Field)TintAccess.fill.get(null);if(fill==null||!fill.getDeclaringClass().isInstance(drawable))return false;
            int before=fill.getInt(drawable);if(Color.alpha(before)==0)return false;
            if(contrast){color=LocalPolicy.contrast(color==0?before:color,dark,ZaxorPrefs.of(c).getInt(LocalPolicy.P+"strength",2));Transparency.hit("contrast");}
            Field top=(Field)TintAccess.top.get(null);int old=top==null?0:top.getInt(drawable);
            try{fill.setInt(drawable,color);if(Color.alpha(old)!=0)top.setInt(drawable,color);drawable.draw(canvas);return true;}
            finally{fill.setInt(drawable,before);if(top!=null)top.setInt(drawable,old);}
        }catch(Exception|LinkageError ignored){return false;}
    }
}
