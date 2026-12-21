// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import java.lang.reflect.Method;

/** Desktop test. Only the nested bridge classes are used, no Android lifecycle. */
public final class FacebookBridgeTest {
  private static int calls;
  private static final RuntimeException originalError = new RuntimeException();

  private static int original(int value) {
    calls++;
    if (value < 0) throw originalError;
    return value;
  }

  static Object run(FacebookModule.Binding b, int value) throws Throwable {
    calls = 0;
    return new FacebookModule.Call(b, null, new Object[]{value}, 0).proceed();
  }

  public static void main(String[] args) throws Throwable {
    Method m = FacebookBridgeTest.class.getDeclaredMethod("original", int.class);
    m.setAccessible(true);
    FacebookModule.Binding b = new FacebookModule.Binding(m);
    b.callbacks.add(c -> (Integer)c.proceed() + 1);
    b.callbacks.add(c -> (Integer)c.proceed() * 2);
    if (!run(b, 5).equals(11) || calls != 1) throw new AssertionError("chain");
    try {
      run(b, -1);
      throw new AssertionError("swallowed native exception");
    } catch (RuntimeException e) {
      if (e != originalError || calls != 1) throw e;
    }
    b.callbacks.clear();
    b.callbacks.add(c -> { throw new RuntimeException(); });
    b.callbacks.add(c -> { c.proceed(); throw new RuntimeException(); });
    if (!run(b, 5).equals(5) || calls != 1) throw new AssertionError("fallback");
    b.callbacks.add(0, c -> 42);
    if (!run(b, 5).equals(42) || calls != 0) throw new AssertionError("suppression");
    System.out.println("Callback chain, exceptions, fallback and suppression passed");
  }
}
