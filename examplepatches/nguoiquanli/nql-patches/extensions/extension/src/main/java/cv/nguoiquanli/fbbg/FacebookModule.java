// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import android.app.*;
import android.content.*;
import android.os.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;

public final class FacebookModule {
  static final boolean DEBUG = false;
  private static volatile Map<String,Binding> active = Collections.emptyMap();
  private static boolean initialized;
  final Map<String,Binding> bindings = new HashMap<>();
  final List<Runnable> handles = new ArrayList<>();
  Properties plan;
  static final String MEDIA = "com.facebook.graphql.model.GraphQLMedia";
  static final String BASE = "com.facebook.graphql.modelutil.BaseModelWithTree";
  static final String SERVICE =
      "com.facebook.video.bgplayback.notification.service.PlaybackNotificationService";

  static String desc(String n) {
    return "L" + n.replace('.', '/') + ";";
  }
  static final String TAG = "FBBgPlayback";
  final Set<String> reported = Collections.synchronizedSet(new HashSet<>());
  ClassLoader loader;
  Context app;
  Playback playback;

  interface Interceptor {
    Object intercept(Call c) throws Throwable;
  }

  public static synchronized void init(Activity activity) {
    if (initialized || !activity.getPackageName().equals(
        activity.getApplicationInfo().processName)) return;
    if (Build.VERSION.SDK_INT >= 28 && !Application.getProcessName().equals(activity.getPackageName())) return;
    initialized = true;
    try (InputStream in = activity.getAssets().open("nql-fbbg.properties")) {
      FacebookModule mod = new FacebookModule();
      mod.app = activity.getApplication();
      mod.loader = activity.getClassLoader();
      mod.plan = new Properties();
      mod.plan.load(in);
      mod.install(mod.plan);
      active = Collections.unmodifiableMap(mod.bindings);
    } catch (Throwable t) {
      android.util.Log.w(TAG, "Playback disabled", t);
    }
  }

  static final class Binding {
    final Method original;
    final List<Interceptor> callbacks = new ArrayList<>();
    Binding(Method m) { original = m; }
  }

  public static boolean enabled(String role) { return active.containsKey(role); }

  public static Object dispatch(String role, Object receiver, Object[] args) throws Throwable {
    return new Call(active.get(role), receiver, args, 0).proceed();
  }

  static final class Call {
    final Binding binding;
    final Object target;
    final Object[] args;
    final int index;
    boolean proceeded;
    Object result;
    Throwable nativeError;

    Call(Binding b, Object target, Object[] args, int index) {
      this.binding = b;
      this.target = target;
      this.args = args;
      this.index = index;
    }

    Object receiver() { return target; }
    Object arg(int i) { return args[i]; }

    Object proceed() throws Throwable {
      if (proceeded) throw new IllegalStateException("Double proceed");
      proceeded = true;
      try {
        if (index == binding.callbacks.size()) {
          if (binding.original == null) return null;
          try {
            return result = binding.original.invoke(target, args);
          } catch (InvocationTargetException e) {
            throw e.getCause();
          }
        }
        Call child = new Call(binding, target, args, index + 1);
        try {
          return result = binding.callbacks.get(index).intercept(child);
        } catch (Throwable error) {
          if (child.nativeError != null) throw child.nativeError;
          return result = child.proceeded ? child.result : child.proceed();
        }
      } catch (Throwable error) {
        nativeError = error;
        throw error;
      }
    }
  }

  // The patch adds a private original for each distinct signature. Quality and
  // Data Saver may subscribe to the same method, which must run exactly once.
  void afterConstruction(Class<?> owner, Interceptor interceptor) {
    Binding b = bindings.computeIfAbsent("constructed" + owner.getName(), key -> new Binding(null));
    b.callbacks.add(interceptor);
    handles.add(() -> b.callbacks.remove(interceptor));
  }

