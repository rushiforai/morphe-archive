package app.belanje.qr;
import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import java.io.*;
import java.lang.reflect.Method;
import java.util.UUID;
import java.util.Properties;
import org.json.JSONObject;

/** Storage/attachment bridge. All settings UI is rendered inside React Native. */
public final class ReminderQr {
    private static final int PICK_QR=61327, MAX_BYTES=12*1024*1024;
    private static Object pendingPromise;
    private static Properties features(Context c) {
        Properties values=new Properties();
        try(InputStream in=c.getAssets().open("nity-mods.properties")){values.load(in);}catch(IOException ignored){}
        return values;
    }
    private static boolean enabled(Properties features,String key){return Boolean.parseBoolean(features.getProperty(key,"false"));}

    private static SharedPreferences prefs(Context c){return c.getSharedPreferences("belanje_reminder_qr_patch",0);}
    private static File qrFile(Context c){
        return new File(c.getNoBackupFilesDir(),prefs(c).getString("qr_filename","belanje-reminder-qr.png"));
    }
    private static Object get(Object map,String key)throws Exception{
        Class<?> type=Class.forName("com.facebook.react.bridge.ReadableMap");
        if(!Boolean.TRUE.equals(type.getMethod("hasKey",String.class).invoke(map,key)))return null;
        return type.getMethod("getString",String.class).invoke(map,key);
    }
    private static void resolve(Object promise,Context c){
        if(promise==null)return;
        try{
            JSONObject state=new JSONObject();
            Properties selected=features(c);
            JSONObject flags=new JSONObject();
            for(String key:new String[]{"qrStorage","reminder","bill","personal","business","limits"})flags.put(key,enabled(selected,key));
            state.put("features",flags);
            File qr=qrFile(c);
            state.put("uri",enabled(selected,"qrStorage")&&qr.isFile()?Uri.fromFile(qr).toString():JSONObject.NULL);
            for(String key:new String[]{"includeReminder","reminderControls","billControls","premiumFlags"})
                state.put(key,prefs(c).getBoolean(key,true)&&
                    ("premiumFlags".equals(key)?(enabled(selected,"personal")||enabled(selected,"business")||enabled(selected,"limits")):
                     "billControls".equals(key)?enabled(selected,"bill"):enabled(selected,"reminder")));
            Object map=Class.forName("com.facebook.react.bridge.Arguments").getMethod("createMap").invoke(null);
            Method put=Class.forName("com.facebook.react.bridge.WritableMap").getMethod("putString",String.class,String.class);
            put.invoke(map,"action","sharedAction");put.invoke(map,"nityState",state.toString());
            Class.forName("com.facebook.react.bridge.Promise").getMethod("resolve",Object.class).invoke(promise,map);
        }catch(Exception e){reject(promise,"Could not read Nity Mods settings.");}
    }
    private static void reject(Object p,String message){
        if(p==null)return;
        try{Class.forName("com.facebook.react.bridge.Promise").getMethod("reject",String.class,String.class)
            .invoke(p,"E_NITY_MODS",message);}catch(Exception ignored){}
    }
    public static boolean intercept(Object module,Object content,Object promise){
        boolean tagged=false;
        try{
            if(content==null)return false;
            String title=(String)get(content,"title");
            if(!"NITY_MODS_V2".equals(title)&&!"DuitNow QR".equals(title))return false;
            tagged=true;
            Object context=module.getClass().getMethod("getReactApplicationContext").invoke(module);
            Activity a=(Activity)context.getClass().getMethod("getCurrentActivity").invoke(context);
            if(a==null||a.isFinishing()){reject(promise,"Open Belanje to continue.");return true;}
            String message=(String)get(content,"message");
            if("DuitNow QR".equals(title)){
                if(!enabled(features(a),"reminder"))return false;
                final String text=message==null?"":message;
                a.runOnUiThread(()->{try{share(a,text,prefs(a).getBoolean("includeReminder",true)&&qrFile(a).isFile());resolve(promise,a);}
                    catch(Exception e){reject(promise,"Could not share the payment reminder.");}});
                return true;
            }
            JSONObject request=new JSONObject(message);
            String op=request.optString("op");
            if("state".equals(op)){resolve(promise,a);return true;}
            if("settings".equals(op)){
                JSONObject values=request.optJSONObject("values");
                SharedPreferences.Editor edit=prefs(a).edit();
                for(String key:new String[]{"includeReminder","reminderControls","billControls","premiumFlags"})
                    if(values!=null&&values.has(key))edit.putBoolean(key,values.getBoolean(key));
                edit.apply();resolve(promise,a);return true;
            }
            if(("upload".equals(op)||"remove".equals(op))&&!enabled(features(a),"qrStorage")){reject(promise,"Select the DuitNow QR storage patch in Morphe first.");return true;}
            if("remove".equals(op)){
                if(qrFile(a).exists()&&!qrFile(a).delete()){reject(promise,"Could not remove saved QR.");return true;}
                File[] shared=new File(a.getCacheDir(),"belanje-reminder-qr").listFiles();
                if(shared!=null)for(File f:shared){
                    Uri uri=new Uri.Builder().scheme("content").authority(a.getPackageName()+".SharingFileProvider")
                        .appendPath("cached_expo_files").appendPath("belanje-reminder-qr").appendPath(f.getName()).build();
                    a.revokeUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);f.delete();
                }
                resolve(promise,a);return true;
            }
            if("upload".equals(op)){
                synchronized(ReminderQr.class){if(pendingPromise!=null){reject(promise,"An image picker is already open.");return true;}pendingPromise=promise;}
                prefs(a).edit().putBoolean("pending_qr_upload",true).commit();
                a.runOnUiThread(()->{try{
                    a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*")
                        .addCategory(Intent.CATEGORY_OPENABLE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),PICK_QR);
                }catch(Exception e){pendingPromise=null;prefs(a).edit().remove("pending_qr_upload").apply();reject(promise,"No image picker is available.");}});
                return true;
            }
            reject(promise,"Unknown Nity Mods action.");return true;
        }catch(Exception e){if(tagged){reject(promise,"Could not complete the Nity Mods action.");return true;}return false;}
    }
    public static boolean onActivityResult(Activity a,int request,int result,Intent data){
        if(request!=PICK_QR||!prefs(a).getBoolean("pending_qr_upload",false))return false;
        final Object promise=pendingPromise;pendingPromise=null;
        prefs(a).edit().remove("pending_qr_upload").apply();
        if(result!=Activity.RESULT_OK||data==null||data.getData()==null){resolve(promise,a);return true;}
        Uri uri=data.getData();
        new Thread(()->{try{importImage(a,uri);prefs(a).edit().putBoolean("includeReminder",true).apply();
            a.runOnUiThread(()->resolve(promise,a));}catch(Exception e){a.runOnUiThread(()->reject(promise,e.getMessage()==null?"Could not read that image.":e.getMessage()));}},"NityQrImport").start();
        return true;
    }
    private static void importImage(Context c, Uri uri) throws Exception {
        byte[] bytes;
        try (InputStream in = c.getContentResolver().openInputStream(uri);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (in == null) throw new Exception("Could not open that image.");
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                if (out.size() + n > MAX_BYTES) throw new Exception("Choose an image smaller than 12 MB.");
                out.write(buffer, 0, n);
            }
            bytes = out.toByteArray();
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        if (options.outWidth <= 0 || options.outHeight <= 0
                || (long) options.outWidth * options.outHeight > 64000000L)
            throw new Exception("Choose a valid PNG or JPEG QR image.");
        options.inSampleSize = 1;
        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 2048)
            options.inSampleSize *= 2;
        options.inJustDecodeBounds = false;
        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        if (bitmap == null) throw new Exception("Could not decode that image.");
        File previous = qrFile(c);
        // Fresco caches local images by URI. Never overwrite the active URI.
        File target = new File(c.getNoBackupFilesDir(),"belanje-reminder-qr-"+UUID.randomUUID()+".png");
        File temp = new File(target.getPath() + ".tmp");
        boolean published = false;
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out))
                    throw new Exception("Could not save the QR image.");
                out.getFD().sync();
            }
            if (!temp.renameTo(target)) throw new Exception("Could not save the QR image.");
            if (!prefs(c).edit().putString("qr_filename",target.getName()).commit()) {
                prefs(c).edit().putString("qr_filename",previous.getName()).commit();
                throw new Exception("Could not save the QR image settings.");
            }
            published = true;
            previous.delete();
        } finally {
            bitmap.recycle();
            temp.delete();
            if (!published) target.delete();
        }
    }

    private static void share(Activity a, String message, boolean include) throws Exception {
        Intent send = new Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, message);
        if (include) {
            File source = qrFile(a);
            if (!source.isFile()) throw new Exception("Upload a QR image first.");
            File dir = new File(a.getCacheDir(), "belanje-reminder-qr");
            if (!dir.isDirectory() && !dir.mkdirs()) throw new Exception("Could not prepare QR attachment.");
            File[] old = dir.listFiles();
            if (old != null) for (File f : old)
                if (System.currentTimeMillis() - f.lastModified() > 86400000L) f.delete();
            File copy = new File(dir, UUID.randomUUID().toString() + ".png");
            try (FileInputStream in = new FileInputStream(source);
                 FileOutputStream out = new FileOutputStream(copy)) {
                byte[] buffer = new byte[8192];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            }
            // This existing, non-exported Expo provider grants access only to the shared URI.
            Uri uri = new Uri.Builder().scheme("content")
                    .authority(a.getPackageName() + ".SharingFileProvider")
                    .appendPath("cached_expo_files").appendPath("belanje-reminder-qr")
                    .appendPath(copy.getName()).build();
            send.setType("image/png").putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            send.setClipData(ClipData.newRawUri("DuitNow QR", uri));
        } else send.setType("text/plain");
        Intent chooser = Intent.createChooser(send, "Share payment reminder");
        if (include) chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        a.startActivity(chooser);
    }

}
