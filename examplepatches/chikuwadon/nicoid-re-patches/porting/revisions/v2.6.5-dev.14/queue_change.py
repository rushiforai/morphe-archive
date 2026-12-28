"""dev13 exact effective source anchors: preserve metadata while retaining all playback order decisions."""
OWNED=("PlaylistQueueD6","PlaylistTabD5","VideoDetails")
def apply(root):
    from pathlib import Path
    root=Path(root)
    def edit(name, changes):
        p=root/(name+".smali")
        if not p.is_file():p=root/"e/e/a"/(name+".smali")
        content=p.read_text()
        for old,new in changes:
            assert content.count(old)==1,(name,old,content.count(old))
            content=content.replace(old,new,1)
        p.write_text(content)
    edit("PlaylistQueueD6", [(
        '    invoke-virtual {v6, v12, v14}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;\n\n    move-result-object v6\n\n    if-eqz v20, :cond_e8\n\n    invoke-static {v3, v6}, Le/e/a/PlaylistQueueD6;->row(Ljava/lang/String;Ljava/lang/String;)Le/e/a/x1;',
        '    move-object v7, v6\n    invoke-virtual {v6, v12, v14}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;\n\n    move-result-object v6\n\n    if-eqz v20, :cond_e8\n\n    invoke-static {v3, v6, v7}, Le/e/a/QueueMetadata265;->playlistRow(Ljava/lang/String;Ljava/lang/String;Lorg/json/JSONObject;)Le/e/a/x1;'
    )])
    edit("PlaylistTabD5", [(
        '    :cond_6d\n    const-string v4, "title"\n\n    invoke-static {v2, v4}, Le/e/a/ListActions;->value(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;',
        '    :cond_6d\n    invoke-static {v0, v2, v3}, Le/e/a/QueueMetadata265;->captureTab(Le/e/a/PlaylistTabD5$Session;Ljava/lang/Object;Ljava/lang/String;)V\n    const-string v4, "title"\n\n    invoke-static {v2, v4}, Le/e/a/ListActions;->value(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;'
    )])

    # Use the existing generation-owned cache, not the unscoped last-watch globals.
    p=root/"VideoDetails.smali"
    if not p.is_file():p=root/"e/e/a"/"VideoDetails.smali"
    content=p.read_text()
    assert content.count(".method private static syncDetailsEpoch314()V")==1
    assert content.count(".field private static final DETAILS:Ljava/util/Map;")==1
    assert "queueMetadataCache265" not in content
    p.write_text(content+"""
.method static queueMetadataCache265(Ljava/lang/String;J)Ljava/lang/String;
    .registers 7
    invoke-static {p1, p2}, Le/e/a/SessionCookies194;->same314(J)Z
    move-result v0
    if-eqz v0, :no_cache
    invoke-static {}, Le/e/a/VideoDetails;->syncDetailsEpoch314()V
    sget-object v0, Le/e/a/VideoDetails;->DETAILS:Ljava/util/Map;
    monitor-enter v0
    :try_start_qcache
    invoke-interface {v0, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Ljava/lang/String;
    monitor-exit v0
    :try_end_qcache
    .catchall {:try_start_qcache .. :try_end_qcache} :catch_qcache
    invoke-static {p1, p2}, Le/e/a/SessionCookies194;->same314(J)Z
    move-result v2
    if-eqz v2, :no_cache
    return-object v1
    :catch_qcache
    move-exception v1
    monitor-exit v0
    throw v1
    :no_cache
    const/4 v0, 0x0
    return-object v0
.end method
""")
