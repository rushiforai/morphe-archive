package me.toidicakhia.extension.tdtu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.animation.TimeInterpolator;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InterruptedIOException;
import java.lang.reflect.Field;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.SSLHandshakeException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.m3e.M3eBlur;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;
import me.toidicakhia.extension.tdtu.m3e.data.M3eImageLoader;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuScheduleAnalytics;
import me.toidicakhia.extension.tdtu.m3e.qr.M3eQrActionRouter;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eCampusScreen;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eClassicStudentIdCard;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eExamGridRenderer;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eNoticesScreen;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eScheduleGridRenderer;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eScreenKit;
import me.toidicakhia.extension.tdtu.ui.TdtuExtraDialog;

class TdtuM3eLogicTest {

    @BeforeEach
    void setUp() {
        TdtuRuntimeConfig.resetDefaults();
        TdtuPreferences.resetForTest();
        M3eMotion.expressiveMotionEnabled = true;
    }

    @AfterEach
    void tearDown() throws Exception {
        TdtuPreferences.resetForTest();
        TdtuRuntimeConfig.resetDefaults();
        M3eMotion.expressiveMotionEnabled = true;
        drainApiWorkers();
        TdtuM3eSession.resetForTest();
    }

    /**
     * A sign-out queues a cache wipe that can initialize the session from that test's context.
     * Let it finish before the reset, or the next test inherits those preferences.
     */
    private static void drainApiWorkers() throws Exception {
        Field field = TdtuM3eApiClient.class.getDeclaredField("executor");
        field.setAccessible(true);
        java.util.concurrent.ThreadPoolExecutor workers =
                (java.util.concurrent.ThreadPoolExecutor) field.get(TdtuM3eApiClient.getInstance());
        int size = workers.getCorePoolSize();
        // The queue is FIFO: once every worker waits here, everything queued earlier is done.
        java.util.concurrent.CyclicBarrier idle = new java.util.concurrent.CyclicBarrier(size + 1);
        for (int i = 0; i < size; i++) {
            workers.execute(() -> {
                try {
                    idle.await(5, java.util.concurrent.TimeUnit.SECONDS);
                } catch (Exception ignored) {
                    // The test thread reports the broken barrier.
                }
            });
        }
        idle.await(5, java.util.concurrent.TimeUnit.SECONDS);
    }

    private static void assertContrastAtLeast(double minRatio, int fg, int bg, String label) {
        double ratio = M3eColorScheme.contrastRatio(fg, bg);
        assertTrue(
                ratio >= minRatio,
                label + " contrast " + String.format("%.2f", ratio) + ":1 < " + minRatio + ":1"
        );
    }

    @Test
    void wcagContrastPassesAcrossAllFourPalettesInDarkAndLightModes() {
        String[] schemes = {
                M3eColorScheme.SCHEME_DYNAMIC,
                M3eColorScheme.SCHEME_TDTU_EXPRESSIVE,
                M3eColorScheme.SCHEME_BOTANICAL_SAGE,
                M3eColorScheme.SCHEME_SUNSET_IRIS,
        };
        String[] modes = {
                M3eColorScheme.MODE_DARK,
                M3eColorScheme.MODE_LIGHT,
        };

        M3eColorScheme.PaletteDescriptor[] descriptors = M3eColorScheme.getPaletteDescriptors();
        assertEquals(4, descriptors.length);

        for (String schemeId : schemes) {
            for (String mode : modes) {
                boolean expectedDark = M3eColorScheme.MODE_DARK.equals(mode);
                M3eColorScheme s = M3eColorScheme.resolve(null, schemeId, mode, !expectedDark);
                assertEquals(expectedDark, s.isDark, schemeId + "/" + mode);

                String ctx = schemeId + "/" + mode + " ";
                // Body/text pairs >= 4.5:1
                assertContrastAtLeast(4.5, s.onBackground, s.background, ctx + "onBackground/background");
                assertContrastAtLeast(4.5, s.onSurface, s.surface, ctx + "onSurface/surface");
                assertContrastAtLeast(4.5, s.onSurface, s.surfaceContainerHigh, ctx + "onSurface/surfaceContainerHigh");
                assertContrastAtLeast(4.5, s.onSurfaceVariant, s.surface, ctx + "onSurfaceVariant/surface");
                assertContrastAtLeast(4.5, s.onSurfaceVariant, s.surfaceContainer, ctx + "onSurfaceVariant/surfaceContainer");
                assertContrastAtLeast(4.5, s.onPrimary, s.primary, ctx + "onPrimary/primary");
                assertContrastAtLeast(4.5, s.onSecondary, s.secondary, ctx + "onSecondary/secondary");
                assertContrastAtLeast(4.5, s.onTertiary, s.tertiary, ctx + "onTertiary/tertiary");
                assertContrastAtLeast(4.5, s.onError, s.error, ctx + "onError/error");
                assertContrastAtLeast(4.5, s.inverseOnSurface, s.inverseSurface, ctx + "inverseOnSurface/inverseSurface");

                // Container pairs >= 3.0:1 (and verify expressive readability)
                assertContrastAtLeast(3.0, s.onPrimaryContainer, s.primaryContainer, ctx + "onPrimaryContainer/primaryContainer");
                assertContrastAtLeast(3.0, s.onSecondaryContainer, s.secondaryContainer, ctx + "onSecondaryContainer/secondaryContainer");
                assertContrastAtLeast(3.0, s.onTertiaryContainer, s.tertiaryContainer, ctx + "onTertiaryContainer/tertiaryContainer");
                assertContrastAtLeast(3.0, s.onErrorContainer, s.errorContainer, ctx + "onErrorContainer/errorContainer");
            }
        }

        // follow_system mode tracks systemNight flag
        assertTrue(M3eColorScheme.resolve(null, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE,
                M3eColorScheme.MODE_FOLLOW_SYSTEM, true).isDark);
        assertFalse(M3eColorScheme.resolve(null, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE,
                M3eColorScheme.MODE_FOLLOW_SYSTEM, false).isDark);

        // ensureContrast guarantees target ratio even on identical fg/bg
        int adjusted = M3eColorScheme.ensureContrast(0xFF777777, 0xFF777777, 4.5);
        assertContrastAtLeast(4.5, adjusted, 0xFF777777, "ensureContrast(midgray/midgray)");

        assertEquals(0x80112233, M3eColorScheme.withAlpha(0xFF112233, 0x80));
        assertEquals(0xFFFFFFFF, M3eColorScheme.blendArgb(0xFF000000, 0xFFFFFFFF, 1f));
        assertEquals(0xFF000000, M3eColorScheme.blendArgb(0xFF000000, 0xFFFFFFFF, 0f));
    }

    @Test
    void motionSpringsConvergeCleanlyAndRespectDampingCharacteristics() {
        List<TimeInterpolator> springs = Arrays.asList(
                M3eMotion.defaultSpatial(),
                M3eMotion.fastSpatial(),
                M3eMotion.slowSpatial(),
                M3eMotion.defaultEffects(),
                M3eMotion.bouncyFab(),
                M3eMotion.createSpringInterpolator(1.35f, 900f)
        );

        for (TimeInterpolator spring : springs) {
            assertEquals(0f, spring.getInterpolation(0f), 1e-5f);
            assertEquals(1f, spring.getInterpolation(1f), 1e-5f);
            assertEquals(0f, spring.getInterpolation(-0.2f), 1e-5f);
            assertEquals(1f, spring.getInterpolation(1.2f), 1e-5f);

            float nearEnd = spring.getInterpolation(0.95f);
            assertTrue(Math.abs(nearEnd - 1f) < 0.10f, "Spring must converge near 1.0 at t=0.95, got " + nearEnd);
        }

        // Bouncy underdamped spring overshoots slightly past 1.0
        TimeInterpolator bouncy = M3eMotion.bouncyFab();
        float maxBouncy = 0f;
        for (int i = 0; i <= 100; i++) {
            maxBouncy = Math.max(maxBouncy, bouncy.getInterpolation(i / 100f));
        }
        assertTrue(maxBouncy > 1.02f && maxBouncy < 1.25f, "Expected moderate overshoot, got " + maxBouncy);

        // Critically damped effects spring stays monotonic within [0, 1]
        TimeInterpolator effects = M3eMotion.defaultEffects();
        float prev = 0f;
        for (int i = 1; i <= 100; i++) {
            float cur = effects.getInterpolation(i / 100f);
            assertTrue(cur >= prev - 1e-4f, "Critically damped spring must be monotonic");
            assertTrue(cur <= 1.0001f, "Critically damped spring must not overshoot");
            prev = cur;
        }

        M3eMotion.expressiveMotionEnabled = false;
        assertFalse(M3eMotion.areAnimationsEnabled());
    }

    @Test
    void code128BEncoderSatisfiesQuietZoneLengthAndDeterminismInvariants() {
        assertEquals(0, M3eComponents.ExpressiveBarcodeView.encodeCode128B(null).length);
        assertEquals(0, M3eComponents.ExpressiveBarcodeView.encodeCode128B("").length);
        assertEquals(0, M3eComponents.ExpressiveBarcodeView.encodeCode128B("\u0007\u2603").length);

        String id = "523H0001";
        boolean[] bits = M3eComponents.ExpressiveBarcodeView.encodeCode128B(id);
        // 10 quiet left + Start B (11) + N chars (11*N) + checksum (11) + Stop (13) + 10 quiet right
        int expectedModules = 20 + 11 * (id.length() + 2) + 13;
        assertEquals(expectedModules, bits.length);

        for (int i = 0; i < 10; i++) {
            assertFalse(bits[i], "Left quiet zone must be white at index " + i);
            assertFalse(bits[bits.length - 1 - i], "Right quiet zone must be white at end-" + i);
        }

        // First bar immediately follows left quiet zone (Start B starts with dark bar of width 2).
        assertTrue(bits[10]);
        assertTrue(bits[11]);

        int darkCount = 0;
        for (boolean b : bits) {
            if (b) {
                darkCount++;
            }
        }
        assertTrue(darkCount > 0 && darkCount < bits.length - 20);

        // Deterministic & distinct per input
        boolean[] repeat = M3eComponents.ExpressiveBarcodeView.encodeCode128B(id);
        assertTrue(Arrays.equals(bits, repeat));
        boolean[] other = M3eComponents.ExpressiveBarcodeView.encodeCode128B("523H0002");
        assertFalse(Arrays.equals(bits, other));

        // Full printable ASCII boundaries encode cleanly
        assertTrue(M3eComponents.ExpressiveBarcodeView.encodeCode128B(" ~09azAZ").length > 20);
    }

