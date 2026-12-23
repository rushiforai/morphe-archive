/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.style.LeadingMarginSpan;
import android.text.style.ReplacementSpan;
import android.text.style.ScaleXSpan;
import android.text.style.URLSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.misc.ScreenshotPeople.Edit;
import app.hushtelegram.extension.telegram.misc.ScreenshotPeople.Person;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Hide names and photos (#130), a switch under Screenshot selected messages. The saved picture
 * shows Person 1, Person 2 and Me where names stand, a plain circle for every profile photo and a
 * solid block over phone numbers, usernames and Telegram links to someone.
 *
 * <p>Only the picture changes. Each message row lays its names out ahead of time and draws them
 * from its fields, so for the one drawing into the picture those fields hold a copy with the names
 * swapped, and they get the row's own back before anything else can run. Everything else is covered
 * as it's drawn, by {@link CoveringCanvas}. A row that can't be read well enough to be sure isn't
 * drawn at all, and its place is cut out of the picture.
 */
public final class SelectionRedaction {
    private SelectionRedaction() {}

    /** Telegram's message types whose rows are known through and through: text, photos, videos, voice, files, music, GIFs and stickers. */
    private static final Set<Integer> TYPES = new HashSet<>(Arrays.asList(0, 1, 2, 3, 5, 8, 9, 13, 14, 15, 19));
    /** Narrowest a label is squeezed to where something follows it on the line. */
    private static final float NARROWEST = 0.4f;
    private static final int PLAIN_DARK = 0xFF18222D;
    private static final int PLAIN_LIGHT = 0xFFDDE4EA;

    /** What's asked of Telegram about a row. Tests answer for it. */
    static class Facts {
        Object message(View row) { return SelectionScreenshot.cellMessage(row); }
        boolean date(View row) { return dateRow(row); }
        Object photo(View row) { return rowPhoto(row); }
        int account(Object message) { return MessageMenu.account(message); }
        long self(int account) { return MessageMenu.selfId(account); }
        String called(int account, long id) { return name(account, id); }
        int type(Object message) { return MessageMenu.type(message); }
        boolean mine(Object message) { return own(message); }
        long sender(Object message) { return MessageMenu.sender(message); }
        boolean forward(Object message) { return MessageMenu.forwarded(message); }
        long forwardFrom(Object message) { return MessageMenu.forwardFrom(message); }
        CharSequence forwardName(Object message) { return MessageMenu.forwardName(message); }
        Object replyTo(Object message) { return replied(message); }
        CharSequence replyTitle(Object message) { return replyName(message); }
        CharSequence author(Object message) { return signature(message); }
        boolean story(Object message) { return storyReply(message); }
        boolean preview(Object message) { return webpage(message); }
        List<CharSequence> texts(Object message) { return Arrays.asList(messageText(message), caption(message), MessageMenu.text(message)); }
    }

    static Facts facts = new Facts();

    /** Whether the picture has to hide names. True even in a build that can't, which then saves nothing. */
    static boolean wanted() {
        return Utils.settingsReady() && Settings.SELECTION_REDACTION.get();
    }

    static boolean able() {
        return PatchFamily.Capability.SELECTION_REDACTION.installed();
    }

    /** A picture with the names hidden, and whether any picked message had to be left out of it. */
    static final class Shot {
        /** Null when none of the picked messages could be shown. */
        final Bitmap picture;
        final boolean leftOut;

        Shot(Bitmap picture, boolean leftOut) {
            this.picture = picture;
            this.leftOut = leftOut;
        }
    }

    private static final class Row {
        final View view;
        final Rect at;
        /** Null for a date or service row. */
        final Object message;
        final boolean picked;
        boolean kept;

        Row(View view, Rect at, Object message, boolean picked, boolean kept) {
            this.view = view;
            this.at = at;
            this.message = message;
            this.picked = picked;
            this.kept = kept;
        }
    }

    /** Who a row is about, first come first numbered. */
    static final class About {
        Person sender;
        Person reply;
        Person author;
        /** The text of the message this one replies to, which the row shows the start of. */
        CharSequence quoted;
        boolean preview;
        final Set<Person> here = new LinkedHashSet<>();
        final Set<Person> forward = new LinkedHashSet<>();
    }

    /** Draws [band] of [root] with the names hidden. Runs in one go on the main thread, so no frame sees a changed row. */
    static Shot shoot(ViewGroup root, ViewGroup list, Set<Integer> ids, Rect band) throws ReflectiveOperationException {
        List<Row> rows = rows(root, list, ids, band);
        Row first = null;
        boolean leftOut = false;
        for (Row row : rows) {
            if (row.picked && row.kept && first == null) first = row;
            if (row.picked && !row.kept) leftOut = true;
        }
        if (first == null) return new Shot(null, true);

        int account = facts.account(first.message);
        ScreenshotPeople people = new ScreenshotPeople(facts.self(account));
        Map<Row, About> abouts = new HashMap<>();
        Set<String> secrets = new LinkedHashSet<>();
        for (boolean picked : new boolean[] {true, false}) {
            for (Row row : rows) {
                if (row.message == null || row.picked != picked) continue;
                abouts.put(row, about(row.message, account, people));
                secrets(row.message, secrets);
            }
        }

        Bitmap picture = Bitmap.createBitmap(band.width(), band.height(), Bitmap.Config.ARGB_8888);
        CoveringCanvas canvas = new CoveringCanvas(picture, people, new ArrayList<>(secrets));
        List<Swap> swaps = new ArrayList<>();
        try {
            for (Map.Entry<Row, About> each : abouts.entrySet()) {
                canvas.photo(facts.photo(each.getKey().view));
                relabel(each.getKey().view, each.getValue(), people, swaps);
            }
            canvas.translate(-band.left, -band.top);
            backdrop(root, list, canvas);
            for (Row row : rows) if (!row.kept) canvas.clipOutRect(row.at);
            Rect at = SelectionScreenshot.within(root, list);
            canvas.clipRect(at);
            canvas.translate(at.left - list.getScrollX(), at.top - list.getScrollY());
            list.draw(canvas);
        } finally {
            for (int i = swaps.size() - 1; i >= 0; i--) swaps.get(i).undo();
            for (Map.Entry<Row, About> each : abouts.entrySet()) each.getKey().view.invalidate();
            list.invalidate();
        }
        return new Shot(without(picture, band, rows), leftOut);
    }

    // Which rows

    private static List<Row> rows(ViewGroup root, ViewGroup list, Set<Integer> ids, Rect band) {
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            Rect at = SelectionScreenshot.within(root, child);
            if (at.isEmpty() || at.top >= band.bottom || at.bottom <= band.top) continue;
            Object message = facts.message(child);
            boolean picked = message != null && ids.contains(SelectBetween.messageId(message));
            boolean known = message != null ? readable(message) : facts.date(child);
            rows.add(new Row(child, at, message, picked, known && !layered(child)));
        }
        Collections.sort(rows, (a, b) -> a.at.top != b.at.top ? Integer.compare(a.at.top, b.at.top) : Integer.compare(a.at.left, b.at.left));
        // The parts of an album share their height, so an album goes or stays as a whole.
        for (boolean again = true; again; ) {
            again = false;
            for (Row row : rows) {
                if (!row.kept) continue;
                for (Row other : rows) {
                    if (other.kept || other.at.top >= row.at.bottom || other.at.bottom <= row.at.top) continue;
                    row.kept = false;
                    again = true;
                    break;
                }
            }
        }
        return rows;
    }

    private static boolean readable(Object message) {
        if (!TYPES.contains(facts.type(message)) || facts.story(message)) return false;
        // The preview of a Telegram link shows whose it is, in a title and a photo.
        return !facts.preview(message) || !linksToTelegram(message);
    }

    private static boolean linksToTelegram(Object message) {
        for (CharSequence text : facts.texts(message)) {
            if (ContactMarks.telegramLink(text)) return true;
            for (URLSpan span : links(text)) if (ContactMarks.telegramLink(span.getURL())) return true;
        }
        return false;
    }

    private static URLSpan[] links(CharSequence text) {
        return text instanceof Spanned ? ((Spanned) text).getSpans(0, text.length(), URLSpan.class) : new URLSpan[0];
    }

    /** Whether any part of [view] draws from a picture of itself Android made earlier, which would have the names in it. */
    private static boolean layered(View view) {
        if (view.getLayerType() != View.LAYER_TYPE_NONE) return true;
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (group.getChildAt(i).getVisibility() == View.VISIBLE && layered(group.getChildAt(i))) return true;
        }
        return false;
    }

    // Who

    static About about(Object message, int account, ScreenshotPeople people) {
        About about = new About();
        about.preview = facts.preview(message);
        about.sender = sender(message, account, people);
        add(about.here, about.sender);
        add(about.forward, forwardOf(message, account, people));
        about.here.addAll(about.forward);
        Object reply = facts.replyTo(message);
        CharSequence title = facts.replyTitle(message);
        if (reply != null) {
            about.reply = sender(reply, account, people);
            about.quoted = quoted(reply);
            add(about.here, forwardOf(reply, account, people));
        }
        if (about.reply == null && title != null && title.length() > 0) about.reply = people.person(0, title, false);
        if (about.reply != null) about.reply.alsoCalled(title);
        add(about.here, about.reply);
        CharSequence author = facts.author(message);
        if (author != null && author.length() > 0) about.author = people.person(0, author, false);
        add(about.here, about.author);
        return about;
    }

    private static Person sender(Object message, int account, ScreenshotPeople people) {
        long id = facts.sender(message);
        // A message sent as a channel carries the channel's ID and name.
        return people.person(id, id == 0 ? null : facts.called(account, id), id >= 0 && facts.mine(message));
    }

    private static Person forwardOf(Object message, int account, ScreenshotPeople people) {
        if (!facts.forward(message)) return null;
        long id = facts.forwardFrom(message);
        CharSequence name = facts.forwardName(message);
        Person person = people.person(id, id == 0 ? name : facts.called(account, id), false);
        if (person != null) person.alsoCalled(name);
        return person;
    }

    private static void add(Collection<Person> to, Person person) {
        if (person != null) to.add(person);
    }

    private static CharSequence quoted(Object reply) {
        for (CharSequence text : facts.texts(reply)) if (text != null && text.length() > 0) return text;
        return null;
    }

    /** Every phone number, username and mentioned name in the message and the one it replies to. */
    private static void secrets(Object message, Set<String> secrets) {
        List<CharSequence> texts = new ArrayList<>(facts.texts(message));
        Object reply = facts.replyTo(message);
        if (reply != null) texts.addAll(facts.texts(reply));
        for (CharSequence text : texts) {
            if (text == null) continue;
            for (int[] range : ContactMarks.find(text)) secrets.add(text.subSequence(range[0], range[1]).toString());
            for (URLSpan span : links(text)) {
                // A mention of someone without a username links to their ID and shows their name.
                String to = span.getURL();
                if (to == null || !(to.startsWith("@") || to.startsWith("tel:") || digits(to))) continue;
                String shown = text.subSequence(((Spanned) text).getSpanStart(span), ((Spanned) text).getSpanEnd(span)).toString().trim();
                if (!shown.isEmpty()) secrets.add(shown);
            }
        }
    }

    private static boolean digits(String text) {
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) < '0' || text.charAt(i) > '9') return false;
        return !text.isEmpty();
    }

    // Names in a row's own layouts

    /** A layout of a row, in a field or in an array a field holds. */
    private static final class Slot {
        final Object holder;
        final Field field;
        final int index;

        Slot(Object holder, Field field, int index) {
            this.holder = holder;
            this.field = field;
            this.index = index;
        }

        Layout get() throws IllegalAccessException {
            return (Layout) (field == null ? Array.get(holder, index) : field.get(holder));
        }

        void set(Layout layout) throws IllegalAccessException {
            if (field == null) Array.set(holder, index, layout);
            else field.set(holder, layout);
        }
    }

    static final class Swap {
        private final Slot slot;
        private final Layout before;
        private final Layout during;

        private Swap(Slot slot, Layout before, Layout during) {
            this.slot = slot;
            this.before = before;
            this.during = during;
        }

        /** Puts the row's own layout back, unless the row made itself a new one meanwhile. */
        private void undo() {
            try {
                if (slot.get() == during) slot.set(before);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "selection redaction undo", failure);
            }
        }
    }

    private static final Map<Class<?>, List<Field>> FIELDS = new HashMap<>();

    /** The fields of a row that hold a layout or an array of them. */
    private static List<Field> fields(Class<?> type) {
        List<Field> known = FIELDS.get(type);
        if (known != null) return known;
        List<Field> fields = new ArrayList<>();
        for (Class<?> each = type; each != null && !each.getName().startsWith("android."); each = each.getSuperclass()) {
            for (Field field : each.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                Class<?> held = field.getType().isArray() ? field.getType().getComponentType() : field.getType();
                if (!Layout.class.isAssignableFrom(held)) continue;
                field.setAccessible(true);
                fields.add(field);
            }
        }
        FIELDS.put(type, fields);
        return fields;
    }

    /** Swaps every name in the row's layouts for its label, writing down each change in [swaps]. */
    static void relabel(Object row, About about, ScreenshotPeople people, List<Swap> swaps) throws IllegalAccessException {
        List<Slot> unnamed = new ArrayList<>();
        // The paints the row writes a name with, known once one of its names is found.
        Map<Paint, Boolean> namePaints = new IdentityHashMap<>();
        for (Field field : fields(row.getClass())) {
            Object held = field.get(row);
            if (held == null) continue;
            if (field.getType().isArray()) {
                forwardedFrom(held, about, people, swaps);
                continue;
            }
            Slot slot = new Slot(row, field, 0);
            Layout layout = (Layout) held;
            List<Edit> edits = people.edits(layout.getText(), about.here, about.quoted);
            if (edits.isEmpty()) {
                unnamed.add(slot);
                continue;
            }
            Edit edit = edits.get(0);
            boolean whole = edit.start == 0 && edit.end == layout.getText().length();
            // A link preview's site name is written like the name of whoever is replied to.
            if (whole && (edit.person == about.sender || (edit.person == about.reply && !about.preview))) namePaints.put(layout.getPaint(), Boolean.TRUE);
            // A signature stands before the time, which stays where it is at the right edge.
            swap(slot, edits, edit.person == about.author && edit.start == 0 && !whole, swaps);
        }
        for (Slot slot : unnamed) {
            Layout layout = slot.get();
            if (!namePaints.containsKey(layout.getPaint())) continue;
            Person stranger = people.stranger(layout.getText());
            if (stranger != null) swap(slot, Collections.singletonList(new Edit(0, layout.getText().length(), stranger)), false, swaps);
        }
    }

    /**
     * The header of a forwarded message, "Forwarded from" and the name on one line or two. A
     * channel's post can carry its author after the name, so the label takes the rest of the line.
     */
    private static void forwardedFrom(Object lines, About about, ScreenshotPeople people, List<Swap> swaps) throws IllegalAccessException {
        Slot last = null;
        boolean found = false;
        for (int i = 0; i < Array.getLength(lines); i++) {
            Slot slot = new Slot(lines, null, i);
            Layout layout = slot.get();
            if (layout == null || layout.getText().toString().trim().isEmpty()) continue;
            last = slot;
            List<Edit> edits = people.edits(layout.getText(), about.forward, null);
            if (edits.isEmpty()) continue;
            Edit edit = edits.get(0);
            swap(slot, Collections.singletonList(new Edit(edit.start, layout.getText().length(), edit.person)), false, swaps);
            found = true;
        }
        if (last == null || found) return;
        Layout layout = last.get();
        Person person = about.forward.isEmpty() ? people.stranger(layout.getText()) : about.forward.iterator().next();
        if (person != null) swap(last, Collections.singletonList(new Edit(0, layout.getText().length(), person)), false, swaps);
    }

    private static void swap(Slot slot, List<Edit> edits, boolean keepRight, List<Swap> swaps) throws IllegalAccessException {
        Layout before = slot.get();
        Layout during = relabelled(before, edits, keepRight);
        swaps.add(new Swap(slot, before, during));
        slot.set(during);
    }

    /** A copy of [old] with the names in [edits] as labels, its text starting where the old one did, or ending there with [keepRight]. */
    static StaticLayout relabelled(Layout old, List<Edit> edits, boolean keepRight) {
        SpannableStringBuilder text = new SpannableStringBuilder(old.getText());
        int from = 0;
        int to = 0;
        for (int i = edits.size() - 1; i >= 0; i--) {
            Edit edit = edits.get(i);
            // The emoji in a name are drawn by their own spans.
            for (ReplacementSpan span : text.getSpans(edit.start, edit.end, ReplacementSpan.class)) text.removeSpan(span);
            String label = edit.person.label();
            text.replace(edit.start, edit.end, label);
            from = edit.start;
            to = edit.start + label.length();
        }
        boolean single = old.getLineCount() <= 1;
        int width = old.getWidth();
        StaticLayout made = laidOut(old, text, single ? Math.max(width, needed(old, text)) : width);
        if (!single || old.getLineCount() == 0) return made;
        if (keepRight) {
            float over = made.getLineWidth(0) - old.getLineWidth(0);
            if (over > 0) {
                float label = made.getPaint().measureText(text, from, to);
                text.setSpan(new ScaleXSpan(Math.max(NARROWEST, (label - over) / label)), from, to, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                made = laidOut(old, text, Math.max(width, needed(old, text)));
            }
            return shifted(old, made, text, old.getLineRight(0) - made.getLineRight(0));
        }
        // A name written right to left sits at the far end of its layout, and the row reckons with that.
        boolean turned = old.getParagraphDirection(0) != made.getParagraphDirection(0);
        return turned ? shifted(old, made, text, old.getLineLeft(0) - made.getLineLeft(0)) : made;
    }

    private static StaticLayout shifted(Layout old, StaticLayout made, SpannableStringBuilder text, float by) {
        int margin = Math.round(by);
        if (margin <= 0) return made;
        text.setSpan(new LeadingMarginSpan.Standard(margin), 0, text.length(), Spanned.SPAN_INCLUSIVE_INCLUSIVE);
        return laidOut(old, text, Math.max(old.getWidth(), needed(old, text) + margin));
    }

    private static int needed(Layout old, CharSequence text) {
        return (int) Math.ceil(Layout.getDesiredWidth(text, old.getPaint())) + 1;
    }

    private static StaticLayout laidOut(Layout old, CharSequence text, int width) {
        StaticLayout made = laidOut(old, text, width, false);
        // Nothing says whether the old one had room for tall letters above its first line, but its baseline does.
        return old.getLineCount() > 0 && made.getLineBaseline(0) != old.getLineBaseline(0) ? laidOut(old, text, width, true) : made;
    }

    private static StaticLayout laidOut(Layout old, CharSequence text, int width, boolean pad) {
        TextPaint paint = old.getPaint();
        return StaticLayout.Builder.obtain(text, 0, text.length(), paint, width).setAlignment(old.getAlignment())
                .setLineSpacing(old.getSpacingAdd(), old.getSpacingMultiplier()).setIncludePad(pad).build();
    }

    // The picture

    /** The chat's wallpaper, which is a view of its own under the messages, over a plain color for chats without one. */
    private static void backdrop(ViewGroup root, View list, Canvas canvas) {
        canvas.drawColor(Utils.isDarkModeEnabled() ? PLAIN_DARK : PLAIN_LIGHT);
        List<View> path = new ArrayList<>();
        for (View each = list; each != root; ) {
            path.add(0, each);
            ViewParent parent = each.getParent();
            if (!(parent instanceof View)) return;
            each = (View) parent;
        }
        ViewGroup group = root;
        for (View next : path) {
            Rect at = SelectionScreenshot.within(root, group);
            Drawable background = group.getBackground();
            if (background != null) drawAt(canvas, at, background::draw);
            for (int i = 0; i < group.getChildCount() && group.getChildAt(i) != next; i++) {
                View child = group.getChildAt(i);
                if (child instanceof ViewGroup || child.getVisibility() != View.VISIBLE || child.getLayerType() != View.LAYER_TYPE_NONE) continue;
                drawAt(canvas, SelectionScreenshot.within(root, child), child::draw);
            }
            if (!(next instanceof ViewGroup)) return;
            group = (ViewGroup) next;
        }
    }

    private interface Drawn {
        void draw(Canvas canvas);
    }

    private static void drawAt(Canvas canvas, Rect at, Drawn what) {
        int saved = canvas.save();
        canvas.clipRect(at);
        canvas.translate(at.left, at.top);
        what.draw(canvas);
        canvas.restoreToCount(saved);
    }

    /** [picture] with the places of the rows left out taken out of it. */
    private static Bitmap without(Bitmap picture, Rect band, List<Row> rows) {
        List<int[]> out = new ArrayList<>();
        for (Row row : rows) {
            if (!row.kept) out.add(new int[] {Math.max(0, row.at.top - band.top), Math.min(band.height(), row.at.bottom - band.top)});
        }
        if (out.isEmpty()) return picture;
        out = ContactMarks.joined(out);
        int height = band.height();
        for (int[] each : out) height -= each[1] - each[0];
        Bitmap left = Bitmap.createBitmap(band.width(), height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(left);
        int from = 0;
        int at = 0;
        out.add(new int[] {band.height(), band.height()});
        for (int[] each : out) {
            int part = each[0] - from;
            if (part > 0) canvas.drawBitmap(picture, new Rect(0, from, band.width(), each[0]), new Rect(0, at, band.width(), at + part), null);
            at += Math.max(0, part);
            from = each[1];
        }
        picture.recycle();
        return left;
    }

    /**
     * Called by every image Telegram draws, first thing. A profile photo on its way into one of
     * these pictures comes out as a plain circle and Telegram's own drawing is skipped. False for
     * everything else, which is all there is while no picture is being made.
     */
    public static boolean photo(Object image, Canvas canvas) {
        if (!(canvas instanceof CoveringCanvas)) return false;
        try {
            CoveringCanvas into = (CoveringCanvas) canvas;
            if (!into.showsPhoto(image) && !ofPerson(image)) return false;
            float[] box = box(image);
            if (box != null) into.drawPlainCircle(new RectF(box[0], box[1], box[0] + box[2], box[1] + box[3]));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "selection redaction photo", failure);
        }
        return true;
    }

    // Filled in by the patch with this build's messages, rows and images.

    /** The name of a user or chat, as message rows write it. */
    public static String name(int account, long id) { return null; }

    /** Whether the account sent the message. */
    public static boolean own(Object message) { return false; }

    /** The message this one replies to, when it's loaded. */
    public static Object replied(Object message) { return null; }

    /** The name over the text it replies to, or null when it's no reply. */
    public static CharSequence replyName(Object message) { return null; }

    /** The author's name under a channel's post. */
    public static String signature(Object message) { return null; }

    public static boolean storyReply(Object message) { return true; }

    /** Whether the message shows a link's preview. */
    public static boolean webpage(Object message) { return true; }

    public static CharSequence messageText(Object message) { return null; }

    public static CharSequence caption(Object message) { return null; }

    /** Whether a row is a date between messages. */
    public static boolean dateRow(Object view) { return false; }

    /** The image a message row shows its sender's photo in. */
    public static Object rowPhoto(Object view) { return null; }

    /** Whether an image was set to show a user's or chat's photo. */
    public static boolean ofPerson(Object image) { return true; }

    /** An image's left, top, width and height, or null while it's hidden. */
    public static float[] box(Object image) { return null; }
}
