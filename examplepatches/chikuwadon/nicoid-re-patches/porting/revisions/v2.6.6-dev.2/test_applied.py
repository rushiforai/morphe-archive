"""Current APK regression gates. Input is a directory of baksmali smali* trees."""
import re
import sys
from pathlib import Path


def read(name):
    files = list(Path(sys.argv[1]).glob('smali*/'+name+'.smali'))
    if len(files) != 1:
        raise ValueError(name)
    return files[0].read_text()


def check(ok, what):
    if not ok:
        raise ValueError(what)


pager = read('androidx/viewpager/widget/ViewPager')
method = re.search(r'\.method public a\(II\).*?\.end method', pager, re.S).group()
branch = method.split('->a(Ljava/lang/String;)Landroidx/fragment/app/Fragment;')[1]
branch = branch.split('->a(Landroidx/fragment/app/Fragment;)Ld/k/a/o;')[0]
guards = re.findall(r'instance-of v5, v[14], (\S+)\s+if-eqz v5, (:\w+)', branch)
check([g[0] for g in guards] == ['Le/e/a/k3;', 'Lcom/sauzask/nicoid/NicoidCommentListFragment;',
       'Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;'], 'restored menu guards')
end, menu, skip = [g[1] for g in guards]
check(end == skip and menu != end, 'wrong branch target')
check(branch.index('CommentPlayback264;->bind') < branch.index('\n    '+menu+'\n') <
      branch.index('Le/e/a/k3;->k:') < branch.index('->a0:Le/e/a/l3/g;') <
      branch.index('\n    '+end+'\n'), 'restored callback ordering')
check(method.count('->a0:Le/e/a/l3/g;') == 2, 'new and restored callbacks')
buttons = read('com/sauzask/nicoid/NicoidVideoPlayerMenuFragment')
check(all('NicoidVideoPlayerMenuFragment$'+x+';' in buttons for x in 'gh'), 'playback buttons')

resume = read('e/e/a/ThemeChoice$1').split('.method public onActivityResumed')[1].split('.end method')[0]
check('ThemeChoice$Refresh;-><init>' in resume and 'View;->post(' in resume, 'theme update')
refresh = read('e/e/a/ThemeChoice$Refresh')
check(refresh.index('->isFinishing()') < refresh.index('->isDestroyed()') <
      refresh.index('Activity;->recreate()V'), 'safe refresh')
history = read('e/e/a/HistorySupport')
check('nicoid_history_posted' in history and 'VideoCounts;->setText' in history and
      '->setTextColor(I)' in history and '->setVisibility(I)' in history, 'separate posted date')
print('PASS applied menu restore, theme lifecycle and history date binding')
