package app.spotifybyd.extension.widget;

import android.graphics.RectF;

import java.util.ArrayList;
import java.util.List;

/**
 * The 11 widgets. None has a fixed layout: each looks at the size it was given, keeps what matters most (play, then the
 * song, then the rest), and changes its arrangement when it is made narrow, tall or large. Sizes in dp.
 */
final class Layouts {
    static final String PLAY = "play", NEXT = "next", PREVIOUS = "previous", LIKE = "like", SHUFFLE = "shuffle",
            REPEAT = "repeat", QUEUE = "queue", PICK = "pick", OPEN = "open";

    private static final float GAP = 8;
    /** The narrowest a key gets before another one is left out. */
    private static final float LEAST_KEY = 36;

    static Card draw(String widget, float width, float height, float scale, Look look, Now now, Now.Covers covers) {
        Card c = new Card(width, height, scale, look, now, covers);
        c.zone(OPEN, null, "Open " + now.appName, new RectF(0, 0, width, height));
        float edge = Math.min(width, height) < 110 ? 10 : 12;
        RectF r = new RectF(edge, edge, width - edge, height - edge);
        // One narrow cell: the lists show covers, the others the cover and play, or the player when it is tall.
        if (r.width() < 100 && !widget.equals("QuickPicks") && !widget.equals("UpNext") && !widget.endsWith("Cover")) {
            if (r.height() < 130) {
                bigCover(c, r);
            } else {
                c.tile(r);
                portrait(c, inset(r, 8), true, true);
            }
            return c;
        }
        switch (widget) {
            case "SongStrip":
                c.tile(r);
                player(c, inset(r, 8), false);
                break;
            case "Player":
                c.tile(r);
                player(c, r.height() < 120 ? inset(r, 8) : new RectF(r.left + 12, r.top + 13, r.right - 12, r.bottom - 12), true);
                break;
            case "BigCover":
                bigCover(c, r);
                break;
            case "TallCover":
                tallCover(c, r);
                break;
            case "SongAndKeys":
                songAndKeys(c, r);
                break;
            case "LyricsAndKeys":
                lyricsAndKeys(c, r);
                break;
            case "KaraokeBar":
                karaokeBar(c, r);
                break;
            case "UpNext":
                queue(c, r, 120);
                break;
            case "PlayerAndUpNext":
                playerAndUpNext(c, r);
                break;
            case "QuickPicks":
                quickPicks(c, r);
                break;
            default:
                dashboard(c, r);
        }
        return c;
    }

    // ---- The widgets ----

    /** The cover fills it, with the song on it and the keys below (beside it when the widget is wide). */
    private static void bigCover(Card c, RectF r) {
        if (r.width() > r.height() * 1.6f && r.height() < 110) {
            c.tile(r);
            row(c, inset(r, 8), false, true);
            return;
        }
        if (r.width() > r.height() * 1.75f && r.width() >= 300) {
            float w = Math.min(r.height() * 1.35f, r.width() * .5f);
            c.cover(c.now.cover, box(r.left, r.top, w, r.height()), 16);
            RectF side = new RectF(r.left + w + GAP, r.top, r.right, r.bottom);
            c.tile(side);
            stacked(c, inset(side, 12), true);
            return;
        }
        float keys = r.height() < 150 ? 0 : clamp(r.height() * .26f, 56, 92);
        RectF cover = new RectF(r.left, r.top, r.right, r.bottom - (keys > 0 ? keys + GAP : 0));
        c.cover(c.now.cover, cover, 16);
        boolean small = keys == 0;
        float size = clamp(cover.width() / 17, 15, 26), artist = clamp(size * .7f, 12, 17);
        float text = cover.height() < 110 ? Card.lineHeight(size) : Card.lineHeight(size) + Card.lineHeight(artist);
        RectF on = new RectF(cover.left + 8, cover.bottom - 8 - text - 12, cover.right - 8, cover.bottom - 8);
        if (small && on.width() < 110) {
            // Only play has room on it.
            float k = Math.min(clamp(on.width() * .5f, 44, 56), Math.min(on.width(), cover.height() - 16));
            key(c, playIcon(c), PLAY, playLabel(c), box(on.right - k, on.bottom - k, k, k), true, 32);
            return;
        }
        if (on.height() < 44) on.top = on.bottom - 44;
        c.fill(on, 12, c.look.tile);
        float right = on.right - 12;
        if (small) {
            float k = Math.min(on.height() - 8, 48);
            key(c, playIcon(c), PLAY, playLabel(c), box(on.right - 4 - k, on.centerY() - k / 2, k, k), true, 28);
            right = on.right - k - 12;
        } else if (c.now.canLike && on.width() >= 150) {
            RectF like = box(on.right - 48, on.top, 48, on.height());
            c.icon(c.now.liked ? Icons.LIKED : Icons.LIKE, like.centerX(), like.centerY(), 24, c.look.main);
            c.zone(LIKE, null, c.now.liked ? "Unlike" : "Like", like);
            right = like.left;
        }
        song(c, new RectF(on.left + 12, on.top + 4, right, on.bottom - 4), size, artist, false);
        if (keys > 0) {
            RectF below = new RectF(r.left, r.bottom - keys, r.right, r.bottom);
            c.tile(below);
            keys(c, inset(below, 8), 30, 1.3f);
        }
    }

