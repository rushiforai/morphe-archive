package app.template.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.media.ExifInterface;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Runtime helper for Pixel Camera photo date/time stamping and settings injection.
 */
public final class PixelCamTimestampHelper {

    private static final String KEY_CATEGORY = "pref_category_timestamp";
    private static final String KEY_ENABLED = "pref_pixelcam_timestamp_enabled";
    private static final String KEY_FORMAT = "pref_pixelcam_timestamp_format";
    private static final String KEY_POSITION = "pref_pixelcam_timestamp_position";

    private static final String DEFAULT_FORMAT = "dd MMM yy";
    private static final String DEFAULT_POSITION = "br";

    private static final String[] FORMAT_PATTERNS = {
        "dd MMM yy",
        "dd/MM/yy",
        "dd MMM yy HH:mm",
        "dd/MM/yy HH:mm",
        "dd MMM yyyy",
        "yyyy-MM-dd"
    };

    private static volatile Context sAppContext;

    private PixelCamTimestampHelper() {
    }

    public static void init(Context context) {
        if (context != null) {
            Context app = context.getApplicationContext();
            sAppContext = (app != null) ? app : context;
        }
    }

    private static Context getAppContext() {
        Context ctx = sAppContext;
        if (ctx != null) {
            return ctx;
        }
        try {
            Class<?> atClass = Class.forName("android.app.ActivityThread");
            Method m = atClass.getMethod("currentApplication");
            Object app = m.invoke(null);
            if (app instanceof Context) {
                sAppContext = (Context) app;
                return sAppContext;
            }
        } catch (Throwable t) {
            android.util.Log.e("PixelCamTimestamp", "getAppContext failed", t);
        }
        return null;
    }

