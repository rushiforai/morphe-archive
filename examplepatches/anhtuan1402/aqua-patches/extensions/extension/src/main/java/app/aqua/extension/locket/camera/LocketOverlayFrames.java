package app.aqua.extension.locket.camera;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * Lightweight transparent WebP live camera frame overlays for single-shot Locket photos:
 * - Idol & Photoism cutouts (pose live alongside Idol/Couple frames)
 * - Mascot & Cute frames (Capybara, Kuromi Bunny, Cloud Puppy, Plush Cat)
 * - Magazine, Camcorder REC, Coquette, Y2K Wings, Manga, Cherry, Matcha, Gold VIP
 * - Custom Idol PNG/WebP importer (pick from phone gallery or paste direct URL, saved locally as WebP)
 */
@SuppressWarnings("unused")
public final class LocketOverlayFrames {

    public static final String NONE_ID = "none";
    public static final String CUSTOM_ID = "custom";
    public static final String ASSET_DIR = "aqua_frames";
    private static final String CUSTOM_FILE_NAME = "aqua_custom_frame.webp";

    public static final String CAT_FEATURE = "feature";
    public static final String CAT_LOCKET_VN = "locket_vn";
    public static final String CAT_IOS = "ios";
    public static final String CAT_IDOL = "idol";
    public static final String CAT_CUTE = "cute";
    public static final String CAT_TREND = "trend";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO_EXEC = Executors.newFixedThreadPool(4);
    private static final String CACHE_DIR_NAME = "aqua_frames_cache";
    private static final Random RNG = new Random();
    private static volatile int dynamicSeed = 1;

    private static final String[] LOVE_FORTUNES = {
        "Đào Hoa Nở Rộ • Sắp Gặp Chân Ái",
        "Người Ấy Đang Nghĩ Về Bạn Đó!",
        "Tín Hiệu Vũ Trụ: Đỏ Tình Đỏ Bạc",
        "Hôm Nay Crush Nhắn Tin Trước",
        "Tình Cảm Ngọt Ngào • 100% Hợp Đôi",
        "Ai Đó Đang Chờ Locket Của Bạn",
        "Sắp Có Cuộc Hẹn Bất Ngờ Cực Vui",
        "Duyên Lành Tới • Mở Lòng Đón Nhận",
        "Đừng Ngại Chủ Động • Tỷ Lệ Đổ 99%",
        "Một Cái Ôm Ấm Áp Đang Chờ Đón",
        "Tâm Đầu Ý Hợp • Mãi Bên Nhau Nhé",
        "Chú Ý Tin Nhắn Tối Nay Nha!",
    };

    private static final String[] HOROSCOPE_NOTES = {
        "Năng lượng đỉnh cao • Làm gì cũng suôn sẻ",
        "Quý nhân phù trợ • Gặp toàn chuyện vui",
        "Tài lộc gõ cửa • May mắn bất ngờ",
        "Tâm trạng phơi phới • Tỏa sáng cả ngày",
        "Bình yên nhẹ nhàng • Thích hợp chill",
        "Cơ hội mới mở ra • Cứ tự tin bước tới",
        "Đỏ cả tình lẫn tiền • Cháy hết mình!",
        "Một ngày dịu dàng đầy cảm hứng sáng tạo",
    };

    private static final String[] LUCKY_COLORS = {
        "Vàng Gold", "Hồng Pastel", "Xanh Bơ", "Trắng Kem", "Xanh Trời", "Tím Lavender", "Đỏ Cherry"
    };

    private static final Object FULL_CACHE_LOCK = new Object();
    private static String cachedFullId;
    private static Bitmap cachedFullBitmap;

    private static final LruCache<String, Bitmap> THUMB_CACHE = new LruCache<>(64);

    public static final class FrameItem {
        public final String id;
        public final String label;
        public final String category;
        public final String assetName;
        public final int previewBg;

        FrameItem(String id, String label, String category, String assetName, int previewBg) {
            this.id = id;
            this.label = label;
            this.category = category;
            this.assetName = assetName;
            this.previewBg = previewBg;
        }

        public boolean isDynamicFeature() {
            return CAT_FEATURE.equals(category);
        }
    }

