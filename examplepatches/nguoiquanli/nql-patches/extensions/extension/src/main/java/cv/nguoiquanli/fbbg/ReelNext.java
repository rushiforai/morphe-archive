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
    return isReel(c) ? gesturePager(player) : null;
  }

  // Feed entry points can retain a feed origin even inside a full-height viewer.
  ViewGroup gesturePager(Object player) {
    Playback.Candidate c = playback.candidates.get(player);
    if (c == null || c.view == null) return null;
    View child = c.view.get();
    for (View at = child; at != null; ) {
      if (at instanceof ViewGroup
          && at.getHeight() > 0
          && child != null
          && child.getHeight() >= at.getHeight() * 0.9) {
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
        && !candidate.origin.endsWith("_feed_unit")
        && !candidate.origin.contains("preview");
  }

  boolean showNavigation() {
    return pending() || isReel(playback.candidates.get(playback.player));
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

  void cancelForegroundMove() {
    foregroundExpires = 0;
    foregroundPager.clear();
    foregroundSource = null;
    foregroundPrevious = null;
  }

  void selectedInForeground(Object player, String id) {
    if (playback.background || foregroundExpires == 0) return;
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
    if (historyPager.get() != list || !Objects.equals(historyCurrent, sourceId)) {
      previousReels.clear();
      historyPager = new WeakReference<>(list);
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
  private int direction;
  private volatile boolean scrolled;
  private volatile boolean returning;
  private volatile WeakReference<Object> retired = new WeakReference<>(null);
  private volatile String retiredId;
  private boolean outgoingPaused;
  private long returnStartedAt;
  private long pageLayoutAt;
  private Object requestedPlayer;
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
      Object tree = componentTree(view);
      if (tree != null) trees.add(tree);
    }
    List<WeakReference<Object>> snapshot;
    synchronized (pausedSurfaces) {
      snapshot = new ArrayList<>(pausedSurfaces);
    }
    for (WeakReference<Object> ref : snapshot) {
      Object surface = ref.get();
      if (surface == null || !trees.contains(componentTree(surface))) continue;
      ((Runnable) resumeSurface.newInstance(surface)).run();
      playback.mod.trace("Resumed the Reels rendering surface");
    }
  }

  private static Object componentTree(Object owner) throws IllegalAccessException {
    for (Class<?> type = owner.getClass();
        type != null && type != Object.class;
        type = type.getSuperclass())
      for (Field field : type.getDeclaredFields())
        if (!Modifier.isStatic(field.getModifiers())
            && field.getType().getName().equals("com.facebook.litho.ComponentTree")) {
          field.setAccessible(true);
          Object tree = field.get(owner);
          if (tree != null) return tree;
        }
    return null;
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

  void cancel() {
    pendingPager = null;
    requestedPlayer = null;
    previousPlayer = null;
    previousId = null;
    expectedPrevious = null;
  }

  void checkHandoff() {
    if (!pending() || !playback.background) return;
    long elapsed = SystemClock.elapsedRealtime() - startedAt;
    if (!pendingPager.isAttachedToWindow()
        || (returning && SystemClock.elapsedRealtime() - returnStartedAt >= 2200)) {
      finishTimeout();
      return;
    }
    if (!returning && elapsed >= (scrolled ? (direction < 0 ? 1700 : 5000) : 3500)) {
      playback.mod.trace(
          "Reels handoff timed out, scrolled="
              + scrolled
              + ", bound target="
              + (requestedPlayer != null));
      if (scrolled && pendingPager.canScrollVertically(-direction)) {
        returning = true;
        returnStartedAt = SystemClock.elapsedRealtime();
        requestedPlayer = null;
        pendingPager.scrollBy(0, -direction * pendingPager.getHeight());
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
      if (!pager.canScrollVertically(direction)) return;
      scrolled = true;
      if (!stopOutgoing(null)) {
        scrolled = false;
        return;
      }
      if (playback.bridge != null) playback.bridge.handoff();
      pager.scrollBy(0, direction * pager.getHeight());
      return;
    }
    Object target = null;
    String id = null;
    boolean playing = false;
    long latest = Long.MIN_VALUE;
    for (Map.Entry<Object, Playback.Candidate> entry :
        new ArrayList<>(playback.candidates.entrySet())) {
      View page = pageIn(entry.getValue(), pager);
      int center = pager.getHeight() / 2;
      if (page == null || page.getTop() > center || page.getBottom() <= center) continue;
      Object candidate = entry.getKey();
      String candidateId = playback.identity(candidate);
      if (candidateId == null
          || candidateId.equals(previousId) != returning
          || (!returning && direction < 0 && !candidateId.equals(expectedPrevious))) continue;
      boolean candidatePlaying = Boolean.TRUE.equals(playback.invoke(playback.playing, candidate));
      if (candidatePlaying || (requestedPlayer == null && entry.getValue().lastPlay > latest)) {
        target = candidate;
        id = candidateId;
        playing = candidatePlaying;
        latest = entry.getValue().lastPlay;
      }
      if (playing) break;
    }
    if (target == null || (!returning && !stopOutgoing(target))) return;
    if (!playing && continuePlaying) {
      if (requestedPlayer == null && (returning || direction < 0 || elapsed >= 300)) {
        requestedPlayer = target;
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
        playback.candidates.containsKey(previousPlayer) && playback.syncIdentity();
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

  void move(boolean forward) {
    if (pending()) return;
    ViewGroup pager = pager();
    playback.mod.trace(
        "Reels skip " + (forward ? "next" : "previous") + ", background=" + playback.background);
    if (pager == null || !pager.isAttachedToWindow() || !playback.syncIdentity()) {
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
        retired = new WeakReference<>(null);
        outgoingPaused = false;
        if (forward) resumePager(pager);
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
            .invoke(pager, 0, direction * pager.getHeight());
      playback.queueScan();
    } catch (ReflectiveOperationException | RuntimeException e) {
      playback.mod.trace("Reels navigation error: " + e.getClass().getSimpleName());
      // The native surface may already have scheduled a player replacement.
      if (pending()) playback.queueScan();
    }
  }
}
