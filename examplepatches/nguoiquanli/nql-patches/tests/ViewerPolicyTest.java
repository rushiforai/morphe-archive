// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

public final class ViewerPolicyTest {
  public static void main(String[] args) {
    assert ViewerPolicy.followsVisibility("BY_PLAYER", true, 10);
    assert !ViewerPolicy.followsVisibility("BY_PLAYER", false, 10);
    assert !ViewerPolicy.followsVisibility("BY_PLAYER", true, 350);
    assert !ViewerPolicy.followsVisibility("BY_USER", true, 10);
    assert !ViewerPolicy.followsVisibility("BY_AUDIO_FOCUS_LOSS_PAUSE", true, 10);
    assert !ViewerPolicy.canStart(false, false, 32000);
    assert !ViewerPolicy.canStart(true, true, 32000);
    assert !ViewerPolicy.canStart(true, false, 0);
    assert ViewerPolicy.canStart(true, false, 32000);
    assert ViewerPolicy.panelShift(0, -24, 72);
    assert ViewerPolicy.panelShift(0, 24, 72);
    assert !ViewerPolicy.panelShift(0, 960, 72);
    assert !ViewerPolicy.panelShift(30, 5, 72);
    for (int sign : new int[] {-1, 1}) {
      assert ViewerPolicy.vertical(10, sign * 100, 8);
      assert !ViewerPolicy.vertical(120, sign * 100, 8);
      assert !ViewerPolicy.vertical(0, sign * 14, 8);
    }
    assert !ViewerPolicy.settled(1000, 1000, 600);
    assert !ViewerPolicy.settled(1000, 480, 480);
    assert ViewerPolicy.settled(1000, 960, 940);
    assert !ViewerPolicy.eligible(false, false, false, false, false);
    assert !ViewerPolicy.eligible(true, true, true, true, false);
    assert !ViewerPolicy.eligible(false, true, true, false, true);
    assert ViewerPolicy.eligible(true, false, false, false, true);
    assert ViewerPolicy.eligible(false, true, false, false, false);
    assert ViewerPolicy.eligible(false, false, true, false, false);
    ViewerPolicy p = new ViewerPolicy();
    Object list = new Object(), page = new Object(), player = new Object();
    assert !p.stable(list, page, player, "a", 20, 0);
    assert !p.stable(list, page, player, "a", 0, 80);
    assert p.stable(list, page, player, "a", 0, 160);
    assert !p.stable(list, page, player, "b", 0, 240);
    assert !p.stable(list, page, new Object(), "b", 0, 320);
    assert !p.stable(list, new Object(), player, "b", 0, 400);
    assert !p.stable(new Object(), page, player, "b", 0, 480);
    assert p.claim(player, "b", 600);
    p.reset();
    assert !p.claim(player, "b", 700);
    assert p.claim(player, "c", 800);
    System.out.println("Viewer policy checks passed");
  }
}
