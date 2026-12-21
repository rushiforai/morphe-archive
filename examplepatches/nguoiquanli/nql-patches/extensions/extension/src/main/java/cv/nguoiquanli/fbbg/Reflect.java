// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import java.lang.reflect.*;
import java.util.*;

final class Reflect {
  final ClassLoader loader;
  final Properties plan;

  Reflect(ClassLoader loader, Properties plan) {
    this.loader = loader;
    this.plan = plan;
  }

  Class<?> type(String d) throws Exception {
    switch (d) {
      case "V":
        return void.class;
      case "Z":
        return boolean.class;
      case "I":
        return int.class;
      case "J":
        return long.class;
      case "F":
        return float.class;
      case "D":
        return double.class;
      case "B":
        return byte.class;
      case "S":
        return short.class;
      case "C":
        return char.class;
      default:
        return Class.forName(
            d.startsWith("[") ? d.replace('/', '.') : d.substring(1, d.length() - 1).replace('/', '.'), false, loader);
    }
  }

  Method method(String role) throws Exception {
    return methodKey(plan.getProperty(role));
  }

  Method methodKey(String key) throws Exception {
    if (key == null) throw new NoSuchMethodException("Unresolved role");
    String[] x = key.split("\\|", 3);
    List<Class<?>> p = new ArrayList<>();
    String d = x[2];
    int end = d.indexOf(')');
    for (int i = 1; i < end; ) {
      int s = i;
      while (d.charAt(i) == '[') i++;
      i = d.charAt(i) == 'L' ? d.indexOf(';', i) + 1 : i + 1;
      p.add(type(d.substring(s, i)));
    }
    Method m =
        Class.forName(x[0], false, loader).getDeclaredMethod(x[1], p.toArray(new Class<?>[0]));
    if (m.getReturnType() != type(d.substring(end + 1))) throw new NoSuchMethodException(key);
    m.setAccessible(true);
    return m;
  }

  Field field(String role) throws Exception {
    return fieldKey(plan.getProperty(role));
  }

  Field fieldKey(String key) throws Exception {
    String[] x = key.split("\\|", 2);
    Field f = Class.forName(x[0], false, loader).getDeclaredField(x[1]);
    f.setAccessible(true);
    return f;
  }

  Object call(Method m, Object receiver, Object... args) throws Throwable {
    try {
      return m.invoke(receiver, args);
    } catch (InvocationTargetException e) {
      throw e.getCause();
    }
  }

  static String string(Object o) {
    return o instanceof String ? (String) o : null;
  }
}
