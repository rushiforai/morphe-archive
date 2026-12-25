"""dev.7 common top-tab geometry + creator-child saved route fix.
Apply to dev.6 helper disassembly (no added classes, no root/registry changes).
"""
from pathlib import Path
import sys
here=Path(__file__).resolve().parent;root=Path(sys.argv[1])/'e/e/a'
def change(cls,op):
 p=root/(cls+'.smali');p.write_text(op(p.read_text()))
def one(s,o,n):
 if s.count(o)!=1:raise RuntimeError(('input mismatch',o,s.count(o)))
 return s.replace(o,n)
def method(cls,m,op):
 def edit(s):
  a=s.index('.method '+m);b=s.index('.end method',a)
  return s[:a]+op(s[a:b])+s[b:]
 change(cls,edit)
# Do not drop top tab's actual spacer unless the list owns the entire leading
# content branch. Retain selection pads, playlist shelf and bottom behavior.
method('UiDialogs','public static glassTabInset33(',lambda s:one(s,'''    :cond_152
    if-eq v10, v0, :cond_157''','''    :cond_152
    move/from16 v1, p2
    invoke-static {v1}, Le/e/a/MultiTabPlacement;->tabAtBottom(I)Z
    move-result v1
    if-nez v1, :nativeGeometry7
    invoke-static {v0, v3}, Le/e/a/PlaylistGlassD4;->owned(Landroid/view/View;Landroid/view/View;)Z
    move-result v1
    if-nez v1, :nativeGeometry7
    move-object/from16 v1, p1
    invoke-static {v1, v0}, Le/e/a/UiDialogs;->glassTopOwner7(Landroid/view/View;Landroid/view/View;)Z
    move-result v1
    if-nez v1, :nativeGeometry7
    move/16 p3, v2
    const/4 v14, 0x0
    :nativeGeometry7
    if-eq v10, v0, :cond_157'''))
# A retained real spacer with no extra selection/shelf band needs no
# clipToPadding takeover or list mutation. Return the previous owner fully to
# its native padding/clipping instead of keeping a zero-inset owner.
method('UiDialogs','public static glassTabInset33(',lambda s:one(s,'''    add-int/2addr v15, v1

    const/4 v1, 0x3''','''    add-int/2addr v15, v1
    if-nez v14, :ownedPadding7
    if-nez v15, :ownedPadding7
    move/from16 v1, p3
    if-eqz v1, :ownedPadding7
    move-object v0, v8
    :ownedPadding7

    const/4 v1, 0x3'''))
change('UiDialogs',lambda s:s+(here/'top.smali.inc').read_text())
# Run the same proof *before* custom playlist's FAB/foot are displaced.
# Rejected ownership takes its existing cleanup path, without oscillating
# between translated and restored margins during global-layout callbacks.
def playlist(s):
 s=one(s,'.registers 10','.registers 11')
 s=one(s,'    .line 33\n    const/4 v0, 0x0','    move-object v6, p1\n\n    .line 33\n    const/4 v0, 0x0')
 return one(s,'''    :goto_cc
    if-nez p0, :cond_da''','''    :goto_cc
    if-eqz p0, :ownerChecked7
    invoke-static {v6, p0, p1, p2}, Le/e/a/UiDialogs;->glassTopOwner7(Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/view/View;)Z
    move-result v4
    if-nez v4, :ownerChecked7
    move-object p0, v0
    :ownerChecked7
    if-nez p0, :cond_da''')
method('PlaylistGlassD4','static prepare(',playlist)
# Persist a nonce issued by this app for the canonical owned route, not an
# unverified caller's claimed tab ID. JSON schema remains backward compatible.
change('SavedTabs227$Tab',lambda s:one(s,'.field child40:I','.field child40:I\n\n.field childProof7:Ljava/lang/String;'))
method('SavedTabs227$Tab','constructor <init>(Lorg/json/JSONObject;)V',lambda s:one(s,'    iput v0, p0, Le/e/a/SavedTabs227$Tab;->child40:I','''    iput v0, p0, Le/e/a/SavedTabs227$Tab;->child40:I
    const-string v0, "creatorChildProof7"
    invoke-virtual {p1, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    iput-object v0, p0, Le/e/a/SavedTabs227$Tab;->childProof7:Ljava/lang/String;'''))
method('SavedTabs227$Tab','json()Lorg/json/JSONObject;',lambda s:one(s,'''    const-string v1, "top"

    iget v2, p0, Le/e/a/SavedTabs227$Tab;->top:I''','''    const-string v1, "creatorChildProof7"
    iget-object v2, p0, Le/e/a/SavedTabs227$Tab;->childProof7:Ljava/lang/String;
    invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    move-result-object v0

    const-string v1, "top"
    iget v2, p0, Le/e/a/SavedTabs227$Tab;->top:I'''))
change('MultiTabs227$Host',lambda s:one(s,'.field restoreSelection:Z','.field restoreSelection:Z\n\n.field coldCreator7:Ljava/lang/String;'))
method('MultiTabs227$Host','constructor <init>(Landroid/app/Activity;)V',lambda s:one(s,'''    :cond_b7
    invoke-static {p1}, Le/e/a/MultiTabs227;->describe''','''    :cond_b7
    sget-boolean v2, Le/e/a/MultiTabs227;->restoreFirstHost:Z
    if-eqz v2, :describeCold7
    iput-object v0, p0, Le/e/a/MultiTabs227$Host;->coldCreator7:Ljava/lang/String;
    :describeCold7
    invoke-static {p1}, Le/e/a/MultiTabs227;->describe'''))
