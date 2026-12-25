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
    public static void rows(LinearLayout box,Context c,SharedPreferences p,boolean dark,String lang){
        row(box,c,p,dark,lang,AV,"Save displayed profile pictures","Lưu ảnh đại diện đang hiển thị",
            "Tap the download button on the profile photo and confirm.","Nhấn nút tải trên ảnh đại diện và xác nhận. Chỉ lưu ảnh đang hiển thị.");
        row(box,c,p,dark,lang,COVER,"Save displayed profile covers","Lưu ảnh bìa đang hiển thị",
            "Save the displayed cover to Pictures/Zalo. No background downloads.","Nhấn nút tải trên ảnh bìa để lưu vào Pictures/Zalo. Không tải ngầm.");
        row(box,c,p,dark,lang,WATCH,"Mirror incoming call alerts","Báo cuộc gọi đến trên đồng hồ",
            "Adds a generic phone alert for watch mirroring. Requires notifications. Disabled while Call Shield is on.","Thêm thông báo không có tên người gọi. Cần bật thông báo trên đồng hồ. Tạm dừng khi bật lá chắn cuộc gọi.");
        row(box,c,p,dark,lang,AUDIO,"Prefer speaker over watch for video","Ưu tiên loa ngoài khi gọi video với đồng hồ",
            "Only when the active audio device is a recognized watch. Other headsets take priority.","Chỉ khi âm thanh đang qua đồng hồ đã nhận diện và có quyền Bluetooth. Ưu tiên tai nghe khác.");
        row(box,c,p,dark,lang,OA,"Strict local OA block list","Chặn OA theo danh sách trên máy",
            "Hide explicitly blocked IDs from the inbox and suppress alerts even before OA detection. No server changes.","Ẩn và tắt thông báo của OA trong danh sách chặn ngay cả khi chưa nhận diện được OA. Không đổi đăng ký trên máy chủ.");
    }
    static boolean allowedWindow(int flags){return (flags&WindowManager.LayoutParams.FLAG_SECURE)==0;}
    static boolean exportable(View v,Activity a,String key){
        return a!=null&&!a.isFinishing()&&!a.isDestroyed()&&a.getWindow()!=null&&allowedWindow(a.getWindow().getAttributes().flags)
            &&v.isAttachedToWindow()&&v.isShown()&&v.getWindowToken()==a.getWindow().getDecorView().getWindowToken()
            &&v.getWidth()>0&&v.getHeight()>0&&on(a,key);
    }
    public static void avatar(ViewGroup host){attach(host,true);}
    public static void cover(ViewGroup host){attach(host,false);}
    static void attach(ViewGroup host,boolean avatar){
        try{
            String key=avatar?AV:COVER;
            if(!on(host.getContext(),key))return;
            host.post(()->{try{
                Context c=host.getContext();if(!on(c,key)||!host.isAttachedToWindow()||!(host instanceof RelativeLayout))return;
                if(avatar){int id=c.getResources().getIdentifier("profile_avatar","id",c.getPackageName());if(id==0||host.getId()!=id)return;}
                View image=target(host,avatar);if(image==null)return;
                float density=c.getResources().getDisplayMetrics().density;
                int size=Math.round((avatar?32:40)*density);
                ImageButton save=new ImageButton(c);save.setImageResource(android.R.drawable.stat_sys_download_done);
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
                            if(!exportable(source,a,key))return;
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
        if(avatar)return (View)host.getClass().getMethod("getAvatarView").invoke(host);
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
    public static void callState(int state){if(state==5||state==6)cancelAlert();if(state==6)release();}
    public static void cancelAlert(){try{Context c=ctx();if(c!=null)c.getSystemService(NotificationManager.class).cancel(CHANNEL,CALL_ID);}catch(RuntimeException ignored){}}
    private static volatile boolean changed;
    public static void end(){cancelAlert();release();}
    static void release() { if (Build.VERSION.SDK_INT >= 31) Audio31.release(); }
    public static void preferSpeaker(String reason, int attempt) {
        if (Build.VERSION.SDK_INT >= 31) Audio31.preferSpeaker(reason, attempt);
    }
    private static final class Audio31 {
    static void release(){try{if(!changed)return;changed=false;AudioManager m=ctx().getSystemService(AudioManager.class);AudioDeviceInfo current=m.getCommunicationDevice();if(current!=null&&current.getType()==AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)m.clearCommunicationDevice();}catch(RuntimeException ignored){}}
    public static void preferSpeaker(String reason,int attempt){
        try{Context c=ctx();if(attempt!=1||changed||!on(c,AUDIO)||c.checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED)return;
            java.lang.reflect.Method video=app.zaxor.extension.zalo.call.VideoCallAudioFix.class.getDeclaredMethod("isInVideoCall");video.setAccessible(true);
            if(!Boolean.TRUE.equals(video.invoke(null)))return;
            AudioManager m=c.getSystemService(AudioManager.class);if(m.getMode()!=AudioManager.MODE_IN_COMMUNICATION)return;
            AudioDeviceInfo active=m.getCommunicationDevice(),speaker=null;if(active==null||!BluetoothAdapter.checkBluetoothAddress(active.getAddress()))return;
            BluetoothAdapter adapter=c.getSystemService(BluetoothManager.class).getAdapter();if(adapter==null)return;
            BluetoothClass type=adapter.getRemoteDevice(active.getAddress()).getBluetoothClass();if(type==null)return;
            boolean other=false;for(AudioDeviceInfo route:m.getAvailableCommunicationDevices()){
                if(route.getType()==AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)speaker=route;
                else if(route.getType()!=AudioDeviceInfo.TYPE_BUILTIN_EARPIECE&&route.getId()!=active.getId())other=true;
            }
            if(speaker!=null&&watchOnly(active.getType(),type.getDeviceClass(),other)) {
                changed=m.setCommunicationDevice(speaker);
                SessionResults.record(SessionResults.Operation.AUDIO, changed ? SessionResults.Result.ACCEPTED : SessionResults.Result.FAILED);
            }
        }catch(Exception | LinkageError ignored){}
    }
    }
    static boolean watchOnly(int activeType,int deviceClass,boolean otherRoute){
        return !otherRoute&&(activeType==AudioDeviceInfo.TYPE_BLUETOOTH_SCO||activeType==AudioDeviceInfo.TYPE_BLE_HEADSET)
            &&deviceClass==BluetoothClass.Device.WEARABLE_WRIST_WATCH;
    }
    static boolean blocked(Context c,String id){return ConversationTools.valid(id)&&!id.startsWith("group_")&&!id.equals(account())&&OfficialAccounts.isUidBlocked(c,id);}
    public static boolean blockAlert(Object profile,Object msg){
        try{Context c=ctx();if(!on(c,OA)||msg==null)return false;
            java.lang.reflect.Method m=OfficialAccounts.class.getDeclaredMethod("messageThreadUid",Object.class);m.setAccessible(true);
            return blocked(c,(String)m.invoke(null,msg));
        }catch(Exception | LinkageError ignored){return false;}
    }
    public static List<?> restrict(List<?> rows){
        try{Context c=ctx();if(rows==null||rows.isEmpty()||!on(c,OA))return rows;
            ArrayList<Object> result=new ArrayList<>();for(Object item:rows)if(!blocked(c,ConversationTools.rowId(item)))result.add(item);
            return result.size()==rows.size()?rows:result;
        }catch(RuntimeException | LinkageError ignored){return rows;}
    }
}
