// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import android.os.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.regex.*;

/**
 * All mutations run on the observed native evaluation Looper. Snapshot is per evaluator AND video.
 */
final class Quality {
  final FacebookModule mod;
  final Playback playback;
  final Method setter, labelHelper, getter;
  final Field tracks, selected, trackId, label, nativeThread;
  final Field[] identity;
  final boolean setterOnService;
  final Map<Object, Boolean> services = Collections.synchronizedMap(new WeakHashMap<>());
  long lastRefresh;
  final Map<Object, Slot> slots = Collections.synchronizedMap(new WeakHashMap<>());
  final Set<Object> queued =
      Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
  final ThreadLocal<Boolean> internalSelect = new ThreadLocal<>();
  PreferenceReader preference;
  long lastPreferenceRead;
  int preferenceFailures;
  // A manual label survives a new video even when its track ID does not.
  volatile String preferredLabel;
  static final Pattern HEIGHT =
      Pattern.compile(
          "(?i)(?:^|[^0-9])([0-9]{2,4})p(?:$|[^a-z])|[x×]([0-9]{2,4})(?:$|[^0-9])|^([0-9]{2,4})$");

  private static final long MIN_BOOST_MS = 3500;
  private static final long MAX_BOOST_MS = 20000;

  private boolean wasBackground;
  private volatile String returningId;
  private volatile long restoreUntil;

  static final class Slot {
    String id, beforeLabel, applied;
    volatile String downstream;
    boolean changed, boosting;
    long boostAt;
    volatile Handler handler;
    WeakReference<Object> service;
  }

  static final class PreferenceReader {
    final Constructor<?> holder;
    final Field key, scope, providerField;
    final Method provider, factory, read;
    Object keyValue, scopeValue, prefs;

    PreferenceReader(Reflect r) throws Exception {
      Class<?> type = r.type(FacebookModule.desc(r.plan.getProperty("qualityPrefHolder")));
      holder = type.getDeclaredConstructor();
      holder.setAccessible(true);
      key = r.field("qualityPrefKey");
      scope = r.field("qualityPrefScope");
      provider = r.plan.containsKey("qualityPrefProvider") ? r.method("qualityPrefProvider") : null;
      providerField =
          r.plan.containsKey("qualityPrefProviderField")
              ? r.field("qualityPrefProviderField")
              : null;
      factory = r.plan.containsKey("qualityPrefFactory") ? r.method("qualityPrefFactory") : null;
      read = r.method("qualityPrefRead");
    }

    String get() throws Exception {
      if (prefs == null) {
        Object owner = holder.newInstance();
        keyValue = key.get(owner);
        scopeValue = scope.get(owner);
        Object source = providerField != null ? providerField.get(scopeValue) : scopeValue;
        prefs = provider != null ? provider.invoke(null, source) : source;
        if (factory != null) prefs = factory.invoke(null, prefs);
        if (prefs == null || keyValue == null)
          throw new IllegalStateException("quality preferences unavailable");
      }
      return Reflect.string(read.invoke(prefs, keyValue));
    }
  }

