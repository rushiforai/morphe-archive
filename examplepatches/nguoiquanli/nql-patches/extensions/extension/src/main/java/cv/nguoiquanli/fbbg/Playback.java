// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import android.app.Activity;
import android.app.Application;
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
  final Object reason;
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
  private final ReelGesture gesture = new ReelGesture(this);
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
  private final PlaybackPolicy.Requests rebind = new PlaybackPolicy.Requests();

  private void clearRebind() {
    releasedMedia = null;
    rebindUntil = 0;
    rebind.clear();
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
      Candidate binding = candidates.get(candidate);
      if (binding == null || (PlaybackPolicy.preview(binding.origin) && !next.fullFeedViewer(candidate))
          || !releasedMedia.equals(identity(candidate))) continue;
      if (Boolean.TRUE.equals(invoke(playing, candidate))) {
        String media = releasedMedia;
        clearRebind();
        select(candidate, media);
        mod.trace("Background player rebound to the same video");
        return false;
      }
      View bound = boundView(candidate);
      if (bound != null && bound.isAttachedToWindow()
          && rebind.take(candidate, releasedMedia, SystemClock.elapsedRealtime())) {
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
    if ("resolved".equals(r.plan.getProperty("pagerState.status")))
      mod.optional("pager_state", () -> next.motion =
          new PagerMotion(r.method("pagerStateSetter"), r.field("pagerStateField")));
    if (r.plan.containsKey("originSetter")) {
      Field name = r.field("originName");
      mod.hookSafe(
          r.method("originSetter"),
          call -> {
            Object target = call.receiver(), origin = call.arg(0);
            Object result = call.proceed();
            String value = origin == null ? null : Reflect.string(name.get(origin));
            main.post(() -> {
              candidate(target).origin = value;
              if (target == player) queueScan();
            });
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
                  candidate(target).view = new WeakReference<>((View) view);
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
          if (ready && next.blocksOldPlay(target)) {
            mod.trace("Ignored autoplay from the outgoing Reel");
            return null;
          }
          if (ready) gesture.beforePlay(target);
          Object result = call.proceed();
          main.post(
              () -> {
                if (ready && Boolean.TRUE.equals(invoke(playing, target)))
                  gesture.beforePlay(target);
                candidate(target).lastPlay = SystemClock.elapsedRealtime();
                if (target == player) userPaused = false;
                queueScan();
              });
          return result;
        });
    mod.hookSafe(
        pause,
        call -> {
          Object target = call.receiver();
          String cause = ((Enum<?>) call.arg(0)).name();
          // The incoming player is not the session owner until isPlaying confirms it.
          if (ready && background && !userPaused && lifecyclePause(cause)
              && !Boolean.TRUE.equals(reading.get()) && next.awaitingPlay(target)) return null;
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
          boolean departed =
              target == departingPlayer && SystemClock.elapsedRealtime() < leavingUntil;
          if (target == player && !background && gesture.isCurrent(target)) {
            if (!Boolean.TRUE.equals(reading.get())) gesture.recordPause(cause, target);
            if (!Boolean.TRUE.equals(reading.get()) && gesture.keepPlaying(cause, call.arg(0)))
              return null;
          }
          Object result = call.proceed();
          if (Boolean.TRUE.equals(reading.get())) return result;
          main.post(
              () -> {
                if (departed
                    && target == departingPlayer
                    && (cause.equals("BY_AUTOPLAY") || lifecyclePause(cause))) {
                  recoverPause = true;
                  if (background) resumeDeparture();
                }
                if (target == player
                    && (cause.equals("BY_USER") || cause.equals("BY_MANUAL_CLICK_PAUSE"))) {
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
          String releaseReason = FacebookModule.DEBUG ? String.valueOf(call.arg(0)) : null;
          String releasedId = target == player ? id : null;
          if (FacebookModule.DEBUG && releasedId != null && background) {
            long age = backgroundSince == 0 ? -1 : SystemClock.elapsedRealtime() - backgroundSince;
            mod.trace("Background release after " + age + " ms, reason=" + releaseReason);
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();
            for (int i = 2; i < Math.min(stack.length, 10); i++)
              mod.trace(
                  "Release frame " + stack[i].getClassName() + "." + stack[i].getMethodName());
          }
          boolean recover =
              background
                  && !userPaused
                  && releasedId != null
                  && Boolean.TRUE.equals(invoke(playing, target));
          Object result = call.proceed();
          main.post(
              () -> {
                candidates.remove(target);
                if (target == player) {
                  mod.trace(
                      "Active player released ("
                          + releaseReason
                          + "), background="
                          + background
                          + ", skip pending="
                          + next.pending());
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
          gesture.onTouch((MotionEvent) call.arg(0));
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
    callbacks =
        new Application.ActivityLifecycleCallbacks() {
          public void onActivityCreated(Activity a, Bundle b) {}

          public void onActivityStarted(Activity a) {
            started.add(a);
            foreground();
          }

          public void onActivityResumed(Activity a) {
            resumedActivity = a;
            started.add(a);
            foreground();
            queueScan();
          }

          public void onActivityPaused(Activity a) {
            if (resumedActivity == a) resumedActivity = null;
            touchInProgress = false;
            touchSettlesAt = 0;
            next.commitCenteredMove();
            next.cancelForegroundMove();
            gesture.clear();
          }

          public void onActivityStopped(Activity a) {
            started.remove(a);
            if (started.isEmpty() && !a.isChangingConfigurations())
              main.postDelayed(confirmLeave, 120);
          }

          public void onActivityDestroyed(Activity a) {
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

  private long visibleArea(View view, Rect bounds) {
    if (view == null
        || !view.isAttachedToWindow()
        || !view.isShown()
        || view.getWindowVisibility() != View.VISIBLE
        || otherActivity(view)
        || !view.getGlobalVisibleRect(bounds)) return 0;
    if (foregroundSettled() && coveredByOpaqueSibling(view, bounds)) return 0;
    return (long) bounds.width() * bounds.height();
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
    invoke(pause, old, reason);
    boolean stopped = !Boolean.TRUE.equals(invoke(playing, old));
    mod.trace("Foreground player exit " + why + ", stopped=" + stopped);
    return stopped;
  }

  private boolean eligible(Object target, Candidate c, View bound, Rect bounds) {
    if (c == null) return false;
    boolean feedViewer = PlaybackPolicy.preview(c.origin) && next.fullFeedViewer(target);
    if (PlaybackPolicy.preview(c.origin) && !feedViewer) return false;
    // Never open a new session for a preloader while the activity is leaving.
    if (background) {
      if (target == player && syncIdentity()) return true;
      // Allow native autoplay only inside the active Reel pager.
      ViewGroup pager = next.pager();
      return !userPaused && pager != null && ReelNext.centered(c, pager)
          && (target == player || !ReelNext.centered(candidates.get(player), pager));
    }
    if (!foregroundSettled()) return target == player && syncIdentity();
    if (bound == null || bounds.isEmpty()) return false;
    View root = bound.getRootView();
    return PlaybackPolicy.viewer(feedViewer ? "feed" : c.origin, bounds.width(), bounds.height(),
        root.getWidth(), root.getHeight());
  }

  void scan() {
    if (foregroundGesture()) {
      if (!touchInProgress) queueScan();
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
    if (player != null) {
      Candidate current = candidates.get(player);
      if (current != null && PlaybackPolicy.preview(current.origin) && !next.fullFeedViewer(player))
        select(null, null);
    }
    if (checkForeground && player != null) {
      View currentView = boundView(player);
      long now = SystemClock.elapsedRealtime();
      if (currentView != null && visibleArea(currentView, bounds) == 0) {
        if (hiddenSince == 0) hiddenSince = now;
        if ((otherActivity(currentView) || now - hiddenSince >= 450)
            && pauseLeavingPlayer(player, "viewer left the foreground")) select(null, null);
      } else {
        hiddenSince = 0;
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
      if (target != player && bound != null && !bound.isAttachedToWindow()) continue;
      if (!Boolean.TRUE.equals(invoke(playing, target))) continue;
      String media = identity(target);
      if (media == null || media.isEmpty()) continue;
      long area = background ? 0 : visibleArea(bound, bounds);
      if ((checkForeground && area == 0) || !eligible(target, c, bound, bounds)) continue;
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
    if (best != null) {
      if (checkForeground && bestArea > 0) pausePreviousSurface(best);
      select(best, bestId);
      missingSince = 0;
    } else if (player != null) {
      String current = identity(player);
      Candidate c = candidates.get(player);
      View view = c == null || c.view == null ? null : c.view.get();
      boolean stillVisible = !checkForeground || (visibleArea(view, bounds) > 0
          && eligible(player, c, view, bounds));
      if (id.equals(current) && stillVisible && (userPaused || background || view != null && view.isShown()))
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
    next.selectedInForeground(target, media);
    if (player == target && Objects.equals(id, media)) return;
    mod.trace(
        target == null ? "Cleared active player" : "Selected player, background=" + background);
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
    gesture.clear();
    userPaused = !start;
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
    Object value = invoke(params, player);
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