method('MultiTabs227$Host','resume()V',lambda s:one(s,'''    iget-boolean v1, p0, Le/e/a/MultiTabs227$Host;->restoreSelection:Z''','''    invoke-static {p0, v0}, Le/e/a/CreatorChildTabs268;->resumeCold7(Le/e/a/MultiTabs227$Host;Le/e/a/SavedTabs227$Tab;)Z
    move-result v1
    if-eqz v1, :normalRestore7
    return-void
    :normalRestore7
    iget-boolean v1, p0, Le/e/a/MultiTabs227$Host;->restoreSelection:Z'''))
# The missing in-memory registry must not invalidate a legitimate Android
# restored Activity that still presents the current app-issued nonce.
method('CreatorChildTabs268','static claim(',lambda s:one(s,'''    if-nez v5, :cond_4d

    invoke-virtual {v0, v2}''','''    if-nez v5, :cond_4d
    invoke-static {p0, v0}, Le/e/a/CreatorChildTabs268;->recoverClaim7(Landroid/app/Activity;Landroid/content/Intent;)Le/e/a/CreatorChildTabs268;
    move-result-object v5
    if-nez v5, :cond_4d

    invoke-virtual {v0, v2}'''))
method('CreatorChildTabs268','private static remember40(',lambda s:''' .method private static remember40(Le/e/a/CreatorChildTabs268;Le/e/a/SavedTabs227$Tab;)V
    .locals 3
    iget-object v0, p0, Le/e/a/CreatorChildTabs268;->route:Landroid/content/Intent;
    iget-object v1, p1, Le/e/a/SavedTabs227$Tab;->item:Ljava/lang/String;
    invoke-static {v0, v1}, Le/e/a/CreatorChildTabs268;->kind(Landroid/content/Intent;Ljava/lang/String;)I
    move-result v0
    if-lez v0, :end
    iget-object v2, p0, Le/e/a/CreatorChildTabs268;->proof:Ljava/lang/String;
    iget v1, p1, Le/e/a/SavedTabs227$Tab;->child40:I
    if-ne v0, v1, :write
    iget-object v1, p1, Le/e/a/SavedTabs227$Tab;->childProof7:Ljava/lang/String;
    invoke-static {v1, v2}, Ljava/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result v1
    if-nez v1, :end
    :write
    iput v0, p1, Le/e/a/SavedTabs227$Tab;->child40:I
    iput-object v2, p1, Le/e/a/SavedTabs227$Tab;->childProof7:Ljava/lang/String;
    invoke-static {}, Le/e/a/MultiTabs227;->save()V
    :end
    return-void
'''.lstrip())
def launch(s):
 s=one(s,'.registers 10','.registers 11')
 s=one(s,'''    .line 112
    iget-object v0''','''    move-object v6, p2
    .line 112
    iget-object v0''')
 return one(s,'''    invoke-virtual {p1, p2}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V

    invoke-virtual {p1, p3, p3}, Landroid/app/Activity;->overridePendingTransition(II)V
    :try_end_36
    .catch Ljava/lang/RuntimeException; {:try_start_30 .. :try_end_36} :catch_38

    const/4 p1, 0x1''','''    invoke-virtual {p1, p2}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    :try_end_36
    .catch Ljava/lang/RuntimeException; {:try_start_30 .. :try_end_36} :catch_38

    # Persist as soon as the native start succeeds. The Activity may later be
    # recreated without its in-memory claim (including force stop).
    :try_start_save7
    invoke-static {p0, v6}, Le/e/a/CreatorChildTabs268;->remember40(Le/e/a/CreatorChildTabs268;Le/e/a/SavedTabs227$Tab;)V
    invoke-virtual {p1, p3, p3}, Landroid/app/Activity;->overridePendingTransition(II)V
    :try_end_save7
    .catch Ljava/lang/RuntimeException; {:try_start_save7 .. :try_end_save7} :launchStarted7
    goto :success7
    :launchStarted7
    move-exception p2
    :success7
    const/4 p1, 0x1''')
method('CreatorChildTabs268','private launch(',launch)
# Restore the exact existing stock upload-list *internal route token*.
# NicoidVideoListFragment.b consumes it locally and generates the real HTTPS
# nvapi URL. Its legacy matcher accepts both schemes but replacement targets
# the http sentinel only, so the former https token reached wrong content.
method('CreatorChildTabs268','private static restore40(',lambda s:one(s,
    'const-string v4, "https://www.nicovideo.jp/user/"',
    'const-string v4, "http://www.nicovideo.jp/user/"'))
method('CreatorChildTabs268','static reopen(',lambda s:one(s,'''    :cond_87
    if-nez v2, :cond_97

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J''','''    :cond_87
    if-nez v2, :cond_97
    iget-object v5, v0, Le/e/a/CreatorChildTabs268;->proof:Ljava/lang/String;
    if-eqz v5, :cond_97
    iget-wide v5, v0, Le/e/a/CreatorChildTabs268;->launched:J
    const-wide/16 v7, 0x0
    cmp-long v3, v5, v7
    if-lez v3, :cond_97

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J'''))
method('CreatorChildTabs268','public static back(',lambda s:one(s,'''    iput v3, v0, Le/e/a/SavedTabs227$Tab;->child40:I''','''    iput v3, v0, Le/e/a/SavedTabs227$Tab;->child40:I
    const/4 v3, 0x0
    iput-object v3, v0, Le/e/a/SavedTabs227$Tab;->childProof7:Ljava/lang/String;'''))
change('CreatorChildTabs268',lambda s:s+(here/'creator.smali.inc').read_text())
print('dev.7 geometry + creator cold session delta applied; five existing classes only')