    private static SharedPreferences getPrefs(Context ctx) {
        return ctx.getSharedPreferences(ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    public static boolean isEnabled() {
        Context ctx = getAppContext();
        if (ctx == null) {
            return false;
        }
        try {
            return getPrefs(ctx).getBoolean(KEY_ENABLED, false);
        } catch (Throwable t) {
            android.util.Log.w("PixelCamTimestamp", "isEnabled failed", t);
            return false;
        }
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        Class<?> cur = cls;
        while (cur != null) {
            try {
                Method m = cur.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchMethodException(cls.getName() + "." + name);
    }

    public static void injectSettings(Object preferenceScreen, Context context) {
        if (preferenceScreen == null || context == null) {
            return;
        }
        init(context);
        try {
            Class<?> prefClass = Class.forName("androidx.preference.Preference");
            Class<?> groupClass = Class.forName("androidx.preference.PreferenceGroup");

            // Avoid duplicate injection if aq() is invoked more than once.
            Method findPref = findMethod(groupClass, "t", String.class);
            if (findPref.invoke(preferenceScreen, KEY_CATEGORY) != null) {
                return;
            }

            Method setKey = findMethod(prefClass, "J", String.class);
            Method setTitle = findMethod(prefClass, "P", CharSequence.class);
            Method setSummary = findMethod(prefClass, "n", CharSequence.class);
            Method setOrder = findMethod(prefClass, "L", int.class);
            Method setDefaultValue = findMethod(prefClass, "h", Object.class);
            Method addPref = findMethod(groupClass, "ai", prefClass);

            Class<?> catClass = Class.forName("androidx.preference.PreferenceCategory");
            Constructor<?> catCtor = catClass.getConstructor(Context.class);
            Object category = catCtor.newInstance(context);
            setKey.invoke(category, KEY_CATEGORY);
            setTitle.invoke(category, "Timestamp");
            setOrder.invoke(category, 1);
            addPref.invoke(preferenceScreen, category);

            // 1. Enable/disable switch
            Class<?> switchClass = Class.forName("androidx.preference.SwitchPreferenceCompat");
            Constructor<?> switchCtor = switchClass.getConstructor(Context.class);
            Object switchPref = switchCtor.newInstance(context);
            setKey.invoke(switchPref, KEY_ENABLED);
            setTitle.invoke(switchPref, "Date & time stamp");
            setSummary.invoke(switchPref, "Stamp date/time onto captured photos");
            setDefaultValue.invoke(switchPref, Boolean.FALSE);
            addPref.invoke(category, switchPref);

            // 2. Date/time format selector with live preview labels
            Class<?> listClass = Class.forName("androidx.preference.ListPreference");
            Constructor<?> listCtor = listClass.getConstructor(Context.class);
            Field entriesField = listClass.getField("g");
            Field entryValuesField = listClass.getField("h");

            Date now = new Date();
            CharSequence[] formatEntries = new CharSequence[FORMAT_PATTERNS.length];
            CharSequence[] formatValues = new CharSequence[FORMAT_PATTERNS.length];
            for (int i = 0; i < FORMAT_PATTERNS.length; i++) {
                formatValues[i] = FORMAT_PATTERNS[i];
                formatEntries[i] = new SimpleDateFormat(FORMAT_PATTERNS[i], Locale.US).format(now);
            }

            Object formatPref = listCtor.newInstance(context);
            setKey.invoke(formatPref, KEY_FORMAT);
            setTitle.invoke(formatPref, "Stamp format");
            entriesField.set(formatPref, formatEntries);
            entryValuesField.set(formatPref, formatValues);
            setDefaultValue.invoke(formatPref, DEFAULT_FORMAT);
            setSummary.invoke(formatPref, "%s");
            addPref.invoke(category, formatPref);

            // 3. Corner position selector
            Object posPref = listCtor.newInstance(context);
            setKey.invoke(posPref, KEY_POSITION);
            setTitle.invoke(posPref, "Stamp position");
            entriesField.set(posPref, new CharSequence[]{"Bottom right", "Bottom left", "Top right", "Top left"});
            entryValuesField.set(posPref, new CharSequence[]{"br", "bl", "tr", "tl"});
            setDefaultValue.invoke(posPref, DEFAULT_POSITION);
            setSummary.invoke(posPref, "%s");
            addPref.invoke(category, posPref);
        } catch (Throwable t) {
            android.util.Log.e("PixelCamTimestamp", "injectSettings failed", t);
        }
    }

    public static InputStream processStream(InputStream is, Object exif, String mimeType) {
        if (is == null || !isJpegMime(mimeType) || !isEnabled()) {
            return is;
        }
        try {
            byte[] original = readAllBytes(is);
            byte[] stamped = stampJpeg(original, exif);
            return new ByteArrayInputStream(stamped);
        } catch (Throwable t) {
            android.util.Log.e("PixelCamTimestamp", "processStream error", t);
            return is;
        }
    }

    public static byte[] processBytes(byte[] data, Object exif, String mimeType) {
        if (data == null || !isJpegMime(mimeType) || !isEnabled()) {
            return data;
        }
        return stampJpeg(data, exif);
    }

    public static byte[] processJpegBytes(byte[] data) {
        return processJpegBytes(data, null);
    }

    public static byte[] processJpegBytes(byte[] data, Object exif) {
        if (data == null || !isEnabled()) {
            return data;
        }
        return stampJpeg(data, exif);
    }

    private static boolean isJpegMime(String mimeType) {
        return mimeType != null && mimeType.startsWith("image/jpeg");
    }

    private static byte[] readAllBytes(InputStream is) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream(65536);
        byte[] buf = new byte[16384];
        int n;
        while ((n = is.read(buf)) != -1) {
            baos.write(buf, 0, n);
        }
        return baos.toByteArray();
    }

    private static byte[] stampJpeg(byte[] data, Object cameraExif) {
        if (data == null || data.length < 4) {
            return data;
        }
        // Verify JPEG SOI marker (0xFF 0xD8)
        if ((data[0] & 0xFF) != 0xFF || (data[1] & 0xFF) != 0xD8) {
            return data;
        }
        if (isAlreadyStamped(data)) {
            return data;
        }
        Context ctx = getAppContext();
        if (ctx == null) {
            return data;
        }
        SharedPreferences prefs = getPrefs(ctx);
        String formatPattern = prefs.getString(KEY_FORMAT, DEFAULT_FORMAT);
        if (formatPattern == null || formatPattern.isEmpty()) {
            formatPattern = DEFAULT_FORMAT;
        }
        String position = prefs.getString(KEY_POSITION, DEFAULT_POSITION);
        if (position == null || position.isEmpty()) {
            position = DEFAULT_POSITION;
        }

        Bitmap bitmap = null;
        try {
            int orientation = resolveOrientation(data, cameraExif);

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inMutable = true;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            bitmap = BitmapFactory.decodeByteArray(data, 0, data.length, opts);
            if (bitmap == null) {
                return data;
            }
            if (!bitmap.isMutable()) {
                Bitmap mutable = bitmap.copy(Bitmap.Config.ARGB_8888, true);
                bitmap.recycle();
                bitmap = mutable;
                if (bitmap == null) {
                    return data;
                }
            }

            String stampText;
            try {
                stampText = new SimpleDateFormat(formatPattern, Locale.US).format(new Date());
            } catch (Throwable t) {
                stampText = new SimpleDateFormat(DEFAULT_FORMAT, Locale.US).format(new Date());
            }

            drawStamp(bitmap, stampText, orientation, position);

            ByteArrayOutputStream out = new ByteArrayOutputStream(data.length);
            boolean compressed = bitmap.compress(Bitmap.CompressFormat.JPEG, 96, out);
            bitmap.recycle();
            bitmap = null;
            if (!compressed) {
                android.util.Log.w("PixelCamTimestamp", "stampJpeg: compress returned false");
                return data;
            }
            return markStamped(out.toByteArray());
        } catch (Throwable t) {
            android.util.Log.e("PixelCamTimestamp", "stampJpeg error", t);
            return data;
        } finally {
            if (bitmap != null && !bitmap.isRecycled()) {
                bitmap.recycle();
            }
        }
    }

    private static boolean isAlreadyStamped(byte[] data) {
        int i = 2;
        while (i + 3 < data.length) {
            if ((data[i] & 0xFF) != 0xFF) {
                break;
            }
            int marker = data[i + 1] & 0xFF;
            if (marker == 0xDA || marker == 0xD9) {
                break;
            }
            if (marker == 0x00 || (marker >= 0xD0 && marker <= 0xD7) || marker == 0x01) {
                i += 2;
                continue;
            }
            int len = ((data[i + 2] & 0xFF) << 8) | (data[i + 3] & 0xFF);
            if (len < 2 || i + 2 + len > data.length) {
                break;
            }
            if (marker == 0xFE && len == 4 && data[i + 4] == 'T' && data[i + 5] == 'S') {
                return true;
            }
            i += 2 + len;
        }
        return false;
    }

    private static byte[] markStamped(byte[] jpeg) {
        if (jpeg == null || jpeg.length < 2 || (jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) {
            return jpeg;
        }
        byte[] out = new byte[jpeg.length + 6];
        out[0] = jpeg[0];
        out[1] = jpeg[1];
        out[2] = (byte) 0xFF;
        out[3] = (byte) 0xFE;
        out[4] = 0x00;
        out[5] = 0x04;
        out[6] = 'T';
        out[7] = 'S';
        System.arraycopy(jpeg, 2, out, 8, jpeg.length - 2);
        return out;
    }

    private static int resolveOrientation(byte[] data, Object cameraExif) {
        if (cameraExif != null) {
            try {
                Field tagField = cameraExif.getClass().getField("j");
                int orientationTag = tagField.getInt(null);
                Method getIntTag = cameraExif.getClass().getMethod("b", int.class);
                Object val = getIntTag.invoke(cameraExif, orientationTag);
                if (val instanceof Integer) {
                    return (Integer) val;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            ExifInterface exif = new ExifInterface(new ByteArrayInputStream(data));
            return exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        } catch (Throwable t) {
            android.util.Log.w("PixelCamTimestamp", "resolveOrientation failed", t);
        }
        return ExifInterface.ORIENTATION_NORMAL;
    }

    private static void drawStamp(Bitmap bitmap, String text, int orientation, String position) {
        int rawW = bitmap.getWidth();
        int rawH = bitmap.getHeight();

        Canvas canvas = new Canvas(bitmap);
        canvas.save();

        int vW;
        int vH;
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                vW = rawH;
                vH = rawW;
                canvas.translate(0f, rawH);
                canvas.rotate(-90f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                vW = rawH;
                vH = rawW;
                canvas.translate(rawW, 0f);
                canvas.rotate(90f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                vW = rawW;
                vH = rawH;
                canvas.translate(rawW, rawH);
                canvas.rotate(180f);
                break;
            default:
                vW = rawW;
                vH = rawH;
                break;
        }

        float minDim = Math.min(vW, vH);
        float textSize = Math.max(24f, minDim * 0.032f);
        float margin = Math.max(20f, minDim * 0.025f);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xFFF5F5F5);
        paint.setTextSize(textSize);
        paint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        paint.setShadowLayer(textSize * 0.14f, 0f, textSize * 0.05f, 0xCC000000);

        Paint.FontMetrics fm = paint.getFontMetrics();
        float x;
        float y;
        boolean isLeft = "bl".equals(position) || "tl".equals(position);
        boolean isTop = "tl".equals(position) || "tr".equals(position);

        if (isLeft) {
            paint.setTextAlign(Paint.Align.LEFT);
            x = margin;
        } else {
            paint.setTextAlign(Paint.Align.RIGHT);
            x = vW - margin;
        }

        if (isTop) {
            y = margin - fm.ascent;
        } else {
            y = vH - margin - fm.descent;
        }

        canvas.drawText(text, x, y, paint);
        canvas.restore();
    }
}
