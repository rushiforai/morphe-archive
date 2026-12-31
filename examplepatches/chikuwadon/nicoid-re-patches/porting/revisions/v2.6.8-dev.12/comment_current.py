"""Run the existing actual comment/FPS regression on the current bundle.

The settings transport now calls the real FeatureBackup272 on the ordinary
FPS path. Add only that emitted class to the historic projection and make
the unrelated new feature branches fail if ever reached in this FPS suite.
Do not alter the older test cases or the six expected round trips.
"""
from pathlib import Path
import importlib.util

OLD=Path(__file__).resolve().parent.parent/'v2.6.7-dev.2/comment/verify.py'
spec=importlib.util.spec_from_file_location('comment_compat267',OLD)
verify=importlib.util.module_from_spec(spec);spec.loader.exec_module(verify)
project=verify.legacy.project
def with_current_backup(data,out,owners,include_nested=False):
    selected=set(owners)
    if 'e/e/a/SettingsBackupData' in selected:
        selected.add('e/e/a/FeatureBackup272')
    return project(data,out,selected,include_nested=include_nested)
verify.legacy.project=with_current_backup

verify.STUBS.update({
    'e/e/a/Bookmarks268.java':'''package e.e.a;
      final class Bookmarks268 {
        static boolean isBackupKey(String k){throw new AssertionError("bookmark branch in FPS-only suite");}
        static void validateBackup(String k,Object v){throw new AssertionError("bookmark branch in FPS-only suite");}
      }''',
    'e/e/a/SeriesProgress268.java':'''package e.e.a;
      final class SeriesProgress268 {
        static void validateBackup(String k,Object v){throw new AssertionError("series branch in FPS-only suite");}
      }''',
    'e/e/a/LocalNgStore268.java':'''package e.e.a;
      final class LocalNgStore268 {
        static void validateBackup(String k,Object v){
          if (!"comment_fps".equals(k) && !"tab_switch_keep_playing".equals(k))
            throw new AssertionError("unrelated setting in FPS-only suite");
        }
      }'''
})
if __name__=='__main__':verify.main()
