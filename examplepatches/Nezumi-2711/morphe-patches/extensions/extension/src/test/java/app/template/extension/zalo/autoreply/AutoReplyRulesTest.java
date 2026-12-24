package app.template.extension.zalo.autoreply;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

import app.template.extension.zalo.autoreply.AutoReplyRules.Template;

public class AutoReplyRulesTest {
    private static final long HOUR = 60 * 60 * 1000L;
    private static final long DAY = 24 * HOUR;
    private static final long NOON = 20_000 * DAY + 12 * HOUR;

    private static Template template(long id, int scope, Integer... uids) {
        return new Template(id, true, NOON, NOON + DAY, "t" + id, (byte) scope, Arrays.asList(uids));
    }

    private static Template range(long start, long end) {
        return new Template(1, true, start, end, "t", (byte) 0, null);
    }

    @Test
    public void mostSpecificReceiverWins() {
        java.util.List<Template> all = Arrays.asList(
            template(1, 0), template(2, 1), template(3, 3, 7), template(4, 2, 5));
        assertEquals(4, AutoReplyRules.pick(all, "5", true, NOON).id);
        assertEquals(3, AutoReplyRules.pick(all, "6", true, NOON).id);
        assertEquals(1, AutoReplyRules.pick(all, "7", true, NOON).id);
        assertEquals(2, AutoReplyRules.pick(all, "8", false, NOON).id);
    }

    @Test
    public void onlyListedFriendsAndEnabledTemplatesAnswer() {
        assertNull(AutoReplyRules.pick(Collections.singletonList(template(1, 2, 5)), "6", true, NOON));
        Template off = new Template(1, false, NOON, NOON + DAY, "t", (byte) 0, null);
        Template empty = new Template(2, true, NOON, NOON + DAY, " ", (byte) 0, null);
        assertNull(AutoReplyRules.pick(Arrays.asList(off, empty), "5", true, NOON));
    }

    @Test
    public void rangeRepeatsDailyAndMayCrossMidnight() {
        assertTrue(answers(range(NOON, NOON + 90 * 60_000), NOON + 3 * DAY + HOUR));
        assertFalse(answers(range(NOON, NOON + 90 * 60_000), NOON + 3 * DAY + 2 * HOUR));
        assertFalse(answers(range(NOON, NOON + 90 * 60_000), NOON - 1));
        // 18:00 to 07:30 the next day.
        Template night = range(NOON + 6 * HOUR, NOON + 6 * HOUR + 27 * HOUR / 2);
        assertTrue(answers(night, NOON + 9 * DAY + 18 * HOUR));
        assertFalse(answers(night, NOON + 9 * DAY));
        // A day before the template was written still counts.
        assertTrue(answers(range(NOON, NOON + DAY), NOON - 5 * HOUR));
        assertFalse(answers(range(NOON, NOON), NOON));
    }

    private static boolean answers(Template template, long now) {
        return AutoReplyRules.pick(Collections.singletonList(template), "5", true, now) != null;
    }

    @Test
    public void pickedHoursRoundTrip() {
        long midnight = 20_000 * DAY;
        assertEquals(DAY, AutoReplyRules.range(midnight, 0, 0)[1] - AutoReplyRules.range(midnight, 0, 0)[0]);
        long[] night = AutoReplyRules.range(midnight, 18 * 60, 7 * 60 + 30);
        assertTrue(answers(range(night[0], night[1]), midnight + DAY + 2 * HOUR));
        assertFalse(answers(range(night[0], night[1]), midnight + 8 * HOUR));
        assertEquals("18:00 – 07:30", AutoReplyRules.hours(true, 18 * 60, 7 * 60 + 30, night[1] - night[0]));
        assertEquals("Cả ngày", AutoReplyRules.hours(true, 0, 0, DAY));
    }

    @Test
    public void namesReceivers() {
        assertEquals("Mọi người", AutoReplyRules.receivers(true, 0, Collections.emptyList(), 0));
        assertEquals("A, B", AutoReplyRules.receivers(true, 2, Arrays.asList("A", "B"), 2));
        assertEquals("A và 2 người khác", AutoReplyRules.receivers(true, 2, Arrays.asList("A", "B"), 3));
        assertEquals("1 friend", AutoReplyRules.receivers(false, 2, Collections.emptyList(), 1));
        assertEquals("Bạn bè, trừ A", AutoReplyRules.receivers(true, 3, Collections.singletonList("A"), 1));
        assertEquals("All friends", AutoReplyRules.receivers(false, 3, Collections.emptyList(), 0));
    }

    private static ByteBuffer header() {
        ByteBuffer out = ByteBuffer.allocate(512).order(ByteOrder.LITTLE_ENDIAN);
        out.put((byte) 1).putInt(261201);
        text(out, "{\"sessionId\":1}");
        return out.put((byte) 3).put((byte) 0);
    }

    private static void text(ByteBuffer out, String text) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        out.putInt(bytes.length).put(bytes);
    }

    private static byte[] done(ByteBuffer out) {
        return Arrays.copyOf(out.array(), out.position());
    }

    private static void body(ByteBuffer out) {
        out.putLong(NOON).putLong(NOON + HOUR);
        text(out, "Mình đang bận 🙏");
        out.put((byte) 2);
        text(out, "[\"RRULE:FREQ=DAILY\"]");
        out.putInt(2).putInt(5).putInt(700_000_000);
    }

    @Test
    public void readsZaloRequests() {
        ByteBuffer create = header();
        body(create);
        AutoReplyRules.Request created = AutoReplyRules.parse(AutoReplyRules.CREATE, done(create), 42);
        assertEquals(42, created.template.id);
        assertTrue(created.template.enabled);
        assertEquals("Mình đang bận 🙏", created.template.content);
        assertEquals(Arrays.asList(5, 700_000_000), created.template.uids);
        assertEquals("[\"RRULE:FREQ=DAILY\"]", created.recurrence);

        ByteBuffer update = header().putLong(9).put((byte) 0);
        body(update);
        AutoReplyRules.Request updated = AutoReplyRules.parse(AutoReplyRules.UPDATE, done(update), 42);
        assertEquals(9, updated.template.id);
        assertFalse(updated.template.enabled);
        assertEquals(NOON + HOUR, updated.template.end);

        assertEquals(9, AutoReplyRules.parse(AutoReplyRules.DELETE, done(header().putLong(9)), 42).template.id);
        assertThrows(RuntimeException.class,
            () -> AutoReplyRules.parse(AutoReplyRules.DELETE, done(header().putLong(9).put((byte) 1)), 42));
    }
}
