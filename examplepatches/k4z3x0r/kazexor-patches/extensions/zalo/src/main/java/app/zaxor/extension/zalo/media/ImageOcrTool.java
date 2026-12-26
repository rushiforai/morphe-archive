/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.media;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.provider.MediaStore;
import android.util.SparseArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ChatEntityExtractor;
import app.zaxor.extension.zalo.chat.MessageMenuRegistry;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Zero-bloat on-device Image OCR & VietQR EMVCo decoder for Zalo.
 *
 * <p>Available in both the message long-press menu and a floating quick-action pill inside
 * {@code BaseImageViewer}. Runs 100% locally via reflective ML Kit / GMS Vision / ZXing VietQR
 * decoders (adding zero native {@code .so} bloat) with an instant Google Lens / system OCR handoff
 * when no local text recognizer is bundled on the host runtime classpath.
 */
public final class ImageOcrTool {
    private static final String TAG = "ImageOcrTool";
    public static final int MENU_ITEM_ID = 0x5A584F43; // "ZXOC"
    private static final String PILL_TAG = "zaxor-image-ocr-pill";
    public static final int MAX_DECODE_DIMENSION = 2048;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-image-ocr");
        t.setDaemon(true);
        return t;
    });

    private static final Object VIEWER_LOCK = new Object();
    private static final WeakHashMap<Object, ViewerPillHost> VIEWER_HOSTS = new WeakHashMap<>();

    /** NAPAS VietQR 6-digit Bank BIN -> Vietnamese bank display name. */
    private static final Map<String, String> VIETQR_BANKS = buildVietQrBankMap();

    private static Map<String, String> buildVietQrBankMap() {
        Map<String, String> m = new HashMap<>();
        m.put("970436", "Vietcombank (VCB)");
        m.put("970407", "Techcombank (TCB)");
        m.put("970418", "BIDV");
        m.put("970415", "VietinBank");
        m.put("970405", "Agribank");
        m.put("970422", "MBBank");
        m.put("970416", "ACB");
        m.put("970432", "VPBank");
        m.put("970423", "TPBank");
        m.put("970403", "Sacombank");
        m.put("970437", "HDBank");
        m.put("970441", "VIB");
        m.put("970443", "SHB");
        m.put("970448", "OCB");
        m.put("970426", "MSB");
        m.put("970440", "SeABank");
        m.put("970431", "Eximbank");
        m.put("970449", "LPBank");
        m.put("970428", "Nam A Bank");
        m.put("970412", "PVcomBank");
        m.put("970409", "Bac A Bank");
        m.put("970424", "Shinhan Bank");
        m.put("970457", "Woori Bank");
        m.put("546034", "CAKE by VPBank");
        m.put("963388", "Timo");
        return Collections.unmodifiableMap(m);
    }

    private ImageOcrTool() { }

    public static String bakedViewerItemField() { return "f2"; }
    public static String bakedItemLocalPathField() { return "l"; }
    public static String bakedItemMediaStoreField() { return "s1"; }
    public static String bakedMediaStorePathField() { return "n"; }
    public static String bakedMessageAttachField() { return "F1"; }

    public static boolean isEnabled(Context context) {
        return context != null && !ZaxorPrefs.isMasterPaused(context)
            && ZaxorPrefs.bool(context, ZaxorPrefs.IMAGE_OCR_ENABLED, false);
    }

    public static boolean isViewerButtonEnabled(Context context) {
        return isEnabled(context) && ZaxorPrefs.bool(context, ZaxorPrefs.IMAGE_OCR_VIEWER_BUTTON, false);
    }

    public static final class VietQrInfo {
        public final String bankBin;
        public final String bankName;
        public final String accountNumber;
        public final String amount;
        public final String description;

        public VietQrInfo(String bankBin, String bankName, String accountNumber, String amount, String description) {
            this.bankBin = bankBin == null ? "" : bankBin;
            this.bankName = bankName == null ? "" : bankName;
            this.accountNumber = accountNumber == null ? "" : accountNumber;
            this.amount = amount == null ? "" : amount;
            this.description = description == null ? "" : description;
        }
    }

    /** Pure power-of-two BitmapFactory sample size helper (unit-tested). */
    public static int computeInSampleSize(int width, int height, int maxDim) {
        if (width <= 0 || height <= 0 || maxDim <= 0) return 1;
        int sample = 1;
        int maxSide = Math.max(width, height);
        while ((maxSide / sample) > maxDim) {
            sample *= 2;
        }
        return sample;
    }

    /** Cleans raw OCR output: normalizes CRLF, collapses excess blank lines, trims noise. */
    public static String normalizeOcrText(String raw) {
        if (raw == null) return "";
        String normalized = raw.replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = normalized.split("\n", -1);
        StringBuilder sb = new StringBuilder(normalized.length());
        int blankRun = 0;
        for (String line : lines) {
            String trimmed = line.replaceAll("[ \\t\\u00A0]+", " ").trim();
            if (trimmed.isEmpty()) {
                blankRun++;
                if (sb.length() > 0 && blankRun == 1) {
                    sb.append('\n');
                }
            } else {
                blankRun = 0;
                if (sb.length() > 0) sb.append('\n');
                sb.append(trimmed);
            }
        }
        return sb.toString().trim();
    }

    /**
     * Pure EMVCo / NAPAS VietQR TLV parser (unit-tested directly).
     * Extracts Bank Name, STK Account Number, optional Amount (VND), and Transfer Note from
     * standard Vietnamese bank QR payloads ({@code 000201...38...A000000727...}).
     */
    public static VietQrInfo parseVietQrPayload(String payload) {
        if (payload == null) return null;
        String trimmed = payload.trim();
        if (!trimmed.startsWith("000201") || trimmed.length() < 24) return null;
        Map<String, String> root = parseEmvTlv(trimmed);
        String merchant38 = root.get("38");
        if (merchant38 == null || merchant38.isEmpty()) return null;
        Map<String, String> napas = parseEmvTlv(merchant38);
        String guid = napas.get("00");
        if (guid == null || !"A000000727".equalsIgnoreCase(guid)) return null;
        String bene = napas.get("01");
        if (bene == null || bene.isEmpty()) return null;
        Map<String, String> beneMap = parseEmvTlv(bene);
        String bin = beneMap.get("00");
        String acct = beneMap.get("01");
        if (acct == null || acct.isEmpty()) return null;
        String bankName = bin != null && VIETQR_BANKS.containsKey(bin)
            ? VIETQR_BANKS.get(bin)
            : (bin != null && !bin.isEmpty() ? "Bank BIN " + bin : "VietQR");
        String amount = root.get("54");
        String addData = root.get("62");
        String desc = "";
        if (addData != null && !addData.isEmpty()) {
            Map<String, String> extra = parseEmvTlv(addData);
            String d = extra.get("08");
            if (d != null) desc = d;
        }
        return new VietQrInfo(bin, bankName, acct, amount, desc);
    }

    private static Map<String, String> parseEmvTlv(String raw) {
        Map<String, String> out = new HashMap<>();
        int pos = 0;
        int len = raw.length();
        while (pos + 4 <= len) {
            String tag = raw.substring(pos, pos + 2);
            String lenStr = raw.substring(pos + 2, pos + 4);
            int valLen;
            try {
                valLen = Integer.parseInt(lenStr);
            } catch (NumberFormatException ignored) {
                break;
            }
            if (valLen < 0 || pos + 4 + valLen > len) break;
            out.put(tag, raw.substring(pos + 4, pos + 4 + valLen));
            pos += 4 + valLen;
        }
        return out;
    }

    /** Fast UI-thread check for photo/image messages eligible for OCR. */
    public static boolean isOcrEligibleMessage(Object message) {
        if (message == null) return false;
        int type = MessageMenuRegistry.extractMessageType(message);
        // Photo/image/album types in Zalo (excluding voice 3/4, video 6/9, generic binary 8/19).
        if (type == 2 || type == 5 || type == 7 || type == 11 || type == 12 || type == 13 || type == 14 || type == 15) {
            return true;
        }
        String local = MessageMenuRegistry.extractLocalMediaPath(message);
        if (local != null) {
            String lower = local.toLowerCase(Locale.ROOT);
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".webp")) {
                return true;
            }
        }
        return false;
    }

    public static void registerMessageMenu() {
        MessageMenuRegistry.register(new MessageMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession) {
                if (!isEnabled(context)) return;
                if (!isOcrEligibleMessage(message)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.ON_DEVICE_IMAGE_OCR, context);
                    int icon = MessageMenuRegistry.resolveDrawableId(context,
                        "zds_ic_qr_line_24", "zds_ic_photo_line_24", "zds_ic_search_line_24");
                    items.add(MessageMenuRegistry.createItem(menuView, MENU_ITEM_ID,
                        vi ? "Trích xuất chữ từ ảnh (OCR)" : "Extract text from image (OCR)", icon));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.ON_DEVICE_IMAGE_OCR, TAG, "append OCR menu item failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession) {
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null && message != null && isOcrEligibleMessage(message)) {
                    String path = MessageMenuRegistry.extractLocalMediaPath(message);
                    String conversation = MessageMenuRegistry.extractConvId(message, chatSession);
                    if (conversation != null && !conversation.isEmpty()) {
                        runOcrOnLocalPath(context, path, conversation, () -> true);
                    }
                }
                return true;
            }
        });
    }

    static boolean sameOcrAccount(String expected, String current) {
        return expected != null && !expected.isEmpty() && !"default".equals(expected)
            && !"0".equals(expected) && expected.equals(current);
    }

    private static void runOcrOnLocalPath(Context context, String rawPath, String conversation,
            java.util.function.BooleanSupplier stillSelected) {
        Activity origin = ZaloEnv.activityOf(context);
        if (origin == null || origin.getWindow() == null) return;
        android.os.IBinder token = origin.getWindow().getDecorView().getWindowToken();
        if (token == null) return;
        Context appContext = origin.getApplicationContext();
        if (appContext == null) return;
        String account = ZaloEnv.currentAccount(Patch.ON_DEVICE_IMAGE_OCR);
        java.util.function.BooleanSupplier sameAccountAndUnlocked = () -> isEnabled(appContext)
            && sameOcrAccount(account, ZaloEnv.currentAccount(Patch.ON_DEVICE_IMAGE_OCR))
            && !app.zaxor.extension.zalo.passcode.BiometricLock.isChatCurrentlyLocked(appContext, account, conversation);
        java.util.function.BooleanSupplier canShow = () -> sameAccountAndUnlocked.getAsBoolean()
            && origin == ZaloEnv.resumedActivity(appContext)
            && origin.getWindow() != null && origin.getWindow().getDecorView().getWindowToken() == token
            && (origin.getWindow().getAttributes().flags & android.view.WindowManager.LayoutParams.FLAG_SECURE) == 0
            && stillSelected.getAsBoolean();
        if (!canShow.getAsBoolean()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.ON_DEVICE_IMAGE_OCR, appContext);
        Handler main = new Handler(Looper.getMainLooper());
        File file = resolveSafeLocalImage(appContext, rawPath);
        if (file == null) {
            main.post(() -> Toast.makeText(appContext,
                vi ? "Ảnh chưa được tải về máy — hãy chạm mở ảnh trước rồi bấm OCR lại"
                    : "Image not cached locally yet — tap to open the photo first, then run OCR",
                Toast.LENGTH_LONG).show());
            return;
        }
        main.post(() -> Toast.makeText(appContext,
            vi ? "Đang quét chữ trên ảnh (cục bộ)..." : "Scanning text on-device...",
            Toast.LENGTH_SHORT).show());

        EXECUTOR.execute(() -> {
            Bitmap bmp = null;
            try {
                if (!sameAccountAndUnlocked.getAsBoolean()) return;
                bmp = decodeBoundedBitmap(file);
                if (bmp == null) {
                    main.post(() -> Toast.makeText(appContext,
                        vi ? "Không thể đọc tệp ảnh này" : "Unable to decode this image",
                        Toast.LENGTH_SHORT).show());
                    return;
                }

                String engine = "";
                StringBuilder combined = new StringBuilder();

                // 1. Offline QR / VietQR check via host ZXing (instant, zero bloat)
                String qrRaw = tryDecodeQrViaZxing(bmp);
                if (qrRaw != null && !qrRaw.trim().isEmpty()) {
                    VietQrInfo vqr = parseVietQrPayload(qrRaw);
                    if (vqr != null) {
                        engine = "VietQR";
                        combined.append(vi ? "Ngân hàng: " : "Bank: ").append(vqr.bankName).append('\n');
                        combined.append("STK: ").append(vqr.accountNumber);
                        if (!vqr.amount.isEmpty()) {
                            combined.append('\n').append(vi ? "Số tiền: " : "Amount: ").append(vqr.amount).append(" VND");
                        }
                        if (!vqr.description.isEmpty()) {
                            combined.append('\n').append(vi ? "Nội dung: " : "Note: ").append(vqr.description);
                        }
                    } else {
                        engine = "QR";
                        combined.append(qrRaw.trim());
                    }
                }

                // 2. Reflective on-device ML Kit TextRecognition
                String ocrText = tryMlKitOcr(bmp);
                if (ocrText != null && !ocrText.isEmpty()) {
                    engine = engine.isEmpty() ? "ML Kit" : (engine + " + ML Kit");
                } else {
                    // 3. Reflective GMS Vision TextRecognizer fallback
                    ocrText = tryGmsVisionOcr(appContext, bmp);
                    if (ocrText != null && !ocrText.isEmpty()) {
                        engine = engine.isEmpty() ? "Vision OCR" : (engine + " + Vision");
                    }
                }

                String cleanOcr = normalizeOcrText(ocrText);
                if (!cleanOcr.isEmpty()) {
                    if (combined.length() > 0) combined.append("\n\n---\n");
                    combined.append(cleanOcr);
                }

                final String finalText = combined.toString().trim();
                final String finalEngine = engine;
                Hits.onDeviceImageOcr();

                main.post(() -> {
                    if (canShow.getAsBoolean()) showOcrResultDialog(origin, file, finalText, finalEngine, vi, canShow);
                });
            } catch (Throwable failure) {
                ZaxorLog.e(Patch.ON_DEVICE_IMAGE_OCR, TAG, "OCR worker failed", failure);
                main.post(() -> Toast.makeText(appContext,
                    vi ? "Lỗi quét ảnh: " + failure.getClass().getSimpleName()
                        : "OCR failed: " + failure.getClass().getSimpleName(),
                    Toast.LENGTH_LONG).show());
            } finally {
                if (bmp != null && !bmp.isRecycled()) {
                    bmp.recycle();
                }
            }
        });
    }

    private static Bitmap decodeBoundedBitmap(File file) {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), opts);
            if (opts.outWidth <= 0 || opts.outHeight <= 0) return null;

            BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
            decodeOpts.inSampleSize = computeInSampleSize(opts.outWidth, opts.outHeight, MAX_DECODE_DIMENSION);
            decodeOpts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap bmp = BitmapFactory.decodeFile(file.getPath(), decodeOpts);
            if (bmp == null) return null;

            int degrees = readExifRotation(file);
            if (degrees != 0) {
                Matrix m = new Matrix();
                m.postRotate(degrees);
                Bitmap rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
                if (rotated != bmp) bmp.recycle();
                return rotated;
            }
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int readExifRotation(File file) {
        try {
            ExifInterface exif = new ExifInterface(file.getPath());
            int o = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            if (o == ExifInterface.ORIENTATION_ROTATE_90) return 90;
            if (o == ExifInterface.ORIENTATION_ROTATE_180) return 180;
            if (o == ExifInterface.ORIENTATION_ROTATE_270) return 270;
        } catch (Throwable ignored) { }
        return 0;
    }

    /** Tier 1: Reflective Google ML Kit TextRecognition (if bundled on host runtime classpath). */
    private static String tryMlKitOcr(Bitmap bitmap) {
        Object recognizer = null;
        try {
            Class<?> textRecCls = ZaloReflectCache.findClass("com.google.mlkit.vision.text.TextRecognition");
            Class<?> optsIntf = ZaloReflectCache.findClass("com.google.mlkit.vision.text.TextRecognizerOptionsInterface");
            Class<?> latinOptsCls = ZaloReflectCache.findClass("com.google.mlkit.vision.text.latin.TextRecognizerOptions");
            Class<?> inputImageCls = ZaloReflectCache.findClass("com.google.mlkit.vision.common.InputImage");
            Class<?> tasksCls = ZaloReflectCache.findClass("com.google.android.gms.tasks.Tasks");
            Class<?> taskCls = ZaloReflectCache.findClass("com.google.android.gms.tasks.Task");
            if (textRecCls == null || optsIntf == null || latinOptsCls == null
                    || inputImageCls == null || tasksCls == null || taskCls == null) {
                return null;
            }
            Field defaultOptsField = ZaloReflectCache.findPublicField(latinOptsCls, "DEFAULT_OPTIONS");
            Method getClient = ZaloReflectCache.findPublicMethod(textRecCls, "getClient", optsIntf);
            Method fromBitmap = ZaloReflectCache.findPublicMethod(inputImageCls, "fromBitmap", Bitmap.class, int.class);
            Method await = ZaloReflectCache.findPublicMethod(tasksCls, "await", taskCls, long.class, TimeUnit.class);
            if (defaultOptsField == null || getClient == null || fromBitmap == null || await == null) return null;

            Object defaultOpts = defaultOptsField.get(null);
            recognizer = getClient.invoke(null, defaultOpts);
            if (recognizer == null) return null;

            Object inputImage = fromBitmap.invoke(null, bitmap, 0);
            Method process = ZaloReflectCache.findPublicMethod(recognizer.getClass(), "process", inputImageCls);
            if (process == null) return null;
            Object task = process.invoke(recognizer, inputImage);

            Object result = await.invoke(null, task, 12L, TimeUnit.SECONDS);
            if (result != null) {
                Method getText = ZaloReflectCache.findPublicMethod(result.getClass(), "getText");
                Object text = getText == null ? null : getText.invoke(result);
                if (text instanceof String) return (String) text;
            }
        } catch (Throwable ignored) {
            // ML Kit not present on classpath — fall through cleanly.
        } finally {
            if (recognizer != null) {
                try {
                    Method close = ZaloReflectCache.findPublicMethod(recognizer.getClass(), "close");
                    if (close != null) close.invoke(recognizer);
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    /** Tier 2: Reflective Google Play Services Vision TextRecognizer. */
    private static String tryGmsVisionOcr(Context context, Bitmap bitmap) {
        Object detector = null;
        try {
            Class<?> builderCls = ZaloReflectCache.findClass("com.google.android.gms.vision.text.TextRecognizer$Builder");
            Class<?> frameBuilderCls = ZaloReflectCache.findClass("com.google.android.gms.vision.Frame$Builder");
            Class<?> frameCls = ZaloReflectCache.findClass("com.google.android.gms.vision.Frame");
            if (builderCls == null || frameBuilderCls == null || frameCls == null) return null;

            Constructor<?> ctor = ZaloReflectCache.findConstructor(builderCls, Context.class);
            Method buildDetector = ZaloReflectCache.findPublicMethod(builderCls, "build");
            Constructor<?> fbCtor = ZaloReflectCache.findConstructor(frameBuilderCls);
            Method setBitmap = ZaloReflectCache.findPublicMethod(frameBuilderCls, "setBitmap", Bitmap.class);
            Method buildFrame = ZaloReflectCache.findPublicMethod(frameBuilderCls, "build");
            if (ctor == null || buildDetector == null || fbCtor == null || setBitmap == null || buildFrame == null) {
                return null;
            }

            Object builder = ctor.newInstance(context);
            detector = buildDetector.invoke(builder);
            if (detector == null) return null;
            Method isOp = ZaloReflectCache.findPublicMethod(detector.getClass(), "isOperational");
            Object operational = isOp == null ? null : isOp.invoke(detector);
            if (!Boolean.TRUE.equals(operational)) return null;

            Object fb = fbCtor.newInstance();
            setBitmap.invoke(fb, bitmap);
            Object frame = buildFrame.invoke(fb);

            Method detect = ZaloReflectCache.findPublicMethod(detector.getClass(), "detect", frameCls);
            Object detected = detect == null ? null : detect.invoke(detector, frame);
            if (detected instanceof SparseArray) {
                SparseArray<?> blocks = (SparseArray<?>) detected;
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < blocks.size(); i++) {
                    Object blk = blocks.valueAt(i);
                    if (blk == null) continue;
                    Method getVal = ZaloReflectCache.findPublicMethod(blk.getClass(), "getValue");
                    Object val = getVal == null ? null : getVal.invoke(blk);
                    if (val instanceof String && !((String) val).trim().isEmpty()) {
                        if (sb.length() > 0) sb.append('\n');
                        sb.append(((String) val).trim());
                    }
                }
                return sb.toString();
            }
        } catch (Throwable ignored) {
            // GMS Vision not present on classpath — fall through cleanly.
        } finally {
            if (detector != null) {
                try {
                    Method release = ZaloReflectCache.findPublicMethod(detector.getClass(), "release");
                    if (release != null) release.invoke(detector);
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    /** Tier 3: Reflective ZXing QR/barcode decode (supports offline VietQR extraction). */
    private static String tryDecodeQrViaZxing(Bitmap bitmap) {
        try {
            int w = bitmap.getWidth();
            int h = bitmap.getHeight();
            if (w * h > 4_200_000) return null;
            Class<?> lumCls = ZaloReflectCache.findClass("com.google.zxing.RGBLuminanceSource");
            Class<?> lumBase = ZaloReflectCache.findClass("com.google.zxing.LuminanceSource");
            Class<?> binCls = ZaloReflectCache.findClass("com.google.zxing.common.HybridBinarizer");
            Class<?> binBase = ZaloReflectCache.findClass("com.google.zxing.Binarizer");
            Class<?> binaryBitmapCls = ZaloReflectCache.findClass("com.google.zxing.BinaryBitmap");
            Class<?> readerCls = ZaloReflectCache.findClass("com.google.zxing.MultiFormatReader");
            if (lumCls == null || lumBase == null || binCls == null
                    || binBase == null || binaryBitmapCls == null || readerCls == null) {
                return null;
            }
            Constructor<?> lumCtor = ZaloReflectCache.findConstructor(lumCls, int.class, int.class, int[].class);
            Constructor<?> binCtor = ZaloReflectCache.findConstructor(binCls, lumBase);
            Constructor<?> bbCtor = ZaloReflectCache.findConstructor(binaryBitmapCls, binBase);
            Constructor<?> readerCtor = ZaloReflectCache.findConstructor(readerCls);
            Method decode = ZaloReflectCache.findPublicMethod(readerCls, "decode", binaryBitmapCls);
            if (lumCtor == null || binCtor == null || bbCtor == null || readerCtor == null || decode == null) {
                return null;
            }
            int[] pixels = new int[w * h];
            bitmap.getPixels(pixels, 0, w, 0, 0, w, h);

            Object source = lumCtor.newInstance(w, h, pixels);
            Object binarizer = binCtor.newInstance(source);
            Object binaryBitmap = bbCtor.newInstance(binarizer);
            Object reader = readerCtor.newInstance();
            Object res = decode.invoke(reader, binaryBitmap);
            if (res != null) {
                Method getText = ZaloReflectCache.findPublicMethod(res.getClass(), "getText");
                Object txt = getText == null ? null : getText.invoke(res);
                if (txt instanceof String) return (String) txt;
            }
        } catch (Throwable ignored) {
            // No QR code found or ZXing not present.
        }
        return null;
    }

    private static void showOcrResultDialog(Activity activity, File sourceFile, String text,
            String engine, boolean vi, java.util.function.BooleanSupplier canUseResult) {
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());

        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 18));
        box.setBackground(bg);

        String titleText = vi ? "Trích xuất chữ từ ảnh (OCR)" : "Image Text Extraction (OCR)";
        if (engine != null && !engine.isEmpty()) {
            titleText += " · " + engine;
        }
        TextView title = ZaloUi.text(activity, titleText, darkMode);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        final boolean hasText = text != null && !text.isEmpty();
        final EditText editor = new EditText(activity);
        editor.setText(hasText
            ? text
            : (vi
                ? "Không phát hiện chữ/QR bằng bộ giải mã cục bộ tích hợp sẵn trên bản Zalo này.\nChạm \"Mở Google Lens / Quét ảnh\" bên dưới để trích xuất chữ Tiếng Việt siêu nét ngay lập tức!"
                : "No text/QR detected by local runtime engines.\nTap \"Open with Google Lens\" below for instant high-accuracy OCR!"));
        editor.setTextColor(hasText ? ZaloUi.primaryText(activity, darkMode) : ZaloUi.secondaryText(darkMode));
        editor.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        editor.setTextIsSelectable(true);
        editor.setMinLines(4);
        editor.setMaxLines(12);
        editor.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 12), ZaloUi.px(activity, 10));
        GradientDrawable edBg = new GradientDrawable();
        edBg.setColor(darkMode ? 0xFF1B1F27 : 0xFFF2F4F8);
        edBg.setCornerRadius(ZaloUi.px(activity, 10));
        editor.setBackground(edBg);
        LinearLayout.LayoutParams edLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        edLp.topMargin = ZaloUi.px(activity, 10);
        edLp.bottomMargin = ZaloUi.px(activity, 12);
        box.addView(editor, edLp);

        if (hasText) {
            LinearLayout primaryRow = new LinearLayout(activity);
            primaryRow.setOrientation(LinearLayout.HORIZONTAL);

            TextView copyBtn = makeBtn(activity, vi ? "Sao chép tất cả" : "Copy all",
                ZaloUi.accentColor(darkMode), 0xFFFFFFFF);
            copyBtn.setOnClickListener(v -> {
                if (!canUseResult.getAsBoolean()) { d.dismiss(); return; }
                String current = editor.getText() == null ? "" : editor.getText().toString();
                copyText(activity, current);
                Toast.makeText(activity, vi ? "Đã sao chép văn bản OCR" : "OCR text copied", Toast.LENGTH_SHORT).show();
                d.dismiss();
            });
            LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            p1.setMarginEnd(ZaloUi.px(activity, 6));
            primaryRow.addView(copyBtn, p1);

            List<ChatEntityExtractor.Entity> entities = ChatEntityExtractor.extractFromSingleText(text);
            if (!entities.isEmpty()) {
                TextView entBtn = makeBtn(activity,
                    (vi ? "Trích STK/SĐT" : "Extract STK/Phone") + " (" + entities.size() + ")",
                    0xFF2E7D32, 0xFFFFFFFF);
                entBtn.setOnClickListener(v -> {
                    d.dismiss();
                    if (!canUseResult.getAsBoolean()) return;
                    ChatEntityExtractor.showResultsPage(activity, "OCR", entities, 1, vi);
                });
                LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                p2.setMarginStart(ZaloUi.px(activity, 6));
                primaryRow.addView(entBtn, p2);
            }
            LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            prLp.bottomMargin = ZaloUi.px(activity, 8);
            box.addView(primaryRow, prLp);
        }

        LinearLayout bottomRow = new LinearLayout(activity);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView lensBtn = makeBtn(activity,
            vi ? "Mở Google Lens / Quét ảnh" : "Open with Google Lens",
            hasText ? (darkMode ? 0xFF262C36 : 0xFFE8ECF2) : ZaloUi.accentColor(darkMode),
            hasText ? ZaloUi.primaryText(activity, darkMode) : 0xFFFFFFFF);
        lensBtn.setOnClickListener(v -> {
            d.dismiss();
            if (!canUseResult.getAsBoolean()) return;
            launchSystemLensOcr(activity, sourceFile, vi);
        });
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        b1.setMarginEnd(ZaloUi.px(activity, 6));
        bottomRow.addView(lensBtn, b1);

        TextView closeBtn = makeBtn(activity, vi ? "Đóng" : "Close",
            darkMode ? 0xFF262C36 : 0xFFE8ECF2, ZaloUi.secondaryText(darkMode));
        closeBtn.setOnClickListener(v -> d.dismiss());
        LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bottomRow.addView(closeBtn, b2);

        box.addView(bottomRow);
        d.setContentView(box);
        if (d.getWindow() != null) {
            d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            d.getWindow().setLayout((int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        d.show();
    }

    /** Shares the image via a safe content:// URI directly to Google Lens or Android's OCR chooser. */
    private static void launchSystemLensOcr(Activity activity, File sourceFile, boolean vi) {
        if (activity == null || sourceFile == null || !sourceFile.isFile()) return;
        Context appCtx = activity.getApplicationContext();
        Handler main = new Handler(Looper.getMainLooper());
        EXECUTOR.execute(() -> {
            Uri shareUri = resolveShareableImageUri(appCtx, sourceFile);
            main.post(() -> {
                if (shareUri == null) {
                    Toast.makeText(appCtx,
                        vi ? "Không thể chia sẻ tệp ảnh sang Google Lens" : "Unable to share image to Google Lens",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                String[] lensPackages = { "com.google.ar.lens", "com.google.android.googlequicksearchbox" };
                for (String pkg : lensPackages) {
                    try {
                        Intent lens = new Intent(Intent.ACTION_SEND);
                        lens.setType("image/*");
                        lens.putExtra(Intent.EXTRA_STREAM, shareUri);
                        lens.setPackage(pkg);
                        lens.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                        if (lens.resolveActivity(activity.getPackageManager()) != null) {
                            activity.startActivity(lens);
                            return;
                        }
                    } catch (Throwable ignored) { }
                }
                try {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("image/*");
                    send.putExtra(Intent.EXTRA_STREAM, shareUri);
                    send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    Intent chooser = Intent.createChooser(send,
                        vi ? "Quét chữ bằng (Google Lens / Ảnh)" : "Extract text with (Google Lens / Photos)");
                    activity.startActivity(chooser);
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.ON_DEVICE_IMAGE_OCR, TAG, "Lens handoff failed", failure);
                }
            });
        });
    }

    private static Uri resolveShareableImageUri(Context context, File file) {
        // 1. Try host APK's existing FileProvider authority dynamically
        try {
            PackageInfo pkgInfo = context.getPackageManager().getPackageInfo(
                context.getPackageName(), PackageManager.GET_PROVIDERS);
            if (pkgInfo != null && pkgInfo.providers != null) {
                Class<?> fpCls = ZaloReflectCache.findClass("androidx.core.content.FileProvider");
                Method getUri = ZaloReflectCache.findPublicMethod(fpCls, "getUriForFile", Context.class, String.class, File.class);
                if (getUri != null) {
                    for (ProviderInfo p : pkgInfo.providers) {
                        if (p != null && p.authority != null && p.grantUriPermissions
                                && p.name != null && p.name.contains("FileProvider")) {
                            try {
                                Object res = getUri.invoke(null, context, p.authority, file);
                                if (res instanceof Uri) return (Uri) res;
                            } catch (Throwable ignored) { }
                        }
                    }
                }
            }
        } catch (Throwable ignored) { }

        // 2. Fallback: stage a clean temporary image entry via MediaStore (API 29+ safe, zero FileUriExposedException)
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                ContentResolver cr = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, "zaxor_ocr_" + System.currentTimeMillis() + ".jpg");
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ZaloOCR");
                values.put(MediaStore.Images.Media.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    boolean ok = false;
                    try (FileInputStream in = new FileInputStream(file);
                         OutputStream out = cr.openOutputStream(uri)) {
                        if (out != null) {
                            byte[] buf = new byte[8192];
                            int n;
                            while ((n = in.read(buf)) >= 0) out.write(buf, 0, n);
                            ok = true;
                        }
                    } finally {
                        if (ok) {
                            ContentValues done = new ContentValues();
                            done.put(MediaStore.Images.Media.IS_PENDING, 0);
                            cr.update(uri, done, null, null);
                        } else {
                            cr.delete(uri, null, null);
                        }
                    }
                    if (ok) return uri;
                }
            } catch (Throwable ignored) { }
        }
        return null;
    }

    private static TextView makeBtn(Activity activity, String label, int bgColor, int textColor) {
        TextView btn = new TextView(activity);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 12), ZaloUi.px(activity, 10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(ZaloUi.px(activity, 10));
        btn.setBackground(bg);
        return btn;
    }

    private static void copyText(Context context, String value) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText("OCR Text", value);
                if (Build.VERSION.SDK_INT >= 24) {
                    PersistableBundle extras = new PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                cm.setPrimaryClip(clip);
            }
        } catch (Throwable ignored) { }
    }

    // ---- Full-screen Image Viewer OCR Pill (BaseImageViewer) ----

    private static final class ViewerPillHost {
        final WeakReference<Object> viewerRef;
        final WeakReference<TextView> pillRef;
        volatile String currentLocalPath;
        boolean listenerAttached;

        ViewerPillHost(Object viewer, TextView pill) {
            this.viewerRef = new WeakReference<>(viewer);
            this.pillRef = new WeakReference<>(pill);
        }
    }

    /** Hooked right after {@code super.I5(View, Bundle)} in {@code BaseImageViewer.I5}. */
    public static void attachImageViewer(Object viewer, View root) {
        if (viewer == null || !(root instanceof ViewGroup)) return;
        Context ctx = root.getContext();
        if (ctx == null || !isViewerButtonEnabled(ctx)) return;
        root.post(() -> {
            try {
                attachPillOnMain(viewer, (ViewGroup) root);
                updateViewerPill(viewer);
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.ON_DEVICE_IMAGE_OCR, TAG, "attachImageViewer failed", failure);
            }
        });
    }

    /** Hooked at entry of {@code BaseImageViewer.<refresh>()V}. */
    public static void onImageViewerPageChanged(Object viewer) {
        if (viewer == null) return;
        try {
            updateViewerPill(viewer);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.ON_DEVICE_IMAGE_OCR, TAG, "onImageViewerPageChanged failed", failure);
        }
    }

    private static void attachPillOnMain(Object viewer, ViewGroup root) {
        Context context = root.getContext();
        if (context == null) return;
        View existing = root.findViewWithTag(PILL_TAG);
        TextView pill;
        if (existing instanceof TextView) {
            pill = (TextView) existing;
        } else {
            pill = new TextView(context);
            pill.setTag(PILL_TAG);
            pill.setText("OCR");
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setTextColor(0xF5FFFFFF);
            pill.setPadding(ZaloUi.px(context, 11), ZaloUi.px(context, 5),
                ZaloUi.px(context, 11), ZaloUi.px(context, 5));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xB30068FF);
            bg.setCornerRadius(ZaloUi.px(context, 12));
            bg.setStroke(ZaloUi.px(context, 1), 0x44FFFFFF);
            pill.setBackground(bg);
            pill.setVisibility(View.GONE);
            pill.setElevation(ZaloUi.px(context, 6));

            int statusH = 0;
            int resId = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) statusH = context.getResources().getDimensionPixelSize(resId);
            // Stacked neatly below MediaInfoInspector's badge (statusH + 58dp) with zero overlap.
            int topMargin = statusH + ZaloUi.px(context, 92);
            int endMargin = ZaloUi.px(context, 14);

            ViewGroup.LayoutParams lp;
            if (root instanceof FrameLayout) {
                FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
                flp.topMargin = topMargin;
                flp.setMarginEnd(endMargin);
                lp = flp;
            } else if (root instanceof RelativeLayout) {
                RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                rlp.addRule(RelativeLayout.ALIGN_PARENT_END);
                rlp.topMargin = topMargin;
                rlp.setMarginEnd(endMargin);
                lp = rlp;
            } else {
                ViewGroup.MarginLayoutParams mlp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mlp.topMargin = topMargin;
                mlp.setMarginEnd(endMargin);
                lp = mlp;
            }
            root.addView(pill, lp);
        }

        final ViewerPillHost host;
        boolean attachListener = false;
        synchronized (VIEWER_LOCK) {
            ViewerPillHost prev = VIEWER_HOSTS.get(viewer);
            if (prev != null && prev.pillRef.get() == pill) {
                host = prev;
            } else {
                host = new ViewerPillHost(viewer, pill);
                VIEWER_HOSTS.put(viewer, host);
                attachListener = true;
            }
        }
        pill.setOnClickListener(v -> {
            Object selected = readFieldObject(viewer, bakedViewerItemField());
            String path = extractItemLocalPath(selected);
            if (selected == null || path == null || isLikelyVideoPath(path)) return;
            runOcrOnLocalPath(context, path, null, () -> v.isShown() && v.isAttachedToWindow()
                && isViewerButtonEnabled(context) && selected == readFieldObject(viewer, bakedViewerItemField())
                && path.equals(extractItemLocalPath(selected)));
        });
        if (attachListener && !host.listenerAttached) {
            host.listenerAttached = true;
            final WeakReference<Object> weakViewer = new WeakReference<>(viewer);
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {
                    Object vw = weakViewer.get();
                    if (vw != null) {
                        synchronized (VIEWER_LOCK) { VIEWER_HOSTS.put(vw, host); }
                    }
                }
                @Override public void onViewDetachedFromWindow(View v) {
                    Object vw = weakViewer.get();
                    if (vw != null) {
                        synchronized (VIEWER_LOCK) { VIEWER_HOSTS.remove(vw); }
                    }
                }
            });
        }
    }

    private static void updateViewerPill(Object viewer) {
        final ViewerPillHost host;
        synchronized (VIEWER_LOCK) {
            host = VIEWER_HOSTS.get(viewer);
        }
        if (host == null) return;
        final TextView pill = host.pillRef.get();
        if (pill == null) return;
        Context ctx = pill.getContext();
        if (ctx == null || !isViewerButtonEnabled(ctx)) {
            pill.post(() -> pill.setVisibility(View.GONE));
            return;
        }
        Object item = readFieldObject(viewer, bakedViewerItemField());
        String localPath = extractItemLocalPath(item);
        host.currentLocalPath = localPath;
        boolean show = localPath != null && !isLikelyVideoPath(localPath);
        pill.post(() -> {
            pill.setVisibility(show ? View.VISIBLE : View.GONE);
            if (show) pill.bringToFront();
        });
    }

    private static boolean isLikelyVideoPath(String path) {
        String lower = path.toLowerCase(Locale.ROOT);
        return lower.endsWith(".mp4") || lower.endsWith(".mov") || lower.endsWith(".mkv")
            || lower.endsWith(".webm") || lower.endsWith(".3gp");
    }

    private static String extractItemLocalPath(Object item) {
        if (item == null) return null;
        Object mediaStoreItem = readFieldObject(item, bakedItemMediaStoreField());
        if (mediaStoreItem != null) {
            Object p = readFieldObject(mediaStoreItem, bakedMediaStorePathField());
            if (isNonRemotePathString(p)) return ((String) p).trim();
        }
        Object pLocal = readFieldObject(item, bakedItemLocalPathField());
        if (isNonRemotePathString(pLocal)) return ((String) pLocal).trim();
        return null;
    }

    private static boolean isNonRemotePathString(Object obj) {
        if (!(obj instanceof String)) return false;
        String s = ((String) obj).trim();
        return !s.isEmpty() && !s.startsWith("http://") && !s.startsWith("https://") && s.startsWith("/");
    }

    private static File resolveSafeLocalImage(Context context, String rawPath) {
        if (rawPath == null || rawPath.trim().isEmpty()) return null;
        String trimmed = rawPath.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) return null;
        try {
            File canonical = new File(trimmed).getCanonicalFile();
            if (!canonical.isFile() || canonical.length() <= 0L) return null;
            String path = canonical.getPath();
            if (!StickerSaver.isSafeCanonicalLocalPath(path)) return null;
            String norm = path.replace('\\', '/');
            if (norm.startsWith("/storage/") || norm.startsWith("/sdcard/")) return canonical;
            if (context != null) {
                File[] roots = new File[] {
                    context.getCacheDir(),
                    context.getExternalCacheDir(),
                    context.getExternalFilesDir(null),
                    context.getFilesDir(),
                };
                for (File root : roots) {
                    if (root == null) continue;
                    String rc = root.getCanonicalPath();
                    if (path.startsWith(rc + File.separator)) return canonical;
                }
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object readFieldObject(Object obj, String fieldName) {
        return ZaloReflectCache.readField(obj, fieldName);
    }
}
