"""Pinned PageCache miss path and invalidation hooks."""
CACHE="Le/e/a/PageCache;"
OWNER="Le/e/a/TabMotion241;"
TEMP="Le/e/a/TemporaryCache221;"
INPUT="input(Ljava/net/HttpURLConnection;)Ljava/io/InputStream;"
REFRESH="refresh()V"
CLEAR="lambda$clear$5(Le/e/a/ImageDiskCache;Landroid/preference/PreferenceActivity;)V"
FETCH="    invoke-static {p0}, "+CACHE+"->fetch(Ljava/net/HttpURLConnection;)[B"
SAVE="    invoke-static/range {v1 .. v6}, "+CACHE+"->save(Ljava/lang/String;[BJJ)V"
FLIGHTS="    invoke-interface {v1}, Ljava/util/Map;->clear()V"
CLEAN="    invoke-virtual {p0, v0}, Le/e/a/ImageDiskCache;->cleanup(Z)Le/e/a/TemporaryCache221$Result;"
def once(raw,old,new):
    if raw.count(old)!=1:raise ValueError("Unexpected cache anchor: "+old)
    return raw.replace(old,new,1)
def input251(body):
    if ".registers 12\n" not in body or body.count("->lookup(Ljava/lang/String;J)[B")!=1 or body.count("->await(")!=1:
        raise ValueError("Unexpected PageCache input ABI")
    body=once(body,FETCH,"    invoke-static {p0, v1, v5, v6}, "+OWNER+"->fetch251(Ljava/net/HttpURLConnection;Ljava/lang/String;J)[B")
    anchor="    invoke-static {}, Ljava/lang/System;->nanoTime()J\n\n    move-result-wide v3\n\n"+SAVE
    return once(body,anchor,"    invoke-static {}, "+OWNER+"->cacheTime251()J\n\n    move-result-wide v3\n\n"+SAVE)
def refresh251(body):
    if ".registers 5\n" not in body or body.count("monitor-enter")!=1 or body.count("->generation:J")!=2:
        raise ValueError("Unexpected cache refresh ABI")
    return once(body,FLIGHTS,FLIGHTS+"\n\n    invoke-static {}, "+OWNER+"->invalidate251()V")
def clear251(body):
    if ".registers 3\n" not in body:raise ValueError("Unexpected temporary cache ABI")
    return once(body,CLEAN,"    invoke-static {}, "+CACHE+"->refresh()V\n\n"+CLEAN)
BRIDGES="""
.method static epoch251()J
    .registers 2

    sget-wide v0, Le/e/a/PageCache;->generation:J

    return-wide v0
.end method

.method static fetchDiskBridge251(Ljava/net/HttpURLConnection;)[B
    .registers 2

    invoke-static {p0}, Le/e/a/PageCache;->fetch(Ljava/net/HttpURLConnection;)[B

    move-result-object v0

    return-object v0
.end method
"""
