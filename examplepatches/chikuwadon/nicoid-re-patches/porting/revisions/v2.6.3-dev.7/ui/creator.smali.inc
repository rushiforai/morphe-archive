
# Cold launch at the already selected native profile bypasses TabRoutes.open.
# Consume only the saved selected slot, only once on the first actual resume.
.method static resumeCold7(Le/e/a/MultiTabs227$Host;Le/e/a/SavedTabs227$Tab;)Z
    .locals 3
    iget-object v0, p0, Le/e/a/MultiTabs227$Host;->coldCreator7:Ljava/lang/String;
    const/4 v1, 0x0
    iput-object v1, p0, Le/e/a/MultiTabs227$Host;->coldCreator7:Ljava/lang/String;
    const/4 v1, 0x0
    if-eqz v0, :no
    if-eqz p1, :no
    iget-object v2, p1, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :no
    iget-object v2, p0, Le/e/a/MultiTabs227$Host;->currentId:Ljava/lang/String;
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :no
    iget v2, p1, Le/e/a/SavedTabs227$Tab;->child40:I
    if-lez v2, :no
    iget-object v0, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;
    invoke-static {v0}, Le/e/a/ProfileTabs257;->screen(Landroid/app/Activity;)Ljava/lang/String;
    move-result-object v2
    const-string v0, "creator-profile"
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :no
    iget-object v0, p0, Le/e/a/MultiTabs227$Host;->a:Landroid/app/Activity;
    invoke-virtual {v0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
    move-result-object v0
    invoke-static {v0}, Le/e/a/ProfileTabs257;->userId(Landroid/content/Intent;)Ljava/lang/String;
    move-result-object v0
    iget-object v2, p1, Le/e/a/SavedTabs227$Tab;->item:Ljava/lang/String;
    if-eqz v2, :no
    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :no
    invoke-static {p0, p1}, Le/e/a/CreatorChildTabs268;->reopen(Le/e/a/MultiTabs227$Host;Le/e/a/SavedTabs227$Tab;)Z
    move-result v1
    :no
    return v1
.end method

# Android may recreate the child Activity first after process death, losing
# only the in-memory PAGES registry. Rebind the canonical persisted route only
# if the private, previously issued random proof, slot, user, component, kind
# and saved current selection agree. A caller-provided slot alone is not trust.
.method private static recoverClaim7(Landroid/app/Activity;Landroid/content/Intent;)Le/e/a/CreatorChildTabs268;
    .locals 6
    const/4 v0, 0x0
    sget-boolean v1, Le/e/a/MultiTabs227;->restoreFirstHost:Z
    if-eqz v1, :miss
    const-string v1, "nicoid_saved_tab_id"
    invoke-virtual {p1, v1}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v1
    if-eqz v1, :miss
    invoke-static {}, Le/e/a/MultiTabs227;->data()Le/e/a/SavedTabs227;
    move-result-object v2
    iget-object v3, v2, Le/e/a/SavedTabs227;->selected:Ljava/lang/String;
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v3
    if-eqz v3, :miss
    invoke-virtual {v2, v1}, Le/e/a/SavedTabs227;->find(Ljava/lang/String;)Le/e/a/SavedTabs227$Tab;
    move-result-object v2
    if-eqz v2, :miss
    const-string v3, "creator-profile"
    iget-object v4, v2, Le/e/a/SavedTabs227$Tab;->screen:Ljava/lang/String;
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v3
    if-eqz v3, :miss
    iget-object v3, v2, Le/e/a/SavedTabs227$Tab;->childProof7:Ljava/lang/String;
    if-eqz v3, :miss
    invoke-virtual {v3}, Ljava/lang/String;->length()I
    move-result v4
    const/16 v5, 0x24
    if-ne v4, v5, :miss
    const-string v4, "nicoid_creator_child_268"
    invoke-virtual {p1, v4}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v4
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v4
    if-eqz v4, :miss
    iget-object v4, v2, Le/e/a/SavedTabs227$Tab;->item:Ljava/lang/String;
    invoke-static {p1, v4}, Le/e/a/CreatorChildTabs268;->kind(Landroid/content/Intent;Ljava/lang/String;)I
    move-result v4
    if-lez v4, :miss
    iget v5, v2, Le/e/a/SavedTabs227$Tab;->child40:I
    if-ne v4, v5, :miss
    invoke-static {p0, v2}, Le/e/a/CreatorChildTabs268;->restore40(Landroid/app/Activity;Le/e/a/SavedTabs227$Tab;)Le/e/a/CreatorChildTabs268;
    move-result-object v1
    if-eqz v1, :miss
    iput-object v3, v1, Le/e/a/CreatorChildTabs268;->proof:Ljava/lang/String;
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
    move-result-wide v3
    iput-wide v3, v1, Le/e/a/CreatorChildTabs268;->launched:J
    invoke-direct {v1, p0, p1, v2}, Le/e/a/CreatorChildTabs268;->matches(Landroid/app/Activity;Landroid/content/Intent;Le/e/a/SavedTabs227$Tab;)Z
    move-result v3
    if-nez v3, :hit
    sget-object v1, Le/e/a/CreatorChildTabs268;->PAGES:Ljava/util/WeakHashMap;
    invoke-virtual {v1, v2}, Ljava/util/WeakHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;
    :miss
    return-object v0
    :hit
    return-object v1
.end method