    public static final FrameItem[] BUILTIN_FRAMES = {
        // ✨ Tính Năng Locket (Dynamic Real-Time Live Overlays)
        new FrameItem("feat_weekday", "Hiện Thứ Trong Ảnh", CAT_FEATURE, null, 0xFF1F3854),
        new FrameItem("feat_clock", "Giờ & Thứ Trên Ảnh", CAT_FEATURE, null, 0xFF202B48),
        new FrameItem("feat_bokeh", "Chụp Ảnh Xóa Phông", CAT_FEATURE, null, 0xFF1E1E28),
        new FrameItem("feat_love_fortune", "Quẻ Tình Duyên 💘", CAT_FEATURE, null, 0xFF4A1024),
        new FrameItem("feat_horoscope", "Tử Vi Hôm Nay 🔮", CAT_FEATURE, null, 0xFF2D1652),
        // 💛 Locket.vn & Viral Cute 1-Slot WebP Frames
        new FrameItem("locket_gold_1", "Locket 1 ô", CAT_LOCKET_VN, "locket_gold_1.webp", 0xFF332608),
        new FrameItem("hello_kitty_1", "Hello Kitty Hồng", CAT_LOCKET_VN, "hello_kitty_1.webp", 0xFF3B1A28),
        new FrameItem("loopy_1", "Loopy Cute", CAT_LOCKET_VN, "loopy_1.webp", 0xFF3A1D2C),
        new FrameItem("my_melody_1", "My Melody Nơ Hồng", CAT_LOCKET_VN, "my_melody_1.webp", 0xFF381E2B),
        new FrameItem("cinnamoroll_1", "Cinnamoroll Xanh", CAT_LOCKET_VN, "cinnamoroll_1.webp", 0xFF1A2D3E),
        new FrameItem("locket_news", "Locket News", CAT_LOCKET_VN, "locket_news.webp", 0xFF2B2823),
        new FrameItem("dom_dom", "Đom Đóm Night", CAT_LOCKET_VN, "dom_dom.webp", 0xFF121422),
        new FrameItem("sweet_cute_1", "Photobooth Cute", CAT_LOCKET_VN, "sweet_cute_1.webp", 0xFF342228),
        new FrameItem("seal_cute", "Hải Cẩu Đáng Yêu", CAT_LOCKET_VN, "seal_cute.webp", 0xFF162235),
        new FrameItem("polaroid_lidi", "Polaroid Cổ Điển", CAT_LOCKET_VN, "polaroid_lidi.webp", 0xFF2B2A28),
        // iOS Locket & Dazz Viral Frames
        new FrameItem("ios_camera", "iOS Camera Pro", CAT_IOS, "ios_camera.webp", 0xFF141418),
        new FrameItem("macos_y2k", "MacOS Y2K", CAT_IOS, "macos_y2k.webp", 0xFF232630),
        new FrameItem("fuji_cam_ui", "Máy Ảnh Fuji", CAT_IOS, "fuji_cam_ui.webp", 0xFF141B16),
        new FrameItem("haru_film", "Haru Film Xanh", CAT_IOS, "haru_film.webp", 0xFF1A283A),
        new FrameItem("staff_id", "Thẻ Nhân Viên", CAT_IOS, "staff_id.webp", 0xFF1A2236),
        new FrameItem("love_receipt", "Hóa Đơn Tình Yêu", CAT_IOS, "love_receipt.webp", 0xFF282622),
        new FrameItem("cd_player", "Đĩa CD Nhạc", CAT_IOS, "cd_player.webp", 0xFF181822),
        new FrameItem("ig_post", "Khung Instagram", CAT_IOS, "ig_post.webp", 0xFF2A2428),
        new FrameItem("doodle_cute", "Doodle Cute", CAT_IOS, "doodle_cute.webp", 0xFF2E281E),
        new FrameItem("love_letter", "Thư Tình", CAT_IOS, "love_letter.webp", 0xFF2C2022),
        new FrameItem("vhs_tape", "Băng VHS 1998", CAT_IOS, "vhs_tape.webp", 0xFF18141E),
        new FrameItem("ghibli_sky", "Mây Trời Ghibli", CAT_IOS, "ghibli_sky.webp", 0xFF182A38),
        // Idol & Photoism
        new FrameItem("idol_heart", "Idol Ghép Tim", CAT_IDOL, "idol_heart.webp", 0xFF281822),
        new FrameItem("idol_peace", "Idol Pose V", CAT_IDOL, "idol_peace.webp", 0xFF162436),
        new FrameItem("idol_photocard", "Photocard Bias", CAT_IDOL, "idol_photocard.webp", 0xFF2B1C30),
        new FrameItem("idol_concert", "Concert Fan", CAT_IDOL, "idol_concert.webp", 0xFF1C1430),
        new FrameItem("idol_fansign", "Fansign Ký Tên", CAT_IDOL, "idol_fansign.webp", 0xFF2B2128),
        new FrameItem("couple_polaroid", "Khung Đôi ♡", CAT_IDOL, "couple_polaroid.webp", 0xFF2E1A22),
        // Linh vật & Cute
        new FrameItem("capybara_chill", "Capybara Chill", CAT_CUTE, "capybara_chill.webp", 0xFF2A241A),
        new FrameItem("bunny_kuromi", "Thỏ Y2K", CAT_CUTE, "bunny_kuromi.webp", 0xFF1E162B),
        new FrameItem("cloud_puppy", "Cún Mây Xanh", CAT_CUTE, "cloud_puppy.webp", 0xFF162533),
        new FrameItem("cat_plushie", "Tai Mèo Bông", CAT_CUTE, "cat_plushie.webp", 0xFF2E1E26),
        // Tạp chí & Trend
        new FrameItem("vogue_mag", "Bìa Tạp Chí", CAT_TREND, "vogue_mag.webp", 0xFF1C1C20),
        new FrameItem("camcorder_rec", "Máy Quay REC", CAT_TREND, "camcorder_rec.webp", 0xFF141B16),
        new FrameItem("coquette_bow", "Nơ Coquette", CAT_TREND, "coquette_bow.webp", 0xFF2D1E26),
        new FrameItem("y2k_wings", "Cánh Thiên Thần", CAT_TREND, "y2k_wings.webp", 0xFF1A2233),
        new FrameItem("manga_panel", "Anime Manga", CAT_TREND, "manga_panel.webp", 0xFF1E1E22),
        new FrameItem("cherry_picnic", "Cherry Hè", CAT_TREND, "cherry_picnic.webp", 0xFF2C191D),
        new FrameItem("matcha_cafe", "Matcha Café", CAT_TREND, "matcha_cafe.webp", 0xFF1B291E),
        new FrameItem("sparkle_gold", "Locket Gold VIP", CAT_TREND, "sparkle_gold.webp", 0xFF2B2314),
    };

    private LocketOverlayFrames() { }

    public static boolean isActive(String frameId) {
        return frameId != null && !frameId.isEmpty() && !NONE_ID.equals(frameId);
    }

    public static FrameItem findById(String id) {
        if (id == null) return null;
        for (FrameItem item : BUILTIN_FRAMES) {
            if (item.id.equals(id)) return item;
        }
        return null;
    }

    public static String labelFor(String id) {
        if (!isActive(id)) return "Tắt";
        if (CUSTOM_ID.equals(id)) return "Idol riêng";
        if (LocketElingoFrames.isElingoId(id)) {
            return LocketElingoFrames.labelFor(LocketSettings.getAppContext(), id);
        }
        FrameItem item = findById(id);
        return item != null ? item.label : "Tắt";
    }

    public static void cycleFrame(Context ctx) {
        String cur = LocketSettings.getCameraFrameId();
        List<String> ids = new ArrayList<>();
        ids.add(NONE_ID);
        for (FrameItem item : BUILTIN_FRAMES) {
            ids.add(item.id);
        }
        if (hasCustomFrame(ctx)) {
            ids.add(CUSTOM_ID);
        }
        int idx = ids.indexOf(cur);
        String next = ids.get((idx + 1) % ids.size());
        LocketSettings.setCameraFrameId(next);
    }

    public static File getCustomFrameFile(Context ctx) {
        if (ctx == null) return null;
        return new File(ctx.getFilesDir(), CUSTOM_FILE_NAME);
    }

