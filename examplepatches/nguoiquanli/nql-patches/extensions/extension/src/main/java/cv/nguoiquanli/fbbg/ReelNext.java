// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;

/** Uses the pager's own accessibility scroll action for notification commands. */
final class ReelNext {
  private final Playback playback;

  ReelNext(Playback playback) {
    this.playback = playback;
  }

  ViewGroup pager() {
    return pagerFor(playback.player);
  }

  ViewGroup pagerFor(Object player) {
    Playback.Candidate c = playback.candidates.get(player);
    ViewGroup list = gesturePager(player);
    if (list == null) return null;
    if (isReel(c) || fullFeedBinding(c, list)) return list;
    if (PlaybackPolicy.preview(c.origin)) return null;
    // The origin may change after recycling the first player. Keep the
    // same verified viewer while a confirmed page remains in that list.
    if (list == historyPager.get() && Objects.equals(historyCurrent, playback.id)
        && centered(c, list)) return list;
    View page = pageIn(c, list);
    View root = list.getRootView();
    return page != null && PlaybackPolicy.feedPage(c.origin, page.getHeight(), list.getHeight(),
        root.getHeight(), list.getWidth(), root.getWidth())
        && (list.canScrollVertically(1) || list.canScrollVertically(-1)) ? list : null;
  }

  private boolean fullFeedBinding(Playback.Candidate c, ViewGroup list) {
    if (c == null || list == null || !centered(c, list)) return false;
    View video = c.view.get(), page = pageIn(c, list), root = list.getRootView();
    return video != null && page != null && video.isAttachedToWindow()
        && PlaybackPolicy.fullFeedBinding(c.origin, video.getWidth(), video.getHeight(),
            page.getHeight(), list.getHeight(), root.getHeight(), list.getWidth(), root.getWidth())
        && (list == pendingPager || list == historyPager.get()
            || list.canScrollVertically(1) || list.canScrollVertically(-1));
  }

  boolean fullFeedViewer(Object target) {
    return fullFeedBinding(playback.candidates.get(target), gesturePager(target));
  }

  boolean nativeReelGesture() {
    return isReel(playback.candidates.get(playback.player)) && gesturePager(playback.player) != null;
  }

  private int pageStep(ViewGroup list, int direction) {
    Playback.Candidate current = playback.candidates.get(playback.player);
    View page = pageIn(current, list);
    int height = list.getHeight();
    boolean fromFeed = historyFeed && historyPager.get() == list
        && Objects.equals(historyCurrent, playback.id);
    if (page == null || (isReel(current) && !fromFeed) || page.getHeight() < height * .9
        || page.getHeight() > height * 1.1) return direction * height;
    int adjacent = height / 2;
    int best = Integer.MAX_VALUE;
    for (int i = 0; i < list.getChildCount(); i++) {
      View child = list.getChildAt(i);
      if (child == page || child.getHeight() < height * .9) continue;
      int center = child.getTop() + child.getHeight() / 2;
      int distance = direction * (center - height / 2);
      if (distance > 0 && distance < best) {
        adjacent = center;
        best = distance;
      }
    }
    return PlaybackPolicy.pageDelta(direction, height, page.getTop(), page.getHeight(), adjacent);
  }

  // Feed entry points can retain a feed origin even inside a full-height viewer.
  ViewGroup gesturePager(Object player) {
    Playback.Candidate c = playback.candidates.get(player);
    if (c == null || c.view == null) return null;
    View child = c.view.get();
    for (View at = child; at != null; ) {
      if (at != child && at instanceof ViewGroup
          && at.getHeight() > 0
          && child != null
          && child.getHeight() >= at.getHeight() * 0.9
          && at.getHeight() >= at.getRootView().getHeight() * .70
          && at.getWidth() >= at.getRootView().getWidth() * .85) {
        for (Class<?> type = at.getClass(); type != null; type = type.getSuperclass()) {
          if (type.getName().equals("androidx.recyclerview.widget.RecyclerView"))
            return (ViewGroup) at;
        }
      }
      child = at;
      ViewParent parent = at.getParent();
      at = parent instanceof View ? (View) parent : null;
    }
    return null;
  }