  Quality(FacebookModule mod, Playback playback, Reflect r) throws Exception {
    this.mod = mod;
    this.playback = playback;
    getter = r.method("evaluatorGetter");
    setter = r.method("qualitySetter");
    labelHelper = r.method("labelHelper");
    tracks = r.field("tracks");
    selected = r.field("selected");
    trackId = r.field("trackId");
    label = r.plan.containsKey("label") ? r.field("label") : null;
    nativeThread = r.field("qualityThread");
    setterOnService = Boolean.parseBoolean(r.plan.getProperty("qualitySetterOnService", "false"));
    String[] keys = r.plan.getProperty("serviceIdPath").split(";");
    identity = new Field[keys.length];
    for (int i = 0; i < keys.length; i++) identity[i] = r.fieldKey(keys[i]);
    if ("resolved".equals(r.plan.getProperty("qualityPref.status")))
      try {
        preference = new PreferenceReader(r);
      } catch (Exception e) {
        mod.failureOnce(
            "quality_pref_setup", "Không đọc được chất lượng đã lưu: " + FacebookModule.reason(e));
      }
    Class<?> serviceType = getter.getDeclaringClass();
    mod.hookSafe(
        setter,
        c -> {
          Object result = c.proceed();
          if (playback.ready
              && !playback.background
              && playback.player != null
              && !Boolean.TRUE.equals(internalSelect.get())) {
            String choice = Reflect.string(c.arg(0));
            if (Objects.equals(playback.id, returningId)) returningId = null;
            preferredLabel = height(choice) > 0 ? choice : null;
            Slot slot = slots.get(c.receiver());
            if (slot != null)
              synchronized (slot) {
                slot.changed = false;
                slot.boosting = false;
              }
          }
          return result;
        });
    mod.afterConstruction(serviceType,
          c -> {
            Object result = c.proceed();
            observe(c.receiver());
            return result;
          });
    mod.hookSafe(
        getter,
        c -> {
          Object result = c.proceed();
          bind(c.receiver(), result);
          return result;
        });
    if (r.plan.containsKey("qualityPrepare"))
      mod.hookSafe(
          r.method("qualityPrepare"),
          c -> {
            Object service = c.receiver();
            Object result = c.proceed();
            observe(service);
            return result;
          });
    if (r.plan.containsKey("qualityFormat"))
      mod.hookSafe(
          r.method("qualityFormat"),
          c -> {
            Object service = c.receiver(), result = c.proceed();
            Object format = c.arg(0);
            if (format != null) {
              String downstream = Reflect.string(trackId.get(format));
              synchronized (slots) {
                for (Slot slot : slots.values())
                  if (slot.service != null && slot.service.get() == service)
                    slot.downstream = downstream;
              }
            }
            observe(service);
            return result;
          });
    if (r.plan.containsKey("qualityMessage"))
      mod.hookSafe(
          r.method("qualityMessage"),
          c -> {
            Object result = c.proceed();
            observe(c.receiver());
            return result;
          });
    if (r.plan.containsKey("evaluate"))
      mod.hookSafe(
          r.method("evaluate"),
          c -> {
            Object e = c.receiver();
            Slot slot;
            synchronized (slots) {
              slot = slots.get(e);
            }
            if (slot == null
                || slot.handler == null
                || slot.handler.getLooper() != Looper.myLooper()) return c.proceed();
            apply(e, slot);
            return c.proceed();
          });
  }

  Handler handler(Object service) throws IllegalAccessException {
    Object value = nativeThread.get(service);
    if (!(value instanceof HandlerThread)) return null;
    HandlerThread thread = (HandlerThread) value;
    if (!thread.isAlive()) return null;
    Looper l = thread.getLooper();
    return l == null || l == Looper.getMainLooper() ? null : new Handler(l);
  }

  void observe(Object service) {
    if (service == null) return;
    services.put(service, true);
    if (playback.ready && playback.background && playback.player != null) schedule(service);
  }

  String serviceId(Object service) throws IllegalAccessException {
    Object value = service;
    for (Field f : identity) {
      if (value == null) return null;
      value = f.get(value);
    }
    return Reflect.string(value);
  }

  Slot bind(Object service, Object e) throws Exception {
    if (service == null || e == null) return null;
    services.put(service, true);
    Handler h = handler(service);
    if (h == null || Looper.myLooper() != h.getLooper()) return null;
    String value = serviceId(service);
    if (value == null) return null;
    synchronized (slots) {
      Slot slot = slots.get(e);
      if (slot == null || !value.equals(slot.id)) {
        if (slot != null && slot.changed && Objects.equals(slot.applied, selected.get(e)))
          choose(target(e, slot), null);
        slot = new Slot();
        slot.id = value;
        slots.put(e, slot);
      }
      slot.handler = h;
      slot.service = new WeakReference<>(service);
      return slot;
    }
  }