    public static boolean hasCustomFrame(Context ctx) {
        File f = getCustomFrameFile(ctx);
        return f != null && f.isFile() && f.length() > 64;
    }

    public static void invalidateCustomCache() {
        synchronized (FULL_CACHE_LOCK) {
            if (CUSTOM_ID.equals(cachedFullId)) {
                cachedFullId = null;
                cachedFullBitmap = null;
            }
        }
        THUMB_CACHE.remove(CUSTOM_ID);
    }

    public static boolean isDynamicFeature(String frameId) {
        FrameItem item = findById(frameId);
        return item != null && item.isDynamicFeature();
    }

    public static void rerollDynamicFeature(String frameId) {
        if ("feat_love_fortune".equals(frameId) || "feat_horoscope".equals(frameId)) {
            dynamicSeed = Math.abs(RNG.nextInt(10000)) + 1;
            synchronized (FULL_CACHE_LOCK) {
                cachedFullId = null;
                cachedFullBitmap = null;
            }
        }
    }

    public static String getOverlayStateKey(Context ctx, String frameId) {
        if (!isActive(frameId)) return NONE_ID;
        if (CUSTOM_ID.equals(frameId)) {
            File f = getCustomFrameFile(ctx);
            return CUSTOM_ID + ":" + (f != null ? f.lastModified() : 0L);
        }
        if ("feat_clock".equals(frameId)) {
            return frameId + ":" + (System.currentTimeMillis() / 30000L);
        }
        if ("feat_weekday".equals(frameId)) {
            return frameId + ":" + Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        }
        if ("feat_love_fortune".equals(frameId) || "feat_horoscope".equals(frameId)) {
            return frameId + ":" + dynamicSeed + ":" + Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        }
        return frameId;
    }

    /**
     * Loads full-resolution transparent WebP frame or generates a dynamic live feature overlay.
     */
    public static Bitmap loadFullBitmap(Context ctx, String frameId) {
        if (ctx == null || !isActive(frameId)) return null;
        String cacheKey = getOverlayStateKey(ctx, frameId);
        synchronized (FULL_CACHE_LOCK) {
            if (cacheKey.equals(cachedFullId) && cachedFullBitmap != null && !cachedFullBitmap.isRecycled()) {
                return cachedFullBitmap;
            }
        }

        if (LocketElingoFrames.isElingoId(frameId)) {
            return LocketElingoFrames.loadFullBitmap(ctx, frameId);
        }
        boolean allowNetwork = Looper.myLooper() != Looper.getMainLooper();
        Bitmap decoded = isDynamicFeature(frameId)
            ? renderDynamicFeatureBitmap(frameId, 1080)
            : decodeFrame(ctx, frameId, 1, allowNetwork);
        if (decoded != null) {
            synchronized (FULL_CACHE_LOCK) {
                cachedFullId = cacheKey;
                cachedFullBitmap = decoded;
            }
        }
        return decoded;
    }

    /**
     * Downloads and caches any remote WebP frame (curated or Elingo) off the UI thread,
     * then notifies onReady on the main thread so the viewfinder updates immediately.
     */
    public static void loadFullBitmapAsync(Context ctx, String frameId, Runnable onReady) {
        if (ctx == null || !isActive(frameId)) return;
        if (LocketElingoFrames.isElingoId(frameId)) {
            LocketElingoFrames.loadFullBitmapAsync(ctx, frameId, onReady);
            return;
        }
        Context appCtx = ctx.getApplicationContext();
        IO_EXEC.execute(() -> {
            Bitmap bmp = loadFullBitmap(appCtx, frameId);
            if (bmp != null && onReady != null) {
                MAIN.post(onReady);
            }
        });
    }

