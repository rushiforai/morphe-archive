"""Final emitted-code contract for local bookmarks and series progression.

No synthetic UI or device-performance claim. Called on the actual selected DEX
disassembly already produced by verify.py; no new dependencies or DEX build.
"""
import re
from pathlib import Path

def audit_features(helper,native):
    def need(ok,msg):
        if not ok: raise AssertionError("local library contract: "+msg)
    def get(n,root=helper):
        return (Path(root)/((n if "/" in n else "e/e/a/"+n)+".smali")).read_text()
    def methods(n,m,root=helper):
        src=get(n,root)
        matches=re.findall(r'(?ms)^\.method (?:[^\n]*[ \t])?'+re.escape(m)+r'\([^\n]*\n.*?^\.end method',src)
        need(matches,n+" "+m+" method")
        return matches
    def contains(n,m,*parts,root=helper):
        need(any(all(p in body for p in parts) for body in methods(n,m,root)),n+" "+m+" "+str(parts))
    def ordered(n,m,*parts,root=helper):
        for body in methods(n,m,root):
            i=0
            for p in parts:
                i=body.find(p,i)
                if i<0: break
                i+=len(p)
            else:return
        need(False,n+" "+m+" order "+str(parts))
    def added(n,m,owner,call):
        contains(n,m,"Le/e/a/"+owner+";->"+call+"(")
    # Existing native adapter paths, not a detached view overlay. Stock comment
    # opens first; the same existing pager attaches a real Fragment then rebuilds.
    video="com/sauzask/nicoid/NicoidVideoFragment$c0"
    ordered(video,"run","NicoidCommentListFragment;","Le/e/a/k3;->a(Ljava/lang/Class;","PagerSlidingTabStrip;->setShouldExpand(Z)V","Le/e/a/BookPage268;","BookmarkUi268;->title(","Le/e/a/k3;->a(Ljava/lang/Class;",root=native)
    body="".join(methods(video,"run",native))
    need(len(re.findall(r"const-class[^\n]*Le/e/a/BookPage268;",body))==1,"one native bookmark page addition")
    pager=get("androidx/viewpager/widget/ViewPager",native)
    need(pager.count("Le/e/a/BookPage268;->bind(")==2 and "LocalNgUi268;->bindPlayerOwner(" in pager and "Le/e/a/k3;->k:" in pager,"owner for real child and retained NG")
    need(".super Landroidx/fragment/app/Fragment;" in get("BookPage268"),"real Fragment")
    contains("BookPage268","a","BookmarkUi268$Pane;->bind(")
    added("Media3VideoPlayer","bindProgress","BookMarkers268","bind")
    mark=get("BookMarkers268")
    need("Landroid/view/ViewOverlay;->add(Landroid/graphics/drawable/Drawable;)" in mark and "Landroid/view/ViewOverlay;->remove(Landroid/graphics/drawable/Drawable;)" in mark,"owned touch-transparent markers")
    need("Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V" in mark and "->drawRect(" not in mark,"small round bookmark markers")
    need(not any(x in mark for x in ("->setThumb(","->setProgressDrawable(","->setOnTouchListener(","->postDelayed(")),"no replacement seekbar or polling")
    contains("BookPlayback268","seek","Media3VideoPlayer;->seekTo(J)V")
    seek="".join(methods("BookPlayback268","seek"))
    need(not any(x in seek for x in (";->start(", ";->play(", ";->pause(")),"preserve play/pause on bookmark seek")
    contains("BookPlayback268","open","playposition","VideoTabInlineController248;->startFromList(", "MultiTabs227$Host;->select(")
    ordered("VideoTabInlineController248","install","TabNativeD7;->bind(","BookPlayback268;->mounted(")
    added("QueueSession265","bind","BookPlayback268","bound")
    added("QueueSession265","released","BookPlayback268","released")
    ordered("QueueSession265","state","CastQueue265;->active(","SeriesProgress268;->playerState(","BookPlayback268;->state(","QueueSession265$State;->playing:")
    contains("Bookmarks268","validateBackup","Bookmarks268;->read(")
    need("Landroid/util/JsonReader;" in get("Bookmarks268"),"strict bounded bookmark reader")
    need("FeatureBackup272;->LOCK:Ljava/lang/Object;" in get("Bookmarks268"),"store shares restore lock")
    # Progress is based on official metadata and explicit completion; no session timer.
    contains("SeriesProgress268","playerState","QueueSession265$State;->ownerEpoch:","SessionOrder265;->playEpoch(", "VideoTabInlineController248;->engineD7(","SeriesProgress268;->ended(")
    contains("SeriesProgress268","fetch","https://nvapi.nicovideo.jp/v1/playlist/series/","VideoDetails;->request(","SeriesProgress268;->mergePage(")
    need("Landroid/util/JsonReader;" in get("SeriesProgress268"),"strict series reader")
    series=get("SeriesProgress268")
    need("FeatureBackup272;->LOCK:Ljava/lang/Object;" in series and "SeriesProgress268;->MARKS" not in get("BookMarkers268"),"synchronized restore and separate progress state")
    contains("VideoDetails","renderSeries","SeriesProgressUi268;->header(")
    need("SeriesProgress268;->observe(" in get("VideoDetails"),"official membership")
    contains("VideoDetails$SeriesPage","<init>","SeriesProgressUi268;->mount(")
    contains("VideoDetails$SeriesPage","load","SeriesProgressUi268$Section;->start(")
    need("SeriesProgressUi268;->named(" in get("CreatorPage"),"creator series path")
    # Exact two local native pages; old statistics route is absent in all code.
    for m,c in (("addLabels","labels"),("choice","choice"),("intent","restore"),("isPage","isPage"),("label","label"),("sameNativePage97","same"),("screen","screen")):
        added("TabRoutes228",m,"LocalLibraryRoutes272",c)
    ordered("TabRoutes228","addLabels","Dev132;->addRankingLabel(","LocalLibraryRoutes272;->labels(")
    added("VideoTabPersistence248","allowed","LocalLibraryRoutes272","isPage")
    added("ModernShorts","finishMenu","LocalLibraryRoutes272","drawer")
    added("FollowFeed","load","LocalLibraryRoutes272","page")
    added("FollowFeed","appendSearch259","LocalLibraryRoutes272","active")
    added("TabSymbols213","badge","LocalLibraryRoutes272","badge")
    added("TabSymbols213","describeExtra269","LocalLibraryRoutes272","describe")
    added("TabSymbols213","drawExtra269","LocalLibraryRoutes272","drawBadge")
    lib=get("LocalLibraryRoutes272")
    need(all(t in lib for t in ("videobookmarks","registeredseries","BookmarkUi268;->global(","SeriesProgressUi268;->global(")),"two distinct local pages")
    need(not any(t in lib for t in ("Ljava/net/","Lokhttp","Landroid/webkit","VideoDetails;->request(","NetworkTask;->start(")),"no private network in routing")
    # The old general backup path is preserved, with dynamic strict type admission.
    ordered("SettingsBackupData","encode","FeatureBackup272;->exportTypes(","PlaybackPreferences;->normalizeExport(","FeatureBackup272;->known(")
    ordered("SettingsBackupData","decode","FeatureBackup272;->known(","FeatureBackup272;->type(","FeatureBackup272;->validate(","Ljava/util/Map;->put(")
    contains("FeatureBackup272","validate","Bookmarks268;->validateBackup(","SeriesProgress268;->validateBackup(","LocalNgStore268;->validateBackup(")
    ordered("PlaylistBackup213$0","call","FeatureBackup272;->LOCK:","monitor-enter","PlaylistBackup213;->lambda$restore$0(","SeriesProgress268;->restored(","monitor-exit")
    lock="".join(methods("PlaylistBackup213$0","call"))
    need(".catchall" in lock and lock.count("monitor-exit")==2,"lock released on failure")
    contains("SeriesProgress268","verifyIdentity","series","value","type","Unexpected series ID")
    contains("SeriesProgress268","fetch","->verifyIdentity(","ownerName","meta","->owner:")
    contains("SeriesLibraryUi268$Cell","render","->owner:")
    contains("SeriesProgressUi268$Section","display","->owner:")
    contains("NgWidgets269","feedback","->setCornerRadius(","->setForeground(","RippleDrawable")
    contains("NgWidgets269","flatAction","ExpressiveControl264;->action(")
    contains("NgWidgets269$RuleRow","onTouchEvent","->held:Z","->setAction(","->recycle(")
    need("->setOnItemClickListener(" not in get("LocalNgUi268$Manager") and "->setOnItemLongClickListener(" not in get("LocalNgUi268$Manager"),"single NG selection owner")
    contains("BookmarkUi268$Pane$Cell","metadata","->owner:","->seconds:","ThumbnailCorners;->load(")
    contains("BookmarkUi268$Pane$Cell","bindRow","->rotation(","->glyph(")
    need("VideoMetadata192;->watch(" in get("BookmarkMeta269") and "QueueMetadata265;->remember(" in get("BookmarkMeta269"),"metadata fallback")
    ordered("com/sauzask/nicoid/NicoidVideoPlayerMenuFragment","a","PlayerPanel310;->bind(","PlayerSave269;->ensure(",root=native)
    contains("PlayerSave269","ensure","nicoid-save-mp4-116","PlayerPanel310;->addSave(","MenuOrigin265;->install(")
    need("DownloadUi115;->choose(" in get("PlayerSave269"),"save format chooser")
    contains("VideoTabInlineController248","fromFeed257","com.sauzask.nicoid.NicoidCacheManagerActivity")
    contains("LocalNgUi268$Manager","render","->selecting:Z","->setEnabled(")
    contains("LocalNgUi268$Manager","more","Exit selection","Clear selection","->selecting:Z")
    contains("NgWidgets269$RuleRow","bind","ControlChrome270;->neutral(","->setBackground(")
    contains("ControlChrome270","circle","GradientDrawable;->setShape(","RippleDrawable;-><init>(")
    contains("ControlChrome270","glyph","IconMotion265;->wrap(")
    contains("ControlChrome270","nativeIcon","IconMotion265;->wrap(","ControlChrome270;->circle(")
    contains("PressFeedback","apply","ControlChrome270;->nativeIcon(")
    contains("androidx/appcompat/app/AppCompatDelegateImpl$j","a","ControlChrome270;->tooltip(",root=native)
    need("Lcom/sauzask/nicoid/NicoidNGListFragment;" not in body,"NG tab is not mounted at startup")
    contains("com/sauzask/nicoid/NicoidVideoFragment","a","->toggleNg271()V",root=native)
    contains("e/e/a/k3","toggleNg271","->remove(I)","->setAdapter(","->setViewPager(",root=native)
    contains("e/e/a/k3","stableId271","->ngIndex271()I","0x6e670001",root=native)
    contains("androidx/viewpager/widget/ViewPager","a","->stableId271(I)J",root=native)
    contains("SeriesLibraryUi268$Cell","render","->fetchCount(")
    contains("NgWidgets269","connectedAction","->setCornerRadii(","IconMotion265;->wrap(")
    contains("NgWidgets269$RuleRow","bind","ColorDrawable;-><init>(I)V")
    contains("BookmarkUi268$Pane$Cell","bindRow","ColorDrawable;-><init>(I)V","->timeLabel:")
    need("PlaylistRepair268;->unfiled(" in get("PlaylistRecoveryUi268"),"explicit unfiled action")
    contains("PlaylistRepair268","unfiled","LocalPlaylistData;->delete(","Lorg/json/JSONObject;->put(","LocalPlaylistData;->folder(")
    contains("LocalPlaylists","confirmFolderDelete","PlaylistRecoveryUi268;->deletePlaylist(")
    contains("SeriesProgressUi268","metrics","->rows:","->size()I","->done:")
    need("PlaylistRepair268;->reset(" in get("PlaylistRecoveryUi268"),"explicit playlist reset")
    need("->group:Ljava/lang/String;" in get("PlaylistRecoveryUi268") and "->folder:Ljava/lang/String;" in get("PlaylistRecoveryUi268"),"reset group and folder navigation")
    need("FeedVideoMenu266;->open(" in get("SeriesProgressUi268$RowUi"),"series long-press common menu")
    for name in ("LocalNgUi268$Manager","FilterUi269$Page","BookmarkUi268$Pane"):
        need("trash" in get(name),"multi-select trash "+name)
    need("ControlChrome270;->neutral(" in get("NgWidgets269"),"theme-normal chip fill")
    print("PASS dev.12 explicit reset, shared long press, action glyphs")
    print("PASS dev.11 rectangular selection, reversible unfiled membership, native NG toggle, fetched-scope progress")
    print("PASS dev.10 cache bridge, explicit NG selection state, circular ripple, vector motion and tooltip route")
    print("PASS dev.9 native menu/save, series object ID, row gesture, metadata and motion")
    print("PASS actual emitted local-bookmark/series native route, overlay/seek, guarded progress, dynamic backup validation and atomic import hooks")
