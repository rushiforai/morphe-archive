/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6270
 * https://github.com/MorpheApp/morphe-patches/pull/6763
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import com.google.protobuf.MessageLite;

import java.io.IOException;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.innertube.utils.AuthUtils;
import app.morphe.extension.shared.runtime.GhostProtocol;
import app.morphe.extension.shared.utils.ByteTrieSearch;
import app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer;
import app.morphe.extension.youtube.patches.CommandRouterPatch.CommandRouter;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;

/** Restores only Save on responses whose authorization Ghost removed. Never replay a watch endpoint. */
public final class GhostSave {
    private static final int SIGN_IN = 49706687;
    private static final int WATCH = 48687757;
    private static final int SHOW_SHEET = 443434441;
    private static final int COMMAND = 169495254;
    private static final int SERIAL = 170382688;
    private static final int USE_ACCOUNT_SWITCHER = 15;
    private static final int TOGGLE = 479644279;
    private static final int SAVE = 484598023;
    private static final String PANEL = "PAadd_to_playlist";
    private static final String REEL_KEY = "reel_content_visibility_trigger_condition:";
    private static final ByteTrieSearch TEMPLATES = new ByteTrieSearch(ByteTrieSearch.convertStringsToBytes(
            "video_action_bar.e", "quick_actions.e", "reel_action_bar.e", "reel_player_overlay.e"));
    private static final ByteTrieSearch PLAYLIST = new ByteTrieSearch(ByteTrieSearch.convertStringsToBytes(PANEL));

    private static volatile GhostSave current;
    private final Object epoch;
    private final Set<String> videos = new LinkedHashSet<>();
    private volatile boolean search;
    private volatile boolean playback;
    private boolean playAll;
    private boolean nextReel;

    GhostSave(Object epoch) {
        this.epoch = epoch;
    }

    static synchronized void reset() {
        current = null;
    }

    private static synchronized GhostSave forRequest() {
        Object epoch = AuthUtils.getAccountEpoch();
        if (current == null || current.epoch != epoch) current = new GhostSave(epoch);
        return current;
    }

    static void search() {
        forRequest().search = true;
    }

    static void watch(String id, boolean reel) {
        forRequest().remember(id, reel);
    }

    synchronized void remember(String id, boolean reel) {
        if (id != null) {
            videos.add(id);
            if (videos.size() > 64) videos.remove(videos.iterator().next());
        } else if (reel) {
            nextReel = true;
        } else {
            playAll = true;
        }
        playback = true;
    }

    private synchronized boolean claim(String id, boolean reel) {
        if (videos.contains(id)) return true;
        if (reel ? !nextReel : !playAll) return false;
        if (reel) nextReel = false;
        else playAll = false;
        remember(id, reel);
        return true;
    }

    boolean signedIn(AuthUtils.AccountSnapshot account) {
        return epoch == account.getEpoch() && account.isSignedIn() && !account.isIncognito();
    }

    private boolean active(boolean menu) {
        if (!signedIn(AuthUtils.getAccountSnapshot()) || !GhostPlayPatch.isEnabled()) return false;
        if (menu && search && GhostPlayPatch.isSessionGhostActive()) return true;
        return playback && Settings.GHOST_PLAY_ANONYMIZE_REQUESTS.get() && GhostPlayPatch.isCurrentVideoGhost();
    }

