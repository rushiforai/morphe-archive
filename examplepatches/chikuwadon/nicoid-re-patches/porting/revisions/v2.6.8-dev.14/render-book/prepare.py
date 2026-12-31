"""Android SDK/render fixtures. Reuse the existing NG host only for shared theme/Glass boundaries."""
from pathlib import Path
import sys, subprocess, shutil
here=Path(__file__).resolve().parent;out=Path(sys.argv[1]);pkg=out/'e/e/a'
subprocess.run([sys.executable,str(here.parent/'render-ng/prepare.py'),str(out)],check=True)
for n in ('BookmarkUi268','Bookmarks268','BookmarkThumb268','BookPage268'):
    shutil.copyfile(here.parent/'java/e/e/a'/(n+'.java'),pkg/(n+'.java'))
for n in ('BookmarkTest','BookmarkHost'):
    shutil.copyfile(here/(n+'.java.in'),pkg/(n+'.java'))
f=out/'com/sauzask/nicoid/NicoidVideoFragment.java'
f.write_text('package com.sauzask.nicoid;public class NicoidVideoFragment {public String b0;public android.app.Activity A1;}')
f=out/'androidx/fragment/app/Fragment.java';f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package androidx.fragment.app;public class Fragment {}')
# Switch simulated app theme/locale, not decisions within the bookmark page.
f=pkg/'NgHost.java';s=f.read_text().replace('return j;}','return BookmarkHost.lang==1?e:BookmarkHost.lang==2?z:j;}').replace('return 0xffedeff1;','return ThemeChoice.dark?0xffedeff1:0xff17191b;').replace('return 0xff191b1e;','return ThemeChoice.dark?0xff191b1e:0xfffafafa;')
s=s.replace("t.setTextSize(px);t.setTextColor(ink(c));return t;","t.setTextSize(px);t.setTextColor(ink(c));t.setPadding(dp(c,8),dp(c,8),dp(c,8),dp(c,8));return t;")
f.write_text(s)