  void schedule(Object service) {
    if (!playback.ready || playback.player == null) return;
    try {
      Handler h = handler(service);
      if (h == null || !queued.add(service)) return;
      WeakReference<Object> weak = new WeakReference<>(service);
      if (!h.post(
          () -> {
            Object current = weak.get();
            if (current == null) return;
            try {
              Object e = getter.invoke(current);
              Slot slot = slots.get(e);
              if (slot != null) apply(e, slot);
            } catch (InvocationTargetException error) {
              if (!(error.getCause() instanceof NullPointerException && !playback.background))
                mod.failureOnce(
                    "quality_binding", "Bộ phát native: " + FacebookModule.reason(error));
            } catch (Exception error) {
              mod.failureOnce("quality_binding", "Bộ phát native: " + FacebookModule.reason(error));
            } finally {
              queued.remove(current);
            }
          })) queued.remove(service);
    } catch (Exception error) {
      mod.failureOnce("quality_handler", "Luồng phát native: " + FacebookModule.reason(error));
    }
  }

  Object target(Object e, Slot s) {
    Object service = s.service == null ? null : s.service.get();
    return setterOnService ? service : e;
  }

  void choose(Object target, String value) throws Exception {
    internalSelect.set(true);
    try {
      setter.invoke(target, value);
    } finally {
      internalSelect.remove();
    }
  }

  void readPreference(boolean force) {
    if (preference == null || !playback.ready || playback.player == null) return;
    long now = SystemClock.elapsedRealtime();
    if (!force && now - lastPreferenceRead < 5000) return;
    lastPreferenceRead = now;
    try {
      String value = preference.get();
      preferenceFailures = 0;
      if (value == null || "AUTO".equalsIgnoreCase(value)) preferredLabel = null;
      else if (height(value) > 0) preferredLabel = value;
    } catch (Exception error) {
      if (++preferenceFailures >= 3)
        mod.failureOnce(
            "quality_pref_read",
            "Không đọc được chất lượng đã lưu: " + FacebookModule.reason(error));
    }
  }

  void refresh() {
    if (playback.foregroundGesture()) return;
    if (playback.background) readPreference(false);
    long now = SystemClock.elapsedRealtime();
    if (now - lastRefresh < 1000) return;
    lastRefresh = now;
    List<Object> snapshot;
    synchronized (services) {
      snapshot = new ArrayList<>(services.keySet());
    }
    for (Object service : snapshot) schedule(service);
  }

  static int height(String s) {
    if (s == null) return -1;
    Matcher m = HEIGHT.matcher(s.trim());
    if (!m.find()) return -1;
    for (int i = 1; i <= 3; i++)
      if (m.group(i) != null) {
        int n = Integer.parseInt(m.group(i));
        return n >= 72 && n <= 8640 ? n : -1;
      }
    return -1;
  }

  String trackLabel(Object v) throws Exception {
    Object l = labelHelper.invoke(null, v);
    return l == null ? null : label == null ? Reflect.string(l) : Reflect.string(label.get(l));
  }

  String[] extreme(Object e, boolean high) throws Exception {
    Object[] values = (Object[]) tracks.get(e);
    if (values == null) return null;
    int best = high ? -1 : Integer.MAX_VALUE;
    String id = null, text = null;
    for (Object v : values) {
      if (v == null) continue;
      String t = trackLabel(v);
      int h = height(t);
      String i = Reflect.string(trackId.get(v));
      if (h > 0 && (high ? h > best : h < best) && i != null) {
        best = h;
        id = i;
        text = t;
      }
    }
    return id == null ? null : new String[] {id, text};
  }

  String labelFor(Object e, String id) throws Exception {
    Object[] values = (Object[]) tracks.get(e);
    if (values != null)
      for (Object v : values) if (v != null && id.equals(trackId.get(v))) return trackLabel(v);
    return null;
  }

  String idForLabel(Object e, String desired) throws Exception {
    Object[] values = (Object[]) tracks.get(e);
    if (values == null || desired == null) return null;
    int h = height(desired);
    String sameHeight = null;
    for (Object v : values)
      if (v != null) {
        String current = trackLabel(v);
        String id = Reflect.string(trackId.get(v));
        if (id == null) continue;
        if (desired.equalsIgnoreCase(current)) return id;
        if (sameHeight == null && h > 0 && h == height(current)) sameHeight = id;
      }
    return sameHeight;
  }

