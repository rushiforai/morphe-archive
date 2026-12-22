package dev.syrup.tekelsilen.extension;

import app.reseam.runtime.Export;

import com.vodafone.selfservis.core.model.general.Amount;
import com.vodafone.selfservis.core.model.general.DetailedPackageInfo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates how much of a package has been used. The app only shows what is left and the total, both
 * rounded, so this is calculated from what the server sent.
 */
@SuppressWarnings("unused")
public final class UsedAmount {
    private static final String[] DATA_UNITS = {"B", "KB", "MB", "GB"};

    /** The package whose bar the app is creating on this thread, while it does. */
    private static final ThreadLocal<DetailedPackageInfo> CREATING = new ThreadLocal<>();

    private UsedAmount() {
    }

    /** Called before the app creates the bar of a package on the "Kalan Kullanımlarım" page. */
    @Export
    public static void beginBar(DetailedPackageInfo info) {
        CREATING.set(info);
    }

    @Export
    public static void endBar() {
        CREATING.remove();
    }

    /** The total of the bar that is being created, with the used amount added after it. */
    @Export
    public static String barTotal(String total) {
        DetailedPackageInfo info = CREATING.get();
        if (info == null || total == null || info.isUnlimited()) return total;
        String used = of(info);
        // Minutes and SMS share a row, so nothing is added when there is nothing to tell.
        if (used == null || used.startsWith("0 ")) return total;
        return total + " · " + usedText(used);
    }

    /** For example "57.1 GB used", with the app's own text. */
    static String usedText(String used) {
        return App.string("remaining_consumed_value_template", "%s used").replace("%s", used);
    }

    /** For example "2.9 GB left", with the app's own text. */
    static String leftText(String left) {
        return App.string("remaining_used_value_template", "%s left").replace("%s", left);
    }

    /** How much of the package has been used, for example "57.1 GB", or null if unknown. */
    static String of(DetailedPackageInfo info) {
        Amount remaining = info.getCredit();
        Amount total = info.getInitialCredit();
        if (remaining == null || total == null || remaining.unit == null || total.unit == null) return null;
        double left = remaining.getValue();
        double all = total.getValue();
        int leftUnit = dataUnit(remaining.unit);
        int allUnit = dataUnit(total.unit);
        if (leftUnit >= 0 && allUnit >= 0) {
            return data(Math.max(all * Math.pow(1024, allUnit) - left * Math.pow(1024, leftUnit), 0), allUnit);
        }
        if (!remaining.unit.equalsIgnoreCase(total.unit)) return null;
        return amount(Math.max(all - left, 0), total.unit, info.getTrafficType(), true);
    }

    /** What is left of the package, for example "2.9 GB", or null if unknown. */
    static String left(DetailedPackageInfo info) {
        return format(info.getCredit(), info.getTrafficType());
    }

    /** The size of the package, for example "60 GB", or null if unknown. */
    static String total(DetailedPackageInfo info) {
        return format(info.getInitialCredit(), info.getTrafficType());
    }

    private static String format(Amount amount, String type) {
        if (amount == null || amount.unit == null) return null;
        int unit = dataUnit(amount.unit);
        if (unit >= 0) return data(amount.getValue() * Math.pow(1024, unit), unit);
        return amount(amount.getValue(), amount.unit, type, false);
    }

    /** Nothing is shown in the unit of the package, anything else in the largest fitting one. */
    private static String data(double bytes, int packageUnit) {
        int unit = bytes == 0 ? Math.max(packageUnit, 2) : 0;
        while (bytes >= 1024 && unit < DATA_UNITS.length - 1) {
            bytes /= 1024;
            unit++;
        }
        return number(bytes, unit == 3 ? 2 : unit == 0 ? 0 : 1) + " " + DATA_UNITS[unit];
    }

    private static String amount(double value, String unit, String type, boolean used) {
        // Minutes come in seconds. The app rounds what is left down, so the used ones are rounded up.
        if (unit.equalsIgnoreCase("Sn")) {
            return number(used ? Math.ceil(value / 60) : Math.floor(value / 60), 0) + " DK";
        }
        return number(value, 1) + " " + ("SMS".equals(type) ? "SMS" : unit);
    }

    private static int dataUnit(String unit) {
        for (int i = 0; i < DATA_UNITS.length; i++) {
            if (DATA_UNITS[i].equalsIgnoreCase(unit)) return i;
        }
        return -1;
    }

    private static String number(double value, int decimals) {
        BigDecimal rounded = BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP);
        return rounded.signum() == 0 ? "0" : rounded.stripTrailingZeros().toPlainString();
    }
}
