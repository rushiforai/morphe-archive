import android.content.Context;
import android.content.SharedPreferences;
import app.morphe.extension.gphotos.usbscanner.UsbScannerConfig;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.patches.DeviceSpoofHelper;
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Calendar;
import java.util.List;

public final class UsbAndSpoofTest {
    private static int checks = 0;

    private static void check(boolean ok, String msg) {
        checks++;
        if (!ok) throw new AssertionError(msg);
    }

    public static void main(String[] args) throws Exception {
        testUsbScannerConfig();
        testDeviceSpoofHybridProfile();
        testStaticFieldOfType();
        System.out.println("Passed " + checks + " USB scanner & hybrid profile checks.");
    }

    /** A class that has the name of an older Photos' trash provider, as Photos 8.4.0's {@code neb}. */
    public static final class NameCollision {
        public static final NameCollision a = new NameCollision();
    }

    public static final class TrashProvider {
        public static final StringBuilder a = new StringBuilder("features");
    }

    private static void testStaticFieldOfType() {
        String[] collision = {NameCollision.class.getName(), "a"};
        String[] provider = {TrashProvider.class.getName(), "a"};
        String[] missing = {"no.such.Class", "a"};
        check(ToolkitBindings.staticFieldOfType(StringBuilder.class, List.of(missing, collision, provider))
                        == TrashProvider.a,
                "A field of another type must be skipped for the features request");
        check(ToolkitBindings.staticFieldOfType(StringBuilder.class, List.<String[]>of(collision)) == null,
                "A name collision must not be taken for the features request");
        check(ToolkitBindings.staticFieldOfType(null, List.<String[]>of(provider)) == null,
                "An unknown request type must resolve to nothing");
    }

    private static void testUsbScannerConfig() {
        check(!UsbScannerConfig.isPatchIncluded(),
                "UsbScannerConfig.isPatchIncluded() must default to false when unbundled");
        check(UsbScannerConfig.isBypass200MbLimitDefault(),
                "isBypass200MbLimitDefault() should default to true");

        long compactTs = UsbScannerConfig.parseDateFromFileName("PXL_20250409_090233123.jpg");
        check(compactTs > 0L, "Expected compact filename date to parse");
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(compactTs);
        check(cal.get(Calendar.YEAR) == 2025
                        && cal.get(Calendar.MONTH) == Calendar.APRIL
                        && cal.get(Calendar.DAY_OF_MONTH) == 9
                        && cal.get(Calendar.HOUR_OF_DAY) == 9
                        && cal.get(Calendar.MINUTE) == 2
                        && cal.get(Calendar.SECOND) == 33,
                "Unexpected compact parsed calendar: " + cal.getTime());

        check(UsbScannerConfig.parseDateFromFileName("IMG_20250409_090233.jpg") == compactTs,
                "Expected 6-digit compact filename date to match 9-digit millis form");

        long dashedTs = UsbScannerConfig.parseDateFromFileName("Screenshot_2025-08-08-11-56-25.png");
        check(dashedTs > 0L, "Expected dashed filename date to parse");
        cal.setTimeInMillis(dashedTs);
        check(cal.get(Calendar.YEAR) == 2025
                        && cal.get(Calendar.MONTH) == Calendar.AUGUST
                        && cal.get(Calendar.DAY_OF_MONTH) == 8
                        && cal.get(Calendar.HOUR_OF_DAY) == 11
                        && cal.get(Calendar.MINUTE) == 56
                        && cal.get(Calendar.SECOND) == 25,
                "Unexpected dashed parsed calendar: " + cal.getTime());

        long dateOnlyTs = UsbScannerConfig.parseDateFromFileName("IMG-20241225-WA0001.jpg");
        check(dateOnlyTs > 0L, "Expected date-only WhatsApp filename date to parse");
        cal.setTimeInMillis(dateOnlyTs);
        check(cal.get(Calendar.YEAR) == 2024
                        && cal.get(Calendar.MONTH) == Calendar.DECEMBER
                        && cal.get(Calendar.DAY_OF_MONTH) == 25
                        && cal.get(Calendar.HOUR_OF_DAY) == 12,
                "Unexpected date-only parsed calendar: " + cal.getTime());

        check(UsbScannerConfig.parseDateFromFileName("20380101_120000.jpg") == 0L,
                "Wildly future timestamp (>1d ahead) must be rejected");
        check(UsbScannerConfig.parseDateFromFileName("random_photo.jpg") == 0L,
                "Filename without date must return 0");

        check(UsbScannerConfig.isIgnoredDirectoryName(".thumbnails", false),
                "Hidden/thumbnail dirs must be ignored");
        check(UsbScannerConfig.isIgnoredDirectoryName("Android", true),
                "Root 'Android' directory on removable volume must be ignored");
        check(!UsbScannerConfig.isIgnoredDirectoryName("Android", false),
                "Nested 'Android' subfolder should not be blanket-ignored");
        check(!UsbScannerConfig.isIgnoredDirectoryName("DCIM", true),
                "DCIM directory must not be ignored");
        check(UsbScannerConfig.isIgnoredDirectoryName("", false),
                "Empty directory name must be ignored");

        check(UsbScannerConfig.resolveMediaType("shot.dng", null) == UsbScannerConfig.MEDIA_TYPE_IMAGE,
                "DNG must resolve as image media type");
        check(UsbScannerConfig.resolveMediaType("clip.mkv", null) == UsbScannerConfig.MEDIA_TYPE_VIDEO,
                "MKV must resolve as video media type");
        check("image/heic".equals(UsbScannerConfig.resolveMimeType("photo.heic", null)),
                "HEIC mime type mismatch");
    }