  private static boolean isReel(Playback.Candidate candidate) {
    return candidate != null
        && candidate.origin != null
        && candidate.origin.startsWith("fb_shorts_")
        && !PlaybackPolicy.preview(candidate.origin);
  }

  boolean showNavigation() {
    ViewGroup current = pager();
    return pending() || (current != null && current.isAttachedToWindow());
  }

  private WeakReference<ViewGroup> foregroundPager = new WeakReference<>(null);
  private String foregroundSource, foregroundPrevious;
  private long foregroundExpires;
  private boolean foregroundForward;

  private float touchX, touchY;
  private static final long WAIT_FOR_REEL_MS = 1800;

  void observeTouch(MotionEvent touch) {
    if (playback.background) return;
    switch (touch.getActionMasked()) {
      case MotionEvent.ACTION_DOWN:
        commitCenteredMove();
        cancelForegroundMove();
        ViewGroup list = pager();
        View source = list == null ? null : pageIn(playback.candidates.get(playback.player), list);
        if (source == null
            || playback.id == null
            || source.getTop() > list.getHeight() / 2
            || source.getBottom() <= list.getHeight() / 2) return;
        foregroundPager = new WeakReference<>(list);
        foregroundSource = playback.id;
        touchX = touch.getX();
        touchY = touch.getY();
        break;
      case MotionEvent.ACTION_UP:
        ViewGroup touchedList = foregroundPager.get();
        if (foregroundSource == null || touchedList == null || foregroundExpires != 0) return;
        float dy = touch.getY() - touchY;
        int threshold = ViewConfiguration.get(playback.context).getScaledTouchSlop();
        if (Math.abs(dy) <= threshold || Math.abs(dy) <= Math.abs(touch.getX() - touchX)) {
          cancelForegroundMove();
          return;
        }
        foregroundForward = dy < 0;
        foregroundPrevious = foregroundForward ? null : previousIdIn(touchedList);
        foregroundExpires = SystemClock.elapsedRealtime() + WAIT_FOR_REEL_MS;
        break;
      case MotionEvent.ACTION_CANCEL:
      case MotionEvent.ACTION_POINTER_DOWN:
        cancelForegroundMove();
        break;
    }
  }

  void commitCenteredMove() {
    ViewGroup list = foregroundPager.get();
    if (list == null || foregroundExpires == 0 || playback.background) return;
    Object found = null;
    String media = null;
    for (Map.Entry<Object, Playback.Candidate> entry : playback.candidates.entrySet()) {
      Object candidate = entry.getKey();
      if (candidate == null || !centered(entry.getValue(), list)
          || !Boolean.TRUE.equals(playback.invoke(playback.playing, candidate))) continue;
      String key = playback.identity(candidate);
      if (key == null || key.equals(foregroundSource)) continue;
      if (media != null && !media.equals(key)) return;
      found = candidate;
      media = key;
    }
    if (found != null && (foregroundForward || foregroundPrevious == null
        || foregroundPrevious.equals(media))) playback.select(found, media);
  }

  void cancelForegroundMove() {
    foregroundExpires = 0;
    foregroundPager.clear();
    foregroundSource = null;
    foregroundPrevious = null;
  }

