/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Modified by lavinhoque33, 2026-12-01.
 * Modified by lavinhoque33, 2026-11-26.
 * Written by lavinhoque33, 2026-11-17.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.WireFormat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/** Assembles the native first page and the track rows and Elements updates from its continuations. */
final class PlaylistSyncPage {
    private static final int BROWSE_CONTENTS = 9;
    private static final int BROWSE_CONTINUATION = 10;
    static final int SINGLE_COLUMN_BROWSE = 58_173_949;
    static final int SECTION_LIST = 49_399_797;
    private static final int ITEM_SECTION = 50_195_462;
    static final int PLAYLIST_SHELF = 175_617_300;
    static final int SHELF_ROW = 161_429_595;
    private static final int SHELF_ROWS = 3;
    private static final int SHELF_CONTINUATIONS = 10;
    private static final int NEXT_CONTINUATION = 52_047_593;
    private static final int[] ELEMENTS_HEADER = {
        13, 361_650_780, 2, 153_515_154, 172_660_663, 1, 168_777_401, 5, 413_471_385, 1258
    };
    private static final int[] ALBUM_HEADER = {
        13, 361_650_780, 2, 153_515_154, 172_660_663, 1, 168_777_401, 5
    };
    /** Where the primary Play button of the newer album header names the album's playlist. */
    private static final int[] MODERN_PLAY_OWNER = {
        413_471_385, 1258, 4, 1, 4, 169_495_254, 52_666_186, 1
    };
    /** The older album header lists its buttons as repeated entries; the Play owner is below one of them. */
    private static final int[] LEGACY_BUTTONS = {373_186_255, 14};
    private static final int LEGACY_BUTTON = 7;
    private static final int[] LEGACY_PLAY_OWNER = {1, 6, 169_495_254, 52_666_186, 1};
    private static final int RESPONSE_CONTEXT = 1;
    private static final int TRACKING_SERVICE = 6;
    private static final int TRACKING_PARAM = 2;
    private static final int MAX_SCAN_DEPTH = 24;
    private static final String BROWSE_ID_PARAM = "browse_id";
    private static final int MUSIC_DETAIL_HEADER = 173_602_558;
    private static final int WATCH = 48_687_757;
    private static final int[] ALBUM_TRACK = {
        153_515_154, 172_660_663, 1, 168_777_401, 5, 410_090_561
    };
    private static final int COMMAND = 169_495_254;

    private static final int SEARCH = 48_687_709;
    private static final int UPDATES = 777;
    private static final int MAX_PAGES = 64;
    private static final int MAX_BYTES = 32 * 1024 * 1024;
    /** The most characters of one log entry; Android cuts an entry at about 4000 bytes. */
    private static final int LOG_CHUNK = 3500;
    private static final Set<String> DUMPED = ConcurrentHashMap.newKeySet();
    private static final Pattern VIDEO_ID = Pattern.compile("[A-Za-z0-9_-]{11}");

    interface Browse {
        byte[] read(String continuation) throws Exception;
    }

    record Snapshot(List<String> tracks, Message page) {
        byte[] browseBytes() throws IOException {
            return bytesOf(page);
        }
    }

    private PlaylistSyncPage() {}

    private static byte[] bytesOf(Message page) throws IOException {
        byte[] bytes = new byte[page.size];
        CodedOutputStream output = CodedOutputStream.newInstance(bytes);
        page.writeTo(output);
        output.checkNoSpaceLeft();
        return bytes;
    }

    static Snapshot fetch(String playlistId, Browse browse) throws Exception {
        return fetch(playlistId, browse, null);
    }

    /**
     * The playlist as the native pages list it. {@code known} is what the caller already holds for the playlist: a
     * Replay Mix whose continuation is refused ends there when the rows read so far are exactly those tracks.
     */
    static Snapshot fetch(String playlistId, Browse browse, @Nullable List<String> known) throws Exception {
        Parsed first = first(browse.read(null));
        return assemble(playlistId, first, known, browse);
    }

