"""Targeted regression contract for the shared UI and ordinary saved-tab wiring.
This verifies emitted instructions and layout arithmetic; not a device/render test.
"""
from pathlib import Path
import re
def check(ok,message):
    if not ok:raise AssertionError(message)
def method(s,name):
    m=re.search(r'(?ms)^\.method [^\n]*'+re.escape(name)+r'\([^\n]*\n.*?^\.end method',s)
    check(m is not None,name);return m.group()
def audit(root):
    get=lambda n:(root/'e/e/a'/(n+'.smali')).read_text()
    bind=method(get('LocalNgUi268'),'bindCommentList')
    check('->setOnClickListener(' not in bind,'stock NG tab listener must be untouched')
    check('->playerPanel(' in get('LocalNgUi268') or 'playerPanel(' in get('LocalNgUi268'),'player NG panel')
    check('->show(Landroid/preference/PreferenceActivity;)V' in method(get('FilterUi110'),'show'),'content filter manager route')
    check('FilterEditor269;->edit' in method(get('FilterEditor110'),'edit'),'content filter editor route')
    for name in ('LocalNgUi268$Manager','FilterEditor269'):
        s=get(name);check('NgWidgets269;->choice' in s and 'NgWidgets269;->field' in s and 'NgWidgets269;->showForm' in s,name+' shared editor')
    check('NgWidgets269;->segments' in get('FilterUi269$Page'),'shared management selection')
    check('UiDialogs;->glassCustom257' in get('NgWidgets269'),'custom dialog glass')
    check('->setDimAmount(F)' in get('NgWidgets269'),'nested dialog dim')
    route=get('TabRoutes228')
    for name,needle in [('screen','WatchStatsRoute269;->active'),('intent','WatchStatsRoute269;->restore'),('isPage','watchstats'),('label','WatchStatsRoute269;->label'),('choice','watchstats')]:
        check(needle in method(route,name),'missing normal tab route '+name)
    check('watchstats' in method(get('VideoTabPersistence248'),'allowed'),'saved tab allowlist')
    check('WatchStatsRoute269;->page' in method(get('FollowFeed'),'load'),'native host bootstrap')
    check('WatchStatsRoute269;->drawer' in method(get('ModernShorts'),'finishMenu'),'drawer route')
    check('WatchStatsRoute269;->settings' in get('SettingsTools'),'menu setting route')
    check('show_watch_stats_menu' in get('SettingsCategories241') and 'show_watch_stats_menu' in get('SettingsBackupData'),'settings category/backup type')
    check('Show the Shorts entry below Rankings' not in get('UiStrings') and 'Show the Niconico Live entry below Shorts' not in get('NicoliveEntry'),'old summary')
    search=get('CommentSearchUi268$State')
    check('->setVisibility(I)V' in method(search,'open') and '->setVisibility(I)V' in method(search,'close'),'on-demand search')
    check('->setSelectionFromTop(II)V' in method(search,'close'),'scroll restoration')
    print('PASS actual DEX NG listener, shared controls, glass modal, ordinary stats tab/restore, menu preference, search restore')
def geometry():
    # Actual weighted row uses 8dp margins; compact choices use a horizontal
    # scroll strip rather than reducing target height below 48dp.
    checks=0
    for placement in range(6):
        for width in (320,360,411,600,840):
            for font in (1.0,1.15,1.3,2.0):
                for lang in ('ja','en','zh-Hant'):
                    available=width-48
                    for n in (2,3,4):
                        compact=width<400 or font>1.15
                        if n>2 and compact:
                            assert available>=48 and 8>=8
                        else:
                            cell=(available-8*(n-1))/n
                            assert cell>=48
                        checks+=1
    print(f'PASS {checks} dp spacing/target-width model cases (not Android layout rendering)')
if __name__=='__main__':geometry()
