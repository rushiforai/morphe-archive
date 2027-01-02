/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7249
 * Copyright (C) 2026 lavin33
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.feed;

import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.VectorDrawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.youtube.patches.components.ShortsElements;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard;

/** One root may draw a whole row. Paint units, including nested layers, use their owning view's coordinates. */
final class ShortsCardLayout {
    static final class Card {
        final Rect image;
        @Nullable final Drawable thumbnail;
        @Nullable final Object source;
        @Nullable Slot slot;
        @Nullable LithoTile tile;
        @Nullable CharSequence visibleTitle;
        @Nullable View marker;
        @Nullable View labelMarker;
        int markerIndex;
        @Nullable Card companion;
        // Only the layout snapshot holds these coincident leaves. Persistent watches are weak.
        @Nullable Card nextLayer;
        boolean waitingForImage;
        @Nullable CharSequence alternateTitle;
        @Nullable WeakReference<Object> retiringOwner;
        boolean remounted;
        boolean separateColumn;
        boolean ambiguousRole;
        int titleTop;
        boolean titleMounted;
        @Nullable TextGuard labels;
        boolean previousThumbnail;
        boolean overlapping;
        boolean decoration;
        @Nullable ShortsImageProof proof;
        @Nullable String videoId;
        boolean blocked;

        Card(Rect image, @Nullable Drawable thumbnail, @Nullable Object source) {
            this.source = source;
            this.thumbnail = thumbnail;
            this.image = image;
            titleTop = image.bottom;
        }

        boolean owns(NativeFeedCard.Image photo) {
            return source == photo || (companion != null && companion.source == photo);
        }

        boolean allows(@Nullable String id) {
            return proof == null || (id != null && proof.current() && id.equals(proof.videoId));
        }

        @Nullable Object pixels() {
            // A tracked frame is the mounted object, not the child a wrapper will eventually draw.
            return proof == null ? imageContent(thumbnail) : thumbnail;
        }

        void identify(String id) {
            if (videoId != null && !videoId.equals(id)) blocked = true;
            videoId = id;
        }
    }

    private static boolean compact(Rect image, int width, int height, float density) {
        return width <= image.width() / 2 && height <= 32 * density;
    }

    private static boolean clock(@Nullable CharSequence value) {
        return value != null && value.length() > 0 && value.length() <= 12
                && FeedVideoCardsPatch.isDurationText(value.toString().trim());
    }

    // Only mounted titles and actual clock vetoes need a persistent watch. Keep neither their owning
    // views nor spanned text alive. Changes in ordinary metadata do not wake the layout.
    private static final class TextGuard {
        final WeakReference<NativeFeedCard.Text> source;
        final Rect bounds;
        final String value;
        final boolean edgeTimer;
        @Nullable final TextGuard next;

        TextGuard(@Nullable TextGuard next, NativeFeedCard.Text text, CharSequence value, boolean edgeTimer,
                  int x, int y, int width, int height) {
            source = new WeakReference<>(text);
            bounds = new Rect(x, y, x + width, y + height);
            this.value = value.toString();
            this.edgeTimer = edgeTimer;
            this.next = next;
        }

        boolean changed(ViewGroup root, NativeFeedCard.Text text, boolean membership) {
            if (!positioned(root, text, bounds, membership)) return true;
            CharSequence live = text.rvxText();
            return live == null || (!value.contentEquals(live) && (!edgeTimer || !clock(live)));
        }
    }

    /** A thumbnail can mount before its title. Record the pixels even if the card never gets a badge. */
    private static final class Mount {
        final WeakReference<Object> content;
        final int generation;
        @Nullable String videoId;
        @Nullable List<ShortsElements.Item> unresolvedRow;

        Mount(Object content, int generation, @Nullable String id, @Nullable List<ShortsElements.Item> row) {
            this.content = new WeakReference<>(content);
            this.generation = generation;
            videoId = id;
            if (id == null) unresolvedRow = row;
        }

        boolean accepts(@Nullable String id, List<ShortsElements.Item> row) {
            if (id == null) return false;
            if (videoId != null) return videoId.equals(id);
            // A partial row with no title cannot yet be mapped to a column. Only its own model may resolve it.
            if (unresolvedRow == null || unresolvedRow.size() != row.size()) return false;
            for (int i = 0; i < row.size(); i++) {
                if (!row.get(i).id().equals(unresolvedRow.get(i).id())) return false;
            }
            videoId = id;
            unresolvedRow = null;
            return true;
        }
    }

    /** A badge follows a mounted unit and its actual pixels, not merely an ID or a position in a list. */
    static final class Slot {
        private final WeakReference<Object> source;
        private final Rect image;
        private final Mount mount;
        @Nullable private final ShortsImageProof proof;
        @Nullable private volatile Style styles;
        // Main thread counts the leases seen by the existing obstruction walk. Workers consult only
        // the published snapshot and this flag, never the owner tree or the drawables.
        private int remainingStyles;
        volatile boolean stylesChanged;
        @Nullable private final Slot companion;
        private volatile boolean present;
        private boolean previouslyPresent;
        private int column = -1;
        private long confirmedRevision;
        private long sampledRevision;
        private long provisionalRevision;
        private int pendingUnits;
        @Nullable private TextGuard labels;
        private boolean watching;
        private boolean vetoed;
        boolean unexpectedTimer;
        private boolean overlapping;
        @Nullable private WeakReference<Object> retiringOwner;
        private boolean independent;
        private boolean ambiguousRole;
        @Nullable private RendererPair renderer;

        Slot(Card card, Mount mount, @Nullable Mount second) {
            source = new WeakReference<>(card.source);
            image = card.image;
            this.mount = mount;
            proof = card.proof;
            companion = second == null ? null : new Slot(card.companion, second, null);
        }

        // An unclaimed bitmap is useful for detecting a later paint under the same binding, never
        // for crossing a model boundary. Replaying A while B is current must not count as observing B.
        boolean baseline(int index, long revision) {
            return column == index && (sampledRevision == revision || (confirmedRevision != 0
                    && (confirmedRevision == revision || confirmedRevision + 1 == revision))
                    || (provisionalRevision != 0 && provisionalRevision + 1 == revision));
        }

        void recordColumn(@Nullable Slot previous, int index, long revision, boolean accepted) {
            boolean same = previous != null && previous.column == index;
            // Ownership depends on whether the mounted generation belongs to this video, not whether
            // it was first identified on this pass. Returning A under A is a new confirmed revision.
            confirmedRevision = accepted ? revision : same ? previous.confirmedRevision : 0;
            // A pending or revoked delivered frame isn't even an observed unclaimed generation.
            sampledRevision = proof == null && mount.videoId == null ? revision : same ? previous.sampledRevision : 0;
            column = index;
        }

        // Title/neighbor arrival can be a paint-only update after the bounded layout retries. Check
        // structural changes only on pending leaves, without parsing the row on every stable paint.
        private int unitCount(ViewGroup root) {
            int count = root.getChildCount();
            Object owner = source.get() instanceof NativeFeedCard.Unit unit ? unit.rvxOwner() : null;
            if (owner != root && owner instanceof NativeFeedCard.Owner layer) {
                List<?> units = layer.rvxUnits();
                if (units != null) count += units.size();
            }
            if (root instanceof NativeFeedCard.Owner host) {
                List<?> units = host.rvxUnits();
                if (units != null) count += units.size();
            }
            return count;
        }

        int column() {
            return column;
        }

        boolean awaitingTitle() {
            return provisionalRevision != 0;
        }

        boolean represents(Card card, Mount first, @Nullable Mount second) {
            if (source.get() != card.source || mount != first || !image.equals(card.image)
                    || proof != card.proof) return false;
            if (companion == null) return second == null;
            return companion.mount == second && companion.source.get() == card.companion.source
                    && companion.proof == card.companion.proof;
        }

        boolean matches(Object unit, @Nullable Drawable drawable) {
            return source.get() == unit && drawable != null && samePixels(drawable);
        }


        // Safe for the request worker: only inspect the captured bitmap generations and revocation bits.
        boolean lookupCurrent() {
            // Only the outer slot is registered on the shelf. Companion pixels belong to its lease.
            return present && deliveredPixelsCurrent();
        }

        private boolean deliveredPixelsCurrent() {
            if (stylesChanged || (proof != null && !proof.current())) return false;
            for (Style style = styles; style != null; style = style.next) {
                if (Rect.intersects(image, style.bounds) && !style.proof.current()) return false;
            }
            return companion == null || companion.deliveredPixelsCurrent();
        }

        void watch(Card card) {
            watching = !card.overlapping && (!card.previousThumbnail || awaitingTitle());
            labels = watching ? card.labels : null;
            vetoed = watching && card.blocked;
            unexpectedTimer = false;
        }

        // On a text paint, compare just the painted unit. At publication and while a vetoed image
        // paints, also check for a detached or hidden unit which can no longer notify us itself.
        boolean changedText(ViewGroup root, @Nullable NativeFeedCard.Text painted) {
            if (!watching) return false;
            for (TextGuard guard = labels; guard != null; guard = guard.next) {
                NativeFeedCard.Text unit = guard.source.get();
                if (unit == null) return true;
                if (painted == unit) return guard.changed(root, unit, false);
                if (painted == null && guard.changed(root, unit, true)) return true;
            }
            if (!(painted instanceof NativeFeedCard.Unit unit)) return false;
            Rect bounds = unit.rvxBounds();
            if (!(hostOf(unit, false) instanceof View view)) return false;
            int x = bounds == null ? 0 : bounds.left, y = bounds == null ? 0 : bounds.top;
            int width = bounds == null ? view.getWidth() : bounds.width();
            int height = bounds == null ? view.getHeight() : bounds.height();
            while (view != root) {
                if (view.getVisibility() != View.VISIBLE || !(view.getParent() instanceof View parent)) return false;
                x += view.getLeft() - parent.getScrollX();
                y += view.getTop() - parent.getScrollY();
                view = parent;
            }
            // A replacement leaf can occupy the same location with a different value, including a
            // non-clock replacing a veto. Never treat arbitrary metadata as a new timer.
            for (TextGuard guard = labels; guard != null; guard = guard.next) {
                if ((vetoed || (x == guard.bounds.left && y == guard.bounds.top))
                        && !positioned(root, guard.source.get(), guard.bounds, true)) return true;
            }
            return timerArea(x, y, width, height, root.getResources().getDisplayMetrics().density)
                    && clock(painted.rvxText()) && linked(root, unit);
        }

