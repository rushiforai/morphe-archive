package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import app.template.extension.hevalcontrols.QuietHours;
import app.template.extension.hevalcontrols.SettingsOn;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** "Delay alerts": when a held alert is shown, in which order, and that none is lost when something fails. */
public class AlertQueueTest {
    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private long now = 1_000_000L;
    private String disk;
    private boolean diskFails;
    private boolean alarmFails;
    private Long alarm;
    private final List<String> shown = new ArrayList<>();
    private final List<Throwable> failures = new ArrayList<>();
    private AlertQueue queue = start();

    private final AlertQueue.Player player = new AlertQueue.Player() {
        @Override
        public void show(Map<String, String> message) {
            shown.add(message.get("notification"));
        }
    };

    @After
    public void settingsOff() {
        SettingsOn.reset();
    }

    /** A new process with the same disk. */
    private AlertQueue start() {
        return new AlertQueue(new AlertQueue.Clock() {
            @Override
            public long now() {
                return now;
            }
        }, new AlertQueue.Store() {
            @Override
            public String read() {
                return disk;
            }

            @Override
            public void write(String text) {
                if (diskFails) throw new IllegalStateException("disk full");
                disk = text;
            }
        }, new AlertQueue.Timer() {
            @Override
            public void wakeIn(long delay) {
                if (alarmFails) throw new IllegalStateException("no alarm");
                alarm = delay;
            }

            @Override
            public void cancel() {
                alarm = null;
            }
        }, new AlertQueue.Failures() {
            @Override
            public void report(Throwable failure) {
                failures.add(failure);
            }
        });
    }

    private static Map<String, String> message(String text) {
        Map<String, String> message = new HashMap<>();
        message.put("notification", text);
        return message;
    }

    private boolean hold(String text, long delay) {
        return queue.hold(message(text), delay, player);
    }

    private static List<String> list(String... texts) {
        return Arrays.asList(texts);
    }

    @Test
    public void anAlertIsShownWhenItsTimeHasCome() {
        assertTrue(hold("goal", 60_000));
        assertEquals(Long.valueOf(60_000), alarm);
        now += 40_000;
        queue.showDue(player); // an alarm that came early
        assertEquals(list(), shown);
        assertEquals(Long.valueOf(20_000), alarm);
        now += 20_000;
        queue.showDue(player);
        assertEquals(list("goal"), shown);
        assertNull(alarm);
        assertNull(disk);
        queue.showDue(player);
        assertEquals(list("goal"), shown);
        assertEquals(list(), failures);
    }

    @Test
    public void updatesOfOneAlertKeepTheirOrder() {
        // The app replaces an alert by a later one with the same id, so the last one shown has to be the newest.
        hold("1 - 0", 30_000);
        now += 10_000;
        hold("2 - 0", 30_000);
        now += 5_000;
        hold("1 - 0 (VAR)", 30_000);
        now += 60_000;
        queue.showDue(player);
        assertEquals(list("1 - 0", "2 - 0", "1 - 0 (VAR)"), shown);
    }

    @Test
    public void aShorterChoiceNeverShowsTheNewerAlertFirst() {
        hold("old", 300_000);
        now += 1_000;
        hold("new", 30_000);
        assertEquals(Long.valueOf(30_000), alarm);
        now += 30_000;
        queue.showDue(player);
        assertEquals(list("old", "new"), shown);
    }

    @Test
    public void aDueAlertIsShownBeforeTheNextOneIsHeld() {
        hold("first", 30_000);
        now += 45_000; // the phone slept through the alarm
        assertTrue(hold("second", 30_000));
        assertEquals(list("first"), shown);
        assertEquals(1, queue.size());
    }

    @Test
    public void heldAlertsSurviveTheProcess() {
        hold("one", 60_000);
        hold("\u00fcber \"two\"\n", 60_000);
        alarm = null;
        queue = start(); // killed, or the phone restarted without its alarms
        now += 10_000;
        queue.resume();
        assertEquals(Long.valueOf(50_000), alarm);
        now += 3_600_000;
        queue.resume();
        assertEquals(Long.valueOf(0), alarm);
        queue.showDue(player);
        assertEquals(list("one", "\u00fcber \"two\"\n"), shown);
        assertNull(disk);
    }

