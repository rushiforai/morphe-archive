import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.graphics.fonts.FontFamily;
import java.io.File;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/** app_process starts without the system font map. Install one before initializing any views. */
final class ProbeFonts {
    static void install() throws Exception {
        Font font = new Font.Builder(new File("/system/fonts/Roboto-Regular.ttf")).build();
        Method make = Typeface.class.getDeclaredMethod("createFromFamilies", String.class, FontFamily[].class);
        make.setAccessible(true);
        Typeface face = (Typeface) make.invoke(null, "sans-serif",
            new FontFamily[]{new FontFamily.Builder(font).build()});
        Map<String, Typeface> families = Map.of("sans-serif", face, "serif", face, "monospace", face);
        try {
            // Android 17 QPR2 also takes a list of aliases.
            Method set = Typeface.class.getDeclaredMethod("setSystemFontMap", Map.class, List.class);
            set.setAccessible(true);
            set.invoke(null, families, List.of());
        } catch (NoSuchMethodException olderPlatform) {
            Method set = Typeface.class.getDeclaredMethod("setSystemFontMap", Map.class);
            set.setAccessible(true);
            set.invoke(null, families);
        }
    }
}
