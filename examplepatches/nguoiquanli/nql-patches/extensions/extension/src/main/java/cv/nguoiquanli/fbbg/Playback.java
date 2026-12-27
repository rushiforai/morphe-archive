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
          forgetPause(target);
          checkHeldPause(target);
          if (ready) gesture.beforePlay(target);
          Object result = call.proceed();
          main.post(
              () -> {
                if (ready && Boolean.TRUE.equals(invoke(playing, target))) {
                  checkHeldPause(target);
                  gesture.beforePlay(target);
                }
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
          String pausedId = target == player ? id : null;
          boolean autoPause = pausedId != null && cause.equals("BY_AUTOPLAY")
              && !background && !userPaused && !Boolean.TRUE.equals(reading.get());
          if (!autoPause) forgetPause(target);
          boolean sheetPause = pausedId != null && !background && !userPaused
              && !Boolean.TRUE.equals(reading.get())
              && (cause.equals("BY_DIALOG") || cause.equals("BY_DIALOG_WITH_SNAPSHOT")
                  || cause.equals("BY_NEWSFEED_OCCLUSION"))
              && isPlaying();
          if (FacebookModule.DEBUG && pausedId != null && !background)
            mod.trace("Foreground pause " + cause + ", internal=" + Boolean.TRUE.equals(reading.get()));
          boolean departed =
              target == departingPlayer && SystemClock.elapsedRealtime() < leavingUntil;
          if (target == player && !background && gesture.isCurrent(target)) {
            if (!Boolean.TRUE.equals(reading.get())) gesture.recordPause(cause, target);
            if (!Boolean.TRUE.equals(reading.get()) && gesture.keepPlaying(cause, call.arg(0)))
              return null;
          }
          if (autoPause && holdAutoplay(target, pausedId, call.arg(0))) return null;
          Object result = call.proceed();
          if (Boolean.TRUE.equals(reading.get())) return result;
          main.post(
              () -> {
                if (autoPause) armAutoplay(target, pausedId);
                else if (target == player) autoId = null;
                if (cause.equals("BY_MANUAL_CLICK_PAUSE") || cause.equals("BY_AUDIO_FOCUS_LOSS_PAUSE"))
                  clearFeed();
                if (sheetPause && target == player && pausedId.equals(id) && !background
                    && !userPaused && feedSurface()) {
                  sheetId = pausedId;
                  sheetUntil = SystemClock.elapsedRealtime() + 120000;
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
                    && (cause.equals("BY_USER") || cause.equals("BY_MANUAL_CLICK_PAUSE"))) {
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
          feedTouch((MotionEvent) call.arg(0));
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
    // The APK cannot wrap framework Dialog.dismiss. Observe focus returning to
    // the Facebook window after a share sheet or a menu closes.
    ViewTreeObserver.OnWindowFocusChangeListener focus = focused -> {
      if (!focused || !ready || background) return;
          main.post(() -> {
            if (autoId != null && !background) {
              autoCovered = true;
              autoAfter = SystemClock.elapsedRealtime() + 180;
              queueScan();
            }
            if (sheetId != null && !background) {
              obscured = true;
              queueScan();
            }
          });
    };
    callbacks =
        new Application.ActivityLifecycleCallbacks() {
          public void onActivityCreated(Activity a, Bundle b) {}

          public void onActivityStarted(Activity a) {
            started.add(a);
            foreground();
          }

          public void onActivityResumed(Activity a) {
            resumedActivity = a;
            ViewTreeObserver tree = a.getWindow().getDecorView().getViewTreeObserver();
            if (tree.isAlive()) tree.addOnWindowFocusChangeListener(focus);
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
            autoId = null;
            next.cancelForegroundMove();
            gesture.clear();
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
    mod.trace("Foreground player exit " + why + ", stopped=" + stopped);
    return stopped;
  }

  // All recovery state belongs to the UI thread. Never infer a swipe from a pause alone.
  private String sheetId, swipeId, lastPlayingId;
  private long lastPlayingAt;

  private boolean feedSurface() {
    if (!next.showNavigation()) return true;
    View v = boundView(player);
    ViewGroup pager = next.gesturePager(player);
    return v != null && pager != null && v.getHeight() > 0
        && v.getHeight() < pager.getHeight() * 0.8;
  }
  private long sheetUntil, swipeUntil;
  private boolean obscured;
  private float feedX, feedY;
  private WeakReference<ViewGroup> swipeList = new WeakReference<>(null);

  // Hold only the native autoplay decision. A genuine handoff must still stop the old audio.
  private static final class HeldPause {
    final Object target, cause;
    final String media;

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
    if (list == null) return !view.hasWindowFocus() || coveredByOpaqueSibling(view, bounds);
    View page = ReelNext.pageIn(candidates.get(target), list);
    return ReelGesture.centered(list, page)
        && (long) bounds.width() * bounds.height() * 2 >= (long) view.getWidth() * view.getHeight();
  }

  private boolean holdAutoplay(Object target, String media, Object cause) {
    if (!ready || background || userPaused || target != player || next.pending()
        || SystemClock.elapsedRealtime() < leavingUntil || touchInProgress) return false;
    boolean ui = Looper.myLooper() == Looper.getMainLooper();
    if (ui && (resumedActivity == null || !onCurrentPage(target) || !syncIdentity())) return false;
    HeldPause held = new HeldPause(target, media, cause);
    heldPause.set(held);
    // Never traverse Android views on a player thread.
    if (!main.post(() -> {
      if (heldPause.get() != held) return;
      checkHeldPause(null);
      if (heldPause.get() == held) {
        autoId = null;
        mod.trace("Prevented autoplay pause on current page");
        queueScan();
      }
    })) {
      heldPause.compareAndSet(held, null);
      return false;
    }
    return true;
  }

  private void checkHeldPause(Object incoming) {
    HeldPause held = heldPause.get();
    if (held == null || Looper.myLooper() != Looper.getMainLooper()) return;
    if (!ready || background || userPaused || !held.media.equals(identity(held.target))) {
      heldPause.compareAndSet(held, null);
      return;
    }
    if (held.target == player && (resumedActivity == null || SystemClock.elapsedRealtime() < leavingUntil))
      return;
    if (held.target == player && onCurrentPage(held.target)
        && (incoming == null || incoming == held.target || !onCurrentPage(incoming))) return;
    if (heldPause.compareAndSet(held, null) && Boolean.TRUE.equals(invoke(playing, held.target))) {
      mod.trace("Released autoplay pause on page exit");
      invoke(pause, held.target, held.cause);
    }
  }

  // Facebook can send BY_AUTOPLAY after the incoming page has already won selection.
  // Follow the actual view, including feed viewers that report a Reels origin.
  private String autoId;
  private long autoAfter, autoUntil, lastRetry;
  private boolean autoCovered;

  private void armAutoplay(Object target, String media) {
    long now = SystemClock.elapsedRealtime();
    if (target != player || !media.equals(id) || background || userPaused
        || next.pending() || now < leavingUntil || (lastRetry != 0 && now - lastRetry < 1800)) return;
    autoId = media;
    autoAfter = now + 300;
    autoUntil = now + 2600;
    autoCovered = false;
    main.postDelayed(this::queueScan, 250);
    mod.trace("Watching external autoplay pause");
  }

  private boolean recoverAutoplay(long now, boolean active) {
    if (autoId == null) return false;
    if (now > autoUntil || userPaused || !autoId.equals(id) || !syncIdentity()
        || (active && now >= autoAfter)) {
      autoId = null;
      return false;
    }
    View view = boundView(player);
    if (view == null || !view.isAttachedToWindow() || otherActivity(view)) return false;
    Rect bounds = new Rect();
    if (!view.hasWindowFocus() || (inViewport(view, bounds) && coveredByOpaqueSibling(view, bounds))) {
      if (!autoCovered) autoUntil = now + 120000;
      autoCovered = true;
      autoAfter = now + 180;
      return true;
    }
    if (now < autoAfter) {
      queueScan();
      return true;
    }
    ViewGroup list = next.gesturePager(player);
    if (list != null) {
      View page = ReelNext.pageIn(candidates.get(player), list);
      if (!ReelGesture.centered(list, page) || list.isLayoutRequested()
          || Math.abs(page.getY()) > list.getHeight() * 0.08) return true;
    } else if (!autoCovered && !obscured) return false;
    long area = visibleArea(view, bounds);
    if (area <= 0 || area < (long) view.getWidth() * view.getHeight() / 2
        || !Boolean.FALSE.equals(invoke(playing, player))
        || (duration() > 0 && position() >= duration() - 350)) return true;
    for (Object other : new ArrayList<>(candidates.keySet()))
      if (other != player && Boolean.TRUE.equals(invoke(playing, other))) return true;
    clearFeed();
    lastRetry = now;
    mod.trace("Retrying visible player after external autoplay pause");
    invoke(play, player, reason);
    queueScan();
    return true;
  }

  private void clearFeed() {
    autoId = null;
    lastPlayingId = sheetId = swipeId = null;
    obscured = false;
    swipeUntil = 0;
    swipeList.clear();
  }

  private void feedTouch(MotionEvent event) {
    if (background || !ready) return;
    int action = event.getActionMasked();
    if (action == MotionEvent.ACTION_DOWN) {
      swipeId = null;
      swipeUntil = 0;
      if (player == null || userPaused || !feedSurface()
          || (!isPlaying() && sheetId == null)) return;
      View v = boundView(player);
      ViewGroup list = next.gesturePager(player);
      // Short feed items do not pass the full-height Reel pager test.
      for (View at = v; list == null && at != null && at.getParent() instanceof ViewGroup; ) {
        at = (ViewGroup) at.getParent();
        for (Class<?> type = at.getClass(); type != null; type = type.getSuperclass())
          if (type.getName().equals("androidx.recyclerview.widget.RecyclerView")) {
            list = (ViewGroup) at;
            break;
          }
      }
      if (list == null) return;
      swipeList = new WeakReference<>(list);
      swipeId = id;
      feedX = event.getRawX();
      feedY = event.getRawY();
    } else if (action == MotionEvent.ACTION_CANCEL) {
      swipeId = null;
    } else if (action == MotionEvent.ACTION_UP && swipeId != null) {
      float dy = Math.abs(event.getRawY() - feedY);
      if (dy > Math.abs(event.getRawX() - feedX)
          && dy > 2 * android.view.ViewConfiguration.get(context).getScaledTouchSlop())
        swipeUntil = SystemClock.elapsedRealtime() + 2200;
      else swipeId = null;
    }
  }

  private void recoverFeed(long now) {
    if (userPaused || background || next.pending() || resumedActivity == null) return;
    boolean swipe = swipeId != null && now < swipeUntil;
    boolean sheet = sheetId != null && obscured && now < sheetUntil;
    if (!swipe && !sheet) return;
    ViewGroup list = swipeList.get();
    Object best = null;
    long largest = 0;
    Rect bounds = new Rect();
    for (Object target : new ArrayList<>(candidates.keySet())) {
      View view = boundView(target);
      if (view == null || !view.hasWindowFocus()) continue;
      long area = visibleArea(view, bounds);
      if (area <= largest || area < (long) view.getWidth() * view.getHeight() / 2) continue;
      String media = identity(target);
      if (media == null || media.isEmpty()) continue;
      boolean same = sheet && sheetId.equals(media) && target == player;
      if (!same) {
        if (!swipe || list == null || swipeId.equals(media) || list.isLayoutRequested()) continue;
        View page = ReelNext.pageIn(candidates.get(target), list);
        if (!ReelGesture.centered(list, page)) continue;
        if (page.getHeight() >= 0.9 * list.getHeight()
            && Math.abs(page.getY()) > list.getHeight() * 0.08) continue;
      }
      if (!Boolean.FALSE.equals(invoke(playing, target))) continue;
      best = target;
      largest = area;
    }
    if (best == null) return;
    if (best == player && duration() > 0 && position() >= duration() - 350) {
      clearFeed();
      return;
    }
    mod.trace("Feed recovery after " + (Objects.equals(sheetId, identity(best)) ? "sheet" : "swipe"));
    clearFeed();
    invoke(play, best, reason);
    queueScan();
  }

  void scan() {
    checkHeldPause(null);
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
    if (checkForeground && player != null) {
      View currentView = boundView(player);
      long now = SystemClock.elapsedRealtime();
      if (currentView != null && !otherActivity(currentView) && currentView.isAttachedToWindow()
          && (!currentView.hasWindowFocus()
              || (inViewport(currentView, bounds) && coveredByOpaqueSibling(currentView, bounds)))
          && !userPaused && feedSurface() && (sheetId != null || isPlaying()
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
          && !currentView.hasWindowFocus()) {
        if (autoId != null) recoverAutoplay(now, false);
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
      boolean watching = recoverAutoplay(now, best != null);
      if (best == null) {
        if (!watching && !isPlaying()) recoverFeed(now);
      } else if (swipeId != null && !swipeId.equals(bestId) && now > swipeUntil)
        swipeId = null;
      if (swipeId != null && now < swipeUntil) queueScan();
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
    mod.trace(
        target == null ? "Cleared active player" : "Selected player, background=" + background);
    autoId = null;
    lastRetry = 0;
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
    clearFeed();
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
