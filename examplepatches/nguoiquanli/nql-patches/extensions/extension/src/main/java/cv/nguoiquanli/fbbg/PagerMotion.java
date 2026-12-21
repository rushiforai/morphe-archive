// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** A direct scrollBy does not enter RecyclerView's normal settling/idle cycle. */
final class PagerMotion {
  private static final int IDLE = 0, SETTLING = 2;
  private final Method change;
  private final Field state;

  PagerMotion(Method change, Field state) {
    this.change = change;
    this.state = state;
  }

  boolean run(Object list, Runnable move) {
    boolean ours = false;
    try {
      try {
        if (state.getInt(list) == IDLE) {
          ours = true;
          change.invoke(list, SETTLING);
        }
      } catch (ReflectiveOperationException | IllegalArgumentException ignored) {
        // Still execute the original movement exactly once.
      }
      move.run();
    } finally {
      try {
        if (ours && state.getInt(list) == SETTLING) change.invoke(list, IDLE);
      } catch (ReflectiveOperationException | IllegalArgumentException ignored) {
        ours = false;
      }
    }
    return ours;
  }
}
