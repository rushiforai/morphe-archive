/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.os.Parcel;
import android.os.Parcelable;
import app.zaxor.extension.zalo.chat.ChatExporter.Record;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35}, manifest = Config.NONE)
public class CalendarJumpTest {
    public static final class Id implements Parcelable {
        final String[] parts;
        Id(String... parts) { this.parts = parts; }
        public int describeContents() { return 0; }
        public void writeToParcel(Parcel parcel, int flags) {
            for (String part : parts) parcel.writeString(part);
        }
    }
    public static final class Params {
        final Id id;
        public Params(boolean flags, Id id, Object reference, String source, String extra) {
            this.id = id;
            assertFalse(flags);
            assertNull(reference);
            assertEquals("", source);
            assertEquals("", extra);
        }
    }
    public static final class Host extends Activity {
        Id received;
        String chat;
        public static void navigate(String chat, Host host, Params params) {
            host.received = params.id;
            host.chat = chat;
        }
    }
    private static CalendarJump session(Host host, String chat, AtomicBoolean allowed) throws Exception {
        return new CalendarJump(chat, host, Activity.class.getMethod("getWindow"),
            Host.class.getMethod("navigate", String.class, Host.class, Params.class),
            Params.class.getConstructors()[0], allowed::get);
    }
    @Test public void rejectsMissingIdsAndWrongConversation() {
        assertFalse(CalendarJump.matches(new Id("0", "", "123", "5"), "123"));
        assertFalse(CalendarJump.matches(new Id("1", "2", "123", "5"), "group_123"));
        assertFalse(CalendarJump.matches(new Id("1", "2", "123"), "123"));
        assertFalse(CalendarJump.matches(new Id("1", "2", "123", "5", "6"), "123"));
        assertFalse(CalendarJump.supported("group_0"));
        assertFalse(CalendarJump.supported("123/45"));
        assertTrue(CalendarJump.matches(new Id("0", "12", "group_123", "5"), "group_123"));
    }
    @Test public void equalTimestampsUseExactSelectedRecordAndOnlyOnce() throws Exception {
        for (String chat : new String[]{"123", "group_123"}) {
            var controller = Robolectric.buildActivity(Host.class).setup();
            Host host = controller.get();
            AtomicBoolean allowed = new AtomicBoolean(true);
            CalendarJump session = session(host, chat, allowed);
            Record first = new Record("A", false, 1234, "same");
            Record second = new Record("A", false, 1234, "same");
            Id target = new Id("11", "12", chat, "5");
            session.remember(first, new Id("9", "10", chat, "5"));
            session.remember(second, target);
            List<Record> rows = ChatCalendar.index(Arrays.asList(first, second), Calendar.getInstance())
                .values().iterator().next().rows;
            assertTrue(session.available(host, rows.get(1)));
            assertFalse(session.open(host, new Record("A", false, 1234, "same")));
            allowed.set(false);
            assertFalse(session.open(host, second));
            assertNull(host.received);
            allowed.set(true);
            assertTrue(session.open(host, rows.get(1)));
            assertSame(target, host.received);
            assertEquals(chat, host.chat);
            assertFalse(session.open(host, first));
            controller.pause().stop().destroy();
        }
    }
    @Test public void refusesAnotherWindowAndSessionAfterPause() throws Exception {
        ZaloEnv.ensureActivityTracking(RuntimeEnvironment.getApplication());
        var other = Robolectric.buildActivity(Activity.class).setup();
        var controller = Robolectric.buildActivity(Host.class).setup();
        Host host = controller.get();
        CalendarJump session = session(host, "123", new AtomicBoolean(true));
        Record row = new Record("A", false, 88, "sample");
        session.remember(row, new Id("1", "2", "123", "3"));
        assertFalse(session.open(other.get(), row));
        assertTrue(session.available(host, row));
        controller.pause().resume();
        assertFalse(session.open(host, row));
        assertNull(host.received);
        controller.pause().stop().destroy();
        other.pause().stop().destroy();
    }
}
