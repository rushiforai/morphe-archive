package dev.syrup.tekelsilen.extension;

import app.reseam.runtime.Export;

import androidx.compose.runtime.o;
import androidx.compose.runtime.q0;

import com.vodafone.selfservis.core.model.general.Amount;
import com.vodafone.selfservis.core.model.general.DetailedPackageInfo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shows how much has been used below each bar of the tariff card.
 *
 * <p>The app only passes the remaining and total amounts to the card, as rounded texts. The used
 * amount is calculated when the app creates those, from what the server sent.
 */
@SuppressWarnings("unused")
public final class UsedAmount {
    private static final String[] DATA_UNITS = {"B", "KB", "MB", "GB"};

    /** The app compares these objects by content. Equal ones have the same rounded amounts. */
    private static final Map<r40.f, String> USED = new ConcurrentHashMap<>();

    /** Called when the app has created the texts for one bar. */
    @Export
    public static void remember(DetailedPackageInfo info, r40.f bar) {
        if (bar.f) return;
        String used = used(info.getCredit(), info.getInitialCredit(), bar.e);
        if (used == null) {
            USED.remove(bar);
        } else {
            USED.put(bar, used);
        }
    }

    /** What {@link #show} adds to this bar, or null. */
    static String of(r40.f bar) {
        return bar == null ? null : USED.get(bar);
    }

    /** For bars that are not from the server. */
    static void restore(r40.f bar, String used) {
        USED.putIfAbsent(bar, used);
    }

    private static String used(Amount remaining, Amount total, String type) {
        if (remaining == null || total == null || remaining.unit == null || total.unit == null) return null;
        double left = remaining.getValue();
        double all = total.getValue();
        int leftUnit = dataUnit(remaining.unit);
        int allUnit = dataUnit(total.unit);
        if (leftUnit >= 0 && allUnit >= 0) {
            double bytes = Math.max(all * Math.pow(1024, allUnit) - left * Math.pow(1024, leftUnit), 0);
            // Nothing used is shown in the unit of the package, anything else in the largest fitting one.
            int unit = bytes == 0 ? Math.max(allUnit, 2) : 0;
            while (bytes >= 1024 && unit < DATA_UNITS.length - 1) {
                bytes /= 1024;
                unit++;
            }
            return number(bytes, unit == 3 ? 2 : unit == 0 ? 0 : 1) + " " + DATA_UNITS[unit];
        }
        if (!remaining.unit.equalsIgnoreCase(total.unit)) return null;
        double used = Math.max(all - left, 0);
        if (total.unit.equalsIgnoreCase("Sn")) {
            // Rounded up because the app rounds the remaining minutes down. Together they are the total.
            return number(Math.ceil(used / 60), 0) + " DK";
        }
        return number(used, 1) + " " + ("SMS".equals(type) ? "SMS" : total.unit);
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

    /** Called while drawing, right after a bar. */
    @Export
    public static void show(r40.f bar, o composer) {
        q0 q = (q0) composer;
        String used = Settings.isOn("used_amounts") ? of(bar) : null;
        if (used == null) {
            q.Y(0x7e4e2001);
        } else {
            q.Y(0x7e4e2002);
            q1.j2.a(q, androidx.compose.foundation.layout.e.d(i3.p.b, fq.e.b));
            // The default values are skipped with the bit masks. The style is that of the renewal date.
            t4.a1 small = ((r2.z8) q.j(r2.b9.a)).o;
            t4.a1 style = t4.a1.a(small, fq.a.T, 0, null, null, 0, null, 0, 0, null, null, 0, 0xFFFFFE);
            String text = kt0.d0.g(pz.g.remaining_consumed_value_template, new Object[] {used}, q);
            r2.p8.b(text, null, 0, 0, null, null, 0, null, null, 0, 0, false, 0, 0, null, style, q, 0, 0, 0xFFFE);
        }
        q.p(false);
    }
}