    /** For a narrow column: the cover, and the song over the keys below it. */
    private static void tallCover(Card c, RectF r) {
        if (r.width() > r.height() * 1.05f) {
            bigCover(c, r);
            return;
        }
        float title = clamp(r.width() / 9, 14, 24), artist = clamp(title * .72f, 12, 16), keys = clamp(r.width() * .27f, 40, 72);
        float text = Card.lineHeight(title) + Card.lineHeight(artist);
        float tile = 7 + text + 7 + keys + 8;
        if (r.height() - tile - GAP < r.width() * .42f) {
            text = Card.lineHeight(title);
            tile = 7 + text + 5 + keys + 8;
        }
        if (r.height() - tile - GAP < r.width() * .34f) {
            text = 0;
            tile = 8 + keys + 8;
        }
        // Never more than a square for the cover: the rest makes the tile below larger.
        float cover = Math.min(r.height() - tile - GAP, r.width() * 1.25f);
        c.cover(c.now.cover, box(r.left, r.top, r.width(), cover), 16);
        RectF below = new RectF(r.left, r.top + cover + GAP, r.right, r.bottom);
        c.tile(below);
        float spare = below.height() - tile;
        RectF in = new RectF(below.left + 8, below.top + 7, below.right - 8, below.bottom - 8);
        if (spare > 40) {
            portrait(c, inset(below, 10), true, false);
            return;
        }
        if (text > 0) song(c, new RectF(in.left, in.top, in.right, in.bottom - keys - 7), title, artist, true);
        keys(c, new RectF(in.left, in.bottom - keys, in.right, in.bottom), 26, 1.2f);
    }

    /** Two tiles: the song with its progress, and the keys. */
    private static void songAndKeys(Card c, RectF r) {
        boolean side = r.height() < 140 || r.width() > r.height() * 2.6f;
        if (side) {
            float keys = r.width() < 200 ? Math.max(52, r.width() * .3f) : (r.width() - GAP) / 2.05f;
            RectF a = new RectF(r.left, r.top, r.right - keys - GAP, r.bottom), b = new RectF(r.right - keys, r.top, r.right, r.bottom);
            c.tile(a);
            c.tile(b);
            songTile(c, inset(a, 9));
            keys(c, inset(b, 7), 30, 1.25f, 6);
        } else {
            float keys = clamp(r.height() * .36f, 60, 110);
            RectF a = new RectF(r.left, r.top, r.right, r.bottom - keys - GAP), b = new RectF(r.left, r.bottom - keys, r.right, r.bottom);
            c.tile(a);
            c.tile(b);
            songTile(c, inset(a, a.height() < 110 ? 9 : 12));
            keys(c, inset(b, 8), 32, 1.25f);
        }
    }

    /** Cover, song and progress without keys. */
    private static void songTile(Card c, RectF r) {
        boolean bar = r.height() >= 48;
        float barHeight = r.height() >= 150 && r.width() >= 200 ? Card.BAR_WITH_TIMES : 6;
        RectF top = new RectF(r.left, r.top, r.right, bar ? r.bottom - barHeight - 7 : r.bottom);
        if (top.width() < top.height() * 1.25f && top.height() > 96) {
            // Narrow and tall: the cover above the song.
            float title = clamp(top.width() / 10, 14, 22), artist = clamp(title * .75f, 12, 16);
            float text = Card.lineHeight(title) + Card.lineHeight(artist);
            c.cover(c.now.cover, new RectF(top.left, top.top, top.right, top.bottom - text - 6), 12);
            song(c, new RectF(top.left, top.bottom - text, top.right, top.bottom), title, artist, true);
        } else {
            float cover = Math.min(top.height(), top.width() * .38f);
            if (top.width() - cover - 8 < 74) cover = -8;
            else c.cover(c.now.cover, box(top.left, top.centerY() - cover / 2, cover, cover), Math.min(12, cover * .2f));
            float title = clamp(Math.min(top.height() * .33f, (top.width() - cover - 8) / 5), 14, 26);
            song(c, new RectF(top.left + cover + 8 + (cover > 0 ? Math.min(6, cover / 20) : 0), top.top, top.right, top.bottom), title, clamp(title * .74f, 12, 17), false);
        }
        if (bar) c.bar(new RectF(r.left, r.bottom - barHeight, r.right, r.bottom), barHeight > 10);
    }