  void selectedInForeground(Object player, String id) {
    if (playback.background || id == null) return;
    if (foregroundExpires == 0 || SystemClock.elapsedRealtime() > foregroundExpires) {
      // A native page change can finish without an Activity ACTION_UP.
      ViewGroup owner = gesturePager(player);
      if (owner == null || owner != gesturePager(playback.player) || playback.id == null
          || id.equals(playback.id) || !centered(playback.candidates.get(player), owner)) return;
      View old = pageIn(playback.candidates.get(playback.player), owner);
      View current = pageIn(playback.candidates.get(player), owner);
      if (old != null && current != null && old != current && old.getTop() != current.getTop())
        recordHandoff(owner, playback.id, id, old.getTop() < current.getTop());
      return;
    }
    ViewGroup list = foregroundPager.get();
    if (list == null || SystemClock.elapsedRealtime() > foregroundExpires) {
      cancelForegroundMove();
      return;
    }
    if (id == null
        || id.equals(foregroundSource)
        || (!foregroundForward && foregroundPrevious != null && !id.equals(foregroundPrevious)))
      return;
    View page = pageIn(playback.candidates.get(player), list);
    int center = list.getHeight() / 2;
    if (page == null || page.getTop() > center || page.getBottom() <= center) return;
    recordHandoff(list, foregroundSource, id, foregroundForward);
    playback.mod.trace("Recorded foreground Reel transition, forward=" + foregroundForward);
    cancelForegroundMove();
  }

  private final Deque<String> previousReels = new ArrayDeque<>();
  private WeakReference<ViewGroup> historyPager = new WeakReference<>(null);
  private String historyCurrent;
  private boolean historyFeed;
  private String expectedPrevious;

  boolean previousAvailable() {
    ViewGroup current = pager();
    return current != null && previousIdIn(current) != null;
  }

  private String previousIdIn(ViewGroup list) {
    if (!list.isAttachedToWindow()) return null;
    if (historyPager.get() == list
        && Objects.equals(historyCurrent, playback.id)
        && !previousReels.isEmpty()) return previousReels.peekLast();
    if (!list.canScrollVertically(-1)) return null;
    View page = pageIn(playback.candidates.get(playback.player), list);
    if (page == null) return null;
    int closest = Integer.MIN_VALUE;
    String found = null;
    for (Map.Entry<Object, Playback.Candidate> entry : playback.candidates.entrySet()) {
      View other = pageIn(entry.getValue(), list);
      if (other == null
          || other == page
          || other.getTop() >= page.getTop()
          || other.getTop() <= closest) continue;
      String id = playback.identity(entry.getKey());
      if (id != null && !id.equals(playback.id)) {
        found = id;
        closest = other.getTop();
      }
    }
    return found;
  }

  private void recordHandoff(ViewGroup list, String sourceId, String newId, boolean forward) {
    if (sourceId == null || sourceId.equals(newId)) return;
    if (historyPager.get() != list || !Objects.equals(historyCurrent, sourceId)) {
      previousReels.clear();
      historyPager = new WeakReference<>(list);
      // A Feed chain can switch to a shorts origin after the first skip.
      historyFeed = !isReel(playback.candidates.get(playback.player));
    }
    if (forward) {
      if (previousReels.size() >= 64) previousReels.removeFirst();
      previousReels.addLast(sourceId);
    } else if (newId.equals(previousReels.peekLast())) {
      previousReels.removeLast();
    } else {
      previousReels.clear();
    }
    historyCurrent = newId;
  }

  private final Deque<WeakReference<Object>> pausedSurfaces = new ArrayDeque<>();
  private Constructor<?> resumeSurface;
  private volatile ViewGroup pendingPager;
  PagerMotion motion;
  private boolean feedMove, notified;
  private String waitReason;
  private volatile Object startingPlayer;
  private volatile String startingId;
  private int direction, scrollDelta, originalTop;
  private WeakReference<View> originalPage = new WeakReference<>(null);
  private volatile boolean scrolled;
  private volatile boolean returning;
  private volatile WeakReference<Object> retired = new WeakReference<>(null);
  private volatile String retiredId;
  private boolean outgoingPaused;
  private long returnStartedAt;
  private long pageLayoutAt;
  private final PlaybackPolicy.Requests requests = new PlaybackPolicy.Requests();
  private long scrolledAt;
  private boolean refreshed;
  private volatile String previousId;
  private volatile Object previousPlayer;
  private boolean continuePlaying;
  private long startedAt;