    /**
     * Asynchronously loads a lightweight downsampled thumbnail into an ImageView.
     */
    public static void bindThumbnail(Context ctx, String frameId, ImageView target) {
        if (ctx == null || target == null || !isActive(frameId)) return;
        Bitmap cached = THUMB_CACHE.get(frameId);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            return;
        }
        target.setTag(frameId);
        Context appCtx = ctx.getApplicationContext();
        IO_EXEC.execute(() -> {
            Bitmap bmp = isDynamicFeature(frameId)
                ? renderFeatureIconBitmap(frameId, 240)
                : decodeFrame(appCtx, frameId, 4, true);
            if (bmp != null) {
                THUMB_CACHE.put(frameId, bmp);
                MAIN.post(() -> {
                    if (frameId.equals(target.getTag())) {
                        target.setImageBitmap(bmp);
                    }
                });
            }
        });
    }

    private static Bitmap decodeFrame(Context ctx, String frameId, int sampleSize, boolean allowNetwork) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = Math.max(1, sampleSize);
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        try {
            if (CUSTOM_ID.equals(frameId)) {
                File f = getCustomFrameFile(ctx);
                if (f != null && f.isFile()) {
                    return BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
                }
                return null;
            }
            FrameItem item = findById(frameId);
            if (item == null || item.assetName == null) return null;

            // 1. Check permanent on-device disk cache
            File cacheFile = new File(new File(ctx.getFilesDir(), CACHE_DIR_NAME), item.assetName);
            if (cacheFile.isFile() && cacheFile.length() > 64) {
                Bitmap cached = BitmapFactory.decodeFile(cacheFile.getAbsolutePath(), opts);
                if (cached != null) return cached;
            }

            // 2. Fallback to bundled assets if present
            try (InputStream is = ctx.getAssets().open(ASSET_DIR + "/" + item.assetName)) {
                Bitmap bundled = BitmapFactory.decodeStream(is, null, opts);
                if (bundled != null) return bundled;
            } catch (Throwable ignored) {
            }

            // 3. On-demand download from locket-frames branch & permanent cache (background threads only)
            if (allowNetwork && LocketElingoFrames.downloadToCache(cacheFile, "frames/" + item.assetName)) {
                return BitmapFactory.decodeFile(cacheFile.getAbsolutePath(), opts);
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Composites the active WebP frame or dynamic feature onto a captured Locket bitmap.
     */
    public static Bitmap compositeOnBitmap(Context ctx, Bitmap photo, String frameId) {
        if (ctx == null || photo == null || photo.isRecycled() || !isActive(frameId)) {
            return photo;
        }
        try {
            int w = photo.getWidth();
            int h = photo.getHeight();
            if (w <= 0 || h <= 0) return photo;

            Bitmap out;
            if (photo.isMutable() && photo.getConfig() == Bitmap.Config.ARGB_8888) {
                out = photo;
            } else {
                out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                new Canvas(out).drawBitmap(photo, 0f, 0f, null);
            }

            if ("feat_bokeh".equals(frameId)) {
                applyPortraitEdgeBokeh(out);
            }

            Bitmap overlay = loadFullBitmap(ctx, frameId);
            if (overlay == null || overlay.isRecycled()) {
                return out;
            }

            Canvas canvas = new Canvas(out);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(overlay, null, new Rect(0, 0, w, h), p);
            return out;
        } catch (Throwable ignored) {
            return photo;
        }
    }

    /**
     * Soft radial portrait bokeh blur around outer edges while keeping the center subject sharp.
     */
    private static void applyPortraitEdgeBokeh(Bitmap photo) {
        try {
            int w = photo.getWidth();
            int h = photo.getHeight();
            int tinyW = Math.max(24, w / 22);
            int tinyH = Math.max(24, h / 22);
            Bitmap tiny = Bitmap.createScaledBitmap(photo, tinyW, tinyH, true);
            Bitmap blurred = Bitmap.createScaledBitmap(tiny, w, h, true);
            if (tiny != photo && !tiny.isRecycled()) tiny.recycle();

            Bitmap layer = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas lc = new Canvas(layer);
            lc.drawBitmap(blurred, 0f, 0f, null);
            if (!blurred.isRecycled()) blurred.recycle();

            Paint maskPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            maskPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
            maskPaint.setShader(new RadialGradient(
                w * 0.5f, h * 0.48f, Math.min(w, h) * 0.52f,
                new int[]{0xFFFFFFFF, 0xE8FFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.55f, 1.0f},
                Shader.TileMode.CLAMP
            ));
            lc.drawRect(0f, 0f, w, h, maskPaint);

            new Canvas(photo).drawBitmap(layer, 0f, 0f, null);
            if (!layer.isRecycled()) layer.recycle();
        } catch (Throwable ignored) {
        }
    }

    private static String vietnameseWeekdayUpper(Calendar cal) {
        switch (cal.get(Calendar.DAY_OF_WEEK)) {
            case Calendar.MONDAY: return "THỨ HAI";
            case Calendar.TUESDAY: return "THỨ BA";
            case Calendar.WEDNESDAY: return "THỨ TƯ";
            case Calendar.THURSDAY: return "THỨ NĂM";
            case Calendar.FRIDAY: return "THỨ SÁU";
            case Calendar.SATURDAY: return "THỨ BẢY";
            default: return "CHỦ NHẬT";
        }
    }

    private static String vietnameseWeekdayTitle(Calendar cal) {
        switch (cal.get(Calendar.DAY_OF_WEEK)) {
            case Calendar.MONDAY: return "Thứ Hai";
            case Calendar.TUESDAY: return "Thứ Ba";
            case Calendar.WEDNESDAY: return "Thứ Tư";
            case Calendar.THURSDAY: return "Thứ Năm";
            case Calendar.FRIDAY: return "Thứ Sáu";
            case Calendar.SATURDAY: return "Thứ Bảy";
            default: return "Chủ Nhật";
        }
    }

    private static Bitmap renderDynamicFeatureBitmap(String frameId, int size) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Calendar cal = Calendar.getInstance();
        Date now = cal.getTime();
        float s = size / 1080f;

        if ("feat_weekday".equals(frameId)) {
            Paint shade = new Paint(Paint.ANTI_ALIAS_FLAG);
            shade.setShader(new LinearGradient(0f, 0f, 0f, 360f * s,
                0x88000000, 0x00000000, Shader.TileMode.CLAMP));
            c.drawRect(0f, 0f, size, 360f * s, shade);

            String day = vietnameseWeekdayUpper(cal);
            Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
            tp.setColor(0xF5FFFFFF);
            tp.setTextAlign(Paint.Align.CENTER);
            tp.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            tp.setTextSize(148f * s);
            tp.setLetterSpacing(0.06f);
            tp.setShadowLayer(18f * s, 0f, 6f * s, 0x99000000);
            c.drawText(day, size / 2f, 232f * s, tp);

            String subDate = new SimpleDateFormat("dd • MM • yyyy", Locale.US).format(now);
            Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
            sp.setColor(0xE0F4F4F5);
            sp.setTextAlign(Paint.Align.CENTER);
            sp.setTypeface(Typeface.DEFAULT_BOLD);
            sp.setTextSize(34f * s);
            sp.setLetterSpacing(0.18f);
            sp.setShadowLayer(8f * s, 0f, 2f * s, 0xAA000000);
            c.drawText(subDate, size / 2f, 286f * s, sp);
            return bmp;
        }

        if ("feat_clock".equals(frameId)) {
            Paint shade = new Paint(Paint.ANTI_ALIAS_FLAG);
            shade.setShader(new LinearGradient(0f, 0f, 0f, 410f * s,
                0x80000000, 0x00000000, Shader.TileMode.CLAMP));
            c.drawRect(0f, 0f, size, 410f * s, shade);

            String header = vietnameseWeekdayTitle(cal) + ", " + cal.get(Calendar.DAY_OF_MONTH)
                + " thg " + (cal.get(Calendar.MONTH) + 1);
            Paint hp = new Paint(Paint.ANTI_ALIAS_FLAG);
            hp.setColor(0xEEFFFFFF);
            hp.setTextAlign(Paint.Align.CENTER);
            hp.setTypeface(Typeface.DEFAULT_BOLD);
            hp.setTextSize(42f * s);
            hp.setShadowLayer(10f * s, 0f, 3f * s, 0x99000000);
            c.drawText(header, size / 2f, 152f * s, hp);

            String timeStr = new SimpleDateFormat("HH:mm", Locale.US).format(now);
            Paint cp = new Paint(Paint.ANTI_ALIAS_FLAG);
            cp.setColor(0xF8FFFFFF);
            cp.setTextAlign(Paint.Align.CENTER);
            cp.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            cp.setTextSize(196f * s);
            cp.setShadowLayer(20f * s, 0f, 6f * s, 0x99000000);
            c.drawText(timeStr, size / 2f, 336f * s, cp);
            return bmp;
        }

        if ("feat_bokeh".equals(frameId)) {
            // Subtle warm optical bokeh vignette & portrait ring indicator
            Paint vig = new Paint(Paint.ANTI_ALIAS_FLAG);
            vig.setShader(new RadialGradient(
                size * 0.5f, size * 0.48f, size * 0.62f,
                new int[]{0x00000000, 0x00000000, 0x55090910},
                new float[]{0f, 0.62f, 1.0f},
                Shader.TileMode.CLAMP
            ));
            c.drawRect(0f, 0f, size, size, vig);

            // Soft translucent golden bokeh orbs in outer corners
            Paint orb = new Paint(Paint.ANTI_ALIAS_FLAG);
            float[][] orbs = {
                {110, 125, 42, 0x26FFE8B0}, {190, 90, 24, 0x22FFFFFF},
                {960, 140, 48, 0x26FFD480}, {910, 92, 22, 0x24FFFFFF},
                {120, 940, 50, 0x24FFB8D2}, {955, 930, 44, 0x26FFE4A8},
            };
            for (float[] o : orbs) {
                orb.setColor((int) o[3]);
                c.drawCircle(o[0] * s, o[1] * s, o[2] * s, orb);
            }

            // Clean top portrait badge "PORTRAIT f/1.4"
            RectF badge = new RectF(size / 2f - 148f * s, 44f * s, size / 2f + 148f * s, 96f * s);
            Paint bBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            bBg.setColor(0x99121216);
            c.drawRoundRect(badge, 26f * s, 26f * s, bBg);
            Paint bStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            bStroke.setStyle(Paint.Style.STROKE);
            bStroke.setStrokeWidth(2.5f * s);
            bStroke.setColor(0xAAFFB000);
            c.drawRoundRect(badge, 26f * s, 26f * s, bStroke);

            Paint bt = new Paint(Paint.ANTI_ALIAS_FLAG);
            bt.setColor(0xFFFFD166);
            bt.setTextAlign(Paint.Align.CENTER);
            bt.setTypeface(Typeface.DEFAULT_BOLD);
            bt.setTextSize(26f * s);
            c.drawText("PORTRAIT  •  f/1.4", size / 2f, 79f * s, bt);
            return bmp;
        }

        if ("feat_love_fortune".equals(frameId)) {
            int idx = Math.abs(dynamicSeed + cal.get(Calendar.DAY_OF_YEAR)) % LOVE_FORTUNES.length;
            String msg = LOVE_FORTUNES[idx];

            RectF card = new RectF(78f * s, size - 246f * s, size - 78f * s, size - 68f * s);
            Paint cardBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            cardBg.setShader(new LinearGradient(card.left, card.top, card.right, card.bottom,
                0xE65A0D28, 0xE68C1438, Shader.TileMode.CLAMP));
            c.drawRoundRect(card, 38f * s, 38f * s, cardBg);

            Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(4f * s);
            stroke.setColor(0xFFFFD166);
            c.drawRoundRect(card, 38f * s, 38f * s, stroke);

            Paint hdr = new Paint(Paint.ANTI_ALIAS_FLAG);
            hdr.setColor(0xFFFFD166);
            hdr.setTextAlign(Paint.Align.CENTER);
            hdr.setTypeface(Typeface.DEFAULT_BOLD);
            hdr.setTextSize(28f * s);
            c.drawText("QUẺ TÌNH DUYÊN HÔM NAY  ♥", size / 2f, card.top + 54f * s, hdr);

            Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
            body.setColor(0xFFFFFFFF);
            body.setTextAlign(Paint.Align.CENTER);
            body.setTypeface(Typeface.DEFAULT_BOLD);
            body.setTextSize(38f * s);
            c.drawText(msg, size / 2f, card.top + 114f * s, body);

            Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
            sub.setColor(0xDDFFD6E4);
            sub.setTextAlign(Paint.Align.CENTER);
            sub.setTextSize(24f * s);
            c.drawText("Độ may mắn: " + (88 + (idx * 3) % 12) + "%   •   Locket Love", size / 2f, card.bottom - 26f * s, sub);
            return bmp;
        }

        if ("feat_horoscope".equals(frameId)) {
            int daySeed = Math.abs(dynamicSeed + cal.get(Calendar.DAY_OF_YEAR) * 7);
            String note = HOROSCOPE_NOTES[daySeed % HOROSCOPE_NOTES.length];
            String lucky = LUCKY_COLORS[(daySeed / 3) % LUCKY_COLORS.length];
            int score = 86 + (daySeed % 14);
            String dateStr = new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(now);

            RectF card = new RectF(78f * s, size - 252f * s, size - 78f * s, size - 68f * s);
            Paint cardBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            cardBg.setShader(new LinearGradient(card.left, card.top, card.right, card.bottom,
                0xE622144A, 0xE64B207E, Shader.TileMode.CLAMP));
            c.drawRoundRect(card, 38f * s, 38f * s, cardBg);

            Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(4f * s);
            stroke.setColor(0xFFD0A8FF);
            c.drawRoundRect(card, 38f * s, 38f * s, stroke);

            Paint hdr = new Paint(Paint.ANTI_ALIAS_FLAG);
            hdr.setColor(0xFFFFD875);
            hdr.setTextAlign(Paint.Align.CENTER);
            hdr.setTypeface(Typeface.DEFAULT_BOLD);
            hdr.setTextSize(28f * s);
            c.drawText("★  TỬ VI HÔM NAY (" + dateStr + ")  ★", size / 2f, card.top + 54f * s, hdr);

            Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
            body.setColor(0xFFFFFFFF);
            body.setTextAlign(Paint.Align.CENTER);
            body.setTypeface(Typeface.DEFAULT_BOLD);
            body.setTextSize(34f * s);
            c.drawText(note, size / 2f, card.top + 112f * s, body);

            Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
            sub.setColor(0xE0E5D4FF);
            sub.setTextAlign(Paint.Align.CENTER);
            sub.setTextSize(24f * s);
            c.drawText("Vận may: " + score + "%   •   Màu hợp: " + lucky, size / 2f, card.bottom - 26f * s, sub);
            return bmp;
        }

        return bmp;
    }

    /**
     * Vibrant rounded icon thumbnail for "✨ Tính Năng Locket" cards in the Bottom Sheet.
     */
    private static Bitmap renderFeatureIconBitmap(String frameId, int size) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float s = size / 240f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        if ("feat_weekday".equals(frameId)) {
            p.setShader(new LinearGradient(0f, 0f, 0f, size, 0xFF3E78A8, 0xFF1D3554, Shader.TileMode.CLAMP));
            c.drawRect(0f, 0f, size, size, p);
            Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);
            t.setColor(0xFFFFFFFF);
            t.setTextAlign(Paint.Align.CENTER);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setTextSize(46f * s);
            c.drawText("THỨ HAI", size / 2f, 118f * s, t);
            t.setTextSize(22f * s);
            t.setColor(0xCCFFFFFF);
            c.drawText("LIVE DATE", size / 2f, 166f * s, t);
            return bmp;
        }
        if ("feat_clock".equals(frameId)) {
            p.setShader(new LinearGradient(0f, 0f, 0f, size, 0xFF32467A, 0xFF1A223A, Shader.TileMode.CLAMP));
            c.drawRect(0f, 0f, size, size, p);
            Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);
            t.setColor(0xCCFFFFFF);
            t.setTextAlign(Paint.Align.CENTER);
            t.setTextSize(20f * s);
            c.drawText("Thứ Tư, 16", size / 2f, 78f * s, t);
            t.setColor(0xFFFFFFFF);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setTextSize(62f * s);
            c.drawText("09:41", size / 2f, 152f * s, t);
            return bmp;
        }
        if ("feat_bokeh".equals(frameId)) {
            p.setShader(new LinearGradient(0f, 0f, size, size, 0xFF2B2340, 0xFF14141C, Shader.TileMode.CLAMP));
            c.drawRect(0f, 0f, size, size, p);
            Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(18f * s);
            ring.setShader(new LinearGradient(40f * s, 40f * s, 200f * s, 200f * s,
                0xFFFF9840, 0xFFC048FF, Shader.TileMode.CLAMP));
            c.drawCircle(size / 2f, size / 2f, 62f * s, ring);
            Paint core = new Paint(Paint.ANTI_ALIAS_FLAG);
            core.setColor(0xFF111118);
            c.drawCircle(size / 2f, size / 2f, 40f * s, core);
            core.setColor(0xFFFFB000);
            c.drawCircle(size / 2f, size / 2f, 18f * s, core);
            return bmp;
        }
        if ("feat_love_fortune".equals(frameId)) {
            p.setShader(new LinearGradient(0f, 0f, size, size, 0xFF8E1436, 0xFF3E0A1B, Shader.TileMode.CLAMP));
            c.drawRect(0f, 0f, size, size, p);
            Paint heart = new Paint(Paint.ANTI_ALIAS_FLAG);
            heart.setColor(0xFFFF5C8A);
            heart.setTextAlign(Paint.Align.CENTER);
            heart.setTextSize(92f * s);
            c.drawText("♥", size / 2f, 146f * s, heart);
            Paint lbl = new Paint(Paint.ANTI_ALIAS_FLAG);
            lbl.setColor(0xFFFFD166);
            lbl.setTextAlign(Paint.Align.CENTER);
            lbl.setTypeface(Typeface.DEFAULT_BOLD);
            lbl.setTextSize(22f * s);
            c.drawText("QUẺ TÌNH DUYÊN", size / 2f, 198f * s, lbl);
            return bmp;
        }
        p.setShader(new LinearGradient(0f, 0f, size, size, 0xFF6B32C4, 0xFF28124D, Shader.TileMode.CLAMP));
        c.drawRect(0f, 0f, size, size, p);
        Paint star = new Paint(Paint.ANTI_ALIAS_FLAG);
        star.setColor(0xFFFFD875);
        star.setTextAlign(Paint.Align.CENTER);
        star.setTextSize(84f * s);
        c.drawText("★", size / 2f, 140f * s, star);
        Paint lbl = new Paint(Paint.ANTI_ALIAS_FLAG);
        lbl.setColor(0xFFEBD8FF);
        lbl.setTextAlign(Paint.Align.CENTER);
        lbl.setTypeface(Typeface.DEFAULT_BOLD);
        lbl.setTextSize(22f * s);
        c.drawText("TỬ VI HÔM NAY", size / 2f, 198f * s, lbl);
        return bmp;
    }

    /**
     * Normalizes an imported Idol cutout/frame into a lightweight 1080x1080 transparent WebP file
     * (preserving aspect ratio, bottom-aligned so portrait Idol cutouts stand naturally).
     */
    private static boolean saveAsCustomWebp(Context ctx, Bitmap raw) {
        if (ctx == null || raw == null || raw.isRecycled()
                || raw.getWidth() <= 0 || raw.getHeight() <= 0) {
            return false;
        }
        final int targetSize = 1080;
        Bitmap square = null;
        try {
            square = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(square);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

            float rw = raw.getWidth();
            float rh = raw.getHeight();
            float scale = Math.min(targetSize / rw, targetSize / rh);
            float dw = rw * scale;
            float dh = rh * scale;
            float left = (targetSize - dw) / 2f;
            float top = targetSize - dh; // bottom-aligned so idol stands cleanly on bottom edge
            c.drawBitmap(raw, null, new RectF(left, top, left + dw, top + dh), p);

            File outFile = getCustomFrameFile(ctx);
            if (outFile == null) return false;
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                Bitmap.CompressFormat fmt = Build.VERSION.SDK_INT >= 30
                    ? Bitmap.CompressFormat.WEBP_LOSSY
                    : Bitmap.CompressFormat.WEBP;
                square.compress(fmt, 86, fos);
            }
            invalidateCustomCache();
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (square != null && !square.isRecycled()) {
                square.recycle();
            }
        }
    }

    /**
     * Builds a rounded thumbnail tile for the Bottom Sheet frame selector.
     */
    public static View createFrameThumbTile(Context ctx, FrameItem item, boolean selected) {
        FrameLayout box = new FrameLayout(ctx);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(item.previewBg);
        bg.setCornerRadius(dp(ctx, 14));
        bg.setStroke(dp(ctx, selected ? 2 : 1), selected ? 0xFFFFB000 : 0x33FFFFFF);
        box.setBackground(bg);
        box.setClipToOutline(true);
        box.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(ctx, 14));
            }
        });

        // Subtle inner guide silhouette so transparent center reads clearly
        View inner = new View(ctx);
        GradientDrawable innerBg = new GradientDrawable();
        innerBg.setColor(0x18FFFFFF);
        innerBg.setCornerRadius(dp(ctx, 8));
        inner.setBackground(innerBg);
        FrameLayout.LayoutParams iLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        int m = dp(ctx, 8);
        iLp.setMargins(m, m, m, m);
        box.addView(inner, iLp);

        ImageView iv = new ImageView(ctx);
        iv.setScaleType(ImageView.ScaleType.FIT_XY);
        box.addView(iv, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        bindThumbnail(ctx, item.id, iv);

        return box;
    }

    // ------------------------------------------------------------------
    // Custom Idol Frame Importer Dialog (Gallery PNG/WebP + Direct URL)
    // ------------------------------------------------------------------

    public static void showCustomFramePicker(Activity activity, Runnable onPicked) {
        if (activity == null || activity.isFinishing()) return;

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF16161A);
        bg.setCornerRadius(dp(activity, 24));
        bg.setStroke(2, 0xFF2C2C34);
        root.setBackground(bg);
        root.setPadding(dp(activity, 16), dp(activity, 16), dp(activity, 16), dp(activity, 16));

        // Header
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(activity);
        title.setText("🌟 Khung Idol riêng (PNG/WebP)");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFFF5F5F7);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView closeBtn = new TextView(activity);
        closeBtn.setText("✕");
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        closeBtn.setTextColor(0xFFA1A1AA);
        closeBtn.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 4), dp(activity, 4));
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        header.addView(closeBtn);
        root.addView(header);

        TextView sub = new TextView(activity);
        sub.setText("Chọn ảnh tách nền PNG/WebP có trong máy (tải từ Pinterest/Google) hoặc dán link ảnh trực tiếp. Tự động nén sang WebP siêu nhẹ!");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setTextColor(0xFFA1A1AA);
        sub.setPadding(0, dp(activity, 6), 0, dp(activity, 10));
        root.addView(sub);

        // URL import bar
        LinearLayout urlBar = new LinearLayout(activity);
        urlBar.setOrientation(LinearLayout.HORIZONTAL);
        urlBar.setGravity(Gravity.CENTER_VERTICAL);
        EditText urlInput = new EditText(activity);
        urlInput.setHint("Dán link ảnh PNG / WebP...");
        urlInput.setHintTextColor(0xFF71717A);
        urlInput.setTextColor(0xFFF5F5F7);
        urlInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        urlInput.setSingleLine(true);
        urlInput.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(0xFF23232A);
        inBg.setCornerRadius(dp(activity, 12));
        inBg.setStroke(1, 0xFF34343E);
        urlInput.setBackground(inBg);
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inLp.rightMargin = dp(activity, 8);
        urlBar.addView(urlInput, inLp);

        TextView fetchBtn = new TextView(activity);
        fetchBtn.setText("Tải");
        fetchBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        fetchBtn.setTypeface(Typeface.DEFAULT_BOLD);
        fetchBtn.setTextColor(0xFF111113);
        fetchBtn.setPadding(dp(activity, 14), dp(activity, 9), dp(activity, 14), dp(activity, 9));
        GradientDrawable fBg = new GradientDrawable();
        fBg.setColor(0xFFFFB000);
        fBg.setCornerRadius(dp(activity, 12));
        fetchBtn.setBackground(fBg);
        urlBar.addView(fetchBtn);
        root.addView(urlBar);

        fetchBtn.setOnClickListener(v -> {
            String rawUrl = urlInput.getText() == null ? "" : urlInput.getText().toString().trim();
            if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) {
                Toast.makeText(activity, "Vui lòng nhập link http(s) hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }
            fetchBtn.setEnabled(false);
            fetchBtn.setText("...");
            IO_EXEC.execute(() -> {
                boolean ok = false;
                try {
                    HttpURLConnection conn = (HttpURLConnection) new URL(rawUrl).openConnection();
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(12000);
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                    try (InputStream is = conn.getInputStream()) {
                        Bitmap bmp = BitmapFactory.decodeStream(is);
                        if (bmp != null) {
                            ok = saveAsCustomWebp(activity, bmp);
                            bmp.recycle();
                        }
                    } finally {
                        conn.disconnect();
                    }
                } catch (Throwable ignored) {
                }
                final boolean success = ok;
                MAIN.post(() -> {
                    fetchBtn.setEnabled(true);
                    fetchBtn.setText("Tải");
                    if (success) {
                        LocketSettings.setCameraFrameId(CUSTOM_ID);
                        Toast.makeText(activity, "Đã lưu khung Idol (WebP)!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        if (onPicked != null) onPicked.run();
                    } else {
                        Toast.makeText(activity, "Không tải được ảnh từ link này", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        // Gallery section title
        TextView galHdr = new TextView(activity);
        galHdr.setText("📁 Ảnh PNG / WebP trong máy");
        galHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        galHdr.setTypeface(Typeface.DEFAULT_BOLD);
        galHdr.setTextColor(0xFFE4E4E7);
        galHdr.setPadding(0, dp(activity, 12), 0, dp(activity, 6));
        root.addView(galHdr);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout grid = new LinearLayout(activity);
        grid.setOrientation(LinearLayout.VERTICAL);

        TextView statusTv = new TextView(activity);
        statusTv.setText("Đang tìm ảnh PNG / WebP trong thư viện...");
        statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        statusTv.setTextColor(0xFFA1A1AA);
        statusTv.setGravity(Gravity.CENTER);
        statusTv.setPadding(0, dp(activity, 24), 0, dp(activity, 24));
        grid.addView(statusTv);

        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 280)));

        // Action footer if custom frame exists
        if (hasCustomFrame(activity)) {
            LinearLayout footer = new LinearLayout(activity);
            footer.setOrientation(LinearLayout.HORIZONTAL);
            footer.setGravity(Gravity.END);
            footer.setPadding(0, dp(activity, 10), 0, 0);

            TextView delBtn = new TextView(activity);
            delBtn.setText("Xóa khung riêng");
            delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            delBtn.setTextColor(0xFFFF6B6B);
            delBtn.setPadding(dp(activity, 12), dp(activity, 7), dp(activity, 12), dp(activity, 7));
            delBtn.setOnClickListener(v -> {
                File f = getCustomFrameFile(activity);
                if (f != null && f.exists()) f.delete();
                invalidateCustomCache();
                if (CUSTOM_ID.equals(LocketSettings.getCameraFrameId())) {
                    LocketSettings.setCameraFrameId(NONE_ID);
                }
                dialog.dismiss();
                if (onPicked != null) onPicked.run();
            });
            footer.addView(delBtn);

            TextView useBtn = new TextView(activity);
            useBtn.setText("Dùng khung đã lưu");
            useBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            useBtn.setTypeface(Typeface.DEFAULT_BOLD);
            useBtn.setTextColor(0xFF111113);
            useBtn.setPadding(dp(activity, 14), dp(activity, 7), dp(activity, 14), dp(activity, 7));
            GradientDrawable uBg = new GradientDrawable();
            uBg.setColor(0xFFFFB000);
            uBg.setCornerRadius(dp(activity, 12));
            useBtn.setBackground(uBg);
            useBtn.setOnClickListener(v -> {
                LocketSettings.setCameraFrameId(CUSTOM_ID);
                dialog.dismiss();
                if (onPicked != null) onPicked.run();
            });
            footer.addView(useBtn);
            root.addView(footer);
        }

        dialog.setContentView(root);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawableResource(android.R.color.transparent);
            int width = Math.min(dp(activity, 340),
                activity.getResources().getDisplayMetrics().widthPixels - dp(activity, 32));
            win.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();

        // Load transparent PNG / WebP images from MediaStore on background thread
        Context appCtx = activity.getApplicationContext();
        IO_EXEC.execute(() -> {
            List<Uri> uris = queryTransparentImages(appCtx, 36);
            MAIN.post(() -> {
                if (!dialog.isShowing() || activity.isFinishing()) return;
                grid.removeAllViews();
                if (uris.isEmpty()) {
                    TextView empty = new TextView(activity);
                    empty.setText("Chưa tìm thấy file PNG/WebP nào trong thư viện.\nHãy tải ảnh Idol tách nền (PNG/WebP) về máy hoặc dán link ảnh trực tiếp ở ô trên!");
                    empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    empty.setTextColor(0xFFA1A1AA);
                    empty.setGravity(Gravity.CENTER);
                    empty.setPadding(dp(activity, 12), dp(activity, 28), dp(activity, 12), dp(activity, 28));
                    grid.addView(empty);
                    return;
                }

                int cols = 3;
                int rows = (uris.size() + cols - 1) / cols;
                int tileSize = dp(activity, 92);
                for (int r = 0; r < rows; r++) {
                    LinearLayout row = new LinearLayout(activity);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_HORIZONTAL);
                    for (int c = 0; c < cols; c++) {
                        int idx = r * cols + c;
                        if (idx >= uris.size()) {
                            View spacer = new View(activity);
                            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(tileSize, tileSize);
                            sLp.setMargins(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));
                            row.addView(spacer, sLp);
                            continue;
                        }
                        Uri uri = uris.get(idx);
                        ImageView iv = new ImageView(activity);
                        iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                        GradientDrawable tBg = new GradientDrawable();
                        tBg.setColor(0xFF26262E);
                        tBg.setCornerRadius(dp(activity, 12));
                        tBg.setStroke(1, 0x33FFFFFF);
                        iv.setBackground(tBg);
                        iv.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(tileSize, tileSize);
                        lp.setMargins(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));
                        row.addView(iv, lp);

                        loadUriThumbInto(appCtx, uri, iv);
                        iv.setOnClickListener(v -> {
                            Toast.makeText(activity, "Đang chuyển sang khung WebP...", Toast.LENGTH_SHORT).show();
                            IO_EXEC.execute(() -> {
                                boolean ok = importUriAsCustomWebp(appCtx, uri);
                                MAIN.post(() -> {
                                    if (ok) {
                                        LocketSettings.setCameraFrameId(CUSTOM_ID);
                                        Toast.makeText(activity, "Đã áp dụng khung Idol riêng!", Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                        if (onPicked != null) onPicked.run();
                                    } else {
                                        Toast.makeText(activity, "Không đọc được ảnh này", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            });
                        });
                    }
                    grid.addView(row);
                }
            });
        });
    }

    private static List<Uri> queryTransparentImages(Context ctx, int limit) {
        List<Uri> results = new ArrayList<>();
        String[] proj = { MediaStore.Images.Media._ID, MediaStore.Images.Media.MIME_TYPE };
        String sel = MediaStore.Images.Media.MIME_TYPE + " IN (?, ?)";
        String[] selArgs = { "image/png", "image/webp" };
        String order = MediaStore.Images.Media.DATE_MODIFIED + " DESC";
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, sel, selArgs, order)) {
            if (c != null) {
                int idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                while (c.moveToNext() && results.size() < limit) {
                    long id = c.getLong(idCol);
                    results.add(ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id));
                }
            }
        } catch (Throwable ignored) {
        }
        return results;
    }

    private static void loadUriThumbInto(Context ctx, Uri uri, ImageView target) {
        target.setTag(uri);
        IO_EXEC.execute(() -> {
            Bitmap bmp = decodeUriScaled(ctx, uri, 220);
            if (bmp != null) {
                MAIN.post(() -> {
                    if (uri.equals(target.getTag())) {
                        target.setImageBitmap(bmp);
                    }
                });
            }
        });
    }

    private static boolean importUriAsCustomWebp(Context ctx, Uri uri) {
        Bitmap bmp = decodeUriScaled(ctx, uri, 1280);
        if (bmp == null) return false;
        try {
            return saveAsCustomWebp(ctx, bmp);
        } finally {
            if (!bmp.isRecycled()) bmp.recycle();
        }
    }

    private static Bitmap decodeUriScaled(Context ctx, Uri uri, int maxDim) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                BitmapFactory.decodeStream(is, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

            int sample = 1;
            int largest = Math.max(bounds.outWidth, bounds.outHeight);
            while (largest / (sample * 2) >= maxDim) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                return BitmapFactory.decodeStream(is, null, opts);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
