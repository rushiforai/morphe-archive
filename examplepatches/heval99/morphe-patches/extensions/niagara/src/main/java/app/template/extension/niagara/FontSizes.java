package app.template.extension.niagara;

import android.content.Context;
import android.content.res.Resources;

/** "Larger font sizes": the labels of the added sizes are new string resources, whose ids are only known on the device. */
public final class FontSizes {
    private FontSizes() { }

    /** The id of the string [name], or [stock] (the label of the largest stock size) when it cannot be found. */
    public static int labelId(int stock, String name) {
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            if (context == null) return stock;
            Resources resources = context.getResources();
            // The package of the resource table: it keeps its name when the app is renamed.
            int id = resources.getIdentifier(name, "string", resources.getResourcePackageName(stock));
            return id != 0 ? id : stock;
        } catch (Throwable t) {
            return stock;
        }
    }
}
