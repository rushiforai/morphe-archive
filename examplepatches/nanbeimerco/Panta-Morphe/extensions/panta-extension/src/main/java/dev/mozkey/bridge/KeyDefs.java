package dev.mozkey.bridge;

import android.content.Context;
import java.io.File;

/** The folder where Gboard keeps the keys it has read from its XML files. */
public final class KeyDefs {
    private static final String NAME = "kb_def";

    private KeyDefs() {}

    /**
     * Gboard marks the folder with Android's version and its own only. Patched again, the same Gboard
     * would go on with the keys of the patches before, so the time of the install is in the name too.
     */
    public static String folder(Context ctx) {
        try {
            String name = NAME + Long.toString(
                ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).lastUpdateTime, 36);
            File parent = new File(ctx.getCacheDir(), "auto_clean");
            new Thread(() -> clearOthers(parent, name), "panta-key-defs").start();
            return name;
        } catch (Throwable t) {
            return NAME;
        }
    }

    /** Gboard clears what is left of its other versions, but takes the folders of this one for good. */
    static void clearOthers(File parent, String name) {
        File[] old = parent.listFiles((dir, n) -> n.startsWith(NAME) && !n.startsWith(name));
        if (old != null) for (File f : old) delete(f);
    }

    private static void delete(File f) {
        File[] inside = f.listFiles();
        if (inside != null) for (File i : inside) delete(i);
        f.delete();
    }
}
