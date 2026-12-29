"""Change existing UI entry points only; fail on missing/ambiguous parent instructions."""
from pathlib import Path

def apply(roots):
    def replace(path, items):
        body=path.read_text()
        for old,new in items:
            if body.count(old)!=1: raise ValueError(f'{path}: expected one {old!r}')
            body=body.replace(old,new,1)
        path.write_text(body)
    helper=Path(roots['helper'])/'e/e/a/Dev113.smali'
    native=Path(roots['native'])/'com/sauzask/nicoid/NicoidVideoPlayerMenuFragment.smali'
    marker='.method public static prepareRelatedMenu279(Landroid/app/Activity;Landroid/view/Menu;)V\n    .registers 15\n'
    info_seen='    .line 170\n    :cond_1b\n    const/16 v0, 0x46f0'
    prepare='    invoke-static {p0, p1}, Le/e/a/VideoLinks267;->prepare(Landroid/app/Activity;Landroid/view/Menu;)V'
    replace(helper,[(marker,marker+'\n'+prepare+'\n'),
                    (info_seen,'    .line 170\n    :cond_1b\n'+prepare+'\n\n    const/16 v0, 0x46f0')])
    # Build the items before stock Settings/Refresh whenever the video identity is already available.
    # Feature 0 (legacy OptionsPanel) is separate from the modern app-bar overflow features 8/108.
    base=Path(roots['native'])/'com/sauzask/nicoid/NicoidActivity.smali'
    early='    invoke-static {p0, p1}, Le/e/a/TabRecovery244;->menu(Landroid/app/Activity;Landroid/view/Menu;)V'
    accepted='    if-eqz v0, :cond_14\n\n    const/16 v1, 0x8'
    replace(base,[(early,'    invoke-static {p0, p1}, Le/e/a/VideoLinks267;->prepare(Landroid/app/Activity;Landroid/view/Menu;)V\n\n'+early),
                  (accepted,'    if-eqz v0, :cond_14\n\n    if-nez p1, :links267_modern\n\n    invoke-static {p0, p2}, Le/e/a/VideoLinks267;->prepare(Landroid/app/Activity;Landroid/view/Menu;)V\n\n    :links267_modern\n    const/16 v1, 0x8')])
    edits=[]
    for child,reg,method in [('k','v0','shareButton'),('c','p3','openButton')]:
        init='    invoke-direct {'+reg+', p0}, Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment$'+child+';-><init>(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;)V\n\n'
        old='    invoke-virtual {p2, '+reg+'}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V'
        new='    invoke-static {p2, p0, '+reg+'}, Le/e/a/VideoLinks267;->'+method+'(Landroid/view/View;Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;Landroid/view/View$OnClickListener;)V'
        edits.append((init+old,init+new))
    replace(native,edits)
