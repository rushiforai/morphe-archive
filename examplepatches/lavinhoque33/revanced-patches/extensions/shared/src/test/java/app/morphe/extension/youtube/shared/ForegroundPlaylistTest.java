/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.shared;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class ForegroundPlaylistTest {
    private final Object epoch = new Object();
    private final ForegroundPlaylist state = new ForegroundPlaylist(true);

    private record Start(String patch_watchVideoId, String patch_watchPlaylistId)
            implements ForegroundPlaylist.Descriptor {}

    private static final class Session implements ForegroundPlaylist.Stage {
        Start accepted;

        @Override
        public Object patch_watchDescriptor() {
            return accepted;
        }
    }

    private Session stage(String video, String list) {
        var session = new Session();
        state.created(session, epoch);
        session.accepted = new Start(video, list);
        return session;
    }

    @Test
    public void prefetchForTheSameVideoCannotChangeEitherMenuBeforeOrAfterTheVisibleEvent() {
        Session playing = stage("a", "one");
        stage("a", "two");
        stage("a", null);
        assertNull(state.forVideo("a", epoch));
        state.accept(playing);
        var playerMenu = state.forVideo("a", epoch);
        assertEquals("one", playerMenu.id());
        stage("a", "two");
        state.accept(playing);
        var saveMenu = state.forVideo("a", epoch);
        assertSame(playerMenu, saveMenu);
        state.accept(stage("a", "two"));
        assertEquals("two", state.forVideo("a", epoch).id());
        assertNotSame(playerMenu, state.forVideo("a", epoch));
    }

    @Test
    public void visibleBeforeDescriptorAndCachedStandaloneReplayReadTheAcceptedSessionAtMenuTime() {
        var session = new Session();
        state.created(session, epoch);
        state.accept(session);
        assertNull(state.forVideo("a", epoch));
        session.accepted = new Start("a", "course");
        assertEquals("course", state.forVideo("a", epoch).id());
        assertNull(state.forVideo("other", epoch));
        session.accepted = new Start("a", "");
        assertNull(state.forVideo("a", epoch));
        stage("a", "course");
        assertNull(state.forVideo("a", epoch));
        session.accepted = new Start("a", "two");
        assertEquals("two", state.forVideo("a", epoch).id());
    }

    @Test
    public void recreatingControllerDoesNotEraseOrRetargetAnOpenAction() {
        state.accept(stage("a", "one"));
        var old = state.forVideo("a", epoch);
        var replacement = stage("a", "one");
        assertSame(old, state.forVideo("a", epoch));
        state.accept(replacement);
        var current = state.forVideo("a", epoch);
        assertEquals("one", current.id());
        assertNotSame(old, current);
        state.accept(new Object());
        assertNull(state.forVideo("a", epoch));
        state.accept(replacement);
        state.accept(null);
        assertNull(state.forVideo("a", epoch));
    }

    @Test
    public void cachedStageCannotBeReauthorizedUnderAnotherAccountOrAnIncompleteHook() {
        Session old = stage("a", "private");
        Object other = new Object();
        state.accept(old);
        assertNull(state.forVideo("a", other));
        state.accept(null);
        state.accept(old);
        assertNull(state.forVideo("a", other));
        var unsupported = new ForegroundPlaylist(false);
        unsupported.created(old, epoch);
        unsupported.accept(old);
        assertNull(unsupported.forVideo("a", epoch));
        var unknown = new ForegroundPlaylist(true);
        unknown.created(old, null);
        unknown.accept(old);
        assertNull(unknown.forVideo("a", epoch));
    }
}