    private static void assertFinderPattern(boolean[][] m, int top, int left) {
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 7; c++) {
                boolean border = r == 0 || r == 6 || c == 0 || c == 6;
                boolean center = r >= 2 && r <= 4 && c >= 2 && c <= 4;
                boolean expectedDark = border || center;
                assertEquals(expectedDark, m[top + r][left + c],
                        "Finder mismatch at (" + (top + r) + "," + (left + c) + ")");
            }
        }
    }

    @Test
    void qrEncoderSatisfiesVersionSizeFinderSeparatorTimingAndDarkModuleInvariants() {
        assertEquals(0, M3eComponents.ExpressiveQrView.encodeQrMatrix(null).length);
        assertEquals(0, M3eComponents.ExpressiveQrView.encodeQrMatrix("").length);

        String[] payloads = {
                "523H0001",
                "TDTU|523H0001|2026-12-20|CHECKIN",
                "https://student.tdtu.edu.vn/qr?id=523H0001&token=abcdefghijklmnopqrstuvwx0123456789"
                        + "&sig=zyxwvutsrqponmlkjihgfedcba9876543210",
        };

        for (String payload : payloads) {
            boolean[][] m = M3eComponents.ExpressiveQrView.encodeQrMatrix(payload, true);
            int size = m.length;
            assertTrue(size >= 21 && size <= 57, "QR size out of V1..V10 range: " + size);
            assertEquals(0, (size - 17) % 4, "QR size must satisfy 17 + 4*version");
            for (boolean[] row : m) {
                assertEquals(size, row.length, "QR matrix must be square");
            }

            // Three 7x7 finder patterns
            assertFinderPattern(m, 0, 0);
            assertFinderPattern(m, 0, size - 7);
            assertFinderPattern(m, size - 7, 0);

            // Light separators bordering all three finders
            for (int i = 0; i < 8; i++) {
                assertFalse(m[7][i], "Top-left horizontal separator");
                assertFalse(m[i][7], "Top-left vertical separator");
                assertFalse(m[7][size - 1 - i], "Top-right horizontal separator");
                assertFalse(m[i][size - 8], "Top-right vertical separator");
                assertFalse(m[size - 8][i], "Bottom-left horizontal separator");
                assertFalse(m[size - 1 - i][7], "Bottom-left vertical separator");
            }

            // Timing patterns along row 6 and column 6
            for (int i = 8; i < size - 8; i++) {
                boolean expected = (i % 2 == 0);
                assertEquals(expected, m[6][i], "Row 6 timing pattern at col " + i);
                assertEquals(expected, m[i][6], "Col 6 timing pattern at row " + i);
            }

            // Fixed dark module
            assertTrue(m[size - 8][8], "Fixed dark module at (size-8, 8)");
        }

        // Deterministic output and fallback to ECC-L on large payload (250 bytes)
        StringBuilder longSb = new StringBuilder();
        for (int i = 0; i < 25; i++) {
            longSb.append("0123456789");
        }
        boolean[][] large = M3eComponents.ExpressiveQrView.encodeQrMatrix(longSb.toString(), true);
        assertEquals(57, large.length); // Version 10 ECC-L fallback
    }

    @Test
    void modelsParseTimetableWeeksAndFindCurrentNextAndUpcomingClassDays() {
        String weeksJson = "["
                + "{\"ThuTuTheoNamHoc\":1,\"NgayBatDau\":\"2026-12-14T00:00:00\",\"NgayKetThuc\":\"2026-12-20T00:00:00\",\"HocKy\":\"1\",\"NamHoc\":\"2026-2027\"},"
                + "{\"ThuTuTheoNamHoc\":2,\"NgayBatDau\":\"2026-12-21T00:00:00\",\"NgayKetThuc\":\"2026-12-27T00:00:00\",\"HocKy\":\"1\",\"NamHoc\":\"2026-2027\"}"
                + "]";
        List<TdtuM3eModels.WeekData> weeks = TdtuM3eModels.parseWeeks(weeksJson);
        assertEquals(2, weeks.size());
        assertEquals(0, TdtuM3eModels.findWeekIndexForDate(weeks, "2026-12-19"));
        assertEquals(1, TdtuM3eModels.findWeekIndexForDate(weeks, "2026-12-22"));
        assertEquals(-1, TdtuM3eModels.findWeekIndexForDate(weeks, "2027-01-01"));

        String timetableJson = "{"
                + "\"lstThoiKhoaBieuColor\":[{\"ScheduldeType\":\"LT\",\"ColorCode\":\"#1A6DFF\"},{\"ScheduldeType\":\"Bu\",\"ColorCode\":\"FF6D5A\"}],"
                + "\"lstThoiKhoaBieu\":["
                + "  {\"MaMH\":\"503045\",\"TenMonHoc\":\"Software Engineering\",\"Nhom\":\"01\",\"Phong\":\"C301\",\"Thu\":7,\"TietBatDau\":1,\"SoTiet\":3,\"Tuan\":\"1-\",\"ScheduldeType\":\"LT\"},"
                + "  {\"MaMH\":\"503046\",\"TenMonHoc\":\"Operating Systems\",\"Nhom\":\"02\",\"Phong\":\"A204\",\"Thu\":7,\"TietBatDau\":7,\"SoTiet\":2,\"Tuan\":\"1-\",\"ScheduldeType\":\"Bu\",\"TrangThai\":\"Bù\"},"
                + "  {\"MaMH\":\"503047\",\"TenMonHoc\":\"Networks\",\"Nhom\":\"01\",\"Phong\":\"B101\",\"Thu\":3,\"TietBatDau\":4,\"SoTiet\":2,\"Tuan\":\"-2\",\"ScheduldeType\":\"LT\"},"
                + "  {\"MaMH\":\"503048\",\"TenMonHoc\":\"Cancelled Lab\",\"Nhom\":\"01\",\"Phong\":\"B102\",\"Thu\":7,\"TietBatDau\":10,\"SoTiet\":2,\"Tuan\":\"1-\",\"BaoVang\":\"1\"}"
                + "]"
                + "}";
        List<TdtuM3eModels.ScheduleClassItem> classes = TdtuM3eModels.parseTimetableClasses(timetableJson);
        assertEquals(4, classes.size());
        assertEquals("#1A6DFF", classes.get(0).colorHex);
        assertEquals("#FF6D5A", classes.get(1).colorHex);
        assertEquals("makeup", classes.get(1).status);
        assertEquals("absent", classes.get(3).status);

        TdtuM3eModels.TimetableBundle bundle = new TdtuM3eModels.TimetableBundle(
                Collections.singletonList(new TdtuM3eModels.TermData("20261", "2026", "HK1 2026-2027", true)),
                weeks,
                classes,
                new TdtuM3eModels.TermData("20261", "2026", "HK1 2026-2027", true),
                0
        );

        // Saturday 2026-12-19 is Thu=7 in Week 1
        List<TdtuM3eModels.ScheduleClassItem> satClasses = TdtuM3eModels.expandClassesForDate(bundle, "2026-12-19");
        assertEquals(3, satClasses.size());
        assertEquals("503045", satClasses.get(0).courseCode);
        assertEquals("503046", satClasses.get(1).courseCode);

        Map<Integer, List<TdtuM3eModels.ScheduleClassItem>> week1Map =
                TdtuM3eModels.expandClassesForWeek(bundle, weeks.get(0));
        assertEquals(7, week1Map.size());
        for (int thu = 2; thu <= 8; thu++) {
            assertTrue(week1Map.containsKey(thu));
        }
        assertEquals(3, week1Map.get(7).size());
        assertEquals(0, week1Map.get(3).size());

        // From Sunday 2026-12-20, next active class day is Tuesday 2026-12-22 (Thu=3 in Week 2)
        TdtuM3eModels.NextClassDay nextDay = TdtuM3eModels.findNextScheduledClassDay(bundle, "2026-12-20", 14);
        assertNotNull(nextDay);
        assertEquals("2026-12-22", nextDay.dateIso);
        assertEquals(1, nextDay.classes.size());
        assertEquals("503047", nextDay.classes.get(0).courseCode);

        // findCurrentOrNextClass: during P1-3 (06:50-09:20 -> 410..560)
        TdtuM3eModels.ActiveClassState during = TdtuM3eModels.findCurrentOrNextClass(satClasses, 8 * 60);
        assertNotNull(during.current);
        assertEquals("503045", during.current.courseCode);
        assertNotNull(during.next);
        assertEquals("503046", during.next.courseCode);
        assertTrue(during.progress > 0f && during.progress < 1f);
        assertEquals(80, during.minutesUntilOrRemaining);

        // Before first class
        TdtuM3eModels.ActiveClassState before = TdtuM3eModels.findCurrentOrNextClass(satClasses, 6 * 60 + 20);
        assertNull(before.current);
        assertNotNull(before.next);
        assertEquals("503045", before.next.courseCode);
        assertEquals(30, before.minutesUntilOrRemaining);

        // After all non-absent classes (absent class at P10-11 must be ignored)
        TdtuM3eModels.ActiveClassState after = TdtuM3eModels.findCurrentOrNextClass(satClasses, 18 * 60);
        assertNull(after.current);
        assertNull(after.next);
        assertEquals(1f, after.progress, 1e-4f);
    }

    @Test
    void modelsParseExamsTuitionDrlNoticesAndProfileSafely() {
        // Exams: rejects 0001-01-01 sentinel date and sorts ascending by date/time
        String examsJson = "{\"lstLichThi\":["
                + "{\"STT\":\"2\",\"MonHocID\":\"503046\",\"TenMonHoc\":\"OS\",\"NgayThi\":\"2026-12-28T00:00:00\",\"GioThi\":\"07:30\",\"ThoiLuong\":90,\"Phong\":\"C402\",\"LoaiKyThiStr\":\"Cuối kỳ\"},"
                + "{\"STT\":\"1\",\"MonHocID\":\"503045\",\"TenMonHoc\":\"SE\",\"NgayThi\":\"0001-01-01T00:00:00\",\"GioThi\":\"09:00\",\"ThoiLuong\":60,\"Phong\":\"A101\"},"
                + "{\"STT\":\"3\",\"MonHocID\":\"503047\",\"TenMonHoc\":\"DB\",\"NgayThi\":\"2026-12-22T00:00:00\",\"GioThi\":\"13:00\",\"ThoiLuong\":60,\"Phong\":\"B202\"}"
                + "]}";
        List<TdtuM3eModels.ExamItem> exams = TdtuM3eModels.parseExams(examsJson, "2026-12-20");
        assertEquals(3, exams.size());
        // Valid dates stay ordered ascending; sentinel 0001-01-01 yields empty dateIso, Integer.MIN_VALUE, and sorts last
        assertEquals("2026-12-22", exams.get(0).dateIso);
        assertEquals(2, exams.get(0).daysFromToday);
        assertEquals("14:00", exams.get(0).endTime);
        assertEquals("2026-12-28", exams.get(1).dateIso);
        assertEquals(8, exams.get(1).daysFromToday);
        assertEquals("09:00", exams.get(1).endTime);
        assertEquals("", exams.get(2).dateIso);
        assertEquals(Integer.MIN_VALUE, exams.get(2).daysFromToday);

        // Tuition summary, details, payments, and ledger
        TdtuM3eModels.TuitionSummaryData tuition = TdtuM3eModels.parseTuitionSummary(
                "20261",
                "{\"lstStudentTuition\":[{\"TongTien\":15000000,\"DaThanhToan\":10000000,\"ConLai\":5000000,\"MienGiam\":0,\"TongTinChi\":18,\"TrangThaiThanhToan\":\"Chưa hoàn tất\"}]}"
        );
        assertNotNull(tuition);
        assertEquals(15000000d, tuition.totalFee, 0.1d);
        assertEquals(10000000d, tuition.paidAmount, 0.1d);
        assertEquals(5000000d, tuition.remainingAmount, 0.1d);
        assertEquals(18d, tuition.credits, 0.1d);

        List<TdtuM3eModels.TuitionDetailItem> details = TdtuM3eModels.parseTuitionDetails(
                "{\"lstChiTietHocPhi\":[{\"MaMH\":\"503045\",\"TenMH\":\"SE\",\"SoTinChi\":3,\"StrThanhTien\":\"2,400,000\"}]}"
        );
        assertEquals(1, details.size());
        assertEquals(2400000d, details.get(0).amount, 0.1d);

        List<TdtuM3eModels.PaymentReceiptItem> receipts = TdtuM3eModels.parsePaymentReceipts(
                "{\"lstChiTietThanhToan\":[{\"StrPaidDate\":\"10/10/2026\",\"StrTotalCost\":\"10000000\",\"HinhThucThanhToan\":\"QR Pay\",\"TrangThaiThanhToan\":\"Thành công\"}]}"
        );
        assertEquals(1, receipts.size());
        assertEquals("QR Pay", receipts.get(0).method);

        List<TdtuM3eModels.AccountTxItem> ledger = TdtuM3eModels.parseAccountLedger(
                "{\"lstTPBienDongTaiKhoan\":[{\"ID\":\"1\",\"LoaiGiaoDich\":\"Nạp\",\"SoTien\":500000,\"SoDuTK\":550000,\"NoiDung\":\"Top up\"}]}"
        );
        assertEquals(1, ledger.size());
        assertEquals(550000d, ledger.get(0).balance, 0.1d);

        // DRL terms and bundle
        List<TdtuM3eModels.DrlTermData> drlTerms = TdtuM3eModels.parseDrlTerms(
                "{\"listHocKy\":[{\"NHHK\":\"20261\",\"TenDayDu\":\"Học kỳ 1 2026-2027\",\"TenDayDuEn\":\"Semester 1 2026-2027\"}]}"
        );
        assertEquals(1, drlTerms.size());
        assertEquals("Học kỳ 1 2026-2027", drlTerms.get(0).displayLabel(true));
        assertEquals("Semester 1 2026-2027", drlTerms.get(0).displayLabel(false));

        TdtuM3eModels.DrlBundle drl = TdtuM3eModels.parseDrlBundle(
                drlTerms,
                drlTerms.get(0),
                "{\"listKetQua\":[{\"DiemRenLuyen\":88,\"XepLoai\":\"Tốt\"}],\"listMucSuKien\":[{\"MucID\":\"1\",\"Muc\":\"Học tập\",\"DiemCong\":20,\"DiemTru\":0,\"TongDiem\":20}]}",
                "{\"listSuKien\":[{\"SuKienID\":\"10\",\"MaSuKien\":\"EV1\",\"TenSuKien\":\"Tech Talk\",\"MucID\":\"1\",\"DiemCong\":5,\"KetQua\":\"Đạt\"}]}"
        );
        assertEquals(88d, drl.totalScore, 0.1d);
        assertEquals("Tốt", drl.rating);
        assertEquals(1, drl.categories.size());
        assertEquals(1, drl.activities.size());

        // Notices unread state + withRead immutability
        List<TdtuM3eModels.NoticeItem> notices = TdtuM3eModels.parseNotices(
                "{\"data\":[{\"notificationId\":\"N1\",\"TieuDe\":\"Exam Schedule\",\"IsDaXem\":false,\"IsQuanTrong\":true,\"TenChuDe\":\"PĐT\"}]}",
                false,
                true
        );
        assertEquals(1, notices.size());
        assertTrue(notices.get(0).isUnread);
        assertTrue(notices.get(0).isImportant);
        assertFalse(notices.get(0).withRead().isUnread);

        // Student profile initials & dual major flag
        TdtuM3eModels.StudentProfileData profile = TdtuM3eModels.parseStudentProfile(
                "{\"MSSV\":\"523H0001\",\"HoTen\":\"Nguyễn Văn An\",\"Lop\":\"23050101\",\"LopCN2_Nganh\":\"Data Science\"}"
        );
        assertTrue(profile.hasDualMajor());
        assertNotEquals("", profile.initials);
    }

    @Test
    void preferencesPersistM3eSettingsAndRespectBuildDefaultsAndReset() {
        assertEquals(1 << 16, TdtuRuntimeConfig.BIT_M3E_UI);
        assertTrue(TdtuPreferences.M3E_ENABLED.defaultValue());
        assertEquals("TDTU Expressive", TdtuExtraDialog.formatM3eColorSchemeLabel("tdtu_expressive"));
        assertEquals("Dynamic", TdtuExtraDialog.formatM3eColorSchemeLabel("dynamic"));
        assertEquals("Botanical Sage", TdtuExtraDialog.formatM3eColorSchemeLabel("botanical_sage"));
        assertEquals("Sunset Iris", TdtuExtraDialog.formatM3eColorSchemeLabel("sunset_iris"));
        assertEquals("Follow system", TdtuExtraDialog.formatM3eThemeModeLabel("follow_system"));
        assertEquals("Dark", TdtuExtraDialog.formatM3eThemeModeLabel("dark"));
        assertEquals("Light", TdtuExtraDialog.formatM3eThemeModeLabel("light"));

        // Bake custom patch-time build defaults (including startInExpressiveUi = false)
        TdtuRuntimeConfig.m3eUiEnabled = true;
        TdtuRuntimeConfig.m3eColorScheme = "botanical_sage";
        TdtuRuntimeConfig.m3eThemeMode = "dark";
        TdtuRuntimeConfig.m3eExpressiveMotion = false;
        TdtuRuntimeConfig.m3eStartInExpressiveUi = false;
        TdtuRuntimeConfig.m3eLanguage = "vi";
        TdtuRuntimeConfig.captureBuildDefaults();

        // Empty prefs inherit build defaults (unset pref_m3e_enabled must preserve startInExpressiveUi = false)
        TdtuPreferencesAndTriggerTest.FakeSharedPreferences prefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        prefs.edit().putString("today_schedule_date", "2026-12-20").apply();
        TdtuPreferences.initForTest(prefs);

        assertTrue(TdtuRuntimeConfig.m3eUiEnabled);
        assertFalse(TdtuRuntimeConfig.m3eStartInExpressiveUi);
        assertEquals("botanical_sage", TdtuRuntimeConfig.m3eColorScheme);
        assertEquals("dark", TdtuRuntimeConfig.m3eThemeMode);
        assertFalse(TdtuRuntimeConfig.m3eExpressiveMotion);
        assertEquals("vi", TdtuRuntimeConfig.m3eLanguage);

        // User overrides win over build defaults
        prefs.edit()
                .putBoolean(TdtuPreferences.M3E_ENABLED.key(), true)
                .putString(TdtuPreferences.M3E_COLOR_SCHEME.key(), "sunset_iris")
                .putString(TdtuPreferences.M3E_THEME_MODE.key(), "light")
                .putString(TdtuPreferences.M3E_LANGUAGE.key(), "en")
                .putBoolean(TdtuPreferences.M3E_EXPRESSIVE_MOTION.key(), true)
                .apply();
        TdtuPreferences.syncToRuntimeConfig();

        assertTrue(TdtuRuntimeConfig.m3eStartInExpressiveUi);
        assertEquals("sunset_iris", TdtuRuntimeConfig.m3eColorScheme);
        assertEquals("light", TdtuRuntimeConfig.m3eThemeMode);
        assertEquals("en", TdtuPreferences.M3E_LANGUAGE.get());
        assertEquals("en", TdtuRuntimeConfig.m3eLanguage);
        assertTrue(TdtuRuntimeConfig.m3eExpressiveMotion);

        // Invalid choices safely fall back to build defaults
        prefs.edit()
                .putString(TdtuPreferences.M3E_COLOR_SCHEME.key(), "invalid_palette")
                .putString(TdtuPreferences.M3E_THEME_MODE.key(), "sepia")
                .putString(TdtuPreferences.M3E_LANGUAGE.key(), "fr")
                .apply();
        TdtuPreferences.syncToRuntimeConfig();
        assertEquals("botanical_sage", TdtuRuntimeConfig.m3eColorScheme);
        assertEquals("dark", TdtuRuntimeConfig.m3eThemeMode);
        assertEquals("vi", TdtuRuntimeConfig.m3eLanguage);

        // resetToBuildDefaults clears pref_m3e_* keys and preserves schedule cache
        TdtuPreferences.resetToBuildDefaults(null);
        assertFalse(TdtuRuntimeConfig.m3eStartInExpressiveUi);
        assertEquals("botanical_sage", TdtuRuntimeConfig.m3eColorScheme);
        assertEquals("dark", TdtuRuntimeConfig.m3eThemeMode);
        assertFalse(TdtuRuntimeConfig.m3eExpressiveMotion);
        assertEquals("vi", TdtuRuntimeConfig.m3eLanguage);
        assertFalse(prefs.contains(TdtuPreferences.M3E_ENABLED.key()));
        assertFalse(prefs.contains(TdtuPreferences.M3E_COLOR_SCHEME.key()));
        assertFalse(prefs.contains(TdtuPreferences.M3E_THEME_MODE.key()));
        assertFalse(prefs.contains(TdtuPreferences.M3E_LANGUAGE.key()));
        assertFalse(prefs.contains(TdtuPreferences.M3E_EXPRESSIVE_MOTION.key()));
        assertEquals("2026-12-20", prefs.getString("today_schedule_date", null));
    }

    @Test
    void prefsHookMirrorsLoggedInM3eSessionAuthKeysIntoGetAllOnlyWhenEnabled() {
        TdtuM3eSession.initForTest("sample-token-123", "dev-01", "523H0001", "Student", "s@tdtu.edu.vn");

        // Disabled -> untouched
        TdtuRuntimeConfig.m3eUiEnabled = false;
        HashMap<String, Object> offMap = new HashMap<>();
        TdtuPrefsHook.onGetAll("flutter.", offMap);
        assertFalse(offMap.containsKey("flutter.token"));
        assertFalse(offMap.containsKey("flutter.id_token"));

        // Enabled -> mirrors absent auth keys without overwriting non-empty existing values
        TdtuRuntimeConfig.m3eUiEnabled = true;
        HashMap<String, Object> onMap = new HashMap<>();
        onMap.put("flutter.id_token", "existing-flutter-token");
        TdtuPrefsHook.onGetAll("flutter.", onMap);
        assertEquals("sample-token-123", onMap.get("flutter.token"));
        assertEquals("existing-flutter-token", onMap.get("flutter.id_token"));
        assertEquals("sample-token-123", onMap.get("flutter.Token"));
        assertEquals("dev-01", onMap.get("flutter.DeviceID"));
        assertEquals("dev-01", onMap.get("flutter.deviceid"));
        assertEquals("523H0001", onMap.get("flutter.username"));

        // Unrelated prefix -> untouched
        HashMap<String, Object> otherMap = new HashMap<>();
        TdtuPrefsHook.onGetAll("other.", otherMap);
        assertTrue(otherMap.isEmpty());

        // Non-auth flutter prefix -> untouched
        HashMap<String, Object> langMap = new HashMap<>();
        TdtuPrefsHook.onGetAll("flutter.lang_", langMap);
        assertTrue(langMap.isEmpty());

        // Empty and null prefixes still mirror absent keys, while preserving explicit "" / whitespace and filling null
        HashMap<String, Object> blankMap = new HashMap<>();
        blankMap.put("flutter.token", "");
        blankMap.put("flutter.id_token", "   ");
        blankMap.put("flutter.Token", null);
        TdtuPrefsHook.onGetAll("", blankMap);
        assertEquals("", blankMap.get("flutter.token"));
        assertEquals("   ", blankMap.get("flutter.id_token"));
        assertEquals("sample-token-123", blankMap.get("flutter.Token"));
        assertEquals("dev-01", blankMap.get("flutter.DeviceID"));

        HashMap<String, Object> nullPrefixMap = new HashMap<>();
        nullPrefixMap.put("flutter.token", "");
        TdtuPrefsHook.onGetAll(null, nullPrefixMap);
        assertEquals("", nullPrefixMap.get("flutter.token"));
        assertEquals("sample-token-123", nullPrefixMap.get("flutter.Token"));

        // Missing stored deviceId (no fallback ANDROID_ID mirror)
        TdtuM3eSession.initForTest("tok-no-dev", "", "523H0001", "Student", "s@tdtu.edu.vn");
        assertFalse(TdtuM3eSession.hasStoredDeviceId());
        HashMap<String, Object> noDevMap = new HashMap<>();
        TdtuPrefsHook.onGetAll("flutter.", noDevMap);
        assertEquals("tok-no-dev", noDevMap.get("flutter.token"));
        assertFalse(noDevMap.containsKey("flutter.DeviceID"));
        assertFalse(noDevMap.containsKey("flutter.deviceid"));

        // Logged-out session -> no-op
        TdtuM3eSession.resetForTest();
        HashMap<String, Object> loggedOutMap = new HashMap<>();
        TdtuPrefsHook.onGetAll("flutter.", loggedOutMap);
        assertFalse(loggedOutMap.containsKey("flutter.token"));
        assertFalse(loggedOutMap.containsKey("flutter.username"));
    }

    @Test
    void prefsHookOnSetStringClearsAndUpdatesM3eSessionImmediatelyWithoutStaleReRead() {
        TdtuRuntimeConfig.m3eUiEnabled = true;
        TdtuM3eSession.initForTest("stale-token", "dev-01", "523H0001", "Alice", "alice@tdtu.edu.vn");
        assertTrue(TdtuM3eSession.isLoggedInFast());

        // Blank token clears session immediately and prevents getAll from re-injecting the stale token
        TdtuPrefsHook.onSetString("flutter.token", "");
        assertFalse(TdtuM3eSession.isLoggedInFast());
        assertNull(TdtuM3eSession.getToken());
        HashMap<String, Object> afterLogoutMap = new HashMap<>();
        TdtuPrefsHook.onGetAll("flutter.", afterLogoutMap);
        assertFalse(afterLogoutMap.containsKey("flutter.token"));
        assertFalse(afterLogoutMap.containsKey("flutter.Token"));

        // Non-blank token updates cached token immediately
        TdtuPrefsHook.onSetString("flutter.token", "fresh-token-xyz");
        assertTrue(TdtuM3eSession.isLoggedInFast());
        assertEquals("fresh-token-xyz", TdtuM3eSession.getToken());
        HashMap<String, Object> afterLoginMap = new HashMap<>();
        TdtuPrefsHook.onGetAll("flutter.", afterLoginMap);
        assertEquals("fresh-token-xyz", afterLoginMap.get("flutter.token"));
    }

    @Test
    void sessionUsernameKeysIncludeFlutterMssvAndAccountSwitchClearsStaleIdentity() throws Exception {
        Field usernameKeysField = TdtuM3eSession.class.getDeclaredField("USERNAME_KEYS");
        usernameKeysField.setAccessible(true);
        String[] usernameKeys = (String[]) usernameKeysField.get(null);
        assertNotNull(usernameKeys);
        List<String> keys = Arrays.asList(usernameKeys);
        assertTrue(keys.contains("flutter.Mssv"), "clearSession must remove flutter.Mssv");
        assertTrue(keys.contains("flutter.mssv"));
        assertTrue(keys.contains("flutter.MSSV"));
        assertTrue(keys.contains("flutter.username"));

        // Account switch without fullName/email clears prior user's identity
        TdtuM3eSession.initForTest("token-a", "dev-1", "523H0001", "Alice Nguyen", "alice@tdtu.edu.vn");
        TdtuM3eSession.saveLoginSession(null, "token-b", "523H0002", "", "", "dev-2");
        assertEquals("523H0002", TdtuM3eSession.getUsername());
        assertEquals("", TdtuM3eSession.getFullName());
        assertEquals("", TdtuM3eSession.getEmail());
        assertEquals("token-b", TdtuM3eSession.getToken());

        // Switching back with explicit empty strings via onExternalAuthKeyChanged also clears identity
        TdtuM3eSession.initForTest("token-b", "dev-2", "523H0002", "Bob Tran", "bob@tdtu.edu.vn");
        TdtuM3eSession.onExternalAuthKeyChanged("flutter.token", "token-c");
        assertEquals("", TdtuM3eSession.getFullName());
        assertEquals("", TdtuM3eSession.getEmail());
    }

    @Test
    void expandClassesForDateMatchesTodayScheduleEnginePrecedenceAndDedup() {
        String termsJson = "{"
                + "\"terms\":[{\"Year\":\"2026-2027\",\"DisplayName\":\"HK1/2026-2027\",\"TermID\":\"20261\"}],"
                + "\"lstTuanHoc\":["
                + "  {\"ThuTuTheoNamHoc\":1,\"NgayBatDau\":\"2026-12-14T00:00:00\",\"NgayKetThuc\":\"2026-12-20T00:00:00\",\"HocKy\":\"1\",\"NamHoc\":\"2026-2027\"},"
                + "  {\"ThuTuTheoNamHoc\":2,\"NgayBatDau\":\"2026-12-21T00:00:00\",\"NgayKetThuc\":\"2026-12-27T00:00:00\",\"HocKy\":\"1\",\"NamHoc\":\"2026-2027\"}"
                + "]"
                + "}";
        // 2026-12-22 is Tuesday (Thu=3) in week index 1 (Week 2)
        // - 503101 has active Tuan="-2" AND BeginDate pointing to Week 1 Monday -> BOTH engines MUST treat as recurring and MATCH!
        // - 503102 appears twice with same courseCode|startPeriod|periodCount|room -> BOTH engines dedup to 1!
        // - 503103 has Tuan="--" (no active chars) AND BeginDateStr="22/12/2026" -> BOTH engines fall back to explicitDate and MATCH!
        // - 503104 has active Tuan="1-" (Week 1 only) AND BeginDate="2026-12-22" -> BOTH engines MUST NOT match Week 2!
        String timetableJson = "{"
                + "\"lstThoiKhoaBieu\":["
                + "  {\"MaMH\":\"503101\",\"TenMonHoc\":\"Recurring First-Date\",\"Phong\":\"C101\",\"Thu\":3,\"TietBatDau\":1,\"SoTiet\":3,\"Tuan\":\"-2\",\"BeginDate\":\"2026-12-15T00:00:00\",\"ScheduldeType\":\"LT\"},"
                + "  {\"MaMH\":\"503102\",\"TenMonHoc\":\"Dup Check\",\"Phong\":\"A202\",\"Thu\":3,\"TietBatDau\":4,\"SoTiet\":2,\"Tuan\":\"12\",\"BeginDate\":\"0001-01-01T00:00:00\",\"Nhom\":\"01\",\"ScheduldeType\":\"LT\"},"
                + "  {\"MaMH\":\"503102\",\"TenMonHoc\":\"Dup Check\",\"Phong\":\"A202\",\"Thu\":3,\"TietBatDau\":4,\"SoTiet\":2,\"Tuan\":\"12\",\"BeginDate\":\"0001-01-01T00:00:00\",\"Nhom\":\"02\",\"ScheduldeType\":\"TH\"},"
                + "  {\"MaMH\":\"503103\",\"TenMonHoc\":\"Makeup Explicit\",\"Phong\":\"F301\",\"Thu\":6,\"TietBatDau\":7,\"SoTiet\":2,\"Tuan\":\"--\",\"BeginDateStr\":\"22/12/2026\",\"ScheduldeType\":\"GV dạy bù\"},"
                + "  {\"MaMH\":\"503104\",\"TenMonHoc\":\"Inactive Week Explicit\",\"Phong\":\"B105\",\"Thu\":3,\"TietBatDau\":10,\"SoTiet\":2,\"Tuan\":\"1-\",\"BeginDate\":\"2026-12-22T00:00:00\",\"ScheduldeType\":\"LT\"}"
                + "]"
                + "}";

        List<TdtuM3eModels.WeekData> weeks = TdtuM3eModels.parseWeeks(termsJson);
        List<TdtuM3eModels.ScheduleClassItem> modelItems = TdtuM3eModels.parseTimetableClasses(timetableJson);
        TdtuM3eModels.TimetableBundle bundle = new TdtuM3eModels.TimetableBundle(
                Collections.singletonList(new TdtuM3eModels.TermData("20261", "2026-2027", "HK1/2026-2027", true)),
                weeks,
                modelItems,
                new TdtuM3eModels.TermData("20261", "2026-2027", "HK1/2026-2027", true),
                1
        );
        List<TdtuM3eModels.ScheduleClassItem> m3eClasses = TdtuM3eModels.expandClassesForDate(bundle, "2026-12-22");

        assertEquals(3, m3eClasses.size());
        assertEquals("503101", m3eClasses.get(0).courseCode);
        assertEquals(1, m3eClasses.get(0).startPeriod);
        assertEquals(3, m3eClasses.get(0).periodCount);
        assertEquals("C101", m3eClasses.get(0).room);
        assertEquals("503102", m3eClasses.get(1).courseCode);
        assertEquals(4, m3eClasses.get(1).startPeriod);
        assertEquals(2, m3eClasses.get(1).periodCount);
        assertEquals("A202", m3eClasses.get(1).room);
        assertEquals("503103", m3eClasses.get(2).courseCode);
        assertEquals(7, m3eClasses.get(2).startPeriod);
        assertEquals(2, m3eClasses.get(2).periodCount);
        assertEquals("F301", m3eClasses.get(2).room);
    }

    @Test
    void barcodeSanitizeAndQrUtf8TruncationMaintainConsistency() {
        String dirty = "  523H\u00070001\u2603-TDTU\n  ";
        String sanitized = M3eComponents.ExpressiveBarcodeView.sanitizeCode128B(dirty);
        assertEquals("523H0001-TDTU", sanitized);
        assertTrue(Arrays.equals(
                M3eComponents.ExpressiveBarcodeView.encodeCode128B(dirty),
                M3eComponents.ExpressiveBarcodeView.encodeCode128B(sanitized)
        ));
        assertEquals("", M3eComponents.ExpressiveBarcodeView.sanitizeCode128B(null));
        assertEquals("", M3eComponents.ExpressiveBarcodeView.sanitizeCode128B("\u0001\u2603"));

        // Build a string whose UTF-8 encoding places a 3-byte Vietnamese char 'ệ' crossing byte index 271 (bytes 270..272)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 270; i++) {
            sb.append('a');
        }
        String cleanPrefix = sb.toString();
        assertEquals(270, cleanPrefix.getBytes(StandardCharsets.UTF_8).length);
        String overflowing = cleanPrefix + "ệ" + "zzzz";
        assertTrue(overflowing.getBytes(StandardCharsets.UTF_8).length > 271);

        boolean[][] truncatedMatrix = M3eComponents.ExpressiveQrView.encodeQrMatrix(overflowing, false);
        boolean[][] cleanPrefixMatrix = M3eComponents.ExpressiveQrView.encodeQrMatrix(cleanPrefix, false);
        assertEquals(cleanPrefixMatrix.length, truncatedMatrix.length);
        assertTrue(Arrays.deepEquals(cleanPrefixMatrix, truncatedMatrix),
                "UTF-8 truncation must back off to the previous full codepoint boundary");
    }

    @Test
    void screenKitUrlValidationAndHtmlSanitizerRejectUnsafeInputs() {
        // isSafeHttpUrl
        assertTrue(M3eScreenKit.isSafeHttpUrl("https://student.tdtu.edu.vn/portal"));
        assertTrue(M3eScreenKit.isSafeHttpUrl("http://example.com/news?id=1"));
        assertFalse(M3eScreenKit.isSafeHttpUrl(null));
        assertFalse(M3eScreenKit.isSafeHttpUrl(""));
        assertFalse(M3eScreenKit.isSafeHttpUrl("javascript:alert(1)"));
        assertFalse(M3eScreenKit.isSafeHttpUrl("file:///etc/passwd"));
        assertFalse(M3eScreenKit.isSafeHttpUrl("intent://scan/#Intent;scheme=zxing;end"));
        assertFalse(M3eScreenKit.isSafeHttpUrl("content://media/external/images/1"));
        assertFalse(M3eScreenKit.isSafeHttpUrl("https://"));

        // isAllowedTdtuPortalUrl
        assertTrue(M3eScreenKit.isAllowedTdtuPortalUrl("https://tdtu.edu.vn/tin-tuc"));
        assertTrue(M3eScreenKit.isAllowedTdtuPortalUrl("https://student.tdtu.edu.vn/home"));
        assertFalse(M3eScreenKit.isAllowedTdtuPortalUrl("http://student.tdtu.edu.vn/home"));
        assertFalse(M3eScreenKit.isAllowedTdtuPortalUrl("https://evil-tdtu.edu.vn/phish"));
        assertFalse(M3eScreenKit.isAllowedTdtuPortalUrl("https://tdtu.edu.vn.evil.com/phish"));
        assertFalse(M3eScreenKit.isAllowedTdtuPortalUrl("https://user@student.tdtu.edu.vn/"));

        // sanitizeArticleHtml
        String dirtyHtml = "<p onclick=\"alert(1)\" style=\"position: fixed; color: red;\">Hello</p>"
                + "<script>alert('xss')</script>"
                + "<iframe src=\"https://evil.com\"></iframe>"
                + "<form action=\"https://evil.com\"><input name=\"pw\"></form>"
                + "<meta http-equiv=\"refresh\" content=\"0;url=https://evil.com\">"
                + "<a href=\"javascript:alert(2)\">bad</a>"
                + "<a href=\"/tin-tuc/1\">ok</a>";
        String clean = M3eScreenKit.sanitizeArticleHtml(M3eScreenKit.resolveArticleRelativeUrls(dirtyHtml));
        String lower = clean.toLowerCase();
        assertFalse(lower.contains("<script"));
        assertFalse(lower.contains("<iframe"));
        assertFalse(lower.contains("<form"));
        assertFalse(lower.contains("<meta"));
        assertFalse(lower.contains("onclick"));
        assertFalse(lower.contains("javascript:"));
        assertFalse(lower.contains("position: fixed"));
        assertFalse(lower.contains("position:fixed"));
        assertTrue(clean.contains("Hello"));
        assertTrue(clean.contains("https://tdtu.edu.vn/tin-tuc/1"));
    }

    @Test
    void navTabsNoticesFiltersAndHomeLabelMatchMergedLayout() {
        try {
            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
            assertEquals("Home", TdtuM3eStrings.get("nav_today"));

            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_EN);
            assertEquals("Home", TdtuM3eStrings.get("nav_today"));
        } finally {
            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
        }

        assertEquals(0, TdtuM3eHost.TAB_TODAY);
        assertEquals(1, TdtuM3eHost.TAB_SCHEDULE);
        assertEquals(2, TdtuM3eHost.TAB_NOTICES);
        assertEquals(3, TdtuM3eHost.TAB_ME);
        assertEquals(3, TdtuM3eHost.TAB_CAMPUS);

        assertEquals(0, M3eNoticesScreen.FILTER_IMPORTANT);
        assertEquals(1, M3eNoticesScreen.FILTER_ALL);
        assertEquals(1, M3eNoticesScreen.FILTER_LATEST);
        assertEquals(2, M3eNoticesScreen.FILTER_PERSONAL);
        assertEquals(3, M3eNoticesScreen.FILTER_NEWS);
    }

    private static String makeTestJwt(String payloadJson) {
        Base64.Encoder enc = Base64.getUrlEncoder().withoutPadding();
        String header = enc.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = enc.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        return header + "." + payload + ".sig";
    }

    @Test
    void extractJwtSubjectDecodesValidClaimsAndRejectsMalformedTokens() {
        assertEquals("523h0001", TdtuM3eSession.extractJwtSubject(makeTestJwt("{\"unique_name\":\"523H0001\"}")));
        assertEquals("523h0002", TdtuM3eSession.extractJwtSubject(makeTestJwt("{\"sub\":\"523H0002\"}")));
        assertEquals("523h0003", TdtuM3eSession.extractJwtSubject(makeTestJwt("{\"UserName\":\"523H0003\"}")));
        assertEquals("523h0004", TdtuM3eSession.extractJwtSubject("Bearer " + makeTestJwt("{\"unique_name\":\"523H0004\"}")));
        assertEquals("52200001", TdtuM3eSession.extractJwtSubject(makeTestJwt(
                "{\"userID\":\"52200001\",\"userTypeID\":\"2\",\"email\":\"test@student.tdtu.edu.vn\",\"exp\":1999999999}")));
        assertEquals("52200002", TdtuM3eSession.extractJwtSubject(makeTestJwt("{\"userId\":\"52200002\"}")));
        assertEquals("52200003", TdtuM3eSession.extractJwtSubject(makeTestJwt("{\"userid\":\"52200003\"}")));

        assertNull(TdtuM3eSession.extractJwtSubject(null));
        assertNull(TdtuM3eSession.extractJwtSubject(""));
        assertNull(TdtuM3eSession.extractJwtSubject("not-a-jwt"));
        assertNull(TdtuM3eSession.extractJwtSubject("a.b"));
        assertNull(TdtuM3eSession.extractJwtSubject("a.!!!invalid!!!.c"));
        assertNull(TdtuM3eSession.extractJwtSubject(makeTestJwt("not-json")));
        assertNull(TdtuM3eSession.extractJwtSubject(makeTestJwt("{\"exp\":1800000000}")));
        assertNull(TdtuM3eSession.extractJwtSubject(makeTestJwt("{\"unique_name\":\"   \"}")));
    }

    @Test
    void signedOutScheduleUsesGuestScopeEvenWhenUsernameRemainsStored() {
        TdtuM3eSession.initForTest(null, "device", "student-a", null, null);

        TdtuM3eApiClient.ScheduleSnapshot snapshot =
                TdtuM3eApiClient.getInstance().loadScheduleSnapshot(false, false);
        assertFalse(snapshot.signedIn);
        assertEquals("guest", TdtuM3eSession.getAccountCacheScope());
        assertEquals("guest", snapshot.account);
        assertTrue(snapshot.runIfCurrent(() -> {}));
    }

    @Test
    void scheduleCacheClearInvalidatesPrefetchedRowsButNotTheirListBinding() {
        TdtuM3eSession.initForTest("token-a", "device", "student-a", null, null);
        TdtuM3eApiClient api = TdtuM3eApiClient.getInstance();
        TdtuM3eApiClient.ScheduleSnapshot before = api.loadScheduleSnapshot(false, false);
        assertTrue(before.runIfCurrent(() -> {}));

        api.clearAllCache();

        assertFalse(before.runIfCurrent(() -> { throw new AssertionError("Old rows must not publish"); }));
        TdtuM3eApiClient.ScheduleSnapshot after = api.loadScheduleSnapshot(false, false);
        assertEquals(before.listIdentity, after.listIdentity);
        assertEquals(before.listStableId, after.listStableId);
        assertTrue(after.runIfCurrent(() -> {}));
    }

    @Test
    void scheduleListFromPreviousAccountCannotBindEvenAfterReturningToThatAccount() {
        String tokenA = makeTestJwt("{\"sub\":\"student-a\"}");
        String tokenB = makeTestJwt("{\"sub\":\"student-b\"}");
        TdtuM3eSession.initForTest(tokenA, "device", "student-a", null, null);
        TdtuM3eApiClient api = TdtuM3eApiClient.getInstance();
        TdtuM3eApiClient.ScheduleSnapshot before = api.loadScheduleSnapshot(false, false);

        TdtuM3eSession.onExternalAuthKeyChanged("flutter.token", tokenB);
        TdtuM3eApiClient.ScheduleSnapshot other = api.loadScheduleSnapshot(false, false);
        assertNotEquals(before.account, other.account);
        assertNotEquals(before.listStableId, other.listStableId);
        assertFalse(api.loadScheduleSnapshot(false, false, before.listIdentity).signedIn);
        assertFalse(before.runIfCurrent(() -> { throw new AssertionError("Previous account must not publish"); }));
        assertTrue(api.loadScheduleSnapshot(false, false, other.listIdentity).signedIn);

        TdtuM3eSession.onExternalAuthKeyChanged("flutter.token", tokenA);
        assertEquals(before.account, api.loadScheduleSnapshot(false, false).account);
        assertFalse(api.loadScheduleSnapshot(false, false, before.listIdentity).signedIn);
    }

    @Test
    void externalAuthTokenChangeHandlesNoOpSameStudentRotationAndAccountSwitch() {
        String jwtA1 = makeTestJwt("{\"unique_name\":\"523H0001\",\"exp\":1800000001}");
        String jwtA2 = makeTestJwt("{\"unique_name\":\"523H0001\",\"exp\":1800000999}");
        String jwtB1 = makeTestJwt("{\"unique_name\":\"523H0002\",\"exp\":1800001000}");

        // Identical token write is a strict no-op
        TdtuM3eSession.initForTest(jwtA1, "dev-01", "523H0001", "Alice Nguyen", "alice@tdtu.edu.vn");
        TdtuM3eSession.onExternalAuthKeyChanged("flutter.token", jwtA1);
        assertEquals(jwtA1, TdtuM3eSession.getToken());
        assertEquals("523H0001", TdtuM3eSession.getUsername());
        assertEquals("Alice Nguyen", TdtuM3eSession.getFullName());
        assertEquals("alice@tdtu.edu.vn", TdtuM3eSession.getEmail());

        // Same-student JWT rotation updates token while preserving identity
        TdtuM3eSession.onExternalAuthKeyChanged("flutter.token", jwtA2);
        assertEquals(jwtA2, TdtuM3eSession.getToken());
        assertEquals("523H0001", TdtuM3eSession.getUsername());
        assertEquals("Alice Nguyen", TdtuM3eSession.getFullName());
        assertEquals("alice@tdtu.edu.vn", TdtuM3eSession.getEmail());

        // Different-student JWT rotation sets username to the new JWT subject, clears fullName/email, and updates token
        TdtuM3eSession.onExternalAuthKeyChanged("flutter.token", jwtB1);
        assertEquals(jwtB1, TdtuM3eSession.getToken());
        assertEquals("523h0002", TdtuM3eSession.getUsername());
        assertEquals("", TdtuM3eSession.getFullName());
        assertEquals("", TdtuM3eSession.getEmail());
    }

    private static final class StubPrefsContext extends android.content.ContextWrapper {
        android.content.SharedPreferences flutterPrefs;
        android.content.SharedPreferences patchPrefs;

        StubPrefsContext() {
            super(null);
        }

        @Override
        public android.content.Context getApplicationContext() {
            return this;
        }

        @Override
        public android.content.SharedPreferences getSharedPreferences(String name, int mode) {
            if (TdtuM3eSession.FLUTTER_PREFS_NAME.equals(name)) {
                return flutterPrefs;
            }
            return patchPrefs;
        }

        @Override
        public android.content.ContentResolver getContentResolver() {
            return null;
        }
    }

    private static StubPrefsContext allocateStubPrefsContext(
            android.content.SharedPreferences flutterPrefs,
            android.content.SharedPreferences patchPrefs
    ) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        java.lang.reflect.Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        StubPrefsContext ctx = (StubPrefsContext) allocateInstance.invoke(unsafe, StubPrefsContext.class);
        ctx.flutterPrefs = flutterPrefs;
        ctx.patchPrefs = patchPrefs;
        return ctx;
    }

    @Test
    void storedUsernameDoesNotScopeOpaqueTokenFromAnotherAccount() throws Exception {
        String jwtA = makeTestJwt("{\"sub\":\"student-a\"}");
        TdtuPreferencesAndTriggerTest.FakeSharedPreferences flutterPrefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        StubPrefsContext context = allocateStubPrefsContext(flutterPrefs,
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences());
        flutterPrefs.edit().putString("flutter.token", jwtA).putString("flutter.username", "student-a").commit();
        TdtuM3eSession.init(context);
        TdtuM3eApiClient api = TdtuM3eApiClient.getInstance();
        TdtuM3eApiClient.ScheduleSnapshot a = api.loadScheduleSnapshot(false, false);

        flutterPrefs.edit().remove("flutter.token").commit();
        TdtuM3eSession.init(context);
        TdtuM3eSession.onExternalAuthKeyChanged("flutter.token", "opaque-b");
        TdtuM3eApiClient.ScheduleSnapshot b = api.loadScheduleSnapshot(false, false);
        assertTrue(b.signedIn);
        assertTrue(b.account.startsWith("t_"));
        assertNotEquals(a.account, b.account);
        assertFalse(api.loadScheduleSnapshot(false, false, a.listIdentity).signedIn);

        flutterPrefs.edit().putString("flutter.token", "opaque-b").commit();
        TdtuM3eSession.resetForTest();
        TdtuM3eSession.init(context);
        assertEquals(b.account, api.loadScheduleSnapshot(false, false).account);
        assertTrue(api.loadScheduleSnapshot(false, false, b.listIdentity).signedIn);
    }

    @Test
    void launcherBindingSurvivesRestartOnlyUntilTheAccountChanges() throws Exception {
        String jwtA = makeTestJwt("{\"sub\":\"student-a\"}");
        String jwtB = makeTestJwt("{\"sub\":\"student-b\"}");
        TdtuPreferencesAndTriggerTest.FakeSharedPreferences flutterPrefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        StubPrefsContext context = allocateStubPrefsContext(flutterPrefs,
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences());
        TdtuM3eApiClient api = TdtuM3eApiClient.getInstance();
        flutterPrefs.edit().putString("flutter.token", jwtA).commit();
        TdtuM3eSession.init(context);
        TdtuM3eApiClient.ScheduleSnapshot a = api.loadScheduleSnapshot(false, false);

        TdtuM3eSession.resetForTest();
        TdtuM3eSession.init(context);
        TdtuM3eApiClient.ScheduleSnapshot restarted = api.loadScheduleSnapshot(false, false, a.listIdentity);
        assertTrue(restarted.signedIn);
        assertEquals(a.listStableId, restarted.listStableId);

        flutterPrefs.edit().putString("flutter.token", jwtB).commit();
        TdtuM3eSession.resetForTest();
        TdtuM3eSession.init(context);
        assertFalse(api.loadScheduleSnapshot(false, false, a.listIdentity).signedIn);
        TdtuM3eApiClient.ScheduleSnapshot b = api.loadScheduleSnapshot(false, false);
        assertTrue(api.loadScheduleSnapshot(false, false, b.listIdentity).signedIn);

        flutterPrefs.edit().putString("flutter.token", jwtA).commit();
        TdtuM3eSession.resetForTest();
        TdtuM3eSession.init(context);
        TdtuM3eApiClient.ScheduleSnapshot returned = api.loadScheduleSnapshot(false, false);
        assertEquals(a.account, returned.account);
        assertNotEquals(a.listStableId, returned.listStableId);
        assertFalse(api.loadScheduleSnapshot(false, false, a.listIdentity).signedIn);
        assertFalse(api.loadScheduleSnapshot(false, false, b.listIdentity).signedIn);
    }

    @Test
    void explicitOpaqueLoginKeepsEstablishedAccountAfterRestart() throws Exception {
        TdtuPreferencesAndTriggerTest.FakeSharedPreferences flutterPrefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        StubPrefsContext context = allocateStubPrefsContext(flutterPrefs,
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences());
        TdtuM3eSession.saveLoginSession(context, "opaque-b", "student-b", null, null, "device");
        TdtuM3eApiClient api = TdtuM3eApiClient.getInstance();
        TdtuM3eApiClient.ScheduleSnapshot established = api.loadScheduleSnapshot(false, false);
        assertTrue(established.account.startsWith("u_"));

        flutterPrefs.edit().putString("flutter.username", "student-a").commit();
        TdtuM3eSession.resetForTest();
        TdtuM3eSession.init(context);
        TdtuM3eApiClient.ScheduleSnapshot restored = api.loadScheduleSnapshot(false, false, established.listIdentity);
        assertTrue(restored.signedIn);
        assertEquals(established.account, restored.account);
    }

    @Test
    void sessionExplicitLogoutTombstonePreventsStaleDiskResurrectionAndCrossAccountSwitchScopesToNewSubject() throws Exception {
        String jwtA = makeTestJwt("{\"userID\":\"523H0001\",\"exp\":1800000001}");
        String jwtB = makeTestJwt("{\"userID\":\"52200002\",\"exp\":1800000999}");

        TdtuPreferencesAndTriggerTest.FakeSharedPreferences flutterPrefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        TdtuPreferencesAndTriggerTest.FakeSharedPreferences patchPrefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        flutterPrefs.edit()
                .putString("flutter.token", jwtA)
                .putString("flutter.username", "523H0001")
                .putString("flutter.userFullName", "Alice Nguyen")
                .putString("flutter.email", "alice@tdtu.edu.vn")
                .apply();

        StubPrefsContext fakeContext = allocateStubPrefsContext(flutterPrefs, patchPrefs);

        TdtuM3eSession.init(fakeContext);
        assertEquals(jwtA, TdtuM3eSession.getToken());
        assertEquals("523H0001", TdtuM3eSession.getUsername());
        String scopeA = TdtuM3eSession.getAccountCacheScope();

        // Pre-commit logout: flutter.token cleared before Flutter commits to disk (disk still holds Account A)
        TdtuM3eSession.onExternalAuthKeyChanged("flutter.token", "");
        assertNull(TdtuM3eSession.getToken());
        assertFalse(TdtuM3eSession.isLoggedIn());
        assertEquals("", TdtuM3eSession.getUsername());
        assertEquals("", TdtuM3eSession.getFullName());
        assertEquals("", TdtuM3eSession.getEmail());
        assertEquals("guest", TdtuM3eSession.getAccountCacheScope());

        // Calling init() while tombstone is active must NOT resurrect stale disk values
        TdtuM3eSession.init(fakeContext);
        assertNull(TdtuM3eSession.getToken());
        assertEquals("", TdtuM3eSession.getUsername());

        // Cross-account switch: Account B token arrives while disk flutter.username still holds Account A
        TdtuM3eSession.onExternalAuthKeyChanged("flutter.token", jwtB);
        assertEquals(jwtB, TdtuM3eSession.getToken());
        assertEquals("52200002", TdtuM3eSession.getUsername());
        String scopeB = TdtuM3eSession.getAccountCacheScope();
        assertNotEquals("guest", scopeB);
        assertNotEquals(scopeA, scopeB);
    }

    @Test
    void restartWipeRemovesATokenFlutterWritesDuringTheRedraw() throws Exception {
        TdtuPreferencesAndTriggerTest.FakeSharedPreferences flutterPrefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        flutterPrefs.edit().putString("flutter.token", "old-token").apply();
        StubPrefsContext context = allocateStubPrefsContext(flutterPrefs,
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences());
        TdtuM3eSession.init(context);

        TdtuM3eHost.wipeForRestart(context,
                () -> flutterPrefs.edit().putString("flutter.id_token", "old-token").apply());

        TdtuM3eSession.resetForTest(); // The relaunched process.
        TdtuM3eSession.init(context);
        assertNull(TdtuM3eSession.getToken());
    }

    @Test
    void renewedTokenSurvivesResumeAndColdStart() throws Exception {
        String old = makeTestJwt("{\"sub\":\"student-a\",\"exp\":1}");
        String renewed = makeTestJwt("{\"sub\":\"student-a\",\"exp\":2}");
        TdtuPreferencesAndTriggerTest.FakeSharedPreferences flutterPrefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        flutterPrefs.edit().putString("flutter.token", old).putString("flutter.id_token", old).apply();
        StubPrefsContext context = allocateStubPrefsContext(flutterPrefs,
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences());
        TdtuM3eSession.init(context);

        // Flutter renews only id_token.
        TdtuM3eSession.onExternalAuthKeyChanged("flutter.id_token", renewed);
        flutterPrefs.edit().putString("flutter.id_token", renewed).apply();

        TdtuM3eSession.init(context);
        assertEquals(renewed, TdtuM3eSession.getToken());
        TdtuM3eSession.resetForTest();
        TdtuM3eSession.init(context);
        assertEquals(renewed, TdtuM3eSession.getToken());
    }

    @Test
    void signOutRestartWaitsForBothSignalsAndRunsOnce() throws Exception {
        java.util.concurrent.CountDownLatch logout = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch cookies = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.atomic.AtomicInteger runs = new java.util.concurrent.atomic.AtomicInteger();
        Thread waiter = TdtuM3eHost.runAfter(runs::incrementAndGet, 60_000, logout, cookies);
        cookies.countDown();
        waiter.join(100);
        assertEquals(0, runs.get(), "the logout request is not sent yet");
        logout.countDown();
        waiter.join(5_000);
        assertEquals(1, runs.get());
    }

    @Test
    void signOutRestartRunsAfterTheTimeLimitWhenACallbackNeverFires() throws Exception {
        java.util.concurrent.atomic.AtomicInteger runs = new java.util.concurrent.atomic.AtomicInteger();
        long start = System.nanoTime();
        Thread waiter = TdtuM3eHost.runAfter(runs::incrementAndGet, 200,
                new java.util.concurrent.CountDownLatch(1), new java.util.concurrent.CountDownLatch(1));
        waiter.join(5_000);
        assertEquals(1, runs.get());
        assertTrue(System.nanoTime() - start >= 200_000_000L);
    }

    @Test
    void signOutRemovesStoredCredentialsEvenWhenApiWorkersAreBusy() throws Exception {
        TdtuPreferencesAndTriggerTest.FakeSharedPreferences flutterPrefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        flutterPrefs.edit().putString("flutter.id_token", "old-token")
                .putBoolean("flutter.is_enable_login", true).apply();
        StubPrefsContext context = allocateStubPrefsContext(flutterPrefs,
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences());
        TdtuM3eSession.init(context);

        TdtuM3eApiClient api = TdtuM3eApiClient.getInstance();
        Field field = TdtuM3eApiClient.class.getDeclaredField("executor");
        field.setAccessible(true);
        java.util.concurrent.ThreadPoolExecutor executor =
                (java.util.concurrent.ThreadPoolExecutor) field.get(api);
        java.util.concurrent.CountDownLatch started =
                new java.util.concurrent.CountDownLatch(executor.getCorePoolSize());
        java.util.concurrent.CountDownLatch release = new java.util.concurrent.CountDownLatch(1);
        try {
            for (int i = 0; i < executor.getCorePoolSize(); i++) {
                executor.execute(() -> {
                    started.countDown();
                    try {
                        release.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
            assertTrue(started.await(5, java.util.concurrent.TimeUnit.SECONDS));
            TdtuM3eSession.clearSession(context);
            api.clearAllCache(); // The host does this immediately after explicit sign-out.
            TdtuM3eSession.resetForTest(); // Simulate process restart with the same preferences.
            TdtuM3eSession.init(context);
            assertNull(TdtuM3eSession.getToken());
            assertFalse(flutterPrefs.contains("flutter.is_enable_login"));
        } finally {
            release.countDown();
        }
    }

    @Test
    void apiClientPutMemoryCacheRespectsSessionGenerationBump() {
        TdtuM3eApiClient client = TdtuM3eApiClient.getInstance();
        client.clearAllCache();
        try {
            int staleGen = TdtuM3eApiClient.getSessionGenerationForTest();
            TdtuM3eApiClient.advanceSessionGenerationForTest();
            client.putMemoryCacheForTest("stale_key", "{}".getBytes(StandardCharsets.UTF_8), staleGen);
            assertFalse(client.hasMemoryCacheEntryForTest("stale_key"));

            int currentGen = TdtuM3eApiClient.getSessionGenerationForTest();
            client.putMemoryCacheForTest("fresh_key", "{}".getBytes(StandardCharsets.UTF_8), currentGen);
            assertTrue(client.hasMemoryCacheEntryForTest("fresh_key"));
        } finally {
            client.clearAllCache();
        }
    }

    @Test
    void parseFlexibleNumberHandlesVietnameseAndUsDecimalSeparators() {
        TdtuM3eModels.TuitionSummaryData vi = TdtuM3eModels.parseTuitionSummary(
                "20261",
                "{\"lstStudentTuition\":[{"
                        + "\"TongTien\":\"12.500.000,50\","
                        + "\"DaThanhToan\":\"1.250,50\","
                        + "\"ConLai\":\"12,500.50\","
                        + "\"MienGiam\":\"12.500.000\""
                        + "}]}"
        );
        assertNotNull(vi);
        assertEquals(12500000.5d, vi.totalFee, 0.001d);
        assertEquals(1250.5d, vi.paidAmount, 0.001d);
        assertEquals(12500.5d, vi.remainingAmount, 0.001d);
        assertEquals(12500000.0d, vi.discount, 0.001d);
    }

    @Test
    void refreshIntervalPreferencesDefaultsAndTtlCalculationWorkSafely() {
        assertEquals(60, TdtuRuntimeConfig.m3eRefreshIntervalMinutes);
        assertEquals(3_600_000L, TdtuM3eApiClient.getRefreshIntervalMs());
        assertEquals("60", TdtuPreferences.M3E_REFRESH_INTERVAL.defaultValue());
        assertEquals(
                Arrays.asList("15", "30", "60", "180", "360", "1440", "0"),
                new java.util.ArrayList<>(TdtuPreferences.M3E_REFRESH_INTERVAL.choices())
        );

        assertEquals(Integer.valueOf(0), TdtuPreferences.parseRefreshIntervalMinutes("0"));
        assertEquals(Integer.valueOf(15), TdtuPreferences.parseRefreshIntervalMinutes(" 15 "));
        assertEquals(Integer.valueOf(30), TdtuPreferences.parseRefreshIntervalMinutes("30"));
        assertEquals(Integer.valueOf(60), TdtuPreferences.parseRefreshIntervalMinutes("60"));
        assertEquals(Integer.valueOf(180), TdtuPreferences.parseRefreshIntervalMinutes("180"));
        assertEquals(Integer.valueOf(360), TdtuPreferences.parseRefreshIntervalMinutes("360"));
        assertEquals(Integer.valueOf(1440), TdtuPreferences.parseRefreshIntervalMinutes("1440"));
        assertNull(TdtuPreferences.parseRefreshIntervalMinutes(null));
        assertNull(TdtuPreferences.parseRefreshIntervalMinutes(""));
        assertNull(TdtuPreferences.parseRefreshIntervalMinutes("-5"));
        assertNull(TdtuPreferences.parseRefreshIntervalMinutes("45"));
        assertNull(TdtuPreferences.parseRefreshIntervalMinutes("abc"));
        assertNull(TdtuPreferences.parseRefreshIntervalMinutes("99999"));

        // Custom build default (180m) is respected on empty prefs and restored on reset
        TdtuRuntimeConfig.m3eRefreshIntervalMinutes = 180;
        TdtuRuntimeConfig.captureBuildDefaults();
        TdtuPreferencesAndTriggerTest.FakeSharedPreferences prefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        TdtuPreferences.initForTest(prefs);
        assertEquals(180, TdtuRuntimeConfig.m3eRefreshIntervalMinutes);
        assertEquals(180L * 60_000L, TdtuM3eApiClient.getRefreshIntervalMs());

        // Valid overrides update runtime config & TTL calculation
        int[] validMinutes = {15, 30, 60, 180, 360, 1440, 0};
        for (int m : validMinutes) {
            prefs.edit().putString(TdtuPreferences.M3E_REFRESH_INTERVAL.key(), String.valueOf(m)).apply();
            TdtuPreferences.syncToRuntimeConfig();
            assertEquals(m, TdtuRuntimeConfig.m3eRefreshIntervalMinutes);
            long expectedMs = (m <= 0) ? (Long.MAX_VALUE / 4L) : (m * 60_000L);
            assertEquals(expectedMs, TdtuM3eApiClient.getRefreshIntervalMs());
        }

        // Invalid overrides fall back to build default (180m)
        for (String bad : new String[]{"-5", "abc", "99999", ""}) {
            prefs.edit().putString(TdtuPreferences.M3E_REFRESH_INTERVAL.key(), bad).apply();
            TdtuPreferences.syncToRuntimeConfig();
            assertEquals(180, TdtuRuntimeConfig.m3eRefreshIntervalMinutes);
        }

        // Invalid runtime value clamps API TTL to 60m safely
        TdtuRuntimeConfig.m3eUiEnabled = true;
        TdtuRuntimeConfig.m3eRefreshIntervalMinutes = 42;
        assertEquals(60L * 60_000L, TdtuM3eApiClient.getRefreshIntervalMs());

        // Reset restores baked build default (180m)
        TdtuPreferences.resetToBuildDefaults(null);
        assertEquals(180, TdtuRuntimeConfig.m3eRefreshIntervalMinutes);
        assertFalse(prefs.contains(TdtuPreferences.M3E_REFRESH_INTERVAL.key()));

        // Invalid build default falls back to 60m
        TdtuRuntimeConfig.m3eRefreshIntervalMinutes = 99999;
        TdtuRuntimeConfig.captureBuildDefaults();
        TdtuPreferences.syncToRuntimeConfig();
        assertEquals(60, TdtuRuntimeConfig.m3eRefreshIntervalMinutes);
    }

    @Test
    void formatRefreshIntervalLabelCoversAllChoicesAndFallback() {
        assertEquals("Ch\u1ec9 th\u1ee7 c\u00f4ng", TdtuExtraDialog.formatRefreshIntervalLabel(0, true));
        assertEquals("Manual only", TdtuExtraDialog.formatRefreshIntervalLabel(0, false));
        assertEquals("15 ph\u00fat", TdtuExtraDialog.formatRefreshIntervalLabel(15, true));
        assertEquals("15 min", TdtuExtraDialog.formatRefreshIntervalLabel(15, false));
        assertEquals("30 ph\u00fat", TdtuExtraDialog.formatRefreshIntervalLabel(30, true));
        assertEquals("30 min", TdtuExtraDialog.formatRefreshIntervalLabel(30, false));
        assertEquals("1 gi\u1edd", TdtuExtraDialog.formatRefreshIntervalLabel(60, true));
        assertEquals("1 hour", TdtuExtraDialog.formatRefreshIntervalLabel(60, false));
        assertEquals("3 gi\u1edd", TdtuExtraDialog.formatRefreshIntervalLabel(180, true));
        assertEquals("3 hours", TdtuExtraDialog.formatRefreshIntervalLabel(180, false));
        assertEquals("6 gi\u1edd", TdtuExtraDialog.formatRefreshIntervalLabel(360, true));
        assertEquals("6 hours", TdtuExtraDialog.formatRefreshIntervalLabel(360, false));
        assertEquals("24 gi\u1edd", TdtuExtraDialog.formatRefreshIntervalLabel(1440, true));
        assertEquals("24 hours", TdtuExtraDialog.formatRefreshIntervalLabel(1440, false));
        // Unknown fallback -> 1 hour / 1 giờ
        assertEquals("1 gi\u1edd", TdtuExtraDialog.formatRefreshIntervalLabel(42, true));
        assertEquals("1 hour", TdtuExtraDialog.formatRefreshIntervalLabel(-1, false));
    }

    @Test
    void launchAndIntervalRefreshTriggersFollowExactRules() {
        // First launch always refreshes when logged in, regardless of Manual only or fresh cache
        TdtuRuntimeConfig.m3eRefreshIntervalMinutes = 0;
        assertTrue(TdtuM3eHost.shouldTriggerLaunchRefresh(false, true));
        TdtuRuntimeConfig.m3eRefreshIntervalMinutes = 1440;
        assertTrue(TdtuM3eHost.shouldTriggerLaunchRefresh(false, true));

        // Never triggers twice or when logged out
        assertFalse(TdtuM3eHost.shouldTriggerLaunchRefresh(true, true));
        assertFalse(TdtuM3eHost.shouldTriggerLaunchRefresh(false, false));
        assertFalse(TdtuM3eHost.shouldTriggerLaunchRefresh(true, false));

        // Interval refresh disabled for <= 0 minutes
        assertFalse(TdtuM3eHost.shouldTriggerIntervalRefresh(0, Long.MAX_VALUE));
        assertFalse(TdtuM3eHost.shouldTriggerIntervalRefresh(-15, 3_600_000L));

        // Interval refresh fires strictly when elapsedMs >= intervalMinutes * 60_000L
        assertFalse(TdtuM3eHost.shouldTriggerIntervalRefresh(15, 15L * 60_000L - 1L));
        assertTrue(TdtuM3eHost.shouldTriggerIntervalRefresh(15, 15L * 60_000L));
        assertTrue(TdtuM3eHost.shouldTriggerIntervalRefresh(60, 60L * 60_000L + 500L));
        assertFalse(TdtuM3eHost.shouldTriggerIntervalRefresh(60, 59L * 60_000L));
        assertFalse(TdtuM3eHost.shouldTriggerIntervalRefresh(1440, 0L));
        assertTrue(TdtuM3eHost.shouldTriggerIntervalRefresh(1440, 1440L * 60_000L));
    }

    private static boolean containsEmoji(String s) {
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            if ((cp >= 0x1F000 && cp <= 0x1FAFF)
                    || (cp >= 0x2600 && cp <= 0x27BF)
                    || (cp >= 0x2300 && cp <= 0x23FF)
                    || (cp >= 0xFE00 && cp <= 0xFE0F)
                    || cp == 0x200D) {
                return true;
            }
        }
        return false;
    }

    private static List<String> extractPrintfPlaceholders(String pattern) {
        Pattern p = Pattern.compile("%(?:\\d+\\$)?[-#+ 0,(]*\\d*(?:\\.\\d+)?[a-zA-Z%]");
        Matcher m = p.matcher(pattern);
        List<String> out = new ArrayList<>();
        while (m.find()) {
            String token = m.group();
            if (!"%%".equals(token)) {
                out.add(token);
            }
        }
        return out;
    }

    @Test
    void termPeriodParsingAutoYearRolloverAuditExclusionAndCrossSyncWork() {
        // parseTermPeriod
        TdtuM3eModels.TermData tHk1_26 = new TdtuM3eModels.TermData("20261", "2026-2027", "HK1/2026-2027", false);
        TdtuM3eModels.TermPeriodInfo p1 = TdtuM3eModels.parseTermPeriod(tHk1_26);
        assertEquals(2026, p1.startYear);
        assertEquals(1, p1.part);
        assertFalse(p1.audit);
        assertEquals(2026 * 3 + 1, p1.order());

        TdtuM3eModels.TermData tHk2_25 = new TdtuM3eModels.TermData("2", "2025-2026", "H\u1ecdc k\u1ef3 2 (2025-2026)", false);
        TdtuM3eModels.TermPeriodInfo p2 = TdtuM3eModels.parseTermPeriod(tHk2_25);
        assertEquals(2025, p2.startYear);
        assertEquals(2, p2.part);
        assertFalse(p2.audit);
        assertEquals(2025 * 3 + 2, p2.order());

        TdtuM3eModels.TermData tHk3_25 = new TdtuM3eModels.TermData("20253", "2025-2026", "HK H\u00e8 2025-2026", false);
        TdtuM3eModels.TermPeriodInfo p3 = TdtuM3eModels.parseTermPeriod(tHk3_25);
        assertEquals(2025, p3.startYear);
        assertEquals(3, p3.part);
        assertFalse(p3.audit);
        assertEquals(2025 * 3 + 3, p3.order());

        TdtuM3eModels.TermData tAudit = new TdtuM3eModels.TermData("20261A", "2026-2027", "HK1 d\u1ef1 th\u00ednh 2026-2027", true);
        TdtuM3eModels.TermPeriodInfo pAudit = TdtuM3eModels.parseTermPeriod(tAudit);
        assertEquals(2026, pAudit.startYear);
        assertEquals(1, pAudit.part);
        assertTrue(pAudit.audit);
        assertEquals(-1, pAudit.order());

        TdtuM3eModels.TermData tAuditAscii = new TdtuM3eModels.TermData("20252A", "2025", "HK du thinh 2", false);
        TdtuM3eModels.TermPeriodInfo pAuditAscii = TdtuM3eModels.parseTermPeriod(tAuditAscii);
        assertEquals(2025, pAuditAscii.startYear);
        assertEquals(2, pAuditAscii.part);
        assertTrue(pAuditAscii.audit);
        assertEquals(-1, pAuditAscii.order());

        TdtuM3eModels.TermData tCompact = new TdtuM3eModels.TermData("20262", "", "20262", false);
        TdtuM3eModels.TermPeriodInfo pCompact = TdtuM3eModels.parseTermPeriod(tCompact);
        assertEquals(2026, pCompact.startYear);
        assertEquals(2, pCompact.part);
        assertFalse(pCompact.audit);

        // inferAcademicStartYear & parseSemesterPartPreference
        assertEquals(2026, TdtuM3eModels.inferAcademicStartYear("2026-12-20"));
        assertEquals(2026, TdtuM3eModels.inferAcademicStartYear("2026-08-01"));
        assertEquals(2025, TdtuM3eModels.inferAcademicStartYear("2026-07-31"));
        assertEquals(2025, TdtuM3eModels.inferAcademicStartYear("2026-03-15"));
        assertEquals(2025, TdtuM3eModels.inferAcademicStartYear("2026-07-10"));
        assertEquals(-1, TdtuM3eModels.inferAcademicStartYear("invalid"));
        assertEquals(1, TdtuM3eModels.parseSemesterPartPreference("hk1"));
        assertEquals(1, TdtuM3eModels.parseSemesterPartPreference("1"));
        assertEquals(2, TdtuM3eModels.parseSemesterPartPreference("HK2"));
        assertEquals(2, TdtuM3eModels.parseSemesterPartPreference("2"));
        assertEquals(3, TdtuM3eModels.parseSemesterPartPreference("hk3"));
        assertEquals(3, TdtuM3eModels.parseSemesterPartPreference("he"));
        assertEquals(3, TdtuM3eModels.parseSemesterPartPreference("summer"));
        assertEquals(0, TdtuM3eModels.parseSemesterPartPreference("auto"));
        assertEquals(0, TdtuM3eModels.parseSemesterPartPreference(""));

        // Rollover dates without weeks/isCurrent
        TdtuM3eModels.TermData tHk1_25 = new TdtuM3eModels.TermData("20251", "2025-2026", "HK1/2025-2026", false);
        TdtuM3eModels.TermData tHk2_26 = new TdtuM3eModels.TermData("20262", "2026-2027", "HK2/2026-2027", false);
        List<TdtuM3eModels.TermData> allTerms = Arrays.asList(tHk1_25, tHk2_25, tHk3_25, tHk1_26, tHk2_26);

        // 2026-12-20 (Dec -> academic year 2026, HK1)
        assertEquals("20261", TdtuM3eModels.selectActiveTerm(allTerms, null, "2026-12-20").termId);
        assertEquals("20261", TdtuM3eModels.selectActiveTerm(allTerms, null, "2026-12-20", "hk1").termId);
        assertEquals("20262", TdtuM3eModels.selectActiveTerm(allTerms, null, "2026-12-20", "hk2").termId);
        // 2026-03-15 (Mar -> academic year 2025, HK2 — NOT 2026-2027)
        assertEquals("2", TdtuM3eModels.selectActiveTerm(allTerms, null, "2026-03-15", "auto").termId);
        assertEquals("2", TdtuM3eModels.selectActiveTerm(allTerms, null, "2026-03-15", "hk2").termId);
        // 2026-07-10 (Jul -> academic year 2025, HK3)
        assertEquals("20253", TdtuM3eModels.selectActiveTerm(allTerms, null, "2026-07-10", "auto").termId);
        assertEquals("20253", TdtuM3eModels.selectActiveTerm(allTerms, null, "2026-07-10", "hk3").termId);

        // Tie-break closest year prefers >= anchorYear
        TdtuM3eModels.TermData tHk2_27 = new TdtuM3eModels.TermData("20272", "2027-2028", "HK2/2027-2028", false);
        assertEquals("20272", TdtuM3eModels.selectActiveTerm(
                Arrays.asList(tHk2_25, tHk2_27), null, "2026-12-20", "hk2").termId);

        // Audit exclusion: regular always beats audit even when audit has isCurrent=true
        assertEquals("20261", TdtuM3eModels.selectActiveTerm(
                Arrays.asList(tAudit, tHk1_26), null, "2026-12-20", "auto").termId);
        // Only audit terms exist -> still returns audit term (never null)
        assertEquals("20261A", TdtuM3eModels.selectActiveTerm(
                Collections.singletonList(tAudit), null, "2026-12-20", "auto").termId);

        // Unsorted exam terms without isCurrent or weeks pick newest regular semester, not index 0
        List<TdtuM3eModels.TermData> unsortedExams = Arrays.asList(
                new TdtuM3eModels.TermData("20231", "2023-2024", "HK1/2023-2024", false),
                new TdtuM3eModels.TermData("20242", "2024-2025", "HK2/2024-2025", false),
                new TdtuM3eModels.TermData("20251", "2025-2026", "HK1/2025-2026", false),
                new TdtuM3eModels.TermData("20232", "2023-2024", "HK2/2023-2024", false)
        );
        assertEquals("20251", TdtuM3eModels.selectActiveTerm(
                unsortedExams, Collections.<TdtuM3eModels.WeekData>emptyList(), "2026-12-20", "auto").termId);

        // Missing hk3 falls back cleanly to Auto without returning null
        List<TdtuM3eModels.TermData> noSummer = Arrays.asList(tHk1_25, tHk1_26, tHk2_26);
        assertEquals("20261", TdtuM3eModels.selectActiveTerm(noSummer, null, "2026-12-20", "hk3").termId);

        // Active week anchors auto-selection and preferred semester anchorYear
        List<TdtuM3eModels.WeekData> weeks = Collections.singletonList(
                new TdtuM3eModels.WeekData(1, "2026-12-14", "2026-12-20", "14/12/2026", "T1", "1", "2026-2027")
        );
        TdtuM3eModels.TermData tOldCurrent = new TdtuM3eModels.TermData("20252", "2025-2026", "HK2/2025-2026", true);
        assertEquals("20261", TdtuM3eModels.selectActiveTerm(
                Arrays.asList(tOldCurrent, tHk1_26, tHk2_26), weeks, "2026-12-20", "auto").termId);
        assertEquals("20262", TdtuM3eModels.selectActiveTerm(
                Arrays.asList(tOldCurrent, tHk1_26, tHk2_26), weeks, "2026-12-20", "hk2").termId);

        // Nearest upcoming week beats isCurrent
        List<TdtuM3eModels.WeekData> upcomingWeeks = Arrays.asList(
                new TdtuM3eModels.WeekData(1, "2026-12-28", "2027-01-03", "28/12/2026", "T1", "2", "2026-2027"),
                new TdtuM3eModels.WeekData(1, "2027-06-07", "2027-06-13", "07/06/2027", "T1", "3", "2026-2027")
        );
        TdtuM3eModels.TermData tHk3_26 = new TdtuM3eModels.TermData("20263", "2026-2027", "HK H\u00e8 2026-2027", false);
        assertEquals("20262", TdtuM3eModels.selectActiveTerm(
                Arrays.asList(tOldCurrent, tHk3_26, tHk2_26), upcomingWeeks, "2026-12-20", "auto").termId);

        // matchCorrespondingTerm: exact id+year, (startYear, part, audit), normalized displayName
        TdtuM3eModels.TermData targetExact = new TdtuM3eModels.TermData("20261", "2026-2027", "Exam HK1 26-27", false);
        TdtuM3eModels.TermData targetPeriod = new TdtuM3eModels.TermData("2", "2025", "Semester 2 2025-2026", false);
        TdtuM3eModels.TermData targetAudit = new TdtuM3eModels.TermData("901", "2026-2027", "HK1 d\u1ef1 th\u00ednh 2026-2027", false);
        TdtuM3eModels.TermData targetName = new TdtuM3eModels.TermData("X9", "", "D\u1ee3t \u0111\u1eb7c bi\u1ec7t", false);
        List<TdtuM3eModels.TermData> targets = Arrays.asList(targetAudit, targetExact, targetPeriod, targetName);

        assertEquals(targetExact, TdtuM3eModels.matchCorrespondingTerm(targets, tHk1_26));
        assertEquals(targetPeriod, TdtuM3eModels.matchCorrespondingTerm(
                targets, new TdtuM3eModels.TermData("20252", "2025-2026", "HK2/2025-2026", false)));
        assertEquals(targetAudit, TdtuM3eModels.matchCorrespondingTerm(targets, tAudit));
        assertEquals(targetName, TdtuM3eModels.matchCorrespondingTerm(
                targets, new TdtuM3eModels.TermData("Y1", "", "  dot   dac biet  ", false)));
        assertNull(TdtuM3eModels.matchCorrespondingTerm(
                targets, new TdtuM3eModels.TermData("20991", "2099-2100", "HK1/2099-2100", false)));
    }

    @Test
    @SuppressWarnings("unchecked")
    void scheduleViewsAndShiftsStringsHaveBilingualSymmetryNoEmojiAndMatchingPlaceholders() throws Exception {
        String[] keys = {
                "schedule_view_agenda",
                "schedule_view_grid",
                "schedule_view_grid_plain",
                "schedule_scope_day",
                "schedule_all_week",
                "schedule_grid_fullscreen",
                "schedule_grid_exit_fullscreen",
                "schedule_grid_fit_week",
                "schedule_grid_scroll_week",
                "schedule_shift_label",
                "schedule_shift_range",
                "schedule_shift_header",
                "schedule_search_hint",
                "schedule_filter_hide_absent",
                "schedule_filter_room_hints",
                "schedule_filter_conflicts",
                "schedule_filter_empty",
                "schedule_conflict_badge",
                "schedule_conflict_banner",
                "schedule_exam_clash_badge",
                "schedule_class_clash_badge",
                "schedule_live_badge",
                "schedule_next_badge",
                "schedule_detail_time",
                "schedule_detail_shift",
                "schedule_detail_date",
                "schedule_detail_color",
                "schedule_detail_color_auto",
                "schedule_detail_online",
                "exams_filter_all",
                "exams_filter_midterm",
                "exams_filter_final",
                "exams_filter_second_final",
                "exams_time_header",
                "exams_all_term",
                "exams_empty_day",
                "exams_empty_week",
                "exams_jump_next_week",
                "exams_date_tbd",
                "exams_overlap_banner",
                "term_auto_resolved",
                "term_auto_option",
                "today_quick_edit",
                "today_quick_edit_title",
                "today_quick_edit_hint",
                "today_quick_reset",
                "today_quick_min_one",
                "today_quick_done"
        };
        assertEquals(48, keys.length);

        Field viField = TdtuM3eStrings.class.getDeclaredField("VI");
        Field enField = TdtuM3eStrings.class.getDeclaredField("EN");
        viField.setAccessible(true);
        enField.setAccessible(true);
        Map<String, String> viMap = (Map<String, String>) viField.get(null);
        Map<String, String> enMap = (Map<String, String>) enField.get(null);

        try {
            for (String key : keys) {
                assertTrue(viMap.containsKey(key), "Missing VI map entry for " + key);
                assertTrue(enMap.containsKey(key), "Missing EN map entry for " + key);

                TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
                String vi = TdtuM3eStrings.get(key);
                assertNotNull(vi, "VI null for " + key);
                assertFalse(vi.trim().isEmpty(), "VI empty for " + key);
                assertNotEquals(key, vi, "VI raw key fallback for " + key);
                assertFalse(containsEmoji(vi), "VI contains emoji for " + key + ": " + vi);

                TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_EN);
                String en = TdtuM3eStrings.get(key);
                assertNotNull(en, "EN null for " + key);
                assertFalse(en.trim().isEmpty(), "EN empty for " + key);
                assertNotEquals(key, en, "EN raw key fallback for " + key);
                assertFalse(containsEmoji(en), "EN contains emoji for " + key + ": " + en);

                List<String> viPlaceholders = extractPrintfPlaceholders(vi);
                List<String> enPlaceholders = extractPrintfPlaceholders(en);
                assertEquals(viPlaceholders.size(), enPlaceholders.size(),
                        "Placeholder count mismatch for " + key + ": VI=" + viPlaceholders + " EN=" + enPlaceholders);
                assertEquals(viPlaceholders, enPlaceholders,
                        "Placeholder specifier mismatch for " + key + ": VI=" + viPlaceholders + " EN=" + enPlaceholders);
            }

            // Preserve existing day/week keys
            assertTrue(viMap.containsKey("schedule_view_day"));
            assertTrue(enMap.containsKey("schedule_view_day"));
            assertTrue(viMap.containsKey("schedule_view_week"));
            assertTrue(enMap.containsKey("schedule_view_week"));

            // Ensure no user-facing string mentions "moodle" (case-insensitive)
            for (Map.Entry<String, String> entry : viMap.entrySet()) {
                assertFalse(
                        entry.getValue() != null
                                && entry.getValue().toLowerCase(java.util.Locale.ROOT).contains("moodle"),
                        "VI value must not contain 'moodle' for key " + entry.getKey() + ": " + entry.getValue()
                );
            }
            for (Map.Entry<String, String> entry : enMap.entrySet()) {
                assertFalse(
                        entry.getValue() != null
                                && entry.getValue().toLowerCase(java.util.Locale.ROOT).contains("moodle"),
                        "EN value must not contain 'moodle' for key " + entry.getKey() + ": " + entry.getValue()
                );
            }
        } finally {
            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
        }
    }

    @Test
    void blurSpecLevelsAndContrastAlphaFloor() {
        M3eBlur.BlurSpec off = M3eBlur.resolveSpec("off");
        assertEquals("off", off.level);
        assertEquals(0f, off.renderRadiusDp);
        assertEquals(0f, off.windowBlurRadiusDp);
        assertEquals(255, off.glassAlphaDark);
        assertEquals(255, off.glassAlphaLight);
        assertEquals(170, off.scrimAlphaDark);
        assertEquals(120, off.scrimAlphaLight);
        assertEquals(0, off.rimAlphaDark);
        assertEquals(0, off.rimAlphaLight);

        M3eBlur.BlurSpec subtle = M3eBlur.resolveSpec("subtle");
        assertEquals(10f, subtle.renderRadiusDp);
        assertEquals(16f, subtle.windowBlurRadiusDp);
        assertEquals(228, subtle.glassAlphaDark);
        assertEquals(232, subtle.glassAlphaLight);

        M3eBlur.BlurSpec medium = M3eBlur.resolveSpec("medium");
        assertEquals(18f, medium.renderRadiusDp);
        assertEquals(28f, medium.windowBlurRadiusDp);
        assertEquals(204, medium.glassAlphaDark);
        assertEquals(214, medium.glassAlphaLight);

        M3eBlur.BlurSpec strong = M3eBlur.resolveSpec("strong");
        assertEquals(28f, strong.renderRadiusDp);
        assertEquals(44f, strong.windowBlurRadiusDp);
        assertEquals(182, strong.glassAlphaDark);
        assertEquals(194, strong.glassAlphaLight);

        // Fallback to medium for unknown/blank inputs
        assertEquals("medium", M3eBlur.resolveSpec(null).level);
        assertEquals("medium", M3eBlur.resolveSpec("ultra").level);

        // Opacity floor >= 182/255 (~71%+) across all levels for WCAG AA legibility
        for (String lvl : new String[]{"off", "subtle", "medium", "strong"}) {
            M3eBlur.BlurSpec s = M3eBlur.resolveSpec(lvl);
            assertTrue(s.glassAlphaDark >= 182, lvl + " dark alpha below floor");
            assertTrue(s.glassAlphaLight >= 182, lvl + " light alpha below floor");
        }
    }

    @Test
    void blurSpecBackdropValuesAndMath() {
        M3eBlur.BlurSpec off = M3eBlur.resolveSpec("off");
        assertEquals(0f, off.backdropRadiusDp);
        assertEquals(255, off.backdropTintAlphaDark);
        assertEquals(255, off.backdropTintAlphaLight);

        M3eBlur.BlurSpec subtle = M3eBlur.resolveSpec("subtle");
        assertEquals(12f, subtle.backdropRadiusDp);
        assertEquals(184, subtle.backdropTintAlphaDark);
        assertEquals(196, subtle.backdropTintAlphaLight);

        M3eBlur.BlurSpec medium = M3eBlur.resolveSpec("medium");
        assertEquals(22f, medium.backdropRadiusDp);
        assertEquals(160, medium.backdropTintAlphaDark);
        assertEquals(174, medium.backdropTintAlphaLight);

        M3eBlur.BlurSpec strong = M3eBlur.resolveSpec("strong");
        assertEquals(34f, strong.backdropRadiusDp);
        assertEquals(136, strong.backdropTintAlphaDark);
        assertEquals(152, strong.backdropTintAlphaLight);

        assertEquals(1f, M3eBlur.computeBackdropDownscale(0f));
        assertEquals(1f, M3eBlur.computeBackdropDownscale(7.9f));
        assertEquals(2f, M3eBlur.computeBackdropDownscale(8f));
        assertEquals(2f, M3eBlur.computeBackdropDownscale(15.9f));
        assertEquals(4f, M3eBlur.computeBackdropDownscale(16f));

        assertEquals(0, M3eBlur.computeBackdropPaddingPx(0f));
        assertEquals(4, M3eBlur.computeBackdropPaddingPx(1.2f));
        assertEquals(24, M3eBlur.computeBackdropPaddingPx(24f));
        assertEquals(144, M3eBlur.computeBackdropPaddingPx(180f));
    }

    @Test
    void backdropRecaptureDirtyDetection() {
        assertFalse(M3eBlur.shouldRecaptureBackdrop(
                5L, 5L, 10, 10, 200, 200, 300, 300, 64, 64, "medium", "medium", 0xFF101010, 0xFF101010));
        assertTrue(M3eBlur.shouldRecaptureBackdrop(
                5L, 6L, 10, 10, 200, 200, 300, 300, 64, 64, "medium", "medium", 0xFF101010, 0xFF101010));
        assertTrue(M3eBlur.shouldRecaptureBackdrop(
                5L, 5L, 10, 10, 200, 204, 300, 300, 64, 64, "medium", "medium", 0xFF101010, 0xFF101010));
        assertTrue(M3eBlur.shouldRecaptureBackdrop(
                5L, 5L, 10, 10, 200, 200, 300, 320, 64, 64, "medium", "medium", 0xFF101010, 0xFF101010));
        assertTrue(M3eBlur.shouldRecaptureBackdrop(
                5L, 5L, 10, 10, 200, 200, 300, 300, 64, 64, "medium", "strong", 0xFF101010, 0xFF101010));
        assertTrue(M3eBlur.shouldRecaptureBackdrop(
                5L, 5L, 10, 10, 200, 200, 300, 300, 64, 64, "medium", "medium", 0xFF101010, 0xFFFFFFFF));
    }

    @Test
    void stringsHaveBlurAndExamJumpKeys() {
        String[] keys = {
                "blur_title", "blur_sub",
                "blur_off", "blur_subtle", "blur_medium", "blur_strong",
                "blur_off_sub", "blur_subtle_sub", "blur_medium_sub", "blur_strong_sub",
                "exams_jump_short"
        };
        String prev = TdtuM3eStrings.getLanguage();
        try {
            TdtuM3eStrings.setLanguage("vi");
            for (String k : keys) {
                assertFalse(TdtuM3eStrings.get(k).isEmpty(), "Missing VI key: " + k);
            }
            assertEquals("G\u1ea7n nh\u1ea5t", TdtuM3eStrings.get("exams_jump_short"));

            TdtuM3eStrings.setLanguage("en");
            for (String k : keys) {
                assertFalse(TdtuM3eStrings.get(k).isEmpty(), "Missing EN key: " + k);
            }
            assertEquals("Nearest", TdtuM3eStrings.get("exams_jump_short"));
        } finally {
            TdtuM3eStrings.setLanguage(prev);
        }
    }

    @Test
    void emptyGridSlotsStandOutFromTheBackground() {
        for (String palette : new String[]{M3eColorScheme.SCHEME_TDTU_EXPRESSIVE,
                M3eColorScheme.SCHEME_BOTANICAL_SAGE, M3eColorScheme.SCHEME_SUNSET_IRIS}) {
            M3eColorScheme dark = M3eColorScheme.resolve(null, palette, M3eColorScheme.MODE_DARK, false);
            int slot = M3eScheduleGridRenderer.slotFill(dark, false);
            int today = M3eScheduleGridRenderer.slotFill(dark, true);
            assertTrue(M3eColorScheme.relativeLuminance(slot)
                    > M3eColorScheme.relativeLuminance(dark.background), palette);
            assertTrue(M3eColorScheme.relativeLuminance(today)
                    > M3eColorScheme.relativeLuminance(slot), palette);

            M3eColorScheme light = M3eColorScheme.resolve(null, palette, M3eColorScheme.MODE_LIGHT, false);
            assertEquals(light.surfaceContainerLowest, M3eScheduleGridRenderer.slotFill(light, false));
            assertNotEquals(light.surfaceContainerLowest, M3eScheduleGridRenderer.slotFill(light, true));
        }
    }

    @Test
    void examGridAutoScrollHonorsEmptySelectedDay() {
        boolean[] hasExam = {false, false, true, false, false, false, false};
        // Tapping an empty day (Monday=0 or Friday=4) must still scroll to it.
        assertEquals(0, M3eExamGridRenderer.resolveAutoScrollTarget(0, 2, hasExam));
        assertEquals(4, M3eExamGridRenderer.resolveAutoScrollTarget(4, 2, hasExam));
        assertEquals(6, M3eExamGridRenderer.resolveAutoScrollTarget(6, -1, hasExam));
    }

    @Test
    void examGridAutoScrollFallsBackWhenNoSelection() {
        boolean[] hasExam = {false, false, false, true, false, false, false};
        assertEquals(2, M3eExamGridRenderer.resolveAutoScrollTarget(-1, 2, hasExam));
        assertEquals(3, M3eExamGridRenderer.resolveAutoScrollTarget(-1, -1, hasExam));
        assertEquals(-1, M3eExamGridRenderer.resolveAutoScrollTarget(-1, -1, new boolean[7]));
    }

    @Test
    void phase2NumericExamKindMapsCleanly() {
        assertEquals("final", TdtuScheduleAnalytics.classifyExamKind("1"));
        assertTrue(TdtuScheduleAnalytics.isNumericExamType("1"));
        assertFalse(TdtuScheduleAnalytics.isNumericExamType("Cuối kỳ"));
    }

    @Test
    void phase2ExamGridAutoScrollGuardsNullAndOutOfBounds() {
        assertEquals(-1, M3eExamGridRenderer.resolveAutoScrollTarget(-1, 0, null));
        assertEquals(-1, M3eExamGridRenderer.resolveAutoScrollTarget(-1, 9, new boolean[7]));
    }

    @Test
    void phase2DrlRatingLocalizesToEnglish() {
        assertEquals("Fair", TdtuM3eModels.localizeDrlRating("Khá", 75, false));
        assertEquals("Khá", TdtuM3eModels.localizeDrlRating("Khá", 75, true));
    }

    @Test
    void phase2NumericStudentIdBarcodeNotClassifiedAsAttendanceCode() {
        M3eQrActionRouter.ParsedQr parsed = M3eQrActionRouter.classify("52100001");
        assertNotEquals(M3eQrActionRouter.Kind.ATTENDANCE_CODE, parsed.kind);
        assertEquals(M3eQrActionRouter.Kind.PLAIN_TEXT, parsed.kind);
    }

    @Test
    void classicStudentIdCardPolicyAndFieldResolution() {
        // Me-tab avatar masking policy
        assertTrue(M3eClassicStudentIdCard.shouldShowHubAvatar(true, true, false));
        assertFalse(M3eClassicStudentIdCard.shouldShowHubAvatar(true, true, true));
        assertFalse(M3eClassicStudentIdCard.shouldShowHubAvatar(false, true, false));
        assertFalse(M3eClassicStudentIdCard.shouldShowHubAvatar(true, false, false));

        // Full Student ID card NEVER masks student portrait
        assertTrue(M3eClassicStudentIdCard.shouldShowFullCardAvatar(true));
        assertFalse(M3eClassicStudentIdCard.shouldShowFullCardAvatar(false));

        // Null profile graceful fallback (never NPE, never "null")
        M3eClassicStudentIdCard.CardFields empty =
                M3eClassicStudentIdCard.resolveCardFields(null, "  ", "", "");
        assertEquals("—", empty.fullName);
        assertEquals("—", empty.dob);
        assertEquals("—", empty.gender);
        assertEquals("—", empty.mssv);
        assertEquals("—", empty.className);
        assertEquals("—", empty.major);
        assertEquals("—", empty.faculty);
        assertEquals("TDTU", empty.barcodeValue);

        // Literal "null" fallback string also treated as missing
        M3eClassicStudentIdCard.CardFields literalNull =
                M3eClassicStudentIdCard.resolveCardFields(null, "null", "NULL", "null");
        assertEquals("—", literalNull.fullName);
        assertEquals("—", literalNull.mssv);
        assertEquals("TDTU", literalNull.barcodeValue);
        assertEquals("TD", literalNull.initials);

        // Populated profile preserves all 7 classic ID card fields verbatim
        TdtuM3eModels.StudentProfileData full = TdtuM3eModels.parseStudentProfile(
                "{\"MSSV\":\"520H0001\",\"HoTen\":\"Nguyễn Văn An\",\"NgaySinh\":\"01/01/2005\","
                        + "\"GioiTinh\":\"Nam\",\"Lop\":\"20H50101\","
                        + "\"Nganh\":\"Kỹ thuật phần mềm\",\"Khoa\":\"Công nghệ thông tin\"}"
        );
        M3eClassicStudentIdCard.CardFields resolved =
                M3eClassicStudentIdCard.resolveCardFields(full, "Fallback", "00000000", "DH");
        assertEquals("Nguyễn Văn An", resolved.fullName);
        assertEquals("01/01/2005", resolved.dob);
        assertEquals("Nam", resolved.gender);
        assertEquals("520H0001", resolved.mssv);
        assertEquals("20H50101", resolved.className);
        assertEquals("Kỹ thuật phần mềm", resolved.major);
        assertEquals("Công nghệ thông tin", resolved.faculty);
        assertEquals("520H0001", resolved.barcodeValue);
    }

    @Test
    void classicStudentIdCardLayoutSolverPreventsClassTruncation() {
        // Simulated 360dp @ 480dpi (3x) phone: detailsCol = 234dp = 702px
        // Wide OEM font advances: "Ngày sinh:" = 165px, "01/01/2005" = 192px,
        // "Phái:"/"Lớp:" = 84px, "20H50101" = 186px, minGap = 18px -> total = 645px <= 702px
        M3eClassicStudentIdCard.DualRowLayout fit =
                M3eClassicStudentIdCard.computeDualRowLayout(702, 165, 192, 84, 186, 18);
        assertFalse(fit.stacked);
        assertEquals(165, fit.leftLabelWidthPx);
        assertEquals(84, fit.rightLabelWidthPx);
        assertTrue(fit.leftValueWidthPx >= 192);
        assertTrue(fit.rightValueWidthPx >= 186);
        assertEquals(702, fit.leftLabelWidthPx + fit.leftValueWidthPx + 18 + fit.rightLabelWidthPx + fit.rightValueWidthPx);

        // Genuine overflow (e.g. extra-long class code at high font scale) -> must signal stacked = true
        M3eClassicStudentIdCard.DualRowLayout overflow =
                M3eClassicStudentIdCard.computeDualRowLayout(600, 180, 210, 90, 240, 18);
        assertTrue(overflow.stacked);

        // Header single-line fitting math
        assertEquals(11.5f, M3eClassicStudentIdCard.computeFittingTextSizeSp(500f, 600f, 7.5f, 11.5f), 0.01f);
        float shrunk = M3eClassicStudentIdCard.computeFittingTextSizeSp(700f, 560f, 7.5f, 11.5f);
        assertTrue(shrunk >= 7.5f && shrunk <= 9.25f);
        assertEquals(7.5f, M3eClassicStudentIdCard.computeFittingTextSizeSp(2000f, 400f, 7.5f, 11.5f), 0.01f);
        assertEquals(11.5f, M3eClassicStudentIdCard.computeFittingTextSizeSp(0f, 400f, 7.5f, 11.5f), 0.01f);
    }

    @Test
    void filterWeeksForTermHandlesCompactTermId() {
        List<TdtuM3eModels.WeekData> weeks = Arrays.asList(
                new TdtuM3eModels.WeekData(1, "2026-09-07", "2026-09-13", "07/09/2026", "T1", "1", "2026-2027"),
                new TdtuM3eModels.WeekData(2, "2026-09-14", "2026-09-20", "14/09/2026", "T2", "1", "2026-2027"),
                new TdtuM3eModels.WeekData(1, "2027-01-11", "2027-01-17", "11/01/2027", "T1", "2", "2026-2027")
        );
        TdtuM3eModels.TermData hk1 = new TdtuM3eModels.TermData("20261", "2026-2027", "HK1/2026-2027", true);
        TdtuM3eModels.TermData hk2 = new TdtuM3eModels.TermData("20262", "2026-2027", "HK2/2026-2027", false);

        List<TdtuM3eModels.WeekData> hk1Weeks = TdtuM3eModels.filterWeeksForTerm(weeks, hk1);
        assertEquals(2, hk1Weeks.size());
        assertEquals("1", hk1Weeks.get(0).hocKy);
        assertEquals("1", hk1Weeks.get(1).hocKy);

        List<TdtuM3eModels.WeekData> hk2Weeks = TdtuM3eModels.filterWeeksForTerm(weeks, hk2);
        assertEquals(1, hk2Weeks.size());
        assertEquals("2", hk2Weeks.get(0).hocKy);
    }

    @Test
    void selectActiveTermDoesNotFallBackToWrongYearHkOnlyMatch() {
        TdtuM3eModels.TermData oldHk1 = new TdtuM3eModels.TermData("20241", "2024-2025", "HK1/2024-2025", false);
        TdtuM3eModels.TermData currentHk2 = new TdtuM3eModels.TermData("20252", "2025-2026", "HK2/2025-2026", true);
        List<TdtuM3eModels.WeekData> week2026Hk1 = Collections.singletonList(
                new TdtuM3eModels.WeekData(1, "2026-12-14", "2026-12-20", "14/12/2026", "T1", "1", "2026-2027")
        );

        TdtuM3eModels.TermData selected = TdtuM3eModels.selectActiveTerm(
                Arrays.asList(oldHk1, currentHk2), week2026Hk1, "2026-12-15", "auto");
        assertEquals("20252", selected.termId);

        // When week namHoc is blank/"0", hkOnly matching still selects HK1
        List<TdtuM3eModels.WeekData> weekNoYear = Collections.singletonList(
                new TdtuM3eModels.WeekData(1, "2026-12-14", "2026-12-20", "14/12/2026", "T1", "1", "0")
        );
        TdtuM3eModels.TermData selectedNoYear = TdtuM3eModels.selectActiveTerm(
                Arrays.asList(oldHk1, currentHk2), weekNoYear, "2026-12-15", "auto");
        assertEquals("20241", selectedNoYear.termId);
    }

    @Test
    void unauthorizedFromOldGenerationLeavesReloginWithSameTokenIntact() {
        TdtuM3eSession.initForTest("test-token", "test-device", "test-student", null, null);
        int oldGen = TdtuM3eApiClient.getSessionGenerationForTest();
        TdtuM3eSession.saveLoginSession(null, "test-token", "test-student", null, null, "test-device");

        TdtuM3eApiClient client = TdtuM3eApiClient.getInstance();
        assertFalse(client.handleUnauthorizedForTest("test-token", oldGen).unauthorized401);
        assertEquals("test-token", TdtuM3eSession.getToken());
    }

    @Test
    void unauthorizedFromBeforeSameStudentRenewalLeavesNewTokenIntact() {
        String oldToken = makeTestJwt("{\"sub\":\"test-student\",\"exp\":1800000001}");
        String newToken = makeTestJwt("{\"sub\":\"test-student\",\"exp\":1800000002}");
        TdtuM3eSession.initForTest(oldToken, "test-device", "test-student", null, null);
        int gen = TdtuM3eApiClient.getSessionGenerationForTest();
        TdtuM3eSession.onExternalAuthKeyChanged("flutter.token", newToken);
        assertEquals(gen, TdtuM3eApiClient.getSessionGenerationForTest());

        TdtuM3eApiClient client = TdtuM3eApiClient.getInstance();
        TdtuM3eModels.ApiResult<?> result = client.handleUnauthorizedForTest(oldToken, gen);
        assertFalse(result.unauthorized401);
        assertFalse(result.ok);
        assertEquals(newToken, TdtuM3eSession.getToken());
    }

    @Test
    void currentUnauthorizedLogsOutAndCoalescesOnlyUntilRelogin() {
        String token = "test-token";
        TdtuM3eSession.initForTest(token, "test-device", "test-student", null, null);
        TdtuM3eApiClient client = TdtuM3eApiClient.getInstance();
        int gen = TdtuM3eApiClient.getSessionGenerationForTest();

        assertTrue(client.handleUnauthorizedForTest(token, gen).unauthorized401);
        assertNull(TdtuM3eSession.getToken());
        int loggedOutGen = TdtuM3eApiClient.getSessionGenerationForTest();
        assertTrue(client.handleUnauthorizedForTest(token, gen).unauthorized401);
        assertFalse(client.handleUnauthorizedForTest("older-token", gen).unauthorized401);
        assertEquals(loggedOutGen, TdtuM3eApiClient.getSessionGenerationForTest());

        TdtuM3eSession.saveLoginSession(null, "new-test-token", "test-student", null, null, "test-device");
        assertFalse(client.handleUnauthorizedForTest(token, gen).unauthorized401);
        assertEquals("new-test-token", TdtuM3eSession.getToken());
    }

    @Test
    void blankingSecondaryTokenKeyDoesNotLogoutActiveSession() throws Exception {
        TdtuPreferencesAndTriggerTest.FakeSharedPreferences flutterPrefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        TdtuPreferencesAndTriggerTest.FakeSharedPreferences patchPrefs =
                new TdtuPreferencesAndTriggerTest.FakeSharedPreferences();
        flutterPrefs.edit()
                .putString("flutter.token", "active-tok")
                .putString("flutter.Token", "legacy-tok")
                .putString("flutter.username", "523H0001")
                .apply();
        StubPrefsContext fakeContext = allocateStubPrefsContext(flutterPrefs, patchPrefs);

        try {
            TdtuM3eSession.init(fakeContext);
            assertEquals("active-tok", TdtuM3eSession.getToken());

            // Blanking legacy secondary key keeps active session intact
            TdtuM3eSession.onExternalAuthKeyChanged("flutter.Token", "");
            assertTrue(TdtuM3eSession.isLoggedInFast());
            assertEquals("active-tok", TdtuM3eSession.getToken());

            // Blanking active key logs out immediately
            TdtuM3eSession.onExternalAuthKeyChanged("flutter.token", "");
            assertFalse(TdtuM3eSession.isLoggedInFast());
            assertNull(TdtuM3eSession.getToken());

            // When activeTokenKey is untracked, blanking one key while another exists in prefs keeps session
            TdtuM3eSession.resetForTest();
            flutterPrefs.edit()
                    .putString("flutter.token", "primary-tok")
                    .putString("flutter.Token", "secondary-tok")
                    .apply();
            java.lang.reflect.Field appCtxField = TdtuM3eSession.class.getDeclaredField("appContext");
            appCtxField.setAccessible(true);
            appCtxField.set(null, fakeContext);
            TdtuM3eSession.onExternalAuthKeyChanged("flutter.Token", "");
            assertTrue(TdtuM3eSession.isLoggedInFast());
            assertEquals("primary-tok", TdtuM3eSession.getToken());
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        } finally {
            TdtuM3eSession.resetForTest();
        }
    }

    @Test
    void multiCallFromCachePreservesStaleStateAndRespectsThirdOkFlag() {
        assertFalse(TdtuM3eApiClient.computeMultiCallFromCache(false, false, false, false));
        assertTrue(TdtuM3eApiClient.computeMultiCallFromCache(true, false, false, false));
        assertTrue(TdtuM3eApiClient.computeMultiCallFromCache(false, true, false, false));
        assertFalse(TdtuM3eApiClient.computeMultiCallFromCache(false, false, false, true));
        assertTrue(TdtuM3eApiClient.computeMultiCallFromCache(false, false, true, true));
        assertFalse(TdtuM3eApiClient.computeMultiCallFromCache(false, false, true, false));
    }

    @Test
    void authOverlaySnapshotAndInMemoryHelpersWorkWithoutDiskIo() {
        TdtuM3eSession.resetForTest();
        try {
            assertNull(TdtuM3eSession.getAuthOverlaySnapshot());

            TdtuM3eSession.initForTest("  tok-snap  ", "  dev-snap  ", "  523H0009  ", "", "");
            TdtuM3eSession.AuthOverlaySnapshot snap = TdtuM3eSession.getAuthOverlaySnapshot();
            assertNotNull(snap);
            assertEquals("tok-snap", snap.token);
            assertEquals("dev-snap", snap.deviceId);
            assertEquals("523H0009", snap.username);

            TdtuM3eSession.initForTest("tok-only", "", "", "", "");
            TdtuM3eSession.AuthOverlaySnapshot minimal = TdtuM3eSession.getAuthOverlaySnapshot();
            assertNotNull(minimal);
            assertEquals("tok-only", minimal.token);
            assertNull(minimal.deviceId);
            assertNull(minimal.username);

            TdtuM3eSession.setLanguageInMemoryOnly("en");
            assertEquals("en", TdtuM3eSession.getLanguage(null));
            assertEquals("en", TdtuM3eStrings.getLanguage());

            TdtuM3eSession.resetForTest();
            TdtuM3eSession.setGuestMode(null, true);
            assertTrue(TdtuM3eSession.isGuestMode());
            TdtuM3eSession.clearGuestModeInMemoryOnly();
            assertFalse(TdtuM3eSession.isGuestMode());
        } finally {
            TdtuM3eSession.resetForTest();
        }
    }

    @Test
    void parseNoticesHandlesLiveStudentNewsCamelCaseBilingualAndDaXemVariants() {
        String prevLang = TdtuM3eStrings.getLanguage();
        try {
            String json = "{\"lstThongBaoSinhVien\":["
                    + "{\"id\":101,\"tinTucID\":101,\"tieuDe\":\"Thong bao hoc phi\",\"tieuDeEn\":\"Tuition Notice\","
                    + "\"tomTatNoiDung\":\"Han dong\",\"tomTatNoiDungEn\":\"Due date\","
                    + "\"ngayDangStr\":\"18/12/2026\",\"tenDonViQuanLy\":\"Phong Tai Chinh\","
                    + "\"quanTrong\":true,\"daXem\":0,"
                    + "\"Url\":\"javascript:alert(1)\","
                    + "\"listFileDinhKem\":["
                    + "  {\"tenFile\":\"Huong dan\",\"tenFileEn\":\"Guide\",\"duongDanFile\":\"/uploads/guide.pdf\"},"
                    + "  {\"tenFile\":\"Bieu mau\",\"duongDanFile\":\"/sites/www/files/form.pdf\"},"
                    + "  {\"tenFile\":\"Bad\",\"duongDanFile\":\"javascript:alert(1)\"},"
                    + "  {\"tenFile\":\"Ctrl\",\"duongDanFile\":\"https://tdtu.edu.vn/a\\nb.pdf\"}"
                    + "]},"
                    + "{\"id\":102,\"tieuDe\":\"Thong bao khac\",\"ngayDangStr\":\"17/12/2026\",\"isPinned\":true,\"daXem\":false},"
                    + "{\"id\":103,\"tieuDe\":\"Da xem\",\"ngayDangStr\":\"16/12/2026\",\"daXem\":true}"
                    + "]}";

            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
            List<TdtuM3eModels.NoticeItem> viList = TdtuM3eModels.parseNotices(json, false, false);
            assertEquals(3, viList.size());
            assertEquals("101", viList.get(0).id);
            assertEquals("Thong bao hoc phi", viList.get(0).title);
            assertEquals("Han dong", viList.get(0).summary);
            assertEquals("Phong Tai Chinh", viList.get(0).department);
            assertTrue(viList.get(0).isImportant);
            assertTrue(viList.get(0).isUnread);
            assertEquals("", viList.get(0).detailUrl);
            assertEquals(2, viList.get(0).attachments.size());
            assertEquals("https://studentnews.tdtu.edu.vn/uploads/guide.pdf", viList.get(0).attachments.get(0).url);
            assertEquals("Huong dan", viList.get(0).attachments.get(0).name);
            assertEquals("https://tdtu.edu.vn/sites/www/files/form.pdf", viList.get(0).attachments.get(1).url);

            assertTrue(viList.get(1).isImportant);
            assertTrue(viList.get(1).isUnread);
            assertFalse(viList.get(2).isUnread);

            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_EN);
            List<TdtuM3eModels.NoticeItem> enList = TdtuM3eModels.parseNotices(json, false, false);
            assertEquals("Tuition Notice", enList.get(0).title);
            assertEquals("Due date", enList.get(0).summary);
            assertEquals("Guide", enList.get(0).attachments.get(0).name);
        } finally {
            TdtuM3eStrings.setLanguage(prevLang);
        }
    }

    @Test
    void parseNoticesPersonalInboxMergesLstNotificationAllWhenPrimaryEmptyAndDedupes() {
        String inboxJson = "{"
                + "\"lstNotification\":[],"
                + "\"lstNotificationAll\":["
                + "  {\"notificationId\":\"A1\",\"tieuDe\":\"Old notice 1\",\"ngayDangStr\":\"10/11/2026\",\"daXem\":true},"
                + "  {\"notificationId\":\"A2\",\"tieuDe\":\"Newer notice 2\",\"ngayDangStr\":\"15/12/2026\",\"daXem\":false}"
                + "]"
                + "}";
        List<TdtuM3eModels.NoticeItem> fromAllOnly = TdtuM3eModels.parseNotices(inboxJson, false, true);
        assertEquals(2, fromAllOnly.size());
        assertEquals("A2", fromAllOnly.get(0).id);
        assertTrue(fromAllOnly.get(0).isUnread);
        assertEquals("A1", fromAllOnly.get(1).id);

        String overlapJson = "{"
                + "\"lstNotification\":[{\"notificationId\":\"A2\",\"tieuDe\":\"Newer notice 2\",\"ngayDangStr\":\"15/12/2026\",\"daXem\":false,\"tomTatNoiDung\":\"Fresh summary\"}],"
                + "\"lstNotificationAll\":["
                + "  {\"notificationId\":\"A2\",\"tieuDe\":\"Newer notice 2\",\"ngayDangStr\":\"15/12/2026\",\"daXem\":true,\"tomTatNoiDung\":\"Short\"},"
                + "  {\"notificationId\":\"A1\",\"tieuDe\":\"Old notice 1\",\"ngayDangStr\":\"10/11/2026\",\"daXem\":true}"
                + "]"
                + "}";
        List<TdtuM3eModels.NoticeItem> merged = TdtuM3eModels.parseNotices(overlapJson, false, true);
        assertEquals(2, merged.size());
        assertEquals("A2", merged.get(0).id);
        assertEquals("Fresh summary", merged.get(0).summary);
        assertTrue(merged.get(0).isUnread);
    }

    @Test
    void parseNoticeDetailUnwrapsTaskResultEnvelopeAndDirectDto() {
        TdtuM3eModels.NoticeItem base = new TdtuM3eModels.NoticeItem(
                "555", "Title", "18/12/2026", "", "Dept", false, false, "", "", null, false);

        String wrappedTaskJson = "{\"thongBaoSinhVienChiTiet\":{\"result\":{"
                + "\"noiDung\":\"<p>Body from Task.Result</p>\","
                + "\"listFileDinhKem\":[{\"tenFile\":\"Doc\",\"duongDanFile\":\"/files/doc.pdf\"}]"
                + "}}}";
        TdtuM3eModels.NoticeItem wrapped = TdtuM3eModels.parseNoticeDetail(base, wrappedTaskJson);
        assertEquals("<p>Body from Task.Result</p>", wrapped.htmlContent);
        assertEquals(1, wrapped.attachments.size());
        assertEquals("https://studentnews.tdtu.edu.vn/files/doc.pdf", wrapped.attachments.get(0).url);

        String directDtoJson = "{\"thongBaoSinhVienChiTiet\":{"
                + "\"NoiDung\":\"<p>Direct DTO</p>\","
                + "\"lstFileDinhKem\":[{\"TenFile\":\"SitePDF\",\"duongDanFile\":\"/sites/www/a.pdf\"}]"
                + "}}";
        TdtuM3eModels.NoticeItem direct = TdtuM3eModels.parseNoticeDetail(base, directDtoJson);
        assertEquals("<p>Direct DTO</p>", direct.htmlContent);
        assertEquals("https://tdtu.edu.vn/sites/www/a.pdf", direct.attachments.get(0).url);
    }

    @Test
    void parseNoticeTopicsAndMergeNoticeListsWorkAsExpected() {
        String topicsJson = "{\"lstChuDe\":["
                + "{\"id\":10,\"ten\":\"Dang ky mon hoc\",\"ten_en\":\"Course Registration\",\"tongSo\":97,\"soLuongTinChuaXem\":2},"
                + "{\"id\":0,\"ten\":\"Invalid\",\"tongSo\":5},"
                + "{\"id\":11,\"ten\":\"\",\"ten_en\":\"\",\"tongSo\":3},"
                + "{\"id\":12,\"ten\":\"Hoc phi\",\"ten_en\":\"Tuition\",\"soLuong\":14}"
                + "]}";
        List<TdtuM3eModels.NoticeTopic> topics = TdtuM3eModels.parseNoticeTopics(topicsJson);
        assertEquals(2, topics.size());
        assertEquals(10, topics.get(0).id);
        assertEquals("Dang ky mon hoc", topics.get(0).localizedName(true));
        assertEquals("Course Registration", topics.get(0).localizedName(false));
        assertEquals(97, topics.get(0).count);
        assertEquals(2, topics.get(0).unreadCount);
        assertEquals(14, topics.get(1).count);

        TdtuM3eModels.NoticeItem n1 = new TdtuM3eModels.NoticeItem(
                "1", "Old", "01/10/2026", "", "Dept", false, false, "", "", null, false);
        TdtuM3eModels.NoticeItem n2 = new TdtuM3eModels.NoticeItem(
                "2", "New", "18/12/2026", "Longer summary", "", false, true, "", "", null, false);
        TdtuM3eModels.NoticeItem n2Dup = new TdtuM3eModels.NoticeItem(
                "2", "New", "18/12/2026", "Hi", "PĐT", true, false, "", "", null, false);
        TdtuM3eModels.NoticeItem noIdA = new TdtuM3eModels.NoticeItem(
                "", "Same Title", "12/11/2026", "", "", false, false, "", "", null, false);
        TdtuM3eModels.NoticeItem noIdB = new TdtuM3eModels.NoticeItem(
                "", "Same Title", "12/11/2026", "With summary", "", false, false, "", "", null, false);

        List<TdtuM3eModels.NoticeItem> merged = TdtuM3eModels.mergeNoticeLists(
                Arrays.asList(n1, n2, noIdA),
                Arrays.asList(n2Dup, noIdB)
        );
        assertEquals(3, merged.size());
        assertEquals("2", merged.get(0).id);
        assertEquals("Longer summary", merged.get(0).summary);
        assertEquals("PĐT", merged.get(0).department);
        assertTrue(merged.get(0).isImportant);
        assertTrue(merged.get(0).isUnread);
        assertEquals("Same Title", merged.get(1).title);
        assertEquals("With summary", merged.get(1).summary);
        assertEquals("1", merged.get(2).id);
    }

    @Test
    void sortTopicsByActivityOrdersByCountUnreadAndLocalizedName() {
        List<TdtuM3eModels.NoticeTopic> input = Arrays.asList(
                new TdtuM3eModels.NoticeTopic(1, "Bảo hiểm y tế", "Health Insurance", 7, 0),
                new TdtuM3eModels.NoticeTopic(2, "Đăng ký môn học", "Course Registration", 97, 1),
                new TdtuM3eModels.NoticeTopic(3, "Học phí", "Tuition", 14, 0),
                new TdtuM3eModels.NoticeTopic(4, "Học vụ", "Academic", 14, 3),
                new TdtuM3eModels.NoticeTopic(5, "Cơ sở vật chất", "Facilities", 7, 0),
                new TdtuM3eModels.NoticeTopic(2, "Duplicate", "Duplicate", 999, 99),
                new TdtuM3eModels.NoticeTopic(0, "Invalid", "Invalid", 500, 0),
                new TdtuM3eModels.NoticeTopic(9, "", "", 500, 0)
        );

        List<TdtuM3eModels.NoticeTopic> viSorted = TdtuM3eModels.sortTopicsByActivity(input, true);
        assertEquals(5, viSorted.size());
        assertEquals(Arrays.asList(2, 4, 3, 1, 5), Arrays.asList(
                viSorted.get(0).id, viSorted.get(1).id, viSorted.get(2).id, viSorted.get(3).id, viSorted.get(4).id));

        List<TdtuM3eModels.NoticeTopic> enSorted = TdtuM3eModels.sortTopicsByActivity(input, false);
        assertEquals(5, enSorted.size());
        assertEquals(Arrays.asList(2, 4, 3, 5, 1), Arrays.asList(
                enSorted.get(0).id, enSorted.get(1).id, enSorted.get(2).id, enSorted.get(3).id, enSorted.get(4).id));

        assertTrue(TdtuM3eModels.sortTopicsByActivity(null, true).isEmpty());
        assertTrue(TdtuM3eModels.sortTopicsByActivity(Collections.<TdtuM3eModels.NoticeTopic>emptyList(), false).isEmpty());
    }

    @Test
    void selectQuickTopicsPromotesDeepSelectionWithoutReorderingVisibleChips() {
        List<TdtuM3eModels.NoticeTopic> sorted = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            sorted.add(new TdtuM3eModels.NoticeTopic(i, "Topic " + i, "Topic " + i, 100 - i, 0));
        }

        List<TdtuM3eModels.NoticeTopic> def = TdtuM3eModels.selectQuickTopics(sorted, 0, 6);
        assertEquals(6, def.size());
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6), Arrays.asList(
                def.get(0).id, def.get(1).id, def.get(2).id, def.get(3).id, def.get(4).id, def.get(5).id));

        List<TdtuM3eModels.NoticeTopic> alreadyVisible = TdtuM3eModels.selectQuickTopics(sorted, 4, 6);
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6), Arrays.asList(
                alreadyVisible.get(0).id, alreadyVisible.get(1).id, alreadyVisible.get(2).id,
                alreadyVisible.get(3).id, alreadyVisible.get(4).id, alreadyVisible.get(5).id));

        List<TdtuM3eModels.NoticeTopic> promoted = TdtuM3eModels.selectQuickTopics(sorted, 8, 6);
        assertEquals(6, promoted.size());
        assertEquals(Arrays.asList(8, 1, 2, 3, 4, 5), Arrays.asList(
                promoted.get(0).id, promoted.get(1).id, promoted.get(2).id,
                promoted.get(3).id, promoted.get(4).id, promoted.get(5).id));

        List<TdtuM3eModels.NoticeTopic> missing = TdtuM3eModels.selectQuickTopics(sorted, 999, 6);
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6), Arrays.asList(
                missing.get(0).id, missing.get(1).id, missing.get(2).id,
                missing.get(3).id, missing.get(4).id, missing.get(5).id));

        assertTrue(TdtuM3eModels.selectQuickTopics(null, 1, 6).isEmpty());
        assertTrue(TdtuM3eModels.selectQuickTopics(Collections.<TdtuM3eModels.NoticeTopic>emptyList(), 1, 6).isEmpty());
        assertTrue(TdtuM3eModels.selectQuickTopics(sorted, 1, 0).isEmpty());
    }

    @Test
    void noticesFilterAndNewsStringsAreSymmetricAndEmojiFree() {
        String[] keys = {
                "notices_topic_picker_title",
                "notices_topic_picker_cd",
                "notices_topic_all_sub",
                "notices_topic_latest_sub",
                "notices_topic_count_fmt",
                "notices_topic_count_unread_fmt",
                "notices_topic_more_fmt",
                "news_more_stories",
                "news_read_cta"
        };
        for (String key : keys) {
            String vi = TdtuM3eStrings.get(key, true);
            String en = TdtuM3eStrings.get(key, false);
            assertFalse(vi.trim().isEmpty(), "Empty VI for " + key);
            assertFalse(en.trim().isEmpty(), "Empty EN for " + key);
            assertFalse(containsSurrogateEmoji(vi), "Emoji found in VI for " + key);
            assertFalse(containsSurrogateEmoji(en), "Emoji found in EN for " + key);
        }
        String prevLang = TdtuM3eStrings.getLanguage();
        try {
            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
            assertEquals("14 thông báo", TdtuM3eStrings.format("notices_topic_count_fmt", 14));
            assertEquals("14 thông báo · 2 chưa đọc", TdtuM3eStrings.format("notices_topic_count_unread_fmt", 14, 2));
            assertEquals("Tất cả (25)", TdtuM3eStrings.format("notices_topic_more_fmt", 25));

            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_EN);
            assertEquals("14 notices", TdtuM3eStrings.format("notices_topic_count_fmt", 14));
            assertEquals("14 notices · 2 unread", TdtuM3eStrings.format("notices_topic_count_unread_fmt", 14, 2));
            assertEquals("All (25)", TdtuM3eStrings.format("notices_topic_more_fmt", 25));
        } finally {
            TdtuM3eStrings.setLanguage(prevLang);
        }
    }

    @Test
    void tertiarySegmentAccentColorsMeetWcagAcrossAllPalettes() {
        String[] schemes = {
                M3eColorScheme.SCHEME_DYNAMIC,
                M3eColorScheme.SCHEME_TDTU_EXPRESSIVE,
                M3eColorScheme.SCHEME_BOTANICAL_SAGE,
                M3eColorScheme.SCHEME_SUNSET_IRIS,
        };
        String[] modes = {M3eColorScheme.MODE_DARK, M3eColorScheme.MODE_LIGHT};
        for (String schemeId : schemes) {
            for (String mode : modes) {
                M3eColorScheme s = M3eColorScheme.resolve(null, schemeId, mode, M3eColorScheme.MODE_DARK.equals(mode));
                String ctx = schemeId + "/" + mode + " ";
                assertContrastAtLeast(4.5, s.onTertiary, s.tertiary, ctx + "onTertiary/tertiary");
                assertContrastAtLeast(4.5, s.onTertiaryContainer, s.tertiaryContainer, ctx + "onTertiaryContainer/tertiaryContainer");
            }
        }
    }

    private static boolean containsSurrogateEmoji(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isSurrogate(s.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    @Test
    void parseNewsAndDetailHtmlHandleLiveShapeNestedDivsAndRejectUnsafeValues() {
        String newsJson = "["
                + "{"
                + "  \"ID\": 42,"
                + "  \"Title\": {\"A\": {\"Href\": \"/tin-tuc/2026-12/le-ky-ket\", \"Text\": \"Le ky ket &amp; hop tac\"}},"
                + "  \"Link\": \"%3Ca+href%3D%22/bad%22%3Ebad%3C/a%3E\","
                + "  \"ImageUrl\": \"https://tdtu.edu.vn/sites/www/files/cover.png\","
                + "  \"Description\": \"<div class='post-body'><div class='inner'><p>Noi dung <b>tom tat</b> chi tiet.</p></div></div>\","
                + "  \"PubDate\": \"Sat, 12/19/2026 - 12:45\""
                + "},"
                + "{"
                + "  \"ID\": 43,"
                + "  \"Title\": {\"A\": {\"Href\": \"https://evil.example/phish\", \"Text\": \"Fallback img\"}},"
                + "  \"ImageUrl\": \"http://insecure.example/a.png\","
                + "  \"Description\": \"<img src=\\\"https://tdtu.edu.vn/sites/www/files/inline.jpg\\\"/><div class='post-body'>Short body</div>\","
                + "  \"PubDate\": \"Mon, 19/12/2026\""
                + "},"
                + "{"
                + "  \"ID\": 44,"
                + "  \"Title\": {\"A\": {\"Href\": \"/tin-tuc/bad-img\", \"Text\": \"Bad image host\"}},"
                + "  \"ImageUrl\": \"https://user@tdtu.edu.vn/x.png\","
                + "  \"Description\": \"<div class='post-body'>Body</div>\","
                + "  \"PubDate\": \"2026-12-15T00:00:00\""
                + "}"
                + "]";

        List<TdtuM3eModels.NewsItem> news = TdtuM3eModels.parseNews(newsJson);
        assertEquals(3, news.size());

        assertEquals("42", news.get(0).id);
        assertEquals("Le ky ket & hop tac", news.get(0).title);
        assertEquals("/tin-tuc/2026-12/le-ky-ket", news.get(0).articlePath);
        assertEquals("https://tdtu.edu.vn/tin-tuc/2026-12/le-ky-ket", news.get(0).detailUrl());
        assertEquals("https://tdtu.edu.vn/sites/www/files/cover.png", news.get(0).imageUrl);
        assertEquals("Noi dung tom tat chi tiet.", news.get(0).summary);
        assertEquals("19/12/2026", news.get(0).dateStr);

        assertEquals("", news.get(1).articlePath);
        assertEquals("", news.get(1).detailUrl());
        assertEquals("https://tdtu.edu.vn/sites/www/files/inline.jpg", news.get(1).imageUrl);
        assertEquals("19/12/2026", news.get(1).dateStr);

        assertEquals("", news.get(2).imageUrl);
        assertEquals("15/12/2026", news.get(2).dateStr);

        assertEquals("", TdtuM3eModels.parseNewsDetailHtml(""));
        assertEquals("", TdtuM3eModels.parseNewsDetailHtml("Not found"));
        assertEquals("", TdtuM3eModels.parseNewsDetailHtml("<meta name=\"x\" content=\"Not found\">"));
        assertEquals("<p>Article body</p>", TdtuM3eModels.parseNewsDetailHtml("  <p>Article body</p>  "));
    }

    @Test
    void imageLoaderUrlValidationAndInSampleSizeEnforceSafetyBounds() {
        assertTrue(M3eImageLoader.isSafeImageUrl("https://tdtu.edu.vn/sites/www/files/a.png"));
        assertFalse(M3eImageLoader.isSafeImageUrl(null));
        assertFalse(M3eImageLoader.isSafeImageUrl(""));
        assertFalse(M3eImageLoader.isSafeImageUrl("http://tdtu.edu.vn/a.png"));
        assertFalse(M3eImageLoader.isSafeImageUrl("file:///etc/passwd"));
        assertFalse(M3eImageLoader.isSafeImageUrl("javascript:alert(1)"));
        assertFalse(M3eImageLoader.isSafeImageUrl("https://user:pass@tdtu.edu.vn/a.png"));
        assertFalse(M3eImageLoader.isSafeImageUrl("https://tdtu.edu.vn/a\nb.png"));
        assertFalse(M3eImageLoader.isSafeImageUrl("https://"));

        assertEquals(1, M3eImageLoader.computeInSampleSize(400, 300, 400, 300));
        assertEquals(1, M3eImageLoader.computeInSampleSize(0, 0, 200, 200));
        int sample = M3eImageLoader.computeInSampleSize(2400, 1600, 400, 225);
        assertTrue(sample >= 2 && (sample & (sample - 1)) == 0,
                "Expected power-of-two inSampleSize >= 2, got " + sample);
    }

    @Test
    void drlBundleCapsEachCategoryAt20AndGroupsActivitiesIntoCategoriesIIThroughVII() {
        List<TdtuM3eModels.DrlTermData> terms = Collections.singletonList(
                new TdtuM3eModels.DrlTermData("20261", "Học kỳ 1 2026-2027", "Semester 1 2026-2027")
        );
        String scoresJson = "{"
                + "\"listMucSuKien\":["
                + "  {\"Muc\":\"VII\",\"MucID\":\"VII\",\"MaxDiem\":20,\"Ten\":\"Điểm thưởng\",\"Ten_En\":\"\"},"
                + "  {\"Muc\":\"II\",\"MucID\":\"II\",\"MaxDiem\":20,\"Ten\":\"Học tập\",\"Ten_En\":\"\"},"
                + "  {\"Muc\":\"V\",\"MucID\":\"V\",\"MaxDiem\":20,\"Ten\":\"Cộng đồng\",\"Ten_En\":\"\"},"
                + "  {\"Muc\":\"IV\",\"MucID\":\"IV\",\"MaxDiem\":20,\"Ten\":\"Chính trị xã hội\",\"Ten_En\":\"\"},"
                + "  {\"Muc\":\"VI\",\"MucID\":\"VI\",\"MaxDiem\":20,\"Ten\":\"Tiên phong\",\"Ten_En\":\"\"},"
                + "  {\"Muc\":\"III\",\"MucID\":\"III\",\"MaxDiem\":20,\"Ten\":\"Nội quy\",\"Ten_En\":\"\"}"
                + "],"
                + "\"listKetQua\":["
                + "  {\"MucID\":\"II\",\"MaSuKien\":0,\"NoiDungDanhGia\":\"Kết quả học tập\",\"Diem\":0,\"LyDo\":\"Đạt yêu cầu\",\"DiemTong\":68,\"XepLoai\":\"Khá\"},"
                + "  {\"MucID\":\"II\",\"MaSuKien\":45390,\"NoiDungDanhGia\":\"Hội thảo AI\",\"Diem\":5,\"LyDo\":\"Tham gia đầy đủ\",\"DiemTong\":68},"
                + "  {\"MucID\":\"II\",\"MaSuKien\":45391,\"NoiDungDanhGia\":\"Seminar Backend\",\"Diem\":14,\"LyDo\":\"Hoàn thành\",\"DiemTong\":68},"
                + "  {\"MucID\":\"III\",\"MaSuKien\":0,\"NoiDungDanhGia\":\"Vi phạm kỷ luật\",\"Diem\":20,\"LyDo\":\"Không vi phạm\",\"DiemTong\":68},"
                + "  {\"MucID\":\"IV\",\"MaSuKien\":45401,\"NoiDungDanhGia\":\"Chiến dịch A\",\"Diem\":15,\"LyDo\":\"Đạt\",\"DiemTong\":68},"
                + "  {\"MucID\":\"IV\",\"MaSuKien\":45402,\"NoiDungDanhGia\":\"Chiến dịch B\",\"Diem\":15,\"LyDo\":\"Đạt\",\"DiemTong\":68},"
                + "  {\"MucID\":\"IV\",\"MaSuKien\":45403,\"NoiDungDanhGia\":\"Chiến dịch C\",\"Diem\":19,\"LyDo\":\"Đạt\",\"DiemTong\":68},"
                + "  {\"MucID\":\"V\",\"MaSuKien\":46001,\"NoiDungDanhGia\":\"Hiến máu nhân đạo\",\"Diem\":9,\"LyDo\":\"Đã tham gia\",\"DiemTong\":68}"
                + "]"
                + "}";
        String activitiesJson = "{"
                + "\"listSuKien\":["
                + "  {\"SuKienID\":45390,\"MaSuKien\":\"EV45390\",\"TenSuKien\":\"Hội thảo AI 2026\",\"ThoiGianToChucStr\":\"12/11/2026\",\"Muc\":\"Mục II\",\"DiemCong\":5,\"IsThamGia\":true},"
                + "  {\"SuKienID\":45802,\"MaSuKien\":\"EV45802\",\"TenSuKien\":\"Giải chạy bộ sinh viên\",\"ThoiGianToChucStr\":\"18/12/2026\",\"Muc\":\"IV\",\"Diem\":3,\"IsThamGia\":true}"
                + "]"
                + "}";

        TdtuM3eModels.DrlBundle viBundle = TdtuM3eModels.parseDrlBundle(
                terms, terms.get(0), scoresJson, activitiesJson, true);
        assertEquals(6, viBundle.categories.size());
        assertEquals("II", viBundle.categories.get(0).id);
        assertEquals("III", viBundle.categories.get(1).id);
        assertEquals("IV", viBundle.categories.get(2).id);
        assertEquals("V", viBundle.categories.get(3).id);
        assertEquals("VI", viBundle.categories.get(4).id);
        assertEquals("VII", viBundle.categories.get(5).id);
        assertEquals(68.0d, viBundle.totalScore, 0.001d);
        assertTrue(viBundle.uncategorizedActivities.isEmpty());

        // II: 19.0 raw/total, not capped, eval row at head, 45390 deduped & enriched with LyDo
        TdtuM3eModels.DrlCategoryItem catII = viBundle.categories.get(0);
        assertEquals(19.0d, catII.total, 0.001d);
        assertEquals(19.0d, catII.rawTotal, 0.001d);
        assertFalse(catII.isCapped());
        assertEquals(3, catII.activities.size());
        assertEquals("Kết quả học tập", catII.activities.get(0).name);
        assertTrue(catII.activities.get(0).isEvaluationEntry);
        int count45390 = 0;
        TdtuM3eModels.DrlActivityItem ev45390 = null;
        for (TdtuM3eModels.DrlActivityItem item : catII.activities) {
            if ("45390".equals(item.id)) {
                count45390++;
                ev45390 = item;
            }
        }
        assertEquals(1, count45390);
        assertNotNull(ev45390);
        assertEquals("Hội thảo AI 2026", ev45390.name);
        assertEquals("12/11/2026", ev45390.startStr);
        assertEquals("Tham gia đầy đủ", ev45390.result);

        // III: 20.0 total, not capped, contains "Vi phạm kỷ luật" (+20 eval row)
        TdtuM3eModels.DrlCategoryItem catIII = viBundle.categories.get(1);
        assertEquals(20.0d, catIII.total, 0.001d);
        assertFalse(catIII.isCapped());
        assertEquals(1, catIII.activities.size());
        assertEquals("Vi phạm kỷ luật", catIII.activities.get(0).name);
        assertEquals(20.0d, catIII.activities.get(0).bonus, 0.001d);
        assertTrue(catIII.activities.get(0).isEvaluationEntry);

        // IV: 49.0 raw capped at 20.0 (+29.0 overflow), includes un-synced 45802 without inflating official score
        TdtuM3eModels.DrlCategoryItem catIV = viBundle.categories.get(2);
        assertEquals(20.0d, catIV.total, 0.001d);
        assertEquals(20.0d, catIV.maxScore, 0.001d);
        assertEquals(49.0d, catIV.rawTotal, 0.001d);
        assertEquals(29.0d, catIV.overflowPoints, 0.001d);
        assertTrue(catIV.isCapped());
        boolean found45802 = false;
        for (TdtuM3eModels.DrlActivityItem item : catIV.activities) {
            if ("45802".equals(item.id)) {
                found45802 = true;
            }
        }
        assertTrue(found45802, "Un-synced event 45802 must appear under category IV");

        // V, VI, VII
        assertEquals(9.0d, viBundle.categories.get(3).total, 0.001d);
        assertEquals(0.0d, viBundle.categories.get(4).total, 0.001d);
        assertTrue(viBundle.categories.get(4).activities.isEmpty());
        assertEquals(0.0d, viBundle.categories.get(5).total, 0.001d);
        assertTrue(viBundle.categories.get(5).activities.isEmpty());

        // English fallback works even when Ten_En is "" and global language stays VI
        TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
        TdtuM3eModels.DrlBundle enBundle = TdtuM3eModels.parseDrlBundle(
                terms, terms.get(0), scoresJson, activitiesJson, false);
        assertEquals(TdtuM3eStrings.get("drl_cat_fallback_ii", false), enBundle.categories.get(0).shortName);
        assertEquals(TdtuM3eStrings.get("drl_cat_fallback_iii", false), enBundle.categories.get(1).shortName);
        assertEquals(TdtuM3eStrings.get("drl_cat_fallback_iv", false), enBundle.categories.get(2).shortName);
        assertEquals(TdtuM3eStrings.get("drl_cat_fallback_v", false), enBundle.categories.get(3).shortName);
        assertEquals(TdtuM3eStrings.get("drl_cat_fallback_vi", false), enBundle.categories.get(4).shortName);
        assertEquals(TdtuM3eStrings.get("drl_cat_fallback_vii", false), enBundle.categories.get(5).shortName);
        for (TdtuM3eModels.DrlCategoryItem cat : enBundle.categories) {
            assertFalse(cat.shortName.isEmpty());
        }
    }

    @Test
    void drlBundleFallbackTotalUsesCappedScoresAndPreservesUncategorizedActivities() {
        List<TdtuM3eModels.DrlTermData> terms = Collections.singletonList(
                new TdtuM3eModels.DrlTermData("20261", "Học kỳ 1 2026-2027", "Semester 1 2026-2027")
        );
        String scoresJson = "{"
                + "\"listMucSuKien\":["
                + "  {\"Muc\":\"IV\",\"MucID\":\"IV\",\"MaxDiem\":20,\"Ten\":\"Chính trị xã hội\",\"Ten_En\":\"\"},"
                + "  {\"Muc\":\"V\",\"MucID\":\"V\",\"MaxDiem\":20,\"Ten\":\"Cộng đồng\",\"Ten_En\":\"\"}"
                + "],"
                + "\"listKetQua\":["
                + "  {\"MucID\":\"IV\",\"MaSuKien\":101,\"NoiDungDanhGia\":\"Hoạt động phong trào\",\"Diem\":35},"
                + "  {\"MucID\":\"V\",\"MaSuKien\":102,\"NoiDungDanhGia\":\"Tình nguyện\",\"Diem\":12}"
                + "]"
                + "}";
        String activitiesJson = "{"
                + "\"listSuKien\":["
                + "  {\"SuKienID\":99999,\"MaSuKien\":\"EVX\",\"TenSuKien\":\"External Talk\",\"Muc\":\"OTHER\",\"Diem\":2,\"IsThamGia\":true}"
                + "]"
                + "}";

        TdtuM3eModels.DrlBundle bundle = TdtuM3eModels.parseDrlBundle(
                terms, terms.get(0), scoresJson, activitiesJson, true);
        assertEquals(32.0d, bundle.totalScore, 0.001d);
        assertTrue(bundle.totalScore <= 100.0d);
        assertEquals(20.0d, bundle.categories.get(0).total, 0.001d);
        assertEquals(35.0d, bundle.categories.get(0).rawTotal, 0.001d);
        assertEquals(15.0d, bundle.categories.get(0).overflowPoints, 0.001d);
        assertTrue(bundle.categories.get(0).isCapped());
        assertEquals(12.0d, bundle.categories.get(1).total, 0.001d);
        assertFalse(bundle.categories.get(1).isCapped());
        assertEquals(1, bundle.uncategorizedActivities.size());
        assertEquals("99999", bundle.uncategorizedActivities.get(0).id);
        assertEquals("OTHER", bundle.uncategorizedActivities.get(0).categoryId);
    }

    @Test
    void drlBundleHandlesEdgeCasesTongDiemCollisionUnsyncedEmptyCatBonusWithoutTotalAndPenalties() {
        List<TdtuM3eModels.DrlTermData> terms = Collections.singletonList(
                new TdtuM3eModels.DrlTermData("20261", "Học kỳ 1 2026-2027", "Semester 1 2026-2027")
        );
        String scoresJson = "{"
                + "\"listMucSuKien\":["
                + "  {\"Muc\":\"II\",\"MucID\":\"II\",\"MaxDiem\":20,\"Ten\":\"Học tập\",\"Ten_En\":\"\"},"
                + "  {\"Muc\":\"III\",\"MucID\":\"III\",\"MaxDiem\":20,\"Ten\":\"Nội quy\",\"Ten_En\":\"\"},"
                + "  {\"Muc\":\"IV\",\"MucID\":\"IV\",\"MaxDiem\":20,\"Ten\":\"Chính trị xã hội\",\"Ten_En\":\"\","
                + "   \"DiemCong\":18,\"DiemTru\":2},"
                + "  {\"Muc\":\"V\",\"MucID\":\"V\",\"MaxDiem\":20,\"Ten\":\"Cộng đồng\",\"Ten_En\":\"\"},"
                + "  {\"Muc\":\"VI\",\"MucID\":\"VI\",\"MaxDiem\":20,\"Ten\":\"Tiên phong\",\"Ten_En\":\"\"}"
                + "],"
                + "\"listKetQua\":["
                + "  {\"MucID\":\"II\",\"MaSuKien\":201,\"NoiDungDanhGia\":\"Hội thảo\",\"Diem\":10,\"TongDiem\":10},"
                + "  {\"MucID\":\"III\",\"MaSuKien\":0,\"NoiDungDanhGia\":\"Điểm chuẩn\",\"Diem\":20,\"TongDiem\":20},"
                + "  {\"MucID\":\"III\",\"MaSuKien\":0,\"NoiDungDanhGia\":\"Trừ vi phạm\",\"Diem\":-5,\"TongDiem\":15},"
                + "  {\"MucID\":\"V\",\"MaSuKien\":202,\"NoiDungDanhGia\":\"Tình nguyện\",\"Diem\":8,\"TongDiem\":8}"
                + "]"
                + "}";
        String activitiesJson = "{"
                + "\"listSuKien\":["
                + "  {\"SuKienID\":70001,\"MaSuKien\":\"EV70001\",\"TenSuKien\":\"Hoạt động chưa đồng bộ\",\"Muc\":\"VI\",\"Diem\":4,\"IsThamGia\":true}"
                + "]"
                + "}";

        TdtuM3eModels.DrlBundle bundle = TdtuM3eModels.parseDrlBundle(
                terms, terms.get(0), scoresJson, activitiesJson, true);

        // TongDiem on listKetQua rows must NOT lock totalScore to row 1 (10.0)
        assertEquals(49.0d, bundle.totalScore, 0.001d);

        // II: uses agg (10.0) and displayShortName(false) resolves English fallback even when parsed with vi=true
        TdtuM3eModels.DrlCategoryItem catII = bundle.categories.get(0);
        assertEquals(10.0d, catII.total, 0.001d);
        assertEquals("Học tập", catII.shortName);
        assertEquals(TdtuM3eStrings.get("drl_cat_fallback_ii", false), catII.displayShortName(false));
        assertEquals("Học tập", catII.displayShortName(true));

        // III: Diem 20 + Diem -5 => bonus 20, penalty 5, total 15
        TdtuM3eModels.DrlCategoryItem catIII = bundle.categories.get(1);
        assertEquals(20.0d, catIII.bonus, 0.001d);
        assertEquals(5.0d, catIII.penalty, 0.001d);
        assertEquals(15.0d, catIII.rawTotal, 0.001d);
        assertEquals(15.0d, catIII.total, 0.001d);

        // IV: DiemCong 18, DiemTru 2 without TongDiem => total 16
        TdtuM3eModels.DrlCategoryItem catIV = bundle.categories.get(2);
        assertEquals(18.0d, catIV.bonus, 0.001d);
        assertEquals(2.0d, catIV.penalty, 0.001d);
        assertEquals(16.0d, catIV.rawTotal, 0.001d);
        assertEquals(16.0d, catIV.total, 0.001d);

        // V: uses agg (8.0)
        TdtuM3eModels.DrlCategoryItem catV = bundle.categories.get(3);
        assertEquals(8.0d, catV.total, 0.001d);

        // VI: scoreByMuc is non-empty (II..V), so un-synced listSuKien item is listed while total stays 0
        TdtuM3eModels.DrlCategoryItem catVI = bundle.categories.get(4);
        assertEquals(0.0d, catVI.total, 0.001d);
        assertEquals(0.0d, catVI.rawTotal, 0.001d);
        assertEquals(1, catVI.activities.size());
        assertEquals("70001", catVI.activities.get(0).id);
    }

    @Test
    void selectPreferredDrlTermRespectsDefaultSemesterAndNhhkOrder() {
        assertNull(TdtuM3eModels.selectPreferredDrlTerm(null, "auto"));
        assertNull(TdtuM3eModels.selectPreferredDrlTerm(Collections.<TdtuM3eModels.DrlTermData>emptyList(), "hk1"));

        TdtuM3eModels.DrlTermData t20262 = new TdtuM3eModels.DrlTermData(
                "20262", "H\u1ecdc k\u1ef3 2 2026-2027", "2nd Semester 2026-2027");
        TdtuM3eModels.DrlTermData t20251 = new TdtuM3eModels.DrlTermData(
                "20251", "H\u1ecdc k\u1ef3 1 2025-2026", "1st Semester 2025-2026");
        TdtuM3eModels.DrlTermData t20261 = new TdtuM3eModels.DrlTermData(
                "20261", "H\u1ecdc k\u1ef3 1 2026-2027", "1st Semester 2026-2027");
        TdtuM3eModels.DrlTermData t20253 = new TdtuM3eModels.DrlTermData(
                "20253", "H\u1ecdc k\u1ef3 h\u00e8 2025-2026", "Summer Semester 2025-2026");

        List<TdtuM3eModels.DrlTermData> terms = Arrays.asList(t20262, t20251, t20261, t20253);
        assertEquals("20261", TdtuM3eModels.selectPreferredDrlTerm(terms, "hk1").nhhk);
        assertEquals("20262", TdtuM3eModels.selectPreferredDrlTerm(terms, "hk2").nhhk);
        assertEquals("20253", TdtuM3eModels.selectPreferredDrlTerm(terms, "hk_he").nhhk);
        assertEquals("20253", TdtuM3eModels.selectPreferredDrlTerm(terms, "hk3").nhhk);
        assertEquals("20262", TdtuM3eModels.selectPreferredDrlTerm(terms, "auto").nhhk);

        // Fallback to first non-null term when no summer term exists
        List<TdtuM3eModels.DrlTermData> noSummer = Arrays.asList(t20262, t20261, t20251);
        assertEquals("20262", TdtuM3eModels.selectPreferredDrlTerm(noSummer, "hk_he").nhhk);
        assertEquals("20262", TdtuM3eModels.selectPreferredDrlTerm(noSummer, "hk3").nhhk);
    }

    @Test
    void tuitionTermsPreferDatabaseIdOverSemesterPart() {
        String raw = "{\"result\":\"OK\",\"terms\":[{"
                + "\"ID\":111,\"Semester\":0,\"Year\":0,"
                + "\"DisplayName\":\"H\\u1ecdc k\\u1ef3 1/ 2026 - 2027 | 1st semester/2026 - 2027\","
                + "\"strYear\":\"2026\",\"TermID\":1,\"intTermID\":0"
                + "}]}";
        List<TdtuM3eModels.TermData> tuitionTerms = TdtuM3eModels.parseTuitionTerms(raw);
        assertEquals(1, tuitionTerms.size());
        assertEquals("111", tuitionTerms.get(0).termId);
        assertEquals("2026", tuitionTerms.get(0).year);

        List<TdtuM3eModels.TermData> scheduleTerms = TdtuM3eModels.parseTerms(raw);
        assertEquals(1, scheduleTerms.size());
        assertEquals("1", scheduleTerms.get(0).termId);
    }

    @Test
    void parseTuitionSummaryPreservesSignedRemainAndLiveFields() {
        String raw = "{\"result\":\"OK\",\"lstStudentTuition\":[{"
                + "\"ID\":2590524,\"SubTotal\":24950000,\"DebtBefore\":0,\"Decrease\":0,"
                + "\"Total\":24950000,\"Paid\":29620000,\"Remain\":-4670000,"
                + "\"StrTotal\":\"24,950,000\",\"StrSubTotal\":\"24,950,000\","
                + "\"StrDebtBefore\":\"0\",\"StrDecrease\":\"0\",\"StrPaid\":\"29,620,000\","
                + "\"StrRemain\":\"-4,670,000\","
                + "\"StrThoiGianCapNhatSauCung\":\"20:16:21 08/12/2026\","
                + "\"StrThoiGianCapNhatSauCung_EN\":\"20:16:21 on 08 December 2026\","
                + "\"StrNgayBatDau\":\"01/09/2026\",\"StrNgayKetThuc\":\"30/09/2026\","
                + "\"Note\":\"Ghi chu thu\",\"NoteBilling\":\"Dot 1\",\"IsBillingQuaHan\":true"
                + "}],\"LuuY\":\"L\\u01b0u \\u00fd: kiem tra <a href=\\\"https://stdportal.tdtu.edu.vn/\\\">Cong thong tin</a>.<br/>Note: check portal.\"}";
        TdtuM3eModels.TuitionSummaryData s = TdtuM3eModels.parseTuitionSummary("111", raw);
        assertNotNull(s);
        assertTrue(s.hasRecord);
        assertEquals("111", s.termId);
        assertEquals(24950000d, s.subTotal, 0.01d);
        assertEquals(0d, s.oldDebt, 0.01d);
        assertEquals(0d, s.discount, 0.01d);
        assertEquals(24950000d, s.totalFee, 0.01d);
        assertEquals(29620000d, s.paidAmount, 0.01d);
        assertEquals(-4670000d, s.remainingAmount, 0.01d);
        assertEquals("20:16:21 08/12/2026", s.updatedAtVi);
        assertEquals("20:16:21 on 08 December 2026", s.updatedAtEn);
        assertEquals("01/09/2026", s.startDate);
        assertEquals("30/09/2026", s.endDate);
        assertEquals("Ghi chu thu", s.note);
        assertEquals("Dot 1", s.noteBilling);
        assertTrue(s.isOverdue);
        assertTrue(s.noticeHtml.contains("stdportal.tdtu.edu.vn"));
    }

    @Test
    void parseTuitionSummaryEmptyArrayReturnsNoRecordWithNotice() {
        String raw = "{\"result\":\"OK\",\"lstStudentTuition\":[],\"LuuY\":\"L\\u01b0u \\u00fd: test<br/>Note: test\"}";
        TdtuM3eModels.TuitionSummaryData s = TdtuM3eModels.parseTuitionSummary("111", raw);
        assertNotNull(s);
        assertFalse(s.hasRecord);
        assertEquals("111", s.termId);
        assertEquals(0d, s.totalFee, 0.01d);
        assertEquals(0d, s.remainingAmount, 0.01d);
        assertTrue(s.noticeHtml.contains("L\u01b0u \u00fd: test"));

        String nullRaw = "{\"result\":\"OK\",\"lstStudentTuition\":null,\"LuuY\":\"L\\u01b0u \\u00fd: null test\"}";
        TdtuM3eModels.TuitionSummaryData sNull = TdtuM3eModels.parseTuitionSummary("111", nullRaw);
        assertNotNull(sNull);
        assertFalse(sNull.hasRecord);
        assertTrue(sNull.noticeHtml.contains("null test"));
    }

    @Test
    void parsePaymentReceiptsBundleExtractsTxIdMethodCodeAndGuide() {
        String raw = "{\"result\":\"OK\",\"lstChiTietThanhToan\":[{"
                + "\"ID\":\"000020260815185228111HP1000068\",\"TotalCost\":29620000,"
                + "\"PaidDate\":\"2026-08-14T00:00:00\",\"StrPaidDate\":\"14/08/2026\","
                + "\"HinhThucThanhToanID\":\"CK\",\"StrTotalCost\":\"29,620,000\""
                + "}],\"HuongDanThanhToan\":\"<p>TM: tien mat. CK: Chuyen khoan | TM - Cash; CK: Transfer</p>\"}";
        TdtuM3eModels.TuitionPaymentsData bundle = TdtuM3eModels.parsePaymentReceiptsBundle(raw);
        assertEquals(1, bundle.receipts.size());
        TdtuM3eModels.PaymentReceiptItem r = bundle.receipts.get(0);
        assertEquals("000020260815185228111HP1000068", r.transactionId);
        assertEquals("CK", r.methodCode);
        assertEquals(29620000d, r.amount, 0.01d);
        assertEquals("14/08/2026", r.dateStr);
        assertTrue(bundle.paymentGuideHtml.contains("CK: Chuyen khoan"));

        assertEquals("Chuy\u1ec3n kho\u1ea3n (CK)", TdtuM3eModels.formatPaymentMethod("", "CK", true));
        assertEquals("Bank transfer (CK)", TdtuM3eModels.formatPaymentMethod("", "ck", false));
        assertEquals("Ti\u1ec1n m\u1eb7t (TM)", TdtuM3eModels.formatPaymentMethod("", "TM", true));
        assertEquals("Cash (TM)", TdtuM3eModels.formatPaymentMethod("", "TM", false));
        assertEquals("QR Pay", TdtuM3eModels.formatPaymentMethod("QR Pay", "", true));
    }

    @Test
    void parseUnbilledCoursesAndPaymentBatches() {
        String unbilledRaw = "{\"result\":\"OK\",\"lstMonDangKys\":[{"
                + "\"MonHocID\":\"503045\",\"TenMonHoc\":\"Software Engineering\","
                + "\"Nhom\":\"01\",\"StrNgayDangKy\":\"20/08/2026\",\"TrangThai\":\"Cho xu ly\""
                + "}]}";
        List<TdtuM3eModels.UnbilledCourseItem> unbilled = TdtuM3eModels.parseUnbilledCourses(unbilledRaw);
        assertEquals(1, unbilled.size());
        assertEquals("503045", unbilled.get(0).courseCode);
        assertEquals("Software Engineering", unbilled.get(0).courseName);
        assertEquals("01", unbilled.get(0).group);
        assertEquals("20/08/2026", unbilled.get(0).registrationDate);
        assertEquals("Cho xu ly", unbilled.get(0).status);

        String unbilledAlt = "{\"lstMonChuaTinhHocPhi\":[{\"MaMH\":\"502001\",\"TenMH\":\"Math\"}]}";
        assertEquals(1, TdtuM3eModels.parseUnbilledCourses(unbilledAlt).size());
        assertEquals("502001", TdtuM3eModels.parseUnbilledCourses(unbilledAlt).get(0).courseCode);

        String batchesRaw = "{\"result\":\"OK\",\"lstChiTietMaDotThanhToan\":[{"
                + "\"LoaiHoaDonID\":\"HP\",\"Comment\":\"Dot 1\","
                + "\"NgayBatDauStr\":\"01/09/2026\",\"NgayKetThucStr\":\"15/09/2026\","
                + "\"StrTotal\":\"1,500,000\",\"TrangThaiThanhToan\":\"Chua dong\""
                + "}]}";
        List<TdtuM3eModels.PaymentBatchItem> batches = TdtuM3eModels.parsePaymentBatches(batchesRaw);
        assertEquals(1, batches.size());
        assertEquals("HP", batches.get(0).invoiceType);
        assertEquals("Dot 1", batches.get(0).comment);
        assertEquals("01/09/2026", batches.get(0).startDate);
        assertEquals("15/09/2026", batches.get(0).endDate);
        assertEquals(1500000d, batches.get(0).amount, 0.01d);
        assertEquals("Chua dong", batches.get(0).status);
    }

    @Test
    void extractLocalizedHtmlNoticeSplitsLanguageAndValidatesPortalUrl() {
        String bilingual = "L\u01b0u \u00fd: xem t\u1ea1i <a href=\"https://stdportal.tdtu.edu.vn/\">C\u1ed5ng &amp; Tin</a>."
                + "<br/>Note: view at <a href=\"https://stdportal.tdtu.edu.vn/\">Student Portal</a>.";
        TdtuM3eModels.LocalizedHtmlNotice vi = TdtuM3eModels.extractLocalizedHtmlNotice(bilingual, true);
        TdtuM3eModels.LocalizedHtmlNotice en = TdtuM3eModels.extractLocalizedHtmlNotice(bilingual, false);
        assertTrue(vi.text.contains("C\u1ed5ng & Tin"));
        assertFalse(vi.text.contains("<a"));
        assertFalse(vi.text.contains("Note: view"));
        assertEquals("https://stdportal.tdtu.edu.vn/", vi.portalUrl);
        assertTrue(en.text.startsWith("Note: view at Student Portal."));
        assertEquals("https://stdportal.tdtu.edu.vn/", en.portalUrl);

        String pipe = "<p>TM: tien mat | TM - Cash</p>";
        assertEquals("TM: tien mat", TdtuM3eModels.extractLocalizedHtmlNotice(pipe, true).text);
        assertEquals("TM - Cash", TdtuM3eModels.extractLocalizedHtmlNotice(pipe, false).text);

        String evilJs = "Click <a href=\"javascript:alert(1)\">bad</a>";
        assertEquals("", TdtuM3eModels.extractLocalizedHtmlNotice(evilJs, true).portalUrl);

        String evilHost = "Click <a href=\"https://evil.example/\">bad</a>";
        assertEquals("", TdtuM3eModels.extractLocalizedHtmlNotice(evilHost, true).portalUrl);

        String spoofUserInfo = "Click <a href=\"https://stdportal.tdtu.edu.vn@evil.example/\">bad</a>";
        assertEquals("", TdtuM3eModels.extractLocalizedHtmlNotice(spoofUserInfo, true).portalUrl);

        String backslashSpoof = "Click <a href=\"https://stdportal.tdtu.edu.vn\\@evil.example/\">bad</a>";
        assertEquals("", TdtuM3eModels.extractLocalizedHtmlNotice(backslashSpoof, true).portalUrl);

        String badPort = "Click <a href=\"https://stdportal.tdtu.edu.vn:abc/\">bad</a>";
        assertEquals("", TdtuM3eModels.extractLocalizedHtmlNotice(badPort, true).portalUrl);

        String ctrlChar = "Click <a href=\"https://stdportal.tdtu.edu.vn/\n\">bad</a>";
        assertEquals("", TdtuM3eModels.extractLocalizedHtmlNotice(ctrlChar, true).portalUrl);
    }

    @Test
    void tuitionStringsExistInBothLanguagesWithoutEmojis() {
        String[] keys = {
                "tuition_tab_tuition", "tuition_tab_payments", "tuition_tab_ledger",
                "tuition_main_info", "tuition_prev_debt", "tuition_semester_fee",
                "tuition_total_payable", "tuition_total_paid", "tuition_remaining_payable",
                "tuition_overpaid_status", "tuition_overpaid_sub", "tuition_overdue_badge",
                "tuition_note", "tuition_updated_fmt", "tuition_deadline_fmt",
                "tuition_billed_courses_title", "tuition_unbilled_courses_title",
                "tuition_course_count_fmt", "tuition_semester_subtotal", "tuition_reg_date_fmt",
                "tuition_payment_history_title", "tuition_tx_code_fmt",
                "tuition_payment_batches_title", "tuition_payment_guide_title",
                "tuition_notice_title", "tuition_open_portal",
                "tuition_empty_courses", "tuition_empty_unbilled",
                "tuition_empty_payments", "tuition_empty_batches",
                "tuition_hub_credit_fmt"
        };
        for (String key : keys) {
            String vi = TdtuM3eStrings.get(key, true);
            String en = TdtuM3eStrings.get(key, false);
            assertFalse(vi.isEmpty() || vi.equals(key), "Missing VI string for " + key);
            assertFalse(en.isEmpty() || en.equals(key), "Missing EN string for " + key);
            for (int i = 0; i < vi.length(); i++) {
                assertFalse(Character.isSurrogate(vi.charAt(i)), "Emoji surrogate in VI " + key);
            }
            for (int i = 0; i < en.length(); i++) {
                assertFalse(Character.isSurrogate(en.charAt(i)), "Emoji surrogate in EN " + key);
            }
        }
    }

    @Test
    void testClassifyThrowableAndHttpStatus() {
        String prev = TdtuM3eStrings.getLanguage();
        try {
            for (String lang : new String[]{TdtuM3eStrings.LANG_VI, TdtuM3eStrings.LANG_EN}) {
                TdtuM3eStrings.setLanguage(lang);
                assertEquals(TdtuM3eStrings.get("error_timeout"),
                        TdtuM3eApiClient.classifyThrowable(new SocketTimeoutException("read timed out")), lang);
                assertEquals(TdtuM3eStrings.get("error_timeout"),
                        TdtuM3eApiClient.classifyThrowable(new InterruptedIOException("interrupted")), lang);
                assertEquals(TdtuM3eStrings.get("error_timeout"),
                        TdtuM3eApiClient.classifyThrowable(new RuntimeException(new SocketTimeoutException("read timed out"))), lang);
                assertEquals(TdtuM3eStrings.get("error_network"),
                        TdtuM3eApiClient.classifyThrowable(new UnknownHostException("mobile-api.tdtu.edu.vn")), lang);
                assertEquals(TdtuM3eStrings.get("error_ssl"),
                        TdtuM3eApiClient.classifyThrowable(new SSLHandshakeException("handshake failed")), lang);
                assertEquals(TdtuM3eStrings.get("error_server_unreachable"),
                        TdtuM3eApiClient.classifyThrowable(new ConnectException("connection refused")), lang);
                assertEquals(TdtuM3eStrings.get("error_server_unreachable"),
                        TdtuM3eApiClient.classifyThrowable(new NoRouteToHostException("no route")), lang);
                assertEquals(TdtuM3eStrings.get("error_server_unreachable"),
                        TdtuM3eApiClient.classifyThrowable(new SocketException("reset")), lang);
                assertEquals(TdtuM3eStrings.get("error_network"),
                        TdtuM3eApiClient.classifyThrowable(null), lang);

                // Cyclic cause chain terminates cleanly
                RuntimeException cycleA = new RuntimeException("a");
                RuntimeException cycleB = new RuntimeException("b", cycleA);
                cycleA.initCause(cycleB);
                assertEquals(TdtuM3eStrings.get("error_network"), TdtuM3eApiClient.classifyThrowable(cycleA), lang);

                assertEquals(TdtuM3eStrings.format("error_server_down", 500), TdtuM3eApiClient.classifyHttpStatus(500), lang);
                assertEquals(TdtuM3eStrings.format("error_server_down", 502), TdtuM3eApiClient.classifyHttpStatus(502), lang);
                assertEquals(TdtuM3eStrings.format("error_server_down", 503), TdtuM3eApiClient.classifyHttpStatus(503), lang);
                assertEquals(TdtuM3eStrings.get("error_timeout"), TdtuM3eApiClient.classifyHttpStatus(504), lang);
                assertEquals(TdtuM3eStrings.get("error_timeout"), TdtuM3eApiClient.classifyHttpStatus(408), lang);
                assertEquals(TdtuM3eStrings.get("error_rate_limited"), TdtuM3eApiClient.classifyHttpStatus(429), lang);
                assertEquals(TdtuM3eStrings.get("error_unauthorized"), TdtuM3eApiClient.classifyHttpStatus(401), lang);
                assertEquals(TdtuM3eStrings.get("error_generic"), TdtuM3eApiClient.classifyHttpStatus(403), lang);
                assertEquals(TdtuM3eStrings.get("error_generic"), TdtuM3eApiClient.classifyHttpStatus(404), lang);
            }

            assertFalse(TdtuM3eApiClient.isOutageFailure(401, null));
            assertFalse(TdtuM3eApiClient.isOutageFailure(404, null));
            assertFalse(TdtuM3eApiClient.isOutageFailure(400, null));
            assertTrue(TdtuM3eApiClient.isOutageFailure(500, null));
            assertTrue(TdtuM3eApiClient.isOutageFailure(502, null));
            assertTrue(TdtuM3eApiClient.isOutageFailure(503, null));
            assertTrue(TdtuM3eApiClient.isOutageFailure(408, null));
            assertTrue(TdtuM3eApiClient.isOutageFailure(429, null));
            assertTrue(TdtuM3eApiClient.isOutageFailure(-1, new SocketTimeoutException()));
            assertFalse(TdtuM3eApiClient.isOutageFailure(-1, new java.io.IOException("Response exceeds 2 MiB limit")));
        } finally {
            TdtuM3eStrings.setLanguage(prev);
        }
    }

    @Test
    void testHostOutageCircuitBreaker() {
        TdtuM3eApiClient.resetHostCircuitForTest();
        try {
            long t = 1_000_000L;
            String mobileA = "https://mobile-api.tdtu.edu.vn/TDT/a";
            String mobileB = "https://mobile-api.tdtu.edu.vn/TDT/b";
            String newsUrl = "https://studentnews.tdtu.edu.vn/APIMobile/x";

            // 1 failure does not open circuit (threshold = 2)
            TdtuM3eApiClient.recordHostOutageForTest(mobileA, "timeout", t);
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(mobileA, false, t));

            // 2nd failure opens circuit for host only
            TdtuM3eApiClient.recordHostOutageForTest(mobileA, "HTTP 503", t);
            assertEquals("HTTP 503", TdtuM3eApiClient.checkHostOutageForTest(mobileB, false, t + 1_000L));
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(newsUrl, false, t + 1_000L));

            // Force burst dedup within 5s window
            assertEquals("HTTP 503", TdtuM3eApiClient.checkHostOutageForTest(mobileB, true, t + 2_000L));

            // After 5s burst window, force retry is allowed while non-force remains in cooldown until 30s
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(mobileB, true, t + 6_000L));
            assertEquals("HTTP 503", TdtuM3eApiClient.checkHostOutageForTest(mobileB, false, t + 6_000L));

            // After 30s cooldown, non-force is allowed
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(mobileB, false, t + 31_000L));

            // recordHostSuccess immediately clears active cooldown
            TdtuM3eApiClient.recordHostOutageForTest(mobileA, "HTTP 502", t + 40_000L);
            TdtuM3eApiClient.recordHostOutageForTest(mobileA, "HTTP 502", t + 40_000L);
            assertEquals("HTTP 502", TdtuM3eApiClient.checkHostOutageForTest(mobileB, false, t + 41_000L));
            TdtuM3eApiClient.recordHostSuccess(mobileA);
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(mobileB, false, t + 41_000L));
        } finally {
            TdtuM3eApiClient.resetHostCircuitForTest();
        }
    }

    @Test
    void testApiResultStaleFallbackAndWrap() {
        TdtuM3eModels.ApiResult<String> freshCache = TdtuM3eModels.ApiResult.success("x", true);
        assertTrue(freshCache.ok);
        assertTrue(freshCache.fromCache);
        assertFalse(freshCache.isStaleFallback());
        assertEquals("", freshCache.staleError);
        assertEquals("", freshCache.errorMessage);

        TdtuM3eModels.ApiResult<String> stale = TdtuM3eModels.ApiResult.staleFallback("x", "timeout");
        assertTrue(stale.ok);
        assertTrue(stale.fromCache);
        assertTrue(stale.isStaleFallback());
        assertEquals("timeout", stale.staleError);
        assertEquals("", stale.errorMessage);

        TdtuM3eModels.ApiResult<Integer> wrapped =
                TdtuM3eModels.ApiResult.wrap(42, TdtuM3eModels.ApiResult.staleFallback("raw", "timeout"));
        assertTrue(wrapped.ok);
        assertTrue(wrapped.fromCache);
        assertEquals(Integer.valueOf(42), wrapped.data);
        assertTrue(wrapped.isStaleFallback());
        assertEquals("timeout", wrapped.staleError);

        TdtuM3eModels.ApiResult<Integer> wrappedNull = TdtuM3eModels.ApiResult.wrap(42, null);
        assertTrue(wrappedNull.ok);
        assertFalse(wrappedNull.fromCache);
        assertFalse(wrappedNull.isStaleFallback());
        assertEquals(Integer.valueOf(42), wrappedNull.data);
        assertEquals("", wrappedNull.staleError);
        assertEquals("", wrappedNull.errorMessage);

        TdtuM3eModels.ApiResult<String> compat =
                new TdtuM3eModels.ApiResult<>(true, false, "ok", "", true);
        assertTrue(compat.ok);
        assertFalse(compat.unauthorized401);
        assertEquals("ok", compat.data);
        assertEquals("", compat.errorMessage);
        assertTrue(compat.fromCache);
        assertFalse(compat.isStaleFallback());
        assertEquals("", compat.staleError);
    }

    @Test
    void testErrorStringsSymmetricAndEmojiFree() {
        String[] keys = {
                "error_title_offline", "error_title_timeout", "error_title_server",
                "error_title_generic", "error_timeout", "error_server_down",
                "error_server_unreachable", "error_rate_limited", "error_ssl",
                "error_captive_portal", "error_cached_fallback_fmt"
        };
        for (String key : keys) {
            String vi = TdtuM3eStrings.get(key, true);
            String en = TdtuM3eStrings.get(key, false);
            assertFalse(vi.isEmpty() || vi.equals(key), "Missing VI string for " + key);
            assertFalse(en.isEmpty() || en.equals(key), "Missing EN string for " + key);
            for (int i = 0; i < vi.length(); i++) {
                assertFalse(Character.isSurrogate(vi.charAt(i)), "Emoji surrogate in VI " + key);
            }
            for (int i = 0; i < en.length(); i++) {
                assertFalse(Character.isSurrogate(en.charAt(i)), "Emoji surrogate in EN " + key);
            }
        }
    }

    @Test
    void testResolveErrorTitleViAndEn() {
        String prev = TdtuM3eStrings.getLanguage();
        try {
            for (String lang : new String[]{TdtuM3eStrings.LANG_VI, TdtuM3eStrings.LANG_EN}) {
                TdtuM3eStrings.setLanguage(lang);
                assertEquals(
                        TdtuM3eStrings.get("error_title_timeout"),
                        M3eScreenKit.resolveErrorTitle(TdtuM3eStrings.get("error_timeout")),
                        lang + " timeout"
                );
                assertEquals(
                        TdtuM3eStrings.get("error_title_server"),
                        M3eScreenKit.resolveErrorTitle(TdtuM3eStrings.format("error_server_down", 503)),
                        lang + " HTTP 503"
                );
                assertEquals(
                        TdtuM3eStrings.get("error_title_server"),
                        M3eScreenKit.resolveErrorTitle(TdtuM3eStrings.format("error_server_down", 502)),
                        lang + " HTTP 502"
                );
                assertEquals(
                        TdtuM3eStrings.get("error_title_server"),
                        M3eScreenKit.resolveErrorTitle(TdtuM3eStrings.get("error_server_unreachable")),
                        lang + " unreachable"
                );
                assertEquals(
                        TdtuM3eStrings.get("error_title_server"),
                        M3eScreenKit.resolveErrorTitle(TdtuM3eStrings.get("error_rate_limited")),
                        lang + " rate limited"
                );
                assertEquals(
                        TdtuM3eStrings.get("error_title_offline"),
                        M3eScreenKit.resolveErrorTitle(TdtuM3eStrings.get("error_network")),
                        lang + " network"
                );
                assertEquals(
                        TdtuM3eStrings.get("error_title_offline"),
                        M3eScreenKit.resolveErrorTitle(TdtuM3eStrings.get("error_captive_portal")),
                        lang + " captive portal"
                );
                assertEquals(
                        TdtuM3eStrings.get("error_title_offline"),
                        M3eScreenKit.resolveErrorTitle(TdtuM3eStrings.get("error_ssl")),
                        lang + " ssl"
                );
                assertEquals(
                        TdtuM3eStrings.get("error_title_generic"),
                        M3eScreenKit.resolveErrorTitle(""),
                        lang + " empty"
                );
                assertEquals(
                        TdtuM3eStrings.get("error_title_generic"),
                        M3eScreenKit.resolveErrorTitle(null),
                        lang + " null"
                );
                assertEquals(
                        TdtuM3eStrings.get("error_title_generic"),
                        M3eScreenKit.resolveErrorTitle("Unexpected custom message"),
                        lang + " arbitrary"
                );
            }
        } finally {
            TdtuM3eStrings.setLanguage(prev);
        }
    }

    @Test
    void testHostOutageFailureDecayAndPostExpiryReset() {
        TdtuM3eApiClient.resetHostCircuitForTest();
        try {
            long t0 = 2_000_000L;
            String url = "https://mobile-api.tdtu.edu.vn/TDT/decay-test";

            // Single failure at t0, then another 35s later (> 30s HOST_COOLDOWN_MS) must decay and NOT trip.
            TdtuM3eApiClient.recordHostOutageForTest(url, "timeout-1", t0);
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(url, false, t0));
            TdtuM3eApiClient.recordHostOutageForTest(url, "timeout-2", t0 + 35_000L);
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(url, false, t0 + 35_000L));

            // A follow-up failure shortly after trips the circuit (2 consecutive within window).
            TdtuM3eApiClient.recordHostOutageForTest(url, "timeout-3", t0 + 36_000L);
            assertEquals("timeout-3", TdtuM3eApiClient.checkHostOutageForTest(url, false, t0 + 37_000L));

            // After cooldown expires (at t0 + 66_000L), 1 new failure must NOT immediately re-trip.
            TdtuM3eApiClient.recordHostOutageForTest(url, "after-expiry-1", t0 + 66_000L);
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(url, false, t0 + 66_000L));

            // Requires 2 failures again after expiry.
            TdtuM3eApiClient.recordHostOutageForTest(url, "after-expiry-2", t0 + 67_000L);
            assertEquals("after-expiry-2", TdtuM3eApiClient.checkHostOutageForTest(url, false, t0 + 68_000L));
        } finally {
            TdtuM3eApiClient.resetHostCircuitForTest();
        }
    }

    @Test
    void testHostOutageResolvesLocaleDynamicallyDuringCooldown() {
        TdtuM3eApiClient.resetHostCircuitForTest();
        String prev = TdtuM3eStrings.getLanguage();
        try {
            long t0 = 3_000_000L;
            String timeoutUrl = "https://mobile-api.tdtu.edu.vn/TDT/timeout";
            String serverUrl = "https://studentnews.tdtu.edu.vn/APIMobile/down";

            // Record outages while VI is active.
            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
            TdtuM3eApiClient.recordHostOutageForTest(timeoutUrl, -1, new SocketTimeoutException("read timed out"), t0);
            TdtuM3eApiClient.recordHostOutageForTest(timeoutUrl, -1, new SocketTimeoutException("read timed out"), t0 + 100L);
            TdtuM3eApiClient.recordHostOutageForTest(serverUrl, 503, null, t0);
            TdtuM3eApiClient.recordHostOutageForTest(serverUrl, 503, null, t0 + 100L);

            assertEquals(TdtuM3eStrings.get("error_timeout", true),
                    TdtuM3eApiClient.checkHostOutageForTest(timeoutUrl, false, t0 + 500L));
            assertEquals(TdtuM3eStrings.format("error_server_down", 503),
                    TdtuM3eApiClient.checkHostOutageForTest(serverUrl, false, t0 + 500L));

            // Switch VI -> EN during active 30s cooldown: messages & titles must switch to English.
            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_EN);
            String timeoutEn = TdtuM3eApiClient.checkHostOutageForTest(timeoutUrl, false, t0 + 1_000L);
            String serverEn = TdtuM3eApiClient.checkHostOutageForTest(serverUrl, false, t0 + 1_000L);
            assertEquals(TdtuM3eStrings.get("error_timeout", false), timeoutEn);
            assertEquals(TdtuM3eStrings.format("error_server_down", 503), serverEn);
            assertEquals(TdtuM3eStrings.get("error_title_timeout", false), M3eScreenKit.resolveErrorTitle(timeoutEn));
            assertEquals(TdtuM3eStrings.get("error_title_server", false), M3eScreenKit.resolveErrorTitle(serverEn));
        } finally {
            TdtuM3eStrings.setLanguage(prev);
            TdtuM3eApiClient.resetHostCircuitForTest();
        }
    }

    @Test
    void testFirstStaleErrorAndSwrStaleFallbackTransition() {
        TdtuM3eModels.ApiResult<String> fresh = TdtuM3eModels.ApiResult.success("fresh", false);
        TdtuM3eModels.ApiResult<String> cached = TdtuM3eModels.ApiResult.success("cached", true);
        TdtuM3eModels.ApiResult<String> staleA = TdtuM3eModels.ApiResult.staleFallback("a", "timeout");
        TdtuM3eModels.ApiResult<String> staleB = TdtuM3eModels.ApiResult.staleFallback("b", "HTTP 503");
        TdtuM3eModels.ApiResult<String> failed = new TdtuM3eModels.ApiResult<>(
                false, false, null, "network failed", false, "should-ignore");

        assertEquals("", TdtuM3eApiClient.firstStaleError());
        assertEquals("", TdtuM3eApiClient.firstStaleError(null, fresh, cached, failed));
        assertEquals("timeout", TdtuM3eApiClient.firstStaleError(null, fresh, failed, staleA, staleB));
        assertEquals("HTTP 503", TdtuM3eApiClient.firstStaleError(cached, staleB, staleA));

        // SWR transition: early cache emission is success(fromCache=true), followed by staleFallback on refresh failure.
        assertTrue(cached.ok && cached.fromCache && !cached.isStaleFallback());
        assertEquals("", cached.staleError);
        TdtuM3eModels.ApiResult<String> swrFallback = TdtuM3eModels.ApiResult.staleFallback(cached.data, "timeout");
        assertTrue(swrFallback.ok && swrFallback.fromCache && swrFallback.isStaleFallback());
        assertEquals("timeout", swrFallback.staleError);
        assertEquals("cached", swrFallback.data);
    }

    @Test
    void testHostOutageCircuitBreakerZeroAndNegativeTimestamps() {
        TdtuM3eApiClient.resetHostCircuitForTest();
        try {
            String zeroUrl = "https://mobile-api.tdtu.edu.vn/TDT/zero-ts";
            TdtuM3eApiClient.recordHostOutageForTest(zeroUrl, "err-0-a", 0L);
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(zeroUrl, false, 0L));
            // Decay across 35s from nowMs = 0L must reset the prior failure (requires boolean sentinel).
            TdtuM3eApiClient.recordHostOutageForTest(zeroUrl, "err-0-b", 35_000L);
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(zeroUrl, false, 35_000L));
            TdtuM3eApiClient.recordHostOutageForTest(zeroUrl, "err-0-c", 36_000L);
            assertEquals("err-0-c", TdtuM3eApiClient.checkHostOutageForTest(zeroUrl, false, 37_000L));

            // Negative monotonic timestamps (valid for System.nanoTime() deltas/wraps).
            String negUrl = "https://studentnews.tdtu.edu.vn/APIMobile/neg-ts";
            long neg = -50_000L;
            TdtuM3eApiClient.recordHostOutageForTest(negUrl, "neg-1", neg);
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(negUrl, false, neg));
            TdtuM3eApiClient.recordHostOutageForTest(negUrl, "neg-2", neg + 1_000L);
            assertEquals("neg-2", TdtuM3eApiClient.checkHostOutageForTest(negUrl, false, neg + 2_000L));
            // Force burst dedup active inside 5s window, lifted after.
            assertEquals("neg-2", TdtuM3eApiClient.checkHostOutageForTest(negUrl, true, neg + 3_000L));
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(negUrl, true, neg + 6_500L));
            assertEquals("neg-2", TdtuM3eApiClient.checkHostOutageForTest(negUrl, false, neg + 6_500L));
            // Cooldown expires at neg + 31_000L.
            assertNull(TdtuM3eApiClient.checkHostOutageForTest(negUrl, false, neg + 32_000L));
        } finally {
            TdtuM3eApiClient.resetHostCircuitForTest();
        }
    }

    @Test
    void testFirstStaleOrErrorAndAcceptableJsonResponse() {
        TdtuM3eModels.ApiResult<String> fresh = TdtuM3eModels.ApiResult.success("fresh", false);
        TdtuM3eModels.ApiResult<String> cached = TdtuM3eModels.ApiResult.success("cached", true);
        TdtuM3eModels.ApiResult<String> unauth = TdtuM3eModels.ApiResult.unauthorized("expired");
        TdtuM3eModels.ApiResult<String> err = TdtuM3eModels.ApiResult.error("HTTP 503");
        TdtuM3eModels.ApiResult<String> stale = TdtuM3eModels.ApiResult.staleFallback("old", "timeout");

        assertEquals("", TdtuM3eApiClient.firstStaleOrError());
        assertEquals("", TdtuM3eApiClient.firstStaleOrError(null, fresh, cached, unauth));
        assertEquals("HTTP 503", TdtuM3eApiClient.firstStaleOrError(null, fresh, unauth, err, stale));
        assertEquals("timeout", TdtuM3eApiClient.firstStaleOrError(cached, stale, err));
        // Non-stale ok result with staleError field should not trigger stale fallback.
        TdtuM3eModels.ApiResult<String> nonStaleWithField = new TdtuM3eModels.ApiResult<>(
                true, false, "x", "", false, "ignore-me");
        assertEquals("", TdtuM3eApiClient.firstStaleOrError(nonStaleWithField));

        assertTrue(TdtuM3eApiClient.isAcceptableJsonResponse("{\"ok\":true}"));
        assertTrue(TdtuM3eApiClient.isAcceptableJsonResponse("  [1,2] "));
        assertTrue(TdtuM3eApiClient.isAcceptableJsonResponse("\"str\""));
        assertFalse(TdtuM3eApiClient.isAcceptableJsonResponse(null));
        assertFalse(TdtuM3eApiClient.isAcceptableJsonResponse(""));
        assertFalse(TdtuM3eApiClient.isAcceptableJsonResponse("   "));
        assertFalse(TdtuM3eApiClient.isAcceptableJsonResponse("plain error body"));
        assertFalse(TdtuM3eApiClient.isAcceptableJsonResponse("<!DOCTYPE html><html>Login</html>"));
    }

    @Test
    void testResolveErrorTitleMatchesCrossLocaleTemplates() {
        String prev = TdtuM3eStrings.getLanguage();
        try {
            String viTimeout = TdtuM3eStrings.get("error_timeout", true);
            String enTimeout = TdtuM3eStrings.get("error_timeout", false);
            String viServerDown = String.format(java.util.Locale.US, TdtuM3eStrings.get("error_server_down", true), 503);
            String enServerDown = String.format(java.util.Locale.US, TdtuM3eStrings.get("error_server_down", false), 503);
            String viServer403 = String.format(java.util.Locale.US, TdtuM3eStrings.get("error_server_down", true), 403);
            String enServer403 = String.format(java.util.Locale.US, TdtuM3eStrings.get("error_server_down", false), 403);
            String viNetwork = TdtuM3eStrings.get("error_network", true);
            String enNetwork = TdtuM3eStrings.get("error_network", false);
            String viCaptive = TdtuM3eStrings.get("error_captive_portal", true);
            String enSsl = TdtuM3eStrings.get("error_ssl", false);
            String viUnreachable = TdtuM3eStrings.get("error_server_unreachable", true);
            String enRateLimit = TdtuM3eStrings.get("error_rate_limited", false);

            // Active locale = EN, messages came from VI (and vice versa).
            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_EN);
            assertEquals(TdtuM3eStrings.get("error_title_timeout", false), M3eScreenKit.resolveErrorTitle(viTimeout));
            assertEquals(TdtuM3eStrings.get("error_title_server", false), M3eScreenKit.resolveErrorTitle(viServerDown));
            assertEquals(TdtuM3eStrings.get("error_title_server", false), M3eScreenKit.resolveErrorTitle(viServer403));
            assertEquals(TdtuM3eStrings.get("error_title_server", false), M3eScreenKit.resolveErrorTitle(viUnreachable));
            assertEquals(TdtuM3eStrings.get("error_title_offline", false), M3eScreenKit.resolveErrorTitle(viNetwork));
            assertEquals(TdtuM3eStrings.get("error_title_offline", false), M3eScreenKit.resolveErrorTitle(viCaptive));

            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
            assertEquals(TdtuM3eStrings.get("error_title_timeout", true), M3eScreenKit.resolveErrorTitle(enTimeout));
            assertEquals(TdtuM3eStrings.get("error_title_server", true), M3eScreenKit.resolveErrorTitle(enServerDown));
            assertEquals(TdtuM3eStrings.get("error_title_server", true), M3eScreenKit.resolveErrorTitle(enServer403));
            assertEquals(TdtuM3eStrings.get("error_title_server", true), M3eScreenKit.resolveErrorTitle(enRateLimit));
            assertEquals(TdtuM3eStrings.get("error_title_offline", true), M3eScreenKit.resolveErrorTitle(enNetwork));
            assertEquals(TdtuM3eStrings.get("error_title_offline", true), M3eScreenKit.resolveErrorTitle(enSsl));
        } finally {
            TdtuM3eStrings.setLanguage(prev);
        }
    }

    @Test
    void handbookV2ParserExtractsTreeFieldsVisibilityOrderAndLegacyFallback() {
        String v2Json = "{\"lstSoTaySinhVien\":["
                + "{\"ID\":22,\"NoiDung\":null,\"level\":1,\"parent_id\":0,\"title\":\"TDTU CALENDAR\","
                + "\"order_no\":2,\"label\":\"II\",\"anchor\":\"section-2\",\"content_type\":\"html\","
                + "\"content\":\"<p>Calendar</p>\",\"link_url\":null,\"is_visible\":true,\"Children\":[]},"
                + "{\"ID\":99,\"level\":1,\"title\":\"HIDDEN\",\"order_no\":0,\"label\":\"X\","
                + "\"anchor\":\"section-hidden\",\"content\":\"<p>secret</p>\",\"is_visible\":false,\"Children\":[]},"
                + "{\"ID\":15,\"NoiDung\":null,\"level\":1,\"parent_id\":0,\"title\":\"HƯỚNG DẪN XEM TKB\","
                + "\"order_no\":1,\"label\":\"I\",\"anchor\":\"section-1\",\"content_type\":\"html\","
                + "\"content\":null,\"link_url\":null,\"is_visible\":true,\"Children\":["
                + "  {\"ID\":18,\"level\":2,\"parent_id\":15,\"title\":\"Chọn Đào tạo\",\"order_no\":2,"
                + "   \"label\":\"2\",\"anchor\":\"section-1-2\",\"content_type\":\"all\","
                + "   \"content\":\"<p>Step 2</p>\",\"link_url\":\"https://qltd.tdtu.edu.vn/Templates/B2.png\","
                + "   \"is_visible\":true,\"Children\":[]},"
                + "  {\"ID\":17,\"level\":2,\"parent_id\":15,\"title\":\"Đăng nhập\",\"order_no\":1,"
                + "   \"label\":\"1\",\"anchor\":\"section-1-1\",\"content_type\":\"all\","
                + "   \"content\":\"<p>Step 1</p>\",\"link_url\":\"https://qltd.tdtu.edu.vn/Templates/B1.png\","
                + "   \"is_visible\":true,\"Children\":[]},"
                + "  {\"ID\":19,\"level\":2,\"title\":\"Hidden child\",\"order_no\":3,\"is_visible\":false,\"Children\":[]}"
                + "]}"
                + "]}";

        List<TdtuM3eModels.HandbookSection> sections = TdtuM3eModels.parseHandbook(v2Json);
        assertEquals(2, sections.size());
        assertEquals("15", sections.get(0).id);
        assertEquals("I", sections.get(0).label);
        assertEquals("HƯỚNG DẪN XEM TKB", sections.get(0).title);
        assertEquals("section-1", sections.get(0).anchor);
        assertEquals(1, sections.get(0).level);
        assertEquals(1, sections.get(0).orderNo);
        assertEquals(2, sections.get(0).children.size());

        TdtuM3eModels.HandbookSection step1 = sections.get(0).children.get(0);
        assertEquals("17", step1.id);
        assertEquals("1", step1.label);
        assertEquals("Đăng nhập", step1.title);
        assertEquals("<p>Step 1</p>", step1.htmlContent);
        assertEquals("all", step1.contentType);
        assertEquals("https://qltd.tdtu.edu.vn/Templates/B1.png", step1.linkUrl);
        assertEquals("18", sections.get(0).children.get(1).id);

        assertEquals("22", sections.get(1).id);
        assertEquals("<p>Calendar</p>", sections.get(1).htmlContent);

        // Legacy fallback keys still parse cleanly
        String legacyJson = "{\"lstMenu\":[{\"MenuID\":\"7\",\"TieuDe\":\"Legacy\",\"NoiDung\":\"<p>Hi</p>\"}]}";
        List<TdtuM3eModels.HandbookSection> legacy = TdtuM3eModels.parseHandbook(legacyJson);
        assertEquals(1, legacy.size());
        assertEquals("Legacy", legacy.get(0).title);
        assertEquals("<p>Hi</p>", legacy.get(0).htmlContent);
    }

    @Test
    void handbookTocFlattensSectionsWithUniqueSafeAnchors() {
        TdtuM3eModels.HandbookSection child1 = new TdtuM3eModels.HandbookSection(
                "17", "Đăng nhập", "<p>Hi</p>", "1", "section-1-1", 2, 1, "all",
                "https://qltd.tdtu.edu.vn/Templates/B1.png", Collections.emptyList());
        TdtuM3eModels.HandbookSection child2 = new TdtuM3eModels.HandbookSection(
                "18", "Duplicate & Unsafe", "<p>Two</p>", "2", "section-1-1", 2, 2, "html",
                "", Collections.emptyList());
        TdtuM3eModels.HandbookSection root1 = new TdtuM3eModels.HandbookSection(
                "15", "HƯỚNG DẪN", "", "I", "bad 'anchor\" <x>", 1, 1, "html",
                "", Arrays.asList(child1, child2));
        TdtuM3eModels.HandbookSection root2 = new TdtuM3eModels.HandbookSection(
                "22", "TDTU CALENDAR", "<p>Cal</p>", "II", "", 1, 2, "html",
                "", Collections.emptyList());

        List<M3eCampusScreen.HandbookTocEntry> toc =
                M3eCampusScreen.buildHandbookToc(Arrays.asList(root1, root2));
        assertEquals(4, toc.size());
        assertEquals(1, toc.get(0).level);
        assertTrue(toc.get(0).title.contains("I") && toc.get(0).title.contains("HƯỚNG DẪN"));
        assertTrue(toc.get(0).anchorId.matches("[A-Za-z0-9_-]+"));
        assertEquals("section-1-1", toc.get(1).anchorId);
         assertEquals("1. Đăng nhập", toc.get(1).title);
         assertEquals("2. Duplicate & Unsafe", toc.get(2).title);
        assertEquals(2, toc.get(1).level);
        assertNotEquals(toc.get(1).anchorId, toc.get(2).anchorId);
        assertTrue(toc.get(2).anchorId.matches("[A-Za-z0-9_-]+"));
        assertTrue(toc.get(3).anchorId.matches("[A-Za-z0-9_-]+"));
    }

    @Test
    void handbookHtmlBuilderRendersChaptersImagesLinksThemeCssAndSanitizes() {
        TdtuM3eModels.HandbookSection imgStep = new TdtuM3eModels.HandbookSection(
                "17", "Bước 1",
                "<p onclick=\"alert(1)\">Truy cập</p><script>evil()</script>",
                "1", "section-1-1", 2, 1, "all",
                "https://qltd.tdtu.edu.vn/Templates/B1.png?v=1", Collections.emptyList());
        TdtuM3eModels.HandbookSection linkStep = new TdtuM3eModels.HandbookSection(
                "18", "Cổng thông tin", "<p>Link</p>", "2", "section-1-2", 2, 2, "all",
                "https://stdportal.tdtu.edu.vn/guide", Collections.emptyList());
        TdtuM3eModels.HandbookSection badLinkStep = new TdtuM3eModels.HandbookSection(
                "19", "Bad", "<p>Safe</p>", "3", "section-1-3", 2, 3, "all",
                "javascript:alert(1)", Collections.emptyList());
        TdtuM3eModels.HandbookSection chapter = new TdtuM3eModels.HandbookSection(
                "15", "HƯỚNG DẪN", "", "I", "section-1", 1, 1, "html",
                "", Arrays.asList(imgStep, linkStep, badLinkStep));

        assertTrue(M3eCampusScreen.isHandbookImageUrl("https://qltd.tdtu.edu.vn/Templates/B1.png?v=1"));
        assertFalse(M3eCampusScreen.isHandbookImageUrl("https://stdportal.tdtu.edu.vn/guide"));
        assertFalse(M3eCampusScreen.isHandbookImageUrl("javascript:alert(1).png"));

        M3eColorScheme dark = M3eColorScheme.resolve(
                null, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, false);
        String html = M3eCampusScreen.buildHandbookDocumentHtml(Collections.singletonList(chapter), dark, 24);

        assertTrue(html.contains("default-src 'none'; img-src https:; style-src 'unsafe-inline'"));
        assertTrue(html.contains("id=\"section-1\""));
        assertTrue(html.contains("id=\"section-1-1\""));
        assertTrue(html.contains("<img src=\"https://qltd.tdtu.edu.vn/Templates/B1.png?v=1\""));
        assertTrue(html.contains("href=\"https://stdportal.tdtu.edu.vn/guide\""));
        assertTrue(html.contains("background-image:none!important"));
        assertFalse(html.contains("<script"));
        assertFalse(html.contains("onclick="));
        assertFalse(html.contains("javascript:alert"));
    }

    @Test
    void noticeReaderHtmlBoundsNestedHeadingBodyAndClearsBackgroundImages() {
        String rawBody = "<h1>Thân gửi các bạn,<h1><br>"
                + "<div style=\"background:linear-gradient(#fff,#eee)\">Nội dung chuyên đề</div>"
                + "<script>alert(1)</script></h1></h1>";
        M3eColorScheme dark = M3eColorScheme.resolve(
                null, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, false);
        String html = M3eNoticesScreen.buildReaderDocumentHtml(
                "Đăng ký chuyên đề ATGT",
                "28/12/2026",
                "Phòng CTHSSV",
                "",
                rawBody,
                dark,
                48
        );

        assertTrue(html.contains("default-src 'none'; img-src https:; style-src 'unsafe-inline'"));
        assertTrue(html.contains("<h1 class='headline'>Đăng ký chuyên đề ATGT</h1>"));
        assertTrue(html.contains(".content h1{font-size:17px!important;"));
        assertTrue(html.contains("background-image:none!important;"));
        assertTrue(html.contains("Nội dung chuyên đề"));
        assertFalse(html.contains("<script"));
    }
}
