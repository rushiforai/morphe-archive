package app.agcclean.extension.photos;

import android.content.pm.PackageManager;
import java.util.List;

/** AGC Clean, whose signing key differs per user, so Photos can't recognise it by its key. */
public final class TrustedCamera {
    private static final String AUTHORITY = "com.agc.gcam96clean.specialtypes.SpecialTypesProvider";

    /** Called while Photos lists the cameras that it asks for previews. */
    public static void addTo(List<String> authorities, PackageManager packages) {
        if (packages.resolveContentProvider(AUTHORITY, 0) != null) authorities.add(AUTHORITY);
    }
}
