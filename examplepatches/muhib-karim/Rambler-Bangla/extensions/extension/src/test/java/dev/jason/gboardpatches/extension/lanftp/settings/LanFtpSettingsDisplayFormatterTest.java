package dev.jason.gboardpatches.extension.lanftp.settings;
import org.junit.*;
import java.util.*;
import static org.junit.Assert.*;
public final class LanFtpSettingsDisplayFormatterTest {
    private static final long KIB = 1024L;
    private static final long MIB = KIB * 1024L;
    private static final long GIB = MIB * 1024L;
    @Test public void byteCountsUseWindowsStyleBinaryUnitsAndThreeSignificantDigits() {
        assertEquals("0B", LanFtpSettingsDisplayFormatter.formatBytes(0L)); assertEquals("1023B", LanFtpSettingsDisplayFormatter.formatBytes(1023L));
        assertEquals("1KB", LanFtpSettingsDisplayFormatter.formatBytes(KIB));
        assertEquals("2.61MB", LanFtpSettingsDisplayFormatter.formatBytes(Math.round(2.612d * MIB)));
        assertEquals("96.4MB", LanFtpSettingsDisplayFormatter.formatBytes(Math.round(96.4375d * MIB)));
        assertEquals("706MB", LanFtpSettingsDisplayFormatter.formatBytes(Math.round(705.6d * MIB)));
        assertEquals("2.61GB", LanFtpSettingsDisplayFormatter.formatBytes(Math.round(2.612d * GIB)));
    }
    @Test public void timestampsUseThePhoneTimeZoneAndRequestedCalendarShape() {
        TimeZone losAngeles = TimeZone.getTimeZone("America/Los_Angeles"); Calendar calendar = new GregorianCalendar(losAngeles); calendar.clear();
        calendar.set(2026, Calendar.AUGUST, 28, 18, 0, 15);
        assertEquals("2026/8/28 18:00:15", LanFtpSettingsDisplayFormatter.formatTimestamp(calendar.getTimeInMillis(), losAngeles));
        assertEquals("2026/8/29 10:00:15", LanFtpSettingsDisplayFormatter.formatTimestamp(calendar.getTimeInMillis(), TimeZone.getTimeZone("Asia/Tokyo")));
    }
    @Test public void transferRateUsesTheSameWindowsStyleUnits() {
        assertEquals("12.5MB/s", LanFtpSettingsDisplayFormatter.formatRate(Math.round(12.5d * MIB)));
    }
}
