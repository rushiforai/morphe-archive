/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.net.*;
import android.os.*;
import android.text.format.Formatter;
import android.view.*;
import android.widget.*;
import java.io.File;
import java.util.*;
import java.util.regex.Pattern;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import static app.zaxor.extension.zalo.settings.Wave901.*;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Local policies only. Native send and notification paths retain final control. */
public final class LocalPolicy {
    static final String P="lab901e_";
    static boolean onHere(Context c,String name){return on(c,P+name);}
    static boolean hours(int h,int start,int end){
        if(h<0||h>=24||start<0||start>=24||end<0||end>=24||start==end)return false;
        return start<end?h>=start&&h<end:h>=start||h<end;
    }
    static boolean scheduled(Context c){
        if(!onHere(c,"night"))return false;
        SharedPreferences p=ZaxorPrefs.of(c);
        return hours(Calendar.getInstance().get(Calendar.HOUR_OF_DAY),p.getInt(P+"from",22),p.getInt(P+"to",7));
    }
    public static int shield(Context c){
        try{if(scheduled(c)){Transparency.hit("night");return 2;}}catch(RuntimeException|LinkageError ignored){}
        return 0;
    }
    static String qualityFor(boolean wifi,boolean unmetered,boolean cellular){
        if(cellular)return "default";
        return wifi?(unmetered?"original":"default"):null;
    }
    public static String quality(Context c){
        try{if(!onHere(c,"network"))return null;
            ConnectivityManager cm=c.getSystemService(ConnectivityManager.class);
            NetworkCapabilities caps=cm.getNetworkCapabilities(cm.getActiveNetwork());
            if(caps==null||!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)||caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN))return null;
            String value=qualityFor(caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI),caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED),caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR));
            if(value!=null)Transparency.hit("network");return value;
        }catch(RuntimeException|LinkageError ignored){return null;}
    }
    static boolean profile(Context c,String id,int bit){
        if(!onHere(c,"profile"))return false;
        String ac=account();if(!Studio.accessible(c,ac,id))return false;
        String k=Studio.key("policy",ac,id);if(k==null)return false;
        boolean active=(ZaxorPrefs.of(c).getInt(k,0)&bit)!=0;
        if(active)Transparency.hit("profile");return active;
    }
    static void configure(Activity a,String ac,String id){
        String k=Studio.key("policy",ac,id);if(k==null||!Studio.accessible(a,ac,id))return;
        int mask=ZaxorPrefs.of(a).getInt(k,0);boolean[] values={(mask&1)!=0,(mask&2)!=0};
        new AlertDialog.Builder(a).setTitle(label(a,"Extra confirmations","Xác nhận bổ sung"))
            .setMultiChoiceItems(new String[]{label(a,"Text recipient","Người nhận tin chữ"),label(a,"Media and files","Ảnh và tệp")},values,(d,i,b)->values[i]=b)
            .setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.ok,(d,i)->{
                if(Studio.accessible(a,ac,id)&&onHere(a,"profile"))ZaxorPrefs.of(a).edit().putInt(k,(values[0]?1:0)|(values[1]?2:0)).apply();
            }).show();
    }
    public static boolean recipient(boolean previous,String id){
        if(previous)return true;
        try{Context c=ctx();if(!ConversationTools.valid(id))return false;
            if(onHere(c,"recipient")){Transparency.hit("recipient");return true;}return profile(c,id,1);
        }catch(RuntimeException|LinkageError ignored){return previous;}
    }
    public static boolean guardFile(boolean previous,String id){
        try{return previous||(ConversationTools.valid(id)&&onHere(ctx(),"bytes"));}catch(RuntimeException|LinkageError ignored){return previous;}
    }
    // Only direct local paths. Never resolve content providers or unknown object graphs on the UI thread.
    static long size(Object payload){
        if(payload instanceof Collection<?> items){
            if(items.isEmpty()||items.size()>16)return -1;
            long total=0;for(Object item:items){if(item instanceof Collection<?>)return -1;long n=size(item);if(n<0||n>Long.MAX_VALUE-total)return -1;total+=n;}return total;
        }
        File file=payload instanceof File f?f:payload instanceof String s&&s.startsWith("/")?new File(s):null;
        if(file==null||!file.isAbsolute()||!file.isFile()||!file.canRead())return -1;
        return file.length();
    }
    public static String fileInfo(String original,Object payload){
        try{Context c=ctx();if(!onHere(c,"bytes"))return original;
            long n=size(payload);Transparency.hit("bytes");return original+"\n"+(n<0?label(c,"File size unavailable","Chưa xác định được dung lượng"):label(c,"File size · ","Dung lượng · ")+Formatter.formatFileSize(c,n));
        }catch(RuntimeException|LinkageError ignored){return original;}
    }
    static final Pattern PRIVATE=Pattern.compile("(?iu)(?:\\b(?:otp|password|passcode|mật khẩu|mã xác (?:minh|thực)|token|bearer)\\b|(?<!\\d)\\d{4,8}(?!\\d)|(?:\\d[ -]?){12,19}|[\\w.+-]+@[\\w.-]+\\.[a-z]{2,})");
    static boolean sensitive(String s){return s!=null&&(s.length()>8192||PRIVATE.matcher(s).find());}
    static void copy(Activity a,EditText e,int left,int right){
        if(left>=right||!onHere(a,"copy"))return;
        String original=e.getText().toString(),part=original.substring(left,right),ac=account();
        boolean risk=sensitive(part);Transparency.hit("copy");
        new AlertDialog.Builder(a).setTitle(label(a,"Copy selected text?","Sao chép đoạn đã chọn?"))
            .setMessage(risk?label(a,"Possible private data. Other apps may read it.","Có thể chứa dữ liệu nhạy cảm. Ứng dụng khác có thể đọc được."):label(a,"Copy to the system clipboard?","Ghi vào bộ nhớ tạm của hệ thống?"))
            .setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.copy,(d,i)->{
                if(a.isFinishing()||a.isDestroyed()||a!=ZaloEnv.topActivity(a)||!onHere(a,"copy")||!e.isShown()||!e.isAttachedToWindow()||!Objects.equals(ac,account())||!original.contentEquals(e.getText()))return;
                try{ClipData clip=ClipData.newPlainText("Text",part);PersistableBundle extras=new PersistableBundle();extras.putBoolean("android.content.extra.IS_SENSITIVE",true);clip.getDescription().setExtras(extras);
                    a.getSystemService(ClipboardManager.class).setPrimaryClip(clip);
                }catch(RuntimeException ex){note(a,label(a,"Copy unavailable","Không thể sao chép"));}
            }).show();
    }
    static int contrast(int base,boolean dark,int amount){
        if(amount<1||amount>3)return base;
        int weight=amount*20,target=dark?0:255;
        return Color.rgb((Color.red(base)*(100-weight)+target*weight)/100,(Color.green(base)*(100-weight)+target*weight)/100,(Color.blue(base)*(100-weight)+target*weight)/100);
    }
    static void enlarge(View view){
        float density=view.getResources().getDisplayMetrics().density;
        if(view instanceof TextView t){float scale=t.getResources().getDisplayMetrics().scaledDensity;
            if(t.getTextSize()<20*scale)t.setTextSize(20);t.setSingleLine(false);t.setMaxLines(12);t.setEllipsize(null);
        }
        if(view.isClickable())view.setMinimumHeight(Math.max(view.getMinimumHeight(),(int)(56*density)));
        if(view instanceof ViewGroup g)for(int i=0;i<g.getChildCount();i++)enlarge(g.getChildAt(i));
    }
}
