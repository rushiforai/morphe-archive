/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.*;
import android.content.*;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.view.View;
import android.widget.*;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.messages.NotificationPrivacyShield;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import static app.zaxor.extension.zalo.settings.Wave901.*;

/** Local conversation features. Notification grouping can also be installed separately. */
public final class ConversationTools implements ConversationMenuRegistry.Contributor {
    static final String GROUP="lab901_group_messages", MARK="lab901_mark_rows",
            ONLY="lab901_only_marked", TEXT="lab901_text_attachment";
    private static final int ITEM=0x5a4c4d31;
    private static final ConversationTools MENU=new ConversationTools();
    private static final WeakHashMap<View,ColorDrawable> marks=new WeakHashMap<>();
    private static final WeakHashMap<View,String> bindings=new WeakHashMap<>();
    private static final String DIR="zalo/temp/lab-text";

    public static void rows(LinearLayout box,Context c,SharedPreferences p,boolean dark,String lang){
        if (!standaloneNotificationTools()) notificationGroupRow(box,c,p,dark,lang);
        if (!standaloneHighlightTools()) highlightRows(box,c,p,dark,lang);
        row(box,c,p,dark,lang,TEXT,"Share long drafts as text files","Gửi tin dài dưới dạng tệp văn bản",
                "At 1,000 characters or with /txt, choose a recipient in Zalo. The draft stays in place.","Từ 1.000 ký tự hoặc gõ /txt nội dung. Chọn lại người nhận trong Zalo. Bản nháp được giữ nguyên.");
    }
    static boolean isHighlightKey(String key) { return MARK.equals(key) || ONLY.equals(key); }
    static void refreshHighlights() {
        app.zaxor.extension.zalo.messages.MessagesTab.refreshList(app.zaxor.extension.zalo.buglog.Patch.HIGHLIGHTED_CHAT_FILTER);
    }
    static void highlightRows(LinearLayout box,Context c,SharedPreferences p,boolean dark,String lang) {
        row(box,c,p,dark,lang,MARK,"Highlight conversations","Tô sáng hội thoại",
                "Long press a chat to mark it or remove the mark.","Nhấn giữ hội thoại để thêm hoặc bỏ đánh dấu.");
        if (available(MARK)) Studio.button(box, c, dark, tr(lang, "Choose highlight group", "Chọn nhóm tô sáng"), () -> chooseGroup(c));
        row(box,c,p,dark,lang,ONLY,"Show only highlighted conversations","Chỉ hiện hội thoại đã đánh dấu",
                "Requires highlighting. The full list stays visible until you mark a chat.","Cần bật Tô sáng hội thoại. Khi chưa có dấu nào, vẫn hiện cả danh sách.");
    }
    static void notificationGroupRow(LinearLayout box,Context c,SharedPreferences p,boolean dark,String lang){
        row(box,c,p,dark,lang,GROUP,"Group chat notifications","Nhóm thông báo theo hội thoại",
                "Separate ungrouped messages by conversation. Existing groups stay intact.","Tách thông báo tin nhắn chưa có nhóm. Giữ nguyên các nhóm có sẵn.");
    }
    static boolean valid(String id){return id!=null&&!id.trim().isEmpty()&&!"0".equals(id)&&id.length()<=256;}
    static String token(String account,String id){
        if(!valid(account)||!valid(id))return null;
        try{
            byte[] bytes=MessageDigest.getInstance("SHA-256").digest((account.length()+":"+account+id).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        }catch(Exception unavailable){return null;}
    }
    public static Notification group(Notification n,Object model){
        if(n==null||model==null||n.getGroup()!=null)return n;
        try{
            Context c=ctx(); if(!on(c,GROUP))return n;
            String ac=account();
            if(!valid(ac))return n;
            String id=NotificationPrivacyShield.visibleConversationId(c,n,model);
            if(!valid(id)||BiometricLock.isChatLockedForAccount(c,ac,id)||!ac.equals(account()))return n;
            Notification grouped=regroup(c,n,ac,id);
            return ac.equals(account())?grouped:n;
        }catch(Exception | LinkageError ignored){return n;}
    }
    static Notification regroup(Context c,Notification n,String account,String id){
        if(n.getGroup()!=null||(n.flags&Notification.FLAG_GROUP_SUMMARY)!=0||n.fullScreenIntent!=null
                ||(n.category!=null&&!Notification.CATEGORY_MESSAGE.equals(n.category))
                ||NotificationPrivacyShield.shouldExempt(n.flags,n.category,false,
                  n.extras==null?"":n.extras.getString("EXTRA_KEY_TYPE",""),n.getChannelId()))return n;
        String key=token(account,id);
        return key==null?n:Notification.Builder.recoverBuilder(c,n.clone()).setGroup("zl.chat."+key).build();
    }
    public static void register(){ConversationMenuRegistry.register(MENU);}
    static String store(String ac){return "lab_marks_"+token(ac,"index");}
    static String groupStore(String ac, int group) {
        return store(ac) + (group >= 1 && group <= 3 ? "_group_" + group : "");
    }
    private static int group(Context c, String ac) {
        int number = ZaxorPrefs.of(c).getInt(store(ac) + "_active", 0);
        return number >= 1 && number <= 3 ? number : 0;
    }
    private static String[] groupNames(Context c) {
        return new String[]{label(c,"Favorites","Yêu thích"), label(c,"Work","Công việc"),
            label(c,"Family","Gia đình"), label(c,"Personal","Cá nhân")};
    }
    private static void chooseGroup(Context c) {
        Activity a = ZaloEnv.topActivity(c);
        String ac = account();
        if (a == null || !valid(ac)) { note(c, label(c,"Sign in first","Cần đăng nhập trước")); return; }
        if (!on(c, MARK)) { note(c, label(c,"Enable highlights first","Bật tô sáng trước")); return; }
        new AlertDialog.Builder(a).setTitle(label(c,"Active highlight group","Nhóm tô sáng đang dùng"))
            .setSingleChoiceItems(groupNames(c), group(c, ac), (dialog, index) -> {
                dialog.dismiss();
                if (!on(c, MARK) || !ac.equals(account()) || a != ZaloEnv.topActivity(c)) return;
                ZaxorPrefs.of(c).edit().putInt(store(ac) + "_active", index).apply();
                refreshHighlights();
            }).setNegativeButton(android.R.string.cancel, null).show();
    }
    static Set<String> read(Context c,String ac){return ZaxorPrefs.of(c).getStringSet(groupStore(ac,group(c,ac)),Collections.emptySet());}
    static void change(Context c,String ac,String id){
        String key=token(ac,id);if(key==null)return;
        Set<String> copy=new HashSet<>(read(c,ac));
        if(!copy.remove(key))copy.add(key);
        ZaxorPrefs.of(c).edit().putStringSet(groupStore(ac, group(c,ac)),copy).apply();
    }
    static String label(Context c,String en,String vi){
        return tr(app.zaxor.aurora.AuroraI18n.resolveForAurora(c,ZaloEnv.isVietnamese(app.zaxor.extension.zalo.buglog.Patch.CORE,c)),en,vi);
    }
    public void appendItems(List<Object> list,Object menu,Context c,String id,Object model){
        try{
            if(!on(c,MARK)||!valid(id)||BiometricLock.isChatLocked(c,id))return;
            String ac=account();if(!valid(ac))return;
            boolean marked=read(c,ac).contains(token(ac,id));
            String name=marked?label(c,"Remove highlight","Bỏ tô sáng"):label(c,"Highlight chat","Tô sáng hội thoại");
            name += " · " + groupNames(c)[group(c, ac)];
            list.add(ConversationMenuRegistry.createItem(menu,ITEM,c.getDrawable(android.R.drawable.btn_star_big_on),name));
        }catch(Exception | LinkageError ignored){}
    }
    public boolean handleClick(int item,Object menu,Context c,String id,Object model){
        if(item!=ITEM)return false;
        try{
            String ac=account();if(!on(c,MARK)||!valid(id)||!valid(ac)||BiometricLock.isChatLocked(c,id))return true;
            change(c,ac,id);
            String key=token(ac,id);
            for(View view:new ArrayList<>(bindings.keySet()))if(view!=null&&key.equals(bindings.get(view)))paint(view,read(c,ac).contains(key));
            if (on(c,ONLY)) refreshHighlights();
        }catch(RuntimeException | LinkageError ignored){}
        return true;
    }
    static void paint(View v,boolean enabled){
        ColorDrawable old=marks.remove(v);if(old!=null)v.getOverlay().remove(old);
        if(!enabled)return;
        int[] colors = {0x39ffb100, 0x393889ff, 0x393ac589, 0x39b37aff};
        ColorDrawable tint=new ColorDrawable(colors[group(v.getContext(), account())]);
        tint.setBounds(0,0,v.getWidth(),v.getHeight());v.getOverlay().add(tint);marks.put(v,tint);
        if(v.getWidth()==0||v.isLayoutRequested())v.post(()->{if(marks.get(v)==tint)tint.setBounds(0,0,v.getWidth(),v.getHeight());});
    }
    static String rowId(Object model){
        String id=ConversationMenuRegistry.extractConvId(model);
        if(valid(id)||model==null)return id;
        try{
            Class<?> type=app.zaxor.extension.zalo.messages.InboxFilter.class;
            java.lang.reflect.Method unwrap=type.getDeclaredMethod("conversationOf",Object.class);
            java.lang.reflect.Method uid=type.getDeclaredMethod("conversationUid",Object.class);
            unwrap.setAccessible(true);uid.setAccessible(true);
            Object conversation=unwrap.invoke(null,model);
            return conversation==null?null:(String)uid.invoke(null,conversation);
        }catch(Exception ignored){return null;}
    }
    public static void bind(View v,Object model){
        if(v==null)return;
        try{
            bindings.remove(v);paint(v,false);Context c=v.getContext();if(!on(c,MARK))return;
            String ac=account(),id=rowId(model),key=token(ac,id);
            if(key==null||BiometricLock.isChatLocked(c,id))return;
            bindings.put(v,key);if(read(c,ac).contains(key))paint(v,true);
        }catch(RuntimeException | LinkageError ignored){}
    }
    public static List<?> filterRows(List<?> input){
        if(input==null||input.isEmpty())return input;
        try{
            Context c=ctx();if(!on(c,MARK)||!on(c,ONLY))return input;
            String ac=account();if(!valid(ac))return input;
            Set<String> keys = read(c,ac);
            List<?> result = standaloneHighlightTools()
                ? selectRows(input, ac, keys, model -> {
                    String id = app.zaxor.extension.zalo.messages.InboxFilter.boundConversationId(model);
                    return valid(id) && !BiometricLock.isChatLockedForAccount(c, ac, id) ? id : null;
                })
                : selected(input,ac,keys);
            return ac.equals(account()) ? result : input;
        }catch(RuntimeException | LinkageError ignored){return input;}
    }
    static List<?> selected(List<?> input,String ac,Set<String> keys){
        return selectRows(input, ac, keys, ConversationTools::rowId);
    }
    static <T> List<T> selectRows(List<T> input, String account, Set<String> keys,
            java.util.function.Function<T, String> identify) {
        if(keys.isEmpty())return input;
        ArrayList<T> output = new ArrayList<>();
        for (T row : input) {
            String id = identify.apply(row);
            if (!valid(id) || keys.contains(token(account,id))) output.add(row);
        }
        return output.size() == input.size() ? input : output;
    }
    static String payload(String raw){
        if(raw==null)return null;
        if(raw.startsWith("/txt "))return raw.substring(5);
        if(raw.startsWith("/hen ")||raw.codePointCount(0,raw.length())<1000)return null;
        return raw;
    }
    static File write(Context c,String value)throws IOException{
        File folder=new File(c.getCacheDir(),DIR);
        if(!folder.isDirectory()&&!folder.mkdirs())throw new IOException();
        File file=File.createTempFile("Zalo-",".txt",folder);
        try(FileOutputStream out=new FileOutputStream(file)){out.write(value.getBytes(StandardCharsets.UTF_8));}
        catch(IOException ex){file.delete();throw ex;}
        return file;
    }
    static Intent share(Context c,File f){
        Uri uri=new Uri.Builder().scheme("content").authority(c.getPackageName()+".provider").appendPath("qos_log").appendPath("lab-text").appendPath(f.getName()).build();
        Intent intent=new Intent(Intent.ACTION_SEND).setType("text/plain").setPackage(c.getPackageName())
                .putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setClipData(ClipData.newRawUri("TXT",uri));return intent;
    }
    public static void cleanup(Context c){
        if(c==null)return;
        io.execute(()->{File[] files=new File(c.getCacheDir(),DIR).listFiles();if(files==null)return;
            for(File f:files)if(f.getName().startsWith("Zalo-")&&f.getName().endsWith(".txt")&&System.currentTimeMillis()-f.lastModified()>3600000L)f.delete();});
    }
    static boolean current(Activity a,Object host,EditText e,String raw,String ac,String id){
        try{return !a.isFinishing()&&!a.isDestroyed()&&e.isAttachedToWindow()&&e.isShown()&&on(a,TEXT)&&a==ZaloEnv.resumedActivity(a)
                &&ac.equals(account())&&id.equals(conv(host))&&editor(host)==e&&raw.contentEquals(e.getText())&&!BiometricLock.isChatCurrentlyLocked(a,id);}
        catch(Exception ignored){return false;}
    }
    private static final ThreadLocal<Object> plainSend=new ThreadLocal<>();
    public static boolean draft(Object host){
        if(host!=null&&plainSend.get()==host)return false;
        boolean matched=false;
        try{
            Context c=ctx();if(!on(c,TEXT))return false;
            EditText e=editor(host);String raw=e.getText().toString(),text=payload(raw);if(text==null)return false;
            matched=true;Activity a=ZaloEnv.topActivity(c);String ac=account(),id=conv(host);
            if(a==null||!valid(ac)||!valid(id)||!active(e)||!current(a,host,e,raw,ac,id)||text.trim().isEmpty()||text.length()>1000000){
                note(c,label(c,"Check the draft and open chat","Kiểm tra bản nháp và hội thoại đang mở"));return true;}
            String failure=label(c,"Cannot share the file. Draft retained.","Không thể chia sẻ tệp. Đã giữ bản nháp.");
            AlertDialog.Builder dialog=new AlertDialog.Builder(a).setTitle(label(c,"Share as a text file?","Chia sẻ dưới dạng tệp TXT?"))
                    .setMessage(label(c,"Choose the recipient in Zalo. Your draft will remain here.","Chọn người nhận trong Zalo. Bản nháp vẫn được giữ ở đây."))
                    .setNegativeButton(android.R.string.cancel,null).setPositiveButton(label(c,"Choose recipient","Chọn người nhận"),(d,w)->io.execute(()->{
                        try{File f=write(c,text);main.post(()->{
                            if(!current(a,host,e,raw,ac,id)){io.execute(f::delete);return;}
                            try{a.startActivity(share(a,f));main.postDelayed(()->io.execute(f::delete),3600000L);}
                            catch(RuntimeException ex){io.execute(f::delete);note(c,failure);}
                        });}catch(IOException ex){note(c,failure);}
                    }));
            if(!raw.startsWith("/txt "))dialog.setNeutralButton(label(c,"Send as text","Gửi dạng chữ"),(d,w)->{
                if(!current(a,host,e,raw,ac,id))return;
                try{
                    plainSend.set(host);
                    call(host,app.zaxor.extension.zalo.chat.ConfirmSendGuard.bakedSendMethodName(),new Class<?>[0]);
                }catch(Exception ex){note(c,failure);}finally{plainSend.remove();}
            });
            dialog.show();return true;
        }catch(Exception | LinkageError ignored){return matched;}
    }
}
