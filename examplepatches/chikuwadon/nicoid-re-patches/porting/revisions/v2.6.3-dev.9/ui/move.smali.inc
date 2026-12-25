.method public move(Ljava/util/Set;Ljava/lang/String;)V
    .registers 16
    .annotation system Ldalvik/annotation/Signature;
        value = {"(", "Ljava/util/Set<", "Ljava/lang/String;", ">;", "Ljava/lang/String;", ")V"}
    .end annotation
    .annotation system Ldalvik/annotation/Throws;
        value = {Lorg/json/JSONException;}
    .end annotation

    invoke-virtual {p0, p2}, Le/e/a/LocalPlaylistData;->hasFolder(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :missing9
    new-instance v0, Ljava/util/HashMap;
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V
    iget-object v2, p0, Le/e/a/LocalPlaylistData;->videos:Lorg/json/JSONArray;
    const-string v3, "id"
    const-string v4, "folder"
    const-string v5, "videoId"
    const/4 v6, 0x0
    const/4 v10, 0x0
    const/4 v11, 0x0
    # The first existing unselected destination row wins exactly as before.
    :scan9
    invoke-virtual {v2}, Lorg/json/JSONArray;->length()I
    move-result v7
    if-ge v6, v7, :begin9
    invoke-virtual {v2, v6}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;
    move-result-object v7
    invoke-virtual {v7, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v8
    invoke-virtual {p2, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v9
    if-eqz v9, :next9
    invoke-virtual {v7, v3}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v8
    invoke-interface {p1, v8}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z
    move-result v9
    if-nez v9, :next9
    invoke-virtual {v7, v5}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v8
    invoke-virtual {v0, v8}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z
    move-result v9
    if-nez v9, :next9
    invoke-virtual {v0, v8, v7}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :next9
    add-int/lit8 v6, v6, 0x1
    goto :scan9

    :begin9
    invoke-virtual {v2}, Lorg/json/JSONArray;->length()I
    move-result v6
    add-int/lit8 v6, v6, -0x1
    # Same reverse iteration, record identity and relative order as the old move.
    :moves9
    if-ltz v6, :done9
    invoke-virtual {v2, v6}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;
    move-result-object v7
    invoke-virtual {v7, v3}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v8
    invoke-interface {p1, v8}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z
    move-result v9
    if-eqz v9, :step9
    invoke-virtual {v7, v5}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v8
    invoke-virtual {v0, v8}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v9
    check-cast v9, Lorg/json/JSONObject;
    if-nez v9, :duplicate9
    invoke-virtual {v0, v8, v7}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    invoke-virtual {v7, v4, p2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    goto :step9

    :duplicate9
    # Snapshot donors once, before any duplicate deletion; previous folder
    # changes do not modify video identity, time or metadata. No scan for
    # collision-free moves. Strict identity + conflict rejection below.
    if-nez v10, :merge9
    invoke-static {v2}, Le/e/a/PlaylistLength263;->donors(Lorg/json/JSONArray;)Ljava/util/Map;
    move-result-object v10
    invoke-static {v2}, Le/e/a/LocalPlaylistData;->dateDonors9(Lorg/json/JSONArray;)Ljava/util/Map;
    move-result-object v11
    :merge9
    invoke-static {v9, v7, v10, v11}, Le/e/a/LocalPlaylistData;->mergeMove9(Lorg/json/JSONObject;Lorg/json/JSONObject;Ljava/util/Map;Ljava/util/Map;)V
    invoke-virtual {v2, v6}, Lorg/json/JSONArray;->remove(I)Ljava/lang/Object;
    :step9
    add-int/lit8 v6, v6, -0x1
    goto :moves9
    :done9
    return-void

    :missing9
    new-instance v0, Lorg/json/JSONException;
    const-string v1, "Missing folder"
    invoke-direct {v0, v1}, Lorg/json/JSONException;-><init>(Ljava/lang/String;)V
    throw v0
.end method

.method private static dateDonors9(Lorg/json/JSONArray;)Ljava/util/Map;
    .registers 10
    new-instance v0, Ljava/util/HashMap;
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V
    const/4 v1, 0x0
    :scan9
    invoke-virtual {p0}, Lorg/json/JSONArray;->length()I
    move-result v2
    if-ge v1, v2, :done9
    invoke-virtual {p0, v1}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;
    move-result-object v2
    if-eqz v2, :next9
    invoke-static {v2}, Le/e/a/PlaylistLength263;->identity(Lorg/json/JSONObject;)Ljava/lang/String;
    move-result-object v3
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z
    move-result v4
    if-nez v4, :next9
    invoke-static {v2}, Le/e/a/PlaylistDates262;->canonical(Lorg/json/JSONObject;)J
    move-result-wide v4
    const-wide/16 v6, 0x0
    cmp-long v8, v4, v6
    if-lez v8, :next9
    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v2
    check-cast v2, Ljava/lang/Long;
    if-eqz v2, :put9
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J
    move-result-wide v6
    cmp-long v8, v4, v6
    if-eqz v8, :put9
    const-wide/16 v4, -0x1
    :put9
    invoke-static {v4,v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
    move-result-object v2
    invoke-interface {v0,v3,v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :next9
    add-int/lit8 v1, v1, 0x1
    goto :scan9
    :done9
    return-object v0
.end method

.method private static mergeMove9(Lorg/json/JSONObject;Lorg/json/JSONObject;Ljava/util/Map;Ljava/util/Map;)V
    .registers 10
    invoke-static {p0}, Le/e/a/PlaylistLength263;->identity(Lorg/json/JSONObject;)Ljava/lang/String;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
    move-result v1
    if-nez v1, :done9
    invoke-static {p1}, Le/e/a/PlaylistLength263;->identity(Lorg/json/JSONObject;)Ljava/lang/String;
    move-result-object v1
    invoke-virtual {v0,v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :done9

    invoke-interface {p2,v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Ljava/lang/Long;
    const-wide/16 v4, 0x0
    if-eqz v1, :date9
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J
    move-result-wide v2
    cmp-long v1, v2, v4
    if-lez v1, :date9
    invoke-static {v2,v3}, Le/e/a/PlaylistSummary262;->time(J)Ljava/lang/String;
    move-result-object v1
    const-string v2, "length"
    invoke-static {p0,v2,v1}, Le/e/a/PlaylistLength263;->put(Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONObject;

    :date9
    invoke-static {p0}, Le/e/a/PlaylistDates262;->canonical(Lorg/json/JSONObject;)J
    move-result-wide v2
    cmp-long v1,v2,v4
    if-gtz v1, :done9
    invoke-interface {p3,v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Ljava/lang/Long;
    if-eqz v1, :done9
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J
    move-result-wide v2
    cmp-long v1,v2,v4
    if-lez v1, :done9
    const-string v1, "postedAt"
    invoke-virtual {p0,v1,v2,v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;
    :done9
    return-void
.end method