    /** The original router and interaction context belong to the activity that opened this menu. */
    public static boolean onCommand(Object sender, Object command, Map<String, Object> context) {
        GhostSave state = current;
        if (state == null || !(sender instanceof CommandRouter router) || !(command instanceof MessageLite message)
                || !state.active(true)) return false;
        try {
            byte[] picker = unwrap(message.toByteArray());
            if (picker == null || current != state || !state.signedIn(AuthUtils.getAccountSnapshot())) return false;
            router.patch_executeCommand(picker, context);
            return true;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    // These fields accompany both browse and sign-in on 21.49. They belong to InnertubeCommand,
    // not its holder or SignInEndpoint. Only allow their observed length-delimited wire form.
    private static ProtoNode endpoint(List<ProtoNode> fields, int number) {
        boolean command = number == SIGN_IN || number == WATCH || number == SHOW_SHEET;
        int seen = 0;
        for (ProtoNode field : fields) {
            int tag = field.getFieldNumber();
            if (tag == number || tag <= 3) continue;
            if (!command || !field.isLengthDelimited()) return null;
            int metadata = switch (tag) {
                case 4 -> 1;
                case 94476261 -> 2;
                case 144224893 -> 4;
                default -> 0;
            };
            if (metadata == 0 || (seen & metadata) != 0) return null;
            seen |= metadata;
        }
        return unique(fields, number);
    }

    // SignInEndpoint is not an executable command union. Since 21.35 the account picker preference
    // is a boolean alongside nextEndpoint (guide_response.proto), not a competing action.
    private static ProtoNode afterSignIn(ProtoNode signIn) {
        List<ProtoNode> fields = signIn.parseChildren();
        boolean switcher = false;
        for (ProtoNode field : fields) {
            if (field.getFieldNumber() == USE_ACCOUNT_SWITCHER) {
                Long value = field.getVarint();
                if (switcher || value == null || (value != 0 && value != 1)) return null;
                switcher = true;
            } else if (field.getFieldNumber() > 3) {
                return null;
            }
        }
        return unique(fields, 2);
    }

    static byte[] unwrap(byte[] bytes) {
        if (bytes == null || !PLAYLIST.matches(bytes)) return null;
        List<ProtoNode> fields = ProtoNode.parseShallow(bytes);
        if (fields == null) return null;
        ProtoNode signIn = endpoint(fields, SIGN_IN);
        if (signIn == null) return null;
        ProtoNode next = afterSignIn(signIn);
        if (next == null) return null;
        ProtoNode sheet = endpoint(next.parseChildren(), SHOW_SHEET);
        if (sheet == null) return null;
        List<ProtoNode> template = children(sheet.parseChildren(), 1, 2);
        if (!PANEL.equals(text(template, 2))) return null;
        // Keep the opaque sheet params and click tracking byte-for-byte.
        return next.getPayload();
    }

    public static byte[] restoreButtons(byte[] bytes) {
        GhostSave state = current;
        if (state == null || !state.playback || bytes == null || !TEMPLATES.matches(bytes)
                || !state.active(false)) return bytes;
        byte[] restored = state.restore(bytes);
        if (restored == bytes || state != current || !state.signedIn(AuthUtils.getAccountSnapshot())) return bytes;
        return restored;
    }

    /** Read only known element paths. Other fields, including unrelated buttons, stay opaque. */
    byte[] restore(byte[] bytes) {
        List<ProtoNode> element = ProtoNode.parseShallow(bytes);
        if (element == null) return bytes;
        List<ProtoNode> component = children(element, 1, 168777401);
        String uri = text(children(component, 3, 172035250), 1);
        List<ProtoNode> model = children(component, 5);
        if (uri.contains("video_action_bar.e")) {
            List<ProtoNode> classic = children(model, 389155117);
            actions(children(classic, 17), 1, 10);
            actions(children(classic, 18, 37057), 1, 10);
            actions(children(model, 413471385, 1, 2185), 1, 10);
        } else if (uri.contains("quick_actions.e")) {
            actions(children(model, 386137609), 10, 15);
        } else if (uri.contains("reel_player_overlay.e")) {
            List<ProtoNode> overlay = children(model, 413471385, 1, 2041);
            String key = text(overlay, 5);
            if (key.startsWith(REEL_KEY)) reels(children(overlay, 3, 1092), key.substring(REEL_KEY.length()));
        } else if (uri.contains("reel_action_bar.e")) {
            List<ProtoNode> bar = children(model, 413471385, 1, 1092);
            reels(bar, reelId(bar));
        }
        if (!ProtoNode.isModified(element)) return bytes;
        try {
            return ProtoNode.write(element);
        } catch (IOException ignored) {
            return bytes;
        }
    }

    private void actions(List<ProtoNode> bar, int item, int content) {
        for (ProtoNode field : bar) {
            if (field.getFieldNumber() != item) continue;
            List<ProtoNode> button = children(field.parseChildren(), content);
            restoreSave(button, null);
            for (ProtoNode entry : children(button, 37098)) {
                // Minimal layout duplicates the buttons in both menuItems and shownItems.
                if (entry.getFieldNumber() == 2 || entry.getFieldNumber() == 3) {
                    restoreSave(entry.parseChildren(), null);
                }
            }
        }
    }

    private static String reelId(List<ProtoNode> bar) {
        for (ProtoNode field : bar) {
            if (field.getFieldNumber() != 1) continue;
            String key = text(children(field.parseChildren(), 484585818), 3);
            if (key.isEmpty()) continue;
            try {
                byte[] decoded = Base64.getUrlDecoder().decode(key.replace("%3D", "="));
                List<ProtoNode> entity = ProtoNode.parseShallow(decoded);
                if (entity != null) return text(entity, 2);
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        return null;
    }

    private void reels(List<ProtoNode> bar, String id) {
        if (!GhostProtocol.validVideoId(id)) return;
        for (ProtoNode field : bar) {
            if (field.getFieldNumber() != 1) continue;
            List<ProtoNode> button = field.parseChildren();
            restoreSave(button, id);
            restoreSave(children(button, 1987, 1), id);
        }
    }

    // Some action bars run a logging command before sign-in. Edit only the sign-in slot,
    // retaining other serial steps in order. Ambiguous or malformed holders stay untouched.
    private static ProtoNode buttonCommand(List<ProtoNode> holder) {
        ProtoNode serial = endpoint(holder, SERIAL);
        if (serial == null) return endpoint(holder, COMMAND);
        ProtoNode candidate = null;
        for (ProtoNode step : serial.parseChildren()) {
            if (step.getFieldNumber() != 1) continue;
            List<ProtoNode> entry = step.parseChildren();
            if (entry.isEmpty() || ProtoNode.field(entry, SERIAL) != null) return null;
            // A serial step can be an Elements instruction rather than an Innertube command.
            // Leave it opaque, in its original position, and never inspect it for a Save target.
            if (ProtoNode.field(entry, COMMAND) == null) continue;
            ProtoNode command = endpoint(entry, COMMAND);
            if (command == null || command.parseChildren().isEmpty()) return null;
            if (ProtoNode.field(command.parseChildren(), SIGN_IN) == null) continue;
            if (candidate != null) return null;
            candidate = command;
        }
        return candidate;
    }

    private void restoreSave(List<ProtoNode> button, String reelId) {
        List<ProtoNode> toggle = children(button, SAVE, 1, TOGGLE);
        // Only Shorts use a bare toggle for Save. Like and Dislike have their own model wrappers.
        if (toggle.isEmpty() && reelId != null) toggle = children(button, TOGGLE);
        if (toggle.isEmpty()) return;
        for (int state = 1; state <= 2; state++) {
            List<ProtoNode> holder = children(toggle, state, 461054335, 4);
            ProtoNode command = buttonCommand(holder);
            if (command == null) continue;
            ProtoNode signIn = endpoint(command.parseChildren(), SIGN_IN);
            if (signIn == null) continue;
            String id = reelId;
            if (signIn.hasPayload()) {
                ProtoNode next = afterSignIn(signIn);
                if (next == null) continue;
                ProtoNode watch = endpoint(next.parseChildren(), WATCH);
                if (watch == null) continue;
                id = text(watch.parseChildren(), 1);
                if (reelId != null && !reelId.equals(id)) continue;
            }
            if (!GhostProtocol.validVideoId(id) || !claim(id, reelId != null)) continue;
            command.setPayload(PlaylistQueueRenderer.NavigationEndpoint.newBuilder()
                    .setAddToPlaylistEndpoint(PlaylistQueueRenderer.AddToPlaylistEndpoint.newBuilder().setVideoId(id))
                    .build().toByteArray());
        }
    }

    private static List<ProtoNode> children(List<ProtoNode> fields, int... path) {
        for (int number : path) {
            ProtoNode field = unique(fields, number);
            if (field == null) return List.of();
            fields = field.parseChildren();
        }
        return fields;
    }

    private static String text(List<ProtoNode> fields, int number) {
        ProtoNode field = unique(fields, number);
        return field == null ? "" : field.decodeUtf8();
    }

    private static ProtoNode unique(List<ProtoNode> fields, int number) {
        ProtoNode result = null;
        for (ProtoNode field : fields) {
            if (field.getFieldNumber() != number) continue;
            if (result != null || !field.isLengthDelimited()) return null;
            result = field;
        }
        return result;
    }
}
