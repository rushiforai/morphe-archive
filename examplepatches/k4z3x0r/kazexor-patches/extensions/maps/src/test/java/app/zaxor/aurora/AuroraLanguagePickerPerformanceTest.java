package app.zaxor.aurora;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.os.Looper;

import java.util.Arrays;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 32, manifest = Config.NONE)
public final class AuroraLanguagePickerPerformanceTest {
    private static final long OPEN_P95_LIMIT_NANOS = 1_000_000_000L;

    @Test
    public void languagePickerOpenAndFirstRenderStayBounded() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        AuroraTokens.BrandSpec brand = new AuroraTokens.BrandSpec(
            "Aurora Perf", "Locale Picker", "1.0", "1.0",
            0xFF38BDF8, 0xFFA855F7, 0xFF34D399,
            "https://example.invalid", new String[] { "Aurora" });

        for (int i = 0; i < 3; i++) {
            Dialog warmup = AuroraLanguagePickerDialog.show(activity, brand, "en", null);
            assertNotNull(warmup);
            warmup.dismiss();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }

        long[] openNanos = new long[20];
        for (int i = 0; i < openNanos.length; i++) {
            long start = System.nanoTime();
            Dialog dialog = AuroraLanguagePickerDialog.show(activity, brand, "en", null);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            openNanos[i] = System.nanoTime() - start;
            assertNotNull(dialog);
            dialog.dismiss();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
        Arrays.sort(openNanos);
        int p95Index = (int) Math.ceil(openNanos.length * 0.95) - 1;
        assertTrue("Picker open/first-render p95 exceeded 1 s: " + openNanos[p95Index] + " ns",
            openNanos[p95Index] < OPEN_P95_LIMIT_NANOS);

        activity.finish();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }
}
