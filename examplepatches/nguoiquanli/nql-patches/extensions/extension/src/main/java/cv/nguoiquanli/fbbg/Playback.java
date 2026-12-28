// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import android.app.Activity;
import android.app.Application;
import android.view.ViewTreeObserver;
import android.content.*;
import android.graphics.Rect;
import android.media.AudioManager;
import android.os.*;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;

final class Playback {
  final FacebookModule mod;
  final Context context;
  final Handler main = new Handler(Looper.getMainLooper());
  final Method play, pause, playing, params, position, seek, speed;
  final Field videoId, durationField;
  final Object reason, exitReason;
  final ReelNext next = new ReelNext(this);
  final Map<Object, Candidate> candidates = Collections.synchronizedMap(new WeakHashMap<>());
  final ThreadLocal<Boolean> reading = new ThreadLocal<>();
  private Activity resumedActivity;
  private long hiddenSince;
  final Set<Activity> started = Collections.newSetFromMap(new WeakHashMap<>());
  volatile Object player;
  volatile String id;
  volatile boolean ready, background, userPaused;
  volatile long leavingUntil;
  Object departingPlayer;
  String departingId;
  float departingRate;
  boolean recoverPause;
  final ThreadLocal<Boolean> dispatchingLifecyclePause = new ThreadLocal<>();
  volatile long backgroundSince;
  private volatile boolean touchInProgress;
  private final ViewerPolicy policy = new ViewerPolicy();
  private final FrameAnchor anchor = new FrameAnchor(this);
  private volatile boolean dragging;
  private volatile long dragEnd;
  private volatile int dragSequence;
  private Object waitingPlayer;
  private long lastExit;
  private Object stoppingPlayer;
  private final Runnable advance = this::advanceHandoff;
  private String waitingMedia;
  private Object waitingReason;
  private long waitingUntil;
  private WeakReference<View> waitingPage = new WeakReference<>(null);
  private volatile long touchSettlesAt;
  Method speedSetter;

  void snapshotDeparture() {
    if (!isPlaying() || userPaused) return;
    departingPlayer = player;
    departingId = id;
    departingRate = speed();
    recoverPause = false;
    leavingUntil = SystemClock.elapsedRealtime() + 1500;
  }

  long missingSince;
  private String releasedMedia;
  private long rebindUntil;
  private Object rebindAttempt;

  private void clearRebind() {
    releasedMedia = null;
    rebindUntil = 0;
    rebindAttempt = null;
  }

  private boolean recoverReleasedPlayer() {
    if (releasedMedia == null) return false;
    if (!background || SystemClock.elapsedRealtime() >= rebindUntil) {
      mod.trace("Background player rebind expired");
      clearRebind();
      if (player == null) endHandoff.run();
      return false;
    }
    for (Object candidate : new ArrayList<>(candidates.keySet())) {
      if (!releasedMedia.equals(identity(candidate))) continue;
      if (Boolean.TRUE.equals(invoke(playing, candidate))) {
        String media = releasedMedia;
        clearRebind();
        select(candidate, media);
        mod.trace("Background player rebound to the same video");
        return false;
      }
      View bound = boundView(candidate);
      if (rebindAttempt == null && bound != null && bound.isAttachedToWindow()) {
        rebindAttempt = candidate;
        invoke(play, candidate, reason);
        mod.trace("Requested play after background player rebind");
      }
    }
    return true;
  }

  boolean scanQueued;
  Metadata metadata;
  Quality quality;
  DataSaver saver;
  MediaBridge bridge;
  Application.ActivityLifecycleCallbacks callbacks;
  BroadcastReceiver noisy;

  static final class Candidate {
    WeakReference<View> view;
    String origin;
    long lastPlay;
    volatile int swipeSequence = -1;
    volatile long lastAutoPause;
    volatile String lastAutoMedia;
    String stoppedMedia, interruptedMedia;
    long interruptedUntil;
    WeakReference<ViewGroup> interruptedPager;
  }

  Playback(FacebookModule mod, Reflect r, Context context) throws Exception {
    this.mod = mod;
    this.context = context;
    play = r.method("play");
    pause = r.method("pause");
    playing = r.method("playing");
    params = r.method("params");
    videoId = r.field("videoId");
    durationField = r.field("durationField");
    position = optional(r, "position");
    seek = optional(r, "seek");
    speed = optional(r, "speed");
    reason =
        Arrays.stream(play.getParameterTypes()[0].getEnumConstants())
            .filter(value -> ((Enum<?>) value).name().equals("BY_USER"))
            .findFirst()
            .get();
    // Leaving a surface is not a manual pause. Facebook can carry BY_USER to the next item.
    exitReason =
        Arrays.<Object>stream(pause.getParameterTypes()[0].getEnumConstants())
            .filter(value -> ((Enum<?>) value).name().equals("BY_AUTOPLAY"))
            .findFirst()
            .orElse(reason);
  }

  private static Method optional(Reflect r, String role) throws Exception {
    return r.plan.containsKey(role) ? r.method(role) : null;
  }

  private Candidate candidate(Object object) {
    Candidate c = candidates.get(object);
    if (c == null) {
      c = new Candidate();
      candidates.put(object, c);
    }
    return c;
  }