    @Nullable
    static SourceHeader headerOf(byte[] response) throws IOException {
        Field root = Field.root(response);
        Field elements = root.descendant(ELEMENTS_HEADER);
        Field classic = elements == null ? root.descendant(13, MUSIC_DETAIL_HEADER) : null;
        String title = elements != null ? textOf(elements.child(1))
                : classic == null ? "" : textOf(classic.descendant(1, 1, 1));
        if (title.isEmpty()) return null;

        String description = elements != null ? textOf(elements.descendant(18, 1))
                : textOf(classic.descendant(13, 1, 1));
        String cover = PlaylistArtworkWire.headerCover(response);
        return new SourceHeader(title, description, cover == null ? "" : cover);
    }

    /**
     * The playlist the Play button of the primary album header owns, or null: the header of a related-album shelf is
     * not read. The older header repeats its button entry, so every entry is read; the answer is the one owner they
     * name, and a header that names two different ones (or a malformed id) has none.
     */
    @Nullable
    static String albumPlaylistOf(byte[] response) throws IOException {
        Field header = Field.root(response).descendant(ALBUM_HEADER);
        if (header == null) return null;

        Set<String> owners = new HashSet<>();
        if (!addPlayOwner(owners, header.descendant(MODERN_PLAY_OWNER))) return null;

        Field buttons = header.descendant(LEGACY_BUTTONS);
        if (buttons != null) {
            for (Field button : buttons.fields()) {
                if (button.number == LEGACY_BUTTON && !addPlayOwner(owners, button.descendant(LEGACY_PLAY_OWNER))) {
                    return null;
                }
            }
        }
        return owners.size() == 1 ? owners.iterator().next() : null;
    }

    /** False when the field names something that is not a playlist of an album. */
    private static boolean addPlayOwner(Set<String> owners, @Nullable Field field) throws IOException {
        if (field == null) return true;

        String id = field.text();
        if (!DownloadsPageLogic.isAlbum(id) || !OfflineBrowsePagesLogic.isFileSafe(id)) return false;

        owners.add(id);
        return true;
    }

    /**
     * The browse id the server put in the response context of the page, or null when it has none. Every occurrence of
     * the context is read: a response that repeats the context holds all of their ids.
     *
     * @throws IOException when the contexts name two different ones: such a page proves nothing about itself.
     */
    @Nullable
    static String browseIdOf(byte[] response) throws IOException {
        String found = null;
        for (Field context : Field.root(response).fields()) {
            if (context.number == RESPONSE_CONTEXT) found = browseIdOfContext(context, found);
        }
        return found;
    }

    /** The browse id so far, or the one of this context; the two must agree when both exist. */
    @Nullable
    private static String browseIdOfContext(Field context, @Nullable String found) throws IOException {
        for (Field service : context.fields()) {
            if (service.number != TRACKING_SERVICE) continue;

            for (Field param : service.fields()) {
                Field key = param.number == TRACKING_PARAM ? param.child(1) : null;
                if (key == null || !BROWSE_ID_PARAM.equals(key.text())) continue;

                Field value = param.child(2);
                String id = value == null ? "" : value.text();
                if (id.isEmpty()) continue;
                if (found != null && !found.equals(id)) throw new IOException("Conflicting browse ids");

                found = id;
            }
        }
        return found;
    }

    /**
     * Whether the native response is the first page of the album page {@code pageId}, whose primary Play button
     * owns {@code playlistId}: the one relationship that makes an album page and an album playlist the same album.
     * A continuation, a response that names another browse id or two different ones, and a page of any other album
     * are not.
     */
    static boolean isAlbumPage(String pageId, String playlistId, byte[] response) {
        try {
            if (!OfflineBrowsePagesLogic.isAlbumPage(pageId) || OfflineBrowsePagesLogic.isContinuation(response)
                    || Field.root(response).child(BROWSE_CONTENTS) == null) return false;

            String served = browseIdOf(response);
            return (served == null || served.equals(pageId)) && playlistId.equals(albumPlaylistOf(response));
        } catch (IOException badPage) {
            return false;
        }
    }

