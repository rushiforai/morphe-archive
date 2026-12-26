/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import app.zaxor.extension.zalo.chat.ZaloScheduledMessages;
import app.zaxor.extension.zalo.chat.ZaloScheduledMessages.Entry;
import app.zaxor.extension.zalo.media.ZaloMediaAutoPurge;
import java.io.File;
import app.zaxor.extension.zalo.chat.MessageBookmarks;
import app.zaxor.extension.zalo.chat.ChatExporter.Record;
import java.util.Arrays;
import java.util.Map;
import java.util.TimeZone;
import java.nio.file.Files;
import java.util.Calendar;
import java.util.Collections;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class RuntimeReviewTest {
    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    @Test public void cacheReviewNeverAuthorizesAnotherOrUnknownAccount() {
        assertTrue(CacheReview.sameOwner("qa-one", "qa-one"));
        assertFalse(CacheReview.sameOwner("qa-one", "qa-two"));
        assertFalse(CacheReview.sameOwner("qa-one", null));
        assertFalse(CacheReview.sameOwner(null, null));
        assertFalse(CacheReview.sameOwner("default", "default"));
        assertFalse(CacheReview.isApplied());
    }

    @Test public void registrationAndObservationNeverImplySuccess() {
        assertEquals(PatchDiagnostics.State.ABSENT, PatchDiagnostics.state(false, true, false, true));
        assertEquals(PatchDiagnostics.State.UNAVAILABLE, PatchDiagnostics.state(true, false, false, true));
        assertEquals(PatchDiagnostics.State.DISABLED, PatchDiagnostics.state(true, true, true, true));
        assertEquals(PatchDiagnostics.State.APPLIED, PatchDiagnostics.state(true, true, false, false));
        assertEquals(PatchDiagnostics.State.OBSERVED, PatchDiagnostics.state(true, true, false, true));
    }

    @Test public void onlyExactCommandIsClaimed() {
        assertTrue(ScheduledDrafts.command("/hen"));
        assertTrue(ScheduledDrafts.command("/hen hello"));
        assertFalse(ScheduledDrafts.command("/henry"));
        assertFalse(ScheduledDrafts.command("hello /hen"));
        assertFalse(ScheduledDrafts.command(null));
    }

    @Test public void missedBirthdaysAdvanceToFutureWithoutReplay() {
        Calendar when = Calendar.getInstance();
        when.clear();
        when.set(2020, Calendar.JUNE, 8, 10, 0);
        Entry birthday = new Entry("x", "", "", "x\t\u0001", when.getTimeInMillis(), "YEARLY", "PENDING");
        when.set(Calendar.YEAR, 2026);
        long next = ZaloScheduledMessages.nextTrigger(birthday, when.getTimeInMillis());
        when.add(Calendar.YEAR, 1);
        assertEquals(when.getTimeInMillis(), next);
        assertTrue(ZaloScheduledMessages.serializeQueue(Collections.singletonList(birthday)).contains("x\\u0009\\u0001"));
        assertEquals(0L, ZaloScheduledMessages.nextTrigger(new Entry("x", "", "", "x", 100, "ONCE", "PENDING"), 101));
    }

    @Test public void reviewedCacheExcludesChangedNewAndProtectedFiles() throws Exception {
        File root = tmp.newFolder("cache");
        long now = System.currentTimeMillis();
        long old = now - 40L * 86400000L;
        File stale = new File(root, "a");
        File changed = new File(root, "b");
        File vault = new File(root, "secret.KXV");
        for (File file : new File[]{stale, changed, vault}) {
            Files.write(file.toPath(), new byte[8]);
            assertTrue(file.setLastModified(old));
        }
        ZaloMediaAutoPurge.Preview plan = ZaloMediaAutoPurge.preview(root, 30, now);
        assertEquals(16, plan.report().bytesReclaimed);
        Files.write(changed.toPath(), new byte[9]);
        File later = new File(root, "later");
        assertTrue(later.createNewFile());
        assertTrue(later.setLastModified(old));
        assertEquals(1, plan.deleteApproved().filesDeleted);
        assertFalse(stale.exists());
        assertTrue(changed.exists() && vault.exists() && later.exists());
        assertEquals(0, plan.deleteApproved().filesDeleted);
    }

    @Test public void calendarUsesLocalMidnightAndOrdersRecords() {
        Calendar clock = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        clock.clear();
        clock.set(2026, Calendar.DECEMBER, 23, 0, 0);
        long midnight = clock.getTimeInMillis();
        Map<Integer, ChatCalendar.Day> days = ChatCalendar.index(Arrays.asList(
            new Record("", true, midnight + 1, "", "/file"), new Record("", false, midnight - 1, ""),
            new Record("", false, midnight, ""), new Record("", false, 0, "")), clock);
        assertEquals(2, days.size());
        assertEquals(Integer.valueOf(20261223), days.keySet().iterator().next());
        assertEquals(1, days.get(20261223).sent);
        assertEquals(1, days.get(20261223).attachments);
        assertEquals(midnight, days.get(20261223).rows.get(0).timestamp);
        assertEquals(1, days.get(20261222).rows.size());
    }

    @Test public void templateExpandsOnlyTheOriginalPlaceholders() {
        assertEquals("Hi {date} 23/12 08:30", DraftShelf.expand("Hi {name} {date} {time}", "{date}", "23/12", "08:30"));
        assertFalse(LabRequirements.supports("lab901d_shelf", Collections.singleton("rich-text-formatting")));
        assertTrue(LabRequirements.supports("lab901d_shelf", new java.util.HashSet<>(Arrays.asList("rich-text-formatting", "local-message-reminders"))));
        assertFalse(LabRequirements.supports("lab901d_calendar", Collections.emptySet()));
        assertTrue(LabRequirements.supports("lab901d_calendar", Collections.singleton("offline-chat-exporter")));
    }

    @Test public void copyWarnsAboutInvisibleDirectionButAllowsNormalMultilingualText() {
        assertTrue(LocalPolicy.misleadingDirection("abc\u202etxt"));
        assertTrue(LocalPolicy.misleadingDirection("a\u200bb"));
        assertFalse(LocalPolicy.misleadingDirection("Xin chào שלום 👩‍💻"));
        assertTrue(LocalPolicy.sensitive("otp 123456"));
        assertFalse(LocalPolicy.ownsClip(null, null));
        assertFalse(LocalPolicy.ownsClip("", ""));
        assertFalse(LocalPolicy.ownsClip("old", "replacement"));
        assertTrue(LocalPolicy.ownsClip("mine", "mine"));
    }

    @Test public void thermalConservationIsConditional() {
        assertFalse(Studio.reduceLoad(false, 0));
        assertFalse(Studio.reduceLoad(false, 1));
        assertTrue(Studio.reduceLoad(false, 2));
        assertTrue(Studio.reduceLoad(true, 0));
        assertFalse(LabRequirements.supports("lab901d_adaptive", Collections.emptySet()));
    }

    @Test public void glassCodesRoundTripAndRejectInvalidValuesAtomically() {
        app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig draft = new app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig();
        String code = "ZG1-3-12-40-33-88-10";
        assertTrue(app.zaxor.extension.zalo.navigation.GlassPresetCode.readInto(code, draft));
        assertEquals(code, app.zaxor.extension.zalo.navigation.GlassPresetCode.encode(draft));
        for (String bad : new String[]{null, "", "ZG1-9-0-0-0-0-0", "ZG1-0-0-0-0-0-16", "ZG1-2-0-0-0-0-0-extra", "ZG1-1-2-3-4-5-"}) {
            assertFalse(app.zaxor.extension.zalo.navigation.GlassPresetCode.readInto(bad, draft));
            assertEquals(code, app.zaxor.extension.zalo.navigation.GlassPresetCode.encode(draft));
        }
    }

    @Test public void bookmarkNotesKeepOldDataReadableAndSearchable() {
        MessageBookmarks.Entry old = new MessageBookmarks.Entry("m1", "c", "", "hello", 1L, 2L);
        MessageBookmarks.Entry marked = new MessageBookmarks.Entry("m2", "c", "", "hello", 3L, 4L, "Meeting", 3);
        java.util.List<MessageBookmarks.Entry> list = MessageBookmarks.parseEntries(MessageBookmarks.serializeEntries(Arrays.asList(old, marked)));
        assertEquals(2, list.size());
        assertEquals(0, list.get(0).color);
        assertEquals("", list.get(0).note);
        assertEquals(3, list.get(1).color);
        assertEquals("m2", MessageBookmarks.filterEntries(list, "c", "MEETING").get(0).key);
        assertEquals(0, MessageBookmarks.filterEntries(list, "other", "meeting").size());
        assertEquals(0, new MessageBookmarks.Entry("m3", "c", "", "text", 1, 2, "", 99).color);
    }

    @Test public void groupsPreserveLegacyFavoritesAndSeparateAccounts() {
        assertEquals(ConversationTools.store("a"), ConversationTools.groupStore("a", 0));
        assertEquals(ConversationTools.store("a"), ConversationTools.groupStore("a", 99));
        assertNotEquals(ConversationTools.groupStore("a", 1), ConversationTools.groupStore("a", 2));
        assertNotEquals(ConversationTools.groupStore("a", 1), ConversationTools.groupStore("b", 1));
    }

    @Test public void replyPromptRequiresAnIdentifiableLatestIncomingRecord() {
        Record incoming = new Record("A", false, 8L, "hello");
        assertTrue(ChatCalendar.needsReply(Arrays.asList(incoming, new Record("me", true, 7L, "hi"))));
        assertFalse(ChatCalendar.needsReply(Arrays.asList(incoming, new Record("me", true, 8L, "ok"))));
        assertFalse(ChatCalendar.needsReply(Arrays.asList(incoming, new Record("me", true, 9L, "ok"))));
        assertFalse(ChatCalendar.needsReply(Collections.singletonList(new Record("", false, 10L, ""))));
        assertFalse(ChatCalendar.needsReply(Collections.emptyList()));
    }
    @Test public void sessionResultsRequireAnOutcomeAndCanBeCleared() {
        SessionResults.clear();
        assertEquals(SessionResults.Result.UNTESTED, SessionResults.latest(SessionResults.Operation.PDF));
        assertEquals(SessionResults.Result.UNTESTED, SessionResults.files(0, 0));
        assertEquals(SessionResults.Result.FAILED, SessionResults.files(0, 3));
        assertEquals(SessionResults.Result.PARTIAL, SessionResults.files(2, 3));
        assertEquals(SessionResults.Result.SAVED, SessionResults.files(3, 3));
        SessionResults.record(SessionResults.Operation.PDF, SessionResults.Result.SAVED);
        assertEquals(SessionResults.Result.SAVED, SessionResults.latest(SessionResults.Operation.PDF));
        assertEquals(SessionResults.Result.UNTESTED, SessionResults.latest(SessionResults.Operation.COVER));
        SessionResults.clear();
        assertEquals(SessionResults.Result.UNTESTED, SessionResults.latest(SessionResults.Operation.PDF));
    }
}