    private static void lyricsAndKeys(Card c, RectF r) {
        if (r.height() < 150) {
            // Too low for two tiles above each other.
            boolean wide = r.width() >= 420;
            float side = wide ? Math.min(330, r.width() * .42f) : clamp(r.width() * .24f, 48, 84);
            RectF a = new RectF(r.left, r.top, r.right - side - GAP, r.bottom), b = new RectF(r.right - side, r.top, r.right, r.bottom);
            c.tile(a);
            lyrics(c, new RectF(a.left + 12, a.top + 6, a.right - 12, a.bottom - 6), 4.6f, 15);
            c.tile(b);
            if (wide) row(c, inset(b, 8), b.height() >= 90, false);
            else keys(c, inset(b, 7), 30, 1.2f);
            return;
        }
        float strip = clamp(r.height() * .25f, 62, 96);
        if (r.width() > r.height() * 2.2f && r.width() >= 560) {
            karaokeBar(c, r);
            return;
        }
        RectF a = new RectF(r.left, r.top, r.right, r.bottom - strip - GAP), b = new RectF(r.left, r.bottom - strip, r.right, r.bottom);
        c.tile(a);
        lyrics(c, new RectF(a.left + 16, a.top + 10, a.right - 16, a.bottom - 10), a.height() < 150 ? 5.2f : 7.4f, 16);
        c.tile(b);
        if (b.width() < 200) keys(c, inset(b, 8), 30, 1.2f);
        else row(c, inset(b, 8), strip >= 90, false);
    }

    /** The song, its progress and the keys; only the keys where the song has no room above them. */
    private static void karaokeKeys(Card c, RectF in) {
        if (in.height() < 66) {
            keys(c, in, 28, 1.25f);
            return;
        }
        float keys = clamp(in.height() * .48f, 38, 84);
        float title = clamp(in.height() * .125f, 15, 24), artist = clamp(title * .74f, 12, 17);
        boolean bar = in.height() >= 110;
        float text = Math.min(in.height() - keys - 6, Card.lineHeight(title) + Card.lineHeight(artist));
        float all = text + (bar ? 12 + 6 + 12 : 6) + keys, top = in.centerY() - all / 2;
        song(c, box(in.left, top, in.width(), text), title, artist, true);
        if (bar) c.bar(box(in.left, top + text + 12, in.width(), 6), false);
        keys(c, box(in.left, top + all - keys, in.width(), keys), 28, 1.25f);
    }

    /** Cover, large lyrics and the player, side by side over the whole width of the screen. */
    private static void karaokeBar(Card c, RectF r) {
        if (r.width() < 540 && r.height() >= 170) {
            lyricsAndKeys(c, r);
            return;
        }
        float left = r.left, right = r.right;
        if (r.width() >= 540) {
            float w = Math.min(r.height(), r.width() * .26f);
            c.cover(c.now.cover, box(r.left, r.top, w, r.height()), 16);
            left += w + GAP;
        }
        float side = r.width() >= 540 ? clamp(r.width() * .25f, 160, 280) : r.width() >= 400 ? 156 : clamp(r.width() * .22f, 52, 76);
        RectF b = new RectF(right - side, r.top, right, r.bottom);
        c.tile(b);
        if (side < 100) {
            keys(c, inset(b, 7), 30, 1.2f);
        } else {
            karaokeKeys(c, inset(b, b.height() < 110 ? 8 : 12));
        }
        RectF a = new RectF(left, r.top, b.left - GAP, r.bottom);
        c.tile(a);
        lyrics(c, new RectF(a.left + 20, a.top + 8, a.right - 20, a.bottom - 8), 6.4f, 16);
    }

    /** The songs that follow. [headFrom]: the height from which there is room for a heading. */
    private static void queue(Card c, RectF r, float headFrom) {
        float top = r.top;
        if (r.height() >= headFrom) {
            head(c, box(r.left, r.top, r.width(), 24), Icons.QUEUE, "Up next");
            top += 24 + GAP;
        }
        rows(c, new RectF(r.left, top, r.right, r.bottom));
    }

    private static void rows(Card c, RectF r) {
        List<Now.Item> items = c.now.next;
        if (items.isEmpty()) {
            note(c, r, c.now.title == null ? "Play something to see what comes next" : "Nothing comes next");
            return;
        }
        int columns = r.width() >= 620 ? 2 : 1;
        int rows = Math.max(1, (int) ((r.height() + GAP) / (48 + GAP)));
        rows = Math.min(rows, (items.size() + columns - 1) / columns);
        float h = (r.height() - (rows - 1) * GAP) / rows, w = (r.width() - (columns - 1) * GAP) / columns;
        // Rows fill the place, unless they would get very high.
        if (h > 108) h = 84;
        for (int i = 0; i < rows * columns && i < items.size(); i++) {
            Now.Item item = items.get(i);
            RectF at = box(r.left + i / rows * (w + GAP), r.top + i % rows * (h + GAP), w, h);
            c.fill(at, Math.min(14, h / 3), c.look.tile);
            if (w < 100) {
                // No room for its name.
                float only = Math.min(h, w) - 12;
                c.cover(c.covers.get(item.art), box(at.centerX() - only / 2, at.centerY() - only / 2, only, only), Math.min(9, only / 4));
                c.zone(QUEUE, item.queueId + " " + item.title, "Play " + item.title, at);
                continue;
            }
            float cover = Math.max(20, Math.min(h - 12, w * .3f));
            c.cover(c.covers.get(item.art), box(at.left + 6, at.centerY() - cover / 2, cover, cover), Math.min(9, cover / 4));
            float right = at.right - 12;
            if (w >= 210) {
                c.icon(Icons.PLAY, right - 11, at.centerY(), clamp(h * .4f, 20, 28), c.look.main);
                right -= 32;
            }
            float title = clamp(Math.min(h * .29f, (right - at.left - cover - 16) / 6), 14, 21);
            lines(c, new RectF(at.left + 6 + cover + 10, at.top + 4, right, at.bottom - 4), item.title, item.subtitle, title, clamp(title * .8f, 12, 16), false);
            c.zone(QUEUE, item.queueId + " " + item.title, "Play " + item.title, at);
        }
    }