  void installSurface(Reflect r) throws Exception {
    Field holder = r.field("reelsSurfaceHeld");
    String owner = r.plan.getProperty("reelsSurfaceResume").split("\\|", 2)[0];
    Class<?> type = Class.forName(owner, false, r.loader);
    if (!Runnable.class.isAssignableFrom(type))
      throw new IllegalStateException("Invalid Reels resume action");
    Constructor<?> resume = type.getDeclaredConstructor(holder.getType());
    resume.setAccessible(true);
    playback.mod.hookSafe(
        r.method("reelsSurfacePause"),
        call -> {
          Object result = call.proceed();
          Object surface = holder.get(call.receiver());
          if (surface != null)
            synchronized (pausedSurfaces) {
              pausedSurfaces.removeIf(ref -> ref.get() == null || ref.get() == surface);
              if (pausedSurfaces.size() >= 12) pausedSurfaces.removeFirst();
              pausedSurfaces.addLast(new WeakReference<>(surface));
            }
          return result;
        });
    resumeSurface = resume;
  }

  private void resumePager(ViewGroup pager) throws ReflectiveOperationException {
    if (resumeSurface == null) return;
    Set<Object> trees = Collections.newSetFromMap(new IdentityHashMap<>());
    for (View view = pager; view != null; view = parent(view)) {
      collectTrees(view, trees);
    }
    // Feed pages may have a separate Litho tree below the RecyclerView.
    // Inspect only the current page, never its prefetched siblings.
    if (scrolled && (feedMove || refreshed || returning)) {
      int middle = pager.getHeight() / 2;
      Deque<View> queue = new ArrayDeque<>();
      for (int i = 0; i < pager.getChildCount(); i++) {
        View child = pager.getChildAt(i);
        if (child.getTop() <= middle && child.getBottom() > middle) queue.add(child);
      }
      for (int budget = 96; !queue.isEmpty() && budget > 0; budget--) {
        View view = queue.removeFirst();
        if (view.getVisibility() != View.VISIBLE) continue;
        if (isLithoView(view)) collectTrees(view, trees);
        if (view instanceof ViewGroup) {
          ViewGroup group = (ViewGroup) view;
          for (int i = 0; i < group.getChildCount() && queue.size() < 96; i++)
            queue.addLast(group.getChildAt(i));
        }
      }
    }
    List<WeakReference<Object>> snapshot;
    synchronized (pausedSurfaces) {
      snapshot = new ArrayList<>(pausedSurfaces);
    }
    for (WeakReference<Object> ref : snapshot) {
      Object surface = ref.get();
      if (surface == null) continue;
      Set<Object> owned = Collections.newSetFromMap(new IdentityHashMap<>());
      collectTrees(surface, owned);
      if (Collections.disjoint(trees, owned)) continue;
      ((Runnable) resumeSurface.newInstance(surface)).run();
      playback.mod.trace("Resumed the Reels rendering surface");
    }
  }

  private static boolean isLithoView(View view) {
    for (Class<?> t = view.getClass(); t != null; t = t.getSuperclass())
      if (t.getName().equals("com.facebook.litho.LithoView")) return true;
    return false;
  }

  private static void collectTrees(Object owner, Set<Object> trees) throws IllegalAccessException {
    for (Class<?> type = owner.getClass();
        type != null && type != Object.class;
        type = type.getSuperclass())
      for (Field field : type.getDeclaredFields())
        if (!Modifier.isStatic(field.getModifiers())
            && field.getType().getName().equals("com.facebook.litho.ComponentTree")) {
          field.setAccessible(true);
          Object tree = field.get(owner);
          if (tree != null) trees.add(tree);
        }
  }

  private static View parent(View view) {
    ViewParent parent = view.getParent();
    return parent instanceof View ? (View) parent : null;
  }

  boolean pending() {
    return pendingPager != null;
  }

