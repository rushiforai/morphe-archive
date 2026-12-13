package slick.android;

import android.util.Log;
import java.lang.reflect.Field;

public final class Huddles {
  private Huddles() {}

  /** Runs once a huddle's audio session has started, with the coroutine that started it. */
  public static void started(Object start) {
    if (!Settings.enabled("noise_suppression")) return;
    try {
      Object client = field(field(start, "this$0"), "audioClient");
      Object result =
          client
              .getClass()
              .getMethod("setVoiceFocusNoiseSuppression", boolean.class)
              .invoke(client, true);
      Log.i("Slick", "Voice Focus noise suppression result: " + result);
    } catch (ReflectiveOperationException | RuntimeException e) {
      Log.e("Slick", "Cannot enable Voice Focus noise suppression", e);
    }
  }

  private static Object field(Object object, String name) throws ReflectiveOperationException {
    for (Class<?> type = object.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field f = type.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(object);
      } catch (NoSuchFieldException ignored) {
        // Declared on a superclass.
      }
    }
    throw new NoSuchFieldException(name);
  }
}