    private static void testDeviceSpoofHybridProfile() throws Exception {
        Path tmp = Files.createTempDirectory("morphe-spoof-test");
        try {
            File assetsDir = new File("extensions/shared/library/src/main/assets");
            Context ctx = new Context(tmp.toFile(), assetsDir);
            Utils.setContext(ctx);
            check(!DeviceSpoofHelper.isPatchIncluded(),
                    "DeviceSpoofHelper.isPatchIncluded() must default to false when unbundled");
            check(DeviceSpoofHelper.isOriginalDevice(),
                    "DeviceSpoofHelper.isOriginalDevice() must be true when unbundled");
            check(!DeviceSpoofHelper.isHybridAiEnabled(),
                    "DeviceSpoofHelper.isHybridAiEnabled() must be false when unbundled");

            DeviceSpoofHelper.setTestPatchIncludedOverride(Boolean.TRUE);
            DeviceSpoofHelper.init(ctx);

            // Explicitly test Hybrid 4K+AI profile behavior
            DeviceSpoofHelper.setProfile(ctx, DeviceSpoofHelper.PROFILE_HYBRID_4K_AI);
            SharedPreferences prefs = ctx.getSharedPreferences("morphe_settings", Context.MODE_PRIVATE);
            check(DeviceSpoofHelper.PROFILE_HYBRID_4K_AI.equals(
                            prefs.getString(DeviceSpoofHelper.PREF_KEY_PROFILE, "")),
                    "Selected hybrid-4k-ai profile must persist in prefs");
            check(DeviceSpoofHelper.isHybridAiEnabled(),
                    "isHybridAiEnabled() must be true for hybrid-4k-ai profile");
            check("Pixel XL".equals(DeviceSpoofHelper.getModel()),
                    "Hybrid backup identity must remain Pixel XL (unlimited original), got: " + DeviceSpoofHelper.getModel());
            check("marlin".equals(DeviceSpoofHelper.getDevice()),
                    "Hybrid backup device must remain marlin, got: " + DeviceSpoofHelper.getDevice());
            check("Pixel 10 Pro XL".equals(DeviceSpoofHelper.getAiModel()),
                    "Hybrid AI model must be Pixel 10 Pro XL, got: " + DeviceSpoofHelper.getAiModel());
            check("mustang".equals(DeviceSpoofHelper.getAiDevice()),
                    "Hybrid AI device must be mustang, got: " + DeviceSpoofHelper.getAiDevice());
            check("mustang".equals(DeviceSpoofHelper.getAiProduct()),
                    "Hybrid AI product must be mustang, got: " + DeviceSpoofHelper.getAiProduct());
            check("Google".equals(DeviceSpoofHelper.getAiManufacturer()),
                    "Hybrid AI manufacturer mismatch");
            check("google".equals(DeviceSpoofHelper.getAiBrand()),
                    "Hybrid AI brand mismatch");

            // AI feature passthrough resolves to universal system feature under hybrid-4k-ai
            String aiFeature = "com.google.android.feature.PIXEL_2025_EXPERIENCE";
            check("android.hardware.wifi".equals(DeviceSpoofHelper.resolveAiSystemFeature(aiFeature)),
                    "Hybrid profile must spoof PIXEL_2025_EXPERIENCE AI feature check to android.hardware.wifi");
            check(DeviceSpoofHelper.BLOCKED_FEATURE.equals(DeviceSpoofHelper.resolveSystemFeature("com.google.android.apps.photos.PIXEL_2024_MIDYEAR_EXPERIENCE")),
                    "Hybrid profile must keep 2024 midyear saver feature blocked on backup path");

            DeviceSpoofHelper.setProfile(ctx, DeviceSpoofHelper.PROFILE_PIXEL_XL);
            check(!DeviceSpoofHelper.isHybridAiEnabled(),
                    "isHybridAiEnabled() must be false under pixel-xl");
            check("Pixel XL".equals(DeviceSpoofHelper.getAiModel()),
                    "Under pixel-xl, getAiModel() must equal Pixel XL, got: " + DeviceSpoofHelper.getAiModel());

            DeviceSpoofHelper.setProfile(ctx, DeviceSpoofHelper.PROFILE_AUTO);
        } finally {
            DeviceSpoofHelper.setTestPatchIncludedOverride(null);
            Utils.setContext(null);
            Files.walk(tmp).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }
    }
}