    static boolean changedFirstPage(String sourceId, List<String> saved, byte[] response) throws IOException {
        Parsed page = first(response);
        if (!validFirstPage(sourceId, page)) return false;
        List<String> prefix = new ArrayList<>();
        appendRows(sourceId, page.shelf, prefix, new ArrayList<>());
        return prefix.size() > saved.size() || !saved.subList(0, prefix.size()).equals(prefix)
                || (token(page.shelf) == null && prefix.size() != saved.size());
    }

    private static String textOf(@Nullable Field field) throws IOException {
        return field == null ? "" : field.text();
    }

    private static Snapshot assemble(String playlistId, Parsed first, @Nullable List<String> known, Browse browse)
            throws Exception {
        if (!playlistId.equals(required(first.shelf, 1).text())) throw invalid();

        List<String> tracks = new ArrayList<>();
        List<Part> rows = new ArrayList<>();
        Message updates = new Message();
        Set<String> tokens = new HashSet<>();
        Parsed page = first;
        int bytes = 0;
        // The continuation answer being read, for the debug dump when it is refused; null on the first page.
        byte[] answer = null;
        try {
            while (true) {
                bytes += page.root.length();
                if (bytes > MAX_BYTES) throw invalid();
                appendRows(playlistId, page.shelf, tracks, rows);
                for (Field field : page.root.fields()) if (field.number == UPDATES) updates.add(field.payload());

                String token = token(page.shelf);
                if (token == null) break;
                if (tokens.size() >= MAX_PAGES || !tokens.add(token)) throw invalid();

                answer = null;
                answer = browse.read(token);
                try {
                    page = continued(playlistId, answer);
                } catch (IOException refused) {
                    if (!endsAtKnownTracks(playlistId, tracks, known)) throw refused;

                    dumpRefused(playlistId, answer);
                    Logger.printDebug(() -> "PlaylistSyncPage: kept the " + tracks.size() + " known tracks of "
                            + playlistId + " and ended its list at the refused continuation");
                    break;
                }
                if (page == null) break;
            }
        } catch (IOException refused) {
            if (answer != null) dumpRefused(playlistId, answer);
            throw refused;
        }
        return new Snapshot(List.copyOf(tracks), render(first, rows, updates));
    }

    /**
     * Whether a refused continuation may end the list. Only a generated Replay Mix qualifies, because its pages can
     * name a continuation that never answers as a playlist shelf, and only when the rows read so far are exactly the
     * tracks the caller already holds, so a list is never cut short without being proven complete.
     */
    private static boolean endsAtKnownTracks(String playlistId, List<String> tracks, @Nullable List<String> known) {
        return known != null && !tracks.isEmpty() && PlaylistPage.isReplayMix(playlistId) && tracks.equals(known);
    }

