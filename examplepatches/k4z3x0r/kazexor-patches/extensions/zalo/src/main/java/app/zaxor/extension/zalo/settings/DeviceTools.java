/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.os.Build;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.media.*;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import app.zaxor.extension.zalo.messages.OfficialAccounts;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import java.io.*;
import java.util.*;
import static app.zaxor.extension.zalo.settings.Wave901.*;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

public final class DeviceTools {
    static final String AV="lab901_avatar", COVER="lab901_cover", WATCH="lab901_watch", AUDIO="lab901_watch_audio", OA="lab901_oa";
    static final String CHANNEL="lab901_call_mirror";
    static final int CALL_ID=0x5a4c4341;
    static void profileRows(LinearLayout box,Context c,SharedPreferences p,boolean dark,String lang){
        row(box,c,p,dark,lang,AV,"Save displayed profile pictures","Lưu ảnh đại diện đang hiển thị",
            "Tap the download button on the profile photo and confirm.","Nhấn nút tải trên ảnh đại diện và xác nhận. Chỉ lưu ảnh đang hiển thị.");
        row(box,c,p,dark,lang,COVER,"Save displayed profile covers","Lưu ảnh bìa đang hiển thị",
            "Save the displayed cover to Pictures/Zalo. No background downloads.","Nhấn nút tải trên ảnh bìa để lưu vào Pictures/Zalo. Không tải ngầm.");
    }
    public static void rows(LinearLayout box,Context c,SharedPreferences p,boolean dark,String lang){
        row(box,c,p,dark,lang,WATCH,"Mirror incoming call alerts","Báo cuộc gọi đến trên đồng hồ",
            "Adds a generic phone alert for watch mirroring. Requires notifications. Disabled while Call Shield is on.","Thêm thông báo không có tên người gọi. Cần bật thông báo trên đồng hồ. Tạm dừng khi bật lá chắn cuộc gọi.");
        if (!LocalNotificationRules.isApplied()) row(box,c,p,dark,lang,OA,"Strict local OA block list","Chặn OA theo danh sách trên máy",
            "Hide explicitly blocked IDs from the inbox and suppress alerts even before OA detection. No server changes.","Ẩn và tắt thông báo của OA trong danh sách chặn ngay cả khi chưa nhận diện được OA. Không đổi đăng ký trên máy chủ.");
    }
    static void watchAudioRow(LinearLayout box, Context c, SharedPreferences p, boolean dark, String lang) {
        row(box,c,p,dark,lang,AUDIO,"Prefer speaker over watch for video","Ưu tiên loa ngoài khi gọi video với đồng hồ",
            "Only when the active audio device is a recognized watch. Other headsets take priority.","Chỉ khi âm thanh đang qua đồng hồ đã nhận diện và có quyền Bluetooth. Ưu tiên tai nghe khác.");
    }
    static boolean allowedWindow(int flags){return (flags&WindowManager.LayoutParams.FLAG_SECURE)==0;}
    static boolean inAllowedWindow(View view, Activity activity) {
        if (view == null || activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        Window window = activity.getWindow();
        if (window == null || !allowedWindow(window.getAttributes().flags)
                || !view.isAttachedToWindow() || !view.isShown()) return false;
        android.os.IBinder token = view.getWindowToken();
        return token != null && token == window.getDecorView().getWindowToken();
    }
    static boolean exportable(View v,Activity a,String key){
        return inAllowedWindow(v, a) && v.getWidth()>0 && v.getHeight()>0 && on(a,key);
    }
    static boolean sameTarget(ViewGroup host, boolean avatar, View source) {
        if (source == null) return false;
        try {
            return target(host, avatar) == source;
        } catch (Exception | LinkageError ignored) {
            return false;
        }
    }
    public static void avatar(ViewGroup host){attach(host,true);}
    public static void cover(ViewGroup host){attach(host,false);}
    static void attach(ViewGroup host,boolean avatar){
        try{
            String key=avatar?AV:COVER;
            if(!on(host.getContext(),key))return;
            host.post(()->{try{
                Context c=host.getContext();if(!on(c,key)||!(host instanceof RelativeLayout))return;
                Activity initial = ZaloEnv.topActivity(c);
                if (!inAllowedWindow(host, initial)) return;
                if(avatar){int id=c.getResources().getIdentifier("profile_avatar","id",c.getPackageName());if(id==0||host.getId()!=id)return;}
                if(!inAllowedWindow(target(host,avatar),initial))return;
                String controlTag = "zaxor_visible_profile_export:" + key;
                if (host.findViewWithTag(controlTag) != null) return;
                float density=c.getResources().getDisplayMetrics().density;
                int size=Math.round((avatar?32:40)*density);
                ImageButton save=new ImageButton(c);save.setImageResource(android.R.drawable.stat_sys_download_done);
                save.setTag(controlTag);
                save.setColorFilter(Color.WHITE);save.setBackgroundColor(0x99000000);
                String title=avatar?label(c,"Save profile picture","Lưu ảnh đại diện"):label(c,"Save cover photo","Lưu ảnh bìa");
                save.setContentDescription(title);
                RelativeLayout.LayoutParams lp=new RelativeLayout.LayoutParams(size,size);
                lp.addRule(RelativeLayout.ALIGN_PARENT_END);lp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                lp.setMarginEnd(Math.round(6*density));lp.bottomMargin=Math.round((avatar?4:16)*density);
                save.setOnClickListener(v->{try{
                    Activity a=ZaloEnv.topActivity(c);View source=target(host,avatar);
                    if(source==null||!exportable(source,a,key)){note(c,label(c,"Image unavailable","Ảnh chưa sẵn sàng hoặc đã được bảo vệ"));return;}
                    Bitmap bitmap=render(source);if(bitmap==null){note(c,label(c,"Image unavailable","Chưa thể lưu ảnh này"));return;}
                    ImageView preview=new ImageView(a);preview.setAdjustViewBounds(true);preview.setMaxHeight((int)(240*density));preview.setImageBitmap(bitmap);
                    new AlertDialog.Builder(a).setTitle(title).setView(preview).setNegativeButton(android.R.string.cancel,null)
                        .setPositiveButton(label(c,"Save","Lưu"),(d,w)->{
                            if(!sameTarget(host,avatar,source)||!exportable(source,a,key))return;
                            Context app=c.getApplicationContext();io.execute(()->{
                                try{publish(app,bitmap,avatar);SessionResults.record(avatar ? SessionResults.Operation.AVATAR : SessionResults.Operation.COVER, SessionResults.Result.SAVED);note(app,label(app,"Saved in Pictures/Zalo","Đã lưu vào Pictures/Zalo"));}
                                catch(Exception ex){SessionResults.record(avatar ? SessionResults.Operation.AVATAR : SessionResults.Operation.COVER, SessionResults.Result.FAILED);note(app,label(app,"Could not save image","Không thể lưu ảnh"));}
                            });
                        }).show();
                }catch(Exception | OutOfMemoryError ex){note(c,label(c,"Image unavailable","Không thể đọc ảnh"));}});
                host.addView(save,lp);
            }catch(Exception | LinkageError ignored){}});
        }catch(RuntimeException ignored){}
    }
    static View target(ViewGroup host,boolean avatar)throws Exception{
        if(avatar){
            Object result=host.getClass().getMethod("getAvatarView").invoke(host);
            if(!(result instanceof View image))return null;
            for(ViewParent parent=image.getParent();parent instanceof View;parent=parent.getParent())
                if(parent==host)return image;
            return null;
        }
        for(int i=0;i<host.getChildCount();i++)if(host.getChildAt(i) instanceof ImageView)return host.getChildAt(i);
        return null;
    }
    static Bitmap render(View v){
        int w=v.getWidth(),h=v.getHeight();if(w<16||h<16||(long)w*h>8000000L)return null;
        if(v instanceof ImageView image&&image.getDrawable()==null)return null;
        Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));return b;
    }
    static Uri publish(Context c,Bitmap b,boolean avatar)throws IOException{
        ContentResolver r=c.getContentResolver();ContentValues values=new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME,(avatar?"Avatar-":"Cover-")+UUID.randomUUID()+".png");
        values.put(MediaStore.Images.Media.MIME_TYPE,"image/png");values.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/Zalo");
        values.put(MediaStore.Images.Media.IS_PENDING,1);Uri uri=r.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values);
        if(uri==null)throw new IOException();boolean done=false;
        try{
            try(OutputStream out=r.openOutputStream(uri)){if(out==null||!b.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException();}
            values.clear();values.put(MediaStore.Images.Media.IS_PENDING,0);if(r.update(uri,values,null,null)!=1)throw new IOException();
            done=true;return uri;
        }finally{if(!done)r.delete(uri,null,null);}
    }
    static Notification alert(Context c){
        return new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.sym_call_incoming)
            .setContentTitle("Zalo").setContentText(label(c,"Incoming call","Có cuộc gọi đến"))
            .setLocalOnly(false).setOnlyAlertOnce(true).setTimeoutAfter(45000L).setCategory(Notification.CATEGORY_CALL)
            .setVisibility(Notification.VISIBILITY_PRIVATE).build();
    }
    public static void incoming(){
        try{Context c=ctx();if(!on(c,WATCH)||ZaxorPrefs.bool(c,"call_shield_enabled",false))return;
            NotificationManager nm=c.getSystemService(NotificationManager.class);if(!SessionResults.canNotify(nm)) {
                SessionResults.record(SessionResults.Operation.ALERT, SessionResults.Result.BLOCKED);
                return;
            }
            NotificationChannel channel=new NotificationChannel(CHANNEL,label(c,"Watch alerts","Báo cuộc gọi trên đồng hồ"),NotificationManager.IMPORTANCE_DEFAULT);
            channel.setSound(null,null);channel.enableVibration(false);channel.setShowBadge(false);nm.createNotificationChannel(channel);
            nm.notify(CHANNEL,CALL_ID,alert(c));
            SessionResults.record(SessionResults.Operation.ALERT, SessionResults.Result.ACCEPTED);
        }catch(RuntimeException | LinkageError ignored){SessionResults.record(SessionResults.Operation.ALERT, SessionResults.Result.FAILED);}
    }
    public static void callState(int state){if(state==5||state==6)cancelAlert();}
    public static void cancelAlert(){try{Context c=ctx();if(c!=null)c.getSystemService(NotificationManager.class).cancel(CHANNEL,CALL_ID);}catch(RuntimeException ignored){}}
    public static void end(){cancelAlert();}
    public static String watchAudioBinding() { return ""; }
    public static boolean watchAudioApplied() {
        return Build.VERSION.SDK_INT >= 31 && "ready".equals(watchAudioBinding());
    }
    public static boolean preferSpeaker() {
        return watchAudioApplied() && Audio31.isWatchOnly();
    }
    private static final class Audio31 {
        static boolean isWatchOnly() {
            try {
                Context c = ctx();
                if (!on(c, AUDIO) || c.checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
                        != PackageManager.PERMISSION_GRANTED) return false;
                AudioManager manager = c.getSystemService(AudioManager.class);
                if (manager == null || manager.getMode() != AudioManager.MODE_IN_COMMUNICATION) return false;
                AudioDeviceInfo active = manager.getCommunicationDevice();
                if (active == null || !BluetoothAdapter.checkBluetoothAddress(active.getAddress())) return false;
                BluetoothManager bluetooth = c.getSystemService(BluetoothManager.class);
                BluetoothAdapter adapter = bluetooth == null ? null : bluetooth.getAdapter();
                if (adapter == null) return false;
                BluetoothClass type = adapter.getRemoteDevice(active.getAddress()).getBluetoothClass();
                if (type == null) return false;
                boolean speaker = false, other = false;
                for (AudioDeviceInfo route : manager.getAvailableCommunicationDevices()) {
                    if (route.getType() == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) speaker = true;
                    else if (route.getType() != AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
                            && route.getId() != active.getId()) other = true;
                }
                AudioDeviceInfo current = manager.getCommunicationDevice();
                return speaker && current != null && current.getId() == active.getId()
                    && watchOnly(active.getType(), type.getDeviceClass(), other);
            } catch (RuntimeException | LinkageError unavailable) {
                return false;
            }
        }
    }
    static boolean watchOnly(int activeType,int deviceClass,boolean otherRoute){
        return !otherRoute&&(activeType==AudioDeviceInfo.TYPE_BLUETOOTH_SCO||activeType==AudioDeviceInfo.TYPE_BLE_HEADSET)
            &&deviceClass==BluetoothClass.Device.WEARABLE_WRIST_WATCH;
    }
    static boolean blocked(Context c,String id){return ConversationTools.valid(id)&&!id.startsWith("group_")&&!id.equals(account())&&OfficialAccounts.isUidBlocked(c,id);}
    public static boolean blockAlert(Object profile,Object msg){
        try{Context c=ctx();if(LocalNotificationRules.isApplied()||!on(c,OA)||msg==null)return false;
            java.lang.reflect.Method m=OfficialAccounts.class.getDeclaredMethod("messageThreadUid",Object.class);m.setAccessible(true);
            return blocked(c,(String)m.invoke(null,msg));
        }catch(Exception | LinkageError ignored){return false;}
    }
    public static List<?> restrict(List<?> rows){
        try{Context c=ctx();if(LocalNotificationRules.isApplied()||rows==null||rows.isEmpty()||!on(c,OA))return rows;
            ArrayList<Object> result=new ArrayList<>();for(Object item:rows)if(!blocked(c,ConversationTools.rowId(item)))result.add(item);
            return result.size()==rows.size()?rows:result;
        }catch(RuntimeException | LinkageError ignored){return rows;}
    }
}
