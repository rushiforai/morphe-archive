package app.dutchpharaoh.extension.gearslip;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;

/**
 * Gearslip's colours come from the phone's Material You palette (wallpaper or style setting), so a
 * new palette on the phone recolours Gearslip too. This hands Material's dynamic colour scheme a
 * fixed palette instead: the one Gearslip showed before the phone's Android 17 update, read back
 * from screenshots (primary #A6C8FF, secondary container #3F4565 with #DEE1FF on it), seed hue 259.6,
 * Material's Vibrant style.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class FixedColorsPatch {
    private static final Map<String, Integer> COLORS = new HashMap<>();

    static {
        COLORS.put("system_accent1_0", 0xFFFFFFFF);
        COLORS.put("system_accent1_10", 0xFFFDFCFF);
        COLORS.put("system_accent1_50", 0xFFEBF1FF);
        COLORS.put("system_accent1_100", 0xFFD4E3FF);
        COLORS.put("system_accent1_200", 0xFFA6C8FF);
        COLORS.put("system_accent1_300", 0xFF72ADFF);
        COLORS.put("system_accent1_400", 0xFF2992FF);
        COLORS.put("system_accent1_500", 0xFF0077DB);
        COLORS.put("system_accent1_600", 0xFF005FB0);
        COLORS.put("system_accent1_700", 0xFF004786);
        COLORS.put("system_accent1_800", 0xFF00315F);
        COLORS.put("system_accent1_900", 0xFF001C3B);
        COLORS.put("system_accent1_1000", 0xFF000000);
        COLORS.put("system_accent2_0", 0xFFFFFFFF);
        COLORS.put("system_accent2_10", 0xFFFEFBFF);
        COLORS.put("system_accent2_50", 0xFFF0EFFF);
        COLORS.put("system_accent2_100", 0xFFDEE1FF);
        COLORS.put("system_accent2_200", 0xFFBFC4EB);
        COLORS.put("system_accent2_300", 0xFFA4A9CE);
        COLORS.put("system_accent2_400", 0xFF898FB3);
        COLORS.put("system_accent2_500", 0xFF6F7598);
        COLORS.put("system_accent2_600", 0xFF575C7E);
        COLORS.put("system_accent2_700", 0xFF3F4565);
        COLORS.put("system_accent2_800", 0xFF292E4D);
        COLORS.put("system_accent2_900", 0xFF131937);
        COLORS.put("system_accent2_1000", 0xFF000000);
        COLORS.put("system_accent3_0", 0xFFFFFFFF);
        COLORS.put("system_accent3_10", 0xFFFFFBFF);
        COLORS.put("system_accent3_50", 0xFFF3EEFF);
        COLORS.put("system_accent3_100", 0xFFE4DFFF);
        COLORS.put("system_accent3_200", 0xFFC6C0F9);
        COLORS.put("system_accent3_300", 0xFFAAA5DC);
        COLORS.put("system_accent3_400", 0xFF8F8BC0);
        COLORS.put("system_accent3_500", 0xFF7671A5);
        COLORS.put("system_accent3_600", 0xFF5D598A);
        COLORS.put("system_accent3_700", 0xFF454171);
        COLORS.put("system_accent3_800", 0xFF2E2A59);
        COLORS.put("system_accent3_900", 0xFF191543);
        COLORS.put("system_accent3_1000", 0xFF000000);
        COLORS.put("system_neutral1_0", 0xFFFFFFFF);
        COLORS.put("system_neutral1_10", 0xFFFDFCFF);
        COLORS.put("system_neutral1_50", 0xFFECF1FD);
        COLORS.put("system_neutral1_100", 0xFFDEE2EF);
        COLORS.put("system_neutral1_200", 0xFFC2C6D2);
        COLORS.put("system_neutral1_300", 0xFFA6ABB7);
        COLORS.put("system_neutral1_400", 0xFF8C919C);
        COLORS.put("system_neutral1_500", 0xFF727782);
        COLORS.put("system_neutral1_600", 0xFF595E69);
        COLORS.put("system_neutral1_700", 0xFF424751);
        COLORS.put("system_neutral1_800", 0xFF2B313A);
        COLORS.put("system_neutral1_900", 0xFF171C24);
        COLORS.put("system_neutral1_1000", 0xFF000000);
        COLORS.put("system_neutral2_0", 0xFFFFFFFF);
        COLORS.put("system_neutral2_10", 0xFFFDFCFF);
        COLORS.put("system_neutral2_50", 0xFFEBF1FF);
        COLORS.put("system_neutral2_100", 0xFFDCE2F2);
        COLORS.put("system_neutral2_200", 0xFFC0C7D5);
        COLORS.put("system_neutral2_300", 0xFFA5ABBA);
        COLORS.put("system_neutral2_400", 0xFF8A919F);
        COLORS.put("system_neutral2_500", 0xFF717785);
        COLORS.put("system_neutral2_600", 0xFF585F6B);
        COLORS.put("system_neutral2_700", 0xFF404753);
        COLORS.put("system_neutral2_800", 0xFF2A313C);
        COLORS.put("system_neutral2_900", 0xFF151C27);
        COLORS.put("system_neutral2_1000", 0xFF000000);
        COLORS.put("system_primary_dark", 0xFFA6C8FF);
        COLORS.put("system_on_primary_dark", 0xFF00315F);
        COLORS.put("system_primary_container_dark", 0xFF004786);
        COLORS.put("system_on_primary_container_dark", 0xFFD4E3FF);
        COLORS.put("system_secondary_dark", 0xFFBFC4EB);
        COLORS.put("system_on_secondary_dark", 0xFF292E4D);
        COLORS.put("system_secondary_container_dark", 0xFF3F4565);
        COLORS.put("system_on_secondary_container_dark", 0xFFDEE1FF);
        COLORS.put("system_tertiary_dark", 0xFFC6C0F9);
        COLORS.put("system_on_tertiary_dark", 0xFF2E2A59);
        COLORS.put("system_tertiary_container_dark", 0xFF454171);
        COLORS.put("system_on_tertiary_container_dark", 0xFFE4DFFF);
        COLORS.put("system_background_dark", 0xFF0E141C);
        COLORS.put("system_on_background_dark", 0xFFDEE2EF);
        COLORS.put("system_surface_dark", 0xFF0E141C);
        COLORS.put("system_on_surface_dark", 0xFFDEE2EF);
        COLORS.put("system_surface_variant_dark", 0xFF404753);
        COLORS.put("system_on_surface_variant_dark", 0xFFC0C7D5);
        COLORS.put("system_outline_dark", 0xFF8A919F);
        COLORS.put("system_outline_variant_dark", 0xFF404753);
        COLORS.put("system_surface_dim_dark", 0xFF0E141C);
        COLORS.put("system_surface_bright_dark", 0xFF343943);
        COLORS.put("system_surface_container_lowest_dark", 0xFF090E17);
        COLORS.put("system_surface_container_low_dark", 0xFF171C24);
        COLORS.put("system_surface_container_dark", 0xFF1B2029);
        COLORS.put("system_surface_container_high_dark", 0xFF252A33);
        COLORS.put("system_surface_container_highest_dark", 0xFF30353E);
        COLORS.put("system_error_dark", 0xFFFFB4AB);
        COLORS.put("system_on_error_dark", 0xFF690005);
        COLORS.put("system_error_container_dark", 0xFF93000A);
        COLORS.put("system_on_error_container_dark", 0xFFFFDAD6);
        COLORS.put("system_inverse_surface_dark", 0xFFDEE2EF);
        COLORS.put("system_inverse_on_surface_dark", 0xFF2B313A);
        COLORS.put("system_inverse_primary_dark", 0xFF005FB0);
        COLORS.put("system_surface_tint_dark", 0xFFA6C8FF);
        COLORS.put("system_primary_fixed", 0xFFD4E3FF);
        COLORS.put("system_primary_fixed_dim", 0xFFA6C8FF);
        COLORS.put("system_on_primary_fixed", 0xFF001C3B);
        COLORS.put("system_on_primary_fixed_variant", 0xFF004786);
        COLORS.put("system_secondary_fixed", 0xFFDEE1FF);
        COLORS.put("system_secondary_fixed_dim", 0xFFBFC4EB);
        COLORS.put("system_on_secondary_fixed", 0xFF131937);
        COLORS.put("system_on_secondary_fixed_variant", 0xFF3F4565);
        COLORS.put("system_tertiary_fixed", 0xFFE4DFFF);
        COLORS.put("system_tertiary_fixed_dim", 0xFFC6C0F9);
        COLORS.put("system_on_tertiary_fixed", 0xFF191543);
        COLORS.put("system_on_tertiary_fixed_variant", 0xFF454171);
        COLORS.put("system_primary_light", 0xFF005FB0);
        COLORS.put("system_on_primary_light", 0xFFFFFFFF);
        COLORS.put("system_primary_container_light", 0xFFD4E3FF);
        COLORS.put("system_on_primary_container_light", 0xFF004786);
        COLORS.put("system_secondary_light", 0xFF575C7E);
        COLORS.put("system_on_secondary_light", 0xFFFFFFFF);
        COLORS.put("system_secondary_container_light", 0xFFDEE1FF);
        COLORS.put("system_on_secondary_container_light", 0xFF3F4565);
        COLORS.put("system_tertiary_light", 0xFF5D598A);
        COLORS.put("system_on_tertiary_light", 0xFFFFFFFF);
        COLORS.put("system_tertiary_container_light", 0xFFE4DFFF);
        COLORS.put("system_on_tertiary_container_light", 0xFF454171);
        COLORS.put("system_background_light", 0xFFF9F9FF);
        COLORS.put("system_on_background_light", 0xFF171C24);
        COLORS.put("system_surface_light", 0xFFF9F9FF);
        COLORS.put("system_on_surface_light", 0xFF171C24);
        COLORS.put("system_surface_variant_light", 0xFFDCE2F2);
        COLORS.put("system_on_surface_variant_light", 0xFF404753);
        COLORS.put("system_outline_light", 0xFF717785);
        COLORS.put("system_outline_variant_light", 0xFFC0C7D5);
        COLORS.put("system_surface_dim_light", 0xFFD5DAE6);
        COLORS.put("system_surface_bright_light", 0xFFF9F9FF);
        COLORS.put("system_surface_container_lowest_light", 0xFFFFFFFF);
        COLORS.put("system_surface_container_low_light", 0xFFF0F3FF);
        COLORS.put("system_surface_container_light", 0xFFE9EEFA);
        COLORS.put("system_surface_container_high_light", 0xFFE4E8F4);
        COLORS.put("system_surface_container_highest_light", 0xFFDEE2EF);
        COLORS.put("system_error_light", 0xFFBA1A1A);
        COLORS.put("system_on_error_light", 0xFFFFFFFF);
        COLORS.put("system_error_container_light", 0xFFFFDAD6);
        COLORS.put("system_on_error_container_light", 0xFF93000A);
        COLORS.put("system_inverse_surface_light", 0xFF2B313A);
        COLORS.put("system_inverse_on_surface_light", 0xFFECF1FD);
        COLORS.put("system_inverse_primary_light", 0xFFA6C8FF);
        COLORS.put("system_surface_tint_light", 0xFF005FB0);
    }

    private static Context wrapped;
    private static Context wrappedBase;

    private FixedColorsPatch() {
    }

    /** The context Material reads the system palette from, with the fixed palette in place of the phone's. */
    public static synchronized Context context(Context context) {
        if (context == null) return null;
        Context base = context;
        if (base == wrappedBase && wrapped != null) return wrapped;
        try {
            Resources real = base.getResources();
            Resources fixed = new FixedResources(real);
            wrapped = new ContextWrapper(base) {
                @Override
                public Resources getResources() {
                    return fixed;
                }
            };
            wrappedBase = base;
            return wrapped;
        } catch (Throwable t) {
            Log.e("DutchPharaoh", "fixed colors", t);
            return context;
        }
    }

    private static final class FixedResources extends Resources {
        private final Resources real;

        FixedResources(Resources real) {
            super(real.getAssets(), real.getDisplayMetrics(), real.getConfiguration());
            this.real = real;
        }

        private Integer fixed(int id) {
            if ((id >>> 24) != 0x01) return null; // only android's own resources
            try {
                return COLORS.get(real.getResourceEntryName(id));
            } catch (Resources.NotFoundException e) {
                return null;
            }
        }

        @Override
        public int getColor(int id, Theme theme) throws NotFoundException {
            Integer color = fixed(id);
            return color != null ? color : real.getColor(id, theme);
        }

        @Override
        public int getColor(int id) throws NotFoundException {
            Integer color = fixed(id);
            return color != null ? color : real.getColor(id);
        }
    }
}
