import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Looper;

import java.io.FileOutputStream;

public final class IconProbe {
    private static Resources open(String path) throws Exception {
        AssetManager am = AssetManager.class.getDeclaredConstructor().newInstance();
        int cookie = (Integer) AssetManager.class.getMethod("addAssetPath", String.class).invoke(am, path);
        if (cookie == 0) throw new AssertionError(path);
        return new Resources(am, Resources.getSystem().getDisplayMetrics(), new Configuration());
    }

    private static Bitmap render(Resources r, int id, int size) {
        AdaptiveIconDrawable icon = (AdaptiveIconDrawable) r.getDrawable(id, null);
        if (Build.VERSION.SDK_INT >= 33 && icon.getMonochrome() == null) throw new AssertionError("monochrome");
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        icon.setBounds(0, 0, size, size);
        icon.draw(new Canvas(bitmap));
        return bitmap;
    }

    private static int find(Resources r, String name) {
        int id = r.getIdentifier(name, "mipmap", "app.geminipatch.icons");
        if (id == 0) throw new AssertionError(name);
        return id;
    }

    public static void main(String[] args) {
        try {
            verify(args);
        } catch (Throwable error) {
            error.printStackTrace();
            System.exit(1);
        }
    }

    private static void verify(String[] args) throws Exception {
        Looper.prepareMainLooper();
        boolean labelsEnabled = Build.VERSION.SDK_INT == 31;
        if (labelsEnabled) android.graphics.Typeface.class.getDeclaredMethod("loadPreinstalledSystemFontMap").invoke(null);
        Resources icons = open(args[0]);
        Bitmap sheet = Bitmap.createBitmap(1056, 590, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(sheet);
        c.drawColor(Color.rgb(232, 236, 245));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.rgb(32, 40, 62));
        p.setTextSize(26);
        p.setFakeBoldText(true);
        String[] styles = {"a", "b", "c", "e"};
        String[] labels = {"A   Midnight", "B   Electric", "C   Morphe", "E   Mint"};
        for (int row = 0; row < 2; row++) {
            int y = 96 + 250 * row;
            p.setTextAlign(Paint.Align.LEFT);
            if (labelsEnabled) c.drawText(row == 0 ? "Gemini" : "Google", 30, y + 88, p);
            p.setTextAlign(Paint.Align.CENTER);
            for (int col = 0; col < 4; col++) {
                int x = 244 + 220 * col;
                if (labelsEnabled && row == 0) c.drawText(labels[col], x, 58, p);
                int id = find(icons, (row == 0 ? "gemini_" : "google_") + styles[col]);
                c.drawBitmap(render(icons, id, 160), x - 80, y, p);
                c.drawBitmap(render(icons, id, 44), x - 22, y + 174, p);
            }
        }
        try (FileOutputStream out = new FileOutputStream(args[1])) {
            sheet.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
        for (int i = 2; i < args.length; i += 3) {
            // Fresh resources avoid reusing vector caches created at preview size.
            Resources reference = open(args[0]);
            Resources patched = open(args[i]);
            int id = Integer.decode(args[i + 1]);
            String name = args[i + 2];
            for (int size : new int[]{48, 160}) {
                if (!render(patched, id, size).sameAs(render(reference, find(reference, name), size)))
                    throw new AssertionError(name + " differs at " + size);
            }
            System.out.println("Matched " + name + " in " + patched.getResourceName(id));
        }
    }
}
