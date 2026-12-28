"""Effective Google-smali dev.11 -> dev.12 deltas; each insertion fails closed on ambiguous input."""
import re
OWNED=('VideoMarks119','FollowFeed$Rows','VideoDetails','ShortsBrowser$Card','CompactFeed257','DrawerGlassD4','ModernShorts','BulkVideoActions215','ExpressiveControl264')
API='Le/e/a/PlayingRows265;->bind(Landroid/view/View;Landroid/view/View;Landroid/view/View;Ljava/lang/String;)V'
def one(s,old,new):
    if s.count(old)!=1: raise ValueError(f"required exactly one of {old[:115]!r}; found {s.count(old)}")
    return s.replace(old,new)
def method(file,signature,mutate):
    s=file.read_text()
    m=re.search(r'^\.method (?:[^\n]* )?'+re.escape(signature)+r'\n[\s\S]*?^\.end method$',s,re.M)
    if not m:raise ValueError(signature)
    file.write_text(s[:m.start()]+mutate(m.group())+s[m.end():])
def change(root):
    fp=lambda n:root/(n+'.smali')
    method(fp('VideoMarks119'),'bind(Landroid/view/View;Ljava/lang/Object;)V',
        lambda s:one(s,'    const v1, 0x7f0801d3','    invoke-static {p0, v0, p1}, Le/e/a/PlayingRows265;->nativeRow(Landroid/view/View;Landroid/view/View;Ljava/lang/String;)V\n\n    const v1, 0x7f0801d3'))
    method(fp('FollowFeed$Rows'),'getView(ILandroid/view/View;Landroid/view/ViewGroup;)Landroid/view/View;',
        lambda s:one(s,'    invoke-static {v6}, Le/e/a/CompactFeed257;->metadata(Le/e/a/FollowFeed$Holder;)V','''    iget-object v3, v6, Le/e/a/FollowFeed$Holder;->card:Landroid/widget/LinearLayout;
    iget-object v4, v6, Le/e/a/FollowFeed$Holder;->thumbnail:Landroid/widget/FrameLayout;
    iget-object v5, v2, Le/e/a/FollowFeedData$Item;->id:Ljava/lang/String;
    invoke-static {v3, v4, v3, v5}, '''+API+'''

    invoke-static {v6}, Le/e/a/CompactFeed257;->metadata(Le/e/a/FollowFeed$Holder;)V'''))
    method(fp('VideoDetails'),'videoRow(Landroid/widget/LinearLayout;Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/Runnable;)V',
        lambda s:one(s,'    invoke-static/range {p1 .. p1}, Le/e/a/VideoDetails;->thumbnail', '''    invoke-static/range {p1 .. p1}, Le/e/a/VideoDetails;->target(Lorg/json/JSONObject;)Ljava/lang/String;
    move-result-object v0
    invoke-static {v0}, Le/e/a/HistoryRules;->id(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    invoke-static {v2, v4, v2, v0}, '''+API+'''

    invoke-static/range {p1 .. p1}, Le/e/a/VideoDetails;->thumbnail'''))
    method(fp('ShortsBrowser$Card'),'bind(Le/e/a/ModernShorts$Item;)V',
        lambda s:one(s,'    iget-object v0, p0, Le/e/a/ShortsBrowser$Card;->paid:Landroid/widget/FrameLayout;', '''    iget-object v0, p0, Le/e/a/ShortsBrowser$Card;->image:Landroid/widget/ImageView;
    iget-object v1, p0, Le/e/a/ShortsBrowser$Card;->title:Landroid/widget/TextView;
    iget-object v2, p1, Le/e/a/ModernShorts$Item;->id:Ljava/lang/String;
    invoke-static {p0, v0, v1, v2}, '''+API+'''

    iget-object v0, p0, Le/e/a/ShortsBrowser$Card;->paid:Landroid/widget/FrameLayout;'''))
    # Two compact-feed toolbar icon owners are plain ImageButton on dev.11. Use the existing
    # transparent MorphCommand264 press/keyboard focus states, preserving hit targets/tooltips/glass.
    def chip(s):
        a=s.index('    new-instance v1, Landroid/util/TypedValue;')
        b=s.index('    const/16 v1, 0xc',a)
        old=s[a:b]
        if old.count('setBackgroundResource(I)V')!=1: raise ValueError('unexpected toolbar background')
        return s[:a]+'    invoke-static {v0}, Le/e/a/ExpressiveControl264;->toolbarCommand265(Landroid/view/View;)V\n\n'+s[b:]
    method(fp('CompactFeed257'),'iconButton(Landroid/content/Context;)Landroid/widget/ImageButton;',chip)
    # A hidden-but-attached drawer still runs its tree observer on every root pre-draw in dev.11.
    # Enter its existing release/dirty lane *before* resolving preferences, sampling, or capture.
    def drawer(s):
        section=s.split('->glassMaySample24(Landroid/content/Context;)Z',1)
        target=re.search(r'if-eqz v2, (:\w+)',section[1]).group(1)
        if '->release()V' not in s.split('\n    '+target+'\n',1)[1].split('return v1')[0]:raise ValueError('release target')
        a=s.index(':try_start_'); b=s.index('\n',a)
        return s[:b]+'''
    iget-object v2, p0, Le/e/a/DrawerGlassD4;->pane:Landroid/view/View;
    invoke-static {v2}, Le/e/a/ExpressiveMotion264;->visible(Landroid/view/View;)Z
    move-result v2
    if-eqz v2, '''+target+'\n'+s[b:]
    method(fp('DrawerGlassD4'),'onPreDraw()Z',drawer)

    # Route shared video multi-select affordance and Shorts icon controls through the same
    # live theme + original morph state machine; never replace content, tooltip, IDs or listeners.
    helper='    invoke-static {v0}, Le/e/a/ExpressiveControl264;->toolbarCommand265(Landroid/view/View;)V\n\n'
    def shorts(s):
        a=s.index('    new-instance p0, Landroid/graphics/drawable/RippleDrawable;');b=s.index('    .line 165',a)
        if s[a:b].count('->setBackground(')!=1: raise ValueError('Shorts background changed')
        return s[:a]+helper+s[b:]
    method(fp('ModernShorts'),'icon(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/ImageButton;',shorts)
    def bulk(s):
        a=s.index('    new-instance v1, Landroid/util/TypedValue;');b=s.index('    const-string v1, "Select multiple"',a)
        if s[a:b].count('setBackgroundResource(I)V')!=1 or s[a:b].count('setBackgroundColor(I)V')!=1: raise ValueError('bulk affordance changed')
        return s[:a]+helper+s[b:]
    method(fp('BulkVideoActions215'),'installSort(Landroid/app/Activity;Ljava/lang/Runnable;)V',bulk)
    common=fp('ExpressiveControl264'); code=common.read_text()
    if 'toolbarCommand265(' in code:raise ValueError('shared toolbar owner already exists')
    code += '''
.method static toolbarCommand265(Landroid/view/View;)V
    .registers 4
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v0
    const/4 v1, 0x0
    const/16 v2, 0x14
    invoke-static {v0, v1, v2}, Le/e/a/ExpressiveControl264;->action(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;
    move-result-object v0
    invoke-virtual {p0, v0}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V
    return-void
.end method
'''
    common.write_text(code)