    private static void playerAndUpNext(Card c, RectF r) {
        if (r.width() >= 540 && r.width() > r.height() * 1.5f) {
            float w = r.width() * .48f;
            RectF a = box(r.left, r.top, w, r.height());
            c.tile(a);
            player(c, inset(a, r.height() < 120 ? 8 : 14), true);
            queue(c, new RectF(a.right + GAP, r.top, r.right, r.bottom), 150);
            return;
        }
        float top = r.height() < 190 ? clamp(r.height() * .5f, 56, 78) : r.height() < 380 ? 78 : r.height() * .44f;
        RectF a = box(r.left, r.top, r.width(), top);
        c.tile(a);
        player(c, inset(a, top < 120 ? 8 : 14), top >= 120);
        queue(c, new RectF(r.left, a.bottom + GAP, r.right, r.bottom), 88);
    }

    private static void quickPicks(Card c, RectF r) {
        int columns = Math.max(1, Math.round((r.width() + GAP) / 124)), rows = Math.max(1, Math.round((r.height() + GAP) / 118));
        picks(c, r, c.now.picks, columns, rows);
    }

    /** Covers to tap, with their names on them where there is room. */
    private static void picks(Card c, RectF r, List<Now.Item> items, int columns, int rows) {
        if (items.isEmpty()) {
            note(c, r, "Open " + c.now.appName + " once to load your picks");
            return;
        }
        columns = Math.min(columns, items.size());
        rows = Math.min(rows, Math.max(1, items.size() / columns));
        float w = (r.width() - (columns - 1) * GAP) / columns, h = (r.height() - (rows - 1) * GAP) / rows;
        float size = clamp(w / 9, 13, 18), label = Card.lineHeight(size) + 6;
        for (int i = 0; i < columns * rows; i++) {
            Now.Item item = items.get(i);
            RectF at = box(r.left + i % columns * (w + GAP), r.top + i / columns * (h + GAP), w, h);
            c.cover(c.covers.get(item.art), at, Math.min(16, h / 5));
            if (h >= 62 && w >= 72) {
                RectF name = new RectF(at.left + 6, at.bottom - 6 - label, at.right - 6, at.bottom - 6);
                c.fill(name, 10, c.look.tile);
                c.text(item.title, name.left + 7, name.top + 3, name.width() - 14, size, 500, c.look.strong, false);
            }
            c.zone(PICK, pick(item), "Play " + item.title, at);
        }
    }

    /** What a tap on a pick says: Spotify's media ID, or YouTube Music's song and playlist. */
    static String pick(Now.Item item) {
        if (item.mediaId != null) return item.mediaId;
        return (item.video == null ? "" : item.video) + " " + (item.list == null ? "" : item.list);
    }

    /** Playlists first (the ones to choose here), then songs. */
    private static List<Now.Item> lists(Now now) {
        List<Now.Item> out = new ArrayList<>();
        for (Now.Item i : now.picks) if (i.isList()) out.add(i);
        for (Now.Item i : now.picks) if (!i.isList()) out.add(i);
        return out;
    }

    private static void dashboard(Card c, RectF r) {
        if (r.width() < 540 || r.width() < r.height() * 1.15f) {
            // One column: the player, what comes next, and playlists if there is still room.
            float top = clamp(r.height() * .42f, 78, r.width() * 1.1f);
            RectF a = box(r.left, r.top, r.width(), top);
            c.tile(a);
            player(c, inset(a, top < 140 ? 8 : 14), true);
            float lists = r.height() - top >= 210 ? clamp(r.height() * .16f, 72, 130) : 0;
            queue(c, new RectF(r.left, a.bottom + GAP, r.right, r.bottom - (lists > 0 ? lists + GAP : 0)), 130);
            if (lists > 0) playlists(c, new RectF(r.left, r.bottom - lists, r.right, r.bottom));
            return;
        }
        float w = Math.min((r.width() - GAP) * .5f, r.height() * 1.7f);
        RectF a = box(r.left, r.top, w, r.height());
        c.tile(a);
        player(c, inset(a, 14), true);
        float left = a.right + GAP, lists = r.height() >= 200 ? clamp(r.height() * .29f, 72, 150) : 0;
        queue(c, new RectF(left, r.top, r.right, r.bottom - (lists > 0 ? lists + GAP : 0)), 130);
        if (lists > 0) playlists(c, new RectF(left, r.bottom - lists, r.right, r.bottom));
    }

