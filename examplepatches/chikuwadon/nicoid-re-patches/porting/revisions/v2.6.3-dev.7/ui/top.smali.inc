
# Only a scrollable branch owning the complete leading page area may replace
# the real top-tab spacer. Fixed siblings (creator chips, sort headers,
# navigation rows and other panes) are outside the candidate's internal
# padding; leave the measured spacer for them. Ignore the tab's own spacer.
.method private static glassTopOwner7(Landroid/view/View;Landroid/view/View;)Z
    .locals 1
    const/4 v0, 0x0
    invoke-static {p0, p1, v0, v0}, Le/e/a/UiDialogs;->glassTopOwner7(Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/view/View;)Z
    move-result v0
    return v0
.end method

# The custom playlist layout owns exactly its dedicated floating/foot controls.
# Allow those already-managed controls as siblings, but no unknown fixed row.
.method static glassTopOwner7(Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/view/View;)Z
    .locals 7
    const/4 v0, 0x0
    if-eqz p0, :fail
    if-eqz p1, :fail
    const/16 v1, 0x18
    const/16 v2, 0x100
    :up
    if-eq p0, p1, :ok
    add-int/lit8 v1, v1, -0x1
    if-lez v1, :fail
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
    move-result-object v3
    instance-of v4, v3, Landroid/view/ViewGroup;
    if-eqz v4, :fail
    check-cast v3, Landroid/view/ViewGroup;
    instance-of v4, v3, Landroid/widget/LinearLayout;
    if-eqz v4, :all
    move-object v4, v3
    check-cast v4, Landroid/widget/LinearLayout;
    invoke-virtual {v4}, Landroid/widget/LinearLayout;->getOrientation()I
    move-result v4
    const/4 v5, 0x1
    if-ne v4, v5, :all
    # Earlier vertical siblings may be obscured. Trailing footers don't affect
    # the top edge and keep their existing padding/selection path.
    invoke-virtual {v3, p1}, Landroid/view/ViewGroup;->indexOfChild(Landroid/view/View;)I
    move-result v4
    if-ltz v4, :fail
    goto :loop_start
    :all
    # In a frame/horizontal or custom layout, multiple live branches can
    # coexist at the same Y (including split/Fold content). Require exclusivity.
    invoke-virtual {v3}, Landroid/view/ViewGroup;->getChildCount()I
    move-result v4
    :loop_start
    const/4 v5, 0x0
    :loop
    if-ge v5, v4, :next
    add-int/lit8 v2, v2, -0x1
    if-lez v2, :fail
    invoke-virtual {v3, v5}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
    move-result-object v6
    if-eqz v6, :skip
    if-eq v6, p1, :skip
    if-eq v6, p2, :skip
    if-eq v6, p3, :skip
    invoke-virtual {v6}, Landroid/view/View;->getVisibility()I
    move-result v0
    if-nez v0, :skip
    invoke-virtual {v6}, Landroid/view/View;->getTag()Ljava/lang/Object;
    move-result-object v6
    const-string v0, "nicoid-tab-layout-spacer"
    invoke-virtual {v0, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :skip
    const-string v0, "nicoid-video-tabs"
    invoke-virtual {v0, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :fail
    :skip
    add-int/lit8 v5, v5, 0x1
    goto :loop
    :next
    move-object p1, v3
    goto :up
    :ok
    const/4 v0, 0x1
    return v0
    :fail
    const/4 v0, 0x0
    return v0
.end method