  boolean blocksOldPlay(Object player) {
    if (!playback.background) return false;
    if (pending()
        && scrolled
        && !returning
        && player == previousPlayer
        && Objects.equals(previousId, playback.identity(player))) return true;
    if (pending() && scrolled && !returning && direction > 0
        && player == retired.get() && Objects.equals(retiredId, playback.identity(player))) return true;
    return !pending()
        && player == retired.get()
        && Objects.equals(retiredId, playback.identity(player));
  }

  private boolean stopOutgoing(Object target) {
    Object old = previousPlayer;
    if (old == null || old == target || !Objects.equals(previousId, playback.identity(old)))
      return true;
    if (!Boolean.TRUE.equals(playback.invoke(playback.playing, old))) return true;
    playback.invoke(playback.pause, old, playback.reason);
    outgoingPaused = true;
    return !Boolean.TRUE.equals(playback.invoke(playback.playing, old));
  }

  boolean awaitingPlay(Object target) {
    return pending() && target != null && target == startingPlayer
        && Objects.equals(startingId, playback.identity(target));
  }

  private void clearStarting() {
    startingPlayer = null;
    startingId = null;
  }

  void cancel() {
    clearStarting();
    pendingPager = null;
    originalPage.clear();
    requests.clear();
    previousPlayer = null;
    previousId = null;
    expectedPrevious = null;
  }

  // A stopped window has no global visible rect. Use the pager's local coordinates.
  static boolean centered(Playback.Candidate binding, ViewGroup pager) {
    if (pager == null || !pager.isAttachedToWindow() || pager.getHeight() <= 0) return false;
    View page = pageIn(binding, pager);
    int center = pager.getHeight() / 2;
    return page != null && page.getVisibility() == View.VISIBLE
        && page.getY() <= center && page.getY() + page.getHeight() > center;
  }

  private boolean sourceCentered() {
    return centered(playback.candidates.get(previousPlayer), pendingPager)
        && Objects.equals(previousId, playback.identity(previousPlayer));
  }

  private void scroll(ViewGroup pager, int distance) {
    if (!feedMove || motion == null) {
      pager.scrollBy(0, distance);
      return;
    }
    notified = motion.run(pager, () -> {
      pager.scrollBy(0, distance);
      if (pager.isLayoutRequested()) layoutPager(pager);
    });
  }