    private static void playlists(Card c, RectF r) {
        picks(c, r, lists(c.now), Math.max(2, Math.round((r.width() + GAP) / (r.height() * 1.05f + GAP))), 1);
    }

    // ---- The player, in the arrangement that suits the place it gets ----

    private static void player(Card c, RectF r, boolean bar) {
        float shape = r.width() / r.height();
        if (shape < 1.05f && r.height() >= 100) portrait(c, r, bar, true);
        else if (r.height() < 92 || shape >= 3.6f && r.height() < 104) row(c, r, bar && r.height() >= 54, true);
        else if (shape >= 2.35f) beside(c, r);
        else classic(c, r);
    }

    /** Everything in one row: cover, song, keys. */
    private static void row(Card c, RectF whole, boolean bar, boolean mayLike) {
        RectF r = new RectF(whole);
        if (bar) {
            r.bottom -= 12;
            c.bar(new RectF(whole.left, whole.bottom - 6, whole.right, whole.bottom), false);
        }
        float h = r.height(), gap = 7, k = clamp(h / 68, .8f, r.width() < 330 ? 1 : 1.25f), play = 48 * Math.max(1, k), side = 40 * Math.max(1, k);
        float cover = Math.min(h, r.width() * (r.width() < 380 ? .3f : .4f)), room = r.width() - cover - gap;
        boolean previous = room - play - 2 * side - 3 * gap >= 88;
        boolean next = previous || room - play - side - 2 * gap >= 72;
        boolean like = mayLike && previous && c.now.canLike && room - play - 3 * side - 4 * gap >= 210;
        float text = room - play - (next ? side + gap : 0) - (previous ? side + gap : 0) - (like ? side + gap : 0) - gap;
        if (text > 230) {
            // Room to spare: larger keys.
            float grow = Math.min(1.7f, 1 + (text - 230) / 240);
            float before = play + side * (like ? 3 : 2);
            play *= grow;
            side *= grow;
            text -= play + side * (like ? 3 : 2) - before;
        }
        if (text < 40) {
            // Only the cover and play.
            play = room;
            text = 0;
        }
        c.cover(c.now.cover, box(r.left, r.centerY() - cover / 2, cover, cover), Math.min(12, cover / 5));
        float x = r.left + cover + gap;
        if (text > 0) {
            float title = clamp(Math.min(h * .29f, text / 5), 14, 24);
            song(c, box(x + 2, r.top, text - 2, h), title, clamp(title * .74f, 12, 17), false);
            x += text + gap;
        }
        float icon = 28 * k;
        if (previous) {
            key(c, Icons.PREVIOUS, PREVIOUS, "Previous", box(x, r.top, side, h), false, icon);
            x += side + gap;
        }
        key(c, playIcon(c), PLAY, playLabel(c), box(x, r.top, play, h), true, icon + 4);
        x += play + gap;
        if (next) {
            key(c, Icons.NEXT, NEXT, "Next", box(x, r.top, side, h), false, icon);
            x += side + gap;
        }
        if (like) likeKey(c, box(x, r.top, side, h), icon - 2);
    }

    /** Cover and song, the progress, and the keys below. */
    private static void classic(Card c, RectF r) {
        float gap = r.height() > 200 ? 13 : 10, keys = clamp(r.height() * .37f, 40, 74);
        boolean times = r.height() >= 210;
        float bar = times ? Card.BAR_WITH_TIMES : 8;
        float top = r.height() - keys - bar - 2 * gap;
        if (times) top += 4;
        float cover = Math.min(top, r.width() * .4f);
        c.cover(c.now.cover, box(r.left, r.top + (top - cover) / 2, cover, cover), Math.min(12, cover / 5));
        float left = r.left + cover + 13, w = r.right - left, title = clamp(top * .34f, 15, 27), artist = clamp(title * .66f, 12, 17);
        int extras = extras(c);
        if (top >= 108 && extras > 0 && w >= extras * 42) {
            float all = Card.lineHeight(title) + Card.lineHeight(artist) + 12 + 46, y = r.top + (top - all) / 2;
            song(c, box(left, y, w, all - 58), title, artist, false);
            extras(c, box(left, y + all - 46, w, 46));
        } else if (c.now.canLike && w >= 148 && top >= 44) {
            likeKey(c, box(r.right - 48, r.top + (top - 48) / 2, 48, 48), 24);
            song(c, box(left, r.top, w - 58, top), title, artist, false);
        } else {
            song(c, box(left, r.top, w, top), title, artist, false);
        }
        c.bar(box(r.left, r.top + top + gap, r.width(), bar), times);
        keys(c, new RectF(r.left, r.bottom - keys, r.right, r.bottom), 32, 1.3f);
    }

    /** Wide and high: a large cover with everything else beside it. */
    private static void beside(Card c, RectF r) {
        float w = Math.min(r.height(), r.width() * .42f);
        c.cover(c.now.cover, box(r.left, r.top, w, r.height()), 12);
        stacked(c, new RectF(r.left + w + 14, r.top, r.right, r.bottom), true);
    }