  void hookSafe(Method m, Interceptor interceptor) throws Exception {
    for (String key : plan.stringPropertyNames()) {
      if (!key.startsWith("wrap.")) continue;
      String role = key.substring(5);
      String signature = plan.getProperty(key);
      if (!signature.startsWith(m.getDeclaringClass().getName() + "|" + m.getName() + "|")) continue;
      if (!m.equals(new Reflect(loader, plan).methodKey(signature))) continue;
      Binding b = bindings.get(role);
      if (b == null) {
        Method original = m.getDeclaringClass().getDeclaredMethod("nqlOriginal_" + role, m.getParameterTypes());
        original.setAccessible(true);
        b = new Binding(original);
        bindings.put(role, b);
      }
      List<Interceptor> callbacks = b.callbacks;
      callbacks.add(interceptor);
      handles.add(() -> callbacks.remove(interceptor));
      return;
    }
    throw new NoSuchMethodException(m.toString());
  }

  public static void constructed(Object service) throws Throwable {
    Binding b = null;
    for (Class<?> type = service.getClass(); type != null && b == null; type = type.getSuperclass())
      b = active.get("constructed" + type.getName());
    if (b != null) new Call(b, service, null, 0).proceed();
  }

  void trace(String message) {
    if (DEBUG) android.util.Log.d(TAG, message);
  }

  void failureOnce(String key, String message) {
    if (reported.add(key)) android.util.Log.w(TAG, message);
  }
  static String reason(Throwable t) {
    while (t instanceof InvocationTargetException && t.getCause() != null) t = t.getCause();
    String message = t.getMessage();
    return t.getClass().getSimpleName()
        + (message == null ? "" : ": " + message.substring(0, Math.min(160, message.length())));
  }
  interface Setup {
    void run() throws Exception;
  }

  void optional(String name, Setup setup) {
    int before = handles.size();
    try {
      setup.run();
    } catch (Exception e) {
      while (handles.size() > before) handles.remove(handles.size() - 1).run();
      failureOnce(name + "_unsupported", name + ": " + reason(e));
    }
  }

  private void installSeekStep(Reflect r) throws Exception {
    Field model = r.field("seekModel");
    Method duration = r.method("seekDuration");
    ThreadLocal<Object> layout = new ThreadLocal<>();
    hookSafe(r.method("seekLayout"), call -> {
      Object previous = layout.get();
      layout.set(call.receiver());
      try {
        return call.proceed();
      } finally {
        if (previous == null) layout.remove();
        else layout.set(previous);
      }
    });
    hookSafe(r.method("seekBuilder"), call -> {
      Object owner = layout.get();
      if (owner == null || !Integer.valueOf(5000).equals(call.arg(4))) return call.proceed();
      Object video = model.get(owner);
      Integer ms = video == null ? null : (Integer) duration.invoke(null, video);
      if (ms == null || ms < 30000) return call.proceed();
      Object[] args = call.args;
      args[4] = 10000;
      trace("Correcting viewer seek step to 10s, duration=" + ms);
      return call.proceed();
    });
  }

  void install(Properties plan) {
    int before = handles.size();
    try {
      Reflect r = new Reflect(loader, plan);
      playback = new Playback(this, r, app);
      playback.install(r);
      if ("resolved".equals(plan.getProperty("seekStep.status")))
        optional("seek_step", () -> installSeekStep(r));
      if ("resolved".equals(plan.getProperty("reelsSurface.status")))
        optional("reels_surface", () -> playback.next.installSurface(r));
      optional("notification", () -> playback.bridge = new MediaBridge(this, playback, r));

      if ("resolved".equals(plan.getProperty("metadata.status")))
        optional("metadata", () -> playback.metadata = new Metadata(this, r));
      if ("resolved".equals(plan.getProperty("quality.status")))
        optional("quality", () -> playback.quality = new Quality(this, playback, r));
      if ("resolved".equals(plan.getProperty("saver.status")))
        optional("data_saver", () -> playback.saver = new DataSaver(this, playback, r));
      for (String role : Arrays.asList("origin", "metadata", "quality", "saver", "controls"))
        if (!"resolved".equals(plan.getProperty(role + ".status")))
          failureOnce(role, role + ": " + plan.getProperty(role + ".status", "unresolved"));
      trace("Hooks ready, Reels surface " + plan.getProperty("reelsSurface.status", "unresolved"));
      playback.ready = true;
      playback.startMonitoring();

    } catch (Throwable t) {
      while (handles.size() > before) handles.remove(handles.size() - 1).run();
      if (playback != null) playback.rollback();
      failureOnce("install_rollback", "Đã hoàn tác hook: " + reason(t));
    }
  }
}