  void apply(Object e, Slot s) {
    if (playback.background && playback.next.pending()) return;
    synchronized (s) {
      try {
        boolean matching = playback.player != null && s.id.equals(playback.id);
        boolean lowWanted = matching && playback.applyBackgroundQuality() && !playback.userPaused;
        if (s.changed && !Objects.equals(s.applied, selected.get(e))) {
          s.changed = false;
          s.boosting = false; // Facebook or the user changed the track.
        }
        Object target = target(e, s);
        if (target == null) return;
        if (lowWanted) {
          if (s.changed && !s.boosting) return;
          String[] low = extreme(e, false);
          if (low == null) return;
          String before = Reflect.string(selected.get(e));
          if (!s.changed && Objects.equals(before, low[0])) return;
          String original =
              s.changed ? s.beforeLabel : before == null ? preferredLabel : labelFor(e, before);
          choose(target, low[1]);
          if (!Objects.equals(low[0], selected.get(e))) return;
          s.beforeLabel = original;
          s.applied = low[0];
          s.changed = true;
          s.boosting = false;
          return;
        }
        // Auto can already be at the lowest track, or Facebook can replace the
        // evaluator on resume. Neither case carries a changed flag.
        boolean returning = matching && !playback.background && !playback.userPaused
            && s.id.equals(returningId) && SystemClock.elapsedRealtime() < restoreUntil;
        if (!s.changed && (!returning || preferredLabel != null || selected.get(e) != null)) return;
        if (!s.changed) s.beforeLabel = null;
        if (!matching || playback.background || s.beforeLabel != null) {
          finishRestore(e, s);
          return;
        }
        if (s.boosting) {
          long elapsed = SystemClock.elapsedRealtime() - s.boostAt;
          // Keep the override until the high track actually reaches the decoder.
          if (elapsed >= MAX_BOOST_MS
              || (elapsed >= MIN_BOOST_MS && Objects.equals(s.applied, s.downstream)))
            finishRestore(e, s);
          return;
        }
        String[] high = extreme(e, true);
        String[] low = extreme(e, false);
        if (returning && !s.changed && high != null && low != null && high[0].equals(low[0])) return;
        if (high == null) {
          finishRestore(e, s);
          return;
        }
        s.downstream = null;
        choose(target, high[1]);
        if (!Objects.equals(high[0], selected.get(e))) {
          finishRestore(e, s);
          return;
        }
        mod.trace("Requested foreground quality boost");
        s.changed = true;
        s.applied = high[0];
        s.boosting = true;
        s.boostAt = SystemClock.elapsedRealtime();
        WeakReference<Object> weak = new WeakReference<>(e);
        s.handler.postDelayed(
            () -> {
              Object v = weak.get();
              if (v != null && slots.get(v) == s) apply(v, s);
            },
            MAX_BOOST_MS);
      } catch (Exception error) {
        mod.failureOnce("quality_apply", "Chất lượng: " + FacebookModule.reason(error));
      }
    }
  }

  void finishRestore(Object e, Slot s) throws Exception {
    if (Objects.equals(s.applied, selected.get(e))) {
      String desired = s.beforeLabel;
      String expected = desired == null ? null : idForLabel(e, desired);
      Object target = target(e, s);
      if (target == null) return;
      if (expected == null && setterOnService) selected.set(e, null);
      else choose(target, expected == null ? null : desired);
      if (!Objects.equals(expected, selected.get(e)))
        throw new IllegalStateException("quality restore rejected");
    }
    if (s.boosting && s.id.equals(returningId)) returningId = null;
    s.changed = false;
    s.boosting = false;
    s.beforeLabel = null;
    s.applied = null;
  }

  void transition() {
    if (playback.background) {
      wasBackground = true;
      returningId = null;
    } else if (wasBackground) {
      wasBackground = false;
      restoreUntil = SystemClock.elapsedRealtime() + MAX_BOOST_MS;
      returningId = playback.id;
    }
    readPreference(true);
    lastRefresh = 0;
    refresh();
    synchronized (slots) {
      for (Map.Entry<Object, Slot> entry : slots.entrySet()) {
        Slot s = entry.getValue();
        WeakReference<Object> weak = new WeakReference<>(entry.getKey());
        if (s.handler != null) {
          Runnable update =
              () -> {
                Object e = weak.get();
                if (e != null && slots.get(e) == s) apply(e, s);
              };
          if (playback.background) s.handler.post(update);
          else s.handler.postAtFrontOfQueue(update);
        }
      }
    }
  }
}
