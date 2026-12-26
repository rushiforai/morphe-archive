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
    static final String PRIVACY_HOURS=P+"night";
    static boolean onHere(Context c,String name){return on(c,P+name);}
    static String hintOption(String key) {
        return switch (key) {
            case "ENABLE_ANIMATION_STORY_VIEWER" -> "story_motion";
            case "ENABLE_CHAT_PHOTO_SLIDER" -> "strip";
            case "ENABLE_PASTEBOARD_SUGGESTION" -> "paste_hint";
            default -> null;
        };
    }

    static boolean retainHint(boolean original, boolean optedIn, boolean paused) {
        return original && (!optedIn || paused);
    }

    public static boolean showNativeHint(String key, boolean original) {
        String option = hintOption(key);
        if (!original || option == null || !available(P + option)) return original;
        Context context = ctx();
        if (context == null) return original;
        boolean show = retainHint(original, ZaxorPrefs.bool(context, P + option, false),
            ZaxorPrefs.isMasterPaused(context));
        if (!show) Transparency.hit(option);
        return show;
    }

    static boolean hours(int h,int start,int end){
        if(h<0||h>=24||start<0||start>=24||end<0||end>=24||start==end)return false;
        return start<end?h>=start&&h<end:h>=start||h<end;
    }
    static boolean scheduled(Context c){
        if(!on(c,PRIVACY_HOURS))return false;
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
    static boolean misleadingDirection(String text) {
        if (text == null) return false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if ((c >= 0x202a && c <= 0x202e) || (c >= 0x2066 && c <= 0x2069) || c == 0x200b || c == 0xfeff) return true;
        }
        return false;
    }
    static boolean sensitive(String s){return s!=null&&(s.length()>8192||misleadingDirection(s)||PRIVATE.matcher(s).find());}
    private static final String OWNER = "app.zaxor.checked_copy";
    private static String lastToken;

    static boolean ownsClip(String token, String actual) {
        return token != null && !token.isEmpty() && token.equals(actual);
    }

    private static final class ClipboardApi28 {
        @android.annotation.TargetApi(28)
        static void clear(ClipboardManager manager) { manager.clearPrimaryClip(); }
    }

    static boolean clearMatching(ClipboardManager manager, String expected, String latest) {
        if (manager == null || Build.VERSION.SDK_INT < 28 || !ownsClip(expected, latest)) return false;
        try {
            ClipDescription description = manager.getPrimaryClipDescription();
            PersistableBundle extras = description == null ? null : description.getExtras();
            if (extras == null || !ownsClip(expected, extras.getString(OWNER))) return false;
            ClipboardApi28.clear(manager);
            return true;
        } catch (RuntimeException unavailable) { return false; }
    }

    static void clearOwnCopy(Activity a) {
        if (!onHere(a, "copy") || Build.VERSION.SDK_INT < 28 || a != ZaloEnv.resumedActivity(a)) return;
        if (clearMatching(a.getSystemService(ClipboardManager.class), lastToken, lastToken)) {
            lastToken = null;
            note(a, label(a, "Checked copy cleared", "Đã xóa đoạn sao chép có kiểm tra"));
        } else note(a, label(a, "Clipboard left unchanged", "Giữ nguyên bộ nhớ tạm"));
    }

    private static void expire(String token) {
        if (!ownsClip(token, lastToken)) return;
        Activity a = ZaloEnv.resumedActivity(null);
        if (a == null || !a.hasWindowFocus() || !onHere(a, "copy")) return;
        if (clearMatching(a.getSystemService(ClipboardManager.class), token, lastToken)) lastToken = null;
    }

    static ClipData checkedClip(String part, String token) {
        ClipData clip = ClipData.newPlainText("Text", part);
        PersistableBundle extras = new PersistableBundle();
        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
        extras.putString(OWNER, token);
        clip.getDescription().setExtras(extras);
        return clip;
    }

    static void copy(Activity a, EditText e, int left, int right) {
        if (left < 0 || left >= right || right > e.length() || !onHere(a, "copy")) return;
        String original = e.getText().toString(), part = original.substring(left, right), ac = account();
        if (!ConversationTools.valid(ac)) return;
        Transparency.hit("copy");
        String warning = misleadingDirection(part) ? label(a,
            "Invisible or directional characters may change how this text appears. Copy anyway?",
            "Ký tự ẩn hoặc đổi chiều có thể làm chữ hiển thị sai. Vẫn sao chép?")
            : sensitive(part) ? label(a, "Possible private data. Other apps may read it.",
                "Có thể chứa dữ liệu nhạy cảm. Ứng dụng khác có thể đọc được.")
            : label(a, "Copy to the system clipboard?", "Ghi vào bộ nhớ tạm của hệ thống?");
        CheckBox expiry = new CheckBox(a);
        expiry.setText(label(a, "Clear after 60 seconds if Zalo is in focus and this copy is unchanged",
            "Xóa sau 60 giây nếu đang dùng Zalo và chưa chép nội dung khác"));
        expiry.setChecked(false);
        AlertDialog.Builder prompt = new AlertDialog.Builder(a)
            .setTitle(label(a, "Copy selected text?", "Sao chép đoạn đã chọn?"))
            .setMessage(warning).setNegativeButton(android.R.string.cancel, null);
        if (Build.VERSION.SDK_INT >= 28) prompt.setView(expiry);
        prompt.setPositiveButton(android.R.string.copy, (d, i) -> {
            if (a != ZaloEnv.resumedActivity(a) || !onHere(a, "copy") || !e.isShown() || !e.isAttachedToWindow()
                    || !ac.equals(account()) || !original.contentEquals(e.getText())) return;
            try {
                String token = UUID.randomUUID().toString();
                a.getSystemService(ClipboardManager.class).setPrimaryClip(checkedClip(part, token));
                lastToken = token;
                // Retain only the random ownership marker, never the editor, account or copied text.
                if (expiry.isChecked()) main.postDelayed(() -> expire(token), 60_000L);
            } catch (RuntimeException ex) { note(a, label(a, "Copy unavailable", "Không thể sao chép")); }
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

    static String birthdayOption(String key) {
        return switch (key) {
            case "contacttab@birthdayhub@enable_banner_tab_chat" -> "birthday_banner";
            case "contacttab@birthdayhub@enable_icon_bd_tab_chat" -> "birthday_badge";
            default -> null;
        };
    }

    public static int birthdayDecoration(String key, int original) {
        if (original != 1) return original;
        String option = birthdayOption(key);
        if (option == null || !onHere(ctx(), option)) return original;
        Transparency.hit(option);
        return 0;
    }

    static String cameraOption(String key) {
        return switch (key) {
            case "ENABLE_GALLERY_PICKER_WHEN_OPENING_CAMERA_CHAT" -> "camera_gallery";
            case "ENABLE_ANIM_JUMP_CAMERA_ICON" -> "camera_motion";
            default -> null;
        };
    }

    static boolean cameraResult(String option, boolean original, boolean enabled) {
        if (!enabled) return original;
        if ("camera_gallery".equals(option)) return true;
        if ("camera_motion".equals(option)) return false;
        return original;
    }

    public static boolean cameraPreference(String key, boolean original) {
        String option = cameraOption(key);
        if (option == null || cameraResult(option, original, true) == original) return original;
        boolean result = cameraResult(option, original, onHere(ctx(), option));
        if (result != original) Transparency.hit(option);
        return result;
    }

    static String previewOption(String key) {
        return switch (key) {
            case "ENABLE_SHOW_PREVIEW_PICTURE_NOTI" -> "hide_picture";
            case "ENABLE_SHOW_PREVIEW_VIDEO_NOTI" -> "hide_video";
            case "ENABLE_SHOW_PREVIEW_STICKER_NOTI" -> "hide_sticker";
            default -> null;
        };
    }

    // Only 1 requests a preview. Leave unknown host modes and disabled previews untouched.
    static int previewResult(int original, boolean hide) {
        return original == 1 && hide ? 0 : original;
    }

    public static int notificationPreview(String key, int original) {
        String option = previewOption(key);
        if (option == null || original != 1) return original;
        int result = previewResult(original, onHere(ctx(), option));
        if (result != original) Transparency.hit(option);
        return result;
    }

    static String photoOption(String key, String owner) {
        if (owner == null || owner.isEmpty() || owner.length() > 19 || owner.charAt(0) == '0') return null;
        for (int i = 0; i < owner.length(); i++) {
            char c = owner.charAt(i);
            if (c < '0' || c > '9') return null;
        }
        if (("ENABLE_PHOTO_EDIT_DOODLE_BLUR_" + owner).equals(key)) return "blur_brush";
        if (("ENABLE_PRELOAD_PHOTO_DETAILS_VIEWFULL_" + owner).equals(key)) return "no_adjacent";
        return null;
    }

    static boolean photoResult(String option, boolean original, boolean enabled) {
        if (!enabled) return original;
        if ("blur_brush".equals(option)) return true;
        if ("no_adjacent".equals(option)) return false;
        return original;
    }

    public static boolean photoEditorOrFeed(String key, boolean original) {
        if (!installed("hidden-zalo-features")) return original;
        String owner = account();
        String option = photoOption(key, owner);
        if (option == null || !onHere(ctx(), option) || !owner.equals(account())) return original;
        boolean result = photoResult(option, original, true);
        if (result != original) Transparency.hit(option);
        return result;
    }
}