    /** The song, its progress and the keys above each other, without a cover. */
    private static void stacked(Card c, RectF r, boolean bar) {
        float keys = clamp(r.height() * .36f, 40, 84), gap = r.height() < 130 ? 7 : 11;
        boolean times = r.height() >= 170;
        float progress = !bar || r.height() < 90 ? 0 : (times ? Card.BAR_WITH_TIMES : 8) + gap;
        float title = clamp(r.height() * .16f, 15, 30), artist = clamp(title * .66f, 12, 18);
        float text = Card.lineHeight(title) + Card.lineHeight(artist), room = r.height() - keys - progress - gap;
        int extras = extras(c);
        if (extras > 0 && room >= text + 56 && r.width() >= extras * 42) {
            float all = text + 12 + 44, y = r.top + (room - all) / 2;
            song(c, box(r.left, y, r.width(), text), title, artist, false);
            extras(c, box(r.left, y + text + 12, r.width(), 44));
        } else if (c.now.canLike && r.width() >= 170 && room >= 44) {
            likeKey(c, box(r.right - 48, r.top + (room - 48) / 2, 48, 48), 24);
            song(c, box(r.left + 2, r.top, r.width() - 60, room), title, artist, false);
        } else {
            song(c, box(r.left + 2, r.top, r.width() - 2, room), title, artist, false);
        }
        if (progress > 0) c.bar(box(r.left, r.bottom - keys - progress, r.width(), progress - gap), times);
        keys(c, new RectF(r.left, r.bottom - keys, r.right, r.bottom), 32, 1.3f);
    }

    /** Narrow and tall: the cover above, then the song, the progress and the keys. */
    private static void portrait(Card c, RectF r, boolean bar, boolean hasCover) {
        float w = r.width(), h = r.height(), gap = h < 190 ? 6 : 10;
        float keys = clamp(w * .25f, 38, 78), title = clamp(w / 11, 14, 28), artist = clamp(title * .7f, 12, 18);
        float text = Card.lineHeight(title) + Card.lineHeight(artist);
        boolean times = h >= (hasCover ? 330 : 230) && w >= 130;
        float progress = bar ? (times ? Card.BAR_WITH_TIMES : 6) + gap : 0;
        float cover = h - keys - progress - text - 2 * gap;
        if (hasCover && cover < w * .45f && progress > 0) {
            cover += progress;
            progress = 0;
        }
        if (hasCover && cover < w * .4f) {
            cover += Card.lineHeight(artist);
            text = Card.lineHeight(title);
        }
        if (hasCover && cover < 34) {
            hasCover = false;
            cover = 0;
        }
        float spare = Math.max(0, hasCover ? cover - w : cover + gap);
        cover = hasCover ? cover - spare : 0;
        int extras = extras(c);
        float more = 0;
        if (spare >= 58 && extras > 0 && w >= extras * 40) {
            more = 48 + gap;
            spare -= more;
        }
        float y = r.top + spare / 2;
        if (hasCover && cover > 0) {
            c.cover(c.now.cover, box(r.left, y, w, cover), 14);
            y += cover + gap;
        }
        song(c, box(r.left, y, w, text), title, artist, true);
        y += text + gap;
        if (more > 0) {
            extras(c, box(r.left, y, w, 48));
            y += more;
        }
        if (progress > 0) {
            c.bar(box(r.left, y, w, progress - gap), times);
            y += progress;
        }
        keys(c, box(r.left, Math.min(y, r.bottom - keys), w, keys), 30, 1.25f);
    }

    // ---- Parts ----

    private static String playIcon(Card c) {
        return c.now.playing ? Icons.PAUSE : Icons.PLAY;
    }

    private static String playLabel(Card c) {
        return c.now.playing ? "Pause" : "Play";
    }

    private static void key(Card c, String icon, String action, String label, RectF at, boolean main, float size) {
        c.fill(at, Math.min(12, Math.min(at.width(), at.height()) / 3), main ? c.look.main : c.look.key);
        c.icon(icon, at.centerX(), at.centerY(), Math.min(size, Math.min(at.width(), at.height()) * .72f), main ? c.look.onMain : c.look.main);
        c.zone(action, null, label, at);
    }

    private static void likeKey(Card c, RectF at, float size) {
        key(c, c.now.liked ? Icons.LIKED : Icons.LIKE, LIKE, c.now.liked ? "Unlike" : "Like", at, false, size);
    }

    private static void keys(Card c, RectF r, float icon, float big) {
        keys(c, r, icon, big, GAP);
    }

