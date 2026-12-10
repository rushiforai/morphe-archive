/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketFriendRadarEngine.java
// Java / Android API 26+ / Offline Ghost Friends Detector, Activity Radar & 1080x1080 PNG Share Card Exporter

package app.zaxor.extension.locket;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * 100% offline, zero-network Friend Activity &amp; Ghost Friends Detector.
 *
 * <p>Cross-references Locket's local friend directory ({@link LocketFriendMuteStore}) against
 * indexed History moments ({@link LocketBulkSaveManager}) to identify:
 * <ul>
 *   <li><b>Ghost / Dormant Friends</b>: friends who have 0 indexed moments or haven't posted within
 *       the configured inactivity window (default 30 days).</li>
 *   <li><b>Top Active Friends</b>: friends posting the most photos &amp; videos.</li>
 *   <li><b>Night Owls</b>: friends posting most frequently between 23:00 and 04:59 local time.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketFriendRadarEngine {

    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    public static final class FriendActivityItem {
        public final String uid;
        public final String displayName;
        public final String username;
        public final int totalMoments;
        public final int photoCount;
        public final int videoCount;
        public final int nightMoments;
        public final long lastMomentMs;
        public final int daysSinceLast; // -1 if never posted in indexed history
        public final boolean isGhost;

        public FriendActivityItem(
                String uid,
                String displayName,
                String username,
                int totalMoments,
                int photoCount,
                int videoCount,
                int nightMoments,
                long lastMomentMs,
                int daysSinceLast,
                boolean isGhost
        ) {
            this.uid = uid != null ? uid : "";
            this.displayName = displayName != null ? displayName : "";
            this.username = username != null ? username : "";
            this.totalMoments = totalMoments;
            this.photoCount = photoCount;
            this.videoCount = videoCount;
            this.nightMoments = nightMoments;
            this.lastMomentMs = lastMomentMs;
            this.daysSinceLast = daysSinceLast;
            this.isGhost = isGhost;
        }
    }

    public static final class RadarReport {
        public final int totalFriends;
        public final int activeFriendsCount;
        public final int ghostFriendsCount;
        public final int nightOwlCount;
        public final int inactiveThresholdDays;
        public final int totalIndexedMoments;
        public final List<FriendActivityItem> ghostFriends;
        public final List<FriendActivityItem> activeFriends;
        public final List<FriendActivityItem> nightOwls;

        public RadarReport(
                int totalFriends,
                int activeFriendsCount,
                int ghostFriendsCount,
                int nightOwlCount,
                int inactiveThresholdDays,
                int totalIndexedMoments,
                List<FriendActivityItem> ghostFriends,
                List<FriendActivityItem> activeFriends,
                List<FriendActivityItem> nightOwls
        ) {
            this.totalFriends = totalFriends;
            this.activeFriendsCount = activeFriendsCount;
            this.ghostFriendsCount = ghostFriendsCount;
            this.nightOwlCount = nightOwlCount;
            this.inactiveThresholdDays = inactiveThresholdDays;
            this.totalIndexedMoments = totalIndexedMoments;
            this.ghostFriends = ghostFriends != null ? ghostFriends : Collections.emptyList();
            this.activeFriends = activeFriends != null ? activeFriends : Collections.emptyList();
            this.nightOwls = nightOwls != null ? nightOwls : Collections.emptyList();
        }
    }

    private static final class Accumulator {
        final String uid;
        String displayName;
        String username;
        int totalMoments;
        int photoCount;
        int videoCount;
        int nightMoments;
        long lastMomentMs;

        Accumulator(String uid, String displayName, String username) {
            this.uid = uid;
            this.displayName = displayName != null ? displayName : "";
            this.username = username != null ? username : "";
        }
    }

    private LocketFriendRadarEngine() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.GHOST_FRIENDS_RADAR)
                && LocketPatchesSettings.isActive(LocketPatchFeature.GHOST_FRIENDS_RADAR);
    }

    public static int clampThresholdDays(int days) {
        return Math.max(7, Math.min(180, days));
    }

    /** Computes a fresh live RadarReport from local friend directory + indexed moments. */
    public static RadarReport analyzeCurrent(Context context) {
        int threshold = clampThresholdDays(
                LocketPatchesSettings.getOptionInt(LocketPatchOption.GHOST_RADAR_INACTIVE_DAYS));
        return analyzeCurrentWithThreshold(context, threshold);
    }

    public static RadarReport analyzeCurrentWithThreshold(Context context, int thresholdDays) {
        if (context != null) {
            LocketFriendMuteStore.init(context);
        }
        List<LocketFriendMuteStore.FriendEntry> friends = LocketFriendMuteStore.getAllFriends(context);
        List<LocketBulkSaveManager.MomentItem> moments = LocketBulkSaveManager.getIndexedMomentsSnapshot();
        String selfUid = LocketBulkSaveManager.getCurrentAuthUid();
        return analyzeActivity(
                friends,
                moments,
                selfUid,
                System.currentTimeMillis(),
                clampThresholdDays(thresholdDays),
                TimeZone.getDefault()
        );
    }

    /**
     * Pure-JVM deterministic analyzer over friend directory + indexed moments.
     * Unit-tested without Android runtime.
     */
    public static RadarReport analyzeActivity(
            List<LocketFriendMuteStore.FriendEntry> knownFriends,
            List<LocketBulkSaveManager.MomentItem> moments,
            String selfUid,
            long nowMs,
            int rawInactiveThresholdDays,
            TimeZone tz
    ) {
        int thresholdDays = clampThresholdDays(rawInactiveThresholdDays);
        String cleanSelf = selfUid != null ? selfUid.trim() : "";
        TimeZone effectiveTz = tz != null ? tz : TimeZone.getDefault();
        Calendar cal = Calendar.getInstance(effectiveTz);

        Map<String, Accumulator> byUid = new LinkedHashMap<>();
        if (knownFriends != null) {
            for (LocketFriendMuteStore.FriendEntry f : knownFriends) {
                if (f == null || f.uid == null) {
                    continue;
                }
                String uid = f.uid.trim();
                if (uid.isEmpty() || uid.equals(cleanSelf)) {
                    continue;
                }
                byUid.put(uid, new Accumulator(uid, f.displayLabel(), f.username));
            }
        }

        int indexedCount = 0;
        if (moments != null) {
            indexedCount = moments.size();
            for (LocketBulkSaveManager.MomentItem m : moments) {
                if (m == null || m.authorUid == null) {
                    continue;
                }
                String uid = m.authorUid.trim();
                if (uid.isEmpty() || uid.equals(cleanSelf)) {
                    continue;
                }
                Accumulator acc = byUid.get(uid);
                if (acc == null) {
                    String shortLabel = uid.length() > 10 ? uid.substring(0, 10) + "…" : uid;
                    acc = new Accumulator(uid, shortLabel, "");
                    byUid.put(uid, acc);
                }
                acc.totalMoments++;
                if (m.isVideo()) {
                    acc.videoCount++;
                } else {
                    acc.photoCount++;
                }
                if (m.timestampMs > acc.lastMomentMs) {
                    acc.lastMomentMs = m.timestampMs;
                }
                if (m.timestampMs > 0L) {
                    cal.setTimeInMillis(m.timestampMs);
                    int hour = cal.get(Calendar.HOUR_OF_DAY);
                    if (hour >= 23 || hour < 5) {
                        acc.nightMoments++;
                    }
                }
            }
        }

        List<FriendActivityItem> ghosts = new ArrayList<>();
        List<FriendActivityItem> actives = new ArrayList<>();
        List<FriendActivityItem> owls = new ArrayList<>();

        for (Accumulator acc : byUid.values()) {
            int daysSince = -1;
            if (acc.lastMomentMs > 0L) {
                long diff = Math.max(0L, nowMs - acc.lastMomentMs);
                daysSince = (int) (diff / DAY_MS);
            }
            boolean isGhost = acc.totalMoments == 0 || daysSince >= thresholdDays;
            String label = !acc.displayName.isEmpty()
                    ? acc.displayName
                    : (!acc.username.isEmpty() ? "@" + acc.username : acc.uid);
            FriendActivityItem item = new FriendActivityItem(
                    acc.uid,
                    label,
                    acc.username,
                    acc.totalMoments,
                    acc.photoCount,
                    acc.videoCount,
                    acc.nightMoments,
                    acc.lastMomentMs,
                    daysSince,
                    isGhost
            );
            if (isGhost) {
                ghosts.add(item);
            } else {
                actives.add(item);
            }
            if (acc.nightMoments > 0) {
                owls.add(item);
            }
        }

        // Ghosts: never posted (-1) first, then longest silence descending, then name.
        Collections.sort(ghosts, new Comparator<FriendActivityItem>() {
            @Override
            public int compare(FriendActivityItem a, FriendActivityItem b) {
                boolean aNever = a.totalMoments == 0 || a.daysSinceLast < 0;
                boolean bNever = b.totalMoments == 0 || b.daysSinceLast < 0;
                if (aNever != bNever) {
                    return aNever ? -1 : 1;
                }
                int cmp = Integer.compare(b.daysSinceLast, a.daysSinceLast);
                if (cmp != 0) {
                    return cmp;
                }
                return a.displayName.compareToIgnoreCase(b.displayName);
            }
        });

        // Active: most moments descending, then most recent timestamp.
        Collections.sort(actives, new Comparator<FriendActivityItem>() {
            @Override
            public int compare(FriendActivityItem a, FriendActivityItem b) {
                int cmp = Integer.compare(b.totalMoments, a.totalMoments);
                if (cmp != 0) {
                    return cmp;
                }
                int tCmp = Long.compare(b.lastMomentMs, a.lastMomentMs);
                if (tCmp != 0) {
                    return tCmp;
                }
                return a.displayName.compareToIgnoreCase(b.displayName);
            }
        });

        // Night Owls: most 23:00-04:59 posts descending, then total moments.
        Collections.sort(owls, new Comparator<FriendActivityItem>() {
            @Override
            public int compare(FriendActivityItem a, FriendActivityItem b) {
                int cmp = Integer.compare(b.nightMoments, a.nightMoments);
                if (cmp != 0) {
                    return cmp;
                }
                int tCmp = Integer.compare(b.totalMoments, a.totalMoments);
                if (tCmp != 0) {
                    return tCmp;
                }
                return a.displayName.compareToIgnoreCase(b.displayName);
            }
        });

        return new RadarReport(
                byUid.size(),
                actives.size(),
                ghosts.size(),
                owls.size(),
                thresholdDays,
                indexedCount,
                Collections.unmodifiableList(ghosts),
                Collections.unmodifiableList(actives),
                Collections.unmodifiableList(owls)
        );
    }

    /** Formats a clean shareable plain-text summary for clipboard export. */
    public static String formatTextReport(RadarReport report, boolean vietnamese) {
        if (report == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(vietnamese ? "👻 RADAR BẠN BÈ LOCKET (" : "👻 LOCKET FRIEND RADAR (")
                .append(report.totalFriends)
                .append(vietnamese ? " bạn • mốc ngủ đông " : " friends • ghost >= ")
                .append(report.inactiveThresholdDays)
                .append(vietnamese ? " ngày)\n" : "d)\n");
        sb.append(vietnamese ? "• Tích cực: " : "• Active: ").append(report.activeFriendsCount)
                .append(vietnamese ? " | Ngủ đông: " : " | Ghost: ").append(report.ghostFriendsCount)
                .append(vietnamese ? " | Cú đêm: " : " | Night Owls: ").append(report.nightOwlCount)
                .append("\n");
        if (!report.activeFriends.isEmpty()) {
            sb.append(vietnamese ? "\n🏆 Top tích cực:\n" : "\n🏆 Top Active:\n");
            int cap = Math.min(5, report.activeFriends.size());
            for (int i = 0; i < cap; i++) {
                FriendActivityItem f = report.activeFriends.get(i);
                sb.append("  ").append(i + 1).append(". ").append(f.displayName)
                        .append(" — ").append(f.totalMoments)
                        .append(vietnamese ? " bài\n" : " moments\n");
            }
        }
        if (!report.ghostFriends.isEmpty()) {
            sb.append(vietnamese ? "\n👻 Top ngủ đông:\n" : "\n👻 Top Ghosts:\n");
            int cap = Math.min(8, report.ghostFriends.size());
            for (int i = 0; i < cap; i++) {
                FriendActivityItem f = report.ghostFriends.get(i);
                sb.append("  • ").append(f.displayName).append(" — ");
                if (f.totalMoments == 0 || f.daysSinceLast < 0) {
                    sb.append(vietnamese ? "Chưa đăng bài nào\n" : "0 moments indexed\n");
                } else {
                    sb.append(f.daysSinceLast)
                            .append(vietnamese ? " ngày im ắng\n" : "d silent\n");
                }
            }
        }
        return sb.toString().trim();
    }

    /** Renders a crisp 1080×1080 dark-gold Friend Activity &amp; Ghost Radar summary card. */
    public static Bitmap renderSummaryCard(RadarReport report, boolean vietnamese) {
        final int size = 1080;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        int accent = LocketAccentColorEngine.getActiveAccentArgb();

        // Background gradient
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setShader(new LinearGradient(
                0f, 0f, size, size,
                new int[]{0xFF0E0E11, 0xFF17161B, 0xFF0B0B0D},
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        c.drawRect(0f, 0f, size, size, bgPaint);

        // Smooth feathered radial accent halo
        Paint halo = new Paint(Paint.ANTI_ALIAS_FLAG);
        float hx = size * 0.86f;
        float hy = size * 0.12f;
        halo.setShader(new android.graphics.RadialGradient(
                hx, hy, 340f,
                new int[]{(accent & 0x00FFFFFF) | 0x38000000, (accent & 0x00FFFFFF) | 0x00000000},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        ));
        c.drawCircle(hx, hy, 340f, halo);

        // Header
        Paint titleP = new Paint(Paint.ANTI_ALIAS_FLAG);
        titleP.setColor(Color.WHITE);
        titleP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titleP.setTextSize(54f);
        c.drawText(vietnamese ? "Radar Bạn Bè Locket" : "Locket Friend Radar", 64f, 118f, titleP);

        Paint subP = new Paint(Paint.ANTI_ALIAS_FLAG);
        subP.setColor(0xB3FFFFFF);
        subP.setTextSize(28f);
        String subText = vietnamese
                ? String.format(Locale.US, "%d bạn bè • %d ảnh/video đã quét • Ngưỡng ngủ đông %d ngày",
                        report.totalFriends, report.totalIndexedMoments, report.inactiveThresholdDays)
                : String.format(Locale.US, "%d friends • %d indexed moments • Ghost >= %dd",
                        report.totalFriends, report.totalIndexedMoments, report.inactiveThresholdDays);
        c.drawText(subText, 64f, 164f, subP);

        // 3 KPI Cards
        drawKpiBox(c, 64f, 208f, 304f, 152f, String.valueOf(report.activeFriendsCount),
                vietnamese ? "Tích cực" : "Active", 0xFF22C55E);
        drawKpiBox(c, 388f, 208f, 304f, 152f, String.valueOf(report.ghostFriendsCount),
                vietnamese ? "Ngủ đông" : "Ghosts", 0xFFFF6B6B);
        drawKpiBox(c, 712f, 208f, 304f, 152f, String.valueOf(report.nightOwlCount),
                vietnamese ? "Cú đêm" : "Night Owls", accent);

        // Left Panel: Top Active
        drawListCard(c, 64f, 396f, 462f, 574f,
                vietnamese ? "TOP TÍCH CỰC" : "TOP ACTIVE",
                report.activeFriends, false, vietnamese, 0xFF22C55E);

        // Right Panel: Top Ghosts
        drawListCard(c, 554f, 396f, 462f, 574f,
                vietnamese ? "TOP NGỦ ĐÔNG" : "GHOST FRIENDS",
                report.ghostFriends, true, vietnamese, 0xFFFF6B6B);

        // Footer timestamp
        Paint footP = new Paint(Paint.ANTI_ALIAS_FLAG);
        footP.setColor(0x66FFFFFF);
        footP.setTextSize(24f);
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
        c.drawText("100% Offline Radar • " + ts, 64f, 1026f, footP);

        return bmp;
    }

    private static void drawKpiBox(Canvas c, float x, float y, float w, float h, String val, String label, int color) {
        Paint cardP = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardP.setColor(0xFF1D1D22);
        c.drawRoundRect(new RectF(x, y, x + w, y + h), 28f, 28f, cardP);

        Paint strokeP = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokeP.setStyle(Paint.Style.STROKE);
        strokeP.setStrokeWidth(2f);
        strokeP.setColor((color & 0x00FFFFFF) | 0x55000000);
        c.drawRoundRect(new RectF(x, y, x + w, y + h), 28f, 28f, strokeP);

        Paint valP = new Paint(Paint.ANTI_ALIAS_FLAG);
        valP.setColor(color);
        valP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        valP.setTextSize(58f);
        c.drawText(val, x + 28f, y + 82f, valP);

        Paint lblP = new Paint(Paint.ANTI_ALIAS_FLAG);
        lblP.setColor(0xCCFFFFFF);
        lblP.setTextSize(26f);
        c.drawText(label, x + 28f, y + 126f, lblP);
    }

    private static void drawListCard(
            Canvas c,
            float x,
            float y,
            float w,
            float h,
            String header,
            List<FriendActivityItem> items,
            boolean ghostMode,
            boolean vietnamese,
            int badgeColor
    ) {
        Paint cardP = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardP.setColor(0xFF19191E);
        c.drawRoundRect(new RectF(x, y, x + w, y + h), 28f, 28f, cardP);

        Paint headP = new Paint(Paint.ANTI_ALIAS_FLAG);
        headP.setColor(badgeColor);
        headP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        headP.setTextSize(26f);
        c.drawText(header, x + 28f, y + 54f, headP);

        Paint nameP = new Paint(Paint.ANTI_ALIAS_FLAG);
        nameP.setColor(Color.WHITE);
        nameP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        nameP.setTextSize(28f);

        Paint metaP = new Paint(Paint.ANTI_ALIAS_FLAG);
        metaP.setColor(0x99FFFFFF);
        metaP.setTextSize(23f);

        if (items == null || items.isEmpty()) {
            metaP.setTextSize(26f);
            c.drawText(vietnamese ? "Chưa có dữ liệu" : "No entries yet", x + 28f, y + 124f, metaP);
            return;
        }
        int cap = Math.min(5, items.size());
        float rowY = y + 114f;
        for (int i = 0; i < cap; i++) {
            FriendActivityItem item = items.get(i);
            String name = item.displayName;
            if (name.length() > 18) {
                name = name.substring(0, 17) + "…";
            }
            c.drawText((i + 1) + ". " + name, x + 28f, rowY, nameP);
            String sub;
            if (ghostMode) {
                if (item.totalMoments == 0 || item.daysSinceLast < 0) {
                    sub = vietnamese ? "0 bài trong lịch sử" : "0 moments indexed";
                } else {
                    sub = item.daysSinceLast + (vietnamese ? " ngày chưa đăng" : "d silent");
                }
            } else {
                sub = item.totalMoments + (vietnamese ? " khoảnh khắc" : " moments");
                if (item.nightMoments > 0) {
                    sub += " • " + item.nightMoments + (vietnamese ? " đêm" : " night");
                }
            }
            c.drawText(sub, x + 28f, rowY + 32f, metaP);
            rowY += 90f;
        }
    }

    /** Exports a 1080×1080 PNG summary card directly to {@code DCIM/Locket/}. */
    public static Uri exportSummaryCardToGallery(Context context, RadarReport report, boolean vietnamese) {
        if (context == null || report == null) {
            return null;
        }
        Bitmap bmp = null;
        try {
            bmp = renderSummaryCard(report, vietnamese);
            String fileName = "Locket_Radar_"
                    + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".png";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Uri uri = insertRadarMediaStore(context, fileName, Environment.DIRECTORY_DCIM + "/Locket", bmp);
                if (uri == null) {
                    uri = insertRadarMediaStore(context, fileName, Environment.DIRECTORY_PICTURES + "/Locket", bmp);
                }
                if (uri != null) {
                    LocketPatchesLogger.info("FriendRadar", "Exported Radar PNG -> " + fileName);
                }
                return uri;
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                    && context.checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE")
                    != PackageManager.PERMISSION_GRANTED) {
                LocketPatchesLogger.warn("FriendRadar", "WRITE_EXTERNAL_STORAGE not granted on API " + Build.VERSION.SDK_INT);
                return null;
            }
            File dir = new File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket");
            if (!dir.exists() && !dir.mkdirs()) {
                dir = new File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Locket");
                if (!dir.exists() && !dir.mkdirs()) {
                    return null;
                }
            }
            File outFile = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
            }
            MediaScannerConnection.scanFile(context.getApplicationContext(), new String[]{outFile.getAbsolutePath()},
                    new String[]{"image/png"}, null);
            LocketPatchesLogger.info("FriendRadar", "Exported Radar PNG -> " + outFile.getAbsolutePath());
            return Uri.fromFile(outFile);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("FriendRadar", "Export failed: " + t.getMessage());
            return null;
        } finally {
            if (bmp != null && !bmp.isRecycled()) {
                bmp.recycle();
            }
        }
    }

    private static Uri insertRadarMediaStore(Context context, String fileName, String relPath, Bitmap bmp) {
        try {
            ContentResolver cr = context.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, relPath);
            cv.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) {
                return null;
            }
            try (OutputStream os = cr.openOutputStream(uri)) {
                if (os == null || !bmp.compress(Bitmap.CompressFormat.PNG, 100, os)) {
                    cr.delete(uri, null, null);
                    return null;
                }
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            cr.update(uri, done, null, null);
            return uri;
        } catch (Throwable t) {
            LocketPatchesLogger.debug("FriendRadar", "MediaStore insert failed for " + relPath + ": " + t.getMessage());
            return null;
        }
    }
}
