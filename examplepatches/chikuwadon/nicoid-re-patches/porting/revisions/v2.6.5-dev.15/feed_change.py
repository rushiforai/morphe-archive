"""Dev.14 actual FollowFeed delta. Do not mutate shared Swipe/Tabs or network owners."""
import re
OWNED = ('FollowFeed', 'FollowFeed$Rows')
TARGET = 'Le/e/a/NicoRepoPrefs265;'
def once(s, old, new):
    if s.count(old)!=1: raise ValueError('expected unique anchor: '+old[:140])
    return s.replace(old,new)
def edit(root, owner, signature, transform):
    p=root/(owner+'.smali')
    src=p.read_text()
    ms=list(re.finditer(r'^\.method (?:[^\n]* )?'+re.escape(signature)+r'\n[\s\S]*?^\.end method$',src,re.M))
    if len(ms)!=1:raise ValueError(f'{owner}:{signature}, {len(ms)} matches')
    m=ms[0];p.write_text(src[:m.start()]+transform(m.group())+src[m.end():])
def change(root):
    def load(s):
        # Preserve v2 as the initial zero used by unrelated geometry/labels, and v7 later
        # still contains the original Gravity.CENTER_VERTICAL. No animated user selection
        # at construction; bind the restored category as the root's initial cache entry.
        s=once(s,'    aput-object v0, v6, v2', '''    invoke-static {p0}, '''+TARGET+'''->restore(Landroid/content/Context;)I
    move-result v7
    iput v7, v0, Le/e/a/FollowFeed$State;->filter:I
    aput-object v0, v6, v7''')
        return once(s,'    iput-object v6, v0, Le/e/a/FollowFeed$State;->swipe:Le/e/a/Ui110$Swipe;', '''    iget v8, v0, Le/e/a/FollowFeed$State;->filter:I
    iput v8, v6, Le/e/a/Ui110$Swipe;->selected:I
    iput-object v6, v0, Le/e/a/FollowFeed$State;->swipe:Le/e/a/Ui110$Swipe;''')
    def select(s):
        return once(s,'    invoke-virtual {v0, p2}, Le/e/a/Ui110$Tabs;->select(I)V', '''    invoke-virtual {v0, p2}, Le/e/a/Ui110$Tabs;->select(I)V

    invoke-static {p0, p2}, '''+TARGET+'''->save(Landroid/content/Context;I)V''')
    def row(s):
        # Recycled headers use adapter position on every bind: only the first displayed
        # header adjacent to the status bar has 8dp before it, later date sections 16dp.
        old='''    :goto_92
    iget-object v4, v0, Le/e/a/FollowFeed$Rows;->a:Landroid/app/Activity;'''
        return once(s,old,'''    :goto_92
    move/from16 v3, p1
    if-nez v3, :feed_later_day265
    const/16 v3, 0x8
    goto :feed_day_inset265
    :feed_later_day265
    const/16 v3, 0x10
    :feed_day_inset265
    const/16 v7, 0x8

    iget-object v4, v0, Le/e/a/FollowFeed$Rows;->a:Landroid/app/Activity;''')
    edit(root,'FollowFeed','load(Landroid/app/Activity;)V',load)
    edit(root,'FollowFeed','select(Landroid/app/Activity;Le/e/a/FollowFeed$State;I)V',select)
    edit(root,'FollowFeed$Rows','getView(ILandroid/view/View;Landroid/view/ViewGroup;)Landroid/view/View;',row)
