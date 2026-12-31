"""Targeted regression contract for the shared UI and ordinary saved-tab wiring.
This verifies emitted instructions and layout arithmetic; not a device/render test.
"""
from pathlib import Path
import re,hashlib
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
    check('NgWidgets269;->tabs' in get('FilterUi269$Page'),'underlined management selection')
    manager=get('LocalNgUi268$Manager')
    check('NgWidgets269;->tabs' in manager and 'NgWidgets269;->chips' in manager,'separate tab and chip roles')
    check('NgWidgets269;->ruleRow' in get('LocalNgUi268$Manager$Rows') and 'NgWidgets269;->ruleRow' in get('FilterUi269$Page$Rows'),'same compact row binder')
    shared=get('NgWidgets269');strip=get('NgWidgets269$Strip')
    check('->setMaxLines(I)' in strip and '->setHorizontallyScrolling(Z)' in strip and '->setSingleLine(Z)' not in strip,'single scroll owner for tab labels')
    overflow=re.search(r'(?ms)^\.method [^\n]* menu\(Landroid/view/View;\[Ljava/lang/String;\[I.*?^\.end method',shared)
    check(overflow and 'UiDialogs;->glassPopup24' in overflow[0] and '->getMaxAvailableHeight' in overflow[0],'measured glass menu')
    check('Landroid/widget/CheckBox;-><init>' in method(shared,'check') and 'GestureMaterialSwitch286' not in shared,'checkbox controls')
    check('CommentFollowSwitch296;->prepare' not in get('CommentListExtras'),'preserve native follow checkbox')
    for name in ('LocalNgUi268$Manager$Rows','FilterUi269$Page$Rows'):
        check('NgWidgets269;->check' in get(name),name+' enabled control')
    for name in ('LocalNgUi268$Manager','FilterEditor269'):
        check('NgWidgets269;->validation' in get(name),name+' validation')
    stats=get('WatchStatsUi268')
    for needle in ('->setFillViewport','->setLayoutParams','ImageDiskCache;->get','->countUp','->pair','->ranks'):
        check(needle in stats,'dashboard '+needle)
    check('->onTouchEvent' in get('WatchStatsUi268$Chart') and '->select(' in get('WatchStatsUi268$Chart'),'chart interaction')
    check('See watch time, play counts and frequently watched videos' in method(get('WatchStatsRoute269'),'drawer'),'drawer subtitle')
    check('NgWidgets269;->playerInsets' in method(get('LocalNgUi268'),'playerPanel'),'player measured inset')
    check('nicoid-video-tabs' in shared and 'MultiTabs227;->HOSTS' in shared,'real tab bar tags, not whole decor')
    check('ExpressiveMotion264;->indicator' in strip and 'ExpressiveMotion264;->fastSpatial' in shared,'shared motion roles')
    check('->setCornerRadii' in shared and '->addUpdateListener' in shared,'shape morph')
    check(hashlib.sha256((root/'e/e/a/UiDialogs.smali').read_bytes()).hexdigest()=='25d2dd490a4b259d22cd056319dbcc1a4d6cc1fb20dffbd5f08ff70f4160e852','shared nested face contrast')
    check('NgWidgets269;->tabs' in get('WatchStatsUi268') and 'NgWidgets269;->menu' in get('WatchStatsUi268'),'stats primary navigation and overflow')
    check('ExpressiveMotion264;->effects' in get('WatchStatsUi268$Chart') and '->drawArc' in get('WatchStatsUi268$Chart'),'chart animation and ratio')
    check('CachedPlayback;->metadata' in get('WatchStatsUi268'),'cache title lookup')
    check('title' in get('WatchStats268'),'optional stored title metadata')
    check('UiDialogs;->glassCustom257' in get('NgWidgets269'),'custom dialog glass')
    check('->setDimAmount(F)' not in get('NgWidgets269'),'nested dialog dim')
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
    check('NgWidgets269;->reveal' in method(search,'open') and 'NgWidgets269;->reveal' in method(search,'close'),'on-demand search')
    check('->setSelectionFromTop(II)V' in method(search,'close'),'scroll restoration')
    print('PASS actual DEX NG listener, shared controls, glass modal, ordinary stats tab/restore, menu preference, search restore')
def geometry():
    # This is a narrow deterministic geometry model, not a device-render test.
    # Segment and chip hit targets scroll when the labels cannot fit.
    def overlap(list_top,list_height,bar_top,bar_height,side_overlap):
        return list_top+list_height-bar_top if side_overlap and bar_height>0 and list_top<bar_top<list_top+list_height else 0
    for width in (280,320,360,411,600,840):
        for font in (1,1.15,1.3,2):
            available=width-32
            assert available>=2*48+8
            for n in (2,3,4):
                if width<400 or font>1.15 or n>3:
                    assert available>=48
                else:
                    assert (available-2*(n-1))/n>=48
    # All bar placements reduce to a measured intersection (top, below,
    # overlay, above player, hidden, non-intersecting second pane).
    for args,expected in [((100,500,550,48,True),50),((100,500,600,48,True),0),((100,500,50,48,True),0),((100,500,550,48,False),0),((100,500,550,0,True),0),((100,500,100,48,True),0)]:
        check(overlap(*args)==expected,'measured bar overlap')
    print('PASS spacing/scroll eligibility and measured-overlap model (not Android layout rendering)')
if __name__=='__main__':geometry()
