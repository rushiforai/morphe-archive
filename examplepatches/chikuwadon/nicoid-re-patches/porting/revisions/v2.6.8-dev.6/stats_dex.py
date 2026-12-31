"""Additional emitted-DEX contracts for the statistics page; not a device/UI assertion."""
from pathlib import Path
import re

def audit_stats(root):
    package=Path(root)/'e/e/a'
    def source(name):
        return (package/(name+'.smali')).read_text()
    def body(cls,name):
        s=source(cls)
        match=re.search(r'(?ms)^\.method (?:[^\n]* )?'+re.escape(name)+r'\([^\n]*\n.*?^\.end method',s)
        if not match: raise AssertionError('missing stats owner '+cls+'.'+name)
        return match[0]
    def contains(s,parts,scope):
        for part in parts:
            if part not in s: raise AssertionError('stats '+scope+' missing '+part)
    ui,pg='WatchStatsUi268','WatchStatsUi268$Page'
    page=source(pg); charts=source(ui+'$Chart')
    contains(body(ui,'page'),('WatchStatsUi268$Page;-><init>','WatchStatsUi268$Page;->build()'), 'real page factory')
    contains(body(pg,'build'),('NgWidgets269;->tabs','WatchStatsPager270;-><init>','NgWidgets269;->playerInsets','->setLayoutParams('),'five-tab host')
    contains(body(pg,'page'),('->setFillViewport','WatchStatsUi268;->dashboard'),'scrollable real page')
    contains(source(ui),('"Overview"','"Trends"','"Content"','"Playback"','"Rankings"'),'5 sections')
    contains(body(ui,'dashboard'),('->countUp(', '->pair(', '->chart(', '->dim(', '->ranking(', '->heat(', '->histogram('),'measured dashboard')
    contains(page,('NgWidgets269;->menu','SearchRange;->picker','NgWidgets269;->check','WatchStatsExport270;->open'),'settings/overflow/calendar/export')
    contains(body(pg,'refreshData'),('WatchStats268;->entries','WatchStats268;->loading','WatchStats268;->unreadable','WatchStats268;->contentVersion','Ljava/util/concurrent/ExecutorService;->execute'),'lifecycle snapshot')
    contains(body(pg,'onSaveInstanceState'),('->putIntArray','->putBundle'),'scroll and chart save')
    contains(body(pg,'onRestoreInstanceState'),('->getIntArray','->getBundle','WatchStatsPager270;->mount'),'scroll and chart restore')
    contains(body(pg,'revealSelected'),('HorizontalScrollView;->','->scrollTo('),'narrow selected tab remains visible')
    contains(body(ui,'ranking'),('VideoRows191;->metadata','->cached(','->progress('),'ranking row')
    contains(source(ui),('CachedPlayback;->metadata','ImageDiskCache;->get','LiveLinkEntry268;->fromInput','VideoDetails;->open','ChannelPage;->launch'),'cache-only imagery and routes')
    contains(charts,('->onTouchEvent(', '->select(', 'ExpressiveMotion264;->effects','->drawArc(','->drawCircle(','->drawLine(','->onMeasure('),'responsive charts')
    contains(source(ui+'$Heat'),('->drawRoundRect(','->choose(', '->announceForAccessibility('),'heat/calendar interaction')
    contains(source('WatchStatsReport270'),('WatchStats268$Entry;->playedRanges','WatchStats268$Entry;->coverageLimited','WatchStats268$Entry;->run','WatchStats268$Entry;->speedMilli'),'real observations')
    contains(body('WatchStatsRoute269','drawer'),('Watch time and viewing trends',),'two-line sidebar')
    pager='WatchStatsPager270'
    contains(body('TabPager233','touch'),('WatchStatsPager270;->childOwns',),'outer pager')
    contains(body(pager,'childOwns'),('TabPager233;->destroy','->getRawX','->getRawY','->getScaledTouchSlop'),'inner/outer arbitration')
    contains(body(pager,'dispatchTouchEvent'),('->getPointerCount','->getXVelocity','->finish(','->drag('),'gesture ownership')
    contains(body(pager,'drag'),('->setTranslationX','WatchStatsPager270$Screens;->position'),'finger-followed page and underline')
    contains(body(pager,'finish'),('ExpressiveMotion264;->fastSpatial','ExpressiveMotion264;->startEnabled'),'accessible motion')
    contains(body(pager,'stripOwns'),('->canScrollHorizontally',),'scrollable horizontal controls before page swipe')
    for m in ('childOwns','dispatchTouchEvent'):
        contains(body(pager,m),('->stripOwns(', '->stripAt('),'nested selector: '+m)
    ex=source('WatchStatsExport270')
    contains(ex,('android.intent.action.CREATE_DOCUMENT','WatchStats268;->exportRows','->openOutputStream','android.intent.category.OPENABLE'),'bounded SAF transport')
    if 'android.intent.action.SEND' in page or 'android.intent.extra.TEXT' in page: raise AssertionError('stats raw binder share')
    print('PASS emitted stats factory, 5-tab UI/state/measurements/charts, ranks/cache/routes, gesture arbitration and streamed SAF export')