        private boolean timerArea(int x, int y, int width, int height, float density) {
            int center = x + width / 2;
            return compact(image, width, height, density) && center >= image.left
                    && center < image.right && y < image.bottom + density * 24 && y + height > image.top;
        }

        boolean current(ViewGroup root) {
            if (overlapping) return false;
            unexpectedTimer = false;
            remainingStyles = 0;
            for (Style style = styles; style != null; style = style.next) {
                if (Rect.intersects(image, style.bounds)) remainingStyles++;
            }
            if (!present || !isMounted(root)
                    || obscured(root, 0, 0, root.getResources().getDisplayMetrics().density)) {
                // Text can veto publication without invalidating the mounted image generation.
                if (!unexpectedTimer) present = false;
                return false;
            }
            // A removed or moved layer can no longer repaint to clear its worker veto. Conversely,
            // a replacement needs its own live proof before the next worker is allowed to proceed.
            if (remainingStyles != 0) stylesChanged = true;
            return true;
        }

        // A second unit can move or mount between the last paint and dispatch. Check the live owner tree
        // without constructing a new layout, resolving labels or allocating rectangles on each badge draw.
        private boolean obscured(View view, int x, int y, float density) {
            int width = view.getWidth(), height = view.getHeight();
            if (view instanceof NativeFeedCard.Owner owner && intersects(owner, x, y, width, height, density)) {
                return true;
            }
            if (view instanceof ImageView photo && view != source.get()
                    && overlapsImage(photo.getDrawable(), x, y, width, height, density)) return true;
            if (!(view instanceof ViewGroup group)) return false;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE
                        || (child instanceof ViewGroup && FeedVideoCardsPatch.isHorizontalList(child))) continue;
                if (obscured(child, x + child.getLeft() - group.getScrollX(),
                        y + child.getTop() - group.getScrollY(), density)) return true;
            }
            return false;
        }

        private boolean intersects(NativeFeedCard.Owner owner, int x, int y, int width, int height, float density) {
            List<?> units = owner.rvxUnits();
            if (units != null) {
                for (int i = 0; i < units.size(); i++) {
                    Object item = units.get(i);
                    if (item instanceof NativeFeedCard.Owner layer) {
                        if (intersects(layer, x, y, width, height, density)) return true;
                    } else if (covers(item, x, y, width, height, density)) return true;
                }
            }
            return owner instanceof NativeFeedCard.Single single
                    && covers(single.rvxSingle(), x, y, width, height, density);
        }

        private boolean covers(Object item, int x, int y, int width, int height, float density) {
            if (watching && item instanceof NativeFeedCard.Text text && item instanceof NativeFeedCard.Unit label) {
                for (TextGuard guard = labels; guard != null; guard = guard.next) {
                    if (guard.source.get() == text) return false;
                }
                Rect r = label.rvxBounds();
                if (r != null) {
                    x += r.left;
                    y += r.top;
                    width = r.width();
                    height = r.height();
                }
                if (timerArea(x, y, width, height, density) && clock(text.rvxText())) {
                    unexpectedTimer = true;
                    return true;
                }
                return false;
            }
            if (!(item instanceof NativeFeedCard.Image photo) || item == source.get()
                    || (companion != null && item == companion.source.get())
                    || !(item instanceof NativeFeedCard.Unit unit) || photo.rvxDrawable() == null) return false;
            Rect bounds = unit.rvxBounds();
            if (bounds != null) {
                x += bounds.left;
                y += bounds.top;
                width = bounds.width();
                height = bounds.height();
            }
            return overlapsImage(photo.rvxDrawable(), x, y, width, height, density);
        }

        private boolean overlapsImage(@Nullable Drawable drawable, int x, int y, int width, int height, float density) {
            if (drawable == null || !portrait(width, height, density)
                    || !image.intersects(x, y, x + width, y + height) || decoration(drawable)) return false;
            ShortsImageProof lease = ShortsImageProof.of(drawable);
            if (lease != null && lease.styling()) {
                if (remainingStyles < 0) return false;
                for (Style style = styles; style != null; style = style.next) {
                    if (style.get() == drawable && style.proof == lease && Rect.intersects(image, style.bounds)) {
                        remainingStyles--;
                        return false;
                    }
                }
                remainingStyles = -1;
                return false;
            }
            return x != image.left || y != image.top || width != image.width() || height != image.height()
                    || !samePixels(drawable);
        }

        // An unknown-sized duplicate isn't a portrait slot. Its removal can still resolve a cold pair.
        private boolean ambiguityCleared(ViewGroup root, Shelf shelf) {
            if (retiringOwner != null && !linked(root, retiringOwner.get())) return true;
            if (!ambiguousRole || shelf.members == null) return false;
            Object item = source.get();
            Object content = mount.content.get();
            if (!(item instanceof NativeFeedCard.Unit unit) || content == null) return true;
            Object parent = unit.rvxOwner();
            Class<?> type = content.getClass();
            return Role.unique(parent, type, shelf.members.previous(parent, type)) == item;
        }

        private boolean samePixels(Drawable drawable) {
            if (proof != ShortsImageProof.of(drawable)) return false;
            Object pixels = proof == null ? imageContent(drawable) : drawable;
            return pixels != null && pixels == mount.content.get() && generation(pixels) == mount.generation;
        }

        boolean sameGeneration(@Nullable Slot other) {
            return other != null && mount == other.mount && (companion == null ? other.companion == null
                    : companion.sameGeneration(other.companion));
        }

        private boolean isMounted(ViewGroup root) {
            if (companion != null && (!companion.isMounted(root)
                    || (renderer != null && !renderer.current(source.get(), companion.source.get())))) return false;
            Object unit = source.get();
            if (unit instanceof ImageView view) {
                return matches(view, view.getDrawable()) && positioned(root, view, image, true);
            }
            return unit instanceof NativeFeedCard.Image photo && matches(unit, photo.rvxDrawable())
                    && positioned(root, unit, image, true);
        }
    }

    // RenderNext offsets the recording canvas, not the child units. Only the leaf rectangle and actual
    // view ancestors contribute to position. No temporary Rect or collection is needed on a normal draw.
    private static boolean positioned(ViewGroup root, Object unit, Rect image, boolean checkMembership) {
        Rect bounds = unit instanceof NativeFeedCard.Unit leaf ? leaf.rvxBounds() : null;
        unit = hostOf(unit, checkMembership);
        if (!(unit instanceof View view)) return false;
        int x = bounds == null ? 0 : bounds.left;
        int y = bounds == null ? 0 : bounds.top;
        int width = bounds == null ? view.getWidth() : bounds.width();
        int height = bounds == null ? view.getHeight() : bounds.height();
        if (width != image.width() || height != image.height()) return false;
        while (view != root) {
            if (view.getVisibility() != View.VISIBLE || !(view.getParent() instanceof View parent)) return false;
            x += view.getLeft() - parent.getScrollX();
            y += view.getTop() - parent.getScrollY();
            view = parent;
        }
        return x == image.left && y == image.top;
    }

    @Nullable
    private static Object hostOf(@Nullable Object unit, boolean checkMembership) {
        while (unit instanceof NativeFeedCard.Unit part) {
            Object parent = part.rvxOwner();
            if (checkMembership && !(parent instanceof NativeFeedCard.Single single && single.rvxSingle() == part)) {
                if (!(parent instanceof NativeFeedCard.Owner owner)) return null;
                List<?> units = owner.rvxUnits();
                if (units == null) return null;
                int index = units.size() - 1;
                while (index >= 0 && units.get(index) != part) index--;
                if (index < 0) return null;
            }
            unit = parent;
        }
        return unit;
    }

    // A hidden or zero-sized layer can still own its old pixels. Only actual unlinking allows a new
    // owner to take over the renderer role, never an absent layout or a change in visibility.
    private static boolean linked(ViewGroup root, @Nullable Object layer) {
        Object host = hostOf(layer, true);
        while (host instanceof View view) {
            if (view == root) return true;
            host = view.getParent();
        }
        return false;
    }

    /** A renderer role belongs to a nested owner and a drawable class, not to a replaceable leaf. */
    private static final class Role {
        WeakReference<Object> owner;
        final Class<?> type;
        WeakReference<Object> leaf;
        boolean provisional;

        Role(Card card, Slot slot) {
            owner = new WeakReference<>(((NativeFeedCard.Unit) card.source).rvxOwner());
            type = card.thumbnail.getClass();
            leaf = slot.source;
        }

        // Do not accept a replacement while the earlier leaf is still a member, even when its drawable
        // is temporarily missing or its bounds are empty. Never resolve duplicates by traversal order.
        @Nullable
        static Object unique(Object parent, Class<?> type, @Nullable Object previous) {
            Object found = null;
            List<?> units = parent instanceof NativeFeedCard.Owner layer ? layer.rvxUnits() : null;
            int size = units == null ? 0 : units.size();
            Object single = parent instanceof NativeFeedCard.Single one ? one.rvxSingle() : null;
            for (int i = 0; i <= size; i++) {
                Object item = i == size ? single : units.get(i);
                if (!(item instanceof NativeFeedCard.Image image)) continue;
                Drawable drawable = image.rvxDrawable();
                if (drawable != null && styling(drawable)) continue;
                if (drawable == null || drawable.getClass() != type) {
                    if (item == previous) return null;
                    continue;
                }
                if (found != null && item != found) {
                    // Search also puts a same-class icon in the thumbnail's owner. Inspect bounds only
                    // on a collision. Unknown geometry and the former leaf are never dismissible icons.
                    if (item != previous && nonPortrait(item)) continue;
                    if (found == previous || !nonPortrait(found)) return null;
                }
                found = item;
            }
            return found;
        }

        private static boolean nonPortrait(Object item) {
            if (!(item instanceof NativeFeedCard.Unit unit)) return false;
            Rect bounds = unit.rvxBounds();
            return bounds != null && !bounds.isEmpty() && !portraitAspect(bounds.width(), bounds.height());
        }

        boolean canRemount(ViewGroup root, Card card) {
            if (type != card.thumbnail.getClass()) return false;
            Object parent = ((NativeFeedCard.Unit) card.source).rvxOwner();
            Object old = owner.get();
            if (parent == old) return current() == card.source;
            if (linked(root, old)) {
                card.retiringOwner = owner;
                return false;
            }
            return unique(parent, type, leaf.get()) == card.source;
        }

        @Nullable Object current() {
            return unique(owner.get(), type, leaf.get());
        }

        boolean matches(Card card) {
            return card.source instanceof NativeFeedCard.Unit unit && unit.rvxOwner() == owner.get()
                    && card.thumbnail != null && card.thumbnail.getClass() == type && current() == card.source;
        }
    }

    /** A proven renderer association, not permission to display a duration for either image. */
    private static final class RendererPair {
        final Role first, second;

        RendererPair(Card tile) {
            first = new Role(tile, tile.slot);
            second = new Role(tile.companion, tile.slot.companion);
        }

        @Nullable Role replacement(ViewGroup root, Card card) {
            Object parent = ((NativeFeedCard.Unit) card.source).rvxOwner();
            Role role = first.type == card.thumbnail.getClass() ? first : second;
            Role other = role == first ? second : first;
            return parent != other.owner.get() && role.canRemount(root, card) ? role : null;
        }

        @Nullable Role role(Card card) {
            return first.matches(card) ? first : second.matches(card) ? second : null;
        }

        boolean matches(Card a, Card b) {
            return !first.provisional && !second.provisional
                    && ((first.matches(a) && second.matches(b)) || (first.matches(b) && second.matches(a)));
        }

        boolean canRemount(ViewGroup root, Card a, Card b) {
            return first.type == a.thumbnail.getClass()
                    ? first.canRemount(root, a) && second.canRemount(root, b)
                    : first.canRemount(root, b) && second.canRemount(root, a);
        }

        boolean current(Object a, Object b) {
            Object lower = first.current();
            Object upper = second.current();
            return lower != null && upper != null && ((a == lower && b == upper) || (b == lower && a == upper));
        }

        // A stationary member can be the only one to repaint after another leaf arrives in its partner's
        // owner. Only check membership here; the layout pass validates both generations before binding.
        boolean partnerReturned(ViewGroup root, NativeFeedCard.Image photo, Rect bounds) {
            Object a = first.current();
            Object b = second.current();
            Object partner = a == photo ? b : b == photo ? a : null;
            return partner != null && positioned(root, partner, bounds, true);
        }
    }

    /** Search paints one tile with two different drawable classes. Either class can arrive first. */
    private static final class SearchMembers {
        private static final class Member {
            @Nullable Class<?> type;
            @Nullable WeakReference<Object> owner;
            @Nullable WeakReference<Object> leaf;
            @Nullable Mount last;
            @Nullable Mount outgoing;
            boolean predecessor;
            boolean seen;

            void advance(boolean adjacent, @Nullable String previousId) {
                // Keep the exact old pixels even when they are not a usable baseline. Seeing A again
                // during B, or seeing an untrusted first generation, does not prove that B ever painted.
                predecessor = adjacent && seen && last != null && previousId != null
                        && previousId.equals(last.videoId);
                outgoing = last;
                seen = false;
            }
        }

        private final Member first = new Member();
        private final Member second = new Member();
        @Nullable private String videoId;
        private boolean recycled;
        private long revision;
        boolean requirePair;

        void bind(String id, boolean needsPredecessor, long nextRevision) {
            // The visible owner can be A on both sides of queued A -> B -> A writes. B's unobserved
            // layer must not become eligible just because no paint happened while B was current.
            recycled |= needsPredecessor;
            requirePair |= recycled;
            if (id.equals(videoId) && revision == nextRevision) return;
            if (videoId != null) recycled = requirePair = true;
            // Folded on the accepted worker path: A -> B -> C can reach this view as just A -> C.
            boolean adjacent = nextRevision == revision + 1;
            first.advance(adjacent, videoId);
            second.advance(adjacent, videoId);
            videoId = id;
            revision = nextRevision;
        }

        private Member member(Class<?> type) {
            if (first.type == type) return first;
            if (second.type == type) return second;
            return first.type == null || (!first.seen && second.seen) ? first : second;
        }

        @Nullable Object previous(Object parent, Class<?> type) {
            Member role = member(type);
            return role.type == type && role.owner != null && role.owner.get() == parent && role.leaf != null
                    ? role.leaf.get() : null;
        }

        boolean missingMember() {
            return requirePair && (first.type != null || second.type != null);
        }

        @Nullable
        Mount observeMember(List<Mount> history, Card card, String id, List<ShortsElements.Item> items,
                            boolean remounted) {
            Class<?> type = card.thumbnail.getClass();
            Member member = member(type);
            Object parent = ((NativeFeedCard.Unit) card.source).rvxOwner();
            boolean sameOwner = member.owner != null && member.owner.get() == parent;
            // A first sample can establish a baseline for a later change under this same binding. Only
            // an attributed generation, never a quarantined one, can carry over to the next binding.
            boolean sameType = member.type == type;
            boolean known = sameType && member.last != null && (member.predecessor || member.seen)
                    && (sameOwner || remounted);
            if (!sameType) {
                member.type = type;
                member.last = member.outgoing = null;
                member.leaf = null;
                member.predecessor = member.seen = false;
            }
            if (!sameOwner) member.owner = new WeakReference<>(parent);
            if (card.proof != null) {
                // In a mixed pair, only the delivered role has this evidence. Sampling it before its
                // model must neither relabel it nor confer ownership on the other role.
                if (!card.allows(id)) return new Mount(card.thumbnail, 0, card.proof.videoId, null);
                if (member.last == null || member.last.content.get() != card.thumbnail
                        || !id.equals(member.last.videoId)) {
                    member.last = new Mount(card.thumbnail, 0, id, null);
                }
                member.seen = true;
                return member.last;
            }
            // Unrelated blockers can churn the bounded shared history. Never relabel the outgoing
            // generation when a retired leaf reappears alongside or instead of its replacement.
            if (sameType && member.outgoing != null && member.outgoing.content.get() == card.thumbnail) {
                // An unchanged role can survive A -> B -> A while only its companion paints B.
                // Count the return under A, never a replay under B or an unclaimed generation.
                if (id.equals(member.outgoing.videoId)) {
                    member.last = member.outgoing;
                    member.seen = true;
                }
                return member.outgoing;
            }
            // Keep the last observed generation independently of the shared history's eviction order.
            // Repeated changes to the other layer must not make a quarantined generation eligible.
            if (!known || member.last.content.get() != card.thumbnail) {
                // A replacement on this same video supersedes the earlier generation. Replaying old
                // pixels must not revive its badge. A different video's pixels keep their original ID.
                // searchLayer requires a direct custom drawable; its identity is the generation.
                Mount next = priorMount(history, card.thumbnail, 0);
                if (next != null) {
                    // Neither a replayed older video nor a previously quarantined generation is new
                    // evidence. In particular it must not supersede a genuine observation under B.
                    if (!next.accepts(id, items)) return next;
                } else {
                    boolean untrusted = recycled && !known;
                    next = new Mount(card.thumbnail, 0, untrusted ? null : id, null);
                    history.add(next);
                }
                if (known && member.seen && id.equals(member.last.videoId)) member.last.videoId = null;
                member.last = next;
            }
            member.seen = true;
            return member.last;
        }
    }

    // A shelf may have a separate processor-only layer per column. Its frame lease must not
    // cancel a neighbor's pending request, and its paint must not repeatedly wake the other style.
    private static final class Style extends WeakReference<Drawable> {
        final Rect bounds;
        final ShortsImageProof proof;
        @Nullable final Style next;

        Style(Card card, @Nullable Style next) {
            super(card.thumbnail);
            bounds = card.image;
            proof = card.proof;
            this.next = next;
        }
    }

    private static final class Shelf {
        final List<Mount> history = new ArrayList<>();
        final List<Slot> slots = new ArrayList<>();
        @Nullable NativeFeedCard.ShortsBinding binding;
        @Nullable SearchMembers members;
        @Nullable RendererPair renderer;
        @Nullable Style styles;
        // The live slots include every obstruction. Only an identified ordinary column may reserve
        // a predecessor across a gap, independently of the number and order of those obstructions.
        @Nullable Slot[] predecessors;

        void reserve(int width) {
            if (predecessors == null) predecessors = new Slot[width];
            else if (width > predecessors.length) predecessors = Arrays.copyOf(predecessors, width);
            for (Slot slot : predecessors) {
                if (slot == null) continue;
                slot.previouslyPresent = slot.present;
                slot.present = false;
            }
        }

        boolean reserved(Slot slot) {
            return predecessors != null && slot.column >= 0 && predecessors[slot.column] == slot;
        }

        @Nullable Slot leaf(Object source) {
            if (predecessors != null) {
                for (Slot slot : predecessors) {
                    if (slot != null && !slot.present && slot.source.get() == source) return slot;
                }
            }
            return null;
        }

        void remember(Slot slot, @Nullable Slot previous, boolean accepted) {
            if (accepted && previous != null && previous.column != slot.column && reserved(previous)
                    && previous.source.get() == slot.source.get()) predecessors[previous.column] = null;
            Slot prior = predecessors[slot.column];
            if (prior == null || accepted || prior.confirmedRevision == 0 || prior.source.get() == slot.source.get()) {
                predecessors[slot.column] = slot;
            }
        }
    }

    // Litho can replace a title and a drawable in separate layouts. A posted pass may not give
    // either half of that update the other half's owner. Keep the last confirmed pair across gaps.
    static final class LithoTile {
        @Nullable ShortsImageProof proof;
        private Rect bounds;
        private int titleTop;
        private WeakReference<Object> source;
        @Nullable private Mount pixels;
        @Nullable private String id;
        @Nullable private String title;
        @Nullable private Mount replacement;
        private long confirmAfter;
        private boolean unmounted;
        private boolean photo;

        LithoTile(Card card) {
            remember(card);
        }

        private static boolean matches(@Nullable Mount mount, @Nullable Object content) {
            return mount == null ? content == null : content != null && mount.content.get() == content
                    && mount.generation == generation(content);
        }

        void unmount() {
            unmounted = true;
            pixels = replacement = null;
            proof = null;
        }

        boolean confirms(Card card) {
            ShortsImageProof delivered = ShortsImageProof.of(card.thumbnail);
            return id != null && id.equals(card.videoId) && !card.blocked && !card.waitingForImage && card.titleMounted
                    && (delivered == null || (delivered.current() && id.equals(delivered.videoId)))
                    && !unmounted && TextUtils.equals(title, card.visibleTitle)
                    && source.get() == card.source && bounds.equals(card.image) && titleTop == card.titleTop
                    && matches(replacement != null ? replacement : pixels, lithoContent(card.thumbnail));
        }

        boolean owns(ImageView view) {
            return source.get() == view;
        }

        boolean includes(ImageView view) {
            if (owns(view)) return true;
            LithoImage watch = lithoImages.get(view);
            return watch != null && watch.primary != null && watch.primary.get() == source.get()
                    && source.get() != null;
        }

        boolean current(ViewGroup root) {
            if (unmounted || (proof != null && !proof.current())) return false;
            if (!photo) return true;
            Object leaf = source.get();
            if (!(leaf instanceof ImageView view)) return leaf != null;
            return positioned(root, view, bounds, false)
                    && matches(replacement != null ? replacement : pixels, lithoContent(view.getDrawable()));
        }

        boolean acceptReplacement(Card card, Object content, int generation) {
            // The first image-only change may still carry the outgoing title. Recheck the complete
            // mounted pair on a later pass, never by a delayed grant detached from the current tree.
            if (!matches(replacement, content) || !TextUtils.equals(title, card.visibleTitle)
                    || source.get() != card.source || !bounds.equals(card.image) || titleTop != card.titleTop) {
                replacement = new Mount(content, generation, card.videoId, null);
                confirmAfter = SystemClock.uptimeMillis() + 2 * ShortsDurationPatch.LAYOUT_RETRY_MS;
                remember(card);
                return false;
            }
            return SystemClock.uptimeMillis() >= confirmAfter;
        }

        void remember(Card card) {
            photo = card.source != null;
            bounds = card.image;
            titleTop = card.titleTop;
            if (!TextUtils.equals(title, card.visibleTitle)) {
                title = card.visibleTitle == null ? null : card.visibleTitle.toString();
            }
            id = card.videoId;
            if (source == null || source.get() != card.source) source = new WeakReference<>(card.source);
        }
    }

    private static final class LithoRow implements View.OnAttachStateChangeListener {
        final List<LithoTile> tiles = new ArrayList<>(2);
        int width;
        final List<Mount> history = new ArrayList<>(2);
        // Even a pending reload under A is negative evidence for other IDs, never a delivery for A.
        // Keep the veto through leaf removal and host detach, independently of the confirmed history.
        final List<Mount> reloads = new ArrayList<>(2);

        void noteReload(ImageView image, Object content, String id) {
            for (int i = 0; i < tiles.size(); i++) {
                LithoTile tile = tiles.get(i);
                if (!tile.owns(image) || !id.equals(tile.id)) continue;
                if (LithoTile.matches(tile.pixels, content)) return;
                int generation = generation(content);
                if (priorMount(history, content, generation) == null
                        && priorMount(reloads, content, generation) == null) {
                    reloads.add(new Mount(content, generation, id, null));
                    if (reloads.size() > 2 * tiles.size()) reloads.remove(0);
                }
                return;
            }
        }

        void unmount() {
            for (int i = 0; i < tiles.size(); i++) {
                tiles.get(i).unmount();
            }
        }

        @Override public void onViewDetachedFromWindow(View root) {
            unmount();
        }

        @Override public void onViewAttachedToWindow(View root) {
            // There may be no remaining Badge listener after a partially mounted row went away.
            FeedVideoCardsPatch.requestUpdate((ViewGroup) root);
        }
    }

    @Nullable private static Object lithoContent(@Nullable Drawable image) {
        if (image instanceof ShortsImageProof.Pixels shader) {
            Bitmap bitmap = shader.rvxBitmap();
            return bitmap == null || bitmap.isRecycled() ? null : bitmap;
        }
        return imageContent(image);
    }

    // Only stock setters for already observed Shorts leaves can wake a host. Neither the leaf nor
    // its root is retained; ordinary Glide deliveries never walk the feed hierarchy.
    private static final class LithoImage extends WeakReference<ViewGroup>
            implements View.OnAttachStateChangeListener {
        @Nullable private WeakReference<Object> primary;
        private boolean passive;
        @Nullable private WeakReference<Object> pixels;
        @Nullable private WeakReference<View> marker;
        @Nullable private WeakReference<View> labelMarker;
        @Nullable private String observedTitle;
        @Nullable private String observedId;
        @Nullable private ShortsImageProof proof;
        private int markerIndex;
        private int generation;

        LithoImage(ViewGroup root) {
            super(root);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            ViewGroup root = get();
            if (root != null && root.isAttachedToWindow()) {
                ShortsDurationPatch.lithoMemberChanged(root, (ImageView) view);
            }
        }

        @Override public void onViewAttachedToWindow(View view) {
            ViewGroup root = mountedRoot(view);
            if (root != null) ShortsDurationPatch.lithoMemberChanged(root, (ImageView) view);
        }

        @Nullable ViewGroup mountedRoot(View view) {
            ViewGroup root = get();
            if (root == null || !root.isAttachedToWindow()) return null;
            while (view != root && view.getParent() instanceof View parent) view = parent;
            return view == root ? root : null;
        }

        void observe(Card card) {
            if (card.nextLayer == null) primary = null;
            else if (primary == null || primary.get() != card.source) primary = new WeakReference<>(card.source);
            if (marker == null || marker.get() != card.marker) marker = new WeakReference<>(card.marker);
            markerIndex = card.markerIndex;
            if (card.labelMarker == null) labelMarker = null;
            else if (labelMarker == null || labelMarker.get() != card.labelMarker) {
                labelMarker = new WeakReference<>(card.labelMarker);
            }
            observedId = card.videoId;
            if (!TextUtils.equals(observedTitle, card.visibleTitle)) {
                observedTitle = card.visibleTitle == null ? null : card.visibleTitle.toString();
            }
        }

        // A setter can run before either the title hook or the coalesced bind. Read only the marker
        // that identified this tile. A title-first update must not stamp B's new photo as an A reload.
        @Nullable String mountedOwner(ShortsElements elements) {
            View view = marker == null ? null : marker.get();
            if (view == null || !view.isAttachedToWindow()) return null;
            CharSequence value;
            if (markerIndex == -2) value = view.getContentDescription();
            else if (view instanceof TextView text) value = text.getText();
            else if (view instanceof ComponentHost host) {
                TextContent content = host.getTextContent();
                if (content == null || markerIndex < 0) return null;
                var items = content.getTextItems();
                if (markerIndex >= items.size()) return null;
                value = items.get(markerIndex);
            } else return null;
            if (value == null) return null;
            String owner = elements.match(value);
            if (owner != null || markerIndex == -2 || !TextUtils.equals(observedTitle, value)) return owner;
            // A newly registered duplicate can invalidate a previously unique index entry without
            // changing any mounted text. Keep that observation unless the label already identifies B.
            View label = labelMarker == null ? null : labelMarker.get();
            if (label != null && label.isAttachedToWindow()) {
                CharSequence description = label.getContentDescription();
                String labeled = description == null ? null : elements.match(description);
                if (labeled != null && elements.matchesLabeledTitle(labeled, value)) return labeled;
            }
            return observedId;
        }

        boolean changed(@Nullable Object content, @Nullable ShortsImageProof delivered) {
            boolean sameProof = delivered == proof;
            proof = delivered;
            if (content == null) {
                if (pixels == null) return false;
                pixels = null;
            } else {
                int current = generation(content);
                if (pixels != null && pixels.get() == content && generation == current) return !sameProof;
                pixels = new WeakReference<>(content);
                generation = current;
            }
            return true;
        }
    }

    private static final Map<ImageView, LithoImage> lithoImages = new WeakHashMap<>();

    static boolean hasLithoRow(ViewGroup root) {
        return litho.containsKey(root);
    }

    @Nullable static ViewGroup changedLithoImage(ImageView image) {
        LithoImage watch = lithoImages.get(image);
        if (watch == null) return null;
        Drawable drawable = image.getDrawable();
        Object content = lithoContent(drawable);
        ShortsImageProof delivered = ShortsImageProof.of(drawable);
        if (!watch.changed(content, delivered)) return null;
        // A late mask cannot transfer ownership or restart a verified photograph's dwell. A former
        // blocker clearing to empty must still wake the row, even if the selected leaf did not change.
        if (watch.passive && (drawable == null || decoration(drawable) || lithoStyle(drawable, delivered))) {
            return null;
        }
        watch.passive = false;
        ViewGroup root = watch.mountedRoot(image);
        if (root == null) return null;
        LithoRow row = litho.get(root);
        if (row != null && content != null && delivered == null) {
            String owner = watch.mountedOwner(ShortsDurationPatch.elements());
            if (owner != null) row.noteReload(image, content, owner);
        }
        return root;
    }

    private static final Map<ViewGroup, LithoRow> litho = new WeakHashMap<>();

    void noteLithoReloads(ViewGroup root) {
        LithoRow row = litho.get(root);
        if (row == null) return;
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            if (!(card.source instanceof ImageView image) || card.videoId == null || !card.titleMounted
                    || card.blocked || card.waitingForImage || ShortsImageProof.of(card.thumbnail) != null) continue;
            Object content = lithoContent(card.thumbnail);
            if (content != null) row.noteReload(image, content, card.videoId);
        }
    }

    private boolean mountedLeaf(LithoTile tile) {
        Object source = tile.source.get();
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            if (source == null ? !tile.photo && tile.bounds.equals(card.image) : source == card.source) return true;
        }
        return false;
    }

    @Nullable private LithoTile findLithoTile(LithoRow row, Card card) {
        LithoTile atBounds = null;
        for (int i = 0; i < row.tiles.size(); i++) {
            LithoTile tile = row.tiles.get(i);
            if (card.source != null && tile.source.get() == card.source) return tile;
            if (tile.bounds.equals(card.image) && (card.source == null || !mountedLeaf(tile))) atBounds = tile;
        }
        return atBounds;
    }

    private static void watchLitho(ViewGroup root, Card card, Card leaf) {
        ImageView image = (ImageView) leaf.source;
        LithoImage watch = lithoImages.get(image);
        if (watch == null || watch.get() != root) {
            if (watch != null) image.removeOnAttachStateChangeListener(watch);
            watch = new LithoImage(root);
            lithoImages.put(image, watch);
            image.addOnAttachStateChangeListener(watch);
        }
        watch.changed(lithoContent(leaf.thumbnail), leaf.proof);
        watch.passive = leaf != card && (leaf.thumbnail == null || leaf.decoration
                || lithoStyle(leaf.thumbnail, leaf.proof));
        watch.observe(card);
    }

    void observeLitho(ViewGroup root) {
        LithoRow row = litho.get(root);
        if (row != null) {
            for (int i = 0; i < row.tiles.size(); i++) {
                LithoTile tile = row.tiles.get(i);
                if (tile.unmounted) continue;
                Object leaf = tile.source.get();
                if (leaf instanceof ImageView image && (!image.isAttachedToWindow() || image.getDrawable() == null)) {
                    tile.unmount();
                }
            }
        }
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            if (card.videoId == null) continue;
            if (card.source instanceof ImageView) {
                for (Card leaf = card; leaf != null; leaf = leaf.nextLayer) watchLitho(root, card, leaf);
            }
            if (card.blocked) continue;
            Object content = lithoContent(card.thumbnail);
            ShortsImageProof delivered = ShortsImageProof.of(card.thumbnail);
            if (card.waitingForImage || !card.titleMounted || (card.source != null && content == null)
                    || (delivered != null && (!delivered.current() || !card.videoId.equals(delivered.videoId)))) {
                card.previousThumbnail = true;
                continue;
            }
            if (row == null) {
                row = new LithoRow();
                litho.put(root, row);
                root.addOnAttachStateChangeListener(row);
            }
            // Visible order can change between the image callback and this bind. Neither a newly
            // inserted column nor a moving neighbor may take the physical leaf's pending evidence.
            LithoTile tile = findLithoTile(row, card);
            int generation = content == null ? 0 : generation(content);
            Mount known = content == null ? null : priorMount(row.history, content, generation);
            if (tile != null && LithoTile.matches(tile.pixels, content)) known = tile.pixels;
            // A real unmount releases the local pair, not the history of foreign generations. A
            // surviving clip cannot substitute for an ImageView that no longer contains a photo.
            if ((known != null && !card.videoId.equals(known.videoId))
                    || (tile != null && content == null && tile.photo)) {
                card.previousThumbnail = true;
                continue;
            }
            Mount reload = content == null ? null : priorMount(row.reloads, content, generation);
            if (tile != null && tile.replacement != null && LithoTile.matches(tile.replacement, content)) {
                reload = tile.replacement;
            }
            if (known == null && delivered == null && reload != null && !card.videoId.equals(reload.videoId)) {
                card.previousThumbnail = true;
                continue;
            }
            boolean fresh = tile == null;
            if (fresh) tile = new LithoTile(card);
            // Only independent delivery evidence can overrule a provisional observation, never a
            // title arriving before or after the hold. A known foreign generation was vetoed above.
            if (content != null && known == null && delivered == null
                    && (reload != null || (!fresh && card.videoId.equals(tile.id)))) {
                boolean ready = tile.acceptReplacement(card, content, generation);
                if (reload == null) row.reloads.add(tile.replacement);
                if (!ready) card.previousThumbnail = true;
            } else {
                if (content != null && known == null) {
                    known = new Mount(content, generation, card.videoId, null);
                    row.history.add(known);
                }
                tile.replacement = null;
                tile.pixels = known;
            }
            tile.unmounted = false;
            tile.proof = delivered;
            if (fresh) row.tiles.add(tile);
            else if (!card.previousThumbnail) tile.remember(card);
            if (!card.previousThumbnail) card.tile = tile;
        }
        if (row != null) {
            row.width = Math.max(row.width, cards.size());
            for (int i = row.tiles.size() - 1; row.tiles.size() > row.width && i >= 0; i--) {
                if (!mountedLeaf(row.tiles.get(i))) row.tiles.remove(i);
            }
            int excess = row.history.size() - 2 * row.width;
            if (excess > 0) row.history.subList(0, excess).clear();
            excess = row.reloads.size() - 2 * row.width;
            if (excess > 0) row.reloads.subList(0, excess).clear();
        }
    }

    private static final Map<ViewGroup, Shelf> mounted = new WeakHashMap<>();

    static boolean hadMounts(ViewGroup root) {
        Shelf shelf = mounted.get(root);
        if (shelf == null) return false;
        if (!shelf.slots.isEmpty()) return true;
        if (shelf.predecessors != null) {
            for (Slot slot : shelf.predecessors) if (slot != null) return true;
        }
        return false;
    }

    static void forgetMounts(ViewGroup root) {
        LithoRow row = litho.get(root);
        if (row != null) row.unmount();
        Shelf shelf = mounted.get(root);
        if (shelf == null) return;
        // No layer is required for the next cold bind. Keep weak pixel history: removal doesn't change
        // the identity of an old bitmap if the renderer puts that exact bitmap back later.
        for (int i = 0; i < shelf.slots.size(); i++) shelf.slots.get(i).present = false;
        shelf.slots.clear();
        shelf.members = null;
        shelf.renderer = null;
        shelf.binding = null;
        shelf.predecessors = null;
        shelf.styles = null;
    }

    private boolean coveredLeaf(@Nullable Object source) {
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            if (card.overlapping && card.source == source) return true;
        }
        return false;
    }

    void observeThumbnails(ViewGroup root, NativeFeedCard.ShortsBinding binding) {
        if (model == null || !binding.current()) return;
        Shelf shelf = mounted.computeIfAbsent(root, key -> new Shelf());
        List<Mount> history = shelf.history;
        boolean keyedCell = model.size() == 1 && model.get(0).keyedCell();
        // Observation-only passes replace slots across the whole row, not just the painted column.
        // Count the current binding's vetoes before reserve() marks predecessors absent. Only reuse of
        // the exact same watched slot below can discharge its veto without a publishing layout.
        int vetoes = 0;
        if (!captureText && shelf.binding == binding) {
            for (int i = 0; i < shelf.slots.size(); i++) {
                Slot slot = shelf.slots.get(i);
                if (slot.present && slot.vetoed) vetoes++;
            }
        }
        if (shelf.predecessors != null || (!keyedCell && !cards.isEmpty())) shelf.reserve(model.size());
        // Remove the reserved entries from the transient matching pool. Geometry-only matches must
        // not consume another column's evidence before its actual leaf is visited.
        for (int i = shelf.slots.size() - 1; i >= 0; i--) {
            Slot slot = shelf.slots.get(i);
            if (shelf.reserved(slot) || (shelf.binding != binding && !slot.present)) shelf.slots.remove(i);
            else {
                slot.previouslyPresent = slot.present;
                slot.present = false;
            }
        }
        shelf.binding = binding;
        shelf.styles = styles;
        if (!keyedCell) shelf.renderer = null;
        if (keyedCell) {
            if (shelf.members == null) shelf.members = new SearchMembers();
            String id = model.get(0).id();
            shelf.members.bind(id, binding.needsPredecessor(0, id), binding.columnRevision(0));
        }
        int remaining = shelf.slots.size();
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            // Do not label an ambiguous generation by list order. A moved unit can still belong to its
            // original column, even though its bounds and the visible text now match another Short.
            String id = card.overlapping ? null : cards.size() == model.size() ? model.get(i).id() : card.videoId;
            int column = -1;
            if (!keyedCell && id != null) column = cards.size() == model.size() ? i : uniqueColumn(model, id);
            // Never consume a slot just appended for a neighbor, even when the row is being repositioned.
            boolean obscuredColumn = !keyedCell && card.overlapping;
            Slot previous = keyedCell ? null : shelf.leaf(card.source);
            int match = -1;
            for (int j = 0; previous == null && j < remaining; j++) {
                Slot slot = shelf.slots.get(j);
                if (slot.source.get() == card.source && (obscuredColumn || (column >= 0 && slot.column == column)
                        || slot.matches(card.source, card.thumbnail))) {
                    match = j;
                    break;
                }
                // A newly mounted blocker must not consume the covered leaf's slot, even if it is
                // visited first and shares the same parent and rectangle.
                if (obscuredColumn) continue;
                if (slot.image.equals(card.image)
                        || (match < 0 && slot.image.contains(card.image.centerX(), card.image.centerY()))) {
                    if (!keyedCell && slot.confirmedRevision != 0 && coveredLeaf(slot.source.get())) continue;
                    match = j;
                }
            }
            if (match >= 0) {
                previous = shelf.slots.remove(match);
                remaining--;
            } else if (previous == null && column >= 0) {
                Slot saved = shelf.predecessors[column];
                if (saved != null && !saved.present && !coveredLeaf(saved.source.get())
                        && saved.image.contains(card.image.centerX(), card.image.centerY())) previous = saved;
            }
            // Only this very leaf's confirmed physical column survives an overlap. Its new pixels can
            // count as a predecessor, but never authorize drawing or fetching while still obstructed.
            if (obscuredColumn && previous != null && previous.confirmedRevision != 0
                    && previous.column >= 0 && previous.column < model.size()) {
                column = previous.column;
                id = model.get(column).id();
            }
            Mount mount;
            Mount second = null;
            long revision = 0;
            boolean provisional = false;
            SearchMembers members = keyedCell ? shelf.members : null;
            // A split renderer still has two identifiable roles. Track changes under their own video
            // while split; the missing companion below prevents publication until full realignment.
            Role role = shelf.renderer == null ? null : shelf.renderer.role(card);
            if (role == null && shelf.renderer != null && card.companion == null
                    && (cards.size() == 1 || card.remounted) && searchLayer(card)) {
                // An unlinked role may be replaced before its companion arrives. Record that one
                // generation under its actual binding; never treat a provisional owner as a pair.
                role = shelf.renderer.replacement(root, card);
                card.remounted = role != null;
            }
            boolean candidate = card.companion != null || card.remounted
                    || (shelf.renderer == null ? cards.size() == 1 : role != null);
            if (card.proof != null && (!keyedCell || (cards.size() == 1 && card.companion == null
                    && !card.overlapping && (shelf.renderer == null || styles != null)))) {
                // Successful delivery owns these pixels, even if it beats its model to the view. Never
                // let a sampled destination enter the unproven history under the outgoing column ID.
                if (!keyedCell && cards.size() != model.size() && !card.overlapping) {
                    if (card.proof.videoId != null) {
                        int delivered = uniqueColumn(model, card.proof.videoId);
                        if (delivered >= 0) {
                            column = delivered;
                            id = model.get(column).id();
                            // A lingering neighbor title vetoes publication, not the delivered owner.
                            if (card.videoId != null && !id.equals(card.videoId)) card.blocked = true;
                        }
                    }
                    if (previous != null && previous.column >= 0 && previous.column != column) {
                        column = -1;
                        id = null;
                    }
                }
                if (column >= 0) revision = binding.columnRevision(column);
                mount = previous != null && previous.proof == card.proof
                        && previous.matches(card.source, card.thumbnail) ? previous.mount
                        : new Mount(card.thumbnail, generation(card.thumbnail), card.proof.videoId, null);
                provisional = column >= 0 && !card.titleMounted && !card.overlapping
                        && cards.size() != model.size() && card.allows(id) && binding.hasTitle(id);
            } else if (members != null && candidate && searchLayer(card)
                    && (card.companion != null || card.remounted || role != null || uniqueRole(shelf, card))) {
                id = model.get(0).id();
                // Equal bounds identify the tile, not which member's predecessor was seen. Even a fresh
                // lower image cannot vouch for an upper image that first appears after the model changed.
                members.requirePair |= card.companion != null;
                mount = members.observeMember(history, card, id, model, card.remounted);
                if (card.companion != null) {
                    second = members.observeMember(history, card.companion, id, model, card.remounted);
                }
                card.previousThumbnail = mount == null || !mount.accepts(id, model)
                        || (members.requirePair && (second == null || !second.accepts(id, model)))
                        || card.overlapping;
            } else {
                if (shelf.renderer != null || card.ambiguousRole) {
                    // A blocker (including two leaves competing for one role) has geometry but no
                    // authority over the member's history. Reuse its observation until its pixels change.
                    Object content = card.pixels();
                    if (previous != null && previous.matches(card.source, card.thumbnail)) mount = previous.mount;
                    else mount = content == null ? null : new Mount(content, generation(content), null, null);
                } else {
                    // One surviving cell can briefly show its neighbor's old title. Do not move its
                    // evidence to that column on the strength of partial text alone.
                    if (!keyedCell && cards.size() != model.size() && previous != null
                            && previous.column >= 0 && previous.column != column) {
                        column = -1;
                        id = null;
                    }
                    // A partial titleless row cannot be numbered by discovery order. Its exact
                    // unmoved leaf can still establish a new generation for its proven column.
                    boolean titleless = !keyedCell && !card.overlapping && card.videoId == null
                            && cards.size() != model.size() && previous != null && previous.confirmedRevision != 0
                            && previous.column >= 0 && previous.column < model.size()
                            && previous.source.get() == card.source && previous.image.equals(card.image);
                    if (titleless) column = previous.column;
                    if (column >= 0) revision = binding.columnRevision(column);
                    boolean baseline = previous != null
                            && (column < 0 ? keyedCell : previous.baseline(column, revision));
                    boolean ambiguous = !baseline && binding.needsPredecessor(column, id);
                    Object content = card.pixels();
                    mount = null;
                    if (content != null) {
                        int generation = generation(content);
                        mount = priorMount(history, content, generation);
                        if (mount == null && previous != null && previous.mount.content.get() == content
                                && previous.mount.generation == generation) mount = previous.mount;
                        if (mount == null) {
                            provisional = titleless && !ambiguous;
                            mount = new Mount(content, generation, ambiguous ? null : id,
                                    ambiguous || provisional ? null : model);
                            history.add(mount);
                        } else if (previous != null && previous.mount == mount && previous.column == column
                                && previous.source.get() == card.source && revision != 0
                                && previous.provisionalRevision == revision) {
                            // Only the same accepted column revision can resolve this provisional image.
                            // Neighbor changes do not matter. A skipped worker or retained A cannot claim it.
                            if (!card.overlapping && !card.blocked && id != null && id.equals(card.videoId)
                                    && (card.titleMounted || !binding.hasTitle(id))) mount.videoId = id;
                            else provisional = true;
                        }
                    }
                }
                // A temporary placeholder or a change of drawable type is not proof that the second
                // layer of a recycled search tile has also changed.
                card.previousThumbnail = card.ambiguousRole || mount == null || !mount.accepts(id, model)
                        || (members != null && members.missingMember());
            }
            // No heuristic (including a previously observed pair) can overrule contradictory delivery evidence.
            String accepted = keyedCell ? model.get(0).id() : id;
            card.previousThumbnail |= !card.allows(accepted)
                    || (card.companion != null && !card.companion.allows(accepted));
            if (mount != null) {
                card.slot = previous != null && (column < 0 || previous.column == column)
                        && previous.represents(card, mount, second) ? previous : new Slot(card, mount, second);
                if (column >= 0) {
                    if (!card.previousThumbnail && card.slot.provisionalRevision != 0) confirmedMount = true;
                    card.slot.recordColumn(previous, column, revision, !card.previousThumbnail);
                    card.slot.provisionalRevision = provisional ? revision : 0;
                    if (provisional) card.slot.pendingUnits = card.slot.unitCount(root);
                    shelf.remember(card.slot, previous, !card.previousThumbnail);
                    card.previousThumbnail |= card.overlapping;
                }
                if (!card.previousThumbnail && (!card.slot.previouslyPresent || card.slot.overlapping
                        || card.slot.ambiguousRole)) {
                    confirmedMount = true;
                }
                if (second != null) {
                    if (shelf.renderer == null || card.remounted) shelf.renderer = new RendererPair(card);
                    card.slot.renderer = shelf.renderer;
                    shelf.renderer.role(card.companion).leaf = card.slot.companion.source;
                }
                if (role != null && (card.companion == null || !card.remounted)) {
                    if (card.remounted && role.owner.get() != ((NativeFeedCard.Unit) card.source).rvxOwner()) {
                        role.owner = members.member(role.type).owner;
                        role.provisional = true;
                    }
                    role.leaf = card.slot.source;
                }
                if (keyedCell && shelf.renderer == null && searchLayer(card)) {
                    if (candidate && !card.ambiguousRole) {
                        members.member(card.thumbnail.getClass()).leaf = card.slot.source;
                    }
                    card.slot.independent = previous != null && previous.source.get() == card.source
                            && (previous.independent || !previous.image.equals(card.image));
                    for (int j = 0; j < cards.size(); j++) {
                        Card other = cards.get(j);
                        if (other != card && !other.ambiguousRole && !card.ambiguousRole
                                && searchLayer(other) && !other.image.equals(card.image)) {
                            card.slot.independent = true;
                            break;
                        }
                    }
                }
                if (keyedCell && shelf.renderer != null && card.companion == null
                        && (role == null || role.provisional)) {
                    card.slot.independent = card.separateColumn || (previous != null && previous.independent
                            && previous.source.get() == card.source);
                }
                if (vetoes > 0 && card.slot.previouslyPresent && card.slot.vetoed && card.blocked
                        && !card.overlapping && !card.slot.changedText(root, null)) vetoes--;
                card.slot.retiringOwner = card.retiringOwner;
                card.slot.styles = styles;
                card.slot.stylesChanged = false;
                card.slot.ambiguousRole = card.ambiguousRole;
                card.slot.overlapping = card.overlapping;
                card.slot.present = true;
                shelf.slots.add(card.slot);
            } else if (previous != null) {
                shelf.slots.add(previous);
            }
        }
        lostTextWatch = vetoes != 0;
        int width = shelf.predecessors == null ? model.size() : shelf.predecessors.length;
        int limit = Math.max(width, cards.size());
        if (shelf.slots.size() > limit) shelf.slots.subList(0, shelf.slots.size() - limit).clear();
        int generations = 2 * (shelf.members == null ? limit : Math.max(2, limit));
        if (history.size() > generations) history.subList(0, history.size() - generations).clear();
    }

    static boolean hasNativeHosts() {
        return !mounted.isEmpty();
    }

    @Nullable
    static NativeFeedCard.ShortsBinding changedText(ViewGroup root, @Nullable NativeFeedCard.Text text) {
        Shelf shelf = mounted.get(root);
        if (shelf == null || shelf.binding == null || !shelf.binding.current()) return null;
        for (int i = 0; i < shelf.slots.size(); i++) {
            Slot slot = shelf.slots.get(i);
            if (slot.present && (text != null || slot.vetoed) && slot.changedText(root, text)) {
                return shelf.binding;
            }
        }
        return null;
    }

    // A delayed processor-only delivery can remove the final blocker without another thumbnail paint.
    static boolean styleArrived(ViewGroup root, NativeFeedCard.ShortsBinding binding, NativeFeedCard.Image photo) {
        Shelf shelf = mounted.get(root);
        if (shelf == null || shelf.binding != binding) return false;
        Drawable d = photo.rvxDrawable();
        if (d == null) return false;
        for (Style style = shelf.styles; style != null; style = style.next) {
            if (style.get() == d && style.proof.current() && positioned(root, photo, style.bounds, false)) return false;
        }
        return styling(d) && linked(root, photo);
    }

    /** Only skip a paint if this exact unit and generation were observed under the current model. */
    static boolean observed(ViewGroup root, NativeFeedCard.ShortsBinding binding, NativeFeedCard.Image photo) {
        Shelf shelf = mounted.get(root);
        if (shelf == null || shelf.binding != binding) return false;
        Drawable thumbnail = photo.rvxDrawable();
        if (thumbnail == null || decoration(thumbnail)) return true;
        if (styling(thumbnail)) return true;
        for (int i = 0; i < shelf.slots.size(); i++) {
            Slot slot = shelf.slots.get(i);
            if (!slot.present) continue;
            if (slot.companion != null && (slot.source.get() == photo || slot.companion.source.get() == photo)) {
                if (!slot.isMounted(root)) return false;
                if (!slot.overlapping) {
                    // A new blocker may not have received its own first paint yet.
                    return !slot.obscured(root, 0, 0, root.getResources().getDisplayMetrics().density);
                }
            } else {
                if (!slot.samePixels(thumbnail) || !positioned(root, photo, slot.image, false)) continue;
                if (slot.source.get() != photo && !slot.isMounted(root)) continue;
                if (slot.ambiguityCleared(root, shelf)) return false;
                if (slot.provisionalRevision != 0 && slot.pendingUnits != slot.unitCount(root)) return false;
                if (slot.companion == null && !slot.independent && shelf.renderer != null
                        && shelf.renderer.partnerReturned(root, photo, slot.image)) return false;
                if (!slot.overlapping) {
                    // The original member may be the only one to paint when another layer arrives.
                    return shelf.members == null || slot.companion != null
                            || !slot.obscured(root, 0, 0, root.getResources().getDisplayMetrics().density);
                }
            }
            // Every recorded obstruction must still be the same mounted generation at the same bounds.
            // A companion is part of the slot, never a blocker. One remaining overlap cannot vouch for
            // another that moved, disappeared or changed. A stable set requires no new layout or post.
            boolean blocked = false;
            for (int j = 0; j < shelf.slots.size(); j++) {
                Slot other = shelf.slots.get(j);
                if (other == slot || !other.present || !Rect.intersects(slot.image, other.image)) continue;
                if (!other.isMounted(root) || other.ambiguityCleared(root, shelf)) return false;
                blocked = true;
            }
            return blocked;
        }
        return false;
    }

    @Nullable
    private static Object imageContent(@Nullable Drawable image) {
        if (image == null) return null;
        // A transition's last layer is its destination. Don't use a new wrapper around an old bitmap as proof.
        for (int depth = 0; depth < 8; depth++) {
            Drawable next;
            if (image instanceof DrawableWrapper wrapper) {
                next = wrapper.getDrawable();
            } else if (image instanceof LayerDrawable layers && layers.getNumberOfLayers() > 0) {
                next = layers.getDrawable(layers.getNumberOfLayers() - 1);
            } else {
                next = image.getCurrent();
            }
            if (next == null) return null;
            if (next == image) break;
            image = next;
        }

        if (image instanceof BitmapDrawable drawable) {
            Bitmap bitmap = drawable.getBitmap();
            return bitmap == null || bitmap.isRecycled() ? null : bitmap;
        }
        return image;
    }

    private static int generation(Object content) {
        if (content instanceof Bitmap bitmap) return bitmap.getGenerationId();
        if (content instanceof ColorDrawable color) return color.getColor();
        return 0;
    }

    // A partial row's visual index cannot identify a physical column. Only a unique model match can.
    private static int uniqueColumn(List<ShortsElements.Item> model, String id) {
        int column = -1;
        for (int i = 0; i < model.size(); i++) {
            if (!model.get(i).id().equals(id)) continue;
            if (column >= 0) return -1;
            column = i;
        }
        return column;
    }

    @Nullable
    private static Mount priorMount(List<Mount> history, Object content, int generation) {
        for (int i = history.size() - 1; i >= 0; i--) {
            Mount previous = history.get(i);
            Object seen = previous.content.get();
            if (seen == null || (seen == content && previous.generation != generation)) {
                history.remove(i);
            } else if (seen == content) {
                // A rejected B must not claim A's unchanged pixels when C replaces B.
                if (i != history.size() - 1) history.add(history.remove(i));
                return previous;
            }
        }
        return null;
    }

    final List<Card> cards = new ArrayList<>(2);
    private final float density;
    private final ShortsElements elements;
    @Nullable private final List<ShortsElements.Item> model;
    private final boolean rtl;
    private final boolean captureText;
    @Nullable private Style styles;
    private int unplaced;
    // Only retained by this layout pass. Persistent image watches use a weak marker reference.
    @Nullable private View textHost;
    private int textIndex;
    boolean confirmedMount;
    boolean lostTextWatch;

    ShortsCardLayout(ViewGroup root, ShortsElements elements, @Nullable List<ShortsElements.Item> model,
                     @Nullable NativeFeedCard.ShortsBinding binding) {
        this(root, elements, model, binding, model == null);
    }

    ShortsCardLayout(ViewGroup root, ShortsElements elements, @Nullable List<ShortsElements.Item> model,
                     @Nullable NativeFeedCard.ShortsBinding binding, boolean publishing) {
        captureText = publishing && binding != null;
        this.elements = elements;
        this.model = model;
        density = root.getResources().getDisplayMetrics().density;
        rtl = root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        visit(root, 0, 0, false);
        for (int i = cards.size() - 1; i >= 0; i--) {
            Card card = cards.get(i);
            if (card.decoration && card.nextLayer == null) cards.remove(i);
            else if (model == null && card.source instanceof ImageView) cards.set(i, selectLithoPhoto(card));
        }
        if (cards.isEmpty()) return;
        if (cards.size() >= 2 && model != null && model.size() == 1 && model.get(0).keyedCell()) {
            groupSearch(root, binding);
        }
        if (cards.size() > 1) {
            cards.sort((a, b) -> rtl ? b.image.left - a.image.left : a.image.left - b.image.left);
        }
        // The native caller has already resolved this processor's model.
        // The inline layout hook can only revoke an old owner. Leave queued model work for the
        // posted publishing pass rather than running element analyses during ComponentHost.onLayout.
        if (model == null && publishing) FeedVideoCardsPatch.awaitElementAnalyses();
        visit(root, 0, 0, true);
        if (model == null) {
            for (int i = 0; i < cards.size(); i++) {
                Card card = cards.get(i);
                if (card.titleMounted || card.blocked || card.videoId == null || card.visibleTitle == null) continue;
                if (!elements.matchesLabeledTitle(card.videoId, card.visibleTitle)) {
                    // Nested hosts can expose unrelated lower metadata before the actual title. A
                    // different recognized title is a veto, never metadata to discard for a label.
                    if (card.alternateTitle == null || elements.ambiguousTitle(card.visibleTitle)
                            || !elements.ambiguousTitle(card.alternateTitle) || card.proof == null
                            || !card.proof.current() || !card.videoId.equals(card.proof.videoId)
                            || !elements.matchesLabeledTitle(card.videoId, card.alternateTitle)) continue;
                    card.visibleTitle = card.alternateTitle;
                }
                // Only a matched label can have supplied this ID. The mounted text still owns the
                // vertical space and must corroborate that label, even if it isn't globally unique.
                card.titleMounted = true;
                if (card.titleTop == card.image.bottom) reserveTitle(card);
            }
        }
        // A flat Litho host has no individual title bounds. Never shift a partial row onto the wrong columns.
        if (unplaced != 0 && unplaced != cards.size()) {
            for (Card card : cards) card.blocked = true;
        }
    }

    // RenderNext's keyed search cell paints two different custom drawables in separate layers at the
    // exact same bounds. This is not a rule for general shelves, sibling units or arbitrary bitmaps.
    @SuppressWarnings("deprecation")
    private static boolean searchLayer(Card card) {
        Drawable d = card.thumbnail;
        return card.source instanceof NativeFeedCard.Unit unit && unit.rvxOwner() instanceof NativeFeedCard.Unit
                && d != null && !(d instanceof BitmapDrawable || d instanceof ColorDrawable
                || d instanceof GradientDrawable || d instanceof LayerDrawable || d instanceof DrawableWrapper
                || d instanceof Animatable || d instanceof VectorDrawable)
                && d.getOpacity() == PixelFormat.OPAQUE && imageContent(d) == d;
    }

    // Resolve exactly one pair, regardless of the position or number of unrelated blockers. If several
    // cold pairs are possible, wait for an unambiguous view rather than choosing by list order.
    private void groupSearch(ViewGroup root, @Nullable NativeFeedCard.ShortsBinding binding) {
        Shelf shelf = mounted.get(root);
        RendererPair renderer = shelf == null ? null : shelf.renderer;
        if (renderer == null) {
            for (int i = 0; i < cards.size(); i++) {
                Card card = cards.get(i);
                if (searchLayer(card)) uniqueRole(shelf, card);
            }
        }
        Card tile = null;
        Card partner = null;
        boolean remounted = false;
        for (int i = 0; i < cards.size(); i++) {
            Card a = cards.get(i);
            if (!searchLayer(a)) continue;
            for (int j = i + 1; j < cards.size(); j++) {
                Card b = cards.get(j);
                boolean aligned = a.image.equals(b.image);
                if (!aligned && (renderer == null || cards.size() != 2)) continue;
                if (!searchLayer(b) || a.thumbnail.getClass() == b.thumbnail.getClass()) continue;
                Object ownerA = ((NativeFeedCard.Unit) a.source).rvxOwner();
                Object ownerB = ((NativeFeedCard.Unit) b.source).rvxOwner();
                if (ownerA == ownerB) continue;
                boolean replacement = renderer != null && !renderer.matches(a, b);
                if (renderer != null) {
                    if (binding == null || !binding.current()) continue;
                    if (replacement) {
                        if (!renderer.canRemount(root, a, b)) continue;
                        // New owners first seen in separate columns are not a pair in transit. A
                        // previously confirmed pair can move together without retaining its old bounds.
                        if (!Rect.intersects(a.image, b.image) || independent(shelf, a, false)
                                || independent(shelf, b, false)) {
                            a.separateColumn = b.separateColumn = true;
                            continue;
                        }
                        if (!aligned) {
                            // Observe both generations during a split, including the first untrusted
                            // generation. Do not create a composite or start a dwell until realignment.
                            a.remounted = b.remounted = true;
                            continue;
                        }
                    } else if (!aligned) continue;
                } else if (a.ambiguousRole || b.ambiguousRole
                        || independent(shelf, a, true) || independent(shelf, b, true)) continue;
                if (tile != null) return;
                tile = a;
                partner = b;
                remounted = replacement;
            }
        }
        if (tile == null) return;
        tile.remounted = remounted;
        tile.companion = partner;
        cards.remove(partner);
        tile.overlapping = false;
        for (int i = 0; i < cards.size(); i++) {
            Card other = cards.get(i);
            if (other != tile && Rect.intersects(tile.image, other.image)) {
                tile.overlapping = true;
                break;
            }
        }
    }

    private static boolean uniqueRole(@Nullable Shelf shelf, Card card) {
        Object parent = ((NativeFeedCard.Unit) card.source).rvxOwner();
        Class<?> type = card.thumbnail.getClass();
        Object previous = shelf == null || shelf.members == null ? null : shelf.members.previous(parent, type);
        card.ambiguousRole = Role.unique(parent, type, previous) != card.source;
        return !card.ambiguousRole;
    }

    private static boolean independent(@Nullable Shelf shelf, Card card, boolean cold) {
        if (shelf == null) return false;
        for (Slot slot : shelf.slots) {
            if (slot.companion == null && (slot.independent || (cold && !slot.image.equals(card.image)))
                    && (slot.source.get() == card.source || slot.samePixels(card.thumbnail))) return true;
        }
        return false;
    }

    // A translucent color or gradient is a visual treatment, not another video. Translucent bitmap
    // drawables and unknown wrappers can still carry real thumbnails, so opacity alone never qualifies.
    @SuppressWarnings("deprecation")
    private static boolean decoration(Drawable drawable) {
        return (drawable instanceof ColorDrawable || drawable instanceof GradientDrawable)
                && drawable.getOpacity() != PixelFormat.OPAQUE;
    }

    // A grid cell stacks a placeholder, a processed photo and a one-pixel alpha mask. A mask
    // has no color channel. Neither an arbitrary small bitmap nor an opaque sibling is decoration.
    private static boolean lithoStyle(Drawable thumbnail, @Nullable ShortsImageProof proof) {
        if (proof != null && proof.styling()) return true;
        Bitmap bitmap = thumbnail instanceof BitmapDrawable plain ? plain.getBitmap()
                : thumbnail instanceof ShortsImageProof.Pixels shader ? shader.rvxBitmap() : null;
        return bitmap != null && !bitmap.isRecycled() && bitmap.getConfig() == Bitmap.Config.ALPHA_8
                && bitmap.getWidth() == 1 && bitmap.getHeight() == 1;
    }

    private static Card selectLithoPhoto(Card first) {
        Card selected = null;
        Card previous = null;
        Card beforeSelected = null;
        boolean conflict = false;
        for (Card leaf = first; leaf != null; previous = leaf, leaf = leaf.nextLayer) {
            if (leaf.thumbnail == null) continue;
            leaf.proof = ShortsImageProof.of(leaf.thumbnail);
            if (leaf.decoration || lithoStyle(leaf.thumbnail, leaf.proof)) continue;
            if (selected == null) {
                selected = leaf;
                beforeSelected = previous;
            } else if (selected.proof == null || !selected.proof.current() || leaf.proof == null
                    || !leaf.proof.current() || !selected.proof.videoId.equals(leaf.proof.videoId)) {
                // Even a matching delivery cannot prove which photo is visible through an unknown peer.
                conflict = true;
            }
        }
        if (selected == null) {
            first.waitingForImage = true;
            return first;
        }
        if (beforeSelected != null) {
            beforeSelected.nextLayer = selected.nextLayer;
            selected.nextLayer = first;
        }
        selected.blocked = conflict;
        return selected;
    }

    private static boolean styling(Drawable drawable) {
        ShortsImageProof proof = ShortsImageProof.of(drawable);
        return proof != null && proof.styling();
    }

    private static boolean portrait(int width, int height, float density) {
        return width >= 72 * density && portraitAspect(width, height);
    }

    private static boolean portraitAspect(int width, int height) {
        return height >= width * 1.15f && height <= width * 2.3f;
    }

    private void image(int left, int top, int width, int height, @Nullable Drawable thumbnail,
                       @Nullable Object source) {
        if (model != null && thumbnail == null) return;
        if (!portrait(width, height, density)) return;
        Rect bounds = new Rect(left, top, left + width, top + height);
        Card card = new Card(bounds, thumbnail, source);
        if (model != null) {
            card.proof = ShortsImageProof.of(thumbnail);
            if (card.proof != null && card.proof.styling()) {
                styles = new Style(card, styles);
                return;
            }
        }
        card.decoration = thumbnail != null && decoration(thumbnail);
        for (int i = 0; i < cards.size(); i++) {
            Card prior = cards.get(i);
            if (!Rect.intersects(prior.image, bounds)) continue;
            if (model == null && source instanceof ImageView && prior.image.equals(bounds)) {
                if (prior.source == null) {
                    cards.set(i, card);
                    return;
                }
                if (prior.source instanceof ImageView) {
                    card.nextLayer = prior.nextLayer;
                    prior.nextLayer = card;
                    return;
                }
            }
            if (prior.decoration || card.decoration) continue;
            if (model == null) {
                if (!prior.image.contains(bounds.centerX(), bounds.centerY())) continue;
                // A Litho clip may wrap another clip plus the actual thumbnail. Prefer its image bounds.
                if (prior.source == null && prior.image.contains(bounds)) cards.set(i, card);
                return;
            }
            if (prior.source == source) return;
            if (prior.image.equals(bounds)) {
                Object pixels = card.pixels();
                if (pixels != null && pixels == prior.pixels() && prior.proof == card.proof) return;
            }
            // Even a small overlap can cover the trailing badge. Membership does not prove visibility.
            prior.overlapping = card.overlapping = true;
        }
        cards.add(card);
    }

    private void text(@Nullable CharSequence value, int left, int top, int width, int height, boolean label) {
        text(value, left, top, width, height, label, null);
    }

    private void text(@Nullable CharSequence value, int left, int top, int width, int height, boolean label,
                      @Nullable NativeFeedCard.Text source) {
        if (value == null || value.length() == 0) return;
        // Only Litho has to infer ownership globally. Native paint units may still belong to the old row.
        String id = model == null ? elements.match(value) : null;
        boolean clock = !label && clock(value);
        // Aggregate hosts expose one text item per tile, without individual bounds. Preserve only
        // recognized title candidates; unrelated row headings must never shift the column indices.
        boolean shared = model == null && !label && id == null
                && (clock || width > cards.get(0).image.width() * 1.4f) && elements.ambiguousTitle(value);
        int center = left + width / 2;
        for (int index = 0; index < cards.size(); index++) {
            Card card = cards.get(index);
            Rect image = card.image;
            if (top >= image.bottom + density * 24 || top + height <= image.top) continue;
            if (width > image.width() * 1.4f && cards.size() > 1) {
                if (model == null && clock && id == null && !shared) card.blocked = true;
                continue;
            }
            if (center < image.left || center >= image.right) continue;
            if (model != null) id = ShortsElements.match(model, value, index, cards.size(), label);
            // A Short can itself be called "1:23". A compact timer at the image edge, even one matching
            // another card's title, is not the title of this column.
            boolean compact = compact(image, width, height, density);
            boolean atEnd = rtl ? left <= image.left + 16 * density : left + width >= image.right - 16 * density;
            if (clock && ((id == null && (compact || (model == null && !shared)))
                    || (compact && atEnd && top < image.bottom))) {
                card.blocked = true;
                if (source != null) {
                    card.labels = new TextGuard(card.labels, source, value, atEnd && top < image.bottom,
                            left, top, width, height);
                }
                return;
            }
            if (id != null) {
                if (source != null) {
                    card.labels = new TextGuard(card.labels, source, value, false, left, top, width, height);
                }
                identify(card, id, label);
            }
            if (model == null && !label && (id != null || top >= image.centerY() || height >= image.height() / 2)) {
                if (id != null || card.visibleTitle == null) card.visibleTitle = value;
                else if (!card.titleMounted && top < image.bottom && card.alternateTitle == null) {
                    card.alternateTitle = value;
                }
            }
            if (!label && top >= image.centerY()) {
                card.titleTop = Math.min(card.titleTop, top);
            } else if (!label && id != null && height >= image.height() / 2) {
                reserveTitle(card);
            }
            return;
        }
        if (!label && !cards.isEmpty() && width > cards.get(0).image.width() * 1.4f) {
            if (model != null) id = ShortsElements.match(model, value, unplaced, cards.size(), false);
            if (id == null && !shared) return;
            if (unplaced < cards.size()) {
                Card card = cards.get(unplaced);
                if (source != null) {
                    card.labels = new TextGuard(card.labels, source, value, false, left, top, width, height);
                }
                if (id != null) identify(card, id, false);
                reserveTitle(card);
                if (model == null) card.visibleTitle = value;
            }
            unplaced++;
        }
    }

    private void identify(Card card, String id, boolean label) {
        card.identify(id);
        if (model == null && label) card.labelMarker = textHost;
        if (model == null && (!label || !card.titleMounted)) {
            card.marker = textHost;
            card.markerIndex = label ? -2 : textIndex;
        }
        if (!label) card.titleMounted = true;
    }

    private void reserveTitle(Card card) {
        card.titleTop = Math.min(card.titleTop, card.image.bottom - Math.round(64 * density));
    }

    private void visit(View view, int x, int y, boolean labels) {
        int width = view.getWidth();
        int height = view.getHeight();
        if (view instanceof NativeFeedCard.Owner owner) inspect(owner, x, y, width, height, labels);
        if (!labels) {
            if (view instanceof ImageView photo) image(x, y, width, height, photo.getDrawable(), photo);
            else if (model == null && view.getClipToOutline()) image(x, y, width, height, null, null);
        }
        if (labels) {
            textHost = view;
            textIndex = -1;
            text(view.getContentDescription(), x, y, width, height, true);
            if (view instanceof TextView text) text(text.getText(), x, y, width, height, false);
            if (view instanceof ComponentHost host) {
                TextContent content = host.getTextContent();
                if (content != null) {
                    textIndex = 0;
                    for (CharSequence value : content.getTextItems()) {
                        text(value, x, y, width, height, false);
                        textIndex++;
                    }
                }
            }
            textHost = null;
        }
        if (!(view instanceof ViewGroup group)) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            // Each item of a horizontal list has its own root, which moves with the thumbnail.
            if (child.getVisibility() != View.VISIBLE
                    || (child instanceof ViewGroup && FeedVideoCardsPatch.isHorizontalList(child))) continue;
            visit(child, x + child.getLeft() - group.getScrollX(), y + child.getTop() - group.getScrollY(), labels);
        }
    }

    private void inspect(NativeFeedCard.Owner owner, int x, int y, int width, int height, boolean labels) {
        List<?> units = owner.rvxUnits();
        if (units != null) {
            for (int i = 0; i < units.size(); i++) {
                Object item = units.get(i);
                if (item instanceof NativeFeedCard.Owner layer) inspect(layer, x, y, width, height, labels);
                else measure(item, x, y, width, height, labels);
            }
        }
        if (owner instanceof NativeFeedCard.Single single) {
            measure(single.rvxSingle(), x, y, width, height, labels);
        }
    }

    private void measure(Object item, int x, int y, int width, int height, boolean labels) {
        if (!(item instanceof NativeFeedCard.Unit unit)) return;
        Rect bounds = unit.rvxBounds();
        if (bounds != null) {
            x += bounds.left;
            y += bounds.top;
            width = bounds.width();
            height = bounds.height();
        }
        if (!labels && item instanceof NativeFeedCard.Image photo) {
            image(x, y, width, height, photo.rvxDrawable(), photo);
        }
        if (labels && item instanceof NativeFeedCard.Text text) {
            text(text.rvxText(), x, y, width, height, false, captureText ? text : null);
        }
    }
}