    @Test
    public void nothingHeldAsksForNothing() {
        queue.resume();
        queue.showDue(player);
        queue.showAll(player);
        assertNull(alarm);
        assertEquals(list(), shown);
    }

    @Test
    public void aFullDiskShowsEverythingAtOnceInOrder() {
        hold("held", 60_000);
        diskFails = true;
        assertFalse(hold("new", 60_000)); // the caller shows it
        assertEquals(list("held"), shown);
        assertEquals(0, queue.size());
        assertFalse(failures.isEmpty());
    }

    @Test
    public void withoutAnAlarmNothingIsHeldAndNothingComesTwice() {
        alarmFails = true;
        assertFalse(hold("new", 60_000));
        assertEquals(list(), shown);
        assertNull(disk);
        queue = start();
        queue.showAll(player);
        assertEquals(list(), shown);
    }

    @Test
    public void anAlarmThatFailsLaterShowsTheRest() {
        hold("one", 30_000);
        now += 20_000;
        hold("two", 30_000);
        now += 10_000;
        alarmFails = true;
        queue.showDue(player);
        assertEquals(list("one", "two"), shown);
        assertNull(disk);
    }

    @Test
    public void aFullQueueShowsEverythingAtOnce() {
        for (int i = 0; i < AlertQueue.CAPACITY; i++) assertTrue(hold("" + i, 60_000));
        assertFalse(hold("one too many", 60_000));
        assertEquals(AlertQueue.CAPACITY, shown.size());
        assertEquals("0", shown.get(0));
        assertEquals("" + (AlertQueue.CAPACITY - 1), shown.get(AlertQueue.CAPACITY - 1));
    }

    @Test
    public void anAlertThatFailsIsTriedTwiceAndDoesNotStopTheOthers() {
        hold("bad", 30_000);
        hold("good", 30_000);
        now += 30_000;
        final int[] tries = {0};
        queue.showDue(new AlertQueue.Player() {
            @Override
            public void show(Map<String, String> message) {
                if (message.containsValue("bad")) {
                    tries[0]++;
                    throw new IllegalStateException("bad");
                }
                player(message);
            }

            private void player(Map<String, String> message) {
                shown.add(message.get("notification"));
            }
        });
        assertEquals(2, tries[0]);
        assertEquals(list("good"), shown);
        assertNull(disk);
    }

    @Test
    public void anAlertThatEndsTheProcessIsNotShownForever() {
        hold("bad", 30_000);
        hold("good", 30_000);
        now += 30_000;
        for (int crash = 0; crash < AlertQueue.TRIES; crash++) {
            final String[] left = {null};
            queue.showDue(new AlertQueue.Player() {
                @Override
                public void show(Map<String, String> message) {
                    if (left[0] == null) left[0] = disk; // what a killed process leaves behind
                }
            });
            disk = left[0];
            queue = start();
        }
        queue.showDue(player);
        assertEquals(list("good"), shown);
    }

    @Test
    public void aClockSetBackDoesNotHoldAnAlertForHours() {
        hold("goal", 60_000);
        now -= 7_200_000;
        queue.showDue(player);
        assertEquals(list("goal"), shown);
    }

    @Test
    public void turnedOffShowsWhatIsHeld() {
        hold("one", 300_000);
        hold("two", 300_000);
        queue.showAll(player);
        assertEquals(list("one", "two"), shown);
        assertNull(disk);
        assertNull(alarm);
    }

    @Test
    public void theAlarmIsSetSoThatItsLatestTimeIsTheChosenOne() {
        for (long remaining = 1; remaining <= AlertQueue.MAX_DELAY; remaining += 97) {
            long set = AlertQueue.alarmDelay(remaining);
            long latest = set + (set < 10_000 ? 0 : set * 3 / 4);
            assertTrue(remaining + ": " + set, set > 0 && set <= remaining);
            assertTrue(remaining + ": " + latest, latest <= remaining);
        }
        assertEquals(0, AlertQueue.alarmDelay(0));
        assertEquals(0, AlertQueue.alarmDelay(-5));
    }