  void install(Reflect r) throws Exception {
    speedSetter = optional(r, "speedSetter");
    if (r.plan.containsKey("originSetter")) {
      Field name = r.field("originName");
      mod.hookSafe(
          r.method("originSetter"),
          call -> {
            Object target = call.receiver(), origin = call.arg(0);
            Object result = call.proceed();
            String value = origin == null ? null : Reflect.string(name.get(origin));
            main.post(() -> candidate(target).origin = value);
            return result;
          });
    }
    mod.hookSafe(
        r.method("bind"),
        call -> {
          Object target = call.arg(2), view = call.arg(0);
          Object result = call.proceed();
          if (view instanceof View && target != null)
            main.post(
                () -> {
                  // RecyclerView may rebind one surface to a new player before releasing the old one.
                  for (Object old : new ArrayList<>(candidates.keySet())) {
                    if (old == target || boundView(old) != view) continue;
                    candidates.get(old).view.clear();
                    forgetPause(old);
                    if (!background && resumedActivity != null && !next.pending())
                      pauseLeavingPlayer(old, "surface rebound");
                  }
                  Candidate binding = candidate(target);
                  if (boundView(target) != view && target != player) binding.interruptedMedia = null;
                  if (target == player && boundView(target) != view) anchor.reset();
                  binding.view = new WeakReference<>((View) view);
                  if (inDrag() && swipeList.get() != null && ReelNext.pageIn(binding, swipeList.get()) != null)
                    binding.swipeSequence = dragSequence;
                  queueScan();
                });
          return result;
        });
    for (Method getter : new Method[] {params, playing})
      mod.hookSafe(
          getter,
          call -> {
            Object target = call.receiver(), result = call.proceed();
            if (!Boolean.TRUE.equals(reading.get()) && !candidates.containsKey(target))
              main.post(
                  () -> {
                    candidate(target);
                    queueScan();
                  });
            return result;
          });
    mod.hookSafe(
        play,
        call -> {
          Object target = call.receiver();
          if (ready && !background && Looper.myLooper() == Looper.getMainLooper()
              && resumedActivity != null && behindViewer(target, frontViewer())) {
            mod.trace("Blocked play behind foreground viewer");
            return null;
          }
          if (ready && next.blocksOldPlay(target)) {
            mod.trace("Ignored autoplay from the outgoing Reel");
            return null;
          }
          if (ready && !background && !Boolean.TRUE.equals(reading.get())
              && inDrag() && !next.pending()) {
            Object request = call.arg(0);
            if (Looper.myLooper() == Looper.getMainLooper()) {
              if (deferForSibling(target, request)) return null;
            } else {
              Candidate binding = candidates.get(target);
              int sequence = dragSequence;
              if (binding != null && binding.swipeSequence == sequence && target != player) {
                String media = identity(target);
                if (media != null && main.post(() -> {
                  if (!ready || sequence != dragSequence || background || next.pending()
                      || binding != candidates.get(target) || !media.equals(identity(target))
                      || media.equals(binding.stoppedMedia) || resumedActivity == null) return;
                  if (!deferForSibling(target, request) && onCurrentPage(target))
                    invoke(play, target, request);
                })) return null;
              }
            }
          }
          forgetPause(target);
          checkHeldPause(target);
          Object result = call.proceed();
          main.post(
              () -> {
                if (ready && Boolean.TRUE.equals(invoke(playing, target))) {
                  if (!background && resumedActivity != null && behindViewer(target, frontViewer())) {
                    pauseLeavingPlayer(target, "behind foreground viewer");
                    queueScan();
                    return;
                  }
                  checkHeldPause(target);
                  if (inDrag() && !background) stopOverlap();
                  Candidate active = candidate(target);
                  active.interruptedMedia = null;
                  active.stoppedMedia = null;
                  if (target == player) userPaused = false;
                }
                candidate(target).lastPlay = SystemClock.elapsedRealtime();
                queueScan();
              });
          return result;
        });
    mod.hookSafe(
        pause,
        call -> {
          Object target = call.receiver();
          String cause = ((Enum<?>) call.arg(0)).name();
          if (ready
              && target == player
              && !userPaused
              && !Boolean.TRUE.equals(reading.get())
              && (background || SystemClock.elapsedRealtime() < leavingUntil)
              && (lifecyclePause(cause)
                  || (cause.equals("BY_AUTOPLAY")
                      && target == departingPlayer
                      && Boolean.TRUE.equals(dispatchingLifecyclePause.get()))
                  || (Boolean.TRUE.equals(dispatchingLifecyclePause.get())
                      && cause.equals("BY_USER")
                      && target == departingPlayer))
              && Objects.equals(id, identity(target))) return null;
          boolean internal = Boolean.TRUE.equals(reading.get());
          boolean visibility = ReelGesture.visibilityReason(cause);
          boolean manual = cause.equals("BY_USER") || cause.equals("BY_MANUAL_CLICK_PAUSE");
          boolean menu = cause.equals("BY_DIALOG") || cause.equals("BY_DIALOG_WITH_SNAPSHOT")
              || cause.equals("BY_NEWSFEED_OCCLUSION") || cause.equals("BY_FLYOUT");
          String pausedId = internal ? null : identity(target);
          boolean departed = target == departingPlayer && SystemClock.elapsedRealtime() < leavingUntil;
          boolean automatic = !internal && visibility && !background && !userPaused
              && pausedId != null && !pausedId.isEmpty() && !departed;
          long pauseTime = SystemClock.elapsedRealtime();
          if (automatic && target == player) {
            Candidate active = candidates.get(target);
            if (active != null) {
              active.lastAutoPause = pauseTime;
              active.lastAutoMedia = pausedId;
            }
          }
          if (automatic && (cause.equals("BY_AUTOPLAY") || foregroundGesture())
              && holdAutoplay(target, pausedId, call.arg(0))) return null;
          forgetPause(target);
          boolean wasPlaying = (automatic || menu) && !internal
              && Boolean.TRUE.equals(invoke(playing, target));
          Object result = call.proceed();
          if (internal) return result;
          main.post(
              () -> {
                boolean all = cause.equals("BY_PAUSE_ALL_PLAYERS")
                    || cause.equals("BY_AUDIO_FOCUS_LOSS_PAUSE");
                if (all) {
                  clearFeed();
                  heldPause.set(null);
                }
                if (manual || all) cancelHandoff();
                Candidate binding = candidates.get(target);
                if (binding != null && pausedId != null && pausedId.equals(identity(target))
                    && !Boolean.TRUE.equals(invoke(playing, target))) {
                  // A transient BY_PLAYER can immediately follow BY_AUTOPLAY while the
                  // comment panel restores its parent pager. It is not a new user action.
                  boolean followUp = ViewerPolicy.followsVisibility(cause, pausedId.equals(binding.lastAutoMedia),
                      pauseTime - binding.lastAutoPause);
                  if (!followUp && !automatic) binding.interruptedMedia = null;
                  if (manual || all || (!automatic && !followUp)) binding.lastAutoMedia = null;
                  if (manual || cause.equals("BY_AUDIO_FOCUS_LOSS_PAUSE"))
                    binding.stoppedMedia = pausedId;
                  boolean recent = target == player && pausedId.equals(lastPlayingId)
                      && pauseTime - lastPlayingAt < 900;
                  if (!background && !all && !manual && !userPaused && (wasPlaying || recent || followUp)) {
                    ViewGroup list = next.gesturePager(target);
                    if ((automatic || followUp) && (target == player || (list != null
                        && (list == swipeList.get() || list == viewer.get())))) {
                      if (automatic) {
                        binding.lastAutoPause = pauseTime;
                        binding.lastAutoMedia = pausedId;
                      }
                      rememberInterruption(target, binding, pausedId, list);
                      if (followUp) mod.trace("Retained visibility pause across BY_PLAYER");
                    }
                    if (menu && target == player && pausedId.equals(id)) {
                      captureFrame();
                      sheetId = pausedId;
                      sheetUntil = SystemClock.elapsedRealtime() + 120000;
                      mod.trace("Tracking viewer menu pause " + cause);
                    }
                  }
                }
                if (departed
                    && target == departingPlayer
                    && (cause.equals("BY_AUTOPLAY") || lifecyclePause(cause))) {
                  recoverPause = true;
                  if (background) resumeDeparture();
                }
                if (target == player
                    && pausedId != null
                    && pausedId.equals(id)
                    && manual && !isPlaying()) {
                  clearFeed();
                  userPaused = true;
                  transition();
                }
                queueScan();
              });
          return result;
        });
    mod.hookSafe(
        r.method("release"),
        call -> {
          Object target = call.receiver();
          forgetPause(target);
          String releasedId = target == player ? id : null;
          boolean recover =
              background
                  && !userPaused
                  && releasedId != null
                  && Boolean.TRUE.equals(invoke(playing, target));
          Object result = call.proceed();
          main.post(
              () -> {
                if (target == waitingPlayer) cancelHandoff();
                candidates.remove(target);
                if (target == player) {
                  if (!next.pending()) {
                    select(null, null);
                    if (recover && background) {
                      releasedMedia = releasedId;
                      rebindUntil = SystemClock.elapsedRealtime() + 6500;
                      mod.trace("Waiting for background player rebind");
                    }
                  }
                }
                queueScan();
              });
          return result;
        });
    mod.hookSafe(
        r.method("leaveActivity"),
        call -> {
          if (ready) snapshotDeparture();
          return call.proceed();
        });
    mod.hookSafe(
        r.method("pauseActivity"),
        call -> {
          PowerManager power = context.getSystemService(PowerManager.class);
          if (ready && power != null && !power.isInteractive()) {
            snapshotDeparture();
            setBackground(true);
          }
          dispatchingLifecyclePause.set(true);
          try {
            return call.proceed();
          } finally {
            dispatchingLifecyclePause.remove();
          }
        });
    mod.hookSafe(
        r.method("touchActivity"),
        call -> {
          int action = ((MotionEvent) call.arg(0)).getActionMasked();
          feedTouch((MotionEvent) call.arg(0));
          next.observeTouch((MotionEvent) call.arg(0));
          if (action == MotionEvent.ACTION_DOWN) {
            touchInProgress = true;
          }
          if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            touchInProgress = false;
            touchSettlesAt = SystemClock.elapsedRealtime() + 180;
            queueScan();
          }
          return call.proceed();
        });
    // The direct APK patch only wraps Facebook methods. Observe the host
    // window on both edges of a panel transition instead of hooking Dialog.
    ViewTreeObserver.OnWindowFocusChangeListener focus = focused -> {
      if (!ready || background) return;
      captureFrame();
      if (focused && sheetId != null) {
        obscured = true;
        queueScan();
      }
    };
    callbacks =
        new Application.ActivityLifecycleCallbacks() {
          public void onActivityCreated(Activity a, Bundle b) {}

          public void onActivityStarted(Activity a) {
            started.add(a);
            foreground();
          }

          public void onActivityResumed(Activity a) {
            ViewTreeObserver tree = a.getWindow().getDecorView().getViewTreeObserver();
            if (tree.isAlive()) tree.addOnWindowFocusChangeListener(focus);
            resumedActivity = a;
            started.add(a);
            foreground();
            queueScan();
          }

          public void onActivityPaused(Activity a) {
            ViewTreeObserver tree = a.getWindow().getDecorView().getViewTreeObserver();
            if (tree.isAlive()) tree.removeOnWindowFocusChangeListener(focus);
            if (resumedActivity == a) resumedActivity = null;
            touchInProgress = false;
            touchSettlesAt = 0;
            clearFeed();
            endDrag();
            anchor.reset();
            viewer.clear();
            next.cancelForegroundMove();
            heldPause.set(null);
          }

          public void onActivityStopped(Activity a) {
            started.remove(a);
            if (started.isEmpty() && !a.isChangingConfigurations())
              main.postDelayed(confirmLeave, 120);
          }

          public void onActivityDestroyed(Activity a) {
            ViewTreeObserver tree = a.getWindow().getDecorView().getViewTreeObserver();
            if (tree.isAlive()) tree.removeOnWindowFocusChangeListener(focus);
            if (resumedActivity == a) resumedActivity = null;
            started.remove(a);
          }

          public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        };
    ((Application) context).registerActivityLifecycleCallbacks(callbacks);
    noisy =
        new BroadcastReceiver() {
          public void onReceive(Context c, Intent i) {
            if (ready && isPlaying()) control(false);
          }
        };
    IntentFilter filter = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
    if (Build.VERSION.SDK_INT >= 33)
      context.registerReceiver(noisy, filter, Context.RECEIVER_NOT_EXPORTED);
    else context.registerReceiver(noisy, filter);
  }

  static boolean lifecyclePause(String name) {
    switch (name) {
      case "BY_ANDROID":
      case "BY_NEWSFEED_ONPAUSE":
      case "BY_SHORT_FORM_VIDEO_ONPAUSE":
      case "BY_VIDEO_HOME_PAUSE":
      case "BY_SURFACE_ON_STOP":
      case "BY_PLAYER_ACTIVITY_MANAGER":
      case "BY_BACKGROUND_PLAY":
        return true;
      default:
        return false;
    }
  }

  final Runnable confirmLeave =
      () -> {
        if (ready && started.isEmpty()) setBackground(true);
      };

  void resumeDeparture() {
    if (!background
        || userPaused
        || player == null
        || departingPlayer != player
        || !Objects.equals(id, departingId)
        || !syncIdentity()) return;
    if (recoverPause && !isPlaying()) {
      recoverPause = false;
      mod.trace("Resumed playback after a departure pause");
      invoke(play, player, reason);
    }
    if (departingRate > 1f && Math.abs(speed() - departingRate) > 0.05f)
      invoke(speedSetter, player, departingRate);
    if (isPlaying()) departingPlayer = null;
  }

  void foreground() {
    if (next.pending()) {
      next.cancel();
      mod.trace("Foreground resumed during Reels handoff");
      queueScan();
    }
    departingPlayer = null;
    recoverPause = false;
    main.removeCallbacks(confirmLeave);
    leavingUntil = 0;
    setBackground(false);
  }

  void setBackground(boolean value) {
    if (value != background) {
      endDrag();
      anchor.reset();
      clearFeed();
      heldPause.set(null);
      background = value;
      backgroundSince = value ? SystemClock.elapsedRealtime() : 0;
      mod.trace("Background=" + value);
      if (value) resumeDeparture();
      transition();
    }
  }

  boolean applyBackgroundQuality() {
    return background
        && backgroundSince != 0
        && SystemClock.elapsedRealtime() - backgroundSince >= 1800
        && !next.pending();
  }

  void transition() {
    if (saver != null) saver.transition();
    if (quality != null) quality.transition();
  }

  void queueScan() {
    if (ready && !scanQueued) {
      scanQueued = true;
      main.postDelayed(
          () -> {
            scanQueued = false;
            if (ready) scan();
          },
          80);
    }
  }

  boolean foregroundGesture() {
    return !background && (touchInProgress || SystemClock.elapsedRealtime() < touchSettlesAt);
  }

  private boolean foregroundSettled() {
    return !background
        && resumedActivity != null
        && !foregroundGesture()
        && SystemClock.elapsedRealtime() >= leavingUntil;
  }

  private View boundView(Object player) {
    Candidate binding = candidates.get(player);
    return binding == null || binding.view == null ? null : binding.view.get();
  }

  private boolean otherActivity(View view) {
    Activity owner = activityOf(view);
    return resumedActivity != null && owner != null && resumedActivity != owner;
  }

  // A sheet can cover the entire video without removing it from the viewport.
  // Exclude covered views from selection, but require actual departure to stop the player.
  private boolean inViewport(View view, Rect bounds) {
    return view != null
        && view.isAttachedToWindow()
        && view.isShown()
        && view.getWindowVisibility() == View.VISIBLE
        && !otherActivity(view)
        && view.getGlobalVisibleRect(bounds);
  }

  private long visibleArea(View view, Rect bounds) {
    if (!inViewport(view, bounds)) return 0;
    if (foregroundSettled() && coveredByOpaqueSibling(view, bounds)) return 0;
    return (long) bounds.width() * bounds.height();
  }

  // A feed row can stay attached and report a visible rectangle under the viewer.
  // Require a full-page pager, not an arbitrary ancestor RecyclerView.
  private boolean viewerVisible(ViewGroup list) {
    Rect area = new Rect(), window = new Rect();
    if (!inViewport(list, area) || !list.hasWindowFocus()
        || !list.getRootView().getGlobalVisibleRect(window)) return false;
    return area.width() >= window.width() * 0.85 && area.height() >= window.height() * 0.7
        && area.contains(window.centerX(), window.centerY())
        && !coveredByOpaqueSibling(list, area);
  }

  // Compare branches at their common parent, including elevated fragment containers.
  private static boolean above(View front, View back) {
    if (front.getRootView() != back.getRootView()) return front.hasWindowFocus() && !back.hasWindowFocus();
    for (View a = front; a.getParent() instanceof ViewGroup; ) {
      ViewGroup parent = (ViewGroup) a.getParent();
      for (View b = back; b.getParent() instanceof ViewGroup; b = (View) b.getParent()) {
        if (b.getParent() != parent) continue;
        if (a == b) return false;
        return a.getZ() == b.getZ() ? parent.indexOfChild(a) > parent.indexOfChild(b)
            : a.getZ() > b.getZ();
      }
      a = parent;
    }
    return false;
  }

  private WeakReference<ViewGroup> viewer = new WeakReference<>(null);

  private ViewGroup frontViewer() {
    ViewGroup front = viewer.get();
    if (front != null && !viewerVisible(front)) front = null;
    for (Object target : new ArrayList<>(candidates.keySet())) {
      ViewGroup list = next.gesturePager(target);
      if (list == null || list == front || !viewerVisible(list)) continue;
      View page = ReelNext.pageIn(candidates.get(target), list);
      if (!ReelGesture.centered(list, page) || page.getHeight() < list.getHeight() * 0.9) continue;
      if (front == null || above(list, front)) front = list;
    }
    ViewGroup previous = viewer.get();
    if (front == null && previous != null && previous.isShown()
        && !previous.hasWindowFocus()) return null;
    if (front != viewer.get()) {
      policy.reset();
      viewer = new WeakReference<>(front);
      mod.trace("Foreground viewer=" + (front == null ? "none" : System.identityHashCode(front)));
    }
    return front;
  }

  private boolean behindViewer(Object target, ViewGroup front) {
    View view = boundView(target);
    return front != null && view != null && view.isAttachedToWindow()
        && ReelNext.pageIn(candidates.get(target), front) == null
        && (otherActivity(view) || above(front, view));
  }

  private boolean canResumeViewer(Object target, ViewGroup list) {
    if (list == null || !foregroundSettled() || list != frontViewer()
        || next.pending() || list.isLayoutRequested()
        || !ReelGesture.centered(list, ReelNext.pageIn(candidates.get(target), list))) return false;
    View v = boundView(target);
    if (v == null || !v.hasWindowFocus() || visibleArea(v, new Rect()) <= 0) return false;
    for (Object other : new ArrayList<>(candidates.keySet())) {
      if (other == target || !Boolean.TRUE.equals(invoke(playing, other))) continue;
      return false;
    }
    return true;
  }

  private boolean coveredByOpaqueSibling(View view, Rect videoBounds) {
    Rect cover = new Rect();
    for (View branch = view; branch.getParent() instanceof ViewGroup; ) {
      ViewGroup parent = (ViewGroup) branch.getParent();
      int index = parent.indexOfChild(branch);
      for (int i = index + 1; i < parent.getChildCount(); i++) {
        View sibling = parent.getChildAt(i);
        if (sibling.isShown()
            && sibling.getAlpha() == 1f
            && sibling.isOpaque()
            && sibling.getZ() >= branch.getZ()
            && sibling.getGlobalVisibleRect(cover)
            && cover.contains(videoBounds)) return true;
      }
      branch = parent;
    }
    return false;
  }

  private void pausePreviousSurface(Object incoming) {
    Object outgoing = player;
    if (outgoing == null || outgoing == incoming) return;
    View oldView = boundView(outgoing), newView = boundView(incoming);
    if (oldView == null || newView == null || visibleArea(newView, new Rect()) == 0) return;
    if (!differentViewer(outgoing, incoming, oldView, newView)) return;
    pauseLeavingPlayer(outgoing, "another viewer started");
  }

  private boolean differentViewer(Object outgoing, Object incoming, View oldView, View newView) {
    if (oldView == newView) return false;
    ViewGroup oldPager = next.gesturePager(outgoing);
    if (oldPager != null && oldPager == next.gesturePager(incoming))
      return visibleArea(oldView, new Rect()) == 0
          && ReelGesture.centered(oldPager, ReelNext.pageIn(candidates.get(incoming), oldPager));
    return oldView.getRootView() != newView.getRootView() || visibleArea(oldView, new Rect()) == 0;
  }

  private boolean pauseLeavingPlayer(Object old, String why) {
    if (!Boolean.TRUE.equals(invoke(playing, old))) return true;
    invoke(pause, old, exitReason);
    boolean stopped = !Boolean.TRUE.equals(invoke(playing, old));
    mod.trace("Foreground player exit " + why + ", stopped=" + stopped
        + " player=" + System.identityHashCode(old));
    return stopped;
  }

  // All recovery state belongs to the UI thread. Never infer a swipe from a pause alone.
  private String sheetId, swipeId, lastPlayingId;
  private long lastPlayingAt;

  private long sheetUntil, swipeUntil;
  private boolean obscured;
  private float feedX, feedY;
  private WeakReference<ViewGroup> swipeList = new WeakReference<>(null);

  // Hold only the native autoplay decision. A genuine handoff must still stop the old audio.
  private static final class HeldPause {
    final Object target, cause;
    final String media;
    long unstableSince;

    HeldPause(Object target, String media, Object cause) {
      this.target = target;
      this.media = media;
      this.cause = cause;
    }
  }

  private final java.util.concurrent.atomic.AtomicReference<HeldPause> heldPause =
      new java.util.concurrent.atomic.AtomicReference<>();

  private void forgetPause(Object target) {
    HeldPause held = heldPause.get();
    if (held != null && held.target == target) heldPause.compareAndSet(held, null);
  }

  private boolean onCurrentPage(Object target) {
    ViewGroup list = next.gesturePager(target);
    View view = boundView(target);
    Rect bounds = new Rect();
    if (!inViewport(view, bounds)) return false;
    if (list == null) return false;
    boolean covered = target == player && viewer.get() == list && !view.hasWindowFocus();
    if (!covered && list != frontViewer()) return false;
    View page = ReelNext.pageIn(candidates.get(target), list);
    return ReelGesture.centered(list, page)
        && (long) bounds.width() * bounds.height() * 2 >= (long) view.getWidth() * view.getHeight();
  }

  // Exactly one deferred native pause. Never replace another player's pending stop.
  private boolean holdAutoplay(Object target, String media, Object cause) {
    if (!ready || next.pending() || SystemClock.elapsedRealtime() < leavingUntil) return false;
    boolean ui = Looper.myLooper() == Looper.getMainLooper();
    if (ui) {
      if (resumedActivity == null || !onCurrentPage(target)) return false;
      Candidate binding = candidates.get(target);
      if (binding == null || media.equals(binding.stoppedMedia)) return false;
      if (target != player) {
        if (!Boolean.TRUE.equals(invoke(playing, target))) return false;
        checkHeldPause(target);
      }
    } else if (target != player || !media.equals(id)) return false;
    HeldPause held = new HeldPause(target, media, cause);
    HeldPause old = heldPause.get();
    if (old != null && old.target != target) return false;
    if (!heldPause.compareAndSet(old, held)) return false;
    if (!main.post(() -> {
      if (heldPause.get() != held) return;
      checkHeldPause(null);
      if (heldPause.get() == held) {
        mod.trace("Held visibility pause player=" + System.identityHashCode(target));
        queueScan();
      }
    })) {
      heldPause.compareAndSet(held, old);
      return false;
    }
    return true;
  }

  private void checkHeldPause(Object incoming) {
    HeldPause held = heldPause.get();
    if (held == null || Looper.myLooper() != Looper.getMainLooper()) return;
    if (!ready || background || !held.media.equals(identity(held.target))) {
      heldPause.compareAndSet(held, null);
      return;
    }
    if (resumedActivity == null || SystemClock.elapsedRealtime() < leavingUntil) return;
    if (onCurrentPage(held.target)
        && (incoming == null || incoming == held.target || !onCurrentPage(incoming))) {
      held.unstableSince = 0;
      return;
    }
    // A panel can briefly reparent the same surface. A real swipe or a competing
    // play request must never wait for the layout grace period.
    if (!inDrag() && incoming == null && held.target == player && !next.pending()) {
      View bound = boundView(held.target);
      long now = SystemClock.elapsedRealtime();
      if (held.unstableSince == 0) held.unstableSince = now;
      if (bound != null && bound.isAttachedToWindow() && !otherActivity(bound)
          && now - held.unstableSince < 240) {
        queueScan();
        return;
      }
    }
    if (heldPause.compareAndSet(held, null) && Boolean.TRUE.equals(invoke(playing, held.target))) {
      Candidate binding = candidates.get(held.target);
      if (binding != null && held.target == player && !userPaused)
        rememberInterruption(held.target, binding, held.media, next.gesturePager(held.target));
      mod.trace("Released visibility pause player=" + System.identityHashCode(held.target));
      invoke(pause, held.target, held.cause);
    }
  }

  private void clearFeed() {
    policy.reset();
    for (Candidate binding : new ArrayList<>(candidates.values())) {
      binding.interruptedMedia = null;
      binding.lastAutoMedia = null;
    }
    lastPlayingId = sheetId = swipeId = null;
    obscured = false;
    swipeUntil = 0;
    swipeList.clear();
  }

  private void rememberInterruption(Object target, Candidate binding, String media, ViewGroup list) {
    if (media.equals(binding.stoppedMedia) || (target != player && list == null)) return;
    binding.interruptedMedia = media;
    binding.interruptedPager = new WeakReference<>(list);
    binding.interruptedUntil = SystemClock.elapsedRealtime() + 3200;
    queueScan();
  }

  private void captureFrame() {
    if (player == null || background || inDrag() || resumedActivity == null) return;
    ViewGroup list = next.gesturePager(player);
    if (list != null && list == viewer.get())
      anchor.capture(player, id, boundView(player), list, ReelNext.pageIn(candidates.get(player), list));
  }

  private boolean inDrag() {
    return dragging || SystemClock.elapsedRealtime() < dragEnd;
  }

  private void beginDrag() {
    anchor.reset();
    ViewGroup list = swipeList.get();
    if (list == null) return;
    for (Candidate c : new ArrayList<>(candidates.values()))
      if (ReelNext.pageIn(c, list) != null) c.swipeSequence = dragSequence;
    dragging = true;
  }

  private void endDrag() {
    dragging = false;
    dragEnd = 0;
    dragSequence++;
    cancelHandoff();
  }

  private void cancelHandoff() {
    main.removeCallbacks(advance);
    waitingPage.clear();
    waitingPlayer = waitingReason = stoppingPlayer = null;
    waitingMedia = null;
  }

  // Never let two pages own audio while the finger is between them. A native
  // pause can return before isPlaying changes, so confirm on subsequent frames.
  private boolean deferForSibling(Object target, Object request) {
    ViewGroup list = swipeList.get();
    if (list == null || list != viewer.get() || !list.hasWindowFocus()) return false;
    View page = ReelNext.pageIn(candidates.get(target), list);
    if (page == null || Boolean.TRUE.equals(invoke(playing, target))) return false;
    String media = identity(target);
    if (media == null || media.isEmpty()) return false;
    boolean centered = ReelGesture.centered(list, page);
    if (centered && siblingPlaying(list, page, target) == null) {
      cancelHandoff();
      return false;
    }
    if (waitingPlayer == target && media.equals(waitingMedia) && waitingPage.get() == page) return true;
    if (waitingPlayer != null && !centered && ReelGesture.centered(list, waitingPage.get()))
      return true;
    cancelHandoff();
    waitingPlayer = target;
    waitingMedia = media;
    waitingReason = request;
    waitingPage = new WeakReference<>(page);
    waitingUntil = SystemClock.elapsedRealtime() + 1200;
    mod.trace("Waiting for single-page playback player=" + System.identityHashCode(target));
    main.post(advance);
    return true;
  }

  private Object siblingPlaying(ViewGroup list, View page, Object target) {
    for (Object other : new ArrayList<>(candidates.keySet())) {
      if (other == target) continue;
      View sibling = ReelNext.pageIn(candidates.get(other), list);
      if (sibling != null && sibling != page && Boolean.TRUE.equals(invoke(playing, other)))
        return other;
    }
    return null;
  }

  // A worker may start before the main-thread bind callback. Resolve this on the
  // first UI turn, even when the normal scan is suspended during a drag.
  private void stopOverlap() {
    ViewGroup list = swipeList.get();
    if (list == null || list != viewer.get() || !list.hasWindowFocus() || next.pending()) return;
    for (Object target : new ArrayList<>(candidates.keySet())) {
      View page = ReelNext.pageIn(candidates.get(target), list);
      if (!ReelGesture.centered(list, page) || !Boolean.TRUE.equals(invoke(playing, target))) continue;
      Object sibling = siblingPlaying(list, page, target);
      if (sibling != null) {
        forgetPause(sibling);
        pauseLeavingPlayer(sibling, "overlap during drag");
      }
      break;
    }
  }

  private void advanceHandoff() {
    Object target = waitingPlayer;
    ViewGroup list = swipeList.get();
    View page = waitingPage.get();
    Candidate c = candidates.get(target);
    long now = SystemClock.elapsedRealtime();
    if (target == null || list == null || page == null || c == null || background || !ready
        || resumedActivity == null || now < leavingUntil || next.pending() || (!dragging && now >= waitingUntil)
        || list != viewer.get() || !list.hasWindowFocus() || page != ReelNext.pageIn(c, list)
        || !waitingMedia.equals(identity(target)) || waitingMedia.equals(c.stoppedMedia)) {
      cancelHandoff();
      return;
    }
    boolean centered = ReelGesture.centered(list, page);
    Object sibling = centered ? siblingPlaying(list, page, target) : null;
    if (ViewerPolicy.canStart(centered, sibling != null, visibleArea(boundView(target), new Rect()))
        && !behindViewer(target, frontViewer()) && list == viewer.get()) {
      Object request = waitingReason;
      cancelHandoff();
      if (!Boolean.TRUE.equals(invoke(playing, target))) invoke(play, target, request);
      queueScan();
      return;
    }
    if (sibling != null && (sibling != stoppingPlayer || now - lastExit >= 160)) {
      stoppingPlayer = sibling;
      lastExit = now;
      forgetPause(sibling);
      pauseLeavingPlayer(sibling, "swipe handoff");
    }
    if (waitingPlayer != null) main.postDelayed(advance, 16);
  }

  private void feedTouch(MotionEvent event) {
    if (background || !ready) return;
    int action = event.getActionMasked();
    if (action == MotionEvent.ACTION_DOWN) {
      endDrag();
      swipeId = null;
      swipeUntil = 0;
      policy.reset();
      swipeList.clear();
      if (next.pending() || resumedActivity == null) return;
      ViewGroup list = frontViewer();
      if (list == null) return;
      // The previous player can be released before the next touch. Anchor to the
      // actual centered page, including when it is paused and not selected yet.
      for (Object target : new ArrayList<>(candidates.keySet())) {
        if (!ReelGesture.centered(list, ReelNext.pageIn(candidates.get(target), list))
            || visibleArea(boundView(target), new Rect()) == 0) continue;
        String value = identity(target);
        if (value == null || value.isEmpty()) continue;
        if (swipeId != null && !swipeId.equals(value)) {
          swipeId = null;
          return;
        }
        swipeId = value;
      }
      if (swipeId == null) return;
      swipeList = new WeakReference<>(list);
      feedX = event.getRawX();
      feedY = event.getRawY();
    } else if (action == MotionEvent.ACTION_MOVE && swipeId != null && !dragging) {
      if (ViewerPolicy.vertical(event.getRawX() - feedX, event.getRawY() - feedY,
          android.view.ViewConfiguration.get(context).getScaledTouchSlop())) beginDrag();
    } else if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_DOWN) {
      endDrag();
      swipeId = null;
    } else if (action == MotionEvent.ACTION_UP && swipeId != null) {
      if (ViewerPolicy.vertical(event.getRawX() - feedX, event.getRawY() - feedY,
          android.view.ViewConfiguration.get(context).getScaledTouchSlop())) {
        if (!dragging) beginDrag();
        swipeUntil = SystemClock.elapsedRealtime() + 2200;
      } else {
        swipeId = null;
        if (!dragging) captureFrame();
      }
      if (dragging) {
        dragEnd = SystemClock.elapsedRealtime() + 350;
        if (waitingPlayer != null) waitingUntil = dragEnd + 350;
      }
      dragging = false;
    }
  }

  // Require the page to cover the pager viewport, regardless of padding, insets or translations.
  private View settledPage(ViewGroup list, Object target) {
    if (list == null || list.isLayoutRequested()) return null;
    View page = ReelNext.pageIn(candidates.get(target), list);
    if (!ReelGesture.centered(list, page)) return null;
    Rect viewport = new Rect(), visible = new Rect();
    if (!list.getGlobalVisibleRect(viewport) || !page.getGlobalVisibleRect(visible)) return null;
    return ViewerPolicy.settled(viewport.height(), page.getHeight(), visible.height()) ? page : null;
  }

  private void recoverViewer(long now, ViewGroup list) {
    if (list == null || next.pending() || waitingPlayer != null || !foregroundSettled()) {
      policy.reset();
      return;
    }
    Object winner = null;
    String media = null;
    View page = null;
    for (Object target : new ArrayList<>(candidates.keySet())) {
      View child = settledPage(list, target);
      if (child == null) continue;
      View view = boundView(target);
      if (view == null || !view.hasWindowFocus()) continue;
      long area = visibleArea(view, new Rect());
      if (area <= 0 || area * 2 < (long) view.getWidth() * view.getHeight()) continue;
      String value = identity(target);
      if (value == null || value.isEmpty()) continue;
      // Do not guess between multiple live surfaces on the same page.
      if (winner != null) {
        policy.reset();
        return;
      }
      winner = target;
      media = value;
      page = child;
    }
    if (winner == null) {
      policy.reset();
      return;
    }
    Candidate binding = candidates.get(winner);
    boolean swipe = list == swipeList.get() && swipeId != null && now < swipeUntil
        && !swipeId.equals(media);
    boolean sheet = winner == player && obscured && media.equals(sheetId) && now < sheetUntil;
    boolean interrupted = media.equals(binding.interruptedMedia) && now < binding.interruptedUntil
        && (list == binding.interruptedPager.get() || (winner == player && media.equals(id)
            && next.gesturePager(winner) == list));
    if (!ViewerPolicy.eligible(swipe, sheet, interrupted, media.equals(binding.stoppedMedia),
        userPaused)) return;
    if (!policy.stable(list, page, winner, media, Math.round(page.getY()), now)) {
      queueScan();
      return;
    }
    if (!canResumeViewer(winner, list) || !media.equals(identity(winner))
        || !Boolean.FALSE.equals(invoke(playing, winner))) return;
    long length = durationOf(winner);
    Object offset = invoke(position, winner);
    if (length > 0 && offset instanceof Number && ((Number) offset).longValue() >= length - 350) {
      clearFeed();
      return;
    }
    if (!policy.claim(winner, media, now)) return;
    mod.trace("Viewer recovery " + (swipe ? "swipe" : sheet ? "menu" : "visibility")
        + " player=" + System.identityHashCode(winner) + " pager=" + System.identityHashCode(list));
    clearFeed();
    invoke(play, winner, reason);
    queueScan();
  }

  void scan() {
    checkHeldPause(null);
    if (foregroundGesture()) {
      if (inDrag() && waitingPlayer == null) stopOverlap();
      if (!touchInProgress || heldPause.get() != null) queueScan();
      return;
    }
    if (next.pending()) {
      try {
        next.checkHandoff();
      } catch (RuntimeException e) {
        next.finishTimeout();
        mod.trace("Reels layout failed: " + e.getClass().getSimpleName());
      }
      if (next.pending()) queueScan();
      return;
    }
    if (recoverReleasedPlayer()) return;
    Object best = null;
    String bestId = null;
    long bestArea = -1, newest = -1;
    Rect bounds = new Rect();
    boolean checkForeground = foregroundSettled();
    if (checkForeground && player != null) {
      View currentView = boundView(player);
      long now = SystemClock.elapsedRealtime();
      if (currentView != null && !otherActivity(currentView) && currentView.isAttachedToWindow()
          && (!currentView.hasWindowFocus()
              || (inViewport(currentView, bounds) && coveredByOpaqueSibling(currentView, bounds)))
          && !userPaused && next.gesturePager(player) != null && (sheetId != null || isPlaying()
              || (now - lastPlayingAt < 900 && Objects.equals(lastPlayingId, id)))) {
        if (sheetId == null) {
          sheetId = id;
          sheetUntil = now + 120000;
        }
        obscured = true;
      }
      if (currentView != null
          && !otherActivity(currentView)
          && currentView.isAttachedToWindow()
          && !currentView.hasWindowFocus() && frontViewer() == null) {
        hiddenSince = 0;
        if (bridge != null && syncIdentity()) publish();
        return;
      } else if (currentView != null && !inViewport(currentView, bounds)) {
        if (hiddenSince == 0) hiddenSince = now;
        if ((otherActivity(currentView) || now - hiddenSince >= 450)
            && pauseLeavingPlayer(player, "viewer left the foreground")) select(null, null);
      } else {
        hiddenSince = 0;
      }
    }
    ViewGroup front = checkForeground ? frontViewer() : null;
    // Native play and pause callbacks can be delivered in either order. Once a full page
    // settles, an outgoing player on that same pager cannot win by surface area or recency.
    View ownerPage = null;
    if (front != null) {
      for (Object target : new ArrayList<>(candidates.keySet())) {
        View page = settledPage(front, target);
        if (page == null || visibleArea(boundView(target), new Rect()) == 0) continue;
        if (ownerPage != null && page != ownerPage) {
          ownerPage = null;
          break;
        }
        ownerPage = page;
      }
    }
    Candidate active = candidates.get(player);
    View activeView = boundView(player);
    boolean bestNewSurface = false;
    for (Map.Entry<Object, Candidate> entry : new ArrayList<>(candidates.entrySet())) {
      Object target = entry.getKey();
      Candidate c = entry.getValue();
      if (target == null) continue;
      View bound = c.view == null ? null : c.view.get();
      if (target != player && bound != null && !bound.isAttachedToWindow()) {
        if (ownerPage != null && c.lastPlay > 0 && Boolean.TRUE.equals(invoke(playing, target)))
          pauseLeavingPlayer(target, "detached video");
        continue;
      }
      if (!Boolean.TRUE.equals(invoke(playing, target))) continue;
      if (ownerPage != null) {
        View otherPage = ReelNext.pageIn(c, front);
        if (otherPage != null && otherPage != ownerPage) {
          forgetPause(target);
          pauseLeavingPlayer(target, "outside centered page");
          continue;
        }
      }
      if (behindViewer(target, front)) {
        pauseLeavingPlayer(target, "behind foreground viewer");
        continue;
      }
      String media = identity(target);
      if (media == null || media.isEmpty()) continue;
      long area = background ? 0 : visibleArea(bound, bounds);
      if (checkForeground && area == 0) continue;
      // Keep the active session on a partially dragged page until another page is clearly dominant.
      if (target == player && area > 0) area += area / 5;
      boolean newSurface =
          checkForeground
              && area > 0
              && target != player
              && active != null
              && activeView != null
              && c.lastPlay > active.lastPlay
              && differentViewer(player, target, activeView, bound);
      if (best == null
          || (newSurface && !bestNewSurface)
          || (newSurface == bestNewSurface
              && (area > bestArea
                  || (area == bestArea
                      && (c.lastPlay > newest || (c.lastPlay == newest && player == target)))))) {
        best = target;
        bestId = media;
        bestArea = area;
        newest = c.lastPlay;
        bestNewSurface = newSurface;
      }
    }
    if (checkForeground) {
      long now = SystemClock.elapsedRealtime();
      if (now >= sheetUntil) {
        sheetId = null;
        obscured = false;
      }
      if (best != null) {
        lastPlayingId = bestId;
        lastPlayingAt = now;
        if (obscured || !Objects.equals(sheetId, bestId)) {
          sheetId = null;
          obscured = false;
        }
      }
      if (best == null) recoverViewer(now, front);
      else policy.reset();
      if (swipeId != null && now < swipeUntil) queueScan();
      else if (swipeId != null && swipeUntil != 0) {
        swipeId = null;
        swipeList.clear();
        policy.reset();
      }
    }
    if (best != null) {
      if (checkForeground && bestArea > 0) pausePreviousSurface(best);
      select(best, bestId);
      missingSince = 0;
    } else if (player != null) {
      String current = identity(player);
      Candidate c = candidates.get(player);
      View view = c == null || c.view == null ? null : c.view.get();
      if (id.equals(current) && (userPaused || background || view != null && view.isShown()))
        missingSince = 0;
      else if (missingSince == 0) missingSince = SystemClock.elapsedRealtime();
      else if (SystemClock.elapsedRealtime() - missingSince > 2000) select(null, null);
    }
    if (player != null && syncIdentity()) {
      if (metadata != null) metadata.refresh(player, id);
      if (bridge != null) {
        bridge.ensure();
        publish();
      }
    }
  }

  final Runnable endHandoff =
      () -> {
        if (player == null && bridge != null && !next.pending() && releasedMedia == null)
          bridge.stop();
      };

  void select(Object target, String media) {
    if (target != null && target != player) checkHeldPause(target);
    next.selectedInForeground(target, media);
    if (player == target && Objects.equals(id, media)) return;
    anchor.reset();
    mod.trace(
        target == null ? "Cleared active player" : "Selected player, background=" + background);
    policy.reset();
    id = media;
    player = target;
    userPaused = false;
    missingSince = 0;
    hiddenSince = 0;
    if (background) transition();
    main.removeCallbacks(endHandoff);
    if (player == null && bridge != null) {
      bridge.handoff();
      main.postDelayed(endHandoff, 1200);
    }
  }

  final Runnable monitor =
      new Runnable() {
        public void run() {
          if (!ready) return;
          try {
            scan();
            if (saver != null) saver.refresh();
            if (quality != null) quality.refresh();
          } catch (RuntimeException e) {
            mod.failureOnce("monitor", FacebookModule.reason(e));
          } finally {
            if (ready) main.postDelayed(this, background ? 1000 : 500);
          }
        }
      };

  void startMonitoring() {
    main.post(monitor);
  }

  void rollback() {
    ready = false;
    endDrag();
    anchor.reset();
    main.removeCallbacks(monitor);
    main.removeCallbacks(endHandoff);
    main.removeCallbacks(confirmLeave);
    if (callbacks != null) ((Application) context).unregisterActivityLifecycleCallbacks(callbacks);
    if (noisy != null)
      try {
        context.unregisterReceiver(noisy);
      } catch (IllegalArgumentException ignored) {
      }
    if (bridge != null) bridge.stop();
  }

  Object invoke(Method method, Object target, Object... args) {
    if (method == null || target == null) return null;
    Boolean prior = reading.get();
    reading.set(true);
    try {
      return method.invoke(target, args);
    } catch (ReflectiveOperationException | RuntimeException ignored) {
      return null;
    } finally {
      if (prior == null) reading.remove();
      else reading.set(prior);
    }
  }

  String identity(Object p) {
    Object value = invoke(params, p);
    try {
      return value == null ? null : Reflect.string(videoId.get(value));
    } catch (IllegalAccessException e) {
      return null;
    }
  }

  boolean syncIdentity() {
    return id != null && id.equals(identity(player));
  }

  boolean isPlaying() {
    return Boolean.TRUE.equals(invoke(playing, player));
  }

  void control(boolean start) {
    if (!start && releasedMedia != null) {
      clearRebind();
      endHandoff.run();
    }
    if (!syncIdentity()) return;
    next.cancel();
    endDrag();
    heldPause.set(null);
    clearFeed();
    userPaused = !start;
    Candidate current = candidates.get(player);
    if (current != null) current.stoppedMedia = start ? null : id;
    mod.trace(start ? "Media control play" : "Media control pause");
    invoke(start ? play : pause, player, reason);
    transition();
    publish();
  }

  void seekTo(long target) {
    long duration = duration();
    if (seek != null && syncIdentity() && duration > 0) {
      invoke(
          seek,
          player,
          reason,
          (int) Math.max(0, Math.min(Math.min(duration, Integer.MAX_VALUE), target)));
      publish();
    }
  }

  void skipNext() {
    next.move(true);
  }

  void skipPrevious() {
    next.move(false);
  }

  long position() {
    Object n = invoke(position, player);
    return n instanceof Number ? ((Number) n).longValue() : 0;
  }

  float speed() {
    Object n = invoke(speed, player);
    return n instanceof Number ? ((Number) n).floatValue() : 1f;
  }

  long duration() {
    return durationOf(player);
  }

  private long durationOf(Object target) {
    Object value = invoke(params, target);
    try {
      return value == null ? 0 : durationField.getInt(value);
    } catch (IllegalAccessException e) {
      return 0;
    }
  }

  Activity activityOf(View v) {
    Context c = v == null ? null : v.getContext();
    while (c instanceof ContextWrapper) {
      if (c instanceof Activity) return (Activity) c;
      Context base = ((ContextWrapper) c).getBaseContext();
      if (c == base) break;
      c = base;
    }
    return null;
  }

  void publish() {
    if (bridge != null) bridge.update();
  }
}