  void checkHandoff() {
    if (!pending() || !playback.background) return;
    long elapsed = SystemClock.elapsedRealtime() - startedAt;
    if (!pendingPager.isAttachedToWindow()
        || (returning && SystemClock.elapsedRealtime() - returnStartedAt >= 2200)) {
      finishTimeout();
      return;
    }
    long sinceScroll = SystemClock.elapsedRealtime() - scrolledAt;
    if (!returning && (scrolled ? sinceScroll >= 5000 : elapsed >= 3500)) {
      android.util.Log.w(FacebookModule.TAG, "Skip timeout direction=" + direction
          + " feed=" + feedMove + " notified=" + notified + " stage=" + waitReason
          + " sourceCentered=" + sourceCentered() + " children=" + pendingPager.getChildCount());
      clearStarting();
      if (scrolled && !sourceCentered() && pendingPager.canScrollVertically(-direction)) {
        returning = true;
        returnStartedAt = SystemClock.elapsedRealtime();
        requests.clear();
        scroll(pendingPager, -scrollDelta);
        wakePager(pendingPager);
        playback.mod.trace("Reels returning to previous page");
      } else {
        finishTimeout();
      }
      return;
    }
    ViewGroup pager = pendingPager;
    if (elapsed >= 200 && pager.isLayoutRequested() && elapsed - pageLayoutAt >= 240) {
      pageLayoutAt = elapsed;
      layoutPager(pager);
      playback.mod.trace("Applied pending layout to background Reels pager");
    }
    if (!scrolled) {
      if (!pager.canScrollVertically(direction)) {
        // A stopped RecyclerView may still be waiting for its next adapter layout.
        if (!refreshed && elapsed >= 350) {
          refreshed = true;
          wakePager(pager);
          pager.forceLayout();
          layoutPager(pager);
        }
        return;
      }
      refreshed = false;
      View source = pageIn(playback.candidates.get(previousPlayer), pager);
      if (source == null || !sourceCentered()) return;
      originalPage = new WeakReference<>(source);
      originalTop = source.getTop();
      scrollDelta = pageStep(pager, direction);
      scrolled = true;
      if (!stopOutgoing(null)) {
        scrolled = false;
        return;
      }
      scrolledAt = SystemClock.elapsedRealtime();
      if (playback.bridge != null) playback.bridge.handoff();
      waitReason = "bind";
      scroll(pager, scrollDelta);
      if (feedMove && !sourceCentered()) wakePager(pager);
      return;
    }
    // Stopped activities can miss a layout pass after RecyclerView recycles
    // the initial prefetched page. Only correct the unconsumed part of a stalled move.
    if (!returning && !refreshed && sinceScroll >= 550) {
      refreshed = true;
      wakePager(pager);
      // Some Feed entry points already carry a shorts origin. Only intervene
      // on this path after the normal scroll has stalled, without another move.
      if (!notified && motion != null && !sourceCentered()) {
        notified = motion.run(pager, () -> {
          pager.forceLayout();
          layoutPager(pager);
        });
      } else {
        pager.forceLayout();
        layoutPager(pager);
      }
      View source = originalPage.get();
      if (source != null && sourceCentered()
          && source == pageIn(playback.candidates.get(previousPlayer), pager)
          && pager.canScrollVertically(direction)) {
        int remainder = PlaybackPolicy.remainingStep(scrollDelta, originalTop, source.getTop());
        if (remainder != 0) {
          scroll(pager, remainder);
          wakePager(pager);
          return;
        }
      }
    }
    Object target = null;
    String id = null;
    boolean playing = false;
    long latest = Long.MIN_VALUE;
    waitReason = "bind";
    for (Map.Entry<Object, Playback.Candidate> entry :
        new ArrayList<>(playback.candidates.entrySet())) {
      if (!centered(entry.getValue(), pager)) continue;
      if (PlaybackPolicy.preview(entry.getValue().origin) && !fullFeedBinding(entry.getValue(), pager)) {
        waitReason = "preview";
        continue;
      }
      waitReason = "identity";
      Object candidate = entry.getKey();
      String candidateId = playback.identity(candidate);
      if (candidateId == null
          || candidateId.equals(previousId) != returning
          || (!returning && direction > 0 && historyPager.get() == pager
              && Objects.equals(previousId, historyCurrent) && previousReels.contains(candidateId))
          || (!returning && direction < 0 && !candidateId.equals(expectedPrevious))) continue;
      boolean candidatePlaying = Boolean.TRUE.equals(playback.invoke(playback.playing, candidate));
      if (candidatePlaying || entry.getValue().lastPlay > latest) {
        target = candidate;
        id = candidateId;
        playing = candidatePlaying;
        latest = entry.getValue().lastPlay;
      }
      if (playing) break;
    }
    if (target != startingPlayer || !Objects.equals(id, startingId)) clearStarting();
    if (target == null) return;
    waitReason = "pause-outgoing";
    if (!returning && !stopOutgoing(target)) return;
    if (!playing && continuePlaying) {
      waitReason = "start";
      if ((returning || sinceScroll >= 200)
          && requests.take(target, id, SystemClock.elapsedRealtime())) {
        startingId = id;
        startingPlayer = target;
        playback.invoke(playback.play, target, playback.reason);
        playback.mod.trace("Requested playback on the newly centered Reels page");
      }
      return;
    }
    if (!returning && target != previousPlayer) {
      retiredId = previousId;
      retired = new WeakReference<>(previousPlayer);
    }
    if (!returning) recordHandoff(pager, previousId, id, direction > 0);
    playback.select(target, id);
    if (!playing) playback.userPaused = true;
    playback.mod.trace(
        returning ? "Previous Reel restored" : "Reels handoff completed in " + elapsed + " ms");
    cancel();
    playback.publish();
  }