    /** Previous, play and next; the ones that don't fit are left out, play last. */
    private static void keys(Card c, RectF r, float icon, float big, float gap) {
        float h = r.height();
        icon = clamp(h * .5f, 20, icon + 8);
        // A little too narrow for all three: play gets no wider than the others, before "previous" is left out.
        if ((r.width() - 2 * gap) / (2 + big) < LEAST_KEY) big = clamp((r.width() - 2 * gap) / LEAST_KEY - 2, 1, big);
        if (h > r.width() * 1.15f && h >= 2 * 44 + gap && r.width() < 3 * LEAST_KEY + 2 * gap) {
            // A narrow column: above each other.
            boolean three = h >= 3 * 46 + 2 * gap;
            float one = (h - (three ? 2 : 1) * gap) / (three ? 2 + big : 1 + big), y = r.top;
            icon = Math.min(icon, 32);
            if (three) {
                key(c, Icons.PREVIOUS, PREVIOUS, "Previous", box(r.left, y, r.width(), one), false, icon);
                y += one + gap;
            }
            key(c, playIcon(c), PLAY, playLabel(c), box(r.left, y, r.width(), one * big), true, icon + 2);
            key(c, Icons.NEXT, NEXT, "Next", box(r.left, r.bottom - one, r.width(), one), false, icon);
            return;
        }
        boolean next = (r.width() - gap) / (1 + big) >= LEAST_KEY, previous = (r.width() - 2 * gap) / (2 + big) >= LEAST_KEY;
        float one = previous ? (r.width() - 2 * gap) / (2 + big) : next ? (r.width() - gap) / (1 + big) : 0, x = r.left;
        if (previous) {
            key(c, Icons.PREVIOUS, PREVIOUS, "Previous", box(x, r.top, one, h), false, icon);
            x += one + gap;
        }
        float play = next ? one * big : r.width();
        key(c, playIcon(c), PLAY, playLabel(c), box(x, r.top, play, h), true, icon + 2);
        if (next) key(c, Icons.NEXT, NEXT, "Next", new RectF(r.right - one, r.top, r.right, r.bottom), false, icon);
    }

    private static int extras(Card c) {
        return (c.now.canLike ? 1 : 0) + (c.now.canShuffle ? 1 : 0) + (c.now.canRepeat ? 1 : 0);
    }

    /** Like, shuffle and repeat; filled while they are on. */
    private static void extras(Card c, RectF r) {
        int count = extras(c);
        float w = Math.min(64, (r.width() - (count - 1) * GAP) / count), x = r.left;
        if (r.width() > 0 && count * (w + GAP) < r.width() * .75f && r.width() < 260) {
            w = (r.width() - (count - 1) * GAP) / count;
        }
        if (c.now.canLike) {
            key(c, c.now.liked ? Icons.LIKED : Icons.LIKE, LIKE, c.now.liked ? "Unlike" : "Like", box(x, r.top, w, r.height()), c.now.liked, 23);
            x += w + GAP;
        }
        if (c.now.canShuffle) {
            key(c, Icons.SHUFFLE, SHUFFLE, "Shuffle", box(x, r.top, w, r.height()), c.now.shuffled, 23);
            x += w + GAP;
        }
        if (c.now.canRepeat) {
            key(c, c.now.repeat == Now.REPEAT_ONE ? Icons.REPEAT_ONE : Icons.REPEAT, REPEAT, "Repeat", box(x, r.top, w, r.height()), c.now.repeat != Now.REPEAT_OFF, 23);
        }
    }

    private static void song(Card c, RectF r, float title, float artist, boolean centered) {
        boolean nothing = c.now.title == null;
        lines(c, r, nothing ? c.now.appName : c.now.title, nothing ? "Tap play to start" : c.now.artist, title, artist, centered);
    }

    /** A title with a lesser line below it, in the middle of the height; a long title takes two lines if it can. */
    private static void lines(Card c, RectF r, String title, String below, float size, float belowSize, boolean centered) {
        float w = r.width(), one = Card.lineHeight(size), under = below == null || below.isEmpty() ? 0 : Card.lineHeight(belowSize);
        if (r.height() + 1 < one + under) under = 0;
        if (r.height() < one) {
            size = r.height() / 1.25f;
            one = r.height();
        }
        if (size < 9) return;
        // A title that is too long gets smaller letters, or two lines, before it is cut with "…".
        List<String> parts = java.util.Collections.singletonList(title);
        float least = Math.min(size, Math.max(13, size * .72f));
        for (float s = size; c.textWidth(title, size, 500) > w; s -= .5f) {
            size = Math.max(s, least);
            one = Card.lineHeight(size);
            boolean two = r.height() + 1 >= 2 * one + under;
            if (two && (size == least || inTwo(c, title, w, size))) {
                parts = c.wrap(title, w, size, 500, 2);
                break;
            }
            if (size == least) break;
        }
        float y = r.centerY() - (parts.size() * one + under) / 2;
        for (String s : parts) {
            c.text(s, r.left, y, w, size, 500, c.look.strong, centered);
            y += one;
        }
        if (under > 0) {
            float wide = c.textWidth(below, belowSize, 400), fits = Math.max(11, belowSize * .82f);
            if (wide > w && fits < belowSize) belowSize = clamp(belowSize * w / wide * .99f, fits, belowSize);
            c.text(below, r.left, y, w, belowSize, 400, c.look.soft, centered);
        }
    }

    /** Whether a title fits into two lines without a word being cut in the middle. */
    private static boolean inTwo(Card c, String title, float w, float size) {
        String whole = title.trim();
        List<String> parts = c.wrap(whole, w, size, 500, 2);
        if (parts.size() < 2) return true;
        char after = whole.charAt(Math.min(parts.get(0).length(), whole.length() - 1));
        return c.textWidth(parts.get(1), size, 500) <= w && (after == ' ' || !Character.isLetterOrDigit(after) || Character.isIdeographic(after));
    }

