// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import java.util.*;

/** Run against base.apk, never ship the APK or a version-specific profile. */
public final class FacebookProfile {
  public static void main(String[] args) throws Exception {
    for (String apk : args) {
      Properties plan = Resolver.resolve(apk);
      ViewerIcons.apply(apk, plan);
      System.out.println(apk + " native icon profile " + plan.containsKey("iconResource"));
      for (String group : "controls origin metadata quality qualityPref reelsSurface saver pagerState".split(" "))
        if (!"resolved".equals(plan.getProperty(group + ".status")))
          throw new AssertionError(apk + " " + group);
      System.out.println("Scroll state: " + plan.getProperty("pagerStateSetter"));
      Set<String> keys = new LinkedHashSet<>();
      Set<String> owners = new HashSet<>();
      for (String role : ("bind play pause release params playing originSetter metaTitle metaOwner "
          + "metaDescription metaStoryMedia reelsSurfacePause qualitySetter evaluatorGetter "
          + "qualityPrepare qualityFormat qualityMessage evaluate saverGetter saverChanged saverEvaluatorGetter").split(" ")) {
        if (role.equals("qualityPrepare") && !plan.containsKey(role)) continue;
        String key = Objects.requireNonNull(plan.getProperty(role), role);
        keys.add(key);
        owners.add(key.split("\\|")[0]);
      }
      String activity = "com.facebook.base.activity.FbFragmentActivity";
      owners.add(activity);
      keys.add(activity + "|onCreate|(Landroid/os/Bundle;)V");
      keys.add(activity + "|onPause|()V");
      keys.add(activity + "|onUserLeaveHint|()V");
      keys.add(activity + "|dispatchTouchEvent|(Landroid/view/MotionEvent;)Z");
      try (DexIndex d = new DexIndex(new String[]{apk}, owners)) {
        for (String key : keys) {
          List<DexIndex.Method> methods = Resolver.local(d, key.split("\\|")[0]);
          if (methods.stream().filter(m -> Resolver.key(m).equals(key) && (m.access & 0x500) == 0).count() != 1)
            throw new AssertionError(key);
        }
      }
      System.out.println(apk + " verified " + keys.size() + " distinct methods");
    }
  }
}