  void finishTimeout() {
    boolean oldStillBound =
        previousPlayer == playback.player && sourceCentered() && playback.syncIdentity();
    boolean resume = oldStillBound && outgoingPaused && continuePlaying && !playback.userPaused;
    cancel();
    if (resume) playback.invoke(playback.play, playback.player, playback.reason);
    if (oldStillBound) playback.publish();
    else playback.select(null, null);
    playback.queueScan();
  }

  static View pageIn(Playback.Candidate candidate, ViewGroup pager) {
    View page = candidate == null || candidate.view == null ? null : candidate.view.get();
    while (page != null && page.getParent() != pager) page = parent(page);
    return page;
  }

  private void layoutPager(ViewGroup pager) {
    if (!playback.background || !pager.isAttachedToWindow()) return;
    int width = pager.getWidth(), height = pager.getHeight();
    if (width <= 0 || height <= 0) return;
    pager.measure(
        View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
    pager.layout(pager.getLeft(), pager.getTop(), pager.getRight(), pager.getBottom());
  }

  private void wakePager(ViewGroup pager) {
    try {
      resumePager(pager);
    } catch (ReflectiveOperationException | RuntimeException e) {
      playback.mod.trace("Reels surface unavailable: " + e.getClass().getSimpleName());
    }
  }

  void move(boolean forward) {
    if (pending()) return;
    ViewGroup pager = pager();
    playback.mod.trace(
        "Reels skip " + (forward ? "next" : "previous") + ", background=" + playback.background);
    if (pager == null || !centered(playback.candidates.get(playback.player), pager)
        || !playback.syncIdentity()) {
      playback.mod.trace("Reels pager unavailable");
      return;
    }
    cancelForegroundMove();
    String previous = forward ? null : previousIdIn(pager);
    if (!forward && (previous == null || !pager.canScrollVertically(-1))) {
      playback.mod.trace("No preceding Reel confirmed");
      android.widget.Toast.makeText(
              playback.context, "Không còn video trước", android.widget.Toast.LENGTH_SHORT)
          .show();
      return;
    }
    try {
      if (playback.background) {
        feedMove = !isReel(playback.candidates.get(playback.player))
            || (historyFeed && historyPager.get() == pager && Objects.equals(historyCurrent, playback.id));
        notified = false;
        waitReason = "scroll";
        pendingPager = pager;
        previousPlayer = playback.player;
        previousId = playback.id;
        expectedPrevious = previous;
        continuePlaying = !playback.userPaused;
        startedAt = SystemClock.elapsedRealtime();
        direction = forward ? 1 : -1;
        scrolled = false;
        returning = false;
        pageLayoutAt = -240;
        if (!forward) retired = new WeakReference<>(null);
        outgoingPaused = false;
        refreshed = false;
        requests.clear();
        wakePager(pager);
        checkHandoff();
        if (pending()) playback.queueScan();
        return;
      }
      int direction = forward ? 1 : -1;
      if (!pager.canScrollVertically(direction)) {
        cancel();
        return;
      }
      foregroundPager = new WeakReference<>(pager);
      foregroundSource = playback.id;
      foregroundPrevious = previous;
      foregroundForward = forward;
      foregroundExpires = SystemClock.elapsedRealtime() + WAIT_FOR_REEL_MS;
      boolean handled =
          pager.performAccessibilityAction(
              forward
                  ? AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                  : AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD,
              null);
      if (!handled)
        pager
            .getClass()
            .getMethod("smoothScrollBy", int.class, int.class)
            .invoke(pager, 0, pageStep(pager, direction));
      playback.queueScan();
    } catch (ReflectiveOperationException | RuntimeException e) {
      playback.mod.trace("Reels navigation error: " + e.getClass().getSimpleName());
      // The native surface may already have scheduled a player replacement.
      if (pending()) playback.queueScan();
    }
  }
}
