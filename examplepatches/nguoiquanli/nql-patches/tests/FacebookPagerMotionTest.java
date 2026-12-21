// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

public final class FacebookPagerMotionTest {
  int state, moves;
  String events = "";
  void change(int value) {
    state = value;
    events += value;
  }

  void move() {
    moves++;
    events += "M";
  }

  public static void main(String[] args) throws Exception {
    FacebookPagerMotionTest list = new FacebookPagerMotionTest();
    Class<?> c = list.getClass();
    PagerMotion motion = new PagerMotion(c.getDeclaredMethod("change", int.class),
        c.getDeclaredField("state"));
    for (int i = 0; i < 4; i++)
      if (!motion.run(list, list::move)) throw new AssertionError();
    if (!list.events.equals("2M02M02M02M0") || list.moves != 4) throw new AssertionError();
    list.state = 1;
    if (motion.run(list, list::move) || list.state != 1 || list.moves != 5)
      throw new AssertionError("Changed native drag state");
    list.state = 0;
    try {
      motion.run(list, () -> { throw new IllegalStateException(); });
      throw new AssertionError();
    } catch (IllegalStateException expected) {
      if (list.state != 0) throw new AssertionError("Stuck settling");
    }
    System.out.println("Repeated moves, active gesture and layout failure cleanup passed");
  }
}