    /**
     * Debug only: the first continuation answer refused for each playlist, as a tree of field numbers in the log, so
     * that the shape of an answer the reader does not know can be seen without a packet capture.
     */
    private static void dumpRefused(String playlistId, byte[] answer) {
        if (!Utils.isContextSet() || !BaseSettings.DEBUG.get() || !DUMPED.add(playlistId)) return;

        List<String> chunks = PlaylistWireTree.chunks(PlaylistWireTree.lines(answer), LOG_CHUNK);
        Logger.printDebug(() -> "PlaylistSyncPage: refused continuation of " + playlistId + ", " + answer.length
                + " bytes, " + chunks.size() + " log lines follow (path, wire type, length, short text)");
        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            int number = i + 1;
            Logger.printDebug(() -> "PlaylistSyncPage: refused " + playlistId + " " + number + "/" + chunks.size()
                    + "\n" + chunk);
        }
    }

    private static Message render(Parsed first, List<Part> rows, @Nullable Message updates) throws IOException {
        Message shelf = rewrite(first.shelf, SHELF_ROWS, SHELF_CONTINUATIONS, rows);
        Message wrapper = replace(first.wrapper, PLAYLIST_SHELF, shelf);
        if (first.itemSection != null) {
            Message item = replaceExact(first.itemSection, first.wrapper, wrapper, false);
            wrapper = replace(first.sectionChild, ITEM_SECTION, item);
        }
        Message section = replaceExact(first.section, first.sectionChild, wrapper, true);
        Message contents = replaceSection(first, section);
        if (updates == null) return replace(first.root, BROWSE_CONTENTS, contents);

        Message root = rewrite(first.root, BROWSE_CONTENTS, UPDATES, List.of(contents.field(BROWSE_CONTENTS)));
        if (updates.size != 0) root.add(updates.field(UPDATES));
        return root;
    }

    /** A page may answer local detail only if its entire native queue agrees with the committed membership. */
    static boolean matchesComplete(String playlistId, byte[] response, List<String> saved) {
        try {
            Parsed page = first(response);
            if (page.section.child(2) != null || token(page.shelf) != null || !validFirstPage(playlistId, page)) {
                return false;
            }

            List<String> tracks = new ArrayList<>(saved.size());
            appendRows(playlistId, page.shelf, tracks, null);
            return tracks.equals(saved);
        } catch (IOException ignored) {
            return false;
        }
    }

    private static boolean validFirstPage(String playlistId, Parsed page) throws IOException {
        return page.root.child(BROWSE_CONTINUATION) == null && playlistId.equals(required(page.shelf, 1).text());
    }

    /** Only a native page with no track continuation may be persisted as a complete first-page capture. */
    @Nullable
    static byte[] completeLegacy(String playlistId, byte[] response, List<String> saved) {
        return repairLegacy(playlistId, response, saved, null);
    }

    /** Keep the native header, rows, menus and updates of a matching prefix; supply only the missing saved rows. */
    @Nullable
    static byte[] repairLegacy(String playlistId, byte[] response, List<String> saved,
                               @Nullable IntFunction<byte[]> missingRow) {
        try {
            Parsed page = first(response);
            if (!validFirstPage(playlistId, page)) return null;
            boolean ongoing = token(page.shelf) != null;
            if (ongoing && missingRow == null) return null;

            List<String> tracks = new ArrayList<>(saved.size());
            List<Part> rows = new ArrayList<>(saved.size());
            appendRows(playlistId, page.shelf, tracks, rows);
            int prefix = tracks.size();
            if (prefix > saved.size() || !saved.subList(0, prefix).equals(tracks)) return null;
            if (prefix < saved.size() && (!ongoing || missingRow == null)) return null;

            for (int position = prefix; position < saved.size(); position++) {
                byte[] encoded = missingRow.apply(position);
                Message wrapper = new Message();
                wrapper.add(new Bytes(encoded, 0, encoded.length));
                rows.add(wrapper.field(SHELF_ROWS));
            }
            return bytesOf(render(page, rows, null));
        } catch (IOException ignored) {
            return null;
        }
    }

    /**
     * Offline, Elements disables an entire album cell before its Watch command reaches the dispatcher.
     * Use the same native track renderer as downloaded playlists for the saved songs. Keep the original
     * header, menu commands and neighbouring sections, including tracks with no playable copy.
     */
    static byte[] enableSavedAlbumTracks(byte[] response, String album, Predicate<String> ready) throws IOException {
        Field root = Field.root(response);
        Field contents = required(root, BROWSE_CONTENTS);
        Field column = contents.child(SINGLE_COLUMN_BROWSE);
        Field wrapper = column == null ? null : required(column, 1);
        Field tab = wrapper == null ? null : required(wrapper, 58_174_010);
        Field body = tab == null ? contents : required(tab, 4);
        Field section = required(body, SECTION_LIST);
        Message edited = new Message();
        Message shelf = null;
        int count = 0;
        int start = section.body;
        for (Field child : section.fields()) {
            Message row = child.number == 1 ? savedAlbumRow(child, album, ready) : null;
            if (row == null) {
                if (shelf != null) {
                    edited.add(albumShelf(shelf, count));
                    shelf = null;
                }
                continue;
            }
            if (shelf == null) {
                if (child.start > start) edited.add(new Bytes(response, start, child.start));
                shelf = new Message();
                byte[] owner = new ProtoWriter().string(1, album).toByteArray();
                shelf.add(new Bytes(owner, 0, owner.length));
                count = 0;
            }
            shelf.add(row.field(SHELF_ROWS));
            count++;
            start = child.end;
        }
        if (start == section.body) return response;
        if (shelf != null) edited.add(albumShelf(shelf, count));
        if (start < section.end) edited.add(new Bytes(response, start, section.end));
        Message updated = replaceSection(contents, column, wrapper, tab, body, edited);
        return bytesOf(replace(root, BROWSE_CONTENTS, updated));
    }

    private static Part albumShelf(Message shelf, int count) {
        byte[] size = new ProtoWriter().int32(4, count).toByteArray();
        shelf.add(new Bytes(size, 0, size.length));
        Message child = new Message();
        child.add(shelf.field(PLAYLIST_SHELF));
        return child.field(1);
    }

    @Nullable
    private static Message savedAlbumRow(Field child, String album, Predicate<String> ready) throws IOException {
        Field item = child.child(ITEM_SECTION);
        if (item == null) return null;
        Field content = null;
        for (Field field : item.fields()) {
            if (field.number != 1) continue;
            if (content != null) return null; // Never replace a section containing other items.
            content = field;
        }
        Field model = content == null ? null : content.descendant(ALBUM_TRACK);
        Field track = model == null ? null : model.child(1);
        if (track == null) return null;
        Field tap = track.descendant(4, COMMAND);
        Field watch = tap == null ? null : tap.child(WATCH);
        Field owner = watch == null ? null : watch.child(2);
        if (owner == null || !album.equals(owner.text())) return null;
        Field title = track.child(2);
        Field video = watch.child(1);
        if (title == null || video == null) return null;
        String id = video.text();
        if (!VIDEO_ID.matcher(id).matches()) return null;
        if (!ready.test(id)) {
            // The Watch can name a video while the copy belongs to the audio track in its queue action.
            Field song = model.descendant(13, 1, 3, 1, 3, COMMAND, 163_162_354, 1, 1);
            if (song == null) return null;
            String audio = song.text();
            if (!VIDEO_ID.matcher(audio).matches() || !ready.test(audio)) return null;
            Field index = watch.child(3);
            tap = Field.root(OnlineWatchCommand.build(audio, album, index == null ? 0 : index.int32()));
        }
        Field number = track.child(7);
        String prefix = number == null ? "" : number.text() + "  ";
        ProtoWriter labels = new ProtoWriter().message(3, OfflineBrowsePagesLogic.text(prefix + title.text()));
        Field subtitle = track.child(3);
        String byline = subtitle == null ? "" : subtitle.text();
        // The classic row has no Elements icon strip. Keep the localized content warning in its byline.
        for (Field badge : track.fields()) {
            if (badge.number != 19) continue;
            Field icon = badge.child(1);
            if (icon == null || !icon.text().contains("_explicit_")) continue;
            Field warning = badge.descendant(2, 2);
            if (warning != null) byline = warning.text() + (byline.isEmpty() ? "" : " • " + byline);
            break;
        }
        if (!byline.isEmpty()) labels.message(4, OfflineBrowsePagesLogic.text(byline));
        Field menu = track.descendant(5, COMMAND, 98_150_882, 1);
        // Without the playlist's overflow style Music only offers the menu on long press.
        if (menu != null) labels.int32(13, 2);
        byte[] text = labels.toByteArray();
        Message row = new Message();
        row.add(new Bytes(text, 0, text.length));
        row.add(wrapPayload(5, tap));
        if (menu != null) row.add(wrapPayload(9, menu));
        Message result = new Message();
        result.add(row.field(SHELF_ROW));
        return result;
    }

    private static Part wrapPayload(int number, Field field) throws IOException {
        Message message = new Message();
        message.add(field.payload());
        return message.field(number);
    }

    /** Suppress only the Watch tap and show the native disabled state; positions and header remain intact. */
    static byte[] maskUnavailable(byte[] response, Predicate<String> ready) throws IOException {
        Parsed page = first(response);
        List<Part> rows = new ArrayList<>();
        boolean changed = false;
        for (Field wrapper : page.shelf.fields()) {
            if (wrapper.number != SHELF_ROWS) continue;
            Field row = required(wrapper, SHELF_ROW);
            Field id = row.descendant(5, WATCH, 1);
            if (id != null && !ready.test(id.text())) {
                byte[] disabled = new ProtoWriter().int32(2, OfflineBrowsePagesLogic.GREY_OUT).toByteArray();
                rows.add(replace(wrapper, SHELF_ROW,
                        rewrite(row, 2, 5, List.of(new Bytes(disabled, 0, disabled.length)))).field(SHELF_ROWS));
                changed = true;
            } else {
                rows.add(wrapper);
            }
        }
        return changed ? bytesOf(render(page, rows, null)) : response;
    }

    private record Parsed(Field root, Field contents, Field column, Field tabWrapper, Field tab, Field tabContents,
                          Field section, Field sectionChild, Field itemSection, Field wrapper, Field shelf) {}

    private static Parsed first(byte[] bytes) throws IOException {
        Field root = Field.root(bytes);
        Field contents = required(root, BROWSE_CONTENTS);
        Field column = contents.child(SINGLE_COLUMN_BROWSE);
        Field tabWrapper = column == null ? null : required(column, 1);
        Field tab = tabWrapper == null ? null : required(tabWrapper, 58_174_010);
        Field tabContents = tab == null ? contents : required(tab, 4);
        Field section = required(tabContents, SECTION_LIST);
        for (Field child : section.fields()) {
            if (child.number != 1) continue;
            Field shelf = child.child(PLAYLIST_SHELF);
            if (shelf != null) {
                return new Parsed(root, contents, column, tabWrapper, tab, tabContents, section, child, null,
                        child, shelf);
            }
            Field item = child.child(ITEM_SECTION);
            if (item == null) continue;
            for (Field wrapper : item.fields()) {
                if (wrapper.number != 1) continue;
                shelf = wrapper.child(PLAYLIST_SHELF);
                if (shelf != null) {
                    return new Parsed(root, contents, column, tabWrapper, tab, tabContents, section, child, item,
                            wrapper, shelf);
                }
            }
        }
        throw invalid();
    }

    /** The page a continuation answered, or null when a Replay Mix's continuation has nothing left to give. */
    @Nullable
    private static Parsed continued(String playlistId, byte[] bytes) throws IOException {
        Field root = Field.root(bytes);
        if (PlaylistPage.isReplayMix(playlistId) && !holdsRowOrToken(root, 0)) return null;

        Field shelf = required(required(root, BROWSE_CONTINUATION), PLAYLIST_SHELF);
        return new Parsed(root, null, null, null, null, null, null, null, null, null, shelf);
    }

    /**
     * Whether a row or a next-page token is anywhere in the message, however deep. A Replay Mix can name a
     * continuation that answers with nothing; only an answer that holds neither ends the list, so one that carries
     * rows somewhere unexpected is still refused. The answer itself must parse; deeper fields that do not parse as
     * messages are plain text or numbers and hold nothing.
     */
    private static boolean holdsRowOrToken(Field message, int depth) throws IOException {
        if (depth > MAX_SCAN_DEPTH) return true;

        List<Field> fields;
        try {
            fields = message.fields();
        } catch (IOException notAMessage) {
            if (depth == 0) throw notAMessage;
            return false;
        }
        for (Field field : fields) {
            if (field.body < 0) continue;
            if (field.number == SHELF_ROW || field.number == NEXT_CONTINUATION) return true;
            if (holdsRowOrToken(field, depth + 1)) return true;
        }
        return false;
    }

    private static String token(Field shelf) throws IOException {
        String token = null;
        for (Field field : shelf.fields()) {
            if (field.number != SHELF_CONTINUATIONS) continue;
            String next = required(required(field, NEXT_CONTINUATION), 1).text();
            if (next.isEmpty() || token != null) throw invalid();
            token = next;
        }
        return token;
    }

    private static void appendRows(String playlistId, Field shelf, List<String> tracks, List<Part> rows)
            throws IOException {
        int before = tracks.size();
        Field id = shelf.child(1);
        if (id != null && !playlistId.equals(id.text())) throw invalid();
        for (Field wrapper : shelf.fields()) {
            if (wrapper.number != SHELF_ROWS) continue;
            Field row = required(wrapper, SHELF_ROW);
            Field tap = row.child(5);
            Field watch = tap == null ? null : tap.child(WATCH);
            Field item = row.child(12);
            if (item == null && tap != null && tap.child(SEARCH) != null) {
                if (rows != null) rows.add(wrapper);
                continue;
            }

            Field video = watch == null ? null : watch.child(1);
            if (video == null) {
                Field policy = row.child(2);
                boolean unavailable = (item != null && item.child(1) != null)
                        || (policy != null && policy.int32() == OfflineBrowsePagesLogic.GREY_OUT);
                if (!unavailable || row.child(3) == null) throw invalid();
                tracks.add(PlaylistPage.UNAVAILABLE);
                if (rows != null) rows.add(wrapper);
                continue;
            }

            String videoId = video.text();
            if (!VIDEO_ID.matcher(videoId).matches() || !playlistId.equals(required(watch, 2).text())) throw invalid();
            if (rows != null) {
                // Stock endpoints sometimes omit an index. The saved page must distinguish duplicate occurrences.
                byte[] index = new ProtoWriter().int32(3, tracks.size()).toByteArray();
                Message indexed = rewrite(watch, 3, -1, List.of(new Bytes(index, 0, index.length)));
                Message command = replace(tap, WATCH, indexed);
                rows.add(replace(wrapper, SHELF_ROW, replace(row, 5, command)).field(SHELF_ROWS));
            } else if (required(watch, 3).int32() != tracks.size()) {
                throw invalid();
            }
            tracks.add(videoId);
        }
        if (before == tracks.size() && id == null) throw invalid();
    }

    private static Message replaceSection(Parsed page, Message section) throws IOException {
        return replaceSection(page.contents, page.column, page.tabWrapper, page.tab, page.tabContents, section);
    }

    private static Message replaceSection(Field contents, Field column, Field wrapper, Field tab, Field body,
                                          Message section) throws IOException {
        if (column == null) return replace(contents, SECTION_LIST, section);
        Message tabContents = replace(body, SECTION_LIST, section);
        Message newTab = replace(tab, 4, tabContents);
        Message newWrapper = replace(wrapper, 58_174_010, newTab);
        return replace(contents, SINGLE_COLUMN_BROWSE, replaceExact(column, wrapper, newWrapper, false));
    }

    private static Message replaceExact(Field parent, Field old, Message replacement, boolean stripContinuation)
            throws IOException {
        Message result = new Message();
        for (Field field : parent.fields()) {
            if (field.start == old.start) result.add(replacement.field(field.number));
            else if (!stripContinuation || field.number != 2) result.add(field);
        }
        return result;
    }

    private static Message replace(Field parent, int number, Message replacement) throws IOException {
        return rewrite(parent, number, -1, List.of(replacement.field(number)));
    }

    private static Message rewrite(Field parent, int replace, int omit, List<Part> values) throws IOException {
        Message result = new Message();
        boolean written = false;
        for (Field field : parent.fields()) {
            if (field.number == replace) {
                if (!written) values.forEach(result::add);
                written = true;
            } else if (field.number != omit) result.add(field);
        }
        if (!written) values.forEach(result::add);
        return result;
    }

    private static Field required(Field parent, int number) throws IOException {
        Field value = parent.child(number);
        if (value == null) throw invalid();
        return value;
    }

    private static IOException invalid() {
        return new IOException("Incomplete or unrecognized native playlist response");
    }

    private interface Part {
        int length();
        void writeTo(CodedOutputStream output) throws IOException;
    }

    private record Bytes(byte[] bytes, int start, int end) implements Part {
        @Override public int length() { return end - start; }
        @Override public void writeTo(CodedOutputStream output) throws IOException {
            output.write(bytes, start, length());
        }
    }

    private static final class Message implements Part {
        private final List<Part> parts = new ArrayList<>();
        private int size;

        void add(Part part) {
            parts.add(part);
            size += part.length();
        }

        Part field(int number) { return new Nested(number, this); }
        @Override public int length() { return size; }
        @Override public void writeTo(CodedOutputStream output) throws IOException {
            for (Part part : parts) part.writeTo(output);
        }
    }

    private record Nested(int number, Message message) implements Part {
        @Override public int length() {
            return CodedOutputStream.computeTagSize(number) + CodedOutputStream.computeUInt32SizeNoTag(message.size)
                    + message.size;
        }
        @Override public void writeTo(CodedOutputStream output) throws IOException {
            output.writeTag(number, WireFormat.WIRETYPE_LENGTH_DELIMITED);
            output.writeUInt32NoTag(message.size);
            message.writeTo(output);
        }
    }

    /** A slice of a native message, with the original wire bytes retained verbatim. */
    private record Field(byte[] bytes, int number, int start, int body, int end) implements Part {
        static Field root(byte[] bytes) throws IOException {
            if (bytes.length == 0 || bytes.length > MAX_BYTES) throw invalid();
            return new Field(bytes, 0, 0, 0, bytes.length);
        }

        Bytes payload() throws IOException {
            if (body < 0) throw invalid();
            return new Bytes(bytes, body, end);
        }

        String text() throws IOException {
            Bytes data = payload();
            return new String(bytes, data.start, data.length(), java.nio.charset.StandardCharsets.UTF_8);
        }

        int int32() throws IOException {
            if (body >= 0) throw invalid();
            CodedInputStream input = CodedInputStream.newInstance(bytes, start, end - start);
            if (WireFormat.getTagWireType(input.readTag()) != WireFormat.WIRETYPE_VARINT) throw invalid();
            return input.readInt32();
        }

        List<Field> fields() throws IOException {
            Bytes data = payload();
            CodedInputStream input = CodedInputStream.newInstance(bytes, data.start, data.length());
            List<Field> fields = new ArrayList<>();
            while (!input.isAtEnd()) fields.add(read(input));
            return fields;
        }

        Field child(int wanted) throws IOException {
            Bytes data = payload();
            CodedInputStream input = CodedInputStream.newInstance(bytes, data.start, data.length());
            while (!input.isAtEnd()) {
                Field field = read(input);
                if (field.number == wanted) return field;
            }
            return null;
        }

        @Nullable
        Field descendant(int... path) throws IOException {
            Field field = this;
            for (int number : path) {
                field = field.child(number);
                if (field == null) return null;
            }
            return field;
        }

        private Field read(CodedInputStream input) throws IOException {
            int start = body + input.getTotalBytesRead();
            int tag = input.readTag();
            int payload = -1;
            if (WireFormat.getTagWireType(tag) == WireFormat.WIRETYPE_LENGTH_DELIMITED) {
                int length = input.readRawVarint32();
                payload = body + input.getTotalBytesRead();
                input.skipRawBytes(length);
            } else if (!input.skipField(tag)) throw invalid();
            return new Field(bytes, WireFormat.getTagFieldNumber(tag), start, payload, body + input.getTotalBytesRead());
        }

        @Override public int length() { return end - start; }
        @Override public void writeTo(CodedOutputStream output) throws IOException {
            output.write(bytes, start, length());
        }
    }
}