    private static void head(Card c, RectF r, String icon, String text) {
        c.icon(icon, r.left + 14, r.centerY(), 20, c.look.main);
        c.text(text, r.left + 32, r.top + 2, r.width() - 36, 16, 500, c.look.strong, false);
    }

    /** A sentence in place of what is missing. */
    private static void note(Card c, RectF r, String text) {
        c.tile(r);
        sentence(c, new RectF(r.left + 12, r.top + 4, r.right - 12, r.bottom - 4), text, 16);
    }

    private static void sentence(Card c, RectF r, String text, float size) {
        int most = Math.max(1, (int) (r.height() / Card.lineHeight(size)));
        List<String> lines = c.wrap(text, r.width(), size, 400, most);
        while (size > 12 && lines.size() == most && c.textWidth(lines.get(most - 1), size, 400) > r.width()) {
            size -= 1;
            most = Math.max(1, (int) (r.height() / Card.lineHeight(size)));
            lines = c.wrap(text, r.width(), size, 400, most);
        }
        // Rather two even lines than one with a single word below it.
        if (lines.size() == 2 && c.textWidth(lines.get(1), size, 400) < r.width() * .4f) {
            List<String> even = c.wrap(text, Math.min(r.width(), c.textWidth(text, size, 400) * .6f), size, 400, 2);
            if (c.textWidth(even.get(even.size() - 1), size, 400) <= r.width()) lines = even;
        }
        float y = r.centerY() - lines.size() * Card.lineHeight(size) / 2;
        for (String s : lines) {
            c.text(s, r.left, y, r.width(), size, 400, c.look.soft, true);
            y += Card.lineHeight(size);
        }
    }

    /**
     * The line being sung, with as many lines before and after it as fit. The text grows with the place: its height
     * divided by [share], but not so large that a normal line needs more than two rows.
     */
    private static void lyrics(Card c, RectF r, float share, float least) {
        c.usesLyrics = true;
        String[] all = c.now.lines;
        if (all == null || all.length == 0) {
            sentence(c, r, c.now.lyricsNote == null ? "No lyrics" : c.now.lyricsNote, clamp(r.height() / 6, 13, 22));
            return;
        }
        float size = clamp(r.height() / share, least, clamp(r.width() / 11, least, 44)), small, gap, used;
        if (r.width() < 200) least = 13;
        int at = Math.max(0, Math.min(all.length - 1, c.now.line));
        boolean marked = c.now.timed && c.now.line >= 0;
        List<String> now;
        // A long line gets smaller letters before it is cut with "…".
        for (; ; size = Math.max(least, size - 1)) {
            small = size * .8f;
            gap = size * .38f;
            float own = marked ? size : small;
            now = c.wrap(shown(all[at]), r.width(), own, marked ? 500 : 400, Math.max(1, Math.min(4, (int) (r.height() / Card.lineHeight(own)))));
            used = now.size() * Card.lineHeight(own);
            if (size <= least || c.textWidth(now.get(now.size() - 1), own, marked ? 500 : 400) <= r.width()) break;
        }
        List<List<String>> before = new ArrayList<>(), after = new ArrayList<>();
        int up = at - 1, down = at + 1;
        // The next line first, then one before, and so on.
        for (boolean below = true; up >= 0 || down < all.length; below = !below) {
            int i = below ? down : up;
            if (i < 0 || i >= all.length) {
                if (below) down = all.length;
                continue;
            }
            List<String> lines = c.wrap(shown(all[i]), r.width(), small, 400, 2);
            float more = gap + lines.size() * Card.lineHeight(small);
            if (used + more > r.height()) break;
            used += more;
            if (below) {
                after.add(lines);
                down++;
            } else {
                before.add(0, lines);
                up--;
            }
        }
        float y = r.centerY() - used / 2;
        for (List<String> l : before) y = lines(c, r, l, y, small, 400, c.look.soft) + gap;
        y = lines(c, r, now, y, marked ? size : small, marked ? 500 : 400, marked ? c.look.main : c.look.soft) + gap;
        for (List<String> l : after) y = lines(c, r, l, y, small, 400, c.look.soft) + gap;
    }

    private static float lines(Card c, RectF r, List<String> lines, float y, float size, int weight, int color) {
        for (String s : lines) {
            c.text(s, r.left, y, r.width(), size, weight, color, false);
            y += Card.lineHeight(size);
        }
        return y;
    }

    private static String shown(String line) {
        return line == null || line.trim().isEmpty() ? "\u266a" : line;
    }

    private static RectF box(float left, float top, float width, float height) {
        return new RectF(left, top, left + width, top + height);
    }

    private static RectF inset(RectF r, float by) {
        return new RectF(r.left + by, r.top + by, r.right - by, r.bottom - by);
    }

    private static float clamp(float v, float least, float most) {
        return Math.max(least, Math.min(most, v));
    }
}