    @Test
    public void theFileIsReplacedAndRemoved() throws Exception {
        File file = new File(folder.getRoot(), "alerts.json");
        AlertQueue.FileStore store = new AlertQueue.FileStore(file);
        assertNull(store.read());
        store.write("a longer first text");
        store.write("\u00e6");
        assertEquals("\u00e6", store.read());
        assertEquals(1, folder.getRoot().list().length);
        store.write(null);
        store.write(null);
        assertNull(store.read());
    }

    // What happens to an alert is decided when it is shown ---------------------------------------

    private static final String GOAL =
        "{\"icon\":\"football_current_score\",\"title\":\"A - B\",\"open\":{\"target\":\"details\",\"id\":12436870}}";

    @Test
    public void aMatchMarkedWhileItsAlertWaitsStaysHidden() {
        final Set<String> marked = new HashSet<>();
        final SpoilerFree.Marks marks = new SpoilerFree.Marks() {
            @Override
            public boolean isMatchMarked(String eventId) {
                return marked.contains(eventId);
            }
        };
        assertFalse(SpoilerFree.blocksPush(GOAL, marks, false));
        hold(GOAL, 60_000);
        marked.add("12436870");
        now += 60_000;
        queue.showDue(new AlertQueue.Player() {
            @Override
            public void show(Map<String, String> message) {
                // onMessageReceived starts with this check again.
                if (!SpoilerFree.blocksPush(message.get("notification"), marks, false)) shown.add("leak");
            }
        });
        assertEquals(list(), shown);
        assertEquals(0, queue.size());
    }

    @Test
    public void quietHoursThatStartWhileAnAlertWaitsKeepItSilent() {
        final List<Boolean> silent = new ArrayList<>();
        AlertQueue.Player app = new AlertQueue.Player() {
            @Override
            public void show(Map<String, String> message) {
                silent.add(Alerts.quiet()); // asked while the notification is built
            }
        };
        SettingsOn.start(null, null);
        assertFalse(Alerts.quiet());
        hold(GOAL, 30_000);
        int minute = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) * 60 + Calendar.getInstance().get(Calendar.MINUTE);
        SettingsOn.start(Alerts.QUIET, Collections.singleton(QuietHours.key((minute + 1380) % 1440, (minute + 60) % 1440)));
        now += 30_000;
        queue.showDue(app);
        assertEquals(Collections.singletonList(true), silent);
    }

    @Test
    public void onlyAlertsThatOpenAMatchWait() {
        assertTrue(SpoilerFree.opensMatch(GOAL));
        for (String target : new String[] {"details", "highlights", "lineups", "event-player"}) {
            assertTrue(target, SpoilerFree.opensMatch("{\"open\":{\"target\":\"" + target + "\",\"id\":1}}"));
        }
        for (String target : new String[] {"news-post", "url", "team", "player", "tournament", "subscriptions", ""}) {
            assertFalse(target, SpoilerFree.opensMatch("{\"open\":{\"target\":\"" + target + "\",\"id\":1}}"));
        }
        for (String odd : new String[] {null, "", "not json", "{}", "{\"open\":7}"}) assertFalse(SpoilerFree.opensMatch(odd));
    }

    @Test
    public void theChoiceIsReadEveryTimeAndOffByDefault() {
        SettingsOn.start(null, null);
        assertEquals(0, DelayedAlerts.delay());
        String[] ids = {DelayedAlerts.SECONDS_30, DelayedAlerts.MINUTE_1, DelayedAlerts.MINUTES_2, DelayedAlerts.MINUTES_3, DelayedAlerts.MINUTES_5};
        long[] seconds = {30, 60, 120, 180, 300};
        for (int i = 0; i < ids.length; i++) {
            SettingsOn.start(null, null, ids[i]);
            assertEquals(ids[i], seconds[i] * 1000, DelayedAlerts.delay());
        }
    }
}
