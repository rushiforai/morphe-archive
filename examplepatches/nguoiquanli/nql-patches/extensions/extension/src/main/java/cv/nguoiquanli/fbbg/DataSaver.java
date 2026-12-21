// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;

/** Mirrors the temporary preference into Hero's shared ABR cache on its own looper. */
final class DataSaver {
  final Playback playback;
  final FacebookModule mod;
  final Field flag, serviceThread, evaluatorHolder, managerHolder;
  final Method getter;
  final Map<Object, Boolean> originals = new WeakHashMap<>();
  final Set<Object> services =
      Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
  final Set<Object> queued =
      Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
  volatile Boolean preference;

  DataSaver(FacebookModule mod, Playback p, Reflect r) throws Exception {
    this.mod = mod;
    playback = p;
    flag = r.field("saverFlag");
    serviceThread = r.field("saverThread");
    evaluatorHolder = r.field("saverEvaluatorHolder");
    managerHolder = r.field("saverHolder");
    getter = r.method("saverEvaluatorGetter");
    mod.hookSafe(
        r.method("saverGetter"),
        c -> {
          Object result = c.proceed();
          preference = (Boolean) result;
          return wanted() || (Boolean) result;
        });
    mod.hookSafe(
        r.method("saverChanged"),
        c -> {
          synchronized (originals) {
            boolean requested = (Boolean) c.arg(0);
            Object result = c.proceed();
            preference = requested;
            Object cache = managerHolder.get(c.receiver());
            if (cache != null) {
              if (originals.containsKey(cache)) originals.put(cache, requested);
              apply(cache);
            }
            return result;
          }
        });
    mod.hookSafe(
        getter,
        c -> {
          Object result = c.proceed();
          services.add(c.receiver());
          if (result != null) apply(evaluatorHolder.get(result));
          return result;
        });
    mod.afterConstruction(getter.getDeclaringClass(),
          c -> {
            Object result = c.proceed();
            services.add(c.receiver());
            return result;
          });
    if (r.plan.containsKey("evaluate"))
      mod.hookSafe(
          r.method("evaluate"),
          c -> {
            apply(evaluatorHolder.get(c.receiver()));
            return c.proceed();
          });
  }

  boolean wanted() {
    return playback.ready && playback.background && playback.player != null && !playback.userPaused;
  }

  void apply(Object cache) throws IllegalAccessException {
    if (cache == null) return;
    synchronized (originals) {
      if (wanted()) {
        if (!originals.containsKey(cache))
          originals.put(cache, preference != null ? preference : flag.getBoolean(cache));
        if (!flag.getBoolean(cache)) flag.setBoolean(cache, true);
      } else {
        Boolean original = originals.get(cache);
        if (original != null) {
          flag.setBoolean(cache, original);
          originals.remove(cache);
        }
      }
    }
  }

  void transition() {
    refresh();
  }

  void refresh() {
    synchronized (originals) {
      if (!wanted() && originals.isEmpty()) return;
    }
    List<Object> snapshot;
    synchronized (services) {
      snapshot = new ArrayList<>(services);
    }
    for (Object service : snapshot) {
      try {
        HandlerThread thread = (HandlerThread) serviceThread.get(service);
        if (thread == null
            || !thread.isAlive()
            || thread.getLooper() == Looper.getMainLooper()
            || !queued.add(service)) continue;
        WeakReference<Object> weak = new WeakReference<>(service);
        if (!new Handler(thread.getLooper())
            .post(
                () -> {
                  Object current = weak.get();
                  if (current == null) return;
                  try {
                    getter.invoke(current);
                  } catch (ReflectiveOperationException e) {
                    if (!(e.getCause() instanceof NullPointerException))
                      mod.failureOnce("saver_get", FacebookModule.reason(e));
                  } finally {
                    queued.remove(current);
                  }
                })) queued.remove(service);
      } catch (ReflectiveOperationException e) {
        mod.failureOnce("saver_thread", FacebookModule.reason(e));
      }
    }
  }
}
