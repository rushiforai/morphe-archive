"""NicoRepo search ownership and the shared queue's playlist entry point."""
from pathlib import Path
import re

OWNED=('FollowFeed','LocalPlaylists','MenuOptions119','QueueUi120')

def method(s,name):
    hit=re.findall(r'(?ms)^\.method [^\n]*\b'+re.escape(name)+r'\([^\n]*\n.*?^\.end method\n',s)
    if len(hit)!=1: raise ValueError((name,len(hit)))
    return hit[0]

def replace(s,a,b):
    if s.count(a)!=1: raise ValueError(('anchor',a[:150],s.count(a)))
    return s.replace(a,b)

def change(root):
    def edit(n,f):
        p=root/(n+'.smali');s=p.read_text(); t=f(s)
        if s==t: raise ValueError(n)
        p.write_text(t)
    def feed(s):
        a=method(s,'appendSearch259')
        start=a.index('    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()')
        end=a.index('    const/16 v3, 0x5f52')
        b=a[:start]+'''    if-eqz p1, :cond_33

    invoke-static {p0}, Le/e/a/FollowFeed;->searchPageD11(Landroid/app/Activity;)Z
    move-result v0
    if-nez v0, :search_page_d11
    const/16 v3, 0x5f52
    invoke-interface {p1, v3}, Landroid/view/Menu;->removeItem(I)V
    return-void

    :search_page_d11
    const/4 v2, 0x0

'''+a[end:]
        s=replace(s,a,b)
        a=method(s,'openSearch259')
        start=a.index('    invoke-static {p0}, Le/e/a/TabRoutes228;->screen')
        end=a.index('    if-eqz v0, :cond_1d')
        s=replace(s,a,a[:start]+'''    invoke-static {p0}, Le/e/a/FollowFeed;->searchPageD11(Landroid/app/Activity;)Z
    move-result v0

'''+a[end:])
        return s+'''
.method static searchPageD11(Landroid/app/Activity;)Z
    .registers 4

    const/4 v0, 0x0
    if-eqz p0, :not_feed
    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
    move-result-object v1
    if-eqz v1, :not_feed
    const-string v2, "nicoid_followed_channels"
    invoke-virtual {v1, v2, v0}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z
    move-result v2
    if-nez v2, :not_feed
    const-string v2, "nicoid_creator_followers"
    invoke-virtual {v1, v2}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z
    move-result v2
    if-nez v2, :not_feed
    const-string v2, "nicoid_creator_series"
    invoke-virtual {v1, v2}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z
    move-result v2
    if-nez v2, :not_feed
    invoke-static {p0}, Le/e/a/TabRoutes228;->screen(Landroid/app/Activity;)Ljava/lang/String;
    move-result-object v1
    const-string v2, "nicorepo"
    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    :not_feed
    return v0
.end method
'''
    edit('FollowFeed',feed)
    def playlist(s):
        a=method(s,'options')
        b=replace(a,'    :cond_4f\n    const-string v1, "Create playlist"','''    :cond_4f
    invoke-static {p0, p1}, Le/e/a/MenuOptions119;->playlistQueueD11(Landroid/app/Activity;Landroid/view/Menu;)V

    const-string v1, "Create playlist"''')
        return replace(s,a,b)
    edit('LocalPlaylists',playlist)
    def menu(s):
        a=method(s,'menu')
        # Same localization helper in all menu and dialog entry points.
        b=replace(a,r'''    const-string/jumbo v2, "\u518d\u751f\u30ad\u30e5\u30fc"

    invoke-static {v2}, Le/e/a/UiStrings;->translate(Ljava/lang/String;)Ljava/lang/String;
''','''    invoke-static {p0}, Le/e/a/MenuOptions119;->queueTitleD11(Landroid/content/Context;)Ljava/lang/String;
''')
        # A delayed generic overflow hook must not add a second or misplaced item.
        b=replace(b,'    .registers 7\n','''    .registers 7

    invoke-static {p0}, Le/e/a/LocalePatch215;->isActivePlaylist(Landroid/app/Activity;)Z
    move-result v0
    if-eqz v0, :generic_queue_d11
    return-void

    :generic_queue_d11
''')
        s=replace(s,a,b)
        return s+'''
.method static queueTitleD11(Landroid/content/Context;)Ljava/lang/String;
    .registers 4
    const-string/jumbo v0, "\u518d\u751f\u30ea\u30b9\u30c8"
    const-string v1, "Playback queue"
    const-string/jumbo v2, "\u64ad\u653e\u4f47\u5217"
    invoke-static {p0, v0, v1, v2}, Le/e/a/LocalPlaylists;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    return-object v0
.end method

.method static playlistQueueD11(Landroid/app/Activity;Landroid/view/Menu;)V
    .registers 7
    const/16 v0, 0x46de
    invoke-interface {p1, v0}, Landroid/view/Menu;->removeItem(I)V
    invoke-static {p0}, Le/e/a/MenuOptions119;->queueTitleD11(Landroid/content/Context;)Ljava/lang/String;
    move-result-object v1
    const/4 v2, 0x0
    invoke-interface {p1, v2, v0, v2, v1}, Landroid/view/Menu;->add(IIILjava/lang/CharSequence;)Landroid/view/MenuItem;
    move-result-object v3
    new-instance v4, Le/e/a/MenuOptions119$$ExternalSyntheticLambda19;
    invoke-direct {v4, p0}, Le/e/a/MenuOptions119$$ExternalSyntheticLambda19;-><init>(Landroid/app/Activity;)V
    invoke-interface {v3, v4}, Landroid/view/MenuItem;->setOnMenuItemClickListener(Landroid/view/MenuItem$OnMenuItemClickListener;)Landroid/view/MenuItem;
    invoke-interface {v3, v2}, Landroid/view/MenuItem;->setShowAsAction(I)V
    return-void
.end method
'''
    edit('MenuOptions119',menu)
    def dialog(s):
        a=method(s,'show')
        return replace(s,a,replace(a,r'''    const-string/jumbo v2, "\u518d\u751f\u30ad\u30e5\u30fc"

    invoke-static {v2}, Le/e/a/UiStrings;->translate(Ljava/lang/String;)Ljava/lang/String;
''','''    iget-object v2, v0, Le/e/a/QueueUi120;->context:Landroid/content/Context;
    invoke-static {v2}, Le/e/a/MenuOptions119;->queueTitleD11(Landroid/content/Context;)Ljava/lang/String;
'''))
    edit('QueueUi120',dialog)
